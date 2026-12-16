package fi.edux;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Vector;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.Session;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;

import fi.edux.Tilauskanta.Tilaussarja;
import fi.edux.Tilauskanta.Tilaussarja_wrapper;
import fi.edux.Tilauskanta.Tilaussisalto;

/**
 * Paivien tasapainotuksen uudet toiminnot ERILLISENA luokkana (11/2026):
 * tekemisjarjestys paivan sisalla, viikkosiirto paivanakymasta ja
 * automaattinen raaka paivakuormitus.
 * 
 * Luokka ei muuta Tilauskanta-luokkaa eika muita nykyisia tiedostoja. Se
 * kayttaa Tilauskannan julkisia metodeja ja Paivakuormitus.xsp-sivun
 * viewScope-muuttujia:
 * - jarjestykset: tilaussarjaid -> jarjestysnumero (kentta tuotantojarjestys)
 * - norjat: tilaussarjaid -> Viennin ovien (HDF Norja) kappalemaara
 * - kasin: tilaussarjaid -> "1", jos paiva on vaihdettu kasin talla sivulla
 *   (kentta paiva_kasin); automaattijako ei siirra naita sarjoja
 * 
 * Kaikki metodit ovat staattisia, joten faces-config.xml:aan ei tarvita
 * muutoksia. Kutsu SSJS:sta: fi.edux.Paivakuormitus.metodi(...)
 */
public class Paivakuormitus implements Serializable {
	private static final long serialVersionUID = 1L;

	private static final List<String> PAIVAT = Arrays.asList("ma", "ti", "ke",
			"to", "pe");

	// Paivakohtaiset valmistumismaarat (kpl / paiva) rakenteittain.
	// Muut-ryhmalle ei ole paivakapasiteettia.
	public static LinkedHashMap<String, Integer> paivakapasiteetit() {
		LinkedHashMap<String, Integer> kapasiteetit = new LinkedHashMap<String, Integer>();
		kapasiteetit.put("HDF- Norja", 25);
		kapasiteetit.put("HDF", 60);
		kapasiteetit.put("POA", 20);
		kapasiteetit.put("Paneeli", 2);
		return kapasiteetit;
	}

	// ---------------------------------------------------------------
	// Apumetodit
	// ---------------------------------------------------------------

	private static double norjamaara(HashMap<String, Double> norjat,
			Tilaussarja_wrapper tsw) {
		if (norjat == null || tsw.getTilaussarjaid() == null) {
			return 0;
		}
		Double maara = norjat.get(tsw.getTilaussarjaid());
		if (maara == null) {
			return 0;
		}
		return maara;
	}

	// Tilauskannassa Viennin ovet (= HDF Norja) lasketaan HDF-maaraan, joten
	// tassa HDF = hdf - norja ja Norja luetaan norjat-kartasta
	private static double rakenteen_maara(Tilaussarja_wrapper tsw,
			HashMap<String, Double> norjat, String rakenne) {
		Tilaussisalto sisalto = tsw.getTilaussisalto();
		if (sisalto == null) {
			return 0;
		}
		if ("HDF- Norja".equals(rakenne)) {
			return Paivakuormitus.norjamaara(norjat, tsw);
		}
		if ("HDF".equals(rakenne)) {
			double hdf = sisalto.getHdf()
					- Paivakuormitus.norjamaara(norjat, tsw);
			return hdf < 0 ? 0 : hdf;
		}
		if ("POA".equals(rakenne)) {
			return sisalto.getPoa();
		}
		if ("Paneeli".equals(rakenne)) {
			return sisalto.getPaneeli();
		}
		if ("Muut".equals(rakenne)) {
			return sisalto.getMuut();
		}
		return 0;
	}

	private static double jarjestys(HashMap<String, Double> jarjestykset,
			Tilaussarja_wrapper tsw) {
		if (jarjestykset == null || tsw.getTilaussarjaid() == null) {
			return 0;
		}
		Double j = jarjestykset.get(tsw.getTilaussarjaid());
		if (j == null) {
			return 0;
		}
		return j;
	}

	// Sarjan paiva sellaisena kuin se on tallennettu ("" = ei asetettu,
	// jolloin sarja nakyy oletuksena keskiviikolla)
	private static String tallennettu_paiva(Tilauskanta tk,
			Tilaussarja_wrapper tsw) {
		Tilaussarja ts = tk.getTilaussarjatByTilaussarjaid().get(
				tsw.getTilaussarjaid());
		if (ts == null || ts.getToivottu_tuotantopaiva() == null) {
			return "";
		}
		return ts.getToivottu_tuotantopaiva();
	}

	// Vertailu, jossa numerot verrataan lukuina: "sarja 5" ennen "sarja 12"
	public static int luonnollinen_vertailu(String a, String b) {
		if (a == null) {
			a = "";
		}
		if (b == null) {
			b = "";
		}
		a = a.toLowerCase();
		b = b.toLowerCase();
		int i = 0;
		int j = 0;
		while (i < a.length() && j < b.length()) {
			char ca = a.charAt(i);
			char cb = b.charAt(j);
			if (Character.isDigit(ca) && Character.isDigit(cb)) {
				int alku_a = i;
				int alku_b = j;
				while (i < a.length() && Character.isDigit(a.charAt(i))) {
					i++;
				}
				while (j < b.length() && Character.isDigit(b.charAt(j))) {
					j++;
				}
				String numero_a = a.substring(alku_a, i).replaceFirst(
						"^0+(?!$)", "");
				String numero_b = b.substring(alku_b, j).replaceFirst(
						"^0+(?!$)", "");
				if (numero_a.length() != numero_b.length()) {
					return numero_a.length() - numero_b.length();
				}
				int tulos = numero_a.compareTo(numero_b);
				if (tulos != 0) {
					return tulos;
				}
			} else {
				if (ca != cb) {
					return ca - cb;
				}
				i++;
				j++;
			}
		}
		return (a.length() - i) - (b.length() - j);
	}

	private static Comparator<Tilaussarja_wrapper> nimivertailu = new Comparator<Tilaussarja_wrapper>() {
		public int compare(Tilaussarja_wrapper t1, Tilaussarja_wrapper t2) {
			int tulos = Paivakuormitus.luonnollinen_vertailu(t1
					.getSarjan_nimi(), t2.getSarjan_nimi());
			if (tulos != 0) {
				return tulos;
			}
			String id1 = t1.getTilaussarjaid() == null ? "" : t1
					.getTilaussarjaid();
			String id2 = t2.getTilaussarjaid() == null ? "" : t2
					.getTilaussarjaid();
			return id1.compareTo(id2);
		}
	};

	// Sarja on rastissa, kun sen toimitusviikko on ennen kuluvaa viikkoa ja
	// siina on viela lavoittamattomia ovia. Sama viikkovertailu kuin
	// Kuormitus-sivun Rasti-nakymassa.
	public static boolean on_rastissa(Tilaussarja_wrapper tsw) {
		try {
			if (tsw == null || tsw.getToimitusviikko() == null
					|| tsw.getToimitusvuosi() == null) {
				return false;
			}
			Tilaussisalto s = tsw.getTilaussisalto();
			if (s == null) {
				return false;
			}
			double jaljella = (s.getHdf() + s.getHdf_norja() + s.getPoa()
					+ s.getPaneeli() + s.getMuut())
					- (s.getHdf_lavoitettu() + s.getHdf_lavoitettu_norja()
							+ s.getPoa_lavoitettu() + s.getPaneeli_lavoitettu() + s
							.getMuut_lavoitettu());
			if (jaljella <= 0) {
				return false;
			}
			Calendar taman_viikon_ma = Calendar.getInstance();
			taman_viikon_ma.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
			taman_viikon_ma.set(Calendar.HOUR_OF_DAY, 0);
			taman_viikon_ma.set(Calendar.MINUTE, 0);
			taman_viikon_ma.set(Calendar.SECOND, 0);
			taman_viikon_ma.set(Calendar.MILLISECOND, 0);
			Calendar toimitus = Calendar.getInstance();
			toimitus.set(Calendar.YEAR, Integer.parseInt(tsw
					.getToimitusvuosi().trim()));
			toimitus.set(Calendar.WEEK_OF_YEAR, Integer.parseInt(tsw
					.getToimitusviikko().trim()));
			toimitus.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
			toimitus.set(Calendar.HOUR_OF_DAY, 0);
			toimitus.set(Calendar.MINUTE, 0);
			toimitus.set(Calendar.SECOND, 0);
			toimitus.set(Calendar.MILLISECOND, 0);
			return toimitus.before(taman_viikon_ma);
		} catch (Exception e) {
			return false;
		}
	}

	private static HashSet<String> rastisarjat(List<Tilaussarja_wrapper> sarjat) {
		HashSet<String> rastit = new HashSet<String>();
		for (Tilaussarja_wrapper tsw : sarjat) {
			if (tsw.getTilaussarjaid() != null
					&& Paivakuormitus.on_rastissa(tsw)) {
				rastit.add(tsw.getTilaussarjaid());
			}
		}
		return rastit;
	}

	// Paivan sisainen jarjestys: ensin numeroidut numerojarjestyksessa,
	// sitten numeroimattomat nimen mukaan
	private static Comparator<Tilaussarja_wrapper> paivajarjestysvertailu(
			final HashMap<String, Double> jarjestykset) {
		return new Comparator<Tilaussarja_wrapper>() {
			public int compare(Tilaussarja_wrapper t1, Tilaussarja_wrapper t2) {
				double j1 = Paivakuormitus.jarjestys(jarjestykset, t1);
				double j2 = Paivakuormitus.jarjestys(jarjestykset, t2);
				if (j1 > 0 && j2 > 0) {
					if (j1 != j2) {
						return j1 < j2 ? -1 : 1;
					}
				} else if (j1 > 0) {
					return -1;
				} else if (j2 > 0) {
					return 1;
				}
				return nimivertailu.compare(t1, t2);
			}
		};
	}

	private static boolean rakenne_ok(Tilaussarja_wrapper tsw, String rakenne) {
		if (rakenne == null || "Kaikki".equals(rakenne)) {
			return true;
		}
		Tilaussisalto sisalto = tsw.getTilaussisalto();
		if (sisalto == null) {
			return false;
		}
		if ("hdf".equals(rakenne)) {
			return sisalto.getHdf() > 0 || sisalto.getHdf_norja() > 0;
		}
		if ("poa".equals(rakenne)) {
			return sisalto.getPoa() > 0;
		}
		if ("paneeli".equals(rakenne)) {
			return sisalto.getPaneeli() > 0;
		}
		if ("muut".equals(rakenne)) {
			return sisalto.getMuut() > 0;
		}
		return false;
	}

	// Tunniste, jolla jaon perumistiedot liitetaan sarjan tuotantoviikkoon
	private static String jakomerkki(Tilaussarja_wrapper tsw) {
		return tsw.getTuotantoviikko() + "/" + tsw.getTuotantovuosi();
	}

	private static int sarjan_indeksi(List<Tilaussarja_wrapper> lista,
			String tilaussarjaid) {
		for (int i = 0; i < lista.size(); ++i) {
			if (tilaussarjaid.equals(lista.get(i).getTilaussarjaid())) {
				return i;
			}
		}
		return -1;
	}

	// Numeroi listan 1..n jarjestykset-karttaan ja palauttaa sarjat, joiden
	// numero muuttui
	private static List<Tilaussarja_wrapper> numeroi_sarjat(
			List<Tilaussarja_wrapper> lista,
			HashMap<String, Double> jarjestykset) {
		List<Tilaussarja_wrapper> muuttuneet = new Vector<Tilaussarja_wrapper>();
		for (int i = 0; i < lista.size(); ++i) {
			Tilaussarja_wrapper tsw = lista.get(i);
			if (Paivakuormitus.jarjestys(jarjestykset, tsw) != i + 1) {
				jarjestykset.put(tsw.getTilaussarjaid(), new Double(i + 1));
				muuttuneet.add(tsw);
			}
		}
		return muuttuneet;
	}

	// Tallentaa sarjojen jarjestysnumerot ja uudet paivat (jos annettu)
	// tilaussarjadokumentteihin. Kentta tuotantojarjestys on uusi, eika
	// nykyinen jarjestelma lue sita.
	private static void tallenna(View tilaussarjahaku,
			List<Tilaussarja_wrapper> sarjat,
			HashMap<String, Double> jarjestykset,
			HashMap<String, String> uudet_paivat, boolean jako)
			throws Exception {
		for (Tilaussarja_wrapper tsw : sarjat) {
			if (tsw.getTilaussarjaid() == null) {
				continue;
			}
			Document doc = tilaussarjahaku.getDocumentByKey(tsw
					.getTilaussarjaid(), true);
			if (doc != null) {
				if (jako) {
					// Otetaan talteen tila ennen jakoa, jotta jaon voi perua.
					// Jos saman viikon aiempi jako on viela perumatta,
					// sailytetaan sen tiedot (= tila ennen ensimmaista jakoa).
					String jakomerkki = Paivakuormitus.jakomerkki(tsw);
					if (!jakomerkki.equals(doc
							.getItemValueString("jako_peruttavissa"))) {
						doc.replaceItemValue("jako_ed_paiva", doc
								.getItemValueString("toivottu_tuotantopaiva"));
						doc.replaceItemValue("jako_ed_jarjestys", new Double(
								doc.getItemValueDouble("tuotantojarjestys")));
						doc.replaceItemValue("jako_peruttavissa", jakomerkki);
					}
				}
				doc.replaceItemValue("tuotantojarjestys", new Double(
						Paivakuormitus.jarjestys(jarjestykset, tsw)));
				if (uudet_paivat != null
						&& uudet_paivat.get(tsw.getTilaussarjaid()) != null) {
					doc.replaceItemValue("toivottu_tuotantopaiva", uudet_paivat
							.get(tsw.getTilaussarjaid()));
				}
				doc.save();
				doc.recycle();
			}
		}
	}

	private static void tallenna(List<Tilaussarja_wrapper> sarjat,
			HashMap<String, Double> jarjestykset) {
		if (sarjat == null || sarjat.size() == 0) {
			return;
		}
		Database db = null;
		View view = null;
		try {
			db = new Basics().getSession().getDatabase("",
					"tuotannon_ohjaus.nsf");
			view = db.getView("TilaussarjatByTilaussarjaID");
			Paivakuormitus.tallenna(view, sarjat, jarjestykset, null, false);
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(view, db);
	}

	// ---------------------------------------------------------------
	// Sivun lataus
	// ---------------------------------------------------------------

	// Lukee yhdella lapikaynnilla kaikkien tilaussarjojen jarjestysnumerot
	// (vain > 0) ja tiedon kasin vaihdetusta paivasta annettuihin karttoihin
	public static void lue_sarjatiedot(HashMap<String, Double> jarjestykset,
			HashMap<String, String> kasin) {
		Database db = null;
		View view = null;
		ViewEntryCollection vec = null;
		ViewEntry ve = null;
		ViewEntry next_ve = null;
		try {
			db = new Basics().getSession().getDatabase("",
					"tuotannon_ohjaus.nsf");
			view = db.getView("TilaussarjatByTilaussarjaID");
			view.setAutoUpdate(false);
			vec = view.getAllEntries();
			ve = vec.getFirstEntry();
			while (ve != null) {
				if (ve.isDocument()) {
					Document doc = ve.getDocument();
					String tilaussarjaid = doc
							.getItemValueString("tilaussarjaid");
					double jarjestys = doc
							.getItemValueDouble("tuotantojarjestys");
					if (jarjestys > 0) {
						jarjestykset.put(tilaussarjaid, new Double(jarjestys));
					}
					if ("1".equals(doc.getItemValueString("paiva_kasin"))) {
						kasin.put(tilaussarjaid, "1");
					}
					doc.recycle();
				}
				next_ve = vec.getNextEntry(ve);
				ve.recycle();
				ve = next_ve;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(ve, next_ve, vec, view, db);
	}

	// Laskee viikon sarjojen Viennin ovien (HDF Norja) maarat
	// norjat-karttaan. Jo lasketut sarjat ohitetaan, joten ovidokumentit
	// luetaan vain kerran per sarja.
	public static void tayta_norjat(Tilauskanta tk,
			HashMap<String, Double> norjat,
			HashMap<String, Tilaussarja_wrapper> data, String viikko) {
		if (tk == null || norjat == null || data == null || viikko == null) {
			return;
		}
		List<Tilaussarja_wrapper> puuttuvat = new Vector<Tilaussarja_wrapper>();
		for (Tilaussarja_wrapper tsw : data.values()) {
			if (tsw.getTilaussarjaid() != null
					&& viikko.equals(tsw.getTuotantoviikko())
					&& !norjat.containsKey(tsw.getTilaussarjaid())) {
				puuttuvat.add(tsw);
			}
		}
		if (puuttuvat.size() == 0) {
			return;
		}
		Database db = null;
		View view = null;
		try {
			db = new Basics().getSession().getDatabase("",
					"edux/ovihallinta.nsf");
			view = db.getView("(ovetbyOviID)");
			view.setAutoUpdate(false);
			for (Tilaussarja_wrapper tsw : puuttuvat) {
				double norja = 0;
				List<Tilaussisalto> ovet = tk.getOvetbytilaussarjaid().get(
						tsw.getTilaussarjaid());
				if (ovet != null) {
					for (Tilaussisalto ovi : ovet) {
						if (ovi.getHdf() > 0 && ovi.getOviid() != null) {
							Document doc = view.getDocumentByKey(
									ovi.getOviid(), true);
							if (doc != null) {
								if ("Viennin ovet".equals(doc
										.getItemValueString("oviluokka"))) {
									norja += ovi.getHdf();
								}
								doc.recycle();
							}
						}
					}
				}
				norjat.put(tsw.getTilaussarjaid(), new Double(norja));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(view, db);
	}

	// ---------------------------------------------------------------
	// Sakkokohteet
	// ---------------------------------------------------------------

	// Sakkokohde = tilaus, jonka Tilaus-dokumentilla (ovihallinta) on kentta
	// Sakkokohde = "Kylla" (ks. luokka Sakkokohde). Sarja on sakkosarja, kun
	// siina on yhdenkin sakkokohteen ovia. Tieto pidetaan jarjestykset-
	// kartassa avaimella "sakko@<tilaussarjaid>" (1 = sakkosarja, 0 = ei),
	// jotta kaikki jarjestysta kasittelevat metodit nakevat sen ilman
	// uusia parametreja. Kartan muut avaimet ovat tilaussarjaid:ita.
	private static final String SAKKOAVAIN = "sakko@";

	public static boolean on_sakkosarja(HashMap<String, Double> jarjestykset,
			Tilaussarja_wrapper tsw) {
		if (jarjestykset == null || tsw == null
				|| tsw.getTilaussarjaid() == null) {
			return false;
		}
		Double d = jarjestykset.get(SAKKOAVAIN + tsw.getTilaussarjaid());
		return d != null && d.doubleValue() > 0;
	}

	// Lukee viikon sarjojen tilauksilta sakkotiedon. Jokainen sarja luetaan
	// vain kerran sivun latauksen aikana. sakot-karttaan (saa olla null)
	// tulee kortilla naytettava teksti, tyhja jos sarja ei ole sakkosarja.
	// Tilauksia vain luetaan, mitaan ei tallenneta.
	public static void tayta_sakot(Tilauskanta tk,
			HashMap<String, Double> jarjestykset,
			HashMap<String, String> sakot,
			HashMap<String, Tilaussarja_wrapper> data, String viikko) {
		if (tk == null || jarjestykset == null || data == null
				|| viikko == null) {
			return;
		}
		List<Tilaussarja_wrapper> puuttuvat = new Vector<Tilaussarja_wrapper>();
		for (Tilaussarja_wrapper tsw : data.values()) {
			if (tsw.getTilaussarjaid() == null
					|| !viikko.equals(tsw.getTuotantoviikko())) {
				continue;
			}
			boolean luettu = sakot != null ? sakot.containsKey(tsw
					.getTilaussarjaid()) : jarjestykset
					.containsKey(SAKKOAVAIN + tsw.getTilaussarjaid());
			if (!luettu) {
				puuttuvat.add(tsw);
			}
		}
		if (puuttuvat.size() == 0) {
			return;
		}
		Database db = null;
		View view = null;
		Document doc = null;
		try {
			db = new Basics().getSession().getDatabase("",
					"edux/ovihallinta.nsf");
			view = db.getView("(tilauksetbyTilausID)");
			view.setAutoUpdate(false);
			// tilausid -> sakkoteksti, tyhja jos tilaus ei ole sakkokohde
			HashMap<String, String> tilausten_sakot = new HashMap<String, String>();
			for (Tilaussarja_wrapper tsw : puuttuvat) {
				// tilausnumerot sarjan ovilta
				HashMap<String, String> tilausnumerot = new HashMap<String, String>();
				List<Tilaussisalto> ovet = tk.getOvetbytilaussarjaid().get(
						tsw.getTilaussarjaid());
				if (ovet != null) {
					for (Tilaussisalto ovi : ovet) {
						if (ovi.getTilausid() != null
								&& ovi.getTilausnumero() != null) {
							tilausnumerot.put(ovi.getTilausid(), ovi
									.getTilausnumero());
						}
					}
				}
				List<String> tilausidt = new Vector<String>();
				if (tsw.getTilausidt() != null) {
					tilausidt.addAll(tsw.getTilausidt());
				}
				for (String tilausid : tilausnumerot.keySet()) {
					if (!tilausidt.contains(tilausid)) {
						tilausidt.add(tilausid);
					}
				}
				String teksti = "";
				for (String tilausid : tilausidt) {
					if (tilausid == null || "".equals(tilausid)) {
						continue;
					}
					String sakko = tilausten_sakot.get(tilausid);
					if (sakko == null) {
						sakko = "";
						doc = view.getDocumentByKey(tilausid, true);
						if (doc != null) {
							if ("Kyllä".equals(doc
									.getItemValueString("Sakkokohde"))) {
								String nro = tilausnumerot.get(tilausid);
								if (nro == null || "".equals(nro)) {
									nro = doc
											.getItemValueString("Tilausnumero");
								}
								sakko = (nro == null || "".equals(nro)) ? "sakkotilaus"
										: "tilaus " + nro;
								String pvm = Paivakuormitus
										.sakkopvm_naytto(doc
												.getItemValueString("SakkoPvmTeksti"));
								if (!"".equals(pvm)) {
									sakko += ", sovittu toimitus " + pvm;
									String klo = doc
											.getItemValueString("SakkoKlo");
									if (klo != null && !"".equals(klo)) {
										sakko += " klo " + klo;
									}
								}
							}
							doc.recycle();
							doc = null;
						}
						tilausten_sakot.put(tilausid, sakko);
					}
					if (!"".equals(sakko)) {
						teksti += ("".equals(teksti) ? "SAKKO: " : "; ")
								+ sakko;
					}
				}
				jarjestykset.put(SAKKOAVAIN + tsw.getTilaussarjaid(),
						new Double("".equals(teksti) ? 0 : 1));
				if (sakot != null) {
					sakot.put(tsw.getTilaussarjaid(), teksti);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, view, db);
	}

	// yyyy-MM-dd -> d.M.yyyy
	private static String sakkopvm_naytto(String iso) {
		try {
			if (iso == null || "".equals(iso.trim())) {
				return "";
			}
			String[] osat = iso.trim().split("-");
			if (osat.length != 3) {
				return iso.trim();
			}
			return Integer.parseInt(osat[2]) + "." + Integer.parseInt(osat[1])
					+ "." + osat[0];
		} catch (Exception e) {
			return iso;
		}
	}

	private static HashSet<String> sakkosarjat(
			List<Tilaussarja_wrapper> sarjat,
			HashMap<String, Double> jarjestykset) {
		HashSet<String> sakot = new HashSet<String>();
		for (Tilaussarja_wrapper tsw : sarjat) {
			if (Paivakuormitus.on_sakkosarja(jarjestykset, tsw)) {
				sakot.add(tsw.getTilaussarjaid());
			}
		}
		return sakot;
	}

	// Sakkosarjat ensin, sitten rastissa olevat, muuten annettu jarjestys
	private static Comparator<Tilaussarja_wrapper> karkisarjat_ensin(
			final HashSet<String> sakot, final HashSet<String> rastit,
			final Comparator<Tilaussarja_wrapper> muuten) {
		return new Comparator<Tilaussarja_wrapper>() {
			public int compare(Tilaussarja_wrapper t1, Tilaussarja_wrapper t2) {
				boolean s1 = sakot.contains(t1.getTilaussarjaid());
				boolean s2 = sakot.contains(t2.getTilaussarjaid());
				if (s1 != s2) {
					return s1 ? -1 : 1;
				}
				boolean r1 = rastit.contains(t1.getTilaussarjaid());
				boolean r2 = rastit.contains(t2.getTilaussarjaid());
				if (r1 != r2) {
					return r1 ? -1 : 1;
				}
				return muuten.compare(t1, t2);
			}
		};
	}

	// ---------------------------------------------------------------
	// Luvatut toimitukset
	// ---------------------------------------------------------------

	// Kuormittaja voi merkita tilaukselle ajankohdan, jolle han on tilauksen
	// luvannut. Tieto tallennetaan Tilaus-dokumentille (ovihallinta) omiin
	// kenttiinsa, joita mikaan muu ei kasittele:
	//   LuvattuPvm        pvm     luvattu paiva (nakymia ja lajittelua varten)
	//   LuvattuPvmTeksti  teksti  sama paiva muodossa yyyy-MM-dd
	//   LuvattuKlo        teksti  kellonaika HH:mm (voi olla tyhja)
	//   LuvattuKirjaaja   teksti  kuka merkitsi
	//   LuvattuKirjattu   teksti  milloin merkittiin
	// Muutos kirjataan lisaksi tilauksen Historia-kenttaan.

	/** Yhden tilauksen lupaus muokkauslomakkeella. */
	public static class Lupaus implements Serializable {
		private static final long serialVersionUID = 1L;
		private String tilausid = "";
		private String tilausnumero = "";
		private String merkki = "";
		private String pvm = "";
		private String klo = "";
		private String alkup_pvm = "";
		private String alkup_klo = "";

		public String getTilausid() {
			return tilausid;
		}

		public String getTilausnumero() {
			return tilausnumero;
		}

		public String getMerkki() {
			return merkki;
		}

		/** Paiva muodossa yyyy-MM-dd (selaimen paivamaarakentan muoto). */
		public String getPvm() {
			return pvm;
		}

		public void setPvm(String pvm) {
			this.pvm = pvm == null ? "" : pvm.trim();
		}

		public String getKlo() {
			return klo;
		}

		public void setKlo(String klo) {
			this.klo = klo == null ? "" : klo.trim();
		}

		public void tyhjenna() {
			this.pvm = "";
			this.klo = "";
		}
	}

	private static final String LUPAUS_ISO = "yyyy-MM-dd";

	// Hyvaksyy muodot yyyy-MM-dd ja pp.kk.vvvv
	private static Date lupaus_parsi_pvm(String s) {
		if (s == null || "".equals(s.trim())) {
			return null;
		}
		String[] muodot = { LUPAUS_ISO, "d.M.yyyy" };
		for (int i = 0; i < muodot.length; i++) {
			try {
				SimpleDateFormat f = new SimpleDateFormat(muodot[i]);
				f.setLenient(false);
				Date d = f.parse(s.trim());
				Calendar c = Calendar.getInstance();
				c.setTime(d);
				if (c.get(Calendar.YEAR) >= 2000 && c.get(Calendar.YEAR) <= 2100) {
					return d;
				}
			} catch (Exception e) {
				// kokeillaan seuraavaa muotoa
			}
		}
		return null;
	}

	// Palauttaa kellonajan muodossa HH:mm tai null, jos virheellinen
	private static String lupaus_normalisoi_klo(String s) {
		if (s == null) {
			return null;
		}
		String k = s.trim().replace('.', ':');
		if (!k.matches("^\\d{1,2}:\\d{2}(:\\d{2})?$")) {
			return null;
		}
		String[] osat = k.split(":");
		int h = Integer.parseInt(osat[0]);
		int m = Integer.parseInt(osat[1]);
		if (h > 23 || m > 59) {
			return null;
		}
		return (h < 10 ? "0" : "") + h + ":" + (m < 10 ? "0" : "") + m;
	}

	// Esim. "pe 27.11. klo 12:00"
	private static String lupaus_naytto(String iso, String klo) {
		Date pvm = lupaus_parsi_pvm(iso);
		if (pvm == null) {
			return "";
		}
		String s = new SimpleDateFormat("EEE d.M.", new Locale("fi", "FI"))
				.format(pvm);
		if (klo != null && !"".equals(klo)) {
			s += " klo " + klo;
		}
		return s;
	}

	// Sarjan tilausten id:t ja numerot (id -> numero) sarjan ovilta ja
	// sarjan omasta tilauslistasta
	private static LinkedHashMap<String, String> sarjan_tilaukset(
			Tilauskanta tk, Tilaussarja_wrapper tsw) {
		LinkedHashMap<String, String> tilaukset = new LinkedHashMap<String, String>();
		List<Tilaussisalto> ovet = tk.getOvetbytilaussarjaid().get(
				tsw.getTilaussarjaid());
		if (ovet != null) {
			for (Tilaussisalto ovi : ovet) {
				if (ovi.getTilausid() != null && !"".equals(ovi.getTilausid())) {
					tilaukset.put(ovi.getTilausid(),
							ovi.getTilausnumero() == null ? "" : ovi
									.getTilausnumero());
				}
			}
		}
		if (tsw.getTilausidt() != null) {
			for (String tilausid : tsw.getTilausidt()) {
				if (tilausid != null && !"".equals(tilausid)
						&& !tilaukset.containsKey(tilausid)) {
					tilaukset.put(tilausid, "");
				}
			}
		}
		return tilaukset;
	}

	/**
	 * Lukee viikon sarjojen tilauksilta luvatut ajankohdat. Jokainen sarja
	 * luetaan vain kerran, kunnes kartta tyhjennetaan (tallennuksen jalkeen).
	 * Kartan arvo: "aikaisin luvattu paiva (yyyy-MM-dd)|kortin teksti", tyhja
	 * jos sarjan tilauksille ei ole luvattu mitaan.
	 */
	public static void tayta_lupaukset(Tilauskanta tk,
			HashMap<String, String> lupaukset,
			HashMap<String, Tilaussarja_wrapper> data, String viikko) {
		if (tk == null || lupaukset == null || data == null || viikko == null) {
			return;
		}
		List<Tilaussarja_wrapper> puuttuvat = new Vector<Tilaussarja_wrapper>();
		for (Tilaussarja_wrapper tsw : data.values()) {
			if (tsw.getTilaussarjaid() != null
					&& viikko.equals(tsw.getTuotantoviikko())
					&& !lupaukset.containsKey(tsw.getTilaussarjaid())) {
				puuttuvat.add(tsw);
			}
		}
		if (puuttuvat.size() == 0) {
			return;
		}
		Database db = null;
		View view = null;
		Document doc = null;
		try {
			db = new Basics().getSession().getDatabase("",
					"edux/ovihallinta.nsf");
			view = db.getView("(tilauksetbyTilausID)");
			view.setAutoUpdate(false);
			// tilausid -> {pvm, klo}
			HashMap<String, String[]> luetut = new HashMap<String, String[]>();
			for (Tilaussarja_wrapper tsw : puuttuvat) {
				LinkedHashMap<String, String> tilaukset = Paivakuormitus
						.sarjan_tilaukset(tk, tsw);
				String aikaisin = "";
				String teksti = "";
				for (String tilausid : tilaukset.keySet()) {
					String[] lupaus = luetut.get(tilausid);
					if (lupaus == null) {
						lupaus = new String[] { "", "", "" };
						doc = view.getDocumentByKey(tilausid, true);
						if (doc != null) {
							lupaus[2] = Paivakuormitus.tilausnumero(doc);
							lupaus[0] = doc
									.getItemValueString("LuvattuPvmTeksti");
							lupaus[1] = doc.getItemValueString("LuvattuKlo");
							doc.recycle();
							doc = null;
						}
						luetut.put(tilausid, lupaus);
					}
					String naytto = Paivakuormitus.lupaus_naytto(lupaus[0],
							lupaus[1]);
					if ("".equals(naytto)) {
						continue;
					}
					if ("".equals(aikaisin)
							|| lupaus[0].compareTo(aikaisin) < 0) {
						aikaisin = lupaus[0];
					}
					String nro = tilaukset.get(tilausid);
					if ("".equals(nro)) {
						nro = lupaus[2];
					}
					teksti += ("".equals(teksti) ? "LUVATTU: " : "; ")
							+ ("".equals(nro) ? "" : nro + " ") + naytto;
				}
				lupaukset.put(tsw.getTilaussarjaid(), "".equals(teksti) ? ""
						: aikaisin + "|" + teksti);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, view, db);
	}

	// Tilausnumero tilausdokumentilta (kentta voi olla teksti tai numero)
	private static String tilausnumero(Document doc) {
		try {
			String nro = doc.getItemValueString("Tilausnumero");
			if (nro == null || "".equals(nro)) {
				double d = doc.getItemValueDouble("Tilausnumero");
				nro = d > 0 ? Long.toString(Math.round(d)) : "";
			}
			return nro;
		} catch (Exception e) {
			return "";
		}
	}

	/** Kortin teksti; tyhja, jos sarjan tilauksille ei ole luvattu mitaan. */
	public static String lupausteksti(HashMap<String, String> lupaukset,
			Tilaussarja_wrapper tsw) {
		if (lupaukset == null || tsw == null) {
			return "";
		}
		String arvo = lupaukset.get(tsw.getTilaussarjaid());
		if (arvo == null || arvo.indexOf("|") < 0) {
			return "";
		}
		return arvo.substring(arvo.indexOf("|") + 1);
	}

	/**
	 * true, kun sarjan tuotantopaiva on myohemmin kuin aikaisin sarjan
	 * tilauksille luvattu paiva.
	 */
	public static boolean lupaus_ylittyy(HashMap<String, String> lupaukset,
			Tilaussarja_wrapper tsw) {
		try {
			if (lupaukset == null || tsw == null) {
				return false;
			}
			String arvo = lupaukset.get(tsw.getTilaussarjaid());
			if (arvo == null || arvo.indexOf("|") < 0) {
				return false;
			}
			Date luvattu = lupaus_parsi_pvm(arvo.substring(0, arvo
					.indexOf("|")));
			int paiva = PAIVAT.indexOf(tsw.getTuotantopaiva());
			if (luvattu == null || paiva < 0 || tsw.getTuotantovuosi() == null
					|| tsw.getTuotantoviikko() == null) {
				return false;
			}
			Calendar tuotanto = Calendar.getInstance();
			tuotanto.set(Calendar.YEAR, Integer.parseInt(tsw
					.getTuotantovuosi().trim()));
			tuotanto.set(Calendar.WEEK_OF_YEAR, Integer.parseInt(tsw
					.getTuotantoviikko().trim()));
			tuotanto.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
			tuotanto.add(Calendar.DATE, paiva);
			SimpleDateFormat iso = new SimpleDateFormat(LUPAUS_ISO);
			return iso.format(tuotanto.getTime()).compareTo(
					iso.format(luvattu)) > 0;
		} catch (Exception e) {
			return false;
		}
	}

	/** Sarjan tilaukset ja niiden nykyiset lupaukset muokkauslomakkeelle. */
	public static ArrayList<Lupaus> sarjan_lupaukset(Tilauskanta tk,
			Tilaussarja_wrapper tsw) {
		ArrayList<Lupaus> rivit = new ArrayList<Lupaus>();
		if (tk == null || tsw == null) {
			return rivit;
		}
		Database db = null;
		View view = null;
		Document doc = null;
		try {
			db = new Basics().getSession().getDatabase("",
					"edux/ovihallinta.nsf");
			view = db.getView("(tilauksetbyTilausID)");
			view.setAutoUpdate(false);
			LinkedHashMap<String, String> tilaukset = Paivakuormitus
					.sarjan_tilaukset(tk, tsw);
			for (String tilausid : tilaukset.keySet()) {
				doc = view.getDocumentByKey(tilausid, true);
				if (doc == null) {
					continue;
				}
				Lupaus l = new Lupaus();
				l.tilausid = tilausid;
				l.tilausnumero = tilaukset.get(tilausid);
				if ("".equals(l.tilausnumero)) {
					l.tilausnumero = Paivakuormitus.tilausnumero(doc);
				}
				l.merkki = doc.getItemValueString("merkki");
				l.pvm = doc.getItemValueString("LuvattuPvmTeksti");
				l.klo = doc.getItemValueString("LuvattuKlo");
				l.alkup_pvm = l.pvm;
				l.alkup_klo = l.klo;
				rivit.add(l);
				doc.recycle();
				doc = null;
			}
			Collections.sort(rivit, new Comparator<Lupaus>() {
				public int compare(Lupaus l1, Lupaus l2) {
					return l1.getTilausnumero().compareTo(
							l2.getTilausnumero());
				}
			});
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, view, db);
		return rivit;
	}

	/**
	 * Tallentaa muuttuneet lupaukset tilauksille. Palauttaa tyhjan
	 * merkkijonon, kun kaikki onnistui, muuten virheilmoituksen. Jos
	 * yhdenkin rivin tiedot ovat virheelliset, mitaan ei tallenneta.
	 */
	public static String tallenna_lupaukset(List<Lupaus> rivit) {
		if (rivit == null) {
			return "";
		}
		// tarkistus ennen kuin mitaan tallennetaan
		for (Lupaus l : rivit) {
			if ("".equals(l.pvm) && !"".equals(l.klo)) {
				return "Tilaus " + l.tilausnumero
						+ ": anna päivä, kun annat kellonajan.";
			}
			if (!"".equals(l.pvm) && lupaus_parsi_pvm(l.pvm) == null) {
				return "Tilaus " + l.tilausnumero
						+ ": päivä on virheellinen. Käytä muotoa pp.kk.vvvv.";
			}
			if (!"".equals(l.klo) && lupaus_normalisoi_klo(l.klo) == null) {
				return "Tilaus " + l.tilausnumero
						+ ": kellonaika on virheellinen. Käytä muotoa hh:mm.";
			}
		}
		String viesti = "";
		Database db = null;
		View view = null;
		Document doc = null;
		lotus.domino.DateTime dt = null;
		lotus.domino.Name nimi = null;
		try {
			Session session = new Basics().getSession();
			db = session.getDatabase("", "edux/ovihallinta.nsf");
			view = db.getView("(tilauksetbyTilausID)");
			String kirjaaja = session.getEffectiveUserName();
			try {
				nimi = session.createName(kirjaaja);
				kirjaaja = nimi.getCommon();
			} catch (Exception e) {
				// kaytetaan koko nimea
			}
			for (Lupaus l : rivit) {
				Date pvm = lupaus_parsi_pvm(l.pvm);
				String iso = pvm == null ? "" : new SimpleDateFormat(
						LUPAUS_ISO).format(pvm);
				String klo = "".equals(l.klo) ? "" : lupaus_normalisoi_klo(l.klo);
				if (iso.equals(l.alkup_pvm) && klo.equals(l.alkup_klo)) {
					continue;
				}
				doc = view.getDocumentByKey(l.tilausid, true);
				if (doc == null) {
					viesti += "Tilausta " + l.tilausnumero
							+ " ei löytynyt. ";
					continue;
				}
				String ennen = lupaus_naytto(doc
						.getItemValueString("LuvattuPvmTeksti"), doc
						.getItemValueString("LuvattuKlo"));
				if (pvm != null) {
					// Paiva tallennetaan ilman kellonaikaa; klo 12 varmistaa,
					// ettei aikavyohyke siirra paivaa.
					Calendar c = Calendar.getInstance();
					c.setTime(pvm);
					c.set(Calendar.HOUR_OF_DAY, 12);
					dt = session.createDateTime(c.getTime());
					dt.setAnyTime();
					doc.replaceItemValue("LuvattuPvm", dt);
					doc.replaceItemValue("LuvattuPvmTeksti", iso);
					doc.replaceItemValue("LuvattuKlo", klo);
					doc.replaceItemValue("LuvattuKirjaaja", kirjaaja);
					doc.replaceItemValue("LuvattuKirjattu",
							new SimpleDateFormat("dd.MM.yyyy HH:mm")
									.format(new Date()));
				} else {
					doc.removeItem("LuvattuPvm");
					doc.removeItem("LuvattuPvmTeksti");
					doc.removeItem("LuvattuKlo");
					doc.removeItem("LuvattuKirjaaja");
					doc.removeItem("LuvattuKirjattu");
				}
				String jalkeen = lupaus_naytto(iso, klo);
				String rivi = "\n"
						+ new Date()
						+ ": "
						+ kirjaaja
						+ ": Luvattu toimitus (kuormitus) -> "
						+ ("".equals(jalkeen) ? "poistettu (oli: " + ennen
								+ ")" : jalkeen);
				doc.replaceItemValue("Historia", doc
						.getItemValueString("Historia")
						+ rivi);
				if (doc.save(true, false)) {
					l.pvm = iso;
					l.klo = klo;
					l.alkup_pvm = iso;
					l.alkup_klo = klo;
				} else {
					viesti += "Tilauksen " + l.tilausnumero
							+ " tallennus ei onnistunut. ";
				}
				if (dt != null) {
					dt.recycle();
					dt = null;
				}
				doc.recycle();
				doc = null;
			}
		} catch (Exception e) {
			e.printStackTrace();
			viesti += "Tallennus ei onnistunut: " + e.getMessage();
		}
		Basics.incinerate(dt, nimi, doc, view, db);
		return viesti.trim();
	}

	// ---------------------------------------------------------------
	// Viikon vaihto (puhelinversio)
	// ---------------------------------------------------------------

	/**
	 * Tuotantoviikot, joilla on sarjoja, aikajarjestyksessa (vuosi huomioiden).
	 */
	public static ArrayList<String> viikkolista(
			HashMap<String, Tilaussarja_wrapper> data) {
		ArrayList<String> viikot = new ArrayList<String>();
		if (data == null) {
			return viikot;
		}
		// viikko -> pienin jarjestysavain (vuosi * 100 + viikko)
		final HashMap<String, Integer> avaimet = new HashMap<String, Integer>();
		for (Tilaussarja_wrapper tsw : data.values()) {
			try {
				if (tsw.getTilaussarjaid() == null
						|| tsw.getTuotantoviikko() == null
						|| "".equals(tsw.getTuotantoviikko().trim())) {
					continue;
				}
				String viikko = tsw.getTuotantoviikko().trim();
				int vuosi = 0;
				if (tsw.getTuotantovuosi() != null
						&& !"".equals(tsw.getTuotantovuosi().trim())) {
					vuosi = Integer.parseInt(tsw.getTuotantovuosi().trim());
				}
				int avain = vuosi * 100 + Integer.parseInt(viikko);
				Integer vanha = avaimet.get(viikko);
				if (vanha == null || avain < vanha.intValue()) {
					avaimet.put(viikko, new Integer(avain));
				}
			} catch (Exception e) {
				// sarja, jonka viikko ei ole numero, ohitetaan
			}
		}
		viikot.addAll(avaimet.keySet());
		Collections.sort(viikot, new Comparator<String>() {
			public int compare(String v1, String v2) {
				return avaimet.get(v1).compareTo(avaimet.get(v2));
			}
		});
		return viikot;
	}

	/**
	 * Edellinen (suunta -1) tai seuraava (suunta 1) viikko, jolla on sarjoja.
	 * Jos nykyista viikkoa ei ole listalla, siirrytaan viikkonumerolla.
	 */
	public static String viereinen_viikko(
			HashMap<String, Tilaussarja_wrapper> data, String viikko,
			int suunta) {
		ArrayList<String> viikot = Paivakuormitus.viikkolista(data);
		int i = viikot.indexOf(viikko);
		if (i >= 0) {
			i += suunta;
			if (i < 0 || i >= viikot.size()) {
				return viikko;
			}
			return viikot.get(i);
		}
		try {
			int nro = Integer.parseInt(viikko.trim()) + suunta;
			if (nro < 1) {
				nro = 52;
			}
			if (nro > 53) {
				nro = 1;
			}
			return Integer.toString(nro);
		} catch (Exception e) {
			return viikko;
		}
	}

	// ---------------------------------------------------------------
	// Paivanakyman tiedot
	// ---------------------------------------------------------------

	// Viikon sarjat paivittain tekemisjarjestyksessa. Kartassa on aina
	// kaikki paivat ma-pe (tyhja lista, jos paivalla ei ole sarjoja).
	public static HashMap<String, List<Tilaussarja_wrapper>> viikon_sarjat(
			HashMap<String, Tilaussarja_wrapper> data,
			HashMap<String, Double> jarjestykset, String viikko, String rakenne) {
		HashMap<String, List<Tilaussarja_wrapper>> viikon_sarjat = new HashMap<String, List<Tilaussarja_wrapper>>();
		for (String paiva : PAIVAT) {
			viikon_sarjat.put(paiva, new Vector<Tilaussarja_wrapper>());
		}
		if (data == null || viikko == null) {
			return viikon_sarjat;
		}
		for (Tilaussarja_wrapper tsw : data.values()) {
			if (tsw.getTilaussarjaid() == null
					|| !viikko.equals(tsw.getTuotantoviikko())
					|| !Paivakuormitus.rakenne_ok(tsw, rakenne)) {
				continue;
			}
			List<Tilaussarja_wrapper> lista = viikon_sarjat.get(tsw
					.getTuotantopaiva());
			if (lista == null) {
				lista = new Vector<Tilaussarja_wrapper>();
				viikon_sarjat.put(tsw.getTuotantopaiva(), lista);
			}
			lista.add(tsw);
		}
		// Sakkosarjat aina paivan karkeen, sitten rastissa olevat, sitten
		// jarjestysnumeron ja nimen mukaan
		Comparator<Tilaussarja_wrapper> vertailu = Paivakuormitus
				.paivajarjestysvertailu(jarjestykset);
		for (List<Tilaussarja_wrapper> lista : viikon_sarjat.values()) {
			Collections.sort(lista, Paivakuormitus.karkisarjat_ensin(
					Paivakuormitus.sakkosarjat(lista, jarjestykset),
					Paivakuormitus.rastisarjat(lista), vertailu));
		}
		return viikon_sarjat;
	}

	// Sarjan jarjestysnumero paivan sisalla (1 = tehdaan ensin), avaimena
	// tilaussarjaid. Lasketaan aina kaikista rakenteista.
	public static HashMap<String, Integer> jarjestysnumerot(
			HashMap<String, Tilaussarja_wrapper> data,
			HashMap<String, Double> jarjestykset, String viikko) {
		HashMap<String, Integer> numerot = new HashMap<String, Integer>();
		HashMap<String, List<Tilaussarja_wrapper>> viikon_sarjat = Paivakuormitus
				.viikon_sarjat(data, jarjestykset, viikko, "Kaikki");
		for (List<Tilaussarja_wrapper> lista : viikon_sarjat.values()) {
			for (int i = 0; i < lista.size(); ++i) {
				numerot.put(lista.get(i).getTilaussarjaid(), i + 1);
			}
		}
		return numerot;
	}

	// Kuormat rakenteittain viikon yhdelle paivalle (paiva == null: koko
	// viikko)
	private static LinkedHashMap<String, Double> kuormat_rakenteittain(
			HashMap<String, Tilaussarja_wrapper> data,
			HashMap<String, Double> norjat, String viikko, String paiva) {
		LinkedHashMap<String, Double> kuormat = new LinkedHashMap<String, Double>();
		for (String rakenne : Arrays.asList("HDF", "HDF- Norja", "POA",
				"Paneeli", "Muut")) {
			kuormat.put(rakenne, 0.0);
		}
		if (data == null || viikko == null) {
			return kuormat;
		}
		for (Tilaussarja_wrapper tsw : data.values()) {
			if (tsw.getTilaussarjaid() == null
					|| !viikko.equals(tsw.getTuotantoviikko())
					|| (paiva != null && !paiva.equals(tsw.getTuotantopaiva()))) {
				continue;
			}
			for (String rakenne : kuormat.keySet()) {
				kuormat.put(rakenne, kuormat.get(rakenne)
						+ Paivakuormitus.rakenteen_maara(tsw, norjat, rakenne));
			}
		}
		return kuormat;
	}

	// Kuormitus kapasiteettipalkkeina (HTML): jokaiselle ovityypille palkki,
	// jonka pituus on kuorma / kapasiteetti. Vari kertoo tilanteen:
	// pk-ok = tilaa, pk-taynna = vahintaan 90 %, pk-yli = yli kapasiteetin.
	private static String kuormapalkit(LinkedHashMap<String, Double> kuormat,
			int paivia) {
		LinkedHashMap<String, Integer> kapasiteetit = Paivakuormitus
				.paivakapasiteetit();
		StringBuilder sb = new StringBuilder();
		int yhteensa = 0;
		for (String rakenne : kuormat.keySet()) {
			int maara = (int) Math.round(kuormat.get(rakenne));
			yhteensa += maara;
			Integer paivakapasiteetti = kapasiteetit.get(rakenne);
			String nimi = "HDF- Norja".equals(rakenne) ? "Norja" : rakenne;
			if (paivakapasiteetti == null) {
				if (maara > 0) {
					sb.append("<div class=\"pk-palkki\"><span class=\"pk-nimi\">")
							.append(nimi).append(
									"</span><span class=\"pk-luku\">")
							.append(maara).append("</span></div>");
				}
				continue;
			}
			int kapasiteetti = paivakapasiteetti * paivia;
			int prosentti = kapasiteetti > 0 ? (int) Math.round(100.0 * maara
					/ kapasiteetti) : 0;
			String luokka = "pk-ok";
			if (prosentti > 100) {
				luokka = "pk-yli";
			} else if (prosentti >= 90) {
				luokka = "pk-taynna";
			}
			if (maara == 0) {
				luokka = "pk-tyhja";
			}
			sb.append("<div class=\"pk-palkki ").append(luokka).append(
					"\"><span class=\"pk-nimi\">").append(nimi).append(
					"</span><span class=\"pk-luku\">").append(maara).append(
					" / ").append(kapasiteetti).append(
					"</span><div class=\"pk-ura\"><div class=\"pk-taytto\" style=\"width:")
					.append(Math.min(100, prosentti)).append(
							"%\"></div></div></div>");
		}
		sb.append("<div class=\"pk-yhteensa\">Yhteensä ").append(yhteensa)
				.append(" ovea</div>");
		return sb.toString();
	}

	// Paivasarakkeen otsikon kapasiteettipalkit
	public static String paivan_kuormitus_html(
			HashMap<String, Tilaussarja_wrapper> data,
			HashMap<String, Double> norjat, String viikko, String paiva) {
		if (paiva == null) {
			return "";
		}
		return Paivakuormitus.kuormapalkit(Paivakuormitus
				.kuormat_rakenteittain(data, norjat, viikko, paiva), 1);
	}

	// Koko viikon kapasiteettipalkit (kapasiteetti = 5 x paivakapasiteetti)
	public static String viikon_kuormitus_html(
			HashMap<String, Tilaussarja_wrapper> data,
			HashMap<String, Double> norjat, String viikko) {
		return Paivakuormitus.kuormapalkit(Paivakuormitus
				.kuormat_rakenteittain(data, norjat, viikko, null), PAIVAT
				.size());
	}

	// Paivan kuormitus / paivakapasiteetti rakenteittain paivasarakkeen
	// otsikkoon, esim. "HDF 45/60 · Norja 10/25 · POA 12/20 · Paneeli 1/2"
	public static String paivan_kuormitus(
			HashMap<String, Tilaussarja_wrapper> data,
			HashMap<String, Double> norjat, String viikko, String paiva) {
		if (data == null || viikko == null || paiva == null) {
			return "";
		}
		LinkedHashMap<String, Integer> kapasiteetit = Paivakuormitus
				.paivakapasiteetit();
		LinkedHashMap<String, Double> kuormat = new LinkedHashMap<String, Double>();
		for (String rakenne : Arrays.asList("HDF", "HDF- Norja", "POA",
				"Paneeli", "Muut")) {
			kuormat.put(rakenne, 0.0);
		}
		for (Tilaussarja_wrapper tsw : data.values()) {
			if (tsw.getTilaussarjaid() == null
					|| !viikko.equals(tsw.getTuotantoviikko())
					|| !paiva.equals(tsw.getTuotantopaiva())) {
				continue;
			}
			for (String rakenne : kuormat.keySet()) {
				kuormat.put(rakenne, kuormat.get(rakenne)
						+ Paivakuormitus.rakenteen_maara(tsw, norjat, rakenne));
			}
		}
		StringBuilder sb = new StringBuilder();
		for (String rakenne : kuormat.keySet()) {
			int maara = (int) Math.round(kuormat.get(rakenne));
			Integer kapasiteetti = kapasiteetit.get(rakenne);
			if (kapasiteetti == null && maara == 0) {
				continue;
			}
			if (sb.length() > 0) {
				sb.append(" · ");
			}
			String nimi = "HDF- Norja".equals(rakenne) ? "Norja" : rakenne;
			sb.append(nimi).append(" ").append(maara);
			if (kapasiteetti != null) {
				sb.append("/").append(kapasiteetti);
			}
		}
		return sb.toString();
	}

	// ---------------------------------------------------------------
	// 1. Tekemisjarjestys
	// ---------------------------------------------------------------

	public static void siirra_sarja_ylos(
			HashMap<String, Tilaussarja_wrapper> data,
			HashMap<String, Double> jarjestykset, String viikko,
			String rakenne, Tilaussarja_wrapper tsw) {
		Paivakuormitus.siirra_jarjestysta(data, jarjestykset, viikko, rakenne,
				tsw, -1);
	}

	public static void siirra_sarja_alas(
			HashMap<String, Tilaussarja_wrapper> data,
			HashMap<String, Double> jarjestykset, String viikko,
			String rakenne, Tilaussarja_wrapper tsw) {
		Paivakuormitus.siirra_jarjestysta(data, jarjestykset, viikko, rakenne,
				tsw, 1);
	}

	// Siirtaa sarjan paivan jonossa annetulle jarjestysnumerolle (1 = tehdaan
	// ensin). Valiin jaavat sarjat siirtyvat yhdella eteen- tai taaksepain.
	// Numero tarkoittaa paikkaa paivan kaikkien sarjojen jonossa, vaikka
	// nakyma olisi suodatettu ovityypin mukaan.
	public static void siirra_sarja_kohtaan(
			HashMap<String, Tilaussarja_wrapper> data,
			HashMap<String, Double> jarjestykset, String viikko,
			Tilaussarja_wrapper tsw, String kohta) {
		try {
			if (data == null || jarjestykset == null || viikko == null
					|| tsw == null || tsw.getTilaussarjaid() == null
					|| kohta == null || "".equals(kohta.trim())) {
				return;
			}
			int uusi_indeksi = Integer.parseInt(kohta.trim()) - 1;
			List<Tilaussarja_wrapper> kaikki = Paivakuormitus.viikon_sarjat(
					data, jarjestykset, viikko, "Kaikki").get(
					tsw.getTuotantopaiva());
			if (kaikki == null) {
				return;
			}
			int vanha_indeksi = Paivakuormitus.sarjan_indeksi(kaikki, tsw
					.getTilaussarjaid());
			if (vanha_indeksi < 0) {
				return;
			}
			if (uusi_indeksi < 0) {
				uusi_indeksi = 0;
			}
			if (uusi_indeksi > kaikki.size() - 1) {
				uusi_indeksi = kaikki.size() - 1;
			}
			Tilaussarja_wrapper siirrettava = kaikki.remove(vanha_indeksi);
			kaikki.add(uusi_indeksi, siirrettava);
			Paivakuormitus.tallenna(Paivakuormitus.numeroi_sarjat(kaikki,
					jarjestykset), jarjestykset);
			Paivakuormitus.paivita_tyolistojen_jarjestys(data, jarjestykset,
					viikko, tsw);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	// Siirtaa sarjan paivan jonossa toisen sarjan edelle (ennen_id) tai
	// jonon loppuun, jos ennen_id on tyhja. Kaytetaan raahauksessa.
	private static void siirra_sarja_ennen(
			HashMap<String, Tilaussarja_wrapper> data,
			HashMap<String, Double> jarjestykset, String viikko,
			Tilaussarja_wrapper tsw, String ennen_id) {
		List<Tilaussarja_wrapper> kaikki = Paivakuormitus.viikon_sarjat(data,
				jarjestykset, viikko, "Kaikki").get(tsw.getTuotantopaiva());
		if (kaikki == null) {
			return;
		}
		int vanha_indeksi = Paivakuormitus.sarjan_indeksi(kaikki, tsw
				.getTilaussarjaid());
		if (vanha_indeksi < 0) {
			return;
		}
		Tilaussarja_wrapper siirrettava = kaikki.remove(vanha_indeksi);
		int uusi_indeksi = kaikki.size();
		if (ennen_id != null && !"".equals(ennen_id)) {
			int ennen_indeksi = Paivakuormitus.sarjan_indeksi(kaikki, ennen_id);
			if (ennen_indeksi >= 0) {
				uusi_indeksi = ennen_indeksi;
			}
		}
		kaikki.add(uusi_indeksi, siirrettava);
		Paivakuormitus.tallenna(Paivakuormitus.numeroi_sarjat(kaikki,
				jarjestykset), jarjestykset);
		Paivakuormitus.paivita_tyolistojen_jarjestys(data, jarjestykset,
				viikko, tsw);
	}

	// Raahauksen tallennus: sarja pudotettiin paivalle uusi_paiva sarjan
	// ennen_id edelle (tyhja = paivan viimeiseksi). Paivan vaihto tehdaan
	// samalla tavalla kuin paivanapeilla: Tilauskanta tallentaa paivan,
	// sarja merkitaan kasin siirretyksi ja toiden deadlinet siirtyvat.
	// Palauttaa kayttajalle naytettavan viestin (tyhja = kaikki kunnossa).
	public static String siirra_raahattu(Tilauskanta tk,
			HashMap<String, Tilaussarja_wrapper> data,
			HashMap<String, Double> jarjestykset, HashMap<String, String> kasin,
			String viikko, String tilaussarjaid, String uusi_paiva,
			String ennen_id, boolean saa_vaihtaa_paivaa) {
		try {
			if (tk == null || data == null || jarjestykset == null
					|| kasin == null || viikko == null
					|| tilaussarjaid == null) {
				return "";
			}
			Tilaussarja_wrapper tsw = data.get(tilaussarjaid);
			if (tsw == null || !viikko.equals(tsw.getTuotantoviikko())) {
				return "Siirtoa ei tehty: sarjaa ei löytynyt valitulta viikolta. Lataa sivu uudelleen.";
			}
			String viesti = "";
			if (uusi_paiva != null && PAIVAT.contains(uusi_paiva)
					&& !uusi_paiva.equals(tsw.getTuotantopaiva())) {
				if (!saa_vaihtaa_paivaa) {
					return "Sarjan " + tsw.getSarjan_nimi()
							+ " päivää ei voi vaihtaa: sarja on jo tuotannossa.";
				}
				double siirtopaivat = tk.siirra_sarja_paivalle(tsw, uusi_paiva);
				tsw.setTuotantopaiva(uusi_paiva);
				Paivakuormitus.paiva_vaihdettu_kasin(jarjestykset, kasin, tsw);
				tk.siirraSarja(tilaussarjaid, siirtopaivat);
				viesti = tsw.getSarjan_nimi() + " siirretty päivälle "
						+ uusi_paiva + ".";
			}
			Paivakuormitus.siirra_sarja_ennen(data, jarjestykset, viikko, tsw,
					ennen_id);
			return viesti;
		} catch (Exception e) {
			e.printStackTrace();
			return "Siirto keskeytyi virheeseen (" + e.toString() + ")";
		}
	}

	// Jarjestysnumerovalikon vaihtoehdot paivittain: "1".."n", jossa n on
	// paivan kaikkien sarjojen maara
	public static HashMap<String, List<String>> paivien_numerot(
			HashMap<String, Tilaussarja_wrapper> data, String viikko) {
		HashMap<String, List<String>> numerot = new HashMap<String, List<String>>();
		HashMap<String, List<Tilaussarja_wrapper>> viikon_sarjat = Paivakuormitus
				.viikon_sarjat(data, null, viikko, "Kaikki");
		for (String paiva : viikon_sarjat.keySet()) {
			List<String> lista = new Vector<String>();
			for (int i = 1; i <= viikon_sarjat.get(paiva).size(); ++i) {
				lista.add(Integer.toString(i));
			}
			numerot.put(paiva, lista);
		}
		return numerot;
	}

	// Vaihtaa sarjan paikkaa paivan jonossa nakyvan naapurinsa kanssa ja
	// numeroi paivan sarjat uudelleen
	private static void siirra_jarjestysta(
			HashMap<String, Tilaussarja_wrapper> data,
			HashMap<String, Double> jarjestykset, String viikko,
			String rakenne, Tilaussarja_wrapper tsw, int suunta) {
		try {
			if (data == null || jarjestykset == null || viikko == null
					|| tsw == null || tsw.getTilaussarjaid() == null) {
				return;
			}
			String paiva = tsw.getTuotantopaiva();
			List<Tilaussarja_wrapper> kaikki = Paivakuormitus.viikon_sarjat(
					data, jarjestykset, viikko, "Kaikki").get(paiva);
			List<Tilaussarja_wrapper> nakyvat = Paivakuormitus.viikon_sarjat(
					data, jarjestykset, viikko, rakenne).get(paiva);
			if (kaikki == null || nakyvat == null) {
				return;
			}
			int nakyva_indeksi = Paivakuormitus.sarjan_indeksi(nakyvat, tsw
					.getTilaussarjaid());
			int naapuri_indeksi = nakyva_indeksi + suunta;
			if (nakyva_indeksi < 0 || naapuri_indeksi < 0
					|| naapuri_indeksi >= nakyvat.size()) {
				return;
			}
			int a = Paivakuormitus.sarjan_indeksi(kaikki, tsw
					.getTilaussarjaid());
			int b = Paivakuormitus.sarjan_indeksi(kaikki, nakyvat.get(
					naapuri_indeksi).getTilaussarjaid());
			if (a < 0 || b < 0) {
				return;
			}
			Collections.swap(kaikki, a, b);
			Paivakuormitus.tallenna(Paivakuormitus.numeroi_sarjat(kaikki,
					jarjestykset), jarjestykset);
			Paivakuormitus.paivita_tyolistojen_jarjestys(data, jarjestykset,
					viikko, tsw);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	// Sarja menee paivansa jonon loppuun (kaytetaan viikkosiirrossa)
	public static void nollaa_jarjestys(HashMap<String, Double> jarjestykset,
			Tilaussarja_wrapper tsw) {
		if (jarjestykset == null || tsw == null
				|| tsw.getTilaussarjaid() == null) {
			return;
		}
		if (jarjestykset.remove(tsw.getTilaussarjaid()) != null) {
			List<Tilaussarja_wrapper> sarjat = new Vector<Tilaussarja_wrapper>();
			sarjat.add(tsw);
			Paivakuormitus.tallenna(sarjat, jarjestykset);
		}
	}

	// Kutsutaan, kun sarja siirretaan kasin toiselle paivalle: sarja menee
	// uuden paivan jonon loppuun ja merkitaan kasin asetetuksi, jolloin
	// automaattijako ei enaa siirra sita
	public static void paiva_vaihdettu_kasin(
			HashMap<String, Double> jarjestykset, HashMap<String, String> kasin,
			Tilaussarja_wrapper tsw) {
		if (jarjestykset == null || kasin == null || tsw == null
				|| tsw.getTilaussarjaid() == null) {
			return;
		}
		jarjestykset.remove(tsw.getTilaussarjaid());
		kasin.put(tsw.getTilaussarjaid(), "1");
		Database db = null;
		View view = null;
		Document doc = null;
		try {
			db = new Basics().getSession().getDatabase("",
					"tuotannon_ohjaus.nsf");
			view = db.getView("TilaussarjatByTilaussarjaID");
			doc = view.getDocumentByKey(tsw.getTilaussarjaid(), true);
			if (doc != null) {
				doc.replaceItemValue("tuotantojarjestys", new Double(0));
				doc.replaceItemValue("paiva_kasin", "1");
				// kasin siirrettya sarjaa jaon peruminen ei enaa palauta
				doc.replaceItemValue("jako_peruttavissa", "");
				doc.save();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, view, db);
	}

	// ---------------------------------------------------------------
	// 2. Viikkosiirto paivanakymasta
	// ---------------------------------------------------------------

	// Siirtaa sarjan toiselle tuotantoviikolle (uusi_viikko muodossa
	// viikko/vuosi). Kayttaa samoja Tilauskannan metodeja kuin Viikkojen
	// tasapainotus -nakyman viikkovalinta.
	public static void vaihda_tuotantoviikko(Tilauskanta tk,
			HashMap<String, Tilaussarja_wrapper> data,
			HashMap<String, Double> jarjestykset, Tilaussarja_wrapper tsw,
			String uusi_viikko) {
		try {
			if (tk == null || tsw == null || tsw.getTilaussarjaid() == null
					|| uusi_viikko == null || uusi_viikko.indexOf("/") < 1) {
				return;
			}
			Tilaussarja_wrapper kohde = tsw;
			if (data != null && data.get(tsw.getTilaussarjaid()) != null) {
				kohde = data.get(tsw.getTilaussarjaid());
			}
			String vanha_viikko = kohde.getTuotantoviikko() + "/"
					+ kohde.getTuotantovuosi();
			if (uusi_viikko.equals(vanha_viikko)) {
				return;
			}
			String vanha_valinta = kohde.getTuotantoviikkovalinta();
			kohde.setTuotantoviikkovalinta(uusi_viikko);
			double siirtopaivat = tk.merkkaa_toivottu_tuotantoviikko(kohde);
			if (!uusi_viikko.equals(kohde.getTuotantoviikko() + "/"
					+ kohde.getTuotantovuosi())) {
				// tallennus ei onnistunut, palautetaan valinta
				kohde.setTuotantoviikkovalinta(vanha_valinta);
				return;
			}
			kohde.setTuotantoviikko_lukittu(true);
			Tilaussarja ts = tk.getTilaussarjatByTilaussarjaid().get(
					kohde.getTilaussarjaid());
			if (ts != null) {
				ts.setLukittu_tuotantoviikko(kohde.getTuotantoviikko());
				ts.setLukittu_tuotantovuosi(kohde.getTuotantovuosi());
			}
			if (kohde != tsw) {
				tsw.setTuotantoviikko(kohde.getTuotantoviikko());
				tsw.setTuotantovuosi(kohde.getTuotantovuosi());
				tsw.setTuotantoviikkovalinta(kohde.getTuotantoviikkovalinta());
				tsw.setTuotantoviikko_lukittu(true);
			}
			// uudella viikolla sarja menee paivansa jonon loppuun
			Paivakuormitus.nollaa_jarjestys(jarjestykset, kohde);
			tk.siirraSarja(kohde.getTilaussarjaid(), siirtopaivat);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	// ---------------------------------------------------------------
	// 3. Automaattinen raaka paivakuormitus
	// ---------------------------------------------------------------

	// Sarjan rakenne (sarjassa on vain yhta ovityyppia). null = sarjalla ei
	// ole paivakapasiteettia (Muut).
	private static String sarjan_rakenne(Tilaussarja_wrapper tsw,
			HashMap<String, Double> norjat,
			LinkedHashMap<String, Integer> kapasiteetit) {
		String paarakenne = null;
		double suurin = 0;
		for (String rakenne : kapasiteetit.keySet()) {
			double maara = Paivakuormitus.rakenteen_maara(tsw, norjat, rakenne);
			if (maara > suurin) {
				suurin = maara;
				paarakenne = rakenne;
			}
		}
		return paarakenne;
	}

	// Sijoittaa sarjat jarjestyksessa paiville ma-pe niin, ettei paivan
	// kuorma ylita paivarajaa. Tyhjalle paivalle sarja mahtuu aina.
	// Palauttaa sarjojen paivaindeksit tai null, jos viikko ei riita.
	private static int[] sijoita(double[] maarat, double[] kiintea_kuorma,
			double paivaraja, int ensimmainen_paiva) {
		int[] paivat = new int[maarat.length];
		double[] kuorma = new double[PAIVAT.size()];
		for (int i = 0; i < kuorma.length; ++i) {
			kuorma[i] = kiintea_kuorma[i];
		}
		int paiva = ensimmainen_paiva;
		for (int i = 0; i < maarat.length; ++i) {
			while (paiva < kuorma.length && kuorma[paiva] > 0
					&& kuorma[paiva] + maarat[i] > paivaraja) {
				paiva++;
			}
			if (paiva >= kuorma.length) {
				return null;
			}
			paivat[i] = paiva;
			kuorma[paiva] += maarat[i];
		}
		return paivat;
	}

	// Montako viikon paivaa (ma-pe) on jo mennyt: 0 = viikko on kokonaan
	// edessa, 5 = viikko on kokonaan mennyt. Kuluva paiva ei ole mennyt.
	// Sivu kasittelee viikkoja ilman vuotta, joten vuodeksi valitaan
	// viikon sarjojen tuotantovuosista se, jonka viikko on lahinna tata
	// paivaa.
	private static int menneita_paivia(HashMap<String, Tilaussarja_wrapper> data,
			String viikko) {
		try {
			Calendar tanaan = Calendar.getInstance();
			tanaan.set(Calendar.HOUR_OF_DAY, 12);
			tanaan.set(Calendar.MINUTE, 0);
			tanaan.set(Calendar.SECOND, 0);
			tanaan.set(Calendar.MILLISECOND, 0);
			HashSet<String> vuodet = new HashSet<String>();
			for (Tilaussarja_wrapper tsw : data.values()) {
				if (tsw.getTilaussarjaid() != null
						&& viikko.equals(tsw.getTuotantoviikko())
						&& tsw.getTuotantovuosi() != null) {
					vuodet.add(tsw.getTuotantovuosi().trim());
				}
			}
			Long lahin = null;
			for (String vuosi : vuodet) {
				Calendar maanantai = Calendar.getInstance();
				maanantai.set(Calendar.YEAR, Integer.parseInt(vuosi));
				maanantai.set(Calendar.WEEK_OF_YEAR, Integer.parseInt(viikko
						.trim()));
				maanantai.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
				maanantai.set(Calendar.HOUR_OF_DAY, 12);
				maanantai.set(Calendar.MINUTE, 0);
				maanantai.set(Calendar.SECOND, 0);
				maanantai.set(Calendar.MILLISECOND, 0);
				long paivia = Math.round((tanaan.getTimeInMillis() - maanantai
						.getTimeInMillis()) / 86400000.0);
				if (lahin == null || Math.abs(paivia) < Math.abs(lahin)) {
					lahin = paivia;
				}
			}
			if (lahin == null || lahin <= 0) {
				return 0;
			}
			if (lahin >= PAIVAT.size()) {
				return PAIVAT.size();
			}
			return lahin.intValue();
		} catch (Exception e) {
			e.printStackTrace();
			return 0;
		}
	}

	// Kokoonpanon tyopiste. Paiva tarkoittaa sarjan valmistumispaivaa, joten
	// sarja katsotaan aloitetuksi vasta, kun sen kokoonpano on alkanut.
	private static final String KOKOONPANO_TYOPISTEID = "3E2A79F83412980EC22588590027119C";

	// Kaikkien tuotantopolkujen kokoonpanovaiheiden tunnisteet
	private static HashSet<String> kokoonpanovaiheet(Tilauskanta tk) {
		HashSet<String> vaiheet = new HashSet<String>();
		for (Tuotantopolku tp : tk.getTuotantopolut().values()) {
			for (Tuotantostep ts : tp.getStepit().values()) {
				if (KOKOONPANO_TYOPISTEID.equals(ts.getTyopisteid())
						&& ts.getId() != null) {
					vaiheet.add(ts.getId());
				}
			}
		}
		return vaiheet;
	}

	private static boolean sisaltaa_vaiheen(Document doc, String kentta,
			HashSet<String> vaiheet) throws Exception {
		Vector<?> arvot = doc.getItemValue(kentta);
		for (Object arvo : arvot) {
			String rivi = arvo == null ? "" : arvo.toString();
			int erotin = rivi.indexOf("|");
			if (erotin > 0 && vaiheet.contains(rivi.substring(0, erotin))) {
				return true;
			}
		}
		return false;
	}

	// Sarja on aloitettu, kun siita on jo lavoitettu ovia tai jollakin sen
	// tyolla on kokoonpanon kuittaus tai kokoonpanossa valmiita kappaleita.
	// Aiempien tyovaiheiden (katkonta, prassays, maalaus, materiaalien
	// vastaanotto) kuittaukset eivat tee sarjasta aloitettua.
	private static boolean sarja_aloitettu(View tyotbytilaussarjaid,
			Tilaussarja_wrapper tsw, HashSet<String> kokoonpanovaiheet)
			throws Exception {
		Tilaussisalto s = tsw.getTilaussisalto();
		if (s != null
				&& s.getHdf_lavoitettu() + s.getHdf_lavoitettu_norja()
						+ s.getPoa_lavoitettu() + s.getPaneeli_lavoitettu()
						+ s.getMuut_lavoitettu() > 0) {
			return true;
		}
		boolean aloitettu = false;
		DocumentCollection dc = tyotbytilaussarjaid.getAllDocumentsByKey(tsw
				.getTilaussarjaid(), true);
		Document doc = dc.getFirstDocument();
		while (doc != null) {
			if (Paivakuormitus.sisaltaa_vaiheen(doc, "kuittaukset",
					kokoonpanovaiheet)
					|| Paivakuormitus.sisaltaa_vaiheen(doc,
							"valmiina_kpl_lista", kokoonpanovaiheet)) {
				aloitettu = true;
			}
			Document seuraava = dc.getNextDocument();
			doc.recycle();
			doc = seuraava;
			if (aloitettu) {
				break;
			}
		}
		if (doc != null) {
			doc.recycle();
		}
		dc.recycle();
		return aloitettu;
	}

	// Jakaa viikon sarjat paiville ma-pe:
	// - rakenteittain (HDF, HDF Norja, POA, Paneeli) sarjan nimen mukaisessa
	// jarjestyksessa: "POA 45 sarja 1" ennen "POA 45 sarja 4" ennen
	// "POA 46 sarja 1"
	// - paiva taytetaan enintaan paivakapasiteettiin, sitten siirrytaan
	// seuraavaan paivaan
	// - jos viikon kuorma ei mahdu viiteen paivaan, paivarajaa nostetaan
	// tasaisesti kaikille paiville juuri sen verran etta mahtuu, eika
	// ylijaamaa kasata yhdelle paivalle
	// Talla sivulla kasin siirrettyihin sarjoihin ei kosketa, mutta ne
	// varaavat paivansa kapasiteettia. Sama koskee sarjoja, joiden
	// kokoonpano tai lavoitus on jo alkanut.
	// Kuluvalla viikolla menneille paiville ei sijoiteta mitaan: menneilla
	// paivilla olevat aloittamattomat sarjat jaetaan tasta paivasta
	// eteenpain. Kokonaan menneelle viikolle jakoa ei tehda.
	// Palauttaa yhteenvedon kayttajalle.
	public static String jaa_viikko_paiville(Tilauskanta tk,
			HashMap<String, Tilaussarja_wrapper> data,
			HashMap<String, Double> jarjestykset,
			HashMap<String, Double> norjat, HashMap<String, String> kasin,
			String viikko) {
		if (tk == null || data == null || jarjestykset == null
				|| kasin == null || viikko == null) {
			return "";
		}
		int jaettu = 0;
		int siirretty = 0;
		int kasin_asetetut = 0;
		int aloitetut = 0;
		int ilman_kapasiteettia = 0;
		String ylikuormat = "";
		Database db = null;
		View view = null;
		Database tyot_db = null;
		View tyot_view = null;
		int ensimmainen_paiva = Paivakuormitus.menneita_paivia(data, viikko);
		if (ensimmainen_paiva >= PAIVAT.size()) {
			return "Vko " + viikko
					+ ": viikko on jo mennyt, jakoa ei tehty.";
		}
		HashMap<String, Integer> siirrot = new HashMap<String, Integer>();
		try {
			Paivakuormitus.tayta_norjat(tk, norjat, data, viikko);
			Paivakuormitus.tayta_sakot(tk, jarjestykset, null, data, viikko);
			Session session = new Basics().getSession();
			db = session.getDatabase("", "tuotannon_ohjaus.nsf");
			view = db.getView("TilaussarjatByTilaussarjaID");
			// toiden tila luetaan aina tuotannon kannasta (vain luku)
			tyot_db = session.getDatabase("", "edux/tuotanto.nsf");
			tyot_view = tyot_db.getView("tyotbytilaussarjaid");
			HashSet<String> kokoonpanovaiheet = Paivakuormitus
					.kokoonpanovaiheet(tk);

			LinkedHashMap<String, Integer> kapasiteetit = Paivakuormitus
					.paivakapasiteetit();
			HashMap<String, double[]> kiinteat_kuormat = new HashMap<String, double[]>();
			HashMap<String, List<Tilaussarja_wrapper>> jaettavat = new HashMap<String, List<Tilaussarja_wrapper>>();
			for (String rakenne : kapasiteetit.keySet()) {
				kiinteat_kuormat.put(rakenne, new double[PAIVAT.size()]);
				jaettavat.put(rakenne, new Vector<Tilaussarja_wrapper>());
			}

			for (Tilaussarja_wrapper tsw : data.values()) {
				if (tsw.getTilaussarjaid() == null
						|| !viikko.equals(tsw.getTuotantoviikko())) {
					continue;
				}
				String rakenne = Paivakuormitus.sarjan_rakenne(tsw, norjat,
						kapasiteetit);
				if (rakenne == null) {
					// vain Muut-ovia: ei paivakapasiteettia, jatetaan ennalleen
					ilman_kapasiteettia++;
					continue;
				}
				boolean kasin_asetettu = kasin.containsKey(tsw
						.getTilaussarjaid());
				if (!kasin_asetettu) {
					// Varmistetaan dokumentista, ettei joku muu ole juuri
					// siirtanyt sarjaa kasin
					Document doc = view.getDocumentByKey(
							tsw.getTilaussarjaid(), true);
					if (doc == null) {
						continue;
					}
					if ("1".equals(doc.getItemValueString("paiva_kasin"))) {
						String dokumentin_paiva = doc
								.getItemValueString("toivottu_tuotantopaiva");
						if (!"".equals(dokumentin_paiva)) {
							Tilaussarja ts = tk
									.getTilaussarjatByTilaussarjaid().get(
											tsw.getTilaussarjaid());
							if (ts != null) {
								ts.setToivottu_tuotantopaiva(dokumentin_paiva);
							}
							tsw.setTuotantopaiva(dokumentin_paiva);
						}
						kasin.put(tsw.getTilaussarjaid(), "1");
						kasin_asetettu = true;
					}
					doc.recycle();
				}
				boolean aloitettu = false;
				if (!kasin_asetettu) {
					aloitettu = Paivakuormitus.sarja_aloitettu(tyot_view, tsw,
							kokoonpanovaiheet);
				}
				if (kasin_asetettu || aloitettu) {
					if (kasin_asetettu) {
						kasin_asetetut++;
					} else {
						aloitetut++;
					}
					int paivaindeksi = PAIVAT.indexOf(tsw.getTuotantopaiva());
					if (paivaindeksi >= 0) {
						kiinteat_kuormat.get(rakenne)[paivaindeksi] += Paivakuormitus
								.rakenteen_maara(tsw, norjat, rakenne);
					}
				} else {
					jaettavat.get(rakenne).add(tsw);
				}
			}

			HashMap<String, String> uudet_paivat = new HashMap<String, String>();
			List<Tilaussarja_wrapper> tallennettavat = new Vector<Tilaussarja_wrapper>();
			for (String rakenne : kapasiteetit.keySet()) {
				List<Tilaussarja_wrapper> sarjat = jaettavat.get(rakenne);
				if (sarjat.size() == 0) {
					continue;
				}
				// sakkosarjat ja rastissa olevat ensin (alkuviikkoon), muuten
				// nimen mukaan
				Collections.sort(sarjat, Paivakuormitus.karkisarjat_ensin(
						Paivakuormitus.sakkosarjat(sarjat, jarjestykset),
						Paivakuormitus.rastisarjat(sarjat), nimivertailu));
				double[] maarat = new double[sarjat.size()];
				double yhteensa = 0;
				for (int i = 0; i < maarat.length; ++i) {
					maarat[i] = Paivakuormitus.rakenteen_maara(sarjat.get(i),
							norjat, rakenne);
					yhteensa += maarat[i];
				}
				double[] kiintea = kiinteat_kuormat.get(rakenne);
				double kiintea_yhteensa = 0;
				for (int i = 0; i < kiintea.length; ++i) {
					kiintea_yhteensa += kiintea[i];
				}
				// Nostetaan paivarajaa ovi kerrallaan, kunnes viikko riittaa
				int kapasiteetti = kapasiteetit.get(rakenne);
				double paivaraja = kapasiteetti;
				double ylaraja = kapasiteetti + yhteensa + kiintea_yhteensa;
				int[] paivaindeksit = Paivakuormitus.sijoita(maarat, kiintea,
						paivaraja, ensimmainen_paiva);
				while (paivaindeksit == null && paivaraja <= ylaraja) {
					paivaraja += 1;
					paivaindeksit = Paivakuormitus.sijoita(maarat, kiintea,
							paivaraja, ensimmainen_paiva);
				}
				if (paivaindeksit == null) {
					continue;
				}
				if (paivaraja > kapasiteetti) {
					String nimi = "HDF- Norja".equals(rakenne) ? "Norja"
							: rakenne;
					ylikuormat += " " + nimi + ": viikon kuorma ylittää "
							+ "kapasiteetin, päivälle tulee enintään "
							+ (int) paivaraja + " (kapasiteetti "
							+ kapasiteetti + ").";
				}
				for (int i = 0; i < sarjat.size(); ++i) {
					Tilaussarja_wrapper tsw = sarjat.get(i);
					String uusi_paiva = PAIVAT.get(paivaindeksit[i]);
					int vanha = PAIVAT.indexOf(tsw.getTuotantopaiva());
					if (vanha != paivaindeksit[i]) {
						siirretty++;
						if (vanha >= 0) {
							siirrot.put(tsw.getTilaussarjaid(),
									paivaindeksit[i] - vanha);
						}
					}
					tsw.setTuotantopaiva(uusi_paiva);
					Tilaussarja ts = tk.getTilaussarjatByTilaussarjaid().get(
							tsw.getTilaussarjaid());
					if (ts != null) {
						ts.setToivottu_tuotantopaiva(uusi_paiva);
					}
					jarjestykset.remove(tsw.getTilaussarjaid());
					uudet_paivat.put(tsw.getTilaussarjaid(), uusi_paiva);
					tallennettavat.add(tsw);
					jaettu++;
				}
			}

			// Numeroidaan viikon jokaisen paivan sarjat 1..n
			HashMap<String, List<Tilaussarja_wrapper>> viikon_sarjat = Paivakuormitus
					.viikon_sarjat(data, jarjestykset, viikko, "Kaikki");
			for (String paiva : PAIVAT) {
				for (Tilaussarja_wrapper muuttunut : Paivakuormitus
						.numeroi_sarjat(viikon_sarjat.get(paiva), jarjestykset)) {
					if (!tallennettavat.contains(muuttunut)) {
						tallennettavat.add(muuttunut);
					}
				}
			}
			Paivakuormitus.tallenna(view, tallennettavat, jarjestykset,
					uudet_paivat, true);
		} catch (Exception e) {
			e.printStackTrace();
			Basics.incinerate(view, db, tyot_view, tyot_db);
			return "Vko " + viikko + ": jako keskeytyi virheeseen ("
					+ e.toString() + ")";
		}
		Basics.incinerate(view, db, tyot_view, tyot_db);

		// Jos sarjalla on jo tyot, siirretaan niiden deadlinet saman verran
		for (String tilaussarjaid : siirrot.keySet()) {
			int siirto = siirrot.get(tilaussarjaid);
			if (siirto != 0) {
				tk.siirraSarja(tilaussarjaid, siirto);
			}
		}

		String viesti = "Vko " + viikko + ": jaettu " + jaettu
				+ " sarjaa päiville, joista " + siirretty
				+ " vaihtoi päivää.";
		if (ensimmainen_paiva > 0) {
			viesti = "Vko " + viikko + ": jaettu " + jaettu + " sarjaa päiville "
					+ PAIVAT.get(ensimmainen_paiva) + "–pe, joista " + siirretty
					+ " vaihtoi päivää. Menneille päiville ei sijoitettu mitään.";
		}
		if (aloitetut > 0) {
			viesti += " " + aloitetut
					+ " sarjaa, joiden kokoonpano tai lavoitus on jo alkanut, jätetty paikalleen.";
		}
		if (kasin_asetetut > 0) {
			viesti += " " + kasin_asetetut
					+ " käsin siirrettyä sarjaa jätetty paikalleen.";
		}
		viesti += ylikuormat;
		if (ilman_kapasiteettia > 0) {
			viesti += " " + ilman_kapasiteettia
					+ " Muut-sarjaa jätetty ennalleen (ei päiväkapasiteettia).";
		}
		return viesti;
	}

	// Peruu viikon automaattijaon: palauttaa sarjat paiville ja
	// jarjestykseen, joissa ne olivat ennen jakoa, ja siirtaa toiden
	// deadlinet takaisin. Tiedot ovat sarjadokumenteissa, joten peruminen
	// onnistuu myos sivun uudelleenlatauksen jalkeen. Jaon jalkeen kasin
	// siirrettyihin sarjoihin ei kosketa.
	public static String peru_jako(Tilauskanta tk,
			HashMap<String, Tilaussarja_wrapper> data,
			HashMap<String, Double> jarjestykset, String viikko) {
		if (tk == null || data == null || jarjestykset == null
				|| viikko == null) {
			return "";
		}
		int palautettu = 0;
		Database db = null;
		View view = null;
		HashMap<String, Integer> siirrot = new HashMap<String, Integer>();
		try {
			db = new Basics().getSession().getDatabase("",
					"tuotannon_ohjaus.nsf");
			view = db.getView("TilaussarjatByTilaussarjaID");
			for (Tilaussarja_wrapper tsw : data.values()) {
				if (tsw.getTilaussarjaid() == null
						|| !viikko.equals(tsw.getTuotantoviikko())) {
					continue;
				}
				Document doc = view.getDocumentByKey(tsw.getTilaussarjaid(),
						true);
				if (doc == null) {
					continue;
				}
				if (Paivakuormitus.jakomerkki(tsw).equals(
						doc.getItemValueString("jako_peruttavissa"))) {
					String vanha_paiva = doc
							.getItemValueString("jako_ed_paiva");
					double vanha_jarjestys = doc
							.getItemValueDouble("jako_ed_jarjestys");
					int nykyinen = PAIVAT.indexOf(tsw.getTuotantopaiva());
					doc.replaceItemValue("toivottu_tuotantopaiva", vanha_paiva);
					doc.replaceItemValue("tuotantojarjestys", new Double(
							vanha_jarjestys));
					doc.replaceItemValue("jako_peruttavissa", "");
					doc.replaceItemValue("jako_ed_paiva", "");
					doc.replaceItemValue("jako_ed_jarjestys", new Double(0));
					doc.save();

					tsw.setTuotantopaiva(vanha_paiva);
					Tilaussarja ts = tk.getTilaussarjatByTilaussarjaid().get(
							tsw.getTilaussarjaid());
					if (ts != null) {
						ts.setToivottu_tuotantopaiva(vanha_paiva);
					}
					if (vanha_jarjestys > 0) {
						jarjestykset.put(tsw.getTilaussarjaid(), new Double(
								vanha_jarjestys));
					} else {
						jarjestykset.remove(tsw.getTilaussarjaid());
					}
					// tyhja paiva nakyy keskiviikkona
					int palautettu_paiva = PAIVAT.indexOf(tsw
							.getTuotantopaiva());
					if (nykyinen >= 0 && palautettu_paiva >= 0
							&& nykyinen != palautettu_paiva) {
						siirrot.put(tsw.getTilaussarjaid(), palautettu_paiva
								- nykyinen);
					}
					palautettu++;
				}
				doc.recycle();
			}
		} catch (Exception e) {
			e.printStackTrace();
			Basics.incinerate(view, db);
			return "Vko " + viikko + ": peruminen keskeytyi virheeseen ("
					+ e.toString() + ")";
		}
		Basics.incinerate(view, db);

		for (String tilaussarjaid : siirrot.keySet()) {
			int siirto = siirrot.get(tilaussarjaid);
			if (siirto != 0) {
				tk.siirraSarja(tilaussarjaid, siirto);
			}
		}
		if (palautettu == 0) {
			return "Vko " + viikko + ": ei peruttavaa jakoa.";
		}
		return "Vko " + viikko + ": jako peruttu, " + palautettu
				+ " sarjaa palautettu.";
	}

	// ---------------------------------------------------------------
	// 4. Tyolistojen tallennus tyopisteille
	// ---------------------------------------------------------------

	// Paivan tyolistan pvm-avain (dd.MM.yyyy) samalla laskutavalla kuin
	// muodosta_tyolistat
	private static String tyolistan_pvm(int vuosi, int viikko, String paiva) {
		Calendar pvmcal = Calendar.getInstance();
		pvmcal.set(Calendar.YEAR, vuosi);
		pvmcal.set(Calendar.WEEK_OF_YEAR, viikko);
		pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.WEDNESDAY);
		if ("ma".equals(paiva)) {
			pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
		}
		if ("ti".equals(paiva)) {
			pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.TUESDAY);
		}
		if ("to".equals(paiva)) {
			pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.THURSDAY);
		}
		if ("pe".equals(paiva)) {
			pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.FRIDAY);
		}
		return new SimpleDateFormat("dd.MM.yyyy").format(pvmcal.getTime());
	}

	// Kun sarjan paikkaa jonossa muutetaan, jarjestetaan saman paivan jo
	// tallennetut tyolistat (kaikki tyopisteet) heti uuteen jarjestykseen.
	// Listojen sisaltoa ei muuteta: sarjoja ei lisata eika poisteta, joten
	// paivan vaihto ja uudet sarjat tarvitsevat edelleen Tallenna tyolista
	// -napin. Tyolista merkitaan jarjestetyksi, jolloin tyopistesivu
	// sailyttaa jarjestyksen (kiireelliset nousevat silti karkeen).
	// Tyopisteen oma jarjestys (Tyopistejarjestys) ohittaa taman edelleen.
	private static void paivita_tyolistojen_jarjestys(
			HashMap<String, Tilaussarja_wrapper> data,
			HashMap<String, Double> jarjestykset, String viikko,
			Tilaussarja_wrapper tsw) {
		if (data == null || viikko == null || tsw == null) {
			return;
		}
		Database db = null;
		View view = null;
		DocumentCollection dc = null;
		Document doc = null;
		Document next_doc = null;
		try {
			String paiva = tsw.getTuotantopaiva();
			List<Tilaussarja_wrapper> kaikki = Paivakuormitus.viikon_sarjat(
					data, jarjestykset, viikko, "Kaikki").get(paiva);
			if (kaikki == null || kaikki.size() == 0) {
				return;
			}
			final HashMap<String, Integer> paikat = new HashMap<String, Integer>();
			for (int i = 0; i < kaikki.size(); ++i) {
				paikat.put(kaikki.get(i).getTilaussarjaid(), new Integer(i));
			}
			int vuosi = Calendar.getInstance().get(Calendar.YEAR);
			try {
				vuosi = Integer.parseInt(tsw.getTuotantovuosi().trim());
			} catch (Exception e) {
				// kuluva vuosi
			}
			String pvm = Paivakuormitus.tyolistan_pvm(vuosi, Integer
					.parseInt(viikko.trim()), paiva);

			db = new Basics().getDatabase();
			view = db.getView("tyolistat");
			if (view == null) {
				return;
			}
			// avain on muotoa pvm@tyopisteid
			dc = view.getAllDocumentsByKey(pvm + "@", false);
			doc = dc.getFirstDocument();
			while (doc != null) {
				next_doc = dc.getNextDocument(doc);
				if (pvm.equals(doc.getItemValueString("pvm"))) {
					Vector<?> arvot = doc.getItemValue("sarjat");
					List<String> vanhat = new Vector<String>();
					for (Object o : arvot) {
						if (o != null && !"".equals(o.toString())) {
							vanhat.add(o.toString());
						}
					}
					List<String> uudet = new Vector<String>(vanhat);
					// vakaa lajittelu: tuntemattomat sarjat pysyvat loppupaassa
					// keskinaisessa jarjestyksessaan
					Collections.sort(uudet, new Comparator<String>() {
						public int compare(String r1, String r2) {
							Integer p1 = paikat.get(r1.substring(r1
									.indexOf("|") + 1));
							Integer p2 = paikat.get(r2.substring(r2
									.indexOf("|") + 1));
							int i1 = p1 == null ? Integer.MAX_VALUE : p1
									.intValue();
							int i2 = p2 == null ? Integer.MAX_VALUE : p2
									.intValue();
							return i1 < i2 ? -1 : (i1 > i2 ? 1 : 0);
						}
					});
					if (!uudet.equals(vanhat)
							|| !"1".equals(doc
									.getItemValueString("jarjestetty"))) {
						doc.replaceItemValue("sarjat", new Vector<String>(
								uudet));
						doc.replaceItemValue("jarjestetty", "1");
						doc.save();
					}
				}
				doc.recycle();
				doc = next_doc;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, next_doc, dc, view, db);
	}

	// Sama toiminto kuin Kuormitus-sivun "Tallenna tyolista"
	// (Tilauskanta.muodosta_tyolistat), mutta paivan sarjat kirjoitetaan
	// tyolistaan taman sivun tekemisjarjestyksessa (rastit ensin, sitten
	// jarjestysnumero ja nimi). Vanhat tyolistat korvataan, ja listat
	// muodostetaan viikoille -3 ... +4 kuten nykyisessakin toiminnossa.
	public static void muodosta_tyolistat(Tilauskanta tk,
			HashMap<String, Tilaussarja_wrapper> data,
			HashMap<String, Double> jarjestykset) {
		if (tk == null || data == null) {
			return;
		}
		Database db_tuotanto_prod = null;
		Database db_tuotanto_dev = null;
		View view = null;
		View view2 = null;
		ViewEntryCollection vec = null;
		ViewEntry ve = null;
		ViewEntry next_ve = null;
		Document old_doc = null;
		DocumentCollection dc2 = null;
		Document doc2 = null;
		Document next_doc2 = null;
		try {
			Basics basics = new Basics();
			Session session = basics.getSession();
			db_tuotanto_dev = basics.getDatabase();
			db_tuotanto_prod = session.getDatabase("", "edux/tuotanto.nsf");
			view = db_tuotanto_dev.getView("tyolistat");
			view2 = db_tuotanto_prod.getView("tyotbytilaussarjaid");

			// Poistetaan vanhat
			vec = view.getAllEntries();
			ve = vec.getFirstEntry();
			while (ve != null) {
				if (ve.isDocument()) {
					old_doc = ve.getDocument();
					old_doc.replaceItemValue("form", "poisto");
					old_doc.save();
				}
				next_ve = vec.getNextEntry(ve);
				ve.recycle();
				ve = next_ve;
			}

			// Sarjan tyopisteet sen toiden tuotantopoluista
			HashMap<String, List<String>> tyopisteetbytilaussarjaid = new HashMap<String, List<String>>();
			for (Tilaussarja_wrapper tsw : data.values()) {
				if (tsw.getTilaussarjaid() == null) {
					continue;
				}
				List<String> tyopisteet = new Vector<String>();
				dc2 = view2.getAllDocumentsByKey(tsw.getTilaussarjaid(), true);
				doc2 = dc2.getFirstDocument();
				next_doc2 = null;
				while (doc2 != null) {
					String tuotantopolkuid = doc2
							.getItemValueString("tuotantopolkuid");
					Tuotantopolku tp = tk.getTuotantopolut().get(
							tuotantopolkuid);
					if (tp != null) {
						for (Tuotantostep ts : tp.getStepit().values()) {
							String tpid = ts.getTyopisteid();
							if (!tyopisteet.contains(tpid)) {
								tyopisteet.add(tpid);
							}
						}
					}
					next_doc2 = dc2.getNextDocument();
					doc2.recycle();
					doc2 = next_doc2;
				}
				tyopisteetbytilaussarjaid.put(tsw.getTilaussarjaid(),
						tyopisteet);
			}

			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
			Calendar c = Calendar.getInstance();
			c.add(Calendar.DATE, -7 * 4);
			for (int i = 0; i < 8; ++i) {
				c.add(Calendar.DATE, 7);
				int viikko = c.get(Calendar.WEEK_OF_YEAR);
				int vuosi = c.get(Calendar.YEAR);

				// paivan sarjat tekemisjarjestyksessa (sakkosarjat karkeen)
				Paivakuormitus.tayta_sakot(tk, jarjestykset, null, data,
						Integer.toString(viikko));
				HashMap<String, List<Tilaussarja_wrapper>> viikon_data = Paivakuormitus
						.viikon_sarjat(data, jarjestykset, Integer
								.toString(viikko), "Kaikki");

				for (String paiva : PAIVAT) {
					List<Tilaussarja_wrapper> paivan_sarjat = viikon_data
							.get(paiva);
					if (paivan_sarjat == null || paivan_sarjat.size() == 0) {
						continue;
					}
					Calendar pvmcal = Calendar.getInstance();
					pvmcal.set(Calendar.YEAR, vuosi);
					pvmcal.set(Calendar.WEEK_OF_YEAR, viikko);
					pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.WEDNESDAY);
					if ("ma".equals(paiva)) {
						pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
					}
					if ("ti".equals(paiva)) {
						pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.TUESDAY);
					}
					if ("to".equals(paiva)) {
						pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.THURSDAY);
					}
					if ("pe".equals(paiva)) {
						pvmcal.set(Calendar.DAY_OF_WEEK, Calendar.FRIDAY);
					}
					String pvmavain = sdf.format(pvmcal.getTime());
					for (String tpkey : tk.getTyopisteet().keySet()) {
						List<String> rivit = new Vector<String>();
						for (Tilaussarja_wrapper tsw : paivan_sarjat) {
							int kpl = (int) tsw.getTilaussisalto().getHdf()
									+ (int) tsw.getTilaussisalto().getPoa()
									+ (int) tsw.getTilaussisalto().getPaneeli()
									+ (int) tsw.getTilaussisalto().getMuut();
							String kiire = "kiireetön";
							if ("Kyllä".equals(tsw.getKiireellinen())) {
								kiire = "kiireellinen";
							}
							String info = tsw.getSarjan_nimi() + "  (" + kpl
									+ "kpl)" + "&" + kiire + "|"
									+ tsw.getTilaussarjaid();
							List<String> tyopisteet = tyopisteetbytilaussarjaid
									.get(tsw.getTilaussarjaid());
							if (tyopisteet != null
									&& tsw.isTuotantoviikko_lukittu()) {
								if (tyopisteet.contains(tpkey)) {
									rivit.add(info);
								}
							}
						}
						if (rivit.size() > 0) {
							Document doc = db_tuotanto_dev.createDocument();
							doc.replaceItemValue("form", "tyolista");
							doc.replaceItemValue("pvm", pvmavain);
							doc.replaceItemValue("sarjat", rivit);
							doc.replaceItemValue("tyopiste", tpkey);
						// tyopistesivu sailyttaa taman listan jarjestyksen
						doc.replaceItemValue("jarjestetty", "1");
							doc.computeWithForm(false, false);
							doc.save();
							doc.recycle();
						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(db_tuotanto_dev, db_tuotanto_prod, doc2, next_doc2,
				dc2, view, vec, ve, next_ve, old_doc);
	}
}