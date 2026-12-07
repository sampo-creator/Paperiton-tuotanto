package fi.edux;

import java.io.IOException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.TreeMap;
import java.util.Vector;

import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletResponse;

import lotus.domino.Database;
import lotus.domino.Session;
import lotus.domino.View;

import testipackage.Ovi2;
import testipackage.ENUMS.KATISYYS;
import testipackage.ENUMS.PARIOVITIETO;

import com.lowagie.text.Cell;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.Barcode128;
import com.lowagie.text.pdf.Barcode39;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.sentatel.notesorm.Basics;

public class Liite_pakettitarrat_PDF {

	public static void tulosta_norjan_tarra(Vector<Ovi2> tilatut_ovet) {
		tulosta_norjan_tarra(tilatut_ovet, false);
	}

	public static void tulosta_norjan_tarra(Vector<Ovi2> tilatut_ovet,
			boolean pieni) {
		try {

			Basics perus = new Basics();
			Session session = perus.getSession();

			Database db_ovihallinta = TietokantaKasittelyCustom.hae_db();
			View kaannokset_view = db_ovihallinta.getView("(kaannoshaku)");
			Kaannos kaannos = new Kaannos(kaannokset_view, "no");
			Image logo = Liite_kokoonpanoluettelo_PDF.getImage_2(session, 200,
					200, "harmonie_BLACK");

			Runtime rt = Runtime.getRuntime();
			long free_mem = 0;
			free_mem = rt.freeMemory();

			FacesContext facesContext = FacesContext.getCurrentInstance();
			// Set response header values
			HttpServletResponse response = (HttpServletResponse) facesContext
					.getExternalContext().getResponse();
			response.setHeader("Cache-Control", "no-cache");
			response.setDateHeader("Expires", -1);
			response.setContentType("application/pdf");
			String filename = "merkelapp_"
					+ Liite_kokoonpanoluettelo_PDF
							.hae_tilaussarja_tiivis(tilatut_ovet);
			response.setHeader("Content-Disposition", "attachment; filename=\""
					+ filename + ".pdf\"");
			com.lowagie.text.Document pdfdoc = new com.lowagie.text.Document(
					PageSize.A4.rotate(), 0, 0, 0, 0);
			Font font1 = new com.lowagie.text.Font(1, 24, Font.BOLD);
			Font font2 = new com.lowagie.text.Font(1, 24, Font.BOLD);
			PdfWriter writer = com.lowagie.text.pdf.PdfWriter.getInstance(
					pdfdoc, response.getOutputStream());

			pdfdoc.open();
			pdfdoc.addCreationDate();
			pdfdoc.addTitle(kaannos.hae("Pakettitarrat"));
			pdfdoc.addCreator("Edux-ovet Oy");
			PdfContentByte canvas = writer.getDirectContent();

			// PdfPTable table_main = luo_taulukko_main1_norja(10, 10);
			// int laskuri = 0;
			int laskuri2 = 1;
			int sivulaskuri = -1;
			PdfPTable table_main = null;

			int laskuri3 = 0;
			int ovia_yhteensa = 0;
			for (Ovi2 ovi : tilatut_ovet) {
				int kpl = (int) ovi.getDokumentin_kentat().get("kpl")
						.getDoubleValue();
				ovia_yhteensa += kpl * 2;
			}

			for (Ovi2 ovi : tilatut_ovet) {

				String barcode = ovi.getDokumentin_kentat().get("viivakoodi")
						.getStringValue();
				int kpl = (int) ovi.getDokumentin_kentat().get("kpl")
						.getDoubleValue();
				kpl = kpl * 2;// m‰‰r‰ tuplattu 22.03.2022, tarrat molemmille
								// puolin
				double ovileveys = ovi.getDokumentin_kentat().get("ovileveys")
						.getDoubleValue();
				double ovikorkeus = ovi.getDokumentin_kentat()
						.get("ovikorkeus").getDoubleValue();
				ovileveys = (ovileveys + 10) / 10;
				ovikorkeus = (ovikorkeus + 10) / 10;
				String karmimitat = Formatointi.format4(ovileveys) + "X"
						+ Formatointi.format4(ovikorkeus);

				String ovimalli = ovi.getDokumenttiin_kuulumattomat_kentat()
						.get("ovimalli").getStringValue();
				String lasitus = ovi.getDokumenttiin_kuulumattomat_kentat()
						.get("lasitus").getStringValue();
				lasitus = kaanna_lasitus(lasitus);
				String merkki = ovi.getDokumentin_kentat().get("merkki")
						.getStringValue();
				
				String tilausnumero_vienti = ovi.getDokumentin_kentat().get(
						"oventilausnumero_vienti").getStringValue();

				HashMap<String, String> varit = Apufunktiot
						.aseta_pintakasittelyvarit(ovi, false);
				String ulkovari = varit.get("ulkovari");
				String sisavari = varit.get("sisavari");
				ulkovari = kaannos.hae(ulkovari);
				sisavari = kaannos.hae(sisavari);
				String varikuvaus = ulkovari;
				String katisyys = "-";
				if (KATISYYS.OIKEA.equals(ovi.getOvikatisyys())) {
					katisyys = "H";
				}
				if (KATISYYS.VASEN.equals(ovi.getOvikatisyys())) {
					katisyys = "V";
				}
				for (int i = 1; i <= kpl; ++i) {

					PdfPTable table_main2 = luo_taulukko_main2(10, 10);
					PdfPCell cell = new PdfPCell();
					cell.setBorder(PdfPCell.NO_BORDER);
					cell.addElement(new Paragraph(" "));
					cell.setFixedHeight(25);
					cell.setPaddingRight(0);
					cell.setRight(0);
					table_main2.addCell(cell);

					if (logo != null) {
						logo.scaleToFit(100, 80);
						logo.setAlignment(Element.ALIGN_RIGHT);
						cell = new PdfPCell();
						cell.addElement(logo);
						cell.setBorder(PdfPCell.NO_BORDER);
						cell.setFixedHeight(60);
						table_main2.addCell(cell);
						table_main2.completeRow();
					}
					PdfPTable table2 = luo_taulukko2_norway(0, 0);
					table2.addCell(Apufunktiot.txt(ovimalli.toUpperCase() + " "
							+ karmimitat.toUpperCase() + " "
							+ katisyys.toUpperCase(), font1));
					table2.completeRow();

					table2.addCell(Apufunktiot.txt(varikuvaus.toUpperCase(),
							font1));

					if (!"".equals(lasitus)) {
						cell = new PdfPCell();
						cell.setBorder(PdfPCell.NO_BORDER);
						cell.addElement(new Paragraph(lasitus));
						cell.setFixedHeight(85);
						table2.addCell(cell);
						table2.completeRow();
					} else {
						cell = new PdfPCell();
						cell.setBorder(PdfPCell.NO_BORDER);
						cell.addElement(new Paragraph(" "));
						cell.setFixedHeight(85);
						table2.addCell(cell);
						table2.completeRow();
					}
					if ("".equals(tilausnumero_vienti.trim())) {
						merkki = ovi.getDokumentin_kentat().get("merkki")
								.getStringValue();
						table2.addCell(Apufunktiot.txt(merkki, font2));
					} else {
						table2.addCell(Apufunktiot.txt(tilausnumero_vienti,
								font2));
					}
					
					

					Image barcodeimage = Liite_MYSQL_tarrat.create_image(
							canvas, barcode);
					barcodeimage.scaleToFit(50, 30);

					int poikkeama_y = 0;
					int poikkeama_x = 0;
					boolean sivun_viimeinen = false;

					if (laskuri2 == 1) {
						table_main = luo_taulukko_main1_norja(10, 10);
						sivulaskuri += 1;
						poikkeama_y = 300;
						poikkeama_x = 0;
					}
					if (laskuri2 == 2) {
						poikkeama_y = 300;
						poikkeama_x = 420;
					}
					if (laskuri2 == 3) {
						poikkeama_y = 0;
						poikkeama_x = 0;
					}
					if (laskuri2 == 4) {
						poikkeama_y = 0;
						poikkeama_x = 420;
						laskuri2 = 0;
						sivun_viimeinen = true;
					}
					laskuri2++;
					laskuri3++;
					// ++laskuri;
					canvas.addImage(barcodeimage, 120, 0, 0, 40,
							220 + poikkeama_x, 95 + poikkeama_y);

					table_main2.addCell(table2);

					PdfPCell main_cell = new PdfPCell();
					main_cell.addElement(table_main2);
					main_cell.setFixedHeight(PageSize.A4.getWidth() / 2);

					table_main.addCell(main_cell);
					if (sivun_viimeinen || ovia_yhteensa == laskuri3) {
						table_main.completeRow();
						pdfdoc.add(table_main);
						pdfdoc.newPage();
					}
				}
			}

			// VALMIS
			// printtaa("vaihe5");
			pdfdoc.close();
			writer.close();
			// printtaa("vaihe6");
			facesContext.responseComplete();
			// printtaa("vaihe7");

			free_mem = rt.freeMemory();

			Basics.incinerate(kaannokset_view, db_ovihallinta);
		}

		catch (Exception e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
	}

	private static String kaanna_lasitus(String lasitus) {
		if (lasitus.toLowerCase().contains("kirkas")) {
			return "Glass: Klart";
		}
		if (lasitus.toLowerCase().contains("harmaa")) {
			return "Glass: Sotet";
		}
		if (lasitus.toLowerCase().contains("satiini")) {
			return "Glass: Frostet";
		}
		if (lasitus.toLowerCase().contains("stippoloyte")) {
			return "Glass: Listral";
		}
		if (lasitus.toLowerCase().contains("cotswold")) {
			return "Glass: Cotswold";
		}
		return "Glass: " + lasitus;
	}

	public static void tulosta_norjan_tarra_pieni(Vector<Ovi2> tilatut_ovet) {
		try {

			Basics perus = new Basics();
			Session session = perus.getSession();

			Database db_ovihallinta = TietokantaKasittelyCustom.hae_db();
			View kaannokset_view = db_ovihallinta.getView("(kaannoshaku)");
			Kaannos kaannos = new Kaannos(kaannokset_view, "no");
			int kokokerroin = 1;
			Image logo = Liite_kokoonpanoluettelo_PDF.getImage_2(session,
					kokokerroin * 200, kokokerroin * 200, "harmonie_BLACK");

			Runtime rt = Runtime.getRuntime();
			long free_mem = 0;
			free_mem = rt.freeMemory();

			FacesContext facesContext = FacesContext.getCurrentInstance();
			// Set response header values
			HttpServletResponse response = (HttpServletResponse) facesContext
					.getExternalContext().getResponse();
			response.setHeader("Cache-Control", "no-cache");
			response.setDateHeader("Expires", -1);
			response.setContentType("application/pdf");
			String filename = "merkelapp_"
					+ Liite_kokoonpanoluettelo_PDF
							.hae_tilaussarja_tiivis(tilatut_ovet);
			response.setHeader("Content-Disposition", "attachment; filename=\""
					+ filename + ".pdf\"");

			// Rectangle pagesize = new Rectangle(600, 900);
			// com.lowagie.text.Document pdfdoc = new com.lowagie.text.Document(
			// pagesize.rotate(), 0, 0, 0, 0);
			com.lowagie.text.Document pdfdoc = new com.lowagie.text.Document(
					PageSize.A6.rotate(), 0, 0, 0, 0);
			Font font1 = new com.lowagie.text.Font(1, 24 * kokokerroin,
					Font.BOLD);
			Font font2 = new com.lowagie.text.Font(1, 24 * kokokerroin,
					Font.BOLD);
			PdfWriter writer = com.lowagie.text.pdf.PdfWriter.getInstance(
					pdfdoc, response.getOutputStream());

			pdfdoc.open();
			pdfdoc.addCreationDate();
			pdfdoc.addTitle(kaannos.hae("Pakettitarrat"));
			pdfdoc.addCreator("Edux-ovet Oy");
			PdfContentByte canvas = writer.getDirectContent();

			int laskuri = 0;
			for (Ovi2 ovi : tilatut_ovet) {

				String barcode = ovi.getDokumentin_kentat().get("viivakoodi")
						.getStringValue();
				int kpl = (int) ovi.getDokumentin_kentat().get("kpl")
						.getDoubleValue();
				kpl = kpl * 2;// m‰‰r‰ tuplattu 22.03.2022, tarrat molemmille
								// puolin
				double ovileveys = ovi.getDokumentin_kentat().get("ovileveys")
						.getDoubleValue();
				double ovikorkeus = ovi.getDokumentin_kentat()
						.get("ovikorkeus").getDoubleValue();
				ovileveys = (ovileveys + 10) / 10;
				ovikorkeus = (ovikorkeus + 10) / 10;
				String karmimitat = Formatointi.format4(ovileveys) + "X"
						+ Formatointi.format4(ovikorkeus);

				String ovimalli = ovi.getDokumenttiin_kuulumattomat_kentat()
						.get("ovimalli").getStringValue();
				String merkki = ovi.getDokumentin_kentat().get("merkki")
						.getStringValue();
				String tilausnumero_vienti = ovi.getDokumentin_kentat().get(
						"oventilausnumero_vienti").getStringValue();

				HashMap<String, String> varit = Apufunktiot
						.aseta_pintakasittelyvarit(ovi, false);
				String ulkovari = varit.get("ulkovari");
				String sisavari = varit.get("sisavari");
				
				ulkovari = kaannos.hae(ulkovari);
				sisavari = kaannos.hae(sisavari);
				
				String varikuvaus = ulkovari;
				String katisyys = "-";
				if (KATISYYS.OIKEA.equals(ovi.getOvikatisyys())) {
					katisyys = "H";
				}
				if (KATISYYS.VASEN.equals(ovi.getOvikatisyys())) {
					katisyys = "V";
				}
				for (int i = 1; i <= kpl; ++i) {

					PdfPTable table_main2 = luo_taulukko_main2(10, 10);
					PdfPCell cell = new PdfPCell();
					cell.setBorder(PdfPCell.NO_BORDER);
					cell.addElement(new Paragraph(" "));
					cell.setFixedHeight(25 * kokokerroin);
					cell.setPaddingRight(0);
					cell.setRight(0);
					table_main2.addCell(cell);

					if (logo != null) {
						logo.scaleToFit(100 * kokokerroin, 80 * kokokerroin);
						logo.setAlignment(Element.ALIGN_RIGHT);
						cell = new PdfPCell();
						cell.addElement(logo);
						cell.setBorder(PdfPCell.NO_BORDER);
						cell.setFixedHeight(60 * kokokerroin);
						table_main2.addCell(cell);
						table_main2.completeRow();
					}
					PdfPTable table2 = luo_taulukko2_norway(0, 0);
					table2.addCell(Apufunktiot.txt(ovimalli.toUpperCase() + " "
							+ karmimitat.toUpperCase() + " "
							+ katisyys.toUpperCase(), font1));
					table2.completeRow();

					table2.addCell(Apufunktiot.txt(varikuvaus.toUpperCase(),
							font1));
					String lasitus = ovi.getDokumenttiin_kuulumattomat_kentat()
							.get("lasitus").getStringValue();
					lasitus = kaanna_lasitus(lasitus);

					if (!"".equals(lasitus)) {
						cell = new PdfPCell();
						cell.setBorder(PdfPCell.NO_BORDER);
						cell.addElement(new Paragraph(lasitus));
						cell.setFixedHeight(85);
						table2.addCell(cell);
						table2.completeRow();
					} else {
						cell = new PdfPCell();
						cell.setBorder(PdfPCell.NO_BORDER);
						cell.addElement(new Paragraph(" "));
						cell.setFixedHeight(85);
						table2.addCell(cell);
						table2.completeRow();
					}
					// cell = new PdfPCell();
					// cell.setBorder(PdfPCell.NO_BORDER);
					// cell.addElement(new Paragraph(" "));
					// cell.setFixedHeight(85 * kokokerroin);
					// table2.addCell(cell);
					// table2.completeRow();

					if ("".equals(tilausnumero_vienti.trim())) {
						merkki = ovi.getDokumentin_kentat().get("merkki")
								.getStringValue();
						table2.addCell(Apufunktiot.txt(merkki, font2));
					} else {
						table2.addCell(Apufunktiot.txt(tilausnumero_vienti,
								font2));
					}
					table_main2.addCell(table2);

					Image barcodeimage = Liite_MYSQL_tarrat.create_image(
							canvas, barcode);
					canvas.addImage(barcodeimage, 135, 0, 0, 45, 220, 95);
					pdfdoc.add(table_main2);
					pdfdoc.newPage();
				}
				++laskuri;
			}

			// VALMIS
			// printtaa("vaihe5");
			pdfdoc.close();
			writer.close();
			// printtaa("vaihe6");
			facesContext.responseComplete();
			// printtaa("vaihe7");

			free_mem = rt.freeMemory();

			Basics.incinerate(kaannokset_view, db_ovihallinta);
		}

		catch (Exception e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
	}

	public static void tulosta(Vector<Ovi2> tilatut_ovet, String kieli) {
		tulosta(tilatut_ovet, kieli, false);
	}

	public static void tulosta_karmitarra(Vector<Ovi2> tilatut_ovet,
			String kieli) {
		tulosta_karmitarra(tilatut_ovet, kieli, false);
	}

	public static void tulosta_karmitarra_pieni(List<Ovi2> tilatut_ovet,
			String language) {
		tulosta_karmitarra_pieni(true, tilatut_ovet, language);
	}

	public static PdfPCell createBarcode_iso(PdfContentByte canvas, String code)
			throws DocumentException, IOException {
		Barcode39 code39 = new Barcode39();
		code39.setBaseline(-1);
		code39.setSize(12);
		code39.setBarHeight(40f);
		code39.setX(1.6f);
		code39.setCode(code);
		// code128.setCodeType(Barcode39.);
		Image code128Image = code39.createImageWithBarcode(canvas, null, null);
		PdfPCell cell = new PdfPCell(code128Image);
		cell.setPaddingTop(10);
		cell.setBorder(Cell.NO_BORDER);
		cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
		cell.setHorizontalAlignment(Element.ALIGN_CENTER);
		return cell;
	}

//	public static PdfPCell createBarcode_iso(PdfContentByte canvas, String code)
//			throws DocumentException, IOException {
//		Barcode39 code39 = new Barcode39();
//		code39.setBaseline(-1);
//		code39.setSize(15);
//		code39.setBarHeight(60f);
//		code39.setX(2.0f);
//		code39.setCode(code);
//		// code128.setCodeType(Barcode39.);
//		Image code128Image = code39.createImageWithBarcode(canvas, null, null);
//		PdfPCell cell = new PdfPCell(code128Image);
//		cell.setPaddingTop(10);
//		cell.setBorder(Cell.NO_BORDER);
//		cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
//		cell.setHorizontalAlignment(Element.ALIGN_CENTER);
//		return cell;
//	}

	public static PdfPTable luo_taulukko_yksi_sarake2(int spacingafter,
			int spacingbefore) {
		PdfPTable table = new PdfPTable(1);
		try {
			float[] setti = new float[] { 1 };
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
			//table.getDefaultCell().setHorizontalAlignment(PdfPCell.ALIGN_LEFT);
			
			table.setTotalWidth((float) (200));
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

	public static PdfPTable luo_taulukko_yksi_sarake(int spacingafter,
			int spacingbefore) {
		PdfPTable table = new PdfPTable(1);
		try {
			float[] setti = new float[] { 1 };
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
			table.setTotalWidth((float) (600));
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

	public static PdfPTable luo_taulukko_kaksi_sarake(int spacingafter,
			int spacingbefore) {
		PdfPTable table = new PdfPTable(2);
		try {
			float[] setti = new float[] { 1, 1 };
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
			table.setTotalWidth((float) (400));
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

	public static PdfPTable create_double_cell(String text1, String text2,
			Font f) {

		PdfPTable wrapper = luo_taulukko_kaksi_sarake(0, 0);

		PdfPCell cell1 = new PdfPCell(new Phrase(text1, f));
		cell1.setPaddingLeft(15);
		cell1.setBorder(Cell.NO_BORDER);
		cell1.setHorizontalAlignment(Element.ALIGN_LEFT);
		PdfPCell cell2 = new PdfPCell(new Phrase(text2, f));
		cell2.setPaddingLeft(15);
		cell2.setBorder(Cell.NO_BORDER);
		cell2.setHorizontalAlignment(Element.ALIGN_RIGHT);

		wrapper.addCell(cell1);
		wrapper.addCell(cell2);
		return wrapper;
	}

	public static void tulosta_karmitarra_pieni2(List<Ovi2> ovet) {
		try {
			Runtime rt = Runtime.getRuntime();
			long free_mem = 0;
			free_mem = rt.freeMemory();
			FacesContext facesContext = FacesContext.getCurrentInstance();
			// Set response header values
			HttpServletResponse response = (HttpServletResponse) facesContext
					.getExternalContext().getResponse();
			response.setHeader("Cache-Control", "no-cache");
			response.setDateHeader("Expires", -1);
			response.setContentType("application/pdf");
			String filename = "tarrat_"
					+ Liite_kokoonpanoluettelo_PDF.hae_tilaussarja_tiivis(ovet);
			response.setHeader("Content-Disposition", "attachment; filename=\""
					+ filename + ".pdf\"");
//			Rectangle pagesize = new Rectangle(600, 180);
			Rectangle pagesize = new Rectangle(400, 120);
			com.lowagie.text.Document pdfdoc = new com.lowagie.text.Document(
					pagesize, 0, 0, 0, 0);
			PdfWriter writer = com.lowagie.text.pdf.PdfWriter.getInstance(
					pdfdoc, response.getOutputStream());
			pdfdoc.open();
			pdfdoc.addCreationDate();
			pdfdoc.addTitle("Tarrat");
			pdfdoc.addCreator("Edux-ovet Oy");
			PdfContentByte canvas = writer.getDirectContent();
//			Font font = FontFactory.getFont(FontFactory.TIMES_ROMAN, 20);
//			font.setStyle(Font.BOLD);
//			Font font_small = new com.lowagie.text.Font(Font.TIMES_ROMAN, 15,
//					Font.BOLD);
			Font font = FontFactory.getFont(FontFactory.TIMES_ROMAN, 10);
			font.setStyle(Font.BOLD);
			Font font_small = new com.lowagie.text.Font(Font.TIMES_ROMAN, 10,
					Font.BOLD);
			for (Ovi2 ovi : ovet) {

				String merkki = ovi.getDokumentin_kentat().get("merkki")
						.getStringValue();
				if ("".equals(merkki.trim())) {
					merkki = "Ei merkki‰";
				}
				merkki = limitText(merkki);
				String tilausnumero_vienti = ovi.getDokumentin_kentat().get(
						"oventilausnumero_vienti").getStringValue();
				String tilausnumero = ovi.getDokumentin_kentat().get(
						"tilausnumero").getStringValue();
				int rivi = (int) ovi.getDokumentin_kentat().get("nro")
						.getDoubleValue();
				String ovileveys = Formatointi.format4(ovi
						.getDokumentin_kentat().get("ovileveys")
						.getDoubleValue());
				String ovikorkeus = Formatointi.format4(ovi
						.getDokumentin_kentat().get("ovikorkeus")
						.getDoubleValue());
				String ovimalli = ovi.getDokumenttiin_kuulumattomat_kentat()
						.get("ovimalli").getStringValue();
				String ovirakenne = ovi.getDokumenttiin_kuulumattomat_kentat()
						.get("ovirakenne").getStringValue();
				String koko = ovileveys + "x" + ovikorkeus;
				String katisyys = ovi.getOvikatisyys().toString();

				String barcode = ovi.getDokumentin_kentat().get("viivakoodi")
						.getStringValue();
				
				String ovityyppi = ovi.getDokumentin_kentat().get("ovityyppi")
				.getStringValue();
				
				String vari = ovi.getDokumentin_kentat().get("vari")
				.getStringValue();
				String vari2 = ovi.getDokumentin_kentat().get("vari2")
				.getStringValue();
				
				String karmivari = ovi.getDokumentin_kentat().get("karmivari")
				.getStringValue();
				
				String karmivari2 = ovi.getDokumenttiin_kuulumattomat_kentat()
				.get("karmivari2").getStringValue();
				
				String karmivari3 = ovi.getDokumenttiin_kuulumattomat_kentat()
				.get("karmivari3").getStringValue();
				
				String kaksivari = ovi.getDokumenttiin_kuulumattomat_kentat()
				.get("kaksivari").getStringValue();
				
				String teknos2 = ovi.getDokumenttiin_kuulumattomat_kentat()
				.get("teknos2").getStringValue();
				
				String viilu = ovi.getDokumenttiin_kuulumattomat_kentat().get(
				"viilu").getStringValue();
				String viilu2 = ovi.getDokumenttiin_kuulumattomat_kentat().get(
				"viilu2").getStringValue();
				
				String ovireuna = ovi.getDokumenttiin_kuulumattomat_kentat().get(
				"ovireuna").getStringValue();
				String ovireuna_pinta = ovi.getDokumenttiin_kuulumattomat_kentat().get(
				"ovireuna_pinta").getStringValue();
				String ovireuna_vari = ovi.getDokumenttiin_kuulumattomat_kentat().get(
				"ovireuna_vari").getStringValue();
				
				String littera = ovi.getDokumenttiin_kuulumattomat_kentat()
				.get("littera").getStringValue();
				
				
				
				
				String viivakoodi_levike = ovi.getDokumentin_kentat().get(
						"viivakoodi_levike").getStringValue();
				PdfPCell barcodecell = createBarcode_iso(canvas, barcode);
				PdfPCell barcodecell_levike = createBarcode_iso(canvas,
						viivakoodi_levike);
				SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
				String pvm = sdf.format(Calendar.getInstance().getTime());
				HashMap<String, String> varit = Apufunktiot
						.aseta_pintakasittelyvarit(ovi, true);
				// String tilausnumero = ovi.getDokumentin_kentat().get(
				// "tilausnumero").getStringValue();
				// int rivi = (int) ovi.getDokumentin_kentat().get("nro")
				// .getDoubleValue();
				// String ovimalli = ovi.getDokumenttiin_kuulumattomat_kentat()
				// .get("ovimalli").getStringValue();
				// k‰yntiovi
				int karmisyvyys = (int) ovi
						.getDokumenttiin_kuulumattomat_kentat().get(
								"karmisyvyys").getDoubleValue();
				
				
				for (int j = 0; j < 2; ++j) {
					for (int i = 0; i < (int) ovi.getDokumentin_kentat().get(
							"kpl").getDoubleValue(); ++i) {
//						PdfPTable table = luo_taulukko_yksi_sarake(0, 0);
//						table.completeRow();
//						table.addCell(create_cell("---------------------", font_small));
//						table.addCell(create_double_cell(tilausnumero + "/"
//								+ rivi + "  " + ovimalli + " (KƒYNTIOVI)", pvm,
//								font));
//						pdfdoc.add(table);

						PdfPTable table = luo_taulukko_kaksi_sarake(0, 0);
						PdfPTable table2 = luo_taulukko_yksi_sarake2(0, 0);
						table2.addCell(create_cell(pvm,
								font));
						table2.addCell(create_cell(tilausnumero + "/"
								+ rivi + "  " + ovimalli + " (KƒYNTIOVI)",
								font));
						
						table2.addCell(barcodecell);
						table.addCell(table2);
						
						table2 = luo_taulukko_yksi_sarake2(0, 0);
						table2.addCell(create_cell(merkki, font_small));
						table2.addCell(create_cell(tilausnumero + "/" + rivi,
								font_small));
						table2.addCell(create_cell("Karmisyvyys: "
								+ Integer.toString(karmisyvyys), font_small));
						//table2.addCell(create_cell("karmiv‰ri: " + karmivari,
							//	font_small));
						//table2.addCell(create_cell("ulkov‰ri: "
							//	+ varit.get("ulkovari"), font_small));
						//table2.addCell(create_cell("sis‰v‰ri: "
							//	+ varit.get("sisavari"), font_small));
						
						//if (!"".equals(karmivari)|| !"".equals(karmivari2)) {
							//table2.addCell(create_cell("Karmiv‰ri: "
								//	+ karmivari, font_small));
						//}
						
						if (!"".equals(karmivari)) {
							table2.addCell(create_cell("Karmin v‰ri: "
									+ "Valkoinen", font_small));
						}
						
						if (!"".equals(karmivari2)&& "".equals(karmivari)&& "".equals(viilu)) {
							table2.addCell(create_cell("Karmin v‰ri: "
									+ karmivari2 + " " + viilu , font_small));
						}
						
						if (!"".equals(karmivari2)&& "".equals(karmivari)&& !"".equals(viilu)) {
							table2.addCell(create_cell("Karmin v‰ri: "
									+ karmivari2 , font_small));
							/*table2.addCell(create_cell("Viilu: "
									+ varit.get("ulkovari") + " " + viilu , font_small));*/
						}
						
						
			
						
						
						
						
						
						
						
						if ("".equals(karmivari) && "".equals(karmivari2)&& "Alumiinipintaiset".equals(ovityyppi)) {
							table2.addCell(create_cell("Sis‰v‰ri: "
									+ varit.get("sisavari"), font_small));
							if (!"".equals(vari)){
								table2.addCell(create_cell("Ulkov‰ri: "
										+ varit.get("ulkovari"), font_small));
								}
						}
						if ("".equals(karmivari) && "".equals(karmivari2)&& !"Alumiinipintaiset".equals(ovityyppi)) {
							table2.addCell(create_cell("Ulkov‰ri: "
									+ varit.get("ulkovari"), font_small));
							if (!"".equals(vari2)){
								table2.addCell(create_cell("Sis‰v‰ri: "
										+ varit.get("sisavari"), font_small));
								}
						}
						
						
						
						if (!"".equals(karmivari3)) {
							table2.addCell(create_cell("Karmin v‰ri(sp): "
									+ karmivari3, font_small));
						}
						
						if ("".equals(karmivari3)&& !"".equals(kaksivari)) {
							table2.addCell(create_cell("Sis‰v‰ri: "
									+ varit.get("sisavari"), font_small));
						}
						
						
						if ("".equals(karmivari3)&& !"".equals(teknos2)) {
							table2.addCell(create_cell("Sis‰v‰ri: "
									+ varit.get("sisavari"), font_small));
						}
						
						
						
						table2.addCell(create_cell("K‰tisyys: " + katisyys,
								font_small));
						/*table2.addCell(create_cell("Littera: " + littera,
								font_small));*/
						table.addCell(table2);
						table.completeRow();
						pdfdoc.add(table);

						pdfdoc.newPage();
					}
					// levike
					if (!"".equals(viivakoodi_levike)) {
						for (int i = 0; i < ovi.getDokumentin_kentat().get(
								"kpl").getDoubleValue(); ++i) {
							PdfPTable table = luo_taulukko_yksi_sarake(0, 0);
							table.completeRow();
							table.addCell(create_double_cell(tilausnumero + "/"
									+ rivi + "  " + ovimalli + " (LEVIKE)",
									pvm, font));
							table.addCell(barcodecell_levike);
							pdfdoc.add(table);
							pdfdoc.newPage();
						}
					}
				}
			}
			pdfdoc.close();
			facesContext.responseComplete();
			free_mem = rt.freeMemory();

		}

		catch (Exception e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
	}

	public static void tulosta_karmitarra_pieni(boolean tiedostonimi_laaja,
			List<Ovi2> tilatut_ovet, String language) {
		try {

			HashMap<String, String> eans = TietokantaKasittelyCustom.eansById();
			Basics perus = new Basics();
			Session session = perus.getSession();

			Database db_ovihallinta = TietokantaKasittelyCustom.hae_db();
			View kaannokset_view = db_ovihallinta.getView("(kaannoshaku)");
			Kaannos kaannos = new Kaannos(kaannokset_view, language);
			int kokokerroin = 1;
			Image logo = Liite_kokoonpanoluettelo_PDF.getImage_2(session,
					kokokerroin * 200, kokokerroin * 200, "harmonie_BLACK");

			Runtime rt = Runtime.getRuntime();
			long free_mem = 0;
			free_mem = rt.freeMemory();

			FacesContext facesContext = FacesContext.getCurrentInstance();
			// Set response header values
			HttpServletResponse response = (HttpServletResponse) facesContext
					.getExternalContext().getResponse();
			response.setHeader("Cache-Control", "no-cache");
			response.setDateHeader("Expires", -1);
			response.setContentType("application/pdf");
			String filename = "karmitarra.pdf";
			if (tiedostonimi_laaja) {
				filename = "karmitarra_"
						+ Liite_kokoonpanoluettelo_PDF
								.hae_tilaussarja_tiivis(tilatut_ovet);
				response.setHeader("Content-Disposition",
						"attachment; filename=\"" + filename + ".pdf\"");
			}

			// Rectangle pagesize = new Rectangle(600, 900);
			// com.lowagie.text.Document pdfdoc = new com.lowagie.text.Document(
			// pagesize.rotate(), 0, 0, 0, 0);
			com.lowagie.text.Document pdfdoc = new com.lowagie.text.Document(
					PageSize.A6.rotate(), 0, 0, 0, 0);
			Font font1 = new com.lowagie.text.Font(1, 24 * kokokerroin,
					Font.BOLD);
			Font font2 = new com.lowagie.text.Font(1, 24 * kokokerroin,
					Font.BOLD);
			PdfWriter writer = com.lowagie.text.pdf.PdfWriter.getInstance(
					pdfdoc, response.getOutputStream());

			pdfdoc.open();
			pdfdoc.addCreationDate();
			pdfdoc.addTitle(kaannos.hae("Karmitarrat"));
			pdfdoc.addCreator("Edux-ovet Oy");

			int laskuri = 0;
			PdfContentByte canvas = writer.getDirectContent();
			Font font_small = new com.lowagie.text.Font(Font.TIMES_ROMAN, 15,
					Font.BOLD);
			for (Ovi2 ovi : tilatut_ovet) {

				String ean_id = ovi.getDokumentin_kentat().get("ean")
						.getStringValue();
				String ean = "";
				if (eans.get(ean_id) != null) {
					ean = eans.get(ean_id);
				}
				String barcode = ovi.getDokumentin_kentat().get("viivakoodi")
						.getStringValue();
				PdfPCell barcodecell = createBarcode(canvas, barcode);
				HashMap<String, String> varit = Apufunktiot
						.aseta_pintakasittelyvarit(ovi, true);

				String viilu = ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"viilu").getStringValue();
				String viilu2 = ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"viilu2").getStringValue();
				String sisavari2 = ovi.getDokumenttiin_kuulumattomat_kentat().get(
				"vari2").getStringValue();
				String sisavari = varit.get("sisavari");
				String ulkovari = varit.get("ulkovari");

			/*	if (!"".equals(viilu)&& "".equals(viilu2)) {
					ulkovari = ulkovari + " (" + viilu + ")";
				}*/
				if (!"".equals(viilu)&& "".equals(viilu2) && "".equals(sisavari2)) {
					sisavari= ulkovari;
				}
				
				/*if (!"".equals(viilu)&& !"".equals(viilu2)) {
					ulkovari = ulkovari + " (" + viilu + " " + viilu2 +")";
				}*/
				if (!"".equals(viilu)&& !"".equals(viilu2) && "".equals(sisavari2)) {
					sisavari= ulkovari;
				}
				
				/*if (!"".equals(viilu2)) {
					sisavari = sisavari + " (" + viilu2 + ")";
				}*/

				double tulostemaara = (int) ovi.getDokumentin_kentat().get(
						"kpl").getDoubleValue();
				if (PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
					tulostemaara = tulostemaara * 2;
				}
				if (PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi
						.getPariovitieto())) {
					tulostemaara = tulostemaara * 2;
				}
				for (int i = 0; i < tulostemaara; ++i) {

					PdfPTable table = luo_taulukko_main2(10, 10);
					String yhteyshenkilo = ovi.getDokumentin_kentat().get(
							"yhteyshenkilo").getStringValue();
					if ("".equals(yhteyshenkilo.trim())) {
						yhteyshenkilo = "Ei yhteyshenkilˆ‰";
					}
					String merkki = ovi.getDokumentin_kentat().get("merkki")
							.getStringValue();
					if ("".equals(merkki.trim())) {
						merkki = "Ei merkki‰";
					}
					yhteyshenkilo = limitText(yhteyshenkilo);
					merkki = limitText(merkki);
					String tilausnumero = ovi.getDokumentin_kentat().get(
							"tilausnumero").getStringValue();
					String littera = ovi.getDokumentin_kentat().get(
					"littera").getStringValue();
					int rivi = (int) ovi.getDokumentin_kentat().get("nro")
							.getDoubleValue();
					String ovileveys = Formatointi.format4(ovi
							.getDokumentin_kentat().get("ovileveys")
							.getDoubleValue());
					String ovikorkeus = Formatointi.format4(ovi
							.getDokumentin_kentat().get("ovikorkeus")
							.getDoubleValue());
					String ovimalli = ovi
							.getDokumenttiin_kuulumattomat_kentat().get(
									"ovimalli").getStringValue();
					String ovirakenne = ovi
							.getDokumenttiin_kuulumattomat_kentat().get(
									"ovirakenne").getStringValue();
					String koko = ovileveys + "x" + ovikorkeus;
					String katisyys = ovi.getOvikatisyys().toString();
					SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
					String pvm = sdf.format(Calendar.getInstance().getTime());

					// PdfPTable table = Liite_MYSQL_tarrat
					// .luo_taulukko_kaksi_sarake2(0, 0);
					String karmitieto = "";
					if (ovi.hae_karmitieto_kokoonpanolappu().contains(
							"EI KARMIA")) {
						karmitieto = " (EI KARMIA)";
					}
					PdfPCell cell = create_cell(ovimalli + "," + ovirakenne
							+ ", " + tilausnumero + "/" + rivi + karmitieto,
							font_small);
				
					cell.setPaddingTop(5);
					table.addCell(cell);
					cell = create_cell(pvm, font_small);
					cell.setPaddingTop(5);
					table.addCell(cell);
					table.completeRow();
					table.addCell(create_cell(merkki, font_small));
					
					
					//30.1.2026 muutos Sampo 
					String yhteyshenkilo2 = ovi.getDokumentin_kentat().get(
					"yhteyshenkilo").getStringValue();
					if ("Klas1".equals(yhteyshenkilo2)|| "Ikoni Ikkuna Oy".equals(yhteyshenkilo2)) {
						table.completeRow();
						table.addCell(create_cell("Asiakas: " + yhteyshenkilo, font_small));
					}
					
					
					

					// Tilaussarja
					String tilaussarja = ovi
							.getDokumenttiin_kuulumattomat_kentat().get(
									"tilaussarja").getStringValue();
					cell = create_cell(tilaussarja, font_small);
					table.addCell(cell);

					table.completeRow();
					table.addCell(create_cell(koko + ", " + katisyys,
							font_small));
					table.completeRow();
					table.addCell(create_cell("SP: " + sisavari + ", UP: "
							+ ulkovari, font_small));
					table.completeRow();
					if (!"".equals(ean)) {
						table.addCell(create_cell("EAN: " + ean, font_small));
						table.completeRow();
					}
					Image barcodeimage = Liite_MYSQL_tarrat.create_image(
							canvas, barcode);
					// tarrakoko 100x30
					// canvas.addImage(barcodeimage, 120, 0, 0, 40, 420, 70);
					// tarrakoko 100x22
					// canvas.addImage(barcodeimage, 120, 0, 0, 40, 420, 30);
					// tarrakoko 100x22 paranneltu
					canvas.addImage(barcodeimage, 165, 0, 0, 55, 400, 15);
					if (barcodeimage != null) {
						barcodeimage.scaleToFit(200, 70);
						barcodeimage.setAlignment(Element.ALIGN_CENTER);
						cell = new PdfPCell();
						cell.setPaddingTop(20);
						cell.addElement(barcodeimage);
						cell.setBorder(PdfPCell.NO_BORDER);
						table.addCell(cell);
						table.completeRow();
					}

					pdfdoc.add(table);
					// PdfPCell main_cell = new PdfPCell();
					// main_cell.addElement(table);
					// main_cell.setFixedHeight(PageSize.A4.getHeight()/2);
					// table_main.addCell(main_cell);

					// pdfdoc.add(table);
					pdfdoc.newPage();
				}
			}

			// VALMIS
			// printtaa("vaihe5");
			pdfdoc.close();
			writer.close();
			// printtaa("vaihe6");
			facesContext.responseComplete();
			// printtaa("vaihe7");

			free_mem = rt.freeMemory();

			Basics.incinerate(kaannokset_view, db_ovihallinta);
		}

		catch (Exception e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
	}
	
	

	public static void tulosta_karmitarra(Vector<Ovi2> tilatut_ovet,
			String kieli, boolean pieni) {
		try {

			Basics perus = new Basics();
			Session session = perus.getSession();

			Database db_ovihallinta = TietokantaKasittelyCustom.hae_db();
			View kaannokset_view = db_ovihallinta.getView("(kaannoshaku)");
			Kaannos kaannos = new Kaannos(kaannokset_view, kieli);

			// Image logo = Liite_kokoonpanoluettelo_PDF.getImage_2(session,
			// 200,
			// 200, "edux_logo_uusi");

			Runtime rt = Runtime.getRuntime();
			long free_mem = 0;
			free_mem = rt.freeMemory();
			DecimalFormat df = new DecimalFormat("#");

			Font font_small = new com.lowagie.text.Font(Font.TIMES_ROMAN, 15,
					Font.BOLD);
			FacesContext facesContext = FacesContext.getCurrentInstance();
			// Set response header values
			HttpServletResponse response = (HttpServletResponse) facesContext
					.getExternalContext().getResponse();
			response.setHeader("Cache-Control", "no-cache");
			response.setDateHeader("Expires", -1);
			response.setContentType("application/pdf");
			String filename = "karmitarrat_"
					+ Liite_kokoonpanoluettelo_PDF
							.hae_tilaussarja_tiivis(tilatut_ovet);
			response.setHeader("Content-Disposition", "attachment; filename=\""
					+ filename + ".pdf\"");
			com.lowagie.text.Document pdfdoc = new com.lowagie.text.Document(
					PageSize.A4, 0, 0, 0, 0);
			PdfWriter writer = com.lowagie.text.pdf.PdfWriter.getInstance(
					pdfdoc, response.getOutputStream());

			pdfdoc.open();
			pdfdoc.addCreationDate();
			pdfdoc.addTitle(kaannos.hae("Karmitarrat"));
			pdfdoc.addCreator("Edux-ovet Oy");

			PdfPTable table_main = luo_taulukko_main1(10, 10);
			int laskuri = 0;
			PdfContentByte canvas = writer.getDirectContent();
			for (Ovi2 ovi : tilatut_ovet) {
				String barcode = ovi.getDokumentin_kentat().get("viivakoodi")
						.getStringValue();
				PdfPCell barcodecell = createBarcode(canvas, barcode);
				HashMap<String, String> varit = Apufunktiot
						.aseta_pintakasittelyvarit(ovi, true);

				String viilu = ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"viilu").getStringValue();
				String viilu2 = ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"viilu2").getStringValue();
				String ovireuna = ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"ovireuna").getStringValue();
				String ovireuna_pinta = ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"ovireuna_pinta").getStringValue();
				/*String ovireuna_vari = ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"ovireuna_vari").getStringValue();*/
				
				String ovireuna_vari = ovi.getDokumentin_kentat().get("ovireuna_vari")
				.getStringValue();
				String sisavari = varit.get("sisavari");
				String ulkovari = varit.get("ulkovari");

				/*if (!"".equals(viilu)) {
					ulkovari = ulkovari + " (" + viilu + ")";
				}
				if (!"".equals(viilu2)) {
					sisavari = sisavari + " (" + viilu2 + ")";
				}*/
				
				if (!"".equals(viilu)&& "".equals(viilu2)) {
					ulkovari = ulkovari + " (" + viilu + ")";
				}
				
				if (!"".equals(viilu)&& !"".equals(viilu2)) {
					ulkovari = ulkovari + " (" + viilu + " " + viilu2 +")";
					
				}

				double tulostemaara = (int) ovi.getDokumentin_kentat().get(
						"kpl").getDoubleValue();
				if (PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
					tulostemaara = tulostemaara * 2;
				}
				if (PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi
						.getPariovitieto())) {
					tulostemaara = tulostemaara * 2;
				}
				for (int i = 0; i < tulostemaara; ++i) {

					PdfPTable table = luo_taulukko_main2(10, 10);
					String yhteyshenkilo = ovi.getDokumentin_kentat().get(
							"yhteyshenkilo").getStringValue();
					if ("".equals(yhteyshenkilo.trim())) {
						yhteyshenkilo = "Ei yhteyshenkilˆ‰";
					}
					String merkki = ovi.getDokumentin_kentat().get("merkki")
							.getStringValue();
					if ("".equals(merkki.trim())) {
						merkki = "Ei merkki‰";
					}
					yhteyshenkilo = limitText(yhteyshenkilo);
					merkki = limitText(merkki);
					String tilausnumero = ovi.getDokumentin_kentat().get(
							"tilausnumero").getStringValue();
					/*String littera = ovi.getDokumentin_kentat().get(
					"littera").getStringValue();*/
					int rivi = (int) ovi.getDokumentin_kentat().get("nro")
							.getDoubleValue();
					String ovileveys = Formatointi.format4(ovi
							.getDokumentin_kentat().get("ovileveys")
							.getDoubleValue());
					String ovikorkeus = Formatointi.format4(ovi
							.getDokumentin_kentat().get("ovikorkeus")
							.getDoubleValue());
					String ovimalli = ovi
							.getDokumenttiin_kuulumattomat_kentat().get(
									"ovimalli").getStringValue();
					String ovirakenne = ovi
							.getDokumenttiin_kuulumattomat_kentat().get(
									"ovirakenne").getStringValue();
					String koko = ovileveys + "x" + ovikorkeus;
					String katisyys = ovi.getOvikatisyys().toString();
					SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
					String pvm = sdf.format(Calendar.getInstance().getTime());

					// PdfPTable table = Liite_MYSQL_tarrat
					// .luo_taulukko_kaksi_sarake2(0, 0);
					String karmitieto = "";
					if (ovi.hae_karmitieto_kokoonpanolappu().contains(
							"EI KARMIA")) {
						karmitieto = " (EI KARMIA)";
					}
					PdfPCell cell = create_cell(ovimalli + "," + ovirakenne
							+ ", " + tilausnumero + "/" + rivi + karmitieto,
							font_small);
					
					cell.setPaddingTop(15);
					table.addCell(cell);
					cell = create_cell(pvm, font_small);
					cell.setPaddingTop(15);
					table.addCell(cell);
					table.completeRow();
					table.addCell(create_cell(merkki, font_small));

					// Tilaussarja
					String tilaussarja = ovi
							.getDokumenttiin_kuulumattomat_kentat().get(
									"tilaussarja").getStringValue();
					cell = create_cell(tilaussarja, font_small);
					table.addCell(cell);

					table.completeRow();
					table.addCell(create_cell(koko + ", " + katisyys,
							font_small));
					table.completeRow();
					table.addCell(create_cell("SP: " + sisavari + ", UP: "
							+ ulkovari, font_small));
					table.completeRow();
					Image barcodeimage = Liite_MYSQL_tarrat.create_image(
							canvas, barcode);
					// tarrakoko 100x30
					// canvas.addImage(barcodeimage, 120, 0, 0, 40, 420, 70);
					// tarrakoko 100x22
					// canvas.addImage(barcodeimage, 120, 0, 0, 40, 420, 30);
					// tarrakoko 100x22 paranneltu
					canvas.addImage(barcodeimage, 165, 0, 0, 55, 400, 15);

					if (barcodeimage != null) {
						barcodeimage.scaleToFit(200, 70);
						barcodeimage.setAlignment(Element.ALIGN_CENTER);
						cell = new PdfPCell();
						cell.setPaddingTop(20);
						cell.addElement(barcodeimage);
						cell.setBorder(PdfPCell.NO_BORDER);
						table.addCell(cell);
						table.completeRow();
					}

					PdfPCell main_cell = new PdfPCell();
					main_cell.addElement(table);
					main_cell.setFixedHeight(PageSize.A4.getHeight() / 2);
					table_main.addCell(main_cell);
					// pdfdoc.add(table);
					// pdfdoc.newPage();
				}
			}
			table_main.completeRow();
			pdfdoc.add(table_main);

			// VALMIS
			// printtaa("vaihe5");
			pdfdoc.close();
			writer.close();
			// printtaa("vaihe6");
			facesContext.responseComplete();
			// printtaa("vaihe7");

			free_mem = rt.freeMemory();

			Basics.incinerate(kaannokset_view, db_ovihallinta);
		}

		catch (Exception e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
	}

	//Pakettitarrat suomi
	public static void tulosta(Vector<Ovi2> tilatut_ovet, String kieli,
			boolean pieni) {
		try {

			Basics perus = new Basics();
			Session session = perus.getSession();

			Database db_ovihallinta = TietokantaKasittelyCustom.hae_db();
			View kaannokset_view = db_ovihallinta.getView("(kaannoshaku)");
			Kaannos kaannos = new Kaannos(kaannokset_view, kieli);

			Image logo = Liite_kokoonpanoluettelo_PDF.getImage_2(session, 200,
					200, "edux_logo4");

			Runtime rt = Runtime.getRuntime();
			long free_mem = 0;
			free_mem = rt.freeMemory();
			DecimalFormat df = new DecimalFormat("#");

			FacesContext facesContext = FacesContext.getCurrentInstance();
			// Set response header values
			HttpServletResponse response = (HttpServletResponse) facesContext
					.getExternalContext().getResponse();
			response.setHeader("Cache-Control", "no-cache");
			response.setDateHeader("Expires", -1);
			response.setContentType("application/pdf");
			String filename = "pakettitarrat_"
					+ Liite_kokoonpanoluettelo_PDF
							.hae_tilaussarja_tiivis(tilatut_ovet);
			response.setHeader("Content-Disposition", "attachment; filename=\""
					+ filename + ".pdf\"");
			com.lowagie.text.Document pdfdoc = new com.lowagie.text.Document(
					PageSize.A4, 0, 0, 0, 0);
			PdfWriter writer = com.lowagie.text.pdf.PdfWriter.getInstance(
					pdfdoc, response.getOutputStream());

			pdfdoc.open();
			pdfdoc.addCreationDate();
			pdfdoc.addTitle(kaannos.hae("Pakettitarrat"));
			pdfdoc.addCreator("Edux-ovet Oy");
			PdfContentByte canvas = writer.getDirectContent();

			PdfPTable table_main = null;
			int laskuri = 0;
			int laskuri2 = 1;
			PdfPCell main_cell = null;
			int ovia_yhteensa = 0;

			int laskuri3 = 0;
			for (Ovi2 ovi : tilatut_ovet) {
				int kpl = (int) ovi.getDokumentin_kentat().get("kpl")
						.getDoubleValue();
				ovia_yhteensa += kpl;
			}

			for (Ovi2 ovi : tilatut_ovet) {

				String barcode = ovi.getDokumentin_kentat().get("viivakoodi")
						.getStringValue();		
				String littera = ovi.getDokumentin_kentat().get("littera")
				.getStringValue();
				int kpl = (int) ovi.getDokumentin_kentat().get("kpl")
						.getDoubleValue();
				double ovileveys = ovi.getDokumentin_kentat().get("ovileveys")
						.getDoubleValue();
				double ovikorkeus = ovi.getDokumentin_kentat()
						.get("ovikorkeus").getDoubleValue();
				String karmimitat = Formatointi.format4(ovileveys) + " X "
						+ Formatointi.format4(ovikorkeus);

				String ovimalli = ovi.getDokumenttiin_kuulumattomat_kentat()
						.get("ovimalli").getStringValue();
				String merkki = ovi.getDokumentin_kentat().get("merkki")
						.getStringValue();
				String tilausnumero = ovi.getDokumentin_kentat().get(
						"tilausnumero").getStringValue();
				// String tilausnumero_vienti =
				// ovi.getDokumentin_kentat().get("tilausnumero_vienti").getStringValue();
				String tilausnumero_vienti = ovi.getDokumentin_kentat().get(
						"oventilausnumero_vienti").getStringValue();
				double rivinumero = ovi.getDokumentin_kentat().get("nro")
						.getDoubleValue();
				String tilaus_ja_rivinumero = tilausnumero + " / "
						+ Formatointi.format4(rivinumero);

				HashMap<String, String> varit = Apufunktiot
						.aseta_pintakasittelyvarit(ovi, true);
				String ulkovari = varit.get("ulkovari");
				String sisavari = varit.get("sisavari");
				ulkovari = kaannos.hae(ulkovari);
				sisavari = kaannos.hae(sisavari);
				String varikuvaus = kaannos.hae("SP") + ": " + sisavari + ", "
						+ kaannos.hae("UP") + ": " + ulkovari;
				String toimitusosoite = ovi.getDokumentin_kentat().get(
						"toimitusosoite").getStringValue();
				String postinumero = ovi.getDokumentin_kentat().get(
						"postinumero").getStringValue();
				String paikkakunta = ovi.getDokumentin_kentat().get(
						"paikkakunta").getStringValue();
				String karmisyvyys = kaannos.hae("Karmisyvyys")
						+ ": "
						+ ovi.getDokumenttiin_kuulumattomat_kentat().get(
								"karmisyvyys").getStringValue();

				// V‰RIKUVA
				int kuvaleveys = 200;
				int korkeus = 400;
				Image oven_varikuva = Liite_kokoonpanoluettelo_PDF.getImage_2(
						session, korkeus, kuvaleveys, ovi
								.getDokumenttiin_kuulumattomat_kentat().get(
										"ovimalli").getStringValue()
								+ "S");
				String katisyys = "-";
				if (KATISYYS.OIKEA.equals(ovi.getOvikatisyys())) {
					katisyys = kaannos.hae("Oikea");
				}
				if (KATISYYS.VASEN.equals(ovi.getOvikatisyys())) {
					katisyys = kaannos.hae("Vasen");
				}
				for (int i = 1; i <= kpl; ++i) {

					if (laskuri2 == 1) {
						table_main = luo_taulukko_main1(10, 10);
					}
					PdfPTable table_main2 = luo_taulukko_main2(10, 10);

					if (logo != null) {
						logo.scaleToFit(80, 40);
						logo.setAlignment(Element.ALIGN_CENTER);
						PdfPCell cell = new PdfPCell();
						cell.addElement(logo);
						cell.setBorder(PdfPCell.NO_BORDER);
						table_main2.addCell(cell);
						table_main2.completeRow();
					}

					PdfPTable table1 = luo_taulukko1(0, 20);
					PdfPTable table2 = luo_taulukko2(0, 0);
					PdfPTable table3 = luo_taulukko3(20, 0);
					PdfPTable table4 = luo_taulukko2(0, 0);

					table1.addCell(merkki);
					table1.addCell(i + "/" + kpl);
					//table1.completeRow();

					//table2.addCell(toimitusosoite + " " + postinumero + " "
					//		+ paikkakunta);
					table2.completeRow();
					table2.addCell(kaannos.hae("Tilausnumero")+": "+tilaus_ja_rivinumero);
					table2.completeRow();
					table2.addCell(kaannos.hae("Littera")+": "+littera);
					
					table2.completeRow();
					table3.addCell(ovimalli);
					table3.addCell(karmimitat);
					table3.completeRow();
					if ("fi".equals(kieli)) {
						table2.addCell(ovi
								.getDokumenttiin_kuulumattomat_kentat().get(
										"ovirakenne").getStringValue());
						table2.completeRow();
					}
					table3.addCell(varikuvaus);
					table3.addCell(kaannos.hae("K‰tisyys") + ": " + katisyys);
					table3.completeRow();
					table3.addCell(karmisyvyys);
					table3.addCell(tilausnumero_vienti);
					table3.completeRow();

					table_main2.addCell(table1);
					table_main2.addCell(table2);
					table_main2.addCell(table3);

					if (oven_varikuva != null) {
						PdfPCell cell = new PdfPCell();
						cell.setFixedHeight(160);
						cell.addElement(oven_varikuva);
						cell.setBorder(PdfPCell.NO_BORDER);
						table4.addCell(cell);
						table4.completeRow();
					}
					table_main2.addCell(table4);

					main_cell = new PdfPCell();
					main_cell.addElement(table_main2);
					main_cell.setFixedHeight(PageSize.A4.getHeight() / 2);
					// table_main.addCell(main_cell);

					int poikkeama_y = 0;
					int poikkeama_x = 0;
					boolean sivun_viimeinen = false;

					if (laskuri2 == 1) {
						poikkeama_y = 420;
						poikkeama_x = 0;
					}
					if (laskuri2 == 2) {
						poikkeama_y = 420;
						poikkeama_x = 300;
					}
					if (laskuri2 == 3) {
						poikkeama_y = 0;
						poikkeama_x = 0;
					}
					if (laskuri2 == 4) {
						poikkeama_y = 0;
						poikkeama_x = 300;
						laskuri2 = 0;
						sivun_viimeinen = true;
					}
					laskuri2++;
					laskuri3++;
					
					Image barcodeimage = Liite_MYSQL_tarrat.create_image(
							canvas, barcode);
					barcodeimage.scaleToFit(50, 30);
					canvas.addImage(barcodeimage, 135, 0, 0, 45,
							150 + poikkeama_x, 95 + poikkeama_y);

					table_main.addCell(main_cell);
					if (sivun_viimeinen || ovia_yhteensa == laskuri3) {
						table_main.completeRow();
						pdfdoc.add(table_main);
						pdfdoc.newPage();
					}
				}
				++laskuri;

			}
			// table_main.completeRow();
			// pdfdoc.add(table_main);

			// VALMIS
			// printtaa("vaihe5");
			pdfdoc.close();
			writer.close();
			// printtaa("vaihe6");
			facesContext.responseComplete();
			// printtaa("vaihe7");

			free_mem = rt.freeMemory();

			Basics.incinerate(kaannokset_view, db_ovihallinta);
		}

		catch (Exception e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
	}

	public static void tulosta_pieni(Vector<Ovi2> tilatut_ovet, String kieli) {
		try {

			Basics perus = new Basics();
			Session session = perus.getSession();

			Database db_ovihallinta = TietokantaKasittelyCustom.hae_db();
			View kaannokset_view = db_ovihallinta.getView("(kaannoshaku)");
			Kaannos kaannos = new Kaannos(kaannokset_view, kieli);
			Image logo = Liite_kokoonpanoluettelo_PDF.getImage_2(session, 200,
					200, "edux_logo_uusi");

			Runtime rt = Runtime.getRuntime();
			long free_mem = 0;
			free_mem = rt.freeMemory();
			DecimalFormat df = new DecimalFormat("#");

			FacesContext facesContext = FacesContext.getCurrentInstance();
			// Set response header values
			HttpServletResponse response = (HttpServletResponse) facesContext
					.getExternalContext().getResponse();
			response.setHeader("Cache-Control", "no-cache");
			response.setDateHeader("Expires", -1);
			response.setContentType("application/pdf");
			String filename = "pakettitarrat_"
					+ Liite_kokoonpanoluettelo_PDF
							.hae_tilaussarja_tiivis(tilatut_ovet);
			response.setHeader("Content-Disposition", "attachment; filename=\""
					+ filename + ".pdf\"");

			Rectangle pagesize = new Rectangle(600, 900);
			com.lowagie.text.Document pdfdoc = new com.lowagie.text.Document(
					pagesize.rotate(), 0, 0, 0, 0);
			// Rectangle pagesize = new Rectangle(600, 150);
			// // Document pdfdoc = new com.lowagie.text.Document(
			// // pagesize, 0, 0, 0, 0);
			// com.lowagie.text.Document pdfdoc = new com.lowagie.text.Document(
			// PageSize.A6, 0, 0, 0, 0);
			PdfWriter writer = com.lowagie.text.pdf.PdfWriter.getInstance(
					pdfdoc, response.getOutputStream());

			pdfdoc.open();
			pdfdoc.addCreationDate();
			pdfdoc.addTitle(kaannos.hae("Pakettitarrat"));
			pdfdoc.addCreator("Edux-ovet Oy");
			PdfContentByte canvas = writer.getDirectContent();

			int laskuri = 0;
			for (Ovi2 ovi : tilatut_ovet) {

				String barcode = ovi.getDokumentin_kentat().get("viivakoodi")
						.getStringValue();
				int kpl = (int) ovi.getDokumentin_kentat().get("kpl")
						.getDoubleValue();
				double ovileveys = ovi.getDokumentin_kentat().get("ovileveys")
						.getDoubleValue();
				double ovikorkeus = ovi.getDokumentin_kentat()
						.get("ovikorkeus").getDoubleValue();
				String karmimitat = Formatointi.format4(ovileveys) + " X "
						+ Formatointi.format4(ovikorkeus);

				String ovimalli = ovi.getDokumenttiin_kuulumattomat_kentat()
						.get("ovimalli").getStringValue();
				String merkki = ovi.getDokumentin_kentat().get("merkki")
						.getStringValue();
				String tilausnumero = ovi.getDokumentin_kentat().get(
						"tilausnumero").getStringValue();
				// String tilausnumero_vienti =
				// ovi.getDokumentin_kentat().get("tilausnumero_vienti").getStringValue();
				String tilausnumero_vienti = ovi.getDokumentin_kentat().get(
						"oventilausnumero_vienti").getStringValue();
				double rivinumero = ovi.getDokumentin_kentat().get("nro")
						.getDoubleValue();
				String tilaus_ja_rivinumero = tilausnumero + " / "
						+ Formatointi.format4(rivinumero);

				HashMap<String, String> varit = Apufunktiot
						.aseta_pintakasittelyvarit(ovi, true);
				String ulkovari = varit.get("ulkovari");
				String sisavari = varit.get("sisavari");
				ulkovari = kaannos.hae(ulkovari);
				sisavari = kaannos.hae(sisavari);
				String varikuvaus = kaannos.hae("SP") + ": " + sisavari + ", "
						+ kaannos.hae("UP") + ": " + ulkovari;
				String toimitusosoite = ovi.getDokumentin_kentat().get(
						"toimitusosoite").getStringValue();
				String postinumero = ovi.getDokumentin_kentat().get(
						"postinumero").getStringValue();
				String paikkakunta = ovi.getDokumentin_kentat().get(
						"paikkakunta").getStringValue();
				String karmisyvyys = kaannos.hae("Karmisyvyys")
						+ ": "
						+ ovi.getDokumenttiin_kuulumattomat_kentat().get(
								"karmisyvyys").getStringValue();

				// V‰RIKUVA
				int kuvaleveys = 200;
				int korkeus = 400;
				Image oven_varikuva = Liite_kokoonpanoluettelo_PDF.getImage_2(
						session, korkeus, kuvaleveys, ovi
								.getDokumenttiin_kuulumattomat_kentat().get(
										"ovimalli").getStringValue()
								+ "S");
				String katisyys = "-";
				if (KATISYYS.OIKEA.equals(ovi.getOvikatisyys())) {
					katisyys = kaannos.hae("Oikea");
				}
				if (KATISYYS.VASEN.equals(ovi.getOvikatisyys())) {
					katisyys = kaannos.hae("Vasen");
				}
				for (int i = 1; i <= kpl; ++i) {

					PdfPTable table_main2 = luo_taulukko_main2(10, 10);

					if (logo != null) {
						logo.scaleToFit(80, 40);
						logo.setAlignment(Element.ALIGN_CENTER);
						PdfPCell cell = new PdfPCell();
						cell.addElement(logo);
						cell.setBorder(PdfPCell.NO_BORDER);
						table_main2.addCell(cell);
						table_main2.completeRow();
					}

					PdfPTable table1 = luo_taulukko1(0, 20);
					PdfPTable table2 = luo_taulukko2(0, 0);
					PdfPTable table3 = luo_taulukko3(20, 0);
					PdfPTable table4 = luo_taulukko2(0, 0);

					table1.addCell(merkki);
					table1.addCell(i + "/" + kpl);
					table1.completeRow();

					table2.addCell(toimitusosoite + " " + postinumero + " "
							+ paikkakunta);
					table2.completeRow();
					table2.addCell(tilaus_ja_rivinumero);
					table2.completeRow();

					table3.addCell(ovimalli);
					table3.addCell(karmimitat);
					table3.completeRow();
					table3.addCell(varikuvaus);
					table3.addCell(kaannos.hae("K‰tisyys") + ": " + katisyys);
					table3.completeRow();
					table3.addCell(karmisyvyys);
					table3.addCell(tilausnumero_vienti);
					table3.completeRow();

					table_main2.addCell(table1);
					table_main2.addCell(table2);
					table_main2.addCell(table3);

					if (oven_varikuva != null) {
						PdfPCell cell = new PdfPCell();
						cell.setFixedHeight(160);
						cell.addElement(oven_varikuva);
						cell.setBorder(PdfPCell.NO_BORDER);
						table4.addCell(cell);
						table4.completeRow();
					}
					table_main2.addCell(table4);
					table_main2.completeRow();

					Image barcodeimage = Liite_MYSQL_tarrat.create_image(
							canvas, barcode);
					canvas.addImage(barcodeimage, 135, 0, 0, 45, 220, 95);

					pdfdoc.add(table_main2);
					pdfdoc.newPage();
				}
				++laskuri;
			}

			// VALMIS
			// printtaa("vaihe5");
			pdfdoc.close();
			// printtaa("vaihe6");
			writer.close();
			facesContext.responseComplete();
			// printtaa("vaihe7");

			free_mem = rt.freeMemory();

			Basics.incinerate(kaannokset_view, db_ovihallinta);
		}

		catch (Exception e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
	}

	public static PdfPTable luo_taulukko_main1(int spacingafter,
			int spacingbefore) {
		PdfPTable table = new PdfPTable(2);
		try {
			float[] setti = new float[] { 1, 1 };
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
			table.setTotalWidth((float) (PageSize.A4.getWidth()));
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

	public static PdfPTable luo_taulukko_main1_norja(int spacingafter,
			int spacingbefore) {
		PdfPTable table = new PdfPTable(2);
		try {
			float[] setti = new float[] { 1, 1 };
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
			table.setTotalWidth((float) (PageSize.A4.getHeight()));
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

	public static PdfPTable luo_taulukko_main2(int spacingafter,
			int spacingbefore) {
		PdfPTable table = new PdfPTable(1);
		try {
			float[] setti = new float[] { 1 };
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
			table.setTotalWidth((float) (PageSize.A6.getWidth() * 0.85));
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

	public static PdfPTable luo_taulukko_main2_pieni(int spacingafter,
			int spacingbefore) {
		PdfPTable table = new PdfPTable(1);
		try {
			float[] setti = new float[] { 1 };
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
			table.setTotalWidth((float) (900 * 0.9));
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

	public static PdfPTable luo_taulukko1(int spacingafter, int spacingbefore) {
		PdfPTable table = new PdfPTable(2);
		try {
			float[] setti = new float[] { 6, 1 };
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
			table.setTotalWidth((float) (PageSize.A6.getWidth() * 0.85));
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

	public static PdfPTable luo_taulukko2(int spacingafter, int spacingbefore) {
		PdfPTable table = new PdfPTable(1);
		try {
			float[] setti = new float[] { 1 };
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
			table.setTotalWidth((float) (PageSize.A6.getWidth() * 0.85));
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

	public static PdfPTable luo_taulukko2_norway_pieni(int spacingafter,
			int spacingbefore) {
		PdfPTable table = new PdfPTable(1);
		try {
			float[] setti = new float[] { 1 };
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
			table.setTotalWidth((float) (900 * 0.9));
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

	public static PdfPTable luo_taulukko2_norway(int spacingafter,
			int spacingbefore) {
		PdfPTable table = new PdfPTable(1);
		try {
			float[] setti = new float[] { 1 };
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
			table.setTotalWidth((float) (PageSize.A6.getHeight() * 0.85));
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

	public static PdfPTable luo_taulukko3(int spacingafter, int spacingbefore) {
		PdfPTable table = new PdfPTable(2);
		try {
			float[] setti = new float[] { 1, 1 };
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
			table.setTotalWidth((float) (PageSize.A6.getWidth() * 0.85));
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

	public static String limitText(String text) {
		// if (text.length() > 35) {
		// text = text.substring(0, 35);
		// }
		return text;
	}

	public static PdfPCell create_cell(String text, Font f) {
		PdfPCell cell = new PdfPCell(new Phrase(text, f));
		cell.setPaddingLeft(15);
		cell.setBorder(Cell.NO_BORDER);
		//MUUTETTU 30.10.2024
		cell.setHorizontalAlignment(Element.ALIGN_LEFT);
		return cell;
	}

	public static PdfPCell createBarcode(PdfContentByte canvas, String code)
			throws DocumentException, IOException {
		Image code128Image = create_image(canvas, code);
		PdfPCell cell = new PdfPCell(code128Image);
		cell.setPaddingTop(10);
		cell.setBorder(Cell.NO_BORDER);
		cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
		cell.setHorizontalAlignment(Element.ALIGN_CENTER);
		return cell;
	}

	public static Image create_image(PdfContentByte canvas, String code) {
		Barcode128 code128 = new Barcode128();
		code128.setBaseline(-1);
		code128.setSize(12);
		code128.setBarHeight(40f);
		code128.setX(1.5f);
		code128.setCode(code);
		code128.setCodeType(Barcode128.CODE128);
		Image code128Image = code128.createImageWithBarcode(canvas, null, null);
		return code128Image;
	}
}
