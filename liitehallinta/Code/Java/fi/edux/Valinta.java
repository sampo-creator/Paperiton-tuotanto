package fi.edux;

import java.io.Serializable;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.TietokantaluokatVarastohallinta.Varastoartikkeli;
import fi.sentatel.notesorm.Tietokantaolio;

import testipackage.Ovi2;
import testipackage.Oviluonti;
import testipackage.ENUMS.KATISYYS;
import testipackage.ENUMS.PARIOVITIETO;
import testipackage.ENUMS.RAKENNE;
import testipackage.ENUMS.TAYSLASINEN;

public class Valinta implements Serializable {
	private static final long serialVersionUID = 1L;
	private static final String LUKKORUNGOT_TAGID = "F13612CFCE7D0623C225898100259D09";

	private String valintaid;
	private String nimi;
	private String lasirakenneid;
	private String lasirakenneid2;
	private String lasirakenneid3;
	private String lasirakenneid4;
	private String viesti_tyolapuille;
	private List<String> varastokoodi;
	private List<String> varastokoodi2;
	private String vk;
	private String vk2;

	public String getVk() {
		return vk;
	}

	public void setVk(String vk) {
		this.vk = vk;
	}

	public String getVk2() {
		return vk2;
	}

	public void setVk2(String vk2) {
		this.vk2 = vk2;
	}

	public List<String> getVarastokoodi() {
		if (varastokoodi == null) {
			varastokoodi = new Vector<String>();
		}
		return varastokoodi;
	}

	public void setVarastokoodi(List<String> varastokoodi) {
		this.varastokoodi = varastokoodi;
	}

	public List<String> getVarastokoodi2() {
		if (varastokoodi2 == null) {
			varastokoodi2 = new Vector<String>();
		}
		return varastokoodi2;
	}

	public void setVarastokoodi2(List<String> varastokoodi2) {
		this.varastokoodi2 = varastokoodi2;
	}

	private List<String> varastokoodit_listana(String kentan_arvo) {
		// System.out.println("kentan_arvo: " + kentan_arvo);
		if (kentan_arvo.contains(";")) {
			String[] koodit = kentan_arvo.split(";");
			return Arrays.asList(koodit);
		} else if (kentan_arvo.contains(",")) {
			String[] koodit = kentan_arvo.split(",");
			return Arrays.asList(koodit);
		} else {
			return Arrays.asList(kentan_arvo);
		}
	}

	public List<String> hae_varastokoodit2(
			HashMap<String, Tietokantaolio> varastoartikkelimap,
			Tietokantaolio ovi) {
		return new Vector<String>();
	}

	public List<String> hae_varastokoodit(
			HashMap<String, Tietokantaolio> varastoartikkelimap, Ovi2 ovi) {
		HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi, true);
		
		List<String> koodit = new Vector<String>();
		List<Tietokantaolio> varastoartikkelit = new Vector<Tietokantaolio>();
		List<String> varastokoodilista = this.getVarastokoodi();

		boolean on_pariovi = false;
		double saranalkm = ovi.getDokumentin_kentat().get("sarana_lkm")
				.getDoubleValue();
		double ovileveys = ovi.getDokumentin_kentat().get("ovileveys")
				.getDoubleValue();
		double ovikorkeus = ovi.getDokumentin_kentat().get("ovikorkeus")
				.getDoubleValue();
		double ovilehden_leveys = ovi.getDokumentin_kentat().get(
				"ovilehden_leveys").getDoubleValue();
		double ovilehden_korkeus = ovi.getDokumentin_kentat().get(
				"ovilehden_korkeus").getDoubleValue();
		double ovilehden_leveys_levikeovi = ovi.getDokumentin_kentat().get(
				"ovilehden_leveys_levikeovi").getDoubleValue();

		String parioven_tyyppi = ovi.getDokumentin_kentat().get("pariovi")
				.getStringValue();
		if (parioven_tyyppi.toLowerCase().contains("levikkeellinen pariovi")
				|| parioven_tyyppi.toLowerCase().contains(
						"tasajakoinen pariovi")) {
			on_pariovi = true;
		}

		// System.out.println("ovilehden_leveys: " + ovilehden_leveys);
		// System.out.println("ovilehden_leveys_levikeovi: " +
		// ovilehden_leveys_levikeovi);
		for (String varastokoodi : varastokoodilista) {
			Tietokantaolio varastoartikkeli = varastoartikkelimap
					.get(varastokoodi);
			if (varastoartikkeli != null) {
				String tuotenimi = varastoartikkeli.getDokumentin_kentat().get(
						"tuotenimi").getStringValue();
				String mitoita_levikeovelle_erikseen = varastoartikkeli
						.getDokumentin_kentat().get(
								"mitoita_levikeovelle_erikseen")
						.getStringValue();
				// tarkista_ovilehden_koko);
				// System.out.println("tuotenimi1: " + tuotenimi);
				if (this.rajatarkistus_ovilehti(varastoartikkeli,
						ovilehden_korkeus, ovilehden_leveys)) {
					// System.out.println("lis‰tty tuotenimi1: " + tuotenimi);
					varastoartikkelit.add(varastoartikkeli);
				}
				if ("Kyll‰".equals(mitoita_levikeovelle_erikseen)) {
					// System.out.println("tuotenimi2: " + tuotenimi);
					if (on_pariovi) {
						if (this.rajatarkistus_ovilehti(varastoartikkeli,
								ovilehden_korkeus, ovilehden_leveys_levikeovi)) {
							// System.out.println("in!");
							// System.out.println("lis‰tty tuotenimi2: " +
							// tuotenimi);
							varastoartikkelit.add(varastoartikkeli);
						}
					}
				}
			}
		}

		// System.out.println("varastokoodilista: " + varastokoodilista);

		// K‰yd‰‰n varastoartikkelit l‰pi ja hyv‰ksyt‰‰n ne jotka l‰p‰isev‰t
		// loputkin tarkistukset
		for (Tietokantaolio varastoartikkeli : varastoartikkelit) {
			String tuotekoodi = varastoartikkeli.getDokumentin_kentat().get(
			"tuotekoodi").getStringValue();

//			System.out.println("tuotekoodi: " + tuotekoodi);
			if("16002059".equals(tuotekoodi)){
//				System.out.println("in1");
			}
			boolean viilutarkistus = this.viilutarkistus(ovi,varastoartikkeli);
			if(!viilutarkistus){
				continue;
			}
			if("16002059".equals(tuotekoodi)){
//				System.out.println("in2");
			}
			boolean lisatietotarkistus = this.karmisaranatarkastus(varit, varastoartikkeli, ovi);
			if(!lisatietotarkistus){
				continue;
			}
			if("16002059".equals(tuotekoodi)){
//				System.out.println("in3");
			}
			String tuotenimi = varastoartikkeli.getDokumentin_kentat().get(
					"tuotenimi").getStringValue();
//			System.out.println("tuotenimi1: " + tuotenimi);
			

			String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
			int nro = (int) ovi.getDokumentin_kentat().get("nro").getDoubleValue();
			String ovitunniste = tilausnumero + "/" + nro;
			String katisyysehto = varastoartikkeli.getDokumentin_kentat().get(
					"katisyysehto").getStringValue();
			String lisatietoja = varastoartikkeli.getDokumentin_kentat().get("lisatietoja").getStringValue();
			
			boolean katisyystarkistus = this.katisyystarkistus(
					varastoartikkeli, ovi, on_pariovi);
//			if("39993/1".equals(ovitunniste) && tuotenimi.contains("2500/50")){
//				System.out.println("tuotenimi: " + tuotenimi + ": " + katisyysehto + ": " + katisyystarkistus);
//			}
			if (!katisyystarkistus) {
				continue;
			}
			if("16002059".equals(tuotekoodi)){
//				System.out.println("in4");
			}
//			boolean muu_ehto_tarkistus = this.muu_ehto_tarkistus(ovi,
//					varastoartikkeli);
//			if (!muu_ehto_tarkistus) {
//				continue;
//			}
			boolean lc_poa_tarkistus = this.lc_poa_tarkistus(varastoartikkeli,
					ovi);
			if (!lc_poa_tarkistus) {
				continue;
			}
			if("16002059".equals(tuotekoodi)){
//				System.out.println("in5");
			}
//			 System.out.println("ok1");
			String varastokoodi = varastoartikkeli.getDokumentin_kentat().get(
					"tuotekoodi").getStringValue();
			String ei_tayslasisia = varastoartikkeli.getDokumentin_kentat()
					.get("ei_tayslasisia").getStringValue();
			if ("Kyll‰".equals(ei_tayslasisia)
					&& TAYSLASINEN.KYLLA.equals(ovi.getTayslasinen())) {
				continue;
			}
			if("16002059".equals(tuotekoodi)){
//				System.out.println("in6");
			}
//			 System.out.println("ok2");
			// System.out.println("in 1");
			boolean karmisyvyys_ok = this.karmisyvyystarkistus(
					varastoartikkeli, ovi);
			if (!karmisyvyys_ok) {
				continue;
			}
			if("16002059".equals(tuotekoodi)){
//				System.out.println("in7");
			}

//			 System.out.println("in 2");
			double kappalemaarakerroin = this.hae_kappalemaarakerroin(
					varastoartikkeli, ovi);
			// System.out.println("kappalemaarakerroin: " +
			// kappalemaarakerroin);
			boolean oviaukon_koko_ok = this.rajatarkistus_oviaukko(ovi,
					varastoartikkeli, ovikorkeus, ovileveys);
//			 System.out.println("in 3");
			if (!oviaukon_koko_ok) {
				continue;
			}
			if("16002059".equals(tuotekoodi)){
//				System.out.println("in8");
			}
//			 System.out.println("in 4");
			boolean levyvahvuustarkistus_ok = this.levyvahvuustarkistus(ovi,
					varastoartikkeli);
			if (!levyvahvuustarkistus_ok) {
				continue;
			}
			if("16002059".equals(tuotekoodi)){
//				System.out.println("in9");
			}
			boolean on_sarana = this
					.tarkista_onko_varastoartikkeli_sarana(varastoartikkeli);
			int lkm = (int) kappalemaarakerroin;
			if (on_sarana) {
				lkm = (int) saranalkm;
			}
//			 System.out.println("in 3");
			// System.out.println("tuotenimi: " +
			// varastoartikkeli.getDokumentin_kentat().get("tuotenimi").getStringValue());

			// System.out.println("in 5" + lkm);
			for (int i = 0; i < lkm; ++i) {
				koodit.add(varastokoodi);
			}
		}
		// System.out.println("koodit: " + koodit);
//		System.out.println("koodit: " + koodit);
		return koodit;
	}

	private boolean viilutarkistus(Ovi2 ovi, Tietokantaolio varastoartikkeli) {
		List<String> tagit = varastoartikkeli.getDokumentin_kentat().get(
				"tagit").getListValue();
		if (tagit.contains("376B89D81AA02104C225899400227E7A")) {
			String lisatiedot = varastoartikkeli.getDokumentin_kentat().get("lisatietoja").getStringValue();
			if(lisatiedot.contains("viilupintainen_levy") && Liite_levyluettelo_EXCEL.on_viilupintainen_ovi(ovi)){
				return true;
			}
			if(!lisatiedot.contains("viilupintainen_levy") && !Liite_levyluettelo_EXCEL.on_viilupintainen_ovi(ovi)){
				return true;
			}
			return false;
		}
		return true;
	}
	
	private boolean laminaattitarkistus(Ovi2 ovi, Tietokantaolio varastoartikkeli) {
	    List<String> tagit = varastoartikkeli.getDokumentin_kentat().get("tagit").getListValue();
	    if (tagit.contains("376B89D81AA02104C225899400227E7A")) {
	        String lisatiedot = varastoartikkeli.getDokumentin_kentat()
	            .get("lisatietoja").getStringValue();
	        boolean on_laminaatti = Liite_levyluettelo_EXCEL.on_laminaattipintainen_ovi(ovi);
	        if (lisatiedot.contains("laminaattipintainen_levy") && on_laminaatti) {
	            return true;
	        }
	        if (!lisatiedot.contains("laminaattipintainen_levy")
	            && !lisatiedot.contains("viilupintainen_levy")
	            && !on_laminaatti) {
	            return true;
	        }
	        return false;
	    }
	    return true;
	}

	private boolean karmisaranatarkastus(HashMap<String, String> varit, Tietokantaolio varastoartikkeli, Ovi2 ovi) {
		String lisatietoja = varastoartikkeli.getDokumentin_kentat().get("lisatietoja").getStringValue();
		List<RAKENNE> norjan_rakenteet = new Vector<RAKENNE>();
		norjan_rakenteet.add(RAKENNE.BASIC_STRUCTURE);
		norjan_rakenteet.add(RAKENNE.HARMONIE63MM);
		norjan_rakenteet.add(RAKENNE.HARMONIE78MM);
		if("on_karmisarana".equals(lisatietoja)){
			if(norjan_rakenteet.contains(ovi.getRakenne())){
//				System.out.println("in!");
				String ulkovari = varit.get("ulkovari");
				if("valkoinen".equals(ulkovari.toLowerCase())){
					return false;
				}
			}
		}

		if ("planet-kynnys".equals(lisatietoja)) {
			String kynnys = ovi.getDokumenttiin_kuulumattomat_kentat().get(
					"kynnys").getStringValue();
			if (!kynnys.toLowerCase().contains("planet")) {
				return false;
			}
		}
		return true;
	}

	private boolean katisyystarkistus(Tietokantaolio varastoartikkeli,
			Ovi2 ovi, boolean on_pariovi) {
		String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
		int nro = (int) ovi.getDokumentin_kentat().get("nro").getDoubleValue();
		String ovitunniste = tilausnumero + "/" + nro;
		String katisyysehto = varastoartikkeli.getDokumentin_kentat().get(
				"katisyysehto").getStringValue();
		String tuotenimi = varastoartikkeli.getDokumentin_kentat().get(
		"tuotenimi").getStringValue();
		String lisatietoja = varastoartikkeli.getDokumentin_kentat().get("lisatietoja").getStringValue();
		if("39993/1".equals(ovitunniste) && tuotenimi.contains("2500/50")){
//			System.out.println("tuotenimi: " + tuotenimi + ": " + katisyysehto);
		}
		if (!"".equals(katisyysehto)) {
			boolean on_karmi = this.tarkista_onko_varastoartikkeli_karmi(varastoartikkeli);

			if (on_pariovi && on_karmi) {
				if(lisatietoja.toLowerCase().equals("on_saranapuolen_karmi")){
					return true;
				}
			}
			else{
				boolean on_sarana = this.tarkista_onko_varastoartikkeli_sarana(varastoartikkeli);
				if (KATISYYS.VASEN.equals(ovi.getOvikatisyys())
						&& "vasen".equals(katisyysehto)) {
					if("39993/1".equals(ovitunniste) && tuotenimi.contains("2500/50")){
//						System.out.println("in1");
					}
					return true;
				}
				if (KATISYYS.OIKEA.equals(ovi.getOvikatisyys())
						&& "oikea".equals(katisyysehto)) {
					if("39993/1".equals(ovitunniste) && tuotenimi.contains("2500/50")){
//						System.out.println("in2");
					}
					return true;
				}
				if (on_pariovi && on_sarana) {
					if("39993/1".equals(ovitunniste) && tuotenimi.contains("2500/50")){
//						System.out.println("in3");
					}
					return true;
				}
			}
			if("39993/1".equals(ovitunniste) && tuotenimi.contains("2500/50")){
//			System.out.println("in4");
			}
			return false;
		}
		return true;
	}

	private boolean karmisyvyystarkistus(Tietokantaolio varastoartikkeli,
			Ovi2 ovi) {

		String tuotenimi = varastoartikkeli.getDokumentin_kentat().get(
				"tuotenimi").getStringValue();
		double karmisyvyys = ovi.getDokumenttiin_kuulumattomat_kentat().get(
				"karmisyvyys").getDoubleValue();
		String karmisyvyys_alaraja = varastoartikkeli.getDokumentin_kentat()
				.get("karmisyvyys_alaraja").getStringValue();
		String karmisyvyys_ylaraja = varastoartikkeli.getDokumentin_kentat()
				.get("karmisyvyys_ylaraja").getStringValue();

		// Jos jompikumpi syvyysehto valittu, jommankumman pit‰‰ t‰ytty‰
		if (!"".equals(karmisyvyys_alaraja) || !"".equals(karmisyvyys_ylaraja)) {

//			 System.out.println("karmisyvyys: " + karmisyvyys);
//			 System.out.println("karmisyvyys_alaraja: " + karmisyvyys_alaraja);
//			 System.out.println("karmisyvyys_ylaraja: " + karmisyvyys_ylaraja);

			// Planet kynnyksen ollessa valittuna j‰tet‰‰n muut kynnykset
			// huomiotta
			List<String> tagit = varastoartikkeli.getDokumentin_kentat().get(
					"tagit").getListValue();
			if (tagit.contains("0723D430B6CFA79EC2258982002CF36E")) {
				// System.out.println("tuotenimi: " + tuotenimi);
				String kynnys = ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"kynnys").getStringValue();
				// System.out.println("kynnys: " + kynnys);
				if (kynnys.toLowerCase().contains("planet")) {
					// if(tuotenimi.toLowerCase().contains("planet")){
					// return true;
					// }
					return false;
				}
			}
			if (!"".equals(karmisyvyys_alaraja)) {
				// System.out.println("karmisyvyysehto: " +
				// karmisyvyysehto);
				try {
					double karmisyvyysehto_double = Double
							.parseDouble(karmisyvyys_alaraja);
					if (karmisyvyys < karmisyvyysehto_double) {
//						 System.out.println("fail1");
						return false;
					}
				} catch (Exception e) {
					// e.printStackTrace();
				}
			}
			if (!"".equals(karmisyvyys_ylaraja)) {
				// System.out.println("karmisyvyysehto: " +
				// karmisyvyysehto);
				try {
					double karmisyvyysehto_double = Double
							.parseDouble(karmisyvyys_ylaraja);
					if (karmisyvyys > karmisyvyysehto_double) {
//						 System.out.println("fail2");
						return false;
					}
				} catch (Exception e) {
					// e.printStackTrace();
				}
			}
		}
		return true;
	}

	private boolean lc_poa_tarkistus(Tietokantaolio varastoartikkeli, Ovi2 ovi) {
		if (RAKENNE.POA_UA.equals(ovi.getRakenne())) {
			boolean on_lc_ovi = Oviluonti.on_lc_ovi(ovi);
			String lc_tieto = varastoartikkeli.getDokumentin_kentat().get(
					"lc_tieto").getStringValue();
			String tuotenimi = varastoartikkeli.getDokumentin_kentat().get(
					"tuotenimi").getStringValue();
			// System.out.println("tuotenimi: " + tuotenimi);
			// System.out.println("lc_tieto: " + lc_tieto + " - " + on_lc_ovi);
			if ("vain lc".equals(lc_tieto) && !on_lc_ovi) {
				return false;
			}
			if ("muut kuin lc".equals(lc_tieto) && on_lc_ovi) {
				return false;
			}
		}
		return true;
	}

	private boolean taytyyko_ovilehden_koko_tarkistaa(
			Tietokantaolio varastoartikkeli) {
		String ovilehden_korkeus_alaraja_string = varastoartikkeli
				.getDokumentin_kentat().get("ovilehden_korkeus_alaraja")
				.getStringValue();
		String ovilehden_korkeus_ylaraja_string = varastoartikkeli
				.getDokumentin_kentat().get("ovilehden_korkeus_ylaraja")
				.getStringValue();
		String ovilehden_leveys_alaraja_string = varastoartikkeli
				.getDokumentin_kentat().get("ovilehden_leveys_alaraja")
				.getStringValue();
		String ovilehden_leveys_ylaraja_string = varastoartikkeli
				.getDokumentin_kentat().get("ovilehden_leveys_ylaraja")
				.getStringValue();
		if (!"".equals(ovilehden_korkeus_alaraja_string)) {
			return true;
		}
		if (!"".equals(ovilehden_korkeus_ylaraja_string)) {
			return true;
		}
		if (!"".equals(ovilehden_leveys_alaraja_string)) {
			return true;
		}
		if (!"".equals(ovilehden_leveys_ylaraja_string)) {
			return true;
		}
		return false;
	}

	private boolean levyvahvuustarkistus(Ovi2 ovi,
			Tietokantaolio varastoartikkeli) {
		String levyvahvuusehto_string = varastoartikkeli.getDokumentin_kentat()
				.get("levyvahvuusehto").getStringValue();
		if (!"".equals(levyvahvuusehto_string)) {
			double levyn_vahvuus = ovi.getDokumentin_kentat().get(
					"pintalevyn_vahvuus").getDoubleValue();
			double levyvahvuusehto = Double.parseDouble(levyvahvuusehto_string);
			if (Math.abs(levyvahvuusehto - levyn_vahvuus) > 0.1) {
				return false;
			}
		}
		return true;
	}

//	private boolean muu_ehto_tarkistus(Tietokantaolio ovi,
//			Tietokantaolio varastoartikkeli) {
//		String muu_ehto = varastoartikkeli.getDokumentin_kentat().get(
//				"muu_ehto").getStringValue();
//		// kynnykset
//		if ("planet-kynnys".equals(muu_ehto)) {
//			String kynnys = ovi.getDokumenttiin_kuulumattomat_kentat().get(
//					"kynnys").getStringValue();
//			if (kynnys.toLowerCase().contains("planet")) {
//				return true;
//			}
//			return false;
//		}
//		return true;
//	}

	private double hae_kappalemaarakerroin(Tietokantaolio varastoartikkeli,
			Ovi2 ovi) {
		double kerroin = 1;
		String mitoita_levikeovelle_erikseen = varastoartikkeli
				.getDokumentin_kentat().get("mitoita_levikeovelle_erikseen")
				.getStringValue();
		String kappaletta_per_ovi_string = varastoartikkeli
				.getDokumentin_kentat().get("kappaletta_per_ovi")
				.getStringValue();
		// kappaletta_per_ovi_string = kappaletta_per_ovi_string.replace(".",
		// ",");
		String pariovikerroin_string = varastoartikkeli.getDokumentin_kentat()
				.get("pariovikerroin").getStringValue();
		String levikeovikerroin_string = varastoartikkeli
				.getDokumentin_kentat().get("levikeovikerroin")
				.getStringValue();
		String tuotenimi = varastoartikkeli.getDokumentin_kentat().get(
				"tuotenimi").getStringValue();
		// System.out.println("kappaletta_per_ovi_string: " +
		// kappaletta_per_ovi_string);
		// System.out.println("tuotenimi: " + tuotenimi);
		// System.out.println("pariovikerroin_string: " +
		// pariovikerroin_string);
		// System.out.println("levikeovikerroin_string: " +
		// levikeovikerroin_string);
		String lisatiedot = varastoartikkeli.getDokumentin_kentat().get("lisatietoja").getStringValue();
		if(lisatiedot.contains("viilupintainen_levy") && Liite_levyluettelo_EXCEL.on_viilupintainen_ovi(ovi)){
			HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi,true);
			String ulkovari = varit.get("ulkovari");
			String sisavari = varit.get("sisavari");
			if(ulkovari != null && sisavari != null){
				if(ulkovari.equals(sisavari)){
					kerroin = kerroin*2;
				}
			}
		}
		try {
			if (!"".equals(kappaletta_per_ovi_string)) {
				double kappaletta_per_ovi = Double
						.parseDouble(kappaletta_per_ovi_string);
				kerroin = kerroin * kappaletta_per_ovi;
			}
			if (!"".equals(pariovikerroin_string)
					&& (PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi
							.getPariovitieto()) || PARIOVITIETO.LEVIKE
							.equals(ovi.getPariovitieto()))
					&& !"Kyll‰".equals(mitoita_levikeovelle_erikseen)) {
				double pariovikerroin = Double
						.parseDouble(pariovikerroin_string);
				kerroin = kerroin * pariovikerroin;
			}
			// if(!"".equals(levikeovikerroin_string) &&
			// PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())){
			// double levikeovikerroin =
			// Double.parseDouble(levikeovikerroin_string);
			// kerroin = kerroin*levikeovikerroin;
			// }
		} catch (Exception e) {
			e.printStackTrace();
		}
		return kerroin;
	}

	private boolean rajatarkistus_oviaukko(Ovi2 ovi,
			Tietokantaolio varastoartikkeli, double korkeus, double leveys) {
		String tuotenimi = varastoartikkeli.getDokumentin_kentat().get(
				"tuotenimi").getStringValue();
		List<String> tagit = varastoartikkeli.getDokumentin_kentat().get(
				"tagit").getListValue();
		if (tagit.contains(LUKKORUNGOT_TAGID)) {
			if (RAKENNE.POA_SA.equals(ovi.getRakenne())) {
				korkeus -= 10;
			}
		}
		try {
			String ovikorkeus_alaraja_string = varastoartikkeli
					.getDokumentin_kentat().get("ovikorkeus_alaraja")
					.getStringValue();
			String ovikorkeus_ylaraja_string = varastoartikkeli
					.getDokumentin_kentat().get("ovikorkeus_ylaraja")
					.getStringValue();
			String ovileveys_alaraja_string = varastoartikkeli
					.getDokumentin_kentat().get("ovileveys_alaraja")
					.getStringValue();
			String ovileveys_ylaraja_string = varastoartikkeli
					.getDokumentin_kentat().get("ovileveys_ylaraja")
					.getStringValue();
			// System.out.println("tuotenimi: " + tuotenimi);
			// System.out.println("ovikorkeus_alaraja_string: " +
			// ovikorkeus_alaraja_string);
			// System.out.println("ovikorkeus_ylaraja_string: " +
			// ovikorkeus_ylaraja_string);
			// System.out.println("ovileveys_alaraja_string: " +
			// ovileveys_alaraja_string);
			// System.out.println("ovileveys_ylaraja_string: " +
			// ovileveys_ylaraja_string);
			// System.out.println("korkeus: " + korkeus);
			// System.out.println("leveys: " + leveys);
			return this.rajatarkistus(varastoartikkeli, korkeus, leveys,
					ovikorkeus_alaraja_string, ovikorkeus_ylaraja_string,
					ovileveys_alaraja_string, ovileveys_ylaraja_string);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}

	private boolean rajatarkistus_ovilehti(Tietokantaolio varastoartikkeli,
			double korkeus, double leveys) {
		try {
			String ovikorkeus_alaraja_string = varastoartikkeli
					.getDokumentin_kentat().get("ovilehden_korkeus_alaraja")
					.getStringValue();
			String ovikorkeus_ylaraja_string = varastoartikkeli
					.getDokumentin_kentat().get("ovilehden_korkeus_ylaraja")
					.getStringValue();
			String ovileveys_alaraja_string = varastoartikkeli
					.getDokumentin_kentat().get("ovilehden_leveys_alaraja")
					.getStringValue();
			String ovileveys_ylaraja_string = varastoartikkeli
					.getDokumentin_kentat().get("ovilehden_leveys_ylaraja")
					.getStringValue();
			return this.rajatarkistus(varastoartikkeli, korkeus, leveys,
					ovikorkeus_alaraja_string, ovikorkeus_ylaraja_string,
					ovileveys_alaraja_string, ovileveys_ylaraja_string);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}

	private boolean rajatarkistus(Tietokantaolio varastoartikkeli,
			double korkeus, double leveys, String korkeus_alaraja_string,
			String korkeus_ylaraja_string, String leveys_alaraja_string,
			String leveys_ylaraja_string) {
		try {
			if (!"".equals(korkeus_alaraja_string)) {
				double ovikorkeus_alaraja = Integer
						.parseInt(korkeus_alaraja_string);
				ovikorkeus_alaraja = ovikorkeus_alaraja - 0.1;
				// System.out.println(korkeus + " - " + ovikorkeus_alaraja);
				if (korkeus < ovikorkeus_alaraja) {
					return false;
				}
			}
			if (!"".equals(korkeus_ylaraja_string)) {
				double ovikorkeus_ylaraja = Integer
						.parseInt(korkeus_ylaraja_string);
				ovikorkeus_ylaraja = ovikorkeus_ylaraja + 0.1;
				// System.out.println(korkeus + " - " + ovikorkeus_ylaraja);
				if (korkeus > ovikorkeus_ylaraja) {
					return false;
				}
			}
			if (!"".equals(leveys_alaraja_string)) {
				double ovileveys_alaraja = Integer
						.parseInt(leveys_alaraja_string);
				ovileveys_alaraja = ovileveys_alaraja - 0.1;
				// System.out.println(leveys + " - " + ovileveys_alaraja);
				if (leveys < ovileveys_alaraja) {
					return false;
				}
			}
			if (!"".equals(leveys_ylaraja_string)) {
				double ovileveys_ylaraja = Integer
						.parseInt(leveys_ylaraja_string);
				ovileveys_ylaraja = ovileveys_ylaraja + 0.1;
				// System.out.println(leveys + " - " + ovileveys_ylaraja);
				if (leveys > ovileveys_ylaraja) {
					return false;
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
		return true;
	}

	private boolean tarkista_onko_varastoartikkeli_karmi(Tietokantaolio varastoartikkeli) {

		if (varastoartikkeli != null) {
			List<String> tagit = varastoartikkeli.getDokumentin_kentat().get(
					"tagit").getListValue();
			if(tagit.contains("33EF75D87AC278D7C22589810025977D")){
				return true;
			}
		}
		return false;
	}
	
	public static boolean tarkista_onko_varastoartikkeli_sarana(
			Tietokantaolio varastoartikkeli) {
		if (varastoartikkeli != null) {
			List<String> tagit = varastoartikkeli.getDokumentin_kentat().get(
					"tagit").getListValue();
			if (tagit.contains("691800CE2539A307C2258982002CD849")) {
				return true;
			}
		}
		return false;
	}

	public String getViesti_tyolapuille() {
		return viesti_tyolapuille;
	}

	public void setViesti_tyolapuille(String viesti_tyolapuille) {
		this.viesti_tyolapuille = viesti_tyolapuille;
	}

	public String getValintaid() {
		return valintaid;
	}

	public void setValintaid(String valintaid) {
		this.valintaid = valintaid;
	}

	public String getNimi() {
		return nimi;
	}

	public void setNimi(String nimi) {
		this.nimi = nimi;
	}

	public String getLasirakenneid() {
		// return "B1C87CF729F32A83C22582E4003D3AEE";
		return lasirakenneid;
	}

	public void setLasirakenneid(String lasirakenneid) {
		this.lasirakenneid = lasirakenneid;
	}

	public String getLasirakenneid2() {
		return lasirakenneid2;
	}

	public void setLasirakenneid2(String lasirakenneid2) {
		this.lasirakenneid2 = lasirakenneid2;
	}

	public String getLasirakenneid3() {
		return lasirakenneid3;
	}

	public void setLasirakenneid3(String lasirakenneid3) {
		this.lasirakenneid3 = lasirakenneid3;
	}

	public String getLasirakenneid4() {
		return lasirakenneid4;
	}

	public void setLasirakenneid4(String lasirakenneid4) {
		this.lasirakenneid4 = lasirakenneid4;
	}

	// public boolean saranavalinta_pariovi(Ovi2 ovi){
	// if(nimi != null){
	// if(nimi.toLowerCase().contains("sarana")){
	// if(PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())){
	// return true;
	// }
	// if(PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())){
	// return true;
	// }
	// }
	// }
	// return false;
	// }
	public Valinta(String valintaid, String nimi, String lasirakenneid,
			String lasirakenneid2, String lasirakenneid3, String lasirakenneid4) {
		super();
		this.valintaid = valintaid;
		this.nimi = nimi;
		this.lasirakenneid = lasirakenneid;
		this.lasirakenneid2 = lasirakenneid2;
		this.lasirakenneid3 = lasirakenneid3;
		this.lasirakenneid4 = lasirakenneid4;
	}

}
