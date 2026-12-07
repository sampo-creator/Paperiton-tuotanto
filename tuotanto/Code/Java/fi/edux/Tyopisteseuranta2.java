package fi.edux;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.TreeMap;
import java.util.Vector;
import javax.faces.context.FacesContext;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.NotesException;
import lotus.domino.Session;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;

public class Tyopisteseuranta2 implements Serializable {
	private static final long serialVersionUID = 1L;
	private TreeMap<String, TreeMap<String, Seurantaviikko>> viikot;
	private Vector<String> otsikot;
	private String filter;
	private Vector<String> filters;
	private String mode;
	private String naytakk;
	private String naytapv;
	private String naytaalkuperainen;
	private Calendar alku;
	private String tyopisteryhma;

	public String getTyopisteryhma() {
		return tyopisteryhma;
	}

	public void setTyopisteryhma(String tyopisteryhma) {
		this.tyopisteryhma = tyopisteryhma;
	}

	public Tyopisteseuranta2() {
		// TODO Auto-generated constructor stub
//		alusta();
	}

	public void excel() {
		// Basics.raportti_exceliin("Tuotannon_kuormitus", getViikot(),
		// getOtsikot());
	}

//	public void tulosta_raportti(){
//		try {
//			Tuotannonohjaus to = (Tuotannonohjaus) FacesContext
//			.getCurrentInstance().getApplication()
//			.getVariableResolver().resolveVariable(
//					FacesContext.getCurrentInstance(), "To");
//			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
//
//			Calendar cal = Calendar.getInstance();
//			cal.add(Calendar.DATE, -2);
//			HashMap<String,Raportointirivi> raportti = this.muodosta_raportti2(cal);
//			Liite_tyopisteraportti_EXCEL.tulosta(raportti,to,sdf.format(cal.getTime()));
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//	}
//	
//	public void valitse_tyopisteryhma(String ryhma) {
//		this.setTyopisteryhma(ryhma);
//		this.getFilters().clear();
//		try {
//			Tuotannonohjaus to = (Tuotannonohjaus) FacesContext
//			.getCurrentInstance().getApplication()
//			.getVariableResolver().resolveVariable(
//					FacesContext.getCurrentInstance(), "To");
//			for (Tyopiste tp : to.getTyopisteet().values()) {
//				if (ryhma.equals(tp.getRyhma())) {
//					this.lisaasuodatus(tp.getNimi());
//				}
//			}
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//	}
//
//	public void alusta() {
//		try {
//
//			HashMap<String, Tavoite> vakiotavoitemap = Tavoitteet
//					.getTavoitemap();
//			HashMap<String, Tavoite> poikkeustavoitemap = Tavoitteet
//					.hae_poikkeustavoitteet();
//
//			viikot = new TreeMap<String, TreeMap<String, Seurantaviikko>>();
//			otsikot = new Vector<String>();
//			SimpleDateFormat sdfDate2 = new SimpleDateFormat("yyyyww");
//			SimpleDateFormat sdfDate1 = new SimpleDateFormat("dd.MM.yyyy");
//
//			List<Calendar> paivat = new Vector<Calendar>();
//			if (alku == null) {
//				alku = Calendar.getInstance();
//				alku.set(Calendar.HOUR_OF_DAY, 0);
//				alku.set(Calendar.MINUTE, 0);
//				alku.set(Calendar.SECOND, 0);
//				alku.set(Calendar.MILLISECOND, 0);
//
//				int day_offset = 0;
//				if (alku.get(Calendar.DAY_OF_WEEK) == Calendar.MONDAY) {
//					day_offset = 1;
//				}
//				if (alku.get(Calendar.DAY_OF_WEEK) == Calendar.TUESDAY) {
//					day_offset = 2;
//				}
//				if (alku.get(Calendar.DAY_OF_WEEK) == Calendar.WEDNESDAY) {
//					day_offset = 3;
//				}
//				if (alku.get(Calendar.DAY_OF_WEEK) == Calendar.THURSDAY) {
//					day_offset = 4;
//				}
//				if (alku.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY) {
//					day_offset = 5;
//				}
//				for (int i = 0; i < day_offset; ++i) {
//					Calendar cal2 = Calendar.getInstance();
//					cal2.add(Calendar.HOUR, -24 * i);
//					paivat.add(cal2);
//				}
//			}
//
//			String alkuvko = sdfDate2.format(alku.getTime());
//
//			Tuotannonohjaus to = (Tuotannonohjaus) FacesContext
//					.getCurrentInstance().getApplication()
//					.getVariableResolver().resolveVariable(
//							FacesContext.getCurrentInstance(), "To");
//
////			this.tallenna_raporttitietokantaan(to, poikkeustavoitemap,
////					vakiotavoitemap);
//			for (Calendar pvm : paivat) {
//				HashMap<String, Raportointirivi> raportti = this
//						.muodosta_raportti(to, pvm, poikkeustavoitemap,
//								vakiotavoitemap);
//				for (String tyopisteid : raportti.keySet()) {
//					Raportointirivi rr = raportti.get(tyopisteid);
//
//					String aika = "xx";
//					if (pvm.get(Calendar.DAY_OF_WEEK) == Calendar.MONDAY) {
//						aika = "1. Maanantai";
//					}
//					if (pvm.get(Calendar.DAY_OF_WEEK) == Calendar.TUESDAY) {
//						aika = "2. Tiistai";
//					}
//					if (pvm.get(Calendar.DAY_OF_WEEK) == Calendar.WEDNESDAY) {
//						aika = "3. Keskiviikko";
//					}
//					if (pvm.get(Calendar.DAY_OF_WEEK) == Calendar.THURSDAY) {
//						aika = "4. Torstai";
//					}
//					if (pvm.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY) {
//						aika = "5. Perjantai";
//					}
//
//
//					for (Tyoinfo info : rr.getTyot()) {
//						lisaa(aika, rr.getTyopisteen_nimi(), info.getKpl(),
//								info.getTyonumero(), rr.getTavoite(), info
//										.getKpl());
//					}
//				}
//			}
//
//			// for (Solutyo element : to.getTyot()) {
//			// if (element.getVahvistettu()!=null && element.getKuitattu() !=
//			// null){
//			// if (alkuvko.equals(sdfDate2.format(element.getKuitattu()))){
//			// String aika = "xx";
//			// Calendar pvm = Calendar.getInstance();
//			// pvm.setTime(element.getKuitattu());
//			// if (pvm.get(Calendar.DAY_OF_WEEK)==Calendar.MONDAY) {
//			// aika ="1. Maanantai";
//			// }
//			// if (pvm.get(Calendar.DAY_OF_WEEK)==Calendar.TUESDAY) {
//			// aika ="2. Tiistai";
//			// }
//			// if (pvm.get(Calendar.DAY_OF_WEEK)==Calendar.WEDNESDAY) {
//			// aika ="3. Keskiviikko";
//			// }
//			// if (pvm.get(Calendar.DAY_OF_WEEK)==Calendar.THURSDAY) {
//			// aika ="4. Torstai";
//			// }
//			// if (pvm.get(Calendar.DAY_OF_WEEK)==Calendar.FRIDAY) {
//			// aika ="5. Perjantai";
//			// }
//			// double valmis = 0;
//			// if(element.getKuitattu() != null){
//			// valmis += element.getKpl();
//			// }
//			// String solu ="";
//			// String merkki = "";
//			// double tavoite = 0;
//			// Tavoite vakiotavoite =
//			// vakiotavoitemap.get(element.getTyopisteid());
//			// if(vakiotavoite != null){
//			// tavoite = vakiotavoite.getMaara();
//			// }
//			// Calendar cal1 = Calendar.getInstance();
//			// cal1.setTime(element.getKuitattu());
//			// String hakutunniste = Tavoitteet.date_to_string(cal1) +
//			// element.getTyopisteid();
//			// Tavoite poikkeustavoite = poikkeustavoitemap.get(hakutunniste);
//			// if(poikkeustavoite != null){
//			// tavoite = poikkeustavoite.getMaara();
//			// }
//			// if (to.getTyopisteet().containsKey(element.getTyopisteid())) {
//			// solu = to.getTyopisteet().get(element.getTyopisteid()).getNimi();
//			// }
//			// merkki = element.getOvinumero();
//			//						
//			//
//			//						
//			// lisaa(aika, solu, element.getKpl(), merkki,tavoite,valmis);
//			// }
//			//				
//			//					
//			// }
//			//				
//			// }
//			//			
//
//			if (otsikot != null) {
//				Collections.sort(otsikot);
//			}
//			jarjesta();
//
//		} catch (Exception e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}
//
//	}
//
//	public static void tallenna_raporttitietokantaan(Tuotannonohjaus to,
//			HashMap<String, Tavoite> poikkeustavoitemap,
//			HashMap<String, Tavoite> vakiotavoitemap) {
//		try {
//			
//			Calendar today_cal = Calendar.getInstance();
//			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
//			Basics basics = new Basics();
//			Session session = basics.getSession();
//			Database db = session.getDatabase("", "paivittaisraportointi.nsf");
//			View view1 = db.getView("paivittaisraportti");
//			List<Calendar> raporttipaivat = new Vector<Calendar>();
//			raporttipaivat.add(today_cal);
//			for (int i = 1; i < 2; ++i) {
//				Calendar yesterday_cal = Calendar.getInstance();
//				yesterday_cal.add(Calendar.HOUR, i * -24);
//				String eilinen = sdf.format(yesterday_cal.getTime());
//				int eilisen_raporttimaara = view1.getAllDocumentsByKey(eilinen,
//						true).getCount();
//				if (eilisen_raporttimaara < 1) {
//					raporttipaivat.add(yesterday_cal);
//				}
//				else{
//					Document sampledoc = view1.getAllDocumentsByKey(eilinen,true).getFirstDocument();
//					if(sampledoc != null){
//						Date last_modified = sampledoc.getLastModified().toJavaDate();
//						Calendar last_modified_cal = Calendar.getInstance();
//						last_modified_cal.setTime(last_modified);
//						if(last_modified_cal.get(Calendar.DATE) != today_cal.get(Calendar.DATE)){
//							raporttipaivat.add(yesterday_cal);
//						}
//						sampledoc.recycle();
//					}
//				}
//			}
//
//			ViewEntryCollection vec = null;
//			ViewEntry ve = null;
//			ViewEntry next_ve = null;
//			for (Calendar cal : raporttipaivat) {
//
//				HashMap<String, Raportointirivi> raportti = Tyopisteseuranta2
//						.muodosta_raportti(to, cal, poikkeustavoitemap,
//								vakiotavoitemap);
//
//				Raportointirivi hoylan_raporttirivi = Tuotannonohjaus_cacheton.hae_hoylan_raportti();
//				raportti.put(hoylan_raporttirivi.getTyopisteid(), hoylan_raporttirivi);
//				
//
//				// Tallennetaan raportti tietokantaan
//				vec = view1.getAllEntriesByKey(sdf.format(cal.getTime()));
//				ve = vec.getFirstEntry();
//				next_ve = null;
//				while (ve != null) {
//					if (ve.isDocument()) {
//						Document doc = ve.getDocument();
//						doc.removePermanently(true);
//					}
//					next_ve = vec.getNextEntry(ve);
//					ve.recycle();
//					ve = next_ve;
//				}
//				
//				for (String key : raportti.keySet()) {
//					Raportointirivi rr = raportti.get(key);
//					Document doc = db.createDocument();
//					doc.replaceItemValue("pvm", sdf.format(cal.getTime()));
//					doc.replaceItemValue("pvm2", session.createDateTime(cal
//							.getTime()));
//					doc.replaceItemValue("tyopisteen_nimi", rr
//							.getTyopisteen_nimi());
//					doc.replaceItemValue("tyopisteid", rr.getTyopisteid());
//					doc.replaceItemValue("kuitattu", (int) rr.getKuitattu());
//					doc.replaceItemValue("rastissa", (int) rr.getRastissa());
//					doc.replaceItemValue("tavoite", (int) rr.getTavoite());
//					doc.replaceItemValue("form", "raporttirivi");
//					doc.computeWithForm(false, false);
//					doc.save();
//					doc.recycle();
//				}
//			}
//			Basics.incinerate(ve, next_ve, vec, view1, db);
//
//		} catch (Exception e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}
//	}
//	
//	
//	private static List<Calendar> hae_vuoron_aloitus_ja_lopetusaika(Solutyo solutyo, Tuotannonohjaus to, Calendar bt, Calendar et){
//		Calendar begin_time = Calendar.getInstance();
//		begin_time.setTime(bt.getTime());
//		Calendar end_time = Calendar.getInstance();
//		end_time.setTime(et.getTime());
//		List<Calendar> cal_list = new Vector<Calendar>();
//		cal_list.add(begin_time);
//		cal_list.add(end_time);
//		boolean kolmivuoro = false;
//		if(solutyo.getTyopisteen_nimi().toLowerCase().contains("katkonta")){
//			if(solutyo.getOviid().toLowerCase().contains("karmi")){
//				kolmivuoro = true;
//			}
//		}
//		if(solutyo.getTyopisteen_nimi().toLowerCase().contains("maalauslinja")){
//			if(!solutyo.getOviid().toLowerCase().contains("karmi")){
//				kolmivuoro = true;
//			}
//		}
//		if(kolmivuoro){
//			if(Calendar.MONDAY == begin_time.get(begin_time.get(Calendar.DAY_OF_WEEK))){
//				begin_time.add(Calendar.MINUTE, -4*60);
//				end_time.add(Calendar.MINUTE, -2*60);
//			}
//			else{
//				begin_time.add(Calendar.MINUTE, -2*60);
//				end_time.add(Calendar.MINUTE, -2*60);
//			}
//		}
//		cal_list.set(0, begin_time);
//		cal_list.set(1, end_time);
//		return cal_list;
//	}
	

	public static List<Calendar> hae_vuoron_aloitus_ja_lopetusaika(String tyopisteen_nimi, Calendar bt, Calendar et, String tyyppi){
		Calendar begin_time = Calendar.getInstance();
		begin_time.setTime(bt.getTime());
		Calendar end_time = Calendar.getInstance();
		end_time.setTime(et.getTime());
		List<Calendar> cal_list = new Vector<Calendar>();
		cal_list.add(begin_time);
		cal_list.add(end_time);
		boolean kolmivuoro = false;

		if(tyopisteen_nimi != null){
			if(tyopisteen_nimi.contains("katkonta")){
				if(tyyppi.contains("karmi")){
					kolmivuoro = true;
				}
			}
			if(tyopisteen_nimi.toLowerCase().contains("maalauslinja")){
				if(!tyyppi.contains("karmi")){
					kolmivuoro = true;
				}
			}
			if(kolmivuoro){
				if(Calendar.MONDAY == begin_time.get(begin_time.get(Calendar.DAY_OF_WEEK))){
					begin_time.add(Calendar.MINUTE, -4*60);
					end_time.add(Calendar.MINUTE, -2*60);
				}
				else{
					begin_time.add(Calendar.MINUTE, -2*60);
					end_time.add(Calendar.MINUTE, -2*60);
				}
			}
			if(tyopisteen_nimi.toLowerCase().contains("kokoonpano")){
				if(Calendar.MONDAY == begin_time.get(begin_time.get(Calendar.DAY_OF_WEEK))){
					begin_time.add(Calendar.MINUTE, -5*60);
//					end_time.add(Calendar.MINUTE, -2*60);
				}
				if(Calendar.SUNDAY == begin_time.get(begin_time.get(Calendar.DAY_OF_WEEK))){
//					begin_time.add(Calendar.MINUTE, -5*60);
					end_time.add(Calendar.MINUTE, -5*60);
				}
			}
		}
		cal_list.set(0, begin_time);
		cal_list.set(1, end_time);
		return cal_list;
	}

//	private static HashMap<String, Raportointirivi> muodosta_raportti(
//			Tuotannonohjaus to, Calendar cal,
//			HashMap<String, Tavoite> poikkeustavoitemap,
//			HashMap<String, Tavoite> vakiotavoitemap) {
//		HashMap<String, Raportointirivi> raportti = new HashMap<String, Raportointirivi>();
//
//		Calendar bt = Calendar.getInstance();
//		bt.setTime(cal.getTime());
//		bt.set(Calendar.HOUR_OF_DAY, 0);
//		bt.set(Calendar.MINUTE, 0);
//		bt.set(Calendar.SECOND,1);
//		Calendar et = Calendar.getInstance();
//		et.setTime(cal.getTime());
//		et.set(Calendar.HOUR_OF_DAY, 23);
//		et.set(Calendar.MINUTE, 59);
//		et.set(Calendar.SECOND,59);
//		try {
//			HashMap<String,Raportointirivi> konetiedot = new HashMap<String,Raportointirivi>();
//
//			for (Solutyo element : to.getTyot()) {
//				
//				List<Calendar> vuorokohtaiset_ajat = Tyopisteseuranta2.hae_vuoron_aloitus_ja_lopetusaika(element, to, bt, et);
//				Calendar begin_time = vuorokohtaiset_ajat.get(0);
//				Calendar end_time = vuorokohtaiset_ajat.get(1);
//				String hakutunniste = Tavoitteet.date_to_string(cal)
//				+ element.getTyopisteid();
//
//				double tanaan_kuitatut = 0;
//				double muulloin_kuitatut = 0;
//				for (Osittaiskuittausrivi okr : element
//						.getOsittaiskuittausrivit()) {
//					if (Tyopisteseuranta2.paiva_oikea(begin_time,end_time,okr.getDate())) {
//						tanaan_kuitatut += element.haeKpl(okr.getKpl());
//					} else {
//						muulloin_kuitatut += element.haeKpl(okr.getKpl());
//					}
//				}
//
//				String solu = "";
//				double tavoite = 0;
//				Tavoite vakiotavoite = vakiotavoitemap.get(element
//						.getTyopisteid());
//				if (vakiotavoite != null) {
//					tavoite = vakiotavoite.getMaara();
//				}
//				Tavoite poikkeustavoite = poikkeustavoitemap.get(hakutunniste);
//				if (poikkeustavoite != null) {
//					tavoite = poikkeustavoite.getMaara();
//				}
//				if (to.getTyopisteet().containsKey(element.getTyopisteid())) {
//					solu = to.getTyopisteet().get(element.getTyopisteid())
//							.getNimi();
//				}
//
//				Raportointirivi rr2 = null;
//				if(element.getKone() != null && !"".equals(element.getKone()) && !"null".equals(element.getKone())){
//					
//						rr2 = konetiedot.get(element.getKone());
//						if(rr2 == null){
//							rr2 = new Raportointirivi();
//							rr2.setTyopisteid(element.getTyopisteid());
//							rr2.setTyopisteen_nimi(element.getKone());
//							rr2.setTavoite(tavoite);
//						}
//						konetiedot.put(element.getKone(), rr2);
//				}
//				
//				Raportointirivi rr = raportti.get(element.getTyopisteid());
//				if (rr == null) {
//					rr = new Raportointirivi();
//					rr.setTyopisteid(element.getTyopisteid());
//					rr.setTyopisteen_nimi(solu);
//					rr.setTavoite(tavoite);
//				}
//
//				if (element.getVahvistettu() != null) {
//					boolean valmis_valittuna_paivana = false;
//					if(element.getKuitattu() != null){
//
//					
//					Calendar kuitattu_cal = Calendar.getInstance();
//					kuitattu_cal.setTime(element.getKuitattu());
//					if (Tyopisteseuranta2.paiva_oikea(begin_time,end_time,kuitattu_cal)) {
//						valmis_valittuna_paivana = true;
//						double muutos = element.haeKpl() - muulloin_kuitatut;
//						if(rr2 != null){
//							rr2.setKuitattu(rr2.getKuitattu() + muutos);
//							konetiedot.put(element.getKone(), rr2);
//
//						}
//						rr.setKuitattu(rr.getKuitattu() + muutos);
//						Tyoinfo info = new Tyoinfo();
//						info.setTyonumero(element.getOvinumero());
//						info.setKpl(muutos);
//						rr.getTyot().add(info);
//						raportti.put(element.getTyopisteid(), rr);
//					} 
//				} 
//
//				if (
//					(element.getKuitattu() == null && tanaan_kuitatut > 0)
//				||
//					(!valmis_valittuna_paivana && tanaan_kuitatut > 0)
//				) {
//					rr.setKuitattu(rr.getKuitattu() + tanaan_kuitatut);
//					if(rr2 != null){
//						rr2.setKuitattu(rr2.getKuitattu() + tanaan_kuitatut);
//						konetiedot.put(element.getKone(), rr2);
//					}
//					Tyoinfo info = new Tyoinfo();
//					info.setTyonumero(element.getOvinumero());
//					info.setKpl(tanaan_kuitatut);
//					rr.getTyot().add(info);
//					raportti.put(element.getTyopisteid(), rr);
//				}
//				if(element.isMyohassa() && element.getVahvistettu() != null && element.getKuitattu() == null){
//					double yhteensa_jo_kuitatut = tanaan_kuitatut + muulloin_kuitatut;
//					double rastissa = element.haeKpl() - yhteensa_jo_kuitatut;
//					if(element.isMyohassa()){
//						rr.setRastissa(rr.getRastissa() + rastissa);
//					}
//				}
//				}
//			}
//			
//			for(String kone: konetiedot.keySet()){
//				Raportointirivi rr2 = konetiedot.get(kone);
//				raportti.put(rr2.getTyopisteid()+kone, rr2);
//			}
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//		return raportti;
//	}
//
//	public HashMap<String, Raportointirivi> muodosta_raportti2(Calendar cal) {
//
//		Tuotannonohjaus to = (Tuotannonohjaus) FacesContext
//		.getCurrentInstance().getApplication()
//		.getVariableResolver().resolveVariable(
//				FacesContext.getCurrentInstance(), "To");
//		HashMap<String, Tavoite> vakiotavoitemap = Tavoitteet
//				.getTavoitemap();
//		HashMap<String, Tavoite> poikkeustavoitemap = Tavoitteet
//				.hae_poikkeustavoitteet();
//		
//		HashMap<String, Raportointirivi> raportti = new HashMap<String, Raportointirivi>();
//		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm");
//
//		Calendar bt = Calendar.getInstance();
//		bt.setTime(cal.getTime());
//		bt.set(Calendar.HOUR_OF_DAY, 0);
//		bt.set(Calendar.MINUTE, 0);
//		bt.set(Calendar.SECOND,1);
//		Calendar et = Calendar.getInstance();
//		et.setTime(cal.getTime());
//		et.set(Calendar.HOUR_OF_DAY, 23);
//		et.set(Calendar.MINUTE, 59);
//		et.set(Calendar.SECOND,59);
//		try {
//			HashMap<String,Raportointirivi> konetiedot = new HashMap<String,Raportointirivi>();
//
//			for (Solutyo element : to.getTyot()) {
//				
//				List<Calendar> vuorokohtaiset_ajat = Tyopisteseuranta2.hae_vuoron_aloitus_ja_lopetusaika(element, to, bt, et);
//				Calendar begin_time = vuorokohtaiset_ajat.get(0);
//				Calendar end_time = vuorokohtaiset_ajat.get(1);
//				boolean print = false;
//				boolean tarkkailtava_tyopiste = false;
//				if("8C2ED5E9F509D036C22584E90031E12B".equals(element.getTyopisteid())){
//					tarkkailtava_tyopiste = true;
//				}
//				if("C201CD032AE10AD9C225882F002E0876".equals(element.getOviid()) && tarkkailtava_tyopiste){
//					print = true;
//				}
////				if(element.getOvinumero().equals("16926/E2/02")){
////					print = true;
////				}
//				 
//				String hakutunniste = Tavoitteet.date_to_string(end_time)
//				+ element.getTyopisteid();
//
//				double tanaan_kuitatut = 0;
//				double muulloin_kuitatut = 0;
//				for (Osittaiskuittausrivi okr : element
//						.getOsittaiskuittausrivit()) {
//					if (Tyopisteseuranta2.paiva_oikea(begin_time,end_time,okr.getDate(),print)) {
//						tanaan_kuitatut += element.haeKpl(okr.getKpl());
//					} else {
//						muulloin_kuitatut += element.haeKpl(okr.getKpl());
//					}
//				}
//
//				String solu = "";
//				double tavoite = 0;
//				Tavoite vakiotavoite = vakiotavoitemap.get(element
//						.getTyopisteid());
//				if (vakiotavoite != null) {
//					tavoite = vakiotavoite.getMaara();
//				}
//				Tavoite poikkeustavoite = poikkeustavoitemap.get(hakutunniste);
//				if (poikkeustavoite != null) {
//					tavoite = poikkeustavoite.getMaara();
//				}
//				if (to.getTyopisteet().containsKey(element.getTyopisteid())) {
//					solu = to.getTyopisteet().get(element.getTyopisteid())
//							.getNimi();
//				}
//
//				Raportointirivi rr2 = null;
//				if(element.getKone() != null && !"".equals(element.getKone()) && !"null".equals(element.getKone())){
//					
//						rr2 = konetiedot.get(element.getKone());
//						if(rr2 == null){
//							rr2 = new Raportointirivi();
//							rr2.setTyopisteid(element.getTyopisteid());
//							rr2.setTyopisteen_nimi(element.getKone());
//							rr2.setTavoite(tavoite);
//						}
//						konetiedot.put(element.getKone(), rr2);
//				}
//				
//				Raportointirivi rr = raportti.get(element.getTyopisteid());
//				if (rr == null) {
//					rr = new Raportointirivi();
//					rr.setTyopisteid(element.getTyopisteid());
//					rr.setTyopisteen_nimi(solu);
//					rr.setTavoite(tavoite);
//				}
//
//				boolean valmis_valittuna_paivana = false;
//				if (element.getVahvistettu() != null) {
//					if(element.getKuitattu() != null){
//					
//						Calendar kuitattu_cal = Calendar.getInstance();
//						kuitattu_cal.setTime(element.getKuitattu());
//						if(print){
//							System.out.println("begin_time: " + sdf.format(begin_time.getTime()));
//							System.out.println("end_time: " + sdf.format(end_time.getTime()));
//						}
//						if (Tyopisteseuranta2.paiva_oikea(begin_time,end_time,kuitattu_cal,print)) {
//							if(print){
//								System.out.println("päivä ok");
//							}
//							valmis_valittuna_paivana = true;
//							
//							
//							double muutos = element.haeKpl() - muulloin_kuitatut;
//							if(tarkkailtava_tyopiste){
//							}
//							if(rr2 != null){
//								rr2.setKuitattu(rr2.getKuitattu() + muutos);
//								Tyoinfo ti = new Tyoinfo();
//								ti.setKpl(muutos);
//								ti.setTyonumero(element.getOvinumero());
//								rr2.getTyot().add(ti);
//								konetiedot.put(element.getKone(), rr2);
//							}
//							rr.setKuitattu(rr.getKuitattu() + muutos);
//							Tyoinfo info = new Tyoinfo();
//							info.setTyonumero(element.getOvinumero());
//							info.setKpl(muutos);
//							rr.getTyot().add(info);
//							raportti.put(element.getTyopisteid(), rr);
//						} 
//					} 
//
//					if (
//							(element.getKuitattu() == null && tanaan_kuitatut > 0)
//						||
//							(!valmis_valittuna_paivana && tanaan_kuitatut > 0)
//						) {
//						if(tarkkailtava_tyopiste){
//						}
//						rr.setKuitattu(rr.getKuitattu() + tanaan_kuitatut);
//						if(rr2 != null){
//							rr2.setKuitattu(rr2.getKuitattu() + tanaan_kuitatut);
//							konetiedot.put(element.getKone(), rr2);
//						}
//						Tyoinfo info = new Tyoinfo();
//						info.setTyonumero(element.getOvinumero());
//						info.setKpl(tanaan_kuitatut);
//						rr.getTyot().add(info);
//						raportti.put(element.getTyopisteid(), rr);
//					}
//					if(element.isMyohassa() && element.getVahvistettu() != null && element.getKuitattu() == null){
//						double yhteensa_jo_kuitatut = tanaan_kuitatut + muulloin_kuitatut;
//						double rastissa = element.haeKpl() - yhteensa_jo_kuitatut;
//						if(element.isMyohassa()){
//							rr.setRastissa(rr.getRastissa() + rastissa);
//						}
//					}
//				}
//			}
//			
//			//CNC- konetiedot eriteltynä
//			for(String kone: konetiedot.keySet()){
//				Raportointirivi rr2 = konetiedot.get(kone);
//				raportti.put(rr2.getTyopisteid()+kone, rr2);
//			}
//
//			Raportointirivi hoylan_raporttirivi = Tuotannonohjaus_cacheton.hae_hoylan_raportti();
//			raportti.put(hoylan_raporttirivi.getTyopisteid(), hoylan_raporttirivi);
//			for(String tyopisteid: raportti.keySet()){
//				Raportointirivi rr = raportti.get(tyopisteid);
//			}
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//		return raportti;
//	}

	private static boolean paiva_oikea(Calendar begin_date,Calendar end_date, Calendar cal) {
		return Tyopisteseuranta2.paiva_oikea(begin_date, end_date, cal, false);
	}
	private static boolean paiva_oikea(Calendar begin_date,Calendar end_date, Calendar cal, boolean print) {
		if (cal.before(begin_date)) {
			return false;
		}
		if (cal.after(end_date)) {
			return false;
		}
		if(print){
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm");
		}
		return true;
	}

	private void lisaa(String vko, String solu, double va, String projektinimi,
			double tavoite, double valmis) {
		if (!getOtsikot().contains(vko)) {
			getOtsikot().add(vko);
		}
		TreeMap<String, Seurantaviikko> viikko = null;
		if (getViikot().containsKey(solu)) {
			viikko = getViikot().get(solu);
		} else {
			viikko = new TreeMap<String, Seurantaviikko>();
			getViikot().put(solu, viikko);
		}
		Seurantaviikko sv = null;
		if (viikko.containsKey(vko)) {
			sv = viikko.get(vko);
			sv.setValmis(valmis + sv.getValmis());
			sv.setVarattu(sv.getVarattu() + va);
		} else {
			sv = new Seurantaviikko();
			sv.setOtsikko(solu);
			sv.setVarattu(va);
			sv.setTavoite(tavoite);
			sv.setValmis(valmis);
			viikko.put(vko, sv);
		}

		if (sv.getProjektit().containsKey(projektinimi)) {
			double luku = sv.getProjektit().get(projektinimi);
			sv.getProjektit().put(projektinimi, luku + va);
		} else {
			sv.getProjektit().put(projektinimi, va);
		}
	}

	private void jarjesta() {

		for (String avain : getViikot().keySet()) {
			TreeMap<String, Seurantaviikko> solukko = getViikot().get(avain);

			Iterator<String> itr = getOtsikot().iterator();
			while (itr.hasNext()) {
				String viikkootsikko = itr.next();
				Seurantaviikko sv = null;
				if (!solukko.containsKey(viikkootsikko)) {
					sv = new Seurantaviikko();
					sv.setOtsikko(avain);
					sv.setVarattu(0);
					solukko.put(viikkootsikko, sv);
				} else {
					sv = solukko.get(viikkootsikko);
				}
				// String hakuavain = avain+"-"+viikkootsikko+"Tuotanto";
				// Document kapadoc;
				// try {
				// kapadoc = kapasiteettihaku2.getDocumentByKey(hakuavain,true);
				// if (kapadoc!=null) {
				// sv.setKapasiteetti(kapadoc.getItemValueDouble("Kapasiteetti"));
				// kapadoc.recycle();
				// kapadoc = null;
				// }
				//
				// } catch (NotesException e) {
				// // TODO Auto-generated catch block
				// e.printStackTrace();
				// }

			}

		}

	}

	public TreeMap<String, TreeMap<String, Seurantaviikko>> getViikot() {
		if (viikot == null) {
			viikot = new TreeMap<String, TreeMap<String, Seurantaviikko>>();
		}
		return viikot;
	}

	public void setViikot(
			TreeMap<String, TreeMap<String, Seurantaviikko>> viikot) {
		this.viikot = viikot;
	}

	public Vector<String> getOtsikot() {
		if (otsikot == null) {
			otsikot = new Vector<String>();
		}
		return otsikot;
	}

	public void setOtsikot(Vector<String> otsikot) {
		this.otsikot = otsikot;
	}

	public static Date KenttatoDate(Document doc, String kentta) {
		Date ret = null;
		try {
			if (doc.hasItem(kentta)) {
				if (doc.getFirstItem(kentta).getDateTimeValue() != null) {
					ret = doc.getFirstItem(kentta).getDateTimeValue()
							.toJavaDate();
				}
			}
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return ret;
	}

	public String getFilter() {
		if (filter == null) {
			filter = "solu";
		}
		return filter;
	}

	public void setFilter(String filter) {
		this.filter = filter;
	}

	public String getMode() {
		if (mode == null) {
			mode = "Kapasiteetti";
		}
		return mode;
	}

	public void setMode(String mode) {
		this.mode = mode;
	}

	public String getNaytakk() {
		if (naytakk == null) {
			naytakk = "6";
		}
		return naytakk;
	}

	public void setNaytakk(String naytakk) {
		this.naytakk = naytakk;
	}

	public void lisaasuodatus(String f) {
		if (!getFilters().contains(f)) {
			getFilters().add(f);
		} else {
			getFilters().remove(f);
		}
	}

	public Vector<String> getFilters() {
		if (filters == null) {
			filters = new Vector<String>();
		}
		return filters;
	}

	public void setFilters(Vector<String> filters) {
		this.filters = filters;
	}

	public String vari(String solu) {
		return Basics.vari(solu);

	}

	public String getNaytapv() {
		if (naytapv == null) {
			naytapv = "";
		}
		return naytapv;
	}

	public void setNaytapv(String naytapv) {
		this.naytapv = naytapv;
	}

	public String getNaytaalkuperainen() {
		if (naytaalkuperainen == null) {
			naytaalkuperainen = "0";
		}
		return naytaalkuperainen;
	}

	public void setNaytaalkuperainen(String naytaalkuperainen) {
		this.naytaalkuperainen = naytaalkuperainen;
	}

//	public void plusviikko() {
//
//		if (alku != null) {
//			alku.add(Calendar.WEEK_OF_YEAR, 1);
//		}
//
//		alusta();
//	}
//
//	public void miinusviikko() {
//		if (alku != null) {
//			alku.add(Calendar.WEEK_OF_YEAR, -1);
//		}
//		alusta();
//	}
//
//	public void resetviikko() {
//		alku = Calendar.getInstance();
//		alku.set(Calendar.HOUR_OF_DAY, 0);
//		alku.set(Calendar.MINUTE, 0);
//		alku.set(Calendar.SECOND, 0);
//		alku.set(Calendar.MILLISECOND, 0);
//		alusta();
//	}

	public String getValittuvko() {

		String ret = "";
		if (alku != null) {
			SimpleDateFormat sdfDate2 = new SimpleDateFormat("yyyy/ww");
			return sdfDate2.format(alku.getTime());

		}
		return ret;
	}

}
