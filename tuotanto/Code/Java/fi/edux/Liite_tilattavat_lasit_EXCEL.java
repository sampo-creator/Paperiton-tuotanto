package fi.edux;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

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

public class Liite_tilattavat_lasit_EXCEL implements Serializable{
	private static final long serialVersionUID = 1L;

	public static void tulosta(List<Solutyo> tyot, HashMap<String,String> cnc, HashMap<String,String> cnc_heloitus) {
		try {
			Calendar cal = Calendar.getInstance();
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm");
			String pvm = sdf.format(cal.getTime());
			String workbookName = "Tilattavat lasit " + pvm;
			Workbook wb = new XSSFWorkbook();

			CellStyle bold_text = wb.createCellStyle();
			Font bold_font = wb.createFont();
			bold_font.setBold(true);
			bold_text.setFont(bold_font);
			bold_text.setWrapText(true);

			Cell dataCell = null;
			int rowCount = 0;
			Sheet sheet1 = wb.createSheet("työt");
			sheet1.getPrintSetup().setLandscape(true);
			// ESITIEDOT
			Row row = sheet1.createRow(0);
			row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(1);
			dataCell.setCellValue("CNC");
			dataCell = row.createCell(2);
			dataCell.setCellValue("CNC-heloitus");
			dataCell = row.createCell(3);
			dataCell.setCellValue("Ovitunniste");
			dataCell = row.createCell(4);
			dataCell.setCellValue("Kpl");
			dataCell = row.createCell(5);
			dataCell.setCellValue("Tilaussarja");
			row = sheet1.createRow(++rowCount);
			for (Solutyo st: tyot) {
				dataCell = row.createCell(1);
				if(cnc.containsKey(st.getOviid())){
					dataCell.setCellValue("X");
				}

				dataCell = row.createCell(2);
				if(cnc_heloitus.containsKey(st.getOviid())){
					dataCell.setCellValue("X");
				}
				dataCell = row.createCell(3);
				dataCell.setCellValue(st.getOvinumero());
				dataCell = row.createCell(4);
				dataCell.setCellValue((int)st.getKpl());
				dataCell = row.createCell(5);
				dataCell.setCellValue(st.getTuotantosarjan_nimi());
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
