package fi.edux;

import java.io.IOException;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import javax.faces.context.FacesContext;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.lowagie.text.PageSize;

import testipackage.Ovi2;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.Session;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.TietokantaluokatVarastohallinta;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.edux.Testiovet.Testiovidata;
import fi.sentatel.notesorm.*;
import fi.sentatel.notesorm.TietokantaKasittely.TIETOKANTALUOKKA_ASETUS;

public class Edux implements Serializable {
	private static final long serialVersionUID = 1L;
	 
	/////////////////////////////
	//MUUTTUJIEN Mï¿½ï¿½RITTELY ALKAA
	/////////////////////////////
 
	private Kuormitusseuranta kuormitusseuranta;
	private Tuotannon_seuranta tuotannon_seuranta;
	private Liitehallinta liitehallinta;
	private Liitehallinta_bestglass liitehallinta_bestglass;
	private Sarjoituksen_hallinta sarjoituksen_hallinta;
	private Kapasiteettihallinta kapasiteettihallinta;
	private Asetushallinta asetushallinta;
	private Asetukset_lasirakenteet asetushallinta_lasirakenteet;
	private Keha_asetukset keha_asetushallinta;
	private Esikatselu esikatselu;
	private Myyntiraportti myyntiraportti;

	public Myyntiraportti getMyyntiraportti() {
		if(myyntiraportti == null){
			myyntiraportti = new Myyntiraportti();
		}
		return myyntiraportti;
	}

	public void setMyyntiraportti(Myyntiraportti myyntiraportti) {
		this.myyntiraportti = myyntiraportti;
	}

	public Esikatselu getEsikatselu() {
		if(esikatselu == null){
			esikatselu = new Esikatselu();
		}
		return esikatselu;
	}

	public void setEsikatselu(Esikatselu esikatselu) {
		this.esikatselu = esikatselu;
	}

	public Asetukset_lasirakenteet getAsetushallinta_lasirakenteet() {
		if(asetushallinta_lasirakenteet == null){
			asetushallinta_lasirakenteet = new Asetukset_lasirakenteet();
		}
		return asetushallinta_lasirakenteet;
	}

	public void setAsetushallinta_lasirakenteet(
			Asetukset_lasirakenteet asetushallinta_lasirakenteet) {
		this.asetushallinta_lasirakenteet = asetushallinta_lasirakenteet;
	}

	public Keha_asetukset getKeha_asetushallinta() {
		if(keha_asetushallinta == null){
			keha_asetushallinta = new Keha_asetukset();
		}
		return keha_asetushallinta;
	}

	public void setKeha_asetushallinta(Keha_asetukset keha_asetushallinta) {
		this.keha_asetushallinta = keha_asetushallinta;
	}

	public Asetushallinta getAsetushallinta() {
		if(asetushallinta == null){
			asetushallinta = new Asetushallinta();
		}
		return asetushallinta;
	}

	public void setAsetushallinta(Asetushallinta asetushallinta) {
		this.asetushallinta = asetushallinta;
	}

	public Kapasiteettihallinta getKapasiteettihallinta() {
		if(kapasiteettihallinta == null){
			kapasiteettihallinta = new Kapasiteettihallinta();
		}
		return kapasiteettihallinta;
	}

	public void setKapasiteettihallinta(Kapasiteettihallinta kapasiteettihallinta) {
		this.kapasiteettihallinta = kapasiteettihallinta;
	}

	public Sarjoituksen_hallinta getSarjoituksen_hallinta() {
		if(sarjoituksen_hallinta == null){
			sarjoituksen_hallinta = new Sarjoituksen_hallinta();
		}
		return sarjoituksen_hallinta;
	}

	public void setSarjoituksen_hallinta(Sarjoituksen_hallinta sarjoituksen_hallinta) {
		this.sarjoituksen_hallinta = sarjoituksen_hallinta;
	}

	public Liitehallinta getLiitehallinta() {
		if(liitehallinta == null){
			liitehallinta = new Liitehallinta();
		}
		return liitehallinta;
	}

	public void setLiitehallinta(Liitehallinta liitehallinta) {
		this.liitehallinta = liitehallinta;
	}

	public Liitehallinta_bestglass getLiitehallinta_bestglass() {
		if(liitehallinta_bestglass == null){
			liitehallinta_bestglass = new Liitehallinta_bestglass();
		}
		return liitehallinta_bestglass;
	}

	public void setLiitehallinta_bestglass(
			Liitehallinta_bestglass liitehallinta_bestglass) {
		this.liitehallinta_bestglass = liitehallinta_bestglass;
	}

	public Tuotannon_seuranta getTuotannon_seuranta() {
		if(tuotannon_seuranta == null){
			tuotannon_seuranta = new Tuotannon_seuranta();
		}
		return tuotannon_seuranta;
	}

	public void setTuotannon_seuranta(Tuotannon_seuranta tuotannon_seuranta) {
		this.tuotannon_seuranta = tuotannon_seuranta;
	}

	public Kuormitusseuranta getKuormitusseuranta() {
		if(kuormitusseuranta == null){
			kuormitusseuranta = new Kuormitusseuranta();
		}
		return kuormitusseuranta;
	}

	public void setKuormitusseuranta(Kuormitusseuranta kuormitusseuranta) {
		this.kuormitusseuranta = kuormitusseuranta;
	}

	
	///////////////////////////////
	//MUUTTUJIEN Mï¿½ï¿½RITTELY PÃ¤Ã¤TTYY
	///////////////////////////////

	///////////////////////////////
	// FUNKTIOIDEN MÃ¤Ã¤RITTELY ALKAA
	///////////////////////////////
	
	public void clear_UI(){
		this.setKuormitusseuranta(null);
		this.setLiitehallinta(null);
		this.setTuotannon_seuranta(null);
		this.setSarjoituksen_hallinta(null);
		this.setKapasiteettihallinta(null);
		this.setAsetushallinta(null);
		this.setKeha_asetushallinta(null);
		this.setAsetushallinta_lasirakenteet(null);
		this.setEsikatselu(null);
		this.setMyyntiraportti(null);
		this.setLiitehallinta_bestglass(null);
	}
	


	
	public static String paneeliovi(){
		return "paneeliovi";
	}
	
	public static String ulko_ovi(){
		return "ulko-ovi";
	}
	
	public static String parvekeovi(){
		return "parvekeovi";
	}
	
	public static String sisaovi(){
		return "sisÃ¤ovi";
	}

	public String hae_kayttajanimi(){
		return TietokantaKasittely.hae_kayttajanimi_effective();
	}

	public List<String> hae_kaytto_oikeudet_tuotannon_ohjaus(){
		return TietokantaKasittely.hae_kaytto_oikeustasot();
	}
	
	////////////////////////////////
	//FUNKTIOIDEN MÃ¤Ã¤RITTELY PÃ„Ã„TTYY
	////////////////////////////////

	//////////////////////////////////
	//ENUMEROINTIEN HAKUFUNKTIOT ALKAA
	//////////////////////////////////
	
	public static Interface_ENUMS ovi_ENUM(){
		return TIETOKANTALUOKKA.OVI;
	}
	
	public static Interface_ENUMS tilaussarja_ENUM(){
		return TIETOKANTALUOKKA.TILAUSSARJA;
	}

//	public static void tee_saldovahennykset(){
//		Database db = null;
//		View view = null;
//		View view4 = null;
//		Document doc = null;
//		ViewEntry ve = null;
//		ViewEntry next_ve = null;
//		ViewEntryCollection vec = null;
//		Basics basics = new Basics();
//		try{
//			List<Tietokantaolio> maalien_koodit = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.MAALIEN_KOODIT, TietokantaluokatVarastohallinta.VIEW_MAALIEN_KOODIT, TietokantaluokatVarastohallinta.VARASTOHALLINTA);
//			db = basics.getSession().getDatabase("", "varastohallinta.nsf");
//			view = db.getView("VarastoartikkelitByTuotekoodit");
//			view4 = db.getView("saldovahennykset");
//			view4.refresh();
//			view4.setAutoUpdate(false);
//			HashMap<String,Double> vahennettavat_koodit = TietokantaKasittelyCustom.vahennettavat_koodit(view4, doc, ve, next_ve, vec, maalien_koodit);
//			db = basics.getSession().getDatabase("", "varastohallinta.nsf");
//			view = db.getView("VarastoartikkelitByTuotekoodit");
//			TietokantaKasittelyCustom.tee_saldovahennykset(vahennettavat_koodit, view, doc);
//		}
//		catch(Exception e){
//			e.printStackTrace();
//		}
//		Basics.incinerate(doc, ve, next_ve, vec, view, view4, db);
//	}
	 
	public static boolean tee_varastosiirto(){
		Basics basics = new Basics();
		View view1 = null;
		Database db = null;
		Document varastosiirtodoc = null;
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");
		try{
			if(!basics.getDatabase().getFilePath().contains("template")){
				Session session = basics.getSession();
				db = basics.getSession().getDatabase("", "varastohallinta.nsf");
				view1 = db.getView("varastosiirto_tehty_viimeksi");
				varastosiirtodoc = view1.getFirstDocument();
				Calendar kuusi_tuntia_sitten = Calendar.getInstance();
				kuusi_tuntia_sitten.add(Calendar.HOUR_OF_DAY, -1);
				if(varastosiirtodoc != null){
					Calendar cal = Apufunktiot.KenttatoCalendar2(varastosiirtodoc, "muokattu");
					if(cal != null){
						boolean aikaa_kulunut_yli_kuusi_tuntia = cal.getTime().before(kuusi_tuntia_sitten.getTime());
//						System.out.println("aikaa_kulunut_yli_kuusi_tuntia: " + aikaa_kulunut_yli_kuusi_tuntia);
//						System.out.println(sdf.format(kuusi_tuntia_sitten.getTime()));
//						System.out.println(sdf.format(cal.getTime()));
						if(aikaa_kulunut_yli_kuusi_tuntia){
							varastosiirtodoc.replaceItemValue("muokattu", session.createDateTime(Calendar.getInstance().getTime()));
							varastosiirtodoc.save();
							return true;
						}
					}
					else{
						varastosiirtodoc.replaceItemValue("muokattu", session.createDateTime(Calendar.getInstance().getTime()));
						varastosiirtodoc.save();
						return true;
					}
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		Basics.incinerate(varastosiirtodoc,view1,db);
		return false;
	}
	
	public static String hae_oviid_viivakoodilla(String viivakoodi){
		String oviid = null;
		Basics basics = new Basics();
		Database db = null;
		View view = null;
		Document doc = null;
		try{
			db = basics.getSession().getDatabase("", "edux/ovihallinta.nsf");
			view = db.getView("(ovetbyViivakoodi)");
//			System.out.println("viivakoodi: " + viivakoodi);
			if(!"".equals(viivakoodi)){
				doc = view.getDocumentByKey(viivakoodi,true);
				//				System.out.println("viivakoodi: " + viivakoodi);
//				System.out.println("doc: " + doc);
				if(doc != null){
					return doc.getItemValueString("oviid");
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		Basics.incinerate(doc,view,db);
		return oviid;
	}
	
	public static List<String> varastosiirto_test(String oviid){
		List<String> result = new Vector<String>();
		View view = null;
		Document doc = null;
		ViewEntry ve = null;
		ViewEntry next_ve = null;
		ViewEntryCollection vec = null;
		View view1 = null;
		Document varastosiirtodoc = null;
		try{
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
			
			List<Tietokantaolio> tilaussarjat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA, "TilaussarjatByTilaussarjaID", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			
			
			List<Tietokantaolio> varastoartikkelit = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.VARASTOARTIKKELI, TietokantaluokatVarastohallinta.VIEW_VARASTOARTIKKELIT_BY_TUOTERYHMA, TietokantaluokatVarastohallinta.VARASTOHALLINTA);
			HashMap<String,Tietokantaolio> varastoartikkelimap = new HashMap<String,Tietokantaolio>();
			for(Tietokantaolio varastoartikkeli: varastoartikkelit){
				String tuotekoodi = varastoartikkeli.getDokumentin_kentat().get("tuotekoodi").getStringValue();
				varastoartikkelimap.put(tuotekoodi, varastoartikkeli);
			}

			HashMap<String, Double> maaratbyoviid = new HashMap<String, Double>();
			maaratbyoviid.put(oviid, 1.0);
			

			Set<String> sallitut_oviidt = new HashSet<String>();
			sallitut_oviidt.addAll(maaratbyoviid.keySet());
			List<Tietokantaolio> tilaukset = TietokantaKasittelyCustom.hae_tilaus_by_oviid(sallitut_oviidt);

			List<Ovi2> kaikki_ovet = Apufunktiot.tayta_kaikki_ovet2(tilaussarjat, yksikkomap, varastoartikkelimap, tilaukset, sallitut_oviidt, maalien_varastokoodit);

			HashMap<String,HashMap<String,Double>> vk = TietokantaKasittelyCustom.vahennettavat_koodit3(null, kaikki_ovet,varastoartikkelimap);
			for(String key: vk.keySet()){
				HashMap<String,Double> vahennettavat_koodit = vk.get(key);
				for(String koodi: vahennettavat_koodit.keySet()){
					int maara = (int)(double)(vahennettavat_koodit.get(koodi));
					Tietokantaolio varastoartikkeli = varastoartikkelimap.get(koodi);
					if(varastoartikkeli != null){
						String tuotenimi = varastoartikkeli.getDokumentin_kentat().get("tuotenimi").getStringValue();
						result.add(maara + " kpl: " + tuotenimi + " (" + koodi + ")");
					}
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		Basics.incinerate(doc, varastosiirtodoc, ve, next_ve, vec, view, view1);
		return result;
	}
	
//	public static void nollaa_varastosaldot(){
//		List<Tietokantaolio> varastoartikkelit = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.VARASTOARTIKKELI, TietokantaluokatVarastohallinta.VIEW_VARASTOARTIKKELIT_BY_TUOTERYHMA, TietokantaluokatVarastohallinta.VARASTOHALLINTA);
//		for(Tietokantaolio varastoartikkeli: varastoartikkelit){
//			double laske_saldomuutos
//			varastoartikkeli.getDokumentin_kentat().get("").setDoubleValue(0);
//		}
//	}
	
	public static void varastosiirto_test(){
		Edux.varastosiirto(true);
	}
	
	public static void varastosiirto(){
		Edux.varastosiirto(false);
	}
	
	public static void varastosiirto(boolean testmode){
		try{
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
			
			List<Tietokantaolio> tilaussarjat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA, "TilaussarjatByTilaussarjaID", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			List<Tietokantaolio> varastoartikkelit = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.VARASTOARTIKKELI, TietokantaluokatVarastohallinta.VIEW_VARASTOARTIKKELIT_BY_TUOTERYHMA, TietokantaluokatVarastohallinta.VARASTOHALLINTA);
			HashMap<String,Tietokantaolio> varastoartikkelimap = new HashMap<String,Tietokantaolio>();
			for(Tietokantaolio varastoartikkeli: varastoartikkelit){
				String tuotekoodi = varastoartikkeli.getDokumentin_kentat().get("tuotekoodi").getStringValue();
				varastoartikkelimap.put(tuotekoodi, varastoartikkeli);
			}
			HashMap<String, HashMap<String, Double>> maaratbyoviid_by_tyopisteid = new HashMap<String, HashMap<String, Double>>();
			
			// Tiivistetään saldovähennykset
			List<Tietokantaolio> saldovahennykset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.SALDOVAHENNYS, TietokantaluokatVarastohallinta.VIEW_SALDOVAHENNYKSET, TietokantaluokatVarastohallinta.VARASTOHALLINTA);
			
			HashMap<String,List<Tietokantaolio>> saldovahennykset_by_oviid = new HashMap<String,List<Tietokantaolio>>();
			Set<String> sallitut_oviidt = new HashSet<String>();
			for(Tietokantaolio saldovahennys: saldovahennykset){
				String tyopisteid = saldovahennys.getDokumentin_kentat().get("tyopisteid").getStringValue();
				//kokoonpanon työpisteid
//				tyopisteid = "3E2A79F83412980EC22588590027119C";
				if(!"".equals(tyopisteid)){
					HashMap<String, Double> maaratbyoviid = maaratbyoviid_by_tyopisteid.get(tyopisteid);
					if(maaratbyoviid == null){
						maaratbyoviid = new HashMap<String,Double>();
					}
					String oviid = saldovahennys.getDokumentin_kentat().get("oviid").getStringValue();
					double maara = saldovahennys.getDokumentin_kentat().get("maara").getDoubleValue();
					Double vanha_maara = maaratbyoviid.get(oviid);
					if (vanha_maara == null) {
						vanha_maara = 0.0;
					} 
					maaratbyoviid.put(oviid, vanha_maara + maara);
					if(!testmode){
//						saldovahennys.setForm("saldovahennys2");
						saldovahennys.getDokumentin_kentat().get("vahennetty").setDateValue(Calendar.getInstance().getTime());
//						saldovahennys.poista_kaikki_tiedot();
						saldovahennys.tallenna_kaikki_tiedot();
					}
					maaratbyoviid_by_tyopisteid.put(tyopisteid, maaratbyoviid);
					sallitut_oviidt.add(oviid);
					
					List<Tietokantaolio> oven_saldovahennykset = saldovahennykset_by_oviid.get(oviid);
					if(oven_saldovahennykset == null){
						oven_saldovahennykset = new Vector<Tietokantaolio>();
					}
					oven_saldovahennykset.add(saldovahennys);
					saldovahennykset_by_oviid.put(oviid, oven_saldovahennykset);
				}
			}
			
			List<Tietokantaolio> tilaukset = TietokantaKasittelyCustom.hae_tilaus_by_oviid(sallitut_oviidt);
//			System.out.println(saldovahennykset_by_oviid.size());
			for(String tyopisteid: maaratbyoviid_by_tyopisteid.keySet()){
				List<Ovi2> kaikki_ovet = Apufunktiot.tayta_kaikki_ovet2(tilaussarjat, yksikkomap, varastoartikkelimap, tilaukset, sallitut_oviidt, maalien_varastokoodit);

				HashMap<String,HashMap<String,Double>> vahennettavat_koodit = TietokantaKasittelyCustom.vahennettavat_koodit3(saldovahennykset_by_oviid, kaikki_ovet, varastoartikkelimap);
////				System.out.println("vahennettavat_koodit: " + vahennettavat_koodit);
				TietokantaKasittelyCustom.tee_saldovahennykset(kaikki_ovet,testmode,tyopisteid, vahennettavat_koodit, varastoartikkelimap);		
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}

	public void tallenna_json(){
		try {
			String json = "{ \"name\": \"Baeldung\", \"java\": true }";
			JsonObject jsonObject = new JsonParser().parse(json).getAsJsonObject();
			

			String fileName = "test.json";
			FacesContext fc = FacesContext.getCurrentInstance();
			HttpServletResponse pageResponse = (HttpServletResponse) fc.getExternalContext().getResponse();
			ServletOutputStream pageOutput = pageResponse.getOutputStream();
			pageResponse.setContentType("application/x-ms-excel");
			pageResponse.setHeader("Cache-Control", "no-cache");
			pageResponse.setHeader("Content-Disposition","inline; filename=" + fileName);
			pageOutput.write(jsonObject.toString().getBytes());
//			wb.write(pageOutput);
			pageOutput.flush();
			fc.responseComplete();
			pageOutput.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	public void viivakoodituplien_haku(){
		TietokantaKasittelyCustom.tuplaviivakooditarkistus();
	}
	
	public List<Testiovidata> luo_testiovet_varastohallinnan_testausta_varten(){
		return Testiovet.luo_testiovet_varastohallinnan_testausta_varten();
	}
	
	////////////////////////////////////
	//ENUMEROINTIEN HAKUFUNKTIOT Pï¿½ï¿½TTYY
	////////////////////////////////////
	
	public static void log(String msg){
//		System.out.println(Edux.class.getName() + ": " + msg);
	}
}
