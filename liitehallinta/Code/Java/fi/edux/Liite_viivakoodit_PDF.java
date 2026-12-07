package fi.edux;

import java.awt.Color;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;

import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletResponse;
import javax.swing.border.Border;

import testipackage.ENUMS;
import testipackage.Ovi2;
import testipackage.ENUMS.OVILUOKKA;
import testipackage.ENUMS.PARIOVITIETO;
import testipackage.ENUMS.RAKENNE;

import com.lowagie.text.Cell;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.pdf.Barcode;
import com.lowagie.text.pdf.Barcode128;
import com.lowagie.text.pdf.BarcodeEAN;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import fi.customer.notesorm.Apufunktiot;
import fi.edux.FooterTable;
import fi.edux.Formatointi;

public class Liite_viivakoodit_PDF{
	

	
	public static void tulosta(Vector<Ovi2> tilatut_ovet) {
	try {
		Runtime rt = Runtime.getRuntime(); 
		long free_mem = 0;
		free_mem = rt.freeMemory(); 
		DecimalFormat df = new DecimalFormat("#"); 
		FacesContext facesContext = FacesContext.getCurrentInstance();
		// Set response header values
		HttpServletResponse response = (HttpServletResponse) facesContext.getExternalContext().getResponse();
		response.setHeader("Cache-Control", "no-cache");
		response.setDateHeader("Expires", -1);
		response.setContentType("application/pdf");
		String filename = "viivakoodit_" + Liite_kokoonpanoluettelo_PDF.hae_tilaussarja_tiivis(tilatut_ovet);
		response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + ".pdf\"" );
		com.lowagie.text.Document pdfdoc = new com.lowagie.text.Document(PageSize.A4, 0, 0, 40, 40);
		PdfWriter writer = com.lowagie.text.pdf.PdfWriter.getInstance(pdfdoc,response.getOutputStream());

	        

			pdfdoc.open();
			pdfdoc.addCreationDate();
			pdfdoc.addTitle("Viivakoodit"); 
			pdfdoc.addCreator("Edux-ovet Oy");	

			PdfContentByte canvas = writer.getDirectContent();

			
			PdfPTable table = luo_taulukko(0,0);
			table.completeRow();
			int colCount = 0;
			for(int i = 0; i <11; ++i){
				for (Ovi2 ovi : tilatut_ovet){
					//Otsikkorivit
					String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
					Integer rivi = (int) ovi.getDokumentin_kentat().get("nro").getDoubleValue();
					String ID = tilausnumero + "/" + rivi;
					PdfPCell barcode = createBarcode(canvas, ID);
					table.addCell(barcode);
					++colCount;
					if(colCount == 3){
						table.completeRow();
						pdfdoc.add(table);
						table = luo_taulukko(0,35);
						colCount = 0;
					}
				}
			}
			if(colCount == 1 && colCount == 2){
				table.completeRow();
				pdfdoc.add(table);
			}
			
				
		//VALMIS
//		printtaa("vaihe5");
		pdfdoc.close();
//		printtaa("vaihe6");
		facesContext.responseComplete();
//		printtaa("vaihe7");

		free_mem = rt.freeMemory(); 

	}

	catch (Exception e1) {
		// TODO Auto-generated catch block
		e1.printStackTrace();
	}
	}	
 
    public static PdfPCell createBarcode(PdfContentByte canvas, String code) throws DocumentException, IOException {
        Barcode128 code128 = new Barcode128();
        code128.setBaseline(-1);
        code128.setSize(12);
        code128.setCode(code);
        code128.setCodeType(Barcode128.CODE128);
        Image code128Image = code128.createImageWithBarcode(canvas, null, null);
        PdfPCell cell = new PdfPCell(code128Image);
        cell.setBorder(Cell.NO_BORDER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        return cell;
    }


public static PdfPTable luo_taulukko(int spacingafter, int spacingbefore){
	PdfPTable table = new PdfPTable(3);
	try {
		float[] setti = new float[]{5,5,5};
		table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
	    table.setTotalWidth((float)(PageSize.A4.getWidth()));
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
