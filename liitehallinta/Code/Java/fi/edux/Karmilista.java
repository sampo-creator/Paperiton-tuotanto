package fi.edux;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Calendar;
import java.util.TreeMap;
import java.util.Vector;
import java.util.Map;

import lotus.domino.Database;
import lotus.domino.DateTime;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;

import testipackage.Ovi2;
import testipackage.Oviluonti;

import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Basics;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.Tietokantaolio;

/**
 * Karmi- ja kynnyslista katkontaan ja höylälle - Karmilista.xsp-sivun bean.
 *
 * Korvaa paperilistan, joka on tehty käsin kopioimalla karmitilauksen Excelin
 * Kynnykset-välilehdeltä (Liite_karmitilaus_EXCEL). Lista lasketaan aina suoraan
 * valitun tuotantoviikon tilaussarjojen ovista, joten uusi sarjoitus näkyy heti.
 *
 * Samanlaiset karmit (karmityyppi + karmisyvyys + kynnys, pikasalvalliset erikseen) näytetään
 * yhdellä rivillä kappalemäärineen ja kynnysten mittoineen; rivin painamalla aukeavat ovirivit.
 * Ovelle valittu pikasalpa näytetään rivillä.
 * Mukana ovat ovet, joilla on kynnys (ei "Kynnys: EI KYNNYSTÄ") eikä ovi ole sähköpieli
 * (sama rajaus kuin karmitilauksen Kynnykset-välilehdellä).
 *
 * Kuittaus tehdään työvaiheittain (esim. Katkonta, Höylä): sama rivi kuitataan erikseen
 * kussakin vaiheessa. Kuittaukset tallennetaan tähän tietokantaan omina dokumentteinaan:
 *   Form = "Karmilista", kentät avain (oviid|vaihe), oviid, vaihe, tilaussarjaid, tilaussarja,
 *   tilausnumero, kpl, karmisyvyys, kynnyksen_mitta, kuitattu ("Kyllä"/""), kuittaaja,
 *   kuittausaika, kuittausaika_teksti, peruttu
 * Kuittaukset haetaan db.search-haulla viikon tilaussarjojen id:illä, joten erillistä
 * näkymää ei tarvita.
 *
 * Itsenäinen luokka: ei muuta olemassa olevia luokkia.
 * Ovien lataukseen käytetään Tyolaput_viikko.tayta_ovet_sarjoille-metodia ja
 * karmityypin nimeen Liite_karmitilaus_EXCEL.karmityyppi-metodia.
 *
 * faces-config.xml: managed bean "Karmilista", luokka fi.edux.Karmilista, scope view.
 */
public class Karmilista implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * Työvaiheet, joille listan voi kuitata. Aluksi käytössä on vain yksi yhteinen kuittaus.
	 * Erilliset kuittaukset saa käyttöön lisäämällä vaiheet, esim. { "Katkonta", "Höylä" }:
	 * sivulle tulee silloin työvaihevalinta automaattisesti. Huom: vaiheen nimi tallentuu
	 * kuittausdokumenttiin, joten nimen vaihtaminen myöhemmin "unohtaa" vanhat kuittaukset.
	 */
	public static final String[] TYOVAIHEET = { "Valmis" };

	/** Oletuksena näytetään vain tilaussarjat, joiden nimi alkaa tällä. */
	public static final String SARJAN_ETULIITE = "HDF";

	private static final String FORM = "Karmilista";
	private static final String KYLLA = "Kyll\u00e4";
	private static final String EI_KYNNYSTA = "Kynnys: EI KYNNYST\u00c4";

	// ------------------------------------------------------------------
	// Rivi ja ryhmä
	// ------------------------------------------------------------------

	/** Yksi ovirivi. Pelkkiä perustyyppejä, jotta viewScope pysyy kevyenä. */
	public static class Rivi implements Serializable {
		private static final long serialVersionUID = 1L;

		private String oviid = "";
		private String tilaussarjaid = "";
		private String tilaussarja = "";
		private String tilausnumero = "";
		private int rivinumero;
		private String merkki = "";
		private String karmityyppi = "";
		private double karmisyvyys;
		private String kynnys = "";
		private int kynnyksen_mitta;
		/** Pikasalvan nimi (esim. "DF3000 pikasalpa"), "" jos ovella ei ole pikasalpaa. */
		private String pikasalpa = "";
		private int kpl;
		/** vaihe -> kuittaustieto ("kuittaaja aika"); avain puuttuu = ei kuitattu */
		private HashMap<String, String> kuittaukset = new HashMap<String, String>();

		public String getOviid() { return oviid; }
		public String getTilaussarjaid() { return tilaussarjaid; }
		public String getTilaussarja() { return tilaussarja; }
		public String getTilausnumero() { return tilausnumero; }
		public int getRivinumero() { return rivinumero; }
		public String getTilaus() { return tilausnumero + " / " + rivinumero; }
		public String getMerkki() { return merkki; }
		public String getKarmityyppi() { return karmityyppi; }
		public String getKarmisyvyys_teksti() { return muotoile(karmisyvyys); }
		public String getKynnys() { return kynnys; }
		public int getKynnyksen_mitta() { return kynnyksen_mitta; }
		public int getKpl() { return kpl; }
		public String getPikasalpa() { return pikasalpa; }
		public boolean isOn_pikasalpa() { return !"".equals(pikasalpa); }

		public boolean onKuitattu(String vaihe) {
			return kuittaukset.containsKey(vaihe);
		}

		/** Kuittaustieto valitulle vaiheelle, esim. "Markku 7.12.2026 10:15". */
		public String kuittaustieto(String vaihe) {
			String t = kuittaukset.get(vaihe);
			return t == null ? "" : t;
		}

		/** Muiden vaiheiden kuittaukset lyhyesti, esim. "Katkonta \u2713". */
		public String muut_vaiheet(String vaihe) {
			String t = "";
			for(String v: TYOVAIHEET){
				if(!v.equals(vaihe) && kuittaukset.containsKey(v)){
					t += ("".equals(t) ? "" : ", ") + v + " \u2713";
				}
			}
			return t;
		}

		public String riviluokka(String vaihe) {
			return onKuitattu(vaihe) ? "km-row km-row-done" : "km-row";
		}
	}

	/** Karmityyppi + karmisyvyys + kynnys -ryhmä. */
	public static class Ryhma implements Serializable {
		private static final long serialVersionUID = 1L;

		private String avain = "";
		private String karmityyppi = "";
		private double karmisyvyys;
		private String kynnys = "";
		private boolean pikasalpa;
		/** true = ryhmässä on vain yksi kynnyksen mitta (näkymä "jokainen mitta omalle rivilleen"). */
		private boolean mitoittain;
		private List<Rivi> rivit = new Vector<Rivi>();

		public String getAvain() { return avain; }
		public String getKarmityyppi() { return karmityyppi; }
		public String getKarmisyvyys_teksti() { return muotoile(karmisyvyys); }
		public String getKynnys() { return kynnys; }
		public List<Rivi> getRivit() { return rivit; }
		public boolean isPikasalpa() { return pikasalpa; }
		public boolean isMitoittain() { return mitoittain; }

		/** Ryhmän kynnyksen mitta, kun jokainen mitta on omalla rivillään; "?" jos mitta puuttuu (0). */
		public String getMitta_teksti() {
			if(rivit.size() == 0 || rivit.get(0).kynnyksen_mitta <= 0){
				return "?";
			}
			return Integer.toString(rivit.get(0).kynnyksen_mitta);
		}

		/** Ryhmän tunniste sivun avaa/sulje-toimintoa varten (pelkkiä kirjaimia ja numeroita). */
		public String getTunniste() {
			return "kmg" + Integer.toHexString(avain.hashCode());
		}

		/** Pikasalpojen nimet ryhmän riveiltä, esim. "DF3000 pikasalpa". */
		public String getPikasalpa_teksti() {
			String t = "";
			for(Rivi r: rivit){
				if(r.isOn_pikasalpa() && t.indexOf(r.pikasalpa) < 0){
					t += ("".equals(t) ? "" : ", ") + r.pikasalpa;
				}
			}
			return t;
		}

		/**
		 * Kynnysten mitat kappalemäärineen, pisin ensin: ["3 \u00d7 990", "1 \u00d7 970"].
		 * Valmiiksi kuitatut rivit mukana vain, jos ne näytetään listalla.
		 */
		public List<String> getMitat() {
			TreeMap<Integer, Integer> maarat = new TreeMap<Integer, Integer>(Collections.reverseOrder());
			for(Rivi r: rivit){
				Integer n = maarat.get(new Integer(r.kynnyksen_mitta));
				maarat.put(new Integer(r.kynnyksen_mitta), new Integer((n == null ? 0 : n.intValue()) + r.kpl));
			}
			List<String> l = new Vector<String>();
			for(Map.Entry<Integer, Integer> e: maarat.entrySet()){
				l.add(e.getValue() + " \u00d7 " + (e.getKey().intValue() > 0 ? e.getKey().toString() : "?"));
			}
			return l;
		}

		public int getKpl() {
			int n = 0;
			for(Rivi r: rivit){
				n += r.kpl;
			}
			return n;
		}

		public int avoimia_kpl(String vaihe) {
			int n = 0;
			for(Rivi r: rivit){
				if(!r.onKuitattu(vaihe)){
					n += r.kpl;
				}
			}
			return n;
		}

		public boolean onValmis(String vaihe) {
			for(Rivi r: rivit){
				if(!r.onKuitattu(vaihe)){
					return false;
				}
			}
			return rivit.size() > 0;
		}
	}

	// ------------------------------------------------------------------
	// Tila
	// ------------------------------------------------------------------

	private List<String> viikkovalintalista;
	/** "2026-50" -> sarjojen id:t */
	private HashMap<String, List<String>> sarjat_viikoittain = new HashMap<String, List<String>>();
	/** sarjan id -> nimi */
	private HashMap<String, String> sarjojen_nimet = new HashMap<String, String>();

	private List<Rivi> rivit = new Vector<Rivi>();
	/** oviid|vaihe -> kuittausdokumentin UNID */
	private HashMap<String, String> kuittausdokumentit = new HashMap<String, String>();
	private String haettu_viikko = "";
	private boolean haettu_vain_hdf = true;
	private String virheviesti = "";

	public Karmilista() {
		try {
			lataa_tilaussarjat();
		}
		catch(Exception e){
			e.printStackTrace();
			virheviesti = "Tilaussarjojen lataus ep\u00e4onnistui: " + e;
		}
	}

	public String getVirheviesti() { return virheviesti; }
	public String getHaettu_viikko() { return haettu_viikko; }

	/** true, jos työvaiheita on useampi kuin yksi (sivulla näytetään silloin vaihevalinta). */
	public boolean isUseita_vaiheita() {
		return TYOVAIHEET.length > 1;
	}

	public List<String> getTyovaiheet() {
		List<String> l = new Vector<String>();
		for(String v: TYOVAIHEET){
			l.add(v);
		}
		return l;
	}

	/** Palauttaa annetun vaiheen, jos se on sallittu, muuten ensimmäisen vaiheen. */
	public String tarkista_vaihe(Object vaihe) {
		String v = vaihe == null ? "" : vaihe.toString().trim();
		for(String sallittu: TYOVAIHEET){
			if(sallittu.equalsIgnoreCase(v)){
				return sallittu;
			}
		}
		return TYOVAIHEET[0];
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

	/** Tuotantoviikot, joille on tilaussarjoja, uusin ensin: "vko 50 / 2026 (6 sarjaa)|2026-50". */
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

	/**
	 * Hakee valitun viikon ("2026-50") karmit ja kynnykset.
	 * @param vain_hdf  true = vain sarjat, joiden nimi alkaa "HDF"
	 */
	public void hae_viikko(String valinta, boolean vain_hdf) {
		rivit = new Vector<Rivi>();
		kuittausdokumentit = new HashMap<String, String>();
		virheviesti = "";
		haettu_viikko = valinta == null ? "" : valinta.trim();
		haettu_vain_hdf = vain_hdf;
		List<String> kaikki_sarjat = sarjat_viikoittain.get(haettu_viikko);
		if(kaikki_sarjat == null || kaikki_sarjat.size() == 0){
			return;
		}
		List<String> sarjaidt = new Vector<String>();
		for(String id: kaikki_sarjat){
			String nimi = sarjojen_nimet.get(id);
			if(!vain_hdf || (nimi != null && nimi.trim().toUpperCase().startsWith(SARJAN_ETULIITE))){
				sarjaidt.add(id);
			}
		}
		if(sarjaidt.size() == 0){
			return;
		}
		try {
			List<Tietokantaolio> ovet = Tyolaput_viikko.tayta_ovet_sarjoille(sarjaidt, sarjojen_nimet, null);
			for(Tietokantaolio olio: ovet){
				Rivi rivi = muodosta_rivi((Ovi2) olio);
				if(rivi != null){
					rivit.add(rivi);
				}
			}
			lataa_kuittaukset(sarjaidt);
		}
		catch(Exception e){
			e.printStackTrace();
			virheviesti = "Listan haku ep\u00e4onnistui: " + e;
		}
	}

	/** Päivittää nykyisen listan (muiden tekemät kuittaukset ja sarjoitusmuutokset). */
	public void paivita() {
		hae_viikko(haettu_viikko, haettu_vain_hdf);
	}

	/** Muodostaa oven rivin tai palauttaa null, jos ovella ei ole kynnystä tai se on sähköpieli. */
	private Rivi muodosta_rivi(Ovi2 ovi) {
		if(EI_KYNNYSTA.equals(ovi.hae_kynnystieto_kokoonpanolappu())){
			return null;
		}
		if(Oviluonti.on_sahkopieli(ovi)){
			return null;
		}
		Rivi r = new Rivi();
		r.oviid = ovi.getFormID();
		r.tilaussarjaid = kentta(ovi, "tilaussarjaid");
		r.tilaussarja = sarjojen_nimet.get(r.tilaussarjaid) == null ? lisakentta(ovi, "tilaussarja") : sarjojen_nimet.get(r.tilaussarjaid);
		r.tilausnumero = kentta(ovi, "tilausnumero");
		r.rivinumero = (int) luku(ovi.getDokumentin_kentat().get("nro"));
		r.merkki = kentta(ovi, "merkki");
		r.kpl = (int) Math.round(luku(ovi.getDokumentin_kentat().get("kpl")));
		r.karmityyppi = Liite_karmitilaus_EXCEL.karmityyppi(ovi).trim();
		if("".equals(r.karmityyppi)){
			r.karmityyppi = kentta(ovi, "karmin_tyyppi");
		}
		r.karmisyvyys = luku(ovi.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys"));
		r.kynnys = ovi.hae_kynnystieto_kokoonpanolappu(false);
		r.kynnyksen_mitta = (int) luku(ovi.getDokumentin_kentat().get("kynnyksen_pituus"));
		r.pikasalpa = pikasalpa(ovi);
		return r;
	}

	// ------------------------------------------------------------------
	// Listan näyttö
	// ------------------------------------------------------------------

	/**
	 * Näytettävät ryhmät.
	 * @param vaihe           valittu työvaihe
	 * @param nayta_kuitatut  false = vain rivit, joita ei ole kuitattu valitussa vaiheessa
	 * @param sarjaid         "Kaikki" tai tilaussarjan id
	 */
	public List<Ryhma> hae_ryhmat(String vaihe, boolean nayta_kuitatut, String sarjaid) {
		return hae_ryhmat(vaihe, nayta_kuitatut, sarjaid, false);
	}

	/**
	 * Näytettävät ryhmät.
	 * @param mitoittain  true = jokainen kynnyksen mitta omalle rivilleen,
	 *                    false = samanlaiset karmit yhdelle riville kaikkine mittoineen
	 */
	public List<Ryhma> hae_ryhmat(String vaihe, boolean nayta_kuitatut, String sarjaid, boolean mitoittain) {
		LinkedHashMap<String, Ryhma> ryhmat = new LinkedHashMap<String, Ryhma>();
		List<Rivi> lajitellut = new Vector<Rivi>(rivit);
		Collections.sort(lajitellut, LAJITTELU);
		for(Rivi r: lajitellut){
			if(!nayta_kuitatut && r.onKuitattu(vaihe)){
				continue;
			}
			if(sarjaid != null && !"".equals(sarjaid) && !"Kaikki".equals(sarjaid) && !sarjaid.equals(r.tilaussarjaid)){
				continue;
			}
			//samanlaiset karmit: karmityyppi, syvyys, kynnys ja onko pikasalpaa (pikasalvalliset omaksi rivikseen)
			String avain = r.karmityyppi + "|" + muotoile(r.karmisyvyys) + "|" + r.kynnys + "|" + r.isOn_pikasalpa();
			if(mitoittain){
				avain += "|" + r.kynnyksen_mitta;
			}
			Ryhma g = ryhmat.get(avain);
			if(g == null){
				g = new Ryhma();
				g.avain = avain;
				g.karmityyppi = r.karmityyppi;
				g.karmisyvyys = r.karmisyvyys;
				g.kynnys = r.kynnys;
				g.pikasalpa = r.isOn_pikasalpa();
				g.mitoittain = mitoittain;
				ryhmat.put(avain, g);
			}
			g.rivit.add(r);
		}
		return new Vector<Ryhma>(ryhmat.values());
	}

	/** Haetun viikon tilaussarjat: "HDF 51 sarja 3 (avoinna 4/9)|id". */
	public List<String> sarjavalintalista(String vaihe) {
		TreeMap<String, String> nimet = new TreeMap<String, String>(LUONNOLLINEN);
		HashMap<String, int[]> maarat = new HashMap<String, int[]>();
		for(Rivi r: rivit){
			int[] m = maarat.get(r.tilaussarjaid);
			if(m == null){
				m = new int[2];
				maarat.put(r.tilaussarjaid, m);
				nimet.put(r.tilaussarja + "\t" + r.tilaussarjaid, r.tilaussarjaid);
			}
			m[1]++;
			if(!r.onKuitattu(vaihe)){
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

	public int avoimia(String vaihe) {
		int n = 0;
		for(Rivi r: rivit){
			if(!r.onKuitattu(vaihe)){
				++n;
			}
		}
		return n;
	}

	public int avoimia_kpl(String vaihe) {
		int n = 0;
		for(Rivi r: rivit){
			if(!r.onKuitattu(vaihe)){
				n += r.kpl;
			}
		}
		return n;
	}

	// ------------------------------------------------------------------
	// Kuittaus
	// ------------------------------------------------------------------

	/** Kuittaa yhden rivin valmiiksi valitussa vaiheessa. */
	public void kuittaa(Rivi rivi, String vaihe, String kayttaja) {
		if(rivi == null){
			return;
		}
		List<Rivi> yksi = new Vector<Rivi>();
		yksi.add(rivi);
		tallenna_kuittaukset(yksi, tarkista_vaihe(vaihe), true, kayttaja);
	}

	/** Peruu rivin kuittauksen valitussa vaiheessa. */
	public void peru_kuittaus(Rivi rivi, String vaihe, String kayttaja) {
		if(rivi == null){
			return;
		}
		List<Rivi> yksi = new Vector<Rivi>();
		yksi.add(rivi);
		tallenna_kuittaukset(yksi, tarkista_vaihe(vaihe), false, kayttaja);
	}

	/** Kuittaa ryhmän kaikki avoimet rivit. @return kuitattujen rivien määrä */
	public int kuittaa_ryhma(Ryhma ryhma, String vaihe, String kayttaja) {
		if(ryhma == null){
			return 0;
		}
		return kuittaa_rivit(ryhma.rivit, vaihe, kayttaja);
	}

	/** Kuittaa annetut avoimet rivit. @return kuitattujen rivien määrä */
	public int kuittaa_rivit(List<Rivi> kuitattavat, String vaihe, String kayttaja) {
		String v = tarkista_vaihe(vaihe);
		List<Rivi> avoimet = new Vector<Rivi>();
		if(kuitattavat != null){
			for(Rivi r: kuitattavat){
				if(!r.onKuitattu(v)){
					avoimet.add(r);
				}
			}
		}
		if(avoimet.size() == 0){
			return 0;
		}
		return tallenna_kuittaukset(avoimet, v, true, kayttaja);
	}

	private int tallenna_kuittaukset(List<Rivi> kasiteltavat, String vaihe, boolean kuitattu, String kayttaja) {
		DateTime dt = null;
		int tallennettu = 0;
		virheviesti = "";
		String nimi = kayttaja == null ? "" : kayttaja;
		try {
			Database db = new Basics().getDatabase();
			Date nyt = new Date();
			String aika = new SimpleDateFormat("d.M.yyyy HH:mm", Locale.GERMAN).format(nyt);
			dt = db.getParent().createDateTime(nyt);

			for(Rivi rivi: kasiteltavat){
				String avain = rivi.oviid + "|" + vaihe;
				Document doc = null;
				try {
					String unid = kuittausdokumentit.get(avain);
					if(unid != null){
						try {
							doc = db.getDocumentByUNID(unid);
						}
						catch(Exception e){
							doc = null;	//poistettu välillä
						}
					}
					if(doc == null){
						if(!kuitattu){
							rivi.kuittaukset.remove(vaihe);
							continue;
						}
						doc = db.createDocument();
						doc.replaceItemValue("Form", FORM);
						doc.replaceItemValue("avain", avain);
						doc.replaceItemValue("oviid", rivi.oviid);
						doc.replaceItemValue("vaihe", vaihe);
					}
					doc.replaceItemValue("tilaussarjaid", rivi.tilaussarjaid);
					doc.replaceItemValue("tilaussarja", rivi.tilaussarja);
					doc.replaceItemValue("tilausnumero", rivi.getTilaus());
					doc.replaceItemValue("kpl", new Integer(rivi.kpl));
					doc.replaceItemValue("karmityyppi", rivi.karmityyppi);
					doc.replaceItemValue("karmisyvyys", new Double(rivi.karmisyvyys));
					doc.replaceItemValue("kynnyksen_mitta", new Integer(rivi.kynnyksen_mitta));
					if(kuitattu){
						doc.replaceItemValue("kuitattu", KYLLA);
						doc.replaceItemValue("kuittaaja", nimi);
						doc.replaceItemValue("kuittausaika", dt);
						doc.replaceItemValue("kuittausaika_teksti", aika);
					}
					else{
						doc.replaceItemValue("kuitattu", "");
						doc.replaceItemValue("peruttu", nimi + " " + aika);
					}
					doc.save(true, false);
					kuittausdokumentit.put(avain, doc.getUniversalID());

					if(kuitattu){
						rivi.kuittaukset.put(vaihe, (nimi + " " + aika).trim());
					}
					else{
						rivi.kuittaukset.remove(vaihe);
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
			virheviesti = "Kuittauksen tallennus ep\u00e4onnistui (" + tallennettu + " rivi\u00e4 tallennettu): " + e;
		}
		finally {
			kierrata(dt);
		}
		return tallennettu;
	}

	/** Lukee viikon sarjojen kuittausdokumentit ja merkitsee rivit. */
	private void lataa_kuittaukset(List<String> sarjaidt) {
		DocumentCollection dc = null;
		try {
			Database db = new Basics().getDatabase();
			StringBuilder kaava = new StringBuilder("Form = \"" + FORM + "\" & @IsMember(tilaussarjaid; ");
			for(int i = 0; i < sarjaidt.size(); ++i){
				if(i > 0){
					kaava.append(":");
				}
				kaava.append("\"").append(sarjaidt.get(i).replace("\"", "")).append("\"");
			}
			kaava.append(")");
			dc = db.search(kaava.toString(), null, 0);

			HashMap<String, Rivi> rivitByOviid = new HashMap<String, Rivi>();
			for(Rivi r: rivit){
				rivitByOviid.put(r.oviid, r);
			}
			Document doc = dc.getFirstDocument();
			while(doc != null){
				Document seuraava = dc.getNextDocument(doc);
				try {
					String oviid = doc.getItemValueString("oviid");
					String vaihe = doc.getItemValueString("vaihe");
					kuittausdokumentit.put(oviid + "|" + vaihe, doc.getUniversalID());
					Rivi r = rivitByOviid.get(oviid);
					if(r != null && KYLLA.equals(doc.getItemValueString("kuitattu"))){
						r.kuittaukset.put(vaihe, (doc.getItemValueString("kuittaaja") + " " + doc.getItemValueString("kuittausaika_teksti")).trim());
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
			virheviesti = "Kuittausten luku ep\u00e4onnistui: " + e;
		}
		finally {
			kierrata(dc);
		}
	}

	// ------------------------------------------------------------------
	// Lajittelu ja apumetodit
	// ------------------------------------------------------------------

	/** Karmityyppi, syvin karmi ensin, kynnys, tilaussarja, tilausnumero, rivi. */
	private static final Comparator<Rivi> LAJITTELU = new Comparator<Rivi>() {
		public int compare(Rivi a, Rivi b) {
			int c = a.karmityyppi.compareToIgnoreCase(b.karmityyppi);
			if(c != 0){ return c; }
			c = Double.compare(b.karmisyvyys, a.karmisyvyys);
			if(c != 0){ return c; }
			c = a.kynnys.compareToIgnoreCase(b.kynnys);
			if(c != 0){ return c; }
			c = (a.isOn_pikasalpa() ? 1 : 0) - (b.isOn_pikasalpa() ? 1 : 0);
			if(c != 0){ return c; }
			c = b.kynnyksen_mitta - a.kynnyksen_mitta;	//pisin mitta ensin
			if(c != 0){ return c; }
			c = LUONNOLLINEN.compare(a.tilaussarja, b.tilaussarja);
			if(c != 0){ return c; }
			c = a.tilausnumero.compareTo(b.tilausnumero);
			if(c != 0){ return c; }
			return a.rivinumero - b.rivinumero;
		}
	};

	/** Vertailu, jossa luvut verrataan lukuina: "sarja 3" ennen "sarja 11". */
	private static final Comparator<String> LUONNOLLINEN = new LuonnollinenJarjestys();

	private static class LuonnollinenJarjestys implements Comparator<String>, Serializable {
		private static final long serialVersionUID = 1L;
		public int compare(String a, String b) {
			String x = a == null ? "" : a.toLowerCase();
			String y = b == null ? "" : b.toLowerCase();
			int i = 0, j = 0;
			while(i < x.length() && j < y.length()){
				char cx = x.charAt(i), cy = y.charAt(j);
				if(Character.isDigit(cx) && Character.isDigit(cy)){
					int i2 = i, j2 = j;
					while(i2 < x.length() && Character.isDigit(x.charAt(i2))){ ++i2; }
					while(j2 < y.length() && Character.isDigit(y.charAt(j2))){ ++j2; }
					long nx = Long.parseLong(x.substring(i, Math.min(i2, i + 18)));
					long ny = Long.parseLong(y.substring(j, Math.min(j2, j + 18)));
					if(nx != ny){
						return nx < ny ? -1 : 1;
					}
					i = i2;
					j = j2;
				}
				else {
					if(cx != cy){
						return cx - cy;
					}
					++i;
					++j;
				}
			}
			return (x.length() - i) - (y.length() - j);
		}
	}

	/**
	 * Pikasalvan nimi, jos ovelle on valittu pikasalpa, muuten "".
	 * Tunnistus: DF3000-pikasalvan valintaid:t (sama kuin karmitilauksessa ja levyluettelossa)
	 * tai lisävarusteen nimessä sana "pikasalpa".
	 */
	private static String pikasalpa(Ovi2 ovi) {
		try {
			List<Tietokantaolio> lisavarusteet = ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE);
			if(lisavarusteet != null){
				for(Tietokantaolio lv: lisavarusteet){
					String nimi = lisakentta(lv, "valinta");
					if(nimi.toLowerCase().indexOf("pikasalpa") > -1){
						return nimi;
					}
				}
			}
			if(Liite_karmitilaus_EXCEL.on_df3000_pikasalpa(ovi)){
				return "DF3000 pikasalpa";
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return "";
	}

	static String muotoile(double luku) {
		if(Math.abs(luku - Math.round(luku)) < 0.05){
			return Long.toString(Math.round(luku));
		}
		return Double.toString(Math.round(luku * 10) / 10.0).replace('.', ',');
	}

	private static double luku(Dokumentin_kentta k) {
		if(k == null){
			return 0;
		}
		try {
			return k.getDoubleValue();
		}
		catch(Exception e){
			return 0;
		}
	}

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
