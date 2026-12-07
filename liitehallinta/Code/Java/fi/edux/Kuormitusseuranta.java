package fi.edux;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Calendar;
import java.util.Vector;

import testipackage.ENUMS;
import testipackage.Ovi2;
import testipackage.Oviluonti;

import fi.customer.notesorm.*;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.*;
import fi.sentatel.notesorm.Tietokantaolio.DOKUMENTIN_KENTTATYYPPI;

public class Kuormitusseuranta extends Kayttoliittymamalli implements Serializable {
	private static final long serialVersionUID = 1L;

	/////////////////////////////
	//MUUTTUJIEN MÄÄRITTELY ALKAA
	/////////////////////////////
	
	private List<String> tilausvalinta; 
	private HashMap<String, KuormitusKuvaaja> kuvaajat_oviluokittain;
	private String valittu_oviluokka;
	private Vector<String> viikkovalinta;
	private String valittu_viikko;

	public String getValittu_viikko() {
		if(valittu_viikko == null){
			valittu_viikko = "";
		}
		return valittu_viikko;
	}

	public void setValittu_viikko(String valittu_viikko) {
		this.valittu_viikko = valittu_viikko;
	}

	public Vector<String> getViikkovalinta() {
		if(viikkovalinta == null){
			viikkovalinta = new Vector<String>();
		}
		return viikkovalinta;
	}

	public void setViikkovalinta(Vector<String> viikkovalinta) {
		this.viikkovalinta = viikkovalinta;
	}

	public String getValittu_oviluokka() {
		if(valittu_oviluokka == null){
			valittu_oviluokka = "";
		}
		return valittu_oviluokka;
	}

	public void setValittu_oviluokka(String valittu_oviluokka) {
		this.valittu_oviluokka = valittu_oviluokka;
	}

	public List<String> getTilausvalinta() {
		if(tilausvalinta == null){
			tilausvalinta = new Vector<String>();
		}
		return tilausvalinta;
	}

	public void setTilausvalinta(List<String> tilausvalinta) {
		this.tilausvalinta = tilausvalinta;
	}

	public HashMap<String, KuormitusKuvaaja> getKuvaajat_oviluokittain() {
		if(kuvaajat_oviluokittain == null){
			kuvaajat_oviluokittain = new HashMap<String, KuormitusKuvaaja>();
		}
		return kuvaajat_oviluokittain;
	}

	public void setKuvaajat_oviluokittain(
			HashMap<String, KuormitusKuvaaja> kuvaajat_oviluokittain) {
		this.kuvaajat_oviluokittain = kuvaajat_oviluokittain;
	}
	
	///////////////////////////////
	//MUUTTUJIEN MÄÄRITTELY PÄÄTTYY
	///////////////////////////////

	//////////////////////////////
	//FUNKTIOIDEN MÄÄRITTELY ALKAA
	//////////////////////////////
	
	public KuormitusKuvaaja hae(String hakusana){
		this.paivita_kuormitusseuranta();
		return this.getKuvaajat_oviluokittain().get(hakusana);
	}
	
	public Vector<String> hae_kuvaajan_viikkoalue(){
		Vector<String> viikkoalue = new Vector<String>();
		int aloitusindeksi = this.getViikkovalinta().indexOf(this.getValittu_viikko());
		for(int index = aloitusindeksi; index < aloitusindeksi + 4; ++index){
			viikkoalue.add(this.getViikkovalinta().get(index));
		}
		return viikkoalue;
	}
	
	public double laske_viikon_kokonaiskapasiteetti(String viikko){
		Kapasiteettihallinta kapasiteettihallinta = new Kapasiteettihallinta();
		double kokonaiskapasiteetti = 0;
		for(String oviluokka: kuvaajassa_naytettavat_oviluokat()){
			Tietokantaolio kapasiteettimerkinta = kapasiteettihallinta.getKapasiteettidokumentit_oviluokittain().get(oviluokka).get(viikko);
			double oviluokan_kapasiteetti = kapasiteettimerkinta.getDokumentin_kentat().get("kapasiteetti").getDoubleValue();
			kokonaiskapasiteetti = kokonaiskapasiteetti + oviluokan_kapasiteetti;
		}
		return kokonaiskapasiteetti;
	}
	
	public String hae_viikkotieto(Calendar pvm){
		return pvm.get(Calendar.WEEK_OF_YEAR) + "/" + pvm.get(Calendar.YEAR);
	}

	public void paivita_kuormitusseuranta(){
		log("päivitys alkaa");
		try{
			this.getKuvaajat_oviluokittain().clear();
			
			//Alustetaan näytettävät sarjat
			for(String sarja: Arrays.asList("Kaikki", "paneeliovi", "ulko-ovi")){
				KuormitusKuvaaja kuormituskuvaaja = new KuormitusKuvaaja(this);
				this.getKuvaajat_oviluokittain().put(sarja, kuormituskuvaaja);
			}
	
			List<String> viikkoalue = this.hae_kuvaajan_viikkoalue();
//			log("viikkoalue: " + viikkoalue);

//			for(Tietokantaolio tilaus: tilaukset){
//				List<Tietokantaolio> sarjoitetut_ovet = Apufunktiot.tayta_sarjoitetut_ovet(Arrays.asList(tilaus));
				for(Tietokantaolio ovi: this.getVapaa_tietosisaltomap_oliolista().get("kaikki_naytettavat_ovet")){
					String merkki = ovi.getDokumentin_kentat().get("merkki").getStringValue().toLowerCase();
					String oviluokka = ovi.getDokumentin_kentat().get("oviluokka").getStringValue().toLowerCase().trim().toLowerCase();
					String toimitusviikko = ovi.getDokumentin_kentat().get("toimitusviikko").getStringValue();
					String toimitusvuosi = ovi.getDokumentin_kentat().get("toimitusvuosi").getStringValue();
					String viikko_ja_vuosi = toimitusviikko + "/" + toimitusvuosi;
					int ovien_lkm = (int) ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
					
					//JOS OVI ON PARIOVI, KAPPALEMÄÄRÄ PITÄÄ TUPLATA KUORMITUSKUVAAJAA VARTEN
					Ovi2 ovi2 = (Ovi2) ovi;
					if(ovi2.getPariovitieto().equals(ENUMS.PARIOVITIETO.TASAJAKOINEN_PARIOVI)){
						ovien_lkm = ovien_lkm*2;
					}
//							log("viikkovertailu: " + viikko_ja_vuosi + " - " + valittu_toimitusviikko);
					if(viikkoalue.contains(viikko_ja_vuosi) && kuvaajassa_naytettavat_oviluokat().contains(oviluokka)){
						log("merkki ja oviluokka: " + merkki + " - " + oviluokka);
//						ovien_lkm = 10;

						HashMap<String, Double> kesto_tyypeittain_tilaus = this.getKuvaajat_oviluokittain().get(oviluokka).getViikon_tunnit_tuotanto().get(viikko_ja_vuosi);
						Double tuoteryhman_yhteiskesto_tilaus = kesto_tyypeittain_tilaus.get(oviluokka);
						if(tuoteryhman_yhteiskesto_tilaus == null){
							tuoteryhman_yhteiskesto_tilaus = 0.0;
						}
						tuoteryhman_yhteiskesto_tilaus = tuoteryhman_yhteiskesto_tilaus + ovien_lkm;
						kesto_tyypeittain_tilaus.put(oviluokka, tuoteryhman_yhteiskesto_tilaus);
						
						HashMap<String, Double> kesto_tyypeittain_tehdas = this.getKuvaajat_oviluokittain().get("Kaikki").getViikon_tunnit_tuotanto().get(viikko_ja_vuosi);
						Double tuoteryhman_yhteiskesto_tehdas = kesto_tyypeittain_tehdas.get(oviluokka);
						if(tuoteryhman_yhteiskesto_tehdas == null){
							tuoteryhman_yhteiskesto_tehdas = 0.0;
						}
						tuoteryhman_yhteiskesto_tehdas = tuoteryhman_yhteiskesto_tehdas + ovien_lkm;
						kesto_tyypeittain_tehdas.put(oviluokka, tuoteryhman_yhteiskesto_tehdas);

					}
				}
//			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}

//	public static List<Tietokantaolio> tayta_kaikki_ovet(List<Tietokantaolio> tilaukset){
//		List<Tietokantaolio> kaikki_ovet = new Vector<Tietokantaolio>();
//		try{
//			HashMap<String, String> valinnat = TietokantaKasittelyCustom.hae_otsikot();
//			List<String> tiedot_tilausdokumentilta = Apufunktiot.tiedot_tilausdokumentilta();
//			for(Tietokantaolio tilaus: tilaukset){
//				
//				//TOIMITUSAIKATIEDOT
//				String toimitusaikatiedot = "";
//				String toimitusviikko = tilaus.getDokumentin_kentat().get("toimitusviikko").getStringValue();
//				String toimitusvuosi = tilaus.getDokumentin_kentat().get("toimitusvuosi").getStringValue();
//				Date tarjousdate = tilaus.getDokumentin_kentat().get("tarjouspvm").getDateValue();
//				String tarjouspvm = "";
//				if(tarjousdate != null){
//					tarjouspvm = ", " + Formatointi.dateformat1(tarjousdate);
//				}
//				toimitusaikatiedot = toimitusaikatiedot + toimitusviikko + "/" + toimitusvuosi + tarjouspvm;
//				Dokumentin_kentta toimitusaikatiedot_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
//				toimitusaikatiedot_kentta.setStringValue(toimitusaikatiedot);
//				tilaus.getDokumentin_kentat().put("toimitusaikatiedot", toimitusaikatiedot_kentta);
//				
//				TietokantaKasittelyHelper.tayta_sisalto(tilaus, TIETOKANTALUOKKA.OVI, "(ovetbyTilausID)", TietokantaluokatPronet.PRONET);
//				for(Tietokantaolio oviolio: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
//					Apufunktiot.oven_kentat_selkokielisiksi(oviolio, valinnat);
//					Oviluonti.tayta_ovitiedot((Ovi2) oviolio);
//					kaikki_ovet.add(oviolio);
//				}
//				for(Tietokantaolio oviolio: kaikki_ovet){
//					for(String avain: tiedot_tilausdokumentilta){
//						oviolio.getDokumentin_kentat().put(avain, tilaus.getDokumentin_kentat().get(avain));
//					}
//				}
//			}
//		}
//		catch(Exception e){
//			e.printStackTrace();
//		}
//		return kaikki_ovet;
//	}

	
	public static List<String> kuvaajassa_naytettavat_oviluokat(){
		return Arrays.asList(
				Edux.paneeliovi(),
				Edux.ulko_ovi(),
				Edux.sisaovi(),
				Edux.parvekeovi()
		);
	}

	////////////////////////////////
	//FUNKTIOIDEN MÄÄRITTELY PÄÄTTYY
	////////////////////////////////

	public Kuormitusseuranta() {

		List<Tietokantaolio> tilaukset = TietokantaKasittelyCustom.hae_kaikki_tilaukset();
		List<Tietokantaolio> kaikki_naytettavat_ovet = new Vector<Tietokantaolio>();
		List<Tietokantaolio> sarjoitetut_ovet = Apufunktiot.tayta_sarjoitetut_ovet(tilaukset);
		kaikki_naytettavat_ovet.addAll(sarjoitetut_ovet);
		this.getVapaa_tietosisaltomap_oliolista().put("kaikki_naytettavat_ovet", kaikki_naytettavat_ovet);
		
		this.getViikkovalinta().clear();
		
		//alustetaan viikkolista
		Calendar tanaan = Calendar.getInstance();
		for(int i = 0; i < 52; ++i){
			int tama_vuosi = tanaan.get(Calendar.YEAR);
			int tama_viikko = tanaan.get(Calendar.WEEK_OF_YEAR);
			String viikko_ja_vuosi = tama_viikko + "/" + tama_vuosi;
			this.getViikkovalinta().add(viikko_ja_vuosi);
			tanaan.add(Calendar.WEEK_OF_YEAR, 1);
		}
		this.setValittu_viikko(this.getViikkovalinta().get(0));
		
		this.setValittu_oviluokka("Kaikki");
	}
	
	//KUORMITUSKUVAAJAN RAKENTAJA. ERI ASIA KUIN KUORMITUSSERANNAN RAKENTAJA (YLLÄ)
	public class KuormitusKuvaaja implements Serializable {
		private static final long serialVersionUID = 1L;

		private HashMap<String, HashMap<String, Double>> viikon_tunnit_tuotanto;

		public HashMap<String, HashMap<String, Double>> getViikon_tunnit_tuotanto() {
			if(viikon_tunnit_tuotanto == null){
				viikon_tunnit_tuotanto = new HashMap<String, HashMap<String, Double>>();
			}
			return viikon_tunnit_tuotanto;
		}

		public void setViikon_tunnit_tuotanto(
				HashMap<String, HashMap<String, Double>> viikon_tunnit_tuotanto) {
			this.viikon_tunnit_tuotanto = viikon_tunnit_tuotanto;
		}
		
		public KuormitusKuvaaja(Kuormitusseuranta kuormitusseuranta) {
			try{
				
				//ALUSTETAAN TUOTANNON TUNNIT
				HashMap<String, HashMap<String, Double>> viikon_tunnit_tuotanto = new HashMap<String, HashMap<String, Double>>();

				for(String viikko: kuormitusseuranta.hae_kuvaajan_viikkoalue()){
					HashMap<String, Double> kesto_tyypeittain = new HashMap<String, Double>();
					for(String tuotetyyppi: kuvaajassa_naytettavat_oviluokat()){
						kesto_tyypeittain.put(tuotetyyppi, 0.0);
					}
					viikon_tunnit_tuotanto.put(viikko, kesto_tyypeittain);
				}
				this.setViikon_tunnit_tuotanto(viikon_tunnit_tuotanto);
			}
			catch(Exception e){
				e.printStackTrace();
			}
		}

		
	}
	
	public void log(String msg){
//		System.out.println(this.getClass().getName() + ": " + msg);
	}
}
