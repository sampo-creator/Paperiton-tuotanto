package fi.edux;

import java.awt.Color;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;

import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletResponse;

import testipackage.ENUMS;
import testipackage.Ovi2;
import testipackage.Oviluonti;
import testipackage.ENUMS.OVILUOKKA;
import testipackage.ENUMS.PARIOVITIETO;
import testipackage.ENUMS.RAKENNE;

import com.lowagie.text.Cell;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.pdf.Barcode128;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.edux.FooterTable;
import fi.edux.Formatointi;
import fi.sentatel.notesorm.Tietokantaolio;

public class Liite_katkaisuluettelo_PDF{
	

	
	public static void katkaisuluettelo_paneeliovet(Vector<Ovi2> tilatut_ovet) {
	try {
		Runtime rt = Runtime.getRuntime(); 
		long free_mem = 0;
		free_mem = rt.freeMemory(); 
		DecimalFormat df = new DecimalFormat("#"); 
		TreeMap<String, Vector<Ovi2>> tiivistetty_ovilista = new TreeMap<String, Vector<Ovi2>>();
		
		LinkedHashMap<String, String> avaimet_rivijarjestyksessa = new LinkedHashMap<String, String>();
		LinkedHashMap<String, String> avaimet_rivijarjestyksessa_tiivistetty = new LinkedHashMap<String, String>();
		
		for(int i = 0; i < tilatut_ovet.size(); ++i){
			Ovi2 ovi = tilatut_ovet.get(i);
			String rivi = Integer.toString((int)ovi.getDokumentin_kentat().get("nro").getDoubleValue());
			boolean on_lc_ovi = Oviluonti.on_lc_ovi(ovi);
			String m1 = Double.toString(ovi.getDokumentin_kentat().get("ovikorkeus").getDoubleValue());
			String m2 = Double.toString(ovi.getDokumentin_kentat().get("ovileveys").getDoubleValue());
			String m3 = ovi.getOviluokka().toString();
			String m4 = ovi.getDokumentin_kentat().get("ovityyppi").getStringValue();
			String m5 = ovi.getRakenne().toString();
			String m6 = ovi.getDokumenttiin_kuulumattomat_kentat().get("vari").getStringValue();
			String m7 = ovi.getPariovitieto().toString();
			String m8 = ovi.getOvikatisyys().toString();
			
			HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi);
			String m9 = varit.get("sisavari");
			String m10 = varit.get("ulkovari");

			String m11 = Boolean.toString(on_lc_ovi);
			String m12 = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
			String m13 = ovi.getDokumenttiin_kuulumattomat_kentat().get("merkki").getStringValue();
			int m14 = (int) ovi.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getDoubleValue();
			int m15 = (int) ovi.getDokumentin_kentat().get("jakopuiden_lkm").getDoubleValue();
			
			String avain = m1 + m2 + m3 + m4 + m5 + m6 + m7 + m8 + m9 + m10 + m11 + m12 + m13 + m14 + m15;
			Vector<Ovi2> ovet = tiivistetty_ovilista.get(avain);
			if(ovet == null){
				ovet = new Vector<Ovi2>();
//				avaimet_rivijarjestyksessa.put(jarjes, avain);
				avaimet_rivijarjestyksessa.put(Integer.toString(i), avain);
			}
//			if(ovet.size() < 1){
				ovet.add(ovi);
//			}
			tiivistetty_ovilista.put(avain, ovet);
			
//			new Piirto3().alusta_kytketty_ovi(ovi);
		}
		
		for(String rivi: avaimet_rivijarjestyksessa.keySet()){
			String avain = avaimet_rivijarjestyksessa.get(rivi);
			if(!avaimet_rivijarjestyksessa_tiivistetty.values().contains(avain)){
				avaimet_rivijarjestyksessa_tiivistetty.put(rivi, avain);
			}
		}
		
		
		FacesContext facesContext = FacesContext.getCurrentInstance();
		// Set response header values
		HttpServletResponse response = (HttpServletResponse) facesContext.getExternalContext().getResponse();
		response.setHeader("Cache-Control", "no-cache");
		response.setDateHeader("Expires", -1);
		response.setContentType("application/pdf");
		String filename = "katkaisuluettelo_" + Liite_kokoonpanoluettelo_PDF.hae_tilaussarja_tiivis(tilatut_ovet);
		response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + ".pdf\"" );
		com.lowagie.text.Document pdfdoc = new com.lowagie.text.Document(PageSize.A4, 36, 36, 85, 55);
		Font font_bold = new com.lowagie.text.Font(1, 11, Font.BOLD);
		Font font_bold_red = new com.lowagie.text.Font(1, 11, Font.BOLD);
		font_bold_red.setColor(Color.RED);
		Font font_normal = new com.lowagie.text.Font(1, 9);
		Font font_small = new com.lowagie.text.Font(1, 7);
		
		Calendar tanaan = Calendar.getInstance();
		Font font_b = new com.lowagie.text.Font(1, 12, Font.BOLD);
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		PdfWriter writer = com.lowagie.text.pdf.PdfWriter.getInstance(pdfdoc,response.getOutputStream());

		//YLÃ„- JA ALATUNNISTEET   ->
		PdfPTable table = new PdfPTable(3);
			table.setTotalWidth(new float[]{174f,174f,174f}); 
			table.getDefaultCell().setBorder(0);
			table.getDefaultCell().setBorderWidthTop(1);
			table.getDefaultCell().setPaddingTop(10);
			table.addCell(Apufunktiot.txt("Edux-ovet Oy\nVälikyläntie 541\n85500 NIVALA",font_small));
			table.addCell(Apufunktiot.txt("www.edux.fi",font_small));
			table.addCell(Apufunktiot.txt("Y-tunnus: 07923924",font_small));
	        FooterTable event = new FooterTable(table);
	        table = new PdfPTable(3);
			table.setTotalWidth(new float[]{200f,280f,38f}); 
			table.getDefaultCell().setBorder(0);
			table.getDefaultCell().setBorderWidthBottom(1);
			table.getDefaultCell().setPadding(10);
			table.getDefaultCell().setPaddingTop(20);
			String solu2 = "Edux-ovet Oy\nPvm: " + sdf.format(tanaan.getTime());
			table.addCell(solu2);
			table.addCell(Apufunktiot.txt("KATKAISULUETTELO", font_b));
//			table.addCell(Apufunktiot.txt(Integer.toString(writer.getPageNumber() + 1),font_normal));
			table.addCell("");	 
			table.completeRow();
	        event.setHeaderTable(table);

	        writer.setPageEvent(event);
	        //<- YLä- JA ALATUNNISTEET
	        

			pdfdoc.open();
			pdfdoc.addCreationDate();
			pdfdoc.addTitle("Katkaisuluettelo"); 
			pdfdoc.addCreator("Edux-ovet Oy");	

			PdfContentByte canvas = writer.getDirectContent();
//			for(String : tiivistetty_ovilista.keySet())
			
			
			for(String rivi: avaimet_rivijarjestyksessa.keySet()){
				Vector<Ovi2> ovet = tiivistetty_ovilista.get(avaimet_rivijarjestyksessa.get(rivi));
//			}
//			
//			
//			for (Map.Entry<String, Vector<Ovi2>> entry : tiivistetty_ovilista.entrySet()){
//				Vector<Ovi2> ovet = entry.getValue();
				Ovi2 eo = ovet.get(0);

				int ovien_lkm = (int) eo.getDokumentin_kentat().get("kpl").getDoubleValue();
				int ovia_yhteensa = 0;
				int oviaukkoja_yhteensa = 0;
				for(Ovi2 o: ovet){
					ovia_yhteensa += (int) o.getDokumentin_kentat().get("kpl").getDoubleValue();
					oviaukkoja_yhteensa += (int) o.getDokumentin_kentat().get("kpl").getDoubleValue();
				}
//				if(eo.getPariovitieto().equals(ENUMS.PARIOVITIETO.TASAJAKOINEN_PARIOVI)){
//					ovien_lkm = ovien_lkm*2;
//					ovia_yhteensa = ovia_yhteensa*2;
//				} 
				//Otsikkorivit
				table = luo_taulukko_otsikolle2(10,10);
				table.getDefaultCell().setBorder(PdfPCell.NO_BORDER);
				table.addCell(Apufunktiot.txt("Tuotantoviikko: " + eo.hae_tuotantoviikko(), font_bold));
				table.completeRow();
//				table.addCell(Apufunktiot.txt("Merkki: " + eo.getDokumentin_kentat().get("merkki").getStringValue() + ", Tilausnumero: " + hae_tilausnro_ja_rivi(eo), font_bold));
//				table.completeRow();
//				table.addCell(Apufunktiot.txt("Asiakas: " + eo.getDokumentin_kentat().get("yhteyshenkilo").getStringValue(), font_bold));
//				table.completeRow();
				for(Ovi2 o: ovet){
					String muuta = " ";

					for(Tietokantaolio lisavaruste: o.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE)){
						String valinta = lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("valinta").getStringValue();
						String valintaid = lisavaruste.getDokumentin_kentat().get("valintaid").getStringValue();
						if(
								//sähkölukon työstö
								Liite_levyluettelo_EXCEL.LISAPUUTA_TUKIVEDINTA_VARTEN.equals(valintaid)
						){
							muuta = muuta + valinta + " ";
						}
					}
					
					String kynnys = o.hae_kynnystieto_kokoonpanolappu();
					String kynnyslisays = "";
					if(kynnys.toLowerCase().contains("planet")){
						kynnyslisays = " (PLANET-KYNNYS)";
					}
					String viivakoodi = o.getDokumentin_kentat().get("viivakoodi").getStringValue();
					PdfPCell viivakoodisolu = Liite_katkaisuluettelo_PDF.createBarcode(canvas, viivakoodi);
					table.addCell(Apufunktiot.txt("Merkki: " + o.getDokumentin_kentat().get("merkki").getStringValue() + ", Ovi: " + hae_tilausnro_ja_rivi(o) + kynnyslisays + muuta, font_bold));
					table.addCell(viivakoodisolu);
				}
				table.setTotalWidth((float)(PageSize.A4.getWidth()*0.85));
				table.setLockedWidth(true);
				table.setSpacingAfter((float) 10);
				table.setSpacingBefore((float) 10);
				String ovitiedot = eo.getOviluokka().toString();
				if(RAKENNE.KYTKETTY.equals(eo.getRakenne())){
					ovitiedot = "Kytketty ovi";
				}
				if(!"".equals(eo.getDokumentin_kentat().get("ovityyppi").getStringValue())){
					ovitiedot = ovitiedot + ", " + eo.getDokumentin_kentat().get("ovityyppi").getStringValue();
				}
				if(!eo.getPariovitieto().equals(ENUMS.PARIOVITIETO.EI_PARIOVI)){
					ovitiedot = ovitiedot + ", " + eo.getPariovitieto().toString();
				}
				if(!"".equals(eo.getRakenne())){
					ovitiedot = ovitiedot + ", " + eo.getRakenne();
				}
				table.addCell(Apufunktiot.txt(ovitiedot, font_bold));
				table.completeRow();
				

				/*String sormijatkamaton = null;
				for(Ovi2 o: ovet){
					sormijatkamaton = o.sormijatkamatonta_puutavaraa();
					
				}
				if(sormijatkamaton != null){
					table.addCell(Apufunktiot.txt(sormijatkamaton, font_bold_red));
					table.completeRow();
				}
				*/
				
				// 1.11.2024 Lisätty sormijatkamaton erikseen karmille ja ovilehdelle. ->
				String sormijatkamaton_ovi = null;
				for(Ovi2 o: ovet){
					sormijatkamaton_ovi = o.sormijatkamatonta_puutavaraa_ovilehdessa();
					
				}
				if(sormijatkamaton_ovi != null){
					table.addCell(Apufunktiot.txt(sormijatkamaton_ovi, font_bold_red));
					table.completeRow();
				}
				
				String sormijatkamaton_karmi = null;
				for(Ovi2 o: ovet){
					sormijatkamaton_karmi = o.sormijatkamatonta_puutavaraa_karmissa();
					
				}
				if(sormijatkamaton_karmi != null){
					table.addCell(Apufunktiot.txt(sormijatkamaton_karmi, font_bold_red));
					table.completeRow();
				}
				// <- 1.11.2024 
				
				if(Oviluonti.on_lc_ovi(eo)){
					table.addCell(Apufunktiot.txt("LC-ovi", font_bold_red));
					table.completeRow();
				}
				
				pdfdoc.add(table);
				table = luo_taulukko(10,10);
				table.addCell(Apufunktiot.txt("osa", font_small));
				table.addCell("");
				table.addCell(Apufunktiot.txt("kätisyys", font_small));
				table.addCell(Apufunktiot.txt("lkm", font_small));
				table.addCell(Apufunktiot.txt("mitta", font_small));
				table.addCell(Apufunktiot.txt("pintakäsittelyväri", font_small));
				table.addCell(Apufunktiot.txt("tilaus/rivit", font_small));
				table.completeRow();
				pdfdoc.add(table);
				if(OVILUOKKA.MUUT.equals(eo.getOviluokka())){
					//KARMIT
					
					
					
					for(int i = 0; i < 1; ++i){
						Ovi2 o = ovet.get(i);
						table = luo_taulukko(0,0);
						table.addCell(Apufunktiot.txt(o.hae_karmitieto_kokoonpanolappu(), font_normal));
						table.addCell(Apufunktiot.txt("Pysty", font_normal));
						table.addCell(Apufunktiot.txt(o.getOvikatisyys().toString(), font_normal));
						table.addCell(Apufunktiot.txt(Integer.toString(oviaukkoja_yhteensa*2), font_normal));
						table.addCell(Apufunktiot.txt(Formatointi.format4(o.getDokumentin_kentat().get("runkopuun_pituus_pystypuu").getDoubleValue()), font_normal));
						table.addCell(Apufunktiot.txt(hae_vari(o), font_normal));
						table.addCell(Apufunktiot.txt(hae_tilausnro_ja_rivi(o), font_normal));
						table.completeRow();
						pdfdoc.add(table);
					}
					for(int i = 0; i < 1; ++i){
						Ovi2 o = ovet.get(i);
						table = luo_taulukko(0,0);
						table.addCell(Apufunktiot.txt(o.hae_karmitieto_kokoonpanolappu(), font_normal));
						table.addCell(Apufunktiot.txt("Vaaka", font_normal));
						table.addCell(Apufunktiot.txt(o.getDokumenttiin_kuulumattomat_kentat().get("enum_katisyys").getEnumerointi().toString(), font_normal));
						table.addCell(Apufunktiot.txt(Integer.toString(oviaukkoja_yhteensa*2), font_normal));
						table.addCell(Apufunktiot.txt(Formatointi.format4(o.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu").getDoubleValue()), font_normal));
						table.addCell(Apufunktiot.txt(hae_vari(o), font_normal));
//						o.getDokumenttiin_kuulumattomat_kentat().get("vari").getStringValue();
						table.addCell(Apufunktiot.txt(hae_tilausnro_ja_rivi(o), font_normal));
						table.completeRow();
						pdfdoc.add(table);
					}
					table = luo_taulukko(10,0);
					table.addCell(Apufunktiot.txt("Yhteensä ", font_normal));
					table.addCell("");
					table.addCell("");
					table.addCell(Apufunktiot.txt(Integer.toString(4*oviaukkoja_yhteensa), font_normal));
//					table.addCell(Apufunktiot.txt(Formatointi.format4((Math.ceil(eo.getKarmin_pituus_vaaka()) + Math.ceil(eo.getKarmin_pituus_pysty())*2) * oviaukkoja_yhteensa), font_normal));
					table.completeRow();
					pdfdoc.add(table);
				}
				if(!OVILUOKKA.MUUT.equals(eo.getOviluokka())){
					//KARMIT
					
					
					for(int i = 0; i < 1; ++i){
						Ovi2 o = ovet.get(i);
						table = luo_taulukko(0,0);
						table.addCell(Apufunktiot.txt(o.hae_karmitieto_kokoonpanolappu(), font_normal));
						table.addCell(Apufunktiot.txt("Pysty", font_normal));
						table.addCell(Apufunktiot.txt(o.getOvikatisyys().toString(), font_normal));
						table.addCell(Apufunktiot.txt(Integer.toString(oviaukkoja_yhteensa*2), font_normal));
						table.addCell(Apufunktiot.txt(Formatointi.format4(Math.ceil(o.getDokumentin_kentat().get("karmin_pituus_pysty").getDoubleValue())), font_normal));
						table.addCell(Apufunktiot.txt(hae_vari(o), font_normal));
						table.addCell(Apufunktiot.txt(hae_tilausnro_ja_rivi(o), font_normal));
						table.completeRow();
						pdfdoc.add(table);
					} 
					for(int i = 0; i < 1; ++i){
						Ovi2 o = ovet.get(i);
						table = luo_taulukko(0,0);
						table.addCell(Apufunktiot.txt(o.hae_karmitieto_kokoonpanolappu(), font_normal));
						table.addCell(Apufunktiot.txt("Vaaka", font_normal));
						table.addCell(Apufunktiot.txt(o.getOvikatisyys().toString(),font_normal));
						if(RAKENNE.SAVUNPOISTOLUUKKU.equals(eo.getRakenne())){
							table.addCell(Apufunktiot.txt(Integer.toString(2*oviaukkoja_yhteensa), font_normal));
						}
						else{
//							table.addCell(Apufunktiot.txt(o.getDokumenttiin_kuulumattomat_kentat().get("enum_katisyys").getEnumerointi().toString(), font_normal));
							table.addCell(Apufunktiot.txt(Integer.toString(oviaukkoja_yhteensa), font_normal));
						}
						table.addCell(Apufunktiot.txt(Formatointi.format4(Math.ceil(o.getDokumentin_kentat().get("karmin_pituus_vaaka").getDoubleValue())), font_normal));
						table.addCell(Apufunktiot.txt(hae_vari(o), font_normal));
//						o.getDokumenttiin_kuulumattomat_kentat().get("vari").getStringValue();
						table.addCell(Apufunktiot.txt(hae_tilausnro_ja_rivi(o), font_normal));
						table.completeRow();
						pdfdoc.add(table);
					}
					table = luo_taulukko(10,0);
					table.addCell(Apufunktiot.txt("Yhteensä ", font_normal));
					table.addCell("");
					table.addCell("");
					table.addCell(Apufunktiot.txt(Integer.toString(3*oviaukkoja_yhteensa), font_normal));
//					table.addCell(Apufunktiot.txt(Formatointi.format4((Math.ceil(eo.getKarmin_pituus_vaaka()) + Math.ceil(eo.getKarmin_pituus_pysty())*2) * oviaukkoja_yhteensa), font_normal));
					table.completeRow();
					pdfdoc.add(table);
					if(ENUMS.PARIOVITIETO.LEVIKE.equals(eo.getPariovitieto()) || PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(eo.getPariovitieto())){
						
	
						String lisatieto = "";
						
						if(RAKENNE.POA_UA.equals(eo.getRakenne()) && PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(eo.getPariovitieto())){
							//RUNKO/PYSTY
							for(int i = 0; i < 1; ++i){
								Ovi2 o = ovet.get(i);
								double runkopuun_leveys_pystypuu = runkopuun_leveys_pystypuu(o);
								table = luo_taulukko(0,0);
								table.addCell(Apufunktiot.txt(o.getDokumenttiin_kuulumattomat_kentat().get("enum_oviluokka").getEnumerointi().toString() + " Runko, levike (" + Formatointi.format4(Math.ceil(o.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue())) + "x" + Formatointi.format4(runkopuun_leveys_pystypuu) + ")", font_normal));
								table.addCell(Apufunktiot.txt("Pysty", font_normal));
								table.addCell(Apufunktiot.txt("", font_normal));
				//				table.addCell(Apufunktiot.txt(Integer.toString(ovien_lkm*2), font_normal));
								
								//lisäys 21.02.2020
								table.addCell(Apufunktiot.txt(Integer.toString(2*ovia_yhteensa), font_normal));
								
								table.addCell(Apufunktiot.txt(Formatointi.format4(o.getDokumentin_kentat().get("runkopuun_pituus_pystypuu").getDoubleValue()), font_normal));
								table.completeRow();
								pdfdoc.add(table);
							}
						}
						else{
							//RUNKO/PYSTY
							for(int i = 0; i < 1; ++i){
								Ovi2 o = ovet.get(i);
								double runkopuun_leveys_pystypuu = runkopuun_leveys_pystypuu(o);
								table = luo_taulukko(0,0);
								table.addCell(Apufunktiot.txt(o.getDokumenttiin_kuulumattomat_kentat().get("enum_oviluokka").getEnumerointi().toString() + " Runko, levike (" + Formatointi.format4(Math.ceil(o.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue())) + "x" + Formatointi.format4(Math.ceil(runkopuun_leveys_pystypuu)) + ")", font_normal));
								table.addCell(Apufunktiot.txt("Pysty", font_normal));
								table.addCell(Apufunktiot.txt("", font_normal));
					//			table.addCell(Apufunktiot.txt(Integer.toString(ovien_lkm*2), font_normal));
								
								//lisäys 21.02.2020
								table.addCell(Apufunktiot.txt(Integer.toString(2*ovia_yhteensa), font_normal));
								
								table.addCell(Apufunktiot.txt(Formatointi.format4(o.getDokumentin_kentat().get("runkopuun_pituus_pystypuu").getDoubleValue()), font_normal));
								table.completeRow();
								pdfdoc.add(table);
							}
						}
						
						table = luo_taulukko(10,0);
						table.addCell(Apufunktiot.txt("Yhteensä ", font_normal));
						table.addCell("");
						table.addCell("");
						table.addCell(Apufunktiot.txt(Integer.toString(2*ovia_yhteensa), font_normal));
	//					table.addCell(Apufunktiot.txt(Formatointi.format4(Math.ceil(eo.getRunkopuun_pituus_pystypuu()*2*ovia_yhteensa)), font_normal));
						table.completeRow();
						pdfdoc.add(table);
						
						//RUNKO/VAAKA
						for(int i = 0; i < 1; ++i){
							table = luo_taulukko(0,0);
							Ovi2 o = ovet.get(i);
							table.addCell(Apufunktiot.txt(o.getDokumenttiin_kuulumattomat_kentat().get("enum_oviluokka").getEnumerointi() + " Runko, levike (" + Formatointi.format4(o.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue()) + "x" + Formatointi.format4(o.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu").getDoubleValue()) + ")", font_normal));
							table.addCell(Apufunktiot.txt("Vaaka", font_normal));
							table.addCell(Apufunktiot.txt("", font_normal));
	//						table.addCell(Apufunktiot.txt(Integer.toString(ovien_lkm*2), font_normal));
							
							//lisäys 21.02.2020
							table.addCell(Apufunktiot.txt(Integer.toString(2*ovia_yhteensa), font_normal));
							
							table.addCell(Apufunktiot.txt(Formatointi.format4(Math.ceil(hae_vaakapuun_pituus_levikeovi(o, o.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu_levikeovi").getDoubleValue()))), font_normal));
							table.completeRow();
							pdfdoc.add(table);
						}
						table = luo_taulukko(10,0);
						table.addCell(Apufunktiot.txt("Yhteensä ", font_normal));
						table.addCell("");
						table.addCell("");
						table.addCell(Apufunktiot.txt(Integer.toString(ovia_yhteensa * 2), font_normal));
	//					table.addCell(Apufunktiot.txt(Formatointi.format4(Math.ceil(eo.getLevike().getRunkopuun_pituus_vaakapuu())*2*ovia_yhteensa), font_normal));
						table.completeRow();
						pdfdoc.add(table);
	
						if(eo.getDokumentin_kentat().get("jakopuiden_lkm").getDoubleValue() > 0){
							//JAKOPUU
							for(int i = 0; i < ovet.size(); ++i){
								Ovi2 o = ovet.get(i);
								table = luo_taulukko(0,0);
								table.addCell(Apufunktiot.txt(o.getDokumenttiin_kuulumattomat_kentat().get("enum_oviluokka").getEnumerointi() + " Runko, levike (" + Formatointi.format4(Math.ceil(o.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue())) + "x" + Formatointi.format4(Math.ceil(o.getDokumentin_kentat().get("runkopuun_leveys_jakopuu").getDoubleValue())) + ")", font_normal));
								table.addCell(Apufunktiot.txt("Jakopuu", font_normal));
								table.addCell(Apufunktiot.txt("", font_normal));
							//	table.addCell(Apufunktiot.txt(Formatointi.format4(ovien_lkm*eo.getDokumentin_kentat().get("jakopuiden_lkm").getDoubleValue()), font_normal));

								//lisäys 21.02.2020
								table.addCell(Apufunktiot.txt(Formatointi.format4(ovia_yhteensa*eo.getDokumentin_kentat().get("jakopuiden_lkm").getDoubleValue()), font_normal));
								
								table.addCell(Apufunktiot.txt(Formatointi.format4(Math.ceil(hae_jakopuun_pituus_levikeovi(o, o.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu_levikeovi").getDoubleValue()))), font_normal));
								table.completeRow();
								pdfdoc.add(table);
							}
							table = luo_taulukko(10,0);
							table.addCell(Apufunktiot.txt("Yhteensä ", font_normal));
							table.addCell("");
							table.addCell("");
							table.addCell(Apufunktiot.txt(Formatointi.format4(ovia_yhteensa*eo.getDokumentin_kentat().get("jakopuiden_lkm").getDoubleValue()), font_normal));
		//					table.addCell(Apufunktiot.txt(Formatointi.format4(Math.ceil(eo.getLevike().getRunkopuun_pituus_jakopuu()) * eo.getDokumentin_kentat().get("jakopuiden_lkm").getDoubleValue() * ovia_yhteensa), font_normal));
							table.completeRow();
							pdfdoc.add(table);
						}
					}
					
	
					//RUNKO/PYSTY
					for(int i = 0; i < 1; ++i){
						Ovi2 o = ovet.get(i);
						double runkopuun_leveys_pystypuu = runkopuun_leveys_pystypuu(o);
						table = luo_taulukko(0,0);
						table.addCell(Apufunktiot.txt(o.getDokumenttiin_kuulumattomat_kentat().get("enum_oviluokka").getEnumerointi() + " Runko (" + Formatointi.format4(Math.ceil(o.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue())) + "x" + Formatointi.format4(Math.ceil(runkopuun_leveys_pystypuu)) + ")", font_normal));
						table.addCell(Apufunktiot.txt("Pysty", font_normal));
						table.addCell(Apufunktiot.txt("", font_normal));
//						table.addCell(Apufunktiot.txt(Integer.toString(ovien_lkm*2), font_normal));
						
						//lisäys 21.02.2020
						table.addCell(Apufunktiot.txt(Integer.toString(2*ovia_yhteensa), font_normal));
						
						table.addCell(Apufunktiot.txt(Formatointi.format4(o.getDokumentin_kentat().get("runkopuun_pituus_pystypuu").getDoubleValue()), font_normal));
						table.completeRow();
						pdfdoc.add(table);
					}
					
					table = luo_taulukko(10,0);
					table.addCell(Apufunktiot.txt("Yhteensä ", font_normal));
					table.addCell("");
					table.addCell("");
					table.addCell(Apufunktiot.txt(Integer.toString(2*ovia_yhteensa), font_normal));
		//			table.addCell(Apufunktiot.txt(Formatointi.format4(Math.ceil(eo.getRunkopuun_pituus_pystypuu()*2*ovia_yhteensa)), font_normal));
					table.completeRow();
					pdfdoc.add(table);
					
					//RUNKO/VAAKA
					for(int i = 0; i < 1; ++i){
						table = luo_taulukko(0,0);
						Ovi2 o = ovet.get(i);
						table.addCell(Apufunktiot.txt(o.getDokumenttiin_kuulumattomat_kentat().get("enum_oviluokka").getEnumerointi() + " Runko (" + Formatointi.format4(o.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue()) + "x" + Formatointi.format4(o.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu").getDoubleValue()) + ")", font_normal));
						table.addCell(Apufunktiot.txt("Vaaka", font_normal));
						table.addCell(Apufunktiot.txt("", font_normal));
	//					table.addCell(Apufunktiot.txt(Integer.toString(ovien_lkm*2), font_normal));
						
						//lisäys 21.02.2020
						table.addCell(Apufunktiot.txt(Integer.toString(2*ovia_yhteensa), font_normal));
						
						table.addCell(Apufunktiot.txt( Formatointi.format4(hae_vaakapuun_pituus_kayntiovi(o, o.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu").getDoubleValue())), font_normal));
						table.completeRow();
						pdfdoc.add(table);
					}
					table = luo_taulukko(10,0);
					table.addCell(Apufunktiot.txt("Yhteensä ", font_normal));
					table.addCell("");
					table.addCell("");
					table.addCell(Apufunktiot.txt(Integer.toString(ovia_yhteensa * 2), font_normal));
		//			table.addCell(Apufunktiot.txt(Formatointi.format4(Math.ceil(eo.getRunkopuun_pituus_vaakapuu())*2*ovia_yhteensa), font_normal));
					table.completeRow();
					pdfdoc.add(table);
	
					if(eo.getDokumentin_kentat().get("jakopuiden_lkm").getDoubleValue() > 0){
						//JAKOPUU
						for(int i = 0; i < 1; ++i){
							Ovi2 o = ovet.get(i);
							table = luo_taulukko(0,0);
							table.addCell(Apufunktiot.txt(o.getDokumenttiin_kuulumattomat_kentat().get("enum_oviluokka").getEnumerointi() + 
									" Runko (" + Formatointi.format4(Math.ceil(o.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue())) + 
									"x" + 
									Formatointi.format4(o.getDokumentin_kentat().get("runkopuun_leveys_jakopuu").getDoubleValue()) + 
									")", font_normal));
							table.addCell(Apufunktiot.txt("Jakopuu", font_normal));
							table.addCell(Apufunktiot.txt("", font_normal));
//							table.addCell(Apufunktiot.txt(Formatointi.format4(ovien_lkm*eo.getDokumentin_kentat().get("jakopuiden_lkm").getDoubleValue()), font_normal));

							//lisäys 21.02.2020
							table.addCell(Apufunktiot.txt(Formatointi.format4(ovia_yhteensa*eo.getDokumentin_kentat().get("jakopuiden_lkm").getDoubleValue()), font_normal));
							
							table.addCell(Apufunktiot.txt(Formatointi.format4(Math.ceil(hae_jakopuun_pituus_kayntiovi(o, o.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu").getDoubleValue()))), font_normal));
	//						table.addCell(Apufunktiot.txt(Formatointi.format4(Math.ceil(hae_vaakapuun_pituus_kayntiovi(o, hae_vaakapuun_pituus_kayntiovi(o, o.getDokumentin_kentat().get("runkopuun_pituus_jakopuu").getDoubleValue())))), font_normal));
							table.completeRow();
							pdfdoc.add(table);
						}
						table = luo_taulukko(10,0);
						table.addCell(Apufunktiot.txt("Yhteensä ", font_normal));
						table.addCell("");
						table.addCell("");
						table.addCell(Apufunktiot.txt(Formatointi.format4(ovia_yhteensa*eo.getDokumentin_kentat().get("jakopuiden_lkm").getDoubleValue()), font_normal));
		//				table.addCell(Apufunktiot.txt(Formatointi.format4(Math.ceil(eo.getDokumentin_kentat().get("runkopuun_pituus_jakopuu").getDoubleValue()) * eo.getDokumentin_kentat().get("jakopuiden_lkm").getDoubleValue() * ovia_yhteensa), font_normal));
						table.completeRow();
						pdfdoc.add(table);
					}

					if(!RAKENNE.SAVUNPOISTOLUUKKU.equals(eo.getRakenne())){
						
						//KYNNYS
						for(int i = 0; i < 1; ++i){
							table = luo_taulukko(0,0);
							Ovi2 o = ovet.get(i);
						//	table.addCell(Apufunktiot.txt(o.getDokumentin_kentat().get("kynnystyyppi").getStringValue(), font_normal));
						//	table.addCell(Apufunktiot.txt("Kynnys: " + o.getDokumenttiin_kuulumattomat_kentat().get("kynnys").getStringValue(), font_normal));
							table.addCell(Apufunktiot.txt(o.hae_kynnystieto_kokoonpanolappu(), font_normal));
							table.addCell("");
							table.addCell("");
							table.addCell(Apufunktiot.txt(df.format(oviaukkoja_yhteensa), font_normal));
							table.addCell(Apufunktiot.txt(Formatointi.format4(hae_kynnyksen_pituus(o, o.getDokumentin_kentat().get("kynnyksen_pituus").getDoubleValue())), font_normal));
							table.addCell("");
		//					table.addCell(Apufunktiot.txt(o.getVari(), font_normal));
							table.addCell(Apufunktiot.txt(hae_tilausnro_ja_rivi(o), font_normal));
							table.completeRow();
							pdfdoc.add(table);
						}
						table = luo_taulukko(10,0);
						table.addCell(Apufunktiot.txt("Yhteensä ", font_normal));
						table.addCell("");
						table.addCell("");
						table.addCell(Apufunktiot.txt(Integer.toString(oviaukkoja_yhteensa), font_normal));
			//			table.addCell(Apufunktiot.txt(df.format(Math.ceil(eo.getKynnyksen_pituus())*oviaukkoja_yhteensa), font_normal));
						table.completeRow();
						pdfdoc.add(table);
					}
				}
				pdfdoc.newPage();
				
			}
		//VALMIS
//		printtaa("vaihe5");
		pdfdoc.close();
//		printtaa("vaihe6");
		facesContext.responseComplete();
//		printtaa("vaihe7");

		free_mem = rt.freeMemory(); 
	
	}

	catch (Exception e1) {
		// TODO Auto-generated catch block
		e1.printStackTrace();
	}
	}
	
//	private static double runkopuun_pituus_vaakapuu(Ovi2 o){
//		if(RAKENNE.KYTKETTY.equals(o.getRakenne())){
//			return o.getDokumentin_kentat().get("runkopuun_leveys_pystypuu2").getDoubleValue();
//		}
//		return o.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu").getDoubleValue();
//	}	
	
	private static double runkopuun_leveys_pystypuu(Ovi2 o){
//		if(RAKENNE.KYTKETTY.equals(o.getRakenne())){
//			return o.getDokumentin_kentat().get("runkopuun_leveys_pystypuu2").getDoubleValue();
//		}
		return o.getDokumentin_kentat().get("runkopuun_leveys_pystypuu").getDoubleValue();
	}	

	public static PdfPTable luo_taulukko_otsikolle2(int spacingafter, int spacingbefore){
		PdfPTable table = new PdfPTable(2);
		try {
			float[] setti = new float[]{4,1};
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
	
	public static String hae_tilausnro_ja_rivi(Ovi2 o){

		int rivi = (int) o.getDokumentin_kentat().get("nro").getDoubleValue();
		String viivakoodi = o.getDokumentin_kentat().get("viivakoodi").getStringValue();
		return o.getDokumentin_kentat().get("tilausnumero").getStringValue() + "/" + rivi /* + ", Viivakoodi: " + viivakoodi*/;
	}
	
	public static String hae_vari(Ovi2 o){
		HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(o, true);
		String sisavari = varit.get("sisavari");
		String ulkovari = varit.get("ulkovari");
		if(OVILUOKKA.PARVEKEOVI.equals(o.getOviluokka())){
			return sisavari;
		}
		else{
			return "SP: " + sisavari + ", UP: " + ulkovari;
		}
	}

	private static double hae_jakopuun_pituus_levikeovi(Ovi2 o, double alkuperainen_pituus){
//		if(OVILUOKKA.PARVEKEOVI.equals(o.getOviluokka()) && PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(o.getPariovitieto())){
//			return alkuperainen_pituus + 116;
//		}
		if(RAKENNE.POA_UA.equals(o.getRakenne()) && PARIOVITIETO.LEVIKE.equals(o.getPariovitieto())){
			return alkuperainen_pituus - 26;
		}
		if(RAKENNE.POA_UA.equals(o.getRakenne()) && PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(o.getPariovitieto())){
			return alkuperainen_pituus - 24-2;
		}
		if(RAKENNE.POA_SA.equals(o.getRakenne()) && PARIOVITIETO.LEVIKE.equals(o.getPariovitieto())){
			return alkuperainen_pituus - 27;
		}
		if(RAKENNE.POA_SA.equals(o.getRakenne()) && PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(o.getPariovitieto())){
			return alkuperainen_pituus - 27;
		}
		return alkuperainen_pituus;
	}
	
	private static double hae_vaakapuun_pituus_levikeovi(Ovi2 o, double alkuperainen_pituus){
		double lc_lisays = 0;
		if(Oviluonti.on_lc_ovi(o)){
			lc_lisays = 50;
		}
		if(RAKENNE.POA_UA.equals(o.getRakenne()) && PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(o.getPariovitieto())){
			if(!Oviluonti.on_lc_ovi(o)){
				return alkuperainen_pituus + lc_lisays + 116-26 + 24;
			}
			return alkuperainen_pituus + lc_lisays + 116-26;
		}
		if(RAKENNE.POA_UA.equals(o.getRakenne()) && PARIOVITIETO.LEVIKE.equals(o.getPariovitieto())){
			if(Oviluonti.on_lc_ovi(o)){
				return alkuperainen_pituus + lc_lisays + 116-26;
			}
			return alkuperainen_pituus + lc_lisays + 114;
		}
		if(RAKENNE.POA_SA.equals(o.getRakenne()) && PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(o.getPariovitieto())){
			return alkuperainen_pituus + 112;
		}
		if(RAKENNE.POA_SA.equals(o.getRakenne()) && PARIOVITIETO.LEVIKE.equals(o.getPariovitieto())){
			return alkuperainen_pituus + 112;
		}
		return alkuperainen_pituus;
	}
	
	private static double hae_jakopuun_pituus_kayntiovi(Ovi2 o, double alkuperainen_pituus){
		
		if(RAKENNE.KYTKETTY.equals(o.getRakenne()) && PARIOVITIETO.EI_PARIOVI.equals(o.getPariovitieto())){
			return alkuperainen_pituus-2;
		}
		
		if(RAKENNE.POA_UA.equals(o.getRakenne()) && PARIOVITIETO.EI_PARIOVI.equals(o.getPariovitieto())){
			return alkuperainen_pituus;
		}
		if(RAKENNE.POA_UA.equals(o.getRakenne()) && PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(o.getPariovitieto())){
			return alkuperainen_pituus;
		}
		if(RAKENNE.POA_UA.equals(o.getRakenne()) && PARIOVITIETO.LEVIKE.equals(o.getPariovitieto())){
			return alkuperainen_pituus;
		}
		if(RAKENNE.POA_SA.equals(o.getRakenne()) && PARIOVITIETO.LEVIKE.equals(o.getPariovitieto())){
			return alkuperainen_pituus;
		}
		return alkuperainen_pituus;
	}
	
	private static double hae_vaakapuun_pituus_kayntiovi(Ovi2 o, double alkuperainen_pituus){

		if(
				RAKENNE.SAVUNPOISTOLUUKKU.equals(o.getRakenne())
		){
			return o.getDokumentin_kentat().get("ovileveys").getDoubleValue() - 92;
		}
		if(
				RAKENNE.KYTKETTY.equals(o.getRakenne())
		){
			return o.getDokumentin_kentat().get("ovileveys").getDoubleValue() - 68;
		}
		double lc_lisays = 0;
		if(Oviluonti.on_lc_ovi(o)){
			lc_lisays = 50;
		}
		if(RAKENNE.POA_UA.equals(o.getRakenne()) && PARIOVITIETO.EI_PARIOVI.equals(o.getPariovitieto())){
			return alkuperainen_pituus + lc_lisays + 111;
		}
		if(RAKENNE.POA_UA.equals(o.getRakenne()) && PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(o.getPariovitieto())){
			if(!Oviluonti.on_lc_ovi(o)){
				return alkuperainen_pituus + lc_lisays + 111-1+1;
			}
			return alkuperainen_pituus + lc_lisays + 111-1;
		}
		if(RAKENNE.POA_UA.equals(o.getRakenne()) && PARIOVITIETO.LEVIKE.equals(o.getPariovitieto())){
			if(Oviluonti.on_lc_ovi(o)){
				return alkuperainen_pituus + lc_lisays + 111-1;
			}
			return alkuperainen_pituus + lc_lisays + 111;
		}
		if(RAKENNE.POA_SA.equals(o.getRakenne()) && PARIOVITIETO.EI_PARIOVI.equals(o.getPariovitieto())){
			return alkuperainen_pituus + 165;
		}
		if(RAKENNE.POA_SA.equals(o.getRakenne()) && PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(o.getPariovitieto())){
			return alkuperainen_pituus + 165;
		}
		if(RAKENNE.POA_SA.equals(o.getRakenne()) && PARIOVITIETO.LEVIKE.equals(o.getPariovitieto())){
			return alkuperainen_pituus + 165;
		}
		return alkuperainen_pituus;
	}
	
	public static double hae_kynnyksen_pituus(Ovi2 o, double alkuperainen_pituus){
//		if(
//				OVILUOKKA.PARVEKEOVI.equals(o.getOviluokka()) 
//				&& 
//				PARIOVITIETO.EI_PARIOVI.equals(o.getPariovitieto())
//				&& 
//				RAKENNE.POA_SA.equals(o.getRakenne())
//		){
//			return alkuperainen_pituus - 197;
//		}
		return alkuperainen_pituus;
	}

public static PdfPTable luo_taulukko(int spacingafter, int spacingbefore){
	PdfPTable table = new PdfPTable(7);
	try {
		float[] setti = new float[]{10,4,3,2,4,4,4};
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
public static PdfPCell createBarcode(PdfContentByte canvas, String code)
throws DocumentException, IOException {
Image code128Image = create_image(canvas, code);
PdfPCell cell = new PdfPCell(code128Image);
//cell.setPaddingTop(10);
cell.setBorder(Cell.NO_BORDER);
cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
cell.setHorizontalAlignment(Element.ALIGN_CENTER);
return cell;
}

public static Image create_image(PdfContentByte canvas, String code) {
	Barcode128 code128 = new Barcode128();
//	code128.setBaseline(-1);
	code128.setSize(9);
	code128.setBarHeight(25f);
	
	code128.setX(1.5f);
	code128.setCode(code);
	code128.setCodeType(Barcode128.CODE128);
	Image code128Image = code128.createImageWithBarcode(canvas, null, null);
	return code128Image;
}
}
