package fi.edux;

import java.awt.Image;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.net.MalformedURLException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Vector;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;

import lotus.domino.NotesException;

import com.lowagie.text.DocumentException;
import com.sun.pdfview.*;

import sun.misc.BASE64Encoder;
import testipackage.Ovi2;
import testipackage.Oviluonti;
import testipackage.ENUMS.PARIOVITIETO;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.TietokantaluokatPronet;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus.DB_Ovimallikohtaiset_piirtoasetukset;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.Kayttoliittymamalli;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;
import fi.sentatel.notesorm.Tietokantaolio.DOKUMENTIN_KENTTATYYPPI;

public class Esikatselu extends Kayttoliittymamalli implements Serializable{
	private static final long serialVersionUID = 1L;
	
	private Tietokantaolio piirto_asetus;
	private Tietokantaolio valoaukko_asetus;
	private Tietokantaolio keha_asetus;
	private Tietokantaolio lasirakenneasetus;
	private Ovi2 ovi;
	private String url;
	 
	public String getUrl() {
		if(url == null){
			url = "notfound";
		}
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public void setLasirakenneasetus(Tietokantaolio lasirakenneasetus) {
		this.lasirakenneasetus = lasirakenneasetus;
	}

	public void setKeha_asetus(Tietokantaolio keha_asetus) {
		this.keha_asetus = keha_asetus;
	}

	public void setValoaukko_asetus(Tietokantaolio valoaukko_asetus) {
		this.valoaukko_asetus = valoaukko_asetus;
	}

	public Ovi2 getOvi(String oviid) {
		if(ovi == null){
			List<Tietokantaolio> tilaukset = TietokantaKasittelyCustom.hae_tilaus_by_oviid(new HashSet<String>(Arrays.asList(oviid)));
			List<Tietokantaolio> sarjoitetut_ovet = Apufunktiot.tayta_sarjoitetut_ovet(tilaukset);
			for(Tietokantaolio ovi: sarjoitetut_ovet){
				if(ovi.getFormID().equals(oviid)){
					Ovi2 o = (Ovi2) ovi;
					this.setOvi(o);
					break;
				}
			}
		}
		return (Ovi2) ovi;
	}

	public void setOvi(Ovi2 ovi) {
		this.ovi = ovi;
	}


	public Tietokantaolio getLasirakenneasetus(String oviID, String kaynti_tai_levikeovi) {
		if(lasirakenneasetus == null){
			Ovi2 ovi = this.getOvi(oviID);
			String nakyma = TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_LASIRAKENNETIEDOT;
			if(ovi != null){
				lasirakenneasetus = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(oviID + kaynti_tai_levikeovi, TIETOKANTALUOKKA.OVIKOHTAISET_LASIRAKENNETIEDOT, nakyma, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				if(lasirakenneasetus == null){
					lasirakenneasetus = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.OVIKOHTAISET_LASIRAKENNETIEDOT);
					lasirakenneasetus.getDokumentin_kentat().get("kaynti_tai_levikeovi").setStringValue(kaynti_tai_levikeovi);
					lasirakenneasetus.getDokumentin_kentat().get("oviid").setStringValue(ovi.getFormID());
					lasirakenneasetus.tallenna_kaikki_tiedot();
				}
				lasirakenneasetus.tayta_kaikki_tiedot();
				this.setLasirakenneasetus(lasirakenneasetus);
			}
		}
		return lasirakenneasetus;
	}

	public Tietokantaolio getPiirto_asetus(String oviID, String kaynti_tai_levikeovi) {
		if(piirto_asetus == null){
			Ovi2 ovi = this.getOvi(oviID);
			String nakyma = TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_PIIRTOASETUKSET;
			if(ovi != null){
				piirto_asetus = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(oviID + kaynti_tai_levikeovi, TIETOKANTALUOKKA.OVIKOHTAISET_PIIRTOASETUKSET, nakyma, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				if(piirto_asetus == null){
					piirto_asetus = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.OVIKOHTAISET_PIIRTOASETUKSET);
					piirto_asetus.getDokumentin_kentat().get("kaynti_tai_levikeovi").setStringValue(kaynti_tai_levikeovi);
					piirto_asetus.getDokumentin_kentat().get("oviid").setStringValue(ovi.getFormID());
					piirto_asetus.tallenna_kaikki_tiedot();
					this.tayta_default_piirto_ohjeet(ovi, piirto_asetus);
				}
				piirto_asetus.tayta_kaikki_tiedot();
				this.setPiirto_asetus(piirto_asetus);
			}
		}
		return piirto_asetus;
	}
//	
//	public void alusta_piirtoasetukset_uudelleen(String oviID, String kaynti_tai_levikeovi){
//		String nakyma = TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_PIIRTOASETUKSET;
//		Tietokantaolio piirto_asetus = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(oviID + kaynti_tai_levikeovi, TIETOKANTALUOKKA.OVIKOHTAISET_PIIRTOASETUKSET, nakyma, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
//		if(piirto_asetus != null){
//			piirto_asetus.poista_kaikki_tiedot();
//		}
//	}

	private void tayta_default_piirto_ohjeet(Ovi2 ovi2, Tietokantaolio piirto_asetus2) {
		String asetusid = piirto_asetus2.getFormID();
		String valittu_ovimalli = ovi2.getDokumentin_kentat().get("ovimalli").getStringValue();
		DB_Ovimallikohtaiset_piirtoasetukset default_piirtoasetus = (DB_Ovimallikohtaiset_piirtoasetukset) this.hae_ovimallikohtainen_piirtoasetus(valittu_ovimalli);
		if(default_piirtoasetus != null){
			for(Tietokantaolio ohje: default_piirtoasetus.hae_piirto_ohjeet_vaaka()){
				Tietokantaolio kopio_olio = this.kopioi_asetus(ohje);
				if(kopio_olio != null){
					kopio_olio.getDokumentin_kentat().get("asetusid").setStringValue(asetusid);
					kopio_olio.tallenna_kaikki_tiedot();
				}
			}
			for(Tietokantaolio ohje: default_piirtoasetus.hae_piirto_ohjeet_pysty()){
				Tietokantaolio kopio_olio = this.kopioi_asetus(ohje);
				if(kopio_olio != null){
					kopio_olio.getDokumentin_kentat().get("asetusid").setStringValue(asetusid);
					kopio_olio.tallenna_kaikki_tiedot();
				}
			}
		}
	}

	//Kopioitu Asetushallintaluokasta
	public Tietokantaolio kopioi_asetus(Tietokantaolio asetus){
		Tietokantaolio kopio_olio = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(asetus.getOliotyyppi());
		if(kopio_olio != null){
			for(String kenttanimi: asetus.getDokumentin_kentat().keySet()){
				Dokumentin_kentta kentta = asetus.getDokumentin_kentat().get(kenttanimi);
				kopio_olio.getDokumentin_kentat().put(kenttanimi, kentta.kopioi());
			}
		}
		return kopio_olio;
	}

	//Kopioitu Asetushallintaluokasta
	public Tietokantaolio hae_ovimallikohtainen_piirtoasetus(String valittu_ovimalli) {
		List<Tietokantaolio> kaikki_asetukset = Asetushallinta.hae_kaikki_ovimallikohtaiset_piirtoasetukset();
		for(Tietokantaolio asetus: kaikki_asetukset){
			if(asetus.getDokumentin_kentat().get("ovimalli").getStringValue().equals(valittu_ovimalli)){
				asetus.tayta_kaikki_tiedot();
				this.aseta_ovimallin_lasikokovalinta(asetus);
				return asetus;
			}
		}
		return null;	
	}

	//Kopioitu Asetushallintaluokasta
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

	public Tietokantaolio getValoaukko_asetus(String oviID, String kaynti_tai_levikeovi) {
		if(valoaukko_asetus == null){
			Ovi2 ovi = this.getOvi(oviID);
			String nakyma = TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET;
			String nakyma2 = TietokantaluokatTuotannon_ohjaus.VIEW_OVIMALLIKOHTAISET_LASIKOOT;
			if(ovi != null){
				String ovimalli = ovi.getDokumentin_kentat().get("ovimalli").getStringValue();
				valoaukko_asetus = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(ovi.getFormID() + kaynti_tai_levikeovi, TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET, nakyma, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				
				if(valoaukko_asetus == null){
					Tietokantaolio ovimallikohtainen_valoaukkoasetus = null;
					//haetaan oven koon mukainen lasikokoasetus
					List<Tietokantaolio> lasikoot = Liite_lasitilaus_EXCEL.hae_ovimallikohtaiset_lasikoot(ovi);
					if(lasikoot.size() > 0){
						ovimallikohtainen_valoaukkoasetus = lasikoot.get(0);
					}
					//jos asetusta ei löydy, otetaan ainoa saatavilla oleva
					if(lasikoot.size() < 1){
						ovimallikohtainen_valoaukkoasetus = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(ovimalli, TIETOKANTALUOKKA.OVIMALLIKOHTAISET_LASIKOOT, nakyma2, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
					}
					valoaukko_asetus = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET);
					valoaukko_asetus.getDokumentin_kentat().get("kaynti_tai_levikeovi").setStringValue(kaynti_tai_levikeovi);
					valoaukko_asetus.getDokumentin_kentat().get("oviid").setStringValue(ovi.getFormID());
					
					//kopioidaan asetukset ovimallikohtaiselta asetukselta
					if(ovimallikohtainen_valoaukkoasetus != null){
						String hakutasmennys = ovimallikohtainen_valoaukkoasetus.getDokumentin_kentat().get("hakutasmennys").getStringValue();
						String kiinnitystyyppi = ovimallikohtainen_valoaukkoasetus.getDokumentin_kentat().get("kiinnitystyyppi").getStringValue();
						String lasiaukkotyyppi = ovimallikohtainen_valoaukkoasetus.getDokumentin_kentat().get("lasiaukkotyyppi").getStringValue();
						valoaukko_asetus.getDokumentin_kentat().get("hakutasmennys").setStringValue(hakutasmennys);
						valoaukko_asetus.getDokumentin_kentat().get("kiinnitystyyppi").setStringValue(kiinnitystyyppi);
						valoaukko_asetus.getDokumentin_kentat().get("lasiaukkotyyppi").setStringValue(lasiaukkotyyppi);
						for(String kenttanimi: ovimallikohtainen_valoaukkoasetus.getFormin_kentat_DOUBLE()){
							double doubleValue = ovimallikohtainen_valoaukkoasetus.getDokumentin_kentat().get(kenttanimi).getDoubleValue();
							valoaukko_asetus.getDokumentin_kentat().get(kenttanimi).setDoubleValue(doubleValue);
						}
					}
					valoaukko_asetus.tallenna_kaikki_tiedot();
				}
				this.setValoaukko_asetus(valoaukko_asetus);
			}
		}
		return valoaukko_asetus;
	}

	public Tietokantaolio getKeha_asetus(String oviID, String kaynti_tai_levikeovi) {
		if(keha_asetus == null){
			Ovi2 ovi = this.getOvi(oviID);
			String nakyma = TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_KEHATIEDOT;
			if(ovi != null){
				keha_asetus = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(ovi.getFormID() + kaynti_tai_levikeovi, TIETOKANTALUOKKA.OVIKOHTAISET_KEHATIEDOT, nakyma, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				if(keha_asetus == null){
					keha_asetus = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.OVIKOHTAISET_KEHATIEDOT);
					keha_asetus.getDokumentin_kentat().get("kaynti_tai_levikeovi").setStringValue(kaynti_tai_levikeovi);
					keha_asetus.getDokumentin_kentat().get("oviid").setStringValue(ovi.getFormID());
					keha_asetus.tallenna_kaikki_tiedot();
				}
				this.setKeha_asetus(keha_asetus);
			}
		}
		return keha_asetus;
	}

	public void setPiirto_asetus(Tietokantaolio piirto_asetus) {
		this.piirto_asetus = piirto_asetus;
	}

	public void poista_kaikki_tiedot(){
		keha_asetus.poista_kaikki_tiedot();
		valoaukko_asetus.poista_kaikki_tiedot();
		piirto_asetus.poista_kaikki_tiedot();
		lasirakenneasetus.poista_kaikki_tiedot();
	}

	public void tallenna_kaikki_tiedot(){
		keha_asetus.tallenna_kaikki_tiedot();
		valoaukko_asetus.tallenna_kaikki_tiedot();
		piirto_asetus.tallenna_kaikki_tiedot();
		lasirakenneasetus.tallenna_kaikki_tiedot();
	}

	
	public void tulosta_kokoonpanoluettelo(String ID){
		Ovi2 valittu_ovi = null;
		String tilausnumero = ID.substring(0, ID.indexOf("/"));
		String rivi = ID.substring(ID.indexOf("/") + 1, ID.length());
		try{
			int rivinro = Integer.parseInt(rivi);
			
			Tietokantaolio tilaus = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(tilausnumero, TIETOKANTALUOKKA.TILAUS, TietokantaluokatPronet.VIEW_TILAUS_BY_TILAUSNUMERO, TietokantaluokatPronet.PRONET);
			
			List<Tietokantaolio> tilauksen_ovet = Apufunktiot.tayta_kaikki_ovet(Arrays.asList(tilaus),null);
			for(Tietokantaolio oviolio: tilauksen_ovet){
				Ovi2 ovi = (Ovi2) oviolio;
				if(Math.abs(rivinro - ovi.getDokumentin_kentat().get("nro").getDoubleValue()) < 0.1){
					valittu_ovi = ovi;
				}
			}
			if(valittu_ovi != null){
				List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_KAIKKI, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				List<Tietokantaolio> lasirakennetiedot_kaikki_uudet = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_YHDISTETTY, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				
		    	String url = Liite_kokoonpanoluettelo_PDF.kokoonpanoluettelo(Arrays.asList(valittu_ovi), true,lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat,"kokoonpanoluettelo");
		    	this.setUrl(url);
			}
		}catch(Exception e){
			e.printStackTrace();
		}
	}
	
	public void tulosta_kokoonpanoluettelo(){
		Ovi2 ovi = this.getOvi("");
		if(ovi != null){
			HashMap<String, Valinta> valinnat = TietokantaKasittelyCustom.hae_otsikot_laaja();
//			ovi.getDokumentin_kentat().get("pariovi").setStringValue("levikkeellinen ovi, käyntiovi|oikea");
//			ovi.getDokumentin_kentat().get("ovileveys").setDoubleValue(1490);
//			ovi.getDokumentin_kentat().get("levike").setStringValue("9");
			Apufunktiot.oven_kentat_selkokielisiksi(ovi, valinnat, new HashMap<String, List<Tietokantaolio>>());
			Oviluonti.tayta_ovitiedot(ovi);
//			System.out.println("pariovi2: " + ovi.getDokumentin_kentat().get("pariovi").getStringValue());
			List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_KAIKKI, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			List<Tietokantaolio> lasirakennetiedot_kaikki_uudet = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_YHDISTETTY, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			
	    	String url = Liite_kokoonpanoluettelo_PDF.kokoonpanoluettelo(Arrays.asList(ovi), true,lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat,"kokoonpanoluettelo");
	    	this.setUrl(url);
		}
	}
	
	public void tulosta_kokoonpanoluettelo(String oviID, String valoaukkoleveys, String valoaukkokorkeus){
		try{
			double val = Double.parseDouble(valoaukkoleveys);
			double vak = Double.parseDouble(valoaukkokorkeus);
			Ovi2 ovi = this.getOvi(oviID);
			if(ovi != null){
				List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_KAIKKI, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				List<Tietokantaolio> lasirakennetiedot_kaikki_uudet = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_YHDISTETTY, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				
				ovi.getDokumentin_kentat().get("lasiaukkoleveys").setDoubleValue(val);
				ovi.getDokumentin_kentat().get("lasiaukkokorkeus").setDoubleValue(vak);
				Liite_kokoonpanoluettelo_PDF.kokoonpanoluettelo(Arrays.asList(ovi),lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat);
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}

	public Esikatselu() {
		super();
		final long startTime = System.currentTimeMillis();
		List<Tietokantaolio> kaikki_lasirakenteet = new Vector<Tietokantaolio>();
		if(Liite_lasitilaus_EXCEL.lasirakenneuudistus()){
			kaikki_lasirakenteet = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_YHDISTETTY, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		}
		else{
			kaikki_lasirakenteet = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNEVALINTA, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			
		}
		HashMap<String, Tietokantaolio> kaikki_lasirakenteet_map = TietokantaKasittelyHelper.muodosta_listasta_map(kaikki_lasirakenteet);
		this.getMapit_tietokantaolio().put("kaikki_lasirakenteet_map", kaikki_lasirakenteet_map);
		
		Collections.sort(kaikki_lasirakenteet, Apufunktiot.Comparators.ASETUSLAJITTELU_RAKENNENUMERON_PERUSTEELLA);
		List<String> lasirakennevalinta = new Vector<String>();
		for(Tietokantaolio lasirakenne: kaikki_lasirakenteet){
			String lasityyppi = lasirakenne.getDokumentin_kentat().get("lasityyppi").getStringValue();
			String lasielementin_rakenne = lasirakenne.getDokumentin_kentat().get("lasielementin_rakenne").getStringValue();
			String lasielementin_rak_nro = lasirakenne.getDokumentin_kentat().get("lasielementin_rak_nro").getStringValue();
			String tiedot = lasielementin_rak_nro + ", " + lasielementin_rakenne + ", " + lasityyppi;
			lasirakennevalinta.add(tiedot + "|" + lasirakenne.getFormID());
		}
		this.getValintalistat().put("lasirakennevalinta", lasirakennevalinta);
		final long endTime = System.currentTimeMillis();

		// TODO Auto-generated constructor stub
	}

	public void log(String msg){
//		System.out.println(Apufunktiot.class.getName() + ": " + msg);
	}
}
