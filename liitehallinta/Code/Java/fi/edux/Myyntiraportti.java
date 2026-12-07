package fi.edux;

import java.io.Serializable;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.faces.context.FacesContext;

import testipackage.Ovi2;
import testipackage.Oviluonti;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.TietokantaluokatPronet;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.Interface_ENUMS;
import fi.sentatel.notesorm.Kayttoliittymamalli;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;
import fi.sentatel.notesorm.Tietokantaolio.DOKUMENTIN_KENTTATYYPPI;

public class Myyntiraportti extends Kayttoliittymamalli implements Serializable{
	private static final long serialVersionUID = 1L;
	
	List<Tietokantaolio> naytettavat_ovet;
	
	@SuppressWarnings("unchecked")
	public List<Tietokantaolio> getNaytettavat_ovet() {
		Map<String, String> viewScope = FacesContext.getCurrentInstance().getViewRoot().getViewMap();
		if(naytettavat_ovet == null){
			String valittu_ovimalli = (String) viewScope.get("valittu_ovimalli");
			if(valittu_ovimalli == null){
				valittu_ovimalli = "Kaikki";
			}
			String valittu_tilausnumero = (String) viewScope.get("valittu_tilausnumero");
			if(valittu_tilausnumero == null){
				valittu_tilausnumero = "Kaikki";
			}
			String valittu_merkki = (String) viewScope.get("valittu_merkki");
			if(valittu_merkki == null){
				valittu_merkki = "Kaikki";
			}
			String valittu_vuosi = (String) viewScope.get("valittu_vuosi");
			if(valittu_vuosi == null){
				valittu_vuosi = "Kaikki";
			}
			String valittu_viikko = (String) viewScope.get("valittu_viikko");
			if(valittu_viikko == null){
				valittu_viikko = "Kaikki";
			}
			String valittu_oviluokka = (String) viewScope.get("valittu_oviluokka");
			if(valittu_oviluokka == null){
				valittu_oviluokka = "Kaikki";
			}
			String valittu_rakenne = (String) viewScope.get("valittu_rakenne");
			if(valittu_rakenne == null){
				valittu_rakenne = "Kaikki";
			}
			String valittu_tilaussarjaid = (String) viewScope.get("valittu_tilaussarjaid");
			if(valittu_tilaussarjaid == null){
				valittu_tilaussarjaid = "Ei valittu";
			}
			String valittu_ulkovari = (String) viewScope.get("valittu_ulkovari");
			if(valittu_ulkovari == null){
				valittu_ulkovari = "Kaikki";
			}
			naytettavat_ovet = this.ovihaku(
					valittu_tilausnumero, 
					valittu_merkki, 
					valittu_vuosi, 
					valittu_viikko, 
					valittu_oviluokka, 
					valittu_rakenne, 
					valittu_tilaussarjaid, 
					valittu_ulkovari,
					valittu_ovimalli
			);
		}
		return naytettavat_ovet;
	}

	public void setNaytettavat_ovet(List<Tietokantaolio> naytettavat_ovet) {
		this.naytettavat_ovet = naytettavat_ovet;
	}
	
	public String hae_naytettavien_ovien_maara_ja_hinta(){
		double naytettavien_ovien_maara = 0;
		double yhteishinta = 0;
		for(Tietokantaolio ovi: this.getNaytettavat_ovet()){
			yhteishinta = yhteishinta + ovi.getDokumentin_kentat().get("hinta").getDoubleValue();
			naytettavien_ovien_maara = naytettavien_ovien_maara + ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
		}
		
		return Integer.toString((int)naytettavien_ovien_maara) + "kpl (" + (int) yhteishinta + "€)";
	}
	
	public String etsi_oven_tilaussarja(String tilausnumero){
		String info = "";
		List<String> sarjat = new Vector<String>();
		List<Tietokantaolio> ovet = this.ovihaku2(
				tilausnumero, 
				"Kaikki", 
				"Kaikki", 
				"Kaikki", 
				"Kaikki", 
				"Kaikki", 
				"Kaikki"
		);
		for(int i = 0; i < ovet.size(); ++i){
			Ovi2 ovi = (Ovi2) ovet.get(i);
			String tilaussarja = ovi.getDokumenttiin_kuulumattomat_kentat().get("tilaussarja").getStringValue();
			if(!sarjat.contains(tilaussarja)){
				sarjat.add(tilaussarja);
			}
		}
		for(int i = 0; i < sarjat.size(); ++i){
			String sarja = sarjat.get(i);
			info += sarja;
			if(i < sarjat.size() - 1){
				info += ", ";
			}
		}
		return info;
	}

	
	public void tayta_ovien_valintalistat(){
		Vector<String> viikkolista = new Vector<String>();
		Vector<String> vuosilista = new Vector<String>();
		Vector<String> tilausnumerot = new Vector<String>();
		Vector<String> merkit = new Vector<String>();
		Vector<String> ovimallit = new Vector<String>();
		for(Tietokantaolio ovi: this.getSisalto().get(TIETOKANTALUOKKA.OVI)){
			String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
			String merkki = ovi.getDokumentin_kentat().get("merkki").getStringValue();
			String ovimalli = ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue();
			if(!"".equals(ovimalli.trim())){
				if(!ovimallit.contains(ovimalli + "|" + ovimalli)){
					ovimallit.add(ovimalli + "|" + ovimalli);
				}
			}
			if(!"".equals(tilausnumero.trim())){
				if(!tilausnumerot.contains(tilausnumero + "|" + tilausnumero)){
					tilausnumerot.add(tilausnumero + "|" + tilausnumero);
				}
			}
			if(!"".equals(merkki.trim())){
				if(!merkit.contains(merkki + "|" + merkki)){
					merkit.add(merkki + "|" + merkki);
				}
			}
		}
		for(int i = 1; i < 53; ++i){
			viikkolista.add(Integer.toString(i));
		}
		int year = Calendar.getInstance().get(Calendar.YEAR);
		year --;
		for(int i = 0; i < 3; ++i){
			vuosilista.add(Integer.toString(year));
			++year;
		}
		Collections.sort(ovimallit);
		this.getValintalistat().put("ovimallilista", ovimallit);
		this.getValintalistat().put("tilausnumerolista", tilausnumerot);
		Collections.sort(merkit);
		this.getValintalistat().put("merkkilista", merkit);
		this.getValintalistat().put("viikkolista", viikkolista);
		this.getValintalistat().put("vuosilista", vuosilista);
	}

	public List<Tietokantaolio> ovihaku(String valittu_tilausnumero, String valittu_merkki, String valittu_vuosi, String valittu_viikko, String valittu_oviluokka, String valittu_rakenne, String valittu_tilaussarjaid, String valittu_ulkovari, String valittu_ovimalli){
		List<Tietokantaolio> haetut_ovet = new Vector<Tietokantaolio>();
		for(Tietokantaolio ovi: this.getSisalto().get(TIETOKANTALUOKKA.OVI)){
			boolean voi_lisata = true;
			log(
				"haetaan " +
				ovi.getDokumentin_kentat().get("oviluokka").getStringValue() + ", " +
				ovi.getDokumentin_kentat().get("merkki").getStringValue() + ", " +
				ovi.getDokumentin_kentat().get("tilaussarjaid").getStringValue()
			);
			
			String oviluokka = ovi.getDokumentin_kentat().get("oviluokka").getStringValue();
			if(!"Viennin ovet".equals(oviluokka)){
				oviluokka = "Kotimaan ovet";
			}
			if(!"Kaikki".equals(valittu_ovimalli) && !ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue().equals(valittu_ovimalli)){
				voi_lisata = false;
			}
			if(!"Kaikki".equals(valittu_tilausnumero) && !ovi.getDokumentin_kentat().get("tilausnumero").getStringValue().equals(valittu_tilausnumero)){
				voi_lisata = false;
			}
			if(!"Kaikki".equals(valittu_merkki) && !ovi.getDokumentin_kentat().get("merkki").getStringValue().equals(valittu_merkki)){
				voi_lisata = false;
			}
			if(!"Kaikki".equals(valittu_vuosi) && !ovi.getDokumentin_kentat().get("toimitusvuosi").getStringValue().equals(valittu_vuosi)){
				voi_lisata = false;
			}
			if(!"Kaikki".equals(valittu_viikko) && !ovi.getDokumentin_kentat().get("toimitusviikko").getStringValue().equals(valittu_viikko)){
				voi_lisata = false;
			}
			if(!"Kaikki".equals(valittu_oviluokka) && !oviluokka.equals(valittu_oviluokka)){
				voi_lisata = false;
			}
			if(!"Kaikki".equals(valittu_rakenne) && !ovi.getDokumenttiin_kuulumattomat_kentat().get("ovirakenne").getStringValue().equals(valittu_rakenne)){
				voi_lisata = false;
			}
			log("oven tilaussarjaid: " + ovi.getDokumentin_kentat().get("merkki").getStringValue() + " - " + ovi.getDokumentin_kentat().get("tilaussarjaid").getStringValue());
			if(!"".equals(ovi.getDokumentin_kentat().get("tilaussarjaid").getStringValue())){
				if(!"Kaikki".equals(valittu_tilaussarjaid) && !ovi.getDokumentin_kentat().get("tilaussarjaid").getStringValue().equals(valittu_tilaussarjaid)){
					voi_lisata = false;
				}
			}
			if("".equals(ovi.getDokumentin_kentat().get("tilaussarjaid").getStringValue())){
				if(!"Ei valittu".equals(valittu_tilaussarjaid)){
					voi_lisata = false;
				}
			}
			if(!"Kaikki".equals(valittu_ulkovari) && !ovi.getDokumentin_kentat().get("vari").getStringValue().equals(valittu_ulkovari)){
				voi_lisata = false;
			}
			if(voi_lisata){
				haetut_ovet.add(ovi);
			}
			Collections.sort(haetut_ovet, Apufunktiot.Comparators.OVILAJITTELU_SARJOITUS);
		}
		
		return haetut_ovet;
	}
	
	public List<Tietokantaolio> ovihaku2(String valittu_tilausnumero, String valittu_merkki, String valittu_vuosi, String valittu_viikko, String valittu_oviluokka, String valittu_rakenne, String valittu_ulkovari){
		List<Tietokantaolio> haetut_ovet = new Vector<Tietokantaolio>();
		for(Tietokantaolio ovi: this.getSisalto().get(TIETOKANTALUOKKA.OVI)){
			boolean voi_lisata = true;
			log(
				"haetaan " +
				ovi.getDokumentin_kentat().get("oviluokka").getStringValue() + ", " +
				ovi.getDokumentin_kentat().get("merkki").getStringValue() + ", " +
				ovi.getDokumentin_kentat().get("tilaussarjaid").getStringValue()
			);
			
			
			if(!"Kaikki".equals(valittu_tilausnumero) && !ovi.getDokumentin_kentat().get("tilausnumero").getStringValue().equals(valittu_tilausnumero)){
				voi_lisata = false;
			}
			if(!"Kaikki".equals(valittu_merkki) && !ovi.getDokumentin_kentat().get("merkki").getStringValue().equals(valittu_merkki)){
				voi_lisata = false;
			}
			if(!"Kaikki".equals(valittu_vuosi) && !ovi.getDokumentin_kentat().get("toimitusvuosi").getStringValue().equals(valittu_vuosi)){
				voi_lisata = false;
			}
			if(!"Kaikki".equals(valittu_viikko) && !ovi.getDokumentin_kentat().get("toimitusviikko").getStringValue().equals(valittu_viikko)){
				voi_lisata = false;
			}
			if(!"Kaikki".equals(valittu_oviluokka) && !ovi.getDokumentin_kentat().get("oviluokka").getStringValue().equals(valittu_oviluokka)){
				voi_lisata = false;
			}
			if(!"Kaikki".equals(valittu_rakenne) && !ovi.getDokumenttiin_kuulumattomat_kentat().get("ovirakenne").getStringValue().equals(valittu_rakenne)){
				voi_lisata = false;
			}
			if(!"Kaikki".equals(valittu_ulkovari) && !ovi.getDokumentin_kentat().get("vari").getStringValue().equals(valittu_ulkovari)){
				voi_lisata = false;
			}
			if(voi_lisata){
				haetut_ovet.add(ovi);
			}
			Collections.sort(haetut_ovet, Apufunktiot.Comparators.OVILAJITTELU_SARJOITUS);
		}
		
		return haetut_ovet;
	}
	

	
	public static void tayta_sisalto_mapista(Tietokantaolio tietokantaolio, Interface_ENUMS haettava_oliotyyppi, HashMap<String, List<Tietokantaolio>> tietokantaoliotByAvain, String avain){
		tietokantaolio.getSisalto().get(haettava_oliotyyppi).clear();
//		log("täytetään sisältö mapista: " + tietokantaolio.getUNID() + " - " + haettava_oliotyyppi.toString()); 
		List<Tietokantaolio> tietokantaoliot = tietokantaoliotByAvain.get(avain);
		if(tietokantaoliot == null){
			tietokantaoliot = new Vector<Tietokantaolio>();
		}
//		log("lkm: " + tietokantaoliot.size());
		tietokantaolio.getSisalto().get(haettava_oliotyyppi).addAll(tietokantaoliot);
	}

	public static List<Tietokantaolio> tayta_kaikki_ovet(List<Tietokantaolio> tilaukset, HashMap<String, Tietokantaolio> tilaussarjamap){

		long start2 = System.nanoTime();
		List<String> tilausidt = new Vector<String>();
		//haetaan kaikki ovet
		for(Tietokantaolio tilaus: tilaukset){
			tilausidt.add(tilaus.getFormID());
		}

		List<Tietokantaolio> ovet = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanoilla(tilausidt, TIETOKANTALUOKKA.OVI, "(ovetbyTilausID)", TietokantaluokatPronet.PRONET);
		HashMap<String, List<Tietokantaolio>> ovetByTilausid = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(ovet, "tilausid");

		List<Tietokantaolio> kaikki_ovet = new Vector<Tietokantaolio>();
		try{
			

//			List<String> oviidt = new Vector<String>();
			HashMap<String, Valinta> valinnat = TietokantaKasittelyCustom.hae_otsikot_laaja();
			for(int j = 0; j < tilaukset.size(); ++j){
				Tietokantaolio tilaus = tilaukset.get(j);
				Myyntiraportti.tayta_sisalto_mapista(tilaus, TIETOKANTALUOKKA.OVI, ovetByTilausid, tilaus.getFormID());
			}
			
			for(int j = 0; j < tilaukset.size(); ++j){
				Tietokantaolio tilaus = tilaukset.get(j);
				//TOIMITUSAIKATIEDOT
				String toimitusaikatiedot = "";
				String toimitusviikko = tilaus.getDokumentin_kentat().get("toimitusviikko").getStringValue();
				String toimitusvuosi = tilaus.getDokumentin_kentat().get("toimitusvuosi").getStringValue();
				Date tarjousdate = tilaus.getDokumentin_kentat().get("tarjouspvm").getDateValue();
				String tarjouspvm = "";
				if(tarjousdate != null){
					tarjouspvm = ", " + Formatointi.dateformat1(tarjousdate);
				}
				toimitusaikatiedot = toimitusaikatiedot + toimitusviikko + "/" + toimitusvuosi + tarjouspvm;
				Dokumentin_kentta toimitusaikatiedot_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
				toimitusaikatiedot_kentta.setStringValue(toimitusaikatiedot);
				tilaus.getDokumentin_kentat().put("toimitusaikatiedot", toimitusaikatiedot_kentta);

				//LISÄTÄÄN LISTALLE KAIKKI OVET
				for(Tietokantaolio oviolio: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
					if("".equals(oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue().trim())){
						oviolio.getDokumentin_kentat().get("tilaussarjaid").setStringValue("Ei valittu");
					}
					kaikki_ovet.add(oviolio);
				}
				for(Tietokantaolio oviolio: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
					for(String avain: Apufunktiot.tiedot_tilausdokumentilta()){
						oviolio.getDokumentin_kentat().put(avain, tilaus.getDokumentin_kentat().get(avain));
					}

					//Lisätään tilaussarjakenttä
					Dokumentin_kentta tilaussarjakentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					oviolio.getDokumenttiin_kuulumattomat_kentat().put("tilaussarja", tilaussarjakentta);
					Tietokantaolio sarja = tilaussarjamap.get(oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue());
					if(sarja != null){
						tilaussarjakentta.setStringValue(sarja.getDokumentin_kentat().get("nimi").getStringValue());
					}
					
//					Apufunktiot.oven_kentat_selkokielisiksi(oviolio, valinnat, ovien_varusteetByOviid);
					Apufunktiot.oven_kentat_selkokielisiksi(oviolio, valinnat, null);
					Oviluonti.tayta_ovitiedot((Ovi2) oviolio);
					
					//Analysoidaan pintakäsittely
					Apufunktiot.pintakasittelyn_analysointi(oviolio);
				}
			}
			
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return kaikki_ovet;
	}

	////////////////////////////////
	//FUNKTIOIDEN MÄÄRITTELY PÄÄTTYY
	////////////////////////////////

	public Myyntiraportti() {
		

		String url = FacesContext.getCurrentInstance().getExternalContext().getRequestServletPath();
		boolean allow = false;
		if(url.toLowerCase().contains("myyntiraportti.xsp")){
			allow = true;
		}
		if(!allow){
			return;
		}
//
		long start = System.nanoTime();
		//haetaan tilaussarjat
		List<Tietokantaolio> tilaussarjat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA, "TilaussarjatByTilaussarjaID", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		HashMap<String, Tietokantaolio> tilaussarjatByTilaussarjaid = TietokantaKasittelyHelper.muodosta_listasta_map(tilaussarjat);
		Collections.sort(tilaussarjat, Apufunktiot.Comparators.TILAUSSARJALAJITTELU_NIMEN_PERUSTEELLA);
		this.getSisalto().put(TIETOKANTALUOKKA.TILAUSSARJA, tilaussarjat);
		this.getMapit_tietokantaolio().put("tilaussarjatByTilaussarjaid", tilaussarjatByTilaussarjaid);

		//haetaan sarjoitetut ovet
		List<Tietokantaolio> tilaukset = new Vector<Tietokantaolio>();
		tilaukset = TietokantaKasittelyCustom.hae_kaikki_tilaukset2();
		List<Tietokantaolio> kaikki_ovet = Myyntiraportti.tayta_kaikki_ovet(tilaukset,tilaussarjatByTilaussarjaid);
		
		this.getSisalto().put(TIETOKANTALUOKKA.OVI, kaikki_ovet);

		//täytetään valintalistat
		this.getValintalistat().put("tilaussarjalista", TietokantaKasittelyCustom.hae_tilaussarjalista());
		Collections.sort(this.getValintalistat().get("tilaussarjalista"));
		List<String> tilaussarjalista_numeroilla = TietokantaKasittelyCustom.hae_tilaussarjalista_numeroilla(kaikki_ovet,tilaussarjat);
		this.getValintalistat().put("tilaussarjalista_numeroilla", tilaussarjalista_numeroilla);
		this.getValintalistat().put("tilaussarjalista_numeroilla_kaikki", tilaussarjalista_numeroilla);
//		this.getValintalistat().put("tilaussarjalista_numeroilla_kaikki", TietokantaKasittelyCustom.hae_tilaussarjalista_numeroilla_pitka(kaikki_ovet));
		Collections.sort(this.getValintalistat().get("tilaussarjalista_numeroilla"));
		Collections.sort(this.getValintalistat().get("tilaussarjalista_numeroilla_kaikki"));
		this.getValintalistat().put("ulkovarilista", TietokantaKasittelyCustom.hae_ovivarilista_ulko(kaikki_ovet));
		this.tayta_ovien_valintalistat();
		
	}
}
