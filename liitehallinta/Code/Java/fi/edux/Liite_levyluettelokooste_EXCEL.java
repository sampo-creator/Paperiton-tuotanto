package fi.edux;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.TreeMap;
import java.util.Vector;

import javax.faces.context.FacesContext;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.PrintSetup;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.lowagie.text.Document;
import com.lowagie.text.pdf.PdfWriter;

import testipackage.ENUMS;
import testipackage.Ovi2;
import testipackage.Oviluonti;
import testipackage.ENUMS.OVILUOKKA;
import testipackage.ENUMS.PARIOVITIETO;
import testipackage.ENUMS.RAKENNE;
import testipackage.ENUMS.TAYSLASINEN;
import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;
import fi.sentatel.notesorm.Tietokantaolio.DOKUMENTIN_KENTTATYYPPI;

public class Liite_levyluettelokooste_EXCEL {

	public static String DF3000 = "F4431AAEC7909E5AC22581D1004D936A";
	public static String DF3000_2 = "B17B0A1D0A066CAFC22585ED00265E41";
	public static String SAHKOLUKON_TYOSTO = "11F92113543F8DBEC2257F68002D4AB7";
	public static String OVEN_YLAOSAAN_LISAPUUTA_OVISULJINTA_VASTEN = "A19CB152E82D04EAC22583A100369A88";


	public enum SARAKE{
		RAKENNE("Rakenne"),
		RUNKOPUIDEN_PITUUS_PYSTYPUU("Pituus"),
		RUNKOPUIDEN_PAKSUUSTIEDOT_PYSTYPUU("Paksuus * Leveys"),
		RUNKOPUIDEN_MAARA_PYSTYPUU("Kpl"),
		RUNKOPUIDEN_PITUUS_VAAKAPUU("Pituus"),
		RUNKOPUIDEN_PITUUS_JAKOPUU("Pituus"),
		RUNKOPUIDEN_PAKSUUSTIEDOT_VAAKAPUU("Paksuus * Leveys"),
		RUNKOPUIDEN_MAARA_VAAKAPUU("Kpl"),
		RUNKOPUIDEN_MAARA_JAKOPUU("Kpl"),
		RUNKOPUUN_PAKSUUS("Puitevahvuus"),
		PINTALEVYN_VAHVUUS("Vahvuus"),
		PINTALEVYN_LEVEYS("Leveys"),
		PINTALEVYN_KORKEUS("Korkeus"),
		PINTA("Pinta"),
		SORMIJATKAMATON("Jatkettu/jatkamaton puu"),
		KYNNYKSEN_PITUUS("Pituus"),
		ERISTE("Eriste"),
		ERISTEEN_KORKEUS("Eristeen mitat"),
		TILAUSNUMERO("Tilausnro"),
		RIVI("Rivi"),
		KPL("Kpl"),
		LISALEVY_3MM("Lisälevy 3mm"),
		LEVYKPL("Levykpl"),
		X(""),
		TYHJA(""),
		HUOM("Huom"),
		PINTAKASITTELY_ULKO("Pintakäsittely (ulko)"),
		PINTAKASITTELY_SISA("Pintakäsittely (sisä)"),
		VIIVAKOODI("Viivakoodi"),
		OVIKATISYYS("Ovikätisyys")
		;
		
		private final String text;
		
		private SARAKE(final String text){
			this.text = text;
		}

	    @Override
	    public String toString() {
	        return text;
	    }
	}

	public static List<SARAKE> levysarakkeet_uusi(){
		List<SARAKE> levysarakkeet = 
			Arrays.asList(
			SARAKE.ERISTEEN_KORKEUS,
			SARAKE.PINTALEVYN_LEVEYS,
			SARAKE.RUNKOPUUN_PAKSUUS
		);
		return levysarakkeet;
	}

	public static void tulosta_ulko_ja_sisaoville(List<Ovi2> tilatut_ovet,List<Ovi2> tayslasiset_parvekeovet){

		try {
			for(Ovi2 ovi: tilatut_ovet){
				Dokumentin_kentta eristeen_koko_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.DOUBLE);
				ovi.getDokumenttiin_kuulumattomat_kentat().put("eristeen_koko_kentta", eristeen_koko_kentta);
			}
			for(Ovi2 ovi: tayslasiset_parvekeovet){
				Dokumentin_kentta eristeen_koko_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.DOUBLE);
				ovi.getDokumenttiin_kuulumattomat_kentat().put("eristeen_koko_kentta", eristeen_koko_kentta);
			}

			String temp = java.lang.System.getProperty("java.io.tmpdir");
			File file = new File(temp + "/levyluettelokooste.xlsx");
			FileOutputStream fileout = new FileOutputStream(file);
//			Document excel_doc = new Document();

			
			System.out.println("tulosta_levyluettelokooste");
//			Collections.sort(tilatut_ovet, Apufunktiot.Comparators.OVILAJITTELU_PINTALEVYN_VAHVUUDEN_PERUSTEELLA);
			
			String workbookName = "Levyluettelokooste";
			Workbook wb = new XSSFWorkbook();
			Sheet sheet1 = wb.createSheet("Eristeet");
//			sheet1.getPrintSetup().setLandscape(true);
			CellStyle bold_text = wb.createCellStyle();
			Font bold_font = wb.createFont();
			bold_font.setBold(true);
			bold_text.setFont(bold_font);
			bold_text.setWrapText(true);
			bold_text.setAlignment(HorizontalAlignment.CENTER);

			CellStyle bold_text2 = wb.createCellStyle();
			Font bold_font2 = wb.createFont();
			bold_font2.setBold(true);
			bold_text2.setFont(bold_font);
			bold_text2.setWrapText(true);

	        CellStyle cs = wb.createCellStyle();
	        cs.setAlignment(HorizontalAlignment.CENTER);
			//initialize the row and cell counters
			int rowCount=0;
			Cell dataCell = null;

			Row row = sheet1.createRow(0);
			row = sheet1.createRow(++rowCount);
			List<String> eristesarakkeet = Arrays.asList(
					"Eriste",
					"Eristeen koko",
					"Kpl"
//					,
//					"Tunniste"
			);
			for(int j = 0 ; j < eristesarakkeet.size() ; j++){
		        dataCell = row.createCell(j);
		        dataCell.setCellValue(eristesarakkeet.get(j));
		        dataCell.setCellStyle(bold_text2);
			}
			//ESITIEDOT
			sheet1.createFreezePane(0,2);
//
//	        dataCell = row.createCell(0);
//	        dataCell.setCellValue("Tilaussarja: " + Liite_kokoonpanoluettelo_PDF.hae_tilaussarja(tilatut_ovet));
//			row = sheet1.createRow(++rowCount);
//			
//	        dataCell = row.createCell(0);
//	        dataCell.setCellValue("Toimitusviikko: " + tilatut_ovet.get(0).getDokumentin_kentat().get("toimitusviikko").getStringValue());
//			row = sheet1.createRow(++rowCount);
//
//	        dataCell = row.createCell(0);
//	        dataCell.setCellValue("Tuotantoviikko: " + tilatut_ovet.get(0).hae_tuotantoviikko2());
//			row = sheet1.createRow(++rowCount);
//			row = sheet1.createRow(++rowCount);
			
			//LEVYTIEDOT
//			double levyja_yhteensa = 0;
			
			Levyluettelokoostelaskuri llkl = new Levyluettelokoostelaskuri();
			for(Ovi2 ovi: tilatut_ovet){
				llkl = tayta_yhteiset_sarakkeet(cs, sheet1, row, llkl, levysarakkeet_uusi(), Arrays.asList(ovi), PARIOVITIETO.EI_PARIOVI, bold_text);
				
				if(ovi.getPariovitieto().equals(ENUMS.PARIOVITIETO.TASAJAKOINEN_PARIOVI)){
					llkl = tayta_yhteiset_sarakkeet(cs, sheet1, row, llkl, levysarakkeet_uusi(), Arrays.asList(ovi), PARIOVITIETO.TASAJAKOINEN_PARIOVI, bold_text);
				}
				
				if(ovi.getPariovitieto().equals(ENUMS.PARIOVITIETO.LEVIKE)){
					llkl = tayta_yhteiset_sarakkeet(cs, sheet1, row, llkl, levysarakkeet_uusi(), Arrays.asList(ovi), PARIOVITIETO.LEVIKE, bold_text);
				}
	        }
			
			//Lisätään täyslasisten umpipoaovien runkopuut
			Levyluettelokoostelaskuri llkl2 = new Levyluettelokoostelaskuri();
			for(Ovi2 ovi: tayslasiset_parvekeovet){
				llkl2 = tayta_yhteiset_sarakkeet(cs, sheet1, row, llkl, levysarakkeet_uusi(), Arrays.asList(ovi), PARIOVITIETO.EI_PARIOVI, bold_text);
				
				if(ovi.getPariovitieto().equals(ENUMS.PARIOVITIETO.TASAJAKOINEN_PARIOVI)){
					llkl2 = tayta_yhteiset_sarakkeet(cs, sheet1, row, llkl, levysarakkeet_uusi(), Arrays.asList(ovi), PARIOVITIETO.TASAJAKOINEN_PARIOVI, bold_text);
				}
				
				if(ovi.getPariovitieto().equals(ENUMS.PARIOVITIETO.LEVIKE)){
					llkl2 = tayta_yhteiset_sarakkeet(cs, sheet1, row, llkl, levysarakkeet_uusi(), Arrays.asList(ovi), PARIOVITIETO.LEVIKE, bold_text);
				}
	        }
			llkl.getOvikoostemap_runkopuut().putAll(llkl2.getOvikoostemap_runkopuut());
			
//			rowCount = llkl.getRowCount();
//			row = sheet1.createRow(++rowCount);

			for(int j = 0 ; j < eristesarakkeet.size() ; j++){
		        dataCell = row.createCell(j);
		        dataCell.setCellValue(eristesarakkeet.get(j));
		        dataCell.setCellStyle(bold_text2);
			}
			row = sheet1.createRow(++rowCount);
			
			for(String key: llkl.getOvikoostemap_eristeet().keySet()){
		        List<Ovi2> ovilista = llkl.getOvikoostemap_eristeet().get(key);
		        double m2 = 0;
		        
		        double maara = ovilista.size();
		        String tunniste = "-";
		        if(ovilista.size() > 0){
		        	tunniste = 
		        		ovilista.get(0).getDokumentin_kentat().get("tilausnumero").getStringValue()
		        		+
		        		"/"
		        		+
		        		(int) ovilista.get(0).getDokumentin_kentat().get("nro").getDoubleValue()
		        	;
		        }
		        String eriste = key.substring(0,key.indexOf("&"));
		        if(eriste.contains("|")){
		        	eriste = eriste.substring(eriste.indexOf("|")+1,eriste.length());
		        }
				if("".equals(eriste)){
					continue;
				}
				for(int j = 0 ; j < eristesarakkeet.size() ; j++){
			        dataCell = row.createCell(j);
			        dataCell.setCellStyle(cs);
			        String eristeen_koko = key.substring(key.indexOf("&")+1,key.length());
					if(j == 0){
						dataCell.setCellValue(eriste);
//						dataCell.setCellValue(key);
					}
					if(j == 1){
						dataCell.setCellValue(eristeen_koko);
					}
					if(j == 2){
						dataCell.setCellValue((int) maara);
					}
//					if(j == 3){
//						dataCell.setCellValue(tunniste);
//					}
				}
				row = sheet1.createRow(++rowCount);
			}
			
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet1);

			sheet1.setFitToPage(true);
			PrintSetup ps = sheet1.getPrintSetup();
			ps.setFitWidth( (short) 1);
			ps.setFitHeight( (short) 0);
			ps.setLandscape(true);


			List<String> levysarakkeet = Arrays.asList(
					"Pinta",
					"Pintalevyn vahvuus",
					"Pintalevyn leveys",
					"Pintalevyn korkeus",
					"Levykappalemäärä"
			);


			Sheet sheet4 = wb.createSheet("Eristeet kooste");
			rowCount = 0;
			row = sheet4.createRow(0);
			row = sheet4.createRow(++rowCount);
			for(int j = 0 ; j < eristesarakkeet.size() ; j++){
		        dataCell = row.createCell(j);
		        dataCell.setCellValue(eristesarakkeet.get(j));
		        dataCell.setCellStyle(bold_text2);
			}
			//ESITIEDOT
			sheet4.createFreezePane(0,2);

			HashMap<String,Double> levykootByEriste = new HashMap<String,Double>();
			levykootByEriste.put("SPU uretaanieriste", 600.0*2600);
			levykootByEriste.put("Pellavalevy 2x25mm", 813.0*1838);
			levykootByEriste.put("PUR 64mm", 1200.0*2400);
			levykootByEriste.put("PUR 52mm + gyproc", 1200.0*2400);
			levykootByEriste.put("Lasivilla", 813.0*1932);
			levykootByEriste.put("Finnfoam 50mm", 600.0*2600);
			levykootByEriste.put("EPS-200 28mm", 779.0*1950);
			levykootByEriste.put("iso|EPS-200 53,4mm",814.0*1932); 
			levykootByEriste.put("pieni|EPS-200 53,4mm",714.0*1932); 
			levykootByEriste.put("pieni|EPS 69,7mm",714.0*1932);
			levykootByEriste.put("iso|EPS 69,7mm",814.0*1932);
			levykootByEriste.put("28mm pellava", 813.0*1838);
			
			HashMap<String,String> levykootByEriste_string = new HashMap<String,String>();
			levykootByEriste_string.put("SPU uretaanieriste", "600x2600");
			levykootByEriste_string.put("Pellavalevy 2x25mm", "813x1838");
			levykootByEriste_string.put("PUR 64mm", "1200x2400");
			levykootByEriste_string.put("PUR 52mm + gyproc", "1200x2400");
			levykootByEriste_string.put("Lasivilla", "813x1932");
			levykootByEriste_string.put("Finnfoam 50mm", "600x2600");
			levykootByEriste_string.put("EPS-200 28mm", "779x1950");
			levykootByEriste_string.put("iso|EPS-200 53,4mm","814x1932"); 
			levykootByEriste_string.put("pieni|EPS-200 53,4mm","714x1932"); 
			levykootByEriste_string.put("iso|EPS 69,7mm","814x1932");
			levykootByEriste_string.put("pieni|EPS 69,7mm","714x1932");
			levykootByEriste_string.put("28mm pellava", "813x1838");

			TreeMap<String,Double> levymaaratByEriste = new TreeMap<String,Double>();
			int printlimit = 10;
			for(String key: llkl.getOvikoostemap_eristeet().keySet()){
				String eriste = key.substring(0,key.indexOf("&"));
				String lisa = "";
		        if(eriste.contains("|")){
		        	lisa = eriste.substring(0,eriste.indexOf("|")+1);
		        	eriste = eriste.substring(eriste.indexOf("|")+1,eriste.length());
		        }
		        String eristeen_koko = key.substring(key.indexOf("&")+1,key.length());
//				if("EPS-200 53,4mm".equals(eriste)){
//					String eristeen_leveys =
//				}
				List<Ovi2> ovilista = llkl.getOvikoostemap_eristeet().get(key);
		        double m2 = 0;
		        Double maara = levymaaratByEriste.get(lisa+eriste);
		        if(maara == null){
		        	maara = 0.0;
		        }
		        for(Ovi2 ovi: ovilista){
		        	m2 += ovi.getDokumenttiin_kuulumattomat_kentat().get("eristeen_koko_kentta").getDoubleValue();
		        }
		        Double levykoko = levykootByEriste.get(lisa+eriste);
//		        System.out.println(m2 + " / " + levykoko);
		        if(levykoko != null){
		        	maara += m2/levykoko;
		        }
		        levymaaratByEriste.put(lisa+eriste, maara);
			}

			row = sheet4.createRow(++rowCount);
			for(String eriste: levymaaratByEriste.keySet()){
				String lisa = "";
		        if(eriste.contains("|")){
		        	lisa = eriste.substring(0,eriste.indexOf("|")+1);
		        	eriste = eriste.substring(eriste.indexOf("|")+1,eriste.length());
		        }
				if("".equals(eriste)){
					continue;
				}
		        Double maara = levymaaratByEriste.get(lisa+eriste);
		        if(maara == null){
		        	maara = 0.0;
		        }
		        for(int j = 0 ; j < eristesarakkeet.size() ; j++){
			        dataCell = row.createCell(j);
			        dataCell.setCellStyle(cs);
					if(j == 0){
						dataCell.setCellValue(eriste);
					}
					if(j == 1){
						dataCell.setCellValue(levykootByEriste_string.get(lisa+eriste));
					}
					if(j == 2){
						dataCell.setCellValue((int)Math.ceil((double)maara));
					}
				}
				row = sheet4.createRow(++rowCount);
			}
			
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet4);

			sheet4.setFitToPage(true);
			PrintSetup ps4 = sheet4.getPrintSetup();
			ps4.setFitWidth( (short) 1);
			ps4.setFitHeight( (short) 0);
			ps4.setLandscape(true);

			rowCount = 0;
			Sheet sheet2 = wb.createSheet("Levyt");
			row = sheet2.createRow(0);
			row = sheet2.createRow(++rowCount);
			for(int j = 0 ; j < levysarakkeet.size() ; j++){
		        dataCell = row.createCell(j);
		        dataCell.setCellValue(levysarakkeet.get(j));
		        dataCell.setCellStyle(bold_text2);
			}
			row = sheet2.createRow(++rowCount);
			for(String key: llkl.getOvikoostemap_levyt().keySet()){
		        List<Ovi2> ovilista = llkl.getOvikoostemap_levyt().get(key);
		        double maara = ovilista.size()*2;
		        String leveys = key.substring(0,key.indexOf("&"));
		        String vahvuus = key.substring(key.indexOf("&")+1,key.indexOf("@"));
		        String korkeus = key.substring(key.indexOf("@")+1,key.indexOf("|"));
		        double k = Double.parseDouble(korkeus);
		        double l = Double.parseDouble(leveys);
		        double v = Double.parseDouble(vahvuus);
		        if(l > 0 && k > 0 && v > 0){
		        	
		        }
		        else{
		        	continue;
		        }
		        String pintavari = key.substring(key.indexOf("|")+1,key.length());
				for(int j = 0 ; j < levysarakkeet.size() ; j++){
//					SARAKE sarake = levysarakkeet_uusi().get(j);
			        dataCell = row.createCell(j);
			        dataCell.setCellStyle(cs);
					if(j == 0){
						dataCell.setCellValue(pintavari);
					}
					if(j == 1){
						dataCell.setCellValue(vahvuus);
					}
					if(j == 2){
						dataCell.setCellValue(leveys);
					}
					if(j == 3){
						dataCell.setCellValue(korkeus);
					}
					if(j == 4){
						dataCell.setCellValue((int) maara);
					}
				}
				row = sheet2.createRow(++rowCount);
			}

			sheet2.createFreezePane(0,2);
			sheet2.getPrintSetup().setLandscape(true);
			
			row = sheet2.createRow(++rowCount);
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet2);

			sheet2.setFitToPage(true);
			PrintSetup ps2 = sheet2.getPrintSetup();
			ps2.setFitWidth( (short) 1);
			ps2.setFitHeight( (short) 0);
			ps2.setLandscape(true);


			Sheet sheet5 = wb.createSheet("Levyt kooste");
			rowCount = 0;
			row = sheet5.createRow(0);
			row = sheet5.createRow(++rowCount);
			for(int j = 0 ; j < levysarakkeet.size() ; j++){
		        dataCell = row.createCell(j);
		        dataCell.setCellValue(levysarakkeet.get(j));
		        dataCell.setCellStyle(bold_text2);
			}
			//ESITIEDOT
			sheet5.createFreezePane(0,2);
			
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet5);

			TreeMap<String,List<Ovi2>> levyt_kooste = new TreeMap<String,List<Ovi2>>();
			for(String key: llkl.getOvikoostemap_levyt().keySet()){
		        List<Ovi2> ovilista = llkl.getOvikoostemap_levyt().get(key);
		        double maara = ovilista.size()*2;
		        String leveys = key.substring(0,key.indexOf("&"));
		        String vahvuus = key.substring(key.indexOf("&")+1,key.indexOf("@"));
		        String korkeus = key.substring(key.indexOf("@")+1,key.indexOf("|"));
		        double k = Double.parseDouble(korkeus);
		        double l = Double.parseDouble(leveys);
		        double v = Double.parseDouble(vahvuus);
		        String kokoluokka = "-";
		        if(k < 2060.1){
		        	if(l < 850.1){
		        		kokoluokka = "a";
		        	}
		        	else if(l < 950.1){
		        		kokoluokka = "b";
		        	}
		        }
		        else if(k < 2260.1){
		        	if(l < 850.1){
		        		kokoluokka = "c";
		        	}
		        	else if(l < 950.1){
		        		kokoluokka = "d";
		        	}
		        }
		        if(l > 950 || k > 2260){
		        	kokoluokka = "e";
		        }
		        String pintavari = key.substring(key.indexOf("|")+1,key.length());
		        if(pintavari.toLowerCase().contains("hdf")){
		        	pintavari = "HDF";
		        }
		        String hakusana = pintavari + "&" + vahvuus + "|" + kokoluokka;
	        	List<Ovi2> lista = levyt_kooste.get(hakusana);
	        	if(lista == null){
	        		lista = new Vector<Ovi2>();
	        	}
	        	lista.addAll(ovilista);
	        	if(v > 0 && l > 0 && k > 0){
		        	levyt_kooste.put(hakusana, lista);
	        	}
			}

			HashMap<String,String> levyleveydetByKokoluokka = new HashMap<String,String>();
			levyleveydetByKokoluokka.put("a", "850");
			levyleveydetByKokoluokka.put("b", "950");
			levyleveydetByKokoluokka.put("c", "850");
			levyleveydetByKokoluokka.put("d", "950");
			levyleveydetByKokoluokka.put("e", "1220");

			HashMap<String,String> levykorkeudetByKokoluokka = new HashMap<String,String>();
			levykorkeudetByKokoluokka.put("a", "2060");
			levykorkeudetByKokoluokka.put("b", "2060");
			levykorkeudetByKokoluokka.put("c", "2260");
			levykorkeudetByKokoluokka.put("d", "2260");
			levykorkeudetByKokoluokka.put("e", "2440");
			
			row = sheet5.createRow(++rowCount);
			for(String key: levyt_kooste.keySet()){
		        List<Ovi2> ovilista = levyt_kooste.get(key);
		        double maara = ovilista.size()*2;
		        String pintavari = key.substring(0,key.indexOf("&"));
		        String vahvuus = key.substring(key.indexOf("&")+1,key.indexOf("|"));
		        double v = Double.parseDouble(vahvuus);
		        String kokoluokka = key.substring(key.indexOf("|")+1,key.length());
//		        System.out.println("kokoluokka: " + kokoluokka);
				for(int j = 0 ; j < levysarakkeet.size() ; j++){
//					SARAKE sarake = levysarakkeet_uusi().get(j);
			        dataCell = row.createCell(j);
			        dataCell.setCellStyle(cs);
					if(j == 0){
						dataCell.setCellValue(pintavari);
					}
					if(j == 1){
						dataCell.setCellValue(vahvuus);
					}
					if(j == 2){
						dataCell.setCellValue(levyleveydetByKokoluokka.get(kokoluokka));
					}
					if(j == 3){
						dataCell.setCellValue(levykorkeudetByKokoluokka.get(kokoluokka));
					}
					if(j == 4){
						dataCell.setCellValue((int) maara);
					}
				}
				row = sheet5.createRow(++rowCount);
			}
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet5);
			
			sheet5.setFitToPage(true);
			PrintSetup ps5 = sheet5.getPrintSetup();
			ps5.setFitWidth( (short) 1);
			ps5.setFitHeight( (short) 0);
			ps5.setLandscape(true);

			Sheet sheet3 = wb.createSheet("Runkopuut");
			rowCount = 0;
			row = sheet3.createRow(0);
			row = sheet3.createRow(++rowCount);
			
			List<String> runkopuusarakkeet = Arrays.asList(
					"Rakenne",
					"Puitevahvuus",
					"Runkopuumetrit",
					"Kpl"
			);
			for(int j = 0 ; j < runkopuusarakkeet.size() ; j++){
		        dataCell = row.createCell(j);
		        dataCell.setCellValue(runkopuusarakkeet.get(j));
		        dataCell.setCellStyle(bold_text2);
			}
			row = sheet3.createRow(++rowCount);

			for(String key: llkl.getOvikoostemap_runkopuut().keySet()){
		        List<Ovi2> ovilista = llkl.getOvikoostemap_runkopuut().get(key);
		        double maara = 0;
		        double runkometrit = 0;
		        for(Ovi2 ovi: ovilista){
		        	double runkopuun_pituus_vaakapuu = ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu").getDoubleValue();
		        	double runkopuun_pituus_pystypuu = ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu").getDoubleValue();
		        	double runkopuun_pituus_vaakapuu_levikeovi = ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu_levikeovi").getDoubleValue();
		        	runkometrit += 2*(runkopuun_pituus_vaakapuu + runkopuun_pituus_pystypuu);
		        	maara += 4;
		        	if(
		        			PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())
		        			||
		        			PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())
		        	){
		        		runkometrit += 2*(runkopuun_pituus_vaakapuu_levikeovi + runkopuun_pituus_pystypuu);
		        		maara += 4;
			        }
		        }
		        String rakenne = key.substring(0,key.indexOf("&"));
				for(int j = 0 ; j < runkopuusarakkeet.size() ; j++){
			        dataCell = row.createCell(j);
			        dataCell.setCellStyle(cs);
			        String puitevahvuus = key.substring(key.indexOf("&")+1,key.length());
					if(j == 0){
						dataCell.setCellValue(rakenne);
					}
					if(j == 1){
						dataCell.setCellValue(puitevahvuus);
					}
					if(j == 2){
						dataCell.setCellValue((int) (runkometrit/1000));
					}
					if(j == 3){
						dataCell.setCellValue((int) maara);
					}
				}
				row = sheet3.createRow(++rowCount);
			}

			sheet3.createFreezePane(0,2);
			sheet3.getPrintSetup().setLandscape(true);
			
			row = sheet3.createRow(++rowCount);
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet3);

			sheet3.setFitToPage(true);
			PrintSetup ps3 = sheet3.getPrintSetup();
			ps3.setFitWidth( (short) 1);
			ps3.setFitHeight( (short) 0);
			ps3.setLandscape(true);


			wb.write(fileout);
			TietokantaKasittelyCustom.liita_excel(file, "levyluettelokooste");
//			String fileName = workbookName+".xlsx";
//			FacesContext fc = FacesContext.getCurrentInstance();
//			HttpServletResponse pageResponse = (HttpServletResponse) fc.getExternalContext().getResponse();
//			ServletOutputStream pageOutput = pageResponse.getOutputStream();
//			pageResponse.setContentType("application/x-ms-excel");
//			pageResponse.setHeader("Cache-Control", "no-cache");
//			pageResponse.setHeader("Content-Disposition","inline; filename=" + fileName);
//			wb.write(pageOutput);
//			pageOutput.flush();
//			pageOutput.close();
//			fc.responseComplete();
		} catch (Exception e) {
			e.printStackTrace();
		} 
	}
	
	public static boolean on_viilupintainen_ovi(Ovi2 ovi){
		HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi);
		if(
				//viilupintaisille oville maininta ylimääräisestä HDF levystä
				RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())
		){
			if(
					varit.get("ulkovari").toLowerCase().contains("viilu")
					||
					varit.get("ulkovari").toLowerCase().contains("teak")
			){
				return true;
			}
		}
		else{
			if(
					varit.get("ulkovari").toLowerCase().contains("viilu")
				){
				return true;
			}
		}
		return false;
	}
	
	public static boolean ovella_sahkolukon_tyosto(Ovi2 ovi){

		for(Tietokantaolio lisavaruste: ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE)){
			String valinta = lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("valinta").getStringValue();
			String valintaid = lisavaruste.getDokumentin_kentat().get("valintaid").getStringValue();
			if(
					//sähkölukon työstö
					SAHKOLUKON_TYOSTO.equals(valintaid)
			){
				return true;
			}
		}
		return false;
	}
	
	public static Levyluettelokoostelaskuri tayta_yhteiset_sarakkeet(CellStyle cs, Sheet sheet, Row row, Levyluettelokoostelaskuri llkl, List<SARAKE> sarakkeet, List<Ovi2> ovet, PARIOVITIETO pariovitieto, CellStyle bold_text){
		int rowCount = llkl.getRowCount();
		for(Ovi2 ovi: ovet){

			Dokumentin_kentta eristeen_koko_kentta = ovi.getDokumenttiin_kuulumattomat_kentat().get("eristeen_koko_kentta");
			boolean print = false;
			if("231931".equals(ovi.getDokumentin_kentat().get("viivakoodi"))){
				print = true;
			}
			
			String sormijatkamaton = "jatkettu";
			for(Tietokantaolio lisavaruste: ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE)){
				String valinta = lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("valinta").getStringValue();
				if(valinta.toLowerCase().contains("sormijatkamaton")){
					sormijatkamaton = "jatkamaton";
				}
			}
			
			String huom_kayntiovi = "";
			String huom_levikeovi = "";
			boolean df3000 = false;
			boolean sahkolukon_tyosto = false;
			boolean ylaosaan_lisapuuta = false;
//			System.out.println();
			if(ovi.getDokumenttiin_kuulumattomat_kentat().get("lukkorunko2_viesti_tyolapuille") != null){
				String viesti_tyolapuille = ovi.getDokumenttiin_kuulumattomat_kentat().get("lukkorunko2_viesti_tyolapuille").getStringValue();
				huom_kayntiovi = huom_kayntiovi + viesti_tyolapuille + ", ";
			}
			for(Tietokantaolio lisavaruste: ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE)){
				String valinta = lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("valinta").getStringValue();
				String valintaid = lisavaruste.getDokumentin_kentat().get("valintaid").getStringValue();
				
//				if(lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("viesti_tyolapuille") != null){
//					String viesti_tyolapuille = lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("viesti_tyolapuille").getStringValue();
//					huom_kayntiovi = huom_kayntiovi + viesti_tyolapuille + ", ";
//				}
				
				if(
						//df3000
						DF3000.equals(valintaid)
						||
						DF3000_2.equals(valintaid)
//						valinta.toLowerCase().contains("cr upotettava pikasalpa")
				){
					df3000 = true;
					huom_levikeovi = huom_levikeovi + valinta + ", ";
//					huom_kayntiovi = huom_kayntiovi + valinta + ", ";
				}
				if(
						//sähkölukon työstö
						SAHKOLUKON_TYOSTO.equals(valintaid)
				){
//					valinta = "sähköputkitus";
					sahkolukon_tyosto = true;
					huom_kayntiovi = huom_kayntiovi + valinta + ", ";
				}
				if(
						//oven yläosaan lisäpuuta ovisuljinta varten
						OVEN_YLAOSAAN_LISAPUUTA_OVISULJINTA_VASTEN.equals(valintaid)
				){
					ylaosaan_lisapuuta = true;
					huom_kayntiovi = huom_kayntiovi + valinta + ", ";
				}
			}
			double runkopuun_paksuus =  ovi.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue();
			double kertopuuvahennys =  ovi.getDokumentin_kentat().get("kertopuuvahennys").getDoubleValue();
			double runkopuun_pituus_vaakapuu = ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu").getDoubleValue();
			double runkopuun_leveys_vaakapuu = ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu").getDoubleValue();
			if(OVILUOKKA.ULKO_OVI.equals(ovi.getOviluokka())){
				runkopuun_leveys_vaakapuu = 60;
			}
			double runkopuun_leveys_pystypuu = ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu").getDoubleValue();
			double runkopuun_pituus_pystypuu = ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu").getDoubleValue();
			double runkopuun_pituus_vaakapuu_levikeovi = ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu_levikeovi").getDoubleValue();
			String vaakapuuvahvuus = Formatointi.format1(runkopuun_paksuus) + "x" +  Formatointi.format1(runkopuun_leveys_vaakapuu);
			String pystypuuvahvuus = Formatointi.format1(runkopuun_paksuus) + "x" +  Formatointi.format1(runkopuun_leveys_pystypuu);
			String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
			HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi);
	
			
			double pintalevyn_leveys = ovi.getDokumentin_kentat().get("pintalevyn_leveys").getDoubleValue() + ovi.getDokumentin_kentat().get("pintalevyn_leveyslisays").getDoubleValue();
			double pintalevyn_leveys_levikeovi = ovi.getDokumentin_kentat().get("pintalevyn_leveys_levikeovi").getDoubleValue() + ovi.getDokumentin_kentat().get("pintalevyn_leveyslisays").getDoubleValue();
			double pintalevyn_korkeus = ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu").getDoubleValue() + ovi.getDokumentin_kentat().get("pintalevyn_korkeuslisays").getDoubleValue();

			if(Oviluonti.on_sahkopieli(ovi)){
				double ovilehden_leveys = ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue();
				double ovilehden_korkeus = ovi.getDokumentin_kentat().get("ovilehden_korkeus").getDoubleValue();
				runkopuun_pituus_vaakapuu = ovilehden_leveys;
				runkopuun_pituus_pystypuu = ovilehden_korkeus;
				runkopuun_leveys_vaakapuu = 0;
				runkopuun_leveys_pystypuu = 0;
			}
			double eristeen_korkeus = runkopuun_pituus_pystypuu - 2*runkopuun_leveys_vaakapuu;
			
//				System.out.println(runkopuun_pituus_pystypuu + " - " + runkopuun_leveys_vaakapuu);
//				System.out.println("eristeen_korkeus: " + eristeen_korkeus);
			
			if(RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())){
				eristeen_korkeus = eristeen_korkeus - 1;
			}
			if(RAKENNE.ETURAKENNE_PALO_OVI.equals(ovi.getRakenne())){
				eristeen_korkeus = eristeen_korkeus - 1;
			}

			if(Oviluonti.on_sahkopieli(ovi)){
				double kayntivali = ovi.getDokumentin_kentat().get("kayntivali").getDoubleValue();
				double ovilehden_korkeus = ovi.getDokumentin_kentat().get("ovilehden_korkeus").getDoubleValue();
				double ovikorkeus = ovi.getDokumentin_kentat().get("ovikorkeus").getDoubleValue();
				double karmin_pituus_pysty = ovi.getDokumentin_kentat().get("karmin_pituus_pysty").getDoubleValue();
				double karmin_pituus_pysty_korjaus = ovikorkeus - karmin_pituus_pysty;
//				System.out.println(ovilehden_korkeus + " - " + ovikorkeus + " - " + karmin_pituus_pysty + " - " + karmin_pituus_pysty_korjaus);
				eristeen_korkeus = ovilehden_korkeus - karmin_pituus_pysty_korjaus/2 - kayntivali;
			}
			
			//lkm
			int lkm = (int) ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
//			int ovilkm = lkm;
//			int levylkm = lkm*2;
			//rivinumerolista
			Integer rivinumero = (int) ovi.getDokumentin_kentat().get("nro").getDoubleValue();
//			row = sheet.createRow(++rowCount);
			boolean on_clt_ovi = false;
			if(RAKENNE.CLT_KERROSPUUOVI.equals(ovi.getRakenne())){
				on_clt_ovi = true;
			}
			
			
//			System.out.println("ovimalli: " + ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue().toLowerCase());
			for(int j = 0 ; j < sarakkeet.size() ; j++){
				SARAKE sarake = sarakkeet.get(j);
//		        Cell dataCell = row.createCell(j);
//		        dataCell.setCellStyle(cs);
				if(sarake.equals(SARAKE.LISALEVY_3MM) && !on_clt_ovi){
					String lisalevy = "Ei";
					if(on_viilupintainen_ovi(ovi) && RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())){
						lisalevy = "Ei";
					}
					if(on_viilupintainen_ovi(ovi) && RAKENNE.KERROSTASO_OVI_40.equals(ovi.getRakenne())){
						lisalevy = "Ei";
					}
					if(on_viilupintainen_ovi(ovi) && RAKENNE.KERROSTASO_OVI_77.equals(ovi.getRakenne())){
						lisalevy = "Kyllä";
					}
					if(RAKENNE.ETURAKENNE_PALO_OVI.equals(ovi.getRakenne())){
						lisalevy = "Kyllä";
					}
//					dataCell.setCellValue(lisalevy);
					
				}
				if(sarake.equals(SARAKE.RUNKOPUUN_PAKSUUS) && !on_clt_ovi){
//					dataCell.setCellValue(runkopuun_paksuus);
					
					//RUNKOPUUKOOSTE
					String rakenne = hae_rakennelyhenne(ovi.getRakenne());
					String runkokey = rakenne + "&" + Formatointi.format1(runkopuun_paksuus);
					List<Ovi2> ovilista = llkl.getOvikoostemap_runkopuut().get(runkokey);
					if(ovilista == null){
						ovilista = new Vector<Ovi2>();
					}
					ovilista.add(ovi);
					llkl.getOvikoostemap_runkopuut().put(runkokey, ovilista);
				}
				if(sarake.equals(SARAKE.VIIVAKOODI)){
//					dataCell.setCellValue((ovi.getDokumentin_kentat().get("viivakoodi").getStringValue()));
				}
				if(sarake.equals(SARAKE.ERISTE)){
//					dataCell.setCellValue((ovi.getDokumentin_kentat().get("eriste").getStringValue()));
				}
				if(sarake.equals(SARAKE.TILAUSNUMERO)){
//					dataCell.setCellValue(tilausnumero);
				}
				if(sarake.equals(SARAKE.KPL)){
//					dataCell.setCellValue(lkm);
				}
				if(sarake.equals(SARAKE.LEVYKPL)){
//					dataCell.setCellValue(levylkm);
				}
				if(sarake.equals(SARAKE.X)){
//					dataCell.setCellValue("X");
//					dataCell.setCellStyle(bold_text);
				}
				if(sarake.equals(SARAKE.SORMIJATKAMATON)){
//					dataCell.setCellValue(sormijatkamaton);
				}
				if(sarake.equals(SARAKE.KYNNYKSEN_PITUUS)){
//					dataCell.setCellValue("kynnyksen pituus");
				}
				if(sarake.equals(SARAKE.PINTA) && !on_clt_ovi){
//					dataCell.setCellValue(Apufunktiot.pintavari(ovi));
				}
				if(sarake.equals(SARAKE.PINTAKASITTELY_ULKO)){
//					dataCell.setCellValue(varit.get("ulkovari"));
				}
				if(sarake.equals(SARAKE.PINTAKASITTELY_SISA)){
//					dataCell.setCellValue(varit.get("sisavari"));
				}
				if(sarake.equals(SARAKE.RUNKOPUIDEN_MAARA_VAAKAPUU) && !on_clt_ovi){
//					dataCell.setCellValue(Integer.toString(2*lkm));
				}
				if(sarake.equals(SARAKE.RUNKOPUIDEN_MAARA_JAKOPUU) && !on_clt_ovi){
//					dataCell.setCellValue(Integer.toString(lkm));
				}
				if(sarake.equals(SARAKE.RAKENNE)){
//					dataCell.setCellValue(hae_rakennelyhenne(ovi.getRakenne()));
				}
				if(sarake.equals(SARAKE.RUNKOPUIDEN_PITUUS_PYSTYPUU) && !on_clt_ovi){
//					dataCell.setCellValue(Formatointi.format1(runkopuun_pituus_pystypuu));
//					dataCell.setCellStyle(bold_text);
				}
				if(sarake.equals(SARAKE.RUNKOPUIDEN_PAKSUUSTIEDOT_PYSTYPUU) && !on_clt_ovi){
//					dataCell.setCellValue(pystypuuvahvuus);
				}
				if(sarake.equals(SARAKE.RUNKOPUIDEN_PAKSUUSTIEDOT_VAAKAPUU) && !on_clt_ovi){
//					dataCell.setCellValue(vaakapuuvahvuus);
				}
//				if(sarake.equals(SARAKE.ERISTELEVYN_KORKEUS)){
//					dataCell.setCellValue(Formatointi.format1(ovi.getDokumentin_kentat().get("ovilehden_korkeus").getDoubleValue() - 2 * ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu").getDoubleValue()));
//				}
				if(sarake.equals(SARAKE.PINTALEVYN_VAHVUUS) && !on_clt_ovi){
//					dataCell.setCellValue(ovi.getDokumentin_kentat().get("pintalevyn_vahvuus").getDoubleValue());
				}
				if(sarake.equals(SARAKE.PINTALEVYN_KORKEUS)){
					if(
							RAKENNE.POA_SA.equals(ovi.getRakenne())
							||
							RAKENNE.POA_UA.equals(ovi.getRakenne())
					){
						eristeen_korkeus = Liite_levyluettelo_EXCEL.eristeen_korkeus_poa(ovi);
						if(eristeen_korkeus > 0){
							pintalevyn_korkeus = eristeen_korkeus - 3;
						}
						else{
							pintalevyn_korkeus = 0;
						}
					}
//					dataCell.setCellValue(pintalevyn_korkeus);
				}
				if(PARIOVITIETO.EI_PARIOVI.equals(pariovitieto)){
					
					if(sarake.equals(SARAKE.RUNKOPUIDEN_MAARA_PYSTYPUU) && !on_clt_ovi){
//						dataCell.setCellValue(Integer.toString(2*lkm));
					}
					if(sarake.equals(SARAKE.HUOM) && !on_clt_ovi){
//						dataCell.setCellValue(huom_kayntiovi);
					}
					if(sarake.equals(SARAKE.ERISTEEN_KORKEUS) && !on_clt_ovi){
						double mitta = eristeen_korkeus;
						if(ylaosaan_lisapuuta){
							if(RAKENNE.VALIOVI.equals(ovi.getRakenne())){
								mitta = runkopuun_pituus_pystypuu - 156;
							}
							if(RAKENNE.VALIOVI_DB.equals(ovi.getRakenne())){
								mitta = runkopuun_pituus_pystypuu - 156;
							}
							else{
								mitta = runkopuun_pituus_pystypuu - 180;
							}
						}
						if(sahkolukon_tyosto){
							if(RAKENNE.VALIOVI.equals(ovi.getRakenne())){
								mitta = runkopuun_pituus_pystypuu - 210;
							}
							else{
								mitta = runkopuun_pituus_pystypuu - 240;
							}
						}
						if(
								RAKENNE.POA_SA.equals(ovi.getRakenne())
								||
								RAKENNE.POA_UA.equals(ovi.getRakenne())
						){
//							mitta = 0;
							mitta = Liite_levyluettelo_EXCEL.eristeen_korkeus_poa(ovi);
						}
						double eristeen_leveys = runkopuun_pituus_vaakapuu - kertopuuvahennys;
						if(RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())){
							eristeen_leveys = eristeen_leveys - 1;
						}
						if(RAKENNE.ETURAKENNE_PALO_OVI.equals(ovi.getRakenne())){
							eristeen_leveys = eristeen_leveys - 1;
						}
						if(
								RAKENNE.POA_SA.equals(ovi.getRakenne())
								||
								RAKENNE.POA_UA.equals(ovi.getRakenne())
						){
							eristeen_leveys = eristeen_leveys - 2;
						}
						String eristeen_koko_kayntiovi = Formatointi.format4(eristeen_leveys) + "x" + Formatointi.format4(mitta);
						if(Oviluonti.on_sahkopieli(ovi)){
							eristeen_koko_kayntiovi = Liite_levyluettelo_EXCEL.eristeen_koko_sahkopieli(ovi); 
						}
//						dataCell.setCellValue(eristeen_koko_kayntiovi);
						
						//ERISTEKOOSTE
						String eriste = ovi.getDokumentin_kentat().get("eriste").getStringValue();
						String eriste_pelkka = ovi.getDokumentin_kentat().get("eriste").getStringValue();
//						String eristekey = eriste;
						String eristekey = eriste + "&" + eristeen_koko_kayntiovi;
						if(eriste.equals("EPS-200 53,4mm") || eriste.equals("EPS 69,7mm")){
							if(eristeen_leveys < 715){
								eristekey = "pieni|" + eristekey;
							}
							else{
								eristekey = "iso|" + eristekey;
							}
						}
						List<Ovi2> ovilista = llkl.getOvikoostemap_eristeet().get(eristekey);
						if(ovilista == null){
							ovilista = new Vector<Ovi2>();
						}
						eristeen_koko_kentta.setDoubleValue(eristeen_koko_kentta.getDoubleValue() + eristeen_leveys*mitta);
						if(eristeen_leveys > 0 && eristeen_korkeus > 0 && !"".equals(eriste_pelkka)){
							ovilista.add(ovi);
						}
						llkl.getOvikoostemap_eristeet().put(eristekey, ovilista);
					}
					if(sarake.equals(SARAKE.RUNKOPUIDEN_PITUUS_VAAKAPUU) && !on_clt_ovi){
//						dataCell.setCellValue(Formatointi.format1(ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu").getDoubleValue()));
//						dataCell.setCellStyle(bold_text);
					}
					if(sarake.equals(SARAKE.RUNKOPUIDEN_PITUUS_JAKOPUU) && !on_clt_ovi){
//						dataCell.setCellValue(Formatointi.format1(ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu").getDoubleValue()));
					}
					if(sarake.equals(SARAKE.PINTALEVYN_LEVEYS)){
						if(
								RAKENNE.POA_SA.equals(ovi.getRakenne())
								||
								RAKENNE.POA_UA.equals(ovi.getRakenne())
						){
							pintalevyn_leveys = runkopuun_pituus_vaakapuu-5;
						}
//						dataCell.setCellValue(pintalevyn_leveys);

						
						//LEVYKOOSTE
						double pintalevyn_vahvuus = ovi.getDokumentin_kentat().get("pintalevyn_vahvuus").getDoubleValue();
						String levykey = 
							(int)pintalevyn_leveys
							+ 
							"&"
							+ 
							(int)pintalevyn_vahvuus
							+
							"@"
							+ 
							(int)pintalevyn_korkeus
							+
							"|"
							+
							Apufunktiot.pintavari(ovi);
						List<Ovi2> ovilista = llkl.getOvikoostemap_levyt().get(levykey);
						if(ovilista == null){
							ovilista = new Vector<Ovi2>();
						}
						ovilista.add(ovi);
						llkl.getOvikoostemap_levyt().put(levykey, ovilista);
					}
					if(sarake.equals(SARAKE.RIVI)){
//						dataCell.setCellValue(rivinumero);
					}
				}
				else{
					if(sarake.equals(SARAKE.RUNKOPUIDEN_MAARA_PYSTYPUU) && !on_clt_ovi){
						int kpl = 2*lkm;
						if(df3000){
							kpl = 3*lkm;
						}
//						dataCell.setCellValue(Integer.toString(kpl));
					}
					if(sarake.equals(SARAKE.HUOM) && !on_clt_ovi){
//						dataCell.setCellValue(huom_kayntiovi);
//						dataCell.setCellValue(huom_levikeovi);
					}
					if(sarake.equals(SARAKE.ERISTEEN_KORKEUS) && !on_clt_ovi){
						double eristeen_leveys = runkopuun_pituus_vaakapuu_levikeovi - kertopuuvahennys;
						if(df3000){
							eristeen_leveys -= runkopuun_leveys_pystypuu;
						}
						if(RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())){
							eristeen_leveys = eristeen_leveys - 1;
						}
						if(RAKENNE.ETURAKENNE_PALO_OVI.equals(ovi.getRakenne())){
							eristeen_leveys = eristeen_leveys - 1;
						}
						

						if(
								RAKENNE.POA_SA.equals(ovi.getRakenne())
								||
								RAKENNE.POA_UA.equals(ovi.getRakenne())
						){
							eristeen_korkeus = Liite_levyluettelo_EXCEL.eristeen_korkeus_poa(ovi);
						}
//						dataCell.setCellValue(Formatointi.format4(eristeen_leveys) + "x" + Formatointi.format4(eristeen_korkeus));

						
						//ERISTEKOOSTE
						String eristeen_koko_levikeovi = Formatointi.format4(eristeen_leveys) + "x" + Formatointi.format4(eristeen_korkeus);
						String eriste = ovi.getDokumentin_kentat().get("eriste").getStringValue();
						String eriste_pelkka = ovi.getDokumentin_kentat().get("eriste").getStringValue();
						String eristekey = eriste + "&" + eristeen_koko_levikeovi;
						if(eriste.equals("EPS-200 53,4mm") || eriste.equals("EPS 69,7mm")){
							if(eristeen_leveys < 715){
								eristekey = "pieni|" + eristekey;
							}
							else{
								eristekey = "iso|" + eristekey;
							}
						}
						List<Ovi2> ovilista = llkl.getOvikoostemap_eristeet().get(eristekey);
						if(ovilista == null){
							ovilista = new Vector<Ovi2>();
						}
						eristeen_koko_kentta.setDoubleValue(eristeen_koko_kentta.getDoubleValue() + eristeen_leveys*eristeen_korkeus);
						if(eristeen_leveys > 0 && eristeen_korkeus > 0 && !"".equals(eriste_pelkka)){
							ovilista.add(ovi);
						}
						llkl.getOvikoostemap_eristeet().put(eristekey, ovilista);
					}
					if(sarake.equals(SARAKE.RUNKOPUIDEN_PITUUS_VAAKAPUU) && !on_clt_ovi){
						log("runkopuun_pituus_vaakapuu_levikeovi2: " + ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu_levikeovi").getDoubleValue());
						double mitta = ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu_levikeovi").getDoubleValue();
						if(df3000){
							mitta -= runkopuun_leveys_pystypuu;
						}
//						dataCell.setCellValue(Formatointi.format1(mitta));
//						dataCell.setCellStyle(bold_text);
					}
					if(sarake.equals(SARAKE.RUNKOPUIDEN_PITUUS_JAKOPUU) && !on_clt_ovi){
						double mitta = ovi.getDokumentin_kentat().get("runkopuun_pituus_jakopuu_levikeovi").getDoubleValue();
						if(df3000){
							mitta -= runkopuun_leveys_pystypuu;
						}
//						dataCell.setCellValue(Formatointi.format1(mitta));
					}
					if(sarake.equals(SARAKE.PINTALEVYN_LEVEYS)){
						if(
								RAKENNE.POA_UA.equals(ovi.getRakenne())
						){
							pintalevyn_leveys_levikeovi = runkopuun_pituus_vaakapuu_levikeovi-5;
							if(!PARIOVITIETO.EI_PARIOVI.equals(ovi.getPariovitieto())){
								pintalevyn_leveys_levikeovi = pintalevyn_leveys_levikeovi - 26;
							}
						}
						if(
								RAKENNE.POA_SA.equals(ovi.getRakenne())
						){
							pintalevyn_leveys_levikeovi = runkopuun_pituus_vaakapuu_levikeovi-5;
							if(!PARIOVITIETO.EI_PARIOVI.equals(ovi.getPariovitieto())){
								pintalevyn_leveys_levikeovi = pintalevyn_leveys_levikeovi - 27;
							}
						}
//						dataCell.setCellValue(pintalevyn_leveys_levikeovi);

						
						//LEVYKOOSTE
						double pintalevyn_vahvuus = ovi.getDokumentin_kentat().get("pintalevyn_vahvuus").getDoubleValue();
						String levykey = 
							(int)pintalevyn_leveys_levikeovi
							+ 
							"&"
							+ 
							(int)pintalevyn_vahvuus
							+
							"@"
							+ 
							(int)pintalevyn_korkeus
							+
							"|"
							+
							Apufunktiot.pintavari(ovi);
						List<Ovi2> ovilista = llkl.getOvikoostemap_levyt().get(levykey);
						if(ovilista == null){
							ovilista = new Vector<Ovi2>();
						}
						ovilista.add(ovi);
						llkl.getOvikoostemap_levyt().put(levykey, ovilista);
					}
					if(sarake.equals(SARAKE.RIVI)){
//						dataCell.setCellValue(rivinumero +  "(L)");
					}
					ovi.getDokumenttiin_kuulumattomat_kentat().put("eristeen_koko_kentta", eristeen_koko_kentta);
				}
			}
		}
		llkl.setRowCount(rowCount);
		return llkl;
	}
	
	private static double eristeen_korkeus_poa(Ovi2 ovi) {
		if(TAYSLASINEN.KYLLA.equals(ovi.getTayslasinen())){
			return 0;
		}
		double lasiaukkokorkeus_original = ovi.getDokumentin_kentat().get(
		"lasiaukkokorkeus").getDoubleValue();
		double ovilehden_korkeus = ovi.getDokumentin_kentat().get("ovilehden_korkeus").getDoubleValue();
		double runkopuun_leveys_vaakapuu = ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu").getDoubleValue();
		double runkopuun_leveys_jakopuu = ovi.getDokumentin_kentat().get("runkopuun_leveys_jakopuu").getDoubleValue();
//		double karmivahennys = 96;
		double jakopuu1 = ovi.getDokumentin_kentat().get("jakopuu")
		.getDoubleValue();
		String jakopuu1s = ovi.getDokumentin_kentat().get("jakopuu").getStringValue();
		double lasiaukkokorkeus = ovi.getDokumentin_kentat().get(
		"lasiaukkokorkeus").getDoubleValue();
//		System.out.println("lasiaukkokorkeus: " + lasiaukkokorkeus);
//		System.out.println("jakopuu1: " + jakopuu1);
		if(lasiaukkokorkeus > 0 && jakopuu1 < 0.1){
			return ovilehden_korkeus - lasiaukkokorkeus - 2*runkopuun_leveys_vaakapuu - runkopuun_leveys_jakopuu - 2;
		}
		else if(jakopuu1 > 0){
			return ovilehden_korkeus - jakopuu1 - runkopuun_leveys_vaakapuu - 2;
		}
		else if(jakopuu1s.toString().toLowerCase().contains("keskellä")){
			return (ovilehden_korkeus - runkopuun_leveys_vaakapuu*2 - runkopuun_leveys_jakopuu)/2 - 2;
		}
		else if(lasiaukkokorkeus < 0.1){
			return ovilehden_korkeus - 2*runkopuun_leveys_vaakapuu - 2;
		}
		
		return 0;
	}

	public static String eristeen_koko_sahkopieli(Ovi2 ovi){
		try{
			if(Oviluonti.on_sahkopieli(ovi)){

//				double kayntivali = ovi.getDokumentin_kentat().get("kayntivali").getDoubleValue();
				double ovilehden_korkeus = ovi.getDokumentin_kentat().get("ovilehden_korkeus").getDoubleValue();
//				double ovikorkeus = ovi.getDokumentin_kentat().get("ovikorkeus").getDoubleValue();
//				double karmin_pituus_pysty = ovi.getDokumentin_kentat().get("karmin_pituus_pysty").getDoubleValue();
//				double karmin_pituus_pysty_korjaus = ovikorkeus - karmin_pituus_pysty;
//				double eristeen_korkeus = ovilehden_korkeus - karmin_pituus_pysty_korjaus/2 - kayntivali;
//				
				double ovilehden_leveys = ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue();
				return Formatointi.format4(ovilehden_leveys-61) + "x" + Formatointi.format4(ovilehden_korkeus-61);
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
	
	public static String hae_rakennelyhenne(RAKENNE rakenne){
		if(RAKENNE.VALIOVI.equals(rakenne)){
			return "VO";
		}
		if(RAKENNE.KERROSTASO_OVI.equals(rakenne)){
			return "KRST";
		}
		if(RAKENNE.BASIC_STRUCTURE.equals(rakenne)){
			return "BASIC";
		}
		if(RAKENNE.ETURAKENNE.equals(rakenne)){
			return "ETU";
		}
		if(RAKENNE.VAKIORAKENNE.equals(rakenne)){
			return "VAKIO";
		}
		if(RAKENNE.MATALAENERGIARAKENNE.equals(rakenne)){
			return "MARA";
		}
		if(RAKENNE.PALO_EI30.equals(rakenne)){
			return "PYRO";
		}
		if(RAKENNE.DESIBELIRAKENNE.equals(rakenne)){
			return "DB";
		}
		return rakenne.toString();
	}
	
	public static void log(String text){
		System.out.println(Liite_levyluettelo_EXCEL.class.getName() + ": " + text);
	}
	
	
}
