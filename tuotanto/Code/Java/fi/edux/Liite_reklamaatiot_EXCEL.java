package fi.edux;

import java.util.Arrays;
import java.util.List;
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

public class Liite_reklamaatiot_EXCEL {

	private enum SARAKE{
		VIIKKO("Viikko"),
		AIKA("Aika"),
		OVI("Ovi"),
		KPL("Kpl"),
		KUITATTU_VALMIIKSI("Kuitattu valmiiksi"),
		HINTA("Hinta"),
		PALAUTETTU_PISTEESEEN("Palautettu pisteeseen"),
		PALAUTETTU_PISTEESTA("Palautettu pisteestä"),
		SYY2("Tarkentava syy"),     // UUSI
		TOIMENPIDE("Korjaava toimenpide"),          // UUSI (auditointi)
		TOIMENPIDE_VASTUU("Vastuuhenkilö"),         // UUSI (auditointi)
		TOIMENPIDE_STATUS("Toimenpiteen tila"),     // UUSI (auditointi)
		VAIKUTTAVUUS("Vaikuttavuuden arviointi"),   // UUSI (auditointi)
		SYY("Syy");

		private final String text;

		public String toString(){
			return text;
		}

		private SARAKE(final String text){
			this.text = text;
		}
	}

	public static void tulosta(List<Reklamaatio> reklamaatiot, Tuotannonohjaus to){
		try{


			List<SARAKE> sarakkeet = Arrays.asList(SARAKE.VIIKKO, SARAKE.AIKA, SARAKE.OVI, SARAKE.KPL,
					SARAKE.PALAUTETTU_PISTEESEEN, SARAKE.PALAUTETTU_PISTEESTA,
					SARAKE.SYY, SARAKE.SYY2, SARAKE.KUITATTU_VALMIIKSI,
					SARAKE.TOIMENPIDE, SARAKE.TOIMENPIDE_VASTUU,
					SARAKE.TOIMENPIDE_STATUS, SARAKE.VAIKUTTAVUUS, SARAKE.HINTA);

			String workbookName = "Reklamaatiot";
			Workbook wb = new XSSFWorkbook();

			CellStyle bold_text = wb.createCellStyle();
			Font bold_font = wb.createFont();
			bold_font.setBold(true);
			bold_text.setFont(bold_font);
			bold_text.setWrapText(true);
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm");
			SimpleDateFormat sdf2 = new SimpleDateFormat("dd.MM.yyyy");

				int rowCount=0;
				Cell dataCell = null;
				Sheet sheet1 = wb.createSheet("Reklamaatiot");
				sheet1.getPrintSetup().setLandscape(true);
				//ESITIEDOT
				Row row = sheet1.createRow(0);
				row = sheet1.createRow(++rowCount);

				for(int j = 0 ; j < sarakkeet.size() ; j++){
			        dataCell = row.createCell(j);
			        dataCell.setCellValue(sarakkeet.get(j).toString());
			        dataCell.setCellStyle(bold_text);
				}
				row = sheet1.createRow(++rowCount);

				for(Reklamaatio kuittaus: reklamaatiot){
						for(int j = 0 ; j < sarakkeet.size() ; j++){
							dataCell = row.createCell(j);
							SARAKE sarake = sarakkeet.get(j);
							if(sarake.equals(SARAKE.VIIKKO)){
								dataCell.setCellValue(kuittaus.hae_viikko());
							}
							if(sarake.equals(SARAKE.AIKA)){
								if(kuittaus.getPvm() != null){
									dataCell.setCellValue(sdf.format(kuittaus.getPvm()));
								}
							}
							if(sarake.equals(SARAKE.OVI)){
								dataCell.setCellValue(kuittaus.getOvinumero());
							}
							if(sarake.equals(SARAKE.KPL)){
								dataCell.setCellValue(kuittaus.getKpl());
							}
							if(sarake.equals(SARAKE.PALAUTETTU_PISTEESEEN)){
								dataCell.setCellValue(to.haeTehtavanimi(kuittaus.getTuotantopolkuid(), kuittaus.getPalautusvaiheid()));
							}
							if(sarake.equals(SARAKE.PALAUTETTU_PISTEESTA)){
								dataCell.setCellValue(to.haeTehtavanimi(kuittaus.getTuotantopolkuid(), kuittaus.getPalautettuvaiheesta()));
							}
							if(sarake.equals(SARAKE.KUITATTU_VALMIIKSI)){
								dataCell.setCellValue(kuittaus.hae_valmisaika());
							}
							if(sarake.equals(SARAKE.SYY)){

								dataCell.setCellValue(kuittaus.getSyy());
							}

							if(sarake.equals(SARAKE.SYY2)){
								dataCell.setCellValue(kuittaus.getSyy2());
							}

							if(sarake.equals(SARAKE.TOIMENPIDE)){
								dataCell.setCellValue(kuittaus.getToimenpide());
							}

							if(sarake.equals(SARAKE.TOIMENPIDE_VASTUU)){
								dataCell.setCellValue(kuittaus.getToimenpide_vastuu());
							}

							if(sarake.equals(SARAKE.TOIMENPIDE_STATUS)){
								String tila = kuittaus.getToimenpide_status();
								if(kuittaus.getVaikuttavuus_pvm() != null){
									tila = tila + " " + sdf2.format(kuittaus.getVaikuttavuus_pvm())
										+ " / " + kuittaus.getVaikuttavuus_kuittaaja();
								}
								dataCell.setCellValue(tila);
							}

							if(sarake.equals(SARAKE.VAIKUTTAVUUS)){
								dataCell.setCellValue(kuittaus.getVaikuttavuus());
							}

							if(sarake.equals(SARAKE.HINTA)){
								dataCell.setCellValue(kuittaus.getHinta());
							}
						}
						row = sheet1.createRow(++rowCount);

				}
			      //10.6.2021 OPK: Sarakeleveyden automaattisäätö poistettu palvelinpäivityksen vuoksi
//				for(int j = 0 ; j < sarakkeet.size() ; j++){
//					sheet1.autoSizeColumn(j);
//				}

			String fileName = workbookName+".xlsx";

			// The Faces Context global object provides access to the servlet environment via the external content
			FacesContext fc = FacesContext.getCurrentInstance();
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
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
}