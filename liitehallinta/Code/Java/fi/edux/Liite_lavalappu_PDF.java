package fi.edux;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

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
 * LAVALAPPU ñ yhden lavan pakkauslista lavan kylkeen.
 *
 * Kutsu: Liite_lavalappu_PDF.tulosta_lavalappu(lavaid)
 *   lavaid = lava-dokumentin UNID tuotanto.nsf:ss‰
 *           (sama jonka lavakuittaus.xsp v‰litt‰‰ lavatiedot.xsp:lle)
 *
 * Tietol‰hteet:
 *   tuotanto.nsf      : lava (UNID), lavasijoitusbylavaid (oviid, kpl)
 *   ovihallinta.nsf   : ovetbyOviID (ovirivi), (tilauksetbyTilausID) (tilaus)
 *
 * Littera-valinta (Lavalappu_valinta.xsp):
 *   Lavalle valitut litterat tallennetaan lava-dokumentille moniarvokentt‰‰n
 *   "lavalappu_litterat", arvot muodossa "oviid|littera". Pelkk‰ "oviid|" tarkoittaa,
 *   ett‰ rivilt‰ ei valittu yht‰‰n litteraa. Jos oviid:lle ei ole tallennettu mit‰‰n,
 *   tulosteeseen menee rivin koko Littera-kentt‰ (vanha k‰ytˆs).
 */
public class Liite_lavalappu_PDF {

	public static final String ITEM_LITTERAT = "lavalappu_litterat";

	/** Yhden lavarivin tiedot tulostetta varten */
	private static class Lavarivi {
		String tilausnumero = "";
		String rivi = "";
		String littera = "";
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
			db_tuotanto = avaa_tuotanto(session, omadb);
			// Ovet ja tilaukset aina tuotannon ovihallinnasta (sama kuin Lavakuittaukset.java),
			// koska lavat kuitataan tuotannon tilauksista myˆs testikannassa.
			db_ovihallinta = session.getDatabase("", "edux/ovihallinta.nsf");

			lavadoc = db_tuotanto.getDocumentByUNID(lavaid);
			if (lavadoc == null) {
				System.out.println("Liite_lavalappu_PDF: lavaa ei lˆydy UNID:ll‰ " + lavaid);
				return;
			}
			// Valintasivulla tallennetut litterat: oviid -> valitut
			Map<String, List<String>> tallennetut = lue_tallennetut_litterat(lavadoc);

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

			// --- Lavan sis‰ltˆ: lavasijoitukset -> ovirivit ---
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

			// oviid -> Lavarivi (sama ovi voi esiinty‰ useana lavasijoituksena -> summataan kpl)
			Map<String, Lavarivi> rivit = new LinkedHashMap<String, Lavarivi>();
			int korkein_ovi_mm = 0;
			int levein_ovi_mm = 0;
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
						if (tallennetut.containsKey(oviid)) {
							// Pakkaaja valitsi t‰lle lavalle tietyt litterat
							lr.littera = yhdista(tallennetut.get(oviid), ", ");
						} else {
							// Ei valintaa -> koko rivin littera-kentt‰
							lr.littera = yhdista(pura_litterat(lue_littera(ovidoc)), ", ");
						}
						String leveys = stripNonDigits(ovidoc.getItemValueString("ovileveys"));
						String korkeus = stripNonDigits(ovidoc.getItemValueString("ovikorkeus"));
						lr.mitat = leveys + " x " + korkeus;
						korkein_ovi_mm = Math.max(korkein_ovi_mm, parseInt(korkeus));
						levein_ovi_mm = Math.max(levein_ovi_mm, parseInt(leveys));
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

			// Lavan pituus/korkeus ovien mukaan, jos lavadokumentissa ei ole arvoa (sama logiikka kuin l‰hetysluettelossa)
			if (parseInt(lavapituus) == 0 && korkein_ovi_mm > 0) {
				lavapituus = Integer.toString(korkein_ovi_mm / 10);
			}
			if (parseInt(lavakorkeus) == 0 && levein_ovi_mm > 0) {
				lavakorkeus = Integer.toString(levein_ovi_mm / 10);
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
			code.setFont(null); // pelkk‰ viivakoodi, UNID:n teksti‰ ei tarvitse n‰ytt‰‰
			Image barcode = code.createImageWithBarcode(cb, null, null);
			PdfPCell bc = new PdfPCell(barcode, true);
			bc.setBorder(Rectangle.NO_BORDER);
			bc.setHorizontalAlignment(Element.ALIGN_RIGHT);
			bc.setVerticalAlignment(Element.ALIGN_TOP);
			bc.setPadding(6);
			ylaosa.addCell(bc);
			pdfdoc.add(ylaosa);

			// Merkki isolla koko sivun leveydelle, jotta trukkikuski n‰kee sen kauempaa.
			// Fonttikoko skaalataan tekstin pituuden mukaan (voi olla 40-50 merkki‰).
			String merkki_iso = "";
			if (tilaukset.size() > 0) {
				merkki_iso = tilaukset.values().iterator().next().getItemValueString("merkki").trim();
			}
			if (!"".equals(merkki_iso)) {
				float merkkikoko;
				int pituus = merkki_iso.length();
				if (pituus <= 15) {
					merkkikoko = 40f;
				} else if (pituus <= 30) {
					merkkikoko = 30f;
				} else {
					merkkikoko = 24f;
				}
				PdfPTable merkkilohko = new PdfPTable(1);
				merkkilohko.setWidthPercentage(100);
				merkkilohko.setSpacingBefore(10);
				PdfPCell mc = new PdfPCell(new Paragraph(merkki_iso, new Font(Font.HELVETICA, merkkikoko, Font.BOLD)));
				mc.setBorderWidth(2f);
				mc.setPadding(10);
				merkkilohko.addCell(mc);
				pdfdoc.add(merkkilohko);
			}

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
				lavalohko.addCell(txt("Lis‰tiedot: " + lisatiedot, f_n));
			}
			c = new PdfPCell(lavalohko);
			c.setBorder(Rectangle.NO_BORDER);
			tiedot.addCell(c);

			PdfPTable toimituslohko = new PdfPTable(1);
			toimituslohko.getDefaultCell().setBorder(Rectangle.NO_BORDER);
			if (tilaukset.size() > 0) {
				// Toimitusosoite ensimm‰isen tilauksen mukaan (yleens‰ sama lavalla)
				Document t = tilaukset.values().iterator().next();
				toimituslohko.addCell(txt("Toimitus", f_h));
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

			// Sis‰ltˆtaulukko
			PdfPTable sis = new PdfPTable(6);
			sis.setWidthPercentage(100);
			sis.setWidths(new float[] { 1.3f, 0.8f, 1.4f, 3.4f, 1.6f, 1.2f });
			sis.setHeaderRows(1);
			lisaa_otsikkosolu(sis, "Tilaus", f_h);
			lisaa_otsikkosolu(sis, "Rivi", f_h);
			lisaa_otsikkosolu(sis, "Littera", f_h);
			lisaa_otsikkosolu(sis, "Tuote", f_h);
			lisaa_otsikkosolu(sis, "Mitat (mm)", f_h);
			lisaa_otsikkosolu(sis, "Lavalla / til.", f_h);

			int yhteensa = 0;
			for (Lavarivi lr : rivit.values()) {
				lisaa_solu(sis, lr.tilausnumero, f_n);
				lisaa_solu(sis, lr.rivi, f_n);
				lisaa_solu(sis, lr.littera, f_n);
				lisaa_solu(sis, lr.tuote, f_n);
				lisaa_solu(sis, lr.mitat, f_n);
				lisaa_solu(sis, lr.kpl_lavalla + " / " + lr.kpl_tilattu, f_n);
				yhteensa += lr.kpl_lavalla;
			}
			pdfdoc.add(sis);

			Paragraph summa = new Paragraph("Lavalla yhteens‰ " + yhteensa + " kpl", f_big);
			summa.setSpacingBefore(12);
			pdfdoc.add(summa);

			Paragraph foot = new Paragraph("Edux-ovet Oy ∑ V‰likyl‰ntie 541, 85500 Nivala ∑ www.edux.fi ∑ Tulostettu " + sdf.format(Calendar.getInstance().getTime()), f_small);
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

	// ==================================================================
	//  LITTERA-VALINTA (Lavalappu_valinta.xsp)
	// ==================================================================

	/**
	 * Hakee lavan ovirivit valintasivua varten. Jokaiselle riville:
	 *  - kaikki litterat rivin Littera-kent‰st‰ (pilkulla eroteltuna)
	 *  - litterat jotka on jo valittu saman rivin muille lavoille
	 *  - esivalinta: t‰lle lavalle aiemmin tallennetut, tai jos ei ole,
	 *    ensimm‰iset vapaat litterat lavalla olevan kappalem‰‰r‰n verran.
	 */
	public static List<Lavalappu_valintarivi> hae_valintarivit(String lavaid) {
		List<Lavalappu_valintarivi> tulos = new ArrayList<Lavalappu_valintarivi>();
		FacesContext fc = FacesContext.getCurrentInstance();
		Session session = (Session) fc.getApplication().getVariableResolver().resolveVariable(fc, "session");
		Database omadb = (Database) fc.getApplication().getVariableResolver().resolveVariable(fc, "database");
		Database db_tuotanto = null;
		Database db_ovihallinta = null;
		View view_sij_lava = null;
		View view_sij_ovi = null;
		View view_ovet = null;
		View view_tilaukset = null;
		View view_talomallit = null;
		Document lavadoc = null;
		DocumentCollection dc = null;
		Document sd = null;
		Document sd_next = null;
		try {
			if (lavaid == null || "".equals(lavaid.trim())) {
				return tulos;
			}
			db_tuotanto = avaa_tuotanto(session, omadb);
			db_ovihallinta = session.getDatabase("", "edux/ovihallinta.nsf");
			lavadoc = db_tuotanto.getDocumentByUNID(lavaid);
			if (lavadoc == null) {
				return tulos;
			}
			Map<String, List<String>> tallennetut = lue_tallennetut_litterat(lavadoc);

			view_sij_lava = db_tuotanto.getView("lavasijoitusbylavaid");
			view_sij_lava.setAutoUpdate(false);
			view_sij_ovi = db_tuotanto.getView("lavasijoitusbyoviid");
			view_sij_ovi.refresh();
			view_sij_ovi.setAutoUpdate(false);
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

			Map<String, Lavalappu_valintarivi> rivit = new LinkedHashMap<String, Lavalappu_valintarivi>();
			dc = view_sij_lava.getAllDocumentsByKey(lavaid, true);
			sd = dc.getFirstDocument();
			while (sd != null) {
				String oviid = sd.getItemValueString("oviid");
				int kpl = sd.getItemValueInteger("kpl");
				Lavalappu_valintarivi vr = rivit.get(oviid);
				if (vr == null) {
					vr = new Lavalappu_valintarivi();
					vr.setOviid(oviid);
					Document ovidoc = view_ovet.getDocumentByKey(oviid, true);
					if (ovidoc != null) {
						int nro = ovidoc.getItemValueInteger("nro");
						vr.setRivi((nro < 10 ? "0" : "") + nro);
						vr.setKpl_tilattu(ovidoc.getItemValueInteger("kpl"));
						vr.setMitat(stripNonDigits(ovidoc.getItemValueString("ovileveys")) + " x "
								+ stripNonDigits(ovidoc.getItemValueString("ovikorkeus")));
						vr.setTuote(hae_ovimallin_nimi(view_talomallit, ovidoc.getItemValueString("ovimalli")));
						vr.setLitterat(pura_litterat(lue_littera(ovidoc)));
						Document tilausdoc = view_tilaukset.getDocumentByKey(ovidoc.getItemValueString("tilausid"), true);
						if (tilausdoc != null) {
							vr.setTilausnumero(tilausdoc.getItemValueString("tilausnumero"));
							tilausdoc.recycle();
						}
						ovidoc.recycle();
					} else {
						vr.setTuote("Tuntematon ovi (" + oviid + ")");
					}
					rivit.put(oviid, vr);
				}
				vr.setKpl_lavalla(vr.getKpl_lavalla() + kpl);

				sd_next = dc.getNextDocument(sd);
				sd.recycle();
				sd = sd_next;
			}

			for (Lavalappu_valintarivi vr : rivit.values()) {
				List<String> muilla = hae_muiden_lavojen_litterat(db_tuotanto, view_sij_ovi, vr.getOviid(), lavaid);
				vr.setMuilla_lavoilla(muilla);

				List<String> valitut;
				if (tallennetut.containsKey(vr.getOviid())) {
					// T‰lle lavalle on jo aiemmin valittu -> n‰ytet‰‰n sama valinta
					valitut = tallennetut.get(vr.getOviid());
				} else {
					// Esivalinta: vapaat litterat (ei muilla lavoilla) lavan kappalem‰‰r‰n verran
					valitut = new ArrayList<String>();
					for (String l : vr.getLitterat()) {
						if (valitut.size() >= vr.getKpl_lavalla()) {
							break;
						}
						if (!muilla.contains(l)) {
							valitut.add(l);
						}
					}
				}
				vr.setValitut(valitut.toArray(new String[valitut.size()]));
				tulos.add(vr);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		recycle(sd, sd_next, dc, lavadoc, view_sij_lava, view_sij_ovi, view_ovet, view_tilaukset, view_talomallit, db_ovihallinta, db_tuotanto);
		return tulos;
	}

	/**
	 * Tallentaa valintasivun valinnat lava-dokumentille.
	 * Vain rivit, joilla on litteroita, tallennetaan. Tyhj‰ valinta tallennetaan
	 * muodossa "oviid|", jotta tulosteella ei n‰ytet‰ rivin kaikkia litteroita.
	 */
	public static boolean tallenna_valinnat(String lavaid, List<Lavalappu_valintarivi> rivit) {
		FacesContext fc = FacesContext.getCurrentInstance();
		Session session = (Session) fc.getApplication().getVariableResolver().resolveVariable(fc, "session");
		Database omadb = (Database) fc.getApplication().getVariableResolver().resolveVariable(fc, "database");
		Database db_tuotanto = null;
		Document lavadoc = null;
		boolean ok = false;
		try {
			db_tuotanto = avaa_tuotanto(session, omadb);
			lavadoc = db_tuotanto.getDocumentByUNID(lavaid);
			if (lavadoc != null) {
				Vector<String> arvot = new Vector<String>();
				for (Lavalappu_valintarivi vr : rivit) {
					if (!vr.isOnLitteroita()) {
						continue;
					}
					String[] valitut = vr.getValitut();
					if (valitut == null || valitut.length == 0) {
						arvot.add(vr.getOviid() + "|");
					} else {
						// S‰ilytet‰‰n Littera-kent‰n j‰rjestys
						for (String l : vr.getLitterat()) {
							for (String v : valitut) {
								if (l.equals(v)) {
									arvot.add(vr.getOviid() + "|" + l);
									break;
								}
							}
						}
					}
				}
				if (arvot.isEmpty()) {
					lavadoc.removeItem(ITEM_LITTERAT);
				} else {
					lavadoc.replaceItemValue(ITEM_LITTERAT, arvot);
				}
				lavadoc.replaceItemValue("lavalappu_litterat_muokkaaja", session.getEffectiveUserName());
				ok = lavadoc.save(true, false);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		recycle(lavadoc, db_tuotanto);
		return ok;
	}

	/** Saman ovirivin muille (voimassa oleville) lavoille tallennetut litterat */
	private static List<String> hae_muiden_lavojen_litterat(Database db_tuotanto, View view_sij_ovi,
			String oviid, String oma_lavaid) {
		List<String> muut = new ArrayList<String>();
		Set<String> kasitellyt = new HashSet<String>();
		DocumentCollection dc = null;
		Document d = null;
		Document d_next = null;
		try {
			dc = view_sij_ovi.getAllDocumentsByKey(oviid, true);
			d = dc.getFirstDocument();
			while (d != null) {
				String lava = d.getItemValueString("lava");
				if (!"".equals(lava) && !lava.equals(oma_lavaid) && kasitellyt.add(lava)) {
					Document toinen = null;
					try {
						toinen = db_tuotanto.getDocumentByUNID(lava);
					} catch (Exception e) {
						toinen = null;
					}
					if (toinen != null) {
						// Poistetut lavat (form = "poisto") eiv‰t varaa litteroita
						if ("lava".equalsIgnoreCase(toinen.getItemValueString("form"))) {
							List<String> l = lue_tallennetut_litterat(toinen).get(oviid);
							if (l != null) {
								for (String s : l) {
									if (!muut.contains(s)) {
										muut.add(s);
									}
								}
							}
						}
						toinen.recycle();
					}
				}
				d_next = dc.getNextDocument(d);
				d.recycle();
				d = d_next;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		recycle(d, d_next, dc);
		return muut;
	}

	/** Lukee lava-dokumentilta "oviid|littera" -arvot -> oviid -> litterat */
	private static Map<String, List<String>> lue_tallennetut_litterat(Document lavadoc) {
		Map<String, List<String>> m = new LinkedHashMap<String, List<String>>();
		try {
			Vector<?> v = lavadoc.getItemValue(ITEM_LITTERAT);
			for (Object o : v) {
				String s = String.valueOf(o);
				int i = s.indexOf('|');
				if (i < 0) {
					continue;
				}
				String oviid = s.substring(0, i);
				String lit = s.substring(i + 1).trim();
				List<String> l = m.get(oviid);
				if (l == null) {
					l = new ArrayList<String>();
					m.put(oviid, l);
				}
				if (!"".equals(lit)) {
					l.add(lit);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return m;
	}

	/** Littera-kentt‰ merkkijonona (kest‰‰ myˆs moniarvokent‰n) */
	private static String lue_littera(Document ovidoc) {
		try {
			Vector<?> v = ovidoc.getItemValue("littera");
			StringBuilder sb = new StringBuilder();
			for (Object o : v) {
				String s = String.valueOf(o).trim();
				if (!"".equals(s)) {
					if (sb.length() > 0) sb.append(",");
					sb.append(s);
				}
			}
			return sb.toString();
		} catch (Exception e) {
			return "";
		}
	}

	/** "A1, A2;A3\nA4" -> [A1, A2, A3, A4] */
	public static List<String> pura_litterat(String teksti) {
		List<String> l = new ArrayList<String>();
		if (teksti == null) {
			return l;
		}
		for (String osa : teksti.split("[,;\\r\\n]+")) {
			String t = osa.trim();
			if (!"".equals(t)) {
				l.add(t);
			}
		}
		return l;
	}

	private static Database avaa_tuotanto(Session session, Database omadb) throws Exception {
		String oma_tiedosto = omadb.getFilePath().toLowerCase();
		if (oma_tiedosto.contains("testi") || oma_tiedosto.contains("template")) {
			return session.getDatabase("", "tuotannon_template.nsf");
		}
		return session.getDatabase("", "edux/tuotanto.nsf");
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
				// frmTalomalli: mallin nimi on Talomalli-kent‰ss‰ ("Nimi" sis‰lt‰‰ tekniset arvot)
				String nimi = d.getItemValueString("Talomalli");
				if ("".equals(nimi.trim())) {
					nimi = d.getItemValueString("Nimi");
				}
				d.recycle();
				return siivoa_mallinimi(nimi);
			}
		} catch (Exception e) {
			// ei kaadeta tulostetta nimen puuttumiseen
		}
		return "";
	}

	/**
	 * Poistaa mallinimest‰ sulkeissa olevat tekniset arvot
	 * (U-arvo, Gg-arvo, ‰‰nieristys jne.) ñ lavalappuun vain mallinimi.
	 */
	private static String siivoa_mallinimi(String nimi) {
		if (nimi == null) {
			return "";
		}
		int i = nimi.indexOf('(');
		if (i > -1) {
			nimi = nimi.substring(0, i);
		}
		return nimi.trim();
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

	private static int parseInt(String s) {
		try {
			return Integer.parseInt(stripNonDigits(s));
		} catch (Exception e) {
			return 0;
		}
	}

	public static String format1(Double arvo) {
		return new DecimalFormat("#.###").format(arvo);
	}
}