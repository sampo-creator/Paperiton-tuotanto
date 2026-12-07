package fi.edux;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletResponse;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.Session;
import lotus.domino.View;

import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.Barcode128;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import lotus.domino.Base;

/**
 * LAVALAPPU – yhden lavan pakkauslista lavan kylkeen.
 *
 * Kutsu: Liite_lavalappu_PDF.tulosta_lavalappu(lavaid)
 *   lavaid = lava-dokumentin UNID tuotanto.nsf:ssä
 *           (sama jonka lavakuittaus.xsp välittää lavatiedot.xsp:lle)
 *
 * Tietolähteet:
 *   tuotanto.nsf      : lava (UNID), lavasijoitusbylavaid (oviid, kpl)
 *   ovihallinta.nsf   : ovetbyOviID (ovirivi), (tilauksetbyTilausID) (tilaus)
 */
public class Liite_lavalappu_PDF {

	/** Yhden lavarivin tiedot tulostetta varten */
	private static class Lavarivi {
		String tilausnumero = "";
		String rivi = "";
		String tuote = "";
		String mitat = "";
		int kpl_lavalla = 0;
		int kpl_tilattu = 0;
	}

	public static void tulosta_lavalappu(String lavaid) {
		FacesContext fc0 = FacesContext.getCurrentInstance();
		Session session = (Session) fc0.getApplication().getVariableResolver().resolveVariable(fc0, "session");
		Database omadb = (Database) fc0.getApplication().getVariableResolver().resolveVariable(fc0, "database");
		Database db_tuotanto = null;
		Database db_ovihallinta = null;
		View view_lavasijoitus = null;
		View view_ovet = null;
		View view_tilaukset = null;
		View view_talomallit = null;
		Document lavadoc = null;
		DocumentCollection dc = null;
		Document sijoitusdoc = null;
		Document sijoitusdoc_next = null;

		try {
			if (lavaid == null || "".equals(lavaid.trim())) {
				System.out.println("Liite_lavalappu_PDF: lavaid puuttuu");
				return;
			}

			// --- Tietokannat (testi vs. tuotanto) ---
			String oma_tiedosto = omadb.getFilePath().toLowerCase();
			boolean testi = oma_tiedosto.contains("testi") || oma_tiedosto.contains("template");
			if (testi) {
				db_tuotanto = session.getDatabase("", "tuotannon_template.nsf");
				db_ovihallinta = session.getDatabase("", "edux/ovikehitys.nsf");
			} else {
				db_tuotanto = session.getDatabase("", "edux/tuotanto.nsf");
				db_ovihallinta = session.getDatabase("", "edux/ovihallinta.nsf");
			}

			lavadoc = db_tuotanto.getDocumentByUNID(lavaid);
			if (lavadoc == null) {
				System.out.println("Liite_lavalappu_PDF: lavaa ei löydy UNID:llä " + lavaid);
				return;
			}

			// --- Lavan perustiedot ---
			String lavanumero = lavadoc.getItemValueString("lavanumero");       // esim. "Lava 2"
			String paatilausnumero = lavadoc.getItemValueString("tilausnumero");
			String lavaleveys = lavadoc.getItemValueString("lavaleveys");
			if ("muu".equals(lavaleveys)) {
				lavaleveys = lavadoc.getItemValueString("muu_leveys");
			}
			String lavapituus = lavadoc.getItemValueString("lavapituus");
			String lavakorkeus = lavadoc.getItemValueString("lavakorkeus");
			String lisatiedot = lavadoc.getItemValueString("lisatiedot");
			String lavatyyppi2 = lavadoc.getItemValueString("lavatyyppi2");
			String luontiaika = lavadoc.getItemValueString("luontiaika_string");

			// --- Lavan sisältö: lavasijoitukset -> ovirivit ---
			view_lavasijoitus = db_tuotanto.getView("lavasijoitusbylavaid");
			view_lavasijoitus.setAutoUpdate(false);
			view_ovet = db_ovihallinta.getView("ovetbyOviID");
			view_ovet.setAutoUpdate(false);
			view_tilaukset = db_ovihallinta.getView("(tilauksetbyTilausID)");
			view_tilaukset.setAutoUpdate(false);
			try {
				view_talomallit = db_ovihallinta.getView("(talomallitByTalomalliID)");
				view_talomallit.setAutoUpdate(false);
			} catch (Exception e) {
				view_talomallit = null;
			}

			// oviid -> Lavarivi (sama ovi voi esiintyä useana lavasijoituksena -> summataan kpl)
			Map<String, Lavarivi> rivit = new LinkedHashMap<String, Lavarivi>();
			// tilausnumero -> tilausdoc (lavalla voi olla useampi tilaus)
			Map<String, Document> tilaukset = new LinkedHashMap<String, Document>();

			dc = view_lavasijoitus.getAllDocumentsByKey(lavaid, true);
			sijoitusdoc = dc.getFirstDocument();
			while (sijoitusdoc != null) {
				String oviid = sijoitusdoc.getItemValueString("oviid");
				int kpl = sijoitusdoc.getItemValueInteger("kpl");

				Lavarivi lr = rivit.get(oviid);
				if (lr == null) {
					lr = new Lavarivi();
					Document ovidoc = view_ovet.getDocumentByKey(oviid, true);
					if (ovidoc != null) {
						String tilausid = ovidoc.getItemValueString("tilausid");
						lr.kpl_tilattu = ovidoc.getItemValueInteger("kpl");
						int nro = ovidoc.getItemValueInteger("nro");
						lr.rivi = (nro < 10 ? "0" : "") + nro;
						String leveys = stripNonDigits(ovidoc.getItemValueString("ovileveys"));
						String korkeus = stripNonDigits(ovidoc.getItemValueString("ovikorkeus"));
						lr.mitat = leveys + " x " + korkeus;
						lr.tuote = hae_ovimallin_nimi(view_talomallit, ovidoc.getItemValueString("ovimalli"));
						String huom = ovidoc.getItemValueString("huom");
						if (huom != null && !"".equals(huom.trim())) {
							lr.tuote = lr.tuote + " (" + huom.trim() + ")";
						}

						Document tilausdoc = view_tilaukset.getDocumentByKey(tilausid, true);
						if (tilausdoc != null) {
							lr.tilausnumero = tilausdoc.getItemValueString("tilausnumero");
							if (!tilaukset.containsKey(lr.tilausnumero)) {
								tilaukset.put(lr.tilausnumero, tilausdoc);
							} else {
								tilausdoc.recycle();
							}
						}
						ovidoc.recycle();
					} else {
						lr.tuote = "Tuntematon ovi (" + oviid + ")";
					}
					rivit.put(oviid, lr);
				}
				lr.kpl_lavalla += kpl;

				sijoitusdoc_next = dc.getNextDocument(sijoitusdoc);
				sijoitusdoc.recycle();
				sijoitusdoc = sijoitusdoc_next;
			}

			// --- PDF ---
			FacesContext facesContext = FacesContext.getCurrentInstance();
			HttpServletResponse response = (HttpServletResponse) facesContext.getExternalContext().getResponse();
			response.setHeader("Cache-Control", "no-cache");
			response.setDateHeader("Expires", -1);
			response.setContentType("application/pdf");
			// inline -> aukeaa selaimen PDF-katselimeen, josta Ctrl+P
			response.setHeader("Content-Disposition", "inline; filename=\"lavalappu_" + paatilausnumero + "_" + lavanumero.replace(" ", "") + ".pdf\"");

			com.lowagie.text.Document pdfdoc = new com.lowagie.text.Document(PageSize.A4, 36, 36, 36, 36);
			PdfWriter writer = PdfWriter.getInstance(pdfdoc, response.getOutputStream());
			pdfdoc.open();
			pdfdoc.addTitle("Lavalappu " + paatilausnumero + " " + lavanumero);
			pdfdoc.addCreator("Edux-ovet Oy");

			Font f_huge = new Font(Font.HELVETICA, 48, Font.BOLD);
			Font f_big = new Font(Font.HELVETICA, 22, Font.BOLD);
			Font f_h = new Font(Font.HELVETICA, 11, Font.BOLD);
			Font f_n = new Font(Font.HELVETICA, 11);
			Font f_small = new Font(Font.HELVETICA, 8);

			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
			String pvm = (luontiaika != null && !"".equals(luontiaika)) ? luontiaika : sdf.format(Calendar.getInstance().getTime());

			// Otsikkolohko: vasemmalla lavanumero isolla, oikealla viivakoodi
			PdfPTable ylaosa = new PdfPTable(2);
			ylaosa.setWidthPercentage(100);
			ylaosa.setWidths(new float[] { 3, 2 });
			ylaosa.getDefaultCell().setBorder(Rectangle.NO_BORDER);

			PdfPTable vasen = new PdfPTable(1);
			vasen.getDefaultCell().setBorder(Rectangle.NO_BORDER);
			vasen.addCell(txt(lavanumero.toUpperCase(), f_huge));
			String tilaukset_otsikko = "Tilaus " + yhdista(tilaukset.keySet(), ", ");
			if ("".equals(tilaukset_otsikko.trim()) || "Tilaus ".equals(tilaukset_otsikko)) {
				tilaukset_otsikko = "Tilaus " + paatilausnumero;
			}
			vasen.addCell(txt(tilaukset_otsikko, f_big));
			PdfPCell c = new PdfPCell(vasen);
			c.setBorder(Rectangle.NO_BORDER);
			ylaosa.addCell(c);

			PdfContentByte cb = writer.getDirectContent();
			Barcode128 code = new Barcode128();
			code.setCode(lavaid);
			code.setBarHeight(45f);
			code.setX(0.9f);
			code.setFont(null); // pelkkä viivakoodi, UNID:n tekstiä ei tarvitse näyttää
			Image barcode = code.createImageWithBarcode(cb, null, null);
			PdfPCell bc = new PdfPCell(barcode, true);
			bc.setBorder(Rectangle.NO_BORDER);
			bc.setHorizontalAlignment(Element.ALIGN_RIGHT);
			bc.setVerticalAlignment(Element.ALIGN_TOP);
			bc.setPadding(6);
			ylaosa.addCell(bc);
			pdfdoc.add(ylaosa);

			// Lavan ja toimituksen tiedot
			PdfPTable tiedot = new PdfPTable(2);
			tiedot.setWidthPercentage(100);
			tiedot.setSpacingBefore(14);
			tiedot.setSpacingAfter(14);
			tiedot.getDefaultCell().setBorder(Rectangle.NO_BORDER);

			PdfPTable lavalohko = new PdfPTable(1);
			lavalohko.getDefaultCell().setBorder(Rectangle.NO_BORDER);
			lavalohko.addCell(txt("Lava", f_h));
			lavalohko.addCell(txt("Koko (L x P x K): " + lavaleveys + " x " + lavapituus + " x " + lavakorkeus + " cm", f_n));
			if (lavatyyppi2 != null && !"".equals(lavatyyppi2)) {
				lavalohko.addCell(txt("Tyyppi: " + lavatyyppi2, f_n));
			}
			lavalohko.addCell(txt("Pakattu: " + pvm, f_n));
			if (lisatiedot != null && !"".equals(lisatiedot.trim())) {
				lavalohko.addCell(txt("Lisätiedot: " + lisatiedot, f_n));
			}
			c = new PdfPCell(lavalohko);
			c.setBorder(Rectangle.NO_BORDER);
			tiedot.addCell(c);

			PdfPTable toimituslohko = new PdfPTable(1);
			toimituslohko.getDefaultCell().setBorder(Rectangle.NO_BORDER);
			if (tilaukset.size() > 0) {
				// Toimitusosoite ensimmäisen tilauksen mukaan (yleensä sama lavalla)
				Document t = tilaukset.values().iterator().next();
				toimituslohko.addCell(txt("Toimitus", f_h));
				String merkki = t.getItemValueString("merkki");
				if (!"".equals(merkki.trim())) {
					toimituslohko.addCell(txt("Merkki: " + merkki, f_n));
				}
				toimituslohko.addCell(txt(t.getItemValueString("yhteyshenkilo"), f_n));
				toimituslohko.addCell(txt(t.getItemValueString("vastaanottaja"), f_n));
				toimituslohko.addCell(txt(t.getItemValueString("toimitusosoite"), f_n));
				toimituslohko.addCell(txt(t.getItemValueString("postinumero") + " " + t.getItemValueString("paikkakunta"), f_n));
				String vpuh = t.getItemValueString("vpuhelin");
				if (!"".equals(vpuh.trim())) {
					toimituslohko.addCell(txt("Puh. " + vpuh, f_n));
				}
				toimituslohko.addCell(txt("Toimitustapa: " + t.getItemValueString("toimitustapa"), f_n));
			}
			c = new PdfPCell(toimituslohko);
			c.setBorder(Rectangle.NO_BORDER);
			tiedot.addCell(c);
			pdfdoc.add(tiedot);

			// Sisältötaulukko
			PdfPTable sis = new PdfPTable(5);
			sis.setWidthPercentage(100);
			sis.setWidths(new float[] { 1.3f, 0.8f, 4f, 1.6f, 1.2f });
			sis.setHeaderRows(1);
			lisaa_otsikkosolu(sis, "Tilaus", f_h);
			lisaa_otsikkosolu(sis, "Rivi", f_h);
			lisaa_otsikkosolu(sis, "Tuote", f_h);
			lisaa_otsikkosolu(sis, "Mitat (mm)", f_h);
			lisaa_otsikkosolu(sis, "Lavalla / til.", f_h);

			int yhteensa = 0;
			for (Lavarivi lr : rivit.values()) {
				lisaa_solu(sis, lr.tilausnumero, f_n);
				lisaa_solu(sis, lr.rivi, f_n);
				lisaa_solu(sis, lr.tuote, f_n);
				lisaa_solu(sis, lr.mitat, f_n);
				lisaa_solu(sis, lr.kpl_lavalla + " / " + lr.kpl_tilattu, f_n);
				yhteensa += lr.kpl_lavalla;
			}
			pdfdoc.add(sis);

			Paragraph summa = new Paragraph("Lavalla yhteensä " + yhteensa + " kpl", f_big);
			summa.setSpacingBefore(12);
			pdfdoc.add(summa);

			Paragraph foot = new Paragraph("Edux-ovet Oy · Välikyläntie 541, 85500 Nivala · www.edux.fi · Tulostettu " + sdf.format(Calendar.getInstance().getTime()), f_small);
			foot.setSpacingBefore(30);
			pdfdoc.add(foot);

			pdfdoc.close();
			writer.close();
			facesContext.responseComplete();

			for (Document t : tilaukset.values()) {
				recycle(t);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		recycle(sijoitusdoc, sijoitusdoc_next, dc, lavadoc, view_lavasijoitus, view_ovet, view_tilaukset, view_talomallit, db_ovihallinta, db_tuotanto);
	}

	// ---------- apurit ----------

	/** Korvaa Basics.incinerate: recycle null-turvallisesti */
	private static void recycle(Base... objs) {
		for (Base b : objs) {
			if (b != null) {
				try {
					b.recycle();
				} catch (Exception e) {
					// ignore
				}
			}
		}
	}

	private static String hae_ovimallin_nimi(View view_talomallit, String ovimalliid) {
		if (view_talomallit == null || ovimalliid == null || "".equals(ovimalliid)) {
			return "";
		}
		try {
			Document d = view_talomallit.getDocumentByKey(ovimalliid, true);
			if (d != null) {
				String nimi = d.getItemValueString("Nimi");
				d.recycle();
				return nimi;
			}
		} catch (Exception e) {
			// ei kaadeta tulostetta nimen puuttumiseen
		}
		return "";
	}

	private static void lisaa_otsikkosolu(PdfPTable t, String teksti, Font f) {
		PdfPCell c = new PdfPCell(txt(teksti, f));
		c.setBorderWidth(0);
		c.setBorderWidthBottom(1.2f);
		c.setPadding(5);
		t.addCell(c);
	}

	private static void lisaa_solu(PdfPTable t, String teksti, Font f) {
		PdfPCell c = new PdfPCell(txt(teksti == null ? "" : teksti, f));
		c.setBorderWidth(0);
		c.setBorderWidthBottom(0.4f);
		c.setPadding(5);
		t.addCell(c);
	}

	private static Paragraph txt(String teksti, Font font) {
		return new Paragraph(teksti == null ? "" : teksti, font);
	}

	private static String yhdista(Iterable<String> osat, String erotin) {
		StringBuilder sb = new StringBuilder();
		for (String s : osat) {
			if (sb.length() > 0) {
				sb.append(erotin);
			}
			sb.append(s);
		}
		return sb.toString();
	}

	public static String stripNonDigits(CharSequence input) {
		if (input == null) {
			return "";
		}
		final StringBuilder sb = new StringBuilder(input.length());
		for (int i = 0; i < input.length(); i++) {
			char ch = input.charAt(i);
			if (ch > 47 && ch < 58) {
				sb.append(ch);
			}
		}
		return sb.toString();
	}

	public static String format1(Double arvo) {
		return new DecimalFormat("#.###").format(arvo);
	}
}