package fi.edux;

import java.io.Serializable;
import java.util.Vector;

public class Tuotantostep implements Serializable {
	private static final long serialVersionUID = 1L;
	private double prosentti;
	private String otsikko;
	private double jarjestys;
	private String id;
	private String tyopisteid;
	private boolean kuittausvaihe;
	private Vector<String> kuittausmerkit;
	String tuotantopolkuid;

	public String getTuotantopolkuid() {
		return tuotantopolkuid;
	}
	public void setTuotantopolkuid(String tuotantopolkuid) {
		this.tuotantopolkuid = tuotantopolkuid;
	}
	
	public Tuotantostep() {
		// TODO Auto-generated constructor stub
	}

	public double getProsentti() {
		return prosentti;
	}

	public void setProsentti(double prosentti) {
		this.prosentti = prosentti;
	}

	public String getOtsikko() {
		if (otsikko==null) {
			otsikko="";
		}
		return otsikko;
	}

	public void setOtsikko(String otsikko) {
		this.otsikko = otsikko;
	}

	public double getJarjestys() {
		return jarjestys;
	}

	public void setJarjestys(double jarjestys) {
		this.jarjestys = jarjestys;
	}

	public String getId() {
		if (id==null) {
			id="";
		}
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getTyopisteid() {
		if (tyopisteid==null) {
			tyopisteid="";
		}
		return tyopisteid;
	}

	public void setTyopisteid(String tyopisteid) {
		this.tyopisteid = tyopisteid;
	}

	public boolean isKuittausvaihe() {
		return kuittausvaihe;
	}

	public void setKuittausvaihe(boolean kuittausvaihe) {
		this.kuittausvaihe = kuittausvaihe;
	}
	
	public boolean naytaMerkkikuittaus() {
		return (!getKuittausmerkit().isEmpty());
	}
	public Vector<String> getKuittausmerkit() {
		if (kuittausmerkit==null){
			kuittausmerkit=new Vector<String>();
		}
		return kuittausmerkit;
	}

	public void setKuittausmerkit(Vector<String> kuittausmerkit) {
		this.kuittausmerkit = kuittausmerkit;
	}
	
	
}
