package fi.edux;

import java.io.Serializable;
import java.util.List;
import java.util.TreeMap;

import testipackage.Ovi2;

public class Levyluettelokoostelaskuri implements Serializable{
	private static final long serialVersionUID = 1L;

	int rowCount;
	TreeMap<String, List<Ovi2>> ovikoostemap_runkopuut;
	TreeMap<String, List<Ovi2>> ovikoostemap_eristeet;
	TreeMap<String, List<Ovi2>> ovikoostemap_levyt;

	public int getRowCount() {
		return rowCount;
	}

	public void setRowCount(int rowCount) {
		this.rowCount = rowCount;
	}

	public TreeMap<String, List<Ovi2>> getOvikoostemap_runkopuut() {
		if(ovikoostemap_runkopuut == null){
			ovikoostemap_runkopuut = new TreeMap<String, List<Ovi2>>();
		}
		return ovikoostemap_runkopuut;
	}

	public void setOvikoostemap_runkopuut(
			TreeMap<String, List<Ovi2>> ovikoostemap_runkopuut) {
		this.ovikoostemap_runkopuut = ovikoostemap_runkopuut;
	}

	public TreeMap<String, List<Ovi2>> getOvikoostemap_eristeet() {
		if(ovikoostemap_eristeet == null){
			ovikoostemap_eristeet = new TreeMap<String, List<Ovi2>>();
		}
		return ovikoostemap_eristeet;
	}

	public void setOvikoostemap_eristeet(
			TreeMap<String, List<Ovi2>> ovikoostemap_eristeet) {
		this.ovikoostemap_eristeet = ovikoostemap_eristeet;
	}

	public TreeMap<String, List<Ovi2>> getOvikoostemap_levyt() {
		if(ovikoostemap_levyt == null){
			ovikoostemap_levyt = new TreeMap<String, List<Ovi2>>();
		}
		return ovikoostemap_levyt;
	}

	public void setOvikoostemap_levyt(TreeMap<String, List<Ovi2>> ovikoostemap_levyt) {
		this.ovikoostemap_levyt = ovikoostemap_levyt;
	}
	
}
