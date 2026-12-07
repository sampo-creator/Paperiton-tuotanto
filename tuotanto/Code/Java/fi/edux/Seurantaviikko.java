package fi.edux;

import java.io.Serializable;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.TreeMap;
import java.util.Map.Entry;


public class Seurantaviikko implements Serializable {
	private static final long serialVersionUID = 1L;
	private String otsikko;
	private String projektinimi;
	private double kapasiteetti;
	private double tavoite;
	private double varattu;
	private double valmis;
	private String ryhma;
	private TreeMap<String,Double> projektit;
	private TreeMap<String,Double> eralista;
	public Seurantaviikko() {
		// TODO Auto-generated constructor stub
	}
	public String getOtsikko() {
		if (otsikko==null) {
			otsikko="";
		}
		return otsikko;
	}
	public double getValmis() {
		return valmis;
	}
	public void setValmis(double valmis) {
		this.valmis = valmis;
	}
	public double getTavoite() {
		return tavoite;
	}
	public void setTavoite(double tavoite) {
		this.tavoite = tavoite;
	}
	public void setOtsikko(String otsikko) {
		this.otsikko = otsikko;
	}
	public double getKapasiteetti() {
		return kapasiteetti;
	}
	public void setKapasiteetti(double kapasiteetti) {
		this.kapasiteetti = kapasiteetti;
	}
	public double getVarattu() {
		return varattu;
	}
	public void setVarattu(double varattu) {
		this.varattu = varattu;
	}
	public String getProjektinimi() {
		return projektinimi;
	}
	public void setProjektinimi(String projektinimi) {
		this.projektinimi = projektinimi;
	}
	public TreeMap<String, Double> getProjektit() {
		if (projektit==null) {
			projektit=new TreeMap<String,Double>();
		}
		return projektit;
	}
	public void setProjektit(TreeMap<String, Double> projektit) {
		this.projektit = projektit;
	}
	
	
	public TreeMap<String, Double> getEralista() {
		if (eralista==null) {
			eralista = new TreeMap<String,Double>();
		}
		return eralista;
	}
	public void setEralista(TreeMap<String, Double> eralista) {
		this.eralista = eralista;
	}
	public static String escapeHTML(String s) {
	    StringBuilder out = new StringBuilder(Math.max(16, s.length()));
	    for (int i = 0; i < s.length(); i++) {
	        char c = s.charAt(i);
	        if (c > 127 || c == '"' || c == '<' || c == '>' || c == '&') {
	            out.append("&#");
	            out.append((int) c);
	            out.append(';');
	        } else {
	            out.append(c);
	        }
	    }
	    return out.toString();
	}
	public String getTooltip() {
		DecimalFormatSymbols otherSymbols = new DecimalFormatSymbols(Locale.GERMAN);
		otherSymbols.setDecimalSeparator(',');
		otherSymbols.setGroupingSeparator('.'); 
		NumberFormat fm = new DecimalFormat("#0.00",otherSymbols); 
		fm.setRoundingMode(RoundingMode.HALF_UP);
		String ret ="<h5>" + otsikko +"  <br/> " + fm.format(getVarattu()) + " / "+fm.format(getKapasiteetti()) +"</h5>";
		ret +="<ul>";
		//for (Hintarivi hr : ah.getHinnat()) {
		for(Entry<String,Double> entry : getProjektit().entrySet()) {
			  String key = escapeHTML(entry.getKey());
			  double value = entry.getValue();
			  int v2 = (int)value;
			  
			  ret +="<li>" + key +": " +Integer.toString(v2) + "</li>";
			}
		ret +="</ul>";
		return ret;
	}
	public String getRyhma() {
		if (ryhma==null) {
			ryhma="";
		}
		return ryhma;
	}
	public void setRyhma(String ryhma) {
		this.ryhma = ryhma;
	}
	

}
