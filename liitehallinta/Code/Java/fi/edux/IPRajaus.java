package fi.edux;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import javax.faces.context.FacesContext;
import javax.faces.event.PhaseEvent;
import javax.faces.event.PhaseId;
import javax.faces.event.PhaseListener;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import lotus.domino.Database;
import lotus.domino.DocumentCollection;
import lotus.domino.Name;
import lotus.domino.Session;

/**
 * Estää tuotannon tunnuksilta tämän kannan XPage-sivut Eduxin verkon ulkopuolelta.
 *
 * Rekisteröity faces-config.xml:ssä (lifecycle / phase-listener), joten tarkistus
 * tehdään JOKAISELLE tämän kannan XPagelle (myös partial refresh, XAgentit),
 * eikä sivuille tarvitse lisätä mitään.
 *
 * Asetukset ovat Asetus-dokumenteissa (Avain / Arvo), luetaan Asetukset-luokalla:
 *
 *   iprajaus_tunnukset  Tunnukset, joita rajaus koskee. Henkilön nimi (esim.
 *                       Edux Kokoonpano), ryhmä Domino-hakemistosta (esim.
 *                       Tuotantotunnukset) tai kannan rooli (esim. [TUOTANTO]).
 *                       Useampi erotetaan ; tai , tai rivinvaihdolla.
 *   iprajaus_sallitut   Eduxin verkon osoitteet: yksittäinen IP (82.141.104.114),
 *                       alue CIDR-muodossa (192.168.10.0/24) tai etuliite (192.168.10.).
 *   iprajaus_proxy      (valinnainen) Käänteisen välityspalvelimen IP. Vain kun
 *                       pyyntö tulee tästä osoitteesta, käyttäjän IP otetaan
 *                       X-Forwarded-For-otsakkeesta.
 *
 * Jos iprajaus_tunnukset tai iprajaus_sallitut puuttuu, rajaus EI ole käytössä.
 * Näin suunnittelun voi päivittää ensin ja rajauksen kytkeä päälle dokumenteilla.
 * Palvelimen omat osoitteet (127.0.0.1, ::1) sallitaan aina.
 *
 * Asetukset pidetään muistissa 5 minuuttia. Jos lukeminen epäonnistuu, käytetään
 * edellisiä asetuksia, jotta tuotanto ei pysähdy hetkelliseen virheeseen.
 */
public class IPRajaus implements PhaseListener {

	private static final long serialVersionUID = 1L;

	private static final long VALIMUISTIN_KESTO_MS = 5 * 60 * 1000;
	private static final String ESTETTY_ATTR = "fi.edux.IPRajaus.estetty";

	private static Asetus asetus = null;
	private static long asetus_luettu = 0;
	private static String viimeisin_virhe = "";
	/** Vianetsintään: montako kertaa kuuntelija on ajettu ja mitä viimeksi tapahtui. */
	private static volatile long kuuntelija_ajot = 0;
	private static volatile String kuuntelija_viimeisin = "ei vielä ajettu";

	private static final String TARKISTETTU_ATTR = "fi.edux.IPRajaus.tarkistettu";

	public IPRajaus() {
		System.out.println("IPRajaus: kuuntelija rekisteröity (faces-config.xml)");
		System.setProperty("fi.edux.IPRajaus.luotu", String.valueOf(new java.util.Date()));
	}

	/**
	 * Kaikki vaiheet: XPagesin oma elinkaari ei välttämättä ilmoita kaikista
	 * vaiheista, joten tarkistus tehdään ensimmäisessä tapahtumassa, jonka
	 * pyyntö saa, ja estetyn pyynnön käsittely lopetetaan jokaisessa vaiheessa.
	 */
	public PhaseId getPhaseId() {
		return PhaseId.ANY_PHASE;
	}

	public void beforePhase(PhaseEvent event) {
		kasittele(event);
	}

	public void afterPhase(PhaseEvent event) {
		kasittele(event);
	}

	private void kasittele(PhaseEvent event) {
		FacesContext ctx = event.getFacesContext();
		HttpServletRequest req;
		try {
			req = (HttpServletRequest) ctx.getExternalContext().getRequest();
		} catch (Throwable e) {
			return;
		}
		if (req.getAttribute(ESTETTY_ATTR) != null) {
			ctx.responseComplete();
			return;
		}
		if (req.getAttribute(TARKISTETTU_ATTR) != null) return;
		try {
			Tulos t = tarkista(ctx);
			if (t.asetus_kesken) {
				// Asetuksia ei saatu luettua tässä vaiheessa: yritetään seuraavassa.
				kuuntelija_viimeisin = new java.util.Date() + " " + event.getPhaseId() + " asetukset kesken: " + t.virhe;
				return;
			}
			req.setAttribute(TARKISTETTU_ATTR, Boolean.TRUE);
			kuuntelija_ajot++;
			kuuntelija_viimeisin = new java.util.Date() + " " + event.getPhaseId() + " " + t.kayttaja + " " + t.ip
					+ (t.estetty ? " ESTETTY" : (t.kaytossa ? " sallittu" : " rajaus ei käytössä"));
			System.setProperty("fi.edux.IPRajaus.viimeisin", kuuntelija_viimeisin);
			if (t.estetty) {
				req.setAttribute(ESTETTY_ATTR, Boolean.TRUE);
				System.out.println("IPRajaus: ESTETTY kayttaja=" + t.kayttaja + " ip=" + t.ip
						+ " osoite=" + req.getRequestURI());
				kirjoita_estosivu(ctx, t);
			}
		} catch (Throwable e) {
			// Virhe tarkistuksessa ei saa kaataa sivua kaikilta käyttäjiltä.
			req.setAttribute(TARKISTETTU_ATTR, Boolean.TRUE);
			System.out.println("IPRajaus: VIRHE tarkistuksessa: " + e);
			kuuntelija_viimeisin = new java.util.Date() + " VIRHE: " + e;
		}
	}

	/** IPRajaus_testi.xsp: onko faces-config.xml:n kuuntelija käynnissä. */
	public static String getKuuntelijan_tila() {
		return "ajettu " + kuuntelija_ajot + " kertaa, viimeksi: " + kuuntelija_viimeisin
				+ " | JVM: luotu " + System.getProperty("fi.edux.IPRajaus.luotu", "ei koskaan")
				+ ", viimeisin " + System.getProperty("fi.edux.IPRajaus.viimeisin", "-");
	}

	// ------------------------------------------------------------------
	// Tarkistus
	// ------------------------------------------------------------------

	/** Tarkistuksen tulos, näytetään myös IPRajaus_testi.xsp-sivulla. */
	public static class Tulos implements java.io.Serializable {
		private static final long serialVersionUID = 1L;
		public boolean kaytossa;
		public boolean rajattu_tunnus;
		public boolean sallittu_ip;
		public boolean estetty;
		public String kayttaja = "";
		public String ip = "";
		public String yhteys_ip = "";
		public String x_forwarded_for = "";
		public String osuma = "";
		public List<String> nimet = new ArrayList<String>();
		public String tunnukset_asetus = "";
		public String sallitut_asetus = "";
		public String proxy_asetus = "";
		public String tietokanta = "";
		public String allekirjoittaja = "";
		public String virhe = "";
		public int asetusdokumentteja = -1;
		boolean asetus_kesken = false;

		public boolean isKaytossa() { return kaytossa; }
		public boolean isRajattu_tunnus() { return rajattu_tunnus; }
		public boolean isSallittu_ip() { return sallittu_ip; }
		public boolean isEstetty() { return estetty; }
		public String getKayttaja() { return kayttaja; }
		public String getIp() { return ip; }
		public String getYhteys_ip() { return yhteys_ip; }
		public String getX_forwarded_for() { return x_forwarded_for; }
		public String getOsuma() { return osuma; }
		public String getNimet() { return yhdista(nimet); }
		public String getTunnukset_asetus() { return tunnukset_asetus; }
		public String getSallitut_asetus() { return sallitut_asetus; }
		public String getProxy_asetus() { return proxy_asetus; }
		public String getTietokanta() { return tietokanta; }
		public String getAllekirjoittaja() { return allekirjoittaja; }
		public String getVirhe() { return virhe; }
		public int getAsetusdokumentteja() { return asetusdokumentteja; }
	}

	/** Testisivulle: tarkistaa nykyisen käyttäjän ja lukee asetukset uudelleen. */
	public static Tulos tarkista_nyt() throws Exception {
		synchronized (IPRajaus.class) {
			asetus_luettu = 0;
		}
		Asetukset.tyhjenna_valimuisti();
		FacesContext ctx = FacesContext.getCurrentInstance();
		Tulos t = tarkista(ctx);
		t.virhe = viimeisin_virhe;
		// Vianetsintää varten: missä kannassa ollaan ja mitä allekirjoittaja näkee.
		try {
			Database db = (Database) ctx.getApplication().getVariableResolver().resolveVariable(ctx, "database");
			t.tietokanta = db.getTitle() + " (" + db.getServer() + " !! " + db.getFilePath() + ")";
			Session signer = (Session) ctx.getApplication().getVariableResolver().resolveVariable(ctx, "sessionAsSigner");
			t.allekirjoittaja = signer.getEffectiveUserName();
			Database sdb = signer.getDatabase(db.getServer(), db.getFilePath());
			DocumentCollection dc = sdb.search("@Begins(@LowerCase(@Trim(@Text(Avain))); \"iprajaus_\")");
			t.asetusdokumentteja = dc.getCount();
			dc.recycle();
			sdb.recycle();
		} catch (Throwable e) {
			t.virhe = (t.virhe.length() > 0 ? t.virhe + " / " : "") + "Diagnostiikka: " + e;
		}
		return t;
	}

	static Tulos tarkista(FacesContext ctx) throws Exception {
		Tulos t = new Tulos();
		HttpServletRequest req = (HttpServletRequest) ctx.getExternalContext().getRequest();
		Asetus a = hae_asetus(ctx);
		if (a == null) {
			t.asetus_kesken = true;
			t.virhe = viimeisin_virhe;
			return t;
		}

		t.tunnukset_asetus = a.tunnukset_teksti;
		t.sallitut_asetus = a.sallitut_teksti;
		t.proxy_asetus = a.proxy_teksti;
		t.kaytossa = !a.tunnukset.isEmpty() && !a.sallitut.isEmpty();

		t.yhteys_ip = siisti_ip(req.getRemoteAddr());
		String xff = req.getHeader("X-Forwarded-For");
		t.x_forwarded_for = xff == null ? "" : xff;
		t.ip = t.yhteys_ip;
		if (xff != null && xff.trim().length() > 0 && ip_listalla(t.yhteys_ip, a.proxyt) != null) {
			// Luotettu välityspalvelin: käyttäjän IP on sen lisäämä viimeinen osoite.
			String[] osat = xff.split(",");
			t.ip = siisti_ip(osat[osat.length - 1]);
		}

		Session session = (Session) ctx.getApplication().getVariableResolver().resolveVariable(ctx, "session");
		Database db = (Database) ctx.getApplication().getVariableResolver().resolveVariable(ctx, "database");
		String kayttaja = session.getEffectiveUserName();
		t.kayttaja = kayttaja == null ? "" : kayttaja;
		t.nimet = kayttajan_nimet(session, db, kayttaja);

		if (!t.kaytossa || "anonymous".equalsIgnoreCase(t.kayttaja)) {
			t.sallittu_ip = true;
			return t;
		}

		for (String n : t.nimet) {
			if (a.tunnukset.contains(n.toLowerCase())) {
				t.rajattu_tunnus = true;
				t.osuma = n;
				break;
			}
		}

		t.sallittu_ip = on_paikallinen(t.ip) || ip_listalla(t.ip, a.sallitut) != null;
		t.estetty = t.rajattu_tunnus && !t.sallittu_ip;
		return t;
	}

	/** Käyttäjän nimi eri muodoissa + ryhmät + kannan roolit. */
	private static List<String> kayttajan_nimet(Session session, Database db, String kayttaja) {
		List<String> nimet = new ArrayList<String>();
		if (kayttaja == null || kayttaja.length() == 0) return nimet;
		lisaa(nimet, kayttaja);
		try {
			Name n = session.createName(kayttaja);
			lisaa(nimet, n.getAbbreviated());
			lisaa(nimet, n.getCommon());
			n.recycle();
		} catch (Throwable e) {
			// ei haittaa
		}
		try {
			Vector<?> ryhmat = session.getUserGroupNameList();
			if (ryhmat != null) {
				for (Object o : ryhmat) {
					if (o instanceof Name) {
						Name r = (Name) o;
						lisaa(nimet, r.getAbbreviated());
						lisaa(nimet, r.getCommon());
					} else if (o != null) {
						lisaa(nimet, o.toString());
					}
				}
			}
		} catch (Throwable e) {
			System.out.println("IPRajaus: ryhmien haku epäonnistui: " + e);
		}
		try {
			Vector<?> roolit = db.queryAccessRoles(kayttaja);
			if (roolit != null) {
				for (Object o : roolit) {
					if (o != null) lisaa(nimet, o.toString());
				}
			}
		} catch (Throwable e) {
			System.out.println("IPRajaus: roolien haku epäonnistui: " + e);
		}
		return nimet;
	}

	private static void lisaa(List<String> lista, String s) {
		if (s == null) return;
		s = s.trim();
		if (s.length() > 0 && !lista.contains(s)) lista.add(s);
	}

	// ------------------------------------------------------------------
	// Asetukset
	// ------------------------------------------------------------------

	private static class Asetus {
		Set<String> tunnukset = new HashSet<String>();
		List<String> sallitut = new ArrayList<String>();
		List<String> proxyt = new ArrayList<String>();
		String tunnukset_teksti = "";
		String sallitut_teksti = "";
		String proxy_teksti = "";
	}

	/** Palauttaa asetukset tai null, jos niitä ei saatu luettua eikä aiempia ole. */
	private static synchronized Asetus hae_asetus(FacesContext ctx) {
		long nyt = System.currentTimeMillis();
		if (asetus != null && nyt - asetus_luettu < VALIMUISTIN_KESTO_MS) {
			return asetus;
		}
		try {
			Asetus a = new Asetus();
			a.tunnukset_teksti = lue(ctx, "iprajaus_tunnukset");
			a.sallitut_teksti = lue(ctx, "iprajaus_sallitut");
			a.proxy_teksti = lue(ctx, "iprajaus_proxy");
			for (String s : pilko(a.tunnukset_teksti)) a.tunnukset.add(s.toLowerCase());
			a.sallitut = pilko(a.sallitut_teksti);
			a.proxyt = pilko(a.proxy_teksti);
			asetus = a;
			asetus_luettu = nyt;
			viimeisin_virhe = "";
		} catch (Throwable e) {
			System.out.println("IPRajaus: asetusten luku epäonnistui: " + e);
			viimeisin_virhe = e.toString();
			// Käytetään edellisiä asetuksia, jos niitä on; yritetään uudelleen seuraavalla pyynnöllä.
		}
		return asetus;
	}

	/**
	 * Lukee asetuksen allekirjoittajan oikeuksilla (Asetukset-luokka). Jos se ei
	 * onnistu (esim. sivua ei vielä tunneta pyynnön alussa), luetaan käyttäjän omilla
	 * oikeuksilla: iprajaus_-dokumenteissa ei ole Lukijat-rajausta.
	 */
	private static String lue(FacesContext ctx, String avain) throws Exception {
		try {
			return tyhja_jos_null(Asetukset.hae_valinnainen(avain));
		} catch (Throwable e) {
			Database db = (Database) ctx.getApplication().getVariableResolver().resolveVariable(ctx, "database");
			DocumentCollection dc = db.search("@LowerCase(@Trim(@Text(Avain))) = \"" + avain + "\"");
			try {
				lotus.domino.Document doc = dc.getFirstDocument();
				if (doc == null) return "";
				String arvo = doc.getItemValueString("Arvo");
				doc.recycle();
				return arvo == null ? "" : arvo.trim();
			} finally {
				dc.recycle();
			}
		}
	}

	private static List<String> pilko(String teksti) {
		List<String> tulos = new ArrayList<String>();
		if (teksti == null) return tulos;
		for (String s : teksti.split("[;,\\r\\n]+")) {
			s = s.trim();
			if (s.length() > 0) tulos.add(s);
		}
		return tulos;
	}

	private static String tyhja_jos_null(String s) {
		return s == null ? "" : s;
	}

	private static String yhdista(List<String> lista) {
		StringBuilder sb = new StringBuilder();
		for (String s : lista) {
			if (sb.length() > 0) sb.append("; ");
			sb.append(s);
		}
		return sb.toString();
	}

	// ------------------------------------------------------------------
	// IP-vertailu
	// ------------------------------------------------------------------

	private static String siisti_ip(String ip) {
		if (ip == null) return "";
		ip = ip.trim();
		if (ip.startsWith("[") && ip.endsWith("]")) ip = ip.substring(1, ip.length() - 1);
		// IPv4 IPv6-muodossa: ::ffff:192.168.1.5
		if (ip.toLowerCase().startsWith("::ffff:") && ip.indexOf('.') > 0) ip = ip.substring(7);
		return ip;
	}

	private static boolean on_paikallinen(String ip) {
		return ip.equals("127.0.0.1") || ip.equals("::1") || ip.equals("0:0:0:0:0:0:0:1");
	}

	/** Palauttaa listan kohdan, johon IP osuu, tai null. */
	static String ip_listalla(String ip, List<String> lista) {
		long ip_luku = ipv4_luvuksi(ip);
		for (String kohta : lista) {
			if (kohta.indexOf('/') > 0) {
				// CIDR, esim. 192.168.10.0/24
				String[] osat = kohta.split("/");
				long verkko = ipv4_luvuksi(osat[0].trim());
				int bitit;
				try {
					bitit = Integer.parseInt(osat[1].trim());
				} catch (NumberFormatException e) {
					continue;
				}
				if (ip_luku < 0 || verkko < 0 || bitit < 0 || bitit > 32) continue;
				long maski = bitit == 0 ? 0 : (0xFFFFFFFFL << (32 - bitit)) & 0xFFFFFFFFL;
				if ((ip_luku & maski) == (verkko & maski)) return kohta;
			} else if (kohta.endsWith(".")) {
				// Etuliite, esim. 192.168.10.
				if (ip.startsWith(kohta)) return kohta;
			} else if (ip.equalsIgnoreCase(kohta)) {
				return kohta;
			}
		}
		return null;
	}

	/** IPv4-osoite lukuna, tai -1 jos ei ole IPv4-osoite. */
	private static long ipv4_luvuksi(String ip) {
		String[] osat = ip.split("\\.");
		if (osat.length != 4) return -1;
		long tulos = 0;
		for (String o : osat) {
			int n;
			try {
				n = Integer.parseInt(o);
			} catch (NumberFormatException e) {
				return -1;
			}
			if (n < 0 || n > 255) return -1;
			tulos = (tulos << 8) | n;
		}
		return tulos;
	}

	// ------------------------------------------------------------------
	// Estosivu
	// ------------------------------------------------------------------

	private static void kirjoita_estosivu(FacesContext ctx, Tulos t) throws Exception {
		HttpServletResponse res = (HttpServletResponse) ctx.getExternalContext().getResponse();
		res.setStatus(HttpServletResponse.SC_FORBIDDEN);
		res.setContentType("text/html; charset=UTF-8");
		res.setHeader("Cache-Control", "no-cache, no-store");
		PrintWriter w = res.getWriter();
		w.write("<!DOCTYPE html><html lang=\"fi\"><head><meta charset=\"UTF-8\">"
				+ "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
				+ "<title>Ei käyttöoikeutta</title>"
				+ "<style>body{font-family:Arial,sans-serif;background:#f4f4f4;margin:0;padding:40px 20px;color:#222}"
				+ ".laatikko{max-width:560px;margin:0 auto;background:#fff;border-radius:8px;padding:28px 32px;"
				+ "box-shadow:0 2px 8px rgba(0,0,0,.15)}h1{font-size:22px;margin-top:0;color:#b00020}"
				+ ".pieni{color:#777;font-size:13px}a.nappi{display:inline-block;margin-top:16px;padding:10px 18px;"
				+ "background:#333;color:#fff;text-decoration:none;border-radius:4px}</style></head><body>"
				+ "<div class=\"laatikko\"><h1>Ei käyttöoikeutta tästä verkosta</h1>"
				+ "<p>Tuotannon tunnuksella voi käyttää tuotannon sivuja vain Eduxin verkossa.</p>"
				+ "<p>Jos tarvitset pääsyn muualta, kirjaudu omalla tunnuksellasi.</p>"
				+ "<a class=\"nappi\" href=\"/names.nsf?logout&amp;redirectto=/\">Kirjaudu ulos</a>"
				+ "<p class=\"pieni\">Tunnus: " + html(t.kayttaja) + "<br>IP-osoite: " + html(t.ip) + "</p>"
				+ "</div></body></html>");
		w.flush();
		ctx.responseComplete();
	}

	private static String html(String s) {
		if (s == null) return "";
		return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
	}
}
