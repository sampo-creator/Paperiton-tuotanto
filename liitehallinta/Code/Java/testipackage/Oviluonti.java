package testipackage;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.edux.Formatointi;
import fi.edux.Liite_kokoonpanoluettelo_PDF;
import fi.edux.Liite_levyluettelo_EXCEL;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.Tietokantaolio;
import fi.sentatel.notesorm.Tietokantaolio.DOKUMENTIN_KENTTATYYPPI;

import testipackage.Ovi2;
import testipackage.ENUMS.KATISYYS;
import testipackage.ENUMS.LASITUS;
import testipackage.ENUMS.OVILUOKKA;
import testipackage.ENUMS.PARIOVITIETO;
import testipackage.ENUMS.RAKENNE;
import testipackage.ENUMS.TAYSLASINEN;

public class Oviluonti {

	public static String sisaanavattava_karmi_id = "";

	public static void tayta_ovitiedot(Ovi2 ovi) {

		HashMap<String,String> ovimalliidmap = new HashMap<String,String>();
		//Helle Sidefelt
		ovimalliidmap.put("C4ACBA53C64D45A7C22587F200354640","A9BF78EA92A05213C22587CE00375EFF");
		//Helt Sidefelt
		ovimalliidmap.put("E50F36CF44EEFA5CC22587F2003580CD","A63D57AE6C3AFDE3C22587CE0037754F");
		//Katrine Sidefelt
		ovimalliidmap.put("0FA83467D2B741DAC22587F200359F0E","E230B5682E183FA2C22587CE00376D42");
		//Renate Sidefelt
		ovimalliidmap.put("223A66E04FB7094AC22587F20035D392","4C81B6D2AE318DA6C22587CE00377F65");
		//Tett Sidefelt
		ovimalliidmap.put("66EF98E994A581EAC22587F20035E9C8","82782B2CECDDCEF5C22587CE00378ABD");
		//Sotra Sidefelt
		ovimalliidmap.put("1620A5835FE2D53FC2258A0100423F8F","862EE36D3B5DDA5AC2258A2100229F47");
		String ovimalliid = ovi.getDokumentin_kentat().get("ovimalli").getStringValue();
		if(ovimalliidmap.keySet().contains(ovimalliid)){
			ovi.getDokumentin_kentat().get("ovimalli").setStringValue(ovimalliidmap.get(ovimalliid));
		}

		// muokataan ovimallin nimi kerrostaso-oville
		Dokumentin_kentta analysoitava_kentta = ovi
				.getDokumenttiin_kuulumattomat_kentat().get("ovimalli");
		String nimi = analysoitava_kentta.getStringValue().toLowerCase();
		if (nimi.contains("kerrostaso ovi")) {
			analysoitava_kentta.setStringValue("Kerrostaso-ovi");
			if (nimi.contains("lasiaukolla")) {
				analysoitava_kentta
						.setStringValue("Kerrostaso-ovi lasiaukolla");
			}
		}

		// alustetaan kentät enumerointeja varten
		List<String> enum_kenttanimet = Arrays.asList("enum_oviluokka",
				"enum_ovirakenne", "enum_katisyys", "enum_tayslasinen",
				"enum_pariovitieto", "enum_lasitus");
		for (String enum_kenttanimi : enum_kenttanimet) {
			Dokumentin_kentta kentta = new Dokumentin_kentta(
					DOKUMENTIN_KENTTATYYPPI.ENUMEROINTI);
			ovi.getDokumenttiin_kuulumattomat_kentat().put(enum_kenttanimi,
					kentta);
		}

		String huom = ovi.getDokumentin_kentat().get("huom").getStringValue();
		String palotiiviste = ovi.getDokumenttiin_kuulumattomat_kentat().get("palotiiviste").getStringValue();
		if (palotiiviste != null && !"".equals(palotiiviste)) {
		    // Tarkista, ettei "huom" sisällä jo "palotiiviste"-sanaa
		    if (!huom.contains("Palotiiviste")&& !huom.contains("Ei palotiivistettä")) {
		        if ("".equals(huom)) {
		            ovi.getDokumentin_kentat().get("huom").setStringValue(palotiiviste);
		        } else {
		            ovi.getDokumentin_kentat().get("huom").setStringValue(huom + ", " + palotiiviste);
		        }
		    }
		}
	/*	if(!"".equals(palotiiviste) && palotiiviste != null){
			if("".equals(huom)){
				ovi.getDokumentin_kentat().get("huom").setStringValue(palotiiviste);
			}
			else{
				ovi.getDokumentin_kentat().get("huom").setStringValue(huom + ", " + palotiiviste);
			}
		}*/
/*		String karmivari = ovi.getDokumenttiin_kuulumattomat_kentat().get("karmivari").getStringValue();

		if(!"".equals(karmivari)  && karmivari != null){
			if("".equals(huom)){
				ovi.getDokumentin_kentat().get("huom").setStringValue("karmiväri: " + karmivari);
			}
			else{
				ovi.getDokumentin_kentat().get("huom").setStringValue(huom + ", karmiväri: " + karmivari);
			}
		}
		
		
		String karmivari2 = ovi.getDokumenttiin_kuulumattomat_kentat().get("karmivari2").getStringValue();
		if(!"".equals(karmivari2) && karmivari2 != null){
			if("".equals(huom)){
				ovi.getDokumentin_kentat().get("huom").setStringValue("karmiväri: " + karmivari2);
			}
			else{
				ovi.getDokumentin_kentat().get("huom").setStringValue(huom + ", karmiväri: " + karmivari2);
			}
		}*/
		
		// haetaan kenttien arvot, jotka määräävät enumeroinnit
		double sarana_lkm = ovi.getDokumentin_kentat().get("sarana_lkm")
				.getDoubleValue();
		String oviluokka = ovi.getDokumentin_kentat().get("oviluokka")
				.getStringValue();
		String ovityyppi = ovi.getDokumentin_kentat().get("ovityyppi")
				.getStringValue();
		String rakenne = ovi.getDokumenttiin_kuulumattomat_kentat().get(
				"ovirakenne").getStringValue();
		String parioven_tyyppi = ovi.getDokumentin_kentat().get("pariovi")
				.getStringValue();
//		if("Viennin levikkeet".equals(ovityyppi)){
//			ovi.getDokumentin_kentat().get("ovikatisyys").setStringValue("oikea");
//		}
		String ovikatisyys = ovi.getDokumentin_kentat().get("ovikatisyys")
				.getStringValue();
		String lasitus = ovi.getDokumenttiin_kuulumattomat_kentat().get(
				"lasitus").getStringValue();
		String lasiaukkokorkeus_S = ovi.getDokumenttiin_kuulumattomat_kentat()
				.get("lasiaukkokorkeus").getStringValue();
		String lasiaukko = ovi.getDokumenttiin_kuulumattomat_kentat().get(
				"lasiaukko").getStringValue();

		if (ovi.getDokumentin_kentat().get("oviid").getStringValue().equals(
				"B4177DEEF1913972C225874400277B80")) {
		}

		// asetetaan enumerointien arvot
		if (lasiaukkokorkeus_S.toLowerCase().contains("täysilasinen")
				|| lasiaukko.toLowerCase().contains("täysilasinen")) {
			ovi.getDokumenttiin_kuulumattomat_kentat().get("enum_tayslasinen")
					.setEnumerointi(TAYSLASINEN.KYLLA);
		}
		if (lasitus.toLowerCase().contains("kirkas")) {
			ovi.getDokumenttiin_kuulumattomat_kentat().get("enum_lasitus")
					.setEnumerointi(LASITUS.KIRKAS);
		}
		if (lasitus.toLowerCase().contains("stippolyte")) {
			ovi.getDokumenttiin_kuulumattomat_kentat().get("enum_lasitus")
					.setEnumerointi(LASITUS.STIPPOLYTE);
		}
		if (lasitus.toLowerCase().contains("satiini")) {
			ovi.getDokumenttiin_kuulumattomat_kentat().get("enum_lasitus")
					.setEnumerointi(LASITUS.SATIINI);
		}
		if (ovikatisyys.toLowerCase().contains("oikea")) {
			ovi.getDokumenttiin_kuulumattomat_kentat().get("enum_katisyys")
					.setEnumerointi(KATISYYS.OIKEA);
		}
		if (ovikatisyys.toLowerCase().contains("vasen")) {
			ovi.getDokumenttiin_kuulumattomat_kentat().get("enum_katisyys")
					.setEnumerointi(KATISYYS.VASEN);
		}
		if (parioven_tyyppi.toLowerCase().contains("tasajakoinen pariovi")) {
			ovi.getDokumenttiin_kuulumattomat_kentat().get("enum_pariovitieto")
					.setEnumerointi(PARIOVITIETO.TASAJAKOINEN_PARIOVI);
		}
		if (parioven_tyyppi.toLowerCase().contains(
				"levikkeellinen ovi, käyntiovi")) {
			ovi.getDokumenttiin_kuulumattomat_kentat().get("enum_pariovitieto")
					.setEnumerointi(PARIOVITIETO.LEVIKE);
		}
		if (parioven_tyyppi.toLowerCase().contains("levikkeellinen pariovi")) {
			ovi.getDokumenttiin_kuulumattomat_kentat().get("enum_pariovitieto")
					.setEnumerointi(PARIOVITIETO.LEVIKE);
		}

		// lista kentistä, jotka oven tietoihin luodaan ja täytetään (STRING)
		List<String> stringFields = Arrays.asList("sisavari_lopullinen",
				"ulkovari_lopullinen", "pintakasittely_erikoisvari_sisa",
				"pintakasittely_erikoisvari_ulko", "lukkotyosto", "vastarauta",
				"eriste", "karmin_tyyppi", "kynnystyyppi", "valittu",
				"pitkasulkija", "saranatyyppi");
		for (String stringField : stringFields) {
			Dokumentin_kentta kentta = new Dokumentin_kentta(
					DOKUMENTIN_KENTTATYYPPI.STRING);
			ovi.getDokumentin_kentat().put(stringField, kentta);
		}

		// lista kentistä, jotka oven tietoihin luodaan ja täytetään (DOUBLE)
		List<String> doubleFields = Arrays.asList("kayntivalikorjaus",
				"kayntivali_ala", "kayntivali_yla", "kayntivali",
				"karmin_sisaleveys", "leikkuuvara",
				"levikkeellisen_oven_limitys", "jakopuiden_lkm",
				"karmin_leveys", "kynnyksen_paksuus_ulkoapain",
				"karmin_pituus_vaaka", "karmin_paksuus", "kyntesyvyys",
				"runkopuun_pituus_pystypuu", "karmin_pituus_pysty",
				"kynnyksen_pituus", "runkopuun_paksuus",
				"runkopuun_leveys_jakopuu", "runkopuun_leveys_pystypuu",
				"runkopuun_leveys_vaakapuu", "ovilehden_korkeus",
				"runkopuun_pituus_vaakapuu", "runkopuun_pituus_jakopuu",
				"ovilehden_leveys", "ovilehden_leveys_levikeovi",
				"runkopuun_pituus_vaakapuu_levikeovi",
				"runkopuun_pituus_jakopuu_levikeovi", "pintalevyn_leveys",
				"pintalevyn_leveys_levikeovi", "pintalevyn_vahvuus",
				"rakennekohtainen_levikevahennys",
				"rakennekohtainen_levikevahennys_pariovi",
				"rakennekohtainen_levikesaato",
				"rakennekohtainen_levikesaato2", "sarana_lkm", "huuli_vaaka",
				"huuli_pysty", "pitkasulkijan_pituus", "lisalimitys",
				"pintalevyn_leveyslisays", "pintalevyn_korkeuslisays",
				"kertopuuvahennys");
		for (String doubleField : doubleFields) {
			Dokumentin_kentta kentta = new Dokumentin_kentta(
					DOKUMENTIN_KENTTATYYPPI.DOUBLE);
			ovi.getDokumentin_kentat().put(doubleField, kentta);
		}

		HashMap<String, String> varit = Apufunktiot
				.aseta_pintakasittelyvarit(ovi);
		ovi.getDokumentin_kentat().get("sisavari_lopullinen").setStringValue(
				varit.get("sisavari"));
		ovi.getDokumentin_kentat().get("ulkovari_lopullinen").setStringValue(
				varit.get("ulkovari"));

		// asetetaan vakioarvoja
		// ovi.getDokumentin_kentat().get("vastarauta").setStringValue("Vastarauta VR/0092-B CR");
		ovi.getDokumentin_kentat().get("lukkotyosto").setStringValue(
				"Abloy Onefit, molemmat reikäporaukset");
		ovi.getDokumentin_kentat().get("kayntivali_ala").setDoubleValue(3);
		ovi.getDokumentin_kentat().get("kayntivali_yla").setDoubleValue(3);
		ovi.getDokumentin_kentat().get("kayntivali").setDoubleValue(3);
		ovi.getDokumentin_kentat().get("karmin_sisaleveys").setDoubleValue(30);

		// tyypillisiä arvoja
		ovi.getDokumentin_kentat().get("pintalevyn_leveyslisays")
				.setDoubleValue(16);
		ovi.getDokumentin_kentat().get("pintalevyn_korkeuslisays")
				.setDoubleValue(12);

		// tuodaan ennaltatäytettyjen kenttien tiedot helpossa muodossa
		// käytettävÃ¤ksi
		double ovileveys = ovi.getDokumentin_kentat().get("ovileveys")
				.getDoubleValue();
		double ovikorkeus = ovi.getDokumentin_kentat().get("ovikorkeus")
				.getDoubleValue();
		String karmisyvyys = ovi.getDokumenttiin_kuulumattomat_kentat().get(
				"karmisyvyys").getStringValue();
		double karmin_paksuus = ovi.getDokumenttiin_kuulumattomat_kentat().get(
				"karmisyvyys").getDoubleValue();
		double lasiaukkokorkeus = ovi.getDokumentin_kentat().get(
				"lasiaukkokorkeus").getDoubleValue();
		if (karmisyvyys.toLowerCase().contains("erikois")) {
			karmin_paksuus = ovi.getDokumentin_kentat().get("karmisyvyys2")
					.getDoubleValue();
			ovi.getDokumenttiin_kuulumattomat_kentat().get("karmisyvyys")
					.setDoubleValue(karmin_paksuus);
		}
		ovi.getDokumentin_kentat().get("karmin_pituus_pysty").setDoubleValue(
				ovikorkeus - 39);

		// lisätään oven nimeen SA jos sisäänavattava
		if (Ovi2.sisaanavattava_karmi(ovi)) {
			String ovimalli = ovi.getDokumenttiin_kuulumattomat_kentat().get(
					"ovimalli").getStringValue();
			ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli")
					.setStringValue("SA " + ovimalli);
		}
		
		//Täydennetään painikekentän teksti
		String painike = ovi.getDokumenttiin_kuulumattomat_kentat().get("painike").getStringValue();
		String painike_asennus = ovi.getDokumenttiin_kuulumattomat_kentat().get("painike_asennus").getStringValue();
		ovi.getDokumenttiin_kuulumattomat_kentat().get("painike").setStringValue(painike + " (" + painike_asennus + ")");

		// TARKASTETAAN ONKO KYSEESSÄ KIINTEÄ LEVIKE
		boolean etsi_kiintean_levikkeen_rakenne = Oviluonti
				.on_kiintea_levike(ovi);
		// OVEN TYYPIN JA RAKENTEEN VAIKUTUS MITTALUKUIHIN
		if ("Muut".equals(oviluokka) && !etsi_kiintean_levikkeen_rakenne) {
			String ikkunarakenne = "C6A24D2D279D9AD9C225858A003DB617";
			ovi.getDokumentin_kentat().get("ovirakenne").setStringValue(
					ikkunarakenne);
			ovi.getDokumenttiin_kuulumattomat_kentat().get("ovirakenne")
					.setStringValue("Ikkunarakenne");

			ovi.getDokumenttiin_kuulumattomat_kentat().get("enum_oviluokka")
					.setEnumerointi(OVILUOKKA.MUUT);
			ovi.getDokumentin_kentat().get("ovilehden_leveys").setDoubleValue(
					ovileveys);
			ovi.getDokumentin_kentat().get("ovilehden_korkeus").setDoubleValue(
					ovikorkeus);
			ovi.getDokumenttiin_kuulumattomat_kentat().get("enum_katisyys")
					.setEnumerointi(KATISYYS.TYHJA);
			if (ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli")
					.getStringValue().trim().equals("VS-Ikkuna")) {
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(RAKENNE.VS_IKKUNA);
				ovi.getDokumentin_kentat().get("karmin_tyyppi").setStringValue(
						"Karmi VS");
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(27);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(27);
				etsi_kiintean_levikkeen_rakenne = false;
			}
			if (ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli")
					.getStringValue().contains("VS-Ikkuna tasolasi")) {
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(
						RAKENNE.VS_IKKUNA_TASOLASI);
				ovi.getDokumentin_kentat().get("karmin_tyyppi").setStringValue(
						"Karmi VS"/*
								 * +
								 * Formatointi.format4(Math.ceil(karmin_paksuus
								 * ))
								 */);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(30);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(30);
			}
			if (ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli")
					.getStringValue().contains("EK-Sivuikkuna")) {
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne")
						.setEnumerointi(RAKENNE.EK_SIVUIKKUNA);
				ovi.getDokumentin_kentat().get("karmin_tyyppi").setStringValue(
						"Karmi EK");
			}
			if (ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli")
					.getStringValue().contains("EK-Yläikkuna")) {
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(RAKENNE.EK_YLAIKKUNA);
				ovi.getDokumentin_kentat().get("karmin_tyyppi").setStringValue(
						"Karmi EK");
			}
			if (ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli")
					.getStringValue().contains("EK")) {
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(29);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(29);
				if (karmin_paksuus > 114.9) {
					ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
							.setDoubleValue(29);
					ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
							.setDoubleValue(29);
				}
			}
			ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
					.setDoubleValue(
							ovikorkeus
									- 2
									* ovi.getDokumentin_kentat().get(
											"runkopuun_leveys_pystypuu")
											.getDoubleValue());
			ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu")
					.setDoubleValue(ovileveys);
		}
		if ("Paneeliovi".equals(oviluokka) || etsi_kiintean_levikkeen_rakenne) {
			ovi.getDokumentin_kentat().get("lisalimitys").setDoubleValue(12);
			ovi.getDokumentin_kentat().get("kayntivalikorjaus").setDoubleValue(
					1);
			ovi.getDokumentin_kentat().get("levikkeellisen_oven_limitys")
					.setDoubleValue(12);
			ovi.getDokumenttiin_kuulumattomat_kentat().get("enum_oviluokka")
					.setEnumerointi(OVILUOKKA.PANEELIOVI);
			ovi.getDokumentin_kentat().get("karmin_tyyppi").setStringValue(
					ovi.getOviluokka().toString()
							+ " karmi "
							+ ovi.getDokumentin_kentat().get("ovityyppi")
									.getStringValue());
			ovi.getDokumentin_kentat().get("kynnystyyppi").setStringValue(
					"Kynnys " + ovi.getOviluokka() + " kovapuu "
							+ Formatointi.format4(Math.ceil(karmin_paksuus)));

			if (TAYSLASINEN.EI.equals(ovi.getTayslasinen())) {
				ovi.getDokumentin_kentat().get("jakopuiden_lkm")
						.setDoubleValue(2);
			}
			// ovi.getDokumentin_kentat().get("karmin_leveys").setDoubleValue(30.0);
			ovi.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain")
					.setDoubleValue(13);
			ovi.getDokumentin_kentat().get("karmin_pituus_vaaka")
					.setDoubleValue(ovileveys);
			if ("Mökkiovi -rakenne".equals(rakenne)) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumentin_kentat().get("rakennekohtainen_levikesaato2")
						.setDoubleValue(-12);
				double vakiokarmin_paksuus = 92;
				if (karmin_paksuus < vakiokarmin_paksuus - 0.1
						|| karmin_paksuus > vakiokarmin_paksuus + 0.1) {
					ovi
							.getDokumentin_kentat()
							.get("karmin_tyyppi")
							.setStringValue(
									ovi.getOviluokka().toString() + " karmi"/*
																			 * +
																			 * " "
																			 * +
																			 * Formatointi
																			 * .
																			 * format3
																			 * (
																			 * karmin_paksuus
																			 * )
																			 */);
				}
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(
						RAKENNE.MOKKIOVIRAKENNE);
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 50);
				ovi.getDokumentin_kentat().get("karmin_pituus_pysty")
						.setDoubleValue(ovikorkeus - 20);
				ovi.getDokumentin_kentat().get("kynnyksen_pituus")
						.setDoubleValue(ovileveys - 60);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(40.0);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(87.0);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(87.0);
				ovi.getDokumentin_kentat().get("eriste").setStringValue(
						"Lasivilla");
				ovi.getDokumentin_kentat().get("kyntesyvyys").setDoubleValue(0);

				// double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi =
				// (double)(ovileveys - 406)/(double)2;
				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 418)
						/ (double) 2;
				int ajovahennys = 0;

				// log("tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi: "
				// + tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi);
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi,
						ajovahennys, ajovahennys);
				// log("a2: " +
				// ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu").getDoubleValue());

			}
			if ("Massiivipuurakenne".equals(rakenne)) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(
						RAKENNE.MASSIIVIPUURAKENNE);
				ovi.getDokumentin_kentat().get("karmin_tyyppi").setStringValue(
						"Karmi LOWE"/*
									 * + " " +
									 * Formatointi.format4(karmin_paksuus)
									 */);
				ovi.getDokumentin_kentat().get("kynnystyyppi").setStringValue(
						"Kynnys LOWE " + Formatointi.format4(karmin_paksuus));
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 52);
				ovi.getDokumentin_kentat().get("karmin_pituus_pysty")
						.setDoubleValue(ovikorkeus - 39);
				ovi.getDokumentin_kentat().get("kynnyksen_pituus")
						.setDoubleValue(ovileveys);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(66.0);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(87.0);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(87.0);
				ovi.getDokumentin_kentat().get("eriste").setStringValue(
						"SPU uretaanieriste");
				ovi.getDokumentin_kentat().get("kyntesyvyys").setDoubleValue(0);

				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 406)
						/ (double) 2;
				int ajovahennys = 0;

				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi,
						ajovahennys, ajovahennys);

			}
			if (lasiaukkokorkeus > 0) {
				double korjaus = 104;
				double korjattu_korkeus = ovi.getDokumentin_kentat().get(
						"lasiaukkokorkeus").getDoubleValue()
						- korjaus;
				ovi.getDokumentin_kentat().get("lasiaukkokorkeus")
						.setDoubleValue(korjattu_korkeus);
			}
			ovi.getDokumentin_kentat().get("runkopuun_leveys_jakopuu")
					.setDoubleValue(
							ovi.getDokumentin_kentat().get(
									"runkopuun_leveys_vaakapuu")
									.getDoubleValue());
		}
		if ("Ulko-ovi".equals(oviluokka)
				|| "hdf-pintaiset".equals(ovityyppi.toLowerCase())
				|| "den".equals(ovityyppi.toLowerCase())
				|| "Viennin ovet".equals(oviluokka)
				|| etsi_kiintean_levikkeen_rakenne) {

			ovi.getDokumentin_kentat().get("leikkuuvara").setDoubleValue(10);
			ovi.getDokumentin_kentat().get("levikkeellisen_oven_limitys")
					.setDoubleValue(12);
			ovi.getDokumenttiin_kuulumattomat_kentat().get("enum_oviluokka")
					.setEnumerointi(OVILUOKKA.ULKO_OVI);

			ovi.getDokumentin_kentat().get("karmin_tyyppi").setStringValue(
					"Karmi LOWE"/*
								 * + " " +Formatointi.format4( karmin_paksuus)
								 */);
			ovi.getDokumentin_kentat().get("kynnystyyppi").setStringValue(
					"Kynnys LOWE " + Formatointi.format4(karmin_paksuus));
			// ovi.getDokumentin_kentat().get("karmin_leveys").setDoubleValue(30);
			ovi.getDokumentin_kentat().get("kynnyksen_pituus").setDoubleValue(
					ovileveys);
			// ovi.getDokumentin_kentat().get("karmin_pituus_vaaka").setDoubleValue(ovileveys
			// - 4);
			if ("Eturakenne".equals(rakenne)) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumentin_kentat().get("karmin_pituus_pysty")
						.setDoubleValue(ovikorkeus - 18 - 9);
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(RAKENNE.ETURAKENNE);
				ovi.getDokumentin_kentat().get("karmin_tyyppi").setStringValue(
						ovi.getOviluokka().toString()/*
													 * + " karmi " +
													 * ovi.getDokumentin_kentat
													 * ().get("ovityyppi").
													 * getStringValue()
													 */);
				ovi.getDokumentin_kentat().get("kynnystyyppi").setStringValue(
						"Kynnys "
								+ ovi.getOviluokka()
								+ " kovapuu "
								+ Formatointi
										.format4(Math.ceil(karmin_paksuus)));
				ovi.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain")
						.setDoubleValue(15);
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 38);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(53.4);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(60);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(87);
				ovi.getDokumentin_kentat().get("eriste").setStringValue(
						"EPS-200 53,4mm");
				ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
						.setDoubleValue(4);
				if (Liite_levyluettelo_EXCEL.on_viilupintainen_ovi(ovi)) {
					ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
							.setDoubleValue(4);
				}
				ovi.getDokumentin_kentat().get("kyntesyvyys")
						.setDoubleValue(15);

				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 288)
						/ (double) 2;
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi);
			}
			if ("EI15 -rakenne".equals(rakenne)) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(RAKENNE.EI15_PALORAKENNE);
				ovi.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain")
						.setDoubleValue(16);
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 42);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(53.4);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(60);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(87);
				ovi.getDokumentin_kentat().get("eriste").setStringValue(
						"FF-Pir 53,4mm");
				ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
						.setDoubleValue(6);
				ovi.getDokumentin_kentat().get("kyntesyvyys")
						.setDoubleValue(15);

				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 288)
						/ (double) 2;
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi);
			}
			if ("Vakiorakenne".equals(rakenne)) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(RAKENNE.VAKIORAKENNE);
				ovi.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain")
						.setDoubleValue(16);
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 42);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(53.4);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(60);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(87);
				ovi.getDokumentin_kentat().get("eriste").setStringValue(
						"EPS-200 53,4mm");
				ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
						.setDoubleValue(6);
				ovi.getDokumentin_kentat().get("kyntesyvyys")
						.setDoubleValue(15);

				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 288)
						/ (double) 2;
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi);
			}
			if ("Matalaenergiarakenne".equals(rakenne)) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(
						RAKENNE.MATALAENERGIARAKENNE);
				ovi.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain")
						.setDoubleValue(16);
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 42);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(64);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(60);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(87);
				ovi.getDokumentin_kentat().get("eriste").setStringValue(
						"Hiilieriste 64mm");
				ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
						.setDoubleValue(4);
				ovi.getDokumentin_kentat().get("kyntesyvyys")
						.setDoubleValue(30);

				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 288)
						/ (double) 2;
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi);
			}
			if ("Matalaenergiarakenne2".equals(rakenne)) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(
						RAKENNE.MATALAENERGIARAKENNE2);
				ovi.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain")
						.setDoubleValue(16);
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 42);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(69.4);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(60);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(87);
				ovi.getDokumentin_kentat().get("eriste").setStringValue(
						"EPS 69,7mm");
				ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
						.setDoubleValue(4);
				ovi.getDokumentin_kentat().get("kyntesyvyys")
						.setDoubleValue(30);
				

				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 288)
						/ (double) 2;
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi);
			}
			if ("Vakiorakenne (DEN)".equals(rakenne)) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(
						RAKENNE.VAKIORAKENNE_DEN);
				ovi.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain")
						.setDoubleValue(12);
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 42);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(69.4);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(60);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(60);
				ovi.getDokumentin_kentat().get("eriste").setStringValue(
						"EPS 69,7mm");
				ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
						.setDoubleValue(4);
				ovi.getDokumentin_kentat().get("kyntesyvyys")
						.setDoubleValue(40);

				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 288)
						/ (double) 2;
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi);
			}
			if ("Matalaenergiarakenne (DEN)".equals(rakenne)) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(
						RAKENNE.MATALAENERGIARAKENNE_DEN);
				ovi.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain")
						.setDoubleValue(12);
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 42);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(69.4);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(60);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(60);
				ovi.getDokumentin_kentat().get("eriste").setStringValue(
						"Hiili 69,4mm");
				ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
						.setDoubleValue(4);
				ovi.getDokumentin_kentat().get("kyntesyvyys")
						.setDoubleValue(40);

				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 288)
						/ (double) 2;
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi);
			}
			
			if ("dB-rakenne".equals(rakenne)) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(
						RAKENNE.DESIBELIRAKENNE);
				ovi.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain")
						.setDoubleValue(16);
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 42);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(64);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(60);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(87);
				ovi.getDokumentin_kentat().get("eriste").setStringValue(
						"PUR 52mm + gyproc");
				ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
						.setDoubleValue(6);
				ovi.getDokumentin_kentat().get("kyntesyvyys")
						.setDoubleValue(30);

				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 288)
						/ (double) 2;
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi);
			}
			if ("Palo EI30 -rakenne".equals(rakenne)) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(RAKENNE.PALO_EI30);
				ovi.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain")
						.setDoubleValue(16);
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 42);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(64);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(60);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(87);
				ovi.getDokumentin_kentat().get("eriste").setStringValue(
						"PUR 52mm + gyproc");
				ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
						.setDoubleValue(6);
				ovi.getDokumentin_kentat().get("kyntesyvyys")
						.setDoubleValue(30);

				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 288)
						/ (double) 2;
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi);

			}
			if ("Passiivirakenne".equals(rakenne)) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(
						RAKENNE.PASSIIVIRAKENNE);
				ovi.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain")
						.setDoubleValue(16);
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 42);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(64);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(60);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(87);
				ovi.getDokumentin_kentat().get("eriste").setStringValue(
						"PUR 64mm");
				ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
						.setDoubleValue(6);
				ovi.getDokumentin_kentat().get("kyntesyvyys")
						.setDoubleValue(30);

				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 288)
						/ (double) 2;
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi);
			}
			if ("Etupalorakenne".equals(rakenne)) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(
						RAKENNE.ETURAKENNE_PALO_OVI);
				ovi.getDokumentin_kentat().get("karmin_pituus_pysty")
						.setDoubleValue(ovikorkeus - 18 - 9);
				ovi.getDokumentin_kentat().get("karmin_tyyppi").setStringValue(
						ovi.getOviluokka().toString()
								+ " karmi "
								+ ovi.getDokumentin_kentat().get("ovityyppi")
										.getStringValue());
				ovi.getDokumentin_kentat().get("kynnystyyppi").setStringValue(
						"Kynnys "
								+ ovi.getOviluokka()
								+ " kovapuu "
								+ Formatointi
										.format4(Math.ceil(karmin_paksuus)));
				ovi.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain")
						.setDoubleValue(15);
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 38);
				if (karmin_paksuus < 106) {
					ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
							.setDoubleValue(ovikorkeus - 40);
				}
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(53.4);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(60);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(87);
				ovi.getDokumentin_kentat().get("eriste").setStringValue(
						"Pellavalevy 2x25mm");
				ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
						.setDoubleValue(3.2);
				if (Liite_levyluettelo_EXCEL.on_viilupintainen_ovi(ovi)) {
					ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
							.setDoubleValue(6);
				}
				ovi.getDokumentin_kentat().get("kyntesyvyys")
						.setDoubleValue(15);

				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 290)
						/ (double) 2;
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi);

			}
			if ("Basic struktur".equals(rakenne)) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumentin_kentat().get("karmin_pituus_pysty")
						.setDoubleValue(ovikorkeus - 27);
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(
						RAKENNE.BASIC_STRUCTURE);
				ovi.getDokumentin_kentat().get("karmin_tyyppi").setStringValue(
						ovi.getOviluokka().toString()
								+ " karmi "
								+ ovi.getDokumentin_kentat().get("ovityyppi")
										.getStringValue());
				ovi.getDokumentin_kentat().get("kynnystyyppi").setStringValue(
						"Kynnys "
								+ ovi.getOviluokka()
								+ " kovapuu "
								+ Formatointi
										.format4(Math.ceil(karmin_paksuus)));
				ovi.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain")
						.setDoubleValue(15);
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 40);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(53.4);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(60);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(87);
				ovi.getDokumentin_kentat().get("eriste").setStringValue(
						"EPS-200 53,4mm");
				ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
						.setDoubleValue(3.2);
				if (Liite_levyluettelo_EXCEL.on_viilupintainen_ovi(ovi)) {
					ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
							.setDoubleValue(6);
				}
				ovi.getDokumentin_kentat().get("kyntesyvyys")
						.setDoubleValue(15);

				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 290)
						/ (double) 2;
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi);

			}
			if ("Harmonie78mm".equals(rakenne)) {
				etsi_kiintean_levikkeen_rakenne = false;

				ovi.getDokumentin_kentat().get("karmin_pituus_pysty")
						.setDoubleValue(ovikorkeus - 44);
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(RAKENNE.HARMONIE78MM);
				ovi.getDokumentin_kentat().get("karmin_tyyppi").setStringValue(
						ovi.getOviluokka().toString()
								+ " karmi "
								+ ovi.getDokumentin_kentat().get("ovityyppi")
										.getStringValue());
				ovi.getDokumentin_kentat().get("kynnystyyppi").setStringValue(
						"Kynnys "
								+ ovi.getOviluokka()
								+ " kovapuu "
								+ Formatointi
										.format4(Math.ceil(karmin_paksuus)));
				ovi.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain")
						.setDoubleValue(15);
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 40);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(69.4);
				// ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu").setDoubleValue(50);
				// ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu").setDoubleValue(50);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(60);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(60);

				ovi.getDokumentin_kentat().get("karmin_sisaleveys")
						.setDoubleValue(28 + 2.5);
				ovi.getDokumentin_kentat().get("kynnyksen_pituus")
						.setDoubleValue(ovileveys);
				ovi.getDokumentin_kentat().get("eriste").setStringValue(
						"EPS 69,7mm");
				ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
						.setDoubleValue(4);

				if (Liite_levyluettelo_EXCEL.on_viilupintainen_ovi(ovi)) {
					ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
							.setDoubleValue(6);
				}
				ovi.getDokumentin_kentat().get("kyntesyvyys")
						.setDoubleValue(15);
				ovi.getDokumentin_kentat().get("pintalevyn_leveyslisays")
						.setDoubleValue(17);
				ovi.getDokumentin_kentat().get("pintalevyn_korkeuslisays")
						.setDoubleValue(10);

				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 246-44)
						/ (double) 2;
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi);

			}
			if ("Harmonie 63mm".equals(rakenne)) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumentin_kentat().get("karmin_pituus_pysty")
						.setDoubleValue(ovikorkeus - 44);
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(RAKENNE.HARMONIE63MM);
				ovi.getDokumentin_kentat().get("karmin_tyyppi").setStringValue(
						ovi.getOviluokka().toString()
								+ " karmi "
								+ ovi.getDokumentin_kentat().get("ovityyppi")
										.getStringValue());
				ovi.getDokumentin_kentat().get("kynnystyyppi").setStringValue(
						"Kynnys "
								+ ovi.getOviluokka()
								+ " kovapuu "
								+ Formatointi
										.format4(Math.ceil(karmin_paksuus)));
				ovi.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain")
						.setDoubleValue(15);
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 40);// ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu").setDoubleValue(50);
				// ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu").setDoubleValue(50);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(60);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(60);
				ovi.getDokumentin_kentat().get("karmin_sisaleveys")
						.setDoubleValue(28 + 2.5);
				ovi.getDokumentin_kentat().get("kynnyksen_pituus")
						.setDoubleValue(ovileveys);
				ovi.getDokumentin_kentat().get("eriste").setStringValue(
						"EPS-200 53,4mm");
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(53.4);
				ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
						.setDoubleValue(4);
				if (Liite_levyluettelo_EXCEL.on_viilupintainen_ovi(ovi)) {
					ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
							.setDoubleValue(6);
				}
				ovi.getDokumentin_kentat().get("kyntesyvyys")
						.setDoubleValue(15);
				ovi.getDokumentin_kentat().get("pintalevyn_leveyslisays")
						.setDoubleValue(17);
				ovi.getDokumentin_kentat().get("pintalevyn_korkeuslisays")
						.setDoubleValue(10);

				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 246-44)
						/ (double) 2;
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi);

			}
			if (lasiaukkokorkeus > 0) {
				double korjaus = 138;
				double korjattu_korkeus = ovi.getDokumentin_kentat().get(
						"lasiaukkokorkeus").getDoubleValue()
						- korjaus;
				ovi.getDokumentin_kentat().get("lasiaukkokorkeus")
						.setDoubleValue(korjattu_korkeus);
			}
			ovi.getDokumentin_kentat().get("runkopuun_leveys_jakopuu")
					.setDoubleValue(
							ovi.getDokumentin_kentat().get(
									"runkopuun_leveys_vaakapuu")
									.getDoubleValue());
		}
		
		boolean valiovi_sahkolukon_tyosto = false;
		if ("Sisäovi".equals(oviluokka) || etsi_kiintean_levikkeen_rakenne) {
			if ("Välioven rakenne".equals(rakenne)){
				valiovi_sahkolukon_tyosto = Liite_levyluettelo_EXCEL.ovella_sahkolukon_tyosto(ovi);
			}
			
			ovi.getDokumentin_kentat().get("levikkeellisen_oven_limitys")
					.setDoubleValue(10);
			ovi.getDokumentin_kentat().get("kayntivali").setDoubleValue(3.5);
			ovi.getDokumenttiin_kuulumattomat_kentat().get("enum_oviluokka")
					.setEnumerointi(OVILUOKKA.SISAOVI);
			ovi.getDokumentin_kentat().get("karmin_tyyppi").setStringValue(
					ovi.getOviluokka().toString()
							+ " karmi "
							+ ovi.getDokumentin_kentat().get("ovityyppi")
									.getStringValue());
			ovi.getDokumentin_kentat().get("kynnystyyppi").setStringValue(
					"Kynnys " + ovi.getOviluokka() + " kovapuu "
							+ Formatointi.format4(Math.ceil(karmin_paksuus)));
			ovi.getDokumentin_kentat().get("kynnyksen_pituus").setDoubleValue(
					ovileveys);
			ovi.getDokumentin_kentat().get("karmin_pituus_pysty")
					.setDoubleValue(ovikorkeus - 13);
			ovi.getDokumentin_kentat().get("kayntivalikorjaus").setDoubleValue(
					1);
			if ("dB-väliovi rakenne".equals(rakenne)) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumentin_kentat().get("kynnyksen_pituus")
						.setDoubleValue(ovileveys - 60);
				ovi.getDokumentin_kentat().get("pintalevyn_leveyslisays")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get("pintalevyn_korkeuslisays")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get("karmin_sisaleveys")
						.setDoubleValue(30);
				ovi.getDokumentin_kentat().get("leikkuuvara")
						.setDoubleValue(10);
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(RAKENNE.VALIOVI_DB);
				ovi.getDokumentin_kentat().get("kynnystyyppi").setStringValue(
						"EI KYNNYSTä");
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 30);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(28);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(52);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(52);
				ovi.getDokumentin_kentat().get("eriste").setStringValue(
						"28mm pellava");
				ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
						.setDoubleValue(6);
				ovi.getDokumentin_kentat().get("kyntesyvyys")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get("kertopuuvahennys")
						.setDoubleValue(70);
				ovi.getDokumentin_kentat().get(
						"rakennekohtainen_levikevahennys").setDoubleValue(20);

				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 238 + 20)
						/ (double) 2;
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi,
						10, 20);
			}
			if ("Välioven rakenne".equals(rakenne) && !valiovi_sahkolukon_tyosto) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumentin_kentat().get("kynnyksen_pituus")
						.setDoubleValue(ovileveys - 60);
				ovi.getDokumentin_kentat().get("pintalevyn_leveyslisays")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get("pintalevyn_korkeuslisays")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get("karmin_sisaleveys")
						.setDoubleValue(30);
				ovi.getDokumentin_kentat().get("leikkuuvara")
						.setDoubleValue(10);
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(RAKENNE.VALIOVI);
				ovi.getDokumentin_kentat().get("kynnystyyppi").setStringValue(
						"EI KYNNYSTä");
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 30);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(28);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(52);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(52);
				ovi.getDokumentin_kentat().get("eriste").setStringValue(
						"EPS-200 28mm");
				ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
						.setDoubleValue(6);
				ovi.getDokumentin_kentat().get("kyntesyvyys")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get("kertopuuvahennys")
						.setDoubleValue(70);
				ovi.getDokumentin_kentat().get(
						"rakennekohtainen_levikevahennys").setDoubleValue(20);

				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 238 + 20)
						/ (double) 2;
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi,
						10, 20);
			}
			if ("Liukuovirakenne".equals(rakenne)) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumentin_kentat().get("kynnyksen_pituus")
						.setDoubleValue(ovileveys - 60);
				ovi.getDokumentin_kentat().get("pintalevyn_leveyslisays")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get("pintalevyn_korkeuslisays")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get("karmin_sisaleveys")
						.setDoubleValue(30);
				ovi.getDokumentin_kentat().get("leikkuuvara")
						.setDoubleValue(10);
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(RAKENNE.LIUKUOVI);
				ovi.getDokumentin_kentat().get("kynnystyyppi").setStringValue(
						"EI KYNNYSTä");
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus + 10);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(28);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(52);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(52);
				ovi.getDokumentin_kentat().get("eriste").setStringValue(
						"EPS-200 28mm");
				ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
						.setDoubleValue(6);
				ovi.getDokumentin_kentat().get("kyntesyvyys")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get("kertopuuvahennys")
						.setDoubleValue(70);
				ovi.getDokumentin_kentat().get(
						"rakennekohtainen_levikevahennys").setDoubleValue(20);

				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 238 + 20)
						/ (double) 2;
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi,
						10, 20);
			}
			if ("Kerrostaso-oven rakenne".equals(rakenne) || valiovi_sahkolukon_tyosto) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumentin_kentat().get("pintalevyn_leveyslisays")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get("pintalevyn_korkeuslisays")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get("kynnyksen_pituus")
						.setDoubleValue(ovileveys - 60);
				ovi.getDokumentin_kentat().get("kynnystyyppi").setStringValue(
						"Koivukynnys petsattuna tammensävyyn");
				ovi.getDokumentin_kentat().get("huuli_vaaka")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get("huuli_pysty")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get("leikkuuvara")
						.setDoubleValue(30);
				ovi.getDokumentin_kentat().get("saranatyyppi").setStringValue(
						"110-KSS");
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(
						RAKENNE.KERROSTASO_OVI);
				ovi.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain")
						.setDoubleValue(13);
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 20);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(50);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(60);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(60);
				// ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu").setDoubleValue(52);

				ovi.getDokumentin_kentat().get("eriste").setStringValue(
						"Pellavalevy 2x25mm");
				if(valiovi_sahkolukon_tyosto){
					ovi.getDokumentin_kentat().get("eriste").setStringValue("Finnfoam 50mm");
				}
				ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
						.setDoubleValue(6);
				ovi.getDokumentin_kentat().get("kyntesyvyys")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get(
						"rakennekohtainen_levikevahennys").setDoubleValue(7);
				ovi.getDokumentin_kentat().get(
						"rakennekohtainen_levikevahennys_pariovi")
						.setDoubleValue(6);
				if (Liite_levyluettelo_EXCEL.on_viilupintainen_ovi(ovi)) {
					ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
							.setDoubleValue(6);
					// ovi.getDokumentin_kentat().get("pintalevyn_vahvuus").setDoubleValue(3);
					ovi.getDokumentin_kentat().get("runkopuun_paksuus")
							.setDoubleValue(50);
				}

				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 250)
						/ (double) 2;
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi);

			}
			if ("KER40 -rakenne".equals(rakenne)) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumentin_kentat().get("pintalevyn_leveyslisays")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get("pintalevyn_korkeuslisays")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get("kynnyksen_pituus")
						.setDoubleValue(ovileveys - 60);
				ovi.getDokumentin_kentat().get("kynnystyyppi").setStringValue(
						"Koivukynnys petsattuna tammensävyyn");
				ovi.getDokumentin_kentat().get("huuli_vaaka")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get("huuli_pysty")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get("leikkuuvara")
						.setDoubleValue(30);
				ovi.getDokumentin_kentat().get("saranatyyppi").setStringValue(
						"110-KSS");
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(
						RAKENNE.KERROSTASO_OVI_40);
				ovi.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain")
						.setDoubleValue(13);
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 20);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(40);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(60);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(60);
				// ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu").setDoubleValue(52);

				ovi.getDokumentin_kentat().get("eriste").setStringValue(
						"40mm pellava");
				ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
						.setDoubleValue(6);
				ovi.getDokumentin_kentat().get("kyntesyvyys")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get(
						"rakennekohtainen_levikevahennys").setDoubleValue(7);
				ovi.getDokumentin_kentat().get(
						"rakennekohtainen_levikevahennys_pariovi")
						.setDoubleValue(6);
				if (Liite_levyluettelo_EXCEL.on_viilupintainen_ovi(ovi)) {
					ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
							.setDoubleValue(6);
					// ovi.getDokumentin_kentat().get("pintalevyn_vahvuus").setDoubleValue(3);
					ovi.getDokumentin_kentat().get("runkopuun_paksuus")
							.setDoubleValue(40);
				}

				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 250)
						/ (double) 2;
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi);

			}
			
			if ("KER77 -rakenne".equals(rakenne)) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumentin_kentat().get("pintalevyn_leveyslisays")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get("pintalevyn_korkeuslisays")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get("kynnyksen_pituus")
						.setDoubleValue(ovileveys - 60);
				ovi.getDokumentin_kentat().get("kynnystyyppi").setStringValue(
						"Koivukynnys petsattuna tammensävyyn");
				ovi.getDokumentin_kentat().get("huuli_vaaka")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get("huuli_pysty")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get("leikkuuvara")
						.setDoubleValue(30);
				ovi.getDokumentin_kentat().get("saranatyyppi").setStringValue(
						"110-KSS");
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(
						RAKENNE.KERROSTASO_OVI_77);
				ovi.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain")
						.setDoubleValue(13);
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 20);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(69.4);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(60);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(60);
				// ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu").setDoubleValue(52);

				ovi.getDokumentin_kentat().get("eriste").setStringValue(
						"20/28/20 pellava");
				ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
						.setDoubleValue(6);
				ovi.getDokumentin_kentat().get("kyntesyvyys")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get(
						"rakennekohtainen_levikevahennys").setDoubleValue(7);
				ovi.getDokumentin_kentat().get(
						"rakennekohtainen_levikevahennys_pariovi")
						.setDoubleValue(6);
				if (Liite_levyluettelo_EXCEL.on_viilupintainen_ovi(ovi)) {
					ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
							.setDoubleValue(6);
					// ovi.getDokumentin_kentat().get("pintalevyn_vahvuus").setDoubleValue(3);
					ovi.getDokumentin_kentat().get("runkopuun_paksuus")
							.setDoubleValue(69.4);
				}

				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 250)
						/ (double) 2;
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi);

			}
			if ("CLT-kerrospuuovi".equals(rakenne)) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumentin_kentat().get("pintalevyn_leveyslisays")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get("pintalevyn_korkeuslisays")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get("kynnyksen_pituus")
						.setDoubleValue(ovileveys - 60);
				ovi.getDokumentin_kentat().get("kynnystyyppi").setStringValue(
						"Koivukynnys petsattuna tammensävyyn");
				// ovi.getDokumentin_kentat().get("huuli_vaaka").setDoubleValue(10);
				// ovi.getDokumentin_kentat().get("huuli_pysty").setDoubleValue(10);
				ovi.getDokumentin_kentat().get("leikkuuvara")
						.setDoubleValue(30);
				ovi.getDokumentin_kentat().get("saranatyyppi").setStringValue(
						"110-KSS");
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(
						RAKENNE.CLT_KERROSPUUOVI);
				ovi.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain")
						.setDoubleValue(13);
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 40);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(50);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(60);

				// karmin sisäleveys
				ovi.getDokumentin_kentat().get("karmin_sisaleveys")
						.setDoubleValue(40);

				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(60);
				ovi.getDokumentin_kentat().get("eriste").setStringValue(
						"CLT 50mm");
				ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
						.setDoubleValue(6);
				ovi.getDokumentin_kentat().get("kyntesyvyys")
						.setDoubleValue(10);
				ovi.getDokumentin_kentat().get(
						"rakennekohtainen_levikevahennys").setDoubleValue(7);
				ovi.getDokumentin_kentat().get(
						"rakennekohtainen_levikevahennys_pariovi")
						.setDoubleValue(6);
				if (Liite_levyluettelo_EXCEL.on_viilupintainen_ovi(ovi)) {
					ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
							.setDoubleValue(4);
					ovi.getDokumentin_kentat().get("runkopuun_paksuus")
							.setDoubleValue(53.4);
				}
				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 250)
						/ (double) 2;
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi);
			}
			if (lasiaukkokorkeus > 0) {
				double korjaus = 137;
				double korjattu_korkeus = ovi.getDokumentin_kentat().get(
						"lasiaukkokorkeus").getDoubleValue()
						- korjaus;
				ovi.getDokumentin_kentat().get("lasiaukkokorkeus")
						.setDoubleValue(korjattu_korkeus);
			}
			ovi.getDokumentin_kentat().get("runkopuun_leveys_jakopuu")
					.setDoubleValue(
							ovi.getDokumentin_kentat().get(
									"runkopuun_leveys_vaakapuu")
									.getDoubleValue());

		}

		boolean on_parvekeovi = false;
		if ("Parvekeovi".equals(oviluokka)
				&& OVILUOKKA.EI_TUNNISTETTU.equals(ovi.getOviluokka())) {
			on_parvekeovi = true;
		}
		if (on_parvekeovi || etsi_kiintean_levikkeen_rakenne) {

			
			if (TAYSLASINEN.EI.equals(ovi.getTayslasinen())) {
				ovi.getDokumentin_kentat().get("jakopuiden_lkm")
						.setDoubleValue(1);
				double jakopuu1 = ovi.getDokumentin_kentat().get(
				"jakopuu").getDoubleValue();
				if (jakopuu1 > 0) {
					ovi.getDokumentin_kentat().get("jakopuiden_lkm")
							.setDoubleValue(2);
					if (ovi.getDokumentin_kentat().get("jakopuu2")
							.getDoubleValue() > 0) {
						ovi.getDokumentin_kentat().get("jakopuiden_lkm")
								.setDoubleValue(3);
					}
//					if ("ei jakopuuta".equals(jakopuu_string.toLowerCase()
//							.trim())) {
//						ovi.getDokumentin_kentat().get("jakopuiden_lkm")
//					.setDoubleValue(0);
//					}
				}
			} else {
				ovi.getDokumentin_kentat().get("jakopuiden_lkm")
						.setDoubleValue(0);
				double jakopuu1 = ovi.getDokumentin_kentat().get(
				"jakopuu").getDoubleValue();
				if (jakopuu1 > 0) {
					ovi.getDokumentin_kentat().get("jakopuiden_lkm")
							.setDoubleValue(1);
				}
			}
			// ovi.getDokumentin_kentat().get("jakopuiden_lkm").setDoubleValue(0);
			// String jakopuu1 = ovi.getDokumentin_kentat().get("jakopuu")
			// .getStringValue();
			// String jakopuu2 = ovi.getDokumentin_kentat().get("jakopuU2")
			// .getStringValue();
			// if (TAYSLASINEN.EI.equals(ovi.getTayslasinen())) {
			// ovi.getDokumentin_kentat().get("jakopuiden_lkm")
			// .setDoubleValue(1);
			// if (!"".equals(jakopuu1)) {
			// ovi.getDokumentin_kentat().get("jakopuiden_lkm")
			// .setDoubleValue(2);
			// if (!"".equals(jakopuu2)) {
			// ovi.getDokumentin_kentat().get("jakopuiden_lkm")
			// .setDoubleValue(3);
			// }
			// }
			// }
			// if (TAYSLASINEN.KYLLA.equals(ovi.getTayslasinen())) {
			// if (!"".equals(jakopuu1)) {
			// ovi.getDokumentin_kentat().get("jakopuiden_lkm")
			// .setDoubleValue(1);
			// }
			// }

			ovi.getDokumentin_kentat().get("karmin_pituus_vaaka")
					.setDoubleValue(ovileveys);
			ovi.getDokumentin_kentat().get("levikkeellisen_oven_limitys")
					.setDoubleValue(12);

			ovi.getDokumenttiin_kuulumattomat_kentat().get("enum_oviluokka")
					.setEnumerointi(OVILUOKKA.PARVEKEOVI);
			ovi.getDokumentin_kentat().get("karmin_tyyppi").setStringValue(
					ovi.getOviluokka().toString()
							+ " karmi "
							+ ovi.getDokumentin_kentat().get("ovityyppi")
									.getStringValue());
			ovi.getDokumentin_kentat().get("kynnystyyppi").setStringValue(
					"Kynnys " + ovi.getOviluokka() + " kovapuu "
							+ Formatointi.format4(Math.ceil(karmin_paksuus)));
			ovi.getDokumentin_kentat().get("karmin_leveys").setDoubleValue(28);

			if (rakenne.toLowerCase().contains("kytketty")) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(RAKENNE.KYTKETTY);
				ovi.getDokumentin_kentat().get("karmin_pituus_vaaka")
						.setDoubleValue(ovileveys);

				// TULOSSA
				ovi.getDokumentin_kentat().get("karmin_tyyppi").setStringValue(
						ovi.getOviluokka().toString()
								+ " karmi "
								+ ovi.getDokumentin_kentat().get("ovityyppi")
										.getStringValue());

				ovi.getDokumentin_kentat().get("kynnystyyppi").setStringValue(
						"Kynnys "
								+ ovi.getOviluokka()
								+ " kovapuu "
								+ Formatointi
										.format4(Math.ceil(karmin_paksuus)));
				ovi.getDokumentin_kentat().get("karmin_leveys").setDoubleValue(
						30);

				ovi.getDokumentin_kentat().get("karmin_pituus_pysty")
						.setDoubleValue(ovikorkeus - 29);

				ovi.getDokumentin_kentat().get("kayntivali").setDoubleValue(4);
				ovi.getDokumentin_kentat().get("kynnyksen_pituus")
						.setDoubleValue(ovileveys);
				ovi.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain")
						.setDoubleValue(12);
				// ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu").setDoubleValue(ovikorkeus
				// - 53);
				
				 ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu").setDoubleValue(ovikorkeus
				 - 52);
				
//				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
//						.setDoubleValue(ovikorkeus - 52);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(78);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(69);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(69);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_jakopuu")
						.setDoubleValue(52);

				// pariovia ja levikkeellisiä ovia koskevat tiedot
				// ovi.getDokumentin_kentat().get("kyntesyvyys").setDoubleValue(12
				// + 14);
				// ovi.getDokumentin_kentat().get("levikkeellisen_oven_limitys").setDoubleValue(12);

				// alla oleva kytkettyä ovea koskeva koodi on sama kuin
				// ua-poalla
				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 66)
						/ (double) 2 - 2 * 69;
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi,
						0, 0);

				Dokumentin_kentta korjaus = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.DOUBLE);
				korjaus.setDoubleValue(19);
				ovi.getDokumenttiin_kuulumattomat_kentat().put("lasiaukkokorkeuskorjaus", korjaus);
				if (lasiaukkokorkeus > 0) {
					// double korjaus = 102 - 15;
					// double korjaus = 9;
					double korjattu_korkeus = ovi.getDokumentin_kentat().get(
							"lasiaukkokorkeus").getDoubleValue()
							- korjaus.getDoubleValue();
					ovi.getDokumentin_kentat().get("lasiaukkokorkeus")
							.setDoubleValue(korjattu_korkeus);
				}

			}

			if (rakenne.toLowerCase().contains("savunpoisto")) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumentin_kentat().get("karmin_pituus_pysty")
						.setDoubleValue(ovikorkeus - 56);
				ovi.getDokumentin_kentat().get("kynnyksen_pituus")
						.setDoubleValue(ovileveys);
				ovi.getDokumentin_kentat().get("kayntivali")
						.setDoubleValue(3.5);
				// ovi.getDokumentin_kentat().get("kayntivali").setDoubleValue(2);
				ovi.getDokumentin_kentat().get("karmin_sisaleveys")
						.setDoubleValue(28); // ulkoa, sisältä 53
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(
						RAKENNE.SAVUNPOISTOLUUKKU);
				ovi.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain")
						.setDoubleValue(12);
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 62);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(78);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(70);
				ovi.getDokumentin_kentat().get("kyntesyvyys").setDoubleValue(
						12 + 14);

				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(70);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_jakopuu")
						.setDoubleValue(62);

				laske_kaikki_johdannaismitat(ovi, 0, 0, 0);
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_tayslasinen").setEnumerointi(TAYSLASINEN.KYLLA);

			}

			if ("2L POA-rakenne".equals(rakenne)) {
				etsi_kiintean_levikkeen_rakenne = false;
				if (PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
					ovi.getDokumentin_kentat().get("lisalimitys")
							.setDoubleValue(15);
				}
				if (PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi
						.getPariovitieto())) {
					ovi.getDokumentin_kentat().get("lisalimitys")
							.setDoubleValue(15);
				}
				ovi.getDokumentin_kentat().get("eriste").setStringValue(
				"Finnfoam 20mm");
				ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
				.setDoubleValue(3);
				ovi.getDokumentin_kentat().get("karmin_pituus_pysty")
						.setDoubleValue(ovikorkeus - 50);
				ovi.getDokumentin_kentat().get("kynnyksen_pituus")
						.setDoubleValue(ovileveys);
				ovi.getDokumentin_kentat().get("kayntivali").setDoubleValue(3);//?
				ovi.getDokumentin_kentat().get("karmin_sisaleveys")
						.setDoubleValue(30);
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(RAKENNE.KAKSILEHTINEN_POA);
				ovi.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain")
						.setDoubleValue(32);
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 37);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(54);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(57);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(57);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_jakopuu")
						.setDoubleValue(35);
				ovi.getDokumentin_kentat().get("kyntesyvyys")
						.setDoubleValue(40);
				ovi.getDokumentin_kentat().get("kayntivalikorjaus")
						.setDoubleValue(1);
				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 24)
						/ (double) 2 - 2 * 84;
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi,
						0, 0);

				if (lasiaukkokorkeus > 0) {
					double korjaus = 101;
					double korjattu_korkeus = ovi.getDokumentin_kentat().get(
							"lasiaukkokorkeus").getDoubleValue()
							- korjaus;
					ovi.getDokumentin_kentat().get("lasiaukkokorkeus")
							.setDoubleValue(korjattu_korkeus);
				}
			}
			
			if ("POA-rakenne (UA)".equals(rakenne)) {
				etsi_kiintean_levikkeen_rakenne = false;
				ovi.getDokumentin_kentat().get("eriste").setStringValue(
				"Finnfoam 50mm");

				ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
						.setDoubleValue(3);
				ovi.getDokumentin_kentat().get("karmin_pituus_pysty")
						.setDoubleValue(ovikorkeus - 37);
				ovi.getDokumentin_kentat().get("kynnyksen_pituus")
						.setDoubleValue(ovileveys);
				ovi.getDokumentin_kentat().get("kayntivali")
						.setDoubleValue(3.5);
				ovi.getDokumentin_kentat().get("karmin_sisaleveys")
						.setDoubleValue(28); // ulkoa, sisältä 53
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(RAKENNE.POA_UA);
				ovi.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain")
						.setDoubleValue(12);
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 49);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(78);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(70);
				ovi.getDokumentin_kentat().get("kyntesyvyys").setDoubleValue(
						12 + 14);

				if (on_lc_ovi(ovi)) {
					ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
							.setDoubleValue(
									ovi.getDokumentin_kentat().get(
											"runkopuun_leveys_pystypuu")
											.getDoubleValue() + 25);

				}

				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(70);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_jakopuu")
						.setDoubleValue(62);

				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 66)
						/ (double) 2 - 2 * 70;

				if (on_lc_ovi(ovi)) {
					double lc_lisalimitys = 0;
					if (PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
						ovi.getDokumentin_kentat().get("lisalimitys")
								.setDoubleValue(25);
						ovi.getDokumentin_kentat().get(
								"rakennekohtainen_levikesaato").setDoubleValue(
								-4);
						ovi.getDokumentin_kentat().get(
								"rakennekohtainen_levikesaato2")
								.setDoubleValue(3);
						// lc_lisalimitys = 24.5;
					}
					if (PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi
							.getPariovitieto())) {
						ovi.getDokumentin_kentat().get("lisalimitys")
								.setDoubleValue(25);
						lc_lisalimitys = 24;
					}
					tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 66)
							/ (double) 2
							- 2
							* 70
							- 2
							* 25
							+ lc_lisalimitys
							/ 2
							+ 2;
				}
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi,
						0, 0);

				if (lasiaukkokorkeus > 0) {
					double korjaus = 87;
					double korjattu_korkeus = ovi.getDokumentin_kentat().get(
							"lasiaukkokorkeus").getDoubleValue()
							- korjaus;
					ovi.getDokumentin_kentat().get("lasiaukkokorkeus")
							.setDoubleValue(korjattu_korkeus);
				}

			}
			if ("POA-rakenne (SA)".equals(rakenne)) {
				etsi_kiintean_levikkeen_rakenne = false;
				if (PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
					ovi.getDokumentin_kentat().get("lisalimitys")
							.setDoubleValue(15);
				}
				if (PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi
						.getPariovitieto())) {
					ovi.getDokumentin_kentat().get("lisalimitys")
							.setDoubleValue(15);
				}
				ovi.getDokumentin_kentat().get("eriste").setStringValue(
				"Finnfoam 50mm");
				ovi.getDokumentin_kentat().get("pintalevyn_vahvuus")
				.setDoubleValue(3);
				ovi.getDokumentin_kentat().get("karmin_pituus_pysty")
						.setDoubleValue(ovikorkeus - 34);
				ovi.getDokumentin_kentat().get("kynnyksen_pituus")
						.setDoubleValue(ovileveys);
				ovi.getDokumentin_kentat().get("kayntivali").setDoubleValue(3);
				ovi.getDokumentin_kentat().get("karmin_sisaleveys")
						.setDoubleValue(28);
				ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"enum_ovirakenne").setEnumerointi(RAKENNE.POA_SA);
				ovi.getDokumentin_kentat().get("kynnyksen_paksuus_ulkoapain")
						.setDoubleValue(45);
				ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu")
						.setDoubleValue(ovikorkeus - 53);
				ovi.getDokumentin_kentat().get("runkopuun_paksuus")
						.setDoubleValue(85);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.setDoubleValue(84);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
						.setDoubleValue(84);
				ovi.getDokumentin_kentat().get("runkopuun_leveys_jakopuu")
						.setDoubleValue(48);
				ovi.getDokumentin_kentat().get("kyntesyvyys")
						.setDoubleValue(27);
				ovi.getDokumentin_kentat().get("kayntivalikorjaus")
						.setDoubleValue(1);
				double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi = (double) (ovileveys - 24)
						/ (double) 2 - 2 * 84;
				laske_kaikki_johdannaismitat(ovi,
						tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi,
						0, 0);

				if (lasiaukkokorkeus > 0) {
					double korjaus = 101;
					double korjattu_korkeus = ovi.getDokumentin_kentat().get(
							"lasiaukkokorkeus").getDoubleValue()
							- korjaus;
					ovi.getDokumentin_kentat().get("lasiaukkokorkeus")
							.setDoubleValue(korjattu_korkeus);
				}
			}
		}

		// vastarautatiedot
		String lukkorunko = ovi.getDokumenttiin_kuulumattomat_kentat().get(
				"lukkorunko").getStringValue();
		if (lukkorunko.toLowerCase().contains("muut")) {
			lukkorunko = ovi.getDokumenttiin_kuulumattomat_kentat().get(
					"lukkorunko2").getStringValue();
		}

		if (lukkorunko.toLowerCase().contains("rollock w1")) {
			ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
					"Rollock induktio-VR");
		}
		if (lukkorunko.toLowerCase().contains("rollock w2")) {
			ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
					"Rollock VR");
		}
		if (lukkorunko.toLowerCase().contains("assa 2500/50")) {
			ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
					"AssA 1489-11");
		}
		if (lukkorunko.toLowerCase().contains("dl 91925 (78mm)")) {
			ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
					"AssA 1489-11");
		}
		if (lukkorunko.toLowerCase().contains("abloy 2014")) {
			ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
					"Vastarauta VR/0068");
		}
		if (lukkorunko.toLowerCase().contains("abloy 4260")) {
			ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
					"Vastarauta VR/4691");
			if (RAKENNE.VALIOVI.equals(ovi.getRakenne())
					|| RAKENNE.VALIOVI_DB.equals(ovi.getRakenne())) {
				ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
						"Vastarauta VR/0068");
			}
		}
		//lisätty 3.10.2025
		if (lukkorunko.toLowerCase().contains("vingcard signature")) {
			ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
					"Vastarauta VG-5994");
			if (RAKENNE.VALIOVI.equals(ovi.getRakenne())
					|| RAKENNE.VALIOVI_DB.equals(ovi.getRakenne())) {
				ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
						"Vastarauta VG-5995");
			}
		}
		//lisätty 3.10.2025
		if (lukkorunko.toLowerCase().contains("vingcard essence")) {
			ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
					"Vastarauta VG-5994");
			if (RAKENNE.VALIOVI.equals(ovi.getRakenne())
					|| RAKENNE.VALIOVI_DB.equals(ovi.getRakenne())) {
				ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
						"Vastarauta VG-5995");
			}
		}
		if (lukkorunko.toLowerCase().contains("yale doorman esiasennettuna")) {
			ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
					"VR/0092");
		}
		if (lukkorunko.toLowerCase().contains("yale doorman esiasennettuna (harmaa)")) {
			ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
					"VR/0092");
		}
		if (lukkorunko.toLowerCase().contains("yale doorman esiasennettuna (musta)")) {
			ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
					"VR/0092");
		}
		if (lukkorunko.toLowerCase().contains("poa lc102")) {
			ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
					"Vastarauta VR/0090 kavennettu");
		}
		
		if (lukkorunko.toLowerCase().contains("smart a 78mm")) {
			ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
					"Magneettinen vastarauta");
		}
		if (lukkorunko.toLowerCase().contains("smart b 63mm")) {
			ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
					"Magneettinen vastarauta");
		}
		if (lukkorunko.toLowerCase().contains("smart 63mm b")) {
			ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
					"Magneettinen vastarauta");
		}
		if (lukkorunko.toLowerCase().contains("työstö (ei lukkorunkoa)")) {
			ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
					"VR/0092");
			if (RAKENNE.VALIOVI.equals(ovi.getRakenne())
					|| RAKENNE.VALIOVI_DB.equals(ovi.getRakenne())) {
				ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
						"VR/4691");
			}
		}
		if (lukkorunko.toLowerCase().contains("mh 4565")
				|| lukkorunko.toLowerCase().contains("mh 4765")) {
			ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
					"Vastarauta VR/0094");
		}
		List<String> s1 = Arrays.asList("4190", "LC190", "LC102", "LC120",
				"L121", "LC193", "LC194", "LC195", "LC204", "LC290", "LC291", "LE180_1", "LE180_2", "LE180_3", "LE180_4");
		List<String> s2 = Arrays.asList("LE180", "LE180_1", "LE180_2", "LE180_3", "LE180_4", "LE181");
		for (String poikkeus : s2) {
			if (lukkorunko.toLowerCase().contains(poikkeus.toLowerCase())) {
				if (RAKENNE.VALIOVI.equals(ovi.getRakenne())
						|| RAKENNE.VALIOVI_DB.equals(ovi.getRakenne())) {
					ovi.getDokumentin_kentat().get("vastarauta")
							.setStringValue("4691");
				}
			}
		}
		for (String poikkeus : s1) {
			if (lukkorunko.toLowerCase().contains(poikkeus.toLowerCase())) {
				// poikkeukset
				ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
						"Vastarauta VR/0092-B CR");
				boolean kerrostaso_tai_ker40_ovi = false;
				if(RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())){
					kerrostaso_tai_ker40_ovi = true;
				}
				if(RAKENNE.KERROSTASO_OVI_40.equals(ovi.getRakenne())){
					kerrostaso_tai_ker40_ovi = true;
				}
				if(RAKENNE.KERROSTASO_OVI_77.equals(ovi.getRakenne())){
					kerrostaso_tai_ker40_ovi = true;
				}
			/*	if (kerrostaso_tai_ker40_ovi
						&& PARIOVITIETO.EI_PARIOVI
								.equals(ovi.getPariovitieto())) {
					ovi.getDokumentin_kentat().get("vastarauta")
							.setStringValue("VR/4690");
				}*/
				
				if (kerrostaso_tai_ker40_ovi
						&& PARIOVITIETO.EI_PARIOVI
								.equals(ovi.getPariovitieto())) {
					ovi.getDokumentin_kentat().get("vastarauta")
							.setStringValue("Säädettävä vastarauta 0090-110");
				}
				if(RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())
						&& PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi
								.getPariovitieto())) {
					ovi.getDokumentin_kentat().get("vastarauta")
							.setStringValue("Säädettävä vastarauta 0090-110");
					//Vastarauta pitäisi päivittää Säädettävä vastarauta 0090-110 SAMPO HUOM
				}
				if(RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())
						&& PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
					ovi.getDokumentin_kentat().get("vastarauta")
							.setStringValue("Säädettävä vastarauta 0090-110");
				}
				if (RAKENNE.VALIOVI.equals(ovi.getRakenne())
						|| RAKENNE.VALIOVI_DB.equals(ovi.getRakenne())) {
					ovi.getDokumentin_kentat().get("vastarauta")
							.setStringValue("4691");
				}
				//28.1.2026 alkaa
				if(RAKENNE.KERROSTASO_OVI_40.equals(ovi.getRakenne())
						&& PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi
								.getPariovitieto())) {
					ovi.getDokumentin_kentat().get("vastarauta")
							.setStringValue("Säädettävä vastarauta 0090-110");
					//Vastarauta pitäisi päivittää Säädettävä vastarauta 0090-110 SAMPO HUOM
				}
				if(RAKENNE.KERROSTASO_OVI_40.equals(ovi.getRakenne())
						&& PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
					ovi.getDokumentin_kentat().get("vastarauta")
							.setStringValue("Säädettävä vastarauta 0090-110");
					//Vastarauta pitäisi päivittää Säädettävä vastarauta 0090-110 SAMPO HUOM
				}
				
				//28.1.2026 päättyy
			/*	if (RAKENNE.KERROSTASO_OVI_40.equals(ovi.getRakenne())){
					List<String> s3 = Arrays.asList("LC102", "LC190", "LC194");
					for (String poikkeus2 : s3) {
						if (lukkorunko.toLowerCase().contains(poikkeus2.toLowerCase())) {
							ovi.getDokumentin_kentat().get("vastarauta")
							.setStringValue("VR-4690");
						}
					}
				}*/
				
				if (RAKENNE.KERROSTASO_OVI_40.equals(ovi.getRakenne())){
					List<String> s3 = Arrays.asList("LC102", "LC190", "LC194");
					for (String poikkeus2 : s3) {
						if (lukkorunko.toLowerCase().contains(poikkeus2.toLowerCase())) {
							ovi.getDokumentin_kentat().get("vastarauta")
							.setStringValue("Säädettävä vastarauta 0090-110");
						}
					}
				}
				if (RAKENNE.KERROSTASO_OVI_77.equals(ovi.getRakenne())){
					List<String> s3 = Arrays.asList("LC102", "LC190", "LC194");
					for (String poikkeus2 : s3) {
						if (lukkorunko.toLowerCase().contains(poikkeus2.toLowerCase())) {
							ovi.getDokumentin_kentat().get("vastarauta")
							.setStringValue("VR-4690");
						}
					}
				}
			}
		}
		
		// lisätty 6.10.2026 (Markku): LE184 kerrostaso-ovelle ja KER-40:lle
		// säädettävä vastarauta
		String lukkorunko_tiivis = lukkorunko.toLowerCase().replace(" ", "");
		if (lukkorunko_tiivis.contains("le184")) {
			if (RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())
					|| RAKENNE.KERROSTASO_OVI_40.equals(ovi.getRakenne())) {
				ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
						"Säädettävä vastarauta 0090-110");
			}
		}
		
		// lisätty 25.11.2026 (Markku): alumiinipintaiset parvekeovet (POA)
		// LC102-, LC190- ja LC195-lukkorungoilla -> Vastarauta 0090 POA.
		// Ohittaa s1-silmukan antaman VR/0092-B CR:n ja "poa lc102" -säännön.
		if (RAKENNE.POA_UA.equals(ovi.getRakenne())
				|| RAKENNE.POA_SA.equals(ovi.getRakenne())
				|| RAKENNE.KAKSILEHTINEN_POA.equals(ovi.getRakenne())) {
			if (lukkorunko_tiivis.contains("lc102")
					|| lukkorunko_tiivis.contains("lc190")
					|| lukkorunko_tiivis.contains("lc195")) {
				ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
						"Vastarauta 0090 POA");
			}
		}

		for (Tietokantaolio lisavaruste : ovi.getSisalto().get(
				TIETOKANTALUOKKA.LISAVARUSTE)) {
			String valintaid = lisavaruste.getDokumentin_kentat().get(
					"valintaid").getStringValue();

			// sähkölukon työstön aiheuttama poikkeus kerrostaso-ovelle
			if (RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())
					&& !lukkorunko.toLowerCase().contains("rollock")) {
				if (
				// sähkölukon työstö
				Liite_levyluettelo_EXCEL.SAHKOLUKON_TYOSTO.equals(valintaid)) {
					ovi.getDokumentin_kentat().get("vastarauta")
							.setStringValue("Säädettävä vastarauta 0090-110");
				}
			}
			if (RAKENNE.KERROSTASO_OVI_40.equals(ovi.getRakenne())
					&& !lukkorunko.toLowerCase().contains("rollock")) {
				if (
				// sähkölukon työstö
				Liite_levyluettelo_EXCEL.SAHKOLUKON_TYOSTO.equals(valintaid)) {
					ovi.getDokumentin_kentat().get("vastarauta")
							.setStringValue("Säädettävä vastarauta 0090-110");
				}
			}

			// String valinta =
			// lisavaruste.getDokumentin_kentat().get("valinta").getStringValue();
			if (valintaid.equals("405CCCA95B4B151CC22587810035B816")) {
				ovi.getDokumentin_kentat().get("vastarauta").setStringValue(
						"LP782");
			}
		}

		// kynnysvalinta
		if (!"".equals(ovi.getDokumenttiin_kuulumattomat_kentat().get("kynnys")
				.getStringValue())) {
			ovi.getDokumentin_kentat().get("kynnystyyppi").setStringValue(
					"Kynnys "
							+ ovi.getDokumenttiin_kuulumattomat_kentat().get(
									"kynnys").getStringValue());
		}

		laske_pitkasulkijan_mitat(ovi);

		if (TAYSLASINEN.KYLLA.equals(ovi.getTayslasinen())) {
			double ovilehden_korkeus = ovi.getDokumentin_kentat().get(
					"ovilehden_korkeus").getDoubleValue();
			double runkopuun_leveys_vaakapuu = ovi.getDokumentin_kentat().get(
					"runkopuun_leveys_vaakapuu").getDoubleValue();
			if (OVILUOKKA.ULKO_OVI.equals(ovi.getOviluokka())
					|| OVILUOKKA.SISAOVI.equals(ovi.getOviluokka())) {
				runkopuun_leveys_vaakapuu = 120;
			}
			ovi.getDokumentin_kentat().get("lasiaukkokorkeus").setDoubleValue(
					ovilehden_korkeus - 2 * runkopuun_leveys_vaakapuu);

		}

		// saranatarkistus

		sarana_lkm = 3;

		if (OVILUOKKA.SISAOVI.equals(ovi.getOviluokka())) {
			if (RAKENNE.CLT_KERROSPUUOVI.equals(ovi.getRakenne())) {
				sarana_lkm = 2;
			}
			if (RAKENNE.VALIOVI.equals(ovi.getRakenne())) {
				sarana_lkm = 2;
			}
			if (RAKENNE.VALIOVI_DB.equals(ovi.getRakenne())) {
				sarana_lkm = 3;
			}
			if (RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())) {
				sarana_lkm = 4;
				if(valiovi_sahkolukon_tyosto){
					sarana_lkm = 3;
				}
			}
			if (RAKENNE.KERROSTASO_OVI_40.equals(ovi.getRakenne())) {
				sarana_lkm = 4;
				if(valiovi_sahkolukon_tyosto){
					sarana_lkm = 3;
				}
			}
			if (RAKENNE.KERROSTASO_OVI_77.equals(ovi.getRakenne())) {
				sarana_lkm = 4;
				if(valiovi_sahkolukon_tyosto){
					sarana_lkm = 3;
				}
			}
		}

		// harmonielle oma sääntö
		else if (RAKENNE.BASIC_STRUCTURE.equals(ovi.getRakenne())
				|| RAKENNE.HARMONIE63MM.equals(ovi.getRakenne())
				|| RAKENNE.HARMONIE78MM.equals(ovi.getRakenne())) {
			if (ovikorkeus > 2289) {
				sarana_lkm = 4;
			} else {
				sarana_lkm = 3;
			}
		} else {
			boolean liian_levea = false;
			if (PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())) {
				if (ovileveys > 1990.1) {
					liian_levea = true;
				}
			} else if (PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
				liian_levea = false;
			} else if (ovileveys > 990.1) {
				liian_levea = true;
			}
			if (ovi.getDokumentin_kentat().get("lasiaukkokorkeus")
					.getDoubleValue() > 1499
					|| ovikorkeus > 2090.1
					|| liian_levea
					|| RAKENNE.PALO_EI30.equals(ovi.getRakenne())
					|| RAKENNE.ETURAKENNE_PALO_OVI.equals(ovi.getRakenne())
					|| RAKENNE.KYTKETTY.equals(ovi.getRakenne())
					|| RAKENNE.DESIBELIRAKENNE.equals(ovi.getRakenne())
					// || RAKENNE.MATALAENERGIARAKENNE2.equals(ovi.getRakenne())
					|| TAYSLASINEN.KYLLA.equals(ovi.getTayslasinen())) {
				sarana_lkm = 4;
			}
		}

		// 2-lehtinen POA: 3 saranaa per lehti myös täyslasisena ja 2300 mm korkeana (Winplan)
		// TODO Markku: nouseeko 4:ään jossain korkeudessa?
		if (RAKENNE.KAKSILEHTINEN_POA.equals(ovi.getRakenne())) {
			sarana_lkm = 3;
		}

		boolean on_kiintea_levike = Oviluonti.on_kiintea_levike(ovi);
		if (on_kiintea_levike) {
			sarana_lkm = 0;
		}
		if (RAKENNE.SAVUNPOISTOLUUKKU.equals(ovi.getRakenne())) {
			String saranat = ovi.getDokumenttiin_kuulumattomat_kentat().get(
					"saranat").getStringValue();
			saranat = saranat.trim();
			if (saranat.length() > 0) {
				String saranalkm_string = saranat.substring(0, 1);
				try {
					sarana_lkm = Integer.parseInt(saranalkm_string);
				} catch (Exception e) {
					sarana_lkm = 0;
				}
			}
		}
		if(RAKENNE.LIUKUOVI.equals(ovi.getRakenne())){
			sarana_lkm = 0;
		}
		ovi.getDokumentin_kentat().get("sarana_lkm").setDoubleValue(sarana_lkm);

		// Sähköpielen ominaisuudet
		if (Oviluonti.on_sahkopieli(ovi)) {
			ovi.getDokumentin_kentat().get("karmin_tyyppi").setStringValue(
					"Karmi sähköpieli");
			ovi.getDokumentin_kentat().get("pintalevyn_leveyslisays")
					.setDoubleValue(0);
			ovi.getDokumentin_kentat().get("pintalevyn_korkeuslisays")
					.setDoubleValue(0);
			ovi.getDokumentin_kentat().get("pintalevyn_leveys").setDoubleValue(
					ovileveys - 10);
			double runkopuun_pituus_pystypuu = ovi.getDokumentin_kentat().get(
					"runkopuun_pituus_pystypuu").getDoubleValue() - 60;
			ovi.getDokumentin_kentat().get("runkopuun_pituus_pystypuu").setDoubleValue(runkopuun_pituus_pystypuu);
			ovi
					.getDokumentin_kentat()
					.get("pintalevyn_korkeuslisays")
					.setDoubleValue(ovikorkeus - runkopuun_pituus_pystypuu - 10);
			ovi.getDokumentin_kentat().get("eriste").setStringValue(
					"Pellavalevy 2x25mm");

//			double karmin_pituus_pysty = ovi.getDokumentin_kentat().get(
//					"karmin_pituus_pysty").getDoubleValue() - 26;
//			double karmin_pituus_pysty_korjaus = 2 * (ovikorkeus - karmin_pituus_pysty);
			ovi.getDokumentin_kentat().get("karmin_pituus_pysty")
					.setDoubleValue(runkopuun_pituus_pystypuu);

		}

//		if("34818/E1".equals(ovi.getDokumentin_kentat().get("tilausnumero").getStringValue())){
//			if(ovi.getDokumentin_kentat().get("nro").getDoubleValue() == 1){
//				System.out.println("omatieto: " + ovi.getDokumentin_kentat().get("omatieto").getStringValue());
//			}
//		}
	}

	public static OVILUOKKA oviluokka_rakenteen_perusteella(Ovi2 ovi) {
		// PANEELIOVIRAKENTEET
		if (RAKENNE.MOKKIOVIRAKENNE.equals(ovi.getRakenne())) {
			return OVILUOKKA.PANEELIOVI;
		}
		if (RAKENNE.MASSIIVIPUURAKENNE.equals(ovi.getRakenne())) {
			return OVILUOKKA.PANEELIOVI;
		}
		// ULKO-OVIRAKENTEET
		if (RAKENNE.ETURAKENNE.equals(ovi.getRakenne())) {
			return OVILUOKKA.ULKO_OVI;
		}
		if (RAKENNE.VAKIORAKENNE.equals(ovi.getRakenne())) {
			return OVILUOKKA.ULKO_OVI;
		}
		if (RAKENNE.MATALAENERGIARAKENNE.equals(ovi.getRakenne())) {
			return OVILUOKKA.ULKO_OVI;
		}
		if (RAKENNE.MATALAENERGIARAKENNE2.equals(ovi.getRakenne())) {
			return OVILUOKKA.ULKO_OVI;
		}
		if (RAKENNE.DESIBELIRAKENNE.equals(ovi.getRakenne())) {
			return OVILUOKKA.ULKO_OVI;
		}
		if (RAKENNE.PALO_EI30.equals(ovi.getRakenne())) {
			return OVILUOKKA.ULKO_OVI;
		}
		if (RAKENNE.PASSIIVIRAKENNE.equals(ovi.getRakenne())) {
			return OVILUOKKA.ULKO_OVI;
		}
		if (RAKENNE.ETURAKENNE_PALO_OVI.equals(ovi.getRakenne())) {
			return OVILUOKKA.ULKO_OVI;
		}
		if (RAKENNE.BASIC_STRUCTURE.equals(ovi.getRakenne())) {
			return OVILUOKKA.ULKO_OVI;
		}
		// SISÄOVIRAKENTEET
		if (RAKENNE.VALIOVI.equals(ovi.getRakenne())) {
			return OVILUOKKA.SISAOVI;
		}
		if (RAKENNE.VALIOVI_DB.equals(ovi.getRakenne())) {
			return OVILUOKKA.SISAOVI;
		}
		if (RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())) {
			return OVILUOKKA.SISAOVI;
		}
		if (RAKENNE.KERROSTASO_OVI_40.equals(ovi.getRakenne())) {
			return OVILUOKKA.SISAOVI;
		}
		if (RAKENNE.KERROSTASO_OVI_77.equals(ovi.getRakenne())) {
			return OVILUOKKA.SISAOVI;
		}
		// PARVEKEOVIRAKENTEET
		if (RAKENNE.POA_UA.equals(ovi.getRakenne())) {
			return OVILUOKKA.PARVEKEOVI;
		}
		if (RAKENNE.POA_SA.equals(ovi.getRakenne())) {
			return OVILUOKKA.PARVEKEOVI;
		}
		if (RAKENNE.KYTKETTY.equals(ovi.getRakenne())) {
			return OVILUOKKA.PARVEKEOVI;
		}
		return null;
	}

	public static boolean on_sahkopieli(Ovi2 ovi) {
		if (ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli")
				.getStringValue().toLowerCase().contains("sähkö")) {
			return true;
		}
		return false;
	}

	public static boolean on_kiintea_levike(Ovi2 ovi) {
		String oviluokka = ovi.getDokumentin_kentat().get("oviluokka")
				.getStringValue();
		boolean on_kiintea_levike = false;
		if ("Muut".equals(oviluokka)) {
			on_kiintea_levike = true;
			String ovimalli = ovi.getDokumenttiin_kuulumattomat_kentat().get(
					"ovimalli").getStringValue();
			if (ovimalli.trim().equals("VS-Ikkuna")
					|| ovimalli.contains("VS-Ikkuna tasolasi")
					|| ovimalli.contains("EK-Sivuikkuna")
					|| ovimalli.contains("EK-Yläikkuna")
					|| ovimalli.contains("EK")
					|| Oviluonti.on_sahkopieli(ovi)
			) {
				on_kiintea_levike = false;
			}
		}
		return on_kiintea_levike;
	}

	public static boolean on_lc_ovi(Ovi2 ovi) {
		if (RAKENNE.SAVUNPOISTOLUUKKU.equals(ovi.getRakenne())) {
			return false;
		}
		String lukkorunko = ovi.getDokumenttiin_kuulumattomat_kentat().get(
				"lukkorunko").getStringValue();
		if (OVILUOKKA.PANEELIOVI.equals(ovi.getOviluokka())
				|| OVILUOKKA.ULKO_OVI.equals(ovi.getOviluokka())
				|| OVILUOKKA.SISAOVI.equals(ovi.getOviluokka())
				|| OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())) {
			if (!lukkorunko.toLowerCase().contains("pitkäsulkija")) {
				return true;
			}
		}
		return false;
	}

	private static void laske_pitkasulkijan_mitat(Ovi2 ovi) {

		double ovikorkeus = ovi.getDokumentin_kentat().get("ovikorkeus")
				.getDoubleValue();

		// PITKÄSULKIJAN VALINTA
		int pitkasulkijan_pituus = 0;
		String pitkasulkija = ovi.getDokumenttiin_kuulumattomat_kentat().get(
				"lukkorunko").getStringValue();
		if (pitkasulkija.toLowerCase().contains("pitkäsulkija")) {
			pitkasulkijan_pituus = 1615;

			if (RAKENNE.POA_UA.equals(ovi.getRakenne())) {
				// if(ovikorkeus >= 1810){
				// pitkasulkijan_pituus = 1715;
				// }
				if (ovikorkeus >= 1810) {
					pitkasulkijan_pituus = 1815;
				}
				if (ovikorkeus >= 2010) {
					pitkasulkijan_pituus = 1915;
				}
				if (ovikorkeus >= 2110) {
					pitkasulkijan_pituus = 2015;
				}
				if (ovikorkeus >= 2290) {
					pitkasulkijan_pituus = 2215;
				}
			}
			if (RAKENNE.POA_SA.equals(ovi.getRakenne())) {
				// if(ovikorkeus >= 1820){
				// pitkasulkijan_pituus = 1715;
				// }
				if (ovikorkeus >= 1810) {
					pitkasulkijan_pituus = 1815;
				}
				if (ovikorkeus >= 2020) {
					pitkasulkijan_pituus = 1915;
				}
				if (ovikorkeus >= 2120) {
					pitkasulkijan_pituus = 2015;
				}
				if (ovikorkeus >= 2300) {
					pitkasulkijan_pituus = 2215;
				}
			}
			
			if (RAKENNE.KAKSILEHTINEN_POA.equals(ovi.getRakenne())) {
				// 2-lehtinen POA: omat rajat. Lähtöarvot Winplanista
				// (2090 -> 1915, 2300 -> 2215); säädä tarvittaessa.
				if (ovikorkeus >= 1810) {
					pitkasulkijan_pituus = 1815;
				}
				if (ovikorkeus >= 2010) {
					pitkasulkijan_pituus = 1915;
				}
				if (ovikorkeus >= 2110) {
					pitkasulkijan_pituus = 2015;
				}
				if (ovikorkeus >= 2290) {
					pitkasulkijan_pituus = 2215;
				}
			}
			
			if (!RAKENNE.POA_SA.equals(ovi.getRakenne())
					&& !RAKENNE.POA_UA.equals(ovi.getRakenne())
					&& !RAKENNE.KAKSILEHTINEN_POA.equals(ovi.getRakenne())) {
				if (ovikorkeus >= 1870) {
					pitkasulkijan_pituus = 1815;
				}
				if (ovikorkeus >= 1970) {
					pitkasulkijan_pituus = 1915;
				}
				if (ovikorkeus >= 2070) {
					pitkasulkijan_pituus = 2015;
				}
				if (ovikorkeus >= 2270) {
					pitkasulkijan_pituus = 2215;
				}
			}
			ovi.getDokumentin_kentat().get("pitkasulkija").setStringValue(
					pitkasulkija + ", " + pitkasulkijan_pituus + "mm");
			ovi.getDokumentin_kentat().get("pitkasulkijan_pituus")
					.setDoubleValue(pitkasulkijan_pituus);
		}
	}

//	private static Tietokantaolio hae_rakennekohtainen_asetus(Ovi2 ovi) {
//		String rakenne = ovi.getDokumentin_kentat().get("ovirakenne")
//				.getStringValue();
//		TietokantaKasittely
//				.hae_olio_nakymasta_hakusanalla(
//						rakenne,
//						TIETOKANTALUOKKA.RAKENNEKOHTAINEN_ASETUS,
//						TietokantaluokatTuotannon_ohjaus.VIEW_RAKENNEKOHTAISET_ASETUKSET,
//						TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
//		return null;
//	}

	private static double laske_levikevahennys(Ovi2 ovi) {
		double vahennys =

		// karmi ja käyntivälit
		ovi.getDokumentin_kentat().get("kayntivali").getDoubleValue()
				* 3
				+ ovi.getDokumentin_kentat().get("karmin_sisaleveys")
						.getDoubleValue()
				* 2
				+

				// käyntiovi
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.getDoubleValue()
				* 2
				+ ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu")
						.getDoubleValue()
				- ovi.getDokumentin_kentat().get("leikkuuvara")
						.getDoubleValue()
				+

				// levikeoven pystyrunkopuut
				ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.getDoubleValue()
				* 2
				- ovi.getDokumentin_kentat().get("leikkuuvara")
						.getDoubleValue() -
				// kyntesyvyys
				ovi.getDokumentin_kentat().get("kyntesyvyys").getDoubleValue() +
				// desimaalikorjaus
				ovi.getDokumentin_kentat().get("kayntivalikorjaus")
						.getDoubleValue() -
				// lisälimitysvähennys
				ovi.getDokumentin_kentat().get("lisalimitys").getDoubleValue() +
				// rakennekohtainen levikevahennys
				ovi.getDokumentin_kentat().get(
						"rakennekohtainen_levikevahennys").getDoubleValue() -
				// toinen levikesäätö
				ovi.getDokumentin_kentat().get("rakennekohtainen_levikesaato2")
						.getDoubleValue();
		if (RAKENNE.POA_SA.equals(ovi.getRakenne())) {
			vahennys -= ovi.getDokumentin_kentat().get("kyntesyvyys")
					.getDoubleValue();
		}
		if (RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())) {
			vahennys -= 1;
		}

		if (RAKENNE.KERROSTASO_OVI_40.equals(ovi.getRakenne())) {
			vahennys -= 1;
		}
		if (RAKENNE.KERROSTASO_OVI_77.equals(ovi.getRakenne())) {
			vahennys -= 1;
		}
		return vahennys;
	}

	private static double laske_vaakarunkopuun_mitta_yksittainen_ovi(Ovi2 ovi) {
		double ovileveys = ovi.getDokumentin_kentat().get("ovileveys")
				.getDoubleValue();
		String rakenne = ovi.getDokumenttiin_kuulumattomat_kentat().get(
				"ovirakenne").getStringValue();

		if (RAKENNE.MATALAENERGIARAKENNE.equals(ovi.getRakenne())
				|| RAKENNE.PASSIIVIRAKENNE.equals(ovi.getRakenne())
				|| RAKENNE.PALO_EI30.equals(ovi.getRakenne())
				|| RAKENNE.DESIBELIRAKENNE.equals(ovi.getRakenne())) {
			ovileveys += 1;
		}
		if (RAKENNE.CLT_KERROSPUUOVI.equals(ovi.getRakenne())) {
			ovileveys -= 3;
		}
		if (RAKENNE.LIUKUOVI.equals(ovi.getRakenne())) {
			return ovileveys - ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
			.getDoubleValue() * 2 + 10;
		}
		boolean harmonie78_poikkeava_levike = Liite_kokoonpanoluettelo_PDF
				.harmonie78_poikkeava_levike(ovi);
		if (harmonie78_poikkeava_levike) {
//			ovileveys += 10;
			ovileveys += 8;
		}
		return ovileveys
				- ovi.getDokumentin_kentat().get("kayntivali").getDoubleValue()
				* 2
				- ovi.getDokumentin_kentat().get("karmin_sisaleveys")
						.getDoubleValue()
				* 2
				- ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.getDoubleValue()
				* 2
				+ ovi.getDokumentin_kentat().get("leikkuuvara")
						.getDoubleValue();
	}

	private static double hae_levikkeellisen_oven_ovileveys(Ovi2 o) {
		String s = o.getDokumentin_kentat().get("levike").getStringValue()
				.trim();
		double l = 0;
		if ("7".equals(s)) {
			l = kayntiovileveys_rakenteen_mukaan(690, o);
		}
		if ("8".equals(s)) {
			l = kayntiovileveys_rakenteen_mukaan(790, o);
		}
		if ("9".equals(s)) {
			l = kayntiovileveys_rakenteen_mukaan(890, o);
		}
		if ("10".equals(s)) {
			l = kayntiovileveys_rakenteen_mukaan(990, o);
		}
		if ("11".equals(s)) {
			l = kayntiovileveys_rakenteen_mukaan(1090, o);
		}
		if ("12".equals(s)) {
			l = kayntiovileveys_rakenteen_mukaan(1190, o);
		}
		return l;
	}

	private static double kayntiovileveys_rakenteen_mukaan(double leveys,
			Ovi2 ovi) {
		return leveys
				- ovi.getDokumentin_kentat().get("kayntivali").getDoubleValue()
				* 2
				- ovi.getDokumentin_kentat().get("karmin_sisaleveys")
						.getDoubleValue()
				* 2
				+ ovi.getDokumentin_kentat().get("leikkuuvara")
						.getDoubleValue()
				+ ovi.getDokumentin_kentat()
						.get("rakennekohtainen_levikesaato").getDoubleValue();
	}

	private static void laske_kaikki_johdannaismitat(Ovi2 ovi,
			double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi) {
		laske_kaikki_johdannaismitat(ovi,
				tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi, 10, 10);

	}

	private static void laske_kaikki_johdannaismitat(Ovi2 ovi,
			double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi,
			int ajovahennys_vaaka, int ajovahennys_pysty) {
		ajovahennys_vaaka = ajovahennys_vaaka
				+ 2
				* (int) ovi.getDokumentin_kentat().get("huuli_vaaka")
						.getDoubleValue();
		ajovahennys_pysty = ajovahennys_pysty
				+ 2
				* (int) ovi.getDokumentin_kentat().get("huuli_pysty")
						.getDoubleValue();
		ovi
				.getDokumentin_kentat()
				.get("runkopuun_pituus_vaakapuu")
				.setDoubleValue(laske_vaakarunkopuun_mitta_yksittainen_ovi(ovi));
		if (PARIOVITIETO.EI_PARIOVI.equals(ovi.getPariovitieto())) {
			if (RAKENNE.VALIOVI.equals(ovi.getRakenne())
					|| RAKENNE.VALIOVI_DB.equals(ovi.getRakenne())) {
				double rakennekohtainen_levikevahennys = ovi
						.getDokumentin_kentat().get(
								"rakennekohtainen_levikevahennys")
						.getDoubleValue();
				ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu")
						.setDoubleValue(
								laske_vaakarunkopuun_mitta_yksittainen_ovi(ovi)
										+ rakennekohtainen_levikevahennys);
			}
		}
		ovi.getDokumentin_kentat().get("runkopuun_pituus_jakopuu")
				.setDoubleValue(
						ovi.getDokumentin_kentat().get(
								"runkopuun_pituus_vaakapuu").getDoubleValue());
		// log("a1: " +
		// ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu").getDoubleValue());
		laske_johdannaismitat_kayntiovi(ovi, ajovahennys_vaaka,
				ajovahennys_pysty);
		if (ovi.getPariovitieto().equals(PARIOVITIETO.TASAJAKOINEN_PARIOVI)) {
			// KÄYNTIOVI
			ovi
					.getDokumentin_kentat()
					.get("runkopuun_pituus_vaakapuu")
					.setDoubleValue(
							tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi);
			// UUSI SÄÄNTÖ 23.01.2020
			if (OVILUOKKA.ULKO_OVI.equals(ovi.getOviluokka())) {
				if (!RAKENNE.HARMONIE78MM.equals(ovi.getRakenne())) {
					ovi
							.getDokumentin_kentat()
							.get("runkopuun_pituus_vaakapuu")
							.setDoubleValue(
									tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi - 1);
				}
			}

			// UUSI SÄÄNTÖ PÄÄTTYY
			laske_johdannaismitat_kayntiovi(ovi, ajovahennys_vaaka,
					ajovahennys_pysty);

			if (RAKENNE.HARMONIE78MM.equals(ovi.getRakenne())) {
				laske_tasajakoisen_parioven_levikeoven_vaakarunkopuun_pituus(
						ovi,
						ovi.getDokumentin_kentat().get(
								"runkopuun_pituus_vaakapuu").getDoubleValue() - 1);
			} else {
				laske_tasajakoisen_parioven_levikeoven_vaakarunkopuun_pituus(
						ovi, ovi.getDokumentin_kentat().get(
								"runkopuun_pituus_vaakapuu").getDoubleValue());
			}

			laske_johdannaismitat_levikeovi_tasajakoinen_pariovi(ovi,
					ajovahennys_vaaka);
		}
		if (ovi.getPariovitieto().equals(PARIOVITIETO.LEVIKE)) {
			laske_johdannaismitat_kayntiovi_levikkeellinen_pariovi(ovi,
					ajovahennys_vaaka, ajovahennys_pysty);
			double levikevahennys = laske_levikevahennys(ovi);
			double rakennekohtainen_levikevahennys = ovi.getDokumentin_kentat()
					.get("rakennekohtainen_levikevahennys").getDoubleValue();

			if (RAKENNE.VALIOVI.equals(ovi.getRakenne())
					|| RAKENNE.VALIOVI_DB.equals(ovi.getRakenne())) {
				levikevahennys -= 40;
			}
			// if(RAKENNE.CLT_KERROSPUUOVI.equals(ovi.getRakenne())){
			// levikevahennys += 3;
			// }
			if (OVILUOKKA.ULKO_OVI.equals(ovi.getOviluokka())) {
				// UUSI SÄÄNTÖ 23.01.2020
				if (RAKENNE.HARMONIE78MM.equals(ovi.getRakenne())) {
					levikevahennys += 1;
				}
				// UUSI SÄÄNTÖ 16.03.2020
				else if (RAKENNE.ETURAKENNE.equals(ovi.getRakenne())
						|| RAKENNE.VAKIORAKENNE.equals(ovi.getRakenne())|| RAKENNE.MATALAENERGIARAKENNE2.equals(ovi.getRakenne())) {
					levikevahennys += 0;
				} else {
					levikevahennys += 2;
				}
			}
			// UUSI SÄÄNTÖ PÄÄTTYY
			ovi.getDokumentin_kentat().get(
					"runkopuun_pituus_vaakapuu_levikeovi").setDoubleValue(
					ovi.getDokumentin_kentat().get("ovileveys")
							.getDoubleValue()
							- levikevahennys);
			laske_johdannaismitat_levikeovi_levikkeellinen_pariovi(ovi,
					ajovahennys_vaaka);
		}

	}

	private static void laske_johdannaismitat_levikeovi_levikkeellinen_pariovi(
			Ovi2 ovi, int ajovahennys_vaaka) {
		double pintalevyn_leveys_levikeovi = ovi.getDokumentin_kentat().get(
				"runkopuun_pituus_vaakapuu_levikeovi").getDoubleValue()
				+ 2
				* ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.getDoubleValue();
		ovi.getDokumentin_kentat().get("pintalevyn_leveys_levikeovi")
				.setDoubleValue(pintalevyn_leveys_levikeovi);
		ovi
				.getDokumentin_kentat()
				.get("ovilehden_leveys_levikeovi")
				.setDoubleValue(pintalevyn_leveys_levikeovi - ajovahennys_vaaka);
	}

	private static void laske_johdannaismitat_levikeovi_tasajakoinen_pariovi(
			Ovi2 ovi, int ajovahennys_vaaka) {
		double rakennekohtainen_levikevahennys = ovi.getDokumentin_kentat()
				.get("rakennekohtainen_levikevahennys_pariovi")
				.getDoubleValue();

		double ajamaton_leveys = ovi.getDokumentin_kentat().get(
				"runkopuun_pituus_vaakapuu_levikeovi").getDoubleValue()
				+ 2
				* ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.getDoubleValue() + rakennekohtainen_levikevahennys;
		ovi.getDokumentin_kentat().get("pintalevyn_leveys_levikeovi")
				.setDoubleValue(
						ajamaton_leveys - rakennekohtainen_levikevahennys);
		ovi.getDokumentin_kentat().get("ovilehden_leveys_levikeovi")
				.setDoubleValue(ajamaton_leveys - ajovahennys_vaaka);
	}

	private static void laske_johdannaismitat_kayntiovi(Ovi2 ovi,
			int ajovahennys_vaaka, int ajovahennys_pysty) {

		double ajamaton_korkeus = ovi.getDokumentin_kentat().get(
				"runkopuun_pituus_pystypuu").getDoubleValue();
		double ajamaton_leveys = ovi.getDokumentin_kentat().get(
				"runkopuun_pituus_vaakapuu").getDoubleValue()
				+ 2
				* ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
						.getDoubleValue();

		ovi.getDokumentin_kentat().get("pintalevyn_leveys").setDoubleValue(
				ajamaton_leveys);
		ovi.getDokumentin_kentat().get("ovilehden_leveys").setDoubleValue(
				ajamaton_leveys - ajovahennys_vaaka);
		ovi.getDokumentin_kentat().get("ovilehden_korkeus").setDoubleValue(
				ajamaton_korkeus - ajovahennys_pysty);

	}

	private static void laske_johdannaismitat_kayntiovi_levikkeellinen_pariovi(
			Ovi2 ovi, int ajovahennys_vaaka, int ajovahennys_pysty) {

		double ajamaton_korkeus = ovi.getDokumentin_kentat().get(
				"runkopuun_pituus_pystypuu").getDoubleValue();
		double ajamaton_leveys = hae_levikkeellisen_oven_ovileveys(ovi);
		double rakennekohtainen_levikevahennys = ovi.getDokumentin_kentat()
				.get("rakennekohtainen_levikevahennys").getDoubleValue();
		double pintalevyn_leveys = ajamaton_leveys;
		if (RAKENNE.VALIOVI.equals(ovi.getRakenne())
				|| RAKENNE.VALIOVI_DB.equals(ovi.getRakenne())) {
			ajamaton_leveys = ajamaton_leveys + rakennekohtainen_levikevahennys;
		}
		ovi.getDokumentin_kentat().get("pintalevyn_leveys").setDoubleValue(
				ajamaton_leveys);
		ovi.getDokumentin_kentat().get("ovilehden_leveys").setDoubleValue(
				ajamaton_leveys - ajovahennys_vaaka);
		ovi.getDokumentin_kentat().get("ovilehden_korkeus").setDoubleValue(
				ajamaton_korkeus - ajovahennys_pysty);
		ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu")
				.setDoubleValue(
						ajamaton_leveys
								- 2
								* ovi.getDokumentin_kentat().get(
										"runkopuun_leveys_pystypuu")
										.getDoubleValue());

	}

	private static void laske_tasajakoisen_parioven_levikeoven_vaakarunkopuun_pituus(
			Ovi2 ovi,
			double tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi) {
		double rakennekohtainen_levikevahennys = ovi.getDokumentin_kentat()
				.get("rakennekohtainen_levikevahennys").getDoubleValue();
		double tasajakoinen_pariovi_vaakarunkopuun_pituus_levikeovi = tasajakoinen_pariovi_vaakarunkopuun_pituus_kayntiovi
				+ ovi.getDokumentin_kentat().get("kyntesyvyys")
						.getDoubleValue() - rakennekohtainen_levikevahennys;
		ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu_levikeovi")
				.setDoubleValue(
						tasajakoinen_pariovi_vaakarunkopuun_pituus_levikeovi);
		
	}


	public static void log(String msg) {
		// System.out.println(Oviluonti.class.getName() + ": " + msg);
	}
}
