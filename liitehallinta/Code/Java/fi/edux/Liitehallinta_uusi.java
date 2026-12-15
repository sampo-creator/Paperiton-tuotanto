package fi.edux;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Vector;

import javax.faces.context.FacesContext;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.Session;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;

import com.ibm.xsp.designer.context.XSPContext;

import testipackage.ENUMS;
import testipackage.Ovi2;
import testipackage.Oviluonti;
import testipackage.ENUMS.OVILUOKKA;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.TietokantaluokatVarastohallinta;
import fi.customer.notesorm.Tietokantaoliovalinta;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus.DB_Ovimallikohtaiset_lasikoot;
import fi.customer.notesorm.TietokantaluokatVarastohallinta.Saldovahennys;
import fi.customer.notesorm.TietokantaluokatVarastohallinta.Varastoartikkeli;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Basics;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.Kayttoliittymamalli;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;
import fi.sentatel.notesorm.TietokantaKasittely.TIETOKANTALUOKKA_ASETUS;

public class Liitehallinta_uusi extends Kayttoliittymamalli implements Serializable {
	private static final long serialVersionUID = 1L;

	// ///////////////////////////
	// MUUTTUJIEN MÔøΩÔøΩRITTELY ALKAA
	// ///////////////////////////

	double kplsumma;
	
	public double getKplsumma() {
		return kplsumma;
	}

	public void setKplsumma(double kplsumma) {
		this.kplsumma = kplsumma;
	}

	List<Tietokantaolio> naytettavat_ovet;
	
	public void haku(String tilaussarjaid){
//		List<String> hakusanat = new ArrayList<String>();
//		TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanoilla(hakusanat,TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
//		List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat = TietokantaKasittely
//		.hae_kaikki_oliot_nakymasta(
//				TIETOKANTALUOKKA.LASIRAKENNETIEDOT,
//				TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_KAIKKI,
//				TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
//		List<Tietokantaolio> lasirakennetiedot_kaikki_uudet = TietokantaKasittely
//		.hae_kaikki_oliot_nakymasta(
//				TIETOKANTALUOKKA.LASIRAKENNETIEDOT,
//				TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_YHDISTETTY,
//				TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
//		HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(Asetushallinta.hae_kaikki_ovimallikohtaiset_lasikoot(), "ovimalli");

		List<Tietokantaolio> naytettavat_ovet = new Vector<Tietokantaolio>();
		if(tilaussarjaid != null && !"".equals(tilaussarjaid)){
			String sarjan_nimi = "-";
			List<Tietokantaolio> tslist = this.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA);
			HashMap<String,Tietokantaolio> tsmap = TietokantaKasittelyHelper.muodosta_listasta_map(tslist);
			Tietokantaolio ts = tsmap.get(tilaussarjaid);
			if(ts != null){
				sarjan_nimi = ts.getDokumentin_kentat().get("nimi").getStringValue();
			}
			List<Tietokantaolio> sarjoitetut_ovet = Apufunktiot
					.tayta_sarjoitetut_ovet_uusi(tilaussarjaid,sarjan_nimi);
			
	
			//Haetaan keh‰tiedot varaston automaattiv‰hennyst‰ varten
			List<Tietokantaolio> varastoartikkelit = this.getSisalto().get(TIETOKANTALUOKKA.VARASTOARTIKKELI);
			HashMap<String,Tietokantaolio> varastoartikkelit_by_kehakoodi = new HashMap<String,Tietokantaolio>();
			for(Tietokantaolio varastoartikkeli: varastoartikkelit){
				String kehakoodi = varastoartikkeli.getDokumentin_kentat().get("kehakoodi").getStringValue();
				varastoartikkelit_by_kehakoodi.put(kehakoodi, varastoartikkeli);
			}
			Liite_kehatilaus_EXCEL2.hae_kehatiedot_varastoohjelmaa_varten(sarjoitetut_ovet, varastoartikkelit_by_kehakoodi);
			
			
			for (Tietokantaolio sarjoitettu_ovi : sarjoitetut_ovet) {
	
				Ovi2 ovi = (Ovi2) sarjoitettu_ovi;
				if (!ENUMS.OVILUOKKA.EI_TUNNISTETTU.equals(ovi.getOviluokka())) {
					naytettavat_ovet.add(ovi);
				}
			}
			Collections.sort(naytettavat_ovet,
				Apufunktiot.Comparators.OVILAJITTELU_TILAUSNUMEROLLA2);
		}
		this.getSisalto().put(TIETOKANTALUOKKA.OVI, naytettavat_ovet);
	}

	@SuppressWarnings("unchecked")
	public List<Tietokantaolio> getNaytettavat_ovet() {
		Map<String, String> viewScope = FacesContext.getCurrentInstance()
				.getViewRoot().getViewMap();
		if (naytettavat_ovet == null) {
			String valittu_tilausnumero = (String) viewScope
					.get("valittu_tilausnumero");
			if (valittu_tilausnumero == null) {
				valittu_tilausnumero = "Kaikki";
			}
			String valittu_merkki = (String) viewScope.get("valittu_merkki");
			if (valittu_merkki == null) {
				valittu_merkki = "Kaikki";
			}
			String valittu_vuosi = (String) viewScope.get("valittu_vuosi");
			if (valittu_vuosi == null) {
				valittu_vuosi = "Kaikki";
			}
			String valittu_viikko = (String) viewScope.get("valittu_viikko");
			if (valittu_viikko == null) {
				valittu_viikko = "Kaikki";
			}
			String valittu_oviluokka = (String) viewScope
					.get("valittu_oviluokka");
			if (valittu_oviluokka == null) {
				valittu_oviluokka = "Kaikki";
			}
			String valittu_rakenne = (String) viewScope.get("valittu_rakenne");
			if (valittu_rakenne == null) {
				valittu_rakenne = "Kaikki";
			}
			String valittu_tilaussarjaid = (String) viewScope
					.get("valittu_tilaussarjaid");
			if (valittu_tilaussarjaid == null) {
				// valittu_tilaussarjaid = "Kaikki";
				if (this.getValintalistat().get("tilaussarjalista").size() > 0) {
					String valinta = this.getValintalistat().get(
							"tilaussarjalista").get(0);
					valittu_tilaussarjaid = valinta.substring(valinta
							.indexOf("|") + 1, valinta.length());
				} else {
					return new Vector<Tietokantaolio>();
				}
			}
			String valittu_ulkovari = (String) viewScope
					.get("valittu_ulkovari");
			if (valittu_ulkovari == null) {
				valittu_ulkovari = "Kaikki";
			}
			naytettavat_ovet = this.ovihaku(valittu_tilausnumero,
					valittu_merkki, valittu_vuosi, valittu_viikko,
					valittu_oviluokka, valittu_rakenne, valittu_tilaussarjaid);
		}
		return naytettavat_ovet;
	}

	public void setNaytettavat_ovet(List<Tietokantaolio> naytettavat_ovet) {
		this.naytettavat_ovet = naytettavat_ovet;
	}

	private String virheviesti;

	public String getVirheviesti() {
		if (virheviesti == null) {
			virheviesti = "";
		}
		return virheviesti;
	}

	public void setVirheviesti(String virheviesti) {
		this.virheviesti = virheviesti;
	}

	// /////////////////////////////
	// MUUTTUJIEN MÔøΩÔøΩRITTELY PÔøΩÔøΩTTYY
	// /////////////////////////////

	// ////////////////////////////
	// FUNKTIOIDEN MÔøΩÔøΩRITTELY ALKAA
	// ////////////////////////////

	// public void MYSQL_loki(){
	// try{
	// MYSQL_siirtotiedosto.tulosta_oven_tiedot_konsoliin();
	// }catch (Exception e) {
	// // TODO Auto-generated catch block
	// e.printStackTrace();
	// }
	// }

	public void lisaa_kenttia_offerrow_tauluun() {
		try {
			MYSQL_siirtotiedosto.lisaa_kentat_oven_ajettuja_mittoja_varten();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void blankRefresh() {
		// System.out.println("blankRefresh: ");
	}

	public void tyhjenna_tilassarjat() {
		Database db = null;
		ViewEntry lokivec = null;
		ViewEntry next_vec = null;
		ViewEntryCollection vec = null;
		View view = null;
		Calendar year_ago = Calendar.getInstance();
		year_ago.add(Calendar.MONTH, -12);
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		try {
			db = new Basics().getDatabase();
			view = db.getView("TilaussarjatByTilaussarjaID");
			vec = view.getAllEntries();
			lokivec = vec.getFirstEntry();
			while (lokivec != null) {
				if (lokivec.isDocument()) {
					Document lokidoc = lokivec.getDocument();
					Calendar created = Calendar.getInstance();
					created
							.setTime(lokidoc.getInitiallyModified()
									.toJavaDate());
					if (created.before(year_ago)) {
						lokidoc.replaceItemValue("vanha", "Kyll‰");
						lokidoc.save();
						lokidoc.recycle();
					}
				}
				next_vec = vec.getNextEntry(lokivec);
				lokivec.recycle();
				lokivec = next_vec;
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(lokivec, next_vec, vec, view, db);
	}

	public String etsi_oven_tilaussarja_uusi(String tilausnumero) {
		String info = "";
//		List<String> sarjat = new Vector<String>();
		List<String> sarjaidt = TietokantaKasittelyCustom.hae_tilaussarjaa_tilausnumerolla(tilausnumero);
		HashMap<String,Tietokantaolio> map = TietokantaKasittelyHelper.muodosta_listasta_map(this.getSisalto().get(TIETOKANTALUOKKA.TILAUSSARJA));
		for (String sarjaid: sarjaidt) {
			Tietokantaolio sarja = map.get(sarjaid);
			if(sarja != null){
				info += sarja.getDokumentin_kentat().get("nimi").getStringValue();
				info += ", ";
			}
		} 
		return info;
	}

	public void MYSQL_siirtotiedosto() {
		try {

			List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
			ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
			Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
			for (int i = 0; i < ovilista.size(); ++i) {
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if (ovi.getDokumentin_kentat().get("valittu").getStringValue()
						.equals("Kyll‰")) {
					valitut_ovet.add(ovi);
				}
			}
			if (valitut_ovet.size() > 0) {
				MYSQL_siirtotiedosto.laheta_tiedot(valitut_ovet);
				this.setVirheviesti("");
			} else {
				this.setVirheviesti("Valitse ainakin yksi ovi!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void siirra_tilaukset_tuotantoon() {
		try {

			List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
			ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
			// Vector<Ovi2> valitut_paneeliovet = new Vector<Ovi2>();
			Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
			for (int i = 0; i < ovilista.size(); ++i) {
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if (ovi.getDokumentin_kentat().get("valittu").getStringValue()
						.equals("Kyll‰")) {
					valitut_ovet.add(ovi);
				}
			}
			if (valitut_ovet.size() > 0) {
				Liite_kansilehti_PDF.siirra_tilaukset_tuotantoon(valitut_ovet);
				this.setVirheviesti("Tilaukset siirretty tuotantoon!");
			} else {
				this.setVirheviesti("Valitse ainakin yksi ovi!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void maalitilaus_EXCEL() {
		try {

			List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
			ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
			// Vector<Ovi2> valitut_paneeliovet = new Vector<Ovi2>();
			Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
			for (int i = 0; i < ovilista.size(); ++i) {
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if (ovi.getDokumentin_kentat().get("valittu").getStringValue()
						.equals("Kyll‰")) {
					valitut_ovet.add(ovi);
				}
			}
			if (valitut_ovet.size() > 0) {
				Liite_maalitilaus_EXCEL.tulosta(valitut_ovet);
				this.setVirheviesti("");
			} else {
				this.setVirheviesti("Valitse ainakin yksi ovi!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void potkupeltitilaus_EXCEL() {
		try {

			List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
			ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
			Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
			for (int i = 0; i < ovilista.size(); ++i) {
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if (ovi.getDokumentin_kentat().get("valittu").getStringValue()
						.equals("Kyll‰")) {
					valitut_ovet.add(ovi);
				}
			}
			if (valitut_ovet.size() > 0) {
				Liite_potkupeltitilaus_EXCEL.tulosta(valitut_ovet);
				this.setVirheviesti("");
			} else {
				this.setVirheviesti("Valitse ainakin yksi ovi!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void kansilehtiPDF() {
		try {

			List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
			ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
			// Vector<Ovi2> valitut_paneeliovet = new Vector<Ovi2>();
			Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
			for (int i = 0; i < ovilista.size(); ++i) {
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if (ovi.getDokumentin_kentat().get("valittu").getStringValue()
						.equals("Kyll‰")) {
					valitut_ovet.add(ovi);
				}
			}
			if (valitut_ovet.size() > 0) {
				Liite_kansilehti_PDF.kansilehti(valitut_ovet);
				this.setVirheviesti("");
			} else {
				this.setVirheviesti("Valitse ainakin yksi ovi!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void karmitarratPDF_suomi() {
		karmitarratPDF("finnish");
	}

	public void pakettitarratPDF_suomi() {
		pakettitarratPDF("finnish");
	}

	public void pakettitarratPDF_ruotsi() {
		pakettitarratPDF("swedish");
	}

	public void pakettitarratPDF_norja() {
		pakettitarratPDF("norwegian");
	}

	public void pakettitarratPDF_suomi_pieni() {
		pakettitarratPDF_pieni("finnish");
	}

	public void pakettitarratPDF_ruotsi_pieni() {
		pakettitarratPDF_pieni("swedish");
	}

	public void pakettitarratPDF_norja_pieni() {
		pakettitarratPDF_pieni("norwegian");
	}

	public void pakettitarratPDF_pieni_viivakoodilla(String kieli,
			String viivakoodi) {
		try {
			String tilaussarjaid = TietokantaKasittelyCustom.hae_oven_tilaussarja(viivakoodi);
			if(tilaussarjaid != null){
				this.haku(tilaussarjaid);
				List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
				ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
				Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
				for (int i = 0; i < ovilista.size(); ++i) {
					Ovi2 ovi = (Ovi2) ovilista.get(i);
					if (!"".equals(viivakoodi)) {
						if (ovi.getDokumentin_kentat().get("viivakoodi")
								.getStringValue().equals(viivakoodi)) {
							valitut_ovet.add(ovi);
							break;
						}
					}
				}
				if (valitut_ovet.size() > 0) {
					if ("norwegian".equals(kieli)) {
						Liite_pakettitarrat_PDF
								.tulosta_norjan_tarra_pieni(valitut_ovet);
					}
					if ("swedish".equals(kieli)) {
						Liite_pakettitarrat_PDF.tulosta_pieni(valitut_ovet, "en");
					}
					if ("finnish".equals(kieli)) {
						Liite_pakettitarrat_PDF.tulosta_pieni(valitut_ovet, "fi");
					}
					this.setVirheviesti("");
				} else {
					this.setVirheviesti("Valitse ainakin yksi ovi!");
				}
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	private void pakettitarratPDF_pieni(String kieli) {
		try {

			List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
			ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
			Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
			for (int i = 0; i < ovilista.size(); ++i) {
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if (ovi.getDokumentin_kentat().get("valittu").getStringValue()
						.equals("Kyll‰")) {
					valitut_ovet.add(ovi);
				}
			}
			if (valitut_ovet.size() > 0) {
				if ("norwegian".equals(kieli)) {
					Liite_pakettitarrat_PDF
							.tulosta_norjan_tarra_pieni(valitut_ovet);
				}
				if ("swedish".equals(kieli)) {
					Liite_pakettitarrat_PDF.tulosta_pieni(valitut_ovet, "en");
				}
				if ("finnish".equals(kieli)) {
					Liite_pakettitarrat_PDF.tulosta_pieni(valitut_ovet, "fi");
				}
				this.setVirheviesti("");
			} else {
				this.setVirheviesti("Valitse ainakin yksi ovi!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void karmitarratPDF(String kieli) {
		try {

			List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
			ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
			Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
			for (int i = 0; i < ovilista.size(); ++i) {
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if (ovi.getDokumentin_kentat().get("valittu").getStringValue()
						.equals("Kyll‰")) {
					valitut_ovet.add(ovi);
				}
			}
			if (valitut_ovet.size() > 0) {
				// if("norwegian".equals(kieli)){
				// Liite_pakettitarrat_PDF.tulosta_norjan_tarra(valitut_ovet);
				// }
				// if("swedish".equals(kieli)){
				// Liite_pakettitarrat_PDF.tulosta(valitut_ovet, "en");
				// }
				if ("finnish".equals(kieli)) {
					Liite_pakettitarrat_PDF.tulosta_karmitarra_pieni(
							valitut_ovet, "fi");
				}
				this.setVirheviesti("");
			} else {
				this.setVirheviesti("Valitse ainakin yksi ovi!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void tyolista_hoyla() {
		try {

			List<Tietokantaolio> ovet = new Vector<Tietokantaolio>();
			ovet = this.getSisalto().get(TIETOKANTALUOKKA.OVI);

			for (int i = 0; i < 4; i++) {
				Calendar cal = Calendar.getInstance();
				cal.add(Calendar.DATE, 7 * i);

				TreeMap<String, Materiaalitieto> materiaalit = new TreeMap<String, Materiaalitieto>();
				String viikko = cal.get(Calendar.WEEK_OF_YEAR) + "-"
						+ cal.get(Calendar.YEAR);
				for (Tietokantaolio oviolio : ovet) {
					Ovi2 ovi = (Ovi2) oviolio;
					String viikkojavuosi = ovi.hae_tuotantoviikko_ja_vuosi();
					if (viikko.equals(viikkojavuosi)) {
						List<Materiaalitieto> ovimateriaalit = ovi
								.hae_ovimateriaalit();
						for (Materiaalitieto ovimateriaali : ovimateriaalit) {
							if (ovimateriaali.getLeveys() > 0
									&& !"".equals(ovimateriaali.getLuokka())
									&& !"ei m‰‰ritetty".equals(ovimateriaali
											.getLuokka().trim())) {
								String avain = ovimateriaali.getLuokka() + "-"
										+ (int) ovimateriaali.getLeveys();
								// String avain = ovimateriaali.getLuokka() +
								// "-" + (int) ovimateriaali.getPaksuus() + "-"
								// + (int) ovimateriaali.getLeveys() + "-" +
								// ovimateriaali.getMateriaali() + "-" +
								// ovimateriaali.getTyyppi();
								Materiaalitieto materiaalikooste = materiaalit
										.get(avain);
								if (materiaalikooste == null) {
									materiaalikooste = new Materiaalitieto();
								}
								materiaalikooste.setLeveys(ovimateriaali
										.getLeveys());
								materiaalikooste.setPaksuus(ovimateriaali
										.getPaksuus());
								materiaalikooste.setPituus(materiaalikooste
										.getPituus()
										+ ovimateriaali.getPituus());
								materiaalikooste.setMateriaali(ovimateriaali
										.getMateriaali());
								materiaalikooste.setTyyppi(ovimateriaali
										.getTyyppi());
								materiaalikooste.setLuokka(ovimateriaali
										.getLuokka());
								materiaalit.put(avain, materiaalikooste);
							}
						}
					}
				}

				Materiaalitieto muu_materiaali = new Materiaalitieto();
				muu_materiaali.setTyyppi("muu");
				materiaalit.put("muu", muu_materiaali);

				// Hoylan_tyolista_EXCEL.tulosta(materiaalit,viikko);
				TietokantaKasittelyCustom.tallenna_hoylan_viikkolista(
						materiaalit, cal);
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	

	public void pakettitarratPDF(String kieli) {
		try {

			List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
			ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
			Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
			for (int i = 0; i < ovilista.size(); ++i) {
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if (ovi.getDokumentin_kentat().get("valittu").getStringValue()
						.equals("Kyll‰")) {
					valitut_ovet.add(ovi);
				}
			}
			if (valitut_ovet.size() > 0) {
				if ("norwegian".equals(kieli)) {
					Liite_pakettitarrat_PDF.tulosta_norjan_tarra(valitut_ovet);
				}
				if ("swedish".equals(kieli)) {
					Liite_pakettitarrat_PDF.tulosta(valitut_ovet, "en");
				}
				if ("finnish".equals(kieli)) {
					Liite_pakettitarrat_PDF.tulosta(valitut_ovet, "fi");
				}
				this.setVirheviesti("");
			} else {
				this.setVirheviesti("Valitse ainakin yksi ovi!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void kokoonpanoluetteloPDF_riveittain(Ovi2 ovi) {
		try {

			List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
			ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
			// Vector<Ovi2> valitut_paneeliovet = new Vector<Ovi2>();
			Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
			// for(int i = 0; i < ovilista.size(); ++i){
			// Ovi2 ovi = (Ovi2) ovilista.get(i);
			// if(ovi.getDokumentin_kentat().get("valittu").getStringValue().equals("Kyll‰")){
			valitut_ovet.add(ovi);
			// }
			// }
			if (valitut_ovet.size() > 0) {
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

				// for(Ovi2 ovi: valitut_ovet){
				String viivakoodi = ovi.getDokumentin_kentat()
						.get("viivakoodi").getStringValue();
				if ("".equals(viivakoodi.trim())) {
					viivakoodi = "ei_viivakoodia";
				}
				Liite_kokoonpanoluettelo_PDF.kokoonpanoluettelo(Arrays
						.asList(ovi), lasirakennetiedot_kaikki_uudet,
						lasirakennetiedot_kaikki_vanhat, viivakoodi);
				// break;
				// }
				this.setVirheviesti("");
			} else {
				this.setVirheviesti("Valitse ainakin yksi ovi!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void kokoonpanoluetteloPDF() {
		try {

			List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
			ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
			// Vector<Ovi2> valitut_paneeliovet = new Vector<Ovi2>();
			Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
			for (int i = 0; i < ovilista.size(); ++i) {
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if (ovi.getDokumentin_kentat().get("valittu").getStringValue()
						.equals("Kyll‰")) {
					valitut_ovet.add(ovi);
				}
			}
			if (valitut_ovet.size() > 0) {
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

				Liite_kokoonpanoluettelo_PDF.kokoonpanoluettelo(valitut_ovet,
						lasirakennetiedot_kaikki_uudet,
						lasirakennetiedot_kaikki_vanhat);
				this.setVirheviesti("");
			} else {
				this.setVirheviesti("Valitse ainakin yksi ovi!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void lasitilaus_EXCEL_uusi() {
		try {

			List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
			ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
			// Vector<Ovi2> valitut_paneeliovet = new Vector<Ovi2>();
			Vector<Ovi2> ikkunalliset_ovet = new Vector<Ovi2>();
			for (int i = 0; i < ovilista.size(); ++i) {
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if (ovi.getDokumentin_kentat().get("valittu").getStringValue()
						.equals("Kyll‰")) {
					String ovimalli = ovi.getDokumentin_kentat()
							.get("ovimalli").getStringValue();
					List<Tietokantaolio> lasikoot = TietokantaKasittely
							.hae_kaikki_oliot_nakymasta_hakusanalla(
									ovimalli,
									TIETOKANTALUOKKA.OVIMALLIKOHTAISET_LASIKOOT,
									"Ovimallikohtaiset_lasikoot",
									TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
					Tietokantaolio custom_valoaukko_levike = TietokantaKasittely
							.hae_olio_nakymasta_hakusanalla(
									ovi.getFormID() + "levike",
									TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET,
									TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET,
									TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
					Tietokantaolio custom_valoaukko_kayntiovi = TietokantaKasittely
							.hae_olio_nakymasta_hakusanalla(
									ovi.getFormID() + "kayntiovi",
									TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET,
									TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET,
									TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
					boolean lisatty = false;
					if (lasikoot.size() > 0) {
						if (lasikoot.get(0).getDokumentin_kentat().get("kpl")
								.getDoubleValue() > 0) {
							ikkunalliset_ovet.add(ovi);
							lisatty = true;
						}
					}
					if (custom_valoaukko_levike != null
							|| custom_valoaukko_kayntiovi != null) {
						if (!lisatty) {
							ikkunalliset_ovet.add(ovi);
						}
					}
				}
			}

			if (ikkunalliset_ovet.size() > 0) {
				Collections.sort(ikkunalliset_ovet,
						Apufunktiot.Comparators.OVILAJITTELU_TILAUSNUMEROLLA2);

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

				Liite_lasitilaus_EXCEL.tulosta(ikkunalliset_ovet,
						lasirakennetiedot_kaikki_uudet,
						lasirakennetiedot_kaikki_vanhat);
				this.setVirheviesti("");
			} else {
				this.setVirheviesti("Valitse ainakin yksi ovi, jossa on lasi!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void viivakoodit_PDF_englanniksi() {
		List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
		ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
		try {
			for (int i = 0; i < ovilista.size(); ++i) {
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if (ovi.getDokumentin_kentat().get("valittu").getStringValue()
						.equals("Kyll‰")) {
					valitut_ovet.add(ovi);
				}
			}
			if (valitut_ovet.size() > 0) {
				Liite_MYSQL_tarrat.tulosta_englanniksi(valitut_ovet);
				this.setVirheviesti("");
			} else {
				this.setVirheviesti("Valitse ainakin yksi sis‰- tai ulko-ovi!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void viivakoodit_PDF() {
		List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
		ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
		try {
			for (int i = 0; i < ovilista.size(); ++i) {
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if (ovi.getDokumentin_kentat().get("valittu").getStringValue()
						.equals("Kyll‰")) {
					valitut_ovet.add(ovi);
				}
			}
			if (valitut_ovet.size() > 0) {
				Liite_MYSQL_tarrat.tulosta(valitut_ovet);
				this.setVirheviesti("");
			} else {
				this.setVirheviesti("Valitse ainakin yksi sis‰- tai ulko-ovi!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void viivakoodit_iso_PDF() {
		List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
		ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
		try {
			for (int i = 0; i < ovilista.size(); ++i) {
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if (ovi.getDokumentin_kentat().get("valittu").getStringValue()
						.equals("Kyll‰")) {
					valitut_ovet.add(ovi);
				}
			}
			if (valitut_ovet.size() > 0) {
				Liite_MYSQL_tarrat.tulosta_iso(valitut_ovet);
				this.setVirheviesti("");
			} else {
				this.setVirheviesti("Valitse ainakin yksi sis‰- tai ulko-ovi!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void ALUTEC_siirtotiedosto() {
		List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
		ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
		try {
			for (int i = 0; i < ovilista.size(); ++i) {
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if (ovi.getDokumentin_kentat().get("valittu").getStringValue()
						.equals("Kyll‰")) {
					if (ovi.getRakenne().equals(ENUMS.RAKENNE.POA_UA)
							|| ovi.getRakenne().equals(ENUMS.RAKENNE.POA_SA)
							|| ovi.getRakenne().equals(
									ENUMS.RAKENNE.SAVUNPOISTOLUUKKU)
									|| ovi.getRakenne().equals(
									ENUMS.RAKENNE.KYTKETTY)
									|| ovi.getRakenne().equals(
									ENUMS.RAKENNE.KAKSILEHTINEN_POA)
					// ||
					// ovi.getRakenne().equals(ENUMS.RAKENNE.KYTKETTY)
					) {
						valitut_ovet.add(ovi);
					}
				}
			}
			if (valitut_ovet.size() > 0) {
				// lasirakennetiedot 2LPOA:n lasin nimikett\u00e4 varten (sama haku kuin kokoonpanoluettelossa)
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

				Liite_alutec_siirtotiedosto.tulosta(valitut_ovet,
						lasirakennetiedot_kaikki_uudet,
						lasirakennetiedot_kaikki_vanhat);
				this.setVirheviesti("");
			} else {
				this
						.setVirheviesti("Valitse ainakin yksi POA- tai SA-POA-ovi!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void lahetysluettelo_PDF() {
		String tilausid = null;
		List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
		ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		try {
			for (int i = 0; i < ovilista.size(); ++i) {
				if (ovilista.get(i).getDokumentin_kentat().get("valittu")
						.getStringValue().equals("Kyll‰")) {
					Ovi2 ovi = (Ovi2) ovilista.get(i);
					tilausid = ovi.getDokumentin_kentat().get("tilausid")
							.getStringValue();
					break;
				}
			}
			if (tilausid != null) {
				Liite_lahetysluettelo_PDF_vanha.tulosta_lahetysluettelo1(tilausid,
						null);
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void karmitilaus_EXCEL_vienti() {
		List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
		ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
		try {
			for (int i = 0; i < ovilista.size(); ++i) {
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				String oviluokka = ovi.getDokumentin_kentat().get("oviluokka")
						.getStringValue();
				if (ovi.getDokumentin_kentat().get("valittu").getStringValue()
						.equals("Kyll‰")) {
					if ("Viennin ovet".equals(oviluokka)) {
						valitut_ovet.add(ovi);
					}
				}
			}
			if (valitut_ovet.size() > 0) {
				Liite_karmitilaus_EXCEL_vienti
						.tulosta_eduxin_versio(valitut_ovet);
				this.setVirheviesti("");
			} else {
				this.setVirheviesti("Valitse ainakin yksi viennin ovi!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void karmitilaus_EXCEL_edux() {
		List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
		ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
		try {
			for (int i = 0; i < ovilista.size(); ++i) {
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if (ovi.getDokumentin_kentat().get("valittu").getStringValue()
						.equals("Kyll‰")) {
					if (ovi.getOviluokka().equals(ENUMS.OVILUOKKA.ULKO_OVI)
							|| ovi.getOviluokka().equals(
									ENUMS.OVILUOKKA.SISAOVI)
							|| ovi.getOviluokka().equals(
									ENUMS.OVILUOKKA.PANEELIOVI)
							|| Oviluonti.on_sahkopieli(ovi)) {
						valitut_ovet.add(ovi);
					}
				}
			}
			if (valitut_ovet.size() > 0) {
				Liite_karmitilaus_EXCEL.tulosta_eduxin_versio(valitut_ovet);
				this.setVirheviesti("");
			} else {
				this
						.setVirheviesti("Valitse ainakin yksi sis‰-, paneeli- tai ulko-ovi!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void karmitilaus_EXCEL_jiiri_poa() {
		List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
		ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
		try {
			for (int i = 0; i < ovilista.size(); ++i) {
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if (ovi.getDokumentin_kentat().get("valittu").getStringValue()
						.equals("Kyll‰")) {
					if (ovi.getOviluokka().equals(ENUMS.OVILUOKKA.PARVEKEOVI)) {
						valitut_ovet.add(ovi);
					}
				}
			}
			if (valitut_ovet.size() > 0) {
				Liite_karmitilaus_poa_excel.tulosta_jiirin_versio(valitut_ovet);
				this.setVirheviesti("");
			} else {
				this.setVirheviesti("Valitse ainakin yksi parvekeovi!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void karmitilaus_EXCEL_edux_poa() {
		List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
		ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
		try {
			for (int i = 0; i < ovilista.size(); ++i) {
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if (ovi.getDokumentin_kentat().get("valittu").getStringValue()
						.equals("Kyll‰")) {
					if (ovi.getOviluokka().equals(ENUMS.OVILUOKKA.PARVEKEOVI)) {
						valitut_ovet.add(ovi);
					}
				}
			}
			if (valitut_ovet.size() > 0) {
				Liite_karmitilaus_poa_excel.tulosta_eduxin_versio(valitut_ovet);
				this.setVirheviesti("");
			} else {
				this.setVirheviesti("Valitse ainakin yksi parvekeovi!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void levyluetteloEXCEL_ulko_ovet() {
		List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
		ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
		try {
			for (int i = 0; i < ovilista.size(); ++i) {
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if (ovi.getDokumentin_kentat().get("valittu").getStringValue()
						.equals("Kyll‰")) {
					if (ovi.getOviluokka().equals(ENUMS.OVILUOKKA.ULKO_OVI)
							|| ovi.getOviluokka().equals(
									ENUMS.OVILUOKKA.SISAOVI)
							|| ovi.getOviluokka().equals(
									ENUMS.OVILUOKKA.PANEELIOVI)
							|| ovi.getOviluokka().equals(
									ENUMS.OVILUOKKA.PARVEKEOVI)
							|| Oviluonti.on_sahkopieli(ovi)) {
						if (ovi.getOviluokka().equals(
								ENUMS.OVILUOKKA.PARVEKEOVI)
								&& ENUMS.TAYSLASINEN.KYLLA.equals(ovi
										.getTayslasinen())) {

						} else {
							valitut_ovet.add(ovi);
						}
					}
				}
			}
			if (valitut_ovet.size() > 0) {
				Liite_levyluettelo_EXCEL
						.tulosta_ulko_ja_sisaoville(valitut_ovet);
				this.setVirheviesti("");
			} else {
				this.setVirheviesti("Valitse ainakin yksi sis‰- tai ulko-ovi!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void maalitilauskooste() {
		// System.out.println("karmitilauskooste");
		List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
		ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
		Vector<Ovi2> vain_runkopuut = new Vector<Ovi2>();
		int limit = 50;
		for (int i = 0; i < ovilista.size(); ++i) {
			Ovi2 ovi = (Ovi2) ovilista.get(i);
//			// if(limit > 0){
//			if (ovi.getOviluokka().equals(ENUMS.OVILUOKKA.PARVEKEOVI)
//					&& ENUMS.TAYSLASINEN.KYLLA.equals(ovi.getTayslasinen())) {
//				vain_runkopuut.add(ovi);
//			}
//			if (
//					ovi.getOviluokka().equals(ENUMS.OVILUOKKA.PANEELIOVI)
//					|| ovi.getOviluokka().equals(ENUMS.OVILUOKKA.PARVEKEOVI)
//					|| Oviluonti.on_sahkopieli(ovi)
//			){
//				vain_runkopuut.add(ovi);
//			}
//			if (ovi.getOviluokka().equals(ENUMS.OVILUOKKA.ULKO_OVI)
//					|| ovi.getOviluokka().equals(ENUMS.OVILUOKKA.SISAOVI)
//			){
				valitut_ovet.add(ovi);
//			}
			limit--;
		}
		Liite_maalitilaus_EXCEL.tulosta(valitut_ovet,true);
	}

	public void levyluettelokooste() {
		// System.out.println("karmitilauskooste");
		List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
		ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
		Vector<Ovi2> vain_runkopuut = new Vector<Ovi2>();
		int limit = 50;
		for (int i = 0; i < ovilista.size(); ++i) {
			Ovi2 ovi = (Ovi2) ovilista.get(i);
			// if(limit > 0){
			if (ovi.getOviluokka().equals(ENUMS.OVILUOKKA.PARVEKEOVI)
					&& ENUMS.TAYSLASINEN.KYLLA.equals(ovi.getTayslasinen())) {
				vain_runkopuut.add(ovi);
			}
			if (
					ovi.getOviluokka().equals(ENUMS.OVILUOKKA.PANEELIOVI)
					|| ovi.getOviluokka().equals(ENUMS.OVILUOKKA.PARVEKEOVI)
					|| Oviluonti.on_sahkopieli(ovi)
			){
				vain_runkopuut.add(ovi);
			}
			if (ovi.getOviluokka().equals(ENUMS.OVILUOKKA.ULKO_OVI)
					|| ovi.getOviluokka().equals(ENUMS.OVILUOKKA.SISAOVI)
			){
				valitut_ovet.add(ovi);
			}
			limit--;
		}
		Liite_levyluettelokooste_EXCEL.tulosta_ulko_ja_sisaoville(valitut_ovet,vain_runkopuut);
	}

	// public void levyluetteloEXCEL_alihankkijalle(){
	// List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
	// ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
	// Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
	// try{
	// for(int i = 0; i < ovilista.size(); ++i){
	// Ovi2 ovi = (Ovi2) ovilista.get(i);
	// if(ovi.getDokumentin_kentat().get("valittu").getStringValue().equals("Kyll‰")){
	// if(
	// ovi.getOviluokka().equals(ENUMS.OVILUOKKA.ULKO_OVI) ||
	// ovi.getOviluokka().equals(ENUMS.OVILUOKKA.SISAOVI)
	// // ||
	// // ovi.getOviluokka().equals(ENUMS.OVILUOKKA.PANEELIOVI)
	// ){
	// valitut_ovet.add(ovi);
	// }
	// }
	// }
	// if(valitut_ovet.size() > 0){
	// Liite_levyluettelo_alihankkijalle_EXCEL.tulosta_ulko_ja_sisaoville(valitut_ovet);
	// this.setVirheviesti("");
	// }
	// else{
	// this.setVirheviesti("Valitse ainakin yksi sis‰- tai ulko-ovi!");
	// }
	// }catch (Exception e) {
	// // TODO Auto-generated catch block
	// e.printStackTrace();
	// }
	// }

	public void tarviketilausEXCEL_parvekeovet() {
		List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
		ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
		try {
			for (int i = 0; i < ovilista.size(); ++i) {
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if (ovi.getDokumentin_kentat().get("valittu").getStringValue()
						.equals("Kyll‰")) {
					if (ovi.getOviluokka().equals(ENUMS.OVILUOKKA.PARVEKEOVI)
							|| ovi.getOviluokka().equals(
									ENUMS.OVILUOKKA.PANEELIOVI)
							|| ovi.getOviluokka().equals(
									ENUMS.OVILUOKKA.ULKO_OVI)
							|| ovi.getRakenne().equals(
									ENUMS.RAKENNE.KERROSTASO_OVI)) {
						valitut_ovet.add(ovi);
					}
				}
			}
			if (valitut_ovet.size() > 0) {
				Liite_tarviketilaus_EXCEL.tulosta(valitut_ovet);
				this.setVirheviesti("");
			} else {
				this
						.setVirheviesti("Valitun tyyppisille oville ei voida tulostaa tarviketilausta!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	// public void katkaisuluetteloEXCEL_parvekeovet(){
	// List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
	// ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
	// Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
	// try{
	// for(int i = 0; i < ovilista.size(); ++i){
	// Ovi2 ovi = (Ovi2) ovilista.get(i);
	// if(ovi.getDokumentin_kentat().get("valittu").getStringValue().equals("Kyll‰")){
	// if(
	// ovi.getOviluokka().equals(ENUMS.OVILUOKKA.PARVEKEOVI)
	// ){
	// valitut_ovet.add(ovi);
	// }
	// }
	// }
	// if(valitut_ovet.size() > 0){
	// Liite_levyluettelo_EXCEL.tulosta_parvekeoville(valitut_ovet);
	// // Liite_katkaisuluettelo_PDF.katkaisuluettelo_paneeliovet(valitut_ovet);
	// this.setVirheviesti("");
	// }
	// else{
	// this.setVirheviesti("Valitse ainakin yksi parvekeovi!");
	// }
	// }catch (Exception e) {
	// // TODO Auto-generated catch block
	// e.printStackTrace();
	// }
	// }
	
	
	public void tarviketilausCSV_parvekeovet() {
	    List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
	    ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
	    Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
	    try {
	        for (int i = 0; i < ovilista.size(); ++i) {
	            Ovi2 ovi = (Ovi2) ovilista.get(i);
	            if (ovi.getDokumentin_kentat().get("valittu").getStringValue().equals("Kyll\u00e4")) {
	                if (ovi.getOviluokka().equals(ENUMS.OVILUOKKA.PARVEKEOVI)
	                        || ovi.getOviluokka().equals(ENUMS.OVILUOKKA.PANEELIOVI)
	                        || ovi.getOviluokka().equals(ENUMS.OVILUOKKA.ULKO_OVI)
	                        || ovi.getRakenne().equals(ENUMS.RAKENNE.KERROSTASO_OVI)) {
	                    valitut_ovet.add(ovi);
	                }
	            }
	        }
	        if (valitut_ovet.size() > 0) {
	            boolean onnistui = Liite_tarviketilaus_CSV.tulosta(valitut_ovet);
	            if (onnistui) {
	                this.setVirheviesti("");
	            } else {
	                this.setVirheviesti("Valituilla ovilla ei ole kaihdinvarusteita!");
	            }
	        } else {
	            this.setVirheviesti("Valitun tyyppisille oville ei voida tulostaa tarviketilausta!");
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}

	public void katkaisuluetteloPDF_paneeliovet() {
		List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
		ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
		try {
			for (int i = 0; i < ovilista.size(); ++i) {
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if (ovi.getDokumentin_kentat().get("valittu").getStringValue()
						.equals("Kyll‰")) {
					if (OVILUOKKA.PANEELIOVI.equals(ovi.getOviluokka())
							|| OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())
							|| OVILUOKKA.MUUT.equals(ovi.getOviluokka())) {
						valitut_ovet.add(ovi);
					}
				}
			}
			if (valitut_ovet.size() > 0) {
				Liite_katkaisuluettelo_PDF
						.katkaisuluettelo_paneeliovet(valitut_ovet);
				this.setVirheviesti("");
			} else {
				this
						.setVirheviesti("Valitse ainakin yksi paneeli- tai parvekeovi!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void kehatilaus_EXCEL_uusi() {
		try {
			List<OVILUOKKA> sallitut_oviluokat = Arrays.asList(
					ENUMS.OVILUOKKA.PANEELIOVI, ENUMS.OVILUOKKA.ULKO_OVI,
					ENUMS.OVILUOKKA.SISAOVI);
			List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
			Vector<Ovi2> ikkunalliset_ovet = new Vector<Ovi2>();
			ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
			for (int i = 0; i < ovilista.size(); ++i) {
				Tietokantaolio ovi_raaka = ovilista.get(i);
				Ovi2 ovi = (Ovi2) ovi_raaka;
				if (ovi.getDokumentin_kentat().get("valittu").getStringValue()
						.equals("Kyll‰")) {

					if (sallitut_oviluokat.contains(ovi.getOviluokka())) {
						ikkunalliset_ovet.add(ovi);
					}
				}
			}
			if (ikkunalliset_ovet.size() > 0) {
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

				Collections.sort(ikkunalliset_ovet,
						Apufunktiot.Comparators.OVILAJITTELU_TILAUSNUMEROLLA2);
				Liite_kehatilaus_EXCEL2.tulosta(ikkunalliset_ovet,
						lasirakennetiedot_kaikki_uudet,
						lasirakennetiedot_kaikki_vanhat);
				this.setVirheviesti("");
			} else {
				this
						.setVirheviesti("Valitse ainakin yksi paneeliovi tai ulko-ovi, jossa on lasi!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	// public void kehatilaus_EXCEL(){
	// try{
	// List<OVILUOKKA> sallitut_oviluokat = Arrays.asList(
	// ENUMS.OVILUOKKA.PANEELIOVI,
	// ENUMS.OVILUOKKA.ULKO_OVI,
	// ENUMS.OVILUOKKA.SISAOVI
	// );
	// List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
	// Vector<Ovi2> ikkunalliset_ovet = new Vector<Ovi2>();
	// ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
	// for(int i = 0; i < ovilista.size(); ++i){
	// Tietokantaolio ovi_raaka = ovilista.get(i);
	// Ovi2 ovi = (Ovi2) ovi_raaka;
	// if(ovi.getDokumentin_kentat().get("valittu").getStringValue().equals("Kyll‰")){
	//					
	// // String ovimalli =
	// ovi.getDokumentin_kentat().get("ovimalli").getStringValue();
	// // DB_Ovimallikohtaiset_piirtoasetukset_paneeliovet
	// ovimallikohtaiset_piirtoasetukset_paneeliovet =
	// (DB_Ovimallikohtaiset_piirtoasetukset_paneeliovet)
	// TietokantaKasittely.hae_olio_nakymasta_hakusanalla(ovimalli,
	// TIETOKANTALUOKKA.OVIMALLIKOHTAISET_PIIRTOASETUKSET_PANEELIOVET,
	// "Ovimallikohtaiset_piirtoasetukset_paneeliovet");
	// // DB_Ovimallikohtaiset_lasikoot ovimallikohtaiset_lasikoot =
	// (DB_Ovimallikohtaiset_lasikoot)
	// TietokantaKasittely.hae_olio_nakymasta_hakusanalla(ovimalli,
	// TIETOKANTALUOKKA.OVIMALLIKOHTAISET_LASIKOOT,
	// "Ovimallikohtaiset_lasikoot");
	// //
	// //
	// // Lasiaukkoluonti.laske_ikkunatiedot(ovi,
	// ovimallikohtaiset_piirtoasetukset_paneeliovet,
	// ovimallikohtaiset_lasikoot);
	// if(sallitut_oviluokat.contains(ovi.getOviluokka())){
	// ikkunalliset_ovet.add(ovi);
	// }
	// }
	// }
	// if(ikkunalliset_ovet.size() > 0){
	// List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat =
	// TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNETIEDOT,
	// TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_KAIKKI,
	// TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
	// List<Tietokantaolio> lasirakennetiedot_kaikki_uudet =
	// TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNETIEDOT,
	// TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_YHDISTETTY,
	// TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
	//				
	// Collections.sort(ikkunalliset_ovet,
	// Apufunktiot.Comparators.OVILAJITTELU_TILAUSNUMEROLLA2);
	// Liite_kehatilaus_EXCEL.tulosta(ikkunalliset_ovet,lasirakennetiedot_kaikki_uudet,lasirakennetiedot_kaikki_vanhat);
	// this.setVirheviesti("");
	// }
	// else{
	// this.setVirheviesti("Valitse ainakin yksi paneeliovi tai ulko-ovi, jossa on lasi!");
	// }
	// }catch (Exception e) {
	// // TODO Auto-generated catch block
	// e.printStackTrace();
	// }
	// }

	public void tayta_ovien_valintalistat() {
		Vector<String> viikkolista = new Vector<String>();
		Vector<String> vuosilista = new Vector<String>();
		Vector<String> tilausnumerot = new Vector<String>();
		Vector<String> merkit = new Vector<String>();
		for (Tietokantaolio ovi : this.getSisalto().get(TIETOKANTALUOKKA.OVI)) {
			String tilausnumero = ovi.getDokumentin_kentat()
					.get("tilausnumero").getStringValue();
			String merkki = ovi.getDokumentin_kentat().get("tilausnumero")
					.getStringValue();
			if (!"".equals(tilausnumero.trim())) {
				if (!tilausnumerot.contains(tilausnumero + "|" + tilausnumero)) {
					tilausnumerot.add(tilausnumero + "|" + tilausnumero);
				}
			}
			if (!"".equals(merkki.trim())) {
				if (!merkit.contains(merkki + "|" + merkki)) {
					merkit.add(merkki + "|" + merkki);
				}
			}
		}
		for (int i = 1; i < 53; ++i) {
			viikkolista.add(Integer.toString(i));
		}
		int year = Calendar.getInstance().get(Calendar.YEAR);
		year--;
		for (int i = 0; i < 3; ++i) {
			vuosilista.add(Integer.toString(year));
			++year;
		}

		this.getValintalistat().put("tilausnumerolista", tilausnumerot);
		this.getValintalistat().put("merkkilista", merkit);
		this.getValintalistat().put("viikkolista", viikkolista);
		this.getValintalistat().put("vuosilista", vuosilista);
	}

	public List<Tietokantaolio> ovihaku(String valittu_tilausnumero,
			String valittu_merkki, String valittu_vuosi, String valittu_viikko,
			String valittu_oviluokka, String valittu_rakenne,
			String valittu_tilaussarjaid) {
		List<Tietokantaolio> haetut_ovet = new Vector<Tietokantaolio>();

		double kplsumma = 0;
		for (Tietokantaolio ovi : this.getSisalto().get(TIETOKANTALUOKKA.OVI)) {
			double kpl = ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
			kplsumma += kpl;
			boolean voi_lisata = true;

			if (!"Kaikki".equals(valittu_tilausnumero)
					&& !ovi.getDokumentin_kentat().get("tilausnumero")
							.getStringValue().equals(valittu_tilausnumero)) {
				voi_lisata = false;
			}
			if (!"Kaikki".equals(valittu_merkki)
					&& !ovi.getDokumentin_kentat().get("merkki")
							.getStringValue().equals(valittu_merkki)) {
				voi_lisata = false;
			}
			if (!"Kaikki".equals(valittu_vuosi)
					&& !ovi.getDokumentin_kentat().get("toimitusvuosi")
							.getStringValue().equals(valittu_vuosi)) {
				voi_lisata = false;
			}
			if (!"Kaikki".equals(valittu_viikko)
					&& !ovi.getDokumentin_kentat().get("toimitusviikko")
							.getStringValue().equals(valittu_viikko)) {
				voi_lisata = false;
			}
			if (!"Kaikki".equals(valittu_oviluokka)
					&& !ovi.getDokumentin_kentat().get("oviluokka")
							.getStringValue().equals(valittu_oviluokka)) {
				voi_lisata = false;
			}
			if (!"Kaikki".equals(valittu_rakenne)
					&& !ovi.getDokumenttiin_kuulumattomat_kentat().get(
							"ovirakenne").getStringValue().equals(
							valittu_rakenne)) {
				voi_lisata = false;
			}
			if (!"Kaikki".equals(valittu_tilaussarjaid)
					&& !ovi.getDokumentin_kentat().get("tilaussarjaid")
							.getStringValue().equals(valittu_tilaussarjaid)) {
				voi_lisata = false;
			}
			if (voi_lisata) {
				haetut_ovet.add(ovi);
			}
		}
		this.setKplsumma(kplsumma);

		return haetut_ovet;
	}

	public List<String> tayta_lisavarustevalintalista() {
		List<String> lisavarusteet = new Vector<String>();
		Basics basics = new Basics();
		Database db = null;
		View view = null;
		Document doc = null;
		Document next_doc = null;
		try {

			HashMap<String, Tietokantaolio> varusteMap = new HashMap<String, Tietokantaolio>();
			HashMap<String, Integer> kplMap = new HashMap<String, Integer>();
			for (Tietokantaolio ovi : this.getSisalto().get(
					TIETOKANTALUOKKA.OVI)) {
				for (Tietokantaolio lisavaruste : ovi.getSisalto().get(
						TIETOKANTALUOKKA.LISAVARUSTE)) {
					String valintaid = lisavaruste.getDokumentin_kentat().get(
							"valintaid").getStringValue();
					double kpl = lisavaruste.getDokumentin_kentat().get("kpl")
							.getDoubleValue() * ovi.getDokumentin_kentat().get("kpl").getDoubleValue();
					Integer valintoja_yhteensa = kplMap.get(valintaid);
					if (valintoja_yhteensa != null) {
						valintoja_yhteensa = (int) (valintoja_yhteensa + kpl);
						kplMap.put(valintaid, valintoja_yhteensa);
					} else {
						kplMap.put(valintaid, (int) kpl);
						varusteMap.put(valintaid, lisavaruste);
					}
				}
			}

			Session session = basics.getSession();
			db = session.getDatabase("", "paivittaisraportointi.nsf");
			view = db.getView("varustevaraukset");

			for (String key : varusteMap.keySet()) {
				Tietokantaolio lisavaruste = varusteMap.get(key);
				String valinta = lisavaruste
						.getDokumenttiin_kuulumattomat_kentat().get("valinta")
						.getStringValue();
				String valintaid = lisavaruste.getDokumentin_kentat().get(
						"valintaid").getStringValue();
				int kpl = kplMap.get(valintaid);
				lisavarusteet.add(valinta + " (" + kpl + "kpl)|" + valintaid);

				String varastokoodi = lisavaruste
						.getDokumenttiin_kuulumattomat_kentat().get(
								"varastokoodi").getStringValue();

				doc = view.getDocumentByKey(valintaid);
				if (doc == null) {
					doc = db.createDocument();
					doc.replaceItemValue("form", "varustevaraus");
					doc.replaceItemValue("valintaid", valintaid);
					doc.replaceItemValue("kpl", kpl);
					doc.replaceItemValue("nimi", valinta);
					doc.replaceItemValue("varastokoodi", varastokoodi);
					doc.computeWithForm(false, false);
					doc.save();
					doc.recycle();
				} else {
					doc.replaceItemValue("kpl", kpl);
					doc.replaceItemValue("nimi", valinta);
					doc.replaceItemValue("varastokoodi", varastokoodi);
					doc.save();
					doc.recycle();
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		Basics.incinerate(db, view, doc);
		Collections.sort(lisavarusteet);
		return lisavarusteet;
	}

	// public int hae_valintoja(String valinnan_id){
	// double maara = 0;
	// for(Tietokantaolio ovi: this.getSisalto().get(TIETOKANTALUOKKA.OVI)){
	// for(Tietokantaolio lisavaruste:
	// ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE)){
	// String valintaid =
	// lisavaruste.getDokumentin_kentat().get("valintaid").getStringValue();
	// String valinta =
	// lisavaruste.getDokumenttiin_kuulumattomat_kentat().get("valinta").getStringValue();
	// if(valintaid.equals(valinnan_id)){
	// maara += lisavaruste.getDokumentin_kentat().get("kpl").getDoubleValue();
	// }
	// }
	// }
	// return (int) maara;
	// }

	public void valitse_kaikki_ovet(String valinta) {
		for (Tietokantaolio ovi : this.getNaytettavat_ovet()) {
			ovi.getDokumentin_kentat().get("valittu").setStringValue(valinta);
		}
	}

//	public void bestglass_kuittaa_toimitetuksi(String tilaussarjaid) {
//		TietokantaKasittelyCustom.kuittaa_bestglass_toimitus(tilaussarjaid);
//		this.hae_bestglass_tilaussarjavalintalistat();
//	}

	// //////////////////////////////
	// FUNKTIOIDEN M√Ñ√ÑRITTELY P√Ñ√ÑTTYY
	// //////////////////////////////

	public Liitehallinta_uusi() {

		try {
			this.tyhjenna_tilassarjat();

			List<Tietokantaolio> tilaukset = new Vector<Tietokantaolio>();
			
//			tilaukset = TietokantaKasittelyCustom.hae_kaikki_tilaukset();
			

			// rajoitutaan vain paneelioviin ja ulko-oviin
//			List<Tietokantaolio> naytettavat_ovet = new Vector<Tietokantaolio>();
//			List<Tietokantaolio> sarjoitetut_ovet = Apufunktiot
//					.tayta_sarjoitetut_ovet(tilaukset);
//			for (Tietokantaolio sarjoitettu_ovi : sarjoitetut_ovet) {
//
//				Ovi2 ovi = (Ovi2) sarjoitettu_ovi;
//				if (!ENUMS.OVILUOKKA.EI_TUNNISTETTU.equals(ovi.getOviluokka())) {
//					naytettavat_ovet.add(ovi);
//				}
//			}
//			Collections.sort(naytettavat_ovet,
//					Apufunktiot.Comparators.OVILAJITTELU_TILAUSNUMEROLLA2);
			this.getSisalto().put(TIETOKANTALUOKKA.OVI, new Vector<Tietokantaolio>());

			// System.out.println("bestglass_sivu: " + bestglass_sivu);
			
				// t‰ytet‰‰n ovien valintalistat
				this.getValintalistat().put("tilaussarjalista",
						TietokantaKasittelyCustom.hae_tilaussarjalista_uusi());

				Collections.sort(this.getValintalistat()
						.get("tilaussarjalista"));
//				this
//						.getValintalistat()
//						.put(
//								"tilaussarjalista_numeroilla",
//								TietokantaKasittelyCustom
//										.hae_tilaussarjalista_numeroilla(naytettavat_ovet));
//				Collections.sort(this.getValintalistat().get(
//						"tilaussarjalista"));
				this.tayta_ovien_valintalistat();

				List<Tietokantaolio> kaikki_karmitilaukset = TietokantaKasittely
						.hae_kaikki_oliot_nakymasta(
								TIETOKANTALUOKKA.KARMITILAUS,
								TietokantaluokatTuotannon_ohjaus.VIEW_KARMITILAUKSET,
								TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				HashMap<String, Tietokantaolio> karmitilaukset_map = TietokantaKasittelyHelper
						.muodosta_listasta_map(kaikki_karmitilaukset);
				HashMap<String, Tietokantaolio> karmitilaukset = new HashMap<String, Tietokantaolio>();

				List<Tietokantaolio> tilaussarjat_karmitilaussivu_vapaat = new Vector<Tietokantaolio>();
				List<Tietokantaolio> tilaussarjat_karmitilaussivu_lukitut = new Vector<Tietokantaolio>();
//				List<Tietokantaolio> kaikki_tilaussarjat = TietokantaKasittelyCustom
//						.hae_tilaussarjat_numeroilla(sarjoitetut_ovet);

				List<Tietokantaolio> kaikki_tilaussarjat = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.TILAUSSARJA, TietokantaluokatTuotannon_ohjaus.VIEW_TILAUSSARJABYTILAUSSAJAID, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				for (Tietokantaolio tilaussarja : kaikki_tilaussarjat) {
					// Tietokantaolio ts =
					// Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.TILAUSSARJA);
					// ts.getDokumentin_kentat().get("nimi").setStringValue(tilaussarja.substring(0,tilaussarja.indexOf("|")));
					// ts.getDokumenttiin_kuulumattomat_kentat().put("valittu",
					// new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING));
					// ts.setFormID(tilaussarja.substring(tilaussarja.indexOf("|")
					// + 1, tilaussarja.length()));
					String karmitilausid = tilaussarja.getDokumentin_kentat()
							.get("karmitilausid").getStringValue();
					tilaussarja.getDokumenttiin_kuulumattomat_kentat().put(
							"valittu",
							new Dokumentin_kentta(
									DOKUMENTIN_KENTTATYYPPI.STRING));
					if ("".equals(karmitilausid)) {
						tilaussarjat_karmitilaussivu_vapaat.add(tilaussarja);
					} else {
						tilaussarjat_karmitilaussivu_lukitut.add(tilaussarja);
						Tietokantaolio karmitilaus = karmitilaukset_map
								.get(karmitilausid);
						if (karmitilaus != null) {
							karmitilaukset.put(karmitilaus.getFormID(),
									karmitilaus);
						} else {
							tilaussarjat_karmitilaussivu_vapaat
									.add(tilaussarja);
						}
					}
				}
				this.getSisalto().put(TIETOKANTALUOKKA.TILAUSSARJA, kaikki_tilaussarjat);
				Collections.sort(
								tilaussarjat_karmitilaussivu_vapaat,
								Apufunktiot.Comparators.TILAUSSARJALAJITTELU_NIMEN_PERUSTEELLA);
				this.getVapaa_tietosisaltomap_oliolista().put(
						"tilaussarjat_karmitilaussivu_vapaat",
						tilaussarjat_karmitilaussivu_vapaat);
				this.getVapaa_tietosisaltomap_oliolista().put(
						"tilaussarjat_karmitilaussivu_lukitut",
						tilaussarjat_karmitilaussivu_lukitut);

				List<Tietokantaolio> karmitilaukset_list = new Vector<Tietokantaolio>();
				for (Tietokantaolio kt : karmitilaukset.values()) {
					karmitilaukset_list.add(kt);
				}
				Collections
						.sort(
								karmitilaukset_list,
								Apufunktiot.Comparators.KARMITILAUSLAJITTELU_LUONTIAJAN_PERUSTEELLA);
				this.getVapaa_tietosisaltomap_oliolista().put("karmitilaukset",
						karmitilaukset_list);
				List<String> karmitilaukset_valintalista = Apufunktiot
						.valintalista_pvmlistasta(karmitilaukset_list);
				this.getValintalistat().put("karmitilaukset_valintalista",
						karmitilaukset_valintalista);

				boolean paivita_hoylan_tyolista = TietokantaKasittelyCustom
						.hoylan_tyolistatarkistus();
				if (paivita_hoylan_tyolista) {
					this.tyolista_hoyla();
				}

//				List<String> lisavarustevalintalista = this
//						.tayta_lisavarustevalintalista();
//				this.setLisavarustevalintalista(lisavarustevalintalista);
				
				if(Edux.tee_varastosiirto()){
//					System.out.println("P‰ivitet‰‰n m‰‰r‰t varastossa");
					Edux.varastosiirto();
				}
				List<Tietokantaolio> varastoartikkelit = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.VARASTOARTIKKELI, TietokantaluokatVarastohallinta.VIEW_VARASTOARTIKKELIT_BY_TUOTERYHMA, TietokantaluokatVarastohallinta.VARASTOHALLINTA);
				this.getSisalto().put(TIETOKANTALUOKKA.VARASTOARTIKKELI, varastoartikkelit);
				List<Tietokantaolio> asetukset = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanalla(TietokantaluokatVarastohallinta.TAGIT_AVAIN, TIETOKANTALUOKKA_ASETUS.ASETUS, TietokantaluokatVarastohallinta.VIEW_ASETUKSET_BY_AVAIN, TietokantaluokatVarastohallinta.VARASTOHALLINTA);
				this.getSisalto().put(TIETOKANTALUOKKA_ASETUS.ASETUS, asetukset);
				

		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public TreeMap<String,List<Tietokantaolio>> hae_sarjan_varastosisalto(){
		HashMap<String, Tietokantaolio> yksikkomap = new HashMap<String, Tietokantaolio>();
		List<Tietokantaolio> yksikot = TietokantaKasittely.hae_kaikki_oliot_nakymasta_hakusanalla("Varastoartikkelin yksikkˆ", TIETOKANTALUOKKA_ASETUS.ASETUS, TietokantaluokatVarastohallinta.VIEW_ASETUKSET_BY_AVAIN, TietokantaluokatVarastohallinta.VARASTOHALLINTA);
		for(Tietokantaolio asetus: yksikot){
			String asetusid = asetus.getFormID();
			yksikkomap.put(asetusid, asetus);
		}
		
		TreeMap<String,List<Tietokantaolio>> map = new TreeMap<String,List<Tietokantaolio>>();
		List<Tietokantaolio> varastoartikkelit = this.getSisalto().get(TIETOKANTALUOKKA.VARASTOARTIKKELI);
		HashMap<String,Tietokantaolio> varastoartikkelimap = new HashMap<String,Tietokantaolio>();
		for(Tietokantaolio varastoartikkeli: varastoartikkelit){
			String tuotekoodi = varastoartikkeli.getDokumentin_kentat().get("tuotekoodi").getStringValue();
			varastoartikkelimap.put(tuotekoodi, varastoartikkeli);
		}
		
		HashMap<String,Tietokantaolio> asetusmap = new HashMap<String,Tietokantaolio>();
		List<Tietokantaolio> asetukset = this.getSisalto().get(TIETOKANTALUOKKA_ASETUS.ASETUS);
		for(Tietokantaolio asetus: asetukset){
//			System.out.println("asetus: " + asetus);
			asetusmap.put(asetus.getFormID(), asetus);
		}
		
//		HashMap<String,Double> maaratbyoviid = new HashMap<String,Double>();
		List<Tietokantaolio> ovioliot = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		List<Ovi2> ovet = new Vector<Ovi2>();
		HashMap<String,Ovi2> ovetbyoviid = new HashMap<String,Ovi2>();
		for(Tietokantaolio ovi: ovioliot){
			Ovi2 ovi2 = (Ovi2) ovi;
//			maaratbyoviid.put(ovi.getFormID(), ovi.getDokumentin_kentat().get("kpl").getDoubleValue());
			ovet.add(ovi2);
			ovetbyoviid.put(ovi.getFormID(), ovi2);
		}
//		System.out.println("maaratbyoviid: " + maaratbyoviid.keySet() + " - " + ovet.size());
		
		HashMap<String,HashMap<String,Double>> vk = TietokantaKasittelyCustom.vahennettavat_koodit(varastoartikkelimap, ovet, null);
		for(String oviid: vk.keySet()){
//			System.out.println("oviid: " + oviid);
			Ovi2 ovi = ovetbyoviid.get(oviid);
			String tilausnumero = ovi.getDokumentin_kentat().get("tilausnumero").getStringValue();
			int nro = (int) ovi.getDokumentin_kentat().get("nro").getDoubleValue();
			String ovitunniste = tilausnumero + "/" + nro;
			Dokumentin_kentta ovitunniste_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
			ovitunniste_kentta.setStringValue(ovitunniste);
			
			HashMap<String,Double> vahennettavat_koodit = vk.get(oviid);
//			System.out.println("vahennettavat_koodit: " + vahennettavat_koodit.size());
			for (String koodi : vahennettavat_koodit.keySet()) {
				List<Saldovahennys> saldovahennykset = ovi.hae_saldovahennykset_varastokoodilla(koodi);
				Tietokantaolio varastoartikkeli_tietokantaolio_alkuperainen = varastoartikkelimap.get(koodi);
				if(varastoartikkeli_tietokantaolio_alkuperainen != null){
					Tietokantaolio varastoartikkeli_tietokantaolio = TietokantaKasittelyCustom.kopioi_olio(varastoartikkeli_tietokantaolio_alkuperainen);
					Varastoartikkeli varastoartikkeli = (Varastoartikkeli) varastoartikkeli_tietokantaolio;
					
					String yksikko = "kpl";
					String yksikkoid = varastoartikkeli.getDokumentin_kentat().get("yksikko").getStringValue();
					if(yksikkomap.get(yksikkoid) != null){
						yksikko = yksikkomap.get(yksikkoid).getDokumentin_kentat().get("arvo").getStringValue();
					}
					
					varastoartikkeli.getDokumenttiin_kuulumattomat_kentat().put("ovitunniste", ovitunniste_kentta);
					int vahennetty_yhteensa = 0;
					for(Saldovahennys vahennys: saldovahennykset){
						double maara = vahennys.getDokumenttiin_kuulumattomat_kentat().get("maara").getDoubleValue();
						vahennetty_yhteensa += maara;
					}
					Dokumentin_kentta vahennetty_yhteensa_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.DOUBLE);
					vahennetty_yhteensa_kentta.setDoubleValue(vahennetty_yhteensa);
					varastoartikkeli.getDokumenttiin_kuulumattomat_kentat().put("vahennetty_yhteensa", vahennetty_yhteensa_kentta);
					List<String> tagit = varastoartikkeli.getDokumentin_kentat().get("tagit").getListValue();
//					System.out.println("koodi: " + koodi);
//					System.out.println("tagit: " + tagit);
					for(String tag_id: tagit){
//						System.out.println("tag_id: " + tag_id);
						Tietokantaolio tag_asetus = asetusmap.get(tag_id);
						if(tag_asetus != null){
//							System.out.println(koodi + "in1");
							String tag = tag_asetus.getDokumentin_kentat().get("arvo").getStringValue();
							List<Tietokantaolio> ovirivit = map.get(tag);
							if(ovirivit == null){
								ovirivit = new Vector<Tietokantaolio>();
							}
							if (varastoartikkeli != null) {
//								System.out.println("in1");
								int maara = (int)(double)(vahennettavat_koodit.get(koodi));
								Dokumentin_kentta maara_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.DOUBLE);
								maara_kentta.setDoubleValue(maara);
								Dokumentin_kentta yksikko_kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.STRING);
								yksikko_kentta.setStringValue(yksikko);
								varastoartikkeli.getDokumenttiin_kuulumattomat_kentat().put("maara", maara_kentta);
								varastoartikkeli.getDokumenttiin_kuulumattomat_kentat().put("yksikko", yksikko_kentta);
//								String tuotenimi = varastoartikkeli.getDokumentin_kentat().get(
//										"tuotenimi").getStringValue();
								ovirivit.add(varastoartikkeli);
							}
							map.put(tag, ovirivit);
						}
					}
				}
			}
		}
		for(String key: map.keySet()){
			List<Tietokantaolio> lista = map.get(key);
			Collections.sort(lista, Apufunktiot.Comparators.VARASTOARTIKKELILAJITTELU_NIMEN_PERUSTEELLA);
		}
		
		return map;
	}

//	private void hae_bestglass_tilaussarjavalintalistat() {
//		try {
//
//			HashMap<String, H<String>> map = TietokantaKasittelyCustom
//					.hae_tilaussarjalista_bestglass();
//			List<String> toimitetut = map.get("toimitetut");
//			List<String> toimittamattomat = map.get("toimittamattomat");
//			List<String> kaikki_tilaussarjat = TietokantaKasittelyCustom
//					.hae_tilaussarjalista();
//			List<String> tarkistettu_lista1 = new Vector<String>();
//			List<String> tarkistettu_lista2 = new Vector<String>();
//			List<String> tarkistettu_lista_yhdistetty = new Vector<String>();
//			for (String tilaussarjavalinta : kaikki_tilaussarjat) {
//				String tilaussarjaid = tilaussarjavalinta.substring(
//						tilaussarjavalinta.indexOf("|") + 1, tilaussarjavalinta
//								.length());
//				if (toimittamattomat.contains(tilaussarjaid)) {
//					tarkistettu_lista1.add(tilaussarjavalinta);
//				}
//				if (toimitetut.contains(tilaussarjaid)) {
//					String sarjan_nimi = tilaussarjavalinta.substring(0,
//							tilaussarjavalinta.indexOf("|"));
//					String sarjaid = tilaussarjavalinta.substring(
//							tilaussarjavalinta.indexOf("|") + 1,
//							tilaussarjavalinta.length());
//					tarkistettu_lista2.add(sarjan_nimi + " (TOIMITETTU)|"
//							+ sarjaid);
//				}
//			}
//			Collections.sort(tarkistettu_lista1);
//			Collections.sort(tarkistettu_lista2);
//			tarkistettu_lista_yhdistetty.addAll(tarkistettu_lista1);
//			tarkistettu_lista_yhdistetty.addAll(tarkistettu_lista2);
//			this.getValintalistat().put("tilaussarjalista_numeroilla",
//					tarkistettu_lista_yhdistetty);
//			this.getValintalistat().put("tilaussarjalista",
//					tarkistettu_lista_yhdistetty);
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//
//	}

	private List<String> lisavarustevalintalista;

	public List<String> getLisavarustevalintalista() {
		if (lisavarustevalintalista == null) {
			lisavarustevalintalista = new Vector<String>();
		}
		return lisavarustevalintalista;
	}

	public void setLisavarustevalintalista(List<String> lisavarustevalintalista) {
		this.lisavarustevalintalista = lisavarustevalintalista;
	}

	private List<Tietokantaolio> ryhmitellyt_tilaussarjat() {
		List<Tietokantaolio> karmitilaukset = TietokantaKasittely
				.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.KARMITILAUS,
						TietokantaluokatTuotannon_ohjaus.VIEW_KARMITILAUKSET,
						TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		HashMap<String, Tietokantaolio> karmitilaukset_map = TietokantaKasittelyHelper
				.muodosta_listasta_map(karmitilaukset);
		List<Tietokantaolio> tilaussarjat = this
				.getVapaa_tietosisaltomap_oliolista().get(
						"tilaussarjat_karmitilaussivu_lukitut");
		List<Tietokantaolio> tilaussarjat_karmitilausluontiajalla = new Vector<Tietokantaolio>();
		for (Tietokantaolio tilaussarja : tilaussarjat) {
			String karmitilausid = tilaussarja.getDokumentin_kentat().get(
					"karmitilausid").getStringValue();
			Tietokantaolio karmitilaus = karmitilaukset_map.get(karmitilausid);
			if (karmitilaus != null) {
				Date karmitilaus_luotu = karmitilaus.getCreated();
				Dokumentin_kentta karmitilaus_luotu_kentta = new Dokumentin_kentta(
						DOKUMENTIN_KENTTATYYPPI.DATE);
				karmitilaus_luotu_kentta.setDateValue(karmitilaus_luotu);
				tilaussarja.getDokumenttiin_kuulumattomat_kentat().put(
						"karmitilaus_luotu", karmitilaus_luotu_kentta);
				tilaussarjat_karmitilausluontiajalla.add(tilaussarja);
			}
		}
		Collections.sort(tilaussarjat_karmitilausluontiajalla,
				Apufunktiot.Comparators.TILAUSSARJAT_BY_KARMITILAUSLUONTIAIKA);
		return tilaussarjat_karmitilausluontiajalla;
	}

	public void vapauta_tilaussarjat_karmitilaukselta(
			List<String> tilaussarjaidt) {
		if (tilaussarjaidt.size() > 0) {
			// muodostetaan tilaussarjoista map
			List<Tietokantaolio> tilaussarjat = this
					.getVapaa_tietosisaltomap_oliolista().get(
							"tilaussarjat_karmitilaussivu_lukitut");
			HashMap<String, Tietokantaolio> tilaussarjatMap = TietokantaKasittelyHelper
					.muodosta_listasta_map(tilaussarjat);
			// luodaan karmitilaus
			Tietokantaolio karmitilaus = Tietokantaoliovalinta
					.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.KARMITILAUS);
			karmitilaus.tallenna_kaikki_tiedot();
			for (String tilaussarjaid : tilaussarjaidt) {
				Tietokantaolio tilaussarja = tilaussarjatMap.get(tilaussarjaid);
				if (tilaussarja != null) {
					// sijoitetaan tilaussarja karmitilaukselle
					tilaussarja.getDokumentin_kentat().get("karmitilausid")
							.setStringValue("");
					tilaussarja.tallenna_kaikki_tiedot();
					// poistetaan tilaussarja vapaiden listalta
					tilaussarjat.remove(tilaussarja);
					// lis‰t‰‰n tilaussarja lukittujen listalle
					this.getVapaa_tietosisaltomap_oliolista().get(
							"tilaussarjat_karmitilaussivu_vapaat").add(
							tilaussarja);
				}
			}
		}

		// P‰ivitet‰‰n karmitilaukset
		HashMap<String, Tietokantaolio> karmitilaukset = new HashMap<String, Tietokantaolio>();
		List<Tietokantaolio> kaikki_karmitilaukset = TietokantaKasittely
				.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.KARMITILAUS,
						TietokantaluokatTuotannon_ohjaus.VIEW_KARMITILAUKSET,
						TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		HashMap<String, Tietokantaolio> karmitilaukset_map = TietokantaKasittelyHelper
				.muodosta_listasta_map(kaikki_karmitilaukset);
		List<Tietokantaolio> tilaussarjat_lukitut = this
				.getVapaa_tietosisaltomap_oliolista().get(
						"tilaussarjat_karmitilaussivu_lukitut");
		for (Tietokantaolio tilaussarja : tilaussarjat_lukitut) {
			String karmitilausid = tilaussarja.getDokumentin_kentat().get(
					"karmitilausid").getStringValue();
			if (!"".equals(karmitilausid)) {
				Tietokantaolio karmitilaus = karmitilaukset_map
						.get(karmitilausid);
				if (karmitilaus != null) {
					karmitilaukset.put(karmitilaus.getFormID(), karmitilaus);
				}
			}
		}

		List<Tietokantaolio> karmitilaukset_list = new Vector<Tietokantaolio>();
		for (Tietokantaolio kt : karmitilaukset.values()) {
			karmitilaukset_list.add(kt);
		}
		Collections
				.sort(
						karmitilaukset_list,
						Apufunktiot.Comparators.KARMITILAUSLAJITTELU_LUONTIAJAN_PERUSTEELLA);
		this.getVapaa_tietosisaltomap_oliolista().put("karmitilaukset",
				karmitilaukset_list);
		List<String> karmitilaukset_valintalista = Apufunktiot
				.valintalista_pvmlistasta(karmitilaukset_list);
		this.getValintalistat().put("karmitilaukset_valintalista",
				karmitilaukset_valintalista);

	}

	public void muodosta_tilaussarjoista_karmitilaus(
			List<String> tilaussarjaidt, String valittu_karmitilausid) {
		if (tilaussarjaidt.size() > 0) {
			// muodostetaan tilaussarjoista map
			List<Tietokantaolio> tilaussarjat = this
					.getVapaa_tietosisaltomap_oliolista().get(
							"tilaussarjat_karmitilaussivu_vapaat");
			HashMap<String, Tietokantaolio> tilaussarjatMap = TietokantaKasittelyHelper
					.muodosta_listasta_map(tilaussarjat);
			// luodaan karmitilaus
			if (valittu_karmitilausid == null) {
				Tietokantaolio karmitilaus = Tietokantaoliovalinta
						.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.KARMITILAUS);
				karmitilaus.tallenna_kaikki_tiedot();
				valittu_karmitilausid = karmitilaus.getFormID();
			}
			for (String tilaussarjaid : tilaussarjaidt) {
				Tietokantaolio tilaussarja = tilaussarjatMap.get(tilaussarjaid);
				if (tilaussarja != null) {
					// sijoitetaan tilaussarja karmitilaukselle
					tilaussarja.getDokumentin_kentat().get("karmitilausid")
							.setStringValue(valittu_karmitilausid);
					tilaussarja.tallenna_kaikki_tiedot();
					// poistetaan tilaussarja vapaiden listalta
					tilaussarjat.remove(tilaussarja);
					// lis‰t‰‰n tilaussarja lukittujen listalle
					this.getVapaa_tietosisaltomap_oliolista().get(
							"tilaussarjat_karmitilaussivu_lukitut").add(
							tilaussarja);
				}
			}
		}

		// P‰ivitet‰‰n karmitilaukset
		HashMap<String, Tietokantaolio> karmitilaukset = new HashMap<String, Tietokantaolio>();
		List<Tietokantaolio> kaikki_karmitilaukset = TietokantaKasittely
				.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.KARMITILAUS,
						TietokantaluokatTuotannon_ohjaus.VIEW_KARMITILAUKSET,
						TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		HashMap<String, Tietokantaolio> karmitilaukset_map = TietokantaKasittelyHelper
				.muodosta_listasta_map(kaikki_karmitilaukset);
		List<Tietokantaolio> tilaussarjat_lukitut = this
				.getVapaa_tietosisaltomap_oliolista().get(
						"tilaussarjat_karmitilaussivu_lukitut");
		for (Tietokantaolio tilaussarja : tilaussarjat_lukitut) {
			String karmitilausid = tilaussarja.getDokumentin_kentat().get(
					"karmitilausid").getStringValue();
			if (!"".equals(karmitilausid)) {
				Tietokantaolio karmitilaus = karmitilaukset_map
						.get(karmitilausid);
				if (karmitilaus != null) {
					karmitilaukset.put(karmitilaus.getFormID(), karmitilaus);
				}
			}
		}

		List<Tietokantaolio> karmitilaukset_list = new Vector<Tietokantaolio>();
		for (Tietokantaolio kt : karmitilaukset.values()) {
			karmitilaukset_list.add(kt);
		}
		Collections
				.sort(
						karmitilaukset_list,
						Apufunktiot.Comparators.KARMITILAUSLAJITTELU_LUONTIAJAN_PERUSTEELLA);
		this.getVapaa_tietosisaltomap_oliolista().put("karmitilaukset",
				karmitilaukset_list);
		List<String> karmitilaukset_valintalista = Apufunktiot
				.valintalista_pvmlistasta(karmitilaukset_list);
		this.getValintalistat().put("karmitilaukset_valintalista",
				karmitilaukset_valintalista);

	}

	public List<Tietokantaolio> tilaussarjat_karmitilauksittain() {
		List<Tietokantaolio> tilaussarjat_karmitilauksittain = new Vector<Tietokantaolio>();
		// List<Tietokantaolio> lukitut_tilaussarjat =
		// this.getVapaa_tietosisaltomap_oliolista().get("tilaussarjat_karmitilaussivu_lukitut");
		List<Tietokantaolio> lukitut_tilaussarjat = this
				.ryhmitellyt_tilaussarjat();
		String edellinen_karmitilausid = "";
		int karmitilauksen_koko = 0;

		for (Tietokantaolio tilaussarja : lukitut_tilaussarjat) {
			String ktid = tilaussarja.getDokumentin_kentat().get(
					"karmitilausid").getStringValue();
			if (karmitilauksen_koko > 0
					&& !edellinen_karmitilausid.equals(ktid)) {
				karmitilauksen_koko = 0;
			}
			if (karmitilauksen_koko < 1) {
				Dokumentin_kentta separator = new Dokumentin_kentta(
						DOKUMENTIN_KENTTATYYPPI.STRING);
				tilaussarja.getDokumenttiin_kuulumattomat_kentat().put(
						"separator", separator);
			}
			edellinen_karmitilausid = ktid;
			tilaussarjat_karmitilauksittain.add(tilaussarja);
			karmitilauksen_koko++;
		}

		return tilaussarjat_karmitilauksittain;
	}

	public void karmitilauskooste() {
		// System.out.println("karmitilauskooste");
		List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
		ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();
		for (int i = 0; i < ovilista.size(); ++i) {
			Ovi2 ovi = (Ovi2) ovilista.get(i);
			valitut_ovet.add(ovi);
		}
		Liite_karmitilauskooste_EXCEL.tulosta_karmitilauskooste(valitut_ovet);
	}

	public void karmitilaus_EXCEL_edux_tilaussarjoista(String karmitilausid) {
		List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
		ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();

		// etsit‰‰n tilaussarjat jotka kuuluvat karmitilaukselle
		List<Tietokantaolio> lukitut_tilaussarjat = this
				.getVapaa_tietosisaltomap_oliolista().get(
						"tilaussarjat_karmitilaussivu_lukitut");
		List<String> tilaussarjat = new Vector<String>();
		for (Tietokantaolio tilaussarja : lukitut_tilaussarjat) {
			if (karmitilausid.equals(tilaussarja.getDokumentin_kentat().get(
					"karmitilausid").getStringValue())) {
				tilaussarjat.add(tilaussarja.getFormID());
			}
		}

		// valitaan ovet jotka kuuluvat tilaussarjoille
		try {
			for (int i = 0; i < ovilista.size(); ++i) {
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if (tilaussarjat.contains(ovi.getDokumentin_kentat().get(
						"tilaussarjaid").getStringValue())) {
					if (ovi.getOviluokka().equals(ENUMS.OVILUOKKA.ULKO_OVI)
							|| ovi.getOviluokka().equals(
									ENUMS.OVILUOKKA.SISAOVI)) {
						valitut_ovet.add(ovi);
					}
				}
			}
			if (valitut_ovet.size() > 0) {
				Liite_karmitilaus_EXCEL
						.tulosta_lajiteltuna_omaan_tuotantoon_ja_muihin(
								valitut_ovet, karmitilausid);
				this.setVirheviesti("");
			} else {
				this
						.setVirheviesti("Valitse ainakin yksi sis‰- tai ulko-ovia sis‰lt‰v‰ sarja!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void karmitilaus_EXCEL_edux_poa_tilaussarjoista_jiiri(
			String karmitilausid) {
		List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
		ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();

		// etsit‰‰n tilaussarjat jotka kuuluvat karmitilaukselle
		List<Tietokantaolio> lukitut_tilaussarjat = this
				.getVapaa_tietosisaltomap_oliolista().get(
						"tilaussarjat_karmitilaussivu_lukitut");
		List<String> tilaussarjat = new Vector<String>();
		for (Tietokantaolio tilaussarja : lukitut_tilaussarjat) {
			if (karmitilausid.equals(tilaussarja.getDokumentin_kentat().get(
					"karmitilausid").getStringValue())) {
				tilaussarjat.add(tilaussarja.getFormID());
			}
		}

		// valitaan ovet jotka kuuluvat tilaussarjoille
		try {
			for (int i = 0; i < ovilista.size(); ++i) {
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if (tilaussarjat.contains(ovi.getDokumentin_kentat().get(
						"tilaussarjaid").getStringValue())) {
					if (ovi.getOviluokka().equals(ENUMS.OVILUOKKA.PARVEKEOVI)) {
						valitut_ovet.add(ovi);
					}
				}
			}
			if (valitut_ovet.size() > 0) {
				Liite_karmitilaus_poa_excel.tulosta_jiirin_versio(valitut_ovet);
				this.setVirheviesti("");
			} else {
				this
						.setVirheviesti("Valitse ainakin yksi parvekeovia sis‰lt‰v‰ tilaussarja!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void karmitilaus_EXCEL_edux_poa_tilaussarjoista(String karmitilausid) {
		List<Tietokantaolio> ovilista = new Vector<Tietokantaolio>();
		ovilista = this.getSisalto().get(TIETOKANTALUOKKA.OVI);
		Vector<Ovi2> valitut_ovet = new Vector<Ovi2>();

		// etsit‰‰n tilaussarjat jotka kuuluvat karmitilaukselle
		List<Tietokantaolio> lukitut_tilaussarjat = this
				.getVapaa_tietosisaltomap_oliolista().get(
						"tilaussarjat_karmitilaussivu_lukitut");
		List<String> tilaussarjat = new Vector<String>();
		for (Tietokantaolio tilaussarja : lukitut_tilaussarjat) {
			if (karmitilausid.equals(tilaussarja.getDokumentin_kentat().get(
					"karmitilausid").getStringValue())) {
				tilaussarjat.add(tilaussarja.getFormID());
			}
		}

		// valitaan ovet jotka kuuluvat tilaussarjoille
		try {
			for (int i = 0; i < ovilista.size(); ++i) {
				Ovi2 ovi = (Ovi2) ovilista.get(i);
				if (tilaussarjat.contains(ovi.getDokumentin_kentat().get(
						"tilaussarjaid").getStringValue())) {
					if (ovi.getOviluokka().equals(ENUMS.OVILUOKKA.PARVEKEOVI)) {
						valitut_ovet.add(ovi);
					}
				}
			}
			if (valitut_ovet.size() > 0) {
				Liite_karmitilaus_poa_excel
						.tulosta_skaalan_versio(valitut_ovet);
				this.setVirheviesti("");
			} else {
				this
						.setVirheviesti("Valitse ainakin yksi parvekeovia sis‰lt‰v‰ tilaussarja!");
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public String tilaussarjan_kokovaroitus() {
		try {
			int sarjan_koko = 0;
			String tilaussarjaid = null;
			String sarjan_nimi = "";
			for (Tietokantaolio tko : this.getNaytettavat_ovet()) {
				sarjan_koko += tko.getDokumentin_kentat().get("kpl")
						.getDoubleValue();
				tilaussarjaid = tko.getDokumentin_kentat().get("tilaussarjaid")
						.getStringValue();
			}
			for (String tilaussarjavalinta : this.getValintalistat().get(
					"tilaussarjalista")) {
				// System.out.println("tilaussarjavalinta: " +
				// tilaussarjavalinta);
				String id = tilaussarjavalinta.substring(tilaussarjavalinta
						.indexOf("|") + 1, tilaussarjavalinta.length());
				// System.out.println("id: " + id);
				if (id.equals(tilaussarjaid)) {
					sarjan_nimi = tilaussarjavalinta.substring(0,
							tilaussarjavalinta.indexOf("|"));
					// System.out.println("sarjan_nimi: " + sarjan_nimi);
				}
			}
			int max = 1000;
			String infoteksti = "";
			// System.out.println("tilaussarjaid: " + tilaussarjaid);
			// System.out.println("sarjan_nimi: " + sarjan_nimi);
			// System.out.println("sarjan_koko: " + sarjan_koko);
			if (sarjan_nimi.contains("poa")) {
				max = 30;
				infoteksti = "Maksimikoko poa-ovet- sarjoilla on " + max
						+ " ovea.";
			}
			if (sarjan_nimi.contains("paneeli")) {
				max = 40;
				infoteksti = "Maksimikoko paneeliovet- sarjoilla on " + max
						+ " ovea.";
			}
			if (sarjan_nimi.contains("levyovet")) {
				if (sarjan_nimi.contains("cimec")) {
					max = 50;
					infoteksti = "Maksimikoko levyovet cimec- sarjoilla on "
							+ max + " ovea.";
				} else {
					max = 60;
					infoteksti = "Maksimikoko levyovet- sarjoilla on " + max
							+ " ovea.";
				}
			}
			if (sarjan_koko > max) {
				return infoteksti + " Sarjassa t‰ll‰ hetkell‰ " + sarjan_koko
						+ "ovea!";
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "";
	}
	

	public static void tyolista_hoyla(List<Tietokantaolio> ovet) {
		try {

			for (int i = 0; i < 4; i++) {
				Calendar cal = Calendar.getInstance();
				cal.add(Calendar.DATE, 7 * i);

				TreeMap<String, Materiaalitieto> materiaalit = new TreeMap<String, Materiaalitieto>();
				String viikko = cal.get(Calendar.WEEK_OF_YEAR) + "-"
						+ cal.get(Calendar.YEAR);
				for (Tietokantaolio oviolio : ovet) {
					Ovi2 ovi = (Ovi2) oviolio;
					String tilaussarjaid = oviolio.getDokumentin_kentat().get("tilaussarjaid").getStringValue();
					if(!"".equals(tilaussarjaid)){
						String viikkojavuosi = ovi.hae_tuotantoviikko_ja_vuosi();
						if (viikko.equals(viikkojavuosi)) {
							List<Materiaalitieto> ovimateriaalit = ovi
									.hae_ovimateriaalit();
							for (Materiaalitieto ovimateriaali : ovimateriaalit) {
								if (ovimateriaali.getLeveys() > 0
										&& !"".equals(ovimateriaali.getLuokka())
										&& !"ei m‰‰ritetty".equals(ovimateriaali
												.getLuokka().trim())) {
									String avain = ovimateriaali.getLuokka() + "-"
											+ (int) ovimateriaali.getLeveys();
									// String avain = ovimateriaali.getLuokka() +
									// "-" + (int) ovimateriaali.getPaksuus() + "-"
									// + (int) ovimateriaali.getLeveys() + "-" +
									// ovimateriaali.getMateriaali() + "-" +
									// ovimateriaali.getTyyppi();
									Materiaalitieto materiaalikooste = materiaalit
											.get(avain);
									if (materiaalikooste == null) {
										materiaalikooste = new Materiaalitieto();
									}
									materiaalikooste.setLeveys(ovimateriaali
											.getLeveys());
									materiaalikooste.setPaksuus(ovimateriaali
											.getPaksuus());
									materiaalikooste.setPituus(materiaalikooste
											.getPituus()
											+ ovimateriaali.getPituus());
									materiaalikooste.setMateriaali(ovimateriaali
											.getMateriaali());
									materiaalikooste.setTyyppi(ovimateriaali
											.getTyyppi());
									materiaalikooste.setLuokka(ovimateriaali
											.getLuokka());
									materiaalit.put(avain, materiaalikooste);
								}
							}
						}
					}
				}

				Materiaalitieto muu_materiaali = new Materiaalitieto();
				muu_materiaali.setTyyppi("muu");
				materiaalit.put("muu", muu_materiaali);

				// Hoylan_tyolista_EXCEL.tulosta(materiaalit,viikko);
				TietokantaKasittelyCustom.tallenna_hoylan_viikkolista(
						materiaalit, cal);
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	public void log(String text) {
		// System.out.println(this.getClass().getName() + ": " + text);
	}

	/** Luo tabletin tyolaput (Tyolappu.xsp) valmiiksi listan valituille oville. Ks. Tyolappu_luonti. */
	/** K‰ynniss‰ olevan luonnin tunniste; itse tila on palvelimen muistissa (Tyolappu_luonti.hae). */
	private String tabletin_luonti;

	/** Aloittaa luonnin. Itse tyo tehdaan tabletin_tyolaput_jatka-kutsuilla pienissa erissa. */
	public void tabletin_tyolaput() {
		this.setVirheviesti("");
		this.tabletin_luonti = Tyolappu_luonti.aloita(this.getSisalto().get(TIETOKANTALUOKKA.OVI)).getTunniste();
	}

	/** Luo seuraavan eran tyolappuja (muutama sekunti). Sivu kutsuu tata, kunnes isTabletin_luonti_kesken() on false. */
	public void tabletin_tyolaput_jatka() {
		Tyolappu_luonti.jatka(Tyolappu_luonti.hae(this.tabletin_luonti), this.getSisalto().get(TIETOKANTALUOKKA.OVI));
	}

	public boolean isTabletin_luonti_kesken() {
		Tyolappu_luonti.Tila tila = Tyolappu_luonti.hae(this.tabletin_luonti);
		return tila != null && tila.isKesken();
	}

	/** Edistyminen tai lopputulos sivulla naytettavaksi; "" jos luontia ei ole aloitettu. */
	public String getTabletin_luonnin_viesti() {
		Tyolappu_luonti.Tila tila = Tyolappu_luonti.hae(this.tabletin_luonti);
		return tila == null ? "" : tila.getViesti();
	}
}
