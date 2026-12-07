package fi.edux;

import java.io.Serializable;
import java.util.List;
import java.util.Vector;
import java.util.Calendar;

import lotus.domino.Document;

public class Tuotetietorivi implements Serializable{
	private static final long serialVersionUID = 1L;

	private String tilausnumero;
	private String rakenne;
	private double kpl;
	private String vastaanotto_lasit;
	private String vastaanotto_kehat;
	private String vastaanotto_karmit;
	private String vastaanotto_alumiinit;
	private String katkonta;
	private String lisakommentti_lasit;
	private String lisakommentti_kehat;
	private String lisakommentti_karmit;
	private String lisakommentti_alumiinit;
	private String lisakommentti_katkonta;
	private String kommentti_lasit;
	private String kommentti_kehat;
	private String kommentti_karmit;
	private String kommentti_alumiinit;
	private String kommentti_katkonta;
	private String viikko;
	private String paiva;
	private String sarja;
	private String tila;
	private Sarja tilaussarja;

	public String getKatkonta() {
		return katkonta;
	}

	public void setKatkonta(String katkonta) {
		this.katkonta = katkonta;
	}

	public String getLisakommentti_katkonta() {
		return lisakommentti_katkonta;
	}

	public void setLisakommentti_katkonta(String lisakommentti_katkonta) {
		this.lisakommentti_katkonta = lisakommentti_katkonta;
	}

	public String getKommentti_katkonta() {
		return kommentti_katkonta;
	}

	public void setKommentti_katkonta(String kommentti_katkonta) {
		this.kommentti_katkonta = kommentti_katkonta;
	}

	public Sarja getTilaussarja() {
		return tilaussarja;
	}

	public void setTilaussarja(Sarja tilaussarja) {
		this.tilaussarja = tilaussarja;
	}

	public String getTila() {
		return tila;
	}

	public void setTila(String tila) {
		this.tila = tila;
	}
	public String getViikko() {
		return viikko;
	}

	public void setViikko(String viikko) {
		this.viikko = viikko;
	}

	public String getPaiva() {
		return paiva;
	}

	public void setPaiva(String paiva) {
		this.paiva = paiva;
	}

	public String getSarja() {
		return sarja;
	}

	public void setSarja(String sarja) {
		this.sarja = sarja;
	}

	public String getKommentti_lasit() {
		return kommentti_lasit;
	}

	public void setKommentti_lasit(String kommentti_lasit) {
		this.kommentti_lasit = kommentti_lasit;
	}

	public String getKommentti_kehat() {
		return kommentti_kehat;
	}

	public void setKommentti_kehat(String kommentti_kehat) {
		this.kommentti_kehat = kommentti_kehat;
	}

	public String getKommentti_karmit() {
		return kommentti_karmit;
	}

	public void setKommentti_karmit(String kommentti_karmit) {
		this.kommentti_karmit = kommentti_karmit;
	}

	public String getKommentti_alumiinit() {
		return kommentti_alumiinit;
	}

	public void setKommentti_alumiinit(String kommentti_alumiinit) {
		this.kommentti_alumiinit = kommentti_alumiinit;
	}

	public String getLisakommentti_lasit() {
		return lisakommentti_lasit;
	}

	public void setLisakommentti_lasit(String lisakommentti_lasit) {
		this.lisakommentti_lasit = lisakommentti_lasit;
	}

	public String getLisakommentti_kehat() {
		return lisakommentti_kehat;
	}

	public void setLisakommentti_kehat(String lisakommentti_kehat) {
		this.lisakommentti_kehat = lisakommentti_kehat;
	}

	public String getLisakommentti_karmit() {
		return lisakommentti_karmit;
	}

	public void setLisakommentti_karmit(String lisakommentti_karmit) {
		this.lisakommentti_karmit = lisakommentti_karmit;
	}

	public String getLisakommentti_alumiinit() {
		return lisakommentti_alumiinit;
	}

	public void setLisakommentti_alumiinit(String lisakommentti_alumiinit) {
		this.lisakommentti_alumiinit = lisakommentti_alumiinit;
	}

	public String getVastaanotto_lasit() {
		return vastaanotto_lasit;
	}

	public void setVastaanotto_lasit(String vastaanotto_lasit) {
		this.vastaanotto_lasit = vastaanotto_lasit;
	}

	public String getVastaanotto_kehat() {
		return vastaanotto_kehat;
	}

	public void setVastaanotto_kehat(String vastaanotto_kehat) {
		this.vastaanotto_kehat = vastaanotto_kehat;
	}

	public String getVastaanotto_karmit() {
		return vastaanotto_karmit;
	}

	public void setVastaanotto_karmit(String vastaanotto_karmit) {
		this.vastaanotto_karmit = vastaanotto_karmit;
	}

	public String getVastaanotto_alumiinit() {
		return vastaanotto_alumiinit;
	}

	public void setVastaanotto_alumiinit(String vastaanotto_alumiinit) {
		this.vastaanotto_alumiinit = vastaanotto_alumiinit;
	}

	public String getTilausnumero() {
		return tilausnumero;
	}

	public void setTilausnumero(String tilausnumero) {
		this.tilausnumero = tilausnumero;
	}

	public double getKpl() {
		return kpl;
	}

	public void setKpl(double kpl) {
		this.kpl = kpl;
	}

	public String getRakenne() {
		return rakenne;
	}

	public void setRakenne(String rakenne) {
		this.rakenne = rakenne;
	}

	public Tuotetietorivi() {
		super();
	}
	
	public static Tuotetietorivi luo_tuotetietorivi(Tuotetiedot tt){
		try{
			String rakenneid = tt.getRakenneid();
			String oviluokka = tt.getOviluokka();
			String ovityyppi = tt.getOvityyppi();
			String pariovitieto = tt.getPariovitieto();
			
			Tuotetietorivi ttr = new Tuotetietorivi();
			
			ttr.setTilausnumero(tt.getTilausnumero());
			ttr.setKpl(tt.getKpl());
//			if("".equals(pariovitieto)){
//				ttr.setKpl(ttr.getKpl()*2);
//			}
			
			
			List<String> poaovirakenteet = new Vector<String>();
			//SA-poa
			poaovirakenteet.add("56353B728FA70D49C2257FF100330527");
			//UA-poa
			poaovirakenteet.add("026D1B4688714B62C2257FF10033341F");

			if(poaovirakenteet.contains(rakenneid)){
				ttr.setRakenne("POA");
			}
			else if("Paneeliovi".equals(oviluokka)){
				ttr.setRakenne("Paneeli");
			}
			else if("Ulko-ovi".equals(oviluokka)
			|| "hdf-pintaiset".equals(ovityyppi.toLowerCase())
			|| "Viennin ovet".equals(oviluokka)){
				ttr.setRakenne("HDF");
			}
			else{
				ttr.setRakenne("Muut");
			}
			return ttr;
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
	
	public static Tuotetietorivi luo_tuotetietorivi2(Document ovidoc, String tilausnumero){
		try{
			String rakenneid = ovidoc.getItemValueString("ovirakenne");
			String oviluokka = ovidoc.getItemValueString("oviluokka");
			String ovityyppi = ovidoc.getItemValueString("ovityyppi");
			String pariovitieto = ovidoc.getItemValueString("pariovitieto");
			double kpl = ovidoc.getItemValueDouble("kpl");
			
			Tuotetietorivi ttr = new Tuotetietorivi();
			
			ttr.setTilausnumero(tilausnumero);
			ttr.setKpl(kpl);
//			if("".equals(pariovitieto)){
//				ttr.setKpl(ttr.getKpl()*2);
//			}
			
			
			List<String> poaovirakenteet = new Vector<String>();
			//SA-poa
			poaovirakenteet.add("56353B728FA70D49C2257FF100330527");
			//UA-poa
			poaovirakenteet.add("026D1B4688714B62C2257FF10033341F");

			if(poaovirakenteet.contains(rakenneid)){
				ttr.setRakenne("POA");
			}
			else if("Paneeliovi".equals(oviluokka)){
				ttr.setRakenne("Paneeli");
			}
			else if("Ulko-ovi".equals(oviluokka)
			|| "hdf-pintaiset".equals(ovityyppi.toLowerCase())
			|| "Viennin ovet".equals(oviluokka)){
				ttr.setRakenne("HDF");
			}
			else{
				ttr.setRakenne("Muut");
			}
			return ttr;
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}
}
