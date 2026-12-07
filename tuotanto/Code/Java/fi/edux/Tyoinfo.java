package fi.edux;

import java.io.Serializable;

public class Tyoinfo implements Serializable{
	private static final long serialVersionUID = 1L;
	
	private String tyonumero;
	private double kpl;


	public String getTyonumero() {
		return tyonumero;
	}
	public void setTyonumero(String tyonumero) {
		this.tyonumero = tyonumero;
	}
	public double getKpl() {
		return kpl;
	}
	public void setKpl(double kpl) {
		this.kpl = kpl;
	}

}
