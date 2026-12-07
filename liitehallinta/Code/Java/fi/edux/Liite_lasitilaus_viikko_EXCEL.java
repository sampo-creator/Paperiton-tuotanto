package fi.edux;

import java.io.IOException;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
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
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.edux.Piirrettavat_muodot.Piirrettava_muoto;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;

import testipackage.Ovi2;
import testipackage.ENUMS.OVILUOKKA;
import testipackage.ENUMS.PARIOVITIETO;
import testipackage.ENUMS.RAKENNE;

/**
 * Viikkokohtainen lasitilaus (Tyolaput_viikko-sivu).
 *
 * Kopio Liite_lasitilaus_EXCEL.tulosta-metodista (tuotantoversio 26.11.2026) kahdella erolla:
 *  - tiedoston nimi tulee viikosta: Lasitilaus_vko48_2026.xlsx
 *  - ovet ryhmitell‰‰n tilaussarjoittain ja jokaisen sarjan alkuun tulee sarjan nimi otsikkoriviksi
 *  - sarjan nimi on lis‰ksi jokaisella lasirivill‰ omassa sarakkeessaan (viimeisen‰), jotta sen saa tarraan
 *  - esitietojen Tilaussarja-rivill‰ on lyhyt nimi "Vk51" / "Vk51 POA", ei sarjojen luetteloa
 *  - esitietojen Toimitusviikko on tuotantoviikkoa edelt‰v‰ viikko (lasit talossa ennen valmistusta)
 *
 * Lasien mitat, rakenteet ja rivien sis‰ltˆ lasketaan edelleen Liite_lasitilaus_EXCEL-luokan
 * metodeilla, joten niihin tehdyt korjaukset (esim. 2-lehtinen POA) ovat voimassa myˆs t‰ss‰.
 * Vanha Liite_lasitilaus_EXCEL.tulosta ja vanha Tyˆlaput-sivu toimivat kuten ennen.
 *
 * Vaatii yhden muutoksen Liite_lasitilaus_EXCEL-luokkaan: metodin hae_lasikoko_vaikea_ovi
 * n‰kyvyys private -> pakettin‰kyv‰ (poistetaan sana "private").
 */
public class Liite_lasitilaus_viikko_EXCEL {

	/** Lajittelu: ensin tilaussarjan nimi, sarjan sis‰ll‰ sama j‰rjestys kuin vanhassa lasitilauksessa. */
	private static final Comparator<Ovi2> SARJA_JA_TILAUSNUMERO = new Comparator<Ovi2>() {
		public int compare(Ovi2 a, Ovi2 b) {
			int c = sarjan_nimi(a).compareToIgnoreCase(sarjan_nimi(b));
			if(c != 0){
				return c;
			}
			return Apufunktiot.Comparators.OVILAJITTELU_TILAUSNUMEROLLA2.compare(a, b);
		}
	};

	/** Oven tilaussarjan nimi (Tyolaput_viikko t‰ytt‰‰ sen ovelle latauksessa). */
	private static String sarjan_nimi(Ovi2 ovi){
		Dokumentin_kentta k = ovi.getDokumenttiin_kuulumattomat_kentat().get("tilaussarja");
		if(k == null || k.getStringValue() == null || "".equals(k.getStringValue().trim())){
			return "-";
		}
		return k.getStringValue().trim();
	}

	/**
	 * Esitietojen Tilaussarja-rivin lyhyt nimi, joka mahtuu lasin tarraan: "Vk51",
	 * tai "Vk51 POA" kun kaikki tilauksen ovet ovat parvekeovia.
	 * Yksitt‰isen rivin sarja on omassa Tilaussarja-sarakkeessaan.
	 */
	private static String tilauksen_nimi(Vector<Ovi2> ovet, String viikko){
		boolean kaikki_poa = ovet.size() > 0;
		for(int i = 0; i < ovet.size(); ++i){
			if(!OVILUOKKA.PARVEKEOVI.equals(ovet.get(i).getOviluokka())){
				kaikki_poa = false;
				break;
			}
		}
		return "Vk" + viikko + (kaikki_poa ? " POA" : "");
	}

	/**
	 * Tilauksen toimitusviikko tekstin‰ "viikko / vuosi": tuotantoviikkoa edelt‰v‰ ISO-viikko,
	 * koska tavaran pit‰‰ olla talossa ennen valmistusviikkoa. Vuodenvaihde huomioidaan:
	 * tuotantoviikko 1 / 2027 -> toimitus 53 / 2026 (tai 52, jos vuodessa on 52 viikkoa).
	 * Sama laskenta kuin Automaattisarjoitus.tuotantoviikko (toimitusviikko -> tuotantoviikko).
	 * Jos arvoja ei voi tulkita numeroiksi, palautetaan ne sellaisinaan.
	 * K‰ytet‰‰n myˆs viikon keh‰tilauksessa (Liite_kehatilaus_viikko_EXCEL).
	 */
	static String toimitusviikko_ennen(String tuotantovuosi, String tuotantoviikko){
		try{
			int viikko = Integer.parseInt(tuotantoviikko.trim());
			int vuosi = Integer.parseInt(tuotantovuosi.trim());
			--viikko;
			if(viikko < 1){
				--vuosi;
				//28.12. kuuluu aina vuoden viimeiseen ISO-viikkoon
				Calendar k = Calendar.getInstance();
				k.setFirstDayOfWeek(Calendar.MONDAY);
				k.setMinimalDaysInFirstWeek(4);
				k.clear();
				k.set(vuosi, Calendar.DECEMBER, 28);
				viikko = k.get(Calendar.WEEK_OF_YEAR);
			}
			return viikko + " / " + vuosi;
		}
		catch(Exception e){
			return tuotantoviikko + " / " + tuotantovuosi;
		}
	}

	/**
	 * @param ovet lasilliset ovet (kaikki viikon valitut ovet, useasta tilaussarjasta)
	 * @param viikko tuotantoviikko, esim. "48"
	 * @param vuosi tuotantovuosi, esim. "2026"
	 */
	public static void tulosta(Vector<Ovi2> ovet, List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat, String viikko, String vuosi){
		try {
			//Sarjat omiksi ryhmikseen (sarjan nimen mukaan), sarjan sis‰ll‰ tilausnumeroj‰rjestys
			Collections.sort(ovet, SARJA_JA_TILAUSNUMERO);
			//Lasien pit‰‰ olla talossa ennen valmistusviikkoa: toimitusviikko = tuotantoviikko - 1
			//(lomaviikkojen poikkeukset muutetaan edelleen Exceliin k‰sin)
			String toimitusviikko = toimitusviikko_ennen(vuosi, viikko);

			//Tiedoston nimi viikon mukaan, esim. Lasitilaus_vko48_2026.xlsx
			String workbookName = "Lasitilaus_vko" + viikko + "_" + vuosi;
			//Haku valikkovalinnoille (kerrostaso-oven lasivahvuus -> Lasivalinta POA -> lasirakenne)
			Liite_lasitilaus_EXCEL.Lasirakennehaku lasirakennehaku = new Liite_lasitilaus_EXCEL.Lasirakennehaku(lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat);

			String sheetName = "Lasitilaus";
			//Create a new workbook object from the poi library
			Workbook wb = new XSSFWorkbook();
			//Create additional sheets using same sytnax and different sheet name
			Sheet sheet1 = wb.createSheet(sheetName);
			sheet1.getPrintSetup().setLandscape(true);
			 
			//Create helper class and styles for dates
			CellStyle dateStyle = wb.createCellStyle();
			DataFormat dataFormat = wb.createDataFormat();
			dateStyle.setDataFormat(dataFormat.getFormat("m/d/yy"));
			 
			CellStyle bold_text = wb.createCellStyle();
			Font bold_font = wb.createFont();
			bold_font.setBold(true);
			bold_text.setFont(bold_font);
			bold_text.setWrapText(true);

			//Sarjan otsikkorivi: lihavoitu, ei rivityst‰
			CellStyle sarjaotsikko = wb.createCellStyle();
			Font sarjaotsikko_font = wb.createFont();
			sarjaotsikko_font.setBold(true);
			sarjaotsikko_font.setFontHeightInPoints((short) 12);
			sarjaotsikko.setFont(sarjaotsikko_font);


			//initialize the row and cell counters
			int rowCount=0;
			Cell dataCell = null;
			
			//ESITIEDOT
			sheet1.createFreezePane(0,15);
			Row row = sheet1.createRow(0);
	        
			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Tilaussarja");
	        dataCell = row.createCell(1);
	        dataCell.setCellValue(tilauksen_nimi(ovet, viikko));
			
	        
			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Toimittaja");
	        dataCell = row.createCell(1);
	        dataCell.setCellValue("Best Glass Oy");
	        
			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Toimittajan osoite");
	        dataCell = row.createCell(1);
	        dataCell.setCellValue("Pajatie 23");
			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(1);
	        dataCell.setCellValue("85500 Nivala");
			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(1);
	        dataCell.setCellValue("puh. 0400605993");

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
	        dataCell.setCellValue("V\u00e4likyl\u00e4ntie 541");
			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(1);
	        dataCell.setCellValue("85500 Nivala");
			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(1);
	        dataCell.setCellValue("puh. 0443372299");

			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Tilausp\u00e4iv\u00e4m\u00e4\u00e4r\u00e4");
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
			
			
			List<Liite_lasitilaus_EXCEL.SARAKE> sarakkeet = Arrays.asList(Liite_lasitilaus_EXCEL.SARAKE.TILAUS_JA_RIVINUMERO, Liite_lasitilaus_EXCEL.SARAKE.MERKKI, Liite_lasitilaus_EXCEL.SARAKE.MITAT, Liite_lasitilaus_EXCEL.SARAKE.ELEMENTIN_RAKENNE, Liite_lasitilaus_EXCEL.SARAKE.RAK_NRO, Liite_lasitilaus_EXCEL.SARAKE.KPL, Liite_lasitilaus_EXCEL.SARAKE.VIIVAKOODI);
			
			
			for(int j = 0 ; j < sarakkeet.size() ; j++){
		        dataCell = row.createCell(j);
		        dataCell.setCellValue(sarakkeet.get(j).toString());
			}
			//Tilaussarja omana sarakkeenaan viimeisen‰ (Viivakoodin j‰lkeen), jotta sen saa lasin tarraan
			dataCell = row.createCell(sarakkeet.size());
			dataCell.setCellValue("Tilaussarja");
			row = sheet1.createRow(++rowCount);
			String edellinen_tilausnumero = "";
			String edellinen_sarja = null;

			HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(Asetushallinta.hae_kaikki_ovimallikohtaiset_lasikoot(), "ovimalli");

//			HashMap<String, Valinta> valinnat = TietokantaKasittelyCustom.hae_otsikot2();
			for(int i = 0; i < ovet.size(); ++i){
				Ovi2 ovi = ovet.get(i);
	    		double lasiaukkokorkeus = ovi.getDokumentin_kentat().get("lasiaukkokorkeus").getDoubleValue();
	    		//sivuutetaan umpipoa
				if(RAKENNE.POA_UA.equals(ovi.getRakenne()) && lasiaukkokorkeus < 0.1){
					continue;
				}

//				new Piirto3().alusta_kytketty_ovi(ovi);


//				ovi.getDokumentin_kentat().get("pariovi").setStringValue("levikkeellinen ovi, k‰yntiovi|oikea");
//				ovi.getDokumentin_kentat().get("ovileveys").setDoubleValue(1490);
//				ovi.getDokumentin_kentat().get("levike").setStringValue("9");
//				Oviluonti.tayta_ovitiedot(ovi);
//				ovi.getDokumenttiin_kuulumattomat_kentat().get("lasitus").setStringValue("kirkas");
				
				
				String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();

				//Sarjan vaihtuessa: tyhj‰ rivi v‰liin ja sarjan nimi otsikkoriviksi
				String sarja = sarjan_nimi(ovi);
				if(edellinen_sarja == null || !sarja.equals(edellinen_sarja)){
					if(edellinen_sarja != null){
						row = sheet1.createRow(++rowCount);
					}
					dataCell = row.createCell(0);
					dataCell.setCellStyle(sarjaotsikko);
					dataCell.setCellValue(sarja);
					row = sheet1.createRow(++rowCount);
					edellinen_sarja = sarja;
					//otsikon ja sarjan ensimm‰isen tilauksen v‰liin ei tyhj‰‰ rivi‰
					edellinen_tilausnumero = tilausnumero;
				}

				double rivinumero = ovi.getDokumentin_kentat().get("nro").getDoubleValue();
				String tilaus_ja_rivinumero = tilausnumero + " / " + Formatointi.format4(rivinumero);
				List<Tietokantaolio> kayntioven_lasikoot = Liite_lasitilaus_EXCEL.hae_ovimallikohtaiset_lasikoot(ovi);
				Tietokantaolio valoaukko_asetus = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(ovi.getFormID() + "kayntiovi", TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				if(valoaukko_asetus != null){
					kayntioven_lasikoot.clear();
					kayntioven_lasikoot.add(valoaukko_asetus);
				}
//				HashMap<String, HashMap<String, Piirrettava_muoto>> lasit_joissa_koko_muuttuva =  new Piirto3(ovi).hae_liukuvamittaiset_lasit(ovi, lasikoot);
				Tietokantaolio levikkeen_lasiaukko = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(ovi.getFormID() + "levike", TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
//				System.out.println(ovi.getFormID() + "levike");
//				System.out.println("levikkeen_lasiaukko: " + levikkeen_lasiaukko);
				if(levikkeen_lasiaukko == null && OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka()) && PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())){
					levikkeen_lasiaukko = Liite_kokoonpanoluettelo_PDF.hae_parvekeovelle_lasiaukko_kayntiovelta(lasikootByOvimalliId, levikkeen_lasiaukko, ovi);
				}
				
//				System.out.println("levikkeen_lasiaukko: " + levikkeen_lasiaukko);
				HashMap<String, HashMap<String, Piirrettava_muoto>> lasit_joissa_koko_muuttuva = new Piirto3(ovi).hae_liukuvamittaiset_lasit(ovi, kayntioven_lasikoot, levikkeen_lasiaukko);

				//lis‰t‰‰n mahdollinen custom lasi levikeovella
				List<Tietokantaolio> levikeoven_lasikoot = new Vector<Tietokantaolio>();
				List<Tietokantaolio> kaikki_lasikoot = new Vector<Tietokantaolio>();
				kaikki_lasikoot.addAll(kayntioven_lasikoot);
				if(levikkeen_lasiaukko != null){
					Liite_kehatilaus_EXCEL2.tayta_levikkeen_kehavalinnat(Arrays.asList(levikkeen_lasiaukko), ovi);
					levikkeen_lasiaukko = Liite_lasitilaus_EXCEL.hae_lasirakenteet(lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat,"levike", ovi, Arrays.asList(levikkeen_lasiaukko), lasikootByOvimalliId).get(0);
					levikeoven_lasikoot.add(levikkeen_lasiaukko);
					kaikki_lasikoot.addAll(levikeoven_lasikoot);
				}
				
				HashMap<String, Piirrettava_muoto> kayntioven_vaikeat_lasit = lasit_joissa_koko_muuttuva.get("kayntiovi");
				HashMap<String, Piirrettava_muoto> levikeoven_vaikeat_lasit = lasit_joissa_koko_muuttuva.get("levikeovi");
//				System.out.println("kayntioven_vaikeat_lasit: " + kayntioven_vaikeat_lasit);
//				System.out.println("levikeoven_vaikeat_lasit: " + levikeoven_vaikeat_lasit);
				
				kayntioven_lasikoot = Liite_lasitilaus_EXCEL.hae_lasirakenteet(lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat,"kayntiovi", ovi, kayntioven_lasikoot, lasikootByOvimalliId);
				
				//tee levikkeelle oma funktio!
//				levikeoven_lasikoot = Liite_lasitilaus_EXCEL.hae_lasirakenteet(ovi, levikeoven_lasikoot);

				
				//kytketylle lasitiedot tulevat aivan omalla tavalla
				if(RAKENNE.KYTKETTY.equals(ovi.getRakenne())){
					HashMap<String, Double> lasikoot = Liite_lasitilaus_EXCEL.kytketyn_lasikoot(ovi);
					Double lasi1 = lasikoot.get("LASI1_KORKEUS");
					Double lasi2 = lasikoot.get("LASI2_KORKEUS");
					Double lasi3 = lasikoot.get("LASI3_KORKEUS");
					Double lasileveys_kayntiovi = lasikoot.get("LASILEVEYS_KAYNTIOVI");
	//				Double lasileveys_levikeovi = lasikoot.get("LASILEVEYS_LEVIKEOVI");
					
					List<Tietokantaolio> lasikoot_kytketty = Liite_lasitilaus_EXCEL.hae_kytketyn_lasirakenteet(ovi,lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat);
					Tietokantaolio lasikoko1 = lasikoot_kytketty.get(0);
					Tietokantaolio lasikoko2 = lasikoot_kytketty.get(1);
					Tietokantaolio lasikoko3 = lasikoot_kytketty.get(2);
					if(lasileveys_kayntiovi != null){
						if(lasi1 != null){
							String lasimitat = Formatointi.format4(lasileveys_kayntiovi) + "x" + Formatointi.format4(lasi1);
							if(Liite_lasitilaus_EXCEL.tayta_kytketty(sarakkeet, sheet1, ovi, row, lasikoko1, tilaus_ja_rivinumero, lasimitat)){
								row.createCell(sarakkeet.size()).setCellValue(sarja);
								row = sheet1.createRow(++rowCount);
							}
						}
						if(lasi2 != null){
							String lasimitat = Formatointi.format4(lasileveys_kayntiovi) + "x" + Formatointi.format4(lasi2);
							if(Liite_lasitilaus_EXCEL.tayta_kytketty(sarakkeet, sheet1, ovi, row, lasikoko2, tilaus_ja_rivinumero, lasimitat)){
								row.createCell(sarakkeet.size()).setCellValue(sarja);
								row = sheet1.createRow(++rowCount);
							}
						}
						if(lasi3 != null){
							String lasimitat = Formatointi.format4(lasileveys_kayntiovi) + "x" + Formatointi.format4(lasi3);
							if(Liite_lasitilaus_EXCEL.tayta_kytketty(sarakkeet, sheet1, ovi, row, lasikoko3, tilaus_ja_rivinumero, lasimitat)){
								row.createCell(sarakkeet.size()).setCellValue(sarja);
								row = sheet1.createRow(++rowCount);
							}
						}
					}
				}
				else{
				
				//liukuvamittaiset
				for(Tietokantaolio lasikoko: kayntioven_lasikoot){
					for(Piirrettava_muoto muoto: kayntioven_vaikeat_lasit.values()){
						String lasimitat = Liite_lasitilaus_EXCEL.hae_lasikoko_vaikea_ovi(muoto, lasikoko, ovi);
						if(i > 0){
							if(!ovi.getDokumentin_kentat().get("tilausnumero").getStringValue().equals(edellinen_tilausnumero)){
								row = sheet1.createRow(++rowCount);
							}
						}
						edellinen_tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
						if(Liite_lasitilaus_EXCEL.tayta(sarakkeet, sheet1, ovi, row, lasikoko, tilaus_ja_rivinumero, lasimitat, lasirakennehaku)){
							row.createCell(sarakkeet.size()).setCellValue(sarja);
							row = sheet1.createRow(++rowCount);
						}
					}
				}
				for(Tietokantaolio lasikoko: levikeoven_lasikoot){
					for(Piirrettava_muoto muoto: levikeoven_vaikeat_lasit.values()){
						String lasimitat = Liite_lasitilaus_EXCEL.hae_lasikoko_vaikea_ovi(muoto, lasikoko, ovi);
						if(i > 0){
							if(!ovi.getDokumentin_kentat().get("tilausnumero").getStringValue().equals(edellinen_tilausnumero)){
								row = sheet1.createRow(++rowCount);
							}
						}
						edellinen_tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
						if(Liite_lasitilaus_EXCEL.tayta(sarakkeet, sheet1, ovi, row, lasikoko, tilaus_ja_rivinumero, lasimitat, lasirakennehaku)){
							row.createCell(sarakkeet.size()).setCellValue(sarja);
							row = sheet1.createRow(++rowCount);
						}
					}
				}
				
				for(Tietokantaolio lasikoko: kaikki_lasikoot){
					String lasimitat = Liite_lasitilaus_EXCEL.hae_lasikoko(lasikoko, ovi);
					String kiinnitystyyppi = lasikoko.getDokumentin_kentat().get("kiinnitystyyppi").getStringValue();
					if(Liite_kokoonpanoluettelo_PDF.liukuvamittainen(kiinnitystyyppi)){

					}
					else{
						

						if(i > 0){
							if(!ovi.getDokumentin_kentat().get("tilausnumero").getStringValue().equals(edellinen_tilausnumero)){
								row = sheet1.createRow(++rowCount);
							}
						}
						edellinen_tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
						
						
						if(Liite_lasitilaus_EXCEL.tayta(sarakkeet, sheet1, ovi, row, lasikoko, tilaus_ja_rivinumero, lasimitat, lasirakennehaku)){
							row.createCell(sarakkeet.size()).setCellValue(sarja);
							row = sheet1.createRow(++rowCount);
						}
					}
				}
				
				}
			}
	        

			row = sheet1.createRow(++rowCount);
			row = sheet1.createRow(++rowCount);

//			for(int j = 0 ; j < Liite_lasitilaus_EXCEL.SARAKE.values().length ; j++){
//				sheet1.autoSizeColumn(j);
//			}
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet1);

			sheet1.setFitToPage(true);
			PrintSetup ps = sheet1.getPrintSetup();
			ps.setFitWidth( (short) 1);
			ps.setFitHeight( (short) 0);

			String fileName = workbookName+".xlsx";
				 
			// The Faces Context global object provides access to the servlet environment via the external content
			FacesContext fc = FacesContext.getCurrentInstance();
			// The servlet's response object provides control to the response object
			HttpServletResponse pageResponse = (HttpServletResponse) fc.getExternalContext().getResponse();
			//Get the output stream to stream binary data
			ServletOutputStream pageOutput = pageResponse.getOutputStream();;
			 
			// Set the content type and headers
			pageResponse.setContentType("application/x-ms-excel");
			pageResponse.setHeader("Cache-Control", "no-cache");
			pageResponse.setHeader("Content-Disposition","inline; filename=" + fileName);
			//Write the output, flush the buffer and close the stream
			wb.write(pageOutput);
			pageOutput.flush();
			pageOutput.close();
			 
			//  Terminate the request processing lifecycle.
			fc.responseComplete();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
}