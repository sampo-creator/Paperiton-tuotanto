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
import fi.edux.Liite_karmitilaus_poa_excel.SARAKKEET_EDUX;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;

import testipackage.Ovi2;
import testipackage.Oviluonti;
import testipackage.ENUMS.KATISYYS;
import testipackage.ENUMS.OVILUOKKA;
import testipackage.ENUMS.PARIOVITIETO;
import testipackage.ENUMS.RAKENNE;

public class Liite_karmitilaus_EXCEL {
	
	public static String NOSTOSARANA_110KS_VALINTAID = "E4B40B8AEDEC175EC225847F002473AA";
	public static String KOSTEUSSULKU_VALINTAID = "D7225C79FC0E93AEC2257FA400317F56";
	public static String EI_KIINNITYSREIKAPORAUKSIA_KARMIIN = "95273814822F4D8AC22585440043BEB2";
	public static String TURVALUKON_TYOSTOT = "B5D5F12E1539FCE8C2257F68002AADBF";
	public static String TURVALUKKORUNKO_4181_TYOSTOINEEN = "6B20982CA7C8A278C2257F68002BAAE7";
	/**
	 * Tunnistaa, onko ovella DF3000-pikasalpa. K\u00e4ytet\u00e4\u00e4n samoja
	 * lis\u00e4varusteiden valintaid-vakioita kuin levyluettelossa
	 * (Liite_levyluettelo_EXCEL.DF3000, DF3000_2, DF3000ap, DF3000ap_2).
	 */
	public static boolean on_df3000_pikasalpa(Ovi2 ovi){
		List<Tietokantaolio> lisavarusteet = ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE);
		if(lisavarusteet == null){
			return false;
		}
		for(Tietokantaolio lisavaruste: lisavarusteet){
			String valintaid = tyhjaksi(lisavaruste.getDokumentin_kentat().get("valintaid").getStringValue());
			if(
					Liite_levyluettelo_EXCEL.DF3000.equals(valintaid)
					||
					Liite_levyluettelo_EXCEL.DF3000_2.equals(valintaid)
					||
					Liite_levyluettelo_EXCEL.DF3000ap.equals(valintaid)
					||
					Liite_levyluettelo_EXCEL.DF3000ap_2.equals(valintaid)
			){
				return true;
			}
		}
		return false;
	}

	/**
	 * Pariovet, joiden karmiriville tulostetaan levikkeen leveys DF3000-pikasalvan vuoksi:
	 * VO-pariovi, VO-pariovi desibelirakenne, KER-pariovi, KER-40 pariovi.
	 */
	public static boolean on_df3000_levikepariovi(Ovi2 ovi){
		if(PARIOVITIETO.EI_PARIOVI.equals(ovi.getPariovitieto())){
			return false;
		}
		RAKENNE rakenne = ovi.getRakenne();
		boolean sallittu_rakenne =
			RAKENNE.VALIOVI.equals(rakenne)
			|| RAKENNE.VALIOVI_DB.equals(rakenne)
			|| RAKENNE.KERROSTASO_OVI.equals(rakenne)
			|| RAKENNE.KERROSTASO_OVI_40.equals(rakenne);
		if(!sallittu_rakenne){
			return false;
		}
		return on_df3000_pikasalpa(ovi);
	}

	/**
	 * Palauttaa MUUTA-kenttään liitettävän tekstin, esim. "DF3000 levike 400 mm",
	 * tai null jos ovelle ei tulosteta levikkeen leveyttä.
	 * Leveys on sama kuin ty\u00f6lapulla (kyntesyvyys v\u00e4hennetty), ei kent\u00e4n ovilehden_leveys_levikeovi raaka-arvo.
	 */
	public static String df3000_levikeleveys_teksti(Ovi2 ovi){
		if(!on_df3000_levikepariovi(ovi)){
			return null;
		}
		double levikeleveys = df3000_kentan_arvo(ovi, "ovilehden_leveys_levikeovi");
		if(levikeleveys <= 0){
			return "DF3000 levike: leveys puuttuu";
		}
		// Sama laskenta kuin kokoonpanoluettelossa (Liite_kokoonpanoluettelo_PDF.hae_potkupellin_leveys),
		// jotta karmitilauksen mitta on sama kuin ty\u00f6lapulla: kyntesyvyys v\u00e4hennet\u00e4\u00e4n levikkeen leveydest\u00e4.
		double kyntesyvyys = df3000_kentan_arvo(ovi, "kyntesyvyys");
		levikeleveys = levikeleveys - kyntesyvyys;
		if(PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())){
			if(OVILUOKKA.ULKO_OVI.equals(ovi.getOviluokka()) || OVILUOKKA.SISAOVI.equals(ovi.getOviluokka())){
				levikeleveys = levikeleveys + 1;
			}
		}
		levikeleveys = Math.ceil(levikeleveys);
		if(PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())){
			if(RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne()) || RAKENNE.KERROSTASO_OVI_40.equals(ovi.getRakenne())){
				levikeleveys += df3000_kentan_arvo(ovi, "rakennekohtainen_levikevahennys");
			}
		}
		return "DF3000 levike " + (int) Math.round(levikeleveys) + " mm";
	}
	
	/** Lukee dokumentin numerokent\u00e4n; palauttaa 0 jos kentt\u00e4\u00e4 ei ole. */
	private static double df3000_kentan_arvo(Ovi2 ovi, String kentta){
		if(ovi.getDokumentin_kentat().get(kentta) == null){
			return 0;
		}
		return ovi.getDokumentin_kentat().get(kentta).getDoubleValue();
	}

	public static void tulosta_eduxin_versio(Vector<Ovi2> ovet){

		try {

			List<Tietokantaolio> tilaussarjat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA, "TilaussarjatByTilaussarjaID", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			HashMap<String, Tietokantaolio> tilaussarjatByTilaussarjaid = TietokantaKasittelyHelper.muodosta_listasta_map(tilaussarjat);
			
			Vector<Ovi2> karmilliset_ovet = new Vector<Ovi2>();
			for(Ovi2 ovi: ovet){
				if(!"Karmi: EI KARMIA".equals(ovi.hae_karmitieto_kokoonpanolappu())){
					karmilliset_ovet.add(ovi);
				}
			}

			String toimitusviikko = "";
			if(ovet.size() > 0){
				toimitusviikko = Viikkotilaus.toimitusviikko(ovet.get(0).hae_tuotantoviikko2());
			}
			
			String workbookName = "Karmitilaus_EDUX_" + Liite_kokoonpanoluettelo_PDF.hae_tilaussarja_tiivis(ovet);
			String sheetName = "Karmitilaus_EDUX";
			//Create a new workbook object from the poi library
			Workbook wb = new XSSFWorkbook();

			 
			//Create helper class and styles for dates
			CellStyle dateStyle = wb.createCellStyle();
			DataFormat dataFormat = wb.createDataFormat();
			dateStyle.setDataFormat(dataFormat.getFormat("m/d/yy"));
			 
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


			List<SARAKKEET_EDUX> karmisarakkeet = Arrays.asList(
					SARAKKEET_EDUX.MERKKI,
					SARAKKEET_EDUX.TILAUSNUMERO,
					SARAKKEET_EDUX.RIVI,
					SARAKKEET_EDUX.KARMITYYPPI,
					SARAKKEET_EDUX.KPL,
					SARAKKEET_EDUX.KARMISYVYYS,
					SARAKKEET_EDUX.KARMILEVEYS,
					SARAKKEET_EDUX.KARMIKORKEUS,
					SARAKKEET_EDUX.VARI_SISA,
					SARAKKEET_EDUX.VARI_ULKO,
//					SARAKKEET_EDUX.VARI_LISATIETO,
					SARAKKEET_EDUX.KATISYYS,
					SARAKKEET_EDUX.PITKASULJIN,
					SARAKKEET_EDUX.VASTARAUTA,
					SARAKKEET_EDUX.SARANATYYPPI,
					SARAKKEET_EDUX.SARANAKPL,
					SARAKKEET_EDUX.MUUTA,
					SARAKKEET_EDUX.VIIVAKOODI
			);

			CellStyle sub_header = wb.createCellStyle();
			sub_header.setAlignment(HorizontalAlignment.CENTER);
			//LAJITELLAAN OVET
			Collections.sort(ovet, Viikkotilaus.<Ovi2>lajittelu(OVILAJITTELU));
			
			
			//Create additional sheets using same sytnax and different sheet name
			Sheet sheet1 = wb.createSheet("Karmit, tilattavat");
			sheet1.getPrintSetup().setLandscape(true);
			
			//ESITIEDOT
//			sheet1.createFreezePane(0,14);
			Row row = sheet1.createRow(0);
	        
			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Tilaussarja");
	        dataCell = row.createCell(1);
			dataCell.setCellValue(Liite_kokoonpanoluettelo_PDF.hae_tilaussarja(ovet));

			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Tilaaja");
	        dataCell = row.createCell(1);
	        dataCell.setCellValue("Edux-Ovet Oy");
			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(1);
	        dataCell.setCellValue("puh.  0443372299");

			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Toimitusosoite");
	        dataCell = row.createCell(1);
	        dataCell.setCellValue("Välikyläntie 541");
			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(1);
	        dataCell.setCellValue("85500 Nivala");
			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(1);
	        dataCell.setCellValue("puh. 0443372299");

			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Tilauspäivämäärä");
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
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Tuotantoviikko");
	        dataCell = row.createCell(1);
	        dataCell.setCellValue(Viikkotilaus.tuotantoviikko(ovet.get(0).hae_tuotantoviikko2()));
	        
			row = sheet1.createRow(++rowCount);
			row = sheet1.createRow(++rowCount);
			
			for(int j = 0 ; j < karmisarakkeet.size() ; j++){
		        dataCell = row.createCell(j);
		        dataCell.setCellValue(karmisarakkeet.get(j).toString());
		        dataCell.setCellStyle(sub_header);
			}
			

			Collections.sort(karmilliset_ovet, Viikkotilaus.<Ovi2>lajittelu(OVILAJITTELU));
			Liite_karmitilaus_EXCEL.tayta_sarakkeet_edux(cs,tilaussarjatByTilaussarjaid,karmisarakkeet, sub_header, rowCount, dataCell, row, sheet1, karmilliset_ovet);
	        	        
//			for(int j = 0 ; j < karmisarakkeet.size() ; j++){
//				sheet1.autoSizeColumn(j);
//			}

			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet1);
			
			//kynnykset

			List<SARAKKEET_EDUX> kynnyssarakkeet = Arrays.asList(
					SARAKKEET_EDUX.MERKKI,
					SARAKKEET_EDUX.TILAUSNUMERO,
					SARAKKEET_EDUX.RIVI,
					SARAKKEET_EDUX.KARMITYYPPI,
					SARAKKEET_EDUX.KPL,
					SARAKKEET_EDUX.KARMISYVYYS,
	//				SARAKKEET_EDUX.KARMILEVEYS,
					SARAKKEET_EDUX.KYNNYKSEN_TYYPPI,
					SARAKKEET_EDUX.KYNNYKSEN_PITUUS,
					SARAKKEET_EDUX.MUUTA,
					SARAKKEET_EDUX.VIIVAKOODI
			);
			
			rowCount = 0;
			Sheet sheet3 = wb.createSheet("Kynnykset");
			sheet3.getPrintSetup().setLandscape(true);
			row = sheet3.createRow(++rowCount);

			row = sheet3.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Tilaussarja");
	        dataCell = row.createCell(1);
			dataCell.setCellValue(Liite_kokoonpanoluettelo_PDF
					.hae_tilaussarja(ovet));

			row = sheet3.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellValue("Tuotantoviikko: " + Viikkotilaus.tuotantoviikko(ovet.get(0).hae_tuotantoviikko2()));
			row = sheet3.createRow(++rowCount);
			row = sheet3.createRow(++rowCount);
			
			for(int j = 0 ; j < kynnyssarakkeet.size() ; j++){
		        dataCell = row.createCell(j);
		        dataCell.setCellValue(kynnyssarakkeet.get(j).toString());
		        dataCell.setCellStyle(sub_header);
			}

			Vector<Ovi2> kynnykselliset_ovet = new Vector<Ovi2>();
			for(Ovi2 ovi: ovet){
				if(!"Kynnys: EI KYNNYSTÄ".equals(ovi.hae_kynnystieto_kokoonpanolappu())){
					if(!Oviluonti.on_sahkopieli(ovi)){
						kynnykselliset_ovet.add(ovi);
					}
				}
			}
			Liite_karmitilaus_EXCEL.tayta_sarakkeet_edux(cs,tilaussarjatByTilaussarjaid,kynnyssarakkeet, sub_header, rowCount, dataCell, row, sheet3, kynnykselliset_ovet);

//			for(int j = 0 ; j < kynnyssarakkeet.size() ; j++){
//				sheet3.autoSizeColumn(j);
//			}
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet3);

			sheet1.setFitToPage(true);
			PrintSetup ps = sheet1.getPrintSetup();
			ps.setFitWidth( (short) 1);
			ps.setFitHeight( (short) 0);

			sheet3.setFitToPage(true);
			PrintSetup ps2 = sheet3.getPrintSetup();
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

	public static void tulosta_lajiteltuna_omaan_tuotantoon_ja_muihin(Vector<Ovi2> ovet, String karmitilausid){

		try {

			List<Tietokantaolio> tilaussarjat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA, "TilaussarjatByTilaussarjaID", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			HashMap<String, Tietokantaolio> tilaussarjatByTilaussarjaid = TietokantaKasittelyHelper.muodosta_listasta_map(tilaussarjat);
			
			Vector<Ovi2> karmilliset_ovet = new Vector<Ovi2>();
			Vector<Ovi2> karmilliset_ovet_oma_tuotanto = new Vector<Ovi2>();
			Vector<Ovi2> karmilliset_ovet_tilattavat = new Vector<Ovi2>();
			for(Ovi2 ovi: ovet){
				if(!"Karmi: EI KARMIA".equals(ovi.hae_karmitieto_kokoonpanolappu())){
					karmilliset_ovet.add(ovi);
				}
			}
			
			
			//merkataan oman tuotannon ovet
			List<String> oman_tuotannon_ovet = new Vector<String>();
			HashMap<String, List<String>> ovetByKarmisyvyysKarmityyppi = new HashMap<String, List<String>>();
			for(int i = 0; i < karmilliset_ovet.size(); ++i){
				Ovi2 ovi = karmilliset_ovet.get(i);
				String karmisyvyys_s = ovi.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getStringValue();
				//PANEELIOVIEN KARMIT TILATAAN AINA MUUALTA
				if(OVILUOKKA.PANEELIOVI.equals(ovi.getOviluokka())){
					continue;
				}
				//PARVEKEOVIEN KARMIT TILATAAN AINA MUUALTA
				if(OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())){
					continue;
				}
				boolean tiivistekarmi_valiovi = false;
				if(RAKENNE.VALIOVI.equals(ovi.getRakenne()) && karmisyvyys_s.toLowerCase().contains("tiivistekarmi")){
					tiivistekarmi_valiovi = true;
				}
				//VAIN ERIKOISMITTAISET KARMIT TUOTETAAN ITSE, POIKKEUKSENA VÄLIOVELLA TIIVISTEKARMI
				if(!karmisyvyys_s.toLowerCase().contains("erikoismittainen") && !tiivistekarmi_valiovi){
					continue;
				}
				String karmin_tyyppi = ovi.getDokumentin_kentat().get("karmin_tyyppi").getStringValue();
				double karmisyvyys = ovi.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getDoubleValue();
				String karmisyvyys_string = Formatointi.format4(karmisyvyys);
				String karmisyvyys_karmityyppi = karmisyvyys_string + karmin_tyyppi;
				if(ovetByKarmisyvyysKarmityyppi.get(karmisyvyys_karmityyppi) == null){
					ovetByKarmisyvyysKarmityyppi.put(karmisyvyys_karmityyppi, new Vector<String>());
				}
				for(int j = 0; j < ovi.getDokumentin_kentat().get("kpl").getDoubleValue(); ++j){
					ovetByKarmisyvyysKarmityyppi.get(karmisyvyys_karmityyppi).add(ovi.getFormID());
				}
			}
			for(String key: ovetByKarmisyvyysKarmityyppi.keySet()){
				List<String> ovilista = ovetByKarmisyvyysKarmityyppi.get(key);
				if(ovilista.size() < 5){
					for(String oviid: ovilista){
						oman_tuotannon_ovet.add(oviid);
					}
				}
			}
			for(Ovi2 ovi: karmilliset_ovet){
				if(oman_tuotannon_ovet.contains(ovi.getFormID())){
					karmilliset_ovet_oma_tuotanto.add(ovi);
				}
				else{
					karmilliset_ovet_tilattavat.add(ovi);
				}
			}

			String toimitusviikko = "";
			if(ovet.size() > 0){
				toimitusviikko = ovet.get(0).hae_tuotantoviikko2();
			}
			
			String workbookName = "Karmitilaus_EDUX";
			String sheetName = "Karmitilaus_EDUX";
			//Create a new workbook object from the poi library
			Workbook wb = new XSSFWorkbook();

			 
			//Create helper class and styles for dates
			CellStyle dateStyle = wb.createCellStyle();
			DataFormat dataFormat = wb.createDataFormat();
			dateStyle.setDataFormat(dataFormat.getFormat("m/d/yy"));
			 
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


			List<SARAKKEET_EDUX> karmisarakkeet = Arrays.asList(
					SARAKKEET_EDUX.TILAUSSARJA,
					SARAKKEET_EDUX.MERKKI,
					SARAKKEET_EDUX.TILAUSNUMERO,
					SARAKKEET_EDUX.RIVI,
					SARAKKEET_EDUX.KARMITYYPPI,
					SARAKKEET_EDUX.KPL,
					SARAKKEET_EDUX.KARMISYVYYS,
					SARAKKEET_EDUX.KARMILEVEYS,
					SARAKKEET_EDUX.KARMIKORKEUS,
					SARAKKEET_EDUX.VARI_SISA,
					SARAKKEET_EDUX.VARI_ULKO,
					SARAKKEET_EDUX.KATISYYS,
					SARAKKEET_EDUX.PITKASULJIN,
					SARAKKEET_EDUX.VASTARAUTA,
					SARAKKEET_EDUX.SARANATYYPPI,
					SARAKKEET_EDUX.SARANAKPL,
					SARAKKEET_EDUX.MUUTA,
					SARAKKEET_EDUX.VIIVAKOODI
			);

			CellStyle sub_header = wb.createCellStyle();
			sub_header.setAlignment(HorizontalAlignment.CENTER);
			//LAJITELLAAN OVET
			Collections.sort(ovet, OVILAJITTELU);
			
			
			//Create additional sheets using same sytnax and different sheet name
			Sheet sheet1 = wb.createSheet("Karmit, tilattavat");
			sheet1.getPrintSetup().setLandscape(true);
			
			//ESITIEDOT
//			sheet1.createFreezePane(0,14);
			Row row = sheet1.createRow(0);
	        
			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Toimittaja");
	        dataCell = row.createCell(1);
	        dataCell.setCellValue("Skaala Karmit Oy");
	        
			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Toimittajan osoite");
	        dataCell = row.createCell(1);
	        dataCell.setCellValue("Ramppi 2");
			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(1);
	        dataCell.setCellValue("69700 Veteli");
			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(1);
	        dataCell.setCellValue("puh. 010 8354700");

			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Tilaaja");
	        dataCell = row.createCell(1);
	        dataCell.setCellValue("Edux-Ovet Oy");
			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(1);
	        dataCell.setCellValue("puh.  0443372299");

			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Toimitusosoite");
	        dataCell = row.createCell(1);
	        dataCell.setCellValue("Välikyläntie 541");
			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(1);
	        dataCell.setCellValue("85500 Nivala");
			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(1);
	        dataCell.setCellValue("puh. 0443372299");

			row = sheet1.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Tilauspäivämäärä");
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
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Tuotantoviikko");
	        dataCell = row.createCell(1);
	        dataCell.setCellValue(ovet.get(0).hae_tuotantoviikko2());
	        
			row = sheet1.createRow(++rowCount);
			row = sheet1.createRow(++rowCount);
			
			for(int j = 0 ; j < karmisarakkeet.size() ; j++){
		        dataCell = row.createCell(j);
		        dataCell.setCellValue(karmisarakkeet.get(j).toString());
		        dataCell.setCellStyle(sub_header);
			}
			

			Collections.sort(karmilliset_ovet_tilattavat, OVILAJITTELU2);
			Liite_karmitilaus_EXCEL.tayta_sarakkeet_edux(cs,tilaussarjatByTilaussarjaid,karmisarakkeet, sub_header, rowCount, dataCell, row, sheet1, karmilliset_ovet_tilattavat);
	        
	        
//			for(int j = 0 ; j < karmisarakkeet.size() ; j++){
//				sheet1.autoSizeColumn(j);
//			}
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet1);
			
			//omatuotanto alkaa

			//Create additional sheets using same sytnax and different sheet name
			Sheet sheet2 = wb.createSheet("Karmit, oma tuotanto");
			sheet2.getPrintSetup().setLandscape(true);
			
			//ESITIEDOT
//			sheet2.createFreezePane(0,14);
			rowCount = 0;

			row = sheet2.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Toimitusviikko");
	        dataCell = row.createCell(1);
	        dataCell.setCellValue(toimitusviikko);

			row = sheet2.createRow(++rowCount);
	        dataCell = row.createCell(0);
	        dataCell.setCellStyle(bold_text);
	        dataCell.setCellValue("Tuotantoviikko");
	        dataCell = row.createCell(1);
	        dataCell.setCellValue(ovet.get(0).hae_tuotantoviikko2());
	        
			row = sheet2.createRow(++rowCount);
			row = sheet2.createRow(++rowCount);
			
			for(int j = 0 ; j < karmisarakkeet.size() ; j++){
		        dataCell = row.createCell(j);
		        dataCell.setCellValue(karmisarakkeet.get(j).toString());
		        dataCell.setCellStyle(sub_header);
			}
			//
			
			Collections.sort(karmilliset_ovet_oma_tuotanto, OVILAJITTELU);
			Liite_karmitilaus_EXCEL.tayta_sarakkeet_edux(cs,tilaussarjatByTilaussarjaid,karmisarakkeet, sub_header, rowCount, dataCell, row, sheet2, karmilliset_ovet_oma_tuotanto);
	        //karmilliset_ovet_oma_tuotanto
			paivita_karmitilausdokumentti(karmilliset_ovet_oma_tuotanto, karmitilausid);
	        
//			for(int j = 0 ; j < karmisarakkeet.size() ; j++){
//				sheet2.autoSizeColumn(j);
//			}
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet2);
			
			//omatuotanto päättyy
			
			//kynnykset

			List<SARAKKEET_EDUX> kynnyssarakkeet = Arrays.asList(
					SARAKKEET_EDUX.TILAUSSARJA,
					SARAKKEET_EDUX.MERKKI,
					SARAKKEET_EDUX.TILAUSNUMERO,
					SARAKKEET_EDUX.RIVI,
					SARAKKEET_EDUX.KARMITYYPPI,
					SARAKKEET_EDUX.KPL,
					SARAKKEET_EDUX.KARMISYVYYS,
	//				SARAKKEET_EDUX.KARMILEVEYS,
					SARAKKEET_EDUX.KYNNYKSEN_TYYPPI,
					SARAKKEET_EDUX.KYNNYKSEN_PITUUS,
					SARAKKEET_EDUX.MUUTA,
					SARAKKEET_EDUX.VIIVAKOODI
			);
			
			rowCount = 0;
			Sheet sheet3 = wb.createSheet("Kynnykset");
			sheet3.getPrintSetup().setLandscape(true);
			row = sheet3.createRow(++rowCount);

	        dataCell = row.createCell(0);
	        dataCell.setCellValue("Tuotantoviikko: " + ovet.get(0).hae_tuotantoviikko2());
			row = sheet3.createRow(++rowCount);
			row = sheet3.createRow(++rowCount);
			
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
			Liite_karmitilaus_EXCEL.tayta_sarakkeet_edux(cs,tilaussarjatByTilaussarjaid,kynnyssarakkeet, sub_header, rowCount, dataCell, row, sheet3, kynnykselliset_ovet);

//			for(int j = 0 ; j < kynnyssarakkeet.size() ; j++){
//				sheet3.autoSizeColumn(j);
//			}
			Liite_kehatilaus_EXCEL2.autosize_workaround(sheet3);

			sheet1.setFitToPage(true);
			PrintSetup ps = sheet1.getPrintSetup();
			ps.setFitWidth( (short) 1);
			ps.setFitHeight( (short) 0);

			sheet3.setFitToPage(true);
			PrintSetup ps2 = sheet3.getPrintSetup();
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
	
	private static void paivita_karmitilausdokumentti(Vector<Ovi2> karmilliset_ovet_oma_tuotanto, String karmitilausid) {
		List<String> oman_tuotannon_ovet = new Vector<String>();
		if(karmilliset_ovet_oma_tuotanto.size() > 0 && karmitilausid != null){
			
			for(Ovi2 ovi: karmilliset_ovet_oma_tuotanto){
				oman_tuotannon_ovet.add(ovi.getFormID());
			}
			
			Tietokantaolio karmitilaus = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(karmitilausid, TIETOKANTALUOKKA.KARMITILAUS, TietokantaluokatTuotannon_ohjaus.VIEW_KARMITILAUKSET, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			if(karmitilaus != null){
				karmitilaus.getDokumentin_kentat().get("oman_tuotannon_ovet").setListValue(oman_tuotannon_ovet);
				karmitilaus.getDokumentin_kentat().get("oman_tuotannon_ovet").copy_list_to_array();
				karmitilaus.tallenna_kaikki_tiedot();
			}
		}
		
	}
	
	private static String tyhjaksi(String s){
	    return s == null ? "" : s.trim();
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
			String karmivari  = tyhjaksi(ovi.getDokumenttiin_kuulumattomat_kentat().get("karmivari").getStringValue());
			String karmivari2 = tyhjaksi(ovi.getDokumenttiin_kuulumattomat_kentat().get("karmivari2").getStringValue());
			String karmivari3 = tyhjaksi(ovi.getDokumenttiin_kuulumattomat_kentat().get("karmivari3").getStringValue());
			String viilu  = tyhjaksi(ovi.getDokumenttiin_kuulumattomat_kentat().get("viilu").getStringValue());
			String viilu2 = tyhjaksi(ovi.getDokumenttiin_kuulumattomat_kentat().get("viilu2").getStringValue());

			// ULKOPUOLI: karmivari2 > karmivari > oven väri (+ kuultosävy)
			if(!"".equals(karmivari2)){
			    ulkovari = karmivari2;
			}
			else if(!"".equals(karmivari)){
			    ulkovari = karmivari;
			}
			else if(!"".equals(viilu)){
			    ulkovari = ulkovari + " (" + viilu + ")";
			}

			// SISÄPUOLI: karmivari3 > karmivari2 > karmivari > oven väri (+ kuultosävy)
			if(!"".equals(karmivari3)){
			    sisavari = karmivari3;
			}
			else if(!"".equals(karmivari2)){
			    sisavari = karmivari2;
			}
			else if(!"".equals(karmivari)){
			    sisavari = karmivari;
			}
			else if(!"".equals(viilu2)){
			    sisavari = sisavari + " (" + viilu2 + ")";
			}

			String muuta = "";

			/*HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi,true);
			String ulkovari = varit.get("ulkovari");
			String sisavari = varit.get("sisavari");
			String karmivari = ovi.getDokumenttiin_kuulumattomat_kentat().get("karmivari").getStringValue();
			String karmivari2 = ovi.getDokumenttiin_kuulumattomat_kentat().get("karmivari2").getStringValue();
			String karmivari3 = ovi.getDokumenttiin_kuulumattomat_kentat().get("karmivari3").getStringValue();
			String viilu = ovi.getDokumenttiin_kuulumattomat_kentat().get("viilu").getStringValue();
			String viilu2 = ovi.getDokumenttiin_kuulumattomat_kentat().get("viilu2").getStringValue();
			
		
			
			if(!"".equals(karmivari) && karmivari != null){
				ulkovari = karmivari;
				if(!"".equals(karmivari3)){
					sisavari = karmivari3;
					}
					if("".equals(karmivari3)){
						sisavari = karmivari;
					}
				
			}
			
			
			
			
			if(!"".equals(karmivari2) && karmivari2 != null){
				ulkovari = karmivari2;
				if(!"".equals(karmivari3)){
				sisavari = karmivari3;
				}
				if("".equals(karmivari3)){
					sisavari = karmivari2;
					}
			}
			if(!"".equals(karmivari3)){
				sisavari = karmivari3;
				}
			
		
			if ((karmivari == null || "".equals(karmivari)) &&
				    (karmivari2 == null || "".equals(karmivari2)) &&
				    (viilu != null && !"".equals(viilu))) {

				    ulkovari = ulkovari +  " (" + viilu + ")";
				}
			
			
			
			
			
			
			
			String muuta = "";*/
			
			String pitkasulkija = ovi.getDokumentin_kentat().get("pitkasulkija").getStringValue();
			List<String> muuta_tiedot = new Vector<String>();
			
			for(Tietokantaolio lisavaruste: ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE)){
				String nimi = lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("valinta").getStringValue().trim();
				String valintaid = lisavaruste.getDokumentin_kentat().get("valintaid").getStringValue();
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
			for(int j = 0; j < muuta_tiedot.size(); ++j){
				muuta += muuta_tiedot.get(j);
				if(j < muuta_tiedot.size()-1){
					muuta += ", ";
				}
			}
			double ovileveys = ovi.getDokumentin_kentat().get("ovileveys").getDoubleValue();
			if(RAKENNE.HARMONIE78MM.equals(ovi.getRakenne())){
				ovileveys = ovileveys - 5;
			}
			
			for(Tietokantaolio lisavaruste: ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE)){
				String nimi = lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("valinta").getStringValue().trim();
				String valintaid = lisavaruste.getDokumentin_kentat().get("valintaid").getStringValue().trim();
				if(KOSTEUSSULKU_VALINTAID.equals(valintaid)){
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
			if(Oviluonti.on_sahkopieli(ovi)){
				if(!"".equals(muuta)){
					muuta += ", " + "2kpl yläpuita";
				}
				else{
					muuta = "2kpl yläpuita";
				}
			}

			// DF3000-pikasalpa parioville: levikkeen leveys heloituskonetta varten
			String df3000_teksti = df3000_levikeleveys_teksti(ovi);
			if(df3000_teksti != null){
				if(!"".equals(muuta)){
					muuta += ", " + df3000_teksti;
				}
				else{
					muuta = df3000_teksti;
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
				if(sarake == SARAKKEET_EDUX.MERKKI){
					dataCell.setCellValue(ovi.getDokumentin_kentat().get("merkki").getStringValue());
				}
				if(sarake == SARAKKEET_EDUX.TILAUSNUMERO){
					dataCell.setCellValue(ovi.getDokumentin_kentat().get("tilausnumero").getStringValue());
				}
				if(sarake == SARAKKEET_EDUX.RIVI){
					dataCell.setCellValue((int)ovi.getDokumentin_kentat().get("nro").getDoubleValue());
				}
				if(sarake == SARAKKEET_EDUX.KARMITYYPPI){
					dataCell.setCellValue(karmityyppi(ovi));
				}
				if(sarake == SARAKKEET_EDUX.KARMISYVYYS){
					dataCell.setCellValue(ovi.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getDoubleValue());
				}
				if(sarake == SARAKKEET_EDUX.KPL){
					dataCell.setCellValue((int)(ovi.getDokumentin_kentat().get("kpl").getDoubleValue()));
				}
				if(sarake == SARAKKEET_EDUX.KARMILEVEYS){
					dataCell.setCellValue((int)(ovileveys));
				}
				if(sarake == SARAKKEET_EDUX.KARMIKORKEUS){
					double karmikorkeus = ovi.getDokumentin_kentat().get("karmin_pituus_pysty").getDoubleValue();
					
					dataCell.setCellValue(karmikorkeus);
				}
				
				if(sarake == SARAKKEET_EDUX.VARI_ULKO){
				    dataCell.setCellValue(ulkovari);
				}
				if(sarake == SARAKKEET_EDUX.VARI_SISA){
				    dataCell.setCellValue(sisavari);
				}
				
				/*//Karmivärin ongelma
				if(sarake == SARAKKEET_EDUX.VARI_ULKO){
					dataCell.setCellValue(ulkovari);
					
				}
				//Karmivärin ongelma
				if(sarake == SARAKKEET_EDUX.VARI_SISA){
					dataCell.setCellValue(sisavari);
					if(!"".equals(viilu2)&& !"".equals(karmivari)){
						dataCell.setCellValue(karmivari);
					}
					if(!"".equals(viilu2)&& !"".equals(karmivari2)){
						dataCell.setCellValue(karmivari2);
					}
					if(!"".equals(viilu2)&& "".equals(karmivari)){
						dataCell.setCellValue(sisavari + " ((" + viilu2 + ")");
					}
				}*/
				
				String viilutieto = Apufunktiot.viilutieto(ovi);
//				if(sarake == SARAKKEET_EDUX.VARI_LISATIETO){
//					dataCell.setCellValue(viilutieto);
//				}
				
				if(sarake == SARAKKEET_EDUX.KATISYYS){
					String katisyys = ovi.getDokumentin_kentat().get("ovikatisyys").getStringValue();
					if(
						PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())
						||
						PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())
					){
						if(KATISYYS.VASEN.equals(ovi.getOvikatisyys())){
							katisyys = "V/O";
						}
						if(KATISYYS.OIKEA.equals(ovi.getOvikatisyys())){
							katisyys = "O/V";
						}
					}
					dataCell.setCellValue(katisyys);						
				}
				if(sarake == SARAKKEET_EDUX.PITKASULJIN){
					pitkasulkija = pitkasulkija.replace("pitkäsulkija", "");
					pitkasulkija = pitkasulkija.replace("Pitkäsulkija", "");
					pitkasulkija = pitkasulkija.replace("pitkäsuljin", "");
					pitkasulkija = pitkasulkija.replace("Pitkäsuljin", "");
					dataCell.setCellValue(pitkasulkija.trim());
				}
				if(sarake == SARAKKEET_EDUX.VASTARAUTA){
					if(ovi.getPariovitieto().equals(PARIOVITIETO.EI_PARIOVI)){
						if("".equals(pitkasulkija)){
							String vastarauta = ovi.getDokumentin_kentat().get("vastarauta").getStringValue();
							vastarauta = vastarauta.replace("Vastarauta", "");
							dataCell.setCellValue(vastarauta);
						}
					}
				}
				if(sarake == SARAKKEET_EDUX.SARANATYYPPI){
					if(!Oviluonti.on_sahkopieli(ovi)){
						String sarana = Liite_kokoonpanoluettelo_PDF.hae_saranatieto(ovi);
						if(RAKENNE.CLT_KERROSPUUOVI.equals(ovi.getRakenne())){
							sarana = ovi.getDokumenttiin_kuulumattomat_kentat().get("saranat").getStringValue();
						}
						sarana = sarana.replace("sarana", "");
						sarana = sarana.replace("Sarana", "");
//						dataCell.setCellValue(ovi.getDokumentin_kentat().get("saranatyyppi").getStringValue());
						dataCell.setCellValue(sarana);
//						dataCell.setCellValue("");
					}
				}
				if(sarake == SARAKKEET_EDUX.SARANAKPL){
					if(!Oviluonti.on_sahkopieli(ovi)){
						dataCell.setCellValue((int) ovi.getDokumentin_kentat().get("sarana_lkm").getDoubleValue());
					}
				}
				if(sarake == SARAKKEET_EDUX.MUUTA){
					dataCell.setCellValue(muuta);
				}
				if(sarake == SARAKKEET_EDUX.KYNNYKSEN_PITUUS){
					dataCell.setCellValue((int) ovi.getDokumentin_kentat().get("kynnyksen_pituus").getDoubleValue());
				}
				if(sarake == SARAKKEET_EDUX.KYNNYKSEN_TYYPPI){
					dataCell.setCellValue(ovi.hae_kynnystieto_kokoonpanolappu(false));
				}
				if(sarake == SARAKKEET_EDUX.VIIVAKOODI){
					dataCell.setCellValue(ovi.getDokumentin_kentat().get("viivakoodi").getStringValue());
				}
			}
			edellisen_oven_karmisyvyys = ovi.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getDoubleValue();
		}
	}
	
	public static String karmityyppi(Ovi2 ovi){

		String SA_etuliite = "";
		if(Ovi2.sisaanavattava_karmi(ovi)){
			SA_etuliite = "SA ";
		}
		String karmin_tyyppi = ovi.getDokumentin_kentat().get("karmin_tyyppi").getStringValue();

		if(Oviluonti.on_sahkopieli(ovi)){
			return SA_etuliite + " Karmi sähköpieli";
		}
		if(ovi.getOviluokka().equals(OVILUOKKA.ULKO_OVI) && ovi.getRakenne().equals(RAKENNE.ETURAKENNE_PALO_OVI)){
			return SA_etuliite + ovi.getOviluokka().toString() + " 1-kyntekarmi";
		}
		if(ovi.getOviluokka().equals(OVILUOKKA.ULKO_OVI) && ovi.getRakenne().equals(RAKENNE.ETURAKENNE)){
			return SA_etuliite + ovi.getOviluokka().toString() + " 1-kyntekarmi";
		}
		if(ovi.getOviluokka().equals(OVILUOKKA.ULKO_OVI) && ovi.getRakenne().equals(RAKENNE.BASIC_STRUCTURE)){
			return SA_etuliite + ovi.getOviluokka().toString() + " 1-kyntekarmi";
		}
		if(ovi.getOviluokka().equals(OVILUOKKA.PANEELIOVI) && ovi.getRakenne().equals(RAKENNE.MOKKIOVIRAKENNE)){
			return SA_etuliite + "KER-karmi";
		}
		if(ovi.getOviluokka().equals(OVILUOKKA.SISAOVI)){
			if(
					ovi.getRakenne().equals(RAKENNE.KERROSTASO_OVI)
					||
					ovi.getRakenne().equals(RAKENNE.CLT_KERROSPUUOVI)
					||
					ovi.getRakenne().equals(RAKENNE.KERROSTASO_OVI_40)
					||
					ovi.getRakenne().equals(RAKENNE.KERROSTASO_OVI_77)
					
					
			){
				return SA_etuliite + "KER-karmi";
			}
			if(ovi.getRakenne().equals(RAKENNE.VALIOVI)){
				String karmisyvyys = ovi.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getStringValue();
				if(karmisyvyys.toLowerCase().contains("erikoismittainen")){
					return SA_etuliite + "VO-karmi";
				}
				return SA_etuliite + karmisyvyys;
			}
			if(ovi.getRakenne().equals(RAKENNE.VALIOVI_DB)){
				String karmisyvyys = ovi.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getStringValue();
				if(karmisyvyys.toLowerCase().contains("erikoismittainen")){
					return SA_etuliite + "VO tiivistekarmi";
				}
				return SA_etuliite + karmisyvyys;
			}
		}
		else{
			return SA_etuliite + karmin_tyyppi;
		}
		return "";
	}

	public enum SARAKKEET_EDUX{
		TILAUSSARJA("Tilaussarja"),
		MERKKI("Merkki"),
		KYNNYKSEN_PITUUS("Kynnyksen pituus"),
		KYNNYKSEN_TYYPPI("Kynnys"),
		TILAUSNUMERO("Tilausnumero"),
		RIVI("Rivi"),
		KARMITYYPPI("Karmityyppi"),
		KPL("Kpl"),
		KARMISYVYYS("Karmisyvyys"),
		KARMILEVEYS("Karmileveys"),
		KARMIKORKEUS("Karmikorkeus"),
		VARI_SISA("Väri(sisä)"),
		VARI_ULKO("Väri(ulko)"),
		KATISYYS("Kätisyys"),
		PITKASULJIN("Pitkäsuljin"),
		VASTARAUTA("Vastarauta"),
		SARANATYYPPI("Saranatyyppi"),
		SARANAKPL("Saranakpl"),
		VIIVAKOODI("Viivakoodi"),
		MUUTA("Muuta");
//		VARI_LISATIETO("Värin lisätiedot");
		
		private final String text;
		
		private SARAKKEET_EDUX(final String text){
			this.text = text;
		}

	    @Override
	    public String toString() {
	        return text;
	    }
	}
	
//	public static double hae_karmikorkeus(Ovi2 ovi){
//		if(ovi.getOviluokka().equals(OVILUOKKA.SISAOVI)){
//			return ovi.getDokumentin_kentat().get("ovikorkeus").getDoubleValue() - 13;
//		}
//		else if(ovi.getOviluokka().equals(OVILUOKKA.ULKO_OVI) && ovi.getRakenne().equals(RAKENNE.ETURAKENNE)){
//			return ovi.getDokumentin_kentat().get("ovikorkeus").getDoubleValue() - 18;
//		}
//		else if(ovi.getOviluokka().equals(OVILUOKKA.ULKO_OVI) && ovi.getRakenne().equals(RAKENNE.BASIC_STRUCTURE)){
//			return ovi.getDokumentin_kentat().get("ovikorkeus").getDoubleValue() - 27;
//		}
//		else if(ovi.getOviluokka().equals(OVILUOKKA.PARVEKEOVI)){
//			return ovi.getDokumentin_kentat().get("ovikorkeus").getDoubleValue() - 0;
//		}
//		return ovi.getDokumentin_kentat().get("ovikorkeus").getDoubleValue() - 39;
//	}
	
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
    
    public static Comparator<Ovi2> OVILAJITTELU2 = new Comparator<Ovi2>() {
        public int compare(Ovi2 o1, Ovi2 o2) {
        	int tulos = 0;
        	String karmityyppi1 = karmityyppi(o1).toLowerCase();
        	String karmityyppi2 = karmityyppi(o2).toLowerCase();
        	tulos = karmityyppi1.compareTo(karmityyppi2);
        	if(tulos == 0){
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
        	}
            return tulos;
        }
    }; 
}