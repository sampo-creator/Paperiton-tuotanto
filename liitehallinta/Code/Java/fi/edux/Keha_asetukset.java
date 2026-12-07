package fi.edux;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import testipackage.Ovi2;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus.DB_Ovimallikohtaiset_kehatiedot;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.Kayttoliittymamalli;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;

public class Keha_asetukset extends Kayttoliittymamalli implements Serializable {
	private static final long serialVersionUID = 1L;

	/////////////////////////////
	//MUUTTUJIEN M‰‰RITTELY ALKAA
	/////////////////////////////
	
	private List<Tietokantaolio> naytettavat_asetukset;
	private Tietokantaolio uusi_kehavaihtoehto;
	
	public void setNaytettavat_asetukset(List<Tietokantaolio> naytettavat_asetukset) {
		this.naytettavat_asetukset = naytettavat_asetukset;
	}


	public List<Tietokantaolio> getNaytettavat_asetukset() {
		return naytettavat_asetukset;
	}
	

	public Tietokantaolio getUusi_kehavaihtoehto() {
		if(uusi_kehavaihtoehto == null){
			uusi_kehavaihtoehto = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.KEHAVAIHTOEHTO);
		}
		return uusi_kehavaihtoehto;
	}

	public void setUusi_kehavaihtoehto(Tietokantaolio uusi_kehavaihtoehto) {
		this.uusi_kehavaihtoehto = uusi_kehavaihtoehto;
	}

	private Tietokantaolio uusi_kehatiedot_asetus;

	public Tietokantaolio getUusi_kehatiedot_asetus() {
		if(uusi_kehatiedot_asetus == null){
			uusi_kehatiedot_asetus = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.KEHATIEDOT);
		}
		return uusi_kehatiedot_asetus;
	}

	public void setUusi_kehatiedot_asetus(Tietokantaolio uusi_kehatiedot_asetus) {
		this.uusi_kehatiedot_asetus = uusi_kehatiedot_asetus;
	}

	public List<Tietokantaolio> getNaytettavat_kehavaihtoehdot() {
		if(naytettavat_asetukset == null){
			naytettavat_asetukset = hae_kaikki_kehavaihtoehdot();
		}
		return naytettavat_asetukset;
	}
	
	public List<Tietokantaolio> getNaytettavat_yleiset_kehatietovalinta_asetukset() {
		if(naytettavat_asetukset == null){
			naytettavat_asetukset = hae_kaikki_yleiset_kehavalinta_asetukset();
		}
		return naytettavat_asetukset;
	}
	
	public List<Tietokantaolio> getNaytettavat_ovimallin_kehavalinta_asetukset_valoaukon_valinta() {
		List<Tietokantaolio> kaikki_kehatiedot = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_KEHATIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_OVIMALLIKOHTAISET_KEHATIEDOT, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		return kaikki_kehatiedot;
	}
	
	public List<Tietokantaolio> getNaytettavat_ovimallin_kehavalinta_asetukset(String valittu_rakenne, String onko_turvalasi, String avautumissuunta) {
		if(naytettavat_asetukset == null){
			if(valittu_rakenne != null){
				naytettavat_asetukset = this.hae_kaikki_ovimallikohtaiset_kehavalinta_asetukset(valittu_rakenne, onko_turvalasi, avautumissuunta);
			}
		}
		return naytettavat_asetukset;
	}
	
	///////////////////////////////
	//MUUTTUJIEN M‰‰RITTELY P‰‰TTYY
	///////////////////////////////

	//////////////////////////////
	//FUNKTIOIDEN M‰‰RITTELY ALKAA
	//////////////////////////////
	
	public void tallenna_yleiset_kehatietovalinta_asetukset(){
		for(Tietokantaolio asetus: this.getNaytettavat_yleiset_kehatietovalinta_asetukset()){
			asetus.tallenna_kaikki_tiedot();
		}
	}
	
	public void tallenna_kehavaihtoehdot(){
		for(Tietokantaolio asetus: this.getNaytettavat_kehavaihtoehdot()){
			asetus.tallenna_kaikki_tiedot();
		}
	}

	public void tallenna_uusi_kehatiedot_asetus(){
		this.getUusi_kehatiedot_asetus().tallenna_kaikki_tiedot();
		this.setUusi_kehatiedot_asetus(null);
	}

	public void tallenna_uusi_kehavaihtoehto(){
		this.getUusi_kehavaihtoehto().tallenna_kaikki_tiedot();
		this.setUusi_kehavaihtoehto(null);
	}

//	public void tallenna_valoaukkokohtainen_asetus(Tietokantaolio asetus, String valittu_rakenne, String turvalasi, String avautumissuunta){
//		HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(this.getMapit_tietokantaolio().get("kaikki_lasikootMap").values(), "ovimalli");
//		String valoaukon_formid = asetus.getDokumentin_kentat().get("ovimalli").getStringValue();
//		Tietokantaolio valoaukko = this.getMapit_tietokantaolio().get("kaikki_lasikootMap").get(valoaukon_formid);
//		if(valoaukko != null){
//			String ovimalliid = valoaukko.getDokumentin_kentat().get("ovimalli").getStringValue();
//			List<Tietokantaolio> ovimallin_valoaukot = lasikootByOvimalliId.get(ovimalliid);
//			if(ovimallin_valoaukot == null){
//				ovimallin_valoaukot = new Vector<Tietokantaolio>();
//			}
//			for(Tietokantaolio ovimallin_valoaukko: ovimallin_valoaukot){
//				this.tallenna_valoaukkokohtainen_asetus2(asetus, valittu_rakenne, turvalasi, avautumissuunta);
//			}
//		}
//	}
	
	public void tallenna_valoaukkokohtainen_asetus(Tietokantaolio asetus, String valittu_rakenne, String turvalasi, String avautumissuunta){

		String hakusana = Keha_asetukset.muodosta_hakusana(turvalasi, avautumissuunta);
			
		for(String avain: Arrays.asList("sisa", "ulko")){
			String keha = asetus.getDokumenttiin_kuulumattomat_kentat().get(avain + "keha").getStringValue();
			boolean tallennetaan = true;
			if("Ei valittu".equals(keha) || keha == null){
				tallennetaan = false;
			}	
				
			Dokumentin_kentta kehat_rakenteittain = asetus.getDokumentin_kentat().get(avain + hakusana);
			List<String> paivitetyt_keha_asetukset = new Vector<String>();
			
			//lis‰t‰‰n ensin kaikki muut paitsi mahdollisesti muokattu rivi
			for(String keha_rakenteen_perusteella: kehat_rakenteittain.getListValue()){
				if(!keha_rakenteen_perusteella.contains(valittu_rakenne)){
					paivitetyt_keha_asetukset.add(keha_rakenteen_perusteella);
				}
			}

			if(tallennetaan){
				//lis‰t‰‰n muokattu rivi
				String paivitetty_keha_rakenteen_perusteella = valittu_rakenne + "|" + keha;
				paivitetyt_keha_asetukset.add(paivitetty_keha_rakenteen_perusteella);
			}
			
			
			kehat_rakenteittain.setListValue(paivitetyt_keha_asetukset);
			kehat_rakenteittain.copy_list_to_array();
		}
		
		//tallennetaan asetus
		asetus.tallenna_kaikki_tiedot();
	}
	
	public List<Tietokantaolio> hae_kaikki_ovimallikohtaiset_kehavalinta_asetukset(String valittu_rakenne, String turvalasi, String avautumissuunta){
		
		HashMap<String, List<String>> ovimallitByOvirakenneId = TietokantaKasittelyCustom.hae_kaikki_ovirakenteiden_ovimallit(this.getValintalistat().get("kaikki_ovimallit"));
		List<String> rakenteen_ovimallivalinta = ovimallitByOvirakenneId.get(valittu_rakenne);
		if(rakenteen_ovimallivalinta == null){
			rakenteen_ovimallivalinta = new Vector<String>();
		}
		List<String> rakenteen_ovimallit = new Vector<String>();
		for(String ovimallivalinta: rakenteen_ovimallivalinta){
			String ovimalli = ovimallivalinta.substring(ovimallivalinta.indexOf("|") + 1, ovimallivalinta.length());
			rakenteen_ovimallit.add(ovimalli);
		}
		if(turvalasi == null){
			turvalasi = "Ei";
		}
		if(avautumissuunta == null){
			avautumissuunta = "";
		}
		
		List<Tietokantaolio> naytettavat_asetukset = new Vector<Tietokantaolio>();
		HashMap<String, String> valinnat = TietokantaKasittelyCustom.hae_otsikot();
		List<Tietokantaolio> asetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_KEHATIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_OVIMALLIKOHTAISET_KEHATIEDOT, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		HashMap<String, List<Tietokantaolio>> kehatiedotByOvimalliid = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(asetukset, "ovimalli");
		List<Tietokantaolio> lasikoot = Asetushallinta.hae_kaikki_ovimallikohtaiset_lasikoot();
		
		for(Tietokantaolio lasikoko: lasikoot){
			
			//haetaan ovimallin nimi
			String ovimalliid = lasikoko.getDokumentin_kentat().get("ovimalli").getStringValue();
			Dokumentin_kentta ovimallikentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
			String ovimalli = valinnat.get(ovimalliid);

			double kpl = lasikoko.getDokumentin_kentat().get("kpl").getDoubleValue();
			String lisatieto = "";
			if(kpl == 1 && ovimalli.toLowerCase().contains("kaarina")){
				lisatieto = " (puolipyˆre‰)";
			}
			
			ovimallikentta.setStringValue(ovimalli + lisatieto);
			lasikoko.getDokumenttiin_kuulumattomat_kentat().put("ovimalli", ovimallikentta);
			
			
			if(rakenteen_ovimallit.contains(ovimalliid)){


				
				String lasikokoid = lasikoko.getFormID();
				List<Tietokantaolio> kehatiedot = kehatiedotByOvimalliid.get(lasikokoid);
				Tietokantaolio ovimallikohtainen_asetus = null;
				if(kehatiedot == null){
					kehatiedot = new Vector<Tietokantaolio>();
				}
				if(kehatiedot.size() > 0){
					ovimallikohtainen_asetus = kehatiedot.get(0);
				}
				
				//haetaan keh‰t
				String hakusana = Keha_asetukset.muodosta_hakusana(turvalasi, avautumissuunta);
				ovimallikohtainen_asetus = Keha_asetukset.hae_kehatieto_tarkasta_tai_yleisesta_saannosta2(lasikoko, ovimallikohtainen_asetus, "sisa", hakusana, valittu_rakenne, turvalasi, avautumissuunta);
				ovimallikohtainen_asetus = Keha_asetukset.hae_kehatieto_tarkasta_tai_yleisesta_saannosta2(lasikoko, ovimallikohtainen_asetus, "ulko", hakusana, valittu_rakenne, turvalasi, avautumissuunta);

				Dokumentin_kentta ovk = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
				ovk.setStringValue(lasikoko.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue());
				ovimallikohtainen_asetus.getDokumenttiin_kuulumattomat_kentat().put("ovimalli", ovk);
				
				naytettavat_asetukset.add(ovimallikohtainen_asetus);
			}
		}
		Collections.sort(naytettavat_asetukset, Apufunktiot.Comparators.ASETUSLAJITTELU_OVIMALLIN_PERUSTEELLA);
		return naytettavat_asetukset;
	}
	
	public static String muodosta_hakusana(String turvalasi, String avautumissuunta){

		String hakusana = "";
		boolean sisaanpainaukeava = false;
		if("sis‰‰n".equals(avautumissuunta)){
			sisaanpainaukeava = true;
		}
		if("Kyll‰".equals(turvalasi) && !sisaanpainaukeava){
			hakusana = "kehat_rakenteittain_turvalasi";
		}
		if(!"Kyll‰".equals(turvalasi) && !sisaanpainaukeava){
			hakusana = "kehat_rakenteittain";
		}
		if("Kyll‰".equals(turvalasi) && sisaanpainaukeava){
			hakusana = "kehat_rakenteittain_turvalasi_sisaanpainaukeava";
		}
		if(!"Kyll‰".equals(turvalasi) && sisaanpainaukeava){
			hakusana = "kehat_rakenteittain_sisaanpainaukeava";
		}
		return hakusana;
	}
	
//	public void DANGER(){
//		List<Tietokantaolio> asetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_LASIKOOT, TietokantaluokatTuotannon_ohjaus.VIEW_OVIMALLIKOHTAISET_LASIKOOT, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
//		HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(asetukset, "ovimalli");
//		
//		List<Tietokantaolio> kaikki_kehatiedot = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_KEHATIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_OVIMALLIKOHTAISET_KEHATIEDOT, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
//		for(Tietokantaolio okkta: kaikki_kehatiedot){
//			String lasikoon_formid = okkta.getDokumentin_kentat().get("ovimalli").getStringValue();
//			List<Tietokantaolio> lasikoot = lasikootByOvimalliId.get(lasikoon_formid);
//			if(lasikoot != null){
//				if(lasikoot.size() > 0){
//					String ovimalliid = lasikoot.get(0).getDokumentin_kentat().get("ovimalli").getStringValue();
//					okkta.getDokumentin_kentat().get("ovimalli").setStringValue(stringValue)
//				}
//			}
//		}
//	}
	
	public static Tietokantaolio hae_kehatieto_tarkasta_tai_yleisesta_saannosta(String tyyppi, Tietokantaolio ovi, Tietokantaolio lasikoko, Tietokantaolio ovimallikohtainen_asetus, String avain, String hakusana, String rakenne, String turvalasi, String avautuminen, boolean etsi_yleisesta_saannosta){		
		String kaynti_tai_levikeovi = "kayntiovi";
		if(tyyppi.toLowerCase().contains("levikkeen")){
			kaynti_tai_levikeovi  = "levike";
		}
		
		if(ovimallikohtainen_asetus == null){
			ovimallikohtainen_asetus = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_KEHATIEDOT);
			ovimallikohtainen_asetus.getDokumentin_kentat().get("ovimalli").setStringValue(lasikoko.getFormID());
			ovimallikohtainen_asetus.getDokumentin_kentat().get("onko_turvalasi").setStringValue(turvalasi);
		}
		

		Tietokantaolio keha_asetus = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(ovi.getFormID() + kaynti_tai_levikeovi, TIETOKANTALUOKKA.OVIKOHTAISET_KEHATIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_KEHATIEDOT, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		if(keha_asetus != null){
			ovimallikohtainen_asetus = keha_asetus;
		}
		

		Dokumentin_kentta kehakentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
		kehakentta.setStringValue("Ei valittu");
		ovimallikohtainen_asetus.getDokumenttiin_kuulumattomat_kentat().put(avain + "keha", kehakentta);
		
		Tietokantaolio asetus = hae_kehatieto_tarkasta_saannosta(lasikoko, ovimallikohtainen_asetus, avain, hakusana, rakenne, turvalasi, avautuminen);
		if("Ei valittu".equals(asetus.getDokumenttiin_kuulumattomat_kentat().get(avain + "keha").getStringValue()) || etsi_yleisesta_saannosta){
			asetus = hae_kehatieto_yleisesta_saannosta(lasikoko, ovimallikohtainen_asetus, avain, hakusana, rakenne, turvalasi, avautuminen);	
		}
		return asetus;
	}
	
	private static Tietokantaolio hae_kehatieto_tarkasta_tai_yleisesta_saannosta2(Tietokantaolio lasikoko, Tietokantaolio ovimallikohtainen_asetus, String avain, String hakusana, String rakenne, String turvalasi, String avautuminen){		

		if(ovimallikohtainen_asetus == null){
			ovimallikohtainen_asetus = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_KEHATIEDOT);
			ovimallikohtainen_asetus.getDokumentin_kentat().get("ovimalli").setStringValue(lasikoko.getFormID());
			ovimallikohtainen_asetus.getDokumentin_kentat().get("onko_turvalasi").setStringValue(turvalasi);
		}

		
		Dokumentin_kentta kehakentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
		kehakentta.setStringValue("Ei valittu");
		ovimallikohtainen_asetus.getDokumenttiin_kuulumattomat_kentat().put(avain + "keha", kehakentta);
		
		ovimallikohtainen_asetus = hae_kehatieto_tarkasta_saannosta(lasikoko, ovimallikohtainen_asetus, avain, hakusana, rakenne, turvalasi, avautuminen);
		return ovimallikohtainen_asetus;
		
	}
	
	private static Tietokantaolio hae_kehatieto_tarkasta_saannosta(Tietokantaolio lasikoko, Tietokantaolio ovimallikohtainen_asetus, String avain, String hakusana, String rakenne, String turvalasi, String avautuminen){
		if(ovimallikohtainen_asetus != null){
//			poikkeus
			if(ovimallikohtainen_asetus.getDokumentin_kentat().keySet().contains(avain + "keha")){
				String kehavalinta = ovimallikohtainen_asetus.getDokumentin_kentat().get(avain + "keha").getStringValue();
				if(!"".equals(kehavalinta)){
					Dokumentin_kentta kehakentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					kehakentta.setStringValue(kehavalinta);
					ovimallikohtainen_asetus.getDokumenttiin_kuulumattomat_kentat().put(avain + "keha", kehakentta);
					return ovimallikohtainen_asetus;
				}
			}
			//etsit‰‰n ovimallikohtaisista asetuksista
			Dokumentin_kentta kehat_rakenteittain_kentta = ovimallikohtainen_asetus.getDokumentin_kentat().get(avain + hakusana);
			if(kehat_rakenteittain_kentta != null){
				List<String> kehat_rakenteittain = kehat_rakenteittain_kentta.getListValue();
				for(String kehatietoasetus_rakenteen_perusteella: kehat_rakenteittain){
					if(kehatietoasetus_rakenteen_perusteella.contains(rakenne)){
						int aloitusindeksi = kehatietoasetus_rakenteen_perusteella.indexOf("|") + 1;
						int lopetusindeksi = kehatietoasetus_rakenteen_perusteella.length();
						String keha = kehatietoasetus_rakenteen_perusteella.substring(aloitusindeksi, lopetusindeksi);
						Dokumentin_kentta kehakentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
						kehakentta.setStringValue(keha);
						ovimallikohtainen_asetus.getDokumenttiin_kuulumattomat_kentat().put(avain + "keha", kehakentta);
					}
				}
			}
		}
		return ovimallikohtainen_asetus;
	}
	
	public String hae_yleinen_kehasaanto(String rakenne, String turvalasi, String avain){
		

		List<Tietokantaolio> asetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.KEHATIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_KEHATIEDOT, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
//		boolean print = true;
		for(Tietokantaolio asetus: asetukset){
			String avautumissuunta = asetus.getDokumentin_kentat().get("avautumissuunta").getStringValue();
			String ovirakenne = asetus.getDokumentin_kentat().get("ovirakenne").getStringValue();
			String onko_turvalasi = asetus.getDokumentin_kentat().get("onko_turvalasi").getStringValue();
			if(
					ovirakenne.equals(rakenne) &&
					onko_turvalasi.equals(turvalasi)
//					avautumissuunta.equals(avautuminen)
			){
				String kehan_formid = asetus.getDokumentin_kentat().get(avain + "keha").getStringValue();
				Tietokantaolio keha = this.getMapit_tietokantaolio().get("kaikki_kehavaihtoehdottMap").get(kehan_formid);
				if(keha != null){
					return keha.getDokumentin_kentat().get("nimi").getStringValue();
				}
			}
		}
		return "Yleinen s‰‰ntˆ puuttuu";
	}
	
	private static Tietokantaolio hae_kehatieto_yleisesta_saannosta(Tietokantaolio lasikoko, Tietokantaolio ovimallikohtainen_asetus, String avain, String hakusana, String rakenne, String turvalasi, String avautuminen){

		
		//etsit‰‰n yleisist‰ asetuksista
		List<Tietokantaolio> asetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.KEHATIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_KEHATIEDOT, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
//		boolean print = true;
		Tietokantaolio yleinen_asetus = null;
		for(Tietokantaolio asetus: asetukset){
//			String avautumissuunta = asetus.getDokumentin_kentat().get("avautumissuunta").getStringValue();
			String ovirakenne = asetus.getDokumentin_kentat().get("ovirakenne").getStringValue();
			String onko_turvalasi = asetus.getDokumentin_kentat().get("onko_turvalasi").getStringValue();
			if(
					ovirakenne.equals(rakenne) &&
					onko_turvalasi.equals(turvalasi) 
//					&&
//					avautumissuunta.equals(avautuminen)
			){
				yleinen_asetus = asetus;
				break;
			}
		}
		if(yleinen_asetus != null){
			String keha = yleinen_asetus.getDokumentin_kentat().get(avain + "keha").getStringValue();
			Dokumentin_kentta ovimallikohtaiset_kehat_rakenteittain = ovimallikohtainen_asetus.getDokumentin_kentat().get(avain + hakusana);
			if(ovimallikohtaiset_kehat_rakenteittain != null){
				//siirret‰‰n k‰ytt‰j‰n valitsema keh‰ dokumenttiin oikealle paikalle
				List<String> paivitetyt_sisakeha_asetukset = new Vector<String>();
				paivitetyt_sisakeha_asetukset.add(rakenne + "|" + keha);
				ovimallikohtaiset_kehat_rakenteittain.setListValue(paivitetyt_sisakeha_asetukset);
				ovimallikohtaiset_kehat_rakenteittain.copy_list_to_array();
				Dokumentin_kentta kehakentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
				kehakentta.setStringValue(keha);
				ovimallikohtainen_asetus.getDokumenttiin_kuulumattomat_kentat().put(avain + "keha", kehakentta);
//				ovimallikohtainen_asetus.tallenna_kaikki_tiedot();
			}
			
			
		}
		return ovimallikohtainen_asetus;
	}
	
	public List<Tietokantaolio> hae_kaikki_kehavaihtoehdot(){
		List<Tietokantaolio> asetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.KEHAVAIHTOEHTO, TietokantaluokatTuotannon_ohjaus.VIEW_KEHAVAIHTOEHDOT, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		Collections.sort(asetukset, Apufunktiot.Comparators.KEHAVAIHTOEHTOLAJITTELU_NIMEN_PERUSTEELLA);
		return asetukset;
	}

	public List<Tietokantaolio> hae_kaikki_yleiset_kehavalinta_asetukset(){
		List<Tietokantaolio> asetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.KEHATIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_KEHATIEDOT, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		for(Tietokantaolio asetus: asetukset){
			String ovirakenneid = asetus.getDokumentin_kentat().get("ovirakenne").getStringValue();
			for(String ovirakennevalinta: this.getValintalistat().get("ovirakenteet")){
				if(ovirakennevalinta.contains(ovirakenneid)){
					Dokumentin_kentta ovirakennekentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					ovirakennekentta.setStringValue(ovirakennevalinta.substring(0, ovirakennevalinta.indexOf("|")));
					asetus.getDokumenttiin_kuulumattomat_kentat().put("ovirakenne", ovirakennekentta);
				}
			}
		}
		Collections.sort(asetukset, Apufunktiot.Comparators.ASETUSLAJITTELU_OVIRAKENTEEN_PERUSTEELLA);
		return asetukset;
	}
	


	////////////////////////////////
	//FUNKTIOIDEN M‰‰RITTELY PƒƒTTYY
	////////////////////////////////

	public Keha_asetukset() {
		super();
		

		List<String> kaikki_ovimallit = TietokantaKasittelyCustom.hae_kaikki_ovimallit_valintalistaan();
		this.getValintalistat().put("kaikki_ovimallit", kaikki_ovimallit);
		HashMap<String, String> valinnat = TietokantaKasittelyCustom.hae_otsikot();
		HashMap<String, List<String>> ovimallitByOvirakenneId = TietokantaKasittelyCustom.hae_kaikki_ovirakenteiden_ovimallit(kaikki_ovimallit);
		List<Tietokantaolio> kaikki_lasikoot = Asetushallinta.hae_kaikki_ovimallikohtaiset_lasikoot();
		HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(kaikki_lasikoot, "ovimalli");
		HashMap<String, Tietokantaolio> kaikki_lasikootMap = TietokantaKasittelyHelper.muodosta_listasta_map(kaikki_lasikoot);
		this.getMapit_tietokantaolio().put("kaikki_lasikootMap", kaikki_lasikootMap);
		
		List<String> valoaukkovalinta = new Vector<String>();
		for(String ovirakenneid: ovimallitByOvirakenneId.keySet()){
			this.getValintalistat().put(ovirakenneid, ovimallitByOvirakenneId.get(ovirakenneid));
			List<String> lasikoot = new Vector<String>();
			for(String ovimallivalilnta: ovimallitByOvirakenneId.get(ovirakenneid)){
				String ovimalliid = ovimallivalilnta.substring(ovimallivalilnta.indexOf("|")+1, ovimallivalilnta.length());
				List<Tietokantaolio> lasikokodokumentit = lasikootByOvimalliId.get(ovimalliid);
				if(lasikokodokumentit == null){
					lasikokodokumentit = new Vector<Tietokantaolio>();
				}
				for(Tietokantaolio lasikokodokumentti: lasikokodokumentit){
					String lisatieto = "";
					
					//kaarinalle lis‰tieto
					String ovimalli = valinnat.get(ovimalliid);
					if(ovimalli == null){
						ovimalli = "Ovimallia ei lˆytynyt";
					}
					double kpl = lasikokodokumentti.getDokumentin_kentat().get("kpl").getDoubleValue();
					if(kpl == 1 && ovimalli.toLowerCase().contains("kaarina")){
						lisatieto = " (puolipyˆre‰)";
					}
					int lasileveys = (int) lasikokodokumentti.getDokumentin_kentat().get("lasileveys1").getDoubleValue();
					int lasikorkeus = (int) lasikokodokumentti.getDokumentin_kentat().get("lasikorkeus1").getDoubleValue();
					if(lasileveys > 0.1 && lasikorkeus > 0){
						lisatieto = lisatieto + " (" + lasileveys + "x" + lasikorkeus + ")";
					}
					String valinta = ovimalli + lisatieto + "|" + lasikokodokumentti.getFormID();
					lasikoot.add(valinta);
					if(!valoaukkovalinta.contains(valinta)){
						valoaukkovalinta.add(valinta);
					}
				}
			}
			Collections.sort(lasikoot);
			this.getValintalistat().put(ovirakenneid + "LASIKOKO", lasikoot);
		}
		Collections.sort(valoaukkovalinta);
		this.getValintalistat().put("valoaukkovalinta", valoaukkovalinta);
		
		this.getValintalistat().put("ovirakenteet", TietokantaKasittelyCustom.hae_kaikki_ovirakenteet_valintalistaan());
		List<String> kehavaihtoehdot = new Vector<String>();
		List<Tietokantaolio> kaikki_kehavaihtoehdot = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.KEHAVAIHTOEHTO, "Kehavaihtoehdot", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		HashMap<String, Tietokantaolio> kaikki_kehavaihtoehdottMap = TietokantaKasittelyHelper.muodosta_listasta_map(kaikki_kehavaihtoehdot);
		this.getMapit_tietokantaolio().put("kaikki_kehavaihtoehdottMap", kaikki_kehavaihtoehdottMap);
		
		
		for(Tietokantaolio kehavaihtoehto: kaikki_kehavaihtoehdot){
			kehavaihtoehdot.add(kehavaihtoehto.getDokumentin_kentat().get("nimi").getStringValue() + "|" + kehavaihtoehto.getFormID());
		}
		Collections.sort(kehavaihtoehdot);
		this.getValintalistat().put("kehavaihtoehdot", kehavaihtoehdot);
	}


	public void log(String msg){
//		System.out.println(this.getClass().getName() + ": " + msg);
	}
	
}
