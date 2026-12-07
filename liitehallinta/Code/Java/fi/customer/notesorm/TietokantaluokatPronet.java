package fi.customer.notesorm;

import java.io.Serializable;
import java.util.Arrays;
import java.util.List;
import java.util.Vector;

import testipackage.Ovi2;

import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Interface_ENUMS;
import fi.sentatel.notesorm.Tietokantaolio;

public class TietokantaluokatPronet implements Serializable {
	private static final long serialVersionUID = 1L;
	public static final String PRONET = "pronet";

	public static final String VIEW_OVET_BY_TILAUSID = "(ovetByTilausID)";
	public static final String VIEW_KAIKKI_OVIMALLIT = "(kaikkiovimallit)";
	public static final String VIEW_KAIKKI_TALOMALLIT = "(talomallitByTalomalliID)";
	public static final String VIEW_TILAUS_BY_TILAUSNUMERO = "(tilausByTilausnumero)";
	public static final String VIEW_TILAUKSET_BY_TILAUSID = "(tilauksetByTilausID)";

	public class frmTalomalli extends Tietokantaolio implements Serializable {
		private static final long serialVersionUID = 1L;
		
		public static final String FORM_ID_KENTTA = "talomalliid";
		
		@Override
		public List<String> getFormin_kentat_DATE() {
			return Arrays.asList(
			);
		}
		@Override
		public List<String> getFormin_kentat_DOUBLE() {
			return Arrays.asList(
			);
		}
		@Override
		public List<String> getFormin_kentat_LIST() {
			return Arrays.asList(
			);
		}
		
		@Override
		public List<String> getFormin_kentat_STRING() {
			return Arrays.asList(
					"talomalli",
					"talotyyliluokka"
			);
		}
		public frmTalomalli() {
			super();
			this.setOliotyyppi(TIETOKANTALUOKKA.FRM_TALOMALLI);
			this.setForm("frmTalomalli");
			this.setFormID_kentta(frmTalomalli.FORM_ID_KENTTA);
			this.setSovellus(PRONET);
		}



		@Override
		public List<Interface_ENUMS> getSisaltotyypit() {
			List<Interface_ENUMS> sisaltotyypit = new Vector<Interface_ENUMS>(); 
			sisaltotyypit.add(TIETOKANTALUOKKA.OVI);
			return sisaltotyypit;
		}
		@Override
		public void tayta_kaikki_tiedot() {
			// TODO Auto-generated method stub
			
		}
		
		public void uusi_lasikokoasetus(){
			Tietokantaolio uusi_asetus = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_LASIKOOT);
			uusi_asetus.getDokumentin_kentat().get("ovimalli").setStringValue(this.getFormID());
			uusi_asetus.tallenna_kaikki_tiedot();
		}
		
		public void uusi_piirtoasetus_ulko_ovi(){
			Tietokantaolio uusi_asetus = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_PIIRTOASETUKSET);
			uusi_asetus.getDokumentin_kentat().get("ovimalli").setStringValue(this.getFormID());
			uusi_asetus.tallenna_kaikki_tiedot();
		}
		
//		public void uusi_piirtoasetus_paneeliovi(){
//			Tietokantaolio uusi_asetus = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_PIIRTOASETUKSET_PANEELIOVET);
//			uusi_asetus.getDokumentin_kentat().get("ovimalli").setStringValue(this.getFormID());
//			uusi_asetus.tallenna_kaikki_tiedot();
//		}
	}

	public class DB_Tilaus extends Tietokantaolio implements Serializable {
		private static final long serialVersionUID = 1L;
		
		public static final String FORM_ID_KENTTA = "tilausid";
		
		@Override
		public List<String> getFormin_kentat_DATE() {
			return Arrays.asList(
				"tarjouspvm"
			);
		}
		@Override
		public List<String> getFormin_kentat_DOUBLE() {
			return Arrays.asList(
				"prioriteetti_tuotannossa"
			);
		}
		@Override
		public List<String> getFormin_kentat_LIST() {
			return Arrays.asList(
			);
		}
		
		@Override
		public List<String> getFormin_kentat_STRING() {
			return Arrays.asList(
					"asiakasid",
					"yhteyshenkilo",
					"laskutusosoite",
					"postinumero",
					"postinumero2",
					"paikkakunta",
					"paikkakunta2",
					"puhelin",
					"vpuhelin",
					"tilausnumero",
					"tilausnumero_vienti",
					"merkki",
					"toimitusviikko",
					"toimitusvuosi",
					"vastaanottaja",
					"toimitusosoite",
					"viite",
					"toimitustapa",
					"tila",
					"varastosiirto"
			);
		}
		public DB_Tilaus() {
			super();
			this.setOliotyyppi(TIETOKANTALUOKKA.TILAUS);
			this.setForm("Reklamaatio");
			this.setFormID_kentta(DB_Tilaus.FORM_ID_KENTTA);
			this.setSovellus(PRONET);
		}



		@Override
		public List<Interface_ENUMS> getSisaltotyypit() {
			List<Interface_ENUMS> sisaltotyypit = new Vector<Interface_ENUMS>(); 
			sisaltotyypit.add(TIETOKANTALUOKKA.OVI);
			return sisaltotyypit;
		}
		@Override
		public void tayta_kaikki_tiedot() {
			// TODO Auto-generated method stub
			
		}
	}


	public class DB_Lisavaruste extends Tietokantaolio implements Serializable {
		private static final long serialVersionUID = 1L;
		
		public static final String FORM_ID_KENTTA = "tilausid";
		
		@Override
		public List<String> getFormin_kentat_DATE() {
			return Arrays.asList(
			);
		}
		@Override
		public List<String> getFormin_kentat_DOUBLE() {
			return Arrays.asList(
					"kpl",
					"apumitta_korkeus_ylhaalta",
					"apumitta_korkeus_alhaalta",
					"apumitta_leveys",
					"potkupelti_korkeus"
			);
		}
		@Override
		public List<String> getFormin_kentat_LIST() {
			return Arrays.asList(
			);
		}
		
		@Override
		public List<String> getFormin_kentat_STRING() {
			return Arrays.asList(
//					"valinta",
					"valintaid",
					"kysykpl",// 1 jos pit‰‰ kysy‰
					Ovi2.FORM_ID_KENTTA
			);
		}
		public DB_Lisavaruste() {
			super();
			this.setOliotyyppi(TIETOKANTALUOKKA.LISAVARUSTE);
			this.setForm("Lisavaruste");
			this.setFormID_kentta(DB_Lisavaruste.FORM_ID_KENTTA);
			this.setSovellus(PRONET);
		}



		@Override
		public List<Interface_ENUMS> getSisaltotyypit() {
			List<Interface_ENUMS> sisaltotyypit = new Vector<Interface_ENUMS>(); 
			sisaltotyypit.add(TIETOKANTALUOKKA.OVI);
			return sisaltotyypit;
		}
		@Override
		public void tayta_kaikki_tiedot() {
			// TODO Auto-generated method stub
			
		}
	}

//
//	public class DB_Valinta extends Tietokantaolio implements Serializable {
//		private static final long serialVersionUID = 1L;
//		
//		public static final String FORM_ID_KENTTA = "valintaid";
//		
//		@Override
//		public List<String> getFormin_kentat_DATE() {
//			return Arrays.asList(
//			);
//		}
//		@Override
//		public List<String> getFormin_kentat_DOUBLE() {
//			return Arrays.asList(
//			);
//		}
//		@Override
//		public List<String> getFormin_kentat_LIST() {
//			return Arrays.asList(
//			);
//		}
//		
//		@Override
//		public List<String> getFormin_kentat_STRING() {
//			return Arrays.asList(
//					"nimi",
//					DB_Valinta.FORM_ID_KENTTA
//			);
//		}
//		public DB_Valinta() {
//			super();
//			this.setOliotyyppi(TIETOKANTALUOKKA.VALINTA);
//			this.setForm("Valinta");
//			this.setFormID_kentta(DB_Valinta.FORM_ID_KENTTA);
//			this.setSovellus(PRONET);
//		}
//
//
//
//		@Override
//		public List<Interface_ENUMS> getSisaltotyypit() {
//			List<Interface_ENUMS> sisaltotyypit = new Vector<Interface_ENUMS>(); 
//			return sisaltotyypit;
//		}
//		@Override
//		public void tayta_kaikki_tiedot() {
//			// TODO Auto-generated method stub
//			
//		}
//	}

	
}
