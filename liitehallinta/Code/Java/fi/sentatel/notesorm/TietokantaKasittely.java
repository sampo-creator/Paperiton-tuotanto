package fi.sentatel.notesorm;

import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Vector;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.NotesException;
import lotus.domino.Session;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;
import fi.sentatel.notesorm.Tietokantaolio.DOKUMENTIN_KENTTATYYPPI;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.Tietokantaoliovalinta;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;

public class TietokantaKasittely{

	
	public enum TIETOKANTALUOKKA_ASETUS implements Interface_ENUMS{
		ASETUS("Asetus");
		
		private final String text;

	    private TIETOKANTALUOKKA_ASETUS(final String text) {
	        this.text = text;
	    }

	    @Override
	    public String toString() {
	        return text;
	    }
	}

	//palauttaa nimen muodossa Iisakki Kamula
	public static String hae_kayttajanimi_effective(){
		Basics basics = new Basics();
		Session session = basics.getSession();
		try {
			return session.createName(session.getEffectiveUserName()).getCommon();
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return null;
	}
		
	public static Database hae_tietokanta(String sovellus){
		try {
			Basics basics = new Basics();
			Database local_db = basics.getDatabase();
			if(local_db.getServer().toLowerCase().equals("")){
				return local_db;
			}
			else{
				if(sovellus.equals("")){
					return local_db;
				}
//				if(sovellus.equals("projektihallinta")){
//					return local_db;
//				}
				else{
					HashMap<String, HashMap<String, String>> tietokantojen_tiedot_sovelluksittain = TietokantaKasittelyCustom.hae_tietokantojen_tiedot_sovelluksittain(local_db.getFilePath());
					HashMap<String, String> tietokannan_tiedot = tietokantojen_tiedot_sovelluksittain.get(sovellus);
//					String palvelimen_nimi = tietokannan_tiedot.get(TietokantaKasittelyCustom.HAKUSANA_PALVELIN);
					String tietokannan_polku = tietokannan_tiedot.get(TietokantaKasittelyCustom.HAKUSANA_TIETOKANNAN_POLKU);	
					return basics.getSession().getDatabase(TietokantaKasittely.hae_palvelimen_nimi(), tietokannan_polku);
				}
			}	
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return null;
	}
	
	@SuppressWarnings("unchecked")
	public static List<String> hae_kaytto_oikeustasot(){
		List<String> roolilista = new Vector<String>();
		Basics basics = new Basics();
		Database db = basics.getDatabase();
		Session session = basics.getSession();
		try{
			roolilista = db.queryAccessRoles(session.getEffectiveUserName());
			Basics.incinerate(db);
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return roolilista;
	}
	
	@SuppressWarnings("unchecked")
	public static List<String> hae_kaytto_oikeustasot(String sovellus){
		List<String> roolilista = new Vector<String>();
		Basics basics = new Basics();
		Database db = hae_tietokanta(sovellus);
		Session session = basics.getSession();
		try{
			roolilista = db.queryAccessRoles(session.getEffectiveUserName());
			Basics.incinerate(db);
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return roolilista;
	}
	

	public static Tietokantaolio hae_olio_UNID_perusteella(String UNID, TIETOKANTALUOKKA oliotyyppi){
		return hae_olio_UNID_perusteella(UNID, oliotyyppi, "");
	}
	
	public static Tietokantaolio hae_olio_UNID_perusteella(String UNID, TIETOKANTALUOKKA oliotyyppi, String sovellus){
		Tietokantaolio tietokantaolio = null;
		try{
			Database db = hae_tietokanta(sovellus);
			Document doc = db.getDocumentByUNID(UNID);
			if(doc != null){
				tietokantaolio = Tietokantaoliovalinta.tietokantaoliovalinta(oliotyyppi, sovellus);
				tayta_dokumentin_tiedot(doc, tietokantaolio);	
				doc.recycle();
			}
			Basics.incinerate(db);
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return tietokantaolio;
	}

	//funktio tarkistaa lˆytyykˆ dokumentti tietokannasta ja t‰ytt‰‰ tiedot jos n‰in on
	public static void tarkista_dokumentin_olemassaolo_ja_tayta_tietokantaolio(String UNID, Tietokantaolio tietokantaolio){
		try{
			Database db = hae_tietokanta(tietokantaolio.getSovellus());
			Document doc = db.getDocumentByUNID(UNID);
			if(doc != null){
				tayta_dokumentin_tiedot(doc, tietokantaolio);	
				doc.recycle();
			}
			Basics.incinerate(db);
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}
	
	//Funktio t‰ytt‰‰ tietokantaolion dokumentin tiedoista. Olettaa, ett‰ dokumentti ei ole null
	@SuppressWarnings("unchecked")
	public static void tayta_dokumentin_tiedot(Document doc, Tietokantaolio tietokantaolio){
		try{
			if(doc != null){
				tietokantaolio.setUNID(doc.getUniversalID());
				tietokantaolio.setFormID(doc.getItemValueString(tietokantaolio.getFormID_kentta()));
				tietokantaolio.setLastModified(doc.getLastModified().toJavaDate());
				tietokantaolio.setCreated(doc.getCreated().toJavaDate());
				for(String kenttanimi: tietokantaolio.getFormin_kentat_STRING()){
					kenttanimi = kenttanimi.toLowerCase();
					Dokumentin_kentta kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					kentta.setStringValue(doc.getItemValueString(kenttanimi));
					tietokantaolio.getDokumentin_kentat().put(kenttanimi, kentta);
				}
				for(String kenttanimi: tietokantaolio.getFormin_kentat_DOUBLE()){
					kenttanimi = kenttanimi.toLowerCase();
					Dokumentin_kentta kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.DOUBLE);
					kentta.setDoubleValue(doc.getItemValueDouble(kenttanimi));
					tietokantaolio.getDokumentin_kentat().put(kenttanimi, kentta);
				}
				for(String kenttanimi: tietokantaolio.getFormin_kentat_DATE()){
					kenttanimi = kenttanimi.toLowerCase();
					Dokumentin_kentta kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.DATE);
					Calendar calendar = KenttatoCalendar(doc, kenttanimi);
					if(calendar != null){
						kentta.setDateValue(calendar.getTime());
					}
					tietokantaolio.getDokumentin_kentat().put(kenttanimi, kentta);
				}
				for(String kenttanimi: tietokantaolio.getFormin_kentat_LIST()){
					kenttanimi = kenttanimi.toLowerCase();
					Dokumentin_kentta kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.LIST);
					String stringValue = doc.getItemValueString(kenttanimi).trim();
					List<String> list = doc.getItemValue(kenttanimi);
					if(list.size() == 0){
						if(!"".equals(stringValue)){
							list.add(stringValue);
						}
					}
					String[] array  = new String[list.size()];
					for(int i = 0; i < list.size(); ++i){
						array[i] = list.get(i);
					}
					
					kentta.setArrayValue(array);
					kentta.setListValue(list);
					tietokantaolio.getDokumentin_kentat().put(kenttanimi, kentta);
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}

	//dokumentin tallennusfunktio formin vaihdolla
	public static void tallenna_dokumentti_vaihtaen_formia(Tietokantaolio tietokantaolio){
		
		Basics basics = new Basics();
		Database db = hae_tietokanta(tietokantaolio.getSovellus());
		Session session = basics.getSession();
		try{
			Document doc = null;
			
			//tarkistetaan unid
			if(!"".equals(tietokantaolio.getUNID())){
				log("PƒIVITETƒƒN DOKUMENTTI");
				doc = db.getDocumentByUNID(tietokantaolio.getUNID());
				doc.replaceItemValue("form", tietokantaolio.getForm());
			}
			if(doc == null){
				System.out.println("dokumenttia ei lˆytynyt!");
				return;
			}
			
			for(String kenttanimi: tietokantaolio.getFormin_kentat_STRING()){
				Dokumentin_kentta kentta = tietokantaolio.getDokumentin_kentat().get(kenttanimi);
				doc.replaceItemValue(kenttanimi, kentta.getStringValue());
				String tuloste = "kenttanimi: " + kenttanimi + " " + kentta.getStringValue();
				log(tuloste);
			}
			for(String kenttanimi: tietokantaolio.getFormin_kentat_DOUBLE()){
				Dokumentin_kentta kentta = tietokantaolio.getDokumentin_kentat().get(kenttanimi);	
				doc.replaceItemValue(kenttanimi, kentta.getDoubleValue());
				String tuloste = "kenttanimi: " + kenttanimi + " " + kentta.getDoubleValue();
				log(tuloste);		
			}

			for(String kenttanimi: tietokantaolio.getFormin_kentat_DATE()){
				Dokumentin_kentta kentta = tietokantaolio.getDokumentin_kentat().get(kenttanimi);
				if(kentta.getDateValue() != null){
					doc.replaceItemValue(kenttanimi, session.createDateTime(kentta.getDateValue()));
				}
				else{
					doc.replaceItemValue(kenttanimi, "");
				}
				String tuloste = "kenttanimi: " + kenttanimi + " " + kentta.getDateValue();
				log(tuloste);
			}

			for(String kenttanimi: tietokantaolio.getFormin_kentat_LIST()){
				Dokumentin_kentta kentta = tietokantaolio.getDokumentin_kentat().get(kenttanimi);
				List<String> lista = Arrays.asList(kentta.getArrayValue());
				log("kenttanimi: " + kenttanimi);
				log("list: " + lista);
				Vector<String> tallennettava_lista = new Vector<String>();
				for(String s: lista){
					tallennettava_lista.add(s);
				}
				doc.replaceItemValue(kenttanimi, tallennettava_lista);
				String tuloste = "kenttanimi: " + kenttanimi + " " + kentta.getArrayValue();
				log(tuloste);
			}
			log("kent‰t k‰yty l‰pi, tallennetaan");
			doc.save();
			
			//tallennetaan unid-tieto olioon
			tietokantaolio.setUNID(doc.getUniversalID());
			tietokantaolio.setFormID(doc.getItemValueString(tietokantaolio.getFormID_kentta()));
			
			doc.recycle();
			Basics.incinerate(db);
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}

	//dokumentin tallennusfunktio
	public static void tallenna_dokumentti(Tietokantaolio tietokantaolio){
		
		Basics basics = new Basics();
		Database db = hae_tietokanta(tietokantaolio.getSovellus());
		Session session = basics.getSession();
		try{
			Document doc = null;
			
			//tarkistetaan unid
			if(!"".equals(tietokantaolio.getUNID())){
				log("PƒIVITETƒƒN DOKUMENTTI");
				doc = db.getDocumentByUNID(tietokantaolio.getUNID());
			}
			else{
				log("UUSI DOKUMENTTI");
				doc = db.createDocument();
				doc.replaceItemValue("form", tietokantaolio.getForm());
				tietokantaolio.setCreated(doc.getCreated().toJavaDate());
				doc.computeWithForm(false, false);
			}
			
			for(String kenttanimi: tietokantaolio.getFormin_kentat_STRING()){
				Dokumentin_kentta kentta = tietokantaolio.getDokumentin_kentat().get(kenttanimi);
				doc.replaceItemValue(kenttanimi, kentta.getStringValue());
				String tuloste = "kenttanimi: " + kenttanimi + " " + kentta.getStringValue();
				log(tuloste);
			}
			for(String kenttanimi: tietokantaolio.getFormin_kentat_DOUBLE()){
				Dokumentin_kentta kentta = tietokantaolio.getDokumentin_kentat().get(kenttanimi);	
				doc.replaceItemValue(kenttanimi, kentta.getDoubleValue());
				String tuloste = "kenttanimi: " + kenttanimi + " " + kentta.getDoubleValue();
				log(tuloste);		
			}

			for(String kenttanimi: tietokantaolio.getFormin_kentat_DATE()){
				Dokumentin_kentta kentta = tietokantaolio.getDokumentin_kentat().get(kenttanimi);
				if(kentta.getDateValue() != null){
					doc.replaceItemValue(kenttanimi, session.createDateTime(kentta.getDateValue()));
				}
				else{
					doc.replaceItemValue(kenttanimi, "");
				}
				String tuloste = "kenttanimi: " + kenttanimi + " " + kentta.getDateValue();
				log(tuloste);
			}

			for(String kenttanimi: tietokantaolio.getFormin_kentat_LIST()){
				Dokumentin_kentta kentta = tietokantaolio.getDokumentin_kentat().get(kenttanimi);
				List<String> lista = Arrays.asList(kentta.getArrayValue());
				log("kenttanimi: " + kenttanimi);
				log("list: " + lista);
				Vector<String> tallennettava_lista = new Vector<String>();
				for(String s: lista){
					tallennettava_lista.add(s);
				}
				doc.replaceItemValue(kenttanimi, tallennettava_lista);
				String tuloste = "kenttanimi: " + kenttanimi + " " + kentta.getArrayValue();
				log(tuloste);
			}
			log("kent‰t k‰yty l‰pi, tallennetaan");
			doc.save();
			
			//tallennetaan unid-tieto olioon
			tietokantaolio.setUNID(doc.getUniversalID());
			tietokantaolio.setFormID(doc.getItemValueString(tietokantaolio.getFormID_kentta()));
			tietokantaolio.setLastModified(doc.getLastModified().toJavaDate());
			doc.recycle();
			Basics.incinerate(db);
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}
	
	//liitedokumentin tallennusfunktio. Funktio hyˆdynt‰‰ myˆs tavallista tallennusfunktiota
	public static void tallenna_liitedokumentti(Document liite_doc, Tietokantaolio tietokantaolio){
		try{
			//tallennetaan liite ensin
			liite_doc.replaceItemValue("form", tietokantaolio.getForm());
			liite_doc.computeWithForm(false, false);
			liite_doc.save();
			
			//asetetaan tietokantaolioon ID-tiedot
			tietokantaolio.setUNID(liite_doc.getUniversalID());
			tietokantaolio.setFormID(liite_doc.getItemValueString(tietokantaolio.getFormID_kentta()));
			
			//tallennetaan muut dokumentin tiedot
			tallenna_dokumentti(tietokantaolio);
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}

	//dokumentin poistofunktio. K‰ytt‰‰ dokumentin etsint‰‰n universalID:t‰
	public static void poista_dokumentti(Tietokantaolio tietokantaolio){
		log("------->>> poistetaan " + tietokantaolio.getClass().getName());
		Database db = hae_tietokanta(tietokantaolio.getSovellus());
		try{
			if(!"".equals(tietokantaolio.getUNID())){
				Document doc = db.getDocumentByUNID(tietokantaolio.getUNID());
				if(doc != null){
					doc.replaceItemValue("form", "poisto");
					doc.replaceItemValue("vanha_form", tietokantaolio.getForm());
					doc.save();
					doc.recycle();
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}

	//haetaan n‰kym‰st‰ kaikki dokumentit ja tehd‰‰n niist‰ valituntyyppisi‰ olioita
//	public static List<Tietokantaolio> hae_kaikki_oliot_nakymasta_hakusanalla(String hakusana, Interface_ENUMS haettava_oliotyyppi, String viewName){
//		return hae_kaikki_oliot_nakymasta_hakusanalla(hakusana, haettava_oliotyyppi, viewName, "");
//	}
	


	//haetaan n‰kym‰st‰ kaikki dokumentit ja tehd‰‰n niist‰ valituntyyppisi‰ olioita
	public static List<Tietokantaolio> hae_kaikki_oliot_nakymasta_hakusanoilla2(List<String> hakusanat, Interface_ENUMS haettava_oliotyyppi, String viewName, String sovellus){
		Vector<Tietokantaolio> tietokantaoliot = new Vector<Tietokantaolio>();
//		db = hae_tietokanta(sovellus);
		StringBuilder sb = new StringBuilder();
		Database db = hae_tietokanta(sovellus);
		DocumentCollection coll = null;
		Document doc = null;
		Document next_doc = null;
		View view1 = null;
		ViewEntryCollection vec = null;
		ViewEntry ve = null;
		ViewEntry nextve = null;
		try{
			view1 = db.getView(viewName);
			view1.refresh();
			view1.setAutoUpdate(false);
			String hakulause = "";
			String tilauslistastring = "";
			if(hakusanat.size() > 0){
				for(String hakusana: hakusanat){
//					sb.append("\"" + hakusana + "\"" + ":");
					sb.append(hakusana + " ");
					break;
				}
				tilauslistastring = sb.toString();
				tilauslistastring = tilauslistastring.substring(0, tilauslistastring.length()-1);
				hakulause = "Form=\"Ovi\" & !@IsAvailable($Conflict) & " + tilauslistastring + "*=tilausid";
			}
//			System.out.println(hakulause);
//			view1.FTSearch(arg0, arg1);
			vec = view1.getAllEntries();
			System.out.println(vec.getCount());
			ve = vec.getFirstEntry();
			while(ve != null){
//				System.out.println(doc);
				if(ve.isDocument()){
					doc = ve.getDocument();
					Tietokantaolio tietokantaolio = Tietokantaoliovalinta.tietokantaoliovalinta(haettava_oliotyyppi, sovellus);
					tayta_dokumentin_tiedot(doc, tietokantaolio);
					tietokantaoliot.add(tietokantaolio);
				}
				
				nextve = vec.getNextEntry();
				ve.recycle();
				ve = nextve;
//				break;
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		Basics.incinerate(ve,nextve,vec,doc,next_doc,coll,view1,db);
		return tietokantaoliot;
	}

	//haetaan n‰kym‰st‰ kaikki dokumentit ja tehd‰‰n niist‰ valituntyyppisi‰ olioita
	public static List<Tietokantaolio> hae_kaikki_oliot_nakymasta_hakusanoilla(List<String> hakusanat, Interface_ENUMS haettava_oliotyyppi, String viewName, String sovellus){
		Vector<Tietokantaolio> tietokantaoliot = new Vector<Tietokantaolio>();
		Database db = hae_tietokanta(sovellus);
		try{
			View view1 = db.getView(viewName);
			view1.refresh();
			view1.setAutoUpdate(false);
			for(String hakusana: hakusanat){
				ViewEntryCollection vec = view1.getAllEntriesByKey(hakusana, true);
				ViewEntry ve = vec.getFirstEntry();
				ViewEntry nextve = null;
				while(ve != null){
					if(ve.isDocument()){
						Document doc = ve.getDocument();
						
						Tietokantaolio tietokantaolio = Tietokantaoliovalinta.tietokantaoliovalinta(haettava_oliotyyppi, sovellus);
						tayta_dokumentin_tiedot(doc, tietokantaolio);
						tietokantaoliot.add(tietokantaolio);
						
						doc.recycle();
					}
					nextve = vec.getNextEntry(ve);
					ve.recycle();
					ve = null;
					ve = nextve;
				}
				Basics.incinerate(vec);
			}
			Basics.incinerate(view1, db);
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return tietokantaoliot;
	}
	
	public static String hae_palvelimen_polku(){
		Basics b = new Basics();
		Database db = b.getDatabase();
		try {
			View asetuksetByAvain = db.getView("AsetuksetByAvain");
			Document doc = asetuksetByAvain.getDocumentByKey("Palvelimen polku", true);
			if(doc != null){
				return doc.getItemValueString("arvo");
			}
			Basics.incinerate(doc, asetuksetByAvain, db);
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return "";
	}
	
	public static String hae_palvelimen_nimi(){
		Basics b = new Basics();
		Database db = b.getDatabase();
		try {
			View asetuksetByAvain = db.getView("AsetuksetByAvain");
			Document doc = asetuksetByAvain.getDocumentByKey("Palvelimen nimi", true);
			if(doc != null){
				return doc.getItemValueString("arvo");
			}
			Basics.incinerate(doc, asetuksetByAvain, db);
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return "";
	}

	//haetaan n‰kym‰st‰ kaikki dokumentit ja tehd‰‰n niist‰ valituntyyppisi‰ olioita
	public static List<Tietokantaolio> hae_kaikki_oliot_nakymasta_hakusanalla(String hakusana, Interface_ENUMS haettava_oliotyyppi, String viewName, String sovellus){
		Vector<Tietokantaolio> tietokantaoliot = new Vector<Tietokantaolio>();
		Database db = hae_tietokanta(sovellus);
		try{
			View view1 = db.getView(viewName);
			view1.refresh();
			view1.setAutoUpdate(false);
			ViewEntryCollection vec = view1.getAllEntriesByKey(hakusana, true);
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextve = null;
			while(ve != null){
				if(ve.isDocument()){
					Document doc = ve.getDocument();
					
					Tietokantaolio tietokantaolio = Tietokantaoliovalinta.tietokantaoliovalinta(haettava_oliotyyppi, sovellus);
					tayta_dokumentin_tiedot(doc, tietokantaolio);
					tietokantaoliot.add(tietokantaolio);
					
					doc.recycle();
				}
				nextve = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}
			Basics.incinerate(vec, view1, db);
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return tietokantaoliot;
	}

	//haetaan n‰kym‰st‰ olio hakusanalla, hakukohteena on n‰kym‰n sortattu kentt‰
//	public static Tietokantaolio hae_olio_nakymasta_hakusanalla(String hakusana, Interface_ENUMS haettava_oliotyyppi, String viewName){
//		return hae_olio_nakymasta_hakusanalla(hakusana, haettava_oliotyyppi, viewName, "");
//	}

	//haetaan n‰kym‰st‰ olio hakusanalla, hakukohteena on n‰kym‰n sortattu kentt‰
	public static Tietokantaolio hae_olio_nakymasta_hakusanalla(String hakusana, Interface_ENUMS haettava_oliotyyppi, String viewName, String sovellus){
		Tietokantaolio tietokantaolio = null;
		Database db = hae_tietokanta(sovellus);
		try{
			View view1 = db.getView(viewName);
			view1.refresh();
			view1.setAutoUpdate(false);
			Document doc = view1.getDocumentByKey(hakusana, true);
			if(doc != null){
				tietokantaolio = Tietokantaoliovalinta.tietokantaoliovalinta(haettava_oliotyyppi, sovellus);
				tayta_dokumentin_tiedot(doc, tietokantaolio);
				
				doc.recycle();
			}
			Basics.incinerate(view1, db);
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return tietokantaolio;
	}

	//haetaan n‰kym‰st‰ kaikki dokumentit ja tehd‰‰n niist‰ valituntyyppisi‰ olioita
	public static List<Tietokantaolio> hae_kaikki_oliot_nakymasta_isantaolion_formidn_perusteella(Tietokantaolio isantaolio, Interface_ENUMS haettava_oliotyyppi, String viewName, String sovellus){
		Vector<Tietokantaolio> tietokantaoliot = new Vector<Tietokantaolio>();
		Database db = hae_tietokanta(sovellus);
		try{
			View view1 = db.getView(viewName);
			view1.refresh();
			view1.setAutoUpdate(false);
			ViewEntryCollection vec = view1.getAllEntriesByKey(isantaolio.getFormID(), true);
			log(viewName + " - " + isantaolio.getFormID() + " - " + vec.getCount());
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextve = null;
			while(ve != null){
				if(ve.isDocument()){
					Document doc = ve.getDocument();
					
					Tietokantaolio tietokantaolio = Tietokantaoliovalinta.tietokantaoliovalinta(haettava_oliotyyppi, sovellus);
					tayta_dokumentin_tiedot(doc, tietokantaolio);
					tietokantaoliot.add(tietokantaolio);
					
					doc.recycle();
				}
				nextve = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}
			Basics.incinerate(vec, view1, db);
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return tietokantaoliot;
	}

//	public static List<Tietokantaolio> hae_kaikki_oliot_nakymasta(Interface_ENUMS oliotyyppi, String viewName){
//		return hae_kaikki_oliot_nakymasta(oliotyyppi, viewName, "");
//	}
	
	public static List<Tietokantaolio> hae_kaikki_oliot_nakymasta(Interface_ENUMS oliotyyppi, String viewName, String sovellus){
		List<Tietokantaolio> kaikki_projektit = new Vector<Tietokantaolio>();
		Database db = hae_tietokanta(sovellus);
		try{
			View view1 = db.getView(viewName);
			view1.refresh();
			view1.setAutoUpdate(false);
			ViewEntryCollection vec = view1.getAllEntries();
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextve = null;
			while(ve != null){
				if(ve.isDocument()){
					Document doc = ve.getDocument();
					
					Tietokantaolio tietokantaolio = Tietokantaoliovalinta.tietokantaoliovalinta(oliotyyppi, sovellus);
					tayta_dokumentin_tiedot(doc, tietokantaolio);
					log("t‰ytet‰‰n kaikki tiedot: " + tietokantaolio.getOliotyyppi().toString());
//					tietokantaolio.tayta_kaikki_tiedot(db);
					kaikki_projektit.add(tietokantaolio);
					
				}
				nextve = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}
			Basics.incinerate(view1, db);
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return kaikki_projektit;
	}

	//haetaan dokumentteja n‰kym‰st‰ valitulla hakusanalla. Haku kohdistuu valittuun kentt‰‰n
	public static List<Tietokantaolio> tietokantaoliohaku_nakymasta(Interface_ENUMS oliotyyppi, String viewName, String hakusana, String kohdekentta, String sovellus){
		List<Tietokantaolio> haetut_oliot = new Vector<Tietokantaolio>();
		Database db = hae_tietokanta(sovellus);
		try{
			View view1 = db.getView(viewName);
			view1.refresh();
			view1.setAutoUpdate(false);
			ViewEntryCollection vec = view1.getAllEntries();
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextve = null;
			while(ve != null){
				if(ve.isDocument()){
					Document doc = ve.getDocument();
					
					Tietokantaolio tietokantaolio = Tietokantaoliovalinta.tietokantaoliovalinta(oliotyyppi, sovellus);
					tayta_dokumentin_tiedot(doc, tietokantaolio);
					tietokantaolio.tayta_kaikki_tiedot(db);
					if(tietokantaolio.getDokumentin_kentat().get(kohdekentta).getStringValue().toLowerCase().contains(hakusana.toLowerCase())){
						haetut_oliot.add(tietokantaolio);
					}
					
					doc.recycle();
				}
				nextve = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}
			Basics.incinerate(view1, db);
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return haetut_oliot;
	}
	
	public static HashMap<String, String> luo_nakymasta_formid_UNID_map(String viewName, Tietokantaolio esimerkkiolio){
		HashMap<String, String> map = new HashMap<String, String>();
		Database db = hae_tietokanta(esimerkkiolio.getSovellus());
		try{
			View view1 = db.getView(viewName);
			view1.refresh();
			view1.setAutoUpdate(false);
			ViewEntryCollection vec = view1.getAllEntries();
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextve = null;
			while(ve != null){
				if(ve.isDocument()){
					Document doc = ve.getDocument();
					String formID = doc.getItemValueString(esimerkkiolio.getFormID_kentta());
					map.put(formID, doc.getUniversalID());
				}
				nextve = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}
			Basics.incinerate(vec, view1, db);
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return map;
	}

	//haetaan dokumentteja n‰kym‰st‰ valitulla hakusanalla. Haku kohdistuu tekstikenttiin
	public static List<Tietokantaolio> tietokantaoliohaku_nakymasta_laaja(TIETOKANTALUOKKA oliotyyppi, String viewName, String hakusana, String sovellus){
		List<Tietokantaolio> kaikki_projektit = new Vector<Tietokantaolio>();
		Database db = hae_tietokanta(sovellus);
		try{
			View view1 = db.getView(viewName);
			view1.refresh();
			view1.setAutoUpdate(false);
			ViewEntryCollection vec = view1.getAllEntries();
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextve = null;
			while(ve != null){
				if(ve.isDocument()){
					Document doc = ve.getDocument();
					
					Tietokantaolio tietokantaolio = Tietokantaoliovalinta.tietokantaoliovalinta(oliotyyppi, sovellus);
					tayta_dokumentin_tiedot(doc, tietokantaolio);
					tietokantaolio.tayta_kaikki_tiedot(db);
					boolean nayta = false;
					for(String tekstikentta: tietokantaolio.getFormin_kentat_STRING()){
						if(tietokantaolio.getDokumentin_kentat().get(tekstikentta).getStringValue().toLowerCase().contains(hakusana.toLowerCase())){
							nayta = true;
						}
					}
					if(nayta){
						kaikki_projektit.add(tietokantaolio);
					}
					
					doc.recycle();
				}
				nextve = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}
			Basics.incinerate(view1, db);
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return kaikki_projektit;
	}

	//apufunktio, jolla haetaan dokumentin kent‰st‰ date-arvo
	private static Calendar KenttatoCalendar(Document doc, String kentta) {
		Calendar retcal = null; 
		try {
		    if (doc.hasItem(kentta)) {
			    if (doc.getFirstItem(kentta).getDateTimeValue()!=null) {
				    retcal = Calendar.getInstance(Locale.GERMAN);
				    retcal.setTime(doc.getFirstItem(kentta).getDateTimeValue().toJavaDate());
			    }
		    }
		} catch (NotesException e) {
			e.printStackTrace();
		}
		return retcal;
	}
	
	public static List<Tietokantaolio> hae_rekursiivisesti_taytetty_asetuslista(String avain, String sovellus){
		Database db = hae_tietokanta(sovellus);
		List<Tietokantaolio> list = new Vector<Tietokantaolio>();
		try{
			View view1 = db.getView("AsetuksetByAvain");
			view1.refresh();
			view1.setAutoUpdate(false);
			
			//haetaan asetukset rekursiivisesti
			list = aliasetushaku_nakymasta(db, view1, avain, sovellus);
			for(Tietokantaolio asetus: list){
				tayta_aliasetukset_rekursiivisesti(db, view1, asetus, avain, sovellus);
			}
			
			Basics.incinerate(view1, db);
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return list;
	}
	
	private static List<Tietokantaolio> aliasetushaku_nakymasta(Database db, View view1, String avain, String sovellus){
		List<Tietokantaolio> aliasetukset = new Vector<Tietokantaolio>();
		try{	
			Interface_ENUMS oliotyyppi = TIETOKANTALUOKKA_ASETUS.ASETUS;
			ViewEntryCollection vec = view1.getAllEntriesByKey(avain, true);
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextve = null;
			while(ve != null){
				if(ve.isDocument()){
					Document doc = ve.getDocument();
					
					Tietokantaolio tietokantaolio = Tietokantaoliovalinta.tietokantaoliovalinta(oliotyyppi, sovellus);
					tayta_dokumentin_tiedot(doc, tietokantaolio);
					tietokantaolio.tayta_kaikki_tiedot(db);
					if("".equals(tietokantaolio.getDokumentin_kentat().get("arvo").getStringValue())){
						tietokantaolio.getDokumentin_kentat().get("arvo").setStringValue("nimi puuttuu");
					}
					aliasetukset.add(tietokantaolio);
					
					doc.recycle();
				}
				nextve = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}
			vec.recycle();
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return aliasetukset;
	}
	
	private static void tayta_aliasetukset_rekursiivisesti(Database db, View view1, Tietokantaolio tietokantaolio, String asetuksen_paaryhma, String sovellus){
		try{
			log("arvo: " + tietokantaolio.getDokumentin_kentat().get("arvo").getStringValue());

			List<Tietokantaolio> aliasetukset = aliasetushaku_nakymasta(db, view1, tietokantaolio.getFormID(), sovellus);
			int lapikaytavia_asetuksia = aliasetukset.size();
			if(lapikaytavia_asetuksia > 0){
				List<Tietokantaolio> tyhja_lista = new Vector<Tietokantaolio>();
				tietokantaolio.getAsetus_sisalto().put(asetuksen_paaryhma, tyhja_lista);
			}
			while(lapikaytavia_asetuksia > 0){
				Tietokantaolio aliasetus = aliasetukset.get(lapikaytavia_asetuksia - 1);
				tayta_aliasetukset_rekursiivisesti(db, view1, aliasetus, asetuksen_paaryhma, sovellus);
				tietokantaolio.getAsetus_sisalto().get(asetuksen_paaryhma).add(aliasetus);
				lapikaytavia_asetuksia--;
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		log("lista: " + tietokantaolio.getAsetus_sisalto().get(asetuksen_paaryhma));
	}
	

	//lokikirjoitusfunktio
	private static void log(String msg){
//			System.out.println(TietokantaKasittely.class.getName() + ": " + msg);
	}
}
