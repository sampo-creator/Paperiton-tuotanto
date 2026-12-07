package fi.edux;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import fi.sentatel.notesorm.Basics;

import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.View;

public class Tilauskanta implements Serializable{
	private static final long serialVersionUID = 1L;

	public List<Tilaussisalto> ovet_rakenteittain(String tilausid, View tilauksenovet){
		List<Tilaussisalto> ovet_rakenteittain = new Vector<Tilaussisalto>();
		Tilaussisalto tilaussisalto = new Tilaussisalto();
		ovet_rakenteittain.add(tilaussisalto);
		DocumentCollection dc = null;
		Document doc = null;
		Document next_doc = null;
		List<String> poaovirakenteet = new Vector<String>();
		//SA-poa
		poaovirakenteet.add("56353B728FA70D49C2257FF100330527");
		//UA-poa
		poaovirakenteet.add("026D1B4688714B62C2257FF10033341F");
		try{
			dc = tilauksenovet.getAllDocumentsByKey(tilausid,true);
			doc = dc.getFirstDocument();
			while(doc != null){
				String rakenne = doc.getItemValueString("ovirakenne");
				String oviluokka = doc.getItemValueString("oviluokka");
				String ovityyppi = doc.getItemValueString("ovityyppi");
			//	System.out.println(rakenne + " - " + oviluokka + " - " + ovityyppi);
				double kpl = doc.getItemValueDouble("kpl");
				if(poaovirakenteet.contains(rakenne)){
					tilaussisalto.setPoa(tilaussisalto.getPoa() + kpl);
				}
				else if("Paneeliovi".equals(oviluokka)){
					tilaussisalto.setPaneeli(tilaussisalto.getPaneeli() + kpl);
				}
				else if("Ulko-ovi".equals(oviluokka)
				|| "hdf-pintaiset".equals(ovityyppi.toLowerCase())
				|| "Viennin ovet".equals(oviluokka)){
					tilaussisalto.setHdf(tilaussisalto.getHdf() + kpl);
				}
				else{
					tilaussisalto.setMuut(tilaussisalto.getMuut() + kpl);
				}
				next_doc = dc.getNextDocument(doc);
				doc.recycle();
				doc = next_doc;
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		Basics.incinerate(doc,next_doc,dc);
		return ovet_rakenteittain;
	}
	
	public class Tilaussisalto implements Serializable{
		private static final long serialVersionUID = 1L;

		private double poa;
		private double paneeli;
		private double hdf;
		private double muut;
		
		public double getMuut() {
			return muut;
		}
		public void setMuut(double muut) {
			this.muut = muut;
		}
		public double getHdf() {
			return hdf;
		}
		public void setHdf(double hdf) {
			this.hdf = hdf;
		}
		public double getPoa() {
			return poa;
		}
		public void setPoa(double poa) {
			this.poa = poa;
		}
		public double getPaneeli() {
			return paneeli;
		}
		public void setPaneeli(double paneeli) {
			this.paneeli = paneeli;
		}
		
	}
}
