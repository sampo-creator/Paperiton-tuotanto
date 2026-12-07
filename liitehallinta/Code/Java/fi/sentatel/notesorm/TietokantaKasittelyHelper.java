package fi.sentatel.notesorm;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import lotus.domino.NotesException;

import fi.sentatel.notesorm.Tietokantaolio;
import fi.sentatel.notesorm.TietokantaKasittely.TIETOKANTALUOKKA_ASETUS;
import fi.sentatel.notesorm.Tietokantaolio.DOKUMENTIN_KENTTATYYPPI;
import fi.customer.notesorm.Tietokantaoliovalinta;

public class TietokantaKasittelyHelper {
	
	private static final String VIEW_ASETUKSET_BY_AVAIN = "AsetuksetByAvain";
	private static final String VIEW_ASETUKSET_BY_ASETUSID = "AsetuksetByAsetusID";
	
	public static String hae_tietokannan_polku(){
		String databasepath = "";
		try {
			databasepath = new Basics().getDatabase().getFilePath();
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return databasepath;
	}

	
	public static List<Tietokantaolio> suodata(Collection<Tietokantaolio> raakadata, String hakusana){
		hakusana = hakusana.toLowerCase().trim();
		List<Tietokantaolio> suodatetut = new Vector<Tietokantaolio>();
		for(Tietokantaolio toimitusera: raakadata){
			boolean haku_ok = false;
			if("".equals(hakusana.trim())){
				haku_ok = true;
			}
			else{
				for(Dokumentin_kentta kentta: toimitusera.getDokumentin_kentat().values()){
					if(kentta.getStringValue().toLowerCase().contains(hakusana)){
						haku_ok = true;
						break;
					}
				}
				for(Dokumentin_kentta kentta: toimitusera.getDokumenttiin_kuulumattomat_kentat().values()){
					if(kentta.getStringValue().toLowerCase().contains(hakusana)){
						haku_ok = true;
						break;
					}
				}
			}
			if(haku_ok){
				suodatetut.add(toimitusera);
			}
		}
		return suodatetut;
	}

	public static List<String> hae_asetusvalintalista(HashMap<String, Tietokantaolio> map, String avain){
		List<String> valintalista = new Vector<String>();
		try{
			HashMap<String, List<Tietokantaolio>> asetuksetByAvain = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(map.values(), "avain");
			List<Tietokantaolio> valintalista_oliot = asetuksetByAvain.get(avain);
			if(valintalista_oliot != null){
				for(Tietokantaolio asetus: valintalista_oliot){
					valintalista.add(asetus.getDokumentin_kentat().get("arvo").getStringValue() + "|" + asetus.getFormID());
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return valintalista;
	}
	
	//rekursiivinen asetusten poistofunktio
	public static void poista_asetus_rekursiivisesti(Tietokantaolio poistettava_asetus, Tietokantaolio isanta_olio, String avain){
		poista_asetus_rekursiivisesti(poistettava_asetus, avain);
		isanta_olio.getAsetus_sisalto().get(avain).remove(poistettava_asetus);
	}
	
	//funktio, jolla voi kopioida tietokantaolion "dokumentin_kentat"
	//rakenteen toiselle tietokantaoliolle
	public static void kopioi_kentat_kohteeseen(Tietokantaolio lahde, Tietokantaolio kohde){
		for(String kenttanimi: lahde.getFormin_kentat_STRING()){
			kohde.getDokumentin_kentat().put(kenttanimi, lahde.getDokumentin_kentat().get(kenttanimi).kopioi());		
		}
		for(String kenttanimi: lahde.getFormin_kentat_DOUBLE()){
			kohde.getDokumentin_kentat().put(kenttanimi, lahde.getDokumentin_kentat().get(kenttanimi).kopioi());		
		}
		for(String kenttanimi: lahde.getFormin_kentat_DATE()){
			kohde.getDokumentin_kentat().put(kenttanimi, lahde.getDokumentin_kentat().get(kenttanimi).kopioi());		
		}
		for(String kenttanimi: lahde.getFormin_kentat_LIST()){
			kohde.getDokumentin_kentat().put(kenttanimi, lahde.getDokumentin_kentat().get(kenttanimi).kopioi());		
		}
	}

	//tarkistetaan sisältö valitun sisältötyypin ja valitun kentän osalta 
	public static void tarkista_kentan_arvo(Tietokantaolio tietokantaolio, Interface_ENUMS isanta_olio_tyyppi,Interface_ENUMS alisteisen_olion_tyyppi, String tarkistettava_kentta, String tarkistusarvo){
		try{	
			List<Tietokantaolio> valittu_sisalto = tietokantaolio.getSisalto().get(isanta_olio_tyyppi);
			HashMap<String, Tietokantaolio> map_valitusta_sisaltotyypista = hae_sisallosta_map(tietokantaolio, alisteisen_olion_tyyppi);
	//		log("map keys: " + map_valitusta_sisaltotyypista.keySet());
			for(Tietokantaolio sisallon_tietokantaolio: valittu_sisalto){
	//			log("sisallon_tietokantaolio: " + sisallon_tietokantaolio.getForm() + " - " + sisallon_tietokantaolio.getFormin_kentat_STRING());
				String asetusID = sisallon_tietokantaolio.getDokumentin_kentat().get(tarkistettava_kentta).getStringValue();
				Tietokantaolio olio = map_valitusta_sisaltotyypista.get(asetusID);
				if(olio == null){
					log("sisallon_tietokantaolio: " + alisteisen_olion_tyyppi);
					sisallon_tietokantaolio.getDokumentin_kentat().get(tarkistettava_kentta).setStringValue(tarkistusarvo);
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}
	
	//tehdään valitusta listasta, jossa hakuavaimena formID
	public static HashMap<String, Tietokantaolio> muodosta_listasta_map(Collection<Tietokantaolio> lista){
		HashMap<String, Tietokantaolio> map = new HashMap<String, Tietokantaolio>();
		if(lista != null){
			for(Tietokantaolio sisalto_olio: lista){
				map.put(sisalto_olio.getFormID(), sisalto_olio);
			}
		}
		return map;
	}
	
	//tehdään valitusta listasta map, jossa hakuavaimena valitun kentän arvo
	public static HashMap<String, List<Tietokantaolio>> muodosta_listasta_map_valitulla_kenttanimella(Collection<Tietokantaolio> lista, String kenttanimi){
		HashMap<String, List<Tietokantaolio>> map = new HashMap<String, List<Tietokantaolio>>();
		for(Tietokantaolio sisalto_olio: lista){
			Dokumentin_kentta kentta = sisalto_olio.getDokumentin_kentat().get(kenttanimi);
			if(DOKUMENTIN_KENTTATYYPPI.LIST.equals(kentta.getTyyppi())){
				for(String kentan_arvo: kentta.getListValue()){
					List<Tietokantaolio> lista2 = map.get(kentan_arvo);
					if(lista2 == null){
						lista2 = new Vector<Tietokantaolio>();
					}
					lista2.add(sisalto_olio);
					map.put(kentan_arvo, lista2);
				}
			}
			else{
				String kentan_arvo = kentta.getStringValue();
				List<Tietokantaolio> lista2 = map.get(kentan_arvo);
				if(lista2 == null){
					lista2 = new Vector<Tietokantaolio>();
				}
				lista2.add(sisalto_olio);
				map.put(kentan_arvo, lista2);
			}
		}
		return map;
	}

	//tehdään valitusta listasta map, jossa hakuavaimena valittujen kenttien arvot järjestyksessä
	public static HashMap<String, List<Tietokantaolio>> muodosta_listasta_map_valituilla_kenttanimilla(Collection<Tietokantaolio> lista, List<String> kenttanimet){
		HashMap<String, List<Tietokantaolio>> map = new HashMap<String, List<Tietokantaolio>>();
		for(Tietokantaolio sisalto_olio: lista){
			String hakusana = "";
			for(String kenttanimi: kenttanimet){
				String kentan_arvo = sisalto_olio.getDokumentin_kentat().get(kenttanimi).getStringValue();
				hakusana = hakusana + kentan_arvo;
			}
			List<Tietokantaolio> lista2 = map.get(hakusana);
			if(lista2 == null){
				lista2 = new Vector<Tietokantaolio>();
			}
			lista2.add(sisalto_olio);
			map.put(hakusana, lista2);
		}
		return map;
	}
	
	//tehdään valitusta sisältöryhmästä map, jossa hakuavaimena formID
	public static HashMap<String, Tietokantaolio> hae_sisallosta_map(Tietokantaolio tietokantaolio, Interface_ENUMS oliotyyppi){
		HashMap<String, Tietokantaolio> map = new HashMap<String, Tietokantaolio>();
		for(Tietokantaolio sisalto_olio: tietokantaolio.getSisalto().get(oliotyyppi)){
			map.put(sisalto_olio.getFormID(), sisalto_olio);
		}
		return map;
	}

//	//täytetään sisältö valitun sisältötyypin osalta 
//	public static void tayta_sisalto(Tietokantaolio tietokantaolio, Interface_ENUMS haettava_oliotyyppi, String viewName){
//		tayta_sisalto(tietokantaolio, haettava_oliotyyppi, viewName, "");
//	}
	
	public static void tayta_sisalto(Tietokantaolio tietokantaolio, Interface_ENUMS haettava_oliotyyppi, String viewName, String sovellus){
		tietokantaolio.getSisalto().get(haettava_oliotyyppi).clear();
		log("täytetään sisältö: " + tietokantaolio.getUNID() + " - " + haettava_oliotyyppi.toString() + " - " + viewName); 
		List<Tietokantaolio> tietokantaoliot = TietokantaKasittely.hae_kaikki_oliot_nakymasta_isantaolion_formidn_perusteella(tietokantaolio, haettava_oliotyyppi, viewName, sovellus);
		log("lkm: " + tietokantaoliot.size());
		for(Tietokantaolio t: tietokantaoliot){
			tietokantaolio.getSisalto().get(haettava_oliotyyppi).add(t);
		}
	}
	
	public static void tayta_sisalto_mapista(Tietokantaolio tietokantaolio, Interface_ENUMS haettava_oliotyyppi, HashMap<String, List<Tietokantaolio>> tietokantaoliotByAvain, String avain){
		tietokantaolio.getSisalto().get(haettava_oliotyyppi).clear();
		log("täytetään sisältö mapista: " + tietokantaolio.getUNID() + " - " + haettava_oliotyyppi.toString()); 
		List<Tietokantaolio> tietokantaoliot = tietokantaoliotByAvain.get(avain);
		if(tietokantaoliot == null){
			tietokantaoliot = new Vector<Tietokantaolio>();
		}
		log("lkm: " + tietokantaoliot.size());
		for(Tietokantaolio t: tietokantaoliot){
			tietokantaolio.getSisalto().get(haettava_oliotyyppi).add(t);
		}
	}


//	public static HashMap<String, Tietokantaolio> hae_asetusmap_tietokantaolio(String hakusana){
//		return hae_asetusmap_tietokantaolio(hakusana, "");
//	}
	
	public static HashMap<String, Tietokantaolio> hae_asetusmap_tietokantaolio(String hakusana, String sovellus){
		HashMap<String, Tietokantaolio> map = new HashMap<String, Tietokantaolio>();
		List<Tietokantaolio> asetukset = TietokantaKasittely.tietokantaoliohaku_nakymasta(TIETOKANTALUOKKA_ASETUS.ASETUS, VIEW_ASETUKSET_BY_AVAIN, hakusana, "avain", sovellus);
		for(Tietokantaolio asetus: asetukset){
			map.put(asetus.getFormID(), asetus);
		}
		return map;
	}
	
//	public static HashMap<String, String> hae_asetusmap_string(String hakusana){
//		return hae_asetusmap_string(hakusana, "");
//	}
	
	public static HashMap<String, String> hae_asetusmap_string(String hakusana, String sovellus){
		HashMap<String, String> map = new HashMap<String, String>();
		List<Tietokantaolio> asetukset = TietokantaKasittely.tietokantaoliohaku_nakymasta(TIETOKANTALUOKKA_ASETUS.ASETUS, VIEW_ASETUKSET_BY_AVAIN, hakusana, "avain", sovellus);
		for(Tietokantaolio asetus: asetukset){
			String arvo = asetus.getDokumentin_kentat().get("arvo").getStringValue();
			map.put(asetus.getFormID(), arvo);
		}
		return map;
	}

//	public static List<String> hae_asetuslista(String hakusana){
//		return hae_asetuslista(hakusana, "");
//	}
	
	public static HashMap<String, String> valintamap_asetuslistasta(Collection<Tietokantaolio> asetuslista){
		HashMap<String, String> valintamap = new HashMap<String, String>();
		for(Tietokantaolio asetus: asetuslista){
			String arvo = asetus.getDokumentin_kentat().get("arvo").getStringValue();
//			valintalista.add(arvo + "|" + asetus.getFormID());
			valintamap.put(asetus.getFormID(), arvo);
		}
		return valintamap;
	}
	
	public static List<String> valintalista_asetuslistasta(Collection<Tietokantaolio> asetuslista){
		List<String> valintalista = new Vector<String>();
		for(Tietokantaolio asetus: asetuslista){
			String arvo = asetus.getDokumentin_kentat().get("arvo").getStringValue();
			valintalista.add(arvo + "|" + asetus.getFormID());
		}
		return valintalista;
	}
	
	public static List<String> hae_asetuslista(String hakusana, String sovellus){
		List<String> valintalista = new Vector<String>();
		List<Tietokantaolio> asetukset = TietokantaKasittely.tietokantaoliohaku_nakymasta(TIETOKANTALUOKKA_ASETUS.ASETUS, VIEW_ASETUKSET_BY_AVAIN, hakusana, "avain", sovellus);
		for(Tietokantaolio asetus: asetukset){
			String arvo = asetus.getDokumentin_kentat().get("arvo").getStringValue();
			valintalista.add(arvo + "|" + asetus.getFormID());
		}
		return valintalista;
	}
	
	public static List<String> valintalista_listasta(String kenttanimi, Collection<Tietokantaolio> lista){
		List<String> valintalista = new Vector<String>();
		for(Tietokantaolio asetus: lista){
			String arvo = asetus.getDokumentin_kentat().get(kenttanimi).getStringValue();
			valintalista.add(arvo + "|" + asetus.getFormID());
		}
		return valintalista;
	}

//	public static List<Tietokantaolio> hae_asetukset(String hakusana){
//		return hae_asetukset(hakusana, "");
//	}
	
	public static List<Tietokantaolio> hae_asetukset(String hakusana, String sovellus){
		return TietokantaKasittely.tietokantaoliohaku_nakymasta(TIETOKANTALUOKKA_ASETUS.ASETUS, VIEW_ASETUKSET_BY_AVAIN, hakusana, "avain", sovellus);
	}
	
//	public static Tietokantaolio hae_asetus_hakuavaimena_asetusid(String hakusana){
//		return hae_asetus_hakuavaimena_asetusid(hakusana, "");
//	}
	
	public static Tietokantaolio hae_asetus_hakuavaimena_asetusid(String hakusana, String sovellus){
		return TietokantaKasittely.hae_olio_nakymasta_hakusanalla(hakusana, TIETOKANTALUOKKA_ASETUS.ASETUS, VIEW_ASETUKSET_BY_ASETUSID, sovellus);
	}
	
	public static HashMap<String, String> haeAsetuksen_arvo_by_asetusidMap(String sovellus){
		HashMap<String, String> map = new HashMap<String, String>();
		List<Tietokantaolio> kaikki_asetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA_ASETUS.ASETUS, VIEW_ASETUKSET_BY_AVAIN, sovellus);
		for(Tietokantaolio asetus: kaikki_asetukset){
			map.put(asetus.getFormID(), asetus.getDokumentin_kentat().get("arvo").getStringValue());
		}
		return map;
	}
	
	public static void uusi_aliasetus(Tietokantaolio tietokantaolio, String avain, String[] tags, String[] multivaluefield, String sovellus){
		Interface_ENUMS oliotyyppi = TIETOKANTALUOKKA_ASETUS.ASETUS;
		//kopioidaan syötetyt kenttätiedot uuteen toimituerään
		Tietokantaolio uusi_tietokantaolio = Tietokantaoliovalinta.tietokantaoliovalinta(oliotyyppi, sovellus);
		uusi_tietokantaolio.getDokumentin_kentat().get("avain").setStringValue(tietokantaolio.getFormID());
		uusi_tietokantaolio.getDokumentin_kentat().get("arvo").setStringValue("nimi puuttuu");
		uusi_tietokantaolio.getDokumentin_kentat().get("tagit").setArrayValue(tags);
		uusi_tietokantaolio.getDokumentin_kentat().get("multivaluefield").setArrayValue(multivaluefield);
		uusi_tietokantaolio.tallenna_kaikki_tiedot();
		List<Tietokantaolio> aliasetuslista = tietokantaolio.getAsetus_sisalto().get(avain);
		if(aliasetuslista == null){
			aliasetuslista = new Vector<Tietokantaolio>();
		}
		aliasetuslista.add(uusi_tietokantaolio);
		tietokantaolio.getAsetus_sisalto().put(avain, aliasetuslista);
	}
	
	public static void uusi_asetus(Tietokantaolio tietokantaolio, String avain, String sovellus){
		Interface_ENUMS oliotyyppi = TIETOKANTALUOKKA_ASETUS.ASETUS;
		//kopioidaan syötetyt kenttätiedot uuteen toimituerään
		Tietokantaolio uusi_tietokantaolio = Tietokantaoliovalinta.tietokantaoliovalinta(oliotyyppi, sovellus);
				
		TietokantaKasittelyHelper.kopioi_kentat_kohteeseen(tietokantaolio.getUusi_sisalto().get(oliotyyppi), uusi_tietokantaolio);
		uusi_tietokantaolio.getDokumentin_kentat().get("avain").setStringValue(avain);
		
		//lisätään uusi tietokantaolio vanhojen joukkoon
		tietokantaolio.getSisalto().get(oliotyyppi).add(uusi_tietokantaolio);
		
		//tyhjennetään tietokantaolion kenttatiedot
		for(String kenttanimi: tietokantaolio.getUusi_sisalto().get(oliotyyppi).getDokumentin_kentat().keySet()){
			Dokumentin_kentta kentta = tietokantaolio.getUusi_sisalto().get(oliotyyppi).getDokumentin_kentat().get(kenttanimi);
			kentta.clearData();
		}
	}

	
	public static List<Tietokantaolio> hae_asetukset(Tietokantaolio tietokantaolio, String valittu_avain){
		List<Tietokantaolio> asetukset = new Vector<Tietokantaolio>();
		for(Tietokantaolio asetus: tietokantaolio.getSisalto().get(TIETOKANTALUOKKA_ASETUS.ASETUS)){
			String avain = asetus.getDokumentin_kentat().get("avain").getStringValue();
			if(valittu_avain.equals(avain)){
				asetukset.add(asetus);
			}
		}
		return asetukset;
	}
	
	public static void tallenna_asetus_rekursiivisesti(Tietokantaolio asetus, String avain){
		TietokantaKasittely.tallenna_dokumentti(asetus);
		List<Tietokantaolio> asetuslista = asetus.getAsetus_sisalto().get(avain);
		if(asetuslista != null){
			for(Tietokantaolio tietokantaolio: asetuslista){
				tallenna_asetus_rekursiivisesti(tietokantaolio, avain);
			}
		}
	}
	
	public static void poista_asetus_rekursiivisesti(Tietokantaolio asetus, String avain){
		List<Tietokantaolio> aliasetuslista = asetus.getAsetus_sisalto().get(avain);
		if(aliasetuslista != null){
			for(Tietokantaolio aliasetus: aliasetuslista){
				poista_asetus_rekursiivisesti(aliasetus, avain);
			}
		}
		TietokantaKasittely.poista_dokumentti(asetus);
	}
	
	public static List<String> asetusIDlista(String hakusana, String sovellus){
		List<String> asetusIDlista  =new Vector<String>();
		for(Tietokantaolio asetus: hae_asetukset(hakusana, sovellus)){ 
			asetusIDlista.add(asetus.getFormID());
		}
		return asetusIDlista;
	}

	//lokikirjoitusfunktio staattisille funktioille
	public static void log(String msg){
//		System.out.println(Tietokantaolio.class.getName() + ": " + msg);
	}
}
