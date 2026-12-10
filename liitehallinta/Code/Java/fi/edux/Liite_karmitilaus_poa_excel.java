package fi.edux;

import java.io.IOException;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import javax.faces.context.FacesContext;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.PrintSetup;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.edux.Formatointi;
import fi.edux.Liite_karmitilaus_EXCEL.SARAKKEET_EDUX;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;

import testipackage.Ovi2;
import testipackage.ENUMS.KATISYYS;
import testipackage.ENUMS.OVILUOKKA;
import testipackage.ENUMS.PARIOVITIETO;
import testipackage.ENUMS.RAKENNE;

public class Liite_karmitilaus_poa_excel {
	
	public static String NOSTOSARANA_110KS_VALINTAID = "E4B40B8AEDEC175EC225847F002473AA";

	public static void tulosta_skaalan_versio(Vector<Ovi2> ovet){

		try {

			String toimitusviikko = "";
			if(ovet.size() > 0){
				toimitusviikko = ovet.get(0).hae_tuotantoviikko2();
			}
			
			String workbookName = "Karmitilaus_EDUX";
			//Create a new workbook object from the poi library
			Workbook wb = new XSSFWorkbook();
			//Create additional sheets using same sytnax and different sheet name
			Sheet sheet1 = wb.createSheet("POA-karmit");
			sheet1.getPrintSetup().setLandscape(true);
			 
			//Create helper class and styles for dates
			CellStyle dateStyle = wb.createCellStyle();
			DataFormat dataFormat = wb.createDataFormat();
			dateStyle.setDataFormat(dataFormat.getFormat("m/d/yy"));
			
			CellStyle sub_header = wb.createCellStyle();
//			Font sub_header_font = wb.createFont();
//			sub_header.setBottomBorderColor((short) Font.COLOR_NORMAL);
//			sub_header.setFont(sub_header_font);
			 
			CellStyle bold_text = wb.createCellStyle();
			Font bold_font = wb.createFont();
			bold_font.setBold(true);
			bold_text.setFont(bold_font);
			bold_text.setWrapText(true);
			bold_text.setAlignment(HorizontalAlignment.CENTER);

	        CellStyle cs = wb.createCellStyle();
	        cs.setAlignment(HorizontalAlignment.CENTER);

			//initialize the row and cell counters
			int rowCount=0;
			Cell dataCell = null;
			
			//ESITIEDOT
//			sheet1.createFreezePane(0,14);
			Row row = sheet1.createRow(0);

			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Tuotantoviikko");
	        dataCell = row.createCell(1);
	        dataCell.setCellValue(ovet.get(0).hae_tuotantoviikko2());
	        
			row = sheet1.createRow(++rowCount);
			row = sheet1.createRow(++rowCount);
			
			List<Tietokantaolio> tilaussarjat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA, "TilaussarjatByTilaussarjaID", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			HashMap<String, Tietokantaolio> tilaussarjatByTilaussarjaid = TietokantaKasittelyHelper.muodosta_listasta_map(tilaussarjat);
			

			List<SARAKKEET_EDUX> karmisarakkeet = Arrays.asList(
					SARAKKEET_EDUX.TILAUSSARJA,
					SARAKKEET_EDUX.MERKKI,
					SARAKKEET_EDUX.TILAUSNUMERO,
					SARAKKEET_EDUX.RIVI,
					SARAKKEET_EDUX.KATISYYS,
					SARAKKEET_EDUX.KPL,
					SARAKKEET_EDUX.KARMITYYPPI,
					SARAKKEET_EDUX.KARMISYVYYS,
					SARAKKEET_EDUX.KARMILEVEYS,
					SARAKKEET_EDUX.KARMIKORKEUS,
					SARAKKEET_EDUX.VARI_SISA,
					SARAKKEET_EDUX.VARI_ULKO,
					SARAKKEET_EDUX.MUUTA,
					SARAKKEET_EDUX.VIIVAKOODI
			);
			
			for(int j = 0 ; j < karmisarakkeet.size() ; j++){
		        dataCell = row.createCell(j);
		        dataCell.setCellValue(karmisarakkeet.get(j).toString());
		        dataCell.setCellStyle(sub_header);
			}
			//LAJITELLAAN OVET
			Collections.sort(ovet, OVILAJITTELU);

			Vector<Ovi2> karmilliset_ovet = new Vector<Ovi2>();
			for(Ovi2 ovi: ovet){
				if(!"Karmi: EI KARMIA".equals(ovi.hae_karmitieto_kokoonpanolappu())){
					karmilliset_ovet.add(ovi);
				}
			}
			Liite_karmitilaus_poa_excel.tayta_sarakkeet_edux(cs,tilaussarjatByTilaussarjaid,karmisarakkeet, sub_header, rowCount, dataCell, row, sheet1, karmilliset_ovet);
	        
	        
//			for(int j = 0 ; j < karmisarakkeet.size() ; j++){
//				sheet1.autoSizeColumn(j);
//			}
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet1);
			
			//kynnykset
			

			List<SARAKKEET_EDUX> kynnyssarakkeet = Arrays.asList(
					SARAKKEET_EDUX.TILAUSSARJA,
					SARAKKEET_EDUX.MERKKI,
					SARAKKEET_EDUX.TILAUSNUMERO,
					SARAKKEET_EDUX.RIVI,
//					SARAKKEET_EDUX.KATISYYS,
					SARAKKEET_EDUX.KPL,
					SARAKKEET_EDUX.KARMISYVYYS,
					SARAKKEET_EDUX.KYNNYKSEN_TYYPPI,
					SARAKKEET_EDUX.KYNNYKSEN_PITUUS,
					SARAKKEET_EDUX.MUUTA,
					SARAKKEET_EDUX.VIIVAKOODI
			);
			
			rowCount = 0;
			Sheet sheet2 = wb.createSheet("POA-kynnykset");
			sheet2.getPrintSetup().setLandscape(true);
			row = sheet2.createRow(++rowCount);

	        dataCell = row.createCell(0);
	        dataCell.setCellValue("Tuotantoviikko: " + ovet.get(0).hae_tuotantoviikko2());
			row = sheet2.createRow(++rowCount);
			row = sheet2.createRow(++rowCount);
			
			for(int j = 0 ; j < kynnyssarakkeet.size() ; j++){
		        dataCell = row.createCell(j);
		        dataCell.setCellValue(kynnyssarakkeet.get(j).toString());
		        dataCell.setCellStyle(sub_header);
			}

			Vector<Ovi2> kynnykselliset_ovet = new Vector<Ovi2>();
			for(Ovi2 ovi: ovet){
				if(!"Kynnys: EI KYNNYSTÄ".equals(ovi.hae_kynnystieto_kokoonpanolappu())){
					kynnykselliset_ovet.add(ovi);
				}
			}
			Liite_karmitilaus_poa_excel.tayta_sarakkeet_edux(cs,tilaussarjatByTilaussarjaid,kynnyssarakkeet, sub_header, rowCount, dataCell, row, sheet2, kynnykselliset_ovet);

//			for(int j = 0 ; j < kynnyssarakkeet.size() ; j++){
//				sheet2.autoSizeColumn(j);
//			}
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet2);

			sheet1.setFitToPage(true);
			PrintSetup ps = sheet1.getPrintSetup();
			ps.setFitWidth( (short) 1);
			ps.setFitHeight( (short) 0);

			sheet2.setFitToPage(true);
			PrintSetup ps2 = sheet2.getPrintSetup();
			ps2.setFitWidth( (short) 1);
			ps2.setFitHeight( (short) 0);
			
			String fileName = workbookName+".xlsx";
				 
			// The Faces Context global object provides access to the servlet environment via the external content
			FacesContext fc = FacesContext.getCurrentInstance();
//			ExternalContext extCont = fc.getExternalContext();
			// The servlet's response object provides control to the response object
			HttpServletResponse pageResponse = (HttpServletResponse) fc.getExternalContext().getResponse();
			//Get the output stream to stream binary data
			ServletOutputStream pageOutput = pageResponse.getOutputStream();;
			 
			// Set the content type and headers
			pageResponse.setContentType("application/x-ms-excel");
			pageResponse.setHeader("Cache-Control", "no-cache");
			pageResponse.setHeader("Content-Disposition","inline; filename=" + fileName);
			//Write the output, flush the buffer and close the stream
			wb.write(pageOutput);
			pageOutput.flush();
			pageOutput.close();
			 
			//  Terminate the request processing lifecycle.
			fc.responseComplete();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} 
	}

	public static void tulosta_eduxin_versio(Vector<Ovi2> ovet){

		try {

			String toimitusviikko = "";
			if(ovet.size() > 0){
				toimitusviikko = Viikkotilaus.toimitusviikko(ovet.get(0).hae_tuotantoviikko2());
			}
			
			String workbookName = "Karmitilaus_EDUX_" + Liite_kokoonpanoluettelo_PDF.hae_tilaussarja_tiivis(ovet);
			//Create a new workbook object from the poi library
			Workbook wb = new XSSFWorkbook();
			//Create additional sheets using same sytnax and different sheet name
			Sheet sheet1 = wb.createSheet("POA-karmit");
			sheet1.getPrintSetup().setLandscape(true);
			 
			//Create helper class and styles for dates
			CellStyle dateStyle = wb.createCellStyle();
			DataFormat dataFormat = wb.createDataFormat();
			dateStyle.setDataFormat(dataFormat.getFormat("m/d/yy"));
			
			CellStyle sub_header = wb.createCellStyle();
			sub_header.setAlignment(HorizontalAlignment.CENTER);
//			Font sub_header_font = wb.createFont();
//			sub_header.setBottomBorderColor((short) Font.COLOR_NORMAL);
//			sub_header.setFont(sub_header_font);

			 
			CellStyle bold_text = wb.createCellStyle();
			Font bold_font = wb.createFont();
			bold_font.setBold(true);
			bold_text.setFont(bold_font);
			bold_text.setWrapText(true);
			bold_text.setAlignment(HorizontalAlignment.CENTER);

	        CellStyle cs = wb.createCellStyle();
	        cs.setAlignment(HorizontalAlignment.CENTER);

			//initialize the row and cell counters
			int rowCount=0;
			Cell dataCell = null;
			
			//ESITIEDOT
//			sheet1.createFreezePane(0,14);
			Row row = sheet1.createRow(0);
			
			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Tilaussarja");
	        dataCell = row.createCell(1);
			dataCell.setCellValue(Liite_kokoonpanoluettelo_PDF
					.hae_tilaussarja(ovet));

			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Tuotantoviikko");
	        dataCell = row.createCell(1);
	        dataCell.setCellValue(Viikkotilaus.tuotantoviikko(ovet.get(0).hae_tuotantoviikko2()));
	        
			row = sheet1.createRow(++rowCount);
			row = sheet1.createRow(++rowCount);
			
			List<Tietokantaolio> tilaussarjat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA, "TilaussarjatByTilaussarjaID", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			HashMap<String, Tietokantaolio> tilaussarjatByTilaussarjaid = TietokantaKasittelyHelper.muodosta_listasta_map(tilaussarjat);
			
			List<SARAKKEET_EDUX> karmisarakkeet = Arrays.asList(
					SARAKKEET_EDUX.MERKKI,
					SARAKKEET_EDUX.TILAUSNUMERO,
					SARAKKEET_EDUX.RIVI,
					SARAKKEET_EDUX.KATISYYS,
					SARAKKEET_EDUX.KPL,
					SARAKKEET_EDUX.KARMITYYPPI,
					SARAKKEET_EDUX.KARMISYVYYS,
					SARAKKEET_EDUX.KARMILEVEYS,
					SARAKKEET_EDUX.KARMIKORKEUS,
					SARAKKEET_EDUX.VARI_SISA,
					SARAKKEET_EDUX.VARI_ULKO,
					SARAKKEET_EDUX.MUUTA,
					SARAKKEET_EDUX.VIIVAKOODI
			);
			
			for(int j = 0 ; j < karmisarakkeet.size() ; j++){
		        dataCell = row.createCell(j);
		        dataCell.setCellValue(karmisarakkeet.get(j).toString());
		        dataCell.setCellStyle(sub_header);
			}
			//LAJITELLAAN OVET
			Collections.sort(ovet, Viikkotilaus.<Ovi2>lajittelu(OVILAJITTELU));

			Vector<Ovi2> karmilliset_ovet = new Vector<Ovi2>();
			for(Ovi2 ovi: ovet){
				if(!"Karmi: EI KARMIA".equals(ovi.hae_karmitieto_kokoonpanolappu())){
					karmilliset_ovet.add(ovi);
				}
			}
			Liite_karmitilaus_poa_excel.tayta_sarakkeet_edux(cs, tilaussarjatByTilaussarjaid,karmisarakkeet, sub_header, rowCount, dataCell, row, sheet1, karmilliset_ovet);
	        
	        
//			for(int j = 0 ; j < karmisarakkeet.size() ; j++){
//				sheet1.autoSizeColumn(j);
//			}
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet1);
			
			//kynnykset

			List<SARAKKEET_EDUX> kynnyssarakkeet = Arrays.asList(
					SARAKKEET_EDUX.MERKKI,
					SARAKKEET_EDUX.TILAUSNUMERO,
					SARAKKEET_EDUX.RIVI,
//					SARAKKEET_EDUX.KATISYYS,
					SARAKKEET_EDUX.KPL,
					SARAKKEET_EDUX.KARMISYVYYS,
					SARAKKEET_EDUX.KYNNYKSEN_TYYPPI,
					SARAKKEET_EDUX.KYNNYKSEN_PITUUS,
					SARAKKEET_EDUX.MUUTA,
					SARAKKEET_EDUX.VIIVAKOODI
			);
			
			rowCount = 0;
			Sheet sheet2 = wb.createSheet("POA-kynnykset");
			sheet2.getPrintSetup().setLandscape(true);
			row = sheet2.createRow(++rowCount);
			
			row = sheet2.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Tilaussarja");
	        dataCell = row.createCell(1);
			dataCell.setCellValue(Liite_kokoonpanoluettelo_PDF
					.hae_tilaussarja(ovet));

			row = sheet2.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellValue("Tuotantoviikko: " + Viikkotilaus.tuotantoviikko(ovet.get(0).hae_tuotantoviikko2()));
			row = sheet2.createRow(++rowCount);
			row = sheet2.createRow(++rowCount);
			
			for(int j = 0 ; j < kynnyssarakkeet.size() ; j++){
		        dataCell = row.createCell(j);
		        dataCell.setCellValue(kynnyssarakkeet.get(j).toString());
		        dataCell.setCellStyle(sub_header);
			}

			Vector<Ovi2> kynnykselliset_ovet = new Vector<Ovi2>();
			for(Ovi2 ovi: ovet){
				if(!"Kynnys: EI KYNNYSTÄ".equals(ovi.hae_kynnystieto_kokoonpanolappu())){
					kynnykselliset_ovet.add(ovi);
				}
			}
			Liite_karmitilaus_poa_excel.tayta_sarakkeet_edux(cs, tilaussarjatByTilaussarjaid,kynnyssarakkeet, sub_header, rowCount, dataCell, row, sheet2, kynnykselliset_ovet);

//			for(int j = 0 ; j < kynnyssarakkeet.size() ; j++){
//				sheet2.autoSizeColumn(j);
//			}
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet2);

			sheet1.setFitToPage(true);
			PrintSetup ps = sheet1.getPrintSetup();
			ps.setFitWidth( (short) 1);
			ps.setFitHeight( (short) 0);

			sheet2.setFitToPage(true);
			PrintSetup ps2 = sheet2.getPrintSetup();
			ps2.setFitWidth( (short) 1);
			ps2.setFitHeight( (short) 0);
			
			String fileName = workbookName+".xlsx";
				 
			// The Faces Context global object provides access to the servlet environment via the external content
			FacesContext fc = FacesContext.getCurrentInstance();
//			ExternalContext extCont = fc.getExternalContext();
			// The servlet's response object provides control to the response object
			HttpServletResponse pageResponse = (HttpServletResponse) fc.getExternalContext().getResponse();
			//Get the output stream to stream binary data
			ServletOutputStream pageOutput = pageResponse.getOutputStream();
			 
			// Set the content type and headers
			pageResponse.setContentType("application/x-ms-excel");
			pageResponse.setHeader("Cache-Control", "no-cache");
			pageResponse.setHeader("Content-Disposition","inline; filename=" + fileName);
			//Write the output, flush the buffer and close the stream
			wb.write(pageOutput);
			pageOutput.flush();
			pageOutput.close();
			 
			//  Terminate the request processing lifecycle.
			fc.responseComplete();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} 
	}

	public static void tulosta_jiirin_versio(Vector<Ovi2> ovet){

		try {

			String toimitusviikko = "";
			if(ovet.size() > 0){
				toimitusviikko = Viikkotilaus.toimitusviikko(ovet.get(0).hae_tuotantoviikko2());
			}
			
			String workbookName = "Karmitilaus_EDUX_" + Liite_kokoonpanoluettelo_PDF.hae_tilaussarja_tiivis(ovet);
			//Create a new workbook object from the poi library
			Workbook wb = new XSSFWorkbook();
			//Create additional sheets using same sytnax and different sheet name
			Sheet sheet1 = wb.createSheet("POA-karmit");
			sheet1.getPrintSetup().setLandscape(true);
			 
			//Create helper class and styles for dates
			CellStyle dateStyle = wb.createCellStyle();
			DataFormat dataFormat = wb.createDataFormat();
			dateStyle.setDataFormat(dataFormat.getFormat("m/d/yy"));
			
			CellStyle sub_header = wb.createCellStyle();
			sub_header.setAlignment(HorizontalAlignment.CENTER);
//			Font sub_header_font = wb.createFont();
//			sub_header.setBottomBorderColor((short) Font.COLOR_NORMAL);
//			sub_header.setFont(sub_header_font);
			 
			CellStyle bold_text = wb.createCellStyle();
			Font bold_font = wb.createFont();
			bold_font.setBold(true);
			bold_text.setFont(bold_font);
			bold_text.setWrapText(true);
			bold_text.setAlignment(HorizontalAlignment.CENTER);

	        CellStyle cs = wb.createCellStyle();
	        cs.setAlignment(HorizontalAlignment.CENTER);

			//initialize the row and cell counters
			int rowCount=0;
			Cell dataCell = null;
			
			//ESITIEDOT
//			sheet1.createFreezePane(0,14);
			Row row = sheet1.createRow(0);
			
			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Tilaussarja");
	        dataCell = row.createCell(1);
			dataCell.setCellValue(Liite_kokoonpanoluettelo_PDF
					.hae_tilaussarja(ovet));

			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Tuotantoviikko");
	        dataCell = row.createCell(1);
	        dataCell.setCellValue(Viikkotilaus.tuotantoviikko(ovet.get(0).hae_tuotantoviikko2()));
	        
			row = sheet1.createRow(++rowCount);
			row = sheet1.createRow(++rowCount);
			
			List<Tietokantaolio> tilaussarjat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA, "TilaussarjatByTilaussarjaID", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			HashMap<String, Tietokantaolio> tilaussarjatByTilaussarjaid = TietokantaKasittelyHelper.muodosta_listasta_map(tilaussarjat);
			
			List<SARAKKEET_EDUX> karmisarakkeet = Arrays.asList(
					SARAKKEET_EDUX.MERKKI,
					SARAKKEET_EDUX.TILAUSNUMERO,
					SARAKKEET_EDUX.RIVI,
					SARAKKEET_EDUX.KATISYYS,
					SARAKKEET_EDUX.KPL,
					SARAKKEET_EDUX.KARMITYYPPI,
					SARAKKEET_EDUX.KARMISYVYYS,
					SARAKKEET_EDUX.KARMILEVEYS,
					SARAKKEET_EDUX.KARMIKORKEUS,
					SARAKKEET_EDUX.VARI_SISA,
					SARAKKEET_EDUX.VARI_ULKO,
					SARAKKEET_EDUX.PITKASULJIN_PITUUS,
					SARAKKEET_EDUX.SARANAKPL,
					SARAKKEET_EDUX.MUUTA,
					SARAKKEET_EDUX.VIIVAKOODI
			);
			
			for(int j = 0 ; j < karmisarakkeet.size() ; j++){
		        dataCell = row.createCell(j);
		        dataCell.setCellValue(karmisarakkeet.get(j).toString());
		        dataCell.setCellStyle(sub_header);
			}
			//LAJITELLAAN OVET
			Collections.sort(ovet, Viikkotilaus.<Ovi2>lajittelu(OVILAJITTELU));

			Vector<Ovi2> karmilliset_ovet = new Vector<Ovi2>();
			for(Ovi2 ovi: ovet){
				if(!"Karmi: EI KARMIA".equals(ovi.hae_karmitieto_kokoonpanolappu())){
					karmilliset_ovet.add(ovi);
				}
			}
			Liite_karmitilaus_poa_excel.tayta_sarakkeet_edux(cs,tilaussarjatByTilaussarjaid,karmisarakkeet, sub_header, rowCount, dataCell, row, sheet1, karmilliset_ovet);
	        
	        
//			for(int j = 0 ; j < karmisarakkeet.size() ; j++){
//				sheet1.autoSizeColumn(j);
//			}
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet1);
			
			//kynnykset

			List<SARAKKEET_EDUX> kynnyssarakkeet = Arrays.asList(
					SARAKKEET_EDUX.MERKKI,
					SARAKKEET_EDUX.TILAUSNUMERO,
					SARAKKEET_EDUX.RIVI,
//					SARAKKEET_EDUX.KATISYYS,
					SARAKKEET_EDUX.KPL,
					SARAKKEET_EDUX.KARMISYVYYS,
					SARAKKEET_EDUX.KYNNYKSEN_TYYPPI,
					SARAKKEET_EDUX.KYNNYKSEN_PITUUS,
					SARAKKEET_EDUX.MUUTA,
					SARAKKEET_EDUX.VIIVAKOODI
			);
			
			rowCount = 0;
			Sheet sheet2 = wb.createSheet("POA-kynnykset");
			sheet2.getPrintSetup().setLandscape(true);
			row = sheet2.createRow(++rowCount);
			
			row = sheet2.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Tilaussarja");
	        dataCell = row.createCell(1);
			dataCell.setCellValue(Liite_kokoonpanoluettelo_PDF
					.hae_tilaussarja(ovet));

			row = sheet2.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellValue("Tuotantoviikko: " + Viikkotilaus.tuotantoviikko(ovet.get(0).hae_tuotantoviikko2()));
			row = sheet2.createRow(++rowCount);
			row = sheet2.createRow(++rowCount);
			
			for(int j = 0 ; j < kynnyssarakkeet.size() ; j++){
		        dataCell = row.createCell(j);
		        dataCell.setCellValue(kynnyssarakkeet.get(j).toString());
		        dataCell.setCellStyle(sub_header);
			}

			Vector<Ovi2> kynnykselliset_ovet = new Vector<Ovi2>();
			for(Ovi2 ovi: ovet){
				if(!"Kynnys: EI KYNNYSTÄ".equals(ovi.hae_kynnystieto_kokoonpanolappu())){
					kynnykselliset_ovet.add(ovi);
				}
			}
			Liite_karmitilaus_poa_excel.tayta_sarakkeet_edux(cs,tilaussarjatByTilaussarjaid,kynnyssarakkeet, sub_header, rowCount, dataCell, row, sheet2, kynnykselliset_ovet);

//			for(int j = 0 ; j < kynnyssarakkeet.size() ; j++){
//				sheet2.autoSizeColumn(j);
//			}
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet2);

			sheet1.setFitToPage(true);
			PrintSetup ps = sheet1.getPrintSetup();
			ps.setFitWidth( (short) 1);
			ps.setFitHeight( (short) 0);

			sheet2.setFitToPage(true);
			PrintSetup ps2 = sheet2.getPrintSetup();
			ps2.setFitWidth( (short) 1);
			ps2.setFitHeight( (short) 0);
			
			String fileName = workbookName+".xlsx";
				 
			// The Faces Context global object provides access to the servlet environment via the external content
			FacesContext fc = FacesContext.getCurrentInstance();
//			ExternalContext extCont = fc.getExternalContext();
			// The servlet's response object provides control to the response object
			HttpServletResponse pageResponse = (HttpServletResponse) fc.getExternalContext().getResponse();
			//Get the output stream to stream binary data
			ServletOutputStream pageOutput = pageResponse.getOutputStream();;
			 
			// Set the content type and headers
			pageResponse.setContentType("application/x-ms-excel");
			pageResponse.setHeader("Cache-Control", "no-cache");
			pageResponse.setHeader("Content-Disposition","inline; filename=" + fileName);
			//Write the output, flush the buffer and close the stream
			wb.write(pageOutput);
			pageOutput.flush();
			pageOutput.close();
			 
			//  Terminate the request processing lifecycle.
			fc.responseComplete();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} 
	}
	
	public static void tayta_sarakkeet_edux(CellStyle cs, HashMap<String,Tietokantaolio> tilaussarjatByTilaussarjaid, List<SARAKKEET_EDUX> sarakkeet, CellStyle sub_header, int rowCount, Cell dataCell, Row row, Sheet sheet1, Vector<Ovi2> ovet){
		double edellisen_oven_karmisyvyys = 0;
		//Viikon tilaus (Viikkotilaus): rivit tilaussarjoittain, sarjan nimi otsikkorivinä
		String edellinen_sarja = null;
		CellStyle sarjaotsikko = Viikkotilaus.voimassa() ? Viikkotilaus.otsikkotyyli(sheet1) : null;
		for(int i = 0; i < ovet.size(); ++i){
			Ovi2 ovi = ovet.get(i);
			
			String SA_etuliite = "";
			if(Ovi2.sisaanavattava_karmi(ovi)){
				SA_etuliite = "SA ";
			}

			HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi,true);
			String ulkovari = varit.get("ulkovari");
			String sisavari = varit.get("sisavari");
			String karmivari = ovi.getDokumenttiin_kuulumattomat_kentat().get("karmivari").getStringValue();
			if(!"".equals(karmivari) && karmivari != null){
				ulkovari = karmivari;
				sisavari = karmivari;
			}
			
			String karmivari2 = ovi.getDokumenttiin_kuulumattomat_kentat().get("karmivari2").getStringValue();
			if(!"".equals(karmivari2) && karmivari2 != null){
				ulkovari = karmivari2;
				sisavari = karmivari2;
			}
			
			String muuta = "";
			int sarana_lkm = (int) ovi.getDokumentin_kentat().get("sarana_lkm").getDoubleValue();
			int pitkasulkijan_pituus = (int) ovi.getDokumentin_kentat().get("pitkasulkijan_pituus").getDoubleValue();
			String pitkasulkija = ovi.getDokumentin_kentat().get("pitkasulkija").getStringValue();
			List<String> muuta_tiedot = new Vector<String>();
			for(Tietokantaolio lisavaruste: ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE)){
//				System.out.println(lisavaruste);
//				System.out.println(lisavaruste.getDokumentin_kentat().keySet());
//				System.out.println(lisavaruste.getDokumenttiin_kuulumattomat_kentat().keySet());
				String nimi = lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("valinta").getStringValue().trim();
				String valintaid = lisavaruste.getDokumentin_kentat().get("valintaid").getStringValue();
//				System.out.println("nimi: " + nimi);
//				System.out.println("valintaid: " + valintaid);
//				if(nimi.toLowerCase().contains("Turvalukon työstöt")){
//					muuta = nimi;
//				}
//				if(nimi.toLowerCase().contains("Turvalukko 4181 työstöineen")){
//					muuta = nimi;
//				}

				if(Liite_karmitilaus_EXCEL.TURVALUKKORUNKO_4181_TYOSTOINEEN.equals(valintaid)){
					muuta_tiedot.add(nimi);
				}

				if(Liite_karmitilaus_EXCEL.TURVALUKON_TYOSTOT.equals(valintaid)){
					muuta_tiedot.add(nimi);
				}
				if(Liite_karmitilaus_EXCEL.EI_KIINNITYSREIKAPORAUKSIA_KARMIIN.equals(valintaid)){
					muuta_tiedot.add(nimi);
				}
			}
			//System.out.println("muuta_tiedot: " + muuta_tiedot);
			
			for(int j = 0; j < muuta_tiedot.size(); ++j){
				muuta += muuta_tiedot.get(j);
				if(j < muuta_tiedot.size()-1){
					muuta += ", ";
				}
			}
			
			for(Tietokantaolio lisavaruste: ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE)){
				String nimi = lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("valinta").getStringValue().trim();
				String valintaid = lisavaruste.getDokumentin_kentat().get("valintaid").getStringValue().trim();
				if(NOSTOSARANA_110KS_VALINTAID.equals(valintaid)){
					if(!"".equals(muuta)){
						muuta += ", " + nimi;
					}
					else{
						muuta = nimi;
					}
				}
			}



			String sormijatkamaton = ovi.sormijatkamatonta_puutavaraa();
			if(sormijatkamaton != null){
				if(!"".equals(muuta)){
					muuta += ", " + sormijatkamaton;
				}
				else{
					muuta = sormijatkamaton;
				}
			}

			boolean sarja_vaihtui = false;
			if(sarjaotsikko != null){
				String sarja = Viikkotilaus.sarja(ovi);
				if(!sarja.equals(edellinen_sarja)){
					if(i > 0){
						//tyhjä rivi ja sarakeotsikot kuten karmisyvyyden vaihtuessa
						row = sheet1.createRow(++rowCount);
						row = sheet1.createRow(++rowCount);
						for(int j = 0 ; j < sarakkeet.size() ; j++){
					        dataCell = row.createCell(j);
					        dataCell.setCellValue(sarakkeet.get(j).toString());
					        dataCell.setCellStyle(sub_header);
						}
					}
					row = sheet1.createRow(++rowCount);
					Viikkotilaus.kirjoita_otsikko(row, sarja, sarjaotsikko);
					edellinen_sarja = sarja;
					sarja_vaihtui = true;
				}
			}
			double karmisyvyyserotus = edellisen_oven_karmisyvyys - ovi.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getDoubleValue();
			if(!sarja_vaihtui && i >0 && Math.abs(karmisyvyyserotus) > 0.1){
				row = sheet1.createRow(++rowCount);
				row = sheet1.createRow(++rowCount);
				
				for(int j = 0 ; j < sarakkeet.size() ; j++){
			        dataCell = row.createCell(j);
			        dataCell.setCellValue(sarakkeet.get(j).toString());
			        dataCell.setCellStyle(sub_header);
				}
			}
			
			row = sheet1.createRow(++rowCount);
			for(int j = 0 ; j < sarakkeet.size() ; j++){
				SARAKKEET_EDUX sarake = sarakkeet.get(j);
		        dataCell = row.createCell(j);
		        dataCell.setCellStyle(cs);
		        if(sarake == SARAKKEET_EDUX.TILAUSSARJA){
		        	String tilaussarjan_nimi = "";
					Tietokantaolio tilaussarja = tilaussarjatByTilaussarjaid.get(ovi.getDokumentin_kentat().get("tilaussarjaid").getStringValue());
					tilaussarjan_nimi = tilaussarja.getDokumentin_kentat().get("nimi").getStringValue();
					dataCell.setCellValue(tilaussarjan_nimi);
					
		        }
				if(sarake == SARAKKEET_EDUX.PITKASULJIN_PITUUS){
					dataCell.setCellValue(pitkasulkijan_pituus);
				}
				if(sarake == SARAKKEET_EDUX.SARANAKPL){
					dataCell.setCellValue(sarana_lkm);
				}
				if(sarake == SARAKKEET_EDUX.MERKKI){
					dataCell.setCellValue(ovi.getDokumentin_kentat().get("merkki").getStringValue());
				}
				if(sarake == SARAKKEET_EDUX.TILAUSNUMERO){
					dataCell.setCellValue(ovi.getDokumentin_kentat().get("tilausnumero").getStringValue());
				}
				if(sarake == SARAKKEET_EDUX.RIVI){
					dataCell.setCellValue((int)ovi.getDokumentin_kentat().get("nro").getDoubleValue());
				}
				if(sarake == SARAKKEET_EDUX.KARMISYVYYS){
					dataCell.setCellValue(ovi.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getDoubleValue());
				}
				if(sarake == SARAKKEET_EDUX.KPL){
					dataCell.setCellValue((int)(ovi.getDokumentin_kentat().get("kpl").getDoubleValue()));
				}
				if(sarake == SARAKKEET_EDUX.KARMILEVEYS){
					dataCell.setCellValue((int)(ovi.getDokumentin_kentat().get("ovileveys").getDoubleValue()));
				}
				if(sarake == SARAKKEET_EDUX.KARMIKORKEUS){
					double karmikorkeus = ovi.getDokumentin_kentat().get("karmin_pituus_pysty").getDoubleValue();
					dataCell.setCellValue(karmikorkeus);
				}
				if(sarake == SARAKKEET_EDUX.KARMITYYPPI){
					String karmityyppi = Liite_karmitilaus_poa_excel.poa_karmityyppi(ovi);
					dataCell.setCellValue(karmityyppi);
				}
				if(sarake == SARAKKEET_EDUX.VARI_ULKO){
					dataCell.setCellValue(ulkovari);
				}
				if(sarake == SARAKKEET_EDUX.VARI_SISA){
					dataCell.setCellValue(sisavari);
				}
				if(sarake == SARAKKEET_EDUX.VIIVAKOODI){
					dataCell.setCellValue(ovi.getDokumentin_kentat().get("viivakoodi").getStringValue());
				}
				if(sarake == SARAKKEET_EDUX.MUUTA){
					dataCell.setCellValue(muuta);
				}
				if(sarake == SARAKKEET_EDUX.KYNNYKSEN_PITUUS){
					dataCell.setCellValue((int) ovi.getDokumentin_kentat().get("kynnyksen_pituus").getDoubleValue());
				}
				if(sarake == SARAKKEET_EDUX.KYNNYKSEN_TYYPPI){
//					dataCell.setCellValue(ovi.hae_kynnystieto_kokoonpanolappu(false));

					String kynnystyyppi = "";
					if(RAKENNE.POA_UA.equals(ovi.getRakenne())){
//						kynnystyyppi = "UA POA -kynnys";
						kynnystyyppi = ovi.hae_kynnystieto_kokoonpanolappu(false);
					}
					if(RAKENNE.SAVUNPOISTOLUUKKU.equals(ovi.getRakenne())){
						kynnystyyppi = "Ei kynnystä";
					}
					if(RAKENNE.POA_SA.equals(ovi.getRakenne())){
//						kynnystyyppi = "SA POA -kynnys";
						kynnystyyppi = ovi.hae_kynnystieto_kokoonpanolappu(false);
					}
					if(RAKENNE.KYTKETTY.equals(ovi.getRakenne())){
						kynnystyyppi = "kytketyn kynnys";
					}
					dataCell.setCellValue(kynnystyyppi);
				}
				if(sarake == SARAKKEET_EDUX.KATISYYS){
					dataCell.setCellValue(ovi.getOvikatisyys().toString());
				}
			}
			edellisen_oven_karmisyvyys = ovi.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getDoubleValue();
		}
	}

	public static String poa_karmityyppi(Ovi2 ovi) {

		String karmityyppi = "";
		if(RAKENNE.POA_UA.equals(ovi.getRakenne())){
			karmityyppi = "UA POA -karmi";
		}
		if(RAKENNE.SAVUNPOISTOLUUKKU.equals(ovi.getRakenne())){
			karmityyppi = "UA POA -karmi";
		}
		if(RAKENNE.POA_SA.equals(ovi.getRakenne())){
			karmityyppi = "SA POA -karmi";
		}
		if(RAKENNE.KYTKETTY.equals(ovi.getRakenne())){
			karmityyppi = "kytketyn karmi";
		}
		return karmityyppi;
	}

	public enum SARAKKEET_EDUX{
		TILAUSSARJA("Tilaussarja"),
		MERKKI("Merkki"),
		KYNNYKSEN_TYYPPI("Kynnys"),
		KARMITYYPPI("Karmityyppi"),
		KYNNYKSEN_PITUUS("Kynnyksen pituus"),
		TILAUSNUMERO("Tilausnumero"),
		RIVI("Rivi"),
		KATISYYS("Kätisyys"),
		KPL("Kpl"),
		KARMISYVYYS("Karmisyvyys"),
		KARMILEVEYS("Karmileveys"),
		KARMIKORKEUS("Karmikorkeus"),
		VARI_SISA("Väri(sisä)"),
		VARI_ULKO("Väri(ulko)"),
		VIIVAKOODI("Viivakoodi"),
	//	KATISYYS("Kätisyys"),
		PITKASULJIN("Pitkäsuljin"),
		PITKASULJIN_PITUUS("Pitkäsulkijan pituus"),
	//	VASTARAUTA("Vastarauta"),
	//	SARANATYYPPI("Saranatyyppi"),
		SARANAKPL("Saranakpl"),
		MUUTA("Muuta");
		
		private final String text;
		
		private SARAKKEET_EDUX(final String text){
			this.text = text;
		}

	    @Override
	    public String toString() {
	        return text;
	    }
	}
	
    public static Comparator<Tietokantaolio> OVILAJITTELU = new Comparator<Tietokantaolio>() {
        public int compare(Tietokantaolio o1, Tietokantaolio o2) {
        	int tulos = 0;
        	Double karmisyvyys1 = o1.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getDoubleValue();
        	Double karmisyvyys2 = o2.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getDoubleValue();
        	tulos = 0 - karmisyvyys1.compareTo(karmisyvyys2);
        	if(tulos == 0){
            	Double ovikorkeus1 = o1.getDokumentin_kentat().get("ovikorkeus").getDoubleValue();
            	Double ovikorkeus2 = o2.getDokumentin_kentat().get("ovikorkeus").getDoubleValue();
            	tulos = 0 - ovikorkeus1.compareTo(ovikorkeus2);
            	if(tulos == 0){
                	String vari1 = o1.getDokumentin_kentat().get("vari").getStringValue();
                	String vari2 = o2.getDokumentin_kentat().get("vari").getStringValue();
                	tulos = vari1.compareTo(vari2);
            	}
        	}
            return tulos;
        }
    }; 
}
