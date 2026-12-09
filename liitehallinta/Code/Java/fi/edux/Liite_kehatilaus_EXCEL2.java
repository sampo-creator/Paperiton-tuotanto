package fi.edux;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import javax.faces.context.FacesContext;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.PrintSetup;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.xmlbeans.impl.common.SystemCache;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus.DB_Ovimallikohtaiset_lasikoot;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.edux.Formatointi;
import fi.edux.Liite_lasitilaus_EXCEL.SARAKE;
import fi.edux.Piirrettavat_muodot.Piirrettava_muoto;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;
import fi.sentatel.notesorm.Tietokantaolio.DOKUMENTIN_KENTTATYYPPI;

import testipackage.ENUMS;
import testipackage.Ovi2;
import testipackage.Oviluonti;
import testipackage.ENUMS.OVILUOKKA;
import testipackage.ENUMS.PARIOVITIETO;

public class Liite_kehatilaus_EXCEL2 {

	public enum SARAKE {
		TILAUS_JA_RIVINUMERO("Tilausnumero / rivinumero"), MERKKI("Merkki"), OVIMALLI(
				"Ovimalli"), NIMITYS("Nimitys"), AUKON_MITTA("Aukon mitta"), VARI(
				"V‰ri"), MAARA("M‰‰r‰"), VIIVAKOODI("Viivakoodi");

		private final String text;

		@Override
		public String toString() {
			return text;
		}

		private SARAKE(final String text) {
			this.text = text;
		}
	}

	//Kutsutaan Tyolaput-sivun hausta (Liitehallinta_uusi.haku, Apufunktiot.tayta_kaikki_ovet2).
	//Jos uusia kehasaantoja (Kehasaannot.java) on tehty, kehat haetaan ensin niista:
	//lasirakennetiedot ladataan talloin taalla. Jos saantoja ei ole, toimii kuten ennen.
	public static void hae_kehatiedot_varastoohjelmaa_varten(
			List<Tietokantaolio> ovet,
			HashMap<String,Tietokantaolio> varastoartikkelit_by_kehakoodi
		) {
		hae_kehatiedot_varastoohjelmaa_varten(ovet, varastoartikkelit_by_kehakoodi,
				Kehasaannot.Haku.luo_jos_saantoja());
	}

	//Kutsujalle, jolla lasirakennetiedot ovat jo muistissa (samat listat kuin lasi- ja kehatilaukselle)
	public static void hae_kehatiedot_varastoohjelmaa_varten(
			List<Tietokantaolio> ovet,
			HashMap<String,Tietokantaolio> varastoartikkelit_by_kehakoodi,
			List<Tietokantaolio> lasirakennetiedot_kaikki_uudet,
			List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat
		) {
		Kehasaannot.Haku haku = null;
		if (lasirakennetiedot_kaikki_uudet != null && lasirakennetiedot_kaikki_vanhat != null) {
			haku = new Kehasaannot.Haku(lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat, null);
		}
		hae_kehatiedot_varastoohjelmaa_varten(ovet, varastoartikkelit_by_kehakoodi, haku);
	}

	//haku == null: vain vanhat saannot
	public static void hae_kehatiedot_varastoohjelmaa_varten(
			List<Tietokantaolio> ovet,
			HashMap<String,Tietokantaolio> varastoartikkelit_by_kehakoodi,
			Kehasaannot.Haku haku
		) {
//		System.out.println("hae_kehatiedot_varastoohjelmaa_varten");
		try {
			List<Tietokantaolio> kaikki_kehavalinnat = new ArrayList<Tietokantaolio>();

			for (int i = 0; i < ovet.size(); ++i) {
				List<String> koodit = new Vector<String>();
				Ovi2 ovi = (Ovi2) ovet.get(i);

				List<Tietokantaolio> kayntioven_lasikoot = Liite_lasitilaus_EXCEL.hae_ovimallikohtaiset_lasikoot(ovi);
				Tietokantaolio valoaukko_asetus = TietokantaKasittely
						.hae_olio_nakymasta_hakusanalla(
								ovi.getFormID() + "kayntiovi",
								TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET,
								TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET,
								TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
//				Tietokantaolio valoaukko_asetus = poikkeavat_lasiaukot_map.get(ovi.getFormID() + "kayntiovi");
				if (valoaukko_asetus != null) {
					kayntioven_lasikoot.clear();
					kayntioven_lasikoot.add(valoaukko_asetus);
				}
				Liite_kehatilaus_EXCEL2.tayta_kehavalinnat(kayntioven_lasikoot,
						ovi, "", haku);

				HashMap<String, HashMap<String, Piirrettava_muoto>> lasit_joissa_koko_muuttuva = new Piirto3(
						ovi).hae_liukuvamittaiset_lasit(ovi,
						kayntioven_lasikoot, null);

				// lis‰t‰‰n mahdollinen custom lasi levikeovella
				List<Tietokantaolio> levikeoven_lasikoot = new Vector<Tietokantaolio>();
				List<Tietokantaolio> kaikki_lasikoot = new Vector<Tietokantaolio>();
				kaikki_lasikoot.addAll(kayntioven_lasikoot);
				Tietokantaolio levikkeen_lasiaukko = TietokantaKasittely
						.hae_olio_nakymasta_hakusanalla(
								ovi.getFormID() + "levike",
								TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET,
								TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET,
								TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
//				Tietokantaolio levikkeen_lasiaukko = poikkeavat_lasiaukot_map.get(ovi.getFormID() + "levike");
				if (levikkeen_lasiaukko != null) {
					Liite_kehatilaus_EXCEL2.tayta_levikkeen_kehavalinnat(Arrays
							.asList(levikkeen_lasiaukko), ovi, haku);
					levikeoven_lasikoot.add(levikkeen_lasiaukko);
					kaikki_lasikoot.addAll(levikeoven_lasikoot);
				}

				HashMap<String, Piirrettava_muoto> kayntioven_vaikeat_lasit = lasit_joissa_koko_muuttuva
						.get("kayntiovi");
				HashMap<String, Piirrettava_muoto> levikeoven_vaikeat_lasit = lasit_joissa_koko_muuttuva
						.get("levikeovi");

				// liukuvamittaiset
				for (Tietokantaolio lasikoko : kayntioven_lasikoot) {
					if (kayntioven_vaikeat_lasit != null) {
						for (Piirrettava_muoto muoto : kayntioven_vaikeat_lasit
								.values()) {
							List<Tietokantaolio> sisakehavalinnat = lasikoko
							.getVapaa_tietosisaltomap_oliolista().get("sisakeha");
							List<Tietokantaolio> ulkokehavalinnat = lasikoko
							.getVapaa_tietosisaltomap_oliolista().get("ulkokeha");
							kaikki_kehavalinnat.addAll(sisakehavalinnat);
							kaikki_kehavalinnat.addAll(ulkokehavalinnat);
						}
					}
				}
				for (Tietokantaolio lasikoko : levikeoven_lasikoot) {
					if (levikeoven_vaikeat_lasit != null) {
						for (Piirrettava_muoto muoto : levikeoven_vaikeat_lasit
								.values()) {
							List<Tietokantaolio> sisakehavalinnat = lasikoko
							.getVapaa_tietosisaltomap_oliolista().get("sisakeha");
							List<Tietokantaolio> ulkokehavalinnat = lasikoko
							.getVapaa_tietosisaltomap_oliolista().get("ulkokeha");
							kaikki_kehavalinnat.addAll(sisakehavalinnat);
							kaikki_kehavalinnat.addAll(ulkokehavalinnat);
						}
					}

				}

				for (Tietokantaolio lasikoko : kaikki_lasikoot) {
					double kpl = lasikoko.getDokumentin_kentat().get("kpl").getDoubleValue();
					String kiinnitystyyppi = lasikoko.getDokumentin_kentat()
							.get("kiinnitystyyppi").getStringValue();
					if (!"".equals(kiinnitystyyppi)
							&& !"Ei valittu".equals(kiinnitystyyppi)) {
						if (!Liite_kokoonpanoluettelo_PDF
								.liukuvamittainen(kiinnitystyyppi)) {
							List<Tietokantaolio> sisakehavalinnat = lasikoko
							.getVapaa_tietosisaltomap_oliolista().get("sisakeha");
							List<Tietokantaolio> ulkokehavalinnat = lasikoko
							.getVapaa_tietosisaltomap_oliolista().get("ulkokeha");
							for(int j = 0; j < kpl; ++j){
								kaikki_kehavalinnat.addAll(sisakehavalinnat);
								kaikki_kehavalinnat.addAll(ulkokehavalinnat);
							}
						}
					}
				}
//				System.out.println("kaikki_kehavalinnat" + kaikki_kehavalinnat.size());
				for(Tietokantaolio kehavalinta: kaikki_kehavalinnat){
					String nimi = kehavalinta.getFormID();
//					System.out.println("nimi" + nimi);
					Tietokantaolio varastoartikkeli = varastoartikkelit_by_kehakoodi.get(nimi);
//					System.out.println("varastoartikkeli" + varastoartikkeli);
					if(varastoartikkeli != null){
						String tuotekoodi = varastoartikkeli.getDokumentin_kentat().get("tuotekoodi").getStringValue();
						koodit.add(tuotekoodi);
					}
				}
				ovi.getDokumenttiin_kuulumattomat_kentat().get("varastokoodi").getListValue().addAll(koodit);
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}

	public static void tulosta(Vector<Ovi2> ovet,
			List<Tietokantaolio> lasirakennetiedot_kaikki_uudet,
			List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat) {

		try {
			Collections.sort(ovet,
					Apufunktiot.Comparators.OVILAJITTELU_TILAUSNUMEROLLA2);
			List<Tietokantaolio> tilaussarjat = TietokantaKasittely
					.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA,
							"TilaussarjatByTilaussarjaID",
							TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			HashMap<String, Tietokantaolio> tilaussarjatByTilaussarjaid = TietokantaKasittelyHelper
					.muodosta_listasta_map(tilaussarjat);
			// String tilaussarjan_nimi = "";
			String toimitusviikko = "";
			if (ovet.size() > 0) {
				toimitusviikko = ovet.get(0).hae_tuotantoviikko();
				// Tietokantaolio tilaussarja =
				// tilaussarjatByTilaussarjaid.get(ovet.get(0).getDokumentin_kentat().get("tilaussarjaid").getStringValue());
				// tilaussarjan_nimi =
				// tilaussarja.getDokumentin_kentat().get("nimi").getStringValue();
			}

			String workbookName = "Keh‰tilaus_" + Liite_kokoonpanoluettelo_PDF.hae_tilaussarja_tiivis(ovet);
			String sheetName = "Keh‰tilaus";
			// Create a new workbook object from the poi library
			Workbook wb = new XSSFWorkbook();

			// Create additional sheets using same sytnax and different sheet
			// name
			Sheet sheet1 = wb.createSheet(sheetName);
			sheet1.getPrintSetup().setLandscape(true);

			// Create helper class and styles for dates
			CellStyle dateStyle = wb.createCellStyle();
			DataFormat dataFormat = wb.createDataFormat();
			dateStyle.setDataFormat(dataFormat.getFormat("m/d/yy"));

			CellStyle bold_text = wb.createCellStyle();
			Font bold_font = wb.createFont();
			bold_font.setBold(true);
			bold_text.setFont(bold_font);
			bold_text.setWrapText(true);

			// initialize the row and cell counters
			int rowCount = 0;
			Cell dataCell = null;

			// ESITIEDOT
			sheet1.createFreezePane(0, 15);
			Row row = sheet1.createRow(0);

			row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(0);
			dataCell.setCellStyle(bold_text);
			dataCell.setCellValue("Tilaussarja");
			dataCell = row.createCell(1);
			dataCell.setCellValue(Liite_kokoonpanoluettelo_PDF
					.hae_tilaussarja(ovet));

			row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(0);
			dataCell.setCellStyle(bold_text);
			dataCell.setCellValue("Toimittaja");
			dataCell = row.createCell(1);
			dataCell.setCellValue("Konsepa OY");

			row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(0);
			dataCell.setCellStyle(bold_text);
			dataCell.setCellValue("Toimittajan osoite");
			dataCell = row.createCell(1);
			dataCell.setCellValue("Myllytie 14");
			row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(1);
			dataCell.setCellValue("63300 Alavus");
			row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(1);
			dataCell.setCellValue("puh. 050 511 2299");

			row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(0);
			dataCell.setCellStyle(bold_text);
			dataCell.setCellValue("Tilaaja");
			dataCell = row.createCell(1);
			dataCell.setCellValue("Edux-Ovet Oy");
			row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(1);
			dataCell.setCellValue("puh. 0443372299");

			row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(0);
			dataCell.setCellStyle(bold_text);
			dataCell.setCellValue("Toimitus- ja laskutusosoite");
			dataCell = row.createCell(1);
			dataCell.setCellValue("V‰likyl‰ntie 541");
			row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(1);
			dataCell.setCellValue("85500 Nivala");
			row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(1);
			dataCell.setCellValue("puh. 0443372299");

			row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(0);
			dataCell.setCellStyle(bold_text);
			dataCell.setCellValue("Tilausp‰iv‰m‰‰r‰");
			dataCell = row.createCell(1);
			Calendar tanaan_c = Calendar.getInstance();
			Date tanaan_d = tanaan_c.getTime();
			dataCell.setCellValue(Formatointi.dateformat1(tanaan_d));

			row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(0);
			dataCell.setCellStyle(bold_text);
			dataCell.setCellValue("Toimitusviikko");
			dataCell = row.createCell(1);
			dataCell.setCellValue(toimitusviikko);

			row = sheet1.createRow(++rowCount);
			row = sheet1.createRow(++rowCount);

			for (int j = 0; j < SARAKE.values().length; j++) {
				dataCell = row.createCell(j);
				dataCell.setCellValue(SARAKE.values()[j].toString());
			}

			List<Excel_rivi> excel_rivit = new Vector<Excel_rivi>();
			HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId = TietokantaKasittelyHelper
					.muodosta_listasta_map_valitulla_kenttanimella(
							Asetushallinta
									.hae_kaikki_ovimallikohtaiset_lasikoot(),
							"ovimalli");

			//Uudet kehasaannot (rakenne + Rak-nro + ovimalli + valoaukko) luetaan kerran muistiin
			Kehasaannot.Haku haku = new Kehasaannot.Haku(
					lasirakennetiedot_kaikki_uudet,
					lasirakennetiedot_kaikki_vanhat, lasikootByOvimalliId);

			for (int i = 0; i < ovet.size(); ++i) {
				Ovi2 ovi = ovet.get(i);

				List<Tietokantaolio> kayntioven_lasikoot = Liite_lasitilaus_EXCEL
						.hae_ovimallikohtaiset_lasikoot(ovi);
				Tietokantaolio valoaukko_asetus = TietokantaKasittely
						.hae_olio_nakymasta_hakusanalla(
								ovi.getFormID() + "kayntiovi",
								TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET,
								TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET,
								TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				if (valoaukko_asetus != null) {
					kayntioven_lasikoot.clear();
					kayntioven_lasikoot.add(valoaukko_asetus);
				}
				Liite_kehatilaus_EXCEL2.tayta_kehavalinnat(kayntioven_lasikoot,
						ovi, "", haku);

				HashMap<String, HashMap<String, Piirrettava_muoto>> lasit_joissa_koko_muuttuva = new Piirto3(
						ovi).hae_liukuvamittaiset_lasit(ovi,
						kayntioven_lasikoot, null);

				// lis‰t‰‰n mahdollinen custom lasi levikeovella
				List<Tietokantaolio> levikeoven_lasikoot = new Vector<Tietokantaolio>();
				List<Tietokantaolio> kaikki_lasikoot = new Vector<Tietokantaolio>();
				kaikki_lasikoot.addAll(kayntioven_lasikoot);
				Tietokantaolio levikkeen_lasiaukko = TietokantaKasittely
						.hae_olio_nakymasta_hakusanalla(
								ovi.getFormID() + "levike",
								TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET,
								TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET,
								TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				if (levikkeen_lasiaukko != null) {
					Liite_kehatilaus_EXCEL2.tayta_levikkeen_kehavalinnat(Arrays
							.asList(levikkeen_lasiaukko), ovi, haku);
					levikkeen_lasiaukko = Liite_lasitilaus_EXCEL
							.hae_lasirakenteet(lasirakennetiedot_kaikki_uudet,
									lasirakennetiedot_kaikki_vanhat, "levike",
									ovi, Arrays.asList(levikkeen_lasiaukko),
									lasikootByOvimalliId).get(0);
					levikeoven_lasikoot.add(levikkeen_lasiaukko);
					kaikki_lasikoot.addAll(levikeoven_lasikoot);
				}

				HashMap<String, Piirrettava_muoto> kayntioven_vaikeat_lasit = lasit_joissa_koko_muuttuva
						.get("kayntiovi");
				HashMap<String, Piirrettava_muoto> levikeoven_vaikeat_lasit = lasit_joissa_koko_muuttuva
						.get("levikeovi");

				// liukuvamittaiset
				for (Tietokantaolio lasikoko : kayntioven_lasikoot) {
					if (kayntioven_vaikeat_lasit != null) {
						for (Piirrettava_muoto muoto : kayntioven_vaikeat_lasit
								.values()) {
							String kehamitat = hae_kehakoko(
									(DB_Ovimallikohtaiset_lasikoot) lasikoko,
									ovi);
							kehamitat = hae_kehakoko_vaikea_ovi(muoto,
									lasikoko, ovi);
							alusta_excel_rivin_muodostus(lasikoko, ovi,
									excel_rivit, kehamitat, haku);
						}
					}
				}
				for (Tietokantaolio lasikoko : levikeoven_lasikoot) {
					if (levikeoven_vaikeat_lasit != null) {
						for (Piirrettava_muoto muoto : levikeoven_vaikeat_lasit
								.values()) {
							String kehamitat = hae_kehakoko(
									(DB_Ovimallikohtaiset_lasikoot) lasikoko,
									ovi);
							kehamitat = hae_kehakoko_vaikea_ovi(muoto,
									lasikoko, ovi);
							alusta_excel_rivin_muodostus(lasikoko, ovi,
									excel_rivit, kehamitat, haku);
						}
					}

				}

				for (Tietokantaolio lasikoko : kaikki_lasikoot) {
					String kehamitat = hae_kehakoko(
							(DB_Ovimallikohtaiset_lasikoot) lasikoko, ovi);
					String kiinnitystyyppi = lasikoko.getDokumentin_kentat()
							.get("kiinnitystyyppi").getStringValue();
					if (!"".equals(kiinnitystyyppi)
							&& !"Ei valittu".equals(kiinnitystyyppi)) {
						if (!Liite_kokoonpanoluettelo_PDF
								.liukuvamittainen(kiinnitystyyppi)) {
							alusta_excel_rivin_muodostus(lasikoko, ovi,
									excel_rivit, kehamitat, haku);
						}
					}
				}
			}

			// tiivistet‰‰n rivit
			List<Excel_rivi> excel_rivit_tiivistetty = new Vector<Excel_rivi>();
			HashMap<String, Excel_rivi> excel_rivit_mapissa = new HashMap<String, Excel_rivi>();
			for (int i = 0; i < excel_rivit.size(); ++i) {
				Excel_rivi rivi = excel_rivit.get(i);
				String avain = rivi.getTilaus_ja_rivinumero()
						+ rivi.getOvimalli() + rivi.getNimitys()
						+ rivi.getAukon_mitta() + rivi.getVari().toLowerCase();
				Excel_rivi samanlainen_rivi = excel_rivit_mapissa.get(avain);
				if (samanlainen_rivi == null) {
					excel_rivit_tiivistetty.add(rivi);
					excel_rivit_mapissa.put(avain, rivi);
				} else {
					samanlainen_rivi.setMaara(samanlainen_rivi.getMaara()
							+ rivi.getMaara());
					excel_rivit_mapissa.put(avain, samanlainen_rivi);
				}
			}

			// kirjoitetaan tiivistetyt rivit
			for (int i = 0; i < excel_rivit_tiivistetty.size(); ++i) {
				Excel_rivi rivi = excel_rivit_tiivistetty.get(i);
				kirjoita_rivi_exceliin(sheet1, rowCount, rivi);
				++rowCount;
			}

			row = sheet1.createRow(++rowCount);
			row = sheet1.createRow(++rowCount);

//			for (int j = 0; j < SARAKE.values().length; j++) {
//			sheet1.autoSizeColumn(j);
//		}
			autosize_workaround(sheet1);

			sheet1.setFitToPage(true);
			PrintSetup ps = sheet1.getPrintSetup();
			ps.setFitWidth((short) 1);
			ps.setFitHeight((short) 0);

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
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	public static void autosize_workaround(Sheet sheet){
		for (int j = 0; j <= sheet.getLastRowNum(); j++) {
			int column_width = sheet.getDefaultColumnWidth();
			for(int k = 0; k <= sheet.getLastRowNum(); ++k){
				Row row = sheet.getRow(k);
				if(row != null){
					Cell cell = row.getCell(j);
					if(cell != null){
						if(CellType.STRING.equals(cell.getCellTypeEnum())){
							String stringValue = cell.getStringCellValue();
							if(stringValue != null){
								int width = stringValue.length();
								if(width > column_width){
									column_width = width;
								}
							}
						}
					}
				}
			}
			sheet.setColumnWidth(j, (1+column_width)*256);
		}
	}

	public static void alusta_excel_rivin_muodostus(Tietokantaolio lasikoko,
			Ovi2 ovi, List<Excel_rivi> excel_rivit, String kehamitat) {
		alusta_excel_rivin_muodostus(lasikoko, ovi, excel_rivit, kehamitat, null);
	}

	public static void alusta_excel_rivin_muodostus(Tietokantaolio lasikoko,
			Ovi2 ovi, List<Excel_rivi> excel_rivit, String kehamitat,
			Kehasaannot.Haku haku) {

		List<Tietokantaolio> sisakehavalinnat = lasikoko
				.getVapaa_tietosisaltomap_oliolista().get("sisakeha");
		List<Tietokantaolio> ulkokehavalinnat = lasikoko
				.getVapaa_tietosisaltomap_oliolista().get("ulkokeha");
		if (sisakehavalinnat.size() > 0 && ulkokehavalinnat.size() > 0) {
			// t‰ytet‰‰n tiedot exceliin
			muodosta_excel_rivi(ovi, ulkokehavalinnat.get(0), sisakehavalinnat
					.get(0), lasikoko, excel_rivit, kehamitat);
		} else if (haku != null && Kehasaannot.VIRHERIVI_PUUTTUVASTA_KEHASTA) {
			// Kehaa ei loytynyt uusista eika vanhoista saannoista. Jos oven rakenteelle
			// on tehty uusia kehasaantoja, puute naytetaan tilauksella omana rivinaan,
			// jotta ovi ei jaa huomaamatta pois.
			String ovirakenneid = ovi.getDokumentin_kentat().get("ovirakenne")
					.getStringValue();
			if (haku.rakenteella_on_saantoja(ovirakenneid)) {
				muodosta_puuttuvan_kehan_rivi(ovi, excel_rivit, kehamitat);
			}
		}
	}

	public static void muodosta_puuttuvan_kehan_rivi(Ovi2 ovi,
			List<Excel_rivi> excel_rivit, String kehamitat) {
		String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero")
				.getStringValue();
		double rivinumero = ovi.getDokumentin_kentat().get("nro")
				.getDoubleValue();
		Excel_rivi rivi = new Liite_kehatilaus_EXCEL2().new Excel_rivi();
		rivi.setTilaus_ja_rivinumero(tilausnumero + " / "
				+ Formatointi.format4(rivinumero));
		rivi.setMerkki(ovi.getDokumentin_kentat().get("merkki")
				.getStringValue());
		rivi.setOvimalli(ovi.getDokumenttiin_kuulumattomat_kentat().get(
				"ovimalli").getStringValue());
		rivi.setNimitys("KEH\u00c4 PUUTTUU - lis\u00e4\u00e4 keh\u00e4s\u00e4\u00e4nt\u00f6 tai ovikohtainen keh\u00e4");
		rivi.setAukon_mitta(kehamitat);
		rivi.setVari("");
		rivi.setMaara(0);
		rivi.setViivakoodi(ovi.getDokumentin_kentat().get("viivakoodi")
				.getStringValue());
		excel_rivit.add(rivi);
	}

	public static void kirjoita_rivi_exceliin(Sheet sheet1, int rowCount,
			Excel_rivi rivi) {
		Row row = null;
		Cell dataCell = null;

		row = sheet1.createRow(++rowCount);
		// KEHƒTIEDOT
		for (int j = 0; j < SARAKE.values().length; j++) {
			SARAKE sarake = SARAKE.values()[j];
			dataCell = row.createCell(j);
			if (SARAKE.TILAUS_JA_RIVINUMERO.equals(sarake)) {
				dataCell.setCellValue(rivi.getTilaus_ja_rivinumero());
			}
			if (SARAKE.MERKKI.equals(sarake)) {
				dataCell.setCellValue(rivi.getMerkki());
			}
			if (SARAKE.OVIMALLI.equals(sarake)) {
				dataCell.setCellValue(rivi.getOvimalli());
			}
			if (SARAKE.NIMITYS.equals(sarake)) {
				dataCell.setCellValue(rivi.getNimitys());
			}
			if (SARAKE.AUKON_MITTA.equals(sarake)) {
				dataCell.setCellValue(rivi.getAukon_mitta());
			}
			if (SARAKE.VARI.equals(sarake)) {
				dataCell.setCellValue(rivi.getVari());
			}
			if (SARAKE.MAARA.equals(sarake)) {
				dataCell.setCellValue(rivi.getMaara());
			}
			if (SARAKE.VIIVAKOODI.equals(sarake)) {
				dataCell.setCellValue(rivi.getViivakoodi());
			}
		}
	}

	private static String hae_kehakoko_vaikea_ovi(Piirrettava_muoto muoto,
			Tietokantaolio ovimallikohtainen_lasikoko, Ovi2 ovi) {
		String mitat = "";
		double korkeus = muoto.getLasikorkeus();
		if (korkeus == 0) {
			korkeus = ovimallikohtainen_lasikoko.getDokumentin_kentat().get(
					"lasikorkeus1").getDoubleValue();
		}
		double leveys = muoto.getLasileveys();
		mitat = (int) (leveys) + "x" + (int) (korkeus);
		return mitat;
	}

	public static void muodosta_excel_rivi(Ovi2 ovi,
			Tietokantaolio kehavalinta_ulko, Tietokantaolio kehavalinta_sisa,
			Tietokantaolio lasikoko, List<Excel_rivi> excel_rivit,
			String kehamitat) {
		String viivakoodi = ovi.getDokumentin_kentat().get("viivakoodi").getStringValue();
		String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero")
				.getStringValue();
		String merkki = ovi.getDokumentin_kentat().get("merkki")
				.getStringValue();
		double rivinumero = ovi.getDokumentin_kentat().get("nro")
				.getDoubleValue();
		String tilaus_ja_rivinumero = tilausnumero + " / "
				+ Formatointi.format4(rivinumero);
		String ovimalli = ovi.getDokumenttiin_kuulumattomat_kentat().get(
				"ovimalli").getStringValue();
		String nimitys_sisa = kehavalinta_sisa.getDokumentin_kentat().get(
				"nimi").getStringValue();
		String nimitys_ulko = kehavalinta_ulko.getDokumentin_kentat().get(
				"nimi").getStringValue();
		if (!"--- Keh‰‰ ei tilata ---".equals(nimitys_sisa)) {
			int kehien_kappalemaara = 0;

			HashMap<String, String> varit = Apufunktiot
					.aseta_pintakasittelyvarit(ovi, true);
			String sisavari = varit.get("sisavari");
			String ulkovari = varit.get("ulkovari");

			kehien_kappalemaara = (int) (lasikoko.getDokumentin_kentat().get(
					"kpl").getDoubleValue() * ovi.getDokumentin_kentat().get(
					"kpl").getDoubleValue());
			if (ovi.getPariovitieto().equals(PARIOVITIETO.TASAJAKOINEN_PARIOVI)) {
				kehien_kappalemaara = kehien_kappalemaara * 2;
			}

			if (sisavari.equals(ulkovari) && nimitys_sisa.equals(nimitys_ulko)) {
				Excel_rivi rivi = new Liite_kehatilaus_EXCEL2().new Excel_rivi();
				rivi.setTilaus_ja_rivinumero(tilaus_ja_rivinumero);
				rivi.setMerkki(merkki);
				rivi.setOvimalli(ovimalli);
				rivi.setNimitys(nimitys_ulko);
				rivi.setAukon_mitta(kehamitat);
				rivi.setVari(varit.get("ulkovari"));
				rivi.setMaara(kehien_kappalemaara * 2);
				rivi.setViivakoodi(viivakoodi);
				excel_rivit.add(rivi);
			} else {
				// ulkov‰ri
				Excel_rivi rivi_ulko = new Liite_kehatilaus_EXCEL2().new Excel_rivi();
				rivi_ulko.setTilaus_ja_rivinumero(tilaus_ja_rivinumero);
				rivi_ulko.setMerkki(merkki);
				rivi_ulko.setOvimalli(ovimalli);
				rivi_ulko.setNimitys(nimitys_ulko);
				rivi_ulko.setAukon_mitta(kehamitat);
				rivi_ulko.setVari(ulkovari);
				rivi_ulko.setMaara(kehien_kappalemaara);
				rivi_ulko.setViivakoodi(viivakoodi);
				excel_rivit.add(rivi_ulko);

				// sis‰v‰ri
				Excel_rivi rivi_sisa = new Liite_kehatilaus_EXCEL2().new Excel_rivi();
				rivi_sisa.setTilaus_ja_rivinumero(tilaus_ja_rivinumero);
				rivi_sisa.setMerkki(merkki);
				rivi_sisa.setOvimalli(ovimalli);
				rivi_sisa.setNimitys(nimitys_sisa);
				rivi_sisa.setAukon_mitta(kehamitat);
				rivi_sisa.setVari(sisavari);
				rivi_sisa.setMaara(kehien_kappalemaara);
				rivi_sisa.setViivakoodi(viivakoodi);
				excel_rivit.add(rivi_sisa);
			}
		}
	}

	private static Tietokantaolio hae_kehavalinnat(Ovi2 ovi,
			Tietokantaolio lasiaukko, String avain, String tyyppi,
			Kehasaannot.Haku haku) {
		String ovirakenneid = ovi.getDokumentin_kentat().get("ovirakenne")
				.getStringValue();
		String turvalasi = "Ei";
		if (ovi.getDokumentin_kentat().get("lasivahvuus").getDoubleValue() > 5.9999
				&& OVILUOKKA.PANEELIOVI.equals(ovi.getOviluokka())) {
			turvalasi = "Kyll‰";
		}
	String avautumissuunta = "";
		if (ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli")
				.getStringValue().contains("sis‰‰n")) {
			avautumissuunta = "sis‰‰n";
		}

		String hakusana = Keha_asetukset.muodosta_hakusana(turvalasi,
				avautumissuunta);

		boolean etsi_vain_yleisesta_saannosta = false;
		// tarkistetaan ovikohtainen keh‰asetus
		if ("levikkeen_keha".equals(tyyppi)) {
			Tietokantaolio keha_asetus = TietokantaKasittely
					.hae_olio_nakymasta_hakusanalla(
							ovi.getFormID() + "levike",
							TIETOKANTALUOKKA.OVIKOHTAISET_KEHATIEDOT,
							TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_KEHATIEDOT,
							TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			if (keha_asetus != null) {
				String kehavaihtoehtoid = keha_asetus.getDokumentin_kentat()
						.get(avain + "keha").getStringValue();
				Tietokantaolio kehavaihtoehto = TietokantaKasittely
						.hae_olio_nakymasta_hakusanalla(
								kehavaihtoehtoid,
								TIETOKANTALUOKKA.KEHAVAIHTOEHTO,
								"Kehavaihtoehdot",
								TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				if (kehavaihtoehto != null) {
					return kehavaihtoehto;
				} else {
					etsi_vain_yleisesta_saannosta = true;
				}
			}
		}

		// UUDET KEHASAANNOT: rakenne + Rak-nro (+ ovimalli) (+ valoaukko), ks. Kehasaannot.java.
		// Ovikohtainen kehapoikkeus menee edelle (tarkistetaan hae_keha-metodissa).
		// Jos saantoa ei loydy, jatketaan vanhoilla valoaukkokohtaisilla ja yleisilla saannoilla.
		if (haku != null) {
			String kaynti_tai_levikeovi = "kayntiovi";
			if ("levikkeen_keha".equals(tyyppi)) {
				kaynti_tai_levikeovi = "levike";
			}
			Tietokantaolio saannon_keha = haku.hae_keha(ovi, lasiaukko, avain,
					kaynti_tai_levikeovi, etsi_vain_yleisesta_saannosta);
			if (saannon_keha != null) {
				return saannon_keha;
			}
		}

		Tietokantaolio ovimallin_kehatiedot = TietokantaKasittely
				.hae_olio_nakymasta_hakusanalla(
						lasiaukko.getFormID(),
						TIETOKANTALUOKKA.OVIMALLIKOHTAISET_KEHATIEDOT,
						TietokantaluokatTuotannon_ohjaus.VIEW_OVIMALLIKOHTAISET_KEHATIEDOT,
						TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		Tietokantaolio poikkeava_kehatieto = TietokantaKasittely
				.hae_olio_nakymasta_hakusanalla(
						ovi.getFormID() + "kayntiovi",
						TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET,
						TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_KEHATIEDOT,
						TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		if (poikkeava_kehatieto != null) {
			ovimallin_kehatiedot = poikkeava_kehatieto;
		}

		ovimallin_kehatiedot = Keha_asetukset
				.hae_kehatieto_tarkasta_tai_yleisesta_saannosta(tyyppi, ovi,
						lasiaukko, ovimallin_kehatiedot, avain, hakusana,
						ovirakenneid, turvalasi, avautumissuunta,
						etsi_vain_yleisesta_saannosta);

		// jos ovella on tavallisesta poikkeava lasiaukko
		String lukittu_kehavaihtoehto = ovimallin_kehatiedot
				.getDokumenttiin_kuulumattomat_kentat().get(avain + "keha")
				.getStringValue();
		if (!"".equals(lukittu_kehavaihtoehto)) {
			return TietokantaKasittely.hae_olio_nakymasta_hakusanalla(
					lukittu_kehavaihtoehto, TIETOKANTALUOKKA.KEHAVAIHTOEHTO,
					"Kehavaihtoehdot",
					TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		}

		if (TietokantaKasittely.hae_kayttajanimi_effective().toLowerCase()
				.contains("iisakki")) {
		}
		if (ovimallin_kehatiedot != null) {
			Dokumentin_kentta kehat_rakenteittain = ovimallin_kehatiedot
					.getDokumentin_kentat().get(avain + hakusana);
			for (String keha_rakenteen_perusteella : kehat_rakenteittain
					.getListValue()) {
				if (keha_rakenteen_perusteella.contains(ovirakenneid)) {
					int aloitusindeksi = keha_rakenteen_perusteella
							.indexOf("|") + 1;
					int lopetusindeksi = keha_rakenteen_perusteella.length();
					String kehavaihtoehtoid = keha_rakenteen_perusteella
							.substring(aloitusindeksi, lopetusindeksi);
					Tietokantaolio kehavaihtoehto = TietokantaKasittely
							.hae_olio_nakymasta_hakusanalla(
									kehavaihtoehtoid,
									TIETOKANTALUOKKA.KEHAVAIHTOEHTO,
									"Kehavaihtoehdot",
									TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
					return kehavaihtoehto;
				}
			}
		}
		return null;
	}

	public static void tayta_levikkeen_kehavalinnat(
			List<Tietokantaolio> lasikoot, Ovi2 ovi) {
		tayta_kehavalinnat(lasikoot, ovi, "levikkeen_keha", null);
	}

	public static void tayta_levikkeen_kehavalinnat(
			List<Tietokantaolio> lasikoot, Ovi2 ovi, Kehasaannot.Haku haku) {
		tayta_kehavalinnat(lasikoot, ovi, "levikkeen_keha", haku);
	}

	//Vanha signatuuri: vain vanhat saannot (kaytossa mm. lasitilauksessa)
	public static void tayta_kehavalinnat(List<Tietokantaolio> lasikoot,
			Ovi2 ovi, String tyyppi) {
		tayta_kehavalinnat(lasikoot, ovi, tyyppi, null);
	}

	//haku != null: uudet kehasaannot katsotaan ensin, vanhat saannot varalla
	public static void tayta_kehavalinnat(List<Tietokantaolio> lasikoot,
			Ovi2 ovi, String tyyppi, Kehasaannot.Haku haku) {
		for (Tietokantaolio lasikoko : lasikoot) {
			for (String avain : Arrays.asList("sisa", "ulko")) {
				Tietokantaolio kehavalinta = Liite_kehatilaus_EXCEL2
						.hae_kehavalinnat(ovi, lasikoko, avain, tyyppi, haku);
				// keh‰n vaihto v‰rin tai palotiivisteen mukaan (ks. Kehasaannot.Vaihto),
				// koskee sek‰ uusien ett‰ vanhojen s‰‰ntˆjen antamaa keh‰‰
				if (haku != null) {
					kehavalinta = haku.vaihda_keha(ovi, lasikoko, kehavalinta, avain,
							"levikkeen_keha".equals(tyyppi) ? "levike" : "kayntiovi");
				}
				// riitt‰‰ ett‰ jollekin oven valoaukkodokumenteista on
				// m‰‰ritetty keh‰valinta
				List<Tietokantaolio> kehavalinta_listana = new Vector<Tietokantaolio>();
				if (kehavalinta != null) {
					kehavalinta_listana = Arrays.asList(kehavalinta);
				}
				lasikoko.getVapaa_tietosisaltomap_oliolista().put(
						avain + "keha", kehavalinta_listana);
			}
		}
	}

	public static String hae_kehakoko_kappalemaaralla_vaikea_ovi(
			Piirrettava_muoto muoto,
			DB_Ovimallikohtaiset_lasikoot ovimallikohtainen_lasikoko, Ovi2 ovi) {
		String mitat = "";
		double kpl = ovimallikohtainen_lasikoko.getDokumentin_kentat().get(
				"kpl").getDoubleValue();
		if (ENUMS.PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi
				.getPariovitieto())) {
			kpl = kpl * 2;
		}
		double korkeus = muoto.getLasikorkeus();
		if (korkeus == 0) {
			korkeus = ovimallikohtainen_lasikoko.getDokumentin_kentat().get(
					"lasikorkeus1").getDoubleValue();
		}
		double leveys = muoto.getLasileveys();
		mitat = (int) (leveys) + "x" + (int) (korkeus);
		mitat = mitat + ", " + (int) (kpl) + "kpl";
		return mitat;
	}

	public static String hae_kehakoko_kappalemaaralla(
			DB_Ovimallikohtaiset_lasikoot ovimallikohtainen_lasikoko, Ovi2 ovi) {

		String mitat = "";
		if (ovimallikohtainen_lasikoko != null) {
			String kiinnitystyyppi = ovimallikohtainen_lasikoko
					.getDokumentin_kentat().get("kiinnitystyyppi")
					.getStringValue();
			double kpl = ovimallikohtainen_lasikoko.getDokumentin_kentat().get(
					"kpl").getDoubleValue();

			if ("puolipyorea_lasi".equals(kiinnitystyyppi)) {
				double halkaisija = ovimallikohtainen_lasikoko
						.getDokumentin_kentat().get("halkaisija")
						.getDoubleValue();
				mitat = (int) (halkaisija) + "x" + (int) (halkaisija / 2);
			} else if ("pyorea_lasi".equals(kiinnitystyyppi)) {
				double halkaisija = ovimallikohtainen_lasikoko
						.getDokumentin_kentat().get("halkaisija")
						.getDoubleValue();
				mitat = "ÿ" + (int) (halkaisija);
			} else if ("karmissa_kiinni".equals(kiinnitystyyppi)) {
				double ovilehden_leveys = ovi.getDokumentin_kentat().get(
						"ovilehden_leveys").getDoubleValue();
				double pystyrunkopuun_leveys = ovi.getDokumentin_kentat().get(
						"runkopuun_leveys_pystypuu").getDoubleValue();
				double korkeus = ovi.getDokumentin_kentat().get(
						"lasiaukkokorkeus").getDoubleValue();
				double leveys = ovilehden_leveys - 2 * pystyrunkopuun_leveys;
				mitat = (int) (leveys) + "x" + (int) (korkeus);
			} else {
				double korkeus = ovimallikohtainen_lasikoko
						.getDokumentin_kentat().get("lasikorkeus1")
						.getDoubleValue();
				double leveys = ovimallikohtainen_lasikoko
						.getDokumentin_kentat().get("lasileveys1")
						.getDoubleValue();
				mitat = (int) (leveys) + "x" + (int) (korkeus);
			}
			;
			if (ENUMS.PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi
					.getPariovitieto())) {
				kpl = kpl * 2;
			}
			mitat = mitat + ", " + (int) (kpl) + "kpl";
		}

		return mitat;
	}

	public static String hae_kehakoko(
			DB_Ovimallikohtaiset_lasikoot ovimallikohtainen_lasikoko, Ovi2 ovi) {

		String kiinnitystyyppi = ovimallikohtainen_lasikoko
				.getDokumentin_kentat().get("kiinnitystyyppi").getStringValue();
		String mitat = "";

		if ("puolipyorea_lasi".equals(kiinnitystyyppi)) {
			double halkaisija = ovimallikohtainen_lasikoko
					.getDokumentin_kentat().get("halkaisija").getDoubleValue();
			mitat = (int) (halkaisija) + "x" + (int) (halkaisija / 2);
		} else if ("pyorea_lasi".equals(kiinnitystyyppi)) {
			double halkaisija = ovimallikohtainen_lasikoko
					.getDokumentin_kentat().get("halkaisija").getDoubleValue();
			mitat = "ÿ" + (int) (halkaisija);
		} else if ("karmissa_kiinni".equals(kiinnitystyyppi)) {
			double ovilehden_leveys = ovi.getDokumentin_kentat().get(
					"ovilehden_leveys").getDoubleValue();
			double pystyrunkopuun_leveys = ovi.getDokumentin_kentat().get(
					"runkopuun_leveys_pystypuu").getDoubleValue();
			double korkeus = ovi.getDokumentin_kentat().get("lasiaukkokorkeus")
					.getDoubleValue();
			double leveys = ovilehden_leveys - 2 * pystyrunkopuun_leveys;
			mitat = (int) (leveys) + "x" + (int) (korkeus);
		} else {
			double korkeus = ovimallikohtainen_lasikoko.getDokumentin_kentat()
					.get("lasikorkeus1").getDoubleValue();
			double leveys = ovimallikohtainen_lasikoko.getDokumentin_kentat()
					.get("lasileveys1").getDoubleValue();
			mitat = (int) (leveys) + "x" + (int) (korkeus);
		}
		;
		return mitat;
	}
	
//	public static void hae_kehatiedot(List<Tietokantaolio> lasikoot){
//		f
//	}

	public static void log(String text) {
		// System.out.println(Liite_kehatilaus_EXCEL.class.getName() + ": " +
		// text);
	}

	public class Excel_rivi implements Serializable {
		private static final long serialVersionUID = 1L;

		private String tilaus_ja_rivinumero;
		private String ovimalli;
		private String nimitys;
		private String aukon_mitta;
		private String merkki;
		private String vari;
		private String viivakoodi;
		private double maara;

		public String getViivakoodi() {
			if (viivakoodi == null) {
				viivakoodi = "";
			}
			return viivakoodi;
		}

		public void setViivakoodi(String viivakoodi) {
			this.viivakoodi = viivakoodi;
		}

		public String getVari() {
			if (vari == null) {
				vari = "";
			}
			return vari;
		}

		public void setVari(String vari) {
			this.vari = vari;
		}

		public String getMerkki() {
			if (merkki == null) {
				merkki = "";
			}
			return merkki;
		}

		public void setMerkki(String merkki) {
			this.merkki = merkki;
		}

		public String getTilaus_ja_rivinumero() {
			if (tilaus_ja_rivinumero == null) {
				tilaus_ja_rivinumero = "";
			}
			return tilaus_ja_rivinumero;
		}

		public void setTilaus_ja_rivinumero(String tilaus_ja_rivinumero) {
			this.tilaus_ja_rivinumero = tilaus_ja_rivinumero;
		}

		public String getOvimalli() {
			if (ovimalli == null) {
				ovimalli = "";
			}
			return ovimalli;
		}

		public void setOvimalli(String ovimalli) {
			this.ovimalli = ovimalli;
		}

		public String getNimitys() {
			if (nimitys == null) {
				nimitys = "";
			}
			return nimitys;
		}

		public void setNimitys(String nimitys) {
			this.nimitys = nimitys;
		}

		public String getAukon_mitta() {
			if (aukon_mitta == null) {
				aukon_mitta = "";
			}
			return aukon_mitta;
		}

		public void setAukon_mitta(String aukon_mitta) {
			this.aukon_mitta = aukon_mitta;
		}

		public double getMaara() {
			return maara;
		}

		public void setMaara(double maara) {
			this.maara = maara;
		}

		public Excel_rivi() {
			super();
			// TODO Auto-generated constructor stub
		}

	}
}