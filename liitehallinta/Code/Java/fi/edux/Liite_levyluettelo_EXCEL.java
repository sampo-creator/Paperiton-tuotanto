package fi.edux;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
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

import testipackage.ENUMS;
import testipackage.Ovi2;
import testipackage.Oviluonti;
import testipackage.ENUMS.OVILUOKKA;
import testipackage.ENUMS.PARIOVITIETO;
import testipackage.ENUMS.RAKENNE;
import testipackage.ENUMS.TAYSLASINEN;
import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;
import fi.sentatel.notesorm.Tietokantaolio.DOKUMENTIN_KENTTATYYPPI;

public class Liite_levyluettelo_EXCEL {

	public static String DF3000 = "F4431AAEC7909E5AC22581D1004D936A";
	public static String DF3000_2 = "B17B0A1D0A066CAFC22585ED00265E41";
	public static String DF3000ap = "2D7090D4ABC23FF0C2258B3200380DEC";
	public static String DF3000ap_2 = "AFC4B039D87EE6B0C2258B3200381A02";
	public static String SAHKOLUKON_TYOSTO = "11F92113543F8DBEC2257F68002D4AB7";
	public static String OVEN_YLAOSAAN_LISAPUUTA_OVISULJINTA_VASTEN = "A19CB152E82D04EAC22583A100369A88";
	public static String LISAPUUTA_TUKIVEDINTA_VARTEN = "AC623651CD34F4F0C22588E100350150";
	
	public enum YLASARAKE{
		OVEN_TIEDOT("Oven tiedot"),
		OVEN_TIEDOT2("Oven tiedot"),
		RUNGON_PYSTYPUUT("Pystypuut"),
		RUNGON_VAAKAPUUT("Vaakapuut"),
		RUNGON_JAKOPUUT("Rungon jakopuut"),
		PINTALEVYT("Pintalevyt + alulevyt"),
		PINTALEVYT2("Pintalevyt"),
		KYNNYSTIEDOT("Kynnys"),
		GYPROC_LEVYT("Gyproc- levyt (6.5mm)"),
		X(""),
		MUUT("Muut");
		
		private final String text;
		
		private YLASARAKE(final String text){
			this.text = text;
		}

	    @Override
	    public String toString() {
	        return text;
	    }
	}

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
		OVIKATISYYS("XX"),
		PINTAKASITTELY_ULKO("Pintakäsittely (ulko)"),
		PINTAKASITTELY_SISA("Pintakäsittely (sisä)"),
		VIIVAKOODI("Viivakoodi"),
		OVIREUNA("Oven reuna"),
		LASIKOKO("Lasin koko"),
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

	public static List<YLASARAKE> otsikkosarakkeet_levyt_uusi(){
		List<YLASARAKE> otsikkosarakkeet_levyt = 
			Arrays.asList(
			YLASARAKE.OVEN_TIEDOT2,
			YLASARAKE.MUUT,
			YLASARAKE.PINTALEVYT2
		);
		return otsikkosarakkeet_levyt;
	}
	
	public static List<YLASARAKE> otsikkosarakkeet_runkopuut_ulko_ja_sisaovi(){
		List<YLASARAKE> otsikkosarakkeet_runkopuut = 
			Arrays.asList(
			YLASARAKE.OVEN_TIEDOT,
			YLASARAKE.RUNGON_VAAKAPUUT,
			YLASARAKE.RUNGON_PYSTYPUUT
		);
		return otsikkosarakkeet_runkopuut;
	}

	public static List<SARAKE> levysarakkeet_uusi(){
		List<SARAKE> levysarakkeet = 
			Arrays.asList(
			SARAKE.TILAUSNUMERO,
			SARAKE.RIVI,
			SARAKE.KPL,
			SARAKE.ERISTE,
			SARAKE.ERISTEEN_KORKEUS,
			SARAKE.LISALEVY_3MM,
			SARAKE.PINTA,
			SARAKE.PINTALEVYN_VAHVUUS,
			SARAKE.PINTALEVYN_LEVEYS,
			SARAKE.PINTALEVYN_KORKEUS,
			SARAKE.LEVYKPL,
			/*SARAKE.OVIKATISYYS,*/
			SARAKE.LASIKOKO,
			SARAKE.VIIVAKOODI,
			SARAKE.HUOM,
			SARAKE.OVIREUNA
			
			
			
		);
		return levysarakkeet;
	}
	
	public static List<SARAKE> puusarakkeet_ulko_ja_sisaovi(){
		List<SARAKE> puusarakkeet = 
			Arrays.asList(
			SARAKE.TILAUSNUMERO,
			SARAKE.RIVI,
			SARAKE.KPL,
			SARAKE.RAKENNE,
			SARAKE.RUNKOPUUN_PAKSUUS,
			SARAKE.RUNKOPUIDEN_PITUUS_VAAKAPUU,
			SARAKE.RUNKOPUIDEN_MAARA_VAAKAPUU,
			SARAKE.RUNKOPUIDEN_PITUUS_PYSTYPUU,
			SARAKE.RUNKOPUIDEN_MAARA_PYSTYPUU,
			SARAKE.OVIKATISYYS,
			SARAKE.HUOM,
			SARAKE.VIIVAKOODI,
			SARAKE.OVIREUNA
		);
		return puusarakkeet;
	}

	public static void tulosta_ulko_ja_sisaoville(List<Ovi2> tilatut_ovet){

		try {
//			System.out.println("tulosta_ulko_ja_sisaoville");
//			Collections.sort(tilatut_ovet, Apufunktiot.Comparators.OVILAJITTELU_PINTALEVYN_VAHVUUDEN_PERUSTEELLA);
			
			String workbookName = "Levyluettelo_" + Liite_kokoonpanoluettelo_PDF.hae_tilaussarja_tiivis(tilatut_ovet);
			Workbook wb = new XSSFWorkbook();
			Sheet sheet1 = wb.createSheet("Levyt");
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
			
			//ESITIEDOT
			sheet1.createFreezePane(0,7);
			Row row = sheet1.createRow(0);
			row = sheet1.createRow(++rowCount);

	        dataCell = row.createCell(0);
	        dataCell.setCellValue("Tilaussarja: " + Liite_kokoonpanoluettelo_PDF.hae_tilaussarja(tilatut_ovet));
			row = sheet1.createRow(++rowCount);
			
	        dataCell = row.createCell(0);
	        dataCell.setCellValue("Toimitusviikko: " + tilatut_ovet.get(0).getDokumentin_kentat().get("toimitusviikko").getStringValue());
			row = sheet1.createRow(++rowCount);

	        dataCell = row.createCell(0);
	        dataCell.setCellValue("Tuotantoviikko: " + tilatut_ovet.get(0).hae_tuotantoviikko2());
			row = sheet1.createRow(++rowCount);
			row = sheet1.createRow(++rowCount);
			
			//LEVYTIEDOT
			luo_otsikkorivi_uusi(otsikkosarakkeet_levyt_uusi(), sheet1, rowCount, bold_text2, row);
			row = sheet1.createRow(++rowCount);
			double ovia_yhteensa = 0;
			double levyja_yhteensa = 0;
			for(int j = 0 ; j < levysarakkeet_uusi().size() ; j++){
		        dataCell = row.createCell(j);
		        dataCell.setCellValue(levysarakkeet_uusi().get(j).toString());
		        dataCell.setCellStyle(cs);
			}
			for(Ovi2 ovi: tilatut_ovet){
				double lkm = ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
				double levylkm = lkm*2;
				if(OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())){
					levylkm = lkm;
				}
				if(
						PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto()) 
						|| 
						PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())
				){
//					levyja_yhteensa = levyja_yhteensa + levylkm;
					ovia_yhteensa = ovia_yhteensa + lkm;
				}
				levyja_yhteensa = levyja_yhteensa + levylkm;
				ovia_yhteensa = ovia_yhteensa + lkm;
				
				rowCount = tayta_yhteiset_sarakkeet(cs, sheet1, row, rowCount, levysarakkeet_uusi(), Arrays.asList(ovi), PARIOVITIETO.EI_PARIOVI, bold_text);
				
				if(ovi.getPariovitieto().equals(ENUMS.PARIOVITIETO.TASAJAKOINEN_PARIOVI)){
					levyja_yhteensa = levyja_yhteensa + levylkm;
					rowCount = tayta_yhteiset_sarakkeet(cs, sheet1, row, rowCount, levysarakkeet_uusi(), Arrays.asList(ovi), PARIOVITIETO.TASAJAKOINEN_PARIOVI, bold_text);
				}
				
				if(ovi.getPariovitieto().equals(ENUMS.PARIOVITIETO.LEVIKE)){
					levyja_yhteensa = levyja_yhteensa + levylkm;
					rowCount = tayta_yhteiset_sarakkeet(cs, sheet1, row, rowCount, levysarakkeet_uusi(), Arrays.asList(ovi), PARIOVITIETO.LEVIKE, bold_text);
				}
	        }
			row = sheet1.createRow(++rowCount);
			for(int j = 0 ; j < levysarakkeet_uusi().size() ; j++){
				SARAKE sarake = levysarakkeet_uusi().get(j);
				if(sarake.equals(SARAKE.KPL)){
			        dataCell = row.createCell(j);
			        dataCell.setCellStyle(cs);
					dataCell.setCellValue(ovia_yhteensa);
				}
				if(sarake.equals(SARAKE.LEVYKPL)){
			        dataCell = row.createCell(j);
			        dataCell.setCellStyle(cs);
					dataCell.setCellValue(levyja_yhteensa);
				}
			}
//			for(int j = 0 ; j < levysarakkeet_uusi().size() ; j++){
//				sheet1.autoSizeColumn(j);
//			}
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet1);

			sheet1.setFitToPage(true);
			PrintSetup ps = sheet1.getPrintSetup();
			ps.setFitWidth( (short) 1);
			ps.setFitHeight( (short) 0);
			ps.setLandscape(true);

			row = sheet1.createRow(++rowCount);
			row = sheet1.createRow(++rowCount);

			//RUNKOPUUT
			Sheet sheet2 = wb.createSheet("Runkopuut");
			rowCount = 0;
			row = sheet2.createRow(++rowCount);


	        dataCell = row.createCell(0);
	        dataCell.setCellValue("Tilaussarja: " + Liite_kokoonpanoluettelo_PDF.hae_tilaussarja(tilatut_ovet));
			row = sheet2.createRow(++rowCount);
			
	        dataCell = row.createCell(0);
	        dataCell.setCellValue("Toimitusviikko: " + tilatut_ovet.get(0).getDokumentin_kentat().get("toimitusviikko").getStringValue());
			row = sheet2.createRow(++rowCount);

	        dataCell = row.createCell(0);
	        dataCell.setCellValue("Tuotantoviikko: " + tilatut_ovet.get(0).hae_tuotantoviikko2());
			row = sheet2.createRow(++rowCount);
			row = sheet2.createRow(++rowCount);
			
			luo_otsikkorivi_uusi(otsikkosarakkeet_runkopuut_ulko_ja_sisaovi(), sheet2, rowCount, bold_text2, row);
			sheet2.createFreezePane(0,7);
			sheet2.getPrintSetup().setLandscape(true);
			
			row = sheet2.createRow(++rowCount);

			for(int j = 0 ; j < puusarakkeet_ulko_ja_sisaovi().size() ; j++){
		        dataCell = row.createCell(j);
		        dataCell.setCellValue(puusarakkeet_ulko_ja_sisaovi().get(j).toString());
		        dataCell.setCellStyle(cs);
			}
			for(Ovi2 ovi: tilatut_ovet){
				//kaikille muille tuotteille paitsi sähköpielelle tulostetaan runkopuut
				if(!Oviluonti.on_sahkopieli(ovi)){

				
					rowCount = tayta_yhteiset_sarakkeet(cs, sheet2, row, rowCount, puusarakkeet_ulko_ja_sisaovi(), Arrays.asList(ovi), PARIOVITIETO.EI_PARIOVI, bold_text);
					
					if(ovi.getPariovitieto().equals(ENUMS.PARIOVITIETO.TASAJAKOINEN_PARIOVI)){
						rowCount = tayta_yhteiset_sarakkeet(cs, sheet2, row, rowCount, puusarakkeet_ulko_ja_sisaovi(), Arrays.asList(ovi), PARIOVITIETO.TASAJAKOINEN_PARIOVI, bold_text);
					}
					
					if(ovi.getPariovitieto().equals(ENUMS.PARIOVITIETO.LEVIKE)){
						rowCount = tayta_yhteiset_sarakkeet(cs, sheet2, row, rowCount, puusarakkeet_ulko_ja_sisaovi(), Arrays.asList(ovi), PARIOVITIETO.LEVIKE, bold_text);
					}
				}
	        }
			row = sheet2.createRow(++rowCount);
			for(int j = 0 ; j < puusarakkeet_ulko_ja_sisaovi().size() ; j++){
				SARAKE sarake = puusarakkeet_ulko_ja_sisaovi().get(j);
				if(sarake.equals(SARAKE.KPL)){
			        dataCell = row.createCell(j);
			        dataCell.setCellStyle(cs);
					dataCell.setCellValue(ovia_yhteensa);
				}
				if(sarake.equals(SARAKE.RUNKOPUIDEN_MAARA_VAAKAPUU)){
			        dataCell = row.createCell(j);
			        dataCell.setCellStyle(cs);
					dataCell.setCellValue(ovia_yhteensa*2);
				}
				if(sarake.equals(SARAKE.RUNKOPUIDEN_MAARA_PYSTYPUU)){
			        dataCell = row.createCell(j);
			        dataCell.setCellStyle(cs);
					dataCell.setCellValue(ovia_yhteensa*2);
				}
			}
//			for(int j = 0 ; j < puusarakkeet_ulko_ja_sisaovi().size() ; j++){
//				sheet2.autoSizeColumn(j);
//			}
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet2);

			sheet2.setFitToPage(true);
			PrintSetup ps2 = sheet2.getPrintSetup();
			ps2.setFitWidth( (short) 1);
			ps2.setFitHeight( (short) 0);
			ps2.setLandscape(true);

			String fileName = workbookName+".xlsx";
			FacesContext fc = FacesContext.getCurrentInstance();
			HttpServletResponse pageResponse = (HttpServletResponse) fc.getExternalContext().getResponse();
			ServletOutputStream pageOutput = pageResponse.getOutputStream();
			pageResponse.setContentType("application/x-ms-excel");
			pageResponse.setHeader("Cache-Control", "no-cache");
			pageResponse.setHeader("Content-Disposition","inline; filename=" + fileName);
			wb.write(pageOutput);
			pageOutput.flush();
			pageOutput.close();
			fc.responseComplete();
		} catch (Exception e) {
			e.printStackTrace();
		} 
	}
	
	public static boolean on_viilupintainen_ovi(Ovi2 ovi){
		HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi);
		if(
				//viilupintaisille oville maininta ylimääräisestä HDF levystä
				RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())
				||
				RAKENNE.KERROSTASO_OVI_40.equals(ovi.getRakenne())
				||
				RAKENNE.KERROSTASO_OVI_77.equals(ovi.getRakenne())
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
	
	public static boolean on_laminaattipintainen_ovi(Ovi2 ovi) {
	    HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi);
	    String ulkovari = varit.get("ulkovari");
	    if (ulkovari != null) {
	        if (ulkovari.toLowerCase().contains("laminaatti")) {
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
	
	public static int tayta_yhteiset_sarakkeet(CellStyle cs, Sheet sheet, Row row, Integer rowCount, List<SARAKE> sarakkeet, List<Ovi2> ovet, PARIOVITIETO pariovitieto, CellStyle bold_text){

		for(Ovi2 ovi: ovet){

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
						||
						DF3000ap.equals(valintaid)
						||
						DF3000ap_2.equals(valintaid)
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

				if(
						//sähkölukon työstö
						Liite_levyluettelo_EXCEL.LISAPUUTA_TUKIVEDINTA_VARTEN.equals(valintaid)
				){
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
			int levylkm = lkm*2;
			if(OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())){
				levylkm = lkm;
			}
			//rivinumerolista
			Integer rivinumero = (int) ovi.getDokumentin_kentat().get("nro").getDoubleValue();
			row = sheet.createRow(++rowCount);
			boolean on_clt_ovi = false;
			if(RAKENNE.CLT_KERROSPUUOVI.equals(ovi.getRakenne())){
				on_clt_ovi = true;
			}
//			System.out.println("ovimalli: " + ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue().toLowerCase());
			for(int j = 0 ; j < sarakkeet.size() ; j++){
				SARAKE sarake = sarakkeet.get(j);
		        Cell dataCell = row.createCell(j);
		        dataCell.setCellStyle(cs);
				if(sarake.equals(SARAKE.LISALEVY_3MM) && !on_clt_ovi){
					String lisalevy = "Ei";
					if(on_viilupintainen_ovi(ovi) && RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())){
						lisalevy = "Ei";
					}
					if(on_viilupintainen_ovi(ovi) && RAKENNE.KERROSTASO_OVI_40.equals(ovi.getRakenne())){
						lisalevy = "Ei";
					}
				/*	if(on_viilupintainen_ovi(ovi) && RAKENNE.KERROSTASO_OVI_77.equals(ovi.getRakenne())){
						lisalevy = "Kyllä";
					}*/
					if(RAKENNE.ETURAKENNE_PALO_OVI.equals(ovi.getRakenne())){
						lisalevy = "Ei";
					}
					dataCell.setCellValue(lisalevy);
					
				}
				if(sarake.equals(SARAKE.RUNKOPUUN_PAKSUUS) && !on_clt_ovi){
					dataCell.setCellValue(Formatointi.format1(runkopuun_paksuus));
				}
				
				
				if(sarake.equals(SARAKE.VIIVAKOODI)){
					
					dataCell.setCellValue((ovi.getDokumentin_kentat().get("viivakoodi").getStringValue()));
					
					
					

				}
				
				if(sarake.equals(SARAKE.OVIREUNA)){
					
					
					String ovireuna = ovi.getDokumenttiin_kuulumattomat_kentat().get("ovireuna").getStringValue();
					dataCell.setCellValue(ovireuna);
					
					

				}
				
				if(sarake.equals(SARAKE.LASIKOKO)){
					
					
					if(TAYSLASINEN.KYLLA.equals(ovi.getTayslasinen())&&(RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())|| RAKENNE.KERROSTASO_OVI_40.equals(ovi.getRakenne())|| "Väliovet".equals(ovi.getDokumentin_kentat().get("ovityyppi").getStringValue()))){
						dataCell.setCellValue("Täysilasinen");
					}
				/*	if(TAYSLASINEN.KYLLA.equals(ovi.getTayslasinen())&& RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())){
						dataCell.setCellValue("Täysilasinen");
					}*/
					
					

				}
				
				
				
				
				//Kätisyyden lyhenteet runkopuut välilehdelle
				if(sarake.equals(SARAKE.OVIKATISYYS)&& "Vasen".equals(ovi.getDokumentin_kentat().get("ovikatisyys").getStringValue())&& !"".equals(ovi.getDokumentin_kentat().get("lasiaukkokorkeus").getStringValue())&& (sahkolukon_tyosto)){
					
					dataCell.setCellValue("VL");
				}
				if(sarake.equals(SARAKE.OVIKATISYYS)&& "Oikea".equals(ovi.getDokumentin_kentat().get("ovikatisyys").getStringValue())&& !"".equals(ovi.getDokumentin_kentat().get("lasiaukkokorkeus").getStringValue())&& (sahkolukon_tyosto)){
					
					dataCell.setCellValue("OL");
				}
				if(sarake.equals(SARAKE.OVIKATISYYS)&& "Vasen".equals(ovi.getDokumentin_kentat().get("ovikatisyys").getStringValue())&& "".equals(ovi.getDokumentin_kentat().get("lasiaukkokorkeus").getStringValue())&& (sahkolukon_tyosto)){
					
					dataCell.setCellValue("V");
				}
				if(sarake.equals(SARAKE.OVIKATISYYS)&& "Oikea".equals(ovi.getDokumentin_kentat().get("ovikatisyys").getStringValue())&& "".equals(ovi.getDokumentin_kentat().get("lasiaukkokorkeus").getStringValue())&& (sahkolukon_tyosto)){
					
					dataCell.setCellValue("O");
				}
				
				/*if(sarake.equals(SARAKE.OVIKATISYYS)&& TAYSLASINEN.KYLLA.equals(ovi.getTayslasinen())&& RAKENNE.KERROSTASO_OVI_40.equals(ovi.getRakenne())){
					dataCell.setCellValue("Täysilasinen");
				}
				if(sarake.equals(SARAKE.OVIKATISYYS)&& TAYSLASINEN.KYLLA.equals(ovi.getTayslasinen())&& RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())){
					dataCell.setCellValue("Täysilasinen");
				}*/
				
				
				
				
				/*if(sarake.equals(SARAKE.OVIKATISYYS)&& RAKENNE.KERROSTASO_OVI_40.equals(ovi.getRakenne())){
					
					dataCell.setCellValue((ovi.getDokumentin_kentat().get("ovikatisyys").getStringValue()));
				}*/
				
				
				if(sarake.equals(SARAKE.ERISTE)){
					dataCell.setCellValue((ovi.getDokumentin_kentat().get("eriste").getStringValue()));
				}
				if(sarake.equals(SARAKE.TILAUSNUMERO)){
					dataCell.setCellValue(tilausnumero);
				}
				if(sarake.equals(SARAKE.KPL)){
					dataCell.setCellValue(lkm);
				}
				if(sarake.equals(SARAKE.LEVYKPL)){
					dataCell.setCellValue(levylkm);
				}
				if(sarake.equals(SARAKE.X)){
					dataCell.setCellValue("X");
					dataCell.setCellStyle(bold_text);
				}
				if(sarake.equals(SARAKE.SORMIJATKAMATON)){
					dataCell.setCellValue(sormijatkamaton);
				}
				if(sarake.equals(SARAKE.KYNNYKSEN_PITUUS)){
					dataCell.setCellValue("kynnyksen pituus");
				}
				if(sarake.equals(SARAKE.PINTA) && !on_clt_ovi){
					dataCell.setCellValue(Apufunktiot.pintavari(ovi));
				}
				if(sarake.equals(SARAKE.PINTAKASITTELY_ULKO)){
					dataCell.setCellValue(varit.get("ulkovari"));
				}
				if(sarake.equals(SARAKE.PINTAKASITTELY_SISA)){
					dataCell.setCellValue(varit.get("sisavari"));
				}
				if(sarake.equals(SARAKE.RUNKOPUIDEN_MAARA_VAAKAPUU) && !on_clt_ovi){
					dataCell.setCellValue(Integer.toString(2*lkm));
				}
				if(sarake.equals(SARAKE.RUNKOPUIDEN_MAARA_JAKOPUU) && !on_clt_ovi){
					dataCell.setCellValue(Integer.toString(lkm));
				}
				if(sarake.equals(SARAKE.RAKENNE)){
					dataCell.setCellValue(hae_rakennelyhenne(ovi.getRakenne()));
				}
				if(sarake.equals(SARAKE.RUNKOPUIDEN_PITUUS_PYSTYPUU) && !on_clt_ovi){
					dataCell.setCellValue(Formatointi.format1(runkopuun_pituus_pystypuu));
					dataCell.setCellStyle(bold_text);
				}
				if(sarake.equals(SARAKE.RUNKOPUIDEN_PAKSUUSTIEDOT_PYSTYPUU) && !on_clt_ovi){
					dataCell.setCellValue(pystypuuvahvuus);
				}
				if(sarake.equals(SARAKE.RUNKOPUIDEN_PAKSUUSTIEDOT_VAAKAPUU) && !on_clt_ovi){
					dataCell.setCellValue(vaakapuuvahvuus);
				}
//				if(sarake.equals(SARAKE.ERISTELEVYN_KORKEUS)){
//					dataCell.setCellValue(Formatointi.format1(ovi.getDokumentin_kentat().get("ovilehden_korkeus").getDoubleValue() - 2 * ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu").getDoubleValue()));
//				}
				if(sarake.equals(SARAKE.PINTALEVYN_VAHVUUS) && !on_clt_ovi){
					dataCell.setCellValue(ovi.getDokumentin_kentat().get("pintalevyn_vahvuus").getDoubleValue());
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
					dataCell.setCellValue(pintalevyn_korkeus);
				}
				if(PARIOVITIETO.EI_PARIOVI.equals(pariovitieto)){
					if(sarake.equals(SARAKE.RUNKOPUIDEN_MAARA_PYSTYPUU) && !on_clt_ovi){
						dataCell.setCellValue(Integer.toString(2*lkm));
					}
					if(sarake.equals(SARAKE.HUOM) && !on_clt_ovi){
						dataCell.setCellValue(huom_kayntiovi);
					}
					if(sarake.equals(SARAKE.ERISTEEN_KORKEUS) && !on_clt_ovi){
						double mitta = eristeen_korkeus;
						if(ylaosaan_lisapuuta){
							
							if(RAKENNE.VALIOVI_DB.equals(ovi.getRakenne())){
								mitta = runkopuun_pituus_pystypuu - 156;
								//System.out.println("VälioviDB" + mitta);
							}
							
							
							else if(RAKENNE.VALIOVI.equals(ovi.getRakenne())){
								mitta = runkopuun_pituus_pystypuu - 156;
								//System.out.println("Väliovi" + mitta);
							}
							
							
							else{
								mitta = runkopuun_pituus_pystypuu - 180;
								//System.out.println("Muut" + mitta);
							}
				
						}
						/*if(sahkolukon_tyosto){
							if(RAKENNE.VALIOVI.equals(ovi.getRakenne())){
								mitta = runkopuun_pituus_pystypuu - 210;
							}
							else{
								mitta = runkopuun_pituus_pystypuu - 240;
							}
						}*/
						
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
						if(RAKENNE.VALIOVI.equals(ovi.getRakenne())){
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
						String ëristeen_koko_kayntiovi = Formatointi.format4(eristeen_leveys) + "x" + Formatointi.format4(mitta);
						if(Oviluonti.on_sahkopieli(ovi)){
							ëristeen_koko_kayntiovi = Liite_levyluettelo_EXCEL.eristeen_koko_sahkopieli(ovi); 
						}
						dataCell.setCellValue(ëristeen_koko_kayntiovi);
					}
					if(sarake.equals(SARAKE.RUNKOPUIDEN_PITUUS_VAAKAPUU) && !on_clt_ovi){
						dataCell.setCellValue(Formatointi.format1(ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu").getDoubleValue()));
						dataCell.setCellStyle(bold_text);
					}
					if(sarake.equals(SARAKE.RUNKOPUIDEN_PITUUS_JAKOPUU) && !on_clt_ovi){
						dataCell.setCellValue(Formatointi.format1(ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu").getDoubleValue()));
					}
					if(sarake.equals(SARAKE.PINTALEVYN_LEVEYS)){
						if(
								RAKENNE.POA_SA.equals(ovi.getRakenne())
								||
								RAKENNE.POA_UA.equals(ovi.getRakenne())
						){
							pintalevyn_leveys = runkopuun_pituus_vaakapuu-5;
						}
						dataCell.setCellValue(pintalevyn_leveys);
					}
					if(sarake.equals(SARAKE.RIVI)){
						dataCell.setCellValue(rivinumero);
					}
				}
				else{
					if(sarake.equals(SARAKE.RUNKOPUIDEN_MAARA_PYSTYPUU) && !on_clt_ovi){
						int kpl = 2*lkm;
						if(df3000){
							kpl = 3*lkm;
						}
						dataCell.setCellValue(Integer.toString(kpl));
					}
					if(sarake.equals(SARAKE.HUOM) && !on_clt_ovi){
//						dataCell.setCellValue(huom_kayntiovi);
						dataCell.setCellValue(huom_levikeovi);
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
						dataCell.setCellValue(Formatointi.format4(eristeen_leveys) + "x" + Formatointi.format4(eristeen_korkeus));
					}
					if(sarake.equals(SARAKE.RUNKOPUIDEN_PITUUS_VAAKAPUU) && !on_clt_ovi){
						log("runkopuun_pituus_vaakapuu_levikeovi2: " + ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu_levikeovi").getDoubleValue());
						double mitta = ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu_levikeovi").getDoubleValue();
						if(df3000){
							mitta -= runkopuun_leveys_pystypuu;
						}
						dataCell.setCellValue(Formatointi.format1(mitta));
						dataCell.setCellStyle(bold_text);
					}
					if(sarake.equals(SARAKE.RUNKOPUIDEN_PITUUS_JAKOPUU) && !on_clt_ovi){
						double mitta = ovi.getDokumentin_kentat().get("runkopuun_pituus_jakopuu_levikeovi").getDoubleValue();
						if(df3000){
							mitta -= runkopuun_leveys_pystypuu;
						}
						dataCell.setCellValue(Formatointi.format1(mitta));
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
						dataCell.setCellValue(pintalevyn_leveys_levikeovi);
					}
					if(sarake.equals(SARAKE.RIVI)){
						dataCell.setCellValue(rivinumero +  "(L)");
					}
				}
			}
		}
		return rowCount;
	}
	
	public static double eristeen_korkeus_poa(Ovi2 ovi) {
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
	
	public static void luo_otsikkorivi_vanha(List<YLASARAKE> otsikkosarakkeet, Sheet sheet, int rowCount, CellStyle bold_text, Row row){

		int ylasarakeindeksi = 0;
		for(int j = 0 ; j < otsikkosarakkeet.size() ; j++){
			YLASARAKE ylasarake = otsikkosarakkeet.get(j);
			int alueen_alku = ylasarakeindeksi;

	        boolean tulosta_teksti = false;
			if(YLASARAKE.OVEN_TIEDOT2.equals(ylasarake)){
				tulosta_teksti = true;
				int laajuus = 2;
				sheet.addMergedRegion(new CellRangeAddress(rowCount, rowCount, ylasarakeindeksi, ylasarakeindeksi+laajuus));
				ylasarakeindeksi = ylasarakeindeksi + laajuus;
			}
			if(YLASARAKE.OVEN_TIEDOT.equals(ylasarake)){
				tulosta_teksti = true;
				int laajuus = 4;
				sheet.addMergedRegion(new CellRangeAddress(rowCount, rowCount, ylasarakeindeksi, ylasarakeindeksi+laajuus));
				ylasarakeindeksi = ylasarakeindeksi + laajuus;
			}
			if(YLASARAKE.RUNGON_PYSTYPUUT.equals(ylasarake)){
				tulosta_teksti = true;
				int laajuus = 1;
				sheet.addMergedRegion(new CellRangeAddress(rowCount, rowCount, ylasarakeindeksi, ylasarakeindeksi+laajuus));
				ylasarakeindeksi = ylasarakeindeksi + laajuus;
			}
			if(YLASARAKE.RUNGON_VAAKAPUUT.equals(ylasarake)){
				tulosta_teksti = true;
				int laajuus = 1;
				sheet.addMergedRegion(new CellRangeAddress(rowCount, rowCount, ylasarakeindeksi, ylasarakeindeksi+laajuus));
				ylasarakeindeksi = ylasarakeindeksi + laajuus;
			}
			if(YLASARAKE.RUNGON_JAKOPUUT.equals(ylasarake)){
				tulosta_teksti = true;
				int laajuus = 2;
				sheet.addMergedRegion(new CellRangeAddress(rowCount, rowCount, ylasarakeindeksi, ylasarakeindeksi+laajuus));
				ylasarakeindeksi = ylasarakeindeksi + laajuus;
			}
			if(YLASARAKE.KYNNYSTIEDOT.equals(ylasarake)){
				tulosta_teksti = true;
				int laajuus = 1;
				sheet.addMergedRegion(new CellRangeAddress(rowCount, rowCount, ylasarakeindeksi, ylasarakeindeksi+laajuus));
				ylasarakeindeksi = ylasarakeindeksi + laajuus;
			}
			if(
					YLASARAKE.PINTALEVYT.equals(ylasarake)
					||
					YLASARAKE.PINTALEVYT2.equals(ylasarake)
			){
				tulosta_teksti = true;
				int laajuus = 4;
				sheet.addMergedRegion(new CellRangeAddress(rowCount, rowCount, ylasarakeindeksi, ylasarakeindeksi+laajuus));
				ylasarakeindeksi = ylasarakeindeksi + laajuus;
			}
			if(YLASARAKE.GYPROC_LEVYT.equals(ylasarake)){
				tulosta_teksti = true;
				int laajuus = 1;
				sheet.addMergedRegion(new CellRangeAddress(rowCount, rowCount, ylasarakeindeksi, ylasarakeindeksi+laajuus));
				ylasarakeindeksi = ylasarakeindeksi + laajuus;
			}
			if(YLASARAKE.MUUT.equals(ylasarake)){
				tulosta_teksti = true;
			}
			
			if(tulosta_teksti){
		        Cell dataCell = row.createCell(alueen_alku);
		        dataCell.setCellValue(ylasarake.toString());
		        dataCell.setCellStyle(bold_text);
			}
	        ++ylasarakeindeksi;
		}
	}
	
	public static void luo_otsikkorivi_uusi(List<YLASARAKE> otsikkosarakkeet, Sheet sheet, int rowCount, CellStyle bold_text, Row row){

		int ylasarakeindeksi = 0;
		for(int j = 0 ; j < otsikkosarakkeet.size() ; j++){
			YLASARAKE ylasarake = otsikkosarakkeet.get(j);
			int alueen_alku = ylasarakeindeksi;

	        boolean tulosta_teksti = false;
			if(YLASARAKE.OVEN_TIEDOT2.equals(ylasarake)){
				tulosta_teksti = true;
				int laajuus = 2;
				sheet.addMergedRegion(new CellRangeAddress(rowCount, rowCount, ylasarakeindeksi, ylasarakeindeksi+laajuus));
				ylasarakeindeksi = ylasarakeindeksi + laajuus;
			}
			if(YLASARAKE.OVEN_TIEDOT.equals(ylasarake)){
				tulosta_teksti = true;
				int laajuus = 4;
				sheet.addMergedRegion(new CellRangeAddress(rowCount, rowCount, ylasarakeindeksi, ylasarakeindeksi+laajuus));
				ylasarakeindeksi = ylasarakeindeksi + laajuus;
			}
			if(YLASARAKE.RUNGON_PYSTYPUUT.equals(ylasarake)){
				tulosta_teksti = true;
				int laajuus = 1;
				sheet.addMergedRegion(new CellRangeAddress(rowCount, rowCount, ylasarakeindeksi, ylasarakeindeksi+laajuus));
				ylasarakeindeksi = ylasarakeindeksi + laajuus;
			}
			if(YLASARAKE.RUNGON_VAAKAPUUT.equals(ylasarake)){
				tulosta_teksti = true;
				int laajuus = 1;
				sheet.addMergedRegion(new CellRangeAddress(rowCount, rowCount, ylasarakeindeksi, ylasarakeindeksi+laajuus));
				ylasarakeindeksi = ylasarakeindeksi + laajuus;
			}
			if(YLASARAKE.RUNGON_JAKOPUUT.equals(ylasarake)){
				tulosta_teksti = true;
				int laajuus = 2;
				sheet.addMergedRegion(new CellRangeAddress(rowCount, rowCount, ylasarakeindeksi, ylasarakeindeksi+laajuus));
				ylasarakeindeksi = ylasarakeindeksi + laajuus;
			}
			if(YLASARAKE.KYNNYSTIEDOT.equals(ylasarake)){
				tulosta_teksti = true;
				int laajuus = 1;
				sheet.addMergedRegion(new CellRangeAddress(rowCount, rowCount, ylasarakeindeksi, ylasarakeindeksi+laajuus));
				ylasarakeindeksi = ylasarakeindeksi + laajuus;
			}
			if(
					YLASARAKE.PINTALEVYT.equals(ylasarake)
					||
					YLASARAKE.PINTALEVYT2.equals(ylasarake)
			){
				tulosta_teksti = true;
				int laajuus = 4;
				sheet.addMergedRegion(new CellRangeAddress(rowCount, rowCount, ylasarakeindeksi, ylasarakeindeksi+laajuus));
				ylasarakeindeksi = ylasarakeindeksi + laajuus;
			}
			if(YLASARAKE.GYPROC_LEVYT.equals(ylasarake)){
				tulosta_teksti = true;
				int laajuus = 1;
				sheet.addMergedRegion(new CellRangeAddress(rowCount, rowCount, ylasarakeindeksi, ylasarakeindeksi+laajuus));
				ylasarakeindeksi = ylasarakeindeksi + laajuus;
			}
			if(YLASARAKE.MUUT.equals(ylasarake)){
				tulosta_teksti = true;
				int laajuus = 2;
				sheet.addMergedRegion(new CellRangeAddress(rowCount, rowCount, ylasarakeindeksi, ylasarakeindeksi+laajuus));
				ylasarakeindeksi = ylasarakeindeksi + laajuus;
			}
			
			if(tulosta_teksti){
		        Cell dataCell = row.createCell(alueen_alku);
		        dataCell.setCellValue(ylasarake.toString());
		        dataCell.setCellStyle(bold_text);
			}
	        ++ylasarakeindeksi;
		}
	}
	
	public static void log(String text){
		System.out.println(Liite_levyluettelo_EXCEL.class.getName() + ": " + text);
	}
	
	
}
