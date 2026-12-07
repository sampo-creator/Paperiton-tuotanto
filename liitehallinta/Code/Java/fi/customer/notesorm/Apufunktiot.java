package fi.customer.notesorm;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;

import testipackage.ENUMS;
import testipackage.Ovi2;
import testipackage.Oviluonti;
import testipackage.ENUMS.OVILUOKKA;
import testipackage.ENUMS.RAKENNE;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.NotesException;



import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.edux.Formatointi;
import fi.edux.Liite_kehatilaus_EXCEL2;
import fi.edux.Piirrettavat_muodot;
import fi.edux.Piirto3;
import fi.edux.Valinta;
import fi.edux.Piirrettavat_muodot.*;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;
import fi.sentatel.notesorm.TietokantaKasittely.TIETOKANTALUOKKA_ASETUS;
import fi.sentatel.notesorm.Tietokantaolio.DOKUMENTIN_KENTTATYYPPI;

public class Apufunktiot { 
	  
	
	public static String muotohaku(String kiinnitystyyppi){
		
//		if(1>0){
//			return "timantti";
//		}
		String muoto = "";
		if(
			"".equals(kiinnitystyyppi) ||
			"riippuu_ovileveydesta".equals(kiinnitystyyppi) ||
			"fiksattu_koko".equals(kiinnitystyyppi) || 
			"liukuvamittainen".equals(kiinnitystyyppi) ||
			"kytketty".equals(kiinnitystyyppi) ||
			"vakiokorkeus_liukuvamittainen_leveys".equals(kiinnitystyyppi) ||
			"vakioleveys_liukuvamittainen_korkeus".equals(kiinnitystyyppi) ||
			"karmissa_kiinni".equals(kiinnitystyyppi) ||
			"liukuvamittainen_leveys_ja_korkeus".equals(kiinnitystyyppi)
		){
			muoto = "suorakulmio";
		}
		if("puolipyorea_lasi".equals(kiinnitystyyppi)){
			muoto = "puoliympyra";
		}
		if("puoliellipsi1".equals(kiinnitystyyppi)){
			muoto = "puoliellipsi1";
		}

    	if(
    			"pyorea_lasi".equals(kiinnitystyyppi) ||
    			"ellipsi".equals(kiinnitystyyppi)
    	){
			muoto = "ympyra";
    	}
		if(
				"vakionelio_45_astetta".equals(kiinnitystyyppi) ||
				"erikoislasi_kauko".equals(kiinnitystyyppi) ||
				"timantti".equals(kiinnitystyyppi) ||
				"puolisuunnikas_pystyssa".equals(kiinnitystyyppi)
		){
			muoto = kiinnitystyyppi;
		}
    	return muoto;
	}

	public static Piirrettava_muoto valitse_piirrettava_muoto(String muoto){
//		Piirto3 piirto3 = new Piirto3();
		Piirrettava_muoto piirrettava_muoto = null;
		Piirrettavat_muodot piirrettavat_muodot = new Piirrettavat_muodot();
		if("suora_pystykatkoviiva_paatymerkeilla".equals(muoto)){
			piirrettava_muoto = piirrettavat_muodot.new Suora_pystykatkoviiva_paatymerkeilla_teksti_vasemmalla();
		}
		if("suora_vaakakatkoviiva_paatymerkeilla".equals(muoto)){
			piirrettava_muoto = piirrettavat_muodot.new Suora_vaakakatkoviiva_paatymerkeilla();
		}
		if("ympyra".equals(muoto)){
			piirrettava_muoto = piirrettavat_muodot.new Ympyra();
		}
		if("puoliellipsi1".equals(muoto)){
			piirrettava_muoto = piirrettavat_muodot.new Puoliellipsi1();
		}
		if("puoliympyra".equals(muoto)){
			piirrettava_muoto = piirrettavat_muodot.new Puoliympyra();
		}
		if("suorakulmio".equals(muoto)){
			piirrettava_muoto = piirrettavat_muodot.new Suorakulmio();
		}
		if("vakionelio_45_astetta".equals(muoto)){
			piirrettava_muoto = piirrettavat_muodot.new Nelio_45_astetta();
		}
		if("erikoislasi_kauko".equals(muoto)){
			piirrettava_muoto = piirrettavat_muodot.new Erikoislasi_Kauko();
		}
		if("vaakarunkopuu".equals(muoto)){
			piirrettava_muoto = piirrettavat_muodot.new Vaakarunkopuu();
		}
		if("pystyrunkopuu".equals(muoto)){
			piirrettava_muoto = piirrettavat_muodot.new Pystyrunkopuu();
		}
		if("timantti".equals(muoto)){
			piirrettava_muoto = piirrettavat_muodot.new Melheim();
		}
		if("puolisuunnikas_pystyssa".equals(muoto)){
			piirrettava_muoto = piirrettavat_muodot.new Puolisuunnikas_pystyssa();
		}
		return piirrettava_muoto;
	}
	

	public static HashMap<String, String> aseta_pintakasittelyvarit(Ovi2 ovi){
		return aseta_pintakasittelyvarit(ovi, false);
	}
	
	public static HashMap<String, String> aseta_pintakasittelyvarit_varikartalla(Ovi2 ovi, boolean etuliite_mukaan){

		HashMap<String, String> varit = new HashMap<String, String>();
		
		String sisavari = "";
		String ulkovari = "";
		
		String kuultosavy = ovi.getDokumentin_kentat().get("kuultosavy").getStringValue();
		String kuultosavy2 = ovi.getDokumentin_kentat().get("kuultosavy2").getStringValue();
		
		String viilu = ovi.getDokumentin_kentat().get("viilu").getStringValue();
		String viilu2 = ovi.getDokumentin_kentat().get("viilu2").getStringValue();
		
		ulkovari = ovi.getDokumenttiin_kuulumattomat_kentat().get("vari").getStringValue();
		String erikoisvari_ulko_teknos = ovi.getDokumentin_kentat().get("teknos").getStringValue();
		String erikoisvari_sisa_teknos = ovi.getDokumentin_kentat().get("teknos2").getStringValue();
		sisavari = ovi.getDokumenttiin_kuulumattomat_kentat().get("vari2").getStringValue();
		String kaksivari = ovi.getDokumenttiin_kuulumattomat_kentat().get("kaksivari").getStringValue();
		
		
		String erikoisvari_ulko_teknos_alkup = ovi.getDokumentin_kentat().get("teknos").getStringValue();
		String erikoisvari_sisa_teknos_alkup = ovi.getDokumentin_kentat().get("teknos2").getStringValue();

		String varikartta = ovi.getDokumenttiin_kuulumattomat_kentat().get("varikartta").getStringValue();
		String varikartta2 = ovi.getDokumenttiin_kuulumattomat_kentat().get("varikartta2").getStringValue();
		
		if(etuliite_mukaan){
			erikoisvari_ulko_teknos = varikartta + " " + erikoisvari_ulko_teknos;
			erikoisvari_sisa_teknos = varikartta2 + " " + erikoisvari_sisa_teknos;
		}
		
		//bugikorjaus alkaa
		if("BA8551B452700E1BC2257FB00037FAF7".equals(sisavari) && "".equals(kaksivari)){
			sisavari = "";
		}
		//bugikorjaus loppuu
		
		if(!"".equals(kaksivari.trim())){
			sisavari = kaksivari;
		}
		if(ulkovari.toLowerCase().contains("erikoisväri")){
			if(!"".equals(erikoisvari_ulko_teknos_alkup)){
				ulkovari = erikoisvari_ulko_teknos;
			}
		}
		if(ulkovari.contains("Muu kuultosävy")){
			ulkovari = ulkovari.replace("Muu kuultosävy", "Muu kuultosävy (" + kuultosavy + ")");	
		}
		
		
		/*if(ulkovari.toLowerCase().contains("tammiviilu")){
			
			ulkovari = ulkovari.replace("Tammiviilu", "Tammiviilu (" + viilu +" " + viilu2 +")");	
		}*/
		
		
		
		
		if(sisavari.toLowerCase().contains("erikoisväri")/* || sisavari.toLowerCase().contains("kuultosävy")*/){
			if(!"".equals(erikoisvari_sisa_teknos_alkup)){
				sisavari = erikoisvari_sisa_teknos;
			}
		}
		if(sisavari.contains("Muu kuultosävy")){
			sisavari = sisavari.replace("Muu kuultosävy", "Muu kuultosävy (" + kuultosavy2 + ")");	
		}
		if(
				"".equals(sisavari.trim()) ||
				sisavari.trim().contains("sama")
		){
			sisavari = ulkovari;
		}
			
		varit.put("ulkovari", ulkovari);
		//poistetaan turha "Sisäpuoli " tekstipätkä
		sisavari = sisavari.replace("Sisäpuoli ", "");
		varit.put("sisavari", sisavari);
		
		return varit;
	}
	
	public static HashMap<String, String> aseta_pintakasittelyvarit(Ovi2 ovi, boolean etuliite_mukaan){

		String varikartta = ovi.getDokumenttiin_kuulumattomat_kentat().get("varikartta").getStringValue();
		String varikartta2 = ovi.getDokumenttiin_kuulumattomat_kentat().get("varikartta2").getStringValue();
		if(!"".equals(varikartta) || !"".equals(varikartta2)){
			return aseta_pintakasittelyvarit_varikartalla(ovi, etuliite_mukaan);
		}
		
		HashMap<String, String> varit = new HashMap<String, String>();
		
		String sisavari = "";
		String ulkovari = "";

		String kuultosavy = ovi.getDokumentin_kentat().get("kuultosavy").getStringValue();
		String kuultosavy2 = ovi.getDokumentin_kentat().get("kuultosavy2").getStringValue();
		
		String viilu = ovi.getDokumenttiin_kuulumattomat_kentat().get("viilu").getStringValue();
		String viilu2 = ovi.getDokumenttiin_kuulumattomat_kentat().get("viilu2").getStringValue();
		
		ulkovari = ovi.getDokumenttiin_kuulumattomat_kentat().get("vari").getStringValue();
		String erikoisvari_ulko_teknos = ovi.getDokumentin_kentat().get("teknos").getStringValue();
		String erikoisvari_sisa_teknos = ovi.getDokumentin_kentat().get("teknos2").getStringValue();
		sisavari = ovi.getDokumenttiin_kuulumattomat_kentat().get("vari2").getStringValue();
		String erikoisvari_ulko_ral = ovi.getDokumentin_kentat().get("ral").getStringValue();
		String erikoisvari_sisa_ral = ovi.getDokumentin_kentat().get("ral2").getStringValue();
		String kaksivari = ovi.getDokumenttiin_kuulumattomat_kentat().get("kaksivari").getStringValue();
		
		String erikoisvari_ulko_teknos_alkup = ovi.getDokumentin_kentat().get("teknos").getStringValue();
		String erikoisvari_sisa_teknos_alkup = ovi.getDokumentin_kentat().get("teknos2").getStringValue();
		String erikoisvari_ulko_ral_alkup = ovi.getDokumentin_kentat().get("ral").getStringValue();
		String erikoisvari_sisa_ral_alkup = ovi.getDokumentin_kentat().get("ral2").getStringValue();

		if(etuliite_mukaan){
			erikoisvari_ulko_teknos = "TEKNOS " + erikoisvari_ulko_teknos;
			erikoisvari_sisa_teknos = "TEKNOS " + erikoisvari_sisa_teknos;
			erikoisvari_ulko_ral = "RAL " + erikoisvari_ulko_ral;
			erikoisvari_sisa_ral = "RAL " + erikoisvari_sisa_ral;
		}
		
		//bugikorjaus alkaa
		if("BA8551B452700E1BC2257FB00037FAF7".equals(sisavari) && "".equals(kaksivari)){
			sisavari = "";
		}
		//bugikorjaus loppuu
		
		if(!"".equals(kaksivari.trim())){
			sisavari = kaksivari;
		}
		if(ulkovari.toLowerCase().contains("erikoisväri")){
			if(!"".equals(erikoisvari_ulko_teknos_alkup)){
				ulkovari = erikoisvari_ulko_teknos;
			}
			if(!"".equals(erikoisvari_ulko_ral_alkup)){
				ulkovari = erikoisvari_ulko_ral;
			}
		}
		if(ulkovari.contains("Muu kuultosävy")){
			ulkovari = ulkovari.replace("Muu kuultosävy", "Muu kuultosävy (" + kuultosavy + ")");	
		}
		
		if(ulkovari.toLowerCase().contains("tammiviilu")){
		
		ulkovari = ulkovari.replace("Tammiviilu", "Tammiviilu (" + viilu +" " + viilu2 +")");	
	}
		
		if(sisavari.toLowerCase().contains("erikoisväri")/* || sisavari.toLowerCase().contains("kuultosävy")*/){
			if(!"".equals(erikoisvari_sisa_teknos_alkup)){
				sisavari = erikoisvari_sisa_teknos;
			}
			if(!"".equals(erikoisvari_sisa_ral_alkup)){
				sisavari = erikoisvari_sisa_ral;
			}
		}
		if(sisavari.contains("Muu kuultosävy")){
			sisavari = sisavari.replace("Muu kuultosävy", "Muu kuultosävy (" + kuultosavy2 + ")");	
		}
		if(
				"".equals(sisavari.trim()) ||
				sisavari.trim().contains("sama")
		){
			sisavari = ulkovari;
		}
			
		varit.put("ulkovari", ulkovari);
		//poistetaan turha "Sisäpuoli " tekstipätkä
		sisavari = sisavari.replace("Sisäpuoli ", "");
		varit.put("sisavari", sisavari);
		
		return varit;
	}
	
	public static String viilutieto(Ovi2 ovi){
		String viilutieto = "";
		String viilu = ovi.getDokumenttiin_kuulumattomat_kentat().get("viilu").getStringValue();
		String viilu2 = ovi.getDokumenttiin_kuulumattomat_kentat().get("viilu2").getStringValue();
		if(!"".equals(viilu) || !"".equals(viilu2)){
			viilutieto = viilu + ", " + viilu2;
		}
		return viilutieto;
	}
 // Värivalinnat levyluetteloon
	public static String pintavari(Ovi2 ovi){
		String kuultosavy = ovi.getDokumentin_kentat().get("kuultosavy").getStringValue();
		String vari = ovi.getDokumenttiin_kuulumattomat_kentat().get("vari").getStringValue();
		String vari2 = ovi.getDokumenttiin_kuulumattomat_kentat().get("vari2").getStringValue();
		String kaksivari = ovi.getDokumenttiin_kuulumattomat_kentat().get("kaksivari").getStringValue();
		String varikartta = ovi.getDokumenttiin_kuulumattomat_kentat().get("varikartta").getStringValue();
		String teknos = ovi.getDokumenttiin_kuulumattomat_kentat().get("teknos").getStringValue();
		
		if("".equals(kaksivari)){
			String pinta = "HDF";
			if(!"".equals(vari2)){
				if(!vari.equals(vari2)){
					if(vari.contains("viilu")){
						pinta = "up " + vari + "/sp HDF"; 
					}
					
					if(vari2.contains("viilu")){
						pinta = "up HDF/sp " + vari2; 
					}
				}
				else{
					if(vari.contains("viilu")){
						pinta = vari; 
					}
					
				}
			}
			else{
				if(vari.contains("viilu")){
					pinta = vari; 
				}
				// lisätty *1.4.2025
				if(vari.contains("Laminaatit")){
					pinta = "HDF" + " + laminaatti " +varikartta + " " + teknos; 
				}
				// lisätty 3.4.2025
				if(vari.contains("Laminaatti")){
					pinta = "HDF + " + vari; 
				}
			}
			if(OVILUOKKA.ULKO_OVI.equals(ovi.getOviluokka())){
				pinta += " + Alut";
			}
			return pinta;
		}
		else{
			String pinta = "HDF";
			if(!"".equals(vari2)){
				if(!vari.equals(vari2)){
					if(vari.contains("viilu")){
						pinta = "up " + vari + "/sp HDF"; 
					}
					if(vari2.contains("viilu")){
						pinta = "up HDF/sp HDF"; 
					}
				}
				else{
					if(vari.contains("viilu")){
						pinta = "up " + vari + "/sp HDF"; 
					}
				/*	if(vari.contains("Laminaatit")){
						pinta = "HDF" + vari; 
					}*/
				}
				
			}
			else{
				if(vari.contains("viilu")){
					pinta = "up " + vari + "/sp HDF"; 
				}
			}
			if(OVILUOKKA.ULKO_OVI.equals(ovi.getOviluokka())){
				pinta += " + Alut";
			}
			return pinta;
		}

	}
	
//	public static String pintavari(Ovi2 ovi){
//		String vari = ovi.getDokumenttiin_kuulumattomat_kentat().get("vari").getStringValue();
//		String vari2 = ovi.getDokumenttiin_kuulumattomat_kentat().get("vari2").getStringValue();
//		String kaksivari = ovi.getDokumenttiin_kuulumattomat_kentat().get("kaksivari").getStringValue();
//		
//		String pinta = "HDF";
//		if(!"".equals(vari2)){
//			if(!vari.equals(vari2)){
//				if(vari.contains("viilu")){
//					pinta = "up " + vari + "/sp HDF"; 
//				}
//				if(vari2.contains("viilu")){
//					pinta = "up HDF/sp " + vari2; 
//				}
//			}
//			else{
//				if(vari.contains("viilu")){
//					pinta = vari; 
//				}
//			}
//		}
//		else{
//			if(vari.contains("viilu")){
//				pinta = vari; 
//			}
//		}
//		if(OVILUOKKA.ULKO_OVI.equals(ovi.getOviluokka())){
//			pinta += " + Alut";
//		}
//
//		return pinta;
//	}

	public static List<String> hae_tilaussarjalista(){
		List<String> valintalista = new Vector<String>();
		List<Tietokantaolio> tilaussarjat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA, "TilaussarjatByTilaussarjaID", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		for(Tietokantaolio tilaussarja: tilaussarjat){
			String nimi = tilaussarja.getDokumentin_kentat().get("nimi").getStringValue();
			valintalista.add(nimi + "|" + tilaussarja.getFormID());
		}
		return valintalista;
	}
	
	public String tarkista_nimi(String nimi){
		if(nimi != null){
			if(!"".equals(nimi.trim())){
				return nimi;
			}
		}
		return "Nimi puuttuu";
	}

	public static List<String> tiedot_tilausdokumentilta(){
		return Arrays.asList("jmasiakkaan_nimi","yhteyshenkilo", "tarjouspvm", "toimitusvuosi", "toimitusviikko", "tilausnumero", "merkki", "toimitusaikatiedot","toimitusosoite","postinumero","paikkakunta","tilausnumero_vienti","varastosiirto");
	}



//	public static List<Tietokantaolio> tayta_kaikki_ovet(List<Tietokantaolio> tilaukset,String tilaussarjaid){
//		return Apufunktiot.tayta_kaikki_ovet(tilaukset, tilaussarjaid, null);
//	}
	public static List<Tietokantaolio> tayta_kaikki_ovet(List<Tietokantaolio> tilaukset, HashMap<String, Tietokantaolio> tilaussarjamap){
	    return Apufunktiot.tayta_kaikki_ovet(new HashMap<String,Tietokantaolio>(), new HashMap<String,Tietokantaolio>(),new HashMap<String,Tietokantaolio>(), tilaukset, tilaussarjamap);
	}
	
	public static List<Tietokantaolio> tayta_kaikki_ovet(
			HashMap<String, Tietokantaolio> yksikkomap,HashMap<String, Tietokantaolio> maalien_varastokoodit, HashMap<String,Tietokantaolio> varastoartikkelimap, List<Tietokantaolio> tilaukset, HashMap<String, Tietokantaolio> tilaussarjamap){
	    long startTime = System.nanoTime();
	    long time1 = (System.nanoTime() - startTime)/1000000000;
//	    System.out.println("time1: " + time1);

//		System.out.println("tayta_kaikki_ovet- funktio alkaa");
	    if(tilaussarjamap == null){
	    	List<Tietokantaolio> tilaussarjat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA, "TilaussarjatByTilaussarjaID", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			tilaussarjamap = TietokantaKasittelyHelper.muodosta_listasta_map(tilaussarjat);
	    }
		
	    long time2 = (System.nanoTime() - startTime)/1000000000;
//		System.out.println("time2: " + time2);
		List<String> tilausidt = new Vector<String>();
		//haetaan kaikki ovet
		for(Tietokantaolio tilaus: tilaukset){
			tilausidt.add(tilaus.getFormID());
		}

		List<Tietokantaolio> ovet = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanoilla(tilausidt, TIETOKANTALUOKKA.OVI, "(ovetbyTilausID)", TietokantaluokatPronet.PRONET);
//		List<Tietokantaolio> ovet = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanoilla2(tilausidt, TIETOKANTALUOKKA.OVI, "(ovetbyTilausID)", TietokantaluokatPronet.PRONET);
		HashMap<String, List<Tietokantaolio>> ovetByTilausid = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(ovet, "tilausid");

	    long time3 = (System.nanoTime() - startTime)/1000000000;
//		System.out.println("time3: " + time3);
		List<Tietokantaolio> kaikki_ovet = new Vector<Tietokantaolio>();
		try{
			
			
			List<String> oviidt = new Vector<String>();
		    long time4 = (System.nanoTime() - startTime)/1000000000;
//			System.out.println("time4: " + time4);
			HashMap<String, Valinta> valinnat = TietokantaKasittelyCustom.hae_otsikot_laaja();
		    long time5 = (System.nanoTime() - startTime)/1000000000;
//			System.out.println("time5: " + time5);
			for(int j = 0; j < tilaukset.size(); ++j){
				Tietokantaolio tilaus = tilaukset.get(j);
				TietokantaKasittelyHelper.tayta_sisalto_mapista(tilaus, TIETOKANTALUOKKA.OVI, ovetByTilausid, tilaus.getFormID());
				for(Tietokantaolio ovi: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
//					String tilaussarja = ovi.getDokumentin_kentat().get("tilaussarjaid").getStringValue();
//					if(tilaussarjaid == null || tilaussarja.equals(tilaussarjaid) || "".equals(tilaussarjaid)){
						oviidt.add(ovi.getFormID());
//					}
				}
			}
			

		    long time6 = (System.nanoTime() - startTime)/1000000000;
//			System.out.println("time6: " + time6);
			List<Tietokantaolio> ovien_varusteet = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanoilla(oviidt, TIETOKANTALUOKKA.LISAVARUSTE, "(varusteetbyOviID)", TietokantaluokatPronet.PRONET);
			HashMap<String, List<Tietokantaolio>> ovien_varusteetByOviid = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(ovien_varusteet, "oviid");
			

		    long time7 = (System.nanoTime() - startTime)/1000000000;
//			System.out.println("time7: " + time7);
			for(int j = 0; j < tilaukset.size(); ++j){
				Tietokantaolio tilaus = tilaukset.get(j);
				//TOIMITUSAIKATIEDOT
				String toimitusaikatiedot = "";
				String toimitusviikko = tilaus.getDokumentin_kentat().get("toimitusviikko").getStringValue();
				String toimitusvuosi = tilaus.getDokumentin_kentat().get("toimitusvuosi").getStringValue();
				Date tarjousdate = tilaus.getDokumentin_kentat().get("tarjouspvm").getDateValue();
				String tarjouspvm = "";
				if(tarjousdate != null){
					tarjouspvm = ", " + Formatointi.dateformat1(tarjousdate);
				}
				toimitusaikatiedot = toimitusaikatiedot + toimitusviikko + "/" + toimitusvuosi + tarjouspvm;
				Dokumentin_kentta toimitusaikatiedot_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
				toimitusaikatiedot_kentta.setStringValue(toimitusaikatiedot);
				tilaus.getDokumentin_kentat().put("toimitusaikatiedot", toimitusaikatiedot_kentta);

				//LISÄTÄÄN LISTALLE KAIKKI OVET
				for(Tietokantaolio oviolio: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
					if("".equals(oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue().trim())){
						oviolio.getDokumentin_kentat().get("tilaussarjaid").setStringValue("Ei valittu");
					}
					String tilaussarja = oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue();
//					if(tilaussarjaid == null || tilaussarja.equals(tilaussarjaid)){
						kaikki_ovet.add(oviolio);
//					}
				}
				for(Tietokantaolio ovi: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
					Ovi2 oviolio = (Ovi2) ovi;
					for(String avain: tiedot_tilausdokumentilta()){
						oviolio.getDokumentin_kentat().put(avain, tilaus.getDokumentin_kentat().get(avain));
					}

					//Lisätään tilaussarjakenttä
					Dokumentin_kentta tilaussarjakentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					oviolio.getDokumenttiin_kuulumattomat_kentat().put("tilaussarja", tilaussarjakentta);
					Tietokantaolio sarja = tilaussarjamap.get(oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue());
					if(sarja != null){
						tilaussarjakentta.setStringValue(sarja.getDokumentin_kentat().get("nimi").getStringValue());
					}
					
					Apufunktiot.oven_kentat_selkokielisiksi(oviolio, valinnat, ovien_varusteetByOviid);
					Oviluonti.tayta_ovitiedot((Ovi2) oviolio);

					
					//Täytetään varastotiedot
					Apufunktiot.tayta_oven_varastotiedot(oviolio, yksikkomap, varastoartikkelimap, valinnat, null, maalien_varastokoodit);
					
					//Analysoidaan pintakäsittely
					pintakasittelyn_analysointi(oviolio);
				}
			}
		} 
		catch(Exception e){
			e.printStackTrace();
		}
	    long time8 = (System.nanoTime() - startTime)/1000000000;
//		System.out.println("time8: " + time8);

		return kaikki_ovet;
	}


	public static List<Ovi2> tayta_kaikki_ovet2(
			List<Tietokantaolio> tilaussarjat, 
			HashMap<String,Tietokantaolio> yksikkomap,
			HashMap<String,Tietokantaolio> varastoartikkelimap, 
			List<Tietokantaolio> tilaukset, 
			Set<String> sallitut_oviidt,
			HashMap<String, Tietokantaolio> maalien_varastokoodit
	){
		
		HashMap<String,Tietokantaolio> varastoartikkelit_by_kehakoodi = new HashMap<String,Tietokantaolio>();
//		System.out.println("varastoartikkelit_by_kehakoodi: " + varastoartikkelit_by_kehakoodi.size());
		for(Tietokantaolio varastoartikkeli: varastoartikkelimap.values()){
			String kehakoodi = varastoartikkeli.getDokumentin_kentat().get("kehakoodi").getStringValue();
			if(!"".equals(kehakoodi)){
//				System.out.println(kehakoodi);
			}
			varastoartikkelit_by_kehakoodi.put(kehakoodi, varastoartikkeli);
		}
		
		
//		System.out.println("tayta_kaikki_ovet- funktio alkaa");
//		if(tilaussarjat == null){
//		HashMap<String,Tietokantaolio> varastoartikkelimap = new HashMap<String,Tietokantaolio>();
		HashMap<String, Tietokantaolio> tilaussarjamap = TietokantaKasittelyHelper.muodosta_listasta_map(tilaussarjat);

//		for(Tietokantaolio varastoartikkeli: varastoartikkelit){
//			String tuotekoodi = varastoartikkeli.getDokumentin_kentat().get("tuotekoodi").getStringValue();
//			varastoartikkelimap.put(tuotekoodi, varastoartikkeli);
//		}

		List<String> tilausidt = new Vector<String>();
		//haetaan kaikki ovet
		for(Tietokantaolio tilaus: tilaukset){
			tilausidt.add(tilaus.getFormID());
		}

		List<Tietokantaolio> ovet = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanoilla(tilausidt, TIETOKANTALUOKKA.OVI, "(ovetbyTilausID)", TietokantaluokatPronet.PRONET);
		HashMap<String, List<Tietokantaolio>> ovetByTilausid = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(ovet, "tilausid");
		
		List<Ovi2> kaikki_ovet = new Vector<Ovi2>();
		List<Tietokantaolio> kaikki_ovet2 = new Vector<Tietokantaolio>();
		try{
			
			
			List<String> oviidt = new Vector<String>();
			HashMap<String, Valinta> valinnat = TietokantaKasittelyCustom.hae_otsikot_laaja();
			for(int j = 0; j < tilaukset.size(); ++j){
				Tietokantaolio tilaus = tilaukset.get(j);
				TietokantaKasittelyHelper.tayta_sisalto_mapista(tilaus, TIETOKANTALUOKKA.OVI, ovetByTilausid, tilaus.getFormID());
				for(Tietokantaolio ovi: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
//					String tilaussarja = ovi.getDokumentin_kentat().get("tilaussarjaid").getStringValue();
//					if(tilaussarjaid == null || tilaussarja.equals(tilaussarjaid) || "".equals(tilaussarjaid)){
						oviidt.add(ovi.getFormID());
//					}
				}
			}
			
			List<Tietokantaolio> ovien_varusteet = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanoilla(oviidt, TIETOKANTALUOKKA.LISAVARUSTE, "(varusteetbyOviID)", TietokantaluokatPronet.PRONET);
			HashMap<String, List<Tietokantaolio>> ovien_varusteetByOviid = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(ovien_varusteet, "oviid");
			
			
			for(int j = 0; j < tilaukset.size(); ++j){
				Tietokantaolio tilaus = tilaukset.get(j);
				//TOIMITUSAIKATIEDOT
				String toimitusaikatiedot = "";
				String toimitusviikko = tilaus.getDokumentin_kentat().get("toimitusviikko").getStringValue();
				String toimitusvuosi = tilaus.getDokumentin_kentat().get("toimitusvuosi").getStringValue();
				Date tarjousdate = tilaus.getDokumentin_kentat().get("tarjouspvm").getDateValue();
				String tarjouspvm = "";
				if(tarjousdate != null){
					tarjouspvm = ", " + Formatointi.dateformat1(tarjousdate);
				}
				toimitusaikatiedot = toimitusaikatiedot + toimitusviikko + "/" + toimitusvuosi + tarjouspvm;
				Dokumentin_kentta toimitusaikatiedot_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
				toimitusaikatiedot_kentta.setStringValue(toimitusaikatiedot);
				tilaus.getDokumentin_kentat().put("toimitusaikatiedot", toimitusaikatiedot_kentta);

				//LISÄTÄÄN LISTALLE KAIKKI OVET
				for(Tietokantaolio oviolio: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
					if("".equals(oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue().trim())){
						oviolio.getDokumentin_kentat().get("tilaussarjaid").setStringValue("Ei valittu");
					}
					String tilaussarja = oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue();
//					if(tilaussarjaid == null || tilaussarja.equals(tilaussarjaid)){
					if(sallitut_oviidt.contains(oviolio.getDokumentin_kentat().get("oviid").getStringValue()))
						kaikki_ovet.add((Ovi2)oviolio);
						kaikki_ovet2.add(oviolio);
//					}
				}
				for(Tietokantaolio ovi: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
					Ovi2 oviolio = (Ovi2) ovi;
					for(String avain: tiedot_tilausdokumentilta()){
						oviolio.getDokumentin_kentat().put(avain, tilaus.getDokumentin_kentat().get(avain));
					}

					//Lisätään tilaussarjakenttä
					Dokumentin_kentta tilaussarjakentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					oviolio.getDokumenttiin_kuulumattomat_kentat().put("tilaussarja", tilaussarjakentta);
					Tietokantaolio sarja = tilaussarjamap.get(oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue());
					if(sarja != null){
						tilaussarjakentta.setStringValue(sarja.getDokumentin_kentat().get("nimi").getStringValue());
					}
					
					Apufunktiot.oven_kentat_selkokielisiksi(varastoartikkelimap, oviolio, valinnat, ovien_varusteetByOviid);
					
					Oviluonti.tayta_ovitiedot(oviolio);
					
					//Täytetään varastotiedot
					Apufunktiot.tayta_oven_varastotiedot(oviolio, yksikkomap, varastoartikkelimap, valinnat, null, maalien_varastokoodit);
					
					//Analysoidaan pintakäsittely
					pintakasittelyn_analysointi(oviolio);
				}
			}
			Liite_kehatilaus_EXCEL2.hae_kehatiedot_varastoohjelmaa_varten(kaikki_ovet2, varastoartikkelit_by_kehakoodi);
			
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return kaikki_ovet;
	}
	
	public static void tayta_oven_varastotiedot(
//			HashMap<String,List<Tietokantaolio>> saldovahennykset_by_oviid,
			Ovi2 ovi, 
			HashMap<String, Tietokantaolio> yksikkomap,
			HashMap<String, Tietokantaolio> varastoartikkelimap,
			HashMap<String, Valinta> valinnat,
			HashMap<String,List<Tietokantaolio>> saldovahennykset_by_oviid_kaikki,
			HashMap<String, Tietokantaolio> maalien_varastokoodit
		){
		try{
//			System.out.println("tayta_oven_varastotiedot");
			if(varastoartikkelimap != null){
				if(varastoartikkelimap.size() > 0){

					
					Dokumentin_kentta dk = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.LIST);
					ovi.getDokumenttiin_kuulumattomat_kentat().put("varastokoodi", dk);
					
					//haetaan kehien varastokoodit
//					dk.getListValue().addAll(Liite_kehatilaus_EXCEL2.hae_kehatiedot_varastoohjelmaa_varten(ovi, varastoartikkelit_by_kehakoodi, lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat))

					//haetaan maalien varastokoodit
					HashMap<String,String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi, true);
					String sisavari = varit.get("sisavari");
					String ulkovari = varit.get("ulkovari");
//					System.out.println("sisavari: " + sisavari);
					if(sisavari != null){
						Tietokantaolio maalin_varastokoodi = maalien_varastokoodit.get(sisavari.toLowerCase());
//						System.out.println("maalin_varastokoodi: " + maalin_varastokoodi);
						if(maalin_varastokoodi != null){
							String varastokoodi = maalin_varastokoodi.getDokumentin_kentat().get("varastokoodi").getStringValue();
							dk.getListValue().add(varastokoodi);
						}
					}
					if(ulkovari != null){
						Tietokantaolio maalin_varastokoodi = maalien_varastokoodit.get(ulkovari.toLowerCase());
						if(maalin_varastokoodi != null){
							String varastokoodi = maalin_varastokoodi.getDokumentin_kentat().get("varastokoodi").getStringValue();
							dk.getListValue().add(varastokoodi);
						}
					}
					

					//haetaan vastaraudan varastokoodi
					HashMap<String, String> vastarautamap = TietokantaKasittelyCustom.vastarautamap();
					String vastarauta = ovi.getDokumentin_kentat().get("vastarauta").getStringValue();
					if(!"".equals(vastarauta) && vastarauta != null){
						String vastaraudan_varastokoodi = vastarautamap.get(vastarauta);
						if(vastaraudan_varastokoodi != null){
							dk.getListValue().add(vastaraudan_varastokoodi);
						}
					}
					
					List<String> oven_koodikentat = Apufunktiot.oven_koodikentat();
					for(String kenttanimi: ovi.getDokumentin_kentat().keySet()){
						if(ovi.getDokumentin_kentat().get(kenttanimi) != null){
							Dokumentin_kentta alkuperainen_kentta = ovi.getDokumentin_kentat().get(kenttanimi);

							if(oven_koodikentat.contains(kenttanimi)){
								String koodi = alkuperainen_kentta.getStringValue();
								Valinta valinta = valinnat.get(koodi);
								if(valinta != null){
									dk.getListValue().addAll(valinta.hae_varastokoodit(varastoartikkelimap,ovi));
								}
							}
						}
					}
					
					for(Tietokantaolio lisavaruste: ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE)){
						String valintaid = lisavaruste.getDokumentin_kentat().get("valintaid").getStringValue();

//						Dokumentin_kentta varastokoodikentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.LIST);
						Valinta valinta = valinnat.get(valintaid);
						if(valinta != null){
							dk.getListValue().addAll(valinta.hae_varastokoodit(varastoartikkelimap,ovi));
						}
//						lisavaruste.getDokumenttiin_kuulumattomat_kentat().put("varastokoodi", varastokoodikentta);
					}
					ovi.getDokumenttiin_kuulumattomat_kentat().get("varastokoodi").setListValue(Apufunktiot.vahenna_poikkeukset(ovi, varastoartikkelimap));
					TietokantaKasittelyCustom.tayta_vahennettavat_koodit(ovi, yksikkomap, varastoartikkelimap, null, saldovahennykset_by_oviid_kaikki);
				

				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}
	
	private static List<String> vahenna_poikkeukset(Ovi2 ovi, HashMap<String, Tietokantaolio> varastoartikkelimap){

		String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
		int nro = (int) ovi.getDokumentin_kentat().get("nro").getDoubleValue();
		String ovitunniste = tilausnumero + "/" + nro;
//		System.out.println("saranatarkistus");
		List<String> paivitetty_lista = new ArrayList<String>();
		boolean on_nostosarana = false;
		for(String tuotekoodi: ovi.getDokumenttiin_kuulumattomat_kentat().get("varastokoodi").getListValue()){
			Tietokantaolio varastoartikkeli = varastoartikkelimap.get(tuotekoodi);
			if(varastoartikkeli != null){
				String lisatietoja = varastoartikkeli.getDokumentin_kentat().get("lisatietoja").getStringValue();
				if("on_nostosarana".equals(lisatietoja)){
					on_nostosarana = true;
				}
			}
		}
			for(String tuotekoodi: ovi.getDokumenttiin_kuulumattomat_kentat().get("varastokoodi").getListValue()){
				Tietokantaolio varastoartikkeli = varastoartikkelimap.get(tuotekoodi);
				if(varastoartikkeli != null){
					boolean saa_lisata = true;
					if(on_nostosarana){
							String lisatietoja = varastoartikkeli.getDokumentin_kentat().get("lisatietoja").getStringValue();
							if(!"on_nostosarana".equals(lisatietoja) && Valinta.tarkista_onko_varastoartikkeli_sarana(varastoartikkeli)){
								saa_lisata = false;
							}
					}
					if("Kynnys: EI KYNNYSTÄ".equals(ovi.hae_kynnystieto_kokoonpanolappu())){
						List<String> taglista = varastoartikkeli.getDokumentin_kentat().get("tagit").getListValue();
						if(taglista.contains("0723D430B6CFA79EC2258982002CF36E")){
							saa_lisata = false; 
						}
							
					}
					if(saa_lisata){
						paivitetty_lista.add(tuotekoodi);
					}
				}
			}
//		else{
////			if("39993/1".equals(ovitunniste)){
////				System.out.println("varastokoodit: " + ovi.getDokumenttiin_kuulumattomat_kentat().get("varastokoodi").getListValue());
//////				System.out.println("paivitetty_lista: " + paivitetty_lista);
////			}
//			return ovi.getDokumenttiin_kuulumattomat_kentat().get("varastokoodi").getListValue();
//		}
//		if("39993/1".equals(ovitunniste)){
//			System.out.println("varastokoodit: " + ovi.getDokumenttiin_kuulumattomat_kentat().get("varastokoodi").getListValue());
//			System.out.println("paivitetty_lista: " + paivitetty_lista);
//		}
		return paivitetty_lista;
	}

	public static List<Tietokantaolio> tayta_sarjoitettavat_ovet(List<Tietokantaolio> tilaukset){

		List<Tietokantaolio> tilaussarjat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA, "TilaussarjatByTilaussarjaID", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		HashMap<String, Tietokantaolio> tilaussarjamap = TietokantaKasittelyHelper.muodosta_listasta_map(tilaussarjat);

		List<String> tilausidt = new Vector<String>();
		//haetaan kaikki ovet
		for(Tietokantaolio tilaus: tilaukset){
			tilausidt.add(tilaus.getFormID());
		}

		List<Tietokantaolio> ovet = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanoilla(tilausidt, TIETOKANTALUOKKA.OVI, "(ovetbyTilausID)", TietokantaluokatPronet.PRONET);
		HashMap<String, List<Tietokantaolio>> ovetByTilausid = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(ovet, "tilausid");
		
		
		List<Tietokantaolio> sarjoitettavat_ovet = new Vector<Tietokantaolio>();
		log("täytetään sarjoitettavat ovet");
		try{
			
			
			List<String> oviidt = new Vector<String>();
			HashMap<String, Valinta> valinnat = TietokantaKasittelyCustom.hae_otsikot_laaja();
			for(int j = 0; j < tilaukset.size(); ++j){
				Tietokantaolio tilaus = tilaukset.get(j);
				TietokantaKasittelyHelper.tayta_sisalto_mapista(tilaus, TIETOKANTALUOKKA.OVI, ovetByTilausid, tilaus.getFormID());
				for(Tietokantaolio ovi: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
					oviidt.add(ovi.getFormID());
				}
			}
			List<Tietokantaolio> ovien_varusteet = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanoilla(oviidt, TIETOKANTALUOKKA.LISAVARUSTE, "(varusteetbyOviID)", TietokantaluokatPronet.PRONET);
			HashMap<String, List<Tietokantaolio>> ovien_varusteetByOviid = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(ovien_varusteet, "oviid");
			
			
			for(Tietokantaolio tilaus: tilaukset){
				log("tilaustiedot: " + tilaus.getDokumentin_kentat().get("merkki").getStringValue());
				//TOIMITUSAIKATIEDOT
				String toimitusaikatiedot = "";
				String toimitusviikko = tilaus.getDokumentin_kentat().get("toimitusviikko").getStringValue();
				String toimitusvuosi = tilaus.getDokumentin_kentat().get("toimitusvuosi").getStringValue();
				Date tarjousdate = tilaus.getDokumentin_kentat().get("tarjouspvm").getDateValue();
				String tarjouspvm = "";
				if(tarjousdate != null){
					tarjouspvm = ", " + Formatointi.dateformat1(tarjousdate);
				}
				toimitusaikatiedot = toimitusaikatiedot + toimitusviikko + "/" + toimitusvuosi + tarjouspvm;
				Dokumentin_kentta toimitusaikatiedot_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
				toimitusaikatiedot_kentta.setStringValue(toimitusaikatiedot);
				tilaus.getDokumentin_kentat().put("toimitusaikatiedot", toimitusaikatiedot_kentta);

//				TietokantaKasittelyHelper.tayta_sisalto(tilaus, TIETOKANTALUOKKA.OVI, "(ovetbyTilausID)", TietokantaluokatPronet.PRONET);

				//LISÄTÄÄN LISTALLE VAIN OVET, JOILLA EI OLE SARJAMERKINTÄÄ
				for(Tietokantaolio oviolio: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
					log("ovitiedot: " + oviolio.getFormID() + " - " + oviolio.getDokumentin_kentat().get("oviluokka").getStringValue() + " - " + oviolio.getDokumentin_kentat().get("ovirakenne").getStringValue());
					if("".equals(oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue().trim())
							||"Ei valittu".equals(oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue().trim())){
						log("sarjoittamaton: " + oviolio.getFormID());
						sarjoitettavat_ovet.add(oviolio);
					}
				}
				for(Tietokantaolio oviolio: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
					for(String avain: tiedot_tilausdokumentilta()){
						oviolio.getDokumentin_kentat().put(avain, tilaus.getDokumentin_kentat().get(avain));
					}

					//Lisätään tilaussarjakenttä
					Dokumentin_kentta tilaussarjakentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					oviolio.getDokumenttiin_kuulumattomat_kentat().put("tilaussarja", tilaussarjakentta);
					Tietokantaolio sarja = tilaussarjamap.get(oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue());
					if(sarja != null){
						tilaussarjakentta.setStringValue(sarja.getDokumentin_kentat().get("nimi").getStringValue());
					}
					
					Apufunktiot.oven_kentat_selkokielisiksi(oviolio, valinnat, ovien_varusteetByOviid);
//					Oviluonti.ovimallin_valinta((Ovi2) oviolio);
					Oviluonti.tayta_ovitiedot((Ovi2) oviolio);
					
					//Analysoidaan pintakäsittely
					pintakasittelyn_analysointi(oviolio);
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return sarjoitettavat_ovet;
	}
	
	public static void pintakasittelyn_analysointi(Tietokantaolio ovi){
		String pintakasittelyn_erikoisvari_teknos_ulko = ovi.getDokumentin_kentat().get("teknos").getStringValue();
		String pintakasittelyn_erikoisvari_ral_ulko = ovi.getDokumentin_kentat().get("ral").getStringValue();
		String pintakasittelyn_erikoisvari_teknos_sisa = ovi.getDokumentin_kentat().get("teknos2").getStringValue();
		String pintakasittelyn_erikoisvari_ral_sisa = ovi.getDokumentin_kentat().get("ral2").getStringValue();

		String pintakasittely_erikoisvari_sisa = "";
		if(!"".equals(pintakasittelyn_erikoisvari_teknos_sisa.trim())){
			pintakasittely_erikoisvari_sisa = "Teknos: " + pintakasittelyn_erikoisvari_teknos_sisa;
		}
		if(!"".equals(pintakasittelyn_erikoisvari_ral_sisa.trim())){
			if(!"".equals(pintakasittely_erikoisvari_sisa.trim())){
				pintakasittely_erikoisvari_sisa = pintakasittely_erikoisvari_sisa + ", ";
			}
			pintakasittelyn_erikoisvari_ral_sisa = "RAL: " + pintakasittelyn_erikoisvari_ral_sisa;
			pintakasittely_erikoisvari_sisa = pintakasittely_erikoisvari_sisa + pintakasittelyn_erikoisvari_ral_sisa;
		}
		
		String pintakasittely_erikoisvari_ulko = "";
		if(!"".equals(pintakasittelyn_erikoisvari_teknos_ulko.trim())){
			pintakasittely_erikoisvari_ulko = "Teknos: " + pintakasittelyn_erikoisvari_teknos_ulko;
		}
		if(!"".equals(pintakasittelyn_erikoisvari_ral_ulko.trim())){
			if(!"".equals(pintakasittely_erikoisvari_ulko.trim())){
				pintakasittely_erikoisvari_ulko = pintakasittely_erikoisvari_ulko + ", ";
			}
			pintakasittelyn_erikoisvari_ral_ulko = "RAL: " + pintakasittelyn_erikoisvari_ral_ulko;
			pintakasittely_erikoisvari_ulko = pintakasittely_erikoisvari_ulko + pintakasittelyn_erikoisvari_ral_ulko;
		}
		
		ovi.getDokumentin_kentat().get("pintakasittely_erikoisvari_sisa").setStringValue(pintakasittely_erikoisvari_sisa);
		ovi.getDokumentin_kentat().get("pintakasittely_erikoisvari_ulko").setStringValue(pintakasittely_erikoisvari_ulko);
	}
	
	public static void lisavarusteiden_valintakentat_selkokieliseksi(Tietokantaolio lisavaruste, HashMap<String, Valinta> valinnat) {

			Dokumentin_kentta kentta = lisavaruste.getDokumentin_kentat().get("valintaid");
			String koodi = kentta.getStringValue();
			String arvo = "";
			String viestitl = "";
			Valinta valinta = valinnat.get(koodi);
			if(valinta != null){
				arvo = valinta.getNimi();
				viestitl = valinta.getViesti_tyolapuille();
				if(!"".equals(viestitl)){
					Dokumentin_kentta viesti_tyolapulle_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					viesti_tyolapulle_kentta.setStringValue(viestitl);
					lisavaruste.getDokumenttiin_kuulumattomat_kentat().put("viesti_tyolapuille", viesti_tyolapulle_kentta);
				}
			}
			
			Dokumentin_kentta selkokielikentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
			selkokielikentta.setStringValue(arvo);
			lisavaruste.getDokumenttiin_kuulumattomat_kentat().put("valinta", selkokielikentta);
	}
	
	public static void oven_kentat_selkokielisiksi(Tietokantaolio ovi, HashMap<String, Valinta> valinnat, HashMap<String, List<Tietokantaolio>> ovien_varusteetByOviid) {
		HashMap<String,Tietokantaolio> varastoartikkelimap = new HashMap<String,Tietokantaolio>();
		Apufunktiot.oven_kentat_selkokielisiksi(varastoartikkelimap, ovi, valinnat, ovien_varusteetByOviid);
	}
		
	public static void oven_kentat_selkokielisiksi(HashMap<String,Tietokantaolio> varastoartikkelimap, Tietokantaolio ovi, HashMap<String, Valinta> valinnat, HashMap<String, List<Tietokantaolio>> ovien_varusteetByOviid) {
//		ovi.getDokumentin_kentat().get("lukkorunko").setStringValue("0884E92B03D5D7A6C2257FF100334F32");
		//kentät joiden arvo on id ja viittaa valintadokumenttiin
		List<String> oven_koodikentat =  Apufunktiot.oven_koodikentat();

		//tekstikentistä numeroiksi
		List<String> tekstikentista_numeroiksi = Arrays.asList(
				"jakopuu",
				"jakopuu2",
				"lasivahvuus",
				"lasiaukkokorkeus",
				"lasiaukkoleveys",
				"karmisyvyys",
				"ovileveys",
				"ovikorkeus"
		);
		//haetaan ensin id:tä vastaava selkokielinen teksti ja muokataan se tarvittaessa numeromuotoon
		for(String kenttanimi: ovi.getDokumentin_kentat().keySet()){
			if(ovi.getDokumentin_kentat().get(kenttanimi) != null){
				Dokumentin_kentta analysoitava_kentta = ovi.getDokumentin_kentat().get(kenttanimi);
				Dokumentin_kentta alkuperainen_kentta = ovi.getDokumentin_kentat().get(kenttanimi);

				if(oven_koodikentat.contains(kenttanimi)){
					String koodi = alkuperainen_kentta.getStringValue();
					Valinta valinta = valinnat.get(koodi);
					String arvo = "";
					String viesti_tyolapuille = "";
					if(valinta != null){
						
						viesti_tyolapuille = valinta.getViesti_tyolapuille();
						arvo = valinta.getNimi();
						if(arvo == null){
							arvo = koodi;
						}
						if(!"".equals(valinta.getLasirakenneid()) && "lasivahvuus".equals(kenttanimi)){
							
							Dokumentin_kentta lasirakenneid_hinnastovalinnasta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
							lasirakenneid_hinnastovalinnasta.setStringValue(valinta.getLasirakenneid());
							Dokumentin_kentta lasirakenneid_hinnastovalinnasta2 = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
							lasirakenneid_hinnastovalinnasta2.setStringValue(valinta.getLasirakenneid2());
							Dokumentin_kentta lasirakenneid_hinnastovalinnasta3 = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
							lasirakenneid_hinnastovalinnasta3.setStringValue(valinta.getLasirakenneid3());
							Dokumentin_kentta lasirakenneid_hinnastovalinnasta4 = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
							lasirakenneid_hinnastovalinnasta4.setStringValue(valinta.getLasirakenneid4());
							
							ovi.getDokumenttiin_kuulumattomat_kentat().put("lasirakenneid_hinnastovalinnasta", lasirakenneid_hinnastovalinnasta);
							ovi.getDokumenttiin_kuulumattomat_kentat().put("lasirakenneid_hinnastovalinnasta2", lasirakenneid_hinnastovalinnasta2);
							ovi.getDokumenttiin_kuulumattomat_kentat().put("lasirakenneid_hinnastovalinnasta3", lasirakenneid_hinnastovalinnasta3);
							ovi.getDokumenttiin_kuulumattomat_kentat().put("lasirakenneid_hinnastovalinnasta4", lasirakenneid_hinnastovalinnasta4);
							
						}
					}
					arvo = arvo.replace("Ei löytynyt", "");
					Dokumentin_kentta selkokielinen_kentta = alkuperainen_kentta.kopioi();
					selkokielinen_kentta.setStringValue(arvo);
					ovi.getDokumenttiin_kuulumattomat_kentat().put(kenttanimi, selkokielinen_kentta);
					if(!"".equals(viesti_tyolapuille)){
						Dokumentin_kentta viesti_tyolapuille_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
						viesti_tyolapuille_kentta.setStringValue(viesti_tyolapuille);
						ovi.getDokumenttiin_kuulumattomat_kentat().put(kenttanimi + "_viesti_tyolapuille", viesti_tyolapuille_kentta);
					}
					analysoitava_kentta = selkokielinen_kentta;
				}
				else{
					Dokumentin_kentta selkokielinen_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					selkokielinen_kentta.setStringValue(alkuperainen_kentta.getStringValue());
					ovi.getDokumenttiin_kuulumattomat_kentat().put(kenttanimi, selkokielinen_kentta);
				}
				if(tekstikentista_numeroiksi.contains(kenttanimi)){
					String stringValue = analysoitava_kentta.getStringValue();
					Double doubleValue = 0.0;
					try{
						doubleValue = Double.parseDouble(stripNonDigits(stringValue));
					}
					catch(Exception e){
						
					}
					analysoitava_kentta.setDoubleValue(doubleValue);
				}
						
				ovi.getSisalto().put(TIETOKANTALUOKKA.LISAVARUSTE, new Vector<Tietokantaolio>());
				if(ovien_varusteetByOviid != null){
					TietokantaKasittelyHelper.tayta_sisalto_mapista(ovi, TIETOKANTALUOKKA.LISAVARUSTE, ovien_varusteetByOviid, ovi.getFormID());
					for(Tietokantaolio lisavaruste: ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE)){
						lisavarusteiden_valintakentat_selkokieliseksi(lisavaruste, valinnat);
					}
				}
			}
		}
	}
	
private static List<String> oven_koodikentat() {

	List<String> oven_koodikentat =  Arrays.asList(
			"karmivari",
			"kynnys",
					"pintahelat", //kokoonpanoluettelossa ok
					"lasitus", //ei kokoonpanoluettelossa
					"lasitus_vaihtoehto2", //ei kokoonpanoluettelossa
					"lasitus_vaihtoehto3", //ei kokoonpanoluettelossa
					"karmisyvyys",//kokoonpanoluettelossa ok
					"paneeli", //kokoonpanoluettelossa ok
					"paneeli2", //kokoonpanoluettelossa ok
					"lasiaukko", //ei kokoonpanoluettelossa 
					"lasipaksuus1_sisa",
					"lasipaksuus2_sisa",
					"lasipaksuus3_sisa",
					"lasipaksuus1_ulko",
					"lasipaksuus2_ulko",
					"lasipaksuus3_ulko",
					"ovirakenne",
					"ovimalli",
					"ovireuna", 
					"ovireuna_pinta", 
					"ovireuna_vari", 
					"ovityyppi",
					"painike",//kokoonpanoluettelossa ok
					"painike_asennus",
					"lukkorunko", //kokoonpanoluettelossa ok
					"lukkorunko2", //kokoonpanoluettelossa ok
					"tyyppihyvaksynta", 
					"vari", //kokoonpanoluettelossa ok
					"vari2", //kokoonpanoluettelossa ok
					"varikartta", //kokoonpanoluettelossa ok
					"varikartta2", //kokoonpanoluettelossa ok
					"oven_vari",
					"kaksivari",
					"palotiiviste",
					"ristikkovalinta",
					"lasivahvuus",
					"sarjoitus",
					"saranat",
					"viilu"
			);
		return oven_koodikentat;
	}

//	public static List<Tietokantaolio> tayta_sarjoitettu_ovi(List<Tietokantaolio> tilaukset, String oviid){
//		
//		List<Tietokantaolio> ovikohtaiset_valoaukkoasetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET, "Levikekohtaisetvaloaukkoasetukset", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
//		HashMap<String, List<Tietokantaolio>> valoaukkoasetukset_by_oviid_kaynti_tai_levikeovi = TietokantaKasittelyHelper.muodosta_listasta_map_valituilla_kenttanimilla(ovikohtaiset_valoaukkoasetukset, Arrays.asList("oviid","kaynti_tai_levikeovi"));
//		List<Tietokantaolio> tilaussarjat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA, "TilaussarjatByTilaussarjaID", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
//		HashMap<String, Tietokantaolio> tilaussarjamap = TietokantaKasittelyHelper.muodosta_listasta_map(tilaussarjat);
//
//		List<String> tilausidt = new Vector<String>();
//		//haetaan kaikki ovet
//		for(Tietokantaolio tilaus: tilaukset){
//			tilausidt.add(tilaus.getFormID());
//		}
//		List<Tietokantaolio> sarjoitetut_ovet = new Vector<Tietokantaolio>();
//		List<Tietokantaolio> kaikki_ovet = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanoilla(tilausidt, TIETOKANTALUOKKA.OVI, "(ovetbyTilausID)", TietokantaluokatPronet.PRONET);
//		HashMap<String, List<Tietokantaolio>> ovetByTilausid = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(kaikki_ovet, "tilausid");
//	
//	
//		try{
//			
//
//			List<String> oviidt = new Vector<String>();
//			HashMap<String, Valinta> valinnat = TietokantaKasittelyCustom.hae_otsikot_laaja();
//			for(int j = 0; j < tilaukset.size(); ++j){
//				Tietokantaolio tilaus = tilaukset.get(j);
//				TietokantaKasittelyHelper.tayta_sisalto_mapista(tilaus, TIETOKANTALUOKKA.OVI, ovetByTilausid, tilaus.getFormID());
//				for(Tietokantaolio ovi: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
//					
//					//lisätään kentät joiden perusteella nähdään onko ovella custom-lasiaukkoja
//					Dokumentin_kentta ko_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
//					ovi.getDokumenttiin_kuulumattomat_kentat().put("custom_valoaukko_kayntiovi", ko_kentta);
//					if(valoaukkoasetukset_by_oviid_kaynti_tai_levikeovi.get(ovi.getFormID() + "kayntiovi") != null){
//						ko_kentta.setStringValue("Kyllä");
//					}
//					
//					Dokumentin_kentta l_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
//					ovi.getDokumenttiin_kuulumattomat_kentat().put("custom_valoaukko_levikeovi", l_kentta);
//					if(valoaukkoasetukset_by_oviid_kaynti_tai_levikeovi.get(ovi.getFormID() + "levike") != null){
//						l_kentta.setStringValue("Kyllä");
//					}
//					
//					oviidt.add(ovi.getFormID());
//				}
//			}
//			List<Tietokantaolio> ovien_varusteet = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanoilla(oviidt, TIETOKANTALUOKKA.LISAVARUSTE, "(varusteetbyOviID)", TietokantaluokatPronet.PRONET);
//			HashMap<String, List<Tietokantaolio>> ovien_varusteetByOviid = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(ovien_varusteet, "oviid");
//			
//
//			log("täytetään sarjoitetut ovet");
//			for(Tietokantaolio tilaus: tilaukset){
//				
//				log("tilaustiedot: " + tilaus.getDokumentin_kentat().get("merkki").getStringValue());
//				//TOIMITUSAIKATIEDOT
//				String toimitusaikatiedot = "";
//				String toimitusviikko = tilaus.getDokumentin_kentat().get("toimitusviikko").getStringValue();
//				String toimitusvuosi = tilaus.getDokumentin_kentat().get("toimitusvuosi").getStringValue();
//				Date tarjousdate = tilaus.getDokumentin_kentat().get("tarjouspvm").getDateValue();
//				String tarjouspvm = "";
//				if(tarjousdate != null){
//					tarjouspvm = ", " + Formatointi.dateformat1(tarjousdate);
//				}
//				toimitusaikatiedot = toimitusaikatiedot + toimitusviikko + "/" + toimitusvuosi + tarjouspvm;
//				Dokumentin_kentta toimitusaikatiedot_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
//				toimitusaikatiedot_kentta.setStringValue(toimitusaikatiedot);
//				tilaus.getDokumentin_kentat().put("toimitusaikatiedot", toimitusaikatiedot_kentta);
//
////				TietokantaKasittelyHelper.tayta_sisalto(tilaus, TIETOKANTALUOKKA.OVI, "(ovetbyTilausID)", TietokantaluokatPronet.PRONET);
//				//LISÄTÄÄN LISTALLE VAIN OVET, JOILLA ON JO SARJAMERKINTÄ
//				for(Tietokantaolio oviolio: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
//					String oven_tilaussarjaid = oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue().trim();
//					log("ovitiedot: " + oviolio.getFormID() + " - " + oviolio.getDokumentin_kentat().get("oviluokka").getStringValue() + " - " + oviolio.getDokumentin_kentat().get("ovirakenne").getStringValue() + " - " + oven_tilaussarjaid);
//					if(!"".equals(oven_tilaussarjaid) &&!"Ei valittu".equals(oven_tilaussarjaid)){
//						log("sarjoitettu: " + oviolio.getFormID());
//						sarjoitetut_ovet.add(oviolio);
//					}
//				}
////				
////				for(Tietokantaolio oviolio: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
//				for(Tietokantaolio oviolio: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
//					oviolio.tayta_kaikki_tiedot();
//					for(String avain: tiedot_tilausdokumentilta()){
//						oviolio.getDokumentin_kentat().put(avain, tilaus.getDokumentin_kentat().get(avain));
//					}
//					
//					//Lisätään tilaussarjakenttä
//					Dokumentin_kentta tilaussarjakentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
//					oviolio.getDokumenttiin_kuulumattomat_kentat().put("tilaussarja", tilaussarjakentta);
//					Tietokantaolio sarja = tilaussarjamap.get(oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue());
//					if(sarja != null){
//						tilaussarjakentta.setStringValue(sarja.getDokumentin_kentat().get("nimi").getStringValue());
//					}
//					
//					Dokumentin_kentta tilaus_unid_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
//					tilaus_unid_kentta.setStringValue(tilaus.getUNID());
//					oviolio.getDokumenttiin_kuulumattomat_kentat().put("tilausunid", tilaus_unid_kentta);
//					Apufunktiot.oven_kentat_selkokielisiksi(oviolio, valinnat, ovien_varusteetByOviid);
////					Oviluonti.ovimallin_valinta((Ovi2) oviolio);
////					log("rakenne: " + oviolio.getDokumenttiin_kuulumattomat_kentat().get("ovirakenne").getStringValue());
//					Oviluonti.tayta_ovitiedot((Ovi2) oviolio);
//					
//					//Analysoidaan pintakäsittely
//					pintakasittelyn_analysointi(oviolio);
//				}
//			}
//		}
//		catch(Exception e){
//			e.printStackTrace();
//		}
//		return sarjoitetut_ovet;
//	}
	
	public static List<Tietokantaolio> tayta_sarjoitettu_ovi(List<Tietokantaolio> tilaukset,String oviid){
		List<String> hakusanat= Arrays.asList(oviid+"kayntiovi",oviid+"levike");
		List<Tietokantaolio> ovikohtaiset_valoaukkoasetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanoilla(hakusanat,TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET, "Levikekohtaisetvaloaukkoasetukset", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		HashMap<String, List<Tietokantaolio>> valoaukkoasetukset_by_oviid_kaynti_tai_levikeovi = TietokantaKasittelyHelper.muodosta_listasta_map_valituilla_kenttanimilla(ovikohtaiset_valoaukkoasetukset, Arrays.asList("oviid","kaynti_tai_levikeovi"));
		List<Tietokantaolio> tilaussarjat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA, "TilaussarjatByTilaussarjaID", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		HashMap<String, Tietokantaolio> tilaussarjamap = TietokantaKasittelyHelper.muodosta_listasta_map(tilaussarjat);

//		List<String> tilausidt = new Vector<String>();
//		//haetaan kaikki ovet
//		for(Tietokantaolio tilaus: tilaukset){
//			tilausidt.add(tilaus.getFormID());
//		}
		List<Tietokantaolio> sarjoitetut_ovet = new Vector<Tietokantaolio>();
		List<Tietokantaolio> kaikki_ovet = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanalla(oviid, TIETOKANTALUOKKA.OVI, "(ovetbyOviID)", TietokantaluokatPronet.PRONET);
		HashMap<String, List<Tietokantaolio>> ovetByOviid = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(kaikki_ovet, "tilausid");
		
		try{
			List<String> oviidt = new Vector<String>();
			HashMap<String, Valinta> valinnat = TietokantaKasittelyCustom.hae_otsikot_laaja();
			for(int j = 0; j < tilaukset.size(); ++j){
				Tietokantaolio tilaus = tilaukset.get(j);
				TietokantaKasittelyHelper.tayta_sisalto_mapista(tilaus, TIETOKANTALUOKKA.OVI, ovetByOviid, tilaus.getFormID());
				for(Tietokantaolio ovi: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
					
					//lisätään kentät joiden perusteella nähdään onko ovella custom-lasiaukkoja
					Dokumentin_kentta ko_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					ovi.getDokumenttiin_kuulumattomat_kentat().put("custom_valoaukko_kayntiovi", ko_kentta);
					if(valoaukkoasetukset_by_oviid_kaynti_tai_levikeovi.get(ovi.getFormID() + "kayntiovi") != null){
						ko_kentta.setStringValue("Kyllä");
					}
					
					Dokumentin_kentta l_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					ovi.getDokumenttiin_kuulumattomat_kentat().put("custom_valoaukko_levikeovi", l_kentta);
					if(valoaukkoasetukset_by_oviid_kaynti_tai_levikeovi.get(ovi.getFormID() + "levike") != null){
						l_kentta.setStringValue("Kyllä");
					}
					
					oviidt.add(ovi.getFormID());
				}
			}
			List<Tietokantaolio> ovien_varusteet = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanoilla(oviidt, TIETOKANTALUOKKA.LISAVARUSTE, "(varusteetbyOviID)", TietokantaluokatPronet.PRONET);
			HashMap<String, List<Tietokantaolio>> ovien_varusteetByOviid = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(ovien_varusteet, "oviid");
			

			for(Tietokantaolio tilaus: tilaukset){
				
				//TOIMITUSAIKATIEDOT
				String toimitusaikatiedot = "";
				String toimitusviikko = tilaus.getDokumentin_kentat().get("toimitusviikko").getStringValue();
				String toimitusvuosi = tilaus.getDokumentin_kentat().get("toimitusvuosi").getStringValue();
				Date tarjousdate = tilaus.getDokumentin_kentat().get("tarjouspvm").getDateValue();
				String tarjouspvm = "";
				if(tarjousdate != null){
					tarjouspvm = ", " + Formatointi.dateformat1(tarjousdate);
				}
				toimitusaikatiedot = toimitusaikatiedot + toimitusviikko + "/" + toimitusvuosi + tarjouspvm;
				Dokumentin_kentta toimitusaikatiedot_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
				toimitusaikatiedot_kentta.setStringValue(toimitusaikatiedot);
				tilaus.getDokumentin_kentat().put("toimitusaikatiedot", toimitusaikatiedot_kentta);

//				TietokantaKasittelyHelper.tayta_sisalto(tilaus, TIETOKANTALUOKKA.OVI, "(ovetbyTilausID)", TietokantaluokatPronet.PRONET);
				//LISÄTÄÄN LISTALLE VAIN OVET, JOILLA ON JO SARJAMERKINTÄ
				for(Tietokantaolio oviolio: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
					String oven_tilaussarjaid = oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue().trim();
					log("ovitiedot: " + oviolio.getFormID() + " - " + oviolio.getDokumentin_kentat().get("oviluokka").getStringValue() + " - " + oviolio.getDokumentin_kentat().get("ovirakenne").getStringValue() + " - " + oven_tilaussarjaid);
					if(!"".equals(oven_tilaussarjaid) &&!"Ei valittu".equals(oven_tilaussarjaid)){
						log("sarjoitettu: " + oviolio.getFormID());
						sarjoitetut_ovet.add(oviolio);
					}
				}
//				
//				for(Tietokantaolio oviolio: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
				for(Tietokantaolio oviolio: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
					oviolio.tayta_kaikki_tiedot();
					for(String avain: tiedot_tilausdokumentilta()){
						oviolio.getDokumentin_kentat().put(avain, tilaus.getDokumentin_kentat().get(avain));
					}
					
					//Lisätään tilaussarjakenttä
					Dokumentin_kentta tilaussarjakentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					oviolio.getDokumenttiin_kuulumattomat_kentat().put("tilaussarja", tilaussarjakentta);
					Tietokantaolio sarja = tilaussarjamap.get(oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue());
					if(sarja != null){
						tilaussarjakentta.setStringValue(sarja.getDokumentin_kentat().get("nimi").getStringValue());
					}
					
					Dokumentin_kentta tilaus_unid_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					tilaus_unid_kentta.setStringValue(tilaus.getUNID());
					oviolio.getDokumenttiin_kuulumattomat_kentat().put("tilausunid", tilaus_unid_kentta);
					Apufunktiot.oven_kentat_selkokielisiksi(oviolio, valinnat, ovien_varusteetByOviid);
//					Oviluonti.ovimallin_valinta((Ovi2) oviolio);
//					log("rakenne: " + oviolio.getDokumenttiin_kuulumattomat_kentat().get("ovirakenne").getStringValue());
					Oviluonti.tayta_ovitiedot((Ovi2) oviolio);
					
					//Analysoidaan pintakäsittely
					pintakasittelyn_analysointi(oviolio);
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return sarjoitetut_ovet;
	}
	
	public static List<Tietokantaolio> tayta_sarjoitetut_ovet_uusi(String tilaussarjaid, String sarjan_nimi){
		
		HashMap<String, Tietokantaolio> yksikkomap = new HashMap<String, Tietokantaolio>();
		List<Tietokantaolio> yksikot = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanalla("Varastoartikkelin yksikkö", TIETOKANTALUOKKA_ASETUS.ASETUS, TietokantaluokatVarastohallinta.VIEW_ASETUKSET_BY_AVAIN, TietokantaluokatVarastohallinta.VARASTOHALLINTA);
		for(Tietokantaolio asetus: yksikot){
			String asetusid = asetus.getFormID();
			yksikkomap.put(asetusid, asetus);
		}
		HashMap<String, Tietokantaolio> maalien_varastokoodit = new HashMap<String, Tietokantaolio>();
		List<Tietokantaolio> maalien_koodit = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.MAALIEN_KOODIT, TietokantaluokatVarastohallinta.VIEW_MAALIEN_KOODIT, TietokantaluokatVarastohallinta.VARASTOHALLINTA);
		for(Tietokantaolio maalien_koodi: maalien_koodit){
			String varikoodi = maalien_koodi.getDokumentin_kentat().get("varikoodi").getStringValue();
			maalien_varastokoodit.put(varikoodi, maalien_koodi);
		}
		
		List<Tietokantaolio> varastoartikkelit = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.VARASTOARTIKKELI, TietokantaluokatVarastohallinta.VIEW_VARASTOARTIKKELIT_BY_TUOTERYHMA, TietokantaluokatVarastohallinta.VARASTOHALLINTA);
		HashMap<String,Tietokantaolio> varastoartikkelimap = new HashMap<String,Tietokantaolio>();
		for(Tietokantaolio varastoartikkeli: varastoartikkelit){
			String tuotekoodi = varastoartikkeli.getDokumentin_kentat().get("tuotekoodi").getStringValue();
			varastoartikkelimap.put(tuotekoodi, varastoartikkeli);
		}

		
		HashMap<String,String> asiakasmap = TietokantaKasittelyCustom.asiakasmap();
		List<Tietokantaolio> ovikohtaiset_valoaukkoasetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET, "Levikekohtaisetvaloaukkoasetukset", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		HashMap<String, List<Tietokantaolio>> valoaukkoasetukset_by_oviid_kaynti_tai_levikeovi = TietokantaKasittelyHelper.muodosta_listasta_map_valituilla_kenttanimilla(ovikohtaiset_valoaukkoasetukset, Arrays.asList("oviid","kaynti_tai_levikeovi"));
//		List<Tietokantaolio> tilaussarjat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA, "TilaussarjatByTilaussarjaID", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
//		HashMap<String, Tietokantaolio> tilaussarjamap = TietokantaKasittelyHelper.muodosta_listasta_map(tilaussarjat);

//		System.out.println("tilaussarjaid: " + tilaussarjaid);
		List<Tietokantaolio> kaikki_ovet = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanalla(tilaussarjaid, TIETOKANTALUOKKA.OVI, "(ovetbyTilaussarjaID)", TietokantaluokatPronet.PRONET);
		HashMap<String, List<Tietokantaolio>> ovetByTilausid = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(kaikki_ovet, "tilausid");
//		System.out.println("kaikki_ovet: " + kaikki_ovet.size());
		
		
		List<String> tilausidt = new Vector<String>();
		tilausidt.addAll(ovetByTilausid.keySet());
		List<Tietokantaolio> tilaukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanoilla(tilausidt, TIETOKANTALUOKKA.TILAUS, "(tilauksetByTilausID)", TietokantaluokatPronet.PRONET);
		for(Tietokantaolio tilaus: tilaukset){
			TietokantaKasittelyCustom.tayta_asiakastiedot(tilaus, asiakasmap);
		}
		List<Tietokantaolio> sarjoitetut_ovet = new Vector<Tietokantaolio>();
		
	
		try{
			

			List<String> oviidt = new Vector<String>();
			HashMap<String, Valinta> valinnat = TietokantaKasittelyCustom.hae_otsikot_laaja();
			for(int j = 0; j < tilaukset.size(); ++j){
				Tietokantaolio tilaus = tilaukset.get(j);
				String tilausid = tilaus.getFormID();
				List<Tietokantaolio> tilauksenovet = ovetByTilausid.get(tilausid);
//				System.out.println("tilausid: " + tilausid);
//				System.out.println("tilauksenovet: " + tilauksenovet.size());
				if(tilauksenovet == null){
					tilauksenovet = new Vector<Tietokantaolio>();
				}
				tilaus.getSisalto().put(TIETOKANTALUOKKA.OVI, tilauksenovet);
//				TietokantaKasittelyHelper.tayta_sisalto_mapista(tilaus, TIETOKANTALUOKKA.OVI, ovetByTilausid, tilaus.getFormID());
				for(Tietokantaolio ovi: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
					
					//lisätään kentät joiden perusteella nähdään onko ovella custom-lasiaukkoja
					Dokumentin_kentta ko_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					ovi.getDokumenttiin_kuulumattomat_kentat().put("custom_valoaukko_kayntiovi", ko_kentta);
					if(valoaukkoasetukset_by_oviid_kaynti_tai_levikeovi.get(ovi.getFormID() + "kayntiovi") != null){
						ko_kentta.setStringValue("Kyllä");
					}
					
					Dokumentin_kentta l_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					ovi.getDokumenttiin_kuulumattomat_kentat().put("custom_valoaukko_levikeovi", l_kentta);
					if(valoaukkoasetukset_by_oviid_kaynti_tai_levikeovi.get(ovi.getFormID() + "levike") != null){
						l_kentta.setStringValue("Kyllä");
					}
					
					oviidt.add(ovi.getFormID());
				}
			}
			
			HashMap<String,List<Tietokantaolio>> saldovahennykset_by_oviid_kaikki = new HashMap<String,List<Tietokantaolio>>();
			List<Tietokantaolio> kaikki_saldovahennykset = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanoilla(oviidt,TIETOKANTALUOKKA.SALDOVAHENNYS, TietokantaluokatVarastohallinta.VIEW_SALDOVAHENNYKSET2, TietokantaluokatVarastohallinta.VARASTOHALLINTA);
			for(Tietokantaolio saldovahennys: kaikki_saldovahennykset){
				String oviid = saldovahennys.getDokumentin_kentat().get("oviid").getStringValue();
				List<Tietokantaolio> oven_saldovahennykset = saldovahennykset_by_oviid_kaikki.get(oviid);
				if(oven_saldovahennykset == null){
					oven_saldovahennykset = new ArrayList<Tietokantaolio>();
				}
				oven_saldovahennykset.add(saldovahennys);
				saldovahennykset_by_oviid_kaikki.put(oviid, oven_saldovahennykset);
			}
//			System.out.println("oviidt: " + oviidt);
//			System.out.println("saldovahennykset_by_oviid_kaikki: " + saldovahennykset_by_oviid_kaikki.size());
			
			List<Tietokantaolio> ovien_varusteet = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanoilla(oviidt, TIETOKANTALUOKKA.LISAVARUSTE, "(varusteetbyOviID)", TietokantaluokatPronet.PRONET);
			
			HashMap<String, List<Tietokantaolio>> ovien_varusteetByOviid = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(ovien_varusteet, "oviid");
			

			log("täytetään sarjoitetut ovet");
			for(Tietokantaolio tilaus: tilaukset){
				
				log("tilaustiedot: " + tilaus.getDokumentin_kentat().get("merkki").getStringValue());
				//TOIMITUSAIKATIEDOT
				String toimitusaikatiedot = "";
				String toimitusviikko = tilaus.getDokumentin_kentat().get("toimitusviikko").getStringValue();
				String toimitusvuosi = tilaus.getDokumentin_kentat().get("toimitusvuosi").getStringValue();
				Date tarjousdate = tilaus.getDokumentin_kentat().get("tarjouspvm").getDateValue();
				String tarjouspvm = "";
				if(tarjousdate != null){
					tarjouspvm = ", " + Formatointi.dateformat1(tarjousdate);
				}
				toimitusaikatiedot = toimitusaikatiedot + toimitusviikko + "/" + toimitusvuosi + tarjouspvm;
				Dokumentin_kentta toimitusaikatiedot_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
				toimitusaikatiedot_kentta.setStringValue(toimitusaikatiedot);
				tilaus.getDokumentin_kentat().put("toimitusaikatiedot", toimitusaikatiedot_kentta);

//				TietokantaKasittelyHelper.tayta_sisalto(tilaus, TIETOKANTALUOKKA.OVI, "(ovetbyTilausID)", TietokantaluokatPronet.PRONET);
				//LISÄTÄÄN LISTALLE VAIN OVET, JOILLA ON JO SARJAMERKINTÄ
				for(Tietokantaolio oviolio: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
					String oven_tilaussarjaid = oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue().trim();
					log("ovitiedot: " + oviolio.getFormID() + " - " + oviolio.getDokumentin_kentat().get("oviluokka").getStringValue() + " - " + oviolio.getDokumentin_kentat().get("ovirakenne").getStringValue() + " - " + oven_tilaussarjaid);
					if(!"".equals(oven_tilaussarjaid) &&!"Ei valittu".equals(oven_tilaussarjaid)){
						log("sarjoitettu: " + oviolio.getFormID());
						sarjoitetut_ovet.add(oviolio);
					}
				}
//				
//				for(Tietokantaolio oviolio: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
				for(Tietokantaolio ovi: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
					Ovi2 oviolio = (Ovi2) ovi;
					oviolio.tayta_kaikki_tiedot();
					for(String avain: tiedot_tilausdokumentilta()){
						oviolio.getDokumentin_kentat().put(avain, tilaus.getDokumentin_kentat().get(avain));
					}
					
					//Lisätään tilaussarjakenttä
					Dokumentin_kentta tilaussarjakentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					oviolio.getDokumenttiin_kuulumattomat_kentat().put("tilaussarja", tilaussarjakentta);
//					Tietokantaolio sarja = tilaussarjamap.get(oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue());
//					if(sarja != null){
						tilaussarjakentta.setStringValue(sarjan_nimi);
//					}
					
					Dokumentin_kentta tilaus_unid_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					tilaus_unid_kentta.setStringValue(tilaus.getUNID());
					oviolio.getDokumenttiin_kuulumattomat_kentat().put("tilausunid", tilaus_unid_kentta);
					Apufunktiot.oven_kentat_selkokielisiksi(varastoartikkelimap,oviolio, valinnat, ovien_varusteetByOviid);
//					Oviluonti.ovimallin_valinta((Ovi2) oviolio);
//					log("rakenne: " + oviolio.getDokumenttiin_kuulumattomat_kentat().get("ovirakenne").getStringValue());
					Oviluonti.tayta_ovitiedot((Ovi2) oviolio);
					

					//Täytetään varastotiedot
					Apufunktiot.tayta_oven_varastotiedot(oviolio, yksikkomap, varastoartikkelimap, valinnat, saldovahennykset_by_oviid_kaikki, maalien_varastokoodit);
					
					//Analysoidaan pintakäsittely
					pintakasittelyn_analysointi(oviolio);
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
//		System.out.println("sarjoitetut_ovet: " + sarjoitetut_ovet.size());
		
		
		
		return sarjoitetut_ovet;
	}
	
	public static List<Tietokantaolio> tayta_sarjoitetut_ovet(List<Tietokantaolio> tilaukset){
		
		List<Tietokantaolio> ovikohtaiset_valoaukkoasetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET, "Levikekohtaisetvaloaukkoasetukset", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		HashMap<String, List<Tietokantaolio>> valoaukkoasetukset_by_oviid_kaynti_tai_levikeovi = TietokantaKasittelyHelper.muodosta_listasta_map_valituilla_kenttanimilla(ovikohtaiset_valoaukkoasetukset, Arrays.asList("oviid","kaynti_tai_levikeovi"));
		List<Tietokantaolio> tilaussarjat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA, "TilaussarjatByTilaussarjaID", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		HashMap<String, Tietokantaolio> tilaussarjamap = TietokantaKasittelyHelper.muodosta_listasta_map(tilaussarjat);

		List<String> tilausidt = new Vector<String>();
		//haetaan kaikki ovet
		for(Tietokantaolio tilaus: tilaukset){
			tilausidt.add(tilaus.getFormID());
		}
		List<Tietokantaolio> sarjoitetut_ovet = new Vector<Tietokantaolio>();
		List<Tietokantaolio> kaikki_ovet = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanoilla(tilausidt, TIETOKANTALUOKKA.OVI, "(ovetbyTilausID)", TietokantaluokatPronet.PRONET);
		HashMap<String, List<Tietokantaolio>> ovetByTilausid = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(kaikki_ovet, "tilausid");
	
	
		try{
			

			List<String> oviidt = new Vector<String>();
			HashMap<String, Valinta> valinnat = TietokantaKasittelyCustom.hae_otsikot_laaja();
			for(int j = 0; j < tilaukset.size(); ++j){
				Tietokantaolio tilaus = tilaukset.get(j);
				TietokantaKasittelyHelper.tayta_sisalto_mapista(tilaus, TIETOKANTALUOKKA.OVI, ovetByTilausid, tilaus.getFormID());
				for(Tietokantaolio ovi: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
					
					//lisätään kentät joiden perusteella nähdään onko ovella custom-lasiaukkoja
					Dokumentin_kentta ko_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					ovi.getDokumenttiin_kuulumattomat_kentat().put("custom_valoaukko_kayntiovi", ko_kentta);
					if(valoaukkoasetukset_by_oviid_kaynti_tai_levikeovi.get(ovi.getFormID() + "kayntiovi") != null){
						ko_kentta.setStringValue("Kyllä");
					}
					
					Dokumentin_kentta l_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					ovi.getDokumenttiin_kuulumattomat_kentat().put("custom_valoaukko_levikeovi", l_kentta);
					if(valoaukkoasetukset_by_oviid_kaynti_tai_levikeovi.get(ovi.getFormID() + "levike") != null){
						l_kentta.setStringValue("Kyllä");
					}
					
					oviidt.add(ovi.getFormID());
				}
			}
			List<Tietokantaolio> ovien_varusteet = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanoilla(oviidt, TIETOKANTALUOKKA.LISAVARUSTE, "(varusteetbyOviID)", TietokantaluokatPronet.PRONET);
			
			HashMap<String, List<Tietokantaolio>> ovien_varusteetByOviid = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(ovien_varusteet, "oviid");
			

			log("täytetään sarjoitetut ovet");
			for(Tietokantaolio tilaus: tilaukset){
				
				log("tilaustiedot: " + tilaus.getDokumentin_kentat().get("merkki").getStringValue());
				//TOIMITUSAIKATIEDOT
				String toimitusaikatiedot = "";
				String toimitusviikko = tilaus.getDokumentin_kentat().get("toimitusviikko").getStringValue();
				String toimitusvuosi = tilaus.getDokumentin_kentat().get("toimitusvuosi").getStringValue();
				Date tarjousdate = tilaus.getDokumentin_kentat().get("tarjouspvm").getDateValue();
				String tarjouspvm = "";
				if(tarjousdate != null){
					tarjouspvm = ", " + Formatointi.dateformat1(tarjousdate);
				}
				toimitusaikatiedot = toimitusaikatiedot + toimitusviikko + "/" + toimitusvuosi + tarjouspvm;
				Dokumentin_kentta toimitusaikatiedot_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
				toimitusaikatiedot_kentta.setStringValue(toimitusaikatiedot);
				tilaus.getDokumentin_kentat().put("toimitusaikatiedot", toimitusaikatiedot_kentta);

//				TietokantaKasittelyHelper.tayta_sisalto(tilaus, TIETOKANTALUOKKA.OVI, "(ovetbyTilausID)", TietokantaluokatPronet.PRONET);
				//LISÄTÄÄN LISTALLE VAIN OVET, JOILLA ON JO SARJAMERKINTÄ
				for(Tietokantaolio oviolio: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
					String oven_tilaussarjaid = oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue().trim();
					log("ovitiedot: " + oviolio.getFormID() + " - " + oviolio.getDokumentin_kentat().get("oviluokka").getStringValue() + " - " + oviolio.getDokumentin_kentat().get("ovirakenne").getStringValue() + " - " + oven_tilaussarjaid);
					if(!"".equals(oven_tilaussarjaid) &&!"Ei valittu".equals(oven_tilaussarjaid)){
						log("sarjoitettu: " + oviolio.getFormID());
						sarjoitetut_ovet.add(oviolio);
					}
				}
//				
//				for(Tietokantaolio oviolio: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
				for(Tietokantaolio oviolio: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
					oviolio.tayta_kaikki_tiedot();
					for(String avain: tiedot_tilausdokumentilta()){
						oviolio.getDokumentin_kentat().put(avain, tilaus.getDokumentin_kentat().get(avain));
					}
					
					//Lisätään tilaussarjakenttä
					Dokumentin_kentta tilaussarjakentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					oviolio.getDokumenttiin_kuulumattomat_kentat().put("tilaussarja", tilaussarjakentta);
					Tietokantaolio sarja = tilaussarjamap.get(oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue());
					if(sarja != null){
						tilaussarjakentta.setStringValue(sarja.getDokumentin_kentat().get("nimi").getStringValue());
					}
					
					Dokumentin_kentta tilaus_unid_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					tilaus_unid_kentta.setStringValue(tilaus.getUNID());
					oviolio.getDokumenttiin_kuulumattomat_kentat().put("tilausunid", tilaus_unid_kentta);
					Apufunktiot.oven_kentat_selkokielisiksi(oviolio, valinnat, ovien_varusteetByOviid);
//					Oviluonti.ovimallin_valinta((Ovi2) oviolio);
//					log("rakenne: " + oviolio.getDokumenttiin_kuulumattomat_kentat().get("ovirakenne").getStringValue());
					Oviluonti.tayta_ovitiedot((Ovi2) oviolio);
					
					//Analysoidaan pintakäsittely
					pintakasittelyn_analysointi(oviolio);
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return sarjoitetut_ovet;
	}


	
	public static String stripNonDigits(CharSequence input){
	    final StringBuilder sb = new StringBuilder(input.length());
	    for(int i = 0; i < input.length(); i++){
	        char c = input.charAt(i);
	        if(c > 47 && c < 58){
	            sb.append(c);
	        }
	    }
	    return sb.toString();
	}
	
    public static class Comparators { 

        public static Comparator<Tietokantaolio> OVILAJITTELU_SARJOITUS= new Comparator<Tietokantaolio>() {
            public int compare(Tietokantaolio o1, Tietokantaolio o2) {
            	int tulos = 0;
            	String toimitusvuosi1 = o1.getDokumentin_kentat().get("toimitusvuosi").getStringValue();
            	String toimitusvuosi2 = o2.getDokumentin_kentat().get("toimitusvuosi").getStringValue();
            	tulos = toimitusvuosi1.compareTo(toimitusvuosi2);
            	if(tulos == 0){
                	String toimitusviikko1 = o1.getDokumentin_kentat().get("toimitusviikko").getStringValue();
                	String toimitusviikko2 = o2.getDokumentin_kentat().get("toimitusviikko").getStringValue();
                	tulos = toimitusviikko1.compareTo(toimitusviikko2);
                	if(tulos == 0){
                    	String vari1 = o1.getDokumentin_kentat().get("vari").getStringValue();
                    	String vari2 = o2.getDokumentin_kentat().get("vari").getStringValue();
                    	tulos = vari1.compareTo(vari2);
                	}
            	}
                return tulos;
            }
        }; 

        public static Comparator<Tietokantaolio> OVILAJITTELU_TILAUSNUMEROLLA2= new Comparator<Tietokantaolio>() {
            public int compare(Tietokantaolio o1, Tietokantaolio o2) {
            	int tulos = 0;
            	String t1 = o1.getDokumentin_kentat().get("tilausnumero").getStringValue();
            	String t2 = o2.getDokumentin_kentat().get("tilausnumero").getStringValue();
            	tulos = t1.compareTo(t2);
            	if(tulos == 0){
                	int n1 = (int) o1.getDokumentin_kentat().get("nro").getDoubleValue();
                	int n2 = (int) o2.getDokumentin_kentat().get("nro").getDoubleValue();
                	if(n1 - n2 > 0){
                		tulos = 1;
                	}
                	if(n1 - n2 < 0){
                		tulos = -1;
                	}
            	}
                return tulos;
            }
        };

        public static Comparator<Tietokantaolio> ASETUSLAJITTELU_TALOMALLIN_PERUSTEELLA= new Comparator<Tietokantaolio>() {
            public int compare(Tietokantaolio o1, Tietokantaolio o2) {
            	int tulos = 0;
            	String t1 = o1.getDokumentin_kentat().get("talomalli").getStringValue();
            	String t2 = o2.getDokumentin_kentat().get("talomalli").getStringValue();
            	tulos = t1.compareTo(t2);
                return tulos;
            }
        };

        public static Comparator<Tietokantaolio> ASETUSLAJITTELU_OVIRAKENTEEN_PERUSTEELLA= new Comparator<Tietokantaolio>() {
            public int compare(Tietokantaolio o1, Tietokantaolio o2) {
            	int tulos = 0;
            	String t1 = o1.getDokumenttiin_kuulumattomat_kentat().get("ovirakenne").getStringValue();
            	String t2 = o2.getDokumenttiin_kuulumattomat_kentat().get("ovirakenne").getStringValue();
            	tulos = t1.compareTo(t2);
                return tulos;
            }
        };
        public static Comparator<Tietokantaolio> ASETUSLAJITTELU_OVIRAKENTEEN_PERUSTEELLA2= new Comparator<Tietokantaolio>() {
            public int compare(Tietokantaolio o1, Tietokantaolio o2) {
            	int tulos = 0;
            	String t1 = o1.getDokumenttiin_kuulumattomat_kentat().get("ovirakenne").getStringValue();
            	String t2 = o2.getDokumenttiin_kuulumattomat_kentat().get("ovirakenne").getStringValue();
            	tulos = t1.compareTo(t2);
            	if(tulos == 0){
                	t1 = o1.getDokumenttiin_kuulumattomat_kentat().get("lasirakenne").getStringValue();
                	t2 = o2.getDokumenttiin_kuulumattomat_kentat().get("lasirakenne").getStringValue();
                	tulos = t1.compareTo(t2);
            	}
                return tulos;
            }
        };

        public static Comparator<Tietokantaolio> ASETUSLAJITTELU_OVIMALLIN_PERUSTEELLA= new Comparator<Tietokantaolio>() {
            public int compare(Tietokantaolio o1, Tietokantaolio o2) {
            	int tulos = 0;
            	String t1 = o1.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue();
            	String t2 = o2.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue();
            	tulos = t1.compareTo(t2);
                return tulos;
            }
        };

        public static Comparator<Tietokantaolio> ASETUSLAJITTELU_RAKENNENUMERON_PERUSTEELLA= new Comparator<Tietokantaolio>() {
            public int compare(Tietokantaolio o1, Tietokantaolio o2) {
//            	int tulos = 0;
            	String t1 = o1.getDokumentin_kentat().get("lasielementin_rak_nro").getStringValue();
            	String t2 = o2.getDokumentin_kentat().get("lasielementin_rak_nro").getStringValue();
            	try{
            		Integer d1 = Integer.parseInt(t1);
            		Integer d2 = Integer.parseInt(t2);
            		if(d1 != null){
            			if(d1 < 10){
            				t1 = "00" + d1;
            			}
            			if(d1 >= 10 && d1 < 100){
            				t1 = "0" + d1;
            			}
            		}
            		if(d2 != null){
            			if(d2 < 10){
            				t2 = "00" + d2;
            			}
            			if(d2 >= 10 && d2 < 100){
            				t2 = "0" + d2;
            			}
            		}
            	}
            	catch(Exception e){
//            		tulos = 0;
            	}
        		return t1.compareTo(t2);
            }
        };

        public static Comparator<Tietokantaolio> TILAUSSARJAT_BY_KARMITILAUSLUONTIAIKA= new Comparator<Tietokantaolio>() {
            public int compare(Tietokantaolio o1, Tietokantaolio o2) {
            	int tulos = 0;
            	Date t1 = o1.getDokumenttiin_kuulumattomat_kentat().get("karmitilaus_luotu").getDateValue();
            	Date t2 = o2.getDokumenttiin_kuulumattomat_kentat().get("karmitilaus_luotu").getDateValue();
            	tulos = t2.compareTo(t1);
            	if(tulos == 0){
                	String n1 = o1.getDokumentin_kentat().get("nimi").getStringValue().toLowerCase();
                	String n2 = o2.getDokumentin_kentat().get("nimi").getStringValue().toLowerCase();
                	tulos = n1.compareTo(n2);
            	}
                return tulos;
            }
        };

        public static Comparator<Tietokantaolio> VARASTOARTIKKELILAJITTELU_NIMEN_PERUSTEELLA= new Comparator<Tietokantaolio>() {
            public int compare(Tietokantaolio o1, Tietokantaolio o2) {
            	int tulos = 0;
            	String t1 = o1.getDokumentin_kentat().get("tuotenimi").getStringValue().toLowerCase();
            	String t2 = o2.getDokumentin_kentat().get("tuotenimi").getStringValue().toLowerCase();
            	tulos = t1.compareTo(t2);
                return tulos;
            }
        };

        public static Comparator<Tietokantaolio> KEHAVAIHTOEHTOLAJITTELU_NIMEN_PERUSTEELLA= new Comparator<Tietokantaolio>() {
            public int compare(Tietokantaolio o1, Tietokantaolio o2) {
            	int tulos = 0;
            	String t1 = o1.getDokumentin_kentat().get("nimi").getStringValue().toLowerCase();
            	String t2 = o2.getDokumentin_kentat().get("nimi").getStringValue().toLowerCase();
            	tulos = t1.compareTo(t2);
                return tulos;
            }
        };

        public static Comparator<Tietokantaolio> KARMITILAUSLAJITTELU_LUONTIAJAN_PERUSTEELLA= new Comparator<Tietokantaolio>() {
            public int compare(Tietokantaolio o1, Tietokantaolio o2) {
            	return o2.getCreated().compareTo(o1.getCreated());
            }
        };

        public static Comparator<Tietokantaolio> TILAUSSARJALAJITTELU_NIMEN_PERUSTEELLA= new Comparator<Tietokantaolio>() {
            public int compare(Tietokantaolio o1, Tietokantaolio o2) {
            	int tulos = 0;
            	String t1 = o1.getDokumentin_kentat().get("nimi").getStringValue().toLowerCase();
            	String t2 = o2.getDokumentin_kentat().get("nimi").getStringValue().toLowerCase();
            	tulos = t1.compareTo(t2);
                return tulos;
            }
        };
        
        public static Comparator<Tietokantaolio>OVILAJITTELU_PINTALEVYN_VAHVUUDEN_PERUSTEELLA= new Comparator<Tietokantaolio>() {
            public int compare(Tietokantaolio o1, Tietokantaolio o2) {
            	int tulos = 0;
            	Double t1 = o1.getDokumentin_kentat().get("pintalevyn_vahvuus").getDoubleValue();
            	Double t2 = o2.getDokumentin_kentat().get("pintalevyn_vahvuus").getDoubleValue();
            	tulos = t2.compareTo(t1);
//            	if(tulos == 0){
//                	t1 = o1.getDokumentin_kentat().get("ovilehden_leveys_levikeovi").getDoubleValue() - o2.getDokumentin_kentat().get("runkopuun_leveys_pystypuu").getDoubleValue();
//                	t2 = o1.getDokumentin_kentat().get("ovilehden_leveys_levikeovi").getDoubleValue() - o2.getDokumentin_kentat().get("runkopuun_leveys_pystypuu").getDoubleValue();
//                	tulos = t2.compareTo(t1);
//            	}
                return tulos;
            }
        };

    }

	public static Paragraph txt(String teksti, Font font) {
    
    		return new com.lowagie.text.Paragraph(teksti,font);
    	}
    
	public static Calendar KenttatoCalendar(Document doc, String kentta) {
		Calendar retcal = null; 
		try {
		    if (doc.hasItem(kentta)) {
			    if (doc.getFirstItem(kentta).getDateTimeValue()!=null) {
				    retcal = Calendar.getInstance();
				    retcal.setTime(doc.getFirstItem(kentta).getDateTimeValue().toJavaDate());
				    retcal.set(Calendar.HOUR_OF_DAY, 0);
				    retcal.set(Calendar.MINUTE, 0);
				    retcal.set(Calendar.SECOND, 0);
				    retcal.set(Calendar.MILLISECOND, 0);
			    }
		    }
		} catch (NotesException e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
		}
		return retcal;
	}
	public static Calendar KenttatoCalendar2(Document doc, String kentta) {
		Calendar retcal = null; 
		try {
		    if (doc.hasItem(kentta)) {
			    if (doc.getFirstItem(kentta).getDateTimeValue()!=null) {
				    retcal = Calendar.getInstance();
				    retcal.setTime(doc.getFirstItem(kentta).getDateTimeValue().toJavaDate());
//				    retcal.set(Calendar.HOUR_OF_DAY, 0);
//				    retcal.set(Calendar.MINUTE, 0);
//				    retcal.set(Calendar.SECOND, 0);
//				    retcal.set(Calendar.MILLISECOND, 0);
			    }
		    }
		} catch (NotesException e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
		}
		return retcal;
	}
	

	public static List<String> valintalista_pvmlistasta(Collection<Tietokantaolio> lista){
		List<String> valintalista = new Vector<String>();
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");
		for(Tietokantaolio asetus: lista){
			Date arvo = asetus.getCreated();
			String pvm = "data puuttuu";
			if(arvo != null){
				pvm = sdf.format(arvo);
			}

			valintalista.add(pvm + "|" + asetus.getFormID());
		}
		return valintalista;
	}
	
	public static void log(String msg){
//		System.out.println(Apufunktiot.class.getName() + ": " + msg);
	}
}
