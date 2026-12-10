package fi.edux;

import java.util.Comparator;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

import testipackage.ENUMS.OVILUOKKA;
import testipackage.Ovi2;

import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.Tietokantaolio;

/**
 * Viikon tilaukset Tyolaput_viikko-sivulta (karmi-, maali-, potkupelti-, tarvike-, kaihdin- ja
 * alumiinitilaus) samalla tavalla kuin viikon lasitilaus (Liite_lasitilaus_viikko_EXCEL):
 *  - tiedoston nimi tulee viikosta: Karmitilaus_EDUX_vko51_2026.xlsx
 *  - esitietojen Tilaussarja-rivillä on "Vk51" (tai "Vk51 POA", kun kaikki ovet ovat parvekeovia)
 *  - Toimitusviikko = tuotantoviikkoa edeltävä viikko, Tuotantoviikko = valittu viikko
 *  - Excelin rivit ryhmitellään tilaussarjoittain, sarjan nimi otsikkorivinä
 *
 * Tyolaput_viikko asettaa viikon (aseta) ennen vanhan tulosteen kutsua ja poistaa sen (poista)
 * finally-lohkossa. Vanhat tulosteluokat kysyvät viikkoa tämän luokan metodeilla; kun viikkoa
 * ei ole asetettu (vanha Työlaput-sivu, haku tilausnumerolla), kaikki toimii kuten ennen.
 * Viikko on säiekohtainen (ThreadLocal), joten samanaikaiset käyttäjät eivät vaikuta toisiinsa.
 */
public class Viikkotilaus {

	private static final ThreadLocal<String[]> VIIKKO = new ThreadLocal<String[]>();

	private Viikkotilaus() {
	}

	/** Asettaa tuotantoviikon tämän pyynnön tulosteille. Tyhjä viikko = ei viikkotilausta. */
	public static void aseta(String viikko, String vuosi) {
		if(viikko == null || vuosi == null || "".equals(viikko.trim()) || "".equals(vuosi.trim())){
			VIIKKO.remove();
			return;
		}
		VIIKKO.set(new String[] { viikko.trim(), vuosi.trim() });
	}

	/** Poistaa viikon (kutsutaan aina finally-lohkossa). */
	public static void poista() {
		VIIKKO.remove();
	}

	/** Onko viikkotilaus käynnissä. */
	public static boolean voimassa() {
		return VIIKKO.get() != null;
	}

	public static String viikko() {
		String[] v = VIIKKO.get();
		return v == null ? "" : v[0];
	}

	public static String vuosi() {
		String[] v = VIIKKO.get();
		return v == null ? "" : v[1];
	}

	/** Tiedoston nimen loppuosa: "vko51_2026". */
	public static String tiedostonimi() {
		return "vko" + viikko() + "_" + vuosi();
	}

	/** Esitietojen Tilaussarja-rivi: "Vk51" tai "Vk51 POA", kun kaikki ovet ovat parvekeovia. */
	public static String tilauksen_nimi(List<Ovi2> ovet) {
		boolean kaikki_poa = ovet != null && ovet.size() > 0;
		if(ovet != null){
			for(Ovi2 ovi: ovet){
				if(!OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())){
					kaikki_poa = false;
					break;
				}
			}
		}
		return "Vk" + viikko() + (kaikki_poa ? " POA" : "");
	}

	/**
	 * Esitietojen Toimitusviikko: viikkotilauksessa tuotantoviikkoa edeltävä viikko "50 / 2026",
	 * muuten vanha arvo (oletus).
	 */
	public static String toimitusviikko(String oletus) {
		if(!voimassa()){
			return oletus;
		}
		return Liite_lasitilaus_viikko_EXCEL.toimitusviikko_ennen(vuosi(), viikko());
	}

	/** Esitietojen Tuotantoviikko: viikkotilauksessa valittu viikko, muuten vanha arvo (oletus). */
	public static String tuotantoviikko(String oletus) {
		if(!voimassa()){
			return oletus;
		}
		return viikko();
	}

	/** Oven tilaussarjan nimi (Tyolaput_viikko täyttää sen ovelle latauksessa). */
	public static String sarja(Tietokantaolio ovi) {
		Dokumentin_kentta k = ovi.getDokumenttiin_kuulumattomat_kentat().get("tilaussarja");
		if(k == null || k.getStringValue() == null || "".equals(k.getStringValue().trim())){
			return "-";
		}
		return k.getStringValue().trim();
	}

	/**
	 * Viikkotilauksessa ensin tilaussarjan nimi, sarjan sisällä tulosteen oma järjestys.
	 * Muuten tulosteen oma järjestys sellaisenaan.
	 */
	public static <T extends Tietokantaolio> Comparator<T> lajittelu(final Comparator<? super T> oma) {
		if(!voimassa()){
			return new Comparator<T>() {
				public int compare(T a, T b) {
					return oma.compare(a, b);
				}
			};
		}
		return new Comparator<T>() {
			public int compare(T a, T b) {
				int c = sarja(a).compareToIgnoreCase(sarja(b));
				if(c != 0){
					return c;
				}
				return oma.compare(a, b);
			}
		};
	}

	/** Lajittelu pelkän tilaussarjan mukaan (tulosteille, joilla ei ole omaa järjestystä). */
	public static <T extends Tietokantaolio> void lajittele_sarjoittain(List<T> ovet) {
		if(!voimassa() || ovet == null){
			return;
		}
		java.util.Collections.sort(ovet, new Comparator<T>() {
			public int compare(T a, T b) {
				return sarja(a).compareToIgnoreCase(sarja(b));
			}
		});
	}

	/** Sarjan otsikkorivin tyyli: lihavoitu, 12 pt (sama kuin viikon lasitilauksessa). */
	public static CellStyle otsikkotyyli(Sheet sheet) {
		CellStyle tyyli = sheet.getWorkbook().createCellStyle();
		Font fontti = sheet.getWorkbook().createFont();
		fontti.setBold(true);
		fontti.setFontHeightInPoints((short) 12);
		tyyli.setFont(fontti);
		return tyyli;
	}

	/** Kirjoittaa sarjan nimen annetun rivin ensimmäiseen soluun otsikkotyylillä. */
	public static void kirjoita_otsikko(Row row, String sarja, CellStyle tyyli) {
		Cell solu = row.createCell(0);
		solu.setCellValue(sarja);
		if(tyyli != null){
			solu.setCellStyle(tyyli);
		}
	}
}
