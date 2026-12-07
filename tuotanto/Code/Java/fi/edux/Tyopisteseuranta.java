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
import lotus.domino.Document;
import lotus.domino.NotesException;

public class Tyopisteseuranta  implements Serializable {
	private static final long serialVersionUID = 1L;
	private TreeMap<String,TreeMap<String,Seurantaviikko>> viikot;
	private Vector<String> otsikot;
	private String filter;
	private Vector<String>filters;
	private String mode;
	private String naytakk;
	private String naytapv;
	private String naytaalkuperainen;
	private Calendar alku; 
	public Tyopisteseuranta() {
		// TODO Auto-generated constructor stub
		alusta();
	}
	public void excel() {
		//Basics.raportti_exceliin("Tuotannon_kuormitus", getViikot(), getOtsikot());
	}
	
	public void alusta() {
		try {
			

			Tavoitteet tavoitteet = (Tavoitteet) FacesContext
					.getCurrentInstance().getApplication()
					.getVariableResolver().resolveVariable(
							FacesContext.getCurrentInstance(), "Tavoitteet");
			
			HashMap<String,Tavoite> vakiotavoitemap= tavoitteet.getTavoitemap();
			
			viikot = new TreeMap<String, TreeMap<String, Seurantaviikko>>();
			otsikot = new Vector<String>();
			SimpleDateFormat sdfDate2 = new SimpleDateFormat("yyyyww");
			
			if (alku==null){
				alku = Calendar.getInstance();
				alku.set(Calendar.HOUR_OF_DAY, 0);
				alku.set(Calendar.MINUTE, 0);
				alku.set(Calendar.SECOND, 0);
				alku.set(Calendar.MILLISECOND, 0);
			}
		
			String alkuvko  = sdfDate2.format(alku.getTime());
		
			Tuotannonohjaus to = (Tuotannonohjaus) FacesContext.getCurrentInstance()
		       .getApplication().getVariableResolver()
	.resolveVariable(FacesContext.getCurrentInstance(), "To");
			for (Solutyo element : to.getTyot()) {
				if (element.getKuitattu()==null && element.getVahvistettu()!=null){
					if (alkuvko.equals(sdfDate2.format(element.getVahvistettu()))){
						String aika = "xx";
						Calendar pvm = Calendar.getInstance();
						pvm.setTime(element.getVahvistettu());
						if (pvm.get(Calendar.DAY_OF_WEEK)==Calendar.MONDAY) {
							aika ="1. Maanantai";
						}
						if (pvm.get(Calendar.DAY_OF_WEEK)==Calendar.TUESDAY) {
							aika ="2. Tiistai";
						}
						if (pvm.get(Calendar.DAY_OF_WEEK)==Calendar.WEDNESDAY) {
							aika ="3. Keskiviikko";
						}
						if (pvm.get(Calendar.DAY_OF_WEEK)==Calendar.THURSDAY) {
							aika ="4. Torstai";
						}
						if (pvm.get(Calendar.DAY_OF_WEEK)==Calendar.FRIDAY) {
							aika ="5. Perjantai";
						}
						String solu ="";
						String merkki = "";
						double tavoite = 0;
						Tavoite vakiotavoite = vakiotavoitemap.get(element.getTyopisteid());
						if(vakiotavoite != null){
							tavoite = vakiotavoite.getMaara();
						}
						if (to.getTyopisteet().containsKey(element.getTyopisteid())) {
							solu = to.getTyopisteet().get(element.getTyopisteid()).getNimi();
						}
//						merkki = to.haeoviotsikko(element.getOviid());
						merkki = element.getOvinumero();
						lisaa(aika, solu, element.getKpl(), merkki,tavoite);
					}
				
					
				}
				
			}
			
			
			

			if (otsikot!=null) {
				Collections.sort(otsikot);
			}
			jarjesta();
			

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}
	private void lisaa(String vko, String solu, double va, String projektinimi,double tavoite) {
		if (!getOtsikot().contains(vko)) {
			getOtsikot().add(vko);
		}
		TreeMap<String,Seurantaviikko> viikko = null;
		if (getViikot().containsKey(solu)) {
			viikko = getViikot().get(solu);
		} else {
			viikko = new TreeMap<String,Seurantaviikko>();
			getViikot().put(solu, viikko);
		}
		Seurantaviikko sv = null;
		if (viikko.containsKey(vko)) {
			sv = viikko.get(vko);
			sv.setVarattu(sv.getVarattu()+va);
		} else {
			sv = new Seurantaviikko();
			sv.setOtsikko(solu);
			sv.setVarattu(va);
			sv.setTavoite(tavoite);
			viikko.put(vko, sv);
		}

		if (sv.getProjektit().containsKey(projektinimi)) {
			double luku = sv.getProjektit().get(projektinimi);
			sv.getProjektit().put(projektinimi, luku+va);
		} else {
			sv.getProjektit().put(projektinimi, va);
		}
	}
	private void jarjesta() {

		for(String avain:getViikot().keySet()) {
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
//				String hakuavain = avain+"-"+viikkootsikko+"Tuotanto";
//				Document kapadoc;
//				try {
//					kapadoc = kapasiteettihaku2.getDocumentByKey(hakuavain,true);
//					if (kapadoc!=null) {
//						sv.setKapasiteetti(kapadoc.getItemValueDouble("Kapasiteetti"));
//						kapadoc.recycle();
//						kapadoc = null;
//					}
//
//				} catch (NotesException e) {
//					// TODO Auto-generated catch block
//					e.printStackTrace();
//				}


			}


		}




	}
	public TreeMap<String, TreeMap<String, Seurantaviikko>> getViikot() {
		if (viikot==null) {
			viikot = new TreeMap<String, TreeMap<String, Seurantaviikko>>();
		}
		return viikot;
	}

	public void setViikot(TreeMap<String, TreeMap<String, Seurantaviikko>> viikot) {
		this.viikot = viikot;
	}
	public Vector<String> getOtsikot() {
		if (otsikot==null) {
			otsikot=new Vector<String>();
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
				if (doc.getFirstItem(kentta).getDateTimeValue()!=null) {
					ret = doc.getFirstItem(kentta).getDateTimeValue().toJavaDate();
				}
			}
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return ret;
	}
	public String getFilter() {
		if (filter==null) {
			filter="solu";
		}
		return filter;
	}
	public void setFilter(String filter) {
		this.filter = filter;
	}

	public String getMode() {
		if (mode==null){
			mode = "Kapasiteetti";
		}
		return mode;
	}

	public void setMode(String mode) {
		this.mode = mode;
	}

	public String getNaytakk() {
		if (naytakk==null) {
			naytakk="6";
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
		if (filters==null) {
			filters= new Vector<String>();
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
		if (naytapv==null) {
			naytapv="";
		}
		return naytapv;
	}

	public void setNaytapv(String naytapv) {
		this.naytapv = naytapv;
	}

	public String getNaytaalkuperainen() {
		if (naytaalkuperainen==null) {
			naytaalkuperainen="0";
		}
		return naytaalkuperainen;
	}

	public void setNaytaalkuperainen(String naytaalkuperainen) {
		this.naytaalkuperainen = naytaalkuperainen;
	}
	 public void plusviikko() {
				
					
					if (alku!=null) {
						alku.add(Calendar.WEEK_OF_YEAR, 1);
					}
				
	    alusta();
	    }
	    public void miinusviikko() {
	    	if (alku!=null) {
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
	    	
	    	String ret ="";
	    	if (alku!=null){
	    		SimpleDateFormat sdfDate2 = new SimpleDateFormat("yyyy/ww");
	    		return sdfDate2.format(alku.getTime());
				
	    	}
	    	return ret;
	    }

}

