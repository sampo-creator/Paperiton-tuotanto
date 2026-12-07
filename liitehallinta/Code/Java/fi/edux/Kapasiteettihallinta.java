package fi.edux;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.Tietokantaolio;

public class Kapasiteettihallinta implements Serializable {
	private static final long serialVersionUID = 1L;

	/////////////////////////////
	//MUUTTUJIEN MÄÄRITTELY ALKAA
	/////////////////////////////

	private HashMap<String, HashMap<String, Tietokantaolio>> kapasiteettidokumentit_oviluokittain;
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

	public HashMap<String, HashMap<String, Tietokantaolio>> getKapasiteettidokumentit_oviluokittain() {
		if(kapasiteettidokumentit_oviluokittain == null){
			kapasiteettidokumentit_oviluokittain = new HashMap<String, HashMap<String, Tietokantaolio>>();
		}
		return kapasiteettidokumentit_oviluokittain;
	}

	public void setKapasiteettidokumentit_oviluokittain(
			HashMap<String, HashMap<String, Tietokantaolio>> kapasiteettidokumentit_oviluokittain) {
		this.kapasiteettidokumentit_oviluokittain = kapasiteettidokumentit_oviluokittain;
	}
	
	///////////////////////////////
	//MUUTTUJIEN MÄÄRITTELY PÄÄTTYY
	///////////////////////////////

	//////////////////////////////
	//FUNKTIOIDEN MÄÄRITTELY ALKAA
	//////////////////////////////
	
	public void tallenna_kapasiteettimerkinnat(){
		for(String oviluokka: this.getKapasiteettidokumentit_oviluokittain().keySet()){
			for(String viikko: this.getKapasiteettidokumentit_oviluokittain().get(oviluokka).keySet()){
				
				Tietokantaolio kapasiteettimerkinta = this.getKapasiteettidokumentit_oviluokittain().get(oviluokka).get(viikko);
				String ovilk = kapasiteettimerkinta.getDokumentin_kentat().get("oviluokka").getStringValue().toLowerCase().trim();
				String tuotantoviikko = kapasiteettimerkinta.getDokumentin_kentat().get("tuotantoviikko").getStringValue();
				double kapasiteetti = kapasiteettimerkinta.getDokumentin_kentat().get("kapasiteetti").getDoubleValue();
				log("tallennus: " + ovilk + " - " + tuotantoviikko + " - " + kapasiteetti);
				
				kapasiteettimerkinta.tallenna_kaikki_tiedot();
			}
		}
	}
	
	public Vector<String> hae_valittu_viikkoalue(){
		Vector<String> viikkoalue = new Vector<String>();
		int aloitusindeksi = this.getViikkovalinta().indexOf(this.getValittu_viikko());
		for(int index = aloitusindeksi; index < aloitusindeksi + 11; ++index){
			viikkoalue.add(this.getViikkovalinta().get(index));
		}
		return viikkoalue;
	}
	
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
	
	public Kapasiteettihallinta() {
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

		//päivitetään kapasiteettidokumentit

		this.getKapasiteettidokumentit_oviluokittain().clear();
		for(String oviluokka: kuvaajassa_naytettavat_oviluokat()){
			HashMap<String, Tietokantaolio> kapasiteetit = new HashMap<String, Tietokantaolio>();
			this.getKapasiteettidokumentit_oviluokittain().put(oviluokka, kapasiteetit);
		}
		
		List<Tietokantaolio> kapasiteettidokumentit = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.KAPASITEETTIMERKINTA, "Kapasiteettimerkinnat", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		for(Tietokantaolio kapasiteettimerkinta: kapasiteettidokumentit){
			String oviluokka = kapasiteettimerkinta.getDokumentin_kentat().get("oviluokka").getStringValue().toLowerCase().trim();
			String tuotantoviikko = kapasiteettimerkinta.getDokumentin_kentat().get("tuotantoviikko").getStringValue();
			if(kuvaajassa_naytettavat_oviluokat().contains(oviluokka) && this.hae_valittu_viikkoalue().contains(tuotantoviikko)){	
				HashMap<String, Tietokantaolio> kapasiteettidokumentit_oviluokittain = this.getKapasiteettidokumentit_oviluokittain().get(oviluokka);
				kapasiteettidokumentit_oviluokittain.put(tuotantoviikko, kapasiteettimerkinta);
			}
		}
		
		for(String oviluokka: kuvaajassa_naytettavat_oviluokat()){
			HashMap<String, Tietokantaolio> kapasiteetit = this.getKapasiteettidokumentit_oviluokittain().get(oviluokka);
			for(String viikko: this.hae_valittu_viikkoalue()){
				Tietokantaolio kapasiteetti = kapasiteetit.get(viikko);
				if(kapasiteetti == null){
					Tietokantaolio uusi_kapasiteetti = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.KAPASITEETTIMERKINTA);
					uusi_kapasiteetti.getDokumentin_kentat().get("oviluokka").setStringValue(oviluokka);
					uusi_kapasiteetti.getDokumentin_kentat().get("tuotantoviikko").setStringValue(viikko);
					uusi_kapasiteetti.getDokumentin_kentat().get("kapasiteetti").setDoubleValue(0);
					
					kapasiteetit.put(viikko, uusi_kapasiteetti);
				}
			}
		}
	}

	public void log(String msg){
	//	System.out.println(this.getClass().getName() + ": " + msg);
	}
}
