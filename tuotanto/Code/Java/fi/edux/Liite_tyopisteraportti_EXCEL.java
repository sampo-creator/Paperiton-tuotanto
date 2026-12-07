package fi.edux;

import java.util.Arrays;
import java.util.List;
import java.io.Serializable;
import java.text.SimpleDateFormat;

import javax.faces.context.FacesContext;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.util.HashMap;

public class Liite_tyopisteraportti_EXCEL implements Serializable{
	private static final long serialVersionUID = 1L;

	public static void tulosta(HashMap<String, Raportointirivi> raportti,
			Tuotannonohjaus to, String pvm) {
		try {

			String workbookName = "Työpisteraportti " + pvm;
			Workbook wb = new XSSFWorkbook();

			CellStyle bold_text = wb.createCellStyle();
			Font bold_font = wb.createFont();
			bold_font.setBold(true);
			bold_text.setFont(bold_font);
			bold_text.setWrapText(true);
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm");

			Cell dataCell = null;
			for (String key : raportti.keySet()) {
				Raportointirivi rr = raportti.get(key);
				int rowCount = 0;
				Sheet sheet1 = wb.createSheet(rr.getTyopisteen_nimi());
				sheet1.getPrintSetup().setLandscape(true);
				// ESITIEDOT
				Row row = sheet1.createRow(0);
				row = sheet1.createRow(++rowCount);

				for (Tyoinfo ti: rr.getTyot()) {
					dataCell = row.createCell(0);
					dataCell.setCellValue(ti.getTyonumero());
					dataCell = row.createCell(1);
					dataCell.setCellValue(ti.getKpl());
					row = sheet1.createRow(++rowCount);
				}
			}

			String fileName = workbookName + ".xlsx";

			// The Faces Context global object provides access to the servlet
			// environment via the external content
			FacesContext fc = FacesContext.getCurrentInstance();
			// The servlet's response object provides control to the response
			// object
			HttpServletResponse pageResponse = (HttpServletResponse) fc
					.getExternalContext().getResponse();
			// Get the output stream to stream binary data
			ServletOutputStream pageOutput = pageResponse.getOutputStream();
			;

			// Set the content type and headers
			pageResponse.setContentType("application/x-ms-excel");
			pageResponse.setHeader("Cache-Control", "no-cache");
			pageResponse.setHeader("Content-Disposition", "inline; filename="
					+ fileName);
			// Write the output, flush the buffer and close the stream
			wb.write(pageOutput);
			pageOutput.flush();
			pageOutput.close();

			// Terminate the request processing lifecycle.
			fc.responseComplete();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}