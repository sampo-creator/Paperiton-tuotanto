package fi.edux;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.Session;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;

import fi.edux.KysyData.Ovi;
import fi.edux.KysyData.Sarja;
import fi.edux.KysyData.Tilaus;

/**
 * Kysy tuotannolta: hakufunktiot, joita Claude saa kutsua. VAIN LUKU.
 *
 * Jokainen funktio palauttaa tiiviin JSONin, johon on valittu kentta
 * kerrallaan vain tarvittavat tiedot. Hintoja, yhteyshenkiloita, osoitteita
 * tai tuntikirjauksia ei palauteta.
 */
public class KysyHaut {

	private static final int MAX_RIVIT = 100;

	private KysyHaut() {
	}

	// ------------------------------------------------------------------
	// Funktioiden kuvaukset Claudelle
	// ------------------------------------------------------------------

	public static JsonArray tyokalut() {
		JsonArray t = new JsonArray();
		t.add(tyokalu("viikon_sarjat",
				"Tuotantoviikon tilaussarjat päivittäin: sarjan nimi, tuotantopäivä, ovimäärät rakenteittain, "
						+ "valmiina (lavoitettu) kpl, kiireellisyys, onko viikko lukittu, tilausnumerot, "
						+ "aikaisin luvattu päivä ja sakkokohde. Käytä kun kysytään viikon tuotantoa tai sarjoja.",
				viikko_vuosi_parametrit(true)));
		t.add(tyokalu("myohassa",
				"Keskeneräiset sarjat, jotka ovat myöhässä tai uhkaavat myöhästyä: luvattu päivä ohitettu, "
						+ "tuotantopäivä luvatun päivän jälkeen, toimitusviikko ohitettu tai tuotantoviikko mennyt "
						+ "ja sarja kesken. Viikko on valinnainen: ilman sitä palautetaan kaikki.",
				viikko_vuosi_parametrit(false)));
		JsonObject sarjaparam = parametrit();
		lisaa(sarjaparam, "sarja", "string", "Sarjan nimi tai sen osa, esim. \"HDF 44 sarja 5\"", true);
		t.add(tyokalu("sarjan_tilanne",
				"Yhden sarjan tilanne työvaiheittain: montako kappaletta kussakin työvaiheessa on aloitettu "
						+ "ja valmiina, montako lavoitettu, sarjan tilaukset ja tuotantopäivä.",
				sarjaparam));
		JsonObject tilausparam = parametrit();
		lisaa(tilausparam, "tilausnumero", "string", "Tilausnumero, esim. \"37755\"", true);
		t.add(tyokalu("tilauksen_tilanne",
				"Yhden tilauksen tiedot: asiakas, merkki, tila, toimitusviikko, luvattu päivä, sakko, "
						+ "ovet sarjoittain ja montako niistä on valmiina (lavoitettu).",
				tilausparam));
		t.add(tyokalu("kuormitus",
				"Tuotantoviikon kuormitus päivittäin ja rakenteittain (HDF, HDF- Norja, POA, Paneeli, Muut): "
						+ "ovia kpl, joista valmiina, ja päiväkapasiteetti.",
				viikko_vuosi_parametrit(true)));
		JsonObject rekparam = parametrit();
		lisaa(rekparam, "alku", "string", "Alkupäivä muodossa yyyy-MM-dd", true);
		lisaa(rekparam, "loppu", "string", "Loppupäivä muodossa yyyy-MM-dd", true);
		t.add(tyokalu("reklamaatiot",
				"Reklamaatiot ja palautukset aikavälillä: määrät syyn, tarkemman syyn, työvaiheen ja "
						+ "toimenpiteen tilan mukaan sekä enintään 50 viimeisintä riviä.",
				rekparam));
		return t;
	}

	private static JsonObject tyokalu(String nimi, String kuvaus, JsonObject skeema) {
		JsonObject o = new JsonObject();
		o.addProperty("name", nimi);
		o.addProperty("description", kuvaus);
		o.add("input_schema", skeema);
		return o;
	}

	private static JsonObject parametrit() {
		JsonObject s = new JsonObject();
		s.addProperty("type", "object");
		s.add("properties", new JsonObject());
		s.add("required", new JsonArray());
		return s;
	}

	private static void lisaa(JsonObject skeema, String nimi, String tyyppi, String kuvaus, boolean pakollinen) {
		JsonObject p = new JsonObject();
		p.addProperty("type", tyyppi);
		p.addProperty("description", kuvaus);
		skeema.getAsJsonObject("properties").add(nimi, p);
		if (pakollinen) skeema.getAsJsonArray("required").add(nimi);
	}

	private static JsonObject viikko_vuosi_parametrit(boolean pakollinen) {
		JsonObject s = parametrit();
		lisaa(s, "viikko", "integer", "Tuotantoviikko 1-53", pakollinen);
		lisaa(s, "vuosi", "integer", "Vuosi, esim. 2026. Oletus: kuluva vuosi", false);
		return s;
	}

	// ------------------------------------------------------------------
	// Suoritus
	// ------------------------------------------------------------------

	/** Ajaa funktion ja palauttaa tuloksen JSON-tekstina. Virhe palautetaan {"virhe": ...}. */
	public static String aja(String nimi, JsonObject syote) {
		try {
			JsonObject tulos;
			if ("viikon_sarjat".equals(nimi)) tulos = viikon_sarjat(viikko(syote, true), vuosi(syote));
			else if ("myohassa".equals(nimi)) tulos = myohassa(viikko(syote, false), vuosi(syote));
			else if ("sarjan_tilanne".equals(nimi)) tulos = sarjan_tilanne(teksti(syote, "sarja"));
			else if ("tilauksen_tilanne".equals(nimi)) tulos = tilauksen_tilanne(teksti(syote, "tilausnumero"));
			else if ("kuormitus".equals(nimi)) tulos = kuormitus(viikko(syote, true), vuosi(syote));
			else if ("reklamaatiot".equals(nimi)) tulos = reklamaatiot(teksti(syote, "alku"), teksti(syote, "loppu"));
			else throw new IllegalArgumentException("Tuntematon hakufunktio: " + nimi);
			return tulos.toString();
		} catch (Throwable e) {
			JsonObject v = new JsonObject();
			v.addProperty("virhe", e.getClass().getSimpleName() + ": " + e.getMessage());
			return v.toString();
		}
	}

	private static int viikko(JsonObject s, boolean pakollinen) {
		JsonElement e = s == null ? null : s.get("viikko");
		int vk = e == null || e.isJsonNull() ? 0 : KysyData.kokonaisluku(e.getAsString());
		if (vk == 0 && pakollinen) throw new IllegalArgumentException("viikko puuttuu");
		if (vk < 0 || vk > 53) throw new IllegalArgumentException("virheellinen viikko " + vk);
		return vk;
	}

	private static int vuosi(JsonObject s) {
		JsonElement e = s == null ? null : s.get("vuosi");
		int v = e == null || e.isJsonNull() ? 0 : KysyData.kokonaisluku(e.getAsString());
		return v > 2000 ? v : KysyData.tama_viikko()[1];
	}

	private static String teksti(JsonObject s, String kentta) {
		JsonElement e = s == null ? null : s.get(kentta);
		String t = e == null || e.isJsonNull() ? "" : e.getAsString().trim();
		if (t.length() == 0) throw new IllegalArgumentException(kentta + " puuttuu");
		return t;
	}

	// ------------------------------------------------------------------
	// 1. viikon_sarjat
	// ------------------------------------------------------------------

	public static JsonObject viikon_sarjat(int viikko, int vuosi) throws Exception {
		KysyData d = KysyData.hae();
		List<Sarja> lista = viikon(d, viikko, vuosi);
		JsonObject tulos = otsikko(viikko, vuosi);
		JsonArray rivit = new JsonArray();
		for (Sarja sa : rajaa(lista, tulos)) rivit.add(sarja_json(d, sa));
		tulos.addProperty("sarjoja", lista.size());
		tulos.add("sarjat", rivit);
		tulos.addProperty("huom", "Valmiina = lavoitettu kpl. Päivä 'ke' voi tarkoittaa myös, ettei päivää ole asetettu.");
		return tulos;
	}

	private static List<Sarja> viikon(KysyData d, int viikko, int vuosi) {
		List<Sarja> lista = new ArrayList<Sarja>();
		for (Sarja sa : d.sarjat.values()) {
			if (sa.viikko == viikko && sa.vuosi == vuosi && sa.ovet.size() > 0) lista.add(sa);
		}
		Collections.sort(lista, new Comparator<Sarja>() {
			public int compare(Sarja a, Sarja b) {
				int pa = paivaindeksi(a.tuotantopaiva()), pb = paivaindeksi(b.tuotantopaiva());
				if (pa != pb) return pa < pb ? -1 : 1;
				return a.nimi.compareToIgnoreCase(b.nimi);
			}
		});
		return lista;
	}

	private static JsonObject sarja_json(KysyData d, Sarja sa) {
		JsonObject o = new JsonObject();
		o.addProperty("sarja", sa.nimi);
		o.addProperty("viikko", sa.viikko + "/" + sa.vuosi);
		o.addProperty("paiva", sa.tuotantopaiva());
		if (sa.lukittu_viikko.length() > 0) o.addProperty("viikko_lukittu", true);
		if (sa.kiireellinen) o.addProperty("kiireellinen", true);
		o.add("kpl_rakenteittain", rakenteittain(sa.ovet));
		o.addProperty("kpl", pyorista(sa.kpl()));
		o.addProperty("valmiina", pyorista(sa.lavoitettu()));
		JsonArray nrot = new JsonArray();
		String lupaus = "";
		boolean sakko = false;
		for (String tid : sa.tilausidt) {
			Tilaus t = d.tilaukset.get(tid);
			if (t == null) continue;
			nrot.add(t.numero);
			if (t.luvattu_pvm.length() > 0 && (lupaus.length() == 0 || t.luvattu_pvm.compareTo(lupaus) < 0)) {
				lupaus = t.luvattu_pvm;
			}
			sakko |= t.sakko;
		}
		o.add("tilaukset", nrot);
		if (lupaus.length() > 0) o.addProperty("aikaisin_luvattu", lupaus);
		if (sakko) o.addProperty("sakkokohde", true);
		return o;
	}

	private static JsonObject rakenteittain(List<Ovi> ovet) {
		TreeMap<String, Double> m = new TreeMap<String, Double>();
		for (Ovi ov : ovet) {
			Double v = m.get(ov.rakenne);
			m.put(ov.rakenne, (v == null ? 0 : v) + ov.kpl);
		}
		JsonObject o = new JsonObject();
		for (Map.Entry<String, Double> e : m.entrySet()) o.addProperty(e.getKey(), pyorista(e.getValue()));
		return o;
	}

	// ------------------------------------------------------------------
	// 2. myohassa
	// ------------------------------------------------------------------

	public static JsonObject myohassa(int viikko, int vuosi) throws Exception {
		KysyData d = KysyData.hae();
		String tanaan = KysyData.tanaan();
		int[] nyt = KysyData.tama_viikko();
		String raja = vanhuusraja(tanaan);
		int vanhoja = 0;
		List<Sarja> osumat = new ArrayList<Sarja>();
		Map<String, List<String>> syyt = new HashMap<String, List<String>>();
		for (Sarja sa : d.sarjat.values()) {
			if (sa.ovet.size() == 0 || sa.valmis() || sa.viikko == 0) continue;
			if (viikko > 0 && (sa.viikko != viikko || sa.vuosi != vuosi)) continue;
			if (on_reklamaatiosarja(sa)) continue;
			List<String> s = new ArrayList<String>();
			String tuotantopvm = KysyData.paivamaara(sa.viikko, sa.vuosi, sa.tuotantopaiva());
			String lupaus = "";
			int[] toimitus = null;
			for (String tid : sa.tilausidt) {
				Tilaus t = d.tilaukset.get(tid);
				if (t == null) continue;
				if (t.luvattu_pvm.length() > 0 && (lupaus.length() == 0 || t.luvattu_pvm.compareTo(lupaus) < 0)) {
					lupaus = t.luvattu_pvm;
				}
				int[] tv = new int[] { t.toimitusviikko, t.toimitusvuosi };
				if (t.toimitusviikko > 0 && t.toimitusvuosi > 0 && (toimitus == null || KysyData.vertaa(tv, toimitus) < 0)) {
					toimitus = tv;
				}
			}
			// Yli puoli vuotta vanhat (luvattu paiva tai toimitusviikko) jatetaan pois:
			// ne ovat yleensa unohtuneita tiloja, eivat oikeasti myohassa olevia.
			String vertailu = lupaus.length() > 0 ? lupaus
					: toimitus != null ? KysyData.paivamaara(toimitus[0], toimitus[1], "ma")
					: KysyData.paivamaara(sa.viikko, sa.vuosi, "ma");
			if (vertailu.length() > 0 && vertailu.compareTo(raja) < 0) {
				vanhoja++;
				continue;
			}
			if (lupaus.length() > 0) {
				if (lupaus.compareTo(tanaan) < 0) s.add("luvattu " + lupaus + " on ohitettu");
				else if (tuotantopvm.compareTo(lupaus) > 0) s.add("tuotantopäivä " + tuotantopvm + " on luvatun päivän " + lupaus + " jälkeen");
			} else if (toimitus != null) {
				if (KysyData.vertaa(toimitus, nyt) < 0) s.add("toimitusviikko " + toimitus[0] + "/" + toimitus[1] + " on ohitettu");
				else if (KysyData.vertaa(new int[] { sa.viikko, sa.vuosi }, toimitus) > 0) s.add("tuotantoviikko on toimitusviikon " + toimitus[0] + " jälkeen");
			}
			if (KysyData.vertaa(new int[] { sa.viikko, sa.vuosi }, nyt) < 0) {
				s.add("tuotantoviikko " + sa.viikko + "/" + sa.vuosi + " on mennyt, mutta sarja on kesken");
			}
			if (s.size() > 0) {
				osumat.add(sa);
				syyt.put(sa.id, s);
			}
		}
		Collections.sort(osumat, new Comparator<Sarja>() {
			public int compare(Sarja a, Sarja b) {
				int c = KysyData.vertaa(new int[] { a.viikko, a.vuosi }, new int[] { b.viikko, b.vuosi });
				return c != 0 ? c : a.nimi.compareToIgnoreCase(b.nimi);
			}
		});
		JsonObject tulos = viikko > 0 ? otsikko(viikko, vuosi) : new JsonObject();
		tulos.addProperty("tanaan", tanaan);
		tulos.addProperty("myohassa_sarjoja", osumat.size());
		if (vanhoja > 0) tulos.addProperty("pois_jatetyt_vanhat", vanhoja);
		JsonArray rivit = new JsonArray();
		for (Sarja sa : rajaa(osumat, tulos)) {
			JsonObject o = sarja_json(d, sa);
			JsonArray sy = new JsonArray();
			for (String s : syyt.get(sa.id)) sy.add(s);
			o.add("syyt", sy);
			rivit.add(o);
		}
		tulos.add("sarjat", rivit);
		tulos.addProperty("huom", "Reklamaatioiden korjaussarjat (rekut, rekku, /R1) on jätetty pois. Samoin sarjat, joiden luvattu päivä tai toimitusviikko on yli puoli vuotta sitten (ennen " + raja + "); "
				+ "niiden määrä on kentässä pois_jatetyt_vanhat. Myöhässä = kesken (lavoitettu < kpl) ja jokin syy täyttyy. Luvattu päivä on tilauksen LuvattuPvm; "
				+ "jos sitä ei ole, verrataan toimitusviikkoon.");
		return tulos;
	}

	// ------------------------------------------------------------------
	// 3. sarjan_tilanne
	// ------------------------------------------------------------------

	public static JsonObject sarjan_tilanne(String haku) throws Exception {
		KysyData d = KysyData.hae();
		List<Sarja> osumat = d.etsi_sarjat(haku);
		JsonObject tulos = new JsonObject();
		if (osumat.size() == 0) {
			tulos.addProperty("virhe", "Sarjaa ei löytynyt haulla \"" + haku + "\"");
			return tulos;
		}
		if (osumat.size() > 1) {
			// tarkka nimiosuma voittaa
			for (Sarja sa : osumat) {
				if (sa.nimi.trim().equalsIgnoreCase(haku.trim())) {
					osumat = new ArrayList<Sarja>();
					osumat.add(sa);
					break;
				}
			}
		}
		if (osumat.size() > 1) {
			JsonArray nimet = new JsonArray();
			int n = 0;
			for (Sarja sa : osumat) {
				if (n++ >= 30) break;
				nimet.add(sa.nimi + (sa.viikko > 0 ? " (vk " + sa.viikko + "/" + sa.vuosi + ")" : ""));
			}
			tulos.addProperty("virhe", "Haulla löytyi " + osumat.size() + " sarjaa. Tarkenna nimeä.");
			tulos.add("vaihtoehdot", nimet);
			return tulos;
		}
		Sarja sa = osumat.get(0);
		tulos = sarja_json(d, sa);

		// tyovaiheet Tyo-dokumenteista
		Session s = KysyData.istunto();
		Database db = s.getDatabase("", KysyData.TUOTANTO);
		Map<String, String[]> stepit = tuotantostepit(db); // stepid -> {nimi, jarjestys}
		View tyot = db.getView("tyotbytilaussarjaid");
		tyot.setAutoUpdate(false);
		DocumentCollection dc = tyot.getAllDocumentsByKey(sa.id, true);
		LinkedHashMap<String, double[]> vaiheet = new LinkedHashMap<String, double[]>(); // nimi -> {jarjestys, kpl, aloitettu, valmis}
		double tyokpl = 0;
		Document doc = dc.getFirstDocument();
		while (doc != null) {
			double kpl = doc.getItemValueDouble("kpl");
			tyokpl += kpl;
			String polku = doc.getItemValueString("tuotantopolkuid");
			List<String> kuittaukset = stepidt(KysyData.arvot(doc, "kuittaukset"));
			List<String> aloitukset = stepidt(KysyData.arvot(doc, "aloitukset"));
			for (Map.Entry<String, String[]> e : stepit.entrySet()) {
				if (!polku.equals(e.getValue()[2])) continue;
				String nimi = e.getValue()[0];
				double[] v = vaiheet.get(nimi);
				if (v == null) {
					v = new double[] { Double.parseDouble(e.getValue()[1]), 0, 0, 0 };
					vaiheet.put(nimi, v);
				}
				v[0] = Math.min(v[0], Double.parseDouble(e.getValue()[1]));
				v[1] += kpl;
				if (kuittaukset.contains(e.getKey())) v[3] += kpl;
				else if (aloitukset.contains(e.getKey())) v[2] += kpl;
			}
			Document seuraava = dc.getNextDocument(doc);
			doc.recycle();
			doc = seuraava;
		}
		dc.recycle();
		List<Map.Entry<String, double[]>> jarj = new ArrayList<Map.Entry<String, double[]>>(vaiheet.entrySet());
		Collections.sort(jarj, new Comparator<Map.Entry<String, double[]>>() {
			public int compare(Map.Entry<String, double[]> a, Map.Entry<String, double[]> b) {
				return Double.compare(a.getValue()[0], b.getValue()[0]);
			}
		});
		JsonArray va = new JsonArray();
		for (Map.Entry<String, double[]> e : jarj) {
			JsonObject o = new JsonObject();
			o.addProperty("tyovaihe", e.getKey());
			o.addProperty("kpl", pyorista(e.getValue()[1]));
			o.addProperty("valmis", pyorista(e.getValue()[3]));
			if (e.getValue()[2] > 0) o.addProperty("aloitettu", pyorista(e.getValue()[2]));
			va.add(o);
		}
		tulos.add("tyovaiheet", va);
		tulos.addProperty("toiden_kpl", pyorista(tyokpl));
		if (Math.abs(tyokpl - sa.kpl()) > 0.01) {
			tulos.addProperty("huom", "Töiden kappalemäärä (" + pyorista(tyokpl) + ") poikkeaa sarjan ovien määrästä ("
					+ pyorista(sa.kpl()) + "). Ovia on ehkä siirretty sarjasta toiseen siirron jälkeen.");
		}
		return tulos;
	}

	/** stepid -> {nimi, jarjestys, tuotantopolkuid} kaikista tuotantopoluista. */
	private static Map<String, String[]> tuotantostepit(Database db) throws Exception {
		Map<String, String[]> m = new LinkedHashMap<String, String[]>();
		View polut = db.getView("Tuotantopolut");
		View stepit = db.getView("TuotantostepitbyTuotantopolkuID");
		polut.setAutoUpdate(false);
		stepit.setAutoUpdate(false);
		ViewEntryCollection vec = polut.getAllEntries();
		ViewEntry ve = vec.getFirstEntry();
		while (ve != null) {
			if (ve.isDocument()) {
				Document pd = ve.getDocument();
				String polkuid = pd.getItemValueString("TuotantopolkuID");
				DocumentCollection dc = stepitbykey(stepit, polkuid);
				Document sd = dc.getFirstDocument();
				while (sd != null) {
					m.put(sd.getItemValueString("TuotantoStepID"), new String[] { sd.getItemValueString("Nimi"),
							Double.toString(sd.getItemValueDouble("Jarjestys")), polkuid });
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
		return m;
	}

	private static DocumentCollection stepitbykey(View v, String avain) throws Exception {
		return v.getAllDocumentsByKey(avain, true);
	}

	/** "stepid|pvm|kuittaaja..." -> stepid */
	private static List<String> stepidt(List<String> rivit) {
		List<String> l = new ArrayList<String>();
		for (String r : rivit) {
			int i = r.indexOf("|");
			l.add(i > 0 ? r.substring(0, i) : r);
		}
		return l;
	}

	// ------------------------------------------------------------------
	// 4. tilauksen_tilanne
	// ------------------------------------------------------------------

	public static JsonObject tilauksen_tilanne(String tilausnumero) throws Exception {
		KysyData d = KysyData.hae();
		Session s = KysyData.istunto();
		Database oh = s.getDatabase("", KysyData.OVIHALLINTA);
		Tilaus t = null;
		for (Tilaus x : d.tilaukset.values()) {
			if (x.numero.equals(tilausnumero)) {
				t = x;
				break;
			}
		}
		if (t == null) {
			// ei aktiivinen: haetaan suoraan ovihallinnasta
			View v = oh.getView("(tilausByTilausnumero)");
			Document td = v.getDocumentByKey(tilausnumero, true);
			if (td == null) {
				JsonObject e = new JsonObject();
				e.addProperty("virhe", "Tilausta " + tilausnumero + " ei löytynyt");
				return e;
			}
			t = KysyData.lue_tilaus(td);
			td.recycle();
			View ovihaku = oh.getView("(ovetbyTilausID)");
			View lavahaku = s.getDatabase("", KysyData.TUOTANTO).getView("lavasijoitusbyoviid");
			DocumentCollection dc = ovihaku.getAllDocumentsByKey(t.id, true);
			Document od = dc.getFirstDocument();
			while (od != null) {
				Ovi o = KysyData.lue_ovi(od, t.id);
				if (o != null) {
					if ("Toimitettu".equals(t.tila) || "Valmis".equals(t.tila)) o.lavoitettu = o.kpl;
					else o.lavoitettu = lavahaku.getAllDocumentsByKey(o.oviid, true).getCount();
					t.ovet.add(o);
				}
				Document seuraava = dc.getNextDocument(od);
				od.recycle();
				od = seuraava;
			}
		}
		JsonObject tulos = new JsonObject();
		tulos.addProperty("tilausnumero", t.numero);
		tulos.addProperty("asiakas", asiakas(oh, t.asiakasid));
		tulos.addProperty("merkki", t.merkki);
		tulos.addProperty("tila", t.tila);
		if (t.toimitusviikko > 0) tulos.addProperty("toimitusviikko", t.toimitusviikko + "/" + t.toimitusvuosi);
		if (t.luvattuviikko.length() > 0) tulos.addProperty("luvattu_viikko", t.luvattuviikko);
		if (t.luvattu_pvm.length() > 0) tulos.addProperty("luvattu_pvm", t.luvattu_pvm + (t.luvattu_klo.length() > 0 ? " klo " + t.luvattu_klo : ""));
		if (t.sakko) tulos.addProperty("sakkokohde", t.sakko_pvm.length() > 0 ? "kyllä, sovittu " + t.sakko_pvm : "kyllä");
		// ovet sarjoittain
		LinkedHashMap<String, List<Ovi>> sarjoittain = new LinkedHashMap<String, List<Ovi>>();
		for (Ovi o : t.ovet) {
			List<Ovi> l = sarjoittain.get(o.sarjaid);
			if (l == null) {
				l = new ArrayList<Ovi>();
				sarjoittain.put(o.sarjaid, l);
			}
			l.add(o);
		}
		JsonArray sa = new JsonArray();
		double kpl = 0, valmis = 0;
		for (Map.Entry<String, List<Ovi>> e : sarjoittain.entrySet()) {
			JsonObject o = new JsonObject();
			Sarja sr = d.sarjat.get(e.getKey());
			o.addProperty("sarja", sr == null ? "(ei sarjoitettu)" : sr.nimi);
			if (sr != null && sr.viikko > 0) {
				o.addProperty("tuotanto", "vk " + sr.viikko + "/" + sr.vuosi + " " + sr.tuotantopaiva());
			}
			double k = 0, v = 0;
			for (Ovi ov : e.getValue()) {
				k += ov.kpl;
				v += Math.min(ov.kpl, ov.lavoitettu);
			}
			o.add("kpl_rakenteittain", rakenteittain(e.getValue()));
			o.addProperty("kpl", pyorista(k));
			o.addProperty("valmiina", pyorista(v));
			kpl += k;
			valmis += v;
			sa.add(o);
		}
		tulos.addProperty("ovia_kpl", pyorista(kpl));
		tulos.addProperty("valmiina", pyorista(valmis));
		tulos.add("sarjat", sa);
		return tulos;
	}

	private static String asiakas(Database oh, String asiakasid) {
		if (asiakasid == null || asiakasid.length() == 0) return "";
		try {
			View v = oh.getView("(asiakkaatbyAsiakasID)");
			Document doc = v.getDocumentByKey(asiakasid, true);
			if (doc == null) return "";
			String nimi = doc.getItemValueString("Asiakas");
			doc.recycle();
			return nimi;
		} catch (Exception e) {
			return "";
		}
	}

	// ------------------------------------------------------------------
	// 5. kuormitus
	// ------------------------------------------------------------------

	public static JsonObject kuormitus(int viikko, int vuosi) throws Exception {
		KysyData d = KysyData.hae();
		LinkedHashMap<String, Integer> kapasiteetit = Paivakuormitus.paivakapasiteetit();
		String[] rakenteet = { "HDF", "HDF- Norja", "POA", "Paneeli", "Muut" };
		JsonObject tulos = otsikko(viikko, vuosi);
		JsonArray paivat = new JsonArray();
		double[] viikko_kpl = new double[rakenteet.length];
		double[] viikko_valmis = new double[rakenteet.length];
		List<Sarja> sarjat = viikon(d, viikko, vuosi);
		for (String paiva : KysyData.PAIVAT) {
			JsonObject p = new JsonObject();
			p.addProperty("paiva", paiva + " " + KysyData.paivamaara(viikko, vuosi, paiva));
			int sarjoja = 0;
			double[] kpl = new double[rakenteet.length];
			double[] valmis = new double[rakenteet.length];
			for (Sarja sa : sarjat) {
				if (!paiva.equals(sa.tuotantopaiva())) continue;
				sarjoja++;
				for (Ovi o : sa.ovet) {
					for (int i = 0; i < rakenteet.length; i++) {
						if (rakenteet[i].equals(o.rakenne)) {
							kpl[i] += o.kpl;
							valmis[i] += Math.min(o.kpl, o.lavoitettu);
						}
					}
				}
			}
			p.addProperty("sarjoja", sarjoja);
			JsonObject r = new JsonObject();
			for (int i = 0; i < rakenteet.length; i++) {
				viikko_kpl[i] += kpl[i];
				viikko_valmis[i] += valmis[i];
				if (kpl[i] == 0) continue;
				JsonObject x = new JsonObject();
				x.addProperty("kpl", pyorista(kpl[i]));
				x.addProperty("valmiina", pyorista(valmis[i]));
				Integer kap = kapasiteetit.get(rakenteet[i]);
				if (kap != null) {
					x.addProperty("kapasiteetti", kap);
					if (kpl[i] > kap) x.addProperty("ylikuorma", pyorista(kpl[i] - kap));
				}
				r.add(rakenteet[i], x);
			}
			p.add("rakenteittain", r);
			paivat.add(p);
		}
		tulos.add("paivat", paivat);
		JsonObject yht = new JsonObject();
		for (int i = 0; i < rakenteet.length; i++) {
			if (viikko_kpl[i] == 0) continue;
			JsonObject x = new JsonObject();
			x.addProperty("kpl", pyorista(viikko_kpl[i]));
			x.addProperty("valmiina", pyorista(viikko_valmis[i]));
			Integer kap = kapasiteetit.get(rakenteet[i]);
			if (kap != null) x.addProperty("viikkokapasiteetti", kap * 5);
			yht.add(rakenteet[i], x);
		}
		tulos.add("viikko_yhteensa", yht);
		tulos.addProperty("huom", "Kapasiteetti = valmistuvia ovia kpl/päivä (Päivien tasapainotus -sivun luvut). "
				+ "Sarjat ilman asetettua päivää lasketaan keskiviikolle.");
		return tulos;
	}

	// ------------------------------------------------------------------
	// 6. reklamaatiot
	// ------------------------------------------------------------------

	public static JsonObject reklamaatiot(String alku, String loppu) throws Exception {
		String a = KysyData.iso_pvm(alku), l = KysyData.iso_pvm(loppu);
		if (a.length() == 0 || l.length() == 0) throw new IllegalArgumentException("päivät muodossa yyyy-MM-dd");
		KysyData d = KysyData.hae();
		Session s = KysyData.istunto();
		Database db = s.getDatabase("", KysyData.TUOTANTO);
		String kaava = "Form=\"Reklamaatio\" & !@IsAvailable($Conflict) & @Date(Pvm) >= " + notes_pvm(a)
				+ " & @Date(Pvm) <= " + notes_pvm(l);
		DocumentCollection dc = db.search(kaava, null, 0);
		TreeMap<String, Double> syy = new TreeMap<String, Double>(), syy2 = new TreeMap<String, Double>(),
				vaihe = new TreeMap<String, Double>(), status = new TreeMap<String, Double>();
		List<JsonObject> rivit = new ArrayList<JsonObject>();
		int lkm = 0;
		double kpl_yht = 0;
		Document doc = dc.getFirstDocument();
		while (doc != null) {
			lkm++;
			double kpl = doc.getItemValueDouble("Kpl");
			if (kpl <= 0) kpl = 1;
			kpl_yht += kpl;
			String sy = doc.getItemValueString("Syy"), sy2 = doc.getItemValueString("Syy2");
			String va = doc.getItemValueString("Palautettuvaiheesta"), st = doc.getItemValueString("Toimenpide_status");
			kasvata(syy, sy, kpl);
			kasvata(syy2, sy2, kpl);
			kasvata(vaihe, va, kpl);
			kasvata(status, st, kpl);
			JsonObject r = new JsonObject();
			r.addProperty("pvm", KysyData.kentan_pvm(doc, "Pvm"));
			r.addProperty("syy", sy);
			if (sy2.length() > 0) r.addProperty("syy2", sy2);
			r.addProperty("vaihe", va);
			r.addProperty("kpl", pyorista(kpl));
			if (st.length() > 0) r.addProperty("toimenpide_status", st);
			Sarja sa = d.sarjat.get(doc.getItemValueString("SarjaID"));
			if (sa != null) r.addProperty("sarja", sa.nimi);
			rivit.add(r);
			Document seuraava = dc.getNextDocument(doc);
			doc.recycle();
			doc = seuraava;
		}
		dc.recycle();
		Collections.sort(rivit, new Comparator<JsonObject>() {
			public int compare(JsonObject x, JsonObject y) {
				return y.get("pvm").getAsString().compareTo(x.get("pvm").getAsString());
			}
		});
		JsonObject tulos = new JsonObject();
		tulos.addProperty("alku", a);
		tulos.addProperty("loppu", l);
		tulos.addProperty("reklamaatioita", lkm);
		tulos.addProperty("kpl_yhteensa", pyorista(kpl_yht));
		tulos.add("syyn_mukaan", jakauma(syy));
		tulos.add("tarkemman_syyn_mukaan", jakauma(syy2));
		tulos.add("tyovaiheen_mukaan", jakauma(vaihe));
		tulos.add("toimenpiteen_tilan_mukaan", jakauma(status));
		JsonArray ra = new JsonArray();
		for (int i = 0; i < rivit.size() && i < 50; i++) ra.add(rivit.get(i));
		tulos.add("viimeisimmat", ra);
		return tulos;
	}

	private static String notes_pvm(String iso) {
		String[] o = iso.split("-");
		return "@Date(" + Integer.parseInt(o[0]) + ";" + Integer.parseInt(o[1]) + ";" + Integer.parseInt(o[2]) + ")";
	}

	private static void kasvata(Map<String, Double> m, String avain, double maara) {
		String k = avain == null || avain.trim().length() == 0 ? "(tyhjä)" : avain.trim();
		Double v = m.get(k);
		m.put(k, (v == null ? 0 : v) + maara);
	}

	private static JsonArray jakauma(final Map<String, Double> m) {
		List<String> avaimet = new ArrayList<String>(m.keySet());
		Collections.sort(avaimet, new Comparator<String>() {
			public int compare(String a, String b) {
				return Double.compare(m.get(b), m.get(a));
			}
		});
		JsonArray a = new JsonArray();
		for (int i = 0; i < avaimet.size() && i < 25; i++) {
			JsonObject o = new JsonObject();
			o.addProperty("nimi", avaimet.get(i));
			o.addProperty("kpl", pyorista(m.get(avaimet.get(i))));
			a.add(o);
		}
		return a;
	}

	// ------------------------------------------------------------------
	// apurit
	// ------------------------------------------------------------------

	/** Paivamaara (yyyy-MM-dd) puoli vuotta (183 pv) ennen annettua paivaa. */
	public static String vanhuusraja(String tanaan) throws Exception {
		java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("yyyy-MM-dd");
		java.util.Calendar c = java.util.Calendar.getInstance();
		c.setTime(f.parse(tanaan));
		c.add(java.util.Calendar.DAY_OF_MONTH, -183);
		return f.format(c.getTime());
	}

	/**
	 * Reklamaatioiden korjaussarjat (nimessa "rekut", "rekku", "reklamaatio" tai
	 * tilausnumero muotoa 12345/R1). Niita ei lasketa myohassa oleviksi, koska
	 * niilla ei ole varsinaista toimituslupausta.
	 */
	public static boolean on_reklamaatiosarja(Sarja sa) {
		String n = sa.nimi == null ? "" : sa.nimi.toLowerCase();
		return n.matches(".*\\brek(ut|ku|lamaatio).*") || n.matches(".*/r\\d+.*");
	}

	private static JsonObject otsikko(int viikko, int vuosi) {
		JsonObject o = new JsonObject();
		o.addProperty("viikko", viikko + "/" + vuosi);
		o.addProperty("maanantai", KysyData.paivamaara(viikko, vuosi, "ma"));
		return o;
	}

	private static List<Sarja> rajaa(List<Sarja> lista, JsonObject tulos) {
		if (lista.size() <= MAX_RIVIT) return lista;
		tulos.addProperty("rajattu", "Näytetään " + MAX_RIVIT + " / " + lista.size() + " sarjaa");
		return lista.subList(0, MAX_RIVIT);
	}

	private static int paivaindeksi(String p) {
		for (int i = 0; i < KysyData.PAIVAT.length; i++) if (KysyData.PAIVAT[i].equals(p)) return i;
		return 9;
	}

	private static Number pyorista(double d) {
		if (Math.abs(d - Math.rint(d)) < 0.001) return Long.valueOf(Math.round(d));
		return Double.valueOf(Math.round(d * 10) / 10.0);
	}
}
