package fi.edux;

import java.io.Serializable;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;
import java.util.Vector;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.Item;

import fi.sentatel.notesorm.Basics;

/**
 * Paperiton työlappu tabletille - Tyolappu.xsp-sivun bean.
 *
 * NOPEUS: tämä luokka ei laske mitään ovista. Työlaput luodaan valmiiksi Työlaput-sivuilla
 * (painike "Tabletin työlaput", luokka Tyolappu_luonti) ja tallennetaan tähän tietokantaan.
 * Tabletti vain avaa tallennetut dokumentit suoraan tunnisteella (UNID), ilman näkymiä ja hakuja:
 *
 *   Form TyolappuHakemisto  1 kpl        viikot, joille työlappuja on luotu
 *   Form TyolappuViikko     1 / viikko   viikon tilaussarjat
 *   Form TyolappuSarja      1 / sarja    sarjan ovirivit (jono)
 *   Form TyolappuOvi        1 / ovi      oven työlappu: tiedot, värit, mittakuva
 *   Form TyolappuKuittaus   1 / sarja ja työvaihe   kuitatut ovet (kuka ja milloin)
 *
 * Dokumentin UNID lasketaan avaimesta (MD5), esim. "ovi|<oviid>", joten dokumentti löytyy
 * yhdellä getDocumentByUNID-kutsulla.
 *
 * Jos tilaus muuttuu luonnin jälkeen, työlaput luodaan uudelleen Työlaput-sivulla.
 * Työlapulla näkyy, milloin se on luotu.
 *
 * faces-config.xml: managed bean "Tyolappu", luokka fi.edux.Tyolappu, scope view.
 */
public class Tyolappu implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * Työpisteet, joille sivua käytetään. Uusi työpiste lisätään
	 * tähän, ja sivun voi avata sille osoitteella Tyolappu.xsp?vaihe=Heloitus.
	 * Vaiheen nimi tallentuu kuittausdokumenttiin, joten nimeä ei kannata vaihtaa myöhemmin.
	 * Levynleikkuulla ja katkonnalla jonossa näytetään Levyluettelon rivit (Tyolappu_tyopisteet)
	 * ja vain ne ovet, joilla on rivejä kyseiselle työpisteelle.
	 */
	public static final String[] TYOVAIHEET = { "Kokoonpano", Tyolappu_tyopisteet.LEVYNLEIKKUU, Tyolappu_tyopisteet.KATKONTA };

	/** Kokoonpanon jonon sarakkeet (muilla työpisteillä Tyolappu_tyopisteet.otsikot). */
	private static final String[] KOKOONPANON_SARAKKEET = { "Ovimalli", "Koko", "Kätisyys" };

	/** TyolappuSarja-dokumentin kenttä, jossa työpisteen rivit ovat. */
	static String tyopistekentta(String vaihe) {
		return "vt_" + vaihe;
	}

	static final String FORM_HAKEMISTO = "TyolappuHakemisto";
	static final String FORM_VIIKKO = "TyolappuViikko";
	static final String FORM_SARJA = "TyolappuSarja";
	static final String FORM_OVI = "TyolappuOvi";
	static final String FORM_KUITTAUS = "TyolappuKuittaus";
	/** Viikkoavain sarjoille, joilla ei ole lukittua tuotantoviikkoa. */
	static final String EI_VIIKKOA = "muut";

	// ------------------------------------------------------------------
	// Rivi, kohta, osio ja oven tiedot
	// ------------------------------------------------------------------

	/** Yksi jonon rivi (ovi). Pelkkiä perustyyppejä, jotta viewScope pysyy kevyenä. */
	public static class Rivi implements Serializable {
		private static final long serialVersionUID = 1L;

		String oviid = "";
		String tilaussarjaid = "";
		String tilaussarja = "";
		String tilausnumero = "";
		int rivinumero;
		String merkki = "";
		String ovimalli = "";
		String koko = "";
		String katisyys = "";
		int kpl;
		String viivakoodi = "";
		/** vaihe -> kuittaustieto ("kuittaaja aika"); avain puuttuu = ei kuitattu */
		HashMap<String, String> kuittaukset = new HashMap<String, String>();
		/** vaihe -> osittainen kuittaus "valmiit\tsyy\tkuittaaja aika"; ovi on yhä avoin */
		HashMap<String, String> osittaiset = new HashMap<String, String>();
		/** työpiste (Levynleikkuu, Katkonta) -> Levyluettelon rivit tallennusmuodossa (Tyolappu_tyopisteet) */
		HashMap<String, String> tyopisteet = new HashMap<String, String>();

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

		/** true, jos ovi kuuluu työpisteen jonoon (Kokoonpanossa kaikki ovet). */
		public boolean kuuluu(String vaihe) {
			return !Tyolappu_tyopisteet.on_tyopiste(vaihe) || tyopisteet.containsKey(vaihe);
		}

		/** Jonon solut HTML:nä (sama järjestys kuin Tyolappu.sarakkeet). */
		public List<String> solut(String vaihe) {
			if(Tyolappu_tyopisteet.on_tyopiste(vaihe)){
				return Tyolappu_tyopisteet.solut(tyopisteet.get(vaihe), Tyolappu_tyopisteet.otsikot(vaihe).size());
			}
			List<String> l = new Vector<String>();
			l.add(Tyolappu_tyopisteet.html(ovimalli));
			l.add(Tyolappu_tyopisteet.html(koko));
			l.add(Tyolappu_tyopisteet.html(katisyys));
			return l;
		}

		/** Rivi sarjadokumentin riviksi (sarkaimella erotellut kentät). */
		String riviksi() {
			return siisti(oviid) + "\t" + siisti(tilausnumero) + "\t" + rivinumero + "\t" + siisti(merkki) + "\t" + siisti(ovimalli)
					+ "\t" + siisti(koko) + "\t" + siisti(katisyys) + "\t" + kpl + "\t" + siisti(viivakoodi);
		}

		/** Sarjadokumentin rivistä Rivi; null, jos rivi on viallinen. */
		static Rivi rivilta(String rivi, String sarjaid, String sarjan_nimi) {
			String[] o = rivi.split("\t", -1);
			if(o.length < 9 || "".equals(o[0])){
				return null;
			}
			Rivi r = new Rivi();
			r.oviid = o[0];
			r.tilaussarjaid = sarjaid;
			r.tilaussarja = sarjan_nimi;
			r.tilausnumero = o[1];
			r.rivinumero = luvuksi(o[2]);
			r.merkki = o[3];
			r.ovimalli = o[4];
			r.koko = o[5];
			r.katisyys = o[6];
			r.kpl = luvuksi(o[7]);
			r.viivakoodi = o[8];
			return r;
		}

		private static int luvuksi(String s) {
			try {
				return Integer.parseInt(s.trim());
			}
			catch(Exception e){
				return 0;
			}
		}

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
			return onKuitattu(vaihe) ? "tl-row tl-row-done" : (onOsittain(vaihe) ? "tl-row tl-row-osittain" : "tl-row");
		}

		/** Onko osa ovista kuitattu valmiiksi (syy kirjattu), mutta rivi yhä kesken. */
		public boolean onOsittain(String vaihe) {
			return !onKuitattu(vaihe) && osittaiset.containsKey(vaihe);
		}

		/** Osittain valmiiden määrä, 0 jos ei osittaista kuittausta. */
		public int osittain_valmiita(String vaihe) {
			String t = osittaiset.get(vaihe);
			return t == null ? 0 : luvuksi(t.split("\t", -1)[0]);
		}

		/** "3 / 5 valmiina. Syy: lasi rikki (Sampo 10.12.2026 14:20)" tai "". */
		public String osittaistieto(String vaihe) {
			String t = osittaiset.get(vaihe);
			if(t == null || onKuitattu(vaihe)){
				return "";
			}
			String[] o = t.split("\t", -1);
			String syy = o.length > 1 ? o[1] : "";
			String kuka = o.length > 2 ? o[2] : "";
			return luvuksi(o[0]) + " / " + kpl + " valmiina. Syy: " + syy + ("".equals(kuka) ? "" : " (" + kuka + ")");
		}
	}

	/** Yksi tietorivi: otsikko (voi olla tyhjä) ja arvo. */
	public static class Kohta implements Serializable {
		private static final long serialVersionUID = 1L;
		String otsikko = "";
		String arvo = "";

		public String getOtsikko() { return otsikko; }
		public String getArvo() { return arvo; }
		public boolean isOtsikollinen() { return !"".equals(otsikko); }
	}

	/** Otsikon alla olevat tietorivit, esim. "Karmit". */
	public static class Osio implements Serializable {
		private static final long serialVersionUID = 1L;
		String otsikko = "";
		List<Kohta> kohdat = new Vector<Kohta>();

		public String getOtsikko() { return otsikko; }
		public List<Kohta> getKohdat() { return kohdat; }
	}

	/** Avatun oven tiedot työlappua varten. */
	public static class Ovitiedot implements Serializable {
		private static final long serialVersionUID = 1L;
		Rivi rivi;
		String rakenne = "";
		String tuotantoviikko = "";
		String littera = "";
		String asiakas = "";
		String saranat = "";
		String karmivari = "";
		/** oven mallikuvan osoite (Image-resurssi), "" jos ei ole */
		String mallikuva = "";
		/** mittakuva data-URI:na (PNG), "" jos ei ole */
		String mittakuva = "";
		/** onko mittakuva tallennettu PDF:nä (avataan Mittakuva.xsp-sivulla) */
		boolean mittakuva_pdf = false;
		/** mittakuva SVG:nä (piirretty luonnissa), "" jos ei ole */
		String mittakuva_svg = "";
		/** kätisyyskuvan osoite (Image-resurssi), "" jos ei ole */
		String katisyyskuva = "";
		/** tyyppihyvaksyntakilven kuvan osoite (Image-resurssi Kilpi1...7.jpg), "" jos ei kilpea */
		String kilpikuva = "";
		/** milloin työlappu on luotu, esim. "7.12.2026 14:05" */
		String luotu = "";
		String ulkovari = "";
		String sisavari = "";
		String ulkovari_hex = "";
		String sisavari_hex = "";
		List<String> huomiot = new Vector<String>();
		/** ovisilmä/ovikello/kirjeluukku värikuvaan: tyyppi|y|x lukolta|leveys|korkeus|valinta (Liite_kokoonpanoluettelo_PDF.varusteet_kuvaan) */
		List<String> varusteet = new Vector<String>();
		List<Osio> osiot = new Vector<Osio>();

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
		public boolean isMittakuva_pdf() { return mittakuva_pdf; }
		public String getMittakuva_svg() { return mittakuva_svg; }
		public boolean isMittakuva_svgllinen() { return !"".equals(mittakuva_svg); }
		/** Mittakuvan PDF:n osoite (Mittakuva.xsp avaa tallennetun PDF:n uuteen välilehteen). */
		public String getMittakuva_osoite() {
			try {
				return "Mittakuva.xsp?oviid=" + java.net.URLEncoder.encode(rivi.oviid, "UTF-8");
			}
			catch(Exception e){
				return "Mittakuva.xsp?oviid=" + rivi.oviid;
			}
		}
		public String getKatisyyskuva() { return katisyyskuva; }
		public boolean isKatisyyskuvallinen() { return !"".equals(katisyyskuva); }
		public String getKilpikuva() { return kilpikuva; }
		public boolean isKilvellinen() { return !"".equals(kilpikuva); }
		public String getLuotu() { return luotu; }
		public String getUlkovari() { return ulkovari; }
		public String getSisavari() { return sisavari; }
		public String getUlkovari_hex() { return ulkovari_hex; }
		public String getSisavari_hex() { return sisavari_hex; }
		public String getUlkovari_avain() { return vihjeavain(ulkovari); }
		public String getSisavari_avain() { return vihjeavain(sisavari); }

		/** Merkki-tekstin tyyliluokka: pitkä merkki (esim. taloyhtiön nimi) pienemmällä fontilla. */
		public String getMerkki_luokka() {
			String m = rivi == null ? "" : rivi.merkki;
			// fonttikoko pituuden mukaan, jotta pitkä merkki ei mene ovikuvien alle
			int n = m.length();
			if(n > 45) return "tl-big-merkki tl-big-merkki-xpitka";
			if(n > 24) return "tl-big-merkki tl-big-merkki-hpitka";
			if(n > 12) return "tl-big-merkki tl-big-merkki-pitka";
			return "tl-big-merkki";
		}
		public List<String> getHuomiot() { return huomiot; }
		/** Varusteiden nimet värikuvan alle, esim. "Kirjeluukku Primo 31 · Ovikello". */
		public String getVarustenimet() {
			StringBuilder sb = new StringBuilder();
			for(String v : varusteet){
				String[] o = v.split("\\|", 6);
				if(o.length == 6 && o[5].length() > 0){
					if(sb.length() > 0){
						sb.append(" · ");
					}
					sb.append(o[5]);
				}
			}
			return sb.toString();
		}
		/**
		 * Varusteet SVG:nä oven värikuvan päälle (viewBox = mallikuvan koko 76x159, ovilehti n. 3..73 x 3..156).
		 * Mallikuvassa kahva on vasemmalla; sisäpuolen kuva on peilattu, joten siinä lukkopuoli on oikealla.
		 */
		public String getVarustekuva(boolean sisa) {
			if(varusteet.isEmpty()){
				return "";
			}
			final double L = 3, R = 73, T = 3, B = 156;
			StringBuilder sb = new StringBuilder();
			sb.append("<svg xmlns=\"http://www.w3.org/2000/svg\" class=\"tl-varustekuva\" viewBox=\"0 0 76 159\" preserveAspectRatio=\"none\" aria-hidden=\"true\">");
			for(String v : varusteet){
				String[] o = v.split("\\|", 6);
				if(o.length < 6){
					continue;
				}
				try {
					double y = B - Double.parseDouble(o[1]) * (B - T);
					double lukolta = Double.parseDouble(o[2]) * (R - L);
					double x = sisa ? R - lukolta : L + lukolta;
					if("luukku".equals(o[0]) && on_primo31(o[5])){
						// Primo 31 (Sampon kuva): musta pyöristetty kehys, vaalea alumiiniläppä kolmella uralla,
						// musta alaosa, jossa vaalea vaakaura ja teksti "EDUX OVET OY". Piirretään 100 x 47,5 -ruudukkoon.
						double lw = Math.max(Double.parseDouble(o[3]) * (R - L), 8);
						double lh = lw / 2.1;
						sb.append(primo31(x - lw / 2, y - lh / 2, lw, lh, sisa ? "s" : "u"));
					}
					else if("luukku".equals(o[0])){
						double lw = Math.max(Double.parseDouble(o[3]) * (R - L), 8);
						double lh = Math.max(Double.parseDouble(o[4]) * (B - T), 2.2);
						sb.append("<rect x=\"").append(n1(x - lw / 2)).append("\" y=\"").append(n1(y - lh / 2)).append("\" width=\"").append(n1(lw)).append("\" height=\"").append(n1(lh))
							.append("\" rx=\"0.5\" fill=\"#b0b5ba\" stroke=\"#3a3f44\" stroke-width=\"0.5\"/>");
						sb.append("<line x1=\"").append(n1(x - lw / 2 + 1)).append("\" y1=\"").append(n1(y)).append("\" x2=\"").append(n1(x + lw / 2 - 1)).append("\" y2=\"").append(n1(y))
							.append("\" stroke=\"#3a3f44\" stroke-width=\"0.4\"/>");
					}
					else if("kello".equals(o[0])){
						sb.append("<circle cx=\"").append(n1(x)).append("\" cy=\"").append(n1(y)).append("\" r=\"2.2\" fill=\"#c9a227\" stroke=\"#3a3f44\" stroke-width=\"0.5\"/>");
						sb.append("<circle cx=\"").append(n1(x)).append("\" cy=\"").append(n1(y)).append("\" r=\"0.8\" fill=\"#3a3f44\"/>");
					}
					else {
						sb.append("<circle cx=\"").append(n1(x)).append("\" cy=\"").append(n1(y)).append("\" r=\"1.4\" fill=\"#1c1f22\" stroke=\"#d0d4d8\" stroke-width=\"0.6\"/>");
					}
				}
				catch(NumberFormatException e){
					// ohitetaan virheellinen rivi
				}
			}
			sb.append("</svg>");
			return sb.toString();
		}
		/** Primo 31 -luukku: valinnassa "Primo" tai malli 31 (esim. "Abloy 31 Kirjeluukku"). */
		static boolean on_primo31(String valinta) {
			String lc = valinta == null ? "" : valinta.toLowerCase();
			return lc.contains("primo") || lc.matches(".*(^|[^0-9])31([^0-9]|$).*");
		}
		/** Primo 31 -kirjeluukku SVG-ryhmänä annettuun laatikkoon. id = gradienttien tunnisteen loppu (sama sivu, kaksi kuvaa). */
		static String primo31(double x, double y, double w, double h, String id) {
			String g = "tlp" + id;
			StringBuilder sb = new StringBuilder();
			sb.append("<svg x=\"").append(n2(x)).append("\" y=\"").append(n2(y)).append("\" width=\"").append(n2(w)).append("\" height=\"").append(n2(h))
				.append("\" viewBox=\"0 0 100 47.5\" preserveAspectRatio=\"none\">");
			sb.append("<defs>")
				.append("<linearGradient id=\"").append(g).append("k\" x1=\"0\" y1=\"0\" x2=\"0\" y2=\"1\"><stop offset=\"0\" stop-color=\"#2b2b2b\"/><stop offset=\"1\" stop-color=\"#060606\"/></linearGradient>")
				.append("<linearGradient id=\"").append(g).append("l\" x1=\"0\" y1=\"0\" x2=\"0\" y2=\"1\"><stop offset=\"0\" stop-color=\"#ffffff\"/><stop offset=\"0.12\" stop-color=\"#f3f4f5\"/><stop offset=\"0.17\" stop-color=\"#c9cdd0\"/><stop offset=\"0.2\" stop-color=\"#f6f7f8\"/><stop offset=\"1\" stop-color=\"#e8eaec\"/></linearGradient>")
				.append("<linearGradient id=\"").append(g).append("u\" x1=\"0\" y1=\"0\" x2=\"0\" y2=\"1\"><stop offset=\"0\" stop-color=\"#2e2e2e\"/><stop offset=\"0.5\" stop-color=\"#6e6e6e\"/><stop offset=\"1\" stop-color=\"#2e2e2e\"/></linearGradient>")
				.append("</defs>");
			// kehys
			sb.append("<rect x=\"0\" y=\"0.6\" width=\"100\" height=\"46.9\" rx=\"2.6\" fill=\"url(#").append(g).append("k)\"/>");
			// läppä
			sb.append("<rect x=\"2.6\" y=\"0\" width=\"94.8\" height=\"28\" rx=\"1\" fill=\"url(#").append(g).append("l)\"/>");
			double[] urat = { 7.4, 16.1, 23.2 };
			for(double u : urat){
				sb.append("<line x1=\"2.6\" y1=\"").append(n2(u)).append("\" x2=\"97.4\" y2=\"").append(n2(u)).append("\" stroke=\"#7d8388\" stroke-width=\"0.45\"/>");
				sb.append("<line x1=\"2.6\" y1=\"").append(n2(u + 0.5)).append("\" x2=\"97.4\" y2=\"").append(n2(u + 0.5)).append("\" stroke=\"#ffffff\" stroke-width=\"0.35\"/>");
			}
			sb.append("<line x1=\"2.6\" y1=\"28\" x2=\"97.4\" y2=\"28\" stroke=\"#000\" stroke-width=\"0.5\"/>");
			// ala-osan vaakaura ja teksti
			sb.append("<rect x=\"2.6\" y=\"34.6\" width=\"94.8\" height=\"4.6\" fill=\"url(#").append(g).append("u)\"/>");
			sb.append("<text x=\"50\" y=\"38.9\" font-size=\"5.4\" text-anchor=\"middle\" fill=\"#ececec\" font-family=\"Arial, Helvetica, sans-serif\" letter-spacing=\"0.9\">EDUX OVET OY</text>");
			sb.append("<line x1=\"2.6\" y1=\"44\" x2=\"97.4\" y2=\"44\" stroke=\"#2a2a2a\" stroke-width=\"0.4\"/>");
			sb.append("</svg>");
			return sb.toString();
		}
		private static String n2(double d) {
			return String.format(java.util.Locale.US, "%.2f", d);
		}
		private static String n1(double d) {
			return String.format(java.util.Locale.US, "%.1f", d);
		}

		/** "Kerrostaso-ovi lasiaukolla · 990 × 2090" */
		public String getMalli_teksti() {
			return rivi == null ? "" : rivi.ovimalli + " \u00b7 " + rivi.koko;
		}

		/** "Kätisyys: Oikea" tai "", jos kätisyyttä ei ole. */
		public String getKatisyys_teksti() {
			return rivi == null || "".equals(rivi.katisyys) ? "" : "K\u00e4tisyys: " + rivi.katisyys;
		}
		public List<Osio> getOsiot() { return osiot; }

		/** Pintakuvan (viilu/laminaatti) tunnus ja osoite, "" jos väri puuttuu (kuvaa ei välttämättä ole). */
		public String getUlkovari_pinta() { return pinta_id(ulkovari); }
		public String getSisavari_pinta() { return pinta_id(sisavari); }
		public String getUlkovari_pinta_osoite() { return pinta_osoite(ulkovari); }
		public String getSisavari_pinta_osoite() { return pinta_osoite(sisavari); }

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

	/** viikkoavaimet, uusin ensin, esim. "2026-50" */
	private List<String> viikot = new Vector<String>();
	/** haetun viikon sarjat: id -> nimi */
	private LinkedHashMap<String, String> sarjat = new LinkedHashMap<String, String>();
	private List<Rivi> rivit = new Vector<Rivi>();
	private String haettu_viikko = "";
	private String virheviesti = "";
	private Ovitiedot avattu = null;

	public Tyolappu() {
		try {
			Database db = new Basics().getDatabase();
			Document doc = hae_dokumentti(db, "hakemisto");
			if(doc != null){
				viikot = lue_lista(doc, "viikot");
				kierrata(doc);
			}
			Collections.sort(viikot, VIIKKOJARJESTYS);
		}
		catch(Throwable e){
			e.printStackTrace();
			virheviesti = "Viikkojen lataus epäonnistui: " + e;
		}
	}

	public String getVirheviesti() { return virheviesti; }
	public String getHaettu_viikko() { return haettu_viikko; }
	public Ovitiedot getAvattu() { return avattu; }
	public boolean isOvi_auki() { return avattu != null; }

	public void sulje_ovi() {
		avattu = null;
	}

	/** Jonon sarakeotsikot Merkki- ja Tilaus-sarakkeiden jälkeen. */
	public List<String> sarakkeet(String vaihe) {
		if(Tyolappu_tyopisteet.on_tyopiste(vaihe)){
			return Tyolappu_tyopisteet.otsikot(vaihe);
		}
		return java.util.Arrays.asList(KOKOONPANON_SARAKKEET);
	}

	/** true, jos työpisteellä on omat sarakkeet (Levynleikkuu, Katkonta). */
	public boolean on_tyopiste(String vaihe) {
		return Tyolappu_tyopisteet.on_tyopiste(vaihe);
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
	// Viikot ja jono
	// ------------------------------------------------------------------

	/** Viikot, joille työlappuja on luotu, uusin ensin: "vko 50 / 2026|2026-50". */
	public List<String> getViikkovalintalista() {
		List<String> lista = new Vector<String>();
		for(String avain: viikot){
			lista.add(viikon_nimi(avain) + "|" + avain);
		}
		return lista;
	}

	static String viikon_nimi(String avain) {
		if(EI_VIIKKOA.equals(avain)){
			return "Ei tuotantoviikkoa";
		}
		int i = avain.indexOf('-');
		return i < 0 ? avain : "vko " + avain.substring(i + 1) + " / " + avain.substring(0, i);
	}

	/** Kuluva viikko, jos sille on luotu työlappuja; muuten uusin viikko; muuten "". */
	public String getKuluva_viikkovalinta() {
		Calendar cal = Calendar.getInstance(Locale.GERMAN);
		String arvo = cal.get(Calendar.YEAR) + "-" + cal.get(Calendar.WEEK_OF_YEAR);
		if(viikot.contains(arvo)){
			return arvo;
		}
		for(String avain: viikot){
			if(!EI_VIIKKOA.equals(avain)){
				return avain;
			}
		}
		return viikot.size() > 0 ? viikot.get(0) : "";
	}

	/** Lukee valitun viikon ("2026-50") sarjat, ovirivit ja kuittaukset tallennetuista dokumenteista. */
	public void hae_viikko(String valinta, String vaihe) {
		rivit = new Vector<Rivi>();
		sarjat = new LinkedHashMap<String, String>();
		virheviesti = "";
		haettu_viikko = valinta == null ? "" : valinta.trim();
		if("".equals(haettu_viikko)){
			return;
		}
		String v = tarkista_vaihe(vaihe);
		try {
			Database db = new Basics().getDatabase();
			Document viikko = hae_dokumentti(db, "viikko|" + haettu_viikko);
			if(viikko == null){
				return;
			}
			List<String> sarjarivit = lue_lista(viikko, "sarjat");
			kierrata(viikko);
			for(String sarjarivi: sarjarivit){
				String[] osat = sarjarivi.split("\t", -1);
				String sarjaid = osat[0];
				Document sarja = hae_dokumentti(db, "sarja|" + sarjaid);
				if(sarja == null){
					continue;
				}
				String nimi = sarja.getItemValueString("tilaussarja");
				HashMap<String, String> tp_rivit = new HashMap<String, String>();
				if(Tyolappu_tyopisteet.on_tyopiste(v)){
					for(String rivi: lue_lista(sarja, tyopistekentta(v))){
						int i = rivi.indexOf('\t');
						if(i > 0){
							tp_rivit.put(rivi.substring(0, i), rivi.substring(i + 1));
						}
					}
				}
				boolean sarjassa_riveja = false;
				for(String rivi: lue_lista(sarja, "rivit")){
					Rivi r = Rivi.rivilta(rivi, sarjaid, nimi);
					if(r != null){
						String tp = tp_rivit.get(r.oviid);
						if(tp != null){
							r.tyopisteet.put(v, tp);
						}
						rivit.add(r);
						if(r.kuuluu(v)){
							sarjassa_riveja = true;
						}
					}
				}
				if(sarjassa_riveja){
					sarjat.put(sarjaid, nimi);
				}
				kierrata(sarja);
				lataa_kuittaukset(db, sarjaid, v);
			}
			Collections.sort(rivit, LAJITTELU);
		}
		catch(Throwable e){
			e.printStackTrace();
			virheviesti = "Jonon haku epäonnistui: " + e;
		}
	}

	/** Päivittää nykyisen jonon (muiden tekemät kuittaukset ja uudelleen luodut työlaput). */
	public void paivita(String vaihe) {
		hae_viikko(haettu_viikko, vaihe);
	}

	/** Jonon rivit; sarjaid "Kaikki" tai tilaussarjan id. */
	public List<Rivi> hae_rivit(String vaihe, boolean nayta_kuitatut, String sarjaid) {
		List<Rivi> lista = new Vector<Rivi>();
		for(Rivi r: rivit){
			if(!nayta_kuitatut && r.onKuitattu(vaihe)){
				continue;
			}
			if(!kuuluu_sarjaan(r, sarjaid) || !r.kuuluu(vaihe)){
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
			if(!r.kuuluu(vaihe)){
				continue;
			}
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

	/** true, jos sarja kuuluu haettuun viikkoon. Sivu palauttaa muistetun sarjavalinnan arvoon "Kaikki", jos ei kuulu. */
	public boolean on_sarja(String sarjaid) {
		return sarjaid != null && sarjat.containsKey(sarjaid);
	}

	public int getRiveja() {
		return rivit.size();
	}

	/** Haetun viikon ovet, jotka kuuluvat työpisteen jonoon. */
	public int riveja_vaiheessa(String vaihe) {
		int n = 0;
		for(Rivi r: rivit){
			if(r.kuuluu(vaihe)){
				++n;
			}
		}
		return n;
	}

	public boolean isViikkoja() {
		return viikot.size() > 0;
	}

	public int avoimia(String vaihe, String sarjaid) {
		int n = 0;
		for(Rivi r: rivit){
			if(kuuluu_sarjaan(r, sarjaid) && r.kuuluu(vaihe) && !r.onKuitattu(vaihe)){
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

	/** Sarjan ovet, jotka kuuluvat työpisteen jonoon. */
	public int riveja_sarjassa(String sarjaid, String vaihe) {
		int n = 0;
		for(Rivi r: rivit){
			if(kuuluu_sarjaan(r, sarjaid) && r.kuuluu(vaihe)){
				++n;
			}
		}
		return n;
	}

	// ------------------------------------------------------------------
	// Oven avaus
	// ------------------------------------------------------------------

	/** Avaa oven viivakoodilla. @return true, jos ovi löytyi */
	public boolean avaa_viivakoodilla(String viivakoodi, String vaihe) {
		virheviesti = "";
		String koodi = viivakoodi == null ? "" : viivakoodi.trim();
		if("".equals(koodi)){
			return false;
		}
		for(Rivi r: rivit){
			if(koodi.equals(r.viivakoodi)){
				return avaa_ovi(r.oviid, vaihe);
			}
		}
		try {
			// ovi ei ole avatulla viikolla: haetaan oven id viivakoodilla (yksi näkymähaku)
			String oviid = new Liitehallinta2().hae_oviid_viivakoodilla(koodi);
			if(oviid == null || "".equals(oviid)){
				virheviesti = "Viivakoodilla " + koodi + " ei löytynyt ovea.";
				return false;
			}
			return avaa_ovi(oviid, vaihe);
		}
		catch(Throwable e){
			e.printStackTrace();
			virheviesti = "Viivakoodihaku epäonnistui: " + e;
			return false;
		}
	}

	/** Avaa oven tallennetun työlapun. @return true, jos työlappu löytyi */
	public boolean avaa_ovi(String oviid, String vaihe) {
		virheviesti = "";
		try {
			Database db = new Basics().getDatabase();
			Document doc = hae_dokumentti(db, "ovi|" + oviid);
			if(doc == null){
				virheviesti = "Tälle ovelle ei ole vielä luotu tabletin työlappua. Luo se Työlaput-sivulla (Tabletin työlaput).";
				avattu = null;
				return false;
			}
			Ovitiedot t = lue_ovitiedot(doc);
			kierrata(doc);
			Rivi jonossa = etsi_rivi(oviid);
			if(jonossa != null){
				t.rivi = jonossa;
			}
			else {
				// ovi toiselta viikolta (viivakoodilla): luetaan sen sarjan kuittaukset erikseen
				avattu = t;
				lataa_kuittaukset(db, t.rivi.tilaussarjaid, tarkista_vaihe(vaihe));
			}
			avattu = t;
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
				if((ohitettu || kierros == 1) && r.tilaussarjaid.equals(nykyinen.tilaussarjaid) && r.kuuluu(v) && !r.onKuitattu(v)){
					return avaa_ovi(r.oviid, v);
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

	// ------------------------------------------------------------------
	// Kuittaus
	// ------------------------------------------------------------------

	public void kuittaa_avattu(String vaihe, String kayttaja) {
		if(avattu != null){
			kuittaa(avattu.rivi, vaihe, kayttaja);
		}
	}

	public void peru_avattu(String vaihe, String kayttaja) {
		if(avattu != null){
			peru_kuittaus(avattu.rivi, vaihe, kayttaja);
		}
	}

	/**
	 * Osittainen kuittaus avatulle ovelle: valmiit kpl ja syy, miksi loput jäivät kesken.
	 * Rivi pysyy avoimena jonossa. Jos valmiita on yhtä monta kuin kpl, rivi kuitataan kokonaan.
	 * @return true, jos tallennus onnistui
	 */
	public boolean kuittaa_osittain_avattu(String vaihe, String kayttaja, Object valmiit, String syy) {
		virheviesti = "";
		if(avattu == null || avattu.rivi == null){
			return false;
		}
		int n;
		try {
			n = (int) Math.round(Double.parseDouble(String.valueOf(valmiit).trim().replace(',', '.')));
		}
		catch(Exception e){
			virheviesti = "Valitse, montako ovea on valmiina.";
			return false;
		}
		Rivi rivi = avattu.rivi;
		if(n < 0 || (rivi.kpl > 0 && n > rivi.kpl)){
			virheviesti = "Valmiiden määrän pitää olla 0 - " + rivi.kpl + ".";
			return false;
		}
		List<Rivi> yksi = new Vector<Rivi>();
		yksi.add(rivi);
		if(rivi.kpl > 0 && n == rivi.kpl){
			return tallenna_kuittaukset(rivi.tilaussarjaid, yksi, tarkista_vaihe(vaihe), true, kayttaja) > 0;
		}
		String s = syy == null ? "" : siisti(syy).trim();
		if("".equals(s)){
			virheviesti = "Kirjoita syy, miksi osa ovista jäi kesken.";
			return false;
		}
		return tallenna(rivi.tilaussarjaid, yksi, tarkista_vaihe(vaihe), OSITTAIN, kayttaja, n + "\t" + s.replace('\t', ' ')) > 0;
	}

	public void kuittaa(Rivi rivi, String vaihe, String kayttaja) {
		if(rivi == null){
			return;
		}
		List<Rivi> yksi = new Vector<Rivi>();
		yksi.add(rivi);
		tallenna_kuittaukset(rivi.tilaussarjaid, yksi, tarkista_vaihe(vaihe), true, kayttaja);
	}

	public void peru_kuittaus(Rivi rivi, String vaihe, String kayttaja) {
		if(rivi == null){
			return;
		}
		List<Rivi> yksi = new Vector<Rivi>();
		yksi.add(rivi);
		tallenna_kuittaukset(rivi.tilaussarjaid, yksi, tarkista_vaihe(vaihe), false, kayttaja);
	}

	/** Kuittaa valitun sarjan kaikki avoimet ovet. @return kuitattujen rivien määrä */
	public int kuittaa_sarja(String sarjaid, String vaihe, String kayttaja) {
		if(sarjaid == null || "".equals(sarjaid) || "Kaikki".equals(sarjaid)){
			return 0;
		}
		String v = tarkista_vaihe(vaihe);
		List<Rivi> avoimet = new Vector<Rivi>();
		for(Rivi r: rivit){
			// osittain kuitatut jätetään kesken: niiden puuttuvat ovet kuitataan erikseen
			if(sarjaid.equals(r.tilaussarjaid) && r.kuuluu(v) && !r.onKuitattu(v) && !r.onOsittain(v)){
				avoimet.add(r);
			}
		}
		if(avoimet.size() == 0){
			return 0;
		}
		return tallenna_kuittaukset(sarjaid, avoimet, v, true, kayttaja);
	}

	/**
	 * Sarjan kuittaukset ovat yhdessä dokumentissa (rivit: oviid, kuittaaja, aika).
	 * Dokumentti luetaan tuoreena juuri ennen tallennusta. Jos toinen tabletti ehti tallentaa väliin,
	 * tallennus ei onnistu ja yritetään uudelleen, joten kenenkään kuittaus ei katoa.
	 */
	private int tallenna_kuittaukset(String sarjaid, List<Rivi> kasiteltavat, String vaihe, boolean kuitattu, String kayttaja) {
		return tallenna(sarjaid, kasiteltavat, vaihe, kuitattu ? KUITTAA : PERU, kayttaja, null);
	}

	private static final int KUITTAA = 1, PERU = 2, OSITTAIN = 3;

	/** @param osittain OSITTAIN-toiminnolle "valmiit\tsyy" */
	private int tallenna(String sarjaid, List<Rivi> kasiteltavat, String vaihe, int toiminto, String kayttaja, String osittain) {
		virheviesti = "";
		String nimi = siisti(kayttaja).trim();
		if("".equals(nimi)){
			virheviesti = "Valitse ensin tekijä (oma nimesi) painikkeesta \"Valitse tekijä\".";
			return 0;
		}
		String aika = new SimpleDateFormat("d.M.yyyy HH:mm", Locale.GERMAN).format(new Date());
		String avain = "kuittaus|" + sarjaid + "|" + vaihe;
		Throwable virhe = null;
		for(int yritys = 0; yritys < 4; ++yritys){
			Document doc = null;
			try {
				Database db = new Basics().getDatabase();
				doc = hae_tai_luo(db, avain, FORM_KUITTAUS);
				LinkedHashMap<String, String> kuitatut = lue_kuittaukset(doc);
				LinkedHashMap<String, String> osittaiset = lue_kuittaukset(doc, "osittaiset");
				for(Rivi r: kasiteltavat){
					if(toiminto == KUITTAA){
						kuitatut.put(r.oviid, (nimi + " " + aika).trim());
						osittaiset.remove(r.oviid);
					}
					else if(toiminto == OSITTAIN){
						kuitatut.remove(r.oviid);
						osittaiset.put(r.oviid, osittain + "\t" + (nimi + " " + aika).trim());
					}
					else {
						kuitatut.remove(r.oviid);
						osittaiset.remove(r.oviid);
					}
				}
				Vector<String> osittaislista = new Vector<String>();
				for(java.util.Map.Entry<String, String> e: osittaiset.entrySet()){
					osittaislista.add(e.getKey() + "\t" + e.getValue());
				}
				kirjoita_lista(doc, "osittaiset", osittaislista);
				Vector<String> rivilista = new Vector<String>();
				for(java.util.Map.Entry<String, String> e: kuitatut.entrySet()){
					rivilista.add(e.getKey() + "\t" + e.getValue());
				}
				doc.replaceItemValue("tilaussarjaid", sarjaid);
				doc.replaceItemValue("vaihe", vaihe);
				kirjoita_lista(doc, "rivit", rivilista);
				doc.replaceItemValue("muokattu", nimi + " " + aika);
				if(doc.save(false, false)){
					merkitse_kuittaukset(sarjaid, vaihe, kuitatut, osittaiset);
					return kasiteltavat.size();
				}
			}
			catch(Throwable e){
				virhe = e;
			}
			finally {
				kierrata(doc);
			}
		}
		if(virhe != null){
			virhe.printStackTrace();
		}
		virheviesti = "Kuittauksen tallennus epäonnistui. Yritä uudelleen." + (virhe == null ? "" : " (" + virhe + ")");
		return 0;
	}

	private static LinkedHashMap<String, String> lue_kuittaukset(Document doc) throws Exception {
		return lue_kuittaukset(doc, "rivit");
	}

	/** Lukee kentän rivit "oviid\tloput" järjestyksessä. */
	private static LinkedHashMap<String, String> lue_kuittaukset(Document doc, String kentta) throws Exception {
		LinkedHashMap<String, String> kuitatut = new LinkedHashMap<String, String>();
		for(String rivi: lue_lista(doc, kentta)){
			int i = rivi.indexOf('\t');
			if(i > 0){
				kuitatut.put(rivi.substring(0, i), rivi.substring(i + 1));
			}
		}
		return kuitatut;
	}

	/** Lukee sarjan kuittaukset ja merkitsee ne riveille. */
	private void lataa_kuittaukset(Database db, String sarjaid, String vaihe) throws Exception {
		Document doc = hae_dokumentti(db, "kuittaus|" + sarjaid + "|" + vaihe);
		if(doc == null){
			return;
		}
		try {
			merkitse_kuittaukset(sarjaid, vaihe, lue_kuittaukset(doc), lue_kuittaukset(doc, "osittaiset"));
		}
		finally {
			kierrata(doc);
		}
	}

	private void merkitse_kuittaukset(String sarjaid, String vaihe, HashMap<String, String> kuitatut, HashMap<String, String> osittaiset) {
		for(Rivi r: rivit){
			merkitse(r, sarjaid, vaihe, kuitatut);
			merkitse_osittain(r, sarjaid, vaihe, osittaiset);
		}
		if(avattu != null && avattu.rivi != null){
			merkitse(avattu.rivi, sarjaid, vaihe, kuitatut);
			merkitse_osittain(avattu.rivi, sarjaid, vaihe, osittaiset);
		}
	}

	private static void merkitse_osittain(Rivi r, String sarjaid, String vaihe, HashMap<String, String> osittaiset) {
		if(!sarjaid.equals(r.tilaussarjaid)){
			return;
		}
		String tieto = osittaiset.get(r.oviid);
		if(tieto == null){
			r.osittaiset.remove(vaihe);
		}
		else {
			r.osittaiset.put(vaihe, tieto);
		}
	}

	private static void merkitse(Rivi r, String sarjaid, String vaihe, HashMap<String, String> kuitatut) {
		if(!sarjaid.equals(r.tilaussarjaid)){
			return;
		}
		String tieto = kuitatut.get(r.oviid);
		if(tieto == null){
			r.kuittaukset.remove(vaihe);
		}
		else {
			r.kuittaukset.put(vaihe, tieto);
		}
	}

	// ------------------------------------------------------------------
	// Tekijä (työntekijä): tabletilla on työpistekohtainen tai yhteinen tunnus, joten kuittaaja valitaan listasta
	// ------------------------------------------------------------------

	/** Työntekijät ovat tuotannonohjauksen tietokannassa (Form "Tyontekija", kentät etunimi, sukunimi). */
	public static final String TYONTEKIJAKANTA = "edux/tuotanto.nsf";
	private static List<String> tyontekijat_muisti = null;
	private static long tyontekijat_haettu = 0;

	/**
	 * Työntekijöiden nimet "Etunimi Sukunimi" aakkosjärjestyksessä, 10 min välimuisti kaikille käyttäjille.
	 * @param s sessionAsSigner (tabletin tunnuksella ei välttämättä ole lukuoikeutta työntekijätietoihin)
	 */
	public static synchronized List<String> tyontekijat(lotus.domino.Session s) {
		long nyt = System.currentTimeMillis();
		if(tyontekijat_muisti != null && nyt - tyontekijat_haettu < 10 * 60 * 1000L){
			return tyontekijat_muisti;
		}
		List<String> nimet = new Vector<String>();
		Database db = null;
		lotus.domino.DocumentCollection dc = null;
		try {
			db = s.getDatabase("", TYONTEKIJAKANTA);
			if(db != null && db.isOpen()){
				dc = db.search("Form = \"Tyontekija\"");
				Document d = dc.getFirstDocument();
				while(d != null){
					String nimi = (d.getItemValueString("etunimi") + " " + d.getItemValueString("sukunimi")).trim().replaceAll("\\s+", " ");
					if(!"".equals(nimi) && !nimet.contains(nimi)){
						nimet.add(nimi);
					}
					Document seuraava = dc.getNextDocument(d);
					kierrata(d);
					d = seuraava;
				}
			}
		}
		catch(Exception e){
			System.out.println("Tyolappu.tyontekijat: " + e);
		}
		finally {
			kierrata(dc);
			kierrata(db);
		}
		Collections.sort(nimet, java.text.Collator.getInstance(new Locale("fi", "FI")));
		tyontekijat_muisti = nimet;
		tyontekijat_haettu = nyt;
		return nimet;
	}

	/**
	 * Kuittaajan nimi: valittu tekijä. Jos työntekijälistaa ei saada, käytetään tabletin tunnusta.
	 * "" = tekijää ei ole valittu (kuittaus pyytää valitsemaan).
	 */
	public static String kuittaaja(Object tekija, String kayttaja, lotus.domino.Session s) {
		String t = tekija == null ? "" : String.valueOf(tekija).trim();
		if(!"".equals(t)){
			return t;
		}
		return tyontekijat(s).isEmpty() ? (kayttaja == null ? "" : kayttaja) : "";
	}

	// ------------------------------------------------------------------
	// Tallennetut dokumentit (käyttää myös Tyolappu_luonti)
	// ------------------------------------------------------------------

	/** Dokumentin UNID avaimesta, esim. "ovi|<oviid>": MD5 heksana (32 merkkiä). */
	static String unid(String avain) throws Exception {
		byte[] tiiviste = MessageDigest.getInstance("MD5").digest(("tyolappu|" + avain).getBytes("UTF-8"));
		StringBuilder s = new StringBuilder();
		for(int i = 0; i < tiiviste.length; ++i){
			String h = Integer.toHexString(tiiviste[i] & 0xff).toUpperCase();
			s.append(h.length() == 1 ? "0" + h : h);
		}
		return s.toString();
	}

	/** Palauttaa dokumentin tai null, jos sitä ei ole. */
	static Document hae_dokumentti(Database db, String avain) throws Exception {
		try {
			Document doc = db.getDocumentByUNID(unid(avain));
			if(doc != null && (doc.isDeleted() || !doc.isValid())){
				return null;
			}
			return doc;
		}
		catch(lotus.domino.NotesException e){
			return null;	// ei löydy
		}
	}

	/** Palauttaa olemassa olevan dokumentin tai luo uuden (tallentamatta) annetulla avaimella. */
	static Document hae_tai_luo(Database db, String avain, String form) throws Exception {
		Document doc = hae_dokumentti(db, avain);
		if(doc != null){
			return doc;
		}
		doc = db.createDocument();
		doc.setUniversalID(unid(avain));
		doc.replaceItemValue("Form", form);
		doc.replaceItemValue("avain", avain);
		// Authors-kenttä: kaikki Author-tason käyttäjät saavat muokata (kuittaus toisen tabletin jälkeen)
		Item muokkaajat = doc.replaceItemValue("Muokkaajat", "*");
		muokkaajat.setAuthors(true);
		return doc;
	}

	/** Lukee moniarvoisen tekstikentän; tyhjät arvot jätetään pois. */
	static List<String> lue_lista(Document doc, String kentta) throws Exception {
		List<String> lista = new Vector<String>();
		Vector<?> arvot = doc.getItemValue(kentta);
		if(arvot != null){
			for(Object o: arvot){
				if(o != null && !"".equals(o.toString())){
					lista.add(o.toString());
				}
			}
		}
		return lista;
	}

	/** Kirjoittaa moniarvoisen tekstikentän ei-summary-kenttänä (tilaa 64 kt, summary-kentässä vain 32 kt). */
	static void kirjoita_lista(Document doc, String kentta, List<String> arvot) throws Exception {
		Vector<String> v = new Vector<String>(arvot);
		if(v.size() == 0){
			v.add("");
		}
		Item item = doc.replaceItemValue(kentta, v);
		item.setSummary(false);
	}

	/** Lukee oven työlapun TyolappuOvi-dokumentista. */
	static Ovitiedot lue_ovitiedot(Document doc) throws Exception {
		Ovitiedot t = new Ovitiedot();
		Rivi r = new Rivi();
		r.oviid = doc.getItemValueString("oviid");
		r.tilaussarjaid = doc.getItemValueString("tilaussarjaid");
		r.tilaussarja = doc.getItemValueString("tilaussarja");
		r.tilausnumero = doc.getItemValueString("tilausnumero");
		r.rivinumero = doc.getItemValueInteger("rivinumero");
		r.merkki = doc.getItemValueString("merkki");
		r.ovimalli = doc.getItemValueString("ovimalli");
		r.koko = doc.getItemValueString("koko");
		r.katisyys = doc.getItemValueString("katisyys");
		r.kpl = doc.getItemValueInteger("kpl");
		r.viivakoodi = doc.getItemValueString("viivakoodi");
		t.rivi = r;
		t.rakenne = doc.getItemValueString("rakenne");
		t.tuotantoviikko = doc.getItemValueString("tuotantoviikko");
		t.littera = doc.getItemValueString("littera");
		t.asiakas = doc.getItemValueString("asiakas");
		t.saranat = doc.getItemValueString("saranat");
		t.karmivari = doc.getItemValueString("karmivari");
		t.mallikuva = doc.getItemValueString("mallikuva");
		t.ulkovari = doc.getItemValueString("ulkovari");
		t.sisavari = doc.getItemValueString("sisavari");
		t.ulkovari_hex = doc.getItemValueString("ulkovari_hex");
		t.sisavari_hex = doc.getItemValueString("sisavari_hex");
		t.luotu = doc.getItemValueString("luotu");
		t.huomiot = lue_lista(doc, "huomiot");
		t.varusteet = lue_lista(doc, "varusteet");
		Osio osio = null;
		for(String rivi: lue_lista(doc, "osiot")){
			if(rivi.startsWith("#")){
				osio = new Osio();
				osio.otsikko = rivi.substring(1);
				t.osiot.add(osio);
			}
			else if(osio != null){
				Kohta k = new Kohta();
				int i = rivi.indexOf('\t');
				k.otsikko = i < 0 ? "" : rivi.substring(0, i);
				k.arvo = i < 0 ? rivi : rivi.substring(i + 1);
				osio.kohdat.add(k);
			}
		}
		t.katisyyskuva = doc.getItemValueString("katisyyskuva");
		t.kilpikuva = doc.getItemValueString("kilpikuva");
		t.mittakuva_pdf = doc.hasItem("mittakuvapdf");
		if(doc.hasItem("mittakuvasvg")){
			try {
				byte[] svg = doc.getItemValueCustomDataBytes("mittakuvasvg", "svg");
				if(svg != null && svg.length > 0){
					t.mittakuva_svg = new String(svg, "UTF-8");
				}
			}
			catch(Exception e){
				t.mittakuva_svg = "";
			}
		}
		if(doc.hasItem("mittakuva")){
			byte[] png = doc.getItemValueCustomDataBytes("mittakuva", "png");
			if(png != null && png.length > 0){
				t.mittakuva = "data:image/png;base64," + javax.xml.bind.DatatypeConverter.printBase64Binary(png);
			}
		}
		return t;
	}

	/** Kirjoittaa oven työlapun TyolappuOvi-dokumenttiin (ei tallenna). */
	static void kirjoita_ovitiedot(Document doc, Ovitiedot t, byte[] mittakuva_png) throws Exception {
		kirjoita_ovitiedot(doc, t, mittakuva_png, null, null);
	}

	/** Kirjoittaa oven työlapun TyolappuOvi-dokumenttiin (ei tallenna); mittakuva sekä kuvana että PDF:nä. */
	static void kirjoita_ovitiedot(Document doc, Ovitiedot t, byte[] mittakuva_png, byte[] mittakuva_pdf) throws Exception {
		kirjoita_ovitiedot(doc, t, mittakuva_png, mittakuva_pdf, null);
	}

	/** Kuten yllä, lisäksi mittakuva SVG:nä (näytetään suoraan työlappusivulla). */
	static void kirjoita_ovitiedot(Document doc, Ovitiedot t, byte[] mittakuva_png, byte[] mittakuva_pdf, byte[] mittakuva_svg) throws Exception {
		if(doc.hasItem("mittakuvasvg")){
			doc.removeItem("mittakuvasvg");
		}
		if(mittakuva_svg != null && mittakuva_svg.length > 0 && mittakuva_svg.length < 60000){
			doc.replaceItemValueCustomDataBytes("mittakuvasvg", "svg", mittakuva_svg);
		}
		Rivi r = t.rivi;
		doc.replaceItemValue("katisyyskuva", t.katisyyskuva);
		doc.replaceItemValue("kilpikuva", t.kilpikuva);
		doc.replaceItemValue("oviid", r.oviid);
		doc.replaceItemValue("tilaussarjaid", r.tilaussarjaid);
		doc.replaceItemValue("tilaussarja", r.tilaussarja);
		doc.replaceItemValue("tilausnumero", r.tilausnumero);
		doc.replaceItemValue("rivinumero", new Integer(r.rivinumero));
		doc.replaceItemValue("merkki", r.merkki);
		doc.replaceItemValue("ovimalli", r.ovimalli);
		doc.replaceItemValue("koko", r.koko);
		doc.replaceItemValue("katisyys", r.katisyys);
		doc.replaceItemValue("kpl", new Integer(r.kpl));
		doc.replaceItemValue("viivakoodi", r.viivakoodi);
		doc.replaceItemValue("rakenne", t.rakenne);
		doc.replaceItemValue("tuotantoviikko", t.tuotantoviikko);
		doc.replaceItemValue("littera", t.littera);
		doc.replaceItemValue("asiakas", t.asiakas);
		doc.replaceItemValue("saranat", t.saranat);
		doc.replaceItemValue("karmivari", t.karmivari);
		doc.replaceItemValue("mallikuva", t.mallikuva);
		doc.replaceItemValue("ulkovari", t.ulkovari);
		doc.replaceItemValue("sisavari", t.sisavari);
		doc.replaceItemValue("ulkovari_hex", t.ulkovari_hex);
		doc.replaceItemValue("sisavari_hex", t.sisavari_hex);
		doc.replaceItemValue("luotu", t.luotu);
		kirjoita_lista(doc, "huomiot", t.huomiot);
		kirjoita_lista(doc, "varusteet", t.varusteet);
		List<String> osiorivit = new Vector<String>();
		for(Osio o: t.osiot){
			osiorivit.add("#" + siisti(o.otsikko));
			for(Kohta k: o.kohdat){
				osiorivit.add(siisti(k.otsikko) + "\t" + siisti(k.arvo));
			}
		}
		kirjoita_lista(doc, "osiot", osiorivit);
		if(doc.hasItem("mittakuva")){
			doc.removeItem("mittakuva");
		}
		// kentän enimmäiskoko on 64 kt; isompi kuva jätetään pois
		if(mittakuva_png != null && mittakuva_png.length > 0 && mittakuva_png.length < 60000){
			doc.replaceItemValueCustomDataBytes("mittakuva", "png", mittakuva_png);
		}
		if(doc.hasItem("mittakuvapdf")){
			doc.removeItem("mittakuvapdf");
		}
		if(mittakuva_pdf != null && mittakuva_pdf.length > 0 && mittakuva_pdf.length < 60000){
			doc.replaceItemValueCustomDataBytes("mittakuvapdf", "pdf", mittakuva_pdf);
		}
	}

	/** Mittakuva.xsp: oven tallennettu mittakuva-PDF tai null, jos sitä ei ole. Ei laskentaa, vain luku. */
	public static byte[] mittakuva_pdf(String oviid) {
		if(oviid == null || "".equals(oviid.trim())){
			return null;
		}
		Document doc = null;
		try {
			doc = hae_dokumentti(new Basics().getDatabase(), "ovi|" + oviid.trim());
			if(doc == null || !doc.hasItem("mittakuvapdf")){
				return null;
			}
			return doc.getItemValueCustomDataBytes("mittakuvapdf", "pdf");
		}
		catch(Throwable e){
			e.printStackTrace();
			return null;
		}
		finally {
			kierrata(doc);
		}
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

	/**
	 * Pintakuvan (viilu, laminaatti) dokumentin UNID värin nimestä, "" jos väri puuttuu. Kuva on liitteenä
	 * pinta.jpg Form "Pintakuva" -dokumentissa (Varikoodit.xsp), osoite suhteessa sivuun: 0/<UNID>/$FILE/pinta.jpg.
	 * Sivu kokeilee kuvaa selaimessa; jos sitä ei ole, käytetään värikoodia.
	 */
	public static String pinta_id(String vari) {
		String avain = varin_avain(vari);
		if("".equals(avain)){
			return "";
		}
		try {
			return unid("pinta|" + avain);
		}
		catch(Exception e){
			return "";
		}
	}

	/** Pintakuvan osoite suhteessa tietokannan XPageen, "" jos väri puuttuu. */
	public static String pinta_osoite(String vari) {
		String id = pinta_id(vari);
		return "".equals(id) ? "" : "0/" + id + "/$FILE/pinta.jpg";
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
	// Lajittelu ja apumetodit
	// ------------------------------------------------------------------

	/** Uusin viikko ensin, "muut" viimeisenä. */
	private static final Comparator<String> VIIKKOJARJESTYS = new Viikkojarjestys();

	private static class Viikkojarjestys implements Comparator<String>, Serializable {
		private static final long serialVersionUID = 1L;
		public int compare(String a, String b) {
			return jarjestysluku(b) - jarjestysluku(a);
		}
		private static int jarjestysluku(String avain) {
			try {
				int i = avain.indexOf('-');
				return Integer.parseInt(avain.substring(0, i)) * 100 + Integer.parseInt(avain.substring(i + 1));
			}
			catch(Exception e){
				return 0;
			}
		}
	}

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

	/** Poistaa sarkaimet ja rivinvaihdot, jotta arvon voi tallentaa sarkaimella eroteltuun riviin. */
	static String siisti(String s) {
		if(s == null){
			return "";
		}
		return s.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ').trim();
	}

	static void kierrata(lotus.domino.Base olio) {
		if(olio != null){
			try {
				olio.recycle();
			}
			catch(Exception e){
				// ei merkitystä
			}
		}
	}
}
