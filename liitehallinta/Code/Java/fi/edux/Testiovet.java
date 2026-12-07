package fi.edux;

import java.io.Serializable;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Vector;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.TietokantaluokatPronet;
import fi.customer.notesorm.TietokantaluokatVarastohallinta;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;
import fi.sentatel.notesorm.TietokantaKasittely.TIETOKANTALUOKKA_ASETUS;
import fi.sentatel.notesorm.Tietokantaolio.DOKUMENTIN_KENTTATYYPPI;

import testipackage.Ovi2;
import testipackage.Oviluonti;

public class Testiovet implements Serializable {
	private static final long serialVersionUID = 1L;

	public static class Testiovidata {

		String lasiaukkokorkeus;
		String kynnys;
		String levike = "10";
		String lukkorunko;
		String pariovitieto;
		String ovileveys;
		String ovikorkeus;
		double karmisyvyys;
		double kpl;
		String katisyys;
		String oviluokka;
		String ovirakenne;
		String id;
		Ovi2 ovi;
		
		
		public String getKynnys() {
			return kynnys;
		}

		public void setKynnys(String kynnys) {
			this.kynnys = kynnys;
		}

		public double getKarmisyvyys() {
			return karmisyvyys;
		}

		public void setKarmisyvyys(double karmisyvyys) {
			this.karmisyvyys = karmisyvyys;
		}

		public String getLasiaukkokorkeus() {
			return lasiaukkokorkeus;
		}

		public void setLasiaukkokorkeus(String lasiaukkokorkeus) {
			this.lasiaukkokorkeus = lasiaukkokorkeus;
		}

		public String getLukkorunko() {
			return lukkorunko;
		}

		public void setLukkorunko(String lukkorunko) {
			this.lukkorunko = lukkorunko;
		}

		public String getLevike() {
			return levike;
		}

		public void setLevike(String levike) {
			this.levike = levike;
		}

		public String getPariovitieto() {
			return pariovitieto;
		}

		public void setPariovitieto(String pariovitieto) {
			this.pariovitieto = pariovitieto;
		}

		private List<String> varastokoodit;

		public List<String> getVarastokoodit() {
			if (varastokoodit == null) {
				varastokoodit = new Vector<String>();
			}
			return varastokoodit;
		}

		public void setVarastokoodit(List<String> varastokoodit) {
			this.varastokoodit = varastokoodit;
		}

		public Ovi2 getOvi() {
			return ovi;
		}

		public void setOvi(Ovi2 ovi) {
			this.ovi = ovi;
		}

		public String getOvileveys() {
			return ovileveys;
		}

		public void setOvileveys(String ovileveys) {
			this.ovileveys = ovileveys;
		}

		public String getOvikorkeus() {
			return ovikorkeus;
		}

		public void setOvikorkeus(String ovikorkeus) {
			this.ovikorkeus = ovikorkeus;
		}

		public double getKpl() {
			return kpl;
		}

		public void setKpl(double kpl) {
			this.kpl = kpl;
		}

		public String getKatisyys() {
			return katisyys;
		}

		public void setKatisyys(String katisyys) {
			this.katisyys = katisyys;
		}

		public String getOviluokka() {
			return oviluokka;
		}

		public void setOviluokka(String oviluokka) {
			this.oviluokka = oviluokka;
		}

		public String getOvirakenne() {
			return ovirakenne;
		}

		public void setOvirakenne(String ovirakenne) {
			this.ovirakenne = ovirakenne;
		}

		public String getId() {
			return id;
		}

		public void setId(String id) {
			this.id = id;
		}

	}
	

	public static List<Testiovidata> luo_testiovet_varastohallinnan_testausta_varten() {
		HashMap<String, Double> vahennettavat_koodit = new HashMap<String, Double>();
		List<Tietokantaolio> ovet = new Vector<Tietokantaolio>();
		List<Testiovidata> result = new Vector<Testiovidata>();
		try {
			HashMap<String, Tietokantaolio> yksikkomap = new HashMap<String, Tietokantaolio>();
			List<Tietokantaolio> yksikot = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanalla("Varastoartikkelin yksikkö", TIETOKANTALUOKKA_ASETUS.ASETUS, TietokantaluokatVarastohallinta.VIEW_ASETUKSET_BY_AVAIN, TietokantaluokatVarastohallinta.VARASTOHALLINTA);
			for(Tietokantaolio asetus: yksikot){
				String asetusid = asetus.getFormID();
				yksikkomap.put(asetusid, asetus);
			}
			
			HashMap<String, Tietokantaolio> maalien_varastokoodit = new HashMap<String, Tietokantaolio>();
			List<Tietokantaolio> maalien_koodit = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.MAALIEN_KOODIT, TietokantaluokatVarastohallinta.VIEW_MAALIEN_KOODIT, TietokantaluokatVarastohallinta.VARASTOHALLINTA);
			for(Tietokantaolio maalien_koodi: maalien_koodit){
				String varikoodi = maalien_koodi.getDokumentin_kentat().get("varikoodi").getStringValue();
				maalien_varastokoodit.put(varikoodi, maalien_koodi);
			}
			
			List<Tietokantaolio> varastoartikkelit = TietokantaKasittely
					.hae_kaikki_oliot_nakymasta(
							TIETOKANTALUOKKA.VARASTOARTIKKELI,
							TietokantaluokatVarastohallinta.VIEW_VARASTOARTIKKELIT_BY_TUOTERYHMA,
							TietokantaluokatVarastohallinta.VARASTOHALLINTA);
			HashMap<String, Tietokantaolio> varastoartikkelimap = new HashMap<String, Tietokantaolio>();
			List<Tietokantaolio> ovien_varusteet = new Vector<Tietokantaolio>();
			HashMap<String, List<Tietokantaolio>> ovien_varusteetByOviid = TietokantaKasittelyHelper
					.muodosta_listasta_map_valitulla_kenttanimella(
							ovien_varusteet, "oviid");
			HashMap<String, Valinta> valinnat = TietokantaKasittelyCustom
					.hae_otsikot_laaja();

			for (Tietokantaolio varastoartikkeli : varastoartikkelit) {
				String tuotekoodi = varastoartikkeli.getDokumentin_kentat()
						.get("tuotekoodi").getStringValue();
				varastoartikkelimap.put(tuotekoodi, varastoartikkeli);
			}

			LinkedHashMap<String, List<String>> ovirakenteetbyoviluokka = new LinkedHashMap<String, List<String>>();

			List<String> ulkoovirakenteet = new Vector<String>();
			// basic structur
			ulkoovirakenteet.add("BE3EE67765B64443C2258282003B80DF");
			// harmonie78
			ulkoovirakenteet.add("C94E4BF92A856284C22585430033993A");
			// harmonie63
			ulkoovirakenteet.add("8A51E6F4D440AC8BC225862500415B11");
			// eturakenne
			ulkoovirakenteet.add("820A178F38BE1553C2257EC90033F1E0");
			// EI15
			ulkoovirakenteet.add("A792F9A6A312107DC2258948002A7B7F");
			// vakiorakenne
			ulkoovirakenteet.add("7F5D2A434467F3E8C2257EC90033FB97");
			// matalaenergiarakenne2
			ulkoovirakenteet.add("6E30FBD9790D7915C225869A0046625A");
			// db-rakenne
			ulkoovirakenteet.add("1F26C7C5D53FDB83C2257FF000224EC3");
			// palo ei30
			ulkoovirakenteet.add("943932F9B2782B59C2257ED8002F4167");
			// passiivirakenne
			ulkoovirakenteet.add("509223B96776F7DFC2257ED8002F31A0");
			// etupalorakenne
			ulkoovirakenteet.add("AA39B060B0D1886EC22585E600446FA1");
			// matalaenergiarakenne (DEN)
			ulkoovirakenteet.add("E0354F77072174FBC225899E002344C4");
			// vakiorakenne (DEN)
			ulkoovirakenteet.add("3ECCA3734BF2E646C225899E00232B03");
			// passiivi+ rakenne, ei tuotannossa!!!
			// ulkoovirakenteet.add("6C9307FBD908FE5FC2257ED8002F371A");

			
			List<String> sisaovirakenteet = new Vector<String>();
			// kerrostaso-ovi
			sisaovirakenteet.add("1C15CD184677E39FC22580050026332B");
			// välioven rakenne
			sisaovirakenteet.add("46A77DBDDEE23A2AC2258065002FBD67");
			// db-välioven rakenne
			sisaovirakenteet.add("090BA7C91DDB7296C22586E2003BC7C3");
			// liukuovirakenne
			sisaovirakenteet.add("23077E17A9241153C22588B0002C31E4");
			// clt-kerrospuuovi
			sisaovirakenteet.add("521ED3743BFDB4BAC225875E003FF212");

			
			List<String> poaovirakenteet = new Vector<String>();
			// ua-poa
			poaovirakenteet.add("026D1B4688714B62C2257FF10033341F");
			// kytketty
			poaovirakenteet.add("35EF0B75B6C5CF10C2258352003E3F0F");
			// savunpoistoikkuna
			poaovirakenteet.add("0EEA1A0ABC627C61C22585F80036C268");
			// kaksilehtinen
			poaovirakenteet.add("4454B7ADC8BAC0F7C2258920003507E9");
			// sa-poa
			poaovirakenteet.add("56353B728FA70D49C2257FF100330527");

			
			List<String> paneeliovet = new Vector<String>();
			// Mökkiovirakenne
			paneeliovet.add("2195375D6DE4FFADC225809700222797");
			// Massiivipuurakenne
			paneeliovet.add("7631005B84ECA008C225809700221FAD");
			
//			ovirakenteetbyoviluokka.put("Ulko-ovi", ulkoovirakenteet);
//			ovirakenteetbyoviluokka.put("Paneeliovi", paneeliovet);
//			ovirakenteetbyoviluokka.put("Parvekeovi", poaovirakenteet);
			ovirakenteetbyoviluokka.put("Sisäovi", sisaovirakenteet);
			  
			int counter = 1;
			for (String oviluokka : ovirakenteetbyoviluokka.keySet()) {
				for (String ovirakenne : ovirakenteetbyoviluokka.get(oviluokka)) {
					for (String katisyys : Arrays.asList("oikea", "vasen")) {
						for(String lasiaukko: Arrays.asList("täysilasinen","-")){
							for (int ovikorkeus = 1890; ovikorkeus < 2300; ovikorkeus += 400) {
								for (int ovileveys: Arrays.asList(890,1390,1960)) {
									for(String lukkorunko: Arrays.asList("pitkäsulkija","lukkorunko")){
//										for(double karmisyvyys: Arrays.asList(92,105,115,130,131,170,210)){
										for(double karmisyvyys: Arrays.asList(105,115,130,131,135)){
//										for(double karmisyvyys: Arrays.asList(105,115)){

											for (String kynnys : Arrays.asList(
													"-",
													"184DD328A552B988C22584AC003CD6D5",
													"AF189284B3919C03C225832B00309470"
												)) {

												String pariovitieto = "";
												if(ovileveys < 1200){
													pariovitieto = "-";
												}
												else if(ovileveys < 1600){
													pariovitieto = "levikkeellinen pariovi";
												}
												else{
													pariovitieto = "tasajakoinen pariovi";
												}
												Testiovidata testiovidata = new Testiovidata();
												testiovidata.setKpl(1);
												testiovidata.setKynnys(kynnys);
												testiovidata.setKarmisyvyys(karmisyvyys);
												testiovidata.setLasiaukkokorkeus(lasiaukko);
												testiovidata.setLukkorunko(lukkorunko);
												testiovidata.setPariovitieto(pariovitieto);
												testiovidata.setKatisyys(katisyys);
												testiovidata.setId(Integer.toString(counter));
												testiovidata.setOvikorkeus(Integer
														.toString(ovikorkeus));
												testiovidata.setOvirakenne(ovirakenne);
												testiovidata.setOvileveys(Integer
														.toString(ovileveys));
												testiovidata.setOviluokka(oviluokka);
												testiovidata = Testiovet.hae_varastodata(
														yksikkomap,
														maalien_varastokoodit,
														null,
														testiovidata, varastoartikkelimap,
														ovien_varusteetByOviid, valinnat);
												 System.out.println(testiovidata.getId() +
												 ": varastokoodeja: " +
												 testiovidata.getVarastokoodit().size());
												result.add(testiovidata);
												++counter;
											}
											break;
										}
										break;
									}
									break;
								}
								break;
							}
							break;
						}
						break;
					}
					break;
				}
				break;
			}

			// Ovi2 ovi = new Ovi2();
			// String oviluokka = "Ulko-ovi";
			//
			// ovi.getDokumentin_kentat().get("oviid").setStringValue("1");
			// ovi.getDokumentin_kentat().get("kpl").setDoubleValue(1);
			// ovi.getDokumentin_kentat().get("oviluokka").setStringValue(oviluokka);
			// ovi.getDokumentin_kentat().get("ovileveys").setStringValue("990");
			// ovi.getDokumentin_kentat().get("ovikorkeus").setStringValue("2090");
			// String vakiorakenne = "7F5D2A434467F3E8C2257EC90033FB97";
			// ovi.getDokumentin_kentat().get("ovirakenne").setStringValue(vakiorakenne);
			// String alexander_ovimalli = "E0DBF96C8ADAD55FC2257F540045E1E4";
			// ovi.getDokumentin_kentat().get("oviluokka").setStringValue(alexander_ovimalli);
			// String katisyys_oikea = "oikea";
			// ovi.getDokumentin_kentat().get("ovikatisyys").setStringValue(katisyys_oikea);

		} catch (Exception e) {
			e.printStackTrace();
		}

		return result;
	}

	private static Testiovidata hae_varastodata(
			HashMap<String, Tietokantaolio> yksikkomap,
			HashMap<String, Tietokantaolio> maalien_varastokoodit,
			String tyopisteid,
			Testiovidata testiovidata,
			HashMap<String, Tietokantaolio> varastoartikkelimap,
			HashMap<String, List<Tietokantaolio>> ovien_varusteetByOviid,
			HashMap<String, Valinta> valinnat) {

		List<String> result = new Vector<String>();

		Ovi2 ovi = new Ovi2();
		for(String tilauksen_kenttanimi: Arrays.asList("tilausnumero")){
			Dokumentin_kentta tilauksen_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
			ovi.getDokumentin_kentat().put(tilauksen_kenttanimi, tilauksen_kentta);
		}
		ovi.getDokumentin_kentat().get("levike").setStringValue(
				testiovidata.getLevike());
		ovi.getDokumentin_kentat().get("pariovi").setStringValue(
				testiovidata.getPariovitieto());
		ovi.getDokumentin_kentat().get("ovikatisyys").setStringValue(
				testiovidata.getKatisyys());
		ovi.getDokumentin_kentat().get("oviid").setStringValue(
				testiovidata.getId());
		ovi.getDokumentin_kentat().get("kpl").setDoubleValue(
				testiovidata.getKpl());
		ovi.getDokumentin_kentat().get("oviluokka").setStringValue(
				testiovidata.getOviluokka());
		ovi.getDokumentin_kentat().get("ovileveys").setStringValue(
				testiovidata.getOvileveys());
		ovi.getDokumentin_kentat().get("ovikorkeus").setStringValue(
				testiovidata.getOvikorkeus());
		ovi.getDokumentin_kentat().get("ovirakenne").setStringValue(
				testiovidata.getOvirakenne());
		ovi.getDokumentin_kentat().get("kynnys").setStringValue(testiovidata.getKynnys());
		testiovidata.setOvi(ovi);

		Apufunktiot.oven_kentat_selkokielisiksi(varastoartikkelimap, ovi,
				valinnat, ovien_varusteetByOviid);
		
		ovi.getDokumenttiin_kuulumattomat_kentat().get("vari").setStringValue("valkoinen");
		ovi.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys").setDoubleValue(
				testiovidata.getKarmisyvyys());
		ovi.getDokumenttiin_kuulumattomat_kentat().get("lasiaukko").setStringValue(testiovidata.getLasiaukkokorkeus());
		ovi.getDokumenttiin_kuulumattomat_kentat().get("lukkorunko").setStringValue(
				testiovidata.getLukkorunko());

		Oviluonti.tayta_ovitiedot(ovi);

		
		// Täytetään varastotiedot
		Apufunktiot
				.tayta_oven_varastotiedot(ovi, yksikkomap, varastoartikkelimap, valinnat,null, maalien_varastokoodit);

		HashMap<String, Double> maaratbyoviid = new HashMap<String, Double>();
		maaratbyoviid.put(testiovidata.getId(), 1.0);

		List<Ovi2> ovet = new Vector<Ovi2>();
		ovet.add(ovi);
		HashMap<String, HashMap<String,Double>> vk = TietokantaKasittelyCustom.vahennettavat_koodit(varastoartikkelimap, ovet, null);

		for(String key: vk.keySet()){
			HashMap<String, Double> vahennettavat_koodit = vk.get(key);
			for (String koodi : vahennettavat_koodit.keySet()) {
				Tietokantaolio varastoartikkeli = varastoartikkelimap.get(koodi);
				if (varastoartikkeli != null) {
					String tuotenimi = varastoartikkeli.getDokumentin_kentat().get(
							"tuotenimi").getStringValue();
					result.add(vahennettavat_koodit.get(koodi) + ": " + tuotenimi
							+ " ( " + koodi + ")");
				}
			}
		}
		testiovidata.setVarastokoodit(result);
		return testiovidata;
	}

	
}
