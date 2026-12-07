package fi.edux;

import java.io.Serializable;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.TreeMap;
import java.util.Vector;

import javax.faces.context.FacesContext;

import fi.edux.Tilauskanta.Tilaussarja_wrapper;
import fi.edux.Tilauskanta.Tilaussisalto;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.Session;
import lotus.domino.View;

public class Sarja implements Serializable {
	private static final long serialVersionUID = 1L;
	private String sarjaid;
	private double jarjestys;
	private String nimi;
	private double ovia;
	private String kuvaus;
	private double siirra_monta_paivaa;
	private boolean naytaerittely;
	private HashMap<String, Tuotetiedot> tuotteet;
	private String tila;
	private String toimitusviikko;
	
	public List<Tuotetietorivi> hae_tuotteet_tilauksittain(Tuotannonohjaus to){
		double index2 = 0;
		List<Tuotetietorivi> tuotteet_tilauksittain = new Vector<Tuotetietorivi>();
		String vastaanotto_lasit_tyopisteid = "14901A6058A5925AC22587360037C43A";
		String vastaanotto_kehat_tyopisteid = "B2CBB0CFCB540CDEC22587360037EDE2";
		String vastaanotto_karmit_tyopisteid = "D0D7CF8798EB1D22C2258736003665C5";
		String vastaanotto_alumiinit_tyopisteid = "606E1BA59F768D69C22587360037D679";
		String katkonta_tyopisteid = "606E1BA59F768D69C22587360037D679";
		try{
			TreeMap<String,Tuotetietorivi> tuotteet_tilauksittain_map = new TreeMap<String,Tuotetietorivi>();
			for(Tuotetiedot tt: this.getTuotteet().values()){
				String vastaanotto_lasit = "";
				String vastaanotto_kehat = "";
				String vastaanotto_karmit = "";
				String vastaanotto_alumiinit = "";
				String katkonta = "";
				String lisakommentti_lasit = "";
				String lisakommentti_kehat = "";
				String lisakommentti_karmit = "";
				String lisakommentti_alumiinit = "";
				String lisakommentti_katkonta = "";
				String kommentti_lasit = "";
				String kommentti_kehat = "";
				String kommentti_karmit = "";
				String kommentti_alumiinit = "";
				String kommentti_katkonta = "";
				Tuotantopolku tp = to.getTuotantopolut().get(tt.getTuotantopolkuid());
//				if(showprint){
//					System.out.println("tp: " + tp);
//				}
				
				if(tp != null){
					for(String key2: tp.getStepit().keySet()){
						Tuotantostep ts = tp.getStepit().get(key2);
						if(vastaanotto_lasit_tyopisteid.equals(ts.getTyopisteid())){
							Solutyo st = to.getTyot_by_oviid_tuotantostepid().get(tt.getId()+ts.getId());
//							System.out.println("1. " + tt.getId()+ts.getId());
							if(st != null){
								vastaanotto_lasit = st.varikoodi_palautustarkistuksella(to);
								lisakommentti_lasit = st.hae_lisakommentti();
								kommentti_lasit = st.hae_kommentti();
							}
						}
						if(vastaanotto_kehat_tyopisteid.equals(ts.getTyopisteid())){
							Solutyo st = to.getTyot_by_oviid_tuotantostepid().get(tt.getId()+ts.getId());
//							System.out.println("2. " + tt.getId()+ts.getId());
							if(st != null){
								vastaanotto_kehat = st.varikoodi_palautustarkistuksella(to);
								lisakommentti_kehat = st.hae_lisakommentti();
								kommentti_kehat = st.hae_kommentti();
							}
						}
						if(vastaanotto_karmit_tyopisteid.equals(ts.getTyopisteid())){
							Solutyo st = to.getTyot_by_oviid_tuotantostepid().get(tt.getId()+ts.getId());
//							System.out.println("3. " + tt.getId()+ts.getId());
							if(st != null){
								vastaanotto_karmit = st.varikoodi_palautustarkistuksella(to);
								lisakommentti_karmit = st.hae_lisakommentti();
								kommentti_karmit = st.hae_kommentti();
							}
						}
						if(vastaanotto_alumiinit_tyopisteid.equals(ts.getTyopisteid())){
							Solutyo st = to.getTyot_by_oviid_tuotantostepid().get(tt.getId()+ts.getId());
//							System.out.println("4. " + tt.getId()+ts.getId());
							if(st != null){
								vastaanotto_alumiinit = st.varikoodi_palautustarkistuksella(to);
								lisakommentti_alumiinit = st.hae_lisakommentti();
								kommentti_alumiinit = st.hae_kommentti();
							}
						}
						if(katkonta_tyopisteid.equals(ts.getTyopisteid())){
							Solutyo st = to.getTyot_by_oviid_tuotantostepid().get(tt.getId()+ts.getId());
//							System.out.println("4. " + tt.getId()+ts.getId());
							if(st != null){
								katkonta = st.varikoodi_palautustarkistuksella(to);
								lisakommentti_katkonta = st.hae_lisakommentti();
								kommentti_katkonta = st.hae_kommentti();
							}
						}
					}
				}
					
				Tuotetietorivi ttr = Tuotetietorivi.luo_tuotetietorivi(tt);
				if(ttr != null){
					ttr.setTila(this.getTila());
					ttr.setViikko(this.getToimitusviikko());
					
					ttr.setVastaanotto_alumiinit(vastaanotto_alumiinit);
					ttr.setVastaanotto_karmit(vastaanotto_karmit);
					ttr.setVastaanotto_kehat(vastaanotto_kehat);
					ttr.setVastaanotto_lasit(vastaanotto_lasit);
					ttr.setKatkonta(katkonta);
					ttr.setLisakommentti_alumiinit(lisakommentti_alumiinit);
					ttr.setLisakommentti_karmit(lisakommentti_karmit);
					ttr.setLisakommentti_kehat(lisakommentti_kehat);
					ttr.setLisakommentti_lasit(lisakommentti_lasit);
					ttr.setLisakommentti_katkonta(lisakommentti_katkonta);
					ttr.setKommentti_alumiinit(kommentti_alumiinit);
					ttr.setKommentti_karmit(kommentti_karmit);
					ttr.setKommentti_kehat(kommentti_kehat);
					ttr.setKommentti_lasit(kommentti_lasit);
					ttr.setKommentti_katkonta(kommentti_katkonta);
					String hakusana = ttr.getTilausnumero() + "-" + ttr.getRakenne();
					Tuotetietorivi ttr_summa = tuotteet_tilauksittain_map.get(hakusana);
					if(ttr_summa == null){
						tuotteet_tilauksittain_map.put(hakusana, ttr);
					}
					else{
						ttr_summa.setKpl(ttr_summa.getKpl() + ttr.getKpl());
						tuotteet_tilauksittain_map.put(hakusana, ttr_summa);
					}
				}
				++index2;
			}
			tuotteet_tilauksittain.addAll(tuotteet_tilauksittain_map.values());
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return tuotteet_tilauksittain;
	}
	
	public static List<Tuotetietorivi> hae_tilaussarjan_tuotteet(
			Tilauskanta tk, 
			Tilaussarja_wrapper tsw, 
			View tyotbyoviid, 
			View ovetbyoviid
		){
		List<Tuotetietorivi> tuotteet_tilauksittain = new Vector<Tuotetietorivi>();
		String vastaanotto_lasit_tyopisteid = "14901A6058A5925AC22587360037C43A";
		String vastaanotto_kehat_tyopisteid = "B2CBB0CFCB540CDEC22587360037EDE2";
		String vastaanotto_karmit_tyopisteid = "D0D7CF8798EB1D22C2258736003665C5";
		String vastaanotto_alumiinit_tyopisteid = "606E1BA59F768D69C22587360037D679";
		String katkonta_tyopisteid = "606E1BA59F768D69C22587360037D679";
		try{
			TreeMap<String,Tuotetietorivi> tuotteet_tilauksittain_map = new TreeMap<String,Tuotetietorivi>();
			List<Tilaussisalto> sisalto = tk.getOvetbytilaussarjaid().get(tsw.getTilaussarjaid());
			if(sisalto != null){
				for(Tilaussisalto tilaussisalto: sisalto){
//					System.out.println("tilaussisalto.getOviid(): " + tilaussisalto.getOviid());
					Document tyodoc = tyotbyoviid.getDocumentByKey(tilaussisalto.getOviid(),true);
					Document ovidoc = ovetbyoviid.getDocumentByKey(tilaussisalto.getOviid(),true);
					if(tyodoc != null && ovidoc != null){
//						System.out.println("in1");
						String vastaanotto_lasit = "lightgrey";
						String vastaanotto_kehat = "lightgrey";
						String vastaanotto_karmit = "lightgrey";
						String vastaanotto_alumiinit = "lightgrey";
						String katkonta = "lightgrey";
//						vastaanotto_lasit = "";
//						vastaanotto_kehat = "";
//						vastaanotto_karmit = "";
//						vastaanotto_alumiinit = "";
//						katkonta = "";
						String lisakommentti_lasit = "";
						String lisakommentti_kehat = "";
						String lisakommentti_karmit = "";
						String lisakommentti_alumiinit = "";
						String lisakommentti_katkonta = "";
						String kommentti_lasit = "";
						String kommentti_kehat = "";
						String kommentti_karmit = "";
						String kommentti_alumiinit = "";
						String kommentti_katkonta = "";
						Tuotantopolku tp = tk.getTuotantopolut().get(tyodoc.getItemValueString("tuotantopolkuid"));
//						if(showprint){
//							System.out.println("tp: " + tp);
//						}
						
						if(tp != null){
//							System.out.println("in2");
							for(String key2: tp.getStepit().keySet()){
								Tuotantostep ts = tp.getStepit().get(key2);
								Solutyo st = Tuotannonohjaus_cacheton.hae_tyo_viivakoodilla2(tk.getTuotantopolut(), ovidoc, tyodoc, ts.getTyopisteid());
								if(vastaanotto_lasit_tyopisteid.equals(ts.getTyopisteid())){
//									System.out.println("1. " + tt.getId()+ts.getId());
									if(st != null){
//										if(tsw.getSarjan_nimi().toLowerCase().contains("hdf 44 sarja 5")){
//											System.out.println("tilaussisalto.getOviid()" + tilaussisalto.getOviid());
//										}
										vastaanotto_lasit = st.varikoodi_palautustarkistuksella2(tk);
										lisakommentti_lasit = st.hae_lisakommentti();
										kommentti_lasit = st.hae_kommentti();
									}
								}
								if(vastaanotto_kehat_tyopisteid.equals(ts.getTyopisteid())){
//									System.out.println("2. " + tt.getId()+ts.getId());
									if(st != null){
										vastaanotto_kehat = st.varikoodi_palautustarkistuksella2(tk);
										lisakommentti_kehat = st.hae_lisakommentti();
										kommentti_kehat = st.hae_kommentti();
									}
								}
								if(vastaanotto_karmit_tyopisteid.equals(ts.getTyopisteid())){
//									System.out.println("3. " + tt.getId()+ts.getId());
									if(st != null){
										vastaanotto_karmit = st.varikoodi_palautustarkistuksella2(tk);
										lisakommentti_karmit = st.hae_lisakommentti();
										kommentti_karmit = st.hae_kommentti();
									}
								}
								if(vastaanotto_alumiinit_tyopisteid.equals(ts.getTyopisteid())){
//									System.out.println("4. " + tt.getId()+ts.getId());
									if(st != null){
										vastaanotto_alumiinit = st.varikoodi_palautustarkistuksella2(tk);
										lisakommentti_alumiinit = st.hae_lisakommentti();
										kommentti_alumiinit = st.hae_kommentti();
									}
								}
								if(katkonta_tyopisteid.equals(ts.getTyopisteid())){
//									System.out.println("4. " + tt.getId()+ts.getId());
									if(st != null){
										katkonta = st.varikoodi_palautustarkistuksella2(tk);
										lisakommentti_katkonta = st.hae_lisakommentti();
										kommentti_katkonta = st.hae_kommentti();
									}
								}
							}
						}

//						if(tsw.getSarjan_nimi().toLowerCase().contains("hdf 44 sarja 5")){
//							System.out.println("tarkistetaan: " + vastaanotto_lasit + " - " + tilaussisalto.getTilausnumero()+"/"+tilaussisalto.getNro());
//						}	
						Tuotetietorivi ttr = Tuotetietorivi.luo_tuotetietorivi2(ovidoc,tilaussisalto.getTilausnumero());
						if(ttr != null){
//							ttr.setTila(this.getTila());
//							ttr.setViikko(this.getToimitusviikko());
							
							ttr.setVastaanotto_alumiinit(vastaanotto_alumiinit);
							ttr.setVastaanotto_karmit(vastaanotto_karmit);
							ttr.setVastaanotto_kehat(vastaanotto_kehat);
							ttr.setVastaanotto_lasit(vastaanotto_lasit);
							ttr.setKatkonta(katkonta);
							ttr.setLisakommentti_alumiinit(lisakommentti_alumiinit);
							ttr.setLisakommentti_karmit(lisakommentti_karmit);
							ttr.setLisakommentti_kehat(lisakommentti_kehat);
							ttr.setLisakommentti_lasit(lisakommentti_lasit);
							ttr.setLisakommentti_katkonta(lisakommentti_katkonta);
							ttr.setKommentti_alumiinit(kommentti_alumiinit);
							ttr.setKommentti_karmit(kommentti_karmit);
							ttr.setKommentti_kehat(kommentti_kehat);
							ttr.setKommentti_lasit(kommentti_lasit);
							ttr.setKommentti_katkonta(kommentti_katkonta);
							String hakusana = ttr.getTilausnumero() + "-" + ttr.getRakenne();
//							if(tsw.getSarjan_nimi().toLowerCase().contains("hdf 44 sarja 5")){
//								System.out.println("hakusana: " + hakusana);
//							}
							Tuotetietorivi ttr_summa = tuotteet_tilauksittain_map.get(hakusana);
							if(ttr_summa == null){
								tuotteet_tilauksittain_map.put(hakusana, ttr);
							}
							else{
								ttr_summa.setKpl(ttr_summa.getKpl() + ttr.getKpl());
								tuotteet_tilauksittain_map.put(hakusana, ttr_summa);
							}
						}
						tyodoc.recycle();
						ovidoc.recycle();
					}
					break;
				}
			}
			tuotteet_tilauksittain.addAll(tuotteet_tilauksittain_map.values());
		}
		catch(Exception e){
			e.printStackTrace();
		} 
//		System.out.println("rivit: " + tuotteet_tilauksittain.size());
		return tuotteet_tilauksittain;
	}

	public String getToimitusviikko() {
		return toimitusviikko;
	}

	public void setToimitusviikko(String toimitusviikko) {
		this.toimitusviikko = toimitusviikko;
	}
	
	
	public String getTila() {
		return tila;
	}

	public void setTila(String tila) {
		this.tila = tila;
	}

	public double getSiirra_monta_paivaa() {
		return siirra_monta_paivaa;
	}

	public void setSiirra_monta_paivaa(double siirra_monta_paivaa) {
		this.siirra_monta_paivaa = siirra_monta_paivaa;
	}

	public Sarja() {
		// TODO Auto-generated constructor stub
	}

	public String getSarjaid() {
		if(sarjaid==null){
			sarjaid="";
		}
		return sarjaid;
	}

	public void setSarjaid(String sarjaid) {
		this.sarjaid = sarjaid;
	}

	
	public double getJarjestys() {
		return jarjestys;
	}

	public void setJarjestys(double jarjestys) {
		this.jarjestys = jarjestys;
	}

	public String getNimi() {
		if (nimi==null){
			nimi="";
		}
		return nimi;
	}

	public void setNimi(String nimi) {
		this.nimi = nimi;
	}

	public double getOvia() {
		return ovia;
	}

	public void setOvia(double ovia) {
		this.ovia = ovia;
	}

	public String getKuvaus() {
		if (kuvaus==null){
			kuvaus="";
		}
		return kuvaus;
	}

	public void setKuvaus(String kuvaus) {
		this.kuvaus = kuvaus;
	}

	public boolean isNaytaerittely() {
		return naytaerittely;
	}

	public void setNaytaerittely(boolean naytaerittely) {
		this.naytaerittely = naytaerittely;
	}
	public HashMap<String, Tuotetiedot> getTuotteet() {
		if (tuotteet==null){
			tuotteet = new HashMap<String,Tuotetiedot>();
		}
		return tuotteet;
	}

	public void setTuotteet(HashMap<String, Tuotetiedot> tuotteet) {
		this.tuotteet = tuotteet;
	}
	

	private String kiireellinen;

	public String getKiireellinen() {
		return kiireellinen;
	}

	public void setKiireellinen(String kiireellinen) {
		this.kiireellinen = kiireellinen;
	}
	
}
