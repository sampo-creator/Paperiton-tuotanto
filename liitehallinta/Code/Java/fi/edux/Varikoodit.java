package fi.edux;

import java.io.Serializable;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Vector;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;

import fi.sentatel.notesorm.Basics;

/**
 * Värikoodit.xsp-sivun bean: ovien värien nimet ja niiden #RRGGBB-koodit.
 *
 * Värikoodi on Asetus-dokumentissa (Form "Asetus"): Avain = vari_<värin nimi>, Arvo = #RRGGBB
 * (avain muodostetaan Tyolappu.varin_avain-metodilla, esim. "RAL 7016" -> vari_ral_7016).
 * Tablettisivu käyttää koodia värilaattaan ja oven värikuvaan.
 *
 * Sivulla näkyvät
 *  - kaikki värit, joita luoduissa tabletin työlapuissa (Form TyolappuOvi) on käytetty, ja
 *  - kaikki jo tallennetut vari_-asetukset.
 * Tallennettaessa koodi päivitetään myös valmiisiin työlappuihin, joten niitä ei tarvitse luoda uudelleen.
 *
 * faces-config.xml: managed bean "Varikoodit", luokka fi.edux.Varikoodit, scope view.
 */
public class Varikoodit implements Serializable {
	private static final long serialVersionUID = 1L;

	private static final String FORM_ASETUS = "Asetus";
	private static final String ETULIITE = "vari_";

	/** Yksi väri sivulla. */
	public static class Vari implements Serializable {
		private static final long serialVersionUID = 1L;
		String nimi = "";
		String avain = "";
		String koodi = "";
		String tallennettu = "";
		int ovia;

		public String getNimi() { return nimi; }
		public String getAvain() { return avain; }
		public String getKoodi() { return koodi; }
		public void setKoodi(String koodi) { this.koodi = koodi == null ? "" : koodi.trim(); }
		public int getOvia() { return ovia; }
		public boolean isPuuttuu() { return "".equals(tallennettu); }
		/** Pintakuvan (viilu/laminaatti) osoite; kuvaa ei välttämättä ole (sivu piilottaa puuttuvan). */
		public String getPinta_osoite() { return Tyolappu.pinta_osoite(nimi); }

		/** Värivalitsimen arvo (selain vaatii muodon #rrggbb). */
		public String getPoimija() {
			String k = normalisoi(koodi);
			return k == null || "".equals(k) ? "#ffffff" : k.toLowerCase();
		}

		/** Värilaatan tyyli; tyhjä, jos koodi ei ole kelvollinen. */
		public String getLaatta() {
			String k = normalisoi(koodi);
			return k == null || "".equals(k) ? "" : "background:" + k + ";";
		}
	}

	private List<Vari> varit = new Vector<Vari>();
	private String viesti = "";
	private boolean vain_puuttuvat = false;

	public Varikoodit() {
		lataa();
	}

	public String getViesti() { return viesti; }
	public boolean isVain_puuttuvat() { return vain_puuttuvat; }
	public void setVain_puuttuvat(boolean b) { vain_puuttuvat = b; }

	public List<Vari> getVarit() {
		if(!vain_puuttuvat){
			return varit;
		}
		List<Vari> lista = new Vector<Vari>();
		for(Vari v: varit){
			if(v.isPuuttuu()){
				lista.add(v);
			}
		}
		return lista;
	}

	public int getPuuttuvia() {
		int n = 0;
		for(Vari v: varit){
			if(v.isPuuttuu()){
				++n;
			}
		}
		return n;
	}

	/** Lukee käytetyt värit työlapuista ja tallennetut koodit Asetus-dokumenteista. */
	public void lataa() {
		viesti = "";
		LinkedHashMap<String, Vari> avaimittain = new LinkedHashMap<String, Vari>();
		DocumentCollection dc = null;
		try {
			Database db = new Basics().getDatabase();

			// käytetyt värit
			dc = db.search("Form = \"" + Tyolappu.FORM_OVI + "\"");
			Document doc = dc.getFirstDocument();
			while(doc != null){
				lisaa_kaytto(avaimittain, doc.getItemValueString("ulkovari"));
				lisaa_kaytto(avaimittain, doc.getItemValueString("sisavari"));
				Document seuraava = dc.getNextDocument(doc);
				Tyolappu.kierrata(doc);
				doc = seuraava;
			}
			Tyolappu.kierrata(dc);

			// tallennetut koodit
			dc = db.search("@Begins(@LowerCase(@Trim(@Text(Avain))); \"" + ETULIITE + "\")");
			doc = dc.getFirstDocument();
			while(doc != null){
				String avain = doc.getItemValueString("Avain").trim().toLowerCase();
				String arvo = doc.getItemValueString("Arvo").trim();
				Vari v = avaimittain.get(avain);
				if(v == null){
					v = new Vari();
					v.avain = avain;
					v.nimi = avain.substring(ETULIITE.length()).replace('_', ' ').toUpperCase();
					avaimittain.put(avain, v);
				}
				v.koodi = arvo;
				v.tallennettu = arvo;
				Document seuraava = dc.getNextDocument(doc);
				Tyolappu.kierrata(doc);
				doc = seuraava;
			}
		}
		catch(Throwable e){
			e.printStackTrace();
			viesti = "Värien lataus epäonnistui: " + e;
		}
		finally {
			Tyolappu.kierrata(dc);
		}
		varit = new Vector<Vari>(avaimittain.values());
		// puuttuvat ensin, sitten käytetyimmät
		Collections.sort(varit, new Jarjestys());
	}

	private static class Jarjestys implements Comparator<Vari>, Serializable {
		private static final long serialVersionUID = 1L;
		public int compare(Vari a, Vari b) {
			if(a.isPuuttuu() != b.isPuuttuu()){
				return a.isPuuttuu() ? -1 : 1;
			}
			if(a.ovia != b.ovia){
				return b.ovia - a.ovia;
			}
			return a.nimi.compareToIgnoreCase(b.nimi);
		}
	}

	private static void lisaa_kaytto(HashMap<String, Vari> avaimittain, String vari) {
		String avain = Tyolappu.varin_avain(vari);
		if("".equals(avain)){
			return;
		}
		Vari v = avaimittain.get(avain);
		if(v == null){
			v = new Vari();
			v.avain = avain;
			v.nimi = vari.trim();
			avaimittain.put(avain, v);
		}
		v.ovia++;
	}

	/**
	 * Tallentaa muuttuneet koodit Asetus-dokumentteihin ja päivittää ne valmiisiin työlappuihin.
	 * Tyhjä koodi poistaa värin koodin (laatta ja värikuva näytetään ilman väriä).
	 */
	public void tallenna() {
		viesti = "";
		HashMap<String, String> muuttuneet = new HashMap<String, String>();
		List<String> virheelliset = new Vector<String>();
		for(Vari v: varit){
			String k = normalisoi(v.koodi);
			if(k == null){
				virheelliset.add(v.nimi + " (" + v.koodi + ")");
				continue;
			}
			if(!k.equalsIgnoreCase(v.tallennettu)){
				muuttuneet.put(v.avain, k);
			}
		}
		if(virheelliset.size() > 0){
			viesti = "Tarkista koodit, muoto on #RRGGBB: " + virheelliset;
			return;
		}
		if(muuttuneet.size() == 0){
			viesti = "Ei muutoksia.";
			return;
		}
		int tyolappuja = 0;
		DocumentCollection dc = null;
		try {
			Database db = new Basics().getDatabase();
			for(java.util.Map.Entry<String, String> e: muuttuneet.entrySet()){
				tallenna_asetus(db, e.getKey(), e.getValue());
			}
			Asetukset.tyhjenna_valimuisti();

			// valmiit työlaput
			dc = db.search("Form = \"" + Tyolappu.FORM_OVI + "\"");
			Document doc = dc.getFirstDocument();
			while(doc != null){
				boolean muuttui = paivita_koodi(doc, "ulkovari", "ulkovari_hex", muuttuneet);
				muuttui = paivita_koodi(doc, "sisavari", "sisavari_hex", muuttuneet) || muuttui;
				if(muuttui){
					doc.save(true, false);
					++tyolappuja;
				}
				Document seuraava = dc.getNextDocument(doc);
				Tyolappu.kierrata(doc);
				doc = seuraava;
			}
			viesti = "Tallennettu " + muuttuneet.size() + (muuttuneet.size() == 1 ? " väri" : " väriä")
					+ ", päivitetty " + tyolappuja + (tyolappuja == 1 ? " työlappu." : " työlappua.");
		}
		catch(Throwable e){
			e.printStackTrace();
			viesti = "Tallennus epäonnistui: " + e;
		}
		finally {
			Tyolappu.kierrata(dc);
		}
		String tulos = viesti;
		lataa();
		if("".equals(viesti) || viesti.equals(tulos)){
			viesti = tulos;
		}
	}

	private static boolean paivita_koodi(Document doc, String varikentta, String koodikentta, HashMap<String, String> muuttuneet) throws Exception {
		String uusi = muuttuneet.get(Tyolappu.varin_avain(doc.getItemValueString(varikentta)));
		if(uusi == null || uusi.equals(doc.getItemValueString(koodikentta))){
			return false;
		}
		doc.replaceItemValue(koodikentta, uusi);
		return true;
	}

	private static void tallenna_asetus(Database db, String avain, String koodi) throws Exception {
		DocumentCollection dc = db.search("@LowerCase(@Trim(@Text(Avain))) = \"" + avain.replace("\"", "") + "\"");
		try {
			Document doc = dc.getFirstDocument();
			if(doc == null){
				doc = db.createDocument();
				doc.replaceItemValue("Form", FORM_ASETUS);
				doc.replaceItemValue("Avain", avain);
				doc.replaceItemValue("AsetusID", doc.getUniversalID());
			}
			doc.replaceItemValue("Arvo", koodi);
			doc.save(true, false);
			Tyolappu.kierrata(doc);
		}
		finally {
			Tyolappu.kierrata(dc);
		}
	}

	/** "#383e42", "383E42" -> "#383E42"; "" -> ""; virheellinen -> null. */
	// ------------------------------------------------------------------
	// Pintakuvat (viilu, laminaatti): kuva korvaa värin työlapun laatassa ja oven kuvassa
	// ------------------------------------------------------------------

	private static final String FORM_PINTA = "Pintakuva";
	private static final long PINTA_MAX = 3L * 1024 * 1024;

	/** Valitsimen arvot: "nimi|nimi" kaikille väreille. */
	public List<String> getPinta_valinnat() {
		List<String> l = new Vector<String>();
		for(Vari v: varit){
			l.add(v.nimi + "|" + v.nimi);
		}
		return l;
	}

	/**
	 * Tallentaa värille pintakuvan (jpg/png) Form "Pintakuva" -dokumenttiin liitteeksi pinta.jpg.
	 * Dokumentin UNID tulee värin nimestä (Tyolappu.pinta_id), joten työlappuja ei tarvitse luoda uudelleen.
	 * @param tiedosto palvelimelle ladattu tiedosto (xp:fileUpload, getServerFile())
	 */
	public void tallenna_pinta(String vari, java.io.File tiedosto, String alkuperainen_nimi) {
		viesti = "";
		if(vari == null || "".equals(vari.trim()) || "".equals(Tyolappu.varin_avain(vari))){
			viesti = "Valitse väri, jolle kuva tallennetaan.";
			return;
		}
		if(tiedosto == null || !tiedosto.exists() || tiedosto.length() == 0){
			viesti = "Valitse kuvatiedosto.";
			return;
		}
		String nimi = alkuperainen_nimi == null ? "" : alkuperainen_nimi.toLowerCase();
		if(!(nimi.endsWith(".jpg") || nimi.endsWith(".jpeg") || nimi.endsWith(".png"))){
			viesti = "Kuvan pitää olla jpg- tai png-tiedosto.";
			return;
		}
		if(tiedosto.length() > PINTA_MAX){
			viesti = "Kuva on liian suuri (enintään 3 Mt). Pienennä kuvaa, n. 500 x 500 px riittää.";
			return;
		}
		java.io.File kansio = null;
		java.io.File kopio = null;
		try {
			Database db = new Basics().getDatabase();
			String avain = Tyolappu.varin_avain(vari);
			Document doc = Tyolappu.hae_tai_luo(db, "pinta|" + avain, FORM_PINTA);
			poista_liitteet(doc);
			// liite nimetään aina pinta.jpg, jotta osoite on vakio (selain tunnistaa png:n sisällöstä)
			kansio = new java.io.File(System.getProperty("java.io.tmpdir"), "pinta" + System.nanoTime());
			kansio.mkdirs();
			kopio = new java.io.File(kansio, "pinta.jpg");
			kopioi(tiedosto, kopio);
			lotus.domino.RichTextItem rt = doc.createRichTextItem("Tiedosto");
			rt.embedObject(lotus.domino.EmbeddedObject.EMBED_ATTACHMENT, "", kopio.getAbsolutePath(), null);
			doc.replaceItemValue("Avain", avain);
			doc.replaceItemValue("Vari", vari);
			doc.save(true, false);
			viesti = "Pintakuva tallennettu värille " + vari + ". Päivitä työlappusivu (Ctrl+F5).";
		}
		catch(Exception e){
			e.printStackTrace();
			viesti = "Pintakuvan tallennus epäonnistui: " + e;
		}
		finally {
			if(kopio != null) kopio.delete();
			if(kansio != null) kansio.delete();
		}
	}

	/** Poistaa värin pintakuvan, jolloin työlapulla käytetään taas värikoodia. */
	public void poista_pinta(String vari) {
		viesti = "";
		try {
			Document doc = Tyolappu.hae_dokumentti(new Basics().getDatabase(), "pinta|" + Tyolappu.varin_avain(vari));
			if(doc == null){
				viesti = "Värillä " + vari + " ei ole pintakuvaa.";
				return;
			}
			doc.remove(true);
			viesti = "Pintakuva poistettu väriltä " + vari + ".";
		}
		catch(Exception e){
			e.printStackTrace();
			viesti = "Pintakuvan poisto epäonnistui: " + e;
		}
	}

	private static void poista_liitteet(Document doc) throws Exception {
		if(doc.hasItem("Tiedosto")){
			doc.removeItem("Tiedosto");
		}
		while(doc.hasItem("$FILE")){
			doc.removeItem("$FILE");
		}
	}

	private static void kopioi(java.io.File mista, java.io.File mihin) throws java.io.IOException {
		java.io.InputStream in = new java.io.FileInputStream(mista);
		java.io.OutputStream out = new java.io.FileOutputStream(mihin);
		try {
			byte[] b = new byte[8192];
			int n;
			while((n = in.read(b)) > 0){
				out.write(b, 0, n);
			}
		}
		finally {
			in.close();
			out.close();
		}
	}

	static String normalisoi(String koodi) {
		String k = koodi == null ? "" : koodi.trim();
		if("".equals(k)){
			return "";
		}
		if(!k.startsWith("#")){
			k = "#" + k;
		}
		return k.matches("#[0-9A-Fa-f]{6}") ? k.toUpperCase() : null;
	}
}
