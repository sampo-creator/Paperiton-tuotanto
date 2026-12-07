package fi.edux;

import java.io.Serializable;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Vector;

import lotus.domino.DocumentCollection;
import lotus.domino.NotesException;
import lotus.domino.View;
import lotus.domino.Document;

public class Kapacache implements Serializable {
	private static final long serialVersionUID = 1L;
	private HashMap<String, Double> kapasiteetti;
	public Kapacache() {
		// TODO Auto-generated constructor stub
		init();
	}
	public void init() {
		Basics p = new Basics();
		try {
			View kapahaku = p.getDatabase().getView("KapasiteetitByProsessiJaVuosi");
			kapahaku.setAutoUpdate(false);
			Calendar c = Calendar.getInstance();
			String hakuv1 = Integer.toString(c.get(Calendar.YEAR))+"/1";
			String hakuv2 = Integer.toString(c.get(Calendar.YEAR))+"/2";
			if (c.get(Calendar.MONTH)>=Calendar.JULY) {
				 hakuv1 = Integer.toString(c.get(Calendar.YEAR))+"/2";
				 hakuv2 = Integer.toString(c.get(Calendar.YEAR)+1)+"/1";
			}
			DocumentCollection coll = kapahaku.getAllDocumentsByKey("Tuotanto-"+hakuv1,true);
			processcoll(coll);
		
			coll.recycle();
			coll = kapahaku.getAllDocumentsByKey("Tuotanto-"+hakuv2,true);
			processcoll(coll);
			coll.recycle();
			 
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	}
	 public static String strright(String value, int length) {
	        // To get right characters from a string, change the begin index.
	        return value.substring(value.length() - length);
	    }
	@SuppressWarnings("unchecked")
	private void processcoll(DocumentCollection coll) {
		Document doc;
		try {
			doc = coll.getFirstDocument();
			while(doc!=null) {
			
				String aika = Integer.toString(doc.getItemValueInteger("Vuosi")) + "/" + strright("0"+Integer.toString(doc.getItemValueInteger("Vko")),2);
				double kapa = doc.getItemValueDouble("Kapasiteetti");
				//Solut
				Vector<String> v = doc.getItemValue("Solut");
				if (v!=null) {
					Iterator<String> itr = v.iterator();
					while(itr.hasNext()) {
						String solu = itr.next();
						String ryhma = aika +"/" + solu;
						if (getKapasiteetti().containsKey(ryhma)) {
							getKapasiteetti().put(ryhma, getKapasiteetti().get(ryhma)+kapa);
						} else {
							getKapasiteetti().put(ryhma, kapa);
						}
					}
				}
			
			
			
				
			
					
				Document nextdoc = coll.getNextDocument(doc);
				doc.recycle();
				doc = null;
				doc = nextdoc;
			}
			
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	
	}
	public HashMap<String, Double> getKapasiteetti() {
		if (kapasiteetti==null) {
			kapasiteetti=new HashMap<String,Double>();
		}
		return kapasiteetti;
	}
	public void setKapasiteetti(HashMap<String, Double> kapasiteetti) {
		this.kapasiteetti = kapasiteetti;
	}

}
