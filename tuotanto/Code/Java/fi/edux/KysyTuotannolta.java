package fi.edux;

import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * Kysy tuotannolta: kysymys luonnollisella kielella, vastaus tuotannon
 * datasta. Claude valitsee KysyHaut-luokan hakufunktioista sopivat (tool use),
 * Java ajaa ne kayttajan oikeuksilla ja palauttaa tuloksen Claudelle.
 *
 * Vain luku. Vain [JOHTO]-roolille. Taso (nopea / tarkka / paras) valitaan
 * kysymyskohtaisesti, ks. Claude-luokka.
 */
public class KysyTuotannolta {

	/** Hakuja enintaan yhta kysymysta kohden (kierroksia). */
	private static final int MAX_KIERROKSET = 4;

	private KysyTuotannolta() {
	}

	public static class Vastaus implements java.io.Serializable {
		private static final long serialVersionUID = 1L;
		public String kysymys = "";
		public String taso = "";
		public String teksti = "";
		public final List<String> haut = new ArrayList<String>();
		public Claude.Kaytto kaytto = new Claude.Kaytto();

		public String getKysymys() { return kysymys; }
		public String getTaso() { return taso; }
		public String getTeksti() { return teksti; }
		public String getHtml() { return Muotoilu.html(teksti); }
		public String getHaut() {
			StringBuilder sb = new StringBuilder();
			for (String h : haut) sb.append(sb.length() > 0 ? "; " : "").append(h);
			return sb.length() == 0 ? "ei hakuja" : sb.toString();
		}
		public String getKuvaus() { return Claude.tason_nimi(taso) + ": " + kaytto.kuvaus(); }

		/** Seuraava tarkempi taso tai null, jos kaytettiin jo parasta. */
		public String getTarkempi_taso() {
			if (Claude.TASO_NOPEA.equals(taso)) return Claude.TASO_TARKKA;
			if (Claude.TASO_TARKKA.equals(taso)) return Claude.TASO_PARAS;
			return null;
		}
	}

	public static Vastaus kysy(String taso, String kysymys) throws Exception {
		Claude.tarkista_oikeus();
		if (kysymys == null || kysymys.trim().length() == 0) {
			throw new IllegalArgumentException("Kirjoita kysymys.");
		}
		if (kysymys.length() > 2000) {
			throw new IllegalArgumentException("Kysymys on liian pitk‰ (enint‰‰n 2000 merkki‰).");
		}
		Claude.tarkista_kuukausiraja();

		Vastaus v = new Vastaus();
		v.kysymys = kysymys.trim();
		v.taso = Claude.TASO_PARAS.equals(taso) || Claude.TASO_TARKKA.equals(taso) ? taso : Claude.TASO_NOPEA;

		JsonArray viestit = new JsonArray();
		JsonObject eka = new JsonObject();
		eka.addProperty("role", "user");
		eka.addProperty("content", v.kysymys);
		viestit.add(eka);

		try {
			for (int kierros = 0; kierros <= MAX_KIERROKSET; kierros++) {
				JsonObject pyynto = new JsonObject();
				pyynto.addProperty("max_tokens", 8000);
				pyynto.addProperty("system", ohje());
				pyynto.add("tools", KysyHaut.tyokalut());
				if (kierros == MAX_KIERROKSET) {
					// hakuraja taynna: vastataan sill‰ mita on
					JsonObject tc = new JsonObject();
					tc.addProperty("type", "none");
					pyynto.add("tool_choice", tc);
				}
				JsonObject cc = new JsonObject();
				cc.addProperty("type", "ephemeral");
				pyynto.add("cache_control", cc);
				pyynto.add("messages", viestit);

				JsonObject vastaus = Claude.laheta(v.taso, pyynto, v.kaytto);
				JsonArray sisalto = vastaus.has("content") ? vastaus.getAsJsonArray("content") : new JsonArray();
				String stop = vastaus.has("stop_reason") && !vastaus.get("stop_reason").isJsonNull()
						? vastaus.get("stop_reason").getAsString() : "";

				if (!"tool_use".equals(stop)) {
					v.teksti = Claude.teksti(vastaus);
					break;
				}

				// assistentin vastaus sellaisenaan takaisin historiaan
				JsonObject avustaja = new JsonObject();
				avustaja.addProperty("role", "assistant");
				avustaja.add("content", sisalto);
				viestit.add(avustaja);

				JsonArray tulokset = new JsonArray();
				for (JsonElement e : sisalto) {
					JsonObject lohko = e.getAsJsonObject();
					if (!"tool_use".equals(lohko.get("type").getAsString())) continue;
					String nimi = lohko.get("name").getAsString();
					JsonObject syote = lohko.has("input") && lohko.get("input").isJsonObject()
							? lohko.getAsJsonObject("input") : new JsonObject();
					v.haut.add(nimi + syote.toString());
					String tulos = KysyHaut.aja(nimi, syote);
					JsonObject tr = new JsonObject();
					tr.addProperty("type", "tool_result");
					tr.addProperty("tool_use_id", lohko.get("id").getAsString());
					tr.addProperty("content", tulos);
					if (tulos.startsWith("{\"virhe\"")) tr.addProperty("is_error", true);
					tulokset.add(tr);
				}
				JsonObject kayttaja = new JsonObject();
				kayttaja.addProperty("role", "user");
				kayttaja.add("content", tulokset);
				viestit.add(kayttaja);
			}
		} finally {
			Claude.kirjaa_loki(v.taso, v.kysymys, v.kaytto, v.getHaut());
		}
		if (v.teksti.trim().length() == 0) {
			v.teksti = "Vastausta ei saatu. Kokeile tarkempaa tasoa tai muotoile kysymys toisin.";
		}
		return v;
	}

	private static String ohje() {
		int[] nyt = KysyData.tama_viikko();
		return "Olet Kysy tuotannolta -avustaja ovitehtaan johdolle. Vastaat suomeksi, lyhyesti ja t‰sm‰llisesti.\n"
				+ "T‰n‰‰n on " + KysyData.tanaan() + ", viikko " + nyt[0] + "/" + nyt[1] + ".\n\n"
				+ "K‰yt‰ aina hakufunktioita: vastaa vain niiden palauttaman datan perusteella. Jos dataa ei ole "
				+ "tai kysymykseen ei voi vastata n‰ill‰ funktioilla, sano se suoraan ‰l‰k‰ arvaa. "
				+ "Kerro lyhyesti, mihin lukuihin vastaus perustuu, ja mainitse funktion palauttamat huomautukset (huom), "
				+ "jos ne vaikuttavat vastaukseen. Sinulla on vain lukuoikeus: et voi muuttaa, kuitata tai sarjoittaa mit‰‰n.\n\n"
				+ "K‰sitteet: tilaussarja (sarja) on ovien tuotantoer‰, esim. \"HDF 44 sarja 5\". Tuotantoviikko on viikko, "
				+ "jolla sarja tehd‰‰n, ja p‰iv‰ ma-pe. Valmiina tai lavoitettu tarkoittaa lavalle pakattua, valmista ovea. "
				+ "Rakenteet: HDF (hdf-pintaiset ulko-, v‰li- ja kerrostaso-ovet), HDF- Norja (viennin ovet), POA "
				+ "(alumiinipintaiset), Paneeli ja Muut. Tyˆvaiheet ovat esim. materiaalien vastaanotto, katkonta, maalaus, "
				+ "kokoonpano ja lavoitus. Viikko ilman vuotta tarkoittaa kuluvaa vuotta, ellei asiayhteys muuta kerro.\n\n"
				+ "Muotoilu: vastaa ensin yhdell‰ lauseella, sitten tarvittaessa lyhyt lista tai taulukko "
				+ "(markdown-taulukko | a | b |). Ei otsikoita, ei pitki‰ johdantoja. Enint‰‰n noin 25 rivi‰; "
				+ "jos rivej‰ on enemm‰n, kerro m‰‰r‰ ja n‰yt‰ t‰rkeimm‰t.";
	}
}
