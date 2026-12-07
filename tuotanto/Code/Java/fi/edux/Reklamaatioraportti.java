package fi.edux;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;

import javax.faces.context.FacesContext;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.NotesException;
import lotus.domino.Session;

public class Reklamaatioraportti implements Serializable {
	private static final long serialVersionUID = 1L;
	private Date alku;
	private Date loppu;
	private String tyopiste;
	private Vector<Reklamaatio> rivit;

	// --- Kaaviot ---
	/** true = lasketaan Kpl-summa, false = reklamaatioiden lukum‰‰r‰ */
	private boolean kpl_painotus = false;
	/** v‰limuisti, tyhjennet‰‰n Hae():ssa */
	private LinkedHashMap<String, Integer> syyjakauma_cache;
	private LinkedHashMap<String, Integer> syy2jakauma_cache;

	/** Montako suurinta luokkaa n‰ytet‰‰n omina siivuinaan, loput -> "Muu syy" */
	private static final int MAX_LUOKAT = 9;
	private static final String MUU_SYY = "Muu syy";
	private static final String EI_TARKENNETTU = "Ei tarkennettu";

	// --- Reklamaatiot-sivun suodattimet ja kaaviodata ---
	/** Montako palkkia kaaviossa n‰ytet‰‰n, loput -> "Muut" */
	private static final int MAX_PALKIT = 12;
	private static final String EI_PISTETTA = "(ei tietoa)";

	/** Kaaviosta klikatut suodattimet (normalisoitu avain), null = ei suodatinta */
	private String suodatin_syy;
	private String suodatin_syy2;
	private String suodatin_piste;
	private boolean vain_avoimet = false;

	/** v‰limuistit, tyhjennet‰‰n mitatoi():ssa */
	private Vector<Reklamaatio> naytettavat_cache;
	private String kaaviodata_cache;
	/** tuotantopolkuid|vaiheid -> teht‰v‰n nimi */
	private HashMap<String, String> vaihenimet;

	/**
	 * Tuotannon kannan polku palvelimen data-hakemistosta. Kun sivua ajetaan
	 * jossain muussa kannassa (esim. templatessa), reklamaatiot luetaan
	 * t‰st‰ kannasta samalta palvelimelta. Tuotannossa k‰ytet‰‰n aina omaa kantaa.
	 */
	private static final String TUOTANTOKANTA = "Edux/tuotanto.nsf";
	/** null = data omasta kannasta, muuten kanta josta data luettiin (palvelin!!polku) */
	private String datakanta_info;
	/** null = ok, muuten selitys miksi tuotannon kantaa ei saatu auki (n‰ytet‰‰n sivulla) */
	private String datakanta_virhe;

	public void tulosta_raportti(Tuotannonohjaus to) {
		Liite_reklamaatiot_EXCEL.tulosta(this.getRivit(), to);
	}

	public Reklamaatioraportti() {
		Hae();
	}

	public void Hae() {
		rivit = new Vector<Reklamaatio>();
		syyjakauma_cache = null;
		syy2jakauma_cache = null;
		// uusi haku nollaa kaaviosuodattimet ja v‰limuistit
		suodatin_syy = null;
		suodatin_syy2 = null;
		suodatin_piste = null;
		vain_avoimet = false;
		vaihenimet = null;
		mitatoi();
		Basics perus = new Basics();
		Database oma = perus.getDatabase();
		Database db = oma;
		DocumentCollection coll;
		try {
			db = datakanta(perus, oma);

			Calendar alkaa = Calendar.getInstance();
			Calendar loppuu = Calendar.getInstance();
			alkaa.setTime(getAlku());
			loppuu.setTime(getLoppu());
			String loppuhaku = "@Date(" + Integer.toString(loppuu.get(Calendar.YEAR)) + ";" + Integer.toString(loppuu.get(Calendar.MONTH) + 1) + ";" + Integer.toString(loppuu.get(Calendar.DAY_OF_MONTH)) + ")";
			String alkuhaku = "@Date(" + Integer.toString(alkaa.get(Calendar.YEAR)) + ";" + Integer.toString(alkaa.get(Calendar.MONTH) + 1) + ";" + Integer.toString(alkaa.get(Calendar.DAY_OF_MONTH)) + ")";
			String hakulause = "Form=\"Reklamaatio\"    & !@IsAvailable($Conflict) & ((@Date(Pvm)>=" + alkuhaku + " & @Date(Pvm)<=" + loppuhaku + "))";
			coll = db.search(hakulause, null, 0);
			Document doc = coll.getFirstDocument();
			while (doc != null) {

				Reklamaatio rek = new Reklamaatio(doc);

				getRivit().add(rek);
				Document nextd = coll.getNextDocument(doc);
				doc.recycle();
				doc = null;
				doc = nextd;
			}
			Basics.incinerate(coll);
		} catch (NotesException e) {
			e.printStackTrace();
		}
		// toisesta kannasta avattu kahva vapautetaan, omaa kantaa ei saa kierr‰tt‰‰
		if (db != null && db != oma) {
			Basics.incinerate(db);
		}

	}

	private static String polku(String s) {
		return s == null ? "" : s.replace('\\', '/').trim().toLowerCase();
	}

	/**
	 * Kanta, josta reklamaatiot luetaan: oma kanta, jos se on tuotannon kanta,
	 * muuten TUOTANTOKANTA samalta palvelimelta. Jos tuotannon kantaa ei saada
	 * auki (ei oikeuksia / v‰‰r‰ polku), k‰ytet‰‰n omaa kantaa.
	 */
	private Database datakanta(Basics perus, Database oma) throws NotesException {
		datakanta_info = null;
		datakanta_virhe = null;
		String omapolku = oma.getFilePath();
		if (polku(omapolku).equals(polku(TUOTANTOKANTA))) {
			return oma;
		}
		String palvelin = oma.getServer();

		// Kokeillaan ensin polkua sellaisenaan, sitten samaa kansiota jossa oma kanta on
		List<String> ehdokkaat = new ArrayList<String>();
		ehdokkaat.add(TUOTANTOKANTA);
		String p = omapolku == null ? "" : omapolku.replace('\\', '/');
		String nimi = TUOTANTOKANTA.replace('\\', '/');
		nimi = nimi.substring(nimi.lastIndexOf('/') + 1);
		if (p.lastIndexOf('/') > 0) {
			String samassa = p.substring(0, p.lastIndexOf('/') + 1) + nimi;
			if (polku(samassa).equals(polku(omapolku))) {
				return oma;
			}
			if (!polku(samassa).equals(polku(TUOTANTOKANTA))) {
				ehdokkaat.add(samassa);
			}
		}

		StringBuffer syy = new StringBuffer();
		for (String ehdokas : ehdokkaat) {
			try {
				Session session = perus.getSession();
				Database tuot = session.getDatabase(palvelin, ehdokas, false);
				if (tuot != null && tuot.isOpen()) {
					datakanta_info = tuot.getServer() + "!!" + tuot.getFilePath();
					return tuot;
				}
				syy.append(" [").append(ehdokas).append(": ei lˆydy tai ei oikeuksia]");
			} catch (NotesException e) {
				syy.append(" [").append(ehdokas).append(": ").append(e.id).append(" ").append(e.text).append("]");
			}
		}
		datakanta_virhe = "Tuotannon kantaa ei saatu auki palvelimelta \"" + palvelin + "\"." + syy
				+ " Oma kanta: " + omapolku + ". Korjaa polku Reklamaatioraportti.TUOTANTOKANTA-vakioon.";
		System.out.println("Reklamaatioraportti: " + datakanta_virhe);
		return oma;
	}

	/** Kanta, josta data luettiin, jos se ei ole oma kanta (esim. template -> tuotanto); muuten null. */
	public String getDatakanta_info() {
		return datakanta_info;
	}

	/** Selitys, jos tuotannon kantaa yritettiin avata mutta ei onnistuttu; muuten null. */
	public String getDatakanta_virhe() {
		return datakanta_virhe;
	}

	/**
	 * Hinnan saa tallentaa vain, kun data on omasta kannasta. Reklamaatio.tallenna_hinta()
	 * kirjoittaa aina omaan kantaan, joten toisesta kannasta luettua rivi‰ se ei lˆyt‰isi.
	 */
	public boolean isHinta_muokattavissa() {
		return datakanta_info == null && datakanta_virhe == null;
	}

	// ------------------------------------------------------------------
	// KAAVIOT
	// ------------------------------------------------------------------

	private int paino(Reklamaatio r) {
		if (kpl_painotus) {
			return kpl(r);
		}
		return 1;
	}

	/** Rivin kappalem‰‰r‰ kokonaislukuna, v‰hint‰‰n 1 */
	private static int kpl(Reklamaatio r) {
		int k = (int) Math.round(r.getKpl());
		return k < 1 ? 1 : k;
	}

	/**
	 * Normalisoi luokan vertailua varten: trimmaus, v‰lilyˆntien tiivistys
	 * ja pienet kirjaimet. N‰in "Reik‰ viilussa" ja "reik‰  viilussa"
	 * lasketaan samaan luokkaan.
	 */
	private static String normalisoi(String s) {
		if (s == null) {
			return "";
		}
		return s.trim().replaceAll("\\s+", " ").toLowerCase();
	}

	/**
	 * Laskee jakauman: ryhmittelee luokat normalisoituna, j‰rjest‰‰
	 * suurimmasta pienimp‰‰n, pit‰‰ MAX_LUOKAT suurinta omina
	 * luokkinaan ja niputtaa loput (vapaatekstih‰nn‰n) luokkaan
	 * "Muu syy". Ei riipu mist‰‰n asetuslistasta, joten valikkojen
	 * vaihtoehtoja voi muuttaa XPageilla ilman ett‰ kaavio hajoaa.
	 */
	private LinkedHashMap<String, Integer> laske_jakauma(boolean syy2) {
		// avain = normalisoitu luokka, arvo = [n‰yttˆnimi, summa]
		HashMap<String, String> nimet = new HashMap<String, String>();
		HashMap<String, Integer> summat = new HashMap<String, Integer>();

		for (Reklamaatio r : getRivit()) {
			String luokka;
			if (syy2) {
				luokka = r.getSyy2().trim();
				if ("".equals(luokka)) {
					luokka = EI_TARKENNETTU;
				}
			} else {
				luokka = r.hae_syyluokka();
			}
			String avain = normalisoi(luokka);
			if (!nimet.containsKey(avain)) {
				nimet.put(avain, luokka.trim());
			}
			Integer v = summat.get(avain);
			summat.put(avain, (v == null ? 0 : v.intValue()) + paino(r));
		}

		// J‰rjestet‰‰n suurin ensin
		List<Map.Entry<String, Integer>> l = new ArrayList<Map.Entry<String, Integer>>(
				summat.entrySet());
		Collections.sort(l, new Comparator<Map.Entry<String, Integer>>() {
			public int compare(Map.Entry<String, Integer> a,
					Map.Entry<String, Integer> b) {
				return b.getValue().compareTo(a.getValue());
			}
		});

		LinkedHashMap<String, Integer> ret = new LinkedHashMap<String, Integer>();
		int muu_summa = 0;
		int i = 0;
		for (Map.Entry<String, Integer> e : l) {
			String nimi = nimet.get(e.getKey());
			if (i < MAX_LUOKAT) {
				ret.put(nimi, e.getValue());
			} else {
				muu_summa += e.getValue().intValue();
			}
			i++;
		}
		if (muu_summa > 0) {
			// jos "Muu syy" on jo listalla (joku on kirjoittanut sen syyksi),
			// summataan siihen
			Integer vanha = ret.get(MUU_SYY);
			ret.put(MUU_SYY, (vanha == null ? 0 : vanha.intValue())
					+ muu_summa);
		}
		return ret;
	}

	/** P‰‰syy -> lukum‰‰r‰ (tai Kpl-summa). Suurin ensin. */
	public LinkedHashMap<String, Integer> syyjakauma() {
		if (syyjakauma_cache == null) {
			syyjakauma_cache = laske_jakauma(false);
		}
		return syyjakauma_cache;
	}

	/** Tarkentava syy (Syy2) -> lukum‰‰r‰. Tyhj‰t -> "Ei tarkennettu". */
	public LinkedHashMap<String, Integer> syy2jakauma() {
		if (syy2jakauma_cache == null) {
			syy2jakauma_cache = laske_jakauma(true);
		}
		return syy2jakauma_cache;
	}

	/** Google Charts -muotoinen taulukko: [['Syy','Lkm'],['Reik‰',12],...] */
	private String jakauma_json(String otsikko, LinkedHashMap<String, Integer> jak) {
		StringBuffer sb = new StringBuffer();
		sb.append("[['").append(otsikko).append("','").append(kpl_painotus ? "Kpl" : "Lkm").append("']");
		for (Map.Entry<String, Integer> e : jak.entrySet()) {
			sb.append(",['").append(js_escape(e.getKey())).append("',").append(e.getValue()).append("]");
		}
		sb.append("]");
		return sb.toString();
	}

	public String syyjakauma_json() {
		return jakauma_json("Syy", syyjakauma());
	}

	public String syy2jakauma_json() {
		return jakauma_json("Tarkentava syy", syy2jakauma());
	}

	private static String js_escape(String s) {
		if (s == null) return "";
		StringBuffer sb = new StringBuffer();
		for (int i = 0; i < s.length(); i++) {
			char c = s.charAt(i);
			if (c == '\\') sb.append("\\\\");
			else if (c == '\'') sb.append("\\'");
			else if (c == '\n' || c == '\r') sb.append(' ');
			else if (c == '<') sb.append("\\u003c");
			else sb.append(c);
		}
		return sb.toString();
	}

	// ------------------------------------------------------------------
	// REKLAMAATIOT-SIVU: suodattimet, taulukon rivit ja kaaviodata
	// ------------------------------------------------------------------

	/** Tyhjent‰‰ suodatuksesta ja painotuksesta riippuvat v‰limuistit. */
	private void mitatoi() {
		naytettavat_cache = null;
		kaaviodata_cache = null;
	}

	/** To-bean (Tuotannonohjaus) XPages-ymp‰ristˆst‰ teht‰v‰nimien hakua varten. */
	private Tuotannonohjaus to() {
		try {
			FacesContext ctx = FacesContext.getCurrentInstance();
			if (ctx == null) {
				return null;
			}
			Object o = ctx.getApplication().getVariableResolver().resolveVariable(ctx, "To");
			if (o instanceof Tuotannonohjaus) {
				return (Tuotannonohjaus) o;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}

	/** Teht‰v‰n nimi v‰limuistin kautta: sama polku+vaihe haetaan vain kerran. */
	private String vaihenimi(Reklamaatio r, boolean pisteesta) {
		if (vaihenimet == null) {
			vaihenimet = new HashMap<String, String>();
		}
		String avain;
		if (pisteesta) {
			avain = String.valueOf(r.getTuotantopolkuid()) + "|" + String.valueOf(r.getPalautettuvaiheesta());
		} else {
			avain = String.valueOf(r.getTuotantopolkuid()) + "|" + String.valueOf(r.getPalautusvaiheid());
		}
		String nimi = vaihenimet.get(avain);
		if (nimi == null) {
			Object o = null;
			try {
				Tuotannonohjaus to = to();
				if (to != null) {
					if (pisteesta) {
						o = to.haeTehtavanimi(r.getTuotantopolkuid(), r.getPalautettuvaiheesta());
					} else {
						o = to.haeTehtavanimi(r.getTuotantopolkuid(), r.getPalautusvaiheid());
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
			nimi = (o == null) ? "" : String.valueOf(o).trim();
			vaihenimet.put(avain, nimi);
		}
		return nimi;
	}

	/** Taulukon sarake "Palautettu pisteeseen" */
	public String nimi_pisteeseen(Reklamaatio r) {
		return vaihenimi(r, false);
	}

	/** Taulukon sarake "Palautettu pisteest‰" */
	public String nimi_pisteesta(Reklamaatio r) {
		return vaihenimi(r, true);
	}

	private static String nimi_syy(Reklamaatio r) {
		String s = r.hae_syyluokka();
		return s == null ? "" : s.trim();
	}

	private static String nimi_syy2(Reklamaatio r) {
		String s = r.getSyy2();
		s = (s == null) ? "" : s.trim();
		return "".equals(s) ? EI_TARKENNETTU : s;
	}

	private String nimi_piste(Reklamaatio r) {
		String s = vaihenimi(r, true);
		return "".equals(s) ? EI_PISTETTA : s;
	}

	private static boolean avoin(Reklamaatio r) {
		return r.hae_valmisaika() == null;
	}

	private boolean suodatettu() {
		return suodatin_syy != null || suodatin_syy2 != null || suodatin_piste != null || vain_avoimet;
	}

	/**
	 * Asettaa tai poistaa suodattimen. Kutsutaan Reklamaatiot-sivulta, kun
	 * kaavion palkkia tai suodatinmerkki‰ klikataan.
	 *
	 * @param dim  "syy", "syy2", "piste", "avoimet" tai "kaikki" (= tyhjenn‰ kaikki)
	 * @param arvo luokan avain; tyhj‰ tai sama kuin nykyinen = suodatin pois
	 */
	public void suodata(String dim, String arvo) {
		if (dim == null) {
			return;
		}
		String a = (arvo == null || "".equals(arvo.trim())) ? null : arvo;
		if ("kaikki".equals(dim)) {
			suodatin_syy = null;
			suodatin_syy2 = null;
			suodatin_piste = null;
			vain_avoimet = false;
		} else if ("syy".equals(dim)) {
			suodatin_syy = (a == null || a.equals(suodatin_syy)) ? null : a;
		} else if ("syy2".equals(dim)) {
			suodatin_syy2 = (a == null || a.equals(suodatin_syy2)) ? null : a;
		} else if ("piste".equals(dim)) {
			suodatin_piste = (a == null || a.equals(suodatin_piste)) ? null : a;
		} else if ("avoimet".equals(dim)) {
			vain_avoimet = (a == null) ? false : !vain_avoimet;
		}
		mitatoi();
	}

	/** Taulukossa n‰ytett‰v‰t rivit = haetut rivit, joihin kaaviosuodattimet osuvat. */
	public Vector<Reklamaatio> getNaytettavat() {
		if (!suodatettu()) {
			return getRivit();
		}
		if (naytettavat_cache == null) {
			Vector<Reklamaatio> v = new Vector<Reklamaatio>();
			for (Reklamaatio r : getRivit()) {
				if (vain_avoimet && !avoin(r)) {
					continue;
				}
				if (suodatin_syy != null && !suodatin_syy.equals(normalisoi(nimi_syy(r)))) {
					continue;
				}
				if (suodatin_syy2 != null && !suodatin_syy2.equals(normalisoi(nimi_syy2(r)))) {
					continue;
				}
				if (suodatin_piste != null && !suodatin_piste.equals(normalisoi(nimi_piste(r)))) {
					continue;
				}
				v.add(r);
			}
			naytettavat_cache = v;
		}
		return naytettavat_cache;
	}

	/** Yhden kaavion jakauma: avain -> n‰yttˆnimi ja summa. */
	private static class Jakauma {
		HashMap<String, String> nimet = new HashMap<String, String>();
		HashMap<String, Integer> summat = new HashMap<String, Integer>();

		void lisaa(String nimi, int paino) {
			String avain = normalisoi(nimi);
			if (!nimet.containsKey(avain)) {
				nimet.put(avain, nimi);
			}
			Integer v = summat.get(avain);
			summat.put(avain, (v == null ? 0 : v.intValue()) + paino);
		}

		/** [{"k":avain,"n":nimi,"v":summa},...] suurin ensin; h‰nt‰ niputetaan riviksi "Muut" (k = ""). */
		void json(StringBuffer sb, String valittu) {
			List<Map.Entry<String, Integer>> l = new ArrayList<Map.Entry<String, Integer>>(summat.entrySet());
			Collections.sort(l, new Comparator<Map.Entry<String, Integer>>() {
				public int compare(Map.Entry<String, Integer> a, Map.Entry<String, Integer> b) {
					return b.getValue().compareTo(a.getValue());
				}
			});
			sb.append("[");
			int i = 0;
			int muut = 0;
			boolean eka = true;
			for (Map.Entry<String, Integer> e : l) {
				// valittu luokka n‰ytet‰‰n aina omana palkkinaan
				if (i < MAX_PALKIT || l.size() == MAX_PALKIT + 1 || e.getKey().equals(valittu)) {
					if (!eka) {
						sb.append(",");
					}
					eka = false;
					sb.append("{\"k\":\"").append(json_escape(e.getKey())).append("\",\"n\":\"")
							.append(json_escape(nimet.get(e.getKey()))).append("\",\"v\":").append(e.getValue()).append("}");
				} else {
					muut += e.getValue().intValue();
				}
				i++;
			}
			if (muut > 0) {
				if (!eka) {
					sb.append(",");
				}
				sb.append("{\"k\":\"\",\"n\":\"Muut\",\"v\":").append(muut).append("}");
			}
			sb.append("]");
		}
	}

	private static void suodatin_json(StringBuffer sb, String kentta, String avain, Jakauma j) {
		sb.append("\"").append(kentta).append("\":");
		if (avain == null) {
			sb.append("null");
		} else {
			String nimi = j.nimet.get(avain);
			sb.append("{\"k\":\"").append(json_escape(avain)).append("\",\"n\":\"")
					.append(json_escape(nimi == null ? avain : nimi)).append("\"}");
		}
	}

	/**
	 * Reklamaatiot-sivun tunnusluvut ja kaaviot yhten‰ JSON-merkkijonona.
	 * Lasketaan yhdell‰ l‰pik‰ynnill‰ ja pidet‰‰n v‰limuistissa, kunnes
	 * haku, suodatin tai painotus muuttuu.
	 *
	 * Ristiinsuodatus: tunnusluvut ja viikkokaavio noudattavat kaikkia
	 * suodattimia; kukin jakaumakaavio noudattaa muita suodattimia mutta
	 * ei omaansa, jotta valinnan voi vaihtaa suoraan toiseen palkkiin.
	 */
	public String kaaviodata_json() {
		if (kaaviodata_cache != null) {
			return kaaviodata_cache;
		}
		int n = 0;
		int kplsumma = 0;
		int avoimia = 0;
		double hinta = 0;
		TreeMap<Integer, Integer> viikot = new TreeMap<Integer, Integer>();
		Jakauma jSyy = new Jakauma();
		Jakauma jSyy2 = new Jakauma();
		Jakauma jPiste = new Jakauma();

		// ISO-viikot: maanantai aloittaa, viikossa 1 v‰hint‰‰n 4 p‰iv‰‰
		Calendar cal = Calendar.getInstance();
		cal.setFirstDayOfWeek(Calendar.MONDAY);
		cal.setMinimalDaysInFirstWeek(4);

		for (Reklamaatio r : getRivit()) {
			String nSyy = nimi_syy(r);
			String nSyy2 = nimi_syy2(r);
			String nPiste = nimi_piste(r);
			boolean onAvoin = avoin(r);

			boolean mAv = !vain_avoimet || onAvoin;
			boolean mSyy = suodatin_syy == null || suodatin_syy.equals(normalisoi(nSyy));
			boolean mSyy2 = suodatin_syy2 == null || suodatin_syy2.equals(normalisoi(nSyy2));
			boolean mPiste = suodatin_piste == null || suodatin_piste.equals(normalisoi(nPiste));
			int p = paino(r);

			if (mSyy && mSyy2 && mPiste && onAvoin) {
				avoimia++;
			}
			if (mAv && mSyy2 && mPiste) {
				jSyy.lisaa(nSyy, p);
			}
			if (mAv && mSyy && mPiste) {
				jSyy2.lisaa(nSyy2, p);
			}
			if (mAv && mSyy && mSyy2) {
				jPiste.lisaa(nPiste, p);
			}
			if (mAv && mSyy && mSyy2 && mPiste) {
				n++;
				kplsumma += kpl(r);
				hinta += luku(r.getHinta());
				Date pvm = r.getPvm();
				if (pvm != null) {
					cal.setTime(pvm);
					int vko = cal.get(Calendar.WEEK_OF_YEAR);
					int vuosi = cal.get(Calendar.YEAR);
					if (cal.get(Calendar.MONTH) == Calendar.JANUARY && vko >= 52) {
						vuosi--;
					} else if (cal.get(Calendar.MONTH) == Calendar.DECEMBER && vko == 1) {
						vuosi++;
					}
					Integer avain = Integer.valueOf(vuosi * 100 + vko);
					Integer v = viikot.get(avain);
					viikot.put(avain, (v == null ? 0 : v.intValue()) + p);
				}
			}
		}

		StringBuffer sb = new StringBuffer();
		sb.append("{\"n\":").append(n);
		sb.append(",\"kpl\":").append(kplsumma);
		sb.append(",\"hinta\":").append(Math.round(hinta * 100.0) / 100.0);
		sb.append(",\"avoimia\":").append(avoimia);
		sb.append(",\"yhteensa\":").append(getRivit().size());
		sb.append(",\"painotus\":").append(kpl_painotus);

		sb.append(",\"suod\":{");
		suodatin_json(sb, "syy", suodatin_syy, jSyy);
		sb.append(",");
		suodatin_json(sb, "syy2", suodatin_syy2, jSyy2);
		sb.append(",");
		suodatin_json(sb, "piste", suodatin_piste, jPiste);
		sb.append(",\"avoimet\":").append(vain_avoimet).append("}");

		sb.append(",\"viikot\":[");
		boolean eka = true;
		for (Map.Entry<Integer, Integer> e : viikot.entrySet()) {
			if (!eka) {
				sb.append(",");
			}
			eka = false;
			int avain = e.getKey().intValue();
			sb.append("{\"y\":").append(avain / 100).append(",\"w\":").append(avain % 100).append(",\"v\":").append(e.getValue()).append("}");
		}
		sb.append("]");

		sb.append(",\"syy\":");
		jSyy.json(sb, suodatin_syy);
		sb.append(",\"syy2\":");
		jSyy2.json(sb, suodatin_syy2);
		sb.append(",\"pisteet\":");
		jPiste.json(sb, suodatin_piste);
		sb.append("}");

		kaaviodata_cache = sb.toString();
		return kaaviodata_cache;
	}

	/** Luku mist‰ tahansa tyypist‰ (Double, Integer, String, null) -> double. */
	private static double luku(Object o) {
		if (o == null) {
			return 0;
		}
		if (o instanceof Number) {
			double d = ((Number) o).doubleValue();
			return (Double.isNaN(d) || Double.isInfinite(d)) ? 0 : d;
		}
		try {
			return Double.parseDouble(o.toString().trim().replace(',', '.'));
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	private static String json_escape(String s) {
		if (s == null) {
			return "";
		}
		StringBuffer sb = new StringBuffer();
		for (int i = 0; i < s.length(); i++) {
			char c = s.charAt(i);
			if (c == '\\') sb.append("\\\\");
			else if (c == '"') sb.append("\\\"");
			else if (c == '<') sb.append("\\u003c");
			else if (c < 0x20) sb.append(' ');
			else sb.append(c);
		}
		return sb.toString();
	}

	// ------------------------------------------------------------------

	public static HashMap<String, List<Reklamaatio>> hae_reklamaatiot_by_oviid(Database db) {
		HashMap<String, List<Reklamaatio>> rivit = new HashMap<String, List<Reklamaatio>>();
		try {

			lotus.domino.View view4 = db.getView("ReklamaatiotByOviID");
			lotus.domino.ViewEntryCollection vec4 = view4.getAllEntries();
			lotus.domino.ViewEntry ve4 = vec4.getFirstEntry();
			lotus.domino.ViewEntry nextve4 = null;
			while (ve4 != null) {
				if (ve4.isDocument()) {
					Document doc = ve4.getDocument();
					Reklamaatio rek = new Reklamaatio(doc);

					if (rek.hae_valmisaika() == null) {
						String oviid = doc.getItemValueString("oviid");
						List<Reklamaatio> rivit2 = rivit.get(oviid);
						if (rivit2 == null) {
							rivit2 = new Vector<Reklamaatio>();
						}
						rivit2.add(rek);
						rivit.put(oviid, rivit2);
					}
				}
				nextve4 = vec4.getNextEntry(ve4);
				ve4.recycle();
				ve4 = null;
				ve4 = nextve4;
			}
			Basics.incinerate(vec4, view4);
		} catch (NotesException e) {
			e.printStackTrace();
		}

		return rivit;

	}

	public Date getAlku() {
		if (alku == null) {
			Calendar alkaa = Calendar.getInstance();
			alkaa.set(Calendar.DAY_OF_MONTH, 1);
			alku = alkaa.getTime();
		}
		return alku;
	}

	public void setAlku(Date alku) {
		this.alku = alku;
	}

	public Date getLoppu() {
		if (loppu == null) {
			Calendar loppuu = Calendar.getInstance();
			loppuu.add(Calendar.MONTH, 1);
			loppuu.set(Calendar.DAY_OF_MONTH, 1);
			loppuu.add(Calendar.DAY_OF_YEAR, -1);
			loppu = loppuu.getTime();
		}
		return loppu;
	}

	public void setLoppu(Date loppu) {
		this.loppu = loppu;
	}

	public Vector<Reklamaatio> getRivit() {
		if (rivit == null) {
			rivit = new Vector<Reklamaatio>();
		}
		return rivit;
	}

	public void setRivit(Vector<Reklamaatio> rivit) {
		this.rivit = rivit;
		mitatoi();
	}

	public String getTyopiste() {
		return tyopiste;
	}

	public void setTyopiste(String tyopiste) {
		this.tyopiste = tyopiste;
	}

	public boolean isKpl_painotus() {
		return kpl_painotus;
	}

	public void setKpl_painotus(boolean kpl_painotus) {
		this.kpl_painotus = kpl_painotus;
		syyjakauma_cache = null;
		syy2jakauma_cache = null;
		mitatoi();
	}

}