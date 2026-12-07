package fi.edux;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.HashMap;
import java.util.Map;

import javax.faces.context.FacesContext;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.Session;

/**
 * Muodostaa MySQL-yhteyden asetusdokumentin tiedoilla.
 *
 * Jokainen tieto on omassa asetusdokumentissaan (Avain + Arvo):
 *   mysql_user, mysql_password, mysql_host, mysql_port, mysql_database
 * Dokumentit haetaan Avain-kentän perusteella, joten AsetusID:tä ei tarvita.
 * Ne on suojattu Lukijat-kentällä, joten ne luetaan sessionAsSignerilla
 * (XPagesin allekirjoittajan oikeuksilla). Testi- ja tuotantokannassa
 * on kummassakin omat dokumenttinsa omilla arvoillaan.
 */
public class MySQLYhteys {

	/** Avain-kentän etuliite, jolla MySQL-asetukset tunnistetaan. */
	private static final String ETULIITE = "mysql_";

	/** Asetukset luetaan kerran ja pidetään muistissa 10 minuuttia. */
	private static final long VALIMUISTIN_KESTO_MS = 10 * 60 * 1000;
	private static final Map<String, Map<String, String>> valimuisti = new HashMap<String, Map<String, String>>();
	private static final Map<String, Long> luettu = new HashMap<String, Long>();

	private MySQLYhteys() {
	}

	/** Avaa uuden yhteyden. Kutsuja sulkee yhteyden (yhteys.close()). */
	public static Connection avaa() throws Exception {
		return avaa_asetuksilla(hae_asetukset());
	}

	/**
	 * Avaa yhteyden ajastetusta agentista tai muusta paikasta, jossa XPages-kontekstia ei ole.
	 * asetuskanta = tietokanta, jossa mysql_-asetusdokumentit ovat, avattuna agentin sessiolla.
	 * Agentin allekirjoittajan pitää olla dokumenttien Lukijat-kentässä.
	 */
	public static Connection avaa(Database asetuskanta) throws Exception {
		return avaa_asetuksilla(hae_asetukset(asetuskanta));
	}

	private static Connection avaa_asetuksilla(Map<String, String> a) throws Exception {
		String host = pakollinen(a, "host");
		String port = a.containsKey("port") ? a.get("port") : "3306";
		String database = pakollinen(a, "database");
		String url = "jdbc:mysql://" + host + ":" + port + "/" + database;

		Class.forName("com.mysql.jdbc.Driver");
		// Käyttäjä ja salasana erillisinä parametreina, ei URL:ssa:
		// erikoismerkit eivät riko osoitetta eikä salasana päädy lokeihin.
		return DriverManager.getConnection(url, pakollinen(a, "user"), pakollinen(a, "password"));
	}

	/**
	 * Testaa yhteyden ja palauttaa tuloksen tekstinä. Ei kirjoita mitään tietokantaan
	 * eikä näytä salasanaa. Tyhjentää välimuistin ensin, jotta muutetut asetukset luetaan heti.
	 */
	public static String testaa_yhteys() {
		Connection yhteys = null;
		try {
			tyhjenna_valimuisti();
			Map<String, String> a = hae_asetukset();
			yhteys = avaa();
			java.sql.DatabaseMetaData md = yhteys.getMetaData();
			return "Yhteys OK: " + a.get("user") + "@" + a.get("host") + "/" + a.get("database")
					+ " (MySQL " + md.getDatabaseProductVersion() + ")";
		} catch (Throwable e) {
			return "Yhteys epäonnistui: " + e.getClass().getSimpleName() + ": " + e.getMessage();
		} finally {
			if (yhteys != null) {
				try { yhteys.close(); } catch (Exception ignore) { }
			}
		}
	}

	/** Tyhjentää välimuistin, esim. kun salasana on vaihdettu. */
	public static synchronized void tyhjenna_valimuisti() {
		valimuisti.clear();
		luettu.clear();
	}

	private static synchronized Map<String, String> hae_asetukset() throws Exception {
		FacesContext ctx = FacesContext.getCurrentInstance();
		Session signer = (Session) ctx.getApplication().getVariableResolver().resolveVariable(ctx, "sessionAsSigner");
		Database nykyinen = (Database) ctx.getApplication().getVariableResolver().resolveVariable(ctx, "database");
		// Sama tietokanta, mutta allekirjoittajan oikeuksilla, jotta Lukijat-suojatut dokumentit näkyvät.
		Database db = signer.getDatabase(nykyinen.getServer(), nykyinen.getFilePath());
		try {
			return hae_asetukset(db);
		} finally {
			db.recycle();
		}
	}

	private static synchronized Map<String, String> hae_asetukset(Database db) throws Exception {
		String avain = db.getServer() + "!!" + db.getFilePath();

		Long aika = luettu.get(avain);
		if (aika != null && System.currentTimeMillis() - aika.longValue() < VALIMUISTIN_KESTO_MS) {
			return valimuisti.get(avain);
		}

		DocumentCollection dc = null;
		try {
			dc = db.search("@Begins(@LowerCase(@Trim(@Text(Avain))); \"" + ETULIITE + "\")");
			Map<String, String> tulos = new HashMap<String, String>();
			Document doc = dc.getFirstDocument();
			while (doc != null) {
				String nimi = doc.getItemValueString("Avain").trim().toLowerCase().substring(ETULIITE.length());
				String arvo = doc.getItemValueString("Arvo").trim();
				if (tulos.containsKey(nimi)) {
					doc.recycle();
					throw new IllegalStateException("MySQL-asetus " + ETULIITE + nimi + " löytyy useammasta dokumentista.");
				}
				tulos.put(nimi, arvo);
				Document seuraava = dc.getNextDocument(doc);
				doc.recycle();
				doc = seuraava;
			}
			if (tulos.isEmpty()) {
				throw new IllegalStateException("MySQL-asetusdokumentteja (Avain " + ETULIITE + "...) ei löydy. "
						+ "Tarkista, että ne ovat olemassa ja että XPagesin allekirjoittaja on Lukijat-kentässä.");
			}
			valimuisti.put(avain, tulos);
			luettu.put(avain, Long.valueOf(System.currentTimeMillis()));
			return tulos;
		} finally {
			if (dc != null) dc.recycle();
		}
	}

	private static String pakollinen(Map<String, String> a, String nimi) {
		String arvo = a.get(nimi);
		if (arvo == null || arvo.length() == 0) {
			throw new IllegalStateException("MySQL-asetus puuttuu tai sen Arvo on tyhjä: " + ETULIITE + nimi
					+ ". Löydetyt: " + a.keySet());
		}
		return arvo;
	}
}
