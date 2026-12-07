package fi.edux;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

public class Oven_tilanne implements Serializable{
	private static final long serialVersionUID = 1L;

	String rivinumero;
	List<String> tilannekartta;
	String oven_osa;
 
	public String getOven_osa() {
		return oven_osa;
	}

	public void setOven_osa(String oven_osa) {
		this.oven_osa = oven_osa;
	}

	public String viimeisin_kuittaus(){
		if(this.getTilannekartta().size() > 0){
			return this.getTilannekartta().get(this.getTilannekartta().size()-1);
		}
		return "Ei tuotantokuittauksia";
	}

	public List<String> getTilannekartta() {
		if(tilannekartta == null){
			tilannekartta = new Vector<String>();
		}
		return tilannekartta;
	}

	public void setTilannekartta(List<String> tilannekartta) {
		this.tilannekartta = tilannekartta;
	}

	public String getRivinumero() {
		return rivinumero;
	}

	public void setRivinumero(String rivinumero) {
		this.rivinumero = rivinumero;
	}
	
}
