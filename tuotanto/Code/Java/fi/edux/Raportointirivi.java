package fi.edux;

import java.io.Serializable;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Vector;
import java.util.Map.Entry;

public class Raportointirivi implements Serializable{
	private static final long serialVersionUID = 1L;

	String tyopisteid;
	String tyopisteen_nimi;
	double kuitattu;
	double tavoite;
	double rastissa;
	List<Tyoinfo> tyot;
	
	public double getRastissa() {
		return rastissa;
	}
	public void setRastissa(double rastissa) {
		this.rastissa = rastissa;
	}
	public List<Tyoinfo> getTyot() {
		if(tyot == null){
			tyot = new Vector<Tyoinfo>();
		}
		return tyot;
	}
	public void setTyot(List<Tyoinfo> tyot) {
		this.tyot = tyot;
	}
	public String getTyopisteid() {
		return tyopisteid;
	}
	public void setTyopisteid(String tyopisteid) {
		this.tyopisteid = tyopisteid;
	}
	public String getTyopisteen_nimi() {
		return tyopisteen_nimi;
	}
	public void setTyopisteen_nimi(String tyopisteen_nimi) {
		this.tyopisteen_nimi = tyopisteen_nimi;
	}
	public double getKuitattu() {
		return kuitattu;
	}
	public void setKuitattu(double kuitattu) {
		this.kuitattu = kuitattu;
	}
	public double getTavoite() {
		return tavoite;
	}
	public void setTavoite(double tavoite) {
		this.tavoite = tavoite;
	}
	

	public String getTooltip() {
		DecimalFormatSymbols otherSymbols = new DecimalFormatSymbols(Locale.GERMAN);
		otherSymbols.setDecimalSeparator(',');
		otherSymbols.setGroupingSeparator('.'); 
		NumberFormat fm = new DecimalFormat("#0.00",otherSymbols); 
		fm.setRoundingMode(RoundingMode.HALF_UP);
		String ret ="<h5>" + this.getTyopisteen_nimi() +"  <br/> " + fm.format(getKuitattu())/* + " / "+fm.format(getTavoite())*/ +"</h5>";
		ret +="<ul>";
		ret +="</ul>";
		return ret;
	}
	
	public Raportointirivi() {
		super();
		// TODO Auto-generated constructor stub
	}
	
	public Raportointirivi yhdista(Raportointirivi rr) {
		if(rr != null){
			this.setKuitattu(this.getKuitattu()+rr.getKuitattu());
			this.setRastissa(rr.getRastissa());
			this.setTavoite(this.getTavoite()+rr.getTavoite());
			this.setTyopisteen_nimi(rr.getTyopisteen_nimi());
			this.setTyopisteid(rr.getTyopisteid());
		}
		return this;
	}
	
}
