package fi.edux;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.NotesException;



public class Tavoite implements Serializable{
	private static final long serialVersionUID = 1L;
	
	private Date pvm;
	private String tyyppi;
	private String tyopisteid;
	private String id;
	private String unid;
	private String kone;
	private double maara;
	
	public String getKone() {
		return kone;
	}
	public void setKone(String kone) {
		this.kone = kone;
	}
	public String getUnid() {
		return unid;
	}
	public void setUnid(String unid) {
		this.unid = unid;
	}
	public Date getPvm() {
		return pvm;
	}
	public void setPvm(Date pvm) {
		this.pvm = pvm;
	}
	public String getTyyppi() {
		return tyyppi;
	}
	public void setTyyppi(String tyyppi) {
		this.tyyppi = tyyppi;
	}
	public String getTyopisteid() {
		return tyopisteid;
	}
	public void setTyopisteid(String tyopisteid) {
		this.tyopisteid = tyopisteid;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public double getMaara() {
		return maara;
	}
	public void setMaara(double maara) {
		this.maara = maara;
	}
	public void poista(){

		Basics basics = new Basics();
		Database db = basics.getDatabase();
		Document doc;
		try {
			doc = db.getDocumentByUNID(this.getUnid());
			if(doc != null){
				doc.replaceItemValue("form", "poisto");
				doc.save();
				doc.recycle();
			}
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(db);
	}
	public String getTiiviste(HashMap<String,String> tyopistemap){
		int maara = (int) this.getMaara();
		String tyopiste = tyopistemap.get(this.getTyopisteid());
		if(!"".equals(this.getKone()) && this.getKone() != null){
			return tyopiste + " (" + this.getKone() + "): " + maara + "kpl";
		}
		else{
			return tyopiste + ": " + maara + "kpl";
		}
	}
	public String getTiiviste2(HashMap<String,String> tyopistemap){
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		int maara = (int) this.getMaara();
		String tyopiste = tyopistemap.get(this.getTyopisteid());
		if(!"".equals(this.getKone()) && this.getKone() != null){
			return sdf.format(this.getPvm()) + ": " + tyopiste + " (" + this.getKone() + "): " + maara + "kpl";
		}
		else{
			return sdf.format(this.getPvm()) + ": " + tyopiste + ": " + maara + "kpl";
		}
	}
	public Tavoite() {
		super();
		// TODO Auto-generated constructor stub
	}
}