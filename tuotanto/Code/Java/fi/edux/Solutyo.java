package fi.edux;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Vector;

import javax.faces.context.FacesContext;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.Item;
import lotus.domino.NotesException;
import lotus.domino.Session;
import lotus.domino.View;

public class Solutyo implements Serializable {
	private static final long serialVersionUID = 1L;
	private Date kuitattu;
	private String kuittaaja;
	private double kesto;
	private double kpl;
	private Date deadline;
	private Date vahvistettu;
	private Date ohitettu;
	private Date aloitettu;
	private Date tmpvahvistettu; // t‰t‰ k‰ytet‰‰n, kun dialog-ikkunassa
	// p‰ivitet‰‰n vaiheen p‰iv‰yst‰
	private String tilausid;
	private String tyopisteid;
	private String tuotantopolkuid;
	private String tuotantostepid;
	private boolean kuittausvaihe;
	private String id;
	private int jarjestys;
	private String tila;
	private String vko;
	private String era;
	private String kuvaus;
	private String ovinumero;
	private String oviid;
	private String tuotantosarjaid;
	private Date keskeytetty;

	private String kommentti;
	private String nimikirjaimet;
	private String kone;

	private Vector<String> kommentit;
	private boolean myohassa;

	private String palautettu_vaiheesta;
	private String palautettu_vaiheeseen;
	private String palautuskommentti;
	private String valitut_lavat[];
	private String tyopisteen_nimi;
	private String sisavari;
	private String ulkovari;
	private String ovirakenne;
	private String viivakoodi;
	private String tuotantosarjan_nimi;
	private List<String> seuraavan_stepin_idt;
	private List<Osittaiskuittausrivi> osittaiskuittausrivit;
	private String kiireellinen;
	private boolean vahvistamaton = false;
	private HashMap<String,Double> konetiedot;
	private String pariovi;
	private String merkki;
	private String toimitusviikko;

	public String getToimitusviikko() {
		return toimitusviikko;
	}

	public void setToimitusviikko(String toimitusviikko) {
		this.toimitusviikko = toimitusviikko;
	}

	public String getMerkki() {
		return merkki;
	}

	public void setMerkki(String merkki) {
		this.merkki = merkki;
	}

	public String getOvirakenne() {
		return ovirakenne;
	}

	public void setOvirakenne(String ovirakenne) {
		this.ovirakenne = ovirakenne;
	}

	public String getPariovi() {
		return pariovi;
	}

	public void setPariovi(String pariovi) {
		this.pariovi = pariovi;
	}

	public HashMap<String, Double> getKonetiedot() {
		if(konetiedot == null){
			konetiedot = new HashMap<String, Double>();
		}
		return konetiedot;
	}

	public void setKonetiedot(HashMap<String, Double> konetiedot) {
		this.konetiedot = konetiedot;
	}

	public boolean isVahvistamaton() {
		return vahvistamaton;
	}

	public void setVahvistamaton(boolean vahvistamaton) {
		this.vahvistamaton = vahvistamaton;
	}

	public String getKiireellinen() {
		return kiireellinen;
	}

	public void setKiireellinen(String kiireellinen) {
		this.kiireellinen = kiireellinen;
	}

	public List<Osittaiskuittausrivi> getOsittaiskuittausrivit() {
		if(osittaiskuittausrivit == null){
			osittaiskuittausrivit = new Vector<Osittaiskuittausrivi>();
		}
		return osittaiskuittausrivit;
	}

	public void setOsittaiskuittausrivit(
			List<Osittaiskuittausrivi> osittaiskuittausrivit) {
		this.osittaiskuittausrivit = osittaiskuittausrivit;
	}

	public boolean aktiivinen() {
		if (this.getSeuraavan_stepin_idt().contains(this.getTuotantostepid())) {
			return true;
		}
		if (this.getTyopisteen_nimi().toLowerCase().contains("vastaanotto")) {
			return true;
		}
		return false;
	}

	public List<String> getSeuraavan_stepin_idt() {
		if (seuraavan_stepin_idt == null) {
			seuraavan_stepin_idt = new Vector<String>();
		}
		return seuraavan_stepin_idt;
	}

	public void setSeuraavan_stepin_idt(List<String> seuraavan_stepin_idt) {
		this.seuraavan_stepin_idt = seuraavan_stepin_idt;
	}

	public String getTuotantosarjan_nimi() {
		return tuotantosarjan_nimi;
	}

	public void setTuotantosarjan_nimi(String tuotantosarjan_nimi) {
		this.tuotantosarjan_nimi = tuotantosarjan_nimi;
	}

	public String getViivakoodi() {
		return viivakoodi;
	}

	public void setViivakoodi(String viivakoodi) {
		this.viivakoodi = viivakoodi;
	}

	public String getSisavari() {
		if (sisavari == null) {
			sisavari = "";
		}
		return sisavari;
	}

	public void setSisavari(String sisavari) {
		this.sisavari = sisavari;
	}

	public String getUlkovari() {
		if (ulkovari == null) {
			ulkovari = "";
		}
		return ulkovari;
	}

	public void setUlkovari(String ulkovari) {
		this.ulkovari = ulkovari;
	}

	public String getTyopisteen_nimi() {
		return tyopisteen_nimi;
	}

	public void setTyopisteen_nimi(String tyopisteen_nimi) {
		this.tyopisteen_nimi = tyopisteen_nimi;
	}

	public String hae_kommentti() {
		String ret = "";
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm");
		try {
			if (this.getKeskeytetty() != null) {
				for (String s : this.getKommentit()) {
					ret += s + "\n";
				}
			}
			if (this.getKuitattu() != null) {
				ret += "\n" + this.getKuittaaja() + " "
						+ sdf.format(this.getKuitattu());
			}
			if (this.getPalautuskommentti() != null) {

				if (this.getPalautettu_vaiheesta().equals(
						this.getTuotantostepid())) {
					ret += "\n" + this.getPalautuskommentti();
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return ret;
	}

	public String hae_lisakommentti() {
		boolean palautus = false;
		if (this.getPalautettu_vaiheeseen() != null) {
			if (this.getPalautettu_vaiheeseen()
					.equals(this.getTuotantostepid())) {
				palautus = true;
			}
		}
		if (this.getPalautettu_vaiheesta() != null) {
			if (this.getPalautettu_vaiheesta().equals(this.getTuotantostepid())) {
				palautus = true;
			}
		}
		// SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.");
		if (this.getKuitattu() != null) {
			return sdf.format(this.getKuitattu());
		}
		if (this.getAloitettu() != null && !palautus) {
			return "aloitettu " + sdf.format(this.getAloitettu());
		}
		return "";
	}

	public String[] getValitut_lavat() {
		return valitut_lavat;
	}

	public void setValitut_lavat(String[] valitut_lavat) {
		this.valitut_lavat = valitut_lavat;
	}

	// Tallennetaan lavasijoitus
	// Mik‰li k‰ytt‰j‰ yritt‰‰ tallentaa liian monta kappaletta ovia, korjataan
	// m‰‰r‰ automaattisesti
	public void tallenna_lavasijoitus(DocumentCollection dc,
			Document lavasijoitus) {
		try {
			String UNID = lavasijoitus.getUniversalID();
			Document doc = dc.getFirstDocument();
			Document next_doc = null;
			int kpl_ehdotus = lavasijoitus.getItemValueInteger("kpl");
			int kpl_yhteensa = 0;
			while (doc != null) {
				int kpl = doc.getItemValueInteger("kpl");
				if (!UNID.equals(doc.getUniversalID())) {
					kpl_yhteensa = kpl_yhteensa + kpl;
				}
				next_doc = dc.getNextDocument(doc);
				doc.recycle();
				doc = next_doc;
			}
			if (kpl_yhteensa + kpl_ehdotus > this.getKpl()) {
				int korjattu_kpl = (int) this.getKpl() - kpl_yhteensa;
				lavasijoitus.replaceItemValue("kpl", korjattu_kpl);
			}
			lavasijoitus.save();
			lavasijoitus.recycle();
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public List<String> hae_pakkaustiedot(String tilausnumero) {
		List<String> pakkaustiedot = new Vector<String>();
		Basics basics = new Basics();
		Session session = basics.getSession();
		Database db = null;
		View view1 = null;
		View view2 = null;
		DocumentCollection coll = null;
		DocumentCollection coll2 = null;
		try {
			boolean tuotanto = false;
			if (tuotanto) {
				db = session.getDatabase("", "edux/tuotanto.nsf");
			} else {
				db = session.getDatabase("", "tuotannon_template.nsf");
			}
			view1 = db.getView("lavatbytilausnumero");
			view2 = db.getView("lavasijoitusbylavaid");
			coll = view1.getAllDocumentsByKey(tilausnumero, true);
			// this.getValitut_lavat());
			Document doc = coll.getFirstDocument();
			Document next_doc = null;
			while (doc != null) {
				String lavaid = doc.getItemValueString("id");
				coll2 = view1.getAllDocumentsByKey(lavaid, true);
				Document doc2 = coll2.getFirstDocument();
				Document next_doc2 = null;
				while (doc2 != null) {

					String lava = doc2.getItemValueString("lava");
					String lavaleveys = doc2.getItemValueString("lavaleveys");
					String muu_leveys = doc2.getItemValueString("muu_leveys");
					if ("muu".equals(lavaleveys)) {
						lavaleveys = muu_leveys;
					}
					int kpl = doc2.getItemValueInteger("kpl");
					if (this.getValitut_lavat() != null) {
						if (Arrays.asList(this.getValitut_lavat()).contains(
								lavaid)) {
							pakkaustiedot.add(lava + ", leveys: " + lavaleveys
									+ ", ovia: " + kpl + "kpl");
						}
					}

					next_doc2 = coll2.getNextDocument(doc2);
					doc2.recycle();
					doc2 = null;
					doc2 = next_doc2;
				}
				next_doc = coll.getNextDocument(doc);
				doc.recycle();
				doc = null;
				doc = next_doc;
			}
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(coll, coll2, view1, view2, db);

		return pakkaustiedot;
	}

	public String hae_tilausnumero() {
		return this.getOvinumero().substring(0,
				this.getOvinumero().indexOf("/"));
	}

	public String hae_tilausnumero_pitka() {
		return this.getOvinumero().substring(0,
				this.getOvinumero().lastIndexOf("/"));
	}

	public String getPalautuskommentti() {
		return palautuskommentti;
	}

	public void setPalautuskommentti(String palautuskommentti) {
		this.palautuskommentti = palautuskommentti;
	}

	private boolean tmpnaytapalautus;
	double valmiina_kpl;

	public String getPalautettu_vaiheesta() {
		return palautettu_vaiheesta;
	}

	public void setPalautettu_vaiheesta(String palautettu_vaiheesta) {
		this.palautettu_vaiheesta = palautettu_vaiheesta;
	}

	public String getPalautettu_vaiheeseen() {
		return palautettu_vaiheeseen;
	}

	public void setPalautettu_vaiheeseen(String palautettu_vaiheeseen) {
		this.palautettu_vaiheeseen = palautettu_vaiheeseen;
	}

	public double getValmiina_kpl() {
		return valmiina_kpl;
	}

	public void setValmiina_kpl(double valmiina_kpl) {
		this.valmiina_kpl = valmiina_kpl;
	}

	public String getValmiina_kpl_string() {
		return Integer.toString((int) valmiina_kpl);
	}

	public void Tallennavalityo() {
		Basics p = new Basics();
		Database db = p.getDatabase();
		try {
			Session session = p.getSession();
			Document tdoc = null;
			if (!"".equals(getId())) {
				try {
					tdoc = db.getDocumentByUNID(getId());
				} catch (NotesException ne) {
					return;
				}
			}

			if (tdoc == null) {
				tdoc = db.createDocument();
				tdoc.replaceItemValue("Form", "Tyo");
				if (getDeadline() != null) {
					tdoc.replaceItemValue("deadline", session
							.createDateTime(getDeadline()));
				}
				tdoc.replaceItemValue("tuotantopolkuid", this
						.getTuotantopolkuid());
			}
			tdoc.replaceItemValue("Kuvaus", getEra());
			tdoc.replaceItemValue("TyopisteID", getTyopisteid());
			tdoc.replaceItemValue("Kommentit", getKommentit());
			tdoc.replaceItemValue("Kesto", getKesto());
			if (getVahvistettu() != null) {
				tdoc.replaceItemValue("Pvm", session
						.createDateTime(getVahvistettu()));
			}
			if (getKuitattu() != null) {
				SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm",
						Locale.GERMAN);
				tdoc.replaceItemValue("Kuittaukset", sdf.format(getKuitattu()));
			}

			tdoc.save(false, false);
			setId(tdoc.getUniversalID());

			Basics.incinerate(db, tdoc);
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	public void Keskeyta(String kuittaaja) {
		if (kuittaaja == null || "".equals(kuittaaja)) {
			// ei keskeytet‰, jos kuittaaja puuttuu
			return;
		}
		if (this.getKommentti() == null || "".equals(this.getKommentti())) {
			return;
		}
		Basics p = new Basics();
		Database db = p.getDatabase();
		try {
			Session session = p.getSession();
			View haku = db.getView("TyotbyOviID");
			Document tdoc = haku.getDocumentByKey(getOviid(), true);
			Date d = new Date();
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm",
					Locale.GERMAN);
			String pv = sdf.format(d);
			if (tdoc == null) {
				tdoc = db.createDocument();
				tdoc.replaceItemValue("Form", "Tyo");
				tdoc.replaceItemValue("OviID", getOviid());
				tdoc.replaceItemValue("TilausID", getTilausid());

				tdoc.replaceItemValue("nro", this.getOvinumero());
				tdoc.replaceItemValue("tilaussarjaid", this
						.getTuotantosarjaid());
				tdoc.replaceItemValue("kpl", this.getKpl());
				if (getDeadline() != null) {
					tdoc.replaceItemValue("deadline", session
							.createDateTime(getDeadline()));
				}
				tdoc.replaceItemValue("tuotantopolkuid", this
						.getTuotantopolkuid());
			}
			Item itm = tdoc.getFirstItem("Keskeytykset");
			String txt = getTuotantostepid() + "|" + pv;
			if (itm == null) {
				tdoc.replaceItemValue("Keskeytykset", txt);
			} else {
				itm.appendToTextList(txt);
			}

			tdoc.save(false, false);
			setId(tdoc.getUniversalID());
			setKeskeytetty(d);
			Basics.incinerate(db, haku, tdoc);

			this.lisaaKommentti(kuittaaja);
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	public void Jatka() {
		Basics p = new Basics();
		Database db = p.getDatabase();
		try {
			Session session = p.getSession();
			View haku = db.getView("TyotbyOviID");
			Document tdoc = haku.getDocumentByKey(getOviid(), true);
			if (tdoc == null) {
				tdoc = db.createDocument();
				tdoc.replaceItemValue("Form", "Tyo");
				tdoc.replaceItemValue("OviID", getOviid());
				tdoc.replaceItemValue("TilausID", getTilausid());

				tdoc.replaceItemValue("nro", this.getOvinumero());
				tdoc.replaceItemValue("tilaussarjaid", this
						.getTuotantosarjaid());
				tdoc.replaceItemValue("kpl", this.getKpl());
				if (getDeadline() != null) {
					tdoc.replaceItemValue("deadline", session
							.createDateTime(getDeadline()));
				}
				tdoc.replaceItemValue("tuotantopolkuid", this
						.getTuotantopolkuid());
			}
			Vector sM = tdoc.getItemValue("Keskeytykset");
			Vector<String> keskeytykset = new Vector<String>();
			// Kuittauksissa on tuotantosteppien valmistumiskuittaukset
			for (int i = 0; i < sM.size(); i++) {
				String arvo = sM.elementAt(i).toString();
				String[] value_split = arvo.split("\\|");
				if (!getTuotantostepid().equals(value_split[0])) {
					keskeytykset.add(value_split[0] + "|" + value_split[1]);
				}

			}
			tdoc.replaceItemValue("Keskeytykset", keskeytykset);
			tdoc.save(false, false);
			setId(tdoc.getUniversalID());
			setKeskeytetty(null);
			Basics.incinerate(db, haku, tdoc);
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void Ohita() {
		Basics p = new Basics();
		Database db = p.getDatabase();
		try {
			Session session = p.getSession();
			View haku = db.getView("TyotbyOviID");
			Document tdoc = haku.getDocumentByKey(getOviid(), true);
			Date d = new Date();
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm",
					Locale.GERMAN);
			String pv = sdf.format(d);
			if (tdoc == null) {
				tdoc = db.createDocument();
				tdoc.replaceItemValue("Form", "Tyo");
				tdoc.replaceItemValue("OviID", getOviid());
				tdoc.replaceItemValue("TilausID", getTilausid());

				tdoc.replaceItemValue("nro", this.getOvinumero());
				tdoc.replaceItemValue("tilaussarjaid", this
						.getTuotantosarjaid());
				tdoc.replaceItemValue("kpl", this.getKpl());
				if (getDeadline() != null) {
					tdoc.replaceItemValue("deadline", session
							.createDateTime(getDeadline()));
				}
				tdoc.replaceItemValue("tuotantopolkuid", this
						.getTuotantopolkuid());
			}
			Item itm = tdoc.getFirstItem("Ohitukset");
			String txt = getTuotantostepid() + "|" + pv;
			if (itm == null) {
				tdoc.replaceItemValue("Ohitukset", txt);
			} else {
				itm.appendToTextList(txt);
			}

			tdoc.save(false, false);
			setId(tdoc.getUniversalID());
			setOhitettu(d);
			Basics.incinerate(db, haku, tdoc);

		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	public void Peruohitus() {
		Basics p = new Basics();
		Database db = p.getDatabase();
		try {
			Session session = p.getSession();
			View haku = db.getView("TyotbyOviID");
			Document tdoc = haku.getDocumentByKey(getOviid(), true);
			if (tdoc == null) {
				tdoc = db.createDocument();
				tdoc.replaceItemValue("Form", "Tyo");
				tdoc.replaceItemValue("OviID", getOviid());
				tdoc.replaceItemValue("TilausID", getTilausid());

				tdoc.replaceItemValue("nro", this.getOvinumero());
				tdoc.replaceItemValue("tilaussarjaid", this
						.getTuotantosarjaid());
				tdoc.replaceItemValue("kpl", this.getKpl());
				if (getDeadline() != null) {
					tdoc.replaceItemValue("deadline", session
							.createDateTime(getDeadline()));
				}
				tdoc.replaceItemValue("tuotantopolkuid", this
						.getTuotantopolkuid());
			}
			Vector sM = tdoc.getItemValue("Ohitukset");
			Vector<String> ohitukset = new Vector<String>();
			// Kuittauksissa on tuotantosteppien valmistumiskuittaukset
			for (int i = 0; i < sM.size(); i++) {
				String arvo = sM.elementAt(i).toString();
				String[] value_split = arvo.split("\\|");
				if (!getTuotantostepid().equals(value_split[0])) {
					ohitukset.add(value_split[0] + "|" + value_split[1]);
				}

			}
			tdoc.replaceItemValue("Ohitukset", ohitukset);
			tdoc.save(false, false);
			setId(tdoc.getUniversalID());
			setOhitettu(null);
			Basics.incinerate(db, haku, tdoc);
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}


	public boolean peru_viivakoodilla_yksi_ovi(Document tdoc,Tuotannonohjaus_cacheton toc, Session session, String kone) {

		try {
			if (this.getValmiina_kpl() > 0) {
				if ("Valmis".equals(this.getTila())) {
					if(this.getKpl() < 2){
						Tuotannonohjaus_cacheton.tallenna_kuittaus_lokiin(this, -1, kone);
						this.Perukuittaus_viivakoodilla(tdoc, session);
					}
					else if(this.getKpl() > 1){
						this.Perukuittaus_viivakoodilla(tdoc, session);
						return this.Kuittaa_osittainen_viivakoodilla(tdoc,-1,true,kone);
					}
				}
				else{
					return this.Kuittaa_osittainen_viivakoodilla(tdoc,-1,false,kone);
				}
				
			} 
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return false;
	}

	public boolean kuittaa_viivakoodilla_yksi_ovi(Document tdoc,Tuotannonohjaus_cacheton toc,String kone, boolean kuittaa_koko_rivi_valmiiksi) {

		try {
			if (!kuittaa_koko_rivi_valmiiksi && this.getValmiina_kpl() < kpl - 1) {
				return this.Kuittaa_osittainen_viivakoodilla(tdoc,1,false,kone);
			} else {
				return this.Kuittaa_viivakoodilla(tdoc,toc,kone,true);
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return false;
	}


	public void Kuittaa() {
		Basics perus = new Basics();
		Session session = perus.getSession();
		String uname = "";
		try {
			uname = session.createName(session.getEffectiveUserName())
					.getCommon();
		} catch (Exception e) {

		}
		Kuittaa(uname);
	}

	public void Kuittaa(String kuittaaja) {
		Kuittaa(kuittaaja, "");
	}

	public boolean Kuittaa(String kuittaaja, String kone) {
		boolean return_value = false;
		kuittaaja = "-";
		if (kuittaaja == null || "".equals(kuittaaja)) {
			// ei kuitata, jos kuittaaja puuttuu
			return false;
		}
		Basics p = new Basics();
		Database db = p.getDatabase();
		try {

			Tuotannonohjaus to = (Tuotannonohjaus) FacesContext
					.getCurrentInstance().getApplication()
					.getVariableResolver().resolveVariable(
							FacesContext.getCurrentInstance(), "To");

			Session session = p.getSession();
			View haku = db.getView("TyotbyOviID");
			Document tdoc = haku.getDocumentByKey(getOviid(), true);
			Date d = new Date();
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm",
					Locale.GERMAN);
			String pv = sdf.format(d);
			if (tdoc == null) {
				tdoc = db.createDocument();
				tdoc.replaceItemValue("Form", "Tyo");
				tdoc.replaceItemValue("OviID", getOviid());
				tdoc.replaceItemValue("TilausID", getTilausid());

				tdoc.replaceItemValue("nro", this.getOvinumero());
				tdoc.replaceItemValue("tilaussarjaid", this
						.getTuotantosarjaid());
				tdoc.replaceItemValue("kpl", this.getKpl());
				if (getDeadline() != null) {
					tdoc.replaceItemValue("deadline", session
							.createDateTime(getDeadline()));
				}
				tdoc.replaceItemValue("tuotantopolkuid", this
						.getTuotantopolkuid());
			}
			Item itm = tdoc.getFirstItem("Kuittaukset");
			String txt = getTuotantostepid() + "|" + pv + "|" + kuittaaja + "|"
			+ kone;
			if (itm == null) {
				tdoc.replaceItemValue("Kuittaukset", txt);
				itm = tdoc.getFirstItem("Kuittaukset");
			} else {
				itm.appendToTextList(txt);
			}
			List<String> seuraavan_stepin_idt = new Vector<String>();
			if (to.getTuotantopolut().get(this.getTuotantopolkuid()) != null) {
				List<Tuotantostep> steplista = new Vector<Tuotantostep>();
				for (String key : to.getTuotantopolut().get(
						this.getTuotantopolkuid()).getStepit().keySet()) {
					Tuotantostep st = to.getTuotantopolut().get(
							this.getTuotantopolkuid()).getStepit().get(key);
					steplista.add(st);
				}
				boolean pysahdy = false;
				int pysahtymisindeksi = 0;
				for (Tuotantostep step : steplista) {
					if (pysahdy) {
						pysahtymisindeksi = (int) step.getJarjestys();
						break;
					}
					if (step.getId().equals(getTuotantostepid())) {
						pysahdy = true;
					}
				}
				for (Tuotantostep step : steplista) {
					if (Math.abs(step.getJarjestys() - pysahtymisindeksi) < 0.1) {
						seuraavan_stepin_idt.add(step.getId());
					}
				}
				Collections.sort(steplista,
						Tuotannonohjaus.TUOTANTOSTEPVERTAILU);
			}
			tdoc.replaceItemValue("seuraavan_stepin_idt", seuraavan_stepin_idt);
			for (Solutyo st : to.getTyot()) {
				if (st.getOviid().equals(this.getOviid())
						&& seuraavan_stepin_idt
								.contains(st.getTuotantostepid())) {
					st.setSeuraavan_stepin_idt(seuraavan_stepin_idt);
				}
			}
			tdoc.replaceItemValue("Kommentit", getKommentit());
			setKuitattu(d);
			setKuittaaja(kuittaaja);
			setKone(kone);
			setTila("Valmis");

			if (isKuittausvaihe()) {
				double vaihejarjestys = 0.0;
				Tuotantostep ts = to.haeTuotantostep(getTuotantostepid());
				if (ts != null) {
					vaihejarjestys = ts.getJarjestys();
				}

				List<Solutyo> styot = to.eratyot(getOviid());
				for (Solutyo st : styot) {
					if (st.getKuitattu() == null) {
						// kuitataan vain tuotantostepeiss‰ edelt‰v‰t tyˆvaiheet
						double vaihe2jarjestys = 0.0;
						Tuotantostep ts2 = to.haeTuotantostep(st
								.getTuotantostepid());
						if (ts2 != null) {
							vaihe2jarjestys = ts2.getJarjestys();
						}
						if (vaihejarjestys >= vaihe2jarjestys) {
							st.setKuitattu(getKuitattu());
							st.setTila("Valmis");
							st.setKuittaaja(getKuittaaja());
							String kuittausteksti = st.getTuotantostepid()
									+ "|" + pv + "|" + kuittaaja;
							itm.appendToTextList(kuittausteksti);
						}
					}
				}
			}
			
			
			tdoc.save(false, false);
			return_value = true;
			setId(tdoc.getUniversalID());

			Basics.incinerate(db, haku, tdoc);

		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return return_value;
	}

	public boolean Kuittaa_viivakoodilla(Document tdoc, Tuotannonohjaus_cacheton toc,String kone, boolean tallenna_loki) {

		if(tallenna_loki){
			Tuotannonohjaus_cacheton.tallenna_kuittaus_lokiin(this, this.getKpl() - this.getValmiina_kpl(), kone);
		}
		boolean return_value = false;
		String kuittaaja = "-";
		String tilaussarjaid = null;
		String tyopisteid = null;
		if (kuittaaja == null || "".equals(kuittaaja)) {
			// ei kuitata, jos kuittaaja puuttuu
			return false;
		}
		try {

//			Tuotannonohjaus to = (Tuotannonohjaus) FacesContext
//					.getCurrentInstance().getApplication()
//					.getVariableResolver().resolveVariable(
//							FacesContext.getCurrentInstance(), "To");
			Date d = new Date();
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm",
					Locale.GERMAN);
			String pv = sdf.format(d);

			Item itm = tdoc.getFirstItem("Kuittaukset");
			String txt = getTuotantostepid() + "|" + pv + "|" + kuittaaja + "|"
					+ kone;
			if (itm == null) {
				tdoc.replaceItemValue("Kuittaukset", txt);
				itm = tdoc.getFirstItem("Kuittaukset");
			} else {
				itm.appendToTextList(txt);
			}
			List<String> seuraavan_stepin_idt = new Vector<String>();
			if (toc.getTuotantopolut().get(this.getTuotantopolkuid()) != null) {
				List<Tuotantostep> steplista = new Vector<Tuotantostep>();
				for (String key : toc.getTuotantopolut().get(
						this.getTuotantopolkuid()).getStepit().keySet()) {
					Tuotantostep st = toc.getTuotantopolut().get(
							this.getTuotantopolkuid()).getStepit().get(key);
					steplista.add(st);
				}
				boolean pysahdy = false;
				int pysahtymisindeksi = 0;
				for (Tuotantostep step : steplista) {
					if (pysahdy) {
						pysahtymisindeksi = (int) step.getJarjestys();
						break;
					}
					if (step.getId().equals(getTuotantostepid())) {
						tyopisteid = step.getTyopisteid();
						pysahdy = true;
					}
				}
				for (Tuotantostep step : steplista) {
					if (Math.abs(step.getJarjestys() - pysahtymisindeksi) < 0.1) {
						seuraavan_stepin_idt.add(step.getId());
					}
				}
				Collections.sort(steplista,
						Tuotannonohjaus.TUOTANTOSTEPVERTAILU);
			}
			tdoc.replaceItemValue("seuraavan_stepin_idt", seuraavan_stepin_idt);
//			for (Solutyo st : to.getTyot()) {
//				if (st.getOviid().equals(this.getOviid())
//						&& seuraavan_stepin_idt
//								.contains(st.getTuotantostepid())) {
//					st.setSeuraavan_stepin_idt(seuraavan_stepin_idt);
//				}
//			}
			tdoc.replaceItemValue("Kommentit", getKommentit());
			setKuitattu(d);
			setKuittaaja(kuittaaja);
			setKone(kone);
			setTila("Valmis");

//			if (isKuittausvaihe()) {
//				double vaihejarjestys = 0.0;
//				Tuotantostep ts = toc.haeTuotantostep(getTuotantostepid());
//				if (ts != null) {
//					vaihejarjestys = ts.getJarjestys();
//				}
//
//				List<Solutyo> styot = to.eratyot(getOviid());
//				for (Solutyo st : styot) {
//					if (st.getKuitattu() == null) {
//						// kuitataan vain tuotantostepeiss‰ edelt‰v‰t tyˆvaiheet
//						double vaihe2jarjestys = 0.0;
//						Tuotantostep ts2 = toc.haeTuotantostep(st
//								.getTuotantostepid());
//						if (ts2 != null) {
//							vaihe2jarjestys = ts2.getJarjestys();
//						}
//						if (vaihejarjestys >= vaihe2jarjestys) {
//							st.setKuitattu(getKuitattu());
//							st.setTila("Valmis");
//							st.setKuittaaja(getKuittaaja());
//							String kuittausteksti = st.getTuotantostepid()
//									+ "|" + pv + "|" + kuittaaja;
//							itm.appendToTextList(kuittausteksti);
//						}
//					}
//				}
//			}

//			if(kone != null){
//				int kappale = (int)(this.getKpl() - this.getValmiina_kpl());
//				boolean kone_loytyi = false;
//				Vector<String> konetiedot = tdoc.getItemValue("konetiedot");
//				List<String> paivitetyt_konetiedot = new Vector<String>();
//				konetiedot = Tuotannonohjaus.tarkista_multivaluefieldin_tietojen_haku(tdoc, konetiedot, "konetiedot");
//				for(String konerivi :konetiedot){
//					String k = konerivi.substring(0, konerivi.indexOf("|"));
//					if(k.equals(kone)){
//						kone_loytyi = true;
//						String maara = konerivi.substring(konerivi.indexOf("|")+1,konerivi.length());
//						int n = Integer.parseInt(maara);
//						n = n + kappale;
//						paivitetyt_konetiedot.add(kone + "|" + n);
//					}
//					else{
//						paivitetyt_konetiedot.add(konerivi);
//					}
//				}
//				if(!kone_loytyi){
//					paivitetyt_konetiedot.add(kone + "|" + kappale);
//				}
//				tdoc.replaceItemValue("konetiedot", paivitetyt_konetiedot);
//			}

			Calendar cal = Calendar.getInstance();
			String tanaan_string = sdf.format(cal.getTime());
			if(kone != null){
				tdoc.replaceItemValue("kuittauskone", kone);
			}
			tilaussarjaid = tdoc.getItemValueString("tilaussarjaid");
			tdoc.save(false, false);
			return_value = true;

		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return return_value;
	}

	public boolean Kuittaa_osittainen_viivakoodilla(Document tdoc, int kpl, boolean peru_valmiskuittaus,String kone) {

		Tuotannonohjaus_cacheton.tallenna_kuittaus_lokiin(this, kpl, kone);
		String kuittaaja = "-";
		if (kuittaaja == null || "".equals(kuittaaja)) {
			// ei kuitata, jos kuittaaja puuttuu
			return false;
		} 
		try {
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm",
					Locale.GERMAN);
			Calendar cal = Calendar.getInstance();
			String tanaan_string = sdf.format(cal.getTime());
			List<String> paivitetty_valmiina_kpl_lista = new Vector<String>();

			Vector<String> valmiina_kpl_lista = tdoc
					.getItemValue("valmiina_kpl_lista");
			
			valmiina_kpl_lista = Tuotannonohjaus_cacheton
					.tarkista_multivaluefieldin_tietojen_haku(tdoc,
							valmiina_kpl_lista, "valmiina_kpl_lista");

			List<String> paivitetty_osittaiskuittaushistoria = new Vector<String>();
			boolean ei_viela_merkintoja = true;
			Vector<String> osittaiskuittaushistoria = tdoc
			.getItemValue("osittaiskuittaushistoria");
			osittaiskuittaushistoria = Tuotannonohjaus.tarkista_multivaluefieldin_tietojen_haku(tdoc, osittaiskuittaushistoria, "osittaiskuittaushistoria");
			int alaskirjaus = (int) this.getKpl() - 1;
			if(peru_valmiskuittaus){
				//P‰ivitet‰‰n valmiina-kpl-lista
				for (String rivi : valmiina_kpl_lista) {
					String tuotantostepid = rivi.substring(0, rivi.indexOf("|"));
					if (!tuotantostepid.equals(this.getTuotantostepid())){
						paivitetty_valmiina_kpl_lista.add(rivi);
					}
				}
				paivitetty_valmiina_kpl_lista.add(this.getTuotantostepid() + "|" + alaskirjaus + "&" + tanaan_string);

				//P‰ivitet‰‰n osittaiskuittaushistoria
				for (String rivi : paivitetty_osittaiskuittaushistoria) {
					String tuotantostepid = rivi.substring(0, rivi.indexOf("|"));
					if (!tuotantostepid.equals(this.getTuotantostepid())){
						paivitetty_osittaiskuittaushistoria.add(rivi);
					}
				}
				if(kone != null){
					paivitetty_osittaiskuittaushistoria.add(this.getTuotantostepid() + "|" + alaskirjaus + "&" + tanaan_string + "#" + kone);
				}
				else{
					paivitetty_osittaiskuittaushistoria.add(this.getTuotantostepid() + "|" + alaskirjaus + "&" + tanaan_string);
				}
			}
			else{
				paivitetty_osittaiskuittaushistoria = osittaiskuittaushistoria;
				for (String rivi : valmiina_kpl_lista) {
					String tuotantostepid = rivi.substring(0, rivi.indexOf("|"));
					String maara = rivi.substring(rivi.indexOf("|") + 1, rivi.length());
					if(rivi.contains("&")){
						maara = rivi.substring(rivi.indexOf("|") + 1, rivi.indexOf("&"));
					}
					int maarakpl = (int) Double.parseDouble(maara);
					int uusi_maara = maarakpl + kpl;
					if (tuotantostepid.equals(this.getTuotantostepid())) {
						paivitetty_valmiina_kpl_lista.add(this.getTuotantostepid()
								+ "|" + uusi_maara + "&" + tanaan_string);
						ei_viela_merkintoja = false;
					} else {
						paivitetty_valmiina_kpl_lista.add(rivi);
					}
				}
				if (ei_viela_merkintoja) {
					paivitetty_valmiina_kpl_lista.add(this.getTuotantostepid() + "|" + kpl + "&" + tanaan_string);
				}
				if(kone != null){
					paivitetty_osittaiskuittaushistoria.add(this.getTuotantostepid() + "|" + kpl + "&" + tanaan_string + "#" + kone);
					
				}
				else{
					paivitetty_osittaiskuittaushistoria.add(this.getTuotantostepid() + "|" + kpl + "&" + tanaan_string);
					
				}
			}
			tdoc.replaceItemValue("osittaiskuittaushistoria",
					paivitetty_osittaiskuittaushistoria);
			tdoc.replaceItemValue("valmiina_kpl_lista",
					paivitetty_valmiina_kpl_lista);
			setId(tdoc.getUniversalID());
			// this.setValmiina_kpl(this.getValmiina_kpl()+1);
			// tdoc.save(false, false);
			if(kone != null){
				boolean kone_loytyi = false;
				Vector<String> konetiedot = tdoc.getItemValue("konetiedot");
				List<String> paivitetyt_konetiedot = new Vector<String>();
				konetiedot = Tuotannonohjaus.tarkista_multivaluefieldin_tietojen_haku(tdoc, konetiedot, "konetiedot");
				for(String konerivi :konetiedot){
					String k = konerivi.substring(0, konerivi.indexOf("|"));
					if(k.equals(kone)){
						kone_loytyi = true;
						String maara = konerivi.substring(konerivi.indexOf("|")+1,konerivi.length());
						int n = Integer.parseInt(maara);
						n = n + kpl;
						paivitetyt_konetiedot.add(kone + "|" + n);
					}
					else{
						paivitetyt_konetiedot.add(konerivi);
					}
				}
				if(!kone_loytyi){
					paivitetyt_konetiedot.add(kone + "|" + kpl);
				}
				tdoc.replaceItemValue("konetiedot", paivitetyt_konetiedot);
			}
			tdoc.save();
			return true;

		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return false;
	}

	public void Kuittaa_osittainen(String kuittaaja, double valmiina_kpl) {
		Kuittaa_osittainen(kuittaaja, "", valmiina_kpl);
	}

	public boolean Kuittaa_osittainen(String kuittaaja, String kone,
			double valmiina_kpl) {
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm",
				Locale.GERMAN);
		int muutos = (int )(valmiina_kpl - this.getValmiina_kpl());
		Calendar cal = Calendar.getInstance();
		String tanaan_string = sdf.format(cal.getTime());
		kuittaaja = "-";
		if (kuittaaja == null || "".equals(kuittaaja)) {
			// ei kuitata, jos kuittaaja puuttuu
			return false;
		}
		Basics p = new Basics();
		Database db = p.getDatabase();
		try {
			Session session = p.getSession();
			View haku = db.getView("TyotbyOviID");
			Document tdoc = haku.getDocumentByKey(getOviid(), true);
			Date d = new Date();
//			String pv = sdf.format(d);
			if (tdoc == null) {
				tdoc = db.createDocument();
				tdoc.replaceItemValue("Form", "Tyo");
				tdoc.replaceItemValue("OviID", getOviid());
				tdoc.replaceItemValue("TilausID", getTilausid());

				tdoc.replaceItemValue("nro", this.getOvinumero());
				tdoc.replaceItemValue("tilaussarjaid", this
						.getTuotantosarjaid());
				tdoc.replaceItemValue("kpl", this.getKpl());
				if (getDeadline() != null) {
					tdoc.replaceItemValue("deadline", session
							.createDateTime(getDeadline()));
				}
				tdoc.replaceItemValue("tuotantopolkuid", this
						.getTuotantopolkuid());
			}
			// tdoc.replaceItemValue("valmiina_kpl", valmiina_kpl);
			// this.setValmiina_kpl(valmiina_kpl);
			List<String> paivitetty_valmiina_kpl_lista = new Vector<String>();

			Vector<String> valmiina_kpl_lista = tdoc
					.getItemValue("valmiina_kpl_lista");
			// valmiina_kpl_lista.size());
			valmiina_kpl_lista = Tuotannonohjaus_cacheton
			.tarkista_multivaluefieldin_tietojen_haku(tdoc,
					valmiina_kpl_lista, "valmiina_kpl_lista");
			boolean ei_viela_merkintoja = true;
			for (String rivi : valmiina_kpl_lista) {
				String tuotantostepid = rivi.substring(0, rivi.indexOf("|"));
				String maara = rivi.substring(rivi.indexOf("|") + 1, rivi
						.length());
				if(rivi.contains("&")){
					maara = rivi.substring(rivi.indexOf("|") + 1, rivi.indexOf("&"));
				}
				int maarakpl = (int) Double.parseDouble(maara);
				int uusi_maara = (int)valmiina_kpl;
				if (tuotantostepid.equals(this.getTuotantostepid())) {
					paivitetty_valmiina_kpl_lista.add(this.getTuotantostepid()
							+ "|" + uusi_maara + "&" + tanaan_string);
					ei_viela_merkintoja = false;
				} else {
					paivitetty_valmiina_kpl_lista.add(rivi);
				}
			}
			if (ei_viela_merkintoja) {
				paivitetty_valmiina_kpl_lista.add(this.getTuotantostepid()
						+ "|" + valmiina_kpl + "&" + tanaan_string);
			}
			

			Vector<String> osittaiskuittaushistoria = tdoc
			.getItemValue("osittaiskuittaushistoria");
			osittaiskuittaushistoria = Tuotannonohjaus.tarkista_multivaluefieldin_tietojen_haku(tdoc, osittaiskuittaushistoria, "osittaiskuittaushistoria");
			
			osittaiskuittaushistoria.add(this.getTuotantostepid()
					+ "|" + muutos + "&" + tanaan_string);

			tdoc.replaceItemValue("osittaiskuittaushistoria",
					osittaiskuittaushistoria);
			tdoc.replaceItemValue("valmiina_kpl_lista",
					paivitetty_valmiina_kpl_lista);
			setId(tdoc.getUniversalID());
			// this.setValmiina_kpl(this.getValmiina_kpl()+1);
			tdoc.save(false, false);
			setId(tdoc.getUniversalID());

			Basics.incinerate(db, haku, tdoc);
			return true;

		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return false;
	}

	public void Perukuittaus_viivakoodilla(Document tdoc, Session session) {
		try {
			Vector sM = tdoc.getItemValue("Kuittaukset");
			Vector<String> kuittaukset = new Vector<String>();
			// Kuittauksissa on tuotantosteppien valmistumiskuittaukset
			for (int i = 0; i < sM.size(); i++) {
				String arvo = sM.elementAt(i).toString();
				String[] value_split = arvo.split("\\|");
				if (!getTuotantostepid().equals(value_split[0])) {
					// kuittaukset.add(value_split[0]+"|"+ value_split[1]);
					kuittaukset.add(arvo);
				}

			}
			tdoc.replaceItemValue("Kuittaukset", kuittaukset);

			tdoc.replaceItemValue("Kommentit", getKommentit());

			tdoc.replaceItemValue("kuittauskone", "");
			tdoc.save(false, false);
			setId(tdoc.getUniversalID());
			setKuitattu(null);
			setTila("Aloitettu");
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void Perukuittaus() {
		Basics p = new Basics();
		Database db = p.getDatabase();
		try {
			Session session = p.getSession();
			View haku = db.getView("TyotbyOviID");
			Document tdoc = haku.getDocumentByKey(getOviid(), true);
			if (tdoc == null) {
				tdoc = db.createDocument();
				tdoc.replaceItemValue("Form", "Tyo");
				tdoc.replaceItemValue("OviID", getOviid());
				tdoc.replaceItemValue("TilausID", getTilausid());

				tdoc.replaceItemValue("nro", this.getOvinumero());
				tdoc.replaceItemValue("tilaussarjaid", this
						.getTuotantosarjaid());
				tdoc.replaceItemValue("kpl", this.getKpl());
				if (getDeadline() != null) {
					tdoc.replaceItemValue("deadline", session
							.createDateTime(getDeadline()));
				}
				tdoc.replaceItemValue("tuotantopolkuid", this
						.getTuotantopolkuid());
			}
			Vector sM = tdoc.getItemValue("Kuittaukset");
			Vector<String> kuittaukset = new Vector<String>();
			// Kuittauksissa on tuotantosteppien valmistumiskuittaukset
			for (int i = 0; i < sM.size(); i++) {
				String arvo = sM.elementAt(i).toString();
				String[] value_split = arvo.split("\\|");
				if (!getTuotantostepid().equals(value_split[0])) {
					// kuittaukset.add(value_split[0]+"|"+ value_split[1]);
					kuittaukset.add(arvo);
				}

			}
			tdoc.replaceItemValue("Kuittaukset", kuittaukset);

			tdoc.replaceItemValue("Kommentit", getKommentit());

			tdoc.replaceItemValue("kuittauskone", "");
			tdoc.save(false, false);
			setId(tdoc.getUniversalID());
			setKuitattu(null);
			setTila("Aloitettu");
			Basics.incinerate(db, haku, tdoc);
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void Perualoitus() {
		Basics p = new Basics();
		Database db = p.getDatabase();
		try {
			Session session = p.getSession();
			View haku = db.getView("TyotbyOviID");
			Document tdoc = haku.getDocumentByKey(getOviid(), true);
			if (tdoc == null) {
				tdoc = db.createDocument();
				tdoc.replaceItemValue("Form", "Tyo");
				tdoc.replaceItemValue("OviID", getOviid());
				tdoc.replaceItemValue("TilausID", getTilausid());

				tdoc.replaceItemValue("nro", this.getOvinumero());
				tdoc.replaceItemValue("tilaussarjaid", this
						.getTuotantosarjaid());
				tdoc.replaceItemValue("kpl", this.getKpl());
				if (getDeadline() != null) {
					tdoc.replaceItemValue("deadline", session
							.createDateTime(getDeadline()));
				}
				tdoc.replaceItemValue("tuotantopolkuid", this
						.getTuotantopolkuid());
			}
			Vector sM = tdoc.getItemValue("Aloitukset");
			Vector<String> aloitukset = new Vector<String>();
			// Kuittauksissa on tuotantosteppien valmistumiskuittaukset
			for (int i = 0; i < sM.size(); i++) {
				String arvo = sM.elementAt(i).toString();
				String[] value_split = arvo.split("\\|");
				if (!getTuotantostepid().equals(value_split[0])) {
					aloitukset.add(value_split[0] + "|" + value_split[1]);
				}

			}
			tdoc.replaceItemValue("Aloitukset", aloitukset);
			tdoc.replaceItemValue("valmiina_kpl_lista", new Vector<String>());
			tdoc.replaceItemValue("osittaiskuittaushistoria", new Vector<String>());

			tdoc.replaceItemValue("Kommentit", getKommentit());
			tdoc.save(false, false);
			setId(tdoc.getUniversalID());
			setAloitettu(null);
			setTila("");
			Basics.incinerate(db, haku, tdoc);
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void Kuittaasarja(String kuittaaja, String kone) {
		if (!"".equals(getTuotantosarjaid())) {
			Tuotannonohjaus to = (Tuotannonohjaus) FacesContext
					.getCurrentInstance().getApplication()
					.getVariableResolver().resolveVariable(
							FacesContext.getCurrentInstance(), "To");

			for (Solutyo element : to.getTyot()) {
				if (getTuotantosarjaid().equals(element.getTuotantosarjaid())) {
					if (getTuotantostepid().equals(element.getTuotantostepid())) {
						if (element.getKuitattu() == null) {
							if (element == this) {
								element.Kuittaa(kuittaaja, kone);
							} else {
								element.Kuittaa(kuittaaja);
							}

						}
					}

				}

			}
		}
	}

	public void Kuittaatilaus(String kuittaaja) {
		Kuittaatilaus(kuittaaja, "");
	}

	public void Kuittaatilaus(String kuittaaja, String kone) {
		if (!"".equals(getTuotantosarjaid())) {
			Tuotannonohjaus to = (Tuotannonohjaus) FacesContext
					.getCurrentInstance().getApplication()
					.getVariableResolver().resolveVariable(
							FacesContext.getCurrentInstance(), "To");

			for (Solutyo element : to.getTyot()) {
				if (this.getTilausid().equals(element.getTilausid())) {
					if (getTuotantosarjaid().equals(
							element.getTuotantosarjaid())) {
						if (getTuotantostepid().equals(
								element.getTuotantostepid())) {
							if (element.getKuitattu() == null) {
								if (element == this) {
									element.Kuittaa(kuittaaja, kone);
								} else {
									element.Kuittaa(kuittaaja);
								}

							}
						}

					}
				}
			}
		}
	}

	public void Kuittaasarja(String kuittaaja) {
		Kuittaasarja(kuittaaja, "");
	}

	public void Aloitasarja() {
		if (!"".equals(getTuotantosarjaid())) {
			Tuotannonohjaus to = (Tuotannonohjaus) FacesContext
					.getCurrentInstance().getApplication()
					.getVariableResolver().resolveVariable(
							FacesContext.getCurrentInstance(), "To");

			for (Solutyo element : to.getTyot()) {
				if (getTuotantosarjaid().equals(element.getTuotantosarjaid())) {
					if (getTuotantostepid().equals(element.getTuotantostepid())) {
						if (element.getAloitettu() == null) {
							element.Aloita();
						}
					}

				}

			}
		}
	}
	



	public void Aloita(Document tdoc) {
		try {
			Date d = new Date();
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm",
					Locale.GERMAN);
			String pv = sdf.format(d);
			Item itm = tdoc.getFirstItem("Aloitukset");
			String txt = getTuotantostepid() + "|" + pv;
			if (itm == null) {
				tdoc.replaceItemValue("Aloitukset", txt);
			} else {
				itm.appendToTextList(txt);
			}
			setTila("Aloitettu");
			setAloitettu(d);

		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	public void Aloita() {
		Basics p = new Basics();
		Database db = p.getDatabase();
		try {
			Session session = p.getSession();
			View haku = db.getView("TyotbyOviID");
			Document tdoc = haku.getDocumentByKey(getOviid(), true);
			Date d = new Date();
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm",
					Locale.GERMAN);
			String pv = sdf.format(d);
			if (tdoc == null) {
				tdoc = db.createDocument();
				tdoc.replaceItemValue("Form", "Tyo");
				tdoc.replaceItemValue("OviID", this.getOviid());
				tdoc.replaceItemValue("TilausID", this.getTilausid());

				tdoc.replaceItemValue("nro", this.getOvinumero());
				tdoc.replaceItemValue("tilaussarjaid", this
						.getTuotantosarjaid());
				tdoc.replaceItemValue("kpl", this.getKpl());
				if (getDeadline() != null) {
					tdoc.replaceItemValue("deadline", session
							.createDateTime(getDeadline()));
				}
				tdoc.replaceItemValue("tuotantopolkuid", this
						.getTuotantopolkuid());
			}
			Item itm = tdoc.getFirstItem("Aloitukset");
			String txt = getTuotantostepid() + "|" + pv;
			if (itm == null) {
				tdoc.replaceItemValue("Aloitukset", txt);
			} else {
				itm.appendToTextList(txt);
			}
			tdoc.replaceItemValue("Kommentit", getKommentit());
			tdoc.save(false, false);
			setId(tdoc.getUniversalID());
			setTila("Aloitettu");
			setAloitettu(d);

			Basics.incinerate(db, haku, tdoc);

		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	public Solutyo() {
		// TODO Auto-generated constructor stub
		setKpl(1.0);
	}

	public String varikoodi_palautustarkistuksella(Tuotannonohjaus to) {
		if (this.getPalautettu_vaiheeseen() != null) {
			this.setKommentti("Palautettu vaiheesta "
					+ to.haeTuotantostep(this.getPalautettu_vaiheesta()));
			Vector<String> sallitut_vaiheet = to.getPalautusvaiheet(this
					.getPalautettu_vaiheeseen(), this.getTuotantopolkuid());
			if (this.getPalautettu_vaiheeseen()
					.equals(this.getTuotantostepid())) {
				//keltainen;
				return "#ffc107";
			}
			if (this.getPalautettu_vaiheesta().equals(this.getTuotantostepid())) {
				//keltainen;
				return "#ffc107";
			}
			if (!sallitut_vaiheet.contains(this.getTuotantostepid())) {
				//harmaa
				return "lightgrey";
			}
		}
		return varikoodi();
	}


	public Tuotantostep haeTuotantostep(HashMap<String,Tuotantopolku> tuotantopolut, String stepid) {
		Tuotantostep rett = null;
		if ("".equals(stepid) || stepid == null) {
			return rett;
		}
		for (String avain : tuotantopolut.keySet()) {
			Tuotantopolku tep = tuotantopolut.get(avain);
			if (tep.getStepit().containsKey(stepid)) {
				return tep.getStepit().get(stepid);
			}
		}
		return rett;
	}

	public static Vector<String> getPalautusvaiheet(HashMap<String,Tuotantopolku> tuotantopolut, String tuotantostepid,
			String tuotantopolkuid) {
		Vector<String> ret = new Vector<String>();
		Tuotantopolku tp = tuotantopolut.get(tuotantopolkuid);
		String steppi = tuotantostepid;
		double jarjestys = 0;
		if (tp.getStepit().containsKey(steppi)) {
			Tuotantostep ts = tp.getStepit().get(steppi);
			jarjestys = ts.getJarjestys();
		}
		for (String stepid : tp.getStepit().keySet()) {
			Tuotantostep ts = tp.getStepit().get(stepid);
			if (ts != null) {
				if (ts.getJarjestys() < jarjestys) {
					ret.add(ts.getId());
				}
			}

		}

		return ret;
	}

	public String varikoodi_palautustarkistuksella2(Tilauskanta tk) {
		if (this.getPalautettu_vaiheeseen() != null) {
			this.setKommentti("Palautettu vaiheesta "
					+ haeTuotantostep(tk.getTuotantopolut(), this.getPalautettu_vaiheesta()));
			Vector<String> sallitut_vaiheet = getPalautusvaiheet(tk.getTuotantopolut(), this
					.getPalautettu_vaiheeseen(), this.getTuotantopolkuid());
			if (this.getPalautettu_vaiheeseen()
					.equals(this.getTuotantostepid())) {
				//keltainen;
				return "#ffc107";
			}
			if (this.getPalautettu_vaiheesta().equals(this.getTuotantostepid())) {
				//keltainen;
				return "#ffc107";
			}
			if (!sallitut_vaiheet.contains(this.getTuotantostepid())) {
				//harmaa
				return "lightgrey";
			}
		}
		return varikoodi();
	}

	public String varikoodi() {
		if (getKuitattu() != null) {
			//vihre‰
			return "#2ea630";
		}
		if (getKeskeytetty() != null) {
			//punainen;
			return "#ff0000";
		}

		if (getAloitettu() != null) {
			//harmaa
			return "lightgrey";
		} else {
			if (this.isMyohassa()) {
				//oranssi
				return "#fc8712";
			}
			//sininen
			return "#6e94ff";
		}

	}

	public Date getKuitattu() {
		return kuitattu;
	}

	public void setKuitattu(Date kuitattu) {
		this.kuitattu = kuitattu;
	}

	public double getKesto() {
		return kesto;
	}

	public void setKesto(double kesto) {
		this.kesto = kesto;
	}

	public Date getDeadline() {
		return deadline;
	}

	public void setDeadline(Date deadline) {
		this.deadline = deadline;
	}

	public String getTilausid() {
		if (tilausid == null) {
			tilausid = "";
		}
		return tilausid;
	}

	public void setTilausid(String tilausid) {
		this.tilausid = tilausid;
	}

	public String getTyopisteid() {
		if (tyopisteid == null) {
			tyopisteid = "";
		}
		return tyopisteid;
	}

	public void setTyopisteid(String tyopisteid) {
		this.tyopisteid = tyopisteid;
	}

	public String getTuotantopolkuid() {
		if (tuotantopolkuid == null) {
			tuotantopolkuid = "";
		}
		return tuotantopolkuid;
	}

	public void setTuotantopolkuid(String tuotantopolkuid) {
		this.tuotantopolkuid = tuotantopolkuid;
	}

	public String getVko() {
		if (vko == null) {
			vko = "";
		}
		return vko;
	}

	public void setVko(String vko) {
		this.vko = vko;
	}

	public String getTuotantostepid() {
		if (tuotantostepid == null) {
			tuotantostepid = "";
		}
		return tuotantostepid;
	}

	public void setTuotantostepid(String tuotantostepid) {
		this.tuotantostepid = tuotantostepid;
	}

	public String getEra() {
		if (era == null) {
			era = "";
		}
		return era;
	}

	public void setEra(String era) {
		this.era = era;
	}

	public Date getVahvistettu() {
		return vahvistettu;
	}

	public void setVahvistettu(Date vahvistettu) {
		this.vahvistettu = vahvistettu;
	}

	public String getTila() {
		if (tila == null) {
			tila = "";
		}
		return tila;
	}

	public void setTila(String tila) {
		this.tila = tila;
	}

	public Date getAloitettu() {
		return aloitettu;
	}

	public void setAloitettu(Date aloitettu) {
		this.aloitettu = aloitettu;
	}

	public int getJarjestys() {
		return jarjestys;
	}

	public Date getKeskeytetty() {
		return keskeytetty;
	}

	public void setKeskeytetty(Date keskeytetty) {
		this.keskeytetty = keskeytetty;
	}

	public void setJarjestys(int jarjestys) {
		this.jarjestys = jarjestys;
	}

	public Date getTmpvahvistettu() {
		if (tmpvahvistettu == null) {
			tmpvahvistettu = getVahvistettu();
		}
		if (tmpvahvistettu == null) {
			tmpvahvistettu = getDeadline();
		}
		return tmpvahvistettu;
	}

	public void setTmpvahvistettu(Date tmpvahvistettu) {
		this.tmpvahvistettu = tmpvahvistettu;
	}

	public String getId() {
		if (id == null) {
			id = "";
		}
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public boolean isKuittausvaihe() {
		return kuittausvaihe;
	}

	public void setKuittausvaihe(boolean kuittausvaihe) {
		this.kuittausvaihe = kuittausvaihe;
	}

	public Date getOhitettu() {
		return ohitettu;
	}

	public void setOhitettu(Date ohitettu) {
		this.ohitettu = ohitettu;
	}

	public String getOvinumero() {
		if (ovinumero == null) {
			ovinumero = "";
		}
		return ovinumero;
	}

	public void setOvinumero(String ovinumero) {
		this.ovinumero = ovinumero;
	}

	public double getKpl() {
		return kpl;
	}

	public void setKpl(double kpl) {
		this.kpl = kpl;
	}

	public String getOviid() {
		if (oviid == null) {
			oviid = "";
		}
		return oviid;
	}

	public void setOviid(String oviid) {
		this.oviid = oviid;
	}

	public String getTuotantosarjaid() {
		if (tuotantosarjaid == null) {
			tuotantosarjaid = "";
		}
		return tuotantosarjaid;
	}

	public void setTuotantosarjaid(String tuotantosarjaid) {
		this.tuotantosarjaid = tuotantosarjaid;
	}

	public String getKommentti() {
		if (kommentti == null) {
			kommentti = "";
		}
		return kommentti;
	}

	public void setKommentti(String kommentti) {
		this.kommentti = kommentti;
	}

	public String getNimikirjaimet() {
		if (nimikirjaimet == null) {
			nimikirjaimet = "";
		}
		return nimikirjaimet;
	}

	public void setNimikirjaimet(String nimikirjaimet) {
		this.nimikirjaimet = nimikirjaimet;
	}

	public Vector<String> getKommentit() {
		if (kommentit == null) {
			kommentit = new Vector<String>();
		}
		return kommentit;
	}

	public void setKommentit(Vector<String> kommentit) {
		this.kommentit = kommentit;
	}

	public void lisaaKommentti(String nimikirjaimet) {
		// nimikirjaimet = getNimikirjaimet();
		if (!"".equals(nimikirjaimet) && nimikirjaimet != null) {
			if (!"".equals(getKommentti())) {
				SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm");
				Calendar ny = Calendar.getInstance();
				String txt = sdf.format(ny.getTime()) + " " + nimikirjaimet
						+ ": " + getKommentti();
				setKommentti("");
				setNimikirjaimet("");
				getKommentit().add(txt);
				Basics p = new Basics();
				Database db = p.getDatabase();
				try {
					Session session = p.getSession();
					View haku = db.getView("TyotbyOviID");
					Document tdoc = haku.getDocumentByKey(getOviid(), true);
					if (tdoc == null) {
						tdoc = db.createDocument();
						tdoc.replaceItemValue("Form", "Tyo");
						tdoc.replaceItemValue("OviID", getOviid());
						tdoc.replaceItemValue("TilausID", getTilausid());

						tdoc.replaceItemValue("nro", this.getOvinumero());
						tdoc.replaceItemValue("tilaussarjaid", this
								.getTuotantosarjaid());
						tdoc.replaceItemValue("kpl", this.getKpl());
						if (getDeadline() != null) {
							tdoc.replaceItemValue("deadline", session
									.createDateTime(getDeadline()));
						}
						tdoc.replaceItemValue("tuotantopolkuid", this
								.getTuotantopolkuid());
					}

					Vector<String> tallennettava_lista = new Vector<String>();
					for (String s : getKommentit()) {
						tallennettava_lista.add(s);
					}
					tdoc.replaceItemValue("Kommentit", tallennettava_lista);
					tdoc.save(false, false);
					setId(tdoc.getUniversalID());

					Basics.incinerate(db, haku, tdoc);

				} catch (NotesException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
		}
	}

	public boolean isMyohassa() {
		return myohassa;
	}

	public void setMyohassa(boolean myohassa) {
		this.myohassa = myohassa;
	}

	public String getKuvaus() {
		if (kuvaus == null) {
			kuvaus = "";
		}
		return kuvaus;
	}

	public void setKuvaus(String kuvaus) {
		this.kuvaus = kuvaus;
	}

	public String getKuittaaja() {
		if (kuittaaja == null) {
			kuittaaja = "";
		}
		return kuittaaja;
	}

	public void setKuittaaja(String kuittaaja) {
		this.kuittaaja = kuittaaja;
	}

	public String getKone() {
		if (kone == null) {
			kone = "";
		}
		return kone;
	}

	public void setKone(String kone) {
		this.kone = kone;
	}

	public boolean isTmpnaytapalautus() {
		return tmpnaytapalautus;
	}

	public void setTmpnaytapalautus(boolean tmpnaytapalautus) {
		this.tmpnaytapalautus = tmpnaytapalautus;
	}

	public double haeKpl() {
		return this.haeKpl(this.getKpl());
	}
	public double haeKpl(double kpl) {
		if("117ACFED7AA7EA0CC22584D5002EF93B".equals(this.getTyopisteid())){
			//CNC-heloituksella karmeilla kpl*3
			if(this.getOviid().contains("karmi")){
				return 3*kpl;
			}
			//CNC-heloituksella poa-ovilla kpl*3
			else if(
					"E5185409E86CB9C0C22584D5002C8196".equals(this.getTuotantopolkuid())
					||
					"95F77BC88FF0B5EEC225856500283761".equals(this.getTuotantopolkuid())
			){
				//Pariovilla kerrotaan p‰ivitt‰isseurantaa varten kappalem‰‰r‰ kahdella
				//Karmeilla ja kynnyksell‰ ei tarvitse
				if(!this.getOviid().contains("kynnys") && !this.getOviid().contains("karmi")){
					if("Tasajakoinen pariovi".equals(this.getPariovi())){
						return 2*kpl;
					}
					if("Levikkeellinen pariovi".equals(this.getPariovi())){
						return 2*kpl;
					}
				}
			}
		}
		//Pariovilla kerrotaan p‰ivitt‰isseurantaa varten kappalem‰‰r‰ kahdella
		//Karmeilla ja kynnyksell‰ ei tarvitse
		else if(!this.getOviid().contains("kynnys") && !this.getOviid().contains("karmi")){
			if("Tasajakoinen pariovi".equals(this.getPariovi())){
				return 2*kpl;
			}
			if("Levikkeellinen pariovi".equals(this.getPariovi())){
				return 2*kpl;
			}
		}
		return kpl;
	}

}
