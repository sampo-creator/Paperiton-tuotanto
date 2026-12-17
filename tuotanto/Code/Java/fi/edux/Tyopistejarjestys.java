package fi.edux;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Vector;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.View;

/**
 * Tyopisteen oma tyolistan jarjestys.
 *
 * Tyopistesivulla sarjoja voi raahata eri kohtaan. Jarjestys tallennetaan
 * omaan dokumenttiinsa (lomake "tyopistejarjestys") siihen kantaan, jossa sivu
 * on auki. Yksi dokumentti vastaa yhden tyopisteen yhta paivaa. Tyolistoihin
 * (lomake "tyolista") ei kosketa, joten Tallenna tyolista -toiminto ei havita
 * tyopisteen omaa jarjestysta eika tama luokka muuta yleista jarjestysta.
 *
 * Kantaan tarvitaan nakyma "tyopistejarjestykset":
 *   valintakaava: SELECT form = "tyopistejarjestys"
 *   1. sarake: kentta avain, lajittelu nouseva
 * Jos nakymaa ei ole, sivu toimii kuten ennenkin ja tallennus antaa
 * virheilmoituksen.
 *
 * Kaikki metodit ovat staattisia, joten luokkaa ei tarvitse lisata
 * faces-config.xml:aan. Kutsu SSJS:sta: fi.edux.Tyopistejarjestys.metodi(...)
 */
public class Tyopistejarjestys {

	public static final String NAKYMA = "tyopistejarjestykset";
	public static final String LOMAKE = "tyopistejarjestys";

	// ---------------------------------------------------------------
	// Linjoihin jaetut tyopisteet (12/2026)
	// ---------------------------------------------------------------
	// Maalaus ja CNC ovat tyolistoissa yksi tyopiste, mutta kuormitussivulla
	// ne naytetaan linjoittain (maalaus: statiikka / robotti, CNC: SCM /
	// Albert 1 / Albert 2). Linja on "virtuaalinen tyopiste", jonka id on
	// tyopisteen id + "-" + paate. Ensimmainen linja on oletus: sarja kuuluu
	// sille, kunnes se siirretaan muualle. Siirrot tallennetaan
	// paivakohtaisesti dokumentteihin, joiden avain on pvm@TYOPISTE-jako-paate
	// (sama lomake ja nakyma kuin jarjestyksilla, kentta jarjestys = linjalle
	// siirretyt sarjat). Linjan jarjestys tallennetaan tyopisteen omaan
	// jarjestykseen niin, etta muiden linjojen sarjat pysyvat paikallaan.
	// Nain tyopistesivut nayttavat saman jarjestyksen kuin kuormitussivu.
	//
	// Kokoonpano on poikkeus: sarjan linja on sen kokoonpanotyopiste
	// (tuotannon_ohjaus.nsf, sama tieto kuin viikkokuormituksen
	// "Kokoonpanotyopiste"-valinnassa). Linjan vaihto muuttaa sita, joten
	// se ei ole paivakohtainen. Sarjat ilman ohjausta nakyvat omalla
	// linjallaan.

	public static final String MAALAUS = "C1904AEA353AC2BCC22584D5002F11EA";
	public static final String CNC = "14B8E51AA6BE9B79C22584E900436784";
	public static final String KOKOONPANO = "3E2A79F83412980EC22588590027119C";

	/** Tyopiste -> linjat muodossa {paate, nimi, lyhyt nimi}. */
	private static final LinkedHashMap<String, String[][]> LINJAT = new LinkedHashMap<String, String[][]>();
	static {
		LINJAT.put(MAALAUS, new String[][] {
				{ "statiikka", "Maalauslinja statiikka", "S" },
				{ "robotti", "Maalauslinja robotti", "R" } });
		LINJAT.put(CNC, new String[][] {
				{ "scm", "SCM", "SCM" },
				{ "albert1", "Albert 1", "A1" },
				{ "albert2", "Albert 2", "A2" } });
		// 4. sarake: kokoonpanotyopisteen arvo
		LINJAT.put(KOKOONPANO, new String[][] {
				{ "levyovet", "Kokoonpano Levyovet", "LO", "Kokoonpano levyovet" },
				{ "cimec", "Kokoonpano Levyovet Cimec", "CIM",
						"Kokoonpano levyovet CIMEC" },
				{ "poa", "Kokoonpano POA-ovet", "POA", "Kokoonpano POA-ovet" },
				{ "paneeli", "Kokoonpano Paneeliovet", "PAN",
						"Kokoonpano paneeliovet" },
				{ "eiohjausta", "Kokoonpano, ei ohjausta", "EI", "" } });
	}

	/** Kokoonpanon linja sarjan kokoonpanotyopisteen mukaan. */
	private static String kokoonpanon_linja(String kokoonpanotyopiste) {
		String arvo = kokoonpanotyopiste == null ? "" : kokoonpanotyopiste
				.trim();
		String[][] linjat = LINJAT.get(KOKOONPANO);
		for (String[] l : linjat) {
			if (l[3].equalsIgnoreCase(arvo)) {
				return l[0];
			}
		}
		return linjat[linjat.length - 1][0];
	}

	private static String avain(String pvm, String tyopisteid) {
		return pvm + "@" + perustyopiste(tyopisteid);
	}

	/** Oikea tyopisteid: linjalla sen tyopisteen id. */
	public static String perustyopiste(String tyopisteid) {
		if (tyopisteid != null && tyopisteid.indexOf('-') > 0) {
			String perus = tyopisteid.substring(0, tyopisteid.indexOf('-'));
			if (LINJAT.containsKey(perus)) {
				return perus;
			}
		}
		return tyopisteid;
	}

	/** Linjan paate (esim. "robotti"), tai null, jos id ei ole linja. */
	private static String paate(String tyopisteid) {
		String perus = perustyopiste(tyopisteid);
		if (perus == null || perus.equals(tyopisteid)) {
			return null;
		}
		String p = tyopisteid.substring(perus.length() + 1);
		for (String[] l : LINJAT.get(perus)) {
			if (l[0].equals(p)) {
				return p;
			}
		}
		return null;
	}

	/** true, jos id on jaetun tyopisteen linja. */
	public static boolean on_linja(String tyopisteid) {
		return paate(tyopisteid) != null;
	}

	/** true, jos tyopiste naytetaan linjoittain. */
	public static boolean on_jaettu(String tyopisteid) {
		return tyopisteid != null && LINJAT.containsKey(tyopisteid);
	}

	/** Jaetun tyopisteen oletuslinja (vanhat osoitteet avaavat sen). */
	public static String oletuslinja(String tyopisteid) {
		if (!on_jaettu(tyopisteid)) {
			return tyopisteid;
		}
		return tyopisteid + "-" + LINJAT.get(tyopisteid)[0][0];
	}

	/**
	 * Muut saman tyopisteen linjat rivin siirtonappeja varten, muodossa
	 * "linjan id|nimi|lyhyt nimi".
	 */
	public static ArrayList<String> muut_linjat(String tyopisteid) {
		ArrayList<String> muut = new ArrayList<String>();
		String p = paate(tyopisteid);
		if (p == null) {
			return muut;
		}
		String perus = perustyopiste(tyopisteid);
		for (String[] l : LINJAT.get(perus)) {
			if (!l[0].equals(p)) {
				muut.add(perus + "-" + l[0] + "|" + l[1] + "|" + l[2]);
			}
		}
		return muut;
	}

	private static String jakoavain(String pvm, String perus, String paate) {
		return pvm + "@" + perus + "-jako-" + paate;
	}

	/** Paivan siirrot: sarjaid -> linjan paate (oletuslinjan sarjat puuttuvat). */
	private static HashMap<String, String> lue_jako(View view, String pvm,
			String perus) throws Exception {
		HashMap<String, String> jako = new HashMap<String, String>();
		String[][] linjat = LINJAT.get(perus);
		for (int i = 1; i < linjat.length; ++i) {
			Document doc = view.getDocumentByKey(jakoavain(pvm, perus,
					linjat[i][0]), true);
			if (doc != null) {
				for (String id : lue_idt(doc)) {
					jako.put(id, linjat[i][0]);
				}
				doc.recycle();
			}
		}
		return jako;
	}

	/**
	 * Tyopisteen tyolistat. Linjalla haetaan tyopisteen tyolistat ja niista
	 * jatetaan vain linjalle kuuluvat sarjat.
	 */
	public static LinkedHashMap<String, List<Sarjatieto>> hae_tyolista(
			Tuotannonohjaus_cacheton toc, String tyopisteid) {
		String perus = perustyopiste(tyopisteid);
		String p = paate(tyopisteid);
		if (p != null && KOKOONPANO.equals(perus)) {
			// kokoonpanotyopisteet tuoreina (toisten tekemat muutokset)
			toc.tayta_tilaussarjat();
		}
		LinkedHashMap<String, List<Sarjatieto>> tyolistat = toc
				.hae_tyolista(perus);
		if (p == null || tyolistat == null) {
			return tyolistat;
		}
		if (KOKOONPANO.equals(perus)) {
			for (String pvm : tyolistat.keySet()) {
				List<Sarjatieto> lista = tyolistat.get(pvm);
				if (lista == null) {
					continue;
				}
				List<Sarjatieto> suodatettu = new Vector<Sarjatieto>();
				for (Sarjatieto st : lista) {
					if (p.equals(kokoonpanon_linja(st.getKokoonpanotyopiste()))) {
						suodatettu.add(st);
					}
				}
				tyolistat.put(pvm, suodatettu);
			}
			return tyolistat;
		}
		String oletus = LINJAT.get(perus)[0][0];
		Database db = null;
		View view = null;
		try {
			db = new Basics().getDatabase();
			view = db.getView(NAKYMA);
			for (String pvm : tyolistat.keySet()) {
				List<Sarjatieto> lista = tyolistat.get(pvm);
				if (lista == null || lista.size() == 0) {
					continue;
				}
				HashMap<String, String> jako = view == null ? new HashMap<String, String>()
						: lue_jako(view, pvm, perus);
				List<Sarjatieto> suodatettu = new Vector<Sarjatieto>();
				for (Sarjatieto st : lista) {
					String linja = jako.get(st.getSarjan_id());
					if (p.equals(linja == null ? oletus : linja)) {
						suodatettu.add(st);
					}
				}
				tyolistat.put(pvm, suodatettu);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(view, db);
		return tyolistat;
	}

	/**
	 * Siirtaa sarjan annetulle linjalle annettuna paivana. Sarja sailyttaa
	 * paikkansa tyopisteen yhteisessa jarjestyksessa. Palauttaa tyhjan
	 * merkkijonon, kun tallennus onnistui.
	 */
	public static String siirra_linjalle(Tuotannonohjaus_cacheton toc,
			String pvm, String sarjaid, String linja) {
		if (KOKOONPANO.equals(perustyopiste(linja)) && paate(linja) != null) {
			return aseta_kokoonpanotyopiste(toc, sarjaid, paate(linja));
		}
		return siirra_linjalle(pvm, sarjaid, linja);
	}

	/**
	 * Vaihtaa sarjan kokoonpanotyopisteen (tuotannon_ohjaus.nsf, nakyma
	 * TilaussarjatByTilaussarjaID) kuten viikkokuormituksen valinta.
	 */
	private static String aseta_kokoonpanotyopiste(
			Tuotannonohjaus_cacheton toc, String sarjaid, String paate) {
		String arvo = null;
		for (String[] l : LINJAT.get(KOKOONPANO)) {
			if (l[0].equals(paate)) {
				arvo = l[3];
			}
		}
		if (arvo == null || sarjaid == null || "".equals(sarjaid)) {
			return "";
		}
		String viesti = "";
		Database db = null;
		View view = null;
		Document doc = null;
		try {
			db = new Basics().getSession().getDatabase("",
					"tuotannon_ohjaus.nsf");
			view = db.getView("TilaussarjatByTilaussarjaID");
			doc = view.getDocumentByKey(sarjaid, true);
			if (doc == null) {
				viesti = "Sarjaa ei l\u00f6ytynyt tuotannon ohjauksesta.";
			} else {
				doc.replaceItemValue("kokoonpanotyopiste", arvo);
				if (!doc.save()) {
					viesti = "Kokoonpanoty\u00f6pisteen tallennus ei onnistunut.";
				} else if (toc != null) {
					Tuotannonohjaus_cacheton.Tilaussarja ts = toc
							.getTilaussarjatByTilaussarjaid().get(sarjaid);
					if (ts != null) {
						ts.setKokoonpanotyopiste(arvo);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			viesti = "Kokoonpanoty\u00f6pisteen tallennus ei onnistunut: "
					+ e.getMessage();
		}
		Basics.incinerate(doc, view, db);
		return viesti;
	}

	private static String siirra_linjalle(String pvm, String sarjaid,
			String linja) {
		String kohde = paate(linja);
		if (pvm == null || "".equals(pvm) || sarjaid == null
				|| "".equals(sarjaid) || kohde == null) {
			return "";
		}
		String perus = perustyopiste(linja);
		String[][] linjat = LINJAT.get(perus);
		String viesti = "";
		Database db = null;
		View view = null;
		try {
			db = new Basics().getDatabase();
			view = db.getView(NAKYMA);
			if (view == null) {
				Basics.incinerate(view, db);
				return "Linjaa ei vaihdettu: kannasta puuttuu n\u00e4kym\u00e4 "
						+ NAKYMA + ".";
			}
			for (int i = 1; i < linjat.length; ++i) {
				String l = linjat[i][0];
				List<String> idt = new Vector<String>();
				Document doc = view.getDocumentByKey(jakoavain(pvm, perus, l),
						true);
				if (doc != null) {
					idt = lue_idt(doc);
					doc.recycle();
				}
				boolean muuttui = false;
				if (idt.remove(sarjaid)) {
					muuttui = true;
				}
				if (l.equals(kohde)) {
					idt.add(sarjaid);
					muuttui = true;
				}
				if (!muuttui) {
					continue;
				}
				String tunnus = perus + "-jako-" + l;
				String v = idt.size() == 0 ? poista_avaimella(pvm, tunnus,
						true) : tallenna_avaimella(pvm, tunnus, liita(idt), true);
				if (!"".equals(v)) {
					viesti = v;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			viesti = "Linjan vaihto ei onnistunut: " + e.getMessage();
		}
		Basics.incinerate(view, db);
		return viesti;
	}

	/**
	 * Tallentaa jarjestyksen. Linjalla annettu lista on vain linjan sarjat:
	 * ne sijoitetaan tyopisteen yhteisessa jarjestyksessa niille paikoille,
	 * joilla linjan sarjat jo ovat, jolloin muiden linjojen sarjat pysyvat
	 * paikallaan.
	 */
	public static String tallenna(Tuotannonohjaus_cacheton toc, String pvm,
			String tyopisteid, String idt_pilkuilla) {
		if (!on_linja(tyopisteid) || toc == null) {
			return tallenna(pvm, tyopisteid, idt_pilkuilla);
		}
		String perus = perustyopiste(tyopisteid);
		List<String> linja = pilko(idt_pilkuilla);
		HashSet<String> linjan = new HashSet<String>(linja);
		List<String> kaikki = new Vector<String>();
		LinkedHashMap<String, List<Sarjatieto>> koko = toc.hae_tyolista(perus);
		jarjesta(koko, perus);
		List<Sarjatieto> paiva = koko == null ? null : koko.get(pvm);
		if (paiva != null) {
			for (Sarjatieto st : paiva) {
				kaikki.add(st.getSarjan_id());
			}
		}
		List<String> uusi = new Vector<String>();
		int seuraava = 0;
		for (String id : kaikki) {
			if (linjan.contains(id)) {
				if (seuraava < linja.size()) {
					uusi.add(linja.get(seuraava++));
				}
			} else {
				uusi.add(id);
			}
		}
		while (seuraava < linja.size()) {
			uusi.add(linja.get(seuraava++));
		}
		return tallenna(pvm, perus, liita(uusi));
	}

	/** Kuten siirra, mutta linjoilla tallennus yhteiseen jarjestykseen. */
	public static String siirra(Tuotannonohjaus_cacheton toc,
			LinkedHashMap<String, List<Sarjatieto>> tyolistat, String pvm,
			String tyopisteid, String sarjaid, int suunta) {
		if (!on_linja(tyopisteid)) {
			return siirra(tyolistat, pvm, tyopisteid, sarjaid, suunta);
		}
		if (tyolistat == null || pvm == null || sarjaid == null) {
			return "";
		}
		List<Sarjatieto> lista = tyolistat.get(pvm);
		if (lista == null) {
			return "";
		}
		List<String> idt = new Vector<String>();
		for (Sarjatieto st : lista) {
			idt.add(st.getSarjan_id());
		}
		int i = idt.indexOf(sarjaid);
		int uusi = i + suunta;
		if (i < 0 || uusi < 0 || uusi >= idt.size()) {
			return "";
		}
		idt.set(i, idt.get(uusi));
		idt.set(uusi, sarjaid);
		String viesti = tallenna(toc, pvm, tyopisteid, liita(idt));
		if ("".equals(viesti)) {
			jarjesta_paiva(tyolistat, pvm, liita(idt));
		}
		return viesti;
	}

	/** Sarjojen ja ovien maara listalla, esim. "6 sarjaa, 48 kpl". */
	public static String yhteenveto(List<Sarjatieto> lista) {
		if (lista == null || lista.size() == 0) {
			return "";
		}
		int kpl = 0;
		for (Sarjatieto st : lista) {
			String nimi = st.getSarjan_nimi();
			if (nimi == null || nimi.indexOf('(') < 0) {
				continue;
			}
			String sulut = nimi.substring(nimi.lastIndexOf('(') + 1);
			StringBuilder numero = new StringBuilder();
			for (char c : sulut.toCharArray()) {
				if (Character.isDigit(c)) {
					numero.append(c);
				} else if (numero.length() > 0) {
					break;
				}
			}
			if (numero.length() > 0) {
				try {
					kpl += Integer.parseInt(numero.toString());
				} catch (Exception e) {
					// lukumaara on vain lisatieto
				}
			}
		}
		String teksti = lista.size() + (lista.size() == 1 ? " sarja" : " sarjaa");
		if (kpl > 0) {
			teksti += ", " + kpl + " kpl";
		}
		return teksti;
	}

	private static String liita(List<String> idt) {
		StringBuilder sb = new StringBuilder();
		for (String id : idt) {
			if (sb.length() > 0) {
				sb.append(",");
			}
			sb.append(id);
		}
		return sb.toString();
	}

	/**
	 * Jarjestaa tyolistat tyopisteen omien jarjestysten mukaan. Palauttaa
	 * paivat (dd.MM.yyyy), joilla tyopisteella on oma jarjestys.
	 */
	public static ArrayList<String> jarjesta(
			LinkedHashMap<String, List<Sarjatieto>> tyolistat,
			String tyopisteid) {
		ArrayList<String> omat_paivat = new ArrayList<String>();
		if (tyolistat == null || tyopisteid == null) {
			return omat_paivat;
		}
		Database db = null;
		View view = null;
		Document doc = null;
		try {
			db = new Basics().getDatabase();
			view = db.getView(NAKYMA);
			if (view == null) {
				return omat_paivat;
			}
			for (String pvm : tyolistat.keySet()) {
				List<Sarjatieto> lista = tyolistat.get(pvm);
				if (lista == null || lista.size() == 0) {
					continue;
				}
				doc = view.getDocumentByKey(avain(pvm, tyopisteid), true);
				if (doc == null) {
					continue;
				}
				List<String> idt = lue_idt(doc);
				doc.recycle();
				doc = null;
				if (idt.size() == 0) {
					continue;
				}
				if (jarjesta_lista(lista, idt)) {
					omat_paivat.add(pvm);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, view, db);
		return omat_paivat;
	}

	/**
	 * Jarjestaa yhden paivan listan annetun jarjestyksen mukaan (idt pilkulla
	 * erotettuna). Kaytetaan heti tallennuksen jalkeen, jolloin nakymaa ei
	 * tarvitse lukea uudestaan.
	 */
	public static void jarjesta_paiva(
			LinkedHashMap<String, List<Sarjatieto>> tyolistat, String pvm,
			String idt_pilkuilla) {
		if (tyolistat == null || pvm == null) {
			return;
		}
		List<Sarjatieto> lista = tyolistat.get(pvm);
		if (lista == null) {
			return;
		}
		jarjesta_lista(lista, pilko(idt_pilkuilla));
	}

	// ---------------------------------------------------------------
	// Keskitetty sivu (Tyopistejarjestykset.xsp)
	// ---------------------------------------------------------------

	/** Tyopisteet valintaa varten muodossa "nimi|tyopisteid". */
	public static ArrayList<String> tyopisteet(Tuotannonohjaus_cacheton toc) {
		ArrayList<String> tyopisteet = new ArrayList<String>();
		if (toc == null) {
			return tyopisteet;
		}
		try {
			for (Tyopiste tp : toc.tyopistelista()) {
				if (on_jaettu(tp.getTyopisteid())) {
					// maalaus ja CNC naytetaan linjoittain
					for (String[] l : LINJAT.get(tp.getTyopisteid())) {
						tyopisteet.add(l[1] + "|" + tp.getTyopisteid() + "-"
								+ l[0]);
					}
				} else if (tp.getTyopisteid() != null
						&& !"".equals(tp.getTyopisteid())) {
					tyopisteet.add(tp.getNimi() + "|" + tp.getTyopisteid());
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return tyopisteet;
	}

	/**
	 * Tyopisteet (id), joilla on oma jarjestys annetulle paivalle. Rivit
	 * muodossa "nimi|tyopisteid".
	 */
	public static HashSet<String> omat_tyopisteet(String pvm,
			List<String> tyopisteet) {
		HashSet<String> omat = new HashSet<String>();
		if (pvm == null || "".equals(pvm) || tyopisteet == null) {
			return omat;
		}
		Database db = null;
		View view = null;
		Document doc = null;
		try {
			db = new Basics().getDatabase();
			view = db.getView(NAKYMA);
			if (view == null) {
				return omat;
			}
			for (String rivi : tyopisteet) {
				String tyopisteid = rivi.substring(rivi.indexOf("|") + 1);
				doc = view.getDocumentByKey(avain(pvm, tyopisteid), true);
				if (doc != null) {
					if (lue_idt(doc).size() > 0) {
						omat.add(tyopisteid);
					}
					doc.recycle();
					doc = null;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, view, db);
		return omat;
	}

	/** true, jos kannassa on nakyma, johon jarjestykset tallennetaan. */
	public static boolean nakyma_olemassa() {
		boolean on = false;
		Database db = null;
		View view = null;
		try {
			db = new Basics().getDatabase();
			view = db.getView(NAKYMA);
			on = view != null;
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(view, db);
		return on;
	}

	/**
	 * Siirtaa sarjaa listalla yhden ylos (suunta -1) tai alas (suunta 1) ja
	 * tallentaa uuden jarjestyksen tyopisteen omaksi jarjestykseksi.
	 * Palauttaa tyhjan merkkijonon, kun tallennus onnistui.
	 */
	public static String siirra(
			LinkedHashMap<String, List<Sarjatieto>> tyolistat, String pvm,
			String tyopisteid, String sarjaid, int suunta) {
		if (tyolistat == null || pvm == null || sarjaid == null) {
			return "";
		}
		List<Sarjatieto> lista = tyolistat.get(pvm);
		if (lista == null) {
			return "";
		}
		int i = -1;
		for (int j = 0; j < lista.size(); ++j) {
			if (sarjaid.equals(lista.get(j).getSarjan_id())) {
				i = j;
				break;
			}
		}
		int uusi = i + suunta;
		if (i < 0 || uusi < 0 || uusi >= lista.size()) {
			return "";
		}
		StringBuilder idt = new StringBuilder();
		for (int j = 0; j < lista.size(); ++j) {
			int lahde = j == i ? uusi : (j == uusi ? i : j);
			if (idt.length() > 0) {
				idt.append(",");
			}
			idt.append(lista.get(lahde).getSarjan_id());
		}
		String viesti = tallenna(pvm, tyopisteid, idt.toString());
		if ("".equals(viesti)) {
			jarjesta_paiva(tyolistat, pvm, idt.toString());
		}
		return viesti;
	}

	/**
	 * Edellinen (suunta -1) tai seuraava (suunta 1) paiva paivalistalla.
	 */
	public static String viereinen_paiva(List<String> paivat, String nyt,
			int suunta) {
		if (paivat == null || paivat.size() == 0) {
			return nyt;
		}
		int i = paivat.indexOf(nyt);
		if (i < 0) {
			return paivat.get(0);
		}
		i += suunta;
		if (i < 0) {
			i = 0;
		}
		if (i >= paivat.size()) {
			i = paivat.size() - 1;
		}
		return paivat.get(i);
	}

	/**
	 * Lisaa paivan niiden paivien listaan, joilla tyopisteella on oma
	 * jarjestys.
	 */
	public static ArrayList<String> lisaa_paiva(ArrayList<String> omat_paivat,
			String pvm) {
		if (omat_paivat == null) {
			omat_paivat = new ArrayList<String>();
		}
		if (pvm != null && !omat_paivat.contains(pvm)) {
			omat_paivat.add(pvm);
		}
		return omat_paivat;
	}

	/**
	 * Tallentaa tyopisteen jarjestyksen paivalle. Palauttaa tyhjan
	 * merkkijonon, kun tallennus onnistui, muuten virheilmoituksen.
	 */
	public static String tallenna(String pvm, String tyopisteid,
			String idt_pilkuilla) {
		return tallenna_avaimella(pvm, tyopisteid, idt_pilkuilla, false);
	}

	private static String tallenna_avaimella(String pvm, String tyopisteid,
			String idt_pilkuilla, boolean raaka_avain) {
		if (pvm == null || "".equals(pvm) || tyopisteid == null
				|| "".equals(tyopisteid)) {
			return "Järjestystä ei tallennettu: päivä tai työpiste puuttuu.";
		}
		List<String> idt = pilko(idt_pilkuilla);
		if (idt.size() == 0) {
			return "Järjestystä ei tallennettu: lista oli tyhjä.";
		}
		String viesti = "";
		Database db = null;
		View view = null;
		Document doc = null;
		try {
			Basics basics = new Basics();
			db = basics.getDatabase();
			view = db.getView(NAKYMA);
			if (view == null) {
				return "Järjestystä ei tallennettu: kannasta puuttuu näkymä "
						+ NAKYMA + ".";
			}
			String avain = raaka_avain ? pvm + "@" + tyopisteid : avain(pvm,
					tyopisteid);
			doc = view.getDocumentByKey(avain, true);
			if (doc == null) {
				doc = db.createDocument();
				doc.replaceItemValue("form", LOMAKE);
				doc.replaceItemValue("avain", avain);
				doc.replaceItemValue("pvm", pvm);
				doc.replaceItemValue("tyopisteid", raaka_avain ? tyopisteid
						: perustyopiste(tyopisteid));
			}
			doc.replaceItemValue("jarjestys", new Vector<String>(idt));
			doc.replaceItemValue("muokattu", new SimpleDateFormat(
					"dd.MM.yyyy HH:mm:ss").format(new Date()));
			try {
				doc.replaceItemValue("muokkaaja", basics.getSession()
						.getEffectiveUserName());
			} catch (Exception e) {
				// muokkaajan nimi on vain lisatieto
			}
			if (!doc.save()) {
				viesti = "Järjestyksen tallennus ei onnistunut.";
			}
			view.refresh();
		} catch (Exception e) {
			e.printStackTrace();
			viesti = "Järjestyksen tallennus ei onnistunut: " + e.getMessage();
		}
		Basics.incinerate(doc, view, db);
		return viesti;
	}

	/**
	 * Poistaa tyopisteen oman jarjestyksen paivalta, jolloin lista palaa
	 * yleiseen jarjestykseen. Dokumenttia ei poisteta, vaan sen jarjestys
	 * tyhjennetaan, jotta poisto-oikeutta ei tarvita.
	 */
	public static String poista(String pvm, String tyopisteid) {
		return poista_avaimella(pvm, tyopisteid, false);
	}

	private static String poista_avaimella(String pvm, String tyopisteid,
			boolean raaka_avain) {
		if (pvm == null || tyopisteid == null) {
			return "";
		}
		String viesti = "";
		Database db = null;
		View view = null;
		Document doc = null;
		try {
			db = new Basics().getDatabase();
			view = db.getView(NAKYMA);
			if (view == null) {
				return "";
			}
			doc = view.getDocumentByKey(raaka_avain ? pvm + "@" + tyopisteid
					: avain(pvm, tyopisteid), true);
			if (doc != null) {
				doc.replaceItemValue("jarjestys", "");
				doc.replaceItemValue("muokattu", new SimpleDateFormat(
						"dd.MM.yyyy HH:mm:ss").format(new Date()));
				if (!doc.save()) {
					viesti = "Järjestyksen palautus ei onnistunut.";
				}
				view.refresh();
			}
		} catch (Exception e) {
			e.printStackTrace();
			viesti = "Järjestyksen palautus ei onnistunut: " + e.getMessage();
		}
		Basics.incinerate(doc, view, db);
		return viesti;
	}

	private static List<String> lue_idt(Document doc) throws Exception {
		List<String> idt = new Vector<String>();
		Vector<?> arvot = doc.getItemValue("jarjestys");
		if (arvot != null) {
			for (Object o : arvot) {
				if (o != null && !"".equals(o.toString().trim())) {
					idt.add(o.toString().trim());
				}
			}
		}
		return idt;
	}

	private static List<String> pilko(String idt_pilkuilla) {
		List<String> idt = new Vector<String>();
		if (idt_pilkuilla == null) {
			return idt;
		}
		for (String id : idt_pilkuilla.split(",")) {
			if (!"".equals(id.trim())) {
				idt.add(id.trim());
			}
		}
		return idt;
	}

	/**
	 * Tallennetussa jarjestyksessa olevat sarjat tulevat tallennettuun
	 * jarjestykseen. Sarjat, joita tallennetussa jarjestyksessa ei ole (listalle
	 * myohemmin tulleet), sailyttavat keskinaisen jarjestyksensa: kiireelliset
	 * nousevat listan karkeen ja muut menevat loppuun. Koneen mukainen "Muut
	 * sarjat" -jako ei ole voimassa, kun tyopisteella on oma jarjestys.
	 */
	private static boolean jarjesta_lista(List<Sarjatieto> lista,
			List<String> idt) {
		List<Sarjatieto> jaljella = new Vector<Sarjatieto>(lista);
		List<Sarjatieto> jarjestetyt = new Vector<Sarjatieto>();
		HashSet<String> kasitellyt = new HashSet<String>();
		for (String id : idt) {
			if (kasitellyt.contains(id)) {
				continue;
			}
			kasitellyt.add(id);
			for (int i = 0; i < jaljella.size(); ++i) {
				Sarjatieto st = jaljella.get(i);
				if (id.equals(st.getSarjan_id())) {
					jarjestetyt.add(st);
					jaljella.remove(i);
					--i;
				}
			}
		}
		if (jarjestetyt.size() == 0) {
			// tallennetun jarjestyksen sarjoja ei ole enaa listalla
			return false;
		}
		List<Sarjatieto> uudet_kiireelliset = new Vector<Sarjatieto>();
		List<Sarjatieto> uudet_muut = new Vector<Sarjatieto>();
		for (Sarjatieto st : jaljella) {
			if (st.isKiireellinen()) {
				uudet_kiireelliset.add(st);
			} else {
				uudet_muut.add(st);
			}
		}
		lista.clear();
		lista.addAll(uudet_kiireelliset);
		lista.addAll(jarjestetyt);
		lista.addAll(uudet_muut);
		for (Sarjatieto st : lista) {
			st.setEdellinen_priorisoitu(false);
		}
		return true;
	}
}