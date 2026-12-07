package fi.edux;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.TreeMap;
import java.util.LinkedHashMap;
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

public class Reklamaatio implements Serializable {
	private static final long serialVersionUID = 1L;
	private String id;
	private Date pvm;
	private double kpl;
	private double hinta;
	private String palautusvaiheid;
	private String tuotantopolkuid;
	private String syy;
	private String syy2;
	private String palauttaja;
	private String oviid;
	private String palautettuvaiheesta;
	private String tilausid;
	private HashMap<String, String> kuittaukset;
	private String ovinumero;
	private Date valmis;
	private String sarjaid;
	private List<String> kommentit;
	private String viimeisin_kuittaus;
	private String sarjan_nimi;
	private String parioven_puoli;
	private String reklamaatioid;

	// --- Korjaava toimenpide (auditointi, ISO 9001 10.2) ---
	private String toimenpide;
	private String toimenpide_vastuu;
	private String toimenpide_status;
	private Date toimenpide_tavoite;
	private String vaikuttavuus;
	private Date vaikuttavuus_pvm;
	private String vaikuttavuus_kuittaaja;

	public static final String STATUS_AVOIN = "Avoin";
	public static final String STATUS_EI_TOIMENPIDETTA = "Ei edellyt\u00e4 toimenpidett\u00e4";
	public static final String STATUS_TEHTY = "Toimenpide tehty";
	public static final String STATUS_TODENNETTU = "Vaikuttavuus todennettu";

	public String getReklamaatioid() {
		return reklamaatioid;
	}

	public void setReklamaatioid(String reklamaatioid) {
		this.reklamaatioid = reklamaatioid;
	}

	public String getParioven_puoli() {
		return parioven_puoli;
	}

	public void setParioven_puoli(String parioven_puoli) {
		this.parioven_puoli = parioven_puoli;
	}

	public String getSarjan_nimi() {
		return sarjan_nimi;
	}

	public void setSarjan_nimi(String sarjan_nimi) {
		this.sarjan_nimi = sarjan_nimi;
	}

	public List<String> getKommentit() {
		if(kommentit == null){
			kommentit = new Vector<String>();
		}
		return kommentit;
	}

	public void setKommentit(List<String> kommentit) {
		this.kommentit = kommentit;
	}

	public void lisaa_kommentti(String kommentti, Tuotannonohjaus to) {
		try {
			if(!"".equals(kommentti)){

//				LinkedHashMap<String, Tyopiste> tyovaihemap = new LinkedHashMap<String, Tyopiste>();
//
//				for (String key : to.getTyopisteet().keySet()) {
//					Tyopiste tp = to.getTyopisteet().get(key);
//					tyovaihemap.putAll(tp.get);
//				}

				Tyopiste ts = to.getTyopisteet().get(to.getValittupiste());
				String tyopiste = "työpisteen nimi puuttuu";
				if (ts != null) {
					tyopiste = ts.getNimi();
				}
				
				SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm");
				Calendar ny = Calendar.getInstance();
				String txt = sdf.format(ny.getTime()) + " " + tyopiste + ": " + kommentti;
				
				Basics perus = new Basics();
				Database db = perus.getDatabase();
				Document rekdoc = db.getDocumentByUNID(this.getId());
				Vector<String> kommentit = rekdoc.getItemValue("kommentit");
				kommentit = to.tarkista_multivaluefieldin_tietojen_haku(rekdoc, kommentit, "kommentit");
				kommentit.add(txt);
				rekdoc.replaceItemValue("kommentit", kommentit);
				this.setKommentit(kommentit);
				rekdoc.save();
				Basics.incinerate(rekdoc,db);
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void lisaa_kommentti(String kommentti, Tuotannonohjaus_cacheton to,String valittu_piste) {
		try {
			if(!"".equals(kommentti)){

//				LinkedHashMap<String, Tyopiste> tyovaihemap = new LinkedHashMap<String, Tyopiste>();
//
//				for (String key : to.getTyopisteet().keySet()) {
//					Tyopiste tp = to.getTyopisteet().get(key);
//					tyovaihemap.putAll(tp.get);
//				}

				Tyopiste ts = to.getTyopisteet().get(valittu_piste);
				String tyopiste = "työpisteen nimi puuttuu";
				if (ts != null) {
					tyopiste = ts.getNimi();
				}
				
				SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm");
				Calendar ny = Calendar.getInstance();
				String txt = sdf.format(ny.getTime()) + " " + tyopiste + ": " + kommentti;
				
				Basics perus = new Basics();
				Database db = perus.getDatabase();
				Document rekdoc = db.getDocumentByUNID(this.getId());
				Vector<String> kommentit = rekdoc.getItemValue("kommentit");
				kommentit = to.tarkista_multivaluefieldin_tietojen_haku(rekdoc, kommentit, "kommentit");
				kommentit.add(txt);
				rekdoc.replaceItemValue("kommentit", kommentit);
				this.setKommentit(kommentit);
				rekdoc.save();
				Basics.incinerate(rekdoc,db);
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public String getViimeisin_kuittaus() {
		return viimeisin_kuittaus;
	}

	public List<String> kuittauslista(Tuotannonohjaus to) {
		LinkedHashMap<String, Tuotantostep> tuotantostepmap = new LinkedHashMap<String, Tuotantostep>();

		for (String key : to.getTuotantopolut().keySet()) {
			Tuotantopolku tp = to.getTuotantopolut().get(key);
			tuotantostepmap.putAll(tp.getStepit());
		}
		TreeMap<Integer, List<String>> listat_jarjestyksessa = new TreeMap<Integer, List<String>>();

		List<String> lista = new Vector<String>();
//		lista.add("Vaadittavat kuittaukset: ");
		for (String key : this.getKuittaukset().keySet()) {
			Tuotantostep ts = tuotantostepmap.get(key);
			String tyopiste = "työpisteen nimi puuttuu";
			if (ts != null) {
				tyopiste = ts.getOtsikko();

				int jarjestysnumero = (int) (ts.getJarjestys() * 10);
				String aika = this.getKuittaukset().get(key);
				List<String> a = listat_jarjestyksessa.get(jarjestysnumero);
				if (a == null) {
					a = new Vector<String>();
				}
				if ("".equals(aika)) {
					// lista.add(tyopiste + " (kuittaus puuttuu)");
					a.add(tyopiste + " (kuittaus puuttuu)");
				} else {
					// lista.add(tyopiste + " (kuitattu " + aika + ")");
					a.add(tyopiste + " (kuitattu " + aika + ")");
				}
				listat_jarjestyksessa.put(jarjestysnumero, a);
			}
		}
		for (int key : listat_jarjestyksessa.keySet()) {
			lista.addAll(listat_jarjestyksessa.get(key));
		}
		return lista;
	}

	public List<String> kuittauslista(Tuotannonohjaus_cacheton to) {
		LinkedHashMap<String, Tuotantostep> tuotantostepmap = new LinkedHashMap<String, Tuotantostep>();

		for (String key : to.getTuotantopolut().keySet()) {
			Tuotantopolku tp = to.getTuotantopolut().get(key);
			tuotantostepmap.putAll(tp.getStepit());
		}
		TreeMap<Integer, List<String>> listat_jarjestyksessa = new TreeMap<Integer, List<String>>();

		List<String> lista = new Vector<String>();
//		lista.add("Vaadittavat kuittaukset: ");
		for (String key : this.getKuittaukset().keySet()) {
			Tuotantostep ts = tuotantostepmap.get(key);
			String tyopiste = "työpisteen nimi puuttuu";
			if (ts != null) {
				tyopiste = ts.getOtsikko();

				int jarjestysnumero = (int) (ts.getJarjestys() * 10);
				String aika = this.getKuittaukset().get(key);
				List<String> a = listat_jarjestyksessa.get(jarjestysnumero);
				if (a == null) {
					a = new Vector<String>();
				}
				if ("".equals(aika)) {
					// lista.add(tyopiste + " (kuittaus puuttuu)");
					a.add(tyopiste + " (kuittaus puuttuu)");
				} else {
					// lista.add(tyopiste + " (kuitattu " + aika + ")");
					a.add(tyopiste + " (kuitattu " + aika + ")");
				}
				listat_jarjestyksessa.put(jarjestysnumero, a);
			}
		}
		for (int key : listat_jarjestyksessa.keySet()) {
			lista.addAll(listat_jarjestyksessa.get(key));
		}
		return lista;
	}

	public void setViimeisin_kuittaus(String viimeisin_kuittaus) {
		this.viimeisin_kuittaus = viimeisin_kuittaus;
	}

	public String hae_valmisaika() {
		try {
			List<String> kuittaus_array = Tyoaikaraportti.split(this
					.getViimeisin_kuittaus(), "|");
			if (kuittaus_array.size() > 1) {
				String aikastring = kuittaus_array.get(1);
				return aikastring;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	public String hae_viikko() {

		if (this.getPvm() != null) {
			Date aika = this.getPvm();
			Calendar cal = Calendar.getInstance();
			cal.setTime(aika);
			int viikko = cal.get(Calendar.WEEK_OF_YEAR);
			int vuosi = cal.get(Calendar.YEAR);
			if (2021 == cal.get(Calendar.YEAR)) {
				viikko = viikko - 1;
			}
			return vuosi + "/" + viikko;
		}
		return null;
	}

	public void tallenna_hinta() {
		try {
			Basics perus = new Basics();
			Database db = perus.getDatabase();
			Document doc = db.getDocumentByUNID(this.getId());
			if (doc != null) {
				doc.replaceItemValue("hinta", this.getHinta());
				doc.save();
				doc.recycle();
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	/**
	 * Tallentaa korjaavan toimenpiteen tiedot reklamaatiodokumenttiin.
	 * Kun status asetetaan "Vaikuttavuus todennettu" -tilaan ensimm\u00e4ist\u00e4
	 * kertaa, leimataan todennuspvm ja kuittaaja automaattisesti.
	 */
	public void tallenna_toimenpide() {
		try {
			Basics perus = new Basics();
			Session session = perus.getSession();
			Database db = perus.getDatabase();
			Document doc = db.getDocumentByUNID(this.getId());
			if (doc != null) {
				doc.replaceItemValue("Toimenpide", this.getToimenpide());
				doc.replaceItemValue("Toimenpide_vastuu", this
						.getToimenpide_vastuu());
				doc.replaceItemValue("Toimenpide_status", this
						.getToimenpide_status());
				if (this.getToimenpide_tavoite() != null) {
					doc.replaceItemValue("Toimenpide_tavoite", session
							.createDateTime(this.getToimenpide_tavoite()));
				} else {
					doc.replaceItemValue("Toimenpide_tavoite", "");
				}
				doc.replaceItemValue("Vaikuttavuus", this.getVaikuttavuus());
				if (STATUS_TODENNETTU.equals(this.getToimenpide_status())) {
					if (this.getVaikuttavuus_pvm() == null) {
						Date nyt = new Date();
						String kuittaaja = session.createName(
								session.getEffectiveUserName()).getCommon();
						this.setVaikuttavuus_pvm(nyt);
						this.setVaikuttavuus_kuittaaja(kuittaaja);
						doc.replaceItemValue("Vaikuttavuus_pvm", session
								.createDateTime(nyt));
						doc.replaceItemValue("Vaikuttavuus_kuittaaja",
								kuittaaja);
					}
				} else {
					// status palautettu taaksep\u00e4in -> nollataan todennus
					this.setVaikuttavuus_pvm(null);
					this.setVaikuttavuus_kuittaaja("");
					doc.replaceItemValue("Vaikuttavuus_pvm", "");
					doc.replaceItemValue("Vaikuttavuus_kuittaaja", "");
				}
				doc.save();
				doc.recycle();
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	/** Statusvalikko XPagen comboboxille. */
	public static List<String> toimenpide_statuslista() {
		return Arrays.asList(STATUS_AVOIN, STATUS_EI_TOIMENPIDETTA,
				STATUS_TEHTY, STATUS_TODENNETTU);
	}

	/** Lyhyt tilanneteksti taulukon soluun. */
	public String hae_toimenpide_tilanne() {
		String status = this.getToimenpide_status();
		if (STATUS_TODENNETTU.equals(status)
				&& this.getVaikuttavuus_pvm() != null) {
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
			return status + " " + sdf.format(this.getVaikuttavuus_pvm());
		}
		return status;
	}

	public Reklamaatio() {

	}

	public Reklamaatio(Document doc) {
		try {
			setReklamaatioid(doc.getItemValueString("id"));
			setId(doc.getUniversalID());
			setKpl(doc.getItemValueDouble("Kpl"));
			setOviid(doc.getItemValueString("OviID"));
			setPalautusvaiheid(doc.getItemValueString("VaiheID"));
			setTuotantopolkuid(doc.getItemValueString("TuotantopolkuID"));
			setSyy(doc.getItemValueString("Syy"));
			setSyy2(doc.getItemValueString("Syy2"));                       // UUSI
			setParioven_puoli(doc.getItemValueString("parioven_puoli"));   // UUSI
			setPalauttaja(doc.getItemValueString("Palauttaja"));
			setTilausid(doc.getItemValueString("TilausID"));
			setOvinumero(doc.getItemValueString("Ovinumero"));
			setPalautettuvaiheesta(doc
					.getItemValueString("Palautettuvaiheesta"));
			setPvm(Basics.KenttatoDate(doc, "Pvm"));
			setValmis(Basics.KenttatoDate(doc, "ValmisPvm"));
			setSarjaid(doc.getItemValueString("SarjaID"));
			this.setHinta(doc.getItemValueDouble("hinta"));

			// Korjaava toimenpide (auditointi)
			setToimenpide(doc.getItemValueString("Toimenpide"));
			setToimenpide_vastuu(doc.getItemValueString("Toimenpide_vastuu"));
			setToimenpide_status(doc.getItemValueString("Toimenpide_status"));
			setToimenpide_tavoite(Basics.KenttatoDate(doc,
					"Toimenpide_tavoite"));
			setVaikuttavuus(doc.getItemValueString("Vaikuttavuus"));
			setVaikuttavuus_pvm(Basics.KenttatoDate(doc, "Vaikuttavuus_pvm"));
			setVaikuttavuus_kuittaaja(doc
					.getItemValueString("Vaikuttavuus_kuittaaja"));

			List<String> kuittauslista = doc.getItemValue("kuittaukset");
			this.setViimeisin_kuittaus(doc.getItemValueString("kuittaukset"));
			if (kuittauslista.size() > 1) {
				this.setViimeisin_kuittaus(kuittauslista.get(kuittauslista
						.size() - 1));
			}
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	} 

	public void kuittaa(String valittupiste, Tuotannonohjaus_cacheton to) {
		Basics perus = new Basics();
		Database db = perus.getDatabase();
		Tuotantopolku tp = to.getTuotantopolut().get(getTuotantopolkuid());
		if (tp != null) {
			for (String tsid : tp.getStepit().keySet()) {
				Tuotantostep ts = tp.getStepit().get(tsid);
				if (valittupiste.equals(ts.getTyopisteid())) {
					try {
						Date d = new Date();
						SimpleDateFormat sdf = new SimpleDateFormat(
								"dd.MM.yyyy HH:mm", Locale.GERMAN);
						String pv = sdf.format(d);
						String kuittaus = tsid + "|" + pv;
						Document kuittausdoc = db.getDocumentByUNID(getId());
						if (kuittausdoc.hasItem("Kuittaukset")) {
							Item itm = kuittausdoc.getFirstItem("Kuittaukset");

							itm.appendToTextList(kuittaus);

						} else {
							kuittausdoc.replaceItemValue("Kuittaukset",
									kuittaus);
						}
						getKuittaukset().put(tsid, pv);
						boolean valmis = true;
						for (String kid : getKuittaukset().keySet()) {
							if ("".equals(getKuittaukset().get(kid))) {
								valmis = false;
							}

						}
						if (valmis) {
							Session session = perus.getSession();
							kuittausdoc.replaceItemValue("Tila", "Valmis");
							kuittausdoc.replaceItemValue("ValmisPvm", session
									.createDateTime(new Date()));

						}
						// pitäisi merkitä rekku vielä valmiiksi, jos ei enää
						// ole muita vaiheita jäljellä.

						kuittausdoc.save(false, false);

					} catch (NotesException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}

				}
			}
		}
	}

	public void kuittaa(String valittupiste) {
		Basics perus = new Basics();
		Database db = perus.getDatabase();
		Tuotannonohjaus to = (Tuotannonohjaus) FacesContext.getCurrentInstance()
	       .getApplication().getVariableResolver()
.resolveVariable(FacesContext.getCurrentInstance(), "To");
		Tuotantopolku tp = to.getTuotantopolut().get(getTuotantopolkuid());
		if (tp != null) {
			for (String tsid : tp.getStepit().keySet()) {
				Tuotantostep ts = tp.getStepit().get(tsid);
				if (valittupiste.equals(ts.getTyopisteid())) {
					try {
						Date d = new Date();
						SimpleDateFormat sdf = new SimpleDateFormat(
								"dd.MM.yyyy HH:mm", Locale.GERMAN);
						String pv = sdf.format(d);
						String kuittaus = tsid + "|" + pv;
						Document kuittausdoc = db.getDocumentByUNID(getId());
						if (kuittausdoc.hasItem("Kuittaukset")) {
							Item itm = kuittausdoc.getFirstItem("Kuittaukset");

							itm.appendToTextList(kuittaus);

						} else {
							kuittausdoc.replaceItemValue("Kuittaukset",
									kuittaus);
						}
						getKuittaukset().put(tsid, pv);
						boolean valmis = true;
						for (String kid : getKuittaukset().keySet()) {
							if ("".equals(getKuittaukset().get(kid))) {
								valmis = false;
							}

						}
						if (valmis) {
							Session session = perus.getSession();
							kuittausdoc.replaceItemValue("Tila", "Valmis");
							kuittausdoc.replaceItemValue("ValmisPvm", session
									.createDateTime(new Date()));

						}
						// pitäisi merkitä rekku vielä valmiiksi, jos ei enää
						// ole muita vaiheita jäljellä.

						kuittausdoc.save(false, false);

					} catch (NotesException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}

				}
			}
		}
	}

	public String hae_syyluokka() {
		String s = getSyy().trim();
		int i = s.indexOf(" (");
		if (i > 0) {
			s = s.substring(0, i).trim();
		}
		if ("".equals(s)) {
			return "Ei syyt\u00e4";
		}
		return s;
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

	public Date getPvm() {
		return pvm;
	}

	public void setPvm(Date pvm) {
		this.pvm = pvm;
	}

	public double getKpl() {
		return kpl;
	}

	public void setKpl(double kpl) {
		this.kpl = kpl;
	}

	public String getPalautusvaiheid() {
		if (palautusvaiheid == null) {
			palautusvaiheid = "";
		}
		return palautusvaiheid;
	}

	public void setPalautusvaiheid(String palautusvaiheid) {
		this.palautusvaiheid = palautusvaiheid;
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

	public String getSyy() {
		if (syy == null) {
			syy = "";
		}
		return syy;
	}

	public void setSyy(String syy) {
		this.syy = syy;
	}
	
	

	public String getSyy2() {
		if (syy2 == null) {
			syy2 = "";
		}
		return syy2;
	}

	public void setSyy2(String syy2) {
		this.syy2 = syy2;
	}

	// --- Korjaavan toimenpiteen getterit/setterit ---

	public String getToimenpide() {
		if (toimenpide == null) {
			toimenpide = "";
		}
		return toimenpide;
	}

	public void setToimenpide(String toimenpide) {
		this.toimenpide = toimenpide;
	}

	public String getToimenpide_vastuu() {
		if (toimenpide_vastuu == null) {
			toimenpide_vastuu = "";
		}
		return toimenpide_vastuu;
	}

	public void setToimenpide_vastuu(String toimenpide_vastuu) {
		this.toimenpide_vastuu = toimenpide_vastuu;
	}

	public String getToimenpide_status() {
		if (toimenpide_status == null || "".equals(toimenpide_status.trim())) {
			toimenpide_status = STATUS_AVOIN;
		}
		return toimenpide_status;
	}

	public void setToimenpide_status(String toimenpide_status) {
		this.toimenpide_status = toimenpide_status;
	}

	public Date getToimenpide_tavoite() {
		return toimenpide_tavoite;
	}

	public void setToimenpide_tavoite(Date toimenpide_tavoite) {
		this.toimenpide_tavoite = toimenpide_tavoite;
	}

	public String getVaikuttavuus() {
		if (vaikuttavuus == null) {
			vaikuttavuus = "";
		}
		return vaikuttavuus;
	}

	public void setVaikuttavuus(String vaikuttavuus) {
		this.vaikuttavuus = vaikuttavuus;
	}

	public Date getVaikuttavuus_pvm() {
		return vaikuttavuus_pvm;
	}

	public void setVaikuttavuus_pvm(Date vaikuttavuus_pvm) {
		this.vaikuttavuus_pvm = vaikuttavuus_pvm;
	}

	public String getVaikuttavuus_kuittaaja() {
		if (vaikuttavuus_kuittaaja == null) {
			vaikuttavuus_kuittaaja = "";
		}
		return vaikuttavuus_kuittaaja;
	}

	public void setVaikuttavuus_kuittaaja(String vaikuttavuus_kuittaaja) {
		this.vaikuttavuus_kuittaaja = vaikuttavuus_kuittaaja;
	}

	public String getPalauttaja() {
		if (palauttaja == null) {
			palauttaja = "";
		}
		return palauttaja;
	}

	public void setPalauttaja(String palauttaja) {
		this.palauttaja = palauttaja;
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

	public HashMap<String, String> getKuittaukset() {
		if (kuittaukset == null) {
			kuittaukset = new HashMap<String, String>();
		}
		return kuittaukset;
	}

	public void setKuittaukset(HashMap<String, String> kuittaukset) {
		this.kuittaukset = kuittaukset;
	}

	public String getPalautettuvaiheesta() {
		if (palautettuvaiheesta == null) {
			palautettuvaiheesta = "";
		}
		return palautettuvaiheesta;
	}

	public void setPalautettuvaiheesta(String palautettuvaiheesta) {
		this.palautettuvaiheesta = palautettuvaiheesta;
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

	public String getOvinumero() {
		if (ovinumero == null) {
			ovinumero = "";
		}
		return ovinumero;
	}

	public void setOvinumero(String ovinumero) {
		this.ovinumero = ovinumero;
	}

	public Date getValmis() {
		return valmis;
	}

	public void setValmis(Date valmis) {
		this.valmis = valmis;
	}

	public String getSarjaid() {
		if (sarjaid == null) {
			sarjaid = "";
		}
		return sarjaid;
	}

	public void setSarjaid(String sarjaid) {
		this.sarjaid = sarjaid;
	}

	public double getHinta() {
		return hinta;
	}

	public void setHinta(double hinta) {
		this.hinta = hinta;
	}

}