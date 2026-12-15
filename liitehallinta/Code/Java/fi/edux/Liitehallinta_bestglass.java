package fi.edux;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;

import javax.faces.context.FacesContext;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.Session;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;

import com.ibm.xsp.designer.context.XSPContext;

import testipackage.ENUMS;
import testipackage.Ovi2;
import testipackage.Oviluonti;
import testipackage.ENUMS.OVILUOKKA;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus.DB_Ovimallikohtaiset_lasikoot;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Basics;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.Kayttoliittymamalli;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;

public class Liitehallinta_bestglass extends Kayttoliittymamalli implements Serializable{
	private static final long serialVersionUID = 1L;

	/////////////////////////////
	//MUUTTUJIEN Mï¿½ï¿½RITTELY ALKAA
	/////////////////////////////
	
	
	List<Tietokantaolio> naytettavat_ovet;
	
	@SuppressWarnings("unchecked")
	public List<Tietokantaolio> getNaytettavat_ovet() {
		Map<String, String> viewScope = FacesContext.getCurrentInstance().getViewRoot().getViewMap();
		if(naytettavat_ovet == null){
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
//				valittu_tilaussarjaid = "Kaikki";
				if(this.getValintalistat().get("tilaussarjalista").size() > 0){
					String valinta = this.getValintalistat().get("tilaussarjalista").get(0);
					valittu_tilaussarjaid = valinta.substring(valinta.indexOf("|") + 1, valinta.length());
				}
				else{
					return new Vector<Tietokantaolio>();
				}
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
					valittu_tilaussarjaid
			);
		}
		return naytettavat_ovet;
	}

	public void setNaytettavat_ovet(List<Tietokantaolio> naytettavat_ovet) {
		this.naytettavat_ovet = naytettavat_ovet;
	}
	
	private String virheviesti;

	public String getVirheviesti() {
		if(virheviesti == null){
			virheviesti = "";
		}
		return virheviesti;
	}

	public void setVirheviesti(String virheviesti) {
		this.virheviesti = virheviesti;
	}
	
	///////////////////////////////
	//MUUTTUJIEN Mï¿½ï¿½RITTELY Pï¿½ï¿½TTYY
	///////////////////////////////

	//////////////////////////////
	//FUNKTIOIDEN Mï¿½ï¿½RITTELY ALKAA
	//////////////////////////////
	
	public void blankRefresh(){
//		System.out.println("blankRefresh: ");
	}
	

	public void tyhjenna_tilassarjat(){
		Database db = null;
		ViewEntry lokivec = null;
		ViewEntry next_vec = null;
		ViewEntryCollection vec = null;
		View view = null;
		Calendar year_ago = Calendar.getInstance();
		year_ago.add(Calendar.MONTH, -12);
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		try {
			db = new Basics().getDatabase();
			view = db.getView("TilaussarjatByTilaussarjaID");
			vec = view.getAllEntries();
			lokivec = vec.getFirstEntry();
			while(lokivec != null){
				if(lokivec.isDocument()){
					Document lokidoc = lokivec.getDocument();
					Calendar created = Calendar.getInstance();
					created.setTime(lokidoc.getInitiallyModified().toJavaDate());
					if(created.before(year_ago)){
						lokidoc.replaceItemValue("vanha", "Kyllä");
						lokidoc.save();
						lokidoc.recycle();
					}
				}
				next_vec = vec.getNextEntry(lokivec);
				lokivec.recycle();
				lokivec = next_vec;
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(lokivec,next_vec,vec,view,db);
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
				"Kaikki"
		);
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

	public void lasitilaus_EXCEL_uusi(){
		try{
		
			List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
			ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
//			Vector<Ovi2> valitut_paneeliovet = new Vector<Ovi2>();
			Vector<Ovi2> ikkunalliset_ovet = new Vector<Ovi2>();
			for(int i = 0; i < ovilista.size(); ++i){
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if(ovi.getDokumentin_kentat().get("valittu").getStringValue().equals("Kyllä")){
					String ovimalli = ovi.getDokumentin_kentat().get("ovimalli").getStringValue();
					List<Tietokantaolio> lasikoot = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanalla(ovimalli, TIETOKANTALUOKKA.OVIMALLIKOHTAISET_LASIKOOT, "Ovimallikohtaiset_lasikoot", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
					Tietokantaolio custom_valoaukko_levike = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(ovi.getFormID() + "levike", TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
					Tietokantaolio custom_valoaukko_kayntiovi = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(ovi.getFormID() + "kayntiovi", TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);			
					boolean lisatty = false;
					if(lasikoot.size() > 0){
						if(lasikoot.get(0).getDokumentin_kentat().get("kpl").getDoubleValue() > 0){
							ikkunalliset_ovet.add(ovi);
							lisatty = true;
						}
					}
					if(custom_valoaukko_levike != null || custom_valoaukko_kayntiovi != null){
						if(!lisatty){
							ikkunalliset_ovet.add(ovi);
						}
					}
				}
			}

			if(ikkunalliset_ovet.size() > 0){
				Collections.sort(ikkunalliset_ovet, Apufunktiot.Comparators.OVILAJITTELU_TILAUSNUMEROLLA2);
				
				List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_KAIKKI, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				List<Tietokantaolio> lasirakennetiedot_kaikki_uudet = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_YHDISTETTY, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				
				Liite_lasitilaus_EXCEL.tulosta(ikkunalliset_ovet,lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat);
				this.setVirheviesti("");
			}
			else{
				this.setVirheviesti("Valitse ainakin yksi ovi, jossa on lasi!");
			}
	    }catch (Exception e) {
		    // TODO Auto-generated catch block
		    e.printStackTrace();
		}
	}
	
	public void tayta_ovien_valintalistat(){
		Vector<String> viikkolista = new Vector<String>();
		Vector<String> vuosilista = new Vector<String>();
		Vector<String> tilausnumerot = new Vector<String>();
		Vector<String> merkit = new Vector<String>();
		for(Tietokantaolio ovi: this.getSisalto().get(TIETOKANTALUOKKA.OVI)){
			String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
			String merkki = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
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
		for(int i = 1; i < 53; ++i){
			viikkolista.add(Integer.toString(i));
		}
		int year = Calendar.getInstance().get(Calendar.YEAR);
		year --;
		for(int i = 0; i < 3; ++i){
			vuosilista.add(Integer.toString(year));
			++year;
		}
		
		this.getValintalistat().put("tilausnumerolista", tilausnumerot);
		this.getValintalistat().put("merkkilista", merkit);
		this.getValintalistat().put("viikkolista", viikkolista);
		this.getValintalistat().put("vuosilista", vuosilista);
	}
	
	public List<Tietokantaolio> ovihaku(String valittu_tilausnumero, String valittu_merkki, String valittu_vuosi, String valittu_viikko, String valittu_oviluokka, String valittu_rakenne, String valittu_tilaussarjaid){
		List<Tietokantaolio> haetut_ovet = new Vector<Tietokantaolio>();
		List<String> lasiaukolliset_ovimallit = this.getValintalistat().get("lasiaukolliset_ovimallit");
		
		for(Tietokantaolio ovi: this.getSisalto().get(TIETOKANTALUOKKA.OVI)){
			boolean voi_lisata = true;
			if(!lasiaukolliset_ovimallit.contains(ovi.getDokumentin_kentat().get("ovimalli").getStringValue())){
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
			if(!"Kaikki".equals(valittu_oviluokka) && !ovi.getDokumentin_kentat().get("oviluokka").getStringValue().equals(valittu_oviluokka)){
				voi_lisata = false;
			}
			if(!"Kaikki".equals(valittu_rakenne) && !ovi.getDokumenttiin_kuulumattomat_kentat().get("ovirakenne").getStringValue().equals(valittu_rakenne)){
				voi_lisata = false;
			}
			if(!"Kaikki".equals(valittu_tilaussarjaid) && !ovi.getDokumentin_kentat().get("tilaussarjaid").getStringValue().equals(valittu_tilaussarjaid)){
				voi_lisata = false;
			}
			if(voi_lisata){
				haetut_ovet.add(ovi);
			}
		}
		
		return haetut_ovet;
	}
	
	public List<String> tayta_lisavarustevalintalista(){
		List<String> lisavarusteet = new Vector<String>();
		Basics basics = new Basics();
		Database db = null;
		View view = null;
		Document doc = null;
		Document next_doc = null;
		try{
		
			HashMap<String,Tietokantaolio> varusteMap = new HashMap<String,Tietokantaolio>();
			HashMap<String,Integer> kplMap = new HashMap<String,Integer>();
			for(Tietokantaolio ovi: this.getSisalto().get(TIETOKANTALUOKKA.OVI)){
				for(Tietokantaolio lisavaruste: ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE)){
					String valintaid = lisavaruste.getDokumentin_kentat().get("valintaid").getStringValue();
					double kpl = lisavaruste.getDokumentin_kentat().get("kpl").getDoubleValue();
					Integer valintoja_yhteensa = kplMap.get(valintaid);
					if(valintoja_yhteensa != null){
						valintoja_yhteensa = (int) (valintoja_yhteensa + kpl);
						kplMap.put(valintaid, valintoja_yhteensa);
					}
					else{
						kplMap.put(valintaid, (int) kpl);
						varusteMap.put(valintaid, lisavaruste);
					}
				}
			}

			Session session = basics.getSession();
			db = session.getDatabase("", "paivittaisraportointi.nsf");
			view = db.getView("varustevaraukset");

			
			for(String key: varusteMap.keySet()){
				Tietokantaolio lisavaruste = varusteMap.get(key);
				String valinta = lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("valinta").getStringValue();
				String valintaid = lisavaruste.getDokumentin_kentat().get("valintaid").getStringValue();
				int kpl = kplMap.get(valintaid);
				lisavarusteet.add(valinta + " (" + kpl+ "kpl)|" + valintaid);
				
				String varastokoodi = lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("varastokoodi").getStringValue();
				
				doc = view.getDocumentByKey(valintaid);
				if(doc == null){
					doc = db.createDocument();
					doc.replaceItemValue("form", "varustevaraus");
					doc.replaceItemValue("valintaid", valintaid);
					doc.replaceItemValue("kpl", kpl);
					doc.replaceItemValue("nimi", valinta);
					doc.replaceItemValue("varastokoodi", varastokoodi);
					doc.computeWithForm(false, false);
					doc.save();
					doc.recycle();
				}
				else{
					doc.replaceItemValue("kpl", kpl);
					doc.replaceItemValue("nimi", valinta);
					doc.replaceItemValue("varastokoodi", varastokoodi);
					doc.save();
					doc.recycle();
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		Basics.incinerate(db,view,doc);
		Collections.sort(lisavarusteet);
		return lisavarusteet;
	}
	
	public void valitse_kaikki_ovet(String valinta){
		for(Tietokantaolio ovi: this.getNaytettavat_ovet()){
			ovi.getDokumentin_kentat().get("valittu").setStringValue(valinta);
		}
	}
	
	public void bestglass_kuittaa_toimitetuksi(String tilaussarjaid){
		TietokantaKasittelyCustom.kuittaa_bestglass_toimitus(tilaussarjaid);
		this.hae_bestglass_tilaussarjavalintalistat();
	}

	////////////////////////////////
	//FUNKTIOIDEN MÃ„Ã„RITTELY PÃ„Ã„TTYY
	////////////////////////////////

	public Liitehallinta_bestglass() {
		
		try{
			List<Tietokantaolio> ovimallikohtaiset_lasikoot = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_LASIKOOT, TietokantaluokatTuotannon_ohjaus.VIEW_OVIMALLIKOHTAISET_LASIKOOT, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			List<String> lasiaukolliset_ovimallit = new Vector<String>();
			for(Tietokantaolio lasikoko: ovimallikohtaiset_lasikoot){
				String kiinnitystyyppi = lasikoko.getDokumentin_kentat().get("kiinnitystyyppi").getStringValue();
				if(!"Ei valittu".equals(kiinnitystyyppi)){
					String ovimalliid = lasikoko.getDokumentin_kentat().get("ovimalli").getStringValue();
					lasiaukolliset_ovimallit.add(ovimalliid);
				}
			}
			this.getValintalistat().put("lasiaukolliset_ovimallit", lasiaukolliset_ovimallit);
			
			this.tyhjenna_tilassarjat();
			List<Tietokantaolio> tilaukset = TietokantaKasittelyCustom.hae_kaikki_tilaukset_bestglass();
			
			
			//rajoitutaan vain paneelioviin ja ulko-oviin
			List<Tietokantaolio> naytettavat_ovet = new Vector<Tietokantaolio>();
			log("haetaan kaikki tilaukset");
			List<Tietokantaolio> sarjoitetut_ovet = Apufunktiot.tayta_sarjoitetut_ovet(tilaukset);
			HashMap<String,String> tilaussarjaidmap = new HashMap<String,String>();
			List<String> tilaussarjaidlist = new Vector<String>();
			for(Tietokantaolio sarjoitettu_ovi: sarjoitetut_ovet){
				Ovi2 ovi = (Ovi2) sarjoitettu_ovi;
				if(
						!ENUMS.OVILUOKKA.EI_TUNNISTETTU.equals(ovi.getOviluokka())
				){
					String ovimalliid = ovi.getDokumentin_kentat().get("ovimalli").getStringValue();
					String tilaussarjaid = ovi.getDokumentin_kentat().get("tilaussarjaid").getStringValue();
					if(lasiaukolliset_ovimallit.contains(ovimalliid)){
						naytettavat_ovet.add(ovi);
						tilaussarjaidmap.put(tilaussarjaid, tilaussarjaid);
					}
				}
			}
			Collections.sort(naytettavat_ovet, Apufunktiot.Comparators.OVILAJITTELU_TILAUSNUMEROLLA2);
			this.getSisalto().put(TIETOKANTALUOKKA.OVI, naytettavat_ovet);
			
			tilaussarjaidlist.addAll(tilaussarjaidmap.values());
			this.getValintalistat().put("sarjat_joiden_ovilla_ikkunoita",tilaussarjaidlist);
			this.hae_bestglass_tilaussarjavalintalistat();
			
			
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}
	
	private void hae_bestglass_tilaussarjavalintalistat() {
		try{
			SimpleDateFormat sdf = new SimpleDateFormat("HH:mm dd.MM.yyyy");
			List<String> sarjat_joiden_ovilla_ikkunoita = this.getValintalistat().get("sarjat_joiden_ovilla_ikkunoita");
			HashMap<String,HashMap<String,Calendar>> map = TietokantaKasittelyCustom.hae_tilaussarjalista_bestglass();
			HashMap<String,Calendar> toimitetut = map.get("toimitetut");
			HashMap<String,Calendar> toimittamattomat = map.get("toimittamattomat");
			List<String> kaikki_tilaussarjat =  TietokantaKasittelyCustom.hae_tilaussarjalista();
			List<String> tarkistettu_lista1 = new Vector<String>();
			List<String> kaikki_tilaussarjat2 = new Vector<String>();
			List<String> tarkistettu_lista2 = new Vector<String>();
			List<String> tarkistettu_lista_yhdistetty = new Vector<String>();
			for(String tilaussarjavalinta: kaikki_tilaussarjat){
				String tilaussarjaid = tilaussarjavalinta.substring(tilaussarjavalinta.indexOf("|")+1,tilaussarjavalinta.length());
				if(sarjat_joiden_ovilla_ikkunoita.contains(tilaussarjaid)){
					boolean jonossa = false;
					if(toimittamattomat.keySet().contains(tilaussarjaid)){
						tarkistettu_lista1.add(tilaussarjavalinta);
						jonossa = true;
					}
					if(toimitetut.keySet().contains(tilaussarjaid)){
						Calendar pvm = toimitetut.get(tilaussarjaid);
						String pvm_string = sdf.format(pvm.getTime());
						String sarjan_nimi = tilaussarjavalinta.substring(0,tilaussarjavalinta.indexOf("|"));
						String sarjaid = tilaussarjavalinta.substring(tilaussarjavalinta.indexOf("|")+1,tilaussarjavalinta.length());
						tarkistettu_lista2.add(sarjan_nimi + " (TOIMITETTU " + pvm_string + ")|" + sarjaid);
						jonossa = true;
					}
					if(!jonossa){
						kaikki_tilaussarjat2.add(tilaussarjavalinta);
					}
				}
			}
			Collections.sort(tarkistettu_lista1);
			Collections.sort(tarkistettu_lista2);
			tarkistettu_lista_yhdistetty.addAll(tarkistettu_lista1);
			tarkistettu_lista_yhdistetty.addAll(tarkistettu_lista2);
			this.getValintalistat().put("tilaussarjalista_numeroilla",tarkistettu_lista_yhdistetty);
			this.getValintalistat().put("tilaussarjalista",tarkistettu_lista_yhdistetty);
			Collections.sort(kaikki_tilaussarjat2);
			this.getValintalistat().put("tilaussarjalista_ei_jonossa",kaikki_tilaussarjat2);
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}
	
	public void laheta_bestille(String tilaussarjaid){
		Document lasitilausdoc = null;
		Database db = null;
		try{
			db = new Basics().getDatabase();
			lasitilausdoc = db.createDocument();
			lasitilausdoc.replaceItemValue("form", "lasitilausbestglass");
			lasitilausdoc.replaceItemValue("tilaussarjaid", tilaussarjaid);
			lasitilausdoc.replaceItemValue("hyvaksytty", "Kyllä");
			lasitilausdoc.computeWithForm(false, false);
			lasitilausdoc.save();
		}
		catch(Exception e){
			e.printStackTrace();
		}
		Basics.incinerate(lasitilausdoc,db);
		this.hae_bestglass_tilaussarjavalintalistat();
	}

	private List<String> lisavarustevalintalista;
	

	public List<String> getLisavarustevalintalista() {
		if(lisavarustevalintalista == null){
			lisavarustevalintalista = new Vector<String>();
		}
		return lisavarustevalintalista;
	}

	public void setLisavarustevalintalista(List<String> lisavarustevalintalista) {
		this.lisavarustevalintalista = lisavarustevalintalista;
	}

	public void log(String text){
//		System.out.println(this.getClass().getName() + ": " + text);
	}
}
