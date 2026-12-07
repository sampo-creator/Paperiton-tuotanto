package fi.edux;

import java.util.HashMap;
import java.util.Map;

import javax.faces.context.FacesContext;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.Session;

/**
 * Lukee salaisia asetuksia (API-avaimet, salasanat) Asetus-dokumenteista.
 *
 * Jokainen arvo on omassa Asetus-dokumentissaan: Avain = asetuksen nimi
 * (esim. maxtech_api_key), Arvo = itse arvo. Dokumentit on suojattu
 * Lukijat-kent‰ll‰, joten ne luetaan sessionAsSignerilla (XPagesin
 * allekirjoittajan oikeuksilla). Tavallinen k‰ytt‰j‰ ei n‰e niit‰.
 *
 * Avaimet eiv‰t koskaan ole koodissa eiv‰tk‰ GitHubissa. Testi- ja
 * tuotantokannassa on kummassakin omat dokumenttinsa.
 *
 * Arvot pidet‰‰n muistissa 10 minuuttia. Jos arvoa vaihdetaan, muutos
 * tulee voimaan viimeist‰‰n 10 minuutin p‰‰st‰ tai heti, kun kutsutaan
 * tyhjenna_valimuisti().
 */
public class Asetukset {

	private static final long VALIMUISTIN_KESTO_MS = 10 * 60 * 1000;
	private static final Map<String, String> valimuisti = new HashMap<String, String>();
	private static final Map<String, Long> luettu = new HashMap<String, Long>();

	private Asetukset() {
	}

	/**
	 * Palauttaa asetuksen arvon XPagesista kutsuttaessa.
	 * Heitt‰‰ virheen, jos dokumenttia ei lˆydy tai Arvo on tyhj‰.
	 */
	public static String hae(String avain) throws Exception {
		return pakollinen(avain, hae_valinnainen(avain));
	}

	/** Kuten hae(), mutta palauttaa null, jos asetusta ei ole. */
	public static String hae_valinnainen(String avain) throws Exception {
		FacesContext ctx = FacesContext.getCurrentInstance();
		if (ctx == null) {
			throw new IllegalStateException("Asetukset.hae(\"" + avain + "\") toimii vain XPagesista. "
					+ "K‰yt‰ agentissa Asetukset.hae(tietokanta, avain).");
		}
		Session signer = (Session) ctx.getApplication().getVariableResolver().resolveVariable(ctx, "sessionAsSigner");
		Database nykyinen = (Database) ctx.getApplication().getVariableResolver().resolveVariable(ctx, "database");
		// Sama tietokanta, mutta allekirjoittajan oikeuksilla, jotta Lukijat-suojatut dokumentit n‰kyv‰t.
		Database db = signer.getDatabase(nykyinen.getServer(), nykyinen.getFilePath());
		try {
			return hae_valinnainen(db, avain);
		} finally {
			db.recycle();
		}
	}

	/**
	 * Palauttaa asetuksen arvon esim. ajastetusta agentista.
	 * asetuskanta = tietokanta, jossa Asetus-dokumentit ovat, avattuna agentin sessiolla.
	 * Agentin allekirjoittajan pit‰‰ olla dokumentin Lukijat-kent‰ss‰.
	 */
	public static String hae(Database asetuskanta, String avain) throws Exception {
		return pakollinen(avain, hae_valinnainen(asetuskanta, avain));
	}

	/** Kuten hae(Database, String), mutta palauttaa null, jos asetusta ei ole. */
	public static synchronized String hae_valinnainen(Database db, String avain) throws Exception {
		String nimi = siisti(avain);
		String valimuistin_avain = db.getServer() + "!!" + db.getFilePath() + "!!" + nimi;

		Long aika = luettu.get(valimuistin_avain);
		if (aika != null && System.currentTimeMillis() - aika.longValue() < VALIMUISTIN_KESTO_MS) {
			return valimuisti.get(valimuistin_avain);
		}

		DocumentCollection dc = null;
		try {
			// nimi sis‰lt‰‰ vain merkkej‰ a-z, 0-9 ja _, joten sen voi turvallisesti laittaa kaavaan.
			dc = db.search("@LowerCase(@Trim(@Text(Avain))) = \"" + nimi + "\"");
			if (dc.getCount() > 1) {
				throw new IllegalStateException("Asetus " + nimi + " lˆytyy useammasta dokumentista ("
						+ dc.getCount() + " kpl). Poista ylim‰‰r‰iset.");
			}
			String arvo = null;
			Document doc = dc.getFirstDocument();
			if (doc != null) {
				arvo = doc.getItemValueString("Arvo");
				arvo = arvo == null ? null : arvo.trim();
				if (arvo != null && arvo.length() == 0) arvo = null;
				doc.recycle();
			}
			valimuisti.put(valimuistin_avain, arvo);
			luettu.put(valimuistin_avain, Long.valueOf(System.currentTimeMillis()));
			return arvo;
		} finally {
			if (dc != null) dc.recycle();
		}
	}

	/** Tyhjent‰‰ v‰limuistin, esim. kun avain on vaihdettu. */
	public static synchronized void tyhjenna_valimuisti() {
		valimuisti.clear();
		luettu.clear();
	}

	/**
	 * Kertoo admin-sivulle, mitk‰ asetukset lˆytyv‰t, n‰ytt‰m‰tt‰ arvoja.
	 * Esim. tarkista("maxtech_api_key") -> "maxtech_api_key: OK (32 merkki‰)".
	 */
	public static String tarkista(String avain) {
		try {
			tyhjenna_valimuisti();
			String arvo = hae_valinnainen(avain);
			return arvo == null ? avain + ": PUUTTUU" : avain + ": OK (" + arvo.length() + " merkki‰)";
		} catch (Throwable e) {
			return avain + ": VIRHE " + e.getMessage();
		}
	}

	private static String siisti(String avain) {
		String nimi = avain == null ? "" : avain.trim().toLowerCase();
		if (!nimi.matches("[a-z0-9_]+")) {
			throw new IllegalArgumentException("Virheellinen asetuksen nimi: " + avain);
		}
		return nimi;
	}

	private static String pakollinen(String avain, String arvo) {
		if (arvo == null) {
			throw new IllegalStateException("Asetus puuttuu tai sen Arvo on tyhj‰: " + avain
					+ ". Luo Asetus-dokumentti (Avain = " + avain + ") ja tarkista, ett‰ "
					+ "XPagesin allekirjoittaja on sen Lukijat-kent‰ss‰.");
		}
		return arvo;
	}
}
