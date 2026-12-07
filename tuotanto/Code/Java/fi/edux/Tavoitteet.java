package fi.edux;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.NotesException;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;

public class Tavoitteet implements Serializable{
	private static final long serialVersionUID = 1L;

	private List<Tyopiste> tyopisteet;
	private List<Tavoite> tavoitteet;
	private List<Tavoite> poikkeustavoitteet;
	private HashMap<String,String> tyopistemap;
	private Tavoite uusi_poikkeustavoite;
	private Tavoite uusi_tavoite;
	private Date poikkeuspvm;
	
	public Date getPoikkeuspvm() {
		if(poikkeuspvm == null){
			poikkeuspvm = Calendar.getInstance().getTime();
		}
		return poikkeuspvm;
	}

	public void setPoikkeuspvm(Date poikkeuspvm) {
		this.poikkeuspvm = poikkeuspvm;
	}

	public Tavoite getUusi_poikkeustavoite() {
		if(uusi_poikkeustavoite == null){
			uusi_poikkeustavoite = new Tavoite();
		}
		return uusi_poikkeustavoite;
	}

	public void setUusi_poikkeustavoite(Tavoite uusi_poikkeustavoite) {
		this.uusi_poikkeustavoite = uusi_poikkeustavoite;
	}

	public List<Tavoite> getPoikkeustavoitteet() {
		if(poikkeustavoitteet == null){
			poikkeustavoitteet = new Vector<Tavoite>();
		}
		return poikkeustavoitteet;
	}

	public void setPoikkeustavoitteet(List<Tavoite> poikkeustavoitteet) {
		this.poikkeustavoitteet = poikkeustavoitteet;
	}

	public void setTyopistemap(HashMap<String, String> tyopistemap) {
		this.tyopistemap = tyopistemap;
	}

	public HashMap<String,String> getTyopistemap(){
		if(tyopistemap == null){
			tyopistemap = new HashMap<String, String>();
		}
		return tyopistemap;
	}
	
	
	public List<String> getTyopistelista(){
		List<String> tyopistelista = new Vector<String>();
		for(Tyopiste tp: this.getTyopisteet()){
			tyopistelista.add(tp.getNimi()+"|"+tp.getTyopisteid());
		}
		return tyopistelista;
	}

	public List<Tyopiste> getTyopisteet() {
		if(tyopisteet == null){
			tyopisteet = new Vector<Tyopiste>();
		}
		return tyopisteet;
	}

	public void setTyopisteet(List<Tyopiste> tyopisteet) {
		this.tyopisteet = tyopisteet;
	}

	public Tavoite getUusi_tavoite() {
		if(uusi_tavoite == null){
			uusi_tavoite = new Tavoite();
		}
		return uusi_tavoite;
	}

	public void setUusi_tavoite(Tavoite uusi_tavoite) {
		this.uusi_tavoite = uusi_tavoite;
	}
	
	public static HashMap<String,Tavoite> getTavoitemap(){
		HashMap<String,Tavoite> tavoitemap = new HashMap<String,Tavoite>();
		for(Tavoite tavoite: Tavoitteet.hae_tavoitteet()){
			tavoitemap.put(tavoite.getTyopisteid() + tavoite.getKone(), tavoite);
		}
		return tavoitemap;
	}

	public List<Tavoite> getTavoitteet() {
		if(tavoitteet == null){
			tavoitteet = new Vector<Tavoite>();
		}
		return tavoitteet;
	}

	public void setTavoitteet(List<Tavoite> tavoitteet) {
		this.tavoitteet = tavoitteet;
	}
	
	public void tallenna_tavoitteet_raportointikantaan(){

		Database db = null;
		ViewEntry lokivec = null;
		ViewEntry next_vec = null;
		ViewEntryCollection vec = null;
		View view = null;
		try {
			db = new Basics().getSession().getDatabase("",
					"paivittaisraportointi.nsf");
			view = db.getView("tavoitteet");
			vec = view.getAllEntries();
			lokivec = vec.getFirstEntry();
			while (lokivec != null) {
				if (lokivec.isDocument()) {
					Document lokidoc = lokivec.getDocument();
					lokidoc.replaceItemValue("form", "poisto");
					lokidoc.replaceItemValue("original_form", "tavoite");
					lokidoc.save();
					lokidoc.recycle();
					
				}
				next_vec = vec.getNextEntry(lokivec);
				lokivec.recycle();
				lokivec = next_vec;
			}
		
			Document doc = null;
			HashMap<String,Tavoite> paivan_poikkeukset = new HashMap<String,Tavoite>();
			Calendar eilen = Calendar.getInstance();
//			eilen.set(Calendar.HOUR, 23);
//			eilen.set(Calendar.MINUTE, 59);
//			eilen.set(Calendar.SECOND, 59);
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
			eilen.add(Calendar.DATE, -1);
			
			for(Tavoite poikkeustavoite: this.getPoikkeustavoitteet()){
				Calendar pvm = Calendar.getInstance();
				pvm.setTime(poikkeustavoite.getPvm());
				if(pvm.after(eilen)){
					paivan_poikkeukset.put(poikkeustavoite.getTyopisteid() + poikkeustavoite.getKone(), poikkeustavoite);
				}
			}
			Tavoite tavoite = null;
			for(Tavoite vakiotavoite: this.getTavoitteet()){
				tavoite = paivan_poikkeukset.get(vakiotavoite.getTyopisteid() + vakiotavoite.getKone());
				if(tavoite == null){
					tavoite = vakiotavoite;
				}
				doc = db.createDocument();
				doc.replaceItemValue("form", "tavoite");
				doc.replaceItemValue("tyopisteid", tavoite.getTyopisteid());
				doc.replaceItemValue("kone", tavoite.getKone());
				doc.replaceItemValue("maara", tavoite.getMaara());
				doc.computeWithForm(false, false);
				doc.save();
			}
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		Basics.incinerate(lokivec, next_vec, vec, view, db);
	}
	
	public void uusi_poikkeustavoite(){
		Basics basics = new Basics();
		Database db = basics.getDatabase();
		View view1 = null;
		DocumentCollection dc = null;
		try {
			Document doc = db.createDocument();
			doc.replaceItemValue("maara", this.getUusi_poikkeustavoite().getMaara());
			doc.replaceItemValue("tyyppi", "poikkeus");
			doc.replaceItemValue("kone", this.getUusi_poikkeustavoite().getKone());
			doc.replaceItemValue("form", "tavoite");
			doc.replaceItemValue("pvm", basics.getSession().createDateTime(this.getPoikkeuspvm()));
			doc.replaceItemValue("tyopisteid", this.getUusi_poikkeustavoite().getTyopisteid());
			doc.computeWithForm(false, false);
			doc.save();
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(dc,view1,db);
	}
	
	public void uusi_vakiotavoite(){
		Basics basics = new Basics();
		Database db = basics.getDatabase();
		View view1 = null;
		DocumentCollection dc = null;
		try {
			Document doc = db.createDocument();
			doc.replaceItemValue("maara", this.getUusi_tavoite().getMaara());
			doc.replaceItemValue("tyyppi", "vakio");
			doc.replaceItemValue("kone", this.getUusi_tavoite().getKone());
			doc.replaceItemValue("form", "tavoite");
			doc.replaceItemValue("tyopisteid", this.getUusi_tavoite().getTyopisteid());
			doc.computeWithForm(false, false);
			doc.save();
			this.setUusi_tavoite(null);
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(dc,view1,db);
		this.tayta_tavoitteet();
	}
	
	public static String date_to_string(Calendar cal1){
		int kk  = cal1.get(Calendar.MONTH) + 1;
		String s1 = cal1.get(Calendar.YEAR) + "-" + kk + "-" + cal1.get(Calendar.DAY_OF_MONTH);
		return s1;
	}
	
	public boolean vertaa_pvm(Date date1, Date date2){
		if(date1 != null && date2 != null){
			Calendar cal1 = Calendar.getInstance();
			cal1.setTime(date1);
			Calendar cal2 = Calendar.getInstance();
			cal2.setTime(date2);
			
			String s1 = Tavoitteet.date_to_string(cal1);
			String s2 = Tavoitteet.date_to_string(cal2);
			
			if(s1.equals(s2)){
				return true;
			}
		}
		return false;
	}
	
	public static HashMap<String,Tavoite> hae_poikkeustavoitteet(){
		HashMap<String,Tavoite> poikkeustavoitteet = new HashMap<String,Tavoite>();
		Basics basics = new Basics();
		Database db = null;
		View view1 = null;
		DocumentCollection dc = null;
		try {
			db = basics.getSession().getDatabase("", "edux/tuotanto.nsf");
//			db = basics.getDatabase();
			view1 = db.getView("tavoitteet");
			dc = view1.getAllDocumentsByKey("poikkeus");
			Document doc = dc.getFirstDocument();
			Document next_doc = null;
			while(doc != null){
				
				Tavoite tavoite = new Tavoite();
				tavoite.setId(doc.getItemValueString("id"));
				tavoite.setMaara(doc.getItemValueDouble("maara"));
				tavoite.setPvm(Basics.KenttatoDate(doc, "pvm"));
				tavoite.setKone(doc.getItemValueString("kone"));
				tavoite.setTyopisteid(doc.getItemValueString("tyopisteid"));
				tavoite.setTyyppi(doc.getItemValueString("tyyppi"));
				tavoite.setUnid(doc.getUniversalID());
				
				if(tavoite.getPvm() != null && !"".equals(tavoite.getTyopisteid())){
					Calendar cal1 = Calendar.getInstance();
					cal1.setTime(tavoite.getPvm());
					String tunniste = Tavoitteet.date_to_string(cal1) + tavoite.getTyopisteid() + tavoite.getKone();
					poikkeustavoitteet.put(tunniste, tavoite);
				}
				
				next_doc = dc.getNextDocument(doc);
				doc.recycle();
				doc = next_doc;
			}
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(dc,view1,db);
		return poikkeustavoitteet;
	}
	
//	public void tayta_poikkeustavoitteet(){
//		this.setPoikkeustavoitteet(null);
//		Basics basics = new Basics();
//		Database db = basics.getDatabase();
//		View view1 = null;
//		DocumentCollection dc = null;
//		try {
//			view1 = db.getView("tavoitteet");
//			dc = view1.getAllDocumentsByKey("poikkeus");
//			Document doc = dc.getFirstDocument();
//			Document next_doc = null;
//			while(doc != null){
//				
//				Tavoite tavoite = new Tavoite();
//				tavoite.setId(doc.getItemValueString("id"));
//				tavoite.setMaara(doc.getItemValueDouble("maara"));
//				tavoite.setPvm(Basics.KenttatoDate(doc, "pvm"));
//				tavoite.setKone(doc.getItemValueString("kone"));
//				tavoite.setTyopisteid(doc.getItemValueString("tyopisteid"));
//				tavoite.setTyyppi(doc.getItemValueString("tyyppi"));
//				tavoite.setUnid(doc.getUniversalID());
//	if(this.vertaa_pvm(this.getPoikkeuspvm(), tavoite.getPvm())){
//	this.getPoikkeustavoitteet().add(tavoite);
//}
//				
//				next_doc = dc.getNextDocument(doc);
//				doc.recycle();
//				doc = next_doc;
//			}
//		} catch (NotesException e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}
//		Basics.incinerate(dc,view1,db);
//	}
	
	public static List<Tavoite> hae_tavoitteet(){
		List<Tavoite> tavoitteet = new Vector<Tavoite>();
		Basics basics = new Basics();
		Database db = null;
		View view1 = null;
		DocumentCollection dc = null;
		try {
			db = basics.getSession().getDatabase("", "edux/tuotanto.nsf");
			view1 = db.getView("tavoitteet");
			dc = view1.getAllDocumentsByKey("vakio");
			Document doc = dc.getFirstDocument();
			Document next_doc = null;
			while(doc != null){
				
				Tavoite tavoite = new Tavoite();
				tavoite.setId(doc.getItemValueString("id"));
				tavoite.setMaara(doc.getItemValueDouble("maara"));
				tavoite.setPvm(Basics.KenttatoDate(doc, "pvm"));
				tavoite.setKone(doc.getItemValueString("kone"));
				tavoite.setTyopisteid(doc.getItemValueString("tyopisteid"));
				tavoite.setTyyppi(doc.getItemValueString("tyyppi"));
				tavoite.setUnid(doc.getUniversalID());
				tavoitteet.add(tavoite);
				
				next_doc = dc.getNextDocument(doc);
				doc.recycle();
				doc = next_doc;
			}
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(dc,view1,db);
		return tavoitteet;
	}
	
	public void tayta_tavoitteet(){
		this.setTavoitteet(Tavoitteet.hae_tavoitteet());
	}
	


	public void tayta_tyopisteet() {
		try {

			boolean tuotanto = false;
			Database db = null;
			if (tuotanto) {
				db = new Basics().getDatabase();
			} else {
				db = new Basics().getSession().getDatabase("",
						"edux/tuotanto.nsf");
			}
			View haku = db.getView("Tyopisteet");
			haku.setAutoUpdate(false);

			ViewEntryCollection vec = haku.getAllEntries();
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextve = null;
			while (ve != null) {

				if (ve.isDocument() && ve.isValid()) {
					Document tpdoc = ve.getDocument();
					Tyopiste tp = new Tyopiste();
					String poistettu = tpdoc.getItemValueString("poistettu");
					
					if(!"Kyllä".equals(poistettu)){

						tp.setNimi(tpdoc.getItemValueString("Nimi"));
						tp.setPvkapasiteetti(tpdoc
								.getItemValueDouble("Paivakapasiteetti"));
						tp.setAikataulu(tpdoc.getItemValueInteger("Aikataulu"));
						tp.setNaytalakanassa("1".equals(tpdoc
								.getItemValueString("NaytaLakanassa")));
						String tpid = tpdoc.getItemValueString("TyopisteID");
						tp.setTyopisteid(tpid);
						this.getTyopisteet().add(tp);
						this.getTyopistemap().put(tp.getTyopisteid(),tp.getNimi());
					}

					tpdoc.recycle();
					tpdoc = null;
				}

				nextve = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}
			Basics.incinerate(db, haku, vec, ve, nextve);
		} catch (Exception e) {
			e.printStackTrace();
		}
		Collections.sort(this.getTyopisteet(),Tuotannonohjaus.TYOPISTEVERTAILU);
	}

	public Tavoitteet() {
		this.tayta_tavoitteet();
		this.tayta_tyopisteet();
		this.tayta_poikkeustavoitteet();
	}

	public void tayta_poikkeustavoitteet() {
		
		this.setPoikkeustavoitteet(null);
		HashMap<String,Tavoite> poikkeustavoitteet = Tavoitteet.hae_poikkeustavoitteet();
		for(String key: poikkeustavoitteet.keySet()){
			Tavoite poikkeustavoite = poikkeustavoitteet.get(key);
			if(this.vertaa_pvm(this.getPoikkeuspvm(), poikkeustavoite.getPvm())){
				this.getPoikkeustavoitteet().add(poikkeustavoite);
			}
		}
	}
	
	
}
