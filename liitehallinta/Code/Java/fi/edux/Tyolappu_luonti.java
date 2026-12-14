package fi.edux;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;

import lotus.domino.Database;
import lotus.domino.Document;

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
import fi.edux.Tyolappu.Kohta;
import fi.edux.Tyolappu.Osio;
import fi.edux.Tyolappu.Ovitiedot;
import fi.edux.Tyolappu.Rivi;
import fi.sentatel.notesorm.Basics;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.Tietokantaolio;

/**
 * Luo tabletin työlaput valmiiksi (Tyolappu.xsp).
 *
 * Kutsutaan Työlaput-sivuilta painikkeesta "Tabletin työlaput"
 * (Liitehallinta_uusi.tabletin_tyolaput ja tabletin_tyolaput_jatka, sama myös Tyolaput_viikko-sivulla).
 * Luonti tehdään pienissä erissä: sivu kutsuu jatka-metodia uudelleen, kunnes kaikki ovet on käsitelty,
 * ja näyttää edistymisen. Näin yksikään pyyntö ei kestä kauan eikä selain jää lataamaan.
 * Kaikki hidas työ tehdään täällä: oven tiedot luetaan samalla koodilla kuin kokoonpanoluettelon
 * PDF, mittakuva piirretään kuvaksi ja tulos tallennetaan dokumentteihin. Tabletti vain avaa ne.
 * Dokumenttien rakenne on kuvattu Tyolappu-luokan alussa.
 *
 * Jos tilaus muuttuu, työlaput luodaan uudelleen samalla painikkeella; vanha korvautuu.
 * Kuittaukset säilyvät, koska ne ovat omissa dokumenteissaan.
 */
public class Tyolappu_luonti {

	private static final String KYLLA = "Kyllä";
	/** Sarjan tunniste oville, joilla ei ole tilaussarjaa. */
	private static final String EI_SARJAA = "eisarjaa";

	private Tyolappu_luonti() {
	}

	/** Yhden pyynnön aikana käytettävä aika. Luonti jatkuu seuraavassa pyynnössä, kunnes kaikki on tehty. */
	private static final long ERAN_KESTO_MS = 6000;
	private static final long VALIMUISTI_MS = 10L * 60 * 1000;

	// Isot näkymähaut pidetään muistissa erien välillä.
	private static List<Tietokantaolio> lasirakenteet_uudet = null;
	private static List<Tietokantaolio> lasirakenteet_vanhat = null;
	private static HashMap<String, List<Tietokantaolio>> lasikoot = null;
	private static HashMap<String, String[]> sarjatiedot = new HashMap<String, String[]>();
	private static long valimuisti_luettu = 0;

	// ------------------------------------------------------------------
	// Pysäytys (Pysayta.xsp)
	// ------------------------------------------------------------------
	// Staattiset kentät ovat tietokantakohtaisia: jokaisella NSF:llä on oma XPages-sovelluksensa.

	/** Ennen tätä hetkeä (ms) aloitetut luonnit pysähtyvät seuraavan oven kohdalla. */
	private static volatile long pysaytetty_ms = 0;
	/** Käynnissä olevat luonnit: tunniste -> tila. */
	private static final ConcurrentHashMap<String, Tila> ajot = new ConcurrentHashMap<String, Tila>();

	/** Pysäyttää kaikki tämän tietokannan käynnissä olevat luonnit. @return pysäytettyjen määrä */
	public static int pysayta_kaikki(String kuka) {
		pysaytetty_ms = System.currentTimeMillis();
		int n = 0;
		for(Tila t: ajot.values()){
			if(t.isKesken()){
				t.keskeytys = "pysäytetty (" + kuka + ")";
				++n;
			}
		}
		loki("kaikki luonnit pysäytetty, pysäyttäjä " + kuka + ", " + n + " kpl");
		return n;
	}

	/** Käynnissä olevat luonnit tekstinä Pysayta-sivulle. */
	public static List<String> kaynnissa_olevat() {
		List<String> lista = new Vector<String>();
		long nyt = System.currentTimeMillis();
		for(Tila t: ajot.values()){
			if(!t.isKesken() && nyt - t.viimeksi > 10L * 60 * 1000){
				ajot.remove(t.tunniste);	// valmis ja vanha: pois listalta
				continue;
			}
			String s = t.kayttaja + ", aloitettu " + t.aika + ": " + (t.luotu + t.virheita) + " / " + t.yhteensa + " ovea";
			if(!t.isKesken()){
				s += "".equals(t.keskeytys) ? " (valmis)" : " (keskeytetty: " + t.keskeytys + ")";
			}
			else if(t.eran_alku > 0){
				s += ", erä käynnissä " + ((nyt - t.eran_alku) / 1000) + " s";
			}
			else {
				s += ", odottaa seuraavaa erää (viimeksi " + ((nyt - t.viimeksi) / 1000) + " s sitten)";
			}
			lista.add(s);
		}
		return lista;
	}

	private static String kayttaja() {
		try {
			return new Basics().getSession().getEffectiveUserName();
		}
		catch(Throwable e){
			return "?";
		}
	}

	/** Käynnissä olevan luonnin tila. Säilyy sivun beanissa pyyntöjen välillä. */
	public static class Tila implements Serializable {
		private static final long serialVersionUID = 1L;
		Vector<String> jonossa = new Vector<String>();
		int yhteensa;
		int luotu;
		int virheita;
		String ensimmainen_virhe = "";
		String aika = "";
		boolean kaikki_listan_ovet;
		long alku = System.currentTimeMillis();
		Vector<String> sarjat = new Vector<String>();
		String keskeytys = "";
		String tunniste = Long.toString(System.nanoTime());
		String kayttaja = "";
		/** milloin käynnissä oleva erä alkoi (ms), 0 = ei erää käynnissä */
		volatile long eran_alku = 0;
		volatile long viimeksi = System.currentTimeMillis();
		/** Luotavat ovet muistissa (ei tallennu sivun tilaan). */
		transient HashMap<String, Ovi2> ovet;

		public String getTunniste() { return tunniste; }

		public boolean isKesken() { return jonossa.size() > 0 && "".equals(keskeytys); }

		public String getViesti() {
			if(yhteensa == 0){
				return "Listalla ei ole ovia. Hae ensin ovet.";
			}
			if(!"".equals(keskeytys)){
				return "Tabletin työlappujen luonti keskeytyi (" + luotu + " / " + yhteensa + " ovea ehdittiin luoda): " + keskeytys;
			}
			if(isKesken()){
				return "Luodaan tabletin työlappuja: " + (luotu + virheita) + " / " + yhteensa + " ovea. Älä sulje sivua.";
			}
			long kesto = (System.currentTimeMillis() - alku) / 1000;
			String viesti = "Tabletin työlaput luotu: " + luotu + (luotu == 1 ? " ovi, " : " ovea, ")
					+ sarjat.size() + (sarjat.size() == 1 ? " sarja" : " sarjaa") + " (" + kesto + " s).";
			if(kaikki_listan_ovet){
				viesti += " Yhtään ovea ei ollut valittu, joten luotiin kaikille listan oville.";
			}
			if(virheita > 0){
				viesti += " " + virheita + " ovea epäonnistui, ensimmäinen: " + ensimmainen_virhe;
			}
			return viesti;
		}
	}

	/**
	 * Aloittaa luonnin listan valituille oville; jos yhtään ei ole valittu, kaikille listan oville.
	 * Ei vielä luo mitään: varsinainen työ tehdään jatka-kutsuilla pienissä erissä,
	 * jotta sivu ei jää pitkäksi aikaa lataamaan.
	 */
	public static Tila aloita(List<Tietokantaolio> ovilista) {
		Tila tila = new Tila();
		Vector<String> valitut = new Vector<String>();
		Vector<String> kaikki = new Vector<String>();
		if(ovilista != null){
			for(Tietokantaolio olio: ovilista){
				if(!(olio instanceof Ovi2)){
					continue;
				}
				Ovi2 ovi = (Ovi2) olio;
				if(ENUMS.OVILUOKKA.EI_TUNNISTETTU.equals(ovi.getOviluokka())){
					continue;
				}
				kaikki.add(ovi.getFormID());
				if(KYLLA.equals(kentta(ovi, "valittu"))){
					valitut.add(ovi.getFormID());
				}
			}
		}
		tila.kaikki_listan_ovet = valitut.size() == 0;
		tila.jonossa = valitut.size() > 0 ? valitut : kaikki;
		tila.ovet = new HashMap<String, Ovi2>();
		if(ovilista != null){
			for(Tietokantaolio olio: ovilista){
				if(olio instanceof Ovi2 && tila.jonossa.contains(olio.getFormID())){
					tila.ovet.put(olio.getFormID(), (Ovi2) olio);
				}
			}
		}
		tila.yhteensa = tila.jonossa.size();
		tila.aika = new SimpleDateFormat("d.M.yyyy HH:mm", Locale.GERMAN).format(new Date());
		tila.kayttaja = kayttaja();
		siivoa_ajot();
		ajot.put(tila.tunniste, tila);
		return tila;
	}

	/**
	 * Käynnissä oleva luonti tunnisteella. Luonnin tila pidetään palvelimen muistissa eikä sivun
	 * tilassa: sivun tila ei välttämättä tallennu GET-päivityksessä, jolloin luonti alkaisi joka
	 * kerta alusta (usean oven luonti ei etene).
	 */
	public static Tila hae(String tunniste) {
		return tunniste == null ? null : ajot.get(tunniste);
	}

	/** Poistaa muistista valmiit yli 10 min vanhat ja hylätyt (ei jatkettu 30 min) luonnit. */
	private static void siivoa_ajot() {
		long nyt = System.currentTimeMillis();
		for(Tila t: ajot.values()){
			long ika = nyt - t.viimeksi;
			if((!t.isKesken() && ika > 10L * 60 * 1000) || ika > 30L * 60 * 1000){
				ajot.remove(t.tunniste);
			}
		}
	}

	/**
	 * Piirretäänkö mittakuva. Oletuksena EI: piirto tehdään AWT:llä (pdf-renderer), ja se voi olla
	 * Linux-palvelimella hyvin hidas tai jäädä jumiin. Kytketään päälle Asetus-dokumentilla
	 * Avain = tyolappu_mittakuva, Arvo = kyllä.
	 */
	private static boolean tee_mittakuva() {
		try {
			String arvo = Asetukset.hae_valinnainen("tyolappu_mittakuva");
			return arvo != null && (arvo.trim().equalsIgnoreCase("kyllä") || arvo.trim().equalsIgnoreCase("kylla") || "1".equals(arvo.trim()));
		}
		catch(Throwable e){
			return false;
		}
	}

	/** Kirjoittaa ajoitustiedon Dominon konsoliin (näkyy palvelimen lokissa). */
	static void loki(String teksti) {
		System.out.println("Tyolappu_luonti: " + teksti);
	}

	private static synchronized void lataa_valimuisti() {
		if(lasikoot != null && System.currentTimeMillis() - valimuisti_luettu < VALIMUISTI_MS){
			return;
		}
		long alku = System.currentTimeMillis();
		loki("haetaan lasirakennetiedot ja lasikoot...");
		lasirakenteet_vanhat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(
				TIETOKANTALUOKKA.LASIRAKENNETIEDOT,
				TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_KAIKKI,
				TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		lasirakenteet_uudet = TietokantaKasittely.hae_kaikki_oliot_nakymasta(
				TIETOKANTALUOKKA.LASIRAKENNETIEDOT,
				TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_YHDISTETTY,
				TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		lasikoot = Liite_kokoonpanoluettelo_PDF.hae_lasikootByOvimalliId();
		sarjatiedot = new HashMap<String, String[]>();
		valimuisti_luettu = System.currentTimeMillis();
		loki("lasirakennetiedot ja lasikoot haettu " + (valimuisti_luettu - alku) + " ms");
	}

	/** Luo työlappuja noin ERAN_KESTO_MS ajan ja palaa. Kutsutaan uudelleen, kunnes tila.isKesken() on false. */
	public static void jatka(Tila tila, List<Tietokantaolio> ovilista) {
		if(tila == null){
			return;
		}
		Tila muistissa = ajot.get(tila.tunniste);
		if(muistissa != null){
			tila = muistissa;
		}
		synchronized(tila) {
			jatka_era(tila, ovilista);
		}
	}

	private static void jatka_era(Tila tila, List<Tietokantaolio> ovilista) {
		if(!tila.isKesken()){
			return;
		}
		try {
			if(tila.alku < pysaytetty_ms){
				tila.keskeytys = "pysäytetty";
				return;
			}
			tila.eran_alku = System.currentTimeMillis();
			loki("erä alkaa, jonossa " + tila.jonossa.size() + " ovea");
			lataa_valimuisti();
			boolean mittakuva = tee_mittakuva();
			HashMap<String, Ovi2> ovet_idlla = tila.ovet != null ? tila.ovet : new HashMap<String, Ovi2>();
			if(tila.ovet == null && ovilista != null){
				for(Tietokantaolio olio: ovilista){
					if(olio instanceof Ovi2){
						ovet_idlla.put(olio.getFormID(), (Ovi2) olio);
					}
				}
			}
			HashMap<String, String> varikoodit = new HashMap<String, String>();
			// levynleikkuun ja katkonnan rivit (Levyluettelon laskenta muistissa olevaan Exceliin)
			Tyolappu_tyopisteet.Laskin tyopisteet = new Tyolappu_tyopisteet.Laskin();
			long loppu = System.currentTimeMillis() + ERAN_KESTO_MS;
			String aika = tila.aika;

			Database db = new Basics().getDatabase();
			// sarjaid -> sarjan uudet rivit; sarjaid -> nimi
			LinkedHashMap<String, List<Rivi>> sarjoittain = new LinkedHashMap<String, List<Rivi>>();
			HashMap<String, String> sarjojen_nimet = new HashMap<String, String>();
			// vanha sarjaid -> ovet, jotka ovat siirtyneet toiseen sarjaan
			HashMap<String, List<String>> siirtyneet = new HashMap<String, List<String>>();

			int kasitelty = 0;
			while(tila.jonossa.size() > 0 && (kasitelty == 0 || System.currentTimeMillis() < loppu)){
				if(tila.alku < pysaytetty_ms || !"".equals(tila.keskeytys)){
					if("".equals(tila.keskeytys)){
						tila.keskeytys = "pysäytetty";
					}
					loki("luonti pysäytetty, " + tila.luotu + " / " + tila.yhteensa + " ovea luotu");
					break;
				}
				String oviid = tila.jonossa.remove(0);
				++kasitelty;
				Ovi2 ovi = ovet_idlla.get(oviid);
				if(ovi == null){
					// lista on haettu uudelleen kesken luonnin
					++tila.virheita;
					if("".equals(tila.ensimmainen_virhe)){
						tila.ensimmainen_virhe = "ovi ei ole enää listalla";
					}
					continue;
				}
				Document doc = null;
				try {
					Rivi rivi = muodosta_rivi(ovi);
					Ovitiedot t = new Ovitiedot();
					t.rivi = rivi;
					t.luotu = aika;
					long oven_alku = System.currentTimeMillis();
					byte[][] kuvat = tayta_ovitiedot(ovi, t, lasirakenteet_uudet, lasirakenteet_vanhat, lasikoot, varikoodit, mittakuva);
					rivi.tyopisteet = tyopisteet.laske(ovi);

					doc = Tyolappu.hae_tai_luo(db, "ovi|" + rivi.oviid, Tyolappu.FORM_OVI);
					String vanha_sarja = doc.getItemValueString("tilaussarjaid");
					Tyolappu.kirjoita_ovitiedot(doc, t, kuvat[0], kuvat[1], kuvat[2]);
					doc.save(true, false);

					if(vanha_sarja != null && !"".equals(vanha_sarja) && !vanha_sarja.equals(rivi.tilaussarjaid)){
						List<String> lista = siirtyneet.get(vanha_sarja);
						if(lista == null){
							lista = new Vector<String>();
							siirtyneet.put(vanha_sarja, lista);
						}
						lista.add(rivi.oviid);
					}
					List<Rivi> sarjan_rivit = sarjoittain.get(rivi.tilaussarjaid);
					if(sarjan_rivit == null){
						sarjan_rivit = new Vector<Rivi>();
						sarjoittain.put(rivi.tilaussarjaid, sarjan_rivit);
						sarjojen_nimet.put(rivi.tilaussarjaid, rivi.tilaussarja);
					}
					sarjan_rivit.add(rivi);
					++tila.luotu;
					loki("ovi " + rivi.tilausnumero + "/" + rivi.merkki + " luotu " + (System.currentTimeMillis() - oven_alku) + " ms" + (mittakuva ? " (mittakuvan kanssa)" : ""));
				}
				catch(Throwable e){
					e.printStackTrace();
					++tila.virheita;
					if("".equals(tila.ensimmainen_virhe)){
						tila.ensimmainen_virhe = kentta(ovi, "tilausnumero") + "/" + kentta(ovi, "merkki") + ": " + e;
					}
				}
				finally {
					Tyolappu.kierrata(doc);
				}
			}

			// Siirtyneet ovet pois vanhoista sarjoistaan
			for(java.util.Map.Entry<String, List<String>> e: siirtyneet.entrySet()){
				poista_ovet_sarjasta(db, e.getKey(), e.getValue());
			}

			// Sarjat ja viikot
			LinkedHashMap<String, LinkedHashMap<String, String>> viikoittain = new LinkedHashMap<String, LinkedHashMap<String, String>>();
			for(java.util.Map.Entry<String, List<Rivi>> e: sarjoittain.entrySet()){
				String sarjaid = e.getKey();
				String[] viikko_ja_nimi = sarjatiedot.get(sarjaid);
				if(viikko_ja_nimi == null){
					viikko_ja_nimi = hae_sarjan_viikko_ja_nimi(sarjaid);
					sarjatiedot.put(sarjaid, viikko_ja_nimi);
				}
				if(!tila.sarjat.contains(sarjaid)){
					tila.sarjat.add(sarjaid);
				}
				String viikko = viikko_ja_nimi[0];
				String nimi = sarjojen_nimet.get(sarjaid);
				if(nimi == null || "".equals(nimi)){
					nimi = viikko_ja_nimi[1];
				}
				if(EI_SARJAA.equals(sarjaid)){
					nimi = "Ei tilaussarjaa";
				}
				String vanha_viikko = tallenna_sarja(db, sarjaid, nimi, viikko, e.getValue(), aika);
				if(!"".equals(vanha_viikko) && !vanha_viikko.equals(viikko)){
					poista_sarja_viikolta(db, vanha_viikko, sarjaid);
				}
				LinkedHashMap<String, String> viikon_sarjat = viikoittain.get(viikko);
				if(viikon_sarjat == null){
					viikon_sarjat = new LinkedHashMap<String, String>();
					viikoittain.put(viikko, viikon_sarjat);
				}
				viikon_sarjat.put(sarjaid, nimi);
			}
			for(java.util.Map.Entry<String, LinkedHashMap<String, String>> e: viikoittain.entrySet()){
				tallenna_viikko(db, e.getKey(), e.getValue());
			}
			tallenna_hakemisto(db, new Vector<String>(viikoittain.keySet()), null);

		}
		catch(Throwable e){
			e.printStackTrace();
			tila.keskeytys = e.toString();
		}
		finally {
			tila.eran_alku = 0;
			tila.viimeksi = System.currentTimeMillis();
		}
	}

	// ------------------------------------------------------------------
	// Sarja-, viikko- ja hakemistodokumentit
	// ------------------------------------------------------------------

	/** Lisää tai korvaa sarjan rivit oven tunnisteen mukaan. @return sarjan aiempi viikkoavain tai "" */
	private static String tallenna_sarja(Database db, String sarjaid, String nimi, String viikko, List<Rivi> uudet, String aika) throws Exception {
		Document doc = Tyolappu.hae_tai_luo(db, "sarja|" + sarjaid, Tyolappu.FORM_SARJA);
		try {
			String vanha_viikko = doc.getItemValueString("viikko");
			LinkedHashMap<String, String> rivit = new LinkedHashMap<String, String>();
			for(String rivi: Tyolappu.lue_lista(doc, "rivit")){
				int i = rivi.indexOf('\t');
				if(i > 0){
					rivit.put(rivi.substring(0, i), rivi);
				}
			}
			for(Rivi r: uudet){
				rivit.put(r.oviid, r.riviksi());
			}
			// työpisteiden rivit omissa kentissään (vt_Levynleikkuu, vt_Katkonta); ovi, jolla ei ole rivejä, poistuu
			for(String vaihe: Tyolappu_tyopisteet.tyopisteet()){
				String kentta = Tyolappu.tyopistekentta(vaihe);
				LinkedHashMap<String, String> vrivit = new LinkedHashMap<String, String>();
				for(String rivi: Tyolappu.lue_lista(doc, kentta)){
					int i = rivi.indexOf('\t');
					if(i > 0){
						vrivit.put(rivi.substring(0, i), rivi);
					}
				}
				for(Rivi r: uudet){
					String teksti = r.tyopisteet.get(vaihe);
					if(teksti == null || "".equals(teksti)){
						vrivit.remove(r.oviid);
					}
					else {
						vrivit.put(r.oviid, r.oviid + "\t" + teksti);
					}
				}
				Tyolappu.kirjoita_lista(doc, kentta, new Vector<String>(vrivit.values()));
			}
			doc.replaceItemValue("tilaussarjaid", sarjaid);
			doc.replaceItemValue("tilaussarja", nimi);
			doc.replaceItemValue("viikko", viikko);
			doc.replaceItemValue("luotu", aika);
			Tyolappu.kirjoita_lista(doc, "rivit", new Vector<String>(rivit.values()));
			doc.save(true, false);
			return vanha_viikko == null ? "" : vanha_viikko;
		}
		finally {
			Tyolappu.kierrata(doc);
		}
	}

	private static void poista_ovet_sarjasta(Database db, String sarjaid, List<String> oviidt) throws Exception {
		Document doc = Tyolappu.hae_dokumentti(db, "sarja|" + sarjaid);
		if(doc == null){
			return;
		}
		try {
			List<String> jaavat = new Vector<String>();
			for(String rivi: Tyolappu.lue_lista(doc, "rivit")){
				int i = rivi.indexOf('\t');
				if(i > 0 && !oviidt.contains(rivi.substring(0, i))){
					jaavat.add(rivi);
				}
			}
			String viikko = doc.getItemValueString("viikko");
			Tyolappu.kirjoita_lista(doc, "rivit", jaavat);
			for(String vaihe: Tyolappu_tyopisteet.tyopisteet()){
				String kentta = Tyolappu.tyopistekentta(vaihe);
				List<String> vjaavat = new Vector<String>();
				for(String rivi: Tyolappu.lue_lista(doc, kentta)){
					int i = rivi.indexOf('\t');
					if(i > 0 && !oviidt.contains(rivi.substring(0, i))){
						vjaavat.add(rivi);
					}
				}
				Tyolappu.kirjoita_lista(doc, kentta, vjaavat);
			}
			doc.save(true, false);
			if(jaavat.size() == 0 && viikko != null && !"".equals(viikko)){
				poista_sarja_viikolta(db, viikko, sarjaid);
			}
		}
		finally {
			Tyolappu.kierrata(doc);
		}
	}

	/** Lisää sarjat viikon dokumenttiin (rivit: sarjaid, nimi). */
	private static void tallenna_viikko(Database db, String viikko, LinkedHashMap<String, String> uudet) throws Exception {
		Document doc = Tyolappu.hae_tai_luo(db, "viikko|" + viikko, Tyolappu.FORM_VIIKKO);
		try {
			LinkedHashMap<String, String> sarjat = lue_viikon_sarjat(doc);
			sarjat.putAll(uudet);
			kirjoita_viikon_sarjat(doc, viikko, sarjat);
			doc.save(true, false);
		}
		finally {
			Tyolappu.kierrata(doc);
		}
	}

	private static void poista_sarja_viikolta(Database db, String viikko, String sarjaid) throws Exception {
		Document doc = Tyolappu.hae_dokumentti(db, "viikko|" + viikko);
		if(doc == null){
			return;
		}
		try {
			LinkedHashMap<String, String> sarjat = lue_viikon_sarjat(doc);
			if(sarjat.remove(sarjaid) == null){
				return;
			}
			kirjoita_viikon_sarjat(doc, viikko, sarjat);
			doc.save(true, false);
			if(sarjat.size() == 0){
				tallenna_hakemisto(db, new Vector<String>(), viikko);
			}
		}
		finally {
			Tyolappu.kierrata(doc);
		}
	}

	private static LinkedHashMap<String, String> lue_viikon_sarjat(Document doc) throws Exception {
		LinkedHashMap<String, String> sarjat = new LinkedHashMap<String, String>();
		for(String rivi: Tyolappu.lue_lista(doc, "sarjat")){
			int i = rivi.indexOf('\t');
			if(i > 0){
				sarjat.put(rivi.substring(0, i), rivi.substring(i + 1));
			}
		}
		return sarjat;
	}

	private static void kirjoita_viikon_sarjat(Document doc, String viikko, LinkedHashMap<String, String> sarjat) throws Exception {
		List<String> rivit = new Vector<String>();
		for(java.util.Map.Entry<String, String> e: sarjat.entrySet()){
			rivit.add(e.getKey() + "\t" + Tyolappu.siisti(e.getValue()));
		}
		doc.replaceItemValue("viikko", viikko);
		Tyolappu.kirjoita_lista(doc, "sarjat", rivit);
	}

	/** Lisää viikot hakemistoon ja poistaa yhden (poistettava voi olla null). */
	private static void tallenna_hakemisto(Database db, List<String> lisattavat, String poistettava) throws Exception {
		Document doc = Tyolappu.hae_tai_luo(db, "hakemisto", Tyolappu.FORM_HAKEMISTO);
		try {
			List<String> viikot = Tyolappu.lue_lista(doc, "viikot");
			for(String viikko: lisattavat){
				if(!viikot.contains(viikko)){
					viikot.add(viikko);
				}
			}
			if(poistettava != null){
				viikot.remove(poistettava);
			}
			Tyolappu.kirjoita_lista(doc, "viikot", viikot);
			doc.save(true, false);
		}
		finally {
			Tyolappu.kierrata(doc);
		}
	}

	/** Sarjan lukittu tuotantoviikko avaimena "2026-50" (tai Tyolappu.EI_VIIKKOA) ja sarjan nimi. */
	private static String[] hae_sarjan_viikko_ja_nimi(String sarjaid) {
		String viikko = Tyolappu.EI_VIIKKOA;
		String nimi = "";
		if(EI_SARJAA.equals(sarjaid)){
			return new String[] { viikko, nimi };
		}
		try {
			Tietokantaolio sarja = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(sarjaid,
					TIETOKANTALUOKKA.TILAUSSARJA,
					TietokantaluokatTuotannon_ohjaus.VIEW_TILAUSSARJABYTILAUSSAJAID,
					TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			if(sarja != null){
				nimi = kentta(sarja, "nimi");
				String vuosi = kentta(sarja, "lukittu_tuotantovuosi");
				String vko = poista_etunollat(kentta(sarja, "lukittu_tuotantoviikko"));
				if(vuosi.length() == 4 && !"".equals(vko)){
					viikko = vuosi + "-" + vko;
				}
			}
		}
		catch(Throwable e){
			e.printStackTrace();
		}
		return new String[] { viikko, nimi };
	}

	// ------------------------------------------------------------------
	// Oven tiedot
	// ------------------------------------------------------------------

	private static Rivi muodosta_rivi(Ovi2 ovi) {
		Rivi r = new Rivi();
		r.oviid = ovi.getFormID();
		r.tilaussarjaid = kentta(ovi, "tilaussarjaid");
		if("".equals(r.tilaussarjaid)){
			r.tilaussarjaid = EI_SARJAA;
		}
		r.tilaussarja = lisakentta(ovi, "tilaussarja");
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

	/** Täyttää työlapun tiedot. @return { mittakuva PNG tai null, mittakuva PDF tai null, mittakuva SVG tai null } */
	private static byte[][] tayta_ovitiedot(Ovi2 ovi, Ovitiedot t, List<Tietokantaolio> lasirakenteet_uudet,
			List<Tietokantaolio> lasirakenteet_vanhat, HashMap<String, List<Tietokantaolio>> lasikoot,
			HashMap<String, String> varikoodit, boolean tee_mittakuva) {
		byte[] png = null;
		byte[] pdf = null;
		byte[] svg = null;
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
		try {
			t.katisyyskuva = kuvan_osoite(Liite_kokoonpanoluettelo_PDF.katisyyskuvan_nimi(ovi));
		}
		catch(Throwable e){
			t.katisyyskuva = "";
		}
		try {
			t.varusteet = Liite_kokoonpanoluettelo_PDF.varusteet_kuvaan(ovi);
		}
		catch(Throwable e){
			t.varusteet = new java.util.Vector<String>();
		}
		try {
			String kilpi = Liite_kokoonpanoluettelo_PDF.kilpikuvan_nimi(ovi);
			t.kilpikuva = "".equals(kilpi) ? "" : kuvan_osoite(kilpi + ".jpg");
		}
		catch(Throwable e){
			t.kilpikuva = "";
		}

		HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi, true);
		t.ulkovari = siisti_teksti(varit.get("ulkovari"));
		t.sisavari = siisti_teksti(varit.get("sisavari"));
		t.ulkovari_hex = varikoodi(t.ulkovari, varikoodit);
		t.sisavari_hex = varikoodi(t.sisavari, varikoodit);

		// Jos kokoonpanotietojen haku kaatuu, työlappu luodaan silti ja virhe näytetään keltaisena.
		try {
			Object[] tulos = Liite_kokoonpanoluettelo_PDF.kokoonpanotiedot_ja_mittakuva(ovi, lasirakenteet_uudet, lasirakenteet_vanhat, tee_mittakuva, lasikoot, true);
			PdfPTable taulukko = (PdfPTable) tulos[0];
			png = (byte[]) tulos[1];
			pdf = tulos.length > 2 ? (byte[]) tulos[2] : null;
			svg = tulos.length > 3 ? (byte[]) tulos[3] : null;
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
		return new byte[][] { png, pdf, svg };
	}

	/** Värin #RRGGBB-koodi; sama väri haetaan vain kerran luonnin aikana. */
	private static String varikoodi(String vari, HashMap<String, String> varikoodit) {
		String koodi = varikoodit.get(vari);
		if(koodi == null){
			koodi = Tyolappu.hae_varikoodi(vari);
			varikoodit.put(vari, koodi);
		}
		return koodi;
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
