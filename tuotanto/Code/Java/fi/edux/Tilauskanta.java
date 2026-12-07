package fi.edux;

import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;
import java.util.Vector;
import java.util.Calendar;
import java.util.concurrent.TimeUnit;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.NotesException;
import lotus.domino.Session;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;

public class Tilauskanta implements Serializable {
	private static final long serialVersionUID = 1L;

	private HashMap<String, Tuotantopolku> tuotantopolut;
	private HashMap<String, List<Tilaussisalto>> ovetbytilaussarjaid;
	private HashMap<String, Tilaussarja> tilaussarjatByTilaussarjaid;
	private HashMap<String, Tyopiste> tyopisteet;
	boolean production = false;

	// private List<String> viikot_joilla_tilausvahvistuksia;

	public boolean viikolla_tilausvahvistuksia(
			HashMap<String, Tilaussarja_wrapper> data, String viikko) {
		HashMap<String, Tilaussarja_wrapper> suodatetut = this.suodata_ovet2(
				data, viikko, "Kaikki");
		for (Tilaussarja_wrapper tsw : suodatetut.values()) {

			Tilaussarja ts = this.getTilaussarjatByTilaussarjaid().get(
					tsw.getTilaussarjaid());
			if (ts != null) {
				for (String tila : ts.getTilat()) {
					if (tila.contains("Tilausvahvistus")) {
						return true;
					}
					// if (tila.contains("Ennen")) {
					// return true;
					// }
				}
			}
		}
		return false;
		// return this.getViikot_joilla_tilausvahvistuksia().contains(viikko);
	}

	public List<String> hae_tilaussisalto(Tilaussarja_wrapper tsw) {
		List<String> tilaussisalto = new Vector<String>();
		if (tsw.getTilaussarjaid() != null) {
			List<Tilaussisalto> sarjan_sisalto = this.getOvetbytilaussarjaid()
					.get(tsw.getTilaussarjaid());
			for (Tilaussisalto ts : sarjan_sisalto) {
				tilaussisalto.add(ts.getTilausnumero() + "/" + ts.getNro());
			}
		}
		Collections.sort(tilaussisalto);
		return tilaussisalto;
	}

	// public List<String> getViikot_joilla_tilausvahvistuksia() {
	// if (viikot_joilla_tilausvahvistuksia == null) {
	// viikot_joilla_tilausvahvistuksia = new Vector<String>();
	// }
	// return viikot_joilla_tilausvahvistuksia;
	// }
	//
	// public void setViikot_joilla_tilausvahvistuksia(
	// List<String> viikot_joilla_tilausvahvistuksia) {
	// this.viikot_joilla_tilausvahvistuksia = viikot_joilla_tilausvahvistuksia;
	// }

	public HashMap<String, Tyopiste> getTyopisteet() {
		if (tyopisteet == null) {
			tyopisteet = new HashMap<String, Tyopiste>();
		}
		return tyopisteet;
	}

	public void setTyopisteet(HashMap<String, Tyopiste> tyopisteet) {
		this.tyopisteet = tyopisteet;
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

	public HashMap<String, List<Tilaussisalto>> getOvetbytilaussarjaid() {
		if (ovetbytilaussarjaid == null) {
			ovetbytilaussarjaid = new HashMap<String, List<Tilaussisalto>>();
		}
		return ovetbytilaussarjaid;
	}

	public void setOvetbytilaussarjaid(
			HashMap<String, List<Tilaussisalto>> ovetbytilaussarjaid) {
		this.ovetbytilaussarjaid = ovetbytilaussarjaid;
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

	public double merkkaa_toivottu_tuotantoviikko(Tilaussarja_wrapper tsw) {
		Database db = null;
		Document doc = null;
		View view = null;
		Calendar month_ago = Calendar.getInstance();
		double daysDiff = 0;
		month_ago.add(Calendar.MONTH, -1);
		try {
			db = new Basics().getSession().getDatabase("",
					"tuotannon_ohjaus.nsf");
			view = db.getView("TilaussarjatByTilaussarjaID");
			doc = view.getDocumentByKey(tsw.getTilaussarjaid(), true);
			Calendar vanha_tuotantopvm = Calendar.getInstance();
			Calendar uusi_tuotantopvm = Calendar.getInstance();
			vanha_tuotantopvm.set(Calendar.YEAR, Integer.parseInt(tsw
					.getTuotantovuosi()));
			vanha_tuotantopvm.set(Calendar.WEEK_OF_YEAR, Integer.parseInt(tsw
					.getTuotantoviikko()));
			vanha_tuotantopvm.set(Calendar.HOUR_OF_DAY, 12);
			vanha_tuotantopvm.set(Calendar.MINUTE, 0);
			vanha_tuotantopvm.set(Calendar.SECOND, 0);
			vanha_tuotantopvm.set(Calendar.MILLISECOND, 0);
			if (doc != null) {
				String viikko = tsw.getTuotantoviikkovalinta().substring(0,
						tsw.getTuotantoviikkovalinta().indexOf("/"));
				String vuosi = tsw.getTuotantoviikkovalinta().substring(
						tsw.getTuotantoviikkovalinta().indexOf("/") + 1,
						tsw.getTuotantoviikkovalinta().length());
				uusi_tuotantopvm.set(Calendar.YEAR, Integer.parseInt(vuosi));
				uusi_tuotantopvm.set(Calendar.WEEK_OF_YEAR, Integer
						.parseInt(viikko));
				uusi_tuotantopvm.set(Calendar.HOUR_OF_DAY, 12);
				uusi_tuotantopvm.set(Calendar.MINUTE, 0);
				uusi_tuotantopvm.set(Calendar.SECOND, 0);
				uusi_tuotantopvm.set(Calendar.MILLISECOND, 0);
				long dateBeforeInMs = vanha_tuotantopvm.getTime().getTime();
				long dateAfterInMs = uusi_tuotantopvm.getTime().getTime();
				long timeDiff = dateAfterInMs - dateBeforeInMs;
				daysDiff = TimeUnit.DAYS.convert(timeDiff,
						TimeUnit.MILLISECONDS);

				doc.replaceItemValue("lukittu_tuotantoviikko", viikko);
				doc.replaceItemValue("lukittu_tuotantovuosi", vuosi);
				doc.save();

				tsw.setTuotantovuosi(vuosi);
				tsw.setTuotantoviikko(viikko);
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(doc, view, db);
		return daysDiff;
	}

	public boolean materaalit_tilattu(Tilaussarja_wrapper tsw) {
		Tilaussarja ts = this.getTilaussarjatByTilaussarjaid().get(
				tsw.getTilaussarjaid());
		if (ts != null) {
			if (ts.getMateriaalit_tilattu() != null
					&& !"".equals(ts.getMateriaalit_tilattu())) {
				if (!ts.getMateriaalit_tilattu().contains("peruttu")) {
					return true;
				}
			}
		}
		return false;
	}

	public String materiaalien_tilausaika(Tilaussarja_wrapper tsw) {
		Tilaussarja ts = this.getTilaussarjatByTilaussarjaid().get(
				tsw.getTilaussarjaid());
		if (ts != null) {
			return ts.getMateriaalit_tilattu();
		}
		return "";
	}

	public void merkkaa_kokoonpanotyopiste(Tilaussarja_wrapper tsw) {
		Database db = null;
		Document doc = null;
		View view = null;
		try {
			db = new Basics().getSession().getDatabase("",
					"tuotannon_ohjaus.nsf");
			view = db.getView("TilaussarjatByTilaussarjaID");
			doc = view.getDocumentByKey(tsw.getTilaussarjaid(), true);
			if (doc != null) {
				Tilaussarja ts = this.getTilaussarjatByTilaussarjaid().get(
						tsw.getTilaussarjaid());
				if (ts != null) {
					doc.replaceItemValue("kokoonpanotyopiste", tsw
							.getKokoonpanotyopiste());
					doc.save();
				}
				doc.save();
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(doc, view, db);
	}

	public HashMap<String, HashMap<String, Integer>> kuormitus_vs_kapasiteetti(
			HashMap<String, Tilaussarja_wrapper> ovet_rakenteittain2,
			String rakenne) {
		HashMap<String, HashMap<String, Integer>> kuormitus_ja_kapasiteetti_viikoittain = new HashMap<String, HashMap<String, Integer>>();
		for (String viikkojavuosi : this.hae_viikkolista_kuvaajaan3()) {
			HashMap<String, Integer> kuormitus_ja_kapasiteetti = new HashMap<String, Integer>();
			String vko = viikkojavuosi.substring(0, viikkojavuosi.indexOf("/"));
			String vuosi = viikkojavuosi.substring(
					viikkojavuosi.indexOf("/") + 1, viikkojavuosi.length());
			LinkedHashMap<String, Integer> kapasiteetit = Tilauskanta
					.hae_kapasiteetti(vko, vuosi);
			HashMap<String, Tilaussarja_wrapper> tilastoviikko3 = this
					.suodata_ovet2(ovet_rakenteittain2, vko, rakenne);
			LinkedHashMap<String, Double> viikkotilastot3 = Tilauskanta
					.hae_tilastot(tilastoviikko3);
			double maara = 0;
			for (String avain : viikkotilastot3.keySet()) {
				if ("Kaikki".equals(rakenne)
						|| avain.toLowerCase().equals(rakenne)) {
					double maara3 = viikkotilastot3.get(avain);
					maara += maara3;
				}
				// else{
				// System.out.println(viikkotilastot3);
				// //maara = viikkotilastot3.get(rakenne);
				// }
			}
			kuormitus_ja_kapasiteetti.put("kapasiteetti", kapasiteetit
					.get(rakenne));
			kuormitus_ja_kapasiteetti.put("kuormitus", (int) maara);
			kuormitus_ja_kapasiteetti_viikoittain.put(viikkojavuosi,
					kuormitus_ja_kapasiteetti);
		}
		return kuormitus_ja_kapasiteetti_viikoittain;
	}

	public void merkkaa_sarja_kiireelliseksi(Tilaussarja_wrapper tsw) {
		Database db = null;
		Document doc = null;
		View view = null;
		Calendar month_ago = Calendar.getInstance();
		month_ago.add(Calendar.MONTH, -1);
		try {
			Basics basics = new Basics();
			Session session = basics.getSession();
			db = session.getDatabase("", "tuotannon_ohjaus.nsf");
			view = db.getView("TilaussarjatByTilaussarjaID");
			doc = view.getDocumentByKey(tsw.getTilaussarjaid(), true);
			// String kayttaja =
			// session.createName(session.getEffectiveUserName()).getCommon();
			if (doc != null) {
				Tilaussarja ts = this.getTilaussarjatByTilaussarjaid().get(
						tsw.getTilaussarjaid());
				if (ts != null) {
					if ("Kyllä".equals(tsw.getKiireellinen())) {
						doc.replaceItemValue("kiireellinen", "");
						doc.save();
						ts.setKiireellinen("Kyllä");
						this.getTilaussarjatByTilaussarjaid().put(
								tsw.getTilaussarjaid(), ts);
					} else {
						doc.replaceItemValue("kiireellinen", "Kyllä");
						doc.save();
						ts.setKiireellinen("");
						this.getTilaussarjatByTilaussarjaid().put(
								tsw.getTilaussarjaid(), ts);
					}
				}
				doc.save();
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(doc, view, db);
	}

	public void merkkaa_materiaalitilaus(Tilaussarja_wrapper tsw) {
		Database db = null;
		Document doc = null;
		View view = null;
		Calendar month_ago = Calendar.getInstance();
		month_ago.add(Calendar.MONTH, -1);
		try {
			Basics basics = new Basics();
			Session session = basics.getSession();
			db = session.getDatabase("", "tuotannon_ohjaus.nsf");
			view = db.getView("TilaussarjatByTilaussarjaID");
			doc = view.getDocumentByKey(tsw.getTilaussarjaid(), true);
			String kayttaja = session
					.createName(session.getEffectiveUserName()).getCommon();
			if (doc != null) {
				Tilaussarja ts = this.getTilaussarjatByTilaussarjaid().get(
						tsw.getTilaussarjaid());
				if (ts != null) {
					if (!this.materaalit_tilattu(tsw)) {
						Calendar cal = Calendar.getInstance();
						doc.replaceItemValue("materiaalit_tilattu",
								new Basics().getSession().createDateTime(cal));
						doc.replaceItemValue("materiaalien_tilaaja", kayttaja);
						doc.save();

						SimpleDateFormat sdf = new SimpleDateFormat(
								"dd.MM.yyyy");
						ts.setMateriaalit_tilattu(sdf.format(cal.getTime())
								+ ", " + kayttaja);
						this.getTilaussarjatByTilaussarjaid().put(
								tsw.getTilaussarjaid(), ts);
					} else {
						doc.replaceItemValue("materiaalit_tilattu", "");
						doc.replaceItemValue("materiaalien_tilaaja", kayttaja);
						doc.save();

						ts.setMateriaalit_tilattu("Kuittaus peruttu, "
								+ kayttaja);
						this.getTilaussarjatByTilaussarjaid().put(
								tsw.getTilaussarjaid(), ts);
					}
				}
				doc.save();
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(doc, view, db);
	}

	public void tyhjenna_tilaussarjat() {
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
			vec = view.getAllEntries();
			lokivec = vec.getFirstEntry();
			while (lokivec != null) {
				if (lokivec.isDocument()) {
					Document lokidoc = lokivec.getDocument();
					lokidoc.replaceItemValue("lukittu_tuotantoviikko", "");
					lokidoc.replaceItemValue("lukittu_tuotantovuosi", "");
					// lokidoc.replaceItemValue("toivottu_tuotantoviikko", "");
					// lokidoc.replaceItemValue("toivottu_tuotantovuosi", "");
					// lokidoc.replaceItemValue("toivottu_tuotantopaiva", "");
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
	}

	public void tayta_tilaussarjat() {
		Database db = null;
		ViewEntry lokivec = null;
		ViewEntry next_vec = null;
		ViewEntryCollection vec = null;
		View view = null;
		Calendar month_ago = Calendar.getInstance();
		month_ago.add(Calendar.MONTH, -1);
		try {
			Session session = new Basics().getSession();
			db = session.getDatabase("", "tuotannon_ohjaus.nsf");
			// String kayttaja =
			// session.createName(session.getEffectiveUserName()).getCommon();
			view = db.getView("TilaussarjatByTilaussarjaID");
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
					String materiaalien_tilaaja = lokidoc
							.getItemValueString("materiaalien_tilaaja");
					String nimi = lokidoc.getItemValueString("nimi");
					String kiireellinen = lokidoc
							.getItemValueString("kiireellinen");
					String kokoonpanotyopiste = lokidoc
							.getItemValueString("kokoonpanotyopiste");
					String tilaussarjaid = lokidoc
							.getItemValueString("tilaussarjaid");
					String lukittu_tuotantoviikko = lokidoc
							.getItemValueString("lukittu_tuotantoviikko");
					String lukittu_tuotantovuosi = lokidoc
							.getItemValueString("lukittu_tuotantovuosi");
					// String toivottu_tuotantoviikko = lokidoc
					// .getItemValueString("toivottu_tuotantoviikko");
					// String toivottu_tuotantovuosi = lokidoc
					// .getItemValueString("toivottu_tuotantovuosi");
					String toivottu_tuotantopaiva = lokidoc
							.getItemValueString("toivottu_tuotantopaiva");
					Calendar cal = Tilauskanta.KenttatoCalendar(lokidoc,
							"materiaalit_tilattu");
					SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
					Tilaussarja ts = new Tilaussarja();
					if (cal != null) {
						ts.setMateriaalit_tilattu(sdf.format(cal.getTime())
								+ ", " + materiaalien_tilaaja);
					} else if (!"".equals(materiaalien_tilaaja)) {
						ts.setMateriaalit_tilattu("Kuittaus peruttu, "
								+ materiaalien_tilaaja);
					}
					ts.setKiireellinen(kiireellinen);
					ts.setNimi(nimi);
					ts.setTilaussarjaid(tilaussarjaid);
					ts.setLukittu_tuotantoviikko(lukittu_tuotantoviikko);
					// ts.setToivottu_tuotantoviikko(toivottu_tuotantoviikko);
					ts.setLukittu_tuotantovuosi(lukittu_tuotantovuosi);
					// ts.setToivottu_tuotantovuosi(toivottu_tuotantovuosi);
					ts.setKokoonpanotyopiste(kokoonpanotyopiste);
					ts.setToivottu_tuotantopaiva(toivottu_tuotantopaiva);

					this.getTilaussarjatByTilaussarjaid()
							.put(tilaussarjaid, ts);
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
	}

	// apufunktio, jolla haetaan dokumentin kentästä date-arvo
	private static Calendar KenttatoCalendar(Document doc, String kentta) {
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

	public class Tilaussarja implements Serializable {
		private static final long serialVersionUID = 1L;

		private String nimi;
		private String tilaussarjaid;
		private String toivottu_tuotantopaiva;
		// private String toivottu_tuotantoviikko;
		// private String toivottu_tuotantovuosi;
		// private String lukittu_tuotantopaiva;
		private String lukittu_tuotantoviikko;
		private String lukittu_tuotantovuosi;
		private String materiaalit_tilattu;
		private String kokoonpanotyopiste;
		private String kiireellinen;
		private List<String> tilat;

		public String getKiireellinen() {
			return kiireellinen;
		}

		public void setKiireellinen(String kiireellinen) {
			this.kiireellinen = kiireellinen;
		}

		public String getToivottu_tuotantopaiva() {
			return toivottu_tuotantopaiva;
		}

		public void setToivottu_tuotantopaiva(String toivottu_tuotantopaiva) {
			this.toivottu_tuotantopaiva = toivottu_tuotantopaiva;
		}

		// public String getLukittu_tuotantopaiva() {
		// return lukittu_tuotantopaiva;
		// }
		//
		// public void setLukittu_tuotantopaiva(String lukittu_tuotantopaiva) {
		// this.lukittu_tuotantopaiva = lukittu_tuotantopaiva;
		// }

		public List<String> getTilat() {
			if (tilat == null) {
				tilat = new Vector<String>();
			}
			return tilat;
		}

		public void setTilat(List<String> tilat) {
			this.tilat = tilat;
		}

		public String getKokoonpanotyopiste() {
			return kokoonpanotyopiste;
		}

		public void setKokoonpanotyopiste(String kokoonpanotyopiste) {
			this.kokoonpanotyopiste = kokoonpanotyopiste;
		}

		// public String getToivottu_tuotantovuosi() {
		// return toivottu_tuotantovuosi;
		// }
		//
		// public void setToivottu_tuotantovuosi(String toivottu_tuotantovuosi)
		// {
		// this.toivottu_tuotantovuosi = toivottu_tuotantovuosi;
		// }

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

		// public String getToivottu_tuotantoviikko() {
		// return toivottu_tuotantoviikko;
		// }
		//
		// public void setToivottu_tuotantoviikko(String
		// toivottu_tuotantoviikko) {
		// this.toivottu_tuotantoviikko = toivottu_tuotantoviikko;
		// }

		public String getLukittu_tuotantoviikko() {
			return lukittu_tuotantoviikko;
		}

		public void setLukittu_tuotantoviikko(String lukittu_tuotantoviikko) {
			this.lukittu_tuotantoviikko = lukittu_tuotantoviikko;
		}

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

	private HashMap<String, String> tuotantopolkuvalinta(Document doc,
			View nimihaku, View mallihaku) {
		HashMap<String, String> polut = new HashMap<String, String>();
		try {

			String oviid = doc.getItemValueString("oviid");
			String tilausid = doc.getItemValueString("tilausid");
			String oviluokka = doc.getItemValueString("oviluokka");
			String ovityyppi = doc.getItemValueString("ovityyppi");

			// Tuotantopolkujen valinta
			String karmien_tuotantopolku = doc
					.getItemValueString("karmien_tuotantopolku");

			Tuotetiedot tt = new Tuotetiedot();
			tt.setId(oviid);
			tt.setKorkeus(Basics.stripNonDigits(doc
					.getItemValueString("Ovikorkeus")));
			tt.setLeveys(Basics.stripNonDigits(doc
					.getItemValueString("Ovileveys")));
			// tt.setMerkki(era.getKuvaus());
			// tt.setTilausnumero(era.getNumero());
			String rakenne = doc.getItemValueString("Ovirakenne");
			tt.setRakenneid(rakenne);
			tt.setOviluokka(doc.getItemValueString("oviluokka"));
			tt.setOvityyppi(doc.getItemValueString("ovityyppi"));
			tt.setPariovitieto(doc.getItemValueString("pariovi"));
			if (!"".equals(rakenne)) {
				ViewEntry nve = nimihaku.getEntryByKey(rakenne, true);
				if (nve != null) {
					String valintanimi = nve.getColumnValues().elementAt(1)
							.toString();
					tt.setRakenne(valintanimi);
					Basics.incinerate(nve);
				}
			}
			String malli = doc.getItemValueString("Ovimalli");
			if (!"".equals(malli)) {
				Document mallidoc = mallihaku.getDocumentByKey(malli, true);
				if (mallidoc != null) {
					tt.setMalli(mallidoc.getItemValueString("Talomalli"));
					Basics.incinerate(mallidoc);
				}
			}

			// boolean ovella_on_laseja = false;
			// // Mikäli ovimallikohtaisissa asetuksissa ovella on
			// // laseja
			// // ovi tulkitaan lasilliseksi
			// if (lasiaukkotiedot.get(malli) != null) {
			// ovella_on_laseja = true;
			// }
			// // Mikäli räätälöidyissä ovikohtaisissa asetuksissa
			// // ovella on laseja
			// // ovi tulkitaan lasilliseksi
			// if (lasiaukkotiedot2.get(oviid) != null) {
			// ovella_on_laseja = true;
			// }

			// String oviluokka = doc.getItemValueString("Oviluokka");
			// String ovityyppi = doc.getItemValueString("Ovityyppi");
			// String viivakoodi = doc
			// .getItemValueString("viivakoodi");
			// int nro = (int) doc.getItemValueDouble("nro");
			HashMap<String, String> varit = Basics.pintakasittelyvarit(
					nimihaku, doc);
			String ulkovari = varit.get("ulkovari");
			String sisavari = varit.get("sisavari");
			tt.setVari(ulkovari);
			// boolean onValkoinen_hdf_ovi =
			// tt.onValkoinen_hdf_ovi(oviluokka,ovityyppi);
			// boolean alihankittu_karmi = !omantuotannon_karmit
			// .contains(oviid);

			boolean alihankittu_karmi = false;
			boolean karmi_taytyy_maalata = true;

			// //Muutos 13.04.
			// //Kaikki karmit ohjautuvat oma-tuotanto
			// tuotantopolulle
			// alihankittu_karmi = false;
			if ("alihankittu".equals(karmien_tuotantopolku)) {
				alihankittu_karmi = true;
			}
			if ("alihankittu ei maalata".equals(karmien_tuotantopolku)) {
				alihankittu_karmi = true;
				karmi_taytyy_maalata = false;
			}

			if (ulkovari.toLowerCase().contains("valkoinen")
					&& sisavari.toLowerCase().contains("valkoinen")) {
				karmi_taytyy_maalata = false;
			}
			tt.setKpl(doc.getItemValueDouble("Kpl"));
			// era.getTuotteet().put(oviid, tt);

			String karmipolku = "";
			String tuotantopolkuid = "";
			if ("parvekeovi".equals(oviluokka.toLowerCase())
					&& "alumiinipintaiset".equals(ovityyppi.toLowerCase())) {
				tuotantopolkuid = "E5185409E86CB9C0C22584D5002C8196"; // alumiinipintaiset
				karmipolku = "C21C5F7AF9E3426BC22584E90044BE9F";
				// kuultokäsiteltävät värit

				boolean kuultokasitelty = false;
				if (!sisavari.toLowerCase().contains("valkoinen")
						&& !sisavari.toLowerCase().contains(
								"erikoisväri poa sp")
						&& !sisavari.toLowerCase().contains("himmeä lakka")) {
					kuultokasitelty = true;
				}
				if (kuultokasitelty) {
					tuotantopolkuid = "95F77BC88FF0B5EEC225856500283761"; // alumiinipintaiset
					// kuultoväri
				}

				if (alihankittu_karmi) {
					karmipolku = "AB070E90D16E0612C2258836003CBD85"; // karmit
					// alihankintana
					if (!karmi_taytyy_maalata) {
						karmipolku = "B2F8A97937C2E2D5C2258836003D79F8"; // karmit
						// alihankintana
						// ilman
						// maalausvaihetta
					}
				}
			}

			if ("ulko-ovi".equals(oviluokka.toLowerCase())
					|| "sisäovi".equals(oviluokka.toLowerCase())
					|| "hdf-pintaiset".equals(ovityyppi.toLowerCase())
					|| Tuotannonohjaus.on_kiintea_levike(oviluokka, malli)) {
				tuotantopolkuid = "313C9E2DAF567E38C22584D5002C0536"; // hdf-pintaiset
				karmipolku = "B9F26567537BC778C22584E90045536E";
				if (alihankittu_karmi) {
					karmipolku = "64D8495B9F1AC747C22585740036BAB7"; // karmit
					// alihankintana
					if (!karmi_taytyy_maalata) {
						karmipolku = "7A2131195F7DEAC6C225874A00442FAA"; // karmit
						// alihankintana
						// ilman
						// maalausvaihetta
					}
				}
			}
			if ("viennin ovet".equals(oviluokka.toLowerCase())) {
				tuotantopolkuid = "58810D9833189272C2258611003F171D"; // viennin-ovet
				karmipolku = "B9F26567537BC778C22584E90045536E";
				if (alihankittu_karmi) {
					karmipolku = "64D8495B9F1AC747C22585740036BAB7"; // karmit
					// alihankintana
					if (!karmi_taytyy_maalata) {
						karmipolku = "7A2131195F7DEAC6C225874A00442FAA"; // karmit
						// alihankintana
						// ilman
						// maalausvaihetta
					}
				}
			}
			if ("paneeliovi".equals(oviluokka.toLowerCase())) {
				tuotantopolkuid = "F07CCE0A9446E28CC22584D5002C97BE"; // paneeliovet
				karmipolku = "3878D8FCDA8E21A8C22584E90045E401";
			}
			if (tt.getMalli().contains("VS-Ikkuna")
					|| tt.getMalli().contains("VS-Ikkuna tasolasi")
					|| tt.getMalli().contains("EK-Sivuikkuna")
					|| tt.getMalli().contains("EK-Yläikkuna")) {
				tuotantopolkuid = "3D5D41650B0540EFC22584E90032B2C1";
			}
			if (Tuotannonohjaus.on_sahkopieli(malli)) {
				tuotantopolkuid = "D7F0DF2EBF9C0F20C2258743002F2E62";
				karmipolku = "B9F26567537BC778C22584E90045536E";
				if (alihankittu_karmi) {
					karmipolku = "64D8495B9F1AC747C22585740036BAB7"; // karmit
					// alihankintana
					if (!karmi_taytyy_maalata) {
						karmipolku = "7A2131195F7DEAC6C225874A00442FAA"; // karmit
						// alihankintana
						// ilman
						// maalausvaihetta
					}
				}
			}
			if ("".equals(tuotantopolkuid)) {
				tuotantopolkuid = "662A9DA6DDE55EB2C22584D5002CF97B"; // muut
			}
			polut.put("ovi", tuotantopolkuid);
			polut.put("karmi", karmipolku);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return polut;
	}

	private void luo_tilaussarjan_tyot(Aikatauluhallinta ath,
			Tilaussarja_wrapper tsw, Session session, Database db,
			View ovetbyTilaussarjaID, View TyotbyOviID, View tilaushaku,
			View nimihaku, View mallihaku) {
		DocumentCollection dc = null;
		Document ovidoc = null;
		Document next_doc = null;
		Document tilausdoc = null;
		try {
			dc = ovetbyTilaussarjaID.getAllDocumentsByKey(tsw
					.getTilaussarjaid(), true);
			// if("24957C3DEB07F2D0C22588D900481F3F".equals(tsw.getTilaussarjaid())){
			// System.out.println(ovetbyTilaussarjaID + " - " +
			// tsw.getTilaussarjaid() + " - " + dc.getCount());
			// }
			ovidoc = dc.getFirstDocument();
			next_doc = null;
			while (ovidoc != null) {
				String tilausid = ovidoc.getItemValueString("tilausid");
				tilausdoc = tilaushaku.getDocumentByKey(tilausid, true);
				if (tilausdoc != null) {
					this.luo_tyot(TyotbyOviID, tsw, ath, session, tilausdoc,
							ovidoc, db, nimihaku, mallihaku);
				}
				next_doc = dc.getNextDocument();
				ovidoc.recycle();
				ovidoc = next_doc;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void luo_tyo(View TyotbyOviID, Tilaussarja_wrapper tsw,
			Aikatauluhallinta ath, Session session, Database db,
			Document tilausdoc, Document doc, String tuotantopolkuid,
			String oviid) {
		try {
			Document vanhadoc = TyotbyOviID.getDocumentByKey(oviid, true);
			// if("24957C3DEB07F2D0C22588D900481F3F".equals(tsw.getTilaussarjaid())){
			// System.out.println(db + " - " + vanhadoc);
			// }
			if (vanhadoc != null) {
				vanhadoc.replaceItemValue("tilaussarjaid", tsw
						.getTilaussarjaid());
				vanhadoc.save();
				vanhadoc.recycle();
				return;
			}
			SimpleDateFormat sdf2 = new SimpleDateFormat("dd.MM.yyyy HH:mm",
					Locale.GERMAN);
			String tilausid = doc.getItemValueString("tilausid");
			// String oviluokka = doc.getItemValueString("oviluokka");
			// String ovityyppi = doc.getItemValueString("ovityyppi");
			String tilaussarjaid = doc.getItemValueString("tilaussarjaid");
			String tilausnumero = tilausdoc.getItemValueString("tilausnumero");
			int nro = (int) doc.getItemValueDouble("nro");
			double kpl = doc.getItemValueDouble("kpl");

			Document tdoc = db.createDocument();
			tdoc.replaceItemValue("Form", "Tyo");
			tdoc.replaceItemValue("OviID", oviid);
			tdoc.replaceItemValue("TilausID", tilausid);
			tdoc.replaceItemValue("nro", tilausnumero + "/" + nro);
			tdoc.replaceItemValue("tilaussarjaid", tilaussarjaid);
			tdoc.replaceItemValue("kpl", kpl);

			// System.out.println(tsw.getTuotantovuosi() + "/" +
			// tsw.getTuotantoviikko());
			// System.out.println(db.getFilePath());
			Calendar tuotanto_cal = Calendar.getInstance();
			tuotanto_cal.set(Calendar.YEAR, Integer.parseInt(tsw
					.getTuotantovuosi()));
			tuotanto_cal.set(Calendar.WEEK_OF_YEAR, Integer.parseInt(tsw
					.getTuotantoviikko()));
			tuotanto_cal.set(Calendar.DAY_OF_WEEK, Calendar.WEDNESDAY);
			if ("ma".equals(tsw.getTuotantopaiva())) {
				tuotanto_cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
			}
			if ("ti".equals(tsw.getTuotantopaiva())) {
				tuotanto_cal.set(Calendar.DAY_OF_WEEK, Calendar.TUESDAY);
			}
			if ("to".equals(tsw.getTuotantopaiva())) {
				tuotanto_cal.set(Calendar.DAY_OF_WEEK, Calendar.THURSDAY);
			}
			if ("pe".equals(tsw.getTuotantopaiva())) {
				tuotanto_cal.set(Calendar.DAY_OF_WEEK, Calendar.FRIDAY);
			}
			Date tpvm = tuotanto_cal.getTime();
			// if("24957C3DEB07F2D0C22588D900481F3F".equals(tsw.getTilaussarjaid())){
			// System.out.println(tpvm==null);
			// }
			if (tpvm != null) {
				// System.out.println(sdf2.format(tpvm));
				Tuotantopolku tp = this.getTuotantopolut().get(tuotantopolkuid);
				// if("24957C3DEB07F2D0C22588D900481F3F".equals(tsw.getTilaussarjaid())){
				// System.out.println(tuotantopolkuid);
				// }
				if (tp != null) {
					// if("24957C3DEB07F2D0C22588D900481F3F".equals(tsw.getTilaussarjaid())){
					// System.out.println(tuotantopolkuid);
					// }
					List<String> vahv = new Vector<String>();
					for (Tuotantostep ts : tp.getStepit().values()) {
						Calendar tcal = Calendar.getInstance();
						tcal.setTime(tpvm);
						Tyopiste t = this.getTyopisteet().get(
								ts.getTyopisteid());
						Date deadline = ath.lisaaTyopaivia(tuotanto_cal
								.getTime(), t.getAikataulu(), ath);
						String uusi_rivi = ts.getId() + "|"
								+ sdf2.format(deadline);
						vahv.add(uusi_rivi);
					}
					tdoc.replaceItemValue("tuotantopolkuid", tuotantopolkuid);
					tdoc.replaceItemValue("Vahvistukset", vahv);
					// tdoc.replaceItemValue("Jarjestykset", jarj);
				}
				tdoc.replaceItemValue("deadline", session.createDateTime(tpvm));
				// System.out.println(sdf2.format(tpvm));
				tdoc.save(false, false);
				tdoc.recycle();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void luo_tyot(View TyotbyOviID, Tilaussarja_wrapper tsw,
			Aikatauluhallinta ath, Session session, Document tilausdoc,
			Document doc, Database tuotantodb, View nimihaku, View mallihaku) {
		try {
			
			String varastotilaus = doc.getItemValueString("Varastotilaus");
			if ("varastotilaus".equals(varastotilaus)) {
				return;
			}
			String karmi = doc.getItemValueString("Karmisyvyys");
			HashMap<String, String> tuotantopolut = this.tuotantopolkuvalinta(
					doc, nimihaku, mallihaku);
			String tuotantopolkuid = tuotantopolut.get("ovi");
			String karmipolku = tuotantopolut.get("karmi");
			String oviid = doc.getItemValueString("oviid");

			// Ovi
			this.luo_tyo(TyotbyOviID, tsw, ath, session, tuotantodb, tilausdoc,
					doc, tuotantopolkuid, oviid);

			// Karmi
			if (!"".equals(karmi) && (!"".equals(karmipolku))) {
				ViewEntry nve = nimihaku.getEntryByKey(karmi, true);
				if (nve != null) {
					String valintanimi = nve.getColumnValues().elementAt(1)
							.toString();
					if (!"ei karmia".equals(valintanimi.toLowerCase())) {
						String kuittausid = oviid + "karmi";
						this.luo_tyo(TyotbyOviID, tsw, ath, session,
								tuotantodb, tilausdoc, doc, karmipolku,
								kuittausid);
					}
					Basics.incinerate(nve);
				}
			}

			// Kynnys
			String kynnys = doc.getItemValueString("kynnys");
			if (!"".equals(kynnys)) {
				ViewEntry nve = nimihaku.getEntryByKey(kynnys, true);
				if (nve != null) {
					String valintanimi = nve.getColumnValues().elementAt(1)
							.toString();
					if (!"ei kynnystä".equals(valintanimi.toLowerCase())) {
						// ovelle valittu kynnys.
						String kuittausid = oviid + "kynnys";
						tuotantopolkuid = "4BD3951D1FDECDE0C22584E900465119";
						this.luo_tyo(TyotbyOviID, tsw, ath, session,
								tuotantodb, tilausdoc, doc, tuotantopolkuid,
								kuittausid);

					}
					Basics.incinerate(nve);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void siirraSarja(String sarjaid, double tyopaivia) {

		// System.out.println("tyopaivia: " + tyopaivia);
		Database sarjoitusdb = null;
		View sarjahaku = null;
		Basics p = new Basics();
		View haku = null;
		try {
			Session session = p.getSession();
			Database db = session.getDatabase("", "edux/tuotanto.nsf");
			if (!production) {
				db = p.getDatabase();
			}
			haku = db.getView("tyotbytilaussarjaid");
			SimpleDateFormat sdf2 = new SimpleDateFormat("dd.MM.yyyy HH:mm",
					Locale.GERMAN);
			// Kun siirretään sarjaa, siirtyy kaikki saman sarjan ovet ja
			// jokaisen oven jokainen vaihe.
			// System.out.println("sarjaid: " + sarjaid);
			if (!"".equals(sarjaid)) {
				DocumentCollection dc = haku
						.getAllDocumentsByKey(sarjaid, true);
				// System.out.println("dc: " + dc.getCount());
				Document tdoc = dc.getFirstDocument();
				Document next_tdoc = null;
				int printlimit = 2;
				while (tdoc != null) {
					Calendar deadline_cal = this.KenttatoCalendar(tdoc,
							"deadline");
					if (deadline_cal != null) {
						deadline_cal.add(Calendar.DATE, (int) tyopaivia);
						printlimit--;
						String oviid = tdoc.getItemValueString("oviid");
						String tuotantopolkuid = tdoc
								.getItemValueString("tuotantopolkuid");
						HashMap<String, String> vahvistukset_vanha = new HashMap<String, String>();
						List<String> vahvistukset_uusi = new Vector<String>();
						Vector<String> sM = tdoc.getItemValue("Vahvistukset");
						sM = this.tarkista_multivaluefieldin_tietojen_haku(
								tdoc, sM, "Vahvistukset");
						// Vahvistuksissa on vahvistetut vaiheen aloituspäivät
						// Jos vahvistettua päivää ei ole, käytetään ohjelman
						// laskemaa
						// päivää
						for (int i = 0; i < sM.size(); i++) {
							String arvo = sM.elementAt(i).toString();
							if (arvo.contains("|")) {
								String[] value_split = arvo.split("\\|");
								vahvistukset_vanha.put(value_split[0],
										value_split[1]);
							}
						}

						if (printlimit > 0) {
							// System.out.println("vahvistukset_vanha: " +
							// vahvistukset_vanha.keySet());
						}
						Tuotantopolku tp = this.getTuotantopolut().get(
								tuotantopolkuid);
						if (tp != null) {
							for (Tuotantostep ts : tp.getStepit().values()) {

								if (printlimit > 0) {
									// System.out.println("ts.getId(): " +
									// ts.getId());
								}
								if (vahvistukset_vanha.containsKey(ts.getId())) {
									try {
										Date pdate = sdf2
												.parse(vahvistukset_vanha
														.get(ts.getId()));
										Calendar cal = Calendar.getInstance();
										cal.setTime(pdate);
										cal.add(Calendar.DATE, (int) tyopaivia);
										String uusi_date = sdf2.format(cal
												.getTime());
										String uusi_rivi = ts.getId() + "|"
												+ uusi_date;
										// if (printlimit > 0) {
										// System.out.println(ts.getId()
										// + ": "
										// + vahvistukset_vanha.get(ts
										// .getId()) + " - "
										// + sdf2.format(cal.getTime()));
										//
										// }
										vahvistukset_uusi.add(uusi_rivi);
									} catch (ParseException e) {
										// TODO Auto-generated catch block
										e.printStackTrace();
									}
								}
							}
						}
						if (printlimit > 0) {
							// System.out.println("oviid: " + oviid);
						}

						tdoc.replaceItemValue("deadline", session
								.createDateTime(deadline_cal.getTime()));
						tdoc
								.replaceItemValue("Vahvistukset",
										vahvistukset_uusi);
						tdoc.save(false, false);
					}

					next_tdoc = dc.getNextDocument(tdoc);
					tdoc.recycle();
					tdoc = next_tdoc;
				}
			}
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(haku, sarjahaku, sarjoitusdb);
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

	public double siirra_sarja_paivalle(Tilaussarja_wrapper tsw, String paiva) {
		Database db = null;
		Document doc = null;
		View view = null;
		double siirtomaara = 0;
		try {
			List<String> paivalista = Arrays.asList("ma", "ti", "ke", "to",
					"pe");
			int vanha_indeksi = paivalista.indexOf(tsw.getTuotantopaiva());
			int uusi_indeksi = paivalista.indexOf(paiva);
			siirtomaara = uusi_indeksi - vanha_indeksi;
			db = new Basics().getSession().getDatabase("",
					"tuotannon_ohjaus.nsf");
			view = db.getView("TilaussarjatByTilaussarjaID");
			doc = view.getDocumentByKey(tsw.getTilaussarjaid(), true);
			if (doc != null) {
				Tilaussarja ts = this.getTilaussarjatByTilaussarjaid().get(
						tsw.getTilaussarjaid());
				if (ts != null) {
					ts.setToivottu_tuotantopaiva(paiva);
					doc.replaceItemValue("toivottu_tuotantopaiva", paiva);
					doc.save();
					this.getTilaussarjatByTilaussarjaid().put(
							tsw.getTilaussarjaid(), ts);
				}
				doc.save();
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(doc, view, db);
		return siirtomaara;
	}

	public static HashMap<String, List<Tilaussarja_wrapper>> hae_viikon_tilaussarjat(
			HashMap<String, Tilaussarja_wrapper> data, String viikko,
			String rakenne) {
		return Tilauskanta.hae_viikon_tilaussarjat(null, data, viikko, rakenne,
				false);
	}

	public static HashMap<String, List<Tilaussarja_wrapper>> hae_viikon_tilaussarjat(
			Tilauskanta tk, HashMap<String, Tilaussarja_wrapper> data,
			String viikko, String rakenne, boolean hae_tilannetiedot) {
		Basics basics = new Basics();
		Session session = basics.getSession();
		Database tuotantodb = null;
		Database ovihallintadb = null;
		View tyotbyoviid = null;
		View ovetbyoviid = null;
		HashMap<String, List<Tilaussarja_wrapper>> viikon_tilaussarjat = new HashMap<String, List<Tilaussarja_wrapper>>();
		try {
			if (hae_tilannetiedot) {
				tuotantodb = session.getDatabase("", "edux/tuotanto.nsf");
				ovihallintadb = session.getDatabase("", "edux/ovihallinta.nsf");
				tyotbyoviid = tuotantodb.getView("TyotbyOviID");
				ovetbyoviid = ovihallintadb.getView("(ovetbyOviID)");
			}
			// System.out.println("data: " + data.size());
			// System.out.println("rakenne: " + rakenne);
			for (String key : data.keySet()) {
				Tilaussarja_wrapper tsw = data.get(key);
				boolean rakenne_ok = false;
				if ("Kaikki".equals(rakenne)) {
					rakenne_ok = true;
				}
				if (tsw.getTilaussisalto().getHdf_norja() > 0
						&& "hdf- norja".equals(rakenne)) {
					rakenne_ok = true;
				}
				if (tsw.getTilaussisalto().getHdf() > 0
						&& "hdf".equals(rakenne)) {
					rakenne_ok = true;
				}
				if (tsw.getTilaussisalto().getPoa() > 0
						&& "poa".equals(rakenne)) {
					rakenne_ok = true;
				}
				if (tsw.getTilaussisalto().getPaneeli() > 0
						&& "paneeli".equals(rakenne)) {
					rakenne_ok = true;
				}
				if (tsw.getTilaussisalto().getMuut() > 0
						&& "muut".equals(rakenne)) {
					rakenne_ok = true;
				}
				if (tsw.getTuotantoviikko().equals(viikko) && rakenne_ok) {
					// System.out.println("in");
					List<Tilaussarja_wrapper> lst = viikon_tilaussarjat.get(tsw
							.getTuotantopaiva());
					if (lst == null) {
						lst = new Vector<Tilaussarja_wrapper>();
					}
					if (hae_tilannetiedot) {
						List<Tuotetietorivi> rivit = Sarja
								.hae_tilaussarjan_tuotteet(tk, tsw,
										tyotbyoviid, ovetbyoviid);
						tsw.setRivit(rivit);
					}
					lst.add(tsw);
					viikon_tilaussarjat.put(tsw.getTuotantopaiva(), lst);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(ovetbyoviid, tyotbyoviid, ovihallintadb, tuotantodb);
		return viikon_tilaussarjat;
	}

	public static LinkedHashMap<String, Double> hae_tilastot(
			HashMap<String, Tilaussarja_wrapper> data) {
		return Tilauskanta.hae_tilastot(data, "Kaikki");
	}

	public static void tallenna_rastitilastot(
			LinkedHashMap<String, Double> rastit) {
		Basics basics = new Basics();
		Document doc = null;
		Document vanha_doc = null;
		View view = null;
		View view2 = null;
		View view3 = null;
		Database db = null;
		Database db2 = null;
		DocumentCollection dc = null;
		try {
			db = basics.getSession().getDatabase("",
					"paivittaisraportointi.nsf");
			view = db.getView("rastituotannossa");
			for (String ovityyppi : rastit.keySet()) {
				double rasti = rastit.get(ovityyppi);
				vanha_doc = view.getDocumentByKey(ovityyppi, true);
				if (vanha_doc != null) {
					vanha_doc.replaceItemValue("rasti", rasti);
					vanha_doc.save();
				} else {
					doc = db.createDocument();
					doc.replaceItemValue("form", "rastituotannossa");
					doc.replaceItemValue("ovityyppi", ovityyppi);
					doc.replaceItemValue("rasti", rasti);
					doc.computeWithForm(false, false);
					doc.save();
				}
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(doc, dc, vanha_doc, view, view2, view3, db, db2);
	}
  
//	public static LinkedHashMap<String, Double> hae_tilastot(
//			HashMap<String, Tilaussarja_wrapper> data, String haku) {
//		LinkedHashMap<String, Double> map = new LinkedHashMap<String, Double>();
//
//		for (String rakenne : Arrays.asList("HDF", "POA", "Paneeli", "Muut")) {
//			map.put(rakenne, 0.0);
//		}
//
//		Calendar pd = Calendar.getInstance();
//		pd.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
//		pd.set(Calendar.HOUR_OF_DAY, 0);
//		pd.set(Calendar.MINUTE, 0);
//		pd.set(Calendar.SECOND, 0);
//		pd.set(Calendar.MINUTE, 0);
//		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
//		int laskuri = 10;
//		for (String tilausid : data.keySet()) {
//			--laskuri;
//			Tilaussarja_wrapper tsw = data.get(tilausid);
//			boolean haku_ok = false;
//			if ("Kaikki".equals(haku)) {
//				haku_ok = true;
//			}
//			if ("rasti".equals(haku)) {
//				String paiva = tsw.getTuotantopaiva();
//				Calendar pvmcal = Calendar.getInstance();
//				try {
//					pvmcal.set(Calendar.YEAR, Integer.parseInt(tsw
//							.getToimitusvuosi()));
//					pvmcal.set(Calendar.WEEK_OF_YEAR, Integer.parseInt(tsw
//							.getToimitusviikko()));
//					pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.WEDNESDAY);
//					if ("ma".equals(paiva)) {
//						pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
//					}
//					if ("ti".equals(paiva)) {
//						pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.TUESDAY);
//					}
//					if ("to".equals(paiva)) {
//						pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.THURSDAY);
//					}
//					if ("pe".equals(paiva)) {
//						pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.FRIDAY);
//					}
//
//					// if(laskuri > 0){
//					// System.out.println(tsw.getToimitusvuosi() + ":");
//					// System.out.println(pvmcal.get(Calendar.YEAR));
//					// System.out.println(sdf.format(pvmcal.getTime()));
//					// }
//					if (pvmcal.before(pd)) {
//						haku_ok = true;
//					}
//				} catch (Exception e) {
//
//				}
//			}
//			if (haku_ok) {
//				for (String rakenne : Arrays.asList("HDF", "POA", "Paneeli",
//						"Muut")) {
//					Double maara = map.get(rakenne);
//					if (maara == null) {
//						maara = 0.0;
//					}
//					if ("HDF".equals(rakenne)) {
//						maara += tsw.getTilaussisalto().getHdf();
//					}
//					if ("POA".equals(rakenne)) {
//						maara += tsw.getTilaussisalto().getPoa();
//					}
//					if ("Paneeli".equals(rakenne)) {
//						maara += tsw.getTilaussisalto().getPaneeli();
//					}
//					if ("Muut".equals(rakenne)) {
//						maara += tsw.getTilaussisalto().getMuut();
//					}
//					map.put(rakenne, maara);
//				}
//			}
//		}
//		return map;
//	}

	public static LinkedHashMap<String, Double> hae_tilastot(
			HashMap<String, Tilaussarja_wrapper> data, String haku) {
		LinkedHashMap<String, Double> map = new LinkedHashMap<String, Double>();

		for (String rakenne : Arrays.asList("HDF- Norja", "HDF", "POA", "Paneeli", "Muut")) {
			map.put(rakenne, 0.0);
		}

		Calendar pd = Calendar.getInstance();
		pd.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
		pd.set(Calendar.HOUR_OF_DAY, 0);
		pd.set(Calendar.MINUTE, 0);
		pd.set(Calendar.SECOND, 0);
		pd.set(Calendar.MINUTE, 0);
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		int laskuri = 10;
		for (String tilausid : data.keySet()) {
			--laskuri;
			Tilaussarja_wrapper tsw = data.get(tilausid);
			boolean haku_ok = false;
			if ("Kaikki".equals(haku)) {
				haku_ok = true;
			}
			if ("rasti".equals(haku)) {
				String paiva = tsw.getTuotantopaiva();
				Calendar pvmcal = Calendar.getInstance();
				try {
					pvmcal.set(Calendar.YEAR, Integer.parseInt(tsw
							.getToimitusvuosi()));
					pvmcal.set(Calendar.WEEK_OF_YEAR, Integer.parseInt(tsw
							.getToimitusviikko()));
					pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.WEDNESDAY);
					if ("ma".equals(paiva)) {
						pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
					}
					if ("ti".equals(paiva)) {
						pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.TUESDAY);
					}
					if ("to".equals(paiva)) {
						pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.THURSDAY);
					}
					if ("pe".equals(paiva)) {
						pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.FRIDAY);
					}

					// if(laskuri > 0){
					// System.out.println(tsw.getToimitusvuosi() + ":");
					// System.out.println(pvmcal.get(Calendar.YEAR));
					// System.out.println(sdf.format(pvmcal.getTime()));
					// }
					if (pvmcal.before(pd)) {
						haku_ok = true;
					}
				} catch (Exception e) {

				}
			}
			if (haku_ok) {
				for (String rakenne : Arrays.asList("HDF- Norja", "HDF", "POA", "Paneeli",
						"Muut")) {
					Double maara = map.get(rakenne);
					if (maara == null) {
						maara = 0.0;
					}
					if ("HDF- Norja".equals(rakenne)) {
						maara += tsw.getTilaussisalto().getHdf_norja()-tsw.getTilaussisalto().getHdf_lavoitettu_norja();
					}
					if ("HDF".equals(rakenne)) {
						maara += tsw.getTilaussisalto().getHdf()-tsw.getTilaussisalto().getHdf_lavoitettu();
					}
					if ("POA".equals(rakenne)) {
						maara += tsw.getTilaussisalto().getPoa()-tsw.getTilaussisalto().getPoa_lavoitettu();
					}
					if ("Paneeli".equals(rakenne)) {
						maara += tsw.getTilaussisalto().getPaneeli()-tsw.getTilaussisalto().getPaneeli_lavoitettu();
					}
					if ("Muut".equals(rakenne)) {
						maara += tsw.getTilaussisalto().getMuut()-tsw.getTilaussisalto().getMuut_lavoitettu();
					}
					map.put(rakenne, maara);
				}
			}
		}
		return map;
	}

	public static LinkedHashMap<String, Integer> hae_kapasiteetti(
			String viikko, String vuosi) {
		LinkedHashMap<String, Integer> map = new LinkedHashMap<String, Integer>();
		if (viikko != null) {
			Basics basics = new Basics();
			Database db = null;
			View view = null;
			Document doc = null;
			Document next_doc = null;
			// System.out.println("rakenne: " + rakenne);
			// System.out.println("viikot: " + viikot);

			try {
				db = basics.getSession().getDatabase("", "Edux/tuotanto.nsf");
				view = db.getView("Kapasiteetitviikottain");
				view.refresh();
				view.setAutoUpdate(false);
				// String vuosi = Integer.toString(Calendar.getInstance().get(
				// Calendar.YEAR));

				// double kokonaiskapasiteetti = 0;
				List<String> rakenteet = Arrays.asList("HDF- Norja", "HDF", "POA", "Paneeli",
						"Muut");
				int kokonaiskapasiteetti = 0;
				for (String rakenne : rakenteet) {
					String kone = "";
					if ("HDF".equals(rakenne)) {
						kone = "Kokoonpano levyovet";
					}
					if ("HDF- Norja".equals(rakenne)) {
						map.put(rakenne.toLowerCase(), (int) 0);
						continue;
					}
					if ("POA".equals(rakenne)) {
						kone = "Kokoonpano POA-ovet";
					}
					if ("Paneeli".equals(rakenne)) {
						kone = "Kokoonpano paneeliovet";
					}
					if ("Muut".equals(rakenne)) {
						kone = "Kokoonpano levyovet CIMEC";
					}
					if (viikko.length() < 2) {
						viikko = "0" + viikko;
					}
					String hakusana = kone + vuosi + "/" + viikko;
					doc = view.getDocumentByKey(hakusana, true);
					// System.out.println("hakusana: " + hakusana+ " - " + doc);
					if (doc != null) {
						double kapasiteetti = doc
								.getItemValueDouble("kapasiteetti");
						kokonaiskapasiteetti += kapasiteetti;
						map.put(rakenne.toLowerCase(), (int) kapasiteetti);
						// kokonaiskapasiteetti += kapasiteetti;
						doc.recycle();
					}
				}
				map.put("Kaikki", kokonaiskapasiteetti);
			} catch (Exception e) {
				e.printStackTrace();
			}
			Basics.incinerate(db, view, doc, next_doc);

		}
		return map;
	}

	public String tarkista_viikko(String viikko) {
		if (viikko == null) {
			Calendar cal = Calendar.getInstance();
			viikko = Integer.toString(cal.get(Calendar.WEEK_OF_YEAR));
		}
		return viikko;
	}

	public String tarkista_viikko2(String viikko2) {
		if (viikko2 == null) {
			Calendar cal = Calendar.getInstance();
			viikko2 = Integer.toString(cal.get(Calendar.WEEK_OF_YEAR));
		}
		return viikko2;
	}

	//
	// public List<LinkedHashMap<String, Double>> vuoden_data_viikoittain(
	// HashMap<String, Tilaussarja_wrapper> data) {
	// List<LinkedHashMap<String, Double>> data_viikoittain = new
	// Vector<LinkedHashMap<String, Double>>();
	// double kumulatiivinen_summa = 0;
	// for (int i = 0; i < 54; ++i) {
	// String viikko = Integer.toString(i);
	// LinkedHashMap<String, Double> tilastot = Tilauskanta
	// .hae_tilastot(this.suodata_ovet(data, viikko));
	// double summa = 0;
	// for (String rakenne : tilastot.keySet()) {
	// summa += tilastot.get(rakenne);
	// }
	// kumulatiivinen_summa += summa;
	// tilastot.put("summa", summa);
	// tilastot.put("kumulatiivinen_summa", kumulatiivinen_summa);
	// data_viikoittain.add(tilastot);
	// }
	// return data_viikoittain;
	// }

	public static Comparator<Tilaussarja_wrapper> sarjavertailu = new Comparator<Tilaussarja_wrapper>() {
		public int compare(Tilaussarja_wrapper t1, Tilaussarja_wrapper t2) {

			int tulos = 0;
			tulos = t1.getSarjan_nimi().toLowerCase().compareTo(
					t2.getSarjan_nimi().toLowerCase());

			return tulos;
		}
	};

	public List<Tilaussarja_wrapper> ovilista(
			HashMap<String, Tilaussarja_wrapper> map) {
		List<Tilaussarja_wrapper> lista = new Vector<Tilaussarja_wrapper>();
		lista.addAll(map.values());
		Collections.sort(lista, sarjavertailu);
		return lista;
	}

	public static HashMap<String, Tilaussarja_wrapper> suodata_ovet(
			HashMap<String, Tilaussarja_wrapper> data, String viikko,
			String rakenne, boolean vain_rasti) {

		Calendar taman_viikon_ma = Calendar.getInstance();
		taman_viikon_ma.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
		taman_viikon_ma.set(Calendar.HOUR_OF_DAY, 0);
		taman_viikon_ma.set(Calendar.MINUTE, 0);
		taman_viikon_ma.set(Calendar.SECOND, 0);
		taman_viikon_ma.set(Calendar.MINUTE, 0);
		HashMap<String, Tilaussarja_wrapper> suodatettu_data = new HashMap<String, Tilaussarja_wrapper>();
		if (viikko != null) {
			for (String tilausid : data.keySet()) {
				Tilaussarja_wrapper tsw = data.get(tilausid);
				boolean rakenne_ok = false;
				if ("Kaikki".equals(rakenne)) {
					rakenne_ok = true;
				}
//				if (tsw.getTilaussisalto().getHdf_norja() > 0
//						&& "hdf- norja".equals(rakenne)) {
//					rakenne_ok = true;
//				}
				if ((tsw.getTilaussisalto().getHdf() > 0 || tsw.getTilaussisalto().getHdf_norja() > 0)
						&& "hdf".equals(rakenne)) {
					rakenne_ok = true;
				}
				if (tsw.getTilaussisalto().getPoa() > 0
						&& "poa".equals(rakenne)) {
					rakenne_ok = true;
				}
				if (tsw.getTilaussisalto().getPaneeli() > 0
						&& "paneeli".equals(rakenne)) {
					rakenne_ok = true;
				}
				if (tsw.getTilaussisalto().getMuut() > 0
						&& "muut".equals(rakenne)) {
					rakenne_ok = true;
				}
				String verrokkiviikko = tsw.getToimitusviikko();
				String verrokkivuosi = tsw.getToimitusvuosi();
				// String verrokkiviikko = tsw.getTuotantoviikko();
				// String verrokkivuosi = tsw.getTuotantovuosi();
				if (vain_rasti && viikko.equals(verrokkiviikko) && rakenne_ok) {
					Calendar pvmcal = Calendar.getInstance();
					try {
						pvmcal.set(Calendar.YEAR, Integer
								.parseInt(verrokkivuosi));
						pvmcal.set(Calendar.WEEK_OF_YEAR, Integer
								.parseInt(verrokkiviikko));
						if (pvmcal.before(taman_viikon_ma)) {
							suodatettu_data.put(tilausid, tsw);
						}
					} catch (Exception e) {
					}
				} else if (viikko.equals(verrokkiviikko) && rakenne_ok) {
					suodatettu_data.put(tilausid, tsw);
				}
			}
		}
		return suodatettu_data;
	}

	public static HashMap<String, Tilaussarja_wrapper> suodata_ovet_rasti(
			HashMap<String, Tilaussarja_wrapper> data, String viikko,
			String rakenne) {
		return Tilauskanta.suodata_ovet(data, viikko, rakenne, true);
	}

	public static HashMap<String, Tilaussarja_wrapper> suodata_ovet(
			HashMap<String, Tilaussarja_wrapper> data, String viikko,
			String rakenne) {
		return Tilauskanta.suodata_ovet(data, viikko, rakenne, false);
	}

	public static HashMap<String, Tilaussarja_wrapper> suodata_ovet2(
			HashMap<String, Tilaussarja_wrapper> data, String viikko,
			String rakenne) {
		HashMap<String, Tilaussarja_wrapper> suodatettu_data = new HashMap<String, Tilaussarja_wrapper>();
		if (viikko != null) {
			for (String tilausid : data.keySet()) {
				Tilaussarja_wrapper tsw = data.get(tilausid);
				boolean rakenne_ok = false;
				if ("Kaikki".equals(rakenne)) {
					rakenne_ok = true;
				}
//				if (tsw.getTilaussisalto().getHdf_norja() > 0
//						&& "hdf- norja".equals(rakenne)) {
//					rakenne_ok = true;
//				}
				if ((tsw.getTilaussisalto().getHdf() > 0 || tsw.getTilaussisalto().getHdf_norja() > 0)
						&& "hdf".equals(rakenne)) {
					rakenne_ok = true;
				}
				if (tsw.getTilaussisalto().getPoa() > 0
						&& "poa".equals(rakenne)) {
					rakenne_ok = true;
				}
				if (tsw.getTilaussisalto().getPaneeli() > 0
						&& "paneeli".equals(rakenne)) {
					rakenne_ok = true;
				}
				if (tsw.getTilaussisalto().getMuut() > 0
						&& "muut".equals(rakenne)) {
					rakenne_ok = true;
				}
				if (viikko.equals(tsw.getTuotantoviikko()) && rakenne_ok) {
					// if(tsw.getSarjan_nimi().toLowerCase().contains("cimec 46 sarja 4")){
					// System.out.println(viikko + "-" + rakenne_ok + " - " +
					// tsw.getTuotantoviikko());
					// }
					suodatettu_data.put(tilausid, tsw);
				}
				// else {
				// Tilaussarja_wrapper tsw_tyhja = new Tilaussarja_wrapper();
				// tsw_tyhja.setTilaussisalto(new Tilaussisalto());
				// suodatettu_data.put(tilausid, tsw_tyhja);
				// }
			}
		}
		return suodatettu_data;
	}

	public static void tallenna_viikon_kuormitustilanne(
			HashMap<String, Tilaussarja_wrapper> data) {
		Basics basics = new Basics();
		Document doc = null;
		Document vanha_doc = null;
		View view = null;
		View view2 = null;
		View view3 = null;
		Database db = null;
		Database db2 = null;
		DocumentCollection dc = null;
		try {
			db = basics.getSession().getDatabase("",
					"paivittaisraportointi.nsf");
			view = db.getView("viikkokuormitustuotannossa");
			String viikko = Integer.toString(Calendar.getInstance().get(
					Calendar.WEEK_OF_YEAR));
			String vuosi = Integer.toString(Calendar.getInstance().get(
					Calendar.YEAR));
			data = Tilauskanta.suodata_ovet2(data, viikko, "Kaikki");
			LinkedHashMap<String, Double> data_rakenteittain = Tilauskanta
					.hae_tilastot(data);
			LinkedHashMap<String, Integer> kapasiteetit = Tilauskanta
					.hae_kapasiteetti(viikko, vuosi);
			for (String ovityyppi : data_rakenteittain.keySet()) {
				double kuormitus = data_rakenteittain.get(ovityyppi);
				Integer kapasiteetti = kapasiteetit
						.get(ovityyppi.toLowerCase());
				if (kapasiteetti == null) {
					kapasiteetti = 0;
				}
				vanha_doc = view.getDocumentByKey(ovityyppi, true);
				if (vanha_doc != null) {
					vanha_doc.replaceItemValue("kuormitus", kuormitus);
					vanha_doc.replaceItemValue("kapasiteetti", kapasiteetti);
					vanha_doc.save();
				} else {
					doc = db.createDocument();
					doc.replaceItemValue("form", "viikkokuormitustuotannossa");
					doc.replaceItemValue("ovityyppi", ovityyppi);
					doc.replaceItemValue("kuormitus", kuormitus);
					doc.replaceItemValue("kapasiteetti", kapasiteetti);
					doc.computeWithForm(false, false);
					doc.save();
				}
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(doc, dc, vanha_doc, view, view2, view3, db, db2);
	}

	public HashMap<String, Tilaussarja_wrapper> suodata_ovet3(
			HashMap<String, Tilaussarja_wrapper> data, String viikko,
			String paiva, String rakenne) {
		HashMap<String, Tilaussarja_wrapper> suodatettu_data = new HashMap<String, Tilaussarja_wrapper>();
		if (viikko != null) {
			for (String tilausid : data.keySet()) {
				Tilaussarja_wrapper tsw = data.get(tilausid);
				boolean rakenne_ok = false;
				if ("Kaikki".equals(rakenne)) {
					rakenne_ok = true;
				}
//				if (tsw.getTilaussisalto().getHdf_norja() > 0
//						&& "hdf- norja".equals(rakenne)) {
//					rakenne_ok = true;
//				}
				if ((tsw.getTilaussisalto().getHdf() > 0 || tsw.getTilaussisalto().getHdf_norja() > 0)
						&& "hdf".equals(rakenne)) {
					rakenne_ok = true;
				}
				if (tsw.getTilaussisalto().getPoa() > 0
						&& "poa".equals(rakenne)) {
					rakenne_ok = true;
				}
				if (tsw.getTilaussisalto().getPaneeli() > 0
						&& "paneeli".equals(rakenne)) {
					rakenne_ok = true;
				}
				if (tsw.getTilaussisalto().getMuut() > 0
						&& "muut".equals(rakenne)) {
					rakenne_ok = true;
				}
				if (viikko.equals(tsw.getTuotantoviikko())
						&& paiva.equals(tsw.getTuotantopaiva()) && rakenne_ok) {
					suodatettu_data.put(tilausid, tsw);
				} else {
					Tilaussarja_wrapper tsw_tyhja = new Tilaussarja_wrapper();
					tsw_tyhja.setTilaussisalto(new Tilaussisalto());
					suodatettu_data.put(tilausid, tsw_tyhja);
				}
			}
		}
		return suodatettu_data;
	}

	public void siirra_viikon_tilaukset_tuotantoon(
			HashMap<String, Tilaussarja_wrapper> data) {
		Basics basics = new Basics();
		Database ovihallinta_db = null;
		Database liitehallinta_db = null;
		View tilauksenovet = null;
		View tyotByTilaussarjaid = null;
		View tilaussarjatByTilaussarjaID = null;
		View tilauksetbytilausid = null;
		Document tilausdoc = null;
		Document tilaussarjadoc = null;
		List<String> tilausidt = new Vector<String>();
		List<Tilaussarja_wrapper> tilaussarjat = new Vector<Tilaussarja_wrapper>();
		tilaussarjat.addAll(data.values());

		// System.out.println(data.keySet().size());
		int len = 0;
		for (String key : data.keySet()) {
			len = data.get(key).getTilausidt().size();
			if (len > 0) {
				// System.out.println(key + ": " + len);
				for (String tilausid : data.get(key).getTilausidt()) {
					if (!tilausidt.contains(tilausid)) {
						tilausidt.add(tilausid);
					}
				}
			}
			Tilaussarja ts = this.getTilaussarjatByTilaussarjaid().get(key);
			if (ts != null) {
				for (int i = 0; i < ts.getTilat().size(); ++i) {
					ts.getTilat().set(i, "Tuotannossa");
				}
			}
		}
		// System.out.println(tilausidt.size());
		// for(String tilaussarjaid: data.keySet()){
		// System.out.println("tilaussarjaid: " + tilaussarjaid);
		// Tilaussarja_wrapper tsw = data.get(tilaussarjaid);
		// for(String tilausid: tsw.getTilausidt()){
		// if(!tilausidt.contains(tilausid)){
		// tilausidt.add(tilausid);
		// }
		// }
		// }
		// System.out.println(tilausidt.size());
		try {
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm");
			Session session = basics.getSession();
			ovihallinta_db = session.getDatabase("", "edux/ovihallinta.nsf");
			// ovihallinta_db = basics.getSession().getDatabase("",
			// "edux/ovihallinta.nsf");
			// if (!basics.getDatabase().getFilePath().contains("template")
			// && !basics.getDatabase().getFilePath().contains(
			// "ovikehitys")) {
			tilauksetbytilausid = ovihallinta_db
					.getView("(tilauksetbyTilausID)");
			for (String tilausid : tilausidt) {
				tilausdoc = tilauksetbytilausid
						.getDocumentByKey(tilausid, true);
				// System.out.println(tilausid + " - " + tilausdoc);
				if (tilausdoc != null) {
					String tila = tilausdoc.getItemValueString("tila");
					// if ("Tilausvahvistus".equals(tila)) {
					tilausdoc.replaceItemValue("tila", "Tuotannossa");
					// tilausdoc.save();

					String tilausnumero = tilausdoc
							.getItemValueString("tilausnumero");
					String kenttanimi = "historia";
					String stringValue = tilausdoc.getItemValueString(
							kenttanimi).trim();
					List<String> list = tilausdoc.getItemValue(kenttanimi);
					if (list.size() == 0) {
						if (!"".equals(stringValue)) {
							list.add(stringValue);
						}
					}
					String pvm = sdf.format(Calendar.getInstance().getTime());
					String kuittaaja = session.createName(
							session.getEffectiveUserName()).getCommon();
					String historiarivi = pvm + ": " + kuittaaja
							+ ": Tila -> Tuotannossa";
					list.add(historiarivi);
					// System.out.println(tilausnumero + ": " +
					// historiarivi);
					tilausdoc.replaceItemValue(kenttanimi, list);
					tilausdoc.replaceItemValue("tuotantoonsiirtotapa",
							"kuormitustyokalu");
					if (production) {
						tilausdoc.save();
					}
					// }
				}
				// }
				// }
			}

			liitehallinta_db = new Basics().getSession().getDatabase("",
					"tuotannon_ohjaus.nsf");
			tilaussarjatByTilaussarjaID = liitehallinta_db
					.getView("TilaussarjatByTilaussarjaID");
			for (Tilaussarja_wrapper tsw : data.values()) {
				tilaussarjadoc = tilaussarjatByTilaussarjaID.getDocumentByKey(
						tsw.getTilaussarjaid(), true);
				if (tilaussarjadoc != null) {
					tilaussarjadoc.replaceItemValue("lukittu_tuotantoviikko",
							tsw.getToimitusviikko());
					tilaussarjadoc.replaceItemValue("lukittu_tuotantovuosi",
							tsw.getToimitusvuosi());
					tilaussarjadoc.replaceItemValue("toivottu_tuotantopaiva",
							tsw.getTuotantopaiva());
					tilaussarjadoc.save();
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(tilausdoc, tilaussarjadoc,
				tilaussarjatByTilaussarjaID, tyotByTilaussarjaid,
				tilauksenovet, tilauksetbytilausid, ovihallinta_db,
				liitehallinta_db);
		this.luo_tilaussarjojen_tyot(tilaussarjat);
	}

	private void lukitse_tilaussarja(Tilaussarja_wrapper tsw,
			View tilaussarjahaku) {
		try {
			// System.out.println("lukitse_tilaussarja3");
			Document tsdoc = tilaussarjahaku.getDocumentByKey(tsw
					.getTilaussarjaid(), true);
			if (tsdoc != null) {
				tsdoc.replaceItemValue("lukittu_tuotantoviikko", tsw
						.getTuotantoviikko());
				tsdoc.replaceItemValue("lukittu_tuotantovuosi", tsw
						.getTuotantovuosi());
				tsdoc.replaceItemValue("toivottu_tuotantopaiva", tsw
						.getTuotantopaiva());
				tsdoc.save();
				Tilaussarja ts = this.getTilaussarjatByTilaussarjaid().get(
						tsw.getTilaussarjaid());
				if (ts != null) {
					ts.setLukittu_tuotantoviikko(tsw.getTuotantoviikko());
					ts.setLukittu_tuotantovuosi(ts.getLukittu_tuotantovuosi());
					ts.setToivottu_tuotantopaiva(tsw.getTuotantopaiva());
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void luo_tilaussarjojen_tyot(List<Tilaussarja_wrapper> tilaussarjat) {
		// System.out.println("luo_tilaussarjojen_tyot");
		Database aikatauludb = null;
		Database liitehallintadb = null;
		Database db = null;
		View ovetbyTilaussarjaID = null;
		Document ovidoc = null;
		Document next_doc = null;
		Document tilausdoc = null;
		Basics basics = new Basics();
		View nimihaku = null;
		View tilaushaku = null;
		View mallihaku = null;
		View TyotbyOviID = null;
		View tilaussarjahaku = null;
		try {
			Aikatauluhallinta ath = new Aikatauluhallinta();
			Session session = new Basics().getSession();
			db = basics.getDatabase();
			if (production) {
				db = session.getDatabase("", "edux/tuotanto.nsf");
			}
			TyotbyOviID = db.getView("TyotbyOviID");
			TyotbyOviID.setAutoUpdate(false);
			aikatauludb = session.getDatabase("", "Edux/ovihallinta.nsf");
			liitehallintadb = session.getDatabase("", "tuotannon_ohjaus.nsf");
			ovetbyTilaussarjaID = aikatauludb.getView("(ovetbyTilaussarjaID)");
			ovetbyTilaussarjaID.setAutoUpdate(false);
			nimihaku = aikatauludb.getView("(valintanimihaku)");
			nimihaku.setAutoUpdate(false);
			tilaushaku = aikatauludb.getView("(tilauksetbyTilausID)");
			tilaushaku.setAutoUpdate(false);
			mallihaku = aikatauludb.getView("(talomallitByTalomalliID)");
			mallihaku.setAutoUpdate(false);
			tilaussarjahaku = liitehallintadb
					.getView("TilaussarjatByTilaussarjaID");
			tilaussarjahaku.setAutoUpdate(false);
			// System.out.println("tilaushaku: " + tilaushaku);
			// System.out.println("nimihaku: " + nimihaku);
			// System.out.println("mallihaku: " + mallihaku);
			// System.out.println("TyotbyOviID: " + TyotbyOviID);
			// System.out.println("ovetbyTilaussarjaID: " +
			// ovetbyTilaussarjaID);
			for (Tilaussarja_wrapper tsw : tilaussarjat) {
				// tsw.setTuotantoviikko_lukittu(true);
				// System.out.println(tsw.getSarjan_nimi() +
				// " tsw.getTilaussarjaid(): " +tsw.getTilaussarjaid());
				if (tsw.getTilaussarjaid() != null) {
					this.luo_tilaussarjan_tyot(ath, tsw, session, db,
							ovetbyTilaussarjaID, TyotbyOviID, tilaushaku,
							nimihaku, mallihaku);
					this.lukitse_tilaussarja(tsw, tilaussarjahaku);
				}
				// break;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(tilausdoc, ovidoc, next_doc, tilaussarjahaku,
				ovetbyTilaussarjaID, nimihaku, mallihaku, tilaushaku,
				aikatauludb, liitehallintadb, db);
	}

	public List<String> hae_viikkolista_kuvaajaan_rasti() {
		List<String> viikkolista = new Vector<String>();
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DATE, -7 * 16);
		for (int i = 0; i < 16; ++i) {
			cal.add(Calendar.DATE, 7);
			viikkolista.add(Integer.toString(cal.get(Calendar.WEEK_OF_YEAR))
					+ "/" + Integer.toString(cal.get(Calendar.YEAR)));
		}
		return viikkolista;
	}

	public List<String> hae_viikkolista_kuvaajaan() {
		List<String> viikkolista = new Vector<String>();
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DATE, -7 * 8);
		for (int i = 0; i < 16; ++i) {
			cal.add(Calendar.DATE, 7);
			viikkolista.add(Integer.toString(cal.get(Calendar.WEEK_OF_YEAR))
					+ "/" + Integer.toString(cal.get(Calendar.YEAR)));
		}
		return viikkolista;
	}

	public List<String> hae_viikkolista_kuvaajaan3() {
		List<String> viikkolista = new Vector<String>();
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DATE, -7 * 1);
		for (int i = 0; i < 8; ++i) {
			cal.add(Calendar.DATE, 7);
			viikkolista.add(Integer.toString(cal.get(Calendar.WEEK_OF_YEAR))
					+ "/" + Integer.toString(cal.get(Calendar.YEAR)));
		}
		return viikkolista;
	}

	public List<String> hae_viikkolista_kuvaajaan2() {
		List<String> viikkolista = new Vector<String>();
		Calendar cal = Calendar.getInstance();
		viikkolista.add(Integer.toString(cal.get(Calendar.WEEK_OF_YEAR)));
		return viikkolista;
	}

	public List<HashMap<String, Tilaussarja_wrapper>> ovet_rakenteittain2(
			View tilauksenovet, View drivekohteet3) {
		List<HashMap<String, Tilaussarja_wrapper>> data = new Vector<HashMap<String, Tilaussarja_wrapper>>();
		List<HashMap<String, Tilaussarja_wrapper>> data2 = new Vector<HashMap<String, Tilaussarja_wrapper>>();
		HashMap<String, Tilaussarja_wrapper> ovet_rakenteittain2 = new HashMap<String, Tilaussarja_wrapper>();
		HashMap<String, Tilaussarja_wrapper> ovet_rakenteittain_totals = new HashMap<String, Tilaussarja_wrapper>();
		data.add(ovet_rakenteittain2);
		data.add(ovet_rakenteittain_totals);
		ViewEntryCollection vec = null;
		ViewEntry ve = null;
		ViewEntry next_ve = null;
		Document doc = null;
		View view2 = null;
		Database db = null;
		int counter = 2;
//		long start = System.nanoTime();
		try {
			db = new Basics().getSession().getDatabase("", "Edux/tuotanto.nsf");
			view2 = db.getView("lavasijoitusbyoviid");
			vec = drivekohteet3.getAllEntries();
			// System.out.println("vec: " + vec.getCount());
			ve = vec.getFirstEntry();
			while (ve != null) {
				if (ve.isDocument()) {
					doc = ve.getDocument();
					boolean totals = true;
					// Tilaussisalto_wrapper tsw = new Tilaussisalto_wrapper();
					String tilausid = doc.getItemValueString("tilausid");
					String tila = doc.getItemValueString("tila");
					if (totals) {
						if ("toimitettu".equals(tila.toLowerCase())) {
							totals = false;
						}
						if ("valmis".equals(tila.toLowerCase())) {
							totals = false;
						}
					}
					if ("Tilausvahvistus".equals(tila) && counter > 0) {
						// System.out.println("hep!");
						counter--;

					}
					Double kauppasumma = doc.getItemValueDouble("kauppasumma");
					String toimitusviikko = doc
							.getItemValueString("toimitusviikko");
					String toimitusvuosi = doc
							.getItemValueString("toimitusvuosi");
					String merkki = doc.getItemValueString("merkki");
					String yhteyshenkilo = doc
							.getItemValueString("yhteyshenkilo");
					String tilausnumero = doc
							.getItemValueString("Tilausnumero");
					String tilausnumero_vienti = doc
							.getItemValueString("Tilausnumero_vienti");
					String tuotannon_tila = doc
							.getItemValueString("tuotannon_tila");
					String tuotantoonsiirtotapa = doc
							.getItemValueString("tuotantoonsiirtotapa");
					String luvattuviikko = doc
							.getItemValueString("luvattuviikko");
					String luvattupaiva = doc
							.getItemValueString("luvattupaiva");
					// if(!"kuormitustyokalu".equals(tuotantoonsiirtotapa) &&
					// "Tuotannossa".equals(tila)){
					// tila = "Ennen 16.11.2022 tuotantoon siirretty";
					// }
					if (!"kuormitustyokalu".equals(tuotantoonsiirtotapa)) {
						tila = "Tilausvahvistus";
					}
					if (!"".equals(tilausnumero_vienti)) {
						tilausnumero = tilausnumero_vienti;
					}
					if (!"".equals(toimitusviikko) && toimitusviikko != null) {
						try {
							// toimitusviikon ja vuoden täytyy olla
							// numerouodossa
							Integer.parseInt(toimitusviikko);
							Integer.parseInt(toimitusvuosi);
							// if(!"".equals(toimitusvuosi) && toimitusvuosi !=
							// null){
							this.ovet_rakenteittain(luvattupaiva,
									luvattuviikko, tila, tilausid,
									tilauksenovet, view2, toimitusviikko,
									toimitusvuosi, tilausnumero);
							// }
						} catch (Exception e) {
							// e.printStackTrace();
						}
					}
					// tsw.setTilaussisalto(this.ovet_rakenteittain(tilausid,
					// tilauksenovet, view2));
					// tsw.setTila(tila);
					// tsw.setToimitusviikko(toimitusviikko);
					// tsw.setMerkki(merkki);
					// tsw.setKauppasumma(kauppasumma);
					// tsw.setYhteyshenkilo(yhteyshenkilo);
					// tsw.setTilausnumero(tilausnumero);
					// tsw.setTuotannon_tila(tuotannon_tila);
					// ovet_rakenteittain2.put(tilausid, tsw);
					// if (totals) {
					// ovet_rakenteittain_totals.put(tilausid, tsw);
					// }

				}
				next_ve = vec.getNextEntry(ve);
				ve.recycle();
				ve = next_ve;
			}

			int printlimit = 2;
			for (String tilaussarjaid : this.getOvetbytilaussarjaid().keySet()) {
				Tilaussarja tss = this.getTilaussarjatByTilaussarjaid().get(
						tilaussarjaid);
				if (tss != null) {
					List<Tilaussisalto> tilaussarjan_ovet = this
							.getOvetbytilaussarjaid().get(tilaussarjaid);
					if (tilaussarjan_ovet.size() > 0) {
						printlimit -= 1;
						for (Tilaussisalto ts : tilaussarjan_ovet) {
							Tilaussarja_wrapper tsw = data.get(0).get(
									tilaussarjaid);
							if (tsw == null) {
								tsw = new Tilaussarja_wrapper();
							}
							Tilaussisalto ts2 = tsw.getTilaussisalto();
							if (ts2 == null) {
								ts2 = new Tilaussisalto();
							}
							if (!tsw.getTilausidt().contains(ts.getTilausid())) {
								tsw.getTilausidt().add(ts.getTilausid());
							}
							if (!tsw.getTilausnumerot().contains(
									ts.getTilausnumero())) {
								tsw.getTilausnumerot()
										.add(ts.getTilausnumero());
							}
							// if(printlimit > 0){
							// System.out.println(ts.getTilausid() + " - " +
							// tsw.getTilausidt().size());
							// }
							// System.out.println("tsw.getTilausidt(): " +
							// tsw.getTilausidt().size());
							tsw.setKiireellinen(tss.getKiireellinen());
							tsw.setKokoonpanotyopiste(tss
									.getKokoonpanotyopiste());
							ts2.setHdf_norja(ts2.getHdf_norja() + ts.getHdf_norja());
//							if("37755".equals(ts2.getTilausnumero())){
//								System.out.println(ts2.get);
//							}
							ts2.setHdf_lavoitettu_norja(ts2.getHdf_lavoitettu_norja()
									+ ts.getHdf_lavoitettu_norja());
							ts2.setHdf(ts2.getHdf() + ts.getHdf());
							ts2.setHdf_lavoitettu(ts2.getHdf_lavoitettu()
									+ ts.getHdf_lavoitettu());
							ts2.setMuut(ts2.getMuut() + ts.getMuut());
							ts2.setMuut_lavoitettu(ts2.getMuut_lavoitettu()
									+ ts.getMuut_lavoitettu());
							ts2.setPaneeli(ts2.getPaneeli() + ts.getPaneeli());
							ts2.setPaneeli_lavoitettu(ts2
									.getPaneeli_lavoitettu()
									+ ts.getPaneeli_lavoitettu());
							ts2.setPoa(ts2.getPoa() + ts.getPoa());
							ts2.setPoa_lavoitettu(ts2.getPoa_lavoitettu()
									+ ts.getPoa_lavoitettu());
							tsw.setTilaussisalto(ts2);
							// tsw.setToimitusviikko(ts.getToimitusviikko());
							// tsw.setToimitusvuosi(ts.getToimitusvuosi());
							// tsw.setTuotantoviikko(ts.getToimitusviikko());
							// tsw.setTuotantovuosi(ts.getToimitusvuosi());

							String toimitusviikkojavuosi = ts
									.getToimitusviikko()
									+ "/" + ts.getToimitusvuosi();
							if (!tsw.getToimitusviikot().contains(
									toimitusviikkojavuosi)) {
								tsw.getToimitusviikot().add(
										toimitusviikkojavuosi);
							}
							// if (tss.getLukittu_tuotantoviikko() == null ||
							// "".equals(tss.getLukittu_tuotantoviikko())){
							String luvattuviikkojapaiva = "";
							if (!"".equals(ts.getLuvattuviikko())
									&& ts.getLuvattuviikko() != null) {
								luvattuviikkojapaiva = ts.getTilausnumero()
										+ ": luvattu "
										+ ts.getLuvattuviikko().toLowerCase();
							}
							// if(!"".equals(ts.getLuvattupaiva()) &&
							// ts.getLuvattupaiva() != null){
							// luvattuviikkojapaiva = ts.getTilausnumero() +
							// ": luvattu " + ts.getLuvattuviikko() + " (" +
							// ts.getLuvattupaiva() + ")";
							//									
							// }
							if (!tsw.getLuvatut_viikot().contains(
									luvattuviikkojapaiva)) {
								if (!"".equals(luvattuviikkojapaiva.trim())) {
									tsw.getLuvatut_viikot().add(
											luvattuviikkojapaiva);
								}
							}
							// }
							tsw.setTuotantopaiva(tss
									.getToivottu_tuotantopaiva());
							int koko = (int) (ts2.getHdf_norja() + ts2.getHdf() + ts2.getMuut()
									+ ts2.getPaneeli() + ts2.getPoa());
							tsw.setSarjan_nimi(tss.getNimi() + "  (" + koko
									+ ")");
							tsw.setTilaussarjaid(tilaussarjaid);
							// if (ts.getToimitusviikko() != null &&
							// !"".equals(ts.getToimitusviikko())) {
							if (tss.getLukittu_tuotantoviikko() != null
									&& !"".equals(tss
											.getLukittu_tuotantoviikko())) {
								tsw.setTuotantoviikko(tss
										.getLukittu_tuotantoviikko());
								tsw.setTuotantovuosi(tss
										.getLukittu_tuotantovuosi());
								tsw.setTuotantoviikko_lukittu(true);
							}
							tsw.setTuotantoviikkovalinta(tsw
									.getTuotantoviikko()
									+ "/" + tsw.getTuotantovuosi());
							data.get(0).put(tilaussarjaid, tsw);
							// }
						}
					}
				}
			}
			int printlimit2 = 10;
			for (HashMap<String, Tilaussarja_wrapper> tswmap : data) {
				HashMap<String, Tilaussarja_wrapper> tswmap2 = new HashMap<String, Tilaussarja_wrapper>();
				for (String key : tswmap.keySet()) {
					Tilaussarja_wrapper tsw = tswmap.get(key);

					// Haetaan toimitusviikko ja vuosi luvattuviikko-kentän
					// perusteella ensin
					List<String> luvattuviikkojavuosi = this
							.luvattu_viikko_ja_vuosi(tsw, tsw
									.getLuvatut_viikot().size() > 4);
					if (luvattuviikkojavuosi.size() > 0) {
						String viikko2 = luvattuviikkojavuosi.get(0);
						String vuosi2 = luvattuviikkojavuosi.get(1);
						tsw.setToimitusviikko(viikko2);
						tsw.setToimitusvuosi(vuosi2);
						if (tsw.getTuotantoviikko() == null) {
							tsw.setTuotantoviikko(viikko2);
							tsw.setTuotantovuosi(vuosi2);
						}
					}

					// Jos ei löydy niin haetaan toimitusviikko ja vuosi omista
					// kentistään
					if (tsw.getToimitusviikko() == null) {
						List<String> toimitusviikkojavuosi = this
								.toimitusviikko_ja_vuosi(tsw);
						// if(toimitusviikkojavuosi.size() > 1){
						// System.out.println(tsw.getSarjan_nimi());
						// }
						if (toimitusviikkojavuosi.size() > 0) {
							String viikko = toimitusviikkojavuosi.get(0);
							String vuosi = toimitusviikkojavuosi.get(1);
							tsw.setToimitusviikko(viikko);
							tsw.setToimitusvuosi(vuosi);
							if (tsw.getTuotantoviikko() == null) {
								tsw.setTuotantoviikko(viikko);
								tsw.setTuotantovuosi(vuosi);
							}
						}
					}
					Collections.sort(tsw.getTilausnumerot());
					Collections.sort(tsw.getLuvatut_viikot());
					tswmap2.put(key, tsw);
				}
				data2.add(tswmap2);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		long end = System.nanoTime();
		Basics.incinerate(doc, ve, next_ve, vec);
		return data2;
	}
	
	public long get_nano_time(){
		return System.nanoTime();
	}
	
	public void print_elapsed_time(long time1, long time2, String name){
		System.out.println(name);
		System.out.println((time2-time1)/1000000);
	}

	public List<String> toimitusviikko_ja_vuosi(Tilaussarja_wrapper tsw) {
		List<String> v = new Vector<String>();
		try {
			Calendar aikaisin = null;
			for (String tvv : tsw.getToimitusviikot()) {
				int viikko = Integer.parseInt(tvv
						.substring(0, tvv.indexOf("/")));
				int vuosi = Integer.parseInt(tvv.substring(
						tvv.indexOf("/") + 1, tvv.length()));
				// if(print){
				// System.out.println(viikko + "/" + vuosi);
				// }
				Calendar cal = Calendar.getInstance();
				cal.set(Calendar.YEAR, vuosi);
				cal.set(Calendar.WEEK_OF_YEAR, viikko);
				if (cal.before(aikaisin) || aikaisin == null) {
					aikaisin = cal;
				}
			}
			// if(print){
			// System.out.println(aikaisin);
			// }
			if (aikaisin != null) {
				String viikko = Integer.toString(aikaisin
						.get(Calendar.WEEK_OF_YEAR));
				String vuosi = Integer.toString(aikaisin.get(Calendar.YEAR));
				v.add(viikko);
				v.add(vuosi);
			}
			// if(print){
			// System.out.println(v.size());
			// }
		} catch (Exception e) {
			e.printStackTrace();
		}
		return v;
	}

	public List<String> luvattu_viikko_ja_vuosi(Tilaussarja_wrapper tsw,
			boolean print) {
		List<String> v = new Vector<String>();
		Calendar aikaisin = null;
		for (String luvattu_viikko : tsw.getLuvatut_viikot()) {
			Calendar cal = Calendar.getInstance();
			cal.add(Calendar.DATE, -7 * 20);
			// if(print){
			// System.out.println("1: " + luvattu_viikko);
			// }
			luvattu_viikko = luvattu_viikko.toLowerCase();
			luvattu_viikko = luvattu_viikko.substring(luvattu_viikko
					.indexOf("viikko"), luvattu_viikko.length());
			luvattu_viikko = luvattu_viikko.replace("viikko", "");
			luvattu_viikko = luvattu_viikko.trim();
			// if(print){
			// System.out.println(luvattu_viikko);
			// }
			for (int i = 0; i < 50; ++i) {
				cal.add(Calendar.DATE, 7);
				String viikko = Integer
						.toString(cal.get(Calendar.WEEK_OF_YEAR));
				String vuosi = Integer.toString(cal.get(Calendar.YEAR));
				if (viikko.length() < 2) {
					viikko = "0" + viikko;
				}
				if (luvattu_viikko.equals(viikko)) {
					// if(print){
					// System.out.println(luvattu_viikko + "/" + vuosi);
					// }
					if (cal.before(aikaisin) || aikaisin == null) {
						// if(print){
						// System.out.println(luvattu_viikko + "/" + vuosi);
						// }
						aikaisin = cal;
					}
					break;
				}
			}
		}
		if (aikaisin != null) {
			String viikko = Integer.toString(aikaisin
					.get(Calendar.WEEK_OF_YEAR));
			String vuosi = Integer.toString(aikaisin.get(Calendar.YEAR));
			v.add(viikko);
			v.add(vuosi);
		}
		// if(print){
		// System.out.println(v);
		// }
		return v;
	}

	public List<String> hae_tilausidlista(
			HashMap<String, List<Tilaussisalto>> ovet_rakenteittain2) {
		List<String> tilausidlista = new Vector<String>();
		tilausidlista.addAll(ovet_rakenteittain2.keySet());
		return tilausidlista;
	}

	private void ovet_rakenteittain(String luvattupaiva, String luvattuviikko,
			String tila, String tilausid, View tilauksenovet,
			View lavasijoitusbyoviid, String toimitusviikko,
			String toimitusvuosi, String tilausnumero) {
		// System.out.println("ovet_rakenteittain1() - tilausid: " + tilausid);
		DocumentCollection dc = null;
		Document doc = null;
		Document next_doc = null;
		List<String> poaovirakenteet = new Vector<String>();
		// SA-poa
		poaovirakenteet.add("56353B728FA70D49C2257FF100330527");
		// UA-poa
		poaovirakenteet.add("026D1B4688714B62C2257FF10033341F");
		try {
			dc = tilauksenovet.getAllDocumentsByKey(tilausid, true);
			doc = dc.getFirstDocument();
			while (doc != null) {
				Tilaussisalto tilaussisalto = new Tilaussisalto();
				tilaussisalto.setLuvattupaiva(luvattupaiva);
				tilaussisalto.setLuvattuviikko(luvattuviikko);
				tilaussisalto.setToimitusviikko(toimitusviikko);
				tilaussisalto.setToimitusvuosi(toimitusvuosi);
				tilaussisalto.setTilausid(tilausid);
				tilaussisalto.setTilausnumero(tilausnumero);
				String oviluokka = doc.getItemValueString("oviluokka");
				int nro = doc.getItemValueInteger("nro");
				tilaussisalto.setNro(Integer.toString(nro));
				String ovityyppi = doc.getItemValueString("ovityyppi");
				String oviid = doc.getItemValueString("oviid");
				String varustetilaus = doc.getItemValueString("varustetilaus");
				String varastotilaus = doc.getItemValueString("varastotilaus");
				// Varustetilauksia ja varastotilauksia ei kuormiteta
				if(!"varustetilaus".equals(varustetilaus)
						&& !"varastotilaus".equals(varastotilaus)){
					tilaussisalto.setOviid(oviid);
					int lavoitettu = lavasijoitusbyoviid.getAllDocumentsByKey(
							oviid, true).getCount();
					// System.out.println(rakenne + " - " + oviluokka + " - " +
					// ovityyppi);
					double kpl = doc.getItemValueDouble("kpl");
					// if (poaovirakenteet.contains(rakenne)) {
					if ("Viennin ovet".equals(oviluokka)) {
					    tilaussisalto.setHdf(tilaussisalto.getHdf() + kpl);
					    // Toimitettu ja Valmis tiloissa näytetään kaikki valmiina
					    // koska viennin ovia ei lavoiteta
					    if ("Toimitettu".equals(tila) || "Valmis".equals(tila)) {
					        tilaussisalto.setHdf_lavoitettu(tilaussisalto.getHdf_lavoitettu() + kpl);
					    } else {
					        tilaussisalto.setHdf_lavoitettu(tilaussisalto.getHdf_lavoitettu() + lavoitettu);
					    }
					}
					else if ("Alumiinipintaiset".equals(ovityyppi)) {
						tilaussisalto.setPoa(tilaussisalto.getPoa() + kpl);
						tilaussisalto.setPoa_lavoitettu(tilaussisalto
								.getPoa_lavoitettu()
								+ lavoitettu);
					} else if ("Paneeliovi".equals(oviluokka)) {
						tilaussisalto.setPaneeli(tilaussisalto.getPaneeli() + kpl);
						tilaussisalto.setPaneeli_lavoitettu(tilaussisalto
								.getPaneeli_lavoitettu()
								+ lavoitettu);
					} else if ("Ulko-ovi".equals(oviluokka)
							|| "hdf-pintaiset".equals(ovityyppi.toLowerCase())
//							|| "Viennin ovet".equals(oviluokka)
							|| "Kerrostaso-ovet".equals(ovityyppi)
							|| "Väliovet".equals(ovityyppi)
							|| "Heti-ovet".equals(ovityyppi)) {
						tilaussisalto.setHdf(tilaussisalto.getHdf() + kpl);
						tilaussisalto.setHdf_lavoitettu(tilaussisalto
								.getHdf_lavoitettu()
								+ lavoitettu);

					} else {
						tilaussisalto.setMuut(tilaussisalto.getMuut() + kpl);
						tilaussisalto.setMuut_lavoitettu(tilaussisalto
								.getMuut_lavoitettu()
								+ lavoitettu);
					}

					String tilaussarjaid = doc.getItemValueString("tilaussarjaid");
					if (!"".equals(tilaussarjaid) && tilaussarjaid != null) {
						Tilaussarja ts = this.getTilaussarjatByTilaussarjaid().get(
								tilaussarjaid);
						if (ts != null) {
							ts.getTilat().add(tila);
							// if ("Tilausvahvistus".equals(tila)) {
							// if (!this.getViikot_joilla_tilausvahvistuksia()
							// .contains(toimitusviikko)) {
							// this.getViikot_joilla_tilausvahvistuksia().add(
							// toimitusviikko);
							// }
							// }
							List<Tilaussisalto> ovet = this
									.getOvetbytilaussarjaid().get(tilaussarjaid);
							if (ovet == null) {
								ovet = new Vector<Tilaussisalto>();
							}
							ovet.add(tilaussisalto);
							this.getOvetbytilaussarjaid().put(tilaussarjaid, ovet);
						}
					}
				}

				next_doc = dc.getNextDocument(doc);
				doc.recycle();
				doc = next_doc;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, next_doc, dc);
	}

	public List<String> hae_tuotantoviikkovalintalista() {
		List<String> tvvl = new Vector<String>();
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DATE, -7 * 10);
		for (int i = 0; i < 30; ++i) {
			cal.add(Calendar.DATE, 7);
			String viikko = Integer.toString(cal.get(Calendar.WEEK_OF_YEAR));
			String vuosi = Integer.toString(cal.get(Calendar.YEAR));
			String valinta = viikko + "/" + vuosi;
			tvvl.add(valinta);
		}
		return tvvl;
	}

	public class Tilaussarja_wrapper implements Serializable {
		private static final long serialVersionUID = 1L;

		private Tilaussisalto tilaussisalto;
		private String kiireellinen;
		private String tuotannon_tila;
		private String sarjan_nimi;
		private String tilaussarjaid;
		private String toimitusviikko;
		private String toimitusvuosi;
		private String tuotantovuosi;
		private String tuotantoviikko;
		private String tuotantopaiva;
		private String tuotantoviikkovalinta;
		private String kokoonpanotyopiste;
		private boolean tuotantoviikko_lukittu;
		private List<String> tilausidt;
		private List<String> tilausnumerot;
		private boolean nayta_sisalto = false;
		private List<Tuotetietorivi> rivit;
		private List<String> luvatut_viikot;
		private List<String> toimitusviikot;

		public String getKiireellinen() {
			return kiireellinen;
		}

		public void setKiireellinen(String kiireellinen) {
			this.kiireellinen = kiireellinen;
		}

		public List<String> getToimitusviikot() {
			if (toimitusviikot == null) {
				toimitusviikot = new Vector<String>();
			}
			return toimitusviikot;
		}

		public void setToimitusviikot(List<String> toimitusviikot) {
			this.toimitusviikot = toimitusviikot;
		}

		public List<String> getLuvatut_viikot() {
			if (luvatut_viikot == null) {
				luvatut_viikot = new Vector<String>();
			}
			return luvatut_viikot;
		}

		public void setLuvatut_viikot(List<String> luvatut_viikot) {
			this.luvatut_viikot = luvatut_viikot;
		}

		public List<Tuotetietorivi> getRivit() {
			if (rivit == null) {
				rivit = new Vector<Tuotetietorivi>();
			}
			return rivit;
		}

		public void setRivit(List<Tuotetietorivi> rivit) {
			this.rivit = rivit;
		}

		public void nayta_sisalto() {
			this.setNayta_sisalto(!this.isNayta_sisalto());
		}

		public boolean isNayta_sisalto() {
			return nayta_sisalto;
		}

		public void setNayta_sisalto(boolean nayta_sisalto) {
			this.nayta_sisalto = nayta_sisalto;
		}

		public String getTuotantopaiva() {
			if (tuotantopaiva == null || "".equals(tuotantopaiva)) {
				tuotantopaiva = "ke";
			}
			return tuotantopaiva;
		}

		public void setTuotantopaiva(String tuotantopaiva) {
			this.tuotantopaiva = tuotantopaiva;
		}

		public List<String> getTilausnumerot() {
			if (tilausnumerot == null) {
				tilausnumerot = new Vector<String>();
			}
			return tilausnumerot;
		}

		public void setTilausnumerot(List<String> tilausnumerot) {
			this.tilausnumerot = tilausnumerot;
		}

		public List<String> getTilausidt() {
			if (tilausidt == null) {
				tilausidt = new Vector<String>();
			}
			return tilausidt;
		}

		public void setTilausidt(List<String> tilausidt) {
			this.tilausidt = tilausidt;
		}

		public String getTuotannon_tila() {
			return tuotannon_tila;
		}

		public String getKokoonpanotyopiste() {
			return kokoonpanotyopiste;
		}

		public void setKokoonpanotyopiste(String kokoonpanotyopiste) {
			this.kokoonpanotyopiste = kokoonpanotyopiste;
		}

		public boolean isTuotantoviikko_lukittu() {
			return tuotantoviikko_lukittu;
		}

		public void setTuotantoviikko_lukittu(boolean tuotantoviikko_lukittu) {
			this.tuotantoviikko_lukittu = tuotantoviikko_lukittu;
		}

		public String getToimitusvuosi() {
			return toimitusvuosi;
		}

		public void setToimitusvuosi(String toimitusvuosi) {
			this.toimitusvuosi = toimitusvuosi;
		}

		public String getTuotantoviikkovalinta() {
			return tuotantoviikkovalinta;
		}

		public void setTuotantoviikkovalinta(String tuotantoviikkovalinta) {
			this.tuotantoviikkovalinta = tuotantoviikkovalinta;
		}

		public String getTuotantovuosi() {
			return tuotantovuosi;
		}

		public void setTuotantovuosi(String tuotantovuosi) {
			this.tuotantovuosi = tuotantovuosi;
		}

		public String getTilaussarjaid() {
			return tilaussarjaid;
		}

		public void setTilaussarjaid(String tilaussarjaid) {
			this.tilaussarjaid = tilaussarjaid;
		}

		public String getTuotantoviikko() {
			return tuotantoviikko;
		}

		public void setTuotantoviikko(String tuotantoviikko) {
			this.tuotantoviikko = tuotantoviikko;
		}

		public String getSarjan_nimi() {
			return sarjan_nimi;
		}

		public void setSarjan_nimi(String sarjan_nimi) {
			this.sarjan_nimi = sarjan_nimi;
		}

		public void setTuotannon_tila(String tuotannon_tila) {
			this.tuotannon_tila = tuotannon_tila;
		}

		// public double getLavoitettu() {
		// return lavoitettu;
		// }
		//
		// public void setLavoitettu(double lavoitettu) {
		// this.lavoitettu = lavoitettu;
		// }
		//
		// public String getMerkki() {
		// return merkki;
		// }
		//
		// public void setMerkki(String merkki) {
		// this.merkki = merkki;
		// }
		//
		// public String getYhteyshenkilo() {
		// return yhteyshenkilo;
		// }
		//
		// public void setYhteyshenkilo(String yhteyshenkilo) {
		// this.yhteyshenkilo = yhteyshenkilo;
		// }
		//
		// public String getTila() {
		// return tila;
		// }
		//
		// public void setTila(String tila) {
		// this.tila = tila;
		// }
		//
		// public double getKauppasumma() {
		// return kauppasumma;
		// }
		//
		// public void setKauppasumma(double kauppasumma) {
		// this.kauppasumma = kauppasumma;
		// }

		public String getToimitusviikko() {
			return toimitusviikko;
		}

		public void setToimitusviikko(String toimitusviikko) {
			this.toimitusviikko = toimitusviikko;
		}

		// public String getTilausnumero() {
		// return tilausnumero;
		// }
		//
		// public void setTilausnumero(String tilausnumero) {
		// this.tilausnumero = tilausnumero;
		// }

		public Tilaussisalto getTilaussisalto() {
			return tilaussisalto;
		}

		public void setTilaussisalto(Tilaussisalto tilaussisalto) {
			this.tilaussisalto = tilaussisalto;
		}

	}

	public String hae_sarjaa(
			HashMap<String, Tilaussarja_wrapper> suodatettu_data,
			String hakusana) {
		// System.out.println("hakusana: " + hakusana);
		if (hakusana == null || "".equals(hakusana)) {
			return "";
		}
		if ("Kaikki".equals(hakusana)) {
			return "";
		}
		List<String> tuotantoviikot = new Vector<String>();
		for (Tilaussarja ts : this.getTilaussarjatByTilaussarjaid().values()) {
			Tilaussarja_wrapper tsw = suodatettu_data
					.get(ts.getTilaussarjaid());
			if (tsw != null) {
				if (tsw.getSarjan_nimi() != null) {
					if (tsw.getSarjan_nimi().toLowerCase().contains(hakusana)) {
						return "Vko " + tsw.getTuotantoviikko();
					}
				}
				if (tsw.getTilausnumerot().contains(hakusana)) {
					tuotantoviikot.add("Vko " + tsw.getTuotantoviikko() + " - "
							+ tsw.getSarjan_nimi());
				}
			}
		}
		if (tuotantoviikot.size() > 0) {
			return tuotantoviikot.toString().substring(1,
					tuotantoviikot.toString().length() - 1);
		}
		return "Ei hakutuloksia";
	}

	// public boolean nayta_tilaussarja(Tilaussarja_wrapper tsw, String
	// hakusana){
	// if(hakusana == null){
	// return true;
	// }
	// if("Kaikki".equals(hakusana)){
	// return true;
	// }
	// if(tsw.getSarjan_nimi()!= null){
	// if(tsw.getSarjan_nimi().toLowerCase().contains(hakusana)){
	// return true;
	// }
	// }
	// Tilaussisalto ts = tsw.getTilaussisalto();
	// if(ts != null){
	// if(ts.getTilausnumero() != null){
	// if(ts.getTilausnumero().toLowerCase().contains(hakusana)){
	// return true;
	// }
	// }
	// }
	// return false;
	// }

	public String hae_tila(Tilaussarja_wrapper tsw) {
		// System.out.println("tsw: " + tsw);
		Tilaussarja ts = this.getTilaussarjatByTilaussarjaid().get(
				tsw.getTilaussarjaid());
		HashMap<String, Integer> map = new HashMap<String, Integer>();
		if (ts != null) {
			for (String tila : ts.getTilat()) {
				Integer count = map.get(tila);
				if (count == null) {
					count = 0;
				}
				count += 1;
				map.put(tila, count);
			}
		}
		return map.toString();
	}

	// public class Tilaussisalto_wrapper implements Serializable {
	// private static final long serialVersionUID = 1L;
	//
	// private Tilaussisalto tilaussisalto;
	// // private String tilausid;
	// private String tuotannon_tila;
	// private String tilausnumero;
	// private String toimitusviikko;
	// private String tila;
	// private double kauppasumma;
	// private String merkki;
	// private String yhteyshenkilo;
	// private double lavoitettu;
	//
	// public String getTuotannon_tila() {
	// return tuotannon_tila;
	// }
	//
	// public void setTuotannon_tila(String tuotannon_tila) {
	// this.tuotannon_tila = tuotannon_tila;
	// }
	//
	// public double getLavoitettu() {
	// return lavoitettu;
	// }
	//
	// public void setLavoitettu(double lavoitettu) {
	// this.lavoitettu = lavoitettu;
	// }
	//
	// public String getMerkki() {
	// return merkki;
	// }
	//
	// public void setMerkki(String merkki) {
	// this.merkki = merkki;
	// }
	//
	// public String getYhteyshenkilo() {
	// return yhteyshenkilo;
	// }
	//
	// public void setYhteyshenkilo(String yhteyshenkilo) {
	// this.yhteyshenkilo = yhteyshenkilo;
	// }
	//
	// public String getTila() {
	// return tila;
	// }
	//
	// public void setTila(String tila) {
	// this.tila = tila;
	// }
	//
	// public double getKauppasumma() {
	// return kauppasumma;
	// }
	//
	// public void setKauppasumma(double kauppasumma) {
	// this.kauppasumma = kauppasumma;
	// }
	//
	// public String getToimitusviikko() {
	// return toimitusviikko;
	// }
	//
	// public void setToimitusviikko(String toimitusviikko) {
	// this.toimitusviikko = toimitusviikko;
	// }
	//
	// public String getTilausnumero() {
	// return tilausnumero;
	// }
	//
	// public void setTilausnumero(String tilausnumero) {
	// this.tilausnumero = tilausnumero;
	// }
	//
	// public Tilaussisalto getTilaussisalto() {
	// return tilaussisalto;
	// }
	//
	// public void setTilaussisalto(Tilaussisalto tilaussisalto) {
	// this.tilaussisalto = tilaussisalto;
	// }
	//
	// }

	public class Tilaussisalto implements Serializable {
		private static final long serialVersionUID = 1L;

		private String toimitusviikko;
		private String toimitusvuosi;
		private String tilausid;
		private String tilausnumero;
		private String luvattuviikko;
		private String luvattupaiva;
		private String nro;
		private String oviid;

		private double poa;
		private double paneeli;
		private double hdf;
		private double hdf_norja;
		private double muut;

		private double poa_lavoitettu;
		private double paneeli_lavoitettu;
		private double hdf_lavoitettu;
		private double hdf_lavoitettu_norja;
		private double muut_lavoitettu;
		
		public double hdf_koottu(){
			return this.getHdf() + this.getHdf_norja();
		}
		
		public double hdf_koottu_lavoitettu(){
			return this.getHdf_lavoitettu() + this.getHdf_lavoitettu_norja();
		}

		public double getHdf_norja() {
			return hdf_norja;
		}

		public void setHdf_norja(double hdf_norja) {
			this.hdf_norja = hdf_norja;
		}

		public double getHdf_lavoitettu_norja() {
			return hdf_lavoitettu_norja;
		}

		public void setHdf_lavoitettu_norja(double hdf_lavoitettu_norja) {
			this.hdf_lavoitettu_norja = hdf_lavoitettu_norja;
		}

		public String getLuvattuviikko() {
			return luvattuviikko;
		}

		public void setLuvattuviikko(String luvattuviikko) {
			this.luvattuviikko = luvattuviikko;
		}

		public String getLuvattupaiva() {
			return luvattupaiva;
		}

		public void setLuvattupaiva(String luvattupaiva) {
			this.luvattupaiva = luvattupaiva;
		}

		public String getOviid() {
			return oviid;
		}

		public void setOviid(String oviid) {
			this.oviid = oviid;
		}

		public String getNro() {
			return nro;
		}

		public void setNro(String nro) {
			this.nro = nro;
		}

		public String getTilausnumero() {
			return tilausnumero;
		}

		public void setTilausnumero(String tilausnumero) {
			this.tilausnumero = tilausnumero;
		}

		public String getTilausid() {
			return tilausid;
		}

		public void setTilausid(String tilausid) {
			this.tilausid = tilausid;
		}

		public String getToimitusvuosi() {
			return toimitusvuosi;
		}

		public void setToimitusvuosi(String toimitusvuosi) {
			this.toimitusvuosi = toimitusvuosi;
		}

		public String getToimitusviikko() {
			return toimitusviikko;
		}

		public void setToimitusviikko(String toimitusviikko) {
			this.toimitusviikko = toimitusviikko;
		}

		public double getPoa_lavoitettu() {
			return poa_lavoitettu;
		}

		public void setPoa_lavoitettu(double poa_lavoitettu) {
			this.poa_lavoitettu = poa_lavoitettu;
		}

		public double getPaneeli_lavoitettu() {
			return paneeli_lavoitettu;
		}

		public void setPaneeli_lavoitettu(double paneeli_lavoitettu) {
			this.paneeli_lavoitettu = paneeli_lavoitettu;
		}

		public double getHdf_lavoitettu() {
			return hdf_lavoitettu;
		}

		public void setHdf_lavoitettu(double hdf_lavoitettu) {
			this.hdf_lavoitettu = hdf_lavoitettu;
		}

		public double getMuut_lavoitettu() {
			return muut_lavoitettu;
		}

		public void setMuut_lavoitettu(double muut_lavoitettu) {
			this.muut_lavoitettu = muut_lavoitettu;
		}

		public double getMuut() {
			return muut;
		}

		public void setMuut(double muut) {
			this.muut = muut;
		}

		public double getHdf() {
			return hdf;
		}

		public void setHdf(double hdf) {
			this.hdf = hdf;
		}

		public double getPoa() {
			return poa;
		}

		public void setPoa(double poa) {
			this.poa = poa;
		}

		public double getPaneeli() {
			return paneeli;
		}

		public void setPaneeli(double paneeli) {
			this.paneeli = paneeli;
		}
	}

	public List<String> hae_avaimet(HashMap<String, Tilaussarja_wrapper> data) {
		List<String> avaimet = new Vector<String>();
		for (String key : data.keySet()) {
			Tilaussarja_wrapper tsw = data.get(key);
			if (tsw.getTilaussarjaid() != null) {
				avaimet.add(key);
			}
		}
		return avaimet;
	}

	public void merkkaa_tilaussarja_kiireelliseksi(String tilausid) {
		List<String> tilaussarjaidt = new Vector<String>();
		Basics basics = new Basics();
		Database ovihallinta_db = null;
		Database tuotanto_db = null;
		View tilauksenovet = null;
		View tyotByTilaussarjaid = null;
		View tilauksetbytilausid = null;
		DocumentCollection dc_ovet = null;
		DocumentCollection dc_tyot = null;
		Document tilausdoc = null;
		Document ovidoc = null;
		Document next_ovidoc = null;
		Document tyodoc = null;
		Document next_tyodoc = null;
		try {
			ovihallinta_db = basics.getDatabase();
			// ovihallinta_db = basics.getSession().getDatabase("",
			// "edux/ovihallinta.nsf");
			if (!basics.getDatabase().getFilePath().contains("ovikehitys")) {
				tilauksetbytilausid = ovihallinta_db
						.getView("(tilauksetbyTilausID)");
				tilausdoc = tilauksetbytilausid
						.getDocumentByKey(tilausid, true);
				if (tilausdoc != null) {
					tilausdoc
							.replaceItemValue("tuotannon_tila", "kiireellinen");
					tilausdoc.save();
				}
				tuotanto_db = basics.getSession().getDatabase("",
						"edux/tuotanto.nsf");
				tilauksenovet = ovihallinta_db.getView("tilauksenovet");
				tyotByTilaussarjaid = tuotanto_db
						.getView("tyotByTilaussarjaid");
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
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(tilausdoc, tyodoc, next_tyodoc, ovidoc, next_ovidoc,
				dc_tyot, dc_ovet, tyotByTilaussarjaid, tilauksenovet,
				tilauksetbytilausid, tuotanto_db, ovihallinta_db);
	}

	public void merkkaa_tilaus_toimitetuksi(String tilausid) {
		Basics basics = new Basics();
		Database ovihallinta_db = null;
		View tilauksetbytilausid = null;
		Document tilausdoc = null;
		try {
			ovihallinta_db = basics.getDatabase();
			// ovihallinta_db = basics.getSession().getDatabase("",
			// "edux/ovihallinta.nsf");
			if (!basics.getDatabase().getFilePath().contains("ovikehitys")) {
				tilauksetbytilausid = ovihallinta_db
						.getView("(tilauksetbyTilausID)");
				tilausdoc = tilauksetbytilausid
						.getDocumentByKey(tilausid, true);
				if (tilausdoc != null) {
					tilausdoc.replaceItemValue("tila", "Toimitettu");
					tilausdoc.replaceItemValue("toimitettupvm", basics
							.getSession().createDateTime(
									Calendar.getInstance().getTime()));
					tilausdoc.save();
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(tilausdoc, tilauksetbytilausid, ovihallinta_db);
	}

	public Tilauskanta() {
		super();
		this.tayta_tilaussarjat();
		this.tayta_tuotantopolut();
		this.tayta_tyopisteet();
		try {
			if (!new Basics().getDatabase().getFilePath().contains("template")) {
				this.production = true;
			}
			// this.production = true;
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public List<Tyopiste> aihiotilanne() {
		List<String> edellisen_tyopisteen_tyot = Tuotannonohjaus_cacheton
				.edellisen_tyopisteen_tyot();
		List<Tyopiste> aihiotilanne = new Vector<Tyopiste>();
		for (Tyopiste tp : this.getTyopisteet().values()) {
			if (edellisen_tyopisteen_tyot.contains(tp.getTyopisteid())) {
				aihiotilanne.add(tp);
			}
		}
		return aihiotilanne;
	}

	public HashMap<String, Tyopiste> hae_tyopisteet_raportointitietokannasta() {
		HashMap<String, Tyopiste> tyopisteet_raportointikanta = new HashMap<String, Tyopiste>();
		try {
			// ALUSTETAAN LISTA TYÖPISTEISTÄ
			// Database db = new Basics().getDatabase();
			// Database db = new Basics().getSession().getDatabase("",
			// "edux/tuotanto.nsf");

			Database db = null;
			// if (tuotanto) {
			// db = new Basics().getDatabase();
			// } else {
			db = new Basics().getSession().getDatabase("",
					"paivittaisraportointi.nsf");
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
						tp.setAihiotilanne(tpdoc
								.getItemValueInteger("aihiotilanne"));
						tp.setNaytalakanassa("1".equals(tpdoc
								.getItemValueString("NaytaLakanassa")));
						String tpid = tpdoc.getItemValueString("TyopisteID");
						tp.setTyopisteid(tpid);
						tyopisteet_raportointikanta.put(tpid, tp);
						// getSuodatus_tyopiste().add(tp.getNimi() + "|" +
						// tpid);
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
		return tyopisteet_raportointikanta;
	}

	public void tayta_tyopisteet() {
		try {
			HashMap<String, Tyopiste> tyopisteet_raportointikannasta = this
					.hae_tyopisteet_raportointitietokannasta();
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
						Tyopiste tprk = tyopisteet_raportointikannasta
								.get(tpid);
						if (tprk != null) {
							tp.setAihiotilanne(tprk.getAihiotilanne());
						}
						getTyopisteet().put(tpid, tp);
						// getSuodatus_tyopiste().add(tp.getNimi() + "|" +
						// tpid);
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

	public String hae_tyolistan_viimeisin_tallennusaika() {
		String aika = "";
		Basics basics = new Basics();
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm");
		Database db = basics.getDatabase();
		Document doc = null;
		View view = null;
		try {
			view = db.getView("tyolistat");
			doc = view.getFirstDocument();
			if (doc != null) {
				Date dt = doc.getLastModified().toJavaDate();
				aika = sdf.format(dt);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		Basics.incinerate(db, doc, view);
		return aika;
	}

	public Calendar hae_tyolistan_viimeisin_tallennusaika2(View view) {
		Calendar cal = null;
		String aika = "";
		Basics basics = new Basics();
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm");
		Document doc = null;
		try {
			doc = view.getFirstDocument();
			if (doc != null) {
				Date dt = doc.getLastModified().toJavaDate();
				cal = Calendar.getInstance();
				cal.setTime(dt);
				doc.recycle();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return cal;
	}

	private String weekfrmt(Calendar cal2) {
		String ret = "";
		Calendar cal = Calendar.getInstance(Locale.GERMAN);
		cal.setMinimalDaysInFirstWeek(4);
		cal.setFirstDayOfWeek(Calendar.MONDAY);
		cal.setTime(cal2.getTime());
		cal.set(Calendar.HOUR_OF_DAY, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);
		int vko = cal.get(Calendar.WEEK_OF_YEAR);
		int vuosi = cal.get(Calendar.YEAR);
		if (vko == 1 && cal.get(Calendar.MONTH) == Calendar.DECEMBER) {
			vuosi++;
		}
		String vkostr = Integer.toString(vko);
		if (vkostr.length() == 1) {
			vkostr = "0" + vkostr;
		}
		ret = Integer.toString(vuosi) + "/" + vkostr;
		return ret;

	}

	public void muodosta_tyolistat(HashMap<String, Tilaussarja_wrapper> data,
			boolean automaatti) {
		Database db_tuotanto_prod = null;
		Database db_tuotanto_dev = null;
		View view = null;
		View view2 = null;
		ViewEntryCollection vec = null;
		ViewEntry ve = null;
		ViewEntry next_ve = null;
		Document old_doc = null;
		DocumentCollection dc2 = null;
		Document doc2 = null;
		Document next_doc2 = null;
		try {

			Basics basics = new Basics();
			Session session = basics.getSession();
			db_tuotanto_dev = basics.getDatabase();
			// if(production){
			db_tuotanto_prod = session.getDatabase("", "edux/tuotanto.nsf");
			// }
			view = db_tuotanto_dev.getView("tyolistat");
			view2 = db_tuotanto_prod.getView("tyotbytilaussarjaid");
			Calendar tunti_sitten = Calendar.getInstance();
			tunti_sitten.add(Calendar.MINUTE, -60);
			Calendar cal = this.hae_tyolistan_viimeisin_tallennusaika2(view);
			boolean lista_vanhentunut = false;
			if (cal != null) {
				if (cal.before(tunti_sitten)) {
					lista_vanhentunut = true;
				}
			}

			if (!automaatti || lista_vanhentunut) {
				// Poistetaan vanhat
				vec = view.getAllEntries();
				ve = vec.getFirstEntry();
				while (ve != null) {
					if (ve.isDocument()) {
						old_doc = ve.getDocument();
						old_doc.replaceItemValue("form", "poisto");
						old_doc.save();
					}
					next_ve = vec.getNextEntry(ve);
					ve.recycle();
					ve = next_ve;
				}
			}

			int printlimit = 1;
			HashMap<String, List<String>> tyopisteetbytilaussarjaid = new HashMap<String, List<String>>();
			for (Tilaussarja_wrapper tsw : data.values()) {
				printlimit--;
				List<String> tyopisteet = new Vector<String>();
				// System.out.println("tsw.getTilaussarjaid(): " +
				// tsw.getTilaussarjaid() + "---------------");
				dc2 = view2.getAllDocumentsByKey(tsw.getTilaussarjaid(), true);
				// if("24957C3DEB07F2D0C22588D900481F3F".equals(tsw.getTilaussarjaid())){
				// System.out.println("dc2.getCount(): " + dc2.getCount());
				// }
				doc2 = dc2.getFirstDocument();
				next_doc2 = null;
				while (doc2 != null) {
					String tuotantopolkuid = doc2
							.getItemValueString("tuotantopolkuid");
					if (printlimit > 0) {
						// System.out.println("tuotantopolkuid: " +
						// tuotantopolkuid);
					}
					Tuotantopolku tp = this.getTuotantopolut().get(
							tuotantopolkuid);
					if (tp != null) {
						for (Tuotantostep ts : tp.getStepit().values()) {
							String tpid = ts.getTyopisteid();
							if (!tyopisteet.contains(tpid)) {
								tyopisteet.add(tpid);
							}
						}
					}

					next_doc2 = dc2.getNextDocument();
					doc2.recycle();
					doc2 = next_doc2;
				}
				tyopisteetbytilaussarjaid.put(tsw.getTilaussarjaid(),
						tyopisteet);
			}
			// System.out.println(tyopisteetbytilaussarjaid.get("24957C3DEB07F2D0C22588D900481F3F").size());
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");

			Calendar c = Calendar.getInstance();
			c.add(Calendar.DATE, -7 * 4);
			for (int i = 0; i < 8; ++i) {
				c.add(Calendar.DATE, 7);
				int viikko = c.get(Calendar.WEEK_OF_YEAR);
				int vuosi = c.get(Calendar.YEAR);

				// HashMap<String, Tilaussarja_wrapper> viikon_data_raw =
				// this.suodata_ovet2(data, Integer.toString(viikko), "Kaikki");
				HashMap<String, List<Tilaussarja_wrapper>> viikon_data = Tilauskanta
						.hae_viikon_tilaussarjat(data,
								Integer.toString(viikko), "Kaikki");
				// HashMap<String, List<Tilaussarja_wrapper>> viikon_data = new
				// HashMap<String, List<Tilaussarja_wrapper>>();
				// for(String paiva: Arrays.asList("ma","ti","ke","to","pe")){
				// viikon_data.put(paiva, new Vector<Tilaussarja_wrapper>());
				// }
				// for(Tilaussarja_wrapper tsw: viikon_data_raw.values()){
				// List<Tilaussarja_wrapper> lista =
				// viikon_data.get(tsw.getTuotantopaiva());
				// lista.add(tsw);
				// viikon_data.put(tsw.getTuotantopaiva(),lista);
				// }
				// HashMap<String, List<Tilaussarja_wrapper>> viikon_data =
				// Tilauskanta
				// .hae_viikon_tilaussarjat(data,
				// Integer.toString(viikko), "Kaikki");

				// HashMap<String, List<Tilaussarja_wrapper>>
				// viikon_data_by_tuotantopaiva = new HashMap<String,
				// List<Tilaussarja_wrapper>>();
				// for(List<Tilaussarja_wrapper> tsw_list:
				// viikon_data.values()){
				// for(Tilaussarja_wrapper tsw: tsw_list){
				// String h
				// List<Tilaussarja_wrapper> tsw_list2 =
				// viikon_data_by_tuotantopaiva.get(tsw.)
				// }
				// }

				for (String paiva : viikon_data.keySet()) {
					for (String tpkey : this.getTyopisteet().keySet()) {
						Calendar pvmcal = Calendar.getInstance();
						pvmcal.set(Calendar.YEAR, vuosi);
						pvmcal.set(Calendar.WEEK_OF_YEAR, viikko);
						pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.WEDNESDAY);
						if ("ma".equals(paiva)) {
							pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
						}
						if ("ti".equals(paiva)) {
							pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.TUESDAY);
						}
						if ("to".equals(paiva)) {
							pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.THURSDAY);
						}
						if ("pe".equals(paiva)) {
							pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.FRIDAY);
						}
						String pvmavain = sdf.format(pvmcal.getTime());
						// System.out.println(tpkey + ": " + pvmavain);
						List<Tilaussarja_wrapper> paivan_sarjat = viikon_data
								.get(paiva);
						// if(pvmavain.equals("15.11.2022") &&
						// "3E2A79F83412980EC22588590027119C".equals(tpkey)){
						// System.out.println(paivan_sarjat.size());
						// }
						List<String> rivit = new Vector<String>();
						if (paivan_sarjat.size() > 0) {
							// List<String> kiireelliset = new
							// Vector<String>();
							for (Tilaussarja_wrapper tsw : paivan_sarjat) {
								int kpl = (int) tsw.getTilaussisalto().getHdf()
										+ (int) tsw.getTilaussisalto().getPoa()
										+ (int) tsw.getTilaussisalto()
												.getPaneeli()
										+ (int) tsw.getTilaussisalto()
												.getMuut();
								String kiire = "kiireetön";
								if ("Kyllä".equals(tsw.getKiireellinen())) {
									kiire = "kiireellinen";
								}
								String sarjan_nimi = tsw.getSarjan_nimi();
								// if ("Kyllä".equals(sarja.getKiireellinen()))
								// {
								// kiire = "kiireellinen";
								// }
								String info = sarjan_nimi + "  (" + kpl
										+ "kpl)" + "&" + kiire + "|"
										+ tsw.getTilaussarjaid();
								List<String> tyopisteet = tyopisteetbytilaussarjaid
										.get(tsw.getTilaussarjaid());
								if (tyopisteet != null
										&& tsw.isTuotantoviikko_lukittu()) {
									if (tyopisteet.contains(tpkey)) {
										rivit.add(info);
									}
								}
							}
							if (rivit.size() > 0) {
								Document doc = db_tuotanto_dev.createDocument();
								doc.replaceItemValue("form", "tyolista");
								doc.replaceItemValue("pvm", pvmavain);
								doc.replaceItemValue("sarjat", rivit);
								// doc.replaceItemValue("kiire", kiireelliset);
								doc.replaceItemValue("tyopiste", tpkey);
								doc.computeWithForm(false, false);
								doc.save();
								doc.recycle();
							}

						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(db_tuotanto_dev, db_tuotanto_prod, doc2, next_doc2,
				dc2, view, vec, ve, next_ve, old_doc);
	}

	// public void tallenna_tyolista(boolean automaatti) {
	// Basics basics = new Basics();
	// Session session = basics.getSession();
	// Database db = basics.getDatabase();
	// Document doc = null;
	// View view = null;
	// ViewEntryCollection vec = null;
	// ViewEntry ve = null;
	// ViewEntry next_ve = null;
	// Document old_doc = null;
	// // if(Calendar.getInstance().get(Calendar.DAY_OF_WEEK) ==
	// // Calendar.SATURDAY){
	// // automaatti = false;
	// // }
	// // if(Calendar.getInstance().get(Calendar.DAY_OF_WEEK) ==
	// // Calendar.SUNDAY){
	// // automaatti = false;
	// // }
	// try {
	// String wxf = "yyyy/ww";
	// SimpleDateFormat sdf = new SimpleDateFormat(wxf, Locale.GERMAN);
	// // Date valittu_viikko = sdf.parse(this.getValittuvko());
	// Calendar nyt = Calendar.getInstance();
	// // Calendar valittu_viikko_cal = Calendar.getInstance();
	// // valittu_viikko_cal.setTime(valittu_viikko);
	// // if (nyt.get(Calendar.WEEK_OF_YEAR) != valittu_viikko_cal
	// // .get(Calendar.WEEK_OF_YEAR)) {
	// // return;
	// // }
	//
	// view = db.getView("tyolistat");
	// Calendar tunti_sitten = Calendar.getInstance();
	// tunti_sitten.add(Calendar.MINUTE, -60);
	// Calendar cal = this.hae_tyolistan_viimeisin_tallennusaika2(view);
	// boolean lista_vanhentunut = false;
	// if (cal != null) {
	// if (cal.before(tunti_sitten)) {
	// lista_vanhentunut = true;
	// }
	// }
	//
	// if (!automaatti || lista_vanhentunut) {
	// // Poistetaan vanhat
	// vec = view.getAllEntries();
	// ve = vec.getFirstEntry();
	// while (ve != null) {
	// if (ve.isDocument()) {
	// old_doc = ve.getDocument();
	// old_doc.replaceItemValue("form", "poisto");
	// old_doc.save();
	// }
	// next_ve = vec.getNextEntry(ve);
	// ve.recycle();
	// ve = next_ve;
	// }
	// }
	//
	// int printlimit = 20;
	// for (int i = 0; i < 4; ++i) {
	// Calendar paiva = Calendar.getInstance();
	// paiva.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
	// paiva.add(Calendar.DATE, i * 7);
	// String valittu_viikko = weekfrmt(paiva);
	// for (String tpkey : this.getTyopisteet().keySet()) {
	// LinkedHashMap<String, List<Sarja>> sarjaviikkolista = this
	// .sarjaviikkolista_tuotantoon(tpkey, paiva,
	// valittu_viikko);
	//
	// for (String key : sarjaviikkolista.keySet()) {
	// List<Sarja> sarjat = sarjaviikkolista.get(key);
	// boolean tallenna = false;
	// String pvmavain = key.substring(3, key.length());
	// printlimit--;
	// if(printlimit > 0){
	// // System.out.println(key + " - " + sarjat.size());
	// }
	// if (automaatti) {
	// if (lista_vanhentunut || cal == null) {
	// tallenna = true;
	// }
	// }
	// if (!automaatti) {
	// tallenna = true;
	// }
	//
	// if (tallenna) {
	// List<String> rivit = new Vector<String>();
	// if (sarjat.size() > 0) {
	// // List<String> kiireelliset = new
	// // Vector<String>();
	// for (Sarja sarja : sarjat) {
	// int kpl = (int) sarja.getOvia();
	// String kiire = "kiireetön";
	// String sarjan_nimi = this
	// .sarjaotsikko(sarja.getSarjaid());
	// if ("Kyllä".equals(sarja.getKiireellinen())) {
	// kiire = "kiireellinen";
	// }
	// String info = sarjan_nimi + "  (" + kpl
	// + "kpl)" + "&" + kiire + "|"
	// + sarja.getSarjaid();
	// rivit.add(info);
	// }
	//
	// doc = db.createDocument();
	// doc.replaceItemValue("form", "tyolista");
	// doc.replaceItemValue("pvm", pvmavain);
	// doc.replaceItemValue("sarjat", rivit);
	// // doc.replaceItemValue("kiire", kiireelliset);
	// doc.replaceItemValue("tyopiste", tpkey);
	// doc.computeWithForm(false, false);
	// doc.save();
	// }
	// }
	// }
	// }
	// }
	// } catch (Exception e) {
	// e.printStackTrace();
	// }
	// Basics.incinerate(db, doc, view, vec, ve, next_ve, old_doc);
	// }

	public HashMap<String,Tuotantostep> hae_tuotantostepit(Database db){
        HashMap<String,Tuotantostep> tuotantostepmap = new HashMap<String,Tuotantostep>();
        try {
            // ALUSTETAAN TUOTANTOPOLUT JA NIIDEN STEPIT
            View stephaku = db.getView("TuotantostepitbyTuotantopolkuID");
            stephaku.setAutoUpdate(false);
            ViewEntryCollection vec2 = stephaku.getAllEntries();
            ViewEntry ve2 = vec2.getFirstEntry();
            while (ve2 != null) {
                 if (ve2.isDocument() && ve2.isValid()) {
                     Document tsdoc = ve2.getDocument();
                     Tuotantostep ts = new Tuotantostep();
                     ts.setJarjestys(tsdoc.getItemValueDouble("Jarjestys"));
                     ts.setOtsikko(tsdoc.getItemValueString("Nimi"));
                     ts.setProsentti(tsdoc.getItemValueDouble("Prosentti"));
                     ts.setTyopisteid(tsdoc.getItemValueString("TyopisteID"));
                     ts.setKuittausvaihe("1".equals(tsdoc.getItemValueString("Kuittausvaihe")));
                     String stepid = tsdoc.getItemValueString("TuotantoStepID");
                     ts.setId(stepid);
                     tuotantostepmap.put(stepid, ts);
                     tsdoc.recycle();
                     tsdoc = null;
                 }
                 ViewEntry nextve2 = vec2.getNextEntry(ve2);
                 ve2.recycle();
                 ve2 = null;
                 ve2 = nextve2;
            }
            Basics.incinerate(vec2);
        }
        catch(Exception e){
        	e.printStackTrace();
        }
        return tuotantostepmap;
	}

	
	public TreeMap<String, Oven_tilanne> tilanne() {
		String tilausid = "1E92ABE51D0339FAC22588A800384304";
		TreeMap<String, Oven_tilanne> tilanne = new TreeMap<String, Oven_tilanne>();
		Basics basics = new Basics();
		Database db = null;
		View view1 = null;
		View view2 = null;
		DocumentCollection dc = null;
		DocumentCollection dc2 = null;
		Document doc2 = null;
		Document next_doc2 = null;
		try {
			db = basics.getSession().getDatabase("", "edux/tuotanto.nsf");
			HashMap<String, Tuotantostep> tuotantostepmap = this.hae_tuotantostepit(db);
			view1 = db.getView("TyotbyTilausID");
			dc = view1.getAllDocumentsByKey(tilausid, true);
			view2 = db.getView("lavasijoitusbyoviid");
			Document doc = dc.getFirstDocument();
			Document next_doc = null;
			while (doc != null) {
//				if(true){
//					break;
//				}
				Vector<String> kuittaukset = doc.getItemValue("Kuittaukset");
				String nro = doc.getItemValueString("nro");
				String oviid = doc.getItemValueString("oviid");
				dc2 = view2.getAllDocumentsByKey(oviid, true);
				doc2 = dc2.getFirstDocument();
				double valmiina = 0;
				while (doc2 != null) {
					valmiina += doc2.getItemValueDouble("kpl");
					next_doc2 = dc2.getNextDocument(doc2);
					doc2.recycle();
					doc2 = next_doc2;
				}
				String oven_osa = "ovi";
				if (oviid.contains("kynnys")) {
					oven_osa = "kynnys";
//					continue;
				}
				if (oviid.contains("karmi")) {
					oven_osa = "karmi";
//					continue;
				}
				Oven_tilanne ovi = new Oven_tilanne();
//				ovi.setValmiina((int) valmiina);
				ovi.setRivinumero(nro);
				ovi.setOven_osa(oven_osa);
				kuittaukset = this.tarkista_multivaluefieldin_tietojen_haku(
						doc, kuittaukset, "Kuittaukset");

				for (String kuittaus : kuittaukset) {
					String[] value_split = kuittaus.split("\\|");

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
					String tuotantostep = "";

					// if(tuotantostepmap.get(tsid) != null){
					// tuotantostep = tuotantostepmap.get(tsid).getOtsikko();
					// }

					if (tuotantostepmap.get(tsid) != null) {
						tuotantostep = tuotantostepmap.get(tsid).getJarjestys()
								+ "|" + tuotantostepmap.get(tsid).getOtsikko();
					}
					String kuittaus_selkokieli = tuotantostep + " ("
							+ kuittauspv + ")";
					ovi.getTilannekartta().add(kuittaus_selkokieli);
				}
				String lisarivi = "0.0 Materiaalin vastaanotto (lasit) (04.01.2022 XXXXXXXX)";
				ovi.getTilannekartta().add(lisarivi);
//				System.out.println("ovi.getTilannekartta1: " + ovi.getTilannekartta());
				tilanne.put(oviid, ovi);
				next_doc = dc.getNextDocument(doc);
				doc.recycle();
				doc = next_doc;
			}
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		// ALLALOLEVEA TEHTY 24.11.2022 -------------------------------------

		for (String key : tilanne.keySet()) {
			Oven_tilanne ot = tilanne.get(key);
			Collections.sort(ot.getTilannekartta());
			List<String> tk2 = new Vector<String>();
			for (String s : ot.getTilannekartta()) {
				tk2.add(s.substring(s.indexOf("|") + 1, s.length()));
			}
			ot.setTilannekartta(tk2);
//			System.out.println("ovi.getTilannekartta2: " + ot.getTilannekartta());
			tilanne.put(key, ot);
		}

		// YLÄPUOLINEN TEHTY 24.11.2022 -------------------------------------
		Basics.incinerate(db, view1, dc, view2, dc2);
		return tilanne;

	}
	
	public static HashMap<String,Integer> hae_tunnit(Date date) {
		HashMap<String,Integer> tunnit = new HashMap<String,Integer>();
		Document tvdoc = null;
		Database db2 = null;
		View view4 = null;
		View view5 = null;
		Basics basics = new Basics();
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		try {
			db2 = basics.getSession().getDatabase("", "paivittaisraportointi.nsf");
			view5 = db2.getView("tunnit2");
			Calendar cal = Calendar.getInstance();
			cal.setTime(date);
			String haku = sdf.format(cal.getTime());
			tvdoc = view5.getDocumentByKey(haku,true);
			if(tvdoc != null){
				int aamu = tvdoc.getItemValueInteger("aamu");
				int ilta = tvdoc.getItemValueInteger("ilta");
				int yo = tvdoc.getItemValueInteger("yo");
				int muu = tvdoc.getItemValueInteger("muu");
				tunnit.put("aamu", aamu);
				tunnit.put("ilta", ilta);
				tunnit.put("yo", yo);
				tunnit.put("muu", muu);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(tvdoc,view4,db2,view5);
		return tunnit;
	}
	
	public void laske_sairauspoissaoloprosentti() {
		Basics basics = new Basics();
		Document timedoc = null;
		Document tvdoc = null;
		Database db2 = null;
		View view4 = null;
		View view5 = null;
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		try {
			boolean update = false;

			db2 = basics.getSession().getDatabase("", "paivittaisraportointi.nsf");
			view4 = db2.getView("tunnit3");
			view5 = db2.getView("tunnit2");

			Calendar yesterday = Calendar.getInstance();
			yesterday.add(Calendar.HOUR_OF_DAY, -24);
			

			timedoc = view4.getFirstDocument();
			if(timedoc != null){
				Calendar lm = Calendar.getInstance();
				lm.setTime(timedoc.getLastModified().toJavaDate());
//				System.out.println(sdf.format(lm.getTime()));
//				System.out.println(sdf.format(yesterday.getTime()));
				if(lm.before(yesterday)){
					update = true;
				}
			}
			//update = true;
			
//			Calendar c1 = Calendar.getInstance();
//			c1.add(Calendar.DATE, -1);
//			Calendar c2 = Calendar.getInstance();
//			c2.add(Calendar.DATE, -64);
//			HashMap<String,Integer> tunnit2 = Maxtech.ReadTimeEvent(c1.getTime(), c2.getTime());
			
			if(update){
				for (int i = 0; i < 7; ++i) {
//				for (int i = 0; i < 64; ++i) {

					Calendar cal1 = Calendar.getInstance();
					cal1.set(Calendar.HOUR_OF_DAY, 18);
					cal1.set(Calendar.MINUTE, 0);
					cal1.set(Calendar.SECOND, 0);
					cal1.add(Calendar.DATE, -(i+2));
					Calendar cal2 = Calendar.getInstance();
					cal2.set(Calendar.HOUR_OF_DAY, 23);
					cal2.set(Calendar.MINUTE, 0);
					cal2.set(Calendar.SECOND, 0);
					cal2.add(Calendar.DATE, -(i+1));
					
					HashMap<String,Integer> tunnit = Maxtech.ReadTimeEvent(cal1.getTime(), cal2.getTime());
					int aamu = 0;
					int ilta = 0;
					int yo = 0;
					int sairas = 0;
					int muu = 0;
					for(String key: tunnit.keySet()){
						if("aamu".equals(key)){
							aamu = tunnit.get(key);
						}
						if("ilta".equals(key)){
							ilta = tunnit.get(key);
						}
						if("yo".equals(key)){
							yo = tunnit.get(key);
						}
						if("sairas".equals(key)){
							sairas = tunnit.get(key);
						}
						if("muu".equals(key)){
							muu = tunnit.get(key);
						}
					}
					double summa = aamu+ilta+yo+muu+sairas;
					double sairasprosentti = 0;
					if(summa > 0 && sairas > 0){
						sairasprosentti = 100*(sairas/summa);
					}
//					System.out.println("sairasprosentti: " + sairasprosentti);
					String haku = sdf.format(cal2.getTime());
					tvdoc = view5.getDocumentByKey(haku,true);
					if(tvdoc == null){
						tvdoc = db2.createDocument();
						tvdoc.replaceItemValue("form", "tunnit");
						tvdoc.computeWithForm(false, false);
					}
					int kuukausi = cal2.get(Calendar.MONTH) + 1;
					tvdoc.replaceItemValue("haku", haku);
					tvdoc.replaceItemValue("aamu", aamu);
					tvdoc.replaceItemValue("ilta", ilta);
					tvdoc.replaceItemValue("viikko", cal2.get(Calendar.WEEK_OF_YEAR));
					tvdoc.replaceItemValue("kuukausi", kuukausi);
					tvdoc.replaceItemValue("vuosi", cal2.get(Calendar.YEAR));
					tvdoc.replaceItemValue("yo", yo);
					tvdoc.replaceItemValue("sairas", sairas);
					tvdoc.replaceItemValue("muu", muu);
					tvdoc.replaceItemValue("sairas_prosentti", sairasprosentti);
					tvdoc.save();
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(tvdoc,timedoc,view4,db2,view5);
	}
	
	// Laskee tunnit2-dokumentit uusiksi taaksepain.
	// alkaen = monenko paivan paasta taaksepain aloitetaan (0 = eilinen)
	// paivia = montako paivaa lasketaan
	// Esim. laske_tunnit_taaksepain(0, 60) = viimeiset 60 paivaa.
	public void laske_tunnit_taaksepain(int alkaen, int paivia) {
		Basics basics = new Basics();
		Document tvdoc = null;
		Database db2 = null;
		View view5 = null;
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		try {
			db2 = basics.getSession().getDatabase("", "paivittaisraportointi.nsf");
			view5 = db2.getView("tunnit2");

			for (int i = alkaen; i < alkaen + paivia; ++i) {

				Calendar cal1 = Calendar.getInstance();
				cal1.set(Calendar.HOUR_OF_DAY, 18);
				cal1.set(Calendar.MINUTE, 0);
				cal1.set(Calendar.SECOND, 0);
				cal1.add(Calendar.DATE, -(i + 2));
				Calendar cal2 = Calendar.getInstance();
				cal2.set(Calendar.HOUR_OF_DAY, 23);
				cal2.set(Calendar.MINUTE, 0);
				cal2.set(Calendar.SECOND, 0);
				cal2.add(Calendar.DATE, -(i + 1));

				HashMap<String, Integer> tunnit = Maxtech.ReadTimeEvent(cal1.getTime(), cal2.getTime());
				if (tunnit == null) {
					System.out.println("laske_tunnit_taaksepain: haku epaonnistui, paiva "
							+ sdf.format(cal2.getTime()));
					continue;
				}
				int aamu = 0;
				int ilta = 0;
				int yo = 0;
				int sairas = 0;
				int muu = 0;
				for (String key : tunnit.keySet()) {
					if ("aamu".equals(key)) {
						aamu = tunnit.get(key);
					}
					if ("ilta".equals(key)) {
						ilta = tunnit.get(key);
					}
					if ("yo".equals(key)) {
						yo = tunnit.get(key);
					}
					if ("sairas".equals(key)) {
						sairas = tunnit.get(key);
					}
					if ("muu".equals(key)) {
						muu = tunnit.get(key);
					}
				}
				double summa = aamu + ilta + yo + muu + sairas;
				double sairasprosentti = 0;
				if (summa > 0 && sairas > 0) {
					sairasprosentti = 100 * (sairas / summa);
				}
				String haku = sdf.format(cal2.getTime());
				tvdoc = view5.getDocumentByKey(haku, true);
				if (tvdoc == null) {
					tvdoc = db2.createDocument();
					tvdoc.replaceItemValue("form", "tunnit");
					tvdoc.computeWithForm(false, false);
				}
				int kuukausi = cal2.get(Calendar.MONTH) + 1;
				tvdoc.replaceItemValue("haku", haku);
				tvdoc.replaceItemValue("aamu", aamu);
				tvdoc.replaceItemValue("ilta", ilta);
				tvdoc.replaceItemValue("viikko", cal2.get(Calendar.WEEK_OF_YEAR));
				tvdoc.replaceItemValue("kuukausi", kuukausi);
				tvdoc.replaceItemValue("vuosi", cal2.get(Calendar.YEAR));
				tvdoc.replaceItemValue("yo", yo);
				tvdoc.replaceItemValue("sairas", sairas);
				tvdoc.replaceItemValue("muu", muu);
				tvdoc.replaceItemValue("sairas_prosentti", sairasprosentti);
				tvdoc.save();
				tvdoc.recycle();
				tvdoc = null;
				System.out.println("laske_tunnit_taaksepain: " + haku + " ok");
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(tvdoc, db2, view5);
	}
			
	
	public void laske_toimitusvarmuusprosentti() {

		// System.out.println("haku: " +haku);
		Database ovihallinta_db = null;
		Database tuotanto_db = null;
		View view1 = null;
		DocumentCollection dc = null;
		Document doc = null;
		Document next_doc = null;
		View view2 = null;
		DocumentCollection dc2 = null;
		Document doc2 = null;
		Document next_doc2 = null;
		View view3 = null;
		DocumentCollection dc3 = null;
		Document doc3 = null;
		Document next_doc3 = null;
		Basics basics = new Basics();
		Document timedoc = null;
		Document tvdoc = null;
		Database db2 = null;
		View view4 = null;
		View view5 = null;
		try {
			boolean update = false;

			db2 = basics.getSession().getDatabase("", "paivittaisraportointi.nsf");
			ovihallinta_db = basics.getSession().getDatabase("",
					"edux/ovihallinta.nsf");
			tuotanto_db = basics.getSession().getDatabase("",
					"edux/tuotanto.nsf");
			view1 = ovihallinta_db.getView("(tilausByToimitusvuosi)");
			view2 = ovihallinta_db.getView("tilauksenovet");
			view3 = tuotanto_db.getView("lavasijoitusbyoviid");
			view4 = db2.getView("toimitusvarmuus3");
			view5 = db2.getView("toimitusvarmuus2");

			Calendar yesterday = Calendar.getInstance();
			yesterday.add(Calendar.HOUR_OF_DAY, -24);
			
			// Calendar cal = Calendar.getInstance();
			// cal.set(Calendar.YEAR, 2023);
			// cal.set(Calendar.WEEK_OF_YEAR, 1);

			timedoc = view4.getFirstDocument();
			if(timedoc != null){
				Calendar lm = Calendar.getInstance();
				lm.setTime(timedoc.getLastModified().toJavaDate());
				if(lm.before(yesterday)){
					update = true;
				}
			}
//			update = true;
			if(update){
				for (int i = 0; i < 3; ++i) {
					Calendar cal = Calendar.getInstance();
					cal.add(Calendar.WEEK_OF_YEAR, -1 * i);
					int viikko = cal.get(Calendar.WEEK_OF_YEAR);
					int vuosi = cal.get(Calendar.YEAR);
	

					String toimitusvuosi = Integer.toString(vuosi);
					String toimitusviikko = Integer.toString(viikko);
					if(toimitusviikko.length() < 2){
						toimitusviikko = "0" + toimitusviikko;
					}
	  
					String haku = toimitusvuosi + "/" + toimitusviikko;
					String haku2 = Integer.toString(vuosi) + "/" + Integer.toString(viikko);
					
//					String haku = Integer.toString((int) vuosi) + "/"
//							+ Integer.toString((int) viikko);
					double ovia_yhteensa = 0;
					double ovia_toimitettu = 0;
					double tilaus_myohassa_mutta_lavoitettu_ajoissa = 0;
					SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
					Calendar deadline = Calendar.getInstance();
					deadline.set(Calendar.YEAR, (int) vuosi);
					deadline.set(Calendar.WEEK_OF_YEAR, (int) viikko);
					deadline.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
					deadline.set(Calendar.HOUR_OF_DAY, 23);
					deadline.set(Calendar.MINUTE, 59);
					deadline.set(Calendar.SECOND, 59);
	
					// System.out.println("deadline: " +
					// sdf.format(deadline.getTime()));
					dc = view1.getAllDocumentsByKey(haku2, true);
					doc = dc.getFirstDocument();
//					System.out.println("dc: " + dc.getCount());
					while (doc != null) {
						String tila = doc.getItemValueString("tila");
						String tilausid = doc.getItemValueString("tilausid");
						Calendar toimitettu_cal = Tuotannonohjaus_cacheton
								.KenttatoCalendar(doc, "toimitettupvm");
						boolean toimitettu_ajoissa = false;
						if (toimitettu_cal != null) {
							if (toimitettu_cal.before(deadline)) {
	
								toimitettu_ajoissa = true;
							}
							// System.out.println("tila: " + tila + ": " +
							// sdf.format(cal.getTime()) + " - " +
							// toimitettu_ajoissa);
						}
						dc2 = view2.getAllDocumentsByKey(tilausid, true);
						doc2 = dc2.getFirstDocument();
						while (doc2 != null) {
							int kpl = doc2.getItemValueInteger("kpl");
							ovia_yhteensa = ovia_yhteensa + kpl;
							String oviid = doc2.getItemValueString("oviid");
	
							// Jos tilauksen toimitettu pvm kyseisellä viikolla
							// niin merkataan kaikki ovet ajoissa toimitetuksi
							if (toimitettu_ajoissa) {
								ovia_toimitettu = ovia_toimitettu + kpl;
							}
							// Jos tilaus ei toimitettu ajoissa niin tarkistetaan
							// jokaisen oven lavoitustilanne
							else {
								dc3 = view3.getAllDocumentsByKey(oviid, true);
								doc3 = dc3.getFirstDocument();
								while (doc3 != null) {
									int lavasijoitus_kpl = doc3
											.getItemValueInteger("kpl");
									Calendar lavasijoitus_luotu = Calendar
											.getInstance();
									lavasijoitus_luotu.setTime(doc3.getCreated()
											.toJavaDate());
									if (lavasijoitus_luotu.before(deadline)) {
										ovia_toimitettu = ovia_toimitettu
												+ lavasijoitus_kpl;
										tilaus_myohassa_mutta_lavoitettu_ajoissa += 1;
									}
									next_doc3 = dc3.getNextDocument(doc3);
									doc3.recycle();
									doc3 = next_doc3;
								}
							}
							next_doc2 = dc2.getNextDocument(doc2);
							doc2.recycle();
							doc2 = next_doc2;
						}
						next_doc = dc.getNextDocument(doc);
						doc.recycle();
						doc = next_doc;
						// break;
					}

					double prosentti = 100*ovia_toimitettu/ovia_yhteensa;
					
					tvdoc = view5.getDocumentByKey(haku,true);
					if(tvdoc == null){
						tvdoc = db2.createDocument();
						tvdoc.replaceItemValue("form", "toimitusvarmuus");
						tvdoc.computeWithForm(false, false);
					}
					tvdoc.replaceItemValue("ajoissa", ovia_toimitettu);
					tvdoc.replaceItemValue("kokonaismaara", ovia_yhteensa);
					tvdoc.replaceItemValue("toimitusvarmuusprosentti", prosentti);
					tvdoc.replaceItemValue("toimitusviikko", toimitusviikko);
					tvdoc.replaceItemValue("toimitusvuosi", toimitusvuosi);
					tvdoc.save();
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		// double prosentti = 100*ovia_toimitettu/ovia_yhteensa;
		// System.out.println(tilaus_myohassa_mutta_lavoitettu_ajoissa + " - " +
		// ovia_toimitettu + " - " + ovia_yhteensa);
		// System.out.println("prosentti: " + prosentti);
		Basics.incinerate(tvdoc,timedoc,view4,doc, next_doc, dc, view1, doc2, next_doc2, dc2,
				view2, doc3, next_doc3, dc3, view3, ovihallinta_db,db2,view5);

	}
	
//	public void laske_toimitusvarmuusprosentti(){
//		Basics basics = new Basics();
//		Database db = null;
//		Database db2 = null;
//		View view = null;
//		View view2 = null;
//		View view3 = null;
//		DocumentCollection dc = null;
//		Document timedoc = null;
//		Document tvdoc = null;
//		Document doc = null;
//		Document next_doc = null;
//		try{
//			boolean update = false;
//			String viewName = "(tilauksetbyTilausID)";
////			viewName = "(tilausByToimitusvuosi)";
//			db = basics.getSession().getDatabase("", "edux/ovihallinta.nsf");
//			db2 = basics.getSession().getDatabase("", "paivittaisraportointi.nsf");
//			view = db.getView(viewName);
//			view2 = db2.getView("toimitusvarmuus2");
//			view3 = db2.getView("toimitusvarmuus3");
//
//			Calendar yesterday = Calendar.getInstance();
//			yesterday.add(Calendar.HOUR_OF_DAY, -24);
////			vec = view3.getAllEntries();
////			if(vec.getCount() > 0){
////				ve = vec.getFirstEntry();
//				timedoc = view3.getFirstDocument();
//				if(timedoc != null){
//					Calendar lm = Calendar.getInstance();
//					lm.setTime(timedoc.getLastModified().toJavaDate());
//					if(lm.before(yesterday)){
//						update = true;
//					}
//				}
////			}
//			
////			System.out.println("update: " + update);
//			if(update){
//				for(int i = 0; i < 10; ++i){
//					double kokonaismaara = 0;
//					double ajoissa = 0;
//					Calendar cal = Calendar.getInstance();
//					cal.add(Calendar.WEEK_OF_YEAR, -1*i);
//					int week = cal.get(Calendar.WEEK_OF_YEAR);
//					int year = cal.get(Calendar.YEAR);
//					cal.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
//					cal.set(Calendar.HOUR_OF_DAY, 23);
//					cal.set(Calendar.MILLISECOND, 59);
//					cal.set(Calendar.MINUTE, 59);
//					
//					String toimitusvuosi = Integer.toString(year);
//					String toimitusviikko = Integer.toString(week);
//					if(toimitusviikko.length() < 2){
//						toimitusviikko = "0" + toimitusviikko;
//					}
//	  
//					String haku = toimitusvuosi + "/" + toimitusviikko;
//					String tilausid = "2FA0EA89A83F3EC5C225890B003F47D0";
//					dc = view.getAllDocumentsByKey(tilausid,true);
//					doc = dc.getFirstDocument();
//					while(doc != null){
//						++kokonaismaara;
//						Calendar toimitettu_cal = Tuotannonohjaus_cacheton.KenttatoCalendar(doc, "ToimitettuPvm");
//						
//						if(toimitettu_cal != null){
//							if(toimitettu_cal.before(cal)){
//								++ajoissa;
//							}
//						}
//						
//						next_doc = dc.getNextDocument(doc);
//						doc.recycle();
//						doc = next_doc;
//					}
//					
//					int toimitusvarmuusprosentti = (int) (100*ajoissa/kokonaismaara);
//					
//					tvdoc = view2.getDocumentByKey(haku,true);
//					if(tvdoc == null){
//						tvdoc = db2.createDocument();
//						tvdoc.replaceItemValue("form", "toimitusvarmuus");
//						tvdoc.computeWithForm(false, false);
//					}
//					tvdoc.replaceItemValue("ajoissa", ajoissa);
//					tvdoc.replaceItemValue("kokonaismaara", kokonaismaara);
//					tvdoc.replaceItemValue("toimitusvarmuusprosentti", toimitusvarmuusprosentti);
//					tvdoc.replaceItemValue("toimitusviikko", toimitusviikko);
//					tvdoc.replaceItemValue("toimitusvuosi", toimitusvuosi);
//					tvdoc.save();
//					
//					tvdoc.recycle();
//				}
//			}
//		}
//		catch(Exception e){
//			e.printStackTrace();
//		}
//		Basics.incinerate(timedoc,tvdoc,doc,next_doc,dc,view,view2,view3,db,db2);
//	}
}