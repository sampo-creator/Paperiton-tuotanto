package fi.edux;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Vector;

public class Kuittaus implements Serializable{
	private static final long serialVersionUID = 1L;

	
	private String kuittaaja;
	private Date aika;
	private String aika_string;
	private Date vahvistusaika;
	private String vahvistusaika_string;
	private String tuotantostep;
	private String kone;
	private String vuoro;

	private String tilausnumero;
	private String ovirivi;
	private String tilaussarja;
	private String reklamaatio;
	private String kpl;
	private String tyopisteid;
	private List<String> keskeytykset;
	
	public String getTyopisteid() {
		return tyopisteid;
	}

	public void setTyopisteid(String tyopisteid) {
		this.tyopisteid = tyopisteid;
	}

	public List<String> getKeskeytykset() {
		if(keskeytykset == null){
			keskeytykset = new Vector<String>();
		}
		return keskeytykset;
	}

	public void setKeskeytykset(List<String> keskeytykset) {
		this.keskeytykset = keskeytykset;
	}

	public Date getVahvistusaika() {
		return vahvistusaika;
	}

	public void setVahvistusaika(Date vahvistusaika) {
		this.vahvistusaika = vahvistusaika;
	}

	public String getVahvistusaika_string() {
		return vahvistusaika_string;
	}

	public void setVahvistusaika_string(String vahvistusaika_string) {
		this.vahvistusaika_string = vahvistusaika_string;
	}

	public String getKpl() {
		return kpl;
	}

	public void setKpl(String kpl) {
		this.kpl = kpl;
	}

	public String getReklamaatio() {
		return reklamaatio;
	}

	public void setReklamaatio(String reklamaatio) {
		this.reklamaatio = reklamaatio;
	}

	public String getTilausnumero() {
		return tilausnumero;
	}

	public void setTilausnumero(String tilausnumero) {
		this.tilausnumero = tilausnumero;
	}

	public String getOvirivi() {
		return ovirivi;
	}

	public void setOvirivi(String ovirivi) {
		this.ovirivi = ovirivi;
	}

	public String getTilaussarja() {
		return tilaussarja;
	}

	public void setTilaussarja(String tilaussarja) {
		this.tilaussarja = tilaussarja;
	}

	public String getVuoro() {
		return vuoro;
	}

	public void setVuoro(String vuoro) {
		this.vuoro = vuoro;
	}

	public String getTuotantostep() {
		return tuotantostep;
	}

	public void setTuotantostep(String tuotantostep) {
		this.tuotantostep = tuotantostep;
	}

	public String getKone() {
		return kone;
	}

	public void setKone(String kone) {
		this.kone = kone;
	}

	public Date getAika() {
		return aika;
	}

	public void setAika(Date aika) {
		this.aika = aika;
	}

	public String getKuittaaja() {
		return kuittaaja;
	}

	public void setKuittaaja(String kuittaaja) {
		this.kuittaaja = kuittaaja;
	}

	public String getAika_string() {
		return aika_string;
	}

	public void setAika_string(String aika_string) {
		this.aika_string = aika_string;
	}
}
