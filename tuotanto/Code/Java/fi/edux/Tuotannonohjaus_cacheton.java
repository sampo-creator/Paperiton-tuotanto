package fi.edux;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeMap;
import java.util.Vector;

import org.eclipse.osgi.framework.internal.core.SystemBundle;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.NotesException;
import lotus.domino.Session;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;

public class Tuotannonohjaus_cacheton implements Serializable {
	private static final long serialVersionUID = 1L;

	boolean tuotanto = true;

	private HashMap<String, Tyopiste> tyopisteet;
	// private String valittupiste;
	private List<String> suodatus_tyopiste;
	private List<String> viimeisimmat_kuittaukset;
	private List<String> viivakoodit;
	private HashMap<String, Tuotantopolku> tuotantopolut;
	private List<Solutyo> reklamoitava_solutyo;
	private HashMap<String, List<Materiaalitieto>> hoylan_tyolista;
	private HashMap<String, Tilaussarja> tilaussarjatByTilaussarjaid;
	private HashMap<String, Tavoite> vakiotavoitteet;
	private HashMap<String, Tavoite> poikkeustavoitteet;

	public HashMap<String, Tavoite> getVakiotavoitteet() {
		if (vakiotavoitteet == null) {
			vakiotavoitteet = Tavoitteet.getTavoitemap();
		}
		return vakiotavoitteet;
	}

	public void setVakiotavoitteet(HashMap<String, Tavoite> vakiotavoitteet) {
		this.vakiotavoitteet = vakiotavoitteet;
	}

	public HashMap<String, Tavoite> getPoikkeustavoitteet() {
		if (poikkeustavoitteet == null) {
			poikkeustavoitteet = Tavoitteet.hae_poikkeustavoitteet();
		}
		return poikkeustavoitteet;
	}

	public void setPoikkeustavoitteet(
			HashMap<String, Tavoite> poikkeustavoitteet) {
		this.poikkeustavoitteet = poikkeustavoitteet;
	}

	public HashMap<String, Tilaussarja> getTilaussarjatByTilaussarjaid() {
		if (tilaussarjatByTilaussarjaid == null) {
			tilaussarjatByTilaussarjaid = new HashMap<String, Tilaussarja>();
		}
		return tilaussarjatByTilaussarjaid;
	}

	public void setTilaussarjatByTilaussarjaid(
			HashMap<String, Tilaussarja> tilaussarjatByTilaussarjaid) {
		this.tilaussarjatByTilaussarjaid = tilaussarjatByTilaussarjaid;
	}

	public HashMap<String, List<Materiaalitieto>> getHoylan_tyolista() {
		if (hoylan_tyolista == null) {
			hoylan_tyolista = new HashMap<String, List<Materiaalitieto>>();
		}
		return hoylan_tyolista;
	}

	public void setHoylan_tyolista(
			HashMap<String, List<Materiaalitieto>> hoylan_tyolista) {
		this.hoylan_tyolista = hoylan_tyolista;
	}

	public void tulosta_tyolistat() {
		Liite_viikkolistat_PDF.tulosta(this);
	}

	public List<Solutyo> getReklamoitava_solutyo() {
		if (reklamoitava_solutyo == null) {
			reklamoitava_solutyo = new Vector<Solutyo>();
		}
		return reklamoitava_solutyo;
	}

	public void setReklamoitava_solutyo(List<Solutyo> reklamoitava_solutyo) {
		this.reklamoitava_solutyo = reklamoitava_solutyo;
	}

	public class Tilaussarja implements Serializable {
		private static final long serialVersionUID = 1L;

		private String nimi;
		private String tilaussarjaid;
		private String toivottu_tuotantoviikko;
		private String toivottu_tuotantovuosi;
		private String lukittu_tuotantoviikko;
		private String lukittu_tuotantovuosi;
		private String materiaalit_tilattu;
		private String kokoonpanotyopiste;

		public String getKokoonpanotyopiste() {
			return kokoonpanotyopiste;
		}

		public void setKokoonpanotyopiste(String kokoonpanotyopiste) {
			this.kokoonpanotyopiste = kokoonpanotyopiste;
		}

		public String getToivottu_tuotantovuosi() {
			return toivottu_tuotantovuosi;
		}

		public void setToivottu_tuotantovuosi(String toivottu_tuotantovuosi) {
			this.toivottu_tuotantovuosi = toivottu_tuotantovuosi;
		}

		public String getLukittu_tuotantovuosi() {
			return lukittu_tuotantovuosi;
		}

		public void setLukittu_tuotantovuosi(String lukittu_tuotantovuosi) {
			this.lukittu_tuotantovuosi = lukittu_tuotantovuosi;
		}

		public String getMateriaalit_tilattu() {
			return materiaalit_tilattu;
		}

		public void setMateriaalit_tilattu(String materiaalit_tilattu) {
			this.materiaalit_tilattu = materiaalit_tilattu;
		}

		public String getNimi() {
			return nimi;
		}

		public void setNimi(String nimi) {
			this.nimi = nimi;
		}

		public String getTilaussarjaid() {
			return tilaussarjaid;
		}

		public void setTilaussarjaid(String tilaussarjaid) {
			this.tilaussarjaid = tilaussarjaid;
		}

		public String getToivottu_tuotantoviikko() {
			return toivottu_tuotantoviikko;
		}

		public void setToivottu_tuotantoviikko(String toivottu_tuotantoviikko) {
			this.toivottu_tuotantoviikko = toivottu_tuotantoviikko;
		}

		public String getLukittu_tuotantoviikko() {
			return lukittu_tuotantoviikko;
		}

		public void setLukittu_tuotantoviikko(String lukittu_tuotantoviikko) {
			this.lukittu_tuotantoviikko = lukittu_tuotantoviikko;
		}

	}

	public List<String> hae_sarja_tilausnumerolla(String hakusana) {
		Database ovihallintadb = null;
		Database liitehallintadb = null;
		View view1 = null;
		View view2 = null;
		View view3 = null;
		View view4 = null;
		View view5 = null;
		Document doc = null;
		Document ovidoc = null;
		Document tilausdoc = null;
		Document tilaussarjadoc = null;
		Document next_doc = null;
		DocumentCollection dc = null;
		Basics basics = new Basics();
		Session session = basics.getSession();
		StringBuilder sb = new StringBuilder();
		List<String> sarjat = new Vector<String>();
		try {
			ovihallintadb = session.getDatabase("", "Edux/ovihallinta.nsf");
			liitehallintadb = session.getDatabase("", "tuotannon_ohjaus.nsf");
			view1 = ovihallintadb.getView("tilausByTilausnumero");
			view2 = ovihallintadb.getView("tilauksenovet");
			view3 = liitehallintadb.getView("TilaussarjatByTilaussarjaID");
			view5 = liitehallintadb.getView("TilaussarjatByNimi");
			view4 = ovihallintadb.getView("(ovetbyViivakoodi)");
			view5.setAutoUpdate(false);
			boolean haku_ok = false;
			// System.out.println("hakusana: " + hakusana);
			if (hakusana != null) {
				// Haku tilausnumerolla
				if (!haku_ok) {
					try {
						tilausdoc = view1.getDocumentByKey(hakusana, true);
						if (tilausdoc != null) {
							haku_ok = true;
							String tilausid = tilausdoc
									.getItemValueString("tilausid");
							dc = view2.getAllDocumentsByKey(tilausid, true);
							doc = dc.getFirstDocument();
							while (doc != null) {
								String tilaussarjaid = doc
										.getItemValueString("tilaussarjaid");
								tilaussarjadoc = view3.getDocumentByKey(
										tilaussarjaid, true);
								if (tilaussarjadoc != null) {
									String nimi = tilaussarjadoc
											.getItemValueString("nimi");
									String valinta = nimi + "|" + tilaussarjaid;
									if (!sarjat.contains(valinta)) {
										sarjat.add(valinta);
									}
								}
								next_doc = dc.getNextDocument(doc);
								doc.recycle();
								doc = next_doc;
							}
							tilausdoc.recycle();
						}
					} catch (Exception e) {
						e.printStackTrace();
					}
				}

				// Haku tilassarjan nimellä
				if (!haku_ok) {
					// System.out.println("hakusana: " + hakusana);
					try {
						tilaussarjadoc = view5.getDocumentByKey(hakusana, true);
					} catch (Exception e) {
						e.printStackTrace();
					}
					if (tilaussarjadoc != null) {
						haku_ok = true;
						// System.out.println("tilaussarjadoc: " +
						// tilaussarjadoc);
						String nimi = tilaussarjadoc.getItemValueString("nimi");
						String tilaussarjaid = tilaussarjadoc
								.getItemValueString("tilaussarjaid");
						String valinta = nimi + "|" + tilaussarjaid;
						if (!sarjat.contains(valinta)) {
							sarjat.add(valinta);
						}
					}
				}

				// Haku oven viivakoodilla
				if (!haku_ok) {
					try {
						// System.out.println("hakusana: " + hakusana);
						ovidoc = view4.getDocumentByKey(hakusana, true);

					} catch (Exception e) {
						e.printStackTrace();
					}
					if (ovidoc != null) {
						haku_ok = true;
						String tilaussarjaid = ovidoc
								.getItemValueString("tilaussarjaid");
						// System.out.println("tilaussarjaid: " +
						// tilaussarjaid);
						tilaussarjadoc = view3.getDocumentByKey(tilaussarjaid,
								true);
						// System.out.println("tilaussarjadoc: " +
						// tilaussarjadoc);
						if (tilaussarjadoc != null) {
							String nimi = tilaussarjadoc
									.getItemValueString("nimi");
							String valinta = nimi + "|" + tilaussarjaid;
							// System.out.println("nimi: " + nimi);
							if (!sarjat.contains(valinta)) {
								// System.out.println("hei");
								sarjat.add(valinta);
							}
						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, tilausdoc, tilaussarjadoc, next_doc, dc, view1,
				view2, view3, view4, view5, ovihallintadb, liitehallintadb);
		// System.out.println("sarjat: " + sarjat);
		return sarjat;
	}

	public List<String> cnc_tyopisteet() {
		List<String> cnc = new Vector<String>();
		for (Tyopiste tp : this.getTyopisteet().values()) {
			if (tp.getNimi().toLowerCase().contains("cnc")) {
				cnc.add(tp.getTyopisteid());
			}
		}
		return cnc;
	}

	public int valmius(Document tdoc, String tyopiste) {
		HashMap<String, String> stepmap = this.stepmap();
		int valmiina = 0;
		try {
			Vector<String> valmiina_kpl_lista = tdoc
					.getItemValue("valmiina_kpl_lista");
			valmiina_kpl_lista = Tuotannonohjaus_cacheton
					.tarkista_multivaluefieldin_tietojen_haku(tdoc,
							valmiina_kpl_lista, "valmiina_kpl_lista");
			Vector<String> kuittaukset = tdoc.getItemValue("kuittaukset");
			kuittaukset = Tuotannonohjaus_cacheton
					.tarkista_multivaluefieldin_tietojen_haku(tdoc,
							kuittaukset, "kuittaukset");
			for (String kuittaus : kuittaukset) {
				String tuotantostepid = kuittaus.substring(0, kuittaus
						.indexOf("|"));
				String tyopisteid = stepmap.get(tuotantostepid);
				if (tyopisteid != null) {
					if (tyopisteid.equals(tyopiste)) {
						return (int) tdoc.getItemValueDouble("kpl");
					}
				}
			}
			for (String rivi : valmiina_kpl_lista) {
				String tuotantostepid = rivi.substring(0, rivi.indexOf("|"));
				String tyopisteid = stepmap.get(tuotantostepid);
				if (tyopisteid != null) {
					if (tyopisteid.equals(tyopiste)) {
						String maara = rivi.substring(rivi.indexOf("|") + 1,
								rivi.length());
						if (rivi.contains("&")) {
							maara = rivi.substring(rivi.indexOf("|") + 1, rivi
									.indexOf("&"));
						}
						int maarakpl = (int) Double.parseDouble(maara);
						return maarakpl;
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return valmiina;
	}

	public HashMap<String, String> stepmap() {

		HashMap<String, String> stepmap = new HashMap<String, String>();
		for (Tuotantopolku tp : this.getTuotantopolut().values()) {
			for (Tuotantostep ts : tp.getStepit().values()) {
				stepmap.put(ts.getId(), ts.getTyopisteid());
			}
		}
		return stepmap;
	}

	public List<Tyopiste> katkonta_tyopisteet() {
		List<Tyopiste> katkonta = new Vector<Tyopiste>();
		for (Tyopiste tp : this.getTyopisteet().values()) {
			if (tp.getNimi().toLowerCase().contains("katkonta")) {
				tp.setTyyppi("ovi");
				if (!tp.getNimi().toLowerCase().contains("paneeli")) {
					katkonta.add(tp);
				}
			}
		}
		return katkonta;
	}

	public Tuotantostep haeTuotantostep(String stepid) {
		for (Tuotantopolku tp : this.getTuotantopolut().values()) {
			for (Tuotantostep ts : tp.getStepit().values()) {
				if (stepid.equals(ts.getId())) {
					return ts;
				}
			}
		}
		return null;
	}

	public List<String> getViivakoodit() {
		if (viivakoodit == null) {
			viivakoodit = new Vector<String>();
		}
		return viivakoodit;
	}

	public void setViivakoodit(List<String> viivakoodit) {
		this.viivakoodit = viivakoodit;
	}

	public HashMap<String, Tuotantopolku> getTuotantopolut() {
		if (tuotantopolut == null) {
			tuotantopolut = new HashMap<String, Tuotantopolku>();
		}
		return tuotantopolut;
	}

	public void setTuotantopolut(HashMap<String, Tuotantopolku> tuotantopolut) {
		this.tuotantopolut = tuotantopolut;
	}

	public List<Tyopiste> tyopistelista() {
		List<Tyopiste> tyopisteet = new Vector<Tyopiste>();
		for (String key : this.getTyopisteet().keySet()) {
			Tyopiste tp = this.getTyopisteet().get(key);
			tyopisteet.add(tp);
		}
		Collections.sort(tyopisteet, Tuotannonohjaus.TYOPISTEVERTAILU);
		return tyopisteet;
	}

	public List<Tyopiste> tyopistelista2() {
		List<Tyopiste> tyopisteet = new Vector<Tyopiste>();
		for (String key : this.getTyopisteet().keySet()) {
			Tyopiste tp = this.getTyopisteet().get(key);
			if (tp.getNimi().toLowerCase().contains("kokoonpano")) {
				List<String> konelista = Tuotannonohjaus_cacheton.konelista(tp
						.getTyopisteid());
				for (int i = 0; i < konelista.size(); ++i) {
					Tyopiste kone_tp = tp.kopioi_tyopiste();
					kone_tp.setKone(konelista.get(i));
					tyopisteet.add(kone_tp);
				}
			} else if (tp.getNimi().toLowerCase().contains("maalauslinja")) {
				List<String> konelista = Tuotannonohjaus_cacheton.konelista(tp
						.getTyopisteid());
				for (int i = 0; i < konelista.size(); ++i) {
					Tyopiste kone_tp = tp.kopioi_tyopiste();
					kone_tp.setKone(konelista.get(i));
					tyopisteet.add(kone_tp);
				}
			} else {
				tyopisteet.add(tp);
			}
		}
		Collections.sort(tyopisteet, Tuotannonohjaus.TYOPISTEVERTAILU2);
		return tyopisteet;
	}

	public List<String> getViimeisimmat_kuittaukset() {
		if (viimeisimmat_kuittaukset == null) {
			viimeisimmat_kuittaukset = new Vector<String>();
		}
		return viimeisimmat_kuittaukset;
	}

	public void setViimeisimmat_kuittaukset(
			List<String> viimeisimmat_kuittaukset) {
		this.viimeisimmat_kuittaukset = viimeisimmat_kuittaukset;
	}

	public List<String> getSuodatus_tyopiste() {
		if (suodatus_tyopiste == null) {
			suodatus_tyopiste = new Vector<String>();
		}
		return suodatus_tyopiste;
	}

	public void setSuodatus_tyopiste(Vector<String> suodatus_tyopiste) {
		this.suodatus_tyopiste = suodatus_tyopiste;
	}

	public HashMap<String, Tyopiste> getTyopisteet() {
		if (tyopisteet == null) {
			tyopisteet = new HashMap<String, Tyopiste>();
		}
		return tyopisteet;
	}

	public void setTyopisteet(HashMap<String, Tyopiste> tyopisteet) {
		this.tyopisteet = tyopisteet;
	}

	// public String getValittupiste() {
	// return valittupiste;
	// }
	//
	// public void setValittupiste(String valittupiste) {
	// this.valittupiste = valittupiste;
	// }

	public void poista_viivakoodi(int indeksi) {
		this.getViivakoodit().remove(indeksi);
	}

	public List<String> tyopistevalintalista() {
		List<String> tyopistevalintalista = new Vector<String>();
		for (Tyopiste tp : this.getTyopisteet().values()) {
			tyopistevalintalista.add(tp.getNimi() + "|" + tp.getTyopisteid());
		}
		Collections.sort(tyopistevalintalista);
		return tyopistevalintalista;
	}

	public String hae_mittarin_aika(String tyopisteid) {
		String aika = "";
		Basics basics = new Basics();
		Session session = basics.getSession();
		Database db = null;
		View view = null;
		Document doc = null;
		Document next_doc = null;
		DocumentCollection dc = null;
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		SimpleDateFormat sdf2 = new SimpleDateFormat("HH:mm");
		try {
			db = session.getDatabase("", "paivittaisraportointi.nsf");
			view = db.getView("paivittaisraportti");
			dc = view.getAllDocumentsByKey(sdf.format(Calendar.getInstance()
					.getTime()));
			doc = dc.getFirstDocument();
			while (doc != null) {
				String tpid = doc.getItemValueString("tyopisteid");
				if (tpid.equals(tyopisteid)) {
					aika = "Tilanne klo "
							+ sdf2.format(doc.getLastModified().toJavaDate());
				}

				next_doc = dc.getNextDocument(doc);
				doc.recycle();
				doc = next_doc;
			}
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		Basics.incinerate(db, view, doc, next_doc);
		return aika;
	}

	public List<String> kuittaa_koko_sarja_viivakoodilla(String viivakoodi,
			String tyopisteid, String tyyppi) {
		return this.kuittaa_koko_sarja_viivakoodilla(viivakoodi, tyopisteid,
				tyyppi, null);
	}

	public List<String> kuittaa_koko_sarja_viivakoodilla(String viivakoodi,
			String tyopisteid, String tyyppi, String kone) {
		return this.kuittaa_sarjan_tyot_viivakoodilla(viivakoodi, tyopisteid,
				tyyppi, kone, true);
		// return this.kuittaa_useita_ovia_viivakoodilla_valmiiksi(sarjan_tyot,
		// tyopisteid, tyyppi, kone);
	}

	public List<String> kuittaa_koko_sarja_viivakoodilla_ilman_lokimerkintaa(
			String viivakoodi, String tyopisteid, String tyyppi, String kone) {
		return this.kuittaa_sarjan_tyot_viivakoodilla(viivakoodi, tyopisteid,
				tyyppi, kone, false);
	}


	// ---------------------------------------------------------------
	// APUMETODIT (uudet)
	// ---------------------------------------------------------------
 
	/** "" / "ovi" -> "ovi", muuten tyyppi sellaisenaan (karmi, kynnys). */
	private static String tyyppiteksti(String tyyppi) {
		if (tyyppi == null || "".equals(tyyppi) || "ovi".equals(tyyppi)) {
			return "ovi";
		}
		return tyyppi;
	}
 
	/** Lyhyt kuvaus poikkeuksesta lokiviestiin. */
	private static String virheteksti(Exception e) {
		if (e == null) {
			return "tuntematon virhe";
		}
		if (e instanceof NotesException) {
			NotesException ne = (NotesException) e;
			return "Notes-virhe " + ne.id + ": " + ne.text;
		}
		String msg = e.getMessage();
		if (msg == null || "".equals(msg)) {
			return e.getClass().getSimpleName();
		}
		return e.getClass().getSimpleName() + ": " + msg;
	}
	
	/** Näkymä, jossa ovat kaikki työt ilman kuittausnäkymän aikarajaa. */
	private static final String KAIKKI_TYOT_NAKYMA = "TyotbyOviID_kaikki";

	/**
	 * Hakee kuittausnäkymästä (TyotbyOviID) aikarajan takia pudonneen työn
	 * TyotbyOviID_kaikki-näkymästä. Ei muuta dokumenttia. Jos samalla
	 * avaimella on useita dokumentteja (vanhat kopiot), valitaan viimeksi
	 * muokattu. Palauttaa työdokumentin tai null.
	 */
	private static Document hae_vanhentunut_tyo(View kaikki_tyot, String hakusana) {
		Document uusin = null;
		if (kaikki_tyot == null || hakusana == null) {
			return null;
		}
		try {
			kaikki_tyot.setAutoUpdate(false);
			DocumentCollection dc = kaikki_tyot.getAllDocumentsByKey(hakusana, true);
			Document doc = dc.getFirstDocument();
			while (doc != null) {
				Document seuraava = dc.getNextDocument(doc);
				if (uusin == null || doc.getLastModified().toJavaDate().after(
						uusin.getLastModified().toJavaDate())) {
					if (uusin != null) uusin.recycle();
					uusin = doc;
				} else {
					doc.recycle();
				}
				doc = seuraava;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return uusin;
	}

	/**
	 * Palauttaa työn kuittausnäkymään asettamalla PalautettuPvm = nyt.
	 * Kutsutaan vasta, kun työlle oikeasti tehdään kuittaus tai peruutus.
	 * Palauttaa aina true, jotta kutsun voi ketjuttaa ehtoon.
	 */
	private static boolean merkitse_palautetuksi(Document tyodoc) {
		try {
			if (tyodoc != null) {
				Session session = new Basics().getSession();
				tyodoc.replaceItemValue("PalautettuPvm", session.createDateTime(new Date()));
				tyodoc.replaceItemValue("PalauttajaNimi", "Viivakoodikuittaus");
				tyodoc.save(true, false);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return true;
	}
 
 
	// ---------------------------------------------------------------
	// 1. SARJAN KUITTAUS
	// ---------------------------------------------------------------
 
	private List<String> kuittaa_sarjan_tyot_viivakoodilla(String viivakoodi,
			String tyopisteid, String tyyppi, String kone, boolean tallenna_loki) {
		List<String> tyot = new Vector<String>();
 
		// Perustarkistukset ennen tietokantahakuja
		if (viivakoodi == null || "".equals(viivakoodi.trim())) {
			tyot.add("VIRHE: Viivakoodi tyhjä – lue viivakoodi uudelleen");
			return tyot;
		}
		viivakoodi = viivakoodi.trim();
		if (tyopisteid == null || "".equals(tyopisteid)) {
			tyot.add("VIRHE: Työpistettä ei valittu – sarjaa ei kuitattu (viivakoodi "
					+ viivakoodi + ")");
			return tyot;
		}
		if (tyyppi == null || "ovi".equals(tyyppi)) {
			tyyppi = "";
		}
		String tyopisteen_nimi = this.tyopistenimi(tyopisteid);
 
		Basics p = new Basics();
		Session session = p.getSession();
		Database aikatauludb = null;
		View view1 = null;
		Document ovidoc = null;
		Document next_doc = null;
		DocumentCollection dc = null;
		View view2 = null;
		View view3 = null;
		View view4 = null;
		Document tilausdoc = null;
		Database db = null;
		Document tyodoc = null;
		String tilaussarjaid = null;
		String oven_tuotantopolkuid = null;
		HashMap<String, String> valmiit_sarjat = new HashMap<String, String>();
		HashMap<String, Double> varastosaldosta_vahennettavat_oviidt = new HashMap<String, Double>();
		HashMap<String, String> valmistuneet_ovet = new HashMap<String, String>();
 
		int kuitattu_lkm = 0;
		int jo_valmis_lkm = 0;
		int virhe_lkm = 0;
		boolean sarja_loytyi = false;
 
		try {
 
			if (tuotanto) {
				db = new Basics().getDatabase();
			} else {
				db = new Basics().getSession().getDatabase("",
						"edux/tuotanto.nsf");
			}
			aikatauludb = session.getDatabase("", "Edux/ovihallinta.nsf");
			view1 = aikatauludb.getView("ovetbyViivakoodi");
			view1.setAutoUpdate(false);
			view2 = aikatauludb.getView("(ovetbyTilaussarjaID)");
			view2.setAutoUpdate(false);
			view3 = db.getView("TyotbyOviID");
			view3.setAutoUpdate(false);
			View view_kaikki = db.getView(KAIKKI_TYOT_NAKYMA);
			view4 = aikatauludb.getView("tilauksetbyTilausID");
			view4.setAutoUpdate(false);
			ovidoc = view1.getDocumentByKey(viivakoodi, true);
 
			if (ovidoc == null) {
				tyot.add("VIRHE: Viivakoodilla " + viivakoodi
						+ " ei löytynyt ovea – sarjaa ei kuitattu");
			} else {
				tilaussarjaid = ovidoc.getItemValueString("tilaussarjaid");
 
				if (tilaussarjaid == null || "".equals(tilaussarjaid)) {
					tyot.add("VIRHE: Viivakoodin " + viivakoodi
							+ " ovi ei kuulu mihinkään tilaussarjaan – sarjaa ei kuitattu");
				} else {
					sarja_loytyi = true;
					dc = view2.getAllDocumentsByKey(tilaussarjaid, true);
					tyot.add("Kuitataan sarja viivakoodilla " + viivakoodi
							+ " (" + dc.getCount() + " ovea)");
					ovidoc = dc.getFirstDocument();
					next_doc = null;
					while (ovidoc != null) {
 
						String vk = ovidoc.getItemValueString("viivakoodi");
						String oviid = ovidoc.getItemValueString("oviid");
						String tilausid = ovidoc.getItemValueString("tilausid");
						try {
							tilausdoc = view4.getDocumentByKey(tilausid, true);
							String hakusana = oviid + tyyppi;
							tyodoc = view3.getDocumentByKey(hakusana, true);
							boolean vanhentunut = false;
							if (tyodoc == null) {
								// Työ pudonnut kuittausnäkymästä -> haetaan kaikista töistä
								tyodoc = hae_vanhentunut_tyo(view_kaikki, hakusana);
								vanhentunut = (tyodoc != null);
							}
 
							if (tilausdoc == null) {
								tyot.add("VIRHE: " + vk
										+ ": oven tilausta ei löytynyt");
								virhe_lkm++;
							} else if (tyodoc == null) {
								tyot.add("VIRHE: " + vk
										+ ": tuotannon työtä ei löytynyt ("
										+ tyyppiteksti(tyyppi) + ")");
								virhe_lkm++;
							} else {
								String tuotantopolkuid = tyodoc
										.getItemValueString("tuotantopolkuid");
								String ovinumero = tyodoc
										.getItemValueString("nro");
								if (!oviid.contains("karmi")
										&& !oviid.contains("kynnys")) {
									oven_tuotantopolkuid = tuotantopolkuid;
								}
								Tuotantopolku tp = this.getTuotantopolut()
										.get(tuotantopolkuid);
								String tuotantostep = null;
								String stepin_nimi = null;
								if (tp != null) {
									for (Tuotantostep step : tp.getStepit()
											.values()) {
										if (tyopisteid.equals(step
												.getTyopisteid())) {
											tuotantostep = step.getId();
											stepin_nimi = step.getOtsikko();
										}
									}
								}
 
								if (tp == null) {
									tyot.add("VIRHE: " + vk + " (ovi "
											+ ovinumero
											+ "): tuotantopolkua ei löytynyt");
									virhe_lkm++;
								} else if (tuotantostep == null) {
									tyot.add("VIRHE: " + vk + " (ovi "
											+ ovinumero + "): tuotantopolulla \""
											+ tp.getNimi()
											+ "\" ei ole työvaihetta työpisteelle "
											+ tyopisteen_nimi);
									virhe_lkm++;
								} else {
									Solutyo st = this.hae_tyo_viivakoodilla(
											this.getTuotantopolut(), ovidoc,
											tyodoc, tyopisteid, tilausdoc);
									if (st == null) {
										tyot.add("VIRHE: " + stepin_nimi + " "
												+ ovinumero
												+ ": työn tietojen haku epäonnistui");
										virhe_lkm++;
									} else if ("Valmis".equals(st.getTila())) {
										tyot.add(stepin_nimi + " "
												+ st.getOvinumero()
												+ " oli jo valmis!");
										jo_valmis_lkm++;
									} else if ((!vanhentunut || merkitse_palautetuksi(tyodoc))
											&& st.Kuittaa_viivakoodilla(tyodoc,
											this, kone, tallenna_loki)) {
										if ("Valmis".equals(st.getTila())) {
											valmiit_sarjat.put(tilaussarjaid,
													tilaussarjaid);
											valmistuneet_ovet.put(oviid, oviid);
										}
										String rivitunniste = st.getOvinumero()
												+ " " + tyyppi;
										String tilanne = (int) st.getKpl() + "/"
												+ (int) st.getKpl();
										tyot.add(stepin_nimi + " "
												+ rivitunniste + " (valmiina "
												+ tilanne + ")");
										varastosaldosta_vahennettavat_oviidt
												.put(oviid + tyyppi, st.getKpl()
														- st.getValmiina_kpl());
										kuitattu_lkm++;
									} else {
										tyot.add("VIRHE: " + stepin_nimi + " "
												+ st.getOvinumero()
												+ ": kuittauksen tallennus epäonnistui (valmiina "
												+ (int) st.getValmiina_kpl()
												+ "/" + (int) st.getKpl() + ")");
										virhe_lkm++;
									}
								}
							}
						} catch (Exception e) {
							// Yhden oven virhe ei keskeytä koko sarjaa
							e.printStackTrace();
							tyot.add("VIRHE: " + vk
									+ ": järjestelmävirhe kuitattaessa ("
									+ virheteksti(e) + ")");
							virhe_lkm++;
						}
 
						if (tyodoc != null) {
							tyodoc.recycle();
							tyodoc = null;
						}
						if (tilausdoc != null) {
							tilausdoc.recycle();
							tilausdoc = null;
						}
						next_doc = dc.getNextDocument(ovidoc);
						ovidoc.recycle();
						ovidoc = next_doc;
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			tyot.add("VIRHE: Järjestelmävirhe sarjan kuittauksessa viivakoodilla "
					+ viivakoodi + " (" + virheteksti(e) + ")");
			virhe_lkm++;
		}
 
		// Yhteenveto. Viimeisenä lisätty rivi näkyy XPagen listalla ylimpänä.
		if (sarja_loytyi) {
			String yhteenveto = "Sarja " + viivakoodi + ": kuitattu "
					+ kuitattu_lkm + ", jo valmiina " + jo_valmis_lkm;
			if (virhe_lkm > 0) {
				yhteenveto = "VIRHE: " + yhteenveto + ", EPÄONNISTUI "
						+ virhe_lkm + " (katso rivit alta)";
			}
			tyot.add(yhteenveto);
		}
 
		for (String tsid : valmiit_sarjat.keySet()) {
			Tuotannonohjaus_cacheton.tarkista_sarjan_valmiusaste(tyyppi, tsid,
					tyopisteid, this);
		}
		if (oven_tuotantopolkuid != null) {
			Tuotannonohjaus_cacheton.tarkista_bestglass(oven_tuotantopolkuid,
					tilaussarjaid, tyopisteid);
		}
		Tuotannonohjaus_cacheton.vahenna_varastosaldosta(this
				.getTuotantopolut(), tyopisteid,
				varastosaldosta_vahennettavat_oviidt);
 
		if ("3E2A79F83412980EC22588590027119C".equals(tyopisteid)) {
			List<String> valmiit_ovet = new Vector<String>();
			valmiit_ovet.addAll(valmistuneet_ovet.keySet());
			Tuotannonohjaus_cacheton.kuittaa_oven_kaikki_reklamaatiot(db,
					valmiit_ovet);
 
			// Viennin ovien automaattinen kuittaus valmiiksi
			try {
				Database ovihallintadb = new Basics().getSession()
						.getDatabase("", "Edux/ovihallinta.nsf");
				for (String valmis_oviid : valmiit_ovet) {
					tarkista_ja_kuittaa_viennin_ovi(db, ovihallintadb,
							valmis_oviid);
				}
				Basics.incinerate(ovihallintadb);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
 
		Basics.incinerate(ovidoc, next_doc, tyodoc, tilausdoc, view4, view1,
				view2, view3, dc, aikatauludb, db);
		return tyot;
	}

	public String kuittaa_yksi_ovi_viivakoodilla(String viivakoodi,
			String tyopisteid, String tyyppi) {
		return this.kuittaa_yksi_ovi_viivakoodilla(viivakoodi, tyopisteid,
				tyyppi, null);
	}

	public String kuittaa_yksi_ovi_viivakoodilla(String viivakoodi,
			String tyopisteid, String tyyppi, String kone) {
		return this.kuittaa_yksi_ovi_viivakoodilla(viivakoodi, tyopisteid,
				tyyppi, kone, false);
	}

	// ---------------------------------------------------------------
	// 2. YHDEN OVEN KUITTAUS
	// ---------------------------------------------------------------
 
	public String kuittaa_yksi_ovi_viivakoodilla(String viivakoodi,
			String tyopisteid, String tyyppi, String kone,
			boolean kuittaa_koko_rivi_valmiiksi) {
 
		// Perustarkistukset ennen tietokantahakuja
		if (viivakoodi == null || "".equals(viivakoodi.trim())) {
			return "VIRHE: Viivakoodi tyhjä – lue viivakoodi uudelleen";
		}
		viivakoodi = viivakoodi.trim();
		if (tyopisteid == null || "".equals(tyopisteid)) {
			return "VIRHE: Työpistettä ei valittu (viivakoodi " + viivakoodi
					+ ")";
		}
		if (tyyppi == null || "ovi".equals(tyyppi)) {
			tyyppi = "";
		}
		String tyopisteen_nimi = this.tyopistenimi(tyopisteid);
 
		String viesti = null;
		Basics p = new Basics();
		Session session = p.getSession();
		Database aikatauludb = null;
		View view1 = null;
		Document ovidoc = null;
		View view2 = null;
		Database db = null;
		View view3 = null;
		Document tilausdoc = null;
		Document tyodoc = null;
		String tilaussarjaid = null;
		String oven_tuotantopolkuid = null;
		boolean tyo_kuittaantui_valmiiksi = false;
		boolean tyo_vanhentunut = false;
		HashMap<String, Double> varastosaldosta_vahennettavat_oviidt = new HashMap<String, Double>();
		HashMap<String, String> valmistuneet_ovet = new HashMap<String, String>();
		try {
 
			aikatauludb = session.getDatabase("", "Edux/ovihallinta.nsf");
			view1 = aikatauludb.getView("ovetbyViivakoodi");
			view1.setAutoUpdate(false);
			view3 = aikatauludb.getView("tilauksetbyTilausID");
			view3.setAutoUpdate(false);
			if (tuotanto) {
				db = new Basics().getDatabase();
			} else {
				db = new Basics().getSession().getDatabase("",
						"edux/tuotanto.nsf");
			}
			view2 = db.getView("TyotbyOviID");
			view2.refresh();
			ovidoc = view1.getDocumentByKey(viivakoodi, true);
 
			if (ovidoc == null) {
				viesti = "VIRHE: Viivakoodilla " + viivakoodi
						+ " ei löytynyt ovea";
			} else {
				String tilausid = ovidoc.getItemValueString("tilausid");
				tilausdoc = view3.getDocumentByKey(tilausid, true);
				String oviid = ovidoc.getItemValueString("oviid");
				String hakusana = oviid + tyyppi;
				tyodoc = view2.getDocumentByKey(hakusana, true);
				if (tyodoc == null) {
					// Työ pudonnut kuittausnäkymästä -> haetaan kaikista töistä
					tyodoc = hae_vanhentunut_tyo(db.getView(KAIKKI_TYOT_NAKYMA), hakusana);
					tyo_vanhentunut = (tyodoc != null);
				}
 
				if (tilausdoc == null) {
					viesti = "VIRHE: Viivakoodin " + viivakoodi
							+ " ovelle ei löytynyt tilausta";
				} else if (tyodoc == null) {
					viesti = "VIRHE: Viivakoodilla " + viivakoodi
							+ " ei löytynyt tuotannon työtä ("
							+ tyyppiteksti(tyyppi) + ")";
				} else {
					String tuotantopolkuid = tyodoc
							.getItemValueString("tuotantopolkuid");
					String ovinumero = tyodoc.getItemValueString("nro");
					if (!oviid.contains("karmi") && !oviid.contains("kynnys")) {
						oven_tuotantopolkuid = tuotantopolkuid;
					}
					tilaussarjaid = tyodoc.getItemValueString("tilaussarjaid");
					Tuotantopolku tp = this.getTuotantopolut().get(
							tuotantopolkuid);
					String tuotantostep = null;
					String stepin_nimi = null;
					if (tp != null) {
						for (Tuotantostep step : tp.getStepit().values()) {
							if (tyopisteid.equals(step.getTyopisteid())) {
								tuotantostep = step.getId();
								stepin_nimi = step.getOtsikko();
							}
						}
					}
 
					if (tp == null) {
						viesti = "VIRHE: Oven " + ovinumero + " ("
								+ viivakoodi
								+ ") tuotantopolkua ei löytynyt";
					} else if (tuotantostep == null) {
						viesti = "VIRHE: Oven " + ovinumero + " ("
								+ viivakoodi + ") tuotantopolulla \""
								+ tp.getNimi()
								+ "\" ei ole työvaihetta työpisteelle "
								+ tyopisteen_nimi;
					} else {
						Solutyo tyo = this.hae_tyo_viivakoodilla(this
								.getTuotantopolut(), ovidoc, tyodoc,
								tyopisteid, tilausdoc);
						if (tyo == null) {
							viesti = "VIRHE: " + stepin_nimi + " " + ovinumero
									+ ": työn tietojen haku epäonnistui";
						} else if ("Valmis".equals(tyo.getTila())) {
							viesti = stepin_nimi + " " + tyo.getOvinumero()
									+ " oli jo valmis!";
						} else {
							if (tyo_vanhentunut) {
								// Kuitataan oikeasti -> palautetaan kuittausnäkymään
								merkitse_palautetuksi(tyodoc);
							}
							if ("".equals(tyo.getTila())) {
								tyo.Aloita(tyodoc);
							}
							String rivitunniste = tyo.getOvinumero() + " "
									+ tyyppi;
							if (tyo.kuittaa_viivakoodilla_yksi_ovi(tyodoc,
									this, kone, kuittaa_koko_rivi_valmiiksi)) {
								if ("Valmis".equals(tyo.getTila())) {
									tyo_kuittaantui_valmiiksi = true;
									valmistuneet_ovet.put(oviid, oviid);
								}
								int valmiina = (int) tyo.getValmiina_kpl() + 1;
								String tilanne = valmiina + "/"
										+ (int) tyo.getKpl();
								if (tyo.getKuitattu() != null) {
									tilanne = (int) tyo.getKpl() + "/"
											+ (int) tyo.getKpl();
								}
								viesti = stepin_nimi + " " + rivitunniste
										+ " (valmiina " + tilanne + ")";
								varastosaldosta_vahennettavat_oviidt.put(oviid
										+ tyyppi, 1.0);
							} else {
								viesti = "VIRHE: " + stepin_nimi + " "
										+ rivitunniste
										+ ": kuittauksen tallennus epäonnistui (valmiina "
										+ (int) tyo.getValmiina_kpl() + "/"
										+ (int) tyo.getKpl() + ")";
							}
						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			viesti = "VIRHE: Järjestelmävirhe kuitattaessa viivakoodia "
					+ viivakoodi + " (" + virheteksti(e) + ")";
		}
		Basics.incinerate(ovidoc, tyodoc, tilausdoc, view3, view1, view2,
				aikatauludb, db);
 
		if (viesti == null) {
			viesti = "VIRHE: Tuntematon virhe kuitattaessa viivakoodia "
					+ viivakoodi;
		}
		
 
		if (tyo_kuittaantui_valmiiksi) {
			Tuotannonohjaus_cacheton.tarkista_sarjan_valmiusaste(tyyppi,
					tilaussarjaid, tyopisteid, this);
		}
		if (oven_tuotantopolkuid != null) {
			Tuotannonohjaus_cacheton.tarkista_bestglass(oven_tuotantopolkuid,
					tilaussarjaid, tyopisteid);
		}
		Tuotannonohjaus_cacheton.vahenna_varastosaldosta(this
				.getTuotantopolut(), tyopisteid,
				varastosaldosta_vahennettavat_oviidt);
 
		if ("3E2A79F83412980EC22588590027119C".equals(tyopisteid)) {
			List<String> valmiit_ovet = new Vector<String>();
			valmiit_ovet.addAll(valmistuneet_ovet.keySet());
			Tuotannonohjaus_cacheton.kuittaa_oven_kaikki_reklamaatiot(db,
					valmiit_ovet);
 
			// Viennin ovien automaattinen kuittaus valmiiksi
			try {
				Database ovihallintadb = new Basics().getSession()
						.getDatabase("", "Edux/ovihallinta.nsf");
				for (String valmis_oviid : valmiit_ovet) {
					tarkista_ja_kuittaa_viennin_ovi(db, ovihallintadb,
							valmis_oviid);
				}
				Basics.incinerate(ovihallintadb);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
 
		return viesti;
	}
 

	
	private static boolean tarkista_saako_tavaraa_vahentaa_varastosta(HashMap<String, Tuotantopolku> tuotantopolut, Database db, View view, Document doc, String oviid, String tyotyyppi, String tyopisteid){
		boolean return_value = false;
		Basics basics = new Basics();
		HashMap<String,Set<String>> tyopistemap = new HashMap<String,Set<String>>();
		try {
			db = basics.getDatabase();
			view = db.getView("tyotbyoviid");
			for(String tyyppi: Arrays.asList("ovi","karmi","kynnys")){
				String tyyppihaku = tyyppi;
				tyopistemap.put(tyyppi,new HashSet<String>());
				if("ovi".equals(tyyppihaku)){
					tyyppihaku = "";
				}
				String hakusana = oviid+tyyppihaku;
//				System.out.println("hakusana: " + hakusana);
				doc = view.getDocumentByKey(hakusana);
				if(doc != null){
					String tuotantopolkuid = doc.getItemValueString("tuotantopolkuid");
//					System.out.println("tuotantopolkuid: " + tuotantopolkuid);
					Tuotantopolku tp = tuotantopolut.get(tuotantopolkuid);
					if(tp != null){
						for(Tuotantostep ts: tp.getStepit().values()){
							Set<String> tyopisteet = tyopistemap.get(tyyppi);
							if(tyopisteet != null){
								tyopisteet.add(ts.getTyopisteid());
							}
						}
					}
					doc.recycle();
				}
			}
//			System.out.println(tyopistemap);
//			for(String tyyppi: Arrays.asList("ovi","karmi","kynnys")){
//				
//			}
			boolean loytyy_oven_tuotantopolulta = false;
			boolean loytyy_karmin_tuotantopolulta = false;
			boolean loytyy_kynnyksen_tuotantopolulta = false;
			if(tyopistemap.get("ovi").contains(tyopisteid)){
				loytyy_oven_tuotantopolulta = true;
			}
			if(tyopistemap.get("karmi").contains(tyopisteid)){
				loytyy_karmin_tuotantopolulta = true;
			}
			if(tyopistemap.get("kynnys").contains(tyopisteid)){
				loytyy_kynnyksen_tuotantopolulta = true;
			}
			if("ovi".equals(tyotyyppi)){
				if(loytyy_oven_tuotantopolulta){
					return_value = true;
				}
			}
			if("karmi".equals(tyotyyppi)){
				if(!loytyy_oven_tuotantopolulta && loytyy_karmin_tuotantopolulta){
					return_value = true;
				}
			}
			if("kynnys".equals(tyotyyppi)){
				if(!loytyy_oven_tuotantopolulta && !loytyy_karmin_tuotantopolulta && loytyy_kynnyksen_tuotantopolulta){
					return_value = true;
				}
			}
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} 
//		System.out.println("return_value: " + return_value);
		return return_value;
	}
	
	private static void vahenna_varastosaldosta(
			HashMap<String, Tuotantopolku> tuotantopolut,
			String tyopisteid,
			HashMap<String, Double> varastosaldosta_vahennettavat_oviidt) {
		return;
	}

	private static void vahenna_varastosaldosta2(
			HashMap<String, Tuotantopolku> tuotantopolut,
			String tyopisteid,
			HashMap<String, Double> varastosaldosta_vahennettavat_oviidt) {
		Basics basics = new Basics();
		Database varasto_db = null; 
		Document varasto_doc = null;
		Database tuotanto_db = null; 
		View tuotanto_view = null;
		Document tuotanto_doc = null;
		try {
			tuotanto_db = basics.getDatabase();
			tuotanto_view = tuotanto_db.getView("tyotbyoviid");
			
			// Suoritetaan koodi vain tuotantosovelluksessa
			if (!basics.getDatabase().getFileName().contains("template")) {
				varasto_db = basics.getSession().getDatabase("", "varastohallinta.nsf");
				if(Arrays.asList(
						//Katkonta
						"163393AC50E16BB5C22584D500301BDE",
						//Katkonta paneeliovet
						"994BA3DE867518C0C22584E900441FD2",
						//Karmin kasaus
						"E0201F3325EAC6D7C22584E90031D077",
						//POA karmin kasaus
						"FB240AC3EB35B209C22584E90031C6FF",
						//Kokoonpano
						"3E2A79F83412980EC22588590027119C"
					).contains(tyopisteid)){
					for (String oviid : varastosaldosta_vahennettavat_oviidt
							.keySet()) {
						boolean saa_vahentaa = false;
						String tyotyyppi = "ovi";
						if(oviid.contains("karmi")){
							tyotyyppi = "karmi";
							oviid = oviid.substring(0,oviid.indexOf("karmi"));
						}
						if(oviid.contains("kynnys")){
							tyotyyppi = "kynnys";
							oviid = oviid.substring(0,oviid.indexOf("kynnys"));
						}
						if("ovi".equals(tyotyyppi)){
							saa_vahentaa = Tuotannonohjaus_cacheton.tarkista_saako_tavaraa_vahentaa_varastosta(tuotantopolut,tuotanto_db, tuotanto_view, tuotanto_doc, oviid, tyotyyppi, tyopisteid);
						}
						
						//						System.out.println("saa_vahentaa: " + saa_vahentaa);
						
						if(saa_vahentaa){
							double maara = varastosaldosta_vahennettavat_oviidt
							.get(oviid);
							varasto_doc = varasto_db.createDocument();
							varasto_doc.replaceItemValue("form", "saldovahennys");
							varasto_doc.replaceItemValue("tyopisteid", tyopisteid);
							varasto_doc.replaceItemValue("oviid", oviid);
							varasto_doc.replaceItemValue("tyotyyppi", tyotyyppi);
							varasto_doc.replaceItemValue("maara", maara);
							varasto_doc.computeWithForm(false, false);
//							varasto_doc.save();
							varasto_doc.recycle();
						}
					}
				}
			}
		} catch (NotesException e) {
			e.printStackTrace();
		}
		Basics.incinerate(varasto_doc, varasto_db, tuotanto_db, tuotanto_view, tuotanto_doc);
	}

	public String peru_yksi_ovi_viivakoodilla(String viivakoodi,
			String tyopisteid, String tyyppi) {
		return this.peru_yksi_ovi_viivakoodilla(viivakoodi, tyopisteid, tyyppi,
				null);
	}

	public String peru_yksi_ovi_viivakoodilla2(String viivakoodi,
			String tyopisteid, String tyyppi) {
		return this.peru_yksi_ovi_viivakoodilla(viivakoodi, tyopisteid, tyyppi,
				null);
	}

	public String peru_yksi_ovi_viivakoodilla(String viivakoodi,
			String tyopisteid, String tyyppi, String kone) {
 
		// Perustarkistukset ennen tietokantahakuja
		if (viivakoodi == null || "".equals(viivakoodi.trim())) {
			return "VIRHE: Viivakoodi tyhjä – lue viivakoodi uudelleen";
		}
		viivakoodi = viivakoodi.trim();
		if (tyopisteid == null || "".equals(tyopisteid)) {
			return "VIRHE: Työpistettä ei valittu (viivakoodi " + viivakoodi
					+ ")";
		}
		if (tyyppi == null || "ovi".equals(tyyppi)) {
			tyyppi = "";
		}
		String tyopisteen_nimi = this.tyopistenimi(tyopisteid);
 
		String viesti = null;
		Basics p = new Basics();
		Session session = p.getSession();
		Database aikatauludb = null;
		View view1 = null;
		Document ovidoc = null;
		View view2 = null;
		Database db = null;
		View view3 = null;
		Document tilausdoc = null;
		Document tyodoc = null;
		boolean tyo_peruutettu = false;
		String tilaussarjaid = null;
		try {
 
			aikatauludb = session.getDatabase("", "Edux/ovihallinta.nsf");
			view1 = aikatauludb.getView("ovetbyViivakoodi");
			view1.setAutoUpdate(false);
			view3 = aikatauludb.getView("tilauksetbyTilausID");
			view3.setAutoUpdate(false);
			if (tuotanto) {
				db = new Basics().getDatabase();
			} else {
				db = new Basics().getSession().getDatabase("",
						"edux/tuotanto.nsf");
			}
 
			view2 = db.getView("TyotbyOviID");
			view2.refresh();
			ovidoc = view1.getDocumentByKey(viivakoodi, true);
 
			if (ovidoc == null) {
				viesti = "VIRHE: Peruutus: viivakoodilla " + viivakoodi
						+ " ei löytynyt ovea";
			} else {
				String tilausid = ovidoc.getItemValueString("tilausid");
				tilausdoc = view3.getDocumentByKey(tilausid, true);
				String oviid = ovidoc.getItemValueString("oviid");
				String hakusana = oviid + tyyppi;
				tyodoc = view2.getDocumentByKey(hakusana, true);
				boolean tyo_vanhentunut = false;
				if (tyodoc == null) {
					// Työ pudonnut kuittausnäkymästä -> haetaan kaikista töistä
					tyodoc = hae_vanhentunut_tyo(db.getView(KAIKKI_TYOT_NAKYMA), hakusana);
					tyo_vanhentunut = (tyodoc != null);
				}
 
				if (tilausdoc == null) {
					viesti = "VIRHE: Peruutus: viivakoodin " + viivakoodi
							+ " ovelle ei löytynyt tilausta";
				} else if (tyodoc == null) {
					viesti = "VIRHE: Peruutus: viivakoodilla " + viivakoodi
							+ " ei löytynyt tuotannon työtä ("
							+ tyyppiteksti(tyyppi) + ")";
				} else {
					tilaussarjaid = tyodoc.getItemValueString("tilaussarjaid");
					String tuotantopolkuid = tyodoc
							.getItemValueString("tuotantopolkuid");
					String ovinumero = tyodoc.getItemValueString("nro");
					Tuotantopolku tp = this.getTuotantopolut().get(
							tuotantopolkuid);
					String tuotantostep = null;
					String stepin_nimi = null;
					if (tp != null) {
						for (Tuotantostep step : tp.getStepit().values()) {
							if (tyopisteid.equals(step.getTyopisteid())) {
								tuotantostep = step.getId();
								stepin_nimi = step.getOtsikko();
							}
						}
					}
 
					if (tp == null) {
						viesti = "VIRHE: Peruutus: oven " + ovinumero + " ("
								+ viivakoodi + ") tuotantopolkua ei löytynyt";
					} else if (tuotantostep == null) {
						viesti = "VIRHE: Peruutus: oven " + ovinumero + " ("
								+ viivakoodi + ") tuotantopolulla \""
								+ tp.getNimi()
								+ "\" ei ole työvaihetta työpisteelle "
								+ tyopisteen_nimi;
					} else {
						Solutyo tyo = this.hae_tyo_viivakoodilla(this
								.getTuotantopolut(), ovidoc, tyodoc,
								tyopisteid, tilausdoc);
 
						if (tyo == null) {
							viesti = "VIRHE: Peruutus: " + stepin_nimi + " "
									+ ovinumero
									+ ": työn tietojen haku epäonnistui";
						} else {
							if ("".equals(tyo.getTila())) {
								tyo.Aloita(tyodoc);
							}
							String rivitunniste = tyo.getOvinumero() + " "
									+ tyyppi;
							int valmiina = (int) tyo.getValmiina_kpl() - 1;
							String tilanne = valmiina + "/"
									+ (int) tyo.getKpl();
							String tilanne2 = "0/" + (int) tyo.getKpl();
							if (tyo.getValmiina_kpl() > 0) {
								if (tyo_vanhentunut) {
									merkitse_palautetuksi(tyodoc);
								}
								int alaskirjaus = (int) (tyo.getKpl() - 1);
								boolean oli_valmis = "Valmis".equals(tyo
										.getTila());
								if (oli_valmis) {
									tilanne = alaskirjaus + "/"
											+ (int) tyo.getKpl();
								}
								if (tyo.peru_viivakoodilla_yksi_ovi(tyodoc,
										this, session, kone)) {
									if (oli_valmis) {
										tyo_peruutettu = true;
									}
									viesti = "Peruttu: " + stepin_nimi + " "
											+ rivitunniste + " (valmiina "
											+ tilanne + ")";
								} else {
									viesti = "VIRHE: Peruutus: " + stepin_nimi
											+ " " + rivitunniste
											+ ": peruutuksen tallennus epäonnistui (valmiina "
											+ (int) tyo.getValmiina_kpl() + "/"
											+ (int) tyo.getKpl() + ")";
								}
							} else if ("Valmis".equals(tyo.getTila())) {
 
								if (tyo_vanhentunut) {
									merkitse_palautetuksi(tyodoc);
								}
								Tuotannonohjaus_cacheton
										.tallenna_kuittaus_lokiin(tyo,
												-(int) tyo.getKpl(), kone);
 
								tyo_peruutettu = true;
								tyo.Perukuittaus_viivakoodilla(tyodoc, session);
								viesti = "Peruttu: " + stepin_nimi + " "
										+ rivitunniste + " (valmiina "
										+ tilanne2 + ")";
							} else {
								viesti = "Peruutus: " + stepin_nimi + " "
										+ rivitunniste
										+ ": ei peruttavaa kuittausta (valmiina "
										+ tilanne2 + ")";
							}
						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			viesti = "VIRHE: Järjestelmävirhe peruttaessa viivakoodia "
					+ viivakoodi + " (" + virheteksti(e) + ")";
		}
		Basics.incinerate(ovidoc, tilausdoc, tyodoc, view1, view2, view3,
				aikatauludb, db);
 
		if (viesti == null) {
			viesti = "VIRHE: Tuntematon virhe peruttaessa viivakoodia "
					+ viivakoodi;
		}
 
		if (tyo_peruutettu) {
			Tuotannonohjaus.varmista_etta_sarja_tyolistalla(tilaussarjaid,
					tyopisteid);
		}
		return viesti;
	}


	// apufunktio, jolla haetaan dokumentin kentästä date-arvo
	public static Calendar KenttatoCalendar(Document doc, String kentta) {
		Calendar retcal = null;
		try {
			if (doc.hasItem(kentta)) {
				if (doc.getFirstItem(kentta).getDateTimeValue() != null) {
					retcal = Calendar.getInstance(Locale.GERMAN);
					retcal.setTime(doc.getFirstItem(kentta).getDateTimeValue()
							.toJavaDate());
				}
			}
		} catch (NotesException e) {
			e.printStackTrace();
		}
		return retcal;
	}

	public static Solutyo hae_tyo_viivakoodilla(
			HashMap<String, Tuotantopolku> tuotantopolut, Document ovidoc,
			Document tyodoc, String tyopisteid, Document tilausdoc) {
		Solutyo solutyo = null;
		try {
			if (ovidoc != null && tilausdoc != null) {
				String oviid = ovidoc.getItemValueString("oviid");
				if (tyodoc != null) {
					String tuotantopolkuid = tyodoc
							.getItemValueString("tuotantopolkuid");
					Tuotantopolku tp = tuotantopolut.get(tuotantopolkuid);
					Tuotantostep step = null;
					for (String key : tp.getStepit().keySet()) {
						Tuotantostep ts = tp.getStepit().get(key);

						if (ts.getTyopisteid().equals(tyopisteid)) {
							step = ts;
							break;
						}
					}
					if (step != null) {
						Date deadline = null;
						Calendar deadline_calendar = Tuotannonohjaus_cacheton
								.KenttatoCalendar(tyodoc, "deadline");
						if (deadline_calendar != null) {
							deadline = deadline_calendar.getTime();
						}
						solutyo = new Solutyo();
						solutyo.setMerkki(tilausdoc
								.getItemValueString("merkki"));
						solutyo.setOviid(oviid);
						solutyo.setTuotantopolkuid(tuotantopolkuid);
						solutyo.setTuotantostepid(step.getId());
						solutyo.setTilausid(tyodoc
								.getItemValueString("tilausid"));
						solutyo.setKpl(tyodoc.getItemValueDouble("kpl"));
						solutyo.setTuotantosarjaid(ovidoc
								.getItemValueString("tilaussarjaid"));
						String pariovi = ovidoc.getItemValueString("pariovi");
						solutyo.setPariovi(pariovi);
						solutyo.setTuotantopolkuid(tyodoc
								.getItemValueString("tuotantopolkuid"));
						solutyo.setOvinumero(tyodoc.getItemValueString("nro"));
						solutyo.setTyopisteid(step.getTyopisteid());
						solutyo.setDeadline(deadline);
						// solutyo.setOvirakenne(rakenne);

						Vector<String> valmiina_kpl_lista = tyodoc
								.getItemValue("valmiina_kpl_lista");
						valmiina_kpl_lista = tarkista_multivaluefieldin_tietojen_haku(
								tyodoc, valmiina_kpl_lista,
								"valmiina_kpl_lista");
						Vector<String> aloitukset = tyodoc
								.getItemValue("aloitukset");
						aloitukset = tarkista_multivaluefieldin_tietojen_haku(
								tyodoc, aloitukset, "aloitukset");
						Vector<String> kuittaukset = tyodoc
								.getItemValue("kuittaukset");
						kuittaukset = tarkista_multivaluefieldin_tietojen_haku(
								tyodoc, kuittaukset, "kuittaukset");

						for (String aloitus : aloitukset) {
							if (aloitus.contains(solutyo.getTuotantostepid())) {
								solutyo.setTila("Aloitettu");
							}
						}
						for (String kuittaus : kuittaukset) {
							if (kuittaus.contains(solutyo.getTuotantostepid())) {
								solutyo.setTila("Valmis");
							}
						}

						solutyo.setValmiina_kpl(Tuotannonohjaus
								.hae_kpl_valmiina(valmiina_kpl_lista, solutyo));
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return solutyo;
	}

	public static Solutyo hae_tyo_viivakoodilla2(
			HashMap<String, Tuotantopolku> tuotantopolut, Document ovidoc,
			Document tyodoc, String tyopisteid) {
		Solutyo solutyo = null;
		try {
			SimpleDateFormat sdf2 = new SimpleDateFormat("dd.MM.yyyy HH:mm",
					Locale.GERMAN);
			if (ovidoc != null) {
				String oviid = ovidoc.getItemValueString("oviid");
				if (tyodoc != null) {
					String tuotantopolkuid = tyodoc
							.getItemValueString("tuotantopolkuid");
					Tuotantopolku tp = tuotantopolut.get(tuotantopolkuid);
					Tuotantostep step = null;
					for (String key : tp.getStepit().keySet()) {
						Tuotantostep ts = tp.getStepit().get(key);

						if (ts.getTyopisteid().equals(tyopisteid)) {
							step = ts;
							break;
						}
					}
					if (step != null) {
						Date deadline = null;
						Calendar deadline_calendar = Tuotannonohjaus_cacheton
								.KenttatoCalendar(tyodoc, "deadline");
						if (deadline_calendar != null) {
							deadline = deadline_calendar.getTime();
						}
						solutyo = new Solutyo();
						solutyo.setOviid(oviid);
						solutyo.setTuotantopolkuid(tuotantopolkuid);
						solutyo.setTuotantostepid(step.getId());
						solutyo.setTilausid(tyodoc
								.getItemValueString("tilausid"));
						solutyo.setKpl(tyodoc.getItemValueDouble("kpl"));
						solutyo.setTuotantosarjaid(ovidoc
								.getItemValueString("tilaussarjaid"));
						String pariovi = ovidoc.getItemValueString("pariovi");
						solutyo.setPariovi(pariovi);
						solutyo.setTuotantopolkuid(tyodoc
								.getItemValueString("tuotantopolkuid"));
						solutyo.setOvinumero(tyodoc.getItemValueString("nro"));
						solutyo.setTyopisteid(step.getTyopisteid());
						solutyo.setDeadline(deadline);
						// solutyo.setOvirakenne(rakenne);

						Vector<String> valmiina_kpl_lista = tyodoc
								.getItemValue("valmiina_kpl_lista");
						valmiina_kpl_lista = tarkista_multivaluefieldin_tietojen_haku(
								tyodoc, valmiina_kpl_lista,
								"valmiina_kpl_lista");
						Vector<String> aloitukset = tyodoc
								.getItemValue("aloitukset");
						aloitukset = tarkista_multivaluefieldin_tietojen_haku(
								tyodoc, aloitukset, "aloitukset");
						Vector<String> kuittaukset = tyodoc
								.getItemValue("kuittaukset");
						kuittaukset = tarkista_multivaluefieldin_tietojen_haku(
								tyodoc, kuittaukset, "kuittaukset");

						for (String aloitus : aloitukset) {
							if (aloitus.contains(solutyo.getTuotantostepid())) {
								solutyo.setTila("Aloitettu");
							}
						}
						for (String kuittaus : kuittaukset) {
							if (kuittaus.contains(solutyo.getTuotantostepid())) {
								solutyo.setTila("Valmis");
							}
						}

						HashMap<String, String> kuittaukset_map = new HashMap<String, String>();
						// Kuittauksissa on tuotantosteppien
						// valmistumiskuittaukset
						for (int i = 0; i < kuittaukset.size(); i++) {
							String arvo = kuittaukset.elementAt(i).toString();
							String[] value_split = arvo.split("\\|");
							// tuotantostepid|kuittauspv|kuittaaja
							int sarakei = 0;
							String tsid = "";
							String kuittauspv = "";
							String kuittaaja = "";
							String kone = "";
							for (String sarakearvo : value_split) {
								sarakei++;
								if (sarakei == 1) {
									tsid = sarakearvo;
								}
								if (sarakei == 2) {
									kuittauspv = sarakearvo;
								}
								if (sarakei == 3) {
									kuittaaja = sarakearvo;
								}
								if (sarakei == 4) {
									kone = sarakearvo;
								}
							}
							kuittaukset_map.put(tsid, kuittauspv + "|"
									+ kuittaaja + "|" + kone);
						}

						if (kuittaukset_map.containsKey(solutyo
								.getTuotantostepid())) {

							Date pdate = null;
							try {
								String[] value_split = kuittaukset_map.get(
										solutyo.getTuotantostepid()).split(
										"\\|");
								int sarakei = 0;
								for (String sarakearvo : value_split) {
									sarakei++;
									if (sarakei == 1) {
										pdate = sdf2.parse(sarakearvo);

									}
									if (sarakei == 2) {
										solutyo.setKuittaaja(sarakearvo);
									}
									if (sarakei == 3) {
										// if(!"null".equals(sarakearvo)){
										solutyo.setKone(sarakearvo);
										// }
									}
								}
								solutyo.setKuitattu(pdate);
								// st.setTila("Valmis");
							} catch (ParseException e) {
								// TODO Auto-generated catch block
								e.printStackTrace();
							}

						}

						solutyo.setValmiina_kpl(Tuotannonohjaus
								.hae_kpl_valmiina(valmiina_kpl_lista, solutyo));
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return solutyo;
	}

	public static Solutyo hae_tyo_viivakoodilla3(
			HashMap<String, Tuotantopolku> tuotantopolut,
			Document tyodoc, String tyopisteid) {
		Solutyo solutyo = null;
		try {
			SimpleDateFormat sdf2 = new SimpleDateFormat("dd.MM.yyyy HH:mm",
					Locale.GERMAN);
				if (tyodoc != null) {
					String oviid = tyodoc.getItemValueString("oviid");
					String tuotantopolkuid = tyodoc
							.getItemValueString("tuotantopolkuid");
					Tuotantopolku tp = tuotantopolut.get(tuotantopolkuid);
					Tuotantostep step = null;
					for (String key : tp.getStepit().keySet()) {
						Tuotantostep ts = tp.getStepit().get(key);

						if (ts.getTyopisteid().equals(tyopisteid)) {
							step = ts;
							break;
						}
					}
					if (step != null) {
						Date deadline = null;
						Calendar deadline_calendar = Tuotannonohjaus_cacheton
								.KenttatoCalendar(tyodoc, "deadline");
						if (deadline_calendar != null) {
							deadline = deadline_calendar.getTime();
						}
						solutyo = new Solutyo();
						solutyo.setOviid(oviid);
						solutyo.setTuotantopolkuid(tuotantopolkuid);
						solutyo.setTuotantostepid(step.getId());
						solutyo.setTilausid(tyodoc
								.getItemValueString("tilausid"));
						solutyo.setKpl(tyodoc.getItemValueDouble("kpl"));
//						solutyo.setTuotantosarjaid(ovidoc
//								.getItemValueString("tilaussarjaid"));
//						String pariovi = ovidoc.getItemValueString("pariovi");
//						solutyo.setPariovi(pariovi);
						solutyo.setTuotantopolkuid(tyodoc
								.getItemValueString("tuotantopolkuid"));
						solutyo.setOvinumero(tyodoc.getItemValueString("nro"));
						solutyo.setTyopisteid(step.getTyopisteid());
						solutyo.setDeadline(deadline);
						// solutyo.setOvirakenne(rakenne);

						Vector<String> valmiina_kpl_lista = tyodoc
								.getItemValue("valmiina_kpl_lista");
						valmiina_kpl_lista = tarkista_multivaluefieldin_tietojen_haku(
								tyodoc, valmiina_kpl_lista,
								"valmiina_kpl_lista");
						Vector<String> aloitukset = tyodoc
								.getItemValue("aloitukset");
						aloitukset = tarkista_multivaluefieldin_tietojen_haku(
								tyodoc, aloitukset, "aloitukset");
						Vector<String> kuittaukset = tyodoc
								.getItemValue("kuittaukset");
						kuittaukset = tarkista_multivaluefieldin_tietojen_haku(
								tyodoc, kuittaukset, "kuittaukset");

						for (String aloitus : aloitukset) {
							if (aloitus.contains(solutyo.getTuotantostepid())) {
								solutyo.setTila("Aloitettu");
							}
						}
						for (String kuittaus : kuittaukset) {
							if (kuittaus.contains(solutyo.getTuotantostepid())) {
								solutyo.setTila("Valmis");
							}
						}

						HashMap<String, String> kuittaukset_map = new HashMap<String, String>();
						// Kuittauksissa on tuotantosteppien
						// valmistumiskuittaukset
						for (int i = 0; i < kuittaukset.size(); i++) {
							String arvo = kuittaukset.elementAt(i).toString();
							String[] value_split = arvo.split("\\|");
							// tuotantostepid|kuittauspv|kuittaaja
							int sarakei = 0;
							String tsid = "";
							String kuittauspv = "";
							String kuittaaja = "";
							String kone = "";
							for (String sarakearvo : value_split) {
								sarakei++;
								if (sarakei == 1) {
									tsid = sarakearvo;
								}
								if (sarakei == 2) {
									kuittauspv = sarakearvo;
								}
								if (sarakei == 3) {
									kuittaaja = sarakearvo;
								}
								if (sarakei == 4) {
									kone = sarakearvo;
								}
							}
							kuittaukset_map.put(tsid, kuittauspv + "|"
									+ kuittaaja + "|" + kone);
						}

						if (kuittaukset_map.containsKey(solutyo
								.getTuotantostepid())) {

							Date pdate = null;
							try {
								String[] value_split = kuittaukset_map.get(
										solutyo.getTuotantostepid()).split(
										"\\|");
								int sarakei = 0;
								for (String sarakearvo : value_split) {
									sarakei++;
									if (sarakei == 1) {
										pdate = sdf2.parse(sarakearvo);

									}
									if (sarakei == 2) {
										solutyo.setKuittaaja(sarakearvo);
									}
									if (sarakei == 3) {
										// if(!"null".equals(sarakearvo)){
										solutyo.setKone(sarakearvo);
										// }
									}
								}
								solutyo.setKuitattu(pdate);
								// st.setTila("Valmis");
							} catch (ParseException e) {
								// TODO Auto-generated catch block
								e.printStackTrace();
							}

						}

						solutyo.setValmiina_kpl(Tuotannonohjaus
								.hae_kpl_valmiina(valmiina_kpl_lista, solutyo));
					}
				}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return solutyo;
	}

	public static Vector<String> tarkista_multivaluefieldin_tietojen_haku(
			Document doc, Vector<String> lista, String kenttanimi) {
		try {
			String stringValue = doc.getItemValueString(kenttanimi).trim();
			if (lista.size() == 0) {
				if (!"".equals(stringValue)) {
					lista.add(stringValue);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return lista;
	}

	public void tayta_tyopisteet() {
		try {

			// ALUSTETAAN LISTA TYÖPISTEISTÄ
			// Database db = new Basics().getDatabase();
			// Database db = new Basics().getSession().getDatabase("",
			// "edux/tuotanto.nsf");

			Database db = null;
			// if (tuotanto) {
			// db = new Basics().getDatabase();
			// } else {
			db = new Basics().getSession().getDatabase("", "edux/tuotanto.nsf");
			// }
			View haku = db.getView("Tyopisteet");
			haku.refresh();
			haku.setAutoUpdate(false);

			ViewEntryCollection vec = haku.getAllEntries();
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextve = null;
			while (ve != null) {

				if (ve.isDocument() && ve.isValid()) {
					Document tpdoc = ve.getDocument();
					String nimi = tpdoc.getItemValueString("Nimi");
					String poistettu = tpdoc.getItemValueString("poistettu");

					if (!"Kyllä".equals(poistettu)) {
						Tyopiste tp = new Tyopiste();
						tp.setNimi(nimi);
						tp.setPvkapasiteetti(tpdoc
								.getItemValueDouble("Paivakapasiteetti"));
						tp.setAikataulu(tpdoc.getItemValueInteger("Aikataulu"));
						tp.setNaytalakanassa("1".equals(tpdoc
								.getItemValueString("NaytaLakanassa")));
						String tpid = tpdoc.getItemValueString("TyopisteID");
						tp.setTyopisteid(tpid);
						getTyopisteet().put(tpid, tp);
						getSuodatus_tyopiste().add(tp.getNimi() + "|" + tpid);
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
	}

	// public void tayta_tuotantopolut(){
	// try{
	//			
	// }
	// catch(Exception e){
	// e.printStackTrace();
	// }
	// }

	public Vector<String> getKayttajapisteet() {
		// this.getPakkausvaiheet().clear();
		Vector<String> ret = new Vector<String>();
		Basics perus = new Basics();
		Database db = null;
		// Database db = perus.getDatabase();
		Session session = perus.getSession();
		try {
			// if (tuotanto) {
			// db = perus.getDatabase();
			// } else {
			db = session.getDatabase("", "edux/tuotanto.nsf");
			// }
			String uname = session.createName(session.getEffectiveUserName())
					.getCommon();
			Document kdoc = db.getView("(kayttajahakubyKayttajatunnus)")
					.getDocumentByKey(uname, true);
			if (kdoc != null) {
				if (kdoc.hasItem("Tyopisteet")) {
					Vector<String> arvot = kdoc.getItemValue("Tyopisteet");
					arvot = tarkista_multivaluefieldin_tietojen_haku(kdoc,
							arvot, "Tyopisteet");
					for (String arvo : arvot) {
						if (getTyopisteet().containsKey(arvo)) {
							String pisteen_nimi = getTyopisteet().get(arvo)
									.getNimi();
							ret.add(pisteen_nimi + "|" + arvo);
						}
					}
				}

			}

			Basics.incinerate(kdoc);
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(db);

		return ret;
	}

	public String tyopistenimi(String tyopisteid) {
		String ret = tyopisteid;
		if (tyopisteid != null) {
			if (getTyopisteet().containsKey(tyopisteid)) {
				return getTyopisteet().get(tyopisteid).getNimi();
			}
		}

		return ret;
	}

	public void blankRefresh() {

	}

	public void tayta_tuotantopolut() {
		Basics p = new Basics();
		Database db = null;
		View haku = null;
		View stephaku = null;
		ViewEntryCollection vec = null;
		try {
			db = p.getSession().getDatabase("", "edux/tuotanto.nsf");
			// ALUSTETAAN TUOTANTOPOLUT JA NIIDEN STEPIT
			haku = db.getView("Tuotantopolut");
			stephaku = db.getView("TuotantostepitbyTuotantopolkuID");
			stephaku.setAutoUpdate(false);
			haku.setAutoUpdate(false);
			vec = haku.getAllEntries();
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextve = null;
			while (ve != null) {

				if (ve.isDocument() && ve.isValid()) {
					Document tpdoc = ve.getDocument();

					String id = tpdoc.getItemValueString("TuotantopolkuID");
					String nimi = tpdoc.getItemValueString("Nimi");
					Tuotantopolku tp = new Tuotantopolku();
					tp.setId(id);
					tp.setNimi(nimi);
					tp.setIndeksi(tpdoc.getItemValueDouble("Indeksi"));
					Vector<String> pal = tpdoc.getItemValue("Tuoteryhmat");
					pal = this.tarkista_multivaluefieldin_tietojen_haku(tpdoc,
							pal, "Tuoteryhmat");
					String[] criteria = new String[pal.size()];
					tp.setTuoteryhmat((String[]) pal.toArray(criteria));
					ViewEntryCollection vec2 = stephaku.getAllEntriesByKey(id,
							true);
					ViewEntry ve2 = vec2.getFirstEntry();
					while (ve2 != null) {

						if (ve2.isDocument() && ve2.isValid()) {
							Document tsdoc = ve2.getDocument();
							Tuotantostep ts = new Tuotantostep();
							ts.setJarjestys(tsdoc
									.getItemValueDouble("Jarjestys"));
							ts.setOtsikko(tsdoc.getItemValueString("Nimi"));
							ts.setProsentti(tsdoc
									.getItemValueDouble("Prosentti"));
							ts.setTyopisteid(tsdoc
									.getItemValueString("TyopisteID"));
							Vector<String> merkkivalinnat = tsdoc
									.getItemValue("Merkkivalinnat");
							merkkivalinnat = this
									.tarkista_multivaluefieldin_tietojen_haku(
											tsdoc, merkkivalinnat,
											"Merkkivalinnat");
							// if (tsdoc.hasItem("Merkkivalinnat")){
							// ts.setKuittausmerkit(tsdoc.getItemValue("Merkkivalinnat"));
							// }
							ts.setKuittausvaihe("1".equals(tsdoc
									.getItemValueString("Kuittausvaihe")));
							String stepid = tsdoc
									.getItemValueString("TuotantoStepID");
							ts.setId(stepid);
							tp.getStepit().put(stepid, ts);
							tsdoc.recycle();
							tsdoc = null;
						}

						ViewEntry nextve2 = vec2.getNextEntry(ve2);
						ve2.recycle();
						ve2 = null;
						ve2 = nextve2;
					}

					tp.jarjesta_stepit();
					getTuotantopolut().put(id, tp);
					tpdoc.recycle();
					tpdoc = null;
				}

				nextve = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(haku, vec);
	}

	public Vector<Reklamaatio> reklamaatiolista(String valittu_piste,
			String hakusana) {
		Vector<Reklamaatio> ret = new Vector<Reklamaatio>();

		Basics p = new Basics();
		Database db = p.getDatabase();
		Database pronet_db = null;
		Document ovidoc = null;
		View ovihaku = null;
		View rekut = null;
		DocumentCollection coll = null;
		// Document ovidoc2 = null;
		try {
			pronet_db = p.getSession().getDatabase("", "edux/ovihallinta.nsf");
			rekut = db.getView("AvoimetReklamaatiot");
			rekut.setAutoUpdate(false);
			// View tyohaku = db.getView("TyotbyOviID");
			// tyohaku.setAutoUpdate(false);
			ovihaku = pronet_db.getView("(ovetbyOviID)");
			ovihaku.setAutoUpdate(false);
			coll = rekut.getAllDocumentsByKey("1", true);
			Document doc = coll.getFirstDocument();
			while (doc != null) {
				Reklamaatio rekku = new Reklamaatio(doc);
				rekku.setReklamaatioid(doc.getItemValueString("id"));
				String oviid = doc.getItemValueString("oviid");
				String parioven_puoli = doc
						.getItemValueString("parioven_puoli");
				if ("".equals(parioven_puoli)) {
					parioven_puoli = "Ei tiedossa";
				}
				if ("kayntiovi".equals(parioven_puoli)) {
					parioven_puoli = "(parioven käyntiovi)";
				}
				if ("vasikka".equals(parioven_puoli)) {
					parioven_puoli = "(parioven vasikka)";
				}
				rekku.setParioven_puoli(parioven_puoli);
				String tilaussarjaid = null;
				// String tilaussarjan_nimi = null;
				ovidoc = ovihaku.getDocumentByKey(oviid, true);
				String viivakoodi = null;
				if (ovidoc != null) {
					tilaussarjaid = ovidoc.getItemValueString("tilaussarjaid");
					Tilaussarja ts = this.getTilaussarjatByTilaussarjaid().get(
							tilaussarjaid);
					if (ts != null) {
						rekku.setSarjan_nimi(ts.getNimi());
					}
					// ovidoc2 = ovihaku.getDocumentByKey(oviid,true);
					// System.out.println("ovidoc2: " + ovidoc2);
					// if(ovidoc2 != null){
					viivakoodi = ovidoc.getItemValueString("viivakoodi");
					// }
					// System.out.println("viivakoodi: " + viivakoodi);
					ovidoc.recycle();
				}
				Vector<String> sM = doc.getItemValue("Kuittaukset");
				sM = this.tarkista_multivaluefieldin_tietojen_haku(doc, sM,
						"Kuittaukset");
				HashMap<String, String> kuittaukset = new HashMap<String, String>();
				String ovinumero = doc.getItemValueString("ovinumero");
				// haetaan tehdyt kuittausmerkinnät Kuittaukset -kentästä
				for (int i = 0; i < sM.size(); i++) {
					String arvo = sM.elementAt(i).toString();
					String[] value_split = arvo.split("\\|");
					kuittaukset.put(value_split[0], value_split[1]);

				}

				if (getTuotantopolut().containsKey(rekku.getTuotantopolkuid())) {
					// merkitään kuittaukset-muuttujaan tyhjänä ne vaiheet,
					// jotka rekulle pitää tehdä.
					Tuotantopolku tp = getTuotantopolut().get(
							rekku.getTuotantopolkuid());
					double ekanumero = 0;
					double viimeinennumero = 0;
					String ekavaihe = rekku.getPalautusvaiheid();
					if (tp.getStepit().containsKey(ekavaihe)) {
						ekanumero = tp.getStepit().get(ekavaihe).getJarjestys();
					}
					String viimeinenvaihe = rekku.getPalautettuvaiheesta();
					if (tp.getStepit().containsKey(viimeinenvaihe)) {
						viimeinennumero = tp.getStepit().get(viimeinenvaihe)
								.getJarjestys();
					}
					for (String tsid : tp.getStepit().keySet()) {
						Tuotantostep ts = tp.getStepit().get(tsid);
						// if (ts.getJarjestys()>=ekanumero &&
						// ts.getJarjestys()<=viimeinennumero){
						// 01.06.2021 Tehty muutos:
						// Vaiheeessa, jossa palautus on tehty ei näytetä
						// palautuksia
						// Ainoastaan aikaisemmissa vaiheissa
						if (ts.getJarjestys() >= ekanumero
								&& ts.getJarjestys() < viimeinennumero) {
							if (!kuittaukset.containsKey(tsid)) {
								kuittaukset.put(tsid, "");
							}
						}
					}

				}

				boolean naytalistalla = false;

				// näytetään listalla, vain jos vaihe on tekemättä ja kuuluu
				// valitun pisteen työlistalle
				// varmaan pitää vielä laittaa rajaus, että näkyy vasta, kun
				// edellinen vaihe on kuitattu
				boolean hakusanahaku = false;
				if (hakusana == null) {
					hakusana = "";
				}
				if (ovinumero.contains(hakusana) || "".equals(hakusana)) {
					hakusanahaku = true;
				}
				if (viivakoodi != null && !"".equals(viivakoodi)) {
					if (hakusana.trim().equals(viivakoodi.trim())) {
						hakusanahaku = true;
					}
				}
				for (String tsid : kuittaukset.keySet()) {
					if ("".equals(kuittaukset.get(tsid))) {
						if (getTuotantopolut().containsKey(
								rekku.getTuotantopolkuid())) {
							Tuotantopolku tp = getTuotantopolut().get(
									rekku.getTuotantopolkuid());
							if (tp.getStepit().containsKey(tsid)) {
								Tuotantostep ts = tp.getStepit().get(tsid);
								if (ts.getTyopisteid().equals(valittu_piste)) {
									naytalistalla = true;
								}
							}
						}
					}
				}

				if (naytalistalla) {
					// System.out.println(hakusanahaku + " - " + ovinumero);
					if (hakusanahaku) {
						boolean lisaa = true;
						// if (!"Kaikki".equals(this.getValittusarja())){
						// if (!getValittusarja().equals(rekku.getSarjaid())){
						// lisaa = false;
						// }
						// }
						if (lisaa) {

							Vector<String> kommentit = doc
									.getItemValue("kommentit");
							kommentit = this
									.tarkista_multivaluefieldin_tietojen_haku(
											doc, kommentit, "kommentit");
							if (kommentit.size() > 0) {
							}
							rekku.setKommentit(kommentit);

							rekku.setKuittaukset(kuittaukset);
							ret.add(rekku);
						}
					}
				}
				// setKuittaukset
				Document nextd = coll.getNextDocument(doc);
				doc.recycle();
				doc = null;
				doc = nextd;
			}

		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(ovidoc, db, pronet_db, rekut, ovihaku, coll);

		return ret;
	}
	
	private void kuittaa_palautuksen_alku_ja_loppupisteen_valiin_jaavat_kynnysvaiheet(double maara, String oviid, String tuotantopolkuid, String palautettu_vaiheesta, String palautettu_vaiheeseen){


		List<String> kynnystyopisteet = Arrays.asList(
				//Katkonta
				"163393AC50E16BB5C22584D500301BDE",
				//Katkonta paneeliovet
				"994BA3DE867518C0C22584E900441FD2",
				//Karmin kasaus
				"E0201F3325EAC6D7C22584E90031D077",
				//POA karmin kasaus
				"FB240AC3EB35B209C22584E90031C6FF",
				//Kokoonpano
				"3E2A79F83412980EC22588590027119C"
			);
		
		
		Set<String> tyopisteidlista = new HashSet<String>();
		Tuotantopolku tp = this.getTuotantopolut().get(tuotantopolkuid);
		if(tp != null){
			double aloitusjarjestysnumero = 0;
			double lopetusjarjestysnumero = 0;
			Tuotantostep alkupiste = tp.getStepit().get(palautettu_vaiheeseen);
			Tuotantostep loppupiste = tp.getStepit().get(palautettu_vaiheesta);
			if(alkupiste != null && loppupiste != null){
				aloitusjarjestysnumero = alkupiste.getJarjestys();
				lopetusjarjestysnumero = loppupiste.getJarjestys();
				for(Tuotantostep step: tp.getStepit().values()){
					if(step.getJarjestys() >= aloitusjarjestysnumero && step.getJarjestys() <= lopetusjarjestysnumero){
						if(kynnystyopisteet.contains(step.getTyopisteid())){
							tyopisteidlista.add(step.getTyopisteid());
						}
					}
				}
			}
		}
		
		Basics basics = new Basics();
		Database db = null;
		Document doc = null;
//		System.out.println("tyopisteidlista: " + tyopisteidlista);
		try {
			if(!basics.getDatabase().getFileName().contains("template")){
				db = basics.getSession().getDatabase("", "varastohallinta.nsf");
				for(String tyopisteid: tyopisteidlista){
					doc = db.createDocument();
					doc.replaceItemValue("form", "saldovahennys");
					doc.replaceItemValue("tyopisteid", tyopisteid);
					doc.replaceItemValue("oviid", oviid);
					doc.replaceItemValue("maara", maara);
					doc.replaceItemValue("tyyppi", "palautus");
					doc.computeWithForm(false, false);
//					doc.save();
					doc.recycle();
				}
			}
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(doc,db);
	}
	//lisätty syy2
	public String palautaTyo(Solutyo st, String syy, String palauttaja,
			String kpl, String vaiheid, String parioven_puoli, String syy2) {
		Basics p = new Basics();
		Database db = p.getDatabase();
		try {
			if (syy != null && palauttaja != null && vaiheid != null) {
				if (!"Valitse".equals(vaiheid.trim())
						&& !"".equals(vaiheid.trim()) && !"".equals(syy.trim())
						&& !"".equals(palauttaja.trim())) {
					Document rekku = db.createDocument();
					rekku.replaceItemValue("Form", "Reklamaatio");
					rekku.replaceItemValue("Palauttaja", palauttaja);
					rekku.replaceItemValue("Syy", syy);
					rekku.replaceItemValue("Syy2", syy2);
					rekku.replaceItemValue("Vaiheid", vaiheid);
					rekku.replaceItemValue("OviID", st.getOviid());
					rekku.replaceItemValue("TilausID", st.getTilausid());
					rekku.replaceItemValue("TuotantopolkuID", st
							.getTuotantopolkuid());
					if (parioven_puoli != null) {
						rekku
								.replaceItemValue("parioven_puoli",
										parioven_puoli);
					}
					rekku.replaceItemValue("Palautettuvaiheesta", st
							.getTuotantostepid());
					rekku.replaceItemValue("SarjaID", st.getTuotantosarjaid());
					rekku.replaceItemValue("Ovinumero", st.getOvinumero());
					double kappaleita = 0;
					kappaleita = Double.parseDouble(kpl);
					rekku.replaceItemValue("Kpl", kappaleita);
					rekku.computeWithForm(false, false);
					rekku.save(false, false);
					st.setKommentti("");
					this.kuittaa_palautuksen_alku_ja_loppupisteen_valiin_jaavat_kynnysvaiheet(kappaleita, st.getOviid(), st.getTuotantopolkuid(), st.getTuotantostepid(), vaiheid);
					
					return rekku.getItemValueString("id");
				}
			}
			} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return null;

	}

	public Vector<String> getPalautusvaiheet(Solutyo st) {
		Vector<String> ret = new Vector<String>();
		if (getTuotantopolut().containsKey(st.getTuotantopolkuid())) {
			Tuotantopolku tp = getTuotantopolut().get(st.getTuotantopolkuid());
			String steppi = st.getTuotantostepid();
			double jarjestys = 0;
			if (tp.getStepit().containsKey(steppi)) {
				Tuotantostep ts = tp.getStepit().get(steppi);
				jarjestys = ts.getJarjestys();
			}
			for (String stepid : tp.getStepit().keySet()) {
				Tuotantostep ts = tp.getStepit().get(stepid);
				if (ts != null) {
					if (ts.getJarjestys() < jarjestys) {
						// vain katkontaan, cnclle ja maalaukseen voi palauttaa
						if (ts.getOtsikko().toLowerCase().contains("katkonta")) {
							ret.add("Uusi aihio|" + ts.getId());
						} else if (ts.getOtsikko().toLowerCase()
								.contains("cnc")) {
							ret.add("CNC- korjaus|" + ts.getId());
						} else if (ts.getOtsikko().toLowerCase().contains(
								"maalaus")) {
							ret.add("Uusintamaalaus|" + ts.getId());
						} else if (ts.getOtsikko().toLowerCase().contains(
								"tapitus")) {
							ret.add("Tapitus|" + ts.getId());
						}
					}
				}

			}

		}

		st.getTuotantostepid();

		return ret;
	}

	public String hae_aika() {
		SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
		Calendar cal = Calendar.getInstance();
		return sdf.format(cal.getTime());
	}

	public String hae_pvm() {
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		Calendar cal = Calendar.getInstance();
		return sdf.format(cal.getTime());
	}

	public void hae_solutyo(String viivakoodi, String tyopisteid, String tyyppi) {
		Solutyo st = null;

		Basics p = new Basics();
		Session session = p.getSession();
		Database aikatauludb = null;
		View view1 = null;
		Document ovidoc = null;
		View view2 = null;
		Database db = null;
		Document tyodoc = null;
		Document tilausdoc = null;
		View view3 = null;
		try {

			String tp = "TYÖPISTETTÄ EI LÖYTYNYT: ";
			if (tyopisteid != null) {
				Tyopiste tyopiste = this.getTyopisteet().get(tyopisteid);
				if (tyopiste != null) {
					tp = tyopiste.getNimi() + ": ";
				}
			}

			aikatauludb = session.getDatabase("", "Edux/ovihallinta.nsf");
			view1 = aikatauludb.getView("ovetbyViivakoodi");
			view1.setAutoUpdate(false);
			// Database tuotantodb = p.getDatabase();
			// Database tuotantodb = session.getDatabase("",
			// "edux/tuotanto.nsf");
			// if (tuotanto) {
			// db = new Basics().getDatabase();
			// } else {
			db = new Basics().getSession().getDatabase("", "edux/tuotanto.nsf");
			// }

			view2 = db.getView("TyotbyOviID");
			view2.refresh();
			view3 = aikatauludb.getView("tilauksetbyTilausID");
			view3.setAutoUpdate(false);
			ovidoc = view1.getDocumentByKey(viivakoodi, true);
			if (ovidoc != null) {
				String tilausid = ovidoc.getItemValueString("tilausid");
				tilausdoc = view3.getDocumentByKey(tilausid, true);
				if ("ovi".equals(tyyppi)) {
					tyyppi = "";
				}
				String oviid = ovidoc.getItemValueString("oviid");
				String hakusana = oviid + tyyppi;
				tyodoc = view2.getDocumentByKey(hakusana, true);
				if (tyodoc != null) {
					st = this.hae_tyo_viivakoodilla(this.getTuotantopolut(),
							ovidoc, tyodoc, tyopisteid, tilausdoc);
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(ovidoc, tyodoc, tilausdoc, view1, view2, view3,
				aikatauludb, db);
		this.getReklamoitava_solutyo().clear();
		if (st != null) {
			this.getReklamoitava_solutyo().add(st);
		}
	}

	public Vector<String> getKplvalikko2(Solutyo st) {
		Vector<String> ret = new Vector<String>();
		int kpl = (int) st.getKpl();
		if (kpl > 0) {
			for (int i = 0; i < kpl; i++) {
				String nro = Integer.toString(i + 1);
				ret.add(nro + " kpl" + "|" + nro);
			}
		}

		return ret;
	}

	public static void tarkista_sarjan_valmiusaste(String tyyppi,
			String tilaussarjaid, String tyopisteid,
			Tuotannonohjaus_cacheton toc) {
		HashMap<String, String> map = new HashMap<String, String>();
		map.put(tilaussarjaid, tilaussarjaid);
		Tuotannonohjaus_cacheton.tarkista_sarjan_valmiusaste(tyyppi, map,
				tyopisteid, toc);
	}

	public static void tarkista_lasitilauksen_ehdot(
			View lasitilauksetbestglass, Database liitehallinta, Database db,
			Document lasitilausdoc, String tuotantopolkuid,
			String tilaussarjaid, String tyopisteid) {
		// Database liitehallinta = null;
		// Document lasitilausdoc = null;
		// Database db = null;
		Session session = new Basics().getSession();
		try {

			// System.out.println("sarja valmis!");
			// if("".equals(tyyppi)){
			// System.out.println("sarja ovia valmis!");
			// System.out.println("tuotantopolkuid: " + tuotantopolkuid);

			// Bestglass lasitilausten luonti tarvittaessa
			// Levy- ja eristesahaus oletuksena
			String lasitilauksen_kynnystyopiste = "2134C31B758A74C8C22584E9002FE530";
			// Paneeliovilla katkonta
			if ("F07CCE0A9446E28CC22584D5002C97BE".equals(tuotantopolkuid)) {
				lasitilauksen_kynnystyopiste = "994BA3DE867518C0C22584E900441FD2";
			}
			// POA-ovilla tapitus
			if ("E5185409E86CB9C0C22584D5002C8196".equals(tuotantopolkuid)
					|| "95F77BC88FF0B5EEC225856500283761"
							.equals(tuotantopolkuid)) {
				lasitilauksen_kynnystyopiste = "3F8FA57632D615D9C22584D5002EF050";
			}
			// System.out.println("tyopisteid: " + tyopisteid);
			// System.out.println("lasitilauksen_kynnystyopiste: " +
			// lasitilauksen_kynnystyopiste);
			if (lasitilauksen_kynnystyopiste.equals(tyopisteid)) {

				// if(db.getFilePath().contains("template")){
				// liitehallinta = session.getDatabase("",
				// "liitehallinta_template.nsf");
				// }
				// else{
				// liitehallinta = session.getDatabase("",
				// "tuotannon_ohjaus.nsf");
				// }
				// System.out.println("liitehallinta: " + liitehallinta);
				Document tarkastusdoc = lasitilauksetbestglass
						.getDocumentByKey(tilaussarjaid, true);
				// System.out.println("tilaussarjaid: " + tilaussarjaid);
				// System.out.println(tarkastusdoc);
				if (tarkastusdoc == null) {
					lasitilausdoc = liitehallinta.createDocument();
					lasitilausdoc.replaceItemValue("form",
							"lasitilausbestglass");
					lasitilausdoc.replaceItemValue("tilaussarjaid",
							tilaussarjaid);
					lasitilausdoc.computeWithForm(false, false);
					lasitilausdoc.save();
				} else {
					tarkastusdoc.recycle();
				}
			}
			// }
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static void tarkista_bestglass(String tuotantopolkuid,
			String tilaussarjaid, String tyopisteid) {
		Database liitehallinta = null;
		Document lasitilausdoc = null;
		View lasitilauksetbestglass = null;
		try {
			Basics basics = new Basics();
			Session session = basics.getSession();
			Database db = basics.getDatabase();
			if (db.getFilePath().contains("template")) {
				liitehallinta = session.getDatabase("",
						"liitehallinta_template.nsf");
			} else {
				liitehallinta = session.getDatabase("", "tuotannon_ohjaus.nsf");
			}
			lasitilauksetbestglass = liitehallinta
					.getView("lasitilauksetbestglass4");
			lasitilauksetbestglass.refresh();
			Tuotannonohjaus_cacheton.tarkista_lasitilauksen_ehdot(
					lasitilauksetbestglass, liitehallinta, db, lasitilausdoc,
					tuotantopolkuid, tilaussarjaid, tyopisteid);
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(liitehallinta, lasitilauksetbestglass, lasitilausdoc);
	}

	public static void tarkista_sarjan_valmiusaste(String tyyppi,
			HashMap<String, String> map, String tyopisteid,
			Tuotannonohjaus_cacheton toc) {
		// System.out.println("tarkista_sarjan_valmiusaste");
		Basics basics = new Basics();
		Session session = basics.getSession();
		Database db = basics.getDatabase();
		Document doc = null;
		View view = null;
		ViewEntryCollection vec = null;
		ViewEntry ve = null;
		ViewEntry next_ve = null;
		Boolean valmis = true;
		View view3 = null;
		String tuotantopolkuid = null;
		Database liitehallinta = null;
		Document lasitilausdoc = null;
		View lasitilauksetbestglass = null;

		try {

			view = db.getView("tyotbytilaussarjaid");
			view.refresh();
			view.setAutoUpdate(false);
			view3 = db.getView("tyolistat");
			view3.refresh();
			view3.setAutoUpdate(false);

			for (String tilaussarjaid : map.keySet()) {
				vec = view.getAllEntriesByKey(tilaussarjaid, true);
				ve = vec.getFirstEntry();
				while (ve != null) {
					if (ve.isDocument()) {
						doc = ve.getDocument();
						boolean tyyppiok = false;
						String oviid = doc.getItemValueString("oviid");
						tuotantopolkuid = doc
								.getItemValueString("tuotantopolkuid");
						if ("".equals(tyyppi)) {
							if (!oviid.contains("kynnys")
									&& !oviid.contains("karmi")) {
								tyyppiok = true;
								// System.out.println("oviid: " + oviid);
								// System.out.println("tuotantopolkuid: " +
								// tuotantopolkuid);
								// oven_tuotantopolkuid = tuotantopolkuid;
							}
						}
						if ("kynnys".equals(tyyppi)) {
							if (oviid.contains("kynnys")) {
								tyyppiok = true;
							}
						}
						if ("karmi".equals(tyyppi)) {
							if (oviid.contains("karmi")) {
								tyyppiok = true;
							}
						}
						if (tyyppiok) {
							Vector<String> kuittaukset = doc
									.getItemValue("kuittaukset");
							kuittaukset = tarkista_multivaluefieldin_tietojen_haku(
									doc, kuittaukset, "kuittaukset");

							Tuotantopolku tp = toc.getTuotantopolut().get(
									tuotantopolkuid);
							// System.out.println("tp: " + tp.getId());
							// System.out.println("tyopisteid: " + tyopisteid);
							if (tp != null) {
								for (Tuotantostep step : tp.getSteplista()) {
									if (tyopisteid.equals(step.getTyopisteid())) {
										// System.out.println("step: " +
										// step.getId());
										boolean kuitattu = false;
										for (String kuittaus : kuittaukset) {
											if (kuittaus.contains(step.getId())) {
												kuitattu = true;
												break;
											}
										}
										String ovinumero = doc
												.getItemValueString("nro");
										// System.out.println(ovinumero +
										// "kuitattu: " + kuitattu);
										if (!kuitattu) {
											valmis = false;
										}
										break;
									}
								}
							} else {
								valmis = false;
							}
						}
					}
					next_ve = vec.getNextEntry(ve);
					ve.recycle();
					ve = next_ve;
				}
				// System.out.println("valmis: " + valmis);
				if (valmis) {
					Tuotannonohjaus.poista_tyolistadoc(tilaussarjaid,
							tyopisteid, view3);
				}
				// System.out.println("hei");
				// if(oven_tuotantopolkuid != null){
				// Tuotannonohjaus_cacheton.tarkista_lasitilauksen_ehdot(lasitilauksetbestglass,
				// liitehallinta, db, lasitilausdoc, tyyppi, tuotantopolkuid,
				// tilaussarjaid, tyopisteid);
				// }
			}
			Basics.incinerate(liitehallinta, db, doc, lasitilausdoc, view,
					view3, vec, ve, next_ve);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public List<Sarjatieto> hae_tyolista_paivamaaralla(String pvm,
			LinkedHashMap<String, List<Sarjatieto>> sarjamap) {
		if (pvm == null) {
			List<String> sarjavalintalista = this.paivavalintalista(sarjamap);
			if (sarjavalintalista.size() > 0) {
				pvm = sarjavalintalista.get(0);
			} else {
				return new Vector<Sarjatieto>();
			}
		}
		return sarjamap.get(pvm);
	}

	public List<Sarjatieto> hae_tyolista_paivamaaralla2(String pvm,
			LinkedHashMap<String, List<Sarjatieto>> sarjamap) {
		if (pvm == null) {
			List<String> sarjavalintalista = this.paivavalintalista(sarjamap);
			if (sarjavalintalista.size() > 0) {
				pvm = sarjavalintalista.get(0);
			} else {
				return new Vector<Sarjatieto>();
			}
		}
		// System.out.println("pvm: " + pvm);
		boolean picknext = false;
		String selected_key = null;
		for (String key : sarjamap.keySet()) {
			if (picknext) {
				if (sarjamap.get(key).size() > 0) {
					selected_key = key;
					break;
				}
			}
			if (key.equals(pvm)) {
				picknext = true;
			}
		}
		if (selected_key != null) {
			return sarjamap.get(selected_key);
		} else {
			return new Vector<Sarjatieto>();
		}
	}

	public String hae_tyolista_paivamaaralla2_otsikko(String pvm,
			LinkedHashMap<String, List<Sarjatieto>> sarjamap) {
		if (pvm == null) {
			List<String> sarjavalintalista = this.paivavalintalista(sarjamap);
			if (sarjavalintalista.size() > 0) {
				pvm = sarjavalintalista.get(0);
			} else {
				return "";
			}
		}
		// System.out.println("pvm: " + pvm);
		boolean picknext = false;
		String selected_key = null;
		for (String key : sarjamap.keySet()) {
			if (picknext) {
				if (sarjamap.get(key).size() > 0) {
					selected_key = key;
					break;
				}
			}
			if (key.equals(pvm)) {
				picknext = true;
			}
		}
		return selected_key;
	}

	public String rastipaiva(LinkedHashMap<String, String> paivavalinta) {
		List<String> paivavalintalista = new Vector<String>();
		for (String key : paivavalinta.keySet()) {
			paivavalintalista.add(key);
		}
		return paivavalintalista.get(0);
	}

	public List<String> paivavalintalista(
			LinkedHashMap<String, List<Sarjatieto>> paivavalinta) {
		Calendar eilen = Calendar.getInstance();
		eilen.add(Calendar.DATE, -1);
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		List<String> paivavalintalista = new Vector<String>();
		for (String key : paivavalinta.keySet()) {
			try {
				Date d = sdf.parse(key);
				Calendar pd = Calendar.getInstance();
				pd.setTime(d);
				pd.set(Calendar.HOUR_OF_DAY, 0);
				pd.set(Calendar.MINUTE, 0);
				pd.set(Calendar.SECOND, 0);
				pd.set(Calendar.MINUTE, 0);
				if (pd.after(eilen)) {
					if (paivavalinta.get(key).size() > 0) {
						paivavalintalista.add(key);
					}
				}
			} catch (Exception e) {

			}
		}
		return paivavalintalista;
		// if (paivavalintalista.size() > 1) {
		// try {
		// if(new Basics().getDatabase().getFilePath().contains("template")){
		// return paivavalintalista.subList(1, paivavalintalista.size());
		// }
		// else{
		// return paivavalintalista;
		// }
		// } catch (NotesException e) {
		// // TODO Auto-generated catch block
		// e.printStackTrace();
		// }
		// }
		//
		// return new Vector<String>();
	}

	public LinkedHashMap<String, List<Sarjatieto>> hae_tyolista(
			String tyopisteid, String valittu_kone) {
		return this.hae_tyolista(tyopisteid, true, valittu_kone);
	}

	public LinkedHashMap<String, List<Sarjatieto>> hae_tyolista(
			String tyopisteid) {
		return this.hae_tyolista(tyopisteid, true, null);
	}

	public LinkedHashMap<String, List<Sarjatieto>> hae_tyolista(
			String tyopisteid, boolean rasti_mukaan, String valittu_kone) {
		LinkedHashMap<String, List<Sarjatieto>> tyolistat = new LinkedHashMap<String, List<Sarjatieto>>();
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		Basics basics = new Basics();
		// Session session = basics.getSession();
		Database db = basics.getDatabase();
		Document doc = null;
		View view = null;
		ViewEntryCollection vec = null;
		ViewEntry ve = null;
		ViewEntry next_ve = null;
		boolean huomisesta_alkaen = true;

		// Mikäli on viikonloppu niin haetaan seuraavan maanantain työlista
		Calendar cal = Calendar.getInstance();
		List<String> paivalista = new Vector<String>();
		int raja = 7 * 4;
		int raja2 = -1;
		for (int i = raja2; i < raja2 + 1; ++i) {
			Calendar c = Calendar.getInstance();
			c.setTime(cal.getTime());
			c.add(Calendar.DATE, i);
			String edellinen_tyopaiva = sdf.format(c.getTime());
			tyolistat.put(edellinen_tyopaiva, new Vector<Sarjatieto>());
			if (rasti_mukaan) {
				paivalista.add(edellinen_tyopaiva);
			}
		}

		for (int i = 0; i < raja; ++i) {
			Calendar c = Calendar.getInstance();
			c.setTime(cal.getTime());
			c.add(Calendar.DATE, i);
			String paiva = sdf.format(c.getTime());
			tyolistat.put(paiva, new Vector<Sarjatieto>());
			paivalista.add(paiva);
		}
		// tyolistat.put("eilen", new Vector<Sarjatieto>());
		try {
			String kone = null;
			if (valittu_kone != null) {
				kone = Tuotannonohjaus_cacheton.valittu_kone(tyopisteid,
						valittu_kone);
			}
			view = db.getView("tyolistat");
			for (String paiva : paivalista) {
				List<Sarjatieto> lista = new Vector<Sarjatieto>();
				boolean jarjestetty = false;                                   // UUSI
				String haku = paiva + "@" + tyopisteid;
				doc = view.getDocumentByKey(haku, true);
				if (doc != null) {
					jarjestetty = "1".equals(doc
							.getItemValueString("jarjestetty"));               // UUSI
					String pvm_string = doc.getItemValueString("pvm");
					Date d = sdf.parse(pvm_string);
					String tpid = doc.getItemValueString("tyopiste");
					// Vector<String> kiireelliset = doc.getItemValue("sarjat");
					// kiireelliset = Tuotannonohjaus
					// .tarkista_multivaluefieldin_tietojen_haku(doc,
					// kiireelliset, "sarjat");
					Vector<String> sarjat = doc.getItemValue("sarjat");
					sarjat = Tuotannonohjaus
							.tarkista_multivaluefieldin_tietojen_haku(doc,
									sarjat, "sarjat");
					// if(paiva.equals("15.11.2022") &&
					// "3E2A79F83412980EC22588590027119C".equals(tyopisteid)){
					// System.out.println(haku + " - " + doc);
					// System.out.println(sarjat);
					// }
					for (String sarja : sarjat) {
						Sarjatieto st = new Sarjatieto();
						String sarjan_nimi = sarja.substring(0, sarja
								.indexOf("&"));
						if (!sarjan_nimi.contains("(")) {
							sarjan_nimi = sarjan_nimi + "  ()";
						}
						String kiire = sarja.substring(sarja.indexOf("&") + 1,
								sarja.indexOf("|"));
						String id = sarja.substring(sarja.indexOf("|") + 1,
								sarja.length());
						Tilaussarja ts = this.getTilaussarjatByTilaussarjaid()
								.get(id);

						if (ts != null) {
							st
									.setKokoonpanotyopiste(ts
											.getKokoonpanotyopiste());
							// if(!"".equals(st.getKokoonpanotyopiste())){
							// }
						}
						st.setPvm(pvm_string);
						st.setDate(d);
						st.setSarjan_id(id);
						st.setSarjan_nimi(sarjan_nimi);
						// if(st.getKokoonpanotyopiste() != null){
						// st.setSarjan_nimi(st.getKokoonpanotyopiste().toUpperCase()
						// + " " + sarjan_nimi);
						// // System.out.println(st.getSarjan_nimi());
						// }
						st.setTyopisteid(tpid);
						if ("kiireellinen".equals(kiire)) {
							st.setKiireellinen(true);
						}
						lista.add(st);
					}
					doc.recycle();
				}
				if (jarjestetty) {
					// Sailytetaan tallennettu jarjestys, vain kiireelliset
					// nostetaan karkeen (lajittelu on vakaa)
					Collections.sort(lista,
							Tuotannonohjaus_cacheton.kiirevertailu);
				} else {
					Collections.sort(lista,
							Tuotannonohjaus_cacheton.sarjavertailu);
				}

				// Kokoonpanotyöpisteellä järjestetään lista niin että
				// kuormitussivulla
				// kyseiselle koneelle ohjatut työt ovat ensimmäisenä
				List<Sarjatieto> lista_osa1 = new Vector<Sarjatieto>();
				List<Sarjatieto> lista_osa2 = new Vector<Sarjatieto>();
				if (kone != null) {
					for (Sarjatieto st : lista) {
						if (kone.equals(st.getKokoonpanotyopiste())) {
							lista_osa1.add(st);
						} else {
							lista_osa2.add(st);
						}
					}
					if (lista_osa1.size() > 0 && lista_osa2.size() > 0) {
						lista_osa2.get(0).setEdellinen_priorisoitu(true);
					}
					lista_osa1.addAll(lista_osa2);
					lista = lista_osa1;
				}

				// System.out.println(paiva + ": " + lista.size());
				tyolistat.put(paiva, lista);
				// if (eilen.equals(paiva)) {
				// tyolistat.put("eilen", lista);
				// }
				// if (tanaan.equals(paiva)) {
				// tyolistat.put("tanaan", lista);
				// }
			}
			// System.out.println(huomisesta_alkaen + " - " + !rasti_mukaan +
			// " - " + tyolistat.keySet().size());
			// if(huomisesta_alkaen && tyolistat.keySet().size() > 1){
			// // System.out.println("hei");
			// LinkedHashMap<String, List<Sarjatieto>> tyolistat2 = new
			// LinkedHashMap<String, List<Sarjatieto>>();
			// tyolistat2.putAll(tyolistat);
			// String rastikey = null;
			// List<Sarjatieto> rastilista = new Vector<Sarjatieto>();
			// if(rasti_mukaan){
			// rastikey = tyolistat2.keySet().toArray()[0].toString();
			// rastilista = tyolistat2.get(rastikey);
			// }
			// int keyindex = 0;
			// String key1 = null;
			// String key2 = null;
			// int startindex = 0;
			// // if(Calendar.TUESDAY ==
			// Calendar.getInstance().get(Calendar.DAY_OF_WEEK)){
			// // startindex = 1;
			// // }
			// // if(Calendar.WEDNESDAY ==
			// Calendar.getInstance().get(Calendar.DAY_OF_WEEK)){
			// // startindex = 2;
			// // }
			// // if(Calendar.THURSDAY ==
			// Calendar.getInstance().get(Calendar.DAY_OF_WEEK)){
			// // startindex = 3;
			// // }
			// // if(Calendar.FRIDAY ==
			// Calendar.getInstance().get(Calendar.DAY_OF_WEEK)){
			// // startindex = 4;
			// // }
			// // System.out.println("rasti_mukaan: " + rasti_mukaan);
			// for(String key: tyolistat2.keySet()){
			// // System.out.println("key: " + key);
			// if(rasti_mukaan){
			// if(keyindex == 1+startindex){
			// key1 = key;
			// }
			// if(keyindex == 2+startindex){
			// key2 = key;
			// }
			// }
			// if(!rasti_mukaan){
			// if(keyindex == 0+startindex){
			// key1 = key;
			// }
			// if(keyindex == 1+startindex){
			// key2 = key;
			// }
			// }
			// keyindex++;
			// }
			// // System.out.println(" - " + key1);
			// // System.out.println(" - " + key2);
			// List<Sarjatieto> sl = new Vector<Sarjatieto>();
			// sl.addAll(tyolistat2.get(key1));
			// // System.out.println(" - " + tyolistat2.get(key1).size());
			// sl.addAll(tyolistat2.get(key2));
			// // System.out.println(" - " + tyolistat2.get(key2).size());
			// // System.out.println(" - " + sl.size());
			// // for(Sarjatieto st: sl){
			// // System.out.println("st: " + st.getSarjan_nimi());
			// // }
			// tyolistat2.put(key1, sl);
			// tyolistat2.remove(key2);
			// tyolistat = tyolistat2;
			// }
		} catch (Exception e) {
			e.printStackTrace();
		}

		Basics.incinerate(db, doc, view, vec, ve, next_ve);
		
		// Tyopisteen oma jarjestys (Tyopistejarjestykset-sivu ja tyopistesivun
		// raahaus) yleisen jarjestyksen paalle. Ei vaikuta, jos tyopisteelle
		// ei ole tallennettu omaa jarjestysta tai nakymaa
		// tyopistejarjestykset ei ole.
		try {
			Tyopistejarjestys.jarjesta(tyolistat, tyopisteid);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return tyolistat;
		
	
	}

	public boolean tuotantostep_tuotantopolulla(Document tyodoc,
			String tyopisteid) {
		String tuotantopolkuid;
		try {
			tuotantopolkuid = tyodoc.getItemValueString("tuotantopolkuid");
			Tuotantopolku tp = this.getTuotantopolut().get(tuotantopolkuid);
			if (tp != null) {
				for (Tuotantostep ts : tp.getStepit().values()) {
					if (ts.getTyopisteid().equals(tyopisteid)) {
						return true;
					}
				}
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return false;
	}

	public static Comparator<Tuotantostep> tuotantostepvertailu = new Comparator<Tuotantostep>() {
		public int compare(Tuotantostep t1, Tuotantostep t2) {

			int tulos = 0;
			if (t1.getJarjestys() > t2.getJarjestys()) {
				tulos = 1;
			}
			if (t1.getJarjestys() < t2.getJarjestys()) {
				tulos = -1;
			}
			return tulos;
		}
	};

	public static Comparator<Sarjatieto> sarjavertailu = new Comparator<Sarjatieto>() {
		public int compare(Sarjatieto t1, Sarjatieto t2) {

			int tulos = 0;
			if (t1.isKiireellinen() && !t2.isKiireellinen()) {
				tulos = -1;
			}
			if (t2.isKiireellinen() && !t1.isKiireellinen()) {
				tulos = 1;
			}
			if (tulos == 0) {
				tulos = t1.getSarjan_nimi().toLowerCase().compareTo(
						t2.getSarjan_nimi().toLowerCase());
			}

			return tulos;
		}
	};

	
	// Vertaa vain kiireellisyytta: kiireelliset ensin, muuten sarjat pysyvat
	// siina jarjestyksessa, jossa ne ovat tyolistadokumentissa
	public static Comparator<Sarjatieto> kiirevertailu = new Comparator<Sarjatieto>() {
		public int compare(Sarjatieto t1, Sarjatieto t2) {
			if (t1.isKiireellinen() && !t2.isKiireellinen()) {
				return -1;
			}
			if (t2.isKiireellinen() && !t1.isKiireellinen()) {
				return 1;
			}
			return 0;
		}
	};
	
	
	public static Comparator<Lokirivi> lokivertailu = new Comparator<Lokirivi>() {
		public int compare(Lokirivi t1, Lokirivi t2) {
			try {
				if(t1 != null && t2 != null){
					Calendar c1 = Calendar.getInstance();
					c1.setTime(t1.getAika());
					Calendar c2 = Calendar.getInstance();
					c2.setTime(t2.getAika());

					if (c1.after(c2)) {
						return -1;
					}
					if (c2.after(c1)) {
						return 1;
					}
				}
				else if(t1 == null){
					return -1;
				}
				else if(t2 == null){
					return 1;
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
			return 0;
		}
	};

	public Raportointirivi viikon_tilanne(String tyopisteid) {
		Raportointirivi rr = new Raportointirivi();
		double kokonaistavoite = 0;
		try {
			;
			HashMap<Integer, List<Lokirivi>> viikkoraportti = this
					.hae_viikkoraportti(tyopisteid, Calendar.getInstance());

			Calendar cal = Calendar.getInstance();
			int starting_index = 0;
			if (cal.get(Calendar.DAY_OF_WEEK) == Calendar.TUESDAY) {
				starting_index = -1;
			}
			if (cal.get(Calendar.DAY_OF_WEEK) == Calendar.WEDNESDAY) {
				starting_index = -2;
			}
			if (cal.get(Calendar.DAY_OF_WEEK) == Calendar.THURSDAY) {
				starting_index = -3;
			}
			if (cal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY) {
				starting_index = -4;
			}
			if (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY) {
				starting_index = -5;
			}
			if (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
				starting_index = -6;
			}
			// List<Calendar> hakupaivat = new Vector<Calendar>();
			for (int i = starting_index; i < (starting_index + 7); ++i) {
				Calendar c = Calendar.getInstance();
				c.add(Calendar.DATE, i);
				// hakupaivat.add(c);

				List<Lokirivi> paivan_loki = viikkoraportti.get(c
						.get(Calendar.DAY_OF_WEEK));
				for (Lokirivi lr : paivan_loki) {
					rr.setKuitattu(rr.getKuitattu() + lr.getKpl());
				}

				boolean viikonloppu = false;
				if (c.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY) {
					viikonloppu = true;
				}
				if (c.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
					viikonloppu = true;
				}
				//

				double tavoite = 0;
				String hakutunniste = Tavoitteet.date_to_string(c);
				Tavoite vakiotavoite = this.getVakiotavoitteet()
						.get(tyopisteid);
				if (vakiotavoite != null) {
					if (!viikonloppu) {
						tavoite = vakiotavoite.getMaara();
					}
				}
				Tavoite poikkeustavoite = this.getPoikkeustavoitteet().get(
						hakutunniste);
				if (poikkeustavoite != null) {
					tavoite = poikkeustavoite.getMaara();
				}
				kokonaistavoite += tavoite;
			}
			if (cal.get(Calendar.YEAR) == 2022
					&& cal.get(Calendar.WEEK_OF_YEAR) == 23
					&& "3E2A79F83412980EC22588590027119C".equals(tyopisteid)) {
				rr.setKuitattu(rr.getKuitattu() + 210);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		rr.setTavoite(kokonaistavoite);
		if ("3E2A79F83412980EC22588590027119C".equals(tyopisteid) && rr != null) {
			Tuotannonohjaus_cacheton.tallenna_viikon_kokoonpanotilanne(rr);
		}
		return rr;
	}

	private static void tallenna_viikon_kokoonpanotilanne(Raportointirivi rr) {
		Basics basics = new Basics();
		Document doc = null;
		Document vanha_doc = null;
		View view = null;
		Database db = null;
		try {
			db = basics.getSession().getDatabase("",
					"paivittaisraportointi.nsf");
			view = db.getView("viikonkokoonpanotilanne");
			vanha_doc = view.getDocumentByKey("tilanne", true);
			if (vanha_doc != null) {
				vanha_doc.replaceItemValue("kuitattu", rr.getKuitattu());
				vanha_doc.replaceItemValue("tavoite", rr.getTavoite());
				vanha_doc.save();
			} else {
				doc = db.createDocument();
				doc.replaceItemValue("form", "viikonkokoonpanotilanne");
				doc.replaceItemValue("tilanne", "tilanne");
				doc.replaceItemValue("kuitattu", rr.getKuitattu());
				doc.replaceItemValue("tavoite", rr.getTavoite());
				doc.computeWithForm(false, false);
				doc.save();
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(doc, vanha_doc, view, db);
	}

	public int hoylan_valmiusaste(String tyyppi, String viikkolisa) {
		try {
			double valmis = 0;
			double suunniteltu = 0;
			List<Materiaalitieto> lista = this.hae_hoylan_tyolista(tyyppi,
					viikkolisa, null);
			for (Materiaalitieto mt : lista) {
				valmis += mt.getValmiina();
				suunniteltu += mt.getPituus();
			}
			return (int) (100 * valmis * 1000 / suunniteltu);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return 0;
	}

	public String hoylan_valmiusaste2(String tyyppi, String viikkolisa) {
		String valmius = "";
		try {
			double valmis = 0;
			double suunniteltu = 0;
			List<Materiaalitieto> lista = this.hae_hoylan_tyolista(tyyppi,
					viikkolisa, null);
			for (Materiaalitieto mt : lista) {
				valmis += mt.getValmiina();
				suunniteltu += mt.getPituus();
			}
			valmius = "Tehty " + (int) valmis + "/"
					+ (int) (suunniteltu / 1000);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return valmius;
	}

	public List<String> viikkovalinta_hoylalle() {
		List<String> lista = new Vector<String>();
		for (int i = 0; i < 4; i++) {
			Calendar cal = Calendar.getInstance();
			cal.add(Calendar.DATE, 7 * i);
			String viikko = cal.get(Calendar.WEEK_OF_YEAR) + "/"
					+ cal.get(Calendar.YEAR);
			lista.add("Toimitusviikko: " + viikko + "|" + i);
		}
		return lista;
	}

	public static Raportointirivi hae_raportointirivi_lavoitus() {
		double kuitattu = 0;

		DocumentCollection dc = null;
		View view = null;
		Database db = null;
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		try {
			db = new Basics().getDatabase();
			view = db.getView("lavatbyluontiaika");
			dc = view.getAllDocumentsByKey(sdf.format(Calendar.getInstance()
					.getTime()));
			kuitattu = dc.getCount();
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(dc, view, db);

		Raportointirivi rr = new Raportointirivi();
		rr.setKuitattu(kuitattu);
		rr.setTyopisteid("3CCE3A0B8C54A4C5C22584D5002F21D1");
		return rr;
	}

	public Paivamittari hae_hoylan_mittari(Calendar pvm) {
		int maara = 0;
		int tavoite = 0;
		for (String materiaali : Arrays.asList("oven_runkopuu", "karmi",
				"kynnys")) {
			List<Materiaalitieto> viikkodata = this.hae_hoylan_tyolista(
					materiaali, null, pvm);
			for (Materiaalitieto mt : viikkodata) {
				tavoite += mt.getPituus() / 1000;
				if (Calendar.MONDAY == pvm.get(Calendar.DAY_OF_WEEK)) {
					maara += mt.getValmiina_maanantai();
				}
				if (Calendar.TUESDAY == pvm.get(Calendar.DAY_OF_WEEK)) {
					maara += mt.getValmiina_tiistai();
				}
				if (Calendar.WEDNESDAY == pvm.get(Calendar.DAY_OF_WEEK)) {
					maara += mt.getValmiina_keskiviikko();
				}
				if (Calendar.THURSDAY == pvm.get(Calendar.DAY_OF_WEEK)) {
					maara += mt.getValmiina_torstai();
				}
				if (Calendar.FRIDAY == pvm.get(Calendar.DAY_OF_WEEK)) {
					maara += mt.getValmiina_perjantai();
				}
				if (Calendar.SATURDAY == pvm.get(Calendar.DAY_OF_WEEK)) {
					maara += mt.getValmiina_lauantai();
				}
				if (Calendar.SUNDAY == pvm.get(Calendar.DAY_OF_WEEK)) {
					maara += mt.getValmiina_sunnuntai();
				}
			}
		}
		Paivamittari pm = new Paivamittari();
		pm.setKuitattu(maara);
		pm.setTavoite(tavoite);
		pm.setTyopisteen_nimi("Höylä");
		return pm;
	}

	public List<Materiaalitieto> hae_hoylan_tyolista(String tyyppi,
			String viikkolisa) {
		return this.hae_hoylan_tyolista(tyyppi, viikkolisa, null);
	}

	public List<Materiaalitieto> hae_hoylan_tyolista(String tyyppi,
			String viikkolisa, Calendar cal) {
		List<Materiaalitieto> tyolista = this.getHoylan_tyolista().get(tyyppi);
		if (tyolista != null) {
			return tyolista;
		}
		List<Materiaalitieto> hoylan_tyolista = new Vector<Materiaalitieto>();
		Database db = null;
		Document doc = null;
		Document next_doc = null;
		Basics basics = new Basics();
		View view = null;
		DocumentCollection dc = null;
		if (cal == null) {
			int lisays = 1;
			if (viikkolisa != null) {
				lisays = Integer.parseInt(viikkolisa);
			}
			cal = Calendar.getInstance();
			cal.add(Calendar.DATE, lisays * 7);
		}
		try {
			String viikkojavuosi = Integer.toString(cal
					.get(Calendar.WEEK_OF_YEAR))
					+ Integer.toString(cal.get(Calendar.YEAR));
			db = basics.getDatabase();
			view = db.getView("hoylantyolista");
			dc = view.getAllDocumentsByKey(viikkojavuosi);
			doc = dc.getFirstDocument();
			while (doc != null) {
				Materiaalitieto mt = new Materiaalitieto();
				if (tyyppi.equals(doc.getItemValueString("tyyppi"))) {
					mt.setLuokka(doc.getItemValueString("luokka"));
					mt.setLeveys(doc.getItemValueDouble("leveys"));
					mt.setMateriaali(doc.getItemValueString("materiaali"));
					mt.setPaksuus(doc.getItemValueDouble("paksuus"));
					mt.setPituus(doc.getItemValueDouble("pituus"));
					mt.setTyyppi(doc.getItemValueString("tyyppi"));
					mt.setValmiina(doc.getItemValueDouble("valmiina"));
					mt.setValmiina_maanantai(doc
							.getItemValueDouble("valmiina_maanantai"));
					mt.setValmiina_tiistai(doc
							.getItemValueDouble("valmiina_tiistai"));
					mt.setValmiina_keskiviikko(doc
							.getItemValueDouble("valmiina_keskiviikko"));
					mt.setValmiina_torstai(doc
							.getItemValueDouble("valmiina_torstai"));
					mt.setValmiina_perjantai(doc
							.getItemValueDouble("valmiina_perjantai"));
					mt.setValmiina_lauantai(doc
							.getItemValueDouble("valmiina_lauantai"));
					mt.setValmiina_sunnuntai(doc
							.getItemValueDouble("valmiina_sunnuntai"));
					mt.setUnid(doc.getUniversalID());
					mt.setViikko(doc.getItemValueString("viikko"));
					mt.setVuosi(doc.getItemValueString("vuosi"));
					hoylan_tyolista.add(mt);
				}
				next_doc = dc.getNextDocument(doc);
				doc.recycle();
				doc = next_doc;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, next_doc, dc, view, db);
		this.getHoylan_tyolista().put(tyyppi, hoylan_tyolista);
		return this.getHoylan_tyolista().get(tyyppi);
	}

	public static Raportointirivi hae_hoylan_raportti() {
		Raportointirivi rr = new Raportointirivi();
		Database db = null;
		Document doc = null;
		Document next_doc = null;
		Basics basics = new Basics();
		View view = null;
		int lisays = 1;
		DocumentCollection dc = null;
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DATE, lisays * 7);
		double tavoite = 0;
		double tehty = 0;
		try {
			String viikkojavuosi = Integer.toString(cal
					.get(Calendar.WEEK_OF_YEAR))
					+ Integer.toString(cal.get(Calendar.YEAR));
			db = basics.getDatabase();
			view = db.getView("hoylantyolista");
			dc = view.getAllDocumentsByKey(viikkojavuosi);
			doc = dc.getFirstDocument();
			while (doc != null) {
				boolean viikonloppu = false;
				// tehty += doc.getItemValueDouble("valmiina");
				String paivakentta = "valmiina_maanantai";
				if (Calendar.TUESDAY == cal.get(Calendar.DAY_OF_WEEK)) {
					paivakentta = "valmiina_tiistai";
				}
				if (Calendar.WEDNESDAY == cal.get(Calendar.DAY_OF_WEEK)) {
					paivakentta = "valmiina_keskiviikko";
				}
				if (Calendar.THURSDAY == cal.get(Calendar.DAY_OF_WEEK)) {
					paivakentta = "valmiina_torstai";
				}
				if (Calendar.FRIDAY == cal.get(Calendar.DAY_OF_WEEK)) {
					paivakentta = "valmiina_perjantai";
				}
				if (Calendar.SATURDAY == cal.get(Calendar.DAY_OF_WEEK)) {
					paivakentta = "valmiina_lauantai";
					viikonloppu = true;
				}
				if (Calendar.SUNDAY == cal.get(Calendar.DAY_OF_WEEK)) {
					paivakentta = "valmiina_sunnuntai";
					viikonloppu = true;
				}
				if (!viikonloppu) {
					tavoite += doc.getItemValueDouble("pituus");
				}
				tehty += doc.getItemValueDouble(paivakentta);

				// mt.setLuokka(doc.getItemValueString("luokka"));
				// mt.setLeveys(doc.getItemValueDouble("leveys"));
				// mt.setMateriaali(doc.getItemValueString("materiaali"));
				// mt.setPaksuus(doc.getItemValueDouble("paksuus"));
				// mt.setPituus(doc.getItemValueDouble("pituus"));
				// mt.setTyyppi(doc.getItemValueString("tyyppi"));
				// mt.setValmiina(doc.getItemValueDouble("valmiina"));
				// mt.setValmiina_maanantai(doc.getItemValueDouble("valmiina_maanantai"));
				// mt.setValmiina_tiistai(doc.getItemValueDouble("valmiina_tiistai"));
				// mt.setValmiina_keskiviikko(doc.getItemValueDouble("valmiina_keskiviikko"));
				// mt.setValmiina_torstai(doc.getItemValueDouble("valmiina_torstai"));
				// mt.setValmiina_perjantai(doc.getItemValueDouble("valmiina_perjantai"));
				// mt.setValmiina_lauantai(doc.getItemValueDouble("valmiina_lauantai"));
				// mt.setValmiina_sunnuntai(doc.getItemValueDouble("valmiina_sunnuntai"));
				// mt.setUnid(doc.getUniversalID());
				// mt.setViikko(doc.getItemValueString("viikko"));
				// mt.setVuosi(doc.getItemValueString("vuosi"));

				next_doc = dc.getNextDocument(doc);
				doc.recycle();
				doc = next_doc;
			}

			rr.setKuitattu(tehty);
			rr.setTavoite(tavoite / 1000 / 5);
			rr.setTyopisteid("21128F16384F7F61C22584D5002ED9BE");
			rr.setTyopisteen_nimi("Höylä");
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, next_doc, dc, view, db);
		return rr;
	}

	public double hae_kaksilehtisen_maara_kokoonpanossa() {
		// Kokoonp
		String tyopisteid = "3E2A79F83412980EC22588590027119C";
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		String pvm = sdf.format(Calendar.getInstance().getTime());
		String hakusana = pvm + "-" + tyopisteid;
		Basics basics = new Basics();
		Database db = null;
		View view = null;
		Document doc = null;
		double maara = 0;
		try {
			db = basics.getDatabase();
			view = db.getView("paivantunnit");
			view.refresh();
			view.setAutoUpdate(false);
			doc = view.getDocumentByKey(hakusana, true);
			if (doc != null) {
				maara = doc.getItemValueDouble("kaksilehtiset");
			}
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(doc, view, db);
		return maara;
	}

	public double tallenna_kaksilehtisen_maara_kokoonpanossa(double maara) {
		// Kokoonp
		String tyopisteid = "3E2A79F83412980EC22588590027119C";
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		String pvm = sdf.format(Calendar.getInstance().getTime());
		String hakusana = pvm + "-" + tyopisteid;
		Basics basics = new Basics();
		Database db = null;
		View view = null;
		Document doc = null;
		try {
			db = basics.getDatabase();
			view = db.getView("paivantunnit");
			view.refresh();
			view.setAutoUpdate(false);
			doc = view.getDocumentByKey(hakusana, true);
			// System.out.println(doc + " - " + maara);
			if (doc != null) {
				doc.replaceItemValue("kaksilehtiset", maara);
				doc.save();
			}
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(doc, view, db);
		return maara;
	}

	public void paivita_hoylan_tyolista(String tyyppi) {
		for (Materiaalitieto mt : this.getHoylan_tyolista().get(tyyppi)) {
			mt.paivita();
		}
		Raportointirivi rr = Tuotannonohjaus_cacheton.hae_hoylan_raportti();
		Tuotannonohjaus_cacheton.raportoi_tyopisteen_tilanne(rr);
	}

	public static void raportoi_tyopisteen_tilanne(Raportointirivi rr) {
		int valmiina = (int) rr.getKuitattu();
		int tavoite = (int) rr.getTavoite();
		String tyopisteid = rr.getTyopisteid();
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");
		String oviid = "-";
		String ovinumero = "-";
		String tuotantosarjaid = "-";
		String merkki = "-";
		String valmiina_txt = "-";
		String muutos = Integer.toString(valmiina);
		String kone = "null";
		String lokirivi = oviid + "|" + ovinumero + "|" + tuotantosarjaid + "|"
				+ merkki + "|" + valmiina_txt + "|" + muutos + "|" + kone + "|"
				+ sdf.format(Calendar.getInstance().getTime());
		Vector<String> loki;
		SimpleDateFormat sdf2 = new SimpleDateFormat("dd.MM.yyyy");
		Database db = null;
		Document lokidoc = null;
		View view = null;
		Calendar month_ago = Calendar.getInstance();
		month_ago.add(Calendar.MONTH, -1);
		try {
			String haku = sdf2.format(Calendar.getInstance().getTime()) + "-"
					+ tyopisteid;
			Basics basics = new Basics();
			Session session = basics.getSession();
			if (!basics.getDatabase().getFileName().contains("template")) {
				db = session.getDatabase("", "paivittaisraportointi.nsf");
				view = db.getView("lokit");
				lokidoc = view.getDocumentByKey(haku);
				if (lokidoc == null) {
					lokidoc = db.createDocument();
					lokidoc.replaceItemValue("tavoite", tavoite);
					lokidoc.replaceItemValue("form", "loki");
					lokidoc.replaceItemValue("pvm", session
							.createDateTime(Calendar.getInstance().getTime()));
					lokidoc.replaceItemValue("tyopisteid", tyopisteid);
					lokidoc.replaceItemValue("haku", sdf2.format(Calendar
							.getInstance().getTime())
							+ "-" + tyopisteid);
					lokidoc.computeWithForm(false, false);
					lokidoc.save();
				}
				// loki = lokidoc.getItemValue("loki");
				// loki =
				// Tuotannonohjaus.tarkista_multivaluefieldin_tietojen_haku(
				// lokidoc, loki, "loki");
				// loki.add(lokirivi);
				lokidoc.replaceItemValue("loki", lokirivi);
				lokidoc.save();
			}

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(lokidoc, view, db);
	}

	// public static List<Paivantunnit> hae_tunnit(String tyopisteid,
	// List<Calendar> list, Tyopisteseuranta3 tps3) {
	// List<Paivantunnit> paivalista = new Vector<Paivantunnit>();
	// Paivantunnit pt = null;
	// SimpleDateFormat sdf2 = new SimpleDateFormat("dd.MM.yyyy");
	// Calendar month_ago = Calendar.getInstance();
	// month_ago.add(Calendar.MONTH, -1);
	//
	// try {
	// for (Calendar pvm : list) {
	// HashMap<String, Integer> map = Maxtech.ReadTimeEvent();
	// int aamutunnit = map.get("aamu");
	// int iltatunnit = map.get("ilta");
	// int yotunnit = map.get("yo");
	// String pvm_string = sdf2.format(pvm.getTime());
	//
	// pvm.set(Calendar.HOUR_OF_DAY, 12);
	// pvm.set(Calendar.MINUTE, 0);
	// pvm.set(Calendar.SECOND, 0);
	//
	// Calendar cal2 = Calendar.getInstance();
	// cal2.set(Calendar.HOUR_OF_DAY, 12);
	// cal2.set(Calendar.MINUTE, 0);
	// cal2.set(Calendar.SECOND, 0);
	// cal2.add(Calendar.DATE, 1);
	//
	// pt = new Paivantunnit();
	//
	// pt.setTyopisteid(tyopisteid);
	// pt.setPvm_string(pvm_string);
	// pt.setAamuvuoro(aamutunnit);
	// pt.setIltavuoro(iltatunnit);
	// pt.setYovuoro(yotunnit);
	// pt
	// .setKaksilehtiset(lokidoc
	// .getItemValueDouble("kaksilehtiset"));
	// pt = tps3.hae_yksikkoaika(pt, pvm);
	// paivalista.add(pt);
	// }
	// } catch (Exception e) {
	// // TODO Auto-generated catch block
	// e.printStackTrace();
	// }
	// return paivalista;
	// }

	public static List<Paivantunnit> hae_tunnit(String tyopisteid,
			List<Calendar> list, Tyopisteseuranta3 tps3, String tyopisteen_nimi) {
		List<Paivantunnit> paivalista = new Vector<Paivantunnit>();
		Paivantunnit pt = null;
		SimpleDateFormat sdf2 = new SimpleDateFormat("dd.MM.yyyy");
		// SimpleDateFormat sdf2 = new SimpleDateFormat("dd.MM.yyyy HH:mm");
		Database db = null;
		Document lokidoc = null;
		View view = null;
		Calendar month_ago = Calendar.getInstance();
		month_ago.add(Calendar.MONTH, -1);

		try {
			Basics basics = new Basics();
			Session session = basics.getSession();
			String form = "paivan_tunnit";
			db = session.getCurrentDatabase();
			view = db.getView("paivantunnit");
			for (Calendar pvm : list) {
				Calendar pvm_alku = Calendar.getInstance();
				pvm_alku.setTime(pvm.getTime());
				pvm_alku.set(Calendar.HOUR_OF_DAY, 18);
				pvm_alku.set(Calendar.MINUTE, 0);
				pvm_alku.set(Calendar.SECOND, 0);
				pvm_alku.add(Calendar.DATE, -1);

				Calendar date_loppu = Calendar.getInstance();
				date_loppu.setTime(pvm.getTime());
				date_loppu.set(Calendar.HOUR_OF_DAY, 23);
				date_loppu.set(Calendar.MINUTE, 0);
				date_loppu.set(Calendar.SECOND, 0);
				// System.out.println("date_alku: " +
				// sdf2.format(pvm.getTime()));
				// System.out.println("date_loppu: " +
				// sdf2.format(date_loppu.getTime()));
				int aamutunnit = 0;
				int iltatunnit = 0;
				int yotunnit = 0;
				int muutunnit = 0;
				if (date_loppu.before(Calendar.getInstance())) {
					HashMap<String, Integer> map = Tilauskanta.hae_tunnit(date_loppu.getTime());
					if (map.keySet().contains("aamu")) {
						aamutunnit = map.get("aamu");
					}
					if (map.keySet().contains("ilta")) {
						iltatunnit = map.get("ilta");
					}
					if (map.keySet().contains("yo")) {
						yotunnit = map.get("yo");
					}
					if (map.keySet().contains("muu")) {
						muutunnit = map.get("muu");
					}
				}

				String pvm_string = sdf2.format(pvm.getTime());
				String haku = pvm_string + "-" + tyopisteid;
				// System.out.println("haku: " + haku);
				lokidoc = view.getDocumentByKey(haku);
				if (lokidoc == null) {
					lokidoc = db.createDocument();
					lokidoc.replaceItemValue("form", form);
					lokidoc.replaceItemValue("pvm_string", pvm_string);
					lokidoc.replaceItemValue("tyopisteid", tyopisteid);
					lokidoc.replaceItemValue("haku", sdf2.format(Calendar
							.getInstance().getTime())
							+ "-" + tyopisteid);
					lokidoc.computeWithForm(false, false);
					lokidoc.save();
				}
				pt = new Paivantunnit();
				pt.setTyopisteid(tyopisteid);
				pt.setPvm_string(pvm_string);
				pt.setAamuvuoro(aamutunnit);
				pt.setIltavuoro(iltatunnit);
				pt.setYovuoro(yotunnit);
				pt.setMuutunnit(muutunnit);
				pt
						.setKaksilehtiset(lokidoc
								.getItemValueDouble("kaksilehtiset"));
				pt = tps3.hae_yksikkoaika(pt, pvm);
				paivalista.add(pt);
				lokidoc.recycle();
			}

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(lokidoc, view, db);
		return paivalista;
	}

	// public static List<Paivantunnit> hae_tunnit(String tyopisteid,
	// List<Calendar> list, Tyopisteseuranta3 tps3, String tyopisteen_nimi) {
	// List<Paivantunnit> paivalista = new Vector<Paivantunnit>();
	// Paivantunnit pt = null;
	// SimpleDateFormat sdf2 = new SimpleDateFormat("dd.MM.yyyy");
	// Database db = null;
	// Document lokidoc = null;
	// View view = null;
	// Calendar month_ago = Calendar.getInstance();
	// month_ago.add(Calendar.MONTH, -1);
	//
	// try {
	// Basics basics = new Basics();
	// Session session = basics.getSession();
	// String form = "paivan_tunnit";
	// db = session.getCurrentDatabase();
	// view = db.getView("paivantunnit");
	// for (Calendar pvm : list) {
	// String pvm_string = sdf2.format(pvm.getTime());
	// String haku = pvm_string + "-" + tyopisteid;
	// // System.out.println("haku: " + haku);
	// lokidoc = view.getDocumentByKey(haku);
	// if (lokidoc == null) {
	// lokidoc = db.createDocument();
	// lokidoc.replaceItemValue("form", form);
	// lokidoc.replaceItemValue("pvm_string", pvm_string);
	// lokidoc.replaceItemValue("tyopisteid", tyopisteid);
	// lokidoc.replaceItemValue("haku", sdf2.format(Calendar
	// .getInstance().getTime())
	// + "-" + tyopisteid);
	// lokidoc.computeWithForm(false, false);
	// lokidoc.save();
	// }
	// pt = new Paivantunnit();
	// pt.setTyopisteid(tyopisteid);
	// pt.setPvm_string(pvm_string);
	// pt.setAamuvuoro(lokidoc.getItemValueDouble("aamuvuoro"));
	// pt.setIltavuoro(lokidoc.getItemValueDouble("iltavuoro"));
	// pt.setYovuoro(lokidoc.getItemValueDouble("yovuoro"));
	// pt
	// .setKaksilehtiset(lokidoc
	// .getItemValueDouble("kaksilehtiset"));
	// pt = tps3.hae_yksikkoaika(pt, pvm);
	// paivalista.add(pt);
	// lokidoc.recycle();
	// }
	//
	// } catch (Exception e) {
	// // TODO Auto-generated catch block
	// e.printStackTrace();
	// }
	// Basics.incinerate(lokidoc, view, db);
	// return paivalista;
	// }

	public static void syota_manuaalimaara(double maara, String tyopisteid) {
		SimpleDateFormat sdf2 = new SimpleDateFormat("dd.MM.yyyy");
		Database db = null;
		Document lokidoc = null;
		View view = null;
		Calendar month_ago = Calendar.getInstance();
		month_ago.add(Calendar.MONTH, -1);
		try {
			String haku = sdf2.format(Calendar.getInstance().getTime()) + "-"
					+ tyopisteid;
			Basics basics = new Basics();
			Session session = basics.getSession();
			String form = "loki";
			if (!basics.getDatabase().getFileName().contains("template")) {
				db = session.getDatabase("", "paivittaisraportointi.nsf");
				view = db.getView("lokit");
				lokidoc = view.getDocumentByKey(haku);
				if (lokidoc == null) {
					lokidoc = db.createDocument();
					lokidoc.replaceItemValue("form", form);
					lokidoc.replaceItemValue("pvm", session
							.createDateTime(Calendar.getInstance().getTime()));
					lokidoc.replaceItemValue("tyopisteid", tyopisteid);
					lokidoc.replaceItemValue("haku", sdf2.format(Calendar
							.getInstance().getTime())
							+ "-" + tyopisteid);
					lokidoc.computeWithForm(false, false);
					lokidoc.save();
				}
				lokidoc.replaceItemValue("manuaalimaara", (int) maara);
				
				
				
				
				lokidoc.save();
			}

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(lokidoc, view, db);
	}
	


	public int hae_manuaalimaara(String tyopisteid) {
		int maara = 0;
		SimpleDateFormat sdf2 = new SimpleDateFormat("dd.MM.yyyy");
		Database db = null;
		Document lokidoc = null;
		View view = null;
		Calendar month_ago = Calendar.getInstance();
		month_ago.add(Calendar.MONTH, -1);
		try {
			String haku = sdf2.format(Calendar.getInstance().getTime()) + "-"
					+ tyopisteid;
			Basics basics = new Basics();
			Session session = basics.getSession();
			String form = "loki";
			// if(basics.getDatabase().getFileName().contains("template")){
			db = session.getDatabase("", "paivittaisraportointi.nsf");
			view = db.getView("lokit");
			lokidoc = view.getDocumentByKey(haku);
			if (lokidoc != null) {
				maara = lokidoc.getItemValueInteger("manuaalimaara");
				lokidoc.recycle();
			}
			// }

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(lokidoc, view, db);
		return maara;
	}

	public static void tallenna_kuittaus_lokiin(Solutyo st,
			double muutos_riveina, String kone) {
		int muutos = (int) st.haeKpl(muutos_riveina);
		Vector<String> loki;
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");
		SimpleDateFormat sdf2 = new SimpleDateFormat("dd.MM.yyyy");
		Database db = null;
		Document lokidoc = null;
		View view = null;
		Calendar month_ago = Calendar.getInstance();
		month_ago.add(Calendar.MONTH, -1);
		try {
			String haku = sdf2.format(Calendar.getInstance().getTime()) + "-"
					+ st.getTyopisteid();
			Basics basics = new Basics();
			Session session = basics.getSession();
			String form = "loki";
			if (!basics.getDatabase().getFileName().contains("template")) {
				db = session.getDatabase("", "paivittaisraportointi.nsf");
				view = db.getView("lokit");
				int valmiina = (int) st.getValmiina_kpl();
				String valmiina_txt = valmiina + "/" + (int) (st.getKpl());
				lokidoc = view.getDocumentByKey(haku);
				if (lokidoc == null) {
					lokidoc = db.createDocument();
					lokidoc.replaceItemValue("form", form);
					lokidoc.replaceItemValue("pvm", session
							.createDateTime(Calendar.getInstance().getTime()));
					lokidoc.replaceItemValue("tyopisteid", st.getTyopisteid());
					lokidoc.replaceItemValue("haku", sdf2.format(Calendar
							.getInstance().getTime())
							+ "-" + st.getTyopisteid());
					lokidoc.computeWithForm(false, false);
					lokidoc.save();
				}
				loki = lokidoc.getItemValue("loki");
				loki = Tuotannonohjaus
						.tarkista_multivaluefieldin_tietojen_haku(lokidoc,
								loki, "loki");
				if (st.getDeadline() != null) {
					loki.add(st.getOviid() + "|" + st.getOvinumero() + "|"
							+ st.getTuotantosarjaid() + "|" + st.getMerkki()
							+ "|" + valmiina_txt + "|" + muutos + "|" + kone
							+ "|"
							+ sdf.format(Calendar.getInstance().getTime())
							+ "|" + sdf.format(st.getDeadline()));
				} else {
					loki.add(st.getOviid() + "|" + st.getOvinumero() + "|"
							+ st.getTuotantosarjaid() + "|" + st.getMerkki()
							+ "|" + valmiina_txt + "|" + muutos + "|" + kone
							+ "|"
							+ sdf.format(Calendar.getInstance().getTime()));
				}
				lokidoc.replaceItemValue("loki", loki);
				lokidoc.save();
			}

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(lokidoc, view, db);
	}

	public static List<String> konelista(String tyopisteid) {
		return Tuotannonohjaus_cacheton.konelista(tyopisteid, null);
	}

	public static List<String> konelista_kokoonpano() {
		return Arrays.asList("Kokoonpano levyovet",
				"Kokoonpano levyovet CIMEC", "Kokoonpano POA-ovet",
				"Kokoonpano paneeliovet");
	}

	public static List<String> konelista_kokoonpano2() {
		return Arrays.asList("HDF|Kokoonpano levyovet",
				"Muut|Kokoonpano levyovet CIMEC", "POA|Kokoonpano POA-ovet",
				"Paneeli|Kokoonpano paneeliovet");
	}

	public static String valittu_kone(String tyopisteid, String valittu_kone) {
		List<String> konelista = new Vector<String>();
		// Kokoonpano
		if ("3E2A79F83412980EC22588590027119C".equals(tyopisteid)) {
			konelista = Tuotannonohjaus_cacheton.konelista_kokoonpano();
			int indeksi = Integer.parseInt(valittu_kone);
			String kone = konelista.get(indeksi);
			return kone;
		}
		return null;
	}

	public static List<String> konelista(String tyopisteid, String valittu_kone) {
		List<String> konelista = new Vector<String>();
		List<String> konelista_suodatettu = new Vector<String>();
		// Maalaus
		if ("C1904AEA353AC2BCC22584D5002F11EA".equals(tyopisteid)) {
			konelista = Arrays.asList("Maalauslinja robotti",
					"Maalauslinja statiikka");
		}
		// CNC
		if ("14B8E51AA6BE9B79C22584E900436784".equals(tyopisteid)) {
			konelista = Arrays.asList("Albert 1", "Albert 2", "SCM");
		}
		// Kokoonpano
		if ("3E2A79F83412980EC22588590027119C".equals(tyopisteid)) {
			konelista = Tuotannonohjaus_cacheton.konelista_kokoonpano();
		}
		if (valittu_kone == null || "".equals(valittu_kone)) {
			return konelista;
		} else {
			int indeksi = Integer.parseInt(valittu_kone);
			konelista_suodatettu.add(konelista.get(indeksi));
			return konelista_suodatettu;
		}
	}

	public List<Lokirivi> hae_paivaraportti(String tyopisteid) {
		List<Lokirivi> paivaloki = this.hae_kuittausloki(tyopisteid, Calendar
				.getInstance());
		paivaloki = this.tiivista_raportti(paivaloki);
		// System.out.println("paivaloki: " + paivaloki.size());
		return paivaloki;
	}

	public boolean nayta_edellisen_tyopisteen_tyot(String tyopisteid) {
		List<String> tyopisteet = Tuotannonohjaus_cacheton
				.edellisen_tyopisteen_tyot();
		if (tyopisteet.contains(tyopisteid)) {
			return true;
		}
		return false;
	}

	public int edellisen_tyopisteen_toiden_maara(List<Lokirivi> rivit) {
		int summa = 0;
		for (Lokirivi lr : rivit) {
			summa += lr.getKpl();
		}
		return summa;
	}

	public List<Lokirivi> hae_edellisen_tyopisteen_tyot(String tyopisteid) {
		// System.out.println("tyopisteid: " + tyopisteid);
		// Vain maalaus
		// if(!.equals(tyopisteid)){
		// return new Vector<Lokirivi>();
		// }
		List<Lokirivi> kaikki_suodatetut = new Vector<Lokirivi>();
		List<String> tyopisteet = Tuotannonohjaus_cacheton
				.edellisen_tyopisteen_tyot();
		List<String> hdf_tuotantopolut = new Vector<String>();
		List<String> poa_tuotantopolut = new Vector<String>();
		List<String> paneeli_tuotantopolut = new Vector<String>();
		// hdf_tuotantopolut.add("313C9E2DAF567E38C22584D5002C0536");
		hdf_tuotantopolut.add("58810D9833189272C2258611003F171D");
		poa_tuotantopolut.add("E5185409E86CB9C0C22584D5002C8196");
		paneeli_tuotantopolut.add("F07CCE0A9446E28CC22584D5002C97BE");
		if (!tyopisteet.contains(tyopisteid)) {
			return new Vector<Lokirivi>();
		}
		for (Tuotantopolku tp : this.getTuotantopolut().values()) {
			String edellinen_tyopisteid_hdf = null;
			String edellinen_tyopisteid_paneeli = null;
			String edellinen_tyopisteid_poa = null;
			List<Tuotantostep> steplista = tp.getSteplista();
			Collections.sort(steplista, tuotantostepvertailu);
			for (Tuotantostep ts : steplista) {
				// System.out.println("ts: " + ts.getOtsikko());
				if (tyopisteid.equals(ts.getTyopisteid())) {
					break;
				}
				if (hdf_tuotantopolut.contains(tp.getId())) {
					edellinen_tyopisteid_hdf = ts.getTyopisteid();
				}
				if (poa_tuotantopolut.contains(tp.getId())) {
					edellinen_tyopisteid_poa = ts.getTyopisteid();
				}
				if (paneeli_tuotantopolut.contains(tp.getId())) {
					edellinen_tyopisteid_paneeli = ts.getTyopisteid();
				}
			}
			if (hdf_tuotantopolut.contains(tp.getId())
					&& edellinen_tyopisteid_hdf != null) {
				List<Lokirivi> raportti = this
						.hae_paivaraportti(edellinen_tyopisteid_hdf);
				// System.out.println("edellinen_tyopisteid_hdf: " +
				// edellinen_tyopisteid_hdf);
				kaikki_suodatetut.addAll(raportti);
			}
			if (edellinen_tyopisteid_poa != null) {
				List<Lokirivi> raportti = this
						.hae_paivaraportti(edellinen_tyopisteid_poa);
				kaikki_suodatetut.addAll(raportti);
			}
			if (edellinen_tyopisteid_paneeli != null) {
				List<Lokirivi> raportti = this
						.hae_paivaraportti(edellinen_tyopisteid_paneeli);
				kaikki_suodatetut.addAll(raportti);
			}

		}
		return kaikki_suodatetut;
	}

	public static List<String> edellisen_tyopisteen_tyot() {

		List<String> tyopisteet = new Vector<String>();
		// Prässi
		tyopisteet.add("3531EE213BEC03DBC22584D5003038D6");
		// CNC
		tyopisteet.add("14B8E51AA6BE9B79C22584E900436784");
		// CNC heloitus
		tyopisteet.add("117ACFED7AA7EA0CC22584D5002EF93B");
		// Maalauslinja
		tyopisteet.add("C1904AEA353AC2BCC22584D5002F11EA");
		// Kokoonpano
		tyopisteet.add("3E2A79F83412980EC22588590027119C");
		return tyopisteet;
	}

	public List<Lokirivi> suodata_paivaraportti(String ovityyppi,
			List<Lokirivi> suodatettavat) {
		List<Lokirivi> suodatettu = new Vector<Lokirivi>();
		for (Lokirivi rivi : suodatettavat) {
			if (rivi.getTilaussarjan_nimi().toLowerCase().contains(ovityyppi)) {
				suodatettu.add(rivi);
			}
		}
		return suodatettu;
	}

	public List<Lokirivi> hae_paivaraportti2(String tyopisteid) {
		Calendar cal = Calendar.getInstance();
//		cal.add(Calendar.DATE, -2);
		List<Lokirivi> paivaloki = this.hae_kuittausloki(tyopisteid, cal);
		// return this.tiivista_raportti(paivaloki);
		Collections.sort(paivaloki, lokivertailu);
		return paivaloki;
	}

	public List<Lokirivi> hae_paivaraportti_viikkoraportista(
			HashMap<Integer, List<Lokirivi>> viikkoraportti) {
		List<Lokirivi> koosteloki = new Vector<Lokirivi>();
		List<Lokirivi> loki = viikkoraportti.get(Calendar.getInstance().get(
				Calendar.DAY_OF_WEEK));
		HashMap<String, Lokirivi> loki_sarjoittain = new HashMap<String, Lokirivi>();
		for (Lokirivi lr : loki) {
			Lokirivi koosterivi = loki_sarjoittain.get(lr.getTilaussarjaid());
			if (koosterivi == null) {
				Lokirivi uusi_lr = new Lokirivi();
				uusi_lr.setTilaussarjaid(lr.getTilaussarjaid());
				uusi_lr.setKpl(lr.getKpl());
				uusi_lr.setTilaussarjan_nimi(lr.getTilaussarjan_nimi());
				loki_sarjoittain.put(lr.getTilaussarjaid(), uusi_lr);
			} else {
				koosterivi.setKpl(koosterivi.getKpl() + lr.getKpl());
			}
		}
		for (String key : loki_sarjoittain.keySet()) {
			koosteloki.add(loki_sarjoittain.get(key));
		}
		return koosteloki;
	}

	public List<Lokirivi> tiivista_raportti(List<Lokirivi> loki) {
		List<Lokirivi> koosteloki = new Vector<Lokirivi>();
		HashMap<String, Lokirivi> loki_sarjoittain = new HashMap<String, Lokirivi>();
		for (Lokirivi lr : loki) {
			Lokirivi koosterivi = loki_sarjoittain.get(lr.getTilaussarjaid());
			if (koosterivi == null) {
				Lokirivi uusi_lr = new Lokirivi();
				uusi_lr.setTilaussarjaid(lr.getTilaussarjaid());
				uusi_lr.setKpl(lr.getKpl());
				uusi_lr.setTilaussarjan_nimi(lr.getTilaussarjan_nimi());
				loki_sarjoittain.put(lr.getTilaussarjaid(), uusi_lr);
			} else {
				koosterivi.setKpl(koosterivi.getKpl() + lr.getKpl());
			}
		}
		for (String key : loki_sarjoittain.keySet()) {
			koosteloki.add(loki_sarjoittain.get(key));
		}
		return koosteloki;
	}

	public List<Paivamittari> hae_mittarit(
			HashMap<Integer, List<Lokirivi>> viikkoraportti, String tyopisteid) {
		return this.hae_mittarit(Calendar.getInstance(), viikkoraportti,
				tyopisteid);
	}

	public List<Paivamittari> hae_mittarit(Calendar cal,
			HashMap<Integer, List<Lokirivi>> viikkoraportti, String tyopisteid) {
		HashMap<String, Paivamittari> map = new HashMap<String, Paivamittari>();
		List<Paivamittari> mittarit = new Vector<Paivamittari>();
		List<Lokirivi> loki = viikkoraportti.get(cal.get(Calendar.DAY_OF_WEEK));
		for (Lokirivi lr : loki) {
			String kone = lr.getKone();
			String hakutunniste_vakiotavoite = tyopisteid + kone;
			String hakutunniste_poikkeustavoite = Tavoitteet
					.date_to_string(cal)
					+ tyopisteid + kone;
			if ("null".equals(kone)) {
				kone = this.tyopistenimi(tyopisteid);
				hakutunniste_vakiotavoite = tyopisteid;
				hakutunniste_poikkeustavoite = Tavoitteet.date_to_string(cal)
						+ tyopisteid;
			}
			Paivamittari pm = map.get(kone);
			if (pm == null) {
				pm = new Paivamittari();
			}
			pm.setKuitattu(pm.getKuitattu() + lr.getKpl());
			Tavoite tavoite = this.getPoikkeustavoitteet().get(
					hakutunniste_poikkeustavoite);
			if (tavoite == null) {
				tavoite = this.getVakiotavoitteet().get(
						hakutunniste_vakiotavoite);
			}
			if (tavoite != null) {
				pm.setTavoite((int) tavoite.getMaara());
			}
			pm.setTyopisteen_nimi(kone);
			map.put(kone, pm);
		}
		for (String key : map.keySet()) {
			Paivamittari pm = map.get(key);
			pm.setKuitattu(pm.getKuitattu()
					+ this.hae_manuaalimaara(tyopisteid));
			mittarit.add(pm);
		}
		return mittarit;
	}

	HashMap<String, Integer> manuaalimaarat;

	public HashMap<String, Integer> getManuaalimaarat() {
		if (manuaalimaarat == null) {
			manuaalimaarat = new HashMap<String, Integer>();
		}
		return manuaalimaarat;
	}

	public void setManuaalimaarat(HashMap<String, Integer> manuaalimaarat) {
		this.manuaalimaarat = manuaalimaarat;
	}

	public int getManuaalimaara(String tyopisteid) {
		if (this.getManuaalimaarat().get(tyopisteid) != null) {
			return (int) this.getManuaalimaarat().get(tyopisteid);
		}
		return 0;
	}

	public HashMap<Integer, List<Lokirivi>> hae_viikkoraportti(String tyopisteid) {
		return this.hae_viikkoraportti(tyopisteid, Calendar.getInstance());
	}

	public HashMap<Integer, List<Lokirivi>> hae_viikkoraportti(
			String tyopisteid, Calendar cal) {
		HashMap<Integer, List<Lokirivi>> viikkoraportti = new HashMap<Integer, List<Lokirivi>>();
		// Calendar cal = Calendar.getInstance();
		int index = 0;
		if (Calendar.TUESDAY == cal.get(Calendar.DAY_OF_WEEK)) {
			index = -1;
		}
		if (Calendar.WEDNESDAY == cal.get(Calendar.DAY_OF_WEEK)) {
			index = -2;
		}
		if (Calendar.THURSDAY == cal.get(Calendar.DAY_OF_WEEK)) {
			index = -3;
		}
		if (Calendar.FRIDAY == cal.get(Calendar.DAY_OF_WEEK)) {
			index = -4;
		}
		if (Calendar.SATURDAY == cal.get(Calendar.DAY_OF_WEEK)) {
			index = -5;
		}
		if (Calendar.SUNDAY == cal.get(Calendar.DAY_OF_WEEK)) {
			index = -6;
		}
		for (int i = index; i < index + 7; ++i) {
			Calendar c = Calendar.getInstance();
			c.setTime(cal.getTime());
			c.add(Calendar.DATE, i);
			List<Lokirivi> loki = this.hae_kuittausloki(tyopisteid, c);
			viikkoraportti.put(c.get(Calendar.DAY_OF_WEEK), loki);
		}
		return viikkoraportti;
	}

	// public HashMap<Integer,List<Lokirivi>>
	// hae_viikkolista(HashMap<Integer,List<Lokirivi>> viikkolista, ){
	// if(viikkolista == null){
	// viikkolista = this.hae_viikkoraportti(tyopisteid)
	// }
	// return viikkolista;
	// }

	public List<Lokirivi> hae_kuittausloki_date(String tyopisteid, Date date) {
		Calendar cal = Calendar.getInstance();
		if (date != null) {
			cal.setTime(date);
		}
		List<Lokirivi> loki = this.hae_kuittausloki(tyopisteid, cal);
		Collections.sort(loki, lokivertailu);
		return loki;
	}

	public List<Lokirivi> hae_kuittausloki_date_reklamaatio(String tyopisteid,
			Date date) {
		Calendar cal = Calendar.getInstance();
		if (date != null) {
			cal.setTime(date);
		}
		List<Lokirivi> loki = this.hae_kuittausloki_reklamaatiot(tyopisteid, cal);
//		Collections.sort(loki, lokivertailu);
		return loki;
	}

	// public String toimitusvarmuusprosentti(List<Lokirivi> loki) {
	// DecimalFormat df = new DecimalFormat("0.#");
	// double ajoissa = 0;
	// double yht = 0;
	// for (Lokirivi lr : loki) {
	// Double paivia_myohassa_double = lr.paivia_myohassa_double();
	// if (paivia_myohassa_double != null) {
	// yht += lr.getKpl();
	// if (paivia_myohassa_double < 1) {
	// ajoissa += 1;
	// }
	// }
	// }
	// if (yht < 1) {
	// return "-";
	// } else {
	// double prosentti = 100 * ajoissa / yht;
	// return df.format(prosentti);
	// }
	// }
	//
	// public int toimitusvarmuusprosentti_tanaan(String tyopisteid) {
	// DecimalFormat df = new DecimalFormat("0.#");
	// double ajoissa = 0;
	// double yht = 0;
	// Calendar cal = Calendar.getInstance();
	// List<Lokirivi> loki = this.hae_kuittausloki_date(tyopisteid, cal
	// .getTime());
	// for (Lokirivi lr : loki) {
	// Double paivia_myohassa_double = lr.paivia_myohassa_double();
	// // System.out.println("paivia_myohassa_double: " +
	// // paivia_myohassa_double);
	// if (paivia_myohassa_double != null) {
	// yht += lr.getKpl();
	// if (paivia_myohassa_double < 1) {
	// ajoissa += 1;
	// }
	// }
	// }
	// if (yht < 1) {
	// return 0;
	// } else {
	// double prosentti = 100 * ajoissa / yht;
	// return (int) prosentti;
	// // return df.format(prosentti);
	// }
	// }

	public List<Lokirivi> hae_kuittausloki(String tyopisteid, Calendar cal) {
		return this.hae_kuittausloki(tyopisteid, cal, false);
	}

	public List<Lokirivi> hae_kuittausloki(String tyopisteid, Calendar cal,
			boolean reklamaatio) {
		HashMap<String, Lokirivi> map = new HashMap<String, Lokirivi>();
		List<Lokirivi> lokit = new Vector<Lokirivi>();
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");
		SimpleDateFormat sdf2 = new SimpleDateFormat("dd.MM.yyyy");
		SimpleDateFormat sdf3 = new SimpleDateFormat("HH:mm:ss");

		Calendar bt = Calendar.getInstance();
		bt.setTime(cal.getTime());
		bt.set(Calendar.HOUR_OF_DAY, 0);
		bt.set(Calendar.MINUTE, 0);
		bt.set(Calendar.SECOND, 1);
		Calendar et = Calendar.getInstance();
		et.setTime(cal.getTime());
		et.set(Calendar.HOUR_OF_DAY, 23);
		et.set(Calendar.MINUTE, 59);
		et.set(Calendar.SECOND, 59);
		String tyopisteen_nimi = this.tyopistenimi(tyopisteid);
		List<Calendar> vuorokohtaiset_ajat_ovet = Tyopisteseuranta2
				.hae_vuoron_aloitus_ja_lopetusaika(tyopisteen_nimi, bt, et,
						"ovi");
		List<Calendar> vuorokohtaiset_ajat_karmit = Tyopisteseuranta2
				.hae_vuoron_aloitus_ja_lopetusaika(tyopisteen_nimi, bt, et,
						"karmi");
		List<Calendar> vuorokohtaiset_ajat_kynnykset = Tyopisteseuranta2
				.hae_vuoron_aloitus_ja_lopetusaika(tyopisteen_nimi, bt, et,
						"kynnys");

		Database db = null;
		Document lokidoc = null;
		View view = null;

		try {
			String haku = sdf2.format(cal.getTime()) + "-" + tyopisteid;
			Session session = new Basics().getSession();
			db = session.getDatabase("", "paivittaisraportointi.nsf");
			if (reklamaatio) {
				view = db.getView("lokit_reklamaatio");
			} else {
				view = db.getView("lokit");
			}
			lokidoc = view.getDocumentByKey(haku);
			if (lokidoc != null) {
				Vector<String> loki = lokidoc.getItemValue("loki");
				int manuaalimaara = lokidoc
						.getItemValueInteger("manuaalimaara");
				this.getManuaalimaarat().put(tyopisteid, manuaalimaara);
				loki = Tuotannonohjaus
						.tarkista_multivaluefieldin_tietojen_haku(lokidoc,
								loki, "loki");
				for (String lokirivi : loki) {
					char someChar = '|';
					int count = 0;

					for (int i = 0; i < lokirivi.length(); i++) {
						if (lokirivi.charAt(i) == someChar) {
							count++;
						}
					}
					if (count > 6) {

						String jaljella = lokirivi;
						String tilaussarjaid = null;
						String oviid = "";
						String kone = null;
						String ovitunniste = null;
						String merkki = null;
						int kpl = 0;
						String aika_string = null;
						String suunniteltu_deadline_string = null;
						Date suunniteltu_deadline = null;
						for (int i = 0; i < count; ++i) {
							String data = jaljella.substring(0, jaljella
									.indexOf("|"));
							jaljella = jaljella.substring(
									jaljella.indexOf("|") + 1, jaljella
											.length());
							if (i == 0) {
								// lr.setOviid(data);
								oviid = data;
							}
							if (i == 1) {
								// lr.setOvitunniste(data);
								ovitunniste = data;
							}
							if (i == 2) {
								tilaussarjaid = data;
								// lr.setTilaussarja(this.getTilaussarjatByTilaussarjaid().get(data));
							}
							if (i == 3) {
								// lr.setMerkki(data);
								merkki = data;
							}
							if (i == 4) {
								// lr.setValmiina(data);
							}
							if (i == 5) {
								kpl = Integer.parseInt(data);
							}
							if (i == 6) {
								kone = data;
							}
							if (i == 7) {
								aika_string = data;
							}
						}
						if (count == 7) {
							aika_string = jaljella;
						}
						if (count == 8) {
							suunniteltu_deadline_string = jaljella;
							suunniteltu_deadline = sdf
									.parse(suunniteltu_deadline_string);
						}

						Calendar begin_time = vuorokohtaiset_ajat_ovet.get(0);
						Calendar end_time = vuorokohtaiset_ajat_ovet.get(1);
						if (oviid.contains("kynnys")) {
							begin_time = vuorokohtaiset_ajat_kynnykset.get(0);
							end_time = vuorokohtaiset_ajat_kynnykset.get(1);
						}
						if (oviid.contains("karmi")) {
							begin_time = vuorokohtaiset_ajat_karmit.get(0);
							end_time = vuorokohtaiset_ajat_karmit.get(1);
						}

						String sarjatunniste = tilaussarjaid + kone + ovitunniste + aika_string;
						Lokirivi lr = map.get(sarjatunniste);
						if (lr == null) {
							lr = new Lokirivi();
						}
						lr.setMerkki(merkki);
						lr.setOvitunniste(ovitunniste);
						lr.setTilaussarjaid(tilaussarjaid);
						Tilaussarja ts = this.getTilaussarjatByTilaussarjaid()
								.get(tilaussarjaid);
						if (ts != null) {
							lr.setTilaussarjan_nimi(ts.getNimi());
						}
						lr.setKpl(lr.getKpl() + kpl);
						lr.setKone(kone);

						Date date = sdf.parse(aika_string);
						lr.setAika_string(sdf.format(date));
						lr.setAika(date);
						lr.setSuunniteltu_deadline(suunniteltu_deadline);

						Calendar kuittausaika = Calendar.getInstance();
						kuittausaika.setTime(date);
						if (kuittausaika.after(begin_time)
								&& kuittausaika.before(end_time)) {
							map.put(sarjatunniste, lr);
						}

					}
				}
			}

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(lokidoc, view, db);

		for (String key : map.keySet()) {
			Lokirivi lr = map.get(key);
			lokit.add(lr);
		}
		return lokit;
	}

	public List<Lokirivi> hae_kuittausloki_reklamaatiot(String tyopisteid, Calendar cal) {
		HashMap<String, Lokirivi> map = new HashMap<String, Lokirivi>();
		List<Lokirivi> lokit = new Vector<Lokirivi>();
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");
		SimpleDateFormat sdf2 = new SimpleDateFormat("dd.MM.yyyy");
		SimpleDateFormat sdf3 = new SimpleDateFormat("HH:mm:ss");

		Database db = null;
		Database db2 = null;
		Document lokidoc = null;
		View view = null;
		View view2 = null;
		View view3 = null;
		DocumentCollection reklamaatiodc = null;
		Document tyodoc = null;
		Document reklamaatiodoc = null;
		Document reklamaatiodoc_next = null;

		try {
			for(int j = 0; j < 1; ++j){
				Calendar c2 = Calendar.getInstance();
				c2.setTime(cal.getTime());
				c2.add(Calendar.DATE, -j);
				


				Calendar bt = Calendar.getInstance();
				bt.setTime(c2.getTime());
				bt.set(Calendar.HOUR_OF_DAY, 0);
				bt.set(Calendar.MINUTE, 0);
				bt.set(Calendar.SECOND, 1);
				Calendar et = Calendar.getInstance();
				et.setTime(c2.getTime());
				et.set(Calendar.HOUR_OF_DAY, 23);
				et.set(Calendar.MINUTE, 59);
				et.set(Calendar.SECOND, 59);
				String tyopisteen_nimi = this.tyopistenimi(tyopisteid);
				List<Calendar> vuorokohtaiset_ajat_ovet = Tyopisteseuranta2
						.hae_vuoron_aloitus_ja_lopetusaika(tyopisteen_nimi, bt, et,
								"ovi");
				List<Calendar> vuorokohtaiset_ajat_karmit = Tyopisteseuranta2
						.hae_vuoron_aloitus_ja_lopetusaika(tyopisteen_nimi, bt, et,
								"karmi");
				List<Calendar> vuorokohtaiset_ajat_kynnykset = Tyopisteseuranta2
						.hae_vuoron_aloitus_ja_lopetusaika(tyopisteen_nimi, bt, et,
								"kynnys");
				
			for(Tyopiste tyopiste: this.getTyopisteet().values()){
				String haku = sdf2.format(c2.getTime()) + "-" + tyopiste.getTyopisteid();
				Session session = new Basics().getSession();
				db = session.getDatabase("", "paivittaisraportointi.nsf");
				db2 = session.getDatabase("", "edux/tuotanto.nsf");
//				if (reklamaatio) {
					view = db.getView("lokit_reklamaatio");
					view2 = db2.getView("ReklamaatiotbyReklamaatioID");
					view3 = db2.getView("TyotbyOviID");
//				} else {
//					view = db.getView("lokit");
//				}
				List<String> oviidt = new Vector<String>();
				lokidoc = view.getDocumentByKey(haku,true);
				if (lokidoc != null) {
					Vector<String> loki = lokidoc.getItemValue("loki");
//					int manuaalimaara = lokidoc
//							.getItemValueInteger("manuaalimaara");
//					this.getManuaalimaarat().put(tyopisteid, manuaalimaara);
					loki = Tuotannonohjaus
							.tarkista_multivaluefieldin_tietojen_haku(lokidoc,
									loki, "loki");
//					System.out.println("haku: " + haku);
//					System.out.println("loki: " + loki.size());
					for (String lokirivi : loki) {
						char someChar = '|';
						int count = 0;

						for (int i = 0; i < lokirivi.length(); i++) {
							if (lokirivi.charAt(i) == someChar) {
								count++;
							}
						}
//						System.out.println("lokirivi: " + lokirivi);

						String reklamaatioid = "";
						//System.out.println("count: " + count);
						if (count > 7) {

							String jaljella = lokirivi;
							String tilaussarjaid = null;
							String oviid = "";
							String kone = null;
							String ovitunniste = null;
							String merkki = null;
							int kpl = 0;
							String aika_string = null;
							String suunniteltu_deadline_string = null;
							Date suunniteltu_deadline = null;
							for (int i = 0; i < count; ++i) {
								String data = jaljella.substring(0, jaljella
										.indexOf("|"));
								//System.out.println(i + "data: " + data + " - " + jaljella);
								jaljella = jaljella.substring(
										jaljella.indexOf("|") + 1, jaljella
												.length());
								if (i == 0) {
									// lr.setOviid(data);
									oviid = data;
								}
								if (i == 1) {
									// lr.setOvitunniste(data);
									ovitunniste = data;
								}
								if (i == 2) {
									tilaussarjaid = data;
									// lr.setTilaussarja(this.getTilaussarjatByTilaussarjaid().get(data));
								}
								if (i == 3) {
									// lr.setMerkki(data);
									merkki = data;
								}
								if (i == 4) {
									// lr.setValmiina(data);
								}
								if (i == 5) {
									kpl = Integer.parseInt(data);
								}
								if (i == 6) {
									kone = data;
								}
								if (i == 7) {
									aika_string = data;
								}
//								if (i == 8) {
//									suunniteltu_deadline_string = jaljella;
//									suunniteltu_deadline = sdf
//											.parse(suunniteltu_deadline_string);
//								}
							}
							if (count == 8) {
								reklamaatioid = jaljella;
							}
//							if (count == 7) {
//								aika_string = data;
//							}
//							if (count == 8) {
////								suunniteltu_deadline_string = jaljella;
////								suunniteltu_deadline = sdf
////										.parse(suunniteltu_deadline_string);
//							}
//							String reklamaatioid = "";
//							if (count == 9) {
//								reklamaatioid = jaljella;
//							}

//							System.out.println("kone: " + kone);
							Calendar begin_time = vuorokohtaiset_ajat_ovet.get(0);
							Calendar end_time = vuorokohtaiset_ajat_ovet.get(1);
							if (oviid.contains("kynnys")) {
								begin_time = vuorokohtaiset_ajat_kynnykset.get(0);
								end_time = vuorokohtaiset_ajat_kynnykset.get(1);
							}
							if (oviid.contains("karmi")) {
								begin_time = vuorokohtaiset_ajat_karmit.get(0);
								end_time = vuorokohtaiset_ajat_karmit.get(1);
							}

							String sarjatunniste = tilaussarjaid + kone;
//							System.out.println("aika_string: "  +aika_string);
							

							
//							if(!oviidt.contains(oviid+kone) || true){
//								oviidt.add(oviid);
							if(!"".equals(reklamaatioid)){
								reklamaatiodoc = view2.getDocumentByKey(reklamaatioid,true);
//								reklamaatiodoc = reklamaatiodc.getFirstDocument();
//								System.out.println("reklamaatiodc: " + reklamaatiodc.getCount());
							//19.12.2025(Sampo)	System.out.println("reklamaatioid: " + reklamaatioid);
							//19.12.2025(Sampo)	System.out.println("reklamaatiodoc: " + reklamaatiodoc);
								if(reklamaatiodoc != null){
									String palautettu_vaiheesta = null;
									String syy = reklamaatiodoc.getItemValueString("syy");
									String syy2 = reklamaatiodoc.getItemValueString("syy2");
									String vaiheid = reklamaatiodoc.getItemValueString("vaiheid");
									String tuotantopolkuid = reklamaatiodoc.getItemValueString("tuotantopolkuid");
									String palautettuvaiheesta = reklamaatiodoc.getItemValueString("palautettuvaiheesta");
									Tuotantopolku tp2 = this.getTuotantopolut().get(tuotantopolkuid);
	
									String alkup_lapimenopaiva = "";
									tyodoc = view3.getDocumentByKey(oviid,true);
									if (tyodoc != null) {
										Solutyo st = Tuotannonohjaus_cacheton.hae_tyo_viivakoodilla3(this.getTuotantopolut(), tyodoc, tyopisteid);
//										System.out.println("st: " + st);
										if(st != null){
											if(st.getKuitattu() != null){
												alkup_lapimenopaiva = sdf2.format(st.getKuitattu());
											}
										}
									}
									

//									Lokirivi lr = map.get(sarjatunniste);
//									if (lr == null) {
//										lr = new Lokirivi();
//									}
									
									Lokirivi lr = new Lokirivi();
									
									lr.setMerkki(merkki);
									lr.setOvitunniste(ovitunniste);
									lr.setTilaussarjaid(tilaussarjaid);
									Tilaussarja ts = this.getTilaussarjatByTilaussarjaid()
											.get(tilaussarjaid);
									if (ts != null) {
										lr.setTilaussarjan_nimi(ts.getNimi());
									}
									lr.setKpl(kpl);
									lr.setKone(kone);

									Date date = sdf.parse(aika_string);
									lr.setAika_string(sdf2.format(date));
									lr.setAika(date);
									lr.setSuunniteltu_deadline(suunniteltu_deadline);
									
									lr.setAlkup_lapimenopaiva(alkup_lapimenopaiva);
									
									//								System.out.println("tyopisteid: " + tyopisteid);
	//								System.out.println("palautettuvaiheesta: " + palautettuvaiheesta);
	//								
	//								boolean palautusvaihe_ok = false;
	
	
									String palautusvaiheen_tyopisteid = null;
									String palautettuvaiheesta_tyopisteid = null;
									for(Tuotantostep ts2: tp2.getStepit().values()){
										if(palautettuvaiheesta.equals(ts2.getId())){
											palautettuvaiheesta_tyopisteid = ts2.getTyopisteid();
										}
										if(vaiheid.equals(ts2.getId())){
											palautusvaiheen_tyopisteid = ts2.getTyopisteid();
										}
									}
//									System.out.println("kone: " + kone);
									boolean b1 = ("-".equals(kone) && tyopisteid.equals(palautusvaiheen_tyopisteid));
									boolean b2 = ("@".equals(kone) && tyopisteid.equals(palautusvaiheen_tyopisteid));
				//19.12.2025(Sampo)System.out.println(kone + " - " + b1 + " - " + b2 + ": " + palautettuvaiheesta_tyopisteid + " - " + palautusvaiheen_tyopisteid);
									
									if(b1 || b2){
										for(Tuotantostep ts2: tp2.getStepit().values()){
											if(palautettuvaiheesta.equals(ts2.getId())){
	//												System.out.println("tyopisteid2: " + ts2.getOtsikko() + ts2.getTyopisteid());
												palautettu_vaiheesta = ts2.getOtsikko();
											}
										}

										lr.setPalautettu_date(sdf2.format(reklamaatiodoc.getCreated().toJavaDate()));
										
										lr.setPalautettu_vaiheesta(palautettu_vaiheesta);
										lr.setPalautuksen_syy(syy);
										lr.setPalautuksen_syy(syy2);
										Calendar kuittausaika = Calendar.getInstance();
										kuittausaika.setTime(date);
										if (kuittausaika.after(begin_time) && kuittausaika.before(end_time)) {

//											if(b1){
//												lr.setPalautettu_date(null);
//											}
//											if(b2){
//												lr.setAika_string(null);
//											}
//											map.put(lr.ge, lr);
											lokit.add(lr);
										}
									}
//									reklamaatiodoc_next = reklamaatiodc.getNextDocument(reklamaatiodoc);
//									reklamaatiodoc.recycle();
//									reklamaatiodoc = reklamaatiodoc_next;
								}
							}
						}
					}
				}
			}

			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(reklamaatiodoc, lokidoc, tyodoc, view, view2, view3, db, db2);

//		for (String key : map.keySet()) {
//			Lokirivi lr = map.get(key);
//			lokit.add(lr);
//		}
		return lokit;
	}

	public void tyhjenna_kuittausloki() {
		Database db = null;
		ViewEntry lokivec = null;
		ViewEntry next_vec = null;
		ViewEntryCollection vec = null;
		View view = null;
		Calendar month_ago = Calendar.getInstance();
		month_ago.add(Calendar.MONTH, -1);
		try {
			db = new Basics().getSession().getDatabase("",
					"paivittaisraportointi.nsf");
			view = db.getView("lokit");
			vec = view.getAllEntries();
			lokivec = vec.getFirstEntry();
			while (lokivec != null) {
				if (lokivec.isDocument()) {
					Document lokidoc = lokivec.getDocument();
					Calendar created = Calendar.getInstance();
					created
							.setTime(lokidoc.getInitiallyModified()
									.toJavaDate());
					if (created.before(month_ago)) {
						lokidoc.replaceItemValue("form", "poisto");
						lokidoc.replaceItemValue("original_form", "loki");
						lokidoc.save();
						lokidoc.recycle();
					}
				}
				next_vec = vec.getNextEntry(lokivec);
				lokivec.recycle();
				lokivec = next_vec;
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(lokivec, next_vec, vec, view, db);
	}

	public void tayta_tilaussarjat() {
		HashMap<String, Tilaussarja> map = new HashMap<String, Tilaussarja>();
		Database db = null;
		ViewEntry lokivec = null;
		ViewEntry next_vec = null;
		ViewEntryCollection vec = null;
		View view = null;
		Calendar month_ago = Calendar.getInstance();
		month_ago.add(Calendar.MONTH, -1);
		try {
			db = new Basics().getSession().getDatabase("",
					"tuotannon_ohjaus.nsf");
			view = db.getView("TilaussarjatByTilaussarjaID");
			view.refresh();
			view.setAutoUpdate(false);
			vec = view.getAllEntries();
			lokivec = vec.getFirstEntry();
			while (lokivec != null) {
				if (lokivec.isDocument()) {
					Document lokidoc = lokivec.getDocument();
					Calendar created = Calendar.getInstance();
					created
							.setTime(lokidoc.getInitiallyModified()
									.toJavaDate());
					// if(created.before(month_ago)){
					String nimi = lokidoc.getItemValueString("nimi");
					String kokoonpanotyopiste = lokidoc
							.getItemValueString("kokoonpanotyopiste");
					String tilaussarjaid = lokidoc
							.getItemValueString("tilaussarjaid");
					Tilaussarja ts = new Tilaussarja();
					ts.setTilaussarjaid(tilaussarjaid);
					ts.setNimi(nimi);
					// if(!"".equals(kokoonpanotyopiste)){
					// System.out.println(tilaussarjaid + " - " + nimi + " - " +
					// kokoonpanotyopiste);
					// }
					ts.setKokoonpanotyopiste(kokoonpanotyopiste);
					map.put(tilaussarjaid, ts);
					lokidoc.save();
					lokidoc.recycle();
					// }
				}
				next_vec = vec.getNextEntry(lokivec);
				lokivec.recycle();
				lokivec = next_vec;
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(lokivec, next_vec, vec, view, db);
		this.setTilaussarjatByTilaussarjaid(map);
	}

	public void sijoita_uuteen_sarjaan(List<String> valitut_ovet,
			String sarjan_nimi, Tuotannonohjaus to) {
		Basics basics = new Basics();
		Database liitehallinta_db = null;
		Database ovihallinta_db = null;
		Database db = null;
		View view = null;
		View view2 = null;
		View view3 = null;
		Document asetusdoc = null;
		DocumentCollection dc = null;
		Document doc = null;
		Document ovidoc = null;
		Document next_doc = null;
		// System.out.println("sijoita_uuteen_sarjaan - funktio sarjan_sisalto_1 - sivulla");
		// System.out.println("sarjan_nimi_uusi: " + sarjan_nimi_uusi);
		try {

			// Luodaan uusi tilaussarja
			db = basics.getDatabase();
			liitehallinta_db = basics.getSession().getDatabase("",
					"tuotannon_ohjaus");
			ovihallinta_db = basics.getSession().getDatabase("",
					"edux/ovihallinta.nsf");
			view3 = liitehallinta_db.getView("AsetuksetByAsetusID");
			asetusdoc = view3.getDocumentByKey(
					"536696ACDEFFC515C2258875003FA1DE", true);
			int jarjestysnumero = asetusdoc
					.getItemValueInteger("jarjestysnumero");
			String sarjan_nimi_uusi = sarjan_nimi + " (" + jarjestysnumero
					+ ")";
			if (!db.getFileName().toLowerCase().contains("template")) {
				view2 = ovihallinta_db.getView("(ovetbyOviID)");
				view = db.getView("TyotbyOviID");
				doc = liitehallinta_db.createDocument();
				doc.replaceItemValue("form", "Tilaussarja");
				doc.replaceItemValue("nimi", sarjan_nimi_uusi);
				doc.computeWithForm(false, false);
				doc.save();

				// Päivitetään työdokumentit
				String tilaussarjaid = doc.getItemValueString("tilaussarjaid");
				for (String oviid : valitut_ovet) {
					ovidoc = view2.getDocumentByKey(oviid, true);
					if (ovidoc != null) {
						ovidoc.replaceItemValue("tilaussarjaid", tilaussarjaid);
						ovidoc.save();
						for (String tyyppi : Arrays.asList("", "karmi",
								"kynnys")) {
							String haku = oviid + tyyppi;
							doc = view.getDocumentByKey(haku);
							if (doc != null) {
								doc.replaceItemValue("tilaussarjaid",
										tilaussarjaid);
								doc.save();
							}
						}
					}
				}

				// Päivitetään cache
				to.getSarjaotsikot().put(tilaussarjaid, sarjan_nimi_uusi);
				for (Solutyo st : to.getTyot()) {
					String oviid = st.getOviid();
					oviid = oviid.replace("kynnys", "");
					oviid = oviid.replace("karmi", "");
					if (valitut_ovet.contains(oviid)) {
						st.setTuotantosarjaid(tilaussarjaid);
						st.setTuotantosarjan_nimi(sarjan_nimi_uusi);
					}
				}
			}
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(asetusdoc, doc, next_doc, dc, view, view2, view3, db,
				liitehallinta_db, ovihallinta_db);
		// System.out.println("valitut_ovet: " +valitut_ovet);
	}

	public static HashMap<String, Integer> hae_kapasiteetit_tyopisteittain_ja_viikoittain(
			List<Calendar> paivat) {
		HashMap<String, Integer> yksikot = new HashMap<String, Integer>();
		Basics perus = new Basics();
		Database db = perus.getDatabase();
		View haku = null;
		DocumentCollection coll = null;
		Document doc = null;
		try {
			haku = db.getView("Kapasiteetitviikottain");
			haku.refresh();
			haku.setAutoUpdate(false);
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy/ww");
			for (Calendar cal : paivat) {
				String viikkohaku = sdf.format(cal.getTime());
				for (String kone : Tuotannonohjaus_cacheton
						.konelista_kokoonpano()) {
					String hakulause = kone + viikkohaku;
					doc = haku.getDocumentByKey(hakulause, true);
					if (doc != null) {
						int kapasiteetti = doc
								.getItemValueInteger("kapasiteetti");
						yksikot.put(hakulause, kapasiteetti);
					}
				}
			}
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(doc, coll, haku, db);
		return yksikot;
	}

	public Tuotannonohjaus_cacheton() {
		super();
		this.tayta_tyopisteet();
		this.tayta_tuotantopolut();
		this.tayta_tilaussarjat();
		// TODO Auto-generated constructor stub
	}

	public void merkkaa_tilaussarja_kiireelliseksi(String tilausid) {
		List<String> tilaussarjaidt = new Vector<String>();
		Basics basics = new Basics();
		Database ovihallinta_db = null;
		Database tuotanto_db = null;
		View tilauksenovet = null;
		View tyotByTilaussarjaid = null;
		DocumentCollection dc_ovet = null;
		DocumentCollection dc_tyot = null;
		Document ovidoc = null;
		Document next_ovidoc = null;
		Document tyodoc = null;
		Document next_tyodoc = null;
		try {
			if (basics.getDatabase().getFilePath().contains("ovikehitys")) {

			}
			ovihallinta_db = basics.getSession().getDatabase("",
					"edux/ovihallinta.nsf");
			tuotanto_db = basics.getSession().getDatabase("",
					"edux/tuotanto.nsf");
			tilauksenovet = ovihallinta_db.getView("tilauksenovet");
			tyotByTilaussarjaid = tuotanto_db.getView("tyotByTilaussarjaid");
			dc_ovet = tilauksenovet.getAllDocumentsByKey(tilausid, true);
			ovidoc = dc_ovet.getFirstDocument();
			while (ovidoc != null) {
				String tilaussarjaid = ovidoc
						.getItemValueString("tilaussarjaid");
				if (!tilaussarjaidt.contains(tilaussarjaid)) {
					tilaussarjaidt.add(tilaussarjaid);
				}
				next_ovidoc = dc_ovet.getNextDocument(ovidoc);
				ovidoc.recycle();
				ovidoc = next_ovidoc;
			}
			for (String tilaussarjaid : tilaussarjaidt) {
				dc_tyot = tyotByTilaussarjaid.getAllDocumentsByKey(
						tilaussarjaid, true);
				// System.out.println("tilaussarjaid: " + tilaussarjaid);
				// System.out.println("dc_tyot: " + dc_tyot.getCount());
				tyodoc = dc_tyot.getFirstDocument();
				while (tyodoc != null) {

					tyodoc.replaceItemValue("kiireellinen", "Kyllä");
					tyodoc.save();

					next_tyodoc = dc_tyot.getNextDocument(tyodoc);
					tyodoc.recycle();
					tyodoc = next_tyodoc;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(tyodoc, next_tyodoc, ovidoc, next_ovidoc, dc_tyot,
				dc_ovet, tyotByTilaussarjaid, tilauksenovet, tuotanto_db,
				ovihallinta_db);
	}

	public List<String> bestglass_valmiit() {
		List<String> bv = new Vector<String>();
		Basics basics = new Basics();
		Database db = null;
		View view = null;
		View view2 = null;
		ViewEntryCollection vec = null;
		ViewEntry ve = null;
		ViewEntry next_ve = null;
		Document doc = null;
		try {
			Calendar eilen = Calendar.getInstance();
			eilen.add(Calendar.DATE, -1);
			eilen.set(Calendar.HOUR_OF_DAY, 23);
			eilen.set(Calendar.MINUTE, 59);
			eilen.set(Calendar.SECOND, 59);
			db = basics.getSession().getDatabase("", "tuotannon_ohjaus.nsf");
			view = db.getView("lasitilauksetbestglass");
			view2 = db.getView("lasitilauksetbestglass2");

			vec = view.getAllEntries();
			ve = vec.getFirstEntry();
			while (ve != null) {
				if (ve.isDocument()) {
					doc = ve.getDocument();
					String tilaussarjaid = doc
							.getItemValueString("tilaussarjaid");
					Date created = doc.getCreated().toJavaDate();
					if (created != null) {
						Calendar cal = Calendar.getInstance();
						cal.setTime(created);
						if (cal.after(eilen)) {
							Tilaussarja ts = this
									.getTilaussarjatByTilaussarjaid().get(
											tilaussarjaid);
							if (ts != null) {
								bv.add(ts.getNimi() + "|" + tilaussarjaid);
							}
						}
					}
				}
				next_ve = vec.getNextEntry(ve);
				ve.recycle();
				ve = next_ve;
			}

			vec = view2.getAllEntries();
			ve = vec.getFirstEntry();
			while (ve != null) {
				if (ve.isDocument()) {
					doc = ve.getDocument();
					String tilaussarjaid = doc
							.getItemValueString("tilaussarjaid");
					Date created = doc.getCreated().toJavaDate();
					if (created != null) {
						Calendar cal = Calendar.getInstance();
						cal.setTime(created);
						if (cal.after(eilen)) {
							Tilaussarja ts = this
									.getTilaussarjatByTilaussarjaid().get(
											tilaussarjaid);
							if (ts != null) {
								bv.add(ts.getNimi() + "|" + tilaussarjaid);
							}
						}
					}
				}
				next_ve = vec.getNextEntry(ve);
				ve.recycle();
				ve = next_ve;
			}
			Collections.sort(bv);
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(ve, next_ve, vec, view, view2, db);
		return bv;
	}

	public static void paivita_aihiomaara(String tyopisteid, double maara) {
		Basics basics = new Basics();
		Database db = null;
		View TyopisteetByTyopisteid = null;
		Document doc = null;
		try {
			if (!basics.getDatabase().getFilePath().contains("template")) {
				db = basics.getSession().getDatabase("",
						"paivittaisraportointi.nsf");
				TyopisteetByTyopisteid = db.getView("TyopisteetByTyopisteid");
				doc = TyopisteetByTyopisteid.getDocumentByKey(tyopisteid, true);
				if (doc != null) {
					doc.replaceItemValue("aihiotilanne", maara);
					doc.save();
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, TyopisteetByTyopisteid, db);
	}

	private static void kuittaa_oven_kaikki_reklamaatiot(Database db,
			List<String> oviidt) {
		// System.out.println("kuittaa_oven_kaikki_reklamaatiot");
		Basics perus = new Basics();
		Document kuittausdoc = null;
		View view = null;
		DocumentCollection dc = null;
		Document next_doc = null;
		try {
			Session session = perus.getSession();
			db = perus.getDatabase();
			view = db.getView("ReklamaatiotbyOviID");
			for (String oviid : oviidt) {
				// System.out.println("oviid: " + oviid);
				dc = view.getAllDocumentsByKey(oviid, true);
				// System.out.println("dc: " + dc.getCount());
				kuittausdoc = dc.getFirstDocument();
				while (kuittausdoc != null) {
					kuittausdoc.replaceItemValue("Tila", "Valmis");
					kuittausdoc.replaceItemValue("ValmisPvm", session
							.createDateTime(new Date()));
					kuittausdoc.save(false, false);

					next_doc = dc.getNextDocument(kuittausdoc);
					kuittausdoc.recycle();
					kuittausdoc = next_doc;
				}
			}

		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(kuittausdoc, next_doc, dc, view);
	}

	public void tallenna_kuittaus_lokiin_reklamaatio(Reklamaatio rek) {
		this.tallenna_kuittaus_lokiin_reklamaatio(rek,true);
	}

	public void tallenna_kuittaus_lokiin_reklamaatio2(Solutyo st, String kpl, String reklamaatioid) {
		Reklamaatio rek = new Reklamaatio();
		try{
			rek.setOviid(st.getOviid());
			rek.setKpl(Double.parseDouble(kpl));
			rek.setPalautusvaiheid(st.getTuotantostepid());
			rek.setReklamaatioid(reklamaatioid);
//			Tuotantopolku tp = this.getTuotantopolut().get(st.getTuotantopolkuid());
//			if(tp != null){
//				for(Tuotantostep ts: tp.getStepit().values()){
//					rek.setPalautusvaiheid(ts.getId());
//				}
//			}
//			System.out.println(rek.getOviid() + " - " + rek.getKpl() + " - " + rek.getPalautusvaiheid());
			this.tallenna_kuittaus_lokiin_reklamaatio(rek,false);
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}

	private void tallenna_kuittaus_lokiin_reklamaatio(Reklamaatio rek, boolean valmiskuittaus) {
		// System.out.println("tallenna_kuittaus_lokiin_reklamaatio");
		Vector<String> loki;
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");
		SimpleDateFormat sdf2 = new SimpleDateFormat("dd.MM.yyyy");
		Database db = null;
		Document lokidoc = null;
		Document ovidoc = null;
		Document tilausdoc = null;
		View view = null;
		Calendar month_ago = Calendar.getInstance();
		month_ago.add(Calendar.MONTH, -1);
		Database pronet_db = null;
		View ovihaku = null;
		View tilauksetbyTilausID = null;
		try {
			String tyopisteid = null;
			for (Tuotantopolku tp : this.getTuotantopolut().values()) {
				for (Tuotantostep ts : tp.getStepit().values()) {
					if (ts.getId().equals(rek.getPalautusvaiheid())) {
						tyopisteid = ts.getTyopisteid();
					}
				}
			}
			// System.out.println("tyopisteid: " + tyopisteid);
			if (tyopisteid != null) {
				String haku = sdf2.format(Calendar.getInstance().getTime())
						+ "-" + tyopisteid;
				Basics basics = new Basics();
				Session session = basics.getSession();
				if (!basics.getDatabase().getFileName().contains("template")) {
					pronet_db = session.getDatabase("", "edux/ovihallinta.nsf");
					ovihaku = pronet_db.getView("(ovetbyOviID)");
					ovihaku.setAutoUpdate(false);
					tilauksetbyTilausID = pronet_db
							.getView("tilauksetbyTilausID");
					tilauksetbyTilausID.setAutoUpdate(false);
					db = session.getDatabase("", "paivittaisraportointi.nsf");
					view = db.getView("lokit_reklamaatio");
					lokidoc = view.getDocumentByKey(haku);
					String oviid = rek.getOviid();
					ovidoc = ovihaku.getDocumentByKey(oviid, true);
					if (ovidoc != null) {
						String tilausnumero = "";
						String merkki = "-";
						String tilaussarjaid = ovidoc
								.getItemValueString("tilaussarjaid");
						String tilausid = ovidoc.getItemValueString("tilausid");
						int nro = ovidoc.getItemValueInteger("nro");
						String ovinumero = Integer.toString(nro);
						if(ovinumero.length() < 2){
							ovinumero = "0" + ovinumero;
						}
						tilausdoc = tilauksetbyTilausID.getDocumentByKey(
								tilausid, true);
						if (tilausdoc != null) {
							merkki = tilausdoc.getItemValueString("merkki");
							tilausnumero = tilausdoc.getItemValueString("tilausnumero");
							String ovitunniste = tilausnumero + "/" + ovinumero;
							if (lokidoc == null) {
								lokidoc = db.createDocument();
								lokidoc.replaceItemValue("form",
										"loki_reklamaatio");
								lokidoc.replaceItemValue("pvm", session
										.createDateTime(Calendar.getInstance()
												.getTime()));
								lokidoc.replaceItemValue("tyopisteid",
										tyopisteid);
								lokidoc.replaceItemValue("haku", sdf2
										.format(Calendar.getInstance()
												.getTime())
										+ "-" + tyopisteid);
								lokidoc.computeWithForm(false, false);
								lokidoc.save();
							}
							loki = lokidoc.getItemValue("loki");
							String muutos = Integer
									.toString((int) rek.getKpl());
							String valmiina_txt = Integer.toString((int) rek
									.getKpl());
							String kone = "-";
							if(!valmiskuittaus){
								kone = "@";
							}
							loki = Tuotannonohjaus
									.tarkista_multivaluefieldin_tietojen_haku(
											lokidoc, loki, "loki");

							loki.add(rek.getOviid()
									+ "|"
									+ ovitunniste
									+ "|"
									+ tilaussarjaid
									+ "|"
									+ merkki
									+ "|"
									+ valmiina_txt
									+ "|"
									+ muutos
									+ "|"
									+ kone
									+ "|"
									+ sdf.format(Calendar.getInstance()
											.getTime())
									+ "|"
									+ rek.getReklamaatioid()
							);

							lokidoc.replaceItemValue("loki", loki);
							lokidoc.save();
						}
					}
				}

			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(tilausdoc, ovidoc, lokidoc, view, ovihaku,
				tilauksetbyTilausID, db, pronet_db);
	}

	public HashMap<String, Integer> hae_rasti() {
		HashMap<String, Integer> rasti = new HashMap<String, Integer>();
		Basics basics = new Basics();
		Database db = null;
		View view = null;
		ViewEntryCollection vec = null;
		ViewEntry ve = null;
		ViewEntry next_ve = null;
		Document doc = null;
		try {
			db = basics.getSession().getDatabase("",
					"paivittaisraportointi.nsf");
			view = db.getView("rastituotannossa");
			vec = view.getAllEntries();
			ve = vec.getFirstEntry();
			while (ve != null) {
				if (ve.isDocument()) {
					doc = ve.getDocument();
					String ovityyppi = doc.getItemValueString("ovityyppi");
					int summa = doc.getItemValueInteger("rasti");
					rasti.put(ovityyppi, summa);
				}
				next_ve = vec.getNextEntry(ve);
				ve.recycle();
				ve = next_ve;
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(doc, ve, next_ve, vec, view, db);
		return rasti;
	}

	public static Comparator<Lokirivi> lokivertailu2 = new Comparator<Lokirivi>() {
		public int compare(Lokirivi t1, Lokirivi t2) {
			int tulos = 0;
			try {
				Calendar c1 = Calendar.getInstance();
				c1.setTime(t1.getAika());
				Calendar c2 = Calendar.getInstance();
				c2.setTime(t2.getAika());

				if (t1.getRivi() > t2.getRivi()) {
					tulos = 1;
				}
				if (t1.getRivi() < t2.getRivi()) {
					tulos = -1;
				}

				if (tulos == 0) {
					if ("ovi".equals(t1.getTyyppi())
							&& "kynnys".equals(t2.getTyyppi())) {
						tulos = -1;
					}
					if ("ovi".equals(t1.getTyyppi())
							&& "karmi".equals(t2.getTyyppi())) {
						tulos = -1;
					}
					if ("karmi".equals(t1.getTyyppi())
							&& "kynnys".equals(t2.getTyyppi())) {
						tulos = -1;
					}
					if ("ovi".equals(t2.getTyyppi())
							&& "kynnys".equals(t1.getTyyppi())) {
						tulos = 1;
					}
					if ("ovi".equals(t2.getTyyppi())
							&& "karmi".equals(t1.getTyyppi())) {
						tulos = 1;
					}
					if ("karmi".equals(t2.getTyyppi())
							&& "kynnys".equals(t1.getTyyppi())) {
						tulos = 1;
					}
				}

				if (tulos == 0) {
					if (c1.after(c2)) {
						tulos = -1;
					}
					if (c2.after(c1)) {
						tulos = 1;
					}
				}

			} catch (Exception e) {
				e.printStackTrace();
			}
			return tulos;
		}
	};

	public List<Lokirivi> hae_oven_lokihistoria2(String tilausnumero) {
		if (tilausnumero == null || "".equals(tilausnumero)) {
			return new Vector<Lokirivi>();
		}
		// viivakoodi = "241353";
		List<Lokirivi> historia = new Vector<Lokirivi>();
		Solutyo st = null;
		Basics p = new Basics();
		Session session = p.getSession();
		Database aikatauludb = null;
		View view1 = null;
		Document ovidoc = null;
		View view2 = null;
		Database db = null;
		Document tyodoc = null;
		Document tilausdoc = null;
		View view3 = null;
		DocumentCollection dc = null;
		Document ovidoc_next = null;
		// System.out.println("hae_oven_lokihistoria");
		try {

			// String tp = "TYÖPISTETTÄ EI LÖYTYNYT: ";
			// if (tyopisteid != null) {
			// Tyopiste tyopiste = this.getTyopisteet().get(tyopisteid);
			// if (tyopiste != null) {
			// tp = tyopiste.getNimi() + ": ";
			// }
			// }

			aikatauludb = session.getDatabase("", "Edux/ovihallinta.nsf");
			view1 = aikatauludb.getView("tilauksenovet");
			view1.setAutoUpdate(false);
			// Database tuotantodb = p.getDatabase();
			// Database tuotantodb = session.getDatabase("",
			// "edux/tuotanto.nsf");
			// if (tuotanto) {
			// db = new Basics().getDatabase();
			// } else {
			db = new Basics().getSession().getDatabase("", "edux/tuotanto.nsf");
			// }

			view2 = db.getView("TyotbyOviID");
			view2.refresh();
			view3 = aikatauludb.getView("(tilausByTilausnumero)");
			view3.setAutoUpdate(false);
			tilausdoc = view3.getDocumentByKey(tilausnumero, true);
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm");
			// System.out.println("ovidoc: " + ovidoc);
			if (tilausdoc != null) {
				String tilausid = tilausdoc.getItemValueString("tilausid");
				dc = view1.getAllDocumentsByKey(tilausid, true);
				ovidoc = dc.getFirstDocument();
				while (ovidoc != null) {

					// tilausdoc = view3.getDocumentByKey(tilausid, true);
					for (String tyyppi : Arrays
							.asList("ovi", "karmi", "kynnys")) {
						String tyyppi2 = tyyppi;
						if ("ovi".equals(tyyppi)) {
							tyyppi2 = "";
						}
						String oviid = ovidoc.getItemValueString("oviid");
						int nro = ovidoc.getItemValueInteger("nro");
						String hakusana = oviid + tyyppi2;
						tyodoc = view2.getDocumentByKey(hakusana, true);
						// System.out.println("tyodoc: " + tyodoc);
						if (tyodoc != null) {
							String tuotantopolkuid = tyodoc
									.getItemValueString("tuotantopolkuid");
							Tuotantopolku tp = this.getTuotantopolut().get(
									tuotantopolkuid);
							// System.out.println("tp: " + tp);
							if (tp != null) {
								for (Tuotantostep ts : tp.getStepit().values()) {
									// System.out.println("ts: " + ts);
									String tyopisteid = ts.getTyopisteid();
									st = Tuotannonohjaus_cacheton
											.hae_tyo_viivakoodilla2(this
													.getTuotantopolut(),
													ovidoc, tyodoc, tyopisteid);
									// System.out.println("st: " + st);
									if (st != null) {
										if (st.getKuitattu() != null) {
											Lokirivi lr = new Lokirivi();
											lr.setAika(st.getKuitattu());
											lr.setOvitunniste(Integer
													.toString(nro));
											lr.setRivi(nro);
											lr.setAika_string(sdf.format(st
													.getKuitattu()));
											lr.setStep(ts.getOtsikko());
											lr.setTyyppi(tyyppi);
											
											historia.add(lr);
										}
									}
								}
							}
						}
					}

					ovidoc_next = dc.getNextDocument(ovidoc);
					ovidoc.recycle();
					ovidoc = ovidoc_next;
				}

			}
			Collections.sort(historia, lokivertailu2);

		} catch (Exception e) {
			e.printStackTrace();
		}
		// System.out.println("historia: " + historia.size());
		Basics.incinerate(ovidoc, ovidoc_next, dc, tyodoc, tilausdoc, view1,
				view2, view3, aikatauludb, db);
		return historia;
	}

	public List<Lokirivi> hae_oven_lokihistoria(String viivakoodi) {
		if (viivakoodi == null || "".equals(viivakoodi)) {
			return new Vector<Lokirivi>();
		}
		// viivakoodi = "241353";
		List<Lokirivi> historia = new Vector<Lokirivi>();
		Solutyo st = null;
		Basics p = new Basics();
		Session session = p.getSession();
		Database aikatauludb = null;
		View view1 = null;
		Document ovidoc = null;
		View view2 = null;
		Database db = null;
		Document tyodoc = null;
		Document tilausdoc = null;
		View view3 = null;
		// System.out.println("hae_oven_lokihistoria");
		try {

			// String tp = "TYÖPISTETTÄ EI LÖYTYNYT: ";
			// if (tyopisteid != null) {
			// Tyopiste tyopiste = this.getTyopisteet().get(tyopisteid);
			// if (tyopiste != null) {
			// tp = tyopiste.getNimi() + ": ";
			// }
			// }

			aikatauludb = session.getDatabase("", "Edux/ovihallinta.nsf");
			view1 = aikatauludb.getView("ovetbyViivakoodi");
			view1.setAutoUpdate(false);
			// Database tuotantodb = p.getDatabase();
			// Database tuotantodb = session.getDatabase("",
			// "edux/tuotanto.nsf");
			// if (tuotanto) {
			// db = new Basics().getDatabase();
			// } else {
			db = new Basics().getSession().getDatabase("", "edux/tuotanto.nsf");
			// }

			view2 = db.getView("TyotbyOviID");
			view2.refresh();
			view3 = aikatauludb.getView("tilauksetbyTilausID");
			view3.setAutoUpdate(false);
			ovidoc = view1.getDocumentByKey(viivakoodi, true);
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm");
			// System.out.println("ovidoc: " + ovidoc);
			if (ovidoc != null) {
				String tilausid = ovidoc.getItemValueString("tilausid");
				tilausdoc = view3.getDocumentByKey(tilausid, true);
				for (String tyyppi : Arrays.asList("ovi", "karmi", "kynnys")) {
					String tyyppi2 = tyyppi;
					if ("ovi".equals(tyyppi)) {
						tyyppi2 = "";
					}
					String oviid = ovidoc.getItemValueString("oviid");
					int nro = ovidoc.getItemValueInteger("nro");
					String hakusana = oviid + tyyppi2;
					tyodoc = view2.getDocumentByKey(hakusana, true);
					// System.out.println("tyodoc: " + tyodoc);
					if (tyodoc != null) {
						String tuotantopolkuid = tyodoc
								.getItemValueString("tuotantopolkuid");
						Tuotantopolku tp = this.getTuotantopolut().get(
								tuotantopolkuid);
						// System.out.println("tp: " + tp);
						if (tp != null) {
							for (Tuotantostep ts : tp.getStepit().values()) {
								// System.out.println("ts: " + ts);
								String tyopisteid = ts.getTyopisteid();
								st = Tuotannonohjaus_cacheton
										.hae_tyo_viivakoodilla2(tuotantopolut,
												ovidoc, tyodoc, tyopisteid);
								// System.out.println("st: " + st);
								if (st != null) {
									if (st.getKuitattu() != null) {
										Lokirivi lr = new Lokirivi();
										lr.setAika_string(sdf.format(st
												.getKuitattu()));
										lr.setAika(st.getKuitattu());
										lr.setRivi(nro);
										lr
												.setOvitunniste(Integer
														.toString(nro));
										lr.setStep(ts.getOtsikko());
										lr.setTyyppi(tyyppi);
										historia.add(lr);
									}
								}
							}
						}
					}
				}
			}
			Collections.sort(historia, lokivertailu2);

		} catch (Exception e) {
			e.printStackTrace();
		}
		// System.out.println("historia: " + historia.size());
		Basics.incinerate(ovidoc, tyodoc, tilausdoc, view1, view2, view3,
				aikatauludb, db);
		return historia;
	}
	
	
	private static void tarkista_ja_kuittaa_viennin_ovi(
	        Database db, Database ovihallintadb, String oviid) {
	    View tyotview = null;
	    View tilausview = null;
	    View ovetview = null;
	    Document tyodoc = null;
	    Document tilaushakudoc = null;
	    DocumentCollection dc = null;
	    Document ovidoc = null;
	    try {
	        // Haetaan työdokumentti ja tarkistetaan onko viennin ovi
	        tyotview = db.getView("TyotbyOviID");
	        tyotview.setAutoUpdate(false);
	        tyodoc = tyotview.getDocumentByKey(oviid, true);
	        if (tyodoc == null) return;
	        
	        String tuotantopolkuid = tyodoc.getItemValueString("tuotantopolkuid");
	        // Jos ei ole viennin ovien tuotantopolku, ei tehdä mitään
	        if (!"58810D9833189272C2258611003F171D".equals(tuotantopolkuid)) return;
	        
	        String tilausid = tyodoc.getItemValueString("tilausid");
	        
	        // Haetaan tilauksen perustiedot
	        tilausview = ovihallintadb.getView("tilauksetbyTilausID");
	        tilausview.setAutoUpdate(false);
	       
	        tilaushakudoc = tilausview.getDocumentByKey(tilausid, true);
	        if (tilaushakudoc == null) return;
	        
	        String tilausnumero = tilaushakudoc.getItemValueString("tilausnumero");
	        String merkki = tilaushakudoc.getItemValueString("merkki");
	        String tilausUNID = tilaushakudoc.getUniversalID();
	        
	        // Käydään läpi kaikki tilauksen ovet ja tarkistetaan
	        // onko jokainen viennin ovi kuitattu kokoonpanossa
	        ovetview = ovihallintadb.getView("tilauksenovet");
	        ovetview.setAutoUpdate(false);
	        dc = ovetview.getAllDocumentsByKey(tilausid, true);
	        ovidoc = dc.getFirstDocument();
	        
	        boolean kaikki_valmiina = true;
	        Document next_ovidoc = null;
	        while (ovidoc != null) {
	            String oviluokka = ovidoc.getItemValueString("oviluokka");
	            if ("Viennin ovet".equals(oviluokka)) {
	                String tarkistettava_oviid = ovidoc.getItemValueString("oviid");
	                Document tarkistettava_tyodoc = tyotview
	                        .getDocumentByKey(tarkistettava_oviid, true);
	                if (tarkistettava_tyodoc != null) {
	                    // Tarkistetaan löytyykö kokoonpano-stepin kuittaus
	                    // C18A2D907D94C38DC22586110040E61B on viennin ovien
	                    // kokoonpano-stepin TuotantoStepID
	                    Vector<String> kuittaukset = tarkistettava_tyodoc
	                            .getItemValue("kuittaukset");
	                    boolean kokoonpano_kuitattu = false;
	                    for (String kuittaus : kuittaukset) {
	                        if (kuittaus.contains("C18A2D907D94C38DC22586110040E61B")) {
	                            kokoonpano_kuitattu = true;
	                            break;
	                        }
	                    }
	                    if (!kokoonpano_kuitattu) {
	                        kaikki_valmiina = false;
	                    }
	                    tarkistettava_tyodoc.recycle();
	                } else {
	                    kaikki_valmiina = false;
	                }
	            }
	            next_ovidoc = dc.getNextDocument(ovidoc);
	            ovidoc.recycle();
	            ovidoc = next_ovidoc;
	        }
	        
	        // Jos kaikki viennin ovet valmiina, luodaan tilauskuittaus
	        if (kaikki_valmiina) {
	            Document kuittausdoc = db.createDocument();
	            kuittausdoc.replaceItemValue("form", "tilauskuittaus");
	            kuittausdoc.replaceItemValue("tilausid", tilausid);
	            kuittausdoc.replaceItemValue("merkki", merkki);
	            kuittausdoc.replaceItemValue("tilausnumero", tilausnumero);
	            kuittausdoc.replaceItemValue("tilausUNID", tilausUNID);
	            kuittausdoc.replaceItemValue("on_paivitetty_pronettiin", "Ei");
	            kuittausdoc.computeWithForm(false, false);
	            kuittausdoc.save();
	            kuittausdoc.recycle();
	            
	            // Merkitään tilaus toimitetuksi ovihallinta.nsf:ssä
	            Document tilausdoc2 = tilausview.getDocumentByKey(tilausid, true);
	            if (tilausdoc2 != null) {
	                lotus.domino.DateTime nyt = new Basics().getSession()
	                        .createDateTime(Calendar.getInstance().getTime());
	                tilausdoc2.replaceItemValue("tila", "Toimitettu");
	                tilausdoc2.replaceItemValue("toimitettupvm", nyt);
	                tilausdoc2.replaceItemValue("valmispvm", nyt);
	                tilausdoc2.save();
	                tilausdoc2.recycle();
	            }
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	    Basics.incinerate(tyodoc, tilaushakudoc, ovidoc,
	            dc, tyotview, tilausview, ovetview);
	}

	// public void toimitusvarmuusprosenttiloop(){
	// Calendar cal = Calendar.getInstance();
	// cal.set(Calendar.YEAR, 2023);
	// cal.set(Calendar.WEEK_OF_YEAR, 1);
	// for(int i = 0; i < 5; ++i){
	// cal.add(Calendar.DATE, 7);
	// int vuosi = cal.get(Calendar.YEAR);
	// int viikko = cal.get(Calendar.WEEK_OF_YEAR);
	// this.toimitusvarmuusprosentti(vuosi, viikko);
	// }
	// }

//	public void toimitusvarmuusprosentti() {
//
//		// System.out.println("haku: " +haku);
//		Database ovihallinta_db = null;
//		Database tuotanto_db = null;
//		View view1 = null;
//		DocumentCollection dc = null;
//		Document doc = null;
//		Document next_doc = null;
//		View view2 = null;
//		DocumentCollection dc2 = null;
//		Document doc2 = null;
//		Document next_doc2 = null;
//		View view3 = null;
//		DocumentCollection dc3 = null;
//		Document doc3 = null;
//		Document next_doc3 = null;
//		Basics basics = new Basics();
//		Document timedoc = null;
//		Document tvdoc = null;
//		Database db2 = null;
//		View view4 = null;
//		View view5 = null;
//		try {
//			boolean update = false;
//
//			db2 = basics.getSession().getDatabase("", "paivittaisraportointi.nsf");
//			ovihallinta_db = basics.getSession().getDatabase("",
//					"edux/ovihallinta.nsf");
//			tuotanto_db = basics.getSession().getDatabase("",
//					"edux/tuotanto.nsf");
//			view1 = ovihallinta_db.getView("(tilausByToimitusvuosi)");
//			view2 = ovihallinta_db.getView("tilauksenovet");
//			view3 = tuotanto_db.getView("lavasijoitusbyoviid");
//			view4 = db2.getView("toimitusvarmuus3");
//			view5 = db2.getView("toimitusvarmuus2");
//
//			Calendar yesterday = Calendar.getInstance();
//			yesterday.add(Calendar.HOUR_OF_DAY, -24);
//			
//			// Calendar cal = Calendar.getInstance();
//			// cal.set(Calendar.YEAR, 2023);
//			// cal.set(Calendar.WEEK_OF_YEAR, 1);
//
//			timedoc = view4.getFirstDocument();
//			if(timedoc != null){
//				Calendar lm = Calendar.getInstance();
//				lm.setTime(timedoc.getLastModified().toJavaDate());
//				if(lm.before(yesterday)){
//					update = true;
//				}
//			}
//			
//			if(update){
//				for (int i = 0; i < 5; ++i) {
//					Calendar cal = Calendar.getInstance();
//					cal.add(Calendar.WEEK_OF_YEAR, -1 * i);
//					int viikko = cal.get(Calendar.WEEK_OF_YEAR);
//					int vuosi = cal.get(Calendar.YEAR);
//	
//
//					String toimitusvuosi = Integer.toString(vuosi);
//					String toimitusviikko = Integer.toString(viikko);
//					if(toimitusviikko.length() < 2){
//						toimitusviikko = "0" + toimitusviikko;
//					}
//	  
//					String haku = toimitusvuosi + "/" + toimitusviikko;
//					String haku2 = Integer.toString(vuosi) + "/" + Integer.toString(vuosi);
//					
////					String haku = Integer.toString((int) vuosi) + "/"
////							+ Integer.toString((int) viikko);
//					double ovia_yhteensa = 0;
//					double ovia_toimitettu = 0;
//					double tilaus_myohassa_mutta_lavoitettu_ajoissa = 0;
//					SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
//					Calendar deadline = Calendar.getInstance();
//					deadline.set(Calendar.YEAR, (int) vuosi);
//					deadline.set(Calendar.WEEK_OF_YEAR, (int) viikko);
//					deadline.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
//					deadline.set(Calendar.HOUR_OF_DAY, 23);
//					deadline.set(Calendar.MINUTE, 59);
//					deadline.set(Calendar.SECOND, 59);
//	
//					// System.out.println("deadline: " +
//					// sdf.format(deadline.getTime()));
//					dc = view1.getAllDocumentsByKey(haku2, true);
//					doc = dc.getFirstDocument();
//					while (doc != null) {
//						String tila = doc.getItemValueString("tila");
//						String tilausid = doc.getItemValueString("tilausid");
//						Calendar toimitettu_cal = Tuotannonohjaus_cacheton
//								.KenttatoCalendar(doc, "toimitettupvm");
//						boolean toimitettu_ajoissa = false;
//						if (toimitettu_cal != null) {
//							if (toimitettu_cal.before(deadline)) {
//	
//								toimitettu_ajoissa = true;
//							}
//							// System.out.println("tila: " + tila + ": " +
//							// sdf.format(cal.getTime()) + " - " +
//							// toimitettu_ajoissa);
//						}
//						dc2 = view2.getAllDocumentsByKey(tilausid, true);
//						doc2 = dc2.getFirstDocument();
//						while (doc2 != null) {
//							int kpl = doc2.getItemValueInteger("kpl");
//							ovia_yhteensa = ovia_yhteensa + kpl;
//							String oviid = doc2.getItemValueString("oviid");
//	
//							// Jos tilauksen toimitettu pvm kyseisellä viikolla
//							// niin merkataan kaikki ovet ajoissa toimitetuksi
//							if (toimitettu_ajoissa) {
//								ovia_toimitettu = ovia_toimitettu + kpl;
//							}
//							// Jos tilaus ei toimitettu ajoissa niin tarkistetaan
//							// jokaisen oven lavoitustilanne
//							else {
//								dc3 = view3.getAllDocumentsByKey(oviid, true);
//								doc3 = dc3.getFirstDocument();
//								while (doc3 != null) {
//									int lavasijoitus_kpl = doc3
//											.getItemValueInteger("kpl");
//									Calendar lavasijoitus_luotu = Calendar
//											.getInstance();
//									lavasijoitus_luotu.setTime(doc3.getCreated()
//											.toJavaDate());
//									if (lavasijoitus_luotu.before(deadline)) {
//										ovia_toimitettu = ovia_toimitettu
//												+ lavasijoitus_kpl;
//										tilaus_myohassa_mutta_lavoitettu_ajoissa += 1;
//									}
//									next_doc3 = dc3.getNextDocument(doc3);
//									doc3.recycle();
//									doc3 = next_doc3;
//								}
//							}
//							next_doc2 = dc2.getNextDocument(doc2);
//							doc2.recycle();
//							doc2 = next_doc2;
//						}
//						next_doc = dc.getNextDocument(doc);
//						doc.recycle();
//						doc = next_doc;
//						// break;
//					}
//
//					double prosentti = 100*ovia_toimitettu/ovia_yhteensa;
//					
//					tvdoc = view5.getDocumentByKey(haku,true);
//					if(tvdoc == null){
//						tvdoc = db2.createDocument();
//						tvdoc.replaceItemValue("form", "toimitusvarmuus");
//						tvdoc.computeWithForm(false, false);
//					}
//					tvdoc.replaceItemValue("ajoissa", ovia_toimitettu);
//					tvdoc.replaceItemValue("kokonaismaara", ovia_yhteensa);
//					tvdoc.replaceItemValue("toimitusvarmuusprosentti", prosentti);
//					tvdoc.replaceItemValue("toimitusviikko", toimitusviikko);
//					tvdoc.replaceItemValue("toimitusvuosi", toimitusvuosi);
//					tvdoc.save();
//				}
//			}
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//		// double prosentti = 100*ovia_toimitettu/ovia_yhteensa;
//		// System.out.println(tilaus_myohassa_mutta_lavoitettu_ajoissa + " - " +
//		// ovia_toimitettu + " - " + ovia_yhteensa);
//		// System.out.println("prosentti: " + prosentti);
//		Basics.incinerate(tvdoc,timedoc,view4,doc, next_doc, dc, view1, doc2, next_doc2, dc2,
//				view2, doc3, next_doc3, dc3, view3, ovihallinta_db,db2,view5);
//
//	}
}