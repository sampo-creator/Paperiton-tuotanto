package fi.edux;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

public class Lavasijoitushaku implements Serializable{
	private static final long serialVersionUID = 1L;

	HashMap<String,String> oviidt;
	HashMap<String,Integer> ovia_by_oviid;
	List<String> kaikki_ovet_idlista;
//	HashMap<String,String> oviid_viivakoodi_map;
	private double kuitattavia;
	private String tilausUNID;
	private String tilausid;
	private String tilauksen_merkki;
	private String tilausnumero;
	private double ovia_yhteensa;

//	public HashMap<String, String> getOviid_viivakoodi_map() {
//		if(oviid_viivakoodi_map == null){
//			oviid_viivakoodi_map = new HashMap<String, String>();
//		}
//		return oviid_viivakoodi_map;
//	}
//
//	public void setOviid_viivakoodi_map(HashMap<String, String> oviid_viivakoodi_map) {
//		this.oviid_viivakoodi_map = oviid_viivakoodi_map;
//	}

	public List<String> getKaikki_ovet_idlista() {
		if(kaikki_ovet_idlista == null){
			kaikki_ovet_idlista = new Vector<String>();
		}
		return kaikki_ovet_idlista;
	}

	public void setKaikki_ovet_idlista(List<String> kaikki_ovet_idlista) {
		this.kaikki_ovet_idlista = kaikki_ovet_idlista;
	}

	public String getTilausnumero() {
		return tilausnumero;
	}

	public void setTilausnumero(String tilausnumero) {
		this.tilausnumero = tilausnumero;
	}

	public double getOvia_yhteensa() {
		return ovia_yhteensa;
	}

	public void setOvia_yhteensa(double ovia_yhteensa) {
		this.ovia_yhteensa = ovia_yhteensa;
	}

	public String getTilausid() {
		return tilausid;
	}

	public void setTilausid(String tilausid) {
		this.tilausid = tilausid;
	}

	public String getTilauksen_merkki() {
		return tilauksen_merkki;
	}

	public void setTilauksen_merkki(String tilauksen_merkki) {
		this.tilauksen_merkki = tilauksen_merkki;
	}

	public double getKuitattavia() {
		return kuitattavia;
	}

	public void setKuitattavia(double kuitattavia) {
		this.kuitattavia = kuitattavia;
	}

	public String getTilausUNID() {
		return tilausUNID;
	}

	public void setTilausUNID(String tilausUNID) {
		this.tilausUNID = tilausUNID;
	}

	public HashMap<String,String> getOviidt() {
		if(oviidt == null){
			oviidt = new HashMap<String,String>();
		}
		return oviidt;
	}

	public void setOviidt(HashMap<String,String> oviidt) {
		this.oviidt = oviidt;
	}

	public HashMap<String, Integer> getOvia_by_oviid() {
		if(ovia_by_oviid == null){
			ovia_by_oviid = new HashMap<String,Integer>();
		}
		return ovia_by_oviid;
	}

	public void setOvia_by_oviid(HashMap<String, Integer> ovia_by_oviid) {
		this.ovia_by_oviid = ovia_by_oviid;
	}
	
}
