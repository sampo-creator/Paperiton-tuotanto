package fi.edux;

import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Vector;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import testipackage.ENUMS;
import testipackage.Oviluonti;
import testipackage.Ovi2;
import testipackage.ENUMS.OVILUOKKA;
import testipackage.ENUMS.PARIOVITIETO;

import fi.edux.Liite_levyluettelo_EXCEL.SARAKE;

/**
 * Tabletin työlappujen työpistekohtaiset rivit (Tyolappu.xsp?vaihe=Levynleikkuu / Katkonta).
 *
 * Levynleikkuu = Levyluettelo-Excelin "Levyt"-välilehti, Katkonta = saman Excelin "Runkopuut"-välilehti
 * (Työlaput-sivun painike "Levyluettelo", Liite_levyluettelo_EXCEL). Rivit lasketaan täsmälleen samalla
 * koodilla: Liite_levyluettelo_EXCEL.tayta_yhteiset_sarakkeet kirjoittaa ne muistissa olevaan
 * Excel-taulukkoon, josta solut luetaan tekstiksi. Näin tabletilla on samat luvut kuin paperilla,
 * ja Excelin muutokset näkyvät tabletilla, kun työlaput luodaan uudelleen.
 *
 * Laskenta tehdään työlappujen luonnissa (Tyolappu_luonti), tabletti vain näyttää tallennetun tekstin.
 * Tallennusmuoto (TyolappuSarja-dokumentin kenttä "vt_" + vaihe, rivi per ovi):
 *   oviid TAB solu TAB solu ... ¶ solu TAB solu ...      (¶ erottaa pariovien alirivit)
 * Lihavoitu solu (Excelissä lihavoitu, esim. pituudet) alkaa merkillä §.
 *
 * Uusi työpiste lisätään: nimi Tyolappu.TYOVAIHEET-listaan, sarakkeet OTSIKOT/SARAKKEET-tauluihin ja
 * laskenta metodiin laske().
 */
public class Tyolappu_tyopisteet {

	public static final String LEVYNLEIKKUU = "Levynleikkuu";
	public static final String KATKONTA = "Katkonta";

	/** Alirivien erotin ja lihavoinnin merkki tallennetussa tekstissä. */
	static final char ALIRIVI = '¶';
	static final char LIHAVOITU = '§';

	/** Työpiste -> sarakeotsikot tabletilla. */
	private static final LinkedHashMap<String, String[]> OTSIKOT = new LinkedHashMap<String, String[]>();
	/** Työpiste -> Excelin sarakkeet samassa järjestyksessä kuin OTSIKOT. */
	private static final LinkedHashMap<String, SARAKE[]> SARAKKEET = new LinkedHashMap<String, SARAKE[]>();

	static {
		OTSIKOT.put(LEVYNLEIKKUU, new String[] {
				"Rivi", "Eriste", "Eristeen mitat", "Lisälevy 3 mm", "Pinta", "Vahvuus", "Leveys", "Korkeus",
				"Levyjä", "Lasi", "Huom", "Oven reuna" });
		SARAKKEET.put(LEVYNLEIKKUU, new SARAKE[] {
				SARAKE.RIVI, SARAKE.ERISTE, SARAKE.ERISTEEN_KORKEUS, SARAKE.LISALEVY_3MM, SARAKE.PINTA,
				SARAKE.PINTALEVYN_VAHVUUS, SARAKE.PINTALEVYN_LEVEYS, SARAKE.PINTALEVYN_KORKEUS,
				SARAKE.LEVYKPL, SARAKE.LASIKOKO, SARAKE.HUOM, SARAKE.OVIREUNA });

		OTSIKOT.put(KATKONTA, new String[] {
				"Rivi", "Rakenne", "Puitevahvuus", "Vaakapuu pituus", "Vaakapuita", "Pystypuu pituus", "Pystypuita",
				"Kätisyys", "Huom", "Oven reuna" });
		SARAKKEET.put(KATKONTA, new SARAKE[] {
				SARAKE.RIVI, SARAKE.RAKENNE, SARAKE.RUNKOPUUN_PAKSUUS,
				SARAKE.RUNKOPUIDEN_PITUUS_VAAKAPUU, SARAKE.RUNKOPUIDEN_MAARA_VAAKAPUU,
				SARAKE.RUNKOPUIDEN_PITUUS_PYSTYPUU, SARAKE.RUNKOPUIDEN_MAARA_PYSTYPUU,
				SARAKE.OVIKATISYYS, SARAKE.HUOM, SARAKE.OVIREUNA });
	}

	private Tyolappu_tyopisteet() {
	}

	/** Työpisteet, joilla on omat rivit (muilla, esim. Kokoonpano, näytetään oven perustiedot). */
	public static List<String> tyopisteet() {
		return new Vector<String>(OTSIKOT.keySet());
	}

	/** true, jos työpisteellä on omat sarakkeet. */
	public static boolean on_tyopiste(String vaihe) {
		return vaihe != null && OTSIKOT.containsKey(vaihe);
	}

	/** Sarakeotsikot; tyhjä lista muille vaiheille. */
	public static List<String> otsikot(String vaihe) {
		String[] o = vaihe == null ? null : OTSIKOT.get(vaihe);
		return o == null ? new Vector<String>() : Arrays.asList(o);
	}

	// ------------------------------------------------------------------
	// Laskenta (työlappujen luonnissa)
	// ------------------------------------------------------------------

	/** Muistissa oleva Excel, johon rivit kirjoitetaan. Yksi luonnin erää kohden. */
	public static class Laskin {
		private XSSFWorkbook wb;
		private CellStyle cs;
		private CellStyle lihava;

		private void alusta() {
			if(wb != null){
				return;
			}
			wb = new XSSFWorkbook();
			cs = wb.createCellStyle();
			lihava = wb.createCellStyle();
			Font f = wb.createFont();
			f.setBold(true);
			lihava.setFont(f);
		}

		/**
		 * Laskee oven rivit kaikille työpisteille. Ovi, joka ei kuulu työpisteelle (esim. levyluettelon
		 * ulkopuolinen oviluokka), jää pois tuloksesta.
		 * @return työpiste -> tallennettava teksti (ilman oviid:tä)
		 */
		public LinkedHashMap<String, String> laske(Ovi2 ovi) {
			LinkedHashMap<String, String> tulos = new LinkedHashMap<String, String>();
			if(on_levyluettelossa(ovi)){
				lisaa(tulos, LEVYNLEIKKUU, ovi, Liite_levyluettelo_EXCEL.levysarakkeet_uusi());
				// Runkopuut: kaikki levyluettelon ovet paitsi sähköpielet (kuten Excelissä)
				if(!Oviluonti.on_sahkopieli(ovi)){
					lisaa(tulos, KATKONTA, ovi, Liite_levyluettelo_EXCEL.puusarakkeet_ulko_ja_sisaovi());
				}
			}
			return tulos;
		}

		private void lisaa(LinkedHashMap<String, String> tulos, String vaihe, Ovi2 ovi, List<SARAKE> excelin_sarakkeet) {
			try {
				String teksti = rivit(ovi, excelin_sarakkeet, SARAKKEET.get(vaihe));
				if(!"".equals(teksti)){
					tulos.put(vaihe, teksti);
				}
			}
			catch(Throwable e){
				Tyolappu_luonti.loki(vaihe + ": rivien laskenta epäonnistui ovelle " + ovi.getFormID() + ": " + e);
			}
		}

		/** Kirjoittaa oven rivit (ja pariovien lisärivit) Excel-taulukkoon samoin kuin Levyluettelo ja lukee valitut solut. */
		private String rivit(Ovi2 ovi, List<SARAKE> excelin_sarakkeet, SARAKE[] valitut) {
			alusta();
			Sheet sheet = wb.createSheet();
			try {
				int alku = 0;
				int rowCount = alku;
				Row row = sheet.createRow(0);
				List<Ovi2> yksi = Arrays.asList(ovi);
				rowCount = Liite_levyluettelo_EXCEL.tayta_yhteiset_sarakkeet(cs, sheet, row, rowCount, excelin_sarakkeet, yksi, PARIOVITIETO.EI_PARIOVI, lihava);
				if(PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())){
					rowCount = Liite_levyluettelo_EXCEL.tayta_yhteiset_sarakkeet(cs, sheet, row, rowCount, excelin_sarakkeet, yksi, PARIOVITIETO.TASAJAKOINEN_PARIOVI, lihava);
				}
				if(PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())){
					rowCount = Liite_levyluettelo_EXCEL.tayta_yhteiset_sarakkeet(cs, sheet, row, rowCount, excelin_sarakkeet, yksi, PARIOVITIETO.LEVIKE, lihava);
				}
				StringBuilder sb = new StringBuilder();
				for(int i = alku + 1; i <= rowCount; ++i){
					Row r = sheet.getRow(i);
					if(r == null){
						continue;
					}
					StringBuilder alirivi = new StringBuilder();
					boolean arvoja = false;
					for(int k = 0; k < valitut.length; ++k){
						int j = excelin_sarakkeet.indexOf(valitut[k]);
						Cell c = j < 0 ? null : r.getCell(j);
						String arvo = solun_teksti(c);
						if(!"".equals(arvo) && valitut[k] != SARAKE.RIVI){
							arvoja = true;
						}
						if(k > 0){
							alirivi.append('\t');
						}
						if(!"".equals(arvo) && c != null && c.getCellStyle() != null && c.getCellStyle().getIndex() == lihava.getIndex()){
							alirivi.append(LIHAVOITU);
						}
						alirivi.append(arvo);
					}
					if(!arvoja){
						continue;
					}
					if(sb.length() > 0){
						sb.append(ALIRIVI);
					}
					sb.append(alirivi);
				}
				return sb.toString();
			}
			finally {
				wb.removeSheetAt(wb.getSheetIndex(sheet));
			}
		}
	}

	/** Sama oviluokkarajaus kuin Työlaput-sivun Levyluettelo-painikkeessa (Liitehallinta_uusi.levyluetteloEXCEL_ulko_ovet). */
	static boolean on_levyluettelossa(Ovi2 ovi) {
		OVILUOKKA l = ovi.getOviluokka();
		boolean oikea_luokka = OVILUOKKA.ULKO_OVI.equals(l) || OVILUOKKA.SISAOVI.equals(l) || OVILUOKKA.PANEELIOVI.equals(l)
				|| OVILUOKKA.PARVEKEOVI.equals(l) || Oviluonti.on_sahkopieli(ovi);
		if(!oikea_luokka){
			return false;
		}
		return !(OVILUOKKA.PARVEKEOVI.equals(l) && ENUMS.TAYSLASINEN.KYLLA.equals(ovi.getTayslasinen()));
	}

	@SuppressWarnings("deprecation")
	static String solun_teksti(Cell c) {
		if(c == null){
			return "";
		}
		String s;
		switch(c.getCellType()){
			case Cell.CELL_TYPE_NUMERIC:
				s = new DecimalFormat("#.###").format(c.getNumericCellValue());
				break;
			case Cell.CELL_TYPE_STRING:
				s = c.getStringCellValue();
				break;
			case Cell.CELL_TYPE_BOOLEAN:
				s = c.getBooleanCellValue() ? "Kyllä" : "Ei";
				break;
			default:
				s = "";
		}
		s = Tyolappu.siisti(s).replace(ALIRIVI, ' ').replace(LIHAVOITU, ' ').trim();
		// Excelin huomiot loppuvat usein pilkkuun ("DF3000, ")
		while(s.endsWith(",")){
			s = s.substring(0, s.length() - 1).trim();
		}
		return s;
	}

	// ------------------------------------------------------------------
	// Näyttö (tabletilla)
	// ------------------------------------------------------------------

	/**
	 * Tallennettu teksti soluiksi: yksi HTML-pätkä per sarake, pariovien alirivit rivinvaihdolla.
	 * Arvot on HTML-suojattu; lihavoidut solut <b>-tagilla.
	 */
	static List<String> solut(String teksti, int sarakkeita) {
		List<StringBuilder> solut = new Vector<StringBuilder>();
		for(int k = 0; k < sarakkeita; ++k){
			solut.add(new StringBuilder());
		}
		if(teksti != null && !"".equals(teksti)){
			String[] alirivit = teksti.split(String.valueOf(ALIRIVI), -1);
			for(int a = 0; a < alirivit.length; ++a){
				String[] arvot = alirivit[a].split("\t", -1);
				for(int k = 0; k < sarakkeita; ++k){
					String arvo = k < arvot.length ? arvot[k] : "";
					StringBuilder sb = solut.get(k);
					if(a > 0){
						sb.append("<br/>");
					}
					boolean lihava = arvo.length() > 0 && arvo.charAt(0) == LIHAVOITU;
					if(lihava){
						arvo = arvo.substring(1);
					}
					String html = "".equals(arvo) ? "&#160;" : html(arvo);
					sb.append(lihava ? "<b>" + html + "</b>" : html);
				}
			}
		}
		List<String> tulos = new Vector<String>();
		for(StringBuilder sb: solut){
			tulos.add(sb.toString());
		}
		return tulos;
	}

	static String html(String s) {
		return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
	}
}
