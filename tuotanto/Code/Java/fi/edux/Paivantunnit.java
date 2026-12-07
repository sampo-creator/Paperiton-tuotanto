package fi.edux;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Vector;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.Session;
import lotus.domino.View;

public class Paivantunnit implements Serializable{
	private static final long serialVersionUID = 1L;
	
	private String pvm_string;
	private String tyopisteid;
	private double yksikkoaika;
	private double aamuvuoro;
	private double iltavuoro;
	private double yovuoro;
	private double muutunnit;
//	private double kpl;
	private double kpl_hdf;
	private double kpl_poa;
	private double kpl_paneeli;
	private double kpl_muut;
	private double kaksilehtiset;

	public double getYksikkoaika() {
		return yksikkoaika;
	}

	public void setYksikkoaika(double yksikkoaika) {
		this.yksikkoaika = yksikkoaika;
	}

	public String formatoi_yksikkoaika(){
		DecimalFormat df = new DecimalFormat("0.00");
		return df.format(this.getYksikkoaika());
	}
	
	public double getKpl_hdf() {
		return kpl_hdf;
	}
	public void setKpl_hdf(double kpl_hdf) {
		this.kpl_hdf = kpl_hdf;
	}
	public double getKpl_poa() {
		return kpl_poa;
	}
	public void setKpl_poa(double kpl_poa) {
		this.kpl_poa = kpl_poa;
	}
	public double getKpl_paneeli() {
		return kpl_paneeli;
	}
	public void setKpl_paneeli(double kpl_paneeli) {
		this.kpl_paneeli = kpl_paneeli;
	}
	public double getKpl_muut() {
		return kpl_muut;
	}
	public void setKpl_muut(double kpl_muut) {
		this.kpl_muut = kpl_muut;
	}
	public double getKaksilehtiset() {
		return kaksilehtiset;
	}
	public void setKaksilehtiset(double kaksilehtiset) {
		this.kaksilehtiset = kaksilehtiset;
	}
//	public double getKpl() {
//		return kpl;
//	}
//	public void setKpl(double kpl) {
//		this.kpl = kpl;
//	}
/*	public int hae_tuntisumma(){
		return (int)(this.getAamuvuoro()+this.getIltavuoro()+this.getYovuoro());
	}*/
	public int hae_tuntisumma(){
		return (int)(this.getAamuvuoro()+this.getIltavuoro()+this.getYovuoro()+this.getMuutunnit());
	}
	
	public int hae_kplsumma(){
		return (int)(this.getKpl_hdf()+this.getKpl_paneeli()+this.getKpl_muut()+this.getKpl_poa());
	}
	public String getPvm_string() {
		return pvm_string;
	}
	public void setPvm_string(String pvm_string) {
		this.pvm_string = pvm_string;
	}
	public String getTyopisteid() {
		return tyopisteid;
	}
	public void setTyopisteid(String tyopisteid) {
		this.tyopisteid = tyopisteid;
	}
	public double getAamuvuoro() {
		return aamuvuoro;
	}
	public void setAamuvuoro(double aamuvuoro) {
		this.aamuvuoro = aamuvuoro;
	}
	public double getIltavuoro() {
		return iltavuoro;
	}
	public void setIltavuoro(double iltavuoro) {
		this.iltavuoro = iltavuoro;
	}
	public double getYovuoro() {
		return yovuoro;
	}
	public void setYovuoro(double yovuoro) {
		this.yovuoro = yovuoro;
	}

	public double getMuutunnit() {
		return muutunnit;
	}

	public void setMuutunnit(double muutunnit) {
		this.muutunnit = muutunnit;
	}
	
}
