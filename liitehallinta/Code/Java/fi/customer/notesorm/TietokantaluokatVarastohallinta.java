package fi.customer.notesorm;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Vector;

import fi.customer.notesorm.TietokantaluokatPronet.DB_Tilaus;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Interface_ENUMS;
import fi.sentatel.notesorm.TietokantaKasittelyHelper;
import fi.sentatel.notesorm.Tietokantaolio;
import fi.sentatel.notesorm.TietokantaKasittely.TIETOKANTALUOKKA_ASETUS;

public class TietokantaluokatVarastohallinta implements Serializable {
	private static final long serialVersionUID = 1L;
	public static final String VARASTOHALLINTA = "varastohallinta";
	public static final String VIEW_VARASTOARTIKKELIT_BY_TUOTERYHMA = "VarastoartikkelitByTuoteryhma";
	public static final String VIEW_MAALIEN_KOODIT = "Maalien_koodit";
	public static final String VIEW_ASETUKSET_BY_AVAIN = "AsetuksetByAvain";
	public static final String TAGIT_AVAIN = "74C0C4FF68F307AAC22589810024E35D";

	public static final String VIEW_SALDOVAHENNYKSET= "saldovahennykset";
	public static final String VIEW_SALDOVAHENNYKSET2= "saldovahennykset3";

	public class Saldomuutos extends Tietokantaolio implements Serializable {
		private static final long serialVersionUID = 1L;
		
		public static final String FORM_ID_KENTTA = "saldomuutosid";
		
		@Override
		public List<String> getFormin_kentat_DATE() {
			return Arrays.asList(
				"aika"
			);
		}
		@Override
		public List<String> getFormin_kentat_DOUBLE() {
			return Arrays.asList(
				"vanha_saldo",
				"uusi_saldo",
				"muutos"
			);
		}
		@Override
		public List<String> getFormin_kentat_LIST() {
			return Arrays.asList(
				"multivaluefield",
				"tagit",
				"loki"
			);
		}
		
		@Override
		public List<String> getFormin_kentat_STRING() {
			return Arrays.asList(
				Varastoartikkeli.FORM_ID_KENTTA,
				"kirjaaja"
			//	"metsakatokoodi"
			);
		}
		public Saldomuutos() {
			super();
			this.setForm("Saldomuutos");
			this.setFormID_kentta(Saldomuutos.FORM_ID_KENTTA);
			this.setOliotyyppi(TIETOKANTALUOKKA.SALDOMUUTOS);
			this.setSovellus(VARASTOHALLINTA);
			this.setRyhmat_joilla_poisto_oikeus(Arrays.asList("[JOHTO]"));
		}


		@Override
		public List<Interface_ENUMS> getSisaltotyypit() {
			return Arrays.asList(
			);
		}
		@Override
		public void tayta_kaikki_tiedot(){
		}
	}
	 
	public class Saldovahennys extends Tietokantaolio implements Serializable {
		private static final long serialVersionUID = 1L;
		
		public static final String FORM_ID_KENTTA = "id";
		
		@Override
		public List<String> getFormin_kentat_DATE() {
			return Arrays.asList(
				"vahennetty"
			);
		}
		@Override
		public List<String> getFormin_kentat_DOUBLE() {
			return Arrays.asList(
				"maara"
			);
		}
		@Override
		public List<String> getFormin_kentat_LIST() {
			return Arrays.asList(
			);
		}
		
		@Override
		public List<String> getFormin_kentat_STRING() {
			return Arrays.asList(
				Maalien_koodit.FORM_ID_KENTTA,
				"vaihe",
				"oviid",
				"tyopisteid"
			);
		}
		public Saldovahennys() {
			super();
			this.setForm("saldovahennykset");
			this.setFormID_kentta(Saldovahennys.FORM_ID_KENTTA);
			this.setOliotyyppi(TIETOKANTALUOKKA.SALDOVAHENNYS);
			this.setSovellus(VARASTOHALLINTA);
//			this.setRyhmat_joilla_poisto_oikeus(Arrays.asList("[JOHTO]"));
		}


		@Override
		public List<Interface_ENUMS> getSisaltotyypit() {
			return Arrays.asList(
			);
		}
		@Override
		public void tayta_kaikki_tiedot(){
		}
		
		public String vahennystieto(){
			SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm");
			Date vahennetty = this.getDokumentin_kentat().get("vahennetty").getDateValue();
			if(vahennetty != null && this.getDokumenttiin_kuulumattomat_kentat().get("maara") != null){
				String yksikko = this.getDokumenttiin_kuulumattomat_kentat().get("yksikko").getStringValue();
				int kpl = (int) this.getDokumenttiin_kuulumattomat_kentat().get("maara").getDoubleValue();
				return kpl + " " + yksikko + " vähennetty " + sdf.format(vahennetty);
			}
			return "";
		}
	}
	
	public class Maalien_koodit extends Tietokantaolio implements Serializable {
		private static final long serialVersionUID = 1L;
		
		public static final String FORM_ID_KENTTA = "id";
		
		@Override
		public List<String> getFormin_kentat_DATE() {
			return Arrays.asList(
			);
		}
		@Override
		public List<String> getFormin_kentat_DOUBLE() {
			return Arrays.asList(
			);
		}
		@Override
		public List<String> getFormin_kentat_LIST() {
			return Arrays.asList(
			);
		}
		
		@Override
		public List<String> getFormin_kentat_STRING() {
			return Arrays.asList(
				Maalien_koodit.FORM_ID_KENTTA,
				"varikoodi",
				"varastokoodi"
			);
		}
		public Maalien_koodit() {
			super();
			this.setForm("Maalien_koodit");
			this.setFormID_kentta(Maalien_koodit.FORM_ID_KENTTA);
			this.setOliotyyppi(TIETOKANTALUOKKA.MAALIEN_KOODIT);
			this.setSovellus(VARASTOHALLINTA);
			this.setRyhmat_joilla_poisto_oikeus(Arrays.asList("[JOHTO]"));
		}


		@Override
		public List<Interface_ENUMS> getSisaltotyypit() {
			return Arrays.asList(
			);
		}
		@Override
		public void tayta_kaikki_tiedot(){
		}
	}
	
	public class Varastoartikkeli extends Tietokantaolio implements Serializable {
		private static final long serialVersionUID = 1L;
		public static final String FORM_ID_KENTTA = "varastoartikkeliid";
		
		@Override
		public List<String> getFormin_kentat_DATE() {
			return Arrays.asList(
				"inventoitu_viimeksi"
			);
		}
		@Override
		public List<String> getFormin_kentat_DOUBLE() {
			return Arrays.asList(
				"toimitusaika_pv",
				"tilauskoko",
				"ostohinta",
				"halytysraja",
				"saldo",
				"korjattu_saldo",
				"saldovaraus"
			);
		}
		@Override
		public List<String> getFormin_kentat_LIST() {
			return Arrays.asList(
					"tyopisteid",
				"tagit"
			);
		}
		
		@Override  
		public List<String> getFormin_kentat_STRING() {
			return Arrays.asList(
					"kehakoodi",
					"muu_ehto",
					"katisyysehto",
					"levyvahvuusehto",
					"lc_tieto",
					"mitoita_levikeovelle_erikseen",
					"levikeovikerroin",
					"lisatietoja",
					"pariovikerroin",
					"kappaletta_per_ovi",
					"ovikorkeus_alaraja",
					"ovikorkeus_ylaraja",
					"ovileveys_alaraja",
					"ovileveys_ylaraja",
					"ovilehden_korkeus_alaraja",
					"ovilehden_korkeus_ylaraja",
					"ovilehden_leveys_alaraja",
					"ovilehden_leveys_ylaraja",
					"runkopuun_vahvuus",
					"karmisyvyys_alaraja",
					"karmisyvyys_ylaraja",
//					"karmisyvyys",
//					"karmisyvyys2",
					"ei_tayslasisia",
					//vetovalikosta
					"toimittaja",
					"tuoteryhma",
					"tuoteryhma_taso2",
					"tuoteryhma_taso3",
					"yksikko",
					"varasto",
					"metsakatokoodi",
					//"metsakatokoodi2",
					"tilauskoodi",
					"tuotenimi",
					"tuotekoodi",
					"saldon_tila",
					"lisatiedot"
			);
		}
		public Varastoartikkeli() {
			super();
			this.setForm("Varastoartikkeli");
			this.setFormID_kentta(Varastoartikkeli.FORM_ID_KENTTA);
			this.setOliotyyppi(TIETOKANTALUOKKA.VARASTOARTIKKELI);
			this.setSovellus(VARASTOHALLINTA);
			this.setRyhmat_joilla_poisto_oikeus(Arrays.asList("[JOHTO]"));
		}



		@Override
		public List<Interface_ENUMS> getSisaltotyypit() {
			List<Interface_ENUMS> tietokantaluokat = new Vector<Interface_ENUMS>();
//			tietokantaluokat.add(TIETOKANTALUOKKA.TAYDENNYSPYYNTO);
//			tietokantaluokat.add(TIETOKANTALUOKKA.SALDOMUUTOS);
			return tietokantaluokat;
		}
		@Override
		public void tayta_kaikki_tiedot(){
//			TietokantaKasittelyHelper.tayta_sisalto(this, TIETOKANTALUOKKA.TAYDENNYSPYYNTO, "TaydennyspyynnotByVarastoartikkeliID", TietokantaluokatVarastohallinta.SOVELLUS);
//			TietokantaKasittelyHelper.tayta_sisalto(this, TIETOKANTALUOKKA.SALDOMUUTOS, "SaldomuutoksetByVarastoartikkeliID", TietokantaluokatVarastohallinta.SOVELLUS);
		}
	}

	public class Asetus extends Tietokantaolio implements Serializable{
		private static final long serialVersionUID = 1L;
		
		public static final String FORM_ID_KENTTA = "asetusid";
		
		@Override
		public List<String> getFormin_kentat_DATE() {
			return Arrays.asList(
			);
		}
		@Override
		public List<String> getFormin_kentat_DOUBLE() {
			return Arrays.asList(
					"jarjestysnumero"
			);
		}
		@Override
		public List<String> getFormin_kentat_LIST() {
			return Arrays.asList(
					"multivaluefield",
					"tagit"
			);
		}
		
		@Override
		public List<String> getFormin_kentat_STRING() {
			return Arrays.asList( 
					"avain",
					"arvo"
			);
		}
		public Asetus() {
			super();
			this.setOliotyyppi(TIETOKANTALUOKKA_ASETUS.ASETUS);
			this.setForm("Asetus");
			this.setFormID_kentta(Asetus.FORM_ID_KENTTA);
			this.setSovellus(VARASTOHALLINTA);
			this.setRyhmat_joilla_poisto_oikeus(Arrays.asList("[JOHTO]"));
		}



		@Override
		public List<Interface_ENUMS> getSisaltotyypit() {
			return Arrays.asList(
			);
		}
		@Override
		public void tayta_kaikki_tiedot(){
		}
	}
}
