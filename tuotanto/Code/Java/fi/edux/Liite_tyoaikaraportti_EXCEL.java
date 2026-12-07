package fi.edux;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.TreeMap;

import javax.faces.context.FacesContext;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class Liite_tyoaikaraportti_EXCEL {

	private enum SARAKE {
		TUNNISTE("Tunniste"), TILAUSSARJA("Tilaussarja"), VUORO("Vuoro"), STEP(
				"Step"), PVM("Pvm"), KUITTAAJA("Kuittaaja"), REKLAMAATIO(
				"Palautus"), KPL("Kpl"), TAVOITEAJAN_TOTEUTUMINEN(
				"Tavoiteajan toteutuminen"), KESKEYTYKSET("Kommentit"), TYOPISTE(
				"Työpiste");

		private final String text;

		public String toString() {
			return text;
		}

		private SARAKE(final String text) {
			this.text = text;
		}
	}

	public static void tulosta(
			HashMap<String, HashMap<String, String>> tilaussarjat,
			List<String> tyopistevalikko,
			Date aloitusaika, Date lopetusaika, String valittu_tyopiste,
			List<Kuittaus> kuittaukset,
			HashMap<String, Solutyo> kaikki_suunnitellut_tyot,
			List<Kuittaus> kaikki_kuittaukset) {
		try {
			String valitun_tyopisteen_nimi = "";

			if (valittu_tyopiste == null || "".equals(valittu_tyopiste.trim())) {
				valittu_tyopiste = "Kaikki";
				valitun_tyopisteen_nimi = "Kaikki";
			} else {
				for(String tyopistevalinta: tyopistevalikko){
					if(tyopistevalinta.contains("|")){
						String valinnan_koodi = tyopistevalinta.substring(tyopistevalinta.indexOf("|")+1,tyopistevalinta.length());
						if(valinnan_koodi.equals(valittu_tyopiste)){
							valitun_tyopisteen_nimi = tyopistevalinta.substring(0,tyopistevalinta.indexOf("|"));
						}
					}
				}
			}
			if (aloitusaika == null) {
				Calendar cal = Calendar.getInstance();
				cal.set(Calendar.YEAR, 1990);
				aloitusaika = cal.getTime();
			}
			if (lopetusaika == null) {
				Calendar cal = Calendar.getInstance();
				cal.set(Calendar.HOUR, 23);
				cal.set(Calendar.MINUTE, 59);
				cal.set(Calendar.SECOND, 59);
				lopetusaika = cal.getTime();
			}
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
			String otsake = valitun_tyopisteen_nimi + ": "
					+ sdf.format(aloitusaika) + " - " + sdf.format(lopetusaika);

			List<SARAKE> sarakkeet = Arrays.asList(SARAKE.TUNNISTE,
					SARAKE.TILAUSSARJA, SARAKE.VUORO, SARAKE.STEP, SARAKE.PVM,
					SARAKE.KUITTAAJA, SARAKE.TYOPISTE, SARAKE.KPL,
					SARAKE.TAVOITEAJAN_TOTEUTUMINEN, SARAKE.KESKEYTYKSET);
			String workbookName = "Kuittaukset " + otsake;
			Workbook wb = new XSSFWorkbook();

			CellStyle bold_text = wb.createCellStyle();
			Font bold_font = wb.createFont();
			bold_font.setBold(true);
			bold_text.setFont(bold_font);
			bold_text.setWrapText(true);

			double suunniteltu = 0;
			TreeMap<String, Solutyo> ajanjaksolle_suunnitellut_tyot = new TreeMap<String, Solutyo>();
			TreeMap<String, Solutyo> ajanjaksolle_suunnittelemattomat_tyot = new TreeMap<String, Solutyo>();
			for (String key : kaikki_suunnitellut_tyot.keySet()) {
				Solutyo st = kaikki_suunnitellut_tyot.get(key);
				if (st.getDeadline() != null) {
					Calendar vahvistusaika = Calendar.getInstance();
					vahvistusaika.setTime(st.getDeadline());
					if (st.getVahvistettu() != null) {
						vahvistusaika.setTime(st.getVahvistettu());
					}

					//suunnitellut työt jotka on jo kuitattu
					if (vahvistusaika.getTime().before(lopetusaika)
							&& vahvistusaika.getTime().after(aloitusaika)) {
						if (st.getTyopisteid().equals(valittu_tyopiste)
								|| "Kaikki".equals(valittu_tyopiste)) {
							// ei huomioida töitä jotka on kuitattu valmiiksi jo
							// ennen tarkastelujaksoa
							if (st.getKuitattu() != null) {
								if (st.getKuitattu().before(aloitusaika)) {

								} else {
									suunniteltu += st.getKpl();
									ajanjaksolle_suunnitellut_tyot.put(key, st);

								}
							} else {
								suunniteltu += st.getKpl();
								ajanjaksolle_suunnitellut_tyot.put(key, st);
							}
						}
					}

					//suunnittelemattomat työt jotka on jo kuitattu
					if (st.getTyopisteid().equals(valittu_tyopiste)
							|| "Kaikki".equals(valittu_tyopiste)) {
						if (vahvistusaika.getTime().after(lopetusaika)) {
							if (st.getKuitattu() != null) {
								if (st.getKuitattu().before(lopetusaika)
										&& st.getKuitattu().after(aloitusaika)) {
									ajanjaksolle_suunnittelemattomat_tyot.put(key,
											st);
								}
							}
						}
					}
				}
			}
			double kuitattu = 0;
			DecimalFormat df = new DecimalFormat("###.#");
			int aikataulussa_yhteensa = 0;
			int tehty_yhteensa = 0;
			for (String vuoro : Arrays.asList("Aamu", "Ilta", "Yö")) {
				int rowCount = 0;
				Cell dataCell = null;

				int suunnittelemattomat = 0;
				int aikataulussa = 0;
				for (String key : ajanjaksolle_suunnittelemattomat_tyot
						.keySet()) {
					Solutyo st = ajanjaksolle_suunnittelemattomat_tyot.get(key);
					String v = Tyoaikaraportti.aseta_vuoro2(st);
					if (vuoro.equals(v)) {
						suunnittelemattomat += st.getKpl();
					}
				}
				Sheet sheet1 = wb.createSheet(vuoro);
				sheet1.getPrintSetup().setLandscape(true);
				// ESITIEDOT
				Row row = sheet1.createRow(0);
				dataCell = row.createCell(0);
				dataCell.setCellValue(otsake);
				row = sheet1.createRow(++rowCount);
				row = sheet1.createRow(++rowCount);
				row = sheet1.createRow(++rowCount);
				row = sheet1.createRow(++rowCount);
				row = sheet1.createRow(++rowCount);
				row = sheet1.createRow(++rowCount);
				row = sheet1.createRow(++rowCount);
				row = sheet1.createRow(++rowCount);

				for (int j = 0; j < sarakkeet.size(); j++) {
					dataCell = row.createCell(j);
					dataCell.setCellValue(sarakkeet.get(j).toString());
					dataCell.setCellStyle(bold_text);
				}
				row = sheet1.createRow(++rowCount);
				double kplsumma = 0;
				for (Kuittaus kuittaus : kuittaukset) {
					
					int kpl = 0;
					try {
						 kpl = Integer.parseInt(kuittaus
								.getKpl());
					} catch (Exception e) {
						dataCell.setCellValue(0);
					}
					kuitattu += Integer.parseInt(kuittaus.getKpl());
					String keskeytykset = "";
					

					
					for (String keskeytys : kuittaus.getKeskeytykset()) {
						// if(keskeytys.contains("|")){
						// keskeytys =
						// keskeytys.substring(keskeytys.indexOf("|") + 1,
						// keskeytys.length());
						keskeytykset = keskeytykset + keskeytys + ",";
						// }
					}
					if (keskeytykset.length() > 0) {
						keskeytykset = keskeytykset.substring(0, keskeytykset
								.length() - 1);
					}
					if (vuoro.equals(kuittaus.getVuoro())) {

						String tavoiteajan_toteutuminen = "-";
						if (kuittaus.getAika() != null
								&& kuittaus.getVahvistusaika() != null) {
							Calendar a1 = Calendar.getInstance();
							Calendar a2 = Calendar.getInstance();
							a1.setTime(kuittaus.getAika());
							a2.setTime(kuittaus.getVahvistusaika());

							// jos työ on kuitattu ennen viikkoa jolle
							if (Math.abs(a1.get(Calendar.WEEK_OF_YEAR)
									- a2.get(Calendar.WEEK_OF_YEAR)) > 0.1) {

							}

							Calendar cal = Calendar.getInstance();
							cal.setTime(kuittaus.getVahvistusaika());
							cal.add(Calendar.DAY_OF_YEAR, -1);
							if (kuittaus.getAika().before(cal.getTime())) {
								tavoiteajan_toteutuminen = "ennen";
								aikataulussa+=kpl;
							} else if (kuittaus.getAika().before(
									kuittaus.getVahvistusaika())) {
								tavoiteajan_toteutuminen = "täsmä";
								aikataulussa+=kpl;
							} else {
								tavoiteajan_toteutuminen = "myöhässä";
							}
						}
						
						for (int j = 0; j < sarakkeet.size(); j++) {
							dataCell = row.createCell(j);
							SARAKE sarake = sarakkeet.get(j);
							if (sarake.equals(SARAKE.KESKEYTYKSET)) {
								dataCell.setCellValue(keskeytykset);
							}
							if (sarake.equals(SARAKE.TAVOITEAJAN_TOTEUTUMINEN)) {
								dataCell.setCellValue(tavoiteajan_toteutuminen);
							}
							if (sarake.equals(SARAKE.TUNNISTE)) {
								dataCell.setCellValue(kuittaus
										.getTilausnumero()
										+ "/" + kuittaus.getOvirivi());
							}
							if (sarake.equals(SARAKE.TILAUSSARJA)) {
								dataCell
										.setCellValue(kuittaus.getTilaussarja());
							}
							if (sarake.equals(SARAKE.VUORO)) {
								dataCell.setCellValue(kuittaus.getVuoro());
							}
							if (sarake.equals(SARAKE.STEP)) {
								dataCell.setCellValue(kuittaus
										.getTuotantostep());
							}
							if (sarake.equals(SARAKE.PVM)) {
								dataCell
										.setCellValue(kuittaus.getAika_string());
							}
							if (sarake.equals(SARAKE.KUITTAAJA)) {
								dataCell.setCellValue(kuittaus.getKuittaaja());
							}
							if (sarake.equals(SARAKE.TYOPISTE)) {
								dataCell.setCellValue(kuittaus.getKone());
							}
							if (sarake.equals(SARAKE.KPL)) {
									dataCell.setCellValue(kpl);
									if (!"Kyllä".equals(kuittaus
											.getReklamaatio())) {
										kplsumma = kplsumma + kpl;
									}
							}
						}
						row = sheet1.createRow(++rowCount);
					}
				}

				aikataulussa_yhteensa += aikataulussa;
				tehty_yhteensa += kplsumma;

				row = sheet1.getRow(0);
				dataCell = row.createCell(5);
				dataCell.setCellValue("Vuoron tilastot");
				dataCell.setCellStyle(bold_text);
				row = sheet1.getRow(2);
				dataCell = row.createCell(5);
				dataCell.setCellValue("Tehty");
				dataCell = row.createCell(6);
				dataCell.setCellValue(kplsumma);
				row = sheet1.getRow(3);
				dataCell = row.createCell(5);
				dataCell.setCellValue("Aikataulussa");
				dataCell = row.createCell(6);
				dataCell.setCellValue(aikataulussa);
				row = sheet1.getRow(4);
				dataCell = row.createCell(5);
				dataCell.setCellValue("Tehty myöhässä");
				dataCell = row.createCell(6);
				dataCell.setCellValue(kplsumma-aikataulussa);
				row = sheet1.getRow(5);
//				dataCell = row.createCell(6);
//				dataCell.setCellValue("Tarkastelujakson jälkeen suunnitellut mutta jo kuitatut");
//				dataCell = row.createCell(7);
//				dataCell.setCellValue(suunnittelemattomat);
				

				// 10.6.2021 OPK: Sarakeleveyden automaattisäätö poistettu
				// palvelinpäivityksen vuoksi
				// for(int j = 0 ; j < sarakkeet.size() ; j++){
				// sheet1.autoSizeColumn(j);
				// }
				autosize_workaround(sheet1);
			}

			
			//Lisätään toimitusvarmuusprosentti kaikille sivuille
			if(true){
				for(int i = 0; i  < 3; ++i){
					Sheet sheet1 = wb.getSheetAt(i);
					Row row = sheet1.getRow(0);
					Cell dataCell = row.createCell(8);
					dataCell.setCellValue("Vuorot yhteensä");
					dataCell.setCellStyle(bold_text);
					row = sheet1.getRow(1);
					dataCell = row.createCell(8);
					dataCell.setCellValue("Suunniteltu");
					dataCell = row.createCell(9);
					dataCell.setCellValue(suunniteltu);
					row = sheet1.getRow(2);
					dataCell = row.createCell(8);
					dataCell.setCellValue("Tehty");
					dataCell = row.createCell(9);
					dataCell.setCellValue(tehty_yhteensa);
					row = sheet1.getRow(3);
					dataCell = row.createCell(8);
					dataCell.setCellValue("Aikataulussa");
					dataCell = row.createCell(9);
					dataCell.setCellValue(aikataulussa_yhteensa);
					row = sheet1.getRow(4);
					dataCell = row.createCell(8);
					dataCell.setCellValue("Tehty myöhässä");
					dataCell = row.createCell(9);
					dataCell.setCellValue(tehty_yhteensa - aikataulussa_yhteensa);
					row = sheet1.getRow(5);
					dataCell = row.createCell(8);
					dataCell.setCellValue("Toimitusvarmuusprosentti");
					dataCell = row.createCell(9);
					row = sheet1.getRow(8);
					dataCell.setCellValue(df.format(aikataulussa_yhteensa / suunniteltu
							* 100));
				}
			}

			int rowCount = 0;
			Cell dataCell = null;
			Sheet sheet1 = wb.createSheet("Tekemättömät");
			sheet1.getPrintSetup().setLandscape(true);
			// ESITIEDOT
			Row row = sheet1.createRow(0);
			dataCell = row.createCell(0);
			dataCell.setCellValue(otsake);
			row = sheet1.createRow(++rowCount);
			row = sheet1.createRow(++rowCount);

			for (int j = 0; j < sarakkeet.size(); j++) {
				dataCell = row.createCell(j);
				dataCell.setCellValue(sarakkeet.get(j).toString());
				dataCell.setCellStyle(bold_text);
			}
			row = sheet1.createRow(++rowCount);
			double tekematta = 0;
			for (String key : ajanjaksolle_suunnitellut_tyot.keySet()) {
				Solutyo st = ajanjaksolle_suunnitellut_tyot.get(key);
				if (st.getKuitattu() == null) {

					for (int j = 0; j < sarakkeet.size(); j++) {
						dataCell = row.createCell(j);
						SARAKE sarake = sarakkeet.get(j);
						if (sarake.equals(SARAKE.KESKEYTYKSET)) {
							dataCell.setCellValue("-");
						}
						if (sarake.equals(SARAKE.TAVOITEAJAN_TOTEUTUMINEN)) {
							dataCell.setCellValue("-");
						}
						if (sarake.equals(SARAKE.TUNNISTE)) {
							dataCell.setCellValue(st.getOvinumero());
						}
						if (sarake.equals(SARAKE.TILAUSSARJA)) {
							String tilaussarjan_nimi = "?";
							if(tilaussarjat.get(st.getTuotantosarjaid()) != null){
								tilaussarjan_nimi = tilaussarjat.get(st.getTuotantosarjaid()).get("nimi");
							}
							dataCell.setCellValue(tilaussarjan_nimi);
						}
						if (sarake.equals(SARAKE.VUORO)) {
							dataCell.setCellValue("-");
						}
						if (sarake.equals(SARAKE.STEP)) {
							dataCell.setCellValue("-");
						}
						if (sarake.equals(SARAKE.PVM)) {
							dataCell.setCellValue("-");
						}
						if (sarake.equals(SARAKE.KUITTAAJA)) {
							dataCell.setCellValue("-");
						}
						if (sarake.equals(SARAKE.TYOPISTE)) {
							dataCell.setCellValue(st.getTyopisteen_nimi());
						}
						if (sarake.equals(SARAKE.KPL)) {
							try {
								int kpl = (int) st.getKpl();
								dataCell.setCellValue(kpl);
								tekematta = tekematta + st.getKpl();
							} catch (Exception e) {
								dataCell.setCellValue(0);
								// e.printStackTrace();
							}
						}
					}
					row = sheet1.createRow(++rowCount);
				}
			}
			row = sheet1.createRow(++rowCount);
			row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(6);
			dataCell.setCellValue("Yhteensä");
			dataCell = row.createCell(7);
			dataCell.setCellValue(tekematta);
			autosize_workaround(sheet1);

			String fileName = workbookName + ".xlsx";

			// The Faces Context global object provides access to the servlet
			// environment via the external content
			FacesContext fc = FacesContext.getCurrentInstance();
			// The servlet's response object provides control to the response
			// object
			HttpServletResponse pageResponse = (HttpServletResponse) fc
					.getExternalContext().getResponse();
			// Get the output stream to stream binary data
			ServletOutputStream pageOutput = pageResponse.getOutputStream();
			;

			// Set the content type and headers
			pageResponse.setContentType("application/x-ms-excel");
			pageResponse.setHeader("Cache-Control", "no-cache");
			pageResponse.setHeader("Content-Disposition", "inline; filename="
					+ fileName);
			// Write the output, flush the buffer and close the stream
			wb.write(pageOutput);
			pageOutput.flush();
			pageOutput.close();

			// Terminate the request processing lifecycle.
			fc.responseComplete();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public static void autosize_workaround(Sheet sheet) {
		for (int j = 0; j <= sheet.getLastRowNum(); j++) {
			int column_width = sheet.getDefaultColumnWidth();
			for (int k = 0; k <= sheet.getLastRowNum(); ++k) {
				Row row = sheet.getRow(k);
				if (row != null) {
					Cell cell = row.getCell(j);
					if (cell != null) {
						if (CellType.STRING.equals(cell.getCellTypeEnum())) {
							String stringValue = cell.getStringCellValue();
							if (stringValue != null) {
								int width = stringValue.length();
								if (width > column_width) {
									column_width = width;
								}
							}
						}
					}
				}
			}
			sheet.setColumnWidth(j, (1 + column_width) * 256);
		}
	}
}
