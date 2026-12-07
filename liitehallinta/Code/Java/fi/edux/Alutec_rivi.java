package fi.edux;

import java.util.HashMap;
import java.util.List;

import testipackage.Ovi2;
import testipackage.ENUMS.OVILUOKKA;
import testipackage.ENUMS.TAYSLASINEN;

/**
 * Alutec-siirtotiedoston yhden rivin (= yhden oven/ovilehden) t‰ytt‰j‰n kantaluokka.
 *
 * Liite_alutec_siirtotiedosto t‰ytt‰‰ kaikille rakenteille yhteiset sarakkeet ja kutsuu
 * rakenteen mukaista aliluokkaa (Alutec_rivi_POA, Alutec_rivi_2LPOA) rakennekohtaisille sarakkeille.
 *
 * Sarakeindeksit ovat vakioina, jotta otsikkolista ja t‰yttˆlogiikka pysyv‰t varmasti samassa j‰rjestyksess‰.
 */
public abstract class Alutec_rivi {

	// --- Yhteiset sarakkeet ---
	public static final int ASIAKAS = 0;
	public static final int TILAUS_OSA = 1;
	public static final int RIVI = 2;
	public static final int TUOTETYYPPI = 3;
	public static final int KPL = 4;
	public static final int LEVEYS = 5;
	public static final int KORKEUS = 6;
	public static final int VARI_ULKO = 7;
	public static final int KATISYYS_SARAKE = 8; // nimi eroaa ENUMS.KATISYYS-enumista
	public static final int PO_KAYNTIKAT = 9;
	public static final int LASINKORKEUS = 10;
	public static final int HELOTUSMALLI = 11;
	public static final int PITKASULJIN_MM = 12;

	// --- Umpiosan alumiinilevyt (kaikille rakenteille) ---
	public static final int ALUMLEV1_LEV = 13;
	public static final int ALUMLEV1_KORK = 14;
	public static final int ALUMLEV1_KPL = 15;
	public static final int ALUMLEV2_LEV = 16;
	public static final int ALUMLEV2_KORK = 17;
	public static final int ALUMLEV2_KPL = 18;
	public static final int ALUMLEV3_LEV = 19;
	public static final int ALUMLEV3_KORK = 20;
	public static final int ALUMLEV3_KPL = 21;
	public static final int ALUMLEV4_LEV = 22;
	public static final int ALUMLEV4_KORK = 23;
	public static final int ALUMLEV4_KPL = 24;

	// --- POA (UA) / SAVU ---
	public static final int KARMIALUM_PYSTY_MM = 25;
	public static final int KARMIALUM_PYSTY_KPL = 26;
	public static final int KARMIALUM_VAAKA_MM = 27;
	public static final int KARMIALUM_VAAKA_KPL = 28;
	public static final int PUITEALUM_PYSTY_MM = 29;
	public static final int PUITEALUM_PYSTY_KPL = 30;
	public static final int PUITEALUM_VAAKA1_MM = 31;
	public static final int PUITEALUM_VAAKA1_KPL = 32;
	public static final int PUITEALUM_VAAKA2_MM = 33;
	public static final int PUITEALUM_VAAKA2_KPL = 34;

	// --- Toimitus ---
	public static final int TOIMITUSPVM_EDUX = 35;
	public static final int TOIMITUSVK_ALUT = 36;

	// --- 2LPOA ---
	public static final int KARMIALUM_VASEN_MM = 37;
	public static final int KARMIALUM_VASEN_KPL = 38;
	public static final int KARMIALUM_OIKEA_MM = 39;
	public static final int KARMIALUM_OIKEA_KPL = 40;
	public static final int POA2_OVIL_PYSTY_MM = 41;
	public static final int POA2_OVIL_PYSTY_KPL = 42;
	public static final int POA2_OVIL_VAAKA_MM = 43;
	public static final int POA2_OVIL_VAAKA_KPL = 44;
	public static final int POA2_RUNKO_JP_MM = 45;
	public static final int POA2_RUNKO_JP_KPL = 46;
	public static final int TUULIJARRU_MM = 47;
	public static final int POA2_KARMIALUMIINI_YLA_MM = 48;
	public static final int POA2_KARMIALUMIINI_YLA_KPL = 49;
	public static final int POA2_LASI1_NIMIKE = 50;
	public static final int POA2_LASI1_LEV = 51;
	public static final int POA2_LASI1_KORK = 52;
	public static final int POA2_LASI2_NIMIKE = 53;
	public static final int POA2_LASI2_LEV = 54;
	public static final int POA2_LASI2_KORK = 55;
	public static final int POA2_LASILISTA_NIMIKE = 56;
	public static final int POA2_LASILISTA_VAAKA1_MM = 57;
	public static final int POA2_LASILISTA_VAAKA1_KPL = 58;
	public static final int POA2_LASILISTA_VAAKA2_MM = 59;
	public static final int POA2_LASILISTA_VAAKA2_KPL = 60;
	public static final int POA2_LASILISTA_PYSTY1_MM = 61;
	public static final int POA2_LASILISTA_PYSTY1_KPL = 62;
	public static final int POA2_LASILISTA_PYSTY2_MM = 63;
	public static final int POA2_LASILISTA_PYSTY2_KPL = 64;

	public static final int SARANA_KPL = 65;

	// --- POA-SA ---
	public static final int SA_KARMI_PYSTY_MM = 66;
	public static final int SA_KARMI_PYSTY_KPL = 67;
	public static final int SA_KARMI_VAAKA_MM = 68;
	public static final int SA_KARMI_VAAKA_KPL = 69;
	public static final int SA_ALAKARMI_MM = 70;
	public static final int SA_ALAKARMI_KPL = 71;
	public static final int SA_PUITE_PYSTY_MM = 72;
	public static final int SA_PUITE_PYSTY_KPL = 73;
	public static final int SA_PUITE_VAAKA_MM = 74;
	public static final int SA_PUITE_VAAKA_KPL = 75;
	public static final int SA_PUITE_VAAKA2_MM = 76;
	public static final int SA_PUITE_VAAKA2_KPL = 77;

	public static final int LUKITUS = 78;
	public static final int VERSIO = 79;

	public static final int SARAKKEITA = 80;

	/** Kerroin kappalem‰‰rille. Alutec laskee itse KPL-sarakkeella, joten t‰m‰ on 1. */
	public static final double OVIKPLKERROIN = 1;

	/**
	 * T‰ytt‰‰ rakennekohtaiset sarakkeet annettuun riviin.
	 * Yhteiset sarakkeet on t‰ytetty jo ennen kutsua, eik‰ niit‰ saa ylikirjoittaa
	 * (poikkeuksena TUOTETYYPPI, KATISYYS ja PO_KAYNTIKAT, jotka ovat rakennekohtaisia).
	 *
	 * @param ovi        ovi / ovilehti
	 * @param rivi       SARAKKEITA-pituinen taulukko, kaikki alkiot alustettu tyhj‰ksi merkkijonoksi
	 * @param alumiinit  Alumiinlaskuri.hae_alumiinit(ovi, true)
	 */
	public abstract void tayta(Ovi2 ovi, String[] rivi, HashMap<String, List<Alumiinilevy>> alumiinit);

	// ------------------------------------------------------------------
	// Yhteiset apumetodit
	// ------------------------------------------------------------------

	/**
	 * Jakopuiden lukum‰‰r‰ siirtotiedoston kpl-laskentaan.
	 * Parvekeovelle, jossa on lasiaukko mutta jakopuiden_lkm on 0, oletetaan yksi jakopuu
	 * (sama s‰‰ntˆ kuin vanhassa toteutuksessa).
	 */
	protected static double hae_jakopuiden_lkm(Ovi2 ovi){
		double lasiaukkokorkeus = ovi.getDokumentin_kentat().get("lasiaukkokorkeus").getDoubleValue();
		double jakopuiden_lkm = ovi.getDokumentin_kentat().get("jakopuiden_lkm").getDoubleValue();
		if(OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())){
			if(jakopuiden_lkm < 0.1){
				if(TAYSLASINEN.EI.equals(ovi.getTayslasinen()) && lasiaukkokorkeus > 0){
					jakopuiden_lkm = 1;
				}
			}
		}
		return jakopuiden_lkm;
	}

	/**
	 * Palauttaa viimeisen annetun tyypin alumiinilevyn korkeuden (korkeus=true) tai leveyden
	 * muotoiltuna, tai tyhj‰n merkkijonon jos sellaista ei ole.
	 */
	protected static String hae_alumiinimitta(List<Alumiinilevy> levyt, String tyyppi, boolean korkeus){
		String arvo = "";
		if(levyt == null){
			return arvo;
		}
		for(Alumiinilevy muoto: levyt){
			if(tyyppi.equals(muoto.getTyyppi())){
				if(korkeus){
					arvo = Formatointi.format4(muoto.getKorkeus());
				}
				else{
					arvo = Formatointi.format4(muoto.getLeveys());
				}
			}
		}
		return arvo;
	}

	/**
	 * Umpiosan alumiinilevyt (sarakkeet 13-24): levy1 ja levy2 k‰yntiovelle ja levikeovelle.
	 * Sama kaikille rakenteille.
	 */
	protected static void tayta_umpiosan_levyt(String[] rivi, HashMap<String, List<Alumiinilevy>> alumiinit){
		HashMap<Integer, Alumiinilevy> kayntiovi = new HashMap<Integer, Alumiinilevy>();
		HashMap<Integer, Alumiinilevy> levikeovi = new HashMap<Integer, Alumiinilevy>();
		int index1 = 1;
		for(Alumiinilevy muoto: alumiinit.get("kayntiovi")){
			if(Alumiinilevy.UMPIOSAN_PELTI.equals(muoto.getTyyppi())){
				kayntiovi.put(new Integer(index1), muoto);
				++index1;
			}
		}
		int index2 = 1;
		for(Alumiinilevy muoto: alumiinit.get("levikeovi")){
			if(Alumiinilevy.UMPIOSAN_PELTI.equals(muoto.getTyyppi())){
				levikeovi.put(new Integer(index2), muoto);
				++index2;
			}
		}

		//levy1, k‰yntiovi
		aseta_levy(rivi, kayntiovi.get(new Integer(1)), ALUMLEV1_LEV, ALUMLEV1_KORK, ALUMLEV1_KPL);
		//levy1, levikeovi
		aseta_levy(rivi, levikeovi.get(new Integer(1)), ALUMLEV2_LEV, ALUMLEV2_KORK, ALUMLEV2_KPL);
		//levy2, k‰yntiovi
		aseta_levy(rivi, kayntiovi.get(new Integer(2)), ALUMLEV3_LEV, ALUMLEV3_KORK, ALUMLEV3_KPL);
		//levy2, levikeovi
		aseta_levy(rivi, levikeovi.get(new Integer(2)), ALUMLEV4_LEV, ALUMLEV4_KORK, ALUMLEV4_KPL);
	}

	private static void aseta_levy(String[] rivi, Alumiinilevy muoto, int lev, int kork, int kpl){
		if(muoto == null){
			return;
		}
		rivi[lev] = Formatointi.format4(muoto.getLeveys());
		rivi[kork] = Formatointi.format4(muoto.getKorkeus());
		rivi[kpl] = Formatointi.format4(muoto.getKpl());
	}
}