package fi.edux;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.Vector;
import java.util.Collections;

import javax.faces.context.FacesContext;

import org.apache.commons.collections4.bag.CollectionSortedBag;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.NotesException;
import lotus.domino.Session;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;

public class Tyopisteseuranta3 implements Serializable {
	private static final long serialVersionUID = 1L;

	private HashMap<String, Tyopiste> tyopisteet;
	private LinkedHashMap<String, TreeMap<String, Raportointirivi>> viikot2;
	private Vector<String> otsikot;
	private Vector<String> filters;
	private String mode;
	private String naytakk;
	private String naytapv;
	private String naytaalkuperainen;
	private Calendar alku;
	private String tyopisteryhma;
	private HashMap<String, List<Paivantunnit>> tuntimap;

	public HashMap<String, List<Paivantunnit>> getTuntimap() {
		if (tuntimap == null) {
			tuntimap = new HashMap<String, List<Paivantunnit>>();
		}
		return tuntimap;
	}

	public void setTuntimap(HashMap<String, List<Paivantunnit>> tuntimap) {
		this.tuntimap = tuntimap;
	}

	public LinkedHashMap<String, TreeMap<String, Raportointirivi>> getViikot2() {
		if (viikot2 == null) {
			viikot2 = new LinkedHashMap<String, TreeMap<String, Raportointirivi>>();
		}
		return viikot2;
	}

	public void setViikot2(
			LinkedHashMap<String, TreeMap<String, Raportointirivi>> viikot2) {
		this.viikot2 = viikot2;
	}

	public HashMap<String, Tyopiste> getTyopisteet() {
		if (tyopisteet == null) {
			tyopisteet = new HashMap<String, Tyopiste>();
		}
		return tyopisteet;
	}

	public void setTyopisteet(HashMap<String, Tyopiste> tyopisteet) {
		this.tyopisteet = tyopisteet;
	}

	public String getTyopisteryhma() {
		return tyopisteryhma;
	}

	public void setTyopisteryhma(String tyopisteryhma) {
		this.tyopisteryhma = tyopisteryhma;
	}

	public Vector<String> getOtsikot() {
		if (otsikot == null) {
			otsikot = new Vector<String>();
		}
		Collections.sort(otsikot);
		return otsikot;
	}

	public void setOtsikot(Vector<String> otsikot) {
		this.otsikot = otsikot;
	}

	public void tayta_tyopisteet() {
		try {

			Database db = null;
			db = new Basics().getSession().getDatabase("", "edux/tuotanto.nsf");
			View haku = db.getView("Tyopisteet");
			haku.setAutoUpdate(false);

			ViewEntryCollection vec = haku.getAllEntries();
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextve = null;
			while (ve != null) {

				if (ve.isDocument() && ve.isValid()) {
					Document tpdoc = ve.getDocument();
					Tyopiste tp = new Tyopiste();
					tp.setNimi(tpdoc.getItemValueString("Nimi"));
					tp.setRyhma(tpdoc.getItemValueString("ryhma"));
					tp.setPvkapasiteetti(tpdoc
							.getItemValueDouble("Paivakapasiteetti"));
					tp.setAikataulu(tpdoc.getItemValueInteger("Aikataulu"));
					tp.setNaytalakanassa("1".equals(tpdoc
							.getItemValueString("NaytaLakanassa")));
					String tpid = tpdoc.getItemValueString("TyopisteID");
					tp.setTyopisteid(tpid);
					getTyopisteet().put(tpid, tp);

					tpdoc.recycle();
					tpdoc = null;
				}

				nextve = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}
			Basics.incinerate(db, haku, vec, ve, nextve);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void valitse_tyopisteryhma(String ryhma) {
		this.setTyopisteryhma(ryhma);
		this.getFilters().clear();
		try {
			for (Tyopiste tp : this.getTyopisteet().values()) {
				String tyopisteid = tp.getTyopisteid();
				if (ryhma.equals(tp.getRyhma())) {
					this.lisaasuodatus(tp.getNimi());
					// for(String key: this.getViikot2().keySet()){
					// for(String key2: this.getViikot2().get(key).keySet()){
					// Raportointirivi rr =
					// this.getViikot2().get(key).get(key2);
					// if(rr.getTyopisteid().contains(tyopisteid)){
					// this.lisaasuodatus(rr.getTyopisteen_nimi());
					// }
					// }
					// }
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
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

	public void plusviikko() {

		if (alku != null) {
			alku.add(Calendar.WEEK_OF_YEAR, 1);
		}

		alusta();
	}

	public void miinusviikko() {
		if (alku != null) {
			alku.add(Calendar.WEEK_OF_YEAR, -1);
		}
		alusta();
	}

	public void resetviikko() {
		alku = Calendar.getInstance();
		alku.set(Calendar.HOUR_OF_DAY, 0);
		alku.set(Calendar.MINUTE, 0);
		alku.set(Calendar.SECOND, 0);
		alku.set(Calendar.MILLISECOND, 0);
		alusta();
	}

	public String getValittuvko() {

		String ret = "";
		if (alku != null) {
			SimpleDateFormat sdfDate2 = new SimpleDateFormat("yyyy/ww");
			return sdfDate2.format(alku.getTime());

		}
		return ret;
	}

	/** Kuittausloki säilyy noin kuukauden (Tuotannonohjaus_cacheton.tyhjenna_kuittausloki). */
	public boolean onko_loki_poistettu() {
		Calendar raja = Calendar.getInstance();
		raja.add(Calendar.MONTH, -1);
		return alku != null && alku.before(raja);
	}

	public Tyopisteseuranta3() {
		this.tayta_tyopisteet();
		this.alusta();
	}

	public void alusta() {
		try {
			List<Calendar> paivat = new Vector<Calendar>();

			Tuotannonohjaus_cacheton toc = (Tuotannonohjaus_cacheton) FacesContext
					.getCurrentInstance().getApplication()
					.getVariableResolver().resolveVariable(
							FacesContext.getCurrentInstance(), "Toc");
			this.getViikot2().clear();
			if (alku == null) {
				alku = Calendar.getInstance();
				alku.set(Calendar.HOUR_OF_DAY, 0);
				alku.set(Calendar.MINUTE, 0);
				alku.set(Calendar.SECOND, 0);
				alku.set(Calendar.MILLISECOND, 0);
			}

			int day_offset = 0;
			if (alku.get(Calendar.DAY_OF_WEEK) == Calendar.MONDAY) {
				day_offset = 1;
			}
			if (alku.get(Calendar.DAY_OF_WEEK) == Calendar.TUESDAY) {
				day_offset = 2;
			}
			if (alku.get(Calendar.DAY_OF_WEEK) == Calendar.WEDNESDAY) {
				day_offset = 3;
			}
			if (alku.get(Calendar.DAY_OF_WEEK) == Calendar.THURSDAY) {
				day_offset = 4;
			}
			if (alku.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY) {
				day_offset = 5;
			}
			for (int i = -day_offset; i < 7 - day_offset; ++i) {
				Calendar cal2 = Calendar.getInstance();
				cal2.setTime(alku.getTime());
				cal2.add(Calendar.DATE, i + 1);
				paivat.add(cal2);
			}
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
			List<String> kaikki_tyopisteet = new Vector<String>();
			for (Calendar pvm : paivat) {
				HashMap<String, Raportointirivi> raportti = this.hae_raportti(
						pvm, toc);
				for (String tyopisteid : raportti.keySet()) {
					Raportointirivi rr = raportti.get(tyopisteid);
					if (!kaikki_tyopisteet.contains(rr.getTyopisteen_nimi())) {
						kaikki_tyopisteet.add(rr.getTyopisteen_nimi());
					}
					String aika = this.aikamuunnin(pvm);
					lisaa2(aika, rr);
				}
			}
			HashMap<String, List<String>> puuttuvat_tiedot = new HashMap<String, List<String>>();
			for (String tyopiste : kaikki_tyopisteet) {
				for (Calendar pvm : paivat) {
					String aika = this.aikamuunnin(pvm);
					if (this.getViikot2().get(tyopiste).get(aika) == null) {
						List<String> lista = puuttuvat_tiedot.get(tyopiste);
						if (lista == null) {
							lista = new Vector<String>();
						}
						lista.add(aika);
						puuttuvat_tiedot.put(tyopiste, lista);
					}
				}
			}
			for (String tyopiste : puuttuvat_tiedot.keySet()) {
				for (String aika : puuttuvat_tiedot.get(tyopiste)) {
					Raportointirivi rr = new Raportointirivi();
					rr.setTyopisteen_nimi(tyopiste);
					this.lisaa2(aika, rr);
				}
			}
			
			List<Tyopiste> tyopisteet_aikataulujarjestyksessa = new Vector<Tyopiste>();
			tyopisteet_aikataulujarjestyksessa.addAll(this.getTyopisteet().values());
//			for(Tyopiste tp: tyopisteet_aikataulujarjestyksessa){
//				System.out.println("tp.getAikataulu(): " + tp.getAikataulu());
//			}

			
			Collections.sort(tyopisteet_aikataulujarjestyksessa,Tyopiste.TYOPISTEVERTAILU);
//			HashMap<String,String> koneen_tyopiste = new HashMap<String,String>();
//			for(Tyopiste tp: tyopisteet_aikataulujarjestyksessa){
//				List<String> konelista = Tuotannonohjaus_cacheton.konelista(tp.getTyopisteid(), null);
//				for(String kone: konelista){
//					koneen_tyopiste.put(kone, tp.getTyopisteid());
//				}
//			}
//			HashMap<String,String> tyopistenimimap = new HashMap<String,String>();
			LinkedHashMap<String, TreeMap<String, Raportointirivi>> vanhamap = new LinkedHashMap<String, TreeMap<String, Raportointirivi>>();
			vanhamap.putAll(this.getViikot2());
//			for(String old_key: this.getViikot2().keySet()){
//				System.out.println("old_key: " + old_key);d
//			}
//			
			this.getViikot2().clear();
			for(Tyopiste tp: tyopisteet_aikataulujarjestyksessa){
				String nimi = tp.getNimi();
////				System.out.println("tp.getAikataulu(): " + tp.getAikataulu());
				TreeMap<String, Raportointirivi> value = vanhamap.get(nimi);
				if(value != null){
//					System.out.println("tp.getNimi1(): " + tp.getNimi());
//					System.out.println("value: " + value);
					this.getViikot2().put(nimi, value);
				}
				else{
					List<String> konelista = Tuotannonohjaus_cacheton.konelista(tp.getTyopisteid(), null);
					for(String kone: konelista){
//						System.out.println("kone: " + kone);
						TreeMap<String, Raportointirivi> value2 = vanhamap.get(kone);
						if(value2 != null){
							this.getViikot2().put(kone, value2);
						}
					}
				}
////				System.out.println("value: " + value);
			}
			
			
			// for(String s1: this.getViikot2().keySet()){
			// TreeMap<String,Raportointirivi> map = this.getViikot2().get(s1);
			// for(String s2: map.keySet()){
			// Raportointirivi rr = map.get(s2);
			// System.out.println(rr.getTyopisteen_nimi() + ": " +
			// rr.getKuitattu() + "/" + rr.getTavoite());
			// }
			// }

			// kokoonpano
			String tyopisteid = "3E2A79F83412980EC22588590027119C";
			List<Paivantunnit> paivantunnit = Tuotannonohjaus_cacheton
					.hae_tunnit(tyopisteid, paivat, this, this.getTyopisteet().get(tyopisteid).getNimi());
			this.getTuntimap().put(tyopisteid, paivantunnit);

		} catch (Exception e) {
			e.printStackTrace();
		}

	}
	
	public Paivantunnit hae_yksikkoaika(Paivantunnit pt, Calendar cal){
		String avain = this.aikamuunnin(cal);
		double kuitattu = 0;
		kuitattu += pt.getKaksilehtiset();
		for(String key: this.getViikot2().keySet()){
			TreeMap<String,Raportointirivi> map = this.getViikot2().get(key);
			Raportointirivi rr = map.get(avain);
			if(pt.getTyopisteid().equals(rr.getTyopisteid())){
//				System.out.println("key: " + key + " - " + pt.getTyopisteid());
				kuitattu += rr.getKuitattu();
				if(rr.getTyopisteen_nimi().toLowerCase().contains("levyovet")){
					if(rr.getTyopisteen_nimi().toLowerCase().contains("cimec")){
						pt.setKpl_muut(pt.getKpl_muut()+rr.getKuitattu());
					}
					else{
						pt.setKpl_hdf(pt.getKpl_hdf()+rr.getKuitattu());
					}
				}
				if(rr.getTyopisteen_nimi().toLowerCase().contains("paneeli")){
					pt.setKpl_paneeli(pt.getKpl_paneeli()+rr.getKuitattu());
				}
				if(rr.getTyopisteen_nimi().toLowerCase().contains("poa")){
					pt.setKpl_poa(pt.getKpl_poa()+rr.getKuitattu());
				}
			}
		}
		if(pt.hae_tuntisumma() != 0){
			pt.setYksikkoaika(pt.hae_tuntisumma()/kuitattu);
//			pt.setKpl(kuitattu);
		}
		return pt;
	}

	public void tallenna_tunnit() {
//		SimpleDateFormat sdf2 = new SimpleDateFormat("dd.MM.yyyy");
		Database db = null;
		Document lokidoc = null;
		View view = null;
//		Calendar month_ago = Calendar.getInstance();
//		month_ago.add(Calendar.MONTH, -1);
		try {
			Basics basics = new Basics();
			Session session = basics.getSession();
			db = session.getCurrentDatabase();
			view = db.getView("paivantunnit");
			for (String tyopisteid : this.getTuntimap().keySet()) {
				List<Paivantunnit> viikko = this.getTuntimap().get(tyopisteid);
				for (Paivantunnit tunnit : viikko) {
					String haku = tunnit.getPvm_string() + "-"
							+ tunnit.getTyopisteid();
					lokidoc = view.getDocumentByKey(haku);
					if (lokidoc != null) {
						lokidoc.replaceItemValue("aamuvuoro", tunnit
								.getAamuvuoro());
						lokidoc.replaceItemValue("iltavuoro", tunnit
								.getIltavuoro());
						lokidoc
						.replaceItemValue("yovuoro", tunnit
								.getYovuoro());
						lokidoc
						.replaceItemValue("kaksilehtiset", tunnit
								.getKaksilehtiset());
						lokidoc.save();
						lokidoc.recycle();
					}
				}
			}

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(lokidoc, view, db);
	}

	public void tallenna_tunnit_raportointikantaan() {
		Database db = null; 
		Document lokidoc = null;
		View view = null;
		try {
			Basics basics = new Basics();
			if(!basics.getDatabase().getFilePath().toLowerCase().contains("template")){
				Session session = basics.getSession();
				db = session.getDatabase("", "paivittaisraportointi.nsf");
				view = db.getView("paivan_maarakorjaus");
				for (String tyopisteid : this.getTuntimap().keySet()) {
					List<Paivantunnit> viikko = this.getTuntimap().get(tyopisteid);
					for (Paivantunnit tunnit : viikko) {
						String haku = tunnit.getPvm_string();
						lokidoc = view.getDocumentByKey(haku);
//						System.out.println("haku: " + haku + " - " + lokidoc);
						if (lokidoc != null) {
							lokidoc
							.replaceItemValue("maarakorjaus", tunnit
									.getKaksilehtiset());
							lokidoc.save();
							lokidoc.recycle();
						}
						else{
							lokidoc = db.createDocument();
							lokidoc.replaceItemValue("form", "paivan_maarakorjaus");
							lokidoc.replaceItemValue("pvm_string", haku);
							lokidoc
							.replaceItemValue("maarakorjaus", tunnit
									.getKaksilehtiset());
							lokidoc.computeWithForm(false, false);
							lokidoc.save();
						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(lokidoc, view, db);
	}

	private String aikamuunnin(Calendar pvm) {
		String aika = "xx";
		if (pvm != null) {
			if (pvm.get(Calendar.DAY_OF_WEEK) == Calendar.MONDAY) {
				aika = "1. Maanantai";
			}
			if (pvm.get(Calendar.DAY_OF_WEEK) == Calendar.TUESDAY) {
				aika = "2. Tiistai";
			}
			if (pvm.get(Calendar.DAY_OF_WEEK) == Calendar.WEDNESDAY) {
				aika = "3. Keskiviikko";
			}
			if (pvm.get(Calendar.DAY_OF_WEEK) == Calendar.THURSDAY) {
				aika = "4. Torstai";
			}
			if (pvm.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY) {
				aika = "5. Perjantai";
			}
			if (pvm.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY) {
				aika = "6. Lauantai";
			}
			if (pvm.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
				aika = "7. Sunnuntai";
			}
		}
		return aika;
	}

	private HashMap<String, Raportointirivi> hae_raportti(Calendar pvm,
			Tuotannonohjaus_cacheton toc) {
		HashMap<String, Raportointirivi> raportti = new HashMap<String, Raportointirivi>();
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		for (Tyopiste tp : toc.getTyopisteet().values()) {
			HashMap<Integer, List<Lokirivi>> viikkoraportti = toc
					.hae_viikkoraportti(tp.getTyopisteid(), pvm);
			List<Paivamittari> mittarit = toc.hae_mittarit(pvm, viikkoraportti,
					tp.getTyopisteid());
			for (Paivamittari pm : mittarit) {
				Raportointirivi rr = new Raportointirivi();
				rr.setKuitattu(pm.getKuitattu());
				rr.setTavoite(pm.getTavoite());
				rr.setTyopisteid(tp.getTyopisteid());
				rr.setTyopisteen_nimi(pm.getTyopisteen_nimi());
				raportti.put(pm.getTyopisteen_nimi(), rr);
			}
		}
		return raportti;
	}

	// private HashMap<String, Raportointirivi> hae_viikkoraportti(Calendar
	// paiva_viikolla){
	// List<Calendar> paivat = new Vector<Calendar>();
	// if (paiva_viikolla == null) {
	// paiva_viikolla = Calendar.getInstance();
	// paiva_viikolla.set(Calendar.HOUR_OF_DAY, 0);
	// paiva_viikolla.set(Calendar.MINUTE, 0);
	// paiva_viikolla.set(Calendar.SECOND, 0);
	// paiva_viikolla.set(Calendar.MILLISECOND, 0);
	// }
	//
	// SimpleDateFormat sdf = new SimpleDateFormat();
	//
	// int day_offset = 0;
	// if (paiva_viikolla.get(Calendar.DAY_OF_WEEK) == Calendar.MONDAY) {
	// day_offset = 1;
	// }
	// if (paiva_viikolla.get(Calendar.DAY_OF_WEEK) == Calendar.TUESDAY) {
	// day_offset = 2;
	// }
	// if (paiva_viikolla.get(Calendar.DAY_OF_WEEK) == Calendar.WEDNESDAY) {
	// day_offset = 3;
	// }
	// if (paiva_viikolla.get(Calendar.DAY_OF_WEEK) == Calendar.THURSDAY) {
	// day_offset = 4;
	// }
	// if (paiva_viikolla.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY) {
	// day_offset = 5;
	// }
	// for (int i = -day_offset; i < 7 - day_offset; ++i) {
	// Calendar cal2 = Calendar.getInstance();
	// cal2.setTime(alku.getTime());
	// cal2.add(Calendar.DATE, i + 1);
	// paivat.add(cal2);
	// }
	// return this.hae_raportti(paivat);
	// }

	private HashMap<String, Raportointirivi> hae_raportti(List<Calendar> paivat) {
		HashMap<String, Raportointirivi> raportti = new HashMap<String, Raportointirivi>();
		Basics basics = new Basics();
		View view = null;
		Database db = null;
		DocumentCollection dc = null;
		Document doc = null;
		Document next_doc = null;

		try {
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
			for (Calendar pvm : paivat) {
				String pvm_string = sdf.format(pvm.getTime());
				db = basics.getSession().getDatabase("",
						"paivittaisraportointi.nsf");
				view = db.getView("paivittaisraportti");
				dc = view.getAllDocumentsByKey(pvm_string, true);
				doc = dc.getFirstDocument();
				while (doc != null) {
					String tyopisteid = doc.getItemValueString("tyopisteid");
					String kone = doc.getItemValueString("kone");
					double kuitattu = doc.getItemValueDouble("kuitattu");
					double tavoite = doc.getItemValueDouble("tavoite");
					double rastissa = doc.getItemValueDouble("rastissa");
					String tyopisteen_nimi = doc
							.getItemValueString("tyopisteen_nimi");
					Raportointirivi rr = new Raportointirivi();
					rr.setKuitattu(kuitattu);
					rr.setRastissa(rastissa);
					rr.setTavoite(tavoite);
					rr.setTyopisteen_nimi(tyopisteen_nimi);

					if (raportti.get(tyopisteid) != null) {
						tyopisteid = tyopisteid + "-" + raportti.size();
					}

					rr.setTyopisteid(tyopisteid);

					Raportointirivi summarivi = raportti.get(tyopisteid);
					if (summarivi == null) {
						summarivi = new Raportointirivi();
					}
					summarivi = summarivi.yhdista(rr);
					raportti.put(tyopisteid, summarivi);

					next_doc = dc.getNextDocument(doc);
					doc.recycle();
					doc = next_doc;
				}
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(doc, next_doc, dc, view, db);
		return raportti;
	}

	private void lisaa2(String vko, Raportointirivi rr) {
		try {
			if (!getOtsikot().contains(vko)) {
				getOtsikot().add(vko);
			}
			TreeMap<String, Raportointirivi> viikko = null;
			if (getViikot2().containsKey(rr.getTyopisteen_nimi())) {
				viikko = getViikot2().get(rr.getTyopisteen_nimi());
			} 
			else {
				viikko = new TreeMap<String, Raportointirivi>();
				getViikot2().put(rr.getTyopisteen_nimi(), viikko);
			}
//			if (getViikot2().containsKey(rr.getTyopisteid())) {
//				viikko = getViikot2().get(rr.getTyopisteid());
//			} 
//			else {
//				viikko = new TreeMap<String, Raportointirivi>();
//				getViikot2().put(rr.getTyopisteid(), viikko);
//			}
			viikko.put(vko, rr);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public List<Double> laske_tuntisummat(){
		List<Double> tuntisummat = new Vector<Double>();
		// kokoonpano
		String tyopisteid = "3E2A79F83412980EC22588590027119C";
		double aamusumma = 0;
		double yosumma = 0;
		double iltasumma = 0;
		double muutuntisumma = 0;
		double kaksilehtiset = 0;
		double muut = 0;
		double yksikkoaika = 0;
		List<Paivantunnit> tunnit_paivittain = this.getTuntimap().get(tyopisteid);
		for(Paivantunnit paiva: tunnit_paivittain){
			aamusumma += paiva.getAamuvuoro();
			iltasumma += paiva.getIltavuoro();
			yosumma += paiva.getYovuoro();
			muutuntisumma += paiva.getMuutunnit();
			kaksilehtiset += paiva.getKaksilehtiset();
			muut += paiva.hae_kplsumma();
		}
		double tuntisumma = aamusumma+iltasumma+yosumma+muutuntisumma;
		double kplsumma = kaksilehtiset+muut;
		tuntisummat.add(aamusumma);        // 0: Aamu
		tuntisummat.add(iltasumma);        // 1: Ilta
		tuntisummat.add(yosumma);          // 2: Yö
		tuntisummat.add(muutuntisumma);    // 3: Muut/ylityö  <-- UUSI
		tuntisummat.add(tuntisumma);       // 4: Summa
		tuntisummat.add(kaksilehtiset);    // 5: Kaksilehtiset (kpl)
		tuntisummat.add(muut);             // 6: Muut ovet (kpl)
		tuntisummat.add(kaksilehtiset+muut); // 7: Yhteensä (kpl)
		//tuntisummat.add(tuntisumma/kplsumma); // 8: Yksikköaika
		if (kplsumma > 0) {
			yksikkoaika = Math.round(100.0 * tuntisumma / kplsumma) / 100.0;
		}
		tuntisummat.add(yksikkoaika); // 8: Yksikkoaika (2 desimaalia)
		return tuntisummat;
	}
}
