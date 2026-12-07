package fi.edux;

import java.io.IOException;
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
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.PrintSetup;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus.DB_Ovimallikohtaiset_lasikoot;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus.DB_Ovimallikohtaiset_piirtoasetukset;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.edux.Formatointi;
import fi.edux.Piirrettavat_muodot.Piirrettava_muoto;
import fi.sentatel.notesorm.Basics;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;

import lotus.domino.Document;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;

import testipackage.ENUMS;
import testipackage.Ovi2;
import testipackage.Oviluonti;
import testipackage.ENUMS.OVILUOKKA;
import testipackage.ENUMS.PARIOVITIETO;
import testipackage.ENUMS.RAKENNE;
import testipackage.ENUMS.TAYSLASINEN;

public class Liite_lasitilaus_EXCEL {
	
	public static boolean lasirakenneuudistus(){
//		if(TietokantaKasittely.hae_kayttajanimi_effective().equals("lasirakennetestaus")){
//			return true;
//		}
		return true;
	}
	
	public enum SARAKE{
		TILAUS_JA_RIVINUMERO("Tilausnumero / rivinumero"),
		KPL("Kpl"),
		MITAT("Mitat"),
		ELEMENTIN_RAKENNE("Elementin rakenne"),
		MERKKI("Merkki"),
		RAK_NRO("Rak-nro"),
		VIIVAKOODI("Viivakoodi");
		
		private final String text;

		@Override
		public String toString(){
			return text;
		}
		
		private SARAKE(final String text){
			this.text = text;
		}
	}

	//Yhdist‰‰ valikkovalinnan (esim. kerrostaso-oven lasivahvuuden) Valinta-dokumentin
	//Lasivalinta POA -kent‰n ("lasirakenne") kautta lasirakennetieto-dokumenttiin.
	//Hakulogiikka on sama kuin hae_lasirakenteet_yhdistetty():ss‰:
	//ensin uudet rakenteet, sitten vanhat vastaavuuden kautta.
	public static class Lasirakennehaku {
		private HashMap<String, String> lasirakenne_by_valintaid;
		private HashMap<String, Tietokantaolio> uudet_map;
		private HashMap<String, Tietokantaolio> vanhat_map;
		private HashMap<String, Tietokantaolio> uudet_by_rakennenumero;
		private HashMap<String, String> vastaavat;

		public Lasirakennehaku(List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat){
			lasirakenne_by_valintaid = hae_lasirakenteet_valinnoilta();
			uudet_map = TietokantaKasittelyHelper.muodosta_listasta_map(lasirakennetiedot_kaikki_uudet);
			vanhat_map = TietokantaKasittelyHelper.muodosta_listasta_map(lasirakennetiedot_kaikki_vanhat);
			vastaavat = Liite_lasitilaus_EXCEL.vastaavat_rakenteet(lasirakennetiedot_kaikki_uudet);
			uudet_by_rakennenumero = new HashMap<String, Tietokantaolio>();
			for(Tietokantaolio lasirakenne: lasirakennetiedot_kaikki_uudet){
				String lasielementin_rak_nro = lasirakenne.getDokumentin_kentat().get("lasielementin_rak_nro").getStringValue();
				uudet_by_rakennenumero.put(lasielementin_rak_nro, lasirakenne);
			}
		}

		public Tietokantaolio hae_idlla(String lasirakenneid){
			if(lasirakenneid == null){
				return null;
			}
			if("".equals(lasirakenneid.trim()) || "Ei valittu".equals(lasirakenneid) || "Untitled".equals(lasirakenneid)){
				return null;
			}
			//Etsit‰‰n lasirakenne yhdistetylt‰ listalta
			Tietokantaolio lasirakenne = uudet_map.get(lasirakenneid);
			if(lasirakenne != null){
				return lasirakenne;
			}
			//Jos ei lˆydy niin etsit‰‰n lasirakenne vanhalta listalta vastaavuuden kautta
			Tietokantaolio vanha = vanhat_map.get(lasirakenneid);
			if(vanha != null){
				String lasielementin_rak_nro = vanha.getDokumentin_kentat().get("lasielementin_rak_nro").getStringValue();
				String lasityyppi = vanha.getDokumentin_kentat().get("lasityyppi").getStringValue();
				String hakusana = lasityyppi + "-" + lasielementin_rak_nro;
				String vastaava_uusi_rakennenumero = vastaavat.get(hakusana);
				if(vastaava_uusi_rakennenumero != null){
					return uudet_by_rakennenumero.get(vastaava_uusi_rakennenumero);
				}
			}
			return null;
		}

		//Valinta-dokumentin Lasivalinta POA -kentt‰ ("lasirakenne")
		public Tietokantaolio hae_lasivahvuudella(String lasivahvuus_koodi){
			if(lasivahvuus_koodi == null){
				return null;
			}
			return hae_idlla(lasirakenne_by_valintaid.get(lasivahvuus_koodi));
		}

		//Luetaan kaikilta Valinta-dokumenteilta valintaid -> lasirakenne suoraan kent‰st‰,
		//jotta haku ei riipu (kaikkivalinnat)-n‰kym‰n sarakem‰‰rittelyist‰
		private static HashMap<String, String> hae_lasirakenteet_valinnoilta(){
			HashMap<String, String> tulos = new HashMap<String, String>();
			View view = null;
			ViewEntryCollection vec = null;
			ViewEntry ve = null;
			ViewEntry nextentry = null;
			try {
				view = TietokantaKasittelyCustom.hae_db().getView("(kaikkivalinnat)");
				vec = view.getAllEntries();
				ve = vec.getFirstEntry();
				while (ve != null) {
					if(ve.isDocument()){
						Document doc = ve.getDocument();
						String valintaid = doc.getItemValueString("valintaid");
						String lasirakenne = doc.getItemValueString("lasirakenne");
						if(!"".equals(valintaid) && !"".equals(lasirakenne.trim())){
							tulos.put(valintaid, lasirakenne.trim());
						}
						doc.recycle();
					}
					nextentry = vec.getNextEntry(ve);
					ve.recycle();
					ve = nextentry;
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
			Basics.incinerate(nextentry, ve, vec, view);
			return tulos;
		}
	}

	public static void tulosta(Vector<Ovi2> ovet, List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat){
		try {
			Collections.sort(ovet, Apufunktiot.Comparators.OVILAJITTELU_TILAUSNUMEROLLA2);
			List<Tietokantaolio> tilaussarjat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA, "TilaussarjatByTilaussarjaID", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			HashMap<String, Tietokantaolio> tilaussarjatByTilaussarjaid = TietokantaKasittelyHelper.muodosta_listasta_map(tilaussarjat);
			String tilaussarjan_nimi = "";
			String toimitusviikko = "";
			if(ovet.size() > 0){
				toimitusviikko = ovet.get(0).hae_tuotantoviikko();
				Tietokantaolio tilaussarja = tilaussarjatByTilaussarjaid.get(ovet.get(0).getDokumentin_kentat().get("tilaussarjaid").getStringValue());
				tilaussarjan_nimi = tilaussarja.getDokumentin_kentat().get("nimi").getStringValue();
			}
			
			//Haku valikkovalinnoille (kerrostaso-oven lasivahvuus -> Lasivalinta POA -> lasirakenne)
			Lasirakennehaku lasirakennehaku = new Lasirakennehaku(lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat);
			
			String workbookName = "Lasitilaus_" + Liite_kokoonpanoluettelo_PDF.hae_tilaussarja_tiivis(ovet);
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
	        dataCell.setCellValue(Liite_kokoonpanoluettelo_PDF.hae_tilaussarja(ovet));
			
	        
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
			
			
			List<SARAKE> sarakkeet = Arrays.asList(SARAKE.TILAUS_JA_RIVINUMERO, SARAKE.MERKKI, SARAKE.MITAT, SARAKE.ELEMENTIN_RAKENNE, SARAKE.RAK_NRO, SARAKE.KPL, SARAKE.VIIVAKOODI);
			
			
			for(int j = 0 ; j < sarakkeet.size() ; j++){
		        dataCell = row.createCell(j);
		        dataCell.setCellValue(sarakkeet.get(j).toString());
			}
			row = sheet1.createRow(++rowCount);
			String edellinen_tilausnumero = "";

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
				
				kayntioven_lasikoot = hae_lasirakenteet(lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat,"kayntiovi", ovi, kayntioven_lasikoot, lasikootByOvimalliId);
				
				//tee levikkeelle oma funktio!
//				levikeoven_lasikoot = hae_lasirakenteet(ovi, levikeoven_lasikoot);

				
				//kytketylle lasitiedot tulevat aivan omalla tavalla
				if(RAKENNE.KYTKETTY.equals(ovi.getRakenne())){
					HashMap<String, Double> lasikoot = kytketyn_lasikoot(ovi);
					Double lasi1 = lasikoot.get("LASI1_KORKEUS");
					Double lasi2 = lasikoot.get("LASI2_KORKEUS");
					Double lasi3 = lasikoot.get("LASI3_KORKEUS");
					Double lasileveys_kayntiovi = lasikoot.get("LASILEVEYS_KAYNTIOVI");
	//				Double lasileveys_levikeovi = lasikoot.get("LASILEVEYS_LEVIKEOVI");
					
					List<Tietokantaolio> lasikoot_kytketty = hae_kytketyn_lasirakenteet(ovi,lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat);
					Tietokantaolio lasikoko1 = lasikoot_kytketty.get(0);
					Tietokantaolio lasikoko2 = lasikoot_kytketty.get(1);
					Tietokantaolio lasikoko3 = lasikoot_kytketty.get(2);
					if(lasileveys_kayntiovi != null){
						if(lasi1 != null){
							String lasimitat = Formatointi.format4(lasileveys_kayntiovi) + "x" + Formatointi.format4(lasi1);
							if(tayta_kytketty(sarakkeet, sheet1, ovi, row, lasikoko1, tilaus_ja_rivinumero, lasimitat)){
								row = sheet1.createRow(++rowCount);
							}
						}
						if(lasi2 != null){
							String lasimitat = Formatointi.format4(lasileveys_kayntiovi) + "x" + Formatointi.format4(lasi2);
							if(tayta_kytketty(sarakkeet, sheet1, ovi, row, lasikoko2, tilaus_ja_rivinumero, lasimitat)){
								row = sheet1.createRow(++rowCount);
							}
						}
						if(lasi3 != null){
							String lasimitat = Formatointi.format4(lasileveys_kayntiovi) + "x" + Formatointi.format4(lasi3);
							if(tayta_kytketty(sarakkeet, sheet1, ovi, row, lasikoko3, tilaus_ja_rivinumero, lasimitat)){
								row = sheet1.createRow(++rowCount);
							}
						}
					}
				}
				else{
				
				//liukuvamittaiset
				for(Tietokantaolio lasikoko: kayntioven_lasikoot){
					for(Piirrettava_muoto muoto: kayntioven_vaikeat_lasit.values()){
						String lasimitat = hae_lasikoko_vaikea_ovi(muoto, lasikoko, ovi);
						if(i > 0){
							if(!ovi.getDokumentin_kentat().get("tilausnumero").getStringValue().equals(edellinen_tilausnumero)){
								row = sheet1.createRow(++rowCount);
							}
						}
						edellinen_tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
						if(tayta(sarakkeet, sheet1, ovi, row, lasikoko, tilaus_ja_rivinumero, lasimitat, lasirakennehaku)){
							row = sheet1.createRow(++rowCount);
						}
					}
				}
				for(Tietokantaolio lasikoko: levikeoven_lasikoot){
					for(Piirrettava_muoto muoto: levikeoven_vaikeat_lasit.values()){
						String lasimitat = hae_lasikoko_vaikea_ovi(muoto, lasikoko, ovi);
						if(i > 0){
							if(!ovi.getDokumentin_kentat().get("tilausnumero").getStringValue().equals(edellinen_tilausnumero)){
								row = sheet1.createRow(++rowCount);
							}
						}
						edellinen_tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
						if(tayta(sarakkeet, sheet1, ovi, row, lasikoko, tilaus_ja_rivinumero, lasimitat, lasirakennehaku)){
							row = sheet1.createRow(++rowCount);
						}
					}
				}
				
				for(Tietokantaolio lasikoko: kaikki_lasikoot){
					String lasimitat = hae_lasikoko(lasikoko, ovi);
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
						
						
						if(tayta(sarakkeet, sheet1, ovi, row, lasikoko, tilaus_ja_rivinumero, lasimitat, lasirakennehaku)){
							row = sheet1.createRow(++rowCount);
						}
					}
				}
				
				}
			}
	        

			row = sheet1.createRow(++rowCount);
			row = sheet1.createRow(++rowCount);

//			for(int j = 0 ; j < SARAKE.values().length ; j++){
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
	

	//Vanha signatuuri s‰ilytetty yhteensopivuuden vuoksi ó ilman hakua kerrostaso-ovi
	//toimii kuten ennen (lasivahvuuden valikkoteksti, ei rak-nroa)
	public static boolean tayta(List<SARAKE> sarakkeet, Sheet sheet1, Ovi2 ovi, Row row, Tietokantaolio lasikoko, String tilaus_ja_rivinumero, String lasimitat){
		return tayta(sarakkeet, sheet1, ovi, row, lasikoko, tilaus_ja_rivinumero, lasimitat, null);
	}

	public static boolean tayta(List<SARAKE> sarakkeet, Sheet sheet1, Ovi2 ovi, Row row, Tietokantaolio lasikoko, String tilaus_ja_rivinumero, String lasimitat, Lasirakennehaku lasirakennehaku){
		List<Tietokantaolio> lasirakennetiedot = lasikoko.getSisalto().get(TIETOKANTALUOKKA.LASIRAKENNETIEDOT);
        String lasielementin_rakenne = "Ohjaus puuttuu";
        String lasielementin_rak_nro = "Ohjaus puuttuu";
        
     // --- KORJATTU MUUTOS ---
        String lasivahvuus_koodi = "";
        if (ovi.getDokumentin_kentat().containsKey("lasivahvuus")) {
            lasivahvuus_koodi = ovi.getDokumentin_kentat().get("lasivahvuus").getStringValue();
        }

        // Lis‰tty ehto: lasivahvuus_koodi ei saa olla "poikkeus"
        if (RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne()) 
            && lasivahvuus_koodi != null 
            && !lasivahvuus_koodi.trim().isEmpty() 
            && !"poikkeus".equals(lasivahvuus_koodi)) {
            
            //Haetaan lasivahvuus-valinnan Valinta-dokumentilta Lasivalinta POA -kentt‰‰n
            //kytketty lasirakenne, jolloin saadaan rakenneteksti ja rak-nro samoin kuin muille riveille
            Tietokantaolio lasirakenne = null;
            if(lasirakennehaku != null){
            	lasirakenne = lasirakennehaku.hae_lasivahvuudella(lasivahvuus_koodi);
            }
            if(lasirakenne != null){
                lasielementin_rakenne = lasirakenne.getDokumentin_kentat().get("lasielementin_rakenne").getStringValue();
                lasielementin_rak_nro = lasirakenne.getDokumentin_kentat().get("lasielementin_rak_nro").getStringValue();
            }
            else{
                //Lasivalinta POA -kentt‰‰ ei ole t‰ytetty -> toimitaan kuten ennen:
                //haetaan selkokielinen teksti (esim. "6mm") kuulumattomista kentist‰
                String lasivahvuus_teksti = ovi.getDokumenttiin_kuulumattomat_kentat().get("lasivahvuus").getStringValue();
                lasielementin_rakenne = lasivahvuus_teksti; 
                lasielementin_rak_nro = ""; 
            }
        } 
        // Jos yll‰ oleva ehto ei t‰yty (esim. on "poikkeus"), menn‰‰n normaaliin hakuun
        else if(lasirakennetiedot != null && !lasirakennetiedot.isEmpty()){
            lasielementin_rakenne = lasirakennetiedot.get(0).getDokumentin_kentat().get("lasielementin_rakenne").getStringValue();
            lasielementin_rak_nro = lasirakennetiedot.get(0).getDokumentin_kentat().get("lasielementin_rak_nro").getStringValue();
        }
        // --- KORJATTU MUUTOS LOPPUU ---
        
        
        
        else if(lasirakennetiedot != null){
    		if(lasirakennetiedot.size() > 0){
    	        lasielementin_rakenne = lasirakennetiedot.get(0).getDokumentin_kentat().get("lasielementin_rakenne").getStringValue();
    	        lasielementin_rak_nro = lasirakennetiedot.get(0).getDokumentin_kentat().get("lasielementin_rak_nro").getStringValue();
    		}
        }
		Cell dataCell = null;
		//haetaan keh‰n koko ja kpl
		int lasien_kappalemaara = 0;
		lasien_kappalemaara = (int) lasikoko.getDokumentin_kentat().get("kpl").getDoubleValue() * (int) ovi.getDokumentin_kentat().get("kpl").getDoubleValue();

		if(ovi.getPariovitieto().equals(PARIOVITIETO.TASAJAKOINEN_PARIOVI)){
			lasien_kappalemaara = lasien_kappalemaara*2;
		}
		
//		if(ovi.getPariovitieto().equals(PARIOVITIETO.TASAJAKOINEN_PARIOVI)){
//			lasien_kappalemaara = lasien_kappalemaara*2;
//		}
		String viivakoodi = ovi.getDokumentin_kentat().get("viivakoodi").getStringValue();
		if(!lasielementin_rak_nro.toLowerCase().contains("ei tilata")){
			for(int j = 0 ; j < sarakkeet.size() ; j++){
				SARAKE sarake = sarakkeet.get(j);
		        dataCell = row.createCell(j);
		        if(SARAKE.TILAUS_JA_RIVINUMERO.equals(sarake)){
		        	dataCell.setCellValue(tilaus_ja_rivinumero);
		        }
		        if(SARAKE.MERKKI.equals(sarake)){
					dataCell.setCellValue(ovi.getDokumentin_kentat().get("merkki").getStringValue());
				}
		        if(SARAKE.KPL.equals(sarake)){
					dataCell.setCellValue(Integer.toString(lasien_kappalemaara));
				}
		        if(SARAKE.MITAT.equals(sarake)){
					dataCell.setCellValue(lasimitat);
				}
		        if(SARAKE.ELEMENTIN_RAKENNE.equals(sarake)){
					dataCell.setCellValue(lasielementin_rakenne);
				}
		        if(SARAKE.RAK_NRO.equals(sarake)){
					dataCell.setCellValue(lasielementin_rak_nro);
				}
		        if(SARAKE.VIIVAKOODI.equals(sarake)){
					dataCell.setCellValue(viivakoodi);
				}
			}
			return true;
		}
		return false;
	}

	public static boolean tayta_kytketty(List<SARAKE> sarakkeet, Sheet sheet1, Ovi2 ovi, Row row, Tietokantaolio lasirakenne, String tilaus_ja_rivinumero, String lasimitat){
		String lasielementin_rakenne = "Ohjaus puuttuu";
        String lasielementin_rak_nro = "Ohjaus puuttuu";
		if(lasirakenne != null){
	        lasielementin_rakenne = lasirakenne.getDokumentin_kentat().get("lasielementin_rakenne").getStringValue();
	        lasielementin_rak_nro = lasirakenne.getDokumentin_kentat().get("lasielementin_rak_nro").getStringValue();
		}
		
//		if(!Liite_lasitilaus_EXCEL.lasirakenneuudistus()){
//			String lasipaksuus_sisa = ovi.getDokumenttiin_kuulumattomat_kentat().get("lasipaksuus1_sisa").getStringValue();
//			if("".equals(lasipaksuus_sisa)){
//				lasipaksuus_sisa = "Ei valittu";
//			}
//			lasielementin_rak_nro = "Selvitett‰v‰";
//	        lasielementin_rakenne = lasipaksuus_sisa;
//		}
		
		
		Cell dataCell = null;
		//haetaan keh‰n koko ja kpl
		int lasien_kappalemaara = 0;
		lasien_kappalemaara = (int) 1 * (int) ovi.getDokumentin_kentat().get("kpl").getDoubleValue();

		if(ovi.getPariovitieto().equals(PARIOVITIETO.TASAJAKOINEN_PARIOVI)){
			lasien_kappalemaara = lasien_kappalemaara*2;
		}
		
//		if(ovi.getPariovitieto().equals(PARIOVITIETO.TASAJAKOINEN_PARIOVI)){
//			lasien_kappalemaara = lasien_kappalemaara*2;
//		}
		
		if(!lasielementin_rak_nro.toLowerCase().contains("ei tilata")){
			for(int j = 0 ; j < sarakkeet.size() ; j++){
				SARAKE sarake = sarakkeet.get(j);
		        dataCell = row.createCell(j);
		        if(SARAKE.TILAUS_JA_RIVINUMERO.equals(sarake)){
		        	dataCell.setCellValue(tilaus_ja_rivinumero);
		        }
		        if(SARAKE.MERKKI.equals(sarake)){
					dataCell.setCellValue(ovi.getDokumentin_kentat().get("merkki").getStringValue());
				}
		        if(SARAKE.KPL.equals(sarake)){
					dataCell.setCellValue(Integer.toString(lasien_kappalemaara));
				}
		        if(SARAKE.MITAT.equals(sarake)){
					dataCell.setCellValue(lasimitat);
				}
		        if(SARAKE.ELEMENTIN_RAKENNE.equals(sarake)){
					dataCell.setCellValue(lasielementin_rakenne);
				}
		        if(SARAKE.RAK_NRO.equals(sarake)){
					dataCell.setCellValue(lasielementin_rak_nro);
				}
			}
			return true;
		}
		return false;
	}
	
	public static double hae_lasikokovahennys(Ovi2 ovi){
		boolean on_kiintea_levike = Oviluonti.on_kiintea_levike(ovi);
		String oviluokka = ovi.getDokumentin_kentat().get("oviluokka").getStringValue();
		String ovimalli = ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue();
		int vahennys = 10;
		if(OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())){
			if(RAKENNE.KAKSILEHTINEN_POA.equals(ovi.getRakenne())){
				return 6;
			}
			return 8;
		}
		if(RAKENNE.VALIOVI.equals(ovi.getRakenne())){
			return 5;
		}
		if(RAKENNE.BASIC_STRUCTURE.equals(ovi.getRakenne()) || RAKENNE.HARMONIE63MM.equals(ovi.getRakenne())){
			if(ovimalli.toLowerCase().contains("gausdal") || ovimalli.toLowerCase().contains("stord")){
				return 10;
			}
			return 8;
		}
		if("Muut".equals(oviluokka) && !on_kiintea_levike){
//			if(ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue().contains("EK-Sivuikkuna")){
//				return 2;
//			}
//			if(ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue().contains("EK-Yl‰ikkuna")){
//				return 2;
//			}
			if(ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue().contains("VS-Ikkuna")){
				return 6;
			}
			return 8;
		}
		return vahennys;
	}
	
	/**
	 * Lasin v‰hennys valoaukosta leveyssuunnassa.
	 * 2LPOA: Winplan 810 -> 806. Muille rakenteille sama kuin hae_lasikokovahennys.
	 */
	public static double hae_lasikokovahennys_leveys(Ovi2 ovi){
		if(RAKENNE.KAKSILEHTINEN_POA.equals(ovi.getRakenne())){
			return 4;
		}
		return hae_lasikokovahennys(ovi);
	}

	/**
	 * Lasin v‰hennys valoaukosta korkeussuunnassa.
	 * 2LPOA: Winplan 2149 -> 2128 (= 6 + 15; todenn‰kˆisesti 67 mm:n alapuu + lis‰vara).
	 * TODO Markku: korvaa runkopuun leveyksill‰, kun todelliset mitat on vahvistettu.
	 * Muille rakenteille sama kuin hae_lasikokovahennys.
	 */
	public static double hae_lasikokovahennys_korkeus(Ovi2 ovi){
		if(RAKENNE.KAKSILEHTINEN_POA.equals(ovi.getRakenne())){
			return 21;
		}
		return hae_lasikokovahennys(ovi);
	}

	static String hae_lasikoko_vaikea_ovi(Piirrettava_muoto muoto, Tietokantaolio ovimallikohtainen_lasikoko, Ovi2 ovi){
		String mitat = "";
//		double vahennys  = 10;
		double vahennys_leveys = Liite_lasitilaus_EXCEL.hae_lasikokovahennys_leveys(ovi);
		double vahennys_korkeus = Liite_lasitilaus_EXCEL.hae_lasikokovahennys_korkeus(ovi);
		double korkeus = muoto.getLasikorkeus() - vahennys_korkeus;
		if(korkeus == 0){
			korkeus = ovimallikohtainen_lasikoko.getDokumentin_kentat().get("lasikorkeus1").getDoubleValue();
		}
		double leveys = muoto.getLasileveys() - vahennys_leveys;
		mitat = (int)(leveys) + "x" + (int)(korkeus);
		return mitat;
	}
	
	public static String hae_lasikoko(Tietokantaolio ovimallikohtainen_lasikoko, Ovi2 ovi){
		if(ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue().trim().contains("ina(n)")){
			return "155x155";
		}
		double vahennys = Liite_lasitilaus_EXCEL.hae_lasikokovahennys(ovi);
		double vahennys_leveys = Liite_lasitilaus_EXCEL.hae_lasikokovahennys_leveys(ovi);
		double vahennys_korkeus = Liite_lasitilaus_EXCEL.hae_lasikokovahennys_korkeus(ovi);

		String kiinnitystyyppi = ovimallikohtainen_lasikoko.getDokumentin_kentat().get("kiinnitystyyppi").getStringValue();
		String mitat = "";
		if("puolipyorea_lasi".equals(kiinnitystyyppi)){
			double halkaisija = ovimallikohtainen_lasikoko.getDokumentin_kentat().get("halkaisija").getDoubleValue() - vahennys;
			mitat = (int)(halkaisija) + "x" + (int)(halkaisija/2);
		}
		else if("pyorea_lasi".equals(kiinnitystyyppi)){
			double halkaisija = ovimallikohtainen_lasikoko.getDokumentin_kentat().get("halkaisija").getDoubleValue() - vahennys;
//			mitat = "ÿ" + (int)(halkaisija);
			mitat = (int)(halkaisija) + "x" + (int)(halkaisija) + " pyˆre‰";
		}
		else if("karmissa_kiinni".equals(kiinnitystyyppi)){
			double ovilehden_leveys = ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue();
			double pystyrunkopuun_leveys = ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu").getDoubleValue();
			double korkeus = ovi.getDokumentin_kentat().get("lasiaukkokorkeus").getDoubleValue() - vahennys_korkeus;
			double leveys = ovilehden_leveys - 2*pystyrunkopuun_leveys - vahennys_leveys;
			mitat = (int)(leveys) + "x" + (int)(korkeus);
		}
		else{
			double korkeus = ovimallikohtainen_lasikoko.getDokumentin_kentat().get("lasikorkeus1").getDoubleValue() - vahennys_korkeus;
			double leveys = ovimallikohtainen_lasikoko.getDokumentin_kentat().get("lasileveys1").getDoubleValue() - vahennys_leveys;
			mitat = (int)(leveys) + "x" + (int)(korkeus);
		}
		return mitat;
	}
	
	
//	public static List<Tietokantaolio> hae_lasirakenteet(String kaynti_tai_levikeovi, Ovi2 ovi, List<Tietokantaolio> lasikoot, HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId){
//		return hae_lasirakenteet(kaynti_tai_levikeovi, ovi, lasikoot, lasikootByOvimalliId, null);
//	}

	public static List<Tietokantaolio> hae_lasirakenteet(List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat, String kaynti_tai_levikeovi, Ovi2 ovi, List<Tietokantaolio> lasikoot, HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId){
		return Liite_lasitilaus_EXCEL.hae_lasirakenteet_yhdistetty(kaynti_tai_levikeovi, ovi, lasikoot, lasikootByOvimalliId,lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat);
	}

	public static HashMap<String, String> vastaavat_rakenteet(List<Tietokantaolio> lasirakennetiedot_kaikki_uudet){
		HashMap<String, String> vastaavat_rakenteet = new HashMap<String, String>();
		for(Tietokantaolio lasirakenne: lasirakennetiedot_kaikki_uudet){
			String lasityyppi = null;
			try{
				String lasielementin_rak_nro = lasirakenne.getDokumentin_kentat().get("lasielementin_rak_nro").getStringValue();
				if(!"ei tilata".equals(lasielementin_rak_nro.trim().toLowerCase()) && !"".equals(lasielementin_rak_nro.trim())){
					int nro = Integer.parseInt(lasielementin_rak_nro);
					if(nro < 250){
						lasityyppi = "TGI";
					}
					else if(nro < 300){
						lasityyppi = "ALU";
					}
					else{
						lasityyppi = "SPACER";
					}
					String hakusana = lasityyppi + "-" + lasielementin_rak_nro;
					Dokumentin_kentta vastaavuus_kentta = lasirakenne.getDokumentin_kentat().get("vastaavuus");
					if(vastaavuus_kentta != null){
						String vastaavuus = vastaavuus_kentta.getStringValue();
						if(!"".equals(vastaavuus.trim())){
							hakusana = lasityyppi + "-" + vastaavuus;
							vastaavat_rakenteet.put(hakusana, lasielementin_rak_nro);
						}
						else{
							vastaavat_rakenteet.put(hakusana, lasielementin_rak_nro);
						}
					}
				}
			}
			catch(Exception e){
				e.printStackTrace();
			}
		}
		return vastaavat_rakenteet;
	}
		
	public static List<Tietokantaolio> hae_lasirakenteet_yhdistetty(String kaynti_tai_levikeovi, Ovi2 ovi, List<Tietokantaolio> lasikoot, HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId, List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat){
//		System.out.println("hae_lasirakenteet_yhdistetty");
		//Haetaan kaikki uudet ja vanhat rakenteet ja muodostetaan niista mapit
		HashMap<String, Tietokantaolio> lasirakennetiedot_kaikki_vanhat_map = TietokantaKasittelyHelper.muodosta_listasta_map(lasirakennetiedot_kaikki_vanhat);
		HashMap<String, Tietokantaolio> lasirakennetiedot_kaikki_uudet_map = TietokantaKasittelyHelper.muodosta_listasta_map(lasirakennetiedot_kaikki_uudet);
		
		//Haetaan lista vanhoista rakenteista
		HashMap<String, String> vastaavat_rakenteet = vastaavat_rakenteet(lasirakennetiedot_kaikki_uudet);
		
		//Mapataan kaikki uudet rakenteet rakennenumeron perusteella
		HashMap<String, Tietokantaolio> lasirakennetiedot_kaikki_uudet_map_by_rakennenumero = new HashMap<String, Tietokantaolio>();
		for(Tietokantaolio lasirakennevaihto: lasirakennetiedot_kaikki_uudet){
			String lasielementin_rak_nro = lasirakennevaihto.getDokumentin_kentat().get("lasielementin_rak_nro").getStringValue();
			lasirakennetiedot_kaikki_uudet_map_by_rakennenumero.put(lasielementin_rak_nro, lasirakennevaihto);
		}
		
		List<Tietokantaolio> lasikokodokumentit = lasikootByOvimalliId.get(ovi.getDokumentin_kentat().get("ovimalli").getStringValue());
		if(lasikokodokumentit == null){
			lasikokodokumentit = new Vector<Tietokantaolio>();
		}
		
		Tietokantaolio poikkeus = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(ovi.getFormID() + kaynti_tai_levikeovi, TIETOKANTALUOKKA.OVIKOHTAISET_LASIRAKENNETIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_LASIRAKENNETIEDOT, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		String lasitus_koodi = ovi.getDokumentin_kentat().get("lasitus").getStringValue();
		String lasivahvuus_koodi = ovi.getDokumentin_kentat().get("lasivahvuus").getStringValue();
		String lasitus = ovi.getDokumenttiin_kuulumattomat_kentat().get("lasitus").getStringValue();
		String lasitus2 = ovi.getDokumentin_kentat().get("lasitus2").getStringValue();
		
		//jos lasitus on j‰tetty tyhj‰ksi niin ei tulosteta valintaa
		//ominaisuus lis‰tty 21.02.2020, ei koske kustomoituja lasiaukkoja
		//eik‰ niit‰ ovia joilla on valittu jokin lasirakenne.
		//parvekeovia ei myˆsk‰‰n huomioida
		if(!OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())){
			if("".equals(lasitus.trim())){
				if(poikkeus == null && "".equals(lasitus2.trim())){
					return lasikoot;
				}
				if(poikkeus != null){
					lasitus = poikkeus.getDokumentin_kentat().get("lasitus").getStringValue();
				}
			}
		}
		
		String ovirakenneid = ovi.getDokumentin_kentat().get("ovirakenne").getStringValue();
		String turvalasi = "Ei";
		if(OVILUOKKA.PANEELIOVI.equals(ovi.getOviluokka()) && ovi.getDokumentin_kentat().get("lasivahvuus").getDoubleValue() > 5.9999){
			turvalasi = "Kyll‰";
		}
		if(OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())){
			turvalasi = "Kyll‰";
		}
		String karkaistu_lasi = "";
		if(ovi.getDokumenttiin_kuulumattomat_kentat().get("lasivahvuus").getStringValue().toLowerCase().contains("karkaistu")){
			karkaistu_lasi = "Kyll‰";
		}
//		System.out.println("lasikoot: " + lasikoot.size());
		
		for(Tietokantaolio lasikokotiedot: lasikoot){
			
			
			//mik‰li ovelle on tehty custom lasiaukko niin otetaan sen mukainen rakenne
			if(poikkeus != null){
				String lasirakenneid = poikkeus.getDokumentin_kentat().get("rakenne").getStringValue();
				if(!"Ei valittu".equals(lasirakenneid) && !"".equals(lasirakenneid)){
					//Etsit‰‰n lasirakenne yhdistetylt‰ listalta
					Tietokantaolio lasirakennevaihto = lasirakennetiedot_kaikki_uudet_map.get(lasirakenneid);	
					if(lasirakennevaihto != null){
						lasikokotiedot.getSisalto().put(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, Arrays.asList(lasirakennevaihto));
						return lasikoot;
					}
					//Jos ei lˆydy niin etsit‰‰n lasirakenne vanhalta listalta
					lasirakennevaihto = lasirakennetiedot_kaikki_vanhat_map.get(lasirakenneid);	
					if(lasirakennevaihto != null){
						String lasielementin_rak_nro = lasirakennevaihto.getDokumentin_kentat().get("lasielementin_rak_nro").getStringValue();
						String lasityyppi = lasirakennevaihto.getDokumentin_kentat().get("lasityyppi").getStringValue();
						String hakusana = lasityyppi + "-" + lasielementin_rak_nro;
						String vastaava_uusi_rakennenumero = vastaavat_rakenteet.get(hakusana);
						Tietokantaolio vastaava_uusi_rakenne = lasirakennetiedot_kaikki_uudet_map_by_rakennenumero.get(vastaava_uusi_rakennenumero);
						if(vastaava_uusi_rakenne != null){
							lasikokotiedot.getSisalto().put(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, Arrays.asList(vastaava_uusi_rakenne));
							return lasikoot;
						}
					}
				}
			}
			
			//jos k‰sittelysivulla on ovelle erikseen valittu lasirakenne niin otetaan se
			if(!"Ei valittu".equals(lasitus2) && !"".equals(lasitus2)){
				if("poikkeus".equals(lasitus_koodi) || "poikkeus".equals(lasivahvuus_koodi)){
					//Etsit‰‰n lasirakenne yhdistetylt‰ listalta
					Tietokantaolio lasirakennevaihto = lasirakennetiedot_kaikki_uudet_map.get(lasitus2);	
					if(lasirakennevaihto != null){
						lasikokotiedot.getSisalto().put(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, Arrays.asList(lasirakennevaihto));
						return lasikoot;
					}
					//Jos ei lˆydy niin etsit‰‰n lasirakenne vanhalta listalta
					lasirakennevaihto = lasirakennetiedot_kaikki_vanhat_map.get(lasitus2);	
					if(lasirakennevaihto != null){
						String lasielementin_rak_nro = lasirakennevaihto.getDokumentin_kentat().get("lasielementin_rak_nro").getStringValue();
						String lasityyppi = lasirakennevaihto.getDokumentin_kentat().get("lasityyppi").getStringValue();
						String hakusana = lasityyppi + "-" + lasielementin_rak_nro;
						String vastaava_uusi_rakennenumero = vastaavat_rakenteet.get(hakusana);
						Tietokantaolio vastaava_uusi_rakenne = lasirakennetiedot_kaikki_uudet_map_by_rakennenumero.get(vastaava_uusi_rakennenumero);
						if(vastaava_uusi_rakenne != null){
							lasikokotiedot.getSisalto().put(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, Arrays.asList(vastaava_uusi_rakenne));
							return lasikoot;
						}
					}
				}
			}
			
			//poa-oville haetaan hinnastosta lasivalinta
			if(OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())){
				String lasirakenneid_hinnastovalinnasta = null;
				if(RAKENNE.POA_UA.equals(ovi.getRakenne()) || RAKENNE.SAVUNPOISTOLUUKKU.equals(ovi.getRakenne())){
					if(ovi.getDokumenttiin_kuulumattomat_kentat().get("lasirakenneid_hinnastovalinnasta") != null){
						lasirakenneid_hinnastovalinnasta = ovi.getDokumenttiin_kuulumattomat_kentat().get("lasirakenneid_hinnastovalinnasta").getStringValue();	
					}
				}
				if(RAKENNE.POA_SA.equals(ovi.getRakenne())){
					if(ovi.getDokumenttiin_kuulumattomat_kentat().get("lasirakenneid_hinnastovalinnasta2") != null){
						lasirakenneid_hinnastovalinnasta = ovi.getDokumenttiin_kuulumattomat_kentat().get("lasirakenneid_hinnastovalinnasta2").getStringValue();
					}	
				}
//				if(RAKENNE.SAVUNPOISTOLUUKKU.equals(ovi.getRakenne())){
//					lasirakenneid_hinnastovalinnasta = ovi.getDokumenttiin_kuulumattomat_kentat().get("lasirakenneid_hinnastovalinnasta3").getStringValue();	
//				}
//				if(RAKENNE.KYTKETTY.equals(ovi.getRakenne())){
//					lasirakenneid_hinnastovalinnasta = ovi.getDokumenttiin_kuulumattomat_kentat().get("lasirakenneid_hinnastovalinnasta4").getStringValue();	
//				}
				if(lasirakenneid_hinnastovalinnasta != null){

					//Etsit‰‰n lasirakenne yhdistetylt‰ listalta
					Tietokantaolio lasirakennevaihto = lasirakennetiedot_kaikki_uudet_map.get(lasirakenneid_hinnastovalinnasta);	
					if(lasirakennevaihto != null){
						lasikokotiedot.getSisalto().put(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, Arrays.asList(lasirakennevaihto));
						return lasikoot;
					}

					lasirakennevaihto = lasirakennetiedot_kaikki_vanhat_map.get(lasirakenneid_hinnastovalinnasta);	
					if(lasirakennevaihto != null){
						String lasielementin_rak_nro = lasirakennevaihto.getDokumentin_kentat().get("lasielementin_rak_nro").getStringValue();
						String lasityyppi = lasirakennevaihto.getDokumentin_kentat().get("lasityyppi").getStringValue();
						String hakusana = lasityyppi + "-" + lasielementin_rak_nro;
						String vastaava_uusi_rakennenumero = vastaavat_rakenteet.get(hakusana);
						Tietokantaolio vastaava_uusi_rakenne = lasirakennetiedot_kaikki_uudet_map_by_rakennenumero.get(vastaava_uusi_rakennenumero);
						if(vastaava_uusi_rakenne != null){
							lasikokotiedot.getSisalto().put(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, Arrays.asList(vastaava_uusi_rakenne));
							return lasikoot;
						}
					}
				}
			}
			
			
			lasikokotiedot.getSisalto().put(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, new Vector<Tietokantaolio>());
			String lasirakennehakusana = turvalasi + ovirakenneid;
			
			List<Tietokantaolio> lasirakennevalinnat_uudet = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanalla(lasirakennehakusana, TIETOKANTALUOKKA.LASIRAKENNEVALINTA, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNEVALINTA_YHDISTETTY, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);

			//Tarkistetaan tuleeko lasitustietohakea normaalisti "lasitus"- kent‰st‰ vai poikkeuksellisesti
			//esim. Melheimill‰ v‰lill‰ toisesta kent‰st‰
			String lasituskentta = lasikokotiedot.getDokumentin_kentat().get("lasituskentta").getStringValue();
			String lasitushaku2 = null;

			for(int i=2; i<4; ++i){
				String vaihtoehto = "lasitus_vaihtoehto" + i;
				if(lasituskentta.equals(vaihtoehto)){
					lasitushaku2 = ovi.getDokumenttiin_kuulumattomat_kentat().get(vaihtoehto).getStringValue();
				}
			}
			
//			System.out.println("lasirakennevalinnat_uudet: " + lasirakennevalinnat_uudet.size());
			
			for(Tietokantaolio lasirakennevaihtoehto: lasirakennevalinnat_uudet){


				
				//Etsit‰‰n lasirakenne yhdistetylt‰ listalta
				String lasirakenneid = lasirakennevaihtoehto.getDokumentin_kentat().get("lasirakenne").getStringValue();
				Tietokantaolio lasirakennetiedot = lasirakennetiedot_kaikki_uudet_map.get(lasirakenneid);	
				
//				Tietokantaolio lasirakennetiedot = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(lasirakennevaihtoehto.getDokumentin_kentat().get("lasirakenne").getStringValue(), TIETOKANTALUOKKA.LASIRAKENNETIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_KAIKKI, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				if(lasirakennetiedot != null){
					String lasielementin_rakenne = lasirakennetiedot.getDokumentin_kentat().get("lasielementin_rakenne").getStringValue();
					String lasitushaku = lasitus.trim().toLowerCase();
					if(lasitushaku2 != null){
						lasitushaku = lasitushaku2.toLowerCase();
					}
					
					if(lasitushaku.contains("kirkas")){
						lasitushaku = "kirkas";
					}
					if(lasitushaku.contains("stippolyte")){
						lasitushaku = "stippolyte";
					}
					if(lasitushaku.contains("satiini")){
						lasitushaku = "satiini";
					}
					if(lasitushaku.contains("cotswold")){
						lasitushaku = "cotswold";
					}
					if(lasitushaku.contains("savulasi")){
						lasitushaku = "harmaa";
					}

					//if(lasielementin_rakenne.toLowerCase().contains(lasitushaku) || "Kyll‰".equals(karkaistu_lasi)){
					if(lasielementin_rakenne.toLowerCase().contains(lasitushaku)){	
						//poikkeus stord-ovelle, jolla karkaistu sana voi olla lasitus-kent‰ss‰
						boolean stord_karkaistu = false;
						if(lasitus.toLowerCase().contains("karkaistu")){
							stord_karkaistu = true;
						}
						
						String karkaistu_rakenne = "";
						if(lasielementin_rakenne.toLowerCase().contains("kark")){
							karkaistu_rakenne = "Kyll‰";
						}
						boolean on_kaarina = ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue().toLowerCase().contains("kaarina");
						boolean on_melheim = ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue().toLowerCase().contains("melheim");
						boolean on_monica = ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue().toLowerCase().contains("monica");
						if(!on_kaarina && !on_melheim && !on_monica){
							for(Tietokantaolio lkdok: lasikokodokumentit){
								if(lasirakennevaihtoehto.getDokumentin_kentat().get("ovimallit").getListValue().contains(lkdok.getFormID())){
									if(stord_karkaistu){
										if("Kyll‰".equals(karkaistu_rakenne)){
											lasikokotiedot.getSisalto().put(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, Arrays.asList(lasirakennetiedot));
											break;
										}
									}
									else if(karkaistu_rakenne.equals(karkaistu_lasi)){
										lasikokotiedot.getSisalto().put(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, Arrays.asList(lasirakennetiedot));
										break;
									}
								}
							}
						}
						else{
							if(lasirakennevaihtoehto.getDokumentin_kentat().get("ovimallit").getListValue().contains(lasikokotiedot.getFormID())){
								if(stord_karkaistu){
									if("Kyll‰".equals(karkaistu_rakenne)){
										lasikokotiedot.getSisalto().put(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, Arrays.asList(lasirakennetiedot));
										break;
									}
								}
								else if(karkaistu_rakenne.equals(karkaistu_lasi)){
									lasikokotiedot.getSisalto().put(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, Arrays.asList(lasirakennetiedot));
									break;
								}
							}
						}
					}
				}
			}
		}
		return lasikoot;
	}
	
	public static List<Tietokantaolio> hae_ovimallikohtaiset_lasikoot(
			Ovi2 ovi
	){
		return Liite_lasitilaus_EXCEL.hae_ovimallikohtaiset_lasikoot(ovi, null, null);
	}
	
	public static List<Tietokantaolio> hae_ovimallikohtaiset_lasikoot(
			Ovi2 ovi,
			HashMap<String,List<Tietokantaolio>> ovimallikohtaiset_lasikoot_map,
			HashMap<String,Tietokantaolio> poikkeavat_lasiaukot_map
			){

		if(!ovi.piirra_lasit_myos()){
			return new Vector<Tietokantaolio>();
		}
		
		List<Tietokantaolio> suodatetut_ovimallikohtaiset_lasikoot = new Vector<Tietokantaolio>();
		double ovilehden_leveys_ajettu = ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue();
		double kayntivali = ovi.getDokumentin_kentat().get("kayntivali").getDoubleValue();
		double karmin_sisaleveys = ovi.getDokumentin_kentat().get("karmin_sisaleveys").getDoubleValue();
		double ovilehden_leveys = ovilehden_leveys_ajettu + 2 *(kayntivali + karmin_sisaleveys);
		double ovikorkeus = ovi.getDokumentin_kentat().get("ovikorkeus").getDoubleValue();
		String ovimalliid = ovi.getDokumentin_kentat().get("ovimalli").getStringValue();
		
		List<Tietokantaolio> kaikki_ovimallikohtaiset_lasikoot = new ArrayList<Tietokantaolio>();
		if(ovimallikohtaiset_lasikoot_map != null && poikkeavat_lasiaukot_map != null){
			kaikki_ovimallikohtaiset_lasikoot = ovimallikohtaiset_lasikoot_map.get(ovimalliid);		
			Tietokantaolio poikkeava_lasiaukko = poikkeavat_lasiaukot_map.get(ovi.getFormID() + "kayntiovi");
			if(poikkeava_lasiaukko != null){
				kaikki_ovimallikohtaiset_lasikoot.clear();
				kaikki_ovimallikohtaiset_lasikoot.add(poikkeava_lasiaukko);
			}
		}
		else{
			kaikki_ovimallikohtaiset_lasikoot = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanalla(ovimalliid, TIETOKANTALUOKKA.OVIMALLIKOHTAISET_LASIKOOT, TietokantaluokatTuotannon_ohjaus.VIEW_OVIMALLIKOHTAISET_LASIKOOT, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);		
			Tietokantaolio poikkeava_lasiaukko = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(ovi.getFormID() + "kayntiovi", TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			if(poikkeava_lasiaukko != null){
				kaikki_ovimallikohtaiset_lasikoot.clear();
				kaikki_ovimallikohtaiset_lasikoot.add(poikkeava_lasiaukko);
			}
		}
	
		for(Tietokantaolio valoaukko: kaikki_ovimallikohtaiset_lasikoot){
			String kiinnitystyyppi = valoaukko.getDokumentin_kentat().get("kiinnitystyyppi").getStringValue().trim();

			if(!"".equals(kiinnitystyyppi) && !"Ei valittu".equals(kiinnitystyyppi)){
				//leveystarkistus
				double ovileveys_ylaraja = valoaukko.getDokumentin_kentat().get("ovileveys_ylaraja").getDoubleValue();
				double ovileveys_alaraja = valoaukko.getDokumentin_kentat().get("ovileveys_alaraja").getDoubleValue();
				double ovikorkeus_ylaraja = valoaukko.getDokumentin_kentat().get("ovikorkeus_ylaraja").getDoubleValue();
				double ovikorkeus_alaraja = valoaukko.getDokumentin_kentat().get("ovikorkeus_alaraja").getDoubleValue();

				//jos ehtoja ei merkattu, hyv‰ksyt‰‰n kaiken levyiset ja korkuiset ovet
				if(ovileveys_alaraja < 1 && ovileveys_ylaraja < 1){
//					suodatetut_ovimallikohtaiset_lasikoot.add(valoaukko);
//					continue;
				}
				else{
					if(ovilehden_leveys < ovileveys_alaraja - 1){
						continue;
					}
					if(ovilehden_leveys > ovileveys_ylaraja + 1){
						continue;
					}
				}
				if(ovikorkeus_alaraja < 1 && ovikorkeus_ylaraja < 1){
//					suodatetut_ovimallikohtaiset_lasikoot.add(valoaukko);
//					continue;
				}
				else{
					if(ovikorkeus < ovikorkeus_alaraja - 1){
						continue;
					}
					if(ovikorkeus > ovikorkeus_ylaraja + 1){
						continue;
					}
				}
				suodatetut_ovimallikohtaiset_lasikoot.add(valoaukko);
			}
		}
		return suodatetut_ovimallikohtaiset_lasikoot;
	}
	
	public static HashMap<String, Double> kytketyn_lasikoot(Ovi2 ovi){
		HashMap<String, Double> lasikoot = new HashMap<String, Double>();
		double lasiaukkokorkeus = ovi.getDokumentin_kentat().get("lasiaukkokorkeus").getDoubleValue();
		double karmivahennys1 = ovi.getDokumenttiin_kuulumattomat_kentat().get("lasiaukkokorkeuskorjaus").getDoubleValue();
		double jakopuu1 = ovi.getDokumentin_kentat().get("jakopuu").getDoubleValue() - karmivahennys1;
		double jakopuu2 = ovi.getDokumentin_kentat().get("jakopuu2").getDoubleValue() - karmivahennys1;
		double ovilehden_korkeus = ovi.getDokumentin_kentat().get("ovilehden_korkeus").getDoubleValue();
		double runkopuun_leveys_vaakapuu = ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu").getDoubleValue();
		double runkopuun_leveys_jakopuu = ovi.getDokumentin_kentat().get("runkopuun_leveys_jakopuu").getDoubleValue();
		double runkopuun_leveys_pystypuu = ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu").getDoubleValue();
		double ovilehden_leveys_kayntiovi = ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue();
		double runkopuun_pituus_vaakapuu = ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu").getDoubleValue();
		//		double ovilehden_leveys_levikeovi = ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue();
		Double lasi1 = null;
		Double lasi2 = null;
		Double lasi3 = null;
		Double eriste_leveys = null;
		Double eriste_korkeus = null;
		Double lasileveys_kayntiovi = null;
		double vahennys = 8;
		if(lasiaukkokorkeus > 0){
			lasileveys_kayntiovi = ovilehden_leveys_kayntiovi - 2*runkopuun_leveys_pystypuu - vahennys;

			if(TAYSLASINEN.KYLLA.equals(ovi.getTayslasinen())){
				if(jakopuu1 > 0){
					lasi1 = jakopuu1 - runkopuun_leveys_vaakapuu - vahennys;
					lasi2 = ovilehden_korkeus- jakopuu1 - runkopuun_leveys_jakopuu - runkopuun_leveys_vaakapuu - vahennys;
				}
				else{
					//EI JAKOPUITA, VAIN YKSI LASI
					lasi1 = lasiaukkokorkeus - vahennys;
				}
			}
			if(!TAYSLASINEN.KYLLA.equals(ovi.getTayslasinen())){
				if(jakopuu1 > 0){
					//KAKSI JAKOPUUTA, KOLME LASIA
					if(jakopuu2 > 0){
						lasi1 = jakopuu1 - runkopuun_leveys_vaakapuu - vahennys;
						lasi2 = jakopuu2 - jakopuu1 - runkopuun_leveys_jakopuu - vahennys;
						lasi3 = lasiaukkokorkeus- jakopuu2 - runkopuun_leveys_jakopuu - vahennys;
					}
					//YKSI JAKOPUU, KAKSI LASIA
					else{
						lasi1 = jakopuu1 - runkopuun_leveys_vaakapuu - vahennys;
						lasi2 = lasiaukkokorkeus- jakopuu1 - runkopuun_leveys_jakopuu - vahennys;
					}
				}
				else{
					lasi1 = lasiaukkokorkeus - runkopuun_leveys_vaakapuu - vahennys;
				}
			}
		}
		if(!TAYSLASINEN.KYLLA.equals(ovi.getTayslasinen())){
			double vahennys_eriste = 2;
			eriste_korkeus = ovilehden_korkeus - lasiaukkokorkeus - runkopuun_leveys_jakopuu - runkopuun_leveys_vaakapuu - vahennys_eriste;
			eriste_leveys = runkopuun_pituus_vaakapuu - vahennys_eriste;
		}
		lasikoot.put("LASI1_KORKEUS", lasi1);
		lasikoot.put("LASI2_KORKEUS", lasi2);
		lasikoot.put("LASI3_KORKEUS", lasi3);
		lasikoot.put("ERISTE_KORKEUS", eriste_korkeus);
		lasikoot.put("ERISTE_LEVEYS", eriste_leveys);
		lasikoot.put("LASILEVEYS_KAYNTIOVI", lasileveys_kayntiovi);
		return lasikoot;
	}
	

	public static List<Tietokantaolio> hae_kytketyn_lasirakenteet(Ovi2 ovi, List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat){

		//Haetaan kaikki uudet ja vanhat rakenteet ja muodostetaan niista mapit
		HashMap<String, Tietokantaolio> lasirakennetiedot_kaikki_vanhat_map = TietokantaKasittelyHelper.muodosta_listasta_map(lasirakennetiedot_kaikki_vanhat);
		HashMap<String, Tietokantaolio> lasirakennetiedot_kaikki_uudet_map = TietokantaKasittelyHelper.muodosta_listasta_map(lasirakennetiedot_kaikki_uudet);

		//Haetaan lista vanhoista rakenteista
		HashMap<String, String> vastaavat_rakenteet = vastaavat_rakenteet(lasirakennetiedot_kaikki_uudet);
		
		//Mapataan kaikki uudet rakenteet rakennenumeron perusteella
		HashMap<String, Tietokantaolio> lasirakennetiedot_kaikki_uudet_map_by_rakennenumero = new HashMap<String, Tietokantaolio>();
		for(Tietokantaolio lasirakennevaihto: lasirakennetiedot_kaikki_uudet){
			String lasielementin_rak_nro = lasirakennevaihto.getDokumentin_kentat().get("lasielementin_rak_nro").getStringValue();
			lasirakennetiedot_kaikki_uudet_map_by_rakennenumero.put(lasielementin_rak_nro, lasirakennevaihto);
		}
		
		
		HashMap<String, Valinta> valinnat = TietokantaKasittelyCustom.hae_otsikot_laaja();
		List<Tietokantaolio> lasikoot = new Vector<Tietokantaolio>();
		for(int i = 0; i < 3; ++i){
			lasikoot.add(null);
			int numero = i + 1;
			String kenttanimi = "lasipaksuus" + numero + "_sisa";
//			String lasirakenneid = ovi.getDokumentin_kentat().get(kenttanimi).getStringValue();
//			if(!"Ei valittu".equals(lasirakenneid) && !"".equals(lasirakenneid)){
//				Tietokantaolio lasirakennevaihto = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(lasirakenneid, TIETOKANTALUOKKA.LASIRAKENNEVALINTA, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_KAIKKI, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);	
//				lasikoot.set(i, lasirakennevaihto);
//			}

			String lasivahvuusid = ovi.getDokumentin_kentat().get(kenttanimi).getStringValue();
			

			if(lasirakenneuudistus()){
				String lasirakenneid = lasivahvuusid;
				//Etsit‰‰n lasirakenne yhdistetylt‰ listalta
				Tietokantaolio lasirakennevaihto = lasirakennetiedot_kaikki_uudet_map.get(lasirakenneid);	
				if(lasirakennevaihto != null){
					lasikoot.set(i, lasirakennevaihto);
				}
				else{
					//Jos ei lˆydy niin etsit‰‰n lasirakenne vanhalta listalta
					lasirakennevaihto = lasirakennetiedot_kaikki_vanhat_map.get(lasirakenneid);	
					if(lasirakennevaihto != null){
						String lasielementin_rak_nro = lasirakennevaihto.getDokumentin_kentat().get("lasielementin_rak_nro").getStringValue();
						String lasityyppi = lasirakennevaihto.getDokumentin_kentat().get("lasityyppi").getStringValue();
						String hakusana = lasityyppi + "-" + lasielementin_rak_nro;
						String vastaava_uusi_rakennenumero = vastaavat_rakenteet.get(hakusana);
						Tietokantaolio vastaava_uusi_rakenne = lasirakennetiedot_kaikki_uudet_map_by_rakennenumero.get(vastaava_uusi_rakennenumero);
						if(vastaava_uusi_rakenne != null){
							lasikoot.set(i, lasirakennevaihto);
						}
					}
					else{
						if(ovi.getDokumenttiin_kuulumattomat_kentat().keySet().contains("lasirakenneid_hinnastovalinnasta")){
							String lasirakenneid_hinnastovalinnasta = ovi.getDokumenttiin_kuulumattomat_kentat().get("lasirakenneid_hinnastovalinnasta").getStringValue();
							lasirakennevaihto = lasirakennetiedot_kaikki_uudet_map.get(lasirakenneid_hinnastovalinnasta);	
							lasikoot.set(i, lasirakennevaihto);
						}
					}
				}
			}
			else{
				Valinta valinta = valinnat.get(lasivahvuusid);
				if(valinta != null){
					String lasirakenneid = valinta.getLasirakenneid();
					if(!"Ei valittu".equals(lasirakenneid) && !"".equals(lasirakenneid)){
						Tietokantaolio lasirakennevaihto = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(lasirakenneid, TIETOKANTALUOKKA.LASIRAKENNEVALINTA, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_KAIKKI, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);	
						lasikoot.set(i, lasirakennevaihto);
					}
				}
			}
		}
		return lasikoot;
	}
	
	public static void printtaa(String s){
	//	System.out.println(s);
	}
}