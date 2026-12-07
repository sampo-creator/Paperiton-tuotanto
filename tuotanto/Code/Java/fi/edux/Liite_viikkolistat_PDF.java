package fi.edux;

import java.awt.Color;
import java.io.Serializable;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletResponse;

import lotus.domino.Session;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

public class Liite_viikkolistat_PDF implements Serializable {
	private static final long serialVersionUID = 1L;

	public static void tulosta(Tuotannonohjaus_cacheton toc) {
		try {
			Document pdfdoc = null;
			FacesContext facesContext = null;
			PdfWriter writer = null;
			
			facesContext = FacesContext.getCurrentInstance();
			HttpServletResponse response = (HttpServletResponse) facesContext
					.getExternalContext().getResponse();
			response.setHeader("Cache-Control", "no-cache");
			response.setDateHeader("Expires", -1);
			response.setContentType("application/pdf");
			String filename = "tyolistat";
			response.setHeader("Content-Disposition", "attachment; filename=\""
					+ filename + ".pdf\"");
			pdfdoc = new com.lowagie.text.Document(PageSize.A4.rotate(), 36, 36, 36, 36);
			
			writer = com.lowagie.text.pdf.PdfWriter.getInstance(pdfdoc,
					response.getOutputStream());
			Font font_bold = new com.lowagie.text.Font(1, 7, Font.BOLD);
			Font font_normal = new com.lowagie.text.Font(1,6);
			Font font_urgent = new com.lowagie.text.Font(1,6);
			font_urgent.setColor(Color.RED);
			Basics perus = new Basics();
			Font font_b = new com.lowagie.text.Font(1, 12, Font.BOLD);
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm");
			Calendar tanaan = Calendar.getInstance();
			tanaan.add(Calendar.WEEK_OF_YEAR, -1);

			pdfdoc.open();
			pdfdoc.addCreationDate();
			pdfdoc.addTitle("Työlistat");
			pdfdoc.addCreator("Edux-ovet Oy");

			for (Tyopiste tp : toc.tyopistelista()) {
				PdfPTable taulukko = luo_taulukko(0, 0);
				HashMap<String, List<Sarjatieto>> sarjat_paivittain = toc
						.hae_tyolista(tp.getTyopisteid(),false, null);
				boolean on_dataa = false;
				for (String pvm : sarjat_paivittain.keySet()) {
					List<Sarjatieto> lista = sarjat_paivittain.get(pvm);
					if (lista.size() > 0) {
						on_dataa = true;
						break;
					}
				}

				if (on_dataa) {
					PdfPCell cell = new PdfPCell();
					cell.setPaddingBottom(20);
					cell.setBorder(PdfPCell.NO_BORDER);
					cell.addElement(Liite_viikkolistat_PDF.txt(tp.getNimi(),
							font_b));
					cell.addElement(Liite_viikkolistat_PDF.txt(sdf.format(Calendar.getInstance().getTime()),
							font_normal));
					taulukko.addCell(cell);
					taulukko.completeRow();
					for (String pvm : sarjat_paivittain.keySet()) {
						List<Sarjatieto> lista = sarjat_paivittain.get(pvm);
						Collections.sort(lista,Tuotannonohjaus_cacheton.sarjavertailu);
						PdfPTable taulukko2 = luo_taulukko2(0, 0);
						taulukko2.addCell(Liite_viikkolistat_PDF.txt(pvm,
								font_bold));
						for (Sarjatieto st : lista) {
							if(st.isKiireellinen()){
								taulukko2.addCell(Liite_viikkolistat_PDF.txt(st.getSarjan_nimi(),
										font_urgent));
							}
							else{
								taulukko2.addCell(Liite_viikkolistat_PDF.txt(st.getSarjan_nimi(),
										font_normal));
							}
						}
						taulukko.addCell(taulukko2);
					}
					taulukko.completeRow();
					pdfdoc.add(taulukko);
					pdfdoc.newPage();
				}
			}

			pdfdoc.close();
			facesContext.responseComplete();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static Paragraph txt(String teksti, Font font) {

		return new com.lowagie.text.Paragraph(teksti, font);
	}

	public static PdfPTable luo_taulukko(int spacingafter, int spacingbefore) {
		PdfPTable table = new PdfPTable(6);
		try {
			float[] setti = new float[] { 1, 1, 1, 1, 1, 1 };
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
			table.setTotalWidth((float) (PageSize.A4.getHeight() * 0.95));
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
			table.setTotalWidth((float) (PageSize.A4.getHeight() * 0.95 / 6));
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
