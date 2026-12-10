package fi.edux;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Vector;

import javax.faces.context.FacesContext;

import lotus.domino.Database;
import lotus.domino.DateTime;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.Item;
import lotus.domino.Session;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;

/**
 * Kysy tuotannolta: tuotannon tilannekuva hakufunktioita varten. VAIN LUKU.
 *
 * Kokoaa samat tiedot kuin Paivakuormitus- ja Kuormitus-sivut (aktiiviset
 * tilaukset drivekohteet2-nakymasta, niiden ovet, tilaussarjat ja lavoitukset),
 * mutta ei kayta Tilauskanta-luokkaa, koska sen konstruktori tallentaa
 * tilaussarjadokumentteja. Tama luokka ei tallenna mitaan.
 *
 * Tiedot luetaan kayttajan omilla oikeuksilla ja pidetaan muistissa
 * 5 minuuttia kayttajakohtaisesti.
 */
public class KysyData {

	public static final String TUOTANTO = "edux/tuotanto.nsf";
	public static final String OVIHALLINTA = "edux/ovihallinta.nsf";
	public static final String TUOTANNON_OHJAUS = "tuotannon_ohjaus.nsf";

	private static final long VALIMUISTI_MS = 5 * 60 * 1000;
	private static final Map<String, KysyData> valimuisti = new HashMap<String, KysyData>();

	public static final String[] PAIVAT = { "ma", "ti", "ke", "to", "pe" };

	public final long luotu = System.currentTimeMillis();
	public final LinkedHashMap<String, Sarja> sarjat = new LinkedHashMap<String, Sarja>();
	public final LinkedHashMap<String, Tilaus> tilaukset = new LinkedHashMap<String, Tilaus>();

	public static class Ovi {
		public String oviid = "";
		public String tilausid = "";
		public String sarjaid = "";
		public int nro;
		public double kpl;
		public double lavoitettu;
		public String rakenne = "";
	}

	public static class Tilaus {
		public String id = "";
		public String numero = "";
		public String tila = "";
		public String merkki = "";
		public String asiakasid = "";
		public int toimitusviikko;
		public int toimitusvuosi;
		public String luvattuviikko = "";
		public String luvattu_pvm = ""; // yyyy-MM-dd tai tyhja
		public String luvattu_klo = "";
		public boolean sakko;
		public String sakko_pvm = "";
		public final List<Ovi> ovet = new ArrayList<Ovi>();
	}

	public static class Sarja {
		public String id = "";
		public String nimi = "";
		public String lukittu_viikko = "";
		public String lukittu_vuosi = "";
		public String paiva = "";
		public boolean kiireellinen;
		public String kokoonpanotyopiste = "";
		public int viikko; // tuotantoviikko: lukittu tai paatelty tilauksista
		public int vuosi;
		public final List<Ovi> ovet = new ArrayList<Ovi>();
		public final LinkedHashSet<String> tilausidt = new LinkedHashSet<String>();

		public double kpl() {
			double s = 0;
			for (Ovi o : ovet) s += o.kpl;
			return s;
		}

		public double lavoitettu() {
			double s = 0;
			for (Ovi o : ovet) s += Math.min(o.kpl, o.lavoitettu);
			return s;
		}

		public boolean valmis() {
			return kpl() > 0 && lavoitettu() >= kpl();
		}

		/** Paiva, jolla sarja tehdaan; tyhja paiva naytetaan keskiviikkona kuten Paivakuormitus-sivulla. */
		public String tuotantopaiva() {
			return paiva == null || paiva.length() == 0 ? "ke" : paiva;
		}
	}

	/** Palauttaa tilannekuvan valimuistista tai lukee sen uudelleen. */
	public static KysyData hae() throws Exception {
		Session s = istunto();
		String kayttaja = s.getEffectiveUserName();
		synchronized (valimuisti) {
			KysyData d = valimuisti.get(kayttaja);
			if (d != null && System.currentTimeMillis() - d.luotu < VALIMUISTI_MS) {
				return d;
			}
		}
		KysyData uusi = new KysyData();
		uusi.lue(s);
		synchronized (valimuisti) {
			valimuisti.put(kayttaja, uusi);
		}
		return uusi;
	}

	public static Session istunto() {
		FacesContext ctx = FacesContext.getCurrentInstance();
		return (Session) ctx.getApplication().getVariableResolver().resolveVariable(ctx, "session");
	}

	// ------------------------------------------------------------------
	// Lukeminen
	// ------------------------------------------------------------------

	private void lue(Session s) throws Exception {
		long alku = System.currentTimeMillis();
		lue_sarjat(s);
		lue_tilaukset(s);
		paattele_viikot();
		System.out.println("KysyData: " + sarjat.size() + " sarjaa, " + tilaukset.size() + " tilausta, "
				+ (System.currentTimeMillis() - alku) + " ms");
	}

	private void lue_sarjat(Session s) throws Exception {
		Database db = s.getDatabase("", TUOTANNON_OHJAUS);
		View v = db.getView("TilaussarjatByTilaussarjaID");
		v.setAutoUpdate(false);
		ViewEntryCollection vec = v.getAllEntries();
		ViewEntry ve = vec.getFirstEntry();
		while (ve != null) {
			if (ve.isDocument()) {
				Document doc = ve.getDocument();
				Sarja sa = new Sarja();
				sa.id = doc.getItemValueString("tilaussarjaid");
				sa.nimi = doc.getItemValueString("nimi");
				sa.lukittu_viikko = doc.getItemValueString("lukittu_tuotantoviikko").trim();
				sa.lukittu_vuosi = doc.getItemValueString("lukittu_tuotantovuosi").trim();
				sa.paiva = doc.getItemValueString("toivottu_tuotantopaiva").trim();
				sa.kiireellinen = doc.getItemValueString("kiireellinen").trim().length() > 0
						&& !"0".equals(doc.getItemValueString("kiireellinen").trim());
				sa.kokoonpanotyopiste = doc.getItemValueString("kokoonpanotyopiste");
				if (sa.id.length() > 0) sarjat.put(sa.id, sa);
				doc.recycle();
			}
			ViewEntry seuraava = vec.getNextEntry(ve);
			ve.recycle();
			ve = seuraava;
		}
		vec.recycle();
		v.recycle();
	}

	private void lue_tilaukset(Session s) throws Exception {
		Database ovihallinta = s.getDatabase("", OVIHALLINTA);
		Database tuotanto = s.getDatabase("", TUOTANTO);
		View aktiiviset = ovihallinta.getView("drivekohteet2");
		View ovihaku = ovihallinta.getView("(ovetbyTilausID)");
		View lavahaku = tuotanto.getView("lavasijoitusbyoviid");
		aktiiviset.setAutoUpdate(false);
		ovihaku.setAutoUpdate(false);
		lavahaku.setAutoUpdate(false);

		ViewEntryCollection vec = aktiiviset.getAllEntries();
		ViewEntry ve = vec.getFirstEntry();
		while (ve != null) {
			if (ve.isDocument()) {
				Document doc = ve.getDocument();
				Tilaus t = lue_tilaus(doc);
				if (t.id.length() > 0 && t.toimitusviikko > 0 && !tilaukset.containsKey(t.id)) {
					tilaukset.put(t.id, t);
					lue_ovet(t, ovihaku, lavahaku);
				}
				doc.recycle();
			}
			ViewEntry seuraava = vec.getNextEntry(ve);
			ve.recycle();
			ve = seuraava;
		}
		vec.recycle();
	}

	/** Lukee tilausdokumentin kentat (ovihallinta). */
	public static Tilaus lue_tilaus(Document doc) throws Exception {
		Tilaus t = new Tilaus();
		t.id = doc.getItemValueString("tilausid");
		t.numero = tilausnumero(doc);
		t.tila = doc.getItemValueString("tila");
		if (!"kuormitustyokalu".equals(doc.getItemValueString("tuotantoonsiirtotapa"))
				&& "Tuotannossa".equals(t.tila)) {
			// Kuormitus-sivun tapa: vanhalla tavalla tuotantoon siirretyt naytetaan tilausvahvistuksina
			t.tila = "Tilausvahvistus";
		}
		t.merkki = doc.getItemValueString("merkki");
		t.asiakasid = doc.getItemValueString("AsiakasID");
		t.toimitusviikko = kokonaisluku(doc.getItemValueString("toimitusviikko"));
		t.toimitusvuosi = kokonaisluku(doc.getItemValueString("toimitusvuosi"));
		t.luvattuviikko = doc.getItemValueString("luvattuviikko");
		t.luvattu_pvm = iso_pvm(doc.getItemValueString("LuvattuPvmTeksti"));
		t.luvattu_klo = doc.getItemValueString("LuvattuKlo");
		t.sakko = "Kyllä".equals(doc.getItemValueString("Sakkokohde"));
		t.sakko_pvm = iso_pvm(doc.getItemValueString("SakkoPvmTeksti"));
		return t;
	}

	private void lue_ovet(Tilaus t, View ovihaku, View lavahaku) throws Exception {
		DocumentCollection dc = ovihaku.getAllDocumentsByKey(t.id, true);
		Document doc = dc.getFirstDocument();
		while (doc != null) {
			Ovi o = lue_ovi(doc, t.id);
			if (o != null) {
				if ("Toimitettu".equals(t.tila) || "Valmis".equals(t.tila)) {
					o.lavoitettu = o.kpl;
				} else if (o.oviid.length() > 0) {
					DocumentCollection lavat = lavahaku.getAllDocumentsByKey(o.oviid, true);
					o.lavoitettu = lavat.getCount();
					lavat.recycle();
				}
				t.ovet.add(o);
				Sarja sa = sarjat.get(o.sarjaid);
				if (sa != null) {
					sa.ovet.add(o);
					sa.tilausidt.add(t.id);
				}
			}
			Document seuraava = dc.getNextDocument(doc);
			doc.recycle();
			doc = seuraava;
		}
		dc.recycle();
	}

	/** Ovi ovihallinnasta; null varuste- ja varastotilauksille, joita ei kuormiteta. */
	public static Ovi lue_ovi(Document doc, String tilausid) throws Exception {
		if ("varustetilaus".equals(doc.getItemValueString("varustetilaus"))
				|| "varastotilaus".equals(doc.getItemValueString("varastotilaus"))) {
			return null;
		}
		Ovi o = new Ovi();
		o.oviid = doc.getItemValueString("oviid");
		o.tilausid = tilausid;
		o.sarjaid = doc.getItemValueString("tilaussarjaid");
		o.nro = doc.getItemValueInteger("nro");
		o.kpl = doc.getItemValueDouble("kpl");
		o.rakenne = rakenne(doc.getItemValueString("oviluokka"), doc.getItemValueString("ovityyppi"));
		return o;
	}

	/** Sama ryhmittely kuin Tilauskanta.ovet_rakenteittain ja Paivakuormitus. */
	public static String rakenne(String oviluokka, String ovityyppi) {
		String luokka = oviluokka == null ? "" : oviluokka;
		String tyyppi = ovityyppi == null ? "" : ovityyppi;
		if ("Viennin ovet".equals(luokka)) return "HDF- Norja";
		if ("Alumiinipintaiset".equals(tyyppi)) return "POA";
		if ("Paneeliovi".equals(luokka)) return "Paneeli";
		if ("Ulko-ovi".equals(luokka) || "hdf-pintaiset".equals(tyyppi.toLowerCase())
				|| "Kerrostaso-ovet".equals(tyyppi) || "Väliovet".equals(tyyppi) || "Heti-ovet".equals(tyyppi)) {
			return "HDF";
		}
		return "Muut";
	}

	/**
	 * Tuotantoviikko: lukittu viikko, muuten aikaisin tilauksille luvattu viikko,
	 * muuten aikaisin toimitusviikko (kuten Tilauskanta).
	 */
	private void paattele_viikot() {
		for (Sarja sa : sarjat.values()) {
			int vk = kokonaisluku(sa.lukittu_viikko);
			int v = kokonaisluku(sa.lukittu_vuosi);
			if (vk > 0 && v > 0) {
				sa.viikko = vk;
				sa.vuosi = v;
				continue;
			}
			int[] aikaisin = null;
			for (String tid : sa.tilausidt) {
				Tilaus t = tilaukset.get(tid);
				int[] l = luvattu_viikko_ja_vuosi(t.luvattuviikko);
				if (l != null && (aikaisin == null || vertaa(l, aikaisin) < 0)) aikaisin = l;
			}
			if (aikaisin == null) {
				for (String tid : sa.tilausidt) {
					Tilaus t = tilaukset.get(tid);
					int[] l = new int[] { t.toimitusviikko, t.toimitusvuosi };
					if (t.toimitusviikko > 0 && t.toimitusvuosi > 0
							&& (aikaisin == null || vertaa(l, aikaisin) < 0)) aikaisin = l;
				}
			}
			if (aikaisin != null) {
				sa.viikko = aikaisin[0];
				sa.vuosi = aikaisin[1];
			}
		}
	}

	// ------------------------------------------------------------------
	// Haku- ja aputoiminnot
	// ------------------------------------------------------------------

	/** Sarjat, joilla on ovia aktiivisissa tilauksissa, nimen mukaan haettuna. */
	public List<Sarja> etsi_sarjat(String haku) {
		List<Sarja> osumat = new ArrayList<Sarja>();
		String h = haku == null ? "" : haku.trim().toLowerCase();
		for (Sarja sa : sarjat.values()) {
			if (h.length() > 0 && (sa.id.equalsIgnoreCase(h))) {
				osumat.clear();
				osumat.add(sa);
				return osumat;
			}
			if (h.length() > 0 && sa.nimi.toLowerCase().contains(h)) osumat.add(sa);
		}
		return osumat;
	}

	public static Calendar kalenteri() {
		Calendar c = Calendar.getInstance(new Locale("fi", "FI"));
		c.setFirstDayOfWeek(Calendar.MONDAY);
		c.setMinimalDaysInFirstWeek(4);
		return c;
	}

	/** {viikko, vuosi} tanaan (ISO-viikko). */
	public static int[] tama_viikko() {
		Calendar c = kalenteri();
		int vk = c.get(Calendar.WEEK_OF_YEAR);
		int v = c.get(Calendar.YEAR);
		if (vk == 1 && c.get(Calendar.MONTH) == Calendar.DECEMBER) v++;
		if (vk >= 52 && c.get(Calendar.MONTH) == Calendar.JANUARY) v--;
		return new int[] { vk, v };
	}

	/** Viikon paivan paivamaara yyyy-MM-dd; paiva = ma..pe. */
	public static String paivamaara(int viikko, int vuosi, String paiva) {
		Calendar c = kalenteri();
		c.clear();
		c.set(Calendar.YEAR, vuosi);
		c.set(Calendar.WEEK_OF_YEAR, viikko);
		c.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
		int i = 0;
		for (int k = 0; k < PAIVAT.length; k++) if (PAIVAT[k].equals(paiva)) i = k;
		c.add(Calendar.DATE, i);
		return new SimpleDateFormat("yyyy-MM-dd").format(c.getTime());
	}

	public static String tanaan() {
		return new SimpleDateFormat("yyyy-MM-dd").format(new Date());
	}

	public static int vertaa(int[] a, int[] b) {
		if (a[1] != b[1]) return a[1] < b[1] ? -1 : 1;
		if (a[0] != b[0]) return a[0] < b[0] ? -1 : 1;
		return 0;
	}

	/** "... viikko 50" -> {50, vuosi}; vuosi valitaan kuten Tilauskannassa (20 vk taaksepain, 50 eteenpain). */
	public static int[] luvattu_viikko_ja_vuosi(String teksti) {
		if (teksti == null) return null;
		String t = teksti.toLowerCase();
		int i = t.indexOf("viikko");
		if (i < 0) return null;
		int vk = kokonaisluku(t.substring(i + 6).trim().replaceAll("[^0-9].*$", ""));
		if (vk <= 0 || vk > 53) return null;
		Calendar c = kalenteri();
		c.add(Calendar.DATE, -7 * 20);
		for (int k = 0; k < 70; k++) {
			c.add(Calendar.DATE, 7);
			if (c.get(Calendar.WEEK_OF_YEAR) == vk) {
				int v = c.get(Calendar.YEAR);
				if (vk == 1 && c.get(Calendar.MONTH) == Calendar.DECEMBER) v++;
				if (vk >= 52 && c.get(Calendar.MONTH) == Calendar.JANUARY) v--;
				return new int[] { vk, v };
			}
		}
		return null;
	}

	public static int kokonaisluku(String s) {
		try {
			return Integer.parseInt(s == null ? "" : s.trim());
		} catch (Exception e) {
			return 0;
		}
	}

	/** yyyy-MM-dd tai d.M.yyyy -> yyyy-MM-dd; muuten tyhja. */
	public static String iso_pvm(String s) {
		if (s == null || s.trim().length() == 0) return "";
		String[] muodot = { "yyyy-MM-dd", "d.M.yyyy" };
		for (String m : muodot) {
			try {
				SimpleDateFormat f = new SimpleDateFormat(m);
				f.setLenient(false);
				Date d = f.parse(s.trim());
				Calendar c = Calendar.getInstance();
				c.setTime(d);
				if (c.get(Calendar.YEAR) >= 2000 && c.get(Calendar.YEAR) <= 2100) {
					return new SimpleDateFormat("yyyy-MM-dd").format(d);
				}
			} catch (Exception e) {
				// seuraava muoto
			}
		}
		return "";
	}

	public static String tilausnumero(Document doc) throws Exception {
		String vienti = doc.getItemValueString("Tilausnumero_vienti");
		if (vienti != null && vienti.length() > 0) return vienti;
		String nro = doc.getItemValueString("Tilausnumero");
		if (nro == null || nro.length() == 0) {
			double d = doc.getItemValueDouble("Tilausnumero");
			nro = d > 0 ? Long.toString(Math.round(d)) : "";
		}
		return nro;
	}

	/** Kentan paivamaara yyyy-MM-dd tai tyhja. */
	public static String kentan_pvm(Document doc, String kentta) {
		try {
			if (!doc.hasItem(kentta)) return "";
			Item item = doc.getFirstItem(kentta);
			DateTime dt = item.getDateTimeValue();
			if (dt == null) return "";
			return new SimpleDateFormat("yyyy-MM-dd").format(dt.toJavaDate());
		} catch (Exception e) {
			return "";
		}
	}

	/** Monikenttaarvot merkkijonoina. */
	public static List<String> arvot(Document doc, String kentta) throws Exception {
		List<String> lista = new ArrayList<String>();
		Vector<?> v = doc.getItemValue(kentta);
		if (v != null) for (Object o : v) if (o != null) lista.add(o.toString());
		return lista;
	}
}
