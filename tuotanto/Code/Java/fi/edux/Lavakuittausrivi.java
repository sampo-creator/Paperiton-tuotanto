package fi.edux;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

public class Lavakuittausrivi implements Serializable{
	private static final long serialVersionUID = 1L;

	private String tilausnumero;
	private String lavatyyppi;
	private String lavanumero;
	private String viivakoodit;
	private String lisatiedot;
	private String lahetyslupa;
	private String lavatyyppi2;
	private String lavaid;
	private List<String> sisalto;
	private double yhteensa;
	
	public String getLavanumero() {
		return lavanumero;
	}
	public void setLavanumero(String lavanumero) {
		this.lavanumero = lavanumero;
	}
	public double getYhteensa() {
		return yhteensa;
	}
	public void setYhteensa(double yhteensa) {
		this.yhteensa = yhteensa;
	}
	public List<String> getSisalto() {
		return sisalto;
	}
	public void setSisalto(List<String> sisalto) {
		this.sisalto = sisalto;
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
	
	public String getLavatyyppi2() {
		return lavatyyppi2;
	}
	public void setLavatyyppi2(String lavatyyppi2) {
		this.lavatyyppi2 = lavatyyppi2;
	}
	public String getLavaid() {
		return lavaid;
	}
	public void setLavaid(String lavaid) {
		this.lavaid = lavaid;
	}
	public String getTilausnumero() {
		return tilausnumero;
	}
	public void setTilausnumero(String tilausnumero) {
		this.tilausnumero = tilausnumero;
	}
	public String getLavatyyppi() {
		return lavatyyppi;
	}
	public void setLavatyyppi(String lavatyyppi) {
		this.lavatyyppi = lavatyyppi;
	}
	public String getViivakoodit() {
		return viivakoodit;
	}
	public void setViivakoodit(String viivakoodit) {
		this.viivakoodit = viivakoodit;
	}
	
	public void tayta_sisalto(List<String> viivakoodit){
		this.setSisalto(new Vector<String>());
//		StringBuilder sb = new StringBuilder();
		HashMap<String,Integer> maarat = new HashMap<String,Integer>();
//		System.out.println("this.getViivakoodilista(): " + viivakoodit.size());
		for(String vk: viivakoodit){
			Integer maara = maarat.get(vk);
			if(maara == null){
				maara = 0;
			}
			maara += 1;
			maarat.put(vk, maara);
		}
		for(String vk: maarat.keySet()){
			String sisaltorivi = vk + " (" + maarat.get(vk) + "kpl)";
			this.getSisalto().add(sisaltorivi);
		}
//		System.out.println("sb: " + sb);
//		String kooste = sb.toString();
//		System.out.println("kooste: " + kooste);
//		if(kooste.length() > 0){
//			kooste = kooste.substring(0, kooste.length()-2);
//		}
//		System.out.println("kooste: " + kooste);
//		return kooste;
	}
}
