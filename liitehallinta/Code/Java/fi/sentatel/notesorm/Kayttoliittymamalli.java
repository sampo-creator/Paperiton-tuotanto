package fi.sentatel.notesorm;

import java.io.Serializable;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import fi.sentatel.notesorm.Tietokantaolio;

//Tämä luokka edustaa yhtä web-sivua. Kaikkien sivulle kuuluvien käyttöliittymäoperaatioiden
//tulisi löytyä tästä luokasta

public abstract class Kayttoliittymamalli extends Tietokantaolio implements Serializable{
	private static final long serialVersionUID = 1L;

	private HashMap<String, List<String>> valintalistat;
	private HashMap<String, HashMap<String, Tietokantaolio>> mapit_tietokantaolio;

	public HashMap<String, List<String>> getValintalistat() {
		if(valintalistat == null){
			valintalistat = new HashMap<String, List<String>>();
		}
		return valintalistat;
	}

	public void setValintalistat(HashMap<String, List<String>> valintalistat) {
		this.valintalistat = valintalistat;
	}

	public HashMap<String, HashMap<String, Tietokantaolio>> getMapit_tietokantaolio() {
		if(mapit_tietokantaolio == null){
			mapit_tietokantaolio = new HashMap<String, HashMap<String, Tietokantaolio>>();
		}
		return mapit_tietokantaolio;
	}

	public void setMapit(
			HashMap<String, HashMap<String, Tietokantaolio>> mapit_tietokantaolio) {
		this.mapit_tietokantaolio = mapit_tietokantaolio;
	}

	///////////////////////////////////////////
	//ABSTRAKTIEN FUNKTIOIDEN TOTEUTUKSET ALKAA
	///////////////////////////////////////////

	@Override
	public List<Interface_ENUMS> getSisaltotyypit() {
		List<Interface_ENUMS> tietokantaluokat = new Vector<Interface_ENUMS>();
		return tietokantaluokat;
	}

	@Override
	public void tayta_kaikki_tiedot() {
	}
	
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
		);
	}

	/////////////////////////////////////////////
	//ABSTRAKTIEN FUNKTIOIDEN TOTEUTUKSET PÄÄTTYY
	/////////////////////////////////////////////

	//lokikirjoitusfunktio
	public void log(String msg){
//		System.out.println(this.getClass().getName() + ": " + msg);
	}
	
}
