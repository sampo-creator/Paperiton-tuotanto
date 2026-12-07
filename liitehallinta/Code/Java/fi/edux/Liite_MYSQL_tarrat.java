package fi.edux;

import java.awt.Color;
import java.awt.Desktop;
import java.awt.print.PrinterJob;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;

import javax.faces.context.FacesContext;
import javax.print.Doc;
import javax.print.DocFlavor;
import javax.print.DocPrintJob;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.print.SimpleDoc;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.servlet.http.HttpServletResponse;
import javax.swing.border.Border;
import javax.swing.text.StyleConstants.FontConstants;

import org.apache.poi.ss.usermodel.FontFamily;

import lotus.domino.Database;
import lotus.domino.Session;
import lotus.domino.View;

import testipackage.Ovi2;
import testipackage.ENUMS.KATISYYS;
import testipackage.ENUMS.PARIOVITIETO;
import testipackage.ENUMS.RAKENNE;

import com.lowagie.text.Cell;
import com.lowagie.text.Chunk;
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
import com.lowagie.text.pdf.Barcode;
import com.lowagie.text.pdf.Barcode128;
import com.lowagie.text.pdf.Barcode39;
import com.lowagie.text.pdf.BarcodeEAN;
import com.lowagie.text.pdf.PdfAction;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.sentatel.notesorm.Basics;

public class Liite_MYSQL_tarrat {

	public static String LAMMONLAPAISYKERROIN = "lammonlapaisykerroin";
	public static String ILMANPITAVYYS = "ilmanpitavyys";
	public static String SATEENPITAVYYS = "sateenpitavyys";
	public static String DOP = "dop";

	public static HashMap<String, String> ce_tiedot(RAKENNE rakenne) {
		HashMap<String, String> map = new HashMap<String, String>();
		map.put(LAMMONLAPAISYKERROIN, "-");
		map.put(ILMANPITAVYYS, "-");
		map.put(SATEENPITAVYYS, "-");
		map.put(DOP, "-");

		if (RAKENNE.POA_UA.equals(rakenne)) {
			map.put(LAMMONLAPAISYKERROIN,
					"Lämmönläpäisykerroin: Uw <= 0,91 W(m2K)");
			map.put(ILMANPITAVYYS, "Ilmanpitävyys: Luokka 4");
			map.put(SATEENPITAVYYS, "Sateenpitävyys: Luokka E1200");
			map.put(DOP, "250119");
		}

		if (RAKENNE.POA_SA.equals(rakenne)) {
			map.put(LAMMONLAPAISYKERROIN,
					"Lämmönläpäisykerroin: Uw <= 0,91 W(m2K)");
			map.put(ILMANPITAVYYS, "Ilmanpitävyys: Luokka 4");
			map.put(SATEENPITAVYYS, "Sateenpitävyys: Luokka E1200");
			map.put(DOP, "250119");
		}

		if (RAKENNE.VAKIORAKENNE.equals(rakenne)) {
			map.put(LAMMONLAPAISYKERROIN,
					"Lämmönläpäisykerroin: Uw <= 1,1 W(m2K)");
			map.put(ILMANPITAVYYS, "Ilmanpitävyys: Luokka 4");
			map.put(SATEENPITAVYYS, "Sateenpitävyys: Luokka 1A");
			map.put(DOP, "290319");
		}

//		if (RAKENNE.MATALAENERGIARAKENNE.equals(rakenne)
//				|| RAKENNE.PASSIIVIRAKENNE.equals(rakenne)) {
			map.put(LAMMONLAPAISYKERROIN,
					"Lämmönläpäisykerroin: Uw <= 0,9 W(m2K)");
			map.put(ILMANPITAVYYS, "Ilmanpitävyys: Luokka 4");
			map.put(SATEENPITAVYYS, "Sateenpitävyys: Luokka 6A");
			map.put(DOP, "280319");
//		}
		return map;
	}

	public static void tulosta(List<Ovi2> ovet) {
		try {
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
			String filename = "tarrat_"  + Liite_kokoonpanoluettelo_PDF.hae_tilaussarja_tiivis(ovet);
			response.setHeader("Content-Disposition",
					"attachment; filename=\"" + filename + ".pdf\"");
			//tarrakoko 100x30
//			Rectangle pagesize = new Rectangle(600, 180);
			//tarrakoko 100x22
			Rectangle pagesize = new Rectangle(600, 132);
			com.lowagie.text.Document pdfdoc = new com.lowagie.text.Document(
					pagesize, 0, 0, 0, 0);
			PdfWriter writer = com.lowagie.text.pdf.PdfWriter.getInstance(
					pdfdoc, response.getOutputStream());
			pdfdoc.open();
			pdfdoc.addCreationDate();
			pdfdoc.addTitle("Tarrat");
			pdfdoc.addCreator("Edux-ovet Oy");
			// pdfdoc.setMargins(20, 20, 20, 20);
			PdfContentByte canvas = writer.getDirectContent();
			//tarrakoko 100x30
//			Font font_small = new com.lowagie.text.Font(1, 15, Font.BOLD);
//			//tarrakoko 100x22
//			font_small = new com.lowagie.text.Font(1, 11, Font.BOLD);
//			//tarrakoko 100x22 paranneltu
			Font font_small = new com.lowagie.text.Font(Font.TIMES_ROMAN, 15, Font.BOLD);
//		    Font font_small = FontFactory.getFont("Courier");
//		    font_small.setSize(14);
//		    font_small.setStyle(Font.BOLD);
			for (Ovi2 ovi : ovet) {
				String barcode = ovi.getDokumentin_kentat().get("viivakoodi")
						.getStringValue();
				PdfPCell barcodecell = createBarcode(canvas, barcode);
				HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi, true);
				
				String viilu = ovi.getDokumenttiin_kuulumattomat_kentat().get("viilu").getStringValue();
				String viilu2 = ovi.getDokumenttiin_kuulumattomat_kentat().get("viilu2").getStringValue();
				String sisavari = varit.get("sisavari");
				String ulkovari = varit.get("ulkovari");
				

				if(!"".equals(viilu)){
					ulkovari = ulkovari + " (" + viilu + ")";
				}
				if(!"".equals(viilu2)){
					sisavari = sisavari + " (" + viilu2 + ")";
				}
				
				
				double tulostemaara = (int) ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
				if(PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())){
					tulostemaara = tulostemaara*2;
				}
				if(PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())){
					tulostemaara = tulostemaara*2;
				}
				for (int i = 0; i < tulostemaara; ++i) {
					String yhteyshenkilo = ovi.getDokumentin_kentat().get(
							"yhteyshenkilo").getStringValue();
					if ("".equals(yhteyshenkilo.trim())) {
						yhteyshenkilo = "Ei yhteyshenkilöä";
					}
					String merkki = ovi.getDokumentin_kentat().get("merkki")
							.getStringValue();
					if ("".equals(merkki.trim())) {
						merkki = "Ei merkkiä";
					}
					yhteyshenkilo = limitText(yhteyshenkilo);
					merkki = limitText(merkki);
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
					String ovimalli = ovi
							.getDokumenttiin_kuulumattomat_kentat().get(
									"ovimalli").getStringValue();
					String ovirakenne = ovi
							.getDokumenttiin_kuulumattomat_kentat().get(
									"ovirakenne").getStringValue();
					String koko = ovileveys + "x" + ovikorkeus;
					String katisyys = ovi.getOvikatisyys().toString();
					String ovireuna = ovi.getDokumenttiin_kuulumattomat_kentat().get("ovireuna").getStringValue();
					String ovireuna_pinta = ovi.getDokumenttiin_kuulumattomat_kentat().get("ovireuna_pinta").getStringValue();
					//String ovireuna_vari = ovi.getDokumenttiin_kuulumattomat_kentat().get("ovireuna_vari").getStringValue();
					String ovireuna_vari = ovi.getDokumentin_kentat().get("ovireuna_vari").getStringValue();
					SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
					String pvm = sdf.format(Calendar.getInstance().getTime());

					PdfPTable table = Liite_MYSQL_tarrat
							.luo_taulukko_kaksi_sarake2(0, 0);
					String karmitieto = "";
					if(ovi.hae_karmitieto_kokoonpanolappu().contains("EI KARMIA")){
						karmitieto = " (EI KARMIA)";
					}
					PdfPCell cell = create_cell(ovimalli + "," + ovirakenne + ", " + tilausnumero + "/" + rivi + karmitieto, font_small);
					cell.setPaddingTop(15);
					table.addCell(cell);
					cell = create_cell(pvm, font_small);
					cell.setPaddingTop(15);
					table.addCell(cell);
					table.completeRow();
					table.addCell(create_cell(merkki, font_small));

					//Tilaussarja
					String tilaussarja = ovi.getDokumenttiin_kuulumattomat_kentat().get("tilaussarja").getStringValue();
					cell = create_cell(tilaussarja, font_small);
					table.addCell(cell);
					
					table.completeRow();
					table.addCell(create_cell(koko + ", " + katisyys,
							font_small));
					table.completeRow();
					table.addCell(create_cell("SP: " + sisavari + ", UP: " + ulkovari,
							font_small));
					table.completeRow();
					
			/*		if(!"".equals(ovireuna)){
						table.addCell(create_cell("Ovireuna: " + ovireuna + " " + ovireuna_pinta + " " + ovireuna_vari ,
								font_small));
						table.completeRow();
					}*/
					if(!"".equals(ovireuna)){
						table.addCell(create_cell(ovireuna + " " + ovireuna_pinta + " " + ovireuna_vari ,
								font_small));
						table.completeRow();
					}
					
					

					Image barcodeimage = Liite_MYSQL_tarrat.create_image(
							canvas, barcode);
					//tarrakoko 100x30
		//			canvas.addImage(barcodeimage, 120, 0, 0, 40, 420, 70);
					//tarrakoko 100x22
//					canvas.addImage(barcodeimage, 120, 0, 0, 40, 420, 30);
					//tarrakoko 100x22 paranneltu
					canvas.addImage(barcodeimage, 165, 0, 0, 55, 400, 15);
					pdfdoc.add(table);
					pdfdoc.newPage();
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

	public static void tulosta_englanniksi(List<Ovi2> ovet) {
		try {

			Database db_ovihallinta = TietokantaKasittelyCustom.hae_db();
			View kaannokset_view = db_ovihallinta.getView("(kaannoshaku)");
			Kaannos kaannos = new Kaannos(kaannokset_view, "en");
			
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
			String filename = "tarrat_" + Liite_kokoonpanoluettelo_PDF.hae_tilaussarja_tiivis(ovet);
			response.setHeader("Content-Disposition",
					"attachment; filename=\"" + filename + ".pdf\"");
			//tarrakoko 100x30
//			Rectangle pagesize = new Rectangle(600, 180);
			//tarrakoko 100x22
			Rectangle pagesize = new Rectangle(600, 132);
			com.lowagie.text.Document pdfdoc = new com.lowagie.text.Document(
					pagesize, 0, 0, 0, 0);
			PdfWriter writer = com.lowagie.text.pdf.PdfWriter.getInstance(
					pdfdoc, response.getOutputStream());
			pdfdoc.open();
			pdfdoc.addCreationDate();
			pdfdoc.addTitle("Tarrat");
			pdfdoc.addCreator("Edux-ovet Oy");
			// pdfdoc.setMargins(20, 20, 20, 20);
			PdfContentByte canvas = writer.getDirectContent();
			//tarrakoko 100x30
//			Font font_small = new com.lowagie.text.Font(1, 15, Font.BOLD);
//			//tarrakoko 100x22
//			font_small = new com.lowagie.text.Font(1, 11, Font.BOLD);
			//tarrakoko 100x22 paranneltu
//			Font font_small = new com.lowagie.text.Font(1, 15, Font.BOLD);
//		    Font font_small = FontFactory.getFont("Courier");
//		    font_small.setSize(14);
//		    font_small.setStyle(Font.BOLD);
			Font font_small = new com.lowagie.text.Font(Font.TIMES_ROMAN, 15, Font.BOLD);
			for (Ovi2 ovi : ovet) {
				String barcode = ovi.getDokumentin_kentat().get("viivakoodi")
						.getStringValue();
				PdfPCell barcodecell = createBarcode(canvas, barcode);
				HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi, true);
				String viilu = ovi.getDokumenttiin_kuulumattomat_kentat().get("viilu").getStringValue();
				String viilu2 = ovi.getDokumenttiin_kuulumattomat_kentat().get("viilu2").getStringValue();
				String sisavari = kaannos.hae(varit.get("sisavari"));
				String ulkovari = kaannos.hae(varit.get("ulkovari"));
				

				if(!"".equals(viilu)){
					ulkovari = ulkovari + " (" + viilu + ")";
				}
				if(!"".equals(viilu2)){
					sisavari = sisavari + " (" + viilu2 + ")";
				}
				
				double tulostemaara = (int) ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
				if(PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())){
					tulostemaara = tulostemaara*2;
				}
				if(PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())){
					tulostemaara = tulostemaara*2;
				}
				for (int i = 0; i < tulostemaara; ++i) {
					String yhteyshenkilo = ovi.getDokumentin_kentat().get(
							"yhteyshenkilo").getStringValue();
					if ("".equals(yhteyshenkilo.trim())) {
						yhteyshenkilo = "Ei yhteyshenkilöä";
					}
					String merkki = ovi.getDokumentin_kentat().get("merkki")
							.getStringValue();
					if ("".equals(merkki.trim())) {
						merkki = "Ei merkkiä";
					}
					yhteyshenkilo = limitText(yhteyshenkilo);
					merkki = limitText(merkki);
					String tilausnumero_vienti = ovi.getDokumentin_kentat().get("oventilausnumero_vienti").getStringValue();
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

					PdfPTable table = Liite_MYSQL_tarrat
							.luo_taulukko_kaksi_sarake2(0, 0);
//					PdfPCell cell = create_cell(ovimalli + "," + ovirakenne + ", " + tilausnumero + "/" + rivi, font_small);
					PdfPCell cell = create_cell(ovimalli + "," + ovirakenne +", " + tilausnumero + "/" + rivi + ", " + tilausnumero_vienti, font_small);
					cell.setPaddingTop(15);
					table.addCell(cell);
					cell = create_cell(pvm, font_small);
					cell.setPaddingTop(15);
					table.addCell(cell);
					table.completeRow();
					table.addCell(create_cell(merkki, font_small));

					//Tilaussarja
					String tilaussarja = ovi.getDokumenttiin_kuulumattomat_kentat().get("tilaussarja").getStringValue();
					cell = create_cell(tilaussarja, font_small);
					table.addCell(cell);
					
					table.completeRow();
					table.addCell(create_cell(koko + ", " + kaannos.hae(katisyys),
							font_small));
					table.completeRow();
					table.addCell(create_cell(kaannos.hae("SP") + ": " + sisavari + ", " + kaannos.hae("UP") + ": " + ulkovari,
							font_small));
					table.completeRow();
					Image barcodeimage = Liite_MYSQL_tarrat.create_image(
							canvas, barcode);
					//tarrakoko 100x30
		//			canvas.addImage(barcodeimage, 120, 0, 0, 40, 420, 70);
					//tarrakoko 100x22
//					canvas.addImage(barcodeimage, 120, 0, 0, 40, 420, 30);
					//tarrakoko 100x22 paranneltu
					canvas.addImage(barcodeimage, 165, 0, 0, 55, 400, 15);
					pdfdoc.add(table);
					pdfdoc.newPage();
				}
			}
			pdfdoc.close();
			facesContext.responseComplete();
			free_mem = rt.freeMemory();
			
			Basics.incinerate(kaannokset_view, db_ovihallinta);

		}

		catch (Exception e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
	}

	public static void tulosta_iso(List<Ovi2> ovet) {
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
			String filename = "tarrat_" + Liite_kokoonpanoluettelo_PDF.hae_tilaussarja_tiivis(ovet);
			response.setHeader("Content-Disposition",
					"attachment; filename=\""+filename + ".pdf\"");
			Rectangle pagesize = new Rectangle(600, 180);
			com.lowagie.text.Document pdfdoc = new com.lowagie.text.Document(
					pagesize, 0, 0, 0, 0);
			PdfWriter writer = com.lowagie.text.pdf.PdfWriter.getInstance(
					pdfdoc, response.getOutputStream());
			pdfdoc.open();
			pdfdoc.addCreationDate();
			pdfdoc.addTitle("Tarrat");
			pdfdoc.addCreator("Edux-ovet Oy");
			PdfContentByte canvas = writer.getDirectContent();
			Font font = FontFactory.getFont(FontFactory.TIMES_ROMAN, 20);
			font.setStyle(Font.BOLD);
			for (Ovi2 ovi : ovet) {
				String barcode = ovi.getDokumentin_kentat().get("viivakoodi")
						.getStringValue();
				String viivakoodi_levike = ovi.getDokumentin_kentat().get(
						"viivakoodi_levike").getStringValue();
				PdfPCell barcodecell = createBarcode_iso(canvas, barcode);
				PdfPCell barcodecell_levike = createBarcode_iso(canvas,
						viivakoodi_levike);
				SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
				String pvm = sdf.format(Calendar.getInstance().getTime());
				String tilausnumero = ovi.getDokumentin_kentat().get(
						"tilausnumero").getStringValue();
				int rivi = (int) ovi.getDokumentin_kentat().get("nro")
						.getDoubleValue();
				String ovimalli = ovi.getDokumenttiin_kuulumattomat_kentat()
						.get("ovimalli").getStringValue();
				// käyntiovi
				for (int i = 0; i < (int) ovi.getDokumentin_kentat().get("kpl")
						.getDoubleValue(); ++i) {
					PdfPTable table = luo_taulukko_yksi_sarake(0, 0);
					table.completeRow();
					table.addCell(create_double_cell(tilausnumero + "/" + rivi
							+ "  " + ovimalli + " (KÄYNTIOVI)", pvm, font));
					table.addCell(barcodecell);
					pdfdoc.add(table);
					pdfdoc.newPage();
				}
				// levike
				if (!"".equals(viivakoodi_levike)) {
					for (int i = 0; i < ovi.getDokumentin_kentat().get("kpl")
							.getDoubleValue(); ++i) {
						PdfPTable table = luo_taulukko_yksi_sarake(0, 0);
						table.completeRow();
						table.addCell(create_double_cell(tilausnumero + "/"
								+ rivi + "  " + ovimalli + " (LEVIKE)", pvm,
								font));
						table.addCell(barcodecell_levike);
						pdfdoc.add(table);
						pdfdoc.newPage();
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

	public static String limitText(String text) {
		if (text.length() > 35) {
			text = text.substring(0, 35);
		}
		return text;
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

	public static PdfPCell create_cell(String text, Font f) {
		PdfPCell cell = new PdfPCell(new Phrase(text, f));
		cell.setPaddingLeft(15);
		cell.setBorder(Cell.NO_BORDER);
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

	public static PdfPCell createBarcode_iso(PdfContentByte canvas, String code)
			throws DocumentException, IOException {
		Barcode39 code39 = new Barcode39();
		code39.setBaseline(-1);
		code39.setSize(24);
		code39.setBarHeight(80f);
		code39.setX(3.0f);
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

	public static PdfPTable luo_taulukko_kaksi_sarake2(int spacingafter,
			int spacingbefore) {
		PdfPTable table = new PdfPTable(2);
		try {
			float[] setti = new float[] { 2, 1 };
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

	public static PdfPTable luo_taulukko_kaksi_sarake3(int spacingafter,
			int spacingbefore) {
		PdfPTable table = new PdfPTable(2);
		try {
			float[] setti = new float[] { 30, 13 };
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

	public static PdfPTable luo_taulukko(int spacingafter, int spacingbefore) {
		PdfPTable table = new PdfPTable(3);
		try {
			float[] setti = new float[] { 5, 5, 5 };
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

	public static PdfPTable luo_taulukko2(int spacingafter, int spacingbefore) {
		PdfPTable table = new PdfPTable(1);
		try {
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return table;
	}
}
