package fi.edux;

import java.util.ArrayList;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;

import javax.faces.context.FacesContext;

import lotus.domino.Database;
import lotus.domino.DateTime;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;

import testipackage.ENUMS;
import testipackage.Ovi2;
import testipackage.Oviluonti;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.TietokantaluokatPronet;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.TietokantaluokatVarastohallinta;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Basics;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;
import fi.sentatel.notesorm.TietokantaKasittely.TIETOKANTALUOKKA_ASETUS;
import fi.sentatel.notesorm.Tietokantaolio.DOKUMENTIN_KENTTATYYPPI;

/**
 * Työlaput viikoittain - uuden Tyolaput_viikko.xsp-sivun bean.
 *
 * Perii Liitehallinta_uusi-luokan, joten kaikki tulosteet (karmitilaukset, kehätilaus, lasitilaus,
 * kokoonpanoluettelo, Alutec, tarrat ...) ovat käytössä sellaisenaan ja toimivat haetulle ja
 * valitulle ovijoukolle. Vanhaan luokkaan, Apufunktiot-luokkaan tai vanhaan Työlaput-sivuun ei
 * tehdä muutoksia; tämä luokka ja uusi sivu toimivat niiden rinnalla.
 *
 * Erot vanhaan:
 *  - ovet haetaan toimitusviikolla: kaikki viikon tilaussarjat yhdellä haulla (haku_viikolla)
 *  - suodatus tehdään muistissa haetusta joukosta (tilaussarja, oviluokka, vapaa haku)
 *  - lasitilaus ei tee tietokantahakuja per ovi
 *  - vanhojen tilaussarjojen merkintä ajetaan korkeintaan kerran tunnissa, ei joka sivulatauksella
 *  - varastotietoja (saldovähennykset, varastokoodit, kehätiedot varasto-ohjelmalle) ei haeta eikä näytetä
 *
 * faces-config.xml: managed bean "Tyolaput_viikko", luokka fi.edux.Tyolaput_viikko,
 * sama scope kuin Liitehallinta_uusi-beanilla.
 */
public class Tyolaput_viikko extends Liitehallinta_uusi {
	private static final long serialVersionUID = 1L;

	private static final String KAIKKI = "Kaikki";
	/** Markkinasuodattimen arvot (viewScope.tlv_markkina). */
	public static final String MARKKINA_KOTIMAA = "Kotimaa";
	public static final String MARKKINA_VIENTI = "Vienti";
	/** Ovidokumentin oviluokka-kentän arvo, josta viennin ovi tunnistetaan. */
	private static final String VIENNIN_OVET = "Viennin ovet";

	// ------------------------------------------------------------------
	// Tila
	// ------------------------------------------------------------------

	private String haettu_vuosi = "";
	private String haettu_viikko = "";
	/** true = listalla ovat sarjat, joilla ei ole lukittua tuotantoviikkoa */
	private boolean haettu_ilman_viikkoa = false;

	/** Viikkovalikon arvo sarjoille, joilla ei ole lukittua tuotantoviikkoa. */
	public static final String EI_VIIKKOA = "EI_VIIKKOA";
	/** Suodatuksen tulos; null = laskettava uudelleen. */
	private List<Tietokantaolio> suodatetut_ovet;
	private double suodatettu_kplsumma;

	/** Tilausmerkinnät: avain "oviid|tyyppi" -> "Nimi 10.12.2026 12:00" (vain tilatut). */
	private HashMap<String,String> tilausmerkinnat = new HashMap<String,String>();
	/** Merkintädokumenttien UNID:t: avain "oviid|tyyppi" -> UNID (myös perutut). */
	private HashMap<String,String> merkintadokumentit = new HashMap<String,String>();
	/** Vihreä ilmoitus sivulla (esim. "Lasi merkitty tilatuksi 12 riville"). */
	private String ilmoitus = "";
	/** Punainen virheilmoitus tilausmerkinnöistä (näkyy ovilistan yläpuolella). */
	private String merkintavirhe = "";

	public Tyolaput_viikko() {
		super();
	}

	public String getHaettu_vuosi() {
		return haettu_vuosi;
	}

	public String getHaettu_viikko() {
		return haettu_viikko;
	}

	// ------------------------------------------------------------------
	// Viikkovalinta
	// ------------------------------------------------------------------

	/**
	 * Valintalista viikoista, joille on tilaussarjoja: "vko 48 / 2026 (3 sarjaa)|2026-48", uusin ensin.
	 * Rakennetaan konstruktorissa ladatuista tilaussarjoista, ei tietokantahakua.
	 */
	public List<String> getViikkovalintalista(){
		List<String> lista = this.getValintalistat().get("viikkovalintalista");
		if(lista != null){
			return lista;
		}
		TreeMap<String,Integer> laskuri = new TreeMap<String,Integer>();
		int ilman_viikkoa = 0;
		List<Tietokantaolio> kaikki = this.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA);
		if(kaikki != null){
			for(Tietokantaolio sarja: kaikki){
				String vuosi = kentta(sarja, "lukittu_tuotantovuosi");
				String viikko = poista_etunollat(kentta(sarja, "lukittu_tuotantoviikko"));
				if("Kyll\u00e4".equals(kentta(sarja, "tyhjennetty"))){
					continue;
				}
				if(vuosi.length() != 4 || "".equals(viikko)){
					if(on_naytettava_viikoton_sarja(sarja)){
						++ilman_viikkoa;
					}
					continue;
				}
				//avain lajittuu oikein: vuosi + kaksinumeroinen viikko
				String avain = vuosi + "-" + (viikko.length() < 2 ? "0" + viikko : viikko);
				Integer n = laskuri.get(avain);
				laskuri.put(avain, new Integer(n == null ? 1 : n.intValue() + 1));
			}
		}
		lista = new Vector<String>();
		//juuri sarjoitetut sarjat, joilla ei vielä ole lukittua viikkoa, ensimmäisenä
		if(ilman_viikkoa > 0){
			lista.add("Ei lukittua viikkoa (" + ilman_viikkoa + (ilman_viikkoa == 1 ? " sarja" : " sarjaa") + ")|" + EI_VIIKKOA);
		}
		List<String> avaimet = new Vector<String>(laskuri.keySet());
		Collections.reverse(avaimet);
		for(String avain: avaimet){
			String vuosi = avain.substring(0, 4);
			String viikko = poista_etunollat(avain.substring(5));
			int n = laskuri.get(avain).intValue();
			lista.add("vko " + viikko + " / " + vuosi + " (" + n + (n == 1 ? " sarja" : " sarjaa") + ")|" + vuosi + "-" + viikko);
		}
		this.getValintalistat().put("viikkovalintalista", lista);
		return lista;
	}

	/** Kuluva viikko valintalistan arvon muodossa "2026-48" (sivun oletusvalinta). */
	public String getKuluva_viikkovalinta(){
		Calendar cal = Calendar.getInstance(java.util.Locale.GERMAN);
		return cal.get(Calendar.YEAR) + "-" + cal.get(Calendar.WEEK_OF_YEAR);
	}

	/**
	 * Näytetäänkö sarja valinnassa "Ei lukittua viikkoa". Pois jäävät tyhjennetyt, yli vuoden
	 * vanhat (vanha = Kyllä) ja automaattisarjoituksen alustavat sarjat, joiden ei kuulu näkyä
	 * Työlapuissa ennen vahvistusta.
	 */
	private static boolean on_naytettava_viikoton_sarja(Tietokantaolio sarja){
		if("Kyll\u00e4".equals(kentta(sarja, "tyhjennetty")) || "Kyll\u00e4".equals(kentta(sarja, "vanha"))){
			return false;
		}
		if(kentta(sarja, "nimi").toUpperCase().startsWith("ALUSTAVA") || !"".equals(kentta(sarja, "alustava_tuotantoviikko"))){
			return false;
		}
		String vuosi = kentta(sarja, "lukittu_tuotantovuosi");
		String viikko = poista_etunollat(kentta(sarja, "lukittu_tuotantoviikko"));
		return vuosi.length() != 4 || "".equals(viikko);
	}

	/** Sarjat, joilla ei ole lukittua tuotantoviikkoa (esim. juuri sarjoitetut). */
	public List<Tietokantaolio> hae_viikottomat_tilaussarjat(){
		List<Tietokantaolio> tulos = new Vector<Tietokantaolio>();
		List<Tietokantaolio> kaikki = this.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA);
		if(kaikki == null){
			return tulos;
		}
		for(Tietokantaolio sarja: kaikki){
			if(on_naytettava_viikoton_sarja(sarja)){
				tulos.add(sarja);
			}
		}
		Collections.sort(tulos, Apufunktiot.Comparators.TILAUSSARJALAJITTELU_NIMEN_PERUSTEELLA);
		return tulos;
	}

	/** Hakee listalle kaikkien lukitsemattomien sarjojen ovet. */
	public void haku_ilman_viikkoa(){
		this.haettu_vuosi = "";
		this.haettu_viikko = "";
		List<Tietokantaolio> ovet = new Vector<Tietokantaolio>();
		List<Tietokantaolio> sarjat = hae_viikottomat_tilaussarjat();
		if(sarjat.size() > 0){
			HashMap<String,String> sarjojen_nimet = new HashMap<String,String>();
			List<String> sarjaidt = new Vector<String>();
			for(Tietokantaolio sarja: sarjat){
				sarjaidt.add(sarja.getFormID());
				sarjojen_nimet.put(sarja.getFormID(), kentta(sarja, "nimi"));
			}
			ovet = tayta_ovet_sarjoille(sarjaidt, sarjojen_nimet, this.getSisalto().get(TIETOKANTALUOKKA.VARASTOARTIKKELI));
		}
		aseta_haetut_ovet(ovet);
		this.haettu_ilman_viikkoa = true;
	}

	/** Sivun tilanneteksti: mitä listalle on haettu. Tyhjä = ei haettu mitään. */
	public String getHaun_otsikko(){
		if(this.haettu_ilman_viikkoa){
			return "Ei lukittua viikkoa";
		}
		if(!"".equals(this.haettu_viikko)){
			return "Vko " + this.haettu_viikko + "/" + this.haettu_vuosi;
		}
		return "";
	}

	/** Tilaussarjat, joiden lukittu tuotantoviikko on annettu vuosi/viikko (tyhjennetyt pois). */
	public List<Tietokantaolio> hae_viikon_tilaussarjat(String vuosi, String viikko){
		List<Tietokantaolio> tulos = new Vector<Tietokantaolio>();
		List<Tietokantaolio> kaikki = this.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA);
		if(kaikki == null){
			return tulos;
		}
		for(Tietokantaolio sarja: kaikki){
			if(vuosi.equals(kentta(sarja, "lukittu_tuotantovuosi"))
					&& viikko.equals(poista_etunollat(kentta(sarja, "lukittu_tuotantoviikko")))
					&& !"Kyll\u00e4".equals(kentta(sarja, "tyhjennetty"))){
				tulos.add(sarja);
			}
		}
		Collections.sort(tulos, Apufunktiot.Comparators.TILAUSSARJALAJITTELU_NIMEN_PERUSTEELLA);
		return tulos;
	}

	// ------------------------------------------------------------------
	// Haku
	// ------------------------------------------------------------------

	/** Sivun viikkovalinnan arvo "2026-48". Tyhjä valinta tyhjentää listan. */
	public void haku_viikkovalinnalla(String valinta){
		if(EI_VIIKKOA.equals(valinta)){
			haku_ilman_viikkoa();
			return;
		}
		if(valinta == null || valinta.indexOf("-") < 0){
			this.haettu_vuosi = "";
			this.haettu_viikko = "";
			aseta_haetut_ovet(new Vector<Tietokantaolio>());
			return;
		}
		haku_viikolla(valinta.substring(0, valinta.indexOf("-")), valinta.substring(valinta.indexOf("-") + 1));
	}

	/** Hakee viikon kaikkien tilaussarjojen ovet yhdellä näkymähaulla. */
	public void haku_viikolla(String vuosi, String viikko){
		List<Tietokantaolio> ovet = new Vector<Tietokantaolio>();
		this.haettu_vuosi = vuosi == null ? "" : vuosi.trim();
		this.haettu_viikko = viikko == null ? "" : poista_etunollat(viikko.trim());
		if(!"".equals(this.haettu_vuosi) && !"".equals(this.haettu_viikko)){
			List<Tietokantaolio> viikon_sarjat = hae_viikon_tilaussarjat(this.haettu_vuosi, this.haettu_viikko);
			if(viikon_sarjat.size() > 0){
				HashMap<String,String> sarjojen_nimet = new HashMap<String,String>();
				List<String> sarjaidt = new Vector<String>();
				for(Tietokantaolio sarja: viikon_sarjat){
					sarjaidt.add(sarja.getFormID());
					sarjojen_nimet.put(sarja.getFormID(), kentta(sarja, "nimi"));
				}
				ovet = tayta_ovet_sarjoille(sarjaidt, sarjojen_nimet, this.getSisalto().get(TIETOKANTALUOKKA.VARASTOARTIKKELI));
			}
		}
		aseta_haetut_ovet(ovet);
	}

	/**
	 * Yhden tilaussarjan haku (esim. sarjoitussivulta tultaessa). Korvaa yliluokan version,
	 * jotta suodatuksen välimuisti ja valintalistat päivittyvät samalla tavalla kuin viikkohaussa.
	 */
	public void haku(String tilaussarjaid){
		List<Tietokantaolio> ovet = new Vector<Tietokantaolio>();
		this.haettu_vuosi = "";
		this.haettu_viikko = "";
		if(tilaussarjaid != null && !"".equals(tilaussarjaid) && !KAIKKI.equals(tilaussarjaid)){
			String nimi = "-";
			HashMap<String,Tietokantaolio> tsmap = TietokantaKasittelyHelper.muodosta_listasta_map(this.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA));
			Tietokantaolio ts = tsmap.get(tilaussarjaid);
			if(ts != null){
				nimi = kentta(ts, "nimi");
			}
			HashMap<String,String> sarjojen_nimet = new HashMap<String,String>();
			sarjojen_nimet.put(tilaussarjaid, nimi);
			List<String> sarjaidt = new Vector<String>();
			sarjaidt.add(tilaussarjaid);
			ovet = tayta_ovet_sarjoille(sarjaidt, sarjojen_nimet, this.getSisalto().get(TIETOKANTALUOKKA.VARASTOARTIKKELI));
		}
		aseta_haetut_ovet(ovet);
	}

	/** Jälkikäsittely: tunnistamattomat ovet pois ja lajittelu. Varaston kehätietoja ei haeta. */
	private void aseta_haetut_ovet(List<Tietokantaolio> sarjoitetut_ovet){
		this.haettu_ilman_viikkoa = false;
		List<Tietokantaolio> naytettavat = new Vector<Tietokantaolio>();
		if(sarjoitetut_ovet.size() > 0){
			// Kehätietoja varasto-ohjelmaa varten (Liite_kehatilaus_EXCEL2.hae_kehatiedot_varastoohjelmaa_varten) ei haeta tällä sivulla.
			for(Tietokantaolio sarjoitettu_ovi: sarjoitetut_ovet){
				Ovi2 ovi = (Ovi2) sarjoitettu_ovi;
				if(!ENUMS.OVILUOKKA.EI_TUNNISTETTU.equals(ovi.getOviluokka())){
					naytettavat.add(ovi);
				}
			}
			Collections.sort(naytettavat, SARJA_JA_TILAUSNUMERO);
		}
		this.getSisalto().put(TIETOKANTALUOKKA.OVI, naytettavat);
		this.suodatetut_ovet = null;
		this.setNaytettavat_ovet(null);
		this.ilmoitus = "";
		this.merkintavirhe = "";
		lataa_tilausmerkinnat(naytettavat);
	}

	/** Lajittelu: tilaussarjan nimi, sen sisällä vanha tilausnumerolajittelu. */
	private static final java.util.Comparator<Tietokantaolio> SARJA_JA_TILAUSNUMERO = new java.util.Comparator<Tietokantaolio>() {
		public int compare(Tietokantaolio a, Tietokantaolio b) {
			int c = lisakentta(a, "tilaussarja").compareToIgnoreCase(lisakentta(b, "tilaussarja"));
			if(c != 0){
				return c;
			}
			return Apufunktiot.Comparators.OVILAJITTELU_TILAUSNUMEROLLA2.compare(a, b);
		}
	};

	// ------------------------------------------------------------------
	// Suodatus (muistissa, ei tietokantahakuja)
	// ------------------------------------------------------------------

	/**
	 * Suodattimien muututtua: poistetaan kaikki valinnat ja lasketaan näytettävät ovet uudelleen
	 * seuraavalla renderöinnillä. Valinnat poistetaan, jotta suodatuksen piilottamia ovia ei jää
	 * valituiksi ja mene huomaamatta mukaan tulosteisiin.
	 */
	public void suodata(){
		tyhjenna_valinnat();
		this.suodatetut_ovet = null;
	}

	/**
	 * Näytettävät ovet = haettu joukko suodatettuna sivun suodattimilla
	 * (viewScope: tlv_markkina, tlv_sarja, tlv_oviluokka, tlv_haku). Korvaa yliluokan version, jotta myös
	 * valitse_kaikki_ovet() kohdistuu suodatettuun joukkoon.
	 */
	@SuppressWarnings("unchecked")
	public List<Tietokantaolio> getNaytettavat_ovet() {
		if(suodatetut_ovet != null){
			return suodatetut_ovet;
		}
		Map<String, Object> viewScope = FacesContext.getCurrentInstance().getViewRoot().getViewMap();
		String sarja = merkkijono(viewScope.get("tlv_sarja"));
		String oviluokka = merkkijono(viewScope.get("tlv_oviluokka"));
		String markkina = merkkijono(viewScope.get("tlv_markkina"));
		String haku = merkkijono(viewScope.get("tlv_haku")).toLowerCase();
		//"Tilaamatta"-suodatin: vain rivit, jotka kuuluvat tilaukseen eikä niitä ole merkitty tilatuiksi
		String tilaamatta = merkkijono(viewScope.get("tlv_tilaamatta"));
		if(tilaustyypin_nimi(tilaamatta) == null){
			tilaamatta = "";
		}
		HashMap<String, List<Tietokantaolio>> lasikoot = null;
		if(TILAUS_LASI.equals(tilaamatta) || TILAUS_KEHA.equals(tilaamatta)){
			lasikoot = hae_lasikoot();
		}

		List<Tietokantaolio> tulos = new Vector<Tietokantaolio>();
		double kpl = 0;
		List<Tietokantaolio> kaikki = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		if(kaikki != null){
			for(Tietokantaolio ovi: kaikki){
				if(!kuuluu_markkinaan(ovi, markkina)){
					continue;
				}
				if(!"".equals(sarja) && !KAIKKI.equals(sarja) && !sarja.equals(kentta(ovi, "tilaussarjaid"))){
					continue;
				}
				if(!"".equals(oviluokka) && !KAIKKI.equals(oviluokka) && !oviluokka.equals(kentta(ovi, "oviluokka"))){
					continue;
				}
				if(!"".equals(haku)){
					String teksti = (kentta(ovi, "tilausnumero") + " " + kentta(ovi, "merkki") + " "
							+ lisakentta(ovi, "ovimalli") + " " + lisakentta(ovi, "vari") + " "
							+ lisakentta(ovi, "ovirakenne")).toLowerCase();
					if(teksti.indexOf(haku) < 0){
						continue;
					}
				}
				if(!"".equals(tilaamatta)
						&& (onTilattu(ovi, tilaamatta) || !kuuluu_tilaukseen((Ovi2) ovi, tilaamatta, lasikoot))){
					continue;
				}
				tulos.add(ovi);
				kpl += ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
			}
		}
		this.suodatettu_kplsumma = kpl;
		this.setKplsumma(kpl);
		this.suodatetut_ovet = tulos;
		return tulos;
	}

	/** Haettujen ovirivien määrä ennen suodatusta. */
	public int getHaettujen_lkm(){
		List<Tietokantaolio> ovet = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		return ovet == null ? 0 : ovet.size();
	}

	/** Näytettävien (suodatettujen) ovien kappalemäärä yhteensä. */
	public int getNaytettavien_kpl(){
		getNaytettavat_ovet();
		return (int) Math.round(suodatettu_kplsumma);
	}

	/** Valittujen ovirivien määrä (koko haetusta joukosta - sama joukko, jota tulosteet käyttävät). */
	public int getValittujen_lkm(){
		int n = 0;
		List<Tietokantaolio> ovet = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		if(ovet != null){
			for(Tietokantaolio ovi: ovet){
				if("Kyll\u00e4".equals(kentta(ovi, "valittu"))){
					++n;
				}
			}
		}
		return n;
	}

	/** Valitsee ("Kyllä") tai poistaa valinnan ("") näkyvistä ovista. */
	public void valitse_naytettavat(boolean valitse){
		for(Tietokantaolio ovi: this.getNaytettavat_ovet()){
			ovi.getDokumentin_kentat().get("valittu").setStringValue(valitse ? "Kyll\u00e4" : "");
		}
	}

	/** Poistaa valinnan kaikista haetuista ovista (myös suodatuksen piilottamista). */
	public void tyhjenna_valinnat(){
		List<Tietokantaolio> ovet = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		if(ovet != null){
			for(Tietokantaolio ovi: ovet){
				ovi.getDokumentin_kentat().get("valittu").setStringValue("");
			}
		}
	}

	/** Onko ovi viennin ovi (oviluokka "Viennin ovet"). */
	public static boolean on_viennin_ovi(Tietokantaolio ovi){
		return VIENNIN_OVET.equalsIgnoreCase(kentta(ovi, "oviluokka"));
	}

	/** Markkinasuodatin: "Kotimaa", "Vienti" tai muu arvo = kaikki. */
	private static boolean kuuluu_markkinaan(Tietokantaolio ovi, String markkina){
		if(MARKKINA_VIENTI.equals(markkina)){
			return on_viennin_ovi(ovi);
		}
		if(MARKKINA_KOTIMAA.equals(markkina)){
			return !on_viennin_ovi(ovi);
		}
		return true;
	}

	/** Sivulla valittu markkina (Kaikki / Kotimaa / Vienti). */
	private static String valittu_markkina(){
		return merkkijono(FacesContext.getCurrentInstance().getViewRoot().getViewMap().get("tlv_markkina"));
	}

	/**
	 * Haetun joukon tilaussarjat suodatinvalikkoon: "nimi (63 kpl)|id". Luku on sarjan ovien
	 * kappalemäärä (kpl-kenttien summa), ei rivien määrä. Markkinasuodatin rajaa sekä sarjat
	 * että kappalemäärät.
	 */
	public List<String> getHaetut_tilaussarjat(){
		String markkina = valittu_markkina();
		TreeMap<String,String> nimi_ja_id = new TreeMap<String,String>();
		HashMap<String,Double> maarat = new HashMap<String,Double>();
		List<Tietokantaolio> ovet = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		if(ovet != null){
			for(Tietokantaolio ovi: ovet){
				String id = kentta(ovi, "tilaussarjaid");
				if("".equals(id) || !kuuluu_markkinaan(ovi, markkina)){
					continue;
				}
				Double n = maarat.get(id);
				double kpl = ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
				maarat.put(id, new Double(n == null ? kpl : n.doubleValue() + kpl));
				nimi_ja_id.put(lisakentta(ovi, "tilaussarja").toLowerCase() + "\t" + id, lisakentta(ovi, "tilaussarja"));
			}
		}
		List<String> lista = new Vector<String>();
		for(Map.Entry<String,String> e: nimi_ja_id.entrySet()){
			String id = e.getKey().substring(e.getKey().indexOf("\t") + 1);
			lista.add(e.getValue() + " (" + Math.round(maarat.get(id).doubleValue()) + " kpl)|" + id);
		}
		return lista;
	}

	/** Haetun joukon oviluokat suodatinvalikkoon (markkinasuodattimen rajaamana). */
	public List<String> getHaetut_oviluokat(){
		String markkina = valittu_markkina();
		TreeMap<String,String> luokat = new TreeMap<String,String>();
		List<Tietokantaolio> ovet = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		if(ovet != null){
			for(Tietokantaolio ovi: ovet){
				String luokka = kentta(ovi, "oviluokka");
				if(!"".equals(luokka) && kuuluu_markkinaan(ovi, markkina)){
					luokat.put(luokka, luokka);
				}
			}
		}
		return new Vector<String>(luokat.keySet());
	}

	// ------------------------------------------------------------------
	// Ovirivin näyttötiedot (pidetään SSJS sivulla lyhyenä)
	// ------------------------------------------------------------------

	public String tilausnumero_ja_rivi(Tietokantaolio ovi){
		return kentta(ovi, "tilausnumero") + "/" + (int) ovi.getDokumentin_kentat().get("nro").getDoubleValue();
	}

	public String rakenne(Tietokantaolio ovi){
		String rakenne = lisakentta(ovi, "ovirakenne");
		String pariovi = kentta(ovi, "pariovi");
		if(!"".equals(pariovi)){
			rakenne = rakenne + ", " + pariovi;
		}
		return rakenne;
	}

	public String mitat(Tietokantaolio ovi){
		return kentta(ovi, "ovileveys") + " \u00d7 " + kentta(ovi, "ovikorkeus");
	}

	public String toimitusviikko(Tietokantaolio ovi){
		return kentta(ovi, "toimitusviikko") + "/" + kentta(ovi, "toimitusvuosi");
	}

	public int kpl(Tietokantaolio ovi){
		return (int) Math.round(ovi.getDokumentin_kentat().get("kpl").getDoubleValue());
	}

	public String teksti(Tietokantaolio ovi, String kentta){
		return kentta(ovi, kentta);
	}

	public String lisateksti(Tietokantaolio ovi, String kentta){
		return lisakentta(ovi, kentta);
	}

	public boolean on_poikkeava_valoaukko(Tietokantaolio ovi, String tyyppi){
		return "Kyll\u00e4".equals(lisakentta(ovi, "custom_valoaukko_" + tyyppi));
	}

	// ------------------------------------------------------------------
	// Yliluokan metodien korjatut / nopeutetut versiot
	// ------------------------------------------------------------------

	/** Milloin vanhojen tilaussarjojen merkintä on viimeksi ajettu tältä luokalta. */
	private static long tilaussarjat_tyhjennetty_viimeksi = 0;

	/**
	 * Yliluokan versio käy joka sivulatauksella läpi koko tilaussarjanäkymän ja tallentaa
	 * dokumentteja. Tällä sivulla se ajetaan korkeintaan kerran tunnissa (vanha sivu ajaa sen
	 * joka tapauksessa omilla latauksillaan).
	 */
	public void tyhjenna_tilassarjat() {
		long nyt = System.currentTimeMillis();
		if(nyt - tilaussarjat_tyhjennetty_viimeksi < 60L * 60L * 1000L){
			return;
		}
		tilaussarjat_tyhjennetty_viimeksi = nyt;
		super.tyhjenna_tilassarjat();
	}

	/**
	 * Lasitilaus valituista ovista. Ikkunallisuus päätellään muistissa olevista tiedoista:
	 * ovimallikohtaiset lasikoot haetaan kerran, ja ovikohtaiset poikkeavat valoaukot on merkitty
	 * oviin jo haussa. Yliluokan versio tekee kolme tietokantahakua per ovi, mikä on viikon
	 * ovimäärällä hidas. Tuloste (Liite_lasitilaus_EXCEL.tulosta) on sama.
	 */
	public void lasitilaus_EXCEL_uusi() {
		try {
			List<Tietokantaolio> ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
			HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId = TietokantaKasittelyHelper
					.muodosta_listasta_map_valitulla_kenttanimella(
							Asetushallinta.hae_kaikki_ovimallikohtaiset_lasikoot(), "ovimalli");

			Vector<Ovi2> ikkunalliset_ovet = new Vector<Ovi2>();
			for(int i = 0; i < ovilista.size(); ++i){
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if(!"Kyll\u00e4".equals(kentta(ovi, "valittu"))){
					continue;
				}
				if(on_ikkunallinen(ovi, lasikootByOvimalliId)){
					ikkunalliset_ovet.add(ovi);
				}
			}

			if(ikkunalliset_ovet.size() > 0){
				Collections.sort(ikkunalliset_ovet, Apufunktiot.Comparators.OVILAJITTELU_TILAUSNUMEROLLA2);
				List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(
						TIETOKANTALUOKKA.LASIRAKENNETIEDOT,
						TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_KAIKKI,
						TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				List<Tietokantaolio> lasirakennetiedot_kaikki_uudet = TietokantaKasittely.hae_kaikki_oliot_nakymasta(
						TIETOKANTALUOKKA.LASIRAKENNETIEDOT,
						TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_YHDISTETTY,
						TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				if(!"".equals(this.haettu_viikko) && !"".equals(this.haettu_vuosi)){
					//viikkohaku: tiedoston nimi viikosta ja sarjojen nimet otsikkoriveiksi
					Liite_lasitilaus_viikko_EXCEL.tulosta(ikkunalliset_ovet, lasirakennetiedot_kaikki_uudet,
							lasirakennetiedot_kaikki_vanhat, this.haettu_viikko, this.haettu_vuosi);
				}
				else{
					//yksittäinen sarja (haku tilausnumerolla): vanha tuloste sellaisenaan
					Liite_lasitilaus_EXCEL.tulosta(ikkunalliset_ovet, lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat);
				}
				this.setVirheviesti("");
			}
			else{
				this.setVirheviesti("Valitse ainakin yksi ovi, jossa on lasi!");
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}

	/**
	 * Kehätilaus valituista ovista. Ovijoukko on sama kuin yliluokan versiossa (valitut paneeli-,
	 * ulko- ja sisäovet). Viikkohaulla tuloste ryhmitellään tilaussarjoittain ja tiedoston nimi
	 * tulee viikosta (Liite_kehatilaus_viikko_EXCEL); haku tilausnumerolla (yksi sarja) tulostaa
	 * vanhan kehätilauksen (Liite_kehatilaus_EXCEL2.tulosta) sellaisenaan.
	 */
	public void kehatilaus_EXCEL_uusi() {
		try {
			List<ENUMS.OVILUOKKA> sallitut_oviluokat = Arrays.asList(
					ENUMS.OVILUOKKA.PANEELIOVI, ENUMS.OVILUOKKA.ULKO_OVI,
					ENUMS.OVILUOKKA.SISAOVI);
			List<Tietokantaolio> ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
			Vector<Ovi2> kehalliset_ovet = new Vector<Ovi2>();
			for(int i = 0; i < ovilista.size(); ++i){
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if("Kyll\u00e4".equals(kentta(ovi, "valittu")) && sallitut_oviluokat.contains(ovi.getOviluokka())){
					kehalliset_ovet.add(ovi);
				}
			}

			if(kehalliset_ovet.size() > 0){
				List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(
						TIETOKANTALUOKKA.LASIRAKENNETIEDOT,
						TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_KAIKKI,
						TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				List<Tietokantaolio> lasirakennetiedot_kaikki_uudet = TietokantaKasittely.hae_kaikki_oliot_nakymasta(
						TIETOKANTALUOKKA.LASIRAKENNETIEDOT,
						TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_YHDISTETTY,
						TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				if(!"".equals(this.haettu_viikko) && !"".equals(this.haettu_vuosi)){
					//viikkohaku: tiedoston nimi viikosta ja sarjojen nimet otsikkoriveiksi
					Liite_kehatilaus_viikko_EXCEL.tulosta(kehalliset_ovet, lasirakennetiedot_kaikki_uudet,
							lasirakennetiedot_kaikki_vanhat, this.haettu_viikko, this.haettu_vuosi);
				}
				else{
					//yksittäinen sarja (haku tilausnumerolla): vanha tuloste sellaisenaan
					Collections.sort(kehalliset_ovet, Apufunktiot.Comparators.OVILAJITTELU_TILAUSNUMEROLLA2);
					Liite_kehatilaus_EXCEL2.tulosta(kehalliset_ovet, lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat);
				}
				this.setVirheviesti("");
			}
			else{
				this.setVirheviesti("Valitse ainakin yksi paneeliovi tai ulko-ovi, jossa on lasi!");
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}

	// ------------------------------------------------------------------
	// Viikon tilaukset (nimi viikosta, rivit sarjoittain: Viikkotilaus)
	// ------------------------------------------------------------------

	/**
	 * Ajaa yliluokan tulosteen viikkotilauksena: tiedoston nimi "..._vko51_2026", Tilaussarja "Vk51",
	 * Toimitusviikko = tuotantoviikko - 1 ja rivit tilaussarjoittain. Kun listalla ei ole viikkoa
	 * (haku tilausnumerolla tai "Ei lukittua viikkoa"), tuloste on sama kuin ennen.
	 */
	private boolean aloita_viikkotilaus(){
		if("".equals(this.haettu_viikko) || "".equals(this.haettu_vuosi)){
			Viikkotilaus.poista();
			return false;
		}
		Viikkotilaus.aseta(this.haettu_viikko, this.haettu_vuosi);
		return true;
	}

	public void karmitilaus_EXCEL_edux() {
		try { aloita_viikkotilaus(); super.karmitilaus_EXCEL_edux(); } finally { Viikkotilaus.poista(); }
	}

	public void karmitilaus_EXCEL_edux_poa() {
		try { aloita_viikkotilaus(); super.karmitilaus_EXCEL_edux_poa(); } finally { Viikkotilaus.poista(); }
	}

	public void karmitilaus_EXCEL_jiiri_poa() {
		try { aloita_viikkotilaus(); super.karmitilaus_EXCEL_jiiri_poa(); } finally { Viikkotilaus.poista(); }
	}

	public void karmitilaus_EXCEL_vienti() {
		try { aloita_viikkotilaus(); super.karmitilaus_EXCEL_vienti(); } finally { Viikkotilaus.poista(); }
	}

	public void maalitilaus_EXCEL() {
		try { aloita_viikkotilaus(); super.maalitilaus_EXCEL(); } finally { Viikkotilaus.poista(); }
	}

	public void maalitilauskooste() {
		try { aloita_viikkotilaus(); super.maalitilauskooste(); } finally { Viikkotilaus.poista(); }
	}

	public void potkupeltitilaus_EXCEL() {
		try { aloita_viikkotilaus(); super.potkupeltitilaus_EXCEL(); } finally { Viikkotilaus.poista(); }
	}

	public void tarviketilausEXCEL_parvekeovet() {
		try { aloita_viikkotilaus(); super.tarviketilausEXCEL_parvekeovet(); } finally { Viikkotilaus.poista(); }
	}

	public void tarviketilausCSV_parvekeovet() {
		try { aloita_viikkotilaus(); super.tarviketilausCSV_parvekeovet(); } finally { Viikkotilaus.poista(); }
	}

	public void ALUTEC_siirtotiedosto() {
		try { aloita_viikkotilaus(); super.ALUTEC_siirtotiedosto(); } finally { Viikkotilaus.poista(); }
	}

	// ------------------------------------------------------------------
	// Tilausmerkinnät: "tavarat tilattu" riveittäin
	// ------------------------------------------------------------------

	/** Merkintädokumenttien Form. Dokumentit ovat tässä tietokannassa (kuten Karmilistan kuittaukset). */
	private static final String MERKINTA_FORM = "Tilausmerkinta";

	public static final String TILAUS_LASI = "lasi";
	public static final String TILAUS_KARMI = "karmi";
	public static final String TILAUS_KARMI_POA = "karmi_poa";
	public static final String TILAUS_KARMI_JIIRI = "karmi_jiiri";
	public static final String TILAUS_KARMI_VIENTI = "karmi_vienti";
	public static final String TILAUS_KEHA = "keha";
	public static final String TILAUS_MAALI = "maali";
	public static final String TILAUS_POTKUPELTI = "potkupelti";
	public static final String TILAUS_TARVIKE = "tarvike";
	public static final String TILAUS_KAIHDIN = "kaihdin";
	public static final String TILAUS_ALUTEC = "alutec";

	/**
	 * Tilaustyypit: tunnus (tallentuu dokumenttiin, älä vaihda) ja sivulla näkyvä nimi.
	 * Järjestys = järjestys sivun valikossa ja rivin merkinnöissä.
	 */
	private static final String[][] TILAUSTYYPIT = {
		{ TILAUS_LASI, "Lasi" },
		{ TILAUS_KARMI, "Karmi" },
		{ TILAUS_KARMI_POA, "Karmi POA" },
		{ TILAUS_KARMI_JIIRI, "Karmi POA Jiiri" },
		{ TILAUS_KARMI_VIENTI, "Karmi vienti" },
		{ TILAUS_KEHA, "Kehä" },
		{ TILAUS_MAALI, "Maali" },
		{ TILAUS_POTKUPELTI, "Potkupelti" },
		{ TILAUS_TARVIKE, "Tarvike" },
		{ TILAUS_KAIHDIN, "Kaihdin" },
		{ TILAUS_ALUTEC, "Alutec" }
	};

	/** Valikkoon: "Lasi|lasi", ... */
	public List<String> getTilaustyyppivalinnat(){
		List<String> lista = new Vector<String>();
		for(String[] t: TILAUSTYYPIT){
			lista.add(t[1] + "|" + t[0]);
		}
		return lista;
	}

	/** Tilaustyypin nimi tunnuksesta, null jos tuntematon. */
	public static String tilaustyypin_nimi(String tyyppi){
		for(String[] t: TILAUSTYYPIT){
			if(t[0].equals(tyyppi)){
				return t[1];
			}
		}
		return null;
	}

	public String getIlmoitus(){
		return ilmoitus;
	}

	public String getMerkintavirhe(){
		return merkintavirhe;
	}

	public void setIlmoitus(String ilmoitus){
		this.ilmoitus = ilmoitus == null ? "" : ilmoitus;
	}

	public boolean onTilattu(Tietokantaolio ovi, String tyyppi){
		return tilausmerkinnat.containsKey(ovi.getFormID() + "|" + tyyppi);
	}

	/**
	 * Rivin tilausmerkinnät HTML:nä (sivulla escape=false): yksi merkki per tilattu tilaus,
	 * työkaluvihjeenä kuka merkitsi ja milloin. Tyhjä, jos mitään ei ole tilattu.
	 */
	public String tilausmerkinnat_html(Tietokantaolio ovi){
		StringBuilder sb = new StringBuilder();
		for(String[] t: TILAUSTYYPIT){
			String kuka = tilausmerkinnat.get(ovi.getFormID() + "|" + t[0]);
			if(kuka != null){
				sb.append("<span class=\"tl-tilattu\" title=\"")
					.append(html(t[1] + " tilattu: " + kuka)).append("\">")
					.append("\u2713 ").append(html(t[1])).append("</span>");
			}
		}
		return sb.toString();
	}

	/**
	 * Kuuluuko ovi tilaukseen: sama ovijoukko kuin tilauspainikkeen tulosteessa
	 * (Liitehallinta_uusi / lasitilaus_EXCEL_uusi / kehatilaus_EXCEL_uusi).
	 * @param lasikoot ovimallikohtaiset lasikoot (vain lasille, hae_lasikoot())
	 */
	public static boolean kuuluu_tilaukseen(Ovi2 ovi, String tyyppi, HashMap<String, List<Tietokantaolio>> lasikoot){
		ENUMS.OVILUOKKA luokka = ovi.getOviluokka();
		ENUMS.RAKENNE rakenne = ovi.getRakenne();
		if(TILAUS_LASI.equals(tyyppi)){
			return on_ikkunallinen(ovi, lasikoot);
		}
		if(TILAUS_KEHA.equals(tyyppi)){
			//kehät vain lasillisille paneeli-, ulko- ja sisäoville
			return (ENUMS.OVILUOKKA.ULKO_OVI.equals(luokka) || ENUMS.OVILUOKKA.SISAOVI.equals(luokka)
					|| ENUMS.OVILUOKKA.PANEELIOVI.equals(luokka)) && on_ikkunallinen(ovi, lasikoot);
		}
		//karmitilauksiin eivät tule ovet, joilla ei ole karmia
		boolean karmiton = "Karmi: EI KARMIA".equals(ovi.hae_karmitieto_kokoonpanolappu());
		if(TILAUS_KARMI.equals(tyyppi)){
			return !karmiton && (ENUMS.OVILUOKKA.ULKO_OVI.equals(luokka) || ENUMS.OVILUOKKA.SISAOVI.equals(luokka)
					|| ENUMS.OVILUOKKA.PANEELIOVI.equals(luokka));
		}
		if(TILAUS_KARMI_POA.equals(tyyppi) || TILAUS_KARMI_JIIRI.equals(tyyppi)){
			return !karmiton && ENUMS.OVILUOKKA.PARVEKEOVI.equals(luokka);
		}
		if(TILAUS_KARMI_VIENTI.equals(tyyppi)){
			return !karmiton && on_viennin_ovi(ovi);
		}
		if(TILAUS_POTKUPELTI.equals(tyyppi)){
			//potkupeltitilaukseen tulevat vain ovet, joiden lisävarusteissa on potkupelti
			for(String valinta: lisavarusteet(ovi)){
				if(valinta.contains("potkupelti")){
					return true;
				}
			}
			return false;
		}
		boolean tarvikeovi = ENUMS.OVILUOKKA.PARVEKEOVI.equals(luokka) || ENUMS.OVILUOKKA.PANEELIOVI.equals(luokka)
				|| ENUMS.OVILUOKKA.ULKO_OVI.equals(luokka) || ENUMS.RAKENNE.KERROSTASO_OVI.equals(rakenne);
		if(TILAUS_TARVIKE.equals(tyyppi)){
			//sama kuin Liite_tarviketilaus_EXCEL: sälekaihdin (ei kytketty) tai ristikko
			if(!tarvikeovi){
				return false;
			}
			List<String> valinnat = lisavarusteet(ovi);
			if(valinnat.size() > 0 && !"".equals(lisakentta(ovi, "ristikkovalinta"))){
				return true;
			}
			if(ENUMS.RAKENNE.KYTKETTY.equals(rakenne)){
				return false;
			}
			for(String valinta: valinnat){
				if(valinta.contains("s\u00e4lekaihdin")){
					return true;
				}
			}
			return false;
		}
		if(TILAUS_KAIHDIN.equals(tyyppi)){
			//sama kuin Liite_tarviketilaus_CSV: kaihdintuote, ei kytketty
			if(!tarvikeovi || ENUMS.RAKENNE.KYTKETTY.equals(rakenne)){
				return false;
			}
			for(String valinta: lisavarusteet(ovi)){
				if(Liite_tarviketilaus_CSV.on_kaihdintuote(valinta)){
					return true;
				}
			}
			return false;
		}
		if(TILAUS_ALUTEC.equals(tyyppi)){
			return ENUMS.RAKENNE.POA_UA.equals(rakenne) || ENUMS.RAKENNE.POA_SA.equals(rakenne)
					|| ENUMS.RAKENNE.SAVUNPOISTOLUUKKU.equals(rakenne) || ENUMS.RAKENNE.KYTKETTY.equals(rakenne)
					|| ENUMS.RAKENNE.KAKSILEHTINEN_POA.equals(rakenne);
		}
		//maali: kaikki valitut ovet (maalitilauksessa on rivi jokaiselle ovelle)
		return tilaustyypin_nimi(tyyppi) != null;
	}

	/** Oven lisävarusteiden valinnat pienillä kirjaimilla (tyhjä lista, jos ei ladattu). */
	private static List<String> lisavarusteet(Ovi2 ovi){
		List<String> tulos = new Vector<String>();
		List<Tietokantaolio> varusteet = ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE);
		if(varusteet != null){
			for(Tietokantaolio v: varusteet){
				String valinta = lisakentta(v, "valinta");
				if(!"".equals(valinta)){
					tulos.add(valinta.toLowerCase());
				}
			}
		}
		return tulos;
	}


	/** Onko ovessa lasi (sama päättely kuin lasitilauksessa). */
	private static boolean on_ikkunallinen(Ovi2 ovi, HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId){
		if(lasikootByOvimalliId != null){
			List<Tietokantaolio> lasikoot = lasikootByOvimalliId.get(ovi.getDokumentin_kentat().get("ovimalli").getStringValue());
			if(lasikoot != null && lasikoot.size() > 0
					&& lasikoot.get(0).getDokumentin_kentat().get("kpl").getDoubleValue() > 0){
				return true;
			}
		}
		return "Kyllä".equals(lisakentta(ovi, "custom_valoaukko_kayntiovi"))
				|| "Kyllä".equals(lisakentta(ovi, "custom_valoaukko_levikeovi"));
	}

	private static HashMap<String, List<Tietokantaolio>> hae_lasikoot(){
		return TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(
				Asetushallinta.hae_kaikki_ovimallikohtaiset_lasikoot(), "ovimalli");
	}

	/** Merkitsee valituille riveille, että tilauksen tavarat on tilattu. */
	public void merkitse_tilatuksi(String tyyppi, String kayttaja){
		tallenna_tilausmerkinnat(tyyppi, true, kayttaja);
	}

	/** Poistaa valituilta riveiltä tilauksen merkinnän (esim. väärin merkitty). */
	public void poista_tilausmerkinta(String tyyppi, String kayttaja){
		tallenna_tilausmerkinnat(tyyppi, false, kayttaja);
	}

	private void tallenna_tilausmerkinnat(String tyyppi, boolean tilattu, String kayttaja){
		this.ilmoitus = "";
		this.merkintavirhe = "";
		String nimi = tilaustyypin_nimi(tyyppi);
		if(nimi == null){
			this.merkintavirhe = ("Valitse tilaus, jonka merkintä tehdään.");
			return;
		}
		//valitut rivit koko haetusta joukosta (sama joukko kuin tulosteissa), vain tilaukseen kuuluvat
		List<Ovi2> kasiteltavat = new Vector<Ovi2>();
		int valittuja = 0;
		HashMap<String, List<Tietokantaolio>> lasikoot = tilattu && (TILAUS_LASI.equals(tyyppi) || TILAUS_KEHA.equals(tyyppi)) ? hae_lasikoot() : null;
		List<Tietokantaolio> ovet = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		if(ovet != null){
			for(Tietokantaolio olio: ovet){
				if(!"Kyllä".equals(kentta(olio, "valittu"))){
					continue;
				}
				++valittuja;
				Ovi2 ovi = (Ovi2) olio;
				//poistossa ei rajata: myös aiemmin väärin merkityiltä riveiltä merkinnän saa pois
				if(onTilattu(ovi, tyyppi) != tilattu && (!tilattu || kuuluu_tilaukseen(ovi, tyyppi, lasikoot))){
					kasiteltavat.add(ovi);
				}
			}
		}
		if(valittuja == 0){
			this.merkintavirhe = ("Valitse ensin rivit, joille merkintä tehdään.");
			return;
		}
		if(kasiteltavat.size() == 0){
			this.ilmoitus = tilattu
					? nimi + ": valituilla riveillä on jo merkintä tai ne eivät kuulu tähän tilaukseen."
					: nimi + ": valituilla riveillä ei ole merkintää.";
			return;
		}

		String kuka = kayttaja == null ? "" : kayttaja.trim();
		int tallennettu = kirjoita_merkinnat(kasiteltavat, tyyppi, nimi, tilattu, kuka);
		if("".equals(this.merkintavirhe)){
			this.ilmoitus = nimi + (tilattu ? " merkitty tilatuksi " : ": merkintä poistettu ")
					+ tallennettu + " riville."
					+ (valittuja > kasiteltavat.size() ? " (" + (valittuja - kasiteltavat.size())
							+ " valittua riviä ohitettiin: jo merkitty tai ei kuulu tähän tilaukseen.)" : "");
		}
		//"Tilaamatta"-suodatin piilottaa juuri merkityt rivit: valinnat pois, jotta piiloon jääneitä
		//valittuja rivejä ei mene huomaamatta seuraaviin tulosteisiin (sama periaate kuin suodata())
		Object tilaamatta = FacesContext.getCurrentInstance().getViewRoot().getViewMap().get("tlv_tilaamatta");
		if(tilaamatta != null && !"".equals(tilaamatta.toString())){
			tyhjenna_valinnat();
		}
		this.suodatetut_ovet = null;
	}

	/**
	 * Tallentaa merkintädokumentit annetuille riveille ja päivittää muistissa olevat merkinnät.
	 * Virhe kirjataan merkintavirhe-kenttään. @return tallennettujen rivien määrä
	 */
	private int kirjoita_merkinnat(List<Ovi2> kasiteltavat, String tyyppi, String nimi, boolean tilattu, String kuka){
		DateTime dt = null;
		int tallennettu = 0;
		try {
			Database db = new Basics().getDatabase();
			Date nyt = new Date();
			String aika = new SimpleDateFormat("d.M.yyyy HH:mm", Locale.GERMAN).format(nyt);
			dt = db.getParent().createDateTime(nyt);
			for(Ovi2 ovi: kasiteltavat){
				String avain = ovi.getFormID() + "|" + tyyppi;
				Document doc = null;
				try {
					String unid = merkintadokumentit.get(avain);
					if(unid != null){
						try {
							doc = db.getDocumentByUNID(unid);
						}
						catch(Exception e){
							doc = null;	//poistettu välillä
						}
					}
					if(doc == null){
						if(!tilattu){
							tilausmerkinnat.remove(avain);
							continue;
						}
						doc = db.createDocument();
						doc.replaceItemValue("Form", MERKINTA_FORM);
						doc.replaceItemValue("avain", avain);
						doc.replaceItemValue("oviid", ovi.getFormID());
						doc.replaceItemValue("tyyppi", tyyppi);
					}
					doc.replaceItemValue("tyyppinimi", nimi);
					doc.replaceItemValue("tilaussarjaid", kentta(ovi, "tilaussarjaid"));
					doc.replaceItemValue("tilaussarja", lisakentta(ovi, "tilaussarja"));
					doc.replaceItemValue("tilausnumero", tilausnumero_ja_rivi(ovi));
					doc.replaceItemValue("tuotantoviikko", getHaun_otsikko());
					if(tilattu){
						doc.replaceItemValue("tilattu", "Kyllä");
						doc.replaceItemValue("tilaaja", kuka);
						doc.replaceItemValue("tilausaika", dt);
						doc.replaceItemValue("tilausaika_teksti", aika);
					}
					else{
						doc.replaceItemValue("tilattu", "");
						doc.replaceItemValue("peruttu", (kuka + " " + aika).trim());
					}
					doc.save(true, false);
					merkintadokumentit.put(avain, doc.getUniversalID());
					if(tilattu){
						tilausmerkinnat.put(avain, (kuka + " " + aika).trim());
					}
					else{
						tilausmerkinnat.remove(avain);
					}
					++tallennettu;
				}
				finally {
					kierrata(doc);
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
			this.merkintavirhe = ("Tilausmerkinnän tallennus epäonnistui (" + tallennettu + " riviä tallennettu): " + e);
		}
		finally {
			kierrata(dt);
		}
		return tallennettu;
	}

	/** Rivin tilatut tilaukset (tunnukset) sivun järjestyksessä: Tilattu-sarakkeen merkit. */
	public List<String> rivin_tilatut(Tietokantaolio ovi){
		List<String> lista = new Vector<String>();
		for(String[] t: TILAUSTYYPIT){
			if(tilausmerkinnat.containsKey(ovi.getFormID() + "|" + t[0])){
				lista.add(t[0]);
			}
		}
		return lista;
	}

	/** Merkin työkaluvihje: "Lasi tilattu: Nimi 10.12.2026 12:00. Paina poistaaksesi merkinnän." */
	public String merkinnan_tiedot(Tietokantaolio ovi, String tyyppi){
		String kuka = tilausmerkinnat.get(ovi.getFormID() + "|" + tyyppi);
		return tilaustyypin_nimi(tyyppi) + " tilattu: " + (kuka == null ? "" : kuka) + ". Paina poistaaksesi merkinn\u00e4n.";
	}

	/** Poistaa yhden rivin yhden tilauksen merkinnän (Tilattu-sarakkeen merkkiä painamalla). */
	public void poista_rivin_merkinta(Tietokantaolio ovi, String tyyppi, String kayttaja){
		this.ilmoitus = "";
		this.merkintavirhe = "";
		String nimi = tilaustyypin_nimi(tyyppi);
		if(nimi == null || !onTilattu(ovi, tyyppi)){
			return;
		}
		List<Ovi2> rivi = new Vector<Ovi2>();
		rivi.add((Ovi2) ovi);
		int n = kirjoita_merkinnat(rivi, tyyppi, nimi, false, kayttaja == null ? "" : kayttaja.trim());
		if(n > 0){
			this.ilmoitus = nimi + ": merkint\u00e4 poistettu rivilt\u00e4 " + tilausnumero_ja_rivi(ovi) + ".";
		}
		this.suodatetut_ovet = null;
	}

	/** Lukee haettujen ovien sarjojen tilausmerkinnät (db.search tilaussarjojen id:illä, ei näkymää). */
	private void lataa_tilausmerkinnat(List<Tietokantaolio> ovet){
		tilausmerkinnat = new HashMap<String,String>();
		merkintadokumentit = new HashMap<String,String>();
		HashSet<String> sarjaidt = new HashSet<String>();
		for(Tietokantaolio ovi: ovet){
			String id = kentta(ovi, "tilaussarjaid");
			if(!"".equals(id)){
				sarjaidt.add(id.replace("\"", ""));
			}
		}
		if(sarjaidt.size() == 0){
			return;
		}
		DocumentCollection dc = null;
		try {
			Database db = new Basics().getDatabase();
			StringBuilder kaava = new StringBuilder("Form = \"" + MERKINTA_FORM + "\" & @IsMember(tilaussarjaid; ");
			boolean eka = true;
			for(String id: sarjaidt){
				if(!eka){
					kaava.append(":");
				}
				kaava.append("\"").append(id).append("\"");
				eka = false;
			}
			kaava.append(")");
			dc = db.search(kaava.toString(), null, 0);
			Document doc = dc.getFirstDocument();
			while(doc != null){
				Document seuraava = dc.getNextDocument(doc);
				try {
					String avain = doc.getItemValueString("oviid") + "|" + doc.getItemValueString("tyyppi");
					merkintadokumentit.put(avain, doc.getUniversalID());
					if("Kyllä".equals(doc.getItemValueString("tilattu"))){
						tilausmerkinnat.put(avain, (doc.getItemValueString("tilaaja") + " " + doc.getItemValueString("tilausaika_teksti")).trim());
					}
				}
				finally {
					kierrata(doc);
				}
				doc = seuraava;
			}
		}
		catch(Exception e){
			e.printStackTrace();
			this.setVirheviesti("Tilausmerkintöjen luku epäonnistui: " + e);
		}
		finally {
			kierrata(dc);
		}
	}

	private static void kierrata(lotus.domino.Base olio){
		if(olio != null){
			try {
				olio.recycle();
			}
			catch(Exception e){
				// ei merkitystä
			}
		}
	}

	private static String html(String s){
		if(s == null){
			return "";
		}
		return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
	}

	// ------------------------------------------------------------------
	// Apumetodit
	// ------------------------------------------------------------------

	private static String kentta(Tietokantaolio olio, String nimi){
		Dokumentin_kentta k = olio.getDokumentin_kentat().get(nimi);
		if(k == null || k.getStringValue() == null){
			return "";
		}
		return k.getStringValue().trim();
	}

	private static String lisakentta(Tietokantaolio olio, String nimi){
		Dokumentin_kentta k = olio.getDokumenttiin_kuulumattomat_kentat().get(nimi);
		if(k == null || k.getStringValue() == null){
			return "";
		}
		return k.getStringValue().trim();
	}

	private static String merkkijono(Object o){
		return o == null ? "" : o.toString().trim();
	}

	private static String poista_etunollat(String viikko){
		try{
			return Integer.toString(Integer.parseInt(viikko));
		}
		catch(Exception e){
			return viikko;
		}
	}

	// ------------------------------------------------------------------
	// Ovien lataus usealle tilaussarjalle
	// ------------------------------------------------------------------

	/**
	 * Hakee ja täyttää usean tilaussarjan ovet yhdellä kertaa.
	 *
	 * Kopio Apufunktiot.tayta_sarjoitetut_ovet_uusi-metodista (tila 20.8.2026) kolmella erolla:
	 *  - ovet haetaan (ovetbyTilaussarjaID)-näkymästä kaikilla sarja-id:illä yhdellä haulla
	 *  - viitetiedot (asiakkaat, valoaukot, otsikot) haetaan kerran koko joukolle, ei kerran per sarja
	 *  - varastotiedot jätetty pois: yksiköt, maalien koodit ja ovien saldovähennykset eivät lataudu,
	 *    eikä Apufunktiot.tayta_oven_varastotiedot-kutsua tehdä
	 *  - oven "tilaussarja"-lisäkenttään tulee oven oman sarjan nimi
	 * Apufunktiot-luokkaan ei kosketa; täältä kutsutaan vain sen julkisia metodeja.
	 * Pakettinäkyvyys: myös Listakatkonta-luokka käyttää tätä (varastoartikkelit voi olla null).
	 */
	static List<Tietokantaolio> tayta_ovet_sarjoille(List<String> sarjaidt, HashMap<String,String> sarjojen_nimet, List<Tietokantaolio> varastoartikkelit){
		
		// Varastotietoja (yksiköt, maalien koodit, saldovähennykset) ei haeta tällä sivulla.
		// Varastoartikkelit tulevat parametrina (ladattu jo konstruktorissa); niitä käytetään vain
		// oven_kentat_selkokielisiksi-kutsussa kuten alkuperäisessä.
		if(varastoartikkelit == null){
			varastoartikkelit = new Vector<Tietokantaolio>();
		}
		HashMap<String,Tietokantaolio> varastoartikkelimap = new HashMap<String,Tietokantaolio>();
		for(Tietokantaolio varastoartikkeli: varastoartikkelit){
			String tuotekoodi = varastoartikkeli.getDokumentin_kentat().get("tuotekoodi").getStringValue();
			varastoartikkelimap.put(tuotekoodi, varastoartikkeli);
		}

		
		HashMap<String,String> asiakasmap = TietokantaKasittelyCustom.asiakasmap();
		List<Tietokantaolio> ovikohtaiset_valoaukkoasetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET, "Levikekohtaisetvaloaukkoasetukset", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		HashMap<String, List<Tietokantaolio>> valoaukkoasetukset_by_oviid_kaynti_tai_levikeovi = TietokantaKasittelyHelper.muodosta_listasta_map_valituilla_kenttanimilla(ovikohtaiset_valoaukkoasetukset, Arrays.asList("oviid","kaynti_tai_levikeovi"));
//		List<Tietokantaolio> tilaussarjat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA, "TilaussarjatByTilaussarjaID", TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
//		HashMap<String, Tietokantaolio> tilaussarjamap = TietokantaKasittelyHelper.muodosta_listasta_map(tilaussarjat);

//		System.out.println("tilaussarjaid: " + tilaussarjaid);
		List<Tietokantaolio> kaikki_ovet = new Vector<Tietokantaolio>();
		if(sarjaidt != null && sarjaidt.size() > 0){
			kaikki_ovet = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanoilla(sarjaidt, TIETOKANTALUOKKA.OVI, "(ovetbyTilaussarjaID)", TietokantaluokatPronet.PRONET);
		}
		HashMap<String, List<Tietokantaolio>> ovetByTilausid = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(kaikki_ovet, "tilausid");
//		System.out.println("kaikki_ovet: " + kaikki_ovet.size());
		
		
		List<String> tilausidt = new Vector<String>();
		tilausidt.addAll(ovetByTilausid.keySet());
		List<Tietokantaolio> tilaukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanoilla(tilausidt, TIETOKANTALUOKKA.TILAUS, "(tilauksetByTilausID)", TietokantaluokatPronet.PRONET);
		for(Tietokantaolio tilaus: tilaukset){
			TietokantaKasittelyCustom.tayta_asiakastiedot(tilaus, asiakasmap);
		}
		List<Tietokantaolio> sarjoitetut_ovet = new Vector<Tietokantaolio>();
		
	
		try{
			

			List<String> oviidt = new Vector<String>();
			HashMap<String, Valinta> valinnat = TietokantaKasittelyCustom.hae_otsikot_laaja();
			for(int j = 0; j < tilaukset.size(); ++j){
				Tietokantaolio tilaus = tilaukset.get(j);
				String tilausid = tilaus.getFormID();
				List<Tietokantaolio> tilauksenovet = ovetByTilausid.get(tilausid);
//				System.out.println("tilausid: " + tilausid);
//				System.out.println("tilauksenovet: " + tilauksenovet.size());
				if(tilauksenovet == null){
					tilauksenovet = new Vector<Tietokantaolio>();
				}
				tilaus.getSisalto().put(TIETOKANTALUOKKA.OVI, tilauksenovet);
//				TietokantaKasittelyHelper.tayta_sisalto_mapista(tilaus, TIETOKANTALUOKKA.OVI, ovetByTilausid, tilaus.getFormID());
				for(Tietokantaolio ovi: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
					
					//lisätään kentät joiden perusteella nähdään onko ovella custom-lasiaukkoja
					Dokumentin_kentta ko_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					ovi.getDokumenttiin_kuulumattomat_kentat().put("custom_valoaukko_kayntiovi", ko_kentta);
					if(valoaukkoasetukset_by_oviid_kaynti_tai_levikeovi.get(ovi.getFormID() + "kayntiovi") != null){
						ko_kentta.setStringValue("Kyll\u00e4");
					}
					
					Dokumentin_kentta l_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					ovi.getDokumenttiin_kuulumattomat_kentat().put("custom_valoaukko_levikeovi", l_kentta);
					if(valoaukkoasetukset_by_oviid_kaynti_tai_levikeovi.get(ovi.getFormID() + "levike") != null){
						l_kentta.setStringValue("Kyll\u00e4");
					}
					
					oviidt.add(ovi.getFormID());
				}
			}
			
			List<Tietokantaolio> ovien_varusteet = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanoilla(oviidt, TIETOKANTALUOKKA.LISAVARUSTE, "(varusteetbyOviID)", TietokantaluokatPronet.PRONET);
			
			HashMap<String, List<Tietokantaolio>> ovien_varusteetByOviid = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(ovien_varusteet, "oviid");
			

			Apufunktiot.log("t\u00e4ytet\u00e4\u00e4n sarjoitetut ovet");
			for(Tietokantaolio tilaus: tilaukset){
				
				Apufunktiot.log("tilaustiedot: " + tilaus.getDokumentin_kentat().get("merkki").getStringValue());
				//TOIMITUSAIKATIEDOT
				String toimitusaikatiedot = "";
				String toimitusviikko = tilaus.getDokumentin_kentat().get("toimitusviikko").getStringValue();
				String toimitusvuosi = tilaus.getDokumentin_kentat().get("toimitusvuosi").getStringValue();
				Date tarjousdate = tilaus.getDokumentin_kentat().get("tarjouspvm").getDateValue();
				String tarjouspvm = "";
				if(tarjousdate != null){
					tarjouspvm = ", " + Formatointi.dateformat1(tarjousdate);
				}
				toimitusaikatiedot = toimitusaikatiedot + toimitusviikko + "/" + toimitusvuosi + tarjouspvm;
				Dokumentin_kentta toimitusaikatiedot_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
				toimitusaikatiedot_kentta.setStringValue(toimitusaikatiedot);
				tilaus.getDokumentin_kentat().put("toimitusaikatiedot", toimitusaikatiedot_kentta);

//				TietokantaKasittelyHelper.tayta_sisalto(tilaus, TIETOKANTALUOKKA.OVI, "(ovetbyTilausID)", TietokantaluokatPronet.PRONET);
				//LISÄTÄÄN LISTALLE VAIN OVET, JOILLA ON JO SARJAMERKINTÄ
				for(Tietokantaolio oviolio: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
					String oven_tilaussarjaid = oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue().trim();
					Apufunktiot.log("ovitiedot: " + oviolio.getFormID() + " - " + oviolio.getDokumentin_kentat().get("oviluokka").getStringValue() + " - " + oviolio.getDokumentin_kentat().get("ovirakenne").getStringValue() + " - " + oven_tilaussarjaid);
					if(!"".equals(oven_tilaussarjaid) &&!"Ei valittu".equals(oven_tilaussarjaid)){
						Apufunktiot.log("sarjoitettu: " + oviolio.getFormID());
						sarjoitetut_ovet.add(oviolio);
					}
				}
//				
//				for(Tietokantaolio oviolio: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
				for(Tietokantaolio ovi: tilaus.getSisalto().get(TIETOKANTALUOKKA.OVI)){
					Ovi2 oviolio = (Ovi2) ovi;
					oviolio.tayta_kaikki_tiedot();
					for(String avain: Apufunktiot.tiedot_tilausdokumentilta()){
						oviolio.getDokumentin_kentat().put(avain, tilaus.getDokumentin_kentat().get(avain));
					}
					
					//Lisätään tilaussarjakenttä
					Dokumentin_kentta tilaussarjakentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					oviolio.getDokumenttiin_kuulumattomat_kentat().put("tilaussarja", tilaussarjakentta);
//					Tietokantaolio sarja = tilaussarjamap.get(oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue());
//					if(sarja != null){
						String oven_sarjaid = oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue().trim();
					String sarjan_nimi = sarjojen_nimet.get(oven_sarjaid);
					if(sarjan_nimi == null){
						sarjan_nimi = "-";
					}
					tilaussarjakentta.setStringValue(sarjan_nimi);
//					}
					
					Dokumentin_kentta tilaus_unid_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
					tilaus_unid_kentta.setStringValue(tilaus.getUNID());
					oviolio.getDokumenttiin_kuulumattomat_kentat().put("tilausunid", tilaus_unid_kentta);
					Apufunktiot.oven_kentat_selkokielisiksi(varastoartikkelimap,oviolio, valinnat, ovien_varusteetByOviid);
//					Oviluonti.ovimallin_valinta((Ovi2) oviolio);
//					log("rakenne: " + oviolio.getDokumenttiin_kuulumattomat_kentat().get("ovirakenne").getStringValue());
					Oviluonti.tayta_ovitiedot((Ovi2) oviolio);
					

					//Varastotietoja ei täytetä (Apufunktiot.tayta_oven_varastotiedot jätetty pois).
					//Tyhjä varastokoodi-lista jätetään paikalleen, jotta kenttää lukeva koodi ei kaadu.
					oviolio.getDokumenttiin_kuulumattomat_kentat().put("varastokoodi", new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.LIST));
					
					//Analysoidaan pintakäsittely
					Apufunktiot.pintakasittelyn_analysointi(oviolio);
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
//		System.out.println("sarjoitetut_ovet: " + sarjoitetut_ovet.size());
		
		
		
		return sarjoitetut_ovet;
	}
}