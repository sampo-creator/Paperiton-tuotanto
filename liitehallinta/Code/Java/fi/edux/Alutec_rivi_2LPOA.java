package fi.edux;

import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.edux.Piirrettavat_muodot.Piirrettava_muoto;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;

import testipackage.Ovi2;
import testipackage.ENUMS.KATISYYS;

/**
 * Alutec-siirtotiedoston rivi 2-lehtiselle parvekeovelle (RAKENNE.KAKSILEHTINEN_POA).
 *
 * Alutecin mallissa yksi rivi = yksi ovilehti (Rivi 1 = V-lehti, Rivi 2 = O-lehti),
 * ja Pronet tuottaa 2-lehtisestä ovesta kaksi Ovi2-dokumenttia samalla tavalla.
 * Kaikki kpl-määrät ovat siis yhden lehden määriä.
 *
 * Alumiinimitat tulevat Alumiinlaskurin KAKSILEHTINEN_POA-haarasta:
 *   KARMIN_PYSTYPELTI      = ovikorkeus - 18          -> Karmialumvasen/oikea
 *   KARMIN_VAAKAPELTI_YLA  = ovileveys + 2            -> POA2KarmialumiiniYla
 *   RUNGON_PYSTYPELTI      = ovilehden_korkeus - 1    -> POA2Ovilpysty (siirtotiedostoon vielä OVILEHDEN_PYSTY_SAATO, -2 mm, samoin lasin korkeuteen)
 *   RUNGON_VAAKAPELTI      = ovilehden_leveys + 16    -> POA2OvilVaaka
 *   JAKOPUUN_PELTI         = ovilehden_leveys - 115   -> POA2runkoJP
 *
 * Lasikoot haetaan samaa reittiä kuin kokoonpanoluettelossa ja lasitilauksessa:
 *   Liite_lasitilaus_EXCEL.hae_ovimallikohtaiset_lasikoot -> Piirto3.hae_liukuvamittaiset_lasit
 *   -> Piirrettava_muoto.getLasileveys()/getLasikorkeus() - hae_lasikokovahennys_leveys/_korkeus (2LPOA: 4 / 21 mm)
 *
 * Alutecin esimerkki (karmi 990x2300): 2282 / 992 / 2262 / 940 / tyhjä, lasi 806x2128.
 * (2026-12-18 alkaen ulkolehti 2 mm matalampi: POA2Ovilpysty 2260, lasi 806x2126, lasilista pysty 2129.)
 */
public class Alutec_rivi_2LPOA extends Alutec_rivi {

	/** Lasilistan vaakamitta = lasin leveys - tämä (Alutecin esimerkki: 806 -> 789). */
	private static final double LASILISTA_VAAKA_VAHENNYS = 17;
	/** Lasilistan pystymitta = lasin korkeus + tämä (Alutecin esimerkki: 2128 -> 2131). */
	private static final double LASILISTA_PYSTY_LISAYS = 3;
	private static final String LASILISTA_NIMIKE = "Lasilista 10x14";
	/**
	 * Ulkolehden korkeuden korjaus vain Alutecin siirtotiedostoon. Lisätään:
	 *  - POA2Ovilpysty = ovilehden_korkeus - 1 + tämä
	 *  - POA2Lasi1kork / POA2Lasi2kork (ja siitä johdettu lasilistan pystymitta, lasin korkeus + 3)
	 * Ei vaikuta karmialumiiniin, vaakamittoihin, lasin leveyteen eikä kokoonpanoluetteloon/lasitilaukseen.
	 */
	private static final double OVILEHDEN_PYSTY_SAATO = -2;

	private final List<Tietokantaolio> lasirakennetiedot_kaikki_uudet;
	private final List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat;

	/** Ilman lasirakennetietoja: lasikoot tulostuvat, lasin nimike jää tyhjäksi. */
	public Alutec_rivi_2LPOA(){
		this(null, null);
	}

	/**
	 * @param lasirakennetiedot_kaikki_uudet  samat listat kuin Liite_kokoonpanoluettelo_PDF.kokoonpanoluettelo saa;
	 *                                        tarvitaan vain lasin nimikkeeseen (POA2Lasi1nimike). Saa olla null.
	 */
	public Alutec_rivi_2LPOA(List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat){
		this.lasirakennetiedot_kaikki_uudet = lasirakennetiedot_kaikki_uudet;
		this.lasirakennetiedot_kaikki_vanhat = lasirakennetiedot_kaikki_vanhat;
	}

	public void tayta(Ovi2 ovi, String[] rivi, HashMap<String, List<Alumiinilevy>> alumiinit) {

		List<Alumiinilevy> lehti = alumiinit.get("kayntiovi");

		// --- Tuotetyyppi ---
		//TODO: /LASI, /LAS tai /LAJ -pääte, kun sääntö on selvillä
		rivi[TUOTETYYPPI] = "2LPOA";

		// --- Kätisyys: lehden oma kätisyys suoraan, pariovitiedosta riippumatta ---
		if(KATISYYS.OIKEA.equals(ovi.getOvikatisyys())){
			rivi[KATISYYS_SARAKE] = "O";
		}
		if(KATISYYS.VASEN.equals(ovi.getOvikatisyys())){
			rivi[KATISYYS_SARAKE] = "V";
		}
		//P-O Käyntikätisyys jää tyhjäksi (Alutecin esimerkissä tyhjä)

		// --- Umpiosan levyt 13-24 (tyhjät täyslasiselle) ---
		tayta_umpiosan_levyt(rivi, alumiinit);

		// --- Karmialumiinit: vasen ja oikea pystypelti, 1 + 1 per lehti ---
		String karmin_pysty = hae_alumiinimitta(lehti, Alumiinilevy.KARMIN_PYSTYPELTI, true);
		rivi[KARMIALUM_VASEN_MM] = karmin_pysty;
		rivi[KARMIALUM_VASEN_KPL] = Formatointi.format4(OVIKPLKERROIN);
		rivi[KARMIALUM_OIKEA_MM] = karmin_pysty;
		rivi[KARMIALUM_OIKEA_KPL] = Formatointi.format4(OVIKPLKERROIN);

		// --- Ovilehden puitealumiinit ---
		rivi[POA2_OVIL_PYSTY_MM] = hae_ovilehden_pystymitta(lehti);
		rivi[POA2_OVIL_PYSTY_KPL] = Formatointi.format4(OVIKPLKERROIN * 2);
		rivi[POA2_OVIL_VAAKA_MM] = hae_alumiinimitta(lehti, Alumiinilevy.RUNGON_VAAKAPELTI, false);
		rivi[POA2_OVIL_VAAKA_KPL] = Formatointi.format4(OVIKPLKERROIN * 2);

		// --- Jakopuun pelti: vain jos jakopuita on, muuten sarakkeet jäävät tyhjiksi ---
		for(Alumiinilevy muoto: lehti){
			if(Alumiinilevy.JAKOPUUN_PELTI.equals(muoto.getTyyppi())){
				rivi[POA2_RUNKO_JP_MM] = Formatointi.format4(muoto.getLeveys());
				rivi[POA2_RUNKO_JP_KPL] = Formatointi.format4(OVIKPLKERROIN * muoto.getKpl());
			}
		}

		// --- Tuulijarru ---
		rivi[TUULIJARRU_MM] = hae_tuulijarru(ovi);

		// --- Karmin ylävaakapelti ---
		rivi[POA2_KARMIALUMIINI_YLA_MM] = hae_alumiinimitta(lehti, Alumiinilevy.KARMIN_VAAKAPELTI_YLA, false);
		rivi[POA2_KARMIALUMIINI_YLA_KPL] = Formatointi.format4(OVIKPLKERROIN);

		// --- Lasit ja lasilistat 50-64 ---
		try{
			tayta_lasit(ovi, rivi);
		}
		catch(Exception e){
			//lasitiedon puuttuminen ei saa estää muun rivin tulostumista
			System.out.println("Alutec_rivi_2LPOA: lasitietojen haku epäonnistui, tilaus "
					+ ovi.getDokumentin_kentat().get("tilausnumero").getStringValue()
					+ " rivi " + Formatointi.format4(ovi.getDokumentin_kentat().get("nro").getDoubleValue()));
			e.printStackTrace();
		}
	}

	// ------------------------------------------------------------------
	// Lasit
	// ------------------------------------------------------------------

	/**
	 * Lasit (POA2Lasi1/2) ja lasilistat (POA2Lasilista*).
	 *
	 * Lasit haetaan järjestyksessä: ensin liukuvamittaiset (Piirto3), sitten kiinteämittaiset
	 * (lasileveys1/lasikorkeus1). Ensimmäinen -> Lasi1 + Lasilista*1, toinen -> Lasi2 + Lasilista*2.
	 * Kolmas ja siitä eteenpäin jäävät pois, koska Alutecin tiedostossa ei ole niille sarakkeita.
	 */
	private void tayta_lasit(Ovi2 ovi, String[] rivi){

		List<Tietokantaolio> lasikoot = hae_lehden_lasikoot(ovi);
		if(lasikoot.size() == 0){
			return;
		}

		//2LPOA: suuntakohtaiset v\u00e4hennykset (leveys 4, korkeus 21), samat kuin lasitilauksessa ja kokoonpanoluettelossa
		double vahennys_leveys = Liite_lasitilaus_EXCEL.hae_lasikokovahennys_leveys(ovi);
		double vahennys_korkeus = Liite_lasitilaus_EXCEL.hae_lasikokovahennys_korkeus(ovi);
		List<double[]> lasit = new Vector<double[]>();

		//liukuvamittaiset lasit: mitat Piirto3:n laskemista muodoista
		HashMap<String, HashMap<String, Piirrettava_muoto>> liukuvat = new Piirto3(ovi).hae_liukuvamittaiset_lasit(ovi, lasikoot, null);
		HashMap<String, Piirrettava_muoto> lehden_liukuvat = liukuvat.get("kayntiovi");

		for(Tietokantaolio lasikoko: lasikoot){
			String kiinnitystyyppi = lasikoko.getDokumentin_kentat().get("kiinnitystyyppi").getStringValue();
			if(Liite_kokoonpanoluettelo_PDF.liukuvamittainen(kiinnitystyyppi)){
				if(lehden_liukuvat != null){
					for(Piirrettava_muoto muoto: lehden_liukuvat.values()){
						//sama logiikka kuin hae_lasikoko_muototiedolla_ja_kappalemaaralla_vaikea_ovi_kokoonpanoluetteloon
						double korkeus = muoto.getLasikorkeus() - vahennys_korkeus;
						if(korkeus < 0){
							korkeus = lasikoko.getDokumentin_kentat().get("lasikorkeus1").getDoubleValue() - vahennys_korkeus;
						}
						double leveys = muoto.getLasileveys() - vahennys_leveys;
						lasit.add(new double[]{leveys, korkeus});
					}
				}
			}
			else if("karmissa_kiinni".equals(kiinnitystyyppi)){
				double ovilehden_leveys = ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue();
				double pystyrunkopuun_leveys = ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu").getDoubleValue();
				double korkeus = ovi.getDokumentin_kentat().get("lasiaukkokorkeus").getDoubleValue() - vahennys_korkeus;
				double leveys = ovilehden_leveys - 2 * pystyrunkopuun_leveys - vahennys_leveys;
				lasit.add(new double[]{leveys, korkeus});
			}
			else{
				//kiinteämittainen suorakulmio (pyöreät lasit eivät kuulu 2LPOA:han)
				double korkeus = lasikoko.getDokumentin_kentat().get("lasikorkeus1").getDoubleValue() - vahennys_korkeus;
				double leveys = lasikoko.getDokumentin_kentat().get("lasileveys1").getDoubleValue() - vahennys_leveys;
				lasit.add(new double[]{leveys, korkeus});
			}
		}

		String nimike = hae_lasin_nimike(ovi, lasikoot);

		if(lasit.size() >= 1){
			double[] lasi = lasit.get(0);
			aseta_lasi(rivi, lasi, nimike,
					POA2_LASI1_NIMIKE, POA2_LASI1_LEV, POA2_LASI1_KORK,
					POA2_LASILISTA_VAAKA1_MM, POA2_LASILISTA_VAAKA1_KPL,
					POA2_LASILISTA_PYSTY1_MM, POA2_LASILISTA_PYSTY1_KPL);
			rivi[POA2_LASILISTA_NIMIKE] = LASILISTA_NIMIKE;
		}
		if(lasit.size() >= 2){
			double[] lasi = lasit.get(1);
			aseta_lasi(rivi, lasi, nimike,
					POA2_LASI2_NIMIKE, POA2_LASI2_LEV, POA2_LASI2_KORK,
					POA2_LASILISTA_VAAKA2_MM, POA2_LASILISTA_VAAKA2_KPL,
					POA2_LASILISTA_PYSTY2_MM, POA2_LASILISTA_PYSTY2_KPL);
		}
	}

	private static void aseta_lasi(String[] rivi, double[] lasi, String nimike,
			int nimike_col, int lev_col, int kork_col,
			int lista_vaaka_mm, int lista_vaaka_kpl, int lista_pysty_mm, int lista_pysty_kpl){
		double leveys = lasi[0];
		double korkeus = lasi[1] + OVILEHDEN_PYSTY_SAATO;
		if(leveys <= 0 || korkeus <= 0){
			return;
		}
		rivi[nimike_col] = nimike;
		rivi[lev_col] = Integer.toString((int) leveys);
		rivi[kork_col] = Integer.toString((int) korkeus);
		rivi[lista_vaaka_mm] = Integer.toString((int) (leveys - LASILISTA_VAAKA_VAHENNYS));
		rivi[lista_vaaka_kpl] = Formatointi.format4(OVIKPLKERROIN * 2);
		rivi[lista_pysty_mm] = Integer.toString((int) (korkeus + LASILISTA_PYSTY_LISAYS));
		rivi[lista_pysty_kpl] = Formatointi.format4(OVIKPLKERROIN * 2);
	}

	/** Ovilehden pystyalumiinin mitta + OVILEHDEN_PYSTY_SAATO, tai "" jos levyä ei ole. */
	private static String hae_ovilehden_pystymitta(List<Alumiinilevy> lehti){
		String arvo = "";
		if(lehti == null){
			return arvo;
		}
		for(Alumiinilevy muoto: lehti){
			if(Alumiinilevy.RUNGON_PYSTYPELTI.equals(muoto.getTyyppi())){
				arvo = Formatointi.format4(muoto.getKorkeus() + OVILEHDEN_PYSTY_SAATO);
			}
		}
		return arvo;
	}

	/** Alutecin tuulijarrukoodi: 2-lehtisessä POA:ssa aina mukana. */
	private static final String TUULIJARRU_KOODI = "_TJ-FIX150";

	/** Tuulijarru-sarake: 2LPOA:lle aina _TJ-FIX150. */
	private static String hae_tuulijarru(Ovi2 ovi){
		return TUULIJARRU_KOODI;
	}

	/** Lukee tekstikentän ensin dokumenttiin kuulumattomista, sitten dokumentin kentistä. Puuttuva kenttä -> "". */
	private static String hae_tekstikentta(Ovi2 ovi, String kentta){
		try{
			if(ovi.getDokumenttiin_kuulumattomat_kentat().containsKey(kentta)){
				String arvo = ovi.getDokumenttiin_kuulumattomat_kentat().get(kentta).getStringValue();
				if(arvo != null && !"".equals(arvo.trim())){
					return arvo;
				}
			}
			if(ovi.getDokumentin_kentat().containsKey(kentta)){
				String arvo = ovi.getDokumentin_kentat().get(kentta).getStringValue();
				if(arvo != null){
					return arvo;
				}
			}
		}
		catch(Exception e){
			//kenttää ei ole tällä ovella
		}
		return "";
	}

	/**
	 * Lehden lasikoot: ovimallikohtaiset, tai ovikohtainen poikkeava valoaukko jos sellainen on.
	 * Sama haku kuin Liite_lasitilaus_EXCEL.tulosta ja Liite_kokoonpanoluettelo_PDF.
	 */
	private static List<Tietokantaolio> hae_lehden_lasikoot(Ovi2 ovi){
		List<Tietokantaolio> lasikoot = Liite_lasitilaus_EXCEL.hae_ovimallikohtaiset_lasikoot(ovi);
		Tietokantaolio valoaukko_asetus = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(
				ovi.getFormID() + "kayntiovi",
				TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET,
				TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET,
				TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		if(valoaukko_asetus != null){
			lasikoot.clear();
			lasikoot.add(valoaukko_asetus);
		}
		return lasikoot;
	}

	/**
	 * Lasin nimike Alutecin sarakkeeseen, esim. "Float 6mm Karkaistu".
	 *
	 * Järjestys:
	 *  1. LASIRAKENNETIEDOT-dokumentin lasielementin_rakenne (linkitys Liite_lasitilaus_EXCEL.hae_lasirakenteet),
	 *     jos lasirakennetiedot-listat on annettu ja ovelle löytyy lasirakenne.
	 *  2. Oven oma lasitus-valinta tekstinä (sama kuin kokoonpanoluettelon "Lasitus: ..."-rivi).
	 *  3. lasivahvuus-valinta tekstinä.
	 *  4. Tyhjä.
	 *
	 * TODO: tarkista, vastaako teksti Alutecin odottamaa nimikettä vai tarvitaanko erillinen mappaus.
	 */
	private String hae_lasin_nimike(Ovi2 ovi, List<Tietokantaolio> lasikoot){
		String nimike = hae_lasielementin_rakenne(ovi, lasikoot);
		if("".equals(nimike)){
			nimike = hae_tekstikentta(ovi, "lasitus").trim();
		}
		if("".equals(nimike)){
			nimike = hae_tekstikentta(ovi, "lasivahvuus").trim();
		}
		return nimike;
	}

	/** lasielementin_rakenne LASIRAKENNETIEDOT-dokumentista, tai "" jos listoja ei ole tai rakennetta ei löydy. */
	private String hae_lasielementin_rakenne(Ovi2 ovi, List<Tietokantaolio> lasikoot){
		if(lasirakennetiedot_kaikki_uudet == null || lasirakennetiedot_kaikki_vanhat == null){
			return "";
		}
		try{
			HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(
					Asetushallinta.hae_kaikki_ovimallikohtaiset_lasikoot(), "ovimalli");
			List<Tietokantaolio> rakenteilla = Liite_lasitilaus_EXCEL.hae_lasirakenteet(
					lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat,
					"kayntiovi", ovi, lasikoot, lasikootByOvimalliId);
			for(Tietokantaolio lasikoko: rakenteilla){
				List<Tietokantaolio> lasirakennetiedot = lasikoko.getSisalto().get(TIETOKANTALUOKKA.LASIRAKENNETIEDOT);
				if(lasirakennetiedot != null && lasirakennetiedot.size() > 0){
					String rakenne = lasirakennetiedot.get(0).getDokumentin_kentat().get("lasielementin_rakenne").getStringValue();
					if(rakenne != null && !"".equals(rakenne.trim())){
						return rakenne.trim();
					}
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return "";
	}
}