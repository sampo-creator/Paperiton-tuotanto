package fi.edux;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.util.Calendar;
import java.util.Date;

public class Lokirivi implements Serializable{
	private static final long serialVersionUID = 1L;

	private String oviid;
	private String ovitunniste;
	private String tilaussarjaid;
	private String tilaussarjan_nimi;
	private String aika_string;
	private int kpl;
	private int rivi;
	private Date aika;
	private Date suunniteltu_deadline;
	private String merkki;
	private String valmiina;
	private String kone;
	private String tyyppi;
	private String step;
	private String palautettu_date;
	private String palautettu_vaiheesta;
	private String palautuksen_syy;
	private String alkup_lapimenopaiva;

	public String getAlkup_lapimenopaiva() {
		return alkup_lapimenopaiva;
	}
	public void setAlkup_lapimenopaiva(String alkup_lapimenopaiva) {
		this.alkup_lapimenopaiva = alkup_lapimenopaiva;
	}
	public String getPalautettu_date() {
		return palautettu_date;
	}
	public void setPalautettu_date(String palautettu_date) {
		this.palautettu_date = palautettu_date;
	}
	public String getPalautettu_vaiheesta() {
		return palautettu_vaiheesta;
	}
	public void setPalautettu_vaiheesta(String palautettu_vaiheesta) {
		this.palautettu_vaiheesta = palautettu_vaiheesta;
	}
	public String getPalautuksen_syy() {
		return palautuksen_syy;
	}
	public void setPalautuksen_syy(String palautuksen_syy) {
		this.palautuksen_syy = palautuksen_syy;
	}
	public int getRivi() {
		return rivi;
	}
	public void setRivi(int rivi) {
		this.rivi = rivi;
	}
	public String getStep() {
		return step;
	}
	public void setStep(String step) {
		this.step = step;
	}
	public String getTyyppi() {
		return tyyppi;
	}
	public void setTyyppi(String tyyppi) {
		this.tyyppi = tyyppi;
	}
	public String paivia_myohassa(){
		if(this.getAika() != null && this.getSuunniteltu_deadline() != null){
			Calendar c1 = Calendar.getInstance();
			c1.setTime(this.getAika());
			Calendar c2 = Calendar.getInstance();
			c2.setTime(this.getSuunniteltu_deadline());
			
			long erotus = c1.getTimeInMillis() - c2.getTimeInMillis();
			double days = erotus/(1000*60*60*24);
			DecimalFormat df = new DecimalFormat("0.#");
			return df.format(days);
		}
		return "-";
	}
	public Double paivia_myohassa_double(){
		if(this.getAika() != null && this.getSuunniteltu_deadline() != null){
			Calendar c1 = Calendar.getInstance();
			c1.setTime(this.getAika());
			Calendar c2 = Calendar.getInstance();
			c2.setTime(this.getSuunniteltu_deadline());
			
			long erotus = c1.getTimeInMillis() - c2.getTimeInMillis();
			double days = erotus/(1000*60*60*24);
			return days;
		}
		return null;
	}
	
	public Date getSuunniteltu_deadline() {
		return suunniteltu_deadline;
	}
	public void setSuunniteltu_deadline(Date suunniteltu_deadline) {
		this.suunniteltu_deadline = suunniteltu_deadline;
	}
	public String getKone() {
		return kone;
	}
	public void setKone(String kone) {
		this.kone = kone;
	}
	public String getTilaussarjaid() {
		return tilaussarjaid;
	}
	public void setTilaussarjaid(String tilaussarjaid) {
		this.tilaussarjaid = tilaussarjaid;
	}
	public String getTilaussarjan_nimi() {
		return tilaussarjan_nimi;
	}
	public void setTilaussarjan_nimi(String tilaussarjan_nimi) {
		this.tilaussarjan_nimi = tilaussarjan_nimi;
	}
	public String getMerkki() {
		return merkki;
	}
	public void setMerkki(String merkki) {
		this.merkki = merkki;
	}
	public String getValmiina() {
		return valmiina;
	}
	public void setValmiinad(String valmiina) {
		this.valmiina = valmiina;
	}
	public String getAika_string() {
		return aika_string;
	}
	public void setAika_string(String aika_string) {
		this.aika_string = aika_string;
	}
	public String getOviid() {
		return oviid;
	}
	public void setOviid(String oviid) {
		this.oviid = oviid;
	}
	public String getOvitunniste() {
		return ovitunniste;
	}
	public void setOvitunniste(String ovitunniste) {
		this.ovitunniste = ovitunniste;
	}
	public int getKpl() {
		return kpl;
	}
	public void setKpl(int kpl) {
		this.kpl = kpl;
	}
	public Date getAika() {
		return aika;
	}
	public void setAika(Date aika) {
		this.aika = aika;
	}
	
}
