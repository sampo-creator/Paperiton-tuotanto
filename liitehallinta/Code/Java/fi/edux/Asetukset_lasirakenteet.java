package fi.edux;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.Kayttoliittymamalli;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;

public class Asetukset_lasirakenteet extends Kayttoliittymamalli implements Serializable {
	private static final long serialVersionUID = 1L;

	/////////////////////////////
	//MUUTTUJIEN M‰‰RITTELY ALKAA
	/////////////////////////////

	private Tietokantaolio uusi_lasirakenne;
	List<Tietokantaolio> naytettavat_asetukset;
	
	public List<Tietokantaolio> getNaytettavat_asetukset() {
		return naytettavat_asetukset;
	}

	public void setNaytettavat_asetukset(List<Tietokantaolio> naytettavat_asetukset) {
		this.naytettavat_asetukset = naytettavat_asetukset;
	}

	public Tietokantaolio getUusi_lasirakenne() {
		if(uusi_lasirakenne == null){
			uusi_lasirakenne = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.LASIRAKENNETIEDOT);
			uusi_lasirakenne.getDokumentin_kentat().get("lasitus").setStringValue("kirkas");
		}
		return uusi_lasirakenne;
	}

	public void setUusi_lasirakenne(
			Tietokantaolio uusi_lasirakenne) {
		this.uusi_lasirakenne = uusi_lasirakenne;
	}


	
	public List<Tietokantaolio> get_PALO_lasirakenteet() {
		if(naytettavat_asetukset == null){
			naytettavat_asetukset = hae_PALO_lasirakenteet();
		}
		return naytettavat_asetukset;
	}
	
	public List<Tietokantaolio> get_TGI_lasirakenteet() {
		if(naytettavat_asetukset == null){
			naytettavat_asetukset = hae_TGI_lasirakenteet();
		}
		return naytettavat_asetukset;
	}
	
	public List<Tietokantaolio> get_YHDISTETTY_lasirakenteet() {
		if(naytettavat_asetukset == null){
			naytettavat_asetukset = hae_YHDISTETTY_lasirakenteet();
		}
		return naytettavat_asetukset;
	}
	
	public List<Tietokantaolio> get_SPACER_lasirakenteet() {
		if(naytettavat_asetukset == null){
			naytettavat_asetukset = hae_SPACER_lasirakenteet();
		}
		return naytettavat_asetukset;
	}
	
	public List<Tietokantaolio> get_ALU_lasirakenteet() {
		if(naytettavat_asetukset == null){
			naytettavat_asetukset = hae_ALU_lasirakenteet();
		}
		return naytettavat_asetukset;
	}
	
	public List<Tietokantaolio> get_PALO_lasirakenteet_valinta() {
		if(naytettavat_asetukset == null){
			naytettavat_asetukset = hae_PALO_lasirakenteet_valinta();
		}
		return naytettavat_asetukset;
	}
	
	public List<Tietokantaolio> get_TGI_lasirakenteet_valinta() {
		if(naytettavat_asetukset == null){
			naytettavat_asetukset = hae_TGI_lasirakenteet_valinta();
		}
		return naytettavat_asetukset;
	}
	
	public List<Tietokantaolio> get_YHDISTETTY_lasirakenteet_valinta(String ovirakenne) {
		if(naytettavat_asetukset == null){
			naytettavat_asetukset = hae_YHDISTETTY_lasirakenteet_valinta(ovirakenne);
		}
		return naytettavat_asetukset;
	}
	
	public List<Tietokantaolio> get_SPACER_lasirakenteet_valinta() {
		if(naytettavat_asetukset == null){
			naytettavat_asetukset = hae_SPACER_lasirakenteet_valinta();
		}
		return naytettavat_asetukset;
	}
	
	public List<Tietokantaolio> get_ALU_lasirakenteet_valinta() {
		if(naytettavat_asetukset == null){
			naytettavat_asetukset = hae_ALU_lasirakenteet_valinta();
		}
		return naytettavat_asetukset;
	}
	
	///////////////////////////////
	//MUUTTUJIEN M‰‰RITTELY P‰‰TTYY
	///////////////////////////////

	//////////////////////////////
	//FUNKTIOIDEN M‰‰RITTELY ALKAA
	//////////////////////////////
	
	public void tallenna_uusi_lasirakenne(){
		this.getUusi_lasirakenne().tallenna_kaikki_tiedot();
		this.setUusi_lasirakenne(null);
	}
	
	public void tayta_valinnan_lisatiedot(List<Tietokantaolio> asetukset){
		HashMap<String, String> valinnat = TietokantaKasittelyCustom.hae_otsikot();
		for(Tietokantaolio asetus:asetukset){
			//rakenne
			String lasirakenneid = asetus.getDokumentin_kentat().get("lasirakenne").getStringValue();
			String lasirakenne = "";
			Tietokantaolio rakenneolio = this.getMapit_tietokantaolio().get("kaikki_lasirakenteet_map").get(lasirakenneid);
			if(rakenneolio != null){
				String lasityyppi = rakenneolio.getDokumentin_kentat().get("lasityyppi").getStringValue();
				String lasielementin_rakenne = rakenneolio.getDokumentin_kentat().get("lasielementin_rakenne").getStringValue();
				String lasielementin_rak_nro = rakenneolio.getDokumentin_kentat().get("lasielementin_rak_nro").getStringValue();
				lasirakenne = lasielementin_rak_nro + ", " + lasielementin_rakenne + ", " + lasityyppi;
			}
			Dokumentin_kentta lasirakennekentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
			lasirakennekentta.setStringValue(lasirakenne);
			asetus.getDokumenttiin_kuulumattomat_kentat().put("lasirakenne", lasirakennekentta);
			//rakenne
			String rakenneid = asetus.getDokumentin_kentat().get("ovirakenne").getStringValue();
			String rakenne = valinnat.get(rakenneid);
			Dokumentin_kentta rakennekentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
			rakennekentta.setStringValue(rakenne);
			asetus.getDokumenttiin_kuulumattomat_kentat().put("ovirakenne", rakennekentta);
			//kontrollikentt‰
			Dokumentin_kentta ovimallikentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
			ovimallikentta.setStringValue("Ei");
			asetus.getDokumenttiin_kuulumattomat_kentat().put("nayta_ovimallilista", ovimallikentta);
		}
		Collections.sort(asetukset, Apufunktiot.Comparators.ASETUSLAJITTELU_OVIRAKENTEEN_PERUSTEELLA2);
	}
	
	public List<Tietokantaolio> hae_PALO_lasirakenteet_valinta(){
		List<Tietokantaolio> asetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNEVALINTA, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNEVALINTA_PALO, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		this.tayta_valinnan_lisatiedot(asetukset);
		return asetukset;
	}
	
	public List<Tietokantaolio> hae_YHDISTETTY_lasirakenteet_valinta(String ovirakenne){
//		if(ovirakenne == null){
//			String ovirakenne_valinta = this.getValintalistat().get("ovirakenteet").get(0);
//			ovirakenne = ovirakenne_valinta.substring(ovirakenne_valinta.indexOf("|") + 1, ovirakenne_valinta.length());
//		}
		List<Tietokantaolio> asetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNEVALINTA, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNEVALINTA_YHDISTETTY, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		List<Tietokantaolio> asetukset_suodatettu = new Vector<Tietokantaolio>();
		for(Tietokantaolio asetus: asetukset){
			String rakenne = asetus.getDokumentin_kentat().get("ovirakenne").getStringValue();
			if(rakenne.equals(ovirakenne)){
				asetukset_suodatettu.add(asetus);
			}
		}
		this.tayta_valinnan_lisatiedot(asetukset_suodatettu);
		return asetukset_suodatettu;
	}
	
	public List<Tietokantaolio> hae_TGI_lasirakenteet_valinta(){
		List<Tietokantaolio> asetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNEVALINTA, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNEVALINTA_TGI, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		this.tayta_valinnan_lisatiedot(asetukset);
		return asetukset;
	}

	public List<Tietokantaolio> hae_ALU_lasirakenteet_valinta(){
		List<Tietokantaolio> asetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNEVALINTA, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNEVALINTA_ALU, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		this.tayta_valinnan_lisatiedot(asetukset);
		return asetukset;
	}

	public List<Tietokantaolio> hae_SPACER_lasirakenteet_valinta(){
		List<Tietokantaolio> asetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNEVALINTA, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNEVALINTA_SPACER, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		this.tayta_valinnan_lisatiedot(asetukset);


		return asetukset;
	}

	public List<Tietokantaolio> hae_PALO_lasirakenteet(){
		List<Tietokantaolio> asetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_PALO, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		for(Tietokantaolio asetus:asetukset){
			Dokumentin_kentta ovimallikentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
			ovimallikentta.setStringValue("Ei");
			asetus.getDokumenttiin_kuulumattomat_kentat().put("nayta_ovimallilista", ovimallikentta);
		}
		Collections.sort(asetukset, Apufunktiot.Comparators.ASETUSLAJITTELU_RAKENNENUMERON_PERUSTEELLA);
		return asetukset;
	}
	
	public List<Tietokantaolio> hae_YHDISTETTY_lasirakenteet(){
		List<Tietokantaolio> asetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_YHDISTETTY, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		for(Tietokantaolio asetus:asetukset){
			Dokumentin_kentta ovimallikentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
			ovimallikentta.setStringValue("Ei");
			asetus.getDokumenttiin_kuulumattomat_kentat().put("nayta_ovimallilista", ovimallikentta);
		}
		Collections.sort(asetukset, Apufunktiot.Comparators.ASETUSLAJITTELU_RAKENNENUMERON_PERUSTEELLA);
		return asetukset;
	}
	
	public List<Tietokantaolio> hae_TGI_lasirakenteet(){
		List<Tietokantaolio> asetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_TGI, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		for(Tietokantaolio asetus:asetukset){
			Dokumentin_kentta ovimallikentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
			ovimallikentta.setStringValue("Ei");
			asetus.getDokumenttiin_kuulumattomat_kentat().put("nayta_ovimallilista", ovimallikentta);
		}
		Collections.sort(asetukset, Apufunktiot.Comparators.ASETUSLAJITTELU_RAKENNENUMERON_PERUSTEELLA);
		return asetukset;
	}

	public List<Tietokantaolio> hae_ALU_lasirakenteet(){
		List<Tietokantaolio> asetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_ALU, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		for(Tietokantaolio asetus:asetukset){
			Dokumentin_kentta ovimallikentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
			ovimallikentta.setStringValue("Ei");
			asetus.getDokumenttiin_kuulumattomat_kentat().put("nayta_ovimallilista", ovimallikentta);
		}
		Collections.sort(asetukset, Apufunktiot.Comparators.ASETUSLAJITTELU_RAKENNENUMERON_PERUSTEELLA);
		return asetukset;
	}

	public List<Tietokantaolio> hae_SPACER_lasirakenteet(){
		List<Tietokantaolio> asetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_SPACER, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		for(Tietokantaolio asetus:asetukset){
			Dokumentin_kentta ovimallikentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
			ovimallikentta.setStringValue("Ei");
			asetus.getDokumenttiin_kuulumattomat_kentat().put("nayta_ovimallilista", ovimallikentta);
		}
		Collections.sort(asetukset, Apufunktiot.Comparators.ASETUSLAJITTELU_RAKENNENUMERON_PERUSTEELLA);
		return asetukset;
	}
	
	@SuppressWarnings("unchecked")
	public void kopioi_lasirakennevalinta(Tietokantaolio valinta){
		String lasirakenne = valinta.getDokumentin_kentat().get("lasirakenne").getStringValue();
		String ovirakenne = valinta.getDokumentin_kentat().get("ovirakenne").getStringValue();
		String lasityyppi = valinta.getDokumentin_kentat().get("lasityyppi").getStringValue();
		String onko_turvalasi = valinta.getDokumentin_kentat().get("onko_turvalasi").getStringValue();
		ArrayList ovimallit_ulospainaukeava = new ArrayList();
		for(String ovimalli: valinta.getDokumentin_kentat().get("ovimallit").getListValue()){
			ovimallit_ulospainaukeava.add(ovimalli);
		}
		ArrayList ovimallit_sisaanpainaukeava = new ArrayList();
		for(String ovimalli: valinta.getDokumentin_kentat().get("ovimallit_sisaanpainaukeava").getListValue()){
			ovimallit_sisaanpainaukeava.add(ovimalli);
		}
		this.uusi_lasirakennevalinta( onko_turvalasi, ovirakenne, ovimallit_ulospainaukeava, ovimallit_sisaanpainaukeava, lasirakenne, lasityyppi);
	}

	public void uusi_lasirakennevalinta(String onko_turvalasi, String ovirakenne, ArrayList ovimallit_ulospainaukeava, ArrayList ovimallit_sisaanpainaukeava, String lasirakenne, String lasityyppi){
		this.uusi_lasirakennevalinta(onko_turvalasi, "", ovirakenne, ovimallit_ulospainaukeava, ovimallit_sisaanpainaukeava, lasirakenne, lasityyppi);
	}
	
	@SuppressWarnings("unchecked")
	public void uusi_lasirakennevalinta(String onko_turvalasi, String karkaistu, String ovirakenne, ArrayList ovimallit_ulospainaukeava, ArrayList ovimallit_sisaanpainaukeava, String lasirakenne, String lasityyppi){
		if(onko_turvalasi == null){
			onko_turvalasi = "";
		}
		if(
				ovirakenne != null &&
				lasirakenne != null &&
				lasityyppi != null
		){
			List<String> list_ulos = new Vector<String>();
			if(ovimallit_ulospainaukeava != null){
				for(Object o: ovimallit_ulospainaukeava){
					list_ulos.add(o.toString());
				}
			}
			List<String> list_sisaan = new Vector<String>();
//			if(ovimallit_ulospainaukeava != null){
//				for(Object o: ovimallit_sisaanpainaukeava){
//					list_sisaan.add(o.toString());
//				}
//			}
			Tietokantaolio valinta = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.LASIRAKENNEVALINTA);
			valinta.getDokumentin_kentat().get("karkaistu").setStringValue(karkaistu);
			valinta.getDokumentin_kentat().get("lasirakenne").setStringValue(lasirakenne);
			valinta.getDokumentin_kentat().get("ovirakenne").setStringValue(ovirakenne);
			valinta.getDokumentin_kentat().get("lasityyppi").setStringValue(lasityyppi);
			valinta.getDokumentin_kentat().get("onko_turvalasi").setStringValue(onko_turvalasi);
			valinta.getDokumentin_kentat().get("ovimallit").setListValue(list_ulos);
			valinta.getDokumentin_kentat().get("ovimallit").copy_list_to_array();
			valinta.getDokumentin_kentat().get("ovimallit_sisaanpainaukeava").setListValue(list_sisaan);
			valinta.getDokumentin_kentat().get("ovimallit_sisaanpainaukeava").copy_list_to_array();
			valinta.tallenna_kaikki_tiedot();
		}
	}
	
	public List<String> hae_lasirakennevalikko(int aloitusindeksi, int lopetusindeksi){
		return TietokantaKasittelyCustom.hae_lasirakennevalikko(aloitusindeksi, lopetusindeksi);
	}

	////////////////////////////////
	//FUNKTIOIDEN M‰‰RITTELY PƒƒTTYY
	////////////////////////////////

	public Asetukset_lasirakenteet() {
		super();

		HashMap<String, String> valinnat = TietokantaKasittelyCustom.hae_otsikot();
		
		HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(Asetushallinta.hae_kaikki_ovimallikohtaiset_lasikoot(), "ovimalli");
		List<String> kaikki_ovimallit = TietokantaKasittelyCustom.hae_kaikki_ovimallit_valintalistaan();
		HashMap<String, List<String>> ovimallitByOvirakenneId = TietokantaKasittelyCustom.hae_kaikki_ovirakenteiden_ovimallit(kaikki_ovimallit);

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
		
		//LISTAT
		List<Tietokantaolio> kaikki_lasirakenteet_TGI = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_BY_ID, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		List<Tietokantaolio> kaikki_lasirakennerajoitukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNERAJOITUS, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNERAJOITUKSET, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		HashMap<String, List<Tietokantaolio>> kaikki_lasirakennerajoitukset_map = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(kaikki_lasirakennerajoitukset, "ovirakenneid");
		HashMap<String, Tietokantaolio> kaikki_lasirakenteet_map = TietokantaKasittelyHelper.muodosta_listasta_map(kaikki_lasirakenteet_TGI);
		this.getMapit_tietokantaolio().put("kaikki_lasirakenteet_map", kaikki_lasirakenteet_map);
		
		Collections.sort(kaikki_lasirakenteet_TGI, Apufunktiot.Comparators.ASETUSLAJITTELU_RAKENNENUMERON_PERUSTEELLA);
		List<String> lasirakennevalinta_TGI = new Vector<String>();
		List<String> lasirakennevalinta_ALU = new Vector<String>();
		List<String> lasirakennevalinta_PALO = new Vector<String>();
		List<String> lasirakennevalinta_SPACER = new Vector<String>();
		List<String> lasirakennevalinta_YHDISTETTY = new Vector<String>();
		for(Tietokantaolio lasirakenne: kaikki_lasirakenteet_TGI){
			String lasityyppi = lasirakenne.getDokumentin_kentat().get("lasityyppi").getStringValue();
			String lasielementin_rakenne = lasirakenne.getDokumentin_kentat().get("lasielementin_rakenne").getStringValue();
			String lasielementin_rak_nro = lasirakenne.getDokumentin_kentat().get("lasielementin_rak_nro").getStringValue();
			String tiedot = lasielementin_rak_nro + ", " + lasielementin_rakenne + ", " + lasityyppi;
			String tiedot2 = lasielementin_rak_nro + ", " + lasielementin_rakenne;
			if("ALU".equals(lasityyppi)){
				lasirakennevalinta_ALU.add(tiedot + "|" + lasirakenne.getFormID());
			}
			if("TGI".equals(lasityyppi)){
				lasirakennevalinta_TGI.add(tiedot + "|" + lasirakenne.getFormID());
			}
			if("PALO".equals(lasityyppi)){
				lasirakennevalinta_PALO.add(tiedot + "|" + lasirakenne.getFormID());
			}
			if("SPACER".equals(lasityyppi)){
				lasirakennevalinta_SPACER.add(tiedot + "|" + lasirakenne.getFormID());
			}
			if("YHDISTETTY".equals(lasityyppi)){
				lasirakennevalinta_YHDISTETTY.add(tiedot2 + "|" + lasirakenne.getFormID());
			}
		}
		this.getValintalistat().put("lasirakennevalinta_ALU", lasirakennevalinta_ALU);
		this.getValintalistat().put("lasirakennevalinta_TGI", lasirakennevalinta_TGI);
		this.getValintalistat().put("lasirakennevalinta_PALO", lasirakennevalinta_PALO);
		this.getValintalistat().put("lasirakennevalinta_SPACER", lasirakennevalinta_SPACER);
		this.getValintalistat().put("lasirakennevalinta_YHDISTETTY", lasirakennevalinta_YHDISTETTY);
		
		//Luodaan lasirakennerajoitukset mik‰li tarpeellista
		//N‰ill‰ asetuksilla hallitaan rakennekohtaisia lasilistoja pronetiss‰
		this.getValintalistat().put("ovirakenteet", TietokantaKasittelyCustom.hae_kaikki_ovirakenteet_valintalistaan());
//		for(String rakennevalinta: getValintalistat().get("ovirakenteet")){
//			String ovirakenne = rakennevalinta.substring(rakennevalinta.indexOf("|") + 1, rakennevalinta.length());
//			List<Tietokantaolio> rajoitusasetukset = kaikki_lasirakennerajoitukset_map.get(ovirakenne);
//			if(rajoitusasetukset == null){
//				Tietokantaolio uusi_asetus = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.LASIRAKENNERAJOITUS);
//				uusi_asetus.getDokumentin_kentat().get("ovirakenneid").setStringValue(ovirakenne);
//				uusi_asetus.getDokumentin_kentat().get("haku").setStringValue("rajoitus");
//				uusi_asetus.tallenna_kaikki_tiedot();
//			}
//		}
	}
}
