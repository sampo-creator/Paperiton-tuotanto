package fi.edux;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Vector;

import javax.faces.context.FacesContext;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.Item;
import lotus.domino.Session;

/**
 * Yhteys Clauden rajapintaan (api.anthropic.com) palvelimelta.
 *
 * Kayttaja valitsee tason jokaiselle kysymykselle:
 *   nopea  = Claude Haiku 5.5  (halvin, oletus)
 *   tarkka = Claude Sonnet 5.5
 *   paras  = Claude Opus 5.5   (kallein)
 * Tason mallin voi vaihtaa Asetus-dokumentilla claude_malli_nopea /
 * claude_malli_tarkka / claude_malli_paras ilman koodimuutosta.
 *
 * Asetus-dokumentit (Lukijat-suojattu, prefix claude_):
 *   claude_api_key        pakollinen, Anthropic Consolesta
 *   claude_kuukausiraja   valinnainen, dollareina, oletus 10
 *
 * Jokainen kysymys kirjataan KysyLoki-dokumenttiin (kuka, taso, tokenit,
 * hinta). Kuukauden yhteishinta lasketaan niista, ja kun raja tayttyy,
 * uusia kysymyksiä ei lähetetä ennen seuraavaa kuukautta.
 *
 * Kutsu tehdaan HttpURLConnection + Gson -yhdistelmalla kuten Unifaun.java,
 * koska Domino 11:n Java 8 -ymparistoon ei tarvitse silloin lisata uusia
 * kirjastoja.
 */
public class Claude {

	public static final String TASO_NOPEA = "nopea";
	public static final String TASO_TARKKA = "tarkka";
	public static final String TASO_PARAS = "paras";

	public static final String VAADITTU_ROOLI = "[JOHTO]";

	private static final String OSOITE = "https://api.anthropic.com/v1/messages";
	private static final String API_VERSIO = "2023-06-01";
	private static final String FALLBACK_BETA = "server-side-fallback-2026-07-01";
	private static final double OLETUS_KUUKAUSIRAJA_USD = 10.0;
	private static final String LOKI_LOMAKE = "KysyLoki";

	/** Hinnat dollareina miljoonaa tokenia kohden: syote, tuloste. Listahinnat 11/2026. */
	private static final Map<String, double[]> HINNAT = new LinkedHashMap<String, double[]>();
	static {
		HINNAT.put("claude-haiku-5-5", new double[] { 0.10, 0.50 });
		HINNAT.put("claude-sonnet-5-5", new double[] { 2.00, 10.00 });
		HINNAT.put("claude-opus-5-5", new double[] { 4.00, 20.00 });
	}

	private Claude() {
	}

	/** Tason nimi kayttoliittymaan. */
	public static String tason_nimi(String taso) {
		String t = siisti_taso(taso);
		if (TASO_PARAS.equals(t)) return "Paras (Opus)";
		if (TASO_TARKKA.equals(t)) return "Tarkka (Sonnet)";
		return "Nopea (Haiku)";
	}

	/** Palauttaa tason mallin: Asetus claude_malli_<taso> tai oletus. */
	public static String malli(String taso) throws Exception {
		String t = siisti_taso(taso);
		String asetus = Asetukset.hae_valinnainen("claude_malli_" + t);
		if (asetus != null) return asetus;
		if (TASO_PARAS.equals(t)) return "claude-opus-5-5";
		if (TASO_TARKKA.equals(t)) return "claude-sonnet-5-5";
		return "claude-haiku-5-5";
	}

	/** Kayttoa yhden kysymyksen ajalta (voi sisaltaa useita API-kutsuja). */
	public static class Kaytto implements java.io.Serializable {
		private static final long serialVersionUID = 1L;
		public String malli = "";
		public long syote = 0;
		public long valimuistista = 0;
		public long valimuistiin = 0;
		public long tuloste = 0;
		public int kutsuja = 0;
		public long kesto_ms = 0;

		public double hinta_usd() {
			double[] h = HINNAT.get(malli);
			if (h == null) h = new double[] { 4.00, 20.00 }; // tuntematon malli: arvioidaan ylakanttiin
			double milj = 1000000.0;
			return syote * h[0] / milj
					+ valimuistista * h[0] * 0.1 / milj
					+ valimuistiin * h[0] * 1.25 / milj
					+ tuloste * h[1] / milj;
		}

		public long syote_yhteensa() {
			return syote + valimuistista + valimuistiin;
		}

		public String kuvaus() {
			return String.format(java.util.Locale.ROOT, "%s, %d kutsu(a), %d syote- ja %d tulostetokenia, %.4f $, %.1f s",
					malli, kutsuja, syote_yhteensa(), tuloste, hinta_usd(), kesto_ms / 1000.0);
		}
	}

	/** Vastaus yksinkertaiseen kysymykseen (testisivu). */
	public static class Vastaus implements java.io.Serializable {
		private static final long serialVersionUID = 1L;
		public String teksti = "";
		public String taso = "";
		public Kaytto kaytto = new Kaytto();

		public String getTeksti() { return teksti; }
		public String getTaso() { return taso; }
		public String getKuvaus() { return tason_nimi(taso) + ": " + kaytto.kuvaus(); }
	}

	/**
	 * Lahettaa yhden kysymyksen ilman hakufunktioita. Testisivua varten.
	 * Tarkistaa roolin ja kuukausirajan ja kirjaa lokin.
	 */
	public static Vastaus kysy(String taso, String kysymys) throws Exception {
		tarkista_oikeus();
		if (kysymys == null || kysymys.trim().length() == 0) {
			throw new IllegalArgumentException("Kirjoita kysymys.");
		}
		tarkista_kuukausiraja();

		Vastaus v = new Vastaus();
		v.taso = siisti_taso(taso);

		JsonObject pyynto = new JsonObject();
		pyynto.addProperty("max_tokens", 4000);
		pyynto.addProperty("system", "Vastaat suomeksi, lyhyesti ja asiallisesti. Kayttaja on ovitehtaan johdossa.");
		JsonArray viestit = new JsonArray();
		JsonObject viesti = new JsonObject();
		viesti.addProperty("role", "user");
		viesti.addProperty("content", kysymys.trim());
		viestit.add(viesti);
		pyynto.add("messages", viestit);

		JsonObject vastaus = laheta(v.taso, pyynto, v.kaytto);
		v.teksti = teksti(vastaus);
		kirjaa_loki(v.taso, kysymys, v.kaytto, "");
		return v;
	}

	/**
	 * Lahettaa valmiin Messages API -pyynnon (ilman model-kenttaa) ja palauttaa vastauksen.
	 * Lisaa tokenit ja hinnan kayttoon. Ei tarkista roolia eika kirjaa lokia:
	 * kutsujan pitaa tehda ne (kysy() tai tulevan vaiheen hakusilmukka).
	 */
	public static JsonObject laheta(String taso, JsonObject pyynto, Kaytto kaytto) throws Exception {
		String malli = malli(taso);
		pyynto.addProperty("model", malli);
		if (!pyynto.has("output_config")) {
			JsonObject oc = new JsonObject();
			oc.addProperty("effort", "low");
			pyynto.add("output_config", oc);
		}
		boolean fallback = malli.startsWith("claude-sonnet-5-5") || malli.startsWith("claude-opus-5-5");
		if (fallback && !pyynto.has("fallbacks")) {
			// Jos turvaluokittelija hylkaa pyynnon, Anthropic ajaa sen automaattisesti toisella mallilla.
			pyynto.addProperty("fallbacks", "default");
		}

		long alku = System.currentTimeMillis();
		HttpURLConnection yhteys = (HttpURLConnection) new URL(OSOITE).openConnection();
		yhteys.setRequestMethod("POST");
		yhteys.setConnectTimeout(15000);
		yhteys.setReadTimeout(90000);
		yhteys.setDoOutput(true);
		yhteys.setRequestProperty("content-type", "application/json; charset=utf-8");
		yhteys.setRequestProperty("x-api-key", Asetukset.hae("claude_api_key"));
		yhteys.setRequestProperty("anthropic-version", API_VERSIO);
		if (fallback) yhteys.setRequestProperty("anthropic-beta", FALLBACK_BETA);

		byte[] runko = pyynto.toString().getBytes("UTF-8");
		OutputStream os = yhteys.getOutputStream();
		try {
			os.write(runko);
		} finally {
			os.close();
		}

		int koodi = yhteys.getResponseCode();
		InputStream is = koodi >= 400 ? yhteys.getErrorStream() : yhteys.getInputStream();
		String vastausteksti = lue(is);
		yhteys.disconnect();
		kaytto.kesto_ms += System.currentTimeMillis() - alku;
		kaytto.kutsuja++;
		kaytto.malli = malli;

		if (koodi >= 400) {
			throw new Exception("Claude-rajapinta palautti virheen " + koodi + ": " + virheviesti(vastausteksti));
		}
		JsonObject vastaus = new JsonParser().parse(vastausteksti).getAsJsonObject();
		lisaa_kaytto(vastaus, kaytto);

		String stop = merkkijono(vastaus, "stop_reason");
		if ("refusal".equals(stop)) {
			throw new Exception("Claude kieltaytyi vastaamasta tahan kysymykseen. Muotoile kysymys toisin.");
		}
		return vastaus;
	}

	/** Yhdistaa vastauksen tekstilohkot. */
	public static String teksti(JsonObject vastaus) {
		StringBuilder sb = new StringBuilder();
		JsonArray sisalto = vastaus.has("content") ? vastaus.getAsJsonArray("content") : new JsonArray();
		for (JsonElement e : sisalto) {
			JsonObject lohko = e.getAsJsonObject();
			if ("text".equals(merkkijono(lohko, "type"))) {
				if (sb.length() > 0) sb.append("\n");
				sb.append(merkkijono(lohko, "text"));
			}
		}
		if ("max_tokens".equals(merkkijono(vastaus, "stop_reason"))) {
			sb.append("\n\n(Vastaus katkesi pituusrajaan.)");
		}
		return sb.toString();
	}

	/** Heittaa virheen, jos kayttajalla ei ole [JOHTO]-roolia tassa kannassa. */
	public static void tarkista_oikeus() throws Exception {
		FacesContext ctx = FacesContext.getCurrentInstance();
		Session s = (Session) ctx.getApplication().getVariableResolver().resolveVariable(ctx, "session");
		Database db = (Database) ctx.getApplication().getVariableResolver().resolveVariable(ctx, "database");
		Vector<?> roolit = db.queryAccessRoles(s.getEffectiveUserName());
		if (roolit == null || !roolit.contains(VAADITTU_ROOLI)) {
			throw new SecurityException("Kysy tuotannolta vaatii roolin " + VAADITTU_ROOLI + ".");
		}
	}

	/** Kuluvan kuukauden yhteishinta dollareina KysyLoki-dokumenteista. */
	public static double kuukauden_kaytto_usd() throws Exception {
		Database db = allekirjoittajan_kanta();
		DocumentCollection dc = db.search("Form = \"" + LOKI_LOMAKE + "\" & Kuukausi = \"" + kuukausi() + "\"");
		double summa = 0;
		Document doc = dc.getFirstDocument();
		while (doc != null) {
			summa += doc.getItemValueDouble("HintaUSD");
			Document seuraava = dc.getNextDocument(doc);
			doc.recycle();
			doc = seuraava;
		}
		dc.recycle();
		return summa;
	}

	public static double kuukausiraja_usd() throws Exception {
		String arvo = Asetukset.hae_valinnainen("claude_kuukausiraja");
		if (arvo == null) return OLETUS_KUUKAUSIRAJA_USD;
		return Double.parseDouble(arvo.replace(',', '.').replace("$", "").trim());
	}

	/** Teksti kayttoliittymaan, esim. "Tassa kuussa kaytetty 0,42 $ / 10,00 $". */
	public static String kuukauden_tilanne() {
		try {
			return String.format("Tässä kuussa käytetty %.2f $ / %.2f $", kuukauden_kaytto_usd(), kuukausiraja_usd());
		} catch (Throwable e) {
			return "Kuukauden käyttöä ei voitu lukea: " + e.getMessage();
		}
	}

	private static void tarkista_kuukausiraja() throws Exception {
		double kaytetty = kuukauden_kaytto_usd();
		double raja = kuukausiraja_usd();
		if (kaytetty >= raja) {
			throw new Exception(String.format("Kuukauden raja %.2f $ on käytetty (%.2f $). "
					+ "Rajaa voi nostaa Asetus-dokumentista claude_kuukausiraja.", raja, kaytetty));
		}
	}

	/**
	 * Kirjaa kysymyksen KysyLoki-dokumenttiin allekirjoittajan oikeuksilla,
	 * jotta kayttaja ei tarvitse luontioikeutta. Lukijat: [ADMIN], [JOHTO], palvelimet.
	 */
	public static void kirjaa_loki(String taso, String kysymys, Kaytto kaytto, String haut) {
		try {
			FacesContext ctx = FacesContext.getCurrentInstance();
			Session s = (Session) ctx.getApplication().getVariableResolver().resolveVariable(ctx, "session");
			Database db = allekirjoittajan_kanta();
			Document doc = db.createDocument();
			doc.replaceItemValue("Form", LOKI_LOMAKE);
			doc.replaceItemValue("Kayttaja", s.getEffectiveUserName());
			doc.replaceItemValue("Aika", s.createDateTime(new Date()));
			doc.replaceItemValue("Kuukausi", kuukausi());
			doc.replaceItemValue("Taso", siisti_taso(taso));
			doc.replaceItemValue("Malli", kaytto.malli);
			doc.replaceItemValue("Kysymys", lyhenna(kysymys, 1000));
			doc.replaceItemValue("Haut", lyhenna(haut, 2000));
			doc.replaceItemValue("Kutsuja", Integer.valueOf(kaytto.kutsuja));
			doc.replaceItemValue("Syotetokenit", Double.valueOf(kaytto.syote_yhteensa()));
			doc.replaceItemValue("Tulostetokenit", Double.valueOf(kaytto.tuloste));
			doc.replaceItemValue("HintaUSD", Double.valueOf(kaytto.hinta_usd()));
			doc.replaceItemValue("KestoS", Double.valueOf(kaytto.kesto_ms / 1000.0));
			Vector<String> lukijat = new Vector<String>();
			lukijat.add("[ADMIN]");
			lukijat.add(VAADITTU_ROOLI);
			lukijat.add("LocalDomainServers");
			Item item = doc.replaceItemValue("Lukijat", lukijat);
			item.setReaders(true);
			doc.save(true, false);
			doc.recycle();
		} catch (Throwable e) {
			System.out.println("Claude.kirjaa_loki: " + e);
		}
	}

	// ---- apurit ----

	private static Database allekirjoittajan_kanta() throws Exception {
		FacesContext ctx = FacesContext.getCurrentInstance();
		Session signer = (Session) ctx.getApplication().getVariableResolver().resolveVariable(ctx, "sessionAsSigner");
		Database nykyinen = (Database) ctx.getApplication().getVariableResolver().resolveVariable(ctx, "database");
		return signer.getDatabase(nykyinen.getServer(), nykyinen.getFilePath());
	}

	private static void lisaa_kaytto(JsonObject vastaus, Kaytto k) {
		if (!vastaus.has("usage") || !vastaus.get("usage").isJsonObject()) return;
		JsonObject u = vastaus.getAsJsonObject("usage");
		k.syote += luku(u, "input_tokens");
		k.valimuistista += luku(u, "cache_read_input_tokens");
		k.valimuistiin += luku(u, "cache_creation_input_tokens");
		k.tuloste += luku(u, "output_tokens");
	}

	private static long luku(JsonObject o, String kentta) {
		JsonElement e = o.get(kentta);
		return e == null || e.isJsonNull() || !e.isJsonPrimitive() ? 0 : e.getAsLong();
	}

	private static String merkkijono(JsonObject o, String kentta) {
		JsonElement e = o.get(kentta);
		return e == null || e.isJsonNull() || !e.isJsonPrimitive() ? "" : e.getAsString();
	}

	private static String virheviesti(String runko) {
		try {
			JsonObject o = new JsonParser().parse(runko).getAsJsonObject();
			JsonObject err = o.getAsJsonObject("error");
			return merkkijono(err, "type") + " - " + merkkijono(err, "message");
		} catch (Throwable e) {
			return lyhenna(runko, 300);
		}
	}

	private static String lue(InputStream is) throws Exception {
		if (is == null) return "";
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		byte[] puskuri = new byte[8192];
		int n;
		try {
			while ((n = is.read(puskuri)) > 0) out.write(puskuri, 0, n);
		} finally {
			is.close();
		}
		return new String(out.toByteArray(), "UTF-8");
	}

	private static String siisti_taso(String taso) {
		String t = taso == null ? "" : taso.trim().toLowerCase();
		if (TASO_PARAS.equals(t) || TASO_TARKKA.equals(t)) return t;
		return TASO_NOPEA;
	}

	private static String kuukausi() {
		return new SimpleDateFormat("yyyy-MM").format(new Date());
	}

	private static String lyhenna(String s, int max) {
		if (s == null) return "";
		return s.length() <= max ? s : s.substring(0, max) + "...";
	}
}
