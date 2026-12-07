package fi.edux;

import java.util.HashMap;

import lotus.domino.NotesException;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;

public class Kaannos {
	private HashMap<String,String> haku;
	public Kaannos(View vw,String kieli) {
		haku=null;
		// TODO Auto-generated constructor stub
	
		try {
			ViewEntryCollection vec = vw.getAllEntriesByKey(kieli,true);
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextentry=null;
				
			while(ve!=null) {
				
				//otsikot.put(ve.getColumnValues().get(0).toString() ,ve.getColumnValues().get(1).toString());
				getHaku().put(ve.getColumnValues().get(1).toString().toUpperCase() ,ve.getColumnValues().get(2).toString());
				nextentry = vec.getNextEntry(ve);
				ve.recycle();
				ve=null;
				ve=nextentry;
			}
			vec.recycle();
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	public HashMap<String, String> getHaku() {
		if (haku==null) {
			haku = new HashMap<String, String>();
		}
		return haku;
	}
	public void setHaku(HashMap<String, String> haku) {
		this.haku = haku;
	}
	
	public String hae(String txt) {
		//erillinen funktio haulle, niin ei tarvi huolehtia null-arvoista
		String ret = txt;
		if (getHaku().containsKey(txt.toUpperCase())) {
			return getHaku().get(txt.toUpperCase());		}
		
		return ret;
	}
}