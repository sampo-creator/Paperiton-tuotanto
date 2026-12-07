package fi.edux;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import testipackage.Ovi2;
import testipackage.Oviluonti;
import testipackage.ENUMS.OVILUOKKA;
import testipackage.ENUMS.PARIOVITIETO;
import testipackage.ENUMS.RAKENNE;
import testipackage.ENUMS.TAYSLASINEN;
import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus.DB_Ovikohtaiset_piirtoasetukset;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus.DB_Ovimallikohtaiset_piirtoasetukset;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.edux.Piirrettavat_muodot.Piirrettava_muoto;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;

public class Alumiinlaskuri {

	public static HashMap<String, List<Alumiinilevy>> hae_alumiinit(Ovi2 ovi, boolean siirtotiedosto){
		HashMap<String, List<Alumiinilevy>> alumiinit = new HashMap<String, List<Alumiinilevy>>();
		alumiinit.put("kayntiovi", new Vector<Alumiinilevy>());
		alumiinit.put("levikeovi", new Vector<Alumiinilevy>());
		
		alumiinit.put("kayntiovi", hae_alumiinit(ovi, "kayntiovi", siirtotiedosto));
		if(PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto()) || PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())){
			alumiinit.put("levikeovi", hae_alumiinit(ovi, "levikeovi", siirtotiedosto));
		}
		return alumiinit;
	}
	
	private static List<Alumiinilevy> hae_alumiinit(Ovi2 ovi, String ovityyppi, boolean siirtotiedosto){
		
		double ovilehden_leveys = ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue();
		double ovilehden_korkeus = ovi.getDokumentin_kentat().get("ovilehden_korkeus").getDoubleValue();
		double runkopuun_pituus_vaakapuu = ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu").getDoubleValue();
		double runkopuun_leveys_vaakapuu = ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu").getDoubleValue();
		double runkopuun_leveys_jakopuu = ovi.getDokumentin_kentat().get("runkopuun_leveys_jakopuu").getDoubleValue();

		//		double runkopuun_leveys_pystypuu = ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu").getDoubleValue();
		double ovikorkeus = ovi.getDokumentin_kentat().get("ovikorkeus").getDoubleValue();
		double ovileveys = ovi.getDokumentin_kentat().get("ovileveys").getDoubleValue();
		double jakopuiden_lkm = ovi.getDokumentin_kentat().get("jakopuiden_lkm").getDoubleValue();
		double jakopuu = ovi.getDokumentin_kentat().get("jakopuu").getDoubleValue();
		String jakopuu_string = ovi.getDokumentin_kentat().get("jakopuu").getStringValue();
		double lasiaukkokorkeus = ovi.getDokumentin_kentat().get("lasiaukkokorkeus").getDoubleValue();
		boolean umpiovi = false;
		boolean umpiovi_saatojakopuulla = false;
		if(lasiaukkokorkeus < 0.1){
			umpiovi = true;
			lasiaukkokorkeus = (ovilehden_korkeus - 1*runkopuun_leveys_jakopuu - 2*runkopuun_leveys_vaakapuu)/2;
			if(jakopuu > 0){
				umpiovi_saatojakopuulla = true;
				lasiaukkokorkeus = ovilehden_korkeus - 1*runkopuun_leveys_vaakapuu - jakopuu;
			}
		}
		double kyntesyvyys = ovi.getDokumentin_kentat().get("kyntesyvyys").getDoubleValue();
		
		if("levikeovi".equals(ovityyppi)){
			ovilehden_leveys = ovi.getDokumentin_kentat().get("ovilehden_leveys_levikeovi").getDoubleValue() - kyntesyvyys;
			runkopuun_pituus_vaakapuu = ovi.getDokumentin_kentat().get("runkopuun_pituus_vaakapuu_levikeovi").getDoubleValue() - kyntesyvyys;
		}
		List<Alumiinilevy> alumiinit_kayntiovi = new Vector<Alumiinilevy>();
		
		double leveysvahennys_umpiosan_pelti = 0;
		double leveysvahennys_vaakapuitepelti = 0;
		double karmin_pystypellin_korkeusvahennys = 0;
		double karmin_vaakapellin_leveysvahennys1 = 0;
		double karmin_vaakapellin_leveysvahennys2 = 0;
		double pystypuitepellin_korkeus = 0;
		double pystykarmipellin_leveys = 0;
		double pystypuitepellin_leveys = 0;
		double vaakakarmipellin_korkeus1 = 0;
		double vaakakarmipellin_korkeus2 = 0;
		double vaakapuitepellin_korkeus = 0;
		double umpiosalevyn_korkeussaato = 0;
		double eristeen_leveyssaato = 0;
		double eristeen_korkeussaato = 0;
		double leveysvahennys_jakopuu_kytketty = 0;
		
		if(
				RAKENNE.SAVUNPOISTOLUUKKU.equals(ovi.getRakenne())
		){
			double leveyskorjaus = 0.0;
			leveysvahennys_vaakapuitepelti = 155-leveyskorjaus;
			pystypuitepellin_leveys = 100;
			leveysvahennys_umpiosan_pelti = 145-leveyskorjaus;
			karmin_pystypellin_korkeusvahennys = 56;
			karmin_vaakapellin_leveysvahennys1 = 1;
			pystypuitepellin_korkeus = ovilehden_korkeus;
			pystykarmipellin_leveys = 28;
			vaakakarmipellin_korkeus1 = 28;
			vaakapuitepellin_korkeus = 75;
			umpiosalevyn_korkeussaato = -5;
			eristeen_leveyssaato = -2-leveyskorjaus;
			eristeen_korkeussaato = -2;
		}
		
		if(
				RAKENNE.KYTKETTY.equals(ovi.getRakenne())
		){
			double leveyskorjaus = 0.0;
			leveysvahennys_vaakapuitepelti = 155-leveyskorjaus;
			pystypuitepellin_leveys = 100;
			leveysvahennys_umpiosan_pelti = 145-leveyskorjaus;
			karmin_pystypellin_korkeusvahennys = 56;
			karmin_vaakapellin_leveysvahennys1 = 1;
			pystypuitepellin_korkeus = ovilehden_korkeus;
			pystykarmipellin_leveys = 28;
			vaakakarmipellin_korkeus1 = 28;
			vaakapuitepellin_korkeus = 75;
			umpiosalevyn_korkeussaato = -5;
			eristeen_leveyssaato = -2-leveyskorjaus;
			eristeen_korkeussaato = -2;
		}
		
		
		if(
				RAKENNE.KAKSILEHTINEN_POA.equals(ovi.getRakenne())
		){
			leveysvahennys_vaakapuitepelti = -16;
			leveysvahennys_jakopuu_kytketty = 115;
			pystypuitepellin_leveys = 75;
			leveysvahennys_umpiosan_pelti = 117;
//			if(Oviluonti.on_lc_ovi(ovi)){
//
//				leveysvahennys_vaakapuitepelti = 205-3+1;
//				pystypuitepellin_leveys = 100;
//				leveysvahennys_umpiosan_pelti = 195;
//
//				String lukkorunko = ovi.getDokumenttiin_kuulumattomat_kentat().get(
//						"lukkorunko").getStringValue();
////				System.out.println("lukkorunko: " + lukkorunko);
//				if(lukkorunko.toLowerCase().contains("LC102".toLowerCase())){
//					leveysvahennys_vaakapuitepelti = 205-3+1+2;
//				}
//			}
			karmin_pystypellin_korkeusvahennys = 18;
			karmin_vaakapellin_leveysvahennys1 = -2;
			pystypuitepellin_korkeus = ovilehden_korkeus - 1;
			pystykarmipellin_leveys = 28;
			vaakakarmipellin_korkeus1 = 28;
			vaakapuitepellin_korkeus = 75;
			umpiosalevyn_korkeussaato = -5;
			eristeen_leveyssaato = -2;
			eristeen_korkeussaato = -2;
		}
		
		if(
				RAKENNE.POA_UA.equals(ovi.getRakenne())
		){
			leveysvahennys_vaakapuitepelti = 155;
			pystypuitepellin_leveys = 75;
			leveysvahennys_umpiosan_pelti = 145;
			if(Oviluonti.on_lc_ovi(ovi)){

				leveysvahennys_vaakapuitepelti = 205-3+1;
				pystypuitepellin_leveys = 100;
				leveysvahennys_umpiosan_pelti = 195;

				String lukkorunko = ovi.getDokumenttiin_kuulumattomat_kentat().get(
						"lukkorunko").getStringValue();
//				System.out.println("lukkorunko: " + lukkorunko);
				if(lukkorunko.toLowerCase().contains("LC102".toLowerCase())){
					leveysvahennys_vaakapuitepelti = 205-3+1+2;
				}
			}
			karmin_pystypellin_korkeusvahennys = 38;
			karmin_vaakapellin_leveysvahennys1 = 1;
			pystypuitepellin_korkeus = ovilehden_korkeus;
			pystykarmipellin_leveys = 28;
			vaakakarmipellin_korkeus1 = 28;
			vaakapuitepellin_korkeus = 75;
			umpiosalevyn_korkeussaato = -5;
			eristeen_leveyssaato = -2;
			eristeen_korkeussaato = -2;
		}
		if(
				RAKENNE.POA_SA.equals(ovi.getRakenne())
		){
			leveysvahennys_umpiosan_pelti = 173;
			leveysvahennys_vaakapuitepelti = 183;
			karmin_pystypellin_korkeusvahennys = 31;
			karmin_vaakapellin_leveysvahennys1 = 123 + 2;
			karmin_vaakapellin_leveysvahennys2 = 1;
			pystypuitepellin_korkeus = ovikorkeus - 109;
			pystykarmipellin_leveys = 62;
			pystypuitepellin_leveys = 71;
			vaakakarmipellin_korkeus1 = 62;
			vaakakarmipellin_korkeus2 = 30;
			vaakapuitepellin_korkeus = 71;
			umpiosalevyn_korkeussaato = -5;
			eristeen_leveyssaato = -2;
			eristeen_korkeussaato = -2;
		}
		
		double pellin_leveys_umpiosa = ovilehden_leveys - leveysvahennys_umpiosan_pelti;
		double pellin_pituus_vaakapuite = ovilehden_leveys - leveysvahennys_vaakapuitepelti;
		double pellin_pituus_jakopuu_kytketty = ovilehden_leveys - leveysvahennys_jakopuu_kytketty;
		double karmin_pystypellin_korkeus = ovikorkeus - karmin_pystypellin_korkeusvahennys;
		double karmin_vaakapellin_leveys_yla = ovileveys - karmin_vaakapellin_leveysvahennys1;
		double karmin_vaakapellin_leveys_ala = ovileveys - karmin_vaakapellin_leveysvahennys2;
		double eristeen_leveys = runkopuun_pituus_vaakapuu + eristeen_leveyssaato;
		//karmipellit
		alumiinit_kayntiovi.add(new Alumiinilevy(Alumiinilevy.KARMIN_PYSTYPELTI, pystykarmipellin_leveys, karmin_pystypellin_korkeus,2));
		alumiinit_kayntiovi.add(new Alumiinilevy(Alumiinilevy.KARMIN_VAAKAPELTI_YLA, karmin_vaakapellin_leveys_yla, vaakakarmipellin_korkeus1,1));
		if(RAKENNE.POA_SA.equals(ovi.getRakenne())){
			alumiinit_kayntiovi.add(new Alumiinilevy(Alumiinilevy.KARMIN_VAAKAPELTI_ALA, karmin_vaakapellin_leveys_ala, vaakakarmipellin_korkeus2,1));
		}
		
		//reunuspuitepellit
		alumiinit_kayntiovi.add(new Alumiinilevy(Alumiinilevy.RUNGON_PYSTYPELTI, pystypuitepellin_leveys, pystypuitepellin_korkeus,2));
		alumiinit_kayntiovi.add(new Alumiinilevy(Alumiinilevy.RUNGON_VAAKAPELTI, pellin_pituus_vaakapuite, vaakapuitepellin_korkeus,2));
			
		//jakopuupellit
		if(jakopuiden_lkm > 0){
			if(RAKENNE.KAKSILEHTINEN_POA.equals(ovi.getRakenne())){
				alumiinit_kayntiovi.add(new Alumiinilevy(Alumiinilevy.JAKOPUUN_PELTI, pellin_pituus_jakopuu_kytketty, vaakapuitepellin_korkeus,jakopuiden_lkm));
			}
			else{
				alumiinit_kayntiovi.add(new Alumiinilevy(Alumiinilevy.JAKOPUUN_PELTI, pellin_pituus_vaakapuite, vaakapuitepellin_korkeus,jakopuiden_lkm));
			}
		}
		
		//umpiosan pellit
		if(lasiaukkokorkeus > 0 && !TAYSLASINEN.KYLLA.equals(ovi.getTayslasinen())){
			double umpiosan_korkeus_4 = ovilehden_korkeus - lasiaukkokorkeus - 1*runkopuun_leveys_jakopuu - 2*runkopuun_leveys_vaakapuu + umpiosalevyn_korkeussaato;
			double eristeen_korkeus = ovilehden_korkeus - lasiaukkokorkeus - 1*runkopuun_leveys_jakopuu - 2*runkopuun_leveys_vaakapuu + eristeen_korkeussaato;

			if("ei jakopuuta".equals(jakopuu_string.toLowerCase().trim())){
				umpiosan_korkeus_4 = ovilehden_korkeus - 2*runkopuun_leveys_vaakapuu + umpiosalevyn_korkeussaato;
				eristeen_korkeus = ovilehden_korkeus - 2*runkopuun_leveys_vaakapuu + eristeen_korkeussaato;
			}
			
			if(umpiovi){
				if("ei jakopuuta".equals(jakopuu_string.toLowerCase().trim())){
					alumiinit_kayntiovi.add(new Alumiinilevy(Alumiinilevy.UMPIOSAN_PELTI, pellin_leveys_umpiosa, umpiosan_korkeus_4,1));
					alumiinit_kayntiovi.add(new Alumiinilevy(Alumiinilevy.ERISTE, eristeen_leveys, eristeen_korkeus,1));
				}
				else if(umpiovi_saatojakopuulla){
					double umpiosan_korkeus_2 = lasiaukkokorkeus + umpiosalevyn_korkeussaato;
					double eristeen_korkeus_2 = lasiaukkokorkeus + eristeen_korkeussaato;
					alumiinit_kayntiovi.add(new Alumiinilevy(Alumiinilevy.UMPIOSAN_PELTI, pellin_leveys_umpiosa, umpiosan_korkeus_4,1));
					alumiinit_kayntiovi.add(new Alumiinilevy(Alumiinilevy.ERISTE, eristeen_leveys, eristeen_korkeus,1));
					alumiinit_kayntiovi.add(new Alumiinilevy(Alumiinilevy.UMPIOSAN_PELTI, pellin_leveys_umpiosa, umpiosan_korkeus_2,1));
					alumiinit_kayntiovi.add(new Alumiinilevy(Alumiinilevy.ERISTE, eristeen_leveys, eristeen_korkeus_2,1));
				}
				else{
					alumiinit_kayntiovi.add(new Alumiinilevy(Alumiinilevy.UMPIOSAN_PELTI, pellin_leveys_umpiosa, umpiosan_korkeus_4,2));
					alumiinit_kayntiovi.add(new Alumiinilevy(Alumiinilevy.ERISTE, eristeen_leveys, eristeen_korkeus,2));
				}
			}
			else{
				alumiinit_kayntiovi.add(new Alumiinilevy(Alumiinilevy.UMPIOSAN_PELTI, pellin_leveys_umpiosa, umpiosan_korkeus_4,1));
				alumiinit_kayntiovi.add(new Alumiinilevy(Alumiinilevy.ERISTE, eristeen_leveys, eristeen_korkeus,1));
			}
		}
		return alumiinit_kayntiovi;
	}
	
}
