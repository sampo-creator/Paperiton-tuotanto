package fi.edux;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import javax.faces.context.FacesContext;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

import fi.customer.notesorm.Apufunktiot;
import fi.sentatel.notesorm.Tietokantaolio;

import testipackage.Ovi2;
import testipackage.ENUMS.RAKENNE;

/**
 * Alutec-siirtotiedosto (alumiinitilaus) CSV-muodossa.
 *
 * Tämä luokka vastaa otsikoista, CSV-kirjoituksesta, HTTP-vastauksesta ja kaikille
 * rakenteille yhteisistä sarakkeista. Rakennekohtaiset sarakkeet täyttää Alutec_rivi-aliluokka:
 *   - Alutec_rivi_POA    : POA_UA, POA_SA, SAVUNPOISTOLUUKKU, KYTKETTY
 *   - Alutec_rivi_2LPOA  : KAKSILEHTINEN_POA
 *
 * Sarakeindeksit: ks. Alutec_rivi. Otsikkolistan järjestyksen on vastattava vakioita.
 */
public class Liite_alutec_siirtotiedosto {

	private static final List<String> OTSIKOT = Arrays.asList(
		"Asiakas",
		"Tilaus/Osa",
		"Rivi",
		"Tuotetyyppi",
		"KPL",
		"Leveys",
		"Korkeus",
		"VariUlko",
		"Katisyys",
		"P-O Kayntikat",
		"Lasinkorkeus",
		"Helotusmalli",
		"Pitkasuljin mm",
		"AlumLev1lev",
		"AlumLev1Kork",
		"AlumLev1Kpl",
		"AlumLev2lev",
		"AlumLev2Kork",
		"AlumLev2Kpl",
		"AlumLev3lev",
		"AlumLev3Kork",
		"AlumLev3Kpl",
		"AlumLev4lev",
		"AlumLev4Kork",
		"AlumLev4Kpl",
		"Karmialumpystymm",
		"Karmialumpystykpl",
		"Karmialumvaakamm",
		"Karmialumvaakakpl",
		"Puitealumpystymm",
		"Puitealumpystykpl",
		"Puitealumvaaka1mm",
		"Puitealumvaaka1kpl",
		"Puitealumvaaka2mm",
		"Puitealumvaaka2kpl",
		"Toimituspvmedux",
		"ToimitusvkAlut",
		"Karmialumvasenmm",
		"Karmialumvasenkpl",
		"Karmialumoikeamm",
		"Karmialumoikeakpl",
		"POA2Ovilpystymm",
		"POA2OvilPystykpl",
		"POA2OvilVaakamm",
		"POA2OvilVaakaKpl",
		"POA2runkoJPmm",
		"POA2runkoJPkpl",
		"Tuulijarrumm",
		"POA2KarmialumiiniYlamm",
		"POA2KarmialumiiniYlakpl",
		"POA2Lasi1nimike",
		"POA2Lasi1lev",
		"POA2Lasi1kork",
		"POA2Lasi2nimike",
		"POA2Lasi2lev",
		"POA2Lasi2kork",
		"POA2LasilistaNimike",
		"POA2LasilistaVaaka1mm",
		"POA2LasilistaVaaka1kpl",
		"POA2LasilistaVaaka2mm",
		"POA2LasilistaVaaka2kpl",
		"POA2LasilistaPysty1mm",
		"POA2LasilistaPysty1kpl",
		"POA2LasilistaPysty2mm",
		"POA2LasilistaPysty2kpl",
		"saranakpl",
		"SAKarmiAlumiiniPystymm",
		"SAKarmiAlumiiniPystyKpl",
		"SAKarmiAlumiiniVaakamm",
		"SAKarmiAlumiiniVaakaKpl",
		"SAAlakarmialumiinimm",
		"SAAlakarmialumiiniKPL",
		"SAPuiteAlumiiniPystymm",
		"SAPuitealumiiniPystyKPL",
		"SAPuiteAlumiiniVaakamm",
		"SAPuitealumiiniVaakaKPL",
		"SAPuiteAlumiiniVaaka2mm",
		"SAPuitealumiiniVaaka2KPL",
		"Lukitus",
		"Versio"
	);

	/**
	 * Vanha kutsumuoto: toimii kuten ennen. 2LPOA-rivien lasin nimike (POA2Lasi1nimike) j\u00e4\u00e4 tyhj\u00e4ksi,
	 * koska se vaatii lasirakennetiedot-listat.
	 */
	public static void tulosta(List<Ovi2> tilatut_ovet) {
		tulosta(tilatut_ovet, null, null);
	}

	/**
	 * @param lasirakennetiedot_kaikki_uudet  samat listat kuin Liite_kokoonpanoluettelo_PDF.kokoonpanoluettelo saa.
	 *                                        Tarvitaan vain 2LPOA-lasin nimikkeeseen; saa olla null.
	 */
	public static void tulosta(List<Ovi2> tilatut_ovet, List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat) {
		FacesContext facesContext = FacesContext.getCurrentInstance();

		if(OTSIKOT.size() != Alutec_rivi.SARAKKEITA){
			System.out.println("Liite_alutec_siirtotiedosto: otsikoiden määrä (" + OTSIKOT.size()
					+ ") ei vastaa Alutec_rivi.SARAKKEITA (" + Alutec_rivi.SARAKKEITA + ")");
		}

		ByteArrayOutputStream csvBAOS = new ByteArrayOutputStream();
		OutputStreamWriter csvWriter = new OutputStreamWriter(csvBAOS);
		CSVFormat fmt = CSVFormat.EXCEL.withDelimiter(';');

		CSVPrinter csvPrinter;
		try {
			csvPrinter = new CSVPrinter(csvWriter, fmt);

			for(String otsikko: OTSIKOT){
				csvPrinter.print(otsikko);
			}
			csvPrinter.println();

			int laskuri = 0;
			for(Ovi2 ovi: tilatut_ovet){
				++laskuri;
				String[] rivi = muodosta_rivi(ovi, lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat);
				for(int i = 0; i < rivi.length; ++i){
					csvPrinter.print(rivi[i]);
				}
				if(laskuri < tilatut_ovet.size()){
					csvPrinter.println();
				}
			}
			csvPrinter.println();
			csvPrinter.flush();

			HttpServletResponse response = (HttpServletResponse) facesContext.getExternalContext().getResponse();
			response.setHeader("Cache-Control", "no-cache");
			response.setDateHeader("Expires", -1);
			response.setContentType("text/csv;charset=UTF-8");
			response.setCharacterEncoding("UTF-8");
			response.setContentLength(csvBAOS.size());
			String filename = "alumiinitilaus_" + Liite_kokoonpanoluettelo_PDF.hae_tilaussarja_tiivis(tilatut_ovet);
			response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + ".csv\"" );

			ServletOutputStream servletOutputStream = response.getOutputStream();
			csvBAOS.writeTo(servletOutputStream);
			servletOutputStream.flush();
			servletOutputStream.close();
			csvBAOS = null;
			csvWriter = null;

			facesContext.responseComplete();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Muodostaa yhden rivin: yhteiset sarakkeet tässä, rakennekohtaiset Alutec_rivi-aliluokassa.
	 */
	private static String[] muodosta_rivi(Ovi2 ovi, List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat){
		String[] rivi = new String[Alutec_rivi.SARAKKEITA];
		Arrays.fill(rivi, "");

		HashMap<String, List<Alumiinilevy>> alumiinit = Alumiinlaskuri.hae_alumiinit(ovi, true);
		HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi, true);
		double lasiaukkokorkeus = ovi.getDokumentin_kentat().get("lasiaukkokorkeus").getDoubleValue();
		double ovikpl = ovi.getDokumentin_kentat().get("kpl").getDoubleValue();

		// --- Tunnistetiedot ---
		rivi[Alutec_rivi.ASIAKAS] = ovi.getDokumentin_kentat().get("merkki").getStringValue().trim();
		rivi[Alutec_rivi.TILAUS_OSA] = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue() + "/0";
		rivi[Alutec_rivi.RIVI] = Formatointi.format4(ovi.getDokumentin_kentat().get("nro").getDoubleValue());
		rivi[Alutec_rivi.KPL] = Integer.toString((int) ovikpl);

		// --- Mitat (karmimitta) ---
		rivi[Alutec_rivi.LEVEYS] = Formatointi.format4(ovi.getDokumentin_kentat().get("ovileveys").getDoubleValue());
		rivi[Alutec_rivi.KORKEUS] = Formatointi.format4(ovi.getDokumentin_kentat().get("ovikorkeus").getDoubleValue());

		// --- Ulkoväri (ilman ", alumiinit"-lisäyttä) ---
		String ulkovari = varit.get("ulkovari");
		if(ulkovari == null){
			ulkovari = "";
		}
		int alumiinit_idx = ulkovari.toLowerCase().indexOf(", alumiinit");
		if(alumiinit_idx > -1){
			ulkovari = ulkovari.substring(0, alumiinit_idx);
		}
		rivi[Alutec_rivi.VARI_ULKO] = ulkovari;

		// --- Lasin korkeus: ei käytetä, mutta pakko olla mukana ---
		if(RAKENNE.KYTKETTY.equals(ovi.getRakenne())){
			rivi[Alutec_rivi.LASINKORKEUS] = Formatointi.format4(lasiaukkokorkeus + 16);
		}
		else{
			rivi[Alutec_rivi.LASINKORKEUS] = Formatointi.format4(lasiaukkokorkeus);
		}

		// --- Heloitusmalli ---
		rivi[Alutec_rivi.HELOTUSMALLI] = hae_heloitusmalli(ovi);

		// --- Pitkäsulkija ---
		rivi[Alutec_rivi.PITKASULJIN_MM] = Formatointi.format4(ovi.getDokumentin_kentat().get("pitkasulkijan_pituus").getDoubleValue());

		// --- Toimituspvm ja Alutecin toimitusviikko ---
		tayta_toimitustiedot(ovi, rivi);

		// --- Saranat ---
		rivi[Alutec_rivi.SARANA_KPL] = Formatointi.format4(Alutec_rivi.OVIKPLKERROIN * ovi.getDokumentin_kentat().get("sarana_lkm").getDoubleValue());

		// --- Lukitus: ei toteutettu ---
		rivi[Alutec_rivi.LUKITUS] = "";

		// --- Versio ---
		rivi[Alutec_rivi.VERSIO] = "sentatel";

		// --- Rakennekohtaiset sarakkeet ---
		Alutec_rivi tayttaja = valitse_rivityyppi(ovi, lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat);
		tayttaja.tayta(ovi, rivi, alumiinit);

		return rivi;
	}

	/** Valitsee rakenteen mukaisen rivitäyttäjän. */
	private static Alutec_rivi valitse_rivityyppi(Ovi2 ovi, List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat){
		if(RAKENNE.KAKSILEHTINEN_POA.equals(ovi.getRakenne())){
			return new Alutec_rivi_2LPOA(lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat);
		}
		return new Alutec_rivi_POA();
	}

	/** Heloitusmalli Alutecin koodina HELOITUS_POA_1..7. */
	private static String hae_heloitusmalli(Ovi2 ovi){
		String arvo = Liite_kokoonpanoluettelo_PDF.hae_parvekeoven_heloitusmalli(ovi);
		if(arvo == null){
			arvo = "";
		}
		//sama käyttäytyminen kuin vanhassa: suurin löytyvä numero voittaa
		String tulos = arvo;
		for(int n = 1; n <= 7; ++n){
			if(arvo.contains(Integer.toString(n))){
				tulos = "HELOITUS_POA_" + n;
			}
		}
		return tulos;
	}

	/**
	 * Toimituspvmedux = toimitusviikon maanantai (dd.MM.yyyy).
	 * ToimitusvkAlut  = toimitusviikko - 1.
	 */
	private static void tayta_toimitustiedot(Ovi2 ovi, String[] rivi){
		int toimitusviikko = 0;
		int toimitusvuosi = 0;
		try{
			toimitusviikko = Integer.parseInt(ovi.getDokumentin_kentat().get("toimitusviikko").getStringValue());
			toimitusvuosi = Integer.parseInt(ovi.getDokumentin_kentat().get("toimitusvuosi").getStringValue());
		}
		catch(Exception e){
			e.printStackTrace();
		}

		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", Locale.GERMAN);

		Calendar cal = Calendar.getInstance(Locale.GERMAN);
		try{
			cal.set(Calendar.YEAR, toimitusvuosi);
			cal.set(Calendar.WEEK_OF_YEAR, toimitusviikko);
			cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
		}
		catch(Exception e){
			e.printStackTrace();
		}
		rivi[Alutec_rivi.TOIMITUSPVM_EDUX] = sdf.format(cal.getTime());

		cal.add(Calendar.WEEK_OF_YEAR, -1);
		rivi[Alutec_rivi.TOIMITUSVK_ALUT] = Integer.toString(cal.get(Calendar.WEEK_OF_YEAR));
	}
}