package fi.edux;

import java.io.Serializable;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.Session;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;

public class Lavakuittaukset2 implements Serializable{
	private static final long serialVersionUID = 1L;
	
	private String tilausnumero;
	private String valittu_lavaid;
	private List<Lavakuittaukset3> lavat;
	private List<Lavakuittaukset3> lavat2;
	
	public List<Lavakuittaukset3> getLavat2() {
		if(lavat2 == null){
			lavat2 = new Vector<Lavakuittaukset3>();
		}
		return lavat2;
	}
	public void setLavat2(List<Lavakuittaukset3> lavat2) {
		this.lavat2 = lavat2;
	}
	public String getValittu_lavaid() {
		return valittu_lavaid;
	}
	public void setValittu_lavaid(String valittu_lavaid) {
		this.valittu_lavaid = valittu_lavaid;
	}
	public String getTilausnumero() {
		return tilausnumero;
	}
	public void setTilausnumero(String tilausnumero) {
		this.tilausnumero = tilausnumero;
	}
	public List<Lavakuittaukset3> getLavat() {
		if(lavat == null){
			lavat = new Vector<Lavakuittaukset3>();
		}
		return lavat;
	}
	public void setLavat(List<Lavakuittaukset3> lavat) {
		this.lavat = lavat;
	}
	
	public void clear(){
		this.getLavat().clear();
		this.setTilausnumero(null);
		this.setValittu_lavaid(null);
	}
	
	public void tallenna_lava(String lisatietoja, Lavakuittaukset3 lava){
		String lavaid = this.getValittu_lavaid();
		lava.tallenna_lava(lisatietoja);
		this.getLavat().clear();
		this.getLavat2().clear();
		this.alusta(this.getTilausnumero(),null);
		this.valitse_lava(lavaid);
//		String lavaid = this.getValittu_lavaid();
//		this.clear();
//		this.setValittu_lavaid(lavaid);
	}

	public void poista_koko_lava(Lavakuittaukset3 lava) {
		lava.poista_koko_lava(lava.getLavaid());
		this.getLavat().remove(lava);
		this.setValittu_lavaid(null);
		this.getLavat2().clear();
	}
	

	private static String parse_lavatyyppi(String lavaleveys, String lavapituus){
		if("1200".equals(lavapituus) && "800".equals(lavaleveys)){
			return "tyyppi1";
		}
		if("1200".equals(lavapituus) && "1000".equals(lavaleveys)){
			return "tyyppi2";
		}
		if("2100".equals(lavapituus) && "600".equals(lavaleveys)){
			return "tyyppi3";
		}
		if("2100".equals(lavapituus) && "800".equals(lavaleveys)){
			return "tyyppi4";
		}
		if("2100".equals(lavapituus) && "900".equals(lavaleveys)){
			return "tyyppi5";
		}
		if("2100".equals(lavapituus) && "1000".equals(lavaleveys)){
			return "tyyppi6";
		}
		return null;
	}
	

	
	public void korjaa_lavamitat(){
//		Basics basics = new Basics();
//		Database db = null;
//		View view = null;
//		Document doc = null;
//		ViewEntryCollection vec = null;
//		ViewEntry ve = null;
//		ViewEntry ve_next = null;
//		try{
//			db = basics.getSession().getDatabase("", "edux/tuotanto.nsf");
////			db = basics.getSession().getCurrentDatabase();
//			view = db.getView("lavatbytilausnumero");
//			vec = view.getAllEntries();
//			ve = vec.getFirstEntry();
////			Calendar tanaan = Calendar.getInstance();
//			boolean muutos_tehty = false;
//			while(ve != null){
//				if(ve.isDocument()){
//					doc = ve.getDocument();
////					Calendar created = Calendar.getInstance();
//					String lavaleveys = doc.getItemValueString("lavaleveys");
//					String lavapituus = doc.getItemValueString("lavapituus");
//					String lavakorkeus = doc.getItemValueString("lavakorkeus");
//					String muu_leveys = doc.getItemValueString("muu_leveys");
//					String pituudet_muutettu = doc.getItemValueString("pituudet_muutettu");
//					try{
//						Integer lavakorkeus2 = Integer.parseInt(lavakorkeus);
//						if(lavakorkeus2 != null){
//							if(lavakorkeus2 < 30){
//								lavakorkeus = lavakorkeus + "0";
//								doc.replaceItemValue("lavakorkeus", lavakorkeus);
//								doc.save();
//							}
//						}
//					}
//					catch(Exception e){
//						e.printStackTrace();
//					}
////					System.out.println("lavaleveys: " + lavaleveys);
////					if("".equals(pituudet_muutettu)){
////						if(lavaleveys.length()> 2){
//////							System.out.println("lavaleveys2: " + lavaleveys);
////							lavaleveys = lavaleveys.substring(0, lavaleveys.length()-1);
//////							System.out.println("lavaleveys3: " + lavaleveys);
////							
////						}
////						if(lavapituus.length()> 3){
////							lavapituus = lavapituus.substring(0, lavapituus.length()-1);
////						}
////						if(lavakorkeus.length()> 2){
////							lavakorkeus = lavakorkeus.substring(0, lavakorkeus.length()-1);
////						}
////						if(muu_leveys.length()> 2){
////							muu_leveys = muu_leveys.substring(0, muu_leveys.length()-1);
////						}
////						doc.replaceItemValue("lavaleveys", lavaleveys);
////						doc.replaceItemValue("lavapituus", lavapituus);
////						doc.replaceItemValue("lavakorkeus", lavakorkeus);
////						doc.replaceItemValue("muu_leveys", muu_leveys);
////						doc.replaceItemValue("pituudet_muutettu", "Kyllä");
////						doc.save();
////						muutos_tehty = true;
////					}
//				}
//				ve_next = vec.getNextEntry(ve);
//				ve.recycle();
//				ve = ve_next;
////				if(muutos_tehty){
////					break;
////				}
//			}
//		}
//		catch(Exception e){
//			e.printStackTrace();
//		}
//		Basics.incinerate(ve,ve_next,doc,vec,view,db);
	}
	
	public void alusta(String til_nro, String valittu_lavaid){

		this.setTilausnumero(til_nro);
		Basics p = new Basics();
		Session session = p.getSession();
		View view1 = null;
		Document ovidoc = null;
		Document tilausdoc = null;
		View view2 = null;
		Database db = null;
		DocumentCollection lavat_dc = null;
		Document lavadoc = null;
		Document lavadoc_next = null;
		DocumentCollection lavalinkit_dc = null;
		Document lavalinkkidoc = null;
		Document lavalinkkidoc_next = null;
		DocumentCollection lavasijoitus_dc = null;
		Document lavasijoitusdoc = null;
		Document lavasijoitusdoc_next = null;
		Database aikatauludb = null;
		View view3 = null;
		View view4 = null;
		View view5 = null;
		View view6 = null;
		try {
			db = p.getDatabase();
			view1 = db.getView("lavatbytilausnumero");
			view1.refresh();
			view6 = db.getView("lavatbylavaid");
			view6.refresh();
			view2 = db.getView("lavasijoitusbylavaid");
			view2.refresh();
			view5 = db.getView("lavalinkit");
			view5.refresh();

			aikatauludb = session.getDatabase("", "Edux/ovihallinta.nsf");
			view3 = aikatauludb.getView("(ovetbyOviID)");
			view3.setAutoUpdate(false);
			view4 = aikatauludb.getView("tilauksetbyTilausID");
			view4.setAutoUpdate(false);

			List<String> lavaidt = new Vector<String>();
			lavalinkit_dc = view5.getAllDocumentsByKey(til_nro,true);
			lavalinkkidoc = lavalinkit_dc.getFirstDocument();
			while(lavalinkkidoc != null){
				String tilausnumero = lavalinkkidoc.getItemValueString("tilausnumero");
				String lavaid = lavalinkkidoc.getItemValueString("lavaid");
				lavaidt.add(lavaid);
				lavalinkkidoc_next = lavalinkit_dc.getNextDocument(lavalinkkidoc);
				lavalinkkidoc.recycle();
				lavalinkkidoc = lavalinkkidoc_next;
			}

			lavat_dc = view1.getAllDocumentsByKey(til_nro,true);
			lavadoc = lavat_dc.getFirstDocument();
			while(lavadoc != null){
				String lavaid = lavadoc.getItemValueString("id");
				lavaidt.add(lavaid);
				lavadoc_next = lavat_dc.getNextDocument(lavadoc);
				lavadoc.recycle();
				lavadoc = lavadoc_next;
			}
			
			for(String lavaid: lavaidt){
				lavadoc = view6.getDocumentByKey(lavaid,true);
				if(lavadoc != null){
//					String lavaid = lavadoc.getItemValueString("id");
					String lisatiedot = lavadoc.getItemValueString("lisatiedot");
					String lahetyslupa = lavadoc.getItemValueString("lahetyslupa");
					String lavatyyppi2 = lavadoc.getItemValueString("lavatyyppi2");
					String lavanumero = lavadoc.getItemValueString("lavanumero");

					String lavaleveys = lavadoc.getItemValueString("lavaleveys");
					String lavapituus = lavadoc.getItemValueString("lavapituus");
					String lavakorkeus = lavadoc.getItemValueString("lavakorkeus");
					String lavapaino = lavadoc.getItemValueString("lavapaino");
					String muu_leveys = lavadoc.getItemValueString("muu_leveys");
					
					
					
					int lavoitettu_jo = 0;
					Lavakuittaukset3 lk = new Lavakuittaukset3();
					lk.setLavaleveys(lavaleveys);
					lk.setLavakorkeus(lavakorkeus);
					//lk.setLavapaino(lavapaino);
					String lavatyyppi = "";
					if("".equals(muu_leveys)){
						lavatyyppi = Lavakuittaukset2.parse_lavatyyppi(lavaleveys, lavapituus);
					}
					else{
						lavatyyppi = "muu";
						lk.setMuu_leveys(lavaleveys);
						lk.setMuu_pituus(lavapituus);
					}
					lk.setLavatyyppi(lavatyyppi);
					lk.setLavaid(lavaid);
					lk.setLavanumero(lavanumero);
					lk.setLisatiedot(lisatiedot);
					lk.setLahetyslupa(lahetyslupa);
					lk.setLavatyyppi2(lavatyyppi2);
					this.getLavat().add(lk);
					lavasijoitus_dc = view2.getAllDocumentsByKey(lavaid,true);
					lavasijoitusdoc = lavasijoitus_dc.getFirstDocument();
					while(lavasijoitusdoc != null){
						String oviid = lavasijoitusdoc.getItemValueString("oviid");
						ovidoc = view3.getDocumentByKey(oviid,true);


						int lavoitettu = lavasijoitusdoc.getItemValueInteger("kpl");
						lavoitettu_jo = lavoitettu_jo + lavoitettu;
						
						if(ovidoc != null){
							String viivakoodi = ovidoc.getItemValueString("viivakoodi");
							lk.getViivakoodit().add(viivakoodi);
							String tilausid = ovidoc.getItemValueString("tilausid");
							
							HashMap<String,String> oven_tiedot = lk.getOven_tiedot_by_viivakoodi().get(viivakoodi);
							if(oven_tiedot == null){
								oven_tiedot = new HashMap<String,String>();
								lk.getOven_tiedot_by_viivakoodi().put(viivakoodi, oven_tiedot);
							}

							int kuittausmaara = lk.hae_kuittausmaara(viivakoodi);
							oven_tiedot.put("kuitattu", Integer.toString(kuittausmaara));
							int kpl = ovidoc.getItemValueInteger("kpl");
							String rivi = Integer.toString(ovidoc.getItemValueInteger("nro"));
							if(rivi.length() < 2){
								rivi = "0" + rivi;
							}
							tilausdoc = view4.getDocumentByKey(tilausid, true);
							if(tilausdoc != null){
								oven_tiedot.put("kpl", Integer.toString(kpl));
//								String tilausnumero = tilausdoc.getItemValueString("tilausnumero");
								oven_tiedot.put("lavoitettu_jo", Integer.toString(lavoitettu_jo));
								oven_tiedot.put("tilausnumero", tilausnumero);
								oven_tiedot.put("rivi", rivi);
								String ovitunniste = tilausnumero + "/" + rivi;
								oven_tiedot.put("ovitunniste", ovitunniste);
								tilausdoc.recycle();
							}

							String ovileveys = Lavakuittaukset.stripNonDigits(ovidoc.getItemValueString("ovileveys"));
							String ovikorkeus = Lavakuittaukset.stripNonDigits(ovidoc.getItemValueString("ovikorkeus"));
							oven_tiedot.put("ovileveys", ovileveys);
							oven_tiedot.put("ovikorkeus", ovikorkeus);
						}
						
						lavasijoitusdoc_next = lavasijoitus_dc.getNextDocument(lavasijoitusdoc);
						lavasijoitusdoc.recycle();
						lavasijoitusdoc = lavasijoitusdoc_next;
					}
					

					
				}
			}
			//System.out.println("valittu_lavaid: " + valittu_lavaid);
			if(valittu_lavaid != null && !"".equals(valittu_lavaid)){
				for(Lavakuittaukset3 lk: this.getLavat()){
					if(valittu_lavaid.equals(lk.getLavaid())){
						this.setValittu_lavaid(lk.getLavaid());
						this.getLavat2().add(lk);
						break;
					}
				}
			}
			else{
				for(Lavakuittaukset3 lk: this.getLavat()){
					this.setValittu_lavaid(lk.getLavaid());
					this.getLavat2().add(lk);
					break;
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(lavalinkkidoc,lavalinkkidoc_next,lavalinkit_dc,tilausdoc,lavasijoitusdoc,lavasijoitusdoc_next,lavasijoitus_dc,lavadoc,lavadoc_next,lavat_dc,ovidoc, view1, view2, view3,view4, view6, db, aikatauludb);
	}
	 
	public void valitse_lava(String lavaid){
		this.setValittu_lavaid(lavaid);
		this.getLavat2().clear();
		for(Lavakuittaukset3 lava: this.getLavat()){
			if(lava.getLavaid().equals(this.getValittu_lavaid())){
				this.getLavat2().add(lava);
			}
		}
	}
}
