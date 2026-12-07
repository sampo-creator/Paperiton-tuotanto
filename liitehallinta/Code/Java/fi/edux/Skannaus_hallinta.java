package fi.edux;

import fi.edux.Maalauskoodi;

import java.util.HashMap;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.View;

import testipackage.Ovi2;

import fi.customer.notesorm.TietokantaluokatPronet;
import fi.customer.notesorm.TietokantaKasittelyCustom;
import fi.sentatel.notesorm.Basics;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.Tietokantaolio;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;

public class Skannaus_hallinta {

    private static final String VIIVAKOODI_NAKYMA = "(ovetbyViivakoodi)";
    private static final String SOVELLUS = TietokantaluokatPronet.PRONET;

    public static SkannattuOvi hae_ovi_viivakoodilla(String viivakoodi) {
        if (viivakoodi == null || "".equals(viivakoodi.trim())) {
            return null;
        }
        Database db = null;
        View view = null;
        Document doc = null;
        try {
            // Haetaan suoraan samalla tavalla kuin hae_oven_tilaussarja-metodi
            db = TietokantaKasittelyCustom.hae_db();
            System.out.println("Skannaus_hallinta: db polku = " + db.getFilePath());
            
            view = db.getView(VIIVAKOODI_NAKYMA);
            System.out.println("Skannaus_hallinta: view = " + view);
            
            if (view == null) {
                System.out.println("Skannaus_hallinta: näkymää ei löydy: " + VIIVAKOODI_NAKYMA);
                return null;
            }
            
            System.out.println("Skannaus_hallinta: haetaan viivakoodilla: '" + viivakoodi.trim() + "'");
            doc = view.getDocumentByKey(viivakoodi.trim(), true);
            System.out.println("Skannaus_hallinta: doc = " + doc);

            if (doc == null) {
                System.out.println("Skannaus_hallinta: dokumenttia ei löydy");
                return null;
            }

            // Rakennetaan Ovi2 suoraan dokumentista
            Ovi2 ovi = new Ovi2();
            TietokantaKasittely.tayta_dokumentin_tiedot(doc, ovi);
            // Täytetään getDokumenttiin_kuulumattomat_kentat() selkokielisiksi
            // jotta Apufunktiot.aseta_pintakasittelyvarit toimii oikein
            java.util.HashMap<String, fi.edux.Valinta> valinnat =
                fi.customer.notesorm.TietokantaKasittelyCustom.hae_otsikot_laaja();
            fi.customer.notesorm.Apufunktiot.oven_kentat_selkokielisiksi(ovi, valinnat, null);
            // Haetaan ovimallin nimi
            String ovimalliId = ovi.getDokumentin_kentat().get("ovimalli").getStringValue();
            String ovimalliNimiHaettu = ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli") != null
                ? ovi.getDokumenttiin_kuulumattomat_kentat().get("ovimalli").getStringValue()
                : hae_ovimalli_nimi(ovimalliId);

            SkannattuOvi tulos = new SkannattuOvi();
            tulos.setOvi(ovi);
            System.out.println("DEBUG1: rakenna_maalauskoodi");
            tulos.setMaalauskoodi(Maalauskoodi.rakenna_maalauskoodi(ovi));
            // TODO: OPC UA -kutsu lisätään takaisin kun JAR-tiedostot on asennettu palvelimelle
            System.out.println("DEBUG2: ovimalliNimi=" + ovimalliNimiHaettu);
            tulos.setOvimalli(ovimalliNimiHaettu);
            System.out.println("DEBUG3: setKoko");
            String ovileveys = ovi.getDokumentin_kentat().get("ovileveys").getStringValue();
            String ovikorkeus = ovi.getDokumentin_kentat().get("ovikorkeus").getStringValue();
            tulos.setKoko(ovileveys + " x " + ovikorkeus);
            System.out.println("DEBUG4: setTilausnumero");
            String tilausid = ovi.getDokumentin_kentat().get("tilausid") != null
                ? ovi.getDokumentin_kentat().get("tilausid").getStringValue() : "";
            String nro = ovi.getDokumentin_kentat().get("nro") != null
                ? String.valueOf((int)ovi.getDokumentin_kentat().get("nro").getDoubleValue()) : "";
            // Haetaan tilausnumero Tilaus-dokumentista
            String tilausnumero = hae_tilausnumero(tilausid);
            tulos.setTilausnumero(tilausnumero + "/" + nro);
            // Haetaan väri samalla logiikalla kuin vanhassa maalauskoneessa
            java.util.HashMap<String, String> varit =
                fi.customer.notesorm.Apufunktiot.aseta_pintakasittelyvarit(ovi);
            String ulkovari = varit.get("ulkovari");
            String sisavari = varit.get("sisavari");
            // Valkoinen muunnetaan NCS-koodiksi kuten vanhassa
            if (ulkovari != null && ulkovari.toLowerCase().contains("valkoinen")
                    && !ulkovari.toLowerCase().contains("peittomaali")) {
                ulkovari = "NCS S 0502 Y";
            }
            if (sisavari != null && sisavari.toLowerCase().contains("valkoinen")
                    && !sisavari.toLowerCase().contains("peittomaali")) {
                sisavari = "NCS S 0502 Y";
            }
            String vari2Id = ovi.getDokumentin_kentat().get("vari2").getStringValue();
            String kaksivariId = ovi.getDokumentin_kentat().get("kaksivari").getStringValue();
            boolean kaksivari = !"".equals(kaksivariId.trim()) || !"".equals(vari2Id.trim());
            if (kaksivari && sisavari != null && !sisavari.equals(ulkovari)) {
                tulos.setVari("UP: " + ulkovari + " / SP: " + sisavari);
                tulos.setKaksivari(true);
            } else {
                tulos.setVari(ulkovari != null ? ulkovari : "");
                tulos.setKaksivari(false);
            }
            System.out.println("DEBUG7: valmis, vari=" + ulkovari);

            return tulos;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            Basics.incinerate(doc, view, db);
        }
    }

    private static String hae_valinta_nimi(String valintaId) {
        if (valintaId == null || "".equals(valintaId.trim())) return "";
        lotus.domino.Database db = null;
        lotus.domino.View view = null;
        lotus.domino.Document doc = null;
        try {
            db = fi.customer.notesorm.TietokantaKasittelyCustom.hae_db();
            view = db.getView("(kaikkivalinnat)");
            if (view == null) return valintaId;
            doc = view.getDocumentByKey(valintaId, true);
            if (doc == null) return valintaId;
            String nimi = doc.getItemValueString("nimi");
            return "".equals(nimi) ? valintaId : nimi;
        } catch (Exception e) {
            return valintaId;
        } finally {
            fi.sentatel.notesorm.Basics.incinerate(doc, view, db);
        }
    }

    private static String hae_ovimalli_nimi(String ovimalliId) {
        if (ovimalliId == null || "".equals(ovimalliId.trim())) return ovimalliId;
        lotus.domino.Database db = null;
        lotus.domino.View view = null;
        lotus.domino.Document doc = null;
        try {
            db = fi.customer.notesorm.TietokantaKasittelyCustom.hae_db();
            view = db.getView(fi.customer.notesorm.TietokantaluokatPronet.VIEW_KAIKKI_OVIMALLIT);
            if (view == null) return ovimalliId;
            doc = view.getDocumentByKey(ovimalliId, true);
            if (doc == null) return ovimalliId;
            // Haetaan ovimallin nimi — kenttä voi olla talomalli tai nimi
            String nimi = doc.getItemValueString("talomalli");
            if ("".equals(nimi)) nimi = doc.getItemValueString("nimi");
            if ("".equals(nimi)) return ovimalliId;
            return nimi;
        } catch (Exception e) {
            e.printStackTrace();
            return ovimalliId;
        } finally {
            fi.sentatel.notesorm.Basics.incinerate(doc, view, db);
        }
    }

    private static String hae_tilausnumero(String tilausid) {
        if (tilausid == null || "".equals(tilausid.trim())) {
            return "";
        }
        lotus.domino.Database db = null;
        lotus.domino.View view = null;
        lotus.domino.Document doc = null;
        try {
            db = fi.customer.notesorm.TietokantaKasittelyCustom.hae_db();
            view = db.getView(fi.customer.notesorm.TietokantaluokatPronet.VIEW_TILAUKSET_BY_TILAUSID);
            if (view == null) return tilausid;
            doc = view.getDocumentByKey(tilausid, true);
            if (doc == null) return tilausid;
            return doc.getItemValueString("tilausnumero");
        } catch (Exception e) {
            e.printStackTrace();
            return tilausid;
        } finally {
            fi.sentatel.notesorm.Basics.incinerate(doc, view, db);
        }
    }

    public static class SkannattuOvi implements java.io.Serializable {
        private static final long serialVersionUID = 1L;
        private Ovi2 ovi;
        private String maalauskoodi;
        private String ovimalli;
        private String koko;
        private String vari;
        private String tilausnumero;
        private boolean kaksivari;

        public Ovi2 getOvi()                  { return ovi; }
        public void setOvi(Ovi2 ovi)          { this.ovi = ovi; }
        public String getMaalauskoodi()        { return maalauskoodi; }
        public void setMaalauskoodi(String s)  { this.maalauskoodi = s; }
        public String getOvimalli()            { return ovimalli; }
        public void setOvimalli(String s)      { this.ovimalli = s; }
        public String getKoko()                { return koko; }
        public void setKoko(String s)          { this.koko = s; }
        public String getVari()                { return vari; }
        public void setVari(String s)          { this.vari = s; }
        public String getTilausnumero()        { return tilausnumero; }
        public void setTilausnumero(String s)  { this.tilausnumero = s; }
        public boolean isKaksivari()           { return kaksivari; }
        public void setKaksivari(boolean b)    { this.kaksivari = b; }
    }
}
