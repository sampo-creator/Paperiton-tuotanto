package fi.edux;

import java.util.HashMap;
import java.util.List;

import testipackage.Ovi2;
import testipackage.ENUMS.KATISYYS;
import testipackage.ENUMS.OVILUOKKA;
import testipackage.ENUMS.PARIOVITIETO;
import testipackage.ENUMS.RAKENNE;

/**
 * Alutec-siirtotiedoston rivi 1-lehtisille parvekeoville:
 * POA_UA, POA_SA, SAVUNPOISTOLUUKKU (ja KYTKETTY, jolle ei ole rakennekohtaisia sarakkeita).
 *
 * Logiikka on siirretty sellaisenaan vanhasta Liite_alutec_siirtotiedosto.tulosta()-metodista,
 * vain sarakeindeksit on korvattu vakioilla.
 */
public class Alutec_rivi_POA extends Alutec_rivi {

	public void tayta(Ovi2 ovi, String[] rivi, HashMap<String, List<Alumiinilevy>> alumiinit) {

		double jakopuiden_lkm = hae_jakopuiden_lkm(ovi);
		boolean on_pariovi = !PARIOVITIETO.EI_PARIOVI.equals(ovi.getPariovitieto());
		boolean on_levike_tai_tasajakoinen =
				PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())
				||
				PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto());

		// --- Tuotetyyppi ---
		//Tuotetyyppi: Kertoo, mikä tuote kyseessä.
		if(OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())){
			if(!on_pariovi){
				if(RAKENNE.POA_UA.equals(ovi.getRakenne())){
					rivi[TUOTETYYPPI] = "POA";
				}
				if(RAKENNE.POA_SA.equals(ovi.getRakenne())){
					rivi[TUOTETYYPPI] = "POA-SA";
				}
			}
			if(on_pariovi){
				if(RAKENNE.POA_UA.equals(ovi.getRakenne())){
					rivi[TUOTETYYPPI] = "POA PARIOVI";
				}
				if(RAKENNE.POA_SA.equals(ovi.getRakenne())){
					rivi[TUOTETYYPPI] = "POA-SA_PARI";
				}
			}
			if(RAKENNE.SAVUNPOISTOLUUKKU.equals(ovi.getRakenne())){
				rivi[TUOTETYYPPI] = "POA-1/SAVU";
			}
		}

		// --- Kätisyys ---
		if(!on_pariovi){
			if(KATISYYS.OIKEA.equals(ovi.getOvikatisyys())){
				rivi[KATISYYS_SARAKE] = "O";
			}
			if(KATISYYS.VASEN.equals(ovi.getOvikatisyys())){
				rivi[KATISYYS_SARAKE] = "V";
			}
		}
		if(on_pariovi){
			if(RAKENNE.POA_UA.equals(ovi.getRakenne())){
				if(KATISYYS.OIKEA.equals(ovi.getOvikatisyys())){
					rivi[KATISYYS_SARAKE] = "V";
				}
				if(KATISYYS.VASEN.equals(ovi.getOvikatisyys())){
					rivi[KATISYYS_SARAKE] = "O";
				}
			}
			if(RAKENNE.POA_SA.equals(ovi.getRakenne())){
				if(KATISYYS.OIKEA.equals(ovi.getOvikatisyys())){
					rivi[KATISYYS_SARAKE] = "O";
				}
				if(KATISYYS.VASEN.equals(ovi.getOvikatisyys())){
					rivi[KATISYYS_SARAKE] = "V";
				}
			}
		}
		if(RAKENNE.SAVUNPOISTOLUUKKU.equals(ovi.getRakenne())){
			rivi[KATISYYS_SARAKE] = "V";
		}

		// --- P-O Käyntikätisyys (vain pariovelle) ---
		if(on_pariovi){
			if(RAKENNE.POA_UA.equals(ovi.getRakenne())){
				if(KATISYYS.OIKEA.equals(ovi.getOvikatisyys())){
					rivi[PO_KAYNTIKAT] = "O";
				}
				if(KATISYYS.VASEN.equals(ovi.getOvikatisyys())){
					rivi[PO_KAYNTIKAT] = "V";
				}
			}
			if(RAKENNE.POA_SA.equals(ovi.getRakenne())){
				if(KATISYYS.OIKEA.equals(ovi.getOvikatisyys())){
					rivi[PO_KAYNTIKAT] = "V";
				}
				if(KATISYYS.VASEN.equals(ovi.getOvikatisyys())){
					rivi[PO_KAYNTIKAT] = "O";
				}
			}
		}

		// --- Umpiosan levyt 13-24 ---
		tayta_umpiosan_levyt(rivi, alumiinit);

		List<Alumiinilevy> kayntiovi = alumiinit.get("kayntiovi");
		List<Alumiinilevy> levikeovi = alumiinit.get("levikeovi");

		// --- POA_UA / SAVU: sarakkeet 25-34 ---
		if(
				RAKENNE.POA_UA.equals(ovi.getRakenne())
				||
				RAKENNE.SAVUNPOISTOLUUKKU.equals(ovi.getRakenne())
		){
			//Karmialumpystymm: 10790-profiili
			rivi[KARMIALUM_PYSTY_MM] = hae_alumiinimitta(kayntiovi, Alumiinilevy.KARMIN_PYSTYPELTI, true);
			//Karmialumpystykpl 2kpl x ovimäärä
			rivi[KARMIALUM_PYSTY_KPL] = Formatointi.format4(OVIKPLKERROIN * 2);
			//Karmialumvaakamm: 10790-profiili
			rivi[KARMIALUM_VAAKA_MM] = hae_alumiinimitta(kayntiovi, Alumiinilevy.KARMIN_VAAKAPELTI_YLA, false);
			//Karmialumvaakakpl 1kpl x ovimäärä (savunpoistoluukulle 2)
			rivi[KARMIALUM_VAAKA_KPL] = Formatointi.format4(OVIKPLKERROIN);
			if(RAKENNE.SAVUNPOISTOLUUKKU.equals(ovi.getRakenne())){
				rivi[KARMIALUM_VAAKA_KPL] = Formatointi.format4(OVIKPLKERROIN * 2);
			}
			//Puitealumpystymm: 15433- tai 15623-profiili
			rivi[PUITEALUM_PYSTY_MM] = hae_alumiinimitta(kayntiovi, Alumiinilevy.RUNGON_PYSTYPELTI, true);
			//Puitealumpystykpl 2kpl x ovimäärä, pariovelle tuplana
			double puite_pysty_kpl = OVIKPLKERROIN * 2;
			if(on_levike_tai_tasajakoinen){
				puite_pysty_kpl *= 2;
			}
			rivi[PUITEALUM_PYSTY_KPL] = Formatointi.format4(puite_pysty_kpl);
			//Puitealumvaaka1mm: 15433-profiili käyntiovi
			rivi[PUITEALUM_VAAKA1_MM] = hae_alumiinimitta(kayntiovi, Alumiinilevy.RUNGON_VAAKAPELTI, false);
			//Puitealumvaaka1kpl 2kpl x ovimäärä (+ jakopuut) käyntiovi
			rivi[PUITEALUM_VAAKA1_KPL] = Formatointi.format4(OVIKPLKERROIN * 2);
			if(jakopuiden_lkm > 0){
				rivi[PUITEALUM_VAAKA1_KPL] = Formatointi.format4(OVIKPLKERROIN * (2 + jakopuiden_lkm));
			}
			//Puitealumvaaka2mm: 15433-profiili, levikeovi
			rivi[PUITEALUM_VAAKA2_MM] = hae_alumiinimitta(levikeovi, Alumiinilevy.RUNGON_VAAKAPELTI, false);
			//Puitealumvaaka2kpl (+ jakopuut) levikeovi
			if(on_levike_tai_tasajakoinen){
				rivi[PUITEALUM_VAAKA2_KPL] = Formatointi.format4(OVIKPLKERROIN * 2);
				if(jakopuiden_lkm > 0){
					rivi[PUITEALUM_VAAKA2_KPL] = Formatointi.format4(OVIKPLKERROIN * (2 + jakopuiden_lkm));
				}
			}
		}

		// --- POA_SA: sarakkeet 66-77 ---
		if(RAKENNE.POA_SA.equals(ovi.getRakenne())){
			//SAKarmiAlumiiniPystymm: 19263-profiili
			rivi[SA_KARMI_PYSTY_MM] = hae_alumiinimitta(kayntiovi, Alumiinilevy.KARMIN_PYSTYPELTI, true);
			rivi[SA_KARMI_PYSTY_KPL] = Formatointi.format4(OVIKPLKERROIN * 2);
			//SAKarmiAlumiiniVaakamm: 19263-profiili
			rivi[SA_KARMI_VAAKA_MM] = hae_alumiinimitta(kayntiovi, Alumiinilevy.KARMIN_VAAKAPELTI_YLA, false);
			rivi[SA_KARMI_VAAKA_KPL] = Formatointi.format4(OVIKPLKERROIN);
			//SAAlakarmialumiinimm: 19264-profiili
			rivi[SA_ALAKARMI_MM] = hae_alumiinimitta(kayntiovi, Alumiinilevy.KARMIN_VAAKAPELTI_ALA, false);
			rivi[SA_ALAKARMI_KPL] = Formatointi.format4(OVIKPLKERROIN);
			//SAPuiteAlumiiniPystymm: 19263-profiili (paitsi pariovessa keskelle tulee 19567 ja 15891)
			rivi[SA_PUITE_PYSTY_MM] = hae_alumiinimitta(kayntiovi, Alumiinilevy.RUNGON_PYSTYPELTI, true);
			double sa_puite_pysty_kpl = OVIKPLKERROIN * 2;
			if(on_levike_tai_tasajakoinen){
				sa_puite_pysty_kpl *= 2;
			}
			rivi[SA_PUITE_PYSTY_KPL] = Formatointi.format4(sa_puite_pysty_kpl);
			//SAPuiteAlumiiniVaakamm: 19263-profiili
			rivi[SA_PUITE_VAAKA_MM] = hae_alumiinimitta(kayntiovi, Alumiinilevy.RUNGON_VAAKAPELTI, false);
			rivi[SA_PUITE_VAAKA_KPL] = Formatointi.format4(OVIKPLKERROIN * 2);
			if(jakopuiden_lkm > 0){
				rivi[SA_PUITE_VAAKA_KPL] = Formatointi.format4(OVIKPLKERROIN * (2 + jakopuiden_lkm));
			}
			//SAPuiteAlumiiniVaaka2mm: 19263-profiili, levikeovi
			rivi[SA_PUITE_VAAKA2_MM] = hae_alumiinimitta(levikeovi, Alumiinilevy.RUNGON_VAAKAPELTI, false);
			if(on_levike_tai_tasajakoinen){
				rivi[SA_PUITE_VAAKA2_KPL] = Formatointi.format4(OVIKPLKERROIN * 2);
				if(jakopuiden_lkm > 0){
					rivi[SA_PUITE_VAAKA2_KPL] = Formatointi.format4(OVIKPLKERROIN * (2 + jakopuiden_lkm));
				}
			}
		}
	}
}