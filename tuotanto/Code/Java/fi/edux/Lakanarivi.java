package fi.edux;

import java.io.Serializable;
import java.util.HashMap;

public class Lakanarivi implements Serializable {
	private static final long serialVersionUID = 1L;
	private String tilaussarja;
	private String tuotantopolkuid;
	private String tuote;
	private double kpl;
	private String kuvaus;
	private HashMap<String,String> tilat;
	private HashMap<String,Boolean> myohassa;
	private boolean tmpnaytapalautus;
	 
	private String oviid;
	private String lajittelusarake;
	private String vko;
	private String tuotantosarjan_nimi;
	private String ovitunniste;
	private HashMap<String,String> pallot;
	private HashMap<String,String> kommentit;
	private HashMap<String,String> lisakommentit;
	
	


	public HashMap<String, String> getPallot() {
		if(pallot == null){
			pallot = new HashMap<String, String>();
		}
		return pallot;
	}


	public void setPallot(HashMap<String, String> pallot) {
		this.pallot = pallot;
	}


	public HashMap<String, String> getKommentit() {
		if(kommentit == null){
			kommentit = new HashMap<String, String>();
		}
		return kommentit;
	}


	public void setKommentit(HashMap<String, String> kommentit) {
		this.kommentit = kommentit;
	}


	public HashMap<String, String> getLisakommentit() {
		if(lisakommentit == null){
			lisakommentit = new HashMap<String, String>();
		}
		return lisakommentit;
	}


	public void setLisakommentit(HashMap<String, String> lisakommentit) {
		this.lisakommentit = lisakommentit;
	}


	public String getTuotantosarjan_nimi() {
		return tuotantosarjan_nimi;
	}


	public void setTuotantosarjan_nimi(String tuotantosarjan_nimi) {
		this.tuotantosarjan_nimi = tuotantosarjan_nimi;
	}


	public String getOvitunniste() {
		return ovitunniste;
	}


	public void setOvitunniste(String ovitunniste) {
		this.ovitunniste = ovitunniste;
	}


	public Lakanarivi() {
		
	}


	public String getTuotantopolkuid() {
		return tuotantopolkuid;
	}


	public void setTuotantopolkuid(String tuotantopolkuid) {
		this.tuotantopolkuid = tuotantopolkuid;
	}


	public boolean isTmpnaytapalautus() {
		return tmpnaytapalautus;
	}

	public void setTmpnaytapalautus(boolean tmpnaytapalautus) {
		this.tmpnaytapalautus = tmpnaytapalautus;
	}
	public String getTilaussarja() {
		if (tilaussarja==null){
			tilaussarja="";
		}
		return tilaussarja;
	}

	public void setTilaussarja(String tilaussarja) {
		this.tilaussarja = tilaussarja;
	}

	public String getTuote() {
		if (tuote==null) {
			tuote="";
		}
		return tuote;
	}

	public void setTuote(String tuote) {
		this.tuote = tuote;
	}

	public HashMap<String, String> getTilat() {
		if (tilat==null){
			tilat=new HashMap<String,String>();
		}
		return tilat;
	}

	public void setTilat(HashMap<String, String> tilat) {
		this.tilat = tilat;
	}

	public String getOviid() {
		if (oviid==null){
			oviid="";
		}
		return oviid;
	}

	public void setOviid(String oviid) {
		this.oviid = oviid;
	}

	public String getLajittelusarake() {
		if(lajittelusarake==null){
			lajittelusarake="";
		}
		return lajittelusarake;
	}

	public void setLajittelusarake(String lajittelusarake) {
		this.lajittelusarake = lajittelusarake;
	}

	public String getVko() {
		if (vko==null){
			vko="";
		}
		return vko;
	}

	public void setVko(String vko) {
		this.vko = vko;
	}

	public HashMap<String, Boolean> getMyohassa() {
		if (myohassa==null){
			myohassa=new HashMap<String,Boolean>();
		}
		return myohassa;
	}

	public void setMyohassa(HashMap<String, Boolean> myohassa) {
		this.myohassa = myohassa;
	}

	public double getKpl() {
		return kpl;
	}

	public void setKpl(double kpl) {
		this.kpl = kpl;
	}

	public String getKuvaus() {
		if (kuvaus==null){
			kuvaus="";
		}
		return kuvaus;
	}

	public void setKuvaus(String kuvaus) {
		this.kuvaus = kuvaus;
	}

}
