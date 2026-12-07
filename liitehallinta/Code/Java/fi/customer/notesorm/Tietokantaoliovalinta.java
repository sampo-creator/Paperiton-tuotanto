package fi.customer.notesorm;

import testipackage.Ovi2;
import fi.customer.notesorm.TietokantaluokatVarastohallinta.Saldomuutos;
import fi.sentatel.notesorm.Interface_ENUMS;
import fi.sentatel.notesorm.Tietokantaolio;
import fi.sentatel.notesorm.TietokantaKasittely.TIETOKANTALUOKKA_ASETUS;

public class Tietokantaoliovalinta {

	
	public enum TIETOKANTALUOKKA implements Interface_ENUMS{
		MAALIEN_KOODIT("Maalien_koodit"),
		VARASTOARTIKKELI("Varastoartikkeli"),
		SALDOVAHENNYS("Saldovahennys"),
		SALDOMUUTOS("Saldomuutos"),
		TILAUS("Tilaus"),
		TILAUSSARJA("Tilaussarja"),
		FRM_TALOMALLI("frmTalomalli"),
		OVI("Ovi"),
		LISAVARUSTE("Lisavaruste"),
		KARMITILAUS("Karmitilaus"),
		KAPASITEETTIMERKINTA("Kapasiteettimerkintä"),
		LASIRAKENNETIEDOT("Lasirakenetiedot"),
		LASIRAKENNEVALINTA("Lasirakenevalinta"),
		KEHATIEDOT("Kehatiedot"),
		KEHAVAIHTOEHTO("Kehavaihtoehto"),
		OVIMALLIKOHTAISET_ASETUKSET("Ovimallikohtaiset asetukset"),
		OVIMALLIKOHTAISET_PIIRTOASETUKSET("Ovimallikohtaiset piirtoasetukset"),
		OVIKOHTAISET_PIIRTOASETUKSET("Ovikohtaiset piirtoasetukset"),
		OVIKOHTAISET_KEHATIEDOT("Ovikohtaiset kehätiedot"),
		OVIMALLIKOHTAISET_LASIKOOT("Ovimallikohtaiset lasikoot"),
		OVIKOHTAISET_VALOAUKKOASETUKSET("Ovikohtainen_valoaukko"),
		OVIKOHTAISET_LASIRAKENNETIEDOT("Ovikohtainen lasirakenne"),
		OVIMALLIKOHTAISET_KEHATIEDOT("Ovimallikohtaiset kehatiedot"),
		PIIRTO_OHJE("Piirto-ohje"),
		RAKENNEKOHTAINEN_ASETUS("Rakennekohtainen_asetus"),
		UNDEFINED("Undefined"), 
		LASIRAKENNERAJOITUS("lasirakennerajoitus");
		
		private final String text;

	    private TIETOKANTALUOKKA(final String text) {
	        this.text = text;
	    }

	    @Override
	    public String toString() {
	        return text;
	    }
	}

	//funktio, jolla voidaan luoda halutun tyyppinen tietokantaluokan edustaja paikalliseen tietokantaan
	public static Tietokantaolio tietokantaoliovalinta_tuotannon_ohjaus(Interface_ENUMS oliotyyppi){
		TietokantaluokatTuotannon_ohjaus tietokantaluokatTuotannon_ohjaus = new TietokantaluokatTuotannon_ohjaus();
		if(TIETOKANTALUOKKA_ASETUS.ASETUS.equals(oliotyyppi)){
			return tietokantaluokatTuotannon_ohjaus.new DB_Asetus();
		}
		if(TIETOKANTALUOKKA.OVIKOHTAISET_LASIRAKENNETIEDOT.equals(oliotyyppi)){
			return tietokantaluokatTuotannon_ohjaus.new DB_Ovikohtaiset_lasirakennetiedot();
		}
		if(TIETOKANTALUOKKA.OVIKOHTAISET_KEHATIEDOT.equals(oliotyyppi)){
			return tietokantaluokatTuotannon_ohjaus.new DB_Ovikohtaiset_kehatiedot();
		}
		if(TIETOKANTALUOKKA.KEHAVAIHTOEHTO.equals(oliotyyppi)){
			return tietokantaluokatTuotannon_ohjaus.new Kehavaihtoehto();
		}
		if(TIETOKANTALUOKKA.KAPASITEETTIMERKINTA.equals(oliotyyppi)){
			return tietokantaluokatTuotannon_ohjaus.new DB_Kapasiteettimerkinta();
		}
		if(TIETOKANTALUOKKA.LASIRAKENNETIEDOT.equals(oliotyyppi)){
			return tietokantaluokatTuotannon_ohjaus.new DB_Lasirakennetiedot();
		}
		if(TIETOKANTALUOKKA.LASIRAKENNEVALINTA.equals(oliotyyppi)){
			return tietokantaluokatTuotannon_ohjaus.new DB_Lasirakennevalinta();
		}
		if(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_ASETUKSET.equals(oliotyyppi)){
			return tietokantaluokatTuotannon_ohjaus.new DB_Ovimallikohtaiset_asetukset();
		}
		if(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_PIIRTOASETUKSET.equals(oliotyyppi)){
			return tietokantaluokatTuotannon_ohjaus.new DB_Ovimallikohtaiset_piirtoasetukset();
		}
		if(TIETOKANTALUOKKA.OVIKOHTAISET_PIIRTOASETUKSET.equals(oliotyyppi)){
			return tietokantaluokatTuotannon_ohjaus.new DB_Ovikohtaiset_piirtoasetukset();
		}
//		if(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_PIIRTOASETUKSET_PANEELIOVET.equals(oliotyyppi)){
//			return tietokantaluokatTuotannon_ohjaus.new DB_Ovimallikohtaiset_piirtoasetukset_paneeliovet();
//		}
		if(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_LASIKOOT.equals(oliotyyppi)){
			return tietokantaluokatTuotannon_ohjaus.new DB_Ovimallikohtaiset_lasikoot();
		}
		if(TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET.equals(oliotyyppi)){
			return tietokantaluokatTuotannon_ohjaus.new DB_Ovikohtainen_valoaukko();
		}
		if(TIETOKANTALUOKKA.OVIMALLIKOHTAISET_KEHATIEDOT.equals(oliotyyppi)){
			return tietokantaluokatTuotannon_ohjaus.new DB_Ovimallikohtaiset_kehatiedot();
		}
		if(TIETOKANTALUOKKA.KEHATIEDOT.equals(oliotyyppi)){
			return tietokantaluokatTuotannon_ohjaus.new DB_Kehatiedot();
		}
		if(TIETOKANTALUOKKA.TILAUSSARJA.equals(oliotyyppi)){
			return tietokantaluokatTuotannon_ohjaus.new DB_Tilaussarja();
		}
		if(TIETOKANTALUOKKA.PIIRTO_OHJE.equals(oliotyyppi)){
			return tietokantaluokatTuotannon_ohjaus.new DB_Piirto_ohje();
		}
		if(TIETOKANTALUOKKA.KARMITILAUS.equals(oliotyyppi)){
			return tietokantaluokatTuotannon_ohjaus.new DB_Karmitilaus();
		}
		if(TIETOKANTALUOKKA.LASIRAKENNERAJOITUS.equals(oliotyyppi)){
			return tietokantaluokatTuotannon_ohjaus.new DB_Lasirakennerajoitus();
		}
		return null;
	}

	//funktio, jolla voidaan luoda halutun tyyppinen tietokantaluokan edustaja paikalliseen tietokantaan
	public static Tietokantaolio tietokantaoliovalinta(Interface_ENUMS oliotyyppi, String sovellus){
		if(TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS.equals(sovellus)){
			return tietokantaoliovalinta_tuotannon_ohjaus(oliotyyppi);
		}
		if(TietokantaluokatPronet.PRONET.equals(sovellus)){
			return tietokantaoliovalinta_pronet(oliotyyppi);
		}
		if(TietokantaluokatVarastohallinta.VARASTOHALLINTA.equals(sovellus)){
			return tietokantaoliovalinta_varastohallinta(oliotyyppi);
		}
		return null;
	}
	
	public static Tietokantaolio tietokantaoliovalinta_pronet(Interface_ENUMS oliotyyppi){
		TietokantaluokatPronet tietokantaluokatPronet = new TietokantaluokatPronet();
		if(TIETOKANTALUOKKA.TILAUS.equals(oliotyyppi)){
			return tietokantaluokatPronet.new DB_Tilaus();
		}
		if(TIETOKANTALUOKKA.OVI.equals(oliotyyppi)){
			return new Ovi2();
		}
		if(TIETOKANTALUOKKA.FRM_TALOMALLI.equals(oliotyyppi)){
			return tietokantaluokatPronet.new frmTalomalli();
		}
		if(TIETOKANTALUOKKA.LISAVARUSTE.equals(oliotyyppi)){
			return tietokantaluokatPronet.new DB_Lisavaruste();
		}
		return null;
	}
	
	public static Tietokantaolio tietokantaoliovalinta_varastohallinta(Interface_ENUMS oliotyyppi){
		TietokantaluokatVarastohallinta tietokantaluokatVarastohallinta = new TietokantaluokatVarastohallinta();
		if(TIETOKANTALUOKKA.SALDOVAHENNYS.equals(oliotyyppi)){
			return tietokantaluokatVarastohallinta.new Saldovahennys();
		}
		if(TIETOKANTALUOKKA.SALDOMUUTOS.equals(oliotyyppi)){
			return tietokantaluokatVarastohallinta.new Saldomuutos();
		}
		if(TIETOKANTALUOKKA.VARASTOARTIKKELI.equals(oliotyyppi)){
			return tietokantaluokatVarastohallinta.new Varastoartikkeli();
		}
		if(TIETOKANTALUOKKA.MAALIEN_KOODIT.equals(oliotyyppi)){
			return tietokantaluokatVarastohallinta.new Maalien_koodit();
		}
		if(TIETOKANTALUOKKA_ASETUS.ASETUS.equals(oliotyyppi)){
			return tietokantaluokatVarastohallinta.new Asetus();
		}
		return null;
	}
}
