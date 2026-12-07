package fi.edux;

import java.io.Serializable;
import java.util.Date;

public class Kommentti implements Serializable{
	private static final long serialVersionUID = 1L;

	private String syy;
	private String kuittaaja;
	private String aika_string;
	private String vuoro;
	private Date aika;

	private String tilausnumero;
	private String ovirivi;
	private String tilaussarja;
	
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

	public void setSyy(String syy) {
		this.syy = syy;
	}

	public String getSyy() {
		return syy;
	}
}
