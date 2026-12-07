package fi.edux;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.HashMap;
import java.util.Vector;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.sentatel.notesorm.Tietokantaolio;

public class Tuotannon_seuranta implements Serializable {
	private static final long serialVersionUID = 1L;
	
	/////////////////////////////
	//MUUTTUJIEN M컴RITTELY ALKAA
	/////////////////////////////
	 
	List<Tietokantaolio> sarjoitetut_ovet;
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

	public void setViikkovalinta(Vector<String> viikkovalinta) {
		this.viikkovalinta = viikkovalinta;
	}

	public Vector<String> getViikkovalinta() {
		if(viikkovalinta == null){
			viikkovalinta = new Vector<String>();
		}
		return viikkovalinta;
	}

	public List<Tietokantaolio> getSarjoitetut_ovet() {
		if(sarjoitetut_ovet == null){
			sarjoitetut_ovet = new Vector<Tietokantaolio>();
		}
		return sarjoitetut_ovet;
	}

	public void setSarjoitetut_ovet(List<Tietokantaolio> sarjoitetut_ovet) {
		this.sarjoitetut_ovet = sarjoitetut_ovet;
	}
	
	///////////////////////////////
	//MUUTTUJIEN M컴RITTELY P컴TTYY
	///////////////////////////////

	//////////////////////////////
	//FUNKTIOIDEN M컴RITTELY ALKAA
	//////////////////////////////
	
	public List<String> hae_valittu_vaihealue(){
		List<String> vaiheet = new Vector<String>();
		vaiheet.add("vaihe1");
		vaiheet.add("vaihe2");
		vaiheet.add("vaihe3");
		vaiheet.add("vaihe4");  
		return vaiheet;
	}
	
	public List<Tietokantaolio> hae_vaiheen_ovet(String vaihe){
		List<Tietokantaolio> vaiheen_ovet = new Vector<Tietokantaolio>();
		for(Tietokantaolio ovi: this.getSarjoitetut_ovet()){
			if(ovi.getDokumentin_kentat().get("tuotannon_vaihe").getStringValue().equals(vaihe)){
				vaiheen_ovet.add(ovi);
			}
		}
		return vaiheen_ovet;
	}

	public HashMap<String, HashMap<String, Double>> muodosta_kuvaaja(){
		HashMap<String, HashMap<String, Double>> kuvaajat = new HashMap<String, HashMap<String, Double>>();
		
		for(String vaihe: hae_valittu_vaihealue()){
			HashMap<String, Double> vaiheen_kuvaaja = new HashMap<String, Double>();
			for(String oviluokka: kuvaajassa_naytettavat_oviluokat()){
				vaiheen_kuvaaja.put(oviluokka, 0.0);
			}
			kuvaajat.put(vaihe, vaiheen_kuvaaja);
		}
		
		for(Tietokantaolio ovi: this.getSarjoitetut_ovet()){
			String vaihe = ovi.getDokumentin_kentat().get("tuotannon_vaihe").getStringValue();
			String oviluokka = ovi.getDokumentin_kentat().get("oviluokka").getStringValue().toLowerCase().trim();
			double kpl = ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
			HashMap<String, Double> vaiheen_tiedot = kuvaajat.get(vaihe);
			if(vaiheen_tiedot != null){
				Double vanha_maara = vaiheen_tiedot.get(oviluokka);
				if(vanha_maara == null){
					vanha_maara = 0.0;
				}
				vaiheen_tiedot.put(oviluokka, vanha_maara + kpl);
			}
			log("kuvaajat: " + kuvaajat);
		}
		return kuvaajat;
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
	//FUNKTIOIDEN M컴RITTELY P컴TTYY
	////////////////////////////////

	public Tuotannon_seuranta() {

		//alustetaan viikkolista
		Calendar tanaan = Calendar.getInstance();
		tanaan.add(Calendar.MONTH, -2);
		for(int i = 0; i < 52; ++i){
			int tama_vuosi = tanaan.get(Calendar.YEAR);
			int tama_viikko = tanaan.get(Calendar.WEEK_OF_YEAR);
			String viikko_ja_vuosi = tama_viikko + "/" + tama_vuosi;
			this.getViikkovalinta().add(viikko_ja_vuosi);
			tanaan.add(Calendar.WEEK_OF_YEAR, 1);
		}
		this.setValittu_viikko(this.getViikkovalinta().get(0));
		
		//haetaan sarjoitetut ovet
		this.getSarjoitetut_ovet().clear();
		List<Tietokantaolio> tilaukset = TietokantaKasittelyCustom.hae_kaikki_tilaukset();
		List<Tietokantaolio> sarjoitetut_ovet = Apufunktiot.tayta_sarjoitetut_ovet(tilaukset);
		this.setSarjoitetut_ovet(sarjoitetut_ovet);
	}

	public void log(String msg){
//		System.out.println(this.getClass().getName() + ": " + msg);
	}
	
}
