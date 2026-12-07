package fi.edux;

import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;

public class Tyo implements Serializable {
	private static final long serialVersionUID = 1L;
	private String toimituseraID;
	private Date deadline;
	private Date vahvistettu;
	private double kesto;
	private HashMap<String,Date> kuittaukset;
	private HashMap<String,Date> vahvistukset;

	public Tyo() {
		// TODO Auto-generated constructor stub
	}

	public HashMap<String, Date> getKuittaukset() {
		if (kuittaukset==null) {
			kuittaukset = new HashMap<String,Date>();
		}
		return kuittaukset;
	}

	public void setKuittaukset(HashMap<String, Date> kuittaukset) {
		this.kuittaukset = kuittaukset;
	}

	public String getToimituseraID() {
		if (toimituseraID==null) {
			toimituseraID="";
		}
		return toimituseraID;
	}

	public void setToimituseraID(String toimituseraID) {
		this.toimituseraID = toimituseraID;
	}

	public Date getDeadline() {
		return deadline;
	}

	public void setDeadline(Date deadline) {
		this.deadline = deadline;
	}

	public double getKesto() {
		return kesto;
	}

	public void setKesto(double kesto) {
		this.kesto = kesto;
	}

	public Date getVahvistettu() {
		return vahvistettu;
	}

	public void setVahvistettu(Date vahvistettu) {
		this.vahvistettu = vahvistettu;
	}

	public HashMap<String, Date> getVahvistukset() {
		if (vahvistukset==null) {
			vahvistukset = new HashMap<String,Date>();
		}
		return vahvistukset;
	}

	public void setVahvistukset(HashMap<String, Date> vahvistukset) {
		this.vahvistukset = vahvistukset;
	}

	
}
