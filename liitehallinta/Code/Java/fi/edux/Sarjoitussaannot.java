package fi.edux;

import java.io.Serializable;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.View;

import testipackage.Ovi2;

import fi.sentatel.notesorm.Basics;
import fi.sentatel.notesorm.TietokantaKasittely;

/**
 * SARJOITUSSÄÄNNÖT — loppukäyttäjän määriteltävissä olevat säännöt,
 * joilla automaattisarjoitus päättelee oven sarjatyypin
 * (Levyovet / Levyovet Cimec / POA-ovet / Paneeliovet) sekä
 * sarjatyyppikohtaiset maksimikoot.
 *
 * Säännöt tallennetaan dokumentteina tuotannon_ohjaus-kantaan.
 *
 * VAADITUT NÄKYMÄT (luo Domino Designerillä tuotannon_ohjaus.nsf:ään):
 *
 * 1. Näkymä "(sarjoitussaannot)"
 *    - Valintakaava: SELECT Form = "sarjoitussaanto"
 *    - 1. sarake: jarjestysnumero, lajittelu nouseva
 *
 * 2. Näkymä "(sarjatyyppiasetukset)"
 *    - Valintakaava: SELECT Form = "sarjatyyppiasetus"
 *    - 1. sarake: sarjatyyppi, lajittelu nouseva
 *
 * Lomakkeita (Form) ei tarvitse suunnitella — dokumentit luodaan
 * suoraan koodista Form-kentän kanssa.
 *
 * Sääntöjen toimintalogiikka:
 * - Säännöt käydään läpi järjestysnumeron mukaisessa järjestyksessä
 * - Ensimmäinen osuva sääntö voittaa
 * - Tyhjä arvo-kenttä = sääntö osuu aina (käytä viimeisenä oletussääntönä)
 * - Jos mikään sääntö ei osu, palautetaan OLETUS_SARJATYYPPI
 */
public class Sarjoitussaannot implements Serializable {
	private static final long serialVersionUID = 1L;

	public static final String OLETUS_SARJATYYPPI = "Levyovet";

	public static final List<String> SARJATYYPIT = java.util.Arrays.asList(
			"Levyovet", "Levyovet Cimec", "POA-ovet", "Paneeliovet", "Ikkunat");

	// Ikkunat (VS-Ikkuna, EK-Sivuikkuna, EK-Yläikkuna ...) sarjoitetaan
	// aina omiin sarjoihinsa ennen muita sääntöjä: ovimallissa sana "ikkuna".
	public static final String IKKUNAT = "Ikkunat";

	public static final List<String> KENTAT = java.util.Arrays.asList(
			"ovityyppi", "ovirakenne", "ovimalli", "oviluokka");

	public static final List<String> VERTAILUT = java.util.Arrays.asList(
			"sisaltaa", "on", "alkaa");

	//staattiset cachet — tyhjennetään aina tallennuksen yhteydessä
	private static List<Saanto> saanto_cache = null;
	private static HashMap<String, Integer> maksimikoko_cache = null;

	/**
	 * Kanta jossa sääntödokumentit ja näkymät ovat.
	 * - Templatessa ajettaessa: templaten oma kanta (nykyinen kanta),
	 *   jolloin sääntöjä voi testata koskematta tuotannon_ohjaukseen.
	 * - Tuotannossa: tuotannon_ohjaus.nsf.
	 * Näkymät (sarjoitussaannot) ja (sarjatyyppiasetukset) pitää olla
	 * siinä kannassa jota ajetaan.
	 */
	private static Database hae_saantokanta() {
		try {
			Database nykyinen = new Basics().getDatabase();
			String polku = nykyinen.getFilePath().toLowerCase();
			if (polku.contains("template") || polku.endsWith(".ntf")) {
				return nykyinen;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return TietokantaKasittely.hae_tietokanta("tuotannon_ohjaus");
	}

	/////////////////////////////////////////
	// BEAN-LUOKAT XSP-SIVUA VARTEN
	/////////////////////////////////////////

	public static class Saanto implements Serializable {
		private static final long serialVersionUID = 1L;
		private String unid = "";
		private double jarjestysnumero = 0;
		private String kentta = "ovityyppi";
		private String vertailu = "sisaltaa";
		private String arvo = "";
		private String sarjatyyppi = OLETUS_SARJATYYPPI;

		public String getUnid() { return unid; }
		public void setUnid(String unid) { this.unid = unid; }
		public double getJarjestysnumero() { return jarjestysnumero; }
		public void setJarjestysnumero(double jarjestysnumero) { this.jarjestysnumero = jarjestysnumero; }
		public String getKentta() { return kentta; }
		public void setKentta(String kentta) { this.kentta = kentta; }
		public String getVertailu() { return vertailu; }
		public void setVertailu(String vertailu) { this.vertailu = vertailu; }
		public String getArvo() { return arvo; }
		public void setArvo(String arvo) { this.arvo = arvo; }
		public String getSarjatyyppi() { return sarjatyyppi; }
		public void setSarjatyyppi(String sarjatyyppi) { this.sarjatyyppi = sarjatyyppi; }
	}

	public static class Kokoasetus implements Serializable {
		private static final long serialVersionUID = 1L;
		private String unid = "";
		private String sarjatyyppi = "";
		private double maksimikoko = 25;

		public String getUnid() { return unid; }
		public void setUnid(String unid) { this.unid = unid; }
		public String getSarjatyyppi() { return sarjatyyppi; }
		public void setSarjatyyppi(String sarjatyyppi) { this.sarjatyyppi = sarjatyyppi; }
		public double getMaksimikoko() { return maksimikoko; }
		public void setMaksimikoko(double maksimikoko) { this.maksimikoko = maksimikoko; }
	}

	/////////////////////////////////////////
	// SÄÄNTÖJEN SOVELTAMINEN
	/////////////////////////////////////////

	/**
	 * Päättelee oven sarjatyypin käyttäjän määrittelemillä säännöillä.
	 * Kutsutaan Sarjoituksen_hallinta.paattele_sarjatyyppi-metodista.
	 */
	public static String paattele_sarjatyyppi(Ovi2 ovi) {
		if (on_ikkuna(ovi)) {
			return IKKUNAT;
		}
		for (Saanto saanto : hae_saannot()) {
			String oven_arvo = hae_oven_kentta(ovi, saanto.getKentta());
			if (saanto_osuu(saanto, oven_arvo)) {
				return saanto.getSarjatyyppi();
			}
		}
		return OLETUS_SARJATYYPPI;
	}

	public static boolean on_ikkuna(Ovi2 ovi) {
		return hae_oven_kentta(ovi, "ovimalli").toLowerCase().contains("ikkuna");
	}

	public static int hae_maksimikoko(String sarjatyyppi) {
		HashMap<String, Integer> koot = hae_maksimikoot();
		Integer koko = koot.get(sarjatyyppi);
		if (koko != null) {
			return koko;
		}
		//oletukset ellei asetusta löydy
		if ("Paneeliovet".equals(sarjatyyppi) || IKKUNAT.equals(sarjatyyppi)) {
			return 20;
		}
		return 25;
	}

	private static String hae_oven_kentta(Ovi2 ovi, String kentta) {
		String arvo = null;
		try {
			if ("ovirakenne".equals(kentta) || "ovimalli".equals(kentta)) {
				arvo = ovi.getDokumenttiin_kuulumattomat_kentat().get(kentta).getStringValue();
			} else {
				arvo = ovi.getDokumentin_kentat().get(kentta).getStringValue();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		if (arvo == null) {
			arvo = "";
		}
		return arvo;
	}

	private static boolean saanto_osuu(Saanto saanto, String oven_arvo) {
		String haku = saanto.getArvo();
		if (haku == null || "".equals(haku.trim())) {
			//tyhjä arvo = oletussääntö, osuu aina
			return true;
		}
		String a = oven_arvo.toLowerCase().trim();
		String b = haku.toLowerCase().trim();
		if ("on".equals(saanto.getVertailu())) {
			return a.equals(b);
		}
		if ("alkaa".equals(saanto.getVertailu())) {
			return a.startsWith(b);
		}
		//oletus: sisaltaa
		return a.contains(b);
	}

	/////////////////////////////////////////
	// LUKU KANNASTA (CACHETETTUNA)
	/////////////////////////////////////////

	public static synchronized List<Saanto> hae_saannot() {
		if (saanto_cache != null) {
			return saanto_cache;
		}
		List<Saanto> saannot = new Vector<Saanto>();
		Database db = null;
		View view = null;
		Document doc = null;
		Document next_doc = null;
		try {
			db = hae_saantokanta();
			view = db.getView("(sarjoitussaannot)");
			if (view == null) {
				System.out.println("Sarjoitussaannot: näkymä (sarjoitussaannot) puuttuu!");
				return saannot;
			}
			view.setAutoUpdate(false);
			doc = view.getFirstDocument();
			while (doc != null) {
				Saanto saanto = new Saanto();
				saanto.setUnid(doc.getUniversalID());
				saanto.setJarjestysnumero(doc.getItemValueDouble("jarjestysnumero"));
				saanto.setKentta(doc.getItemValueString("kentta"));
				saanto.setVertailu(doc.getItemValueString("vertailu"));
				saanto.setArvo(doc.getItemValueString("arvo"));
				saanto.setSarjatyyppi(doc.getItemValueString("sarjatyyppi"));
				saannot.add(saanto);
				next_doc = view.getNextDocument(doc);
				doc.recycle();
				doc = next_doc;
			}
			jarjesta(saannot);
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, next_doc, view);
		saanto_cache = saannot;
		return saannot;
	}

	public static synchronized HashMap<String, Integer> hae_maksimikoot() {
		if (maksimikoko_cache != null) {
			return maksimikoko_cache;
		}
		HashMap<String, Integer> koot = new HashMap<String, Integer>();
		Database db = null;
		View view = null;
		Document doc = null;
		Document next_doc = null;
		try {
			db = hae_saantokanta();
			view = db.getView("(sarjatyyppiasetukset)");
			if (view == null) {
				System.out.println("Sarjoitussaannot: näkymä (sarjatyyppiasetukset) puuttuu!");
				return koot;
			}
			view.setAutoUpdate(false);
			doc = view.getFirstDocument();
			while (doc != null) {
				String sarjatyyppi = doc.getItemValueString("sarjatyyppi");
				int maksimikoko = (int) doc.getItemValueDouble("maksimikoko");
				if (maksimikoko > 0) {
					koot.put(sarjatyyppi, maksimikoko);
				}
				next_doc = view.getNextDocument(doc);
				doc.recycle();
				doc = next_doc;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, next_doc, view);
		maksimikoko_cache = koot;
		return koot;
	}

	/////////////////////////////////////////
	// MUOKKAUS (HALLINTASIVUA VARTEN)
	/////////////////////////////////////////

	/**
	 * Palauttaa muokattavan kopion säännöistä hallintasivulle.
	 * Luo oletussäännöt ja -koot jos kannassa ei ole vielä mitään.
	 */
	public static List<Saanto> hae_saannot_muokattavaksi() {
		List<Saanto> saannot = hae_saannot();
		if (saannot.size() == 0) {
			luo_oletussaannot();
			tyhjenna_cache();
			saannot = hae_saannot();
		}
		//palautetaan kopiot, jotta peruuttamattomat muokkaukset eivät
		//vuoda suoraan cacheen
		List<Saanto> kopiot = new Vector<Saanto>();
		for (Saanto s : saannot) {
			Saanto kopio = new Saanto();
			kopio.setUnid(s.getUnid());
			kopio.setJarjestysnumero(s.getJarjestysnumero());
			kopio.setKentta(s.getKentta());
			kopio.setVertailu(s.getVertailu());
			kopio.setArvo(s.getArvo());
			kopio.setSarjatyyppi(s.getSarjatyyppi());
			kopiot.add(kopio);
		}
		return kopiot;
	}

	public static List<Kokoasetus> hae_koot_muokattavaksi() {
		//varmistetaan että asetukset on olemassa
		HashMap<String, Integer> koot = hae_maksimikoot();
		if (koot.size() == 0) {
			luo_oletuskoot();
			tyhjenna_cache();
		}
		List<Kokoasetus> asetukset = new Vector<Kokoasetus>();
		Database db = null;
		View view = null;
		Document doc = null;
		Document next_doc = null;
		try {
			db = hae_saantokanta();
			view = db.getView("(sarjatyyppiasetukset)");
			view.setAutoUpdate(false);
			doc = view.getFirstDocument();
			while (doc != null) {
				Kokoasetus asetus = new Kokoasetus();
				asetus.setUnid(doc.getUniversalID());
				asetus.setSarjatyyppi(doc.getItemValueString("sarjatyyppi"));
				asetus.setMaksimikoko(doc.getItemValueDouble("maksimikoko"));
				asetukset.add(asetus);
				next_doc = view.getNextDocument(doc);
				doc.recycle();
				doc = next_doc;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, next_doc, view);
		//uudet sarjatyypit (esim. Ikkunat) näkyviin oletuskoolla;
		//dokumentti luodaan kun hallintasivulla tallennetaan
		for (String sarjatyyppi : SARJATYYPIT) {
			boolean loytyi = false;
			for (Kokoasetus a : asetukset) {
				if (sarjatyyppi.equals(a.getSarjatyyppi())) {
					loytyi = true;
					break;
				}
			}
			if (!loytyi) {
				Kokoasetus uusi = new Kokoasetus();
				uusi.setSarjatyyppi(sarjatyyppi);
				uusi.setMaksimikoko(hae_maksimikoko(sarjatyyppi));
				asetukset.add(uusi);
			}
		}
		return asetukset;
	}

	/**
	 * Tallentaa hallintasivulla muokatut säännöt. Uusi sääntö (tyhjä unid)
	 * luodaan, olemassaoleva päivitetään.
	 */
	public static void tallenna_saannot(List<Saanto> saannot) {
		Database db = null;
		Document doc = null;
		try {
			db = hae_saantokanta();
			for (Saanto saanto : saannot) {
				if (saanto.getUnid() == null || "".equals(saanto.getUnid())) {
					doc = db.createDocument();
					doc.replaceItemValue("form", "sarjoitussaanto");
				} else {
					doc = db.getDocumentByUNID(saanto.getUnid());
					if (doc == null) {
						continue;
					}
				}
				doc.replaceItemValue("jarjestysnumero", saanto.getJarjestysnumero());
				doc.replaceItemValue("kentta", saanto.getKentta());
				doc.replaceItemValue("vertailu", saanto.getVertailu());
				doc.replaceItemValue("arvo", saanto.getArvo());
				doc.replaceItemValue("sarjatyyppi", saanto.getSarjatyyppi());
				doc.save();
				doc.recycle();
				doc = null;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc);
		tyhjenna_cache();
	}

	public static void tallenna_koot(List<Kokoasetus> asetukset) {
		Database db = null;
		Document doc = null;
		try {
			db = hae_saantokanta();
			for (Kokoasetus asetus : asetukset) {
				if (asetus.getUnid() == null || "".equals(asetus.getUnid())) {
					doc = db.createDocument();
					doc.replaceItemValue("form", "sarjatyyppiasetus");
				} else {
					doc = db.getDocumentByUNID(asetus.getUnid());
					if (doc == null) {
						continue;
					}
				}
				doc.replaceItemValue("sarjatyyppi", asetus.getSarjatyyppi());
				doc.replaceItemValue("maksimikoko", asetus.getMaksimikoko());
				doc.save();
				doc.recycle();
				doc = null;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc);
		tyhjenna_cache();
	}

	public static void poista_saanto(String unid) {
		if (unid == null || "".equals(unid)) {
			return;
		}
		Database db = null;
		Document doc = null;
		try {
			db = hae_saantokanta();
			doc = db.getDocumentByUNID(unid);
			if (doc != null) {
				doc.replaceItemValue("form", "poisto");
				doc.save();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc);
		tyhjenna_cache();
	}

	public static synchronized void tyhjenna_cache() {
		saanto_cache = null;
		maksimikoko_cache = null;
	}

	private static void jarjesta(List<Saanto> saannot) {
		Collections.sort(saannot, new Comparator<Saanto>() {
			public int compare(Saanto a, Saanto b) {
				return Double.compare(a.getJarjestysnumero(), b.getJarjestysnumero());
			}
		});
	}

	/////////////////////////////////////////
	// OLETUSARVOJEN LUONTI (AJETAAN KERRAN)
	/////////////////////////////////////////

	private static void luo_oletussaannot() {
		List<Saanto> oletukset = new Vector<Saanto>();

		Saanto s1 = new Saanto();
		s1.setJarjestysnumero(10);
		s1.setKentta("ovirakenne");
		s1.setVertailu("alkaa");
		s1.setArvo("POA-rakenne");
		s1.setSarjatyyppi("POA-ovet");
		oletukset.add(s1);

		Saanto s2 = new Saanto();
		s2.setJarjestysnumero(20);
		s2.setKentta("ovityyppi");
		s2.setVertailu("sisaltaa");
		s2.setArvo("paneeli");
		s2.setSarjatyyppi("Paneeliovet");
		oletukset.add(s2);

		Saanto s3 = new Saanto();
		s3.setJarjestysnumero(30);
		s3.setKentta("ovityyppi");
		s3.setVertailu("sisaltaa");
		s3.setArvo("hdf");
		s3.setSarjatyyppi("Levyovet");
		oletukset.add(s3);

		//oletussääntö viimeisenä: tyhjä arvo osuu aina
		Saanto s4 = new Saanto();
		s4.setJarjestysnumero(1000);
		s4.setKentta("ovityyppi");
		s4.setVertailu("sisaltaa");
		s4.setArvo("");
		s4.setSarjatyyppi(OLETUS_SARJATYYPPI);
		oletukset.add(s4);

		tallenna_saannot(oletukset);
	}

	private static void luo_oletuskoot() {
		List<Kokoasetus> oletukset = new Vector<Kokoasetus>();
		for (String sarjatyyppi : SARJATYYPIT) {
			Kokoasetus asetus = new Kokoasetus();
			asetus.setSarjatyyppi(sarjatyyppi);
			if ("Paneeliovet".equals(sarjatyyppi) || IKKUNAT.equals(sarjatyyppi)) {
				asetus.setMaksimikoko(20);
			} else {
				asetus.setMaksimikoko(25);
			}
			oletukset.add(asetus);
		}
		tallenna_koot(oletukset);
	}
}