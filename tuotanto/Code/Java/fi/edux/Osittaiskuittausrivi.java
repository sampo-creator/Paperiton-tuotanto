package fi.edux;

import java.io.Serializable;
import java.util.Calendar;
import java.util.Date;

public class Osittaiskuittausrivi implements Serializable{
	private static final long serialVersionUID = 1L;
	
	private Calendar date;
	private double kpl;
	private String kone;
	
	public String getKone() {
		return kone;
	}
	public void setKone(String kone) {
		this.kone = kone;
	}
	public Calendar getDate() {
		return date;
	}
	public void setDate(Calendar date) {
		this.date = date;
	}
	public double getKpl() {
		return kpl;
	}
	public void setKpl(double kpl) {
		this.kpl = kpl;
	}

	
}
