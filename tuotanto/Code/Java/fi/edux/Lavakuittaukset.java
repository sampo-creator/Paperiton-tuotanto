package fi.edux;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.NotesException;
import lotus.domino.Session;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;

public class Lavakuittaukset implements Serializable {
	private static final long serialVersionUID = 1L;

	private List<Lavakuittausrivi> viimeisimmat_kuittaukset;
	private List<String> viivakoodit;
	private HashMap<String, HashMap<String, String>> oven_tiedot_by_viivakoodi;
	private String lavaleveys;
	private String lavakorkeus;
	private String lavapaino;
	private String lavatyyppi2;

	private HashMap<String, Tuotantopolku> tuotantopolut;
	private HashMap<String, Tyopiste> tyopisteet;

	public HashMap<String, Tyopiste> getTyopisteet() {
		if (tyopisteet == null) {
			tyopisteet = new HashMap<String, Tyopiste>();
		}
		return tyopisteet;
	}

	
	
	public String getLavatyyppi2() {
		return lavatyyppi2;
	}



	public void setLavatyyppi2(String lavatyyppi2) {
		this.lavatyyppi2 = lavatyyppi2;
	}



	public void setTyopisteet(HashMap<String, Tyopiste> tyopisteet) {
		this.tyopisteet = tyopisteet;
	}

	public HashMap<String, Tuotantopolku> getTuotantopolut() {
		if (tuotantopolut == null) {
			tuotantopolut = new HashMap<String, Tuotantopolku>();
		}
		return tuotantopolut;
	}

	public void setTuotantopolut(HashMap<String, Tuotantopolku> tuotantopolut) {
		this.tuotantopolut = tuotantopolut;
	}

	public String getLavaleveys() {
		if (lavaleveys == null) {
			lavaleveys = "80";
		}
		return lavaleveys;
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

	public void setLavaleveys(String lavaleveys) {
		this.lavaleveys = lavaleveys;
	}
	

	public HashMap<String, HashMap<String, String>> getOven_tiedot_by_viivakoodi() {
		if (oven_tiedot_by_viivakoodi == null) {
			oven_tiedot_by_viivakoodi = new HashMap<String, HashMap<String, String>>();
		}
		return oven_tiedot_by_viivakoodi;
	}

	public void setOven_tiedot_by_viivakoodi(
			HashMap<String, HashMap<String, String>> oven_tiedot_by_viivakoodi) {
		this.oven_tiedot_by_viivakoodi = oven_tiedot_by_viivakoodi;
	}

	public List<String> getViivakoodit() {
		if (viivakoodit == null) {
			viivakoodit = new Vector<String>();
		}
		return viivakoodit;
	}

	public void setViivakoodit(List<String> viivakoodit) {
		this.viivakoodit = viivakoodit;
	}

	public List<Lavakuittausrivi> getViimeisimmat_kuittaukset() {
		if (viimeisimmat_kuittaukset == null) {
			viimeisimmat_kuittaukset = new Vector<Lavakuittausrivi>();
		}
		return viimeisimmat_kuittaukset;
	}

	public void setViimeisimmat_kuittaukset(
			List<Lavakuittausrivi> viimeisimmat_kuittaukset) {
		this.viimeisimmat_kuittaukset = viimeisimmat_kuittaukset;
	}

	private String lavapituusByTyyppi(String lavatyyppi) {
		HashMap<String, String> lavapituusbytyyppi = new HashMap<String, String>();
		lavapituusbytyyppi.put("tyyppi1", "1200");
		lavapituusbytyyppi.put("tyyppi2", "1200");
		lavapituusbytyyppi.put("tyyppi3", "2100");
		lavapituusbytyyppi.put("tyyppi4", "2100");
		lavapituusbytyyppi.put("tyyppi5", "2100");
		lavapituusbytyyppi.put("tyyppi6", "2100");
		return lavapituusbytyyppi.get(lavatyyppi);
	}

	private String lavaleveysByTyyppi(String lavatyyppi) {
		HashMap<String, String> lavaleveysbytyyppi = new HashMap<String, String>();
		lavaleveysbytyyppi.put("tyyppi1", "800");
		lavaleveysbytyyppi.put("tyyppi2", "1000");
		lavaleveysbytyyppi.put("tyyppi3", "600");
		lavaleveysbytyyppi.put("tyyppi4", "800");
		lavaleveysbytyyppi.put("tyyppi5", "900");
		lavaleveysbytyyppi.put("tyyppi6", "1000");
		return lavaleveysbytyyppi.get(lavatyyppi);
	}

	public void tyhjenna_viivakoodit() {
		this.getViivakoodit().clear();
	}

	public void poista_viivakoodi(int indeksi) {
		this.getViivakoodit().remove(indeksi);
	}

	private String uusi_lava(Session session, Database db, String lavatyyppi,
			String tilausnumero, String lavanumero, String muu_leveys,
			String muu_pituus, String muu_korkeus, String lisatietoja) {
		String lavaid = null;
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		try {
			Document uusi_lava = db.createDocument();
			uusi_lava.replaceItemValue("form", "lava");
			uusi_lava.replaceItemValue("lavaleveys", this
					.lavaleveysByTyyppi(lavatyyppi));
			uusi_lava.replaceItemValue("lavapituus", this
					.lavapituusByTyyppi(lavatyyppi));
			if ("muu".equals(lavatyyppi)) {
				uusi_lava.replaceItemValue("lavaleveys", muu_leveys);
				uusi_lava.replaceItemValue("lavapituus", muu_pituus);
			}
		
			uusi_lava.replaceItemValue("luontiaika", session
					.createDateTime(Calendar.getInstance().getTime()));
			uusi_lava.replaceItemValue("luontiaika_string", sdf.format(Calendar
					.getInstance().getTime()));
			uusi_lava.replaceItemValue("lavakorkeus", muu_korkeus);
			uusi_lava.replaceItemValue("muu_leveys", muu_leveys);
			//uusi_lava.replaceItemValue("lavapaino", lavapaino);
			uusi_lava.replaceItemValue("tilausnumero", tilausnumero);
			uusi_lava.replaceItemValue("lisatiedot", lisatietoja);
			uusi_lava.replaceItemValue("lavanumero", "Lava " + lavanumero);
			uusi_lava.replaceItemValue("pituudet_muutettu", "Kyllä");
			uusi_lava.replaceItemValue("lavatyyppi2", this.getLavatyyppi2());
			uusi_lava.computeWithForm(false, false);
			uusi_lava.save();
			lavaid = uusi_lava.getUniversalID();

			Raportointirivi rr = Tuotannonohjaus_cacheton
					.hae_raportointirivi_lavoitus();
			Tuotannonohjaus_cacheton.raportoi_tyopisteen_tilanne(rr);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return lavaid;
	}

	public void tallenna_lava(String lisatietoja, Double lavanumero_kasisyotto) {
		Set<String> valmistuneet_tilaukset = new HashSet<String>();
		List<Lavasijoitushaku> lavasijoitushaut = new ArrayList<Lavasijoitushaku>();
		boolean tallennus_onnistui = false;
		String lavatyyppi = "muu";

		
		String muu_leveys = this.getLavaleveys();
		String muu_pituus = Lavakuittaukset.hae_korkein_ovi(this
				.getOven_tiedot_by_viivakoodi());
		
		
		
		String muu_korkeus = this.getLavakorkeus();
		if (muu_korkeus == null || muu_korkeus.trim().isEmpty()|| "0".equals(muu_korkeus.trim())) {
		    muu_korkeus = Lavakuittaukset.hae_levein_ovi(this.getOven_tiedot_by_viivakoodi());
		}
		
		
		
		/*String muu_korkeus = Lavakuittaukset.hae_levein_ovi(this
				.getOven_tiedot_by_viivakoodi());*/
		//String muu_korkeus = this.getLavakorkeus();
		HashMap<String, String> kaikki_tilausnumerot = new HashMap<String, String>();
		Basics basics = new Basics();
		Database db = basics.getDatabase();
		View lavatbytilausnumerolavanumero = null;
		Document lavalinkkidoc = null;
		try {
			lavatbytilausnumerolavanumero = db
					.getView("lavatbytilausnumerolavanumero");
			Session session = basics.getSession();
			HashMap<String, String> valinnat = hae_otsikot();
			lavasijoitushaut = Lavasijoitus
					.hae_oviidt_viivakoodella(this.getViivakoodit());
			// HashMap<String,List<String>> oviidt = new
			// HashMap<String,List<String>>();
			String tilausnumero = null;
			boolean norjan_lava = false;
			if (lavasijoitushaut.size() > 0) {
				Lavasijoitushaku lsh = lavasijoitushaut.get(0);
				tilausnumero = lsh.getTilausnumero();
				// kaikki_tilausnumerot.put(tilausnumero, tilausnumero);
				if (lsh.getOviidt().size() > 0) {
					String oviid = (String) lsh.getOviidt().keySet().toArray()[0];
					norjan_lava = this.on_norjan_lava(oviid, valinnat);
					// oviidt.putAll(lsh.getOviidt());
				}
			}
			// asetetaan tilausnumero, kaikilla ovilla sama
			// for(String oviid: oviidt.keySet()){
			// tilausnumero = oviidt.get(oviid).get(0);
			// // kaikki_tilausnumerot.put(tilausnumero, tilausnumero);
			// norjan_lava = this.on_norjan_lava(oviid,valinnat);
			// }
			// System.out.println("tilausnumero: " + tilausnumero);
			if (tilausnumero != null) {
				for (Lavasijoitushaku lsh2 : lavasijoitushaut) {
					kaikki_tilausnumerot.put(lsh2.getTilausnumero(), lsh2
							.getTilausnumero());
					boolean valmistunut = this.tarkista_tilauksen_lavoitustilanne(lsh2);
					if(valmistunut){
						valmistuneet_tilaukset.add(lsh2.getTilausid());
					}
				}
				String lavanumero = this.hae_lavanumero(db, tilausnumero);
				// boolean lavanumero_ok = false;
				if (norjan_lava) {
					if (lavanumero_kasisyotto != null) {
						if (lavanumero_kasisyotto > 0) {
							// lavanumero_ok = true;
							lavanumero = Integer
									.toString((int) (double) lavanumero_kasisyotto);
						}
					}
				}
				// else{
				// lavanumero_ok = true;
				// }
				// if(lavanumero_ok && db.getFilePath().contains("template")){
				String lavaid = this.uusi_lava(session, db, lavatyyppi,
						tilausnumero, lavanumero, muu_leveys, muu_pituus,
						muu_korkeus, lisatietoja);

				for (Lavasijoitushaku lsh2 : lavasijoitushaut) {
					for (String oviid : lsh2.getOviidt().keySet()) {
						Integer viivakoodeja = lsh2.getOvia_by_oviid().get(
								oviid);
						// System.out.println("viivakoodeja_ " + viivakoodeja);
						if (viivakoodeja != null) {
							for (int i = 0; i < viivakoodeja; ++i) {
								Lavasijoitus lavasijoitus = new Lavasijoitus();
								lavasijoitus.setOviid(oviid);
								lavasijoitus.setLava(lavaid);
								lavasijoitus.setKpl(1);
								lavasijoitus.tallenna_uusi(db);
							}
						}
					}
				}

				// for(String oviid: oviidt.keySet()){
				// List<String> tilausnumerot = oviidt.get(oviid);
				// for(String tilnro: tilausnumerot){
				// Lavasijoitus lavasijoitus = new Lavasijoitus();
				// lavasijoitus.setOviid(oviid);
				// lavasijoitus.setLava(lavaid);
				// lavasijoitus.setKpl(1);
				// lavasijoitus.tallenna_uusi(db);
				// }
				// }

				// Luodaan linkkidokumentteja jos lavalla useita eri
				// tilausnumeroita
				// Linkkidokumentti luodaan kaikille muille tilausnumeroille
				// paitsi sille jota
				// varten lavadokumentti luodaaan
				for (String til_nro : kaikki_tilausnumerot.keySet()) {
					if (!til_nro.equals(tilausnumero)) {
						lavalinkkidoc = db.createDocument();
						lavalinkkidoc.replaceItemValue("form", "lavalinkki");
						lavalinkkidoc.replaceItemValue("tilausnumero", til_nro);
						lavalinkkidoc.replaceItemValue("lavaid", lavaid);
						lavalinkkidoc.computeWithForm(false, false);
						lavalinkkidoc.save();
					}
				}

				String lavakoko = "";
				if ("muu".equals(lavatyyppi)) {
					lavakoko = muu_leveys + " x " + muu_pituus + " x "
							+ muu_korkeus;
				} else {
					lavakoko = this.lavaleveysByTyyppi(lavatyyppi) + "x"
							+ this.lavapituusByTyyppi(lavatyyppi);
				}
				StringBuilder sb = new StringBuilder();
				for (String viivakoodi : this.getViivakoodit()) {
					sb.append(viivakoodi);
					sb.append(", ");
				}
				if (sb.length() > 0) {
					sb.deleteCharAt(sb.length() - 1);
				}
				String kuittaustiedot = "Tilausnumero: " + tilausnumero
						+ ", Lavakoko: " + lavakoko + ", Viivakoodit: "
						+ sb.toString();
				Lavakuittausrivi lkr = new Lavakuittausrivi();
				lkr.setLavaid(lavaid);
				lkr.setLavatyyppi(lavakoko);
				// lkr.setTilausnumero(tilausnumero + " (lava" + lavanumero +
				// ")");
				lkr.setTilausnumero(tilausnumero);
				lkr.setLavanumero(lavanumero);
				lkr.setViivakoodit(sb.toString());
				lkr.setLisatiedot(lisatietoja);
				lkr.setLavatyyppi2(this.getLavatyyppi2());
				// System.out.println("this.getViivakoodit(): " +
				// this.getViivakoodit().size());
				lkr.tayta_sisalto(this.getViivakoodit());
				lkr.setYhteensa(this.getViivakoodit().size());
				// System.out.println("lkr.getViivakoodilista(): " +
				// lkr.getViivakoodilista().size());
				this.getViimeisimmat_kuittaukset().add(0, lkr);
//				this.tallenna_puuttuvat_saldomuutokset_tarvittaessa(this.getViivakoodit());
				this.getViivakoodit().clear();
				this.getOven_tiedot_by_viivakoodi().clear();
				tallennus_onnistui = true;
				// }
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(db, lavatbytilausnumerolavanumero, lavalinkkidoc);
		if(tallennus_onnistui && valmistuneet_tilaukset.size() > 0){
			this.tallenna_puuttuvat_saldomuutokset_tarvittaessa(valmistuneet_tilaukset);
		}
	}

	// private void test_lavoitustilanne(s){
	// Lavasijoitushaku lsh = new Lavasijoitushaku();
	// lsh.getOviidt().put("E823412A3D542F7AC2258955003E8CE8",
	// "E823412A3D542F7AC2258955003E8CE8");
	// this.tarkista_tilauksen_lavoitustilanne(lsh);
	// }
	
//	public void tallenna_puuttuvat_saldomuutokset_tarvittaessa_test(){
//		this.tallenna_puuttuvat_saldomuutokset_tarvittaessa(Arrays.asList("55A5D98D5DE599AAC2258965003946D2"));
//	}

	private void tallenna_puuttuvat_saldomuutokset_tarvittaessa(Set<String> valmistuneet_tilaukset) {
		Basics basics = new Basics();
		Database db_varastohallinta = null;
		Database db_ovihallinta = null;
		Database db_tuotanto = null;
//		Database db_tuotanto = null;
		DocumentCollection dc_ovet = null;
		DocumentCollection dc_saldovahennykset = null;
		Document ovidoc = null;
		Document ovidoc_next = null;
		Document saldovahennys_doc = null;
		Document saldovahennys_doc_next = null;
		Document doc2 = null;
		Document tyodoc = null;
		Document next_doc = null;
		View view = null;
		View view2 = null;
		View view3 = null;
		List<String> kynnystyopisteet = Arrays.asList(
				/*//Katkonta
				"163393AC50E16BB5C22584D500301BDE",
				//Katkonta paneeliovet
				"994BA3DE867518C0C22584E900441FD2",
				//Karmin kasaus
				"E0201F3325EAC6D7C22584E90031D077",
				//POA karmin kasaus
				"FB240AC3EB35B209C22584E90031C6FF",*/
				//Kokoonpano
				"3E2A79F83412980EC22588590027119C"
			);
		try{
			if(basics.getDatabase().getFileName().contains("template")){
				return;
			}
			db_varastohallinta = basics.getSession().getDatabase("", "varastohallinta.nsf");
			view2 = db_varastohallinta.getView("saldovahennykset_by_oviid_tyopisteid");
			db_ovihallinta = basics.getSession().getDatabase("", "edux/ovihallinta.nsf");
			view = db_ovihallinta.getView("tilauksenovet");
			db_tuotanto = basics.getSession().getDatabase("", "edux/tuotanto.nsf");
			view3 = db_tuotanto.getView("tyotbyoviid");
			for(String tilausid: valmistuneet_tilaukset){
				HashMap<String,Integer> oviidmaara_by_oviid = new HashMap<String,Integer>();
				dc_ovet = view.getAllDocumentsByKey(tilausid,true);
				ovidoc = dc_ovet.getFirstDocument();
				
				HashMap<String,Set<String>> oven_tyopisteet_by_oviid = new HashMap<String,Set<String>>();
				while(ovidoc != null){
					
					int kpl = ovidoc.getItemValueInteger("kpl");
					List<String> tuotantopolkuidt = new ArrayList<String>();
					String oviid = ovidoc.getItemValueString("oviid");
					tyodoc = view3.getDocumentByKey(oviid,true);
					if(tyodoc != null){
						String tuotantopolkuid = tyodoc.getItemValueString("tuotantopolkuid");
						tuotantopolkuidt.add(tuotantopolkuid);
					}
					/*tyodoc = view3.getDocumentByKey(oviid+"kynnys",true);
					if(tyodoc != null){
						String tuotantopolkuid = tyodoc.getItemValueString("tuotantopolkuid");
						tuotantopolkuidt.add(tuotantopolkuid);
					}
					tyodoc = view3.getDocumentByKey(oviid+"karmi",true);
					if(tyodoc != null){
						String tuotantopolkuid = tyodoc.getItemValueString("tuotantopolkuid");
						tuotantopolkuidt.add(tuotantopolkuid);
					}*/
					Set<String> oven_tyopisteet = oven_tyopisteet_by_oviid.get(oviid);
					if(oven_tyopisteet == null){
						oven_tyopisteet = new HashSet<String>();
					}
					for(String tuotantopolkuid: tuotantopolkuidt){
						Tuotantopolku tuotantopolku = this.getTuotantopolut().get(tuotantopolkuid);
						if(tuotantopolku != null){
							for(Tuotantostep ts: tuotantopolku.getStepit().values()){
								Tyopiste tyopiste = this.getTyopisteet().get(ts.getTyopisteid());
								if(tyopiste != null){
									if(kynnystyopisteet.contains(tyopiste.getTyopisteid())){
										oven_tyopisteet.add(tyopiste.getTyopisteid());
									}
								}
							}
						}
						Integer kokonaismaara = oviidmaara_by_oviid.get(oviid);
						if(kokonaismaara == null){
							kokonaismaara = 0;
						}
						kokonaismaara += kpl;
					}
					oviidmaara_by_oviid.put(oviid, kpl);
					oven_tyopisteet_by_oviid.put(oviid, oven_tyopisteet);
					

					ovidoc_next = dc_ovet.getNextDocument(ovidoc);
					ovidoc.recycle();
					ovidoc = ovidoc_next;
				}
//				for(String key: oven_tyopisteet_by_oviid.keySet()){
//					System.out.println("oven_tyopisteet_by_oviid: " + oven_tyopisteet_by_oviid.get(key));
//					break;
//				}
//				for(String key: oviidmaara_by_oviid.keySet()){
//					System.out.println(key + ": " + oviidmaara_by_oviid.get(key));
//				}
				for(String oviid: oviidmaara_by_oviid.keySet()){
					int ovien_lukumaara = oviidmaara_by_oviid.get(oviid);
					Set<String> oven_tyopisteet = oven_tyopisteet_by_oviid.get(oviid);
					if(oven_tyopisteet == null){
						oven_tyopisteet = new HashSet<String>();
					}
//					System.out.println(oviid + "-" + oven_tyopisteet.size());
					if(oven_tyopisteet.size() > 0){
						for(String tyopisteid: oven_tyopisteet){
							String tyotyyppi = "ovi";
							if(oviid.contains("karmi")){
								tyotyyppi = "karmi";
								
							}
							if(oviid.contains("kynnys")){
								tyotyyppi = "kynnys";
								
							}
							int vahennetty_jo = 0;
							String haku = oviid+tyopisteid;
//							System.out.println("haku: " + haku);
							dc_saldovahennykset = view2.getAllDocumentsByKey(haku,true);
//							System.out.println("dc_saldovahennykset: " + dc_saldovahennykset.getCount());
							saldovahennys_doc = dc_saldovahennykset.getFirstDocument();
							while(saldovahennys_doc != null){
								int maara = saldovahennys_doc.getItemValueInteger("maara");
								vahennetty_jo += maara;
								saldovahennys_doc_next = dc_saldovahennykset.getNextDocument(saldovahennys_doc);
								saldovahennys_doc.recycle();
								saldovahennys_doc = saldovahennys_doc_next;
							}
							
							int puuttuva_vahennys = ovien_lukumaara - vahennetty_jo;

//							System.out.println(oviid + "-" + tyopisteid + ": " + ovien_lukumaara + " - " + vahennetty_jo);
							if(puuttuva_vahennys > 0){
								doc2 = db_varastohallinta.createDocument();
								doc2.replaceItemValue("form", "saldovahennys");
								doc2.replaceItemValue("vaihe", "pakkaus");
								doc2.replaceItemValue("oviid", oviid);
								doc2.replaceItemValue("tyopisteid", tyopisteid);
								doc2.replaceItemValue("maara", puuttuva_vahennys);
								doc2.replaceItemValue("tyotyyppi3", tyotyyppi);
								doc2.computeWithForm(false, false);
								doc2.save();
							}
						}
					}
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		Basics.incinerate(ovidoc,ovidoc_next,tyodoc,saldovahennys_doc,doc2,next_doc,dc_ovet,dc_saldovahennykset,view,view2,view3,db_varastohallinta,db_ovihallinta,db_tuotanto);
	}

	private boolean tarkista_tilauksen_lavoitustilanne(Lavasijoitushaku lsh) {
		boolean valmistunut = false;
		Basics basics = new Basics();
		Database db = null;
		View view = null;
		DocumentCollection dc = null;
		Document doc = null;
		Document next_doc = null;
		double lavoitettu_jo = 0;
		try {
			db = basics.getDatabase();
			view = db.getView("lavasijoitusbyoviid");
			view.refresh();
			view.setAutoUpdate(false);
			// System.out.println("view: " + view);
			// for(String oviid: lsh.getOviidt().keySet()){
			for (String oviid : lsh.getKaikki_ovet_idlista()) {
				dc = view.getAllDocumentsByKey(oviid, true);
				// System.out.println("oviid: " + oviid);
				doc = dc.getFirstDocument();
				while (doc != null) {
					// System.out.println("in");

					double kpl = doc.getItemValueDouble("kpl");
					lavoitettu_jo += kpl;

					next_doc = dc.getNextDocument(doc);
					doc.recycle();
					doc = next_doc;
				}
			}
			double kuittaamatta = lsh.getOvia_yhteensa() - lavoitettu_jo
					- lsh.getKuitattavia();
			// System.out.println("lsh.getTilausnumero(): " +
			// lsh.getTilausnumero());
			// System.out.println("lsh.getKuitattavia(): " +
			// lsh.getKuitattavia());
			// System.out.println("lavoitettu_jo: " + lavoitettu_jo);
			// System.out.println("lsh.getOvia_yhteensa(): " +
			// lsh.getOvia_yhteensa());
			// System.out.println("kuittaamatta: " + kuittaamatta);
			if (kuittaamatta < 1) {
				Document kuittausdoc = db.createDocument();
				kuittausdoc.replaceItemValue("form", "tilauskuittaus");
				kuittausdoc.replaceItemValue("tilausid", lsh.getTilausid());
				// kuittausdoc.replaceItemValue("varastosiirto", "lavoitettu");
				kuittausdoc.replaceItemValue("merkki", lsh
						.getTilauksen_merkki());
				kuittausdoc.replaceItemValue("tilausnumero", lsh
						.getTilausnumero());
				kuittausdoc.replaceItemValue("tilausUNID", lsh.getTilausUNID());
				kuittausdoc.replaceItemValue("on_paivitetty_pronettiin", "Ei");
				kuittausdoc.computeWithForm(false, false);
				kuittausdoc.save();
				kuittausdoc.recycle();
				valmistunut = true;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(doc, next_doc, dc, view, db);
		return valmistunut;
	}

	private boolean on_norjan_lava(String oviid,
			HashMap<String, String> valinnat) {
		boolean value = false;
		try {
			Basics basics = new Basics();
			Session session = basics.getSession();
			Database db = session.getDatabase("", "Edux/ovihallinta.nsf");
			View view1 = db.getView("ovetbyOviID");
			view1.setAutoUpdate(false);
			// System.out.println("oviid: " + oviid);
			Document doc = view1.getDocumentByKey(oviid, true);
			if (doc != null) {
				String ovirakenneid = doc.getItemValueString("ovirakenne");
				String ovirakenne = valinnat.get(ovirakenneid);
				if (ovirakenne != null) {
					if (ovirakenne.toLowerCase().contains("harmonie")
							|| ovirakenne.toLowerCase().contains("basic")) {
						value = true;
					}
				}
				// List<String> norjan_rakenteet = Arrays.asList();
				// if(norjan_rakenteet.contains(ovirakenne)){
				// return true;
				// }
				doc.recycle();
			}
			Basics.incinerate(view1, db);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return value;
	}

	private String hae_lavanumero(Database db, String tilausnumero) {
		View view1 = null;
		DocumentCollection dc = null;
		try {
			view1 = db.getView("lavatbytilausnumero");
			dc = view1.getAllDocumentsByKey(tilausnumero, true);
			int lavanumero = dc.getCount() + 1;
			return Integer.toString(lavanumero);
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(dc, view1);
		return null;
	}

	public void poista_lava(Lavakuittausrivi lkr) {
		Database db = new Basics().getDatabase();
		View view1 = null;
		DocumentCollection dc = null;
		try {
			Document lavadoc = db.getDocumentByUNID(lkr.getLavaid());
			if (lavadoc != null) {

				lavadoc.replaceItemValue("form", "poisto");
				lavadoc.replaceItemValue("original_form", "lava");
				lavadoc.save();

				view1 = db.getView("lavasijoitusbylavaid");
				dc = view1.getAllDocumentsByKey(lkr.getLavaid(), true);
				Document lavasijoitusdoc = dc.getFirstDocument();
				Document lavasijoitusdoc_next = null;
				while (lavasijoitusdoc != null) {

					lavasijoitusdoc.replaceItemValue("form", "poisto");
					lavasijoitusdoc.replaceItemValue("original_form",
							"lavasijoitus");
					lavasijoitusdoc.save();

					lavasijoitusdoc_next = dc.getNextDocument(lavasijoitusdoc);
					lavasijoitusdoc.recycle();
					lavasijoitusdoc = lavasijoitusdoc_next;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(dc, view1, db);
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

	public int hae_kuittausmaara(String viivakoodi) {
		HashMap<String, String> oven_tiedot = this
				.getOven_tiedot_by_viivakoodi().get(viivakoodi);
		int kuittauksia = 0;
		if (oven_tiedot != null) {
			for (String vk : this.getViivakoodit()) {
				if (vk.equals(viivakoodi)) {
					++kuittauksia;
				}
			}
		}
		return kuittauksia;
	}

	public static String stripNonDigits(CharSequence input) {
		final StringBuilder sb = new StringBuilder(input.length());
		for (int i = 0; i < input.length(); i++) {
			char c = input.charAt(i);
			if (c > 47 && c < 58) {
				sb.append(c);
			}
		}
		return sb.toString();
	}

	public static String hae_levein_ovi(
			HashMap<String, HashMap<String, String>> oven_tiedot_by_viivakoodi) {
		double isoin_ovi = 0;
		try {
			for (String viivakoodi : oven_tiedot_by_viivakoodi.keySet()) {
				String ovileveys = oven_tiedot_by_viivakoodi.get(viivakoodi)
						.get("ovileveys");
				// System.out.println("ovileveys: " + ovileveys);
				if (ovileveys != null) {
					Double ovil = Double.parseDouble(ovileveys);
					if (ovil != null) {
						if (ovil > isoin_ovi) {
							isoin_ovi = ovil;
						}
					}
				}
			}
			return Integer.toString((int) isoin_ovi / 10);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "0";
	}

	public static String hae_korkein_ovi(
			HashMap<String, HashMap<String, String>> oven_tiedot_by_viivakoodi) {
		double isoin_ovi = 0;
		try {
			for (String viivakoodi : oven_tiedot_by_viivakoodi.keySet()) {
				String ovikorkeus = oven_tiedot_by_viivakoodi.get(viivakoodi)
						.get("ovikorkeus");
				Double ovil = Double.parseDouble(ovikorkeus);
				if (ovil != null) {
					if (ovil > isoin_ovi) {
						isoin_ovi = ovil;
					}
				}
			}
			return Integer.toString((int) isoin_ovi / 10);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "0";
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
			HashMap<String, String> oven_tiedot = this
					.getOven_tiedot_by_viivakoodi().get(viivakoodi);
			if (oven_tiedot == null) {
				oven_tiedot = new HashMap<String, String>();
				this.getOven_tiedot_by_viivakoodi()
						.put(viivakoodi, oven_tiedot);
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
					dc = view2.getAllDocumentsByKey(oviid, true);
					lavakuittaus_doc = dc.getFirstDocument();
					int lavoitettu_jo = 0;
					while (lavakuittaus_doc != null) {
						int kpl = lavakuittaus_doc.getItemValueInteger("kpl");
						lavoitettu_jo = lavoitettu_jo + kpl;
						lavakuittaus_doc_next = dc
								.getNextDocument(lavakuittaus_doc);
						lavakuittaus_doc.recycle();
						lavakuittaus_doc = lavakuittaus_doc_next;
					}
					String ovileveys = stripNonDigits(ovidoc
							.getItemValueString("ovileveys"));
					String ovikorkeus = stripNonDigits(ovidoc
							.getItemValueString("ovikorkeus"));
					oven_tiedot.put("ovileveys", ovileveys);
					oven_tiedot.put("ovikorkeus", ovikorkeus);

					int kpl = ovidoc.getItemValueInteger("kpl");
					String tilausid = ovidoc.getItemValueString("tilausid");
					String rivi = Integer.toString(ovidoc
							.getItemValueInteger("nro"));
					if (rivi.length() < 2) {
						rivi = "0" + rivi;
					}
					tilausdoc = view3.getDocumentByKey(tilausid, true);
					if (tilausdoc != null) {
						oven_tiedot.put("kpl", Integer.toString(kpl));
						String tilausnumero = tilausdoc
								.getItemValueString("tilausnumero");
						oven_tiedot.put("lavoitettu_jo", Integer
								.toString(lavoitettu_jo));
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

			if (kuittausmaara == 0) {
				this.getOven_tiedot_by_viivakoodi().remove(viivakoodi);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(lavakuittaus_doc, lavakuittaus_doc_next, dc, ovidoc,
				tilausdoc, view1, view2, view3, aikatauludb, db);
	}
	


	public void tayta_tuotantopolut() {
		Basics p = new Basics();
		Database db = null;
		View haku = null;
		View stephaku = null;
		ViewEntryCollection vec = null;
		try {
			db = p.getSession().getDatabase("", "edux/tuotanto.nsf");
			// ALUSTETAAN TUOTANTOPOLUT JA NIIDEN STEPIT
			haku = db.getView("Tuotantopolut");
			stephaku = db.getView("TuotantostepitbyTuotantopolkuID");
			stephaku.setAutoUpdate(false);
			haku.setAutoUpdate(false);
			vec = haku.getAllEntries();
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextve = null;
			while (ve != null) {

				if (ve.isDocument() && ve.isValid()) {
					Document tpdoc = ve.getDocument();

					String id = tpdoc.getItemValueString("TuotantopolkuID");
					String nimi = tpdoc.getItemValueString("Nimi");
					Tuotantopolku tp = new Tuotantopolku();
					tp.setId(id);
					tp.setNimi(nimi);
					tp.setIndeksi(tpdoc.getItemValueDouble("Indeksi"));
					Vector<String> pal = tpdoc.getItemValue("Tuoteryhmat");
					pal = this.tarkista_multivaluefieldin_tietojen_haku(tpdoc,
							pal, "Tuoteryhmat");
					String[] criteria = new String[pal.size()];
					tp.setTuoteryhmat((String[]) pal.toArray(criteria));
					ViewEntryCollection vec2 = stephaku.getAllEntriesByKey(id,
							true);
					ViewEntry ve2 = vec2.getFirstEntry();
					while (ve2 != null) {

						if (ve2.isDocument() && ve2.isValid()) {
							Document tsdoc = ve2.getDocument();
							Tuotantostep ts = new Tuotantostep();
							ts.setJarjestys(tsdoc
									.getItemValueDouble("Jarjestys"));
							ts.setOtsikko(tsdoc.getItemValueString("Nimi"));
							ts.setProsentti(tsdoc
									.getItemValueDouble("Prosentti"));
							ts.setTyopisteid(tsdoc
									.getItemValueString("TyopisteID"));
							Vector<String> merkkivalinnat = tsdoc
									.getItemValue("Merkkivalinnat");
							merkkivalinnat = this
									.tarkista_multivaluefieldin_tietojen_haku(
											tsdoc, merkkivalinnat,
											"Merkkivalinnat");
							// if (tsdoc.hasItem("Merkkivalinnat")){
							// ts.setKuittausmerkit(tsdoc.getItemValue("Merkkivalinnat"));
							// }
							ts.setKuittausvaihe("1".equals(tsdoc
									.getItemValueString("Kuittausvaihe")));
							String stepid = tsdoc
									.getItemValueString("TuotantoStepID");
							ts.setId(stepid);
							tp.getStepit().put(stepid, ts);
							tsdoc.recycle();
							tsdoc = null;
						}

						ViewEntry nextve2 = vec2.getNextEntry(ve2);
						ve2.recycle();
						ve2 = null;
						ve2 = nextve2;
					}

					tp.jarjesta_stepit();
					getTuotantopolut().put(id, tp);
					tpdoc.recycle();
					tpdoc = null;
				}

				nextve = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(haku, vec);
	}
	

	public void tayta_tyopisteet() {
		try {

			// ALUSTETAAN LISTA TYÖPISTEISTÄ
			// Database db = new Basics().getDatabase();
			// Database db = new Basics().getSession().getDatabase("",
			// "edux/tuotanto.nsf");

			Database db = null;
			// if (tuotanto) {
			// db = new Basics().getDatabase();
			// } else {
			db = new Basics().getSession().getDatabase("", "edux/tuotanto.nsf");
			// }
			View haku = db.getView("Tyopisteet");
			haku.refresh();
			haku.setAutoUpdate(false);

			ViewEntryCollection vec = haku.getAllEntries();
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextve = null;
			while (ve != null) {

				if (ve.isDocument() && ve.isValid()) {
					Document tpdoc = ve.getDocument();
					String nimi = tpdoc.getItemValueString("Nimi");
					String poistettu = tpdoc.getItemValueString("poistettu");

					if (!"Kyllä".equals(poistettu)) {
						Tyopiste tp = new Tyopiste();
						tp.setNimi(nimi);
						tp.setPvkapasiteetti(tpdoc
								.getItemValueDouble("Paivakapasiteetti"));
						tp.setAikataulu(tpdoc.getItemValueInteger("Aikataulu"));
						tp.setNaytalakanassa("1".equals(tpdoc
								.getItemValueString("NaytaLakanassa")));
						String tpid = tpdoc.getItemValueString("TyopisteID");
						tp.setTyopisteid(tpid);
						getTyopisteet().put(tpid, tp);
					}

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
	
	public static Vector<String> tarkista_multivaluefieldin_tietojen_haku(
			Document doc, Vector<String> lista, String kenttanimi) {
		try {
			String stringValue = doc.getItemValueString(kenttanimi).trim();
			if (lista.size() == 0) {
				if (!"".equals(stringValue)) {
					lista.add(stringValue);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return lista;
	}

	public Lavakuittaukset() {
		super();
		this.tayta_tuotantopolut();
		this.tayta_tyopisteet();
	}
	
	
}
