package fi.customer.notesorm;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeMap;
import java.util.Vector;

import javax.faces.context.FacesContext;

import com.ibm.xsp.designer.context.XSPContext;

import testipackage.ENUMS;
import testipackage.Ovi2;
import testipackage.Oviluonti;
import testipackage.ENUMS.PARIOVITIETO;

import fi.customer.notesorm.TietokantaluokatVarastohallinta.Saldovahennys;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.edux.Liite_lasitilaus_EXCEL;
import fi.edux.Materiaalitieto;
import fi.edux.Valinta;
import fi.sentatel.notesorm.Basics;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.Interface_ENUMS;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;
import fi.sentatel.notesorm.Tietokantaolio.DOKUMENTIN_KENTTATYYPPI;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.NotesException;
import lotus.domino.Session;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;
import lotus.domino.corba.DCCache;

public class TietokantaKasittelyCustom {

	public static final String HAKUSANA_PALVELIN = "palvelimen_nimi";
	public static final String HAKUSANA_TIETOKANNAN_POLKU = "tietokannan_polku";
	public static final String ASETUS_PROFIILIVAIHTOEHTO = "profiilivaihtoehto";
	public static final String ASETUS_MATERIAALIVAIHTOEHTO = "materiaalivaihtoehto";
	public static final String ASETUS_MUOTOVAIHTOEHTO = "muotovaihtoehto";
	public static final String ASETUS_VIIVAKOODI = "F5E833D91DC3ED2FC225833E0031E9E1";

	public static void nimea_sarja_uudelleen(String tilaussarjaid,
			String sarjan_nimi) {
		Basics basics = new Basics();
		Database liitehallinta_db = null;
		View view3 = null;
		Document tilassarjadoc = null;
		try {
			liitehallinta_db = basics.getSession().getDatabase("",
					"tuotannon_ohjaus");
			view3 = liitehallinta_db.getView("TilaussarjatByTilaussarjaID");
			tilassarjadoc = view3.getDocumentByKey(tilaussarjaid, true);
			if (tilassarjadoc != null) {
				tilassarjadoc.replaceItemValue("nimi", sarjan_nimi);
				tilassarjadoc.save();
			}
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(tilassarjadoc, view3, liitehallinta_db);
	}

	public static void tallenna_hoylan_viikkolista(
			TreeMap<String, Materiaalitieto> materiaalit, Calendar cal) {
		Database db = null;
		Document doc = null;
		Document next_doc = null;
		Basics basics = new Basics();
		View view = null;
		DocumentCollection dc = null;
		try {
			if (basics.getDatabase().getFilePath().contains("template")) {
				db = basics.getSession().getDatabase("",
						"tuotannon_template.nsf");
			} else {
				db = basics.getSession().getDatabase("", "edux/tuotanto.nsf");
			}
			view = db.getView("hoylantyolista");
			String viikkkojavuosi = Integer.toString(cal
					.get(Calendar.WEEK_OF_YEAR))
					+ Integer.toString(cal.get(Calendar.YEAR));
			dc = view.getAllDocumentsByKey(viikkkojavuosi);
			doc = dc.getFirstDocument();
			HashMap<String, String> materiaalimap = new HashMap<String, String>();

			while (doc != null) {
				String tyyppi = doc.getItemValueString("tyyppi");
				String materiaali = doc.getItemValueString("materiaali");
				String leveys = Integer.toString((int) doc
						.getItemValueDouble("leveys"));
				String paksuus = Integer.toString((int) doc
						.getItemValueDouble("paksuus"));
				String luokka = doc.getItemValueString("luokka");
				String tunniste = luokka + "-" + leveys;
				// String tunniste = luokka + "-" + tyyppi + "-" + materiaali +
				// "-" + paksuus + "-" + leveys;
				materiaalimap.put(tunniste, doc.getUniversalID());
				next_doc = dc.getNextDocument(doc);
				doc.recycle();
				doc = next_doc;
			}
			// System.out.println(materiaalimap.keySet());

			for (String key : materiaalit.keySet()) {
				Materiaalitieto mt = materiaalit.get(key);
				String tyyppi = mt.getTyyppi();
				String luokka = mt.getLuokka();
				if (luokka == null) {
					luokka = "";
				}
				String materiaali = mt.getMateriaali();
				if (materiaali == null) {
					materiaali = "";
				}
				String leveys = Integer.toString((int) mt.getLeveys());
				String paksuus = Integer.toString((int) mt.getPaksuus());
				String tunniste = luokka + "-" + leveys;
				// String tunniste = luokka + "-" + tyyppi + "-" + materiaali +
				// "-" + paksuus + "-" + leveys;
				if (materiaalimap.get(tunniste) != null) {
					doc = db.getDocumentByUNID(materiaalimap.get(tunniste));
					doc.replaceItemValue("pituus", mt.getPituus());
					doc.save();
				} else {
					boolean luokka_ok = true;
					if (luokka.toLowerCase().contains("ei kynnystä")) {
						luokka_ok = false;
					}
					if (luokka_ok) {
						doc = db.createDocument();
						doc.replaceItemValue("form", "hoylantyolista");
						doc.replaceItemValue("materiaali", mt.getMateriaali());
						doc.replaceItemValue("luokka", mt.getLuokka());
						doc.replaceItemValue("leveys", mt.getLeveys());
						doc.replaceItemValue("paksuus", mt.getPaksuus());
						doc.replaceItemValue("pituus", mt.getPituus());
						doc.replaceItemValue("tyyppi", mt.getTyyppi());
						doc.replaceItemValue("viikko", Integer.toString(cal
								.get(Calendar.WEEK_OF_YEAR)));
						doc.replaceItemValue("vuosi", Integer.toString(cal
								.get(Calendar.YEAR)));
						doc.computeWithForm(false, false);
						doc.save();
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, dc, view, db);
	}

	public static HashMap<String, String> eansById() {
		HashMap<String, String> eans = new HashMap<String, String>();
		Database db = null;
		ViewEntryCollection vec = null;
		View view1 = null;
		try {
			db = new Basics().getDatabase();
			view1 = db.getView("eans");
			vec = view1.getAllEntries();
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextentry = null;
			while (ve != null) {
				if (ve.isDocument()) {
					Document doc = ve.getDocument();
					String id = doc.getItemValueString("id");
					// String produktnr = doc.getItemValueString("produktnr");
					String prdean = doc.getItemValueString("prdean");
					String produktbeskrivelse = doc
							.getItemValueString("produktbeskrivelse");
					// String produktname =
					// doc.getItemValueString("produktname");
					// String valinta = produktbeskrivelse + "(" + prdean + ")"
					// + "|" + id;
					eans.put(id, prdean);
				}

				nextentry = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextentry;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(vec, view1, db);
		return eans;
	}

	// Haetaan lasirakennevalikko liitehallintasovelluksesta halutulta
	// rakennenumeroväliltä
	public static List<String> hae_lasirakennevalikko(int aloitusindeksi,
			int lopetusindeksi) {
		List<String> valikko = new Vector<String>();
		Basics basics = new Basics();
		try {
			Session session = basics.getSession();
			Database db = session.getDatabase("", "Edux_liitehallinta.nsf");
			View view1 = db.getView("Lasirakennetiedot_YHDISTETTY");

			ViewEntryCollection vec = view1.getAllEntries();
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextentry = null;
			while (ve != null) {
				if (ve.isDocument()) {
					Document doc = ve.getDocument();
					String lasielementin_rakenne = doc
							.getItemValueString("lasielementin_rakenne");
					String lasielementin_rak_nro = doc
							.getItemValueString("lasielementin_rak_nro");
					String valoaukkotiedotid = doc
							.getItemValueString("valoaukkotiedotid");
					try {
						int nro = Integer.parseInt(lasielementin_rak_nro);
						if (nro >= aloitusindeksi && nro <= lopetusindeksi) {
							String valinta = lasielementin_rakenne + "|"
									+ valoaukkotiedotid;
							valikko.add(valinta);
						}
					} catch (Exception e) {
						e.printStackTrace();
					}
				}

				nextentry = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextentry;
			}

			Basics.incinerate(vec, view1, db);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return valikko;
	}

	public static String liita_pdf(java.io.File file) {
		String url = "notfound";

		Database db = TietokantaKasittely.hae_tietokanta("tuotannon_ohjaus");
		try {
			View view1 = db.getView("LiitteetByTag");
			view1.refresh();
			view1.setAutoUpdate(false);
			Document rdoc = view1.getDocumentByKey(
					"kokoonpanoluettelo_preview", true);

			if (rdoc != null) {

				// rdoc.removePermanently(true);
				rdoc.replaceItemValue("form", "poisto");
				rdoc.save();
			}

			rdoc = db.createDocument();

			rdoc.replaceItemValue("form", "Liite");
			rdoc.computeWithForm(false, false);
			rdoc.replaceItemValue("tag", "kokoonpanoluettelo_preview");
			lotus.domino.RichTextItem rtitem = rdoc.createRichTextItem("Body");
			rtitem.embedObject(
					lotus.domino.local.EmbeddedObject.EMBED_ATTACHMENT, "",
					file.getAbsolutePath(), null);
			rdoc.computeWithForm(false, false);

			url = "http://o.seu.net/Edux_liitehallinta.nsf/0/";
			FacesContext facesContext = FacesContext.getCurrentInstance();
			XSPContext context = XSPContext.getXSPContext(facesContext);
			String contexturl = context.getUrl().toString();
			if (!contexturl.contains("Edux_liitehallinta.nsf")) {
				url = "https://pronet.edux.fi/tuotannon_ohjaus.nsf/0/";
			}
			url = url + rdoc.getUniversalID()
					+ "/%24FILE/custom_door_preview.pdf";

			rdoc.save();
			view1.refresh();

			Basics.incinerate(rdoc, view1, db);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return url;

	}

	public static String liita_excel(java.io.File file, String liitenimi) {
		String url = "notfound";

		Database db = TietokantaKasittely.hae_tietokanta("tuotannon_ohjaus");
		try {
			View view1 = db.getView("LiitteetByTag");
			view1.refresh();
			view1.setAutoUpdate(false);
			Document rdoc = view1.getDocumentByKey(liitenimi, true);

			if (rdoc == null) {
				rdoc = db.createDocument();
				// rdoc.removePermanently(true);
				// rdoc.replaceItemValue("form", "poisto");
				rdoc.replaceItemValue("form", "Liite");
				rdoc.computeWithForm(false, false);
				rdoc.save();
			}

			rdoc.replaceItemValue("tag", liitenimi);
			rdoc.removeItem("Body");
			lotus.domino.RichTextItem rtitem = rdoc.createRichTextItem("Body");
			rtitem.embedObject(
					lotus.domino.local.EmbeddedObject.EMBED_ATTACHMENT, "",
					file.getAbsolutePath(), null);
			rdoc.computeWithForm(false, false);

			url = "http://o.seu.net/Edux_liitehallinta.nsf/0/";
			FacesContext facesContext = FacesContext.getCurrentInstance();
			XSPContext context = XSPContext.getXSPContext(facesContext);
			String contexturl = context.getUrl().toString();
			if (!contexturl.contains("Edux_liitehallinta.nsf")) {
				url = "https://pronet.edux.fi/tuotannon_ohjaus.nsf/0/";
			}
			url = url + rdoc.getUniversalID() + "/%24FILE/" + liitenimi
					+ ".xlsx";

			rdoc.save();
			view1.refresh();

			Basics.incinerate(rdoc, view1, db);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return url;

	}

	public static String liita_pdf_ce(java.io.File file) {
		String url = "notfound";

		Database db = TietokantaKasittely.hae_tietokanta("tuotannon_ohjaus");
		try {
			View view1 = db.getView("LiitteetByTag");
			// view1.refresh();
			view1.setAutoUpdate(false);
			Document rdoc = view1.getDocumentByKey("ce_tarra_preview", true);

			if (rdoc != null) {
				// rdoc.removePermanently(true);
				rdoc.replaceItemValue("form", "poisto");
				rdoc.save();
			}

			rdoc = db.createDocument();

			rdoc.replaceItemValue("form", "Liite");
			rdoc.computeWithForm(false, false);
			rdoc.replaceItemValue("tag", "ce_tarra_preview");
			lotus.domino.RichTextItem rtitem = rdoc.createRichTextItem("Body");
			rtitem.embedObject(
					lotus.domino.local.EmbeddedObject.EMBED_ATTACHMENT, "",
					file.getAbsolutePath(), null);
			rdoc.computeWithForm(false, false);

			url = "https://o.seu.net/Edux_liitehallinta.nsf/0/";
			FacesContext facesContext = FacesContext.getCurrentInstance();
			XSPContext context = XSPContext.getXSPContext(facesContext);
			String contexturl = context.getUrl().toString();
			if (!contexturl.contains("Edux_liitehallinta.nsf")) {
				url = "http://pronet.edux.fi/tuotannon_ohjaus.nsf/0/";
			}
			url = url + rdoc.getUniversalID() + "/%24FILE/ce_sticker_temp.pdf";

			rdoc.save();
			// view1.refresh();

			Basics.incinerate(rdoc, view1, db);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return url;

	}

	public static List<Ovi2> hae_testiovet() {
		Vector<Ovi2> tilatut_ovet = new Vector<Ovi2>();
		try {
			String ovimalli = "01171C7756AC0D52C2257F79003A286E";
			// String ovimalli =
			// piirto_asetus.getDokumentin_kentat().get("ovimalli").getStringValue();

			Tietokantaolio kehatiedot = TietokantaKasittely
					.hae_olio_nakymasta_hakusanalla(ovimalli,
							TIETOKANTALUOKKA.OVIMALLIKOHTAISET_KEHATIEDOT,
							"Ovimallikohtaiset_kehatiedot",
							TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			Vector<Tietokantaolio> kehaasetukset = new Vector<Tietokantaolio>();
			kehaasetukset.add(kehatiedot);

			Tietokantaolio lasikoot = TietokantaKasittely
					.hae_olio_nakymasta_hakusanalla(ovimalli,
							TIETOKANTALUOKKA.OVIMALLIKOHTAISET_LASIKOOT,
							"Ovimallikohtaiset_lasikoot",
							TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			Vector<Tietokantaolio> lasikokotiedot = new Vector<Tietokantaolio>();
			lasikokotiedot.add(lasikoot);

			// Vector<Tietokantaolio> piirtoasetukset = new
			// Vector<Tietokantaolio>();
			// piirtoasetukset.add(piirto_asetus);
			Ovi2 ovi = new Ovi2();
			ovi.getDokumentin_kentat().get("oviluokka").setStringValue(
					"Ulko-ovi");

			// alustetaan kentï¿½t enumerointeja varten
			List<String> enum_kenttanimet = Arrays.asList("enum_oviluokka",
					"enum_ovirakenne", "enum_katisyys", "enum_tayslasinen",
					"enum_pariovitieto", "enum_lasitus");

			List<String> oven_koodikentat = Arrays.asList("pintahelat", // kokoonpanoluettelossa
					// ok
					"lasitus", // ei kokoonpanoluettelossa
					"lasitus_vaihtoehto2", // ei kokoonpanoluettelossa
					"lasitus_vaihtoehto3", // ei kokoonpanoluettelossa
					"karmisyvyys",// kokoonpanoluettelossa ok
					"paneeli", // kokoonpanoluettelossa ok
					"paneeli2", // kokoonpanoluettelossa ok
					"kynnys",
					"lasiaukko", // ei kokoonpanoluettelossa
					"ovirakenne", "ovimalli", "ovityyppi", "painike", // kokoonpanoluettelossa
					// ok
					"lukkorunko", // kokoonpanoluettelossa ok
					"vari", // kokoonpanoluettelossa ok
					"vari2" // kokoonpanoluettelossa ok
					, "varikartta", "varikartta2");

			List<String> oven_koodikentat2 = Arrays.asList("merkki",
					"tilausnumero", "yhteyshenkilo");

			ovi.getDokumentin_kentat().get("ovileveys").setDoubleValue(870);
			ovi.getDokumentin_kentat().get("ovileveys").setStringValue("870");
			ovi.getDokumentin_kentat().get("ovikorkeus").setDoubleValue(1990);
			ovi.getDokumentin_kentat().get("ovikorkeus").setStringValue("1990");

			for (String enum_kenttanimi : enum_kenttanimet) {
				Dokumentin_kentta kentta = new Dokumentin_kentta(
						DOKUMENTIN_KENTTATYYPPI.ENUMEROINTI);
				ovi.getDokumenttiin_kuulumattomat_kentat().put(enum_kenttanimi,
						kentta);
			}
			for (String enum_kenttanimi : oven_koodikentat) {
				Dokumentin_kentta kentta = new Dokumentin_kentta(
						DOKUMENTIN_KENTTATYYPPI.STRING);
				ovi.getDokumenttiin_kuulumattomat_kentat().put(enum_kenttanimi,
						kentta);
			}
			for (String enum_kenttanimi : oven_koodikentat2) {
				Dokumentin_kentta kentta = new Dokumentin_kentta(
						DOKUMENTIN_KENTTATYYPPI.STRING);
				ovi.getDokumentin_kentat().put(enum_kenttanimi, kentta);
			}

			ovi.getSisalto().put(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_KEHATIEDOT,
					kehaasetukset);
			ovi.getSisalto().put(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_LASIKOOT,
					lasikokotiedot);
			// ovi.getSisalto().put(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_PIIRTOASETUKSET,
			// piirtoasetukset);
			// ovi.getDokumentin_kentat().get("ovimalli").setStringValue(asetus.getDokumentin_kentat().get("ovimalli").getStringValue());

			ovi.getDokumentin_kentat().get("ovikatisyys").setStringValue(
					"vasen");
			ovi.getDokumenttiin_kuulumattomat_kentat().get("ovirakenne")
					.setStringValue("Vakiorakenne");
			ovi.getDokumentin_kentat().get("kpl").setDoubleValue(1);
			ovi.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys")
					.setDoubleValue(56);
			Oviluonti.tayta_ovitiedot(ovi);
			tilatut_ovet.add(ovi);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return tilatut_ovet;
	}

	// public static Tietokantaolio hae_ovimallikohtainen_asetus(String
	// ovimalliid){
	// List<Tietokantaolio> asetukset =
	// TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanalla(ovimalliid,
	// TIETOKANTALUOKKA.OVIMALLIKOHTAISET_ASETUKSET,
	// "Ovimallikohtaiset_asetuksetByOvimalliID", "");
	// for(Tietokantaolio asetus: asetukset){
	// String asetuksen_ovimalli =
	// asetus.getDokumentin_kentat().get("ovimalli").getStringValue();
	// if(asetuksen_ovimalli.equals(ovimalliid)){
	// return asetus;
	// }
	// }
	// return null;
	// }

	public static Tietokantaolio hae_ovimallikohtainen_kehatietoasetus(
			String ovimalliid) {
		List<Tietokantaolio> asetukset = TietokantaKasittely
				.hae_kaikki_oliot_nakymasta_hakusanalla(ovimalliid,
						TIETOKANTALUOKKA.OVIMALLIKOHTAISET_ASETUKSET,
						"Ovimallikohtaiset_kehatiedot",
						TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		for (Tietokantaolio asetus : asetukset) {
			String asetuksen_ovimalli = asetus.getDokumentin_kentat().get(
					"ovimalli").getStringValue();
			if (asetuksen_ovimalli.equals(ovimalliid)) {
				return asetus;
			}
		}
		return null;
	}

	public static List<String> hae_kaikki_ovimallit_valintalistaan() {
		List<String> ovirakenteet = new Vector<String>();

		try {
			View valinnat = hae_db().getView("(talomallit2)");
			ViewEntryCollection vec = valinnat.getAllEntries();
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextentry = null;
			while (ve != null) {
				if (ve.isDocument()) {
					Document doc = ve.getDocument();
					ovirakenteet.add(doc.getItemValueString("talomalli") + "|"
							+ doc.getItemValueString("talomalliid"));
				}

				nextentry = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextentry;
			}
			vec.recycle();

			Basics.incinerate(vec, ve, nextentry, valinnat);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return ovirakenteet;
	}

	@SuppressWarnings("unchecked")
	public static HashMap<String, List<String>> hae_kaikki_ovirakenteiden_ovimallit(
			List<String> kaikki_ovimallit) {
		HashMap<String, List<String>> valintalista = new HashMap<String, List<String>>();

		try {
			View valinnat = hae_db().getView("(valintahallinta)");
			ViewEntryCollection vec = valinnat
					.getAllEntriesByKey("Ovirakenteet");
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextentry = null;
			while (ve != null) {
				if (ve.isDocument()) {

					Document doc = ve.getDocument();
					String ovirakenneid = doc.getItemValueString("valintaid");
					List<String> saatavuus = doc.getItemValue("saatavuus");
					List<String> ovirakenteen_ovimallit = new Vector<String>();
					for (String ovivalinta : kaikki_ovimallit) {
						String valintaid = ovivalinta.substring(ovivalinta
								.indexOf("|") + 1, ovivalinta.length());
						if (saatavuus.contains(valintaid)) {
							ovirakenteen_ovimallit.add(ovivalinta);
						}
					}
					valintalista.put(ovirakenneid, ovirakenteen_ovimallit);

				}
				nextentry = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextentry;
			}
			vec.recycle();

			Basics.incinerate(vec, ve, nextentry, valinnat);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return valintalista;
	}

	public static List<String> hae_kaikki_ovirakenteet_valintalistaan() {
		List<String> ovirakenteet = new Vector<String>();

		try {
			View valinnat = hae_db().getView("(valintahallinta)");
			ViewEntryCollection vec = valinnat.getAllEntriesByKey(
					"Ovirakenteet", true);
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextentry = null;
			while (ve != null) {
				if (ve.isDocument()) {
					Document doc = ve.getDocument();
					ovirakenteet.add(doc.getItemValueString("nimi") + "|"
							+ doc.getItemValueString("valintaid"));
				}

				nextentry = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextentry;
			}
			vec.recycle();

			Basics.incinerate(vec, ve, nextentry, valinnat);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return ovirakenteet;
	}

	public static HashMap<String, HashMap<String, String>> hae_tietokantojen_tiedot_sovelluksittain(
			String databasepath) {
		HashMap<String, HashMap<String, String>> tietokantojen_tiedot_sovelluksittain = new HashMap<String, HashMap<String, String>>();
		HashMap<String, String> tuotannon_ohjaussovellus = new HashMap<String, String>();
		HashMap<String, String> pronet = new HashMap<String, String>();
		HashMap<String, String> varastohallinta = new HashMap<String, String>();

		// testitietokanta extralla
		if (databasepath.contains("Edux_liitehallinta")) {
			pronet.put(HAKUSANA_PALVELIN, "extra/Sentatel Oy");
			pronet.put(HAKUSANA_TIETOKANNAN_POLKU, "Edux_liitehallinta.nsf");

			tuotannon_ohjaussovellus
					.put(HAKUSANA_PALVELIN, "extra/Sentatel Oy");
			tuotannon_ohjaussovellus.put(HAKUSANA_TIETOKANNAN_POLKU,
					"Edux_liitehallinta.nsf");
			varastohallinta.put(HAKUSANA_PALVELIN, "extra/Sentatel Oy");
			varastohallinta.put(HAKUSANA_TIETOKANNAN_POLKU, "Varastohallinta.nsf");
		}

		// tuotantotietokanta pronetissä
		if (databasepath.contains("tuotannon_ohjaus")
				|| databasepath.contains("liitehallinta_template")) {
			pronet.put(HAKUSANA_PALVELIN, "");
			pronet.put(HAKUSANA_TIETOKANNAN_POLKU, "Edux/ovihallinta.nsf");
			// if(Liite_lasitilaus_EXCEL.lasirakenneuudistus()){
			// pronet.put(HAKUSANA_TIETOKANNAN_POLKU, "ovihallintademo.nsf");
			// }

			tuotannon_ohjaussovellus.put(HAKUSANA_PALVELIN, "");
			tuotannon_ohjaussovellus.put(HAKUSANA_TIETOKANNAN_POLKU,
					"tuotannon_ohjaus.nsf");
			varastohallinta.put(HAKUSANA_PALVELIN, "");
			varastohallinta.put(HAKUSANA_TIETOKANNAN_POLKU, "Varastohallinta.nsf");
		}
		tietokantojen_tiedot_sovelluksittain.put(TietokantaluokatPronet.PRONET,
				pronet);
		tietokantojen_tiedot_sovelluksittain.put(
				TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS,
				tuotannon_ohjaussovellus);
		tietokantojen_tiedot_sovelluksittain.put(
				TietokantaluokatVarastohallinta.VARASTOHALLINTA,
				varastohallinta);
		return tietokantojen_tiedot_sovelluksittain;
	}

	public static HashMap<String, String> hae_oviluokat() {
		HashMap<String, String> otsikot = new HashMap<String, String>();
		try {
			View valinnat = hae_db().getView("(kaikkivalinnat)");
			ViewEntryCollection vec = valinnat.getAllEntries();
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextentry = null;

			while (ve != null) {
				otsikot.put(ve.getColumnValues().get(3).toString(), ve
						.getColumnValues().get(1).toString());

				nextentry = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextentry;
			}
			vec.recycle();

			Basics.incinerate(vec, ve, nextentry, valinnat);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return otsikot;
	}

	// public static HashMap<String, Valinta> hae_otsikot2() {
	// HashMap<String, Valinta> otsikot = new HashMap<String, Valinta>();
	// try {
	// View valinnat = hae_db().getView("(kaikkivalinnat)");
	// ViewEntryCollection vec = valinnat.getAllEntries();
	// ViewEntry ve = vec.getFirstEntry();
	// ViewEntry nextentry=null;
	//		    
	// while(ve!=null) {
	// if(ve.isDocument()){
	// Document doc = ve.getDocument();
	// String valintaid = doc.getItemValueString("valintaid");
	// String nimi = doc.getItemValueString("nimi");
	// String lasirakenneid = doc.getItemValueString("lasirakenneid");
	// Valinta valinta = new Valinta(valintaid, nimi, lasirakenneid);
	// otsikot.put(valintaid, valinta);
	// }
	// nextentry = vec.getNextEntry(ve);
	// ve.recycle();
	// ve=null;
	// ve=nextentry;
	// }
	// vec.recycle();
	//		   
	// Basics.incinerate(vec,ve,nextentry,valinnat);
	// } catch (Exception e) {
	// // TODO Auto-generated catch block
	// e.printStackTrace();
	// }
	// return otsikot;
	// }
	//	 

	public static HashMap<String, String> hae_otsikot() {
		HashMap<String, String> otsikot = new HashMap<String, String>();
		try {
			View valinnat = hae_db().getView("(kaikkivalinnat)");
			ViewEntryCollection vec = valinnat.getAllEntries();
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextentry = null;

			while (ve != null) {
				otsikot.put(ve.getColumnValues().get(0).toString(), ve
						.getColumnValues().get(1).toString());

				nextentry = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextentry;
			}
			vec.recycle();

			Basics.incinerate(vec, ve, nextentry, valinnat);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return otsikot;
	}
	public static HashMap<String,HashMap<String,Double>> vahennettavat_koodit3(HashMap<String,List<Tietokantaolio>> saldovahennykset_by_oviid, List<Ovi2> kaikki_ovet, HashMap<String, Tietokantaolio> varastoartikkelimap){
		return TietokantaKasittelyCustom.vahennettavat_koodit33(saldovahennykset_by_oviid, kaikki_ovet, varastoartikkelimap);
	}
	public static HashMap<String,HashMap<String,Double>> vahennettavat_koodit33(HashMap<String,List<Tietokantaolio>> saldovahennykset_by_oviid, List<Ovi2> kaikki_ovet, HashMap<String, Tietokantaolio> varastoartikkelimap){
		HashMap<String,HashMap<String,Double>> vahennettavat_koodit = new HashMap<String,HashMap<String,Double>>();
		try{
			
//			System.out.println(tilaukset.size());
//			List<Ovi2> kaikki_ovet = Apufunktiot.tayta_kaikki_ovet2(tilaussarjat, varastoartikkelimap, tilaukset, sallitut_oviidt);
//			System.out.println(kaikki_ovet.size());
			vahennettavat_koodit = TietokantaKasittelyCustom.vahennettavat_koodit(varastoartikkelimap,kaikki_ovet,saldovahennykset_by_oviid);
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return vahennettavat_koodit;
	}

	public static void tee_saldovahennykset(List<Ovi2> kaikki_ovet,boolean testmode, String tyopisteid, HashMap<String,HashMap<String,Double>> vahennettavat_koodit, HashMap<String,Tietokantaolio> varastoartikkelimap) {
//		System.out.println("tee_saldovahennykset");
		Basics basics = new Basics();
		HashMap<String,Integer> artikkelimaara_by_varastoartikkeli = new HashMap<String,Integer>();
		HashMap<String,Ovi2> ovimap = new HashMap<String,Ovi2>();
		for(Ovi2 ovi: kaikki_ovet){
			ovimap.put(ovi.getFormID(), ovi);
		}
		try {
//			System.out.println("view1: " + view);
			// Päivitetään varastosaldot

			HashMap<String,Double> koodimap = new HashMap<String,Double>();
			HashMap<String,List<String>> lokimap = new HashMap<String,List<String>>();
			for(String oviid: vahennettavat_koodit.keySet()){
				HashMap<String,Double> oven_koodit = vahennettavat_koodit.get(oviid);
				for (String varastokoodi : oven_koodit.keySet()) {
					Double koodit = oven_koodit.get(varastokoodi);
					Double koostemaara = koodimap.get(varastokoodi);
					if(koostemaara == null){
						koostemaara = 0.0;
					}
					koostemaara += koodit;
					koodimap.put(varastokoodi, koostemaara);
					int koodimaara = (int) (double) koodit;
					
					List<String> loki = lokimap.get(varastokoodi);
					if(loki == null){
						loki = new Vector<String>();
					}
					Ovi2 ovi = ovimap.get(oviid);
					if(ovi != null){
						int ovinro = (int) ovi.getDokumentin_kentat().get("nro").getDoubleValue();
						String rivi = 
							ovi.getDokumentin_kentat().get("tilausnumero").getStringValue()
							+
							"/"
							+ ovinro
							+ ": "
							+ koodimaara
							+ "kpl"
							;
						loki.add(rivi);
						lokimap.put(varastokoodi, loki);
					}
				}
			}
			
				for (String varastokoodi : koodimap.keySet()) {
					Double koodit = koodimap.get(varastokoodi);
//					System.out.println(varastokoodi + ": " + koodit);
					if (koodit != null) {
//						System.out.println("view: " + view);
						Tietokantaolio varastoartikkeli = varastoartikkelimap.get(varastokoodi);
//						System.out.println("doc: " + doc);
						if (varastoartikkeli != null) {
							Date inventoitu_viimeksi_cal = varastoartikkeli.getDokumentin_kentat().get("inventoitu_viimeksi").getDateValue();
							
							boolean aika_ok = false;
							if(inventoitu_viimeksi_cal != null){
								
							}
							String tuotenimi = varastoartikkeli.getDokumentin_kentat().get("tuotenimi").getStringValue();
							String metsakatokoodi = varastoartikkeli.getDokumentin_kentat().get("metsakatokoodi").getStringValue();
							List<String> tpid = varastoartikkeli.getDokumentin_kentat().get("tyopisteid").getListValue();

//							System.out.println("tuotenimi: " + tuotenimi);
//							System.out.println("tpid: " + tpid);
//							System.out.println("tyopisteid: " + tyopisteid);
//							if(tyopisteid.contains("2134")){
//								System.out.println(tuotenimi + ": " + tpid);
//							}
							
							if(tpid != null){
								//if(tpid.contains(tyopisteid) && !testmode){
									double saldo = varastoartikkeli.getDokumentin_kentat().get("saldo").getDoubleValue();
									double uusi_saldo = saldo - koodit;
									varastoartikkeli.getDokumentin_kentat().get("saldo").setDoubleValue(uusi_saldo);
									varastoartikkeli.tallenna_kaikki_tiedot();
									
									Tietokantaolio saldomuutos = Tietokantaoliovalinta.tietokantaoliovalinta_varastohallinta(TIETOKANTALUOKKA.SALDOMUUTOS);
									saldomuutos.getDokumentin_kentat().get("muutos").setDoubleValue(koodit);
									saldomuutos.getDokumentin_kentat().get("uusi_saldo").setDoubleValue(uusi_saldo);
									saldomuutos.getDokumentin_kentat().get("vanha_saldo").setDoubleValue(saldo);
									saldomuutos.getDokumentin_kentat().get("varastoartikkeliid").setStringValue(varastoartikkeli.getFormID());
								//	saldomuutos.getDokumentin_kentat().get("metsakatokoodi").setStringValue(metsakatokoodi);
									
									/* //  UUSI OSA 11.11.2025: kopioidaan myös metsakatokoodi, jos se löytyy varastoartikkelilta
								    if (varastoartikkeli.getDokumentin_kentat().containsKey("metsakatokoodi")) {
								        String metsakatokoodi = varastoartikkeli.getDokumentin_kentat().get("metsakatokoodi").getStringValue();
								        saldomuutos.getDokumentin_kentat().get("metsakatokoodi").setStringValue(metsakatokoodi);
								        
								    }*/
									
									List<String> loki = lokimap.get(varastokoodi);
//									System.out.println("loki: " + loki);
									if(loki != null){
										String[] loki_array = new String[loki.size()];	
										loki.toArray(loki_array);
										saldomuutos.getDokumentin_kentat().get("loki").setListValue(loki);
										saldomuutos.getDokumentin_kentat().get("loki").setArrayValue(loki_array);
										saldomuutos.getDokumentin_kentat().get("aika").setDateValue(Calendar.getInstance().getTime());
//										saldomuutos.getDokumentin_kentat().get("loki").setArrayValue(loki.toArray());
										saldomuutos.getDokumentin_kentat().get("kirjaaja").setStringValue("automaattivähennys");
									//	saldomuutos.getDokumentin_kentat().get("metsakatokoodi").setStringValue("testi");
										System.out.println("Metsäkatokoodi");
										saldomuutos.tallenna_kaikki_tiedot();
									}
								//}
								if(tpid.contains(tyopisteid) && testmode){
									Integer lkm = artikkelimaara_by_varastoartikkeli.get(tuotenimi);
									if(lkm == null){
										lkm = 0;
									}
									lkm = (int) (lkm + koodit);
									artikkelimaara_by_varastoartikkeli.put(tuotenimi, lkm);
								}
							}
						}
					}

//					if(tyopisteid.contains("2134")){
//						break;
//					}
				}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
//		System.out.println("artikkelimaara_by_varastoartikkeli: " + artikkelimaara_by_varastoartikkeli);
		
	}
	

	public static void paivita_saldovaraukset(HashMap<String,Double> lisattavat_koodit, View view, Document doc) {
//		System.out.println("paivita_saldovaraukset");
		try {
			for (String varastokoodi : lisattavat_koodit.keySet()) {
				Double koodit = lisattavat_koodit.get(varastokoodi);
				if (koodit != null) {
					doc = view.getDocumentByKey(varastokoodi, true);
					if (doc != null) {
						double saldo = doc.getItemValueDouble("saldovaraus");
						doc.replaceItemValue("saldovaraus", koodit);
						doc.save();
						doc.recycle();
					}
				}
			}
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	public static Tietokantaolio kopioi_olio(Tietokantaolio kopioitava){
		Tietokantaolio kopio = Tietokantaoliovalinta.tietokantaoliovalinta_varastohallinta(kopioitava.getOliotyyppi());
		for(String kenttanimi: kopioitava.getDokumentin_kentat().keySet()){
			Dokumentin_kentta kopioitava_kentta = kopioitava.getDokumentin_kentat().get(kenttanimi);
			kopio.getDokumentin_kentat().put(kenttanimi, kopioitava_kentta.kopioi());
		}
		for(String kenttanimi: kopioitava.getDokumenttiin_kuulumattomat_kentat().keySet()){
			Dokumentin_kentta kopioitava_kentta = kopioitava.getDokumenttiin_kuulumattomat_kentat().get(kenttanimi);
			kopio.getDokumenttiin_kuulumattomat_kentat().put(kenttanimi, kopioitava_kentta.kopioi());
		}
		kopio.setCreated(kopioitava.getCreated());
		kopio.setForm(kopioitava.getForm());
		kopio.setFormID(kopioitava.getFormID());
		kopio.setFormID_kentta(kopioitava.getFormID_kentta());
		kopio.setLastModified(kopioitava.getLastModified());
		kopio.setOliotyyppi(kopioitava.getOliotyyppi());
		kopio.setRyhmat_joilla_poisto_oikeus(kopioitava.getRyhmat_joilla_poisto_oikeus());
		kopio.setSovellus(kopioitava.getSovellus());
		kopio.setUNID(kopioitava.getUNID());
		return kopio;
	}
	
	public static void tayta_vahennettavat_koodit(
			Ovi2 ovi,
			HashMap<String,Tietokantaolio> yksikkomap,
			HashMap<String,Tietokantaolio> varastoartikkelimap,
			HashMap<String,List<Tietokantaolio>> saldovahennykset_by_oviid,
			HashMap<String,List<Tietokantaolio>> saldovahennykset_by_oviid_kaikki
	){
//		HashMap<String,Double> maaratbyoviid = new HashMap<String,Double>();
//		maaratbyoviid.put(ovi.getFormID(), 1.0);
		int ovikpl = (int) ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
		HashMap<String,HashMap<String,Double>> vk = TietokantaKasittelyCustom.vahennettavat_koodit(varastoartikkelimap,Arrays.asList(ovi), saldovahennykset_by_oviid);
		for(String oviid: vk.keySet()){
			List<Tietokantaolio> oven_saldovahennykset = new ArrayList<Tietokantaolio>();
			if(saldovahennykset_by_oviid_kaikki != null){
				if(saldovahennykset_by_oviid_kaikki.get(oviid) != null){
					oven_saldovahennykset = saldovahennykset_by_oviid_kaikki.get(oviid);
				}
			}
//			System.out.println(oviid + ": " + oven_saldovahennykset.size());
			
			HashMap<String,Double> vahennettavat_koodit = vk.get(oviid);
			for (String koodi : vahennettavat_koodit.keySet()) {
				Tietokantaolio varastoartikkeli = varastoartikkelimap.get(koodi);
				if (varastoartikkeli != null) {
					String yksikko = "kpl"; 
					String yksikkokoodi = varastoartikkeli.getDokumentin_kentat().get("yksikko").getStringValue();
					if(yksikkomap.get(yksikkokoodi) != null){
						yksikko = yksikkomap.get(yksikkokoodi).getDokumentin_kentat().get("arvo").getStringValue();
					}
					int maara = (int)(double)(vahennettavat_koodit.get(koodi));
					int maara_per_ovi = maara/ovikpl;
//					System.out.println(koodi + ": " + maara_per_ovi);
					
					for(Tietokantaolio saldovahennys: oven_saldovahennykset){
						double saldovahennys_kpl = saldovahennys.getDokumentin_kentat().get("maara").getDoubleValue();
						String tyopisteid = saldovahennys.getDokumentin_kentat().get("tyopisteid").getStringValue();
						List<String> tyopisteidlista = varastoartikkeli.getDokumentin_kentat().get("tyopisteid").getListValue();
						if(tyopisteidlista.contains(tyopisteid)){
							List<Saldovahennys> suodatetut_saldovahennykset = ovi.getSaldovahennykset_by_varastokoodi().get(koodi);
							if(suodatetut_saldovahennykset == null){
								suodatetut_saldovahennykset = new ArrayList<Saldovahennys>();
							}
							Dokumentin_kentta maarakentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.DOUBLE);
							Dokumentin_kentta yksikkokentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
							double maara2 = saldovahennys_kpl*maara_per_ovi;
//							System.out.println(maara2);
							maarakentta.setDoubleValue(maara2);
							yksikkokentta.setStringValue(yksikko);
							Tietokantaolio saldovahennys_kopio = TietokantaKasittelyCustom.kopioi_olio(saldovahennys);
							saldovahennys_kopio.getDokumenttiin_kuulumattomat_kentat().put("maara", maarakentta);
							saldovahennys_kopio.getDokumenttiin_kuulumattomat_kentat().put("yksikko", yksikkokentta);
							suodatetut_saldovahennykset.add((Saldovahennys)saldovahennys_kopio);
							ovi.getSaldovahennykset_by_varastokoodi().put(koodi, suodatetut_saldovahennykset);
						}
					}
					
					/*String tuotenimi = varastoartikkeli.getDokumentin_kentat().get(
							"tuotenimi").getStringValue();
					String metsakatokoodi = varastoartikkeli.getDokumentin_kentat().get(
					"metsakatokoodi").getStringValue();
					
					
					String sisalto = maara + " " + yksikko + " " + tuotenimi
					+ " ( " + koodi + ")"+"(" + metsakatokoodi +")";
					
					
					ovi.getVarastoartikkelit().add(koodi + "|" + sisalto);*/
					
					String tuotenimi = varastoartikkeli.getDokumentin_kentat()
			        .get("tuotenimi").getStringValue();

					String metsakatokoodi = varastoartikkeli.getDokumentin_kentat()
			        .get("metsakatokoodi").getStringValue();

					// Perussisältö
					String sisalto = maara + " " + yksikko + " " + tuotenimi + " (" + koodi + ")";

					// Lisää metsäkätökoodi vain jos se löytyy ja ei ole tyhjä
					if (metsakatokoodi != null && !metsakatokoodi.trim().isEmpty()) {
						sisalto += " (" + metsakatokoodi + ")";
					}

					ovi.getVarastoartikkelit().add(koodi + "|" + sisalto);
					
				}
			}
		}
	}
	
	public static HashMap<String,HashMap<String,Double>> vahennettavat_koodit(
			HashMap<String,Tietokantaolio> varastoartikkelimap,
			List<Ovi2> kaikki_ovet,
			HashMap<String,List<Tietokantaolio>> saldovahennykset_by_oviid
	){
		HashMap<String,HashMap<String,Double>> vahennettavat_koodit = new HashMap<String,HashMap<String,Double>>();
		try{

			for (Tietokantaolio oviolio : kaikki_ovet) {
				Ovi2 ovi = (Ovi2) oviolio;
				List<String> varastokoodit = ovi
				.getDokumenttiin_kuulumattomat_kentat().get(
						"varastokoodi").getListValue();
				String oviid = ovi.getDokumentin_kentat().get("oviid").getStringValue();
//				String viivakoodi = ovi.getDokumentin_kentat().get("viivakoodi").getStringValue();
//				String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
				
				// Huomioidaan ovien kappalemäärä
				double ovikpl = ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
//				ovikpl = 1;s
//				if(maaratbyoviid != null){
//					ovikpl = 0;
//					Double maara = maaratbyoviid.get(oviid);
//					if(maara != null){
//						ovikpl = maara;
//					}
//				}
//				System.out.println("oviid: " + oviid + ", " + tilausnumero + ", " + viivakoodi + ": " + ovikpl);
//				System.out.println(varastokoodit);

				for (String varastokoodi : varastokoodit) {
					Tietokantaolio varastoartikkeli = varastoartikkelimap.get(varastokoodi);
					Date inventoitu_viimeksi = varastoartikkeli.getDokumentin_kentat().get("inventoitu_viimeksi").getDateValue();
					if(varastoartikkeli != null){
						if(saldovahennykset_by_oviid != null && inventoitu_viimeksi != null){
							ovikpl = 0;
							List<Tietokantaolio> saldovahennykset = saldovahennykset_by_oviid.get(oviid);
							if(saldovahennykset != null){
								for(Tietokantaolio saldovahennys: saldovahennykset){
									if(saldovahennys.getCreated().after(inventoitu_viimeksi)){
										ovikpl += saldovahennys.getDokumentin_kentat().get("maara").getDoubleValue();
									}
								}
							}
						}
						for (double i = 0; i < ovikpl; ++i) {
							HashMap<String,Double> vk = vahennettavat_koodit.get(oviid);
							if(vk == null){
								vk = new HashMap<String,Double>();
							}
							Double koodit = vk.get(varastokoodi);
							if (koodit == null) {
								koodit = 0.0;
							}
							koodit += 1;
							vk.put(varastokoodi, koodit);
							vahennettavat_koodit.put(oviid, vk);
						}
					}
				}

			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
//		for(String oviid: vahennettavat_koodit.keySet()){
//			System.out.println(oviid + ": " + vahennettavat_koodit.get(oviid).size());
//		}
		return vahennettavat_koodit;
	}

	public static HashMap<String, String> vastarautamap() {
		HashMap<String, String> vastarautamap = new HashMap<String, String>();
		vastarautamap.put("Rollock induktio-VR", "03001071");
		vastarautamap.put("Rollock VR", "03001072");
		vastarautamap.put("AssA 1489-11", "03001073");
		vastarautamap.put("Vastarauta VR/0068", "03001074");
		vastarautamap.put("Vastarauta VR/4691", "03001075");
		vastarautamap.put("Vastarauta VR/0090 kavennettu", "03001076");
		vastarautamap.put("VR/4691", "03001075");
		vastarautamap.put("Vastarauta VR/0094", "03001077");
		vastarautamap.put("4691", "03001075");
		vastarautamap.put("Vastarauta VR/0092-B CR", "03001078");
		vastarautamap.put("VR/4690", "03001079");
		vastarautamap.put("VR/0092", "03001080");
		vastarautamap.put("LP782", "03001081");
		return vastarautamap;
	}

//	private static HashMap<String, String> saranamap() {
//		// TODO Auto-generated method stub
//		return null;
//	}
//
//	private static HashMap<String, String> eristemap() {
//		HashMap<String, String> eristemap = new HashMap<String, String>();
//		eristemap.put("EPS-200 28mm", "02001011");
//		eristemap.put("Finnfoam 50mm", "02001049");
//		eristemap.put("PUR 52mm + gyproc", "02001050");
//		eristemap.put("Pellavalevy 2x25mm", "02001048");
//		eristemap.put("SPU uretaanieriste", "02001050");
//		eristemap.put("pieni|EPS 69,7mm", "02001010");
//		eristemap.put("iso|EPS-200 53,4mm", "02001007");
//		eristemap.put("iso|EPS 69,7mm", "02001009");
//		eristemap.put("pieni|EPS-200 53,4mm", "02001008");
//		eristemap.put("FF-Pir 53,4mm", "02001052");
//		//814x1932
//		eristemap.put("Hiili 69,4mm", "02001055");
//		return eristemap;
//	}

	public static HashMap<String, Valinta> hae_otsikot_laaja() {
		HashMap<String, Valinta> otsikot = new HashMap<String, Valinta>();
		try {
			View valinnat = hae_db().getView("(kaikkivalinnat)");
			ViewEntryCollection vec = valinnat.getAllEntries();
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextentry = null;

			while (ve != null) {
				if(ve.isDocument()){
					Document doc = ve.getDocument();
					String valintaid = ve.getColumnValues().get(0).toString();
					String nimi = ve.getColumnValues().get(1).toString();
					String lasirakenneid = ve.getColumnValues().get(2).toString();
					String lasirakenneid2 = ve.getColumnValues().get(3).toString();
					String lasirakenneid3 = ve.getColumnValues().get(4).toString();
					String lasirakenneid4 = ve.getColumnValues().get(5).toString();
					String varastokoodi = null;
					String varastokoodi2 = null;

					String tekstitl = "";
					if (ve.getColumnValues().size() > 6) {
						tekstitl = ve.getColumnValues().get(6).toString();
					}
					if (ve.getColumnValues().size() > 7) {
						varastokoodi = ve.getColumnValues().get(7).toString();
					}
					if (ve.getColumnValues().size() > 8) {
						varastokoodi2 = ve.getColumnValues().get(8).toString();
					}

					Valinta valinta = new Valinta(valintaid, nimi, lasirakenneid,
							lasirakenneid2, lasirakenneid3, lasirakenneid4);
					valinta.setViesti_tyolapuille(tekstitl);

					Vector<String> vk = doc.getItemValue("varastokoodi");
					vk = TietokantaKasittelyCustom.tarkista_multivaluefieldin_tietojen_haku(doc, vk, "varastokoodi");
					valinta.setVarastokoodi(vk);
					Vector<String> vk2 = doc.getItemValue("varastokoodi2");
					vk2 = TietokantaKasittelyCustom.tarkista_multivaluefieldin_tietojen_haku(doc, vk2, "varastokoodi2");
					valinta.setVarastokoodi2(vk2);
					valinta.setVk(varastokoodi);
					valinta.setVk2(varastokoodi2);
					otsikot.put(valintaid, valinta);
				}

				nextentry = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextentry;
			}
			vec.recycle();

			Basics.incinerate(vec, ve, nextentry, valinnat);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return otsikot;
	}


	public static Vector<String> tarkista_multivaluefieldin_tietojen_haku(
			Document doc, Vector<String> lista, String kenttanimi) {
		try {
			String stringValue = doc.getItemValueString(kenttanimi).trim();
			if (lista.size() == 0) {
				if (!"".equals(stringValue)) {
					lista.add(stringValue);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return lista;
	}

	public static Database hae_db() {
		Basics basics = new Basics();
		Session session = basics.getSession();
		Database db = basics.getDatabase();

		try {
			// log("haetaan db: " + db.getFilePath());
			if (db.getFilePath().contains("tuotannon_ohjaus")
					|| db.getFilePath().contains("liitehallinta_template")) {
				db = session.getDatabase("", "Edux/ovihallinta.nsf");
			}
			// log("haettu db: " + db);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return db;
	}

	// public static List<Tietokantaolio> hae_kaikki_kehatiedot(){
	// Vector<Tietokantaolio> tietokantaoliot = new Vector<Tietokantaolio>();
	// View view1 = db.getView("asiakkaankohteet");
	// return tietokantaoliot;
	// }

	public static List<Tietokantaolio> hae_kaikki_tilaukset2() {
		long start = System.nanoTime();
		// log("vali1: " + (double)(System.nanoTime()-start) / 1000000000.0);
		Vector<Tietokantaolio> tietokantaoliot = new Vector<Tietokantaolio>();
		Database db = hae_db();

		try {
			// View view1 = db.getView("asiakkaankohteet");
			View view1 = db.getView("tilaukset_liitehallintaan2");
			// view1.refresh();
			view1.setAutoUpdate(false);

			View view2 = db.getView("(asiakasvalinta)");
			// view2.refresh();
			view2.setAutoUpdate(false);
			ViewEntryCollection vec3 = view2.getAllEntries();
			ViewEntry ve2 = vec3.getFirstEntry();
			ViewEntry nextve2 = null;
			HashMap<String, String> asiakasmap = new HashMap<String, String>();
			// log("vali2: " + (double)(System.nanoTime()-start) /
			// 1000000000.0);
			while (ve2 != null) {
				if (ve2.isDocument()) {
					Document doc = ve2.getDocument();
					asiakasmap.put(doc.getItemValueString("asiakasid"), doc
							.getItemValueString("asiakas"));
					doc.recycle();
				}
				nextve2 = vec3.getNextEntry(ve2);
				ve2.recycle();
				ve2 = null;
				ve2 = nextve2;
			}

			// log("vali3: " + (double)(System.nanoTime()-start) /
			// 1000000000.0);
			// ViewEntryCollection vec1 =
			// view1.getAllEntriesByKey("Tilausvahvistus", true);
			// ViewEntryCollection vec2 =
			// view1.getAllEntriesByKey("Tuotannossa", true);
			ViewEntryCollection vec_all = view1.getAllEntries();
			// log("vali4: " + (double)(System.nanoTime()-start) /
			// 1000000000.0);
			// vec1.merge(vec2);

			// log("haku näkymästä: " + view1 + " - " + vec_all.getCount());
			// log("vali5a: " + (double)(System.nanoTime()-start) /
			// 1000000000.0);
			tietokantaoliot.addAll(tilausloop(vec_all, asiakasmap));

			// log("haku näkymästä: " + view1 + " - " + vec1.getCount());
			// log("vali5a: " + (double)(System.nanoTime()-start) /
			// 1000000000.0);
			// tietokantaoliot.addAll(tilausloop(vec1, asiakasmap));
			//			
			// log("haku näkymästä: " + view2 + " - " + vec2.getCount());
			// log("vali5b: " + (double)(System.nanoTime()-start) /
			// 1000000000.0);
			// tietokantaoliot.addAll(tilausloop(vec2, asiakasmap));

			// log("vali7: " + (double)(System.nanoTime()-start) /
			// 1000000000.0);
			// Basics.incinerate(vec1, vec2);
			Basics.incinerate(vec_all);
			Basics.incinerate(vec3, view1, view2, db);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return tietokantaoliot;
	}

	public static void vaihda_tilaussarjaid(List<Ovi2> valitut_ovet,
			String uusi_tilaussarjaid) {
		Basics basics = new Basics();
		Session session = basics.getSession();
		Database db = null;
		View view = null;
		DocumentCollection dc = null;
		Document doc = null;
		Document next_doc = null;
		try {
			if (basics.getDatabase().getFilePath().toLowerCase().contains(
					"template")) {
				return;
			}
			if (uusi_tilaussarjaid == null || "".equals(uusi_tilaussarjaid)
					|| "Ei valittu".equals(uusi_tilaussarjaid)) {
				return;
			}
			db = session.getDatabase("", "edux/tuotanto.nsf");
			view = db.getView("TyotbyOviID");
			for (Ovi2 ovi : valitut_ovet) {
				for (String lisays : Arrays.asList("", "karmi", "kynnys")) {
					String haku = ovi.getDokumentin_kentat().get("oviid")
							.getStringValue()
							+ lisays;
					dc = view.getAllDocumentsByKey(haku, true);
					doc = dc.getFirstDocument();
					while (doc != null) {
						doc.replaceItemValue("tilaussarjaid",
								uusi_tilaussarjaid);
						doc.save();
						next_doc = dc.getNextDocument(doc);
						doc.recycle();
						doc = next_doc;
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, next_doc, dc, view, db);
	}

	public static List<String> hae_oviidt_by_tilaussarjaid(String tilaussarjaid) {
		List<String> oviidt = new Vector<String>();
		Basics basics = new Basics();
		Session session = basics.getSession();
		Database db = null;
		View view = null;
		DocumentCollection dc = null;
		Document doc = null;
		Document next_doc = null;
		try {
			db = session.getDatabase("", "edux/tuotanto.nsf");
			view = db.getView("tyotbytilaussarjaid");
			dc = view.getAllDocumentsByKey(tilaussarjaid, true);
			doc = dc.getFirstDocument();
			while (doc != null) {
				String oviid = doc.getItemValueString("oviid");
				if (!oviidt.contains(oviid)) {
					oviidt.add(oviid);
				}
				next_doc = dc.getNextDocument(doc);
				doc.recycle();
				doc = next_doc;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, next_doc, dc, view, db);
		return oviidt;
	}

	public static List<Tietokantaolio> hae_tilaus_by_oviid(Set<String> oviidt) {
		long start = System.nanoTime();
		// log("vali1: " + (double)(System.nanoTime()-start) / 1000000000.0);
		Vector<Tietokantaolio> tietokantaoliot = new Vector<Tietokantaolio>();
		Database db = hae_db();
		List<String> tilausidt = new Vector<String>();
		try {
			// View view1 = db.getView("asiakkaankohteet");
			View view1 = db.getView("ovetbyOviID");
			View view2 = db.getView("tilauksetbyTilausID");
			view1.setAutoUpdate(false);
			view2.setAutoUpdate(false);

			View view3 = db.getView("(asiakasvalinta)");
			// view2.refresh();
			view2.setAutoUpdate(false);
			ViewEntryCollection vec3 = view3.getAllEntries();
			ViewEntry ve2 = vec3.getFirstEntry();
			ViewEntry nextve2 = null;
			HashMap<String, String> asiakasmap = new HashMap<String, String>();
			Document ovidoc = null;
			// log("vali2: " + (double)(System.nanoTime()-start) /
			// 1000000000.0);
			while (ve2 != null) {
				if (ve2.isDocument()) {
					Document doc = ve2.getDocument();
					asiakasmap.put(doc.getItemValueString("asiakasid"), doc
							.getItemValueString("asiakas"));
					doc.recycle();
				}
				nextve2 = vec3.getNextEntry(ve2);
				ve2.recycle();
				ve2 = null;
				ve2 = nextve2;
			}

			for (String oviid : oviidt) {
				ovidoc = view1.getDocumentByKey(oviid, true);
				{
					if (ovidoc != null) {
						String tilausid = ovidoc.getItemValueString("tilausid");
						if (!tilausidt.contains(tilausid)) {
							tilausidt.add(tilausid);
							ViewEntryCollection vec_all = view2
									.getAllEntriesByKey(tilausid, true);
							if (vec_all != null) {
								tietokantaoliot.addAll(tilausloop(vec_all,
										asiakasmap));
								Basics.incinerate(vec_all);
							}
						}
					}
				}
			}
			// view1.refresh();
			Basics.incinerate(ovidoc, view1, view2, view3, db);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return tietokantaoliot;
	}

	public static List<Tietokantaolio> hae_kaikki_tilaukset_bestglass() {

		long start = System.nanoTime();

		// log("vali1: " + (double)(System.nanoTime()-start) / 1000000000.0);

		Vector<Tietokantaolio> tietokantaoliot = new Vector<Tietokantaolio>();

		Database db = hae_db();

		try {

			// View view1 = db.getView("asiakkaankohteet");

			View view1 = db.getView("tilaukset_best");

			// view1.refresh();

			view1.setAutoUpdate(false);

			View view2 = db.getView("(asiakasvalinta)");

			// view2.refresh();

			view2.setAutoUpdate(false);

			ViewEntryCollection vec3 = view2.getAllEntries();

			ViewEntry ve2 = vec3.getFirstEntry();

			ViewEntry nextve2 = null;

			HashMap<String, String> asiakasmap = new HashMap<String, String>();

			// log("vali2: " + (double)(System.nanoTime()-start) /

			// 1000000000.0);

			while (ve2 != null) {

				if (ve2.isDocument()) {

					Document doc = ve2.getDocument();

					asiakasmap.put(doc.getItemValueString("asiakasid"), doc

					.getItemValueString("asiakas"));

					doc.recycle();

				}

				nextve2 = vec3.getNextEntry(ve2);

				ve2.recycle();

				ve2 = null;

				ve2 = nextve2;

			}

			// log("vali3: " + (double)(System.nanoTime()-start) /

			// 1000000000.0);

			// ViewEntryCollection vec1 =

			// view1.getAllEntriesByKey("Tilausvahvistus", true);

			// ViewEntryCollection vec2 =

			// view1.getAllEntriesByKey("Tuotannossa", true);

			ViewEntryCollection vec_all = view1.getAllEntries();

			// log("vali4: " + (double)(System.nanoTime()-start) /

			// 1000000000.0);

			// vec1.merge(vec2);

			// log("haku näkymästä: " + view1 + " - " + vec_all.getCount());

			// log("vali5a: " + (double)(System.nanoTime()-start) /

			// 1000000000.0);

			tietokantaoliot.addAll(tilausloop(vec_all, asiakasmap));

			// log("haku näkymästä: " + view1 + " - " + vec1.getCount());

			// log("vali5a: " + (double)(System.nanoTime()-start) /

			// 1000000000.0);

			// tietokantaoliot.addAll(tilausloop(vec1, asiakasmap));

			//                                  

			// log("haku näkymästä: " + view2 + " - " + vec2.getCount());

			// log("vali5b: " + (double)(System.nanoTime()-start) /

			// 1000000000.0);

			// tietokantaoliot.addAll(tilausloop(vec2, asiakasmap));

			// log("vali7: " + (double)(System.nanoTime()-start) /

			// 1000000000.0);

			// Basics.incinerate(vec1, vec2);

			Basics.incinerate(vec_all);

			Basics.incinerate(vec3, view1, view2, db);

		} catch (Exception e) {

			e.printStackTrace();

		}

		return tietokantaoliot;

	}
	
	public static HashMap<String,Integer> tuplaviivakooditarkistus(){
		HashMap<String, Integer> viivakoodimap = new HashMap<String, Integer>();
		HashMap<String, Integer> viivakoodimap2 = new HashMap<String, Integer>();
		Database pronet_db = null;
		ViewEntry ve2 = null;
		ViewEntry nextve2 = null;
		ViewEntryCollection vec3 = null;
		View view2 = null;
		try{
			pronet_db = new Basics().getSession().getDatabase("", "edux/ovihallinta.nsf");
			view2 = pronet_db.getView("(ovetbyViivakoodi)");
			// view2.refresh();
			view2.setAutoUpdate(false);
			vec3 = view2.getAllEntries();
			ve2 = vec3.getFirstEntry();
			nextve2 = null;
			// log("vali2: " + (double)(System.nanoTime()-start) /
			// 1000000000.0);
//			System.out.println("vec3 count: " + vec3.getCount());
			int limit = 10000;
			while (ve2 != null) {
				if (ve2.isDocument()) {
					Document doc = ve2.getDocument();
					String viivakoodi = doc.getItemValueString("viivakoodi");
					if(!"".equals(viivakoodi.trim())){
						Integer lkm = viivakoodimap.get(viivakoodi);
						if(lkm == null){
							lkm = 0;
						}
						lkm += 1;
						viivakoodimap.put(viivakoodi, lkm);
					}
					doc.recycle();
				}
				nextve2 = vec3.getNextEntry(ve2);
				ve2.recycle();
				ve2 = null;
				ve2 = nextve2;
				--limit;
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		for(String viivakoodi: viivakoodimap.keySet()){
			Integer lkm = viivakoodimap.get(viivakoodi);
			if(lkm > 1){
				viivakoodimap2.put(viivakoodi, lkm);
			}
		}
//		System.out.println(viivakoodimap2);
		Basics.incinerate(nextve2,ve2,vec3,view2,pronet_db);
		return viivakoodimap;
	}
	
	public static HashMap<String,String> asiakasmap(){
		HashMap<String, String> asiakasmap = new HashMap<String, String>();
		Database pronet_db = null;
		ViewEntry ve2 = null;
		ViewEntry nextve2 = null;
		ViewEntryCollection vec3 = null;
		View view2 = null;
		try{
			pronet_db = new Basics().getSession().getDatabase("", "edux/ovihallinta.nsf");
			view2 = pronet_db.getView("(asiakasvalinta)");
			// view2.refresh();
			view2.setAutoUpdate(false);
			vec3 = view2.getAllEntries();
			ve2 = vec3.getFirstEntry();
			nextve2 = null;
			// log("vali2: " + (double)(System.nanoTime()-start) /
			// 1000000000.0);
			while (ve2 != null) {
				if (ve2.isDocument()) {
					Document doc = ve2.getDocument();
					asiakasmap.put(doc.getItemValueString("asiakasid"), doc
							.getItemValueString("asiakas"));
					doc.recycle();
				}
				nextve2 = vec3.getNextEntry(ve2);
				ve2.recycle();
				ve2 = null;
				ve2 = nextve2;
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		Basics.incinerate(nextve2,ve2,vec3,view2,pronet_db);
		return asiakasmap;
	}

	public static List<Tietokantaolio> hae_kaikki_tilaukset() {
		long start = System.nanoTime();
		// log("vali1: " + (double)(System.nanoTime()-start) / 1000000000.0);
		Vector<Tietokantaolio> tietokantaoliot = new Vector<Tietokantaolio>();
		Database db = hae_db();

		try {
			// View view1 = db.getView("asiakkaankohteet");
			View view1 = db.getView("tilaukset_liitehallintaan");
//			View view1 = db.getView("drivekohteet2");
			// view1.refresh();
			view1.setAutoUpdate(false);

			View view2 = db.getView("(asiakasvalinta)");
			// view2.refresh();
			view2.setAutoUpdate(false);
			ViewEntryCollection vec3 = view2.getAllEntries();
			ViewEntry ve2 = vec3.getFirstEntry();
			ViewEntry nextve2 = null;
			HashMap<String, String> asiakasmap = new HashMap<String, String>();
			// log("vali2: " + (double)(System.nanoTime()-start) /
			// 1000000000.0);
			while (ve2 != null) {
				if (ve2.isDocument()) {
					Document doc = ve2.getDocument();
					asiakasmap.put(doc.getItemValueString("asiakasid"), doc
							.getItemValueString("asiakas"));
					doc.recycle();
				}
				nextve2 = vec3.getNextEntry(ve2);
				ve2.recycle();
				ve2 = null;
				ve2 = nextve2;
			}

			// log("vali3: " + (double)(System.nanoTime()-start) /
			// 1000000000.0);
			// ViewEntryCollection vec1 =
			// view1.getAllEntriesByKey("Tilausvahvistus", true);
			// ViewEntryCollection vec2 =
			// view1.getAllEntriesByKey("Tuotannossa", true);
			ViewEntryCollection vec_all = view1.getAllEntries();
			// log("vali4: " + (double)(System.nanoTime()-start) /
			// 1000000000.0);
			// vec1.merge(vec2);

			// log("haku näkymästä: " + view1 + " - " + vec_all.getCount());
			// log("vali5a: " + (double)(System.nanoTime()-start) /
			// 1000000000.0);
		//vanha 19.11.2026	tietokantaoliot.addAll(tilausloop(vec_all, asiakasmap));
			tietokantaoliot.addAll(tilausloop_vuosirajauksella(vec_all, asiakasmap));

			// log("haku näkymästä: " + view1 + " - " + vec1.getCount());
			// log("vali5a: " + (double)(System.nanoTime()-start) /
			// 1000000000.0);
			// tietokantaoliot.addAll(tilausloop(vec1, asiakasmap));
			//			
			// log("haku näkymästä: " + view2 + " - " + vec2.getCount());
			// log("vali5b: " + (double)(System.nanoTime()-start) /
			// 1000000000.0);
			// tietokantaoliot.addAll(tilausloop(vec2, asiakasmap));

			// log("vali7: " + (double)(System.nanoTime()-start) /
			// 1000000000.0);
			// Basics.incinerate(vec1, vec2);
			Basics.incinerate(vec_all);
			Basics.incinerate(vec3, view1, view2, db);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return tietokantaoliot;
	}

	private static List<Tietokantaolio> hae_kaikki_tilaukset_varastosiirto() {
		long start = System.nanoTime();
		// log("vali1: " + (double)(System.nanoTime()-start) / 1000000000.0);
		Vector<Tietokantaolio> tietokantaoliot = new Vector<Tietokantaolio>();
		Database db = hae_db();

		try {
			// View view1 = db.getView("asiakkaankohteet");
			View view1 = db.getView("drivekohteet2");
			// view1.refresh();
			view1.setAutoUpdate(false);

			View view2 = db.getView("(asiakasvalinta)");
			// view2.refresh();
			view2.setAutoUpdate(false);
			ViewEntryCollection vec3 = view2.getAllEntries();
			ViewEntry ve2 = vec3.getFirstEntry();
			ViewEntry nextve2 = null;
			HashMap<String, String> asiakasmap = new HashMap<String, String>();
			// log("vali2: " + (double)(System.nanoTime()-start) /
			// 1000000000.0);
			while (ve2 != null) {
				if (ve2.isDocument()) {
					Document doc = ve2.getDocument();
					asiakasmap.put(doc.getItemValueString("asiakasid"), doc
							.getItemValueString("asiakas"));
					doc.recycle();
				}
				nextve2 = vec3.getNextEntry(ve2);
				ve2.recycle();
				ve2 = null;
				ve2 = nextve2;
			}

			// log("vali3: " + (double)(System.nanoTime()-start) /
			// 1000000000.0);
			// ViewEntryCollection vec1 =
			// view1.getAllEntriesByKey("Tilausvahvistus", true);
			// ViewEntryCollection vec2 =
			// view1.getAllEntriesByKey("Tuotannossa", true);
			ViewEntryCollection vec_all = view1.getAllEntries();
			// log("vali4: " + (double)(System.nanoTime()-start) /
			// 1000000000.0);
			// vec1.merge(vec2);

			// log("haku näkymästä: " + view1 + " - " + vec_all.getCount());
			// log("vali5a: " + (double)(System.nanoTime()-start) /
			// 1000000000.0);
			tietokantaoliot.addAll(tilausloop(vec_all, asiakasmap, true));

			// log("haku näkymästä: " + view1 + " - " + vec1.getCount());
			// log("vali5a: " + (double)(System.nanoTime()-start) /
			// 1000000000.0);
			// tietokantaoliot.addAll(tilausloop(vec1, asiakasmap));
			//			
			// log("haku näkymästä: " + view2 + " - " + vec2.getCount());
			// log("vali5b: " + (double)(System.nanoTime()-start) /
			// 1000000000.0);
			// tietokantaoliot.addAll(tilausloop(vec2, asiakasmap));

			// log("vali7: " + (double)(System.nanoTime()-start) /
			// 1000000000.0);
			// Basics.incinerate(vec1, vec2);
			Basics.incinerate(vec_all);
			Basics.incinerate(vec3, view1, view2, db);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return tietokantaoliot;
	}

	private static List<Tietokantaolio> tilausloop(ViewEntryCollection vec1,
			HashMap<String, String> asiakasmap) {
		return TietokantaKasittelyCustom.tilausloop(vec1, asiakasmap, false);
	}
	
	//Kuten tilausloop, mutta ohittaa tilaukset joiden toimitusvuosi on
	//menneisyydessä. Tilaus jolta vuotta ei voi tulkita pidetään mukana
	//varmuuden vuoksi. Vuositarkistus tehdään ennen raskasta
	//oliokäsittelyä, joten vanhat tilaukset ohitetaan kevyesti.
	//
	//Käyttö: hae_kaikki_tilaukset()-metodissa korvataan rivi
	//    tietokantaoliot.addAll(tilausloop(vec_all, asiakasmap));
	//rivillä
	//    tietokantaoliot.addAll(tilausloop_vuosirajauksella(vec_all, asiakasmap));
	private static List<Tietokantaolio> tilausloop_vuosirajauksella(
			ViewEntryCollection vec1, HashMap<String, String> asiakasmap) {
		List<Tietokantaolio> tietokantaoliot = new Vector<Tietokantaolio>();
		int kuluva_vuosi = Calendar.getInstance().get(Calendar.YEAR);
		int ohitettu = 0;
		try {
			ViewEntry ve = vec1.getFirstEntry();
			ViewEntry nextve = null;
			while (ve != null) {
				if (ve.isDocument()) {
					Document doc = ve.getDocument();

					//vuositarkistus ennen raskasta käsittelyä
					boolean mukaan = true;
					try {
						String vuosi_str = doc.getItemValueString("toimitusvuosi");
						if (vuosi_str != null && !"".equals(vuosi_str.trim())) {
							int vuosi = Integer.parseInt(vuosi_str.trim());
							if (vuosi < kuluva_vuosi || vuosi > kuluva_vuosi + 1) {
								mukaan = false;
							}
						}
					} catch (Exception e) {
						//vuotta ei voitu tulkita — pidetään mukana
					}

					if (mukaan) {
						String asiakasid = doc.getItemValueString("asiakasid");
						String yhteyshenkilo = doc.getItemValueString("yhteyshenkilo");

						Tietokantaolio tietokantaolio = Tietokantaoliovalinta
								.tietokantaoliovalinta_pronet(TIETOKANTALUOKKA.TILAUS);
						TietokantaKasittely.tayta_dokumentin_tiedot(doc, tietokantaolio);
						String jmasiakas = asiakasmap.get(asiakasid);
						if (jmasiakas != null) {
							if (jmasiakas.toLowerCase().contains("edux")) {
								jmasiakas = yhteyshenkilo;
							}
						}
						tietokantaolio.getDokumentin_kentat().put(
								"jmasiakkaan_nimi",
								new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING));
						tietokantaolio.getDokumentin_kentat().get(
								"jmasiakkaan_nimi").setStringValue(jmasiakas);
						tietokantaoliot.add(tietokantaolio);
					}
					else {
						++ohitettu;
					}
					doc.recycle();
				}
				nextve = vec1.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		System.out.println("tilausloop_vuosirajauksella: mukana "
				+ tietokantaoliot.size() + ", ohitettu " + ohitettu
				+ " (vuodet " + kuluva_vuosi + "-" + (kuluva_vuosi + 1) + ")");
		return tietokantaoliot;
	}

	public static Tietokantaolio tayta_asiakastiedot(Tietokantaolio tilaus,
			HashMap<String, String> asiakasmap) {
		List<Tietokantaolio> tietokantaoliot = new Vector<Tietokantaolio>();
		try {
			String asiakasid = tilaus.getDokumentin_kentat().get("asiakasid").getStringValue();
			String yhteyshenkilo = tilaus.getDokumentin_kentat().get("yhteyshenkilo").getStringValue();
			String jmasiakas = asiakasmap.get(asiakasid);
			if (jmasiakas != null) {
				if (jmasiakas.toLowerCase().contains("edux")) {
					jmasiakas = yhteyshenkilo;
				}
			}
			tilaus.getDokumentin_kentat().put(
					"jmasiakkaan_nimi",
					new Dokumentin_kentta(
							DOKUMENTIN_KENTTATYYPPI.STRING));
			tilaus.getDokumentin_kentat().get(
					"jmasiakkaan_nimi").setStringValue(jmasiakas);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return tilaus;
	}

	private static List<Tietokantaolio> tilausloop(ViewEntryCollection vec1,
			HashMap<String, String> asiakasmap, boolean tyhjenna_varastosiirto) {
		List<Tietokantaolio> tietokantaoliot = new Vector<Tietokantaolio>();
		try {
			long start = System.nanoTime();
			ViewEntry ve = vec1.getFirstEntry();
			ViewEntry nextve = null;
			boolean printloop = false;
			log("vali6: " + (double) (System.nanoTime() - start) / 1000000000.0);
			while (ve != null) {
				if (printloop) {
					log("loop0: " + (double) (System.nanoTime() - start)
							/ 1000000000.0);
				}
				if (ve.isDocument()) {
					if (printloop) {
						log("loop1: " + (double) (System.nanoTime() - start)
								/ 1000000000.0);
					}
					Document doc = ve.getDocument();
					if (printloop) {
						log("loop2: " + (double) (System.nanoTime() - start)
								/ 1000000000.0);
					}
					String asiakasid = doc.getItemValueString("asiakasid");
					String yhteyshenkilo = doc
							.getItemValueString("yhteyshenkilo");

					Tietokantaolio tietokantaolio = Tietokantaoliovalinta
							.tietokantaoliovalinta_pronet(TIETOKANTALUOKKA.TILAUS);
					if (printloop) {
						log("loop3: " + (double) (System.nanoTime() - start)
								/ 1000000000.0);
					}
					TietokantaKasittely.tayta_dokumentin_tiedot(doc,
							tietokantaolio);
					if (printloop) {
						log("loop4: " + (double) (System.nanoTime() - start)
								/ 1000000000.0);
					}
					String jmasiakas = asiakasmap.get(asiakasid);
					if (jmasiakas != null) {
						if (jmasiakas.toLowerCase().contains("edux")) {
							jmasiakas = yhteyshenkilo;
						}
					}
					tietokantaolio.getDokumentin_kentat().put(
							"jmasiakkaan_nimi",
							new Dokumentin_kentta(
									DOKUMENTIN_KENTTATYYPPI.STRING));
					tietokantaolio.getDokumentin_kentat().get(
							"jmasiakkaan_nimi").setStringValue(jmasiakas);
					tietokantaoliot.add(tietokantaolio);
					if (printloop) {
						log("loop5: " + (double) (System.nanoTime() - start)
								/ 1000000000.0);
					}
					if (tyhjenna_varastosiirto) {
						doc.replaceItemValue("varastosiirto", "");
						// doc.save();
					}
					doc.recycle();
				}
				if (printloop) {
					log("loop6: " + (double) (System.nanoTime() - start)
							/ 1000000000.0);
				}
				nextve = vec1.getNextEntry(ve);
				if (printloop) {
					log("loop7: " + (double) (System.nanoTime() - start)
							/ 1000000000.0);
				}
				ve.recycle();
				if (printloop) {
					log("loop8: " + (double) (System.nanoTime() - start)
							/ 1000000000.0);
				}
				ve = null;
				ve = nextve;
				printloop = false;
				if (printloop) {
					log("loop9: " + (double) (System.nanoTime() - start)
							/ 1000000000.0);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return tietokantaoliot;
	}

	public static List<String> hae_tilaussarjalista() {
		List<String> valintalista = new Vector<String>();
		List<Tietokantaolio> tilaussarjat = TietokantaKasittely
				.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA,
						"TilaussarjatByTilaussarjaID",
						TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);

		for (Tietokantaolio tilaussarja : tilaussarjat) {
			String nimi = tilaussarja.getDokumentin_kentat().get("nimi")
					.getStringValue().toLowerCase();
			if ("".equals(nimi.trim())) {
				nimi = "nimi puuttuu";
			}
			valintalista.add(nimi + "|" + tilaussarja.getFormID());
		}
		Collections.sort(valintalista);
		return valintalista;
	}
	
	public static String hae_oven_tilaussarja(String viivakoodi){
		Database db2 = null;
		View view2 = null;
		Document ovidoc = null;
		Basics basics = new Basics();
		try {
			if(viivakoodi != null){
				if(!"".equals(viivakoodi.trim())){
					db2 = basics.getSession().getDatabase("", "edux/ovihallinta.nsf");
					view2 = db2.getView("(ovetbyviivakoodi)");
//					System.out.println("view2: " + view2);
					ovidoc = view2.getDocumentByKey(viivakoodi,true);
					if(ovidoc != null){
						return ovidoc.getItemValueString("tilaussarjaid");
					}
				}
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(ovidoc,view2,db2);
		return null;
	}
	
	public static List<String> hae_tilaussarjaa_tilausnumerolla(String tilausnumero){
		List<String> sarjat = new Vector<String>();
		Database db = null;
		Database db2 = null;
		View view = null;
		View view2 = null;
		DocumentCollection dc = null;
		Document tilausdoc = null;
		Document ovidoc = null;
		Document ovidoc_next = null;
		Basics basics = new Basics();
		HashMap<String,String> tilaussarjat = new HashMap<String,String>();
		
		try {
			db = basics.getDatabase();
			db2 = basics.getSession().getDatabase("", "edux/ovihallinta.nsf");
			view = db2.getView("(tilausByTilausnumero)");
			view2 = db2.getView("(ovetbyTilausID)");
			tilausdoc = view.getDocumentByKey(tilausnumero,true);
			String tilausid = tilausdoc.getItemValueString("tilausid");
			dc = view2.getAllDocumentsByKey(tilausid,true);
			ovidoc = dc.getFirstDocument();
			while(ovidoc != null){
				String tilaussarjaid = ovidoc.getItemValueString("tilaussarjaid");
				tilaussarjat.put(tilaussarjaid, tilaussarjaid);
				ovidoc_next = dc.getNextDocument(ovidoc);
				ovidoc.recycle();
				ovidoc = ovidoc_next;
			}
			tilausdoc = view.getDocumentByKey(tilausnumero,true);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		sarjat.addAll(tilaussarjat.keySet());
		
		Basics.incinerate(ovidoc,ovidoc_next,tilausdoc,dc,view,view2,db,db2);
		return sarjat;
	}

	public static List<String> hae_tilaussarjalista_uusi() {
		List<String> valintalista = new Vector<String>();
		List<Tietokantaolio> tilaussarjat = TietokantaKasittely
				.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA,
						"TilaussarjatByTilaussarjaID",
						TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);

//		Calendar puoli_vuotta_sitten = Calendar.getInstance();
//		puoli_vuotta_sitten.add(Calendar.MONTH, -3);
		for (Tietokantaolio tilaussarja : tilaussarjat) {
			
			String lukittu_tuotantoviikko = tilaussarja.getDokumentin_kentat().get("lukittu_tuotantoviikko").getStringValue();
			String lukittu_tuotantovuosi = tilaussarja.getDokumentin_kentat().get("lukittu_tuotantovuosi").getStringValue();
			boolean ajankohtainen = false;

			Calendar takaraja2 = Calendar.getInstance();
			takaraja2.add(Calendar.MONTH, -1);
			
			//templatepuolella näytetään vanhempiakin tilaussarjoja
			try {
				if(new Basics().getDatabase().getFileName().toLowerCase().contains("template")){
					takaraja2.add(Calendar.MONTH, -2);
				}
			} catch (NotesException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
			Calendar created = Calendar.getInstance();
			created.setTime(tilaussarja.getCreated());
			if(created.after(takaraja2)){
				ajankohtainen = true;
			}
			
			String tyhjennetty = tilaussarja.getDokumentin_kentat().get("tyhjennetty").getStringValue();
			if(!"".equals(lukittu_tuotantovuosi) && !"".equals(lukittu_tuotantoviikko)){
				try{
					String nimi = tilaussarja.getDokumentin_kentat().get("nimi").getStringValue();
					Calendar cal = Calendar.getInstance();
					Calendar takaraja = Calendar.getInstance();
					takaraja.add(Calendar.MONTH, -1);
					Integer lukittu_tuotantovuosi_int = Integer.parseInt(lukittu_tuotantovuosi);
					Integer lukittu_tuotantoviikko_int = Integer.parseInt(lukittu_tuotantoviikko);
					cal.set(Calendar.YEAR, lukittu_tuotantovuosi_int);
					cal.set(Calendar.WEEK_OF_YEAR, lukittu_tuotantoviikko_int);
					
					//					if(nimi.toLowerCase().contains("hdf 26 sarja 4")){
//						System.out.println("tyhjennetty: "  +tyhjennetty);
//					}
					if(cal.after(takaraja)){
						ajankohtainen = true;
					}
//					if(nimi.toLowerCase().contains("hdf 26 sarja 4")){
//						System.out.println("ajankohtainen: "  +ajankohtainen);
//					}
//					if("hdf 9 sarja 1".equals(nimi.toLowerCase().trim())){
//						System.out.println("ajankohtainen: " + ajankohtainen);
//					}
				}
				catch(Exception e){
					e.printStackTrace();
				}
			}
			if(ajankohtainen){
				String nimi = tilaussarja.getDokumentin_kentat().get("nimi")
				.getStringValue().toLowerCase();
				if ("".equals(nimi.trim())) {
					nimi = "nimi puuttuu";
				}
				if(!"Kyllä".equals(tyhjennetty)){
					valintalista.add(nimi + "|" + tilaussarja.getFormID());
				}
//				if("hdf 9 sarja 1".equals(nimi.toLowerCase().trim())){
//					System.out.println("ajankohtainen2: " + ajankohtainen);
//				}
			}
		}
		Collections.sort(valintalista);
		return valintalista;
	}

	public static List<String> hae_tilaussarjalista_numeroilla(
			List<Tietokantaolio> ovet, List<Tietokantaolio> tilaussarjat) {
		boolean tuotantosovellus = false;
		try {
			if(!new Basics().getDatabase().getFileName().contains("template")){
				tuotantosovellus = true;
			}
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		HashMap<String, Double> tilaussarjakootByTilaussarjaid = new HashMap<String, Double>();
		List<String> valintalista = new Vector<String>();
		if(tilaussarjat == null){
			tilaussarjat = TietokantaKasittely
			.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA,
					"TilaussarjatByTilaussarjaID",
					TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		}

		for (Tietokantaolio ovi : ovet) {
			double ovien_lkm = ovi.getDokumentin_kentat().get("kpl")
					.getDoubleValue();
			String tilaussarjaid = ovi.getDokumentin_kentat().get(
					"tilaussarjaid").getStringValue();
			Double vanha_lkm = tilaussarjakootByTilaussarjaid
					.get(tilaussarjaid);
			if (vanha_lkm == null) {
				vanha_lkm = 0.0;
			}
			tilaussarjakootByTilaussarjaid.put(tilaussarjaid, vanha_lkm
					+ ovien_lkm);
		}
		for (Tietokantaolio tilaussarja : tilaussarjat) {
			String nimi = tilaussarja.getDokumentin_kentat().get("nimi")
					.getStringValue().toLowerCase();
			Double koko_doublena = tilaussarjakootByTilaussarjaid
					.get(tilaussarja.getFormID());
			if (koko_doublena == null) {
				koko_doublena = 0.0;
			}
			double koko = koko_doublena;
			if ("".equals(nimi.trim())) {
				nimi = "nimi puuttuu";
			}
			if (koko_doublena > 0) {
				String tila = "";
				if ("Kyllä".equals(tilaussarja.getDokumentin_kentat().get(
						"tavarat_tilattu").getStringValue())) {
					tila = " TAVARAT TILATTU";
				}
				valintalista.add(nimi + " (" + (int) koko + ")" + tila + "|"
						+ tilaussarja.getFormID());
			}
			//Merkataan tyhjät sarjat tyhjennetyiksi niin ne voidaan jättää näyttämättä työlappusivulla
			//Merkataan tyhjät sarjat tyhjennetyiksi niin ne voidaan jättää näyttämättä työlappusivulla.
			//Vain tuoreet sarjat (alle 3 kk) ja vain jos arvo oikeasti muuttuu.
			else if(tuotantosovellus){
				try{
					Calendar tyhjennysraja = Calendar.getInstance();
					tyhjennysraja.add(Calendar.MONTH, -3);
					Calendar sarja_luotu = Calendar.getInstance();
					sarja_luotu.setTime(tilaussarja.getCreated());
					String tyhjennetty_nyt = tilaussarja.getDokumentin_kentat().get("tyhjennetty").getStringValue();
					if(sarja_luotu.after(tyhjennysraja) && !"Kyllä".equals(tyhjennetty_nyt)){
						tilaussarja.getDokumentin_kentat().get("tyhjennetty").setStringValue("Kyllä");
						tilaussarja.tallenna_kaikki_tiedot();
					}
				}
				catch(Exception e){
					e.printStackTrace();
				}
			}
		}
		Collections.sort(valintalista);
		return valintalista;
	}

	public static List<Tietokantaolio> hae_tilaussarjat_numeroilla(
			List<Tietokantaolio> ovet) {
		HashMap<String, Double> tilaussarjakootByTilaussarjaid = new HashMap<String, Double>();
		List<Tietokantaolio> valintalista = new Vector<Tietokantaolio>();
		List<Tietokantaolio> tilaussarjat = TietokantaKasittely
				.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA,
						"TilaussarjatByTilaussarjaID",
						TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);

		for (Tietokantaolio ovi : ovet) {
			double ovien_lkm = ovi.getDokumentin_kentat().get("kpl")
					.getDoubleValue();
			String tilaussarjaid = ovi.getDokumentin_kentat().get(
					"tilaussarjaid").getStringValue();
			Double vanha_lkm = tilaussarjakootByTilaussarjaid
					.get(tilaussarjaid);
			if (vanha_lkm == null) {
				vanha_lkm = 0.0;
			}
			tilaussarjakootByTilaussarjaid.put(tilaussarjaid, vanha_lkm
					+ ovien_lkm);
		}
		for (Tietokantaolio tilaussarja : tilaussarjat) {
			String nimi = tilaussarja.getDokumentin_kentat().get("nimi")
					.getStringValue().toLowerCase();
			Double koko_doublena = tilaussarjakootByTilaussarjaid
					.get(tilaussarja.getFormID());
			if (koko_doublena == null) {
				koko_doublena = 0.0;
			}
			double koko = koko_doublena;
			if ("".equals(nimi.trim())) {
				nimi = "nimi puuttuu";
			}
			if (koko_doublena > 0) {
				valintalista.add(tilaussarja);
			}
		}
		return valintalista;
	}

	public static List<String> hae_tilaussarjalista_numeroilla_pitka(
			List<Tietokantaolio> ovet) {
		HashMap<String, Double> tilaussarjakootByTilaussarjaid = new HashMap<String, Double>();
		List<String> valintalista = new Vector<String>();
		List<Tietokantaolio> tilaussarjat = TietokantaKasittely
				.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA,
						"TilaussarjatByTilaussarjaID",
						TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);

		for (Tietokantaolio ovi : ovet) {
			double ovien_lkm = ovi.getDokumentin_kentat().get("kpl")
					.getDoubleValue();
			String tilaussarjaid = ovi.getDokumentin_kentat().get(
					"tilaussarjaid").getStringValue();
			Double vanha_lkm = tilaussarjakootByTilaussarjaid
					.get(tilaussarjaid);
			if (vanha_lkm == null) {
				vanha_lkm = 0.0;
			}
			tilaussarjakootByTilaussarjaid.put(tilaussarjaid, vanha_lkm
					+ ovien_lkm);
		}
		for (Tietokantaolio tilaussarja : tilaussarjat) {
			String nimi = tilaussarja.getDokumentin_kentat().get("nimi")
					.getStringValue();
			Double koko_doublena = tilaussarjakootByTilaussarjaid
					.get(tilaussarja.getFormID());
			if (koko_doublena == null) {
				koko_doublena = 0.0;
			}
			double koko = koko_doublena;
			if ("".equals(nimi.trim())) {
				nimi = "Nimi puuttuu";
			}
			// valintalista.add(nimi + "|" + tilaussarja.getFormID());
			valintalista.add(nimi + " (" + (int) koko + ")|"
					+ tilaussarja.getFormID());
		}
		Collections.sort(valintalista);
		return valintalista;
	}

	public static List<String> hae_ovivarilista_ulko(List<Tietokantaolio> ovet) {
		List<String> varivaihtoehdot = new Vector<String>();
		for (Tietokantaolio ovi : ovet) {
			// try{
			String vari_ulko_koodi = ovi.getDokumentin_kentat().get("vari")
					.getStringValue().trim();
			String vari_ulko_selkokieli = ovi
					.getDokumenttiin_kuulumattomat_kentat().get("vari")
					.getStringValue().trim();
			if (vari_ulko_selkokieli != null) {
				String valinta = vari_ulko_selkokieli + "|" + vari_ulko_koodi;
				if (!varivaihtoehdot.contains(valinta)) {
					varivaihtoehdot.add(valinta);
				}
			}
		}
		return varivaihtoehdot;
	}

	public static void log(String msg) {
		// System.out.println(Tietokantaolio.class.getName() + ": " + msg);
	}

	public static boolean hoylan_tyolistatarkistus() {
		boolean lista_paivitettava = false;
		Database db = null;
		Document doc = null;
		Document next_doc = null;
		Basics basics = new Basics();
		View view = null;
		DocumentCollection dc = null;
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		try {
			Calendar cal = Calendar.getInstance();
			Calendar eilen = Calendar.getInstance();
			eilen.add(Calendar.DATE, -1);
			String viikkojavuosi = Integer.toString(cal
					.get(Calendar.WEEK_OF_YEAR))
					+ Integer.toString(cal.get(Calendar.YEAR));
			if (basics.getDatabase().getFilePath().contains("template")) {
				db = basics.getSession().getDatabase("",
						"tuotannon_template.nsf");
			} else {
				db = basics.getSession().getDatabase("", "edux/tuotanto.nsf");
			}
			view = db.getView("hoylantyolista");
			doc = view.getDocumentByKey(viikkojavuosi);
			if (doc != null) {
				Date created = doc.getInitiallyModified().toJavaDate();
				Calendar created_cal = Calendar.getInstance();
				created_cal.setTime(created);
				if (created_cal.before(eilen)) {
					lista_paivitettava = true;
				}
			} else {
				lista_paivitettava = true;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, next_doc, dc, view, db);
		return lista_paivitettava;
	}

	public static void kuittaa_tavaratilaus_sarjalle(String tilaussarjaid) {
		Database db = null;
		View view = null;
		Document doc = null;
		try {
			db = new Basics().getSession().getDatabase("",
					"tuotannon_ohjaus.nsf");
			view = db.getView("TilaussarjatByTilaussarjaID");
			// System.out.println("tilaussarjaid: " + tilaussarjaid);
			if (!"".equals(tilaussarjaid)) {
				doc = view.getDocumentByKey(tilaussarjaid, true);
				// System.out.println("doc: " + doc);
				if (doc != null) {
					String tavarat_tilattu = doc
							.getItemValueString("tavarat_tilattu");
					if ("Kyllä".equals(tavarat_tilattu)) {
						doc.replaceItemValue("tavarat_tilattu", "");
					} else {
						doc.replaceItemValue("tavarat_tilattu", "Kyllä");
					}
					doc.save();
				}
				// Tietokantaolio sarja = TietokantaKasittely
				// .hae_olio_nakymasta_hakusanalla(tilaussarjaid,
				// TIETOKANTALUOKKA.TILAUSSARJA,
				// "TilaussarjatByTilaussarjaID",
				// TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				// System.out.println("sarja: " + sarja);
				// if(sarja != null){
				// if("Kyllä".equals(sarja.getDokumentin_kentat().get("tavarat_tilattu").getStringValue())){
				// sarja.getDokumentin_kentat().get("tavarat_tilattu").setStringValue("");
				// }
				// else{
				// sarja.getDokumentin_kentat().get("tavarat_tilattu").setStringValue("Kyllä");
				// }
				// sarja.tallenna_kaikki_tiedot();
				// }
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, view, db);
	}

	public static HashMap<String, HashMap<String, Calendar>> hae_tilaussarjalista_bestglass() {
		Database db = null;
		View view = null;
		View view2 = null;
		View view3 = null;
		Document doc = null;
		DocumentCollection dc = null;
		ViewEntryCollection vec = null;
		ViewEntry ve = null;
		ViewEntry next_ve = null;
		ViewEntryCollection vec2 = null;
		ViewEntry ve2 = null;
		ViewEntry next_ve2 = null;
		HashMap<String, HashMap<String, Calendar>> map = new HashMap<String, HashMap<String, Calendar>>();
		HashMap<String, Calendar> lista = new HashMap<String, Calendar>();
		HashMap<String, Calendar> lista2 = new HashMap<String, Calendar>();
		map.put("toimittamattomat", lista);
		map.put("toimitetut", lista2);
		try {
			db = new Basics().getDatabase();
			view = db.getView("lasitilauksetbestglass");
			view2 = db.getView("lasitilauksetbestglass2");
			view3 = db.getView("lasitilauksetbestglass3");
			view3.setAutoUpdate(false);
			view.refresh();
			view.setAutoUpdate(false);
			vec = view.getAllEntries();
			// System.out.println("vec: " + vec.getCount());
			ve = vec.getFirstEntry();
			next_ve = null;
			List<String> hyvaksytyt = new Vector<String>();
			while (ve != null) {
				doc = ve.getDocument();
				Calendar kuitattu_cal = KenttatoCalendar(doc, "kuitattupvm");
				String tilaussarjaid = doc.getItemValueString("tilaussarjaid");
				// System.out.println("kuitattu_cal: " + kuitattu_cal);
				if (kuitattu_cal == null) {
					dc = view3.getAllDocumentsByKey(tilaussarjaid, true);
					if (dc.getCount() < 1
							&& !hyvaksytyt.contains(tilaussarjaid)) {
						doc.replaceItemValue("hyvaksytty", "Kyllä");
						doc.save();
						hyvaksytyt.add(tilaussarjaid);
					} else {
						doc.replaceItemValue("form", "poisto");
						doc.save();
					}
				}
				next_ve = vec.getNextEntry(ve);
				ve.recycle();
				ve = next_ve;
			}

			view2.refresh();
			view2.setAutoUpdate(false);
			vec2 = view2.getAllEntries();
			ve2 = vec2.getFirstEntry();
			next_ve2 = null;
			while (ve2 != null) {
				doc = ve2.getDocument();
				String tilaussarjaid = doc.getItemValueString("tilaussarjaid");
				Calendar kuitattu_cal = KenttatoCalendar(doc, "kuitattupvm");
				if (kuitattu_cal == null) {
					lista.put(tilaussarjaid, Calendar.getInstance());
				} else {
					lista2.put(tilaussarjaid, kuitattu_cal);
				}
				next_ve2 = vec2.getNextEntry(ve2);
				ve2.recycle();
				ve2 = next_ve2;
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, dc, vec, ve, next_ve, vec2, ve2, next_ve2, view,
				view2, view3, db);
		return map;
	}

	// apufunktio, jolla haetaan dokumentin kentästä date-arvo
	private static Calendar KenttatoCalendar(Document doc, String kentta) {
		Calendar retcal = null;
		try {
			if (doc.hasItem(kentta)) {
				if (doc.getFirstItem(kentta).getDateTimeValue() != null) {
					retcal = Calendar.getInstance(Locale.GERMAN);
					retcal.setTime(doc.getFirstItem(kentta).getDateTimeValue()
							.toJavaDate());
				}
			}
		} catch (NotesException e) {
			e.printStackTrace();
		}
		return retcal;
	}

	public static void kuittaa_bestglass_toimitus(String tilaussarjaid) {
		Database db = null;
		View view = null;
		Document doc = null;
		try {
			Basics basics = new Basics();
			Session session = basics.getSession();
			db = basics.getDatabase();
			view = db.getView("lasitilauksetbestglass2");
			doc = view.getDocumentByKey(tilaussarjaid, true);
			// System.out.println("tilaussarjaid: " + tilaussarjaid);
			// System.out.println("doc: " + doc);
			if (doc != null) {
				if (KenttatoCalendar(doc, "kuitattupvm") == null) {
					doc.replaceItemValue("kuitattupvm", session
							.createDateTime(Calendar.getInstance().getTime()));
				} else {
					doc.replaceItemValue("kuitattupvm", null);
				}
				doc.save();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, view, db);
	}
}
