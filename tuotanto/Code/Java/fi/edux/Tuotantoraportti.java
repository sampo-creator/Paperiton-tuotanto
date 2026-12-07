package fi.edux;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.NotesException;
import lotus.domino.Session;
import lotus.domino.View;

public class Tuotantoraportti implements Serializable {
	private static final long serialVersionUID = 1L;
	private Date alku;
	private Date loppu;
	private String vko;
	private String vuosi;
	private String asiakas;
	private Vector<String>loki;
	private TreeMap<String,Tuotantoviikko> raportti;
	
	public Tuotantoraportti() {
	
	}
	
	public List<Tuotantoviikko> raportti(Tuotannonohjaus to){
		TreeMap<String,Tuotantoviikko> raportti = new TreeMap<String,Tuotantoviikko>();
		for(Solutyo tyo: to.getTyot()){
			Tuotantoviikko tuotantoviikko = raportti.get(tyo.getVko());
			if(tuotantoviikko == null){
				tuotantoviikko = new Tuotantoviikko();
				tuotantoviikko.setVko(tyo.getVko());
			}
			Date deadline = tyo.getVahvistettu();
			if(tyo.getVahvistettu() == null){
				deadline = tyo.getDeadline();
			}
			boolean ajoissa = false;
			if(tyo.getKuitattu() != null && deadline != null){
				if(tyo.getKuitattu().before(deadline)){
					ajoissa = true;
				}
			}
			if(ajoissa){
				tuotantoviikko.setAjoissa(tuotantoviikko.getAjoissa()+1);
			}
			else{
				tuotantoviikko.setMyohassa(tuotantoviikko.getMyohassa()+1);
			}
			raportti.put(tyo.getVko(), tuotantoviikko);
		}
		List<Tuotantoviikko> tuotantoviikot_jarjestyksessa = new Vector<Tuotantoviikko>();
		tuotantoviikot_jarjestyksessa.addAll(raportti.values());
		return tuotantoviikot_jarjestyksessa;
	}
	
	private void Varmuushaku() {
		//Haetaan tiettyjen työpisteiden toimitusvarmuus valitulta ajanjaksolta
		//Esimerkkinä nyt Lähettämö: F6614D5BACAF2323C22584D5002F2F5E
	}
	
	public void Hae() {
			Basics perus = new Basics();
			//Database db = perus.getDatabase();
			DocumentCollection coll;
			try {
				Session session = perus.getSession();
				Database aikatauludb = session.getDatabase("", "Edux/ovihallinta.nsf");
				Database tuotanto = session.getDatabase("", "edux/tuotanto.nsf");
				View ovihaku = aikatauludb.getView("(ovetbyTilausID)");
				ovihaku.setAutoUpdate(false);
				View tyohaku = tuotanto.getView("TyotbyOviID");
				tyohaku.setAutoUpdate(false);
				View stephaku = tuotanto.getView("Tuotantostephaku");
				View tyopistehaku = tuotanto.getView("Tyopistehaku");
				setLoki(null);
				String wxf ="yyyyww";
				SimpleDateFormat weekfmt = new SimpleDateFormat(wxf,Locale.GERMAN);
				String alkuvko = weekfmt.format(getAlku());
				/*
				 * 	String hakulause = "Form=\"Tilaus\" & @TextToNumber(Toimitusvuosi)>2019 & (!@IsAvailable($Conflict)) & Tila*=\"Toimitettu\":\"Laskutettu\":\"Tilausvahvistus\":\"Tilaus\":\"Tuotannossa\" & Tilausvahvistus!=\"\"";
				hakulause+=" & @TextToNumber(Toimitusvuosi+@Right(\"0\"+Toimitusviikko;2))>=" +alkuvko;
				hakulause+=" & !@IsError(@TextToNumber(Toimitusviikko)) & !@IsError(@TextToNumber(Toimitusvuosi))";
				 */
				String hakulause = "Form=\"Tilaus\" & Toimitusvuosi=\""+getVuosi()+"\" & (!@IsAvailable($Conflict)) & Tila*=\"Toimitettu\":\"Laskutettu\":\"Tilausvahvistus\":\"Tilaus\":\"Tuotannossa\" & Tilausvahvistus!=\"\"";
				hakulause+=" & Toimitusviikko=\""+getVko()+"\"";
				TreeMap<String,Integer>tilataulukko=new TreeMap<String,Integer>();
				tilataulukko.put("Toimitettu", 0);
				tilataulukko.put("Kesken", 0);
				coll = aikatauludb.search(hakulause,null,0);
				TreeMap<String,Tuotantoviikko> viikot = new TreeMap<String,Tuotantoviikko>();
				viikot.put("Toimitettu", new Tuotantoviikko());
				viikot.put("Kesken", new Tuotantoviikko());
				
				getLoki().add("Tilauksia yhteensä " + Integer.toString(coll.getCount()));
				Document doc = coll.getFirstDocument();
				while(doc!=null){
					
//					String vko = doc.getItemValueString("Toimitusvuosi") + "/" + doc.getItemValueString("Toimitusviikko");
//					if (!viikot.containsKey(vko)){
//						viikot.put(vko, new Tuotantoviikko());
//					}
					Date toimitettu = Basics.KenttatoDate(doc, "Toimitettupvm");
					String tila = "Kesken";
					if (toimitettu!=null){
						tila = "Toimitettu";
					}
					tilataulukko.put(tila, tilataulukko.get(tila)+1);
					String tilausid = doc.getItemValueString("TilausID");
					if (!"".equals(tilausid)){
						//Haetaan tilauksen ovet
						DocumentCollection ovet = ovihaku.getAllDocumentsByKey(tilausid,true);
						Document ovidoc = ovet.getFirstDocument();
						while(ovidoc!=null){
							
							if (!ovidoc.hasItem("$Conflict")){
								String oviid = ovidoc.getItemValueString("OviID");
								double kpl = ovidoc.getItemValueDouble("Kpl");
								if (oviid.length()>1){
									String oviluokka = ovidoc.getItemValueString("Oviluokka");
//									viikot.get(tila).tyopistetaulu.Lisaa(oviluokka, kpl);
									/*
									 *
									 * //haetaan oveen liittyvä työkirjaus. Jätetään vielä karmi- ja kynnyskirjaukset hakematta
									 * 				Document tyodoc = tyohaku.getDocumentByKey(oviid,true);
									if (tyodoc!=null){
										Vector<String> kuittaukset = tyodoc.getItemValue("Kuittaukset");
										for(String kuittaus : kuittaukset){
											String[] value_split = kuittaus.split("\\|");
											//tuotantostepid|kuittauspv|kuittaaja
											int sarakei = 0;
											String tsid ="";
											String kuittauspv ="";
											String kuittaaja="";
											String kone="";
											for (String sarakearvo : value_split){
												sarakei++;
												if (sarakei==1){
													tsid=sarakearvo;
												}
												if (sarakei==2){
													kuittauspv=sarakearvo;
												}
												if (sarakei==3){
													kuittaaja=sarakearvo;
												}
												if (sarakei==4){
													kone=sarakearvo;
												}
												//haetaan tuotantostepin perusteella työpisteen nimi
												if (tsid.length()>0){
//													String tyopistenimi = to.haeTyopistenimi_byStepid(tsid);
													Document stepdoc = stephaku.getDocumentByKey(tsid,true);
													if (stepdoc!=null){
														String tyopisteid = stepdoc.getItemValueString("TyopisteID");
														if (tyopisteid.length()>0){
															Document pistedoc = tyopistehaku.getDocumentByKey(tyopisteid,true);
															if (pistedoc!=null){
																tsid = pistedoc.getItemValueString("Nimi");
																Basics.incinerate(pistedoc);
															}
														}
														Basics.incinerate(stepdoc);
													}
													viikot.get(vko).tyopistetaulu.Lisaa(tsid, kpl);
												}
												
											}
										}
										Basics.incinerate(tyodoc);
									}
									 */
									
					
								}
							}
							
							
							
							Document nextovi = ovet.getNextDocument(ovidoc);
							ovidoc.recycle();
							ovidoc = null;
							ovidoc = nextovi;
						}
					}
					
//					ToimitettuPvm
					Document nextd = coll.getNextDocument(doc);
					doc.recycle();
					doc = null;
					doc = nextd;
				}
				setRaportti(viikot);
				for(Map.Entry<String, Integer> entry : tilataulukko.entrySet()){
					getLoki().add(entry.getKey() + " " + Integer.toString(entry.getValue()));
				}
			} catch (NotesException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
			
			
	}
	
	public Date getAlku() {
		if (alku==null) {
			Calendar alkaa = Calendar.getInstance();
			alkaa.set(Calendar.DAY_OF_MONTH, 1);
			alku = alkaa.getTime();
		
		}
		return alku;
	}

	public void setAlku(Date alku) {
		this.alku = alku;
	}

	public Date getLoppu() {
		if (loppu==null) {
			Calendar loppuu = Calendar.getInstance();
			loppuu.add(Calendar.MONTH, 1);
			loppuu.set(Calendar.DAY_OF_MONTH, 1);
			loppuu.add(Calendar.DAY_OF_YEAR, -1);
			loppu = loppuu.getTime();
	
		}
		return loppu;
	}

	public void setLoppu(Date loppu) {
		this.loppu = loppu;
	}
	
	public String getVuosi() {
		if (vuosi==null) {
			vuosi = Integer.toString(Calendar.getInstance().get(Calendar.YEAR));	
		}
		return vuosi;
	}
	public void setVuosi(String vuosi) {
		this.vuosi = vuosi;
	}
	public String getVko() {
		if (vko==null){
			Calendar cal = Calendar.getInstance();
			cal.add(Calendar.DAY_OF_YEAR, -7);
			vko = Integer.toString(cal.get(Calendar.WEEK_OF_YEAR));
		}
		return vko;
	}
	public void setVko(String vko) {
		this.vko = vko;
	}
	public String getAsiakas() {
		if (asiakas==null){
			asiakas = "Kaikki";
		}
		return asiakas;
	}
	public void setAsiakas(String asiakas) {
		this.asiakas = asiakas;
	}
	public Vector<String> getLoki() {
		if (loki==null){
			loki=new Vector<String>();
		}
		return loki;
	}

	public void setLoki(Vector<String> loki) {
		this.loki = loki;
	}
	
	
	public TreeMap<String, Tuotantoviikko> getRaportti() {
		if (raportti==null){
			raportti = new TreeMap<String,Tuotantoviikko>();
		}
		return raportti;
	}
	public void setRaportti(TreeMap<String, Tuotantoviikko> raportti) {
		this.raportti = raportti;
	}

//
//	private class Tuotantoviikko implements Serializable {
//		private static final long serialVersionUID = 1L;
//		
//		private double myohassa;
//		private double ajoissa;
//		private String vko;
//		
//		
//		public String getVko() {
//			return vko;
//		}
//		public void setVko(String vko) {
//			this.vko = vko;
//		}
//		//		public String otsikko;
////		public Tulostaulu tyopistetaulu;
////		public Tulostaulu tuotetaulu;
////		public Tuotantoviikko(){
////			tyopistetaulu = new Tulostaulu();
////			tyopistetaulu.sisalto = new TreeMap<String,Double>();
////			tuotetaulu = new Tulostaulu();
////			tuotetaulu.sisalto = new TreeMap<String,Double>();
////		}
////		public String getOtsikko() {
////			return otsikko;
////		}
////		public void setOtsikko(String otsikko) {
////			this.otsikko = otsikko;
////		}
////		public Tulostaulu getTyopistetaulu() {
////			return tyopistetaulu;
////		}
////		public void setTyopistetaulu(Tulostaulu tyopistetaulu) {
////			this.tyopistetaulu = tyopistetaulu;
////		}
////		public Tulostaulu getTuotetaulu() {
////			return tuotetaulu;
////		}
////		public void setTuotetaulu(Tulostaulu tuotetaulu) {
////			this.tuotetaulu = tuotetaulu;
////		}
//		public double getMyohassa() {
//			return myohassa;
//		}
//		public void setMyohassa(double myohassa) {
//			this.myohassa = myohassa;
//		}
//		public double getAjoissa() {
//			return ajoissa;
//		}
//		public void setAjoissa(double ajoissa) {
//			this.ajoissa = ajoissa;
//		}
//		public double toimitusvarmuus(){
//			return this.getAjoissa()/(this.getMyohassa()+this.getAjoissa());
//		}
//		
//		
//	}
	private class Tulostaulu implements Serializable {
		private static final long serialVersionUID = 1L;
		public TreeMap<String, Double> sisalto;
		public void Lisaa(String nimi,double kpl){
			if (!sisalto.containsKey(nimi)){
				sisalto.put(nimi, kpl);
			} else {
				sisalto.put(nimi, sisalto.get(nimi)+kpl);
			}
		}
		public TreeMap<String, Double> getSisalto() {
			return sisalto;
		}
		public void setSisalto(TreeMap<String, Double> sisalto) {
			this.sisalto = sisalto;
		}
		
	}
	
	
}
