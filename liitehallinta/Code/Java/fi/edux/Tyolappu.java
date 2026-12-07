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
import lotus.domino.DocumentCollection;

import testipackage.ENUMS;
import testipackage.Ovi2;

import com.lowagie.text.Font;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPRow;
import com.lowagie.text.pdf.PdfPTable;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Basics;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.Tietokantaolio;

/**
 * Paperiton työlappu tabletille - Tyolappu.xsp-sivun bean.
 *
 * Korvaa paperisen kokoonpanoluettelon kokoonpanossa. Sivulla on kaksi näkymää:
 *  1) Jono: valitun tuotantoviikon ovet tilaussarjoittain. Rivin voi kuitata valmiiksi
 *     yksi kerrallaan tai koko sarjan kerralla. Oven voi avata myös viivakoodilla.
 *  2) Työlappu: yhden oven tiedot isolla tekstillä, värit, lisätiedot ja kuittaus.
 *
 * Oven tiedot ovat samat kuin kokoonpanoluettelon PDF:ssä: ne luetaan
 * Liite_kokoonpanoluettelo_PDF.kokoonpanotiedot_taulukko()-metodista, joten paperi ja
 * tabletti näyttävät aina samaa. Taulukon lihavoidut solut ovat otsikoita (Karmit, Helat ...).
 *
 * Kuittaukset tallennetaan tähän tietokantaan omina dokumentteinaan:
 *   Form = "Tyolappu", kentät avain (oviid|vaihe), oviid, vaihe, tilaussarjaid, tilaussarja,
 *   tilausnumero, merkki, kpl, kuitattu ("Kyllä"/""), kuittaaja, kuittausaika,
 *   kuittausaika_teksti, peruttu
 *
 * Värit: värilaatta näytetään, jos värille on Asetus-dokumentti, jonka Avain on
 * "vari_" + väriteksti pienillä kirjaimilla, välit ja muut merkit alaviivoiksi,
 * esim. RAL 7016 -> vari_ral_7016, TEKNOS T1504 -> vari_teknos_t1504, Arvo = #383E42.
 * Puuttuvan värin avain näkyy sivulla, joten listaa on helppo täydentää.
 *
 * faces-config.xml: managed bean "Tyolappu", luokka fi.edux.Tyolappu, scope view.
 */
public class Tyolappu implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * Työpisteet, joille sivua käytetään. Aluksi vain Kokoonpano. Uusi työpiste lisätään
	 * tähän, ja sivun voi avata sille osoitteella Tyolappu.xsp?vaihe=Heloitus.
	 * Vaiheen nimi tallentuu kuittausdokumenttiin, joten nimeä ei kannata vaihtaa myöhemmin.
	 */
	public static final String[] TYOVAIHEET = { "Kokoonpano" };

	private static final String FORM = "Tyolappu";
	private static final String KYLLA = "Kyllä";
	private static final long LASIRAKENTEET_VALIMUISTI_MS = 10L * 60 * 1000;

	// Lasirakennetiedot ovat isoja näkymähakuja, joten ne pidetään muistissa (ei viewScopessa).
	private static List<Tietokantaolio> lasirakenteet_uudet = null;
	private static List<Tietokantaolio> lasirakenteet_vanhat = null;
	private static long lasirakenteet_luettu = 0;

	// ------------------------------------------------------------------
	// Rivi, kohta, osio ja oven tiedot
	// ------------------------------------------------------------------

	/** Yksi jonon rivi (ovi). Pelkkiä perustyyppejä, jotta viewScope pysyy kevyenä. */
	public static class Rivi implements Serializable {
		private static final long serialVersionUID = 1L;

		private String oviid = "";
		private String tilaussarjaid = "";
		private String tilaussarja = "";
		private String tilausnumero = "";
		private int rivinumero;
		private String merkki = "";
		private String ovimalli = "";
		private String koko = "";
		private String katisyys = "";
		private int kpl;
		private String viivakoodi = "";
		/** vaihe -> kuittaustieto ("kuittaaja aika"); avain puuttuu = ei kuitattu */
		private HashMap<String, String> kuittaukset = new HashMap<String, String>();

		public String getOviid() { return oviid; }
		public String getTilaussarjaid() { return tilaussarjaid; }
		public String getTilaussarja() { return tilaussarja; }
		public String getTilausnumero() { return tilausnumero; }
		public int getRivinumero() { return rivinumero; }
		public String getTilaus() { return tilausnumero + " / " + rivinumero; }
		public String getMerkki() { return merkki; }
		public String getOvimalli() { return ovimalli; }
		public String getKoko() { return koko; }
		public String getKatisyys() { return katisyys; }
		public int getKpl() { return kpl; }
		public String getViivakoodi() { return viivakoodi; }

		/** Nykyisen kokoonpanoluettelon PDF tälle ovelle (varalla). */
		public String getPdf_osoite() {
			try {
				return "kokoonpanolapun_tulostus_viivakoodilla.xsp?viivakoodi=" + java.net.URLEncoder.encode(viivakoodi, "UTF-8");
			}
			catch(Exception e){
				return "kokoonpanolapun_tulostus_viivakoodilla.xsp?viivakoodi=" + viivakoodi;
			}
		}

		public boolean onKuitattu(String vaihe) {
			return kuittaukset.containsKey(vaihe);
		}

		public String kuittaustieto(String vaihe) {
			String t = kuittaukset.get(vaihe);
			return t == null ? "" : t;
		}

		public String riviluokka(String vaihe) {
			return onKuitattu(vaihe) ? "tl-row tl-row-done" : "tl-row";
		}
	}

	/** Yksi tietorivi: otsikko (voi olla tyhjä) ja arvo. */
	public static class Kohta implements Serializable {
		private static final long serialVersionUID = 1L;
		private String otsikko = "";
		private String arvo = "";

		public String getOtsikko() { return otsikko; }
		public String getArvo() { return arvo; }
		public boolean isOtsikollinen() { return !"".equals(otsikko); }
	}

	/** Otsikon alla olevat tietorivit, esim. "Karmit". */
	public static class Osio implements Serializable {
		private static final long serialVersionUID = 1L;
		private String otsikko = "";
		private List<Kohta> kohdat = new Vector<Kohta>();

		public String getOtsikko() { return otsikko; }
		public List<Kohta> getKohdat() { return kohdat; }
	}

	/** Avatun oven tiedot työlappua varten. */
	public static class Ovitiedot implements Serializable {
		private static final long serialVersionUID = 1L;
		private Rivi rivi;
		private String rakenne = "";
		private String tuotantoviikko = "";
		private String littera = "";
		private String asiakas = "";
		private String saranat = "";
		private String karmivari = "";
		/** oven mallikuvan osoite (Image-resurssi), "" jos ei ole */
		private String mallikuva = "";
		/** mittakuva data-URI:na (PNG), "" jos ei ole */
		private String mittakuva = "";
		private String ulkovari = "";
		private String sisavari = "";
		private String ulkovari_hex = "";
		private String sisavari_hex = "";
		private List<String> huomiot = new Vector<String>();
		private List<Osio> osiot = new Vector<Osio>();

		public Rivi getRivi() { return rivi; }
		public String getRakenne() { return rakenne; }
		public String getTuotantoviikko() { return tuotantoviikko; }
		public String getLittera() { return littera; }
		public String getAsiakas() { return asiakas; }
		public String getSaranat() { return saranat; }
		public String getKarmivari() { return karmivari; }
		public String getMallikuva() { return mallikuva; }
		public String getMittakuva() { return mittakuva; }
		public boolean isMallikuvallinen() { return !"".equals(mallikuva); }
		public boolean isMittakuvallinen() { return !"".equals(mittakuva); }
		public String getUlkovari() { return ulkovari; }
		public String getSisavari() { return sisavari; }
		public String getUlkovari_hex() { return ulkovari_hex; }
		public String getSisavari_hex() { return sisavari_hex; }
		public String getUlkovari_avain() { return vihjeavain(ulkovari); }
		public String getSisavari_avain() { return vihjeavain(sisavari); }

		/** Merkki-tekstin tyyliluokka: pitkä merkki (esim. taloyhtiön nimi) pienemmällä fontilla. */
		public String getMerkki_luokka() {
			String m = rivi == null ? "" : rivi.merkki;
			return m.length() > 12 ? "tl-big-merkki tl-big-merkki-pitka" : "tl-big-merkki";
		}
		public List<String> getHuomiot() { return huomiot; }

		/** "Kerrostaso-ovi lasiaukolla · 990 × 2090" */
		public String getMalli_teksti() {
			return rivi == null ? "" : rivi.ovimalli + " \u00b7 " + rivi.koko;
		}

		/** "Kätisyys: Oikea" tai "", jos kätisyyttä ei ole. */
		public String getKatisyys_teksti() {
			return rivi == null || "".equals(rivi.katisyys) ? "" : "K\u00e4tisyys: " + rivi.katisyys;
		}
		public List<Osio> getOsiot() { return osiot; }

		/** Värilaatan tyyli; tyhjä väri näytetään harmaana ruudukkona. */
		public String laatta(String hex) {
			if(hex == null || "".equals(hex)){
				return "background: repeating-linear-gradient(45deg,#e4e6ea 0 10px,#f4f5f7 10px 20px);";
			}
			return "background:" + hex + ";";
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
	private String virheviesti = "";
	private Ovitiedot avattu = null;

	public Tyolappu() {
		try {
			lataa_tilaussarjat();
		}
		catch(Exception e){
			e.printStackTrace();
			virheviesti = "Tilaussarjojen lataus epäonnistui: " + e;
		}
	}

	public String getVirheviesti() { return virheviesti; }
	public String getHaettu_viikko() { return haettu_viikko; }
	public Ovitiedot getAvattu() { return avattu; }
	public boolean isOvi_auki() { return avattu != null; }

	public void sulje_ovi() {
		avattu = null;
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
	// Viikot ja sarjat (sama kuin Karmilista)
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

	public List<String> getViikkovalintalista() {
		return viikkovalintalista == null ? new Vector<String>() : viikkovalintalista;
	}

	/** Kuluva viikko valinnan arvon muodossa, jos sille on sarjoja; muuten "". */
	public String getKuluva_viikkovalinta() {
		Calendar cal = Calendar.getInstance(Locale.GERMAN);
		String arvo = cal.get(Calendar.YEAR) + "-" + cal.get(Calendar.WEEK_OF_YEAR);
		return sarjat_viikoittain.containsKey(arvo) ? arvo : "";
	}

	/** Hakee valitun viikon ("2026-50") kaikkien sarjojen ovet. */
	public void hae_viikko(String valinta) {
		rivit = new Vector<Rivi>();
		kuittausdokumentit = new HashMap<String, String>();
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
				if(ENUMS.OVILUOKKA.EI_TUNNISTETTU.equals(ovi.getOviluokka())){
					continue;
				}
				rivit.add(muodosta_rivi(ovi));
			}
			Collections.sort(rivit, LAJITTELU);
			lataa_kuittaukset("@IsMember(tilaussarjaid; " + kaavalista(sarjaidt) + ")");
		}
		catch(Exception e){
			e.printStackTrace();
			virheviesti = "Jonon haku epäonnistui: " + e;
		}
	}

	/** Päivittää nykyisen jonon (muiden tekemät kuittaukset ja sarjoitusmuutokset). */
	public void paivita() {
		hae_viikko(haettu_viikko);
	}

	private Rivi muodosta_rivi(Ovi2 ovi) {
		Rivi r = new Rivi();
		r.oviid = ovi.getFormID();
		r.tilaussarjaid = kentta(ovi, "tilaussarjaid");
		String nimi = sarjojen_nimet.get(r.tilaussarjaid);
		r.tilaussarja = nimi == null ? lisakentta(ovi, "tilaussarja") : nimi;
		r.tilausnumero = kentta(ovi, "tilausnumero");
		r.rivinumero = (int) luku(ovi.getDokumentin_kentat().get("nro"));
		r.merkki = kentta(ovi, "merkki");
		r.ovimalli = lisakentta(ovi, "ovimalli");
		r.koko = Formatointi.format4(luku(ovi.getDokumentin_kentat().get("ovileveys"))) + " × "
				+ Formatointi.format4(luku(ovi.getDokumentin_kentat().get("ovikorkeus")));
		r.katisyys = ovi.getOvikatisyys() == null ? "" : ovi.getOvikatisyys().toString();
		r.kpl = (int) Math.round(luku(ovi.getDokumentin_kentat().get("kpl")));
		r.viivakoodi = kentta(ovi, "viivakoodi");
		return r;
	}

	/** Jonon rivit; sarjaid "Kaikki" tai tilaussarjan id. */
	public List<Rivi> hae_rivit(String vaihe, boolean nayta_kuitatut, String sarjaid) {
		List<Rivi> lista = new Vector<Rivi>();
		for(Rivi r: rivit){
			if(!nayta_kuitatut && r.onKuitattu(vaihe)){
				continue;
			}
			if(!kuuluu_sarjaan(r, sarjaid)){
				continue;
			}
			lista.add(r);
		}
		return lista;
	}

	private static boolean kuuluu_sarjaan(Rivi r, String sarjaid) {
		return sarjaid == null || "".equals(sarjaid) || "Kaikki".equals(sarjaid) || sarjaid.equals(r.tilaussarjaid);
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

	public int avoimia(String vaihe, String sarjaid) {
		int n = 0;
		for(Rivi r: rivit){
			if(kuuluu_sarjaan(r, sarjaid) && !r.onKuitattu(vaihe)){
				++n;
			}
		}
		return n;
	}

	public int riveja_sarjassa(String sarjaid) {
		int n = 0;
		for(Rivi r: rivit){
			if(kuuluu_sarjaan(r, sarjaid)){
				++n;
			}
		}
		return n;
	}

	// ------------------------------------------------------------------
	// Oven avaus
	// ------------------------------------------------------------------

	/** Avaa oven viivakoodilla. @return true, jos ovi löytyi */
	public boolean avaa_viivakoodilla(String viivakoodi) {
		virheviesti = "";
		String koodi = viivakoodi == null ? "" : viivakoodi.trim();
		if("".equals(koodi)){
			return false;
		}
		for(Rivi r: rivit){
			if(koodi.equals(r.viivakoodi)){
				return avaa_ovi(r.oviid);
			}
		}
		String oviid = new Liitehallinta2().hae_oviid_viivakoodilla(koodi);
		if(oviid == null || "".equals(oviid)){
			virheviesti = "Viivakoodilla " + koodi + " ei löytynyt ovea.";
			return false;
		}
		return avaa_ovi(oviid);
	}

	/** Avaa oven työlapun. @return true, jos ovi löytyi */
	public boolean avaa_ovi(String oviid) {
		virheviesti = "";
		try {
			Ovi2 ovi = new Liitehallinta2().getOvi(oviid);
			if(ovi == null){
				virheviesti = "Ovea ei löytynyt.";
				return false;
			}
			Rivi rivi = etsi_rivi(oviid);
			if(rivi == null){
				// Ovi ei ole haetulla viikolla (esim. viivakoodi toiselta viikolta): luetaan sen kuittaukset erikseen.
				rivi = muodosta_rivi(ovi);
				rivit.add(rivi);
				Collections.sort(rivit, LAJITTELU);
				lataa_kuittaukset("oviid = \"" + oviid.replace("\"", "") + "\"");
			}
			avattu = muodosta_ovitiedot(ovi, rivi);
			return true;
		}
		catch(Throwable e){
			e.printStackTrace();
			virheviesti = "Oven avaus epäonnistui: " + e;
			avattu = null;
			return false;
		}
	}

	/** Avaa jonossa seuraavan avoimen oven saman sarjan sisällä. @return false, jos avoimia ei ole */
	public boolean avaa_seuraava(String vaihe) {
		if(avattu == null){
			return false;
		}
		String v = tarkista_vaihe(vaihe);
		Rivi nykyinen = avattu.rivi;
		boolean ohitettu = false;
		for(int kierros = 0; kierros < 2; ++kierros){
			for(Rivi r: rivit){
				if(r == nykyinen){
					ohitettu = true;
					continue;
				}
				if((ohitettu || kierros == 1) && r.tilaussarjaid.equals(nykyinen.tilaussarjaid) && !r.onKuitattu(v)){
					return avaa_ovi(r.oviid);
				}
			}
		}
		return false;
	}

	private Rivi etsi_rivi(String oviid) {
		for(Rivi r: rivit){
			if(r.oviid.equals(oviid)){
				return r;
			}
		}
		return null;
	}

	private Ovitiedot muodosta_ovitiedot(Ovi2 ovi, Rivi rivi) {
		Ovitiedot t = new Ovitiedot();
		t.rivi = rivi;
		t.rakenne = ovi.getRakenne() == null ? "" : ovi.getRakenne().toString();
		t.tuotantoviikko = ovi.hae_tuotantoviikko();
		t.littera = kentta(ovi, "littera");
		t.asiakas = kentta(ovi, "jmasiakkaan_nimi");
		t.saranat = lisakentta(ovi, "saranat");
		t.karmivari = lisakentta(ovi, "karmivari");
		try {
			t.mallikuva = kuvan_osoite(Liite_kokoonpanoluettelo_PDF.mallikuvan_nimi(ovi));
		}
		catch(Throwable e){
			t.mallikuva = "";
		}

		HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi, true);
		t.ulkovari = siisti_teksti(varit.get("ulkovari"));
		t.sisavari = siisti_teksti(varit.get("sisavari"));
		t.ulkovari_hex = hae_varikoodi(t.ulkovari);
		t.sisavari_hex = hae_varikoodi(t.sisavari);

		// Jos kokoonpanotietojen haku kaatuu, ovi avataan silti ja virhe näytetään keltaisena.
		try {
			lataa_lasirakenteet();
			Object[] tulos = Liite_kokoonpanoluettelo_PDF.kokoonpanotiedot_ja_mittakuva(ovi, lasirakenteet_uudet, lasirakenteet_vanhat, true);
			PdfPTable taulukko = (PdfPTable) tulos[0];
			byte[] png = (byte[]) tulos[1];
			if(png != null && png.length > 0){
				t.mittakuva = "data:image/png;base64," + javax.xml.bind.DatatypeConverter.printBase64Binary(png);
			}
			if(taulukko != null){
				lue_taulukko(taulukko, t);
			}
			else {
				t.huomiot.add("Ovityypille ei löytynyt kokoonpanotietoja. Käytä PDF-kokoonpanoluetteloa.");
			}
		}
		catch(Throwable e){
			e.printStackTrace();
			t.huomiot.add("Kokoonpanotietojen haku epäonnistui (" + e + "). Käytä PDF-kokoonpanoluetteloa.");
		}
		// tyhjät osiot pois
		for(int i = t.osiot.size() - 1; i >= 0; --i){
			if(t.osiot.get(i).kohdat.size() == 0){
				t.osiot.remove(i);
			}
		}
		return t;
	}

	private static synchronized void lataa_lasirakenteet() {
		if(lasirakenteet_uudet != null && System.currentTimeMillis() - lasirakenteet_luettu < LASIRAKENTEET_VALIMUISTI_MS){
			return;
		}
		lasirakenteet_vanhat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(
				TIETOKANTALUOKKA.LASIRAKENNETIEDOT,
				TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_KAIKKI,
				TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		lasirakenteet_uudet = TietokantaKasittely.hae_kaikki_oliot_nakymasta(
				TIETOKANTALUOKKA.LASIRAKENNETIEDOT,
				TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_YHDISTETTY,
				TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		lasirakenteet_luettu = System.currentTimeMillis();
	}

	/**
	 * Käy läpi kokoonpanoluettelon taulukon solut järjestyksessä.
	 * Pieni (8) lihavoitu teksti ilman kaksoispistettä = uusi osio (esim. "Karmit").
	 * Iso (10) tai muu lihavoitu teksti (Lisätiedot, oma tieto) = huomio, joka näytetään keltaisena.
	 * Tavallinen teksti = tietorivi; "Otsikko: arvo" jaetaan kahtia.
	 */
	static void lue_taulukko(PdfPTable taulukko, Ovitiedot t) {
		List<?> rivit = taulukko.getRows();
		for(Object o: rivit){
			PdfPCell[] solut = ((PdfPRow) o).getCells();
			if(solut == null){
				continue;
			}
			for(PdfPCell solu: solut){
				if(solu == null){
					continue;
				}
				if(solu.getTable() != null){
					lue_taulukko(solu.getTable(), t);
					continue;
				}
				Phrase p = solu.getPhrase();
				if(p == null){
					continue;	// kuva tai tyhjä solu
				}
				String teksti = siisti_teksti(p.getContent());
				if("".equals(teksti)){
					continue;
				}
				int tyyli = p.getFont() == null ? Font.UNDEFINED : p.getFont().getStyle();
				boolean lihavoitu = tyyli != Font.UNDEFINED && (tyyli & Font.BOLD) == Font.BOLD;
				// Lisätiedot ja oma tieto tulostetaan isommalla fontilla (10) kuin osioiden otsikot (8)
				boolean iso = p.getFont() != null && p.getFont().getSize() >= 9.5f;
				if(lihavoitu && !iso && teksti.indexOf(':') < 0 && teksti.length() <= 40){
					Osio osio = new Osio();
					osio.otsikko = teksti;
					t.osiot.add(osio);
				}
				else if(lihavoitu){
					t.huomiot.add(teksti);
				}
				else {
					if(t.osiot.size() == 0){
						Osio osio = new Osio();
						osio.otsikko = "Tiedot";
						t.osiot.add(osio);
					}
					Kohta k = new Kohta();
					int kp = teksti.indexOf(": ");
					if(kp > 0 && kp <= 40){
						k.otsikko = teksti.substring(0, kp).trim();
						k.arvo = teksti.substring(kp + 2).trim();
					}
					else if(teksti.endsWith(":")){
						// "Lukko:" ilman arvoa
						k.otsikko = teksti.substring(0, teksti.length() - 1).trim();
						k.arvo = "";
					}
					else {
						k.arvo = teksti;
					}
					if(on_tyhja_arvo(k.arvo)){
						continue;	// esim. "Painike: ()" tai "Lukko:" - ei näytetä tyhjiä rivejä
					}
					t.osiot.get(t.osiot.size() - 1).kohdat.add(k);
				}
			}
		}
	}

	/** Image-resurssin osoite sivulta katsottuna: välit ja ääkköset koodattuna. "" jos nimi on tyhjä. */
	static String kuvan_osoite(String nimi) {
		if(nimi == null || "".equals(nimi.trim())){
			return "";
		}
		try {
			return java.net.URLEncoder.encode(nimi, "UTF-8").replace("+", "%20");
		}
		catch(Exception e){
			return "";
		}
	}

	/** true, jos arvossa ei ole muuta kuin välimerkkejä, esim. "", "()", "-", ",". */
	static boolean on_tyhja_arvo(String arvo) {
		return arvo == null || arvo.replaceAll("[\\s()\\[\\],.:;\\-]", "").length() == 0;
	}

	// ------------------------------------------------------------------
	// Värit
	// ------------------------------------------------------------------

	/**
	 * Avain, joka näytetään vihjeenä, kun väri puuttuu listasta. Vain värikoodeille (sisältää numeron,
	 * esim. RAL 7016), ei puulajeille tai lakoille, joille värilaattaa ei tarvita.
	 */
	static String vihjeavain(String vari) {
		if(vari == null || !vari.matches(".*[0-9].*")){
			return "";
		}
		return varin_avain(vari);
	}

	/** Asetus-dokumentin avain värille: "RAL 7016" -> "vari_ral_7016". "" jos väri puuttuu. */
	public static String varin_avain(String vari) {
		if(vari == null){
			return "";
		}
		String s = vari.trim().toLowerCase()
				.replace('ä', 'a').replace('ö', 'o').replace('å', 'a');
		s = s.replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
		if("".equals(s)){
			return "";
		}
		return "vari_" + s;
	}

	/** Palauttaa värin #RRGGBB-koodin Asetus-dokumentista tai "", jos väriä ei ole listassa. */
	public static String hae_varikoodi(String vari) {
		String avain = varin_avain(vari);
		if("".equals(avain)){
			return "";
		}
		try {
			String arvo = Asetukset.hae_valinnainen(avain);
			if(arvo == null){
				return "";
			}
			arvo = arvo.trim();
			if(!arvo.startsWith("#")){
				arvo = "#" + arvo;
			}
			return arvo.matches("#[0-9A-Fa-f]{6}") ? arvo : "";
		}
		catch(Exception e){
			return "";
		}
	}

	// ------------------------------------------------------------------
	// Kuittaus
	// ------------------------------------------------------------------

	/** Kuittaa avatun oven valmiiksi. */
	public void kuittaa_avattu(String vaihe, String kayttaja) {
		if(avattu != null){
			kuittaa(avattu.rivi, vaihe, kayttaja);
		}
	}

	/** Peruu avatun oven kuittauksen. */
	public void peru_avattu(String vaihe, String kayttaja) {
		if(avattu != null){
			peru_kuittaus(avattu.rivi, vaihe, kayttaja);
		}
	}

	public void kuittaa(Rivi rivi, String vaihe, String kayttaja) {
		if(rivi == null){
			return;
		}
		List<Rivi> yksi = new Vector<Rivi>();
		yksi.add(rivi);
		tallenna_kuittaukset(yksi, tarkista_vaihe(vaihe), true, kayttaja);
	}

	public void peru_kuittaus(Rivi rivi, String vaihe, String kayttaja) {
		if(rivi == null){
			return;
		}
		List<Rivi> yksi = new Vector<Rivi>();
		yksi.add(rivi);
		tallenna_kuittaukset(yksi, tarkista_vaihe(vaihe), false, kayttaja);
	}

	/** Kuittaa valitun sarjan kaikki avoimet ovet. @return kuitattujen rivien määrä */
	public int kuittaa_sarja(String sarjaid, String vaihe, String kayttaja) {
		if(sarjaid == null || "".equals(sarjaid) || "Kaikki".equals(sarjaid)){
			return 0;
		}
		String v = tarkista_vaihe(vaihe);
		List<Rivi> avoimet = new Vector<Rivi>();
		for(Rivi r: rivit){
			if(sarjaid.equals(r.tilaussarjaid) && !r.onKuitattu(v)){
				avoimet.add(r);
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
					doc.replaceItemValue("merkki", rivi.merkki);
					doc.replaceItemValue("kpl", new Integer(rivi.kpl));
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
			virheviesti = "Kuittauksen tallennus epäonnistui (" + tallennettu + " riviä tallennettu): " + e;
		}
		finally {
			kierrata(dt);
		}
		return tallennettu;
	}

	/** Lukee kuittausdokumentit annetulla ehdolla ja merkitsee rivit. */
	private void lataa_kuittaukset(String ehto) {
		DocumentCollection dc = null;
		try {
			Database db = new Basics().getDatabase();
			dc = db.search("Form = \"" + FORM + "\" & " + ehto, null, 0);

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
			virheviesti = "Kuittausten luku epäonnistui: " + e;
		}
		finally {
			kierrata(dc);
		}
	}

	// ------------------------------------------------------------------
	// Lajittelu ja apumetodit
	// ------------------------------------------------------------------

	/** Tilaussarja, tilausnumero, rivi. */
	private static final Comparator<Rivi> LAJITTELU = new Lajittelu();

	private static class Lajittelu implements Comparator<Rivi>, Serializable {
		private static final long serialVersionUID = 1L;
		public int compare(Rivi a, Rivi b) {
			int c = LUONNOLLINEN.compare(a.tilaussarja, b.tilaussarja);
			if(c != 0){ return c; }
			c = a.tilausnumero.compareTo(b.tilausnumero);
			if(c != 0){ return c; }
			return a.rivinumero - b.rivinumero;
		}
	}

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

	private static String kaavalista(List<String> arvot) {
		StringBuilder s = new StringBuilder();
		for(int i = 0; i < arvot.size(); ++i){
			if(i > 0){
				s.append(":");
			}
			s.append("\"").append(arvot.get(i).replace("\"", "")).append("\"");
		}
		return s.toString();
	}

	private static String siisti_teksti(String s) {
		if(s == null){
			return "";
		}
		return s.replace('\n', ' ').replace('\r', ' ').replaceAll("\\s+", " ").trim();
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
