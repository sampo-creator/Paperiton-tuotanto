package fi.edux;

import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
 * Ovihaku: kaikki tieto yhdestä ovesta, tilauksesta tai sarjasta yhdellä sivulla. VAIN LUKU.
 *
 * Haku (Ovihaku.xsp?haku=...): tilausnumero, tilausnumero/rivi, oven viivakoodi,
 * sarjan nimi tai oviid / tilausid / tilaussarjaid.
 *
 * Lähteet:
 *  - ovihallinta: ovi (ovetbyOviID), tilaus, asiakas, varusteet, valintojen nimet
 *  - tuotannon_ohjaus.nsf: tilaussarja (tuotantoviikko, päivä)
 *  - edux/tuotanto.nsf: Tyo-dokumentit (vaiheiden kuittaukset, aloitukset, suunnitellut
 *    päivät = Vahvistukset), lavasijoitukset ja lavat, reklamaatiot
 *  - liitehallinta (Asetus "liitehallinta_polku", oletus Edux_liitehallinta.nsf):
 *    tilausmerkinnät (tilattu-merkit), karmilistan ja tabletin työlapun kuittaukset
 *
 * Kaikki luetaan käyttäjän omilla oikeuksilla, mitään ei tallenneta.
 */
public class Ovihaku {

	public static final String LIITEHALLINTA_OLETUS = "Edux_liitehallinta.nsf";
	private static final int MAX_LISTA = 300;
	private static final long STEPIT_MS = 10 * 60 * 1000;

	/** Kentät, joita ei näytetä "Kaikki tiedot" -listoissa (pienillä kirjaimilla). */
	private static final java.util.Set<String> PIILOTETUT = new java.util.HashSet<String>(java.util.Arrays.asList(
			"form", "fivaldiresponse", "testi", "toimitusviikko2", "toimitusvuosi2"));
	private static final Pattern HEX32 = Pattern.compile("^[0-9A-Fa-f]{32}$");
	private static final Pattern TILAUS_RIVI = Pattern.compile("^(.+?)\\s*[/\\-]\\s*(\\d{1,4})$");

	// tuotantostepit muistissa kaikille käyttäjille
	private static Map<String, Steppi> stepit_muisti;
	private static long stepit_luettu;

	/** Tuotantopolun vaihe. */
	static class Steppi {
		String id = "";
		String nimi = "";
		double jarjestys;
		String polkuid = "";
	}

	/** Yhden Tyo-dokumentin (ovi, karmi tai kynnys) vaiheet. */
	static class Tyo {
		String avain = ""; // OviID-kentän arvo
		String osa = "Ovi";
		double kpl;
		String polkuid = "";
		Date deadline;
		String kommentit = "";
		final List<Vaihe> vaiheet = new ArrayList<Vaihe>();
		final List<String> osittaiset = new ArrayList<String>();
	}

	static class Vaihe {
		String nimi = "";
		double jarjestys;
		Date suunniteltu;
		Date kuitattu;
		String kuittaaja = "";
		String kone = "";
		Date aloitettu;
		/** Ei kuitattu, mutta joku myöhempi vaihe on kuitattu: ei lasketa avoimeksi eikä myöhästyneeksi. */
		boolean ohitettu;
	}

	/** Oven yhteenveto tilaus- ja sarjalistoihin. */
	static class Tila {
		boolean valmis;
		boolean myohassa;
		String viimeisin = "";
		Date viimeisin_aika;
		Date arvio;
		String arvio_teksti = "";
		String seuraava = "";
	}

	// ------------------------------------------------------------------
	// Sivulta kutsuttava
	// ------------------------------------------------------------------

	public static String html(String haku) {
		if (haku == null || haku.trim().length() == 0) {
			return "<p class=\"oh-ohje\">Kirjoita tilausnumero (esim. 12345), tilausnumero ja rivi (12345/3), "
					+ "oven viivakoodi tai sarjan nimi ja paina Hae.</p>";
		}
		Ovihaku h = new Ovihaku();
		try {
			return h.hae(haku.trim());
		} catch (Throwable e) {
			e.printStackTrace();
			return "<p class=\"oh-virhe\">Haku epäonnistui: " + esc(String.valueOf(e)) + "</p>";
		}
	}

	// ------------------------------------------------------------------
	// Tietokannat
	// ------------------------------------------------------------------

	private Session s;
	private Database ovihallinta, tuotanto, ohjaus, liite;
	private boolean liite_haettu;
	private String liite_polku = "";
	private final Map<String, View> nakymat = new HashMap<String, View>();
	private final Map<String, String> valintanimet = new HashMap<String, String>();
	private final Map<String, String> sarjanimet = new HashMap<String, String>();

	private Database ovihallinta() throws Exception {
		if (ovihallinta == null) ovihallinta = s.getDatabase("", KysyData.OVIHALLINTA);
		return ovihallinta;
	}

	private Database tuotanto() throws Exception {
		if (tuotanto == null) tuotanto = s.getDatabase("", KysyData.TUOTANTO);
		return tuotanto;
	}

	private Database ohjaus() throws Exception {
		if (ohjaus == null) ohjaus = s.getDatabase("", KysyData.TUOTANNON_OHJAUS);
		return ohjaus;
	}

	/** Liitehallinta tai null, jos ei aukea. */
	private Database liite() {
		if (liite_haettu) return liite;
		liite_haettu = true;
		try {
			String p = null;
			try {
				p = Asetukset.hae_valinnainen("liitehallinta_polku");
			} catch (Throwable e) {
				p = null;
			}
			liite_polku = p == null || p.trim().length() == 0 ? LIITEHALLINTA_OLETUS : p.trim();
			Database db = s.getDatabase("", liite_polku);
			if (db != null && !db.isOpen()) db.open();
			if (db != null && db.isOpen()) liite = db;
		} catch (Throwable e) {
			liite = null;
		}
		return liite;
	}

	private View nakyma(Database db, String nimi) throws Exception {
		String avain = db.getFilePath() + "!" + nimi;
		View v = nakymat.get(avain);
		if (v == null) {
			v = db.getView(nimi);
			if (v == null) throw new Exception("Näkymää " + nimi + " ei löydy kannasta " + db.getFilePath());
			v.setAutoUpdate(false);
			nakymat.put(avain, v);
		}
		return v;
	}

	private Document dokumentti(Database db, String nakyma, Object avain) {
		try {
			return nakyma(db, nakyma).getDocumentByKey(avain, true);
		} catch (Throwable e) {
			return null;
		}
	}

	private List<Document> dokumentit(Database db, String nakyma, Object avain) {
		List<Document> l = new ArrayList<Document>();
		try {
			DocumentCollection dc = nakyma(db, nakyma).getAllDocumentsByKey(avain, true);
			Document d = dc.getFirstDocument();
			while (d != null) {
				l.add(d);
				d = dc.getNextDocument(d);
			}
		} catch (Throwable e) {
			// näkymää ei ole tai ei oikeuksia
		}
		return l;
	}

	// ------------------------------------------------------------------
	// Haku
	// ------------------------------------------------------------------

	private String hae(String h) throws Exception {
		s = KysyData.istunto();

		if (HEX32.matcher(h).matches()) {
			String id = h.toUpperCase();
			Document d = dokumentti(ovihallinta(), "(ovetbyOviID)", id);
			if (d != null) return ovi_sivu(d);
			d = dokumentti(ovihallinta(), "(tilauksetbyTilausID)", id);
			if (d != null) return tilaus_sivu(d);
			d = dokumentti(ohjaus(), "TilaussarjatByTilaussarjaID", id);
			if (d != null) return sarja_sivu(d);
		}

		Matcher m = TILAUS_RIVI.matcher(h);
		if (m.matches()) {
			Document td = tilaus_numerolla(m.group(1).trim());
			if (td != null) {
				int nro = KysyData.kokonaisluku(m.group(2));
				String tilausid = td.getItemValueString("tilausid");
				for (Document od : dokumentit(ovihallinta(), "(ovetbyTilausID)", tilausid)) {
					if (od.getItemValueInteger("nro") == nro) return ovi_sivu(od);
				}
				return "<p class=\"oh-virhe\">Tilauksella " + esc(m.group(1)) + " ei ole riviä " + nro + ".</p>"
						+ tilaus_sivu(td);
			}
		}

		Document td = tilaus_numerolla(h);
		if (td != null) return tilaus_sivu(td);

		Document od = dokumentti(ovihallinta(), "(ovetbyViivakoodi)", h);
		if (od != null) return ovi_sivu(od);

		Document sd = dokumentti(ohjaus(), "TilaussarjatByNimi", h);
		if (sd != null) return sarja_sivu(sd);

		// sarjat, joiden nimi alkaa hakusanalla
		List<String[]> sarjat = new ArrayList<String[]>();
		try {
			ViewEntryCollection vec = nakyma(ohjaus(), "TilaussarjatByNimi").getAllEntriesByKey(h, false);
			ViewEntry ve = vec.getFirstEntry();
			while (ve != null && sarjat.size() < 50) {
				if (ve.isDocument()) {
					Document d = ve.getDocument();
					sarjat.add(new String[] { d.getItemValueString("nimi"), d.getItemValueString("tilaussarjaid"),
							sarjan_viikko(d) });
				}
				ve = vec.getNextEntry(ve);
			}
		} catch (Throwable e) {
			// ei osumia
		}
		if (sarjat.size() == 1) {
			return sarja_sivu(dokumentti(ohjaus(), "TilaussarjatByTilaussarjaID", sarjat.get(0)[1]));
		}
		if (sarjat.size() > 1) {
			StringBuilder b = new StringBuilder();
			b.append("<div class=\"oh-kortti\"><h3>Sarjat, jotka alkavat \"").append(esc(h)).append("\"</h3><ul>");
			for (String[] sa : sarjat) {
				b.append("<li>").append(linkki(sa[1], sa[0])).append(sa[2].length() > 0 ? " &middot; " + esc(sa[2]) : "")
						.append("</li>");
			}
			b.append("</ul></div>");
			return b.toString();
		}
		return "<p class=\"oh-virhe\">Haulla \"" + esc(h) + "\" ei löytynyt tilausta, ovea eikä sarjaa.</p>";
	}

	private Document tilaus_numerolla(String nro) throws Exception {
		Document d = dokumentti(ovihallinta(), "(tilausByTilausnumero)", nro);
		if (d == null && nro.matches("^\\d+$")) {
			d = dokumentti(ovihallinta(), "(tilausByTilausnumero)", Double.valueOf(nro));
		}
		return d;
	}

	// ------------------------------------------------------------------
	// Oven sivu
	// ------------------------------------------------------------------

	private String ovi_sivu(Document od) throws Exception {
		String oviid = od.getItemValueString("oviid");
		String tilausid = od.getItemValueString("tilausid");
		String sarjaid = od.getItemValueString("tilaussarjaid");
		int nro = od.getItemValueInteger("nro");
		double kpl = od.getItemValueDouble("kpl");
		String viivakoodi = od.getItemValueString("viivakoodi");

		Document td = dokumentti(ovihallinta(), "(tilauksetbyTilausID)", tilausid);
		KysyData.Tilaus t = td == null ? null : KysyData.lue_tilaus(td);
		String tila_raaka = td == null ? "" : td.getItemValueString("tila");
		Document sd = sarjaid.length() == 0 ? null : dokumentti(ohjaus(), "TilaussarjatByTilaussarjaID", sarjaid);

		List<Tyo> tyot = new ArrayList<Tyo>();
		for (String avain : new String[] { oviid, oviid + "karmi", oviid + "kynnys" }) {
			for (Document d : dokumentit(tuotanto(), "TyotbyOviID", avain)) {
				tyot.add(lue_tyo(d));
			}
		}
		List<String[]> lavat = lavat(oviid);
		double lavoitettu = 0;
		for (String[] l : lavat) lavoitettu += KysyData.kokonaisluku(l[1]);
		Tila tila = tila(tyot, tila_raaka, kpl, lavoitettu, sd, t);

		StringBuilder b = new StringBuilder();

		// --- otsikko
		String tilausnumero = t == null ? "" : t.numero;
		b.append("<div class=\"oh-kortti oh-paa\">");
		b.append("<div class=\"oh-otsikko\">Ovi ").append(esc(tilausnumero)).append("/").append(nro);
		if (t != null && t.merkki.length() > 0) b.append(" &middot; ").append(esc(t.merkki));
		b.append("</div>");
		b.append("<div class=\"oh-alaotsikko\">").append(esc(ovin_kuvaus(od))).append("</div>");
		b.append(tila_laatikko(tila));
		b.append("<table class=\"oh-tiedot\">");
		rivi(b, "Kpl", luku(kpl));
		if (t != null) {
			rivi(b, "Tilaus", linkki(tilausnumero, tilausnumero) + " &middot; " + esc(asiakas(t.asiakasid)));
		}
		rivi(b, "Viivakoodi", esc(viivakoodi));
		b.append("</table></div>");

		// --- aikataulu
		b.append("<div class=\"oh-kortti\"><h3>Aikataulu</h3><table class=\"oh-tiedot\">");
		if (t != null) {
			rivi(b, "Tilauksen tila", esc(tila_raaka));
			if (t.toimitusviikko > 0) rivi(b, "Toimitusviikko", t.toimitusviikko + "/" + t.toimitusvuosi);
			if (t.luvattuviikko.length() > 0) rivi(b, "Luvattu", esc(t.luvattuviikko));
			if (t.luvattu_pvm.length() > 0) {
				rivi(b, "Luvattu päivä", esc(fi_pvm(t.luvattu_pvm) + (t.luvattu_klo.length() > 0 ? " klo " + t.luvattu_klo : "")));
			}
			if (t.sakko) rivi(b, "Sakkokohde", "kyllä" + (t.sakko_pvm.length() > 0 ? ", sovittu " + esc(fi_pvm(t.sakko_pvm)) : ""));
		}
		if (sd != null) {
			rivi(b, "Sarja", linkki(sarjaid, sd.getItemValueString("nimi")));
			String vk = sarjan_viikko(sd);
			rivi(b, "Tuotantoviikko", vk.length() > 0 ? esc(vk) : "ei lukittu");
			String jarj = sd.getItemValueString("tuotantojarjestys");
			if (jarj.length() > 0) rivi(b, "Järjestys päivässä", esc(jarj));
		} else {
			rivi(b, "Sarja", "<span class=\"oh-harmaa\">ei sarjoitettu</span>");
		}
		for (Tyo ty : tyot) {
			if (ty.deadline != null && "Ovi".equals(ty.osa)) rivi(b, "Tuotantopäivä (työ)", pvm(ty.deadline));
		}
		b.append("</table></div>");

		// --- tuotannon vaiheet
		b.append("<div class=\"oh-kortti\"><h3>Tuotannon vaiheet</h3>");
		if (tyot.size() == 0) {
			b.append("<p class=\"oh-harmaa\">Ovelle ei ole vielä luotu tuotannon töitä (sarjaa ei ole siirretty tuotantoon).</p>");
		}
		for (Tyo ty : tyot) {
			b.append(vaihetaulukko(ty, tyot.size() > 1));
		}
		b.append("</div>");

		// --- materiaalit
		b.append(materiaalit(oviid, tyot));

		// --- tabletin kuittaukset
		b.append(tabletti(oviid, sarjaid, viivakoodi));

		// --- pakkaus
		b.append("<div class=\"oh-kortti\"><h3>Pakkaus ja lähetys</h3>");
		if (lavat.size() == 0) {
			b.append("<p class=\"oh-harmaa\">Ei lavalla.</p>");
		} else {
			b.append("<table class=\"oh-taulu\"><tr><th>Lava</th><th>Kpl</th><th>Tyyppi</th><th>Luotu</th><th>Lähetyslupa</th><th>Lisätiedot</th></tr>");
			for (String[] l : lavat) {
				b.append("<tr><td>").append(esc(l[0])).append("</td><td>").append(esc(l[1])).append("</td><td>")
						.append(esc(l[2])).append("</td><td>").append(esc(l[3])).append("</td><td>").append(esc(l[4]))
						.append("</td><td>").append(esc(l[5])).append("</td></tr>");
			}
			b.append("</table>");
		}
		b.append("</div>");

		// --- reklamaatiot
		b.append(reklamaatiot(oviid));

		// --- kommentit
		StringBuilder k = new StringBuilder();
		for (Tyo ty : tyot) {
			if (ty.kommentit.trim().length() > 0) {
				k.append("<p><b>").append(esc(ty.osa)).append(":</b> ").append(esc(ty.kommentit)).append("</p>");
			}
		}
		String huom = od.getItemValueString("huom");
		if (huom.trim().length() > 0) k.append("<p><b>Oven huomautus:</b> ").append(esc(huom)).append("</p>");
		if (k.length() > 0) b.append("<div class=\"oh-kortti\"><h3>Kommentit</h3>").append(k).append("</div>");

		// --- varusteet ja kaikki kentät
		List<Document> varusteet = dokumentit(ovihallinta(), "(varusteetbyOviID)", oviid);
		if (varusteet.size() > 0) {
			b.append("<div class=\"oh-kortti\"><details><summary>Varusteet (").append(varusteet.size()).append(")</summary>");
			for (Document v : varusteet) {
				b.append(kaikki_kentat(v));
			}
			b.append("</details></div>");
		}
		b.append("<div class=\"oh-kortti\"><details><summary>Kaikki oven tiedot</summary>").append(kaikki_kentat(od))
				.append("</details></div>");
		if (td != null) {
			b.append("<div class=\"oh-kortti\"><details><summary>Kaikki tilauksen tiedot</summary>")
					.append(kaikki_kentat(td)).append("</details></div>");
		}
		return b.toString();
	}

	private String vaihetaulukko(Tyo ty, boolean otsikko) {
		StringBuilder b = new StringBuilder();
		if (otsikko) b.append("<h4>").append(esc(ty.osa)).append("</h4>");
		if (ty.vaiheet.size() == 0) {
			b.append("<p class=\"oh-harmaa\">Työllä ei ole tuotantopolkua.</p>");
			return b.toString();
		}
		Date nyt = paivan_alku(new Date());
		b.append("<table class=\"oh-taulu\"><tr><th>Vaihe</th><th>Suunniteltu</th><th>Tila</th><th>Kuittaaja</th></tr>");
		for (Vaihe v : ty.vaiheet) {
			String luokka;
			String tila;
			if (v.kuitattu != null) {
				luokka = "oh-valmis";
				tila = "&#10003; Valmis " + aika(v.kuitattu);
			} else if (v.ohitettu) {
				luokka = "oh-ohitettu";
				tila = "Ei kuitattu (myöhempi vaihe kuitattu)";
			} else if (v.aloitettu != null) {
				luokka = "oh-kesken";
				tila = "Aloitettu " + aika(v.aloitettu);
			} else {
				luokka = "";
				tila = "Odottaa";
			}
			if (v.kuitattu == null && !v.ohitettu && v.suunniteltu != null && v.suunniteltu.before(nyt)) {
				luokka += " oh-myoh";
				tila += " &middot; myöhässä";
			}
			b.append("<tr class=\"").append(luokka).append("\"><td>").append(esc(v.nimi)).append("</td><td>")
					.append(v.suunniteltu == null ? "" : pvm(v.suunniteltu)).append("</td><td>").append(tila)
					.append("</td><td>").append(esc(v.kuittaaja)).append(v.kone.length() > 0 ? (v.kuittaaja.length() > 0 ? " (" + esc(v.kone) + ")" : esc(v.kone)) : "")
					.append("</td></tr>");
		}
		b.append("</table>");
		if (ty.osittaiset.size() > 0) {
			b.append("<details><summary>Osittaiskuittaukset (").append(ty.osittaiset.size()).append(")</summary><ul>");
			for (String o : ty.osittaiset) b.append("<li>").append(esc(o)).append("</li>");
			b.append("</ul></details>");
		}
		return b.toString();
	}

	private String tila_laatikko(Tila t) {
		StringBuilder b = new StringBuilder();
		String luokka = t.valmis ? "oh-tila-valmis" : (t.myohassa ? "oh-tila-myoh" : "oh-tila-kesken");
		b.append("<div class=\"oh-tila ").append(luokka).append("\">");
		b.append("<div class=\"oh-tila-iso\">").append(esc(t.arvio_teksti)).append("</div>");
		if (t.viimeisin.length() > 0) b.append("<div>Viimeisin kuittaus: ").append(esc(t.viimeisin)).append("</div>");
		if (!t.valmis && t.seuraava.length() > 0) b.append("<div>Seuraavana: ").append(esc(t.seuraava)).append("</div>");
		b.append("</div>");
		return b.toString();
	}

	// ------------------------------------------------------------------
	// Tila ja valmistumisarvio
	// ------------------------------------------------------------------

	/**
	 * Valmis: tilaus Valmis/Toimitettu, kaikki ovet lavalla tai kaikki vaiheet kuitattu.
	 * Arvio: myöhäisin avoimen vaiheen suunniteltu päivä (Vahvistukset), muuten työn
	 * tuotantopäivä, muuten sarjan tuotantoviikko, muuten tilauksen toimitusviikko.
	 */
	private Tila tila(List<Tyo> tyot, String tilauksen_tila, double kpl, double lavoitettu, Document sd,
			KysyData.Tilaus t) throws Exception {
		Tila tila = new Tila();
		Date nyt = paivan_alku(new Date());
		boolean vaiheita = false, kaikki_kuitattu = true;
		Date myohaisin = null;
		Vaihe seuraava = null;
		for (Tyo ty : tyot) {
			for (Vaihe v : ty.vaiheet) {
				vaiheita = true;
				if (v.kuitattu != null) {
					if (tila.viimeisin_aika == null || v.kuitattu.after(tila.viimeisin_aika)) {
						tila.viimeisin_aika = v.kuitattu;
						tila.viimeisin = v.nimi + (tyot.size() > 1 ? " (" + ty.osa.toLowerCase() + ")" : "") + " "
								+ aika(v.kuitattu) + (v.kuittaaja.length() > 0 ? ", " + v.kuittaaja : "");
					}
				} else if (!v.ohitettu) {
					kaikki_kuitattu = false;
					if (seuraava == null && "Ovi".equals(ty.osa)) seuraava = v;
					if (v.suunniteltu != null) {
						if (myohaisin == null || v.suunniteltu.after(myohaisin)) myohaisin = v.suunniteltu;
						if (v.suunniteltu.before(nyt)) tila.myohassa = true;
					}
				}
			}
		}
		if (seuraava != null) {
			tila.seuraava = seuraava.nimi + (seuraava.suunniteltu != null ? " (suunniteltu " + pvm(seuraava.suunniteltu) + ")" : "");
		}
		if ("Valmis".equals(tilauksen_tila) || "Toimitettu".equals(tilauksen_tila)) {
			tila.valmis = true;
			tila.arvio_teksti = "Tilaus " + tilauksen_tila.toLowerCase();
			return tila;
		}
		if (kpl > 0 && lavoitettu >= kpl) {
			tila.valmis = true;
			tila.arvio_teksti = "Valmis, pakattu lavalle";
			return tila;
		}
		if (vaiheita && kaikki_kuitattu) {
			tila.valmis = true;
			tila.arvio_teksti = "Valmis, kaikki vaiheet kuitattu";
			return tila;
		}
		if (myohaisin != null) {
			tila.arvio = myohaisin;
			tila.arvio_teksti = "Arvio valmis " + viikonpaiva(myohaisin) + " " + pvm(myohaisin) + " (vk " + viikko(myohaisin) + ")"
					+ (tila.myohassa ? " · aikataulusta myöhässä" : "");
			return tila;
		}
		for (Tyo ty : tyot) {
			if (ty.deadline != null && "Ovi".equals(ty.osa)) {
				tila.arvio = ty.deadline;
				tila.arvio_teksti = "Arvio valmis " + pvm(ty.deadline) + " (tuotantopäivä)";
				return tila;
			}
		}
		if (sd != null) {
			int vk = KysyData.kokonaisluku(sd.getItemValueString("lukittu_tuotantoviikko"));
			int v = KysyData.kokonaisluku(sd.getItemValueString("lukittu_tuotantovuosi"));
			if (vk > 0 && v > 0) {
				String paiva = sd.getItemValueString("toivottu_tuotantopaiva").trim();
				if (paiva.length() == 0) paiva = "ke";
				tila.arvio_teksti = "Tuotannossa vk " + vk + "/" + v + " (" + paiva + " "
						+ fi_pvm(KysyData.paivamaara(vk, v, paiva)) + "), ei vielä töitä tuotannossa";
				return tila;
			}
		}
		if (t != null) {
			int[] l = KysyData.luvattu_viikko_ja_vuosi(t.luvattuviikko);
			if (l != null) {
				tila.arvio_teksti = "Ei vielä tuotantoviikkoa, luvattu vk " + l[0] + "/" + l[1];
				return tila;
			}
			if (t.toimitusviikko > 0) {
				tila.arvio_teksti = "Ei vielä tuotantoviikkoa, toimitusviikko " + t.toimitusviikko + "/" + t.toimitusvuosi;
				return tila;
			}
		}
		tila.arvio_teksti = "Ei arviota";
		return tila;
	}

	private Tyo lue_tyo(Document d) throws Exception {
		Tyo ty = new Tyo();
		ty.avain = d.getItemValueString("OviID");
		if (ty.avain.endsWith("karmi")) ty.osa = "Karmi";
		else if (ty.avain.endsWith("kynnys")) ty.osa = "Kynnys";
		ty.kpl = d.getItemValueDouble("kpl");
		ty.polkuid = d.getItemValueString("tuotantopolkuid");
		ty.deadline = pvm_kentta(d, "deadline");
		ty.kommentit = yhdista(arvot(d, "Kommentit"), " / ");

		Map<String, Steppi> st = stepit();
		Map<String, Date> suunn = new HashMap<String, Date>();
		for (String r : arvot(d, "Vahvistukset")) {
			String[] p = r.split("\\|");
			if (p.length > 1) suunn.put(p[0], jasenna(p[1]));
		}
		Map<String, String[]> kuitt = new HashMap<String, String[]>();
		for (String r : arvot(d, "Kuittaukset")) {
			String[] p = r.split("\\|");
			if (p.length > 0) kuitt.put(p[0], p);
		}
		Map<String, Date> alo = new HashMap<String, Date>();
		for (String r : arvot(d, "Aloitukset")) {
			String[] p = r.split("\\|");
			if (p.length > 1) alo.put(p[0], jasenna(p[1]));
		}
		for (Steppi sp : st.values()) {
			if (!sp.polkuid.equals(ty.polkuid)) continue;
			Vaihe v = new Vaihe();
			v.nimi = sp.nimi;
			v.jarjestys = sp.jarjestys;
			v.suunniteltu = suunn.get(sp.id);
			String[] k = kuitt.get(sp.id);
			if (k != null) {
				v.kuitattu = k.length > 1 ? jasenna(k[1]) : null;
				if (v.kuitattu == null) v.kuitattu = new Date(0);
				v.kuittaaja = k.length > 2 ? k[2].trim() : "";
				if ("-".equals(v.kuittaaja)) v.kuittaaja = "";
				v.kone = k.length > 3 ? k[3] : "";
			}
			v.aloitettu = alo.get(sp.id);
			ty.vaiheet.add(v);
		}
		Collections.sort(ty.vaiheet, new Comparator<Vaihe>() {
			public int compare(Vaihe a, Vaihe b) {
				return Double.compare(a.jarjestys, b.jarjestys);
			}
		});
		int viimeinen_kuitattu = -1;
		for (int i = 0; i < ty.vaiheet.size(); ++i) {
			if (ty.vaiheet.get(i).kuitattu != null) viimeinen_kuitattu = i;
		}
		for (int i = 0; i < viimeinen_kuitattu; ++i) {
			if (ty.vaiheet.get(i).kuitattu == null) ty.vaiheet.get(i).ohitettu = true;
		}
		for (String r : arvot(d, "osittaiskuittaushistoria")) {
			String[] p = r.split("\\|");
			Steppi sp = p.length > 0 ? st.get(p[0]) : null;
			ty.osittaiset.add(sp == null ? r.replace("|", " ") : sp.nimi + " " + r.substring(p[0].length()).replace("|", " "));
		}
		return ty;
	}

	/** stepid -> vaihe kaikista tuotantopoluista (sama tapa kuin KysyHaut). */
	private Map<String, Steppi> stepit() throws Exception {
		synchronized (Ovihaku.class) {
			if (stepit_muisti != null && System.currentTimeMillis() - stepit_luettu < STEPIT_MS) return stepit_muisti;
		}
		Map<String, Steppi> m = new LinkedHashMap<String, Steppi>();
		View polut = nakyma(tuotanto(), "Tuotantopolut");
		View stepit = nakyma(tuotanto(), "TuotantostepitbyTuotantopolkuID");
		ViewEntryCollection vec = polut.getAllEntries();
		ViewEntry ve = vec.getFirstEntry();
		while (ve != null) {
			if (ve.isDocument()) {
				Document pd = ve.getDocument();
				String polkuid = pd.getItemValueString("TuotantopolkuID");
				DocumentCollection dc = stepit.getAllDocumentsByKey(polkuid, true);
				Document sd = dc.getFirstDocument();
				while (sd != null) {
					Steppi sp = new Steppi();
					sp.id = sd.getItemValueString("TuotantoStepID");
					sp.nimi = sd.getItemValueString("Nimi");
					sp.jarjestys = sd.getItemValueDouble("Jarjestys");
					sp.polkuid = polkuid;
					m.put(sp.id, sp);
					Document seuraava = dc.getNextDocument(sd);
					sd.recycle();
					sd = seuraava;
				}
				dc.recycle();
				pd.recycle();
			}
			ViewEntry seuraava = vec.getNextEntry(ve);
			ve.recycle();
			ve = seuraava;
		}
		vec.recycle();
		synchronized (Ovihaku.class) {
			stepit_muisti = m;
			stepit_luettu = System.currentTimeMillis();
		}
		return m;
	}

	// ------------------------------------------------------------------
	// Lisätiedot
	// ------------------------------------------------------------------

	/** {lavanumero, kpl, tyyppi, luotu, lähetyslupa, lisätiedot} */
	private List<String[]> lavat(String oviid) throws Exception {
		List<String[]> l = new ArrayList<String[]>();
		for (Document ls : dokumentit(tuotanto(), "lavasijoitusbyoviid", oviid)) {
			String lavaid = ls.getItemValueString("lava");
			String[] r = new String[] { lavaid, luku(ls.getItemValueDouble("kpl")), "", "", "", "" };
			Document lava = lavaid.length() == 0 ? null : dokumentti(tuotanto(), "lavatbylavaid", lavaid);
			if (lava != null) {
				String nro = lava.getItemValueString("lavanumero");
				if (nro.length() == 0) {
					double dn = lava.getItemValueDouble("lavanumero");
					if (dn > 0) nro = luku(dn);
				}
				if (nro.length() > 0) r[0] = nro;
				r[2] = lava.getItemValueString("lavatyyppi2");
				r[3] = lava.getItemValueString("luontiaika_string");
				r[4] = yhdista(arvot(lava, "lahetyslupa"), ", ");
				r[5] = lava.getItemValueString("lisatiedot");
			}
			l.add(r);
		}
		return l;
	}

	private String reklamaatiot(String oviid) throws Exception {
		List<Document> rek = new ArrayList<Document>();
		for (String avain : new String[] { oviid, oviid + "karmi", oviid + "kynnys" }) {
			rek.addAll(dokumentit(tuotanto(), "ReklamaatiotByOviID", avain));
		}
		if (rek.size() == 0) return "";
		StringBuilder b = new StringBuilder();
		b.append("<div class=\"oh-kortti\"><h3>Reklamaatiot ja palautukset (").append(rek.size()).append(")</h3>");
		b.append("<table class=\"oh-taulu\"><tr><th>Pvm</th><th>Kpl</th><th>Vaiheesta</th><th>Syy</th><th>Palauttaja</th><th>Toimenpide</th><th>Valmis</th></tr>");
		for (Document d : rek) {
			String syy = d.getItemValueString("Syy");
			String syy2 = d.getItemValueString("Syy2");
			String toim = d.getItemValueString("Toimenpide");
			String st = d.getItemValueString("Toimenpide_status");
			Date valmis = pvm_kentta(d, "ValmisPvm");
			b.append("<tr><td>").append(pvm(pvm_kentta(d, "Pvm"))).append("</td><td>").append(luku(d.getItemValueDouble("Kpl")))
					.append("</td><td>").append(esc(d.getItemValueString("Palautettuvaiheesta"))).append("</td><td>")
					.append(esc(syy + (syy2.length() > 0 ? " / " + syy2 : ""))).append("</td><td>")
					.append(esc(d.getItemValueString("Palauttaja"))).append("</td><td>")
					.append(esc(toim + (st.length() > 0 ? " (" + st + ")" : ""))).append("</td><td>")
					.append(valmis == null ? "" : pvm(valmis)).append("</td></tr>");
		}
		b.append("</table></div>");
		return b.toString();
	}

	/** Tilausmerkinnät (liitehallinta) ja materiaalien vastaanottovaiheet. */
	private String materiaalit(String oviid, List<Tyo> tyot) throws Exception {
		StringBuilder b = new StringBuilder();
		b.append("<div class=\"oh-kortti\"><h3>Materiaalit</h3>");
		Database lh = liite();
		if (lh == null) {
			b.append("<p class=\"oh-harmaa\">Tilausmerkintöjä ei voitu lukea (liitehallintaa ").append(esc(liite_polku))
					.append(" ei saatu auki). Polun voi asettaa Asetus-dokumentilla liitehallinta_polku.</p>");
		} else {
			List<Document> mk = haku(lh, "Form = \"Tilausmerkinta\" & oviid = \"" + kaava(oviid) + "\"");
			if (mk.size() == 0) {
				b.append("<p class=\"oh-harmaa\">Ei tilausmerkintöjä (tilattu-merkit tehdään Työlaput viikko -sivulla).</p>");
			} else {
				b.append("<table class=\"oh-taulu\"><tr><th>Tilaus</th><th>Tila</th><th>Kuka ja milloin</th></tr>");
				for (Document d : mk) {
					String nimi = d.getItemValueString("tyyppinimi");
					if (nimi.length() == 0) nimi = d.getItemValueString("tyyppi");
					boolean tilattu = d.getItemValueString("tilattu").length() > 0;
					b.append("<tr class=\"").append(tilattu ? "oh-valmis" : "").append("\"><td>").append(esc(nimi))
							.append("</td><td>").append(tilattu ? "&#10003; Tilattu" : "Peruttu").append("</td><td>")
							.append(esc(tilattu ? d.getItemValueString("tilaaja") + " " + d.getItemValueString("tilausaika_teksti")
									: d.getItemValueString("peruttu")))
							.append("</td></tr>");
				}
				b.append("</table>");
			}
		}
		// vastaanotto- ja tilausvaiheet tuotantopolulta
		StringBuilder v = new StringBuilder();
		for (Tyo ty : tyot) {
			for (Vaihe va : ty.vaiheet) {
				String n = va.nimi.toLowerCase();
				if (n.contains("vastaanot") || n.contains("tilaus") || n.contains("saapu")) {
					v.append("<li>").append(esc(va.nimi)).append(tyot.size() > 1 ? " (" + esc(ty.osa.toLowerCase()) + ")" : "")
							.append(": ").append(va.kuitattu != null ? "&#10003; " + aika(va.kuitattu) + " " + esc(va.kuittaaja)
									: (va.ohitettu ? "ei kuitattu (myöhempi vaihe kuitattu)" : "ei kuitattu") + (va.suunniteltu != null ? ", suunniteltu " + pvm(va.suunniteltu) : ""))
							.append("</li>");
				}
			}
		}
		if (v.length() > 0) b.append("<p><b>Vastaanotot tuotannossa</b></p><ul>").append(v).append("</ul>");
		b.append("</div>");
		return b.toString();
	}

	/** Karmilistan ja tabletin työlapun kuittaukset (liitehallinta). */
	private String tabletti(String oviid, String sarjaid, String viivakoodi) {
		Database lh = liite();
		if (lh == null) return "";
		StringBuilder r = new StringBuilder();
		try {
			for (Document d : haku(lh, "Form = \"Karmilista\" & oviid = \"" + kaava(oviid) + "\"")) {
				boolean ok = d.getItemValueString("kuitattu").length() > 0;
				r.append("<li>Karmilista (").append(esc(d.getItemValueString("vaihe"))).append("): ")
						.append(ok ? "&#10003; " + esc(d.getItemValueString("kuittaaja") + " " + d.getItemValueString("kuittausaika_teksti"))
								: "peruttu " + esc(d.getItemValueString("peruttu")))
						.append("</li>");
			}
		} catch (Throwable e) {
			// ei karmilistaa
		}
		boolean tyolappu = false;
		try {
			for (String vaihe : Tyolappu_vaiheet()) {
				Document d = unid_dokumentti(lh, "kuittaus|" + sarjaid + "|" + vaihe);
				if (d == null) continue;
				for (String rv : arvot(d, "rivit")) {
					int i = rv.indexOf('\t');
					if (i > 0 && oviid.equals(rv.substring(0, i))) {
						r.append("<li>Tabletin työlappu (").append(esc(vaihe)).append("): &#10003; ").append(esc(rv.substring(i + 1)))
								.append("</li>");
					}
				}
			}
			tyolappu = unid_dokumentti(lh, "ovi|" + oviid) != null;
		} catch (Throwable e) {
			// ei työlappuja
		}
		if (r.length() == 0 && !tyolappu) return "";
		StringBuilder b = new StringBuilder();
		b.append("<div class=\"oh-kortti\"><h3>Tabletin kuittaukset</h3>");
		if (r.length() > 0) b.append("<ul>").append(r).append("</ul>");
		else b.append("<p class=\"oh-harmaa\">Ei kuittauksia.</p>");
		if (tyolappu && viivakoodi.length() > 0) {
			b.append("<p><a href=\"/").append(esc(liite_polku.replace('\\', '/'))).append("/Tyolappu.xsp?viivakoodi=")
					.append(esc(url(viivakoodi))).append("\">Avaa oven työlappu</a></p>");
		}
		b.append("</div>");
		return b.toString();
	}

	/** Tabletin työlapun vaiheet (liitehallinnan Tyolappu.TYOVAIHEET; tämä kanta ei näe sitä luokkaa). */
	private static String[] Tyolappu_vaiheet() {
		return new String[] { "Kokoonpano" };
	}

	/** Tyolappu-luokan tapa: UNID = MD5("tyolappu|" + avain). */
	private static Document unid_dokumentti(Database db, String avain) {
		try {
			byte[] t = MessageDigest.getInstance("MD5").digest(("tyolappu|" + avain).getBytes("UTF-8"));
			StringBuilder s = new StringBuilder();
			for (int i = 0; i < t.length; ++i) {
				String h = Integer.toHexString(t[i] & 0xff).toUpperCase();
				s.append(h.length() == 1 ? "0" + h : h);
			}
			return db.getDocumentByUNID(s.toString());
		} catch (Throwable e) {
			return null;
		}
	}

	private static List<Document> haku(Database db, String kaava) {
		List<Document> l = new ArrayList<Document>();
		try {
			DocumentCollection dc = db.search(kaava);
			Document d = dc.getFirstDocument();
			while (d != null) {
				l.add(d);
				d = dc.getNextDocument(d);
			}
		} catch (Throwable e) {
			// ei osumia
		}
		return l;
	}

	// ------------------------------------------------------------------
	// Tilauksen ja sarjan sivut
	// ------------------------------------------------------------------

	private String tilaus_sivu(Document td) throws Exception {
		KysyData.Tilaus t = KysyData.lue_tilaus(td);
		String tila_raaka = td.getItemValueString("tila");
		StringBuilder b = new StringBuilder();
		b.append("<div class=\"oh-kortti oh-paa\"><div class=\"oh-otsikko\">Tilaus ").append(esc(t.numero));
		if (t.merkki.length() > 0) b.append(" &middot; ").append(esc(t.merkki));
		b.append("</div><table class=\"oh-tiedot\">");
		rivi(b, "Asiakas", esc(asiakas(t.asiakasid)));
		rivi(b, "Tila", esc(tila_raaka));
		if (t.toimitusviikko > 0) rivi(b, "Toimitusviikko", t.toimitusviikko + "/" + t.toimitusvuosi);
		if (t.luvattuviikko.length() > 0) rivi(b, "Luvattu", esc(t.luvattuviikko));
		if (t.luvattu_pvm.length() > 0) {
			rivi(b, "Luvattu päivä", esc(fi_pvm(t.luvattu_pvm) + (t.luvattu_klo.length() > 0 ? " klo " + t.luvattu_klo : "")));
		}
		if (t.sakko) rivi(b, "Sakkokohde", "kyllä" + (t.sakko_pvm.length() > 0 ? ", sovittu " + esc(fi_pvm(t.sakko_pvm)) : ""));
		b.append("</table></div>");

		// työt kerralla tilauksen mukaan
		Map<String, List<Tyo>> tyot = new HashMap<String, List<Tyo>>();
		for (Document d : dokumentit(tuotanto(), "TyotbyTilausID", t.id)) {
			Tyo ty = lue_tyo(d);
			String oviid = ty.avain.replaceAll("(karmi|kynnys)$", "");
			List<Tyo> l = tyot.get(oviid);
			if (l == null) {
				l = new ArrayList<Tyo>();
				tyot.put(oviid, l);
			}
			l.add(ty);
		}
		List<Document> ovet = dokumentit(ovihallinta(), "(ovetbyTilausID)", t.id);
		Collections.sort(ovet, new Comparator<Document>() {
			public int compare(Document a, Document b) {
				try {
					return a.getItemValueInteger("nro") - b.getItemValueInteger("nro");
				} catch (Exception e) {
					return 0;
				}
			}
		});
		b.append(ovitaulukko(ovet, tyot, t, tila_raaka, false));

		b.append("<div class=\"oh-kortti\"><details><summary>Kaikki tilauksen tiedot</summary>").append(kaikki_kentat(td))
				.append("</details></div>");
		return b.toString();
	}

	private String sarja_sivu(Document sd) throws Exception {
		String sarjaid = sd.getItemValueString("tilaussarjaid");
		StringBuilder b = new StringBuilder();
		b.append("<div class=\"oh-kortti oh-paa\"><div class=\"oh-otsikko\">Sarja ").append(esc(sd.getItemValueString("nimi")))
				.append("</div><table class=\"oh-tiedot\">");
		String vk = sarjan_viikko(sd);
		rivi(b, "Tuotantoviikko", vk.length() > 0 ? esc(vk) : "ei lukittu");
		String kp = sd.getItemValueString("kokoonpanotyopiste");
		if (kp.length() > 0) rivi(b, "Kokoonpanotyöpiste", esc(kp));
		b.append("</table></div>");

		Map<String, List<Tyo>> tyot = new HashMap<String, List<Tyo>>();
		for (Document d : dokumentit(tuotanto(), "tyotbytilaussarjaid", sarjaid)) {
			Tyo ty = lue_tyo(d);
			String oviid = ty.avain.replaceAll("(karmi|kynnys)$", "");
			List<Tyo> l = tyot.get(oviid);
			if (l == null) {
				l = new ArrayList<Tyo>();
				tyot.put(oviid, l);
			}
			l.add(ty);
		}
		List<Document> ovet = dokumentit(ovihallinta(), "(ovetbyTilaussarjaID)", sarjaid);
		b.append(ovitaulukko(ovet, tyot, null, null, true));
		return b.toString();
	}

	/** Ovet taulukkona; rivistä pääsee oven sivulle. */
	private String ovitaulukko(List<Document> ovet, Map<String, List<Tyo>> tyot, KysyData.Tilaus tilaus,
			String tilauksen_tila, boolean tilausnumerot) throws Exception {
		StringBuilder b = new StringBuilder();
		Map<String, Document> tilaukset = new HashMap<String, Document>();
		b.append("<div class=\"oh-kortti\"><h3>Ovet (").append(ovet.size()).append(")</h3>");
		b.append("<table class=\"oh-taulu oh-ovet\"><tr><th>Ovi</th><th>Malli ja koko</th><th>Kpl</th>")
				.append(tilausnumerot ? "" : "<th>Sarja</th>")
				.append("<th>Viimeisin kuittaus</th><th>Valmistuminen</th><th>Lavalla</th></tr>");
		int n = 0;
		for (Document od : ovet) {
			if (n++ >= MAX_LISTA) {
				b.append("<tr><td colspan=\"7\">... lisää ovia, näytetään ").append(MAX_LISTA).append("</td></tr>");
				break;
			}
			String oviid = od.getItemValueString("oviid");
			String tilausid = od.getItemValueString("tilausid");
			KysyData.Tilaus t = tilaus;
			String tila_raaka = tilauksen_tila;
			if (t == null) {
				Document td = tilaukset.get(tilausid);
				if (td == null && !tilaukset.containsKey(tilausid)) {
					td = dokumentti(ovihallinta(), "(tilauksetbyTilausID)", tilausid);
					tilaukset.put(tilausid, td);
				}
				t = td == null ? null : KysyData.lue_tilaus(td);
				tila_raaka = td == null ? "" : td.getItemValueString("tila");
			}
			double kpl = od.getItemValueDouble("kpl");
			double lavoitettu = 0;
			for (Document ls : dokumentit(tuotanto(), "lavasijoitusbyoviid", oviid)) lavoitettu += ls.getItemValueDouble("kpl");
			List<Tyo> l = tyot.get(oviid);
			if (l == null) l = new ArrayList<Tyo>();
			String sarjaid = od.getItemValueString("tilaussarjaid");
			Document sd = null;
			if (!tilausnumerot && sarjaid.length() > 0) sd = dokumentti(ohjaus(), "TilaussarjatByTilaussarjaID", sarjaid);
			Tila tila = tila(l, tila_raaka, kpl, lavoitettu, sd, t);
			String luokka = tila.valmis ? "oh-valmis" : (tila.myohassa ? "oh-myoh" : "");
			String nimi = (t == null ? "" : t.numero) + "/" + od.getItemValueInteger("nro");
			b.append("<tr class=\"").append(luokka).append("\"><td>").append(linkki(oviid, nimi)).append("</td><td>")
					.append(esc(ovin_kuvaus(od))).append("</td><td>").append(luku(kpl)).append("</td>");
			if (!tilausnumerot) {
				b.append("<td>").append(sd == null ? "<span class=\"oh-harmaa\">ei sarjaa</span>"
						: linkki(sarjaid, sd.getItemValueString("nimi")) + "<br/><span class=\"oh-harmaa\">" + esc(sarjan_viikko(sd)) + "</span>")
						.append("</td>");
			}
			b.append("<td>").append(esc(tila.viimeisin)).append("</td><td>").append(esc(tila.arvio_teksti)).append("</td><td>")
					.append(luku(lavoitettu)).append("/").append(luku(kpl)).append("</td></tr>");
		}
		b.append("</table></div>");
		return b.toString();
	}

	// ------------------------------------------------------------------
	// Apufunktiot
	// ------------------------------------------------------------------

	/** "Malli 9x21 oikea, valkoinen" ovidokumentin tiedoista. */
	private String ovin_kuvaus(Document od) throws Exception {
		StringBuilder b = new StringBuilder();
		lisaa(b, valinta(od.getItemValueString("ovimalli")));
		String lev = arvo(od, "ovileveys");
		String kor = arvo(od, "ovikorkeus");
		if (lev.length() > 0 && !"0".equals(lev)) lisaa(b, lev + (kor.length() > 0 ? " x " + kor : ""));
		lisaa(b, valinta(od.getItemValueString("ovikatisyys")));
		lisaa(b, valinta(od.getItemValueString("vari")));
		if (b.length() == 0) lisaa(b, valinta(od.getItemValueString("oviluokka")));
		return b.toString();
	}

	/** Kentän ensimmäinen arvo tekstinä, oli se luku tai teksti. */
	private static String arvo(Document d, String kentta) {
		try {
			Vector<?> v = d.getItemValue(kentta);
			if (v == null || v.size() == 0 || v.get(0) == null) return "";
			Object o = v.get(0);
			return o instanceof Double ? luku(((Double) o).doubleValue()) : o.toString().trim();
		} catch (Throwable e) {
			return "";
		}
	}

	private static void lisaa(StringBuilder b, String s) {
		if (s == null || s.trim().length() == 0) return;
		if (b.length() > 0) b.append(", ");
		b.append(s.trim());
	}

	/** Valinnan nimi ovihallinnan (valintanimihaku)-näkymästä; muut arvot sellaisenaan. */
	private String valinta(String arvo) {
		if (arvo == null) return "";
		String a = arvo.trim();
		if (!HEX32.matcher(a).matches()) return a;
		String nimi = valintanimet.get(a);
		if (nimi != null) return nimi;
		nimi = a;
		try {
			ViewEntry ve = nakyma(ovihallinta(), "(valintanimihaku)").getEntryByKey(a, true);
			if (ve != null) {
				Vector<?> c = ve.getColumnValues();
				if (c.size() > 1 && c.get(1) != null && c.get(1).toString().length() > 0) nimi = c.get(1).toString();
			} else {
				Document md = dokumentti(ovihallinta(), "(talomallitByTalomalliID)", a);
				String malli = md == null ? "" : md.getItemValueString("Talomalli");
				String sn = malli.length() > 0 ? malli : sarjanimi(a);
				if (sn != null) nimi = sn;
			}
		} catch (Throwable e) {
			// jää tunnisteeksi
		}
		valintanimet.put(a, nimi);
		return nimi;
	}

	private String sarjanimi(String id) {
		if (sarjanimet.containsKey(id)) return sarjanimet.get(id);
		String n = null;
		try {
			Document d = dokumentti(ohjaus(), "TilaussarjatByTilaussarjaID", id);
			if (d != null) n = "Sarja " + d.getItemValueString("nimi");
		} catch (Throwable e) {
			n = null;
		}
		sarjanimet.put(id, n);
		return n;
	}

	private String asiakas(String asiakasid) {
		if (asiakasid == null || asiakasid.length() == 0) return "";
		Document d = null;
		try {
			d = dokumentti(ovihallinta(), "(asiakkaatbyAsiakasID2)", asiakasid);
			if (d == null) d = dokumentti(ovihallinta(), "(asiakkaatbyAsiakasID)", asiakasid);
		} catch (Throwable e) {
			d = null;
		}
		try {
			return d == null ? "" : d.getItemValueString("Asiakas");
		} catch (Throwable e) {
			return "";
		}
	}

	private static String sarjan_viikko(Document sd) throws Exception {
		String vk = sd.getItemValueString("lukittu_tuotantoviikko").trim();
		String v = sd.getItemValueString("lukittu_tuotantovuosi").trim();
		if (vk.length() == 0) return "";
		String paiva = sd.getItemValueString("toivottu_tuotantopaiva").trim();
		return "vk " + vk + (v.length() > 0 ? "/" + v : "") + (paiva.length() > 0 ? " " + paiva : "");
	}

	/** Kaikki dokumentin kentät taulukkona, valintatunnisteet nimiksi. */
	private String kaikki_kentat(Document d) throws Exception {
		List<String[]> rivit = new ArrayList<String[]>();
		Vector<?> items = d.getItems();
		for (Object o : items) {
			Item it = (Item) o;
			String nimi = it.getName();
			if (nimi.startsWith("$") || PIILOTETUT.contains(nimi.toLowerCase())) continue;
			String arvo;
			try {
				if (it.getType() == Item.DATETIMES) {
					arvo = it.getText();
				} else {
					List<String> osat = new ArrayList<String>();
					Vector<?> v = it.getValues();
					if (v != null) {
						for (Object x : v) {
							if (x == null) continue;
							String sx = x instanceof Double ? luku(((Double) x).doubleValue()) : x.toString();
							if (sx.length() > 0) osat.add(valinta(sx));
						}
					}
					arvo = yhdista(osat, ", ");
				}
			} catch (Throwable e) {
				arvo = "";
			}
			if (arvo == null || arvo.trim().length() == 0) continue;
			if (arvo.length() > 500) arvo = arvo.substring(0, 500) + " ...";
			rivit.add(new String[] { nimi, arvo });
		}
		Collections.sort(rivit, new Comparator<String[]>() {
			public int compare(String[] a, String[] b) {
				return a[0].compareToIgnoreCase(b[0]);
			}
		});
		StringBuilder b = new StringBuilder("<table class=\"oh-taulu oh-kentat\">");
		for (String[] r : rivit) {
			b.append("<tr><td>").append(esc(r[0])).append("</td><td>").append(esc(r[1])).append("</td></tr>");
		}
		b.append("</table>");
		return b.toString();
	}

	private static void rivi(StringBuilder b, String otsikko, String html) {
		b.append("<tr><th>").append(esc(otsikko)).append("</th><td>").append(html).append("</td></tr>");
	}

	private static String linkki(String haku, String teksti) {
		return "<a href=\"Ovihaku.xsp?haku=" + esc(url(haku)) + "\">" + esc(teksti) + "</a>";
	}

	static List<String> arvot(Document d, String kentta) throws Exception {
		List<String> l = new ArrayList<String>();
		Vector<?> v = d.getItemValue(kentta);
		if (v != null) {
			for (Object o : v) {
				if (o != null && o.toString().trim().length() > 0) l.add(o.toString());
			}
		}
		return l;
	}

	private static String yhdista(List<String> l, String erotin) {
		StringBuilder b = new StringBuilder();
		for (String s : l) {
			if (b.length() > 0) b.append(erotin);
			b.append(s);
		}
		return b.toString();
	}

	private static Date pvm_kentta(Document d, String kentta) {
		try {
			if (!d.hasItem(kentta)) return null;
			Item it = d.getFirstItem(kentta);
			if (it.getType() != Item.DATETIMES) return jasenna(it.getText());
			DateTime dt = it.getDateTimeValue();
			return dt == null ? null : dt.toJavaDate();
		} catch (Throwable e) {
			return null;
		}
	}

	/** "dd.MM.yyyy HH:mm" tai "dd.MM.yyyy" -> Date, muuten null. */
	static Date jasenna(String s) {
		if (s == null) return null;
		String t = s.trim();
		String[] muodot = { "dd.MM.yyyy HH:mm:ss", "dd.MM.yyyy HH:mm", "dd.MM.yyyy", "yyyy-MM-dd" };
		for (String m : muodot) {
			try {
				SimpleDateFormat f = new SimpleDateFormat(m, Locale.GERMAN);
				f.setLenient(false);
				Date d = f.parse(t);
				return d;
			} catch (Exception e) {
				// seuraava
			}
		}
		return null;
	}

	private static Date paivan_alku(Date d) {
		Calendar c = Calendar.getInstance();
		c.setTime(d);
		c.set(Calendar.HOUR_OF_DAY, 0);
		c.set(Calendar.MINUTE, 0);
		c.set(Calendar.SECOND, 0);
		c.set(Calendar.MILLISECOND, 0);
		return c.getTime();
	}

	private static String pvm(Date d) {
		if (d == null) return "";
		return new SimpleDateFormat("d.M.yyyy").format(d);
	}

	private static String aika(Date d) {
		if (d == null || d.getTime() == 0) return "";
		return new SimpleDateFormat("d.M.yyyy HH:mm").format(d);
	}

	private static String viikonpaiva(Date d) {
		String[] p = { "su", "ma", "ti", "ke", "to", "pe", "la" };
		Calendar c = Calendar.getInstance();
		c.setTime(d);
		return p[c.get(Calendar.DAY_OF_WEEK) - 1];
	}

	private static int viikko(Date d) {
		Calendar c = KysyData.kalenteri();
		c.setTime(d);
		return c.get(Calendar.WEEK_OF_YEAR);
	}

	/** yyyy-MM-dd -> d.M.yyyy */
	private static String fi_pvm(String iso) {
		Date d = jasenna(iso);
		return d == null ? iso : pvm(d);
	}

	private static String luku(double d) {
		if (Math.abs(d - Math.round(d)) < 0.001) return Long.toString(Math.round(d));
		return Double.toString(Math.round(d * 100) / 100.0).replace('.', ',');
	}

	private static String kaava(String s) {
		return s.replace("\\", "").replace("\"", "");
	}

	static String esc(String s) {
		if (s == null) return "";
		StringBuilder b = new StringBuilder(s.length() + 16);
		for (int i = 0; i < s.length(); ++i) {
			char c = s.charAt(i);
			switch (c) {
			case '<': b.append("&lt;"); break;
			case '>': b.append("&gt;"); break;
			case '&': b.append("&amp;"); break;
			case '"': b.append("&quot;"); break;
			case '\'': b.append("&#39;"); break;
			default: b.append(c);
			}
		}
		return b.toString();
	}

	static String url(String s) {
		try {
			return java.net.URLEncoder.encode(s, "UTF-8");
		} catch (Exception e) {
			return s;
		}
	}
}
