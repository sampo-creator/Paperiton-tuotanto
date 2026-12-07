package fi.edux;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;
import java.util.Collections;
import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.NotesException;
import lotus.domino.Session;
import lotus.domino.View;


public class Seuranta  implements Serializable {
	private static final long serialVersionUID = 1L;
	private TreeMap<String,TreeMap<String,Seurantaviikko>> viikot;
	private Vector<String> otsikot;
	private String filter;
	private Vector<String>filters;
	private Vector<Map_object>keys;
	private String mode;
	private String naytakk;
	private String naytapv;
	private String naytaalkuperainen;
	
	public Vector<Map_object> getKeys() {
		if(keys == null){
			keys = new Vector<Map_object>();
		}
		return keys;
	}
	public void setKeys(Vector<Map_object> keys) {
		this.keys = keys;
	}
	public Seuranta() {
		// TODO Auto-generated constructor stub
		alusta();


	}
	public double sarakeyht(String sarake) {
		double ret = 0;
		
		 for(String avain:getViikot().keySet()) {
			 
			 TreeMap<String, Seurantaviikko> solukko = getViikot().get(avain);
			 for(String avain2:solukko.keySet()) {
				 if (sarake.equals(avain2)) {
					 ret+=solukko.get(avain2).getVarattu();
				 }
				 
			 }
			 
		 }
			
		
		
		return ret;
	}
	public double riviyht(TreeMap<String,Seurantaviikko> rivi) {
		double ret = 0;
		 for(String avain:rivi.keySet()) {
			 ret+=rivi.get(avain).getVarattu();
		 }
		
		
		
		return ret;
	}
	public double yht() {
		double ret = 0;
	 for(String avain:getViikot().keySet()) {
			 
			 TreeMap<String, Seurantaviikko> solukko = getViikot().get(avain);
//			 for(String avain2:solukko.keySet()) {
				
					 ret+=solukko.get("yhteensa").getVarattu();
//			 }
			 
		 }
		
		return ret;
	}
	public void excel() {
		//Basics.raportti_exceliin("Tuotannon_kuormitus", getViikot(), getOtsikot());
	}
	
	public void alusta() {
		try {
			viikot = new TreeMap<String, TreeMap<String, Seurantaviikko>>();
			otsikot = new Vector<String>();
			Basics perus = new Basics();
			Session session = perus.getSession();
			SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy/ww");
			SimpleDateFormat sdfDate2 = new SimpleDateFormat("yyyyww");
			Database aikatauludb = session.getDatabase("", "Edux/ovihallinta.nsf");
			View ovihaku = aikatauludb.getView("(ovetbyTilausID)");
			ovihaku.setAutoUpdate(false);
			View asiakashaku = aikatauludb.getView("(asiakkaatbyAsiakasID)");
			asiakashaku.setAutoUpdate(false);
			View asiakashaku2 = aikatauludb.getView("(asiakkaatbyAsiakasID2)");
			asiakashaku2.setAutoUpdate(false);
			

			Calendar alku = Calendar.getInstance();
			alku.set(Calendar.HOUR_OF_DAY, 0);
			alku.set(Calendar.MINUTE, 0);
			alku.set(Calendar.SECOND, 0);
			alku.set(Calendar.MILLISECOND, 0);
			Calendar loppu = Calendar.getInstance();
			int nayta = Integer.parseInt(getNaytakk());
			loppu.add(Calendar.MONTH, nayta);
			loppu.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY); //otetaan koko viikko mukaan
			
			if(alku.get(Calendar.YEAR) == 2021){
				alku.add(Calendar.DAY_OF_YEAR, -7);
			}
			
			if ("1".equals(getNaytapv())) {
				alku.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
				loppu = Calendar.getInstance();
				loppu.set(Calendar.DAY_OF_WEEK, Calendar.FRIDAY);
				sdfDate = new SimpleDateFormat("yyyy/MM/dd");
				sdfDate2 = new SimpleDateFormat("yyyyMMdd");
			}
			String loppuhaku = "@Date("+ Integer.toString(loppu.get(Calendar.YEAR))+";"+Integer.toString(loppu.get(Calendar.MONTH)+1)+";"+Integer.toString(loppu.get(Calendar.DAY_OF_MONTH))+")";
			String alkuhaku = "@Date("+ Integer.toString(alku.get(Calendar.YEAR))+";"+Integer.toString(alku.get(Calendar.MONTH)+1)+";"+Integer.toString(alku.get(Calendar.DAY_OF_MONTH))+")";
			DocumentCollection coll = null;

			String alkuvko  = sdfDate2.format(alku.getTime());
			String loppuvko = sdfDate2.format(loppu.getTime());
			
			int alkuvkonumero = Integer.parseInt(alkuvko);

			String hakulause = "Form=\"Tilaus\" & @TextToNumber(Toimitusvuosi)>2019 & (!@IsAvailable($Conflict)) & Tila*=\"Tilausvahvistus\":\"Tilaus\":\"Tuotannossa\" & Tilausvahvistus!=\"\"";
			//hakulause+=" & @TextToNumber(Toimitusvuosi+@Right(\"0\"+Toimitusviikko;2))>=" +alkuvko;
			hakulause+=" & @TextToNumber(Toimitusvuosi+@Right(\"0\"+Toimitusviikko;2))<=" +loppuvko;
			hakulause+=" & !@IsError(@TextToNumber(Toimitusviikko)) & !@IsError(@TextToNumber(Toimitusvuosi))";
			coll = aikatauludb.search(hakulause,null,0);
//			}
			Document doc = coll.getFirstDocument();
			boolean print=true;
			while(doc!=null) {
				Document nextdoc = coll.getNextDocument(doc);

					String asiakasid = doc.getItemValueString("AsiakasID");
					String asiakasnimi = "x";
					if ("asiakas".equals(getFilter()) &&(!"".equals(asiakasid))) {
						Document asdoc = asiakashaku2.getDocumentByKey(asiakasid,true);
						if (asdoc!=null){
							asiakasnimi = asdoc.getItemValueString("Asiakas");
							Basics.incinerate(asdoc);
						} else {
							asiakasnimi =asiakasid;
						}
					}
					String teid = doc.getItemValueString("TilausID");
					HashMap<String,Double> ovimaarat = new HashMap<String,Double>();
					DocumentCollection ovet = ovihaku.getAllDocumentsByKey(teid,true);
					Document ovidoc = ovet.getFirstDocument();
					while(ovidoc!=null){
						
						if ("asiakas".equals(getFilter())) {
							//Jos valittu asiakas, niin n‰ytet‰‰n kauppasummat asiakkaittain
							double kpl = ovidoc.getItemValueDouble("Hinta");
							String tyyppi = asiakasnimi;
							if (ovimaarat.containsKey(tyyppi)){
								ovimaarat.put(tyyppi, ovimaarat.get(tyyppi)+kpl);
							} else {
								ovimaarat.put(tyyppi, kpl);
							}
							
						} else {
							double kpl = ovidoc.getItemValueDouble("Kpl");
							String tyyppi="Ei luokkaa";
							String oviluokka = ovidoc.getItemValueString("Oviluokka");
							String ovityyppi = ovidoc.getItemValueString("Ovityyppi");
							if ("parvekeovi".equals(oviluokka.toLowerCase()) && "alumiinipintaiset".equals(ovityyppi.toLowerCase())){
								tyyppi = "POA";
							}
							if ("ulko-ovi".equals(oviluokka.toLowerCase()) || "hdf-pintaiset".equals(ovityyppi.toLowerCase())){
								tyyppi="Ulko-ovet";
							}
							if ("paneeliovi".equals(oviluokka.toLowerCase()) ){
								tyyppi="Paneeli";
							}
							
							if ("viennin ovet".equals(oviluokka.toLowerCase()) ){
								tyyppi="Viennin ovet";
							}
							
							
							if ("sis‰ovi".equals(oviluokka.toLowerCase()) ){
								tyyppi=ovityyppi;
							}
							if (ovimaarat.containsKey(tyyppi)){
								ovimaarat.put(tyyppi, ovimaarat.get(tyyppi)+kpl);
							} else {
								ovimaarat.put(tyyppi, kpl);
							}
							
						}
						
						
						Document nextovi = ovet.getNextDocument(ovidoc);
						Basics.incinerate(ovidoc);
						ovidoc = null;
						ovidoc = nextovi;
					}
					String vko = doc.getItemValueString("Toimitusvuosi")+"/";
					boolean myohassa = false;
					boolean lisaataulukkoon = true;
					try {
						String formatted = String.format("%02d", Integer.parseInt(doc.getItemValueString("Toimitusviikko")));
						int vertailuvko = Integer.parseInt(doc.getItemValueString("Toimitusvuosi")+formatted);
						if (vertailuvko<alkuvkonumero){
							myohassa = true;
						}
						vko+=formatted;
					} catch(Exception e) {
						vko+=doc.getItemValueString("Toimitusviikko");
					}
					if (myohassa){
						vko=" Myˆh‰ss‰";
						if ("".equals(doc.getItemValueString("Tilausvahvistus"))){
							//lisaataulukkoon = false;
							vko+=" ei vahv.";
						}
					}
					String merkki = doc.getItemValueString("Tilausnumero");
					for(Map.Entry<String, Double> ov : ovimaarat.entrySet()){
						
						if (lisaataulukkoon){
							lisaa(vko, ov.getKey(), ov.getValue(), merkki);
						}
				
					}

	

				doc.recycle();
				doc = null;
				doc = nextdoc;
			}
			if (otsikot!=null) {
				Collections.sort(otsikot);
			}
			

			
			//Muodostetaan yhteens‰ solu
			List<Map_object> map_objects = new Vector<Map_object>();
			for(Map.Entry<String,TreeMap<String,Seurantaviikko>> es: this.getViikot().entrySet()){
				double yhteensa = this.riviyht(es.getValue());
				Seurantaviikko sv = new Seurantaviikko();
				sv.setVarattu(yhteensa);
				sv.setOtsikko("Yhteens‰");
				this.getViikot().get(es.getKey()).put("yhteensa", sv);
				
				Map_object mo = new Map_object();
				mo.setKey(es.getKey());
				mo.setValue(yhteensa);
				mo.setData(es.getValue());
//				mo.getData().va
				
				map_objects.add(mo);
			}
			Collections.sort(map_objects, new Map_object_comparator());
			this.getKeys().clear();
			this.getKeys().addAll(map_objects);
			print = false;
		
	//muodostetaan yhteens‰ solu loppuu
			
			View kphaku = perus.getDatabase().getView("Kapasiteetitviikottain");
			kphaku.setAutoUpdate(false);
			jarjesta(kphaku);
			Basics.incinerate(aikatauludb,ovihaku,asiakashaku,asiakashaku2,kphaku);

		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}
	

	private class Map_object_comparator implements Serializable, Comparator<Map_object>
	{
		private static final long serialVersionUID = 1L;

		// Used for sorting in ascending order of
	    // name
	    public int compare(Map_object a, Map_object b)
	    {
	        return (int) (b.getValue() - a.getValue());
	    }
	}
	
	private class Map_object implements Serializable{
		private static final long serialVersionUID = 1L;
		
		private String key;
		private double value;
		private TreeMap<String, Seurantaviikko> data;
		
		public TreeMap<String, Seurantaviikko> getData() {
			if(data == null){
				data = new TreeMap<String, Seurantaviikko>();
			}
			return data;
		}
		public void setData(TreeMap<String, Seurantaviikko> data) {
			this.data = data;
		}
		public String getKey() {
			return key;
		}
		public void setKey(String key) {
			this.key = key;
		}
		public double getValue() {
			return value;
		}
		public void setValue(double value) {
			this.value = value;
		}
		public Map_object() {
			super();
			// TODO Auto-generated constructor stub
		}
		
	}
	
	private void lisaa(String vko, String solu, double va, String projektinimi) {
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
			viikko.put(vko, sv);
		}

		if (sv.getProjektit().containsKey(projektinimi)) {
			double luku = sv.getProjektit().get(projektinimi);
			sv.getProjektit().put(projektinimi, luku+va);
		} else {
			sv.getProjektit().put(projektinimi, va);
		}
	}
	private void jarjesta(View kapasiteettihaku) {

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
				String hakuavain = avain+viikkootsikko;
				Document kapadoc;
				try {
					kapadoc = kapasiteettihaku.getDocumentByKey(hakuavain,true);
					if (kapadoc!=null) {
						sv.setKapasiteetti(kapadoc.getItemValueDouble("Kapasiteetti"));
						kapadoc.recycle();
						kapadoc = null;
					}

				} catch (NotesException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}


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


}
