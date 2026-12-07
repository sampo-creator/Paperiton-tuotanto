package fi.sentatel.notesorm;

import java.util.HashMap;
import java.util.List;
import java.util.Vector;
import java.util.Date;

public abstract class Tietokantaolio {
	
	/////////////////////////////
	//MUUTTUJIEN M‰‰RITTELY ALKAA
	/////////////////////////////
	
	private Date lastModified;
	private Date created;
	
	public Date getCreated() {
		return created;
	}

	public void setCreated(Date created) {
		this.created = created;
	}

	public Date getLastModified() {
		return lastModified;
	}

	public void setLastModified(Date lastModified) {
		this.lastModified = lastModified;
	}

	List<String> ryhmat_joilla_poisto_oikeus;
	

	public List<String> getRyhmat_joilla_poisto_oikeus() {
		if(ryhmat_joilla_poisto_oikeus == null){
			ryhmat_joilla_poisto_oikeus = new Vector<String>();
		}
		return ryhmat_joilla_poisto_oikeus;
	}

	public void setRyhmat_joilla_poisto_oikeus(List<String> ryhmat_joilla_poisto_oikeus) {
		this.ryhmat_joilla_poisto_oikeus = ryhmat_joilla_poisto_oikeus;
	}

	//vapaa_tietosisaltomap_oliolista- rakenteeseen voi tallentaa tekstiavaimella oliolistoja
	private HashMap<String, List<Tietokantaolio>> vapaa_tietosisaltomap_oliolista;
	
	public HashMap<String, List<Tietokantaolio>> getVapaa_tietosisaltomap_oliolista() {
		if(vapaa_tietosisaltomap_oliolista == null){
			vapaa_tietosisaltomap_oliolista = new HashMap<String, List<Tietokantaolio>>();
		}
		return vapaa_tietosisaltomap_oliolista;
	}

	public void setVapaa_tietosisaltomap_oliolista(
			HashMap<String, List<Tietokantaolio>> vapaa_tietosisaltomap_oliolista) {
		this.vapaa_tietosisaltomap_oliolista = vapaa_tietosisaltomap_oliolista;
	}

	//uusi_sisalto on rakenne, jossa s‰ilytet‰‰n yht‰ uutta tietokantaoliota
	//jokaista oliotyyppi‰ kohden. T‰m‰ rakenne on luotu sen vuoksi, ett‰ 
	//k‰ytt‰liittym‰ss‰ on helpompi k‰sitell‰ ja luoda uusia olioita vanhaan rakenteeseen

	private HashMap<Interface_ENUMS, Tietokantaolio> uusi_sisalto;

	public HashMap<Interface_ENUMS, Tietokantaolio> getUusi_sisalto() {
		if(uusi_sisalto == null){
			uusi_sisalto = new HashMap<Interface_ENUMS, Tietokantaolio>();
		}
		return uusi_sisalto;
	}

	public void setUusi_sisalto(
			HashMap<Interface_ENUMS, Tietokantaolio> uusi_sisalto) {
		this.uusi_sisalto = uusi_sisalto;
	}
	
	//dokumenttiin_kuulumattomat_kentat- rakenteesta l‰ytyv‰t kaikki sellaiset kent‰t, 
	//joita ei ole tallenneta. Hakusanana on kent‰n nimi. Jos esimerkiksi kent‰ss‰ oleva
	//tieto on koodina, voidaan dokumenttiin_kuulumattomat_kentat- rakenteessa s‰ilytt‰‰
	//selkokielinen tieto
	private HashMap<String, Dokumentin_kentta> dokumenttiin_kuulumattomat_kentat;

	public HashMap<String, Dokumentin_kentta> getDokumenttiin_kuulumattomat_kentat() {
		if(dokumenttiin_kuulumattomat_kentat == null){
			dokumenttiin_kuulumattomat_kentat = new HashMap<String, Dokumentin_kentta>();
		}
		return dokumenttiin_kuulumattomat_kentat;
	}

	public void setDokumenttiin_kuulumattomat_kentat(HashMap<String, Dokumentin_kentta> dokumenttiin_kuulumattomat_kentat) {
		this.dokumenttiin_kuulumattomat_kentat = dokumenttiin_kuulumattomat_kentat;
	}

	//Olion tietokantaluokka
	private Interface_ENUMS oliotyyppi;
	
	public Interface_ENUMS getOliotyyppi() {
		return oliotyyppi;
	}

	public void setOliotyyppi(Interface_ENUMS oliotyyppi) {
		this.oliotyyppi = oliotyyppi;
	}

	//Sovellus, johon olion edustama dokumentti kuuluu
	private String sovellus;
	
	public String getSovellus() {
		if(sovellus == null){
			sovellus = "";
		}
		return sovellus;
	}

	public void setSovellus(String sovellus) {
		this.sovellus = sovellus;
	}

	//form on olion edustaman Notes dokumentin form
	private String form;

	public String getForm() {
		if(form == null){
			form = "";
		}
		return form;
	}

	public void setForm(String form) {
		this.form = form;
	}
	
	//UNID on olion edustaman Notes-dokumentin universalID
	private String UNID;

	public String getUNID() {
		if(UNID == null){
			UNID = "";
		}
		return UNID;
	}

	public void setUNID(String unid) {
		UNID = unid;
	}
	
	//Sen Notes- dokumentin kent‰n NIMI, mihin dokumentin ID tallennetaan
	private String formID_kentta;

	public String getFormID_kentta() {
		if(formID_kentta == null){
			formID_kentta = "";
		}
		return formID_kentta;
	}

	public void setFormID_kentta(String formID_kentta) {
		this.formID_kentta = formID_kentta;
	}

	//Sen Notes- dokumentin kent‰n ARVO, mihin dokumentin ID tallennetaan
	private String formID;

	public String getFormID() {
		if(formID == null){
			formID = "";
		}
		return formID;
	}

	public void setFormID(String formID) {
		this.formID = formID;
	}
	
	//dokumentin-kentat- rakenteesta l‰ytyv‰t kaikki dokumentin kent‰t. Hakusanana
	//on kent‰n nimi.
	private HashMap<String, Dokumentin_kentta> dokumentin_kentat;

	public HashMap<String, Dokumentin_kentta> getDokumentin_kentat() {
		if(dokumentin_kentat == null){
			dokumentin_kentat = new HashMap<String, Dokumentin_kentta>();
		}
		return dokumentin_kentat;
	}

	public void setDokumentin_kentat(HashMap<String, Dokumentin_kentta> dokumentin_kentat) {
		this.dokumentin_kentat = dokumentin_kentat;
	}
	
	//sisalto- rakenteessa on tallessa mahdolliset oliolle alisteiset oliot.
	//Alisteisella oliolla tarkoitetaan sellaista oliota, jonka tiedoilla ei ole
	//merkityst‰ ilman is‰nt‰oliota. Esimerkiksi "projektin liite" oliolle ei tee
	//mit‰‰n, mik‰li "projekti" oliota ei ole. T‰ll‰in "projektin liite" on
	//"projekti"- oliolle alisteinen
	private HashMap<Interface_ENUMS, List<Tietokantaolio>> sisalto;

	public HashMap<Interface_ENUMS, List<Tietokantaolio>> getSisalto() {
		if(sisalto == null){
			sisalto = new HashMap<Interface_ENUMS, List<Tietokantaolio>>();
		}
		return sisalto;
	}

	public void setSisalto(
			HashMap<Interface_ENUMS, List<Tietokantaolio>> sisalto) {
		this.sisalto = sisalto;
	}
	
	//erillinen map-rakenne mahdollisia asetuksia varten
	private HashMap<String, List<Tietokantaolio>> asetus_sisalto;

	public HashMap<String, List<Tietokantaolio>> getAsetus_sisalto() {
		if(asetus_sisalto == null){
			asetus_sisalto = new HashMap<String, List<Tietokantaolio>>();
		}
		return asetus_sisalto;
	}

	public void setAsetus_sisalto(
			HashMap<String, List<Tietokantaolio>> asetus_sisalto) {
		this.asetus_sisalto = asetus_sisalto;
	}
	
	///////////////////////////////
	//MUUTTUJIEN M‰‰RITTELY P‰‰TTYY
	///////////////////////////////

	//////////////////////////////////////////
	//ABSTRAKTIEN FUNKTIOIDEN M‰‰RITTELY ALKAA
	//////////////////////////////////////////
	
	//Jokaisella oliolla pit‰‰ olla funktio, joka palauttaa listan Notes- dokumentin 
	//tekstikentist‰
	public abstract List<String> getFormin_kentat_STRING();
	
	//Jokaisella oliolla pit‰‰ olla funktio, joka palauttaa listan Notes- dokumentin 
	//numerokentist‰
	public abstract List<String> getFormin_kentat_DOUBLE();
	
	//Jokaisella oliolla pit‰‰ olla funktio, joka palauttaa listan Notes- dokumentin 
	//p‰iv‰m‰‰r‰kentist‰
	public abstract List<String> getFormin_kentat_DATE();
	
	//Jokaisella oliolla pit‰‰ olla funktio, joka palauttaa listan Notes- dokumentin 
	//listakentist‰
	public abstract List<String> getFormin_kentat_LIST();
	
	//Jokaisella oliolla pit‰‰ olla funktio, joka palauttaa listan oliolle alisteisista
	//muista olioista
	public abstract List<Interface_ENUMS> getSisaltotyypit();
	
	//Jokaisella oliolla pit‰‰ olla funktio, joka t‰ytt‰‰ olion ja sille alisteisien olioden
	//tiedot
	public abstract void tayta_kaikki_tiedot();
	
	public void tayta_kaikki_tiedot(Object tietokanta){
		
	}

	////////////////////////////////////////////
	//ABSTRAKTIEN FUNKTIOIDEN M‰‰RITTELY P‰‰TTYY
	////////////////////////////////////////////

	//////////////////////////////////////////
	//TAVALLISTEN FUNKTIOIDEN M‰‰RITTELY ALKAA
	//////////////////////////////////////////

	//luodaan uusi tietokantaolio
//	public void uusi_tietokantaolio(Interface_ENUMS oliotyyppi){
//		try{
//			//kopioidaan sy‰tetyt kentt‰tiedot uuteen toimituer‰‰n
//			Tietokantaolio uusi_tietokantaolio = Tietokantaoliovalinta.tietokantaoliovalinta(oliotyyppi, "");
//			TietokantaKasittelyHelper.kopioi_kentat_kohteeseen(this.getUusi_sisalto().get(oliotyyppi), uusi_tietokantaolio);
//
//			//lis‰t‰‰n uusi tietokantaolio vanhojen joukkoon
//			this.getSisalto().get(oliotyyppi).add(uusi_tietokantaolio);
//
//			//tyhjennet‰‰n uuden_tietokantaolion kenttatiedot
//			for(String kenttanimi: this.getUusi_sisalto().get(oliotyyppi).getDokumentin_kentat().keySet()){
//				Dokumentin_kentta kentta = this.getUusi_sisalto().get(oliotyyppi).getDokumentin_kentat().get(kenttanimi);
//				kentta.clearData();
//			}
//		}
//		catch(Exception e){
//			e.printStackTrace();
//		}
//	}

	//tallennetaan kaikki tiedot rekursiivisesti niin, ett‰ my‰s kaikki
	//alisteisten olioden tiedot tallennetaan
	public void tallenna_kaikki_tiedot(){
		try{
			TietokantaKasittely.tallenna_dokumentti(this);
			for(Interface_ENUMS oliotyyppi: this.getSisalto().keySet()){
				for(Tietokantaolio tietokantaolio: this.getSisalto().get(oliotyyppi)){
					tietokantaolio.getDokumentin_kentat().get(this.getFormID_kentta()).setStringValue(this.getFormID());
					tietokantaolio.tallenna_kaikki_tiedot();
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}
	
	public void poista_kaikki_tiedot(){

		//SELVITETƒƒN ENSIN ONKO POISTO-OIKEUTTA, MIKƒLI ON NIIN POISTETAAN DOKUMENTTI
		boolean poisto_sallittu = false;
		if(this.getRyhmat_joilla_poisto_oikeus().size() == 0){
			//JOS POISTO-OIKEUDELLISIA RYHMIƒ EI OLE NIMETTY, KAIKILLA ON POISTO-OIKEUS
			poisto_sallittu = true;
		}
		else{
			List<String> kayttajan_ryhmat = TietokantaKasittely.hae_kaytto_oikeustasot(this.getSovellus());
			for(String ryhma: kayttajan_ryhmat){
				if(this.getRyhmat_joilla_poisto_oikeus().contains(ryhma)){
					poisto_sallittu = true;
					break;
				}
			}
		}
		if(poisto_sallittu){
			log("k‰yd‰‰n l‰pi " + this.getUNID() + " poistoa varten");
			int sisaltokategorioita = this.getSisaltotyypit().size();
			while(sisaltokategorioita > 0){
				Interface_ENUMS oliotyyppi = this.getSisaltotyypit().get(sisaltokategorioita - 1);
				log("oliotyyppi: " + oliotyyppi.toString());
				for(Tietokantaolio tietokantaolio: this.getSisalto().get(oliotyyppi)){
					tietokantaolio.poista_kaikki_tiedot();
				}
				--sisaltokategorioita;
			}
			log("poistetaan doc " + this.getUNID());
			TietokantaKasittely.poista_dokumentti(this);
		}
	}

	////////////////////////////////////////////
	//TAVALLISTEN FUNKTIOIDEN M‰‰RITTELY P‰‰TTYY
	////////////////////////////////////////////
	
	//tietokantaolion rakentaja alustaa "dokumentin_kentat"- rakenteen sek‰ "sisalto"- rakenteen
	public Tietokantaolio() {
		//alustetaan "dokumentin_kentat"- rakenne
		for(String kenttanimi: this.getFormin_kentat_STRING()){
			this.getDokumentin_kentat().put(kenttanimi, new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING));		
		}
		for(String kenttanimi: this.getFormin_kentat_DOUBLE()){
			this.getDokumentin_kentat().put(kenttanimi, new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.DOUBLE));		
		}
		for(String kenttanimi: this.getFormin_kentat_DATE()){
			this.getDokumentin_kentat().put(kenttanimi, new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.DATE));		
		}
		for(String kenttanimi: this.getFormin_kentat_LIST()){
			this.getDokumentin_kentat().put(kenttanimi, new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.LIST));		
		}
		
		//alustetaan "sisalto"- ja "uusi_sisalto"- rakenne
//		System.out.println("sis‰ltˆtyypit: " + this.getClass() + " : " + this.getSisaltotyypit());
		for(Interface_ENUMS oliotyyppi: this.getSisaltotyypit()){
			this.getSisalto().put(oliotyyppi, new Vector<Tietokantaolio>());
		}
	}

	//enum dokumentin kentt‰tyypeist‰
	public enum DOKUMENTIN_KENTTATYYPPI{
		UNDEFINED("Undefined"),
		STRING("String"),
		DOUBLE("Double"),
		LIST("List"),
		DATE("Date"),
		ENUMEROINTI("Enumerointi");
		
		private final String text;

	    private DOKUMENTIN_KENTTATYYPPI(final String text) {
	        this.text = text;
	    }

	    @Override
	    public String toString() {
	        return text;
	    }
	}

	//lokikirjoitusfunktio
	public void log(String msg){
//		System.out.println(/*this.getClass().getName() + */": " + msg);
	}
}
