package fi.edux;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import testipackage.Ovi2;
import testipackage.Oviluonti;
import testipackage.ENUMS.OVILUOKKA;
import testipackage.ENUMS.TAYSLASINEN;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.TietokantaluokatPronet;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus.DB_Ovimallikohtaiset_kehatiedot;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus.DB_Ovimallikohtaiset_piirtoasetukset;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.Kayttoliittymamalli;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;
 
public class Asetushallinta extends Kayttoliittymamalli implements Serializable {
	private static final long serialVersionUID = 1L;

	/////////////////////////////
	//MUUTTUJIEN MääRITTELY ALKAA
	/////////////////////////////

	
	List<Tietokantaolio> naytettavat_asetukset;
	
	public List<Tietokantaolio> getNaytettavat_asetukset() {
		return naytettavat_asetukset;
	}
	
	public List<Tietokantaolio> getNaytettavat_ovimallikohtaiset_asetukset() {
		if(naytettavat_asetukset == null){
			naytettavat_asetukset = hae_kaikki_ovimallikohtaiset_asetukset();
			for(Tietokantaolio asetus: naytettavat_asetukset){
				asetus.tayta_kaikki_tiedot();
			}
		}
		return naytettavat_asetukset;
	}
	
	public List<Tietokantaolio> getNaytettavat_ovimallikohtaiset_lasikoot() {
		if(naytettavat_asetukset == null){
			naytettavat_asetukset = hae_kaikki_ovimallikohtaiset_lasikoot();
			for(Tietokantaolio asetus: naytettavat_asetukset){
				asetus.tayta_kaikki_tiedot();
			}
		}
		return naytettavat_asetukset;
	}

//	public List<Tietokantaolio> getNaytettavat_ovimallikohtaiset_piirtoasetukset_paneeliovet() {
//		return hae_kaikki_ovimallikohtaiset_piirtoasetukset_paneeliovet();
//	}
	
	public List<Tietokantaolio> getNaytettavat_ovimallikohtaiset_piirtoasetukset(String valittu_ovimalli) {
		if(naytettavat_asetukset == null){
			List<Tietokantaolio> valitut_asetukset = new Vector<Tietokantaolio>();
			List<Tietokantaolio> kaikki_asetukset = hae_kaikki_ovimallikohtaiset_piirtoasetukset();
			for(Tietokantaolio asetus: kaikki_asetukset){
				if(asetus.getFormID().equals(valittu_ovimalli)){
					asetus.tayta_kaikki_tiedot();
					this.aseta_ovimallin_lasikokovalinta(asetus);
					valitut_asetukset.add(asetus);
				}
			}
			naytettavat_asetukset = valitut_asetukset;
		}
		return naytettavat_asetukset;
	}
	
	public static String hae_oviluokka_ovimallin_perusteella(String ovimalliid){
		Tietokantaolio asetus = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(ovimalliid, TIETOKANTALUOKKA.FRM_TALOMALLI, TietokantaluokatPronet.VIEW_KAIKKI_TALOMALLIT, TietokantaluokatPronet.PRONET);
		if(asetus != null){
			String luokka = asetus.getDokumentin_kentat().get("talotyyliluokka").getStringValue();
			if("Viennin ovet".equals(luokka)){
				luokka = "Ulko-ovi";
			}
			return luokka;
		}
		return "Ei löytynyt";
	}

	public void setNaytettavat_asetukset(List<Tietokantaolio> naytettavat_asetukset) {
		this.naytettavat_asetukset = naytettavat_asetukset;
	}

	private Tietokantaolio uusi_ovimallin_lasitiedot_asetus;

	public Tietokantaolio getUusi_ovimallin_lasitiedot_asetus() {
		if(uusi_ovimallin_lasitiedot_asetus == null){
			uusi_ovimallin_lasitiedot_asetus = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_ASETUKSET);
			uusi_ovimallin_lasitiedot_asetus.getDokumentin_kentat().get("muoto").setStringValue("suorakulmio");
			uusi_ovimallin_lasitiedot_asetus.getDokumentin_kentat().get("kiinnitystyyppi").setStringValue("fiksattu_koko");
			uusi_ovimallin_lasitiedot_asetus.getDokumentin_kentat().get("kehien_maara").setDoubleValue(1);
			uusi_ovimallin_lasitiedot_asetus.getDokumentin_kentat().get("ovirakenne").setStringValue("Kaikki");
			uusi_ovimallin_lasitiedot_asetus.getDokumentin_kentat().get("lasiaukkotyyppi").setStringValue("Avoin");
		}
		return uusi_ovimallin_lasitiedot_asetus;
	}

	public void setUusi_ovimallin_lasitiedot_asetus(
			Tietokantaolio uusi_ovimallin_lasitiedot_asetus) {
		this.uusi_ovimallin_lasitiedot_asetus = uusi_ovimallin_lasitiedot_asetus;
	}
	
	///////////////////////////////
	//MUUTTUJIEN MääRITTELY PääTTYY
	///////////////////////////////

	//////////////////////////////
	//FUNKTIOIDEN MääRITTELY ALKAA
	//////////////////////////////
	
	public void tulosta_kokoonpanoluettelo(Tietokantaolio piirto_asetus, String tulostettava_rakenne){

		HashMap<String, Valinta> valinnat = TietokantaKasittelyCustom.hae_otsikot_laaja();
		String ovimalliid = piirto_asetus.getDokumentin_kentat().get("ovimalli").getStringValue();
		
		Vector<Ovi2> tilatut_ovet = new Vector<Ovi2>();
		List<String> pariovityypit = Arrays.asList(
				"levikkeellinen ovi, käyntiovi|oikea", 
				"tasajakoinen pariovi|oikea", 
				"|oikea",
				"levikkeellinen ovi, käyntiovi|vasen", 
				"tasajakoinen pariovi|vasen", 
				"|vasen"
		);
		for(String pariovityyppi: pariovityypit){
			Ovi2 ovi = new Ovi2();
			ovi.getDokumentin_kentat().get("ovirakenne").setStringValue(tulostettava_rakenne);
			ovi.getDokumentin_kentat().get("ovimalli").setStringValue(ovimalliid);
			
			//alustetaan kentät enumerointeja varten
			List<String> enum_kenttanimet = Arrays.asList(
					"enum_oviluokka", 
					"enum_ovirakenne",
					"enum_katisyys",
					"enum_tayslasinen",
					"enum_pariovitieto",
					"enum_lasitus"
			);

			List<String> oven_koodikentat =  Arrays.asList(
					"pintahelat", //kokoonpanoluettelossa ok
					"lasitus", //ei kokoonpanoluettelossa
					"karmisyvyys",//kokoonpanoluettelossa ok
					"paneeli", //kokoonpanoluettelossa ok
					"paneeli2", //kokoonpanoluettelossa ok
					"lasiaukko", //ei kokoonpanoluettelossa 
					"lasiaukkokorkeus", //ei kokoonpanoluettelossa 
					"ovirakenne",
					"ovimalli",
					"ovityyppi",
					"kynnys",
					"lasivahvuus",
					"painike", //kokoonpanoluettelossa ok
					"lukkorunko", //kokoonpanoluettelossa ok
					"vari", //kokoonpanoluettelossa ok
					"kaksivari", //kokoonpanoluettelossa ok
					"vari2" //kokoonpanoluettelossa ok
			);

			List<String> oven_koodikentat2 =  Arrays.asList(
					"merkki",
					"tilausnumero",
					"yhteyshenkilo"
			);
			
			int max_leveys = (int) piirto_asetus.getDokumentin_kentat().get("ovileveys_ylaraja").getDoubleValue() - 100;
			int max_korkeus = (int) piirto_asetus.getDokumentin_kentat().get("ovikorkeus_ylaraja").getDoubleValue();
			if(max_korkeus < 0.1){
				max_korkeus = 2090;
			}
			if(max_leveys < 0.1){
				max_leveys = 990;
			}
			int max_leveys_x2 = max_leveys*2;;
			
			ovi.getDokumentin_kentat().get("ovileveys").setDoubleValue(max_leveys_x2);
			ovi.getDokumentin_kentat().get("ovileveys").setStringValue(Integer.toString(max_leveys_x2));
			ovi.getDokumentin_kentat().get("ovikorkeus").setDoubleValue(max_korkeus);
			ovi.getDokumentin_kentat().get("ovikorkeus").setStringValue(Integer.toString(max_korkeus));

			
			for(String enum_kenttanimi: enum_kenttanimet){
				Dokumentin_kentta kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.ENUMEROINTI);
				ovi.getDokumenttiin_kuulumattomat_kentat().put(enum_kenttanimi, kentta);
			}
			for(String enum_kenttanimi: oven_koodikentat){
				Dokumentin_kentta kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
				ovi.getDokumenttiin_kuulumattomat_kentat().put(enum_kenttanimi, kentta);
			}
			ovi.getDokumenttiin_kuulumattomat_kentat().get("lasivahvuus").setStringValue("Sisin ja uloin 4mm karkaistu");
			for(String enum_kenttanimi: oven_koodikentat2){
				Dokumentin_kentta kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
				ovi.getDokumentin_kentat().put(enum_kenttanimi, kentta);
			}


			ovi.getDokumentin_kentat().get("oviluokka").setStringValue(hae_oviluokka_ovimallin_perusteella(ovimalliid));
			ovi.getSisalto().put(TIETOKANTALUOKKA.LISAVARUSTE, new Vector<Tietokantaolio>());
			String pariovi = pariovityyppi.substring(0, pariovityyppi.indexOf("|"));
			if("".equals(pariovi)){
				ovi.getDokumentin_kentat().get("ovileveys").setDoubleValue(max_leveys);
				ovi.getDokumentin_kentat().get("ovileveys").setStringValue(Integer.toString(max_leveys));
			}
			String katisyys = pariovityyppi.substring(pariovityyppi.indexOf("|") + 1, pariovityyppi.length());
			ovi.getDokumentin_kentat().get("pariovi").setStringValue(pariovi);
			ovi.getDokumentin_kentat().get("ovikatisyys").setStringValue(katisyys);
			ovi.getDokumentin_kentat().get("levike").setStringValue("10");
			Valinta ovimalli = valinnat.get(ovimalliid);
			Valinta rakenne = valinnat.get(tulostettava_rakenne);
			if(ovimalli != null){
				ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").setStringValue(ovimalli.getNimi());
			}
			if(rakenne != null){
				ovi.getDokumenttiin_kuulumattomat_kentat().get("ovirakenne").setStringValue(rakenne.getNimi());
			}
			

			Dokumentin_kentta lasituskentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.ENUMEROINTI);
			if(!OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())){
				lasituskentta.setStringValue("kirkas");
			}
			ovi.getDokumenttiin_kuulumattomat_kentat().put("lasitus", lasituskentta);
			
			
			ovi.getDokumentin_kentat().get("kpl").setDoubleValue(1);
			ovi.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").setDoubleValue(20);
			Apufunktiot.oven_kentat_selkokielisiksi(ovi, valinnat, new HashMap<String, List<Tietokantaolio>>());
			Oviluonti.tayta_ovitiedot(ovi);
			ovi.getDokumentin_kentat().get("yhteyshenkilo").setStringValue("HANKASALMEN OPINSAUNA");
			ovi.getDokumentin_kentat().get("tilausnumero").setStringValue("1035151");
			ovi.getDokumentin_kentat().get("nro").setDoubleValue(1);


			List<Tietokantaolio> ovimallikohtaiset_lasikoot = Liite_lasitilaus_EXCEL.hae_ovimallikohtaiset_lasikoot(ovi);
			if(ovimallikohtaiset_lasikoot.size() > 0){
				String kiinnitystyyppi = ovimallikohtaiset_lasikoot.get(0).getDokumentin_kentat().get("kiinnitystyyppi").getStringValue();
	        	if("karmissa_kiinni".equals(kiinnitystyyppi)){
	        		ovi.getDokumentin_kentat().get("lasiaukkokorkeus").setStringValue("1000");
	        		ovi.getDokumentin_kentat().get("lasiaukkokorkeus").setDoubleValue(1000);
	        	}
			}
			if(OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())){
        		ovi.getDokumentin_kentat().get("lasiaukkokorkeus").setStringValue("");
        		ovi.getDokumentin_kentat().get("lasiaukkokorkeus").setDoubleValue(1190);
    			ovi.getDokumenttiin_kuulumattomat_kentat().get("enum_tayslasinen").setEnumerointi(TAYSLASINEN.KYLLA);
			}
			
			
			tilatut_ovet.add(ovi);
		}
		List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_KAIKKI, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		List<Tietokantaolio> lasirakennetiedot_kaikki_uudet = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_YHDISTETTY, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		
    	Liite_kokoonpanoluettelo_PDF.kokoonpanoluettelo(tilatut_ovet,lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat);
 //   	Liite_alutec_siirtotiedosto.tulosta(tilatut_ovet);
	}
	
	public void tallenna_ovimallin_lasitiedot_asetukset(){
		for(Tietokantaolio asetus: this.getNaytettavat_ovimallikohtaiset_asetukset()){
			asetus.tallenna_kaikki_tiedot();
		}
	}
	
	public List<String> hae_ovimallilista(String ovirakenneid){
//		String ovirakenneid = this.getUusi_valoaukkotiedot_asetus().getDokumentin_kentat().get("ovirakenne").getStringValue();
		List<String> ovimallivalintalista = this.getValintalistat().get(ovirakenneid);
		
		if(ovimallivalintalista != null){
			return ovimallivalintalista;
		}
		return new Vector<String>();
	}

	public void tallenna_uusi_ovimallin_lasitiedot_asetus(){
		this.getUusi_ovimallin_lasitiedot_asetus().tallenna_kaikki_tiedot();
		this.setUusi_ovimallin_lasitiedot_asetus(null);
	}

	
	
	public static List<Tietokantaolio> hae_kaikki_ovimallikohtaiset_piirtoasetukset(){
		List<Tietokantaolio> naytettavat_asetukset = new Vector<Tietokantaolio>();
		List<Tietokantaolio> asetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_PIIRTOASETUKSET, TietokantaluokatTuotannon_ohjaus.VIEW_OVIMALLIKOHTAISET_PIIRTOASETUKSET, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		HashMap<String, String> valinnat = TietokantaKasittelyCustom.hae_otsikot();
		for(Tietokantaolio asetus:asetukset){
			Dokumentin_kentta nayta_ovimallilista_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
			nayta_ovimallilista_kentta.setStringValue("Ei");
			asetus.getDokumenttiin_kuulumattomat_kentat().put("nayta_ovimallilista", nayta_ovimallilista_kentta);

			String ovimalliid = asetus.getDokumentin_kentat().get("ovimalli").getStringValue();
			String ovimalli = valinnat.get(ovimalliid);
			if(ovimalli != null){
				Dokumentin_kentta ovimallikentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
				ovimallikentta.setStringValue(ovimalli);
				asetus.getDokumenttiin_kuulumattomat_kentat().put("ovimalli", ovimallikentta);
				
				naytettavat_asetukset.add(asetus);
			}
		}
		Collections.sort(naytettavat_asetukset, Apufunktiot.Comparators.ASETUSLAJITTELU_OVIMALLIN_PERUSTEELLA);
		return naytettavat_asetukset;
	}
	
//	public List<Tietokantaolio> hae_kaikki_ovimallikohtaiset_piirtoasetukset_paneeliovet(){
//		List<Tietokantaolio> naytettavat_asetukset = new Vector<Tietokantaolio>();
//		List<Tietokantaolio> asetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_PIIRTOASETUKSET_PANEELIOVET, TietokantaluokatTuotannon_ohjaus.VIEW_OVIMALLIKOHTAISET_PIIRTOASETUKSET_PANEELIOVET, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
//		HashMap<String, String> valinnat = TietokantaKasittelyCustom.hae_otsikot();
//		for(Tietokantaolio asetus:asetukset){
//			Dokumentin_kentta nayta_ovimallilista_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
//			nayta_ovimallilista_kentta.setStringValue("Ei");
//			asetus.getDokumenttiin_kuulumattomat_kentat().put("nayta_ovimallilista", nayta_ovimallilista_kentta);
//
//			String ovimalliid = asetus.getDokumentin_kentat().get("ovimalli").getStringValue();
//			String ovimalli = valinnat.get(ovimalliid);
//			if(ovimalli != null){
//				Dokumentin_kentta ovimallikentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
//				ovimallikentta.setStringValue(ovimalli);
//				asetus.getDokumenttiin_kuulumattomat_kentat().put("ovimalli", ovimallikentta);
//				
//				naytettavat_asetukset.add(asetus);
//			}
//		}
//		Collections.sort(naytettavat_asetukset, Apufunktiot.Comparators.ASETUSLAJITTELU_OVIMALLIN_PERUSTEELLA);
//		return naytettavat_asetukset;
//	}
	
	public static List<Tietokantaolio> hae_kaikki_ovimallikohtaiset_lasikoot(){
		List<Tietokantaolio> naytettavat_asetukset = new Vector<Tietokantaolio>();
		List<Tietokantaolio> asetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_LASIKOOT, TietokantaluokatTuotannon_ohjaus.VIEW_OVIMALLIKOHTAISET_LASIKOOT, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		HashMap<String, String> valinnat = TietokantaKasittelyCustom.hae_otsikot();
		for(Tietokantaolio asetus:asetukset){
			Dokumentin_kentta nayta_ovimallilista_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
			nayta_ovimallilista_kentta.setStringValue("Ei");
			asetus.getDokumenttiin_kuulumattomat_kentat().put("nayta_ovimallilista", nayta_ovimallilista_kentta);

			String ovimalliid = asetus.getDokumentin_kentat().get("ovimalli").getStringValue();
			String ovimalli = valinnat.get(ovimalliid);
			if(ovimalli != null){
				Dokumentin_kentta ovimallikentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
				ovimallikentta.setStringValue(ovimalli);
				asetus.getDokumenttiin_kuulumattomat_kentat().put("ovimalli", ovimallikentta);
				
				naytettavat_asetukset.add(asetus);
			}
		}
		Collections.sort(naytettavat_asetukset, Apufunktiot.Comparators.ASETUSLAJITTELU_OVIMALLIN_PERUSTEELLA);
		return naytettavat_asetukset;
	}
	
	public List<Tietokantaolio> hae_kaikki_ovimallikohtaiset_asetukset(){
		List<Tietokantaolio> naytettavat_asetukset = new Vector<Tietokantaolio>();
		List<Tietokantaolio> asetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_ASETUKSET, TietokantaluokatTuotannon_ohjaus.VIEW_OVIMALLIKOHTAISET_ASETUKSET_BY_OVIMALLIID, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		HashMap<String, String> valinnat = TietokantaKasittelyCustom.hae_otsikot();
		for(Tietokantaolio asetus:asetukset){
			Dokumentin_kentta nayta_ovimallilista_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
			nayta_ovimallilista_kentta.setStringValue("Ei");
			asetus.getDokumenttiin_kuulumattomat_kentat().put("nayta_ovimallilista", nayta_ovimallilista_kentta);

			String ovimalliid = asetus.getDokumentin_kentat().get("ovimalli").getStringValue();
			String ovimalli = valinnat.get(ovimalliid);
			if(ovimalli != null){
				Dokumentin_kentta ovimallikentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
				ovimallikentta.setStringValue(ovimalli);
				asetus.getDokumenttiin_kuulumattomat_kentat().put("ovimalli", ovimallikentta);
				
				naytettavat_asetukset.add(asetus);
			}
		}
		Collections.sort(naytettavat_asetukset, Apufunktiot.Comparators.ASETUSLAJITTELU_OVIMALLIN_PERUSTEELLA);
		return naytettavat_asetukset;
	}
	
	public List<Tietokantaolio> hae_kaikki_ovimallit(){
		List<Tietokantaolio> kaikki_ovimallit = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.FRM_TALOMALLI, TietokantaluokatPronet.VIEW_KAIKKI_OVIMALLIT, TietokantaluokatPronet.PRONET);
		Collections.sort(kaikki_ovimallit, Apufunktiot.Comparators.ASETUSLAJITTELU_TALOMALLIN_PERUSTEELLA);
		return kaikki_ovimallit;
	}
	
	public void kopioi_asetus(Tietokantaolio asetus){
		Tietokantaolio kopio_olio = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(asetus.getOliotyyppi());
		for(String kenttanimi: asetus.getDokumentin_kentat().keySet()){
			Dokumentin_kentta kentta = asetus.getDokumentin_kentat().get(kenttanimi);
			kopio_olio.getDokumentin_kentat().put(kenttanimi, kentta.kopioi());
			kopio_olio.tallenna_kaikki_tiedot();
		}
	}
	
	public List<String> hae_kehavalintalista(){
		List<String> valintalista = new Vector<String>();
		List<Tietokantaolio> kaikki_kehavaihtoehdot = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.KEHAVAIHTOEHTO, TietokantaluokatTuotannon_ohjaus.VIEW_KEHAVAIHTOEHDOT, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		for(Tietokantaolio kehavaihtoehto: kaikki_kehavaihtoehdot){
			valintalista.add(kehavaihtoehto.getDokumentin_kentat().get("nimi").getStringValue() + "|" + kehavaihtoehto.getFormID());
		}
		Collections.sort(valintalista);
		return valintalista;
	}
	
	public void kopio_piirto_ohjeet_toiselta_ovelta(DB_Ovimallikohtaiset_piirtoasetukset asetukset, String kopioitavan_UNID){
		DB_Ovimallikohtaiset_piirtoasetukset kopioitava = (DB_Ovimallikohtaiset_piirtoasetukset) TietokantaKasittely.hae_olio_UNID_perusteella(kopioitavan_UNID, TIETOKANTALUOKKA.OVIMALLIKOHTAISET_PIIRTOASETUKSET, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS); 

		if(kopioitava != null){
			asetukset.getSisalto().put(TIETOKANTALUOKKA.PIIRTO_OHJE, new Vector<Tietokantaolio>());
			List<Tietokantaolio> piirto_ohejeet = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanalla(kopioitava.getFormID(), TIETOKANTALUOKKA.PIIRTO_OHJE, TietokantaluokatTuotannon_ohjaus.VIEW_PIIRTO_OHJEET_BY_OHJEDOKUMENTTIID, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			for(Tietokantaolio piirto_ohje: piirto_ohejeet){
				Tietokantaolio k2 = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.PIIRTO_OHJE);
				for(String kenttanimi: piirto_ohje.getFormin_kentat_STRING()){
					if("valoaukko".equals(kenttanimi)){
						String ovimalliid = asetukset.getDokumentin_kentat().get("ovimalli").getStringValue();
						piirto_ohje.getDokumentin_kentat().get("valoaukko").setStringValue(Asetushallinta.hae_ovimallin_lasikokovalinta(ovimalliid));
					}
					else{
						k2.getDokumentin_kentat().put(kenttanimi, piirto_ohje.getDokumentin_kentat().get(kenttanimi));
					}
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
				k2.getDokumentin_kentat().get("asetusid").setStringValue(asetukset.getFormID());
				k2.tallenna_kaikki_tiedot();
				asetukset.getSisalto().get(TIETOKANTALUOKKA.PIIRTO_OHJE).add(k2);
			}
			for(String kenttanimi: kopioitava.getFormin_kentat_STRING()){
				if(!"ovimalli".equals(kenttanimi)){
					asetukset.getDokumentin_kentat().put(kenttanimi, kopioitava.getDokumentin_kentat().get(kenttanimi));
				}
			}			
			for(String kenttanimi: kopioitava.getFormin_kentat_DATE()){
				asetukset.getDokumentin_kentat().put(kenttanimi, kopioitava.getDokumentin_kentat().get(kenttanimi));
			}
			for(String kenttanimi: kopioitava.getFormin_kentat_DOUBLE()){
				asetukset.getDokumentin_kentat().put(kenttanimi, kopioitava.getDokumentin_kentat().get(kenttanimi));
			}
			for(String kenttanimi: kopioitava.getFormin_kentat_LIST()){
				asetukset.getDokumentin_kentat().put(kenttanimi, kopioitava.getDokumentin_kentat().get(kenttanimi));
			}
//			for(Tietokantaolio ohjedokumentti: TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanalla(asetukset.getFormID(), TIETOKANTALUOKKA.PIIRTO_OHJE, TietokantaluokatTuotannon_ohjaus.VIEW_PIIRTO_OHJEET_BY_OHJEDOKUMENTTIID, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS)){
//				asetukset.getSisalto().get(TIETOKANTALUOKKA.PIIRTO_OHJE).add(ohjedokumentti);
//			}
			asetukset.tallenna_kaikki_tiedot();
		}
	}
	

//	public void tulosta_paneeliovi(DB_Ovimallikohtaiset_piirtoasetukset_paneeliovet piirto_asetukset){
//		String ovimalli = piirto_asetukset.getDokumentin_kentat().get("ovimalli").getStringValue();
//		
//		Vector<Tietokantaolio> piirtoasetukset = new Vector<Tietokantaolio>();
//		piirtoasetukset.add(piirto_asetukset);
//		Vector<Ovi2> tilatut_ovet = new Vector<Ovi2>();
//		Ovi2 ovi = new Ovi2();
//		ovi.getDokumentin_kentat().get("ovimalli").setStringValue(ovimalli);
//		
//		//alustetaan kentät enumerointeja varten
//		List<String> enum_kenttanimet = Arrays.asList(
//				"enum_oviluokka", 
//				"enum_ovirakenne",
//				"enum_katisyys",
//				"enum_tayslasinen",
//				"enum_pariovitieto",
//				"enum_lasitus"
//		);
//
//		List<String> oven_koodikentat =  Arrays.asList(
//				"pintahelat", //kokoonpanoluettelossa ok
//				"lasitus", //ei kokoonpanoluettelossa
//				"karmisyvyys",//kokoonpanoluettelossa ok
//				"paneeli", //kokoonpanoluettelossa ok
//				"paneeli2", //kokoonpanoluettelossa ok
//				"lasiaukko", //ei kokoonpanoluettelossa 
////				"lasiaukkokorkeus", //ei kokoonpanoluettelossa 
//				"ovirakenne",
//				"ovimalli",
//				"ovityyppi",
//				"painike", //kokoonpanoluettelossa ok
//				"lukkorunko", //kokoonpanoluettelossa ok
//				"vari", //kokoonpanoluettelossa ok
//				"vari2" //kokoonpanoluettelossa ok
//		);
//
//		List<String> oven_koodikentat2 =  Arrays.asList(
//				"merkki",
//				"tilausnumero",
//				"yhteyshenkilo"
//		);
//		
//		ovi.getDokumentin_kentat().get("ovileveys").setDoubleValue(870);
//		ovi.getDokumentin_kentat().get("ovileveys").setStringValue("870");
//		ovi.getDokumentin_kentat().get("ovikorkeus").setDoubleValue(1990);
//		ovi.getDokumentin_kentat().get("ovikorkeus").setStringValue("1990");
//		
//		for(String enum_kenttanimi: enum_kenttanimet){
//			Dokumentin_kentta kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.ENUMEROINTI);
//			ovi.getDokumenttiin_kuulumattomat_kentat().put(enum_kenttanimi, kentta);
//		}
//		for(String enum_kenttanimi: oven_koodikentat){
//			Dokumentin_kentta kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
//			ovi.getDokumenttiin_kuulumattomat_kentat().put(enum_kenttanimi, kentta);
//		}
//		for(String enum_kenttanimi: oven_koodikentat2){
//			Dokumentin_kentta kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
//			ovi.getDokumentin_kentat().put(enum_kenttanimi, kentta);
//		}
////		ovi.getDokumentin_kentat().get("oviluokka").setStringValue("Ulko-ovi");
//		ovi.getDokumentin_kentat().get("oviluokka").setStringValue("Paneeliovi");
//		ovi.getDokumentin_kentat().get("ovikatisyys").setStringValue("vasen");
//		ovi.getDokumenttiin_kuulumattomat_kentat().get("ovirakenne").setStringValue("Mökkiovi -rakenne");
//		ovi.getDokumentin_kentat().get("lasiaukkokorkeus").setStringValue("1000");
//		ovi.getDokumentin_kentat().get("lasiaukkokorkeus").setDoubleValue(1000);
//		ovi.getSisalto().put(TIETOKANTALUOKKA.LISAVARUSTE, new Vector<Tietokantaolio>());
//
//    	Oviluonti.tayta_ovitiedot(ovi);
//
//		tilatut_ovet.add(ovi);
//		ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").setStringValue(piirto_asetukset.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue());
//    	Liite_kokoonpanoluettelo_PDF.kokoonpanoluettelo(tilatut_ovet);
//	}
	
	private void aseta_ovimallin_lasikokovalinta(Tietokantaolio ovimallikohtainen_piirtoasetus){
		List<String> ovimallin_lasikokovalinta = new Vector<String>();
		String ovimalliid = ovimallikohtainen_piirtoasetus.getDokumentin_kentat().get("ovimalli").getStringValue();
		HashMap<String, String> valinnat = TietokantaKasittelyCustom.hae_otsikot();
		List<Tietokantaolio> ovimallikohtaiset_lasikoot = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanalla(ovimalliid, TIETOKANTALUOKKA.OVIMALLIKOHTAISET_LASIKOOT, "Ovimallikohtaiset_lasikoot", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);		

		boolean tulosta_lisatieto = false;
		if(ovimallikohtaiset_lasikoot.size() > 0){
			tulosta_lisatieto = true;
		}
		for(Tietokantaolio lasikoko: ovimallikohtaiset_lasikoot){
			String ovimalli = valinnat.get(ovimalliid);
			if(ovimalli == null){
				ovimalli = "Ovimallia ei löytynyt";
			}
			String lisatieto = "";
			if(tulosta_lisatieto){
				lisatieto = " (" + lasikoko.getDokumentin_kentat().get("kiinnitystyyppi").getStringValue() + ")";
			}
			String valinta = ovimalli + lisatieto + "|" + lasikoko.getFormID();
			ovimallin_lasikokovalinta.add(valinta);
		}
		this.getValintalistat().put("valoaukkovalinta" + ovimalliid, ovimallin_lasikokovalinta);
	}

	
	public static String hae_ovimallin_lasikokovalinta(String ovimalliid){
		HashMap<String, String> valinnat = TietokantaKasittelyCustom.hae_otsikot();
		List<Tietokantaolio> ovimallikohtaiset_lasikoot = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanalla(ovimalliid, TIETOKANTALUOKKA.OVIMALLIKOHTAISET_LASIKOOT, "Ovimallikohtaiset_lasikoot", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);		
		for(Tietokantaolio lasikoko: ovimallikohtaiset_lasikoot){
			String ovimalli = valinnat.get(ovimalliid);
			if(ovimalli != null){
				if(ovimallikohtaiset_lasikoot.size() == 1){
					return lasikoko.getFormID();
				}
			}
		}
		return "";
	}

	////////////////////////////////
	//FUNKTIOIDEN MääRITTELY PÄÄTTYY
	////////////////////////////////

	public Asetushallinta() {
		super();

		HashMap<String, String> valinnat = TietokantaKasittelyCustom.hae_otsikot();
		
		HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(Asetushallinta.hae_kaikki_ovimallikohtaiset_lasikoot(), "ovimalli");
		List<String> kaikki_ovimallit = TietokantaKasittelyCustom.hae_kaikki_ovimallit_valintalistaan();
		HashMap<String, List<String>> ovimallitByOvirakenneId = TietokantaKasittelyCustom.hae_kaikki_ovirakenteiden_ovimallit(kaikki_ovimallit);

		List<String> valoaukkovalinta = new Vector<String>();
		for(String ovirakenneid: ovimallitByOvirakenneId.keySet()){
			this.getValintalistat().put(ovirakenneid, ovimallitByOvirakenneId.get(ovirakenneid));
			List<String> lasikoot = new Vector<String>();
			for(String ovimallivalilnta: ovimallitByOvirakenneId.get(ovirakenneid)){
				String ovimalliid = ovimallivalilnta.substring(ovimallivalilnta.indexOf("|")+1, ovimallivalilnta.length());
				List<Tietokantaolio> lasikokodokumentit = lasikootByOvimalliId.get(ovimalliid);
				if(lasikokodokumentit == null){
					lasikokodokumentit = new Vector<Tietokantaolio>();
				}
				boolean tulosta_lisatieto = false;
				if(lasikokodokumentit.size() > 0){
					tulosta_lisatieto = true;
				}
				for(Tietokantaolio lasikokodokumentti: lasikokodokumentit){
//					String lisatieto = "";
					
					//kaarinalle lisätieto
					String ovimalli = valinnat.get(ovimalliid);
					if(ovimalli == null){
						ovimalli = "Ovimallia ei löytynyt";
					}
//					double kpl = lasikokodokumentti.getDokumentin_kentat().get("kpl").getDoubleValue();
					String lisatieto = "";
					if(tulosta_lisatieto){
						lisatieto = " (" + lasikokodokumentti.getDokumentin_kentat().get("kiinnitystyyppi").getStringValue() + ")";
					}
//					if(kpl == 1 && ovimalli.toLowerCase().contains("kaarina")){
//						lisatieto = " (puolipyöreä)";
//					}
					String valinta = ovimalli + lisatieto + "|" + lasikokodokumentti.getFormID();
					lasikoot.add(valinta);
					if(!valoaukkovalinta.contains(valinta)){
						valoaukkovalinta.add(valinta);
					}
				}
			}
			Collections.sort(lasikoot);
			this.getValintalistat().put(ovirakenneid + "LASIKOKO", lasikoot);
		}
		Collections.sort(valoaukkovalinta);
		this.getValintalistat().put("valoaukkovalinta", valoaukkovalinta);
		
		//valintalista, jossa kaikki ovimallit
		List<String> valintalista_kaikki_ovimallikohtaiset_piirtoasetukset_UNID = new Vector<String>();
		List<String> valintalista_kaikki_ovimallikohtaiset_piirtoasetukset_FORMID = new Vector<String>();
		List<Tietokantaolio> kaikki_ovimallikohtaiset_piirtoasetukset = this.hae_kaikki_ovimallikohtaiset_piirtoasetukset();
		for(Tietokantaolio asetus: kaikki_ovimallikohtaiset_piirtoasetukset){
			String nimi = asetus.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue();
			valintalista_kaikki_ovimallikohtaiset_piirtoasetukset_UNID.add(nimi + "|" + asetus.getUNID());
			valintalista_kaikki_ovimallikohtaiset_piirtoasetukset_FORMID.add(nimi + "|" + asetus.getFormID());
		}
		this.getValintalistat().put("kaikki_ovimallikohtaiset_asetukset_UNID", valintalista_kaikki_ovimallikohtaiset_piirtoasetukset_UNID);
		this.getValintalistat().put("kaikki_ovimallikohtaiset_asetukset_FORMID", valintalista_kaikki_ovimallikohtaiset_piirtoasetukset_FORMID);
		
		
		//tgi-lista
		List<Tietokantaolio> kaikki_lasirakenteet_TGI = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNEVALINTA, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		Collections.sort(kaikki_lasirakenteet_TGI, Apufunktiot.Comparators.ASETUSLAJITTELU_RAKENNENUMERON_PERUSTEELLA);
		List<String> lasirakennevalinta_TGI = new Vector<String>();
		List<String> lasirakennevalinta_ALU = new Vector<String>();
		for(Tietokantaolio lasirakenne: kaikki_lasirakenteet_TGI){
			String lasityyppi = lasirakenne.getDokumentin_kentat().get("lasityyppi").getStringValue();
			String lasielementin_rakenne = lasirakenne.getDokumentin_kentat().get("lasielementin_rakenne").getStringValue();
			String lasielementin_rak_nro = lasirakenne.getDokumentin_kentat().get("lasielementin_rak_nro").getStringValue();
			String tiedot = lasielementin_rak_nro + ", " + lasielementin_rakenne + ", " + lasityyppi;
			if("ALU".equals(lasityyppi)){
				lasirakennevalinta_ALU.add(tiedot + "|" + lasirakenne.getFormID());
			}
			if("TGI".equals(lasityyppi)){
				lasirakennevalinta_TGI.add(tiedot + "|" + lasirakenne.getFormID());
			}
		}
		this.getValintalistat().put("lasirakennevalinta_ALU", lasirakennevalinta_ALU);
		this.getValintalistat().put("lasirakennevalinta_TGI", lasirakennevalinta_TGI);
		
		
		this.getValintalistat().put("ovirakenteet", TietokantaKasittelyCustom.hae_kaikki_ovirakenteet_valintalistaan());
		Collections.sort(this.getValintalistat().get("ovirakenteet"));
		this.getValintalistat().put("kaikki_ovimallit", kaikki_ovimallit);
		Collections.sort(this.getValintalistat().get("kaikki_ovimallit"));
//		List<String> valintalista_lasiaukkotyyppit = Arrays.asList(Lasiaukkoluonti.LASIAUKKOTYYPPI_AVOIN, Lasiaukkoluonti.LASIAUKKOTYYPPI_RISTIKKO, Lasiaukkoluonti.LASIAUKKOTYYPPI_VAAKAPIENOJA);
//		this.getValintalistat().put("lasiaukkotyypit", valintalista_lasiaukkotyyppit);
		this.getValintalistat().put("profiilivaihtoehdot", TietokantaKasittelyHelper.hae_asetuslista(TietokantaKasittelyCustom.ASETUS_PROFIILIVAIHTOEHTO, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS));
		this.getValintalistat().put("muotovaihtoehdot", TietokantaKasittelyHelper.hae_asetuslista(TietokantaKasittelyCustom.ASETUS_MUOTOVAIHTOEHTO, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS));
		this.getValintalistat().put("materiaalivaihtoehdot", TietokantaKasittelyHelper.hae_asetuslista(TietokantaKasittelyCustom.ASETUS_MATERIAALIVAIHTOEHTO, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS));

	}
	
//	public void pura_piirto_ohjeet_dokumenteiksi(){
//		for(Tietokantaolio ohjedokumentti: TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_PIIRTOASETUKSET, TietokantaluokatTuotannon_ohjaus.VIEW_OVIMALLIKOHTAISET_PIIRTOASETUKSET, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS)){
//			DB_Ovimallikohtaiset_piirtoasetukset ohjedoc = (DB_Ovimallikohtaiset_piirtoasetukset) ohjedokumentti;
//			ohjedoc.tayta_kaikki_tiedot();
//			ohjedoc.pura_dokumenteiksi();
//		}
//	}
	

	public void paivita_notes_salasana(String fullname, String uusi_salasana) {
		NotesTunnustenHallinta.paivita_notes_salasana(fullname,uusi_salasana);
	}
	

	public void luo_notes_tunnus(String fullname, String salasana) {
		NotesTunnustenHallinta.luo_notes_tunnus(fullname, salasana);
	}

	public void log(String msg){
//		System.out.println(this.getClass().getName() + ": " + msg);
	}

}
