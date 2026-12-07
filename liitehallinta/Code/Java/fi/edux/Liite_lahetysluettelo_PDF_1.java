package fi.edux;

import java.io.IOException;
import java.net.URL;
import java.net.URLDecoder;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;

import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletResponse;

import testipackage.Lava;
import testipackage.Ovi2;
import testipackage.Oviluonti;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.NotesException;
import lotus.domino.Session;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;

import com.ibm.xsp.designer.context.XSPContext;
import com.lowagie.text.Cell;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfTemplate;
import com.lowagie.text.pdf.PdfWriter;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.TietokantaluokatPronet;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.edux.Asetushallinta;
import fi.edux.FooterTable;
import fi.edux.Liite_kokoonpanoluettelo_PDF;
import fi.edux.Liite_lasitilaus_EXCEL;
import fi.sentatel.notesorm.Basics;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.Interface_ENUMS;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;
import fi.sentatel.notesorm.Tietokantaolio.DOKUMENTIN_KENTTATYYPPI;

public class Liite_lahetysluettelo_PDF_1 {

	public static String haeOtsikko(HashMap<String, String> otsikot,
			String valintaid) {
		String otsikko = "";
		if (otsikot.containsKey(valintaid)) {
			otsikko = otsikot.get(valintaid);
		}

		return otsikko;
	}

	public static HashMap<String, String> hae_otsikot(Database db, View valinnat) {
		HashMap<String, String> otsikot = new HashMap<String, String>();
		try {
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

			Basics.incinerate(vec, ve, nextentry);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return otsikot;
	}

	public static List<String> splitQuery(String urlstring) {
		List<String> values = new Vector<String>();
		Map<String, String> query_pairs = new LinkedHashMap<String, String>();
		try {
			URL url = new URL(urlstring);
			String query = url.getQuery();
			String[] pairs = query.split("&");
			for (String pair : pairs) {
				int idx = pair.indexOf("=");
				query_pairs.put(URLDecoder.decode(pair.substring(0, idx),
						"UTF-8"), URLDecoder.decode(pair.substring(idx + 1),
						"UTF-8"));
			}
			for (String key : query_pairs.keySet()) {
				if (key.contains("lava")) {
					values.add(query_pairs.get(key));
				}
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return values;
	}

	public static List<Lava> hae_pakkaustiedot(String tilausnumero,
			Map<String, Ovi2> ovet, List<String> valitut_lavat) {
		


		List<String> lavaidt = new Vector<String>();
		View view5 = null;
		
		List<Lava> lavatiedot = new Vector<Lava>();
		Basics basics = new Basics();
		Session session = basics.getSession();
		Database db = null;
		View view1 = null;
		View view2 = null;
		View view3 = null;
		DocumentCollection lavalinkit_coll = null;
		Document lavalinkkidoc = null;
		Document lavalinkkidoc_next = null;
		DocumentCollection coll2 = null;
		
		DocumentCollection lavat_dc = null;
		Document lava_doc = null;
		Document lava_doc_next = null;
		try {
			if (basics.getDatabase().getFilePath().toLowerCase().contains(
					"testi")) {
				db = session.getDatabase("", "tuotannon_template.nsf");
			} else {
				db = session.getDatabase("", "edux/tuotanto.nsf");
			}
			view1 = db.getView("lavatbylavaid");
			view2 = db.getView("lavasijoitusbylavaid");
			view3 = db.getView("lavalinkit");

			view5 = db.getView("lavatbytilausnumero");
			view5.setAutoUpdate(false);


			lavat_dc = view5.getAllDocumentsByKey(tilausnumero,true);
			lava_doc = lavat_dc.getFirstDocument();
			while(lava_doc != null){
				String lavaid = lava_doc.getItemValueString("id");
				lavaidt.add(lavaid);
				lava_doc_next = lavat_dc.getNextDocument(lava_doc);
//				lava_doc.recycle();
				lava_doc = lava_doc_next;
			}
			

			lavalinkit_coll = view3.getAllDocumentsByKey(tilausnumero,true);
			lavalinkkidoc = lavalinkit_coll.getFirstDocument();
			while(lavalinkkidoc != null){
				String lavaid = lavalinkkidoc.getItemValueString("lavaid");
				lavaidt.add(lavaid);
				lavalinkkidoc_next = lavalinkit_coll.getNextDocument(lavalinkkidoc);
//				lava_doc.recycle();
				lavalinkkidoc = lavalinkkidoc_next;
			}
			
			
//			coll = view1.getAllEntries();

			for (String lavaid : lavaidt) {

				// Lava lava = new Lava();
//				System.out.println("lavaid: " +  lavaid);
				Document doc = view1.getDocumentByKey(lavaid,true);
//				System.out.println("doc: " +  doc);
				if (doc != null) {
					Date created = doc.getCreated().toJavaDate();
					Lava lava = new Lava();
					lava.setCreated(created);
					double korkein_ovi = 0;
					double levein_ovi = 0;
					String lavaleveys = doc.getItemValueString("lavaleveys");
					if ("muu".equals(lavaleveys)) {
						lavaleveys = doc.getItemValueString("muu_leveys");
					}
					String lavapituus = doc.getItemValueString("lavapituus");
					String lavakorkeus = doc.getItemValueString("lavakorkeus");
					String lisatiedot = doc.getItemValueString("lisatiedot");
					if (!"".equals(lisatiedot.trim())) {
						lisatiedot = "(" + lisatiedot + ")";
					}
					// List<String> pakkaustiedot = new Vector<String>();
					// String tilnro = doc.getItemValueString("tilausnumero");
					String lavanumero = doc.getItemValueString("lavanumero");
					String lahetetty = doc.getItemValueString("lahetetty");
//					String lavaid = doc.getUniversalID();
					if (lavaidt.contains(lavaid)) {
						lava.setLahetetty(lahetetty);
						lava.setLavanumero(lavanumero);
						lava.setUNID(lavaid);
						coll2 = view2.getAllDocumentsByKey(lavaid, true);
						Document doc2 = coll2.getFirstDocument();
						Document next_doc2 = null;
						while (doc2 != null) {

							// String lava = doc2.getItemValueString("lava");
							String oviid = doc2.getItemValueString("oviid");
							int kpl_lavalla = doc2.getItemValueInteger("kpl");
							// oviid);
							// String rivi = "";
							for (String ovikey : ovet.keySet()) {
								Ovi2 ovi = ovet.get(ovikey);
								if (ovi.getFormID().equals(oviid)) {

									double ovileveys = ovi.getDokumentin_kentat()
											.get("ovileveys").getDoubleValue();
									double ovikorkeus = ovi.getDokumentin_kentat()
											.get("ovikorkeus").getDoubleValue();
									if (ovikorkeus > korkein_ovi) {
										korkein_ovi = ovikorkeus;
									}
									if (ovileveys > levein_ovi) {
										levein_ovi = ovileveys;
									}
									
									// rivi = Integer.toString((int)
									// ovi.getDokumentin_kentat().get("nro").getDoubleValue());
									lava.getOvet().add(ovi.getFormID());
									lava.getOvet2().put(ovi.getFormID(), ovi);
									// lava.getOvikpl_by_oviid().put(ovi.getFormID(),
									// kpl_lavalla + "/" +ovikpl);
									Integer kpl_lavalla_vanha = lava.getOvikpl_by_oviid().get(ovi.getFormID());
									if(kpl_lavalla_vanha == null){
										kpl_lavalla_vanha = 0;
									}
									kpl_lavalla_vanha += kpl_lavalla;
									lava.getOvikpl_by_oviid().put(
											ovi.getFormID(), kpl_lavalla_vanha);
								}
							}
							next_doc2 = coll2.getNextDocument(doc2);
							doc2.recycle();
							doc2 = null;
							doc2 = next_doc2;
						}
					}
					if (korkein_ovi > 0) {
						lavapituus = Integer.toString((int) korkein_ovi);
					}
					if (levein_ovi > 0) {
						lavakorkeus = Integer.toString((int) levein_ovi);
					}
					
//					if(lavapituus.length() > 0){
//						lavapituus = lavapituus.substring(0,lavapituus.length()-1);
//					}
//					if(lavaleveys.length() > 0){
//						lavaleveys = lavaleveys.substring(0,lavaleveys.length()-1);
//					}
//					if(lavakorkeus.length() > 0){
//						lavakorkeus = lavakorkeus.substring(0,lavakorkeus.length()-1);
//					}

					String lavan_yleistiedot_sisalto = lavanumero + ": "
							+ lavapituus + " x " + lavaleveys + " x " + lavakorkeus
							+ " " + lisatiedot;
					lava.setSisalto(lavan_yleistiedot_sisalto);
					lavatiedot.add(lava);
				}
			}
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(lavalinkkidoc,lavalinkkidoc_next,lavalinkit_coll,view3);
		Basics.incinerate(lava_doc_next,lava_doc,lavat_dc,view5);
		Basics.incinerate(coll2, view1, view2, db);
		return lavatiedot;
	}

	public static Tietokantaolio hae_olio_nakymasta_hakusanalla(Database db,
			String hakusana, Interface_ENUMS haettava_oliotyyppi,
			String viewName, String sovellus) {
		Tietokantaolio tietokantaolio = null;
		try {
			View view1 = db.getView(viewName);
			view1.refresh();
			view1.setAutoUpdate(false);
			Document doc = view1.getDocumentByKey(hakusana, true);
			if (doc != null) {
				tietokantaolio = Tietokantaoliovalinta.tietokantaoliovalinta(
						haettava_oliotyyppi, sovellus);
				TietokantaKasittely
						.tayta_dokumentin_tiedot(doc, tietokantaolio);

				doc.recycle();
			}
			Basics.incinerate(view1, db);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return tietokantaolio;
	}

	public static void tulosta_lahetysluettelo1(String tilausID,
			String urlstring) {
		Liite_lahetysluettelo_PDF_1.tulosta_lahetysluettelo1(tilausID, urlstring, true);
	}

	public static void tulosta_lahetysluettelo_ilman_lavatietoja(String tilausID,
			String urlstring) {
		Liite_lahetysluettelo_PDF_1.tulosta_lahetysluettelo1(tilausID, urlstring, false);
	}

	private static void tulosta_lahetysluettelo1(String tilausID,
			String urlstring, boolean tulosta_lavatiedot) {
//		System.out.println("tulosta_lahetysluettelo000");
		try { 
//			System.out.println("tulosta_lahetysluettelo1");
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
			List<Tietokantaolio> tilaussarjat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA, "TilaussarjatByTilaussarjaID", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			HashMap<String, Tietokantaolio> tilaussarjamap = TietokantaKasittelyHelper.muodosta_listasta_map(tilaussarjat);
			Basics basics = new Basics();
			Session session = basics.getSession();
			Database vierasdb = session.getCurrentDatabase();
			FacesContext facesContext = FacesContext.getCurrentInstance();
			XSPContext context = XSPContext.getXSPContext(facesContext);
			String contexturl = context.getUrl().toString();
			if (!contexturl.contains("Edux_liitehallinta.nsf")) {
				if (vierasdb.getFileName().contains("testi")) {
					vierasdb = session.getDatabase("", "edux/ovikehitys.nsf");
				} else {
					vierasdb = session.getDatabase("", "edux/ovihallinta.nsf");
				}
			}
			
			View view1 = vierasdb.getView("(tilauksetbyTilausID)");
			view1.refresh();
			view1.setAutoUpdate(false);

			View view2 = vierasdb.getView("(ovetbyTilausID)");
			view2.setAutoUpdate(false);

			View view4 = vierasdb.getView("(varusteetbyOviID)");
			view4.setAutoUpdate(false);
			
			View valinnat = vierasdb.getView("(kaikkivalinnat)");
			valinnat.setAutoUpdate(false);
			// HashMap<String, String> otsikot = hae_otsikot(vierasdb,
			// valinnat);

			List<Lava> lavatiedot = new Vector<Lava>();
			Document doc = view1.getDocumentByKey(tilausID, true);
			if (doc != null) {
				String tilausnumero = doc.getItemValueString("Tilausnumero");
				
				Runtime rt = Runtime.getRuntime();
				long free_mem = 0;
				free_mem = rt.freeMemory();
				
				// Set response header values
				HttpServletResponse response = (HttpServletResponse) facesContext
						.getExternalContext().getResponse();
				response.setHeader("Cache-Control", "no-cache");
				response.setDateHeader("Expires", -1);
				response.setContentType("application/pdf");
				response.setHeader("Content-Disposition",
						"attachment; filename=\"lahetysluettelo.pdf\"");
				com.lowagie.text.Document pdfdoc = new com.lowagie.text.Document(
						PageSize.A4, 36, 36, 85, 55);

				Font font_small = new com.lowagie.text.Font(1, 8);
				Font font_small_bold = new com.lowagie.text.Font(1, 8,
						Font.BOLD);

				Calendar tanaan = Calendar.getInstance();

				Font font_b = new com.lowagie.text.Font(1, 12, Font.BOLD);
//				SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");

				PdfWriter writer = com.lowagie.text.pdf.PdfWriter.getInstance(
						pdfdoc, response.getOutputStream());
				// YLÄ- JA ALATUNNISTEET ->
				PdfPTable table = new PdfPTable(3);
				PdfPTable table3 = null;
				table.setTotalWidth(new float[] { 174f, 174f, 174f });
				table.getDefaultCell().setBorder(0);
				table.getDefaultCell().setBorderWidthTop(1);
				table.getDefaultCell().setPaddingTop(10);
				table.addCell(txt(
						"Edux-ovet Oy\nVälikyläntie 541\n85500 NIVALA",
						font_small));
				table.addCell(txt("www.edux.fi", font_small));
				table.addCell(txt("Y-tunnus: 07923924", font_small));
				FooterTable event = new FooterTable(table);
				table = new PdfPTable(3);
				table.setTotalWidth(new float[] { 200f, 280f, 38f });
				table.getDefaultCell().setBorder(0);
				table.getDefaultCell().setBorderWidthBottom(1);
				table.getDefaultCell().setPadding(10);
				table.getDefaultCell().setPaddingTop(20);
				String solu2 = "Edux-ovet Oy\nPvm: "
						+ sdf.format(tanaan.getTime())/* + "\nToim.vko " + viikko */
						+ "\nTilausnumero " + tilausnumero;
				table.addCell(solu2);
				table.addCell(txt("LÄHETYSLUETTELO", font_b));

				table.addCell("");
				table.completeRow();
				event.setHeaderTable(table);
				writer.setPageEvent(event);
				// <- YLÄ- JA ALATUNNISTEET

				pdfdoc.open();
				// PdfContentByte cb = writer.getDirectContentUnder();
				pdfdoc.addCreationDate();
				pdfdoc.addTitle("Lähetysluettelo");
				pdfdoc.addCreator("Edux-ovet Oy");

				PdfPTable otsikkotaulukot = otsikkotaulukot(10, 10);
				PdfPCell otsikkocell = null;

				table = otsikkotaulukko(10, 10);
				table.addCell(txt("Asiakas", font_small_bold));
				table.addCell(txt(doc.getItemValueString("yhteyshenkilo"),
						font_small));
				table.addCell(txt(doc.getItemValueString("laskutusosoite"),
						font_small));
				table.addCell(txt(doc.getItemValueString("postinumero2"),
						font_small));
				table.addCell(txt(doc.getItemValueString("paikkakunta2"),
						font_small));
				table
						.addCell(txt(doc.getItemValueString("puhelin"),
								font_small));
				otsikkocell = new PdfPCell(table);
				otsikkocell.setBorder(Cell.NO_BORDER);
				otsikkotaulukot.addCell(otsikkocell);

				table = otsikkotaulukko(10, 10);
				table.addCell(txt("Merkki", font_small_bold));
				table
						.addCell(txt(doc.getItemValueString("merkki"),
								font_small));
				otsikkocell = new PdfPCell(table);
				otsikkocell.setBorder(Cell.NO_BORDER);
				otsikkotaulukot.addCell(otsikkocell);

				table = otsikkotaulukko(10, 10);
				table.addCell(txt("Toimitusosoite", font_small_bold));
				table.addCell(txt(doc.getItemValueString("vastaanottaja"),
						font_small));
				table.addCell(txt(doc.getItemValueString("toimitusosoite"),
						font_small));
				table.addCell(txt(doc.getItemValueString("postinumero") + " "
						+ doc.getItemValueString("paikkakunta"), font_small));
				table.addCell(txt(doc.getItemValueString("vpuhelin"),
						font_small));
				otsikkocell = new PdfPCell(table);
				otsikkocell.setBorder(Cell.NO_BORDER);
				otsikkotaulukot.addCell(otsikkocell);

				table = otsikkotaulukko(10, 10);
				table.addCell(txt("Muut tiedot", font_small_bold));
				table.addCell(txt("Viitteenne: "
						+ doc.getItemValueString("viite"), font_small));
				table.addCell(txt("Toimitustapa: "
						+ doc.getItemValueString("toimitustapa"), font_small));
				// table.addCell(txt("Toimitusehto: toimitusosoitteessa",
				// font_small));
				// table.addCell(txt("Maksuehto: 30 pv netto", font_small));

				otsikkocell = new PdfPCell(table);
				otsikkocell.setBorder(Cell.NO_BORDER);
				otsikkotaulukot.addCell(otsikkocell);

				pdfdoc.add(otsikkotaulukot);

				// OTSIKOT
				table = luo_taulukko(0, 10);
				table.addCell(txt("Läh. rivi", font_small_bold));
				table.addCell(txt("Til. rivi", font_small_bold));
				table.addCell(txt("Tuote / mitat", font_small_bold));
				// table.addCell(txt("Pintakäsittely / väri", font_small_bold));
				// table.addCell(txt("Huomautus / varustelu", font_small_bold));
				table.addCell(txt("Til.", font_small_bold));
				table.addCell(txt("Lava", font_small_bold));
				table.addCell(txt("Jälj.", font_small_bold));
				table.completeRow();
				pdfdoc.add(table);

				Integer lahetysrivi = 1;
				Tietokantaolio tilaus = TietokantaKasittely
						.hae_olio_nakymasta_hakusanalla(
								tilausnumero,
								TIETOKANTALUOKKA.TILAUS,
								TietokantaluokatPronet.VIEW_TILAUS_BY_TILAUSNUMERO,
								TietokantaluokatPronet.PRONET);
				
				List<String> lavaidt = new Vector<String>();
				if (urlstring != null) {
					lavaidt = splitQuery(urlstring);
				}
				if (tilaus != null) {

					List<Tietokantaolio> tilauksen_ovet = Apufunktiot
							.tayta_kaikki_ovet(Arrays.asList(tilaus),tilaussarjamap);

//					if (urlstring != null) {
//						if (urlstring.toLowerCase().contains("lava")) {
							// Luodaan ovista map lavatietojen hakua varten
							Map<String, Ovi2> map = new LinkedHashMap<String, Ovi2>();
							for (Tietokantaolio oviolio : tilauksen_ovet) {
								Ovi2 ovi2 = (Ovi2) oviolio;
								Ovi2 ovi = new Ovi2();
								ovi
										.getDokumentin_kentat()
										.put(
												"ovilehden_leveys",
												new Dokumentin_kentta(
														DOKUMENTIN_KENTTATYYPPI.DOUBLE));
								ovi
										.getDokumentin_kentat()
										.put(
												"ovilehden_leveys_levikeovi",
												new Dokumentin_kentta(
														DOKUMENTIN_KENTTATYYPPI.DOUBLE));
								ovi
										.getDokumentin_kentat()
										.put(
												"ovikorkeus",
												new Dokumentin_kentta(
														DOKUMENTIN_KENTTATYYPPI.DOUBLE));
								double nro = ovi2.getDokumentin_kentat().get(
										"nro").getDoubleValue();
								double kpl = ovi2.getDokumentin_kentat().get(
										"kpl").getDoubleValue();
								double ovileveys = ovi2.getDokumentin_kentat()
										.get("ovileveys").getDoubleValue();
								double ovikorkeus = ovi2.getDokumentin_kentat()
										.get("ovikorkeus").getDoubleValue();
								ovi.getDokumentin_kentat().get("nro")
										.setDoubleValue(nro);
								ovi.getDokumentin_kentat().get("kpl")
										.setDoubleValue(kpl);
								ovi.getDokumentin_kentat().get("ovileveys")
										.setDoubleValue(ovileveys);
								ovi.getDokumentin_kentat().get("ovikorkeus")
										.setDoubleValue(ovikorkeus);
								ovi.setUNID(ovi2.getUNID());
								ovi.setFormID(ovi2.getFormID());
								map.put(ovi.getUNID(), ovi);
							}
//							System.out.println("urlstring: " + urlstring);
//							System.out.println("lavaidt: " + lavaidt);
							

							if(tulosta_lavatiedot){
								lavatiedot = hae_pakkaustiedot(tilausnumero,
										map, lavaidt);
							}
//						}
//					}

					HashMap<String, List<Lava>> lavatByOviid = new HashMap<String, List<Lava>>();
					HashMap<String, Integer> jaljellaByOviid = new HashMap<String, Integer>();

					
					
					for (Lava lava : lavatiedot) {
//						System.out.println(lava.getLavanumero() + " - " );
						for (String oviid : lava.getOvikpl_by_oviid().keySet()) {
							Integer ovia_jaljella = jaljellaByOviid.get(oviid);
							Ovi2 ovi = lava.getOvet2().get(oviid);
							if (ovia_jaljella == null && ovi != null) {
								ovia_jaljella = (int) ovi
										.getDokumentin_kentat().get("kpl")
										.getDoubleValue();
							}
							Integer ovia_lavalla = lava.getOvikpl_by_oviid()
									.get(oviid);
							if (ovia_lavalla != null && ovia_jaljella != null) {
								ovia_jaljella = ovia_jaljella - ovia_lavalla;
								jaljellaByOviid.put(oviid, ovia_jaljella);
							}
							List<Lava> lavalista = lavatByOviid.get(oviid);
							if (lavalista == null) {
								lavalista = new Vector<Lava>();
							}
							lavalista.add(lava);

							// if (lavaidt.contains(lava.getUNID())) {
							lavatByOviid.put(oviid, lavalista);
							// }
						}
					}

					for (Tietokantaolio oviolio : tilauksen_ovet) {
						Ovi2 ovi = (Ovi2) oviolio;
						String ovimalli = ovi
								.getDokumenttiin_kuulumattomat_kentat().get(
										"ovimalli").getStringValue();
						String rakenne = ovi.getRakenne().toString();
						String vari_ulko = ovi.getDokumentin_kentat().get(
								"ulkovari_lopullinen").getStringValue();
						String vari_sisa = ovi.getDokumentin_kentat().get(
								"sisavari_lopullinen").getStringValue();

						double oviaukon_leveys = ovi.getDokumentin_kentat()
								.get("ovileveys").getDoubleValue();
						double oviaukon_korkeus = ovi.getDokumentin_kentat()
								.get("ovikorkeus").getDoubleValue();
						String ovimitat = format1(oviaukon_leveys) + "x"
								+ format1(oviaukon_korkeus);

						table = luo_taulukko(10, 10);
						table.addCell(txt(lahetysrivi.toString(), font_small));
						table.addCell(txt(lahetysrivi.toString(), font_small));

						String ovikatisyys = ovi.getOvikatisyys().toString();
						table.addCell(txt(ovimalli + ", " + rakenne + ", "
								+ ovimitat + ", " + ovikatisyys, font_small));

						String varitiedot = "";
						if (!"".equals(vari_ulko.trim())) {
							varitiedot = varitiedot + "Ulko: " + vari_ulko
									+ " ";
						}
						if (!"".equals(vari_sisa.trim())) {
							varitiedot = varitiedot + "Sisä: " + vari_sisa;
						}
						if (!"".equals(varitiedot.trim())) {
							// table.addCell(txt(varitiedot, font_small));
						}
						PdfPTable table2 = luo_taulukko_varusteille(0, 0);
						Liite_lahetysluettelo_PDF_1
								.pintahelat_kokoonpanoluettelo(ovi, table2,
										font_small);
						Liite_lahetysluettelo_PDF_1.muut_kokoonpanoluettelo(
								ovi, table2, font_small);

						Integer kpl = (int) ovi.getDokumentin_kentat().get(
								"kpl").getDoubleValue();
						// String lukkorunko = ovi
						// .getDokumenttiin_kuulumattomat_kentat().get(
						// "lukkorunko").getStringValue();
						// double karmisyvyys = ovi
						// .getDokumenttiin_kuulumattomat_kentat().get(
						// "karmisyvyys").getDoubleValue();
						// String huom = ovi.getDokumentin_kentat().get("huom")
						// .getStringValue();
						// String painike = ovi
						// .getDokumenttiin_kuulumattomat_kentat().get(
						// "painike").getStringValue();
						// String lukkopesa = ovi
						// .getDokumenttiin_kuulumattomat_kentat().get(
						// "pintahelat").getStringValue();
						// // table2.addCell(txt("Sarana 3248 KS/KV RH" + " " +
						// 3
						// // + "kpl", font_small));
						// table2.addCell(txt(lukkorunko, font_small));
						//
						// if (lukkorunko.toLowerCase().contains("lc190")
						// || lukkorunko.contains("lc102")) {
						// table2.addCell(txt(lukkopesa, font_small));
						// }
						// if
						// (!"ei painikkeita".contains(painike.toLowerCase())) {
						// painike = "Painike: " + painike;
						// table2.addCell(txt(painike, font_small));
						// }
						// if
						// (!"ei lukkopesää".contains(lukkopesa.toLowerCase()))
						// {
						// lukkopesa = "Lukko: " + lukkopesa;
						// table2.addCell(txt(lukkopesa, font_small));
						// }
						// table2.addCell(txt("Karmisyvyys: "
						// + format1(karmisyvyys), font_small));
						//
						// if (!"".equals(huom)) {
						// table2.addCell(txt("Lisätiedot: " + huom,
						// font_small));
						// }
						//
						// for(Tietokantaolio lisavaruste:
						// ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE)){
						// String valinta =
						// lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("valinta").getStringValue();
						//
						// table2.addCell(txt(valinta, font_small));
						// }

						PdfPCell varustecell = new PdfPCell(table2);
						varustecell.setBorder(Rectangle.NO_BORDER);

						// table.addCell(varustecell);
						table.addCell(txt(Integer.toString(kpl), font_small));
						List<Lava> oven_lavat = lavatByOviid.get(ovi
								.getFormID());
						List<String> lavanumerot = new Vector<String>();
						if (oven_lavat != null) {
							for (Lava oven_lava : oven_lavat) {
								String lavanumero = "-";
								Integer ovia_lavalla = oven_lava
										.getOvikpl_by_oviid().get(
												ovi.getFormID());
								lavanumero = oven_lava.getLavanumero()
										+ ": ovia " + ovia_lavalla + " kpl (" + sdf.format(oven_lava.getCreated()) + ")";
//								lavanumerot = lavanumerot + lavanumero + ", ";
								lavanumerot.add(lavanumero);
							}
//							if (lavanumerot.length() > 0) {
//								lavanumerot = lavanumerot.substring(0,
//										lavanumerot.length() - 1);
//							}
						}
//						if ("".equals(lavanumerot.trim())) {
//							lavanumerot = "-";
//						}

						table3 = luo_taulukko3(10, 10);
						for(String s: lavanumerot){
							table3.addCell(txt(s, font_small));
						}
						table.addCell(table3);
//						table.addCell(txt(lavanumerot, font_small));
						Integer jaljella = jaljellaByOviid.get(ovi.getFormID());
						if (jaljella == null) {
							// table.addCell(txt(Integer.toString(0),
							// font_small));
							table.addCell(txt("-", font_small));
						} else {
							table.addCell(txt(Integer.toString(jaljella),
									font_small));
						}
						table.completeRow();
						pdfdoc.add(table);
						++lahetysrivi;
					}
				}

//				for (Lava lava : lavatiedot) {
//					// if(lava.getOvet().size() > 0){
//					pdfdoc.add(new Paragraph(lava.getSisalto()));
//					// }
//				}

				// VALMIS
				pdfdoc.close();
				facesContext.responseComplete();

				free_mem = rt.freeMemory();
			
				writer.close();
			}
			Basics.incinerate(view2, view4, valinnat);
			Basics.incinerate(doc, view1, vierasdb);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public static PdfPTable luo_taulukko3(int spacingafter, int spacingbefore) {
		// PdfPTable table = new PdfPTable(8);
		PdfPTable table = new PdfPTable(1);
		try {
			// float[] setti = new float[] { 1, 1, 2, 2, 3, 1, 2, 1 };
			float[] setti = new float[] {1};
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
//			table.setTotalWidth((float) (PageSize.A4.getWidth() * 0.85));
//			table.setLockedWidth(true);
			table.setWidths(setti);
			table.setSpacingAfter((float) spacingafter);
			table.setSpacingBefore((float) spacingbefore);
		} catch (DocumentException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return table;
	}

	public static PdfPTable luo_taulukko(int spacingafter, int spacingbefore) {
		// PdfPTable table = new PdfPTable(8);
		PdfPTable table = new PdfPTable(6);
		try {
			// float[] setti = new float[] { 1, 1, 2, 2, 3, 1, 2, 1 };
			float[] setti = new float[] { 1, 1, 2, 1, 2, 1 };
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
			table.setTotalWidth((float) (PageSize.A4.getWidth() * 0.85));
			table.setLockedWidth(true);
			table.setWidths(setti);
			table.setSpacingAfter((float) spacingafter);
			table.setSpacingBefore((float) spacingbefore);
		} catch (DocumentException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return table;
	}

	public static PdfPTable otsikkotaulukko(int spacingafter, int spacingbefore) {
		PdfPTable table = new PdfPTable(1);
		try {
			float[] setti = new float[] { 1 };
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
			table.setTotalWidth((float) (PageSize.A4.getWidth() * 0.85 / 2));
			table.setLockedWidth(true);
			table.setWidths(setti);
			table.setSpacingAfter((float) spacingafter);
			table.setSpacingBefore((float) spacingbefore);
		} catch (DocumentException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return table;
	}

	private static void muut_kokoonpanoluettelo(Ovi2 ovi, PdfPTable table2,
			Font font_small) {
		try {
			boolean on_kiintea_levike = Oviluonti.on_kiintea_levike(ovi);
			if (!on_kiintea_levike) {
				// String sarjoitus =
				// ovi.getDokumenttiin_kuulumattomat_kentat().get("sarjoitus").getStringValue();
				// if(!"".equals(sarjoitus)){
				// table2.addCell(Apufunktiot.txt("Sarjoitus: " + sarjoitus,
				// font_small));
				// }
				for (Tietokantaolio lisavaruste : ovi.getSisalto().get(
						TIETOKANTALUOKKA.LISAVARUSTE)) {
					String valinta = lisavaruste
							.getDokumenttiin_kuulumattomat_kentat().get(
									"valinta").getStringValue();
					String valinta_lcase = valinta.toLowerCase();
					Liite_kokoonpanoluettelo_PDF
							.lisaa_potkupellin_tiedot_tarvittaessa_paneeliovi(
									lisavaruste, table2, valinta,
									valinta_lcase, ovi, font_small);

				}

			}
			table2.addCell(Apufunktiot.txt("", font_small));

			// if(!"".equals(ovi.getDokumentin_kentat().get("huom").getStringValue())){
			// table2.addCell(Apufunktiot.txt("Lisätiedot: " +
			// ovi.getDokumentin_kentat().get("huom").getStringValue(),
			// font_small));
			// }
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private static void pintahelat_kokoonpanoluettelo(Ovi2 ovi,
			PdfPTable table2, Font font_small) {
		try {
			String painike = ovi.getDokumenttiin_kuulumattomat_kentat().get(
					"painike").getStringValue();
			if (painike != null) {
				if (!painike.toLowerCase().contains("ei painikkeita")
						&& !painike.toLowerCase().contains("valitse")) {
					painike = "Painike: " + painike;
					table2.addCell(Apufunktiot.txt(painike, font_small));
				}
			}
			String lukkopesa = ovi.getDokumenttiin_kuulumattomat_kentat().get(
					"pintahelat").getStringValue();
			if (lukkopesa != null) {
				if (!lukkopesa.toLowerCase().contains("ei lukkopesää")
						&& !lukkopesa.toLowerCase().contains("valitse")) {
					lukkopesa = "Lukko: " + lukkopesa;
					table2.addCell(Apufunktiot.txt(lukkopesa, font_small));
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static PdfPTable otsikkotaulukot(int spacingafter, int spacingbefore) {
		PdfPTable table = new PdfPTable(2);
		try {
			float[] setti = new float[] { 1, 1 };
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
			table.setTotalWidth((float) (PageSize.A4.getWidth() * 0.85));
			table.setLockedWidth(true);
			table.setWidths(setti);
			table.setSpacingAfter((float) spacingafter);
			table.setSpacingBefore((float) spacingbefore);
		} catch (DocumentException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return table;
	}

	public static PdfPTable luo_taulukko_varusteille(int spacingafter,
			int spacingbefore) {
		PdfPTable table = new PdfPTable(1);
		try {
			float[] setti = new float[] { 1 };
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
			table
					.setTotalWidth((float) (PageSize.A4.getWidth() * 0.85 * 4 / 13));
			table.setLockedWidth(true);
			table.setWidths(setti);
			table.setSpacingAfter((float) spacingafter);
			table.setSpacingBefore((float) spacingbefore);
		} catch (DocumentException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return table;
	}

	public static Paragraph txt(String teksti, Font font) {

		return new com.lowagie.text.Paragraph(teksti, font);
	}

	public static String format1(Double arvo) {
		DecimalFormat df2 = new DecimalFormat("#.###");
		return df2.format(arvo);
	}

	public static String stripNonDigits(CharSequence input) {
		final StringBuilder sb = new StringBuilder(input.length());
		for (int i = 0; i < input.length(); i++) {
			char c = input.charAt(i);
			if (c > 47 && c < 58) {
				sb.append(c);
			}
		}
		return sb.toString();
	}

}
