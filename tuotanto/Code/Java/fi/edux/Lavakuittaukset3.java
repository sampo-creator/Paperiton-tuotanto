package fi.edux;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.NotesException;
import lotus.domino.Session;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;

public class Lavakuittaukset3 implements Serializable{
	private static final long serialVersionUID = 1L;
	
	private List<String> viivakoodit;
	private HashMap<String,HashMap<String,String>> oven_tiedot_by_viivakoodi;
	private String lavatyyppi;
	private String lavatyyppi2;
	private String lavanumero;
	private String lisatiedot;
	private String lahetyslupa;
	private String merkki;
	private String lavaid;
	private String muu_leveys;
	private String muu_pituus;
	private String lavaleveys;
	private String lavakorkeus;
	private String lavapaino;
	
	

	
	
	public String getLavatyyppi2() {
		return lavatyyppi2;
	}

	public void setLavatyyppi2(String lavatyyppi2) {
		this.lavatyyppi2 = lavatyyppi2;
	}

	public String getMerkki() {
		return merkki;
	}

	public void setMerkki(String merkki) {
		this.merkki = merkki;
	}

	public String getLavapaino() {
		if (lavapaino == null) {
			lavapaino = "";
		}
		
		return lavapaino;
	}

	public void setLavapaino(String lavapaino) {
		this.lavapaino = lavapaino;
	}

	public String getLavakorkeus() {
		if (lavakorkeus == null) {
			lavakorkeus = "";
		}
		
		return lavakorkeus;
	}

	public void setLavakorkeus(String lavakorkeus) {
		this.lavakorkeus = lavakorkeus;
	}

	public String getLavaleveys() {
		if(lavaleveys == null){
			lavaleveys = "80";
		}
		return lavaleveys;
	}

	public void setLavaleveys(String lavaleveys) {
		this.lavaleveys = lavaleveys;
	}

	public String getMuu_leveys() {
		return muu_leveys;
	}

	public void setMuu_leveys(String muu_leveys) {
		this.muu_leveys = muu_leveys;
	}


	public String getMuu_pituus() {
		return muu_pituus;
	}

	public void setMuu_pituus(String muu_pituus) {
		this.muu_pituus = muu_pituus;
	}

	public String getLavaid() {
		return lavaid;
	}

	public void setLavaid(String lavaid) {
		this.lavaid = lavaid;
	}

	public String getLisatiedot() {
		return lisatiedot;
	}

	public void setLisatiedot(String lisatiedot) {
		this.lisatiedot = lisatiedot;
	}

	public String getLahetyslupa() {
		return lahetyslupa;
	}

	public void setLahetyslupa(String lahetyslupa) {
		this.lahetyslupa = lahetyslupa;
	}

	public String getLavatyyppi() {
		return lavatyyppi;
	}

	public void setLavatyyppi(String lavatyyppi) {
		this.lavatyyppi = lavatyyppi;
	}

	public String getLavanumero() {
		return lavanumero;
	}

	public void setLavanumero(String lavanumero) {
		this.lavanumero = lavanumero;
	}

	public HashMap<String, HashMap<String,String>> getOven_tiedot_by_viivakoodi() {
		if(oven_tiedot_by_viivakoodi == null){
			oven_tiedot_by_viivakoodi = new HashMap<String, HashMap<String,String>>();
		}
		return oven_tiedot_by_viivakoodi;
	}

	public void setOven_tiedot_by_viivakoodi(
			HashMap<String, HashMap<String,String>> oven_tiedot_by_viivakoodi) {
		this.oven_tiedot_by_viivakoodi = oven_tiedot_by_viivakoodi;
	}

	public List<String> getViivakoodit() {
		if(viivakoodit == null){
			viivakoodit = new Vector<String>();
		}
		return viivakoodit;
	}

	public void setViivakoodit(List<String> viivakoodit) {
		this.viivakoodit = viivakoodit;
	}
	
	private String lavapituusByTyyppi(String lavatyyppi){
		HashMap<String,String> lavapituusbytyyppi = new HashMap<String,String>();
		lavapituusbytyyppi.put("tyyppi1", "1200");
		lavapituusbytyyppi.put("tyyppi2", "1200");
		lavapituusbytyyppi.put("tyyppi3", "2100");
		lavapituusbytyyppi.put("tyyppi4", "2100");
		lavapituusbytyyppi.put("tyyppi5", "2100");
		lavapituusbytyyppi.put("tyyppi6", "2100");
		return lavapituusbytyyppi.get(lavatyyppi);
	}

	private String lavaleveysByTyyppi(String lavatyyppi){
		HashMap<String,String> lavaleveysbytyyppi = new HashMap<String,String>();
		lavaleveysbytyyppi.put("tyyppi1", "800");
		lavaleveysbytyyppi.put("tyyppi2", "1000");
		lavaleveysbytyyppi.put("tyyppi3", "600");
		lavaleveysbytyyppi.put("tyyppi4", "800");
		lavaleveysbytyyppi.put("tyyppi5", "900");
		lavaleveysbytyyppi.put("tyyppi6", "1000");
		return lavaleveysbytyyppi.get(lavatyyppi);
	}
	
	public void tyhjenna_viivakoodit(){
		this.getViivakoodit().clear();
	}
	
	public void poista_viivakoodi(int indeksi){
		this.getViivakoodit().remove(indeksi);
	}
	
	private void uusi_lava(Session session, Database db, View lavatbylavaid, String lavatyyppi,String muu_leveys,String muu_pituus, String muu_korkeus, String lisatietoja){
//		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		try{
			Document uusi_lava = lavatbylavaid.getDocumentByKey(this.getLavaid());
			if(uusi_lava != null){
//				uusi_lava.replaceItemValue("form","lava");
				uusi_lava.replaceItemValue("lavaleveys",this.lavaleveysByTyyppi(lavatyyppi));
				uusi_lava.replaceItemValue("lavapituus",this.lavapituusByTyyppi(lavatyyppi));
				if("muu".equals(lavatyyppi)){
					uusi_lava.replaceItemValue("lavaleveys",muu_leveys);
					uusi_lava.replaceItemValue("lavapituus",muu_pituus);
				}
//				uusi_lava.replaceItemValue("luontiaika", session.createDateTime(Calendar.getInstance().getTime()));
//				uusi_lava.replaceItemValue("luontiaika_string", sdf.format(Calendar.getInstance().getTime()));
				uusi_lava.replaceItemValue("lavakorkeus",muu_korkeus);
				uusi_lava.replaceItemValue("lavapaino",lavapaino);
				uusi_lava.replaceItemValue("muu_leveys",muu_leveys);
				uusi_lava.replaceItemValue("lahetyslupa",lahetyslupa);
				uusi_lava.replaceItemValue("lavatyyppi2",lavatyyppi2);
				uusi_lava.replaceItemValue("merkki",merkki);
//				uusi_lava.replaceItemValue("tilausnumero",tilausnumero);
				uusi_lava.replaceItemValue("lisatiedot",lisatietoja);
//				uusi_lava.replaceItemValue("lavanumero","Lava " + lavanumero);
//				uusi_lava.computeWithForm(false,false);
				uusi_lava.save();
			}
			
			Raportointirivi rr = Tuotannonohjaus_cacheton.hae_raportointirivi_lavoitus();
			Tuotannonohjaus_cacheton.raportoi_tyopisteen_tilanne(rr);
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}

	
	public void tallenna_lava(String lisatietoja){
		String lavatyyppi = "muu";
		String muu_leveys = this.getLavaleveys();
		String muu_pituus = Lavakuittaukset.hae_korkein_ovi(this.getOven_tiedot_by_viivakoodi());
		
		String muu_korkeus = this.getLavakorkeus();
		if (muu_korkeus == null || muu_korkeus.trim().isEmpty()|| "0".equals(muu_korkeus.trim())) {
		    muu_korkeus = Lavakuittaukset.hae_levein_ovi(this.getOven_tiedot_by_viivakoodi());
		}
		
		
		
		//String muu_korkeus = Lavakuittaukset.hae_levein_ovi(this.getOven_tiedot_by_viivakoodi());
		this.poista_lavakuittaukset(this.getLavaid());
		HashMap<String,String> kaikki_tilausnumerot = new HashMap<String,String>();
		Basics basics = new Basics();
		Database db = basics.getDatabase();
		View lavatbylavaid = null;
		Document lavalinkkidoc = null;
		try{
			lavatbylavaid = db.getView("lavatbylavaid");
		Session session = basics.getSession();
//		HashMap<String, String> valinnat = hae_otsikot();
		List<Lavasijoitushaku> lavasijoitushaut = Lavasijoitus.hae_oviidt_viivakoodella(this.getViivakoodit());
//		HashMap<String,List<String>> oviidt = new HashMap<String,List<String>>();
		String tilausnumero = null;
//		boolean norjan_lava = false;
		if(lavasijoitushaut.size() > 0){
			Lavasijoitushaku lsh = lavasijoitushaut.get(0);
			tilausnumero = lsh.getTilausnumero();
			kaikki_tilausnumerot.put(tilausnumero, tilausnumero);
//			if(lsh.getOviidt().size() > 0){
//				String oviid = (String) lsh.getOviidt().keySet().toArray()[0];
////				norjan_lava = this.on_norjan_lava(oviid,valinnat);
////				oviidt.putAll(lsh.getOviidt());
//			}
		}
		//asetetaan tilausnumero, kaikilla ovilla sama
//		for(String oviid: oviidt.keySet()){
//			tilausnumero = oviidt.get(oviid).get(0);
////			kaikki_tilausnumerot.put(tilausnumero, tilausnumero);
//			norjan_lava = this.on_norjan_lava(oviid,valinnat);
//		}
//		System.out.println("tilausnumero: " + tilausnumero);
		if(tilausnumero != null){
			for(Lavasijoitushaku lsh2: lavasijoitushaut){
				this.tarkista_tilauksen_lavoitustilanne(lsh2);
			}
			String lavanumero = this.hae_lavanumero(db,tilausnumero);
//			boolean lavanumero_ok = false;
//			if(norjan_lava){
//				if(lavanumero_kasisyotto != null){
//					if(lavanumero_kasisyotto > 0){
////						lavanumero_ok = true;
//						lavanumero = Integer.toString((int)(double)lavanumero_kasisyotto);
//					}
//				}
//			}
//			else{
//				lavanumero_ok = true;
//			}
//			if(lavanumero_ok && db.getFilePath().contains("template")){
			String lavaid = this.getLavaid();
				this.uusi_lava(session, db, lavatbylavaid, lavatyyppi, muu_leveys,muu_pituus,muu_korkeus,lisatietoja);


				for(Lavasijoitushaku lsh2: lavasijoitushaut){
					for(String oviid: lsh2.getOviidt().keySet()){
						Integer viivakoodeja = lsh2.getOvia_by_oviid().get(oviid);
						if(viivakoodeja != null){
							for(int i = 0; i < viivakoodeja; ++i){
								Lavasijoitus lavasijoitus = new Lavasijoitus();
								lavasijoitus.setOviid(oviid);
								lavasijoitus.setLava(lavaid);
								lavasijoitus.setKpl(1);
								lavasijoitus.tallenna_uusi(db);
							}
						}
					}
				}
				
//				for(String oviid: oviidt.keySet()){
//					List<String> tilausnumerot = oviidt.get(oviid);
//					for(String tilnro: tilausnumerot){
//						Lavasijoitus lavasijoitus = new Lavasijoitus();
//						lavasijoitus.setOviid(oviid);
//						lavasijoitus.setLava(lavaid);
//						lavasijoitus.setKpl(1);
//						lavasijoitus.tallenna_uusi(db);
//					}
//				}

				//Luodaan linkkidokumentteja jos lavalla useita eri tilausnumeroita
				//Linkkidokumentti luodaan kaikille muille tilausnumeroille paitsi sille jota
				//varten lavadokumentti luodaaan
				for(String til_nro: kaikki_tilausnumerot.keySet()){
					if(!til_nro.equals(tilausnumero)){
						lavalinkkidoc = db.createDocument();
						lavalinkkidoc.replaceItemValue("form", "lavalinkki");
						lavalinkkidoc.replaceItemValue("tilausnumero", til_nro);
						lavalinkkidoc.replaceItemValue("lavaid", lavaid);
						lavalinkkidoc.computeWithForm(false, false);
						lavalinkkidoc.save();
					}
				}
				
				String lavakoko = "";
				if("muu".equals(lavatyyppi)){
					lavakoko = muu_leveys + "x" + muu_pituus;
				}
				else{
					lavakoko =this.lavaleveysByTyyppi(lavatyyppi) + "x" + this.lavapituusByTyyppi(lavatyyppi);
				}
				StringBuilder sb = new StringBuilder();
				for(String viivakoodi: this.getViivakoodit()){
					sb.append(viivakoodi);
					sb.append(", ");
				}
				if(sb.length() > 0){
					sb.deleteCharAt(sb.length()-1);
				}
				String kuittaustiedot = "Tilausnumero: " + tilausnumero + ", Lavakoko: " + lavakoko + ", Viivakoodit: " + sb.toString();
				Lavakuittausrivi lkr = new Lavakuittausrivi();
				lkr.setLavaid(lavaid);
				lkr.setLavatyyppi(lavakoko);
				lkr.setTilausnumero(tilausnumero + " (lava" + lavanumero + ")");
				lkr.setViivakoodit(sb.toString());
				lkr.setLisatiedot(lisatietoja);
//				System.out.println("this.getViivakoodit(): " + this.getViivakoodit().size());
				lkr.tayta_sisalto(this.getViivakoodit());
				lkr.setYhteensa(this.getViivakoodit().size());
//				System.out.println("lkr.getViivakoodilista(): " + lkr.getViivakoodilista().size());
//				this.getViimeisimmat_kuittaukset().add(0,lkr);
				this.getViivakoodit().clear();
				this.getOven_tiedot_by_viivakoodi().clear();
//			}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		Basics.incinerate(db,lavatbylavaid,lavalinkkidoc);
	}
	
//	public void tallenna_lava(String lavatyyppi,String muu_leveys,String muu_pituus, String lisatietoja, Double lavanumero_kasisyotto){
//		this.poista_lavakuittaukset(this.getLavaid());
//		HashMap<String,String> kaikki_tilausnumerot = new HashMap<String,String>();
//		Basics basics = new Basics();
//		Database db = basics.getDatabase();
//		View lavatbylavaid = null;
//		Document lavalinkkidoc = null;
//		try{
//			lavatbylavaid = db.getView("lavatbylavaid");
//		Session session = basics.getSession();
//		HashMap<String, String> valinnat = hae_otsikot();
//		List<Lavasijoitushaku> lavasijoitushaut = Lavasijoitus.hae_oviidt_viivakoodella(this.getViivakoodit());
//		String tilausnumero = null;
//		boolean norjan_lava = false;
//		if(lavasijoitushaut.size() > 0){
//			Lavasijoitushaku lsh = lavasijoitushaut.get(0);
//			tilausnumero = lsh.getTilausnumero();
//			kaikki_tilausnumerot.put(tilausnumero, tilausnumero);
//			if(lsh.getOviidt().size() > 0){
//				String oviid = (String) lsh.getOviidt().keySet().toArray()[0];
//				norjan_lava = this.on_norjan_lava(oviid,valinnat);
//			}
//		}
//		if(tilausnumero != null){
//			for(Lavasijoitushaku lsh2: lavasijoitushaut){
//				this.tarkista_tilauksen_lavoitustilanne(lsh2);
//			}
//			String lavanumero = this.hae_lavanumero(db,tilausnumero);
//			if(norjan_lava){
//				if(lavanumero_kasisyotto != null){
//					if(lavanumero_kasisyotto > 0){
//						lavanumero = Integer.toString((int)(double)lavanumero_kasisyotto);
//					}
//				}
//			}
//			String lavaid = this.getLavaid();
//				this.uusi_lava(session, db, lavatbylavaid, lavatyyppi,tilausnumero,lavanumero,muu_leveys,muu_pituus,lisatietoja);
//
//
//				for(Lavasijoitushaku lsh2: lavasijoitushaut){
//					for(String oviid: lsh2.getOviidt().keySet()){
//						Integer viivakoodeja = lsh2.getOvia_by_oviid().get(oviid);
//						if(viivakoodeja != null){
//							for(int i = 0; i < viivakoodeja; ++i){
//								Lavasijoitus lavasijoitus = new Lavasijoitus();
//								lavasijoitus.setOviid(oviid);
//								lavasijoitus.setLava(lavaid);
//								lavasijoitus.setKpl(1);
//								lavasijoitus.tallenna_uusi(db);
//							}
//						}
//					}
//				}
//
//				//Luodaan linkkidokumentteja jos lavalla useita eri tilausnumeroita
//				//Linkkidokumentti luodaan kaikille muille tilausnumeroille paitsi sille jota
//				//varten lavadokumentti luodaaan
//				for(String til_nro: kaikki_tilausnumerot.keySet()){
//					if(!til_nro.equals(tilausnumero)){
//						lavalinkkidoc = db.createDocument();
//						lavalinkkidoc.replaceItemValue("form", "lavalinkki");
//						lavalinkkidoc.replaceItemValue("tilausnumero", til_nro);
//						lavalinkkidoc.replaceItemValue("lavaid", lavaid);
//						lavalinkkidoc.computeWithForm(false, false);
//						lavalinkkidoc.save();
//					}
//				}
//				
//				String lavakoko = "";
//				if("muu".equals(lavatyyppi)){
//					lavakoko = muu_leveys + "x" + muu_pituus;
//				}
//				else{
//					lavakoko =this.lavaleveysByTyyppi(lavatyyppi) + "x" + this.lavapituusByTyyppi(lavatyyppi);
//				}
//				StringBuilder sb = new StringBuilder();
//				for(String viivakoodi: this.getViivakoodit()){
//					sb.append(viivakoodi);
//					sb.append(", ");
//				}
//				if(sb.length() > 0){
//					sb.deleteCharAt(sb.length()-1);
//				}
//				String kuittaustiedot = "Tilausnumero: " + tilausnumero + ", Lavakoko: " + lavakoko + ", Viivakoodit: " + sb.toString();
//				Lavakuittausrivi lkr = new Lavakuittausrivi();
//				lkr.setLavaid(lavaid);
//				lkr.setLavatyyppi(lavakoko);
//				lkr.setTilausnumero(tilausnumero + " (lava" + lavanumero + ")");
//				lkr.setViivakoodit(sb.toString());
//				lkr.setLisatiedot(lisatietoja);
//				lkr.tayta_sisalto(this.getViivakoodit());
//				lkr.setYhteensa(this.getViivakoodit().size());
//				this.getViivakoodit().clear();
//				this.getOven_tiedot_by_viivakoodi().clear();
//			}
//		}
//		catch(Exception e){
//			e.printStackTrace();
//		}
//		Basics.incinerate(db,lavatbylavaid,lavalinkkidoc);
//	}

	private void tarkista_tilauksen_lavoitustilanne(Lavasijoitushaku lsh) {
		Basics basics = new Basics();
		Database db = null; 
		View view = null;
		DocumentCollection dc = null;
		Document doc = null;
		Document next_doc = null;
		double lavoitettu_jo = 0;
		try{
			db = basics.getDatabase();
			view = db.getView("lavasijoitusbyoviid");
			view.refresh();
			view.setAutoUpdate(false);
			for(String oviid: lsh.getOviidt().keySet()){
				dc = view.getAllDocumentsByKey(oviid,true);
				doc = dc.getFirstDocument();
				while(doc != null){
					
					double kpl = doc.getItemValueDouble("kpl");
					lavoitettu_jo += kpl;
					
					next_doc = dc.getNextDocument(doc);
					doc.recycle();
					doc = next_doc;
				}
			}
			double kuittaamatta = lsh.getOvia_yhteensa()-lavoitettu_jo-lsh.getKuitattavia();
//			System.out.println("lsh.getTilausnumero(): " + lsh.getTilausnumero());
//			System.out.println("lsh.getKuitattavia(): " + lsh.getKuitattavia());
//			System.out.println("lavoitettu_jo: " + lavoitettu_jo);
//			System.out.println("lsh.getOvia_yhteensa(): " + lsh.getOvia_yhteensa());
//			System.out.println("kuittaamatta: " + kuittaamatta);
			if(kuittaamatta < 1){
				Document kuittausdoc = db.createDocument();
				kuittausdoc.replaceItemValue("form", "tilauskuittaus");
				kuittausdoc.replaceItemValue("tilausid", lsh.getTilausid());
//				kuittausdoc.replaceItemValue("varastosiirto", "lavoitettu");
				kuittausdoc.replaceItemValue("merkki", lsh.getTilauksen_merkki());
				kuittausdoc.replaceItemValue("tilausnumero", lsh.getTilausnumero());
				kuittausdoc.replaceItemValue("tilausUNID", lsh.getTilausUNID());
				kuittausdoc.replaceItemValue("on_paivitetty_pronettiin", "Ei");
				kuittausdoc.computeWithForm(false, false);
				kuittausdoc.save();
				kuittausdoc.recycle();
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		Basics.incinerate(doc,next_doc,dc,view,db);
	}

	private boolean on_norjan_lava(String oviid,HashMap<String, String> valinnat) {
		boolean value = false;
		try{
			Basics basics = new Basics();
			Session session = basics.getSession();
			Database db = session.getDatabase("", "Edux/ovihallinta.nsf");
			View view1 = db.getView("ovetbyOviID");
			view1.setAutoUpdate(false);
//			System.out.println("oviid: " + oviid);
			Document doc = view1.getDocumentByKey(oviid,true);
			if(doc != null){
				String ovirakenneid = doc.getItemValueString("ovirakenne");
				String ovirakenne = valinnat.get(ovirakenneid);
				if(ovirakenne != null){
					if(ovirakenne.toLowerCase().contains("harmonie") || ovirakenne.toLowerCase().contains("basic")){
						value = true;
					}
				}
//				List<String> norjan_rakenteet = Arrays.asList();
//				if(norjan_rakenteet.contains(ovirakenne)){
//					return true;
//				}
				doc.recycle();
			}
			Basics.incinerate(view1,db);
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return value;
	}

	private String hae_lavanumero(Database db, String tilausnumero) {
		View view1 = null;
		DocumentCollection dc = null;
		try{
			view1 = db.getView("lavatbytilausnumero");
			dc = view1.getAllDocumentsByKey(tilausnumero,true);
			int lavanumero = dc.getCount()+1;
			return Integer.toString(lavanumero);
		}
		catch(Exception e){
			e.printStackTrace();
		}
		Basics.incinerate(dc,view1);
		return null;
	}

	public void poista_koko_lava(String lavaid) {
		this.poista_lavakuittaukset(lavaid, true);
	}

	public void poista_lavakuittaukset(String lavaid) {
		this.poista_lavakuittaukset(lavaid, false);
	}

	private void poista_lavakuittaukset(String lavaid, boolean poista_lava) {
		Database db = new Basics().getDatabase();
		View view1 = null;
		DocumentCollection dc = null;
		try{
			Document lavadoc = db.getDocumentByUNID(lavaid);
			if(lavadoc != null){

				if(poista_lava){
					lavadoc.replaceItemValue("form", "poisto");
					lavadoc.replaceItemValue("original_form", "lava");
					lavadoc.save();
				}
				
				view1 = db.getView("lavasijoitusbylavaid");
				dc = view1.getAllDocumentsByKey(lavaid,true);
				Document lavasijoitusdoc = dc.getFirstDocument();
				Document lavasijoitusdoc_next = null;
				while(lavasijoitusdoc != null){
					
					lavasijoitusdoc.replaceItemValue("form", "poisto");
					lavasijoitusdoc.replaceItemValue("original_form", "lavasijoitus");
					lavasijoitusdoc.save();
					
					lavasijoitusdoc_next = dc.getNextDocument(lavasijoitusdoc);
					lavasijoitusdoc.recycle();
					lavasijoitusdoc = lavasijoitusdoc_next;
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		Basics.incinerate(dc,view1,db);
	}
	

	public static HashMap<String, String> hae_otsikot() {
		HashMap<String, String> otsikot = new HashMap<String, String>();
		try {
			Session session = new Basics().getSession();
			Database db = session.getDatabase("", "Edux/ovihallinta.nsf");
			View valinnat = db.getView("(kaikkivalinnat)");
			ViewEntryCollection vec = valinnat.getAllEntries();
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextentry = null;

			while (ve != null) {
				otsikot.put(ve.getColumnValues().get(0).toString(), ve
						.getColumnValues().get(1).toString());

				nextentry = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextentry;
			}
			vec.recycle();

			Basics.incinerate(vec, ve, nextentry, valinnat, db);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return otsikot;
	}

	public int hae_kuittausmaara(String viivakoodi){
		HashMap<String,String> oven_tiedot = this.getOven_tiedot_by_viivakoodi().get(viivakoodi);
		int kuittauksia = 0;
		if(oven_tiedot != null){
			for(String vk: this.getViivakoodit()){
				if(vk.equals(viivakoodi)){
					++kuittauksia;
				}
			}
		}
		return kuittauksia;
	}


	public void hae_tiedot_dokumenteilta(String viivakoodi) {
		Basics p = new Basics();
		Session session = p.getSession();
		Database aikatauludb = null;
		View view1 = null;
		Document ovidoc = null;
		View view2 = null;
		Database db = null;
		Document tilausdoc = null;
		View view3 = null;
		DocumentCollection dc = null;
		Document lavakuittaus_doc = null;
		Document lavakuittaus_doc_next = null;
		try {
			HashMap<String,String> oven_tiedot = this.getOven_tiedot_by_viivakoodi().get(viivakoodi);
			if(oven_tiedot == null){
				oven_tiedot = new HashMap<String,String>();
				this.getOven_tiedot_by_viivakoodi().put(viivakoodi, oven_tiedot);
				aikatauludb = session.getDatabase("", "Edux/ovihallinta.nsf");
				view1 = aikatauludb.getView("ovetbyViivakoodi");
				view1.setAutoUpdate(false);
				db = p.getDatabase();
				view2 = db.getView("lavasijoitusbyoviid");
				view2.refresh();
				view3 = aikatauludb.getView("tilauksetbyTilausID");
				view3.setAutoUpdate(false);
				ovidoc = view1.getDocumentByKey(viivakoodi, true);
				if (ovidoc != null) {
					String oviid = ovidoc.getItemValueString("oviid");
					dc = view2.getAllDocumentsByKey(oviid,true);
					lavakuittaus_doc = dc.getFirstDocument();
					int lavoitettu_jo = 0;
					while(lavakuittaus_doc != null){
						int kpl = lavakuittaus_doc.getItemValueInteger("kpl");
						lavoitettu_jo = lavoitettu_jo + kpl;
						lavakuittaus_doc_next = dc.getNextDocument(lavakuittaus_doc);
						lavakuittaus_doc.recycle();
						lavakuittaus_doc = lavakuittaus_doc_next;
					}
					
					int kpl = ovidoc.getItemValueInteger("kpl");
					String tilausid = ovidoc.getItemValueString("tilausid");
					String rivi = Integer.toString(ovidoc.getItemValueInteger("nro"));
					if(rivi.length() < 2){
						rivi = "0" + rivi;
					}
					tilausdoc = view3.getDocumentByKey(tilausid, true);
					if(tilausdoc != null){
						oven_tiedot.put("kpl", Integer.toString(kpl));
						String tilausnumero = tilausdoc.getItemValueString("tilausnumero");
						oven_tiedot.put("lavoitettu_jo", Integer.toString(lavoitettu_jo));
						oven_tiedot.put("tilausnumero", tilausnumero);
						oven_tiedot.put("rivi", rivi);
						String ovitunniste = tilausnumero + "/" + rivi;
						oven_tiedot.put("ovitunniste", ovitunniste);
						tilausdoc.recycle();
					}
					ovidoc.recycle();
				}
			}
			int kuittausmaara = this.hae_kuittausmaara(viivakoodi);
			oven_tiedot.put("kuitattu", Integer.toString(kuittausmaara));
			
			if(kuittausmaara == 0){
				this.getOven_tiedot_by_viivakoodi().remove(viivakoodi);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(lavakuittaus_doc,lavakuittaus_doc_next,dc,ovidoc, tilausdoc, view1, view2, view3,
				aikatauludb, db);
	}
}
