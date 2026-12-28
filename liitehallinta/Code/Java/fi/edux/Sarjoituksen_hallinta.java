package fi.edux;

import java.io.Serializable;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Collections;
import java.util.Map;
import java.util.Vector;

import javax.faces.context.FacesContext;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.NotesException;
import lotus.domino.View;

import com.ibm.xsp.designer.context.XSPContext;

import testipackage.Ovi2;
import testipackage.ENUMS.OVILUOKKA;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.TietokantaluokatPronet;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.TietokantaluokatVarastohallinta;
import fi.customer.notesorm.Tietokantaoliovalinta;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Interface_ENUMS;
import fi.sentatel.notesorm.Kayttoliittymamalli;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;
import fi.sentatel.notesorm.TietokantaKasittely.TIETOKANTALUOKKA_ASETUS;

public class Sarjoituksen_hallinta extends Kayttoliittymamalli implements Serializable{
	private static final long serialVersionUID = 1L;
	
	/////////////////////////////
	//MUUTTUJIEN MÄÄRITTELY ALKAA
	/////////////////////////////
	
	List<Tietokantaolio> naytettavat_ovet;
	
	@SuppressWarnings("unchecked")
	public List<Tietokantaolio> getNaytettavat_ovet() {
		Map<String, String> viewScope = FacesContext.getCurrentInstance().getViewRoot().getViewMap();
		if(naytettavat_ovet == null){
			String valittu_sarjoitusnimi = (String) viewScope.get("valittu_sarjoitusnimi");
			if(valittu_sarjoitusnimi == null){
				valittu_sarjoitusnimi = "Kaikki";
			}
//			System.out.println("valittu_sarjoitusnimi: " + valittu_sarjoitusnimi);
			String valittu_ovimalli = (String) viewScope.get("valittu_ovimalli");
			if(valittu_ovimalli == null){
				valittu_ovimalli = "Kaikki";
			}
			String valittu_tilausnumero = (String) viewScope.get("valittu_tilausnumero");
			if(valittu_tilausnumero == null){
				valittu_tilausnumero = "Kaikki";
			}
			String valittu_merkki = (String) viewScope.get("valittu_merkki");
			if(valittu_merkki == null){
				valittu_merkki = "Kaikki";
			}
			String valittu_vuosi = (String) viewScope.get("valittu_vuosi");
			if(valittu_vuosi == null){
				valittu_vuosi = "Kaikki";
			}
			String valittu_viikko = (String) viewScope.get("valittu_viikko");
			if(valittu_viikko == null){
				valittu_viikko = "Kaikki";
			}
			String valittu_oviluokka = (String) viewScope.get("valittu_oviluokka");
			if(valittu_oviluokka == null){
				valittu_oviluokka = "Kaikki";
			}
			String valittu_rakenne = (String) viewScope.get("valittu_rakenne");
			if(valittu_rakenne == null){
				valittu_rakenne = "Kaikki";
			}
			String valittu_tilaussarjaid = (String) viewScope.get("valittu_tilaussarjaid");
			if(valittu_tilaussarjaid == null){
				valittu_tilaussarjaid = "Ei valittu";
			}
			String valittu_ulkovari = (String) viewScope.get("valittu_ulkovari");
			if(valittu_ulkovari == null){
				valittu_ulkovari = "Kaikki";
			}
			naytettavat_ovet = this.ovihaku(
					valittu_tilausnumero, 
					valittu_merkki, 
					valittu_vuosi, 
					valittu_viikko, 
					valittu_oviluokka, 
					valittu_rakenne, 
					valittu_tilaussarjaid, 
					valittu_ulkovari,
					valittu_ovimalli,
					valittu_sarjoitusnimi
			);
		}
		return naytettavat_ovet;
	}

	public void setNaytettavat_ovet(List<Tietokantaolio> naytettavat_ovet) {
		this.naytettavat_ovet = naytettavat_ovet;
	}
	
	///////////////////////////////
	//MUUTTUJIEN MÄÄRITTELY PÄÄTTYY
	///////////////////////////////

	//////////////////////////////
	//FUNKTIOIDEN MÄÄRITTELY ALKAA
	//////////////////////////////
	

	public void tallenna_sarjoitettavat_ovet(){
		for(Tietokantaolio ovi: this.getSisalto().get(TIETOKANTALUOKKA.OVI)){
			ovi.tallenna_kaikki_tiedot();
		}
	}
	
	public void tallenna_tilaussarjat(){
		for(Tietokantaolio tilaussarja: this.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA)){
			tilaussarja.tallenna_kaikki_tiedot();
		}
	}
	
	public void kuittaa_tavaratilaus_sarjalle(String tilaussarjaid){
		TietokantaKasittelyCustom.kuittaa_tavaratilaus_sarjalle(tilaussarjaid);
	}
	
	public void uusi_tilaussarja(){
		Tietokantaolio tilaussarja = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.TILAUSSARJA);
		tilaussarja.getDokumentin_kentat().get("nimi").setStringValue("Nimi puuttuu");
		tilaussarja.tallenna_kaikki_tiedot();
		this.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA).add(tilaussarja);
	}
	
	public List<Tietokantaolio> ovihaku(String valittu_tilausnumero, String valittu_merkki, String valittu_vuosi, String valittu_viikko, String valittu_oviluokka, String valittu_rakenne, String valittu_tilaussarjaid, String valittu_ulkovari, String valittu_ovimalli, String valittu_sarjoitusnimi){
		List<Tietokantaolio> haetut_ovet = new Vector<Tietokantaolio>();
		List<String> oikeanimiset_sarjat = this.hae_sarjat_sarjanimityypilla(valittu_sarjoitusnimi);
//		System.out.println("oikeanimiset_sarjat: " + oikeanimiset_sarjat.size());
//		System.out.println(oikeanimiset_sarjat);
		int printlimit = 20;
		for(Tietokantaolio ovi: this.getSisalto().get(TIETOKANTALUOKKA.OVI)){
			boolean voi_lisata = true;
			boolean tilaussarjan_nimityyppi_loytyi = false;
			log(
				"haetaan " +
				ovi.getDokumentin_kentat().get("oviluokka").getStringValue() + ", " +
				ovi.getDokumentin_kentat().get("merkki").getStringValue() + ", " +
				ovi.getDokumentin_kentat().get("tilaussarjaid").getStringValue()
			);
			
			String oviluokka = ovi.getDokumentin_kentat().get("oviluokka").getStringValue();
			if(!"Viennin ovet".equals(oviluokka)){
				oviluokka = "Kotimaan ovet";
			}
			if(!"Kaikki".equals(valittu_sarjoitusnimi)){
				String tilaussarjaid = ovi.getDokumentin_kentat().get("tilaussarjaid").getStringValue();
//				if(printlimit > 0){
//					System.out.println("tilaussarjaid: " + tilaussarjaid);
//					System.out.println("oikeanimiset_sarjat.contains(tilaussarjaid): " + oikeanimiset_sarjat.contains(tilaussarjaid));
//				}
				if(!oikeanimiset_sarjat.contains(tilaussarjaid)){
					voi_lisata = false;
				}
				else{
					tilaussarjan_nimityyppi_loytyi = true;
				}
				printlimit -= 1;
			}
			if(!"Kaikki".equals(valittu_ovimalli) && !ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue().equals(valittu_ovimalli)){
				voi_lisata = false;
			}
			if(!"Kaikki".equals(valittu_tilausnumero) && !ovi.getDokumentin_kentat().get("tilausnumero").getStringValue().equals(valittu_tilausnumero)){
				voi_lisata = false;
			}
			if(!"Kaikki".equals(valittu_merkki) && !ovi.getDokumentin_kentat().get("merkki").getStringValue().equals(valittu_merkki)){
				voi_lisata = false;
			}
			if(!"Kaikki".equals(valittu_vuosi) && !ovi.getDokumentin_kentat().get("toimitusvuosi").getStringValue().equals(valittu_vuosi)){
				voi_lisata = false;
			}
			if(!"Kaikki".equals(valittu_viikko) && !ovi.getDokumentin_kentat().get("toimitusviikko").getStringValue().equals(valittu_viikko)){
				voi_lisata = false;
			}
			if(!"Kaikki".equals(valittu_oviluokka) && !oviluokka.equals(valittu_oviluokka)){
				voi_lisata = false;
			}
			if(!"Kaikki".equals(valittu_rakenne) && !ovi.getDokumenttiin_kuulumattomat_kentat().get("ovirakenne").getStringValue().equals(valittu_rakenne)){
				voi_lisata = false;
			}
			log("oven tilaussarjaid: " + ovi.getDokumentin_kentat().get("merkki").getStringValue() + " - " + ovi.getDokumentin_kentat().get("tilaussarjaid").getStringValue());
			if(!"".equals(ovi.getDokumentin_kentat().get("tilaussarjaid").getStringValue())){
				if(!tilaussarjan_nimityyppi_loytyi && !"Kaikki".equals(valittu_tilaussarjaid) && !ovi.getDokumentin_kentat().get("tilaussarjaid").getStringValue().equals(valittu_tilaussarjaid)){
					voi_lisata = false;
				}
			}
			if("".equals(ovi.getDokumentin_kentat().get("tilaussarjaid").getStringValue())){
				if(!"Ei valittu".equals(valittu_tilaussarjaid)){
					voi_lisata = false;
				}
			}
			if(!"Kaikki".equals(valittu_ulkovari) && !ovi.getDokumentin_kentat().get("vari").getStringValue().equals(valittu_ulkovari)){
				voi_lisata = false;
			}
			// Varustetilauksia ei sarjoiteta (ovi tulee valmiina, vain varusteet lahetetaan)
			if(Automaattisarjoitus.onko_varustetilaus((Ovi2) ovi)){
				voi_lisata = false;
			}
			if(voi_lisata){
				haetut_ovet.add(ovi);
			}
			Collections.sort(haetut_ovet, Apufunktiot.Comparators.OVILAJITTELU_SARJOITUS);
		}
		
		return haetut_ovet;
	}
	

	
	public void tayta_ovien_valintalistat(){
		Vector<String> viikkolista = new Vector<String>();
		Vector<String> vuosilista = new Vector<String>();
		Vector<String> tilausnumerot = new Vector<String>();
		Vector<String> merkit = new Vector<String>();
		Vector<String> ovimallit = new Vector<String>();
		for(Tietokantaolio ovi: this.getSisalto().get(TIETOKANTALUOKKA.OVI)){
			String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
			String merkki = ovi.getDokumentin_kentat().get("merkki").getStringValue();
			String ovimalli = ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue();
			if(!"".equals(ovimalli.trim())){
				if(!ovimallit.contains(ovimalli + "|" + ovimalli)){
					ovimallit.add(ovimalli + "|" + ovimalli);
				}
			}
			if(!"".equals(tilausnumero.trim())){
				if(!tilausnumerot.contains(tilausnumero + "|" + tilausnumero)){
					tilausnumerot.add(tilausnumero + "|" + tilausnumero);
				}
			}
			if(!"".equals(merkki.trim())){
				if(!merkit.contains(merkki + "|" + merkki)){
					merkit.add(merkki + "|" + merkki);
				}
			}
		}
		for(int i = 1; i <= 53; ++i){
			viikkolista.add(Integer.toString(i));
		}
		int year = Calendar.getInstance().get(Calendar.YEAR);
		year --;
		for(int i = 0; i < 3; ++i){
			vuosilista.add(Integer.toString(year));
			++year;
		}
		Collections.sort(ovimallit);
		this.getValintalistat().put("ovimallilista", ovimallit);
		this.getValintalistat().put("tilausnumerolista", tilausnumerot);
		Collections.sort(merkit);
		this.getValintalistat().put("merkkilista", merkit);
		this.getValintalistat().put("viikkolista", viikkolista);
		this.getValintalistat().put("vuosilista", vuosilista);
	}
	
	//KUN OVI VALITAAN, ULKO-OVET, SISÄOVET JA HDF-PARVEKEOVET TULKITAAN SAMAKSI LUOKAKSI
	public static boolean ovien_luokkien_samuusvertailu_sarjoituksessa(Ovi2 ovi1, Ovi2 ovi2){
		List<OVILUOKKA> samat_luokat = Arrays.asList(OVILUOKKA.ULKO_OVI, OVILUOKKA.SISAOVI);
		Interface_ENUMS luokka1 = ovi1.getOviluokka();
		if(ovi1.getDokumentin_kentat().get("ovityyppi").getStringValue().toLowerCase().contains("hdf")){
			luokka1 = OVILUOKKA.ULKO_OVI;
		}
		Interface_ENUMS luokka2 = ovi2.getOviluokka();
		if(ovi2.getDokumentin_kentat().get("ovityyppi").getStringValue().toLowerCase().contains("hdf")){
			luokka2 = OVILUOKKA.ULKO_OVI;
		}
		if(samat_luokat.contains(luokka1) && samat_luokat.contains(luokka2)){
			return true;
		}
		return false;
	}
	
	public void tyhjenna_ovivalinta(){
			for(Tietokantaolio ovi: this.getSisalto().get(TIETOKANTALUOKKA.OVI)){
				ovi.getDokumentin_kentat().get("valittu").setStringValue(null);
			}
	}
	
	//mikäli oven tilauksella on muita saman luokan ovia, ne pitää valita myös
	//samalla palautetaan käyttöliittymän viewscope-muuttujalle 
	//tieto montako ovea on valittu yhteensä
	public double valitse_ovi(Tietokantaolio valittu_ovi){

		double valitut_lkm = 0;
		if(naytettavat_ovet != null){
			String valinta = valittu_ovi.getDokumentin_kentat().get("valittu").getStringValue();
			if("Kyllä".equals(valinta)){
				String tilausnumero = valittu_ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
				for(Tietokantaolio ovi: naytettavat_ovet){
					if(!ovi.getDokumentin_kentat().get("tilausnumero").getStringValue().equals(tilausnumero)){
						continue;
					}
					if(!ovien_luokkien_samuusvertailu_sarjoituksessa((Ovi2) valittu_ovi, (Ovi2) ovi)){
						continue;
					}
					ovi.getDokumentin_kentat().get("valittu").setStringValue(valinta);
				}
			}
			for(Tietokantaolio ovi: naytettavat_ovet){
				if("Kyllä".equals(ovi.getDokumentin_kentat().get("valittu").getStringValue())){
					valitut_lkm = valitut_lkm + ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
				}
			}
		}
		return valitut_lkm;
	}
	
	public void nimea_sarja_uudelleen(String tilaussarjaid, String sarjan_nimi){
		if("Ei valittu".equals(tilaussarjaid)){
			return;
		}
		if("null".equals(tilaussarjaid)){
			return;
		}
		if(tilaussarjaid == null){
			return;
		}
		if("".equals(tilaussarjaid.trim())){
			return;
		}
		TietokantaKasittelyCustom.nimea_sarja_uudelleen(tilaussarjaid, sarjan_nimi);
		this.paivita_tilaussarjalista();
	}
	
	public String luo_uusi_sarja_nimella(String ovityyppi){

		String nimi = this.hae_sarjan_nimi(ovityyppi);
		if("".equals(nimi) || nimi == null){
			nimi ="Nimi puuttuu";
		}
//		System.out.println("sarjan_nimi: " + nimi);
		Tietokantaolio tilaussarja = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.TILAUSSARJA);
		
//		Calendar tanaan = Calendar.getInstance();
//		String nimi = tanaan.get(Calendar.WEEK_OF_YEAR) + "/" + tanaan.get(Calendar.YEAR);
		HashMap<String, List<Tietokantaolio>> tilaussarjatbynimi =  TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(this.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA), "nimi");
		tilaussarja.getDokumentin_kentat().get("nimi").setStringValue(nimi);
		List<Tietokantaolio> tilaussarjat = tilaussarjatbynimi.get(nimi);
		if(tilaussarjat == null){
			tilaussarjat = new Vector<Tietokantaolio>();
		}
		tilaussarjat.add(tilaussarja);
//		tilaussarja.getDokumentin_kentat().get("jarjestysnumero").setDoubleValue(tilaussarjat.size());
		tilaussarja.tallenna_kaikki_tiedot();
		
		
		this.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA).add(tilaussarja);
		
		double maara = this.sarjoita_valitut_ovet(tilaussarja.getFormID(),false);
		return nimi;
	}
	

	
	public void siirra_tilaukset_tuotantoon(List<Ovi2> valitut_ovet){
		try{
//		s
//			List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
//			ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
////			Vector<Ovi2> valitut_paneeliovet = new Vector<Ovi2>();
//			Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
//			for(int i = 0; i < ovilista.size(); ++i){
//				Ovi2 ovi = (Ovi2) ovilista.get(i);
//				if(ovi.getDokumentin_kentat().get("valittu").getStringValue().equals("Kyllä")){
//					valitut_ovet.add(ovi);
//				}
//			}
			if(valitut_ovet.size() > 0){
				Liite_kansilehti_PDF.siirra_tilaukset_tuotantoon(valitut_ovet);
			}
	    }catch (Exception e) {
		    // TODO Auto-generated catch block
		    e.printStackTrace();
		}
	}

	//sarjoita valitut ovet
	public double sarjoita_valitut_ovet(String tilaussarjaid){
		return this.sarjoita_valitut_ovet(tilaussarjaid, true);
	}

	//sarjoita valitut ovet
	public double sarjoita_valitut_ovet(String tilaussarjaid, boolean sarjan_vaihto){

		List<Ovi2> valitut_ovet = new Vector<Ovi2>();
		double valitut_lkm = 0;
		if(naytettavat_ovet != null){
			List<Tietokantaolio> kaikki_ovet = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
			HashMap<String, Tietokantaolio> kaikkiOvetMap = TietokantaKasittelyHelper.muodosta_listasta_map(kaikki_ovet);
	//		for(Tietokantaolio ovi: kaikki_ovet){
			for(Tietokantaolio ovi: naytettavat_ovet){
				if(ovi.getDokumentin_kentat().get("valittu").getStringValue().equals("Kyllä")){
					ovi.getDokumentin_kentat().get("tilaussarjaid").setStringValue(tilaussarjaid);
					ovi.tallenna_kaikki_tiedot();
					ovi.getDokumentin_kentat().get("valittu").setStringValue("");
					valitut_lkm = valitut_lkm + ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
					valitut_ovet.add((Ovi2) ovi);
					
					//päivitetään sarjoitustieto välimuistissa olevalle ovelle
					if(kaikkiOvetMap.get(ovi.getFormID()) != null){
						kaikkiOvetMap.get(ovi.getFormID()).getDokumentin_kentat().get("tilaussarjaid").setStringValue(tilaussarjaid);
					}
				}
			}
			

//			if(!Liite_lasitilaus_EXCEL.lasirakenneuudistus()){
				MYSQL_siirtotiedosto.laheta_tiedot(valitut_ovet);
				
				//Siirrä tilaukset tuotantoon
				this.siirra_tilaukset_tuotantoon(valitut_ovet);

				//sarja nakyviin Tyolaput_viikko-sivulle heti (viikko nimesta)
				if(valitut_ovet.size() > 0){
					Automaattisarjoitus.lukitse_viikko_nimesta(this.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA), tilaussarjaid);
				}
//			}
			
		}
//		String valittu_tilaussarjaid = XSPContext.getXSPContext(FacesContext.getCurrentInstance()).getUrlParameter("tilaussarjaid");
//		if(sarjan_vaihto){
//			TietokantaKasittelyCustom.vaihda_tilaussarjaid(valitut_ovet, tilaussarjaid);
//		}
		return valitut_lkm;
	}
	
	private List<String> hae_sarjat_sarjanimityypilla(String sarjanimityyppi){
		List<String> sarjaidt = new Vector<String>();
		for(String sarjanimi: this.getValintalistat().get("tilaussarjalista_numeroilla")){
			if(sarjanimi.toLowerCase().contains(sarjanimityyppi.toLowerCase()) || "Kaikki".equals(sarjanimityyppi)){
				String nimi = sarjanimi.substring(0,sarjanimi.indexOf("|"));
				String sarjaid = sarjanimi.substring(sarjanimi.indexOf("|")+1,sarjanimi.length());
				sarjaidt.add(sarjaid);
			}
		}
		return sarjaidt;
//		if("Levyovet".equals(sarjanimi)){
//			
//		}
//		if("Levyovet Cimec".equals(sarjanimi)){
//			
//		}
//		if("POA-ovet".equals(sarjanimi)){
//			
//		}
//		if("Paneeliovet".equals(sarjanimi)){
//			
//		}
	}
	
	public void paivita_tilaussarjalista(){
		List<String> tilaussarjalista_numeroilla = TietokantaKasittelyCustom.hae_tilaussarjalista_numeroilla(this.getSisalto().get(TIETOKANTALUOKKA.OVI),this.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA));
		this.getValintalistat().put("tilaussarjalista_numeroilla", tilaussarjalista_numeroilla);
		this.getValintalistat().put("tilaussarjalista_numeroilla_kaikki", tilaussarjalista_numeroilla);
//		this.getValintalistat().put("tilaussarjalista_numeroilla_kaikki", TietokantaKasittelyCustom.hae_tilaussarjalista_numeroilla_pitka(this.getSisalto().get(TIETOKANTALUOKKA.OVI)));
		Collections.sort(this.getValintalistat().get("tilaussarjalista_numeroilla"));
		Collections.sort(this.getValintalistat().get("tilaussarjalista_numeroilla_kaikki"));
	}
	
	public String hae_naytettavien_ovien_maara(){
		double naytettavien_ovien_maara = 0;
		for(Tietokantaolio ovi: this.getNaytettavat_ovet()){
			naytettavien_ovien_maara = naytettavien_ovien_maara + ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
		}
		return Integer.toString((int)naytettavien_ovien_maara);
	}
	
	public double valitse_kaikki_ovet(String valinta){
		double valitut_lkm = 0;
		if(naytettavat_ovet != null){
			
//			for(Tietokantaolio ovi: this.getNaytettavat_ovet()){
			for(Tietokantaolio ovi: naytettavat_ovet){
				ovi.getDokumentin_kentat().get("valittu").setStringValue(valinta);
			}
//			for(Tietokantaolio ovi: this.getSisalto().get(TIETOKANTALUOKKA.OVI)){
			for(Tietokantaolio ovi: naytettavat_ovet){
				if("Kyllä".equals(ovi.getDokumentin_kentat().get("valittu").getStringValue())){
					valitut_lkm = valitut_lkm + ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
				}
			}
		}
		return valitut_lkm;
	}

	
	public String etsi_oven_tilaussarja(String tilausnumero){
		String info = "";
		List<String> sarjat = new Vector<String>();
		List<Tietokantaolio> ovet = this.ovihaku(
				tilausnumero, 
				"Kaikki", 
				"Kaikki", 
				"Kaikki", 
				"Kaikki", 
				"Kaikki", 
				"Kaikki", 
				"Kaikki", 
				"Kaikki",
				"Kaikki"
		)
		;
//		List<Tietokantaolio> ovet = this.ovihaku2(
//				tilausnumero, 
//				"Kaikki", 
//				"Kaikki", 
//				"Kaikki", 
//				"Kaikki", 
//				"Kaikki", 
//				"Kaikki"
//		);
		for(int i = 0; i < ovet.size(); ++i){
			Ovi2 ovi = (Ovi2) ovet.get(i);
			String tilaussarja = ovi.getDokumenttiin_kuulumattomat_kentat().get("tilaussarja").getStringValue();
			if(!sarjat.contains(tilaussarja)){
				sarjat.add(tilaussarja);
			}
		}
		for(int i = 0; i < sarjat.size(); ++i){
			String sarja = sarjat.get(i);
			info += sarja;
			if(i < sarjat.size() - 1){
				info += ", ";
			}
		}
		return info;
	}
	
	public void aja_luokkatieto_oviin(){
		try {
			Connection yhteys = MySQLYhteys.avaa();
				int count1 = 0;
				int count2 = 0;
			for(Tietokantaolio oviolio: this.getSisalto().get(TIETOKANTALUOKKA.OVI)){
				Ovi2 ovi = (Ovi2) oviolio;
				String oviluokka = ovi.getDokumentin_kentat().get("oviluokka").getStringValue();
				String viivakoodi = ovi.getDokumentin_kentat().get("viivakoodi").getStringValue();
				if(!"".equals(viivakoodi)){
					//			String viivakoodi_levike = ovi.getDokumentin_kentat().get("viivakoodi_levike").getStringValue();
					
					
					
					String sql = "SELECT t2.orderNo,t2.rowNo FROM workqueue AS t1 INNER JOIN offerrow AS t2 ON t1.OrderNo=t2.OrderNo AND t1.RowNo=t2.RowNo AND t1.PartNo=t2.PartNo WHERE t1.barcode=?";
					PreparedStatement ps = yhteys.prepareStatement(sql);
					ps.setString(1, viivakoodi);
					ResultSet rs = ps.executeQuery();
					while(rs.next()){
						int tilausnumero = rs.getInt("orderNo");
						int rivi = rs.getInt("rowNo");
						String sql2 = "UPDATE offerrow SET DoorClass=? WHERE orderNo=? AND rowNo=?";
						PreparedStatement ps2 = yhteys.prepareStatement(sql2);
						ps2.setString(1, oviluokka);
						ps2.setInt(2, tilausnumero);
						ps2.setInt(3, rivi);
						ps2.executeUpdate();
						ps2.close();
						++count2;
					}
					ps.close();
					++count1;
				}
//				break;
			}
			yhteys.close();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} 
	}
	
	public void aja_rakennetieto_oviin(){
		try {
			Connection yhteys = MySQLYhteys.avaa();
				int count1 = 0;
				int count2 = 0;
			for(Tietokantaolio oviolio: this.getSisalto().get(TIETOKANTALUOKKA.OVI)){
				Ovi2 ovi = (Ovi2) oviolio;
				String rakenne = ovi.getRakenne().toString();
				String viivakoodi = ovi.getDokumentin_kentat().get("viivakoodi").getStringValue();
				if(!"".equals(viivakoodi)){
					//			String viivakoodi_levike = ovi.getDokumentin_kentat().get("viivakoodi_levike").getStringValue();
					
					
					
					String sql = "SELECT t2.orderNo,t2.rowNo FROM workqueue AS t1 INNER JOIN offerrow AS t2 ON t1.OrderNo=t2.OrderNo AND t1.RowNo=t2.RowNo AND t1.PartNo=t2.PartNo WHERE t1.barcode=?";
					PreparedStatement ps = yhteys.prepareStatement(sql);
					ps.setString(1, viivakoodi);
					ResultSet rs = ps.executeQuery();
					while(rs.next()){
						int tilausnumero = rs.getInt("orderNo");
						int rivi = rs.getInt("rowNo");
						String sql2 = "UPDATE offerrow SET DoorStructure=? WHERE orderNo=? AND rowNo=?";
						PreparedStatement ps2 = yhteys.prepareStatement(sql2);
						ps2.setString(1, rakenne);
						ps2.setInt(2, tilausnumero);
						ps2.setInt(3, rivi);
						ps2.executeUpdate();
						ps2.close();
						++count2;
					}
					ps.close();
					++count1;
				}
//				break;
			}
			yhteys.close();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} 
	}
	
	public List<String> valintakentat(){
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
						"ovityyppi",
						"ovireuna",
						"ovireuna_pinta",
					//	"ovireuna_vari",
						"painike", //kokoonpanoluettelossa ok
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

	
	public static List<Tietokantaolio> rajaa_ovet_vuosilla(List<Tietokantaolio> ovet){
		int kuluva_vuosi = Calendar.getInstance().get(Calendar.YEAR);
		List<Tietokantaolio> rajatut = new Vector<Tietokantaolio>();
		for(Tietokantaolio ovi: ovet){
			String vuosi_str = ovi.getDokumentin_kentat().get("toimitusvuosi").getStringValue();
			boolean mukaan = true;
			try{
				int vuosi = Integer.parseInt(vuosi_str.trim());
				if(vuosi < kuluva_vuosi || vuosi > kuluva_vuosi + 1){
					mukaan = false;
				}
			}
			catch(Exception e){
				//toimitusvuosi ei ollut numero — pidetään mukana
			}
			if(mukaan){
				rajatut.add(ovi);
			}
		}
		System.out.println("Sarjoituksen_hallinta: ovirajaus " + ovet.size()
				+ " -> " + rajatut.size() + " (vuodet " + kuluva_vuosi + "-" + (kuluva_vuosi + 1) + ")");
		return rajatut;
	}

	
	// <-- UUSI RIVI
	//    List<Tietokantaolio> tilaussarjat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA, "TilaussarjatByTilaussarjaID", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
	//
	//Ja tämä metodi liitetään Sarjoituksen_hallinta-luokan sisään,
	//esim. rajaa_ovet_vuosilla-metodin viereen.
	public static void paivita_sarjanakyma(){
		View nakyma = null;
		try{
			Database kanta = TietokantaKasittely.hae_tietokanta("tuotannon_ohjaus");
			if(kanta != null){
				nakyma = kanta.getView("TilaussarjatByTilaussarjaID");
				if(nakyma != null){
					nakyma.refresh();
				}
				else{
					System.out.println("Sarjoituksen_hallinta: näkymää TilaussarjatByTilaussarjaID ei löytynyt päivitystä varten");
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		finally{
			try{
				if(nakyma != null){
					nakyma.recycle();
				}
			}
			catch(Exception e){
				//ei haittaa
			}
		}
	}
	////////////////////////////////
	//FUNKTIOIDEN MÄÄRITTELY PÄÄTTYY
	////////////////////////////////

	
	
	public Sarjoituksen_hallinta() {
//
		long start = System.nanoTime();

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
			String tuotekoodi = varastoartikkeli.getFormID();
			varastoartikkelimap.put(tuotekoodi, varastoartikkeli);
		}
		
		//haetaan tilaussarjat
		List<Tietokantaolio> tilaussarjat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA, "TilaussarjatByTilaussarjaID", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		HashMap<String, Tietokantaolio> tilaussarjatByTilaussarjaid = TietokantaKasittelyHelper.muodosta_listasta_map(tilaussarjat);
		Collections.sort(tilaussarjat, Apufunktiot.Comparators.TILAUSSARJALAJITTELU_NIMEN_PERUSTEELLA);
		this.getSisalto().put(TIETOKANTALUOKKA.TILAUSSARJA, tilaussarjat);
		this.getMapit_tietokantaolio().put("tilaussarjatByTilaussarjaid", tilaussarjatByTilaussarjaid);

		//haetaan sarjoitetut ovet
		List<Tietokantaolio> tilaukset = new Vector<Tietokantaolio>();
		tilaukset = TietokantaKasittelyCustom.hae_kaikki_tilaukset();

//		List<Tietokantaolio> kaikki_ovet = Apufunktiot.tayta_kaikki_ovet(tilaukset,tilaussarjaid,tilaussarjat);
		List<Tietokantaolio> kaikki_ovet = Apufunktiot.tayta_kaikki_ovet(maalien_varastokoodit,yksikkomap,varastoartikkelimap,tilaukset,tilaussarjatByTilaussarjaid);
		kaikki_ovet = Sarjoituksen_hallinta.rajaa_ovet_vuosilla(kaikki_ovet);
		
		this.getSisalto().put(TIETOKANTALUOKKA.OVI, kaikki_ovet);

		//täytetään valintalistat
//		this.getValintalistat().put("tilaussarjalista", TietokantaKasittelyCustom.hae_tilaussarjalista());
//		Collections.sort(this.getValintalistat().get("tilaussarjalista"));
		List<String> tilaussarjalista_numeroilla = TietokantaKasittelyCustom.hae_tilaussarjalista_numeroilla(kaikki_ovet,tilaussarjat);
		this.getValintalistat().put("tilaussarjalista_numeroilla", tilaussarjalista_numeroilla);
		this.getValintalistat().put("tilaussarjalista_numeroilla_kaikki", tilaussarjalista_numeroilla);
//		this.getValintalistat().put("tilaussarjalista_numeroilla_kaikki", TietokantaKasittelyCustom.hae_tilaussarjalista_numeroilla_pitka(kaikki_ovet));
		Collections.sort(this.getValintalistat().get("tilaussarjalista_numeroilla"));
		Collections.sort(this.getValintalistat().get("tilaussarjalista_numeroilla_kaikki"));
		this.getValintalistat().put("ulkovarilista", TietokantaKasittelyCustom.hae_ovivarilista_ulko(kaikki_ovet));
		this.tayta_ovien_valintalistat();
		
		boolean paivita_hoylan_tyolista = TietokantaKasittelyCustom.hoylan_tyolistatarkistus();
		if (paivita_hoylan_tyolista) {
			Liitehallinta_uusi.tyolista_hoyla(this.getSisalto().get(TIETOKANTALUOKKA.OVI));
		}

//		System.out.println("Sarjoituksen_hallinta_uusi");
		if(Edux.tee_varastosiirto()){
			Sarjoituksen_hallinta.paivita_saldovaraukset(kaikki_ovet, varastoartikkelimap);
		}
	}
	
	private static void paivita_saldovaraukset(List<Tietokantaolio> ovet, HashMap<String,Tietokantaolio> varastoartikkelimap){
		HashMap<String,Integer> varausmap = new HashMap<String,Integer>();
		for(Tietokantaolio oviolio: ovet){
			Ovi2 ovi = (Ovi2) oviolio;
			for(String tuotekoodi: ovi.getDokumenttiin_kuulumattomat_kentat().get("varastokoodi").getListValue()){
//				System.out.println("tuotekoodi: " + tuotekoodi);
				Integer lkm = varausmap.get(tuotekoodi);
				if(lkm == null){
					lkm = 0;
				}
				++lkm;
				varausmap.put(tuotekoodi, lkm);
			}
		}
//		System.out.println("varausmap: "+  varausmap.size());
		for(String tuotekoodi: varausmap.keySet()){
//			System.out.println(tuotekoodi);
			Integer maara = varausmap.get(tuotekoodi);
			Tietokantaolio varastoartikkeli = varastoartikkelimap.get(tuotekoodi);
//			System.out.println(varastoartikkeli);
			if (varastoartikkeli != null) {
				varastoartikkeli.getDokumentin_kentat().get("saldovaraus").setDoubleValue(maara);
				varastoartikkeli.tallenna_kaikki_tiedot();
			}
		}
	}
	
	public String hae_sarjan_nimi(String sarjan_nimi){
		
		if("".equals(sarjan_nimi) || sarjan_nimi == null){
			sarjan_nimi = "Nimi puuttuu";
		}
//		List<Tietokantaolio> laskuri = TietokantaKasittely.hae_rekursiivisesti_taytetty_asetuslista("sarjalaskuri", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
//		if(laskuri.size() > 0){
//			Tietokantaolio asetus = laskuri.get(0);
//			double jarjestysnumero = asetus.getDokumentin_kentat().get("jarjestysnumero").getDoubleValue();
//			++jarjestysnumero;
//				sarjan_nimi = sarjan_nimi + " " + (int) jarjestysnumero;
//			asetus.getDokumentin_kentat().get("jarjestysnumero").setDoubleValue(jarjestysnumero);
//			asetus.tallenna_kaikki_tiedot();
//		}
		return sarjan_nimi;
	}
	
	public void log(String text){
//		System.out.println(this.getClass().getName() + ": " + text);
	}
}
