package fi.edux;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.TreeMap;
import java.util.Vector;

import javax.faces.context.FacesContext;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.PrintSetup;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import testipackage.Ovi2;
import testipackage.Oviluonti;
import testipackage.ENUMS.OVILUOKKA;
import testipackage.ENUMS.RAKENNE;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;
import fi.sentatel.notesorm.Tietokantaolio.DOKUMENTIN_KENTTATYYPPI;

public class Liite_karmitilauskooste_EXCEL {

	// tehd‰‰n valitusta listasta, jossa hakuavaimena formID
	private static TreeMap<String, Tietokantaolio> muodosta_listasta_map(
			Collection<Tietokantaolio> lista) {
		TreeMap<String, Tietokantaolio> map = new TreeMap<String, Tietokantaolio>();
		for (Tietokantaolio sisalto_olio : lista) {
			map.put(sisalto_olio.getFormID(), sisalto_olio);
		}
		return map;
	}

	public static void tulosta_karmitilauskooste(Vector<Ovi2> ovet) {
		// System.out.println("tulosta_karmitilauskooste");
		try {

			String temp = java.lang.System.getProperty("java.io.tmpdir");
			File file = new File(temp + "/karmitilauskooste.xlsx");
			FileOutputStream fileout = new FileOutputStream(file);

			List<Tietokantaolio> tilaussarjat = TietokantaKasittely
					.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA,
							"TilaussarjatByTilaussarjaID",
							TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			TreeMap<String, Tietokantaolio> tilaussarjatByTilaussarjaid = muodosta_listasta_map(tilaussarjat);

			Vector<Ovi2> karmilliset_ovet = new Vector<Ovi2>();
			for (Ovi2 ovi : ovet) {
				String oviluokka = ovi.getDokumentin_kentat().get("oviluokka")
						.getStringValue();
				if (!"Karmi: EI KARMIA".equals(ovi
						.hae_karmitieto_kokoonpanolappu())) {
					if (!"Muut".equals(oviluokka)) {
						karmilliset_ovet.add(ovi);
					}
				}
			}

			// merkataan oman tuotannon ovet
			// List<String> oman_tuotannon_ovet = new Vector<String>();
			TreeMap<String, List<Ovi2>> ovetByKarmisyvyysKarmityyppi = new TreeMap<String, List<Ovi2>>();
			for (int i = 0; i < karmilliset_ovet.size(); ++i) {
				Ovi2 ovi = karmilliset_ovet.get(i);
				String karmisyvyys_s = ovi
						.getDokumenttiin_kuulumattomat_kentat().get(
								"karmisyvyys").getStringValue();
				// PANEELIOVIEN KARMIT TILATAAN AINA MUUALTA
				if (OVILUOKKA.PANEELIOVI.equals(ovi.getOviluokka())) {
					continue;
				}
				// PARVEKEOVIEN KARMIT TILATAAN AINA MUUALTA
				if (OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())) {
					continue;
				}
				boolean tiivistekarmi_valiovi = false;
				if (RAKENNE.VALIOVI.equals(ovi.getRakenne())
						&& karmisyvyys_s.toLowerCase()
								.contains("tiivistekarmi")) {
					tiivistekarmi_valiovi = true;
				}
				// VAIN ERIKOISMITTAISET KARMIT TUOTETAAN ITSE, POIKKEUKSENA
				// VƒLIOVELLA TIIVISTEKARMI
				if (!karmisyvyys_s.toLowerCase().contains("erikoismittainen")
						&& !tiivistekarmi_valiovi) {
					continue;
				}
				String karmin_tyyppi = ovi.getDokumentin_kentat().get(
						"karmin_tyyppi").getStringValue();
				double karmisyvyys = ovi.getDokumenttiin_kuulumattomat_kentat()
						.get("karmisyvyys").getDoubleValue();
				String karmisyvyys_string = Formatointi.format4(karmisyvyys);
				String karmisyvyys_karmityyppi = karmisyvyys_string
						+ karmin_tyyppi;
				if (ovetByKarmisyvyysKarmityyppi.get(karmisyvyys_karmityyppi) == null) {
					ovetByKarmisyvyysKarmityyppi.put(karmisyvyys_karmityyppi,
							new Vector<Ovi2>());
				}
				for (int j = 0; j < ovi.getDokumentin_kentat().get("kpl")
						.getDoubleValue(); ++j) {
					ovetByKarmisyvyysKarmityyppi.get(karmisyvyys_karmityyppi)
							.add(ovi);
				}
			}

			String toimitusviikko = "";
			if (ovet.size() > 0) {
				toimitusviikko = ovet.get(0).hae_tuotantoviikko2();
			}

			String workbookName = "Karmitilaus_EDUX";
			String sheetName = "Karmitilaus_EDUX";
			// Create a new workbook object from the poi library
			Workbook wb = new XSSFWorkbook();

			// Create helper class and styles for dates
			CellStyle dateStyle = wb.createCellStyle();
			DataFormat dataFormat = wb.createDataFormat();
			dateStyle.setDataFormat(dataFormat.getFormat("m/d/yy"));

			CellStyle bold_text = wb.createCellStyle();
			Font bold_font = wb.createFont();
			bold_font.setBold(true);
			bold_text.setFont(bold_font);
			bold_text.setWrapText(true);
			bold_text.setAlignment(HorizontalAlignment.CENTER);

			CellStyle cs = wb.createCellStyle();
			cs.setAlignment(HorizontalAlignment.CENTER);

			// initialize the row and cell counters
			int rowCount = 0;
			Cell dataCell = null;

			List<SARAKKEET_EDUX> karmisarakkeet = Arrays.asList(
					SARAKKEET_EDUX.KARMITYYPPI, SARAKKEET_EDUX.KARMIKPL,
					SARAKKEET_EDUX.KARMISYVYYS,
					SARAKKEET_EDUX.YHTEISPITUUS_KARMI);

			List<SARAKKEET_EDUX> karmisarakkeet2 = Arrays.asList(
					SARAKKEET_EDUX.OVINUMERO,
					SARAKKEET_EDUX.KARMITYYPPI, SARAKKEET_EDUX.KARMIKPL,
					SARAKKEET_EDUX.KARMISYVYYS,
					SARAKKEET_EDUX.YHTEISPITUUS_KARMI);

			CellStyle sub_header = wb.createCellStyle();
			sub_header.setAlignment(HorizontalAlignment.CENTER);

			// //LAJITELLAAN OVET
			// Collections.sort(ovet, OVILAJITTELU);

			// Create additional sheets using same sytnax and different sheet
			// name
			Sheet sheet1 = wb.createSheet("Karmit (kooste)");
			sheet1.getPrintSetup().setLandscape(true);

			// ESITIEDOT
			// sheet1.createFreezePane(0,14);
			rowCount = 0;
			Row row = sheet1.createRow(0);

			row = sheet1.createRow(++rowCount);
			row = sheet1.createRow(++rowCount);

			for (int j = 0; j < karmisarakkeet.size(); j++) {
				dataCell = row.createCell(j);
				dataCell.setCellValue(karmisarakkeet.get(j).toString());
				dataCell.setCellStyle(sub_header);
			}

			tayta_sarakkeet_edux(cs, karmisarakkeet, sub_header, rowCount,
					dataCell, row, sheet1, ovetByKarmisyvyysKarmityyppi, false);

			// for(int j = 0 ; j < karmisarakkeet.size() ; j++){
			// sheet1.autoSizeColumn(j);
			// }
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet1);

			Sheet sheet4 = wb.createSheet("Karmit (kaikki)");
			sheet4.getPrintSetup().setLandscape(true);
			rowCount = 0;
			row = sheet4.createRow(0);

			row = sheet4.createRow(++rowCount);
			row = sheet4.createRow(++rowCount);

			for (int j = 0; j < karmisarakkeet2.size(); j++) {
				dataCell = row.createCell(j);
				dataCell.setCellValue(karmisarakkeet2.get(j).toString());
				dataCell.setCellStyle(sub_header);
			}

			int printlimit = 10;
			TreeMap<String, List<Ovi2>> map = new TreeMap<String, List<Ovi2>>();
			for (Ovi2 ovi : karmilliset_ovet) {
				map.put(ovi.getUNID(), Arrays.asList(ovi));
			}
//				printlimit--;
				tayta_sarakkeet_edux(cs, karmisarakkeet2, sub_header, rowCount,
						dataCell, row, sheet4, map,
						false);
//				row = sheet4.createRow(++rowCount);
//			}

			// for(int j = 0 ; j < karmisarakkeet.size() ; j++){
			// sheet1.autoSizeColumn(j);
			// }
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet4);

			// omatuotanto alkaa

			// Create additional sheets using same sytnax and different sheet
			// name
			// Sheet sheet2 = wb.createSheet("Karmit, oma tuotanto");
			// sheet2.getPrintSetup().setLandscape(true);
			//			
			// //ESITIEDOT
			// // sheet2.createFreezePane(0,14);
			// rowCount = 0;
			//
			// row = sheet2.createRow(++rowCount);
			// dataCell = row.createCell(0);
			// dataCell.setCellStyle(bold_text);
			// dataCell.setCellValue("Toimitusviikko");
			// dataCell = row.createCell(1);
			// dataCell.setCellValue(toimitusviikko);
			//
			// row = sheet2.createRow(++rowCount);
			// dataCell = row.createCell(0);
			// dataCell.setCellStyle(bold_text);
			// dataCell.setCellValue("Tuotantoviikko");
			// dataCell = row.createCell(1);
			// dataCell.setCellValue(ovet.get(0).hae_tuotantoviikko2());
			//	        
			// row = sheet2.createRow(++rowCount);
			// row = sheet2.createRow(++rowCount);
			//			
			// for(int j = 0 ; j < karmisarakkeet.size() ; j++){
			// dataCell = row.createCell(j);
			// dataCell.setCellValue(karmisarakkeet.get(j).toString());
			// dataCell.setCellStyle(sub_header);
			// }
			// //
			//			
			// Collections.sort(karmilliset_ovet_oma_tuotanto,
			// Liite_karmitilaus_EXCEL.OVILAJITTELU);
			// tayta_sarakkeet_edux(cs,karmisarakkeet, sub_header, rowCount,
			// dataCell, row, sheet2, karmilliset_ovet_oma_tuotanto);
			// //karmilliset_ovet_oma_tuotanto
			// Liite_kehatilaus_EXCEL2.autosize_workaround(sheet2);

			// omatuotanto p‰‰ttyy

			// kynnykset

			List<SARAKKEET_EDUX> kynnyssarakkeet = Arrays.asList(
					SARAKKEET_EDUX.KARMITYYPPI, SARAKKEET_EDUX.KYNNYSKPL,
					SARAKKEET_EDUX.KARMISYVYYS,
					SARAKKEET_EDUX.KYNNYKSEN_TYYPPI,
					SARAKKEET_EDUX.YHTEISPITUUS_KYNNYS);

			rowCount = 0;
			Sheet sheet3 = wb.createSheet("Kynnykset (kooste)");
			sheet3.getPrintSetup().setLandscape(true);
			row = sheet3.createRow(++rowCount);

			dataCell = row.createCell(0);
			// dataCell.setCellValue("Tuotantoviikko: " +
			// ovet.get(0).hae_tuotantoviikko2());
			// row = sheet3.createRow(++rowCount);
			row = sheet3.createRow(++rowCount);

			for (int j = 0; j < kynnyssarakkeet.size(); j++) {
				dataCell = row.createCell(j);
				dataCell.setCellValue(kynnyssarakkeet.get(j).toString());
				dataCell.setCellStyle(sub_header);
			}

			tayta_sarakkeet_edux(cs, kynnyssarakkeet, sub_header, rowCount,
					dataCell, row, sheet3, ovetByKarmisyvyysKarmityyppi, true);

			// for(int j = 0 ; j < kynnyssarakkeet.size() ; j++){
			// sheet3.autoSizeColumn(j);
			// }
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet3);

			sheet1.setFitToPage(true);
			PrintSetup ps = sheet1.getPrintSetup();
			ps.setFitWidth((short) 1);
			ps.setFitHeight((short) 0);

			sheet3.setFitToPage(true);
			PrintSetup ps2 = sheet3.getPrintSetup();
			ps2.setFitWidth((short) 1);
			ps2.setFitHeight((short) 0);

			String fileName = workbookName + ".xlsx";

			wb.write(fileout);
			TietokantaKasittelyCustom.liita_excel(file, "karmitilauskooste");

			// // The Faces Context global object provides access to the servlet
			// environment via the external content
			// FacesContext fc = FacesContext.getCurrentInstance();
			// // ExternalContext extCont = fc.getExternalContext();
			// // The servlet's response object provides control to the response
			// object
			// HttpServletResponse pageResponse = (HttpServletResponse)
			// fc.getExternalContext().getResponse();
			// //Get the output stream to stream binary data
			// ServletOutputStream pageOutput = pageResponse.getOutputStream();;
			//			 
			// // Set the content type and headers
			// pageResponse.setContentType("application/x-ms-excel");
			// pageResponse.setHeader("Cache-Control", "no-cache");
			// pageResponse.setHeader("Content-Disposition","inline; filename="
			// + fileName);
			// //Write the output, flush the buffer and close the stream
			// wb.write(pageOutput);
			// pageOutput.flush();
			// pageOutput.close();
			//			 
			// // Terminate the request processing lifecycle.
			// fc.responseComplete();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	private static void tayta_sarakkeet_edux(CellStyle cs,
			List<SARAKKEET_EDUX> sarakkeet, CellStyle sub_header, int rowCount,
			Cell dataCell, Row row, Sheet sheet1,
			TreeMap<String, List<Ovi2>> ovet, boolean kynnys) {

		Vector<Ovi2> ovet_koostelista = new Vector<Ovi2>();
		// System.out.println("ovet: " + ovet.size());
//		if(print){
//			System.out.println(ovet.keySet());
//		}
//		if(ovet != null){
		for (String key : ovet.keySet()) {
			List<Ovi2> ovilista = ovet.get(key);
//			if(print){
//				System.out.println(key + ": " + ovilista.size());
//			}
			if (ovilista.size() > 0) {
				Ovi2 malliovi = ovilista.get(0);
				Ovi2 koosteovi = new Ovi2();
				Dokumentin_kentta tilausnumerokentta = new Dokumentin_kentta(
						DOKUMENTIN_KENTTATYYPPI.STRING);
				koosteovi.getDokumentin_kentat().put("tilausnumero",
						tilausnumerokentta);
				Dokumentin_kentta ovinumerokentta = new Dokumentin_kentta(
						DOKUMENTIN_KENTTATYYPPI.DOUBLE);
				koosteovi.getDokumentin_kentat().put("nro",
						ovinumerokentta);
				Dokumentin_kentta karmisyvyyskentta = new Dokumentin_kentta(
						DOKUMENTIN_KENTTATYYPPI.DOUBLE);
				koosteovi.getDokumenttiin_kuulumattomat_kentat().put(
						"karmisyvyys", karmisyvyyskentta);
				Dokumentin_kentta kynnyskentta = new Dokumentin_kentta(
						DOKUMENTIN_KENTTATYYPPI.DOUBLE);
				koosteovi.getDokumentin_kentat().put("kynnyksen_pituus",
						kynnyskentta);
				Dokumentin_kentta kplkentta = new Dokumentin_kentta(
						DOKUMENTIN_KENTTATYYPPI.DOUBLE);
				koosteovi.getDokumentin_kentat().put("karmikpl", kplkentta);
				Dokumentin_kentta kynnyskplkentta = new Dokumentin_kentta(
						DOKUMENTIN_KENTTATYYPPI.DOUBLE);
				koosteovi.getDokumentin_kentat().put("kynnyskpl",
						kynnyskplkentta);
				Dokumentin_kentta karmin_pituus_pystykentta = new Dokumentin_kentta(
						DOKUMENTIN_KENTTATYYPPI.DOUBLE);
				koosteovi.getDokumentin_kentat().put("karmin_pituus_pysty",
						karmin_pituus_pystykentta);
				Dokumentin_kentta ovileveyskentta = new Dokumentin_kentta(
						DOKUMENTIN_KENTTATYYPPI.DOUBLE);
				koosteovi.getDokumentin_kentat().put("ovileveys",
						ovileveyskentta);
				Dokumentin_kentta karmityyppikentta = new Dokumentin_kentta(
						DOKUMENTIN_KENTTATYYPPI.STRING);
				koosteovi.getDokumentin_kentat().put("karmityyppikentta",
						karmityyppikentta);
				String karmityyppi = Liite_karmitilaus_EXCEL
						.karmityyppi(malliovi);
				koosteovi.getDokumentin_kentat().get("tilausnumero").setStringValue(malliovi.getDokumentin_kentat().get("tilausnumero").getStringValue());
				koosteovi.getDokumentin_kentat().get("nro").setDoubleValue(malliovi.getDokumentin_kentat().get("nro").getDoubleValue());
				if (OVILUOKKA.PARVEKEOVI.equals(malliovi.getOviluokka())) {
					karmityyppi = Liite_karmitilaus_poa_excel
							.poa_karmityyppi(malliovi);
				}
				double karmisyvyys = ovilista.get(0)
						.getDokumenttiin_kuulumattomat_kentat().get(
								"karmisyvyys").getDoubleValue();
				karmityyppikentta.setStringValue(karmityyppi);
				karmisyvyyskentta.setDoubleValue(karmisyvyys);
				for (Ovi2 ovi : ovilista) {
					// if(koosteovi == null){
					// koosteovi = ovi;
					// }
					// else{
					// double koosteovileveys
					// =
					// koosteovi.getDokumentin_kentat().get("ovileveys").getDoubleValue()
					// +
					// ovi.getDokumentin_kentat().get("ovileveys").getDoubleValue();

					double koostekynnyksenpituus = koosteovi
							.getDokumentin_kentat().get("kynnyksen_pituus")
							.getDoubleValue()
							+ ovi.getDokumentin_kentat()
									.get("kynnyksen_pituus").getDoubleValue()
							* ovi.getDokumentin_kentat().get("kpl")
									.getDoubleValue();

					double koostekarmikpl = koosteovi.getDokumentin_kentat()
							.get("karmikpl").getDoubleValue()
							+ 3
							* ovi.getDokumentin_kentat().get("kpl")
									.getDoubleValue();

					double koostekarmin_pituus_pysty = koosteovi
							.getDokumentin_kentat().get("karmin_pituus_pysty")
							.getDoubleValue()
							+ (2 * ovi.getDokumentin_kentat().get(
									"karmin_pituus_pysty").getDoubleValue() + ovi
									.getDokumentin_kentat().get("ovileveys")
									.getDoubleValue())
							* ovi.getDokumentin_kentat().get("kpl")
									.getDoubleValue();

					// koosteovi.getDokumentin_kentat().get("ovileveys").setDoubleValue(koosteovileveys);
					koosteovi.getDokumentin_kentat().get("karmikpl")
							.setDoubleValue(koostekarmikpl);

					if (!"Kynnys: EI KYNNYSTƒ".equals(ovi
							.hae_kynnystieto_kokoonpanolappu())) {
						if (!Oviluonti.on_sahkopieli(ovi)) {
							double koostekynnyskpl = koosteovi
									.getDokumentin_kentat().get("kynnyskpl")
									.getDoubleValue()
									+ ovi.getDokumentin_kentat().get("kpl")
											.getDoubleValue();

							koosteovi.getDokumentin_kentat().get("kynnyskpl")
									.setDoubleValue(koostekynnyskpl);
							koosteovi.getDokumentin_kentat().get(
									"kynnyksen_pituus").setDoubleValue(
									koostekynnyksenpituus);
						}
					}

					koosteovi.getDokumentin_kentat().get("karmin_pituus_pysty")
							.setDoubleValue(koostekarmin_pituus_pysty);
					// }
				}
				// if(kynnys &&
				// koosteovi.getDokumentin_kentat().get("kynnyskpl").getDoubleValue()
				// > 0){
				ovet_koostelista.add(koosteovi);
//				if(print){
//					System.out.println("ovi lis‰tty");
//				}
				// }
				// else{
				// ovet_koostelista.add(koosteovi);
				// }
			}
		}
			
//		}
//		else if(ovilista2 != null){
////			for(String key: ovet.keySet()){
//				ovet_koostelista.addAll(ovilista2);
//				System.out.println("ovilista2: " + ovilista2.size());
////			}
//		}

		double edellisen_oven_karmisyvyys = 0;
		// System.out.println("ovet_koostelista: " + ovet_koostelista.size());
		Collections.sort(ovet_koostelista,
				Liite_karmitilauskooste_EXCEL.OVILAJITTELU2);
		for (int i = 0; i < ovet_koostelista.size(); ++i) {
			Ovi2 ovi = ovet_koostelista.get(i);
//			if(print){
//				System.out.println("ovi: " + ovi);
//			}
			double karmin_pituus_pysty = ovi.getDokumentin_kentat().get(
					"karmin_pituus_pysty").getDoubleValue();
			double kynnyksen_pituus = ovi.getDokumentin_kentat().get(
					"kynnyksen_pituus").getDoubleValue();

			// double karmisyvyyserotus = edellisen_oven_karmisyvyys -
			// ovi.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getDoubleValue();
			// if(i >0 && Math.abs(karmisyvyyserotus) > 0.1){
			// row = sheet1.createRow(++rowCount);
			// row = sheet1.createRow(++rowCount);
			// }

			row = sheet1.createRow(++rowCount);
			for (int j = 0; j < sarakkeet.size(); j++) {
				SARAKKEET_EDUX sarake = sarakkeet.get(j);
				dataCell = row.createCell(j);
				dataCell.setCellStyle(cs);

				if (sarake == SARAKKEET_EDUX.KARMITYYPPI) {
					dataCell.setCellValue(ovi.getDokumentin_kentat().get(
							"karmityyppikentta").getStringValue());
				}

				if (sarake == SARAKKEET_EDUX.OVINUMERO) {
					dataCell.setCellValue(
							ovi.getDokumentin_kentat().get("tilausnumero").getStringValue()+"/"+
							(int)ovi.getDokumentin_kentat().get(
							"nro").getDoubleValue());
				}
				if (sarake == SARAKKEET_EDUX.KARMISYVYYS) {
					dataCell.setCellValue(ovi
							.getDokumenttiin_kuulumattomat_kentat().get(
									"karmisyvyys").getDoubleValue());
				}
				if (sarake == SARAKKEET_EDUX.KARMIKPL) {
					dataCell.setCellValue((int) (ovi.getDokumentin_kentat()
							.get("karmikpl").getDoubleValue()));
				}
				if (sarake == SARAKKEET_EDUX.KYNNYSKPL) {
					dataCell.setCellValue((int) (ovi.getDokumentin_kentat()
							.get("kynnyskpl").getDoubleValue()));
				}
				if (sarake == SARAKKEET_EDUX.YHTEISPITUUS_KARMI) {
					dataCell.setCellValue((karmin_pituus_pysty / 1000));
				}
				if (sarake == SARAKKEET_EDUX.YHTEISPITUUS_KYNNYS) {
					dataCell.setCellValue((kynnyksen_pituus / 1000));
				}
			}
		}
	}

	public static Comparator<Ovi2> OVILAJITTELU2 = new Comparator<Ovi2>() {
		public int compare(Ovi2 o1, Ovi2 o2) {
			int tulos = 0;
			Double karmisyvyys1 = o1.getDokumenttiin_kuulumattomat_kentat()
					.get("karmisyvyys").getDoubleValue();
			Double karmisyvyys2 = o2.getDokumenttiin_kuulumattomat_kentat()
					.get("karmisyvyys").getDoubleValue();
			tulos = 0 - karmisyvyys1.compareTo(karmisyvyys2);
			if (tulos == 0) {
				String karmityyppi1 = o1.getDokumentin_kentat().get(
						"karmityyppikentta").getStringValue().toLowerCase();
				String karmityyppi2 = o2.getDokumentin_kentat().get(
						"karmityyppikentta").getStringValue().toLowerCase();
				tulos = karmityyppi1.compareTo(karmityyppi2);
			}
			return tulos;
		}
	};

	public enum SARAKKEET_EDUX {
		OVINUMERO("Ovitunniste"),
		KYNNYKSEN_TYYPPI("Kynnys"), KARMITYYPPI("Karmityyppi"), KARMIKPL(
				"Karmipuita yhteens‰ (kpl)"), KYNNYSKPL("Kpl"), KARMISYVYYS(
				"Karmisyvyys"), YHTEISPITUUS_KARMI("Yhteispituus (m)"), YHTEISPITUUS_KYNNYS(
				"Yhteispituus (m)");

		private final String text;

		private SARAKKEET_EDUX(final String text) {
			this.text = text;
		}

		@Override
		public String toString() {
			return text;
		}
	}
}
