package fi.edux;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import testipackage.ENUMS;
import testipackage.Ovi2;
import testipackage.Oviluonti;
import testipackage.ENUMS.KATISYYS;
import testipackage.ENUMS.OVILUOKKA;
import testipackage.ENUMS.PARIOVITIETO;
import testipackage.ENUMS.RAKENNE;
import testipackage.ENUMS.TAYSLASINEN;

import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus.DB_Ovikohtaiset_piirtoasetukset;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus.DB_Ovimallikohtaiset_piirtoasetukset;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.edux.Piirrettavat_muodot.Piirrettava_muoto;
import fi.edux.Piirrettavat_muodot.Suora_pystykatkoviiva_paatymerkeilla_teksti_vasemmalla;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;
import fi.sentatel.notesorm.Tietokantaolio.DOKUMENTIN_KENTTATYYPPI;

public class Piirto3 {

	private int x_nolla = 235;
	private int y_nolla = 430;
	private int mittaviivan_etaisyys_kehikosta = 25;
	private int vakasen_pituus = 2;
	private int korkeus = 0;
	private int kayntioven_leveys_kuvassa;
	private int levikeoven_leveys_kuvassa;
	private double kayntioven_leveys = 0;
	private double levikeoven_leveys = 0;
	private double muuntosuhde = 0.1;

	public Piirto3() {

	}

	public double getMuuntosuhde() {
		return muuntosuhde;
	}

	public int getKorkeus() {
		return korkeus;
	}

	public Piirto3(Ovi2 ovi) {
		korkeus = laske_korkeus(ovi);
		this.setKayntioven_leveys(ovi);
		this.setLevikeoven_leveys(ovi);
		this.setKayntioven_leveys_kuvassa(ovi);
		this.setLevikeoven_leveys_kuvassa(ovi);
	}

	public Piirto3(Ovi2 ovi, int y_nolla) {
		korkeus = laske_korkeus(ovi);
		this.y_nolla = y_nolla - 35;
		this.setKayntioven_leveys(ovi);
		this.setLevikeoven_leveys(ovi);
		this.setKayntioven_leveys_kuvassa(ovi);
		this.setLevikeoven_leveys_kuvassa(ovi);
	}

	private void setLevikeoven_leveys(Ovi2 ovi) {
		if (PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
			this.levikeoven_leveys = ovi.getDokumentin_kentat().get(
					"ovilehden_leveys_levikeovi").getDoubleValue()
					- ovi.getDokumentin_kentat().get("kyntesyvyys")
							.getDoubleValue();
		
		}
		if (PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())) {
	
			this.levikeoven_leveys = ovi.getDokumentin_kentat().get(
					"ovilehden_leveys_levikeovi").getDoubleValue()
					- ovi.getDokumentin_kentat().get("kyntesyvyys")
							.getDoubleValue();
			if (OVILUOKKA.ULKO_OVI.equals(ovi.getOviluokka())
					|| OVILUOKKA.SISAOVI.equals(ovi.getOviluokka())) {
				this.levikeoven_leveys = ovi.getDokumentin_kentat().get(
						"ovilehden_leveys_levikeovi").getDoubleValue()
						- ovi.getDokumentin_kentat().get("kyntesyvyys")
								.getDoubleValue() + 1;
			}
			// if(OVILUOKKA.PANEELIOVI.equals(ovi.getOviluokka())){
			// if(RAKENNE.MASSIIVIPUURAKENNE.equals(ovi.getRakenne())){
			// this.levikeoven_leveys =
			// ovi.getDokumentin_kentat().get("ovilehden_leveys_levikeovi").getDoubleValue()
			// -
			// ovi.getDokumentin_kentat().get("kyntesyvyys").getDoubleValue()
			// -
			// ovi.getDokumentin_kentat().get("levikkeellisen_oven_limitys").getDoubleValue();
			// }
			// if(RAKENNE.MOKKIOVIRAKENNE.equals(ovi.getRakenne())){
			// this.levikeoven_leveys =
			// ovi.getDokumentin_kentat().get("ovilehden_leveys_levikeovi").getDoubleValue()
			// -
			// ovi.getDokumentin_kentat().get("kyntesyvyys").getDoubleValue()
			// -
			// ovi.getDokumentin_kentat().get("levikkeellisen_oven_limitys").getDoubleValue();
			// }
			// }
		}
	}

	private void setKayntioven_leveys(Ovi2 ovi) {

		this.kayntioven_leveys = ovi.getDokumentin_kentat().get(
				"ovilehden_leveys").getDoubleValue();

		if (RAKENNE.VALIOVI.equals(ovi.getRakenne())
				|| RAKENNE.VALIOVI_DB.equals(ovi.getRakenne())) {
			if (PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())
					|| PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi
							.getPariovitieto())) {
				this.kayntioven_leveys = ovi.getDokumentin_kentat().get(
						"ovilehden_leveys").getDoubleValue() - 20;
			}
		}
	}

	public static Tietokantaolio hae_piirto_ohje(Ovi2 ovi) {
		String ovimalliid = ovi.getDokumentin_kentat().get("ovimalli")
				.getStringValue();
		double ovilehden_leveys_ajettu = ovi.getDokumentin_kentat().get(
				"ovilehden_leveys").getDoubleValue();
		double ovikorkeus = ovi.getDokumentin_kentat().get("ovikorkeus")
				.getDoubleValue();

		// double ovilehden_korkeus =
		// ovi.getDokumentin_kentat().get("ovilehden_korkeus").getDoubleValue();
		double kayntivali = ovi.getDokumentin_kentat().get("kayntivali")
				.getDoubleValue();
		double karmin_sisaleveys = ovi.getDokumentin_kentat().get(
				"karmin_sisaleveys").getDoubleValue();

		double ovilehden_leveys = ovilehden_leveys_ajettu + 2
				* (kayntivali + karmin_sisaleveys);
		if (PARIOVITIETO.EI_PARIOVI.equals(ovi.getPariovitieto())
				&& (RAKENNE.VALIOVI.equals(ovi.getRakenne()) || RAKENNE.VALIOVI_DB
						.equals(ovi.getRakenne()))) {
			ovilehden_leveys = ovilehden_leveys - 20;
		}
		List<Tietokantaolio> piirto_ohjeet = TietokantaKasittely
				.hae_kaikki_oliot_nakymasta_hakusanalla(
						ovimalliid,
						TIETOKANTALUOKKA.OVIMALLIKOHTAISET_PIIRTOASETUKSET,
						TietokantaluokatTuotannon_ohjaus.VIEW_OVIMALLIKOHTAISET_PIIRTOASETUKSET,
						TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		DB_Ovikohtaiset_piirtoasetukset poikkeava_asetus = (DB_Ovikohtaiset_piirtoasetukset) TietokantaKasittely
				.hae_olio_nakymasta_hakusanalla(
						ovi.getFormID() + "kayntiovi",
						TIETOKANTALUOKKA.OVIKOHTAISET_PIIRTOASETUKSET,
						TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_PIIRTOASETUKSET,
						TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		if (poikkeava_asetus != null) {
			return poikkeava_asetus;
		}
//		System.out.println("ovimalliid: " + ovimalliid);
//
//		System.out.println(piirto_ohjeet.size());

		Tietokantaolio piirto_ohje_muut = null;
		for (Tietokantaolio piirto_ohje : piirto_ohjeet) {

			// korkeustarkistus
			double ovikorkeus_ylaraja = piirto_ohje.getDokumentin_kentat().get(
					"ovikorkeus_ylaraja").getDoubleValue();
			double ovikorkeus_alaraja = piirto_ohje.getDokumentin_kentat().get(
					"ovikorkeus_alaraja").getDoubleValue();
			// jos ehtoja ei merkattu, hyv‰ksyt‰‰n kaiken levyiset ja korkuiset
			// ovet
			if (ovikorkeus_alaraja > 0.1 || ovikorkeus_ylaraja > 0.1) {
				if (ovikorkeus < ovikorkeus_alaraja) {
					continue;
				}
				if (ovikorkeus > ovikorkeus_ylaraja) {
					continue;
				}
			}
//			System.out.println("korkeus ok");

			if (!PARIOVITIETO.TASAJAKOINEN_PARIOVI
					.equals(ovi.getPariovitieto())) {
				// leveystarkistus
				double ovileveys_ylaraja = piirto_ohje.getDokumentin_kentat()
						.get("ovileveys_ylaraja").getDoubleValue();
				double ovileveys_alaraja = piirto_ohje.getDokumentin_kentat()
						.get("ovileveys_alaraja").getDoubleValue();
//				System.out.println("ovileveys_ylaraja: " + ovileveys_ylaraja);
//				System.out.println("ovileveys_alaraja: " + ovileveys_alaraja);
//				System.out.println("ovilehden_leveys: " + ovilehden_leveys);

				if (ovileveys_alaraja > 0.1 || ovileveys_ylaraja > 0.1) {
					// ovileveys_alaraja + " - " + ovileveys_ylaraja);
					if (ovilehden_leveys < ovileveys_alaraja) {
						continue;
					}
					if (ovilehden_leveys > ovileveys_ylaraja) {
						continue;
					}
				}
			}
//			System.out.println("leveystarkistus ok");

			// rakennetarkistus
			String rakenneid = piirto_ohje.getDokumentin_kentat().get(
					"ovirakenne").getStringValue();
			if ("muut".equals(rakenneid)) {
				piirto_ohje_muut = piirto_ohje;
			}
			if (!"".equals(rakenneid) && !"Ei valittu".equals(rakenneid)) {
				if (!rakenneid.equals(ovi.getDokumentin_kentat().get(
						"ovirakenne").getStringValue())) {
					piirto_ohje = null;
				}
			}
			if (piirto_ohje != null) {
				return piirto_ohje;
			}

		}
		if (piirto_ohje_muut != null) {
			return piirto_ohje_muut;
		}
		return null;
	}

	public boolean on_valoaukkomitta(Piirrettava_muoto muoto) {
		if ("".equals(muoto.getAlkuperainen_teksti())
				|| "Ei valittu".equals(muoto.getAlkuperainen_teksti())
				|| "Ikkuna".equals(muoto.getAlkuperainen_teksti())) {
			return true;
		}
		return false;
	}

	public List<Piirrettava_muoto> luo_ikkunat(
			HashMap<String, Tietokantaolio> lasikootByFormID,
			List<Piirrettava_muoto> kaikki_muodot, Ovi2 ovi,
			boolean on_kayntiovix) {
		List<Piirrettava_muoto> oven_muodot = new Vector<Piirrettava_muoto>();
		
		HashMap<String, List<Piirrettava_muoto>> ensimmaisen_rivin_ikkunat = new HashMap<String, List<Piirrettava_muoto>>();

		List<Piirrettava_muoto> vaakamuodot = new Vector<Piirrettava_muoto>();
		List<Piirrettava_muoto> pystymuodot = new Vector<Piirrettava_muoto>();
		for (Piirrettava_muoto muoto : kaikki_muodot) {
			if ("suora_vaakakatkoviiva_paatymerkeilla".equals(muoto.getMuoto())) {
				vaakamuodot.add(muoto);
			}
			if ("suora_pystykatkoviiva_paatymerkeilla".equals(muoto.getMuoto())) {
				pystymuodot.add(muoto);
			}
		}

//		System.out.println("on_kayntiovix: " + on_kayntiovix);
//		System.out.println("kaikki_muodot: " + kaikki_muodot.size());
		for (Piirrettava_muoto muoto : vaakamuodot) {

//			System.out.println("vid: " + muoto
//					.getValoaukkoid());
			Tietokantaolio valoaukko = lasikootByFormID.get(muoto
					.getValoaukkoid());
			if (valoaukko != null) {
				String kiinnitystyyppi = valoaukko.getDokumentin_kentat().get(
						"kiinnitystyyppi").getStringValue();
				//System.out.println(kiinnitystyyppi);
				List<Piirrettava_muoto> ikkunalista = ensimmaisen_rivin_ikkunat
						.get(muoto.getValoaukkoid());
				
				if (ikkunalista == null) {
					ikkunalista = new Vector<Piirrettava_muoto>();
				}
				String haettava_muoto = Apufunktiot.muotohaku(kiinnitystyyppi);
				Piirrettava_muoto ikkuna = Apufunktiot
						.valitse_piirrettava_muoto(haettava_muoto);
//				System.out.println("ikkuna: " + ikkuna);
				ikkuna.setValoaukkoid(muoto.getValoaukkoid());
				ikkuna.setAlkupiste_x(muoto.getAlkupiste_x());
				ikkuna.setLoppupiste_x(muoto.getLoppupiste_x());
				ikkuna.setLasileveys(muoto.getMitta());
				ikkunalista.add(ikkuna);
//				System.out.println("ikkunalista: " + ikkunalista.size());
				ensimmaisen_rivin_ikkunat.put(muoto.getValoaukkoid(),
						ikkunalista);
			}
		}
		
		boolean tallenna_lisarivit = false;
		List<Piirrettava_muoto> lisarivien_ikkunat = new Vector<Piirrettava_muoto>();
		for (Piirrettava_muoto muoto : pystymuodot) {
			Tietokantaolio valoaukko = lasikootByFormID.get(muoto
					.getValoaukkoid());

			if (valoaukko != null) {

				String kiinnitystyyppi = valoaukko.getDokumentin_kentat().get(
						"kiinnitystyyppi").getStringValue();
				List<Piirrettava_muoto> ikkunalista = ensimmaisen_rivin_ikkunat
						.get(muoto.getValoaukkoid());
				
				if (ikkunalista != null) {
					if (tallenna_lisarivit) {
						for (Piirrettava_muoto vaakaikkuna : ikkunalista) {
							String haettava_muoto = Apufunktiot
									.muotohaku(kiinnitystyyppi);
							Piirrettava_muoto ikkuna = Apufunktiot
									.valitse_piirrettava_muoto(haettava_muoto);
							ikkuna.setValoaukkoid(vaakaikkuna.getValoaukkoid());
							ikkuna.setAlkupiste_x(vaakaikkuna.getAlkupiste_x());
							ikkuna.setLoppupiste_x(vaakaikkuna
									.getLoppupiste_x());
							ikkuna.setAlkupiste_y(muoto.getAlkupiste_y());
							ikkuna.setLoppupiste_y(muoto.getLoppupiste_y());
							ikkuna.setLasikorkeus(muoto.getMitta());

							// kytketylle!!!!
							ikkuna.setLasileveys(vaakaikkuna.getLasileveys());
							
							lisarivien_ikkunat.add(ikkuna);
						}
					} else {
						for (Piirrettava_muoto ikkuna : ikkunalista) {
							ikkuna.setAlkupiste_y(muoto.getAlkupiste_y());
							ikkuna.setLoppupiste_y(muoto.getLoppupiste_y());
							ikkuna.setLasikorkeus(muoto.getMitta());

						}
					}
				}
				tallenna_lisarivit = true;
			}
		}

		for (String valoaukkoid : ensimmaisen_rivin_ikkunat.keySet()) {
			oven_muodot.addAll(ensimmaisen_rivin_ikkunat.get(valoaukkoid));
		}
		oven_muodot.addAll(lisarivien_ikkunat);

		if (ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli")
				.getStringValue().toLowerCase().contains("kaarina")) {
			if (vaakamuodot.size() > 4) {
				// POIKKEUS KAARINALLE
				Piirrettava_muoto ylimaarainen_muoto = Apufunktiot
						.valitse_piirrettava_muoto("puoliympyra");
				ylimaarainen_muoto.setAlkupiste_x(vaakamuodot.get(0)
						.getLoppupiste_x());
				ylimaarainen_muoto.setLoppupiste_x(vaakamuodot.get(4)
						.getAlkupiste_x());
				ylimaarainen_muoto.setAlkupiste_y(pystymuodot.get(1)
						.getAlkupiste_y());
				ylimaarainen_muoto.setLoppupiste_y(pystymuodot.get(1)
						.getLoppupiste_y());
				
				oven_muodot.add(ylimaarainen_muoto);
			}
		}

		//Korjataan kerrostaso-ovien lasiaukollisen levikkeen piirto
	if (!PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())) {
		
		if (!on_kayntiovix) {
			//System.out.println("On levike");
			//if( RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())){
			if(RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())|| RAKENNE.KERROSTASO_OVI_40.equals(ovi.getRakenne())){
				System.out.println("On kerrostaso-ovi tai ker40");
				if (vaakamuodot.size() > 2) {
					System.out.println("vaakamuodot");
					Piirrettava_muoto muoto = vaakamuodot.get(1);
					Tietokantaolio valoaukko = lasikootByFormID.get(muoto
							.getValoaukkoid());
					if (valoaukko != null) {
						String kiinnitystyyppi = valoaukko.getDokumentin_kentat().get(
						"kiinnitystyyppi").getStringValue();
						
						if("karmissa_kiinni".equals(kiinnitystyyppi)){
							double rakennekohtainen_levikevahennys = ovi.getDokumentin_kentat()
							.get("rakennekohtainen_levikevahennys").getDoubleValue();
							System.out.println("Levike" + rakennekohtainen_levikevahennys);
							double lehden_leveys = ovi.getDokumentin_kentat().get(
							"ovilehden_leveys").getDoubleValue();
							double a = muoto.getMitta()/lehden_leveys;
							double b = rakennekohtainen_levikevahennys/lehden_leveys;
							double muuntosuhde = 1 + b/a;
							System.out.println("Levike" + lehden_leveys);
							muoto.setMitta(muoto.getMitta()*muuntosuhde);
							
							System.out.println("Levike" + muoto.getMitta());
							valoaukko.getDokumentin_kentat().get("kiinnitystyyppi").setStringValue("fiksattu_koko");
							//valoaukko.getDokumentin_kentat().get("kiinnitystyyppi").setStringValue("karmissa_kiinni");
							
						}
					}
				}
			}
		}
	
	}
		
		
		
	//SAMPO LISƒYS
		
		//Korjataan kerrostaso-ovien lasiaukollisen tasajakoisen parioven piirto
	if (PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())) {
		if (!on_kayntiovix) {
			if(RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())){
				if (vaakamuodot.size() > 2) {
					Piirrettava_muoto muoto = vaakamuodot.get(1);
					Tietokantaolio valoaukko = lasikootByFormID.get(muoto
							.getValoaukkoid());
					if (valoaukko != null) {
						String kiinnitystyyppi = valoaukko.getDokumentin_kentat().get(
						"kiinnitystyyppi").getStringValue();
						if("karmissa_kiinni".equals(kiinnitystyyppi)){
							double rakennekohtainen_levikevahennys = ovi.getDokumentin_kentat()
							.get("rakennekohtainen_levikevahennys").getDoubleValue();
							double lehden_leveys = ovi.getDokumentin_kentat().get(
							"ovilehden_leveys").getDoubleValue();
							double a = muoto.getMitta()/lehden_leveys;
							double b = rakennekohtainen_levikevahennys/lehden_leveys;
							double muuntosuhde = 1 + b/a;
							muoto.setMitta((muoto.getMitta()*muuntosuhde)-7);
							valoaukko.getDokumentin_kentat().get("kiinnitystyyppi").setStringValue("karmissa_kiinni");
							
						}
					}
				}
			}
		}
	}	
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		if (ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli")
				.getStringValue().toLowerCase().contains("monica")) {
			if (vaakamuodot.size() > 2) {

				double lehden_leveys = ovi.getDokumentin_kentat().get(
						"ovilehden_leveys").getDoubleValue();
				if (!on_kayntiovix) {
					lehden_leveys = ovi.getDokumentin_kentat().get(
							"ovilehden_leveys").getDoubleValue();
				}
				double vapaa_tila = (lehden_leveys - 141) / 2;
				double x_alku = muunnin2(vapaa_tila);
				double x_loppu = muunnin2(lehden_leveys - vapaa_tila);

				// POIKKEUS Monicalle
				Piirrettava_muoto ylimaarainen_muoto = Apufunktiot
						.valitse_piirrettava_muoto("suorakulmio");
				ylimaarainen_muoto.setAlkupiste_x(x_alku);
				ylimaarainen_muoto.setLoppupiste_x(x_loppu);
				ylimaarainen_muoto.setAlkupiste_y(pystymuodot.get(3)
						.getAlkupiste_y());
				ylimaarainen_muoto.setLoppupiste_y(pystymuodot.get(3)
						.getLoppupiste_y());
				oven_muodot.add(ylimaarainen_muoto);
			}
		}

		if (ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli")
				.getStringValue().toLowerCase().contains("melheim")) {
			if (vaakamuodot.size() > 2) {

				// POIKKEUS Melheimille
				Piirrettava_muoto ylimaarainen_muoto = Apufunktiot
						.valitse_piirrettava_muoto("suorakulmio");
				ylimaarainen_muoto.setAlkupiste_x(vaakamuodot.get(0)
						.getLoppupiste_x());
				ylimaarainen_muoto.setLoppupiste_x(vaakamuodot.get(2)
						.getAlkupiste_x());
				ylimaarainen_muoto.setAlkupiste_y(pystymuodot.get(3)
						.getAlkupiste_y());
				ylimaarainen_muoto.setLoppupiste_y(pystymuodot.get(3)
						.getLoppupiste_y());
				oven_muodot.add(ylimaarainen_muoto);

				Piirrettava_muoto ylimaarainen_muoto2 = Apufunktiot
						.valitse_piirrettava_muoto("suorakulmio");
				ylimaarainen_muoto2.setAlkupiste_x(vaakamuodot.get(0)
						.getLoppupiste_x());
				ylimaarainen_muoto2.setLoppupiste_x(vaakamuodot.get(2)
						.getAlkupiste_x());
				ylimaarainen_muoto2.setAlkupiste_y(pystymuodot.get(3)
						.getAlkupiste_y());
				ylimaarainen_muoto2.setLoppupiste_y(pystymuodot.get(3)
						.getLoppupiste_y());
				oven_muodot.add(ylimaarainen_muoto2);
			}
		}
//		System.out.println("oven_muodot: " + oven_muodot.size());
		return oven_muodot;
	}

	public void muodosta_piirrettavat_muodot2(
			List<Tietokantaolio> ovimallikohtaiset_lasikoot,
			Ovi2 ovi,
			DB_Ovimallikohtaiset_piirtoasetukset ovimallikohtaiset_piirtoasetukset) {
		List<Piirrettava_muoto> piirrettavat_muodot2 = new Vector<Piirrettava_muoto>();
		ovimallikohtaiset_piirtoasetukset.tayta_kaikki_tiedot();
		Collections
				.sort(
						ovimallikohtaiset_piirtoasetukset.getSisalto().get(
								TIETOKANTALUOKKA.PIIRTO_OHJE),
						TietokantaluokatTuotannon_ohjaus.PIIRTO_OHJELAJITTELU_JARJESTYSNUMERON_PERUSTEELLA);

		for (Tietokantaolio olio : ovimallikohtaiset_piirtoasetukset
				.getSisalto().get(TIETOKANTALUOKKA.PIIRTO_OHJE)) {
			String muoto = olio.getDokumentin_kentat().get("muoto")
					.getStringValue();
			double mitta = olio.getDokumentin_kentat().get("mitta")
					.getDoubleValue();
			String valoaukko = olio.getDokumentin_kentat().get("valoaukko")
					.getStringValue();
			String teksti = olio.getDokumentin_kentat().get("teksti")
					.getStringValue();
			Piirrettava_muoto m = Apufunktiot.valitse_piirrettava_muoto(muoto);
			if (m != null) {
				m.setMuoto(muoto);
				m.setAlkuperainen_teksti(teksti);
				m.setValoaukkoid(valoaukko);
				m.setMitta(mitta);
				if (OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())
						&& TAYSLASINEN.KYLLA.equals(ovi.getTayslasinen())
						&& "jakopuun_leveys".equals(teksti)) {

				} else {
					piirrettavat_muodot2.add(m);
				}
			}
		}
		ovimallikohtaiset_piirtoasetukset
				.setPiirrettavat_muodot2(piirrettavat_muodot2);
	}

	public void muodosta_piirrettavat_muodot3(
			List<Tietokantaolio> ovimallikohtaiset_lasikoot,
			Ovi2 ovi,
			DB_Ovimallikohtaiset_piirtoasetukset ovimallikohtaiset_piirtoasetukset) {
		List<Piirrettava_muoto> piirrettavat_muodot2 = new Vector<Piirrettava_muoto>();
		ovimallikohtaiset_piirtoasetukset.tayta_kaikki_tiedot();
		Collections
				.sort(
						ovimallikohtaiset_piirtoasetukset.getSisalto().get(
								TIETOKANTALUOKKA.PIIRTO_OHJE),
						TietokantaluokatTuotannon_ohjaus.PIIRTO_OHJELAJITTELU_JARJESTYSNUMERON_PERUSTEELLA);

		List<Tietokantaolio> asetukset = new Vector<Tietokantaolio>();
		double jakopuu = ovi.getDokumentin_kentat().get("jakopuu").getDoubleValue();
		double ovilehden_leveys = ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue();
		double runkopuun_leveys_vaakapuu = ovi.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu").getDoubleValue();
		double runkopuun_leveys_jakopuu = ovi.getDokumentin_kentat().get("runkopuun_leveys_jakopuu").getDoubleValue();
		for (Tietokantaolio olio : ovimallikohtaiset_piirtoasetukset
				.getSisalto().get(TIETOKANTALUOKKA.PIIRTO_OHJE)) {
			String muoto = olio.getDokumentin_kentat().get("muoto")
			.getStringValue();
//			double mitta = olio.getDokumentin_kentat().get("mitta").getDoubleValue();
			double jarjestysnumero = olio.getDokumentin_kentat().get("jarjestysnumero").getDoubleValue();
			String valoaukko = olio.getDokumentin_kentat().get("valoaukko")
			.getStringValue();
			String teksti = olio.getDokumentin_kentat().get("teksti").getStringValue();
			String suunta = "vaaka";
			double mitta = 0;
			if(muoto.contains("pysty")){
				suunta = "pysty";
				mitta = jakopuu - runkopuun_leveys_vaakapuu - runkopuun_leveys_jakopuu;
			}
			if(muoto.contains("vaaka")){
				mitta = ovilehden_leveys - 2* runkopuun_leveys_vaakapuu;
			}
			if (!"".equals(valoaukko)){
				Tietokantaolio o = Tietokantaoliovalinta
				.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.PIIRTO_OHJE);
				o.getDokumentin_kentat().put("mitta",new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING));
				o.getDokumentin_kentat().put("muoto",new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.DOUBLE));
				o.getDokumentin_kentat().put("teksti",new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING));
				o.getDokumentin_kentat().get("muoto").setStringValue("suora_" + suunta + "katkoviiva_paatymerkeilla");
				o.getDokumentin_kentat().put("jarjestynumero",new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.DOUBLE));
				o.getDokumentin_kentat().get("jarjestysnumero").setDoubleValue(jarjestysnumero);
				if (ovi.getDokumentin_kentat().get("jakopuu").getStringValue().toLowerCase().contains("keskell‰")){
						o.getDokumentin_kentat().get("teksti").setStringValue("vapaa_tila");
				}
				else if(jakopuu > 0){
					o.getDokumentin_kentat().get("teksti").setStringValue("kiintea_mitta");
					o.getDokumentin_kentat().get("mitta").setDoubleValue(mitta);
				}
				if (TAYSLASINEN.KYLLA.equals(ovi.getTayslasinen())){
						
				}else{
					asetukset.add(o);
				}
			}
			 else {

				if (TAYSLASINEN.KYLLA.equals(ovi.getTayslasinen())
						&& "jakopuun_leveys".equals(teksti)) {
					
				}
				else{
//					if(jakopuu < 0.1)
					asetukset.add(olio);
				}
			}
		}
		for (Tietokantaolio olio : asetukset) {
			String muoto = olio.getDokumentin_kentat().get("muoto")
					.getStringValue();
			double mitta = olio.getDokumentin_kentat().get("mitta")
			.getDoubleValue();
			double jarjestysnumero = olio.getDokumentin_kentat().get("jarjestysnumero")
			.getDoubleValue();
			String valoaukko = olio.getDokumentin_kentat().get("valoaukko")
					.getStringValue();
			String teksti = olio.getDokumentin_kentat().get("teksti")
			.getStringValue();
			if("".equals(teksti.trim())){
				teksti = "vapaa_tila";
			}
			Piirrettava_muoto m = Apufunktiot.valitse_piirrettava_muoto(muoto);
			if (m != null) {
				m.setMuoto(muoto);
				m.setAlkuperainen_teksti(teksti);
				m.setValoaukkoid(valoaukko);
				m.setMitta(mitta);
				

				if (ovi.getDokumentin_kentat().get("jakopuu").getStringValue().toLowerCase().contains("ei jakopuuta")){
					if(muoto.contains("vaaka")){
						
						piirrettavat_muodot2.add(m);
					}
					if(muoto.contains("pysty")){
						if(jarjestysnumero < 1.5 || jarjestysnumero > 3.5){
							
							piirrettavat_muodot2.add(m);
						}
					}
				}
				else{
					
					piirrettavat_muodot2.add(m);
				}
					
			}
		}
		ovimallikohtaiset_piirtoasetukset
				.setPiirrettavat_muodot2(piirrettavat_muodot2);
	}

	private void laske_koordinaatit_vaaka(List<Piirrettava_muoto> muodot,
			double ovileveys, int x_siirtyma) {

		double alkupiste = x_siirtyma;
		for (int i = 0; i < muodot.size(); ++i) {
			Piirrettava_muoto muoto = muodot.get(i);

			muoto.setAlkupiste_y(korkeus + 12);
			muoto.setLoppupiste_y(korkeus + 12);
			try {
				// double mitta = Double.parseDouble(muoto.getTeksti());
				double mitta = muoto.getMitta();
				muoto.setAlkupiste_x(alkupiste);
				double loppupiste_x = alkupiste + mitta * muuntosuhde;
				muoto.setLoppupiste_x(loppupiste_x);
				if (i == muodot.size() - 1) {
					muoto.setLoppupiste_x(x_siirtyma + ovileveys * muuntosuhde);
				}

				alkupiste = muoto.getLoppupiste_x();
			} catch (Exception e) {

			}
		}
	}

	private void laske_koordinaatit_pysty(List<Piirrettava_muoto> muodot,
			int x_siirtyma, KATISYYS katisyys) {

		int x_sijainti = -12;
		if (KATISYYS.OIKEA.equals(katisyys)) {
			x_sijainti = this.getKayntioven_leveys_kuvassa()
					+ this.getLevikeoven_leveys_kuvassa() + 12;
		}

		double alkupiste = korkeus;
		for (int i = 0; i < muodot.size(); ++i) {
			Piirrettava_muoto muoto = muodot.get(i);
			
			muoto.setAlkupiste_x(x_sijainti);
			muoto.setLoppupiste_x(x_sijainti);
			try {
				// double mitta = Double.parseDouble(muoto.getTeksti());
				double mitta = muoto.getMitta();
				muoto.setAlkupiste_y(alkupiste);
				double loppupiste_y = alkupiste - mitta * muuntosuhde;
				muoto.setLoppupiste_y(loppupiste_y);
				if (i == muodot.size() - 1) {
					muoto.setLoppupiste_y(0);
				}
				alkupiste = muoto.getLoppupiste_y();
			} catch (Exception e) {

			}
		}
	}

	private void piirra_ovilehden_vakio_osat(PdfContentByte canvas,
			KATISYYS katisyys, Ovi2 ovi, int x_nolla, int leveys,
			boolean piirra_kahva) {
		
		// ovilehden reunat
		canvas.rectangle((float) (x_nolla), (float) (y_nolla), (float) leveys,
				(float) korkeus);
		piirra_saranat(canvas, ovi, katisyys, leveys, x_nolla);
		if (piirra_kahva) {
			piirra_kahva(canvas, ovi, katisyys, leveys, x_nolla);
		}

		if (OVILUOKKA.PANEELIOVI.equals(ovi.getOviluokka())) {
			piirra_runkopuut_paneeliovelle(ovi, canvas, leveys, x_nolla);
			piirra_jakopuut_paneeliovelle(ovi, canvas, leveys, x_nolla);
		}
		if (OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())) {
			piirra_runkopuut_paneeliovelle(ovi, canvas, leveys, x_nolla);
			double lasiaukkokorkeus = ovi.getDokumentin_kentat().get(
					"lasiaukkokorkeus").getDoubleValue();
			if (lasiaukkokorkeus < 0.1
					|| RAKENNE.KYTKETTY.equals(ovi.getRakenne())) {
				piirra_jakopuut_umpinaisille_parvekeoville(ovi, canvas, leveys,
						x_nolla);
			} else {
				piirra_jakopuut_parvekeovelle(ovi, canvas, leveys, x_nolla);
			}
		}
		canvas.stroke();
	}

	private int laske_korkeus(Ovi2 ovi) {
		double ovilehden_korkeus = ovi.getDokumentin_kentat().get(
				"ovilehden_korkeus").getDoubleValue();
		double suhteutettu_korkeus = ovilehden_korkeus * muuntosuhde;
		return (int) suhteutettu_korkeus;
	}

	private void laske_lasien_lukitut_mitat(double ovileveys,
			List<Piirrettava_muoto> piirrettavat_muodot,
			List<Tietokantaolio> ovimallikohtaiset_lasikoot, Ovi2 ovi,
			KATISYYS katisyys, int x_muutos) {

		HashMap<String, Tietokantaolio> lasikootByFormID = new HashMap<String, Tietokantaolio>();
		if (ovimallikohtaiset_lasikoot != null) {
			lasikootByFormID = TietokantaKasittelyHelper
					.muodosta_listasta_map(ovimallikohtaiset_lasikoot);
		}

		// asetetaan mitat
		for (Piirrettava_muoto piirrettava_muoto : piirrettavat_muodot) {

			if (on_valoaukkomitta(piirrettava_muoto)
					&& ovimallikohtaiset_lasikoot.size() > 0) {
				Tietokantaolio valoaukko = ovimallikohtaiset_lasikoot.get(0);
				// yliajetaan k‰yttˆliittym‰ss‰ tehty valinta. t‰m‰ tarkoittaa
				// ett‰ ovella voi olla vain yhden tyyppisi‰ ikkunoita
				// kaarinalle ja melheimille on poikkeus alla

				String ovimalli_selkokieli = ovi
						.getDokumenttiin_kuulumattomat_kentat().get("ovimalli")
						.getStringValue();
				if (valoaukko != null) {
					if (!"kaarina".equals(ovimalli_selkokieli.toLowerCase()
							.trim())
							&& !ovimalli_selkokieli.toLowerCase().contains(
									"melheim")
							&& !"monica".equals(ovimalli_selkokieli
									.toLowerCase().trim())) {
						piirrettava_muoto.setValoaukkoid(valoaukko.getFormID());
					}
					if (ovimalli_selkokieli.toLowerCase().contains("melheim")
							&& "suora_vaakakatkoviiva_paatymerkeilla"
									.equals(piirrettava_muoto.getMuoto())) {
						piirrettava_muoto.setValoaukkoid(valoaukko.getFormID());
					}
					if ("monica".equals(ovimalli_selkokieli.toLowerCase()
							.trim())
							&& "suora_vaakakatkoviiva_paatymerkeilla"
									.equals(piirrettava_muoto.getMuoto())) {
						piirrettava_muoto.setValoaukkoid(valoaukko.getFormID());
					}
				}

			}

			boolean pystyjana = false;
			if ("suora_pystykatkoviiva_paatymerkeilla".equals(piirrettava_muoto
					.getMuoto())) {
				pystyjana = true;
			}
			boolean vaakajana = false;
			if ("suora_vaakakatkoviiva_paatymerkeilla".equals(piirrettava_muoto
					.getMuoto())) {
				vaakajana = true;
			}
			double syotetty_valoaukkoleveys = ovi.getDokumentin_kentat().get(
					"lasiaukkoleveys").getDoubleValue();
			double syotetty_valoaukkokorkeus = ovi.getDokumentin_kentat().get(
					"lasiaukkokorkeus").getDoubleValue();
			Tietokantaolio valoaukko = lasikootByFormID.get(piirrettava_muoto
					.getValoaukkoid());
			if (valoaukko != null) {
				String kiinnitystyyppi = valoaukko.getDokumentin_kentat().get(
						"kiinnitystyyppi").getStringValue();
				if (TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET
						.equals(valoaukko.getOliotyyppi())) {
					if (!"karmissa_kiinni".equals(kiinnitystyyppi)) {
						syotetty_valoaukkoleveys = 0;
						syotetty_valoaukkokorkeus = 0;
					}
				}

				boolean mitta_loytyi = false;
				if ("pyorea_lasi".equals(kiinnitystyyppi)) {
					double halkaisija = valoaukko.getDokumentin_kentat().get(
							"halkaisija").getDoubleValue();
					piirrettava_muoto.setMitta(halkaisija);
					mitta_loytyi = true;
				}
				if ("vakionelio_45_astetta".equals(kiinnitystyyppi)) {
					double lasileveys = valoaukko.getDokumentin_kentat().get(
							"lasileveys1").getDoubleValue()
							* Math.sqrt(2);
					piirrettava_muoto.setMitta(lasileveys);
					mitta_loytyi = true;
				}
				if (vaakajana) {
					if (syotetty_valoaukkoleveys > 0) {
						piirrettava_muoto.setMitta(syotetty_valoaukkoleveys);
						mitta_loytyi = true;
					}
				}
				if (pystyjana) {
					// if("karmissa_kiinni".equals(kiinnitystyyppi)){
					if (syotetty_valoaukkokorkeus > 0) {
						piirrettava_muoto.setMitta(syotetty_valoaukkokorkeus);
						mitta_loytyi = true;
					}
					// }
				}

				if (!mitta_loytyi) {
					// vaakajanan tiedot
					if (vaakajana) {

						// oletuksena lasin mitat vakiosuorakulmiosta
						double lasileveys = valoaukko.getDokumentin_kentat()
								.get("lasileveys1").getDoubleValue();
						if ("puolipyorea_lasi".equals(kiinnitystyyppi)) {
							lasileveys = valoaukko.getDokumentin_kentat().get(
									"halkaisija").getDoubleValue();
						}
						piirrettava_muoto.setMitta(lasileveys);

						// liukuvamittainen lasi merkataan vapaaksi tilaksi
						if ("liukuvamittainen_leveys_ja_korkeus"
								.equals(kiinnitystyyppi)) {
							piirrettava_muoto
									.setAlkuperainen_teksti("vapaa_tila");
						}
						if ("vakiokorkeus_liukuvamittainen_leveys"
								.equals(kiinnitystyyppi)) {
							piirrettava_muoto
									.setAlkuperainen_teksti("vapaa_tila");
						}
						if ("karmissa_kiinni".equals(kiinnitystyyppi)) {
							piirrettava_muoto
									.setAlkuperainen_teksti("vapaa_tila");
						}
					}

					// pystyjanan tiedot
					if (pystyjana) {

						// oletuksena lasin mitat vakiosuorakulmiosta
						double lasikorkeus = valoaukko.getDokumentin_kentat()
								.get("lasikorkeus1").getDoubleValue();

						if ("puolipyorea_lasi".equals(kiinnitystyyppi)) {
							lasikorkeus = valoaukko.getDokumentin_kentat().get(
									"halkaisija").getDoubleValue() / 2;
						}
						piirrettava_muoto.setMitta(lasikorkeus);

						// liukuvamittainen lasi merkataan vapaaksi tilaksi
						if ("liukuvamittainen_leveys_ja_korkeus"
								.equals(kiinnitystyyppi)) {
							piirrettava_muoto
									.setAlkuperainen_teksti("vapaa_tila");
						}
						if ("vakioleveys_liukuvamittainen_korkeus"
								.equals(kiinnitystyyppi)) {
							piirrettava_muoto
									.setAlkuperainen_teksti("vapaa_tila");
						}
					}
				}
			}
		}
	}

	private static void laske_kaavamitat(
			List<Piirrettava_muoto> piirrettavat_muodot, Ovi2 ovi) {
		for (Piirrettava_muoto piirrettava_muoto : piirrettavat_muodot) {
			// lasketaan vapaa tila pystysuunnassa ja vaakasuunnassa
			if ("ovikorkeus_kahdella_jaettuna_ja_lisamitta"
					.equals(piirrettava_muoto.getAlkuperainen_teksti())) {
				double korkeus_per_2 = ovi.getDokumentin_kentat().get(
						"ovilehden_korkeus").getDoubleValue() / 2;
				piirrettava_muoto.setMitta(korkeus_per_2
						+ piirrettava_muoto.getMitta());
			}
			if ("runkopuun_leveys".equals(piirrettava_muoto
					.getAlkuperainen_teksti())) {
				if ("suora_vaakakatkoviiva_paatymerkeilla"
						.equals(piirrettava_muoto.getMuoto())) {
					piirrettava_muoto.setMitta(ovi.getDokumentin_kentat().get(
							"runkopuun_leveys_pystypuu").getDoubleValue());
				}
				if ("suora_pystykatkoviiva_paatymerkeilla"
						.equals(piirrettava_muoto.getMuoto())) {
					piirrettava_muoto.setMitta(ovi.getDokumentin_kentat().get(
							"runkopuun_leveys_vaakapuu").getDoubleValue());
				}
			}
			if ("jakopuun_leveys".equals(piirrettava_muoto
					.getAlkuperainen_teksti())) {
				if ("suora_pystykatkoviiva_paatymerkeilla"
						.equals(piirrettava_muoto.getMuoto())) {
					piirrettava_muoto.setMitta(ovi.getDokumentin_kentat().get(
							"runkopuun_leveys_jakopuu").getDoubleValue());
				}
			}
		}
	}

	private static void laske_vapaat_mitat(double ovileveys, double ovikorkeus,
			List<Piirrettava_muoto> piirrettavat_muodot) {

		double vapaa_tila_pystysuunnassa = ovikorkeus;
		double vapaa_tila_vaakasuunnassa = ovileveys;
		double lkm_vapaat_vaakamitat = 0;
		double lkm_vapaat_pystymitat = 0;

		// lasketaan vapaat tilat
		for (Piirrettava_muoto piirrettava_muoto : piirrettavat_muodot) {
			boolean vapaa_mitta = false;
			if ("vapaa_tila".equals(piirrettava_muoto.getAlkuperainen_teksti())
					|| "alumiinilevy".equals(piirrettava_muoto
							.getAlkuperainen_teksti())) {
				vapaa_mitta = true;
			}
			if ("suora_vaakakatkoviiva_paatymerkeilla".equals(piirrettava_muoto
					.getMuoto())) {
				if (vapaa_mitta) {
					++lkm_vapaat_vaakamitat;
				} else {
					vapaa_tila_vaakasuunnassa -= piirrettava_muoto.getMitta();
				}
			}

			if ("suora_pystykatkoviiva_paatymerkeilla".equals(piirrettava_muoto
					.getMuoto())) {
				if (vapaa_mitta) {
					++lkm_vapaat_pystymitat;
				} else {
					vapaa_tila_pystysuunnassa -= piirrettava_muoto.getMitta();
				}
			}
		}
		for (Piirrettava_muoto piirrettava_muoto : piirrettavat_muodot) {
			boolean vapaa_mitta = false;
			if ("vapaa_tila".equals(piirrettava_muoto.getAlkuperainen_teksti())
					|| "alumiinilevy".equals(piirrettava_muoto
							.getAlkuperainen_teksti())) {
				vapaa_mitta = true;
			}
			if ("suora_vaakakatkoviiva_paatymerkeilla".equals(piirrettava_muoto
					.getMuoto())
					&& vapaa_mitta) {
				piirrettava_muoto.setMitta(vapaa_tila_vaakasuunnassa
						/ lkm_vapaat_vaakamitat);
			}
			if ("suora_pystykatkoviiva_paatymerkeilla".equals(piirrettava_muoto
					.getMuoto())
					&& vapaa_mitta) {
				piirrettava_muoto.setMitta(vapaa_tila_pystysuunnassa
						/ lkm_vapaat_pystymitat);
			}
		}
	}

	private void setLevikeoven_leveys_kuvassa(Ovi2 ovi) {
		// double ovilehden_leveys_levikeovi =
		// ovi.getDokumentin_kentat().get("ovilehden_leveys_levikeovi").getDoubleValue()
		// - ovi.getDokumentin_kentat().get("kyntesyvyys").getDoubleValue();
		int piirtoalueen_leveys = (int) (levikeoven_leveys * muuntosuhde);
		this.levikeoven_leveys_kuvassa = piirtoalueen_leveys;
	}

	private void setKayntioven_leveys_kuvassa(Ovi2 ovi) {
		// double ovilehden_leveys =
		// ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue();
		int piirtoalueen_leveys = (int) (kayntioven_leveys * muuntosuhde);
		this.kayntioven_leveys_kuvassa = piirtoalueen_leveys;
	}

	public int getKayntioven_leveys_kuvassa() {
		return kayntioven_leveys_kuvassa;
	}

	private int getLevikeoven_leveys_kuvassa() {
		return levikeoven_leveys_kuvassa;
	}

	private double muunnin2(double muunnettava) {
		return this.getMuuntosuhde() * muunnettava;
	}

	private double muunnin(double muunnettava) {
		// return this.getMuuntosuhde() * muunnettava;
		return muunnettava;
	}

	private List<Piirrettava_muoto> ovimallikohtaiset_piirtoasetukset_kytketty(
			List<Piirrettava_muoto> kayntioven_muodot, Ovi2 ovi,
			Tietokantaolio lasikoko) {
		List<Piirrettava_muoto> kytketyn_muodot = new Vector<Piirrettava_muoto>();

		double ovilehden_korkeus = ovi.getDokumentin_kentat().get(
				"ovilehden_korkeus").getDoubleValue();
		double ovilehden_leveys = ovi.getDokumentin_kentat().get(
				"ovilehden_leveys").getDoubleValue();
		double runkopuun_leveys_vaakapuu = ovi.getDokumentin_kentat().get(
				"runkopuun_leveys_vaakapuu").getDoubleValue();
		double runkopuun_leveys_pystypuu = ovi.getDokumentin_kentat().get(
				"runkopuun_leveys_pystypuu").getDoubleValue();
		double runkopuun_leveys_jakopuu = ovi.getDokumentin_kentat().get(
				"runkopuun_leveys_jakopuu").getDoubleValue();
		// double jakopuu1 =
		// ovi.getDokumenttiin_kuulumattomat_kentat().get("jakopuu1").getDoubleValue();
		// double jakopuu2 =
		// ovi.getDokumenttiin_kuulumattomat_kentat().get("jakopuu2").getDoubleValue();
		double karmivahennys = ovi.getDokumenttiin_kuulumattomat_kentat().get(
				"lasiaukkokorkeuskorjaus").getDoubleValue();
		double jakopuu1 = ovi.getDokumentin_kentat().get("jakopuu")
				.getDoubleValue()
				- karmivahennys;
		double jakopuu2 = ovi.getDokumentin_kentat().get("jakopuu2")
				.getDoubleValue()
				- karmivahennys;

		double lasiaukkokorkeus = ovi.getDokumentin_kentat().get(
				"lasiaukkokorkeus").getDoubleValue();
		if (TAYSLASINEN.KYLLA.equals(ovi.getTayslasinen())) {
			lasiaukkokorkeus += runkopuun_leveys_vaakapuu;
		}
		Piirrettavat_muodot muodot = new Piirrettavat_muodot();

		// vaakajana
		for (Piirrettava_muoto muoto : kayntioven_muodot) {
			if ("suora_vaakakatkoviiva_paatymerkeilla".equals(muoto.getMuoto())
					&& !"".equals(muoto.getValoaukkoid())) {
				muoto
						.setMitta(ovilehden_leveys - 2
								* runkopuun_leveys_pystypuu);
			}
			kytketyn_muodot.add(muoto);
		}

		// vaakapuu1
		Piirrettava_muoto vp1 = muodot.new Suora_pystykatkoviiva_paatymerkeilla_teksti_vasemmalla();
		vp1.setMuoto("suora_pystykatkoviiva_paatymerkeilla");
		vp1.setLoppupiste_y(muunnin(ovilehden_korkeus
				- runkopuun_leveys_vaakapuu));
		vp1.setAlkupiste_y(muunnin(ovilehden_korkeus));
		vp1.laske_ja_aseta_mitta_y_koordinaateista(ovi);
		kytketyn_muodot.add(vp1);

		if (jakopuu1 > 0) {
			Piirrettava_muoto lasi1 = muodot.new Suora_pystykatkoviiva_paatymerkeilla_teksti_vasemmalla();
			lasi1.setMuoto("suora_pystykatkoviiva_paatymerkeilla");
			lasi1.setAlkupiste_y(muunnin(ovilehden_korkeus - jakopuu1));
			lasi1.setLoppupiste_y(muunnin(ovilehden_korkeus
					- runkopuun_leveys_vaakapuu));
			lasi1.laske_ja_aseta_mitta_y_koordinaateista(ovi);
			lasi1.setLasikorkeus(jakopuu1 - runkopuun_leveys_vaakapuu);
			lasi1.setLasileveys(ovilehden_leveys - 2
					* runkopuun_leveys_pystypuu);
			lasi1.setValoaukkoid(lasikoko.getFormID());
			kytketyn_muodot.add(lasi1);

			if (jakopuu2 > 0) {

				// jakopuu1
				Piirrettava_muoto jp1 = muodot.new Suora_pystykatkoviiva_paatymerkeilla_teksti_vasemmalla();
				jp1.setMuoto("suora_pystykatkoviiva_paatymerkeilla");
				jp1.setLoppupiste_y(muunnin(ovilehden_korkeus - jakopuu1));
				jp1.setAlkupiste_y(muunnin(ovilehden_korkeus - jakopuu1
						- runkopuun_leveys_jakopuu));
				jp1.laske_ja_aseta_mitta_y_koordinaateista(ovi);
				kytketyn_muodot.add(jp1);

				// lasi2
				Piirrettava_muoto lasi2 = muodot.new Suora_pystykatkoviiva_paatymerkeilla_teksti_vasemmalla();
				lasi2.setMuoto("suora_pystykatkoviiva_paatymerkeilla");
				lasi2.setAlkupiste_y(muunnin(ovilehden_korkeus - jakopuu2));
				lasi2.setLoppupiste_y(muunnin(ovilehden_korkeus - jakopuu1
						- runkopuun_leveys_jakopuu));
				lasi2.laske_ja_aseta_mitta_y_koordinaateista(ovi);
				lasi2.setLasikorkeus(jakopuu2 - jakopuu1
						- runkopuun_leveys_jakopuu);
				lasi2.setLasileveys(ovilehden_leveys - 2
						* runkopuun_leveys_pystypuu);
				lasi2.setValoaukkoid(lasikoko.getFormID());
				kytketyn_muodot.add(lasi2);

				// jakopuu2
				Piirrettava_muoto jp2 = muodot.new Suora_pystykatkoviiva_paatymerkeilla_teksti_vasemmalla();
				jp2.setMuoto("suora_pystykatkoviiva_paatymerkeilla");
				jp2.setLoppupiste_y(muunnin(ovilehden_korkeus - jakopuu2));
				jp2.setAlkupiste_y(muunnin(ovilehden_korkeus - jakopuu2
						- runkopuun_leveys_jakopuu));
				jp2.laske_ja_aseta_mitta_y_koordinaateista(ovi);
				kytketyn_muodot.add(jp2);

				// lasi3
				Piirrettava_muoto lasi3 = muodot.new Suora_pystykatkoviiva_paatymerkeilla_teksti_vasemmalla();
				lasi3.setMuoto("suora_pystykatkoviiva_paatymerkeilla");
				lasi3.setLoppupiste_y(muunnin(ovilehden_korkeus - jakopuu2
						- runkopuun_leveys_jakopuu));
				lasi3.setAlkupiste_y(muunnin(ovilehden_korkeus
						- lasiaukkokorkeus));
				lasi3.laske_ja_aseta_mitta_y_koordinaateista(ovi);
				lasi3.setLasikorkeus(lasiaukkokorkeus - jakopuu2
						- runkopuun_leveys_jakopuu);
				lasi3.setLasileveys(ovilehden_leveys - 2
						* runkopuun_leveys_pystypuu);
				lasi3.setValoaukkoid(lasikoko.getFormID());
				kytketyn_muodot.add(lasi3);
			} else {

				// jakopuu1
				Piirrettava_muoto jp1 = muodot.new Suora_pystykatkoviiva_paatymerkeilla_teksti_vasemmalla();
				jp1.setMuoto("suora_pystykatkoviiva_paatymerkeilla");
				jp1.setLoppupiste_y(muunnin(ovilehden_korkeus - jakopuu1));
				jp1.setAlkupiste_y(muunnin(ovilehden_korkeus - jakopuu1
						- runkopuun_leveys_jakopuu));
				jp1.laske_ja_aseta_mitta_y_koordinaateista(ovi);
				kytketyn_muodot.add(jp1);

				// lasi2
				Piirrettava_muoto lasi2 = muodot.new Suora_pystykatkoviiva_paatymerkeilla_teksti_vasemmalla();
				lasi2.setMuoto("suora_pystykatkoviiva_paatymerkeilla");
				lasi2.setLoppupiste_y(muunnin(ovilehden_korkeus
						- lasiaukkokorkeus));
				lasi2.setAlkupiste_y(muunnin(ovilehden_korkeus - jakopuu1
						- runkopuun_leveys_jakopuu));
				lasi2.laske_ja_aseta_mitta_y_koordinaateista(ovi);
				lasi2.setLasikorkeus(lasiaukkokorkeus - jakopuu1
						- runkopuun_leveys_jakopuu);
				lasi2.setLasileveys(ovilehden_leveys - 2
						* runkopuun_leveys_pystypuu);
				lasi2.setValoaukkoid(lasikoko.getFormID());
				kytketyn_muodot.add(lasi2);
			}
		} else {
			// lasi1
			Piirrettava_muoto lasi1 = muodot.new Suora_pystykatkoviiva_paatymerkeilla_teksti_vasemmalla();
			lasi1.setMuoto("suora_pystykatkoviiva_paatymerkeilla");
			// lasi1.setAlkupiste_y(muunnin(ovilehden_korkeus -
			// lasiaukkokorkeus));
			lasi1.setAlkupiste_y(muunnin(ovilehden_korkeus - lasiaukkokorkeus));
			lasi1.setLoppupiste_y(muunnin(ovilehden_korkeus
					- runkopuun_leveys_vaakapuu));
			lasi1.laske_ja_aseta_mitta_y_koordinaateista(ovi);
			// lasi1.setLasikorkeus(lasiaukkokorkeus -
			// runkopuun_leveys_vaakapuu);
			lasi1.setLasikorkeus(lasiaukkokorkeus - runkopuun_leveys_vaakapuu);
			lasi1.setLasileveys(ovilehden_leveys - 2
					* runkopuun_leveys_pystypuu);
			lasi1.setValoaukkoid(lasikoko.getFormID());
			kytketyn_muodot.add(lasi1);
		}

		if (!TAYSLASINEN.KYLLA.equals(ovi.getTayslasinen())) {
		
			Piirrettava_muoto jp4 = muodot.new Suora_pystykatkoviiva_paatymerkeilla_teksti_vasemmalla();
			jp4.setMuoto("suora_pystykatkoviiva_paatymerkeilla");
			jp4.setLoppupiste_y(muunnin(ovilehden_korkeus - lasiaukkokorkeus));
			jp4.setAlkupiste_y(muunnin(ovilehden_korkeus - lasiaukkokorkeus
					- runkopuun_leveys_jakopuu));
			jp4.laske_ja_aseta_mitta_y_koordinaateista(ovi);
			kytketyn_muodot.add(jp4);

			// vapaa tila
			Piirrettava_muoto vapaa_mitta = muodot.new Suora_pystykatkoviiva_paatymerkeilla_teksti_vasemmalla();
			vapaa_mitta.setMuoto("suora_pystykatkoviiva_paatymerkeilla");
			vapaa_mitta.setLoppupiste_y(muunnin(ovilehden_korkeus
					- lasiaukkokorkeus - runkopuun_leveys_jakopuu));
			vapaa_mitta.setAlkupiste_y(runkopuun_leveys_vaakapuu);
			// }
			vapaa_mitta.laske_ja_aseta_mitta_y_koordinaateista(ovi);
			kytketyn_muodot.add(vapaa_mitta);
		}

		// vaakapuu2
		Piirrettava_muoto vp2 = muodot.new Suora_pystykatkoviiva_paatymerkeilla_teksti_vasemmalla();
		vp2.setMuoto("suora_pystykatkoviiva_paatymerkeilla");
		vp2.setLoppupiste_y(muunnin(runkopuun_leveys_vaakapuu));
		vp2.setAlkupiste_y(muunnin(0));
		vp2.laske_ja_aseta_mitta_y_koordinaateista(ovi);
		kytketyn_muodot.add(vp2);

	
		return kytketyn_muodot;
	}

	// public void alusta_kytketty_ovi(Ovi2 ovi){
	// HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId =
	// TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(Asetushallinta.hae_kaikki_ovimallikohtaiset_lasikoot(),
	// "ovimalli");
	// DB_Ovimallikohtaiset_piirtoasetukset ovimallikohtaiset_piirtoasetukset =
	// (DB_Ovimallikohtaiset_piirtoasetukset) hae_piirto_ohje(ovi);
	// if(ovimallikohtaiset_piirtoasetukset != null){
	// String ovimalli =
	// ovi.getDokumentin_kentat().get("ovimalli").getStringValue();
	// List<Tietokantaolio> ovimallikohtaiset_lasikoot =
	// lasikootByOvimalliId.get(ovimalli);
	// muodosta_piirrettavat_muodot2(ovimallikohtaiset_lasikoot, ovi,
	// ovimallikohtaiset_piirtoasetukset);
	// }
	// }

	public void piirra_ovi_muotoineen(PdfContentByte canvas, Ovi2 ovi,
			List<Tietokantaolio> ovimallikohtaiset_lasikoot) {
//		System.out.println("ovimallikohtaiset_lasikoot: " + ovimallikohtaiset_lasikoot.size());
		
		boolean piirra_lasit_myos = ovi.piirra_lasit_myos();
		KATISYYS katisyys = ovi.getOvikatisyys();
		if (RAKENNE.POA_SA.equals(ovi.getRakenne())
				|| Ovi2.sisaanavattava_karmi(ovi)) {
			if (KATISYYS.OIKEA.equals(ovi.getOvikatisyys())) {
				katisyys = KATISYYS.VASEN;
			}
			if (KATISYYS.VASEN.equals(ovi.getOvikatisyys())) {
				katisyys = KATISYYS.OIKEA;
			}
		}

		DB_Ovimallikohtaiset_piirtoasetukset ovimallikohtaiset_piirtoasetukset = (DB_Ovimallikohtaiset_piirtoasetukset) hae_piirto_ohje(ovi);
//		System.out.println("ovimallikohtaiset_piirtoasetukset: " + ovimallikohtaiset_piirtoasetukset);
		if(!piirra_lasit_myos){
			piirra_vakio_osat(canvas, ovi, katisyys);
		}
		else if (ovimallikohtaiset_piirtoasetukset != null) {

			// haetaan ja alustetaan piirrett‰v‰t muodot

			double lasiaukkokorkeus = ovi.getDokumentin_kentat().get(
					"lasiaukkokorkeus").getDoubleValue();
			// ei haeta muotoja umpinaisella parvekeovelle
			if (lasiaukkokorkeus < 0.1
					&& OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())) {
				muodosta_piirrettavat_muodot3(ovimallikohtaiset_lasikoot, ovi,
						ovimallikohtaiset_piirtoasetukset);
			} else {
				muodosta_piirrettavat_muodot2(ovimallikohtaiset_lasikoot, ovi,
						ovimallikohtaiset_piirtoasetukset);
			}

			List<Piirrettava_muoto> kayntioven_muodot = ovimallikohtaiset_piirtoasetukset
					.getPiirrettavat_muodot2();

			if (RAKENNE.KYTKETTY.equals(ovi.getRakenne())) {
				kayntioven_muodot = ovimallikohtaiset_piirtoasetukset_kytketty(
						kayntioven_muodot, ovi, ovimallikohtaiset_lasikoot
								.get(0));
			}
			// kayntioven_muodot.size());
			laske_kayntioven_mitat(ovi, ovimallikohtaiset_lasikoot,
					kayntioven_muodot, katisyys);

			List<Piirrettava_muoto> levikeoven_muodot = new Vector<Piirrettava_muoto>();
			if (PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())) {
				for (Piirrettava_muoto muoto : kayntioven_muodot) {
					levikeoven_muodot.add(muoto.kopioi());
				}
				laske_levikeoven_mitat(ovi, ovimallikohtaiset_lasikoot,
						levikeoven_muodot, katisyys);
			}
			// Poikkeus parvekeoville, piirret‰‰n levikkeenkin mitat
			if (PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())
					&& OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())) {
				for (Piirrettava_muoto muoto : kayntioven_muodot) {
					levikeoven_muodot.add(muoto.kopioi());
				}
				laske_levikeoven_mitat(ovi, ovimallikohtaiset_lasikoot,
						levikeoven_muodot, katisyys);
			}

			Tietokantaolio levikkeen_lasiaukko = null;
			if (PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
				DB_Ovikohtaiset_piirtoasetukset levikkeen_piirto_asetus = (DB_Ovikohtaiset_piirtoasetukset) TietokantaKasittely
						.hae_olio_nakymasta_hakusanalla(
								ovi.getFormID() + "levike",
								TIETOKANTALUOKKA.OVIKOHTAISET_PIIRTOASETUKSET,
								TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_PIIRTOASETUKSET,
								TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				levikkeen_lasiaukko = TietokantaKasittely
						.hae_olio_nakymasta_hakusanalla(
								ovi.getFormID() + "levike",
								TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET,
								TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET,
								TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				if (levikkeen_piirto_asetus != null
						&& levikkeen_lasiaukko != null) {

					muodosta_piirrettavat_muodot2(ovimallikohtaiset_lasikoot,
							ovi, levikkeen_piirto_asetus);
					DB_Ovikohtaiset_piirtoasetukset levikkeen_piirtoasetus = (DB_Ovikohtaiset_piirtoasetukset) levikkeen_piirto_asetus;
					levikkeen_piirtoasetus.tayta_kaikki_tiedot();
					levikeoven_muodot = levikkeen_piirtoasetus
							.getPiirrettavat_muodot2();
					laske_levikeoven_mitat(ovi, Arrays
							.asList(levikkeen_lasiaukko), levikeoven_muodot,
							katisyys);
				}
			}

			List<Piirrettava_muoto> kayntioven_ikkunat = new Vector<Piirrettava_muoto>();
			List<Piirrettava_muoto> kayntioven_alumiinit = new Vector<Piirrettava_muoto>();
			List<Piirrettava_muoto> levikeoven_ikkunat = new Vector<Piirrettava_muoto>();
			List<Piirrettava_muoto> levikeoven_alumiinit = new Vector<Piirrettava_muoto>();
			HashMap<String, Tietokantaolio> kayntioven_lasikootByFormID = TietokantaKasittelyHelper
					.muodosta_listasta_map(ovimallikohtaiset_lasikoot);

			for (Piirrettava_muoto m : kayntioven_muodot) {
				if (m.getMuoto().toLowerCase().contains("pysty")) {
				}
			}

			kayntioven_ikkunat = luo_ikkunat(kayntioven_lasikootByFormID,
					kayntioven_muodot, ovi, true);
			// kayntioven_alumiinit = luo_alumiinit(kayntioven_lasikootByFormID,
			// kayntioven_muodot, ovi);
			if (levikkeen_lasiaukko != null) {
				HashMap<String, Tietokantaolio> levikeoven_lasikootByFormID = TietokantaKasittelyHelper
						.muodosta_listasta_map(Arrays
								.asList(levikkeen_lasiaukko));
				for (Piirrettava_muoto levikkeen_muoto : levikeoven_muodot) {
					if (on_valoaukkomitta(levikkeen_muoto)) {
						levikkeen_muoto.setValoaukkoid(levikkeen_lasiaukko
								.getFormID());
					}
				}
				levikeoven_ikkunat = luo_ikkunat(levikeoven_lasikootByFormID,
						levikeoven_muodot, ovi, false);
			} else {
				levikeoven_ikkunat = luo_ikkunat(kayntioven_lasikootByFormID,
						levikeoven_muodot, ovi, false);
			}
			// }

			// piirret‰‰n
			piirra_vakio_osat(canvas, ovi, katisyys);

			if (OVILUOKKA.PANEELIOVI.equals(ovi.getOviluokka())) {
				KATISYYS kayntioven_katisyys = katisyys;
				KATISYYS levikeoven_katisyys = KATISYYS.EI_TUNNISTETTU;
				if (KATISYYS.OIKEA.equals(kayntioven_katisyys)) {
					levikeoven_katisyys = KATISYYS.VASEN;
				} else if (KATISYYS.VASEN.equals(kayntioven_katisyys)) {
					levikeoven_katisyys = KATISYYS.OIKEA;
				}
				for (Piirrettava_muoto piirrettava_muoto : kayntioven_muodot) {
					piirrettava_muoto.piirra(canvas, y_nolla);
				}
				for (Piirrettava_muoto piirrettava_muoto : levikeoven_muodot) {
					piirrettava_muoto.piirra(canvas, y_nolla);
				}
				for (Piirrettava_muoto piirrettava_muoto : kayntioven_ikkunat) {
					piirrettava_muoto.piirra(canvas, y_nolla);
					this
							.piirra_paneelioven_ikkunalle_kehikko(ovi, canvas,
									piirrettava_muoto, this
											.getKayntioven_leveys_kuvassa(),
									x_nolla
											+ this.hae_x_nolla_kayntiovi(ovi,
													katisyys),
									kayntioven_katisyys);
				}
				for (Piirrettava_muoto piirrettava_muoto : levikeoven_ikkunat) {
					piirrettava_muoto.piirra(canvas, y_nolla);
					this
							.piirra_paneelioven_ikkunalle_kehikko(ovi, canvas,
									piirrettava_muoto, this
											.getKayntioven_leveys_kuvassa(),
									x_nolla
											+ this.hae_x_nolla_levikeovi(ovi,
													katisyys),
									levikeoven_katisyys);
				}
			} else {
				for (Piirrettava_muoto piirrettava_muoto : kayntioven_muodot) {
					piirrettava_muoto.piirra(canvas, y_nolla);
				}
				for (Piirrettava_muoto piirrettava_muoto : levikeoven_muodot) {
					piirrettava_muoto.piirra(canvas, y_nolla);
				}
				for (Piirrettava_muoto piirrettava_muoto : kayntioven_ikkunat) {
					piirrettava_muoto.piirra(canvas, y_nolla);
				}
				for (Piirrettava_muoto piirrettava_muoto : levikeoven_ikkunat) {
					piirrettava_muoto.piirra(canvas, y_nolla);
				}
			}
			if (OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())) {
				for (Piirrettava_muoto piirrettava_muoto : kayntioven_alumiinit) {
					piirrettava_muoto.piirra(canvas, y_nolla);
				}
				for (Piirrettava_muoto piirrettava_muoto : levikeoven_alumiinit) {
					piirrettava_muoto.piirra(canvas, y_nolla);
				}
			}
		}
		// piirret‰‰n vakio mittatiedot
		piirra_ovilehden_vakio_mittatiedot(canvas, ovi, katisyys);
	}

	private void piirra_paneelioven_ikkunalle_kehikko(Ovi2 ovi,
			PdfContentByte canvas, Piirrettava_muoto piirrettava_muoto,
			float oven_leveys_kuvassa, int x_nolla2, KATISYYS katisyys) {
		
		List<String> yksi_ikkuna_45astetta = Arrays.asList("Krista");
		List<String> ikkunoita_vaakakehikolla_paksu_sivupuu = Arrays.asList(
				"Aarni", "Aatos");
		List<String> ikkunoita_vaakakehikolla_ohut_sivupuu = Arrays.asList(
				"Aapo", "Heidi");
		List<String> ikkunoita_pystykehikolla = Arrays.asList("Aaro");
		String ovimalli = ovi.getDokumenttiin_kuulumattomat_kentat().get(
				"ovimalli").getStringValue();
		int kehikon_vahvuus = 3;
		float puitteen_leveys_pysty = (float) (muuntosuhde * ovi
				.getDokumentin_kentat().get("runkopuun_leveys_pystypuu")
				.getDoubleValue());
		float puitteen_leveys_vaaka = (float) (muuntosuhde * ovi
				.getDokumentin_kentat().get("runkopuun_leveys_vaakapuu")
				.getDoubleValue());
		float ikkunan_vasen_reuna = x_nolla
				+ (float) (piirrettava_muoto.getAlkupiste_x());
		float ikkunan_oikea_reuna = x_nolla
				+ (float) (piirrettava_muoto.getLoppupiste_x());
		float ikkunan_vaakakeskilinja = (ikkunan_oikea_reuna + ikkunan_vasen_reuna) / 2;
		float ikkunan_ylareuna = y_nolla
				+ (float) piirrettava_muoto.getLoppupiste_y();
		float ikkunan_alareuna = y_nolla
				+ (float) piirrettava_muoto.getAlkupiste_y();
		float ikkunan_pystykeskilinja = (ikkunan_ylareuna + ikkunan_alareuna) / 2;
		if (ikkunoita_vaakakehikolla_ohut_sivupuu.contains(ovimalli)
				|| ikkunoita_vaakakehikolla_paksu_sivupuu.contains(ovimalli)) {
			// VAAKAVIIVAT
			canvas.moveTo(x_nolla2 + puitteen_leveys_pysty, ikkunan_ylareuna
					- kehikon_vahvuus);
			canvas
					.lineTo(x_nolla2 + oven_leveys_kuvassa
							- puitteen_leveys_pysty, ikkunan_ylareuna
							- kehikon_vahvuus);
			canvas.moveTo(x_nolla2 + puitteen_leveys_pysty, ikkunan_ylareuna);
			canvas.lineTo(x_nolla2 + oven_leveys_kuvassa
					- puitteen_leveys_pysty, ikkunan_ylareuna);

			canvas.moveTo(x_nolla2 + puitteen_leveys_pysty, ikkunan_alareuna
					+ kehikon_vahvuus);
			canvas
					.lineTo(x_nolla2 + oven_leveys_kuvassa
							- puitteen_leveys_pysty, ikkunan_alareuna
							+ kehikon_vahvuus);
			canvas.moveTo(x_nolla2 + puitteen_leveys_pysty, ikkunan_alareuna);
			canvas.lineTo(x_nolla2 + oven_leveys_kuvassa
					- puitteen_leveys_pysty, ikkunan_alareuna);

			if (ikkunoita_vaakakehikolla_ohut_sivupuu.contains(ovimalli)) {
				// LISƒPYSTYVIIVAT
				if (KATISYYS.OIKEA.equals(katisyys)) {
					canvas.moveTo(ikkunan_vasen_reuna - kehikon_vahvuus,
							ikkunan_ylareuna);
					canvas.lineTo(ikkunan_vasen_reuna - kehikon_vahvuus,
							ikkunan_alareuna);
					canvas.moveTo(ikkunan_oikea_reuna + kehikon_vahvuus,
							ikkunan_ylareuna);
					canvas.lineTo(ikkunan_oikea_reuna + kehikon_vahvuus,
							ikkunan_alareuna);
				}
				if (KATISYYS.VASEN.equals(katisyys)) {
					canvas.moveTo(ikkunan_vasen_reuna + kehikon_vahvuus,
							ikkunan_ylareuna);
					canvas.lineTo(ikkunan_vasen_reuna + kehikon_vahvuus,
							ikkunan_alareuna);
					canvas.moveTo(ikkunan_oikea_reuna - kehikon_vahvuus,
							ikkunan_ylareuna);
					canvas.lineTo(ikkunan_oikea_reuna - kehikon_vahvuus,
							ikkunan_alareuna);
				}
			}
		}
		if (ikkunoita_pystykehikolla.contains(ovimalli)) {
			// VAAKAVIIVAT
			canvas.moveTo(ikkunan_vasen_reuna, ikkunan_ylareuna);
			canvas.lineTo(ikkunan_oikea_reuna, ikkunan_ylareuna);
			canvas.moveTo(ikkunan_vasen_reuna, ikkunan_alareuna);
			canvas.lineTo(ikkunan_oikea_reuna, ikkunan_alareuna);

			// PYSTYVIIVAT
			canvas.moveTo(ikkunan_vasen_reuna, y_nolla + puitteen_leveys_vaaka);
			canvas.lineTo(ikkunan_vasen_reuna, y_nolla + korkeus
					- puitteen_leveys_vaaka);
			canvas.moveTo(ikkunan_vasen_reuna - kehikon_vahvuus, y_nolla
					+ puitteen_leveys_vaaka);
			canvas.lineTo(ikkunan_vasen_reuna - kehikon_vahvuus, y_nolla
					+ korkeus - puitteen_leveys_vaaka);

			canvas.moveTo(ikkunan_oikea_reuna, y_nolla + puitteen_leveys_vaaka);
			canvas.lineTo(ikkunan_oikea_reuna, y_nolla + korkeus
					- puitteen_leveys_vaaka);
			canvas.moveTo(ikkunan_oikea_reuna + kehikon_vahvuus, y_nolla
					+ puitteen_leveys_vaaka);
			canvas.lineTo(ikkunan_oikea_reuna + kehikon_vahvuus, y_nolla
					+ korkeus - puitteen_leveys_vaaka);
		}
		if (yksi_ikkuna_45astetta.contains(ovimalli)) {
			// VAAKAVIIVAT
			float r = (float) 1.2;
			float vaakaviiva = (float) (y_nolla + (piirrettava_muoto
					.getAlkupiste_y() + piirrettava_muoto.getLoppupiste_y()) / 2);
			float keskikohta_x = (float) (x_nolla + (piirrettava_muoto
					.getAlkupiste_x() + piirrettava_muoto.getLoppupiste_x()) / 2);
			float ikkunan_ristimitta_kuvassa = (float) (Math.sqrt(2)
					* piirrettava_muoto.getLasikorkeus() * muuntosuhde);
		
			float xmuutos = (float) (r + ikkunan_vaakakeskilinja
					- ikkunan_ristimitta_kuvassa / 2 - x_nolla2);
			float ymuutos = (float) (r + y_nolla + korkeus
					- ikkunan_pystykeskilinja - ikkunan_ristimitta_kuvassa / 2);
			canvas.moveTo(x_nolla2 + puitteen_leveys_pysty, vaakaviiva - r);
			canvas.lineTo(x_nolla2 + puitteen_leveys_pysty + xmuutos,
					vaakaviiva - r);
			canvas.moveTo(x_nolla2 + puitteen_leveys_pysty, vaakaviiva + r);
			canvas.lineTo(x_nolla2 + puitteen_leveys_pysty + xmuutos,
					vaakaviiva + r);

			canvas.moveTo(x_nolla2 + oven_leveys_kuvassa
					- puitteen_leveys_pysty, vaakaviiva - r);
			canvas.lineTo(x_nolla2 + oven_leveys_kuvassa
					- puitteen_leveys_pysty - xmuutos, vaakaviiva - r);
			canvas.moveTo(x_nolla2 + oven_leveys_kuvassa
					- puitteen_leveys_pysty, vaakaviiva + r);
			canvas.lineTo(x_nolla2 + oven_leveys_kuvassa
					- puitteen_leveys_pysty - xmuutos, vaakaviiva + r);

			// PYSTYVIIVAT
			canvas.moveTo(keskikohta_x - r, y_nolla + korkeus
					- puitteen_leveys_vaaka);
			canvas.lineTo(keskikohta_x - r, y_nolla + korkeus
					- puitteen_leveys_vaaka - ymuutos);
			canvas.moveTo(keskikohta_x + r, y_nolla + korkeus
					- puitteen_leveys_vaaka);
			canvas.lineTo(keskikohta_x + r, y_nolla + korkeus
					- puitteen_leveys_vaaka - ymuutos);
		}
		canvas.stroke();
	}

	private void piirra_vakio_osat(PdfContentByte canvas, Ovi2 ovi, KATISYYS katisyys) {
		if (ENUMS.PARIOVITIETO.EI_PARIOVI.equals(ovi.getPariovitieto())) {
			piirra_ovilehden_vakio_osat(canvas, katisyys, ovi, x_nolla,
					getKayntioven_leveys_kuvassa(), true);
		}
		if (ENUMS.PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi
				.getPariovitieto())) {
			if (ENUMS.KATISYYS.VASEN.equals(katisyys)) {
				// vasen ovi
				piirra_ovilehden_vakio_osat(canvas, KATISYYS.VASEN, ovi,
						x_nolla, getKayntioven_leveys_kuvassa(), true);
				// oikea ovi
				piirra_ovilehden_vakio_osat(canvas, KATISYYS.OIKEA, ovi,
						x_nolla + getKayntioven_leveys_kuvassa(),
						getLevikeoven_leveys_kuvassa(), false);
			}
			if (ENUMS.KATISYYS.OIKEA.equals(katisyys)) {
				// vasen ovi
				piirra_ovilehden_vakio_osat(canvas, KATISYYS.VASEN, ovi,
						x_nolla, getLevikeoven_leveys_kuvassa(), false);
				// oikea ovi
				piirra_ovilehden_vakio_osat(canvas, KATISYYS.OIKEA, ovi,
						x_nolla + getLevikeoven_leveys_kuvassa(),
						getKayntioven_leveys_kuvassa(), true);
			}
		}
		if (ENUMS.PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
			if (ENUMS.KATISYYS.VASEN.equals(katisyys)) {
				// vasen ovi
				piirra_ovilehden_vakio_osat(canvas, KATISYYS.VASEN, ovi,
						x_nolla, getKayntioven_leveys_kuvassa(), true);
				// levike
				piirra_ovilehden_vakio_osat(canvas, KATISYYS.OIKEA, ovi,
						x_nolla + getKayntioven_leveys_kuvassa(),
						getLevikeoven_leveys_kuvassa(), false);
			}
			if (ENUMS.KATISYYS.OIKEA.equals(katisyys)) {
				// vasen ovi
				piirra_ovilehden_vakio_osat(canvas, KATISYYS.OIKEA, ovi,
						x_nolla + getLevikeoven_leveys_kuvassa(),
						getKayntioven_leveys_kuvassa(), true);
				// levike
				piirra_ovilehden_vakio_osat(canvas, KATISYYS.VASEN, ovi,
						x_nolla, getLevikeoven_leveys_kuvassa(), false);
			}
		}
	}

	/**
	 * Tyolappu.xsp: kayntioven ovilehden alue kuvan koordinaateissa {x, y, leveys, korkeus, kahvan puoli},
	 * sama sijainti kuin piirra_vakio_osat piirtaa. Kahvan puoli: 1 = oikea reuna, -1 = vasen reuna, 0 = ei tiedossa.
	 * Katisyys kaannetaan kuten piirra_ovi_muotoineen-metodissa.
	 */
	public float[] kayntioven_alue(Ovi2 ovi) {
		KATISYYS katisyys = ovi.getOvikatisyys();
		if (RAKENNE.POA_SA.equals(ovi.getRakenne())
				|| Ovi2.sisaanavattava_karmi(ovi)) {
			if (KATISYYS.OIKEA.equals(ovi.getOvikatisyys())) {
				katisyys = KATISYYS.VASEN;
			}
			if (KATISYYS.VASEN.equals(ovi.getOvikatisyys())) {
				katisyys = KATISYYS.OIKEA;
			}
		}
		float kahva = 0;
		if (KATISYYS.VASEN.equals(katisyys)) {
			kahva = 1;
		}
		if (KATISYYS.OIKEA.equals(katisyys)) {
			kahva = -1;
		}
		return new float[] { x_nolla + hae_x_nolla_kayntiovi(ovi, katisyys),
				y_nolla, getKayntioven_leveys_kuvassa(), korkeus, kahva };
	}

	public int hae_x_nolla_kayntiovi(Ovi2 ovi, KATISYYS katisyys) {
		if (ENUMS.PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi
				.getPariovitieto())
				|| ENUMS.PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
			if (ENUMS.KATISYYS.VASEN.equals(katisyys)) {
				// oikea ovi
				return 0;
			}
			if (ENUMS.KATISYYS.OIKEA.equals(katisyys)) {
				// vasen ovi
				return getLevikeoven_leveys_kuvassa();
			}
		}
		return 0;
	}

	private int hae_x_nolla_levikeovi(Ovi2 ovi, KATISYYS katisyys) {
		if (ENUMS.PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi
				.getPariovitieto())
				|| ENUMS.PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
			if (ENUMS.KATISYYS.VASEN.equals(katisyys)) {
				// oikea ovi
				return getKayntioven_leveys_kuvassa();
			}
			if (ENUMS.KATISYYS.OIKEA.equals(katisyys)) {
				// vasen ovi
				return 0;
			}
		}
		return 0;
	}

	public void laske_levikeoven_mitat(Ovi2 ovi,
			List<Tietokantaolio> ovimallikohtaiset_lasikoot,
			List<Piirrettava_muoto> levikeoven_muodot, KATISYYS katisyys) {
		// double ovilehden_leveys_levikeovi =
		// ovi.getDokumentin_kentat().get("ovilehden_leveys_levikeovi").getDoubleValue();
		double ovilehden_korkeus = ovi.getDokumentin_kentat().get(
				"ovilehden_korkeus").getDoubleValue();

		if (ENUMS.PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi
				.getPariovitieto())
				|| ENUMS.PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
			if (ENUMS.KATISYYS.VASEN.equals(katisyys)) {
				// oikea ovi
				laske_mitat(levikeoven_leveys, ovilehden_korkeus,
						levikeoven_muodot, ovimallikohtaiset_lasikoot, ovi,
						KATISYYS.OIKEA, hae_x_nolla_levikeovi(ovi, katisyys),
						false);
				// laske_mitat(ovilehden_leveys_levikeovi, levikeoven_muodot,
				// ovimallikohtaiset_lasikoot, ovi, KATISYYS.OIKEA,
				// getKayntioven_leveys_kuvassa());
			}
			if (ENUMS.KATISYYS.OIKEA.equals(katisyys)) {
				// vasen ovi
				laske_mitat(levikeoven_leveys, ovilehden_korkeus,
						levikeoven_muodot, ovimallikohtaiset_lasikoot, ovi,
						KATISYYS.VASEN, hae_x_nolla_levikeovi(ovi, katisyys),
						false);
				// laske_mitat(ovilehden_leveys_levikeovi, levikeoven_muodot,
				// ovimallikohtaiset_lasikoot, ovi, KATISYYS.VASEN, 0);
			}
		}
	}

	public void laske_kayntioven_mitat(Ovi2 ovi,
			List<Tietokantaolio> ovimallikohtaiset_lasikoot,
			List<Piirrettava_muoto> kayntioven_muodot, KATISYYS katisyys) {
		// double ovilehden_leveys =
		// ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue();
		double ovilehden_korkeus = ovi.getDokumentin_kentat().get(
				"ovilehden_korkeus").getDoubleValue();

		laske_mitat(kayntioven_leveys, ovilehden_korkeus, kayntioven_muodot,
				ovimallikohtaiset_lasikoot, ovi, katisyys,
				hae_x_nolla_kayntiovi(ovi, katisyys), true);

	}

	private void piirra_runkopuut_paneeliovelle(Ovi2 ovi,
			PdfContentByte canvas, int leveys, int x_nolla) {

		// int leveys = (int)(ovileveys * muuntosuhde);
		int runkopuun_leveys_pystypuu = (int) (ovi.getDokumentin_kentat().get(
				"runkopuun_leveys_pystypuu").getDoubleValue() * muuntosuhde);
		int runkopuun_leveys_vaakapuu = (int) (ovi.getDokumentin_kentat().get(
				"runkopuun_leveys_vaakapuu").getDoubleValue() * muuntosuhde);

		// piirrett‰‰n vaakaviivat
		canvas.moveTo(x_nolla + runkopuun_leveys_pystypuu, y_nolla
				+ runkopuun_leveys_vaakapuu);
		canvas.lineTo(x_nolla + leveys - runkopuun_leveys_pystypuu, y_nolla
				+ runkopuun_leveys_vaakapuu);
		canvas.moveTo(x_nolla + runkopuun_leveys_pystypuu, y_nolla + korkeus
				- runkopuun_leveys_vaakapuu);
		canvas.lineTo(x_nolla + leveys - runkopuun_leveys_pystypuu, y_nolla
				+ korkeus - runkopuun_leveys_vaakapuu);

		// piirrett‰‰n pystyviivat
		canvas.moveTo(x_nolla + runkopuun_leveys_pystypuu, y_nolla);
		canvas.lineTo(x_nolla + runkopuun_leveys_pystypuu, y_nolla + korkeus);
		canvas.moveTo(x_nolla + leveys - runkopuun_leveys_pystypuu, y_nolla);
		canvas.lineTo(x_nolla + leveys - runkopuun_leveys_pystypuu, y_nolla
				+ korkeus);
	}

	private void piirra_jakopuut_paneeliovelle(Ovi2 ovi, PdfContentByte canvas,
			int leveys, int x_nolla) {
		double korkeus = ovi.getDokumentin_kentat().get("ovilehden_korkeus")
				.getDoubleValue();
		// int leveys = (int)(ovileveys * muuntosuhde);
		double runkopuun_leveys_pystypuu = ovi.getDokumentin_kentat().get(
				"runkopuun_leveys_pystypuu").getDoubleValue();
		double runkopuun_leveys_vaakapuu = ovi.getDokumentin_kentat().get(
				"runkopuun_leveys_vaakapuu").getDoubleValue();
		double runkopuun_leveys_jakopuu = ovi.getDokumentin_kentat().get(
				"runkopuun_leveys_jakopuu").getDoubleValue();
		int runkopuun_leveys_vaakapuu_suhteutettu = (int) (muuntosuhde * runkopuun_leveys_vaakapuu);
		List<String> yksi_ikkuna_puitteissa_kiinni = Arrays.asList("Klaara",
				"Rauha", "Riku");
		List<String> parvekeovet = Arrays.asList("Sis‰‰naukeava 1-lehtinen",
				"Ulosp‰in aukeava 1-lehtinen", "Kytketty",
				"Kytketty (ei myynniss‰)");
		List<String> ikkunattomat_paneeliovet = Arrays.asList("Pentti",
				"Pekka", "Santtu");

		String ovimalli = ovi.getDokumenttiin_kuulumattomat_kentat().get(
				"ovimalli").getStringValue();

		int vasen = x_nolla + (int) (muuntosuhde * runkopuun_leveys_pystypuu);
		int oikea = x_nolla
				+ (int) (leveys - muuntosuhde * runkopuun_leveys_pystypuu);

		// PIIRRET√Ñ√ÑN JAKOPUUT YKSI-IKKUNAISILLE PANEELIOVILLE
		if (yksi_ikkuna_puitteissa_kiinni.contains(ovimalli)) {
			double lasiaukkokorkeus = ovi.getDokumentin_kentat().get(
					"lasiaukkokorkeus").getDoubleValue();
			int ylimman_puitteen_alareuna = y_nolla
					+ (int) (muuntosuhde * (korkeus - 2
							* runkopuun_leveys_vaakapuu - lasiaukkokorkeus));
			int ylimman_puitteen_ylareuna = y_nolla
					+ (int) (muuntosuhde * (korkeus - 1
							* runkopuun_leveys_vaakapuu - lasiaukkokorkeus));
			canvas.moveTo(vasen, ylimman_puitteen_alareuna);
			canvas.lineTo(oikea, ylimman_puitteen_alareuna);
			canvas.moveTo(vasen, ylimman_puitteen_ylareuna);
			canvas.lineTo(oikea, ylimman_puitteen_ylareuna);
			if (ovi.getDokumentin_kentat().get("ovilehden_korkeus")
					.getDoubleValue()
					- lasiaukkokorkeus
					- ovi.getDokumentin_kentat().get(
							"runkopuun_leveys_vaakapuu").getDoubleValue()
					- ovi.getDokumentin_kentat()
							.get("runkopuun_leveys_jakopuu").getDoubleValue() > 600) {
				double etaisyys_alareunasta = 0;
				boolean on_potkupelti = false;
				for (Tietokantaolio lisavaruste : ovi.getSisalto().get(
						TIETOKANTALUOKKA.LISAVARUSTE)) {
					if (lisavaruste.getDokumenttiin_kuulumattomat_kentat().get(
							"valinta").getStringValue().contains("potkupelti")) {
						on_potkupelti = true;
						break;
					}
				}
				if (on_potkupelti) {
					etaisyys_alareunasta = ovi.getDokumentin_kentat().get(
							"ovilehden_korkeus").getDoubleValue()
							- ovi.getDokumentin_kentat().get(
									"runkopuun_leveys_jakopuu")
									.getDoubleValue() / 2;
				} else {
					double tyhjan_tilan_korkeus = ovi.getDokumentin_kentat()
							.get("ovilehden_korkeus").getDoubleValue()
							- ovi.getDokumentin_kentat().get(
									"runkopuun_leveys_vaakapuu")
									.getDoubleValue()
							* 2
							- ovi.getDokumentin_kentat().get(
									"runkopuun_leveys_jakopuu")
									.getDoubleValue() - lasiaukkokorkeus;
					etaisyys_alareunasta = ovi.getDokumentin_kentat().get(
							"runkopuun_leveys_vaakapuu").getDoubleValue()
							- ovi.getDokumentin_kentat().get(
									"runkopuun_leveys_jakopuu")
									.getDoubleValue()
							/ 2
							+ tyhjan_tilan_korkeus / 2;
				}
				double suhteellinen_etaisyys_alareunasta = etaisyys_alareunasta
						/ ovi.getDokumentin_kentat().get("ovilehden_korkeus")
								.getDoubleValue();
				int alaosan_kohta_kuvassa = y_nolla
						+ (int) (suhteellinen_etaisyys_alareunasta * korkeus * muuntosuhde);
				canvas.moveTo(vasen, alaosan_kohta_kuvassa);
				canvas.lineTo(oikea, alaosan_kohta_kuvassa);
				canvas.moveTo(vasen, alaosan_kohta_kuvassa
						+ runkopuun_leveys_vaakapuu_suhteutettu);
				canvas.lineTo(oikea, alaosan_kohta_kuvassa
						+ runkopuun_leveys_vaakapuu_suhteutettu);
			}
		}

		// PIIRRET√Ñ√ÑN JAKOPUUT IKKUNATTOMILLE PANEELIOVILLE
		if (ikkunattomat_paneeliovet.contains(ovimalli)
				|| parvekeovet.contains(ovimalli)) {
			double etaisyys_alareunasta = 0;
			double tyhjan_tilan_korkeus = 0;
			boolean on_potkupelti = false;
			for (Tietokantaolio lisavaruste : ovi.getSisalto().get(
					TIETOKANTALUOKKA.LISAVARUSTE)) {
				if (lisavaruste.getDokumenttiin_kuulumattomat_kentat().get(
						"valinta").getStringValue().contains("potkupelti")) {
					on_potkupelti = true;
					break;
				}
			}
			if (on_potkupelti) {
				etaisyys_alareunasta = 200 - ovi.getDokumentin_kentat().get(
						"runkopuun_leveys_jakopuu").getDoubleValue() / 2;
				tyhjan_tilan_korkeus = (ovi.getDokumentin_kentat().get(
						"ovilehden_korkeus").getDoubleValue()
						- ovi.getDokumentin_kentat().get(
								"runkopuun_leveys_vaakapuu").getDoubleValue()
						- ovi.getDokumentin_kentat().get(
								"runkopuun_leveys_jakopuu").getDoubleValue()
						* 2 - etaisyys_alareunasta) / 2;
				// etaisyys_alareunasta2 = etaisyys_alareunasta +
				// tyhjan_tilan_korkeus/2;
			} else {
				tyhjan_tilan_korkeus = (ovi.getDokumentin_kentat().get(
						"ovilehden_korkeus").getDoubleValue()
						- ovi.getDokumentin_kentat().get(
								"runkopuun_leveys_vaakapuu").getDoubleValue()
						* 2 - ovi.getDokumentin_kentat().get(
						"runkopuun_leveys_jakopuu").getDoubleValue() * 2) / 3;
				etaisyys_alareunasta = ovi.getDokumentin_kentat().get(
						"runkopuun_leveys_vaakapuu").getDoubleValue()
						+ tyhjan_tilan_korkeus;
			}
			double suhteellinen_etaisyys_alareunasta = etaisyys_alareunasta
					/ ovi.getDokumentin_kentat().get("ovilehden_korkeus")
							.getDoubleValue();
			int alaosan_kohta_kuvassa = y_nolla
					+ (int) (muuntosuhde * suhteellinen_etaisyys_alareunasta * korkeus);
		canvas.moveTo(vasen, alaosan_kohta_kuvassa);
			canvas.lineTo(oikea, alaosan_kohta_kuvassa);
			canvas.moveTo(vasen, alaosan_kohta_kuvassa
					+ runkopuun_leveys_vaakapuu_suhteutettu);
			canvas.lineTo(oikea, alaosan_kohta_kuvassa
					+ runkopuun_leveys_vaakapuu_suhteutettu);

			etaisyys_alareunasta = etaisyys_alareunasta
					+ tyhjan_tilan_korkeus
					+ ovi.getDokumentin_kentat()
							.get("runkopuun_leveys_jakopuu").getDoubleValue();
			suhteellinen_etaisyys_alareunasta = etaisyys_alareunasta
					/ ovi.getDokumentin_kentat().get("ovilehden_korkeus")
							.getDoubleValue();
			alaosan_kohta_kuvassa = y_nolla
					+ (int) (muuntosuhde * suhteellinen_etaisyys_alareunasta * korkeus);
			canvas.moveTo(vasen, alaosan_kohta_kuvassa);
			canvas.lineTo(oikea, alaosan_kohta_kuvassa);
			canvas.moveTo(vasen, alaosan_kohta_kuvassa
					+ runkopuun_leveys_vaakapuu_suhteutettu);
			canvas.lineTo(oikea, alaosan_kohta_kuvassa
					+ runkopuun_leveys_vaakapuu_suhteutettu);

		}
	}

	private void piirra_jakopuut_umpinaisille_parvekeoville(Ovi2 ovi,
			PdfContentByte canvas, int leveys, int x_nolla) {
		double korkeus = ovi.getDokumentin_kentat().get("ovilehden_korkeus")
				.getDoubleValue();
		// int leveys = (int)(ovileveys * muuntosuhde);
		double runkopuun_leveys_pystypuu = ovi.getDokumentin_kentat().get(
				"runkopuun_leveys_pystypuu").getDoubleValue();
		double runkopuun_leveys_vaakapuu = ovi.getDokumentin_kentat().get(
				"runkopuun_leveys_vaakapuu").getDoubleValue();
		double runkopuun_leveys_jakopuu = ovi.getDokumentin_kentat().get(
				"runkopuun_leveys_jakopuu").getDoubleValue();
		int runkopuun_leveys_vaakapuu_suhteutettu = (int) (muuntosuhde * runkopuun_leveys_vaakapuu);
		int runkopuun_leveys_jakopuu_suhteutettu = (int) (muuntosuhde * runkopuun_leveys_jakopuu);
		// List<String> yksi_ikkuna_puitteissa_kiinni = Arrays.asList("Klaara",
		// "Rauha", "Riku");
		List<String> ua_ja_sa_parvekeovet = Arrays.asList(
				"Sis‰‰naukeava 1-lehtinen", "Ulosp‰in aukeava 1-lehtinen");
		List<String> kytketyt_parvekeovet = Arrays.asList("Kytketty",
				"Kytketty (ei myynniss‰)");

		String ovimalli = ovi.getDokumenttiin_kuulumattomat_kentat().get(
				"ovimalli").getStringValue();

		int vasen = x_nolla + (int) (muuntosuhde * runkopuun_leveys_pystypuu);
		int oikea = x_nolla
				+ (int) (leveys - muuntosuhde * runkopuun_leveys_pystypuu);

		double jakopuu = ovi.getDokumentin_kentat().get("jakopuu")
				.getDoubleValue();
		String jakopuu_string = ovi.getDokumentin_kentat().get("jakopuu")
				.getStringValue();

		// PIIRRET√Ñ√ÑN JAKOPUUT IKKUNATTOMILLE PANEELIOVILLE
		if (ua_ja_sa_parvekeovet.contains(ovimalli)
				&& !"ei jakopuuta".equals(jakopuu_string.trim().toLowerCase())) {
			double etaisyys_alareunasta = 0;
			double tyhjan_tilan_korkeus = 0;

			// oletuksena asetetaan jakopuu keskelle
			tyhjan_tilan_korkeus = (ovi.getDokumentin_kentat().get(
					"ovilehden_korkeus").getDoubleValue()
					- ovi.getDokumentin_kentat().get(
							"runkopuun_leveys_vaakapuu").getDoubleValue() * 2 - ovi
					.getDokumentin_kentat().get("runkopuun_leveys_jakopuu")
					.getDoubleValue() * 1) / 2;

			// jos jakopuun paikka m‰‰ritetty niin menn‰‰n sen mukaan
			if (jakopuu > 0) {
				tyhjan_tilan_korkeus = ovi.getDokumentin_kentat().get(
						"ovilehden_korkeus").getDoubleValue()
						- ovi.getDokumentin_kentat().get(
								"runkopuun_leveys_vaakapuu").getDoubleValue()
//						- ovi.getDokumentin_kentat().get(
//								"runkopuun_leveys_jakopuu").getDoubleValue()
						- jakopuu;
			}

			etaisyys_alareunasta = ovi.getDokumentin_kentat().get(
					"runkopuun_leveys_vaakapuu").getDoubleValue()
					+ tyhjan_tilan_korkeus;

			double suhteellinen_etaisyys_alareunasta = etaisyys_alareunasta
					/ ovi.getDokumentin_kentat().get("ovilehden_korkeus")
							.getDoubleValue();
			int alaosan_kohta_kuvassa = y_nolla
					+ (int) (muuntosuhde * suhteellinen_etaisyys_alareunasta * korkeus);

			canvas.moveTo(vasen, alaosan_kohta_kuvassa);
			canvas.lineTo(oikea, alaosan_kohta_kuvassa);
			canvas.moveTo(vasen, alaosan_kohta_kuvassa
					+ runkopuun_leveys_jakopuu_suhteutettu);
			canvas.lineTo(oikea, alaosan_kohta_kuvassa
					+ runkopuun_leveys_jakopuu_suhteutettu);

		}

		if (kytketyt_parvekeovet.contains(ovimalli)
				&& TAYSLASINEN.KYLLA.equals(ovi.getTayslasinen())) {
			double etaisyys_alareunasta = 0;
			double jakopuu1 = ovi.getDokumentin_kentat().get("jakopuu")
					.getDoubleValue();

			if (jakopuu1 > 0) {
				etaisyys_alareunasta = ovi.getDokumentin_kentat().get(
						"ovilehden_korkeus").getDoubleValue()
						- jakopuu1 - runkopuun_leveys_jakopuu;
				double suhteellinen_etaisyys_alareunasta = etaisyys_alareunasta
						/ ovi.getDokumentin_kentat().get("ovilehden_korkeus")
								.getDoubleValue();
				int alaosan_kohta_kuvassa = y_nolla
						+ (int) (muuntosuhde
								* suhteellinen_etaisyys_alareunasta * korkeus);
				canvas.moveTo(vasen, alaosan_kohta_kuvassa);
				canvas.lineTo(oikea, alaosan_kohta_kuvassa);
				canvas.moveTo(vasen, alaosan_kohta_kuvassa
						+ runkopuun_leveys_jakopuu_suhteutettu);
				canvas.lineTo(oikea, alaosan_kohta_kuvassa
						+ runkopuun_leveys_jakopuu_suhteutettu);
			}
		}

		if (kytketyt_parvekeovet.contains(ovimalli)
				&& TAYSLASINEN.EI.equals(ovi.getTayslasinen())) {
			double etaisyys_alareunasta = 0;
			double jakopuu1 = ovi.getDokumentin_kentat().get("jakopuu")
					.getDoubleValue();
			double jakopuu2 = ovi.getDokumentin_kentat().get("jakopuu2")
					.getDoubleValue();
			double lasiaukkokorkeus = ovi.getDokumentin_kentat().get(
					"lasiaukkokorkeus").getDoubleValue();

			if (jakopuu1 > 0) {
				etaisyys_alareunasta = ovi.getDokumentin_kentat().get(
						"ovilehden_korkeus").getDoubleValue()
						- jakopuu1 - runkopuun_leveys_jakopuu;
				double suhteellinen_etaisyys_alareunasta = etaisyys_alareunasta
						/ ovi.getDokumentin_kentat().get("ovilehden_korkeus")
								.getDoubleValue();
				int alaosan_kohta_kuvassa = y_nolla
						+ (int) (muuntosuhde
								* suhteellinen_etaisyys_alareunasta * korkeus);
				canvas.moveTo(vasen, alaosan_kohta_kuvassa);
				canvas.lineTo(oikea, alaosan_kohta_kuvassa);
				canvas.moveTo(vasen, alaosan_kohta_kuvassa
						+ runkopuun_leveys_jakopuu_suhteutettu);
				canvas.lineTo(oikea, alaosan_kohta_kuvassa
						+ runkopuun_leveys_jakopuu_suhteutettu);
			}

			if (jakopuu2 > 0) {
				etaisyys_alareunasta = ovi.getDokumentin_kentat().get(
						"ovilehden_korkeus").getDoubleValue()
						- jakopuu2 - runkopuun_leveys_jakopuu;
				double suhteellinen_etaisyys_alareunasta = etaisyys_alareunasta
						/ ovi.getDokumentin_kentat().get("ovilehden_korkeus")
								.getDoubleValue();
				int alaosan_kohta_kuvassa = y_nolla
						+ (int) (muuntosuhde
								* suhteellinen_etaisyys_alareunasta * korkeus);
				canvas.moveTo(vasen, alaosan_kohta_kuvassa);
				canvas.lineTo(oikea, alaosan_kohta_kuvassa);
				canvas.moveTo(vasen, alaosan_kohta_kuvassa
						+ runkopuun_leveys_jakopuu_suhteutettu);
				canvas.lineTo(oikea, alaosan_kohta_kuvassa
						+ runkopuun_leveys_jakopuu_suhteutettu);
			}

			etaisyys_alareunasta = ovi.getDokumentin_kentat().get(
					"ovilehden_korkeus").getDoubleValue()
					- lasiaukkokorkeus - runkopuun_leveys_jakopuu;
			double suhteellinen_etaisyys_alareunasta = etaisyys_alareunasta
					/ ovi.getDokumentin_kentat().get("ovilehden_korkeus")
							.getDoubleValue();
			int alaosan_kohta_kuvassa = y_nolla
					+ (int) (muuntosuhde * suhteellinen_etaisyys_alareunasta * korkeus);
			canvas.moveTo(vasen, alaosan_kohta_kuvassa);
			canvas.lineTo(oikea, alaosan_kohta_kuvassa);
			canvas.moveTo(vasen, alaosan_kohta_kuvassa
					+ runkopuun_leveys_jakopuu_suhteutettu);
			canvas.lineTo(oikea, alaosan_kohta_kuvassa
					+ runkopuun_leveys_jakopuu_suhteutettu);
		}
	}

	private void piirra_jakopuut_parvekeovelle(Ovi2 ovi, PdfContentByte canvas,
			int leveys, int x_nolla) {
		double korkeus = ovi.getDokumentin_kentat().get("ovilehden_korkeus")
				.getDoubleValue();
		// int leveys = (int)(ovileveys * muuntosuhde);
		double runkopuun_leveys_pystypuu = ovi.getDokumentin_kentat().get(
				"runkopuun_leveys_pystypuu").getDoubleValue();
		double runkopuun_leveys_vaakapuu = ovi.getDokumentin_kentat().get(
				"runkopuun_leveys_vaakapuu").getDoubleValue();
		double runkopuun_leveys_jakopuu = ovi.getDokumentin_kentat().get(
				"runkopuun_leveys_jakopuu").getDoubleValue();
		List<String> ua_ja_sa_parvekeovet = Arrays.asList(
				"Sis‰‰naukeava 1-lehtinen", "Ulosp‰in aukeava 1-lehtinen");
		List<String> kytketyt_parvekeovet = Arrays.asList("Kytketty",
				"Kytketty (ei myynniss‰)");

		String ovimalli = ovi.getDokumenttiin_kuulumattomat_kentat().get(
				"ovimalli").getStringValue();

		int vasen = x_nolla + (int) (muuntosuhde * runkopuun_leveys_pystypuu);
		int oikea = x_nolla
				+ (int) (leveys - muuntosuhde * runkopuun_leveys_pystypuu);

		// PIIRRET√Ñ√ÑN JAKOPUUT YKSI-IKKUNAISILLE PARVEKEOVILLE
		if (ua_ja_sa_parvekeovet.contains(ovimalli)
				&& TAYSLASINEN.EI.equals(ovi.getTayslasinen())) {
			double lasiaukkokorkeus = ovi.getDokumentin_kentat().get(
					"lasiaukkokorkeus").getDoubleValue();
			int ylimman_puitteen_alareuna = y_nolla
					+ (int) (muuntosuhde * (korkeus - 1
							* runkopuun_leveys_vaakapuu - lasiaukkokorkeus));
			int ylimman_puitteen_ylareuna = y_nolla
					+ (int) (muuntosuhde * (korkeus - 1
							* runkopuun_leveys_vaakapuu - 1
							* runkopuun_leveys_jakopuu - lasiaukkokorkeus));
			canvas.moveTo(vasen, ylimman_puitteen_alareuna);
			canvas.lineTo(oikea, ylimman_puitteen_alareuna);
			canvas.moveTo(vasen, ylimman_puitteen_ylareuna);
			canvas.lineTo(oikea, ylimman_puitteen_ylareuna);
		}
	}

	private void piirra_kahva(PdfContentByte canvas, Ovi2 ovi,
			KATISYYS katisyys, int leveys, int x_nolla) {
		if (!RAKENNE.SAVUNPOISTOLUUKKU.equals(ovi.getRakenne())) {

			int kahvan_alaosa = y_nolla + korkeus / 2 - 3;
			int kahvan_ylaosa = y_nolla + korkeus / 2 + 3;
			int kahvan_y_sijainti_liukuovi = y_nolla + korkeus / 2;
			int kahvan_x_sijainti = x_nolla + 4;

			// saranat

			String pitkasulkija = ovi.getDokumentin_kentat()
					.get("pitkasulkija").getStringValue();
			// if("".equals(pitkasulkija.trim())){
			if(RAKENNE.LIUKUOVI.equals(ovi.getRakenne())){
				canvas.circle(kahvan_x_sijainti, kahvan_y_sijainti_liukuovi, 2);
			}
			else{
				if (Oviluonti.on_lc_ovi(ovi)) {
					if (ENUMS.KATISYYS.OIKEA.equals(katisyys)) {
						// kahva
						canvas.circle(kahvan_x_sijainti, kahvan_ylaosa, 2);
						canvas.circle(kahvan_x_sijainti, kahvan_alaosa, 2);
					}
					if (ENUMS.KATISYYS.VASEN.equals(katisyys)) {
						// kahva
						kahvan_x_sijainti = x_nolla + leveys - 4;
						canvas.circle(kahvan_x_sijainti, kahvan_ylaosa, 2);
						canvas.circle(kahvan_x_sijainti, kahvan_alaosa, 2);
					}
				} else {
					if (ENUMS.KATISYYS.OIKEA.equals(katisyys)) {
						// kahva
						canvas.rectangle(kahvan_x_sijainti - 2, y_nolla + korkeus
								/ 2 - 2, 4, 4);
					}
					if (ENUMS.KATISYYS.VASEN.equals(katisyys)) {
						// kahva
						kahvan_x_sijainti = x_nolla + leveys - 4;
						canvas.rectangle(kahvan_x_sijainti - 2, y_nolla + korkeus
								/ 2 - 2, 4, 4);
					}
				}
			}
		}
	}

	private void piirra_saranat(PdfContentByte canvas, Ovi2 ovi,
			KATISYYS katisyys, int leveys, int x_nolla) {
		if (!RAKENNE.SAVUNPOISTOLUUKKU.equals(ovi.getRakenne()) && !RAKENNE.LIUKUOVI.equals(ovi.getRakenne())) {

			int ylasaranan_alareuna = y_nolla + korkeus - 20;
			int alasaranan_alareuna = y_nolla + 12;
			int keskisaranan_alareuna = y_nolla + korkeus / 2 - 4;

			// saranat
			if (ENUMS.KATISYYS.OIKEA.equals(katisyys)) {

				// yl‰sarana
				canvas.rectangle((float) (x_nolla + leveys - 1),
						(float) (ylasaranan_alareuna), (float) 2, (float) 8);
				if (ovi.getDokumentin_kentat().get("sarana_lkm")
						.getDoubleValue() == 4) {
					canvas.rectangle((float) (x_nolla + leveys - 1),
							(float) (ylasaranan_alareuna - 16), (float) 2,
							(float) 8);
				}

				if (ovi.getDokumentin_kentat().get("sarana_lkm")
						.getDoubleValue() > 2) {
					// keskisarana
					canvas.rectangle((float) (x_nolla + leveys - 1),
							(float) (keskisaranan_alareuna), (float) 2,
							(float) 8);
				}

				// alasarana
				canvas.rectangle((float) (x_nolla + leveys - 1),
						(float) (alasaranan_alareuna), (float) 2, (float) 8);
			}
			if (ENUMS.KATISYYS.VASEN.equals(katisyys)) {

				// yl‰sarana
				canvas.rectangle((float) (x_nolla - 1),
						(float) (ylasaranan_alareuna), (float) 2, (float) 8);
				if (ovi.getDokumentin_kentat().get("sarana_lkm")
						.getDoubleValue() == 4) {
					canvas.rectangle((float) (x_nolla - 1),
							(float) (ylasaranan_alareuna - 16), (float) 2,
							(float) 8);
				}

				if (ovi.getDokumentin_kentat().get("sarana_lkm")
						.getDoubleValue() > 2) {
					// keskisarana
					canvas.rectangle((float) (x_nolla - 1),
							(float) (keskisaranan_alareuna), (float) 2,
							(float) 8);
				}

				// al‰sarana
				canvas.rectangle((float) (x_nolla - 1),
						(float) (alasaranan_alareuna), (float) 2, (float) 8);
			}
		}
	}

	private void piirra_kayntioven_tai_levikkeen_mittaviiva_ylareunaan(
			PdfContentByte canvas, Ovi2 ovi, KATISYYS katisyys) {

		int leveys = this.getKayntioven_leveys_kuvassa()
				+ this.getLevikeoven_leveys_kuvassa();

		// double levikkeen_ovilehden_leveys =
		// ovi.getDokumentin_kentat().get("ovilehden_leveys_levikeovi").getDoubleValue()
		// - ovi.getDokumentin_kentat().get("kyntesyvyys").getDoubleValue() + 1;
		// double kayntioven_ovilehden_leveys =
		// ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue();

		// alku ja loppuv‰k‰set
		canvas.moveTo(x_nolla, y_nolla + korkeus
				+ mittaviivan_etaisyys_kehikosta - vakasen_pituus);
		canvas.lineTo(x_nolla, y_nolla + korkeus
				+ mittaviivan_etaisyys_kehikosta + vakasen_pituus);

		canvas.moveTo(x_nolla + leveys, y_nolla + korkeus
				+ mittaviivan_etaisyys_kehikosta - vakasen_pituus);
		canvas.lineTo(x_nolla + leveys, y_nolla + korkeus
				+ mittaviivan_etaisyys_kehikosta + vakasen_pituus);

		if (ENUMS.KATISYYS.OIKEA.equals(katisyys)) {
			canvas.moveTo(x_nolla + this.getLevikeoven_leveys_kuvassa(),
					y_nolla + korkeus + mittaviivan_etaisyys_kehikosta);
			canvas.lineTo(x_nolla + leveys, y_nolla + korkeus
					+ mittaviivan_etaisyys_kehikosta);

			canvas.moveTo(x_nolla, y_nolla + korkeus
					+ mittaviivan_etaisyys_kehikosta);
			canvas.lineTo(x_nolla + this.getLevikeoven_leveys_kuvassa(),
					y_nolla + korkeus + mittaviivan_etaisyys_kehikosta);

			canvas.moveTo(x_nolla + this.getLevikeoven_leveys_kuvassa(),
					y_nolla + korkeus + mittaviivan_etaisyys_kehikosta
							- vakasen_pituus);
			canvas.lineTo(x_nolla + this.getLevikeoven_leveys_kuvassa(),
					y_nolla + korkeus + mittaviivan_etaisyys_kehikosta
							+ vakasen_pituus);

		}
		if (ENUMS.KATISYYS.VASEN.equals(katisyys)) {
			canvas.moveTo(x_nolla, y_nolla + korkeus
					+ mittaviivan_etaisyys_kehikosta);
			canvas.lineTo(x_nolla + this.getKayntioven_leveys_kuvassa(),
					y_nolla + korkeus + mittaviivan_etaisyys_kehikosta);

			canvas.moveTo(x_nolla + leveys, y_nolla + korkeus
					+ mittaviivan_etaisyys_kehikosta);
			canvas.lineTo(x_nolla + this.getKayntioven_leveys_kuvassa(),
					y_nolla + korkeus + mittaviivan_etaisyys_kehikosta);

			canvas.moveTo(x_nolla + this.getKayntioven_leveys_kuvassa(),
					y_nolla + korkeus + mittaviivan_etaisyys_kehikosta
							- vakasen_pituus);
			canvas.lineTo(x_nolla + this.getKayntioven_leveys_kuvassa(),
					y_nolla + korkeus + mittaviivan_etaisyys_kehikosta
							+ vakasen_pituus);
		}

		String ovilehden_leveys_kayntiovi = Formatointi
				.format4(kayntioven_leveys);
		
		double rakennekohtainen_levikevahennys = ovi.getDokumentin_kentat()
				.get("rakennekohtainen_levikevahennys").getDoubleValue();
		levikeoven_leveys = Math.ceil(levikeoven_leveys);
		if (RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())
				&& PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
			levikeoven_leveys += rakennekohtainen_levikevahennys;
		}
		if (RAKENNE.KERROSTASO_OVI_40.equals(ovi.getRakenne())
				&& PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
			levikeoven_leveys += rakennekohtainen_levikevahennys;
		}
		
		//UUSI LISƒYS SAMPO
		if (RAKENNE.KERROSTASO_OVI_77.equals(ovi.getRakenne())
				&& PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
			levikeoven_leveys += rakennekohtainen_levikevahennys;
		}
		String ovilehden_leveys_levikeovi = Formatointi
				.format4(levikeoven_leveys);

		if (OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())
				|| RAKENNE.MASSIIVIPUURAKENNE.equals(ovi.getRakenne())) {
			if (PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())
					|| PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
				double lisalimitys = ovi.getDokumentin_kentat().get(
						"lisalimitys").getDoubleValue();
				ovilehden_leveys_levikeovi = Formatointi.format4(this
						.getLevikeoven_leveys()
						- lisalimitys);
			}
		}
		
		if (ENUMS.KATISYYS.VASEN.equals(katisyys)) {
			int x_sijainti_vasen = x_nolla
					+ this.getKayntioven_leveys_kuvassa() / 2 - 8;
			int x_sijainti_oikea = x_nolla
					+ this.getKayntioven_leveys_kuvassa()
					+ this.getLevikeoven_leveys_kuvassa() / 2 - 8;
			kirjoita_string_vaaka(canvas, x_sijainti_vasen, y_nolla + korkeus
					+ mittaviivan_etaisyys_kehikosta + 4,
					ovilehden_leveys_kayntiovi);
			kirjoita_string_vaaka(canvas, x_sijainti_oikea, y_nolla + korkeus
					+ mittaviivan_etaisyys_kehikosta + 4,
					ovilehden_leveys_levikeovi);
		}
		if (ENUMS.KATISYYS.OIKEA.equals(katisyys)) {
			int x_sijainti_vasen = x_nolla
					+ this.getLevikeoven_leveys_kuvassa() / 2 - 8;
			int x_sijainti_oikea = x_nolla
					+ this.getLevikeoven_leveys_kuvassa()
					+ this.getKayntioven_leveys_kuvassa() / 2 - 8;
			kirjoita_string_vaaka(canvas, x_sijainti_oikea, y_nolla + korkeus
					+ mittaviivan_etaisyys_kehikosta + 4,
					ovilehden_leveys_kayntiovi);
			kirjoita_string_vaaka(canvas, x_sijainti_vasen, y_nolla + korkeus
					+ mittaviivan_etaisyys_kehikosta + 4,
					ovilehden_leveys_levikeovi);
		}

	}

	private void piirra_ovilehden_vakio_mittatiedot(PdfContentByte canvas,
			Ovi2 ovi, KATISYYS katisyys) {
		// double kayntioven_ovilehden_leveys =
		// ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue();

		// vasemman reunan mittaviiva v‰k‰sineen

		boolean harmonie78_poikkeava_levike = Liite_kokoonpanoluettelo_PDF
				.harmonie78_poikkeava_levike(ovi);

		canvas.moveTo(x_nolla - mittaviivan_etaisyys_kehikosta, y_nolla);
		canvas.lineTo(x_nolla - mittaviivan_etaisyys_kehikosta, y_nolla
				+ korkeus);

		canvas.moveTo(
				x_nolla - mittaviivan_etaisyys_kehikosta - vakasen_pituus,
				y_nolla);
		canvas.lineTo(
				x_nolla - mittaviivan_etaisyys_kehikosta + vakasen_pituus,
				y_nolla);

		canvas.moveTo(
				x_nolla - mittaviivan_etaisyys_kehikosta - vakasen_pituus,
				y_nolla + korkeus);
		canvas.lineTo(
				x_nolla - mittaviivan_etaisyys_kehikosta + vakasen_pituus,
				y_nolla + korkeus);

		// yl‰reunan mittaviiva v‰k‰sineen
		if (ENUMS.PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())
				|| ENUMS.PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi
						.getPariovitieto())) {
			piirra_kayntioven_tai_levikkeen_mittaviiva_ylareunaan(canvas, ovi,
					katisyys);
		} else {
			canvas.moveTo(x_nolla, y_nolla + korkeus
					+ mittaviivan_etaisyys_kehikosta);
			canvas.lineTo(x_nolla + this.getKayntioven_leveys_kuvassa(),
					y_nolla + korkeus + mittaviivan_etaisyys_kehikosta);

			canvas.moveTo(x_nolla, y_nolla + korkeus
					+ mittaviivan_etaisyys_kehikosta - vakasen_pituus);
			canvas.lineTo(x_nolla, y_nolla + korkeus
					+ mittaviivan_etaisyys_kehikosta + vakasen_pituus);

			canvas.moveTo(x_nolla + this.getKayntioven_leveys_kuvassa(),
					y_nolla + korkeus + mittaviivan_etaisyys_kehikosta
							- vakasen_pituus);
			canvas.lineTo(x_nolla + this.getKayntioven_leveys_kuvassa(),
					y_nolla + korkeus + mittaviivan_etaisyys_kehikosta
							+ vakasen_pituus);
		}

		// oven leveys teksti
		if (ENUMS.PARIOVITIETO.EI_PARIOVI.equals(ovi.getPariovitieto())) {
			String oviaukon_leveys = Formatointi.format4(kayntioven_leveys);
			// if(harmonie78_poikkeava_levike){
			// oviaukon_leveys = Formatointi.format4(kayntioven_leveys+1);
			// }
			if (RAKENNE.VALIOVI.equals(ovi.getRakenne())
					|| RAKENNE.VALIOVI_DB.equals(ovi.getRakenne())) {
				oviaukon_leveys = Formatointi.format4(kayntioven_leveys - 20);
				// if(harmonie78_poikkeava_levike){
				// oviaukon_leveys = Formatointi.format4(kayntioven_leveys+1);
				// }
			}
			int keskisijainti_x_suunnassa = x_nolla
					+ this.getKayntioven_leveys_kuvassa() / 2 - 8;
			kirjoita_string_vaaka(canvas, keskisijainti_x_suunnassa, y_nolla
					+ korkeus + mittaviivan_etaisyys_kehikosta + 4,
					oviaukon_leveys);
		}

		// oven korkeus teksti
		String oven_korkeus = Formatointi.format4(ovi.getDokumentin_kentat()
				.get("ovilehden_korkeus").getDoubleValue());
		if(RAKENNE.LIUKUOVI.equals(ovi.getRakenne())){
			oven_korkeus = Formatointi.format4(ovi.getDokumentin_kentat()
					.get("ovilehden_korkeus").getDoubleValue()+10);
		}
		if (harmonie78_poikkeava_levike) {
			oven_korkeus = Formatointi.format4(ovi.getDokumentin_kentat().get(
					"ovilehden_korkeus").getDoubleValue() + 3);
		}
		if (Oviluonti.on_sahkopieli(ovi)) {
//			double kayntivali = ovi.getDokumentin_kentat().get("kayntivali")
//					.getDoubleValue();
//			double ovilehden_korkeus = ovi.getDokumentin_kentat().get(
//					"ovilehden_korkeus").getDoubleValue();
//			double ovikorkeus = ovi.getDokumentin_kentat().get("ovikorkeus")
//					.getDoubleValue();
//			double karmin_pituus_pysty = ovi.getDokumentin_kentat().get(
//					"karmin_pituus_pysty").getDoubleValue();
//			double karmin_pituus_pysty_korjaus = ovikorkeus
//					- karmin_pituus_pysty;
//			double eristeen_korkeus = ovilehden_korkeus
//					- karmin_pituus_pysty_korjaus / 2 - kayntivali;
//			oven_korkeus = Formatointi.format4(eristeen_korkeus);
			Formatointi.format4(ovi.getDokumentin_kentat()
					.get("ovikorkeus").getDoubleValue());
		}

		int keskisijainti_y_suunnassa = y_nolla + korkeus / 2 - 8;
		kirjoita_string_pysty(canvas, x_nolla - mittaviivan_etaisyys_kehikosta
				- 4, keskisijainti_y_suunnassa, oven_korkeus);
	}

	public static void kirjoita_string_pysty(PdfContentByte canvas, float x,
			float y, String mitta) {
		try {
			float sinus = (float) Math.sin(Math.PI / 2);
			float cosinus = (float) Math.cos(Math.PI / 2);
			canvas.saveState();
			BaseFont bf = BaseFont.createFont();
			;
			canvas.beginText();
			canvas.setFontAndSize(bf, 7);
			canvas.setTextMatrix(cosinus, sinus, -sinus, cosinus, x, y);
			canvas.showText(mitta);
			canvas.endText();
			canvas.stroke();
			canvas.restoreState();
		} catch (DocumentException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public static void kirjoita_string_vaaka(PdfContentByte canvas, float x,
			float y, String mitta) {
		try {
			float sinus = (float) Math.sin(0);
			float cosinus = (float) Math.cos(0);
			canvas.saveState();
			BaseFont bf = BaseFont.createFont();
			;
			canvas.beginText();
			canvas.setFontAndSize(bf, 7);
			canvas.setTextMatrix(cosinus, sinus, -sinus, cosinus, x, y);
			canvas.showText(mitta);
			canvas.endText();
			canvas.stroke();
			canvas.restoreState();
		} catch (DocumentException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public static void kirjoita_string_vaaka_bold(PdfContentByte canvas,
			float x, float y, String mitta) {
		try {
			float sinus = (float) Math.sin(0);
			float cosinus = (float) Math.cos(0);
			canvas.saveState();
			BaseFont bf = BaseFont.createFont();
			canvas.beginText();
			canvas.setFontAndSize(bf, 9);
			canvas.setTextMatrix(cosinus, sinus, -sinus, cosinus, x, y);
			canvas.showText(mitta);
			canvas.endText();
			canvas.stroke();
			canvas.restoreState();
		} catch (DocumentException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public HashMap<String, HashMap<String, Piirrettava_muoto>> hae_liukuvamittaiset_lasit(
			Ovi2 ovi, List<Tietokantaolio> ovimallikohtaiset_lasikoot,
			Tietokantaolio levikkeen_lasiaukko) {

//		System.out.println("levikkeen_lasiaukko2: " + levikkeen_lasiaukko);
		DB_Ovimallikohtaiset_piirtoasetukset ovimallikohtaiset_piirtoasetukset = (DB_Ovimallikohtaiset_piirtoasetukset) hae_piirto_ohje(ovi);
		HashMap<String, HashMap<String, Piirrettava_muoto>> lasit_joissa_koko_muuttuva = new HashMap<String, HashMap<String, Piirrettava_muoto>>();

		if (ovimallikohtaiset_piirtoasetukset != null) {
//			System.out.println("ovimallikohtaiset_piirtoasetukset: " + ovimallikohtaiset_piirtoasetukset);
			
			// haetaan ja alustetaan piirrett‰v‰t muodot
			muodosta_piirrettavat_muodot2(ovimallikohtaiset_lasikoot, ovi,
					ovimallikohtaiset_piirtoasetukset);

			List<Piirrettava_muoto> kayntioven_muodot = ovimallikohtaiset_piirtoasetukset
					.getPiirrettavat_muodot2();

			laske_kayntioven_mitat(ovi, ovimallikohtaiset_lasikoot,
					kayntioven_muodot, ovi.getOvikatisyys());

			List<Piirrettava_muoto> levikeoven_muodot = new Vector<Piirrettava_muoto>();
			if (PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())) {
				for (Piirrettava_muoto muoto : kayntioven_muodot) {
					levikeoven_muodot.add(muoto.kopioi());
				}
				laske_levikeoven_mitat(ovi, ovimallikohtaiset_lasikoot,
						levikeoven_muodot, ovi.getOvikatisyys());
			}

			// Poikkeus parvekeoville
			if (OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())) {
				if (PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
					for (Piirrettava_muoto muoto : kayntioven_muodot) {
						levikeoven_muodot.add(muoto.kopioi());
					}
					laske_levikeoven_mitat(ovi, ovimallikohtaiset_lasikoot,
							levikeoven_muodot, ovi.getOvikatisyys());
				}
			}

//			System.out.println("levikkeen_lasiaukko3: " + levikkeen_lasiaukko);
			if (PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())
					&& levikkeen_lasiaukko == null) {
				DB_Ovikohtaiset_piirtoasetukset levikkeen_piirto_asetus = (DB_Ovikohtaiset_piirtoasetukset) TietokantaKasittely
						.hae_olio_nakymasta_hakusanalla(
								ovi.getFormID() + "levike",
								TIETOKANTALUOKKA.OVIKOHTAISET_PIIRTOASETUKSET,
								TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_PIIRTOASETUKSET,
								TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				levikkeen_lasiaukko = TietokantaKasittely
						.hae_olio_nakymasta_hakusanalla(
								ovi.getFormID() + "levike",
								TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET,
								TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET,
								TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);

				if (levikkeen_piirto_asetus != null
						&& levikkeen_lasiaukko != null) {
					muodosta_piirrettavat_muodot2(ovimallikohtaiset_lasikoot,
							ovi, levikkeen_piirto_asetus);
					DB_Ovikohtaiset_piirtoasetukset levikkeen_piirtoasetus = (DB_Ovikohtaiset_piirtoasetukset) levikkeen_piirto_asetus;
					levikkeen_piirtoasetus.tayta_kaikki_tiedot();
					levikeoven_muodot = levikkeen_piirtoasetus
							.getPiirrettavat_muodot2();
//					System.out.println("levikeoven_muodot: " + levikeoven_muodot.size());
					laske_levikeoven_mitat(ovi, Arrays
							.asList(levikkeen_lasiaukko), levikeoven_muodot,
							ovi.getOvikatisyys());
				}
			}

			List<Piirrettava_muoto> kayntioven_ikkunat = new Vector<Piirrettava_muoto>();
			List<Piirrettava_muoto> levikeoven_ikkunat = new Vector<Piirrettava_muoto>();
			List<Tietokantaolio> levikkeen_lasikoot = new Vector<Tietokantaolio>();
			
			if (ovimallikohtaiset_lasikoot.size() > 0
					|| levikkeen_lasiaukko != null) {
				HashMap<String, Tietokantaolio> kayntioven_lasikootByFormID = TietokantaKasittelyHelper
						.muodosta_listasta_map(ovimallikohtaiset_lasikoot);
				kayntioven_ikkunat = luo_ikkunat(kayntioven_lasikootByFormID,
						kayntioven_muodot, ovi, true);
				
				if (levikkeen_lasiaukko != null) {
					levikkeen_lasikoot.add(levikkeen_lasiaukko);
					HashMap<String, Tietokantaolio> levikeoven_lasikootByFormID = TietokantaKasittelyHelper
							.muodosta_listasta_map(levikkeen_lasikoot);

					DB_Ovikohtaiset_piirtoasetukset levikkeen_piirtoasetus = (DB_Ovikohtaiset_piirtoasetukset) TietokantaKasittely
							.hae_olio_nakymasta_hakusanalla(
									ovi.getFormID() + "levike",
									TIETOKANTALUOKKA.OVIKOHTAISET_PIIRTOASETUKSET,
									TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_PIIRTOASETUKSET,
									TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
					if(levikkeen_piirtoasetus!= null){

						muodosta_piirrettavat_muodot2(ovimallikohtaiset_lasikoot,
								ovi, levikkeen_piirtoasetus);
						
						levikeoven_muodot = levikkeen_piirtoasetus
						.getPiirrettavat_muodot2();
					}
					// 11.9.2026: Jos ovikohtaista levikkeen piirtoasetusta ei ole,
					// levikeoven_muodot sisaltaa jo kayntiovelta kopioidut muodot
					// (parvekeovi + levike). Kaytetaan niita, jotta levikkeen lasin
					// mitta ja lasitilausrivi tulostuvat.
					for (Piirrettava_muoto levikkeen_muoto : levikeoven_muodot) {
						if (on_valoaukkomitta(levikkeen_muoto)) {
							levikkeen_muoto.setValoaukkoid(levikkeen_lasiaukko
									.getFormID());
						}
					}
					levikeoven_ikkunat = luo_ikkunat(
							levikeoven_lasikootByFormID, levikeoven_muodot,
							ovi, false);
				} else {

				/*if (levikkeen_lasiaukko != null) {
					levikkeen_lasikoot.add(levikkeen_lasiaukko);
					HashMap<String, Tietokantaolio> levikeoven_lasikootByFormID = TietokantaKasittelyHelper
							.muodosta_listasta_map(levikkeen_lasikoot);

					DB_Ovikohtaiset_piirtoasetukset levikkeen_piirtoasetus = (DB_Ovikohtaiset_piirtoasetukset) TietokantaKasittely
							.hae_olio_nakymasta_hakusanalla(
									ovi.getFormID() + "levike",
									TIETOKANTALUOKKA.OVIKOHTAISET_PIIRTOASETUKSET,
									TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_PIIRTOASETUKSET,
									TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
					if(levikkeen_piirtoasetus!= null){

						muodosta_piirrettavat_muodot2(ovimallikohtaiset_lasikoot,
								ovi, levikkeen_piirtoasetus);
						
						levikeoven_muodot = levikkeen_piirtoasetus
						.getPiirrettavat_muodot2();
				for (Piirrettava_muoto levikkeen_muoto : levikeoven_muodot) {
					if (on_valoaukkomitta(levikkeen_muoto)) {
						levikkeen_muoto.setValoaukkoid(levikkeen_lasiaukko
								.getFormID());
					}
				}
//				System.out.println("levikeoven_muodot: " + levikeoven_muodot.size());
				levikeoven_ikkunat = luo_ikkunat(
						levikeoven_lasikootByFormID, levikeoven_muodot,
						ovi, false);
					}
//					System.out.println("levikeoven_ikkunat: " + levikeoven_ikkunat.size());
				} else {*/
					levikeoven_ikkunat = luo_ikkunat(
							kayntioven_lasikootByFormID, levikeoven_muodot,
							ovi, false);

				}
			}
			
			HashMap<String, Piirrettava_muoto> kayntioven_lasit = merkkaa_lasit_joissa_kokotieto_muuttuva(
					kayntioven_ikkunat, ovi, ovimallikohtaiset_lasikoot);
			HashMap<String, Piirrettava_muoto> levikeoven_lasit = merkkaa_lasit_joissa_kokotieto_muuttuva(
					levikeoven_ikkunat, ovi, levikkeen_lasikoot);
			lasit_joissa_koko_muuttuva.put("kayntiovi", kayntioven_lasit);
			lasit_joissa_koko_muuttuva.put("levikeovi", levikeoven_lasit);

		} else {
			lasit_joissa_koko_muuttuva.put("kayntiovi",
					new HashMap<String, Piirrettava_muoto>());
			lasit_joissa_koko_muuttuva.put("levikeovi",
					new HashMap<String, Piirrettava_muoto>());
		}

		return lasit_joissa_koko_muuttuva;
	}

	private static HashMap<String, Piirrettava_muoto> merkkaa_lasit_joissa_kokotieto_muuttuva(
			List<Piirrettava_muoto> piirrettavat_muodot, Ovi2 ovi,
			List<Tietokantaolio> ovimallikohtaiset_lasikoot) {
		HashMap<String, Piirrettava_muoto> lasit_joissa_koko_muuttuva = new HashMap<String, Piirrettava_muoto>();
		int i = 1;
		for (Piirrettava_muoto piirrettava_muoto : piirrettavat_muodot) {
			if (piirrettava_muoto.getLasikorkeus() > 0
					&& piirrettava_muoto.getLasileveys() > 0) {
				String valoaukkoid = piirrettava_muoto.getValoaukkoid();
				boolean lisataan = false;
				for (Tietokantaolio valoaukko : ovimallikohtaiset_lasikoot) {
					if (valoaukko.getFormID().equals(valoaukkoid)) {
						String kiinnitystyyppi = valoaukko
								.getDokumentin_kentat().get("kiinnitystyyppi")
								.getStringValue();
						if (Liite_kokoonpanoluettelo_PDF
								.liukuvamittainen(kiinnitystyyppi)) {
							lisataan = true;
							break;
						}
					}
				}
				if (lisataan) {
					lasit_joissa_koko_muuttuva.put(piirrettava_muoto
							.getValoaukkoid()
							+ "-" + i, piirrettava_muoto);
				}
			}
			++i;
		}
		return lasit_joissa_koko_muuttuva;
	}

	private void laske_mitat(double ovileveys, double ovikorkeus,
			List<Piirrettava_muoto> piirrettavat_muodot,
			List<Tietokantaolio> ovimallikohtaiset_lasikoot, Ovi2 ovi,
			KATISYYS katisyys, int x_muutos, boolean kayntiovi) {

		// mittojen laskenta

		if (!RAKENNE.KYTKETTY.equals(ovi.getRakenne())) {
			laske_lasien_lukitut_mitat(ovileveys, piirrettavat_muodot,
					ovimallikohtaiset_lasikoot, ovi, katisyys, x_muutos);
		}

		laske_kaavamitat(piirrettavat_muodot, ovi);
		if (PARIOVITIETO.EI_PARIOVI.equals(ovi.getPariovitieto())
				&& (RAKENNE.VALIOVI.equals(ovi.getRakenne()) || RAKENNE.VALIOVI_DB
						.equals(ovi.getRakenne()))) {
			laske_vapaat_mitat(ovileveys - 20, ovikorkeus, piirrettavat_muodot);
		} else {
			laske_vapaat_mitat(ovileveys, ovikorkeus, piirrettavat_muodot);
		}

		List<Piirrettava_muoto> vaakamuodot = new Vector<Piirrettava_muoto>();
		for (Piirrettava_muoto muoto : piirrettavat_muodot) {
			if ("suora_vaakakatkoviiva_paatymerkeilla".equals(muoto.getMuoto())) {
				vaakamuodot.add(muoto);
			}
		}

		laske_koordinaatit_vaaka(vaakamuodot, ovileveys, x_muutos);

		for (Piirrettava_muoto muoto : piirrettavat_muodot) {
			if ("suora_vaakakatkoviiva_paatymerkeilla".equals(muoto.getMuoto())) {
				if (KATISYYS.VASEN.equals(katisyys)) {
					muoto.setAlkupiste_x(ovileveys * muuntosuhde
							- muoto.getAlkupiste_x());
					muoto.setLoppupiste_x(ovileveys * muuntosuhde
							- muoto.getLoppupiste_x());
				}
			}
		}

		List<Piirrettava_muoto> pystymuodot = new Vector<Piirrettava_muoto>();
		for (Piirrettava_muoto muoto : piirrettavat_muodot) {
			if ("suora_pystykatkoviiva_paatymerkeilla".equals(muoto.getMuoto())) {
				pystymuodot.add(muoto);
			}
		}
		laske_koordinaatit_pysty(pystymuodot, x_muutos, katisyys);

		if (OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())
				|| RAKENNE.MASSIIVIPUURAKENNE.equals(ovi.getRakenne())) {
			if (PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())
					|| PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
				boolean lisalimita = true;
				double lisalimitys = ovi.getDokumentin_kentat().get(
						"lisalimitys").getDoubleValue();
				for (Piirrettava_muoto muoto : piirrettavat_muodot) {
					if ("suora_vaakakatkoviiva_paatymerkeilla".equals(muoto
							.getMuoto())) {
						if (!kayntiovi && lisalimita) {
							muoto.setMitta(ovi.getDokumentin_kentat().get(
									"runkopuun_leveys_pystypuu")
									.getDoubleValue());
							muoto.setMitta(ovi.getDokumentin_kentat().get(
									"runkopuun_leveys_pystypuu")
									.getDoubleValue()
									- lisalimitys);
							lisalimita = false;
						}
					}
				}
			}
		}
	}

	public double getKayntioven_leveys() {
		return kayntioven_leveys;
	}

	public void setKayntioven_leveys(double kayntioven_leveys) {
		this.kayntioven_leveys = kayntioven_leveys;
	}

	public double getLevikeoven_leveys() {
		return levikeoven_leveys;
	}

	public void setLevikeoven_leveys(double levikeoven_leveys) {
		this.levikeoven_leveys = levikeoven_leveys;
	}

}
