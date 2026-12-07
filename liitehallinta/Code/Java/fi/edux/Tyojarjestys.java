package fi.edux;

import java.io.Serializable;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Dokumentin_kentta;
import fi.sentatel.notesorm.Kayttoliittymamalli;
import fi.sentatel.notesorm.Tietokantaolio;

public class Tyojarjestys extends Kayttoliittymamalli implements Serializable{
	private static final long serialVersionUID = 1L;
	
	public List<Tietokantaolio> hae_tilaukset(){
		List<Tietokantaolio> tilaukset = this.getSisalto().get(TIETOKANTALUOKKA.TILAUS);
		Collections.sort(tilaukset, PRIORITETTI_TUOTANNOSSA);
		return tilaukset;
	}

	public void aseta_prioriteetti(Tietokantaolio tilaus){
		double jarjestysnumero_uusi = tilaus.getDokumentin_kentat().get("prioriteetti_tuotannossa").getDoubleValue();
		double vanha_jarjestysnumero = tilaus.getDokumenttiin_kuulumattomat_kentat().get("vanha_jarjestysnumero").getDoubleValue();
		double suurin = 0;
		double pienin = 0;
		int samalla_paikalla_lkm = -1;
		for(int i = 0; i < this.getSisalto().get(TIETOKANTALUOKKA.TILAUS).size(); ++i){
			Tietokantaolio muu_tilaus = this.getSisalto().get(TIETOKANTALUOKKA.TILAUS).get(i);
			double jarjestysnumero_muu_tilaus = muu_tilaus.getDokumentin_kentat().get("prioriteetti_tuotannossa").getDoubleValue();
			if(jarjestysnumero_muu_tilaus > suurin){
				suurin = jarjestysnumero_muu_tilaus;
			}
			if(jarjestysnumero_muu_tilaus < pienin){
				pienin = jarjestysnumero_muu_tilaus;
			}
			if(Math.abs(jarjestysnumero_muu_tilaus - jarjestysnumero_uusi) < 0.1){
				++samalla_paikalla_lkm;
			}
		}
		if(jarjestysnumero_uusi < suurin && jarjestysnumero_uusi > pienin && samalla_paikalla_lkm > 0){
			for(int i = 0; i < this.getSisalto().get(TIETOKANTALUOKKA.TILAUS).size(); ++i){
				Tietokantaolio muu_tilaus = this.getSisalto().get(TIETOKANTALUOKKA.TILAUS).get(i);
				double jarjestysnumero_muu_tilaus = muu_tilaus.getDokumentin_kentat().get("prioriteetti_tuotannossa").getDoubleValue();
				String tilausnumero = muu_tilaus.getDokumentin_kentat().get("tilausnumero").getStringValue();
				//jätetään huomiotta tilaukset, joiden järjestysnumero ei osu muutosvälille
				if(jarjestysnumero_muu_tilaus < vanha_jarjestysnumero && jarjestysnumero_muu_tilaus < jarjestysnumero_uusi){
					continue;
				}
				if(jarjestysnumero_muu_tilaus > vanha_jarjestysnumero && jarjestysnumero_muu_tilaus > jarjestysnumero_uusi){
					continue;
				}
				//kasvatetaan järjestysnumeroa väliinjäävälle tilaukselle yhdellä, mikäli siirto taaksepäin
				if(jarjestysnumero_muu_tilaus > vanha_jarjestysnumero && jarjestysnumero_muu_tilaus <= jarjestysnumero_uusi){
					muu_tilaus.getDokumentin_kentat().get("prioriteetti_tuotannossa").setDoubleValue(jarjestysnumero_muu_tilaus - 1);
					muu_tilaus.getDokumenttiin_kuulumattomat_kentat().get("vanha_jarjestysnumero").setDoubleValue(jarjestysnumero_muu_tilaus - 1);
					muu_tilaus.tallenna_kaikki_tiedot();
				}
				//pienennetään järjestysnumeroa väliinjäävälle tilaukselle yhdellä, mikäli siirto eteenpäin
				if(jarjestysnumero_muu_tilaus < vanha_jarjestysnumero && jarjestysnumero_muu_tilaus >= jarjestysnumero_uusi){
					muu_tilaus.getDokumentin_kentat().get("prioriteetti_tuotannossa").setDoubleValue(jarjestysnumero_muu_tilaus + 1);
					muu_tilaus.getDokumenttiin_kuulumattomat_kentat().get("vanha_jarjestysnumero").setDoubleValue(jarjestysnumero_muu_tilaus + 1);
					muu_tilaus.tallenna_kaikki_tiedot();
				}
			}
		}
		tilaus.getDokumentin_kentat().get("prioriteetti_tuotannossa").setDoubleValue(jarjestysnumero_uusi);
		tilaus.getDokumenttiin_kuulumattomat_kentat().get("vanha_jarjestysnumero").setDoubleValue(vanha_jarjestysnumero);
		tilaus.tallenna_kaikki_tiedot();
	}

	public Tyojarjestys() {
		super();
		List<Tietokantaolio> tilaukset = TietokantaKasittelyCustom.hae_kaikki_tilaukset();
		for(Tietokantaolio tilaus: tilaukset){
			Dokumentin_kentta kentta = new Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI.DOUBLE);
			double jarjestysnumero = tilaus.getDokumentin_kentat().get("prioriteetti_tuotannossa").getDoubleValue();
			kentta.setDoubleValue(jarjestysnumero);
			tilaus.getDokumenttiin_kuulumattomat_kentat().put("vanha_jarjestysnumero", kentta);
		}
		this.getSisalto().put(TIETOKANTALUOKKA.TILAUS, tilaukset);
		
	}

    public static Comparator<Tietokantaolio>PRIORITETTI_TUOTANNOSSA= new Comparator<Tietokantaolio>() {
        public int compare(Tietokantaolio o1, Tietokantaolio o2) {
        	int tulos = 0;
        	Double t1 = o1.getDokumentin_kentat().get("prioriteetti_tuotannossa").getDoubleValue();
        	Double t2 = o2.getDokumentin_kentat().get("prioriteetti_tuotannossa").getDoubleValue();
        	tulos = t1.compareTo(t2);
            return tulos;
        }
    };
}
