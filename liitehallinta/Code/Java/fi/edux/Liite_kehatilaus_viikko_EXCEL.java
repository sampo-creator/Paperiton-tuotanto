package fi.edux;

import java.io.IOException;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.faces.context.FacesContext;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.PrintSetup;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus.DB_Ovimallikohtaiset_lasikoot;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.edux.Liite_kehatilaus_EXCEL2.Excel_rivi;
import fi.edux.Liite_kehatilaus_EXCEL2.SARAKE;
import fi.edux.Piirrettavat_muodot.Piirrettava_muoto;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;

import testipackage.Ovi2;

/**
 * Viikkokohtainen kehätilaus (Tyolaput_viikko-sivu).
 *
 * Tehty Liite_kehatilaus_EXCEL2.tulosta-metodin pohjalta samalla tavalla kuin
 * Liite_lasitilaus_viikko_EXCEL on tehty lasitilauksesta:
 *  - tiedoston nimi tulee viikosta: Kehatilaus_vko1_2027.xlsx
 *  - ovet ryhmitellään tilaussarjoittain ja jokaisen sarjan alkuun tulee sarjan nimi
 *    lihavoituna otsikkorivinä, sarjojen väliin tyhjä rivi
 *  - sarjan nimi on lisäksi jokaisella kehärivillä omassa Tilaussarja-sarakkeessaan (viimeisenä)
 *  - esitietojen Tilaussarja-rivillä on lyhyt nimi "Vk1", ei yksittäisen sarjan nimeä
 *  - esitietojen Toimitusviikko on haettua tuotantoviikkoa edeltävä viikko, esim. vko 1 / 2027 -> "53 / 2026"
 *
 * Kehien nimet, mitat, värit ja määrät lasketaan edelleen Liite_kehatilaus_EXCEL2-luokan
 * metodeilla (myös uudet kehäsäännöt), joten niihin tehdyt korjaukset ovat voimassa myös tässä.
 * Vanha Liite_kehatilaus_EXCEL2.tulosta ja vanha Työlaput-sivu toimivat kuten ennen.
 * Liite_kehatilaus_EXCEL2-luokkaan ei tarvita muutoksia.
 */
public class Liite_kehatilaus_viikko_EXCEL {

	/** Lajittelu: ensin tilaussarjan nimi, sarjan sisällä sama järjestys kuin vanhassa kehätilauksessa. */
	private static final Comparator<Ovi2> SARJA_JA_TILAUSNUMERO = new Comparator<Ovi2>() {
		public int compare(Ovi2 a, Ovi2 b) {
			int c = sarjan_nimi(a).compareToIgnoreCase(sarjan_nimi(b));
			if(c != 0){
				return c;
			}
			return Apufunktiot.Comparators.OVILAJITTELU_TILAUSNUMEROLLA2.compare(a, b);
		}
	};

	/** Oven tilaussarjan nimi (Tyolaput_viikko täyttää sen ovelle latauksessa). */
	private static String sarjan_nimi(Ovi2 ovi){
		Dokumentin_kentta k = ovi.getDokumenttiin_kuulumattomat_kentat().get("tilaussarja");
		if(k == null || k.getStringValue() == null || "".equals(k.getStringValue().trim())){
			return "-";
		}
		return k.getStringValue().trim();
	}

	/**
	 * @param ovet kehätilaukseen kuuluvat ovet (kaikki viikon valitut ovet, useasta tilaussarjasta)
	 * @param viikko tuotantoviikko, esim. "1"
	 * @param vuosi tuotantovuosi, esim. "2027"
	 */
	public static void tulosta(Vector<Ovi2> ovet, List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat, String viikko, String vuosi){
		try {
			//Sarjat omiksi ryhmikseen (sarjan nimen mukaan), sarjan sisällä tilausnumerojärjestys
			Collections.sort(ovet, SARJA_JA_TILAUSNUMERO);
			LinkedHashMap<String, Vector<Ovi2>> ovetBySarja = new LinkedHashMap<String, Vector<Ovi2>>();
			for(int i = 0; i < ovet.size(); ++i){
				Ovi2 ovi = ovet.get(i);
				String sarja = sarjan_nimi(ovi);
				Vector<Ovi2> sarjan_ovet = ovetBySarja.get(sarja);
				if(sarjan_ovet == null){
					sarjan_ovet = new Vector<Ovi2>();
					ovetBySarja.put(sarja, sarjan_ovet);
				}
				sarjan_ovet.add(ovi);
			}

			//Kehien pitää olla talossa ennen valmistusviikkoa: toimitusviikko = tuotantoviikko - 1
			//(sama laskenta kuin viikon lasitilauksessa; lomaviikot muutetaan käsin)
			String toimitusviikko = Liite_lasitilaus_viikko_EXCEL.toimitusviikko_ennen(vuosi, viikko);
			//Tiedoston nimi viikon mukaan, esim. Kehatilaus_vko1_2027.xlsx
			String workbookName = "Kehatilaus_vko" + viikko + "_" + vuosi;
			String sheetName = "Kehätilaus";
			Workbook wb = new XSSFWorkbook();
			Sheet sheet1 = wb.createSheet(sheetName);
			sheet1.getPrintSetup().setLandscape(true);

			CellStyle dateStyle = wb.createCellStyle();
			DataFormat dataFormat = wb.createDataFormat();
			dateStyle.setDataFormat(dataFormat.getFormat("m/d/yy"));

			CellStyle bold_text = wb.createCellStyle();
			Font bold_font = wb.createFont();
			bold_font.setBold(true);
			bold_text.setFont(bold_font);
			bold_text.setWrapText(true);

			//Sarjan otsikkorivi: lihavoitu, ei rivitystä
			CellStyle sarjaotsikko = wb.createCellStyle();
			Font sarjaotsikko_font = wb.createFont();
			sarjaotsikko_font.setBold(true);
			sarjaotsikko_font.setFontHeightInPoints((short) 12);
			sarjaotsikko.setFont(sarjaotsikko_font);

			int rowCount = 0;
			Cell dataCell = null;

			//ESITIEDOT (samat kuin vanhassa kehätilauksessa)
			sheet1.createFreezePane(0, 15);
			Row row = sheet1.createRow(0);

			row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(0);
			dataCell.setCellStyle(bold_text);
			dataCell.setCellValue("Tilaussarja");
			dataCell = row.createCell(1);
			dataCell.setCellValue("Vk" + viikko);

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
			dataCell.setCellValue("Välikyläntie 541");
			row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(1);
			dataCell.setCellValue("85500 Nivala");
			row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(1);
			dataCell.setCellValue("puh. 0443372299");

			row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(0);
			dataCell.setCellStyle(bold_text);
			dataCell.setCellValue("Tilauspäivämäärä");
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

			//Sarakeotsikot: samat kuin vanhassa + Tilaussarja viimeisenä
			for (int j = 0; j < SARAKE.values().length; j++) {
				dataCell = row.createCell(j);
				dataCell.setCellValue(SARAKE.values()[j].toString());
			}
			int tilaussarja_sarake = SARAKE.values().length;
			dataCell = row.createCell(tilaussarja_sarake);
			dataCell.setCellValue("Tilaussarja");

			HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId = TietokantaKasittelyHelper
					.muodosta_listasta_map_valitulla_kenttanimella(
							Asetushallinta.hae_kaikki_ovimallikohtaiset_lasikoot(), "ovimalli");

			//Uudet kehäsäännöt luetaan kerran muistiin koko viikolle
			Kehasaannot.Haku haku = new Kehasaannot.Haku(
					lasirakennetiedot_kaikki_uudet,
					lasirakennetiedot_kaikki_vanhat, lasikootByOvimalliId);

			boolean ensimmainen_sarja = true;
			for(Map.Entry<String, Vector<Ovi2>> sarjan_ovet : ovetBySarja.entrySet()){
				String sarja = sarjan_ovet.getKey();
				List<Excel_rivi> rivit = tiivista(keraa_rivit(sarjan_ovet.getValue(),
						lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat,
						lasikootByOvimalliId, haku));
				if(rivit.size() == 0){
					//sarjassa ei ole tilattavia kehiä
					continue;
				}

				//tyhjä rivi sarjojen väliin ja sarjan nimi lihavoituna otsikkoriviksi
				if(!ensimmainen_sarja){
					++rowCount;
				}
				ensimmainen_sarja = false;
				row = sheet1.createRow(++rowCount);
				dataCell = row.createCell(0);
				dataCell.setCellStyle(sarjaotsikko);
				dataCell.setCellValue(sarja);

				for(int i = 0; i < rivit.size(); ++i){
					//kirjoita_rivi_exceliin kirjoittaa riville rowCount + 1
					Liite_kehatilaus_EXCEL2.kirjoita_rivi_exceliin(sheet1, rowCount, rivit.get(i));
					++rowCount;
					sheet1.getRow(rowCount).createCell(tilaussarja_sarake).setCellValue(sarja);
				}
			}

			row = sheet1.createRow(++rowCount);
			row = sheet1.createRow(++rowCount);

			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet1);

			sheet1.setFitToPage(true);
			PrintSetup ps = sheet1.getPrintSetup();
			ps.setFitWidth((short) 1);
			ps.setFitHeight((short) 0);

			String fileName = workbookName + ".xlsx";

			FacesContext fc = FacesContext.getCurrentInstance();
			HttpServletResponse pageResponse = (HttpServletResponse) fc.getExternalContext().getResponse();
			ServletOutputStream pageOutput = pageResponse.getOutputStream();

			pageResponse.setContentType("application/x-ms-excel");
			pageResponse.setHeader("Cache-Control", "no-cache");
			pageResponse.setHeader("Content-Disposition", "inline; filename=" + fileName);
			wb.write(pageOutput);
			pageOutput.flush();
			pageOutput.close();

			fc.responseComplete();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Yhden sarjan ovien kehärivit. Sama logiikka kuin Liite_kehatilaus_EXCEL2.tulosta-metodin
	 * ovisilmukassa.
	 */
	private static List<Excel_rivi> keraa_rivit(Vector<Ovi2> ovet,
			List<Tietokantaolio> lasirakennetiedot_kaikki_uudet,
			List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat,
			HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId,
			Kehasaannot.Haku haku) {
		List<Excel_rivi> excel_rivit = new Vector<Excel_rivi>();
		for (int i = 0; i < ovet.size(); ++i) {
			Ovi2 ovi = ovet.get(i);

			List<Tietokantaolio> kayntioven_lasikoot = Liite_lasitilaus_EXCEL.hae_ovimallikohtaiset_lasikoot(ovi);
			Tietokantaolio valoaukko_asetus = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(
					ovi.getFormID() + "kayntiovi",
					TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET,
					TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET,
					TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			if (valoaukko_asetus != null) {
				kayntioven_lasikoot.clear();
				kayntioven_lasikoot.add(valoaukko_asetus);
			}
			Liite_kehatilaus_EXCEL2.tayta_kehavalinnat(kayntioven_lasikoot, ovi, "", haku);

			HashMap<String, HashMap<String, Piirrettava_muoto>> lasit_joissa_koko_muuttuva = new Piirto3(
					ovi).hae_liukuvamittaiset_lasit(ovi, kayntioven_lasikoot, null);

			// lisätään mahdollinen custom lasi levikeovella
			List<Tietokantaolio> levikeoven_lasikoot = new Vector<Tietokantaolio>();
			List<Tietokantaolio> kaikki_lasikoot = new Vector<Tietokantaolio>();
			kaikki_lasikoot.addAll(kayntioven_lasikoot);
			Tietokantaolio levikkeen_lasiaukko = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(
					ovi.getFormID() + "levike",
					TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET,
					TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET,
					TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			if (levikkeen_lasiaukko != null) {
				Liite_kehatilaus_EXCEL2.tayta_levikkeen_kehavalinnat(Arrays.asList(levikkeen_lasiaukko), ovi, haku);
				levikkeen_lasiaukko = Liite_lasitilaus_EXCEL.hae_lasirakenteet(lasirakennetiedot_kaikki_uudet,
						lasirakennetiedot_kaikki_vanhat, "levike", ovi,
						Arrays.asList(levikkeen_lasiaukko), lasikootByOvimalliId).get(0);
				levikeoven_lasikoot.add(levikkeen_lasiaukko);
				kaikki_lasikoot.addAll(levikeoven_lasikoot);
			}

			HashMap<String, Piirrettava_muoto> kayntioven_vaikeat_lasit = lasit_joissa_koko_muuttuva.get("kayntiovi");
			HashMap<String, Piirrettava_muoto> levikeoven_vaikeat_lasit = lasit_joissa_koko_muuttuva.get("levikeovi");

			// liukuvamittaiset
			for (Tietokantaolio lasikoko : kayntioven_lasikoot) {
				if (kayntioven_vaikeat_lasit != null) {
					for (Piirrettava_muoto muoto : kayntioven_vaikeat_lasit.values()) {
						String kehamitat = hae_kehakoko_vaikea_ovi(muoto, lasikoko);
						Liite_kehatilaus_EXCEL2.alusta_excel_rivin_muodostus(lasikoko, ovi, excel_rivit, kehamitat, haku);
					}
				}
			}
			for (Tietokantaolio lasikoko : levikeoven_lasikoot) {
				if (levikeoven_vaikeat_lasit != null) {
					for (Piirrettava_muoto muoto : levikeoven_vaikeat_lasit.values()) {
						String kehamitat = hae_kehakoko_vaikea_ovi(muoto, lasikoko);
						Liite_kehatilaus_EXCEL2.alusta_excel_rivin_muodostus(lasikoko, ovi, excel_rivit, kehamitat, haku);
					}
				}
			}

			for (Tietokantaolio lasikoko : kaikki_lasikoot) {
				String kehamitat = Liite_kehatilaus_EXCEL2.hae_kehakoko((DB_Ovimallikohtaiset_lasikoot) lasikoko, ovi);
				String kiinnitystyyppi = lasikoko.getDokumentin_kentat().get("kiinnitystyyppi").getStringValue();
				if (!"".equals(kiinnitystyyppi) && !"Ei valittu".equals(kiinnitystyyppi)) {
					if (!Liite_kokoonpanoluettelo_PDF.liukuvamittainen(kiinnitystyyppi)) {
						Liite_kehatilaus_EXCEL2.alusta_excel_rivin_muodostus(lasikoko, ovi, excel_rivit, kehamitat, haku);
					}
				}
			}
		}
		return excel_rivit;
	}

	/** Samanlaiset rivit yhteen kuten vanhassa kehätilauksessa (avain sisältää tilaus- ja rivinumeron). */
	private static List<Excel_rivi> tiivista(List<Excel_rivi> excel_rivit) {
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
				samanlainen_rivi.setMaara(samanlainen_rivi.getMaara() + rivi.getMaara());
			}
		}
		return excel_rivit_tiivistetty;
	}

	/** Kopio Liite_kehatilaus_EXCEL2:n private-metodista hae_kehakoko_vaikea_ovi. */
	private static String hae_kehakoko_vaikea_ovi(Piirrettava_muoto muoto, Tietokantaolio ovimallikohtainen_lasikoko) {
		double korkeus = muoto.getLasikorkeus();
		if (korkeus == 0) {
			korkeus = ovimallikohtainen_lasikoko.getDokumentin_kentat().get("lasikorkeus1").getDoubleValue();
		}
		double leveys = muoto.getLasileveys();
		return (int) (leveys) + "x" + (int) (korkeus);
	}
}
