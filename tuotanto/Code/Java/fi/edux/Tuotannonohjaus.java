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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;
import java.util.Vector;
import java.util.concurrent.TimeUnit;
import javax.faces.context.FacesContext;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.NotesException;
import lotus.domino.Session;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;

public class Tuotannonohjaus implements Serializable {
	private static final long serialVersionUID = 1L;
	private Vector<String> polkulista;
	private HashMap<String, Tuotantopolku> tuotantopolut;
	private HashMap<String, Tyopiste> tyopisteet;
	private static String wxf = "yyyy/ww";
	private List<Solutyo> tyot;
	private HashMap<String, Solutyo> tyot_by_oviid_tuotantostepid;
	private String haku;
	private String valittupolku;
	private String valittuvko;
	private String valittupiste;
	private String valittusarja;
	private String valittutilaus;
	private String loki;
	private double viikkokuorma;
	private Vector<String> suodatus_solu;
	private Vector<String> suodatus_vko;
	private Vector<String> suodatus_tyopiste;
	private Vector<String> lakanapisteet;
	private HashMap<String, Era> eracache;
	private HashMap<String, String> sarjaotsikot;
	private HashMap<String, Integer> sarjakoot;
	// private HashMap<String, Date> sarjapvm;
	// private HashMap<String, Date> sarjadeadline;
	private Aikatauluhallinta ath;
	private Solutyo aktiivinenvaihe;
	private String ohitetutnakyvissa;
	private Date updateTime;
	private HashMap<String, String> varustekategoriat;
	HashMap<String, Integer> aktiivinen_vaihe_by_oviid = new HashMap<String, Integer>();
	private HashMap<String, String> kiireelliset_sarjat;
	boolean check_production = true;
	HashMap<String, Integer> kapasiteetit;

	public HashMap<String, Solutyo> getTyot_by_oviid_tuotantostepid() {
		if (tyot_by_oviid_tuotantostepid == null) {
			tyot_by_oviid_tuotantostepid = new HashMap<String, Solutyo>();
		}
		return tyot_by_oviid_tuotantostepid;
	}

	public void setTyot_by_oviid_tuotantostepid(
			HashMap<String, Solutyo> tyot_by_oviid_tuotantostepid) {
		this.tyot_by_oviid_tuotantostepid = tyot_by_oviid_tuotantostepid;
	}

	public HashMap<String, Integer> getKapasiteetit() {
		if (kapasiteetit == null) {
			kapasiteetit = new HashMap<String, Integer>();
		}
		return kapasiteetit;
	}

	public void setKapasiteetit(HashMap<String, Integer> kapasiteetit) {
		this.kapasiteetit = kapasiteetit;
	}

	public HashMap<String, String> getKiireelliset_sarjat() {
		if (kiireelliset_sarjat == null) {
			kiireelliset_sarjat = new HashMap<String, String>();
		}
		return kiireelliset_sarjat;
	}

	public void setKiireelliset_sarjat(
			HashMap<String, String> kiireelliset_sarjat) {
		this.kiireelliset_sarjat = kiireelliset_sarjat;
	}

	public HashMap<String, Integer> getAktiivinen_vaihe_by_oviid() {
		if (aktiivinen_vaihe_by_oviid == null) {
			aktiivinen_vaihe_by_oviid = new HashMap<String, Integer>();
		}
		return aktiivinen_vaihe_by_oviid;
	}

	public void setAktiivinen_vaihe_by_oviid(
			HashMap<String, Integer> aktiivinen_vaihe_by_oviid) {
		this.aktiivinen_vaihe_by_oviid = aktiivinen_vaihe_by_oviid;
	}

	public HashMap<String, String> lasiaukkotiedot(Database liitehallintadb) {
		HashMap<String, String> lasiaukkotiedot = new HashMap<String, String>();
		try {
			View ovimallikohtaiset_lasikoot_view = liitehallintadb
					.getView("Ovimallikohtaiset_lasikoot");

			ViewEntryCollection vec = ovimallikohtaiset_lasikoot_view
					.getAllEntries();
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry next_ve = null;
			while (ve != null) {
				if (ve.isDocument()) {
					Document doc = ve.getDocument();
					double kpl = doc.getItemValueDouble("kpl");
					String ovimalli = doc.getItemValueString("ovimalli");
					if (kpl > 0) {
						lasiaukkotiedot.put(ovimalli, "Kyllä");
					}
				}
				next_ve = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = next_ve;
			}

			Basics.incinerate(vec, ovimallikohtaiset_lasikoot_view);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return lasiaukkotiedot;
	}

	public HashMap<String, String> lasiaukkotiedot2(Database liitehallintadb) {
		HashMap<String, String> lasiaukkotiedot = new HashMap<String, String>();
		try {
			View levikekohtaiset_valoaukkoasetukset_view = liitehallintadb
					.getView("Levikekohtaiset_valoaukkoasetukset");

			ViewEntryCollection vec2 = levikekohtaiset_valoaukkoasetukset_view
					.getAllEntries();
			ViewEntry ve2 = vec2.getFirstEntry();
			ViewEntry next_ve2 = null;
			while (ve2 != null) {
				if (ve2.isDocument()) {
					Document doc = ve2.getDocument();
					String oviid = doc.getItemValueString("oviid");
					lasiaukkotiedot.put(oviid, "Kyllä");
				}
				next_ve2 = vec2.getNextEntry(ve2);
				ve2.recycle();
				ve2 = null;
				ve2 = next_ve2;
			}

			Basics.incinerate(vec2, levikekohtaiset_valoaukkoasetukset_view);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return lasiaukkotiedot;
	}

	public String kuittaa_tyo_viivakoodilla(String viivakoodi, String kone,
			String kuittaaja) {
		if (viivakoodi == null || "".equals(viivakoodi)) {
			return "viivakoodilla_ei_loytynyt_tyota";
		}
		for (Solutyo tyo : this.getTyot()) {
			if (viivakoodi.equals(tyo.getViivakoodi())) {
				if (tyo.getTyopisteid().equals(this.getValittupiste())) {
					if (tyo.Kuittaa(kuittaaja, kone)) {
						String rivitunniste = tyo.getOvinumero();
						return "onnistui|" + rivitunniste;
					}
				}
			}
		}
		return "muu_virhe";
	}

	public HashMap<String, String> getVarustekategoriat() {
		if (varustekategoriat == null) {
			varustekategoriat = this.hae_varustekategoriat();
		}
		return varustekategoriat;
	}

	public void setVarustekategoriat(HashMap<String, String> varustekategoriat) {
		this.varustekategoriat = varustekategoriat;
	}

	public List<String> pakkausvaiheet;
	public List<String> vastaanottovaiheet;
	public List<String> tilaussarjan_tilausnumerot;

	public List<String> getVastaanottovaiheet() {
		if (vastaanottovaiheet == null) {
			vastaanottovaiheet = new Vector<String>();
		}
		return vastaanottovaiheet;
	}

	public void setVastaanottovaiheet(List<String> vastaanottovaiheet) {
		this.vastaanottovaiheet = vastaanottovaiheet;
	}

	public List<String> getTilaussarjan_tilausnumerot() {
		if (tilaussarjan_tilausnumerot == null) {
			tilaussarjan_tilausnumerot = new Vector<String>();
		}
		return tilaussarjan_tilausnumerot;
	}

	public void setTilaussarjan_tilausnumerot(
			List<String> tilaussarjan_tilausnumerot) {
		this.tilaussarjan_tilausnumerot = tilaussarjan_tilausnumerot;
	}

	public static boolean on_sahkopieli(String ovimalli) {
		if (ovimalli.toLowerCase().contains("sähkö")) {
			return true;
		}
		return false;
	}

	public static boolean on_kiintea_levike(String oviluokka, String ovimalli) {
		boolean on_kiintea_levike = false;
		if ("Muut".equals(oviluokka)) {
			on_kiintea_levike = true;
			if (ovimalli.trim().equals("VS-Ikkuna")
					|| ovimalli.contains("VS-Ikkuna tasolasi")
					|| ovimalli.contains("EK-Sivuikkuna")
					|| ovimalli.contains("EK-Yläikkuna")
					|| ovimalli.contains("EK")) {
				on_kiintea_levike = false;
			}
		}
		return on_kiintea_levike;
	}

	public boolean tarkista_pakkaustiedot(String oviid, double ovikpl) {

		Basics basics = new Basics();
		Session session = basics.getSession();
		Database db = null;
		View view1 = null;
		DocumentCollection coll = null;
		double kappalelaskuri = 0;
		boolean tiedot_ok = true;
		try {
			boolean tuotanto = false;
			if (tuotanto) {
				db = session.getDatabase("", "edux/tuotanto.nsf");
			} else {
				db = session.getDatabase("", "tuotannon_template.nsf");
			}
			view1 = db.getView("lavasijoitusbyoviid");
			coll = view1.getAllDocumentsByKey(oviid, true);
			Document doc = coll.getFirstDocument();
			Document next_doc = null;
			while (doc != null) {

				String lava = doc.getItemValueString("lava");
				if ("".equals(lava.trim())) {
					tiedot_ok = false;
				}
				int kpl = doc.getItemValueInteger("kpl");
				kappalelaskuri = kappalelaskuri + kpl;

				next_doc = coll.getNextDocument(doc);
				doc.recycle();
				doc = null;
				doc = next_doc;
			}
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(coll, view1, db);

		if (kappalelaskuri < ovikpl) {
			tiedot_ok = false;
		}
		return tiedot_ok;
	}

	public boolean on_vastaanottovaihe() {
		try {
			if (this.getVastaanottovaiheet().contains(this.getValittupiste())) {
				return true;
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return false;
	}

	public boolean on_pakkausvaihe() {
		try {
			if (this.getPakkausvaiheet().contains(this.getValittupiste())) {
				return true;
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return false;
	}

	public List<String> getPakkausvaiheet() {
		if (pakkausvaiheet == null) {
			pakkausvaiheet = new Vector<String>();
		}
		return pakkausvaiheet;
	}

	public void setPakkausvaiheet(List<String> pakkausvaiheet) {
		this.pakkausvaiheet = pakkausvaiheet;
	}

	public void osittainen_palautus_valimuistissa(String tyoid,
			double valmiina_kpl) {
		for (Solutyo st : tyot) {
			if (tyoid.equals(st.getId())) {
				st.setValmiina_kpl(valmiina_kpl);
			}
		}
	}

	public Date getUpdateTime() {
		return updateTime;
	}

	public void setUpdateTime(Date UpdateTime) {
		updateTime = UpdateTime;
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

	private String weekfrmt2(Calendar cal2) {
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
		ret = vkostr;
		return ret;

	}

	private String weekfrmt(Date cal2) {
		String ret = "";
		Calendar cal = Calendar.getInstance(Locale.GERMAN);
		cal.setMinimalDaysInFirstWeek(4);
		cal.setFirstDayOfWeek(Calendar.MONDAY);
		cal.setTime(cal2);
		cal.set(Calendar.HOUR_OF_DAY, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);
		int vko = cal.get(Calendar.WEEK_OF_YEAR);
		int vuosi = cal.get(Calendar.YEAR);
		if (vko == 1 && cal.get(Calendar.MONTH) == Calendar.DECEMBER) {
			vuosi++;
		}
		if (vko == 53 && cal.get(Calendar.MONTH) == Calendar.JANUARY) {
			vuosi--;
		}
		String vkostr = Integer.toString(vko);
		if (vkostr.length() == 1) {
			vkostr = "0" + vkostr;
		}
		ret = Integer.toString(vuosi) + "/" + vkostr;
		return ret;

	}

	public Tuotantopolku haeTuotantopolku(String solu) {
		Tuotantopolku rett = null;
		for (String avain : getTuotantopolut().keySet()) {
			Tuotantopolku tep = getTuotantopolut().get(avain);
			String[] tr = tep.getTuoteryhmat();
			for (String s : tr) {
				if (s.equals(solu)) {
					return tep;
				}

			}
		}
		return rett;
	}

	public Tuotantostep haeTuotantostep(String stepid) {
		Tuotantostep rett = null;
		if ("".equals(stepid) || stepid == null) {
			return rett;
		}
		for (String avain : getTuotantopolut().keySet()) {
			Tuotantopolku tep = getTuotantopolut().get(avain);
			if (tep.getStepit().containsKey(stepid)) {
				return tep.getStepit().get(stepid);
			}
		}
		return rett;
	}

	/**
	 * 
	 * @param stepid
	 * @return palauttaa tuotantostepid:n perusteella kyseisen stepin työpisteen
	 *         nimen.
	 */
	public String haeTyopistenimi_byStepid(String stepid) {
		String ret = "";
		for (String avain : getTuotantopolut().keySet()) {
			Tuotantopolku tep = getTuotantopolut().get(avain);
			if (tep.getStepit().containsKey(stepid)) {
				String tpid = tep.getStepit().get(stepid).getTyopisteid();
				if (getTyopisteet().containsKey(tpid)) {
					return getTyopisteet().get(tpid).getNimi();
				}
			}

		}

		return ret;
	}

	public String haeTehtavanimi(String tpid, String stepid) {
		String ret = stepid;

		Tuotantopolku tep = getTuotantopolut().get(tpid);
		if (tep != null) {
			Tuotantostep ts = tep.getStepit().get(stepid);
			if (ts != null) {
				return ts.getOtsikko();
			}
		}
		return ret;
	}

	public static Comparator<Solutyo> LUKUVERTAILU = new Comparator<Solutyo>() {
		public int compare(Solutyo t1, Solutyo t2) {

			if (t1.getJarjestys() > t2.getJarjestys()) {
				return 1;
			} else {
				if ((int) t1.getJarjestys() == (int) t2.getJarjestys()) {
					return t1.getOvinumero().compareTo(t2.getOvinumero());
				} else {
					return -1;
				}

			}

		}
	};
	
	public static Comparator<Tyopiste> TYOPISTEVERTAILU = new Comparator<Tyopiste>() {
		public int compare(Tyopiste t1, Tyopiste t2) {

			return t1.getNimi().compareTo(t2.getNimi());

		}
	};
	
	public static Comparator<Tyopiste> TYOPISTEVERTAILU2 = new Comparator<Tyopiste>() {
		public int compare(Tyopiste t1, Tyopiste t2) {

			if(t1.getAikataulu() < t2.getAikataulu()){
				return -1;
			}
			if(t1.getAikataulu() > t2.getAikataulu()){
				return 1;
			}
			return 0;

		}
	};
	public static Comparator<Tuotantostep> TUOTANTOSTEPVERTAILU = new Comparator<Tuotantostep>() {
		public int compare(Tuotantostep t1, Tuotantostep t2) {

			if (t1.getJarjestys() > t2.getJarjestys()) {
				return 1;
			} else {
				if ((int) t1.getJarjestys() == (int) t2.getJarjestys()) {
					return t1.getOtsikko().compareTo(t2.getOtsikko());
				} else {
					return -1;
				}
			}

		}
	};
	public static Comparator<Sarja> SARJAVERTAILU = new Comparator<Sarja>() {
		public int compare(Sarja t1, Sarja t2) {

			if (t1.getJarjestys() > t2.getJarjestys()) {
				return 1;
			} else {
				if ((int) t1.getJarjestys() == (int) t2.getJarjestys()) {
					return t1.getNimi().compareTo(t2.getNimi());
				} else {
					return -1;
				}
			}

		}
	};
	public static Comparator<Solutyo> PVMVERTAILU = new Comparator<Solutyo>() {
		public int compare(Solutyo t1, Solutyo t2) {

			int result = 0;

			if (t1.getVahvistettu() != null && t2.getVahvistettu() != null) {
				if (t1.getJarjestys() > t2.getJarjestys()) {
					return 1;
				}
			}

			if (result == 0) {
				if (t1.getDeadline() != null && t2.getDeadline() != null) {
					result = t1.getDeadline().compareTo(t2.getDeadline());
				}
			}
			return result;

		}
	};

	public static Comparator<Tuotantostep> tuotantostepvertailu = new Comparator<Tuotantostep>() {
		public int compare(Tuotantostep t1, Tuotantostep t2) {

			int result = 0;

			if (t1.getJarjestys() < t2.getJarjestys()) {
				result = 1;
			}
			if (t2.getJarjestys() < t1.getJarjestys()) {
				result = -1;
			}
			return result;

		}
	};

	/**
	 * Keskeneräiset Tuotanto valmis -vaiheet
	 * 
	 */
	public void Hae() {
		HashMap<String,String> paivitettavat_tilaussarjat = new HashMap<String,String>();
		Calendar c = Calendar.getInstance();
		c.add(Calendar.MINUTE, 15); // asetetaan 15 minuutin päivitysväli
		// cachelle
		setUpdateTime(c.getTime());

		ath = new Aikatauluhallinta();
		loki = "";
		tyot = new ArrayList<Solutyo>();

		String hakulause = "Form=\"Ovi\" & !@IsAvailable($Conflict) & Tuotantovalmis=\"\" & TilaussarjaID!=\"\"";

		getLoki();
		loki += hakulause;
		Basics p = new Basics();
		Session session = p.getSession();
		int max = 0;
		try {

			HashMap<String, Tavoite> vakiotavoitemap = Tavoitteet
					.getTavoitemap();
			HashMap<String, Tavoite> poikkeustavoitemap = Tavoitteet
					.hae_poikkeustavoitteet();

			HashMap<String, List<Reklamaatio>> reklamaatiot_by_oviid = Reklamaatioraportti
					.hae_reklamaatiot_by_oviid(p.getDatabase());

			Database aikatauludb = session.getDatabase("",
					"Edux/ovihallinta.nsf");
			Database sarjoitusdb = session.getDatabase("",
					"tuotannon_ohjaus.nsf");
			View karmitilaushaku = sarjoitusdb.getView("Karmitilaukset");
			View sarjahaku = sarjoitusdb.getView("TilaussarjatByTilaussarjaID");
			View nimihaku = aikatauludb.getView("(valintanimihaku)");
			View mallihaku = aikatauludb.getView("(talomallitByTalomalliID)");

			karmitilaushaku.setAutoUpdate(false);
			mallihaku.setAutoUpdate(false);
			nimihaku.setAutoUpdate(false);
			sarjahaku.setAutoUpdate(false);
			ViewEntry ve = null;
			sarjaotsikot = new HashMap<String, String>();
			sarjakoot = new HashMap<String, Integer>();
			// sarjapvm = new HashMap<String, Date>();
			Vector<String> omantuotannon_karmit = new Vector<String>();

			HashMap<String, String> lasiaukkotiedot = lasiaukkotiedot(sarjoitusdb);
			HashMap<String, String> lasiaukkotiedot2 = lasiaukkotiedot2(sarjoitusdb);

			View tilaushaku = aikatauludb.getView("(tilauksetbyTilausID)");
			tilaushaku.setAutoUpdate(false);
			SimpleDateFormat sdf2 = new SimpleDateFormat("dd.MM.yyyy HH:mm",
					Locale.GERMAN);
			View tyohaku = null;
			View valityohaku = null;
			if (check_production) {
				tyohaku = session.getDatabase("", "edux/tuotanto.nsf").getView(
						"TyotbyOviID");
				valityohaku = session.getDatabase("", "edux/tuotanto.nsf")
						.getView("Valityot");
			} else {
				tyohaku = p.getDatabase().getView("TyotbyOviID");
				valityohaku = p.getDatabase().getView("Valityot");
			}
			tyohaku.refresh();
			tyohaku.setAutoUpdate(false);
			Calendar tanaan = Calendar.getInstance();
			tanaan.set(Calendar.HOUR_OF_DAY, 0);
			tanaan.set(Calendar.MINUTE, 1);
			DocumentCollection coll = aikatauludb.search(hakulause);
			Document doc = coll.getFirstDocument();
			int printlimit = 10;
			List<String> vanhat_viikot = Arrays.asList("1", "2", "3", "4", "5",
					"6", "7");
			Calendar vanha = Calendar.getInstance();
			vanha.set(Calendar.YEAR, 2022);
			vanha.set(Calendar.MONTH, 2);
			vanha.set(Calendar.DAY_OF_MONTH, 20);
			int tuotannossa = 0;
			Calendar viikko_sitten = Calendar.getInstance();
			viikko_sitten.add(Calendar.DATE, -7);
			Calendar nelja_viikkoa_sitten = Calendar.getInstance();
			nelja_viikkoa_sitten.add(Calendar.DATE, -28);
			while (doc != null) {
				String oviid = doc.getItemValueString("OviID");
				String viivakoodi = doc.getItemValueString("viivakoodi");
				max++;

				String tilausid = doc.getItemValueString("TilausID");
				Era era = null;
				boolean lisaa_era = true;
				if (!getEracache().containsKey(tilausid)) {
					era = new Era();
					Document eradoc = tilaushaku.getDocumentByKey(tilausid,
							true);
					if (eradoc != null) {
						String tila = eradoc.getItemValueString("Tila");
						era.setKuvaus(eradoc.getItemValueString("Merkki"));
						era.setTyonimi(eradoc.getItemValueString("Merkki"));
						era
								.setNumero(eradoc
										.getItemValueString("Tilausnumero"));

						era.setTuotannossa("Tuotannossa".equals(eradoc
								.getItemValueString("Tila")));
						// if("234873".equals(viivakoodi)){
						// System.out.println("1: " + era.isTuotannossa());
						// }
//						if("29068".equals(era.getNumero())){
//							System.out.println("tila: " + tila);
//						}
//						if (!era.isTuotannossa() && !"Toimitettu".equals(tila) && !"Valmis".equals(tila)) {
////							if("29068".equals(era.getNumero())){
////								System.out.println("in");
////							}
//							era.setTuotannossa("Tilausvahvistus".equals(eradoc
//									.getItemValueString("Tila")));
//							// if("234873".equals(viivakoodi)){
//							// System.out.println("2: " + era.isTuotannossa());
//							// }
//							if (!era.isTuotannossa()) {
//								Date toimitettu = Basics.KenttatoDate(eradoc,
//										"toimitettupvm");
//								// if("234873".equals(viivakoodi)){
//								// System.out.println("3: " +
//								// era.isTuotannossa());
//								// }
//								if (toimitettu != null) {
//									Calendar toimitettu_cal = Calendar
//											.getInstance();
//									toimitettu_cal.setTime(toimitettu);
//									// if("234873".equals(viivakoodi)){
//									// System.out.println("4: " +
//									// era.isTuotannossa());
//									// }
//									if (toimitettu_cal.after(viikko_sitten)) {
//										era.setTuotannossa(true);
//									}
//								}
//							}
//						}
						// if("234873".equals(viivakoodi)){
						// System.out.println("5: " + era.isTuotannossa());
						// }
						era.setToimitusviikko(eradoc
								.getItemValueString("Toimitusviikko"));
						era.setToimitusvuosi(eradoc
								.getItemValueString("Toimitusvuosi"));

						era.setToimitusaika(Basics.WeektoDate(era
								.getToimitusviikko(), era.getToimitusvuosi()));
						if (era.getToimitusaika() != null
								&& !era.isTuotannossa()) {
							// if("234873".equals(viivakoodi)){
							// System.out.println("6: " + era.isTuotannossa());
							// }
							Calendar toimitusaika_cal = Calendar.getInstance();
							toimitusaika_cal.setTime(era.getToimitusaika());
							if (toimitusaika_cal.after(nelja_viikkoa_sitten)) {
								era.setTuotannossa(true);
							}
						}
						// if("234873".equals(viivakoodi)){
						// System.out.println("7: " + era.isTuotannossa());
						// }
						if (lisaa_era) {
							getEracache().put(tilausid, era); // Laitetaan
							// tilauksen
							// tietoja välimuistiin.
						}
						Basics.incinerate(eradoc);
					}
				} else {
					if (lisaa_era) {
						era = getEracache().get(tilausid);
					}
				}

				Date tpvm = null;
				Date valmis = null;
				String sarjaid = "";
				if ("2019".equals(era.getToimitusvuosi())
						|| "2018".equals(era.getToimitusvuosi())) {
					era.setTuotannossa(false);
				} else {
					tpvm = era.getToimitusaika();
					valmis = Basics.KenttatoDate(doc, "Tuotantovalmis");
					sarjaid = doc.getItemValueString("TilaussarjaID");
					
				}
				// if("B8E63DAB0993D4DAC225852E002D5771".equals(oviid)){
				// System.out.println(valmis + " - " + tpvm + " - " +
				// era.isTuotannossa());
				// }
				// if("234873".equals(viivakoodi)){
				// System.out.println(valmis + " - " + tpvm + " - " +
				// era.isTuotannossa() + " - " + era.getNumero() + " - " +
				// era.getKuvaus());
				// }

				if (valmis == null && tpvm != null && era.isTuotannossa()) {
					boolean lisaa = true;
					// if("234873".equals(viivakoodi)){
					// System.out.println(lisaa);
					// }
					if (!sarjaotsikot.containsKey(sarjaid)) {
						ve = sarjahaku.getEntryByKey(sarjaid, true);
						if (ve != null) {
							String sarjan_nimi = ve.getColumnValues()
									.elementAt(1).toString();
							sarjaotsikot.put(sarjaid, sarjan_nimi);
							
							Document sarjadoc = ve.getDocument();
							String toivottu_tuotantopaiva = sarjadoc.getItemValueString("toivottu_tuotantopaiva");
							String toivottu_tuotantoviikko = sarjadoc.getItemValueString("toivottu_tuotantoviikko");
							String toivottu_tuotantovuosi = sarjadoc.getItemValueString("toivottu_tuotantovuosi");
							String lukittu_tuotantoviikko = sarjadoc.getItemValueString("lukittu_tuotantoviikko");
//							String lukittu_tuotantovuosi = sarjadoc.getItemValueString("lukittu_tuotantovuosi");
							try{
								if(!"".equals(toivottu_tuotantoviikko) && "".equals(lukittu_tuotantoviikko)){
									SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
									Calendar toivottu_tuotantoviikko_cal = Calendar.getInstance();
									int tuotantoviikko = Integer.parseInt(toivottu_tuotantoviikko);
									toivottu_tuotantoviikko_cal.set(Calendar.WEEK_OF_YEAR, tuotantoviikko);
									if(!"".equals(toivottu_tuotantovuosi)){
										int tuotantovuosi = Integer.parseInt(toivottu_tuotantovuosi);
										toivottu_tuotantoviikko_cal.set(Calendar.YEAR, tuotantovuosi);
									}
									toivottu_tuotantoviikko_cal.set(Calendar.DAY_OF_WEEK, Calendar.WEDNESDAY);
									if("ma".equals(toivottu_tuotantopaiva)){
										toivottu_tuotantoviikko_cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
									}
									if("ti".equals(toivottu_tuotantopaiva)){
										toivottu_tuotantoviikko_cal.set(Calendar.DAY_OF_WEEK, Calendar.TUESDAY);
									}
									if("to".equals(toivottu_tuotantopaiva)){
										toivottu_tuotantoviikko_cal.set(Calendar.DAY_OF_WEEK, Calendar.THURSDAY);
									}
									if("pe".equals(toivottu_tuotantopaiva)){
										toivottu_tuotantoviikko_cal.set(Calendar.DAY_OF_WEEK, Calendar.FRIDAY);
									}
									tpvm = toivottu_tuotantoviikko_cal.getTime();
//									System.out.println(sarjan_nimi + ": " + sdf.format(toivottu_tuotantoviikko_cal.getTime()));
									
//									if("".equals(lukittu_tuotantoviikko)){
//									System.out.println("lukitaan tuotantoviikko");
//										sarjadoc.replaceItemValue("lukittu_tuotantoviikko", toivottu_tuotantoviikko);
//										sarjadoc.replaceItemValue("lukittu_tuotantovuosi", toivottu_tuotantovuosi);
//										sarjadoc.save();
//									}
								}
							}
							catch(Exception e){
								e.printStackTrace();
							}
							String karmitilausid = sarjadoc
									.getItemValueString("karmitilausid");
							if (!"".equals(karmitilausid)) {
								Document karmitilausdoc = karmitilaushaku
										.getDocumentByKey(karmitilausid, true);

								if (karmitilausdoc != null) {
									if (karmitilausdoc
											.hasItem("oman_tuotannon_ovet")) {
										Vector<String> ovilista = karmitilausdoc
												.getItemValue("oman_tuotannon_ovet");
										ovilista = this
												.tarkista_multivaluefieldin_tietojen_haku(
														karmitilausdoc,
														ovilista,
														"oman_tuotannon_ovet");
										for (String s : ovilista) {
											if (!omantuotannon_karmit
													.contains(s)) {
												omantuotannon_karmit.add(s);
											}
										}
									}
									Basics.incinerate(karmitilausdoc);
								}
							}
							Basics.incinerate(sarjadoc, ve);
						} else {
							// tilaussarjaa ei löytynyt. testiovia
							lisaa = false;
						}

					}
					// if("234862".equals(viivakoodi)){
					// System.out.println(lisaa);
					// }
					if (lisaa) {

						boolean print = false;
						if (printlimit > 0) {
							printlimit--;
							print = true;
						}

						// Tilaus Ovimalli Merkki Rakenne Väri Kpl Ovimitat
						// 12728 Rasmus uo
						// testitilaus
						// Matalaenergiarakenne 9005 1 1290 X 2090
						String karmien_tuotantopolku = doc
								.getItemValueString("karmien_tuotantopolku");

						Tuotetiedot tt = new Tuotetiedot();
						tt.setId(oviid);
						tt.setKorkeus(Basics.stripNonDigits(doc
								.getItemValueString("Ovikorkeus")));
						tt.setLeveys(Basics.stripNonDigits(doc
								.getItemValueString("Ovileveys")));
						tt.setMerkki(era.getKuvaus());
						tt.setTilausnumero(era.getNumero());
						String rakenne = doc.getItemValueString("Ovirakenne");
						tt.setRakenneid(rakenne);
						tt.setOviluokka(doc.getItemValueString("oviluokka"));
						tt.setOvityyppi(doc.getItemValueString("ovityyppi"));
						tt.setPariovitieto(doc.getItemValueString("pariovi"));
						if (!"".equals(rakenne)) {
							ViewEntry nve = nimihaku.getEntryByKey(rakenne,
									true);
							if (nve != null) {
								String valintanimi = nve.getColumnValues()
										.elementAt(1).toString();
								tt.setRakenne(valintanimi);
								Basics.incinerate(nve);
							}
						}
						String malli = doc.getItemValueString("Ovimalli");
						if (!"".equals(malli)) {
							Document mallidoc = mallihaku.getDocumentByKey(
									malli, true);
							if (mallidoc != null) {
								tt.setMalli(mallidoc
										.getItemValueString("Talomalli"));
								Basics.incinerate(mallidoc);
							}
						}

						boolean ovella_on_laseja = false;
						// Mikäli ovimallikohtaisissa asetuksissa ovella on
						// laseja
						// ovi tulkitaan lasilliseksi
						if (lasiaukkotiedot.get(malli) != null) {
							ovella_on_laseja = true;
						}
						// Mikäli räätälöidyissä ovikohtaisissa asetuksissa
						// ovella on laseja
						// ovi tulkitaan lasilliseksi
						if (lasiaukkotiedot2.get(oviid) != null) {
							ovella_on_laseja = true;
						}

						String oviluokka = doc.getItemValueString("Oviluokka");
						String ovityyppi = doc.getItemValueString("Ovityyppi");
						// String viivakoodi = doc
						// .getItemValueString("viivakoodi");
						int nro = (int) doc.getItemValueDouble("nro");
						HashMap<String, String> varit = Basics
								.pintakasittelyvarit(nimihaku, doc);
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
						if ("alihankittu ei maalata"
								.equals(karmien_tuotantopolku)) {
							alihankittu_karmi = true;
							karmi_taytyy_maalata = false;
						}

						if (ulkovari.toLowerCase().contains("valkoinen")
								&& sisavari.toLowerCase().contains("valkoinen")) {
							karmi_taytyy_maalata = false;
						}
						tt.setKpl(doc.getItemValueDouble("Kpl"));
						era.getTuotteet().put(oviid, tt);

						String karmipolku = "";
						String tuotantopolkuid = "";
						if ("parvekeovi".equals(oviluokka.toLowerCase())
								&& "alumiinipintaiset".equals(ovityyppi
										.toLowerCase())) {
							tuotantopolkuid = "E5185409E86CB9C0C22584D5002C8196"; // alumiinipintaiset
							karmipolku = "C21C5F7AF9E3426BC22584E90044BE9F";
							// kuultokäsiteltävät värit

							boolean kuultokasitelty = false;
							if (!sisavari.toLowerCase().contains("valkoinen")
									&& !sisavari.toLowerCase().contains(
											"erikoisväri poa sp")
									&& !sisavari.toLowerCase().contains(
											"himmeä lakka")) {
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
								|| "hdf-pintaiset".equals(ovityyppi
										.toLowerCase())
								|| "den".equals(ovityyppi
										.toLowerCase())
								|| Tuotannonohjaus.on_kiintea_levike(oviluokka,
										malli)) {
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
						tt.setTuotantopolkuid(tuotantopolkuid);

						Document kuittausdoc = tyohaku.getDocumentByKey(oviid,
								true);

						lisaaTyolistaan(tt, print, ovella_on_laseja,
								viivakoodi, sisavari, ulkovari, sarjakoot,
								reklamaatiot_by_oviid, tuotantopolkuid,
								kuittausdoc, era, oviid, tanaan, sdf2, tpvm,
								tilausid, sarjaid, doc);

						String karmi = doc.getItemValueString("Karmisyvyys");
						String nro2 = "";
						if (kuittausdoc != null) {
							nro2 = kuittausdoc.getItemValueString("nro");
						}
						Basics.incinerate(kuittausdoc);

						// TODO:
						// karmien ja kynnysten lisäys
						if (!"".equals(karmi) && (!"".equals(karmipolku))) {
							ViewEntry nve = nimihaku.getEntryByKey(karmi, true);
							if (nve != null) {
								String valintanimi = nve.getColumnValues()
										.elementAt(1).toString();
								if (!"ei karmia".equals(valintanimi
										.toLowerCase())) {

									// if("Ulko-ovi".equals(oviluokka) ||
									// "hdf-pintaiset".equals(ovityyppi.toLowerCase())
									// || "Viennin ovet".equals(oviluokka)){
									// return true;
									// }

									// ovelle valittu karmi.
									String kuittausid = oviid + "karmi";
									kuittausdoc = tyohaku.getDocumentByKey(
											kuittausid, true);

									lisaaTyolistaan(tt, print,
											ovella_on_laseja, viivakoodi,
											sisavari, ulkovari, sarjakoot,
											reklamaatiot_by_oviid, karmipolku,
											kuittausdoc, era, kuittausid,
											tanaan, sdf2, tpvm, tilausid,
											sarjaid, doc);
									Basics.incinerate(kuittausdoc);

								}
								Basics.incinerate(nve);
							}
						}

						String kynnys = doc.getItemValueString("kynnys");
						if (!"".equals(kynnys)) {
							ViewEntry nve = nimihaku
									.getEntryByKey(kynnys, true);
							if (nve != null) {
								String valintanimi = nve.getColumnValues()
										.elementAt(1).toString();
								if (!"ei kynnystä".equals(valintanimi
										.toLowerCase())) {
									// ovelle valittu kynnys.
									String kuittausid = oviid + "kynnys";
									kuittausdoc = tyohaku.getDocumentByKey(
											kuittausid, true);
									tuotantopolkuid = "4BD3951D1FDECDE0C22584E900465119";
									lisaaTyolistaan(tt, print,
											ovella_on_laseja, viivakoodi,
											sisavari, ulkovari, sarjakoot,
											reklamaatiot_by_oviid,
											tuotantopolkuid, kuittausdoc, era,
											kuittausid, tanaan, sdf2, tpvm,
											tilausid, sarjaid, doc);

								}
								Basics.incinerate(nve);
							}
						}

					}

				}

				Document nextd = coll.getNextDocument(doc);
				doc.recycle();
				doc = null;
				doc = nextd;

				if (max >= 20) {
					// doc = null;
				}

			}

			ViewEntryCollection vec = null;
			// // manuaalisesti syötettyjen töiden haku ->
			// vec = valityohaku.getAllEntries();
			// ve = vec.getFirstEntry();
			// while (ve != null) {
			//
			// if (ve.isDocument()) {
			// Document vedoc = ve.getDocument();
			//
			// Solutyo st = new Solutyo();
			// st.setEra(vedoc.getItemValueString("Kuvaus"));
			// // st.setKommentit(vedoc.getItemValue("Kommentit"));
			//
			// // String kommenttiStringValue =
			// // vedoc.getItemValueString("kommentit").trim();
			// Vector<String> kommentit = vedoc.getItemValue("kommentit");
			// kommentit = this.tarkista_multivaluefieldin_tietojen_haku(
			// vedoc, kommentit, "kommentit");
			// // if(kommentit.size() == 0){
			// // if(!"".equals(kommenttiStringValue)){
			// // kommentit.add(kommenttiStringValue);
			// // }
			// // }
			// st.getKommentit().addAll(kommentit);
			//
			// st.setTyopisteid(vedoc.getItemValueString("TyopisteID"));
			// st.setId(vedoc.getUniversalID());
			// st.setKesto(vedoc.getItemValueDouble("Kesto"));
			// st.setVahvistettu(Basics.KenttatoDate(vedoc, "Pvm"));
			// if (st.getVahvistettu() != null) {
			//
			// st.setVko(weekfrmt(st.getVahvistettu()));
			// if (!getSuodatus_vko().contains(st.getVko())) {
			// getSuodatus_vko().add(st.getVko());
			// }
			// tyot.add(st);
			// }
			// vedoc.recycle();
			// vedoc = null;
			// }
			//
			// ViewEntry nextve = vec.getNextEntry(ve);
			// ve.recycle();
			// ve = null;
			// ve = nextve;
			// }

			// <- manuaalisesti syötettyjen töiden haku
//			System.out.println("i: " + i);

			if (suodatus_vko != null) {
				Collections.sort(suodatus_vko);
			}
			// Collections.sort(tyot,PVMVERTAILU);
			Basics.incinerate(aikatauludb, tyohaku, valityohaku, tilaushaku,sarjahaku,
					coll, vec, nimihaku);

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	public static double hae_kpl_valmiina(List<String> valmiina_kpl_lista,
			Solutyo solutyo) {

		for (String rivi : valmiina_kpl_lista) {
			String tuotantostepid = rivi.substring(0, rivi.indexOf("|"));
			if (tuotantostepid.equals(solutyo.getTuotantostepid())) {
				String maara = rivi.substring(rivi.indexOf("|") + 1, rivi
						.length());
				if (rivi.contains("&")) {
					maara = rivi.substring(rivi.indexOf("|") + 1, rivi
							.indexOf("&"));
				}
				Double maarakpl = Double.parseDouble(maara);
				return maarakpl;
			}
		}
		return 0;
	}

	public static List<Osittaiskuittausrivi> hae_osittaiskuittaushistoria(
			SimpleDateFormat sdf, List<String> osittaiskuittaushistoria,
			Solutyo solutyo) {
		List<Osittaiskuittausrivi> osittaiskuittausrivit = new Vector<Osittaiskuittausrivi>();
		for (String rivi : osittaiskuittaushistoria) {
			String tuotantostepid = rivi.substring(0, rivi.indexOf("|"));
			if (tuotantostepid.equals(solutyo.getTuotantostepid())) {

				String maara = rivi.substring(rivi.indexOf("|") + 1, rivi
						.length());
				String aika = null;
				String kone = null;
				if (rivi.contains("&")) {
					maara = rivi.substring(rivi.indexOf("|") + 1, rivi
							.indexOf("&"));
					if (rivi.contains("#")) {
						aika = rivi.substring(rivi.indexOf("&") + 1, rivi
								.indexOf("#"));
						kone = rivi.substring(rivi.indexOf("#") + 1, rivi
								.length());
					} else {
						aika = rivi.substring(rivi.indexOf("&") + 1, rivi
								.length());
					}
				}
				int maarakpl = Integer.parseInt(maara);
				if (aika != null) {
					Osittaiskuittausrivi okr = new Osittaiskuittausrivi();
					okr.setKpl(maarakpl);
					okr.setKone(kone);
					Calendar cal = Calendar.getInstance();
					try {
						cal.setTime(sdf.parse(aika));
						okr.setDate(cal);
						osittaiskuittausrivit.add(okr);
					} catch (ParseException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
		}
		return osittaiskuittausrivit;
	}

	private void lisaaTyolistaan(Tuotetiedot tt, boolean print,
			boolean ovella_on_laseja, String viivakoodi, String sisavari,
			String ulkovari, HashMap<String, Integer> sarjakoot,
			HashMap<String, List<Reklamaatio>> reklamaatiot_by_oviid,
			String tuotantopolkuid, Document kuittausdoc, Era era, String teid,
			Calendar tanaan, SimpleDateFormat sdf2, Date tpvm, String tilausid,
			String sarjaid, Document doc) {
		try {
			HashMap<String, String> kuittaukset = new HashMap<String, String>();
			HashMap<String, String> keskeytykset = new HashMap<String, String>();
			HashMap<String, String> vahvistukset = new HashMap<String, String>();
			HashMap<String, String> aloitukset = new HashMap<String, String>();
			HashMap<String, String> jarjestykset = new HashMap<String, String>();
			HashMap<String, String> ohitukset = new HashMap<String, String>();
			String pariovi = doc.getItemValueString("pariovi");
			String formatted = String.format("%02d", doc
					.getItemValueInteger("Nro"));
			String ovinro = formatted;

			String ovinro2 = era.getNumero() + "/" + ovinro;
			double kesto = 1.0;
			double kpl = doc.getItemValueDouble("Kpl");

			List<String> seuraavan_stepin_idt = new Vector<String>();
			String viimeisen_kuittauksen_tuotantostepid = "";
			if (kuittausdoc != null) {

				// String uusi_tilaussarjaid =
				// kuittausdoc.getItemValueString("uusi_tilaussarjaid");
				// if("234873".equals(viivakoodi)){
				// System.out.println("uusi_tilaussarjaid: " +
				// uusi_tilaussarjaid);
				// }
				// if(!"".equals(uusi_tilaussarjaid.trim())){
				// sarjaid = uusi_tilaussarjaid;
				// }
				Vector<String> sM = kuittausdoc.getItemValue("Kuittaukset");
				sM = this.tarkista_multivaluefieldin_tietojen_haku(kuittausdoc,
						sM, "Kuittaukset");
				// Kuittauksissa on tuotantosteppien valmistumiskuittaukset
				for (int i = 0; i < sM.size(); i++) {
					String arvo = sM.elementAt(i).toString();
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
					kuittaukset.put(tsid, kuittauspv + "|" + kuittaaja + "|"
							+ kone);
					if (i == sM.size() - 1) {
						viimeisen_kuittauksen_tuotantostepid = tsid;
					}
				}

				Vector<String> ssi = kuittausdoc
						.getItemValue("seuraavan_stepin_idt");
				seuraavan_stepin_idt = this
						.tarkista_multivaluefieldin_tietojen_haku(kuittausdoc,
								ssi, "seuraavan_stepin_idt");

				sM = kuittausdoc.getItemValue("Keskeytykset");
				sM = this.tarkista_multivaluefieldin_tietojen_haku(kuittausdoc,
						sM, "Keskeytykset");
				// Keskeytyksissä on merkintä, jos työ on jouduttu keskeyttämään
				// tuotannossa
				for (int i = 0; i < sM.size(); i++) {
					String arvo = sM.elementAt(i).toString();
					if (arvo.contains("|")) {
						String[] value_split = arvo.split("\\|");
						keskeytykset.put(value_split[0], value_split[1]);
					}
				}

				sM = kuittausdoc.getItemValue("Ohitukset");
				sM = this.tarkista_multivaluefieldin_tietojen_haku(kuittausdoc,
						sM, "Ohitukset");
				// Ohituksissa on merkintä, jos työnjohto on halunnut ohittaa
				// kyseisen vaiheen työjonossa
				for (int i = 0; i < sM.size(); i++) {
					String arvo = sM.elementAt(i).toString();
					if (arvo.contains("|")) {
						String[] value_split = arvo.split("\\|");
						ohitukset.put(value_split[0], value_split[1]);
					}
				}

				sM = kuittausdoc.getItemValue("Vahvistukset");
				sM = this.tarkista_multivaluefieldin_tietojen_haku(kuittausdoc,
						sM, "Vahvistukset");
				// Vahvistuksissa on vahvistetut vaiheen aloituspäivät
				// Jos vahvistettua päivää ei ole, käytetään ohjelman laskemaa
				// päivää
				for (int i = 0; i < sM.size(); i++) {
					String arvo = sM.elementAt(i).toString();
					if (arvo.contains("|")) {
						String[] value_split = arvo.split("\\|");
						vahvistukset.put(value_split[0], value_split[1]);
					}
				}

				sM = kuittausdoc.getItemValue("Aloitukset");
				sM = this.tarkista_multivaluefieldin_tietojen_haku(kuittausdoc,
						sM, "Aloitukset");
				// Aloitukset -kenttään tulee vaiheen aloituspäivä, kun työ
				// merkitään tuotannossa aloitetuksi
				for (int i = 0; i < sM.size(); i++) {
					String arvo = sM.elementAt(i).toString();
					if (arvo.contains("|")) {
						String[] value_split = arvo.split("\\|");
						aloitukset.put(value_split[0], value_split[1]);
					}
				}
				sM = kuittausdoc.getItemValue("Jarjestykset");
				sM = this.tarkista_multivaluefieldin_tietojen_haku(kuittausdoc,
						sM, "Jarjestykset");
				// Järjestykset -kenttään tulee vaiheen järjestysnumero
				for (int i = 0; i < sM.size(); i++) {
					String arvo = sM.elementAt(i).toString();
					if (arvo.contains("|")) {
						String[] value_split = arvo.split("\\|");
						jarjestykset.put(value_split[0], value_split[1]);
					}
				}

			}
			// räjäytetään ovi tuotantopolun mukaiseksi työpoluksi
			Tuotantopolku tp = getTuotantopolut().get(tuotantopolkuid);
			if (tp != null) {
				if (tp.getIndeksi() > 0) {
					kesto = kesto * (tp.getIndeksi() / 100);
				}

				boolean printxx = false;
				if ("27211/E1/01".equals(ovinro2)) {
					printxx = true;
				}
				boolean printx = false;
				if ("3F6280DD3FCB6578C225879C002E9519".equals(teid)) {
					printx = false;
				}
				if ("30081/01".equals(ovinro2)) {
				}
				for (String avain : tp.getStepit().keySet()) {
					Tuotantostep ts = tp.getStepit().get(avain);
					if (!ovella_on_laseja) {
						if (ts.getOtsikko().toLowerCase().contains(
								"(lasikehät)")) {
							continue;
						}
						if (ts.getOtsikko().toLowerCase().contains("(lasit)")) {
							continue;
						}
					}
					Solutyo st = new Solutyo();
					st.setToimitusviikko(era.getToimitusviikko());
					st.setTuotantosarjan_nimi(this.getSarjaotsikot().get(
							sarjaid));
					// st.setOvimalli(tt.getMalli());
					st.setOvirakenne(tt.getRakenne());
					st.setSeuraavan_stepin_idt(seuraavan_stepin_idt);

					// Jos seuraavan stepin id:t tyhjä niin vaihtoehtoja on
					// kaksi:
					// joko kyseessä on työ jolle ei ole vielä tehty mitään
					// tai työ joka on edennyt tuotannossa ennen päivitystä,
					// jossa työpisteellä sallitaan näkyä vain aktiiviset työt
					// if (st.getSeuraavan_stepin_idt().size() < 1) {

					if (tp.getSteplista().size() > 0) {
						Tuotantostep eka_step = tp.getSteplista().get(0);
						double eka_indeksi = eka_step.getJarjestys();

						// Kuittauksia ei ole, työlle ei siis ole tehty
						// mitään
						if ("".equals(viimeisen_kuittauksen_tuotantostepid)) {
							for (Tuotantostep step : tp.getSteplista()) {
								if (Math.abs(eka_indeksi - step.getJarjestys()) < 0.1) {
									st.getSeuraavan_stepin_idt().add(
											step.getId());
								}
							}
						}
						// Kuittauksia on, etsitään ensin viimeisen
						// kuittauksen indeksi
						// ja lisätää sitten seuraavan stepin idt
						else {

							// etsitään ensin viimeisen kuittauksen indeksi
							double viimeisen_kuittauksen_indeksi = 0;
							double seuraavan_kuittauksen_indeksi = 0;
							boolean stop = false;
							for (Tuotantostep step : tp.getSteplista()) {

								if (stop
										&& step.getJarjestys() > viimeisen_kuittauksen_indeksi) {
									seuraavan_kuittauksen_indeksi = step
											.getJarjestys();
									break;
								}
								if (step.getId().equals(
										viimeisen_kuittauksen_tuotantostepid)) {
									viimeisen_kuittauksen_indeksi = step
											.getJarjestys();
									stop = true;
								}
							}

							List<String> viimeisen_kuittaustason_idt_ilman_vastaanottoa = new Vector<String>();
							List<String> viimeisen_kuittaustason_idt = new Vector<String>();
							List<String> seuraavan_kuittaustason_idt = new Vector<String>();
							// täytä viimeisten ja suraavien kuittausten listat
							for (Tuotantostep step : tp.getSteplista()) {
								if (Math.abs(seuraavan_kuittauksen_indeksi
										- step.getJarjestys()) < 0.1) {
									seuraavan_kuittaustason_idt.add(step
											.getId());
								}
								if (Math.abs(viimeisen_kuittauksen_indeksi
										- step.getJarjestys()) < 0.1) {
									if (!step.getOtsikko().toLowerCase()
											.contains("vastaanotto")) {
										viimeisen_kuittaustason_idt_ilman_vastaanottoa
												.add(step.getId());
									}
									viimeisen_kuittaustason_idt.add(step
											.getId());
								}
							}

							boolean nykyisella_kuittaustasolla_viela_tuotantovaiheita = false;
							for (String kuittausid : viimeisen_kuittaustason_idt_ilman_vastaanottoa) {
								if (kuittaukset.get(kuittausid) == null) {
									nykyisella_kuittaustasolla_viela_tuotantovaiheita = true;
								}
							}
							if (printx) {
							}

							if (nykyisella_kuittaustasolla_viela_tuotantovaiheita) {
								st
										.setSeuraavan_stepin_idt(viimeisen_kuittaustason_idt);
							} else {
								st
										.setSeuraavan_stepin_idt(seuraavan_kuittaustason_idt);
							}

						}
					}
					st.setJarjestys((int) ts.getJarjestys());
					st.setSisavari(sisavari);
					st.setUlkovari(ulkovari);
					st.setEra(era.getNumero());
					st.setOvinumero(era.getNumero() + "/" + ovinro);
					st.setOviid(teid);
					st.setTuotantostepid(ts.getId());
					if (kuittausdoc != null) {
						// st.setValmiina_kpl(kuittausdoc
						// .getItemValueDouble("valmiina_kpl"));

						Vector<String> valmiina_kpl_lista = kuittausdoc
								.getItemValue("valmiina_kpl_lista");
						valmiina_kpl_lista = this
								.tarkista_multivaluefieldin_tietojen_haku(
										kuittausdoc, valmiina_kpl_lista,
										"valmiina_kpl_lista");
						valmiina_kpl_lista = this
								.tarkista_multivaluefieldin_tietojen_haku(
										kuittausdoc, valmiina_kpl_lista,
										"valmiina_kpl_lista");
						st.setValmiina_kpl(hae_kpl_valmiina(valmiina_kpl_lista,
								st));
						Vector<String> konetiedot = kuittausdoc
								.getItemValue("konetiedot");
						konetiedot = Tuotannonohjaus
								.tarkista_multivaluefieldin_tietojen_haku(
										kuittausdoc, konetiedot, "konetiedot");

						Vector<String> osittaiskuittaushistoria = kuittausdoc
								.getItemValue("osittaiskuittaushistoria");
						osittaiskuittaushistoria = this
								.tarkista_multivaluefieldin_tietojen_haku(
										kuittausdoc, osittaiskuittaushistoria,
										"osittaiskuittaushistoria");

						st
								.setOsittaiskuittausrivit(hae_osittaiskuittaushistoria(
										sdf2, osittaiskuittaushistoria, st));
						// st.setKonetiedot(hae_konetiedot(konetiedot));
						st.setId(kuittausdoc.getUniversalID());
						st.setKiireellinen(kuittausdoc
								.getItemValueString("kiireellinen"));
						// if (kuittausdoc.hasItem("Kommentit")){
						// st.setKommentit(kuittausdoc.getItemValue("Kommentit"));
						// }
						// String kommenttiStringValue =
						// kuittausdoc.getItemValueString("kommentit").trim();

						Vector<String> kommentit = kuittausdoc
								.getItemValue("kommentit");
						kommentit = this
								.tarkista_multivaluefieldin_tietojen_haku(
										kuittausdoc, kommentit, "kommentit");
						// if(kommentit.size() == 0){
						// if(!"".equals(kommenttiStringValue)){
						// kommentit.add(kommenttiStringValue);
						// }
						// }
						st.getKommentit().addAll(kommentit);
					}
					st.setTuotantopolkuid(tp.getId());
					st.setTyopisteid(ts.getTyopisteid());
					st.setKuittausvaihe(ts.isKuittausvaihe());
					st.setTyopisteen_nimi(ts.getOtsikko());
					st.setTilausid(tilausid);
					st.setTuotantosarjaid(sarjaid);
					if ("Kyllä".equals(st.getKiireellinen())) {
						this.getKiireelliset_sarjat().put(
								st.getTuotantosarjaid(),
								st.getTuotantosarjaid());
					}
					st.setKpl(kpl);
					st.setKuvaus(tp.getNimi());
					Tyopiste t = getTyopisteet().get(ts.getTyopisteid());
					if (t != null) {
						Date dl = ath.lisaaTyopaivia(tpvm, t.getAikataulu(),
								ath);
						st.setDeadline(dl);
					}

					if (aloitukset.containsKey(st.getTuotantostepid())) {

						Date pdate;
						try {
							pdate = sdf2.parse(aloitukset.get(st
									.getTuotantostepid()));
							st.setTila("Aloitettu");
							st.setAloitettu(pdate);
						} catch (ParseException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}

					}

					if (keskeytykset.containsKey(st.getTuotantostepid())) {

						Date pdate;
						try {
							pdate = sdf2.parse(keskeytykset.get(st
									.getTuotantostepid()));
							st.setTila("Keskeytetty");
							st.setKeskeytetty(pdate);
						} catch (ParseException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}

					}

					if (kuittaukset.containsKey(st.getTuotantostepid())) {

						Date pdate = null;
						try {
							String[] value_split = kuittaukset.get(
									st.getTuotantostepid()).split("\\|");
							int sarakei = 0;
							for (String sarakearvo : value_split) {
								sarakei++;
								if (sarakei == 1) {
									pdate = sdf2.parse(sarakearvo);

								}
								if (sarakei == 2) {
									st.setKuittaaja(sarakearvo);
								}
								if (sarakei == 3) {
									// if(!"null".equals(sarakearvo)){
									st.setKone(sarakearvo);
									// }
								}
							}
							st.setKuitattu(pdate);
							st.setTila("Valmis");
						} catch (ParseException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}

					}

					if (vahvistukset.containsKey(st.getTuotantostepid())) {

						Date pdate;
						try {
							pdate = sdf2.parse(vahvistukset.get(st
									.getTuotantostepid()));
							st.setVahvistettu(pdate);
						} catch (ParseException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}

					}
					if (ohitukset.containsKey(st.getTuotantostepid())) {

						Date pdate;
						try {
							pdate = sdf2.parse(ohitukset.get(st
									.getTuotantostepid()));
							st.setOhitettu(pdate);
						} catch (ParseException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}

					}
					if (jarjestykset.containsKey(st.getTuotantostepid())) {
						int jarj;
						jarj = Integer.parseInt(jarjestykset.get(st
								.getTuotantostepid()));
						st.setJarjestys(jarj);
					}

					if (ts.getProsentti() > 0) {
						st.setKesto(kesto * (ts.getProsentti() / 100));
					}

					Calendar eilen = Calendar.getInstance();
					eilen.add(Calendar.DATE, -1);
					// if(st.getVahvistettu())
					Calendar tanaan2 = Calendar.getInstance();

					tanaan2.add(Calendar.DATE, -1);
					tanaan2.set(Calendar.HOUR_OF_DAY, 23);
					tanaan2.set(Calendar.MINUTE, 59);
					if (st.getVahvistettu() == null) {
						st.setVahvistettu(st.getDeadline());
						if (st.getDeadline().before(tanaan2.getTime())) {
							st.setVahvistettu(eilen.getTime());
							st.setMyohassa(true);
						}
						st.setVahvistamaton(true);
					} else if (st.getVahvistettu().before(tanaan2.getTime())) {
						st.setVahvistettu(eilen.getTime());
						st.setMyohassa(true);

					}

					if (st.getVahvistettu() != null) {
						st.setVko(weekfrmt(st.getVahvistettu()));
					} else if (st.getDeadline() != null) {
						st.setVko(weekfrmt(st.getDeadline()));
					}

					if (!getSuodatus_vko().contains(st.getVko())) {
						getSuodatus_vko().add(st.getVko());
					}

					// Lisätään tieto reklamaatioista
					List<Reklamaatio> rekut = reklamaatiot_by_oviid.get(st
							.getOviid());
					if (rekut != null) {
						for (Reklamaatio reklamaatio : rekut) {
							st.setPalautettu_vaiheeseen(reklamaatio
									.getPalautusvaiheid());
							st.setPalautettu_vaiheesta(reklamaatio
									.getPalautettuvaiheesta());
							st.setPalautuskommentti(reklamaatio.getSyy());
							break;
						}
					}
					st.setViivakoodi(viivakoodi);
					st.setPariovi(pariovi);
					tyot.add(st);
					this.getTyot_by_oviid_tuotantostepid().put(
							st.getOviid() + st.getTuotantostepid(), st);
					if (sarjakoot.get(st.getTuotantosarjaid()
							+ st.getTyopisteid()) == null) {
						sarjakoot.put(st.getTuotantosarjaid()
								+ st.getTyopisteid(), 0);
					}
					int sarjakoko = sarjakoot.get(st.getTuotantosarjaid()
							+ st.getTyopisteid())
							+ (int) st.getKpl();
					sarjakoot.put(st.getTuotantosarjaid() + st.getTyopisteid(),
							sarjakoko);
				}
			} else {
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public String getLoki() {
		if (loki == null) {
			loki = "";
		}
		return loki;
	}

	public void setLoki(String loki) {
		this.loki = loki;
	}

	public Tuotannonohjaus() {
		// TODO Auto-generated constructor stub
		Basics p = new Basics();
		try {
			Database db = null;
			if (check_production) {
				db = p.getSession().getDatabase("", "edux/tuotanto.nsf");
			} else {
				db = p.getDatabase();
			}
			// ALUSTETAAN TUOTANTOPOLUT JA NIIDEN STEPIT
			View haku = db.getView("Tuotantopolut");
			View stephaku = db.getView("TuotantostepitbyTuotantopolkuID");
			stephaku.setAutoUpdate(false);
			haku.setAutoUpdate(false);
			ViewEntryCollection vec = haku.getAllEntries();
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextve = null;
			while (ve != null) {

				if (ve.isDocument() && ve.isValid()) {
					Document tpdoc = ve.getDocument();

					String id = tpdoc.getItemValueString("TuotantopolkuID");
					String nimi = tpdoc.getItemValueString("Nimi");
					getPolkulista().add(nimi + "|" + id);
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

			Basics.incinerate(haku, vec);

			// ALUSTETAAN LISTA TYÖPISTEISTÄ
			haku = db.getView("Tyopisteet");
			haku.setAutoUpdate(false);

			vec = haku.getAllEntries();
			ve = vec.getFirstEntry();
			nextve = null;
			while (ve != null) {

				if (ve.isDocument() && ve.isValid()) {
					Document tpdoc = ve.getDocument();
					Tyopiste tp = new Tyopiste();
					tp.setRyhma(tpdoc.getItemValueString("ryhma"));
					tp.setNimi(tpdoc.getItemValueString("Nimi"));
					tp.setPvkapasiteetti(tpdoc
							.getItemValueDouble("Paivakapasiteetti"));
					tp.setAikataulu(tpdoc.getItemValueInteger("Aikataulu"));
					tp.setNaytalakanassa("1".equals(tpdoc
							.getItemValueString("NaytaLakanassa")));
					String tpid = tpdoc.getItemValueString("TyopisteID");
					getTyopisteet().put(tpid, tp);
					getSuodatus_tyopiste().add(tp.getNimi() + "|" + tpid);

					if (tp.getNimi() != null) {
						if (tp.getNimi().toLowerCase().contains("pakkaus")) {
							this.getPakkausvaiheet().add(tpid);
						}
						if (tp.getNimi().toLowerCase().contains("vastaanotto")) {
							this.getVastaanottovaiheet().add(tpid);
						}
					}

					if (tp.isNaytalakanassa()) {
						String lakanaprefix = tpdoc
								.getItemValueString("Lakanajarjestys");
						getLakanapisteet().add(
								lakanaprefix + tp.getNimi() + "|" + tpid);

					}
					tpdoc.recycle();
					tpdoc = null;
				}

				nextve = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}
			if (lakanapisteet != null) {
				Collections.sort(lakanapisteet);
			}
			Hae();
			resetviikko();
			Kayttaja kt = (Kayttaja) FacesContext.getCurrentInstance()
					.getApplication().getVariableResolver().resolveVariable(
							FacesContext.getCurrentInstance(), "Kayttaja");
			if (!"".equals(kt.getValittupiste())) {
				setValittupiste(kt.getValittupiste());
			}

		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	public void resetLakanapisteet() {
		// ALUSTETAAN LISTA TYÖPISTEISTÄ
		Basics perus = new Basics();
		Database db = perus.getDatabase();
		lakanapisteet = new Vector<String>();
		View haku;
		try {
			haku = db.getView("Tyopisteet");
			haku.setAutoUpdate(false);

			ViewEntryCollection vec = haku.getAllEntries();
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextve = null;
			while (ve != null) {

				if (ve.isDocument() && ve.isValid()) {
					Document tpdoc = ve.getDocument();
					if ("1".equals(tpdoc.getItemValueString("NaytaLakanassa"))) {
						String lakanaprefix = tpdoc
								.getItemValueString("Lakanajarjestys");
						getLakanapisteet()
								.add(
										lakanaprefix
												+ tpdoc
														.getItemValueString("Nimi")
												+ "|"
												+ tpdoc
														.getItemValueString("TyopisteID"));
					}
					tpdoc.recycle();
					tpdoc = null;
				}

				nextve = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		if (lakanapisteet != null) {
			Collections.sort(lakanapisteet);
		}
	}

	public Vector<String> getPolkulista() {
		if (polkulista == null) {
			polkulista = new Vector<String>();
		}
		return polkulista;
	}

	public void setPolkulista(Vector<String> polkulista) {
		this.polkulista = polkulista;
	}

	public String getValittupolku() {
		if (valittupolku == null) {
			valittupolku = "Valitse";
		}
		return valittupolku;
	}

	public void setValittupolku(String valittupolku) {
		this.valittupolku = valittupolku;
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

	public HashMap<String, Tyopiste> getTyopisteet() {
		if (tyopisteet == null) {
			tyopisteet = new HashMap<String, Tyopiste>();
		}
		return tyopisteet;
	}

	// public void setTyopisteet(HashMap<String, Tyopiste> tyopisteet) {
	// this.tyopisteet = tyopisteet;
	// }

	public List<Solutyo> getTyot() {
		if (tyot == null) {
			tyot = new ArrayList<Solutyo>();
		}
		return tyot;
	}

	public void setTyot(List<Solutyo> tyot) {
		this.tyot = tyot;
	}

	public Vector<String> getSuodatus_solu() {
		if (suodatus_solu == null) {
			suodatus_solu = new Vector<String>();
		}
		return suodatus_solu;
	}

	public void setSuodatus_solu(Vector<String> suodatus_solu) {
		this.suodatus_solu = suodatus_solu;
	}

	public Vector<String> getSuodatus_vko() {
		if (suodatus_vko == null) {
			suodatus_vko = new Vector<String>();
		}
		return suodatus_vko;
	}

	public void setSuodatus_vko(Vector<String> suodatus_vko) {
		this.suodatus_vko = suodatus_vko;
	}

	public Vector<String> getSuodatus_tyopiste() {
		if (suodatus_tyopiste == null) {
			suodatus_tyopiste = new Vector<String>();
		}
		return suodatus_tyopiste;
	}

	public void setSuodatus_tyopiste(Vector<String> suodatus_tyopiste) {
		this.suodatus_tyopiste = suodatus_tyopiste;
	}

	public String getValittusarja() {
		if (valittusarja == null) {
			valittusarja = "";
		}
		return valittusarja;
	}

	public void setValittusarja(String valittusarja) {
		this.valittusarja = valittusarja;
	}

	public String getValittutilaus() {
		if (valittutilaus == null) {
			valittutilaus = "";
		}
		return valittutilaus;
	}

	public void setValittutilaus(String valittutilaus) {
		this.valittutilaus = valittutilaus;
	}

	public List<Solutyo> suodatettu() {
		List<Solutyo> ret = new ArrayList<Solutyo>();

		for (Solutyo element : getTyot()) {
			boolean lisaa = true;
			if (!"Valitse".equals(getValittupiste())) {
				if (!getValittupiste().equals(element.getTyopisteid())) {
					lisaa = false;
				}
			}

			if (!"Valitse".equals(getValittupolku())) {
				if (!getValittupolku().equals(element.getTuotantopolkuid())) {
					lisaa = false;
				}
			}

			if (lisaa) {
				ret.add(element);
			}

		}

		return ret;
	}

	public String hae_viikko(double paivaindeksi) {
		Calendar cal = Calendar.getInstance();
		// cal.setTime(date);
		cal.add(Calendar.DATE, ((int) paivaindeksi - 1));
		if (paivaindeksi == 0) {
			cal.add(Calendar.DATE, -7);
		}
		return weekfrmt2(cal);
	}

	public List<String> hae_kapasiteetit(double paivaindeksi) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy/ww");
		List<String> kapasiteetit = new Vector<String>();
		Calendar cal = Calendar.getInstance();
		// cal.setTime(date);
		cal.add(Calendar.DATE, ((int) paivaindeksi - 1));
		if (paivaindeksi == 0) {
			cal.add(Calendar.DATE, -7);
		}
		String paivahaku = sdf.format(cal.getTime());
		// if(paivaindeksi <10){
		// System.out.println(cal.get(Calendar.DAY_OF_WEEK));
		// }
		// if(Calendar.TUESDAY == cal.get(Calendar.DAY_OF_WEEK)){
		for (String kone : Tuotannonohjaus_cacheton.konelista_kokoonpano()) {
			String hakulause = kone + paivahaku;
			Integer viikkokapasiteetti = this.getKapasiteetit().get(hakulause);
			if (viikkokapasiteetti != null) {
				DecimalFormat df = new DecimalFormat("0.#");
				double paivakapasiteetti = viikkokapasiteetti / 5;
				kone = kone.replace("Kokoonpano", "");
				kapasiteetit.add(kone.trim() + ": "
						+ df.format(paivakapasiteetti));
			}
		}
		// }
		return kapasiteetit;
	}

	public LinkedHashMap<String, List<Sarja>> sarjaviikkolista_usealta_viikolta() {
		SimpleDateFormat sdf = new SimpleDateFormat("EEE dd.MM.yyyy");
		LinkedHashMap<String, List<Sarja>> ret = new LinkedHashMap<String, List<Sarja>>();
		if ("Valitse".equals(getValittupiste())) {
			return ret;
		}

		SimpleDateFormat sdfw = new SimpleDateFormat(wxf, Locale.GERMAN);
		List<Sarja> lista = null;
		List<String> viikot = new Vector<String>();
		List<Calendar> paivalista = new Vector<Calendar>();
		try {
			for (Date date : this.nelja_viikkoa()) {
				Calendar cal = Calendar.getInstance();
				cal.setTime(date);
				paivalista.add(cal);
				// c.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
				for (int i = -1; i < 5; i++) {
					// Date d = sdfw.parse(getValittuvko());
					Calendar c = Calendar.getInstance();
					c.setTime(date);
					c.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
					String viikko = weekfrmt(c);
					viikot.add(viikko);
					// c.setTime(d);
					lista = new ArrayList<Sarja>();
					c.add(Calendar.DATE, i);
					String ots = sdf.format(c.getTime());
					ret.put(ots, lista);

				}
			}

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		HashMap<String, Integer> kapasiteetit = Tuotannonohjaus_cacheton
				.hae_kapasiteetit_tyopisteittain_ja_viikoittain(paivalista);
		// System.out.println(kapasiteetit);
		this.kapasiteetit = kapasiteetit;
		LinkedHashMap<String,List<Sarja>> sarjaviikkolista = this.sarjaviikkolista(this.getValittupiste(), ret, lista, sdf,
				viikot);
		
		return sarjaviikkolista;
	}

	public int hae_viikkokapasiteetti(String viikko) {
		int viikkokapasiteetti = 0;
		try {
			for (String kone : Tuotannonohjaus_cacheton.konelista_kokoonpano()) {
				String haku = kone + viikko;
				Integer kapasiteetti = this.getKapasiteetit().get(haku);
				if (kapasiteetti != null) {
					viikkokapasiteetti += kapasiteetti;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		// System.out.println("viikkokapasiteetti: " + viikkokapasiteetti);
		return viikkokapasiteetti;
	}

	public LinkedHashMap<String, List<Sarja>> sarjaviikkolista() {
		SimpleDateFormat sdf = new SimpleDateFormat("EEE dd.MM.yyyy");

		LinkedHashMap<String, List<Sarja>> ret = new LinkedHashMap<String, List<Sarja>>();
		if (!"Valitse".equals(getValittuvko())
				&& !"Valitse".equals(getValittupiste())) {

		} else {
			return ret;
		}

		SimpleDateFormat sdfw = new SimpleDateFormat(wxf, Locale.GERMAN);
		List<Sarja> lista = null;
		try {
			// c.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
			for (int i = -1; i < 5; i++) {
				Date d = sdfw.parse(getValittuvko());
				Calendar c = Calendar.getInstance();
				c.setTime(d);
				c.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);

				// c.setTime(d);
				lista = new ArrayList<Sarja>();
				c.add(Calendar.DATE, i);
				String ots = sdf.format(c.getTime());
				ret.put(ots, lista);

			}

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return this.sarjaviikkolista(this.getValittupiste(), ret, lista, sdf,
				Arrays.asList(getValittuvko()));
	}

	private int hae_rastipaivan_indeksi() {
		Calendar cal = Calendar.getInstance();
		if (Calendar.MONDAY == cal.get(Calendar.DAY_OF_WEEK)) {
			return 0;
		}
		if (Calendar.TUESDAY == cal.get(Calendar.DAY_OF_WEEK)) {
			return 1;
		}
		if (Calendar.WEDNESDAY == cal.get(Calendar.DAY_OF_WEEK)) {
			return 2;
		}
		if (Calendar.THURSDAY == cal.get(Calendar.DAY_OF_WEEK)) {
			return 3;
		}
		if (Calendar.FRIDAY == cal.get(Calendar.DAY_OF_WEEK)) {
			return 4;
		}
		if (Calendar.SATURDAY == cal.get(Calendar.DAY_OF_WEEK)) {
			return 5;
		}
		if (Calendar.SUNDAY == cal.get(Calendar.DAY_OF_WEEK)) {
			return 5;
		}
		return 0;
	}

	public boolean nayta_paiva_sarjasuunnittelussa(double paivaindeksi,
			String nayta_rasti) {
		// System.out.println(paivaindeksi + " - " + nayta_rasti);
		if (paivaindeksi != 0) {
			if (paivaindeksi % 6 == 0) {
				return false;
			}
		}
		return true;
	}

	public LinkedHashMap<String, List<Sarja>> sarjaviikkolista_tuotantoon(
			String tyopisteid, Calendar cal, String valittu_viikko) {
		LinkedHashMap<String, List<Sarja>> sarjaviikkolista = new LinkedHashMap<String, List<Sarja>>();
		SimpleDateFormat sdf = new SimpleDateFormat("EEE dd.MM.yyyy");
		LinkedHashMap<String, List<Sarja>> ret = new LinkedHashMap<String, List<Sarja>>();
		SimpleDateFormat sdfw = new SimpleDateFormat(wxf, Locale.GERMAN);
		List<Sarja> lista = null;

		int rasti_indeksi = -1;
		// if(Calendar.getInstance().get(Calendar.DAY_OF_WEEK) ==
		// Calendar.MONDAY){
		// rasti_indeksi = -3;
		// }
		for (int i = rasti_indeksi; i < rasti_indeksi + 1; i++) {
			lista = new ArrayList<Sarja>();
			Calendar c = Calendar.getInstance();
			c.setTime(cal.getTime());
			c.add(Calendar.DATE, rasti_indeksi);
			String ots = sdf.format(c.getTime());
			ret.put(ots, lista);
		}
		try {
			// c.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
			for (int i = 0; i < 5; i++) {
				Calendar c = Calendar.getInstance();
				c.setTime(cal.getTime());
				lista = new ArrayList<Sarja>();
				c.add(Calendar.DATE, i);
				String ots = sdf.format(c.getTime());
				ret.put(ots, lista);

			}

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		sarjaviikkolista = this.sarjaviikkolista(tyopisteid, ret, lista, sdf,
				Arrays.asList(valittu_viikko));

		return sarjaviikkolista;
	}

	// public LinkedHashMap<String, List<Sarja>> sarjaviikkolista(
	// String tyopisteid, LinkedHashMap<String, List<Sarja>> ret,
	// List<Sarja> lista, SimpleDateFormat sdf, String viikko) {
	// return this.sarjaviikkolista(tyopisteid, ret, lista, sdf, viikko);
	// }

	public List<Date> nelja_viikkoa() {

		List<Date> nelja_viikkoa = new Vector<Date>();
		for (int i = 0; i < 10; ++i) {
			Calendar paiva = Calendar.getInstance();
			paiva.add(Calendar.DATE, i * 7);
			nelja_viikkoa.add(paiva.getTime());
		}
		return nelja_viikkoa;
	}

	public LinkedHashMap<String, List<Sarja>> sarjaviikkolista(
			String tyopisteid, LinkedHashMap<String, List<Sarja>> ret,
			List<Sarja> lista, SimpleDateFormat sdf, List<String> valitut_viikot) {
//		 System.out.println("sarjaviikkolista");
		HashMap<String, Sarja> lisatytsarjat = new HashMap<String, Sarja>();
		// HashMap<String,Integer> sarjakoot = new HashMap<String,Integer>();

		HashMap<String, String> tyot = new HashMap<String, String>();
		// HashMap<String,String> tyot2 = new HashMap<String,String>();
		// boolean print = true;
		for (Solutyo element : getTyot()) {
			// if(print){
			// System.out.println("element.getKiireellinen(): " +
			// element.getKiireellinen());
			// print = false;
			// }

			if ("Kyllä".equals(element.getKiireellinen())) {
				tyot.put(element.getOviid(), element.getOvinumero());
			}

			boolean lisaa = true;
			// if(element.getOviid().contains("kynnys")){
			// lisaa = false;
			// }
			// if(element.getOviid().contains("karmi")){
			// lisaa = false;
			// }
			if (!valitut_viikot.contains(element.getVko())) {
				if (!element.isMyohassa()) {
					lisaa = false;
				}
			}

			// if("47E6A369D6B4F54AC22587BF006FD4A2".equals(element.getOviid())){
			// System.out.println(tyopisteid + " - " +
			// this.getTyopisteet().get(tyopisteid).getNimi() + " - " +
			// element.getTyopisteid() + element.getTyopisteen_nimi());
			// }
			if (!tyopisteid.equals(element.getTyopisteid())) {
				lisaa = false;
			}

			if (element.getKuitattu() != null) {
				// if("47E6A369D6B4F54AC22587BF006FD4A2".equals(element.getOviid())){
				// System.out.println("in2");
				// }
				lisaa = false;
			}
			// if("47E6A369D6B4F54AC22587BF006FD4A2".equals(element.getOviid())){
			//
			// System.out.println(lisaa);
			// }
			if (lisaa) {

				if (!"".equals(element.getTuotantosarjaid())) {
					Sarja sarja = null;
					if (!lisatytsarjat
							.containsKey(element.getTuotantosarjaid())) {

						lisatytsarjat.put(element.getTuotantosarjaid(),
								new Sarja());
						sarja = lisatytsarjat.get(element.getTuotantosarjaid());

						sarja.setSarjaid(element.getTuotantosarjaid());
						sarja.setJarjestys(element.getJarjestys());
						if (getSarjaotsikot().containsKey(
								element.getTuotantosarjaid())) {
							sarja.setNimi(getSarjaotsikot().get(
									element.getTuotantosarjaid()));
						}
						String pv = "";
						if (element.getVahvistettu() == null) {
							pv = sdf.format(element.getDeadline());
						} else {
							pv = sdf.format(element.getVahvistettu());
						}
						if (element.isVahvistamaton()) {
							sarja.setTila("vahvistamaton");
						}
						// if("47E6A369D6B4F54AC22587BF006FD4A2".equals(element.getOviid())){
						// System.out.println("pv: " + pv);
						// }
						if (ret.containsKey(pv)) {
							// if("47E6A369D6B4F54AC22587BF006FD4A2".equals(element.getOviid())){
							// System.out.println("in!");
							// }
							lista = ret.get(pv);
							lista.add(sarja);
						}
					} else {
						sarja = lisatytsarjat.get(element.getTuotantosarjaid());

					}
					sarja.setKiireellinen(element.getKiireellinen());
					sarja.setToimitusviikko(element.getToimitusviikko());

					if (!sarja.getTuotteet().containsKey(element.getOviid())
							&& element.getOviid().length() == 32) {
						sarja.setOvia(sarja.getOvia() + element.getKpl());
						String sisaltokuvaus = "";
						Era era = getEracache().get(element.getTilausid());
						if (era != null) {
							sisaltokuvaus = era.getNumero();
							sisaltokuvaus += " " + era.getTyonimi();
							if (era.getTuotteet().containsKey(
									element.getOviid())) {
								sarja.getTuotteet().put(
										element.getOviid(),
										era.getTuotteet().get(
												element.getOviid()));
							}

						}

						if (getTuotantopolut().containsKey(
								element.getTuotantopolkuid())) {
							sisaltokuvaus = getTuotantopolut().get(
									element.getTuotantopolkuid()).getNimi();
						}
						if (!sarja.getKuvaus().contains(sisaltokuvaus)) {
							if ("".equals(sarja.getKuvaus())) {
								sarja.setKuvaus(sisaltokuvaus);
							} else {
								sarja.setKuvaus(sarja.getKuvaus() + " & "
										+ sisaltokuvaus);
							}
						}
					}
					// if("47E6A369D6B4F54AC22587BF006FD4A2".equals(element.getOviid())){
					// System.out.println(sarja.getNimi() + " - " +
					// sarja.getOvia());
					// }
					//					
					// if(sarja != null){
					// String nimi = sarja.getNimi() + "(" + (int)
					// sarja.getOvia() + ")";
					// sarja.setNimi(nimi);
					// }

				}

			}
		}
		int printlimit = 10;
//		System.out.println("sarjaviikkolista2");
		for (String avain : ret.keySet()) {
			// System.out.println(avain);
			// for(Sarja s: ret.get(avain)){
			// System.out.println(s.getNimi());
			// }
			List<Sarja> lst = ret.get(avain);
			Collections.sort(lst, SARJAVERTAILU);
			ret.put(avain, lst);
//			if(printlimit > 0){
//				 System.out.println(avain + ": " + lst.size());
//			}
			printlimit--;
		}

		return ret;
	}

	public LinkedHashMap<String, List<Solutyo>> tyopisteviikkolista(
			boolean naytavalmiit) {
		if ("1".equals(getOhitetutnakyvissa())) {
			return tyopisteviikkolista(naytavalmiit, true);
		} else {
			return tyopisteviikkolista(naytavalmiit, false);
		}

	}

	public List<String> tuotantosarjalista(boolean naytavalmiit) {
		if ("1".equals(getOhitetutnakyvissa())) {
			return tuotantosarjalista(naytavalmiit, true);
		} else {
			return tuotantosarjalista(naytavalmiit, false);
		}

	}

	public List<String> tuotantosarjalista(boolean naytavalmiit,
			boolean naytaohitetut) {
		List<String> tuotantosarjalista = new Vector<String>();
		if (getUpdateTime().compareTo(new Date()) > 0) {

		} else {
			Hae();
		}

		viikkokuorma = 0;
		LinkedHashMap<String, List<Solutyo>> ret = new LinkedHashMap<String, List<Solutyo>>();

		if (!"Valitse".equals(getValittuvko())
				&& !"Valitse".equals(getValittupiste())) {

		} else {
			return new Vector<String>();
		}

		SimpleDateFormat sdfw = new SimpleDateFormat(wxf, Locale.GERMAN);
		SimpleDateFormat sdf = new SimpleDateFormat("EEE dd.MM.yyyy");
		List<Solutyo> lista = null;
		try {
			Date d = sdfw.parse(getValittuvko());
			Calendar c = Calendar.getInstance();

			c.setTime(d);
			c.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
			for (int i = 0; i < 5; i++) {
				lista = new ArrayList<Solutyo>();
				String ots = sdf.format(c.getTime());
				c.add(Calendar.DAY_OF_YEAR, 1);
				ret.put(ots, lista);

			}

		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		boolean sarjasuodatus = (!"".equals(getValittusarja()));
		boolean tilaussuodatus = (!"".equals(getValittutilaus()));
		boolean sanahaku = (!"".equals(getHaku()));

		int jarj = 1;

		for (Solutyo element : getTyot()) {
			boolean lisaa = true;

			if (!getValittuvko().equals(element.getVko())) {
				lisaa = false;
			}
			if (!getValittupiste().equals(element.getTyopisteid())) {
				lisaa = false;
			}
			if (!naytavalmiit) {
				if (element.getKuitattu() != null) {
					lisaa = false;
				}
			}
			if (!naytaohitetut) {
				if (element.getOhitettu() != null) {
					lisaa = false;
				}
			}
			if (!"Valitse".equals(getValittupolku())) {
				if (!getValittupolku().equals(element.getTuotantopolkuid())) {
					lisaa = false;
				}
			}
			if (sanahaku) {
				String sarja = this.sarjaotsikko(element.getTuotantosarjaid())
						.toLowerCase();
				String erakuvaus = "xxxx";
				Era era = getEracache().get(element.getTilausid());
				if (era != null) {
					erakuvaus = era.getKuvaus().toLowerCase();
				}
				if (element.getOvinumero().contains(getHaku())
						|| sarja.contains(getHaku().toLowerCase())
						|| erakuvaus.contains(getHaku().toLowerCase())) {

				} else {

					lisaa = false;
				}

			}

			if (lisaa) {

				if (element.getOhitettu() == null) {
					setViikkokuorma(getViikkokuorma() + element.getKesto());
				}

				lista = new ArrayList<Solutyo>();
				String pv = "";
				if (element.getVahvistettu() == null) {
					pv = sdf.format(element.getDeadline());
				} else {
					pv = sdf.format(element.getVahvistettu());
				}

				if (!ret.containsKey(pv)) {
					ret.put(pv, lista);
				} else {
					lista = ret.get(pv);
				}
				if (element.getJarjestys() < 1) {
					// element.setJarjestys(jarj);
					jarj++;
				}
				lista.add(element);

				if (this.getSarjaotsikot().containsKey(
						element.getTuotantosarjaid())) {
					String arvo = this.getSarjaotsikot().get(
							element.getTuotantosarjaid())
							+ "|" + element.getTuotantosarjaid();
					if (!tuotantosarjalista.contains(arvo)) {
						tuotantosarjalista.add(arvo);
					}
				}
			}

		}

		// kokeillaan lajitella tässä välissä
		for (String avain : ret.keySet()) {
			List<Solutyo> lst = ret.get(avain);
			Collections.sort(lst, LUKUVERTAILU);
			ret.put(avain, lst);
		}
		// Collections.sort(lista,PVMVERTAILU);
		Collections.sort(tuotantosarjalista);
		return tuotantosarjalista;
	}

	public LinkedHashMap<String, List<Solutyo>> tyopisteviikkolista(
			boolean naytavalmiit, boolean naytaohitetut) {
		this.getAktiivinen_vaihe_by_oviid().clear();

		this.getTilaussarjan_tilausnumerot().clear();
		if (getUpdateTime().compareTo(new Date()) > 0) {

		} else {
			Hae();
		}

		viikkokuorma = 0;
		LinkedHashMap<String, List<Solutyo>> ret = new LinkedHashMap<String, List<Solutyo>>();

		if (!"Valitse".equals(getValittuvko())
				&& !"Valitse".equals(getValittupiste())) {

		} else {
			return ret;
		}

		SimpleDateFormat sdfw = new SimpleDateFormat(wxf, Locale.GERMAN);
		SimpleDateFormat sdf = new SimpleDateFormat("EEE dd.MM.yyyy");
		List<Solutyo> lista = null;
		try {
			Date d = sdfw.parse(getValittuvko());
			Calendar c = Calendar.getInstance();

			c.setTime(d);
			c.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
			for (int i = 0; i < 5; i++) {
				lista = new ArrayList<Solutyo>();
				String ots = sdf.format(c.getTime());
				c.add(Calendar.DAY_OF_YEAR, 1);
				ret.put(ots, lista);

			}

		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		boolean sarjasuodatus = (!"".equals(getValittusarja()));
		boolean tilaussuodatus = (!"".equals(getValittutilaus()));
		boolean sanahaku = (!"".equals(getHaku()));

		int jarj = 1;
		List<String> lisatyt_sarjat = new Vector<String>();
		int printlimit = 10;
		for (Solutyo element : getTyot()) {
			boolean lisaa = true;
			if (sarjasuodatus && !"Kaikki".equals(this.getValittusarja())) {
				if (!getValittusarja().equals(element.getTuotantosarjaid())) {
					lisaa = false;
				}
			}
			if (tilaussuodatus) {
				if (!getValittutilaus().equals(element.getTilausid())) {
					lisaa = false;
				}
			}
			if (!getValittuvko().equals(element.getVko())) {
				lisaa = false;
			}

			if (!getValittupiste().equals(element.getTyopisteid())) {
				lisaa = false;
			}
			if (!naytavalmiit) {
				if (element.getKuitattu() != null) {
					lisaa = false;
				}
			}
			if (!naytaohitetut) {
				if (element.getOhitettu() != null) {
					lisaa = false;
				}
			}

			if (!"Valitse".equals(getValittupolku())) {
				if ("HDF- kaikki".equals(getValittupolku())) {
					String hdf_kotimaa = "313C9E2DAF567E38C22584D5002C0536";
					String hdf_vienti = "58810D9833189272C2258611003F171D";
					if (!element.getTuotantopolkuid().equals(hdf_kotimaa)
							&& !element.getTuotantopolkuid().equals(hdf_vienti)) {
						lisaa = false;
					}
				} else if (!getValittupolku().equals(
						element.getTuotantopolkuid())) {
					lisaa = false;
				}
			}

			if (sanahaku) {
				String sarja = this.sarjaotsikko(element.getTuotantosarjaid())
						.toLowerCase();
				String erakuvaus = "xxxx";
				Era era = getEracache().get(element.getTilausid());
				if (era != null) {
					erakuvaus = era.getKuvaus().toLowerCase();
				}
				if (element.getOvinumero().contains(getHaku())
						|| sarja.contains(getHaku().toLowerCase())
						|| erakuvaus.contains(getHaku().toLowerCase())) {

				} else {
					lisaa = false;
				}

			}

			if ("Kaikki".equals(this.getValittusarja())
					|| "".equals(this.getValittusarja())) {
				if (lisatyt_sarjat.contains(element.getTuotantosarjaid())) {
					lisaa = false;
				}
			}

			if (lisaa && element.aktiivinen()) {

				if (element.getOhitettu() == null) {
					setViikkokuorma(getViikkokuorma() + element.getKesto());
				}

				lista = new ArrayList<Solutyo>();
				String pv = "";
				if (element.getVahvistettu() == null) {
					pv = sdf.format(element.getDeadline());
				} else {
					pv = sdf.format(element.getVahvistettu());
				}

				if (!ret.containsKey(pv)) {
					ret.put(pv, lista);
				} else {
					lista = ret.get(pv);
				}
				if (element.getJarjestys() < 1) {
					// element.setJarjestys(jarj);
					jarj++;
				}

				lista.add(element);
				lisatyt_sarjat.add(element.getTuotantosarjaid());

				String tilausnumero = element.hae_tilausnumero_pitka();
				if (!this.getTilaussarjan_tilausnumerot()
						.contains(tilausnumero)) {
					this.getTilaussarjan_tilausnumerot().add(tilausnumero);
				}
			}

		}

		// kokeillaan lajitella tässä välissä
		for (String avain : ret.keySet()) {
			List<Solutyo> lst = ret.get(avain);
			Collections.sort(lst, LUKUVERTAILU);
			ret.put(avain, lst);
		}
		// Collections.sort(lista,PVMVERTAILU);

		return ret;
	}

	public void lisaaValityo(List<Solutyo> tyot) {
		for (Solutyo element : tyot) {

			Solutyo valityo = new Solutyo();
			valityo.setTyopisteid(element.getTyopisteid());
			valityo.setVahvistettu(element.getVahvistettu());
			if (valityo.getVahvistettu() == null) {
				valityo.setVahvistettu(element.getDeadline());
			}
			valityo.Tallennavalityo();
			break;
		}
		Hae();
	}

	public double paivayht(List<Solutyo> tyot) {
		double ret = 0;
		for (Solutyo element : tyot) {
			if (element.getOhitettu() == null) {
				ret += element.getKesto();
				ret -= laskekaytettyaika(element);
			}

		}
		return ret;
	}

	public double ovetyht(List<Sarja> tyot) {
		double ret = 0;
		for (Sarja element : tyot) {
			ret += element.getOvia();

		}
		return ret;
	}

	public double paivakplyht(List<Solutyo> tyot) {
		double ret = 0;
		for (Solutyo element : tyot) {
			if (element.getOhitettu() == null) {
				ret += element.getKpl();
			}

		}
		return ret;
	}

	// public double paivakplyht2(List<Solutyo> tyot) {
	// double ret = 0;
	// for (Solutyo element : tyot) {
	// if(element.getOhitettu()==null){
	// int sarjakoko =
	// getSarjakoot().get(element.getTuotantosarjaid()+this.getValittupiste());
	// ret+=sarjakoko;
	// }
	// }
	// return ret;
	// }
	public double paivakplyht2(List<Solutyo> tyot) {
		double ret = 0;
		for (Solutyo element : tyot) {
			if (element.getOhitettu() == null) {
				Integer aktiivinen = this.getAktiivinen_vaihe_by_oviid().get(
						element.getOviid());
				if (aktiivinen == null) {
					aktiivinen = element.getJarjestys();
				}
				if (element.getJarjestys() <= aktiivinen) {
					int sarjakoko = getSarjakoot().get(
							element.getTuotantosarjaid()
									+ this.getValittupiste());
					ret += sarjakoko;
				}
			}
		}
		return ret;
	}

	public String getValittuvko() {
		if (valittuvko == null) {
			valittuvko = "Valitse";
		}
		return valittuvko;
	}

	public void setValittuvko(String valittuvko) {
		this.valittuvko = valittuvko;
	}

	public String getValittupiste() {
		if (valittupiste == null) {
			valittupiste = "Valitse";
		}
		return valittupiste;
	}

	public TreeMap<String, Double> viikkotaulukko() {
		TreeMap<String, Double> vt = new TreeMap<String, Double>();

		for (Solutyo element : getTyot()) {
			if (getValittupiste().equals(element.getTyopisteid())
					&& element.getOhitettu() == null) {
				if (!vt.containsKey(element.getVko())) {
					vt.put(element.getVko(), element.getKesto());
				} else {
					double d = vt.get(element.getVko());
					// d+=element.getKesto();
					d += 1.0;
					vt.put(element.getVko(), d);
				}
			}

		}

		return vt;
	}

	public void setValittupiste(String valittupiste) {
		this.valittupiste = valittupiste;
	}

	public double getViikkokuorma() {
		return viikkokuorma;
	}

	public void setViikkokuorma(double viikkokuorma) {
		this.viikkokuorma = viikkokuorma;
	}

	public HashMap<String, Era> getEracache() {
		if (eracache == null) {
			eracache = new HashMap<String, Era>();
		}
		return eracache;
	}

	public void setEracache(HashMap<String, Era> eracache) {
		this.eracache = eracache;
	}

	public void plusviikko() {
		SimpleDateFormat sdf = new SimpleDateFormat(wxf, Locale.GERMAN);
		if (!"Valitse".equals(getValittuvko())) {

			try {
				Date d = sdf.parse(getValittuvko());
				Calendar c = Calendar.getInstance();
				c.setTime(d);
				c.add(Calendar.WEEK_OF_YEAR, 1);
				setValittuvko(weekfrmt(c));
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

		}

	}

	public void miinusviikko() {
		SimpleDateFormat sdf = new SimpleDateFormat(wxf, Locale.GERMAN);
		if (!"Valitse".equals(getValittuvko())) {
			try {
				Date d = sdf.parse(getValittuvko());
				Calendar c = Calendar.getInstance();
				c.setTime(d);
				c.add(Calendar.WEEK_OF_YEAR, -1);
				setValittuvko(weekfrmt(c));
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}

	}

	public void resetviikko() {
		// SimpleDateFormat sdf = new SimpleDateFormat(wf,Locale.GERMAN);
		Calendar c = Calendar.getInstance();
		setValittuvko(weekfrmt(c));

	}

	public List<Solutyo> tyohaku() {

		List<Solutyo> ret = new ArrayList<Solutyo>();
		if ("".equals(getHaku())) {
			return ret;
		}
		for (Solutyo element : getTyot()) {
			String erakuvaus = "xxxx";
			String tyonimi = "xxxxx";
			Era era = getEracache().get(element.getOviid());
			if (era != null) {
				erakuvaus = era.getKuvaus().toLowerCase();
				tyonimi = era.getTyonimi().toLowerCase();
			}
			if (element.getEra().contains(getHaku())
					|| erakuvaus.contains(getHaku().toLowerCase())
					|| tyonimi.contains(getHaku().toLowerCase())) {
				ret.add(element);

			}
		}

		return ret;
	}

	public List<Solutyo> eratyot(String toimituseraid) {
		List<Solutyo> ret = new ArrayList<Solutyo>();
		for (Solutyo element : getTyot()) {
			if (element.getOviid().equals(toimituseraid)) {
				ret.add(element);

			}
		}

		return ret;
	}

	public Solutyo haeSolutyo(String oviid, String tuotantostepid) {
		Solutyo ret = null;
		for (Solutyo element : getTyot()) {
			if (element.getOviid().equals(oviid)) {
				if (element.getTuotantostepid().equals(tuotantostepid)) {
					return element;
				}

			}
		}
		return ret;
	}

	public void nostaSarja(String sarjaid, List<Sarja> lista) {
		int nykysijainti = 0;
		for (Sarja sarja : lista) {
			if (sarjaid.equals(sarja.getSarjaid())) {
				nykysijainti = lista.indexOf(sarja);
			}
		}

		if (nykysijainti > 0) {
			Collections.swap(lista, nykysijainti, nykysijainti - 1);
		}
		for (Sarja sarja : lista) {
			if (sarjaid.equals(sarja.getSarjaid())) {
				nykysijainti = lista.indexOf(sarja);
			}
		}
		Basics p = new Basics();
		Database db = p.getDatabase();
		View haku;
		try {
			haku = db.getView("TyotbyOviID");
			int index = 1;
			for (Sarja sarja : lista) {
				sarja.setJarjestys(index);
				tallennaSarjajarjestys(p, sarja.getSarjaid(), index, haku, db);
				index++;
			}
			Basics.incinerate(haku, db);
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		Collections.sort(lista, SARJAVERTAILU);

	}

	public void siirraTyo(Solutyo st, int tidx, List<Solutyo> lista) {
		// VAIHDETAAN TYÖN PAIKKAA LISTALLA YLEMPÄNÄ OLEVAN TYÖN KANSSA
		int nykyinen = st.getJarjestys();
		int suurinpienin = 0;
		String teid = "x";
		for (Solutyo element : lista) {
			if (element.getJarjestys() < nykyinen) {

				if (element.getJarjestys() > suurinpienin) {
					suurinpienin = element.getJarjestys();
					teid = element.getOviid();
					if ("".equals(teid)) {
						teid = element.getId();
					}
				}

			}
		}

		for (Solutyo element : lista) {
			if (teid.equals(element.getOviid())
					|| (teid.equals(element.getId()))) {
				element.setVahvistamaton(false);
				st.setJarjestys(element.getJarjestys());
				element.setJarjestys(nykyinen);
				Basics p = new Basics();
				Database db = p.getDatabase();
				try {
					Session session = p.getSession();
					View haku = db.getView("TyotbyOviID");

					if (!"".equals(st.getOviid())) {
						Document tdoc = haku.getDocumentByKey(st.getOviid(),
								true);
						if (tdoc == null) {
							tdoc = db.createDocument();
							tdoc.replaceItemValue("Form", "Tyo");
							tdoc.replaceItemValue("OviID", st.getOviid());
							tdoc.replaceItemValue("TilausID", st.getTilausid());

							tdoc.replaceItemValue("nro", st.getOvinumero());
							tdoc.replaceItemValue("tilaussarjaid", st
									.getTuotantosarjaid());
							tdoc.replaceItemValue("kpl", st.getKpl());
							if (st.getDeadline() != null) {
								tdoc.replaceItemValue("deadline", session
										.createDateTime(st.getDeadline()));
							}
							tdoc.replaceItemValue("tuotantopolkuid", st
									.getTuotantopolkuid());
						}
						Vector<String> sM = tdoc.getItemValue("Jarjestykset");
						sM = this.tarkista_multivaluefieldin_tietojen_haku(
								tdoc, sM, "Jarjestykset");
						Vector<String> jarjestykset = new Vector<String>();
						jarjestykset.add(st.getTuotantostepid() + "|"
								+ Integer.toString(st.getJarjestys()));
						// Kuittauksissa on tuotantosteppien
						// valmistumiskuittaukset
						for (int i = 0; i < sM.size(); i++) {
							String arvo = sM.elementAt(i).toString();
							String[] value_split = arvo.split("\\|");
							if (!st.getTuotantostepid().equals(value_split[0])) {
								jarjestykset.add(arvo);
							}

						}
						tdoc.replaceItemValue("Jarjestykset", jarjestykset);
						tdoc.save(false, false);
						st.setId(tdoc.getUniversalID());
					} else {
						st.Tallennavalityo();
					}

					if (!"".equals(element.getOviid())) {
						Document tdoc = haku.getDocumentByKey(element
								.getOviid(), true);
						if (tdoc == null) {
							tdoc = db.createDocument();
							tdoc.replaceItemValue("Form", "Tyo");
							tdoc.replaceItemValue("OviID", element.getOviid());
							tdoc.replaceItemValue("TilausID", element
									.getTilausid());

							tdoc.replaceItemValue("nro", st.getOvinumero());
							tdoc.replaceItemValue("tilaussarjaid", st
									.getTuotantosarjaid());
							tdoc.replaceItemValue("kpl", st.getKpl());
							if (st.getDeadline() != null) {
								tdoc.replaceItemValue("deadline", session
										.createDateTime(st.getDeadline()));
							}
							tdoc.replaceItemValue("tuotantopolkuid", st
									.getTuotantopolkuid());
						}
						Vector<String> sM = tdoc.getItemValue("Jarjestykset");
						sM = this.tarkista_multivaluefieldin_tietojen_haku(
								tdoc, sM, "Jarjestykset");

						Vector<String> jarjestykset = new Vector<String>();
						jarjestykset.add(element.getTuotantostepid() + "|"
								+ Integer.toString(element.getJarjestys()));
						// Kuittauksissa on tuotantosteppien
						// valmistumiskuittaukset
						for (int i = 0; i < sM.size(); i++) {
							String arvo = sM.elementAt(i).toString();
							String[] value_split = arvo.split("\\|");
							if (!element.getTuotantostepid().equals(
									value_split[0])) {
								jarjestykset.add(arvo);
							}

						}
						tdoc.replaceItemValue("Jarjestykset", jarjestykset);
						tdoc.save(false, false);
						element.setId(tdoc.getUniversalID());
					} else {
						element.Tallennavalityo();
					}

					Basics.incinerate(haku, db);
				} catch (NotesException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				return;
			}

		}

	}

	public void siirraTyo(Solutyo st, boolean vas) {
		int luku = 1;
		if (vas) {
			luku = -1;
		}
		siirraTyo(st, luku);
	}

	public void siirraSarja(Solutyo st, int tyopaivia) {
		siirraSarja(st.getTuotantosarjaid(), tyopaivia);
	}

	public void tallennaSarjajarjestys(Basics basics, String sarjaid,
			int jarjestys, View haku, Database db) {

		try {
			Session session = basics.getSession();
			Vector<String> paivitetyt = new Vector<String>();

			// Kun siirretään sarjaa, siirtyy kaikki saman sarjan ovet ja
			// jokaisen oven jokainen vaihe.
			if (!"".equals(sarjaid)) {
				for (Solutyo element : getTyot()) {

					if (element.getKuitattu() == null) {
						if (element.getTuotantosarjaid().equals(sarjaid)) {
							element.setJarjestys(jarjestys);

							if (!paivitetyt.contains(element.getOviid())) {
								paivitetyt.add(element.getOviid());
							}
						}
					}

				}

				for (String oviid : paivitetyt) {
					String tilausid = "";
					String nro = "";
					String tilaussarjaid = "";
					String tuotantopolkuid = "";
					Date deadline = null;
					double kpl = 0;
					Document tdoc = haku.getDocumentByKey(oviid, true);
					List<Solutyo> eratyolista = eratyot(oviid);
					Vector<String> jarjestykset = new Vector<String>();

					for (Solutyo element : eratyolista) {
						nro = element.getOvinumero();
						tilaussarjaid = element.getTuotantosarjaid();
						kpl = element.getKpl();
						deadline = element.getDeadline();
						tuotantopolkuid = element.getTuotantopolkuid();
						if ("".equals(tilausid)) {
							tilausid = element.getTilausid();
						}
						String pv = Integer.toString(element.getJarjestys());
						jarjestykset
								.add(element.getTuotantostepid() + "|" + pv);

					}
					if (tdoc == null) {
						tdoc = db.createDocument();
						tdoc.replaceItemValue("Form", "Tyo");
						tdoc.replaceItemValue("OviID", oviid);
						tdoc.replaceItemValue("TilausID", tilausid);

						tdoc.replaceItemValue("nro", nro);
						tdoc.replaceItemValue("tilaussarjaid", tilaussarjaid);
						tdoc.replaceItemValue("kpl", kpl);
						if (deadline != null) {
							tdoc.replaceItemValue("deadline", session
									.createDateTime(deadline));
						}
						tdoc.replaceItemValue("tuotantopolkuid",
								tuotantopolkuid);
					}

					tdoc.replaceItemValue("Jarjestykset", jarjestykset);
					tdoc.save(false, false);
				}
			}

		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public static long daysBetween(Calendar startDate, Calendar endDate) {
		long end = endDate.getTimeInMillis();
		long start = startDate.getTimeInMillis();
		return TimeUnit.MILLISECONDS.toDays(Math.abs(end - start));
	}

	private void paivita_rasti_pronettiin(Tuotetiedot_wrapper rasti) {
		Basics basics = new Basics();
		Document doc = null;
		View view = null;
		Database db = null;
		try {
			if (!basics.getDatabase().getFilePath().contains("template")) {
				db = basics.getSession()
						.getDatabase("", "edux/ovihallinta.nsf");
			} else {
				db = basics.getSession().getDatabase("", "edux/ovikehitys.nsf");
			}
			view = db.getView("(rastit4)");
			doc = view.getDocumentByKey("hdf", true);
			if (doc != null) {
				doc.replaceItemValue("rasti", rasti.getKokonaisrasti_hdf());
				doc.save();
			}
			doc = view.getDocumentByKey("poa", true);
			if (doc != null) {
				doc.replaceItemValue("rasti", rasti.getKokonaisrasti_poa());
				doc.save();
			}
			doc = view.getDocumentByKey("paneeli", true);
			if (doc != null) {
				doc.replaceItemValue("rasti", rasti.getKokonaisrasti_paneeli());
				doc.save();
			}
			doc = view.getDocumentByKey("muut", true);
			if (doc != null) {
				doc.replaceItemValue("rasti", rasti.getKokonaisrasti_muut());
				doc.save();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, view, db);
	}

	public Tuotetiedot_wrapper suodata_tuotannon_seuranta(
			LinkedHashMap<String, List<Sarja>> data, String rakenne,
			String rasti, String tilausnumero) {
		Database sarjoitusdb = null;
		View sarjahaku = null;
		Basics basics = new Basics();
		try {
			
			
			sarjoitusdb = basics.getSession().getDatabase("","tuotannon_ohjaus.nsf");
			sarjahaku = sarjoitusdb.getView("TilaussarjatByTilaussarjaID");
			sarjahaku.setAutoUpdate(false);
			
			Tuotetiedot_wrapper wrapper_rasti = this.tayta_wrapper(rakenne,
					data, "Kyllä", tilausnumero);
			Tuotetiedot_wrapper wrapper_muu_kuin_rasti = this.tayta_wrapper(
					rakenne, data, "Ei", tilausnumero);
			// wrapper_rasti.getPaivavalikko().addAll(wrapper_muu_kuin_rasti.getPaivavalikko());
			wrapper_rasti.setPaivavalikko(wrapper_muu_kuin_rasti
					.getPaivavalikko());
			wrapper_muu_kuin_rasti.setRasti(wrapper_rasti.getRasti());
			this.paivita_rasti_pronettiin(wrapper_rasti);

			//Tallennetaan sarjan tuotantoviikko mukaan
			HashMap<String,String> paivitettavat_tilaussarjat = new HashMap<String,String>();
			SimpleDateFormat sdf = new SimpleDateFormat("EEE dd.MM.yyyy");
			int printlimit = 2;
			String tid = null;
//			SimpleDateFormat sdf2 = new SimpleDateFormat("dd.MM.yyyy");
			for(Tuotetiedot_wrapper w: Arrays.asList(wrapper_muu_kuin_rasti)){
//				for(Tuotetiedot_wrapper w: Arrays.asList(wrapper_rasti,wrapper_muu_kuin_rasti)){
				for(Tuotetietorivi ttr: w.getTuotetietorivit()){
					--printlimit;
					try{
//						Calendar cal = Calendar.getInstance();
//						Date tuotantopvm = sdf.parse(ttr.getPaiva());
//						cal.setTime(tuotantopvm);
//						int viikko = cal.get(Calendar.WEEK_OF_YEAR);
//						int vuosi = cal.get(Calendar.YEAR);
//						String viikkojavuosi = viikko+"/"+vuosi;
//						if(printlimit > 0){
//							System.out.println(ttr.getSarja() + ": " + ttr.getPaiva() + " - " + viikkojavuosi);
//							tid = ttr.getTilaussarja().getSarjaid();
//						}
						paivitettavat_tilaussarjat.put(ttr.getTilaussarja().getSarjaid(), ttr.getPaiva());
					}
					catch(Exception e){
//						e.printStackTrace(); 
					}
				}
			}
//			
//			for(Solutyo st: this.getTyot()){
//				Calendar cal = Calendar.getInstance();
//				cal.setTime(st.getVahvistettu());
//				cal.set(Calendar.DAY_OF_WEEK, Calendar.WEDNESDAY);
//				int viikko = cal.get(Calendar.WEEK_OF_YEAR);
//				int vuosi = cal.get(Calendar.YEAR);
//				paivitettavat_tilaussarjat.put(st.getTuotantosarjaid(),viikko+"/"+vuosi);
//			}
			int i = 0;
//			if(basics.getDatabase().getFilePath().contains("template")){
//				for(String tilaussarjaid: paivitettavat_tilaussarjat.keySet()){
//					++i;
////					if(tilaussarjaid.equals(tid)){
////						System.out.println(tilaussarjaid + " - " + paivitettavat_tilaussarjat.get(tilaussarjaid));
////					}
//					Document tilaussarjadoc = sarjahaku.getDocumentByKey(tilaussarjaid,true);
//					if(tilaussarjadoc != null){
//						String valinta = paivitettavat_tilaussarjat.get(tilaussarjaid);
// 
//						Calendar cal = Calendar.getInstance();
//						Date tuotantopvm = sdf.parse(valinta);
//						cal.setTime(tuotantopvm);
//						int viikko = cal.get(Calendar.WEEK_OF_YEAR);
//						int vuosi = cal.get(Calendar.YEAR);
//						String paiva = "ke";
//						if(Calendar.MONDAY == cal.get(Calendar.DAY_OF_WEEK)){
//							paiva = "ma";
//						}
//						if(Calendar.TUESDAY == cal.get(Calendar.DAY_OF_WEEK)){
//							paiva = "ti";
//						}
//						if(Calendar.THURSDAY == cal.get(Calendar.DAY_OF_WEEK)){
//							paiva = "to";
//						}
//						if(Calendar.FRIDAY == cal.get(Calendar.DAY_OF_WEEK)){
//							paiva = "pe";
//						}
//						
////						String tviikko = valinta.substring(0,valinta.indexOf("/"));
////						String tvuosi = valinta.substring(valinta.indexOf("/")+1,valinta.length());
//						tilaussarjadoc.replaceItemValue("lukittu_tuotantoviikko", Integer.toString(viikko));
//						tilaussarjadoc.replaceItemValue("lukittu_tuotantovuosi", Integer.toString(vuosi));
//						tilaussarjadoc.replaceItemValue("toivottu_tuotantopaiva", paiva);
//						tilaussarjadoc.save();
//						tilaussarjadoc.recycle();
//					}
//				}
//			}

			if ("Kyllä".equals(rasti)) {
				return wrapper_rasti;
			} else {
				return wrapper_muu_kuin_rasti;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(sarjahaku,sarjoitusdb);
		return new Tuotetiedot_wrapper();
	}

	// private Tuotetiedot_wrapper tayta_wrapper(String rakenne,
	// LinkedHashMap<String, List<Sarja>> data, String rasti){
	// Tuotetiedot_wrapper tuotetiedot_wrapper = new Tuotetiedot_wrapper();
	// try{
	// // System.out.println("rasti: " + rasti);
	// LinkedHashMap<String, List<Sarja>> suodatettu = new LinkedHashMap<String,
	// List<Sarja>>();
	// List<Tuotetietorivi> tuotetietorivit = new Vector<Tuotetietorivi>();
	// LinkedHashMap<String, Double> paivan_ovet = new LinkedHashMap<String,
	// Double>();
	// TreeMap<String, Double> viikon_ovet = new TreeMap<String, Double>();
	// TreeMap<String, Double> viikon_kapasiteetit = new TreeMap<String,
	// Double>();
	// tuotetiedot_wrapper.setPaivan_ovet(paivan_ovet);
	// tuotetiedot_wrapper.setViikon_ovet(viikon_ovet);
	// tuotetiedot_wrapper.setViikon_kapasiteetit(viikon_kapasiteetit);
	// tuotetiedot_wrapper.setTuotetietorivit(tuotetietorivit);
	// int indeksi = 0;
	// int rastipaivan_indeksi = this.hae_rastipaivan_indeksi();
	// // otetaan mukaan vain rästi tai muut työt
	// for (String paiva : data.keySet()) {
	// if (indeksi == rastipaivan_indeksi && "Kyllä".equals(rasti)) {
	// suodatettu.put(paiva, data.get(paiva));
	// }
	// if (indeksi > rastipaivan_indeksi && "Ei".equals(rasti)) {
	// suodatettu.put(paiva, data.get(paiva));
	// }
	// ++indeksi;
	// }
	//			
	// for (String paiva : suodatettu.keySet()) {
	// List<Sarja> sarjat = suodatettu.get(paiva);
	// // if(indeksi2 < 2){
	// // System.out.println("sarjat.size(): " + sarjat.size());
	// // }
	// for (Sarja sarja : sarjat) {
	// List<Tuotetietorivi> rivit = sarja
	// .hae_tuotteet_tilauksittain(this);
	// for (Tuotetietorivi rivi : rivit) {
	//						
	//
	// if("Kyllä".equals(rasti)){
	// if("POA".equals(rivi.getRakenne())){
	// tuotetiedot_wrapper.setKokonaisrasti_poa(tuotetiedot_wrapper.getKokonaisrasti_poa()
	// + rivi.getKpl());
	// }
	// if("HDF".equals(rivi.getRakenne())){
	// tuotetiedot_wrapper.setKokonaisrasti_hdf(tuotetiedot_wrapper.getKokonaisrasti_hdf()
	// + rivi.getKpl());
	// }
	// if("Paneeli".equals(rivi.getRakenne())){
	// tuotetiedot_wrapper.setKokonaisrasti_paneeli(tuotetiedot_wrapper.getKokonaisrasti_paneeli()
	// + rivi.getKpl());
	// }
	// if("Muut".equals(rivi.getRakenne())){
	// tuotetiedot_wrapper.setKokonaisrasti_muut(tuotetiedot_wrapper.getKokonaisrasti_muut()
	// + rivi.getKpl());
	// }
	// }
	// boolean lisaa = true;
	// if (!"Kaikki".equals(rakenne)
	// && !rakenne.equals(rivi.getRakenne())) {
	// lisaa = false;
	// }
	// if (lisaa) {
	// // Päivän ovet
	// Double paivan_kokonaismaara = paivan_ovet
	// .get(paiva);
	// if (paivan_kokonaismaara == null) {
	// paivan_kokonaismaara = 0.0;
	// }
	// paivan_kokonaismaara += rivi.getKpl();
	// paivan_ovet.put(paiva, paivan_kokonaismaara);
	//
	// // Viikon ovet
	// Double viikon_kokonaismaara = viikon_ovet.get(sarja
	// .getToimitusviikko());
	// if (viikon_kokonaismaara == null) {
	// viikon_kokonaismaara = 0.0;
	// }
	// viikon_kokonaismaara += rivi.getKpl();
	// viikon_ovet.put(sarja.getToimitusviikko(),
	// viikon_kokonaismaara);
	//
	// rivi.setTilaussarja(sarja);
	// rivi.setPaiva(paiva);
	// rivi.setSarja(sarja.getNimi());
	// tuotetietorivit.add(rivi);
	// }
	// }
	// }
	// }
	// List<String> viikot = new Vector<String>();
	// viikot.addAll(viikon_ovet.keySet());
	// viikon_kapasiteetit = Kapasiteettihallinta.hae_kapasiteetti(
	// rakenne, viikot);
	// tuotetiedot_wrapper.setViikon_kapasiteetit(viikon_kapasiteetit);
	// int indeksi2 = 0;
	//			
	// // for (String key : tuotetiedot_wrapper.getPaivan_ovet().keySet()) {
	// for (String key : suodatettu.keySet()) {
	// Double paivan_ovimaara = tuotetiedot_wrapper.getPaivan_ovet()
	// .get(key);
	// if (paivan_ovimaara != null) {
	// double kpl = paivan_ovimaara;
	// String pelkka_pvm = key.substring(3, key.length());
	// if("Kyllä".equals(rasti)){
	// pelkka_pvm = "Rästi";
	// tuotetiedot_wrapper.setRasti(kpl);
	// }
	// String paivan_ovimaara_string = Integer.toString((int) kpl);
	// tuotetiedot_wrapper.getPaivavalikko().add(pelkka_pvm + ", ovia  " +
	// paivan_ovimaara_string + "|" + indeksi2);
	// // Collections.sort(tuotetiedot_wrapper.getPaivavalikko());
	// }
	// ++indeksi2;
	//				
	// }
	// }
	// catch(Exception e){
	// e.printStackTrace();
	// }
	// return tuotetiedot_wrapper;
	// }
	
	public void tallenna_viikkodata(Tuotetiedot_wrapper ttw){
		Basics basics = new Basics();
		Database db = null;
		View view = null;
		Document doc = null;
		try{
			db = basics.getDatabase();
			view = db.getView("viikkodata");
			List<String> avainlista = new Vector<String>();
//			avainlista.add("rästi");
			avainlista.addAll(ttw.getViikon_ovet().keySet());
			for(String key: avainlista){
				doc = view.getDocumentByKey(key);
//				double summa = 0;
//				if("rästi".equals(key)){
//					summa = ttw.getRasti();
//				}
//				else{
//					summa = ttw.getViikon_ovet().get(key);
//				}
				double hdf = 0;
				double poa = 0;
				double paneeli = 0;
				double muut = 0;
				for(Tuotetietorivi ttr: ttw.getTuotetietorivit()){
					if(key.equals(ttr.getViikko())){
						if("HDF".equals(ttr.getRakenne())){
							hdf += ttr.getKpl();
						}
						if("POA".equals(ttr.getRakenne())){
							poa += ttr.getKpl();
						}
						if("Paneeli".equals(ttr.getRakenne())){
							paneeli += ttr.getKpl();
						}
						if("Muut".equals(ttr.getRakenne())){
							muut += ttr.getKpl();
						}
					}
				}
				if(doc == null){
//					System.out.println("luodaan viikkodatadokumentti");
					doc = db.createDocument();
					doc.replaceItemValue("form", "viikkodata");
					doc.replaceItemValue("viikko", key);
					
					doc.replaceItemValue("hdf", hdf);
					doc.replaceItemValue("poa", poa);
					doc.replaceItemValue("paneeli", paneeli);
					doc.replaceItemValue("muut", muut);
					
					doc.computeWithForm(false, false);
					doc.save();
				}
				else{
//					System.out.println("tallennetaan viikkodatadokumentin päälle");
					doc.replaceItemValue("hdf", hdf);
					doc.replaceItemValue("poa", poa);
					doc.replaceItemValue("paneeli", paneeli);
					doc.replaceItemValue("muut", muut);
					
					doc.save();
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		Basics.incinerate(doc,view,db);
	}

	private Tuotetiedot_wrapper tayta_wrapper(String rakenne,
			LinkedHashMap<String, List<Sarja>> data, String rasti, String tilausnumero) {
		Tuotetiedot_wrapper tuotetiedot_wrapper = new Tuotetiedot_wrapper();
		try {
			// System.out.println("rasti: " + rasti);
			LinkedHashMap<String, List<Sarja>> suodatettu = new LinkedHashMap<String, List<Sarja>>();
			List<Tuotetietorivi> tuotetietorivit = new Vector<Tuotetietorivi>();
			LinkedHashMap<String, Double> paivan_ovet = new LinkedHashMap<String, Double>();
			TreeMap<String, Double> viikon_ovet = new TreeMap<String, Double>();
			TreeMap<String, Double> viikon_kapasiteetit = new TreeMap<String, Double>();
			tuotetiedot_wrapper.setPaivan_ovet(paivan_ovet);
			tuotetiedot_wrapper.setViikon_ovet(viikon_ovet);
			tuotetiedot_wrapper.setViikon_kapasiteetit(viikon_kapasiteetit);
			tuotetiedot_wrapper.setTuotetietorivit(tuotetietorivit);
			int indeksi = 0;
			int rastipaivan_indeksi = this.hae_rastipaivan_indeksi();

			// otetaan mukaan vain rästi tai muut työt
			for (String paiva : data.keySet()) {
				if (indeksi == rastipaivan_indeksi && "Kyllä".equals(rasti)) {
					suodatettu.put(paiva, data.get(paiva));
				}
				if (indeksi > rastipaivan_indeksi && "Ei".equals(rasti)) {
					suodatettu.put(paiva, data.get(paiva));
				}
				++indeksi;
			}

			int printlimit = 10;
			for (String paiva : suodatettu.keySet()) {
				List<Sarja> sarjat = suodatettu.get(paiva);
//				if(printlimit > 0){
//					 System.out.println(paiva + ": " + sarjat.size());
//				}
				printlimit--;
				for (Sarja sarja : sarjat) {
					List<Tuotetietorivi> rivit = sarja
							.hae_tuotteet_tilauksittain(this);
					for (Tuotetietorivi rivi : rivit) {

						if ("Kyllä".equals(rasti)) {
							if ("POA".equals(rivi.getRakenne())) {
								tuotetiedot_wrapper
										.setKokonaisrasti_poa(tuotetiedot_wrapper
												.getKokonaisrasti_poa()
												+ rivi.getKpl());
							}
							if ("HDF".equals(rivi.getRakenne())) {
								tuotetiedot_wrapper
										.setKokonaisrasti_hdf(tuotetiedot_wrapper
												.getKokonaisrasti_hdf()
												+ rivi.getKpl());
							}
							if ("Paneeli".equals(rivi.getRakenne())) {
								tuotetiedot_wrapper
										.setKokonaisrasti_paneeli(tuotetiedot_wrapper
												.getKokonaisrasti_paneeli()
												+ rivi.getKpl());
							}
							if ("Muut".equals(rivi.getRakenne())) {
								tuotetiedot_wrapper
										.setKokonaisrasti_muut(tuotetiedot_wrapper
												.getKokonaisrasti_muut()
												+ rivi.getKpl());
							}
						}
						boolean lisaa = true;
						if (!"Kaikki".equals(rakenne)
								&& !rakenne.equals(rivi.getRakenne())) {
							lisaa = false;
						}
						if(tilausnumero != null && !"".equals(tilausnumero)){
							if(!rivi.getTilausnumero().equals(tilausnumero)){
								lisaa = false;
							}
						}
						if (lisaa) {
							// Päivän ovet
							Double paivan_kokonaismaara = paivan_ovet
									.get(paiva);
							if (paivan_kokonaismaara == null) {
								paivan_kokonaismaara = 0.0;
							}
							paivan_kokonaismaara += rivi.getKpl();
							paivan_ovet.put(paiva, paivan_kokonaismaara);

							// Viikon ovet
							Double viikon_kokonaismaara = viikon_ovet.get(sarja
									.getToimitusviikko());
							if (viikon_kokonaismaara == null) {
								viikon_kokonaismaara = 0.0;
							}
							viikon_kokonaismaara += rivi.getKpl();
							viikon_ovet.put(sarja.getToimitusviikko(),
									viikon_kokonaismaara);

							rivi.setTilaussarja(sarja);
							rivi.setPaiva(paiva);
							rivi.setSarja(sarja.getNimi());
							tuotetietorivit.add(rivi);
						}
					}
				}
			}
			List<String> viikot = new Vector<String>();
			viikot.addAll(viikon_ovet.keySet());
			viikon_kapasiteetit = Kapasiteettihallinta.hae_kapasiteetti(
					rakenne, viikot);
			tuotetiedot_wrapper.setViikon_kapasiteetit(viikon_kapasiteetit);
			int indeksi2 = 0;

			// for (String key : tuotetiedot_wrapper.getPaivan_ovet().keySet())
			// {
			boolean skip = true;
			
			for (String key : data.keySet()) {
				
				
				
				// rästipäivä pois
				if (skip) {
					skip = false;
					continue;
				}
				Double paivan_ovimaara = tuotetiedot_wrapper.getPaivan_ovet()
						.get(key);
				if (paivan_ovimaara != null) {
					double kpl = paivan_ovimaara;
					// String pelkka_pvm = key.substring(3, key.length());
					String pelkka_pvm = key;
					if (!pelkka_pvm.contains("su")) {

						if ("Kyllä".equals(rasti)) {
							pelkka_pvm = "Rästi";
							tuotetiedot_wrapper.setRasti(kpl);
						}
						String paivan_ovimaara_string = Integer
								.toString((int) kpl);
						tuotetiedot_wrapper.getPaivavalikko().add(
								pelkka_pvm + ", ovia  "
										+ paivan_ovimaara_string + "|"
										+ key);
						// Collections.sort(tuotetiedot_wrapper.getPaivavalikko());
					}
				} else {
					double kpl = 0;
					// String pelkka_pvm = key.substring(3, key.length());
					String pelkka_pvm = key;
					if (!pelkka_pvm.contains("su")) {
						if ("Kyllä".equals(rasti)) {
							pelkka_pvm = "Rästi";
							tuotetiedot_wrapper.setRasti(kpl);
						}
						String paivan_ovimaara_string = Integer
								.toString((int) kpl);
						tuotetiedot_wrapper.getPaivavalikko().add(
								pelkka_pvm + ", ovia  "
										+ paivan_ovimaara_string + "|"
										+ key);
					}
				}
				++indeksi2;

			}
			if ("POA".equals(rakenne)) {
				tuotetiedot_wrapper.setRasti(tuotetiedot_wrapper.getKokonaisrasti_poa());
			}
			if ("HDF".equals(rakenne)) {
				tuotetiedot_wrapper.setRasti(tuotetiedot_wrapper.getKokonaisrasti_hdf());
			}
			if ("Paneeli".equals(rakenne)) {
				tuotetiedot_wrapper.setRasti(tuotetiedot_wrapper.getKokonaisrasti_paneeli());
			}
			if ("Muut".equals(rakenne)) {
				tuotetiedot_wrapper.setRasti(tuotetiedot_wrapper.getKokonaisrasti_muut());
			}
			if("Kaikki".equals(rakenne)){
				tuotetiedot_wrapper.setRasti(
						tuotetiedot_wrapper.getKokonaisrasti_poa()
						+
						tuotetiedot_wrapper.getKokonaisrasti_hdf()
						+
						tuotetiedot_wrapper.getKokonaisrasti_paneeli()
						+
						tuotetiedot_wrapper.getKokonaisrasti_muut()
				);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return tuotetiedot_wrapper;
	}

	public void siirraSarja_monta_paivaa(Sarja sarja, Date siirtodate, String rasti) {
		// siirraSarja(sarja.getSarjaid(), (int)
		// sarja.getSiirra_monta_paivaa());
		int siirtopaivat = 0;
		if (siirtodate != null) {
			Calendar eilen = Calendar.getInstance();
			eilen.add(Calendar.DATE, -1);
			Calendar siirtopaiva = Calendar.getInstance();
			siirtopaiva.setTime(siirtodate);
			eilen.set(Calendar.HOUR_OF_DAY, 2);
			eilen.set(Calendar.MINUTE, 0);
			eilen.set(Calendar.SECOND, 0);
			eilen.set(Calendar.MILLISECOND, 0);
			siirtopaiva.set(Calendar.HOUR_OF_DAY, 2);
			siirtopaiva.set(Calendar.MINUTE, 0);
			siirtopaiva.set(Calendar.SECOND, 0);
			siirtopaiva.set(Calendar.MILLISECOND, 0);
			long difference = siirtopaiva.getTimeInMillis()
					- eilen.getTimeInMillis();
			siirtopaivat = (int) (difference / (1000 * 60 * 60 * 24));
		}
		if(!"Kyllä".equals(rasti)){
			siirtopaivat -=1;
		}
		// System.out.println("siirtopaivat: " + siirtopaivat);
//		System.out.println("siirtopaivat: " + siirtopaivat);
		siirraSarja(sarja.getSarjaid(), (int) siirtopaivat);
		sarja.setSiirra_monta_paivaa(0);
	}

	public void siirraSarja_monta_paivaa(Sarja sarja, double siirtopaivat) {
		// siirraSarja(sarja.getSarjaid(), (int)
		// sarja.getSiirra_monta_paivaa());
		siirraSarja(sarja.getSarjaid(), (int) siirtopaivat);
		sarja.setSiirra_monta_paivaa(0);
	}

	public void siirraSarja_monta_paivaa(Sarja sarja, String siirtopaivat,
			String rasti) {
		try {
			SimpleDateFormat sdf = new SimpleDateFormat("EEE dd.MM.yyyy");
			Date siirtodate = sdf.parse(siirtopaivat);
			siirraSarja(sarja.getSarjaid(), siirtodate);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
//	public void siirraSarja_monta_paivaa(Sarja sarja, String siirtopaivat,
//			String rasti) {
//		// siirraSarja(sarja.getSarjaid(), (int)
//		// sarja.getSiirra_monta_paivaa());
////		System.out.println("siirtopaivat: " + siirtopaivat);
//		int paivat = (int) Integer.parseInt(siirtopaivat);
//		if ("Kyllä".equals(rasti)) {
//			paivat += 1;
//		}
//		// System.out.println("paivat: " + paivat);
//		siirraSarja(sarja.getSarjaid(), paivat);
//		sarja.setSiirra_monta_paivaa(0);
//	}

	public void siirraSarja(String sarjaid, int tyopaivia) {

		Database sarjoitusdb = null;
		View sarjahaku = null;
		Basics p = new Basics();
		Database db = p.getDatabase();
		View haku = null;
		try {
			Session session = p.getSession();
			haku = db.getView("TyotbyOviID");
			Vector<Solutyo> paivitetyt = new Vector<Solutyo>();
			// Kun siirretään sarjaa, siirtyy kaikki saman sarjan ovet ja
			// jokaisen oven jokainen vaihe.
			Date kokoonpanodate = null;
			if (!"".equals(sarjaid)) {
				for (Solutyo element : getTyot()) {
					if (element.getKuitattu() == null
							&& element.getVahvistettu() != null) {
						if (element.getTuotantosarjaid().equals(sarjaid)) {
							element.setVahvistamaton(false);
							Date uuspv = ath.lisaaTyopaivia(element
									.getVahvistettu(), tyopaivia, ath, false);
							element.setVahvistettu(uuspv);

							if (!paivitetyt.contains(element.getOviid())) {
								paivitetyt.add(element);
							}
							// Lisätään tallennus
						}
					}
				}

				SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm",
						Locale.GERMAN);
				for (Solutyo st : paivitetyt) {
					String oviid = st.getOviid();
					String tuotantopolkuid = "";
					String tilausid = "";
					String nro = "";
					String tilaussarjaid = "";
					double kpl = 0;
					Date deadline = null;

					List<Solutyo> eratyolista = eratyot(oviid);

					Vector<String> vahv = new Vector<String>();
					Vector<String> jarj = new Vector<String>();

					for (Solutyo element : eratyolista) {
						nro = element.getOvinumero();
						tilaussarjaid = element.getTuotantosarjaid();
						kpl = element.getKpl();
						deadline = element.getDeadline();
						tuotantopolkuid = element.getTuotantopolkuid();
						if ("".equals(tilausid)) {
							tilausid = element.getTilausid();
						}
						if (element.getVahvistettu() != null) {
							String pv = sdf.format(element.getVahvistettu());
							String vko = weekfrmt(element.getVahvistettu());
							element.setVko(vko);
							vahv.add(element.getTuotantostepid() + "|" + pv);
							jarj.add(element.getTuotantostepid() + "|0"); // siiiretään
							// aina
							// päivän
							// ensimmäiseksi
							element.setJarjestys(0);
						}

					}

					Document tdoc = haku.getDocumentByKey(oviid, true);
					if (tdoc == null) {
						tdoc = db.createDocument();
						tdoc.replaceItemValue("Form", "Tyo");
						tdoc.replaceItemValue("OviID", oviid);
						tdoc.replaceItemValue("TilausID", tilausid);

						tdoc.replaceItemValue("nro", nro);
						tdoc.replaceItemValue("tilaussarjaid", tilaussarjaid);
						tdoc.replaceItemValue("kpl", kpl);
						if (deadline != null) {
							tdoc.replaceItemValue("deadline", session
									.createDateTime(deadline));
						}
						tdoc.replaceItemValue("tuotantopolkuid",
								tuotantopolkuid);
					}
					tdoc.replaceItemValue("Vahvistukset", vahv);
					tdoc.replaceItemValue("Jarjestykset", jarj);
					tdoc.save(false, false);

				}

			}
			

		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(haku,sarjahaku,sarjoitusdb);

	}

	public void siirraSarja(String sarjaid, Date uuspv) {

		Basics p = new Basics();
		Database db = p.getDatabase();
		Database sarjoitusdb = null;
		View sarjahaku = null;
		View haku = null;
		try {
			Session session = p.getSession();
			haku = db.getView("TyotbyOviID");
			Vector<Solutyo> paivitetyt = new Vector<Solutyo>();
			// Kun siirretään sarjaa, siirtyy kaikki saman sarjan ovet ja
			// jokaisen oven jokainen vaihe.
			Date kokoonpanodate = null;
			if (!"".equals(sarjaid)) {
				for (Solutyo element : getTyot()) {
					if (element.getKuitattu() == null
							&& element.getVahvistettu() != null) {
						if (element.getTuotantosarjaid().equals(sarjaid)) {
							element.setVahvistamaton(false);
//							Date uuspv = ath.lisaaTyopaivia(element
//									.getVahvistettu(), tyopaivia, ath, false);
							element.setVahvistettu(uuspv);
							
							//Otetaan kokoonpanopäivä talteen niin voidaan tallentaa se tilaussarjadokumentille
							if("3E2A79F83412980EC22588590027119C".equals(element.getTyopisteid())){
								kokoonpanodate = element.getVahvistettu();
							}

							if (!paivitetyt.contains(element.getOviid())) {
								paivitetyt.add(element);
							}
							// Lisätään tallennus
						}
					}
				}

				SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm",
						Locale.GERMAN);
				for (Solutyo st : paivitetyt) {
					String oviid = st.getOviid();
					String tuotantopolkuid = "";
					String tilausid = "";
					String nro = "";
					String tilaussarjaid = "";
					double kpl = 0;
					Date deadline = null;

					List<Solutyo> eratyolista = eratyot(oviid);

					Vector<String> vahv = new Vector<String>();
					Vector<String> jarj = new Vector<String>();

					for (Solutyo element : eratyolista) {
						nro = element.getOvinumero();
						tilaussarjaid = element.getTuotantosarjaid();
						kpl = element.getKpl();
						deadline = element.getDeadline();
						tuotantopolkuid = element.getTuotantopolkuid();
						if ("".equals(tilausid)) {
							tilausid = element.getTilausid();
						}
						if (element.getVahvistettu() != null) {
							String pv = sdf.format(element.getVahvistettu());
							String vko = weekfrmt(element.getVahvistettu());
							element.setVko(vko);
							vahv.add(element.getTuotantostepid() + "|" + pv);
							jarj.add(element.getTuotantostepid() + "|0"); // siiiretään
							// aina
							// päivän
							// ensimmäiseksi
							element.setJarjestys(0);
						}

					}

					Document tdoc = haku.getDocumentByKey(oviid, true);
					if (tdoc == null) {
						tdoc = db.createDocument();
						tdoc.replaceItemValue("Form", "Tyo");
						tdoc.replaceItemValue("OviID", oviid);
						tdoc.replaceItemValue("TilausID", tilausid);

						tdoc.replaceItemValue("nro", nro);
						tdoc.replaceItemValue("tilaussarjaid", tilaussarjaid);
						tdoc.replaceItemValue("kpl", kpl);
						if (deadline != null) {
							tdoc.replaceItemValue("deadline", session
									.createDateTime(deadline));
						}
						tdoc.replaceItemValue("tuotantopolkuid",
								tuotantopolkuid);
					}
					tdoc.replaceItemValue("Vahvistukset", vahv);
					tdoc.replaceItemValue("Jarjestykset", jarj);
					tdoc.save(false, false);
				}
			}
			
			if(p.getDatabase().getFilePath().contains("template")){
//				SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
//				System.out.println(sdf.format(kokoonpanodate));
				if(kokoonpanodate != null){
					Calendar cal = Calendar.getInstance();
					cal.setTime(kokoonpanodate);
					int viikko = cal.get(Calendar.WEEK_OF_YEAR);
					int vuosi = cal.get(Calendar.YEAR);
//					System.out.println(viikko + "-" + vuosi);
					sarjoitusdb = p.getSession().getDatabase("","tuotannon_ohjaus.nsf");
					sarjahaku = sarjoitusdb.getView("TilaussarjatByTilaussarjaID");
					sarjahaku.setAutoUpdate(false);
					Document tilaussarjadoc = sarjahaku.getDocumentByKey(sarjaid,true);
//					System.out.println("tilaussarjadoc: " + tilaussarjadoc);
					if(tilaussarjadoc != null){
						String tviikko = Integer.toString(viikko);
						String tvuosi = Integer.toString(vuosi);
						tilaussarjadoc.replaceItemValue("lukittu_tuotantoviikko", tviikko);
						tilaussarjadoc.replaceItemValue("lukittu_tuotantovuosi", tvuosi);
						tilaussarjadoc.save();
						tilaussarjadoc.recycle();
					}
				}
			}

		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(haku,sarjahaku,sarjoitusdb);

	}

	public void siirraTyo(Solutyo st, int tyopaivia) {
		st.setVahvistamaton(false);
		Basics p = new Basics();
		Database db = p.getDatabase();
		try {
			Session session = p.getSession();
			if (!"".equals(st.getOviid())) {
				View haku = db.getView("TyotbyOviID");
				Document tdoc = haku.getDocumentByKey(st.getOviid(), true);
				SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm",
						Locale.GERMAN);

				// Varmistetaan, että muilla töillä on samat deadlinet
				if (st.getVahvistettu() == null) {
					st.setVahvistettu(st.getDeadline());
				}

				Date uuspv = ath.lisaaTyopaivia(st.getVahvistettu(), tyopaivia,
						ath, false);
				st.setVahvistettu(uuspv);
				List<Solutyo> eratyolista = eratyot(st.getOviid());

				Vector<String> vahv = new Vector<String>();
				for (Solutyo element : eratyolista) {
					/*
					 * if (element.getVahvistettu()==null) {
					 * element.setVahvistettu(element.getDeadline()); } if
					 * (element.getVahvistettu()==null) { Calendar cal =
					 * Calendar.getInstance();
					 * cal.setTime(element.getDeadline());
					 * cal.set(Calendar.HOUR_OF_DAY, 0);
					 * element.setVahvistettu(cal.getTime()); } Date uuspv =
					 * ath.lisaaTyopaivia(element.getVahvistettu(), tyopaivia,
					 * ath); element.setVahvistettu(uuspv);
					 */
					if (element.getVahvistettu() != null) {
						String pv = sdf.format(element.getVahvistettu());
						String vko = weekfrmt(element.getVahvistettu());
						element.setVko(vko);
						vahv.add(element.getTuotantostepid() + "|" + pv);
					}

				}

				if (tdoc == null) {
					tdoc = db.createDocument();
					tdoc.replaceItemValue("Form", "Tyo");
					tdoc.replaceItemValue("OviID", st.getOviid());
					tdoc.replaceItemValue("TilausID", st.getTilausid());

					tdoc.replaceItemValue("nro", st.getOvinumero());
					tdoc.replaceItemValue("tilaussarjaid", st
							.getTuotantosarjaid());
					tdoc.replaceItemValue("kpl", st.getKpl());
					if (st.getDeadline() != null) {
						tdoc.replaceItemValue("deadline", session
								.createDateTime(st.getDeadline()));
					}
					tdoc.replaceItemValue("tuotantopolkuid", st
							.getTuotantopolkuid());
				}

				tdoc.replaceItemValue("Vahvistukset", vahv);
				tdoc.save(false, false);
				st.setId(tdoc.getUniversalID());

			} else {
				if (st.getVahvistettu() != null) {
					Date uuspv = ath.lisaaTyopaivia(st.getVahvistettu(),
							tyopaivia, ath, false);
					st.setVahvistettu(uuspv);
					st.Tallennavalityo();
				}

			}

		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public String getHaku() {
		if (haku == null) {
			haku = "";
		}
		return haku;
	}

	public void setHaku(String haku) {
		this.haku = haku;
	}

	public Solutyo getAktiivinenvaihe() {
		return aktiivinenvaihe;
	}

	public void setAktiivinenvaihe(Solutyo aktiivinenvaihe) {
		this.aktiivinenvaihe = aktiivinenvaihe;
	}

	public void paivitavaihemuutos() {
		if (getAktiivinenvaihe() != null) {
			int siirra = 0;
			if (getAktiivinenvaihe().getTmpvahvistettu() != null
					&& getAktiivinenvaihe().getVahvistettu() != null) {
				siirra = ath.getBusinessDayCount(getAktiivinenvaihe()
						.getVahvistettu(), getAktiivinenvaihe()
						.getTmpvahvistettu());
			} else if (getAktiivinenvaihe().getTmpvahvistettu() != null
					&& getAktiivinenvaihe().getDeadline() != null) {
				siirra = ath.getBusinessDayCount(getAktiivinenvaihe()
						.getDeadline(), getAktiivinenvaihe()
						.getTmpvahvistettu());
			}
			if (siirra > 0 || siirra < 0) {
				getAktiivinenvaihe().setTmpvahvistettu(null);
				siirraSarja(getAktiivinenvaihe(), siirra);
				setAktiivinenvaihe(null);
			}
			// ath.getBusinessDayCount(d1, d2)

		}
	}

	public double viikkokapasiteetti(String tyopisteid, String vko) {
		double ret = 0;

		// Kapacache kpc = (Kapacache) FacesContext.getCurrentInstance()
		// .getApplication().getVariableResolver()
		// .resolveVariable(FacesContext.getCurrentInstance(), "Kapacache");
		//		
		// for ( Entry<String,Tuotantopolku> tpe :
		// getTuotantopolut().entrySet()) {
		// for(Entry<String,Tuotantostep>tts :
		// tpe.getValue().getStepit().entrySet()) {
		// if (tyopisteid.equals(tts.getValue().getTyopisteid())) {
		// for(String s : tpe.getValue().getTuoteryhmat()) {
		// if (kpc.getKapasiteetti().containsKey(vko +"/"+ s)) {
		// double soluvkokapa = kpc.getKapasiteetti().get(vko +"/"+ s);
		// ret += soluvkokapa*(tts.getValue().getProsentti()/100);
		// break;
		// }
		//
		// }
		//					
		// }
		// }
		// }

		return ret;
	}

	public double laskekaytettyaika(Solutyo st) {
		double ret = 0;
		if (st.isKuittausvaihe()) {
			List<Solutyo> et = eratyot(st.getOviid());
			double muuttunnit = 0;
			for (Solutyo styo : et) {
				if (!styo.isKuittausvaihe()) {
					muuttunnit += styo.getKesto();
				}
			}
			// lasketaan aiemmat vaiheet yhteensä
			// jos projektille on kirjattu jo aiempien vaiheiden yhteenlaskettu
			// summa, vähennetään
			if (getEracache().containsKey(st.getOviid())) {
				Era e = getEracache().get(st.getOviid());
				if (e.getVatot() > muuttunnit) {
					return e.getVatot() - muuttunnit;
				}
			}
		}

		return ret;
	}

	public double laskekaytettyaikawanha(Solutyo st) {
		double ret = 0;

		if (st.isKuittausvaihe()) {
			double kaytetty = 0; // oletetaan, että alkuvaiheisiin menee nille
			// laskettu aika
			List<Solutyo> et = eratyot(st.getOviid());
			boolean muutkuitattu = true;
			for (Solutyo styo : et) {
				if (!styo.isKuittausvaihe()) {
					if (styo.getKuitattu() == null) {
						muutkuitattu = false;
					} else {
						kaytetty += styo.getKesto();
					}
				}
			}

			if (muutkuitattu) {
				if (getEracache().containsKey(st.getOviid())) {
					Era e = getEracache().get(st.getOviid());
					double kirjatuttunnit = e.getVatot() - kaytetty;
					if (kirjatuttunnit >= 0.1) {
						// kirjattuja tunteja jäi alkuvaiheden vähennyksen
						// jälkeen näytettäväksi.
						return kirjatuttunnit;
					}
					// return e.getVa()-e.getVatot();

				}
			}

		}

		return ret;
	}

	public String getOhitetutnakyvissa() {
		if (ohitetutnakyvissa == null) {
			ohitetutnakyvissa = "0";
		}
		return ohitetutnakyvissa;
	}

	public void setOhitetutnakyvissa(String ohitetutnakyvissa) {
		this.ohitetutnakyvissa = ohitetutnakyvissa;
	}

	// public HashMap<String, Date> getSarjadeadline() {
	// if (sarjadeadline == null) {
	// sarjadeadline = new HashMap<String, Date>();
	// }
	// return sarjadeadline;
	// }
	//
	// public void setSarjadeadline(HashMap<String, Date> sarjadeadline) {
	// this.sarjadeadline = sarjadeadline;
	// }
	//
	// public HashMap<String, Date> getSarjapvm() {
	// if (sarjapvm == null) {
	// sarjapvm = new HashMap<String, Date>();
	// }
	// return sarjapvm;
	// }
	//
	// public void setSarjapvm(HashMap<String, Date> sarjapvm) {
	// this.sarjapvm = sarjapvm;
	// }

	public HashMap<String, String> getSarjaotsikot() {
		if (sarjaotsikot == null) {
			sarjaotsikot = new HashMap<String, String>();
		}
		return sarjaotsikot;
	}

	public HashMap<String, Integer> getSarjakoot() {
		if (sarjakoot == null) {
			sarjakoot = new HashMap<String, Integer>();
		}
		return sarjakoot;
	}

	// public void setSarjaotsikot(HashMap<String, String> sarjaotsikot) {
	// this.sarjaotsikot = sarjaotsikot;
	// }
	public String sarjaotsikko_kappalemaaralla(String sarjaid) {
		String ret = sarjaid;
		if (sarjaid != null && (!"".equals(sarjaid))) {
			if (getSarjaotsikot().containsKey(sarjaid)) {
				if (this.getValittupiste() != null) {
					Integer sarjakoko = getSarjakoot().get(
							sarjaid + this.getValittupiste());
					if (sarjakoko != null) {

						return getSarjaotsikot().get(sarjaid) + " ("
								+ sarjakoko + ")";
					}
				}
				return getSarjaotsikot().get(sarjaid);
			}
		}

		return ret;
	}

	public String sarjaotsikko(String sarjaid) {
		String ret = sarjaid;
		if (sarjaid != null && (!"".equals(sarjaid))) {
			if (getSarjaotsikot().containsKey(sarjaid)) {
				return getSarjaotsikot().get(sarjaid);
			}
		}

		return ret;
	}

	// public String haesarjaotsikko(String oviid){
	// String ret ="Sarjatieto puuttuu";
	// for (Solutyo element : getTyot()) {
	// if (element.getOviid().equals(oviid)){
	// if (getSarjaotsikot().containsKey(element.getTuotantosarjaid())){
	// return getSarjaotsikot().get(element.getTuotantosarjaid());
	// }
	// }
	// }
	// return ret;
	// }
	// public String haeoviotsikko(String oviid){
	// String ret ="Sarjatieto puuttuu";
	// for (Solutyo element : getTyot()) {
	// if (element.getOviid().equals(oviid)){
	// return element.getOvinumero();
	// }
	// }
	// return ret;
	// }
	public String haesarjaotsikko2(String tilaussarjaid) {
		String ret = "Sarjatieto puuttuu";
		if (getSarjaotsikot().containsKey(tilaussarjaid)) {
			return getSarjaotsikot().get(tilaussarjaid);
		}
		return ret;
	}

	public String hae_lisakommentti(String oviid, String tyopisteid) {
		for (Solutyo element : getTyot()) {
			if (element.getOviid().contains(oviid)) {
				if (element.getTyopisteid().equals(tyopisteid)) {
					return element.hae_lisakommentti();

				}
			}
		}
		return "";
	}

	public String hae_suunniteltu_kokoonpanopaiva(String oviid) {

		// SimpleDateFormat sdf = new SimpleDateFormat("dd.MM");
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		for (Solutyo element : getTyot()) {
			if (element.getOviid().contains(oviid)) {
				if (element.getTyopisteen_nimi() != null) {
					if (element.getTyopisteen_nimi().toLowerCase().contains(
							"kokoonpano")) {
						if (element.getDeadline() != null) {
							return sdf.format(element.getDeadline());
						}
					}
				}
			}
		}
		return "";
	}

	public String haepallo(String oviid, String tyopisteid) {
		String ret = "lightgrey";
		for (Solutyo element : getTyot()) {
			// if (element.getOviid().equals(oviid))
			// muutettu contains-muotoon, niin saadaan lakanaraporttiin karmit
			// ja kynnykset samalle riville ovien kanssa
			if (element.getOviid().contains(oviid)) {
				if (element.getTyopisteid().equals(tyopisteid)) {

					// return element.varikoodi();
					return element.varikoodi_palautustarkistuksella(this);

				}
			}
		}
		return ret;
	}

	public String haekommentti(String oviid, String tyopisteid) {
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm");
		for (Solutyo element : getTyot()) {
			// if (element.getOviid().equals(oviid)){
			// muutettu contains-muotoon, niin saadaan lakanaraporttiin karmit
			// ja kynnykset samalle riville ovien kanssa
			if (element.getOviid().contains(oviid)) {
				if (element.getTyopisteid().equals(tyopisteid)) {
					String ret = "";
					if (element.getKeskeytetty() != null) {
						for (String s : element.getKommentit()) {
							ret += s + "\n";
						}
					}
					if (element.getKuitattu() != null) {
						ret += "\n" + element.getKuittaaja() + " "
								+ sdf.format(element.getKuitattu());
					}
					if (element.getPalautuskommentti() != null) {

						if (element.getPalautettu_vaiheesta().equals(
								element.getTuotantostepid())) {
							ret += "\n" + element.getPalautuskommentti();
						}
					}
					if (element.getDeadline() != null) {

						ret += "\nsuunniteltu deadline: "
								+ sdf.format(element.getDeadline());
					}
					return ret;
				}
			}
		}
		return "";
	}

	public List<String> hae_keskeytyskommentit(String oviid) {
		List<String> keskeytyskommentit = new Vector<String>();
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm");
		for (Solutyo element : getTyot()) {
			// if (element.getOviid().equals(oviid)){
			// muutettu contains-muotoon, niin saadaan lakanaraporttiin karmit
			// ja kynnykset samalle riville ovien kanssa
			if (element.getOviid().contains(oviid)) {
				if (element.getKeskeytetty() != null) {
					String kommentti = "";
					if (element.getKommentit().size() > 0) {
						kommentti = element.getKommentit().get(
								element.getKommentit().size() - 1);
						String laajennetty_kommentti = "Keskeytetty vaiheessa "
								+ element.getTyopisteen_nimi() + " "
								+ sdf.format(element.getKeskeytetty())
								+ ", viimeisin kommentti: " + kommentti;
						keskeytyskommentit.add(laajennetty_kommentti);
					} else {
						String laajennetty_kommentti = "Keskeytetty vaiheessa "
								+ element.getTyopisteen_nimi() + " "
								+ sdf.format(element.getKeskeytetty());
						keskeytyskommentit.add(laajennetty_kommentti);
					}
				}
			}
		}
		return keskeytyskommentit;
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

	public Vector<String> getKayttajapisteet() {
		// this.getPakkausvaiheet().clear();
		Vector<String> ret = new Vector<String>();
		Basics perus = new Basics();
		Database db = perus.getDatabase();
		Session session = perus.getSession();
		try {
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

	public String tyopolkunimi(String tuotantopolkuid) {
		String ret = "";
		if (tuotantopolkuid != null) {
			if (getTuotantopolut().containsKey(tuotantopolkuid)) {
				return getTuotantopolut().get(tuotantopolkuid).getNimi();
			}
		}

		return ret;
	}

	public Vector<String> getLakanapisteet() {
		if (lakanapisteet == null) {
			lakanapisteet = new Vector<String>();
		}
		return lakanapisteet;
	}

	// public void setLakanapisteet(Vector<String> lakanapisteet) {
	// this.lakanapisteet = lakanapisteet;
	// }

	/*
	 * Palauttaa solutyötä edeltävät työvaiheet vector-valikkona Tätä käytetään,
	 * kun palautetaan työpisteellä esim. reklaamaation takia työ johonkin
	 * edeltävään työvaiheeseen.
	 */
	public String getMaalausvaihe(Solutyo st) {
		if (getTuotantopolut().containsKey(st.getTuotantopolkuid())) {
			Tuotantopolku tp = getTuotantopolut().get(st.getTuotantopolkuid());
			for (String stepid : tp.getStepit().keySet()) {
				Tuotantostep ts = tp.getStepit().get(stepid);
				if (ts != null) {
					if (ts.getOtsikko() != null) {
						if (ts.getOtsikko().toLowerCase().contains("maalaus")) {
							return ts.getId();
						}
					}
				}

			}

		}
		return null;
	}

	public boolean on_maalausvaiheen_jalkeen(Solutyo st) {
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
					if (ts.getOtsikko() != null) {
						if (ts.getOtsikko().toLowerCase().contains("maalaus")) {
							if (ts.getJarjestys() < jarjestys) {
								return true;
							}
						}
					}
				}

			}

		}
		return false;
	}

	public Vector<String> getPalautusvaiheet(String tuotantostepid,
			String tuotantopolkuid) {
		Vector<String> ret = new Vector<String>();
		Tuotantopolku tp = getTuotantopolut().get(tuotantopolkuid);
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
						}
					}
				}

			}

		}

		st.getTuotantostepid();

		return ret;
	}

	/*
	 * Palauttaa tuotantosteppiin liittyvän kuittausvalikon, jos esim. tarvitaan
	 * kuittaukseen tieto millä koneella työ on tehty
	 */

	public Vector<String> getKuittausmerkit(Solutyo st) {
		Vector<String> ret = new Vector<String>();
		if (getTuotantopolut().containsKey(st.getTuotantopolkuid())) {
			Tuotantopolku tp = getTuotantopolut().get(st.getTuotantopolkuid());
			String steppi = st.getTuotantostepid();
			Tuotantostep ts = tp.getStepit().get(steppi);
			if (ts != null) {
				if (ts.naytaMerkkikuittaus()) {
					return ts.getKuittausmerkit();
				}
			}

		}

		return ret;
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

	public Vector<String> getKplvalikko(Solutyo st) {
		Vector<String> ret = new Vector<String>();
		int kpl = (int) st.getKpl();
		if (kpl > 0) {
			for (int i = 0; i < kpl; i++) {
				ret.add(Integer.toString(i + 1));
			}
		}

		return ret;
	}

	public boolean palautaTyo(Solutyo st, String syy, String palauttaja,
			String kpl, String vaiheid) {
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
					rekku.replaceItemValue("Vaiheid", vaiheid);
					rekku.replaceItemValue("OviID", st.getOviid());
					rekku.replaceItemValue("TilausID", st.getTilausid());
					rekku.replaceItemValue("TuotantopolkuID", st
							.getTuotantopolkuid());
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
					return true;
				}
			}

		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return false;

	}

	/**
	 * 
	 * @return Lista avoimista reklamaatioista
	 */

	public HashMap<String, String> hae_varustekategoriat() {
		HashMap<String, String> varustekategoriat = new HashMap<String, String>();
		Basics p = new Basics();
		Database db = p.getDatabase();
		try {
			View varusteet = db.getView("varusteet");
			varusteet.setAutoUpdate(false);
			ViewEntryCollection vec = varusteet.getAllEntries();
			ViewEntry ve = vec.getFirstEntry();
			while (ve != null) {
				if (ve.isDocument()) {
					Document doc = ve.getDocument();
					String nimi = doc.getItemValueString("nimi");
					varustekategoriat.put(doc.getUniversalID(), nimi);
				}
				ViewEntry nextve = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}

			Basics.incinerate(db, varusteet, ve);
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return varustekategoriat;
	}

	public Vector<Reklamaatio> reklamaatiolista() {
		Vector<Reklamaatio> ret = new Vector<Reklamaatio>();

		if (!"Valitse".equals(getValittupiste())) {

		} else {
			return ret;
		}

		Basics p = new Basics();
		Database db = p.getDatabase();
		try {
			View rekut = db.getView("AvoimetReklamaatiot");
			rekut.setAutoUpdate(false);
			DocumentCollection coll = rekut.getAllDocumentsByKey("1", true);
			Document doc = coll.getFirstDocument();
			while (doc != null) {
				Reklamaatio rekku = new Reklamaatio(doc);
				Vector<String> sM = doc.getItemValue("Kuittaukset");
				sM = this.tarkista_multivaluefieldin_tietojen_haku(doc, sM,
						"Kuittaukset");
				HashMap<String, String> kuittaukset = new HashMap<String, String>();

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
				for (String tsid : kuittaukset.keySet()) {
					if ("".equals(kuittaukset.get(tsid))) {
						if (getTuotantopolut().containsKey(
								rekku.getTuotantopolkuid())) {
							Tuotantopolku tp = getTuotantopolut().get(
									rekku.getTuotantopolkuid());
							if (tp.getStepit().containsKey(tsid)) {
								Tuotantostep ts = tp.getStepit().get(tsid);
								if (ts.getTyopisteid()
										.equals(getValittupiste())) {
									naytalistalla = true;
								}

							}
						}
					}
				}
				if (naytalistalla) {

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
								.tarkista_multivaluefieldin_tietojen_haku(doc,
										kommentit, "kommentit");
						if (kommentit.size() > 0) {
						}
						rekku.setKommentit(kommentit);

						rekku.setKuittaukset(kuittaukset);
						ret.add(rekku);
					}

				}
				// setKuittaukset
				Document nextd = coll.getNextDocument(doc);
				doc.recycle();
				doc = null;
				doc = nextd;
			}

			Basics.incinerate(db, rekut, coll);
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return ret;
	}

	public void piilotaLakanapiste(String piste) {
		if (lakanapisteet != null) {
			lakanapisteet.removeElement(piste);
		}
	}

	public void blankRefresh() {

	}

	public List<Oven_tilanne> tilanne2(String tilausid) {
		List<Oven_tilanne> tilanne2 = new Vector<Oven_tilanne>();
		TreeMap<String, Oven_tilanne> tilanne = tilanne(tilausid);
		for (String key : tilanne.keySet()) {
			Oven_tilanne ovi = tilanne.get(key);
			tilanne2.add(ovi);
		}
		return tilanne2;
	}

	public TreeMap<String, Oven_tilanne> tilanne(String tilausid) {
		TreeMap<String, Oven_tilanne> tilanne = new TreeMap<String, Oven_tilanne>();
		Basics basics = new Basics();
		Database db = null;
		View view1 = null;
		DocumentCollection dc = null;
		try {
			db = basics.getSession().getDatabase("", "edux/tuotanto.nsf");
			HashMap<String, Tuotantostep> tuotantostepmap = this
					.hae_tuotantostepit(db);
			view1 = db.getView("TyotbyTilausID");
			dc = view1.getAllDocumentsByKey(tilausid, true);
			Document doc = dc.getFirstDocument();
			Document next_doc = null;
			while (doc != null) {
				Vector<String> kuittaukset = doc.getItemValue("Kuittaukset");
				String nro = doc.getItemValueString("nro");
				String oviid = doc.getItemValueString("oviid");
				String oven_osa = "ovi";
				if (oviid.contains("kynnys")) {
					oven_osa = "kynnys";
				}
				if (oviid.contains("karmi")) {
					oven_osa = "karmi";
				}
				Oven_tilanne ovi = new Oven_tilanne();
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
					if (tuotantostepmap.get(tsid) != null) {
						tuotantostep = tuotantostepmap.get(tsid).getOtsikko();
					}
					String kuittaus_selkokieli = tuotantostep + " ("
							+ kuittauspv + ")";
					ovi.getTilannekartta().add(kuittaus_selkokieli);
				}
				tilanne.put(oviid, ovi);

				next_doc = dc.getNextDocument(doc);
				doc.recycle();
				doc = next_doc;
			}
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(db, view1, dc);
		return tilanne;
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

	public HashMap<String, Tuotantostep> hae_tuotantostepit(Database db) {
		HashMap<String, Tuotantostep> tuotantostepmap = new HashMap<String, Tuotantostep>();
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
					ts.setKuittausvaihe("1".equals(tsdoc
							.getItemValueString("Kuittausvaihe")));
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
		} catch (Exception e) {
			e.printStackTrace();
		}
		return tuotantostepmap;
	}

	//
	// public HashMap<String,Tuotantopolku> hae_tuotantostepit(Database db){
	// HashMap<String,Tuotantopolku> tuotantopolkumap = new
	// HashMap<String,Tuotantopolku>();
	// try {
	//	
	// // ALUSTETAAN TUOTANTOPOLUT JA NIIDEN STEPIT
	// View haku = db.getView("Tuotantopolut");
	// View stephaku = db.getView("TuotantostepitbyTuotantopolkuID");
	// stephaku.setAutoUpdate(false);
	// haku.setAutoUpdate(false);
	// ViewEntryCollection vec = haku.getAllEntries();
	// ViewEntry ve = vec.getFirstEntry();
	// ViewEntry nextve = null;
	// while (ve != null) {
	//	
	// if (ve.isDocument() && ve.isValid()) {
	// Document tpdoc = ve.getDocument();
	// String id = tpdoc.getItemValueString("TuotantopolkuID");
	// String nimi = tpdoc.getItemValueString("Nimi");
	// Tuotantopolku tp = new Tuotantopolku();
	// tp.setId(id);
	// tp.setNimi(nimi);
	// tp.setIndeksi(tpdoc.getItemValueDouble("Indeksi"));
	// ViewEntryCollection vec2 = stephaku.getAllEntriesByKey(id,true);
	// ViewEntry ve2 = vec2.getFirstEntry();
	// while (ve2 != null) {
	// if (ve2.isDocument() && ve2.isValid()) {
	// Document tsdoc = ve2.getDocument();
	// Tuotantostep ts = new Tuotantostep();
	// ts.setJarjestys(tsdoc.getItemValueDouble("Jarjestys"));
	// ts.setOtsikko(tsdoc.getItemValueString("Nimi"));
	// ts.setProsentti(tsdoc.getItemValueDouble("Prosentti"));
	// ts.setTyopisteid(tsdoc.getItemValueString("TyopisteID"));
	// ts.setKuittausvaihe("1".equals(tsdoc.getItemValueString("Kuittausvaihe")));
	// String stepid = tsdoc.getItemValueString("TuotantoStepID");
	// ts.setId(stepid);
	// tp.getStepit().put(stepid, ts);
	// tsdoc.recycle();
	// tsdoc = null;
	// }
	//	
	// ViewEntry nextve2 = vec2.getNextEntry(ve2);
	// ve2.recycle();
	// ve2 = null;
	// ve2 = nextve2;
	// }
	//	
	// tp.jarjesta_stepit();
	// tuotantopolkumap.put(id, tp);
	// tpdoc.recycle();
	// tpdoc = null;
	// Basics.incinerate(vec2);
	// }
	//	
	// nextve = vec.getNextEntry(ve);
	// ve.recycle();
	// ve = null;
	// ve = nextve;
	// }
	//	
	// Basics.incinerate(haku, vec);
	// }catch(Exception e){
	// e.printStackTrace();
	// }
	// return tuotantopolkumap;
	// }

	public List<Lavasijoitus> hae_lavasijoitukset(String oviid) {
		List<Lavasijoitus> lavasijoitukset = new Vector<Lavasijoitus>();
		Basics basics = new Basics();
		Database db = basics.getDatabase();
		try {
			View view = db.getView("lavasijoitusbyoviid");
			DocumentCollection dc = view.getAllDocumentsByKey(oviid);

			Document doc = dc.getFirstDocument();
			Document next_doc = dc.getNextDocument(doc);
			while (doc != null) {

				Lavasijoitus ls = new Lavasijoitus(doc);
				lavasijoitukset.add(ls);

				next_doc = dc.getNextDocument(doc);
				doc.recycle();
				doc = next_doc;
			}

			Basics.incinerate(db, view, dc);
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return lavasijoitukset;
	}

	public void merkkaa_kiireelliseksi(String kiireellinen, Sarja sarja) {
		Basics p = new Basics();
		Database db = p.getDatabase();
		Session session = p.getSession();
		View haku = null;
		HashMap<String, String> tyot = new HashMap<String, String>();
		try {
			haku = db.getView("TyotbyOviID");
			List<String> oviidt = new Vector<String>();
			for (Solutyo element : this.getTyot()) {
				if (!"".equals(sarja.getSarjaid())
						&& sarja.getSarjaid() != null) {
					if (sarja.getSarjaid().equals(element.getTuotantosarjaid())) {
						element.setKiireellinen(kiireellinen);
						if (!oviidt.contains(element.getOviid())) {
							Document tdoc = haku.getDocumentByKey(element
									.getOviid(), true);
							if (tdoc != null) {
								// String kiireellinen =
								// tdoc.getItemValueString("kiireellinen");

								tdoc.replaceItemValue("kiireellinen",
										kiireellinen);
								tdoc.save();
								tdoc.recycle();
								oviidt.add(element.getOviid());
							}
						}
					}
				}
				if ("Kyllä".equals(element.getKiireellinen())) {
					tyot.put(element.getOviid(), element.getOvinumero());
				}

			}

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(db, haku);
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

	public static void varmista_etta_sarja_tyolistalla(String sarjaid,
			String tyopisteid) {

		Basics basics = new Basics();
		Session session = basics.getSession();
		Database liitteet = null;
		View view2 = null;
		Document doc = null;
		Document doc2 = null;
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		// Date tanaan = new Date();
		// Calendar eilen = Calendar.getInstance();
		Database db = basics.getDatabase();
		View view = null;
		// eilen.add(Calendar.DATE, -1);
		// List<String> paivat = Arrays.asList(sdf.format(eilen.getTime()));

		List<String> paivat = Tuotannonohjaus.paivalista();
		try {
			liitteet = session.getDatabase("", "tuotannon_ohjaus.nsf");
			view2 = liitteet.getView("TilaussarjatByTilaussarjaID");
			view = db.getView("tyolistat");
			for (String pvm : paivat) {
				String haku = pvm + "@" + tyopisteid;
				doc = view.getDocumentByKey(haku, true);
				if (doc != null) {
					Vector<String> sarjat = doc.getItemValue("sarjat");
					sarjat = Tuotannonohjaus
							.tarkista_multivaluefieldin_tietojen_haku(doc,
									sarjat, "sarjat");
					boolean sarja_loytyi = false;
					for (String s : sarjat) {
						if (s.contains(sarjaid)) {
							sarja_loytyi = true;
						}
					}
					if (!sarja_loytyi) {
						doc2 = view2.getDocumentByKey(sarjaid, true);
						if (doc2 != null) {
							sarjat.add(doc2.getItemValueString("nimi")
									+ "&kiireellinen|" + sarjaid);
							doc2.recycle();
							doc.replaceItemValue("sarjat", sarjat);
							doc.save();
							doc.recycle();
						}
					}
					doc.recycle();
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, doc2, view2, liitteet, view, db);
	}

	public static List<String> paivalista() {
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		List<String> lista = new Vector<String>();
		int rasti_indeksi = -1;
		// if(Calendar.getInstance().get(Calendar.DAY_OF_WEEK) ==
		// Calendar.MONDAY){
		// rasti_indeksi = -3;
		// }
		for (int i = rasti_indeksi; i < rasti_indeksi + 1; i++) {
			Calendar c = Calendar.getInstance();
			c.add(Calendar.DATE, rasti_indeksi);
			String ots = sdf.format(c.getTime());
			lista.add(ots);
		}
		for (int i = 0; i < 5; i++) {
			Calendar c = Calendar.getInstance();
			c.add(Calendar.DATE, i);
			String ots = sdf.format(c.getTime());
			lista.add(ots);
		}
		return lista;
	}

	public static List<Calendar> paivalista2() {
		List<Calendar> lista = new Vector<Calendar>();
		for (int i = 0; i < 7; i++) {
			Calendar c = Calendar.getInstance();
			c.add(Calendar.DATE, i);
			lista.add(c);
		}
		return lista;
	}

	public static void poista_tyolistadoc(String sarjaid, String tyopisteid,
			View view) {
		Basics basics = new Basics();
		Session session = basics.getSession();
		Document doc = null;
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		// Date tanaan = new Date();
		// Calendar eilen = Calendar.getInstance();
		// eilen.add(Calendar.DATE, -1);
		// List<String> paivat =
		// Arrays.asList(sdf.format(eilen.getTime()),sdf.format(tanaan));
		List<String> paivat = Tuotannonohjaus.paivalista();
		try {
			for (String pvm : paivat) {
				String haku = pvm + "@" + tyopisteid;
				doc = view.getDocumentByKey(haku, true);
				if (doc != null) {
					Vector<String> sarjat = doc.getItemValue("sarjat");
					Vector<String> paivitetyt_sarjat = new Vector<String>();
					sarjat = Tuotannonohjaus
							.tarkista_multivaluefieldin_tietojen_haku(doc,
									sarjat, "sarjat");
					for (String s : sarjat) {
						if (!s.contains(sarjaid)) {
							paivitetyt_sarjat.add(s);
						}
					}
					if (paivitetyt_sarjat.size() < sarjat.size()) {
						doc.replaceItemValue("sarjat", paivitetyt_sarjat);
						doc.save();
					}
					doc.recycle();
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc);
	}

	public void tallenna_tyolista(boolean automaatti) {
		Basics basics = new Basics();
		Session session = basics.getSession();
		Database db = basics.getDatabase();
		Document doc = null;
		View view = null;
		ViewEntryCollection vec = null;
		ViewEntry ve = null;
		ViewEntry next_ve = null;
		Document old_doc = null;
		// if(Calendar.getInstance().get(Calendar.DAY_OF_WEEK) ==
		// Calendar.SATURDAY){
		// automaatti = false;
		// }
		// if(Calendar.getInstance().get(Calendar.DAY_OF_WEEK) ==
		// Calendar.SUNDAY){
		// automaatti = false;
		// }
		try {

			SimpleDateFormat sdf = new SimpleDateFormat(wxf, Locale.GERMAN);
			// Date valittu_viikko = sdf.parse(this.getValittuvko());
			Calendar nyt = Calendar.getInstance();
			// Calendar valittu_viikko_cal = Calendar.getInstance();
			// valittu_viikko_cal.setTime(valittu_viikko);
			// if (nyt.get(Calendar.WEEK_OF_YEAR) != valittu_viikko_cal
			// .get(Calendar.WEEK_OF_YEAR)) {
			// return;
			// }

			view = db.getView("tyolistat");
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

			int printlimit = 20;
			for (int i = 0; i < 4; ++i) {
				Calendar paiva = Calendar.getInstance();
				paiva.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
				paiva.add(Calendar.DATE, i * 7);
				String valittu_viikko = weekfrmt(paiva);
				for (String tpkey : this.getTyopisteet().keySet()) {
					LinkedHashMap<String, List<Sarja>> sarjaviikkolista = this
							.sarjaviikkolista_tuotantoon(tpkey, paiva,
									valittu_viikko);

					for (String key : sarjaviikkolista.keySet()) {
						List<Sarja> sarjat = sarjaviikkolista.get(key);
						boolean tallenna = false;
						String pvmavain = key.substring(3, key.length());
						printlimit--;
						if(printlimit > 0){
//							System.out.println(key + " - " + sarjat.size());
						}
						if (automaatti) {
							if (lista_vanhentunut || cal == null) {
								tallenna = true;
							}
						}
						if (!automaatti) {
							tallenna = true;
						}

						if (tallenna) {
							List<String> rivit = new Vector<String>();
							if (sarjat.size() > 0) {
								// List<String> kiireelliset = new
								// Vector<String>();
								for (Sarja sarja : sarjat) {
									int kpl = (int) sarja.getOvia();
									String kiire = "kiireetön";
									String sarjan_nimi = this
											.sarjaotsikko(sarja.getSarjaid());
									if ("Kyllä".equals(sarja.getKiireellinen())) {
										kiire = "kiireellinen";
									}
									String info = sarjan_nimi + "  (" + kpl
											+ "kpl)" + "&" + kiire + "|"
											+ sarja.getSarjaid();
									rivit.add(info);
								}

								doc = db.createDocument();
								doc.replaceItemValue("form", "tyolista");
								doc.replaceItemValue("pvm", pvmavain);
								doc.replaceItemValue("sarjat", rivit);
								// doc.replaceItemValue("kiire", kiireelliset);
								doc.replaceItemValue("tyopiste", tpkey);
								doc.computeWithForm(false, false);
								doc.save();
							}
						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(db, doc, view, vec, ve, next_ve, old_doc);
	}

	public void tyot_joille_voi_tilata_lasit() {
		List<String> tarkistettavat_polut = new Vector<String>();
		for (Tuotantopolku tp : this.getTuotantopolut().values()) {
			boolean cnc_tai_cnc_heloitusvaihe_on = false;
			boolean lasien_vastaanottovaihe_on = false;
			for (Tuotantostep ts : tp.getStepit().values()) {
				// cnc-heloitus
				if ("117ACFED7AA7EA0CC22584D5002EF93B".equals(ts
						.getTyopisteid())) {
					cnc_tai_cnc_heloitusvaihe_on = true;
				}
				// cnc
				if ("14B8E51AA6BE9B79C22584E900436784".equals(ts
						.getTyopisteid())) {
					cnc_tai_cnc_heloitusvaihe_on = true;
				}
				// materiaalien vastaanotto, lasit
				if ("14901A6058A5925AC22587360037C43A".equals(ts
						.getTyopisteid())) {
					lasien_vastaanottovaihe_on = true;
				}
			}
			if (cnc_tai_cnc_heloitusvaihe_on && lasien_vastaanottovaihe_on) {
				tarkistettavat_polut.add(tp.getId());
			}
		}
		HashMap<String, String> cnc = new HashMap<String, String>();
		HashMap<String, String> cnc_heloitus = new HashMap<String, String>();
		HashMap<String, Solutyo> cnc_aloitettu_map = new HashMap<String, Solutyo>();
		HashMap<String, Solutyo> lasit_vastaanottamatta_map = new HashMap<String, Solutyo>();
		for (Solutyo st : this.getTyot()) {
			if (st.getOviid().contains("kynnys")) {
				continue;
			}
			if (st.getOviid().contains("karmi")) {
				continue;
			}
			if (tarkistettavat_polut.contains(st.getTuotantopolkuid())) {
				boolean cnc_aloitettu = false;
				boolean lasit_vastaanottamatta = false;
				// cnc-heloitus
				if ("117ACFED7AA7EA0CC22584D5002EF93B".equals(st
						.getTyopisteid())) {
					if (st.getAloitettu() != null || st.getKuitattu() != null) {
						cnc_aloitettu = true;
						cnc_heloitus.put(st.getOviid(), st.getOviid());
					}
				}
				// cnc
				if ("14B8E51AA6BE9B79C22584E900436784".equals(st
						.getTyopisteid())) {
					if (st.getAloitettu() != null || st.getKuitattu() != null) {
						cnc_aloitettu = true;
						cnc.put(st.getOviid(), st.getOviid());
					}
				}
				// materiaalien vastaanotto, lasit
				if ("14901A6058A5925AC22587360037C43A".equals(st
						.getTyopisteid())) {
					if (st.getKuitattu() == null) {
						lasit_vastaanottamatta = true;
					}
				}
				if (cnc_aloitettu) {
					cnc_aloitettu_map.put(st.getOviid(), st);
				}
				if (lasit_vastaanottamatta) {
					lasit_vastaanottamatta_map.put(st.getOviid(), st);
				}
			}
		}

		// Kootaan lista ovista joille lasit voi tilata
		List<Solutyo> tilattava = new Vector<Solutyo>();
		for (String key1 : lasit_vastaanottamatta_map.keySet()) {
			if (cnc_aloitettu_map.containsKey(key1)) {
				Solutyo st = lasit_vastaanottamatta_map.get(key1);
				tilattava.add(st);
			}
		}
		Liite_tilattavat_lasit_EXCEL.tulosta(tilattava, cnc, cnc_heloitus);
	}
}
