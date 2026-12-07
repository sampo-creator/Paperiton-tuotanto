package fi.edux;

import java.io.Serializable;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Vector;

public class Tuotantopolku implements Serializable {
	private static final long serialVersionUID = 1L;
	private String id;
	private String nimi;
	private double indeksi;
	private String[] tuoteryhmat;
	private LinkedHashMap<String,Tuotantostep> stepit;//pysyy syöttöjärjestyksessä
	private List<Tuotantostep> steplista;
	
	public List<Tuotantostep> getSteplista() {
		if(steplista == null){
			steplista = new Vector<Tuotantostep>();
		}
		return steplista;
	}

	public void setSteplista(List<Tuotantostep> steplista) {
		this.steplista = steplista;
	}

	public Tuotantopolku() {
		// TODO Auto-generated constructor stub
	}

	public String getNimi() {
		if (nimi==null) {
			nimi="";
		}
		return nimi;
	}

	public void setNimi(String nimi) {
		this.nimi = nimi;
	}

	public double getIndeksi() {
		return indeksi;
	}

	public void setIndeksi(double indeksi) {
		this.indeksi = indeksi;
	}

	public String[] getTuoteryhmat() {
		return tuoteryhmat;
	}

	public void setTuoteryhmat(String[] tuoteryhmat) {
		this.tuoteryhmat = tuoteryhmat;
	}

	public LinkedHashMap<String, Tuotantostep> getStepit() {
		if (stepit==null) {
			stepit = new LinkedHashMap<String,Tuotantostep>();
		}
		return stepit;
	}

	public void setStepit(LinkedHashMap<String, Tuotantostep> stepit) {
		this.stepit = stepit;
	}

	public String getId() {
		if (id==null) {
			id ="";
		}
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public void jarjesta_stepit() {

		List<Tuotantostep> steplista = new Vector<Tuotantostep>();
		for(String key: this.getStepit().keySet()){
			Tuotantostep st = this.getStepit().get(key);
			steplista.add(st);
		}
		Collections.sort(steplista,Tuotannonohjaus.TUOTANTOSTEPVERTAILU);
		this.setSteplista(steplista);
	}

	
}
