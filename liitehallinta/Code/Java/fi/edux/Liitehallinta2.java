package fi.edux;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Vector;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.Session;
import lotus.domino.View;

import testipackage.ENUMS;
import testipackage.Ovi2;
import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Basics;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;

public class Liitehallinta2 implements Serializable {
	private static final long serialVersionUID = 1L;

	public Ovi2 getOvi(String oviid) {
		List<Tietokantaolio> tilaukset = TietokantaKasittelyCustom
				.hae_tilaus_by_oviid(new HashSet<String>(Arrays.asList(oviid)));
		List<Tietokantaolio> sarjoitetut_ovet = Apufunktiot
				.tayta_sarjoitettu_ovi(tilaukset, oviid);
		for (Tietokantaolio ovi : sarjoitetut_ovet) {
			if (ovi.getFormID().equals(oviid)) {
				Ovi2 o = (Ovi2) ovi;
				return o;
			}
		}
		return null;
	}

	public void kokoonpanoluetteloPDF2(String oviid) {
		try {
//			String oviid = this.hae_oviid_viivakoodilla(viivakoodi);
			List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat = TietokantaKasittely
					.hae_kaikki_oliot_nakymasta(
							TIETOKANTALUOKKA.LASIRAKENNETIEDOT,
							TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_KAIKKI,
							TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			List<Tietokantaolio> lasirakennetiedot_kaikki_uudet = TietokantaKasittely
					.hae_kaikki_oliot_nakymasta(
							TIETOKANTALUOKKA.LASIRAKENNETIEDOT,
							TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_YHDISTETTY,
							TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			Ovi2 ovi = this.getOvi(oviid);
			if (ovi != null) {
				List<Ovi2> valitut_ovet = Arrays.asList(ovi);
				Liite_kokoonpanoluettelo_PDF.kokoonpanoluettelo(valitut_ovet,
						lasirakennetiedot_kaikki_uudet,
						lasirakennetiedot_kaikki_vanhat);
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void kokoonpanoluetteloPDF(String viivakoodi) {
		try {
			String oviid = this.hae_oviid_viivakoodilla(viivakoodi);
			List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat = TietokantaKasittely
					.hae_kaikki_oliot_nakymasta(
							TIETOKANTALUOKKA.LASIRAKENNETIEDOT,
							TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_KAIKKI,
							TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			List<Tietokantaolio> lasirakennetiedot_kaikki_uudet = TietokantaKasittely
					.hae_kaikki_oliot_nakymasta(
							TIETOKANTALUOKKA.LASIRAKENNETIEDOT,
							TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_YHDISTETTY,
							TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			Ovi2 ovi = this.getOvi(oviid);
			if (ovi != null) {
				List<Ovi2> valitut_ovet = Arrays.asList(ovi);
				Liite_kokoonpanoluettelo_PDF.kokoonpanoluettelo(valitut_ovet,
						lasirakennetiedot_kaikki_uudet,
						lasirakennetiedot_kaikki_vanhat);
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public String hae_oviid_viivakoodilla(String viivakoodi) {

		Basics p = new Basics();
		Session session = p.getSession();
		Database aikatauludb = null;
		View view1 = null;
		Document ovidoc = null;
		try {
			aikatauludb = session.getDatabase("", "Edux/ovihallinta.nsf");
			view1 = aikatauludb.getView("ovetbyViivakoodi");
			view1.setAutoUpdate(false);
			// Database tuotantodb = p.getDatabase();
			// Database tuotantodb = session.getDatabase("",
			// "edux/tuotanto.nsf");
			// if (tuotanto) {
			// db = new Basics().getDatabase();
			// } else {
			// }

			ovidoc = view1.getDocumentByKey(viivakoodi, true);
			if (ovidoc != null) {
				String oviid = ovidoc.getItemValueString("oviid");
				return oviid;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(ovidoc, view1, aikatauludb);
		return null;
	}

	public void karmitarraPDF_sarjalle(String tilaussarjaid) {
		List<Tietokantaolio> kaikki_tilaussarjat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA, TietokantaluokatTuotannon_ohjaus.VIEW_TILAUSSARJABYTILAUSSAJAID, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		
		String sarjan_nimi = "-";
//		List<Tietokantaolio> tslist = this.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA);
		HashMap<String,Tietokantaolio> tsmap = TietokantaKasittelyHelper.muodosta_listasta_map(kaikki_tilaussarjat);
		Tietokantaolio ts = tsmap.get(tilaussarjaid);
		if(ts != null){
			sarjan_nimi = ts.getDokumentin_kentat().get("nimi").getStringValue();
		}
		List<Ovi2> naytettavat_ovet = new Vector<Ovi2>();
		List<Tietokantaolio> sarjoitetut_ovet = Apufunktiot
				.tayta_sarjoitetut_ovet_uusi(tilaussarjaid,sarjan_nimi);
		for (Tietokantaolio sarjoitettu_ovi : sarjoitetut_ovet) {

			Ovi2 ovi = (Ovi2) sarjoitettu_ovi;
			if (!ENUMS.OVILUOKKA.EI_TUNNISTETTU.equals(ovi.getOviluokka())) {
				naytettavat_ovet.add((Ovi2)ovi);
			}
		}
		Collections.sort(naytettavat_ovet,
				Apufunktiot.Comparators.OVILAJITTELU_TILAUSNUMEROLLA2);
		Liite_pakettitarrat_PDF.tulosta_karmitarra_pieni2(naytettavat_ovet);
	}

	public void karmitarraPDF(String viivakoodi) {
		String oviid = this.hae_oviid_viivakoodilla(viivakoodi);
		if(oviid != null){
			try {
				Ovi2 ovi = this.getOvi(oviid);
				if (ovi != null) {
					List<Ovi2> valitut_ovet = Arrays.asList(ovi);
					Liite_pakettitarrat_PDF.tulosta_karmitarra_pieni(false, valitut_ovet,
							"fi");
				}
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}
}
