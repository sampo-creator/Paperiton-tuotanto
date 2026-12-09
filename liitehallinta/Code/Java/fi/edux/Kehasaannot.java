package fi.edux;

import java.io.Serializable;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;

import testipackage.Ovi2;
import testipackage.ENUMS.RAKENNE;

import fi.customer.notesorm.Apufunktiot;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Basics;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;

/**
 * Kehavalintasaannot: ovirakenne + lasin Rak-nro (+ ovimalli) (+ valoaukko) -> sisa- ja ulkokeha.
 *
 * Luokassa on kolme osaa:
 *  1) Saanto        - yksi saantodokumentti (Form = "Kehasaanto", tuotannon ohjauksen tietokanta)
 *  2) Haku          - tulostuksen aikainen haku: oven Rak-nro haetaan samaa reittia kuin lasitilauksessa
 *                     ja saannoista valitaan tarkin osuma
 *  3) Kehasaannot   - yllapitosivun (asetukset_kehasaannot.xsp) tila, viewScope-olio
 *
 * Varastokoodit (Liite_kehatilaus_EXCEL2.hae_kehatiedot_varastoohjelmaa_varten) kayttavat samaa
 * hakua Haku.luo_jos_saantoja()-metodin kautta, joten kutsuviin luokkiin ei tarvita muutoksia.
 *
 * Tarkin osuma voittaa:
 *  taso 3: rakenne + Rak-nro + valoaukko
 *  taso 2: rakenne + Rak-nro + ovimalli
 *  taso 1: rakenne + Rak-nro
 *
 * VAIHTOSAANNOT (Vaihto, sama Form "Kehasaanto", kentta tyyppi = "vaihto"):
 *  Kun keha on valittu (uudella tai vanhalla saannolla), keha A vaihdetaan kehaksi B, jos ovi
 *  tayttaa vaihdon ehdot: vari (tekstipala, jonka oven vari sisaltaa; sisakehalle verrataan
 *  sisavaria, ulkokehalle ulkovaria) ja/tai palotiiviste (on / ei ole), valinnaisesti
 *  vain tietylle rakenteelle ja vain sisa- tai ulkokehalle. Esim. "Lasikeha suora, muovi O13"
 *  -> "Lasikeha suora, koivu O13", kun vari sisaltaa "koivu". Ovikohtaista kehapoikkeusta
 *  ei vaihdeta. Jos useampi vaihto osuu, eniten ehtoja sisaltava voittaa. Vaihtoja ei ketjuteta.
 *
 * Saannot eivat kayta Tietokantaolio-luokkia, joten Tietokantaoliovalinta- ja
 * TietokantaluokatTuotannon_ohjaus-luokkiin ei tarvita muutoksia. Lomaketta ei tarvita.
 * Nakyma "Kehasaannot" (SELECT Form = "Kehasaanto") nopeuttaa latausta; jos sita ei ole,
 * saannot haetaan tietokantahaulla.
 */
public class Kehasaannot implements Serializable {
	private static final long serialVersionUID = 1L;

	public static final String FORM = "Kehasaanto";
	public static final String VIEW = "Kehasaannot";
	public static final String ID_KENTTA = "kehasaantoid";

	/** Jos true, kehatilaukseen tulee rivi "KEHA PUUTTUU", kun rakenteelle on saantoja mutta ovelle ei loydy kehaa. */
	public static final boolean VIRHERIVI_PUUTTUVASTA_KEHASTA = true;

	public static final int TASO_YLEINEN = 1;
	public static final int TASO_OVIMALLI = 2;
	public static final int TASO_VALOAUKKO = 3;

	// =====================================================================================
	// 1) SAANTO
	// =====================================================================================

	public static class Saanto implements Serializable {
		private static final long serialVersionUID = 1L;

		private String unid = "";
		private String id = "";
		private String ovirakenne = "";
		private List<String> rak_nrot = new Vector<String>();
		private List<String> ovimallit = new Vector<String>();
		private String valoaukko = "";
		private String sisakeha = "";
		private String ulkokeha = "";
		private String selite = "";

		public Saanto kopio(){
			Saanto k = new Saanto();
			k.unid = unid;
			k.id = id;
			k.ovirakenne = ovirakenne;
			k.rak_nrot = new Vector<String>(rak_nrot);
			k.ovimallit = new Vector<String>(ovimallit);
			k.valoaukko = valoaukko;
			k.sisakeha = sisakeha;
			k.ulkokeha = ulkokeha;
			k.selite = selite;
			return k;
		}

		public int getTaso(){
			if(!tyhja(valoaukko)){
				return TASO_VALOAUKKO;
			}
			if(ovimallit.size() > 0){
				return TASO_OVIMALLI;
			}
			return TASO_YLEINEN;
		}

		/** Rak-nrot pilkuilla eroteltuna, esim. "56, 59". Sivun tekstikentta on sidottu tahan. */
		public String getRak_nrot_teksti(){
			StringBuffer sb = new StringBuffer();
			for(int i = 0; i < rak_nrot.size(); ++i){
				if(i > 0){
					sb.append(", ");
				}
				sb.append(rak_nrot.get(i));
			}
			return sb.toString();
		}

		public void setRak_nrot_teksti(String teksti){
			rak_nrot = pilko(teksti);
		}

		public String getUnid() { return unid; }
		public void setUnid(String unid) { this.unid = eityhja(unid); }
		public String getId() { return id; }
		public void setId(String id) { this.id = eityhja(id); }
		public String getOvirakenne() { return ovirakenne; }
		public void setOvirakenne(String ovirakenne) { this.ovirakenne = eityhja(ovirakenne); }
		public List<String> getRak_nrot() { return rak_nrot; }
		public void setRak_nrot(List<String> rak_nrot) { this.rak_nrot = rak_nrot == null ? new Vector<String>() : rak_nrot; }
		public List<String> getOvimallit() { return ovimallit; }
		public void setOvimallit(List<String> ovimallit) { this.ovimallit = ovimallit == null ? new Vector<String>() : ovimallit; }
		public String getValoaukko() { return valoaukko; }
		public void setValoaukko(String valoaukko) { this.valoaukko = eityhja(valoaukko); }
		public String getSisakeha() { return sisakeha; }
		public void setSisakeha(String sisakeha) { this.sisakeha = eityhja(sisakeha); }
		public String getUlkokeha() { return ulkokeha; }
		public void setUlkokeha(String ulkokeha) { this.ulkokeha = eityhja(ulkokeha); }
		public String getSelite() { return selite; }
		public void setSelite(String selite) { this.selite = eityhja(selite); }
	}

	public static final String TYYPPI_KENTTA = "tyyppi";
	public static final String TYYPPI_VAIHTO = "vaihto";

	/** Kehan vaihtosaanto: keha A -> keha B varin ja/tai palotiivisteen perusteella. */
	public static class Vaihto implements Serializable {
		private static final long serialVersionUID = 1L;

		private String unid = "";
		private String id = "";
		private String mista_keha = "";
		private String mihin_keha = "";
		/** "" = seka sisa- etta ulkokeha, "sisa" tai "ulko" */
		private String puoli = "";
		private String ovirakenne = "";
		private List<String> varit = new Vector<String>();
		/** "" = ei valia, "kylla" tai "ei" */
		private String palotiiviste = "";
		private String selite = "";

		public Vaihto kopio(){
			Vaihto k = new Vaihto();
			k.unid = unid;
			k.id = id;
			k.mista_keha = mista_keha;
			k.mihin_keha = mihin_keha;
			k.puoli = puoli;
			k.ovirakenne = ovirakenne;
			k.varit = new Vector<String>(varit);
			k.palotiiviste = palotiiviste;
			k.selite = selite;
			return k;
		}

		/** Ehtojen maara: tarkempi vaihto voittaa. */
		public int getEhtojen_lkm(){
			int n = 0;
			if(varit.size() > 0){
				++n;
			}
			if(!tyhja(palotiiviste)){
				++n;
			}
			if(!tyhja(ovirakenne)){
				++n;
			}
			if(!tyhja(puoli)){
				++n;
			}
			return n;
		}

		public String getVarit_teksti(){
			return yhdista(varit);
		}

		public void setVarit_teksti(String teksti){
			varit = pilko_varit(teksti);
		}

		public String getUnid() { return unid; }
		public void setUnid(String unid) { this.unid = eityhja(unid); }
		public String getId() { return id; }
		public void setId(String id) { this.id = eityhja(id); }
		public String getMista_keha() { return mista_keha; }
		public void setMista_keha(String mista_keha) { this.mista_keha = eityhja(mista_keha); }
		public String getMihin_keha() { return mihin_keha; }
		public void setMihin_keha(String mihin_keha) { this.mihin_keha = eityhja(mihin_keha); }
		public String getPuoli() { return puoli; }
		public void setPuoli(String puoli) { this.puoli = eityhja(puoli); }
		public String getOvirakenne() { return ovirakenne; }
		public void setOvirakenne(String ovirakenne) { this.ovirakenne = eityhja(ovirakenne); }
		public List<String> getVarit() { return varit; }
		public void setVarit(List<String> varit) { this.varit = varit == null ? new Vector<String>() : varit; }
		public String getPalotiiviste() { return palotiiviste; }
		public void setPalotiiviste(String palotiiviste) { this.palotiiviste = eityhja(palotiiviste); }
		public String getSelite() { return selite; }
		public void setSelite(String selite) { this.selite = eityhja(selite); }
	}

	/** Haun tulos: osunut saanto ja taso, jolla se osui. */
	public static class Osuma implements Serializable {
		private static final long serialVersionUID = 1L;
		private Saanto saanto;
		private int taso;

		public Osuma(Saanto saanto, int taso){
			this.saanto = saanto;
			this.taso = taso;
		}
		public Saanto getSaanto() { return saanto; }
		public int getTaso() { return taso; }
	}

	/** Yllapitosivun testihaun tulosrivi: yhden oven yksi valoaukko. */
	public static class Testirivi implements Serializable {
		private static final long serialVersionUID = 1L;
		private String ovi = "";
		private String ovimalli = "";
		private String rakenne = "";
		private String valoaukko = "";
		private String rak_nro = "";
		private String ulkovari = "";
		private String sisavari = "";
		private String palotiiviste = "";
		private String lahde = "";
		private String sisakeha = "";
		private String ulkokeha = "";

		public String getOvi() { return ovi; }
		public String getOvimalli() { return ovimalli; }
		public String getRakenne() { return rakenne; }
		public String getValoaukko() { return valoaukko; }
		public String getRak_nro() { return rak_nro; }
		public String getUlkovari() { return ulkovari; }
		public String getSisavari() { return sisavari; }
		public String getPalotiiviste() { return palotiiviste; }
		public String getLahde() { return lahde; }
		public String getSisakeha() { return sisakeha; }
		public String getUlkokeha() { return ulkokeha; }
	}

	// =====================================================================================
	// APUFUNKTIOT
	// =====================================================================================

	/** Tyhja tai "Ei valittu" tulkitaan valitsemattomaksi. */
	public static boolean tyhja(String s){
		if(s == null){
			return true;
		}
		String t = s.trim();
		return "".equals(t) || "-".equals(t) || "Ei valittu".equals(t);
	}

	/** Sivun valintalistojen tyhja valinta on "-" (tai vanhoilla sivuilla "Ei valittu"): tallennetaan tyhjana. */
	private static String eityhja(String s){
		if(s == null){
			return "";
		}
		String t = s.trim();
		if("-".equals(t) || "Ei valittu".equals(t)){
			return "";
		}
		return t;
	}

	/** "56, 59;60 61" -> [56, 59, 60, 61], ei tuplia. */
	public static List<String> pilko(String teksti){
		List<String> tulos = new Vector<String>();
		if(teksti == null){
			return tulos;
		}
		String[] osat = teksti.split("[,;\\s]+");
		for(int i = 0; i < osat.length; ++i){
			String osa = osat[i].trim();
			if(!"".equals(osa) && !tulos.contains(osa)){
				tulos.add(osa);
			}
		}
		return tulos;
	}

	/** Varien tekstipalat erotellaan pilkulla tai puolipisteella (ei valilyonnilla: "RAL 9005" on yksi pala). */
	public static List<String> pilko_varit(String teksti){
		List<String> tulos = new Vector<String>();
		if(teksti == null){
			return tulos;
		}
		String[] osat = teksti.split("[,;]+");
		for(int i = 0; i < osat.length; ++i){
			String osa = osat[i].trim();
			if(!"".equals(osa) && !tulos.contains(osa)){
				tulos.add(osa);
			}
		}
		return tulos;
	}

	private static String yhdista(List<String> lista){
		StringBuffer sb = new StringBuffer();
		for(int i = 0; i < lista.size(); ++i){
			if(i > 0){
				sb.append(", ");
			}
			sb.append(lista.get(i));
		}
		return sb.toString();
	}

	/** Onko oven palotiiviste-kentassa palotiiviste ("Ei palotiivistetta" ja tyhja = ei). */
	public static boolean on_palotiiviste(String oven_palotiiviste){
		if(oven_palotiiviste == null){
			return false;
		}
		String t = oven_palotiiviste.trim().toLowerCase();
		if("".equals(t) || "-".equals(t) || "ei valittu".equals(t)){
			return false;
		}
		return !(t.equals("ei") || t.startsWith("ei "));
	}

	/** Varilla ehdoton vaihto osuu aina; muuten oven varin pitaa sisaltaa jokin tekstipala. */
	private static boolean vari_osuu(List<String> varit, String oven_vari){
		if(varit.size() == 0){
			return true;
		}
		if(oven_vari == null || "".equals(oven_vari.trim())){
			return false;
		}
		String v = oven_vari.toLowerCase();
		for(String pala: varit){
			if(v.contains(pala.toLowerCase())){
				return true;
			}
		}
		return false;
	}

	/**
	 * Etsii vaihdon kehalle. Palauttaa osuneen vaihdon tai null.
	 *
	 * @param kehaid jo valitun kehavaihtoehdon id
	 * @param avain "sisa" tai "ulko"
	 * @param oven_vari sen puolen vari (sisakehalle sisavari, ulkokehalle ulkovari), null = ei tiedossa
	 * @param palotiiviste oven palotiiviste-kentan teksti, null = ei tiedossa
	 */
	public static Vaihto etsi_vaihto(List<Vaihto> vaihdot, String kehaid, String avain, String ovirakenne, String oven_vari, String palotiiviste){
		if(vaihdot == null || tyhja(kehaid)){
			return null;
		}
		Vaihto paras = null;
		for(Vaihto v: vaihdot){
			if(!kehaid.equals(v.getMista_keha())){
				continue;
			}
			if(!tyhja(v.getPuoli()) && !v.getPuoli().equals(avain)){
				continue;
			}
			if(!tyhja(v.getOvirakenne()) && !v.getOvirakenne().equals(ovirakenne)){
				continue;
			}
			if(!vari_osuu(v.getVarit(), oven_vari)){
				continue;
			}
			if("kylla".equals(v.getPalotiiviste())){
				if(palotiiviste == null || !on_palotiiviste(palotiiviste)){
					continue;
				}
			}
			else if("ei".equals(v.getPalotiiviste())){
				if(palotiiviste == null || on_palotiiviste(palotiiviste)){
					continue;
				}
			}
			if(paras == null || v.getEhtojen_lkm() > paras.getEhtojen_lkm()){
				paras = v;
			}
		}
		return paras;
	}

	private static boolean samat_listat(List<String> a, List<String> b){
		if(a.size() != b.size()){
			return false;
		}
		for(String x: a){
			boolean loytyi = false;
			for(String y: b){
				if(x.equalsIgnoreCase(y)){
					loytyi = true;
					break;
				}
			}
			if(!loytyi){
				return false;
			}
		}
		return true;
	}

	/** Vaihto, jolla on sama lahtokeha ja samat ehdot (paallekkainen), tai null. */
	public static Vaihto etsi_paallekkainen_vaihto(List<Vaihto> vaihdot, Vaihto ehdokas){
		for(Vaihto v: vaihdot){
			if(!tyhja(ehdokas.getUnid()) && ehdokas.getUnid().equals(v.getUnid())){
				continue;
			}
			if(!ehdokas.getMista_keha().equals(v.getMista_keha())){
				continue;
			}
			boolean puoli_paallekkain = tyhja(ehdokas.getPuoli()) || tyhja(v.getPuoli()) || ehdokas.getPuoli().equals(v.getPuoli());
			if(!puoli_paallekkain){
				continue;
			}
			if(ehdokas.getOvirakenne().equals(v.getOvirakenne())
					&& ehdokas.getPuoli().equals(v.getPuoli())
					&& ehdokas.getPalotiiviste().equals(v.getPalotiiviste())
					&& samat_listat(ehdokas.getVarit(), v.getVarit())){
				return v;
			}
		}
		return null;
	}

	/**
	 * Tarkimman osuman haku. Kaytetaan seka tulostuksessa etta yllapitosivun testihaussa.
	 *
	 * @param vain_yleinen jos true, ovimalli- ja valoaukkokohtaisia saantoja ei huomioida
	 */
	public static Osuma etsi(List<Saanto> saannot, String rakenne, String rak_nro, String ovimalli, String valoaukko, boolean vain_yleinen){
		if(saannot == null || tyhja(rakenne) || tyhja(rak_nro)){
			return null;
		}
		String haettava_rak_nro = rak_nro.trim();
		Saanto paras = null;
		int paras_taso = 0;
		for(Saanto s: saannot){
			if(!rakenne.equals(s.getOvirakenne())){
				continue;
			}
			if(!s.getRak_nrot().contains(haettava_rak_nro)){
				continue;
			}
			int taso = s.getTaso();
			if(taso == TASO_VALOAUKKO){
				if(vain_yleinen || valoaukko == null || !s.getValoaukko().equals(valoaukko)){
					continue;
				}
			}
			else if(taso == TASO_OVIMALLI){
				if(vain_yleinen || ovimalli == null || !s.getOvimallit().contains(ovimalli)){
					continue;
				}
			}
			if(taso > paras_taso){
				paras = s;
				paras_taso = taso;
			}
		}
		if(paras == null){
			return null;
		}
		return new Osuma(paras, paras_taso);
	}

	/**
	 * Palauttaa saannon, jonka kanssa ehdokas on paallekkainen (sama rakenne, sama tarkkuustaso,
	 * yhteinen Rak-nro ja sama kohde), tai null jos paallekkaisyytta ei ole.
	 */
	public static Saanto etsi_paallekkainen(List<Saanto> saannot, Saanto ehdokas){
		for(Saanto s: saannot){
			if(!tyhja(ehdokas.getUnid()) && ehdokas.getUnid().equals(s.getUnid())){
				continue;
			}
			if(!ehdokas.getOvirakenne().equals(s.getOvirakenne())){
				continue;
			}
			boolean yhteinen_rak_nro = false;
			for(String nro: ehdokas.getRak_nrot()){
				if(s.getRak_nrot().contains(nro)){
					yhteinen_rak_nro = true;
					break;
				}
			}
			if(!yhteinen_rak_nro){
				continue;
			}
			int taso = ehdokas.getTaso();
			if(taso != s.getTaso()){
				continue;
			}
			if(taso == TASO_YLEINEN){
				return s;
			}
			if(taso == TASO_VALOAUKKO){
				if(ehdokas.getValoaukko().equals(s.getValoaukko())){
					return s;
				}
				continue;
			}
			for(String malli: ehdokas.getOvimallit()){
				if(s.getOvimallit().contains(malli)){
					return s;
				}
			}
		}
		return null;
	}

	// =====================================================================================
	// TIETOKANTA
	// =====================================================================================

	@SuppressWarnings("unchecked")
	private static List<String> lue_lista(Document doc, String kentta) throws Exception {
		List<String> tulos = new Vector<String>();
		Vector arvot = doc.getItemValue(kentta);
		if(arvot == null){
			return tulos;
		}
		for(int i = 0; i < arvot.size(); ++i){
			Object o = arvot.get(i);
			if(o == null){
				continue;
			}
			String s;
			if(o instanceof Double){
				double d = ((Double) o).doubleValue();
				if(d == Math.floor(d)){
					s = Long.toString((long) d);
				}
				else{
					s = o.toString();
				}
			}
			else{
				s = o.toString().trim();
			}
			if(!"".equals(s) && !tulos.contains(s)){
				tulos.add(s);
			}
		}
		return tulos;
	}

	private static Saanto lue_saanto(Document doc) throws Exception {
		Saanto s = new Saanto();
		s.setUnid(doc.getUniversalID());
		s.setId(doc.getItemValueString(ID_KENTTA));
		s.setOvirakenne(doc.getItemValueString("ovirakenne"));
		s.setRak_nrot(lue_lista(doc, "rak_nrot"));
		s.setOvimallit(lue_lista(doc, "ovimallit"));
		s.setValoaukko(doc.getItemValueString("valoaukko"));
		s.setSisakeha(doc.getItemValueString("sisakeha"));
		s.setUlkokeha(doc.getItemValueString("ulkokeha"));
		s.setSelite(doc.getItemValueString("selite"));
		return s;
	}

	/** Lukee kaikki saannot. Virhetilanteessa palauttaa tyhjan listan, jolloin kaytetaan vanhoja saantoja. */
	public static List<Saanto> lataa_saannot(){
		List<Saanto> saannot = new Vector<Saanto>();
		Database db = null;
		View view = null;
		ViewEntryCollection vec = null;
		ViewEntry ve = null;
		ViewEntry seuraava = null;
		DocumentCollection dc = null;
		try{
			db = TietokantaKasittely.hae_tietokanta(TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			view = db.getView(VIEW);
			if(view != null){
				view.refresh();
				view.setAutoUpdate(false);
				vec = view.getAllEntries();
				ve = vec.getFirstEntry();
				while(ve != null){
					if(ve.isDocument()){
						Document doc = ve.getDocument();
						if(!TYYPPI_VAIHTO.equals(doc.getItemValueString(TYYPPI_KENTTA))){
							saannot.add(lue_saanto(doc));
						}
						doc.recycle();
					}
					seuraava = vec.getNextEntry(ve);
					ve.recycle();
					ve = seuraava;
				}
			}
			else{
				//Nakymaa ei ole viela tehty: haetaan tietokantahaulla (hitaampi)
				dc = db.search("Form = \"" + FORM + "\" & " + TYYPPI_KENTTA + " != \"" + TYYPPI_VAIHTO + "\"");
				Document doc = dc.getFirstDocument();
				while(doc != null){
					saannot.add(lue_saanto(doc));
					Document seuraava_doc = dc.getNextDocument(doc);
					doc.recycle();
					doc = seuraava_doc;
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		Basics.incinerate(seuraava, ve, vec, dc, view, db);
		return saannot;
	}

	private static Vaihto lue_vaihto(Document doc) throws Exception {
		Vaihto v = new Vaihto();
		v.setUnid(doc.getUniversalID());
		v.setId(doc.getItemValueString(ID_KENTTA));
		v.setMista_keha(doc.getItemValueString("mista_keha"));
		v.setMihin_keha(doc.getItemValueString("mihin_keha"));
		v.setPuoli(doc.getItemValueString("puoli"));
		v.setOvirakenne(doc.getItemValueString("ovirakenne"));
		v.setVarit(lue_lista(doc, "varit"));
		v.setPalotiiviste(doc.getItemValueString("palotiiviste"));
		v.setSelite(doc.getItemValueString("selite"));
		return v;
	}

	/** Lukee kaikki vaihtosaannot. Virhetilanteessa tyhja lista (ei vaihtoja). */
	public static List<Vaihto> lataa_vaihdot(){
		List<Vaihto> vaihdot = new Vector<Vaihto>();
		Database db = null;
		View view = null;
		ViewEntryCollection vec = null;
		ViewEntry ve = null;
		ViewEntry seuraava = null;
		DocumentCollection dc = null;
		try{
			db = TietokantaKasittely.hae_tietokanta(TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			view = db.getView(VIEW);
			if(view != null){
				view.refresh();
				view.setAutoUpdate(false);
				vec = view.getAllEntries();
				ve = vec.getFirstEntry();
				while(ve != null){
					if(ve.isDocument()){
						Document doc = ve.getDocument();
						if(TYYPPI_VAIHTO.equals(doc.getItemValueString(TYYPPI_KENTTA))){
							vaihdot.add(lue_vaihto(doc));
						}
						doc.recycle();
					}
					seuraava = vec.getNextEntry(ve);
					ve.recycle();
					ve = seuraava;
				}
			}
			else{
				dc = db.search("Form = \"" + FORM + "\" & " + TYYPPI_KENTTA + " = \"" + TYYPPI_VAIHTO + "\"");
				Document doc = dc.getFirstDocument();
				while(doc != null){
					vaihdot.add(lue_vaihto(doc));
					Document seuraava_doc = dc.getNextDocument(doc);
					doc.recycle();
					doc = seuraava_doc;
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		Basics.incinerate(seuraava, ve, vec, dc, view, db);
		return vaihdot;
	}

	private static void kirjoita_lista(Document doc, String kentta, List<String> arvot) throws Exception {
		if(arvot == null || arvot.size() == 0){
			doc.replaceItemValue(kentta, "");
			return;
		}
		Vector<String> v = new Vector<String>();
		for(String arvo: arvot){
			v.add(arvo);
		}
		doc.replaceItemValue(kentta, v);
	}

	/** Tallentaa saannon. Palauttaa true jos tallennus onnistui. */
	public static boolean tallenna_saanto(Saanto s){
		boolean ok = false;
		Database db = null;
		Document doc = null;
		try{
			db = TietokantaKasittely.hae_tietokanta(TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			if(!tyhja(s.getUnid())){
				doc = db.getDocumentByUNID(s.getUnid());
			}
			else{
				doc = db.createDocument();
				doc.replaceItemValue("Form", FORM);
				doc.replaceItemValue(ID_KENTTA, doc.getUniversalID());
			}
			if(doc != null){
				doc.replaceItemValue("ovirakenne", s.getOvirakenne());
				kirjoita_lista(doc, "rak_nrot", s.getRak_nrot());
				kirjoita_lista(doc, "ovimallit", s.getOvimallit());
				doc.replaceItemValue("valoaukko", s.getValoaukko());
				doc.replaceItemValue("sisakeha", s.getSisakeha());
				doc.replaceItemValue("ulkokeha", s.getUlkokeha());
				doc.replaceItemValue("selite", s.getSelite());
				ok = doc.save(true, false);
				s.setUnid(doc.getUniversalID());
				s.setId(doc.getItemValueString(ID_KENTTA));
			}
		}
		catch(Exception e){
			e.printStackTrace();
			ok = false;
		}
		Basics.incinerate(doc, db);
		return ok;
	}

	/** Tallentaa vaihtosaannon. Palauttaa true jos tallennus onnistui. */
	public static boolean tallenna_vaihto(Vaihto v){
		boolean ok = false;
		Database db = null;
		Document doc = null;
		try{
			db = TietokantaKasittely.hae_tietokanta(TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			if(!tyhja(v.getUnid())){
				doc = db.getDocumentByUNID(v.getUnid());
			}
			else{
				doc = db.createDocument();
				doc.replaceItemValue("Form", FORM);
				doc.replaceItemValue(TYYPPI_KENTTA, TYYPPI_VAIHTO);
				doc.replaceItemValue(ID_KENTTA, doc.getUniversalID());
			}
			if(doc != null){
				doc.replaceItemValue("mista_keha", v.getMista_keha());
				doc.replaceItemValue("mihin_keha", v.getMihin_keha());
				doc.replaceItemValue("puoli", v.getPuoli());
				doc.replaceItemValue("ovirakenne", v.getOvirakenne());
				kirjoita_lista(doc, "varit", v.getVarit());
				doc.replaceItemValue("palotiiviste", v.getPalotiiviste());
				doc.replaceItemValue("selite", v.getSelite());
				ok = doc.save(true, false);
				v.setUnid(doc.getUniversalID());
				v.setId(doc.getItemValueString(ID_KENTTA));
			}
		}
		catch(Exception e){
			e.printStackTrace();
			ok = false;
		}
		Basics.incinerate(doc, db);
		return ok;
	}

	/** Poistaa dokumentin (saanto tai vaihto) unidilla: form vaihdetaan arvoon "poisto". */
	private static boolean poista_unidilla(String unid){
		boolean ok = false;
		Database db = null;
		Document doc = null;
		try{
			if(!tyhja(unid)){
				db = TietokantaKasittely.hae_tietokanta(TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				doc = db.getDocumentByUNID(unid);
				if(doc != null){
					doc.replaceItemValue("Form", "poisto");
					doc.replaceItemValue("vanha_form", FORM);
					ok = doc.save(true, false);
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
			ok = false;
		}
		Basics.incinerate(doc, db);
		return ok;
	}

	public static boolean poista_vaihto_kannasta(Vaihto v){
		return poista_unidilla(v.getUnid());
	}

	/** Poistaa saannon samalla tavalla kuin muutkin dokumentit: form vaihdetaan arvoon "poisto". */
	public static boolean poista_saanto(Saanto s){
		boolean ok = false;
		Database db = null;
		Document doc = null;
		try{
			if(!tyhja(s.getUnid())){
				db = TietokantaKasittely.hae_tietokanta(TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				doc = db.getDocumentByUNID(s.getUnid());
				if(doc != null){
					doc.replaceItemValue("Form", "poisto");
					doc.replaceItemValue("vanha_form", FORM);
					ok = doc.save(true, false);
				}
			}
		}
		catch(Exception e){
			e.printStackTrace();
			ok = false;
		}
		Basics.incinerate(doc, db);
		return ok;
	}

	/** Samat listat kuin Liitehallinta_uusi valittaa lasi- ja kehatilaukselle. */
	public static List<Tietokantaolio> lataa_lasirakennetiedot_uudet(){
		return TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_YHDISTETTY, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
	}

	public static List<Tietokantaolio> lataa_lasirakennetiedot_vanhat(){
		return TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.LASIRAKENNETIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_LASIRAKENNETIEDOT_KAIKKI, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
	}

	// =====================================================================================
	// 2) HAKU (tulostuksen aikainen)
	// =====================================================================================

	/**
	 * Luodaan kerran tulostusta kohti. Lukee saannot muistiin ja pitaa valimuistissa
	 * ovien Rak-nrot, ovikohtaiset kehapoikkeukset ja kehavaihtoehdot.
	 */
	public static class Haku {
		private List<Saanto> saannot;
		private List<Vaihto> vaihdot = new Vector<Vaihto>();
		private HashMap<String, String[]> lisatieto_valimuisti = new HashMap<String, String[]>();
		/** lasiaukko|kaynti_tai_levike|avain -> tehty vaihto (testihakua varten) */
		private HashMap<String, Vaihto> tehdyt_vaihdot = new HashMap<String, Vaihto>();
		private List<Tietokantaolio> lasirakennetiedot_kaikki_uudet;
		private List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat;
		private HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId;
		private Liite_lasitilaus_EXCEL.Lasirakennehaku lasirakennehaku;
		private HashMap<String, String> rak_nro_valimuisti = new HashMap<String, String>();
		private HashMap<String, Tietokantaolio> poikkeus_valimuisti = new HashMap<String, Tietokantaolio>();
		private HashMap<String, Tietokantaolio> keha_valimuisti = new HashMap<String, Tietokantaolio>();
		private List<String> rakenteet_joilla_saantoja = new Vector<String>();

		public Haku(List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat, HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId){
			this(lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat, lasikootByOvimalliId, Kehasaannot.lataa_saannot());
			this.vaihdot = Kehasaannot.lataa_vaihdot();
		}

		private Haku(List<Tietokantaolio> lasirakennetiedot_kaikki_uudet, List<Tietokantaolio> lasirakennetiedot_kaikki_vanhat, HashMap<String, List<Tietokantaolio>> lasikootByOvimalliId, List<Saanto> saannot){
			this.lasirakennetiedot_kaikki_uudet = lasirakennetiedot_kaikki_uudet;
			this.lasirakennetiedot_kaikki_vanhat = lasirakennetiedot_kaikki_vanhat;
			this.lasikootByOvimalliId = lasikootByOvimalliId;
			this.saannot = saannot;
			for(Saanto s: saannot){
				if(!rakenteet_joilla_saantoja.contains(s.getOvirakenne())){
					rakenteet_joilla_saantoja.add(s.getOvirakenne());
				}
			}
		}

		/**
		 * Haku kutsujille, joilla ei ole lasirakennetietoja valmiina (varastokoodit).
		 * Saannot luetaan ensin; lasirakennetiedot ladataan vain jos saantoja on, joten
		 * ilman saantoja tasta ei tule lisakuormaa. Palauttaa null jos saantoja ei ole
		 * tai lataus epaonnistuu, jolloin kutsuja kayttaa vanhoja saantoja.
		 */
		public static Haku luo_jos_saantoja(){
			try{
				List<Saanto> saannot = Kehasaannot.lataa_saannot();
				List<Vaihto> vaihdot = Kehasaannot.lataa_vaihdot();
				if(saannot.size() == 0 && vaihdot.size() == 0){
					return null;
				}
				Haku haku = new Haku(lataa_lasirakennetiedot_uudet(), lataa_lasirakennetiedot_vanhat(), null, saannot);
				haku.vaihdot = vaihdot;
				return haku;
			}
			catch(Exception e){
				e.printStackTrace();
				return null;
			}
		}

		public boolean on_saantoja(){
			return saannot.size() > 0;
		}

		/** Onko ovelle valittu keha kasittelysivulla (sisa tai ulko). */
		public boolean on_ovikohtainen_kehapoikkeus(Ovi2 ovi, String kaynti_tai_levikeovi){
			try{
				Tietokantaolio poikkeus = hae_ovikohtainen_poikkeus(ovi, kaynti_tai_levikeovi);
				if(poikkeus == null){
					return false;
				}
				return !tyhja(kentta(poikkeus, "sisakeha")) || !tyhja(kentta(poikkeus, "ulkokeha"));
			}
			catch(Exception e){
				e.printStackTrace();
				return false;
			}
		}

		public boolean rakenteella_on_saantoja(String ovirakenneid){
			return rakenteet_joilla_saantoja.contains(ovirakenneid);
		}

		private static String kentta(Tietokantaolio olio, String nimi){
			Dokumentin_kentta k = olio.getDokumentin_kentat().get(nimi);
			if(k == null || k.getStringValue() == null){
				return "";
			}
			return k.getStringValue().trim();
		}

		private HashMap<String, List<Tietokantaolio>> lasikoot(){
			if(lasikootByOvimalliId == null){
				lasikootByOvimalliId = TietokantaKasittelyHelper.muodosta_listasta_map_valitulla_kenttanimella(Asetushallinta.hae_kaikki_ovimallikohtaiset_lasikoot(), "ovimalli");
			}
			return lasikootByOvimalliId;
		}

		/**
		 * Oven lasin Rak-nro samaa reittia kuin lasitilauksessa (Liite_lasitilaus_EXCEL.tayta):
		 * kerrostaso-ovella lasivahvuus-valinnan kautta, muilla hae_lasirakenteet-metodilla.
		 * Palauttaa "" jos Rak-nroa ei saada selville.
		 */
		public String hae_rak_nro(Ovi2 ovi, Tietokantaolio lasiaukko, String kaynti_tai_levikeovi){
			String avain = ovi.getFormID() + "|" + lasiaukko.getFormID() + "|" + kaynti_tai_levikeovi;
			if(rak_nro_valimuisti.containsKey(avain)){
				return rak_nro_valimuisti.get(avain);
			}
			String rak_nro = "";
			try{
				String lasivahvuus_koodi = "";
				if(ovi.getDokumentin_kentat().containsKey("lasivahvuus")){
					lasivahvuus_koodi = ovi.getDokumentin_kentat().get("lasivahvuus").getStringValue();
				}
				if(RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())
						&& lasivahvuus_koodi != null
						&& !"".equals(lasivahvuus_koodi.trim())
						&& !"poikkeus".equals(lasivahvuus_koodi)){
					if(lasirakennehaku == null){
						lasirakennehaku = new Liite_lasitilaus_EXCEL.Lasirakennehaku(lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat);
					}
					Tietokantaolio lasirakenne = lasirakennehaku.hae_lasivahvuudella(lasivahvuus_koodi);
					if(lasirakenne != null){
						rak_nro = kentta(lasirakenne, "lasielementin_rak_nro");
					}
				}
				else{
					List<Tietokantaolio> lista = new Vector<Tietokantaolio>();
					lista.add(lasiaukko);
					Liite_lasitilaus_EXCEL.hae_lasirakenteet(lasirakennetiedot_kaikki_uudet, lasirakennetiedot_kaikki_vanhat, kaynti_tai_levikeovi, ovi, lista, lasikoot());
					List<Tietokantaolio> lasirakennetiedot = lasiaukko.getSisalto().get(TIETOKANTALUOKKA.LASIRAKENNETIEDOT);
					if(lasirakennetiedot != null && lasirakennetiedot.size() > 0){
						rak_nro = kentta(lasirakennetiedot.get(0), "lasielementin_rak_nro");
					}
				}
			}
			catch(Exception e){
				e.printStackTrace();
				rak_nro = "";
			}
			rak_nro_valimuisti.put(avain, rak_nro);
			return rak_nro;
		}

		/** Ovikohtainen kehapoikkeus (kasittelysivulta), jos sellainen on. */
		private Tietokantaolio hae_ovikohtainen_poikkeus(Ovi2 ovi, String kaynti_tai_levikeovi){
			String avain = ovi.getFormID() + kaynti_tai_levikeovi;
			if(poikkeus_valimuisti.containsKey(avain)){
				return poikkeus_valimuisti.get(avain);
			}
			Tietokantaolio poikkeus = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(avain, TIETOKANTALUOKKA.OVIKOHTAISET_KEHATIEDOT, TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_KEHATIEDOT, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			poikkeus_valimuisti.put(avain, poikkeus);
			return poikkeus;
		}

		private Tietokantaolio hae_kehavaihtoehto(String kehavaihtoehtoid){
			if(keha_valimuisti.containsKey(kehavaihtoehtoid)){
				return keha_valimuisti.get(kehavaihtoehtoid);
			}
			Tietokantaolio keha = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(kehavaihtoehtoid, TIETOKANTALUOKKA.KEHAVAIHTOEHTO, TietokantaluokatTuotannon_ohjaus.VIEW_KEHAVAIHTOEHDOT, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
			keha_valimuisti.put(kehavaihtoehtoid, keha);
			return keha;
		}

		/**
		 * Oven tiedot vaihtoja varten {ulkovari, sisavari, palotiiviste}. Vari samoin kuin
		 * kehatilauksen rivilla. Jos tietoa ei saada, alkio on null, jolloin sita vaativa vaihto ei osu.
		 */
		public String[] hae_lisatiedot(Ovi2 ovi){
			String avain = ovi.getFormID();
			if(lisatieto_valimuisti.containsKey(avain)){
				return lisatieto_valimuisti.get(avain);
			}
			String[] tiedot = new String[3];
			try{
				HashMap<String, String> varit = Apufunktiot.aseta_pintakasittelyvarit(ovi, true);
				tiedot[0] = varit.get("ulkovari");
				tiedot[1] = varit.get("sisavari");
			}
			catch(Exception e){
				e.printStackTrace();
			}
			try{
				Dokumentin_kentta k = ovi.getDokumenttiin_kuulumattomat_kentat().get("palotiiviste");
				if(k != null){
					tiedot[2] = k.getStringValue() == null ? "" : k.getStringValue().trim();
				}
			}
			catch(Exception e){
				e.printStackTrace();
			}
			lisatieto_valimuisti.put(avain, tiedot);
			return tiedot;
		}

		/**
		 * Vaihtaa jo valitun kehan vaihtosaannon mukaan (esim. muovi -> koivu varin perusteella).
		 * Ovikohtaista kehapoikkeusta ei vaihdeta. Palauttaa alkuperaisen kehan, jos vaihtoa ei ole.
		 *
		 * @param avain "sisa" tai "ulko"
		 */
		public Tietokantaolio vaihda_keha(Ovi2 ovi, Tietokantaolio lasiaukko, Tietokantaolio keha, String avain, String kaynti_tai_levikeovi){
			try{
				if(keha == null || vaihdot.size() == 0){
					return keha;
				}
				Tietokantaolio poikkeus = hae_ovikohtainen_poikkeus(ovi, kaynti_tai_levikeovi);
				if(poikkeus != null && !tyhja(kentta(poikkeus, avain + "keha"))){
					return keha;
				}
				String[] tiedot = hae_lisatiedot(ovi);
				String oven_vari = "sisa".equals(avain) ? tiedot[1] : tiedot[0];
				Vaihto v = Kehasaannot.etsi_vaihto(vaihdot, keha.getFormID(), avain, kentta(ovi, "ovirakenne"), oven_vari, tiedot[2]);
				if(v == null){
					return keha;
				}
				Tietokantaolio uusi = hae_kehavaihtoehto(v.getMihin_keha());
				if(uusi == null){
					return keha;
				}
				tehdyt_vaihdot.put(lasiaukko.getFormID() + "|" + kaynti_tai_levikeovi + "|" + avain, v);
				return uusi;
			}
			catch(Exception e){
				e.printStackTrace();
				return keha;
			}
		}

		public boolean on_vaihdettu(Tietokantaolio lasiaukko, String kaynti_tai_levikeovi){
			String alku = lasiaukko.getFormID() + "|" + kaynti_tai_levikeovi + "|";
			return tehdyt_vaihdot.containsKey(alku + "sisa") || tehdyt_vaihdot.containsKey(alku + "ulko");
		}

		/** Osunut saanto ovelle ja valoaukolle, tai null. */
		public Osuma hae_osuma(Ovi2 ovi, Tietokantaolio lasiaukko, String kaynti_tai_levikeovi, boolean vain_yleinen){
			if(saannot.size() == 0){
				return null;
			}
			String rakenne = kentta(ovi, "ovirakenne");
			if(!rakenteella_on_saantoja(rakenne)){
				return null;
			}
			String rak_nro = hae_rak_nro(ovi, lasiaukko, kaynti_tai_levikeovi);
			if(tyhja(rak_nro)){
				return null;
			}
			String ovimalli = kentta(ovi, "ovimalli");
			String valoaukko = lasiaukko.getFormID();
			return Kehasaannot.etsi(saannot, rakenne, rak_nro, ovimalli, valoaukko, vain_yleinen);
		}

		/**
		 * Palauttaa saannon mukaisen kehavaihtoehdon tai null, jolloin kutsuja jatkaa vanhoilla saannoilla.
		 * Ovikohtainen kehapoikkeus menee aina edelle: jos ovelle on valittu keha kasittelysivulla,
		 * palautetaan null ja vanha logiikka hakee poikkeuksen kuten ennenkin.
		 *
		 * @param avain "sisa" tai "ulko"
		 */
		public Tietokantaolio hae_keha(Ovi2 ovi, Tietokantaolio lasiaukko, String avain, String kaynti_tai_levikeovi, boolean vain_yleinen){
			try{
				if(saannot.size() == 0){
					return null;
				}
				Tietokantaolio poikkeus = hae_ovikohtainen_poikkeus(ovi, kaynti_tai_levikeovi);
				if(poikkeus != null){
					if(!tyhja(kentta(poikkeus, avain + "keha"))){
						return null;
					}
				}
				Osuma osuma = hae_osuma(ovi, lasiaukko, kaynti_tai_levikeovi, vain_yleinen);
				if(osuma == null){
					return null;
				}
				String kehaid = "sisa".equals(avain) ? osuma.getSaanto().getSisakeha() : osuma.getSaanto().getUlkokeha();
				if(tyhja(kehaid)){
					return null;
				}
				return hae_kehavaihtoehto(kehaid);
			}
			catch(Exception e){
				e.printStackTrace();
				return null;
			}
		}
	}

	// =====================================================================================
	// 3) YLLAPITOSIVUN TILA (viewScope)
	// =====================================================================================

	private List<Saanto> saannot = new Vector<Saanto>();
	private Saanto muokattava = new Saanto();
	private List<Vaihto> vaihdot = new Vector<Vaihto>();
	private Vaihto muokattava_vaihto = new Vaihto();
	private String lisattava_ovimalli = "";
	private String suodatus_rakenne = "";
	private String ilmoitus = "";
	private String virhe = "";

	private List<String> ovirakennevalinnat = new Vector<String>();
	private List<String> kehavalinnat = new Vector<String>();
	private HashMap<String, List<String>> ovimallivalinnat_rakenteittain = new HashMap<String, List<String>>();
	private HashMap<String, List<String>> valoaukkovalinnat_ovimalleittain = new HashMap<String, List<String>>();
	private HashMap<String, String> rakenteiden_nimet = new HashMap<String, String>();
	private HashMap<String, String> kehien_nimet = new HashMap<String, String>();
	private HashMap<String, String> ovimallien_nimet = new HashMap<String, String>();
	private HashMap<String, String> valoaukkojen_nimet = new HashMap<String, String>();

	private String testi_rakenne = "";
	private String testi_rak_nro = "";
	private String testi_ovimalli = "";
	private String testi_valoaukko = "";
	private String testi_ulkovari = "";
	private String testi_sisavari = "";
	private String testi_palotiiviste = "";
	private String testitulos = "";
	private String testi_tilausnumero = "";
	private String testiviesti = "";
	private List<Testirivi> testirivit = new Vector<Testirivi>();

	public Kehasaannot(){
		super();
		try{
			alusta_valintalistat();
		}
		catch(Exception e){
			e.printStackTrace();
			virhe = "Valintalistojen lataus ep\u00e4onnistui: " + e;
		}
		saannot = lataa_saannot();
		vaihdot = lataa_vaihdot();
	}

	private static String nimiosa(String valinta){
		int i = valinta.lastIndexOf("|");
		if(i < 0){
			return valinta;
		}
		return valinta.substring(0, i);
	}

	private static String idosa(String valinta){
		int i = valinta.lastIndexOf("|");
		if(i < 0){
			return valinta;
		}
		return valinta.substring(i + 1);
	}

	private void alusta_valintalistat(){
		//ovirakenteet
		List<String> rakenteet = TietokantaKasittelyCustom.hae_kaikki_ovirakenteet_valintalistaan();
		if(rakenteet != null){
			ovirakennevalinnat = new Vector<String>(rakenteet);
			for(String valinta: ovirakennevalinnat){
				rakenteiden_nimet.put(idosa(valinta), nimiosa(valinta));
			}
		}

		//ovimallit rakenteittain
		List<String> kaikki_ovimallit = TietokantaKasittelyCustom.hae_kaikki_ovimallit_valintalistaan();
		HashMap<String, List<String>> ovimallitByOvirakenneId = TietokantaKasittelyCustom.hae_kaikki_ovirakenteiden_ovimallit(kaikki_ovimallit);
		if(ovimallitByOvirakenneId != null){
			for(String ovirakenneid: ovimallitByOvirakenneId.keySet()){
				List<String> mallit = new Vector<String>();
				List<String> rakenteen_mallit = ovimallitByOvirakenneId.get(ovirakenneid);
				if(rakenteen_mallit != null){
					for(String valinta: rakenteen_mallit){
						if(!mallit.contains(valinta)){
							mallit.add(valinta);
						}
						ovimallien_nimet.put(idosa(valinta), nimiosa(valinta));
					}
				}
				Collections.sort(mallit);
				ovimallivalinnat_rakenteittain.put(ovirakenneid, mallit);
			}
		}

		//valoaukot ovimalleittain, nimi samalla tavalla kuin valoaukkokohtaisella sivulla
		List<Tietokantaolio> kaikki_lasikoot = Asetushallinta.hae_kaikki_ovimallikohtaiset_lasikoot();
		if(kaikki_lasikoot != null){
			for(Tietokantaolio lasikoko: kaikki_lasikoot){
				String ovimalliid = lasikoko.getDokumentin_kentat().get("ovimalli").getStringValue();
				String ovimalli = ovimallien_nimet.get(ovimalliid);
				if(ovimalli == null){
					//malli ei kuulu millekaan rakenteelle, ei tarjota valittavaksi
					continue;
				}
				String lisatieto = "";
				double kpl = lasikoko.getDokumentin_kentat().get("kpl").getDoubleValue();
				if(kpl == 1 && ovimalli.toLowerCase().contains("kaarina")){
					lisatieto = " (puolipy\u00f6re\u00e4)";
				}
				int lasileveys = (int) lasikoko.getDokumentin_kentat().get("lasileveys1").getDoubleValue();
				int lasikorkeus = (int) lasikoko.getDokumentin_kentat().get("lasikorkeus1").getDoubleValue();
				if(lasileveys > 0 && lasikorkeus > 0){
					lisatieto = lisatieto + " (" + lasileveys + "x" + lasikorkeus + ")";
				}
				String nimi = ovimalli + lisatieto;
				valoaukkojen_nimet.put(lasikoko.getFormID(), nimi);
				List<String> mallin_valoaukot = valoaukkovalinnat_ovimalleittain.get(ovimalliid);
				if(mallin_valoaukot == null){
					mallin_valoaukot = new Vector<String>();
					valoaukkovalinnat_ovimalleittain.put(ovimalliid, mallin_valoaukot);
				}
				mallin_valoaukot.add(nimi + "|" + lasikoko.getFormID());
			}
		}

		//kehavaihtoehdot
		List<Tietokantaolio> kaikki_kehavaihtoehdot = TietokantaKasittely.hae_kaikki_oliot_nakymasta(TIETOKANTALUOKKA.KEHAVAIHTOEHTO, TietokantaluokatTuotannon_ohjaus.VIEW_KEHAVAIHTOEHDOT, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
		if(kaikki_kehavaihtoehdot != null){
			for(Tietokantaolio keha: kaikki_kehavaihtoehdot){
				String nimi = keha.getDokumentin_kentat().get("nimi").getStringValue();
				kehavalinnat.add(nimi + "|" + keha.getFormID());
				kehien_nimet.put(keha.getFormID(), nimi);
			}
			Collections.sort(kehavalinnat);
		}
	}

	// ----- valintalistat sivulle -----

	public List<String> getOvirakennevalinnat(){
		return ovirakennevalinnat;
	}

	private List<String> lisaa_puuttuva(List<String> valinnat, String id, String nimi){
		if(tyhja(id)){
			return valinnat;
		}
		for(String valinta: valinnat){
			if(id.equals(idosa(valinta))){
				return valinnat;
			}
		}
		List<String> tulos = new Vector<String>(valinnat);
		tulos.add(nimi + "|" + id);
		return tulos;
	}

	/** Kehavaihtoehdot. Jos saannolla on poistettu kehavaihtoehto, se naytetaan listassa merkittyna. */
	public List<String> getKehavalinnat(){
		List<String> tulos = kehavalinnat;
		tulos = lisaa_puuttuva(tulos, muokattava.getSisakeha(), "(poistettu keh\u00e4vaihtoehto)");
		tulos = lisaa_puuttuva(tulos, muokattava.getUlkokeha(), "(poistettu keh\u00e4vaihtoehto)");
		return tulos;
	}

	/** Kehavaihtoehdot vaihtolomakkeelle. */
	public List<String> getVaihto_kehavalinnat(){
		List<String> tulos = kehavalinnat;
		tulos = lisaa_puuttuva(tulos, muokattava_vaihto.getMista_keha(), "(poistettu keh\u00e4vaihtoehto)");
		tulos = lisaa_puuttuva(tulos, muokattava_vaihto.getMihin_keha(), "(poistettu keh\u00e4vaihtoehto)");
		return tulos;
	}

	private List<String> ovimallit_rakenteelle(String ovirakenneid){
		List<String> mallit = ovimallivalinnat_rakenteittain.get(ovirakenneid);
		if(mallit == null){
			return new Vector<String>();
		}
		return mallit;
	}

	/** Muokattavan saannon rakenteen ovimallit. */
	public List<String> getOvimallivalinnat(){
		return ovimallit_rakenteelle(muokattava.getOvirakenne());
	}

	private List<String> valoaukot_malleille(List<String> ovimalliidt){
		List<String> tulos = new Vector<String>();
		for(String ovimalliid: ovimalliidt){
			List<String> mallin_valoaukot = valoaukkovalinnat_ovimalleittain.get(ovimalliid);
			if(mallin_valoaukot != null){
				tulos.addAll(mallin_valoaukot);
			}
		}
		Collections.sort(tulos);
		return tulos;
	}

	/** Muokattavan saannon valittujen ovimallien valoaukot. */
	public List<String> getValoaukkovalinnat(){
		List<String> tulos = valoaukot_malleille(muokattava.getOvimallit());
		return lisaa_puuttuva(tulos, muokattava.getValoaukko(), valoaukon_nimi(muokattava.getValoaukko()));
	}

	public List<String> getTesti_ovimallivalinnat(){
		return ovimallit_rakenteelle(testi_rakenne);
	}

	public List<String> getTesti_valoaukkovalinnat(){
		List<String> mallit = new Vector<String>();
		if(!tyhja(testi_ovimalli)){
			mallit.add(testi_ovimalli);
		}
		return valoaukot_malleille(mallit);
	}

	// ----- nimet taulukkoon -----

	public String rakenteen_nimi(String id){
		String nimi = rakenteiden_nimet.get(id);
		return nimi == null ? "(tuntematon rakenne)" : nimi;
	}

	public String ovimallin_nimi(String id){
		String nimi = ovimallien_nimet.get(id);
		return nimi == null ? "(tuntematon ovimalli)" : nimi;
	}

	public String valoaukon_nimi(String id){
		if(tyhja(id)){
			return "";
		}
		String nimi = valoaukkojen_nimet.get(id);
		return nimi == null ? "(tuntematon valoaukko)" : nimi;
	}

	public String kehan_nimi(String id){
		if(tyhja(id)){
			return "";
		}
		String nimi = kehien_nimet.get(id);
		return nimi == null ? "(poistettu keh\u00e4vaihtoehto)" : nimi;
	}

	public String ovimallit_teksti(Saanto s){
		if(s.getOvimallit().size() == 0){
			return "Kaikki mallit";
		}
		StringBuffer sb = new StringBuffer();
		for(int i = 0; i < s.getOvimallit().size(); ++i){
			if(i > 0){
				sb.append(", ");
			}
			sb.append(ovimallin_nimi(s.getOvimallit().get(i)));
		}
		return sb.toString();
	}

	public String valoaukko_teksti(Saanto s){
		if(tyhja(s.getValoaukko())){
			return "Kaikki valoaukot";
		}
		return valoaukon_nimi(s.getValoaukko());
	}

	/** Vaihdon ehdot taulukkoon, esim. "V\u00e4ri: koivu. Palotiiviste: kyll\u00e4. Vain sis\u00e4keh\u00e4". */
	public String vaihdon_ehdot_teksti(Vaihto v){
		List<String> osat = new Vector<String>();
		if(v.getVarit().size() > 0){
			osat.add("V\u00e4ri sis\u00e4lt\u00e4\u00e4: " + v.getVarit_teksti());
		}
		if("kylla".equals(v.getPalotiiviste())){
			osat.add("Palotiiviste: kyll\u00e4");
		}
		else if("ei".equals(v.getPalotiiviste())){
			osat.add("Palotiiviste: ei");
		}
		if(!tyhja(v.getOvirakenne())){
			osat.add("Rakenne: " + rakenteen_nimi(v.getOvirakenne()));
		}
		if("sisa".equals(v.getPuoli())){
			osat.add("Vain sis\u00e4keh\u00e4");
		}
		else if("ulko".equals(v.getPuoli())){
			osat.add("Vain ulkokeh\u00e4");
		}
		StringBuffer sb = new StringBuffer();
		for(int i = 0; i < osat.size(); ++i){
			if(i > 0){
				sb.append(". ");
			}
			sb.append(osat.get(i));
		}
		return sb.toString();
	}

	private String vaihdon_kuvaus(Vaihto v){
		return kehan_nimi(v.getMista_keha()) + " -> " + kehan_nimi(v.getMihin_keha()) + " (" + vaihdon_ehdot_teksti(v) + ")";
	}

	public List<Vaihto> getNaytettavat_vaihdot(){
		List<Vaihto> tulos = new Vector<Vaihto>(vaihdot);
		final Kehasaannot tama = this;
		Collections.sort(tulos, new Comparator<Vaihto>() {
			public int compare(Vaihto a, Vaihto b) {
				int c = tama.kehan_nimi(a.getMista_keha()).compareToIgnoreCase(tama.kehan_nimi(b.getMista_keha()));
				if(c != 0){
					return c;
				}
				return tama.vaihdon_ehdot_teksti(a).compareToIgnoreCase(tama.vaihdon_ehdot_teksti(b));
			}
		});
		return tulos;
	}

	public int getVaihtojen_lkm(){
		return vaihdot.size();
	}

	public Vaihto getMuokattava_vaihto() { return muokattava_vaihto; }

	public boolean isMuokataan_olemassaolevaa_vaihtoa(){
		return !tyhja(muokattava_vaihto.getUnid());
	}

	public void tyhjenna_vaihto(){
		tyhjenna_viestit();
		muokattava_vaihto = new Vaihto();
	}

	public void muokkaa_vaihto(Vaihto v){
		tyhjenna_viestit();
		muokattava_vaihto = v.kopio();
	}

	public void kopioi_vaihto(Vaihto v){
		tyhjenna_viestit();
		muokattava_vaihto = v.kopio();
		muokattava_vaihto.setUnid("");
		muokattava_vaihto.setId("");
	}

	public void tallenna_vaihto(){
		tyhjenna_viestit();
		Vaihto v = muokattava_vaihto;
		if(tyhja(v.getMista_keha()) || tyhja(v.getMihin_keha())){
			virhe = "Valitse keh\u00e4, joka vaihdetaan, ja keh\u00e4, joksi se vaihdetaan.";
			return;
		}
		if(v.getMista_keha().equals(v.getMihin_keha())){
			virhe = "Keh\u00e4 vaihdettaisiin samaksi keh\u00e4ksi. Valitse eri keh\u00e4.";
			return;
		}
		if(v.getVarit().size() == 0 && tyhja(v.getPalotiiviste())){
			virhe = "Anna v\u00e4ri tai valitse palotiiviste: muuten keh\u00e4 vaihtuisi kaikilla ovilla.";
			return;
		}
		vaihdot = lataa_vaihdot();
		Vaihto paallekkainen = etsi_paallekkainen_vaihto(vaihdot, v);
		if(paallekkainen != null){
			virhe = "Samoilla ehdoilla on jo vaihto: " + vaihdon_kuvaus(paallekkainen) + ". Muokkaa sit\u00e4.";
			return;
		}
		if(!Kehasaannot.tallenna_vaihto(v)){
			virhe = "Tallennus ep\u00e4onnistui. Katso palvelimen loki.";
			return;
		}
		vaihdot = lataa_vaihdot();
		ilmoitus = "Keh\u00e4n vaihto tallennettu: " + vaihdon_kuvaus(v);
		muokattava_vaihto = new Vaihto();
	}

	public void poista_vaihto(Vaihto v){
		tyhjenna_viestit();
		if(!Kehasaannot.poista_vaihto_kannasta(v)){
			virhe = "Poisto ep\u00e4onnistui. Katso palvelimen loki.";
			return;
		}
		if(!tyhja(muokattava_vaihto.getUnid()) && muokattava_vaihto.getUnid().equals(v.getUnid())){
			muokattava_vaihto = new Vaihto();
		}
		vaihdot = lataa_vaihdot();
		ilmoitus = "Keh\u00e4n vaihto poistettu: " + vaihdon_kuvaus(v);
	}

	private String saannon_kuvaus(Saanto s){
		return rakenteen_nimi(s.getOvirakenne()) + ", Rak-nro " + s.getRak_nrot_teksti() + ", " + ovimallit_teksti(s) + ", " + valoaukko_teksti(s);
	}

	// ----- saantolista -----

	private static int ensimmainen_numero(Saanto s){
		if(s.getRak_nrot().size() == 0){
			return Integer.MAX_VALUE;
		}
		try{
			return Integer.parseInt(s.getRak_nrot().get(0));
		}
		catch(Exception e){
			return Integer.MAX_VALUE;
		}
	}

	public List<Saanto> getNaytettavat_saannot(){
		List<Saanto> tulos = new Vector<Saanto>();
		for(Saanto s: saannot){
			if(tyhja(suodatus_rakenne) || suodatus_rakenne.equals(s.getOvirakenne())){
				tulos.add(s);
			}
		}
		final Kehasaannot tama = this;
		Collections.sort(tulos, new Comparator<Saanto>() {
			public int compare(Saanto a, Saanto b) {
				int c = tama.rakenteen_nimi(a.getOvirakenne()).compareToIgnoreCase(tama.rakenteen_nimi(b.getOvirakenne()));
				if(c != 0){
					return c;
				}
				int na = ensimmainen_numero(a);
				int nb = ensimmainen_numero(b);
				if(na != nb){
					return na < nb ? -1 : 1;
				}
				c = a.getRak_nrot_teksti().compareTo(b.getRak_nrot_teksti());
				if(c != 0){
					return c;
				}
				if(a.getTaso() != b.getTaso()){
					return a.getTaso() < b.getTaso() ? -1 : 1;
				}
				return tama.ovimallit_teksti(a).compareToIgnoreCase(tama.ovimallit_teksti(b));
			}
		});
		return tulos;
	}

	public int getSaantojen_lkm(){
		return saannot.size();
	}

	// ----- toiminnot -----

	private void tyhjenna_viestit(){
		ilmoitus = "";
		virhe = "";
	}

	/** Rakenne vaihtui muokkauslomakkeella: mallit ja valoaukko eivat enaa pade. */
	public void rakenne_vaihtui(){
		tyhjenna_viestit();
		muokattava.setOvimallit(new Vector<String>());
		muokattava.setValoaukko("");
		lisattava_ovimalli = "";
	}

	public void lisaa_ovimalli(){
		tyhjenna_viestit();
		if(tyhja(lisattava_ovimalli)){
			virhe = "Valitse ensin lis\u00e4tt\u00e4v\u00e4 ovimalli.";
			return;
		}
		if(!muokattava.getOvimallit().contains(lisattava_ovimalli)){
			muokattava.getOvimallit().add(lisattava_ovimalli);
		}
		lisattava_ovimalli = "";
	}

	public void poista_ovimalli(String ovimalliid){
		tyhjenna_viestit();
		muokattava.getOvimallit().remove(ovimalliid);
		//valoaukko kuuluu jollekin mallille: jos sen malli poistui, valoaukko tyhjennetaan
		if(!tyhja(muokattava.getValoaukko())){
			boolean loytyi = false;
			for(String valinta: valoaukot_malleille(muokattava.getOvimallit())){
				if(muokattava.getValoaukko().equals(idosa(valinta))){
					loytyi = true;
					break;
				}
			}
			if(!loytyi){
				muokattava.setValoaukko("");
			}
		}
	}

	public void tyhjenna(){
		tyhjenna_viestit();
		muokattava = new Saanto();
		lisattava_ovimalli = "";
	}

	public void muokkaa(Saanto s){
		tyhjenna_viestit();
		muokattava = s.kopio();
		lisattava_ovimalli = "";
	}

	/** Kopioi saannon uuden pohjaksi (esim. sama saanto toiselle Rak-nrolle). */
	public void kopioi(Saanto s){
		tyhjenna_viestit();
		muokattava = s.kopio();
		muokattava.setUnid("");
		muokattava.setId("");
		lisattava_ovimalli = "";
	}

	public void tallenna(){
		tyhjenna_viestit();
		Saanto s = muokattava;
		if(tyhja(s.getOvirakenne())){
			virhe = "Valitse ovirakenne.";
			return;
		}
		if(s.getRak_nrot().size() == 0){
			virhe = "Anna v\u00e4hint\u00e4\u00e4n yksi Rak-nro.";
			return;
		}
		if(tyhja(s.getSisakeha()) || tyhja(s.getUlkokeha())){
			virhe = "Valitse sek\u00e4 sis\u00e4keh\u00e4 ett\u00e4 ulkokeh\u00e4.";
			return;
		}
		if(tyhja(s.getValoaukko())){
			s.setValoaukko("");
		}
		//luetaan tuorein tilanne ennen paallekkaisyystarkistusta
		saannot = lataa_saannot();
		Saanto paallekkainen = etsi_paallekkainen(saannot, s);
		if(paallekkainen != null){
			virhe = "Samalle yhdistelm\u00e4lle on jo s\u00e4\u00e4nt\u00f6: " + saannon_kuvaus(paallekkainen) + ". Muokkaa sit\u00e4 tai muuta ehtoja.";
			return;
		}
		if(!tallenna_saanto(s)){
			virhe = "Tallennus ep\u00e4onnistui. Katso palvelimen loki.";
			return;
		}
		saannot = lataa_saannot();
		ilmoitus = "S\u00e4\u00e4nt\u00f6 tallennettu: " + saannon_kuvaus(s);
		if(!tyhja(suodatus_rakenne)){
			suodatus_rakenne = s.getOvirakenne();
		}
		//seuraava uusi saanto samalle rakenteelle
		Saanto uusi = new Saanto();
		uusi.setOvirakenne(s.getOvirakenne());
		muokattava = uusi;
		lisattava_ovimalli = "";
	}

	public void poista(Saanto s){
		tyhjenna_viestit();
		if(!poista_saanto(s)){
			virhe = "Poisto ep\u00e4onnistui. Katso palvelimen loki.";
			return;
		}
		if(!tyhja(muokattava.getUnid()) && muokattava.getUnid().equals(s.getUnid())){
			muokattava = new Saanto();
		}
		saannot = lataa_saannot();
		ilmoitus = "S\u00e4\u00e4nt\u00f6 poistettu: " + saannon_kuvaus(s);
	}

	public void testi_rakenne_vaihtui(){
		testi_ovimalli = "";
		testi_valoaukko = "";
		testitulos = "";
	}

	public void testi_ovimalli_vaihtui(){
		testi_valoaukko = "";
		testitulos = "";
	}

	/** Testihaku: mika saanto osuu annetulla yhdistelmalla. */
	public void testaa(){
		tyhjenna_viestit();
		if(tyhja(testi_rakenne) || tyhja(testi_rak_nro)){
			testitulos = "Anna v\u00e4hint\u00e4\u00e4n ovirakenne ja Rak-nro.";
			return;
		}
		Osuma osuma = etsi(saannot, testi_rakenne, testi_rak_nro, tyhja(testi_ovimalli) ? null : testi_ovimalli, tyhja(testi_valoaukko) ? null : testi_valoaukko, false);
		if(osuma == null){
			testitulos = "Ei osumaa. Ovelle k\u00e4ytet\u00e4\u00e4n vanhoja valoaukkokohtaisia ja yleisi\u00e4 s\u00e4\u00e4nt\u00f6j\u00e4.";
			return;
		}
		String taso = "yleinen (rakenne + Rak-nro)";
		if(osuma.getTaso() == TASO_OVIMALLI){
			taso = "ovimallikohtainen";
		}
		if(osuma.getTaso() == TASO_VALOAUKKO){
			taso = "valoaukkokohtainen";
		}
		Saanto s = osuma.getSaanto();
		String palo = "kylla".equals(testi_palotiiviste) ? "Palotiiviste" : "";
		testitulos = "Osuma, taso: " + taso + ". S\u00e4\u00e4nt\u00f6: " + saannon_kuvaus(s)
			+ ". Sis\u00e4keh\u00e4: " + testin_keha(s.getSisakeha(), "sisa", testi_sisavari, palo)
			+ ". Ulkokeh\u00e4: " + testin_keha(s.getUlkokeha(), "ulko", testi_ulkovari, palo) + ".";
	}

	/** Testihaun keha vaihdon jalkeen, esim. "Lasikeha suora, koivu O13 (vaihdettu: ...muovi O13)". */
	private String testin_keha(String kehaid, String avain, String vari, String palotiiviste){
		Vaihto v = etsi_vaihto(vaihdot, kehaid, avain, testi_rakenne, vari, palotiiviste);
		if(v == null){
			return kehan_nimi(kehaid);
		}
		return kehan_nimi(v.getMihin_keha()) + " (vaihdettu, alkuper\u00e4inen " + kehan_nimi(kehaid) + ")";
	}

	private static String oven_kentta(Tietokantaolio ovi, String nimi){
		Dokumentin_kentta k = ovi.getDokumentin_kentat().get(nimi);
		if(k == null || k.getStringValue() == null){
			return "";
		}
		return k.getStringValue().trim();
	}

	private static String oven_lisakentta(Tietokantaolio ovi, String nimi){
		Dokumentin_kentta k = ovi.getDokumenttiin_kuulumattomat_kentat().get(nimi);
		if(k == null || k.getStringValue() == null){
			return "";
		}
		return k.getStringValue().trim();
	}

	private static String valitun_kehan_nimi(Tietokantaolio lasiaukko, String avain){
		List<Tietokantaolio> valinnat = lasiaukko.getVapaa_tietosisaltomap_oliolista().get(avain + "keha");
		if(valinnat == null || valinnat.size() == 0){
			return "(ei keh\u00e4\u00e4)";
		}
		return valinnat.get(0).getDokumentin_kentat().get("nimi").getStringValue();
	}

	private void lisaa_testirivi(Ovi2 ovi, Tietokantaolio lasiaukko, String kaynti_tai_levikeovi, Haku haku){
		Testirivi r = new Testirivi();
		r.ovi = oven_kentta(ovi, "tilausnumero") + "/" + (int) ovi.getDokumentin_kentat().get("nro").getDoubleValue();
		r.ovimalli = oven_lisakentta(ovi, "ovimalli");
		r.rakenne = oven_lisakentta(ovi, "ovirakenne");
		String nimi = valoaukkojen_nimet.get(lasiaukko.getFormID());
		if(nimi == null){
			nimi = "ovikohtainen valoaukko";
		}
		if("levike".equals(kaynti_tai_levikeovi)){
			nimi = "Levike: " + nimi;
		}
		r.valoaukko = nimi;
		r.rak_nro = haku.hae_rak_nro(ovi, lasiaukko, kaynti_tai_levikeovi);
		if(tyhja(r.rak_nro)){
			r.rak_nro = "(ei saatu)";
		}
		String[] lisatiedot = haku.hae_lisatiedot(ovi);
		r.ulkovari = lisatiedot[0] == null ? "(ei saatu)" : lisatiedot[0];
		r.sisavari = lisatiedot[1] == null ? "(ei saatu)" : lisatiedot[1];
		if(lisatiedot[2] == null){
			r.palotiiviste = "(ei saatu)";
		}
		else{
			r.palotiiviste = on_palotiiviste(lisatiedot[2]) ? lisatiedot[2] : "Ei";
		}
		r.sisakeha = valitun_kehan_nimi(lasiaukko, "sisa");
		r.ulkokeha = valitun_kehan_nimi(lasiaukko, "ulko");
		boolean keha_loytyi = !r.sisakeha.startsWith("(ei") || !r.ulkokeha.startsWith("(ei");
		Osuma osuma = haku.hae_osuma(ovi, lasiaukko, kaynti_tai_levikeovi, false);
		if(haku.on_ovikohtainen_kehapoikkeus(ovi, kaynti_tai_levikeovi)){
			r.lahde = "Ovikohtainen poikkeus";
		}
		else if(osuma != null){
			String taso = "yleinen";
			if(osuma.getTaso() == TASO_OVIMALLI){
				taso = "ovimalli";
			}
			if(osuma.getTaso() == TASO_VALOAUKKO){
				taso = "valoaukko";
			}
			r.lahde = "Uusi s\u00e4\u00e4nt\u00f6 (" + taso + ")";
		}
		else if(keha_loytyi){
			r.lahde = "Vanhat s\u00e4\u00e4nn\u00f6t";
		}
		else{
			r.lahde = "Ei s\u00e4\u00e4nt\u00f6\u00e4";
		}
		if(haku.on_vaihdettu(lasiaukko, kaynti_tai_levikeovi)){
			r.lahde = r.lahde + " + keh\u00e4n vaihto";
		}
		testirivit.add(r);
	}

	/**
	 * Testihaku tilausnumerolla ("39993" tai "39993/2"): ladataan tilauksen sarjoitetut ovet
	 * samalla tavalla kuin Tyolaput-sivulla ja ajetaan niille sama kehahaku kuin kehatilauksessa.
	 * Mitaan ei tallenneta.
	 */
	public void testaa_tilausnumerolla(){
		tyhjenna_viestit();
		testirivit = new Vector<Testirivi>();
		testiviesti = "";
		try{
			String syote = testi_tilausnumero.trim();
			if("".equals(syote)){
				testiviesti = "Anna tilausnumero.";
				return;
			}
			String tilausnumero = syote;
			int rivi = -1;
			int i = syote.indexOf("/");
			if(i > 0){
				tilausnumero = syote.substring(0, i).trim();
				try{
					rivi = Integer.parseInt(syote.substring(i + 1).trim());
				}
				catch(Exception e){
					rivi = -1;
				}
			}
			List<String> loydetyt_sarjat = TietokantaKasittelyCustom.hae_tilaussarjaa_tilausnumerolla(tilausnumero);
			List<String> sarjaidt = new Vector<String>();
			if(loydetyt_sarjat != null){
				for(String sarjaid: loydetyt_sarjat){
					if(!tyhja(sarjaid) && !sarjaidt.contains(sarjaid)){
						sarjaidt.add(sarjaid);
					}
				}
			}
			if(sarjaidt.size() == 0){
				testiviesti = "Tilausnumerolla ei l\u00f6ytynyt sarjoitettuja ovia. Testihaku toimii vain sarjoitetuille oville.";
				return;
			}
			List<Tietokantaolio> ovet = Tyolaput_viikko.tayta_ovet_sarjoille(sarjaidt, new HashMap<String, String>(), null);
			Haku haku = new Haku(lataa_lasirakennetiedot_uudet(), lataa_lasirakennetiedot_vanhat(), null);
			int ovia = 0;
			for(Tietokantaolio oviolio: ovet){
				Ovi2 ovi = (Ovi2) oviolio;
				if(!tilausnumero.equals(oven_kentta(ovi, "tilausnumero"))){
					continue;
				}
				if(rivi >= 0 && rivi != (int) ovi.getDokumentin_kentat().get("nro").getDoubleValue()){
					continue;
				}
				++ovia;
				//kayntioven valoaukot (ovikohtainen poikkeava valoaukko korvaa mallin valoaukot)
				List<Tietokantaolio> lasikoot = Liite_lasitilaus_EXCEL.hae_ovimallikohtaiset_lasikoot(ovi);
				Liite_kehatilaus_EXCEL2.tayta_kehavalinnat(lasikoot, ovi, "", haku);
				for(Tietokantaolio lasiaukko: lasikoot){
					lisaa_testirivi(ovi, lasiaukko, "kayntiovi", haku);
				}
				//levikkeen ovikohtainen valoaukko
				Tietokantaolio levikkeen_lasiaukko = TietokantaKasittely.hae_olio_nakymasta_hakusanalla(ovi.getFormID() + "levike", TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET, TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
				if(levikkeen_lasiaukko != null){
					List<Tietokantaolio> levikelista = new Vector<Tietokantaolio>();
					levikelista.add(levikkeen_lasiaukko);
					Liite_kehatilaus_EXCEL2.tayta_levikkeen_kehavalinnat(levikelista, ovi, haku);
					lisaa_testirivi(ovi, levikkeen_lasiaukko, "levike", haku);
				}
			}
			if(ovia == 0){
				testiviesti = "Tilauksen sarjoista ei l\u00f6ytynyt ovea haulla " + syote + ".";
			}
			else if(testirivit.size() == 0){
				testiviesti = "Ovia l\u00f6ytyi " + ovia + ", mutta niill\u00e4 ei ole valoaukkoja.";
			}
			else{
				testiviesti = "Ovia " + ovia + ", valoaukkoja " + testirivit.size() + ".";
			}
		}
		catch(Exception e){
			e.printStackTrace();
			testiviesti = "Testihaku ep\u00e4onnistui: " + e;
		}
	}

	// ----- getterit ja setterit -----

	public Saanto getMuokattava() { return muokattava; }

	public boolean isMuokataan_olemassaolevaa(){
		return !tyhja(muokattava.getUnid());
	}

	public String getLisattava_ovimalli() { return lisattava_ovimalli; }
	public void setLisattava_ovimalli(String lisattava_ovimalli) { this.lisattava_ovimalli = eityhja(lisattava_ovimalli); }
	public String getSuodatus_rakenne() { return suodatus_rakenne; }
	public void setSuodatus_rakenne(String suodatus_rakenne) { this.suodatus_rakenne = eityhja(suodatus_rakenne); }
	public String getIlmoitus() { return ilmoitus; }
	public String getVirhe() { return virhe; }
	public String getTesti_rakenne() { return testi_rakenne; }
	public void setTesti_rakenne(String testi_rakenne) { this.testi_rakenne = eityhja(testi_rakenne); }
	public String getTesti_rak_nro() { return testi_rak_nro; }
	public void setTesti_rak_nro(String testi_rak_nro) { this.testi_rak_nro = eityhja(testi_rak_nro); }
	public String getTesti_ovimalli() { return testi_ovimalli; }
	public void setTesti_ovimalli(String testi_ovimalli) { this.testi_ovimalli = eityhja(testi_ovimalli); }
	public String getTesti_valoaukko() { return testi_valoaukko; }
	public void setTesti_valoaukko(String testi_valoaukko) { this.testi_valoaukko = eityhja(testi_valoaukko); }
	public String getTesti_ulkovari() { return testi_ulkovari; }
	public void setTesti_ulkovari(String testi_ulkovari) { this.testi_ulkovari = testi_ulkovari == null ? "" : testi_ulkovari.trim(); }
	public String getTesti_sisavari() { return testi_sisavari; }
	public void setTesti_sisavari(String testi_sisavari) { this.testi_sisavari = testi_sisavari == null ? "" : testi_sisavari.trim(); }
	public String getTesti_palotiiviste() { return testi_palotiiviste; }
	public void setTesti_palotiiviste(String testi_palotiiviste) { this.testi_palotiiviste = eityhja(testi_palotiiviste); }
	public String getTestitulos() { return testitulos; }
	public String getTesti_tilausnumero() { return testi_tilausnumero; }
	public void setTesti_tilausnumero(String testi_tilausnumero) { this.testi_tilausnumero = eityhja(testi_tilausnumero); }
	public String getTestiviesti() { return testiviesti; }
	public List<Testirivi> getTestirivit() { return testirivit; }
}