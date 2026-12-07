package fi.customer.notesorm;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Vector;

import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.edux.Asetushallinta;
import fi.edux.Piirto3;
import fi.edux.Piirrettavat_muodot.Piirrettava_muoto;
import fi.sentatel.notesorm.Interface_ENUMS;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.Tietokantaolio;
import fi.sentatel.notesorm.TietokantaKasittely.TIETOKANTALUOKKA_ASETUS;

public class TietokantaluokatTuotannon_ohjaus implements Serializable {
	private static final long serialVersionUID = 1L;
	
	public static final String VIEW_OVIMALLIKOHTAISET_KEHATIEDOT = "Ovimallikohtaiset_kehatiedot";
	public static final String VIEW_KEHAVAIHTOEHDOT = "Kehavaihtoehdot";
	public static final String VIEW_KEHATIEDOT = "Kehatiedot";
	public static final String VIEW_LASIRAKENNEVALINTA = "Lasirakennevalinta";
	public static final String VIEW_LASIRAKENNETIEDOT_PALO = "Lasirakennetiedot_PALO";
	public static final String VIEW_LASIRAKENNETIEDOT_TGI = "Lasirakennetiedot_TGI";
	public static final String VIEW_LASIRAKENNETIEDOT_ALU = "Lasirakennetiedot_ALU";
	public static final String VIEW_LASIRAKENNETIEDOT_SPACER = "Lasirakennetiedot_SPACER";
	public static final String VIEW_LASIRAKENNETIEDOT_KAIKKI = "Lasirakennetiedot_KAIKKI";
	public static final String VIEW_LASIRAKENNEVALINTA_PALO = "Lasirakennevalinta_PALO";
	public static final String VIEW_LASIRAKENNEVALINTA_TGI = "Lasirakennevalinta_TGI";
	public static final String VIEW_LASIRAKENNEVALINTA_ALU = "Lasirakennevalinta_ALU";
	public static final String VIEW_LASIRAKENNEVALINTA_SPACER = "Lasirakennevalinta_SPACER";
	public static final String VIEW_LASIRAKENNEVALINTA_KAIKKI = "Lasirakennevalinta_KAIKKI";
	public static final String VIEW_OVIMALLIKOHTAISET_PIIRTOASETUKSET = "Ovimallikohtaiset_piirtoasetukset";
	public static final String VIEW_PIIRTO_OHJEET_BY_OHJEDOKUMENTTIID = "Piirto_ohjeetByOhjedokumenttiID";
	public static final String VIEW_RAKENNEKOHTAISET_ASETUKSET = "Rakennekohtaiset_asetukset";
	public static final String VIEW_POIKKEAVAT_VALOAUKKOASETUKSET = "Levikekohtaiset_valoaukkoasetukset";
	public static final String VIEW_POIKKEAVAT_PIIRTOASETUKSET = "Levikekohtaiset_piirtoasetukset";
	public static final String VIEW_POIKKEAVAT_KEHATIEDOT = "Levikekohtaiset_kehatiedot";
	public static final String VIEW_OVIMALLIKOHTAISET_LASIKOOT = "Ovimallikohtaiset_lasikoot";
	public static final String VIEW_OVIMALLIKOHTAISET_ASETUKSET_BY_OVIMALLIID = "Ovimallikohtaiset_asetuksetByOvimalliID";
	public static final String VIEW_POIKKEAVAT_LASIRAKENNETIEDOT = "Levikekohtaiset_lasirakennetiedot";
	public static final String VIEW_KARMITILAUKSET = "Karmitilaukset";
	public static final String VIEW_TILAUSSARJABYTILAUSSAJAID = "TilaussarjatByTilaussarjaID";
	
	public static final String TUOTANNON_OHJAUS = "tuotannon_ohjaus";

	public static final String VIEW_LASIRAKENNEVALINTA_YHDISTETTY = "Lasirakennevalinta_YHDISTETTY";
	public static final String VIEW_LASIRAKENNETIEDOT_YHDISTETTY = "Lasirakennetiedot_YHDISTETTY";

	public static final String VIEW_LASIRAKENNERAJOITUKSET = "Lasirakennerajoitukset";

	public static final String VIEW_LASIRAKENNETIEDOT_BY_ID = "LasirakennetiedotByID";

	

//	public class DB_Ovimallikohtaiset_piirtoasetukset_paneeliovet extends Tietokantaolio implements Serializable {
//		private static final long serialVersionUID = 1L;
//		
//		public static final String FORM_ID_KENTTA = "asetusid";
//		
//		@Override
//		public List<String> getFormin_kentat_DATE() {
//			return Arrays.asList(
//			);
//		}
//		@Override
//		public List<String> getFormin_kentat_DOUBLE() {
//			return Arrays.asList(
//					"paallekkaisten_samanlaisten_lasien_lkm",
//					"paallekkaisten_samanlaisten_lasien_vali"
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
//					"sivuvali",
//					"ovimalli",
//					"kiinnitystyyppi",
//					"lasisommitelma",
//					"tarkista_ovileveys_950",
//					"piirtoalueen_vasen_reuna",
//					"piirtoalueen_oikea_reuna",
//					"piirtoalueen_ylareuna",
//					"piirtoalueen_alareuna"
//			);
//		}
//		public DB_Ovimallikohtaiset_piirtoasetukset_paneeliovet() {
//			super();
//			this.setOliotyyppi(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_PIIRTOASETUKSET_PANEELIOVET);
//			this.setForm("Ovimallikohtaiset_piirtoasetukset_paneeliovet");
//			this.setFormID_kentta(DB_Ovimallikohtaiset_piirtoasetukset_paneeliovet.FORM_ID_KENTTA);
//		}
//
//
//
//		@Override
//		public List<Interface_ENUMS> getSisaltotyypit() {
//			return Arrays.asList(
//			);
//		}
//		@Override
//		public void tayta_kaikki_tiedot() {
//			// TODO Auto-generated method stub
//			
//		}
//	}

	public class DB_Ovikohtaiset_lasirakennetiedot extends Tietokantaolio implements Serializable {
		private static final long serialVersionUID = 1L;
		public static final String FORM_ID_KENTTA = "asetusid";
		
		@Override
		public List<String> getFormin_kentat_STRING() {
			return Arrays.asList(
					"oviid",
					"kaynti_tai_levikeovi",
					"rakenne",
					"lasitus"
			);
		}

		@Override
		public List<String> getFormin_kentat_LIST() {
			return Arrays.asList(
			);
		}
		@Override
		public List<String> getFormin_kentat_DOUBLE() {
			return Arrays.asList(
			);
		}
		@Override
		public List<String> getFormin_kentat_DATE() {
			return Arrays.asList(
			);
		}
		@Override
		public void tayta_kaikki_tiedot() {
		}
		
		public DB_Ovikohtaiset_lasirakennetiedot() {
			super();
			this.setOliotyyppi(TIETOKANTALUOKKA.OVIKOHTAISET_LASIRAKENNETIEDOT);
			this.setForm("Ovikohtaiset_lasirakennetiedot");
			this.setFormID_kentta(DB_Ovikohtaiset_lasirakennetiedot.FORM_ID_KENTTA);
		}

		@Override
		public List<Interface_ENUMS> getSisaltotyypit() {
			// TODO Auto-generated method stub
			return Arrays.asList(
			);
		}
	}
	
	
	public class DB_Ovikohtaiset_piirtoasetukset extends DB_Ovimallikohtaiset_piirtoasetukset implements Serializable {
		private static final long serialVersionUID = 1L;
		public static final String FORM_ID_KENTTA = "asetusid";
		
		@Override
		public void aseta_valoaukkoid(Tietokantaolio piirto_ohje){
			if(
					"".equals(piirto_ohje.getDokumentin_kentat().get("teksti").getStringValue()) ||
					"Ei valittu".equals(piirto_ohje.getDokumentin_kentat().get("teksti").getStringValue()) ||
					"Ikkuna".equals(piirto_ohje.getDokumentin_kentat().get("teksti").getStringValue())
			){
//				String ovimalliid = this.getDokumentin_kentat().get("ovimalli").getStringValue();
//				piirto_ohje.getDokumentin_kentat().get("valoaukko").setStringValue(Asetushallinta.hae_ovimallin_lasikokovalinta(ovimalliid));
			}
		}
		
		
		@Override
		public void kopioi_ja_tallenna(){
		}
		
		@Override
		public List<String> getFormin_kentat_STRING() {
			return Arrays.asList(
					"oviid",
					"kaynti_tai_levikeovi"
			);
		}
		
		
		public DB_Ovikohtaiset_piirtoasetukset() {
			super();
			this.setOliotyyppi(TIETOKANTALUOKKA.OVIKOHTAISET_PIIRTOASETUKSET);
			this.setForm("Ovikohtaiset_piirtoasetukset");
			this.setFormID_kentta(DB_Ovikohtaiset_piirtoasetukset.FORM_ID_KENTTA);
		}
	}
	
	public class DB_Ovimallikohtaiset_piirtoasetukset extends Tietokantaolio implements Serializable {
		private static final long serialVersionUID = 1L;
		
		public static final String FORM_ID_KENTTA = "asetusid";
		
//		private List<Piirrettava_muoto> piirrettavat_muodot;
//
//		public List<Piirrettava_muoto> getPiirrettavat_muodot() {
//			if(piirrettavat_muodot == null){
//				piirrettavat_muodot = new Vector<Piirrettava_muoto>();
//			}
//			return piirrettavat_muodot;
//		}
//		public void setPiirrettavat_muodot(Vector<Piirrettava_muoto> piirrettavat_muodot) {
//			this.piirrettavat_muodot = piirrettavat_muodot;
//		}
		
		private List<Piirrettava_muoto> piirrettavat_muodot2;

		public List<Piirrettava_muoto> getPiirrettavat_muodot2() {
			if(piirrettavat_muodot2 == null){
				piirrettavat_muodot2 = new Vector<Piirrettava_muoto>();
			}
			return piirrettavat_muodot2;
		}
		public void setPiirrettavat_muodot2(List<Piirrettava_muoto> piirrettavat_muodot2) {
			this.piirrettavat_muodot2 = piirrettavat_muodot2;
		}
		
		@Override
		public List<String> getFormin_kentat_DATE() {
			return Arrays.asList(
			);
		}
		@Override
		public List<String> getFormin_kentat_DOUBLE() {
			return Arrays.asList(
					"ovileveys_alaraja",
					"ovileveys_ylaraja",
					"ovikorkeus_alaraja",
					"ovikorkeus_ylaraja"
			);
		}
		@Override
		public List<String> getFormin_kentat_LIST() {
			return Arrays.asList(
//					"muotojen_piirto_ohjeet"
			);
		}
		
		@Override
		public List<String> getFormin_kentat_STRING() {
			return Arrays.asList(
					"ovimalli",
					"ovirakenne",
					"hakuehto"
			);
		}
		
		public DB_Ovimallikohtaiset_piirtoasetukset() {
			super();
			this.setOliotyyppi(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_PIIRTOASETUKSET);
			this.setForm("Ovimallikohtaiset_piirtoasetukset");
			this.setFormID_kentta(DB_Ovimallikohtaiset_piirtoasetukset.FORM_ID_KENTTA);
		}
		@Override
		public List<Interface_ENUMS> getSisaltotyypit() {
			List<Interface_ENUMS> sisaltotyypit = new Vector<Interface_ENUMS>(); 
			sisaltotyypit.add(TIETOKANTALUOKKA.PIIRTO_OHJE);
			return sisaltotyypit;
		}
		
		public void poista_muoto(Tietokantaolio poistettava_muoto){
			boolean muoto_loytyi = false;
			for(Tietokantaolio muoto: this.hae_piirto_ohjeet_vaaka()){
				if(!muoto_loytyi){
					if(muoto.getUNID().equals(poistettava_muoto.getUNID())){
						this.getSisalto().get(TIETOKANTALUOKKA.PIIRTO_OHJE).remove(muoto);
						muoto.poista_kaikki_tiedot();
						muoto_loytyi = true;
					}
				}
				else{
					muoto.getDokumentin_kentat().get("jarjestysnumero").setDoubleValue(muoto.getDokumentin_kentat().get("jarjestysnumero").getDoubleValue() - 1);
				}
			}
			if(!muoto_loytyi){
				for(Tietokantaolio muoto: this.hae_piirto_ohjeet_pysty()){
					if(!muoto_loytyi){
						if(muoto.getUNID().equals(poistettava_muoto.getUNID())){
							this.getSisalto().get(TIETOKANTALUOKKA.PIIRTO_OHJE).remove(muoto);
							muoto.poista_kaikki_tiedot();
							muoto_loytyi = true;
						}
					}
					else{
						muoto.getDokumentin_kentat().get("jarjestysnumero").setDoubleValue(muoto.getDokumentin_kentat().get("jarjestysnumero").getDoubleValue() - 1);
					}
				}
			}
		}

		public void uusi_pystymuoto(){
			double jarjestysnumero = this.hae_piirto_ohjeet_pysty().size() + 1;
			Tietokantaolio piirto_ohje = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.PIIRTO_OHJE);
			piirto_ohje.getDokumentin_kentat().get("muoto").setStringValue("suora_pystykatkoviiva_paatymerkeilla");
			piirto_ohje.getDokumentin_kentat().get("asetusid").setStringValue(this.getFormID());
			piirto_ohje.getDokumentin_kentat().get("teksti").setStringValue("vapaa_tila");
//			piirto_ohje.getDokumentin_kentat().get("valoaukko").setStringValue(Asetushallinta.hae_ovimallin_lasikokovalinta(ovimalliid));
			piirto_ohje.getDokumentin_kentat().get("jarjestysnumero").setDoubleValue(jarjestysnumero);
			piirto_ohje.tallenna_kaikki_tiedot();
			this.getSisalto().get(TIETOKANTALUOKKA.PIIRTO_OHJE).add(piirto_ohje);
			
		}

		public void liikuta_ylos(Tietokantaolio piirto_ohje){
			double jarjestysnumero = piirto_ohje.getDokumentin_kentat().get("jarjestysnumero").getDoubleValue();
			if(jarjestysnumero > 0){
				for(Tietokantaolio muoto: this.hae_piirto_ohjeet_pysty()){
					double muodon_jarjestysnumero = muoto.getDokumentin_kentat().get("jarjestysnumero").getDoubleValue();
					if((int)(jarjestysnumero - muodon_jarjestysnumero) ==1){
						muoto.getDokumentin_kentat().get("jarjestysnumero").setDoubleValue(muodon_jarjestysnumero + 1);
					}
				}
				piirto_ohje.getDokumentin_kentat().get("jarjestysnumero").setDoubleValue(jarjestysnumero - 1);
			}
		}

		public void liikuta_vasemmalle(Tietokantaolio piirto_ohje){
			double jarjestysnumero = piirto_ohje.getDokumentin_kentat().get("jarjestysnumero").getDoubleValue();
			if(jarjestysnumero > 0){
				for(Tietokantaolio muoto: this.hae_piirto_ohjeet_vaaka()){
					double muodon_jarjestysnumero = muoto.getDokumentin_kentat().get("jarjestysnumero").getDoubleValue();
					if((int)(jarjestysnumero - muodon_jarjestysnumero) ==1){
						muoto.getDokumentin_kentat().get("jarjestysnumero").setDoubleValue(muodon_jarjestysnumero + 1);
					}
				}
				piirto_ohje.getDokumentin_kentat().get("jarjestysnumero").setDoubleValue(jarjestysnumero - 1);
			}
		}
		
		public void aseta_valoaukkoid(Tietokantaolio piirto_ohje){
			if(
					"".equals(piirto_ohje.getDokumentin_kentat().get("teksti").getStringValue()) ||
					"Ei valittu".equals(piirto_ohje.getDokumentin_kentat().get("teksti").getStringValue()) ||
					"Ikkuna".equals(piirto_ohje.getDokumentin_kentat().get("teksti").getStringValue())
			){
				String ovimalliid = this.getDokumentin_kentat().get("ovimalli").getStringValue();
				piirto_ohje.getDokumentin_kentat().get("valoaukko").setStringValue(Asetushallinta.hae_ovimallin_lasikokovalinta(ovimalliid));
			}
		}
		
		public void uusi_vaakamuoto(){
			double jarjestysnumero = this.hae_piirto_ohjeet_vaaka().size() + 1;
			Tietokantaolio piirto_ohje = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.PIIRTO_OHJE);
			piirto_ohje.getDokumentin_kentat().get("muoto").setStringValue("suora_vaakakatkoviiva_paatymerkeilla");
			piirto_ohje.getDokumentin_kentat().get("asetusid").setStringValue(this.getFormID());
			piirto_ohje.getDokumentin_kentat().get("teksti").setStringValue("vapaa_tila");
			piirto_ohje.getDokumentin_kentat().get("jarjestysnumero").setDoubleValue(jarjestysnumero);
			piirto_ohje.tallenna_kaikki_tiedot();
			this.getSisalto().get(TIETOKANTALUOKKA.PIIRTO_OHJE).add(piirto_ohje);

		}
		
		public void kopioi_ja_tallenna(){
			Tietokantaolio kopio = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_PIIRTOASETUKSET);
			for(String kenttanimi: this.getFormin_kentat_STRING()){
				kopio.getDokumentin_kentat().put(kenttanimi, this.getDokumentin_kentat().get(kenttanimi));
			}			
			for(String kenttanimi: this.getFormin_kentat_DATE()){
				kopio.getDokumentin_kentat().put(kenttanimi, this.getDokumentin_kentat().get(kenttanimi));
			}
			for(String kenttanimi: this.getFormin_kentat_DOUBLE()){
				kopio.getDokumentin_kentat().put(kenttanimi, this.getDokumentin_kentat().get(kenttanimi));
			}
			for(String kenttanimi: this.getFormin_kentat_LIST()){
				kopio.getDokumentin_kentat().put(kenttanimi, this.getDokumentin_kentat().get(kenttanimi));
			}
			kopio.tallenna_kaikki_tiedot();
			
			for(Tietokantaolio piirto_ohje: this.getSisalto().get(TIETOKANTALUOKKA.PIIRTO_OHJE)){
				Tietokantaolio k2 = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.PIIRTO_OHJE);
				for(String kenttanimi: piirto_ohje.getFormin_kentat_STRING()){
					k2.getDokumentin_kentat().put(kenttanimi, piirto_ohje.getDokumentin_kentat().get(kenttanimi));
				}			
				for(String kenttanimi: piirto_ohje.getFormin_kentat_DATE()){
					k2.getDokumentin_kentat().put(kenttanimi, piirto_ohje.getDokumentin_kentat().get(kenttanimi));
				}
				for(String kenttanimi: piirto_ohje.getFormin_kentat_DOUBLE()){
					k2.getDokumentin_kentat().put(kenttanimi, piirto_ohje.getDokumentin_kentat().get(kenttanimi));
				}
				for(String kenttanimi: piirto_ohje.getFormin_kentat_LIST()){
					k2.getDokumentin_kentat().put(kenttanimi, piirto_ohje.getDokumentin_kentat().get(kenttanimi));
				}
				k2.getDokumentin_kentat().get("asetusid").setStringValue(kopio.getFormID());
				k2.tallenna_kaikki_tiedot();
			}
		}
		
		public List<Tietokantaolio> hae_piirto_ohjeet_vaaka(){
			List<Tietokantaolio> ohjeet = new Vector<Tietokantaolio>();
			for(Tietokantaolio ohjedokumentti: this.getSisalto().get(TIETOKANTALUOKKA.PIIRTO_OHJE)){
				if("suora_vaakakatkoviiva_paatymerkeilla".equals(ohjedokumentti.getDokumentin_kentat().get("muoto").getStringValue())){
					//bugikorjaus levikkeen piirtosivulle, seuraavat kolme riviä, lisätty 05.06.2020
					//ei tietoa miksi teksti-kentän arvo joskus tyhjenee mutta tällä varmistetaan
					//ettei arvo koskaan ole tyhjä
//					if("".equals(ohjedokumentti.getDokumentin_kentat().get("teksti").getStringValue())){
//						ohjedokumentti.getDokumentin_kentat().get("teksti").setStringValue("vapaa_tila");
//					}
					ohjeet.add(ohjedokumentti);
				}
			}
			Collections.sort(ohjeet, TietokantaluokatTuotannon_ohjaus.PIIRTO_OHJELAJITTELU_JARJESTYSNUMERON_PERUSTEELLA);
			return ohjeet;
		}
		
		public List<Tietokantaolio> hae_piirto_ohjeet_pysty(){
			List<Tietokantaolio> ohjeet = new Vector<Tietokantaolio>();
			for(Tietokantaolio ohjedokumentti: this.getSisalto().get(TIETOKANTALUOKKA.PIIRTO_OHJE)){
				if("suora_pystykatkoviiva_paatymerkeilla".equals(ohjedokumentti.getDokumentin_kentat().get("muoto").getStringValue())){

					ohjeet.add(ohjedokumentti);
				}
			}
			Collections.sort(ohjeet, TietokantaluokatTuotannon_ohjaus.PIIRTO_OHJELAJITTELU_JARJESTYSNUMERON_PERUSTEELLA);
			return ohjeet;
		}
		
		@Override
		public void tayta_kaikki_tiedot() {
			this.getSisalto().put(TIETOKANTALUOKKA.PIIRTO_OHJE, new Vector<Tietokantaolio>());
			for(Tietokantaolio ohjedokumentti: TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanalla(this.getFormID(), TIETOKANTALUOKKA.PIIRTO_OHJE, TietokantaluokatTuotannon_ohjaus.VIEW_PIIRTO_OHJEET_BY_OHJEDOKUMENTTIID, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS)){
				this.getSisalto().get(TIETOKANTALUOKKA.PIIRTO_OHJE).add(ohjedokumentti);
			}
		}
	}
	
	public class DB_Piirto_ohje extends Tietokantaolio implements Serializable {
		private static final long serialVersionUID = 1L;
		
		public static final String FORM_ID_KENTTA = "piirto_ohjeid";
		
		@Override
		public List<String> getFormin_kentat_DATE() {
			return Arrays.asList(
			);
		}
		@Override
		public List<String> getFormin_kentat_DOUBLE() {
			return Arrays.asList(
					"jarjestysnumero",
					"mitta"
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
					"asetusid",
					"muoto",
					"teksti",
					"valoaukko"
//					"elementti"
			);
		}
		
		public DB_Piirto_ohje() {
			super();
			this.setOliotyyppi(TIETOKANTALUOKKA.PIIRTO_OHJE);
			this.setForm("Piirto_ohje");
			this.setFormID_kentta(DB_Piirto_ohje.FORM_ID_KENTTA);
		}
		@Override
		public List<Interface_ENUMS> getSisaltotyypit() {
			List<Interface_ENUMS> sisaltotyypit = new Vector<Interface_ENUMS>(); 
			return sisaltotyypit;
		}
		@Override
		public void tayta_kaikki_tiedot() {
		}
	}

	
	public class DB_Ovikohtainen_valoaukko extends DB_Ovimallikohtaiset_lasikoot implements Serializable {
		private static final long serialVersionUID = 1L;
		@Override
		public List<String> getFormin_kentat_STRING() {
			return Arrays.asList(
					"hakutasmennys",
					"kiinnitystyyppi",
					"oviid",
					"lasiaukkotyyppi",
					"kaynti_tai_levikeovi",
					"lasituskentta"
					
			);
		}
		
		public DB_Ovikohtainen_valoaukko() {
			super();
			this.setOliotyyppi(TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET);
			this.setForm("Ovikohtainen_valoaukko");
			this.setFormID_kentta(DB_Ovikohtainen_valoaukko.FORM_ID_KENTTA);
		}
	}
	
	public class DB_Ovimallikohtaiset_lasikoot extends Tietokantaolio implements Serializable {
		private static final long serialVersionUID = 1L;
		
		public static final String FORM_ID_KENTTA = "asetusid";
		
		@Override
		public List<String> getFormin_kentat_DATE() {
			return Arrays.asList(
			);
		}
		@Override
		public List<String> getFormin_kentat_DOUBLE() {
			return Arrays.asList(
					"kpl",
					"halkaisija",
					"lasikorkeus1",
					"lasileveys1",
					"ovileveys_alaraja",
					"ovileveys_ylaraja",
					"ovikorkeus_alaraja",
					"ovikorkeus_ylaraja"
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
					"hakutasmennys",
					"kiinnitystyyppi",
					"ovimalli",
					"lasiaukkotyyppi",
					"lasituskentta"
					
			);
		}
		
		public DB_Ovimallikohtaiset_lasikoot() {
			super();
			this.setOliotyyppi(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_LASIKOOT);
			this.setForm("Ovimallikohtaiset_lasikoot");
			this.setFormID_kentta(DB_Ovimallikohtaiset_lasikoot.FORM_ID_KENTTA);
		}
		@Override
		public List<Interface_ENUMS> getSisaltotyypit() {
			// TODO Auto-generated method stub
			return new Vector<Interface_ENUMS>();
		}
		@Override
		public void tayta_kaikki_tiedot() {
		}
	}
	
	public class DB_Ovikohtaiset_kehatiedot extends DB_Ovimallikohtaiset_kehatiedot implements Serializable {
		private static final long serialVersionUID = 1L;
		@Override
		public List<String> getFormin_kentat_STRING() {
			return Arrays.asList(
					"oviid",
					"sisakeha",
					"ulkokeha",
					"kaynti_tai_levikeovi"
			);
		}
		
		public DB_Ovikohtaiset_kehatiedot() {
			super();
			this.setOliotyyppi(TIETOKANTALUOKKA.OVIKOHTAISET_KEHATIEDOT);
			this.setForm("Ovikohtainen_kehatieto");
			this.setFormID_kentta(DB_Ovikohtaiset_kehatiedot.FORM_ID_KENTTA);
		}
	}
	
	public class DB_Ovimallikohtaiset_kehatiedot extends Tietokantaolio implements Serializable {
		private static final long serialVersionUID = 1L;
		
		public static final String FORM_ID_KENTTA = "asetusid";
		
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
					
				"sisakehat_rakenteittain",
				"ulkokehat_rakenteittain",
				"sisakehat_rakenteittain_turvalasi",
				"ulkokehat_rakenteittain_turvalasi",
				
				"sisakehat_rakenteittain_sisaanpainaukeava",
				"ulkokehat_rakenteittain_sisaanpainaukeava",
				"sisakehat_rakenteittain_turvalasi_sisaanpainaukeava",
				"ulkokehat_rakenteittain_turvalasi_sisaanpainaukeava"
				
			);
		}
		
		@Override
		public List<String> getFormin_kentat_STRING() {
			return Arrays.asList(
					"valittu_valoaukko",
					"onko_turvalasi",
					"ovimalli"
			);
		}
		
		public DB_Ovimallikohtaiset_kehatiedot() {
			super();
			this.setOliotyyppi(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_KEHATIEDOT);
			this.setForm("Ovimallikohtaiset_kehatiedot");
			this.setFormID_kentta(DB_Ovimallikohtaiset_kehatiedot.FORM_ID_KENTTA);
		}
		@Override
		public List<Interface_ENUMS> getSisaltotyypit() {
			// TODO Auto-generated method stub
			return new Vector<Interface_ENUMS>();
		}
		@Override
		public void tayta_kaikki_tiedot() {
		}
	}
	
	public class DB_Ovimallikohtaiset_asetukset extends Tietokantaolio implements Serializable {
		private static final long serialVersionUID = 1L;
		
		public static final String FORM_ID_KENTTA = "ovimallin_lasitiedot_id";
		
		@Override
		public List<String> getFormin_kentat_DATE() {
			return Arrays.asList(
			);
		}
		@Override
		public List<String> getFormin_kentat_DOUBLE() {
			return Arrays.asList(
					"lasikorkeus1",
					"lasileveys1",
					
					"lasileveys8levea",
					"lasileveys9levea",
					"lasileveys10levea",
					"lasileveys11levea",
					"halkaisija",
					
					"ruutujen_maara",
					"vaakapienojen_maara",
					"kehien_maara"
			);
		}
		@Override
		public List<String> getFormin_kentat_LIST() {
			return Arrays.asList(
//					"kehatietoasetukset_rakenteittain",
					"sisakehat_rakenteittain",
					"ulkokehat_rakenteittain",
					"sisakehat_rakenteittain_turvalasi",
					"ulkokehat_rakenteittain_turvalasi",
					"muotojen_piirto_ohjeet"
			);
		}
		
		@Override
		public List<String> getFormin_kentat_STRING() {
			return Arrays.asList(
//					"tarkista_ovileveys_950",
//					"muoto",
					"kiinnitystyyppi",
					"ovimalli",
//					"ovirakenne",
					"lasiaukkotyyppi",
//					"sivuvali",
//					"sisakeha",
//					"ulkokeha",
					"onko_turvalasi"
//					"kehat_poikkeaa_yleissaannoista"
			);
		}
		
		public DB_Ovimallikohtaiset_asetukset() {
			super();
			this.setOliotyyppi(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_ASETUKSET);
			this.setForm("Ovimallin_lasitiedot");
			this.setFormID_kentta(DB_Ovimallikohtaiset_asetukset.FORM_ID_KENTTA);
		}
		@Override
		public List<Interface_ENUMS> getSisaltotyypit() {
			// TODO Auto-generated method stub
			return new Vector<Interface_ENUMS>();
		}
		@Override
		public void tayta_kaikki_tiedot() {
		}
	}

	public class DB_Karmitilaus extends Tietokantaolio implements Serializable {
		private static final long serialVersionUID = 1L;
		
		public static final String FORM_ID_KENTTA = "karmitilausid";
		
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
					"oman_tuotannon_ovet"
			);
		}
		
		@Override
		public List<String> getFormin_kentat_STRING() {
			return Arrays.asList(
			);
		}
		
		public DB_Karmitilaus() {
			super();
			this.setOliotyyppi(TIETOKANTALUOKKA.KARMITILAUS);
			this.setForm("Karmitilaus");
			this.setFormID_kentta(DB_Karmitilaus.FORM_ID_KENTTA);
		}



		@Override
		public List<Interface_ENUMS> getSisaltotyypit() {
			List<Interface_ENUMS> sisaltotyypit = new Vector<Interface_ENUMS>(); 
			return sisaltotyypit;
		}
		@Override
		public void tayta_kaikki_tiedot() {
			// TODO Auto-generated method stub
			
		}
	}

	public class DB_Lasirakennerajoitus extends Tietokantaolio implements Serializable {
		private static final long serialVersionUID = 1L;
		
		public static final String FORM_ID_KENTTA = "id";
		
		@Override
		public List<String> getFormin_kentat_DATE() {
			return Arrays.asList(
			);
		}
		@Override
		public List<String> getFormin_kentat_DOUBLE() {
			return Arrays.asList(
					"aloitusindeksi",
					"lopetusindeksi",
					"aloitusindeksi2",
					"lopetusindeksi2"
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
					"ovirakenneid",
					"haku"
			);
		}
		
		public DB_Lasirakennerajoitus() {
			super();
			this.setOliotyyppi(TIETOKANTALUOKKA.LASIRAKENNERAJOITUS);
			this.setForm("lasirakennerajoitus");
			this.setFormID_kentta(DB_Lasirakennerajoitus.FORM_ID_KENTTA);
		}



		@Override
		public List<Interface_ENUMS> getSisaltotyypit() {
			List<Interface_ENUMS> sisaltotyypit = new Vector<Interface_ENUMS>(); 
			return sisaltotyypit;
		}
		@Override
		public void tayta_kaikki_tiedot() {
			// TODO Auto-generated method stub
			
		}
	}

	public class DB_Kehatiedot extends Tietokantaolio implements Serializable {
		private static final long serialVersionUID = 1L;
		
		public static final String FORM_ID_KENTTA = "kehatiedotid";
		
		@Override
		public List<String> getFormin_kentat_DATE() {
			return Arrays.asList(
			);
		}
		@Override
		public List<String> getFormin_kentat_DOUBLE() {
			return Arrays.asList(
					"kehat",
					"kehat2",
					"paksuus"
			);
		}
		@Override
		public List<String> getFormin_kentat_LIST() {
			return Arrays.asList(
					"ovimallit"
			);
		}
		
		@Override
		public List<String> getFormin_kentat_STRING() {
			return Arrays.asList(
					"avautumissuunta",
					"lasityyppi",
					"ovirakenne",
					"onko_turvalasi",
					"kehatyyppi",
					"materiaali",
					"sisakeha",
					"ulkokeha"
			);
		}
		
		public DB_Kehatiedot() {
			super();
			this.setOliotyyppi(TIETOKANTALUOKKA.KEHATIEDOT);
			this.setForm("Kehatiedot");
			this.setFormID_kentta(DB_Kehatiedot.FORM_ID_KENTTA);
		}



		@Override
		public List<Interface_ENUMS> getSisaltotyypit() {
			List<Interface_ENUMS> sisaltotyypit = new Vector<Interface_ENUMS>(); 
			return sisaltotyypit;
		}
		@Override
		public void tayta_kaikki_tiedot() {
			// TODO Auto-generated method stub
			
		}
	}

	public class DB_Rakennekohtainen_asetus extends Tietokantaolio implements Serializable {
		private static final long serialVersionUID = 1L;
		
		public static final String FORM_ID_KENTTA = "asetusid";
		
		@Override
		public List<String> getFormin_kentat_DATE() {
			return Arrays.asList(
			);
		}
		@Override
		public List<String> getFormin_kentat_DOUBLE() {
			return Arrays.asList(
					"ovikorkeusvahennys_runkopuun_pituus",
					"ovikorkeusvahennys_karmipituus",
					"ovileveysvahennys_kynnyksen_pituus",
					"runkopuun_paksuus",
					"runkopuun_leveys_pystypuu",
					"runkopuun_leveys_vaakapuu",
					"ajovahennys",
					"vahennys_tasajakoinen_pariovi_vaakurunkopuun_pituus_kayntiovi",
					"vahennys_tasajakoinen_pariovi_vaakurunkopuun_pituus_levikeovi",
					"kynnyksen_paksuus_ulkoapain",
					"karmin_sisaleveys",
					"kayntivali"
			);
		}
		@Override
		public List<String> getFormin_kentat_LIST() {
			return Arrays.asList(
					""
			);
		}
		
		@Override
		public List<String> getFormin_kentat_STRING() {
			return Arrays.asList(
					"eriste",
					"ovirakenne"
			);
		}
		
		public DB_Rakennekohtainen_asetus() {
			super();
			this.setOliotyyppi(TIETOKANTALUOKKA.RAKENNEKOHTAINEN_ASETUS);
			this.setForm("Rakennekohtainen_asetus");
			this.setFormID_kentta(DB_Kehatiedot.FORM_ID_KENTTA);
		}



		@Override
		public List<Interface_ENUMS> getSisaltotyypit() {
			List<Interface_ENUMS> sisaltotyypit = new Vector<Interface_ENUMS>(); 
			return sisaltotyypit;
		}
		@Override
		public void tayta_kaikki_tiedot() {
			// TODO Auto-generated method stub
			
		}
	}

	public class DB_Lasirakennetiedot extends Tietokantaolio implements Serializable {
		private static final long serialVersionUID = 1L;
		
		public static final String FORM_ID_KENTTA = "valoaukkotiedotid";
		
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
					"ovimallit"
			);
		}
		
		@Override
		public List<String> getFormin_kentat_STRING() {
			return Arrays.asList(
					"nayta_pronetissa",
					"vastaavuus",
					"lasielementin_rak_nro",
					"lasielementin_rakenne",
					"ovirakenne",
					"onko_turvalasi",
					"lasityyppi",
					"lasitus"
			);
		}
		
		public DB_Lasirakennetiedot() {
			super();
			this.setOliotyyppi(TIETOKANTALUOKKA.LASIRAKENNETIEDOT);
			this.setForm("Lasirakennetiedot");
			this.setFormID_kentta(DB_Lasirakennetiedot.FORM_ID_KENTTA);
		}



		@Override
		public List<Interface_ENUMS> getSisaltotyypit() {
			List<Interface_ENUMS> sisaltotyypit = new Vector<Interface_ENUMS>(); 
			return sisaltotyypit;
		}
		@Override
		public void tayta_kaikki_tiedot() {
			// TODO Auto-generated method stub
			
		}
	}

	public class DB_Lasirakennevalinta extends Tietokantaolio implements Serializable {
		private static final long serialVersionUID = 1L;
		
		public static final String FORM_ID_KENTTA = "rakennevalintaid";
		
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
					"ovimallit",
					"ovimallit_sisaanpainaukeava"
			);
		}
		
		@Override
		public List<String> getFormin_kentat_STRING() {
			return Arrays.asList(
					"karkaistu",
					"lasirakenne",
					"lasielementin_rak_nro",
					"lasielementin_rakenne",
					"ovirakenne",
					"onko_turvalasi",
					"lasityyppi",
					"lasitus",
					"lasituskentta"
			);
		}
		
		public DB_Lasirakennevalinta() {
			super();
			this.setOliotyyppi(TIETOKANTALUOKKA.LASIRAKENNEVALINTA);
			this.setForm("Lasirakennevalinta");
			this.setFormID_kentta(DB_Lasirakennevalinta.FORM_ID_KENTTA);
		}



		@Override
		public List<Interface_ENUMS> getSisaltotyypit() {
			List<Interface_ENUMS> sisaltotyypit = new Vector<Interface_ENUMS>(); 
			return sisaltotyypit;
		}
		@Override
		public void tayta_kaikki_tiedot() {
			// TODO Auto-generated method stub
			
		}
	}
	
	public class Kehavaihtoehto extends Tietokantaolio implements Serializable{
		private static final long serialVersionUID = 1L;
		
		public static final String FORM_ID_KENTTA = "kehavaihtoehtoid";
		
		@Override
		public List<String> getFormin_kentat_DATE() {
			return Arrays.asList(
			);
		}
		@Override
		public List<String> getFormin_kentat_DOUBLE() {
			return Arrays.asList(
					"kyntesyvyys",
					"ruutujen_maara"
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
					"profiili",
					"lisatiedot",
					"materiaali",
					"muoto",
					"nimi"
			);
		}
		public Kehavaihtoehto() {
			super();
			this.setOliotyyppi(TIETOKANTALUOKKA.KEHAVAIHTOEHTO);
			this.setForm("Kehavaihtoehto");
			this.setFormID_kentta(Kehavaihtoehto.FORM_ID_KENTTA);
		}



		@Override
		public List<Interface_ENUMS> getSisaltotyypit() {
			return Arrays.asList(
			);
		}
		@Override
		public void tayta_kaikki_tiedot(){
		}
	}
	
	public class DB_Asetus extends Tietokantaolio implements Serializable{
		private static final long serialVersionUID = 1L;
		
		public static final String FORM_ID_KENTTA = "asetusid";
		
		@Override
		public List<String> getFormin_kentat_DATE() {
			return Arrays.asList(
			);
		}
		@Override
		public List<String> getFormin_kentat_DOUBLE() {
			return Arrays.asList(
					"jarjestysnumero"
			);
		}
		@Override
		public List<String> getFormin_kentat_LIST() {
			return Arrays.asList(
					"multivaluefield",
					"tagit"
			);
		}
		
		@Override
		public List<String> getFormin_kentat_STRING() {
			return Arrays.asList( 
					"avain",
					"arvo"
			);
		}
		public DB_Asetus() {
			super();
			this.setOliotyyppi(TIETOKANTALUOKKA_ASETUS.ASETUS);
			this.setForm("Asetus");
			this.setFormID_kentta(DB_Asetus.FORM_ID_KENTTA);
		}



		@Override
		public List<Interface_ENUMS> getSisaltotyypit() {
			return Arrays.asList(
			);
		}
		@Override
		public void tayta_kaikki_tiedot(){
		}
	}


	public class DB_Tilaussarja extends Tietokantaolio implements Serializable {
		private static final long serialVersionUID = 1L;
		
		public static final String FORM_ID_KENTTA = "tilaussarjaid";
		
		@Override
		public List<String> getFormin_kentat_DATE() {
			return Arrays.asList(
			);
		}
		@Override
		public List<String> getFormin_kentat_DOUBLE() {
			return Arrays.asList(
					"ovien_lkm",
					"jarjestysnumero"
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
					"tyhjennetty",
					"lukittu_tuotantoviikko",
					"lukittu_tuotantovuosi",
					"nimi",
					"tavarat_tilattu",
					DB_Karmitilaus.FORM_ID_KENTTA
			);
		}
		
		public DB_Tilaussarja() {
			super();
			this.setOliotyyppi(TIETOKANTALUOKKA.TILAUSSARJA);
			this.setForm("Tilaussarja");
			this.setFormID_kentta(DB_Tilaussarja.FORM_ID_KENTTA);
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
	
	
	public class DB_Kapasiteettimerkinta extends Tietokantaolio implements Serializable {
		private static final long serialVersionUID = 1L;
		
		public static final String FORM_ID_KENTTA = "kapasiteettimerkintaid";
		
		@Override
		public List<String> getFormin_kentat_DATE() {
			return Arrays.asList(
			);
		}
		@Override
		public List<String> getFormin_kentat_DOUBLE() {
			return Arrays.asList(
					"kapasiteetti"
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
					"oviluokka",
					"tuotantoviikko"
			);
		}
		public DB_Kapasiteettimerkinta() {
			super();
			this.setOliotyyppi(TIETOKANTALUOKKA.KAPASITEETTIMERKINTA);
			this.setForm("Kapasiteettimerkinta");
			this.setFormID_kentta(DB_Kapasiteettimerkinta.FORM_ID_KENTTA);
		}



		@Override
		public List<Interface_ENUMS> getSisaltotyypit() {
			return Arrays.asList(
			);
		}
		@Override
		public void tayta_kaikki_tiedot() {
			// TODO Auto-generated method stub
			
		}
	}
    public static Comparator<Tietokantaolio> PIIRTO_OHJELAJITTELU_JARJESTYSNUMERON_PERUSTEELLA= new Comparator<Tietokantaolio>() {
        public int compare(Tietokantaolio o1, Tietokantaolio o2) {
        	double t1 = o1.getDokumentin_kentat().get("jarjestysnumero").getDoubleValue();
        	double t2 = o2.getDokumentin_kentat().get("jarjestysnumero").getDoubleValue();
        	if(t1 > t2){
        		return 1;
        	}
        	if(t2 > t1){
        		return -1;
        	}
        	return 0;
        }
    };
}
