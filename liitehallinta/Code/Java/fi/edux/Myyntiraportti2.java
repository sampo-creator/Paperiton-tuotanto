package fi.edux;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Vector;

import javax.faces.context.FacesContext;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.Session;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;
import fi.customer.notesorm.TietokantaluokatPronet;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Basics;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;

public class Myyntiraportti2 implements Serializable{
	private static final long serialVersionUID = 1L;
	
	private List<Ovi> ovet; 
	private HashMap<String, List<String>> valintalistat;
	private HashMap<String, List<Tietokantaolio>> ovien_varusteetByOviid;

	public HashMap<String, List<Tietokantaolio>> getOvien_varusteetByOviid() {
		if(ovien_varusteetByOviid == null){
			ovien_varusteetByOviid = new HashMap<String, List<Tietokantaolio>>();
		}
		return ovien_varusteetByOviid;
	}

	public void setOvien_varusteetByOviid(
			HashMap<String, List<Tietokantaolio>> ovien_varusteetByOviid) {
		this.ovien_varusteetByOviid = ovien_varusteetByOviid;
	}

	public HashMap<String, List<String>> getValintalistat() {
		if(valintalistat == null){
			valintalistat = new HashMap<String, List<String>>();
		}
		return valintalistat;
	}

	public void setValintalistat(HashMap<String, List<String>> valintalistat) {
		this.valintalistat = valintalistat;
	}

	public List<Ovi> getOvet() {
		if(ovet == null){
			ovet = new Vector<Ovi>();
		}
		return ovet;
	}

	public void setOvet(List<Ovi> ovet) {
		this.ovet = ovet;
	}
	
	public List<String> hae_raportti(
			String pariovi,
			String lisavaruste,
			String karmisyvyys,
			String lasitus,
			String vari,
			String vari2,
			String pintahelat,
			String painike,
		//	String kynnys,
			String ovirakenne,
			String lukkorunko, String tilauksen_tila, String toimitusvuosi,String toimitusviikko,String ovimalli){
		double kokonaishinta = 0;
		double kokonaiskpl = 0;
		List<String> sisaltolista = new Vector<String>();
		NumberFormat nf = NumberFormat.getNumberInstance(Locale.GERMAN);
		DecimalFormat df = (DecimalFormat)nf;
		df.applyPattern("###,###");
		try{
//			System.out.println(
//					 lasitus + " - " +
//					 vari + " - " +
//					 vari2 + " - " +
//					 pintahelat + " - " +
//					 painike + " - " +
//					 ovirakenne + " - " +
//					 lukkorunko + " - " +
//					 tilauksen_tila + " - " +
//					 toimitusvuosi + " - " +
//					 toimitusviikko + " - " +
//					 ovimalli);
			int printlimit = 200;
			int counter = 0;
			for(Ovi ovi: this.getOvet()){
				++counter;
				--printlimit;
				boolean lisaa = true;
				if(!"Kaikki".equals(pariovi) && !pariovi.equals(ovi.getPariovi())){
					lisaa = false;
				}
				if(!"Kaikki".equals(lisavaruste) && !this.ovella_on_valinta(lisavaruste,ovi)){
					lisaa = false;
				}
				if(!"Kaikki".equals(karmisyvyys) && !karmisyvyys.equals(ovi.getKarmisyvyys())){
					lisaa = false;
				}
				if(!"Kaikki".equals(tilauksen_tila) && !tilauksen_tila.equals(ovi.getTilauksen_tila())){
					lisaa = false;
				}
				if(!"Kaikki".equals(ovimalli) && !ovimalli.equals(ovi.getOvimalli())){
					lisaa = false;
				}
				if(!"Kaikki".equals(lukkorunko) && !lukkorunko.equals(ovi.getLukkorunko())){
					lisaa = false;
				}
				if(!"Kaikki".equals(toimitusvuosi) && !toimitusvuosi.equals(ovi.getToimitusvuosi())){
					lisaa = false;
				}
				if(!"Kaikki".equals(toimitusviikko) && !toimitusviikko.equals(ovi.getToimitusviikko())){
					lisaa = false;
				}
				if(!"Kaikki".equals(lasitus) && !lasitus.equals(ovi.getLasitus())){
					lisaa = false;
				}
//				if(printlimit > 0 && ovi.getVari() != null){
//					System.out.println("ovi.getVari(): " + ovi.getVari() + " - " + lisaa);
//				}
				if(!"Kaikki".equals(vari) && !vari.equals(ovi.getVari())){
					lisaa = false;
				}
				if(!"Kaikki".equals(vari2) && !vari2.equals(ovi.getVari2())){
					lisaa = false;
				}
				if(!"Kaikki".equals(pintahelat) && !pintahelat.equals(ovi.getPintahelat())){
					lisaa = false;
				}
				if(!"Kaikki".equals(painike) && !painike.equals(ovi.getPainike())){
					lisaa = false;
				}
				/*if(!"Kaikki".equals(kynnys) && !kynnys.equals(ovi.getKynnys())){
					lisaa = false;
				}*/
				if(!"Kaikki".equals(ovirakenne) && !ovirakenne.equals(ovi.getOvirakenne())){
					lisaa = false;
				}
				
				if(lisaa){
					String ovitiedot = ovi.getNro() + "/" + ovi.getTilausnumero();
				
					
					String url = FacesContext.getCurrentInstance().getExternalContext().getRequestServletPath();
					if(url.toLowerCase().contains("aluteras.xsp")){
						kokonaishinta += 0;
					}
					if(!url.toLowerCase().contains("aluteras.xsp")){
						kokonaishinta += ovi.getHinta();
					}
					
					kokonaiskpl += ovi.getKpl();
					if(!sisaltolista.contains(ovitiedot)){
						sisaltolista.add(ovitiedot);
					}
				}
			}
//			System.out.println("counter: " + counter);
		}
		catch(Exception e){
			e.printStackTrace();
		}
		List<String> lista = new Vector<String>();
		StringBuilder sb = new StringBuilder();
		sb.append(df.format(kokonaishinta));
	//	sb.append("€");
		lista.add(sb.toString());
		sb = new StringBuilder();
		sb.append(df.format(kokonaiskpl));
	//	sb.append("kpl ovia");
		lista.add(sb.toString());
//		lista.add(sisaltolista.toString());
//		List<Integer> lista = new Vector<Integer>();
//		lista.add((int)kokonaishinta);
//		lista.add((int)kokonaiskpl);
		return lista;
	}

	private boolean ovella_on_valinta(String lisavarusteid, Ovi ovi) {
		// TODO Auto-generated method stub
		List<Tietokantaolio> varusteet = this.getOvien_varusteetByOviid().get(ovi.getOviid());
		if(varusteet != null){
			for(Tietokantaolio varuste: varusteet){
				if(varuste.getDokumentin_kentat().get("valintaid").getStringValue().equals(lisavarusteid)){
					return true;
				}
			}
		}
		return false;
	}

	public static HashMap<String, String> hae_otsikot() {
		HashMap<String, String> otsikot = new HashMap<String, String>();
		try {
			View valinnat = new Basics().getSession().getDatabase("", "edux/ovihallinta.nsf").getView("(kaikkivalinnat)");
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

			Basics.incinerate(vec, ve, nextentry, valinnat);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return otsikot;
	}
	
	public String hae_kuluva_vuosi(){
		return Integer.toString(Calendar.getInstance().get(Calendar.YEAR));
	}

	public List<Ovi> hae_ovet() {
		List<Ovi> ovilista = new Vector<Ovi>();
		HashMap<String, String> otsikot = this.hae_otsikot();
		List<String> viikkolista = new Vector<String>();
		List<String> lukkorunkolista = new Vector<String>();
		List<String> vuosilista = new Vector<String>();
		List<String> lasituslista = new Vector<String>();
		List<String> varilista = new Vector<String>();
		List<String> vari2lista = new Vector<String>();
		List<String> pintahelalista = new Vector<String>();
		List<String> painikelista = new Vector<String>();
		/*List<String> kynnyslista = new Vector<String>();*/
		List<String> ovirakennelista = new Vector<String>();
		List<String> tilalista = new Vector<String>();
		List<String> karmisyvyyslista = new Vector<String>();
		List<String> lisavarustelista = new Vector<String>();
		List<String> pariovilista = new Vector<String>();
		Basics basics = new Basics();
		Database db = null;
		View view1 = null;
		View view2 = null;
		ViewEntryCollection vec1 = null;
		DocumentCollection dc = null;
		Document doc1 = null;
		Document next_doc1 = null;
		ViewEntry nextve = null;
		ViewEntry ve = null;
		Document doc = null;
		try {
			int limit = 1000;
			Session session = basics.getSession();
			db = session.getCurrentDatabase();
//			if (db.getFilePath().contains("tuotannon_ohjaus")) {
				db = session.getDatabase("","Edux/ovihallinta.nsf");
//			}
			
			String url = FacesContext.getCurrentInstance().getExternalContext().getRequestServletPath();
			if(!url.toLowerCase().contains("aluteras.xsp")&& !url.toLowerCase().contains("myyntiraportti2023.xsp")){
			view1 = db.getView("tilaukset_liitehallintaan3");
			}
			if(url.toLowerCase().contains("aluteras.xsp")){
				view1 = db.getView("aluteras");
			}
		/*	if(url.toLowerCase().contains("myyntiraportti2023.xsp")){
				view1 = db.getView("tilaukset_liitehallintaan23");
			}*/
			if(url.toLowerCase().contains("myyntiraportti2023.xsp")){
				view1 = db.getView("drivekohteet24(toimitettu)");
			}
			if(url.toLowerCase().contains("myyntiraportti2025.xsp")){
				view1 = db.getView("drivekohteet25");
			}
			//view1 = db.getView("tilaukset_liitehallintaan4");
			view2 = db.getView("(ovetbyTilausID)");
			vec1 = view1.getAllEntries();
			view1.setAutoUpdate(false);
			view2.setAutoUpdate(false);
			ve = vec1.getFirstEntry();
			nextve = null;
			List<String> oviidt = new Vector<String>();
			while (ve != null && limit > 0) {
//				limit--;
				if (ve.isDocument()) {
					doc = ve.getDocument();
					String tilausid = doc.getItemValueString("tilausid");
					String toimitusvuosi = doc.getItemValueString("toimitusvuosi");
					String tilausnumero = doc.getItemValueString("tilausnumero");
					String toimitusviikko = doc.getItemValueString("toimitusviikko");
					String tila = doc.getItemValueString("tila");
					if(toimitusviikko.trim().length() < 2){
						toimitusviikko = "0" + toimitusviikko;
					}
					
					if(!vuosilista.contains(toimitusvuosi)){
						vuosilista.add(toimitusvuosi);
					}
					if(!viikkolista.contains(toimitusviikko)){
						viikkolista.add(toimitusviikko);
					}
					
					dc = view2.getAllDocumentsByKey(tilausid,true);
					doc1 = dc.getFirstDocument();
					while(doc1 != null){
						double hinta = doc1.getItemValueDouble("hinta");
						double kpl = doc1.getItemValueDouble("kpl");
						String oviluokka = doc1.getItemValueString("oviluokka");
						String oviid = doc1.getItemValueString("oviid");
						String ovimalli = doc1.getItemValueString("ovimalli");
						String karmisyvyys = doc1.getItemValueString("karmisyvyys");
						String pariovi = doc1.getItemValueString("pariovi");
						double nro = doc1.getItemValueInteger("nro");

						//Luodaan oviolio
						Ovi ovi = this.new Ovi();
						ovi.setTilausnumero(tilausnumero);
						ovi.setNro(Integer.toString((int)nro));
						ovi.setPariovi(pariovi);
						//Pariovitieto
						if(!pariovilista.contains(pariovi)){
							pariovilista.add(pariovi);
						}
						//Tila
						if(!tilalista.contains(tila)){
							tilalista.add(tila);
						}
						//Karmisyvyys
						if(otsikot.get(karmisyvyys) != null){
							if(!karmisyvyyslista.contains(otsikot.get(karmisyvyys))){
								karmisyvyyslista.add(otsikot.get(karmisyvyys));
							}
							ovi.setKarmisyvyys(otsikot.get(karmisyvyys));
						}
						
						//Lukkorunko
						String lukkorunko = doc1.getItemValueString("lukkorunko");
						if(otsikot.get(lukkorunko) != null){
							if(!lukkorunkolista.contains(otsikot.get(lukkorunko))){
								lukkorunkolista.add(otsikot.get(lukkorunko));
							}
							ovi.setLukkorunko(otsikot.get(lukkorunko));
						}
						
						//Lukkorunko2
						String lukkorunko2 = doc1.getItemValueString("lukkorunko2");
						if(otsikot.get(lukkorunko2) != null){
							if(!lukkorunkolista.contains(otsikot.get(lukkorunko2))){
								lukkorunkolista.add(otsikot.get(lukkorunko2));
							}
							ovi.setLukkorunko(otsikot.get(lukkorunko2));
						}
						
						//Lasitus
						String lasitus = doc1.getItemValueString("lasitus");
						if(otsikot.get(lasitus) != null){
							if(!lasituslista.contains(otsikot.get(lasitus))){
								lasituslista.add(otsikot.get(lasitus));
							}
							ovi.setLasitus(otsikot.get(lasitus));
						}
						
						//Ulkoväri
						String vari = doc1.getItemValueString("vari");
						if(otsikot.get(vari) != null){
							if(!varilista.contains(otsikot.get(vari))){
								varilista.add(otsikot.get(vari));
							}
							ovi.setVari(otsikot.get(vari));
						}
						
						//Sisäväri
						String vari2 = doc1.getItemValueString("vari2");
						if(otsikot.get(vari2) != null){
							if(!vari2lista.contains(otsikot.get(vari2))){
								vari2lista.add(otsikot.get(vari2));
							}
							ovi.setVari2(otsikot.get(vari2));
						}
						
						//Pintahelat
						String pintahelat = doc1.getItemValueString("pintahelat");
						if(otsikot.get(pintahelat) != null){
							if(!pintahelalista.contains(otsikot.get(pintahelat))){
								pintahelalista.add(otsikot.get(pintahelat));
							}
							ovi.setPintahelat(otsikot.get(pintahelat));
						}
						
						//Painike
						String painike = doc1.getItemValueString("painike");
						if(otsikot.get(painike) != null){
							if(!painikelista.contains(otsikot.get(painike))){
								painikelista.add(otsikot.get(painike));
							}
							ovi.setPainike(otsikot.get(painike));
						}
						
					/*	//Kynnys
						String kynnys = doc1.getItemValueString("kynnys");
						if(otsikot.get(kynnys) != null){
							if(!kynnyslista.contains(otsikot.get(kynnys))){
								kynnyslista.add(otsikot.get(kynnys));
							}
							ovi.setKynnys(otsikot.get(kynnys));
						}
						*/
						//Ovirakenne
						String ovirakenne = doc1.getItemValueString("ovirakenne");
						if(otsikot.get(ovirakenne) != null){
							if(!ovirakennelista.contains(otsikot.get(ovirakenne))){
								ovirakennelista.add(otsikot.get(ovirakenne));
							}
							ovi.setOvirakenne(otsikot.get(ovirakenne));
						}
						
						ovi.setTilauksen_tila(tila);
						ovi.setHinta(hinta);
						ovi.setKpl(kpl);
						ovi.setOviluokka(oviluokka);
						ovi.setOvimalli(ovimalli);
						ovi.setToimitusviikko(toimitusviikko);
						ovi.setToimitusvuosi(toimitusvuosi);
						ovi.setOviid(oviid);
						
						//Lisätään ovi vektoriin
						ovilista.add(ovi);
						if(!oviidt.contains(oviid)){
							oviidt.add(oviid);
						}

						next_doc1 = dc.getNextDocument(doc1);
						doc1.recycle();
						doc1 = null;
						doc1 = next_doc1;
					}
					
					doc.recycle();
				}
				nextve = vec1.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}
			
			List<Tietokantaolio> ovien_varusteet = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanoilla(oviidt, TIETOKANTALUOKKA.LISAVARUSTE, "(varusteetbyOviID)", TietokantaluokatPronet.PRONET);
			HashMap<String, List<Tietokantaolio>> ovien_varusteetByOviid = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(ovien_varusteet, "oviid");
			this.setOvien_varusteetByOviid(ovien_varusteetByOviid);
			HashMap<String, List<Tietokantaolio>> ovien_varusteetByValintaid = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(ovien_varusteet, "valintaid");
			for(String key: ovien_varusteetByValintaid.keySet()){
				String valinta = otsikot.get(key);
				lisavarustelista.add(valinta + "|" + key);
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(ve,nextve,doc1,next_doc1,doc,vec1,dc,view1,view2,db);
		Collections.sort(vuosilista);
		Collections.sort(viikkolista);
		Collections.sort(lukkorunkolista);
		Collections.sort(lasituslista);
		Collections.sort(varilista);
		Collections.sort(vari2lista);
		Collections.sort(pintahelalista);
		Collections.sort(painikelista);
		/*Collections.sort(kynnyslista);*/
		Collections.sort(ovirakennelista);
		Collections.sort(tilalista);
		Collections.sort(karmisyvyyslista);
		Collections.sort(lisavarustelista);
		Collections.sort(pariovilista);
//		System.out.println(vuosilista.size());
//		System.out.println(viikkolista.size());
//		System.out.println(lukkorunkolista.size());
//		System.out.println(lasituslista.size());
		this.getValintalistat().put("pariovilista", pariovilista);
		this.getValintalistat().put("vuosilista", vuosilista);
		this.getValintalistat().put("viikkolista", viikkolista);
		this.getValintalistat().put("lukkorunkolista", lukkorunkolista);
		this.getValintalistat().put("tilalista", tilalista);
		this.getValintalistat().put("lasituslista", lasituslista);
		this.getValintalistat().put("varilista", varilista);
		this.getValintalistat().put("vari2lista", vari2lista);
		this.getValintalistat().put("pintahelalista", pintahelalista);
		this.getValintalistat().put("painikelista", painikelista);
		/*this.getValintalistat().put("kynnyslista", kynnyslista);*/
		this.getValintalistat().put("ovirakennelista", ovirakennelista);
		this.getValintalistat().put("tilalista", tilalista);
		this.getValintalistat().put("karmisyvyyslista", karmisyvyyslista);
		this.getValintalistat().put("lisavarustelista", lisavarustelista);
		return ovilista;
	}
	
	
	
	public List<Ovi> hae_ovet23() {
		List<Ovi> ovilista = new Vector<Ovi>();
		HashMap<String, String> otsikot = this.hae_otsikot();
		List<String> viikkolista = new Vector<String>();
		List<String> lukkorunkolista = new Vector<String>();
		List<String> vuosilista = new Vector<String>();
		List<String> lasituslista = new Vector<String>();
		List<String> varilista = new Vector<String>();
		List<String> vari2lista = new Vector<String>();
		List<String> pintahelalista = new Vector<String>();
		List<String> painikelista = new Vector<String>();
		List<String> ovirakennelista = new Vector<String>();
		List<String> tilalista = new Vector<String>();
		List<String> karmisyvyyslista = new Vector<String>();
		List<String> lisavarustelista = new Vector<String>();
		List<String> pariovilista = new Vector<String>();
		Basics basics = new Basics();
		Database db = null;
		View view1 = null;
		View view2 = null;
		ViewEntryCollection vec1 = null;
		DocumentCollection dc = null;
		Document doc1 = null;
		Document next_doc1 = null;
		ViewEntry nextve = null;
		ViewEntry ve = null;
		Document doc = null;
		try {
			int limit = 1000;
			Session session = basics.getSession();
			db = session.getCurrentDatabase();
//			if (db.getFilePath().contains("tuotannon_ohjaus")) {
				db = session.getDatabase("","Edux/ovihallinta.nsf");
//			}
			view1 = db.getView("tilaukset_liitehallintaan4");
			view2 = db.getView("(ovetbyTilausID)");
			vec1 = view1.getAllEntries();
			view1.setAutoUpdate(false);
			view2.setAutoUpdate(false);
			ve = vec1.getFirstEntry();
			nextve = null;
			List<String> oviidt = new Vector<String>();
			while (ve != null && limit > 0) {
//				limit--;
				if (ve.isDocument()) {
					doc = ve.getDocument();
					String tilausid = doc.getItemValueString("tilausid");
					String toimitusvuosi = doc.getItemValueString("toimitusvuosi");
					String tilausnumero = doc.getItemValueString("tilausnumero");
					String toimitusviikko = doc.getItemValueString("toimitusviikko");
					String tila = doc.getItemValueString("tila");
					if(toimitusviikko.trim().length() < 2){
						toimitusviikko = "0" + toimitusviikko;
					}
					
					if(!vuosilista.contains(toimitusvuosi)){
						vuosilista.add(toimitusvuosi);
					}
					if(!viikkolista.contains(toimitusviikko)){
						viikkolista.add(toimitusviikko);
					}
					
					dc = view2.getAllDocumentsByKey(tilausid,true);
					doc1 = dc.getFirstDocument();
					while(doc1 != null){
						double hinta = doc1.getItemValueDouble("hinta");
						double kpl = doc1.getItemValueDouble("kpl");
						String oviluokka = doc1.getItemValueString("oviluokka");
						String oviid = doc1.getItemValueString("oviid");
						String ovimalli = doc1.getItemValueString("ovimalli");
						String karmisyvyys = doc1.getItemValueString("karmisyvyys");
						String pariovi = doc1.getItemValueString("pariovi");
						double nro = doc1.getItemValueInteger("nro");

						//Luodaan oviolio
						Ovi ovi = this.new Ovi();
						ovi.setTilausnumero(tilausnumero);
						ovi.setNro(Integer.toString((int)nro));
						ovi.setPariovi(pariovi);
						//Pariovitieto
						if(!pariovilista.contains(pariovi)){
							pariovilista.add(pariovi);
						}
						//Tila
						if(!tilalista.contains(tila)){
							tilalista.add(tila);
						}
						//Karmisyvyys
						if(otsikot.get(karmisyvyys) != null){
							if(!karmisyvyyslista.contains(otsikot.get(karmisyvyys))){
								karmisyvyyslista.add(otsikot.get(karmisyvyys));
							}
							ovi.setKarmisyvyys(otsikot.get(karmisyvyys));
						}
						
						//Lukkorunko
						String lukkorunko = doc1.getItemValueString("lukkorunko");
						if(otsikot.get(lukkorunko) != null){
							if(!lukkorunkolista.contains(otsikot.get(lukkorunko))){
								lukkorunkolista.add(otsikot.get(lukkorunko));
							}
							ovi.setLukkorunko(otsikot.get(lukkorunko));
						}
						
						//Lukkorunko2
						String lukkorunko2 = doc1.getItemValueString("lukkorunko2");
						if(otsikot.get(lukkorunko2) != null){
							if(!lukkorunkolista.contains(otsikot.get(lukkorunko2))){
								lukkorunkolista.add(otsikot.get(lukkorunko2));
							}
							ovi.setLukkorunko(otsikot.get(lukkorunko2));
						}
						
						//Lasitus
						String lasitus = doc1.getItemValueString("lasitus");
						if(otsikot.get(lasitus) != null){
							if(!lasituslista.contains(otsikot.get(lasitus))){
								lasituslista.add(otsikot.get(lasitus));
							}
							ovi.setLasitus(otsikot.get(lasitus));
						}
						
						//Ulkoväri
						String vari = doc1.getItemValueString("vari");
						if(otsikot.get(vari) != null){
							if(!varilista.contains(otsikot.get(vari))){
								varilista.add(otsikot.get(vari));
							}
							ovi.setVari(otsikot.get(vari));
						}
						
						//Sisäväri
						String vari2 = doc1.getItemValueString("vari2");
						if(otsikot.get(vari2) != null){
							if(!vari2lista.contains(otsikot.get(vari2))){
								vari2lista.add(otsikot.get(vari2));
							}
							ovi.setVari2(otsikot.get(vari2));
						}
						
						//Pintahelat
						String pintahelat = doc1.getItemValueString("pintahelat");
						if(otsikot.get(pintahelat) != null){
							if(!pintahelalista.contains(otsikot.get(pintahelat))){
								pintahelalista.add(otsikot.get(pintahelat));
							}
							ovi.setPintahelat(otsikot.get(pintahelat));
						}
						
						//Painike
						String painike = doc1.getItemValueString("painike");
						if(otsikot.get(painike) != null){
							if(!painikelista.contains(otsikot.get(painike))){
								painikelista.add(otsikot.get(painike));
							}
							ovi.setPainike(otsikot.get(painike));
						}
						
						//Ovirakenne
						String ovirakenne = doc1.getItemValueString("ovirakenne");
						if(otsikot.get(ovirakenne) != null){
							if(!ovirakennelista.contains(otsikot.get(ovirakenne))){
								ovirakennelista.add(otsikot.get(ovirakenne));
							}
							ovi.setOvirakenne(otsikot.get(ovirakenne));
						}
						
						ovi.setTilauksen_tila(tila);
						ovi.setHinta(hinta);
						ovi.setKpl(kpl);
						ovi.setOviluokka(oviluokka);
						ovi.setOvimalli(ovimalli);
						ovi.setToimitusviikko(toimitusviikko);
						ovi.setToimitusvuosi(toimitusvuosi);
						ovi.setOviid(oviid);
						
						//Lisätään ovi vektoriin
						ovilista.add(ovi);
						if(!oviidt.contains(oviid)){
							oviidt.add(oviid);
						}

						next_doc1 = dc.getNextDocument(doc1);
						doc1.recycle();
						doc1 = null;
						doc1 = next_doc1;
					}
					
					doc.recycle();
				}
				nextve = vec1.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}
			
			List<Tietokantaolio> ovien_varusteet = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanoilla(oviidt, TIETOKANTALUOKKA.LISAVARUSTE, "(varusteetbyOviID)", TietokantaluokatPronet.PRONET);
			HashMap<String, List<Tietokantaolio>> ovien_varusteetByOviid = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(ovien_varusteet, "oviid");
			this.setOvien_varusteetByOviid(ovien_varusteetByOviid);
			HashMap<String, List<Tietokantaolio>> ovien_varusteetByValintaid = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(ovien_varusteet, "valintaid");
			for(String key: ovien_varusteetByValintaid.keySet()){
				String valinta = otsikot.get(key);
				lisavarustelista.add(valinta + "|" + key);
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(ve,nextve,doc1,next_doc1,doc,vec1,dc,view1,view2,db);
		Collections.sort(vuosilista);
		Collections.sort(viikkolista);
		Collections.sort(lukkorunkolista);
		Collections.sort(lasituslista);
		Collections.sort(varilista);
		Collections.sort(vari2lista);
		Collections.sort(pintahelalista);
		Collections.sort(painikelista);
		Collections.sort(ovirakennelista);
		Collections.sort(tilalista);
		Collections.sort(karmisyvyyslista);
		Collections.sort(lisavarustelista);
		Collections.sort(pariovilista);
//		System.out.println(vuosilista.size());
//		System.out.println(viikkolista.size());
//		System.out.println(lukkorunkolista.size());
//		System.out.println(lasituslista.size());
		this.getValintalistat().put("pariovilista", pariovilista);
		this.getValintalistat().put("vuosilista", vuosilista);
		this.getValintalistat().put("viikkolista", viikkolista);
		this.getValintalistat().put("lukkorunkolista", lukkorunkolista);
		this.getValintalistat().put("tilalista", tilalista);
		this.getValintalistat().put("lasituslista", lasituslista);
		this.getValintalistat().put("varilista", varilista);
		this.getValintalistat().put("vari2lista", vari2lista);
		this.getValintalistat().put("pintahelalista", pintahelalista);
		this.getValintalistat().put("painikelista", painikelista);
		this.getValintalistat().put("ovirakennelista", ovirakennelista);
		this.getValintalistat().put("tilalista", tilalista);
		this.getValintalistat().put("karmisyvyyslista", karmisyvyyslista);
		this.getValintalistat().put("lisavarustelista", lisavarustelista);
		return ovilista;
	}
	
	
	

	private static String kaanna(String lukkorunko, List<String> lista, HashMap<String, String> otsikot) {
		String lr_kaannos = otsikot.get(lukkorunko);
		if(lr_kaannos != null){
			if(!lista.contains(lr_kaannos)){
				lista.add(lr_kaannos);
			}
		}
		return null;
	}

	public class Ovi implements Serializable{
		private static final long serialVersionUID = 1L;
		
		private double hinta;
		private double kpl;
		private String ovimalli;
		private String oviluokka;
		private String ovirakenne;
		private String toimitusviikko;
		private String toimitusvuosi;
		private String tilauksen_tila;
		private String lukkorunko;
		private String karmisyvyys;
		private String lasitus;
		private String vari;
		private String vari2;
		private String pintahelat;
		private String painike;
		/*private String kynnys;*/
		private String oviid;
		private String pariovi;
		private String tilausnumero;
		private String nro;

		public String getTilausnumero() {
			return tilausnumero;
		}

		public void setTilausnumero(String tilausnumero) {
			this.tilausnumero = tilausnumero;
		}

		public String getNro() {
			return nro;
		}

		public void setNro(String nro) {
			this.nro = nro;
		}

		public String getPariovi() {
			return pariovi;
		}

		public void setPariovi(String pariovi) {
			this.pariovi = pariovi;
		}

		public String getOviid() {
			return oviid;
		}

		public void setOviid(String oviid) {
			this.oviid = oviid;
		}

		public String getKarmisyvyys() {
			return karmisyvyys;
		}

		public void setKarmisyvyys(String karmisyvyys) {
			this.karmisyvyys = karmisyvyys;
		}

		public String getLasitus() {
			return lasitus;
		}

		public void setLasitus(String lasitus) {
			this.lasitus = lasitus;
		}

		public String getVari() {
			return vari;
		}

		public void setVari(String vari) {
			this.vari = vari;
		}

		public String getVari2() {
			return vari2;
		}

		public void setVari2(String vari2) {
			this.vari2 = vari2;
		}

		public String getPintahelat() {
			return pintahelat;
		}

		public void setPintahelat(String pintahelat) {
			this.pintahelat = pintahelat;
		}

		public String getPainike() {
			return painike;
		}

		public void setPainike(String painike) {
			this.painike = painike;
		}
		
		
		
		
		
/*			
		public String getKynnys() {
			return kynnys;
		}

		public void setKynnys(String kynnys) {
			this.kynnys = kynnys;
		}
	
		*/

		public String getLukkorunko() {
			return lukkorunko;
		}

		public void setLukkorunko(String lukkorunko) {
			this.lukkorunko = lukkorunko;
		}

		public String getTilauksen_tila() {
			return tilauksen_tila;
		}

		public void setTilauksen_tila(String tilauksen_tila) {
			this.tilauksen_tila = tilauksen_tila;
		}

		public double getKpl() {
			return kpl;
		}

		public void setKpl(double kpl) {
			this.kpl = kpl;
		}

		public String getToimitusviikko() {
			return toimitusviikko;
		}

		public void setToimitusviikko(String toimitusviikko) {
			this.toimitusviikko = toimitusviikko;
		}

		public String getToimitusvuosi() {
			return toimitusvuosi;
		}

		public void setToimitusvuosi(String toimitusvuosi) {
			this.toimitusvuosi = toimitusvuosi;
		}

		public double getHinta() {
			return hinta;
		}

		public void setHinta(double hinta) {
			this.hinta = hinta;
		}

		public String getOvimalli() {
			return ovimalli;
		}

		public void setOvimalli(String ovimalli) {
			this.ovimalli = ovimalli;
		}

		public String getOviluokka() {
			return oviluokka;
		}

		public void setOviluokka(String oviluokka) {
			this.oviluokka = oviluokka;
		}

		public String getOvirakenne() {
			return ovirakenne;
		}

		public void setOvirakenne(String ovirakenne) {
			this.ovirakenne = ovirakenne;
		}

		public Ovi() {
			super();
			// TODO Auto-generated constructor stub
		}
	}

	public Myyntiraportti2() {
		super();
		ovet = this.hae_ovet();
		// TODO Auto-generated constructor stub
	}
	
	
}
