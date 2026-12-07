package fi.edux;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;
import java.util.Vector;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.NotesException;
import lotus.domino.View;

public class Kapasiteettihallinta implements Serializable {
	private static final long serialVersionUID = 1L;
	private String valittuvuosi;
	private String valittukvartaali;
	private String valittuluokka;
	private TreeMap<String,Kapasiteettiyksikko> yksikot;
	// "Tayta kaikki viikot" -toiminnon syotearvot
	private double taytto_kapasiteetti;
	private double taytto_norja;
	// Viimeisimman tallennuksen tulosviesti XPagelle
	private String viesti = "";

	
	//apufunktio, jolla haetaan dokumentin kentästä date-arvo
	private static Calendar KenttatoCalendar(Document doc, String kentta) {
		Calendar retcal = null; 
		try {
		    if (doc.hasItem(kentta)) {
			    if (doc.getFirstItem(kentta).getDateTimeValue()!=null) {
				    retcal = Calendar.getInstance(Locale.GERMAN);
				    retcal.setTime(doc.getFirstItem(kentta).getDateTimeValue().toJavaDate());
			    }
		    }
		} catch (NotesException e) {
			e.printStackTrace();
		}
		return retcal;
	}
	
	public HashMap<String,Integer> hae_lavoitustilanne(List<String> tilausnumerot){
		HashMap<String,Integer> lavoitettu = new HashMap<String,Integer>();
		Basics basics = new Basics();
		Database db = null;
		View view = null;
		View view2 = null;
		Document doc = null;
		Document doc2 = null;
		try{
			db = basics.getSession().getDatabase("", "Edux/tuotanto.nsf");
			view = db.getView("lavatbytilausnumero");
			view2 = db.getView("lavatbylavaid");
			for(String tilausnumero: tilausnumerot){
				doc = view.getDocumentByKey(tilausnumero,true);
				if(doc != null){
					String lavaid = doc.getItemValueString("id");
					int kpl = view2.getAllDocumentsByKey(lavaid,true).getCount();
					Integer lavoitettu_kokonaiskpl = lavoitettu.get(tilausnumero);
					if(lavoitettu_kokonaiskpl != null){
						lavoitettu_kokonaiskpl = lavoitettu_kokonaiskpl + kpl;
						lavoitettu.put(tilausnumero, lavoitettu_kokonaiskpl);
					}
					doc.recycle();
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		Basics.incinerate(db,view,view2,doc,doc2);
		return lavoitettu;
	}
	
	public static TreeMap<String,Double> hae_kapasiteetti(String rakenne, List<String> viikot){
		TreeMap<String,Double> map = new TreeMap<String,Double>();
		Basics basics = new Basics();
		Database db = null;
		View view = null;
		Document doc = null;
		Document next_doc = null;
//		System.out.println("rakenne: " + rakenne);
//		System.out.println("viikot: " + viikot);
		try{
			db = basics.getDatabase();
			view = db.getView("Kapasiteetitviikottain");
			String vuosi = Integer.toString(Calendar.getInstance().get(Calendar.YEAR));
			for(String viikko: viikot){
				double kokonaiskapasiteetti = 0;
				if("Kaikki".equals(rakenne)){
					for(String kone: Tuotannonohjaus_cacheton.konelista_kokoonpano()){
						String hakusana = kone + vuosi + "/" + viikko;
//						System.out.println("hakusana: " + hakusana);
						doc = view.getDocumentByKey(hakusana,true);
//						System.out.println("doc: " + doc);
						if(doc != null){
							double kapasiteetti = doc.getItemValueDouble("kapasiteetti");
							kokonaiskapasiteetti += kapasiteetti;
							doc.recycle();
						}
					}
				}
				else{
					String kone = "";
					if("HDF".equals(rakenne)){
						kone = "Kokoonpano levyovet";
					}
					if("POA".equals(rakenne)){
						kone = "Kokoonpano POA-ovet";
					}
					if("Paneeli".equals(rakenne)){
						kone = "Kokoonpano paneeliovet";
					}
					if("Muut".equals(rakenne)){
						kone = "Kokoonpano levyovet CIMEC";
					}
					String hakusana = kone + vuosi + "/" + viikko;
					doc = view.getDocumentByKey(hakusana,true);
					if(doc != null){
						double kapasiteetti = doc.getItemValueDouble("kapasiteetti");
						kokonaiskapasiteetti += kapasiteetti;
						doc.recycle();
					}
				}
				map.put(viikko, kokonaiskapasiteetti);
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		Basics.incinerate(db,view,doc,next_doc);
		return map;
	}
	
	public void Paivita() {
		yksikot = new TreeMap<String,Kapasiteettiyksikko>();
		
		Basics perus = new Basics();
		Database db = perus.getDatabase();
		try {
			
			
			String startpoint = getValittukvartaali();
			Calendar loopdate = Calendar.getInstance(Locale.GERMAN);
			loopdate.setMinimalDaysInFirstWeek(4);
			loopdate.setFirstDayOfWeek(Calendar.MONDAY);
			loopdate.set(Calendar.YEAR, Integer.parseInt(getValittuvuosi()));
			loopdate.set(Calendar.DAY_OF_MONTH, 1);
//			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy/ww");
			//yyyy/ww
			int startmonth = 0;
			if ("1".equals(startpoint)){
				loopdate.set(Calendar.MONTH, Calendar.JANUARY);
			}
			if ("2".equals(startpoint)){
				loopdate.set(Calendar.MONTH, Calendar.APRIL);
			}
			if ("3".equals(startpoint)){
				loopdate.set(Calendar.MONTH, Calendar.JULY);
			}
			if ("4".equals(startpoint)){
				loopdate.set(Calendar.MONTH, Calendar.OCTOBER);
			}
			//muodostetaan lista
			for (int i = 1;i<15;i++){
				Kapasiteettiyksikko kp = new Kapasiteettiyksikko();
				kp.setLuokka(getValittuluokka());
				kp.setPvm(loopdate.getTime());
				yksikot.put(sdf.format(loopdate.getTime()), kp);
				
//				loopdate.add(Calendar.MONTH, 1);
				loopdate.add(Calendar.DAY_OF_MONTH, 7);
			}
			
			View haku = db.getView("Kapasiteetit");
		
			DocumentCollection coll = haku.getAllDocumentsByKey(getValittuvuosi()+getValittuluokka(),true);
			Document doc = coll.getFirstDocument();
			while(doc!=null){
				Date pvm = Basics.KenttatoDate(doc, "Pvm");
				if (pvm!=null){
					String pvteksti = sdf.format(pvm);
					if(yksikot.containsKey(pvteksti)){
						Kapasiteettiyksikko kpy = yksikot.get(pvteksti);
						if ("".equals(kpy.getId())){
							kpy.setId(doc.getUniversalID());
							kpy.setKapasiteetti(doc.getItemValueDouble("Kapasiteetti"));
							kpy.setKapasiteettiNorja(doc.getItemValueDouble("KapasiteettiNorja"));
							kpy.setLuokka(doc.getItemValueString("Luokka"));
						}
						
					}
				}
				//KAPASITEETTIDOKUMENTIN LUKU
				
				Document nextdoc = coll.getNextDocument(doc);
				doc.recycle();
				doc = null;
				doc = nextdoc;
			}
			
			// Nollataan muutostila kaikilta: tallennus kirjoittaa vain tasta eteenpain muutetut
			for (Kapasiteettiyksikko kpy : yksikot.values()) {
				kpy.merkitseLadatuksi();
			}
			
			Basics.incinerate(haku);
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(db);
	}

	// Tallentaa kaikki muuttuneet viikot yhdella kertaa. Palauttaa tallennettujen viikkojen maaran.
	public int TallennaKaikki() {
		int tallennettu = 0;
		for (Kapasiteettiyksikko kpy : getYksikot().values()) {
			if (kpy.TallennaJosMuuttunut()) {
				tallennettu++;
			}
		}
		if (tallennettu == 0) {
			viesti = "Ei muutoksia.";
		} else {
			viesti = "Tallennettu " + tallennettu + " viikkoa.";
		}
		return tallennettu;
	}

	// Vaihtaa suodattimen: tallentaa ensin muuttuneet, sitten lataa uudet, jotta muokkauksia ei huku.
	public void TallennaJaPaivita() {
		int tallennettu = TallennaKaikki();
		Paivita();
		if (tallennettu > 0) {
			viesti = "Tallennettu " + tallennettu + " viikkoa ennen vaihtoa.";
		} else {
			viesti = "";
		}
	}

	// Asettaa syotetyt arvot kaikille nakyville viikoille muistiin (ei tallenna viela).
	public void TaytaKaikki() {
		for (Kapasiteettiyksikko kpy : getYksikot().values()) {
			kpy.setKapasiteetti(taytto_kapasiteetti);
			kpy.setKapasiteettiNorja(taytto_norja);
		}
		viesti = "Arvot asetettu kaikille viikoille - muista tallentaa.";
	}

	public boolean isMuutoksia() {
		for (Kapasiteettiyksikko kpy : getYksikot().values()) {
			if (kpy.isMuuttunut()) {
				return true;
			}
		}
		return false;
	}

	public TreeMap<String,Kapasiteettiyksikko> getYksikot(){
		if (yksikot==null){
			yksikot = new TreeMap<String,Kapasiteettiyksikko>();
		}

		return yksikot;
	}
	
	public Kapasiteettihallinta() {
		// TODO Auto-generated constructor stub
		Paivita();
	}

	public String getValittuvuosi() {
		if (valittuvuosi==null){
			Date nyt = new Date();
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy");
			valittuvuosi = sdf.format(nyt);
		}
		return valittuvuosi;
	}

	public void setValittuvuosi(String valittuvuosi) {
		this.valittuvuosi = valittuvuosi;
	}
	public Vector<String> vuosivalikko(){
		Vector<String> ret = new Vector<String>();
		Calendar nyt = Calendar.getInstance();
		for (int i = 1;i<6;i++){
			ret.add(Integer.toString(nyt.get(Calendar.YEAR)));
			nyt.add(Calendar.YEAR, 1);
		}
		
		return ret;
	}

	public String getValittukvartaali() {
		if (valittukvartaali==null){
			Calendar nyt = Calendar.getInstance();
			int kknumber = nyt.get(Calendar.MONTH)+1;
			if (kknumber>=1 && kknumber<=3) {
				return "1";
			}
			if (kknumber>=4 && kknumber<=6) {
				return "2";
			}
			if (kknumber>=7 && kknumber<=9) {
				return "3";
			}
			if (kknumber>=10 && kknumber<=12) {
				return "4";
			}
			
		}
		return valittukvartaali;
	}

	public void setValittukvartaali(String valittukvartaali) {
		this.valittukvartaali = valittukvartaali;
	}

	public String getValittuluokka() {
		if (valittuluokka==null){
			valittuluokka=luokkavalikko().get(0);
		}
		return valittuluokka;
	}

	public void setValittuluokka(String valittuluokka) {
		this.valittuluokka = valittuluokka;
	}

	public double getTaytto_kapasiteetti() {
		return taytto_kapasiteetti;
	}

	public void setTaytto_kapasiteetti(double taytto_kapasiteetti) {
		this.taytto_kapasiteetti = taytto_kapasiteetti;
	}

	public double getTaytto_norja() {
		return taytto_norja;
	}

	public void setTaytto_norja(double taytto_norja) {
		this.taytto_norja = taytto_norja;
	}

	public String getViesti() {
		if (viesti == null) {
			viesti = "";
		}
		return viesti;
	}

	public void setViesti(String viesti) {
		this.viesti = viesti;
	}

	
	public static Vector<String> ovityypit() {
		Vector<String>ret = new Vector<String>();
		ret.add("Levyovet");
		ret.add("Levyovet Cimec");
		ret.add("POA-ovet");
		ret.add("Paneeliovet");
		return ret;
	}
	
	public List<String> luokkavalikko() {
		return Tuotannonohjaus_cacheton.konelista_kokoonpano2();
	}
	

}