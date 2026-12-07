package fi.edux;

import java.io.Serializable;

public class Paivamittari implements Serializable{
	private static final long serialVersionUID = 1L;

	private int tavoite;
	private int kuitattu;
	private String tyopisteen_nimi;
	public int getTavoite() {
		return tavoite;
	}
	public void setTavoite(int tavoite) {
		this.tavoite = tavoite;
	}
	public int getKuitattu() {
		return kuitattu;
	}
	public void setKuitattu(int kuitattu) {
		this.kuitattu = kuitattu;
	}
	public String getTyopisteen_nimi() {
		return tyopisteen_nimi;
	}
	public void setTyopisteen_nimi(String tyopisteen_nimi) {
		this.tyopisteen_nimi = tyopisteen_nimi;
	}
	
	
}
