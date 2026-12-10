package fi.edux;

import java.util.Arrays;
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
import testipackage.Oviluonti;
import testipackage.ENUMS.KATISYYS;
import testipackage.ENUMS.OVILUOKKA;
import testipackage.ENUMS.PARIOVITIETO;
import testipackage.ENUMS.RAKENNE;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.edux.Liite_levyluettelo_EXCEL.SARAKE;
import fi.edux.Piirrettavat_muodot.Piirrettava_muoto;
import fi.sentatel.notesorm.*;

public class Liite_tarviketilaus_EXCEL {

	private enum SARAKE{
		TILAUSNUMERO("Tilausnro"),
		RIVI("Rivi"),
		KAIHDIN("Kaihdin"),
		KPL("Kpl"),
		HUOM("Huom"),
		KATISYYS("Kätisyys"),
		LEVEYS("Leveys"),
		KORKEUS("Korkeus"),
		VARI("Väri"),
		RISTIKKO("Ristikko"),
		MERKKI("Merkki"),
		RISTIKON_KOKO("Koko");
		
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
			

			List<SARAKE> kaihdinsarakkeet = Arrays.asList(SARAKE.TILAUSNUMERO, SARAKE.RIVI, SARAKE.MERKKI, SARAKE.KAIHDIN, SARAKE.KPL, SARAKE.KATISYYS, SARAKE.LEVEYS, SARAKE.KORKEUS, SARAKE.VARI, SARAKE.HUOM);
			List<SARAKE> ristikkosarakkeet = Arrays.asList(SARAKE.TILAUSNUMERO, SARAKE.RIVI, SARAKE.MERKKI, SARAKE.RISTIKKO, SARAKE.RISTIKON_KOKO, SARAKE.KPL);
			String workbookName = "Tarviketilaus_" + Liite_kokoonpanoluettelo_PDF.hae_tilaussarja_tiivis(ovet);
			Workbook wb = new XSSFWorkbook();
			Sheet sheet1 = wb.createSheet("Kaihtimet");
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
			row = sheet1.createRow(++rowCount);
			
			List<Ovi2> kaihtimelliset_ovet = new Vector<Ovi2>();
			List<Ovi2> ristikolliset_ovet = new Vector<Ovi2>();

			for(Ovi2 ovi: ovet){
				for(Tietokantaolio lisavaruste: ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE)){
					String valinta = lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("valinta").getStringValue();
					String valinta_lcase = valinta.toLowerCase();

					if(valinta_lcase.contains("sälekaihdin")){
						if(!RAKENNE.KYTKETTY.equals(ovi.getRakenne())){
							kaihtimelliset_ovet.add(ovi);
						}
					}
					String ristikkovalinta = ovi.getDokumenttiin_kuulumattomat_kentat().get("ristikkovalinta").getStringValue();
					if(!"".equals(ristikkovalinta)){
						ristikolliset_ovet.add(ovi);
					}
				}
			}
			
			for(int j = 0 ; j < kaihdinsarakkeet.size() ; j++){
		        dataCell = row.createCell(j);
		        dataCell.setCellValue(kaihdinsarakkeet.get(j).toString());
		        dataCell.setCellStyle(bold_text);
			}
			row = sheet1.createRow(++rowCount);
		
			//Viikon tilaus (Viikkotilaus): ovet sarjoittain, sarjan nimi otsikkorivinä
			Viikkotilaus.lajittele_sarjoittain(kaihtimelliset_ovet);
			Viikkotilaus.lajittele_sarjoittain(ristikolliset_ovet);
			CellStyle sarjaotsikko = Viikkotilaus.voimassa() ? Viikkotilaus.otsikkotyyli(sheet1) : null;
			String edellinen_sarja = null;
			for(Ovi2 ovi: kaihtimelliset_ovet){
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
				double ovilehden_leveys = ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue();
				double ovilehden_leveys_levike = ovi.getDokumentin_kentat().get("ovilehden_leveys_levikeovi").getDoubleValue() - ovi.getDokumentin_kentat().get("lisalimitys").getDoubleValue();
				if(
						RAKENNE.POA_SA.equals(ovi.getRakenne())
						||
						RAKENNE.POA_UA.equals(ovi.getRakenne())
				){
					ovilehden_leveys_levike = ovilehden_leveys_levike - 26;
				}
				double lkm = ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
				if(PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())){
					Liite_tarviketilaus_EXCEL.tayta_sarake(row, kaihdinsarakkeet, ovi, ovilehden_leveys, lkm*2);
				}
				if(PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())){
					Liite_tarviketilaus_EXCEL.tayta_sarake(row, kaihdinsarakkeet, ovi, ovilehden_leveys, lkm);
					Tietokantaolio levikkeen_lasiaukko = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(ovi.getFormID() + "levike", TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
					if(levikkeen_lasiaukko != null || OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())){
						row = sheet1.createRow(++rowCount);
						Liite_tarviketilaus_EXCEL.tayta_sarake(row, kaihdinsarakkeet, ovi, ovilehden_leveys_levike, lkm);
					}
				}
				if(PARIOVITIETO.EI_PARIOVI.equals(ovi.getPariovitieto())){
					Liite_tarviketilaus_EXCEL.tayta_sarake(row, kaihdinsarakkeet, ovi, ovilehden_leveys, lkm);
				}
				row = sheet1.createRow(++rowCount);
			}

//			for(int j = 0 ; j < kaihdinsarakkeet.size() ; j++){
//				sheet1.autoSizeColumn(j);
//			}
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet1);
			
			Sheet sheet2 = wb.createSheet("Ristikot");
			sheet2.getPrintSetup().setLandscape(true);
			rowCount=0;
			
			//ESITIEDOT
			row = sheet2.createRow(0);
			row = sheet2.createRow(++rowCount);
			
			for(int j = 0 ; j < ristikkosarakkeet.size() ; j++){
		        dataCell = row.createCell(j);
		        dataCell.setCellValue(ristikkosarakkeet.get(j).toString());
		        dataCell.setCellStyle(bold_text);
			}
			row = sheet2.createRow(++rowCount);
		
			edellinen_sarja = null;
			for(Ovi2 ovi: ristikolliset_ovet){
				if(sarjaotsikko != null){
					String sarja = Viikkotilaus.sarja(ovi);
					if(!sarja.equals(edellinen_sarja)){
						if(edellinen_sarja != null){
							row = sheet2.createRow(++rowCount);
						}
						Viikkotilaus.kirjoita_otsikko(row, sarja, sarjaotsikko);
						row = sheet2.createRow(++rowCount);
						edellinen_sarja = sarja;
					}
				}
				double ovilehden_leveys = ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue();
				double ovilehden_leveys_levike = ovi.getDokumentin_kentat().get("ovilehden_leveys_levikeovi").getDoubleValue() - ovi.getDokumentin_kentat().get("lisalimitys").getDoubleValue();
				double lkm = ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
				if(PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())){
					Liite_tarviketilaus_EXCEL.tayta_sarake(row, ristikkosarakkeet, ovi, ovilehden_leveys, lkm*2);
				}
				if(PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())){
					Liite_tarviketilaus_EXCEL.tayta_sarake(row, ristikkosarakkeet, ovi, ovilehden_leveys, lkm);
					Tietokantaolio levikkeen_lasiaukko = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(ovi.getFormID() + "levike", TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
					if(levikkeen_lasiaukko != null || OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())){
						row = sheet2.createRow(++rowCount);	//korjattu: oli sheet1 (levikerivi meni Kaihtimet-välilehdelle)
						Liite_tarviketilaus_EXCEL.tayta_sarake(row, ristikkosarakkeet, ovi, ovilehden_leveys_levike, lkm);
					}
				}
				if(PARIOVITIETO.EI_PARIOVI.equals(ovi.getPariovitieto())){
					Liite_tarviketilaus_EXCEL.tayta_sarake(row, ristikkosarakkeet, ovi, ovilehden_leveys, lkm);
				}
				row = sheet2.createRow(++rowCount);
			}
			
//			for(int j = 0 ; j < ristikkosarakkeet.size() ; j++){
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
	
//	public static List<String> hdf_parvekeovet(){
//		List<String> hdf_ovet = Arrays.asList("aulikki","talvikki","suvi","tuulikki","vilma","pilvi","satu","lumikki");
//		return hdf_ovet;
//	}
	
	public static void tayta_sarake(Row row, List<SARAKE> sarakkeet, Ovi2 ovi, double ovilehden_leveys, double lkm){

		double pystyrunkopuun_leveys = ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu").getDoubleValue();
		double lasiaukkokorkeus = ovi.getDokumentin_kentat().get("lasiaukkokorkeus").getDoubleValue();
		String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
		String merkki = ovi.getDokumentin_kentat().get("merkki").getStringValue();
		String huom  = "";
		double kaihtimen_leveys = 0;
		double kaihtimen_korkeus = 0;
		if(
				OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())
				||
				OVILUOKKA.PANEELIOVI.equals(ovi.getOviluokka())
				||
				OVILUOKKA.ULKO_OVI.equals(ovi.getOviluokka())
				||
				RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())
		){
			kaihtimen_leveys = ovilehden_leveys - 2*pystyrunkopuun_leveys - 34;
//			kaihtimen_leveys = runkopuun_pituus_vaakapuu;
			kaihtimen_korkeus = lasiaukkokorkeus - 32;
//			if(OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())){
//				kaihtimen_korkeus
//			}
		}

		String katisyys = ovi.getOvikatisyys().toString();
		
		//Kätisyys päinvastainen ovikätisyyteen nähden lukuunottamatta POA-SA- ovea
		if(!RAKENNE.POA_SA.equals(ovi.getRakenne())){
			if(KATISYYS.OIKEA.equals(ovi.getOvikatisyys())){
				katisyys = KATISYYS.VASEN.toString();
			}
			else if(KATISYYS.VASEN.equals(ovi.getOvikatisyys())){
				katisyys = KATISYYS.OIKEA.toString();
			}
		}
		if(PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())){
			katisyys = "Oikea ja vasen (pariovi)";
		}
		
		Integer rivinumero = (int) ovi.getDokumentin_kentat().get("nro").getDoubleValue();
		
		String ristikkovalinta = ovi.getDokumenttiin_kuulumattomat_kentat().get("ristikkovalinta").getStringValue();
		if("".equals(ristikkovalinta)){
			ristikkovalinta = "Ei valittu Pronetissä";
		}
		
		double ristikon_kokovahennys = Liite_lasitilaus_EXCEL.hae_lasikokovahennys(ovi) + 8;
		double ristikon_leveys = lasiaukkokorkeus - ristikon_kokovahennys;
		double ristikon_korkeus = ovilehden_leveys - 2*pystyrunkopuun_leveys - ristikon_kokovahennys;
		String ristikon_koko = Formatointi.format4(ristikon_leveys) + "x" + Formatointi.format4(ristikon_korkeus); 
		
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
				dataCell.setCellValue(Formatointi.format4(lkm));
			}
			if(sarake.equals(SARAKE.KATISYYS)){
				dataCell.setCellValue(katisyys);
			}
			if(sarake.equals(SARAKE.LEVEYS)){
				dataCell.setCellValue(Formatointi.format4(kaihtimen_leveys));
			}
			if(sarake.equals(SARAKE.KORKEUS)){
				dataCell.setCellValue(Formatointi.format4(kaihtimen_korkeus));
			}
			if(sarake.equals(SARAKE.VARI)){
				dataCell.setCellValue("0159");
			}
			if(sarake.equals(SARAKE.RISTIKKO)){
				dataCell.setCellValue(ristikkovalinta);
			}
			if(sarake.equals(SARAKE.RISTIKON_KOKO)){
				dataCell.setCellValue(ristikon_koko);
			}
			if(sarake.equals(SARAKE.HUOM)){
				dataCell.setCellValue(huom);
			}
		}
	}
	
}
