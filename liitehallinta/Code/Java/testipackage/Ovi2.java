package testipackage;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import testipackage.ENUMS.KATISYYS;
import testipackage.ENUMS.LASITUS;
import testipackage.ENUMS.OVILUOKKA;
import testipackage.ENUMS.PARIOVITIETO;
import testipackage.ENUMS.RAKENNE;
import testipackage.ENUMS.TAYSLASINEN;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaluokatPronet;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.customer.notesorm.TietokantaluokatPronet.DB_Tilaus;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus.DB_Tilaussarja;
import fi.customer.notesorm.TietokantaluokatVarastohallinta.Saldovahennys;
import fi.edux.Formatointi;
import fi.edux.Liite_karmitilaus_EXCEL;
import fi.edux.Materiaalitieto;
import fi.edux.Valinta;
import fi.sentatel.notesorm.Interface_ENUMS;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.Tietokantaolio;


public class Ovi2 extends Tietokantaolio implements Serializable {
	private static final long serialVersionUID = 1L;
	
	public static final String FORM_ID_KENTTA = "oviid";
	
	public List<Saldovahennys> hae_saldovahennykset_varastokoodilla(String varastokoodi){
		List<Saldovahennys> vahennykset = new ArrayList<Saldovahennys>(); 
		vahennykset = this.getSaldovahennykset_by_varastokoodi().get(varastokoodi);
		if(vahennykset == null){
			vahennykset = new ArrayList<Saldovahennys>();
		}
		return vahennykset;
	}
	
	public HashMap<String,List<Saldovahennys>> saldovahennykset_by_varastokoodi;
	
	public HashMap<String,List<Saldovahennys>> getSaldovahennykset_by_varastokoodi() {
		if(saldovahennykset_by_varastokoodi == null){
			saldovahennykset_by_varastokoodi = new HashMap<String,List<Saldovahennys>>();
		}
		return saldovahennykset_by_varastokoodi;
	}

	public void setSaldovahennykset_by_varastokoodi(HashMap<String,List<Saldovahennys>> saldovahennykset_by_varastokoodi) {
		this.saldovahennykset_by_varastokoodi = saldovahennykset_by_varastokoodi;
	}

	private List<String> varastoartikkelit;
	private boolean nayta_varastoartikkelit = false;
	
	public void toggle_nayta_varastoartikkelit(){
		this.setNayta_varastoartikkelit(!this.isNayta_varastoartikkelit());
	}
	
	public boolean isNayta_varastoartikkelit() {
		return nayta_varastoartikkelit;
	}

	public void setNayta_varastoartikkelit(boolean nayta_varastoartikkelit) {
		this.nayta_varastoartikkelit = nayta_varastoartikkelit;
	}

	public List<String> getVarastoartikkelit() {
		if(varastoartikkelit == null){
			varastoartikkelit = new Vector<String>();
		}
		return varastoartikkelit;
	}

	public void setVarastoartikkelit(List<String> varastoartikkelit) {
		this.varastoartikkelit = varastoartikkelit;
	}

	public List<Materiaalitieto> hae_ovimateriaalit(){
		
		List<Materiaalitieto> materiaalit = new Vector<Materiaalitieto>();
		
		//Vaakapuut
		Materiaalitieto vaakapuut = new Materiaalitieto();
		vaakapuut.setMateriaali("mänty");
		vaakapuut.setLeveys(this.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue());
		vaakapuut.setPituus(this.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu").getDoubleValue()*2);
//		vaakapuut.setPaksuus(this.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue());
		vaakapuut.setTyyppi("oven runkopuu");
		vaakapuut.setLuokka("oven runkopuu");
		materiaalit.add(vaakapuut);
		
		for(int j = 0; j < this.getDokumentin_kentat().get("jakopuiden_lkm").getDoubleValue(); ++j){
			Materiaalitieto jakopuut = new Materiaalitieto();
			jakopuut.setMateriaali("mänty");
			jakopuut.setLeveys(this.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue());
			jakopuut.setPituus(this.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu").getDoubleValue());
//			jakopuut.setPaksuus(this.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue());
			jakopuut.setTyyppi("oven runkopuu");
			jakopuut.setLuokka("oven runkopuu");
			materiaalit.add(jakopuut);
		}
		
		//Pystypuut
		Materiaalitieto pystypuut = new Materiaalitieto();
		pystypuut.setMateriaali("mänty");
		pystypuut.setLeveys(this.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue());
		pystypuut.setPituus(this.getDokumentin_kentat().get("runkopuun_pituus_pystypuu").getDoubleValue()*2);
//		pystypuut.setPaksuus(this.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue());
		pystypuut.setTyyppi("oven runkopuu");
		pystypuut.setLuokka("oven runkopuu");
		materiaalit.add(pystypuut);
		
		//Levikkeellisillä oville levikepuolen oven tiedot mukaan
		if(
				PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(this.getPariovitieto())
				||
				PARIOVITIETO.LEVIKE.equals(this.getPariovitieto())
		){
			//Vaakapuut
			Materiaalitieto vaakapuut_levike = new Materiaalitieto();
			vaakapuut_levike.setMateriaali("mänty");
			vaakapuut_levike.setLeveys(this.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue());
			vaakapuut_levike.setPituus(this.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu_levikeovi").getDoubleValue()*2);
//			vaakapuut_levike.setPaksuus(this.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue());
			vaakapuut_levike.setTyyppi("oven runkopuu");
			vaakapuut_levike.setLuokka("oven runkopuu");
			materiaalit.add(vaakapuut_levike);
			
			for(int j = 0; j < this.getDokumentin_kentat().get("jakopuiden_lkm").getDoubleValue(); ++j){
				Materiaalitieto jakopuut = new Materiaalitieto();
				jakopuut.setMateriaali("mänty");
				jakopuut.setLeveys(this.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue());
				jakopuut.setPituus(this.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu_levikeovi").getDoubleValue());
//				jakopuut.setPaksuus(this.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue());
				jakopuut.setTyyppi("oven runkopuu");
				jakopuut.setLuokka("oven runkopuu");
				materiaalit.add(jakopuut);
			}
			
			//Pystypuut
			materiaalit.add(pystypuut);
		}
		
		//karmit
		double karmin_pituus_pysty = this.getDokumentin_kentat().get("karmin_pituus_pysty").getDoubleValue();
		double ovileveys = this.getDokumentin_kentat().get("ovileveys").getDoubleValue();
		double karmisyvyys = this.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getDoubleValue();
		Materiaalitieto karmipuut = new Materiaalitieto();
		karmipuut.setMateriaali("mänty");
		karmipuut.setLuokka(Liite_karmitilaus_EXCEL.karmityyppi(this));
		karmipuut.setLeveys(karmisyvyys);
		karmipuut.setPituus(karmin_pituus_pysty*2+ovileveys);
		karmipuut.setPaksuus(0);
		karmipuut.setTyyppi("karmi");
		materiaalit.add(karmipuut);
		
		//kynnykset
		double kynnyksen_pituus = this.getDokumentin_kentat().get("kynnyksen_pituus").getDoubleValue();
		double kynnyksen_paksuus_ulkoapain = this.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain").getDoubleValue();
		String kynnystyyppi = this.hae_kynnystieto_kokoonpanolappu(false);
		Materiaalitieto kynnykset = new Materiaalitieto();
		kynnykset.setMateriaali("koivu");
		kynnykset.setLuokka(kynnystyyppi);
		kynnykset.setLeveys(karmisyvyys);
		kynnykset.setPituus(kynnyksen_pituus);
		kynnykset.setPaksuus(kynnyksen_paksuus_ulkoapain);
		kynnykset.setTyyppi("kynnys");
		materiaalit.add(kynnykset);
		
		return materiaalit;
	}
	
//	public List<Materiaalitieto> hae_ovimateriaalit(){
//		List<Materiaalitieto> materiaalit = new Vector<Materiaalitieto>();
//		
//		//Vaakapuut
//		Materiaalitieto vaakapuut = new Materiaalitieto();
//		vaakapuut.setMateriaali("mänty");
//		vaakapuut.setLeveys(this.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu").getDoubleValue());
//		vaakapuut.setPituus(this.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu").getDoubleValue()*2);
//		vaakapuut.setPaksuus(this.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue());
//		vaakapuut.setTyyppi("oven runkopuu");
//		materiaalit.add(vaakapuut);
//		
//		for(int j = 0; j < this.getDokumentin_kentat().get("jakopuiden_lkm").getDoubleValue(); ++j){
//			Materiaalitieto jakopuut = new Materiaalitieto();
//			jakopuut.setMateriaali("mänty");
//			jakopuut.setLeveys(this.getDokumentin_kentat().get("runkopuun_leveys_jakopuu").getDoubleValue());
//			jakopuut.setPituus(this.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu").getDoubleValue());
//			jakopuut.setPaksuus(this.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue());
//			jakopuut.setTyyppi("oven runkopuu");
//			materiaalit.add(jakopuut);
//		}
//		
//		//Pystypuut
//		Materiaalitieto pystypuut = new Materiaalitieto();
//		pystypuut.setMateriaali("mänty");
//		pystypuut.setLeveys(this.getDokumentin_kentat().get("runkopuun_leveys_pystypuu").getDoubleValue());
//		pystypuut.setPituus(this.getDokumentin_kentat().get("runkopuun_pituus_pystypuu").getDoubleValue()*2);
//		pystypuut.setPaksuus(this.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue());
//		pystypuut.setTyyppi("oven runkopuu");
//		materiaalit.add(pystypuut);
//		
//		//Levikkeellisillä oville levikepuolen oven tiedot mukaan
//		if(
//				PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(this.getPariovitieto())
//				||
//				PARIOVITIETO.LEVIKE.equals(this.getPariovitieto())
//		){
//			//Vaakapuut
//			Materiaalitieto vaakapuut_levike = new Materiaalitieto();
//			vaakapuut_levike.setMateriaali("mänty");
//			vaakapuut_levike.setLeveys(this.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu").getDoubleValue());
//			vaakapuut_levike.setPituus(this.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu_levikeovi").getDoubleValue()*2);
//			vaakapuut_levike.setPaksuus(this.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue());
//			vaakapuut_levike.setTyyppi("oven runkopuu");
//			materiaalit.add(vaakapuut_levike);
//			
//			for(int j = 0; j < this.getDokumentin_kentat().get("jakopuiden_lkm").getDoubleValue(); ++j){
//				Materiaalitieto jakopuut = new Materiaalitieto();
//				jakopuut.setMateriaali("mänty");
//				jakopuut.setLeveys(this.getDokumentin_kentat().get("runkopuun_leveys_jakopuu").getDoubleValue());
//				jakopuut.setPituus(this.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu_levikeovi").getDoubleValue());
//				jakopuut.setPaksuus(this.getDokumentin_kentat().get("runkopuun_paksuus").getDoubleValue());
//				jakopuut.setTyyppi("oven runkopuu");
//				materiaalit.add(jakopuut);
//			}
//			
//			//Pystypuut
//			materiaalit.add(pystypuut);
//		}
//		
//		//karmit
//		double karmin_pituus_pysty = this.getDokumentin_kentat().get("karmin_pituus_pysty").getDoubleValue();
//		double ovileveys = this.getDokumentin_kentat().get("ovileveys").getDoubleValue();
//		double karmisyvyys = this.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getDoubleValue();
//		Materiaalitieto karmipuut = new Materiaalitieto();
//		karmipuut.setMateriaali("mänty");
//		karmipuut.setLuokka(Liite_karmitilaus_EXCEL.karmityyppi(this));
//		karmipuut.setLeveys(karmisyvyys);
//		karmipuut.setPituus(karmin_pituus_pysty*2+ovileveys);
//		karmipuut.setPaksuus(0);
//		karmipuut.setTyyppi("karmi");
//		materiaalit.add(karmipuut);
//		
//		//kynnykset
//		double kynnyksen_pituus = this.getDokumentin_kentat().get("kynnyksen_pituus").getDoubleValue();
//		double kynnyksen_paksuus_ulkoapain = this.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain").getDoubleValue();
//		String kynnystyyppi = this.hae_kynnystieto_kokoonpanolappu(false);
//		Materiaalitieto kynnykset = new Materiaalitieto();
//		kynnykset.setMateriaali("koivu");
//		kynnykset.setLuokka(kynnystyyppi);
//		kynnykset.setLeveys(karmisyvyys);
//		kynnykset.setPituus(kynnyksen_pituus);
//		kynnykset.setPaksuus(kynnyksen_paksuus_ulkoapain);
//		kynnykset.setTyyppi("kynnys");
//		materiaalit.add(kynnykset);
//		
//		return materiaalit;
//	}
	
	@Override
	public List<String> getFormin_kentat_DATE() {
		return Arrays.asList(
		);
	}
	@Override
	public List<String> getFormin_kentat_DOUBLE() {
		return Arrays.asList(
			"hinta",
			"kpl",
			"karmisyvyys2",
			"nro",
			"sarana_lkm",
			"potkupellinkorkeus"
		);
	}
	@Override
	public List<String> getFormin_kentat_LIST() {
		return Arrays.asList(
		);
	}
	
	@Override
	public List<String> getFormin_kentat_STRING() {
		return Arrays.asList(
				DB_Tilaussarja.FORM_ID_KENTTA,
				DB_Tilaus.FORM_ID_KENTTA,
				"omatieto",
				"ean",
				"heloitusmalli",
				"huom",
				"jakopuu",
//				"jakopuu1",
				"jakopuu2",
				"kynnys",
				"kaksivari",
				"karmisyvyys",
				"karmivari",
				"karmivari2",
				"karmivari3",
				"karmitulppa",
				"kuultosavy",
				"kuultosavy2",
				"lasiaukko",
				"lasiaukkokorkeus",
				"lasiaukkoleveys",
				"lasitus",
				"lasitus2",
				"lasitus_vaihtoehto2",
				"lasitus_vaihtoehto3",
				"lasivahvuus",
				"lasipaksuus1_sisa",
				"lasipaksuus2_sisa",
				"lasipaksuus3_sisa",
				"lasipaksuus1_ulko",
				"lasipaksuus2_ulko",
				"lasipaksuus3_ulko",
				"levike",
				"littera",
				"lukkopesa",
				"lukkorunko",
				"lukkorunko2",
				"oven_vari",
				"oventilausnumero_vienti",
				"ovikatisyys",
				"ovikorkeus",
				"ovileveys",
				"oviluokka",
				"ovimalli",
				"ovirakenne",
				"ovityyppi",
				"oviid",
				"painike",
				"painike_asennus",
				"pakettitarrateksti",
				"palotiiviste",
				"paneeli",
				"paneeli2",
				"pariovi",
				"pintahelat",
				"ei_laseja",
				"ovireuna",
				"ovireuna_pinta",
				"ovireuna_vari",
				"ral",
				"ral2",
				"ristikkovalinta",
				"sarjoitus",
				"saranat",
				"teknos",
				"teknos2",
				"tilaussarjaid",
				"tuotannon_vaihe",
				"tyyppihyvaksynta",
				"vari",
				"varikartta",
				"varikartta2",
				"vari2",
				"varustetilaus",
				"viilu",
				"viilu2",
				"viivakoodi",
				"viivakoodi_levike"
		);
	}
	
	public Ovi2() {
		super();
		this.setOliotyyppi(TIETOKANTALUOKKA.OVI);
		this.setForm("Ovi");
		this.setFormID_kentta(Ovi2.FORM_ID_KENTTA);
		this.setSovellus(TietokantaluokatPronet.PRONET);
	}

	@Override
	public void tallenna_kaikki_tiedot(){
		TietokantaKasittely.tallenna_dokumentti(this);
	}

	@Override
	public List<Interface_ENUMS> getSisaltotyypit() {
		List<Interface_ENUMS> sisaltotyypit = new Vector<Interface_ENUMS>(); 
//		sisaltotyypit.add(TIETOKANTALUOKKA.LISAVARUSTE);
		return sisaltotyypit;
	}
	@Override
	public void tayta_kaikki_tiedot() {
		try{
//		TietokantaKasittelyHelper.tayta_sisalto(this, TIETOKANTALUOKKA.LISAVARUSTE, "(varusteetbyOviID)");
		}
		catch(Exception e){
			e.printStackTrace();
		}
		
	}

	public LASITUS getLasitus() {
		LASITUS enumerointi = (LASITUS) this.getDokumenttiin_kuulumattomat_kentat().get("enum_lasitus").getEnumerointi();
		if(enumerointi == null){
			enumerointi = LASITUS.EI_TUNNISTETTU;
		}
		return enumerointi;
	}


	public TAYSLASINEN getTayslasinen() {
		TAYSLASINEN enumerointi = (TAYSLASINEN) this.getDokumenttiin_kuulumattomat_kentat().get("enum_tayslasinen").getEnumerointi();
		if(enumerointi == null){
			enumerointi = TAYSLASINEN.EI;
		}
		return enumerointi;
	}

	public PARIOVITIETO getPariovitieto() {
		PARIOVITIETO enumerointi = (PARIOVITIETO) this.getDokumenttiin_kuulumattomat_kentat().get("enum_pariovitieto").getEnumerointi();
		if(enumerointi == null){
			enumerointi = PARIOVITIETO.EI_PARIOVI;
		}
		return enumerointi;
	}

	public RAKENNE getRakenne() {
		RAKENNE enumerointi = (RAKENNE) this.getDokumenttiin_kuulumattomat_kentat().get("enum_ovirakenne").getEnumerointi();
		if(enumerointi == null){
			enumerointi = RAKENNE.EI_TUNNISTETTU;
		}
		return enumerointi;
	}

	public OVILUOKKA getOviluokka() {
		OVILUOKKA enumerointi = (OVILUOKKA) this.getDokumenttiin_kuulumattomat_kentat().get("enum_oviluokka").getEnumerointi();
		if(enumerointi == null){
			enumerointi = OVILUOKKA.EI_TUNNISTETTU;
		}
		return enumerointi;
	}

	public KATISYYS getOvikatisyys() {
		KATISYYS enumerointi = (KATISYYS) this.getDokumenttiin_kuulumattomat_kentat().get("enum_katisyys").getEnumerointi();
		if(enumerointi == null){
			enumerointi = KATISYYS.EI_TUNNISTETTU;
		}
		return enumerointi;
	}
	
	public String hae_karmitieto_kokoonpanolappu(){

	    String karmisyvyys = this.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getStringValue();
	    if("Ei karmia".equals(karmisyvyys)){
	        return "Karmi: EI KARMIA";
	    }
	    String syvyys_mm = Formatointi.format1(this.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getDoubleValue()) + "mm";
	    String pystypuu = Formatointi.format1(this.getDokumentin_kentat().get("karmin_pituus_pysty").getDoubleValue());
	    String ovimalli = this.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue();

	    String tuloste = "";
	    if(
	            OVILUOKKA.SISAOVI.equals(this.getOviluokka())
	            || OVILUOKKA.ULKO_OVI.equals(this.getOviluokka())
	            || OVILUOKKA.PANEELIOVI.equals(this.getOviluokka())
	            || OVILUOKKA.PARVEKEOVI.equals(this.getOviluokka())
	    ){
	        tuloste = "Karmi " + syvyys_mm + ", Pystypuun korkeus: " + pystypuu;
	    }
	    // EK-Sivuikkuna, EK-Yläikkuna ja muut EK-mallit
	    if(ovimalli.contains("EK-")){
	        tuloste = "Karmi EK-ikkuna " + syvyys_mm;
	    }
	    if(ovimalli.trim().equals("VS-Ikkuna") || ovimalli.contains("VS-Ikkuna tasolasi")){
	        tuloste = "Karmi VS-ikkuna " + syvyys_mm;
	    }
	    if(!"".equals(tuloste)){
	        if(Ovi2.sisaanavattava_karmi(this)){
	            return "SA " + tuloste;
	        }
	        return tuloste;
	    }
	    return "EI MÄÄRITETTY";
	}

/*	public String hae_karmitieto_kokoonpanolappu(){

		String karmisyvyys = this.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getStringValue();
		String tuloste = "";
		if("Ei karmia".equals(karmisyvyys)){
			return "Karmi: EI KARMIA";
		}
		if(OVILUOKKA.SISAOVI.equals(this.getOviluokka())){
			tuloste = "Karmi " + Formatointi.format1(this.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getDoubleValue()) + "mm, Pystypuun korkeus: " + Formatointi.format1(this.getDokumentin_kentat().get("karmin_pituus_pysty").getDoubleValue());
		}
		if(OVILUOKKA.ULKO_OVI.equals(this.getOviluokka())){
			tuloste = "Karmi " + Formatointi.format1(this.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getDoubleValue()) + "mm, Pystypuun korkeus: " + Formatointi.format1(this.getDokumentin_kentat().get("karmin_pituus_pysty").getDoubleValue());
		}
		if(OVILUOKKA.PANEELIOVI.equals(this.getOviluokka())){
			tuloste = "Karmi " + Formatointi.format1(this.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getDoubleValue()) + "mm, Pystypuun korkeus: " + Formatointi.format1(this.getDokumentin_kentat().get("karmin_pituus_pysty").getDoubleValue());
		}
		if(OVILUOKKA.PARVEKEOVI.equals(this.getOviluokka())){
			tuloste = "Karmi " + Formatointi.format1(this.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getDoubleValue()) + "mm, Pystypuun korkeus: " + Formatointi.format1(this.getDokumentin_kentat().get("karmin_pituus_pysty").getDoubleValue());
		}
		if(this.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue().contains("EK-Sivuikkuna")){
			tuloste = "Karmi EK-ikkuna";
		}
		if(this.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue().contains("EK-Yläikkuna")){
			tuloste = "Karmi EK-ikkuna";
		}
		if(this.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue().contains("EK")){
			tuloste = "Karmi EK-ikkuna";
		}
		if(this.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue().trim().equals("VS-Ikkuna")){
			tuloste = "Karmi VS-ikkuna";
		}
		if(this.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue().contains("VS-Ikkuna tasolasi")){
			tuloste = "Karmi VS-ikkuna";
		}
		if(!"".equals(tuloste)){
			if(Ovi2.sisaanavattava_karmi(this)){
				return "SA " + tuloste;
			}
			return tuloste;
		}
		return "EI MÄÄRITETTY";
	}*/

	public String hae_kynnystieto_kokoonpanolappu(){
		return hae_kynnystieto_kokoonpanolappu(true);
	}

	public String hae_kynnystieto_kokoonpanolappu(boolean etuliite_mukaan){
		if(RAKENNE.SAVUNPOISTOLUUKKU.equals(this.getRakenne())){
			return "";
		}
		String etuliite = "";
		if(etuliite_mukaan){
			etuliite = "Kynnys: ";
		}
		String kynnys = this.getDokumenttiin_kuulumattomat_kentat().get("kynnys").getStringValue();
		if("Ei kynnystä".equals(kynnys)){
			return etuliite + "EI KYNNYSTÄ";
		}
		if(!"".equals(kynnys)){
			if(Ovi2.sisaanavattava_karmi(this)){
				return etuliite + "SA " + kynnys;
			}
			return etuliite + kynnys;
		}
		return etuliite + "EI MÄÄRITETTY";
	}

	public String tulosta_mitat(){
		String mitat = Formatointi.format1(this.getDokumentin_kentat().get("ovileveys").getDoubleValue()) + "x" + Formatointi.format1(this.getDokumentin_kentat().get("ovikorkeus").getDoubleValue());
		String karmisyvyys = Formatointi.format1(this.getDokumentin_kentat().get("karmin_leveys").getDoubleValue());
		return mitat + ",   " + karmisyvyys;
	}
	
	public String tulosta_toimitusaika_ja_tarjouspvm(){
		String toimitusaika = this.getDokumentin_kentat().get("toimitusviikko").getStringValue()+  "/" + this.getDokumentin_kentat().get("toimitusvuosi").getStringValue();
		String tarjouspvm= "";
		return toimitusaika + tarjouspvm;
	}
	
	public String hae_tuotantoviikko2(){
		String tuotantoviikko = "ei merkattu";
		//ylï¿½tunnisteeseen tuotantoviikko
		try{
			int tviikko = Integer.parseInt(this.getDokumentin_kentat().get("toimitusviikko").getStringValue());
			int tvuosi = Integer.parseInt(this.getDokumentin_kentat().get("toimitusvuosi").getStringValue());
			Calendar tuotantoviikko_c = Calendar.getInstance();
			tuotantoviikko_c.set(Calendar.YEAR, tvuosi);
			tuotantoviikko_c.set(Calendar.WEEK_OF_YEAR, tviikko);
			tuotantoviikko_c.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
			tuotantoviikko_c.add(Calendar.WEEK_OF_YEAR, -2);
			tuotantoviikko = Integer.toString(tuotantoviikko_c.get(Calendar.WEEK_OF_YEAR));
		}
		catch(Exception e){
		}
		return tuotantoviikko;
	}
	
	public String hae_tuotantoviikko_ja_vuosi(){
		String tuotantoviikko = "ei merkattu";
		//ylï¿½tunnisteeseen tuotantoviikko
		try{
			int tviikko = Integer.parseInt(this.getDokumentin_kentat().get("toimitusviikko").getStringValue());
			int tvuosi = Integer.parseInt(this.getDokumentin_kentat().get("toimitusvuosi").getStringValue());
			tuotantoviikko = tviikko + "-" + tvuosi;
		}
		catch(Exception e){
		}
		return tuotantoviikko;
	}
	
	public String hae_tuotantoviikko(){
		String tuotantoviikko = "ei merkattu";
		//ylï¿½tunnisteeseen tuotantoviikko
		try{
			int tviikko = Integer.parseInt(this.getDokumentin_kentat().get("toimitusviikko").getStringValue());
			int tvuosi = Integer.parseInt(this.getDokumentin_kentat().get("toimitusvuosi").getStringValue());
			Calendar tuotantoviikko_c = Calendar.getInstance();
			tuotantoviikko_c.set(Calendar.YEAR, tvuosi);
			tuotantoviikko_c.set(Calendar.WEEK_OF_YEAR, tviikko);
			tuotantoviikko_c.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
			tuotantoviikko_c.add(Calendar.WEEK_OF_YEAR, -1);
			tuotantoviikko = Integer.toString(tuotantoviikko_c.get(Calendar.WEEK_OF_YEAR));
		}
		catch(Exception e){
		}
		return tuotantoviikko;
	}
	
	public Calendar hae_tuotantoviikon_maanantai(){
		Calendar tuotantoviikko_c = null;
		try{
			int tviikko = Integer.parseInt(this.getDokumentin_kentat().get("toimitusviikko").getStringValue());
			int tvuosi = Integer.parseInt(this.getDokumentin_kentat().get("toimitusvuosi").getStringValue());
			tuotantoviikko_c = Calendar.getInstance();
			tuotantoviikko_c.set(Calendar.YEAR, tvuosi);
			tuotantoviikko_c.set(Calendar.WEEK_OF_YEAR, tviikko);
			tuotantoviikko_c.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
			tuotantoviikko_c.add(Calendar.WEEK_OF_YEAR, -1);
		}
		catch(Exception e){
		}
		return tuotantoviikko_c;
	}
	
	public static boolean sisaanavattava_karmi(Ovi2 ovi){
		String karmisyvyys = ovi.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").getStringValue();
		if(karmisyvyys.toLowerCase().contains("sisäänavattava")){
			return true;
		}
		if(karmisyvyys.toLowerCase().contains("inward opening")){
			return true;
		}
		return false;
	}
	public String sormijatkamatonta_puutavaraa() {

		for(Tietokantaolio lisavaruste: this.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE)){
			String valinta = lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("valinta").getStringValue();
			if(valinta.toLowerCase().contains("sormijatkamaton")){
				return valinta;
			}
		}
		return null;
	}
	
	public String sormijatkamatonta_puutavaraa_karmissa() {

		for(Tietokantaolio lisavaruste: this.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE)){
			String valinta = lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("valinta").getStringValue();
			if(valinta.toLowerCase().contains("sormijatkamaton puutavara karmissa")){
				return valinta;
			}
		}
		return null;
	}
	public String sormijatkamatonta_puutavaraa_ovilehdessa() {

		for(Tietokantaolio lisavaruste: this.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE)){
			String valinta = lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("valinta").getStringValue();
			if(valinta.toLowerCase().contains("sormijatkamaton puutavara ovilehdessä")){
				return valinta;
			}
		}
		return null;
	}

	public boolean piirra_lasit_myos() {
		// TODO Auto-generated method stub
		if("umpiovi".equals(this.getDokumenttiin_kuulumattomat_kentat().get("lasitus").getStringValue().toLowerCase())){
			return false;
		}
		return true;
	}
	
}
