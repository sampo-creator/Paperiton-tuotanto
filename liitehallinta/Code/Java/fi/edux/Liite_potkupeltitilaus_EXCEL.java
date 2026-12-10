package fi.edux;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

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
import testipackage.ENUMS.KATISYYS;
import testipackage.ENUMS.PARIOVITIETO;
import testipackage.ENUMS.RAKENNE;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.edux.Liite_levyluettelo_EXCEL.SARAKE;
import fi.edux.Piirrettavat_muodot.Piirrettava_muoto;
import fi.sentatel.notesorm.*;

public class Liite_potkupeltitilaus_EXCEL {

	private enum SARAKE{
		TILAUSNUMERO("Tilausnro"),
		RIVI("Rivi"),
		MATERIAALI("Materiaali"),
		LEVEYS("Leveys"),
		KORKEUS("Korkeus"),
		KPL("Kpl");
		
		private final String text;
		
		public String toString(){
			return text;
		}
		
		private SARAKE(final String text){
			this.text = text;
		}
	}
	
	public static void tulosta(List<Ovi2> ovet){
		try{

			List<SARAKE> sarakkeet = Arrays.asList(SARAKE.TILAUSNUMERO, SARAKE.RIVI, SARAKE.MATERIAALI, SARAKE.LEVEYS, SARAKE.KORKEUS, SARAKE.KPL);
			String workbookName = "Potkupeltitilaus_" + Liite_kokoonpanoluettelo_PDF.hae_tilaussarja_tiivis(ovet);
			Workbook wb = new XSSFWorkbook();
			Sheet sheet1 = wb.createSheet("Potkupeltitilaus");
			sheet1.getPrintSetup().setLandscape(true);
			 
			CellStyle bold_text = wb.createCellStyle();
			Font bold_font = wb.createFont();
			bold_font.setBold(true);
			bold_text.setFont(bold_font);
			bold_text.setWrapText(true);
	
			int rowCount=0;
			Cell dataCell = null;
			

			String toimitusviikko = "";
			if (ovet.size() > 0) {
				toimitusviikko = Viikkotilaus.toimitusviikko(ovet.get(0).hae_tuotantoviikko());
			}

			// ESITIEDOT
			sheet1.createFreezePane(0, 11);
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
			dataCell.setCellValue("Tilaaja");
			dataCell = row.createCell(1);
			dataCell.setCellValue("Edux-Ovet Oy");
			row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(1);
			dataCell.setCellValue("puh. 0443372299");

			row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(0);
			dataCell.setCellStyle(bold_text);
			dataCell.setCellValue("Toimitusosoite");
			dataCell = row.createCell(1);
			dataCell.setCellValue("V‰likyl‰ntie 541");
			row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(1);
			dataCell.setCellValue("85500 Nivala");
			row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(1);
			dataCell.setCellValue("puh. 0443372299");

			row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(0);
			dataCell.setCellStyle(bold_text);
			dataCell.setCellValue("Tilausp‰iv‰m‰‰r‰");
			dataCell = row.createCell(1);
			Calendar tanaan_c = Calendar.getInstance();
			Date tanaan_d = tanaan_c.getTime();
			dataCell.setCellValue(Formatointi.dateformat1(tanaan_d));

			row = sheet1.createRow(++rowCount);
			dataCell = row.createCell(0);
			dataCell.setCellStyle(bold_text);
			dataCell.setCellValue("Toimitusviikko");
			dataCell = row.createCell(1);
			dataCell.setCellValue(toimitusviikko);

			row = sheet1.createRow(++rowCount);
			row = sheet1.createRow(++rowCount);
			
			for(int j = 0 ; j < sarakkeet.size() ; j++){
		        dataCell = row.createCell(j);
		        dataCell.setCellValue(sarakkeet.get(j).toString());
		        dataCell.setCellStyle(bold_text);
			}
			row = sheet1.createRow(++rowCount);
		
			//Viikon tilaus (Viikkotilaus): ovet sarjoittain ja rivit samassa j‰rjestyksess‰, sarjan nimi otsikkorivin‰
			boolean viikkotilaus = Viikkotilaus.voimassa();
			Viikkotilaus.lajittele_sarjoittain(ovet);
			HashMap<String, Yhteenvetorivi> yhteenvetomap = viikkotilaus ? new java.util.LinkedHashMap<String, Yhteenvetorivi>() : new HashMap<String, Yhteenvetorivi>();
			HashMap<String, String> sarjaByTiiviste = new HashMap<String, String>();
			for(Ovi2 ovi: ovet){

				for(Tietokantaolio lisavaruste: ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE)){
					String valinta = lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("valinta").getStringValue();
					String valinta_lcase = valinta.toLowerCase();
					List<Yhteenvetorivi> yhteenvedot = Liite_potkupeltitilaus_EXCEL.tayta_yhteenvedot(ovi, valinta_lcase, lisavaruste);
					for(Yhteenvetorivi yvr: yhteenvedot){
						String tiiviste = yvr.getTilausnumero() + yvr.getMateriaali() + yvr.getLeveys() + yvr.getKorkeus();
						if(viikkotilaus){
							tiiviste = Viikkotilaus.sarja(ovi) + "|" + tiiviste;
							sarjaByTiiviste.put(tiiviste, Viikkotilaus.sarja(ovi));
						}
						Yhteenvetorivi yvr_paivitetty = yhteenvetomap.get(tiiviste);
						if(yvr_paivitetty == null){
							yvr_paivitetty = yvr;
							yvr_paivitetty.getRivit().put(yvr_paivitetty.getRivi(),"");
						}
						else{
							yvr_paivitetty.setKpl(yvr_paivitetty.getKpl() + yvr.getKpl());
							yvr_paivitetty.getRivit().put(yvr.getRivi(),"");
						}
						yhteenvetomap.put(tiiviste, yvr_paivitetty);
					}
				}
				
			}
			
			CellStyle sarjaotsikko = viikkotilaus ? Viikkotilaus.otsikkotyyli(sheet1) : null;
			String edellinen_sarja = null;
			for(String tiiviste: yhteenvetomap.keySet()){
				Yhteenvetorivi yvr_paivitetty = yhteenvetomap.get(tiiviste);
				if(viikkotilaus){
					String sarja = sarjaByTiiviste.get(tiiviste);
					if(sarja != null && !sarja.equals(edellinen_sarja)){
						if(edellinen_sarja != null){
							row = sheet1.createRow(++rowCount);
						}
						Viikkotilaus.kirjoita_otsikko(row, sarja, sarjaotsikko);
						row = sheet1.createRow(++rowCount);
						edellinen_sarja = sarja;
					}
				}
				Liite_potkupeltitilaus_EXCEL.tayta_rivi(row, sarakkeet, yvr_paivitetty);
				row = sheet1.createRow(++rowCount);
			}
			
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet1);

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
	
	public static List<Yhteenvetorivi> tayta_yhteenvedot(Ovi2 ovi, String valinta_lcase,Tietokantaolio lisavaruste){
		List<Yhteenvetorivi> yhteenvedot = new Vector<Yhteenvetorivi>();
		try{
			
		if(valinta_lcase.contains("potkupelti")){
			double potkupellinkorkeus = lisavaruste.getDokumentin_kentat().get("potkupelti_korkeus").getDoubleValue();
			int potkupellin_korkeus = 190;
			if(potkupellinkorkeus > 0){
				potkupellin_korkeus = (int) potkupellinkorkeus;
			}
			int lkm = (int) ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
			String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
			double rivinro = ovi.getDokumentin_kentat().get("nro").getDoubleValue();

			HashMap<String,Double> potkupellin_leveys = Liite_kokoonpanoluettelo_PDF.hae_potkupellin_leveys(ovi);
			double kayntiovi_ulko = potkupellin_leveys.get("KAYNTIOVI_ULKO");
			double kayntiovi_sisa = potkupellin_leveys.get("KAYNTIOVI_SISA");
			double levikeovi_ulko = potkupellin_leveys.get("LEVIKEOVI_ULKO");
			double levikeovi_sisa = potkupellin_leveys.get("LEVIKEOVI_SISA");
			
			
			double leveys = 0;
			if(valinta_lcase.contains("ulko")){
				leveys = kayntiovi_ulko;
			}
			if(valinta_lcase.contains("sis‰")){
				leveys = kayntiovi_sisa;
			}
			String materiaali = "";
			if(valinta_lcase.contains("rst")){
				materiaali = "RST";
			}
			if(valinta_lcase.contains("stucco")){
				materiaali = "STUCCO";
			}

			Yhteenvetorivi yvr1 = new Yhteenvetorivi();
			yvr1.setKorkeus(potkupellin_korkeus);
			yvr1.setKpl(lkm);
			yvr1.setLeveys((int)leveys);
			yvr1.setMateriaali(materiaali);
			yvr1.setRivi(Integer.toString((int)rivinro));
			yvr1.setTilausnumero(tilausnumero);
			yhteenvedot.add(yvr1);
			
			if(PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto()) || PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())){

				if(valinta_lcase.contains("ulko")){
					leveys = levikeovi_ulko;
				}
				if(valinta_lcase.contains("sis‰")){
					leveys = levikeovi_sisa;
				}
				
				Yhteenvetorivi yvr2 = new Yhteenvetorivi();
				yvr2.setKorkeus((int)potkupellinkorkeus);
				yvr2.setKpl(lkm);
				yvr2.setLeveys((int)leveys);
				yvr2.setMateriaali(materiaali);
				yvr2.setRivi(Integer.toString((int)rivinro));
				yvr2.setTilausnumero(tilausnumero);
				yhteenvedot.add(yvr2);
			}
		}
	}
	catch(Exception e){
		e.printStackTrace();
	}
		return yhteenvedot;
	}
	
	private static void tayta_rivi(Row row,List<SARAKE> sarakkeet, Yhteenvetorivi yvr){
		try{
			String rivitiiviste = "";
			for(String rivi:yvr.getRivit().keySet()){
				rivitiiviste = rivitiiviste + rivi + ",";
			}
			if(rivitiiviste.length() > 0){
				rivitiiviste = rivitiiviste.substring(0,rivitiiviste.length()-1);
			}
			for(int j = 0 ; j < sarakkeet.size() ; j++){
				Cell dataCell = row.createCell(j);
				SARAKE sarake = sarakkeet.get(j);
				if(sarake.equals(SARAKE.TILAUSNUMERO)){
					dataCell.setCellValue(yvr.getTilausnumero());
				}
				if(sarake.equals(SARAKE.RIVI)){
					dataCell.setCellValue(rivitiiviste);
				}
				if(sarake.equals(SARAKE.MATERIAALI)){
					dataCell.setCellValue(yvr.getMateriaali());
				}
				if(sarake.equals(SARAKE.LEVEYS)){
					dataCell.setCellValue(yvr.getLeveys());
				}
				if(sarake.equals(SARAKE.KORKEUS)){
					dataCell.setCellValue(yvr.getKorkeus());
				}
				if(sarake.equals(SARAKE.KPL)){
					dataCell.setCellValue(yvr.getKpl());
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}
	
	private static class Yhteenvetorivi implements Serializable{
		private static final long serialVersionUID = 1L;
		
		private String tilausnumero;
		private String rivi;
		private String materiaali;
		private int leveys;
		private int korkeus;
		private int kpl;
		private HashMap<String,String> rivit;
		



		public HashMap<String,String> getRivit() {
			if(rivit == null){
				rivit = new HashMap<String,String>();
			}
			return rivit;
		}



		public void setRivit(HashMap<String,String> rivit) {
			this.rivit = rivit;
		}



		public String getTilausnumero() {
			return tilausnumero;
		}



		public void setTilausnumero(String tilausnumero) {
			this.tilausnumero = tilausnumero;
		}



		public String getRivi() {
			return rivi;
		}



		public void setRivi(String rivi) {
			this.rivi = rivi;
		}



		public String getMateriaali() {
			return materiaali;
		}



		public void setMateriaali(String materiaali) {
			this.materiaali = materiaali;
		}



		public double getLeveys() {
			return leveys;
		}



		public void setLeveys(int leveys) {
			this.leveys = leveys;
		}



		public double getKorkeus() {
			return korkeus;
		}



		public void setKorkeus(int korkeus) {
			this.korkeus = korkeus;
		}



		public int getKpl() {
			return kpl;
		}



		public void setKpl(int kpl) {
			this.kpl = kpl;
		}



		public Yhteenvetorivi() {
			super();
			// TODO Auto-generated constructor stub
		}
		
	}
}
