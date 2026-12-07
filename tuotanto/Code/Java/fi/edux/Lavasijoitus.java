package fi.edux;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.NotesException;
import lotus.domino.Session;
import lotus.domino.View;

public class Lavasijoitus implements Serializable {
	private static final long serialVersionUID = 1L;

	private String lava;
	private int kpl;
	private String unid;
	private String oviid;

	public void print(){
}
	
	public String getOviid() {
		return oviid;
	}

	public void setOviid(String oviid) {
		this.oviid = oviid;
	}

	public int getItemValueInteger(String kentta){
		return kpl;
	}
	
	public String getLava() {
		return lava;
	}
	public void setLava(String lava) {
		this.lava = lava;
	}
	public int getKpl() {
		return kpl;
	}
	public void setKpl(int kpl) {
		this.kpl = kpl;
	}
	public String getUniversalID() {
		return unid;
	}
	public void setUnid(String unid) {
		this.unid = unid;
	}
	public static long getSerialVersionUID() {
		return serialVersionUID;
	}

	public Lavasijoitus(lotus.domino.Document doc) {
		
		super();
		try {
			this.setOviid(doc.getItemValueString("oviid"));
			this.setKpl(doc.getItemValueInteger("kpl"));
			this.setLava(doc.getItemValueString("lava"));
			this.setUnid(doc.getUniversalID());
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		// TODO Auto-generated constructor stub
	}

	public Lavasijoitus() {
		super();
		// TODO Auto-generated constructor stub
	}


	public static List<Lavasijoitushaku> hae_oviidt_viivakoodella(List<String> viivakoodit) {
		List<Lavasijoitushaku> lshlist = new Vector<Lavasijoitushaku>();
		HashMap<String, Lavasijoitushaku> lshmap = new HashMap<String, Lavasijoitushaku>();
		HashMap<String,String> tilausmap = new HashMap<String,String>();
		
//		HashMap<String,List<String>> oviidt = new HashMap<String,List<String>>();
		Basics p = new Basics();
		Session session = p.getSession();
		Database aikatauludb = null;
		View view1 = null;
		View view2 = null;
		View view3 = null;
		Document ovidoc = null;
		Document ovidoc_next = null;
		DocumentCollection dc = null;
		try {
			aikatauludb = session.getDatabase("", "Edux/ovihallinta.nsf");
			view1 = aikatauludb.getView("ovetbyViivakoodi");
			view1.setAutoUpdate(false);
			view2 = aikatauludb.getView("tilauksetbyTilausID");
			view2.setAutoUpdate(false);
			view3 = aikatauludb.getView("tilauksenovet");
			view3.setAutoUpdate(false);
			for(String viivakoodi: viivakoodit){
				ovidoc = view1.getDocumentByKey(viivakoodi, true);
				if (ovidoc != null) {
					String oviid = ovidoc.getItemValueString("oviid");
					double kpl = ovidoc.getItemValueDouble("kpl");
					String tilausid = ovidoc.getItemValueString("tilausid");
					
					Document tilausdoc = view2.getDocumentByKey(tilausid,true);
					if(tilausdoc != null){
						String tilausnumero = tilausdoc.getItemValueString("tilausnumero");
						tilausmap.put(tilausid, tilausnumero);
						Lavasijoitushaku lsh = lshmap.get(tilausnumero);
						if(lsh == null){
							lsh = new Lavasijoitushaku();
						}
//						lsh.setOviidt(oviidt);
					
//						lsh.setOvia_yhteensa(lsh.getOvia_yhteensa() + kpl);
						lsh.setTilausUNID(tilausdoc.getUniversalID());
						lsh.setTilausid(tilausdoc.getItemValueString("tilausid"));
						lsh.setTilauksen_merkki(tilausdoc.getItemValueString("merkki"));
						lsh.setTilausnumero(tilausnumero);
						lsh.setKuitattavia(lsh.getKuitattavia()+1);
//						List<String> tilausnumerot = oviidt.get(oviid);
//						if(tilausnumerot == null){
//							tilausnumerot = new Vector<String>();
//						}
//						tilausnumerot.add(tilausnumero);
						Integer ovimaara = lsh.getOvia_by_oviid().get(oviid);
						if(ovimaara == null){
							ovimaara = 0;
						}
						ovimaara += 1;
						lsh.getOvia_by_oviid().put(oviid, ovimaara);
//						lsh.getOvia_by_oviid().put(oviid, ovimaara);
						lsh.getOviidt().put(oviid, oviid);
						lshmap.put(tilausnumero, lsh);
						tilausdoc.recycle();
					}
					ovidoc.recycle();
				}
			}
			
			for(String tilausid: tilausmap.keySet()){
				HashMap<String,String> oviid_viivakoodi_map = new HashMap<String,String>();
				List<String> oviidlista = new Vector<String>();
				String tilausnumero = tilausmap.get(tilausid);
				double ovia_yhteensa = 0.0;
				dc = view3.getAllDocumentsByKey(tilausid,true);
				ovidoc = dc.getFirstDocument();
				while(ovidoc != null){
					String oviid = ovidoc.getItemValueString("oviid");
					String viivakoodi = ovidoc.getItemValueString("viivakoodi");
					oviidlista.add(oviid);
					oviid_viivakoodi_map.put(viivakoodi, oviid);
					double kpl = ovidoc.getItemValueDouble("kpl");
					ovia_yhteensa += kpl;
					ovidoc_next = dc.getNextDocument(ovidoc);
					ovidoc.recycle();
					ovidoc = ovidoc_next;
				}
				Lavasijoitushaku lsh = lshmap.get(tilausnumero);
				if(lsh != null){
					lsh.setOvia_yhteensa(ovia_yhteensa);
					lsh.setKaikki_ovet_idlista(oviidlista);
//					lsh.setOviid_viivakoodi_map(oviid_viivakoodi_map);
				}
				lshmap.put(tilausnumero, lsh);
			}
			
			for(Lavasijoitushaku lsh: lshmap.values()){
				lshlist.add(lsh);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(ovidoc, ovidoc_next, dc, view1, view2, view3, aikatauludb);
		
		return lshlist;
	}
	
	public HashMap<String,Lavasijoitus> lavasijoitukset_by_oviid(){
		HashMap<String,Lavasijoitus> lavasijoitukset = new HashMap<String,Lavasijoitus>();

		Basics basics = new Basics();
		Database db = basics.getDatabase();
		try {
			lotus.domino.Document doc = db.getDocumentByUNID(this.getUniversalID());
			doc.replaceItemValue("kpl", this.getKpl());
			doc.replaceItemValue("lava", this.getLava());
			doc.save();
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return lavasijoitukset;
	}
	

	public void tallenna_uusi(Database db){
		this.print();
//		Basics basics = new Basics();
		try {
//			db = basics.getDatabase();
			lotus.domino.Document doc = db.createDocument();
			doc.replaceItemValue("form","lavasijoitus");
			doc.replaceItemValue("lava", this.getLava());
			doc.replaceItemValue("kpl", this.getKpl());
			doc.replaceItemValue("oviid", this.getOviid());
			doc.computeWithForm(false, false);
			doc.save();
			doc.recycle();
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}
	
//	
//	public void tallenna(){
//		this.print();
//		Basics basics = new Basics();
//		Database db = null;
//		try {
//			db = basics.getDatabase();
//			lotus.domino.Document doc = db.getDocumentByUNID(this.getUniversalID());
//			doc.replaceItemValue("kpl", this.getKpl());
//			doc.replaceItemValue("lava", this.getLava());
//			doc.save();
//		} catch (NotesException e) {
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}
//		Basics.incinerate(db);
//	}
}
