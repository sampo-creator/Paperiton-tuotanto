package fi.edux;

import java.io.Serializable;
import java.util.Date;

public class Sarjatieto implements Serializable{
	private static final long serialVersionUID = 1L;

	private String sarjan_nimi;
	private String sarjan_id;
	private String pvm;
	private String kokoonpanotyopiste;
	private String tyopisteid;
	private boolean kiireellinen = false;
	private Date date;
	private boolean edellinen_priorisoitu = false;
	
	public boolean isEdellinen_priorisoitu() {
		return edellinen_priorisoitu;
	}
	public void setEdellinen_priorisoitu(boolean edellinen_priorisoitu) {
		this.edellinen_priorisoitu = edellinen_priorisoitu;
	}
	public String getKokoonpanotyopiste() {
		return kokoonpanotyopiste;
	}
	public void setKokoonpanotyopiste(String kokoonpanotyopiste) {
		this.kokoonpanotyopiste = kokoonpanotyopiste;
	}
	public boolean isKiireellinen() {
		return kiireellinen;
	}
	public void setKiireellinen(boolean kiireellinen) {
		this.kiireellinen = kiireellinen;
	}
	public Date getDate() {
		return date;
	}
	public void setDate(Date date) {
		this.date = date;
	}
	public String getSarjan_nimi() {
		return sarjan_nimi;
	}
	public void setSarjan_nimi(String sarjan_nimi) {
		this.sarjan_nimi = sarjan_nimi;
	}
	public String getSarjan_id() {
		return sarjan_id;
	}
	public void setSarjan_id(String sarjan_id) {
		this.sarjan_id = sarjan_id;
	}
	public String getPvm() {
		return pvm;
	}
	public void setPvm(String pvm) {
		this.pvm = pvm;
	}
	public String getTyopisteid() {
		return tyopisteid;
	}
	public void setTyopisteid(String tyopisteid) {
		this.tyopisteid = tyopisteid;
	}



}
