package test;

import java.io.File;
import java.io.FileOutputStream;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

import testipackage.ENUMS.RAKENNE;

import com.lowagie.text.Cell;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

public class Test {


	public static String LAMMONLAPAISYKERROIN = "lammonlapaisykerroin";
	public static String ILMANPITAVYYS = "ilmanpitavyys";
	public static String SATEENPITAVYYS = "sateenpitavyys";
	public static String DOP = "dop";

	public static HashMap<String, String> ce_tiedot(String rakenne) {
		HashMap<String, String> map = new HashMap<String, String>();
		map.put(LAMMONLAPAISYKERROIN, "-");
		map.put(ILMANPITAVYYS, "-");
		map.put(SATEENPITAVYYS, "-");
		map.put(DOP, "-");
		
		return map;
	}

	public static Document tulosta_ce(String barcode) {
		Document pdfdoc = null;
		try {
			Runtime rt = Runtime.getRuntime();
			long free_mem = 0;
			free_mem = rt.freeMemory();
			DecimalFormat df = new DecimalFormat("#");
			Rectangle pagesize = new Rectangle(600, 180);
			String temp = java.lang.System.getProperty("java.io.tmpdir");
			File file = new File(temp + "/ce_sticker_temp.pdf");
			FileOutputStream fileout = new FileOutputStream(file);
			pdfdoc = new Document(pagesize, 0, 0, 0, 0);
			PdfWriter writer = PdfWriter.getInstance(pdfdoc, fileout);
			
			pdfdoc.open();
			pdfdoc.addCreationDate();
			pdfdoc.addTitle("CE");
			pdfdoc.addCreator("Edux-ovet Oy");

			Font font_small = FontFactory.getFont(FontFactory.TIMES_ROMAN, 11, Font.BOLD);
			
			int year = Calendar.getInstance().get(Calendar.YEAR);
			String laitoksen_tunnusnumero = "NB: 0809";
			String valmistajan_yhteystiedot = "Edux-ovet Oy, Välikyläntie 541, FI-85500, Nivala";
			String hen = "EN 14351-1";
			String kayttotarkoitus = "Aiottu käyttötarkoitus: Asuin- liike- ja muut rakennusten sisäänkäyntiovet lukuun ottamatta palo/savuosastointia ja poistumisteitä";

					HashMap<String, String> ce_tiedot = ce_tiedot("Parvekeovi- ulospäinaukeava");

					String yhteyshenkilo = "YHTEYSHENKILO";
					if ("".equals(yhteyshenkilo.trim())) {
						yhteyshenkilo = "Ei yhteyshenkilöä";
					}
					String merkki = "MERKKI";
					if ("".equals(merkki.trim())) {
						merkki = "Ei merkkiä";
					}
					yhteyshenkilo = limitText(yhteyshenkilo);
					merkki = limitText(merkki);
					String tilausnumero = "TILAUSNUMERO";
					int rivi = 1;
					String ovileveys = "OVILEVEYS";
					String ovikorkeus = "OVIKORKEUS";
					String ovimalli = "OVIMALLI";
					String ovirakenne = "OVIRAKENNE";
					String koko = ovileveys + "x" + ovikorkeus;
					String katisyys = "KATISYYS";
					SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
					String pvm = sdf.format(Calendar.getInstance().getTime());

					PdfPTable table = Test
							.luo_taulukko_kaksi_sarake3(10, 10);
					
					PdfPCell cell = null;
//					cell = create_cell("CE, " + year + ", "
//							+ laitoksen_tunnusnumero, font_small);
//					cell.setPaddingTop(10);
//					table.addCell(cell);
//					table.completeRow();
					table.addCell(create_cell(valmistajan_yhteystiedot,
							font_small));
					table.addCell(create_cell("CE, " + year + ", "
							+ laitoksen_tunnusnumero,
							font_small));
					table.completeRow();
					table.addCell(create_cell("DoP: " + ce_tiedot.get("DOP")
							+ " Edux", font_small));
					table.completeRow();
					table.addCell(create_cell(hen, font_small));
					table.completeRow();
					table.addCell(create_cell("Tilausnumero/rivi: " + tilausnumero + "/" + rivi,
							font_small));
					table.completeRow();
					table.addCell(create_cell(kayttotarkoitus, font_small));
					table.completeRow();
					table.addCell(create_cell(ce_tiedot
							.get("LAMMONLAPAISYKERROIN"), font_small));
					table.completeRow();
					table.addCell(create_cell(ce_tiedot.get("ILMANPITAVYYS"),
							font_small));
					table.completeRow();
					table.addCell(create_cell(ce_tiedot.get("SATEENPITAVYYS"),
							font_small));
//					table.completeRow();
					table.addCell(create_cell("http://www.edux.fi/ce.html",
							font_small));
					table.completeRow();

//					canvas.addImage(ce_image, 80, 0, 0, 60, 475, 80);

					pdfdoc.add(table);
					pdfdoc.newPage();
		
			pdfdoc.close();
//			facesContext.responseComplete();
			free_mem = rt.freeMemory();
		
			writer.close();
		}

		catch (Exception e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		return pdfdoc;
	}


	public static PdfPCell create_cell(String text, Font f) {
		PdfPCell cell = new PdfPCell(new Phrase(text, f));
		cell.setPaddingLeft(15);
		cell.setBorder(Cell.NO_BORDER);
		cell.setHorizontalAlignment(Element.ALIGN_CENTER);
		return cell;
	}


	public static String limitText(String text) {
		if (text.length() > 35) {
			text = text.substring(0, 35);
		}
		return text;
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
	

	public static String format4(Double arvo){
		DecimalFormat df2 = new DecimalFormat("#"); 
		return df2.format(arvo);
	}
}
