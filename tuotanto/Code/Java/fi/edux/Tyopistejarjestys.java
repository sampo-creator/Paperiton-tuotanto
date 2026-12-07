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

	private static String avain(String pvm, String tyopisteid) {
		return pvm + "@" + tyopisteid;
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
				if (tp.getTyopisteid() != null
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
			String avain = avain(pvm, tyopisteid);
			doc = view.getDocumentByKey(avain, true);
			if (doc == null) {
				doc = db.createDocument();
				doc.replaceItemValue("form", LOMAKE);
				doc.replaceItemValue("avain", avain);
				doc.replaceItemValue("pvm", pvm);
				doc.replaceItemValue("tyopisteid", tyopisteid);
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
			doc = view.getDocumentByKey(avain(pvm, tyopisteid), true);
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