package fi.edux;

import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.TreeMap;
import java.util.Vector;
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

import testipackage.Ovi2;

import fi.sentatel.notesorm.Tietokantaolio;

import java.util.HashMap;

public class Hoylan_tyolista_EXCEL {

	public static void tulosta(TreeMap<String,Materiaalitieto> materiaalit,String viikko) {
		try {
			String workbookName = "Viikkolista höylälle (vko" + viikko + ")";
			Workbook wb = new XSSFWorkbook();

			CellStyle bold_text = wb.createCellStyle();
			Font bold_font = wb.createFont();
			bold_font.setBold(true);
			bold_text.setFont(bold_font);
			bold_text.setWrapText(true);
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm");

			Cell dataCell = null;
			Sheet sheet1 = wb.createSheet("ovien runkopuut"); 
			int rowCount = -1;
			Row row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(0);
			dataCell.setCellValue("materiaali");
			dataCell = row.createCell(1);
			dataCell.setCellValue("paksuus(mm)");
			dataCell = row.createCell(2);
			dataCell.setCellValue("leveys(mm)");
			dataCell = row.createCell(3);
			dataCell.setCellValue("pituus(m)");
			row = sheet1.createRow(++rowCount);
			for(String key: materiaalit.keySet()){
				Materiaalitieto mt = materiaalit.get(key);

				dataCell = row.createCell(0);
				dataCell.setCellValue(mt.getMateriaali());
				dataCell = row.createCell(1);
				dataCell.setCellValue((int) mt.getPaksuus());
				dataCell = row.createCell(2);
				dataCell.setCellValue((int) mt.getLeveys());
				dataCell = row.createCell(3);
				dataCell.setCellValue((int) mt.getPituus()/1000);
				row = sheet1.createRow(++rowCount);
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
