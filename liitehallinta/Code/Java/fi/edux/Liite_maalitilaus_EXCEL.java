package fi.edux;

import java.io.Serializable;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import javax.faces.context.FacesContext;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.NotesException;
import lotus.domino.View;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import testipackage.Ovi2;
import testipackage.ENUMS.KATISYYS;
import testipackage.ENUMS.PARIOVITIETO;
import testipackage.ENUMS.RAKENNE;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.edux.Liite_levyluettelo_EXCEL.SARAKE;
import fi.edux.Piirrettavat_muodot.Piirrettava_muoto;
import fi.sentatel.notesorm.*;

public class Liite_maalitilaus_EXCEL {

	private enum SARAKE{
		TILAUSNUMERO("Tilausnro"),
		MERKKI("Merkki"),
		RIVI("Rivi"),
		KPL("Kpl"),
		SISAVARI("Sisäväri"),
		ULKOVARI("Ulkoväri"),
		MAALILITRAT_ULKO("Maalia (litraa)"),
		MAALILITRAT_SISA("Maalia (litraa)");
		
		private final String text;
		
		public String toString(){
			return text;
		}
		
		private SARAKE(final String text){
			this.text = text;
		}
	}
	
	public static void tulosta(List<Ovi2> ovet){
		Liite_maalitilaus_EXCEL.tulosta(ovet, false);
	}
	
	public static void tulosta(List<Ovi2> ovet, boolean vain_kooste){
		try{

			List<SARAKE> sarakkeet = Arrays.asList(SARAKE.TILAUSNUMERO, SARAKE.MERKKI, SARAKE.RIVI, SARAKE.KPL, SARAKE.ULKOVARI, SARAKE.MAALILITRAT_ULKO, SARAKE.SISAVARI, SARAKE.MAALILITRAT_SISA);
			String workbookName = "Maalitilaus_" + Liite_kokoonpanoluettelo_PDF.hae_tilaussarja_tiivis(ovet);
			Workbook wb = new XSSFWorkbook();
			if(vain_kooste){
				workbookName = "Maalitilaus";
				if(Viikkotilaus.voimassa()){
					workbookName = "Maalitilaus_kooste_" + Viikkotilaus.tiedostonimi();
				}
			}
			Sheet sheet1 = wb.createSheet("Ovikohtainen");
			sheet1.getPrintSetup().setLandscape(true);
			 
			CellStyle bold_text = wb.createCellStyle();
			Font bold_font = wb.createFont();
			bold_font.setBold(true);
			bold_text.setFont(bold_font);
			bold_text.setWrapText(true);
	
			int rowCount=0;
			Cell dataCell = null;
			
			//ESITIEDOT
			Row row = sheet1.createRow(0);
//			row = sheet1.createRow(++rowCount);
			
			for(int j = 0 ; j < sarakkeet.size() ; j++){
		        dataCell = row.createCell(j);
		        dataCell.setCellValue(sarakkeet.get(j).toString());
		        dataCell.setCellStyle(bold_text);
			}
			row = sheet1.createRow(++rowCount);
		
			//Viikon tilaus (Viikkotilaus): ovet sarjoittain, sarjan nimi otsikkorivinä
			Viikkotilaus.lajittele_sarjoittain(ovet);
			CellStyle sarjaotsikko = Viikkotilaus.voimassa() ? Viikkotilaus.otsikkotyyli(sheet1) : null;
			String edellinen_sarja = null;
			HashMap<String, Double> yhteenvetomap = new HashMap<String, Double>();
			for(Ovi2 ovi: ovet){
				if(sarjaotsikko != null){
					String sarja = Viikkotilaus.sarja(ovi);
					if(!sarja.equals(edellinen_sarja)){
						if(edellinen_sarja != null){
							row = sheet1.createRow(++rowCount);
						}
						Viikkotilaus.kirjoita_otsikko(row, sarja, sarjaotsikko);
						row = sheet1.createRow(++rowCount);
						edellinen_sarja = sarja;
					}
				}
				Yhteenvetorivi yhteenvetorivi = Liite_maalitilaus_EXCEL.tayta_sarakkeet(row, sarakkeet, ovi, vain_kooste);
				
				//sisälitrat
				Double litrat_sisa = yhteenvetomap.get(yhteenvetorivi.getVari_sisa());
				if(litrat_sisa == null){
					litrat_sisa = 0.0;
				}
				litrat_sisa += yhteenvetorivi.getLitraa();
				yhteenvetomap.put(yhteenvetorivi.getVari_sisa(), litrat_sisa);

				//ulkolitrat
				Double litrat_ulko = yhteenvetomap.get(yhteenvetorivi.getVari_ulko());
				if(litrat_ulko == null){
					litrat_ulko = 0.0;
				}
				litrat_ulko += yhteenvetorivi.getLitraa();
				yhteenvetomap.put(yhteenvetorivi.getVari_ulko(), litrat_ulko);
				
				row = sheet1.createRow(++rowCount);
			}

//			for(int j = 0 ; j < sarakkeet.size() ; j++){
//				sheet1.autoSizeColumn(j);
//			}
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet1);

			Sheet sheet2 = wb.createSheet("Kooste");
			rowCount = 0;
			row = sheet2.createRow(0);
			dataCell = row.createCell(0);
			dataCell.setCellValue("Väri");
	        dataCell.setCellStyle(bold_text);
			dataCell = row.createCell(1);
			dataCell.setCellValue("Litraa");
	        dataCell.setCellStyle(bold_text);
			for(String key: yhteenvetomap.keySet()){
				row = sheet2.createRow(++rowCount);

				dataCell = row.createCell(0);
				dataCell.setCellValue(yhteenvetomap.get(key));
				dataCell = row.createCell(1);
				dataCell.setCellValue(key);
			}
			if(vain_kooste){
				List<String> varikoodit = new Vector<String>();
				varikoodit.addAll(yhteenvetomap.keySet());
				Liite_maalitilaus_EXCEL.tallenna_varit_varastohallintaan(varikoodit);
			}

//			for(int j = 0 ; j < 10 ; j++){
//				sheet2.autoSizeColumn(j);
//			}
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet2);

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
	
	private static void tallenna_varit_varastohallintaan(List<String> varikoodit) {
		Basics basics = new Basics();
		Database db = null;
		View view = null;
		Document doc = null;
		try {
			db = basics.getSession().getDatabase("", "varastohallinta.nsf");
			view = db.getView("Maalien_koodit");
			for(String varikoodi: varikoodit){
				doc = view.getDocumentByKey(varikoodi,true);
				if(doc == null){
					doc = db.createDocument();
					doc.replaceItemValue("form", "Maalien_koodit");
					doc.replaceItemValue("varikoodi", varikoodi);
					doc.computeWithForm(false, false);
					doc.save();
				}
			}
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(doc,view,db);
	}

	public static Yhteenvetorivi tayta_sarakkeet(Row row, List<SARAKE> sarakkeet, Ovi2 ovi, boolean vain_kooste){
		int lkm = (int) ovi.getDokumentin_kentat().get("kpl").getDoubleValue();

		
		double maalilitrat_ulko = 1.5 * lkm;
		double maalilitrat_sisa = 1.5 * lkm;
		if(PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())){
			maalilitrat_ulko = maalilitrat_ulko*2;
			maalilitrat_sisa = maalilitrat_sisa*2;
		}
		if(PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())){
			maalilitrat_ulko = maalilitrat_ulko*2;
			maalilitrat_sisa = maalilitrat_sisa*2;
		}
		
		String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
		String merkki = ovi.getDokumentin_kentat().get("merkki").getStringValue();
		HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi, true);
		int rivinumero = (int) ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
		
		for(int j = 0 ; j < sarakkeet.size() ; j++){
			Cell dataCell = row.createCell(j);
			SARAKE sarake = sarakkeet.get(j);
			if(sarake.equals(SARAKE.TILAUSNUMERO)){
				dataCell.setCellValue(tilausnumero);
			}
			if(sarake.equals(SARAKE.RIVI)){
				dataCell.setCellValue(rivinumero);
			}
			if(sarake.equals(SARAKE.MERKKI)){
				dataCell.setCellValue(merkki);
			}
			if(sarake.equals(SARAKE.KPL)){
				dataCell.setCellValue(lkm);
			}
			if(sarake.equals(SARAKE.ULKOVARI)){
				dataCell.setCellValue(varit.get("ulkovari"));
			}
			if(sarake.equals(SARAKE.SISAVARI)){
				dataCell.setCellValue(varit.get("sisavari"));
			}
			if(sarake.equals(SARAKE.MAALILITRAT_ULKO)){
//				dataCell.setCellValue(Formatointi.format5(maalilitrat_ulko));
				dataCell.setCellValue(maalilitrat_ulko);
			}
			if(sarake.equals(SARAKE.MAALILITRAT_SISA)){
//				dataCell.setCellValue(Formatointi.format5(maalilitrat_sisa));
				dataCell.setCellValue(maalilitrat_sisa);
			}
		}
		Yhteenvetorivi yhteenvetorivi = new Liite_maalitilaus_EXCEL.Yhteenvetorivi();
		yhteenvetorivi.setVari_sisa(varit.get("sisavari").trim().toLowerCase());
		yhteenvetorivi.setVari_ulko(varit.get("ulkovari").trim().toLowerCase());
		yhteenvetorivi.setLitraa(maalilitrat_ulko);
		return yhteenvetorivi;
	}
	
	private static class Yhteenvetorivi implements Serializable{
		private static final long serialVersionUID = 1L;
		
		private String vari_sisa;
		private String vari_ulko;
		private double litraa;


		public String getVari_sisa() {
			return vari_sisa;
		}
		public void setVari_sisa(String vari_sisa) {
			this.vari_sisa = vari_sisa;
		}
		public String getVari_ulko() {
			return vari_ulko;
		}
		public void setVari_ulko(String vari_ulko) {
			this.vari_ulko = vari_ulko;
		}
		public double getLitraa() {
			return litraa;
		}
		public void setLitraa(double litraa) {
			this.litraa = litraa;
		}
		public Yhteenvetorivi() {
			super();
			// TODO Auto-generated constructor stub
		}
		
	}
}
