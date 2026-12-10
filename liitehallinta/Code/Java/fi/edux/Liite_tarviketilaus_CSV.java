package fi.edux;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import javax.faces.context.FacesContext;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;

import testipackage.Ovi2;
import testipackage.ENUMS.OVILUOKKA;
import testipackage.ENUMS.PARIOVITIETO;
import testipackage.ENUMS.RAKENNE;

import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus;
import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.TietokantaKasittely;
import fi.sentatel.notesorm.Tietokantaolio;

public class Liite_tarviketilaus_CSV {

    private static final String SEP = ";";
    private static final String[] OTSIKOT = {
        "ID", "Sarja", "Tilaus", "Asiakas", "Kaihdin",
        "Kpl", "Leveys", "Korkeus", "Vari", "Tilausaika", "Rivi", "Tuotekoodi"
    };

    private static double hae_double(Ovi2 ovi, String kentta) {
        if (ovi.getDokumentin_kentat().get(kentta) == null) {
            return 0;
        }
        return ovi.getDokumentin_kentat().get(kentta).getDoubleValue();
    }

    private static String hae_string(Ovi2 ovi, String kentta) {
        if (ovi.getDokumentin_kentat().get(kentta) == null) {
            return "";
        }
        return ovi.getDokumentin_kentat().get(kentta).getStringValue();
    }

    static boolean on_kaihdintuote(String valinta) {	// package-private: myos Tyolaput_viikko (tilausmerkinnat)
        String v = valinta.toLowerCase();
        return v.contains("s\u00e4lekaihdin") || v.contains("solar handy");
    }

    private static String hae_varikoodi(String tuotenimi) {
        String nimi_lcase = tuotenimi.toLowerCase();
        if (nimi_lcase.contains("musta")) {
            return "RAL 9005";
        }
        if (nimi_lcase.contains("valkoinen")) {
            return "RAL 9003";
        }
        return "";
    }

    private static String yhdista(String[] osat) {
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < osat.length; i++) {
            if (i > 0) {
                sb.append(SEP);
            }
            sb.append(osat[i] != null ? osat[i] : "");
        }
        return sb.toString();
    }

    private static void lisaa_rivi(StringBuffer sb, int id, String sarja,
            String tilaus, String merkki, String kaihdinnimi, double kpl,
            double leveys, double korkeus, String varikoodi,
            String tilausaika, int rivi) {

        String[] kentat = {
            String.valueOf(id),
            sarja,
            tilaus,
            merkki,
            kaihdinnimi,
            Formatointi.format4(kpl),
            Formatointi.format4(leveys),
            Formatointi.format4(korkeus),
            varikoodi,
            tilausaika,
            String.valueOf(rivi),
            ""
        };
        sb.append(yhdista(kentat));
        sb.append("\r\n");
    }

    public static boolean tulosta(List ovet) {
        try {
            HashMap kaihdinnimet_by_oviid = new HashMap();

            for (int i = 0; i < ovet.size(); i++) {
                Ovi2 ovi = (Ovi2) ovet.get(i);
                List lisavarusteet = ovi.getSisalto().get(TIETOKANTALUOKKA.LISAVARUSTE);
                for (int j = 0; j < lisavarusteet.size(); j++) {
                    Tietokantaolio lisavaruste = (Tietokantaolio) lisavarusteet.get(j);
                    String valinta = lisavaruste.getDokumenttiin_kuulumattomat_kentat()
                            .get("valinta").getStringValue();
                    if (on_kaihdintuote(valinta)) {
                        if (!RAKENNE.KYTKETTY.equals(ovi.getRakenne())) {
                            List nimet = (List) kaihdinnimet_by_oviid.get(ovi.getFormID());
                            if (nimet == null) {
                                nimet = new Vector();
                                kaihdinnimet_by_oviid.put(ovi.getFormID(), nimet);
                            }
                            nimet.add(valinta);
                        }
                    }
                }
            }

            if (kaihdinnimet_by_oviid.isEmpty()) {
                System.out.println("CSV: ei kaihdintuotteita valituilla ovilla");
                return false;
            }

            String tilausaika = new SimpleDateFormat("dd.MM.yyyy HH:mm").format(new Date());
            String sarjan_nimi = Liite_kokoonpanoluettelo_PDF.hae_tilaussarja_tiivis(ovet);
            String fileName = "Tarviketilaus_" + sarjan_nimi + ".csv";

            StringBuffer sb = new StringBuffer();
            sb.append("\uFEFF");
            sb.append(yhdista(OTSIKOT));
            sb.append("\r\n");

            for (int i = 0; i < ovet.size(); i++) {
                Ovi2 ovi = (Ovi2) ovet.get(i);
                List nimet = (List) kaihdinnimet_by_oviid.get(ovi.getFormID());
                if (nimet == null) continue;

                double pystyrunkopuun_leveys = hae_double(ovi, "runkopuun_leveys_pystypuu");
                double lasiaukkokorkeus      = hae_double(ovi, "lasiaukkokorkeus");
                double ovilehden_leveys      = hae_double(ovi, "ovilehden_leveys");
                double ovilehden_leveys_levike = hae_double(ovi, "ovilehden_leveys_levikeovi")
                        - hae_double(ovi, "lisalimitys");

                if (RAKENNE.POA_SA.equals(ovi.getRakenne()) || RAKENNE.POA_UA.equals(ovi.getRakenne())) {
                    ovilehden_leveys_levike -= 26;
                }

                double lkm        = hae_double(ovi, "kpl");
                String tilausnumero = hae_string(ovi, "tilausnumero");
                String merkki       = hae_string(ovi, "merkki");
                int rivi            = (int) hae_double(ovi, "nro");

                double kaihtimen_leveys = 0;
                double kaihtimen_korkeus = 0;
                if (OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())
                        || OVILUOKKA.PANEELIOVI.equals(ovi.getOviluokka())
                        || OVILUOKKA.ULKO_OVI.equals(ovi.getOviluokka())
                        || RAKENNE.KERROSTASO_OVI.equals(ovi.getRakenne())) {
                    kaihtimen_leveys  = ovilehden_leveys - 2 * pystyrunkopuun_leveys - 34;
                    kaihtimen_korkeus = lasiaukkokorkeus - 32;
                }

                for (int j = 0; j < nimet.size(); j++) {
                    String kaihdinnimi = (String) nimet.get(j);
                    String varikoodi = hae_varikoodi(kaihdinnimi);

                    if (PARIOVITIETO.TASAJAKOINEN_PARIOVI.equals(ovi.getPariovitieto())) {
                        lisaa_rivi(sb, rivi, sarjan_nimi, tilausnumero, merkki,
                                kaihdinnimi, lkm * 2, kaihtimen_leveys, kaihtimen_korkeus,
                                varikoodi, tilausaika, rivi);

                    } else if (PARIOVITIETO.LEVIKE.equals(ovi.getPariovitieto())) {
                        lisaa_rivi(sb, rivi, sarjan_nimi, tilausnumero, merkki,
                                kaihdinnimi, lkm, kaihtimen_leveys, kaihtimen_korkeus,
                                varikoodi, tilausaika, rivi);

                        Tietokantaolio levikkeen_lasiaukko = TietokantaKasittely
                                .hae_olio_nakymasta_hakusanalla(
                                    ovi.getFormID() + "levike",
                                    TIETOKANTALUOKKA.OVIKOHTAISET_VALOAUKKOASETUKSET,
                                    TietokantaluokatTuotannon_ohjaus.VIEW_POIKKEAVAT_VALOAUKKOASETUKSET,
                                    TietokantaluokatTuotannon_ohjaus.TUOTANNON_OHJAUS);
                        if (levikkeen_lasiaukko != null || OVILUOKKA.PARVEKEOVI.equals(ovi.getOviluokka())) {
                            double levike_leveys = ovilehden_leveys_levike - 2 * pystyrunkopuun_leveys - 34;
                            lisaa_rivi(sb, rivi, sarjan_nimi, tilausnumero, merkki,
                                    kaihdinnimi, lkm, levike_leveys, kaihtimen_korkeus,
                                    varikoodi, tilausaika, rivi);
                        }

                    } else {
                        lisaa_rivi(sb, rivi, sarjan_nimi, tilausnumero, merkki,
                                kaihdinnimi, lkm, kaihtimen_leveys, kaihtimen_korkeus,
                                varikoodi, tilausaika, rivi);
                    }
                }
            }

            FacesContext fc = FacesContext.getCurrentInstance();
            HttpServletResponse pageResponse = (HttpServletResponse) fc.getExternalContext().getResponse();
            ServletOutputStream pageOutput = pageResponse.getOutputStream();

            pageResponse.setContentType("text/csv; charset=UTF-8");
            pageResponse.setHeader("Cache-Control", "no-cache");
            pageResponse.setHeader("Content-Disposition", "attachment; filename=" + fileName);

            pageOutput.write(sb.toString().getBytes("UTF-8"));
            pageOutput.flush();
            pageOutput.close();
            fc.responseComplete();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("CSV-virhe: " + e.getClass().getName() + " - " + e.getMessage());
            return false;
        }
    }
}