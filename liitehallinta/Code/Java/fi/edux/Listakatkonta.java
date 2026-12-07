package fi.edux;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;
import java.util.Vector;

import lotus.domino.Database;
import lotus.domino.DateTime;
import lotus.domino.Document;
import lotus.domino.View;

import testipackage.Ovi2;
import testipackage.Oviluonti;
import testipackage.ENUMS.OVILUOKKA;
import testipackage.ENUMS.RAKENNE;

import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Basics;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.Tietokantaolio;

/**
 * Kynnyslistojen (alumiinilistat) katkaisulista - Listakatkonta.xsp-sivun bean.
 *
 * Korvaa käsin tehdyn listan, joka laskettiin Karmitilaus-Excelin Kynnykset-välilehdeltä.
 * Jokaiselle ovelle näytetään kaksi mittaa:
 *   Etureuna     = oven kynnyksen pituus (2-lehtiselle POA:lle ei etureunaa)
 *   Kulutuslista = kynnyksen pituus - karmityypin mukainen vähennys
 * Lista lasketaan aina suoraan tilaussarjojen ovista, joten ovi näkyy listalla heti kun se on
 * sarjoitettu, eikä listaa tarvitse erikseen luoda. Katkoja kuittaa rivit katkotuiksi.
 *
 * Itsenäinen luokka: ei peri Liitehallinta_uusi-luokkaa eikä muuta olemassa olevia luokkia.
 * Ovien lataukseen käytetään Tyolaput_viikko.tayta_ovet_sarjoille-metodia.
 *
 * Kuittaukset tallennetaan tähän tietokantaan omina dokumentteinaan:
 *   Form = "Listakatkonta", kentät oviid, tilaussarjaid, tilausnumero, mitta, kpl,
 *   kuitattu ("Kyllä"/""), kuittaaja, kuittausaika
 *   Näkymä "(ListakatkontaByOviID)": valinta Form = "Listakatkonta", 1. sarake oviid (lajiteltu)
 *
 * faces-config.xml: managed bean "Listakatkonta", luokka fi.edux.Listakatkonta, scope view.
 */
public class Listakatkonta implements Serializable {
	private static final long serialVersionUID = 1L;

	// ------------------------------------------------------------------
	// SÄÄNNÖT - muuta vähennykset tästä
	// ------------------------------------------------------------------

	/** LOWE-karmi: kulutuslista = kynnyksen pituus - 108 */
	public static final int VAHENNYS_LOWE = 108;
	/** Eturakenteen karmi (1-kyntekarmi): kulutuslista = kynnyksen pituus - 84 */
	public static final int VAHENNYS_ETURAKENNE = 84;
	/** POA-karmi (ulosaukeava): kulutuslista = kynnyksen pituus - 106 */
	public static final int VAHENNYS_POA = 106;
	/**
	 * 2-lehtinen POA: vain kulutuslista. OLETUS: sama vähennys kuin POA-karmilla.
	 * TODO vahvista kulutuslistan mitta - jos se lasketaan eri tavalla, muuta tämä.
	 */
	public static final int VAHENNYS_2L_POA_KULUTUSLISTA = 106;

	public static final String TUOTE_ALUMIINILISTA = "Alumiinilista";
	public static final String TUOTE_KULUTUSLISTA = "Kulutuslista";

	private static final String FORM = "Listakatkonta";
	private static final String VIEW_BY_OVIID = "(ListakatkontaByOviID)";
	private static final String KYLLA = "Kyll\u00e4";
	private static final String EI_KYNNYSTA = "Kynnys: EI KYNNYST\u00c4";
	private static final String VIENNIN_OVET = "Viennin ovet";

	// ------------------------------------------------------------------
	// Rivi
	// ------------------------------------------------------------------

	/** Yksi katkaistava lista (= yksi ovirivi). Pelkkiä perustyyppejä, jotta viewScope pysyy kevyenä. */
	public static class Rivi implements Serializable {
		private static final long serialVersionUID = 1L;

		private String oviid = "";
		private String tilaussarjaid = "";
		private String tilaussarja = "";
		private String tilausnumero = "";
		private int rivinumero;
		private String merkki = "";
		private String viivakoodi = "";
		private String karmityyppi = "";
		private String kynnys = "";
		private String tuote = "";
		private String saanto = "";
		private int kynnyksen_pituus;
		/** Etureunalistan mitta = kynnyksen pituus; 0 = ei etureunaa (2-lehtinen POA). */
		private int etureuna;
		private int vahennys;
		private int mitta;
		private int kpl;
		private boolean saanto_puuttuu;
		private boolean kuitattu;
		private String kuittaaja = "";
		private String kuittausaika = "";
		private int kuitattu_mitta;

		public String getOviid() { return oviid; }
		public String getTilaussarjaid() { return tilaussarjaid; }
		public String getTilaussarja() { return tilaussarja; }
		public String getTilausnumero() { return tilausnumero; }
		public int getRivinumero() { return rivinumero; }
		public String getTilaus() { return tilausnumero + "/" + rivinumero; }
		public String getMerkki() { return merkki; }
		public String getViivakoodi() { return viivakoodi; }
		public String getKarmityyppi() { return karmityyppi; }
		public String getKynnys() { return kynnys; }
		public String getTuote() { return tuote; }
		public String getSaanto() { return saanto; }
		public int getKynnyksen_pituus() { return kynnyksen_pituus; }
		public int getVahennys() { return vahennys; }
		public int getMitta() { return mitta; }
		public int getKpl() { return kpl; }
		public boolean isSaanto_puuttuu() { return saanto_puuttuu; }
		public boolean isKuitattu() { return kuitattu; }
		public String getKuittaaja() { return kuittaaja; }
		public String getKuittausaika() { return kuittausaika; }

		public int getEtureuna() { return etureuna; }

		/** Etureunan mitta näytettävänä tekstinä; viiva, jos ovelle ei tule etureunaa. */
		public String getEtureuna_teksti() {
			return etureuna > 0 ? Integer.toString(etureuna) : "\u2013";
		}

		/** Kulutuslistan mitta näytettävänä tekstinä; "?" jos karmityypille ei ole sääntöä. */
		public String getMitta_teksti() {
			return saanto_puuttuu ? "?" : Integer.toString(mitta);
		}

		/** Laskukaava näkyviin, esim. "990 - 108". */
		public String getLaskenta() {
			return saanto_puuttuu ? kynnyksen_pituus + " - ?" : kynnyksen_pituus + " - " + vahennys;
		}

		/** true, jos rivi on kuitattu eri mitalla kuin nyt laskettu (ovea muutettu kuittauksen jälkeen). */
		public boolean isMitta_muuttunut() {
			return kuitattu && kuitattu_mitta > 0 && kuitattu_mitta != mitta;
		}

		public String getKuittaustieto() {
			if(!kuitattu){
				return "";
			}
			String t = kuittaaja + " " + kuittausaika;
			if(isMitta_muuttunut()){
				t += " - HUOM: katkottu mitalla " + kuitattu_mitta + ", nyt " + mitta;
			}
			return t.trim();
		}

		/** CSS-luokka taulukon riville. */
		public String getRiviluokka() {
			if(saanto_puuttuu){
				return "lk-row lk-row-warn";
			}
			if(isMitta_muuttunut()){
				return "lk-row lk-row-changed";
			}
			return kuitattu ? "lk-row lk-row-done" : "lk-row";
		}
	}

	// ------------------------------------------------------------------
	// Tila
	// ------------------------------------------------------------------

	private List<String> viikkovalintalista;
	/** "2026-48" -> sarjojen id:t */
	private HashMap<String, List<String>> sarjat_viikoittain = new HashMap<String, List<String>>();
	/** sarjan id -> nimi */
	private HashMap<String, String> sarjojen_nimet = new HashMap<String, String>();

	private List<Rivi> rivit = new Vector<Rivi>();
	private String haettu_viikko = "";
	private String virheviesti = "";

	public Listakatkonta() {
		try {
			lataa_tilaussarjat();
		}
		catch(Exception e){
			e.printStackTrace();
			virheviesti = "Tilaussarjojen lataus ep\u00e4onnistui: " + e;
		}
	}

	public String getVirheviesti() {
		return virheviesti;
	}

	public String getHaettu_viikko() {
		return haettu_viikko;
	}

	// ------------------------------------------------------------------
	// Viikot
	// ------------------------------------------------------------------

	private void lataa_tilaussarjat() {
		List<Tietokantaolio> kaikki = TietokantaKasittely.hae_kaikki_oliot_nakymasta(
				TIETOKANTALUOKKA.TILAUSSARJA,
				TietokantaluokatTuotannon_ohjaus.VIEW_TILAUSSARJABYTILAUSSAJAID,
				TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		TreeMap<String, Integer> laskuri = new TreeMap<String, Integer>();
		for(Tietokantaolio sarja: kaikki){
			String vuosi = kentta(sarja, "lukittu_tuotantovuosi");
			String viikko = poista_etunollat(kentta(sarja, "lukittu_tuotantoviikko"));
			if(vuosi.length() != 4 || "".equals(viikko) || KYLLA.equals(kentta(sarja, "tyhjennetty"))){
				continue;
			}
			String arvo = vuosi + "-" + viikko;
			List<String> idt = sarjat_viikoittain.get(arvo);
			if(idt == null){
				idt = new Vector<String>();
				sarjat_viikoittain.put(arvo, idt);
			}
			idt.add(sarja.getFormID());
			sarjojen_nimet.put(sarja.getFormID(), kentta(sarja, "nimi"));

			//lajitteluavain: vuosi + kaksinumeroinen viikko
			String avain = vuosi + "-" + (viikko.length() < 2 ? "0" + viikko : viikko);
			Integer n = laskuri.get(avain);
			laskuri.put(avain, new Integer(n == null ? 1 : n.intValue() + 1));
		}
		viikkovalintalista = new Vector<String>();
		List<String> avaimet = new Vector<String>(laskuri.keySet());
		Collections.reverse(avaimet);
		for(String avain: avaimet){
			String vuosi = avain.substring(0, 4);
			String viikko = poista_etunollat(avain.substring(5));
			int n = laskuri.get(avain).intValue();
			viikkovalintalista.add("vko " + viikko + " / " + vuosi + " (" + n + (n == 1 ? " sarja" : " sarjaa") + ")|" + vuosi + "-" + viikko);
		}
	}

	/** Tuotantoviikot, joille on tilaussarjoja, uusin ensin: "vko 48 / 2026 (3 sarjaa)|2026-48". */
	public List<String> getViikkovalintalista() {
		return viikkovalintalista == null ? new Vector<String>() : viikkovalintalista;
	}

	/** Kuluva viikko valinnan arvon muodossa, jos sille on sarjoja; muuten "". */
	public String getKuluva_viikkovalinta() {
		Calendar cal = Calendar.getInstance(Locale.GERMAN);
		String arvo = cal.get(Calendar.YEAR) + "-" + cal.get(Calendar.WEEK_OF_YEAR);
		return sarjat_viikoittain.containsKey(arvo) ? arvo : "";
	}

	// ------------------------------------------------------------------
	// Haku
	// ------------------------------------------------------------------

	/** Hakee valitun viikon ("2026-48") kaikkien tilaussarjojen kynnyslistat. */
	public void hae_viikko(String valinta) {
		rivit = new Vector<Rivi>();
		virheviesti = "";
		haettu_viikko = valinta == null ? "" : valinta.trim();
		List<String> sarjaidt = sarjat_viikoittain.get(haettu_viikko);
		if(sarjaidt == null || sarjaidt.size() == 0){
			return;
		}
		try {
			List<Tietokantaolio> ovet = Tyolaput_viikko.tayta_ovet_sarjoille(sarjaidt, sarjojen_nimet, null);
			for(Tietokantaolio olio: ovet){
				Ovi2 ovi = (Ovi2) olio;
				Rivi rivi = muodosta_rivi(ovi);
				if(rivi != null){
					rivit.add(rivi);
				}
			}
			lataa_kuittaukset(rivit);
			Collections.sort(rivit, LAJITTELU);
		}
		catch(Exception e){
			e.printStackTrace();
			virheviesti = "Listan haku ep\u00e4onnistui: " + e;
		}
	}

	/** Päivittää nykyisen viikon listan (muiden tekemät kuittaukset ja sarjoitusmuutokset). */
	public void paivita() {
		hae_viikko(haettu_viikko);
	}

	/**
	 * Muodostaa oven listarivin tai palauttaa null, jos ovelle ei katkota listaa:
	 * sisäovet, viennin ovet, SA POA, kynnyksettömät ovet, sähköpielet ja savunpoistoluukut jäävät pois.
	 */
	private Rivi muodosta_rivi(Ovi2 ovi) {
		OVILUOKKA oviluokka = ovi.getOviluokka();
		RAKENNE rakenne = ovi.getRakenne();

		if(OVILUOKKA.SISAOVI.equals(oviluokka)){
			return null;
		}
		//viennin ovet: tunnistus sama kuin Karmitilaus (viennin ovet) -tulosteessa
		if(VIENNIN_OVET.equals(kentta(ovi, "oviluokka"))){
			return null;
		}
		if(RAKENNE.POA_SA.equals(rakenne) || RAKENNE.SAVUNPOISTOLUUKKU.equals(rakenne)){
			return null;
		}
		if(Oviluonti.on_sahkopieli(ovi)){
			return null;
		}
		if(EI_KYNNYSTA.equals(ovi.hae_kynnystieto_kokoonpanolappu())){
			return null;
		}

		Rivi r = new Rivi();
		r.oviid = ovi.getFormID();
		r.tilaussarjaid = kentta(ovi, "tilaussarjaid");
		r.tilaussarja = lisakentta(ovi, "tilaussarja");
		r.tilausnumero = kentta(ovi, "tilausnumero");
		r.rivinumero = (int) ovi.getDokumentin_kentat().get("nro").getDoubleValue();
		r.merkki = kentta(ovi, "merkki");
		r.viivakoodi = kentta(ovi, "viivakoodi");
		r.kpl = (int) Math.round(ovi.getDokumentin_kentat().get("kpl").getDoubleValue());
		r.kynnyksen_pituus = (int) ovi.getDokumentin_kentat().get("kynnyksen_pituus").getDoubleValue();
		r.kynnys = ovi.hae_kynnystieto_kokoonpanolappu(false);
		r.tuote = TUOTE_ALUMIINILISTA;
		r.etureuna = r.kynnyksen_pituus;

		String karmin_tyyppi = kentta(ovi, "karmin_tyyppi");

		if(RAKENNE.KAKSILEHTINEN_POA.equals(rakenne)){
			r.karmityyppi = "2-lehtinen POA";
			r.saanto = "2-lehtinen POA, kulutuslista";
			r.tuote = TUOTE_KULUTUSLISTA;
			r.etureuna = 0;	//2-lehtiseen pelkkä kulutuslista
			r.vahennys = VAHENNYS_2L_POA_KULUTUSLISTA;
		}
		else if(RAKENNE.POA_UA.equals(rakenne)){
			r.karmityyppi = "UA POA -karmi";
			r.saanto = "POA-karmi";
			r.vahennys = VAHENNYS_POA;
		}
		else if(OVILUOKKA.ULKO_OVI.equals(oviluokka)
				&& (RAKENNE.ETURAKENNE.equals(rakenne)
						|| RAKENNE.ETURAKENNE_PALO_OVI.equals(rakenne)
						|| RAKENNE.BASIC_STRUCTURE.equals(rakenne))){
			r.karmityyppi = Liite_karmitilaus_EXCEL.karmityyppi(ovi);
			r.saanto = "Eturakenteen karmi";
			r.vahennys = VAHENNYS_ETURAKENNE;
		}
		else if(karmin_tyyppi.toUpperCase().indexOf("LOWE") > -1){
			r.karmityyppi = Liite_karmitilaus_EXCEL.karmityyppi(ovi);
			r.saanto = "LOWE-karmi";
			r.vahennys = VAHENNYS_LOWE;
		}
		else{
			//karmityyppi, jolle ei ole annettu vähennystä: näytetään listalla ilman mittaa
			r.karmityyppi = OVILUOKKA.PARVEKEOVI.equals(oviluokka)
					? Liite_karmitilaus_poa_excel.poa_karmityyppi(ovi)
					: Liite_karmitilaus_EXCEL.karmityyppi(ovi);
			if("".equals(r.karmityyppi.trim())){
				r.karmityyppi = karmin_tyyppi;
			}
			r.saanto = "Ei s\u00e4\u00e4nt\u00f6\u00e4";
			r.saanto_puuttuu = true;
		}
		r.mitta = r.saanto_puuttuu ? 0 : r.kynnyksen_pituus - r.vahennys;
		return r;
	}

	/** Lajittelu: tilaussarja, tuote, sääntö, pisin mitta ensin, tilausnumero. */
	private static final Comparator<Rivi> LAJITTELU = new Comparator<Rivi>() {
		public int compare(Rivi a, Rivi b) {
			int c = a.tilaussarja.compareToIgnoreCase(b.tilaussarja);
			if(c != 0){ return c; }
			c = a.tuote.compareTo(b.tuote);
			if(c != 0){ return c; }
			c = a.saanto.compareTo(b.saanto);
			if(c != 0){ return c; }
			c = b.mitta - a.mitta;
			if(c != 0){ return c; }
			c = a.tilausnumero.compareTo(b.tilausnumero);
			if(c != 0){ return c; }
			return a.rivinumero - b.rivinumero;
		}
	};

	// ------------------------------------------------------------------
	// Listan näyttö
	// ------------------------------------------------------------------

	/**
	 * Näytettävät rivit.
	 * @param nayta_kuitatut  false = vain avoimet
	 * @param sarjaid         "Kaikki" tai tilaussarjan id
	 */
	public List<Rivi> hae_rivit(boolean nayta_kuitatut, String sarjaid) {
		List<Rivi> tulos = new Vector<Rivi>();
		for(Rivi r: rivit){
			if(!nayta_kuitatut && r.kuitattu && !r.isMitta_muuttunut()){
				continue;
			}
			if(sarjaid != null && !"".equals(sarjaid) && !"Kaikki".equals(sarjaid) && !sarjaid.equals(r.tilaussarjaid)){
				continue;
			}
			tulos.add(r);
		}
		return tulos;
	}

	/** Haetun viikon tilaussarjat, joissa on listoja: "nimi (avoinna 5/12)|id". */
	public List<String> getSarjavalintalista() {
		TreeMap<String, String> nimet = new TreeMap<String, String>();
		HashMap<String, int[]> maarat = new HashMap<String, int[]>();
		for(Rivi r: rivit){
			int[] m = maarat.get(r.tilaussarjaid);
			if(m == null){
				m = new int[2];
				maarat.put(r.tilaussarjaid, m);
				nimet.put(r.tilaussarja.toLowerCase() + "\t" + r.tilaussarjaid, r.tilaussarjaid);
			}
			m[1]++;
			if(!r.kuitattu){
				m[0]++;
			}
		}
		List<String> lista = new Vector<String>();
		for(java.util.Map.Entry<String, String> e: nimet.entrySet()){
			String nimi = e.getKey().substring(0, e.getKey().indexOf("\t"));
			int[] m = maarat.get(e.getValue());
			lista.add(nimi + " (avoinna " + m[0] + "/" + m[1] + ")|" + e.getValue());
		}
		return lista;
	}

	public int getRiveja() {
		return rivit.size();
	}

	public int getAvoimia() {
		int n = 0;
		for(Rivi r: rivit){
			if(!r.kuitattu){
				++n;
			}
		}
		return n;
	}

	/** Avoimien rivien listat kappaleina. */
	public int getAvoimia_kpl() {
		int n = 0;
		for(Rivi r: rivit){
			if(!r.kuitattu){
				n += r.kpl;
			}
		}
		return n;
	}

	public int getSaanto_puuttuu_lkm() {
		int n = 0;
		for(Rivi r: rivit){
			if(r.saanto_puuttuu){
				++n;
			}
		}
		return n;
	}

	// ------------------------------------------------------------------
	// Kuittaus
	// ------------------------------------------------------------------

	/** Kuittaa rivin katkotuksi. Riviä, jolla ei ole mittasääntöä, ei voi kuitata. */
	public void kuittaa(Rivi rivi, String kayttaja) {
		if(rivi == null || rivi.saanto_puuttuu){
			return;
		}
		tallenna_kuittaus(rivi, true, kayttaja);
	}

	/** Peruu rivin kuittauksen. */
	public void peru_kuittaus(Rivi rivi, String kayttaja) {
		if(rivi == null){
			return;
		}
		tallenna_kuittaus(rivi, false, kayttaja);
	}

	private void tallenna_kuittaus(Rivi rivi, boolean kuitattu, String kayttaja) {
		List<Rivi> yksi = new Vector<Rivi>();
		yksi.add(rivi);
		tallenna_kuittaukset(yksi, kuitattu, kayttaja);
	}

	/**
	 * Kuittaa kerralla kaikki annetut avoimet rivit (sivun "Kuittaa näkyvät" / sarjan kuittaus).
	 * Rivit, joilta puuttuu mittasääntö tai jotka on jo kuitattu, ohitetaan.
	 * @return kuitattujen rivien määrä
	 */
	public int kuittaa_rivit(List<Rivi> kuitattavat, String kayttaja) {
		List<Rivi> avoimet = new Vector<Rivi>();
		if(kuitattavat != null){
			for(Rivi r: kuitattavat){
				if(!r.kuitattu && !r.saanto_puuttuu){
					avoimet.add(r);
				}
			}
		}
		if(avoimet.size() == 0){
			return 0;
		}
		return tallenna_kuittaukset(avoimet, true, kayttaja);
	}

	/** Näkyvien rivien joukosta ne, jotka "Kuittaa näkyvät" kuittaisi. */
	public int kuitattavia(List<Rivi> naytettavat) {
		int n = 0;
		if(naytettavat != null){
			for(Rivi r: naytettavat){
				if(!r.kuitattu && !r.saanto_puuttuu){
					++n;
				}
			}
		}
		return n;
	}

	/**
	 * Tallentaa kuittauksen tai sen perumisen annetuille riveille. Näkymä avataan ja
	 * päivitetään kerran koko joukolle.
	 * @return tallennettujen rivien määrä
	 */
	private int tallenna_kuittaukset(List<Rivi> kasiteltavat, boolean kuitattu, String kayttaja) {
		View view = null;
		DateTime dt = null;
		int tallennettu = 0;
		virheviesti = "";
		String nimi = kayttaja == null ? "" : kayttaja;
		try {
			Database db = new Basics().getDatabase();
			view = db.getView(VIEW_BY_OVIID);
			if(view == null){
				virheviesti = "N\u00e4kym\u00e4 " + VIEW_BY_OVIID + " puuttuu tietokannasta.";
				return 0;
			}
			view.refresh();
			Date nyt = new Date();
			String aika = new SimpleDateFormat("d.M.yyyy HH:mm", Locale.GERMAN).format(nyt);
			dt = db.getParent().createDateTime(nyt);

			for(Rivi rivi: kasiteltavat){
				Document doc = null;
				try {
					doc = view.getDocumentByKey(rivi.oviid, true);
					if(doc == null){
						if(!kuitattu){
							rivi.kuitattu = false;
							continue;
						}
						doc = db.createDocument();
						doc.replaceItemValue("Form", FORM);
						doc.replaceItemValue("oviid", rivi.oviid);
					}
					doc.replaceItemValue("tilaussarjaid", rivi.tilaussarjaid);
					doc.replaceItemValue("tilaussarja", rivi.tilaussarja);
					doc.replaceItemValue("tilausnumero", rivi.getTilaus());
					doc.replaceItemValue("tuote", rivi.tuote);
					doc.replaceItemValue("kpl", new Integer(rivi.kpl));
					if(kuitattu){
						doc.replaceItemValue("kuitattu", KYLLA);
						doc.replaceItemValue("kuittaaja", nimi);
						doc.replaceItemValue("kuittausaika", dt);
						doc.replaceItemValue("kuittausaika_teksti", aika);
						doc.replaceItemValue("mitta", new Integer(rivi.mitta));
						doc.replaceItemValue("etureuna", new Integer(rivi.etureuna));
					}
					else{
						doc.replaceItemValue("kuitattu", "");
						doc.replaceItemValue("peruttu", nimi + " " + aika);
					}
					doc.save(true, false);

					rivi.kuitattu = kuitattu;
					rivi.kuittaaja = kuitattu ? nimi : "";
					rivi.kuittausaika = kuitattu ? aika : "";
					rivi.kuitattu_mitta = kuitattu ? rivi.mitta : 0;
					++tallennettu;
				}
				finally {
					kierrata(doc);
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
			virheviesti = "Kuittauksen tallennus ep\u00e4onnistui (" + tallennettu + " rivi\u00e4 tallennettu): " + e;
		}
		finally {
			kierrata(dt);
			kierrata(view);
		}
		return tallennettu;
	}

	/** Lukee rivien kuittaustilan kuittausdokumenteista. */
	private void lataa_kuittaukset(List<Rivi> rivit) {
		View view = null;
		try {
			Database db = new Basics().getDatabase();
			view = db.getView(VIEW_BY_OVIID);
			if(view == null){
				virheviesti = "N\u00e4kym\u00e4 " + VIEW_BY_OVIID + " puuttuu tietokannasta - kuittauksia ei voi lukea eik\u00e4 tallentaa.";
				return;
			}
			view.refresh();
			for(Rivi r: rivit){
				Document doc = view.getDocumentByKey(r.oviid, true);
				if(doc == null){
					continue;
				}
				try {
					if(KYLLA.equals(doc.getItemValueString("kuitattu"))){
						r.kuitattu = true;
						r.kuittaaja = doc.getItemValueString("kuittaaja");
						r.kuittausaika = doc.getItemValueString("kuittausaika_teksti");
						r.kuitattu_mitta = doc.getItemValueInteger("mitta");
					}
				}
				finally {
					kierrata(doc);
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
			virheviesti = "Kuittausten luku ep\u00e4onnistui: " + e;
		}
		finally {
			kierrata(view);
		}
	}

	// ------------------------------------------------------------------
	// Apumetodit
	// ------------------------------------------------------------------

	private static void kierrata(lotus.domino.Base olio) {
		if(olio != null){
			try {
				olio.recycle();
			}
			catch(Exception e){
				// ei merkitystä
			}
		}
	}

	private static String kentta(Tietokantaolio olio, String nimi) {
		Dokumentin_kentta k = olio.getDokumentin_kentat().get(nimi);
		if(k == null || k.getStringValue() == null){
			return "";
		}
		return k.getStringValue().trim();
	}

	private static String lisakentta(Tietokantaolio olio, String nimi) {
		Dokumentin_kentta k = olio.getDokumenttiin_kuulumattomat_kentat().get(nimi);
		if(k == null || k.getStringValue() == null){
			return "";
		}
		return k.getStringValue().trim();
	}

	private static String poista_etunollat(String viikko) {
		try {
			return Integer.toString(Integer.parseInt(viikko));
		}
		catch(Exception e){
			return viikko;
		}
	}
}