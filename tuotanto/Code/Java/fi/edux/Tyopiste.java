package fi.edux;

import java.io.Serializable;
import java.util.Comparator;
import java.util.List;
import java.util.Vector;


public class Tyopiste implements Serializable {
	private static final long serialVersionUID = 1L;
	private String nimi;
	private String tyopisteid;
	private String ryhma;
	private double pvkapasiteetti;
	private int aikataulu;
	private boolean naytalakanassa;
	private String tyyppi;
	private String kone;
	private int aihiotilanne;

	public int getAihiotilanne() {
		return aihiotilanne;
	}

	public void setAihiotilanne(int aihiotilanne) {
		this.aihiotilanne = aihiotilanne;
	}

	public String getKone() {
		return kone;
	}

	public void setKone(String kone) {
		this.kone = kone;
	}

	public String getTyyppi() {
		return tyyppi;
	}

	public void setTyyppi(String tyyppi) {
		this.tyyppi = tyyppi;
	}

	public Tyopiste() {
		// TODO Auto-generated constructor stub
	}
	
	public Tyopiste kopioi_tyopiste(){
		Tyopiste kone_tp = new Tyopiste();
		kone_tp.setKone(this.getKone());
		kone_tp.setNimi(this.getNimi());
		kone_tp.setRyhma(this.getRyhma());
		kone_tp.setTyopisteid(this.getTyopisteid());
		kone_tp.setTyyppi(this.getTyyppi());
		kone_tp.setAikataulu(this.getAikataulu());
		return kone_tp;
	}
	
	public String getRyhma() {
		return ryhma;
	}

	public void setRyhma(String ryhma) {
		this.ryhma = ryhma;
	}

	public String getNimi() {
		if (nimi==null) {
			nimi="";
		}
		return nimi;
	}
	public boolean onpakkauspiste(){
		if(this.getNimi().toLowerCase().contains("pakkaus")){
			return true;
		}
		return false;
	}
	public boolean onkarmipiste(){
		if(this.getNimi().toLowerCase().contains("karmi")){
			return true;
		}
		return false;
	}
	public boolean onovipiste(){
		if(
				!this.getNimi().toLowerCase().contains("pakkaus")
				&&
				!this.getNimi().toLowerCase().contains("karmi")
				&&
				!this.getNimi().toLowerCase().contains("kynnykset")
				
		){
			return true;
		}
		return false;
	}
	public boolean onkynnyspiste(){
		if(this.getNimi().toLowerCase().contains("kynnykset")){
			return true;
		}
		return false;
	}

	public String getTyopisteid() {
		return tyopisteid;
	}
	public void setTyopisteid(String tyopisteid) {
		this.tyopisteid = tyopisteid;
	}
	public void setNimi(String nimi) {
		this.nimi = nimi;
	}
	public double getPvkapasiteetti() {
		return pvkapasiteetti;
	}
	public void setPvkapasiteetti(double pvkapasiteetti) {
		this.pvkapasiteetti = pvkapasiteetti;
	}
	public int getAikataulu() {
		return aikataulu;
	}
	public void setAikataulu(int aikataulu) {
		this.aikataulu = aikataulu;
	}
	public boolean isNaytalakanassa() {
		return naytalakanassa;
	}
	public void setNaytalakanassa(boolean naytalakanassa) {
		this.naytalakanassa = naytalakanassa;
	}

	public static Comparator<Tyopiste> TYOPISTEVERTAILU = new Comparator<Tyopiste>() {
		public int compare(Tyopiste t1, Tyopiste t2) {

			if (t1.getAikataulu() > t2.getAikataulu()) {
				return 1;
			} 
			if (t1.getAikataulu() < t2.getAikataulu()) {
				return -1;
			} 
			return 0;

		}
	};
}
