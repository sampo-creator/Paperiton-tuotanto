package fi.edux;

import java.io.Serializable;

public class Tuotetiedot implements Serializable {
	private static final long serialVersionUID = 1L;
	private String id;
	private String leveys;
	private String korkeus;
	private String rakenne;
	private String vari;
	private String malli;
	private double kpl;
	private String merkki;
	private String tilausnumero;

	private String rakenneid;
	private String oviluokka;
	private String ovityyppi;
	private String pariovitieto;
	private String tuotantopolkuid;
	
	public String getTuotantopolkuid() {
		return tuotantopolkuid;
	}

	public void setTuotantopolkuid(String tuotantopolkuid) {
		this.tuotantopolkuid = tuotantopolkuid;
	}

	public String getPariovitieto() {
		if(pariovitieto == null){
			pariovitieto = "";
		}
		return pariovitieto;
	}

	public void setPariovitieto(String pariovitieto) {
		this.pariovitieto = pariovitieto;
	}

	public String getRakenneid() {
		if(rakenneid == null){
			rakenneid = "";
		}
		return rakenneid;
	}

	public void setRakenneid(String rakenneid) {
		this.rakenneid = rakenneid;
	}

	public String getOviluokka() {
		if(oviluokka == null){
			oviluokka = "";
		}
		return oviluokka;
	}

	public void setOviluokka(String oviluokka) {
		this.oviluokka = oviluokka;
	}

	public String getOvityyppi() {
		if(ovityyppi == null){
			ovityyppi = "";
		}
		return ovityyppi;
	}

	public void setOvityyppi(String ovityyppi) {
		this.ovityyppi = ovityyppi;
	}

	public Tuotetiedot() {
		// TODO Auto-generated constructor stub
	}

	public String getLeveys() {
		if (leveys==null){
			leveys="";
		}
		return leveys;
	}

	public void setLeveys(String leveys) {
		this.leveys = leveys;
	}

	public String getKorkeus() {
		if (korkeus==null){
			korkeus="";
		}
		return korkeus;
	}

	public void setKorkeus(String korkeus) {
		this.korkeus = korkeus;
	}

	public String getRakenne() {
		if(rakenne==null){
			rakenne="";
		}
		return rakenne;
	}

	public void setRakenne(String rakenne) {
		this.rakenne = rakenne;
	}

	public String getVari() {
		if(vari==null){
			vari="";
		}
		return vari;
	}

	public void setVari(String vari) {
		this.vari = vari;
	}
	
	public boolean onValkoinen_hdf_ovi(String oviluokka, String ovityyppi){
		if(this.getVari().toLowerCase().contains("valkoinen")){
			if("Ulko-ovi".equals(oviluokka) || "hdf-pintaiset".equals(ovityyppi.toLowerCase()) || "Viennin ovet".equals(oviluokka)){
				return true;
			}
		}
		return false;
	}

	public String getMalli() {
		if (malli==null){
			malli="";
		}
		return malli;
	}

	public void setMalli(String malli) {
		this.malli = malli;
	}

	public String getId() {
		if (id==null){
			id="";
		}
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public double getKpl() {
		return kpl;
	}

	public void setKpl(double kpl) {
		this.kpl = kpl;
	}

	public String getMerkki() {
		if (merkki==null){
			merkki="";
		}
		return merkki;
	}

	public void setMerkki(String merkki) {
		this.merkki = merkki;
	}

	public String getTilausnumero() {
		if (tilausnumero==null){
			tilausnumero="";
		}
		return tilausnumero;
	}

	public void setTilausnumero(String tilausnumero) {
		this.tilausnumero = tilausnumero;
	}

}
