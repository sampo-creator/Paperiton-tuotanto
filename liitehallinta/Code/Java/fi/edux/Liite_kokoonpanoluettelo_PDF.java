package fi.edux;

import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.TietokantaluokatPronet;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.edux.FooterTable;
import fi.edux.Formatointi;
//import fi.edux.Lasiaukkoluonti;
import fi.edux.Piirrettavat_muodot.Piirrettava_muoto;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.Vector;
import java.util.List;

import javax.faces.context.FacesContext;
import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletResponse;


import lotus.domino.Database;
import lotus.domino.Session;

import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus.DB_Ovimallikohtaiset_lasikoot;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus.DB_Ovimallikohtaiset_piirtoasetukset;
import testipackage.ENUMS;
import testipackage.Ovi2;
import testipackage.Oviluonti;
import testipackage.ENUMS.KATISYYS;
import testipackage.ENUMS.OVILUOKKA;
import testipackage.ENUMS.PARIOVITIETO;
import testipackage.ENUMS.RAKENNE;
import testipackage.ENUMS.TAYSLASINEN;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfFormXObject;
import com.lowagie.text.pdf.PdfImportedPage;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfWriter;

import fi.sentatel.notesorm.Basics;
import fi.sentatel.notesorm.Interface_ENUMS;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;

public class Liite_kokoonpanoluettelo_PDF{
	
	public static final String erikoiskeha1 = "Erikoiskehä 1";
	public static String polku = "";
	
	
	/* PRIORITY-palkki (17.11.2026): sakkokohteen tyolappuun musta palkki "PRIORITY pp.kk." jokaiselle sivulle.
	   Tiedot luetaan Pronetin Tilaus-dokumentista (Sakkokohde = "Kylla", SakkoPvm). Pronet-kanta avataan
	   samalta palvelimelta polusta PRONET_POLKU; TilausID on Tilaus-dokumentin UNID. */
	public static final String PRONET_POLKU = "Edux/ovihallinta.nsf";
	private static final long PRIORITEETTI_VALIMUISTI_MS = 5L * 60 * 1000;
	private static final HashMap<String, String> PRIORITEETIT = new HashMap<String, String>();
	private static long prioriteetitLuettu = 0;

	/** Palauttaa palkin tekstin ("PRIORITY 13.11." / "PRIORITY 13.11. LATE") tai "" jos tilaus ei ole sakkokohde. */
	public static String hae_prioriteetti(Session session, Database nykyinen, String tilausid) {
		if (tilausid == null || "".equals(tilausid)) return "";
		synchronized (PRIORITEETIT) {
			if (System.currentTimeMillis() - prioriteetitLuettu > PRIORITEETTI_VALIMUISTI_MS) {
				PRIORITEETIT.clear();
				prioriteetitLuettu = System.currentTimeMillis();
			}
			if (PRIORITEETIT.containsKey(tilausid)) return PRIORITEETIT.get(tilausid);
		}
		String tulos = "";
		try {
			Database pronet = session.getDatabase(nykyinen.getServer(), PRONET_POLKU, false);
			if (pronet != null && pronet.isOpen()) {
				lotus.domino.Document t = null;
				try {
					t = pronet.getDocumentByUNID(tilausid);
				} catch (Exception e) {
					t = null; // TilausID ei ole UNID (vanhat tilaukset) -> ei prioriteettia
				}
				if (t != null) {
					String sakko = t.getItemValueString("Sakkokohde");
					if ("Kyll\u00e4".equalsIgnoreCase(sakko) || "Kylla".equalsIgnoreCase(sakko)) {
						tulos = "PRIORITY";
						java.util.Vector<?> pv = t.getItemValueDateTimeArray("SakkoPvm");
						if (pv != null && !pv.isEmpty() && pv.elementAt(0) instanceof lotus.domino.DateTime) {
							java.util.Date d = ((lotus.domino.DateTime) pv.elementAt(0)).toJavaDate();
							tulos += "  " + new SimpleDateFormat("d.M.").format(d);
							Calendar raja = Calendar.getInstance();
							raja.set(Calendar.HOUR_OF_DAY, 0);
							raja.set(Calendar.MINUTE, 0);
							raja.set(Calendar.SECOND, 0);
							raja.set(Calendar.MILLISECOND, 0);
							if (d.before(raja.getTime())) tulos += "  LATE";
						}
					}
					t.recycle();
				}
				pronet.recycle();
			}
		} catch (Exception e) {
			System.out.println("hae_prioriteetti: " + e);
		}
		synchronized (PRIORITEETIT) {
			PRIORITEETIT.put(tilausid, tulos);
		}
		return tulos;
	}

	/** Piirtaa mustan palkin valkoisella tekstilla alatunnisteen keskisoluun (www.edux.fi:n entinen paikka). */
	public static void piirra_prioriteetti_alatunnisteeseen(PdfContentByte canvas, String teksti) {
		try {
			float x = 212f, y = 22f, leveys = 170f, korkeus = 26f;
			canvas.saveState();
			canvas.setColorFill(Color.BLACK);
			canvas.rectangle(x, y, leveys, korkeus);
			canvas.fill();
			com.lowagie.text.pdf.BaseFont bf = com.lowagie.text.pdf.BaseFont.createFont(
					com.lowagie.text.pdf.BaseFont.HELVETICA_BOLD, com.lowagie.text.pdf.BaseFont.WINANSI,
					com.lowagie.text.pdf.BaseFont.NOT_EMBEDDED);
			canvas.beginText();
			canvas.setFontAndSize(bf, 13);
			canvas.setColorFill(Color.WHITE);
			canvas.showTextAligned(com.lowagie.text.Element.ALIGN_CENTER, teksti, x + leveys / 2, y + 8, 0);
			canvas.endText();
			canvas.restoreState();
		} catch (Exception e) {
			System.out.println("piirra_prioriteetti_alatunnisteeseen: " + e);
		}
	}
	

	public static void kokoonpanoluettelo(List<Ovi2> tilatut_ovet, List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat){
		kokoonpanoluettelo(tilatut_ovet, false, lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat,"kokoonpanoluettelo_" + hae_tilaussarja_tiivis(tilatut_ovet));
	}

	public static void kokoonpanoluettelo(List<Ovi2> tilatut_ovet, List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat,String filename){
		kokoonpanoluettelo(tilatut_ovet, false, lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat,filename);
	}
	 
	public static HashMap<OVILUOKKA, Integer> ovet_by_oviluokka(Ovi2 ovi2, Tietokantaolio tilaus){
		HashMap<OVILUOKKA, Integer> ovet_by_oviluokka = new HashMap<OVILUOKKA, Integer>();
		
		int uo = 0;
		int so = 0;
		int par = 0;
		int pan = 0;
		int muut = 0;
		
		ovet_by_oviluokka.put(OVILUOKKA.ULKO_OVI, uo);
		ovet_by_oviluokka.put(OVILUOKKA.SISAOVI, so);
		ovet_by_oviluokka.put(OVILUOKKA.PARVEKEOVI, par);
		ovet_by_oviluokka.put(OVILUOKKA.PANEELIOVI, pan);
		ovet_by_oviluokka.put(OVILUOKKA.MUUT, muut);
		
		if(tilaus == null){
		//	String tilausnumero = ovi2.getDokumenttiin_kuulumattomat_kentat().get("tilausnumero").getStringValue();
//			log("tilausnumero: " + tilausnumero);
			String tilausid = ovi2.getDokumentin_kentat().get("tilausid").getStringValue();
			tilaus = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(tilausid, TIETOKANTALUOKKA.TILAUS, TietokantaluokatPronet.VIEW_TILAUKSET_BY_TILAUSID, TietokantaluokatPronet.PRONET);
//			log("tilaus: " + tilaus);
		}
		if(tilaus != null){
			//Tämä hakufunktio hyvin raskas järjestelmälle, koska loopissa
			List<Tietokantaolio> tilauksen_ovet = Apufunktiot.tayta_kaikki_ovet(Arrays.asList(tilaus),null);
//			log("tilauksen_ovet: " + tilauksen_ovet.size());
			for(Tietokantaolio ovi3: tilauksen_ovet){
				Ovi2 ovi = (Ovi2) ovi3;
				int kpl = (int) ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
				if(OVILUOKKA.ULKO_OVI.equals(ovi.getOviluokka())){
					uo += kpl; 
				}
				if(OVILUOKKA.SISAOVI.equals(ovi.getOviluokka())){
					so += kpl;
				}
				if(OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())){
					par += kpl;
				}
				if(OVILUOKKA.PANEELIOVI.equals(ovi.getOviluokka())){
					pan += kpl;
//					log("paneeliovi");
				}
				if(OVILUOKKA.MUUT.equals(ovi.getOviluokka())){
					muut += kpl;
				}
			}
		}

		ovet_by_oviluokka.put(OVILUOKKA.ULKO_OVI, uo);
		ovet_by_oviluokka.put(OVILUOKKA.SISAOVI, so);
		ovet_by_oviluokka.put(OVILUOKKA.PARVEKEOVI, par);
		ovet_by_oviluokka.put(OVILUOKKA.PANEELIOVI, pan);
		ovet_by_oviluokka.put(OVILUOKKA.MUUT, muut);
//		log("ovet_by_oviluokka: " + ovet_by_oviluokka);
		
		return ovet_by_oviluokka;
	}

	public static String kokoonpanoluettelo(List<Ovi2> tilatut_ovet, boolean save, List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat, String filename_custom){
		Runtime rt = Runtime.getRuntime();
		long free_mem = 0;
		free_mem = rt.freeMemory();
		String url = "notfound";
		try {
		Document pdfdoc = null;
		PdfWriter writer = null;
		FacesContext facesContext = null;
		File file = null;
		if(save){
			String temp = java.lang.System.getProperty("java.io.tmpdir");
			file = new File(temp + "/custom_door_preview.pdf");
			FileOutputStream fileout = new FileOutputStream(file);
			pdfdoc = new Document();
			writer = PdfWriter.getInstance(pdfdoc, fileout);
			
			
		}
		else{
			facesContext = FacesContext.getCurrentInstance();
			HttpServletResponse response = (HttpServletResponse) facesContext.getExternalContext().getResponse();
			response.setHeader("Cache-Control", "no-cache");
			response.setDateHeader("Expires", -1);
			response.setContentType("application/pdf");
			response.setHeader("Content-Disposition", "attachment; filename=\"" + filename_custom + ".pdf\"" );
			pdfdoc = new com.lowagie.text.Document(PageSize.A4, 36, 36, 85, 55);
//			pdfdoc = new com.lowagie.text.Document(PageSize.A4, 36, 36, 85, 55);
			writer = com.lowagie.text.pdf.PdfWriter.getInstance(pdfdoc,response.getOutputStream());
		}
		
		DecimalFormat df2 = new DecimalFormat("#.###"); 
		Font font_bold = new com.lowagie.text.Font(1, 9, Font.BOLD);
		Font font_normal = new com.lowagie.text.Font(1, 9);
		Basics perus = new Basics();
		Database db = perus.getDatabase();
		Session session = perus.getSession();
		Font font_b = new com.lowagie.text.Font(1, 12, Font.BOLD);
		Font font_small = new com.lowagie.text.Font(1, 8);
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		Calendar tanaan = Calendar.getInstance();
//		tanaan.add(Calendar.WEEK_OF_YEAR, -1);
		
		
		
		
		//YLä- JA ALATUNNISTEET   ->
		PdfPTable table = null;
		table = new PdfPTable(3);
		table.setTotalWidth(new float[]{174f,174f,174f}); 
		table.getDefaultCell().setBorder(0);
		table.getDefaultCell().setBorderWidthTop(1);
		table.getDefaultCell().setPaddingTop(10);
		table.addCell(Apufunktiot.txt("Edux-ovet Oy\nVälikyläntie 541\n85500 NIVALA",font_small));
		//table.addCell(Apufunktiot.txt("www.edux.fi",font_small));
		table.addCell(Apufunktiot.txt("",font_small)); // www.edux.fi poistettu 17.11.2026: PRIORITY-palkin paikka
		table.addCell(Apufunktiot.txt("Y-tunnus: 07923924",font_small));
        FooterTable event = new FooterTable(table);
        table = new PdfPTable(3);
		table.setTotalWidth(new float[]{200f,280f,38f}); 
		table.getDefaultCell().setBorder(0);
		table.getDefaultCell().setBorderWidthBottom(1);
		table.getDefaultCell().setPadding(10);
		table.getDefaultCell().setPaddingTop(20);

		String tilaussarja = hae_tilaussarja(tilatut_ovet);
		
		String solu2 = "Edux-ovet Oy\n" + tilaussarja + "\nPvm: " + sdf.format(tanaan.getTime());
//		String solu2 = "Edux-ovet Oy\nPvm: " + sdf.format(tanaan.getTime() + "\n" + tilaussarja);
		table.addCell(Apufunktiot.txt(solu2, font_normal));
		
		table.addCell(Apufunktiot.txt("OVIEN KOKOONPANOLUETTELO",font_b));
	//	table.addCell(Apufunktiot.txt(tilaussarja,font_normal));
		table.completeRow();	 
        event.setHeaderTable(table);
        writer.setPageEvent(event);
        //<- YLä- JA ALATUNNISTEET
        

		pdfdoc.open();
		pdfdoc.addCreationDate();
		pdfdoc.addTitle("Ovien kokoonpanoluettelo"); 
		pdfdoc.addCreator("Edux-ovet Oy");	


			
		PdfContentByte canvas = writer.getDirectContent();
		int y_nolla = 430;
		int korkeus = 250;
		if(save){
			y_nolla = 475;
			korkeus = 250;
		}
		y_nolla += 25;
		HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(Asetushallinta.hae_kaikki_ovimallikohtaiset_lasikoot(), "ovimalli");
		Collections.sort(tilatut_ovet, Apufunktiot.Comparators.OVILAJITTELU_TILAUSNUMEROLLA2);
		
		int sivunumero = 0;
		for(int i = 0; i < tilatut_ovet.size(); ++i){
			sivunumero++;
			Ovi2 ovi = tilatut_ovet.get(i);

			String ovityyppi = ovi.getDokumentin_kentat().get("ovityyppi")
			.getStringValue();
			HashMap<OVILUOKKA, Integer> ovet_by_oviluokka = ovet_by_oviluokka(ovi, null);

			
//			String ovimalli = ovi.getDokumentin_kentat().get("ovimalli").getStringValue();
			String tuotantoviikko = ovi.hae_tuotantoviikko();
			int kuvaleveys = 125;
			int padding_katisyyskuville_pariovi = 20;
			int padding_x = 80;

			boolean on_kiintea_levike = Oviluonti.on_kiintea_levike(ovi);
			
			String saranat = ovi.getDokumenttiin_kuulumattomat_kentat().get("saranat").getStringValue();
			if(!"".equals(saranat)){
				if(!RAKENNE.CLT_KERROSPUUOVI.equals(ovi.getRakenne())){
					Piirto3.kirjoita_string_vaaka(canvas, 350, y_nolla + 20, "Saranat: " + saranat);
				}
			}
			if(!RAKENNE.SAVUNPOISTOLUUKKU.equals(ovi.getRakenne()) && !OVILUOKKA.MUUT.equals(ovi.getOviluokka()) && !on_kiintea_levike){
		        //KäTISYYSKUVAT
				Image katisyyskuva = hae_katisyyskuva(ovi, session, korkeus, kuvaleveys);
				if(katisyyskuva != null){
					canvas.addImage(katisyyskuva, 100,0,0,45,padding_x,y_nolla + padding_katisyyskuville_pariovi - 10);
				}
	
				Image katisyyskuvateksti1 = getImage_2(session, korkeus, kuvaleveys, "katisyysteksti_alku");
				if(katisyyskuvateksti1 != null){
					canvas.addImage(katisyyskuvateksti1, 100,0,0,15,padding_x,y_nolla + padding_katisyyskuville_pariovi - 30);
				}
			
				String katisyyshakusana = "";
				if(KATISYYS.OIKEA.equals(ovi.getOvikatisyys())){
					katisyyshakusana = "katisyysteksti_oikea"; 
				}
				if(KATISYYS.VASEN.equals(ovi.getOvikatisyys())){
					katisyyshakusana = "katisyysteksti_vasen";
				}
				Image katisyyskuvateksti2 = getImage_2(session, korkeus, kuvaleveys, katisyyshakusana);
				if(katisyyskuvateksti2 != null){
					canvas.addImage(katisyyskuvateksti2, 60,0,0,12,padding_x + 20,y_nolla + padding_katisyyskuville_pariovi - 45);
				}
			}
			
			//VIIVAKOODI

			
			int barcode_x = 475;
			int barcode_y = 762;
			String viivakoodi_kayntiovi = ovi.getDokumentin_kentat().get("viivakoodi").getStringValue();
//			String viivakoodi_levike = ovi.getDokumentin_kentat().get("viivakoodi_levike").getStringValue();
//			viivakoodi_kayntiovi = "100001";
//			viivakoodi_levike = "100002";
			if(!"".equals(viivakoodi_kayntiovi)){
				Image barcodeimage = Liite_MYSQL_tarrat.create_image(canvas, viivakoodi_kayntiovi);
		        canvas.addImage(barcodeimage, 90,0,0,33,barcode_x, barcode_y + 28);
//		        Piirto3.kirjoita_string_vaaka(canvas, barcode_x + 65, barcode_y + 28 + 5, "Käyntiovi");
			}
//			if(!"".equals(viivakoodi_levike)){
//				Image barcodeimage = Liite_MYSQL_tarrat.create_image(canvas, viivakoodi_levike);
//		        canvas.addImage(barcodeimage, 60,0,0,22,barcode_x, barcode_y);
//		        Piirto3.kirjoita_string_vaaka(canvas, barcode_x + 65, barcode_y + 5, "Levike");
//			}

			
			//oven karmimitat
			double ovileveys = ovi.getDokumentin_kentat().get("ovileveys").getDoubleValue();
			double ovikorkeus = ovi.getDokumentin_kentat().get("ovikorkeus").getDoubleValue();
			int keskisijainti_x_suunnassa_karmimitta = 100;
			String karmimitat = Formatointi.format4(ovileveys) + " X " + Formatointi.format4(ovikorkeus);
			Piirto3.kirjoita_string_vaaka_bold(canvas, keskisijainti_x_suunnassa_karmimitta, y_nolla + 240, karmimitat);
			
	        //VäRIKUVA
			String varikuvahaku = ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue() + "S";
			if(varikuvahaku.toLowerCase().contains("levike 10")){
				varikuvahaku = "Levike10";
			}
			if(varikuvahaku.toLowerCase().contains("levike 11")){
				varikuvahaku = "Levike11";
			}
			if(varikuvahaku.toLowerCase().contains("levike 1")){
				varikuvahaku = "Levike1";
			}
			if(varikuvahaku.toLowerCase().contains("levike 2")){
				varikuvahaku = "Levike2";
			}
			if(varikuvahaku.toLowerCase().contains("levike 3")){
				varikuvahaku = "Levike3";
			}
			if(varikuvahaku.toLowerCase().contains("levike 4")){
				varikuvahaku = "Levike4";
			}
			if(varikuvahaku.toLowerCase().contains("levike 5")){
				varikuvahaku = "Levike5";
			}
			if(varikuvahaku.toLowerCase().contains("levike 6")){
				varikuvahaku = "Levike6";
			}
			if(varikuvahaku.toLowerCase().contains("levike 7")){
				varikuvahaku = "Levike7";
			}
			if(varikuvahaku.toLowerCase().contains("levike 8")){
				varikuvahaku = "Levike8";
			}
			if(varikuvahaku.toLowerCase().contains("levike 9")){
				varikuvahaku = "Levike9";
			}
			if(varikuvahaku.toLowerCase().contains("sähkö")){
				varikuvahaku = "sahkopieli";
			}
    		double lasiaukkokorkeus = ovi.getDokumentin_kentat().get("lasiaukkokorkeus").getDoubleValue();
			if(RAKENNE.POA_SA.equals(ovi.getRakenne()) && lasiaukkokorkeus < 0.1){
				varikuvahaku = "UmpiS";
			}
			if(RAKENNE.POA_UA.equals(ovi.getRakenne()) && lasiaukkokorkeus < 0.1){
				varikuvahaku = "UmpiS";
			}
			
			
			
			
			if(varikuvahaku.toLowerCase().contains("kerrostaso-ovi lasiaukolla") && lasiaukkokorkeus < 1500){
				varikuvahaku = "Kerrostaso-ovi lasiaukollaS";
			}
			if(varikuvahaku.toLowerCase().contains("kerrostaso-ovi lasiaukolla") && lasiaukkokorkeus > 1500){
				varikuvahaku = "Kerrostaso-ovi lasiaukolla_taysiS";
			}
			
			
			
			
			if(RAKENNE.CLT_KERROSPUUOVI.equals(ovi.getRakenne())){
				varikuvahaku = "Kerrostaso-oviS";
			}
			Image oven_varikuva = getImage_2(session, korkeus, kuvaleveys, varikuvahaku);
			if(oven_varikuva != null){

				
				if(!OVILUOKKA.MUUT.equals(ovi.getOviluokka()) || on_kiintea_levike){
					if(on_kiintea_levike){
				        canvas.addImage(oven_varikuva, 40,0,0,160,45 + 35,y_nolla + 70);
					}
					else{
				        canvas.addImage(oven_varikuva, 80,0,0,160,45 + 35,y_nolla + 70);
					}
				}
					
			}
//			if(OVILUOKKA.MUUT.equals(ovi.getOviluokka())){
//				double ovileveys = ovi.getDokumentin_kentat().get("ovileveys").getDoubleValue();
//				double ovikorkeus = ovi.getDokumentin_kentat().get("ovikorkeus").getDoubleValue();
//				int keskisijainti_x_suunnassa_karmimitta = 100;
//				String karmimitat = Formatointi.format4(ovileveys) + " X " + Formatointi.format4(ovikorkeus);
//				Piirto3.kirjoita_string_vaaka_bold(canvas, keskisijainti_x_suunnassa_karmimitta, y_nolla + 240, karmimitat);
//				
//			}
				
				
			Image check_list = null;
			if(ENUMS.OVILUOKKA.SISAOVI.equals(ovi.getOviluokka())){
				Image checklist =  getImage_2(session, korkeus, kuvaleveys, "checklist_sisaovet_tiivistetty");
		        canvas.addImage(checklist, 400,0,0,10,45,65 + 5);
			}
			if(ENUMS.OVILUOKKA.PANEELIOVI.equals(ovi.getOviluokka())){
				Image checklist =  getImage_2(session, korkeus, kuvaleveys, "checklist_paneeliovet_tiivistetty");
		        canvas.addImage(checklist, 400,0,0,10,45,65 + 5);
			}
			if(ENUMS.OVILUOKKA.ULKO_OVI.equals(ovi.getOviluokka())){
				Image checklist =  getImage_2(session, korkeus, kuvaleveys, "checklist_ulko_ovet_tiivistetty");
		        canvas.addImage(checklist, 350,0,0,10,45,65 + 5);
			}
			if(ENUMS.OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())){
				Image checklist =  getImage_2(session, korkeus, kuvaleveys, "checklist_poa_ovet");
		        canvas.addImage(checklist, 350,0,0,14,300,65 + 5);
			}
			
			
			
		
			String tyyppihyvaksynta = ovi.getDokumenttiin_kuulumattomat_kentat().get("tyyppihyvaksynta").getStringValue();
	
		if (tyyppihyvaksynta.toLowerCase().contains("kilpi 1")) {
			Image checklist2 =  getImage_2(session, korkeus, kuvaleveys, "Kilpi1");
	        canvas.addImage(checklist2, 60,0,0,114,500,600 + 55);
			}
			if (tyyppihyvaksynta.toLowerCase().contains("kilpi 2")) {
			Image checklist2 =  getImage_2(session, korkeus, kuvaleveys, "Kilpi2");
	        canvas.addImage(checklist2, 60,0,0,114,500,600 + 55);
			}
			if (tyyppihyvaksynta.toLowerCase().contains("kilpi 3")) {
			Image checklist2 =  getImage_2(session, korkeus, kuvaleveys, "Kilpi3");
	        canvas.addImage(checklist2, 60,0,0,114,500,600 + 55);
			}
			if (tyyppihyvaksynta.toLowerCase().contains("kilpi 4")) {
			Image checklist2 =  getImage_2(session, korkeus, kuvaleveys, "Kilpi4");
	        canvas.addImage(checklist2, 60,0,0,114,500,600 + 55);
			}
			if (tyyppihyvaksynta.toLowerCase().contains("kilpi 5")) {
			Image checklist2 =  getImage_2(session, korkeus, kuvaleveys, "Kilpi5");
	        canvas.addImage(checklist2, 60,0,0,114,500,600 + 55);
			}
			if (tyyppihyvaksynta.toLowerCase().contains("kilpi 6")) {
			Image checklist2 =  getImage_2(session, korkeus, kuvaleveys, "Kilpi6");
	        canvas.addImage(checklist2, 60,0,0,114,500,600 + 55);
			}
			if (tyyppihyvaksynta.toLowerCase().contains("kilpi 7")) {
			Image checklist2 =  getImage_2(session, korkeus, kuvaleveys, "Kilpi7");
		    canvas.addImage(checklist2, 60,0,0,114,500,600 + 55);
			}
		
		
		
			
			
		        
			String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
			double rivinro = ovi.getDokumentin_kentat().get("nro").getDoubleValue();
			if(save){
				table = luo_taulukko_otsikolle3(10, 10);
				table.addCell(Apufunktiot.txt("", font_bold));
				table.completeRow();
				table.addCell(Apufunktiot.txt("", font_bold));
				table.completeRow();
			}
			else{
				table = luo_taulukko_otsikolle3(10, 10);
			}
			
			PdfPTable table2 = luo_taulukko_otsikoille22(0,0);
			table2.addCell(Apufunktiot.txt("Sivu " + sivunumero + "/" + tilatut_ovet.size(), font_bold));
			table2.addCell(Apufunktiot.txt("Tuotantoviikko: " + tuotantoviikko, font_bold));
			if(OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())){
				table2.addCell(Apufunktiot.txt(ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue() + ", " + Formatointi.format4(ovi.getDokumentin_kentat().get("kpl").getDoubleValue()) + "kpl", font_bold));
			}
			else{
				table2.addCell(Apufunktiot.txt(ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue() + ", " + ovi.getRakenne().toString() + ", " + Formatointi.format4(ovi.getDokumentin_kentat().get("kpl").getDoubleValue()) + "kpl", font_bold));
			}
			
			if("Kohokuviolliset ulko-ovet".equals(ovityyppi)){
				table2.addCell(Apufunktiot.txt( "Kohokuviollinen", font_bold));
			}
			
			//tähän
			//			table2.addCell(Apufunktiot.txt(df2.format(ovi.getDokumentin_kentat().get("ovileveys").getDoubleValue()) + "x" + df2.format(ovi.getDokumentin_kentat().get("ovikorkeus").getDoubleValue()), font_bold));
			table.addCell(table2);

			table2 = luo_taulukko_otsikoille23(0,0);

//			table2.addCell(Apufunktiot.txt("Tilausnumero: " + tilausnumero + "/" + Formatointi.format4(rivinro) + ", Littera: " + ovi.getDokumentin_kentat().get("littera").getStringValue(), font_bold));
			table2.addCell(Apufunktiot.txt("Tilausnumero: " + tilausnumero + "/" + Formatointi.format4(rivinro), font_bold));

			String sisalto = "";
			if(ovet_by_oviluokka.get(OVILUOKKA.ULKO_OVI) > 0){
				sisalto = "UO:" + ovet_by_oviluokka.get(OVILUOKKA.ULKO_OVI);
			}
			if(ovet_by_oviluokka.get(OVILUOKKA.SISAOVI) > 0){
				sisalto += " SO:" + ovet_by_oviluokka.get(OVILUOKKA.SISAOVI);
			}
			if(ovet_by_oviluokka.get(OVILUOKKA.PARVEKEOVI) > 0){
				sisalto += " POA:" + ovet_by_oviluokka.get(OVILUOKKA.PARVEKEOVI);
			}
			if(ovet_by_oviluokka.get(OVILUOKKA.PANEELIOVI) > 0){
				sisalto += " PANEELI:" + ovet_by_oviluokka.get(OVILUOKKA.PANEELIOVI);
			}
			if(ovet_by_oviluokka.get(OVILUOKKA.MUUT) > 0){
				sisalto += " MUUT:" + ovet_by_oviluokka.get(OVILUOKKA.MUUT);
			}
			table2.addCell(Apufunktiot.txt("Merkki: " + ovi.getDokumentin_kentat().get("merkki").getStringValue(), font_bold));
			table2.addCell(Apufunktiot.txt("Littera: " + ovi.getDokumentin_kentat().get("littera").getStringValue(), font_bold));
			table2.addCell(Apufunktiot.txt("Asiakas: " + ovi.getDokumentin_kentat().get("jmasiakkaan_nimi").getStringValue(), font_bold));
			table2.addCell(Apufunktiot.txt("Sisältö: " + sisalto, font_bold));			
			table.addCell(table2);

//			table2 = luo_taulukko_otsikoille23(0,0);
//			table2.addCell(Apufunktiot.txt("-", font_bold));
//			table.addCell(table2);

			
			table.completeRow();
			
			
			/* PRIORITY-palkki sakkokohteille (17.11.2026) */
			String prioriteetti = hae_prioriteetti(session, db, ovi.getDokumentin_kentat().get("tilausid").getStringValue());
			if (!"".equals(prioriteetti)) {
				piirra_prioriteetti_alatunnisteeseen(canvas, prioriteetti);
			}
			pdfdoc.add(table);
			
		
			
			List<Tietokantaolio> ovimallikohtaiset_lasikoot = Liite_lasitilaus_EXCEL.hae_ovimallikohtaiset_lasikoot(ovi);
			
			Tietokantaolio valoaukko_asetus = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(ovi.getFormID() + "kayntiovi", TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			if(valoaukko_asetus != null){
	//			valoaukko_asetus = Liite_lasitilaus_EXCEL.hae_lasirakenteet("kayntiovi", ovi, Arrays.asList(valoaukko_asetus), lasikootByOvimalliId).get(0);
				ovimallikohtaiset_lasikoot.clear();
				ovimallikohtaiset_lasikoot.add(valoaukko_asetus);
			}
				
			Liite_kehatilaus_EXCEL2.tayta_kehavalinnat(ovimallikohtaiset_lasikoot, ovi, "", kehasaantohaku(lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat, lasikootByOvimalliId));
			ovimallikohtaiset_lasikoot = Liite_lasitilaus_EXCEL.hae_lasirakenteet(lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat,"kayntiovi", ovi, ovimallikohtaiset_lasikoot, lasikootByOvimalliId);
//			ovimallikohtaiset_lasikoot = new Vector<Tietokantaolio>();
			
			new Piirto3(ovi, y_nolla).piirra_ovi_muotoineen(canvas, ovi, ovimallikohtaiset_lasikoot);

			
			//TARKASTETAAN ONKO KYSEESSÄ KIINTEÄ LEVIKE
			OVILUOKKA oviluokka_rakenteesta = Oviluonti.oviluokka_rakenteen_perusteella(ovi);
			if(ENUMS.OVILUOKKA.MUUT.equals(ovi.getOviluokka()) && !on_kiintea_levike){
				table = ikkunan_tiedot(check_list, ovi, ovimallikohtaiset_lasikoot, lasikootByOvimalliId,lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat);
			}
			if(ENUMS.OVILUOKKA.PANEELIOVI.equals(ovi.getOviluokka()) || ENUMS.OVILUOKKA.PANEELIOVI.equals(oviluokka_rakenteesta)){
				table = paneelioven_tiedot(check_list, ovi, ovimallikohtaiset_lasikoot, lasikootByOvimalliId,lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat);
			}
			if(ENUMS.OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka()) || ENUMS.OVILUOKKA.PARVEKEOVI.equals(oviluokka_rakenteesta)){
				table = parvekeoven_tiedot(check_list, ovi, ovimallikohtaiset_lasikoot, lasikootByOvimalliId,lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat);
			}
			if(ENUMS.OVILUOKKA.SISAOVI.equals(ovi.getOviluokka()) || ENUMS.OVILUOKKA.SISAOVI.equals(oviluokka_rakenteesta)){
				table = sisa_oven_tiedot(check_list, ovi, ovimallikohtaiset_lasikoot, lasikootByOvimalliId,lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat);
			}
			if(ENUMS.OVILUOKKA.ULKO_OVI.equals(ovi.getOviluokka()) || ENUMS.OVILUOKKA.ULKO_OVI.equals(oviluokka_rakenteesta)){
				table = ulko_oven_tiedot(check_list, ovi, ovimallikohtaiset_lasikoot, lasikootByOvimalliId,lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat);
			}
//			if(on_kiintea_levike){
//				table = kiintean_levikkeen_tiedot(check_list, ovi, ovimallikohtaiset_lasikoot, lasikootByOvimalliId);
//			}
//	        table.addCell("");
//	        table.addCell(check_list);
			pdfdoc.add(table);
			
//			table = luo_taulukko_muille_tiedoille_ja_varusteille(0,280);
//			
//			pdfdoc.add(table);
//
//	        table.addCell("");
//	        table.addCell(check_list);
//	        pdfdoc.add(table);
			
			pdfdoc.newPage();
		}
			
			
		//VALMIS
		if(save == true){
//			TietokantaKasittely.hae_olio_nakymasta_hakusanalla("kokoonpanoluettelo_preview", TIETOKANTALUOKKA.LIITE, "LiitteetByTag", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			
			pdfdoc.close();
			url = TietokantaKasittelyCustom.liita_pdf(file);
			

			free_mem = rt.freeMemory(); 
			}
		else{
			pdfdoc.close();
			facesContext.responseComplete();
			pdfdoc = null;

			free_mem = rt.freeMemory(); 
			}

		Basics.incinerate(db);
		
	}

	catch (Exception e1) {
		// TODO Auto-generated catch block
		e1.printStackTrace();
	}
		return url;

}
	
/**
 * Tyolappu.xsp (tabletti, 7.12.2026): palauttaa oven kokoonpanotiedot samana taulukkona,
 * joka kokoonpanoluettelon PDF:aan tulostetaan oven kuvan alle (ovilevy, pinnat, taytto,
 * karmit, lasit, helat, lukkotyosto, muut, lisatiedot). PDF:aa ei muodosteta.
 * Sama logiikka kuin kokoonpanoluettelo()-metodissa, joten tabletti ja paperi pysyvat samoina.
 */
public static PdfPTable kokoonpanotiedot_taulukko(Ovi2 ovi, List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat){
	return (PdfPTable) kokoonpanotiedot_ja_mittakuva(ovi, lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat, false)[0];
}

/**
 * Tyolappu.xsp: kuten kokoonpanotiedot_taulukko(), mutta palauttaa lisäksi oven mittakuvan
 * (sama Piirto3-piirros kuin PDF:ssä: ovilehti, lasiaukot ja mitat) PNG-kuvana.
 * @return { PdfPTable taulukko, byte[] mittakuva_png }; kumpikin voi olla null
 */
public static Object[] kokoonpanotiedot_ja_mittakuva(Ovi2 ovi, List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat, boolean tee_mittakuva){
	return kokoonpanotiedot_ja_mittakuva(ovi, lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat, tee_mittakuva, hae_lasikootByOvimalliId());
}

/** Ovimallikohtaiset lasikoot ovimallin mukaan; haetaan kerran, kun käsitellään monta ovea peräkkäin. */
/**
 * Kehasaannot (asetukset_kehasaannot.xsp: uudet kehasaannot + vaihtosaannot) myos
 * kokoonpanoluetteloon ja tabletin tyolappuun (Tyolappu_luonti), samalla haulla kuin
 * kehatilauksessa (Liite_kehatilaus_EXCEL2). Haku luodaan kerran ajoa kohti: sama
 * lasirakennelista, enintaan KEHASAANTOHAKU_MS vanha, saikeittain (ThreadLocal), jottei
 * saantoja lueta joka ovelle erikseen. Virhetilanteessa null = vain vanhat saannot.
 */
private static final long KEHASAANTOHAKU_MS = 2 * 60 * 1000;
private static final ThreadLocal<Object[]> KEHASAANTOHAKU = new ThreadLocal<Object[]>();

static Kehasaannot.Haku kehasaantohaku(List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat, HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId){
	if(lasirakennetiedot_kaikki_uudet == null || lasirakennetiedot_kaikki_vanhat == null){
		return null;
	}
	try{
		long nyt = System.currentTimeMillis();
		Object[] v = KEHASAANTOHAKU.get();
		if(v != null && v[0] == lasirakennetiedot_kaikki_uudet && v[1] == lasirakennetiedot_kaikki_vanhat
				&& nyt - ((Long) v[2]).longValue() < KEHASAANTOHAKU_MS){
			return (Kehasaannot.Haku) v[3];
		}
		Kehasaannot.Haku haku = new Kehasaannot.Haku(lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat, lasikootByOvimalliId);
		KEHASAANTOHAKU.set(new Object[]{lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat, Long.valueOf(nyt), haku});
		return haku;
	}
	catch(Throwable e){
		System.out.println("kehasaantohaku: " + e);
		return null;
	}
}

public static HashMap<String, List<Tietokantaolio>> hae_lasikootByOvimalliId(){
	return TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(Asetushallinta.hae_kaikki_ovimallikohtaiset_lasikoot(), "ovimalli");
}

/** Kuten yllä, mutta lasikootByOvimalliId annetaan valmiina (hae_lasikootByOvimalliId()). */
public static Object[] kokoonpanotiedot_ja_mittakuva(Ovi2 ovi, List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat, boolean tee_mittakuva, HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId){
	return kokoonpanotiedot_ja_mittakuva(ovi, lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat, tee_mittakuva, lasikootByOvimalliId, false);
}

/**
 * Tyolappu_luonti: palauttaa { PdfPTable, mittakuva PNG (tai null), mittakuva PDF (tai null) }.
 * tee_mittakuva = piirretäänkö PNG (AWT, voi olla hidas palvelimella); tee_mittakuva_pdf = tehdäänkö
 * mittakuvasta pelkkä PDF (iText, sama kuin kokoonpanoluettelossa, ei AWT:tä).
 */
public static Object[] kokoonpanotiedot_ja_mittakuva(Ovi2 ovi, List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat, boolean tee_mittakuva, HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId, boolean tee_mittakuva_pdf){
	byte[] mittakuva = null;
	byte[] mittakuva_pdf = null;
	byte[] mittakuva_svg = null;
	boolean on_kiintea_levike = Oviluonti.on_kiintea_levike(ovi);
	Image check_list = null;
	PdfPTable table = null;

	List<Tietokantaolio> ovimallikohtaiset_lasikoot = Liite_lasitilaus_EXCEL.hae_ovimallikohtaiset_lasikoot(ovi);
	Tietokantaolio valoaukko_asetus = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(ovi.getFormID() + "kayntiovi", TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
	if(valoaukko_asetus != null){
		ovimallikohtaiset_lasikoot.clear();
		ovimallikohtaiset_lasikoot.add(valoaukko_asetus);
	}
	Liite_kehatilaus_EXCEL2.tayta_kehavalinnat(ovimallikohtaiset_lasikoot, ovi, "", kehasaantohaku(lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat, lasikootByOvimalliId));
	ovimallikohtaiset_lasikoot = Liite_lasitilaus_EXCEL.hae_lasirakenteet(lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat,"kayntiovi", ovi, ovimallikohtaiset_lasikoot, lasikootByOvimalliId);

	// mittakuva piirretään ennen taulukkoa, samassa järjestyksessä kuin PDF:ssä
	if(tee_mittakuva){
		try {
			mittakuva = mittakuva_png(ovi, ovimallikohtaiset_lasikoot);
		}
		catch(Throwable e){
			System.out.println("mittakuva_png: " + e);
		}
	}
	if(tee_mittakuva_pdf){
		try {
			mittakuva_pdf = mittakuva_pdf(ovi, ovimallikohtaiset_lasikoot);
		}
		catch(Throwable e){
			System.out.println("mittakuva_pdf: " + e);
		}
		try {
			mittakuva_svg = mittakuva_svg(ovi, ovimallikohtaiset_lasikoot);
		}
		catch(Throwable e){
			System.out.println("mittakuva_svg: " + e);
		}
	}

	OVILUOKKA oviluokka_rakenteesta = Oviluonti.oviluokka_rakenteen_perusteella(ovi);
	if(ENUMS.OVILUOKKA.MUUT.equals(ovi.getOviluokka()) && !on_kiintea_levike){
		table = ikkunan_tiedot(check_list, ovi, ovimallikohtaiset_lasikoot, lasikootByOvimalliId,lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat);
	}
	if(ENUMS.OVILUOKKA.PANEELIOVI.equals(ovi.getOviluokka()) || ENUMS.OVILUOKKA.PANEELIOVI.equals(oviluokka_rakenteesta)){
		table = paneelioven_tiedot(check_list, ovi, ovimallikohtaiset_lasikoot, lasikootByOvimalliId,lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat);
	}
	if(ENUMS.OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka()) || ENUMS.OVILUOKKA.PARVEKEOVI.equals(oviluokka_rakenteesta)){
		table = parvekeoven_tiedot(check_list, ovi, ovimallikohtaiset_lasikoot, lasikootByOvimalliId,lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat);
	}
	if(ENUMS.OVILUOKKA.SISAOVI.equals(ovi.getOviluokka()) || ENUMS.OVILUOKKA.SISAOVI.equals(oviluokka_rakenteesta)){
		table = sisa_oven_tiedot(check_list, ovi, ovimallikohtaiset_lasikoot, lasikootByOvimalliId,lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat);
	}
	if(ENUMS.OVILUOKKA.ULKO_OVI.equals(ovi.getOviluokka()) || ENUMS.OVILUOKKA.ULKO_OVI.equals(oviluokka_rakenteesta)){
		table = ulko_oven_tiedot(check_list, ovi, ovimallikohtaiset_lasikoot, lasikootByOvimalliId,lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat);
	}
	return new Object[]{ table, mittakuva, mittakuva_pdf, mittakuva_svg };
}

private static final float MITTAKUVA_LEVEYS = 700f, MITTAKUVA_KORKEUS = 480f;

/**
 * Tyolappu.xsp: oven mittakuva (Piirto3, sama piirros kuin kokoonpanoluettelossa) omana yhden sivun PDF:nä muistissa.
 * Pelkkää iTextiä, ei AWT:tä, joten tämä on yhtä kevyt kuin kokoonpanoluettelon tulostus.
 */
public static byte[] mittakuva_pdf(Ovi2 ovi, List<Tietokantaolio> ovimallikohtaiset_lasikoot) throws Exception {
	ByteArrayOutputStream pdf = new ByteArrayOutputStream();
	Document pdfdoc = new Document(new Rectangle(MITTAKUVA_LEVEYS, MITTAKUVA_KORKEUS), 0, 0, 0, 0);
	PdfWriter writer = PdfWriter.getInstance(pdfdoc, pdf);
	pdfdoc.open();
	// oven alareuna korkeudelle 100, jotta myös alapuolelle piirtyvät mitat mahtuvat
	new Piirto3(ovi, 135).piirra_ovi_muotoineen(writer.getDirectContent(), ovi, ovimallikohtaiset_lasikoot);
	pdfdoc.close();
	return pdf.toByteArray();
}

/**
 * Tyolappu.xsp: oven mittakuva (Piirto3) SVG-kuvana UTF-8-tavuina, tai null jos mitään ei piirtynyt.
 * Piirretään työlappujen luonnissa ja tallennetaan, joten työlappusivu vain näyttää sen.
 */
public static byte[] mittakuva_svg(Ovi2 ovi, List<Tietokantaolio> ovimallikohtaiset_lasikoot) throws Exception {
	SvgCanvas canvas = new SvgCanvas();
	Piirto3 piirto = new Piirto3(ovi, 135);
	piirto.piirra_ovi_muotoineen(canvas, ovi, ovimallikohtaiset_lasikoot);
	try {
		piirra_varusteet_svg(canvas, piirto, ovi, null);
	}
	catch(Throwable e){
		System.out.println("mittakuva_svg varusteet: " + e);
	}
	String svg = canvas.getSvg();
	return svg == null ? null : svg.getBytes("UTF-8");
}

/**
 * Tyolappu.xsp: ovisilmä, ovikello ja kirjeluukku (oven lisävarusteet, valinta-teksti) mittakuvaan käyntioven ovilehteen.
 * Sijainti: oven lisävarusteen apumitat (alhaalta / ylhäältä / vasemmalta) ensin, sitten Varustemitat.xsp:n
 * vakiomitat (korkeus, etäisyys lukko- tai saranapuolelta, luukun koko). Jos mittaa ei ole kummassakaan, varuste piirretään
 * likimääräiseen paikkaan keskelle ovea eikä mittaa kirjoiteta kuvaan.
 */
/**
 * Tyolappu.xsp: ovisilmä, ovikello ja kirjeluukku oven värikuvaan (mallikuva). Rivi per varuste:
 * tyyppi|korkeus (osuus oven korkeudesta alhaalta)|etäisyys lukkopuolelta (osuus leveydestä)|leveys|korkeus (luukku, osuuksina)|valinta.
 * Sijainnit samoin kuin mittakuvassa.
 */
public static List<String> varusteet_kuvaan(Ovi2 ovi){
	List<String> kuvaan = new Vector<String>();
	try {
		piirra_varusteet_svg(null, new Piirto3(ovi, 135), ovi, kuvaan);
	}
	catch(Throwable e){
		System.out.println("varusteet_kuvaan: " + e);
	}
	return kuvaan;
}

private static String osuus(double d){
	return String.format(java.util.Locale.US, "%.3f", Math.min(Math.max(d, 0), 1));
}

/** canvas null = vain varusteiden paikat listaan kuvaan (voi olla null). */
private static void piirra_varusteet_svg(SvgCanvas canvas, Piirto3 piirto, Ovi2 ovi, List<String> kuvaan){
	List<Tietokantaolio> varusteet = ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE);
	if(varusteet == null || varusteet.isEmpty()){
		return;
	}
	float[] alue = piirto.kayntioven_alue(ovi);
	float x0 = alue[0], y0 = alue[1], w = alue[2], h = alue[3], kahva = alue[4];
	double s = piirto.getMuuntosuhde();
	if(w <= 0 || h <= 0 || s <= 0){
		return;
	}
	double korkeus_mm = h / s;
	for(Tietokantaolio v : varusteet){
		String valinta = "";
		try {
			valinta = v.getDokumenttiin_kuulumattomat_kentat().get("valinta").getStringValue();
		}
		catch(Exception e){
			continue;
		}
		if(valinta == null){
			continue;
		}
		String lc = valinta.toLowerCase();
		String tyyppi = null;
		double arvio = 0;
		if(lc.contains("ovisilm") || lc.contains("silmä")){
			tyyppi = "silma";
			arvio = 1500;
		}
		else if(lc.contains("luukku") && !lc.contains("savunpoisto")){
			tyyppi = "luukku";
			arvio = 850;
		}
		else if(lc.contains("ovikello") || lc.contains("kello")){
			tyyppi = "kello";
			arvio = 1350;
		}
		if(tyyppi == null){
			continue;
		}
		String nimi = Varustemitat.nimi(tyyppi);
		double alhaalta = varusteen_mitta(v, "apumitta_korkeus_alhaalta");
		double ylhaalta = varusteen_mitta(v, "apumitta_korkeus_ylhaalta");
		double vasemmalta = varusteen_mitta(v, "apumitta_leveys");
		double vakio_korkeus = Varustemitat.mitta(tyyppi, "korkeus");
		double vakio_lukolta = Varustemitat.mitta(tyyppi, "lukolta");
		double vakio_saranalta = Varustemitat.mitta(tyyppi, "saranalta");

		double y_mm = arvio;
		String mitta = "";
		if(alhaalta > 0){
			y_mm = alhaalta;
			mitta = " " + Formatointi.format1(alhaalta);
		}
		else if(ylhaalta > 0){
			y_mm = korkeus_mm - ylhaalta;
			mitta = " ylh. " + Formatointi.format1(ylhaalta);
		}
		else if(vakio_korkeus > 0){
			y_mm = vakio_korkeus;
			mitta = " " + Formatointi.format1(vakio_korkeus);
		}
		y_mm = Math.min(Math.max(y_mm, 0), korkeus_mm);

		float x = x0 + w / 2;
		if(vasemmalta > 0 && vasemmalta * s < w){
			x = x0 + (float) (vasemmalta * s);
			mitta += ", vas. " + Formatointi.format1(vasemmalta);
		}
		else if(vakio_lukolta > 0 && vakio_lukolta * s < w && kahva != 0){
			x = kahva > 0 ? x0 + w - (float) (vakio_lukolta * s) : x0 + (float) (vakio_lukolta * s);
			mitta += ", lukolta " + Formatointi.format1(vakio_lukolta);
		}
		else if(vakio_saranalta > 0 && vakio_saranalta * s < w && kahva != 0){
			x = kahva > 0 ? x0 + (float) (vakio_saranalta * s) : x0 + w - (float) (vakio_saranalta * s);
			mitta += ", saranalta " + Formatointi.format1(vakio_saranalta);
		}
		float y = y0 + (float) (y_mm * s);
		if("luukku".equals(tyyppi)){
			double leveys_mm = Varustemitat.mitta(tyyppi, "leveys");
			double luukku_mm = Varustemitat.mitta(tyyppi, "luukun_korkeus");
			String koko = "";
			if(leveys_mm > 0 && luukku_mm > 0){
				koko = " " + Formatointi.format1(leveys_mm) + "x" + Formatointi.format1(luukku_mm);
			}
			if(leveys_mm <= 0){
				leveys_mm = 340;
			}
			if(luukku_mm <= 0){
				luukku_mm = 70;
			}
			float lw = (float) Math.min(leveys_mm * s, w * 0.9);
			if(kuvaan != null){
				kuvaan.add(tyyppi + "|" + osuus(y_mm / korkeus_mm) + "|" + osuus(lukolta_osuus(x, x0, w, kahva)) + "|" + osuus(lw / w) + "|" + osuus(luukku_mm / korkeus_mm) + "|" + valinta.replace('|', ' ').trim());
			}
			if(canvas != null) canvas.varuste_laatikko(x, y, lw, (float) (luukku_mm * s), nimi + mitta + ("".equals(koko) ? "" : ("".equals(mitta) ? koko : "," + koko)));
		}
		else {
			if(kuvaan != null){
				kuvaan.add(tyyppi + "|" + osuus(y_mm / korkeus_mm) + "|" + osuus(lukolta_osuus(x, x0, w, kahva)) + "|0|0|" + valinta.replace('|', ' ').trim());
			}
			if(canvas != null){
				if("kello".equals(tyyppi)){
					canvas.varuste_ympyra(x, y, (float) (30 * s), true, nimi + mitta);
				}
				else {
					canvas.varuste_ympyra(x, y, (float) (16 * s), false, nimi + mitta);
				}
			}
		}
	}
}

/** Varusteen keskikohdan etäisyys lukkopuolen reunasta osuutena ovilehden leveydestä (kahva tuntematon: vasemmasta reunasta). */
private static double lukolta_osuus(float x, float x0, float w, float kahva){
	return kahva > 0 ? (x0 + w - x) / w : (x - x0) / w;
}

private static double varusteen_mitta(Tietokantaolio v, String kentta){
	try {
		return v.getDokumentin_kentat().get(kentta).getDoubleValue();
	}
	catch(Exception e){
		return 0;
	}
}

/**
 * Tyolappu.xsp: tyyppihyvaksyntakilven kuvan (Image-resurssi Kilpi1...Kilpi7) nimi, sama valinta kuin
 * kokoonpanoluettelon PDF:ssa (tyyppihyvaksynta sisaltaa "Kilpi N"). "" jos kilpea ei ole.
 */
public static String kilpikuvan_nimi(Ovi2 ovi){
	String tyyppihyvaksynta = "";
	try {
		tyyppihyvaksynta = ovi.getDokumenttiin_kuulumattomat_kentat().get("tyyppihyvaksynta").getStringValue();
	}
	catch(Exception e){
		return "";
	}
	if(tyyppihyvaksynta == null){
		return "";
	}
	String lc = tyyppihyvaksynta.toLowerCase();
	String nimi = "";
	// PDF:ssa viimeinen osuma jaa paallimmaiseksi, joten sama tassa
	for(int i = 1; i <= 7; i++){
		if(lc.contains("kilpi " + i)){
			nimi = "Kilpi" + i;
		}
	}
	return nimi;
}

/**
 * Tyolappu.xsp: kätisyyskuvan (Image-resurssi) tiedostonimi, sama valinta kuin kokoonpanoluettelon PDF:ssä
 * (hae_katisyyskuva): katisyys / katisyysoikea / LPO / TJPO, sisäänaukeava + "U". "" jos kätisyyttä ei tunneta.
 */
public static String katisyyskuvan_nimi(Ovi2 ovi){
	Interface_ENUMS pariovitieto_enum = ovi.getPariovitieto();
	Interface_ENUMS katisyys_enum = ovi.getDokumenttiin_kuulumattomat_kentat().get("enum_katisyys").getEnumerointi();
	String hakusana = "";
	if(ENUMS.KATISYYS.VASEN.equals(katisyys_enum)){
		if(ENUMS.PARIOVITIETO.EI_PARIOVI.equals(pariovitieto_enum)){
			hakusana = "katisyys";
		}
		if(ENUMS.PARIOVITIETO.LEVIKE.equals(pariovitieto_enum)){
			hakusana = "katisyysLPO";
		}
		if(ENUMS.PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(pariovitieto_enum)){
			hakusana = "katisyysTJPO";
		}
	}
	if(ENUMS.KATISYYS.OIKEA.equals(katisyys_enum)){
		if(ENUMS.PARIOVITIETO.EI_PARIOVI.equals(pariovitieto_enum)){
			hakusana = "katisyysoikea";
		}
		if(ENUMS.PARIOVITIETO.LEVIKE.equals(pariovitieto_enum)){
			hakusana = "katisyysLPO2";
		}
		if(ENUMS.PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(pariovitieto_enum)){
			hakusana = "katisyysTJPO2";
		}
	}
	if("".equals(hakusana)){
		return "";
	}
	if(RAKENNE.POA_SA.equals(ovi.getRakenne()) || Ovi2.sisaanavattava_karmi(ovi)){
		hakusana = hakusana + "U";
	}
	return hakusana + ".jpg";
}

/**
 * Tyolappu.xsp: piirtää oven mittakuvan (Piirto3) omalle PDF-sivulleen muistiin, muuttaa sivun
 * kuvaksi (pdf-renderer.jar) ja rajaa tyhjän reunan pois. Palauttaa PNG:n tai null, jos mitään ei piirtynyt.
 */
public static byte[] mittakuva_png(Ovi2 ovi, List<Tietokantaolio> ovimallikohtaiset_lasikoot) throws Exception {
	final float sivun_leveys = MITTAKUVA_LEVEYS, sivun_korkeus = MITTAKUVA_KORKEUS;
	final double skaala = 2.5;

	byte[] pdf = mittakuva_pdf(ovi, ovimallikohtaiset_lasikoot);

	com.sun.pdfview.PDFFile tiedosto = new com.sun.pdfview.PDFFile(java.nio.ByteBuffer.wrap(pdf));
	com.sun.pdfview.PDFPage sivu = tiedosto.getPage(1);
	int leveys = (int) (sivun_leveys * skaala);
	int korkeus = (int) (sivun_korkeus * skaala);
	java.awt.Image piirros = sivu.getImage(leveys, korkeus,
			new java.awt.Rectangle(0, 0, (int) sivun_leveys, (int) sivun_korkeus), null, true, true);
	BufferedImage kuva = new BufferedImage(leveys, korkeus, BufferedImage.TYPE_INT_RGB);
	Graphics2D g = kuva.createGraphics();
	g.setColor(Color.WHITE);
	g.fillRect(0, 0, leveys, korkeus);
	g.drawImage(piirros, 0, 0, null);
	g.dispose();

	// rajataan piirretyn alueen mukaan
	int x0 = leveys, y0 = korkeus, x1 = -1, y1 = -1;
	for(int y = 0; y < korkeus; ++y){
		for(int x = 0; x < leveys; ++x){
			int rgb = kuva.getRGB(x, y);
			if((rgb & 0xff) < 0xe0 || ((rgb >> 8) & 0xff) < 0xe0 || ((rgb >> 16) & 0xff) < 0xe0){
				if(x < x0){ x0 = x; }
				if(x > x1){ x1 = x; }
				if(y < y0){ y0 = y; }
				if(y > y1){ y1 = y; }
			}
		}
	}
	if(x1 < 0){
		return null;
	}
	int reuna = 12;
	x0 = Math.max(0, x0 - reuna);
	y0 = Math.max(0, y0 - reuna);
	x1 = Math.min(leveys - 1, x1 + reuna);
	y1 = Math.min(korkeus - 1, y1 + reuna);
	BufferedImage rajattu = kuva.getSubimage(x0, y0, x1 - x0 + 1, y1 - y0 + 1);

	ImageIO.setUseCache(false);	// ei väliaikaistiedostoja palvelimen levylle
	ByteArrayOutputStream png = new ByteArrayOutputStream();
	ImageIO.write(rajattu, "png", png);
	return png.toByteArray();
}

/**
 * Tyolappu.xsp: oven mallikuvan (Image-resurssi) tiedostonimi, sama valinta kuin kokoonpanoluettelon
 * PDF:ssä (ovimalli + "S", levikkeet, sähköpieli, umpi-POA, kerrostaso-ovet). "" jos kuvaa ei näytetä.
 */
public static String mallikuvan_nimi(Ovi2 ovi){
	boolean on_kiintea_levike = Oviluonti.on_kiintea_levike(ovi);
	if(OVILUOKKA.MUUT.equals(ovi.getOviluokka()) && !on_kiintea_levike){
		return "";
	}
	String varikuvahaku = ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue() + "S";
	// "levike 10" ja "levike 11" tarkistetaan ennen "levike 1":tä, ensimmäinen osuma jää voimaan
	int[] levikkeet = { 10, 11, 1, 2, 3, 4, 5, 6, 7, 8, 9 };
	for(int i = 0; i < levikkeet.length; ++i){
		if(varikuvahaku.toLowerCase().contains("levike " + levikkeet[i])){
			varikuvahaku = "Levike" + levikkeet[i];
			break;
		}
	}
	if(varikuvahaku.toLowerCase().contains("s\u00e4hk\u00f6")){
		varikuvahaku = "sahkopieli";
	}
	double lasiaukkokorkeus = ovi.getDokumentin_kentat().get("lasiaukkokorkeus").getDoubleValue();
	if((RAKENNE.POA_SA.equals(ovi.getRakenne()) || RAKENNE.POA_UA.equals(ovi.getRakenne())) && lasiaukkokorkeus < 0.1){
		varikuvahaku = "UmpiS";
	}
	if(varikuvahaku.toLowerCase().contains("kerrostaso-ovi lasiaukolla") && lasiaukkokorkeus < 1500){
		varikuvahaku = "Kerrostaso-ovi lasiaukollaS";
	}
	if(varikuvahaku.toLowerCase().contains("kerrostaso-ovi lasiaukolla") && lasiaukkokorkeus > 1500){
		varikuvahaku = "Kerrostaso-ovi lasiaukolla_taysiS";
	}
	if(RAKENNE.CLT_KERROSPUUOVI.equals(ovi.getRakenne())){
		varikuvahaku = "Kerrostaso-oviS";
	}
	return varikuvahaku.replace("SA ", "") + ".jpg";
}

public static String hae_tilaussarja(List<Ovi2> tilatut_ovet) {

	//Viikon tilaus Tyolaput_viikko-sivulta: "Vk51" (Viikkotilaus)
	if(Viikkotilaus.voimassa()){
		return Viikkotilaus.tilauksen_nimi(tilatut_ovet);
	}
	//Määritetään tilaussarja
	String tilaussarja = "null";
	for(int i = 0; i < tilatut_ovet.size(); ++i){
		if(tilatut_ovet.get(i).getDokumenttiin_kuulumattomat_kentat().keySet().contains("tilaussarja")){
			tilaussarja = tilatut_ovet.get(i).getDokumenttiin_kuulumattomat_kentat().get("tilaussarja").getStringValue();
			break;
		}
	}
	return tilaussarja;
}
public static String hae_tilaussarja_tiivis(List<Ovi2> tilatut_ovet) {

	//Viikon tilaus Tyolaput_viikko-sivulta: tiedoston nimeen "vko51_2026" (Viikkotilaus)
	if(Viikkotilaus.voimassa()){
		return Viikkotilaus.tiedostonimi();
	}
	//Määritetään tilaussarja
	String tilaussarja = "null";
	for(int i = 0; i < tilatut_ovet.size(); ++i){
		if(tilatut_ovet.get(i).getDokumenttiin_kuulumattomat_kentat().keySet().contains("tilaussarja")){
			tilaussarja = tilatut_ovet.get(i).getDokumenttiin_kuulumattomat_kentat().get("tilaussarja").getStringValue();
			tilaussarja = tilaussarja.trim();
			tilaussarja.replace(" ", "-");
			break;
		}
	}
	return tilaussarja;
}

//public Image getPdfImage(PdfWriter writer){
//	Image image = null;
//	PdfReader reader;
//	try {
//		reader = new PdfReader(polku);
//		PdfImportedPage page = writer.getImportedPage(reader, 1);
//		image = Image.getInstance(page);
//	
//		java.awt.Image awtImage = image.get;
//		BufferedImage bImage= new BufferedImage(awtImage.getWidth(null), awtImage.getHeight(null), BufferedImage.TYPE_INT_RGB);
//		Graphics2D g = bImage.createGraphics();
//		g.drawImage(awtImage, 0, 0, null);
//		g.dispose();
//	
//		File outputfile = new File("saved.png");
//		ImageIO.write(bImage, "jpg", new File("code39.jpg"));
//	} catch (Exception e) {
//		// TODO Auto-generated catch block
//		e.printStackTrace();
//	}
//	
//	return image;
//}
	
//public static ByteArrayOutputStream createPDF() throws DocumentException,
//	MalformedURLException,
//	IOException {
//	Document doc = new Document();
//	ByteArrayOutputStream baosPDF = new ByteArrayOutputStream();
//	PdfWriter docWriter = null;
//	docWriter = PdfWriter.getInstance(doc, baosPDF);
//	doc.open();
//	URL imageUrl = new URL("http://www.bruinenfit.nl/images/pdf-logo.jpg");
//	com.lowagie.text.Image image = com.lowagie.text.Image.getInstance(imageUrl);
//	
//	image.scaleToFit(300,100);
//	image.setAlignment(com.lowagie.text.Image.ALIGN_CENTER);
//	doc.add(image);
//	doc.add(new Paragraph("This special PDF document was created on " +
//	new java.util.Date()));
//	
//	doc.close();
//	docWriter.close();
//	return baosPDF;
//}


private static PdfPTable ikkunan_tiedot(Image checklist, Ovi2 ovi, List<Tietokantaolio> lasikoot, HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId,List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat){
	PdfPTable table = luo_taulukko_muille_tiedoille_ja_varusteille(10, 290);
	Font font_normal_bold = new com.lowagie.text.Font(1, 10, Font.BOLD);
	PdfPCell cell = null;
	PdfPTable table2 = null;
	Font font_small = new com.lowagie.text.Font(1, 8);
	Font font_small_bold = new com.lowagie.text.Font(1, 8, Font.BOLD);
	table2 = luo_taulukko_varusteille(10, 10);
	table2.addCell(Apufunktiot.txt("Oven pinnat", font_small_bold));
	HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi, true);
	table2.addCell(Apufunktiot.txt("Pintakäsittely (up) " + varit.get("ulkovari"), font_small));
	table2.addCell(Apufunktiot.txt("Pintakäsittely (sp) " + varit.get("sisavari"), font_small));


	if(lasikoot.size() > 0){
		lasitiedot(table2, ovi, lasikoot, lasikootByOvimalliId, false,lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat);
	}
	cell = new PdfPCell(table2);
	cell.setBorder(Rectangle.NO_BORDER);
	table.addCell(cell);
	
	table2 = luo_taulukko_varusteille(10, 10);
	double karmin_paksuus = ovi.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getDoubleValue();

	double vaakalistan_pituus = 0.0;
	double pystylistan_pituus = 0.0;
	if(
		ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue().contains("EK-Sivuikkuna")
		||
		ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue().contains("EK-Yläikkuna")
	){
		vaakalistan_pituus = ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue() - 59;
		pystylistan_pituus = ovi.getDokumentin_kentat().get("ovilehden_korkeus").getDoubleValue() - 95;
	}
	if(ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue().contains("VS-Ikkuna")){
		vaakalistan_pituus = ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue() - 54;
		pystylistan_pituus = ovi.getDokumentin_kentat().get("ovilehden_korkeus").getDoubleValue() - 74;
	}
	
	String lasitus = ovi.getDokumenttiin_kuulumattomat_kentat().get("lasitus").getStringValue();
	table2.addCell(Apufunktiot.txt("Lasitus: " + lasitus, font_small));
	table2.addCell(Apufunktiot.txt("Karmisyvyys: " + Formatointi.format4(karmin_paksuus), font_small));
	table2.addCell(Apufunktiot.txt("Pystykarmin pituus: " + Formatointi.format4(Math.ceil(ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu").getDoubleValue())), font_small));
	table2.addCell(Apufunktiot.txt("Vaakakarmin pituus: " + Formatointi.format4(Math.ceil(ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu").getDoubleValue())), font_small));
	table2.addCell(Apufunktiot.txt("Listat vaaka 2kpl: " + Formatointi.format4(vaakalistan_pituus) + "mm", font_small));
	table2.addCell(Apufunktiot.txt("Listat pysty 2kpl: " + Formatointi.format4(pystylistan_pituus) + "mm", font_small));
	
	if(!"".equals(ovi.getDokumentin_kentat().get("huom").getStringValue())){
		table2.addCell(Apufunktiot.txt("Lisätiedot: " + ovi.getDokumentin_kentat().get("huom").getStringValue(), font_normal_bold));
	}
	if(!"".equals(ovi.getDokumentin_kentat().get("karmitulppa").getStringValue())){
		table2.addCell(Apufunktiot.txt("Karmitulpat: " + ovi.getDokumentin_kentat().get("karmitulppa").getStringValue(), font_normal_bold));
	}
	if(!"".equals(ovi.getDokumentin_kentat().get("omatieto").getStringValue())){
		table2.addCell(Apufunktiot.txt(ovi.getDokumentin_kentat().get("omatieto").getStringValue(), font_normal_bold));
	}
	table2.addCell(checklist);
	
	cell = new PdfPCell(table2);
	cell.setBorder(Rectangle.NO_BORDER);
	table.addCell(cell);
	return table;
}

public static HashMap<String,Double> hae_potkupellin_leveys(Ovi2 ovi){
	double ovilehden_leveys = ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue();
	double ovilehden_leveys_levikeovi = 0;
	if(PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())){
		ovilehden_leveys_levikeovi = ovi.getDokumentin_kentat().get(
				"ovilehden_leveys_levikeovi").getDoubleValue()
				- ovi.getDokumentin_kentat().get("kyntesyvyys")
						.getDoubleValue();
		if (OVILUOKKA.ULKO_OVI.equals(ovi.getOviluokka())
				|| OVILUOKKA.SISAOVI.equals(ovi.getOviluokka())) {
			ovilehden_leveys_levikeovi = ovi.getDokumentin_kentat().get(
					"ovilehden_leveys_levikeovi").getDoubleValue()
					- ovi.getDokumentin_kentat().get("kyntesyvyys")
							.getDoubleValue() + 1;
		}
	}
	if(PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())){
		ovilehden_leveys_levikeovi = 
			ovi.getDokumentin_kentat().get("ovilehden_leveys_levikeovi").getDoubleValue() - 
			ovi.getDokumentin_kentat().get("kyntesyvyys").getDoubleValue();
	}
	if (RAKENNE.VALIOVI.equals(ovi.getRakenne()) || RAKENNE.VALIOVI_DB.equals(ovi.getRakenne())) {
		if (PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())
				|| PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())) {
			ovilehden_leveys = ovi.getDokumentin_kentat().get(
					"ovilehden_leveys").getDoubleValue() - 20;
		}
	}
	
	if (PARIOVITIETO.EI_PARIOVI.equals(ovi.getPariovitieto())
			&& (RAKENNE.VALIOVI.equals(ovi.getRakenne()) || RAKENNE.VALIOVI_DB.equals(ovi.getRakenne()))) {
		ovilehden_leveys = ovilehden_leveys - 20;
	}
	double rakennekohtainen_levikevahennys = ovi.getDokumentin_kentat()
	.get("rakennekohtainen_levikevahennys").getDoubleValue();
	ovilehden_leveys_levikeovi = Math.ceil(ovilehden_leveys_levikeovi);
	if (RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())
		&& PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
		ovilehden_leveys_levikeovi += rakennekohtainen_levikevahennys;
	}
	if (RAKENNE.KERROSTASO_OVI_40.equals(ovi.getRakenne())
			&& PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
			ovilehden_leveys_levikeovi += rakennekohtainen_levikevahennys;
		}
	// Sampon lisäys
	/*if (RAKENNE.KERROSTASO_OVI_77.equals(ovi.getRakenne())
			&& PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
			ovilehden_leveys_levikeovi += rakennekohtainen_levikevahennys;
		}*/
	if (OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())
			|| RAKENNE.MASSIIVIPUURAKENNE.equals(ovi.getRakenne())) {
		if (PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())
				|| PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
			double lisalimitys = ovi.getDokumentin_kentat().get(
					"lisalimitys").getDoubleValue();
			// double kyntesyvyys =
			// ovi.getDokumentin_kentat().get("kyntesyvyys").getDoubleValue();
			ovilehden_leveys_levikeovi = ovilehden_leveys_levikeovi - lisalimitys;
		}
	}
	
	HashMap<String,Double> potkupellin_leveys = new HashMap<String,Double>();
	potkupellin_leveys.put("KAYNTIOVI_ULKO", 0.0);
	potkupellin_leveys.put("KAYNTIOVI_SISA", 0.0);
	potkupellin_leveys.put("LEVIKEOVI_ULKO", 0.0);
	potkupellin_leveys.put("LEVIKEOVI_SISA", 0.0);
	if(RAKENNE.VALIOVI.equals(ovi.getRakenne()) || RAKENNE.VALIOVI_DB.equals(ovi.getRakenne())){
		potkupellin_leveys.put("KAYNTIOVI_ULKO", ovilehden_leveys+10);
		potkupellin_leveys.put("KAYNTIOVI_SISA", ovilehden_leveys-10);
		potkupellin_leveys.put("LEVIKEOVI_ULKO", ovilehden_leveys_levikeovi-14);
		potkupellin_leveys.put("LEVIKEOVI_SISA", ovilehden_leveys_levikeovi-14);
	}
	if(RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())){
		potkupellin_leveys.put("KAYNTIOVI_ULKO", ovilehden_leveys+10);
//		potkupellin_leveys.put("KAYNTIOVI_SISA", ovilehden_leveys-30);
		potkupellin_leveys.put("KAYNTIOVI_SISA", ovilehden_leveys-40);
		potkupellin_leveys.put("LEVIKEOVI_ULKO", ovilehden_leveys_levikeovi-10);
		potkupellin_leveys.put("LEVIKEOVI_SISA", ovilehden_leveys_levikeovi-10);
	}
	if(RAKENNE.KERROSTASO_OVI_40.equals(ovi.getRakenne())){
		potkupellin_leveys.put("KAYNTIOVI_ULKO", ovilehden_leveys+5);
		potkupellin_leveys.put("KAYNTIOVI_SISA", ovilehden_leveys-20);
		potkupellin_leveys.put("LEVIKEOVI_ULKO", ovilehden_leveys_levikeovi-14);
		potkupellin_leveys.put("LEVIKEOVI_SISA", ovilehden_leveys_levikeovi-14);
	}
	/*if(RAKENNE.KERROSTASO_OVI_77.equals(ovi.getRakenne())){
		potkupellin_leveys.put("KAYNTIOVI_ULKO", ovilehden_leveys+10);
//		potkupellin_leveys.put("KAYNTIOVI_SISA", ovilehden_leveys-30);
		potkupellin_leveys.put("KAYNTIOVI_SISA", ovilehden_leveys-40);
		potkupellin_leveys.put("LEVIKEOVI_ULKO", ovilehden_leveys_levikeovi-10);
		potkupellin_leveys.put("LEVIKEOVI_SISA", ovilehden_leveys_levikeovi-10);
	}*/
	if(
			RAKENNE.ETURAKENNE.equals(ovi.getRakenne()) || 
			RAKENNE.ETURAKENNE_PALO_OVI.equals(ovi.getRakenne()) ||
			RAKENNE.BASIC_STRUCTURE.equals(ovi.getRakenne()) || 
			RAKENNE.HARMONIE63MM.equals(ovi.getRakenne()) || 
			RAKENNE.HARMONIE78MM.equals(ovi.getRakenne())
	){
		potkupellin_leveys.put("KAYNTIOVI_ULKO", ovilehden_leveys-14);
		potkupellin_leveys.put("KAYNTIOVI_SISA", ovilehden_leveys-41);
		potkupellin_leveys.put("LEVIKEOVI_ULKO", ovilehden_leveys_levikeovi-14);
		potkupellin_leveys.put("LEVIKEOVI_SISA", ovilehden_leveys_levikeovi-14);
	}
	if(RAKENNE.VAKIORAKENNE.equals(ovi.getRakenne())){
		potkupellin_leveys.put("KAYNTIOVI_ULKO", ovilehden_leveys-14);
		potkupellin_leveys.put("KAYNTIOVI_SISA", ovilehden_leveys-62);
		potkupellin_leveys.put("LEVIKEOVI_ULKO", ovilehden_leveys_levikeovi-14);
		potkupellin_leveys.put("LEVIKEOVI_SISA", ovilehden_leveys_levikeovi-26);
	}
	if(
			RAKENNE.MATALAENERGIARAKENNE2.equals(ovi.getRakenne()) || 
			RAKENNE.PASSIIVIRAKENNE.equals(ovi.getRakenne()) ||
			RAKENNE.PASSIIVI_PLUS_RAKENNE.equals(ovi.getRakenne()) || 
			RAKENNE.DESIBELIRAKENNE.equals(ovi.getRakenne()) || 
			RAKENNE.PALO_EI30.equals(ovi.getRakenne())
	){
		potkupellin_leveys.put("KAYNTIOVI_ULKO", ovilehden_leveys-14);
		potkupellin_leveys.put("KAYNTIOVI_SISA", ovilehden_leveys-62);
		potkupellin_leveys.put("LEVIKEOVI_ULKO", ovilehden_leveys_levikeovi-14);
		potkupellin_leveys.put("LEVIKEOVI_SISA", ovilehden_leveys_levikeovi-14);
	}
	if(RAKENNE.MOKKIOVIRAKENNE.equals(ovi.getRakenne())){
		potkupellin_leveys.put("KAYNTIOVI_ULKO", ovilehden_leveys-14);
		potkupellin_leveys.put("KAYNTIOVI_SISA", ovilehden_leveys-14);
		potkupellin_leveys.put("LEVIKEOVI_ULKO", ovilehden_leveys_levikeovi-14);
		potkupellin_leveys.put("LEVIKEOVI_SISA", ovilehden_leveys_levikeovi-27);
	}
	if(RAKENNE.MASSIIVIPUURAKENNE.equals(ovi.getRakenne())){
		potkupellin_leveys.put("KAYNTIOVI_ULKO", ovilehden_leveys-14);
		potkupellin_leveys.put("KAYNTIOVI_SISA", ovilehden_leveys-62);
		potkupellin_leveys.put("LEVIKEOVI_ULKO", ovilehden_leveys_levikeovi-14);
		potkupellin_leveys.put("LEVIKEOVI_SISA", ovilehden_leveys_levikeovi-14);
	}
	return potkupellin_leveys;
}
	
public static void lisaa_potkupellin_tiedot_tarvittaessa(Tietokantaolio lisavaruste, PdfPTable table2, String valinta, String valinta_lcase, Ovi2 ovi, Font font_small){
	
	
	if(!valinta_lcase.contains("potkupelti")){
		double kpl = lisavaruste.getDokumentin_kentat().get("kpl").getDoubleValue();
		String rivi = valinta + " " + Integer.toString((int) kpl) + "kpl";
		String sijainti = hae_apumittateksti(lisavaruste);
		if(!"".equals(sijainti)){
			rivi += " (" + sijainti + ")";
		}
		table2.addCell(Apufunktiot.txt(rivi, font_small));
	}
	
	
	/*if(!valinta_lcase.contains("potkupelti")){
		double kpl = lisavaruste.getDokumentin_kentat().get("kpl").getDoubleValue();
		table2.addCell(Apufunktiot.txt(valinta + " " + Integer.toString((int) kpl) + "kpl", font_small));
	}*/
	else{
		HashMap<String,Double> potkupellin_leveys = hae_potkupellin_leveys(ovi);
		double kayntiovi_ulko = potkupellin_leveys.get("KAYNTIOVI_ULKO");
		double kayntiovi_sisa = potkupellin_leveys.get("KAYNTIOVI_SISA");
		double levikeovi_ulko = potkupellin_leveys.get("LEVIKEOVI_ULKO");
		double levikeovi_sisa = potkupellin_leveys.get("LEVIKEOVI_SISA");
		
		double potkupellinkorkeus = lisavaruste.getDokumentin_kentat().get("potkupelti_korkeus").getDoubleValue();
		int potkupellin_korkeus = 190;
		if(potkupellinkorkeus > 0){
			potkupellin_korkeus = (int) potkupellinkorkeus;
		}
		if(valinta_lcase.contains("ulko")){
			table2.addCell(Apufunktiot.txt(valinta + " " + Formatointi.format1(kayntiovi_ulko) + "x" + potkupellin_korkeus + "mm " /*+ peltien_lkm + "kpl"*/, font_small));
		}

		if(valinta_lcase.contains("sisä")){
			table2.addCell(Apufunktiot.txt(valinta + " " + Formatointi.format1(kayntiovi_sisa) + "x" + potkupellin_korkeus + "mm " /*+ peltien_lkm + "kpl"*/, font_small));
		}
		
		//tarvittaessa levikkeen tieto
		if(PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())){
			if(valinta_lcase.contains("ulko")){
				table2.addCell(Apufunktiot.txt("levike: " + valinta + " " + Formatointi.format1(levikeovi_ulko) + "x" + potkupellin_korkeus + "mm " /*+ peltien_lkm + "kpl"*/, font_small));
			}

			if(valinta_lcase.contains("sisä")){
				table2.addCell(Apufunktiot.txt("levike: " + valinta + " " + Formatointi.format1(levikeovi_sisa) + "x" + potkupellin_korkeus + "mm " /*+ peltien_lkm + "kpl"*/, font_small));
			}
		}
		if(PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())){
			if(valinta_lcase.contains("ulko")){
				table2.addCell(Apufunktiot.txt("levike: " + valinta + " " + Formatointi.format1(levikeovi_ulko) + "x" + potkupellin_korkeus + "mm " /*+ peltien_lkm + "kpl"*/, font_small));
			}

			if(valinta_lcase.contains("sisä")){
				table2.addCell(Apufunktiot.txt("levike: " + valinta + " " + Formatointi.format1(levikeovi_sisa) + "x" + potkupellin_korkeus + "mm " /*+ peltien_lkm + "kpl"*/, font_small));
			}
		}
	}
}
	
public static void lisaa_potkupellin_tiedot_tarvittaessa_paneeliovi(Tietokantaolio lisavaruste, PdfPTable table2, String valinta, String valinta_lcase, Ovi2 ovi, Font font_small){
	if(!valinta_lcase.contains("potkupelti")){
		table2.addCell(Apufunktiot.txt(valinta, font_small));
	}
	else{
		HashMap<String,Double> potkupellin_leveys = hae_potkupellin_leveys(ovi);
		double kayntiovi_ulko = potkupellin_leveys.get("KAYNTIOVI_ULKO");
		double kayntiovi_sisa = potkupellin_leveys.get("KAYNTIOVI_SISA");
		double levikeovi_ulko = potkupellin_leveys.get("LEVIKEOVI_ULKO");
		double levikeovi_sisa = potkupellin_leveys.get("LEVIKEOVI_SISA");
		
		double ovilehden_leveys = ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue();
		double ovilehden_leveys_levikeovi = ovi.getDokumentin_kentat().get("ovilehden_leveys_levikeovi").getDoubleValue();
		double potkupellinkorkeus = lisavaruste.getDokumentin_kentat().get("potkupelti_korkeus").getDoubleValue();
		int potkupellin_korkeus = 190;
		if(potkupellinkorkeus > 0){
			potkupellin_korkeus = (int) potkupellinkorkeus;
		}
		if(valinta_lcase.contains("ulko")){
			table2.addCell(Apufunktiot.txt(valinta + " " + Formatointi.format1(ovilehden_leveys - 24) + "x" + potkupellin_korkeus + "mm " /*+ peltien_lkm + "kpl"*/, font_small));
		}

		if(valinta_lcase.contains("sisä")){
			table2.addCell(Apufunktiot.txt(valinta + " " + Formatointi.format1(ovilehden_leveys - 60) + "x" + potkupellin_korkeus + "mm " /*+ peltien_lkm + "kpl"*/, font_small));
		}
		
		//tarvittaessa levikkeen tieto
		if(PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())){
			if(valinta_lcase.contains("ulko")){
				table2.addCell(Apufunktiot.txt("levike: " + valinta + " " + Formatointi.format1(ovilehden_leveys_levikeovi - 36) + "x" + potkupellin_korkeus + "mm " /*+ peltien_lkm + "kpl"*/, font_small));
			}

			if(valinta_lcase.contains("sisä")){
				table2.addCell(Apufunktiot.txt("levike: " + valinta + " " + Formatointi.format1(ovilehden_leveys_levikeovi - 36) + "x" + potkupellin_korkeus + "mm " /*+ peltien_lkm + "kpl"*/, font_small));
			}
		}
		if(PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())){
			if(valinta_lcase.contains("ulko")){
				table2.addCell(Apufunktiot.txt("levike: " + valinta + " " + Formatointi.format1(ovilehden_leveys_levikeovi - 24) + "x" + potkupellin_korkeus + "mm " /*+ peltien_lkm + "kpl"*/, font_small));
			}

			if(valinta_lcase.contains("sisä")){
				table2.addCell(Apufunktiot.txt("levike: " + valinta + " " + Formatointi.format1(ovilehden_leveys_levikeovi - 24) + "x" + potkupellin_korkeus + "mm " /*+ peltien_lkm + "kpl"*/, font_small));
			}
		}
	}
}
//	
//private static void lisaa_potkupellin_tiedot_tarvittaessa_ulko_ovi(Tietokantaolio lisavaruste, PdfPTable table2, String valinta, String valinta_lcase, Ovi2 ovi, Font font_small){
//	if(!valinta_lcase.contains("potkupelti")){
//		
//		String kysykpl = lisavaruste.getDokumentin_kentat().get("kysykpl").getStringValue();
//		String kpl = "";
//		if("1".equals(kysykpl)){
//			kpl = Formatointi.format4(lisavaruste.getDokumentin_kentat().get("kpl").getDoubleValue()) + "kpl";
//		}
//		table2.addCell(Apufunktiot.txt(valinta + " " + kpl, font_small));
//	}
//	else{
//		double ovilehden_leveys = ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue();
//		double ovilehden_leveys_levikeovi = ovi.getDokumentin_kentat().get("ovilehden_leveys_levikeovi").getDoubleValue();
//		double potkupellinkorkeus = lisavaruste.getDokumentin_kentat().get("potkupelti_korkeus").getDoubleValue();
//		int potkupellin_korkeus = 190;
//		if(potkupellinkorkeus > 0){
//			potkupellin_korkeus = (int) potkupellinkorkeus;
//		}
//		if(valinta_lcase.contains("ulko")){
//			table2.addCell(Apufunktiot.txt(valinta + " " + Formatointi.format1(ovilehden_leveys - 24) + "x" + potkupellin_korkeus + "mm " /*+ peltien_lkm + "kpl"*/, font_small));
//		}
//
//		if(valinta_lcase.contains("sisä")){
//			table2.addCell(Apufunktiot.txt(valinta + " " + Formatointi.format1(ovilehden_leveys - 60) + "x" + potkupellin_korkeus + "mm "  /*+ peltien_lkm + "kpl"*/, font_small));
//		}
//		
//		//tarvittaessa levikkeen tieto
//		if(PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())){
//			if(valinta_lcase.contains("ulko")){
//				table2.addCell(Apufunktiot.txt("levike: " + valinta + " " + Formatointi.format1(ovilehden_leveys_levikeovi - 36) + "x" + potkupellin_korkeus + "mm " /*+ peltien_lkm + "kpl"*/, font_small));
//			}
//
//			if(valinta_lcase.contains("sisä")){
//				table2.addCell(Apufunktiot.txt("levike: " + valinta + " " + Formatointi.format1(ovilehden_leveys_levikeovi - 36) + "x" + potkupellin_korkeus + "mm " /*+ peltien_lkm + "kpl"*/, font_small));
//			}
//		}
//		if(PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())){
//			if(valinta_lcase.contains("ulko")){
//				table2.addCell(Apufunktiot.txt("levike: " + valinta + " " + Formatointi.format1(ovilehden_leveys_levikeovi - 24) + "x" + potkupellin_korkeus + "mm " /*+ peltien_lkm + "kpl"*/, font_small));
//			}
//
//			if(valinta_lcase.contains("sisä")){
//				table2.addCell(Apufunktiot.txt("levike: " + valinta + " " + Formatointi.format1(ovilehden_leveys_levikeovi - 24) + "x" + potkupellin_korkeus + "mm " /*+ peltien_lkm* + "kpl"*/, font_small));
//			}
//		}
//	}
//}
//
//private static void lisaa_potkupellin_tiedot_tarvittaessa_sisaovi(Tietokantaolio lisavaruste, PdfPTable table2, String valinta, String valinta_lcase, Ovi2 ovi, Font font_small){
//	if(!valinta_lcase.contains("potkupelti")){
//		
//		String kysykpl = lisavaruste.getDokumentin_kentat().get("kysykpl").getStringValue();
//		String kpl = "";
//		if("1".equals(kysykpl)){
//			kpl = Formatointi.format4(lisavaruste.getDokumentin_kentat().get("kpl").getDoubleValue()) + "kpl";
//		}
//		table2.addCell(Apufunktiot.txt(valinta + " " + kpl, font_small));
//	}
//	else{
//		double huuli = ovi.getDokumentin_kentat().get("huuli_vaaka").getDoubleValue();
//		double ovilehden_leveys = ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue();
//		double ovilehden_leveys_levikeovi = ovi.getDokumentin_kentat().get("ovilehden_leveys_levikeovi").getDoubleValue();
//		double potkupellinkorkeus = lisavaruste.getDokumentin_kentat().get("potkupelti_korkeus").getDoubleValue();
//		int potkupellin_korkeus = 190;
//		if(potkupellinkorkeus > 0){
//			potkupellin_korkeus = (int) potkupellinkorkeus;
//		}
//		if(RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())){
//			ovilehden_leveys = ovilehden_leveys - huuli;
//			ovilehden_leveys_levikeovi = ovilehden_leveys_levikeovi - huuli;
//		}
//		if(valinta_lcase.contains("ulko")){
//			table2.addCell(Apufunktiot.txt(valinta + " " + Formatointi.format1(ovilehden_leveys - 24) + "x" + potkupellin_korkeus + "mm " /*+ peltien_lkm + "kpl"*/, font_small));
//		}
//
//		if(valinta_lcase.contains("sisä")){
//			table2.addCell(Apufunktiot.txt(valinta + " " + Formatointi.format1(ovilehden_leveys - 60) + "x" + potkupellin_korkeus + "mm "  /*+ peltien_lkm + "kpl"*/, font_small));
//		}
//		
//		//tarvittaessa levikkeen tieto
//		if(PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())){
//			if(valinta_lcase.contains("ulko")){
//				table2.addCell(Apufunktiot.txt("levike: " + valinta + " " + Formatointi.format1(ovilehden_leveys_levikeovi - 36) + "x" + potkupellin_korkeus + "mm " /*+ peltien_lkm + "kpl"*/, font_small));
//			}
//
//			if(valinta_lcase.contains("sisä")){
//				table2.addCell(Apufunktiot.txt("levike: " + valinta + " " + Formatointi.format1(ovilehden_leveys_levikeovi - 36) + "x" + potkupellin_korkeus + "mm " /*+ peltien_lkm + "kpl"*/, font_small));
//			}
//		}
//		if(PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())){
//			if(valinta_lcase.contains("ulko")){
//				table2.addCell(Apufunktiot.txt("levike: " + valinta + " " + Formatointi.format1(ovilehden_leveys_levikeovi - 24) + "x" + potkupellin_korkeus + "mm " /*+ peltien_lkm + "kpl"*/, font_small));
//			}
//
//			if(valinta_lcase.contains("sisä")){
//				table2.addCell(Apufunktiot.txt("levike: " + valinta + " " + Formatointi.format1(ovilehden_leveys_levikeovi - 24) + "x" + potkupellin_korkeus + "mm " /*+ peltien_lkm* + "kpl"*/, font_small));
//			}
//		}
//	}
//}


	private static String hae_apumittateksti(Tietokantaolio lisavaruste){
		double ylhaalta = lisavaruste.getDokumentin_kentat().get("apumitta_korkeus_ylhaalta").getDoubleValue();
		double alhaalta = lisavaruste.getDokumentin_kentat().get("apumitta_korkeus_alhaalta").getDoubleValue();
		double leveys   = lisavaruste.getDokumentin_kentat().get("apumitta_leveys").getDoubleValue();
		String teksti = "";
		if(ylhaalta > 0){
			teksti += "ylhäältä " + Formatointi.format1(ylhaalta) + "mm";
		}
		if(alhaalta > 0){
			if(!"".equals(teksti)){ teksti += ", "; }
			teksti += "alhaalta " + Formatointi.format1(alhaalta) + "mm";
		}
		if(leveys > 0){
			if(!"".equals(teksti)){ teksti += ", "; }
			teksti += "vasemmalta " + Formatointi.format1(leveys) + "mm";
		}
		return teksti;
	}

	private static PdfPTable paneelioven_tiedot(Image checklist, Ovi2 ovi, List<Tietokantaolio> lasikoot, HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId,List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat){
		PdfPTable table = luo_taulukko_muille_tiedoille_ja_varusteille(10, 290);
		Font font_normal_bold = new com.lowagie.text.Font(1, 10, Font.BOLD);
		PdfPCell cell = null;
		PdfPTable table2 = null;
		Font font_small = new com.lowagie.text.Font(1, 8);
		Font font_small_bold = new com.lowagie.text.Font(1, 8, Font.BOLD);
		table2 = luo_taulukko_varusteille(10, 10);
		table2.addCell(Apufunktiot.txt("Oven pinnat", font_small_bold));
		HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi, true);
		table2.addCell(Apufunktiot.txt("Pintakäsittely (up) " + varit.get("ulkovari"), font_small));
		table2.addCell(Apufunktiot.txt("Pintakäsittely (sp) " + varit.get("sisavari"), font_small));
		String viilutieto = Apufunktiot.viilutieto(ovi);
		if(!"".equals(viilutieto)){
			table2.addCell(Apufunktiot.txt(viilutieto, font_small));
		}

		table2.addCell(Apufunktiot.txt("Panelonti (up) " + ovi.getDokumenttiin_kuulumattomat_kentat().get("paneeli").getStringValue(), font_small));
		table2.addCell(Apufunktiot.txt("Panelonti (sp) " + ovi.getDokumenttiin_kuulumattomat_kentat().get("paneeli2").getStringValue(), font_small));
		table2.addCell(Apufunktiot.txt("", font_small));
		table2.addCell(Apufunktiot.txt("Oven täyte", font_small_bold));
		table2.addCell(Apufunktiot.txt(ovi.getDokumentin_kentat().get("eriste").getStringValue(), font_small));
		table2.addCell(Apufunktiot.txt("", font_small));
		table2.addCell(Apufunktiot.txt("Karmit", font_small_bold));

		table2.addCell(Apufunktiot.txt(ovi.hae_karmitieto_kokoonpanolappu(), font_small));
		table2.addCell(Apufunktiot.txt(ovi.hae_kynnystieto_kokoonpanolappu(), font_small));
		table2.addCell(Apufunktiot.txt("", font_small));

		if(lasikoot.size() > 0){
			lasitiedot(table2, ovi, lasikoot, lasikootByOvimalliId, true,lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat);
		}
		cell = new PdfPCell(table2);
		cell.setBorder(Rectangle.NO_BORDER);
		table.addCell(cell);
		
		table2 = luo_taulukko_varusteille(10, 10);

		
		//lukkotyöstötiedot
		boolean on_kiintea_levike = Oviluonti.on_kiintea_levike(ovi);
		if(!on_kiintea_levike){
			
		
		tayta_lukkotyostotiedot(ovi, table2, font_small_bold, font_small);

		table2.addCell(Apufunktiot.txt("Muut", font_small_bold));
		
		String sarjoitus = ovi.getDokumenttiin_kuulumattomat_kentat().get("sarjoitus").getStringValue();
		if(!"".equals(sarjoitus)){
			table2.addCell(Apufunktiot.txt("Sarjoitus: " + sarjoitus, font_small));
		}
		
		String tyyppihyvaksynta = ovi.getDokumenttiin_kuulumattomat_kentat().get("tyyppihyvaksynta").getStringValue();
		if(!"".equals(tyyppihyvaksynta)){
			table2.addCell(Apufunktiot.txt("Tyyppihyväksyntä: " + tyyppihyvaksynta, font_small));
		}
		for(Tietokantaolio lisavaruste: ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE)){
			String valinta = lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("valinta").getStringValue();
			String valinta_lcase = valinta.toLowerCase();
//			lisaa_potkupellin_tiedot_tarvittaessa_paneeliovi(lisavaruste, table2,valinta,valinta_lcase,ovi,font_small);
			lisaa_potkupellin_tiedot_tarvittaessa(lisavaruste, table2,valinta,valinta_lcase,ovi,font_small);
			
		}
			
		}
		table2.addCell(Apufunktiot.txt("", font_small));

		if(!"".equals(ovi.getDokumentin_kentat().get("huom").getStringValue())){
			table2.addCell(Apufunktiot.txt("Lisätiedot: " + ovi.getDokumentin_kentat().get("huom").getStringValue(), font_normal_bold));
		}
		if(!"".equals(ovi.getDokumentin_kentat().get("karmitulppa").getStringValue())){
			table2.addCell(Apufunktiot.txt("Karmitulpat: " + ovi.getDokumentin_kentat().get("karmitulppa").getStringValue(), font_normal_bold));
		}
		if(!"".equals(ovi.getDokumentin_kentat().get("omatieto").getStringValue())){
			table2.addCell(Apufunktiot.txt(ovi.getDokumentin_kentat().get("omatieto").getStringValue(), font_normal_bold));
		}
	/*	if(!"".equals(ovi.getDokumenttiin_kuulumattomat_kentat().get("palotiiviste").getStringValue())){
			table2.addCell(Apufunktiot.txt(ovi.getDokumenttiin_kuulumattomat_kentat().get("palotiiviste").getStringValue(), font_normal_bold));
		}*/
		table2.addCell(checklist);
		
		cell = new PdfPCell(table2);
		cell.setBorder(Rectangle.NO_BORDER);
		table.addCell(cell);
		return table;
	}


	private static PdfPTable sisa_oven_tiedot(Image checklist, Ovi2 ovi, List<Tietokantaolio> lasikoot, HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId,List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat){
		PdfPTable table = luo_taulukko_muille_tiedoille_ja_varusteille(10, 290);
		Font font_normal_bold = new com.lowagie.text.Font(1, 10, Font.BOLD);
		PdfPCell cell = null;
		PdfPTable table2 = null;
		Font font_small = new com.lowagie.text.Font(1, 8);
		Font font_small_bold = new com.lowagie.text.Font(1, 8, Font.BOLD);
		table2 = luo_taulukko_varusteille(10, 10);
			
		double pintalevyn_leveys = ovi.getDokumentin_kentat().get("pintalevyn_leveys").getDoubleValue();
		double pintalevyn_leveys_levikeovi = ovi.getDokumentin_kentat().get("pintalevyn_leveys_levikeovi").getDoubleValue();
		double pintalevyn_korkeus = ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu").getDoubleValue();
		boolean on_kiintea_levike = Oviluonti.on_kiintea_levike(ovi);
		if(Oviluonti.on_sahkopieli(ovi)){
			pintalevyn_korkeus += ovi.getDokumentin_kentat().get("pintalevyn_korkeuslisays").getDoubleValue();
		}
		
		if(ENUMS.PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto()) || ENUMS.PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())){
			table2.addCell(Apufunktiot.txt("Ovilevyaihio, käyntiovi", font_small_bold));
			table2.addCell(Apufunktiot.txt("Koko: " + Formatointi.format4(pintalevyn_leveys) + "x" + Formatointi.format4(pintalevyn_korkeus), font_small));

			if(RAKENNE.CLT_KERROSPUUOVI.equals(ovi.getRakenne())){
				table2.addCell(Apufunktiot.txt("CLT 50mm", font_small));
			}
			else{
				table2.addCell(Apufunktiot.txt("Pintalevyt: " + Apufunktiot.pintavari(ovi), font_small));
			}
			table2.addCell(Apufunktiot.txt("Ovilevyaihio, levikeovi", font_small_bold));
			table2.addCell(Apufunktiot.txt("Koko: " + Formatointi.format4(pintalevyn_leveys_levikeovi) + "x" + Formatointi.format4(pintalevyn_korkeus), font_small));
			if(RAKENNE.CLT_KERROSPUUOVI.equals(ovi.getRakenne())){
				table2.addCell(Apufunktiot.txt("CLT 50mm", font_small));
			}
			else{
				table2.addCell(Apufunktiot.txt("Pintalevyt: " + Apufunktiot.pintavari(ovi), font_small));
			}
		}
		else{
			if(Oviluonti.on_sahkopieli(ovi)){
				table2.addCell(Apufunktiot.txt("Levyt", font_small_bold));
			}
			else{
				table2.addCell(Apufunktiot.txt("Ovilevyaihio", font_small_bold));
			}
			table2.addCell(Apufunktiot.txt("Koko: " + Formatointi.format4(pintalevyn_leveys) + "x" + Formatointi.format4(pintalevyn_korkeus), font_small));
			if(RAKENNE.CLT_KERROSPUUOVI.equals(ovi.getRakenne())){
				table2.addCell(Apufunktiot.txt("CLT 50mm", font_small));
			}
			else{
				table2.addCell(Apufunktiot.txt("Pintalevyt: " + Apufunktiot.pintavari(ovi), font_small));
			}
		}
		
		table2.addCell(Apufunktiot.txt("", font_small));
		table2.addCell(Apufunktiot.txt("Oven pinnat", font_small_bold));

		HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi, true);
		table2.addCell(Apufunktiot.txt("Pintakäsittely (up) " + varit.get("ulkovari"), font_small));
		table2.addCell(Apufunktiot.txt("Pintakäsittely (sp) " + varit.get("sisavari"), font_small));
		

		String ovireuna = ovi.getDokumenttiin_kuulumattomat_kentat().get("ovireuna").getStringValue();
		String ovireuna_pinta = ovi.getDokumenttiin_kuulumattomat_kentat().get("ovireuna_pinta").getStringValue();
		String ovireuna_vari = ovi.getDokumentin_kentat().get("ovireuna_vari").getStringValue();
		if(!"".equals(ovireuna)){
			table2.addCell(Apufunktiot.txt("Oven reuna: " + ovireuna + " " + ovireuna_pinta + " " + ovireuna_vari, font_small));
		}
		
		
		
		
		
		String viilutieto = Apufunktiot.viilutieto(ovi);
		if(!"".equals(viilutieto)){
			table2.addCell(Apufunktiot.txt(viilutieto, font_small));
		}
		
		table2.addCell(Apufunktiot.txt("", font_small));
		
		if(!RAKENNE.CLT_KERROSPUUOVI.equals(ovi.getRakenne())){
			table2.addCell(Apufunktiot.txt("Oven täyte", font_small_bold));
			String eriste = ovi.getDokumentin_kentat().get("eriste").getStringValue();
			if(Oviluonti.on_sahkopieli(ovi)){
				eriste = eriste + " " + Liite_levyluettelo_EXCEL.eristeen_koko_sahkopieli(ovi);
			}
			table2.addCell(Apufunktiot.txt(eriste, font_small));
			table2.addCell(Apufunktiot.txt("", font_small));
		}
		table2.addCell(Apufunktiot.txt("Karmit", font_small_bold));
		table2.addCell(Apufunktiot.txt(ovi.hae_karmitieto_kokoonpanolappu(), font_small));
		table2.addCell(Apufunktiot.txt("(" + Liite_karmitilaus_EXCEL.karmityyppi(ovi) + ")", font_small));
		table2.addCell(Apufunktiot.txt(ovi.hae_kynnystieto_kokoonpanolappu(), font_small));
		table2.addCell(Apufunktiot.txt("", font_small));

		if(lasikoot.size() > 0){
			lasitiedot(table2, ovi, lasikoot, lasikootByOvimalliId, true,lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat);
		}
		
		table2.addCell(Apufunktiot.txt("", font_small));
		table2.addCell(checklist);
		cell = new PdfPCell(table2);
		cell.setBorder(Rectangle.NO_BORDER);
		table.addCell(cell);
		
		table2 = luo_taulukko_varusteille(10, 10);
		
		//lukkotyöstötiedot
		if(!on_kiintea_levike){
		tayta_lukkotyostotiedot_sisaovi(ovi, table2, font_small_bold, font_small);
		
		table2.addCell(Apufunktiot.txt("Muut", font_small_bold));

		String sarjoitus = ovi.getDokumenttiin_kuulumattomat_kentat().get("sarjoitus").getStringValue();
		if(!"".equals(sarjoitus)){
			table2.addCell(Apufunktiot.txt("Sarjoitus: " + sarjoitus, font_small));
		}
		
		String tyyppihyvaksynta2 = ovi.getDokumenttiin_kuulumattomat_kentat().get("tyyppihyvaksynta").getStringValue();
		String tyyppihyvaksynta = tyyppihyvaksynta2.replace("Kilpi 1","").replace("Kilpi 2","").replace("Kilpi 3","").replace("Kilpi 4","").replace("Kilpi 5","").replace("Kilpi 6","").replace("Kilpi 7","").replace("-tyyppihyväksytty","").replace("(","").replace(")","").replace(" ","");
		if(!"".equals(tyyppihyvaksynta2)){
			table2.addCell(Apufunktiot.txt("Tyyppihyväksyntä: " + tyyppihyvaksynta, font_small));
		}

//		System.out.println("sisäoven lisävarusteet");
		for(Tietokantaolio lisavaruste: ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE)){
			String valinta = lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("valinta").getStringValue();
//			System.out.println("valinta: " + valinta);
			String valinta_lcase = valinta.toLowerCase();
//			lisaa_potkupellin_tiedot_tarvittaessa_sisaovi(lisavaruste, table2,valinta,valinta_lcase,ovi,font_small);
			lisaa_potkupellin_tiedot_tarvittaessa(lisavaruste, table2,valinta,valinta_lcase,ovi,font_small);
			
		}
		
		table2.addCell(Apufunktiot.txt("", font_small));
		}
		if(!"".equals(ovi.getDokumentin_kentat().get("huom").getStringValue())){
			table2.addCell(Apufunktiot.txt("Lisätiedot: " + ovi.getDokumentin_kentat().get("huom").getStringValue(), font_normal_bold));
		}
		if(!"".equals(ovi.getDokumentin_kentat().get("karmitulppa").getStringValue())){
			table2.addCell(Apufunktiot.txt("Karmitulpat: " + ovi.getDokumentin_kentat().get("karmitulppa").getStringValue(), font_normal_bold));
		}
		if(!"".equals(ovi.getDokumentin_kentat().get("omatieto").getStringValue())){
			table2.addCell(Apufunktiot.txt(ovi.getDokumentin_kentat().get("omatieto").getStringValue(), font_normal_bold));
		}
	/*	if(!"".equals(ovi.getDokumenttiin_kuulumattomat_kentat().get("palotiiviste").getStringValue())){
			table2.addCell(Apufunktiot.txt(ovi.getDokumenttiin_kuulumattomat_kentat().get("palotiiviste").getStringValue(), font_normal_bold));
		}*/
		
		cell = new PdfPCell(table2);
		cell.setBorder(Rectangle.NO_BORDER);
		table.addCell(cell);
		return table;
	}
	
	private static PdfPTable ulko_oven_tiedot(Image checklist, Ovi2 ovi, List<Tietokantaolio> lasikoot, HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId,List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat){
		PdfPTable table = luo_taulukko_muille_tiedoille_ja_varusteille(10, 260);
		Font font_normal_bold = new com.lowagie.text.Font(1, 10, Font.BOLD);
		PdfPCell cell = null;
		PdfPTable table2 = null;
		Font font_small = new com.lowagie.text.Font(1, 8);
		Font font_small_bold = new com.lowagie.text.Font(1, 8, Font.BOLD);
		table2 = luo_taulukko_varusteille(10, 10);
		double pintalevyn_vahvuus = ovi.getDokumentin_kentat().get("pintalevyn_vahvuus").getDoubleValue();
		double pintalevyn_korkeus = ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu").getDoubleValue();
		boolean on_kiintea_levike = Oviluonti.on_kiintea_levike(ovi);
		double pintalevyn_korkeuslisays = ovi.getDokumentin_kentat().get("pintalevyn_korkeuslisays").getDoubleValue();
		if(Oviluonti.on_sahkopieli(ovi)){
			pintalevyn_korkeus += pintalevyn_korkeuslisays;
		}
		if(ENUMS.PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto()) || ENUMS.PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())){
			table2.addCell(Apufunktiot.txt("Ovilevyaihio, käyntiovi", font_small_bold));
			table2.addCell(Apufunktiot.txt("Koko: " + Formatointi.format4(ovi.getDokumentin_kentat().get("pintalevyn_leveys").getDoubleValue()) + "x" + Formatointi.format4(pintalevyn_korkeus), font_small));

			table2.addCell(Apufunktiot.txt("Pintalevyt: " + Apufunktiot.pintavari(ovi), font_small));
			table2.addCell(Apufunktiot.txt("Ovilevyaihio, levikeovi", font_small_bold));
			table2.addCell(Apufunktiot.txt("Koko: " + Formatointi.format4(ovi.getDokumentin_kentat().get("pintalevyn_leveys_levikeovi").getDoubleValue()) + "x" + Formatointi.format4(pintalevyn_korkeus), font_small));

			table2.addCell(Apufunktiot.txt("Pintalevyt: " + Apufunktiot.pintavari(ovi), font_small));
			table2.addCell(Apufunktiot.txt("Pintalevyn vahvuus: " + Formatointi.format4(pintalevyn_vahvuus) + "mm", font_small));
		}
		else{
			if(Oviluonti.on_sahkopieli(ovi)){
				table2.addCell(Apufunktiot.txt("Levyt", font_small_bold));
			}
			else{
				table2.addCell(Apufunktiot.txt("Ovilevyaihio", font_small_bold));
			}
			table2.addCell(Apufunktiot.txt("Koko: " + Formatointi.format4(ovi.getDokumentin_kentat().get("pintalevyn_leveys").getDoubleValue()) + "x" + Formatointi.format4(pintalevyn_korkeus), font_small));

			table2.addCell(Apufunktiot.txt("Pintalevyt: " + Apufunktiot.pintavari(ovi), font_small));
			table2.addCell(Apufunktiot.txt("Pintalevyn vahvuus: " + Formatointi.format4(pintalevyn_vahvuus) + "mm", font_small));
		}
		
		table2.addCell(Apufunktiot.txt("", font_small));
		table2.addCell(Apufunktiot.txt("Oven pinnat", font_small_bold));

		HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi, true);
		table2.addCell(Apufunktiot.txt("Pintakäsittely (up) " + varit.get("ulkovari"), font_small));
		table2.addCell(Apufunktiot.txt("Pintakäsittely (sp) " + varit.get("sisavari"), font_small));
		String viilutieto = Apufunktiot.viilutieto(ovi);
		if(!"".equals(viilutieto)){
			table2.addCell(Apufunktiot.txt(viilutieto, font_small));
		}
		
		table2.addCell(Apufunktiot.txt("", font_small));
		table2.addCell(Apufunktiot.txt("Oven täyte", font_small_bold));


		String eriste = ovi.getDokumentin_kentat().get("eriste").getStringValue();
		if(Oviluonti.on_sahkopieli(ovi)){
			eriste = eriste + " " + Liite_levyluettelo_EXCEL.eristeen_koko_sahkopieli(ovi);
		}
		table2.addCell(Apufunktiot.txt(eriste, font_small));
		table2.addCell(Apufunktiot.txt("", font_small));
		table2.addCell(Apufunktiot.txt("Karmit", font_small_bold));
		String karmisyvyys = ovi.getDokumentin_kentat().get("karmisyvyys").getStringValue();
//		if(karmisyvyys.toLowerCase().contains("erikois")){
//			table2.addCell(Apufunktiot.txt("Karmi " + Formatointi.format1(ovi.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getDoubleValue()) + "mm, Pystypuun korkeus: " + Formatointi.format1(ovi.getDokumentin_kentat().get("karmin_pituus_pysty").getDoubleValue()), font_small_bold));
//		}
//		else{
//			table2.addCell(Apufunktiot.txt("Karmi " + Formatointi.format1(ovi.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getDoubleValue()) + "mm, Pystypuun korkeus: " + Formatointi.format1(ovi.getDokumentin_kentat().get("karmin_pituus_pysty").getDoubleValue()), font_small));
//		}
		table2.addCell(Apufunktiot.txt(ovi.hae_karmitieto_kokoonpanolappu(), font_small));
		table2.addCell(Apufunktiot.txt(ovi.hae_kynnystieto_kokoonpanolappu(), font_small));
		table2.addCell(Apufunktiot.txt("", font_small));

//		if(lasikoot.size() > 0){
			lasitiedot(table2, ovi, lasikoot, lasikootByOvimalliId, true,lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat);
//		}
		
		table2.addCell(Apufunktiot.txt("", font_small));
		table2.addCell(checklist);
		cell = new PdfPCell(table2);
		cell.setBorder(Rectangle.NO_BORDER);
		table.addCell(cell);
		
		table2 = luo_taulukko_varusteille(10, 10);
		
		//lukkotyöstötiedot
		if(!on_kiintea_levike){
		tayta_lukkotyostotiedot(ovi, table2, font_small_bold, font_small);
		
		table2.addCell(Apufunktiot.txt("Muut", font_small_bold));

		String sarjoitus = ovi.getDokumenttiin_kuulumattomat_kentat().get("sarjoitus").getStringValue();
		if(!"".equals(sarjoitus)){
			table2.addCell(Apufunktiot.txt("Sarjoitus: " + sarjoitus, font_small));
		}
		
		
		String tyyppihyvaksynta = ovi.getDokumenttiin_kuulumattomat_kentat().get("tyyppihyvaksynta").getStringValue();
		if(!"".equals(tyyppihyvaksynta)){
			table2.addCell(Apufunktiot.txt("Tyyppihyväksyntä: " + tyyppihyvaksynta, font_small));
		}
		
		for(Tietokantaolio lisavaruste: ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE)){
			String valinta = lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("valinta").getStringValue();

				String valinta_lcase = valinta.toLowerCase();
//				lisaa_potkupellin_tiedot_tarvittaessa_ulko_ovi(lisavaruste, table2,valinta,valinta_lcase,ovi,font_small);
				lisaa_potkupellin_tiedot_tarvittaessa(lisavaruste, table2,valinta,valinta_lcase,ovi,font_small);
				
		}
		table2.addCell(Apufunktiot.txt("", font_small));
		}
		if(!"".equals(ovi.getDokumentin_kentat().get("huom").getStringValue())){
			table2.addCell(Apufunktiot.txt("Lisätiedot: " + ovi.getDokumentin_kentat().get("huom").getStringValue(), font_normal_bold));
		}
		if(!"".equals(ovi.getDokumentin_kentat().get("karmitulppa").getStringValue())){
			table2.addCell(Apufunktiot.txt("Karmitulpat: " + ovi.getDokumentin_kentat().get("karmitulppa").getStringValue(), font_normal_bold));
		}
		if(!"".equals(ovi.getDokumentin_kentat().get("omatieto").getStringValue())){
			table2.addCell(Apufunktiot.txt(ovi.getDokumentin_kentat().get("omatieto").getStringValue(), font_normal_bold));
		}
		/*if(!"".equals(ovi.getDokumenttiin_kuulumattomat_kentat().get("palotiiviste").getStringValue())){
			table2.addCell(Apufunktiot.txt(ovi.getDokumenttiin_kuulumattomat_kentat().get("palotiiviste").getStringValue(), font_normal_bold));
		}*/
		
		cell = new PdfPCell(table2);
		cell.setBorder(Rectangle.NO_BORDER);
		table.addCell(cell);
		return table;
	}
	

	private static PdfPTable parvekeoven_tiedot(Image checklist, Ovi2 ovi, List<Tietokantaolio> lasikoot, HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId,List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat){
		PdfPTable table = luo_taulukko_muille_tiedoille_ja_varusteille(10, 260);
		Font font_normal_bold = new com.lowagie.text.Font(1, 10, Font.BOLD);
		PdfPCell cell = null;
		PdfPTable table2 = null;
		Font font_small = new com.lowagie.text.Font(1, 8);
		Font font_small_bold = new com.lowagie.text.Font(1, 8, Font.BOLD);
//		Font font_super_small = new com.lowagie.text.Font(1, 7);
		table2 = luo_taulukko_varusteille(0, 0);

		HashMap<String, List<Alumiinilevy>> alumiinit = Alumiinlaskuri.hae_alumiinit(ovi, false);
		if(!RAKENNE.KYTKETTY.equals(ovi.getRakenne())){
			table2.addCell(Apufunktiot.txt("Alumiinit, karmi", font_small_bold));
			for(Alumiinilevy muoto: alumiinit.get("kayntiovi")){
				if(muoto.getTyyppi().toLowerCase().contains("karmi")){
					String leveys = Formatointi.format1(muoto.getLeveys());
					String korkeus = Formatointi.format1(muoto.getKorkeus());
					String kpl = Formatointi.format1(muoto.getKpl()) + "kpl";
					table2.addCell(Apufunktiot.txt(/*"SP,UP " + */muoto.getTyyppi() + ": " + leveys + "x" + korkeus + ", " + kpl, font_small));	
				}
			}
		}
		
		String kayntioven_eriste = "";
		String levikeoven_eriste = "";
		String sp_pintalevy_kayntiovi_mitat = "";
		String sp_pintalevy_levikeovi_mitat = "";
		
		if(RAKENNE.KYTKETTY.equals(ovi.getRakenne())){
			if(!TAYSLASINEN.KYLLA.equals(ovi.getTayslasinen())){


				double leveys = 0;
				double korkeus = 0;
				
				HashMap<String, Double> lasikoot_kytketty = Liite_lasitilaus_EXCEL.kytketyn_lasikoot(ovi);
				Double eriste_leveys = lasikoot_kytketty.get("ERISTE_LEVEYS");
				Double eriste_korkeus = lasikoot_kytketty.get("ERISTE_KORKEUS");
				if(eriste_leveys != null){
					leveys = eriste_leveys;
				}
				if(eriste_korkeus != null){
					korkeus = eriste_korkeus;
				}
				
				kayntioven_eriste = "Eriste: uretaanilevy: " + Formatointi.format4(leveys) + "x" + Formatointi.format4(korkeus) + ", 1 kpl";
			}
		}

		if(!RAKENNE.KYTKETTY.equals(ovi.getRakenne())){
			double lasiaukkokorkeus = ovi.getDokumentin_kentat().get("lasiaukkokorkeus").getDoubleValue();
			table2.addCell(Apufunktiot.txt("", font_small));
			table2.addCell(Apufunktiot.txt("Alumiinit, käyntiovi", font_small_bold));
			for(Alumiinilevy muoto: alumiinit.get("kayntiovi")){
				if(!muoto.getTyyppi().toLowerCase().contains("karmi")){
					String leveys = Formatointi.format1(muoto.getLeveys());
					String korkeus = Formatointi.format1(muoto.getKorkeus());
					String kpl = Formatointi.format1(muoto.getKpl()) + "kpl";
					if(Alumiinilevy.UMPIOSAN_PELTI.equals(muoto.getTyyppi())){
						sp_pintalevy_kayntiovi_mitat = leveys + "x" + korkeus + ", " + kpl;
						//umpiovelle 2 levyä
//						if(lasiaukkokorkeus < 0.1){
//							sp_pintalevy_kayntiovi_mitat = leveys + "x" + korkeus + ", 2kpl";
//						}
					}
					if(muoto.getTyyppi().toLowerCase().contains("eriste")){
						kayntioven_eriste = "Käyntiovi: " + muoto.getTyyppi() + ": " + leveys + "x" + korkeus + ", " + kpl;
						//umpiovelle 2 levyä
//						if(lasiaukkokorkeus < 0.1){
//							kayntioven_eriste = "Käyntiovi: " + muoto.getTyyppi() + ": " + leveys + "x" + korkeus + ", 2kpl";
//						}
					}
					else{
						table2.addCell(Apufunktiot.txt(/*"SP,UP " + */muoto.getTyyppi() + ": " + leveys + "x" + korkeus + ", " + kpl, font_small));	
					}
				}
			}
	
			if(alumiinit.get("levikeovi").size() > 0){
				table2.addCell(Apufunktiot.txt("", font_small));
				table2.addCell(Apufunktiot.txt("Alumiinit, levikeovi", font_small_bold));
				for(Alumiinilevy muoto: alumiinit.get("levikeovi")){
					if(!muoto.getTyyppi().toLowerCase().contains("karmi")){
						String leveys = Formatointi.format1(muoto.getLeveys());
						String korkeus = Formatointi.format1(muoto.getKorkeus());
						String kpl = Formatointi.format1(muoto.getKpl()) + "kpl";
						if(Alumiinilevy.UMPIOSAN_PELTI.equals(muoto.getTyyppi())){
							sp_pintalevy_levikeovi_mitat = leveys + "x" + korkeus + ", " + kpl;
							//umpiovelle 2 levyä
//							if(lasiaukkokorkeus < 0.1){
//								sp_pintalevy_levikeovi_mitat = leveys + "x" + korkeus + ", 2kpl";
//							}
						}
						if(muoto.getTyyppi().toLowerCase().contains("eriste")){
							levikeoven_eriste = "Levikeovi: " + muoto.getTyyppi() + ": " + leveys + "x" + korkeus + ", " + kpl;
							//umpiovelle 2 levyä
//							if(lasiaukkokorkeus < 0.1){
//								levikeoven_eriste = "Levikeovi: " + muoto.getTyyppi() + ": " + leveys + "x" + korkeus + ", 2kpl";
//							}
						}
						else{
							table2.addCell(Apufunktiot.txt(/*"SP,UP " + */muoto.getTyyppi() + ": " + leveys + "x" + korkeus + ", " + kpl, font_small));		
						}
					}
				}
			}	
		}
		
		if(RAKENNE.KYTKETTY.equals(ovi.getRakenne())){
			table2.addCell(Apufunktiot.txt("", font_small));
			table2.addCell(Apufunktiot.txt("Ulkolehti", font_small_bold));
			double ulkolehden_vaaka = ovi.getDokumentin_kentat().get("ovileveys").getDoubleValue() - 25;
			double ulkolehden_pysty = ovi.getDokumentin_kentat().get("ovikorkeus").getDoubleValue() - 18;
			String ulkolehden_mitat = Formatointi.format4(ulkolehden_vaaka) + " X " + Formatointi.format4(ulkolehden_pysty);
			table2.addCell(Apufunktiot.txt(ulkolehden_mitat, font_small));
		}
		
		table2.addCell(Apufunktiot.txt("", font_small));
		table2.addCell(Apufunktiot.txt("Oven pinnat", font_small_bold));

		HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi, true);
		table2.addCell(Apufunktiot.txt("Pintakäsittely (up) " + varit.get("ulkovari"), font_small));
		table2.addCell(Apufunktiot.txt("Pintakäsittely (sp) " + varit.get("sisavari"), font_small));
		String viilutieto = Apufunktiot.viilutieto(ovi);
		if(!"".equals(viilutieto)){
			table2.addCell(Apufunktiot.txt(viilutieto, font_small));
		}
		
		table2.addCell(Apufunktiot.txt("", font_small));
		if(TAYSLASINEN.EI.equals(ovi.getTayslasinen())){
			table2.addCell(Apufunktiot.txt("Oven täyte", font_small_bold));
			table2.addCell(Apufunktiot.txt(ovi.getDokumentin_kentat().get("eriste").getStringValue(), font_small));
			if(!"".equals(kayntioven_eriste)){
				table2.addCell(Apufunktiot.txt(kayntioven_eriste, font_small));
			}
			if(!"".equals(levikeoven_eriste)){
				table2.addCell(Apufunktiot.txt(levikeoven_eriste, font_small));
			}
			String sp_pintalevy_kayntiovi = "sp pintalevy, käyntiovi: HDF";
			String sp_pintalevy_levikeovi = "sp pintalevy, levike: HDF";
			if(varit.get("sisavari").toLowerCase().contains("kuulto")){
				sp_pintalevy_kayntiovi = "Sisäpuolen pintalevy: mäntyviilu";
				sp_pintalevy_levikeovi = "Sisäpuolen pintalevy: mäntyviilu";
			}
			sp_pintalevy_kayntiovi = sp_pintalevy_kayntiovi + " " + sp_pintalevy_kayntiovi_mitat;
			sp_pintalevy_levikeovi = sp_pintalevy_levikeovi + " " + sp_pintalevy_levikeovi_mitat;
			table2.addCell(Apufunktiot.txt(sp_pintalevy_kayntiovi, font_small));
			if(
					PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())
					||
					PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())
			){
				table2.addCell(Apufunktiot.txt(sp_pintalevy_levikeovi, font_small));
			}
			table2.addCell(Apufunktiot.txt("", font_small));
		}

		
		table2.addCell(Apufunktiot.txt("Karmit", font_small_bold));
		String karmisyvyys = ovi.getDokumentin_kentat().get("karmisyvyys").getStringValue();

		table2.addCell(Apufunktiot.txt(ovi.hae_karmitieto_kokoonpanolappu(), font_small));
		table2.addCell(Apufunktiot.txt(ovi.hae_kynnystieto_kokoonpanolappu(), font_small));
		
		table2.addCell(Apufunktiot.txt("", font_small));
		
		cell = new PdfPCell(table2);
		cell.setBorder(Rectangle.NO_BORDER);
		table.addCell(cell);
		
		table2 = luo_taulukko_varusteille(0, 0);

		double lasiaukkokorkeus = ovi.getDokumentin_kentat().get("lasiaukkokorkeus").getDoubleValue();
		if(lasikoot.size() > 0 && lasiaukkokorkeus > 0.1){
			lasitiedot(table2, ovi, lasikoot, lasikootByOvimalliId, false,lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat);
		}
		
		table2.addCell(Apufunktiot.txt("", font_small));
		table2.addCell(checklist);
		
		//lukkotyöstötiedot
		boolean on_kiintea_levike = Oviluonti.on_kiintea_levike(ovi);
		if(!on_kiintea_levike){
		tayta_lukkotyostotiedot(ovi, table2, font_small_bold, font_small);
		
		table2.addCell(Apufunktiot.txt("Muut", font_small_bold));
//		table2.addCell(Apufunktiot.txt("Jakopuun paksuus: " + Formatointi.format4(ovi.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue()), font_small));
			

		String sarjoitus = ovi.getDokumenttiin_kuulumattomat_kentat().get("sarjoitus").getStringValue();
		if(!"".equals(sarjoitus)){
			table2.addCell(Apufunktiot.txt("Sarjoitus: " + sarjoitus, font_small));
		}
		
		String tyyppihyvaksynta = ovi.getDokumenttiin_kuulumattomat_kentat().get("tyyppihyvaksynta").getStringValue();
		if(!"".equals(tyyppihyvaksynta)){
			table2.addCell(Apufunktiot.txt("Tyyppihyväksyntä: " + tyyppihyvaksynta, font_small));
		}
		for(Tietokantaolio lisavaruste: ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE)){
			String valinta = lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("valinta").getStringValue();
			String kysykpl = lisavaruste.getDokumentin_kentat().get("kysykpl").getStringValue();
			String kpl = "";
			if("1".equals(kysykpl)){
				kpl = Formatointi.format4(lisavaruste.getDokumentin_kentat().get("kpl").getDoubleValue()) + "kpl";
			}
			table2.addCell(Apufunktiot.txt(valinta + " " + kpl, font_small));
		}
		table2.addCell(Apufunktiot.txt("", font_small));
		}
		if(!"".equals(ovi.getDokumentin_kentat().get("huom").getStringValue())){
			table2.addCell(Apufunktiot.txt("Lisätiedot: " + ovi.getDokumentin_kentat().get("huom").getStringValue(), font_normal_bold));
		}
		if(!"".equals(ovi.getDokumentin_kentat().get("karmitulppa").getStringValue())){
			table2.addCell(Apufunktiot.txt("Karmitulpat: " + ovi.getDokumentin_kentat().get("karmitulppa").getStringValue(), font_normal_bold));
		}
		if(!"".equals(ovi.getDokumentin_kentat().get("omatieto").getStringValue())){
			table2.addCell(Apufunktiot.txt(ovi.getDokumentin_kentat().get("omatieto").getStringValue(), font_normal_bold));
		}
/*		if(!"".equals(ovi.getDokumenttiin_kuulumattomat_kentat().get("palotiiviste").getStringValue())){
			table2.addCell(Apufunktiot.txt(ovi.getDokumenttiin_kuulumattomat_kentat().get("palotiiviste").getStringValue(), font_normal_bold));
		}*/
		
		cell = new PdfPCell(table2);
		cell.setBorder(Rectangle.NO_BORDER);
		table.addCell(cell);
		return table;
	}
	
	
	public static com.lowagie.text.Image getImage_2(Session session, int maxkork, int maxlev, String tiedostonimi){
		tiedostonimi = tiedostonimi.replace("SA ", "");
		try {
			byte[] data2 = null;
			InputStream inputStream = FacesContext.getCurrentInstance().getExternalContext().getResourceAsStream(tiedostonimi + ".jpg");
			if(inputStream != null){
				ByteArrayOutputStream bos2 = new ByteArrayOutputStream();
				byte[] buf2 = new byte[1024];
				int len2 = 0;
				while ((len2= inputStream.read(buf2)) > 0) {
					bos2.write(buf2, 0, len2);
				}
				data2 = bos2.toByteArray();
				bos2.flush();
				bos2=null;
				inputStream.close();
				inputStream=null;
				Image image  = com.lowagie.text.Image.getInstance(data2);	
				data2 = null;
				image.scaleToFit(maxlev,maxkork);
				return image;
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return null;
	}

	public static PdfPTable luo_taulukko_muille_tiedoille_ja_varusteille(int spacingafter, int spacingbefore){
		PdfPTable table = new PdfPTable(2);
		try {
			float[] setti = new float[]{1,1};
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
		    table.setTotalWidth((float)(PageSize.A4.getWidth()*0.85));
		    table.setLockedWidth(true);
		    table.setWidths(setti);
			table.setSpacingAfter((float) spacingafter);
			table.setSpacingBefore((float) spacingbefore);
		} catch (DocumentException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} 
		return table;
	}
	
	public static PdfPTable luo_taulukko_otsikolle3(int spacingafter, int spacingbefore){
		PdfPTable table = new PdfPTable(3);
		try {
			float[] setti = new float[]{6,3,1};
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
		    table.setTotalWidth((float)(PageSize.A4.getWidth()*0.85));
		    table.setLockedWidth(true);
		    table.setWidths(setti);
			table.setSpacingAfter((float) spacingafter);
			table.setSpacingBefore((float) spacingbefore);
		} catch (DocumentException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} 
		return table;
	}
	
	public static PdfPTable luo_taulukko_otsikolle(int spacingafter, int spacingbefore){
		PdfPTable table = new PdfPTable(2);
		try {
			float[] setti = new float[]{2,1};
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
		    table.setTotalWidth((float)(PageSize.A4.getWidth()*0.85));
		    table.setLockedWidth(true);
		    table.setWidths(setti);
			table.setSpacingAfter((float) spacingafter);
			table.setSpacingBefore((float) spacingbefore);
		} catch (DocumentException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} 
		return table;
	}
	
	public static PdfPTable luo_taulukko_varusteille(int spacingafter, int spacingbefore){
		PdfPTable table = new PdfPTable(1);
		try {
			float[] setti = new float[]{1};
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
		    table.setTotalWidth((float)(PageSize.A4.getWidth()*0.85/2));
		    table.setLockedWidth(true);
		    table.setWidths(setti);
			table.setSpacingAfter((float) spacingafter);
			table.setSpacingBefore((float) spacingbefore);
		} catch (DocumentException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} 
		return table;
	}

//	public static PdfPTable luo_taulukko_otsikoille2_1(int spacingafter, int spacingbefore){
//		PdfPTable table = new PdfPTable(1);
//		try {
//			float[] setti = new float[]{1};
//			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
////			table.getDefaultCell().setPaddingLeft(0);
////			table.getDefaultCell().setPaddingRight(0);
//		    table.setTotalWidth((float)(PageSize.A4.getWidth()*2));
//		    table.setLockedWidth(true);
//		    table.setWidths(setti);
//			table.setSpacingAfter((float) spacingafter);
//			table.setSpacingBefore((float) spacingbefore);
//		} catch (DocumentException e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		} 
//		return table;
//	}

	public static PdfPTable luo_taulukko_otsikoille2(int spacingafter, int spacingbefore){
		PdfPTable table = new PdfPTable(1);
		try {
			float[] setti = new float[]{1};
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
//			table.getDefaultCell().setPaddingLeft(0);
//			table.getDefaultCell().setPaddingRight(0);
		    table.setTotalWidth((float)(PageSize.A4.getWidth()*0.85/2));
		    table.setLockedWidth(true);
		    table.setWidths(setti);
			table.setSpacingAfter((float) spacingafter);
			table.setSpacingBefore((float) spacingbefore);
		} catch (DocumentException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} 
		return table;
	}

	public static PdfPTable luo_taulukko_otsikoille22(int spacingafter, int spacingbefore){
		PdfPTable table = new PdfPTable(1);
		try {
			float[] setti = new float[]{1};
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
//			table.getDefaultCell().setPaddingLeft(0);
//			table.getDefaultCell().setPaddingRight(0);
		    table.setTotalWidth((float)(PageSize.A4.getWidth()*0.85*0.6));
		    table.setLockedWidth(true);
		    table.setWidths(setti);
			table.setSpacingAfter((float) spacingafter);
			table.setSpacingBefore((float) spacingbefore);
		} catch (DocumentException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} 
		return table;
	}
	public static PdfPTable luo_taulukko_otsikoille23(int spacingafter, int spacingbefore){
		PdfPTable table = new PdfPTable(1);
		try {
			float[] setti = new float[]{1};
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
//			table.getDefaultCell().setPaddingLeft(0);
//			table.getDefaultCell().setPaddingRight(0);
		    table.setTotalWidth((float)(PageSize.A4.getWidth()*0.85*0.3));
		    table.setLockedWidth(true);
		    table.setWidths(setti);
			table.setSpacingAfter((float) spacingafter);
			table.setSpacingBefore((float) spacingbefore);
		} catch (DocumentException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} 
		return table;
	}
	
	public static Image hae_katisyyskuva(Ovi2 ovi, Session session, int korkeus, int leveys){
		Interface_ENUMS pariovitieto_enum = ovi.getPariovitieto();
		Interface_ENUMS katisyys_enum = ovi.getDokumenttiin_kuulumattomat_kentat().get("enum_katisyys").getEnumerointi();
		String ovimalli = ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue();
		String hakusana = "";
        if(ENUMS.KATISYYS.VASEN.equals(katisyys_enum)){
        	if(pariovitieto_enum.equals(ENUMS.PARIOVITIETO.EI_PARIOVI)){
        		hakusana = "katisyys";
        	}
        	if(pariovitieto_enum.equals(ENUMS.PARIOVITIETO.LEVIKE)){
        		hakusana = "katisyysLPO";
        	}
        	if(pariovitieto_enum.equals(ENUMS.PARIOVITIETO.TASAJAKOINEN_PARIOVI)){
        		hakusana = "katisyysTJPO";
        	}
        }
        if(ENUMS.KATISYYS.OIKEA.equals(katisyys_enum)){
        	if(pariovitieto_enum.equals(ENUMS.PARIOVITIETO.EI_PARIOVI)){
        		hakusana = "katisyysoikea";
        	}
        	if(pariovitieto_enum.equals(ENUMS.PARIOVITIETO.LEVIKE)){
        		hakusana = "katisyysLPO2";
        	}
        	if(pariovitieto_enum.equals(ENUMS.PARIOVITIETO.TASAJAKOINEN_PARIOVI)){
        		hakusana = "katisyysTJPO2";
        	}
        }
		if(RAKENNE.POA_SA.equals(ovi.getRakenne()) || Ovi2.sisaanavattava_karmi(ovi)){
			hakusana = hakusana + "U";
		}
        return getImage_2(session, korkeus, leveys, hakusana);
	}
	
	public static void lasitiedot(PdfPTable table2, Ovi2 ovi, List<Tietokantaolio> kayntioven_lasikoot, HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId, boolean tulosta_kehatiedot,List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat){

		
		Font font_small = new com.lowagie.text.Font(1, 8);
		Font font_small_bold = new com.lowagie.text.Font(1, 8, Font.BOLD);
		
		if(RAKENNE.KYTKETTY.equals(ovi.getRakenne())){

			HashMap<String, Double> lasikoot = Liite_lasitilaus_EXCEL.kytketyn_lasikoot(ovi);
			Double lasi1 = lasikoot.get("LASI1_KORKEUS");
			Double lasi2 = lasikoot.get("LASI2_KORKEUS");
			Double lasi3 = lasikoot.get("LASI3_KORKEUS");
			Double lasileveys_kayntiovi = lasikoot.get("LASILEVEYS_KAYNTIOVI");
//				Double lasileveys_levikeovi = lasikoot.get("LASILEVEYS_LEVIKEOVI");
			
			List<Tietokantaolio> lasikoot_kytketty = Liite_lasitilaus_EXCEL.hae_kytketyn_lasirakenteet(ovi,lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat);
			Tietokantaolio lasikoko1 = lasikoot_kytketty.get(0);
			Tietokantaolio lasikoko2 = lasikoot_kytketty.get(1);
			Tietokantaolio lasikoko3 = lasikoot_kytketty.get(2);
			table2.addCell(Apufunktiot.txt("Lasitiedot", font_small_bold));
			
			
			
			if(lasileveys_kayntiovi != null){
				if(lasi1 != null){
					String lasimitat = Formatointi.format4(lasileveys_kayntiovi) + "x" + Formatointi.format4(lasi1) + ", 1kpl";
					table2.addCell(Apufunktiot.txt(lasimitat, font_small));
					
					String lasielementin_rakenne = "Ohjaus puuttuu";
			        String lasielementin_rak_nro = "Ohjaus puuttuu";
					if(lasikoko1 != null){
				        lasielementin_rakenne = lasikoko1.getDokumentin_kentat().get("lasielementin_rakenne").getStringValue();
				        lasielementin_rak_nro = lasikoko1.getDokumentin_kentat().get("lasielementin_rak_nro").getStringValue();
					}
					if(Liite_lasitilaus_EXCEL.lasirakenneuudistus()){
						table2.addCell(Apufunktiot.txt("Lasivahvuus sisälehti: " + lasielementin_rakenne, font_small));
					}
					else{
						String lasipaksuus_sisa = ovi.getDokumenttiin_kuulumattomat_kentat().get("lasipaksuus1_sisa").getStringValue();
						if("".equals(lasipaksuus_sisa)){
							lasipaksuus_sisa = "Ei valittu";
						}
						table2.addCell(Apufunktiot.txt("Lasivahvuus sisälehti: " + lasipaksuus_sisa, font_small));
					}
					
				}
				if(lasi2 != null){
					String lasimitat = Formatointi.format4(lasileveys_kayntiovi) + "x" + Formatointi.format4(lasi2) + ", 1kpl";
					table2.addCell(Apufunktiot.txt(lasimitat, font_small));
					
					String lasielementin_rakenne = "Ohjaus puuttuu";
			        String lasielementin_rak_nro = "Ohjaus puuttuu";
					if(lasikoko2 != null){
				        lasielementin_rakenne = lasikoko2.getDokumentin_kentat().get("lasielementin_rakenne").getStringValue();
				        lasielementin_rak_nro = lasikoko2.getDokumentin_kentat().get("lasielementin_rak_nro").getStringValue();
					}
					if(Liite_lasitilaus_EXCEL.lasirakenneuudistus()){
						table2.addCell(Apufunktiot.txt("Lasivahvuus sisälehti: " + lasielementin_rakenne, font_small));
					}
					else{
						String lasipaksuus_sisa = ovi.getDokumenttiin_kuulumattomat_kentat().get("lasipaksuus2_sisa").getStringValue();
						if("".equals(lasipaksuus_sisa)){
							lasipaksuus_sisa = "Ei valittu";
						}
						table2.addCell(Apufunktiot.txt("Lasivahvuus sisälehti: " + lasipaksuus_sisa, font_small));
					}
				}
				if(lasi3 != null){
					String lasimitat = Formatointi.format4(lasileveys_kayntiovi) + "x" + Formatointi.format4(lasi3) + ", 1kpl";
					table2.addCell(Apufunktiot.txt(lasimitat, font_small));
					
					String lasielementin_rakenne = "Ohjaus puuttuu";
			        String lasielementin_rak_nro = "Ohjaus puuttuu";
					if(lasikoko3 != null){
				        lasielementin_rakenne = lasikoko3.getDokumentin_kentat().get("lasielementin_rakenne").getStringValue();
				        lasielementin_rak_nro = lasikoko3.getDokumentin_kentat().get("lasielementin_rak_nro").getStringValue();
					}
					if(Liite_lasitilaus_EXCEL.lasirakenneuudistus()){
						table2.addCell(Apufunktiot.txt("Lasivahvuus sisälehti: " + lasielementin_rakenne, font_small));
					}
					else{
						String lasipaksuus_sisa = ovi.getDokumenttiin_kuulumattomat_kentat().get("lasipaksuus3_sisa").getStringValue();
						if("".equals(lasipaksuus_sisa)){
							lasipaksuus_sisa = "Ei valittu";
						}
						table2.addCell(Apufunktiot.txt("Lasivahvuus sisälehti: " + lasipaksuus_sisa, font_small));
					}
				}
			}
			return;
		}
		
		List<Tietokantaolio> kaikki_lasikoot = new Vector<Tietokantaolio>();
		
		kaikki_lasikoot.addAll(kayntioven_lasikoot);
		
		List<Tietokantaolio> levikeoven_lasikoot = new Vector<Tietokantaolio>();
		
		Tietokantaolio levikkeen_lasiaukko = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(ovi.getFormID() + "levike", TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		if(levikkeen_lasiaukko == null && OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka()) && PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())){	
			levikkeen_lasiaukko = Liite_kokoonpanoluettelo_PDF.hae_parvekeovelle_lasiaukko_kayntiovelta(lasikootByOvimalliId, levikkeen_lasiaukko, ovi);
		}
		
		HashMap<String, HashMap<String, Piirrettava_muoto>> lasit_joissa_koko_muuttuva = new Piirto3(ovi).hae_liukuvamittaiset_lasit(ovi, kayntioven_lasikoot, levikkeen_lasiaukko);
		HashMap<String, Piirrettava_muoto> kayntioven_vaikeat_lasit = lasit_joissa_koko_muuttuva.get("kayntiovi");

		HashMap<String, Piirrettava_muoto> levikeoven_vaikeat_lasit = lasit_joissa_koko_muuttuva.get("levikeovi");
		
		
		//lisätään mahdollinen custom lasi levikeovella
		
		
		if(kayntioven_lasikoot.size() > 0 || levikkeen_lasiaukko != null){
		
			table2.addCell(Apufunktiot.txt("Lasitiedot", font_small_bold));
			
			String lasitus = ovi.getDokumenttiin_kuulumattomat_kentat().get("lasitus").getStringValue();
			table2.addCell(Apufunktiot.txt("Lasitus: " + lasitus, font_small));
			
			if (RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())) {
				String lasivahvuus = ovi.getDokumenttiin_kuulumattomat_kentat().get("lasivahvuus").getStringValue();
				table2.addCell(Apufunktiot.txt("Lasitus: " + lasivahvuus, font_small));
				}
			
	//Muutos 30.1.2026 lasituksen osalta
			
			if(levikkeen_lasiaukko != null){
				
				Liite_kehatilaus_EXCEL2.tayta_levikkeen_kehavalinnat(Arrays.asList(levikkeen_lasiaukko), ovi, kehasaantohaku(lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat, lasikootByOvimalliId));
				levikkeen_lasiaukko = Liite_lasitilaus_EXCEL.hae_lasirakenteet(lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat,"levike", ovi, Arrays.asList(levikkeen_lasiaukko), lasikootByOvimalliId).get(0);
				levikeoven_lasikoot.add(levikkeen_lasiaukko);
				kaikki_lasikoot.addAll(levikeoven_lasikoot);
				
			}
			
			
			//liukuvamittaiset
			if (kayntioven_vaikeat_lasit!=null) {
				for(Tietokantaolio lasikoko: kayntioven_lasikoot){
					for(Piirrettava_muoto muoto: kayntioven_vaikeat_lasit.values()){
						String mitat = hae_lasikoko_muototiedolla_ja_kappalemaaralla_vaikea_ovi_kokoonpanoluetteloon(lasikoko, muoto, ovi);
					//	System.out.println("Mitat" + mitat);
						table2.addCell(Apufunktiot.txt(mitat, font_small));
					}
				}
			}
		
			if (levikeoven_vaikeat_lasit!=null) {
				for(Tietokantaolio lasikoko: levikeoven_lasikoot){
					for(Piirrettava_muoto muoto: levikeoven_vaikeat_lasit.values()){
						String mitat = hae_lasikoko_muototiedolla_ja_kappalemaaralla_vaikea_ovi_kokoonpanoluetteloon(lasikoko, muoto, ovi);
						//System.out.println("Levike mitat" + mitat);
						table2.addCell(Apufunktiot.txt(mitat, font_small));
					}
				}
			}
		
			
			for(Tietokantaolio lasikoko: kaikki_lasikoot){
				String kiinnitystyyppi = lasikoko.getDokumentin_kentat().get("kiinnitystyyppi").getStringValue();
				if(!"".equals(kiinnitystyyppi) && !"Ei valittu".equals(kiinnitystyyppi)){
				
					//lasielementti
					List<Tietokantaolio> lasirakennetiedot = lasikoko.getSisalto().get(TIETOKANTALUOKKA.LASIRAKENNETIEDOT);
					if(lasirakennetiedot != null){
						if(lasirakennetiedot.size() > 0){
							table2.addCell(Apufunktiot.txt(lasirakennetiedot.get(0).getDokumentin_kentat().get("lasielementin_rakenne").getStringValue(), font_small));
						}
		
						//lasikoko
						if(!liukuvamittainen(kiinnitystyyppi)){
							String mitat = hae_lasikoko_muototiedolla_ja_kappalemaaralla_kokoonpanoluetteloon((DB_Ovimallikohtaiset_lasikoot) lasikoko, ovi);
							//System.out.println("EI lm mitat" + mitat);
							table2.addCell(Apufunktiot.txt(mitat, font_small));
						}
					}
				
				}
			}
			
			if(tulosta_kehatiedot){
				//liukuvamittaiset
				for(Tietokantaolio lasikoko: kayntioven_lasikoot){
					List<Tietokantaolio> sisakehat = lasikoko.getVapaa_tietosisaltomap_oliolista().get("sisakeha");
					List<Tietokantaolio> ulkokehat = lasikoko.getVapaa_tietosisaltomap_oliolista().get("ulkokeha");
					if (kayntioven_vaikeat_lasit!=null) {
						for(Piirrettava_muoto muoto: kayntioven_vaikeat_lasit.values()){
							String kehamitat = Liite_kehatilaus_EXCEL2.hae_kehakoko_kappalemaaralla_vaikea_ovi(muoto, (DB_Ovimallikohtaiset_lasikoot) lasikoko, ovi);
							if(sisakehat.size() > 0){
								String keha = "Sisakehä: " + sisakehat.get(0).getDokumentin_kentat().get("nimi").getStringValue() + ", " + kehamitat;
								table2.addCell(Apufunktiot.txt(keha, font_small));
							}
							if(ulkokehat.size() > 0){
								String keha = "Ulkokehä: " + ulkokehat.get(0).getDokumentin_kentat().get("nimi").getStringValue() + ", " + kehamitat;
								table2.addCell(Apufunktiot.txt(keha, font_small));
							}
						}
					}
					
				}
				for(Tietokantaolio lasikoko: levikeoven_lasikoot){
					List<Tietokantaolio> sisakehat = lasikoko.getVapaa_tietosisaltomap_oliolista().get("sisakeha");
					List<Tietokantaolio> ulkokehat = lasikoko.getVapaa_tietosisaltomap_oliolista().get("ulkokeha");
					if (levikeoven_vaikeat_lasit!=null) {
						for(Piirrettava_muoto muoto: levikeoven_vaikeat_lasit.values()){
							String kehamitat = Liite_kehatilaus_EXCEL2.hae_kehakoko_kappalemaaralla_vaikea_ovi(muoto, (DB_Ovimallikohtaiset_lasikoot) lasikoko, ovi);
							if(sisakehat.size() > 0){
								String keha = "Sisakehä: " + sisakehat.get(0).getDokumentin_kentat().get("nimi").getStringValue() + ", " + kehamitat;
								table2.addCell(Apufunktiot.txt(keha, font_small));
							}
							if(ulkokehat.size() > 0){
								String keha = "Ulkokehä: " + ulkokehat.get(0).getDokumentin_kentat().get("nimi").getStringValue() + ", " + kehamitat;
								table2.addCell(Apufunktiot.txt(keha, font_small));
							}
						}
					}
				
				}
				
				
		
				for(Tietokantaolio lasikoko: kaikki_lasikoot){
					String kiinnitystyyppi = lasikoko.getDokumentin_kentat().get("kiinnitystyyppi").getStringValue();
					List<Tietokantaolio> sisakehat = lasikoko.getVapaa_tietosisaltomap_oliolista().get("sisakeha");
					List<Tietokantaolio> ulkokehat = lasikoko.getVapaa_tietosisaltomap_oliolista().get("ulkokeha");
					if(!liukuvamittainen(kiinnitystyyppi)){
						if(sisakehat.size() > 0){
							String kehamitat = Liite_kehatilaus_EXCEL2.hae_kehakoko_kappalemaaralla((DB_Ovimallikohtaiset_lasikoot) lasikoko, ovi);
							String keha = "Sisäkehä: " + sisakehat.get(0).getDokumentin_kentat().get("nimi").getStringValue() + ", " + kehamitat;
							table2.addCell(Apufunktiot.txt(keha, font_small));
						}
						if(ulkokehat.size() > 0){
							String kehamitat = Liite_kehatilaus_EXCEL2.hae_kehakoko_kappalemaaralla((DB_Ovimallikohtaiset_lasikoot) lasikoko, ovi);
							String keha = "Ulkokehä: " + ulkokehat.get(0).getDokumentin_kentat().get("nimi").getStringValue() + ", " + kehamitat;
							table2.addCell(Apufunktiot.txt(keha, font_small));
						}
					}
				}
			}
		}
	}
	

	public static Tietokantaolio hae_parvekeovelle_lasiaukko_kayntiovelta(HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId, Tietokantaolio levikkeen_lasiaukko, Ovi2 ovi) {
		if(levikkeen_lasiaukko == null && OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka()) && PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())){
			String ovimalliid = ovi.getDokumentin_kentat().get("ovimalli").getStringValue();
			List<Tietokantaolio> lk = lasikootByOvimalliId.get(ovimalliid);
			if(lk != null){
				return lk.get(0);
			}
		}
		return null;
	}

	private static void lasitiedot_lahetysluettelo(PdfPTable table2, Ovi2 ovi, List<Tietokantaolio> kayntioven_lasikoot, HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId, List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat){
		
		Font font_small = new com.lowagie.text.Font(1, 8);
		Font font_small_bold = new com.lowagie.text.Font(1, 8, Font.BOLD);
		
		
		HashMap<String, HashMap<String, Piirrettava_muoto>> lasit_joissa_koko_muuttuva = new Piirto3(ovi).hae_liukuvamittaiset_lasit(ovi, kayntioven_lasikoot, null);
		HashMap<String, Piirrettava_muoto> kayntioven_vaikeat_lasit = lasit_joissa_koko_muuttuva.get("kayntiovi");

		HashMap<String, Piirrettava_muoto> levikeoven_vaikeat_lasit = lasit_joissa_koko_muuttuva.get("levikeovi");
		
		//lisätään mahdollinen custom lasi levikeovella
		List<Tietokantaolio> levikeoven_lasikoot = new Vector<Tietokantaolio>();
		List<Tietokantaolio> kaikki_lasikoot = new Vector<Tietokantaolio>();
		kaikki_lasikoot.addAll(kayntioven_lasikoot);
		Tietokantaolio levikkeen_lasiaukko = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(ovi.getFormID() + "levike", TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		
		if(kayntioven_lasikoot.size() > 0 || levikkeen_lasiaukko != null){
			
		
			table2.addCell(Apufunktiot.txt("Lasitiedot", font_small_bold));
			
	
			
			if(levikkeen_lasiaukko != null){
				Liite_kehatilaus_EXCEL2.tayta_levikkeen_kehavalinnat(Arrays.asList(levikkeen_lasiaukko), ovi, kehasaantohaku(lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat, lasikootByOvimalliId));
				levikkeen_lasiaukko = Liite_lasitilaus_EXCEL.hae_lasirakenteet(lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat,"levike", ovi, Arrays.asList(levikkeen_lasiaukko), lasikootByOvimalliId).get(0);
				levikeoven_lasikoot.add(levikkeen_lasiaukko);
				kaikki_lasikoot.addAll(levikeoven_lasikoot);
			}
			
			
			//liukuvamittaiset
			if (kayntioven_vaikeat_lasit!=null) {
				for(Tietokantaolio lasikoko: kayntioven_lasikoot){
					for(Piirrettava_muoto muoto: kayntioven_vaikeat_lasit.values()){
						String mitat = hae_lasikoko_muototiedolla_ja_kappalemaaralla_vaikea_ovi_kokoonpanoluetteloon(lasikoko, muoto, ovi);
						table2.addCell(Apufunktiot.txt(mitat, font_small));
					}
				}
			}
		
			if (levikeoven_vaikeat_lasit!=null) {
				for(Tietokantaolio lasikoko: levikeoven_lasikoot){
					for(Piirrettava_muoto muoto: levikeoven_vaikeat_lasit.values()){
						String mitat = hae_lasikoko_muototiedolla_ja_kappalemaaralla_vaikea_ovi_kokoonpanoluetteloon(lasikoko, muoto, ovi);
						table2.addCell(Apufunktiot.txt(mitat, font_small));
					}
				}
			}
		
			
			for(Tietokantaolio lasikoko: kaikki_lasikoot){
				String kiinnitystyyppi = lasikoko.getDokumentin_kentat().get("kiinnitystyyppi").getStringValue();
				if(!"".equals(kiinnitystyyppi) && !"Ei valittu".equals(kiinnitystyyppi)){
				
					//lasielementti
					List<Tietokantaolio> lasirakennetiedot = lasikoko.getSisalto().get(TIETOKANTALUOKKA.LASIRAKENNETIEDOT);
					if(lasirakennetiedot != null){
						if(lasirakennetiedot.size() > 0){
							table2.addCell(Apufunktiot.txt(lasirakennetiedot.get(0).getDokumentin_kentat().get("lasielementin_rakenne").getStringValue(), font_small));
						}
		
						//lasikoko
						if(!liukuvamittainen(kiinnitystyyppi)){
							String mitat = hae_lasikoko_muototiedolla_ja_kappalemaaralla_kokoonpanoluetteloon((DB_Ovimallikohtaiset_lasikoot) lasikoko, ovi);
							table2.addCell(Apufunktiot.txt(mitat, font_small));
						}
					}
				
				}
			}
		}
	}
	
	public static boolean liukuvamittainen(String kiinnitystyyppi){

		if(
				"kytketty".equals(kiinnitystyyppi) ||
				"liukuvamittainen_leveys_ja_korkeus".equals(kiinnitystyyppi) ||
				"vakioleveys_liukuvamittainen_korkeus".equals(kiinnitystyyppi) ||
				"vakiokorkeus_liukuvamittainen_leveys".equals(kiinnitystyyppi) ||
				"karmissa_kiinni".equals(kiinnitystyyppi)
		){
			return true;
		}
		return false;
	}
	
	public static String hae_saranatieto(Ovi2 ovi){
		boolean on_kiintea_levike = Oviluonti.on_kiintea_levike(ovi);
		if(on_kiintea_levike){
			return "Ei saranoita";
		}
		
		/*if(OVILUOKKA.SISAOVI.equals(ovi.getOviluokka())){
			if(RAKENNE.VALIOVI_DB.equals(ovi.getRakenne())){
				return "110 KS";
			}
			if(
				RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne()) 
			){
				return "110 KS";
			}
			if(
					RAKENNE.KERROSTASO_OVI_40.equals(ovi.getRakenne()) 
				){
					return "110 KS";
				}
			if(
				RAKENNE.VALIOVI.equals(ovi.getRakenne()) 
			){

				for(Tietokantaolio lisavaruste: ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE)){
					String valintaid = lisavaruste.getDokumentin_kentat().get("valintaid").getStringValue();
					String valinta = lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("valinta").getStringValue();
					if(
							//lisävalinta KS100
							"E4B40B8AEDEC175EC225847F002473AA".equals(valintaid)
					){
						return valinta;
					}
				}
				return "FT65";
			}
		}*/
		
		if(OVILUOKKA.SISAOVI.equals(ovi.getOviluokka())){
			if(RAKENNE.VALIOVI_DB.equals(ovi.getRakenne())){
				return "Sarana NTR110X30TMRKSS";
			}
			if(RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne()) 
			){
				return "Sarana NTR110X30TMRKSS";
			}
			if(RAKENNE.KERROSTASO_OVI_40.equals(ovi.getRakenne()) 
			){
				return "Sarana NTR110X30TMRKSS";
			}
			if(RAKENNE.KERROSTASO_OVI_77.equals(ovi.getRakenne()) 
			){
				return "Sarana NTR110X30TMRKSS";
			}
			if(RAKENNE.VALIOVI.equals(ovi.getRakenne()) 
			){

				for(Tietokantaolio lisavaruste: ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE)){
					String valintaid = lisavaruste.getDokumentin_kentat().get("valintaid").getStringValue();
					String valinta = lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("valinta").getStringValue();
					if(
							//lisävalinta KS100
							"E4B40B8AEDEC175EC225847F002473AA".equals(valintaid)
					){
						return "Nostosarana NTR110X30TMRKSS";
					}
				}
				return "FT65";
			}
		}
		
		if(OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())){
			if(
				RAKENNE.KYTKETTY.equals(ovi.getRakenne()) 
			){
				return "Sarana Kytketty";
			}
		}
		return "Sarana 3248 TMKSSV2";
	}
	
	public static PdfPTable luo_taulukko_huom_kentalle(int spacingafter, int spacingbefore){
		PdfPTable table = new PdfPTable(1);
		try {
			float[] setti = new float[]{1};
			table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
		    table.setTotalWidth((float)(PageSize.A4.getWidth()*0.85));
		    table.setLockedWidth(true);
		    table.setWidths(setti);
			table.setSpacingAfter((float) spacingafter);
			table.setSpacingBefore((float) spacingbefore);
		} catch (DocumentException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} 
		return table;
	}

	public static String hae_lasikoko_muototiedolla_ja_kappalemaaralla_vaikea_ovi_kokoonpanoluetteloon(Tietokantaolio ovimallikohtainen_lasikoko, Piirrettava_muoto muoto, Ovi2 ovi){

		double vahennys_leveys = Liite_lasitilaus_EXCEL.hae_lasikokovahennys_leveys(ovi);
		double vahennys_korkeus = Liite_lasitilaus_EXCEL.hae_lasikokovahennys_korkeus(ovi);
		double korkeus = muoto.getLasikorkeus() - vahennys_korkeus;
		double kpl = ovimallikohtainen_lasikoko.getDokumentin_kentat().get("kpl").getDoubleValue();
//		if(ENUMS.PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())){
//			kpl = kpl*2;
//		}
		if(korkeus < 0){
			korkeus = ovimallikohtainen_lasikoko.getDokumentin_kentat().get("lasikorkeus1").getDoubleValue() - vahennys_korkeus;
		}
		double leveys = muoto.getLasileveys() - vahennys_leveys;
		String mitat = "Suorakulmio: " + (int)(leveys) + "x" + (int)(korkeus);
		if(ENUMS.PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())){
			kpl = kpl*2;
		}
		mitat = mitat + ", " + (int)(kpl) + "kpl";
		return mitat;
	}
	
	public static String hae_lasikoko_muototiedolla_ja_kappalemaaralla_kokoonpanoluetteloon(Tietokantaolio ovimallikohtainen_lasikoko, Ovi2 ovi){

		double vahennys = Liite_lasitilaus_EXCEL.hae_lasikokovahennys(ovi);
		double vahennys_leveys = Liite_lasitilaus_EXCEL.hae_lasikokovahennys_leveys(ovi);
		double vahennys_korkeus = Liite_lasitilaus_EXCEL.hae_lasikokovahennys_korkeus(ovi);
		String kiinnitystyyppi = ovimallikohtainen_lasikoko.getDokumentin_kentat().get("kiinnitystyyppi").getStringValue();
		double kpl = ovimallikohtainen_lasikoko.getDokumentin_kentat().get("kpl").getDoubleValue();;
		String mitat = "";

		if("puolipyorea_lasi".equals(kiinnitystyyppi)){
			double halkaisija = ovimallikohtainen_lasikoko.getDokumentin_kentat().get("halkaisija").getDoubleValue() - vahennys;
			mitat = "Puolipyöreä: " + (int)(halkaisija) + "x" + (int)(halkaisija/2);
			//System.out.println("MITAT Puolipyöreä" +mitat);
		}
		else if("pyorea_lasi".equals(kiinnitystyyppi)){
			double halkaisija = ovimallikohtainen_lasikoko.getDokumentin_kentat().get("halkaisija").getDoubleValue() - vahennys;
			mitat = "Pyöreä: Ø" + (int)(halkaisija);
			//System.out.println("MITAT pyöreä" +mitat);
		}
		else if("karmissa_kiinni".equals(kiinnitystyyppi)){
			double ovilehden_leveys = ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue();
			double pystyrunkopuun_leveys = ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu").getDoubleValue();
			double korkeus = ovi.getDokumentin_kentat().get("lasiaukkokorkeus").getDoubleValue() - vahennys_korkeus;
			double leveys = ovilehden_leveys - 2*pystyrunkopuun_leveys - vahennys_leveys;
			mitat = "Suorakulmio: " + (int)(leveys) + "x" + (int)(korkeus);
			//System.out.println("MITAT suorakulmio" +mitat);
		}
		else{
			/*double korkeus = ovimallikohtainen_lasikoko.getDokumentin_kentat().get("lasikorkeus1").getDoubleValue() - vahennys;
			double leveys = ovimallikohtainen_lasikoko.getDokumentin_kentat().get("lasileveys1").getDoubleValue() - vahennys;*/
			double korkeus = ovimallikohtainen_lasikoko.getDokumentin_kentat().get("lasikorkeus1").getDoubleValue() - vahennys_korkeus;
			double leveys = ovimallikohtainen_lasikoko.getDokumentin_kentat().get("lasileveys1").getDoubleValue() - vahennys_leveys;
			mitat = "Suorakulmio: " + (int)(leveys) + "x" + (int)(korkeus);
			//System.out.println("MITAT suorakulmio 2" +mitat);
		}
		if(ENUMS.PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())){
			kpl = kpl*2;
		}
		mitat = mitat + ", " + (int)(kpl) + "kpl";
		
		return mitat;
	}

	public static void tayta_lukkotyostotiedot_sisaovi(Ovi2 ovi, PdfPTable table2, Font font_small_bold, Font font_small){
		String pitkasulkija = ovi.getDokumentin_kentat().get("pitkasulkija").getStringValue();
		String lukkorunko = ovi.getDokumenttiin_kuulumattomat_kentat().get("lukkorunko").getStringValue();
		if(lukkorunko.toLowerCase().contains("muut")){
			lukkorunko = ovi.getDokumenttiin_kuulumattomat_kentat().get("lukkorunko2").getStringValue();
		}
		int sarana_lkm = (int) ovi.getDokumentin_kentat().get("sarana_lkm").getDoubleValue();
		table2.addCell(Apufunktiot.txt("Helat", font_small_bold));
		if(RAKENNE.VALIOVI.equals(ovi.getRakenne())){
			table2.addCell(Apufunktiot.txt("Kaksi saranaa, " + hae_saranatieto(ovi), font_small));
		}
		else if(RAKENNE.CLT_KERROSPUUOVI.equals(ovi.getRakenne())){
			String saranat = ovi.getDokumenttiin_kuulumattomat_kentat().get("saranat").getStringValue();
			table2.addCell(Apufunktiot.txt("Saranat: " + saranat + " (" + sarana_lkm + " kpl)", font_small));
		}
		else if(!RAKENNE.LIUKUOVI.equals(ovi.getRakenne())){
			table2.addCell(Apufunktiot.txt(hae_saranatieto(ovi) + " " + sarana_lkm + "kpl", font_small));
		}
		if("".equals(pitkasulkija.trim())){
			table2.addCell(Apufunktiot.txt("Vastarauta: " + ovi.getDokumentin_kentat().get("vastarauta").getStringValue(), font_small));
		}
		else{
			lukkorunko = pitkasulkija;
		}
		table2.addCell(Apufunktiot.txt("Lukkorunko: " + lukkorunko, font_small));
		table2.addCell(Apufunktiot.txt("", font_small));
		
		table2.addCell(Apufunktiot.txt("Lukkotyöstö", font_small_bold));
		//heloitusmalli
		
		table2.addCell(Apufunktiot.txt("", font_small));
		table2.addCell(Apufunktiot.txt("Pintahelat", font_small_bold));
		String painike = ovi.getDokumenttiin_kuulumattomat_kentat().get("painike").getStringValue();
		if(painike != null){
			if(
				!painike.toLowerCase().contains("ei painikkeita")
				&&
				!painike.toLowerCase().contains("valitse")
			){
				painike = "Painike: " + painike;
				table2.addCell(Apufunktiot.txt(painike, font_small));
			}
		}
		String lukkopesa = ovi.getDokumenttiin_kuulumattomat_kentat().get("pintahelat").getStringValue();
		if(lukkopesa != null){
			if(
				!lukkopesa.toLowerCase().contains("ei lukkopesää")
				&&
				!lukkopesa.toLowerCase().contains("valitse")
			){
				lukkopesa = "Lukko: " + lukkopesa;
				table2.addCell(Apufunktiot.txt(lukkopesa, font_small));
			}
		}
		table2.addCell(Apufunktiot.txt("", font_small));
	}
	
	public static void tayta_lukkotyostotiedot(Ovi2 ovi, PdfPTable table2, Font font_small_bold, Font font_small){
		

		String pitkasulkija = ovi.getDokumentin_kentat().get("pitkasulkija").getStringValue();
		String lukkorunko = ovi.getDokumenttiin_kuulumattomat_kentat().get("lukkorunko").getStringValue();
		String lukkotyosto = "";
		if(lukkorunko.toLowerCase().contains("muut")){
			lukkorunko = ovi.getDokumenttiin_kuulumattomat_kentat().get("lukkorunko2").getStringValue();
		}
		int sarana_lkm = (int) ovi.getDokumentin_kentat().get("sarana_lkm").getDoubleValue();
		table2.addCell(Apufunktiot.txt("Helat", font_small_bold));
		String saranat = "Saranat: " + ovi.getDokumenttiin_kuulumattomat_kentat().get("saranat").getStringValue();
		if(RAKENNE.SAVUNPOISTOLUUKKU.equals(ovi.getRakenne())){
			table2.addCell(Apufunktiot.txt(saranat, font_small));
		}
		else{
			table2.addCell(Apufunktiot.txt(hae_saranatieto(ovi) + " " + sarana_lkm + "kpl", font_small));
		}
		if("".equals(pitkasulkija.trim())){
			table2.addCell(Apufunktiot.txt(ovi.getDokumentin_kentat().get("vastarauta").getStringValue(), font_small));
		}
		else{
			lukkorunko = pitkasulkija;
		}
		table2.addCell(Apufunktiot.txt(lukkorunko, font_small));
		table2.addCell(Apufunktiot.txt("", font_small));
		
		table2.addCell(Apufunktiot.txt("Lukkotyöstö", font_small_bold));
		List<String> s1 = Arrays.asList("LC102", "LC190", "LC193", "LC291", "LE180", "LE180_1", "LE180_2", "LE180_3", "LE180_4", "LE184", "LE185", "YALE", "Abloy Onefit työstö (ei lukkorunkoa)");
		List<String> s2 = Arrays.asList("LC290");
		List<String> s3 = Arrays.asList("LC194", "LC195", "LC197");
		List<String> s4 = Arrays.asList("LC120");
		List<String> s5 = Arrays.asList("LC121");
		List<String> s6 = Arrays.asList("LC204");
		List<String> s7 = Arrays.asList("4565");
		if(lukkorunko.toLowerCase().contains("yale doorman esiasennettuna".toLowerCase())){
			lukkotyosto = "Abloy Onefit työstö laskettuna 7mm";
		}
		else{
			for(String lukkorunkonimi: s1){
				if(lukkorunko.toLowerCase().contains(lukkorunkonimi.toLowerCase())){
					lukkotyosto = "Onefit (molemmat reikäporaukset)";
				}
			}
			for(String lukkorunkonimi: s2){
				if(lukkorunko.toLowerCase().contains(lukkorunkonimi.toLowerCase())){
					lukkotyosto = "Abloy Onefit, ei lukonreikäporausta";
				}
			}
			for(String lukkorunkonimi: s3){
				if(lukkorunko.toLowerCase().contains(lukkorunkonimi.toLowerCase())){
					lukkotyosto = "Onefit (ei painikereikäporausta)";
				}
			}
			for(String lukkorunkonimi: s4){
				if(lukkorunko.toLowerCase().contains(lukkorunkonimi.toLowerCase())){
					lukkotyosto = "Kaksoispesälukkorunko, ei painikereikäporausta";
				}
			}
			for(String lukkorunkonimi: s5){
				if(lukkorunko.toLowerCase().contains(lukkorunkonimi.toLowerCase())){
					lukkotyosto = "Kaksoispesälukkorunko ja painikereikäporaus";
				}
			}
			for(String lukkorunkonimi: s6){
				if(lukkorunko.toLowerCase().contains(lukkorunkonimi.toLowerCase())){
					lukkotyosto = "SFS 5208, SS 817383";
				}
			}
			for(String lukkorunkonimi: s7){
				if(lukkorunko.toLowerCase().contains(lukkorunkonimi.toLowerCase())){
					lukkotyosto = "4565 SYM";
				}
			}
		}
		table2.addCell(Apufunktiot.txt(lukkotyosto, font_small));
		

		//heloitusmalli
		if(OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())){
			String heloitusmalli = hae_parvekeoven_heloitusmalli(ovi);
			if(heloitusmalli != null){
				table2.addCell(Apufunktiot.txt(heloitusmalli, font_small));
			}
			
		}
		
		table2.addCell(Apufunktiot.txt("", font_small));
		table2.addCell(Apufunktiot.txt("Pintahelat", font_small_bold));
		String painike = ovi.getDokumenttiin_kuulumattomat_kentat().get("painike").getStringValue();
		if(painike != null){
			if(
				!painike.toLowerCase().contains("ei painikkeita")
				&&
				!painike.toLowerCase().contains("valitse")
			){
				painike = "Painike: " + painike;
				table2.addCell(Apufunktiot.txt(painike, font_small));
			}
		}
		String lukkopesa = ovi.getDokumenttiin_kuulumattomat_kentat().get("pintahelat").getStringValue();
		if(lukkopesa != null){
			if(
				!lukkopesa.toLowerCase().contains("ei lukkopesää")
				&&
				!lukkopesa.toLowerCase().contains("valitse")
			){
				lukkopesa = "Lukko: " + lukkopesa;
				table2.addCell(Apufunktiot.txt(lukkopesa, font_small));
			}
		}
		table2.addCell(Apufunktiot.txt("", font_small));
	}
	
	public static String hae_parvekeoven_heloitusmalli(Ovi2 ovi){

		String pitkasulkija = ovi.getDokumentin_kentat().get("pitkasulkija").getStringValue();
		String lukkorunko = ovi.getDokumenttiin_kuulumattomat_kentat().get("lukkorunko").getStringValue();
		if(lukkorunko.toLowerCase().contains("muut")){
			lukkorunko = ovi.getDokumenttiin_kuulumattomat_kentat().get("lukkorunko2").getStringValue();
		}
		if(!"".equals(pitkasulkija.trim())){
			lukkorunko = pitkasulkija;
		}

		if(
				lukkorunko.toLowerCase().contains("LC102".toLowerCase())
				||
				lukkorunko.toLowerCase().contains("LC190".toLowerCase())
				||
				lukkorunko.toLowerCase().contains("LC193".toLowerCase())
				||
				lukkorunko.toLowerCase().contains("LC197".toLowerCase())
		){
			return "heloitusmalli 6";
		}
		if(lukkorunko.toLowerCase().contains("LC200".toLowerCase())){
			return "heloitusmalli 7";
		}
		if(lukkorunko.toLowerCase().contains("4565".toLowerCase())){
			return "heloitusmalli 7";
		}
		else{
			String pintaheloitus = ovi.getDokumenttiin_kuulumattomat_kentat().get("pintahelat").getStringValue();
			if(pintaheloitus.toLowerCase().contains("heloitusmalli")){
				int sulku1 = pintaheloitus.indexOf("(") + 1;
				int sulku2 = pintaheloitus.indexOf(")");
				if(sulku1 > -1 && sulku2 > -1){
					String heloitusmalli = pintaheloitus.substring(sulku1, sulku2);
					return heloitusmalli;
				}
			}
		}
		return null;
	}
	
	public static void log(String msg){
//		System.out.println(Liite_kokoonpanoluettelo_PDF.class.getName() + ": " + msg);
	}

	public static boolean harmonie78_poikkeava_levike(Ovi2 ovi) {

		boolean harmonie78_poikkeava_levike = false;
		String ovimalli = ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue().toLowerCase();
		List<String> harmonie78_poikkeavat_levikkeet = Arrays.asList(
				"katrine sidefelt",
				"tett sidefelt",
				"helt sidefelt",
				"renate sidefelt",
				"helle sidefelt",
				"sotra sidefelt"
		);
		if(harmonie78_poikkeavat_levikkeet.contains(ovimalli)){
			harmonie78_poikkeava_levike = true;
		}
		return harmonie78_poikkeava_levike;
	}
}
