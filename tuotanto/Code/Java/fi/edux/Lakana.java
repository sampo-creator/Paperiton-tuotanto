package fi.edux;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.faces.context.FacesContext;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;

public class Lakana implements Serializable {
	private static final long serialVersionUID = 1L;
	private Vector<Lakanarivi> rivit;
	private Vector<String> viikot;
	private String valittuvko;
	private String haku;
	private String valittu_tuoteryhma;
	HashMap<String,List<Tuotantostep>> tyopisteet_tuoteryhmittain;
	 
	public HashMap<String, List<Tuotantostep>> getTyopisteet_tuoteryhmittain() {
		if(tyopisteet_tuoteryhmittain == null){
			tyopisteet_tuoteryhmittain = new HashMap<String, List<Tuotantostep>>();
		}
		return tyopisteet_tuoteryhmittain;
	}

	public void setTyopisteet_tuoteryhmittain(
			HashMap<String, List<Tuotantostep>> tyopisteet_tuoteryhmittain) {
		this.tyopisteet_tuoteryhmittain = tyopisteet_tuoteryhmittain;
	}

	public String getValittu_tuoteryhma() {
		return valittu_tuoteryhma;
	}

	public void setValittu_tuoteryhma(String valittu_tuoteryhma) {
		this.valittu_tuoteryhma = valittu_tuoteryhma;
	}

	public Lakana() {
		alusta();

		this.alusta_tyopisteet_tuoteryhmittain();
	}
	
	private HashMap<String,Tyopiste> tyopistemap(){
		HashMap<String,Tyopiste> tyopistemap = new HashMap<String,Tyopiste>();

		try{
			Basics p = new Basics();
			Database db = p.getDatabase();
			View haku = db.getView("Tyopisteet");
			haku.setAutoUpdate(false);
			ViewEntryCollection vec = haku.getAllEntries();
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextve = null;
			while (ve!=null) {
				
				if (ve.isDocument() && ve.isValid()) {
					Document tpdoc = ve.getDocument();
					
					Tyopiste tp = new Tyopiste();
					tp.setNimi(tpdoc.getItemValueString("Nimi"));
					tp.setPvkapasiteetti(tpdoc.getItemValueDouble("Paivakapasiteetti"));
					tp.setAikataulu(tpdoc.getItemValueInteger("Aikataulu"));
					tp.setNaytalakanassa("1".equals(tpdoc.getItemValueString("NaytaLakanassa")));
					tp.setTyopisteid(tpdoc.getItemValueString("tyopisteid"));
					String tpid = tpdoc.getItemValueString("TyopisteID");
					tyopistemap.put(tpid, tp);
					
					tpdoc.recycle();
					tpdoc = null;
				}
				 
				nextve = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}
			Basics.incinerate(vec,haku,db);
		}
		catch(Exception e){
			e.printStackTrace();
		}
		
		return tyopistemap;
	}
	
	public List<String> getLakanapisteet(){
		List<String> lakanapisteet = new Vector<String>();
		if(valittu_tuoteryhma != null){
			List<String> lista = new Vector<String>();
			List<Tuotantostep> tyopistelista = this.getTyopisteet_tuoteryhmittain().get(valittu_tuoteryhma);
			Collections.sort(tyopistelista,Tuotannonohjaus.TUOTANTOSTEPVERTAILU);
			for(Tuotantostep tp: tyopistelista){
				lista.add(tp.getOtsikko() + "|" + tp.getTyopisteid());
}
			return lista;
		}
		return lakanapisteet;
	}
	
	private void alusta_tyopisteet_tuoteryhmittain(){

		HashMap<String,Tyopiste> tyopistemap = tyopistemap();
		HashMap<String,List<String>> tuoteryhmalistat = tuoteryhmalistat();
//		List<String> poa = tuoteryhmalistat.get("POA");
//		List<String> hdf = tuoteryhmalistat.get("HDF");
//		List<String> vienti = tuoteryhmalistat.get("VIENTI");
//		List<String> paneeli = tuoteryhmalistat.get("PANEELI");
		
		//Mik‰li tuoteryhm‰listat eiv‰t ole valmiit niin t‰ydennet‰‰n
		try{
			Basics p = new Basics();
			Database db = p.getDatabase();
			View haku = db.getView("TuotantostepitbyTuotantopolkuID");
			haku.setAutoUpdate(false);
			ViewEntryCollection vec = haku.getAllEntries();
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextve = null;
			while (ve!=null) {
				if (ve.isDocument() && ve.isValid()) {
					Document tpdoc = ve.getDocument();

					String poistettu = tpdoc.getItemValueString("poistettu");
					if("".equals(poistettu.trim())){
						
						String tuotantopolkuid = tpdoc.getItemValueString("tuotantopolkuid");
						
						String tuoteryhma = null;
						for(String key: tuoteryhmalistat.keySet()){
							List<String> tuoteryhmalista = tuoteryhmalistat.get(key);
							if(tuoteryhmalista.contains(tuotantopolkuid)){
								tuoteryhma = key;
							}
						}
						 
						List<Tuotantostep> aktiivinen_lista = this.getTyopisteet_tuoteryhmittain().get(tuoteryhma);
						if(aktiivinen_lista == null){
							aktiivinen_lista = new Vector<Tuotantostep>();
						}
						
						String tyopisteid = tpdoc.getItemValueString("tyopisteid");
						
						
						Tyopiste tp = tyopistemap.get(tyopisteid);
						if(tp != null){
							boolean on_jo_listalla = false;
							for(Tuotantostep tyopiste_listalla: aktiivinen_lista){
								if(tyopiste_listalla.getTyopisteid().equals(tyopisteid)){
									on_jo_listalla = true;
								}
							}
							if(!on_jo_listalla){
								Tuotantostep ts = new Tuotantostep();
								ts.setJarjestys(tpdoc.getItemValueDouble("jarjestys"));
								ts.setOtsikko(tp.getNimi());
								ts.setTyopisteid(tyopisteid);
								aktiivinen_lista.add(ts);
								this.getTyopisteet_tuoteryhmittain().put(tuoteryhma, aktiivinen_lista);
							}
						}
					}
					tpdoc.recycle();
					tpdoc = null;
				}
				nextve = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}
			Basics.incinerate(vec,haku,db);
		}
		catch(Exception e){
			e.printStackTrace();
		}
//		try{
//			List<String> tyopisteet = new Vector<String>();
//			Basics p = new Basics();
//			Database db = p.getDatabase();
//			View haku = db.getView("TuotantostepitbyTuotantopolkuID");
//			haku.setAutoUpdate(false);
//			ViewEntryCollection vec = haku.getAllEntries();
//			ViewEntry ve = vec.getFirstEntry();
//			ViewEntry nextve = null;
//			while (ve!=null) {
//				if (ve.isDocument() && ve.isValid()) {
//					Document tpdoc = ve.getDocument();
//					String tuotantopolkuid = tpdoc.getItemValueString("tuotantopolkuid");
//					String tyopisteid = tpdoc.getItemValueString("tyopisteid");
//					Tyopiste tp = tyopistemap.get(tyopisteid);
//					if(tp != null){
//						if(aktiivinen_lista.contains(tuotantopolkuid)){
//							if(!tyopisteet.contains(tyopisteid)){
//								lakanapisteet.add(tp.getNimi()+"|"+tyopisteid);
//								tyopisteet.add(tyopisteid);
//							}
//						}
//					}
//					tpdoc.recycle();
//					tpdoc = null;
//				}
//				nextve = vec.getNextEntry(ve);
//				ve.recycle();
//				ve = null;
//				ve = nextve;
//			}
//			Basics.incinerate(vec,haku,db);
//		}
//		catch(Exception e){
//			e.printStackTrace();
//		}
	}
	
	private void alusta(){
			rivit = new Vector<Lakanarivi>();
			HashMap<String,Lakanarivi> lisatyt = new HashMap<String,Lakanarivi>();
			Tuotannonohjaus to = (Tuotannonohjaus) FacesContext.getCurrentInstance()
		       .getApplication().getVariableResolver()
	.resolveVariable(FacesContext.getCurrentInstance(), "To");

			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm");
			for (Solutyo element : to.getTyot()) {
				String oviid = element.getOviid();
				
				if (oviid.length()>32){
					//koitetaan saada karmit ja kynnykset samalle riville
					oviid=oviid.substring(0,32);
				}
				Lakanarivi lr = null;
				
				if (!lisatyt.containsKey(oviid)){
					lr = new Lakanarivi();
					lr.setOviid(oviid);
					lr.setTuote(element.getOvinumero());
					lr.setKpl(element.getKpl());
					lr.setKuvaus(element.getKuvaus());
					lr.setTuotantopolkuid(element.getTuotantopolkuid());
					lr.setTuotantosarjan_nimi(to.haesarjaotsikko2(element.getTuotantosarjaid()));
					lr.setOvitunniste(element.getOvinumero());
					Calendar three_months_ago = Calendar.getInstance();
					three_months_ago.add(Calendar.DAY_OF_YEAR, -90);
					boolean vanhentunut = false;
					if(element.getDeadline() != null){
						if(element.getDeadline().before(three_months_ago.getTime())){
							vanhentunut = true;
						}
					}
//					lisatyt.put(oviid,lr);
					if (to.getEracache().containsKey(element.getTilausid()) && !vanhentunut) {
						Era era = to.getEracache().get(element.getTilausid());
						try{
							int num = Integer.parseInt(era.getToimitusviikko());
							String formatted = String.format("%02d", num);
							String vko = era.getToimitusvuosi() + "/"+formatted;
							if (!getViikot().contains(vko)) {
								getViikot().add(vko);
							}
							lr.setVko(vko);
							
							

							String pallo = element.varikoodi_palautustarkistuksella(to);
							String kommentti = this.hae_kommentti(element,sdf);
							lr.getPallot().put(element.getTyopisteid(),pallo);
							lr.getKommentit().put(element.getTyopisteid(),kommentti);
							lr.getLisakommentit().put(element.getTyopisteid(),element.hae_lisakommentti());
							lisatyt.put(oviid,lr);
						}
						catch(Exception e){
							
						}
					}
				} else {
					lr =  lisatyt.get(oviid);
				}
								
				lr.getTilat().put(element.getTyopisteid(), element.varikoodi());
				if (element.getKuitattu()==null){
					lr.getMyohassa().put(element.getTyopisteid(), element.isMyohassa());
				}
				
				
			}
			for(Map.Entry<String, Lakanarivi> rivi : lisatyt.entrySet()){
				rivit.add(rivi.getValue());
			}
			if (rivit!=null) {
				Collections.sort(rivit,VKOVERTAILU);
			}
			if (viikot!=null) {
				Collections.sort(viikot);
			}
			
		
	}
	
	
	
	private String hae_kommentti(Solutyo element, SimpleDateFormat sdf) {
		String ret = "";
		if (element.getKeskeytetty()!=null) {
			for(String s : element.getKommentit()) {
				ret+=s+"\n";
			}
		} 
		if (element.getKuitattu()!=null){
			ret+="\n"+element.getKuittaaja() + " " +sdf.format(element.getKuitattu());
		}
		if (element.getPalautuskommentti()!=null){

			if(element.getPalautettu_vaiheesta().equals(element.getTuotantostepid())){
				ret+="\n"+element.getPalautuskommentti();
			}
		}
		if(element.getDeadline() != null){

			ret+="\nsuunniteltu deadline: " + sdf.format(element.getDeadline());
		}
		return ret;
	}

	public double pistemittari(String tyopisteid) {
		double ret = 0;
		double yht = 0;
		for(Lakanarivi lar : suodatettu()){
			if (lar.getMyohassa().containsKey(tyopisteid)){
				if (lar.getMyohassa().get(tyopisteid)){
					ret++;
				}
				yht++;
			}
		}
		if (yht>=1){
			ret = (yht-ret) / yht * 100.0;
		} else {
			ret = 100;
		}
		return ret;
		
	}
	
	private HashMap<String,List<String>> tuoteryhmalistat(){
		HashMap<String,List<String>> listat = new HashMap<String,List<String>>();
//		List<String> poa = Arrays.asList("E5185409E86CB9C0C22584D5002C8196","C21C5F7AF9E3426BC22584E90044BE9F","95F77BC88FF0B5EEC225856500283761","D7F0DF2EBF9C0F20C2258743002F2E62");
//		List<String> hdf = Arrays.asList("313C9E2DAF567E38C22584D5002C0536","B9F26567537BC778C22584E90045536E","B9F26567537BC778C22584E90045536E","B9F26567537BC778C22584E90045536E");
//		List<String> vienti = Arrays.asList("58810D9833189272C2258611003F171D");
//		List<String> paneeli = Arrays.asList("3D5D41650B0540EFC22584E90032B2C1","F07CCE0A9446E28CC22584D5002C97BE","3878D8FCDA8E21A8C22584E90045E401");
		List<String> poa = Arrays.asList("E5185409E86CB9C0C22584D5002C8196","95F77BC88FF0B5EEC225856500283761","C21C5F7AF9E3426BC22584E90044BE9F");
		List<String> hdf = Arrays.asList("313C9E2DAF567E38C22584D5002C0536","D7F0DF2EBF9C0F20C2258743002F2E62","B9F26567537BC778C22584E90045536E","64D8495B9F1AC747C22585740036BAB7","7A2131195F7DEAC6C225874A00442FAA");
		List<String> vienti = Arrays.asList("58810D9833189272C2258611003F171D","B9F26567537BC778C22584E90045536E","64D8495B9F1AC747C22585740036BAB7","7A2131195F7DEAC6C225874A00442FAA");
		List<String> paneeli = Arrays.asList("3D5D41650B0540EFC22584E90032B2C1","F07CCE0A9446E28CC22584D5002C97BE","3878D8FCDA8E21A8C22584E90045E401");
		listat.put("POA", poa);
		listat.put("HDF", hdf);
		listat.put("VIENTI", vienti);
		listat.put("PANEELI", paneeli);
		return listat;
	}
	
	public Vector<Lakanarivi> suodatettu() {
		Vector<Lakanarivi>ret = new Vector<Lakanarivi>();
		
		//Eri tuoteryhmiin kuuluvat tuotantopolut listoina
		HashMap<String,List<String>> tuoteryhmalistat = tuoteryhmalistat();
		List<String> poa = tuoteryhmalistat.get("POA");
		List<String> hdf = tuoteryhmalistat.get("HDF");
		List<String> vienti = tuoteryhmalistat.get("VIENTI");
		List<String> paneeli = tuoteryhmalistat.get("PANEELI");
		
		for(Lakanarivi lr : getRivit()){
			boolean lisaa = true;

		 	if("POA".equals(this.getValittu_tuoteryhma())){
		 		if(!poa.contains(lr.getTuotantopolkuid())){
		 			lisaa = false;
		 		}
		 	}
		 	if("HDF".equals(this.getValittu_tuoteryhma())){
		 		if(!hdf.contains(lr.getTuotantopolkuid())){
		 			lisaa = false;
		 		}
		 	}
		 	if("VIENTI".equals(this.getValittu_tuoteryhma())){
		 		if(!vienti.contains(lr.getTuotantopolkuid())){
		 			lisaa = false;
		 		}
		 	}
		 	if("PANEELI".equals(this.getValittu_tuoteryhma())){
		 		if(!paneeli.contains(lr.getTuotantopolkuid())){
		 			lisaa = false;
		 		}
		 	}
			if (!"Valitse vko".equals(getValittuvko())){
				if (!lr.getVko().equals(getValittuvko())){
					lisaa = false;
				}
			}
			if (!"".equals(getHaku())){
				if(
						!lr.getTuote().toLowerCase().contains(getHaku().toLowerCase())
						&&
						!lr.getTuotantosarjan_nimi().toLowerCase().contains(getHaku().toLowerCase())
				) {
					lisaa = false;
				}
			}
			if (lisaa) {
				ret.add(lr);
			}
		 	
		}
		return ret;
			
	}
	public void lajittelevko(){
	
		Collections.sort(rivit,VKOVERTAILU);
	}
	public void lajittele(String tyopisteid){
		for(Lakanarivi lr : getRivit()){
			lr.setLajittelusarake(tyopisteid);
		}
		Collections.sort(rivit,SARAKEVERTAILU);
	}
	public static Comparator<Lakanarivi> VKOVERTAILU=new Comparator<Lakanarivi>() {
		public int compare(Lakanarivi t1,Lakanarivi t2) {
			if (t1.getVko().equals(t2.getVko())) {
				return t1.getTuote().compareTo(t2.getTuote());
			} else {
				return t1.getVko().compareTo(t2.getVko());
			}
			
		}
	};
		
	public static Comparator<Lakanarivi> SARAKEVERTAILU=new Comparator<Lakanarivi>() {
		public int compare(Lakanarivi t1,Lakanarivi t2) {
			int result = 0;
			if (t1!=null && t2!=null) {
				String sarake = t1.getLajittelusarake();
				if (t1.getTilat().containsKey(sarake) && t2.getTilat().containsKey(sarake)){
					return (t1.getTilat().get(sarake).compareTo(t2.getTilat().get(sarake)));
				}
				
				if (t1.getTilat().containsKey(sarake) &&  (!t2.getTilat().containsKey(sarake))) {
					return -1;
				}
				if (t2.getTilat().containsKey(sarake) &&  (!t1.getTilat().containsKey(sarake))) {
					return 1;
				}
					
			}
			
			return result;

		}
	};
	public Vector<Lakanarivi> getRivit() {
		if (rivit==null){
			rivit=new Vector<Lakanarivi>();
		}
		return rivit;
	}
	public void setRivit(Vector<Lakanarivi> rivit) {
		this.rivit = rivit;
	}
	public Vector<String> getViikot() {
		if (viikot==null){
			viikot = new Vector<String>();
			viikot.add("Valitse vko");
//			viikot.add("T‰n‰‰n");
		}
		return viikot;
	}
	public void setViikot(Vector<String> viikot) {
		this.viikot = viikot;
	}
	public String getValittuvko() {
		if (valittuvko==null){
			valittuvko="Valitse vko";
		}
		return valittuvko;
	}
	public void setValittuvko(String valittuvko) {
		this.valittuvko = valittuvko;
	}
	public String getHaku() {
		if (haku==null){
			haku="";
		}
		return haku;
	}
	public void setHaku(String haku) {
		this.haku = haku;
	}

}
