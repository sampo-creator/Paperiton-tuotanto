package fi.edux;

import java.io.Serializable;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.TreeMap;
import java.util.Vector;

public class Tuotetiedot_wrapper implements Serializable{
	private static final long serialVersionUID = 1L;

	private List<Tuotetietorivi> tuotetietorivit;
	LinkedHashMap<String,Double> paivan_ovet;
	TreeMap<String,Double> viikon_ovet;
	TreeMap<String,Double> viikon_kapasiteetit;
	private List<String> paivavalikko;
	private double rasti;
	private double kokonaisrasti_paneeli;
	private double kokonaisrasti_hdf;
	private double kokonaisrasti_poa;
	private double kokonaisrasti_muut;
	
	public double getKokonaisrasti_paneeli() {
		return kokonaisrasti_paneeli;
	}
	public void setKokonaisrasti_paneeli(double kokonaisrasti_paneeli) {
		this.kokonaisrasti_paneeli = kokonaisrasti_paneeli;
	}
	public double getKokonaisrasti_hdf() {
		return kokonaisrasti_hdf;
	}
	public void setKokonaisrasti_hdf(double kokonaisrasti_hdf) {
		this.kokonaisrasti_hdf = kokonaisrasti_hdf;
	}
	public double getKokonaisrasti_poa() {
		return kokonaisrasti_poa;
	}
	public void setKokonaisrasti_poa(double kokonaisrasti_poa) {
		this.kokonaisrasti_poa = kokonaisrasti_poa;
	}
	public double getKokonaisrasti_muut() {
		return kokonaisrasti_muut;
	}
	public void setKokonaisrasti_muut(double kokonaisrasti_muut) {
		this.kokonaisrasti_muut = kokonaisrasti_muut;
	}
	public double getRasti() {
		return rasti;
	}
	public void setRasti(double rasti) {
		this.rasti = rasti;
	}
	public List<String> getPaivavalikko() {
		if(paivavalikko == null){
			paivavalikko = new Vector<String>();
		}
		return paivavalikko;
	}
	public void setPaivavalikko(List<String> paivavalikko) {
		this.paivavalikko = paivavalikko;
	}
	public TreeMap<String, Double> getViikon_kapasiteetit() {
		if(viikon_kapasiteetit == null){
			viikon_kapasiteetit = new TreeMap<String, Double>();
		}
		return viikon_kapasiteetit;
	}
	public void setViikon_kapasiteetit(TreeMap<String, Double> viikon_kapasiteetit) {
		this.viikon_kapasiteetit = viikon_kapasiteetit;
	}
	public List<Tuotetietorivi> getTuotetietorivit() {
		if(tuotetietorivit == null){
			tuotetietorivit = new Vector<Tuotetietorivi>();
		}
		return tuotetietorivit;
	}
	public void setTuotetietorivit(List<Tuotetietorivi> tuotetietorivit) {
		this.tuotetietorivit = tuotetietorivit;
	}
	public LinkedHashMap<String, Double> getPaivan_ovet() {
		if(paivan_ovet == null){
			paivan_ovet = new LinkedHashMap<String, Double>();
		}
		return paivan_ovet;
	}
	public void setPaivan_ovet(LinkedHashMap<String, Double> paivan_ovet) {
		this.paivan_ovet = paivan_ovet;
	}
	public TreeMap<String, Double> getViikon_ovet() {
		if(viikon_ovet == null){
			viikon_ovet = new TreeMap<String, Double>();
		}
		return viikon_ovet;
	}
	public void setViikon_ovet(TreeMap<String, Double> viikon_ovet) {
		this.viikon_ovet = viikon_ovet;
	}
}
