package fi.edux;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import testipackage.Ovi2;

import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.Tietokantaoliovalinta;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Tietokantaolio;

/**
 * AUTOMAATTINEN VIIKKOSARJOITUS
 *
 * Oma luokka, jotta muutokset voi aina viedä yhden tiedoston korvauksena —
 * Sarjoituksen_hallinta-luokkaan ei tarvitse koskea.
 *
 * XSP-kutsut muotoa:
 *   fi.edux.Automaattisarjoitus.esikatsele_viikkosarjoitus(
 *       Sarjoituksen_hallinta,
 *       viewScope.get("valittu_vuosi"), viewScope.get("valittu_viikko"),
 *       viewScope.get("autosarjoitus_viikot"));
 *
 * Toimintamalli: esikatselu (ei tallenna mitään) -> alustava ajo
 * (ALUSTAVA-sarjat, ei MySQL/tuotantoonsiirtoa, peruttavissa) ->
 * vahvistus (siirrot + ALUSTAVA-etuliite pois) tai purku.
 *
 * Esikatselu ja ajo käyttävät SAMAA suunnittelumetodia, joten
 * esikatselu näyttää aina täsmälleen sen mitä ajo tekisi.
 *
 * Sarjoituslogiikka:
 *  - Ovet kerätään valituilta toimitusviikoilta (1 tai 2 viikkoa kerralla)
 *  - Nippu = saman sarjatyypin ja saman tilausnumeron ovet, pysyy yhdessä
 *  - Järjestys: sarjatyyppi -> väri -> ovimalli
 *  - Iso väriryhmä (väriä vähintään puolet sarjan maksimikoosta) saa
 *    omat puhtaat sarjansa — siihen ei sekoiteta muita värejä
 *  - Kokorajan ylittävä tilaus jaetaan tasakokoisiin osiin ovirivien
 *    rajoilla (esim. 42 -> 22+20, ei koskaan 20+21+1)
 *
 * Sarjatyyppisäännöt ja maksimikoot: Sarjoitussaannot.java
 * (hallintasivu sarjoitussaannot.xsp).
 */
public class Automaattisarjoitus {

	public static final String ALUSTAVA_ETULIITE = "ALUSTAVA ";

	/////////////////////////////////////////
	// SUUNNITELMALUOKKA
	/////////////////////////////////////////

	//Alle tämän kokoiset sarjat yhdistetään loppusiivouksessa toiseen
	//saman tyypin ja luokan sarjaan, jos tilaa on
	public static final int PIENEN_SARJAN_RAJA = 5;

	private static class Sarjasuunnitelma {
		String sarjatyyppi;
		String luokka = "";
		int sarjanumero;
		List<Ovi2> ovet = new Vector<Ovi2>();
		double koko = 0;
		List<String> kuvaukset = new Vector<String>();
		List<String> varit = new Vector<String>();
		boolean ylisuuri = false;

		void lisaa_nippu(List<Ovi2> nippu, String kuvaus){
			for(Ovi2 ovi: nippu){
				ovet.add(ovi);
				koko += ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
				String vari = hae_vari(ovi);
				if(!varit.contains(vari)){
					varit.add(vari);
				}
			}
			kuvaukset.add(kuvaus);
		}
	}

	/////////////////////////////////////////
	// APUMETODIT
	/////////////////////////////////////////

	public static String paattele_sarjatyyppi(Ovi2 ovi){
		return Sarjoitussaannot.paattele_sarjatyyppi(ovi);
	}

	private static int sarjan_maksimikoko(String sarjatyyppi){
		return Sarjoitussaannot.hae_maksimikoko(sarjatyyppi);
	}

	/** Varustetilaus (myynnin ruksi, arvo "varustetilaus"): ovea ei sarjoiteta eika valmisteta. */
	public static boolean onko_varustetilaus(Ovi2 ovi){
		if(ovi == null || ovi.getDokumentin_kentat().get("varustetilaus") == null){
			return false;
		}
		String arvo = ovi.getDokumentin_kentat().get("varustetilaus").getStringValue();
		return arvo != null && "varustetilaus".equalsIgnoreCase(arvo.trim());
	}

	private static boolean onko_sarjoittamaton(Ovi2 ovi){
		if(onko_varustetilaus(ovi)){
			return false;
		}
		String tilaussarjaid = ovi.getDokumentin_kentat().get("tilaussarjaid").getStringValue();
		if(tilaussarjaid == null){
			return true;
		}
		tilaussarjaid = tilaussarjaid.trim();
		return "".equals(tilaussarjaid) || "Ei valittu".equals(tilaussarjaid);
	}

	private static String hae_vari(Ovi2 ovi){
		String vari = ovi.getDokumentin_kentat().get("vari").getStringValue();
		if(vari == null){
			vari = "";
		}
		return vari.trim();
	}

	// Värin NIMI näyttöä varten. vari-kentässä on värin tunniste (jolla
	// ryhmittely tehdään), nimi löytyy ulkovari_lopullinen-kentästä.
	private static String hae_varin_nimi(Ovi2 ovi){
		try{
			if(ovi.getDokumentin_kentat().get("ulkovari_lopullinen") != null){
				String nimi = ovi.getDokumentin_kentat().get("ulkovari_lopullinen").getStringValue();
				if(nimi != null && !"".equals(nimi.trim())){
					return nimi.trim();
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		String vari = hae_vari(ovi);
		return "".equals(vari) ? "(ei väriä)" : vari;
	}

	// Oviluokkaryhmä sarjoittelua varten: viennin ovet omiin sarjoihinsa,
	// ulko- ja parvekeovet omiinsa, muut (sisäovet ym.) omiinsa — kuten
	// manuaalisarjoituksessa. Saman tilauksen ovet pysyvät silti aina
	// yhdessä (ryhmä katsotaan nipun ensimmäisestä ovesta).
	// Reklamaatio: tilausnumerossa /R + numero (esim. "30402/R2",
	// "60595/E2/R2") tai merkissä sana "reklamaatio".
	private static boolean on_reklamaatio(Ovi2 ovi){
		try{
			String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
			if(tilausnumero != null && tilausnumero.toUpperCase().matches(".*/R\\d+.*")){
				return true;
			}
		}
		catch(Exception e){
			//tilausnumeroa ei saatavilla
		}
		try{
			String merkki = ovi.getDokumentin_kentat().get("merkki").getStringValue();
			if(merkki != null && merkki.toLowerCase().indexOf("reklamaatio") >= 0){
				return true;
			}
		}
		catch(Exception e){
			//merkkiä ei saatavilla
		}
		return false;
	}

	private static String luokkaryhma(Ovi2 ovi){
		//reklamaatiot omiin sarjoihinsa oviluokasta riippumatta
		if(on_reklamaatio(ovi)){
			return "rekla";
		}
		String oviluokka = ovi.getDokumentin_kentat().get("oviluokka").getStringValue();
		if(oviluokka == null){
			oviluokka = "";
		}
		oviluokka = oviluokka.toLowerCase();
		if(oviluokka.contains("vienti") || oviluokka.contains("vienni")){
			return "vienti";
		}
		if(oviluokka.contains("ulko") || oviluokka.contains("parveke")){
			return "ulko";
		}
		return "sisa";
	}

	// Rakenne lajittelua varten — viennin ovissa 63mm ja 78mm rakenteet
	// päätyvät näin peräkkäin ja siten pitkälti omiin sarjoihinsa
	// (pehmeä peruste: ei katkaise sarjaa, vaikuttaa vain järjestykseen)
	private static String hae_rakenne(Ovi2 ovi){
		try{
			String rakenne = ovi.getDokumenttiin_kuulumattomat_kentat().get("ovirakenne").getStringValue();
			if(rakenne != null){
				return rakenne.trim();
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return "";
	}

	// Sarjan nimen tyyppiosa — sama lyhyt muoto jota manuaalisarjoituksessa
	// käytetään (esim. "hdf 49 sarja 1")
	private static String sarjatyypin_lyhytnimi(String sarjatyyppi){
		if("Levyovet".equals(sarjatyyppi)){
			return "hdf";
		}
		if("Levyovet Cimec".equals(sarjatyyppi)){
			return "cimec";
		}
		if("POA-ovet".equals(sarjatyyppi)){
			return "poa";
		}
		if("Paneeliovet".equals(sarjatyyppi)){
			return "paneeli";
		}
		if(Sarjoitussaannot.IKKUNAT.equals(sarjatyyppi)){
			return "ikkuna";
		}
		return sarjatyyppi;
	}

	private static double nipun_koko(List<Ovi2> nippu){
		double koko = 0;
		for(Ovi2 ovi: nippu){
			koko += ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
		}
		return koko;
	}

	// Järjestys: sarjatyyppi -> oviluokka (sisä/ulko/vienti) -> väri
	// -> rakenne (esim. 63mm/78mm) -> ovimalli
	private static String lajitteluavain(String nippuavain, Ovi2 ovi){
		String sarjatyyppi = nippuavain.substring(0, nippuavain.indexOf("||"));
		String ovimalli = ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue();
		if(ovimalli == null){
			ovimalli = "";
		}
		return sarjatyyppi + "|" + luokkaryhma(ovi) + "|" + hae_vari(ovi) + "|" + hae_rakenne(ovi) + "|" + ovimalli + "|" + nippuavain;
	}

	// Viikkolista: [vuosi, viikko] -pareja. Kahden viikon sarjoituksessa
	// mukaan tulee myös seuraava viikko. Vuodenvaihde ISO-kalenterin
	// mukaan: vuodessa on 52 tai 53 viikkoa (2026: vk 52 -> 53 -> 1/2027).
	private static List<String[]> muodosta_viikkolista(String vuosi, String viikko, int viikkoja){
		List<String[]> viikot = new Vector<String[]>();
		viikot.add(new String[]{vuosi, viikko});
		if(viikkoja > 1){
			try{
				int v = Integer.parseInt(viikko.trim());
				int vu = Integer.parseInt(vuosi.trim());
				for(int i = 1; i < viikkoja; ++i){
					++v;
					if(v > viikkoja_vuodessa(vu)){
						v = 1;
						++vu;
					}
					viikot.add(new String[]{Integer.toString(vu), Integer.toString(v)});
				}
			}
			catch(Exception e){
				//viikko ei ollut numero — sarjoitetaan vain valittu viikko
			}
		}
		return viikot;
	}

	// ISO-viikkojen määrä vuodessa (52 tai 53): 28.12. on aina vuoden
	// viimeisellä viikolla.
	private static int viikkoja_vuodessa(int vuosi){
		java.util.Calendar k = iso_kalenteri();
		k.clear();
		k.set(vuosi, java.util.Calendar.DECEMBER, 28);
		return k.get(java.util.Calendar.WEEK_OF_YEAR);
	}

	private static String viikkoteksti(List<String[]> viikot){
		StringBuilder sb = new StringBuilder();
		for(int i = 0; i < viikot.size(); ++i){
			if(i > 0){
				sb.append("+");
			}
			sb.append(viikot.get(i)[1]);
		}
		return sb.toString();
	}

	private static boolean ovi_kuuluu_viikkoihin(Ovi2 ovi, List<String[]> viikot){
		//verrataan normalisoituna: "05" ja "5" ovat sama viikko
		String vuosi = normalisoi_viikko(ovi.getDokumentin_kentat().get("toimitusvuosi").getStringValue());
		String viikko = normalisoi_viikko(ovi.getDokumentin_kentat().get("toimitusviikko").getStringValue());
		for(String[] pari: viikot){
			if(normalisoi_viikko(pari[0]).equals(vuosi) && normalisoi_viikko(pari[1]).equals(viikko)){
				return true;
			}
		}
		return false;
	}

	// Jakaa ylisuuren tilauksen tasakokoisiin osiin ovirivien rajoilla.
	// Tavoitekoko lasketaan uudelleen joka osalle jäljellä olevasta
	// määrästä, jolloin viimeiselle osalle ei jää yhden oven häntää:
	// 42 / max 25 -> 2 osaa -> tavoite 21 -> esim. 22+20.
	private static List<List<Ovi2>> jaa_ylisuuri_nippu(List<Ovi2> nippu, int maksimi){
		double koko = nipun_koko(nippu);
		int osia = (int) Math.ceil(koko / maksimi);
		List<List<Ovi2>> osat = new Vector<List<Ovi2>>();
		List<Ovi2> osa = new Vector<Ovi2>();
		double osan_koko = 0;
		double jaljella = koko;
		for(Ovi2 ovi: nippu){
			double kpl = ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
			int osia_jaljella = osia - osat.size();
			double tavoite = Math.ceil(jaljella / Math.max(1, osia_jaljella));
			//suljetaan osa kun tavoite on saavutettu (paitsi viimeinen osa,
			//johon kerätään kaikki loput) tai kun maksimi tulisi vastaan
			if(osa.size() > 0 && osia_jaljella > 1
					&& (osan_koko >= tavoite || osan_koko + kpl > maksimi)){
				osat.add(osa);
				jaljella -= osan_koko;
				osa = new Vector<Ovi2>();
				osan_koko = 0;
			}
			osa.add(ovi);
			osan_koko += kpl;
		}
		if(osa.size() > 0){
			osat.add(osa);
		}
		return osat;
	}

	/////////////////////////////////////////
	// SUUNNITTELU — YHTEINEN ESIKATSELULLE JA AJOLLE
	/////////////////////////////////////////

	/**
	 * Suunnittelee sarjat. Varsinaiset sarjat rakennetaan viikot-listan
	 * ovista. Jos taydennysviikot on annettu, niiden sarjoittamattomista
	 * ovista poimitaan LOPUKSI vajaisiin sarjoihin täydellisesti sopivat:
	 * sama sarjatyyppi, sama väri ja mahtuu kokorajaan. Täydennysovista
	 * ei koskaan luoda uusia sarjoja — sopimattomat jäävät oman viikkonsa
	 * ajoon.
	 */
	private static List<Sarjasuunnitelma> suunnittele(Sarjoituksen_hallinta hallinta,
			List<String[]> viikot, List<String[]> taydennysviikot){
		return suunnittele(hallinta, viikot, taydennysviikot, null);
	}

	// poimintaraportti (voi olla null): täydennyksen yhteenveto
	// käyttäjälle, eli montako seuraavan viikon ovea oli ehdolla, montako
	// poimittiin ja miksi loput jäivät pois.
	private static List<Sarjasuunnitelma> suunnittele(Sarjoituksen_hallinta hallinta,
			List<String[]> viikot, List<String[]> taydennysviikot, StringBuilder poimintaraportti){

		//1. Kerätään sarjoittamattomat ovet nipuiksi (sarjatyyppi + tilausnumero)
		HashMap<String, List<Ovi2>> niput = new HashMap<String, List<Ovi2>>();
		for(Tietokantaolio oviolio: hallinta.getSisalto().get(TIETOKANTALUOKKA.OVI)){
			Ovi2 ovi = (Ovi2) oviolio;
			if(!onko_sarjoittamaton(ovi)){
				continue;
			}
			if(!ovi_kuuluu_viikkoihin(ovi, viikot)){
				continue;
			}
			String sarjatyyppi = paattele_sarjatyyppi(ovi);
			String nippuavain = sarjatyyppi + "||" + ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
			List<Ovi2> nippu = niput.get(nippuavain);
			if(nippu == null){
				nippu = new Vector<Ovi2>();
				niput.put(nippuavain, nippu);
			}
			nippu.add(ovi);
		}
		List<Sarjasuunnitelma> suunnitelmat = new Vector<Sarjasuunnitelma>();
		if(niput.size() == 0){
			return suunnitelmat;
		}

		//2. Lajitellaan: sarjatyyppi -> väri -> ovimalli
		final HashMap<String, List<Ovi2>> niput_final = niput;
		List<String> avaimet = new Vector<String>(niput.keySet());
		Collections.sort(avaimet, new java.util.Comparator<String>(){
			public int compare(String a, String b){
				Ovi2 oviA = niput_final.get(a).get(0);
				Ovi2 oviB = niput_final.get(b).get(0);
				return lajitteluavain(a, oviA).compareTo(lajitteluavain(b, oviB));
			}
		});

		//3. Lasketaan väriryhmien kokonaismäärät (sarjatyyppi + luokka + väri)
		HashMap<String, Double> varimaarat = new HashMap<String, Double>();
		for(String avain: avaimet){
			List<Ovi2> nippu = niput.get(avain);
			String sarjatyyppi = avain.substring(0, avain.indexOf("||"));
			String variavain = sarjatyyppi + "|" + luokkaryhma(nippu.get(0)) + "|" + hae_vari(nippu.get(0));
			Double maara = varimaarat.get(variavain);
			if(maara == null){
				maara = 0.0;
			}
			varimaarat.put(variavain, maara + nipun_koko(nippu));
		}

		//4. Pakataan niput sarjoiksi
		String edellinen_sarjatyyppi = "";
		String edellinen_luokka = "";
		String edellinen_variavain = "";
		int sarjanumero = 0;
		Sarjasuunnitelma nykyinen = null;

		for(String avain: avaimet){
			String sarjatyyppi = avain.substring(0, avain.indexOf("||"));
			List<Ovi2> nippu = niput.get(avain);
			double koko = nipun_koko(nippu);
			int maksimi = sarjan_maksimikoko(sarjatyyppi);
			String tilausnumero = nippu.get(0).getDokumentin_kentat().get("tilausnumero").getStringValue();
			String luokka = luokkaryhma(nippu.get(0));
			String variavain = sarjatyyppi + "|" + luokka + "|" + hae_vari(nippu.get(0));

			//iso väriryhmä (väriä vähintään puolet maksimista) pidetään
			//puhtaana — sarja suljetaan väriryhmän alkaessa ja päättyessä
			boolean puhdas_vari = varimaarat.get(variavain) >= Math.ceil(maksimi / 2.0);

			if(!sarjatyyppi.equals(edellinen_sarjatyyppi)){
				//sarjatyyppi vaihtuu -> numerointi alusta, uusi sarja
				sarjanumero = 0;
				nykyinen = null;
			}
			else if(!luokka.equals(edellinen_luokka)){
				//oviluokka vaihtuu (sisä <-> ulko) -> aina uusi sarja,
				//numerointi jatkuu
				nykyinen = null;
			}
			else if(!variavain.equals(edellinen_variavain)){
				//värirajalla suljetaan sarja jos uusi TAI edellinen
				//väriryhmä on puhdas
				boolean edellinen_oli_puhdas = !"".equals(edellinen_variavain)
						&& varimaarat.get(edellinen_variavain) != null
						&& varimaarat.get(edellinen_variavain) >= Math.ceil(maksimi / 2.0);
				if(puhdas_vari || edellinen_oli_puhdas){
					nykyinen = null;
				}
			}

			//ylisuuri tilaus jaetaan tasakokoisiin osiin, kukin omaan sarjaansa
			if(koko > maksimi){
				nykyinen = null;
				List<List<Ovi2>> osat = jaa_ylisuuri_nippu(nippu, maksimi);
				for(List<Ovi2> osa: osat){
					double osan_koko = nipun_koko(osa);
					Sarjasuunnitelma osasuunnitelma = new Sarjasuunnitelma();
					osasuunnitelma.sarjatyyppi = sarjatyyppi;
					osasuunnitelma.luokka = luokka;
					osasuunnitelma.sarjanumero = ++sarjanumero;
					String kuvaus = tilausnumero + " (" + (int) osan_koko + ") jaettu tilaus";
					if(osan_koko > maksimi){
						kuvaus += " YLISUURI!";
						osasuunnitelma.ylisuuri = true;
					}
					osasuunnitelma.lisaa_nippu(osa, kuvaus);
					suunnitelmat.add(osasuunnitelma);
				}
				edellinen_sarjatyyppi = sarjatyyppi;
				edellinen_luokka = luokka;
				edellinen_variavain = variavain;
				continue;
			}

			//uusi sarja jos nykyinen puuttuu tai nippu ei mahdu
			if(nykyinen == null || nykyinen.koko + koko > maksimi){
				nykyinen = new Sarjasuunnitelma();
				nykyinen.sarjatyyppi = sarjatyyppi;
				nykyinen.luokka = luokka;
				nykyinen.sarjanumero = ++sarjanumero;
				suunnitelmat.add(nykyinen);
			}
			nykyinen.lisaa_nippu(nippu, tilausnumero + " (" + (int) koko + ")");
			edellinen_sarjatyyppi = sarjatyyppi;
			edellinen_luokka = luokka;
			edellinen_variavain = variavain;
		}

		//5. Täydennys: poimitaan seuraavan viikon ovista vajaisiin
		//   sarjoihin täydellisesti sopivat (sama sarjatyyppi + sama väri
		//   + mahtuu kokorajaan). Nippu pysyy kokonaisena täälläkin.
		if(taydennysviikot != null && taydennysviikot.size() > 0){
			HashMap<String, List<Ovi2>> taydennysniput = new HashMap<String, List<Ovi2>>();
			for(Tietokantaolio oviolio: hallinta.getSisalto().get(TIETOKANTALUOKKA.OVI)){
				Ovi2 ovi = (Ovi2) oviolio;
				if(!onko_sarjoittamaton(ovi)){
					continue;
				}
				if(!ovi_kuuluu_viikkoihin(ovi, taydennysviikot)){
					continue;
				}
				String sarjatyyppi = paattele_sarjatyyppi(ovi);
				//väri mukaan avaimeen: saman tilauksen eriväriset ovet
				//voivat täydentää eri sarjoja
				String nippuavain = sarjatyyppi + "||" + ovi.getDokumentin_kentat().get("tilausnumero").getStringValue()
						+ "||" + hae_vari(ovi);
				List<Ovi2> nippu = taydennysniput.get(nippuavain);
				if(nippu == null){
					nippu = new Vector<Ovi2>();
					taydennysniput.put(nippuavain, nippu);
				}
				nippu.add(ovi);
			}
			//pienimmät niput ensin, jotta mahdollisimman moni mahtuu
			List<String> taydennysavaimet = new Vector<String>(taydennysniput.keySet());
			final HashMap<String, List<Ovi2>> tn_final = taydennysniput;
			Collections.sort(taydennysavaimet, new java.util.Comparator<String>(){
				public int compare(String a, String b){
					return Double.compare(nipun_koko(tn_final.get(a)), nipun_koko(tn_final.get(b)));
				}
			});
			String taydennysviikko = taydennysviikot.get(0)[1];
			double ehdolla = 0, poimittu = 0, ei_tyyppia = 0, ei_varia = 0, ei_mahdu = 0;
			for(String avain: taydennysavaimet){
				String sarjatyyppi = avain.substring(0, avain.indexOf("||"));
				List<Ovi2> nippu = taydennysniput.get(avain);
				double koko = nipun_koko(nippu);
				String vari = hae_vari(nippu.get(0));
				int maksimi = sarjan_maksimikoko(sarjatyyppi);
				ehdolla += koko;
				//syy jos ei poimita: pisimmälle edennyt tarkistus ratkaisee
				int pisin = 0; //0 = ei samaa tyyppiä/luokkaa, 1 = ei samaa väriä, 2 = ei mahdu
				boolean lisatty = false;
				for(Sarjasuunnitelma s: suunnitelmat){
					if(!s.sarjatyyppi.equals(sarjatyyppi)){
						continue;
					}
					//myös oviluokan pitää täsmätä (sisä/ulko)
					if(s.ovet.size() > 0 && !luokkaryhma(s.ovet.get(0)).equals(luokkaryhma(nippu.get(0)))){
						continue;
					}
					pisin = Math.max(pisin, 1);
					if(!s.varit.contains(vari)){
						continue;
					}
					pisin = 2;
					if(s.koko + koko > maksimi){
						continue;
					}
					String tilausnumero = nippu.get(0).getDokumentin_kentat().get("tilausnumero").getStringValue();
					s.lisaa_nippu(nippu, tilausnumero + " (" + (int) koko + ") [vk" + taydennysviikko + "]");
					lisatty = true;
					break;
				}
				if(lisatty){
					poimittu += koko;
				}
				else if(pisin == 0){
					ei_tyyppia += koko;
				}
				else if(pisin == 1){
					ei_varia += koko;
				}
				else{
					ei_mahdu += koko;
				}
			}
			if(poimintaraportti != null){
				poimintaraportti.append("Poiminta vk " + taydennysviikko + "/" + taydennysviikot.get(0)[0] + ": "
						+ (int) ehdolla + " sarjoittamatonta ovea ehdolla, " + (int) poimittu + " poimittu.");
				if(ehdolla > poimittu){
					poimintaraportti.append(" Jäi pois: " + (int) ei_tyyppia + " (ei saman sarjatyypin/oviluokan sarjaa), "
							+ (int) ei_varia + " (ei saman värin sarjaa), "
							+ (int) ei_mahdu + " (tilaus ei mahdu kokonaan vajaaseen sarjaan).");
				}
			}
		}
		if(poimintaraportti != null && taydennysviikot != null && taydennysviikot.size() > 0
				&& poimintaraportti.length() == 0){
			poimintaraportti.append("Poiminta vk " + taydennysviikot.get(0)[1] + "/" + taydennysviikot.get(0)[0]
					+ ": ei sarjoittamattomia ovia.");
		}

		//6. Loppusiivous: alle PIENEN_SARJAN_RAJA oven sarjat yhdistetään
		//   toiseen saman tyypin ja luokan sarjaan jos tilaa on — näin ei
		//   synny yhden oven sirpalesarjoja. Kohteeksi etsitään ensin
		//   sarja jossa on jo samaa väriä, sitten mikä tahansa sopiva.
		List<Sarjasuunnitelma> poistettavat = new Vector<Sarjasuunnitelma>();
		for(Sarjasuunnitelma pieni: suunnitelmat){
			if(pieni.koko >= PIENEN_SARJAN_RAJA || poistettavat.contains(pieni)){
				continue;
			}
			int maksimi = sarjan_maksimikoko(pieni.sarjatyyppi);
			Sarjasuunnitelma kohde = null;
			//1. kierros: sarja jossa on jo jotain pienen sarjan väreistä
			for(Sarjasuunnitelma s: suunnitelmat){
				if(s == pieni || poistettavat.contains(s)){
					continue;
				}
				if(!s.sarjatyyppi.equals(pieni.sarjatyyppi) || !s.luokka.equals(pieni.luokka)){
					continue;
				}
				if(s.koko + pieni.koko > maksimi){
					continue;
				}
				boolean yhteinen_vari = false;
				for(String vari: pieni.varit){
					if(s.varit.contains(vari)){
						yhteinen_vari = true;
						break;
					}
				}
				if(yhteinen_vari){
					kohde = s;
					break;
				}
				if(kohde == null){
					kohde = s; //varalla paras värineutraali kohde
				}
			}
			if(kohde != null){
				for(Ovi2 ovi: pieni.ovet){
					kohde.ovet.add(ovi);
					kohde.koko += ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
					String vari = hae_vari(ovi);
					if(!kohde.varit.contains(vari)){
						kohde.varit.add(vari);
					}
				}
				for(String kuvaus: pieni.kuvaukset){
					kohde.kuvaukset.add(kuvaus + " [yhd]");
				}
				poistettavat.add(pieni);
			}
		}
		suunnitelmat.removeAll(poistettavat);

		//7. Numerointi: juokseva numero nimen tyyppiosan (hdf / cimec /
		//   poa / paneeli / ... rekla) sisällä. Numerointi jatkaa viikon
		//   suurimmasta jo käytössä olevasta numerosta, jotta automaattisarja
		//   ei saa samaa nimeä kuin käsin tai aiemmin luotu sarja.
		HashMap<String, Integer> kaytetyt = hae_kaytetyt_sarjanumerot(hallinta);
		String nimiviikko = normalisoi_viikko(tuotantoviikko(viikot.get(0)[0], viikot.get(0)[1])[1]);
		HashMap<String, Integer> laskurit = new HashMap<String, Integer>();
		for(Sarjasuunnitelma s: suunnitelmat){
			String numerointiavain = nimen_tyyppiosa(s);
			Integer laskuri = laskurit.get(numerointiavain);
			if(laskuri == null){
				Integer suurin = kaytetyt.get(numerointiavain.toLowerCase() + "|" + nimiviikko);
				laskuri = suurin == null ? 0 : suurin;
			}
			++laskuri;
			laskurit.put(numerointiavain, laskuri);
			s.sarjanumero = laskuri;
		}

		return suunnitelmat;
	}

	//TUOTANTOVIIKKO-ALKU
	// ISO-viikkokalenteri: maanantai aloittaa, 1. viikolla vähintään 4 päivää
	private static java.util.Calendar iso_kalenteri(){
		java.util.Calendar k = java.util.Calendar.getInstance();
		k.setFirstDayOfWeek(java.util.Calendar.MONDAY);
		k.setMinimalDaysInFirstWeek(4);
		return k;
	}

	// Tuotantoviikko = toimitusviikko - 1: ovi valmistetaan toimitusta
	// edeltävällä viikolla, ja sarja nimetään tuotantoviikon mukaan.
	// Toimitusviikko 1 -> edellisen vuoden viimeinen viikko (52 tai 53).
	// Palauttaa {vuosi, viikko}. Jos arvoja ei voi tulkita numeroiksi,
	// palautetaan ne sellaisinaan.
	private static String[] tuotantoviikko(String toimitusvuosi, String toimitusviikko){
		try{
			int viikko = Integer.parseInt(toimitusviikko.trim());
			int vuosi = Integer.parseInt(toimitusvuosi.trim());
			--viikko;
			if(viikko < 1){
				--vuosi;
				//28.12. kuuluu aina vuoden viimeiseen ISO-viikkoon
				java.util.Calendar k = iso_kalenteri();
				k.clear();
				k.set(vuosi, java.util.Calendar.DECEMBER, 28);
				viikko = k.get(java.util.Calendar.WEEK_OF_YEAR);
			}
			return new String[]{ Integer.toString(vuosi), Integer.toString(viikko) };
		}
		catch(Exception e){
			return new String[]{ toimitusvuosi, toimitusviikko };
		}
	}

	// Päättelee tuotantoviikon vuoden, kun tiedossa on vain viikkonumero
	// (sarjan nimestä): lähin vuosi nykyhetkeen nähden. Esim. viikon 52
	// sarja vahvistettuna tammikuussa kuuluu edelliselle vuodelle.
	private static String paattele_tuotantovuosi(String viikko, int nykyvuosi, int nykyviikko){
		try{
			int v = Integer.parseInt(viikko.trim());
			if(v - nykyviikko > 26){
				return Integer.toString(nykyvuosi - 1);
			}
			if(nykyviikko - v > 26){
				return Integer.toString(nykyvuosi + 1);
			}
		}
		catch(Exception e){
			//viikko ei ollut numero
		}
		return Integer.toString(nykyvuosi);
	}
	//TUOTANTOVIIKKO-LOPPU

	// Nimi samassa muodossa kuin manuaalisarjoituksessa: "hdf 49 sarja 1".
	// Nimen viikko on TUOTANTOVIIKKO eli toimitusviikko - 1 (toimitusviikon
	// 2 ovet sarjoitetaan viikolle 1). Kahden viikon poolissa käytetään
	// ensimmäistä viikkoa. ALUSTAVA-etuliite poistuu vahvistuksessa.
	private static String sarjan_nimi(Sarjasuunnitelma s, String viikkoteksti, String vuosi){
		String viikko = viikkoteksti;
		if(viikko.indexOf("+") > 0){
			viikko = viikko.substring(0, viikko.indexOf("+"));
		}
		viikko = tuotantoviikko(vuosi, viikko)[1];
		return ALUSTAVA_ETULIITE + nimen_tyyppiosa(s) + " " + viikko + " sarja " + s.sarjanumero;
	}

	//NUMEROINTI-ALKU
	// Viikkonumero vertailukelpoiseksi ("05" ja "5" samaksi)
	private static String normalisoi_viikko(String viikko){
		try{
			return Integer.toString(Integer.parseInt(viikko.trim()));
		}
		catch(Exception e){
			return viikko == null ? "" : viikko.trim();
		}
	}

	// Poimii sarjan nimestä numerointiavaimen ja numeron:
	// "ALUSTAVA hdf 50 sarja 3" -> ["hdf|50", "3"], "poa 49 sarja 2 erä 1"
	// -> ["poa|49", "2"]. Palauttaa null, jos nimi ei ole tätä muotoa.
	private static String[] jasenna_sarjan_nimi(String nimi){
		if(nimi == null){
			return null;
		}
		String n = nimi.trim().toLowerCase().replaceAll("\\s+", " ");
		String etuliite = ALUSTAVA_ETULIITE.trim().toLowerCase();
		if(n.startsWith(etuliite + " ")){
			n = n.substring(etuliite.length()).trim();
		}
		java.util.regex.Matcher m = java.util.regex.Pattern
				.compile("^(.+?) (\\d+) sarja (\\d+)(\\D.*)?$").matcher(n);
		if(!m.matches()){
			return null;
		}
		return new String[]{ m.group(1) + "|" + normalisoi_viikko(m.group(2)), m.group(3) };
	}
	//NUMEROINTI-LOPPU

	// Suurin käytössä oleva sarjanumero numerointiavaimittain
	// ("hdf|50" -> 4). Mukaan lasketaan vain sarjat, joissa on ovia
	// ladatulla ovilistalla: purettu tai tyhjä sarja ei varaa numeroa,
	// eivätkä edellisen vuoden saman viikon sarjat vaikuta.
	private static HashMap<String, Integer> hae_kaytetyt_sarjanumerot(Sarjoituksen_hallinta hallinta){
		HashMap<String, Integer> suurimmat = new HashMap<String, Integer>();
		try{
			HashMap<String, Double> koot = laske_sarjojen_koot(hallinta);
			for(Tietokantaolio tilaussarja: hallinta.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA)){
				Double koko = koot.get(tilaussarja.getFormID());
				if(koko == null || koko.doubleValue() <= 0){
					continue;
				}
				String[] osat = jasenna_sarjan_nimi(lue_kentta_jos_maaritelty(tilaussarja, "nimi"));
				if(osat == null){
					continue;
				}
				int numero = Integer.parseInt(osat[1]);
				Integer vanha = suurimmat.get(osat[0]);
				if(vanha == null || numero > vanha.intValue()){
					suurimmat.put(osat[0], Integer.valueOf(numero));
				}
			}
		}
		catch(Throwable t){
			System.out.println("Automaattisarjoitus.hae_kaytetyt_sarjanumerot epäonnistui: " + t);
			t.printStackTrace();
		}
		return suurimmat;
	}

	// Sarjan nimen alkuosa nykyisen nimeämiskäytännön mukaan:
	// viennin levyovet -> "cimec" (esim. "cimec 50 sarja 1"),
	// muut sarjatyypin lyhytnimellä (hdf, poa, paneeli). Muun tyypin
	// viennin ovet saavat tyypin nimen perään sanan "vienti".
	// Reklamaatiot: tyypin nimen perään "rekla" (esim. "hdf rekla 50 sarja 1").
	// Samaa arvoa käytetään numeroinnin avaimena, jotta kahta
	// samannimistä sarjaa ei synny.
	private static String nimen_tyyppiosa(Sarjasuunnitelma s){
		String lyhyt = sarjatyypin_lyhytnimi(s.sarjatyyppi);
		if("rekla".equals(s.luokka)){
			return lyhyt + " rekla";
		}
		if("vienti".equals(s.luokka)){
			if("hdf".equals(lyhyt) || "cimec".equals(lyhyt)){
				return "cimec";
			}
			return lyhyt + " vienti";
		}
		return lyhyt;
	}

	/////////////////////////////////////////
	// ESIKATSELU — EI TALLENNA MITÄÄN
	/////////////////////////////////////////

	public static String esikatsele_viikkosarjoitus(Sarjoituksen_hallinta hallinta,
			String valittu_vuosi, String valittu_viikko){
		return esikatsele_viikkosarjoitus(hallinta, valittu_vuosi, valittu_viikko, "1");
	}

	public static String esikatsele_viikkosarjoitus(Sarjoituksen_hallinta hallinta,
			String valittu_vuosi, String valittu_viikko, String viikkoja_str){
		if(valittu_vuosi == null || "Kaikki".equals(valittu_vuosi)
				|| valittu_viikko == null || "Kaikki".equals(valittu_viikko)){
			return "Valitse ensin toimitusvuosi ja toimitusviikko suodattimista";
		}
		List<String[]> viikot = paaviikot(valittu_vuosi, valittu_viikko, viikkoja_str);
		List<String[]> taydennysviikot = taydennysviikot(valittu_vuosi, valittu_viikko, viikkoja_str);
		String vkteksti = viikkoteksti(viikot);

		List<Sarjasuunnitelma> suunnitelmat = suunnittele(hallinta, viikot, taydennysviikot);
		if(suunnitelmat.size() == 0){
			return "Ei sarjoittamattomia ovia viikoille " + vkteksti + "/" + valittu_vuosi;
		}

		StringBuilder raportti = new StringBuilder();
		raportti.append("ESIKATSELU vk " + vkteksti + "/" + valittu_vuosi + " — mitään ei ole tallennettu:\n");
		double yhteensa = 0;
		for(Sarjasuunnitelma s: suunnitelmat){
			raportti.append("[" + sarjan_nimi(s, vkteksti, valittu_vuosi) + "]: ");
			for(String kuvaus: s.kuvaukset){
				raportti.append(kuvaus + " ");
			}
			raportti.append("= " + (int) s.koko + " ovea\n");
			yhteensa += s.koko;
		}
		raportti.append("Yhteensä: " + (int) yhteensa + " ovea " + suunnitelmat.size() + " sarjaan");
		return raportti.toString();
	}

	/**
	 * Esikatselu rakenteisena käyttöliittymää varten — EI TALLENNA MITÄÄN.
	 * Palauttaa listan sarjoista; jokainen sarja on map:
	 *   nimi, koko, maksimi, tayttoprosentti, ylisuuri, luokka, varit,
	 *   rivit (lista ovirivejä: oviid, tilausnumero, rivi, asiakas, vari,
	 *   rakenne, viikko, kpl)
	 * Käyttää samaa suunnittelua kuin varsinainen ajo. Tulosta voi
	 * muokata raahaamalla (siirra_esikatselussa) ja siitä voi luoda
	 * sarjat sellaisenaan (luo_alustavat_esikatselusta).
	 */
	/**
	 * Poiminnan yhteenveto käyttöliittymään (tila "1+"): montako seuraavan
	 * viikon ovea oli ehdolla, montako poimittiin ja miksi loput jäivät.
	 * Palauttaa null muissa tiloissa. EI TALLENNA MITÄÄN.
	 */
	public static String poiminnan_yhteenveto(Sarjoituksen_hallinta hallinta,
			String valittu_vuosi, String valittu_viikko, String viikkoja_str){
		if(viikkoja_str == null || !"1+".equals(viikkoja_str.trim())
				|| valittu_vuosi == null || "Kaikki".equals(valittu_vuosi)
				|| valittu_viikko == null || "Kaikki".equals(valittu_viikko)){
			return null;
		}
		StringBuilder raportti = new StringBuilder();
		suunnittele(hallinta, paaviikot(valittu_vuosi, valittu_viikko, viikkoja_str),
				taydennysviikot(valittu_vuosi, valittu_viikko, viikkoja_str), raportti);
		return raportti.length() > 0 ? raportti.toString() : null;
	}

	public static List<HashMap<String, Object>> esikatsele_rakenteisena(Sarjoituksen_hallinta hallinta,
			String valittu_vuosi, String valittu_viikko, String viikkoja_str){
		List<HashMap<String, Object>> tulos = new Vector<HashMap<String, Object>>();
		if(valittu_vuosi == null || "Kaikki".equals(valittu_vuosi)
				|| valittu_viikko == null || "Kaikki".equals(valittu_viikko)){
			return tulos;
		}
		List<String[]> viikot = paaviikot(valittu_vuosi, valittu_viikko, viikkoja_str);
		List<String[]> taydennysviikot = taydennysviikot(valittu_vuosi, valittu_viikko, viikkoja_str);
		String vkteksti = viikkoteksti(viikot);

		List<Sarjasuunnitelma> suunnitelmat = suunnittele(hallinta, viikot, taydennysviikot);
		for(Sarjasuunnitelma s: suunnitelmat){
			HashMap<String, Object> sarja = new HashMap<String, Object>();
			String nimi = sarjan_nimi(s, vkteksti, valittu_vuosi);
			if(nimi.startsWith(ALUSTAVA_ETULIITE)){
				nimi = nimi.substring(ALUSTAVA_ETULIITE.length());
			}
			int maksimi = sarjan_maksimikoko(s.sarjatyyppi);
			int koko = (int) s.koko;
			int prosentti = maksimi > 0 ? (int) Math.round(koko * 100.0 / maksimi) : 0;
			if(prosentti > 100){
				prosentti = 100;
			}
			String luokkanimi = "Sisäovet";
			if("ulko".equals(s.luokka)){
				luokkanimi = "Ulko-ovet";
			}
			else if("vienti".equals(s.luokka)){
				luokkanimi = "Vienti";
			}
			else if("rekla".equals(s.luokka)){
				luokkanimi = "Reklamaatio";
			}
			//värien nimet näyttöä varten (s.varit sisältää tunnisteet)
			List<String> varinimet = new Vector<String>();
			for(Ovi2 ovi: s.ovet){
				String varinimi = hae_varin_nimi(ovi);
				if(!varinimet.contains(varinimi)){
					varinimet.add(varinimi);
				}
			}
			StringBuilder varit = new StringBuilder();
			for(String varinimi: varinimet){
				if(varit.length() > 0){
					varit.append(", ");
				}
				varit.append(varinimi);
			}
			sarja.put("nimi", nimi);
			sarja.put("koko", Integer.valueOf(koko));
			sarja.put("maksimi", Integer.valueOf(maksimi));
			sarja.put("tayttoprosentti", Integer.valueOf(prosentti));
			sarja.put("ylisuuri", Boolean.valueOf(koko > maksimi));
			sarja.put("luokka", luokkanimi);
			sarja.put("varit", varit.toString());

			//rivit oviriveittäin, jotta rivejä voi raahata esikatselussa
			//sarjasta toiseen
			List<HashMap<String, String>> rivit = new Vector<HashMap<String, String>>();
			for(Ovi2 ovi: s.ovet){
				rivit.add(ovirivi_mapiksi(ovi));
			}
			sarja.put("rivit", rivit);
			tulos.add(sarja);
		}
		return tulos;
	}

	/////////////////////////////////////////
	// ESIKATSELUN MUOKKAUS RAAHAAMALLA JA LUONTI ESIKATSELUSTA
	/////////////////////////////////////////

	//Yksi ovirivi näyttöä ja raahausta varten
	private static HashMap<String, String> ovirivi_mapiksi(Ovi2 ovi){
		HashMap<String, String> rivi = new HashMap<String, String>();
		rivi.put("oviid", ovi.getFormID());
		rivi.put("tilausnumero", ovi.getDokumentin_kentat().get("tilausnumero").getStringValue());
		String rivinro = "";
		try{
			rivinro = Integer.toString((int) ovi.getDokumentin_kentat().get("nro").getDoubleValue());
		}
		catch(Exception e){
			//rivinumeroa ei saatavilla
		}
		rivi.put("rivi", rivinro);
		String asiakas = "";
		try{
			asiakas = ovi.getDokumentin_kentat().get("jmasiakkaan_nimi").getStringValue();
		}
		catch(Exception e){
			//asiakasnimeä ei saatavilla
		}
		rivi.put("asiakas", asiakas == null ? "" : asiakas);
		rivi.put("vari", hae_varin_nimi(ovi));
		rivi.put("rakenne", hae_rakenne(ovi));
		rivi.put("viikko", ovi.getDokumentin_kentat().get("toimitusviikko").getStringValue());
		rivi.put("kpl", Integer.toString((int) ovi.getDokumentin_kentat().get("kpl").getDoubleValue()));
		return rivi;
	}

	//ESIKATSELUDATA-ALKU (pelkkää java.util-käsittelyä, ei kantaa)

	//Laskee esikatselusarjan koon, täyttöasteen ja värit uudelleen riveistä
	@SuppressWarnings("unchecked")
	private static void paivita_esikatselusarja(HashMap<String, Object> sarja){
		List<HashMap<String, String>> rivit = (List<HashMap<String, String>>) sarja.get("rivit");
		int koko = 0;
		List<String> varinimet = new Vector<String>();
		for(HashMap<String, String> rivi: rivit){
			try{
				koko += Integer.parseInt(rivi.get("kpl"));
			}
			catch(Exception e){
				//kpl ei ollut numero
			}
			String vari = rivi.get("vari");
			if(vari != null && !varinimet.contains(vari)){
				varinimet.add(vari);
			}
		}
		int maksimi = ((Integer) sarja.get("maksimi")).intValue();
		int prosentti = maksimi > 0 ? (int) Math.round(koko * 100.0 / maksimi) : 0;
		if(prosentti > 100){
			prosentti = 100;
		}
		StringBuilder varit = new StringBuilder();
		for(String vari: varinimet){
			if(varit.length() > 0){
				varit.append(", ");
			}
			varit.append(vari);
		}
		sarja.put("koko", Integer.valueOf(koko));
		sarja.put("tayttoprosentti", Integer.valueOf(prosentti));
		sarja.put("ylisuuri", Boolean.valueOf(koko > maksimi));
		sarja.put("varit", varit.toString());
	}

	/**
	 * Siirtää ovirivin esikatselussa sarjasta toiseen. Muokkaa vain
	 * esikatseludataa — mitään ei tallenneta kantaan.
	 * koko_tilaus = true siirtää kaikki lähdesarjan saman tilauksen rivit.
	 */
	@SuppressWarnings("unchecked")
	public static String siirra_esikatselussa(List<HashMap<String, Object>> sarjat,
			String oviid, String kohde_nimi, boolean koko_tilaus){
		if(sarjat == null || oviid == null || kohde_nimi == null){
			return "Siirto epäonnistui: esikatselu puuttuu — paina Esikatsele sarjajako";
		}
		HashMap<String, Object> lahde = null;
		HashMap<String, Object> kohde = null;
		HashMap<String, String> raahattu = null;
		for(HashMap<String, Object> sarja: sarjat){
			if(kohde_nimi.equals(sarja.get("nimi"))){
				kohde = sarja;
			}
			for(HashMap<String, String> rivi: (List<HashMap<String, String>>) sarja.get("rivit")){
				if(oviid.equals(rivi.get("oviid"))){
					lahde = sarja;
					raahattu = rivi;
				}
			}
		}
		if(lahde == null || raahattu == null){
			return "Ovea ei löytynyt esikatselusta — paina Esikatsele sarjajako uudelleen";
		}
		if(kohde == null){
			return "Kohdesarjaa ei löytynyt esikatselusta";
		}
		if(kohde == lahde){
			return "Ovi on jo tässä sarjassa";
		}
		List<HashMap<String, String>> lahderivit = (List<HashMap<String, String>>) lahde.get("rivit");
		List<HashMap<String, String>> kohderivit = (List<HashMap<String, String>>) kohde.get("rivit");
		List<HashMap<String, String>> siirrettavat = new Vector<HashMap<String, String>>();
		if(koko_tilaus){
			String tilausnumero = raahattu.get("tilausnumero");
			for(HashMap<String, String> rivi: lahderivit){
				if(tilausnumero != null && tilausnumero.equals(rivi.get("tilausnumero"))){
					siirrettavat.add(rivi);
				}
			}
		}
		else{
			siirrettavat.add(raahattu);
		}
		int siirretty = 0;
		for(HashMap<String, String> rivi: siirrettavat){
			lahderivit.remove(rivi);
			kohderivit.add(rivi);
			try{
				siirretty += Integer.parseInt(rivi.get("kpl"));
			}
			catch(Exception e){
				//kpl ei ollut numero
			}
		}
		paivita_esikatselusarja(lahde);
		paivita_esikatselusarja(kohde);
		String viesti = "Esikatselu: siirretty " + siirretty + " ovea sarjaan " + kohde.get("nimi")
				+ " (koko nyt " + kohde.get("koko") + ") — ei vielä tallennettu";
		if(Boolean.TRUE.equals(kohde.get("ylisuuri"))){
			viesti += " — HUOM: ylittää kokorajan (" + kohde.get("maksimi") + ")";
		}
		return viesti;
	}

	//ESIKATSELUDATA-LOPPU

	/**
	 * Luo yhden esikatselusarjan alustavaksi sarjaksi ja poistaa sen
	 * esikatselusta. Muut esikatselusarjat jäävät ennalleen ja niitä voi
	 * edelleen muokata raahaamalla.
	 */
	@SuppressWarnings("unchecked")
	public static String luo_yksi_alustava_esikatselusta(Sarjoituksen_hallinta hallinta,
			List<HashMap<String, Object>> sarjat, String sarjan_nimi, String valittu_vuosi){
		if(sarjat == null || sarjan_nimi == null){
			return "Esikatselu puuttuu — paina ensin Esikatsele sarjajako";
		}
		HashMap<String, Object> valittu = null;
		for(HashMap<String, Object> sarja: sarjat){
			if(sarjan_nimi.equals(sarja.get("nimi"))){
				valittu = sarja;
				break;
			}
		}
		if(valittu == null){
			return "Sarjaa ei löytynyt esikatselusta — paina Esikatsele sarjajako uudelleen";
		}
		if(((List<HashMap<String, String>>) valittu.get("rivit")).size() == 0){
			return "Sarja " + sarjan_nimi + " on tyhjä — siitä ei luoda sarjaa";
		}
		List<HashMap<String, Object>> yksi = new Vector<HashMap<String, Object>>();
		yksi.add(valittu);
		String tulos = luo_alustavat_esikatselusta(hallinta, yksi, valittu_vuosi);
		sarjat.remove(valittu);
		return "Sarja " + sarjan_nimi + ": " + tulos;
	}

	/**
	 * Luo alustavat sarjat TÄSMÄLLEEN esikatselun mukaisesti (raahauksilla
	 * tehdyt muutokset mukaan lukien). Ei aja MySQL- eikä tuotantoonsiirtoa.
	 *
	 * Turvatarkistus: ovi sarjoitetaan vain jos se on yhä sarjoittamaton.
	 * Jos joku on sarjoittanut oven esikatselun jälkeen, se ohitetaan ja
	 * ohitettujen määrä kerrotaan paluuviestissä. Tyhjäksi raahatuista
	 * sarjoista ei luoda sarjaa.
	 */
	@SuppressWarnings("unchecked")
	public static String luo_alustavat_esikatselusta(Sarjoituksen_hallinta hallinta,
			List<HashMap<String, Object>> sarjat, String valittu_vuosi){
		if(sarjat == null || sarjat.size() == 0){
			return "Esikatselu puuttuu — paina ensin Esikatsele sarjajako";
		}
		//ovet tunnisteen mukaan
		HashMap<String, Ovi2> ovet = new HashMap<String, Ovi2>();
		for(Tietokantaolio oviolio: hallinta.getSisalto().get(TIETOKANTALUOKKA.OVI)){
			ovet.put(oviolio.getFormID(), (Ovi2) oviolio);
		}
		int luodut_sarjat = 0;
		double sarjoitetut_ovet = 0;
		int ohitetut_rivit = 0;
		for(HashMap<String, Object> sarja: sarjat){
			//kerätään sarjan ovet, jotka ovat yhä sarjoittamatta
			List<Ovi2> sarjan_ovet = new Vector<Ovi2>();
			for(HashMap<String, String> rivi: (List<HashMap<String, String>>) sarja.get("rivit")){
				Ovi2 ovi = ovet.get(rivi.get("oviid"));
				if(ovi == null || !onko_sarjoittamaton(ovi)){
					++ohitetut_rivit;
					continue;
				}
				sarjan_ovet.add(ovi);
			}
			if(sarjan_ovet.size() == 0){
				continue;
			}
			String nimi = ALUSTAVA_ETULIITE + (String) sarja.get("nimi");
			Tietokantaolio tilaussarja = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.TILAUSSARJA);
			tilaussarja.getDokumentin_kentat().get("nimi").setStringValue(nimi);
			//lukittua tuotantoviikkoa EI aseteta alustavalle sarjalle,
			//se siirretään lukituksi vahvistuksessa
			//nimen viikko on tuotantoviikko; vuosi päätellään nykyhetkestä
			String nimiviikko = viikko_nimesta(nimi);
			java.util.Calendar nyt = iso_kalenteri();
			aseta_kentta_jos_maaritelty(tilaussarja, "alustava_tuotantoviikko", nimiviikko);
			aseta_kentta_jos_maaritelty(tilaussarja, "alustava_tuotantovuosi",
					paattele_tuotantovuosi(nimiviikko, nyt.get(java.util.Calendar.YEAR), nyt.get(java.util.Calendar.WEEK_OF_YEAR)));
			tilaussarja.tallenna_kaikki_tiedot();
			hallinta.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA).add(tilaussarja);
			for(Ovi2 ovi: sarjan_ovet){
				ovi.getDokumentin_kentat().get("tilaussarjaid").setStringValue(tilaussarja.getFormID());
				ovi.tallenna_kaikki_tiedot();
				sarjoitetut_ovet += ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
			}
			++luodut_sarjat;
		}
		numeroi_alustavat_uudelleen(hallinta);
		hallinta.paivita_tilaussarjalista();
		hallinta.setNaytettavat_ovet(null);

		String viesti = "Alustava sarjoitus luotu esikatselun mukaan: " + (int) sarjoitetut_ovet
				+ " ovea " + luodut_sarjat + " sarjaan";
		if(ohitetut_rivit > 0){
			viesti += ". HUOM: " + ohitetut_rivit + " oviriviä ohitettiin, koska ne oli jo sarjoitettu esikatselun jälkeen";
		}
		return viesti;
	}

	/////////////////////////////////////////
	// LISTAUKSET KÄYTTÖLIITTYMÄÄ VARTEN
	/////////////////////////////////////////

	private static boolean on_alustava_nimi(String nimi){
		return nimi != null && nimi.trim().toLowerCase().startsWith(ALUSTAVA_ETULIITE.trim().toLowerCase());
	}

	//Ovimäärät sarjoittain (tilaussarjaid -> kpl) koko ovilistasta
	private static HashMap<String, Double> laske_sarjojen_koot(Sarjoituksen_hallinta hallinta){
		HashMap<String, Double> koot = new HashMap<String, Double>();
		for(Tietokantaolio oviolio: hallinta.getSisalto().get(TIETOKANTALUOKKA.OVI)){
			if(oviolio == null || oviolio.getDokumentin_kentat().get("tilaussarjaid") == null){
				continue;
			}
			String sarjaid = oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue();
			if(sarjaid == null){
				continue;
			}
			Double vanha = koot.get(sarjaid);
			if(vanha == null){
				vanha = 0.0;
			}
			koot.put(sarjaid, vanha + oviolio.getDokumentin_kentat().get("kpl").getDoubleValue());
		}
		return koot;
	}

	/**
	 * Kaikki ALUSTAVA-sarjat suoraan sarjadokumenteista (ei valikkolistan
	 * kautta), myös tyhjät. Jokainen rivi: id, nimi (ilman etuliitettä),
	 * koko, valinta ("nimi (n)|id" pudotusvalikkoa varten).
	 */
	public static List<HashMap<String, String>> hae_alustavat_sarjat(Sarjoituksen_hallinta hallinta){
		try{
			return hae_alustavat_sarjat_sisainen(hallinta);
		}
		catch(Throwable t){
			//listaus ei saa koskaan kaataa sivua
			System.out.println("Automaattisarjoitus.hae_alustavat_sarjat epäonnistui: " + t);
			t.printStackTrace();
			return new Vector<HashMap<String, String>>();
		}
	}

	private static List<HashMap<String, String>> hae_alustavat_sarjat_sisainen(Sarjoituksen_hallinta hallinta){
		List<HashMap<String, String>> tulos = new Vector<HashMap<String, String>>();
		HashMap<String, Double> koot = laske_sarjojen_koot(hallinta);
		for(Tietokantaolio tilaussarja: hallinta.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA)){
			String nimi = lue_kentta_jos_maaritelty(tilaussarja, "nimi");
			if(!on_alustava_nimi(nimi)){
				continue;
			}
			//tyhjennetyksi merkittyjä (purettu/yhdistetty) ei näytetä
			if("Kyllä".equals(lue_kentta_jos_maaritelty(tilaussarja, "tyhjennetty"))){
				continue;
			}
			Double koko = koot.get(tilaussarja.getFormID());
			int kpl = koko == null ? 0 : (int) koko.doubleValue();
			String lyhyt = nimi.trim().substring(ALUSTAVA_ETULIITE.trim().length()).trim();
			HashMap<String, String> rivi = new HashMap<String, String>();
			rivi.put("id", tilaussarja.getFormID());
			rivi.put("nimi", lyhyt);
			rivi.put("koko", Integer.toString(kpl));
			rivi.put("valinta", lyhyt + " (" + kpl + ")|" + tilaussarja.getFormID());
			tulos.add(rivi);
		}
		return tulos;
	}

	/**
	 * Mihin valitun viikon ovet on sarjoitettu. Jokainen rivi: nimi, koko,
	 * tila ("Alustava" / "Vahvistettu" / "SARJAA EI LÖYDY").
	 * "SARJAA EI LÖYDY" tarkoittaa, että ovilla on sarjan tunniste, mutta
	 * sivu ei saanut sitä sarjaa ladattua — näkyy tässä jotta ovet eivät
	 * koskaan ole näkymättömissä.
	 */
	public static List<HashMap<String, String>> hae_viikon_sarjat(Sarjoituksen_hallinta hallinta,
			String valittu_vuosi, String valittu_viikko){
		try{
			return hae_viikon_sarjat_sisainen(hallinta, valittu_vuosi, valittu_viikko);
		}
		catch(Throwable t){
			//listaus ei saa koskaan kaataa sivua
			System.out.println("Automaattisarjoitus.hae_viikon_sarjat epäonnistui: " + t);
			t.printStackTrace();
			List<HashMap<String, String>> virhe = new Vector<HashMap<String, String>>();
			HashMap<String, String> rivi = new HashMap<String, String>();
			rivi.put("nimi", "Listaus epäonnistui — paina Päivitä tiedot (" + t.getClass().getName() + ")");
			rivi.put("tila", "VIRHE");
			rivi.put("koko", "");
			virhe.add(rivi);
			return virhe;
		}
	}

	private static List<HashMap<String, String>> hae_viikon_sarjat_sisainen(Sarjoituksen_hallinta hallinta,
			String valittu_vuosi, String valittu_viikko){
		List<HashMap<String, String>> tulos = new Vector<HashMap<String, String>>();
		if(valittu_vuosi == null || valittu_viikko == null){
			return tulos;
		}
		//viikon ovet sarjoittain
		List<String> jarjestys = new Vector<String>();
		HashMap<String, Double> koot = new HashMap<String, Double>();
		for(Tietokantaolio oviolio: hallinta.getSisalto().get(TIETOKANTALUOKKA.OVI)){
			Ovi2 ovi = (Ovi2) oviolio;
			if(onko_sarjoittamaton(ovi)){
				continue;
			}
			if(!valittu_vuosi.equals(ovi.getDokumentin_kentat().get("toimitusvuosi").getStringValue())){
				continue;
			}
			if(!valittu_viikko.equals(ovi.getDokumentin_kentat().get("toimitusviikko").getStringValue())){
				continue;
			}
			String sarjaid = ovi.getDokumentin_kentat().get("tilaussarjaid").getStringValue();
			Double vanha = koot.get(sarjaid);
			if(vanha == null){
				vanha = 0.0;
				jarjestys.add(sarjaid);
			}
			koot.put(sarjaid, vanha + ovi.getDokumentin_kentat().get("kpl").getDoubleValue());
		}
		//sarjojen nimet
		HashMap<String, String> nimet = new HashMap<String, String>();
		for(Tietokantaolio tilaussarja: hallinta.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA)){
			nimet.put(tilaussarja.getFormID(), lue_kentta_jos_maaritelty(tilaussarja, "nimi"));
		}
		for(String sarjaid: jarjestys){
			HashMap<String, String> rivi = new HashMap<String, String>();
			String nimi = nimet.get(sarjaid);
			if(nimi == null){
				rivi.put("nimi", "Tunniste " + sarjaid);
				rivi.put("tila", "SARJAA EI LÖYDY");
			}
			else if(on_alustava_nimi(nimi)){
				rivi.put("nimi", nimi.trim().substring(ALUSTAVA_ETULIITE.trim().length()).trim());
				rivi.put("tila", "Alustava");
			}
			else{
				rivi.put("nimi", nimi);
				rivi.put("tila", "Vahvistettu");
			}
			rivi.put("koko", Integer.toString((int) koot.get(sarjaid).doubleValue()));
			tulos.add(rivi);
		}
		return tulos;
	}

	/////////////////////////////////////////
	// ALUSTAVA AJO — EI MYSQL/TUOTANTOONSIIRTOA
	/////////////////////////////////////////

	public static String automaattinen_viikkosarjoitus(Sarjoituksen_hallinta hallinta,
			String valittu_vuosi, String valittu_viikko){
		return automaattinen_viikkosarjoitus(hallinta, valittu_vuosi, valittu_viikko, "1");
	}

	public static String automaattinen_viikkosarjoitus(Sarjoituksen_hallinta hallinta,
			String valittu_vuosi, String valittu_viikko, String viikkoja_str){
		if(valittu_vuosi == null || "Kaikki".equals(valittu_vuosi)
				|| valittu_viikko == null || "Kaikki".equals(valittu_viikko)){
			return "Valitse ensin toimitusvuosi ja toimitusviikko suodattimista";
		}
		List<String[]> viikot = paaviikot(valittu_vuosi, valittu_viikko, viikkoja_str);
		List<String[]> taydennysviikot = taydennysviikot(valittu_vuosi, valittu_viikko, viikkoja_str);
		String vkteksti = viikkoteksti(viikot);

		List<Sarjasuunnitelma> suunnitelmat = suunnittele(hallinta, viikot, taydennysviikot);
		if(suunnitelmat.size() == 0){
			return "Ei sarjoittamattomia ovia viikoille " + vkteksti + "/" + valittu_vuosi;
		}

		double sarjoitetut_ovet = 0;
		List<String> ylisuuret = new Vector<String>();
		for(Sarjasuunnitelma s: suunnitelmat){
			//luodaan sarja
			Tietokantaolio tilaussarja = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.TILAUSSARJA);
			tilaussarja.getDokumentin_kentat().get("nimi").setStringValue(sarjan_nimi(s, vkteksti, valittu_vuosi));
			//HUOM: lukittua tuotantoviikkoa EI aseteta alustavalle sarjalle,
			//jotta sarja ei nouse Työlaput-sivulle ennen vahvistusta.
			//Viikko siirretään lukituksi vahvistuksessa.
			String[] tuotanto = tuotantoviikko(viikot.get(0)[0], viikot.get(0)[1]);
			aseta_kentta_jos_maaritelty(tilaussarja, "alustava_tuotantoviikko", tuotanto[1]);
			aseta_kentta_jos_maaritelty(tilaussarja, "alustava_tuotantovuosi", tuotanto[0]);
			tilaussarja.tallenna_kaikki_tiedot();
			hallinta.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA).add(tilaussarja);

			//osoitetaan ovet sarjaan
			for(Ovi2 ovi: s.ovet){
				ovi.getDokumentin_kentat().get("tilaussarjaid").setStringValue(tilaussarja.getFormID());
				ovi.tallenna_kaikki_tiedot();
			}
			sarjoitetut_ovet += s.koko;
			if(s.ylisuuri){
				ylisuuret.add(s.kuvaukset.toString());
			}
		}

		numeroi_alustavat_uudelleen(hallinta);
		hallinta.paivita_tilaussarjalista();
		hallinta.setNaytettavat_ovet(null);

		String yhteenveto = "Alustava sarjoitus valmis: " + (int) sarjoitetut_ovet + " ovea "
				+ suunnitelmat.size() + " sarjaan (vk " + vkteksti + "/" + valittu_vuosi + ")";
		if(ylisuuret.size() > 0){
			yhteenveto += ". HUOM: yksittäisiä ovirivejä joita ei voitu jakaa kokorajaan: " + ylisuuret;
		}
		return yhteenveto;
	}

	// Sarjoitustilat:
	//  "1"  = vain valittu viikko
	//  "1+" = valittu viikko + seuraavalta viikolta poimitaan vajaisiin
	//         sarjoihin täydellisesti sopivat ovet (sama tyyppi ja väri)
	//  "2"  = valittu viikko ja seuraava viikko yhtenä poolina
	private static List<String[]> paaviikot(String vuosi, String viikko, String tila){
		if(tila != null && "2".equals(tila.trim())){
			return muodosta_viikkolista(vuosi, viikko, 2);
		}
		return muodosta_viikkolista(vuosi, viikko, 1);
	}

	private static List<String[]> taydennysviikot(String vuosi, String viikko, String tila){
		if(tila != null && "1+".equals(tila.trim())){
			List<String[]> molemmat = muodosta_viikkolista(vuosi, viikko, 2);
			List<String[]> taydennys = new Vector<String[]>();
			if(molemmat.size() > 1){
				taydennys.add(molemmat.get(1));
			}
			return taydennys;
		}
		return new Vector<String[]>();
	}

	/////////////////////////////////////////
	// VAHVISTUS — AJAA SIIRROT, PERUUTTAMATON
	/////////////////////////////////////////

	/**
	 * Vahvistaa kerralla kaikki alustavat sarjat, joissa on ovia.
	 * Jokainen sarja vahvistetaan samalla toiminnolla kuin yksittäin
	 * (MySQL- ja tuotantoonsiirto, ALUSTAVA-etuliite pois, tuotantoviikko
	 * lukituksi). Peruuttamaton.
	 *
	 * Jos yhden sarjan vahvistus epäonnistuu, muut vahvistetaan silti ja
	 * epäonnistuneet luetellaan paluuviestissä. Tyhjät sarjat ohitetaan.
	 */
	public static String vahvista_kaikki_alustavat(Sarjoituksen_hallinta hallinta){
		List<HashMap<String, String>> alustavat = hae_alustavat_sarjat(hallinta);
		int vahvistettu = 0;
		int tyhjia = 0;
		double ovia = 0;
		List<String> epaonnistuneet = new Vector<String>();
		for(HashMap<String, String> sarja: alustavat){
			if("0".equals(sarja.get("koko"))){
				++tyhjia;
				continue;
			}
			try{
				ovia += vahvista_alustava_sarja(hallinta, sarja.get("id"));
				++vahvistettu;
			}
			catch(Throwable t){
				System.out.println("Automaattisarjoitus.vahvista_kaikki_alustavat: sarja "
						+ sarja.get("nimi") + " epäonnistui: " + t);
				t.printStackTrace();
				epaonnistuneet.add(sarja.get("nimi"));
			}
		}
		if(vahvistettu == 0 && epaonnistuneet.size() == 0){
			return "Ei vahvistettavia alustavia sarjoja";
		}
		String viesti = "Vahvistettu " + vahvistettu + " sarjaa, " + (int) ovia + " ovea siirretty tuotantoon";
		if(tyhjia > 0){
			viesti += ". Ohitettu " + tyhjia + " tyhjää sarjaa";
		}
		if(epaonnistuneet.size() > 0){
			viesti += ". HUOM: vahvistus epäonnistui sarjoille " + epaonnistuneet
					+ " — ne ovat yhä alustavina, katso palvelimen konsoli";
		}
		return viesti;
	}

	public static double vahvista_alustava_sarja(Sarjoituksen_hallinta hallinta, String tilaussarjaid){
		if(tilaussarjaid == null || "".equals(tilaussarjaid) || "Ei valittu".equals(tilaussarjaid)){
			return 0;
		}
		List<Ovi2> sarjan_ovet = new Vector<Ovi2>();
		double lkm = 0;
		for(Tietokantaolio oviolio: hallinta.getSisalto().get(TIETOKANTALUOKKA.OVI)){
			Ovi2 ovi = (Ovi2) oviolio;
			if(tilaussarjaid.equals(ovi.getDokumentin_kentat().get("tilaussarjaid").getStringValue())){
				sarjan_ovet.add(ovi);
				lkm += ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
			}
		}
		if(sarjan_ovet.size() > 0){
			MYSQL_siirtotiedosto.laheta_tiedot(sarjan_ovet);
			hallinta.siirra_tilaukset_tuotantoon(sarjan_ovet);
		}
		//poistetaan ALUSTAVA-etuliite ja siirretään alustava tuotantoviikko
		//lukituksi -> sarja nousee Työlaput-sivulle
		for(Tietokantaolio tilaussarja: hallinta.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA)){
			if(tilaussarjaid.equals(tilaussarja.getFormID())){
				String nimi = tilaussarja.getDokumentin_kentat().get("nimi").getStringValue();

				//viikko alustava-kentistä, tai nimestä jos kenttiä ei ole määritelty
				String viikko = lue_kentta_jos_maaritelty(tilaussarja, "alustava_tuotantoviikko");
				String vuosi = lue_kentta_jos_maaritelty(tilaussarja, "alustava_tuotantovuosi");
				if("".equals(viikko)){
					viikko = viikko_nimesta(nimi);
				}
				if("".equals(vuosi)){
					java.util.Calendar nyt = iso_kalenteri();
					vuosi = paattele_tuotantovuosi(viikko, nyt.get(java.util.Calendar.YEAR), nyt.get(java.util.Calendar.WEEK_OF_YEAR));
				}

				if(nimi.startsWith(ALUSTAVA_ETULIITE)){
					String uusi_nimi = nimi.substring(ALUSTAVA_ETULIITE.length());
					TietokantaKasittelyCustom.nimea_sarja_uudelleen(tilaussarjaid, uusi_nimi);
					tilaussarja.getDokumentin_kentat().get("nimi").setStringValue(uusi_nimi);
				}
				if(!"".equals(viikko)){
					tilaussarja.getDokumentin_kentat().get("lukittu_tuotantoviikko").setStringValue(viikko);
					tilaussarja.getDokumentin_kentat().get("lukittu_tuotantovuosi").setStringValue(vuosi);
					tilaussarja.tallenna_kaikki_tiedot();
				}
				break;
			}
		}
		hallinta.paivita_tilaussarjalista();
		hallinta.setNaytettavat_ovet(null);
		return lkm;
	}

	/////////////////////////////////////////
	// MANUAALISARJOITUS: VIIKKO LUKITUKSI HETI
	/////////////////////////////////////////

	//Kutsutaan, kun ovia sarjoitetaan valmiiseen (ei alustavaan) sarjaan.
	//Jos sarjalla ei viela ole lukittua tuotantoviikkoa, viikko otetaan
	//sarjan nimesta ("hdf 49 sarja 1" -> 49) ja lukitaan. Silloin sarja
	//nakyy Tyolaput_viikko-sivulla heti oikealla viikolla, eika
	//kuormituksen "Siirra viikon tilaukset tuotantoon" -nappia tarvita
	//sita varten. Jo lukittua viikkoa ei muuteta (kuormituksessa tehty
	//viikkosiirto sailyy). Alustavat sarjat ohitetaan: ne lukitaan
	//vahvistuksessa (vahvista_alustava_sarja).
	//Palauttaa lukitun viikon muodossa "49/2026", tai "" jos ei lukittu.
	public static String lukitse_viikko_nimesta(List<Tietokantaolio> tilaussarjat, String tilaussarjaid){
		if(tilaussarjat == null || tilaussarjaid == null || "".equals(tilaussarjaid)){
			return "";
		}
		try{
			for(Tietokantaolio tilaussarja: tilaussarjat){
				if(!tilaussarjaid.equals(tilaussarja.getFormID())){
					continue;
				}
				String nimi = lue_kentta_jos_maaritelty(tilaussarja, "nimi").trim();
				if(nimi.toUpperCase().startsWith(ALUSTAVA_ETULIITE.trim())
						|| !"".equals(lue_kentta_jos_maaritelty(tilaussarja, "alustava_tuotantoviikko"))){
					return "";
				}
				if(!"".equals(lue_kentta_jos_maaritelty(tilaussarja, "lukittu_tuotantoviikko").trim())){
					return "";
				}
				String viikko = viikko_nimesta(nimi);
				if("".equals(viikko)){
					return "";
				}
				java.util.Calendar nyt = iso_kalenteri();
				String vuosi = paattele_tuotantovuosi(viikko, nyt.get(java.util.Calendar.YEAR),
						nyt.get(java.util.Calendar.WEEK_OF_YEAR));
				tilaussarja.getDokumentin_kentat().get("lukittu_tuotantoviikko").setStringValue(viikko);
				tilaussarja.getDokumentin_kentat().get("lukittu_tuotantovuosi").setStringValue(vuosi);
				tilaussarja.tallenna_kaikki_tiedot();
				return viikko + "/" + vuosi;
			}
		}
		catch(Throwable t){
			//lukitus ei saa kaataa sarjoitusta
			System.out.println("Automaattisarjoitus.lukitse_viikko_nimesta: " + t);
			t.printStackTrace();
		}
		return "";
	}

	/////////////////////////////////////////
	// YHDISTÄMINEN — VAIN ALUSTAVILLE SARJOILLE
	/////////////////////////////////////////

	//Asettaa kentän arvon vain jos kenttä on määritelty ORM-luokassa.
	//Näin koodi ei kaadu, vaikka alustava_tuotantoviikko-kenttiä ei ole
	//lisätty Tilaussarja-luokkaan — viikko luetaan silloin vahvistuksessa
	//sarjan nimestä.
	private static void aseta_kentta_jos_maaritelty(Tietokantaolio olio, String kentta, String arvo){
		try{
			if(olio.getDokumentin_kentat().get(kentta) != null){
				olio.getDokumentin_kentat().get(kentta).setStringValue(arvo);
			}
			else{
				System.out.println("Automaattisarjoitus: kenttää '" + kentta
						+ "' ei ole määritelty ORM-luokassa, arvo jätetty asettamatta");
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}

	//Lukee kentän arvon, tai palauttaa "" jos kenttää ei ole määritelty
	private static String lue_kentta_jos_maaritelty(Tietokantaolio olio, String kentta){
		try{
			if(olio.getDokumentin_kentat().get(kentta) != null){
				String arvo = olio.getDokumentin_kentat().get(kentta).getStringValue();
				if(arvo != null){
					return arvo;
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return "";
	}

	//Poimii viikon sarjan nimestä muotoa "ALUSTAVA hdf 49 sarja 1" /
	//"hdf 49 sarja 1" — toinen sana on viikko. Palauttaa "" jos ei löydy.
	private static String viikko_nimesta(String nimi){
		try{
			String n = nimi;
			if(n.startsWith(ALUSTAVA_ETULIITE)){
				n = n.substring(ALUSTAVA_ETULIITE.length());
			}
			//viikko on nimen ensimmäinen numeerinen sana
			//("hdf 50 sarja 1", "poa vienti 50 sarja 2")
			String[] osat = n.trim().split(" ");
			for(int i = 1; i < osat.length; ++i){
				try{
					Integer.parseInt(osat[i].trim());
					return osat[i].trim();
				}
				catch(NumberFormatException nfe){
					//ei numero, jatketaan
				}
			}
		}
		catch(Exception e){
			//nimi ei ollut odotetussa muodossa
		}
		return "";
	}

	//Palauttaa tilaussarjan nimen, tai null jos sarjaa ei löydy
	private static String hae_sarjan_nimi_idlla(Sarjoituksen_hallinta hallinta, String tilaussarjaid){
		for(Tietokantaolio tilaussarja: hallinta.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA)){
			if(tilaussarjaid.equals(tilaussarja.getFormID())){
				return tilaussarja.getDokumentin_kentat().get("nimi").getStringValue();
			}
		}
		return null;
	}

	/**
	 * Yhdistää kaksi ALUSTAVAA sarjaa: lähdesarjan ovet siirretään
	 * kohdesarjaan ja tyhjentynyt lähdesarja merkitään tyhjennetyksi.
	 * Käytetään automaattisarjoituksen jälkeen esim. jaetun ylisuuren
	 * tilauksen osien tai kahden vajaan sarjan yhdistämiseen käsin.
	 *
	 * Sallitaan vain alustaville sarjoille: vahvistetun sarjan
	 * yhdistäminen ohittaisi MySQL- ja tuotantoonsiirrot.
	 * Kokorajaa ei estetä (käyttäjä päättää), mutta ylitys kerrotaan
	 * paluuviestissä.
	 */
	public static String yhdista_alustavat_sarjat(Sarjoituksen_hallinta hallinta,
			String lahde_id, String kohde_id){
		if(lahde_id == null || "".equals(lahde_id) || "Ei valittu".equals(lahde_id) || "null".equals(lahde_id)){
			return "Valitse ensin yhdistettävä sarja Tilaussarja-suodattimesta";
		}
		if(kohde_id == null || "".equals(kohde_id) || "Ei valittu".equals(kohde_id) || "null".equals(kohde_id)){
			return "Valitse kohdesarja sarjoituskohde-valikosta";
		}
		if(lahde_id.equals(kohde_id)){
			return "Lähde- ja kohdesarja ovat sama sarja";
		}
		String lahde_nimi = hae_sarjan_nimi_idlla(hallinta, lahde_id);
		String kohde_nimi = hae_sarjan_nimi_idlla(hallinta, kohde_id);
		if(lahde_nimi == null || kohde_nimi == null){
			return "Sarjaa ei löytynyt";
		}
		if(!lahde_nimi.startsWith(ALUSTAVA_ETULIITE) || !kohde_nimi.startsWith(ALUSTAVA_ETULIITE)){
			return "Yhdistäminen on sallittu vain ALUSTAVA-sarjoille (vahvistetut sarjat yhdistetään valitsemalla ovet käsin)";
		}

		//siirretään ovet ja lasketaan kohdesarjan uusi koko
		double siirretty = 0;
		double kohteen_koko = 0;
		String sarjatyyppi = null;
		for(Tietokantaolio oviolio: hallinta.getSisalto().get(TIETOKANTALUOKKA.OVI)){
			Ovi2 ovi = (Ovi2) oviolio;
			String oven_sarja = ovi.getDokumentin_kentat().get("tilaussarjaid").getStringValue();
			if(lahde_id.equals(oven_sarja)){
				ovi.getDokumentin_kentat().get("tilaussarjaid").setStringValue(kohde_id);
				ovi.tallenna_kaikki_tiedot();
				siirretty += ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
				kohteen_koko += ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
				if(sarjatyyppi == null){
					sarjatyyppi = paattele_sarjatyyppi(ovi);
				}
			}
			else if(kohde_id.equals(oven_sarja)){
				kohteen_koko += ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
			}
		}
		if(siirretty == 0){
			return "Yhdistettävässä sarjassa ei ollut ovia";
		}

		//merkitään tyhjentynyt lähdesarja tyhjennetyksi
		for(Tietokantaolio tilaussarja: hallinta.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA)){
			if(lahde_id.equals(tilaussarja.getFormID())){
				tilaussarja.getDokumentin_kentat().get("tyhjennetty").setStringValue("Kyllä");
				tilaussarja.tallenna_kaikki_tiedot();
				break;
			}
		}

		numeroi_alustavat_uudelleen(hallinta);
		hallinta.paivita_tilaussarjalista();
		hallinta.setNaytettavat_ovet(null);
		kohde_nimi = hae_sarjan_nimi_idlla(hallinta, kohde_id);

		String viesti = "Yhdistetty " + (int) siirretty + " ovea sarjaan "
				+ kohde_nimi + ", koko nyt " + (int) kohteen_koko + " ovea";
		if(sarjatyyppi != null && kohteen_koko > sarjan_maksimikoko(sarjatyyppi)){
			viesti += " — HUOM: ylittää sarjatyypin kokorajan (" + sarjan_maksimikoko(sarjatyyppi) + ")";
		}
		return viesti;
	}

	/////////////////////////////////////////
	// VALITTUJEN OVIEN LISÄYS SUORAAN SARJAAN
	/////////////////////////////////////////

	/**
	 * Lisää ovilistalta valitut (valittu = "Kyllä") ovet suoraan sarjaan
	 * ilman esikatselua — muutaman yli jääneen rivin käsittelyyn.
	 *
	 * - Kohde ALUSTAVA-sarja: ovet vain osoitetaan sarjaan, siirrot
	 *   ajetaan vasta sarjan vahvistuksessa.
	 * - Kohde vahvistettu sarja: käytetään samaa toimintoa kuin
	 *   sarjoitussivun "Sijoita valitut ovet olemassaolevaan sarjaan",
	 *   eli MySQL- ja tuotantoonsiirto ajetaan heti.
	 */
	public static String lisaa_valitut_sarjaan(Sarjoituksen_hallinta hallinta, String kohde_id){
		if(kohde_id == null || "".equals(kohde_id) || "Ei valittu".equals(kohde_id) || "null".equals(kohde_id)){
			return "Valitse ensin kohdesarja";
		}
		String kohde_nimi = hae_sarjan_nimi_idlla(hallinta, kohde_id);
		if(kohde_nimi == null){
			return "Kohdesarjaa ei löytynyt — paina Päivitä tiedot ja yritä uudelleen";
		}
		List<Tietokantaolio> naytettavat = hallinta.getNaytettavat_ovet();
		int valittuja = 0;
		for(Tietokantaolio ovi: naytettavat){
			if("Kyllä".equals(ovi.getDokumentin_kentat().get("valittu").getStringValue())){
				++valittuja;
			}
		}
		if(valittuja == 0){
			return "Valitse ensin lisättävät ovet listalta";
		}

		if(on_alustava_nimi(kohde_nimi)){
			//alustava sarja: ei siirtoja, ne ajetaan vahvistuksessa
			double lkm = 0;
			for(Tietokantaolio ovi: naytettavat){
				if("Kyllä".equals(ovi.getDokumentin_kentat().get("valittu").getStringValue())){
					ovi.getDokumentin_kentat().get("tilaussarjaid").setStringValue(kohde_id);
					ovi.tallenna_kaikki_tiedot();
					ovi.getDokumentin_kentat().get("valittu").setStringValue("");
					lkm += ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
				}
			}
			hallinta.paivita_tilaussarjalista();
			hallinta.setNaytettavat_ovet(null);
			return "Lisätty " + (int) lkm + " ovea alustavaan sarjaan "
					+ kohde_nimi.trim().substring(ALUSTAVA_ETULIITE.trim().length()).trim()
					+ " (siirrot ajetaan sarjan vahvistuksessa)";
		}

		//vahvistettu sarja: sama toiminto kuin sarjoitussivulla, siirrot heti
		double lkm = hallinta.sarjoita_valitut_ovet(kohde_id);
		hallinta.paivita_tilaussarjalista();
		hallinta.setNaytettavat_ovet(null);
		return "Lisätty " + (int) lkm + " ovea sarjaan " + kohde_nimi
				+ " — MySQL- ja tuotantoonsiirto ajettu";
	}

	/////////////////////////////////////////
	// ALUSTAVAT SARJAT OVINEEN + OVIEN RAAHAUS SARJASTA TOISEEN
	/////////////////////////////////////////

	/**
	 * Alustavat sarjat ovineen raahausnäkymää varten. Jokainen sarja:
	 *   id, nimi, koko, maksimi, tayttoprosentti, ylisuuri,
	 *   rivit (lista ovirivejä: oviid, tilausnumero, rivi, asiakas,
	 *   vari, rakenne, viikko, kpl)
	 * Ei koskaan kaada sivua: virhe kirjataan konsoliin ja palautetaan
	 * tyhjä lista.
	 */
	public static List<HashMap<String, Object>> hae_alustavat_sarjat_ovineen(Sarjoituksen_hallinta hallinta){
		List<HashMap<String, Object>> tulos = new Vector<HashMap<String, Object>>();
		try{
			//ovet sarjoittain
			HashMap<String, List<Ovi2>> ovet_sarjoittain = new HashMap<String, List<Ovi2>>();
			for(Tietokantaolio oviolio: hallinta.getSisalto().get(TIETOKANTALUOKKA.OVI)){
				Ovi2 ovi = (Ovi2) oviolio;
				if(onko_sarjoittamaton(ovi)){
					continue;
				}
				String sarjaid = ovi.getDokumentin_kentat().get("tilaussarjaid").getStringValue();
				List<Ovi2> lista = ovet_sarjoittain.get(sarjaid);
				if(lista == null){
					lista = new Vector<Ovi2>();
					ovet_sarjoittain.put(sarjaid, lista);
				}
				lista.add(ovi);
			}
			for(Tietokantaolio tilaussarja: hallinta.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA)){
				String nimi = lue_kentta_jos_maaritelty(tilaussarja, "nimi");
				if(!on_alustava_nimi(nimi)){
					continue;
				}
				List<Ovi2> sarjan_ovet = ovet_sarjoittain.get(tilaussarja.getFormID());
				if(sarjan_ovet == null){
					sarjan_ovet = new Vector<Ovi2>();
				}
				//tyhjennetyksi merkitty JA tyhjä sarja jätetään pois
				//(purettu tai yhdistetty); jos siihen on raahattu ovia
				//takaisin, se näytetään
				if(sarjan_ovet.size() == 0
						&& "Kyllä".equals(lue_kentta_jos_maaritelty(tilaussarja, "tyhjennetty"))){
					continue;
				}
				double koko = nipun_koko(sarjan_ovet);
				int maksimi = 25;
				if(sarjan_ovet.size() > 0){
					maksimi = sarjan_maksimikoko(paattele_sarjatyyppi(sarjan_ovet.get(0)));
				}
				int prosentti = maksimi > 0 ? (int) Math.round(koko * 100.0 / maksimi) : 0;
				if(prosentti > 100){
					prosentti = 100;
				}
				HashMap<String, Object> sarja = new HashMap<String, Object>();
				sarja.put("id", tilaussarja.getFormID());
				sarja.put("nimi", nimi.trim().substring(ALUSTAVA_ETULIITE.trim().length()).trim());
				sarja.put("koko", Integer.valueOf((int) koko));
				sarja.put("maksimi", Integer.valueOf(maksimi));
				sarja.put("tayttoprosentti", Integer.valueOf(prosentti));
				sarja.put("ylisuuri", Boolean.valueOf(koko > maksimi));

				List<HashMap<String, String>> rivit = new Vector<HashMap<String, String>>();
				for(Ovi2 ovi: sarjan_ovet){
					HashMap<String, String> rivi = new HashMap<String, String>();
					rivi.put("oviid", ovi.getFormID());
					rivi.put("tilausnumero", ovi.getDokumentin_kentat().get("tilausnumero").getStringValue());
					String rivinro = "";
					try{
						rivinro = Integer.toString((int) ovi.getDokumentin_kentat().get("nro").getDoubleValue());
					}
					catch(Exception e){
						//rivinumeroa ei saatavilla
					}
					rivi.put("rivi", rivinro);
					String asiakas = "";
					try{
						asiakas = ovi.getDokumentin_kentat().get("jmasiakkaan_nimi").getStringValue();
					}
					catch(Exception e){
						//asiakasnimeä ei saatavilla
					}
					rivi.put("asiakas", asiakas == null ? "" : asiakas);
					rivi.put("vari", hae_varin_nimi(ovi));
					rivi.put("rakenne", hae_rakenne(ovi));
					rivi.put("viikko", ovi.getDokumentin_kentat().get("toimitusviikko").getStringValue());
					rivi.put("kpl", Integer.toString((int) ovi.getDokumentin_kentat().get("kpl").getDoubleValue()));
					rivit.add(rivi);
				}
				sarja.put("rivit", rivit);
				tulos.add(sarja);
			}
		}
		catch(Throwable t){
			System.out.println("Automaattisarjoitus.hae_alustavat_sarjat_ovineen epäonnistui: " + t);
			t.printStackTrace();
		}
		return tulos;
	}

	/**
	 * Siirtää ovirivin alustavasta sarjasta toiseen alustavaan sarjaan
	 * (raahaus käyttöliittymässä). Siirtoja ei ajeta — ne ajetaan vasta
	 * sarjan vahvistuksessa.
	 *
	 * koko_tilaus = true siirtää samalla kaikki lähdesarjan ovirivit,
	 * joilla on sama tilausnumero (Shift-näppäin raahatessa).
	 *
	 * Sallitaan vain alustavien sarjojen välillä. Kokorajaa ei estetä,
	 * mutta ylityksestä kerrotaan paluuviestissä.
	 */
	public static String siirra_ovi_alustavien_valilla(Sarjoituksen_hallinta hallinta,
			String oviid, String kohde_id, boolean koko_tilaus){
		try{
			if(oviid == null || "".equals(oviid) || kohde_id == null || "".equals(kohde_id)){
				return "Siirto epäonnistui: ovi tai kohdesarja puuttuu";
			}
			//etsitään raahattu ovi
			Ovi2 raahattu = null;
			for(Tietokantaolio oviolio: hallinta.getSisalto().get(TIETOKANTALUOKKA.OVI)){
				if(oviid.equals(oviolio.getFormID())){
					raahattu = (Ovi2) oviolio;
					break;
				}
			}
			if(raahattu == null){
				return "Ovea ei löytynyt — paina Päivitä tiedot ja yritä uudelleen";
			}
			String lahde_id = raahattu.getDokumentin_kentat().get("tilaussarjaid").getStringValue();
			if(kohde_id.equals(lahde_id)){
				return "Ovi on jo tässä sarjassa";
			}
			String lahde_nimi = lahde_id == null ? null : hae_sarjan_nimi_idlla(hallinta, lahde_id);
			String kohde_nimi = hae_sarjan_nimi_idlla(hallinta, kohde_id);
			if(kohde_nimi == null){
				return "Kohdesarjaa ei löytynyt — paina Päivitä tiedot ja yritä uudelleen";
			}
			if(!on_alustava_nimi(lahde_nimi) || !on_alustava_nimi(kohde_nimi)){
				return "Ovia voi raahata vain alustavien sarjojen välillä";
			}

			//siirrettävät ovet: raahattu rivi tai koko tilaus lähdesarjasta
			List<Ovi2> siirrettavat = new Vector<Ovi2>();
			if(koko_tilaus){
				String tilausnumero = raahattu.getDokumentin_kentat().get("tilausnumero").getStringValue();
				for(Tietokantaolio oviolio: hallinta.getSisalto().get(TIETOKANTALUOKKA.OVI)){
					Ovi2 ovi = (Ovi2) oviolio;
					if(lahde_id.equals(ovi.getDokumentin_kentat().get("tilaussarjaid").getStringValue())
							&& tilausnumero.equals(ovi.getDokumentin_kentat().get("tilausnumero").getStringValue())){
						siirrettavat.add(ovi);
					}
				}
			}
			else{
				siirrettavat.add(raahattu);
			}

			double siirretty = 0;
			for(Ovi2 ovi: siirrettavat){
				ovi.getDokumentin_kentat().get("tilaussarjaid").setStringValue(kohde_id);
				ovi.tallenna_kaikki_tiedot();
				siirretty += ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
			}

			//kohdesarjan uusi koko
			double kohteen_koko = 0;
			for(Tietokantaolio oviolio: hallinta.getSisalto().get(TIETOKANTALUOKKA.OVI)){
				if(kohde_id.equals(oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue())){
					kohteen_koko += oviolio.getDokumentin_kentat().get("kpl").getDoubleValue();
				}
			}

			numeroi_alustavat_uudelleen(hallinta);
			hallinta.paivita_tilaussarjalista();
			kohde_nimi = hae_sarjan_nimi_idlla(hallinta, kohde_id);
			hallinta.setNaytettavat_ovet(null);

			String kohde_lyhyt = kohde_nimi.trim().substring(ALUSTAVA_ETULIITE.trim().length()).trim();
			String viesti = "Siirretty " + (int) siirretty + " ovea sarjaan " + kohde_lyhyt
					+ " (koko nyt " + (int) kohteen_koko + ")";
			int maksimi = sarjan_maksimikoko(paattele_sarjatyyppi(raahattu));
			if(kohteen_koko > maksimi){
				viesti += " — HUOM: ylittää kokorajan (" + maksimi + ")";
			}
			return viesti;
		}
		catch(Throwable t){
			System.out.println("Automaattisarjoitus.siirra_ovi_alustavien_valilla epäonnistui: " + t);
			t.printStackTrace();
			return "Siirto epäonnistui (" + t.getClass().getName() + ") — paina Päivitä tiedot";
		}
	}

	/////////////////////////////////////////
	// NUMEROINTI UUDELLEEN JA KÄSIN NIMEÄMINEN
	/////////////////////////////////////////

	/**
	 * Numeroi ALUSTAVAT sarjat juoksevasti ilman aukkoja, kun sarjoja on
	 * yhdistetty, purettu tai raahattu tyhjiksi. Esim. hdf 2 sarja 2, 5, 8
	 * -> hdf 2 sarja 2, 3, 4. Numerointi alkaa saman tyypin ja viikon
	 * suurimman VAHVISTETUN sarjan numerosta + 1 (vahvistettuja ei koskaan
	 * nimetä uudelleen, koska nimi on jo MySQL:ssä ja työlapuilla).
	 * Järjestys säilyy (pienin numero ensin). Tyhjät ja tyhjennetyt
	 * sarjat eivät saa numeroa. Palauttaa uudelleennimettyjen määrän.
	 */
	public static int numeroi_alustavat_uudelleen(Sarjoituksen_hallinta hallinta){
		int muutettu = 0;
		try{
			HashMap<String, Double> koot = laske_sarjojen_koot(hallinta);
			HashMap<String, Integer> vahvistetut_max = new HashMap<String, Integer>();
			HashMap<String, List<Object[]>> alustavat = new HashMap<String, List<Object[]>>();
			for(Tietokantaolio tilaussarja: hallinta.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA)){
				Double koko = koot.get(tilaussarja.getFormID());
				if(koko == null || koko.doubleValue() <= 0){
					continue;
				}
				if("Kyllä".equals(lue_kentta_jos_maaritelty(tilaussarja, "tyhjennetty"))){
					continue;
				}
				String nimi = lue_kentta_jos_maaritelty(tilaussarja, "nimi");
				String[] osat = jasenna_sarjan_nimi(nimi);
				if(osat == null){
					continue;
				}
				int numero = Integer.parseInt(osat[1]);
				if(on_alustava_nimi(nimi)){
					List<Object[]> lista = alustavat.get(osat[0]);
					if(lista == null){
						lista = new Vector<Object[]>();
						alustavat.put(osat[0], lista);
					}
					lista.add(new Object[]{ Integer.valueOf(numero), tilaussarja });
				}
				else{
					Integer vanha = vahvistetut_max.get(osat[0]);
					if(vanha == null || numero > vanha.intValue()){
						vahvistetut_max.put(osat[0], Integer.valueOf(numero));
					}
				}
			}
			for(String avain: alustavat.keySet()){
				List<Object[]> lista = alustavat.get(avain);
				Collections.sort(lista, new java.util.Comparator<Object[]>(){
					public int compare(Object[] a, Object[] b){
						return ((Integer) a[0]).compareTo((Integer) b[0]);
					}
				});
				Integer alku = vahvistetut_max.get(avain);
				int seuraava = (alku == null ? 0 : alku.intValue()) + 1;
				for(Object[] pari: lista){
					int vanha = ((Integer) pari[0]).intValue();
					if(vanha != seuraava){
						Tietokantaolio tilaussarja = (Tietokantaolio) pari[1];
						String nimi = lue_kentta_jos_maaritelty(tilaussarja, "nimi");
						String uusi = vaihda_sarjanumero(nimi, seuraava);
						if(uusi != null && !uusi.equals(nimi)){
							tilaussarja.getDokumentin_kentat().get("nimi").setStringValue(uusi);
							tilaussarja.tallenna_kaikki_tiedot();
							++muutettu;
						}
					}
					++seuraava;
				}
			}
		}
		catch(Throwable t){
			System.out.println("Automaattisarjoitus.numeroi_alustavat_uudelleen epäonnistui: " + t);
			t.printStackTrace();
		}
		return muutettu;
	}

	// "ALUSTAVA hdf 2 sarja 8" + 3 -> "ALUSTAVA hdf 2 sarja 3"
	// (mahdollinen loppuosa kuten " erä 1" säilyy)
	private static String vaihda_sarjanumero(String nimi, int numero){
		if(nimi == null){
			return null;
		}
		java.util.regex.Matcher m = java.util.regex.Pattern
				.compile("^(.*\\s[sS][aA][rR][jJ][aA]\\s+)(\\d+)(\\D.*)?$").matcher(nimi);
		if(!m.matches()){
			return null;
		}
		return m.group(1) + numero + (m.group(3) == null ? "" : m.group(3));
	}

	/**
	 * Nimeää ALUSTAVAN sarjan käsin. ALUSTAVA-etuliite lisätään
	 * automaattisesti (se poistuu vahvistuksessa). Saman nimistä sarjaa
	 * ei sallita. Huom: jos nimi on muotoa "hdf 2 sarja 5", se osallistuu
	 * juoksevaan numerointiin kuten muutkin.
	 */
	public static String nimea_alustava_sarja(Sarjoituksen_hallinta hallinta, String tilaussarjaid, String uusi_nimi){
		if(tilaussarjaid == null || "".equals(tilaussarjaid)){
			return "Sarja puuttuu";
		}
		if(uusi_nimi == null || "".equals(uusi_nimi.trim())){
			return "Anna sarjalle nimi";
		}
		String nimi = uusi_nimi.trim().replaceAll("\\s+", " ");
		if(on_alustava_nimi(nimi)){
			nimi = nimi.substring(ALUSTAVA_ETULIITE.trim().length()).trim();
		}
		String taysi = ALUSTAVA_ETULIITE + nimi;
		Tietokantaolio kohde = null;
		for(Tietokantaolio tilaussarja: hallinta.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA)){
			String olemassa = lue_kentta_jos_maaritelty(tilaussarja, "nimi");
			if(tilaussarjaid.equals(tilaussarja.getFormID())){
				kohde = tilaussarja;
				continue;
			}
			if("Kyllä".equals(lue_kentta_jos_maaritelty(tilaussarja, "tyhjennetty"))){
				continue;
			}
			String vertailu = olemassa == null ? "" : olemassa.trim();
			if(on_alustava_nimi(vertailu)){
				vertailu = vertailu.substring(ALUSTAVA_ETULIITE.trim().length()).trim();
			}
			if(vertailu.equalsIgnoreCase(nimi)){
				return "Nimi " + nimi + " on jo käytössä toisella sarjalla";
			}
		}
		if(kohde == null){
			return "Sarjaa ei löytynyt — paina Päivitä tiedot";
		}
		if(!on_alustava_nimi(lue_kentta_jos_maaritelty(kohde, "nimi"))){
			return "Vain ALUSTAVA-sarjan voi nimetä tällä sivulla";
		}
		kohde.getDokumentin_kentat().get("nimi").setStringValue(taysi);
		kohde.tallenna_kaikki_tiedot();
		hallinta.paivita_tilaussarjalista();
		hallinta.setNaytettavat_ovet(null);
		return "Sarja nimetty: " + nimi;
	}

	/////////////////////////////////////////
	// PURKU — VAIN ALUSTAVILLE SARJOILLE
	/////////////////////////////////////////

	public static double pura_alustava_sarja(Sarjoituksen_hallinta hallinta, String tilaussarjaid){
		if(tilaussarjaid == null || "".equals(tilaussarjaid) || "Ei valittu".equals(tilaussarjaid)){
			return 0;
		}
		//varmistetaan että sarja on alustava — valmiita sarjoja ei pureta tällä
		boolean on_alustava = false;
		for(Tietokantaolio tilaussarja: hallinta.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA)){
			if(tilaussarjaid.equals(tilaussarja.getFormID())){
				String nimi = tilaussarja.getDokumentin_kentat().get("nimi").getStringValue();
				if(nimi.startsWith(ALUSTAVA_ETULIITE)){
					on_alustava = true;
				}
				break;
			}
		}
		if(!on_alustava){
			return -1;
		}
		double lkm = 0;
		for(Tietokantaolio oviolio: hallinta.getSisalto().get(TIETOKANTALUOKKA.OVI)){
			Ovi2 ovi = (Ovi2) oviolio;
			if(tilaussarjaid.equals(ovi.getDokumentin_kentat().get("tilaussarjaid").getStringValue())){
				//palautetaan samaan merkintätapaan jota muu järjestelmä käyttää
				ovi.getDokumentin_kentat().get("tilaussarjaid").setStringValue("Ei valittu");
				ovi.tallenna_kaikki_tiedot();
				lkm += ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
			}
		}
		numeroi_alustavat_uudelleen(hallinta);
		hallinta.paivita_tilaussarjalista();
		hallinta.setNaytettavat_ovet(null);
		return lkm;
	}
}