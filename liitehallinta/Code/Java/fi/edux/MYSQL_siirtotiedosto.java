package fi.edux;

//import java.sql.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import javax.faces.context.FacesContext;

import com.ibm.xsp.designer.context.XSPContext;
//import com.lowagie.text.pdf.PdfContentByte;

import testipackage.Ovi2;
import testipackage.Oviluonti;
import testipackage.ENUMS.KATISYYS;
import testipackage.ENUMS.OVILUOKKA;
import testipackage.ENUMS.PARIOVITIETO;
import testipackage.ENUMS.RAKENNE;
import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus.DB_Ovikohtaiset_piirtoasetukset;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus.DB_Ovimallikohtaiset_piirtoasetukset;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.edux.Piirrettavat_muodot.Piirrettava_muoto;
import fi.sentatel.notesorm.Basics;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;
import fi.sentatel.notesorm.TietokantaKasittely.TIETOKANTALUOKKA_ASETUS;
import fi.sentatel.notesorm.Tietokantaolio.DOKUMENTIN_KENTTATYYPPI;

public class MYSQL_siirtotiedosto {

	
	private static final String VIIVAKOODI_ETULIITE_KARMI = "K";
	
	public static List<Ovi2> testiovet(){
		//massiivipuurakenne
		String tulostettava_rakenne = "7631005B84ECA008C225809700221FAD";
		String ovimalliid = "E159A549E2E8F2C2C2257F6A004D73CA";
		List<Ovi2> testiovet = new Vector<Ovi2>();
		HashMap<String, String> valinnat = TietokantaKasittelyCustom.hae_otsikot();
			
			
			for(int i = 1; i < 5; ++i){

				Ovi2 ovi = new Ovi2();
//				ovi.getDokumentin_kentat().get("lasivahvuus").setStringValue("100A687ED0E2834EC2258027004328E4");
				ovi.getDokumentin_kentat().get("ovirakenne").setStringValue(tulostettava_rakenne);
				ovi.getDokumentin_kentat().get("ovimalli").setStringValue(ovimalliid);
				ovi.getDokumentin_kentat().get("nro").setDoubleValue(i);
				
				//alustetaan kentät enumerointeja varten
				List<String> enum_kenttanimet = Arrays.asList(
						"enum_oviluokka", 
						"enum_ovirakenne",
						"enum_katisyys",
						"enum_tayslasinen",
						"enum_pariovitieto",
						"enum_lasitus"
				);

				List<String> oven_koodikentat =  Arrays.asList(
						"pintahelat", //kokoonpanoluettelossa ok
						"lasitus", //ei kokoonpanoluettelossa
						"karmisyvyys",//kokoonpanoluettelossa ok
						"paneeli", //kokoonpanoluettelossa ok
						"paneeli2", //kokoonpanoluettelossa ok
						"lasiaukko", //ei kokoonpanoluettelossa 
						"lasiaukkokorkeus", //ei kokoonpanoluettelossa 
						"ovirakenne",
						"ovimalli",
						"ovityyppi",
						"lasivahvuus",
						"painike", //kokoonpanoluettelossa ok
						"lukkorunko", //kokoonpanoluettelossa ok
						"vari", //kokoonpanoluettelossa ok
						"kaksivari", //kokoonpanoluettelossa ok
						"vari2" //kokoonpanoluettelossa ok
				);

				List<String> oven_koodikentat2 =  Arrays.asList(
						"merkki",
						"tilausnumero",
						"yhteyshenkilo"
				);
				
				int max_leveys = 890;
				int max_korkeus = 2090;
				if(max_korkeus < 0.1){
					max_korkeus = 2090;
				}
				if(max_leveys < 0.1){
					max_leveys = 990;
				}
				int max_leveys_x2 = max_leveys*2;;
				
				ovi.getDokumentin_kentat().get("ovileveys").setDoubleValue(max_leveys_x2);
				ovi.getDokumentin_kentat().get("ovileveys").setStringValue(Integer.toString(max_leveys_x2));
				ovi.getDokumentin_kentat().get("ovikorkeus").setDoubleValue(max_korkeus);
				ovi.getDokumentin_kentat().get("ovikorkeus").setStringValue(Integer.toString(max_korkeus));

				
				for(String enum_kenttanimi: enum_kenttanimet){
					Dokumentin_kentta kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.ENUMEROINTI);
					ovi.getDokumenttiin_kuulumattomat_kentat().put(enum_kenttanimi, kentta);
				}
				for(String enum_kenttanimi: oven_koodikentat){
					Dokumentin_kentta kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					ovi.getDokumenttiin_kuulumattomat_kentat().put(enum_kenttanimi, kentta);
				}
				ovi.getDokumenttiin_kuulumattomat_kentat().get("lasivahvuus").setStringValue("Sisin ja uloin 4mm karkaistu");
				for(String enum_kenttanimi: oven_koodikentat2){
					Dokumentin_kentta kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					ovi.getDokumentin_kentat().put(enum_kenttanimi, kentta);
				}


				ovi.getDokumentin_kentat().get("oviluokka").setStringValue(Asetushallinta.hae_oviluokka_ovimallin_perusteella(ovimalliid));
				ovi.getSisalto().put(TIETOKANTALUOKKA.LISAVARUSTE, new Vector<Tietokantaolio>());
//				String pariovi = pariovityyppi.substring(0, pariovityyppi.indexOf("|"));
				String pariovi = "";
				if("".equals(pariovi)){
					ovi.getDokumentin_kentat().get("ovileveys").setDoubleValue(max_leveys);
					ovi.getDokumentin_kentat().get("ovileveys").setStringValue(Integer.toString(max_leveys));
				}
//				String katisyys = pariovityyppi.substring(pariovityyppi.indexOf("|") + 1, pariovityyppi.length());
				ovi.getDokumentin_kentat().get("pariovi").setStringValue(pariovi);
				ovi.getDokumentin_kentat().get("ovikatisyys").setStringValue("oikea");
				ovi.getDokumentin_kentat().get("levike").setStringValue("10");
				ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").setStringValue(valinnat.get(ovimalliid));
				ovi.getDokumenttiin_kuulumattomat_kentat().get("ovirakenne").setStringValue(valinnat.get(tulostettava_rakenne));
				

				Dokumentin_kentta lasituskentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.ENUMEROINTI);
				if(!OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())){
					lasituskentta.setStringValue("kirkas");
				}
				ovi.getDokumenttiin_kuulumattomat_kentat().put("lasitus", lasituskentta);
				
				
				ovi.getDokumentin_kentat().get("kpl").setDoubleValue(1);
				ovi.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").setDoubleValue(20);
				Oviluonti.tayta_ovitiedot(ovi);
				ovi.getDokumentin_kentat().get("yhteyshenkilo").setStringValue("HANKASALMEN OPINSAUNA");
				ovi.getDokumentin_kentat().get("tilausnumero").setStringValue("1035151");
				ovi.getDokumentin_kentat().get("nro").setDoubleValue(1);

				List<Tietokantaolio> ovimallikohtaiset_lasikoot = Liite_lasitilaus_EXCEL.hae_ovimallikohtaiset_lasikoot(ovi);
				if(ovimallikohtaiset_lasikoot.size() > 0){
					String kiinnitystyyppi = ovimallikohtaiset_lasikoot.get(0).getDokumentin_kentat().get("kiinnitystyyppi").getStringValue();
		        	if("karmissa_kiinni".equals(kiinnitystyyppi)){
		        		ovi.getDokumentin_kentat().get("lasiaukkokorkeus").setStringValue("1000");
		        		ovi.getDokumentin_kentat().get("lasiaukkokorkeus").setDoubleValue(1000);
		        	}
				}
				if(OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())){
	        		ovi.getDokumentin_kentat().get("lasiaukkokorkeus").setStringValue("");
	        		ovi.getDokumentin_kentat().get("lasiaukkokorkeus").setDoubleValue(1190);
//	    			ovi.getDokumenttiin_kuulumattomat_kentat().get("enum_tayslasinen").setEnumerointi(TAYSLASINEN.KYLLA);
				}
				testiovet.add(ovi);
			}
			

		return testiovet;
	}
	
	private static String laskurista_viivakoodi(double laskuri){

		String barcode2 = Integer.toString((int) laskuri);
		int nollien_maara2 = 6 - barcode2.length();
		for(int i = 0; i < nollien_maara2; ++i){
			barcode2 = "0" + barcode2;
		}
		return barcode2;
	}

	public static void laheta_tiedot(List<Ovi2> valitut_ovet) {

		try {
			Connection yhteys = null; // Tietokantayhteys
			FacesContext facesContext = FacesContext.getCurrentInstance();
			XSPContext context = XSPContext.getXSPContext(facesContext);
			String contexturl = context.getUrl().toString();
			
			if(contexturl.contains("Edux_liitehallinta.nsf")){
			    valitut_ovet = testiovet();
			}
			try{
			    yhteys = MySQLYhteys.avaa();
			
		

				//tuotantoympäristö
				if(!contexturl.contains("Edux_liitehallinta.nsf")){
					HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(Asetushallinta.hae_kaikki_ovimallikohtaiset_lasikoot(), "ovimalli");
					
					Tietokantaolio viivakoodilaskuri = TietokantaKasittelyHelper.hae_asetus_hakuavaimena_asetusid(TietokantaKasittelyCustom.ASETUS_VIIVAKOODI, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
					if(viivakoodilaskuri != null){
						double laskuri = viivakoodilaskuri.getDokumentin_kentat().get("jarjestysnumero").getDoubleValue();
				//		double laskuri_muuttumaton = viivakoodilaskuri.getDokumentin_kentat().get("jarjestysnumero").getDoubleValue();
						for(Ovi2 ovi: valitut_ovet){

							++laskuri;
							viivakoodilaskuri.getDokumentin_kentat().get("jarjestysnumero").setDoubleValue(laskuri);
							viivakoodilaskuri.tallenna_kaikki_tiedot();
								
							String barcode = ovi.getDokumentin_kentat().get("viivakoodi").getStringValue();
							if("".equals(barcode.trim())){
								barcode = laskurista_viivakoodi(laskuri);
							}
							String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
							double tilausnumero_d = ovi.getDokumentin_kentat().get("tilausnumero").getDoubleValue();

							//reklamaatioille tilausnumero numeerisesta kentästä
							//							if(tilausnumero_d > 0){
//								tilausnumero = Integer.toString((int) tilausnumero_d);
//							}
							Integer til_nro = null;
							try{
								if(tilausnumero != null){
									if(!tilausnumero.contains("/")){
										til_nro = Integer.parseInt(tilausnumero);
									}
									else{
										til_nro = Integer.parseInt(tilausnumero.substring(0,tilausnumero.indexOf("/")));
									}
								}
							}
							catch(Exception e){
								
							}
							MYSQL_siirtotiedosto.kasittele_rivi(yhteys, ovi, barcode, tilausnumero, til_nro);
							
							MYSQL_siirtotiedosto.kasittele_kayntiovi(yhteys, ovi, barcode, tilausnumero, til_nro);
							
							MYSQL_siirtotiedosto.kirjoita_plc_ohjelmat(yhteys, ovi, barcode);

							String viivakoodi_levike = ovi.getDokumentin_kentat().get("viivakoodi_levike").getStringValue();
							if(PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto()) || PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())){
								
								++laskuri;
								viivakoodilaskuri.getDokumentin_kentat().get("jarjestysnumero").setDoubleValue(laskuri);
								viivakoodilaskuri.tallenna_kaikki_tiedot();
								
								if("".equals(viivakoodi_levike.trim())){
									viivakoodi_levike = laskurista_viivakoodi(laskuri);
								}
								MYSQL_siirtotiedosto.kasittele_levikeovi(yhteys, ovi, viivakoodi_levike, tilausnumero, til_nro);
							}
							String ovimalli = ovi.getDokumentin_kentat().get("ovimalli").getStringValue();
//							String ovimalli_selko = ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue();
							ovi.getDokumentin_kentat().get("viivakoodi").setStringValue(barcode);
							ovi.getDokumentin_kentat().get("viivakoodi_levike").setStringValue(viivakoodi_levike);
							ovi.tallenna_kaikki_tiedot();
							
							List<Tietokantaolio> ovimallikohtaiset_lasikoot = lasikootByOvimalliId.get(ovimalli);
							if(ovimallikohtaiset_lasikoot != null){
								MYSQL_siirtotiedosto.kirjoita_oven_ikkunoiden_koordinaatit_tietokantaa(yhteys, ovi, ovimallikohtaiset_lasikoot, barcode);
							}
						}
					}
				}

				//testiympäristö
				if(contexturl.contains("Edux_liitehallinta.nsf")){
					Tietokantaolio viivakoodilaskuri = TietokantaKasittelyHelper.hae_asetus_hakuavaimena_asetusid(TietokantaKasittelyCustom.ASETUS_VIIVAKOODI, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
					if(viivakoodilaskuri != null){
						double laskuri = viivakoodilaskuri.getDokumentin_kentat().get("jarjestysnumero").getDoubleValue();
						for(Ovi2 ovi: valitut_ovet){
//							String viivakoodi = MYSQL_siirtotiedosto.kasittele_ovi(yhteys, ovi, laskuri);
							++laskuri;
							viivakoodilaskuri.getDokumentin_kentat().get("jarjestysnumero").setDoubleValue(laskuri);
							viivakoodilaskuri.tallenna_kaikki_tiedot();
//							ovi.getDokumentin_kentat().get("viivakoodi").setStringValue(viivakoodi);
							ovi.tallenna_kaikki_tiedot();
						}
					}
				}
			}
			catch(Exception e){
				e.printStackTrace();
			}
			
			if (yhteys != null) {
				yhteys.close();
				System.runFinalization();
				System.gc();
			}
		}catch(Exception e) {
			e.printStackTrace();
		}
	}
	

	public static double round(double value, int places) {
	    if (places < 0) throw new IllegalArgumentException();

	    BigDecimal bd = new BigDecimal(value);
	    bd = bd.setScale(places, RoundingMode.HALF_UP);
	    return bd.doubleValue();
	}
		
	private static void create_offerrow(Connection c, Ovi2 ovi, boolean levike, String tilausnumero, int til_nro){
		String malli = ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue();
		String merkki = ovi.getDokumentin_kentat().get("merkki").getStringValue();
		String asiakkaan_nimi = ovi.getDokumentin_kentat().get("yhteyshenkilo").getStringValue();
		String rakenne = ovi.getRakenne().toString();
		KATISYYS ovikatisyys = ovi.getOvikatisyys();
		String katisyys = "";
		if(KATISYYS.OIKEA.equals(ovikatisyys)){
			katisyys = "O";
			if(RAKENNE.POA_SA.equals(ovi.getRakenne())){
				katisyys = "SAO";
			}
		}
		if(KATISYYS.VASEN.equals(ovikatisyys)){
			katisyys = "V";
			if(RAKENNE.POA_SA.equals(ovi.getRakenne())){
				katisyys = "SAV";
			}
		}
		
	//	String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
		String oviluokka = ovi.getDokumentin_kentat().get("oviluokka").getStringValue();
		int osa = 1;
		int rivi = (int) ovi.getDokumentin_kentat().get("nro").getDoubleValue();
		int kpl = (int) ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
		int karmikorkeus = (int) ovi.getDokumentin_kentat().get("ovikorkeus").getDoubleValue();
		int karmileveys = (int) ovi.getDokumentin_kentat().get("ovileveys").getDoubleValue();
		
		double ovilehden_leveys = ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu").getDoubleValue() + 2*ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu").getDoubleValue();
		double ovilehden_korkeus = ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu").getDoubleValue();
		double ovilehden_leveys_final = ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue();
		double ovilehden_korkeus_final = ovi.getDokumentin_kentat().get("ovilehden_korkeus").getDoubleValue();
		String IsSecondaryDoor = "no";
		if(levike){
			ovilehden_leveys = ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu_levikeovi").getDoubleValue() + 2*ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu").getDoubleValue();
			ovilehden_leveys_final = ovi.getDokumentin_kentat().get("ovilehden_leveys_levikeovi").getDoubleValue();
			IsSecondaryDoor = "yes";
		}
		double pintalevyn_paksuus = ovi.getDokumentin_kentat().get("pintalevyn_vahvuus").getDoubleValue();
		double runkopuun_paksuus = (int) ovi.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue();
		double ovipaksuus = runkopuun_paksuus + pintalevyn_paksuus*2;
		ovipaksuus = round(ovipaksuus, 2);
		String maalityyppi = "2";
//		String puristusholkki = "";

		HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi);
		String ulkovari = varit.get("ulkovari");
		String sisavari = varit.get("sisavari");
		
		//Maalauskonetta varten muutos
		if(ulkovari.toLowerCase().contains("valkoinen") && !ulkovari.toLowerCase().contains("peittomaali")){
			ulkovari = "NCS S 0502 Y";
		}
		if(sisavari.toLowerCase().contains("valkoinen") && !sisavari.toLowerCase().contains("peittomaali")){
			sisavari = "NCS S 0502 Y";
		}
		
		String linja = "1";
		if(OVILUOKKA.ULKO_OVI.equals(ovi.getOviluokka())){
			linja = "2";
		}
		if(OVILUOKKA.SISAOVI.equals(ovi.getOviluokka())){
			linja = "2";
		}
		//Viennin ovet linjalle 1
		if("Viennin ovet".equals(oviluokka)){
			linja = "1";
		}
		
		
		String sql = "";

		sql += "insert into offerrow (Hand, customer_name, mark, OrderNo, PartNo, RowNo, Product, Pieces, WidthDoorFinal, WidthDoor, HeightDoorFinal, HeightDoor, ThicknessDoor, FrameWidth, FrameHeight, InsideColor, OutsideColor, PaintType, IsSecondaryDoor, Line,DoorStructure,DoorClass,OrderNoText)";
		sql += " values"; 
		sql += "(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);";
		
		try {
			PreparedStatement ps = c.prepareStatement(sql);
			ps.setString(1, katisyys);
			ps.setString(2, asiakkaan_nimi);
			ps.setString(3, merkki);
			ps.setInt(4, til_nro);
			ps.setInt(5, osa);
			ps.setInt(6, rivi);
			ps.setString(7, malli);
			ps.setInt(8, kpl);
			ps.setDouble(9, ovilehden_leveys_final);
			ps.setDouble(10, ovilehden_leveys);
			ps.setDouble(11, ovilehden_korkeus_final);
			ps.setDouble(12, ovilehden_korkeus);
			ps.setDouble(13, ovipaksuus);
			ps.setDouble(14, karmileveys);
			ps.setDouble(15, karmikorkeus);
			ps.setString(16, sisavari);
			ps.setString(17, ulkovari);
			ps.setString(18, maalityyppi);
			ps.setString(19, IsSecondaryDoor);
			ps.setString(20, linja);
			ps.setString(21, rakenne);
			ps.setString(22, oviluokka);
			ps.setString(23, tilausnumero);
			ps.execute();
			ps.close();
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
//		return sql;
	}
	
	
	private static String create_workqueue(Connection c, Ovi2 ovi, String barcode, boolean levike, String tilausnumero, int til_nro){

	//	String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
		int osa = 1;
		int kpl = (int) ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
		int rivi = (int) ovi.getDokumentin_kentat().get("nro").getDoubleValue();

		String IsSecondaryDoor = "no";
		if(levike){
			IsSecondaryDoor = "yes";
		}
		
		String sql = "";
//		sql += "insert into workqueue (OrderNo,PartNo,RowNo,Seq,Barcode,RFID,WorkQueueType,Pieces,Status,UserAck,SortingOrder,Factory,Line,PhaseInfo,WorkText,Priority, DateAck,IsSecondaryDoor)";
//		sql += "values "; 
//		for(int seq = 1; seq <= kpl; ++seq){
//			sql += "(" + tilausnumero + "," +  osa + ", " + rivi + "," + seq  + ",'" + barcode + "',-1,5,1,0,'siirto',0,0,2,'','',0, now()),'" + IsSecondaryDoor + "'";
//		}
//		if(kpl > 0){
//			sql = sql.substring(0, sql.length() - 1);
//		}
//		sql += ";";
		sql += "insert into workqueue (OrderNo,PartNo,RowNo,Seq,Barcode,RFID,WorkQueueType,Pieces,Status,UserAck,SortingOrder,Factory,Line,PhaseInfo,WorkText,Priority, DateAck,IsSecondaryDoor,OrderNoText)";
		sql += " values(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);";
		
		for(int seq = 1; seq <= kpl; ++seq){
			// 1) Oven rivi
			try {
				lisaa_workqueue_rivi(c, sql, barcode, til_nro, osa, rivi, seq, IsSecondaryDoor, tilausnumero);
			} catch (SQLException e) {
				e.printStackTrace();
			}
			// 2) Karmin rivi: muuten sama kuin ovella, mutta viivakoodin
			//    alkuun K. Pariovella karmi on yhteinen, joten karmirivi
			//    tehdään vain käyntiovelle (ei levikeovelle).
			if(!levike){
				String karmin_viivakoodi = VIIVAKOODI_ETULIITE_KARMI + barcode;
				try {
					lisaa_workqueue_rivi(c, sql, karmin_viivakoodi, til_nro, osa, rivi, seq, IsSecondaryDoor, tilausnumero);
				} catch (SQLException e) {
					System.out.println("MYSQL_siirtotiedosto: karmin workqueue-rivin lisäys epäonnistui (" + karmin_viivakoodi + "): " + e.getMessage());
				}
			}
		}
		
		return sql;
	}
	
	private static void lisaa_workqueue_rivi(Connection c, String sql, String viivakoodi, int til_nro, int osa, int rivi, int seq, String IsSecondaryDoor, String tilausnumero) throws SQLException{
		PreparedStatement ps = c.prepareStatement(sql);
		try {
			ps.setInt(1, til_nro);
			ps.setInt(2, osa);
			ps.setInt(3, rivi);
			ps.setInt(4, seq);
			ps.setString(5, viivakoodi);
			ps.setInt(6, -1);
			ps.setInt(7, 5);
			ps.setInt(8, 1);
			ps.setInt(9, 0);
			ps.setString(10, "siirto");
			ps.setInt(11, 0);
			ps.setInt(12, 0);
			ps.setInt(13, 2);
			ps.setString(14, "");
			ps.setString(15, "");
			ps.setInt(16, 0);
			ps.setTimestamp(17,new Timestamp(System.currentTimeMillis()));
			ps.setString(18, IsSecondaryDoor);
			ps.setString(19, tilausnumero);
			ps.execute();
		} finally {
			ps.close();
		}
	}
		
		/*
		try {
			for(int seq = 1; seq <= kpl; ++seq){
				PreparedStatement ps = c.prepareStatement(sql);
				ps.setInt(1, til_nro);
				ps.setInt(2, osa);
				ps.setInt(3, rivi);
				ps.setInt(4, seq);
				ps.setString(5, barcode);
				ps.setInt(6, -1);
				ps.setInt(7, 5);
				ps.setInt(8, 1);
				ps.setInt(9, 0);
				ps.setString(10, "siirto");
				ps.setInt(11, 0);
				ps.setInt(12, 0);
				ps.setInt(13, 2);
				ps.setString(14, "");
				ps.setString(15, "");
				ps.setInt(16, 0);
				ps.setTimestamp(17,new Timestamp(System.currentTimeMillis()));
				ps.setString(18, IsSecondaryDoor);
				ps.setString(19, tilausnumero);
				ps.execute();
				ps.close();
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return sql;
	}*/


	private static void create_offer(Ovi2 ovi, Connection yhteys, String tilausnumero, int tilnro){

//		String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
		String merkki = ovi.getDokumentin_kentat().get("merkki").getStringValue();
		String asiakkaan_nimi = ovi.getDokumentin_kentat().get("yhteyshenkilo").getStringValue();
//		int tilausnumero_int = 0;
		try{
			String sql = "insert into offer (OrderNo,CustomerName,OfferMark,PartNo,OrderNoText) values(?,?,?,?,?);";
			PreparedStatement ps = yhteys.prepareStatement(sql);
			ps.setInt(1, tilnro);
			ps.setString(2, asiakkaan_nimi);
			ps.setString(3, merkki);
			ps.setInt(4, 0);
			ps.setString(5, tilausnumero);
			ps.execute();
		}
		catch(SQLException e){
			//Empty block to not fill log files with trucation exceptions
		}
		catch(Exception e){
			e.printStackTrace();
		}
//		String sql = "";
//		sql += "values "; 
//		sql += "(" + tilausnumero_int + "," +  asiakkaan_nimi + ", " + merkki + ");";
		
	}
	
	private static void create_barcode(Connection c, Ovi2 ovi, String barcode, boolean levike, String tilausnumero, int til_nro){

//		String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
		int osa = 1;
		int kpl = (int) ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
		int rivi = (int) ovi.getDokumentin_kentat().get("nro").getDoubleValue();

		String IsSecondaryDoor = "no";
		if(levike){
			IsSecondaryDoor = "yes";
		}
		
//		String sql = "";
//		sql += "insert into barcodes (Barcode,OrderNo,PartNo,RowNo,Seq,IsSecondaryDoor)";
//		sql += "values "; 
//		for(int seq = 1; seq <= kpl; ++seq){
//			sql += "(" + barcode + "," + tilausnumero + "," +  osa + ", " + rivi + "," + seq  + "),";
//		}
//		if(kpl > 0){
//			sql = sql.substring(0, sql.length() - 1);
//		}
//		sql += ";";
//		

		try {
			for(int seq = 1; seq <= kpl; ++seq){
				String sql = "insert into barcodes (Barcode,OrderNo,PartNo,RowNo,Seq,IsSecondaryDoor,OrderNoText) values(?,?,?,?,?,?,?)";
				PreparedStatement ps = c.prepareStatement(sql);
				ps.setString(1, barcode);
				ps.setInt(2, til_nro);
				ps.setInt(3, osa);
				ps.setInt(4, rivi);
				ps.setInt(5, seq);
				ps.setString(6, IsSecondaryDoor);
				ps.setString(7, tilausnumero);
				ps.execute();
				ps.close();
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
//		return sql;
	}
	
	private static void kasittele_rivi(Connection yhteys, Ovi2 ovi, String viivakoodi, String tilausnumero, int til_nro){
		try {
//			String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
			int osa = 1;
			int rivi = (int) ovi.getDokumentin_kentat().get("nro").getDoubleValue();
			
			//käsitellään ovi
			String sql = "";
			sql = "SELECT * FROM offer WHERE OrderNo = ?;";
			PreparedStatement ps = yhteys.prepareStatement(sql);
			ps.setInt(1, til_nro);
			ResultSet rs = ps.executeQuery();
//			ResultSet rs = statement.executeQuery(sql);
			boolean tilaus_loytyy = false;
			while(rs.next()){
				tilaus_loytyy = true;
				break;
			}
			if(!tilaus_loytyy){
				create_offer(ovi, yhteys, tilausnumero, til_nro);
			}
			
			//delete all previous offerrows and workqueue
			sql="DELETE FROM offerrow WHERE OrderNoText=? AND RowNo=? AND PartNo=?";
			ps = yhteys.prepareStatement(sql);
			ps.setString(1, tilausnumero);
			ps.setInt(2, rivi);
			ps.setInt(3, osa);
			ps.execute();
			sql="DELETE FROM workqueue WHERE OrderNoText=? AND RowNo=? AND PartNo=?";
			ps = yhteys.prepareStatement(sql);
			ps.setString(1, tilausnumero);
			ps.setInt(2, rivi);
			ps.setInt(3, osa);
			ps.execute();
			sql="DELETE FROM barcodes WHERE OrderNoText=? AND RowNo=? AND PartNo=?";
			ps = yhteys.prepareStatement(sql);
			ps.setString(1, tilausnumero);
			ps.setInt(2, rivi);
			ps.setInt(3, osa);
			ps.execute();
			sql="DELETE FROM windows WHERE barcode=?";
			ps = yhteys.prepareStatement(sql);
			ps.setInt(1, Integer.parseInt(viivakoodi));
			ps.execute();
			
			ps.close();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	private static void kasittele_levikeovi(Connection yhteys, Ovi2 ovi, String barcode, String tilausnumero, int til_nro){
		try {
			
			//käsitellään ovi
//			String sql = "";
//			Statement statement = yhteys.createStatement();

			create_offerrow(yhteys, ovi, true, tilausnumero, til_nro);
//			statement.execute(sql);
			create_workqueue(yhteys, ovi, barcode,true, tilausnumero, til_nro);
//			statement.execute(sql);
			create_barcode(yhteys, ovi, barcode, true, tilausnumero, til_nro);
	} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
//		return null;
	}
	
	private static void kasittele_kayntiovi(Connection yhteys, Ovi2 ovi, String barcode, String tilausnumero, int til_nro){
		try {
			
			//käsitellään ovi
//			String sql = "";
//			Statement statement = yhteys.createStatement();

			create_offerrow(yhteys, ovi, false, tilausnumero, til_nro);
//			statement.execute(sql);
			create_workqueue(yhteys, ovi, barcode, false, tilausnumero, til_nro);
//			statement.execute(sql);
			create_barcode(yhteys, ovi, barcode, false, tilausnumero, til_nro);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
//		return null;
	}
//	
//	private static String luo_windows_taulu(){
//		return "CREATE TABLE IF NOT EXISTS windows(window_id int(11) NOT NULL AUTO_INCREMENT, barcode int(11) NOT NULL, x1 int(11) NOT NULL, y1 int(11) NOT NULL, x2 int(11) NOT NULL, y2 int(11) NOT NULL, PRIMARY KEY (window_id));";
//	}
//	
//	
//	private static String luo_barcodes_taulu(){
//		String sql = "";
//		sql += "CREATE TABLE IF NOT EXISTS barcodes (";
//		sql += "BarcodeId int(11) NOT NULL AUTO_INCREMENT,";
//		sql += "Barcode int(11) NOT NULL,";
//		sql += "OrderNo int(11) NOT NULL,";
//		sql += "PartNo int(11) NOT NULL,";
//		sql += "RowNo int(11) NOT NULL,";
//		sql += "Seq int(11) DEFAULT NULL,";
//		sql += "CreateDate datetime DEFAULT NULL,";
//		sql += "ChangeDate datetime DEFAULT NULL,";
//		sql += "SubRowNo int(11) DEFAULT NULL,";
//		sql += "PRIMARY KEY (BarcodeId)";
//		sql += ");";
//		return sql;
//	}
//
//	
//	private static String luo_offerrow_taulu(){
//		String sql = "";
//		sql += "CREATE TABLE IF NOT EXISTS offerrow (";
//		sql += "OfferRowId int(11) NOT NULL AUTO_INCREMENT,";
//		sql += "OrderNo int(11) NOT NULL DEFAULT '0',";
//		sql += "PartNo int(11) NOT NULL DEFAULT '0',";
//		sql += "RowNo int(11) NOT NULL DEFAULT '0',";
//		sql += "Serie varchar(100) COLLATE utf8_swedish_ci DEFAULT ' ',";
//		sql += "Letter varchar(100) COLLATE utf8_swedish_ci DEFAULT ' ',";
//		sql += "Product varchar(100) COLLATE utf8_swedish_ci DEFAULT ' ',";
//		sql += "Pieces decimal(8,2) DEFAULT '0.00',";
//		sql += "WidthDoor decimal(8,2) DEFAULT '0.00',";
//		sql += "HeightDoor decimal(8,2) DEFAULT '0.00',";
//		sql += "WidthDoorFinal decimal(8,2) DEFAULT '0.00',";
//		sql += "HeightDoorFinal decimal(8,2) DEFAULT '0.00',";
//		sql += "ThicknessDoor decimal(8,2) DEFAULT '0.00',";
//		sql += "FrameWidth decimal(8,2) DEFAULT '0.00',";
//		sql += "FrameHeight decimal(8,2) DEFAULT '0.00',";
//		sql += "FrameThickness decimal(8,2) DEFAULT '0.00',";
//		sql += "FrameDepth decimal(8,2) DEFAULT '0.00',";
//		sql += "InsideColor varchar(100) COLLATE utf8_swedish_ci DEFAULT ' ',";
//		sql += "OutsideColor varchar(100) COLLATE utf8_swedish_ci DEFAULT ' ',";
//		sql += "WCross varchar(20) COLLATE utf8_swedish_ci DEFAULT '',";
//		sql += "PaintType varchar(20) COLLATE utf8_swedish_ci DEFAULT '0',";
//		sql += "Hand varchar(100) COLLATE utf8_swedish_ci DEFAULT ' ',";
//		sql += "Type varchar(100) COLLATE utf8_swedish_ci DEFAULT '0',";
//		sql += "SurfaceType varchar(20) COLLATE utf8_swedish_ci DEFAULT ' ',";
//		sql += "Line varchar(100) COLLATE utf8_swedish_ci DEFAULT '0',";
//		sql += "Factory varchar(100) COLLATE utf8_swedish_ci DEFAULT ' ',";
//		sql += "InsideFerrule varchar(100) COLLATE utf8_swedish_ci DEFAULT ' ',";
//		sql += "OutsideFerrule varchar(100) COLLATE utf8_swedish_ci DEFAULT ' ',";
//		sql += "Handle varchar(100) COLLATE utf8_swedish_ci DEFAULT ' ',";
//		sql += "GlassHeight decimal(8,2) DEFAULT '0.00',";
//		sql += "GlassWidth decimal(8,2) DEFAULT '0.00',";
//		sql += "GlassType varchar(100) COLLATE utf8_swedish_ci DEFAULT ' ',";
//		sql += "OtherEquipment varchar(100) COLLATE utf8_swedish_ci DEFAULT ' ',";
//		sql += "WorkFile varchar(100) COLLATE utf8_swedish_ci DEFAULT ' ',";
//		sql += "equipmentpoint1 int(11) DEFAULT '1',";
//		sql += "equipmentpoint2 int(11) DEFAULT '1',";
//		sql += "equipmentpoint3 int(11) DEFAULT '1',";
//		sql += "equipmentpoint4 int(11) DEFAULT '1',";
//		sql += "equipmentpoint5 int(11) DEFAULT '1',";
//		sql += "Grinding int(11) DEFAULT '1',";
//		sql += "CreateDate datetime DEFAULT NULL,";
//		sql += "ChangeDate timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,";
//		sql += "OriginalInsideColor varchar(45) COLLATE utf8_swedish_ci DEFAULT '',";
//		sql += "OriginalOutsideColor varchar(45) COLLATE utf8_swedish_ci DEFAULT '',";
//		sql += "SubRowNo int(11) DEFAULT '1',";
//		sql += "PRIMARY KEY (OfferRowId),";
//		sql += "KEY OrderNo (OrderNo,PartNo,RowNo)";
//		sql += ");";
//		return sql;
//	}
//
//	
//	private static String luo_workqueue_taulu(){
//		String sql = "";
//		sql += "CREATE TABLE IF NOT EXISTS workqueue (";
//		sql += "WorkQueueId int(11) NOT NULL AUTO_INCREMENT,";
//		sql += "OrderNo int(11) NOT NULL,";
//		sql += "PartNo int(11) NOT NULL,";
//		sql += "RowNo int(11) NOT NULL,";
//		sql += "Seq int(11) DEFAULT NULL,";
//		sql += "Barcode varchar(11) COLLATE utf8_swedish_ci DEFAULT NULL,";
//		sql += "RFID int(11) DEFAULT '-1',";
//		sql += "WorkQueueType int(11) DEFAULT NULL,";
//		sql += "Pieces int(11) DEFAULT '1',";
//		sql += "Status int(11) DEFAULT NULL,";
//		sql += "UserAck varchar(100) COLLATE utf8_swedish_ci DEFAULT '',";
//		sql += "SortingOrder int(11) DEFAULT '0',";
//		sql += "Factory int(11) DEFAULT '0',";
//		sql += "Line varchar(5) COLLATE utf8_swedish_ci DEFAULT '',";
//		sql += "PhaseInfo varchar(100) COLLATE utf8_swedish_ci DEFAULT '',";
//		sql += "WorkText text COLLATE utf8_swedish_ci,";
//		sql += "Priority int(11) DEFAULT '0',";
//		sql += "DateAck datetime DEFAULT NULL,";
//		sql += "ChangeDate timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,";
//		sql += "SubRowNo int(11) DEFAULT '1',";
//		sql += "PRIMARY KEY (WorkQueueId),";
//		sql += "KEY OrderNo (OrderNo,PartNo,RowNo,Seq)";
//		sql += "); ";
//		return sql;
//	}
//	

	private static void kirjoita_oven_ikkunoiden_koordinaatit_tietokantaa(Connection c, Ovi2 ovi, List<Tietokantaolio> ovimallikohtaiset_lasikoot, String viivakoodi){
		try {
		Piirto3 piirto = new Piirto3(ovi);

		List<Piirrettava_muoto> kayntioven_ikkunat = new Vector<Piirrettava_muoto>();
		List<Piirrettava_muoto> levikeoven_ikkunat = new Vector<Piirrettava_muoto>();
		DB_Ovimallikohtaiset_piirtoasetukset ovimallikohtaiset_piirtoasetukset = (DB_Ovimallikohtaiset_piirtoasetukset) Piirto3.hae_piirto_ohje(ovi);
		if(ovimallikohtaiset_piirtoasetukset != null){
			//haetaan ja alustetaan piirrettävät muodot
			piirto.muodosta_piirrettavat_muodot2(ovimallikohtaiset_lasikoot, ovi, ovimallikohtaiset_piirtoasetukset);
			List<Piirrettava_muoto> kayntioven_muodot = ovimallikohtaiset_piirtoasetukset.getPiirrettavat_muodot2();
			//lasketaan mitat
			piirto.laske_kayntioven_mitat(ovi, ovimallikohtaiset_lasikoot, kayntioven_muodot, ovi.getOvikatisyys());
			

			List<Piirrettava_muoto> levikeoven_muodot = new Vector<Piirrettava_muoto>();
			if(PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())){
			
				for(Piirrettava_muoto muoto: kayntioven_muodot){
					levikeoven_muodot.add(muoto.kopioi());
				}
				piirto.laske_levikeoven_mitat(ovi, ovimallikohtaiset_lasikoot, levikeoven_muodot, ovi.getOvikatisyys());
			}
			
			Tietokantaolio levikkeen_lasiaukko = null;
			if(PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())){
				DB_Ovikohtaiset_piirtoasetukset levikkeen_piirto_asetus = (DB_Ovikohtaiset_piirtoasetukset) TietokantaKasittely.hae_olio_nakymasta_hakusanalla(ovi.getFormID() + "levike", TIETOKANTALUOKKA.OVIKOHTAISET_PIIRTOASETUKSET, TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_PIIRTOASETUKSET, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				levikkeen_lasiaukko = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(ovi.getFormID() + "levike", TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				if(levikkeen_piirto_asetus != null && levikkeen_lasiaukko != null){
					
					piirto.muodosta_piirrettavat_muodot2(ovimallikohtaiset_lasikoot, ovi, levikkeen_piirto_asetus);
					DB_Ovikohtaiset_piirtoasetukset levikkeen_piirtoasetus = (DB_Ovikohtaiset_piirtoasetukset) levikkeen_piirto_asetus;
					levikkeen_piirtoasetus.tayta_kaikki_tiedot();
					levikeoven_muodot = levikkeen_piirtoasetus.getPiirrettavat_muodot2();
					piirto.laske_levikeoven_mitat(ovi, Arrays.asList(levikkeen_lasiaukko), levikeoven_muodot, ovi.getOvikatisyys());
				}
			}

			if(ovimallikohtaiset_lasikoot.size() > 0){
				HashMap<String, Tietokantaolio> kayntioven_lasikootByFormID = TietokantaKasittelyHelper.muodosta_listasta_map(ovimallikohtaiset_lasikoot);
				kayntioven_ikkunat = piirto.luo_ikkunat(kayntioven_lasikootByFormID, kayntioven_muodot, ovi, true);
				if(levikkeen_lasiaukko != null){
					HashMap<String, Tietokantaolio> levikeoven_lasikootByFormID = TietokantaKasittelyHelper.muodosta_listasta_map(Arrays.asList(levikkeen_lasiaukko));
					for(Piirrettava_muoto levikkeen_muoto: levikeoven_muodot){
						if(piirto.on_valoaukkomitta(levikkeen_muoto)){
							levikkeen_muoto.setValoaukkoid(levikkeen_lasiaukko.getFormID());
						}
					}
					levikeoven_ikkunat = piirto.luo_ikkunat(levikeoven_lasikootByFormID, levikeoven_muodot, ovi, false);
				}
			}
			
			String ps_sql = "INSERT INTO windows(barcode, x1, y1) VALUES(?,?,?)";
			
			PreparedStatement ps = c.prepareStatement(ps_sql);
//			double ovilehden_korkeus = ovi.getDokumentin_kentat().get("ovilehden_korkeus").getDoubleValue();
//			double ovilehden_leveys = ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue();
//			String viivakoodi_string = ovi.getDokumentin_kentat().get("viivakoodi").getStringValue();
//			int viivakoodi = 0;
//			try{
//				viivakoodi = Integer.parseInt(viivakoodi_string);
//			}
//			catch(Exception e){
//				e.printStackTrace();
//			}
			for(Piirrettava_muoto ki: kayntioven_ikkunat){
				double x1 = ki.getAlkupiste_x();
				double y1 = ki.getAlkupiste_y();
				double x2 = ki.getLoppupiste_x();
				double y2 = ki.getLoppupiste_y();
				
				double x_ikkunan_keskipiste = (x1 + x2)/2;
				double y_ikkunan_keskipiste = (y1 + y2)/2;
				ps.setInt(1, Integer.parseInt(viivakoodi));
				ps.setDouble(2, (int) x_ikkunan_keskipiste);
				ps.setDouble(3, (int) y_ikkunan_keskipiste);
//				ps.setDouble(4, (int) x2);
//				ps.setDouble(5, (int) y2);
				ps.executeUpdate();
			}
		}

		
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	

	private static void kirjoita_plc_ohjelmat(Connection yhteys, Ovi2 ovi, String barcode) {
		try {
			// Lasketaan maalauskoodi (esim. "M02000000") ja puretaan numerot.
			// Muoto: M + PRIMER(2) + TOPCOAT1(2) + TOPCOAT2(2) + FLADDER(2)
			String maalauskoodi = Maalauskoodi.rakenna_maalauskoodi(ovi);

			int primer   = Integer.parseInt(maalauskoodi.substring(1, 3));
			int topcoat1 = Integer.parseInt(maalauskoodi.substring(3, 5));
			int topcoat2 = Integer.parseInt(maalauskoodi.substring(5, 7));
			int fladder  = Integer.parseInt(maalauskoodi.substring(7, 9));

			// Fladder (hionta) ajetaan vain ennen niita vaiheita jotka
			// oikeasti tehdaan: jos maalausvaihe = 0, sen fladder = 0.
			// (Karl: kukin fladder kuuluu omaan vaiheeseensa.) Nain esim.
			// kun topcoat2 = 0, myos fladder_topcoat2 menee nollaan.
			int fladder_primer   = (primer   != 0) ? fladder : 0;
			int fladder_topcoat1 = (topcoat1 != 0) ? fladder : 0;
			int fladder_topcoat2 = (topcoat2 != 0) ? fladder : 0;

			// Haetaan varit samalla funktiolla kuin create_offerrow.
			// Tekstit (ulkovari/sisavari) menevat tauluun naytolle, ja
			// niista johdetaan varikoodi (1 = valkoinen, 2 = muu).
			HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi);
			String ulkovari = varit.get("ulkovari");
			String sisavari = varit.get("sisavari");
			if (ulkovari == null) ulkovari = "";
			if (sisavari == null) sisavari = "";

			// Varikoodi: 1 = valkoinen, 2 = muu (vaalea heittovari 3
			// lisataan myohemmin). Sama vari kaikkiin kolmeen vaiheeseen.
			int varikoodi = ulkovari.toLowerCase().contains("valkoinen") ? 1 : 2;

			// --- KARMI ---
			// Karmin vari: oma karmivari/karmivari2; jos ei syotetty,
			// kaytetaan oven varia (sama logiikka kuin Liite_karmitilaus_EXCEL).
			int karmi_varikoodi = hae_karmi_varikoodi(ovi, varikoodi);

			// Karmin paksuus (karmisyvyys) luetaan samoin kuin
			// Liite_karmitilaus_EXCEL: seka numerona etta tekstina, koska
			// se voi olla esim. 90 / 175 tai "erikoismittainen".
			double karmisyvyys   = 0;
			String karmisyvyys_s = "";
			try {
				karmisyvyys = ovi.getDokumenttiin_kuulumattomat_kentat()
						.get("karmisyvyys").getDoubleValue();
				karmisyvyys_s = ovi.getDokumenttiin_kuulumattomat_kentat()
						.get("karmisyvyys").getStringValue();
				if (karmisyvyys_s == null) karmisyvyys_s = "";
			} catch (Exception e) { /* ei karmisyvyytta */ }

			// Karmin ohjelmat ja hionta johdetaan karmin paksuudesta.
			// !!! PLACEHOLDER-KARTOITUS - vahvista numerot STL:lta !!!
			// (Kopio_koodaus.xlsx viittaa: Karmi 90 = ohjelma 9,
			//  Karmi 175 = ohjelma 10 - vahvistettava.)
			int karmi_primer   = hae_karmi_ohjelma(karmisyvyys, karmisyvyys_s);
			int karmi_topcoat1 = karmi_primer;   // sama ohjelma pintamaaliin (placeholder)
			int karmi_topcoat2 = 0;              // ei toista pintamaalia
			int karmi_fladder  = hae_karmi_fladder(karmisyvyys, karmisyvyys_s);

			// =============================================================
			// KENTAT - taulu on PLC:n peilikuva, jokainen sarake = yksi
			// PLC-muuttuja. UUDEN KENTAN LISAYS: lisaa rivi tahan + sarake
			// tauluun.
			// =============================================================
			java.util.LinkedHashMap kentat = new java.util.LinkedHashMap();
			kentat.put("barcode",          barcode);
			kentat.put("primer",           new Integer(primer));
			kentat.put("primer_col",       new Integer(varikoodi));
			kentat.put("topcoat1",         new Integer(topcoat1));
			kentat.put("topcoat1_col",     new Integer(varikoodi));
			kentat.put("topcoat2",         new Integer(topcoat2));
			kentat.put("topcoat2_col",     new Integer(varikoodi));
			kentat.put("fladder_primer",   new Integer(fladder_primer));
			kentat.put("fladder_topcoat1", new Integer(fladder_topcoat1));
			kentat.put("fladder_topcoat2", new Integer(fladder_topcoat2));
			kentat.put("outside_color",    ulkovari);
			kentat.put("inside_color",     sisavari);
			kentat.put("karmi_primer",     new Integer(karmi_primer));
			kentat.put("karmi_topcoat1",   new Integer(karmi_topcoat1));
			kentat.put("karmi_topcoat2",   new Integer(karmi_topcoat2));
			kentat.put("karmi_color",      new Integer(karmi_varikoodi));
			kentat.put("karmi_fladder",    new Integer(karmi_fladder));
			kentat.put("maalauskoodi",     maalauskoodi);
			// --- LISAA UUDET KENTAT TAHAN ---
			// =============================================================

			// Poistetaan vanha rivi samalla viivakoodilla (paivitys, ei tupla)
			PreparedStatement del = yhteys.prepareStatement(
					"DELETE FROM plc_ohjelmat WHERE barcode = ?");
			del.setString(1, barcode);
			del.execute();
			del.close();

			// Rakennetaan INSERT automaattisesti kenttien perusteella
			StringBuffer sarakkeet    = new StringBuffer();
			StringBuffer paikkamerkit = new StringBuffer();
			boolean eka = true;
			for (java.util.Iterator it = kentat.keySet().iterator(); it.hasNext();) {
				String sarake = (String) it.next();
				if (!eka) {
					sarakkeet.append(",");
					paikkamerkit.append(",");
				}
				sarakkeet.append(sarake);
				paikkamerkit.append("?");
				eka = false;
			}

			String sql = "INSERT INTO plc_ohjelmat (" + sarakkeet.toString()
					+ ") VALUES (" + paikkamerkit.toString() + ")";

			PreparedStatement ps = yhteys.prepareStatement(sql);
			int i = 1;
			for (java.util.Iterator it = kentat.values().iterator(); it.hasNext();) {
				ps.setObject(i, it.next());
				++i;
			}
			ps.execute();
			ps.close();

		} catch (Exception e) {
			// Ei kaadeta tuotantoon-laittoa jos tama epaonnistuu
			e.printStackTrace();
		}
	}

	// =====================================================================
	// Karmin varikoodi: 1 = valkoinen, 2 = muu.
	// Peilaa Liite_karmitilaus_EXCEL:n logiikkaa: karmin efektiivinen
	// ulkovari on karmivari2 (jos syotetty), muuten karmivari (jos
	// syotetty), muuten oven vari. Jos karmin varia ei ole syotetty,
	// kaytetaan oven varikoodia (parametri oven_varikoodi).
	// =====================================================================
	private static int hae_karmi_varikoodi(Ovi2 ovi, int oven_varikoodi) {
		try {
			String karmivari  = ovi.getDokumenttiin_kuulumattomat_kentat().get("karmivari").getStringValue();
			String karmivari2 = ovi.getDokumenttiin_kuulumattomat_kentat().get("karmivari2").getStringValue();
			String vari = null;
			if (karmivari2 != null && !"".equals(karmivari2)) {
				vari = karmivari2;
			} else if (karmivari != null && !"".equals(karmivari)) {
				vari = karmivari;
			}
			if (vari == null) {
				// Karmin varia ei syotetty -> sama kuin ovella
				return oven_varikoodi;
			}
			if (vari.toLowerCase().contains("valkoinen")) {
				return 1;
			}
			return 2;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return oven_varikoodi;
	}

	// =====================================================================
	// Karmin maalausohjelma karmin paksuuden (karmisyvyys) mukaan.
	// !!! PLACEHOLDER-KARTOITUS !!! - vahvista oikeat syvyydet ja
	// ohjelmanumerot STL:lta. Kopio_koodaus.xlsx viittaa:
	//   Karmi 90  -> ohjelma 9
	//   Karmi 175 -> ohjelma 10
	// =====================================================================
	private static int hae_karmi_ohjelma(double karmisyvyys, String karmisyvyys_s) {
		// Erikoistapaukset tekstina (placeholder - tarkenna tarvittaessa)
		String s = (karmisyvyys_s == null) ? "" : karmisyvyys_s.toLowerCase();
		if (s.contains("erikoismittainen")) {
			return 9;   // placeholder
		}
		// Vakiosyvyydet (placeholder-arvot Kopio_koodaus.xlsx:n mukaan)
		if (Math.abs(karmisyvyys - 90) < 5) {
			return 9;    // Karmi 90 -> ohjelma 9 (vahvistettava)
		}
		if (Math.abs(karmisyvyys - 175) < 5) {
			return 10;   // Karmi 175 -> ohjelma 10 (vahvistettava)
		}
		return 9;        // oletus (placeholder)
	}

	// =====================================================================
	// Karmin hiontaohjelma karmin paksuuden (karmisyvyys) mukaan.
	// !!! PLACEHOLDER-KARTOITUS !!! - tayta oikeat rajat ja ohjelmanumerot
	// kun STL/Lennart vahvistaa "hionnan paksuus vaihtelee" -kartoituksen.
	// 0 = ei hiontaa.
	// =====================================================================
	private static int hae_karmi_fladder(double karmisyvyys, String karmisyvyys_s) {
		// Esimerkkirakenne (placeholder-arvot):
		//   ohuemmat karmit -> ohjelma 1, paksummat -> ohjelma 2
		if (karmisyvyys <= 0) {
			return 0;
		}
		if (karmisyvyys < 120) {
			return 1;   // placeholder
		}
		return 2;       // placeholder
	}



	
	public static void lisaa_kentat_oven_ajettuja_mittoja_varten(){
		try {
		
			Connection yhteys = MySQLYhteys.avaa();
			Statement statement = yhteys.createStatement();
			String sql = "alter table offerrow add column WidthDoorFinal decimal(8,2) DEFAULT '0.00';";
			statement.executeUpdate(sql);
			String sql2 = "alter table offerrow add column HeightDoorFinal decimal(8,2) DEFAULT '0.00';";
			statement.executeUpdate(sql2);

			statement.close(); 
			yhteys.close();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
//	
//	private static void tarkista_etta_taulut_luotu(Connection yhteys){
//		try {
//			Statement statement = yhteys.createStatement();
//			statement.execute(luo_barcodes_taulu());
//			statement.execute(luo_offerrow_taulu());
//			statement.execute(luo_workqueue_taulu());
//			statement.execute(luo_windows_taulu());
//			statement.close(); 
//		} catch (Exception e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}
//	}
//	
}

