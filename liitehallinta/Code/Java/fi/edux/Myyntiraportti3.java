package fi.edux;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import java.util.Vector;

import lotus.domino.Base;
import lotus.domino.Database;
import lotus.domino.Session;
import lotus.domino.View;
import lotus.domino.ViewColumn;
import lotus.domino.ViewEntry;
import lotus.domino.ViewNavigator;
import fi.sentatel.notesorm.Basics;

/**
 * Myyntiraportti3 - myyntiennuste ostojen ennakointiin: paljonko
 * lukkorunkoja, lisavarusteita yms. on myyty millekin toimitusviikolle.
 *
 * Sivu nayttaa erittelytaulukon: rivit = valitun ominaisuuden arvot
 * (esim. kaikki lukkorungot), sarakkeet = toimitusviikot valitusta
 * viikosta eteenpain (myos vuodenvaihteen yli).
 *
 * - Yhtaan dokumenttia ei avata. Tiedot luetaan kolmesta nakymasta
 *   ViewNavigatorilla suoraan sarakearvoista ja yhdistetaan muistissa.
 * - Papu on application-scopessa: tiedot ladataan kerran ja niita
 *   kaytetaan VALIMUISTI_MS ajan kaikille kayttajille.
 * - Ovi, jolla on seka lukkorunko etta lukkorunko2, lasketaan
 *   molempien runkojen riville.
 *
 * faces-config.xml:
 *   <managed-bean>
 *     <managed-bean-name>Myyntiraportti3</managed-bean-name>
 *     <managed-bean-class>fi.edux.Myyntiraportti3</managed-bean-class>
 *     <managed-bean-scope>application</managed-bean-scope>
 *   </managed-bean>
 */
public class Myyntiraportti3 implements Serializable {
	private static final long serialVersionUID = 1L;

	private static final String TIETOKANTA = "Edux/ovihallinta.nsf";
	private static final String NAKYMA_TILAUKSET = "(myyntiraportti_tilaukset)";
	private static final String NAKYMA_OVET = "(myyntiraportti_ovet)";
	private static final String NAKYMA_VARUSTEET = "(myyntiraportti_varusteet)";
	private static final String NAKYMA_VALINNAT = "(kaikkivalinnat)";

	private static final String KAIKKI = "Kaikki";

	/** Kuinka kauan ladattuja tietoja kaytetaan ennen uutta latausta. */
	private static final long VALIMUISTI_MS = 10L * 60L * 1000L;
	/** Jos lataus epaonnistui, yritetaan uudelleen jo taman ajan paasta. */
	private static final long VIRHE_UUSINTA_MS = 30L * 1000L;

	/**
	 * Oven kentat, joiden arvo kaannetaan otsikoksi (kaikkivalinnat).
	 * Kolme taulukkoa ovat samassa jarjestyksessa.
	 */
	private static final String[] ATTR_KENTAT = { "karmisyvyys", "lasitus", "vari", "vari2", "pintahelat", "painike", "ovirakenne" };
	private static final String[] ATTR_LISTAT = { "karmisyvyyslista", "lasituslista", "varilista", "vari2lista", "pintahelalista", "painikelista", "ovirakennelista" };
	private static final String[] ATTR_VALINNAT = { "valittu_karmisyvyys", "valittu_lasitus", "valittu_vari", "valittu_vari2", "valittu_pintahelat", "valittu_painike", "valittu_ovirakenne" };

	private volatile Tiedot tiedot;

	public Myyntiraportti3() {
		super();
	}

	// ------------------------------------------------------------------
	// Sivun kayttamat metodit
	// ------------------------------------------------------------------

	/** Kuluvan ISO-viikon vuosi (vuodenvaihteessa viikon vuosi, ei kalenterivuosi). */
	public String hae_kuluva_vuosi() {
		return Integer.toString(kuluva_vuosi_ja_viikko()[0]);
	}

	/** Pudotusvalikoiden sisallot: listan nimi -> Vector (String). */
	public HashMap getValintalistat() {
		return this.haeTiedot().valintalistat;
	}

	/** Milloin tiedot on viimeksi luettu ovihallinnasta. */
	public String getPaivitetty() {
		Tiedot t = this.haeTiedot();
		return new SimpleDateFormat("dd.MM.yyyy HH:mm").format(new Date(t.ladattu));
	}

	/** Tyhja jos lataus onnistui, muuten virheilmoitus sivulle. */
	public String getVirhe() {
		Tiedot t = this.haeTiedot();
		return t.virhe == null ? "" : t.virhe;
	}

	/** Ladattujen ovirivien maara (tarkistusta varten). */
	public int getOvimaara() {
		return this.haeTiedot().ovet.size();
	}

	/** Pakottaa tietojen uudelleenlatauksen (Paivita tiedot -painike). */
	public synchronized void paivita() {
		this.tiedot = this.lataa();
	}

	/** Kuluva ISO-viikko kaksinumeroisena, esim. "49". */
	public String hae_kuluva_viikko() {
		return kaksi(kuluva_vuosi_ja_viikko()[1]);
	}

	/** Viikot "01".."53" Alkaen viikko -valikkoon. */
	public Vector getViikot() {
		Vector viikot = new Vector();
		for (int v = 1; v <= 53; v++) {
			viikot.add(kaksi(v));
		}
		return viikot;
	}

	/**
	 * Erittely: rivit = valitun ominaisuuden arvot, sarakkeet = toimitusviikot.
	 *
	 * @param valinnat sivun viewScope. Avaimet:
	 *        valittu_erittely (lukkorunko, lisavaruste, painike, pintahelat, lasitus, vari, vari2,
	 *        karmisyvyys, ovirakenne, ovimalli, pariovi, tila, ei),
	 *        valittu_alkuvuosi, valittu_alkuviikko, valittu_viikkomaara, valittu_yksikko (kpl / eur)
	 *        seka rajaukset valittu_lukkorunko, valittu_vari jne.
	 * @return HashMap: "sarakkeet" = Vector (String) viikko-otsikot,
	 *         "rivit" = Vector, alkiot Object[] { String nimi, double[] arvot (viimeisena rivin summa) },
	 *         "summa" = double[] (viimeisena kokonaissumma), "kuluva_sarake" = Integer (-1 jos ei mukana)
	 */
	public HashMap hae_erittely(Map valinnat) {
		Tiedot t = this.haeTiedot();
		int[] nyt = kuluva_vuosi_ja_viikko();

		String erittely = valinta(valinnat, "valittu_erittely", "lukkorunko");
		boolean eurot = "eur".equals(valinta(valinnat, "valittu_yksikko", "kpl"));
		int alkuvuosi = kokonaisluku(valinta(valinnat, "valittu_alkuvuosi", ""), nyt[0]);
		int alkuviikko = kokonaisluku(valinta(valinnat, "valittu_alkuviikko", ""), nyt[1]);
		int viikkomaara = kokonaisluku(valinta(valinnat, "valittu_viikkomaara", ""), 16);
		if (viikkomaara < 1) {
			viikkomaara = 1;
		}
		if (viikkomaara > 106) {
			viikkomaara = 106;
		}
		if (alkuviikko < 1) {
			alkuviikko = 1;
		}
		if (alkuviikko > viikkoja_vuodessa(alkuvuosi)) {
			alkuviikko = viikkoja_vuodessa(alkuvuosi);
		}

		// Sarakkeet: viikot alkuviikosta eteenpain, vuodenvaihteen yli
		Vector sarakkeet = new Vector();
		HashMap sarakeByAvain = new HashMap();
		Vector vuodet = new Vector();
		int kuluva_sarake = -1;
		int vuosi = alkuvuosi;
		int viikko = alkuviikko;
		for (int i = 0; i < viikkomaara; i++) {
			String otsikko = kaksi(viikko);
			if (i == 0 || viikko == 1) {
				otsikko = otsikko + "/" + kaksi(vuosi % 100);
			}
			sarakkeet.add(otsikko);
			sarakeByAvain.put(new Integer(vuosi * 100 + viikko), new Integer(i));
			String vuosi_str = Integer.toString(vuosi);
			if (!vuodet.contains(vuosi_str)) {
				vuodet.add(vuosi_str);
			}
			if (vuosi == nyt[0] && viikko == nyt[1]) {
				kuluva_sarake = i;
			}
			viikko++;
			if (viikko > viikkoja_vuodessa(vuosi)) {
				viikko = 1;
				vuosi++;
			}
		}

		// Rajaukset
		String pariovi = valinta(valinnat, "valittu_pariovi", KAIKKI);
		String lisavaruste = valinta(valinnat, "valittu_lisavaruste", KAIKKI);
		String lukkorunko = valinta(valinnat, "valittu_lukkorunko", KAIKKI);
		String tila = valinta(valinnat, "valittu_tilauksen_tila", KAIKKI);
		String ovimalli = valinta(valinnat, "valittu_ovimalli", KAIKKI);
		String[] attr = new String[ATTR_VALINNAT.length];
		for (int i = 0; i < ATTR_VALINNAT.length; i++) {
			attr[i] = valinta(valinnat, ATTR_VALINNAT[i], KAIKKI);
		}

		// Eriteltava ominaisuus: -1 = jokin erikoistapaus, muuten indeksi ATTR_KENTAT-taulukkoon
		int attr_indeksi = -1;
		for (int i = 0; i < ATTR_KENTAT.length; i++) {
			if (ATTR_KENTAT[i].equals(erittely)) {
				attr_indeksi = i;
			}
		}

		HashMap rivit = new HashMap();
		double[] summa = new double[viikkomaara + 1];

		for (int y = 0; y < vuodet.size(); y++) {
			Vector ovet = (Vector) t.ovetByVuosi.get(vuodet.get(y));
			if (ovet == null) {
				continue;
			}
			int n = ovet.size();
			for (int i = 0; i < n; i++) {
				Ovirivi ovi = (Ovirivi) ovet.get(i);
				Integer sarake = (Integer) sarakeByAvain.get(new Integer(ovi.vuosinro * 100 + ovi.viikkoindeksi));
				if (sarake == null) {
					continue;
				}
				if (!KAIKKI.equals(pariovi) && !pariovi.equals(ovi.pariovi)) {
					continue;
				}
				if (!KAIKKI.equals(tila) && !tila.equals(ovi.tila)) {
					continue;
				}
				if (!KAIKKI.equals(ovimalli) && !ovimalli.equals(ovi.ovimalli)) {
					continue;
				}
				if (!KAIKKI.equals(lukkorunko) && !lukkorunko.equals(ovi.lukkorunko) && !lukkorunko.equals(ovi.lukkorunko2)) {
					continue;
				}
				boolean mukaan = true;
				for (int a = 0; a < attr.length; a++) {
					if (!KAIKKI.equals(attr[a]) && !attr[a].equals(ovi.attr[a])) {
						mukaan = false;
						break;
					}
				}
				if (!mukaan) {
					continue;
				}
				if (!KAIKKI.equals(lisavaruste) && (ovi.varusteet == null || !ovi.varusteet.contains(lisavaruste))) {
					continue;
				}

				double arvo = eurot ? ovi.hinta : ovi.kpl;
				int s = sarake.intValue();
				if (attr_indeksi >= 0) {
					lisaa(rivit, summa, ovi.attr[attr_indeksi], s, arvo);
				} else if ("lukkorunko".equals(erittely)) {
					// rajattuna yhteen runkoon naytetaan vain se rivi
					if (KAIKKI.equals(lukkorunko) || lukkorunko.equals(ovi.lukkorunko)) {
						lisaa(rivit, summa, ovi.lukkorunko, s, arvo);
					}
					if (KAIKKI.equals(lukkorunko) || lukkorunko.equals(ovi.lukkorunko2)) {
						lisaa(rivit, summa, ovi.lukkorunko2, s, arvo);
					}
				} else if ("lisavaruste".equals(erittely)) {
					if (ovi.varusteet != null) {
						for (int v = 0; v < ovi.varusteet.size(); v++) {
							String id = (String) ovi.varusteet.get(v);
							if (KAIKKI.equals(lisavaruste) || lisavaruste.equals(id)) {
								lisaa(rivit, summa, (String) t.varusteotsikot.get(id), s, arvo);
							}
						}
					}
				} else if ("ovimalli".equals(erittely)) {
					lisaa(rivit, summa, ovi.ovimalli, s, arvo);
				} else if ("pariovi".equals(erittely)) {
					lisaa(rivit, summa, ovi.pariovi, s, arvo);
				} else if ("tila".equals(erittely)) {
					lisaa(rivit, summa, ovi.tila, s, arvo);
				} else {
					lisaa(rivit, summa, "Kaikki ovet", s, arvo);
				}
			}
		}

		// Rivit jarjestykseen: suurin summa ensin
		Vector jarjestetyt = new Vector();
		Iterator it = rivit.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry e = (Map.Entry) it.next();
			jarjestetyt.add(new Object[] { e.getKey(), e.getValue() });
		}
		final int viimeinen = viikkomaara;
		Collections.sort(jarjestetyt, new Comparator() {
			public int compare(Object o1, Object o2) {
				Object[] r1 = (Object[]) o1;
				Object[] r2 = (Object[]) o2;
				double s1 = ((double[]) r1[1])[viimeinen];
				double s2 = ((double[]) r2[1])[viimeinen];
				if (s1 != s2) {
					return s1 > s2 ? -1 : 1;
				}
				return ((String) r1[0]).compareTo((String) r2[0]);
			}
		});

		HashMap tulos = new HashMap();
		tulos.put("sarakkeet", sarakkeet);
		tulos.put("rivit", jarjestetyt);
		tulos.put("summa", summa);
		tulos.put("kuluva_sarake", new Integer(kuluva_sarake));
		return tulos;
	}

	/**
	 * Sama kuin hae_erittely, mutta valmiina HTML-taulukkona
	 * (sivulla xp:text escape="false"). Kaikki tietokannasta tulevat tekstit escapoidaan.
	 */
	public String hae_erittely_html(Map valinnat) {
		HashMap tulos = this.hae_erittely(valinnat);
		Vector sarakkeet = (Vector) tulos.get("sarakkeet");
		Vector rivit = (Vector) tulos.get("rivit");
		double[] summa = (double[]) tulos.get("summa");
		int kuluva = ((Integer) tulos.get("kuluva_sarake")).intValue();
		int n = sarakkeet.size();

		NumberFormat nf = NumberFormat.getNumberInstance(Locale.GERMAN);
		DecimalFormat df = (DecimalFormat) nf;
		df.applyPattern("###,###");

		String oikea = "text-align:right;white-space:nowrap;";
		String korostus = "background-color:#fcf8e3;";

		StringBuffer sb = new StringBuffer(4096);
		sb.append("<table class=\"table table-condensed table-striped table-hover\" style=\"width:auto;min-width:60%\">");
		sb.append("<thead><tr><th>").append(html(erittelyn_otsikko(valinta(valinnat, "valittu_erittely", "lukkorunko")))).append("</th>");
		for (int i = 0; i < n; i++) {
			sb.append("<th style=\"").append(oikea).append(i == kuluva ? korostus : "").append("\">");
			sb.append(html((String) sarakkeet.get(i))).append("</th>");
		}
		sb.append("<th style=\"").append(oikea).append("\">Yht.</th></tr></thead><tbody>");

		if (rivit.isEmpty()) {
			sb.append("<tr><td colspan=\"").append(n + 2).append("\">Ei myytyj\u00e4 ovia valituilla ehdoilla t\u00e4lle jaksolle.</td></tr>");
		}
		for (int r = 0; r < rivit.size(); r++) {
			Object[] rivi = (Object[]) rivit.get(r);
			double[] arvot = (double[]) rivi[1];
			sb.append("<tr><td style=\"white-space:nowrap\">").append(html((String) rivi[0])).append("</td>");
			for (int i = 0; i < n; i++) {
				sb.append("<td style=\"").append(oikea).append(i == kuluva ? korostus : "").append("\">");
				if (arvot[i] != 0) {
					sb.append(df.format(arvot[i]));
				}
				sb.append("</td>");
			}
			sb.append("<td style=\"").append(oikea).append("font-weight:bold\">").append(df.format(arvot[n])).append("</td></tr>");
		}
		sb.append("</tbody>");

		if (rivit.size() > 1) {
			sb.append("<tfoot><tr><th>Yhteens\u00e4</th>");
			for (int i = 0; i < n; i++) {
				sb.append("<th style=\"").append(oikea).append(i == kuluva ? korostus : "").append("\">");
				if (summa[i] != 0) {
					sb.append(df.format(summa[i]));
				}
				sb.append("</th>");
			}
			sb.append("<th style=\"").append(oikea).append("\">").append(df.format(summa[n])).append("</th></tr></tfoot>");
		}
		sb.append("</table>");
		return sb.toString();
	}

	// ------------------------------------------------------------------
	// Valimuisti
	// ------------------------------------------------------------------

	private Tiedot haeTiedot() {
		Tiedot t = this.tiedot;
		if (t != null && !vanhentunut(t)) {
			return t;
		}
		synchronized (this) {
			t = this.tiedot;
			if (t == null || vanhentunut(t)) {
				t = this.lataa();
				this.tiedot = t;
			}
			return t;
		}
	}

	private static boolean vanhentunut(Tiedot t) {
		long ika = System.currentTimeMillis() - t.ladattu;
		return ika > (t.virhe != null ? VIRHE_UUSINTA_MS : VALIMUISTI_MS);
	}

	// ------------------------------------------------------------------
	// Tietojen luku ovihallinnasta
	// ------------------------------------------------------------------

	private Tiedot lataa() {
		Tiedot t = new Tiedot();
		long alku = System.currentTimeMillis();
		try {
			Session session = new Basics().getSession();
			Database db = session.getDatabase("", TIETOKANTA);
			if (db == null || !db.isOpen()) {
				throw new Exception("Tietokantaa " + TIETOKANTA + " ei saatu auki");
			}

			HashMap otsikot = this.lue_otsikot(db);
			HashMap tilaukset = this.lue_tilaukset(db, t);
			HashMap ovetByOviid = this.lue_ovet(db, tilaukset, otsikot, t);
			this.lue_varusteet(db, ovetByOviid, otsikot, t);

			System.out.println("Myyntiraportti3: ladattu " + tilaukset.size() + " tilausta, " + t.ovet.size()
					+ " ovirivia, " + (System.currentTimeMillis() - alku) + " ms");
		} catch (Exception e) {
			e.printStackTrace();
			t.virhe = "Myyntiraportin tietojen lataus ep\u00e4onnistui: " + e.toString();
		}
		t.ladattu = System.currentTimeMillis();
		return t;
	}

	/** valintaid -> otsikko, nakyman (kaikkivalinnat) sarakkeista 0 ja 1. */
	private HashMap lue_otsikot(Database db) throws Exception {
		HashMap otsikot = new HashMap();
		View view = null;
		ViewNavigator nav = null;
		try {
			view = db.getView(NAKYMA_VALINNAT);
			if (view == null) {
				throw new Exception("N\u00e4kym\u00e4\u00e4 " + NAKYMA_VALINNAT + " ei l\u00f6ydy");
			}
			nav = avaa(view);
			ViewEntry ve = nav.getFirst();
			while (ve != null) {
				if (ve.isDocument()) {
					Vector arvot = ve.getColumnValues();
					if (arvot.size() > 1) {
						otsikot.put(teksti(arvot, new Integer(0)), teksti(arvot, new Integer(1)));
					}
				}
				ViewEntry seuraava = nav.getNext();
				ve.recycle();
				ve = seuraava;
			}
		} finally {
			kierrata(nav);
			kierrata(view);
		}
		return otsikot;
	}

	/** tilausid -> String[] { toimitusvuosi, toimitusviikko, tila }. */
	private HashMap lue_tilaukset(Database db, Tiedot t) throws Exception {
		HashMap tilaukset = new HashMap();
		TreeSet vuodet = new TreeSet();
		TreeSet viikot = new TreeSet();
		TreeSet tilat = new TreeSet();
		View view = null;
		ViewNavigator nav = null;
		try {
			view = db.getView(NAKYMA_TILAUKSET);
			if (view == null) {
				throw new Exception("N\u00e4kym\u00e4\u00e4 " + NAKYMA_TILAUKSET + " ei l\u00f6ydy");
			}
			HashMap sarakkeet = sarakeindeksit(view);
			Integer s_tilausid = sarake(sarakkeet, "tilausid", NAKYMA_TILAUKSET);
			Integer s_vuosi = sarake(sarakkeet, "toimitusvuosi", NAKYMA_TILAUKSET);
			Integer s_viikko = sarake(sarakkeet, "toimitusviikko", NAKYMA_TILAUKSET);
			Integer s_tila = sarake(sarakkeet, "tila", NAKYMA_TILAUKSET);

			nav = avaa(view);
			ViewEntry ve = nav.getFirst();
			while (ve != null) {
				if (ve.isDocument()) {
					Vector arvot = ve.getColumnValues();
					String tilausid = teksti(arvot, s_tilausid);
					if (tilausid.length() > 0) {
						String vuosi = teksti(arvot, s_vuosi);
						String viikko = teksti(arvot, s_viikko);
						if (viikko.length() < 2) {
							viikko = "0" + viikko;
						}
						String tila = teksti(arvot, s_tila);
						tilaukset.put(tilausid, new String[] { vuosi, viikko, tila });
						if (vuosi.length() > 0) {
							vuodet.add(vuosi);
						}
						viikot.add(viikko);
					}
				}
				ViewEntry seuraava = nav.getNext();
				ve.recycle();
				ve = seuraava;
			}
		} finally {
			kierrata(nav);
			kierrata(view);
		}
		// kuluva vuosi aina mukana, jotta sivun oletusvalinta loytyy listalta
		vuodet.add(Integer.toString(kuluva_vuosi_ja_viikko()[0]));
		t.valintalistat.put("vuosilista", new Vector(vuodet));
		t.valintalistat.put("viikkolista", new Vector(viikot));
		// tilalista taytetaan ovien luvussa (vain tilat, joilla on ovia)
		t.valintalistat.put("tilalista", new Vector(tilat));
		return tilaukset;
	}

	/** Lukee ovet, liittaa tilauksen tiedot ja palauttaa oviid -> Vector (Ovirivi). */
	private HashMap lue_ovet(Database db, HashMap tilaukset, HashMap otsikot, Tiedot t) throws Exception {
		HashMap ovetByOviid = new HashMap();
		HashMap merkkijonot = new HashMap();
		TreeSet pariovet = new TreeSet();
		TreeSet tilat = new TreeSet();
		TreeSet lukkorungot = new TreeSet();
		TreeSet[] attr_arvot = new TreeSet[ATTR_KENTAT.length];
		for (int i = 0; i < attr_arvot.length; i++) {
			attr_arvot[i] = new TreeSet();
		}
		View view = null;
		ViewNavigator nav = null;
		try {
			view = db.getView(NAKYMA_OVET);
			if (view == null) {
				throw new Exception("N\u00e4kym\u00e4\u00e4 " + NAKYMA_OVET + " ei l\u00f6ydy");
			}
			HashMap sarakkeet = sarakeindeksit(view);
			Integer s_tilausid = sarake(sarakkeet, "tilausid", NAKYMA_OVET);
			Integer s_oviid = sarake(sarakkeet, "oviid", NAKYMA_OVET);
			Integer s_hinta = sarake(sarakkeet, "hinta", NAKYMA_OVET);
			Integer s_kpl = sarake(sarakkeet, "kpl", NAKYMA_OVET);
			Integer s_ovimalli = sarake(sarakkeet, "ovimalli", NAKYMA_OVET);
			Integer s_pariovi = sarake(sarakkeet, "pariovi", NAKYMA_OVET);
			Integer s_lukkorunko = sarake(sarakkeet, "lukkorunko", NAKYMA_OVET);
			Integer s_lukkorunko2 = sarake(sarakkeet, "lukkorunko2", NAKYMA_OVET);
			Integer[] s_attr = new Integer[ATTR_KENTAT.length];
			for (int i = 0; i < ATTR_KENTAT.length; i++) {
				s_attr[i] = sarake(sarakkeet, ATTR_KENTAT[i], NAKYMA_OVET);
			}

			nav = avaa(view);
			ViewEntry ve = nav.getFirst();
			while (ve != null) {
				if (ve.isDocument()) {
					Vector arvot = ve.getColumnValues();
					String[] tilaus = (String[]) tilaukset.get(teksti(arvot, s_tilausid));
					if (tilaus != null) {
						Ovirivi ovi = new Ovirivi();
						ovi.vuosi = tilaus[0];
						ovi.vuosinro = kokonaisluku(tilaus[0], 0);
						ovi.viikkoindeksi = viikkoindeksi(tilaus[1]);
						ovi.tila = tilaus[2];
						ovi.hinta = luku(arvot, s_hinta);
						ovi.kpl = luku(arvot, s_kpl);
						ovi.ovimalli = sama(merkkijonot, teksti(arvot, s_ovimalli));
						ovi.pariovi = sama(merkkijonot, teksti(arvot, s_pariovi));
						pariovet.add(ovi.pariovi);
						tilat.add(ovi.tila);

						ovi.lukkorunko = (String) otsikot.get(teksti(arvot, s_lukkorunko));
						if (ovi.lukkorunko != null) {
							lukkorungot.add(ovi.lukkorunko);
						}
						ovi.lukkorunko2 = (String) otsikot.get(teksti(arvot, s_lukkorunko2));
						if (ovi.lukkorunko2 != null) {
							lukkorungot.add(ovi.lukkorunko2);
						}

						ovi.attr = new String[ATTR_KENTAT.length];
						for (int i = 0; i < ATTR_KENTAT.length; i++) {
							String otsikko = (String) otsikot.get(teksti(arvot, s_attr[i]));
							ovi.attr[i] = otsikko;
							if (otsikko != null) {
								attr_arvot[i].add(otsikko);
							}
						}

						t.ovet.add(ovi);
						Vector vuoden_ovet = (Vector) t.ovetByVuosi.get(ovi.vuosi);
						if (vuoden_ovet == null) {
							vuoden_ovet = new Vector();
							t.ovetByVuosi.put(ovi.vuosi, vuoden_ovet);
						}
						vuoden_ovet.add(ovi);

						String oviid = teksti(arvot, s_oviid);
						if (oviid.length() > 0) {
							Vector samat = (Vector) ovetByOviid.get(oviid);
							if (samat == null) {
								samat = new Vector(1);
								ovetByOviid.put(oviid, samat);
							}
							samat.add(ovi);
						}
					}
				}
				ViewEntry seuraava = nav.getNext();
				ve.recycle();
				ve = seuraava;
			}
		} finally {
			kierrata(nav);
			kierrata(view);
		}
		t.valintalistat.put("pariovilista", new Vector(pariovet));
		t.valintalistat.put("tilalista", new Vector(tilat));
		t.valintalistat.put("lukkorunkolista", new Vector(lukkorungot));
		for (int i = 0; i < ATTR_LISTAT.length; i++) {
			t.valintalistat.put(ATTR_LISTAT[i], new Vector(attr_arvot[i]));
		}
		return ovetByOviid;
	}

	/** Liittaa lisavarusteet (valintaid) oville ja muodostaa lisavarustelistan. */
	private void lue_varusteet(Database db, HashMap ovetByOviid, HashMap otsikot, Tiedot t) throws Exception {
		TreeSet lisavarusteet = new TreeSet();
		HashMap merkkijonot = new HashMap();
		View view = null;
		ViewNavigator nav = null;
		try {
			view = db.getView(NAKYMA_VARUSTEET);
			if (view == null) {
				throw new Exception("N\u00e4kym\u00e4\u00e4 " + NAKYMA_VARUSTEET + " ei l\u00f6ydy");
			}
			HashMap sarakkeet = sarakeindeksit(view);
			Integer s_oviid = sarake(sarakkeet, "oviid", NAKYMA_VARUSTEET);
			Integer s_valintaid = sarake(sarakkeet, "valintaid", NAKYMA_VARUSTEET);

			nav = avaa(view);
			ViewEntry ve = nav.getFirst();
			while (ve != null) {
				if (ve.isDocument()) {
					Vector arvot = ve.getColumnValues();
					Vector ovet = (Vector) ovetByOviid.get(teksti(arvot, s_oviid));
					String valintaid = teksti(arvot, s_valintaid);
					if (ovet != null && valintaid.length() > 0) {
						valintaid = sama(merkkijonot, valintaid);
						for (int i = 0; i < ovet.size(); i++) {
							Ovirivi ovi = (Ovirivi) ovet.get(i);
							if (ovi.varusteet == null) {
								ovi.varusteet = new Vector(2);
							}
							if (!ovi.varusteet.contains(valintaid)) {
								ovi.varusteet.add(valintaid);
							}
						}
						String otsikko = (String) otsikot.get(valintaid);
						if (otsikko == null || otsikko.length() == 0) {
							otsikko = valintaid;
						}
						t.varusteotsikot.put(valintaid, otsikko);
						// selectItems: "nakyva teksti|arvo"
						lisavarusteet.add(otsikko + "|" + valintaid);
					}
				}
				ViewEntry seuraava = nav.getNext();
				ve.recycle();
				ve = seuraava;
			}
		} finally {
			kierrata(nav);
			kierrata(view);
		}
		t.valintalistat.put("lisavarustelista", new Vector(lisavarusteet));
	}

	// ------------------------------------------------------------------
	// Apumetodit
	// ------------------------------------------------------------------

	private static ViewNavigator avaa(View view) throws Exception {
		view.refresh();
		view.setAutoUpdate(false);
		ViewNavigator nav = view.createViewNav();
		nav.setBufferMaxEntries(400);
		nav.setEntryOptions(ViewNavigator.VN_ENTRYOPT_NOCOUNTDATA);
		return nav;
	}

	/** Sarakkeen ohjelmallinen nimi (pienella) -> indeksi getColumnValues()-vektoriin. */
	private static HashMap sarakeindeksit(View view) throws Exception {
		HashMap indeksit = new HashMap();
		Vector sarakkeet = view.getColumns();
		for (int i = 0; i < sarakkeet.size(); i++) {
			ViewColumn sarake = (ViewColumn) sarakkeet.get(i);
			String nimi = sarake.getItemName();
			int indeksi = sarake.getColumnValuesIndex();
			// vakioarvoinen sarake ei ole mukana getColumnValues()-vektorissa (-1 / 65535)
			if (nimi != null && indeksi >= 0 && indeksi != 65535) {
				String avain = nimi.trim().toLowerCase();
				if (!indeksit.containsKey(avain)) {
					indeksit.put(avain, new Integer(indeksi));
				}
			}
			sarake.recycle();
		}
		return indeksit;
	}

	private static Integer sarake(HashMap indeksit, String nimi, String nakyma) throws Exception {
		Integer indeksi = (Integer) indeksit.get(nimi);
		if (indeksi == null) {
			throw new Exception("N\u00e4kym\u00e4st\u00e4 " + nakyma + " puuttuu sarake, jonka kentt\u00e4 on \"" + nimi + "\"");
		}
		return indeksi;
	}

	private static String teksti(Vector arvot, Integer indeksi) {
		if (indeksi == null || indeksi.intValue() >= arvot.size()) {
			return "";
		}
		Object o = arvot.get(indeksi.intValue());
		if (o instanceof Vector) {
			Vector v = (Vector) o;
			o = v.isEmpty() ? null : v.get(0);
		}
		if (o == null) {
			return "";
		}
		if (o instanceof Number) {
			double d = ((Number) o).doubleValue();
			if (d == Math.floor(d) && Math.abs(d) < 1.0e15) {
				return Long.toString((long) d);
			}
		}
		return o.toString().trim();
	}

	private static double luku(Vector arvot, Integer indeksi) {
		if (indeksi == null || indeksi.intValue() >= arvot.size()) {
			return 0;
		}
		Object o = arvot.get(indeksi.intValue());
		if (o instanceof Vector) {
			Vector v = (Vector) o;
			o = v.isEmpty() ? null : v.get(0);
		}
		if (o instanceof Number) {
			return ((Number) o).doubleValue();
		}
		if (o != null) {
			String s = o.toString().trim().replace(',', '.');
			if (s.length() > 0) {
				try {
					return Double.parseDouble(s);
				} catch (NumberFormatException e) {
					return 0;
				}
			}
		}
		return 0;
	}

	private static int viikkoindeksi(String viikko) {
		try {
			int v = Integer.parseInt(viikko.trim());
			if (v >= 1 && v <= 53) {
				return v;
			}
		} catch (NumberFormatException e) {
			// viikko puuttuu tai ei ole numero
		}
		return 0;
	}

	/** Palauttaa saman String-olion samalle arvolle (saastaa muistia). */
	private static String sama(HashMap merkkijonot, String s) {
		String vanha = (String) merkkijonot.get(s);
		if (vanha != null) {
			return vanha;
		}
		merkkijonot.put(s, s);
		return s;
	}

	private static String valinta(Map valinnat, String avain, String oletus) {
		Object o = valinnat == null ? null : valinnat.get(avain);
		if (o == null) {
			return oletus;
		}
		String s = o.toString();
		return s.length() == 0 ? oletus : s;
	}

	private static int kokonaisluku(String s, int oletus) {
		try {
			return Integer.parseInt(s.trim());
		} catch (NumberFormatException e) {
			return oletus;
		}
	}

	private static String kaksi(int luku) {
		return luku < 10 ? "0" + luku : Integer.toString(luku);
	}

	/** Lisaa arvon rivin sarakkeeseen, rivin summaan ja sarakesummiin. Tyhja nimi ohitetaan. */
	private static void lisaa(HashMap rivit, double[] summa, String nimi, int sarake, double arvo) {
		if (nimi == null || nimi.length() == 0) {
			return;
		}
		double[] arvot = (double[]) rivit.get(nimi);
		if (arvot == null) {
			arvot = new double[summa.length];
			rivit.put(nimi, arvot);
		}
		int viimeinen = summa.length - 1;
		arvot[sarake] += arvo;
		arvot[viimeinen] += arvo;
		summa[sarake] += arvo;
		summa[viimeinen] += arvo;
	}

	/** Kalenteri ISO-viikkosaannoilla (maanantai, vahintaan 4 paivaa) JVM:n locale-datasta riippumatta. */
	private static Calendar iso_kalenteri() {
		Calendar c = Calendar.getInstance(Locale.GERMAN);
		c.setFirstDayOfWeek(Calendar.MONDAY);
		c.setMinimalDaysInFirstWeek(4);
		return c;
	}

	/** ISO-viikkojen maara vuodessa (52 tai 53): 28.12. on aina vuoden viimeisella viikolla. */
	private static int viikkoja_vuodessa(int vuosi) {
		Calendar c = iso_kalenteri();
		c.clear();
		c.set(vuosi, Calendar.DECEMBER, 28);
		return c.get(Calendar.WEEK_OF_YEAR);
	}

	/** { viikkovuosi, ISO-viikko } talle paivalle. */
	private static int[] kuluva_vuosi_ja_viikko() {
		Calendar c = iso_kalenteri();
		int viikko = c.get(Calendar.WEEK_OF_YEAR);
		int vuosi = c.get(Calendar.YEAR);
		int kk = c.get(Calendar.MONTH);
		if (kk == Calendar.JANUARY && viikko >= 52) {
			vuosi--;
		}
		if (kk == Calendar.DECEMBER && viikko == 1) {
			vuosi++;
		}
		return new int[] { vuosi, viikko };
	}

	private static String erittelyn_otsikko(String erittely) {
		String[][] otsikot = { { "lukkorunko", "Lukkorunko" }, { "lisavaruste", "Lis\u00e4varuste" }, { "painike", "Painike" },
				{ "pintahelat", "Pintahelat" }, { "lasitus", "Lasitus" }, { "vari", "Ulkov\u00e4ri" }, { "vari2", "Sis\u00e4v\u00e4ri" },
				{ "karmisyvyys", "Karmisyvyys" }, { "ovirakenne", "Ovirakenne" }, { "ovimalli", "Ovimalli" },
				{ "pariovi", "Pariovitieto" }, { "tila", "Tilauksen tila" } };
		for (int i = 0; i < otsikot.length; i++) {
			if (otsikot[i][0].equals(erittely)) {
				return otsikot[i][1];
			}
		}
		return "";
	}

	private static String html(String s) {
		if (s == null) {
			return "";
		}
		StringBuffer sb = new StringBuffer(s.length() + 16);
		for (int i = 0; i < s.length(); i++) {
			char c = s.charAt(i);
			if (c == '&') {
				sb.append("&amp;");
			} else if (c == '<') {
				sb.append("&lt;");
			} else if (c == '>') {
				sb.append("&gt;");
			} else if (c == '"') {
				sb.append("&quot;");
			} else {
				sb.append(c);
			}
		}
		return sb.toString();
	}

	private static void kierrata(Base olio) {
		if (olio != null) {
			try {
				olio.recycle();
			} catch (Exception e) {
				// ei valia
			}
		}
	}

	// ------------------------------------------------------------------
	// Tietorakenteet (vain Stringeja ja lukuja, ei Domino-olioita)
	// ------------------------------------------------------------------

	private static class Tiedot implements Serializable {
		private static final long serialVersionUID = 1L;
		Vector ovet = new Vector();
		HashMap ovetByVuosi = new HashMap();
		HashMap valintalistat = new HashMap();
		/** lisavarusteen valintaid -> otsikko */
		HashMap varusteotsikot = new HashMap();
		long ladattu;
		String virhe;

		Tiedot() {
			String[] nimet = { "pariovilista", "vuosilista", "viikkolista", "lukkorunkolista", "tilalista", "lisavarustelista" };
			for (int i = 0; i < nimet.length; i++) {
				valintalistat.put(nimet[i], new Vector());
			}
			for (int i = 0; i < ATTR_LISTAT.length; i++) {
				valintalistat.put(ATTR_LISTAT[i], new Vector());
			}
		}
	}

	private static class Ovirivi implements Serializable {
		private static final long serialVersionUID = 1L;
		String vuosi;
		int vuosinro;
		int viikkoindeksi;
		String tila;
		String ovimalli;
		String pariovi;
		String lukkorunko;
		String lukkorunko2;
		String[] attr;
		Vector varusteet;
		double hinta;
		double kpl;
	}
}