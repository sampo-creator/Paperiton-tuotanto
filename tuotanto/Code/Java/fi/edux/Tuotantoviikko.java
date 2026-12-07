package fi.edux;

import java.io.Serializable;

public class Tuotantoviikko implements Serializable {
	private static final long serialVersionUID = 1L;
	
	private double myohassa;
	private double ajoissa;
	private String vko;
	
	
	public String getVko() {
		return vko;
	}
	public void setVko(String vko) {
		this.vko = vko;
	}
	public double getMyohassa() {
		return myohassa;
	}
	public void setMyohassa(double myohassa) {
		this.myohassa = myohassa;
	}
	public double getAjoissa() {
		return ajoissa;
	}
	public void setAjoissa(double ajoissa) {
		this.ajoissa = ajoissa;
	}
	public double toimitusvarmuus(){
		return this.getAjoissa()/(this.getMyohassa()+this.getAjoissa());
	}
	
	
}
