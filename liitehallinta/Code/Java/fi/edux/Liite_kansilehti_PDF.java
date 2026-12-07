package fi.edux;

import java.io.File;
import java.io.FileOutputStream;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletResponse;

import lotus.domino.Database;
import lotus.domino.Session;
import testipackage.Ovi2;
import testipackage.ENUMS.OVILUOKKA;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.TietokantaluokatPronet;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Basics;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.Tietokantaolio;

public class Liite_kansilehti_PDF {

	public static boolean siirra_tilaukset_tuotantoon(List<Ovi2> tilatut_ovet) {
		try{
			List<String> tilausnumerot = new Vector<String>();
			for(Ovi2 ovi: tilatut_ovet){
				String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
				if(!tilausnumerot.contains(tilausnumero)){
					tilausnumerot.add(tilausnumero);
				}
			}
			for(String tilausnumero: tilausnumerot){
				Tietokantaolio tilaus = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(tilausnumero, TIETOKANTALUOKKA.TILAUS, TietokantaluokatPronet.VIEW_TILAUS_BY_TILAUSNUMERO, TietokantaluokatPronet.PRONET);
				if(tilaus != null){
					tilaus.getDokumentin_kentat().get("tila").setStringValue("Tuotannossa");
					tilaus.tallenna_kaikki_tiedot();
				}
			}	
		}
		catch(Exception e){
			e.printStackTrace();
			return false;
		}
		return true;
	}

	public static void kansilehti(List<Ovi2> tilatut_ovet) {
		try {
			int ovien_kokonais_lkm = 0;
			for(Ovi2 ovi: tilatut_ovet){
				ovien_kokonais_lkm = ovien_kokonais_lkm + (int) ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
			}
			Runtime rt = Runtime.getRuntime();
			long free_mem = 0;
			free_mem = rt.freeMemory();

			String tuotantoviikko2 = "";
			if(tilatut_ovet.size() > 0){
				tuotantoviikko2 = tilatut_ovet.get(0).hae_tuotantoviikko();
			}
			
			Document pdfdoc = null;
			PdfWriter writer = null;
			FacesContext facesContext = null;

			facesContext = FacesContext.getCurrentInstance();
			HttpServletResponse response = (HttpServletResponse) facesContext
					.getExternalContext().getResponse();
			response.setHeader("Cache-Control", "no-cache");
			response.setDateHeader("Expires", -1);
			response.setContentType("application/pdf");
			String filename = "kansilehti_" + Liite_kokoonpanoluettelo_PDF.hae_tilaussarja_tiivis(tilatut_ovet);
			response.setHeader("Content-Disposition",
					"attachment; filename=\"" + filename + ".pdf\"");
			pdfdoc = new com.lowagie.text.Document(PageSize.A4, 36, 36, 85, 55);
			writer = com.lowagie.text.pdf.PdfWriter.getInstance(pdfdoc,
					response.getOutputStream());
			DecimalFormat df2 = new DecimalFormat("#.###");
			Font font_bold = new com.lowagie.text.Font(1, 9, Font.BOLD);
			Font font_normal = new com.lowagie.text.Font(1, 9);
			Basics perus = new Basics();
//			Database db = perus.getDatabase();
			Session session = perus.getSession();
			Font font_b = new com.lowagie.text.Font(1, 12, Font.BOLD);
			Font font_small = new com.lowagie.text.Font(1, 9);
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
			Calendar tanaan = Calendar.getInstance();
			tanaan.add(Calendar.WEEK_OF_YEAR, -1);

			// YLä- JA ALATUNNISTEET ->
			PdfPTable table = null;
			table = new PdfPTable(3);
			table.setTotalWidth(new float[] { 174f, 174f, 174f });
			table.getDefaultCell().setBorder(0);
			table.getDefaultCell().setBorderWidthTop(1);
			table.getDefaultCell().setPaddingTop(10);
			table
					.addCell(Apufunktiot.txt(
							"Edux-ovet Oy\nVälikyläntie 541\n85500 NIVALA",
							font_small));
			table.addCell(Apufunktiot.txt("www.edux.fi", font_small));
			table.addCell(Apufunktiot.txt("Y-tunnus: 07923924", font_small));
			FooterTable event = new FooterTable(table);
			table = new PdfPTable(3);
			table.setTotalWidth(new float[] { 200f, 280f, 38f });
			table.getDefaultCell().setBorder(0);
			table.getDefaultCell().setBorderWidthBottom(1);
			table.getDefaultCell().setPadding(10);
			table.getDefaultCell().setPaddingTop(20);

			Font font_small_bold = new com.lowagie.text.Font(1, 9, Font.BOLD);
			
			String tilaussarja = "";
			for(Ovi2 ovi: tilatut_ovet){
				tilaussarja = ovi.getDokumenttiin_kuulumattomat_kentat().get("tilaussarja").getStringValue().trim();
			}
			
			String solu2 = "Edux-ovet Oy\n" + tilaussarja + "\nOvia: " + ovien_kokonais_lkm + "kpl\nPvm: "
					+ sdf.format(tanaan.getTime()) + "\n" + "Tuotantoviikko: " + tuotantoviikko2;
			// String solu2 = "Edux-ovet Oy\nPvm: " +
			// sdf.format(tanaan.getTime() + "\n" + tilaussarja);
			table.addCell(Apufunktiot.txt(solu2, font_normal));

			table.addCell(Apufunktiot.txt("Tilaussarja: " + tilaussarja, font_b));
			// table.addCell(Apufunktiot.txt(tilaussarja,font_normal));
			table.completeRow();
			event.setHeaderTable(table);
			writer.setPageEvent(event);
			// <- YLä- JA ALATUNNISTEET

			pdfdoc.open();
			pdfdoc.addCreationDate();
			pdfdoc.addTitle("Tilaussarjan kansislehti");
			pdfdoc.addCreator("Edux-ovet Oy");

			PdfPTable taulukko = luo_taulukko(0,0);
			taulukko.addCell(Apufunktiot.txt("Tilaus", font_small_bold));
			taulukko.addCell(Apufunktiot.txt("Rivi", font_small_bold));
			taulukko.addCell(Apufunktiot.txt("Ovimalli", font_small_bold));
//			taulukko.addCell(Apufunktiot.txt("Kätisyys", font_small_bold));
//			taulukko.addCell(Apufunktiot.txt("Oviluokka", font_small_bold));
			taulukko.addCell(Apufunktiot.txt("Merkki", font_small_bold));
			taulukko.addCell(Apufunktiot.txt("Rakenne", font_small_bold));
			taulukko.addCell(Apufunktiot.txt("Väri", font_small_bold));
			taulukko.addCell(Apufunktiot.txt("Kpl", font_small_bold));
			taulukko.addCell(Apufunktiot.txt("Ovimitat", font_small_bold));
			taulukko.completeRow();
			String edellinen_tilausnumero = null;
//			for(int i = 0; i < 2000; ++i){
			for(Ovi2 ovi: tilatut_ovet){
				String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
//				if(!tilausnumero.equals(edellinen_tilausnumero)){
//					taulukko.addCell(Apufunktiot.txt("Tilausnumero: " + tilausnumero, font_small_bold));
//					taulukko.completeRow();
//				}
				edellinen_tilausnumero = tilausnumero;
				HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi);
				double ovileveys = ovi.getDokumentin_kentat().get("ovileveys").getDoubleValue();
				double ovikorkeus = ovi.getDokumentin_kentat().get("ovikorkeus").getDoubleValue();
				String ovimitat = Formatointi.format4(ovileveys) + " X " + Formatointi.format4(ovikorkeus);
				String kpl = Integer.toString((int) ovi.getDokumentin_kentat().get("kpl").getDoubleValue());
				tilaussarja = ovi.getDokumenttiin_kuulumattomat_kentat().get("tilaussarja").getStringValue();
				Integer rivinumero = (int) ovi.getDokumentin_kentat().get("nro").getDoubleValue();
				taulukko.addCell(Apufunktiot.txt(tilausnumero, font_small));
				taulukko.addCell(Apufunktiot.txt(Integer.toString(rivinumero), font_small));
				taulukko.addCell(Apufunktiot.txt(ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue(), font_small));
//				taulukko.addCell(Apufunktiot.txt(ovi.getOvikatisyys().toString(), font_small));
//				taulukko.addCell(Apufunktiot.txt(ovi.getOviluokka().toString(), font_small));
				taulukko.addCell(Apufunktiot.txt(ovi.getDokumenttiin_kuulumattomat_kentat().get("merkki").getStringValue(), font_small));
				taulukko.addCell(Apufunktiot.txt(ovi.getRakenne().toString(), font_small));
				taulukko.addCell(Apufunktiot.txt(varit.get("ulkovari"), font_small));
				taulukko.addCell(Apufunktiot.txt(kpl, font_small));
				taulukko.addCell(Apufunktiot.txt(ovimitat, font_small));
				taulukko.completeRow();
				
			}
//			}
			pdfdoc.add(taulukko);

			pdfdoc.close();
			facesContext.responseComplete();
			pdfdoc = null;
			
			free_mem = rt.freeMemory(); 

//			Basics.incinerate(db);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	


	public static PdfPTable luo_taulukko(int spacingafter, int spacingbefore){
		PdfPTable table = new PdfPTable(8);
		try {
			float[] setti = new float[]{2,1,3,2,5,4,1,3};
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
		    table.setTotalWidth((float)(PageSize.A4.getWidth()*0.85));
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
}
