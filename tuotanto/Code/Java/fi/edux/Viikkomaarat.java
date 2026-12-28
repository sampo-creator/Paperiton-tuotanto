package fi.edux;

import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

import javax.faces.context.FacesContext;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.Session;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * Viikkomaarat.xsp: kokoonpanossa valmistuneet ovet viikoittain koko vuodelta. VAIN LUKU.
 *
 * Päivittäisraportointi lukee paivittaisraportointi.nsf:n kuittauslokia, josta
 * Tuotannonohjaus_cacheton.tyhjenna_kuittausloki poistaa yli kuukauden vanhat
 * päivät. Siksi vanhat viikot näkyvät siellä väärin. Tämä luokka laskee määrät
 * Tyo-dokumenttien kuittauksista, jotka säilyvät.
 *
 * Laskentasäännöt ovat samat kuin lokissa (Tuotannonohjaus_cacheton.tallenna_kuittaus_lokiin):
 *  - osittaiskuittaukset kirjataan omalle päivälleen, valmiskuittaus kirjaa loput
 *  - pariovi lasketaan kahtena (Solutyo.haeKpl)
 *  - käsin syötetyt kaksilehtiset lisätään summaan (paivan_tunnit-dokumentit)
 */
public class Viikkomaarat {

	private static final String TUOTANTO = "edux/tuotanto.nsf";
	private static final String OVIHALLINTA = "edux/ovihallinta.nsf";
	private static final String KOKOONPANO = Tyopistejarjestys.KOKOONPANO;

	private static final long MUISTI_KULUVA_MS = 10 * 60 * 1000;
	private static final long MUISTI_VANHA_MS = 6 * 60 * 60 * 1000;

	/** Sarakkeet: kokoonpanolinjat, linja puuttuu, käsin syötetyt kaksilehtiset. */
	static final String[] SARAKKEET = { "HDF", "Muut", "POA", "Paneeli", "Ei linjaa", "Kaksilehtiset" };
	static final int HDF = 0, MUUT = 1, POA = 2, PANEELI = 3, EI_LINJAA = 4, KAKSILEHTISET = 5;

	private static final Map<Integer, Viikkomaarat> muisti = new HashMap<Integer, Viikkomaarat>();
	// oviid -> onko pariovi
	private static final Map<String, Boolean> pariovet = new ConcurrentHashMap<String, Boolean>();

	final int vuosi;
	final long luotu = System.currentTimeMillis();
	/** viikko (ISO) -> määrät sarakkeittain */
	final TreeMap<Integer, double[]> viikot = new TreeMap<Integer, double[]>();

	Viikkomaarat(int vuosi) {
		this.vuosi = vuosi;
	}

	// ------------------------------------------------------------------
	// Sivun kutsut
	// ------------------------------------------------------------------

	/** Vuosi URL-parametrista; tyhjä tai virheellinen = kuluva vuosi. */
	public static int vuosi(String parametri) {
		int nyt = viikko_ja_vuosi(new Date())[1];
		int v = KysyData.kokonaisluku(parametri);
		return v >= 2020 && v <= nyt ? v : nyt;
	}

	public static String html(String vuosiparametri, boolean paivita) {
		int v = vuosi(vuosiparametri);
		try {
			return hae(v, paivita).taulukko(viikko_ja_vuosi(new Date()));
		} catch (Throwable e) {
			e.printStackTrace();
			return "<p class=\"vm-virhe\">Määrien laskenta epäonnistui: " + Ovihaku.esc(String.valueOf(e)) + "</p>";
		}
	}

	/** Lähettää vuoden viikot Excel-tiedostona. */
	public static void excel(String vuosiparametri) {
		int v = vuosi(vuosiparametri);
		try {
			ByteArrayOutputStream tiedosto = new ByteArrayOutputStream();
			hae(v, false).kirjoita_excel(tiedosto, viikko_ja_vuosi(new Date()));

			FacesContext fc = FacesContext.getCurrentInstance();
			HttpServletResponse vastaus = (HttpServletResponse) fc.getExternalContext().getResponse();
			vastaus.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
			vastaus.setHeader("Cache-Control", "no-cache");
			vastaus.setHeader("Content-Disposition", "attachment; filename=valmistumismaarat_" + v + ".xlsx");
			ServletOutputStream ulos = vastaus.getOutputStream();
			tiedosto.writeTo(ulos);
			ulos.flush();
			ulos.close();
			fc.responseComplete();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/** Lasketaan yksi kerrallaan, jotta usea avaaja ei käynnistä samaa laskentaa rinnakkain. */
	private static Viikkomaarat hae(int vuosi, boolean paivita) throws Exception {
		synchronized (muisti) {
			long raja = vuosi == viikko_ja_vuosi(new Date())[1] ? MUISTI_KULUVA_MS : MUISTI_VANHA_MS;
			Viikkomaarat m = muisti.get(vuosi);
			if (m == null || paivita || System.currentTimeMillis() - m.luotu > raja) {
				m = new Viikkomaarat(vuosi);
				m.lue(KysyData.istunto());
				muisti.put(vuosi, m);
			}
			return m;
		}
	}

	// ------------------------------------------------------------------
	// Lukeminen
	// ------------------------------------------------------------------

	private void lue(Session s) throws Exception {
		long alku = System.currentTimeMillis();
		Database tuotanto = s.getDatabase("", TUOTANTO);
		Database ovihallinta = s.getDatabase("", OVIHALLINTA);
		View ovihaku = ovihallinta.getView("(ovetbyOviID)");
		ovihaku.setAutoUpdate(false);
		Set<String> vaiheet = kokoonpanovaiheet(tuotanto);

		// ISO-vuoden reunaviikot voivat ulottua edelliseen joulukuuhun ja seuraavaan tammikuuhun
		String ajat = "\"." + vuosi + " \":\".12." + (vuosi - 1) + " \":\".01." + (vuosi + 1) + " \"";
		String kaava = "Form = \"Tyo\" & !@IsAvailable($Conflict) & (@Contains(@Text(Kuittaukset); " + ajat
				+ ") | @Contains(@Text(osittaiskuittaushistoria); " + ajat + "))";
		DocumentCollection dc = tuotanto.search(kaava, null, 0);
		int maara = dc.getCount();
		Document doc = dc.getFirstDocument();
		while (doc != null) {
			lue_tyo(doc, vaiheet, ovihaku);
			Document seuraava = dc.getNextDocument(doc);
			doc.recycle();
			doc = seuraava;
		}
		dc.recycle();
		lue_kaksilehtiset(tuotanto);
		ovihaku.recycle();
		System.out.println("Viikkomaarat " + vuosi + ": " + maara + " tyota, "
				+ (System.currentTimeMillis() - alku) + " ms");
	}

	private void lue_tyo(Document doc, Set<String> vaiheet, View ovihaku) throws Exception {
		List<String> kuittaukset = KysyData.arvot(doc, "Kuittaukset");
		List<String> osittaiset = KysyData.arvot(doc, "osittaiskuittaushistoria");
		if (!sisaltaa_vaiheen(kuittaukset, vaiheet) && !sisaltaa_vaiheen(osittaiset, vaiheet)) {
			return;
		}
		String oviid = doc.getItemValueString("OviID");
		int kerroin = 1;
		if (!oviid.contains("karmi") && !oviid.contains("kynnys") && pariovi(oviid, ovihaku)) {
			kerroin = 2;
		}
		lisaa_tyo(vaiheet, kuittaukset, osittaiset, doc.getItemValueDouble("kpl"), kerroin,
				doc.getItemValueString("kuittauskone"));
	}

	/** Kokoonpanon työvaiheet kaikilta tuotantopoluilta. */
	private static Set<String> kokoonpanovaiheet(Database tuotanto) throws Exception {
		Set<String> idt = new HashSet<String>();
		View v = tuotanto.getView("Tuotantostephaku");
		v.setAutoUpdate(false);
		ViewEntryCollection vec = v.getAllEntries();
		ViewEntry ve = vec.getFirstEntry();
		while (ve != null) {
			if (ve.isDocument()) {
				Document d = ve.getDocument();
				if (KOKOONPANO.equals(d.getItemValueString("tyopisteid"))) {
					String id = d.getItemValueString("tuotantostepid");
					if (id.length() > 0) idt.add(id);
				}
				d.recycle();
			}
			ViewEntry seuraava = vec.getNextEntry(ve);
			ve.recycle();
			ve = seuraava;
		}
		vec.recycle();
		v.recycle();
		return idt;
	}

	private static boolean pariovi(String oviid, View ovihaku) throws Exception {
		Boolean b = pariovet.get(oviid);
		if (b == null) {
			b = Boolean.FALSE;
			Document ovi = ovihaku.getDocumentByKey(oviid, true);
			if (ovi != null) {
				String p = ovi.getItemValueString("pariovi");
				b = "Tasajakoinen pariovi".equals(p) || "Levikkeellinen pariovi".equals(p);
				ovi.recycle();
			}
			pariovet.put(oviid, b);
		}
		return b;
	}

	private void lue_kaksilehtiset(Database tuotanto) throws Exception {
		Map<String, Double> paivat = new HashMap<String, Double>();
		DocumentCollection dc = tuotanto.search("Form = \"paivan_tunnit\" & tyopisteid = \"" + KOKOONPANO
				+ "\" & kaksilehtiset > 0", null, 0);
		Document doc = dc.getFirstDocument();
		while (doc != null) {
			// samalle päivälle voi olla useita dokumentteja: lasketaan päivä vain kerran
			String pvm = doc.getItemValueString("pvm_string");
			double kpl = doc.getItemValueDouble("kaksilehtiset");
			Double vanha = paivat.get(pvm);
			if (vanha == null || vanha < kpl) paivat.put(pvm, kpl);
			Document seuraava = dc.getNextDocument(doc);
			doc.recycle();
			doc = seuraava;
		}
		dc.recycle();
		for (Map.Entry<String, Double> e : paivat.entrySet()) {
			lisaa(e.getKey(), KAKSILEHTISET, e.getValue());
		}
	}

	// ------------------------------------------------------------------
	// Laskenta (ei Domino-kutsuja)
	// ------------------------------------------------------------------

	private static boolean sisaltaa_vaiheen(List<String> rivit, Set<String> vaiheet) {
		for (String r : rivit) if (vaiheet.contains(vaihe(r))) return true;
		return false;
	}

	/** "stepid|..." -> stepid */
	private static String vaihe(String rivi) {
		int i = rivi.indexOf('|');
		return i < 0 ? "" : rivi.substring(0, i);
	}

	/**
	 * Kuittaukset: "stepid|dd.MM.yyyy HH:mm|kuittaaja|kone",
	 * osittaiset: "stepid|kpl&dd.MM.yyyy HH:mm#kone" (kone voi puuttua).
	 */
	void lisaa_tyo(Set<String> vaiheet, List<String> kuittaukset, List<String> osittaiset, double kpl, int kerroin,
			String oletuskone) {
		Map<String, Double> osittain = new HashMap<String, Double>();
		for (String r : osittaiset) {
			String id = vaihe(r);
			int et = r.indexOf('&');
			if (!vaiheet.contains(id) || et < 0) continue;
			double maara;
			try {
				maara = Double.parseDouble(r.substring(id.length() + 1, et).trim());
			} catch (NumberFormatException e) {
				continue;
			}
			int risu = r.indexOf('#', et);
			String aika = risu < 0 ? r.substring(et + 1) : r.substring(et + 1, risu);
			String kone = risu < 0 ? oletuskone : r.substring(risu + 1);
			lisaa(aika, linja(kone), maara * kerroin);
			Double summa = osittain.get(id);
			osittain.put(id, (summa == null ? 0 : summa) + maara);
		}
		Set<String> kasitellyt = new HashSet<String>();
		for (String r : kuittaukset) {
			String id = vaihe(r);
			if (!vaiheet.contains(id) || !kasitellyt.add(id)) continue;
			String[] osat = r.split("\\|");
			if (osat.length < 2) continue;
			String kone = osat.length > 3 && !"null".equals(osat[3]) ? osat[3] : oletuskone;
			Double jo = osittain.get(id);
			lisaa(osat[1], linja(kone), Math.max(0, kpl - (jo == null ? 0 : jo)) * kerroin);
		}
	}

	static int linja(String kone) {
		String k = kone == null ? "" : kone.toLowerCase();
		if (k.contains("levyovet")) return k.contains("cimec") ? MUUT : HDF;
		if (k.contains("paneeli")) return PANEELI;
		if (k.contains("poa")) return POA;
		return EI_LINJAA;
	}

	/** Lisää määrän päivän viikolle, jos viikko kuuluu tähän vuoteen. aika = "dd.MM.yyyy" tai "dd.MM.yyyy HH:mm". */
	private void lisaa(String aika, int sarake, double maara) {
		Date pvm;
		try {
			pvm = new SimpleDateFormat("dd.MM.yyyy").parse(aika.trim());
		} catch (Exception e) {
			return;
		}
		int[] vk = viikko_ja_vuosi(pvm);
		if (vk[1] != vuosi || maara == 0) return;
		double[] rivi = viikot.get(vk[0]);
		if (rivi == null) {
			rivi = new double[SARAKKEET.length];
			viikot.put(vk[0], rivi);
		}
		rivi[sarake] += maara;
	}

	/** {viikko, vuosi} ISO-viikkona: viikon vuosi on sen torstain vuosi. */
	static int[] viikko_ja_vuosi(Date pvm) {
		Calendar c = KysyData.kalenteri();
		c.setTime(pvm);
		int viikko = c.get(Calendar.WEEK_OF_YEAR);
		c.add(Calendar.DATE, 3 - (c.get(Calendar.DAY_OF_WEEK) + 5) % 7);
		return new int[] { viikko, c.get(Calendar.YEAR) };
	}

	static double summa(double[] rivi) {
		double s = 0;
		for (double d : rivi) s += d;
		return s;
	}

	/** Näytettävät viikot: vuoden alusta kuluvaan viikkoon tai vuoden loppuun, myös tyhjät. */
	private int viimeinen_viikko(int[] nyt) {
		if (vuosi == nyt[1]) return nyt[0];
		Calendar c = KysyData.kalenteri();
		c.clear();
		c.set(vuosi, Calendar.DECEMBER, 28); // 28.12. on aina vuoden viimeisellä ISO-viikolla
		return c.get(Calendar.WEEK_OF_YEAR);
	}

	private String paivat(int viikko) {
		Calendar c = KysyData.kalenteri();
		c.clear();
		c.set(vuosi, Calendar.JANUARY, 4); // 4.1. on aina viikolla 1
		c.add(Calendar.DATE, -((c.get(Calendar.DAY_OF_WEEK) + 5) % 7) + 7 * (viikko - 1));
		SimpleDateFormat f = new SimpleDateFormat("d.M.");
		String alku = f.format(c.getTime());
		c.add(Calendar.DATE, 6);
		return alku + "\u2013" + f.format(c.getTime());
	}

	private double[] yhteensa() {
		double[] y = new double[SARAKKEET.length];
		for (double[] rivi : viikot.values()) for (int i = 0; i < y.length; i++) y[i] += rivi[i];
		return y;
	}

	/** "Ei linjaa" näytetään vain, jos siinä on määriä. */
	private List<Integer> nakyvat_sarakkeet(double[] yhteensa) {
		List<Integer> l = new ArrayList<Integer>();
		for (int i = 0; i < SARAKKEET.length; i++) if (i != EI_LINJAA || yhteensa[i] != 0) l.add(i);
		return l;
	}

	// ------------------------------------------------------------------
	// Tulostus
	// ------------------------------------------------------------------

	private static String luku(double d) {
		return Long.toString(Math.round(d));
	}

	String taulukko(int[] nyt) {
		double[] yht = yhteensa();
		List<Integer> sarakkeet = nakyvat_sarakkeet(yht);
		StringBuilder b = new StringBuilder();
		b.append("<table class=\"vm-taulu\"><thead><tr><th>Viikko</th><th>Päivät</th>");
		for (int i : sarakkeet) b.append("<th class=\"vm-luku\">").append(SARAKKEET[i]).append("</th>");
		b.append("<th class=\"vm-luku\">Yhteensä</th><th class=\"vm-luku\">Kumulatiivinen</th></tr></thead><tbody>");
		double kertyma = 0;
		int viimeinen = viimeinen_viikko(nyt);
		for (int vk = 1; vk <= viimeinen; vk++) {
			double[] rivi = viikot.get(vk);
			if (rivi == null) rivi = new double[SARAKKEET.length];
			kertyma += summa(rivi);
			boolean kesken = vuosi == nyt[1] && vk == nyt[0];
			b.append(kesken ? "<tr class=\"vm-kesken\">" : "<tr>");
			b.append("<td>").append(vk).append(kesken ? " (kesken)" : "").append("</td><td>").append(paivat(vk)).append("</td>");
			for (int i : sarakkeet) b.append("<td class=\"vm-luku\">").append(luku(rivi[i])).append("</td>");
			b.append("<td class=\"vm-luku vm-yht\">").append(luku(summa(rivi))).append("</td>");
			b.append("<td class=\"vm-luku\">").append(luku(kertyma)).append("</td></tr>");
		}
		b.append("</tbody><tfoot><tr><td colspan=\"2\">Koko vuosi</td>");
		for (int i : sarakkeet) b.append("<td class=\"vm-luku\">").append(luku(yht[i])).append("</td>");
		b.append("<td class=\"vm-luku\">").append(luku(summa(yht))).append("</td><td></td></tr></tfoot></table>");
		b.append("<p class=\"vm-ohje\">Laskettu ").append(new SimpleDateFormat("d.M.yyyy HH:mm").format(new Date(luotu)));
		b.append(".</p>");
		return b.toString();
	}

	void kirjoita_excel(java.io.OutputStream ulos, int[] nyt) throws Exception {
		double[] yht = yhteensa();
		List<Integer> sarakkeet = nakyvat_sarakkeet(yht);
		Workbook wb = new XSSFWorkbook();
		CellStyle lihava = wb.createCellStyle();
		Font fontti = wb.createFont();
		fontti.setBold(true);
		lihava.setFont(fontti);
		Sheet sheet = wb.createSheet("Viikot " + vuosi);

		Row otsikko = sheet.createRow(0);
		int s = 0;
		solu(otsikko, s++, "Viikko", lihava);
		solu(otsikko, s++, "Päivät", lihava);
		for (int i : sarakkeet) solu(otsikko, s++, SARAKKEET[i], lihava);
		solu(otsikko, s++, "Yhteensä", lihava);
		solu(otsikko, s++, "Kumulatiivinen", lihava);

		double kertyma = 0;
		int viimeinen = viimeinen_viikko(nyt);
		for (int vk = 1; vk <= viimeinen; vk++) {
			double[] m = viikot.get(vk);
			if (m == null) m = new double[SARAKKEET.length];
			kertyma += summa(m);
			Row rivi = sheet.createRow(vk);
			s = 0;
			rivi.createCell(s++).setCellValue(vk);
			rivi.createCell(s++).setCellValue(paivat(vk));
			for (int i : sarakkeet) rivi.createCell(s++).setCellValue(m[i]);
			rivi.createCell(s++).setCellValue(summa(m));
			rivi.createCell(s++).setCellValue(kertyma);
		}
		for (int i = 0; i < s; i++) sheet.setColumnWidth(i, (i == 1 ? 16 : 14) * 256);
		sheet.createFreezePane(1, 1);
		wb.write(ulos);
		wb.close();
	}

	private static void solu(Row rivi, int sarake, String arvo, CellStyle tyyli) {
		Cell c = rivi.createCell(sarake);
		c.setCellValue(arvo);
		c.setCellStyle(tyyli);
	}
}
