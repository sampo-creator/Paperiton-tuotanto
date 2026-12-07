package fi.edux;

import java.util.Calendar;

import lotus.domino.Document;

public class Materiaalitieto {

	private double pituus;
	private double leveys;
	private double paksuus;
	private String materiaali;
	private String tyyppi;
	private String vuosi;
	private String viikko;
	private double valmiina;
	private double valmiina_maanantai;
	private double valmiina_tiistai;
	private double valmiina_keskiviikko;
	private double valmiina_torstai;
	private double valmiina_perjantai;
	private double valmiina_lauantai;
	private double valmiina_sunnuntai;
	private String unid;
	private String luokka;
	
	public String getLuokka() {
		return luokka;
	}
	public void setLuokka(String luokka) {
		this.luokka = luokka;
	}
	public double getValmiina() {
		return valmiina;
	}
	public void setValmiina(double valmiina) {
		this.valmiina = valmiina;
	}
	public String getTyyppi() {
		return tyyppi;
	}
	public void setTyyppi(String tyyppi) {
		this.tyyppi = tyyppi;
	}
	public String getVuosi() {
		return vuosi;
	}
	public void setVuosi(String vuosi) {
		this.vuosi = vuosi;
	}
	public String getViikko() {
		return viikko;
	}
	public void setViikko(String viikko) {
		this.viikko = viikko;
	}
	public double getValmiina_maanantai() {
		return valmiina_maanantai;
	}
	public void setValmiina_maanantai(double valmiina_maanantai) {
		this.valmiina_maanantai = valmiina_maanantai;
	}
	public double getValmiina_tiistai() {
		return valmiina_tiistai;
	}
	public void setValmiina_tiistai(double valmiina_tiistai) {
		this.valmiina_tiistai = valmiina_tiistai;
	}
	public double getValmiina_keskiviikko() {
		return valmiina_keskiviikko;
	}
	public void setValmiina_keskiviikko(double valmiina_keskiviikko) {
		this.valmiina_keskiviikko = valmiina_keskiviikko;
	}
	public double getValmiina_torstai() {
		return valmiina_torstai;
	}
	public void setValmiina_torstai(double valmiina_torstai) {
		this.valmiina_torstai = valmiina_torstai;
	}
	public double getValmiina_perjantai() {
		return valmiina_perjantai;
	}
	public void setValmiina_perjantai(double valmiina_perjantai) {
		this.valmiina_perjantai = valmiina_perjantai;
	}
	public double getValmiina_lauantai() {
		return valmiina_lauantai;
	}
	public void setValmiina_lauantai(double valmiina_lauantai) {
		this.valmiina_lauantai = valmiina_lauantai;
	}
	public double getValmiina_sunnuntai() {
		return valmiina_sunnuntai;
	}
	public void setValmiina_sunnuntai(double valmiina_sunnuntai) {
		this.valmiina_sunnuntai = valmiina_sunnuntai;
	}
	public String getUnid() {
		return unid;
	}
	public void setUnid(String unid) {
		this.unid = unid;
	}
	public double getPaksuus() {
		return paksuus;
	}
	public void setPaksuus(double paksuus) {
		this.paksuus = paksuus;
	}
	public double getPituus() {
		return pituus;
	}
	public void setPituus(double pituus) {
		this.pituus = pituus;
	}
	public double getLeveys() {
		return leveys;
	}
	public void setLeveys(double leveys) {
		this.leveys = leveys;
	}
	public String getMateriaali() {
		return materiaali;
	}
	public void setMateriaali(String materiaali) {
		this.materiaali = materiaali;
	}

	public String koko(){
		return (int) paksuus + "x" + (int) leveys;
	}
	public String viikkojavuosi(){
		return this.getViikko() + "-" + this.getVuosi();
	}
	
	public Materiaalitieto() {
		super();
		// TODO Auto-generated constructor stub
	}

	public void paivita(){
		try{
			Calendar cal = Calendar.getInstance();
			Document doc = new Basics().getDatabase().getDocumentByUNID(this.getUnid());
			if(doc != null){
				double valmiina_jo = doc.getItemValueDouble("valmiina");
				double muutos = this.getValmiina() - valmiina_jo;
				doc.replaceItemValue("valmiina", this.getValmiina());
				String muutoskentta = "valmiina_maanantai";
				if(Calendar.TUESDAY == cal.get(Calendar.DAY_OF_WEEK)){
					muutoskentta  = "valmiina_tiistai";
				}
				if(Calendar.WEDNESDAY == cal.get(Calendar.DAY_OF_WEEK)){
					muutoskentta  = "valmiina_keskiviikko";
				}
				if(Calendar.THURSDAY == cal.get(Calendar.DAY_OF_WEEK)){
					muutoskentta  = "valmiina_torstai";
				}
				if(Calendar.FRIDAY == cal.get(Calendar.DAY_OF_WEEK)){
					muutoskentta  = "valmiina_perjantai";
				}
				if(Calendar.SATURDAY == cal.get(Calendar.DAY_OF_WEEK)){
					muutoskentta  = "valmiina_lauantai";
				}
				if(Calendar.SUNDAY == cal.get(Calendar.DAY_OF_WEEK)){
					muutoskentta  = "valmiina_sunnuntai";
				}
				double valmiina_tanaan = doc.getItemValueDouble(muutoskentta);
				valmiina_tanaan = valmiina_tanaan + muutos;
				doc.replaceItemValue(muutoskentta, valmiina_tanaan);
				doc.save();
				doc.recycle();
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}
	public void paivita2(){
		try{
			Document doc = new Basics().getDatabase().getDocumentByUNID(this.getUnid());
			if(doc != null){
				doc.replaceItemValue("valmiina_maanantai", this.getValmiina_maanantai());
				doc.replaceItemValue("valmiina_tiistai", this.getValmiina_tiistai());
				doc.replaceItemValue("valmiina_keskiviikko", this.getValmiina_keskiviikko());
				doc.replaceItemValue("valmiina_torstai", this.getValmiina_torstai());
				doc.replaceItemValue("valmiina_perjantai", this.getValmiina_perjantai());
				doc.replaceItemValue("valmiina_lauantai", this.getValmiina_lauantai());
				doc.replaceItemValue("valmiina_sunnuntai", this.getValmiina_sunnuntai());
				doc.save();
				doc.recycle();
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}
}
