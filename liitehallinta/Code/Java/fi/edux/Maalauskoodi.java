package fi.edux;

import testipackage.Ovi2;

public class Maalauskoodi {

    // =====================================================================
    // OHJELMANUMEROT PER OVIRAKENNE
    // Rakenne: M + PRIMER(2) + TOPCOAT1(2) + TOPCOAT2(2) + FLADDER(2)
    // "00" = ei kaytossa (vaihetta ei tehda)
    //
    // NYKYINEN SAANTO (sama jokaiselle ovelle, kunnes STL antaa
    // ovikohtaiset ohjelmanumerot):
    //   - pohjamaali (primer) tehdaan      -> "02" (placeholder)
    //   - yksi pintamaali (topcoat1)       -> "01" (placeholder)
    //   - toista pintamaalia EI            -> "00"
    //   - hionta (fladder) tehdaan         -> "01" (placeholder)
    // Numerot ovat placeholdereita; oikeat tulevat STL:lta/Lennartilta.
    // Vari (valkoinen=1) maaritetaan kirjoita_plc_ohjelmat:ssa, ei tassa.
    // =====================================================================

    // --- PRIMER (pohjamaali) ---
    private static final String HIONTA_KOPIO_ETURAKENNE                  = "02";
    private static final String HIONTA_2L_POA_RAKENNE                    = "02";
    private static final String HIONTA_BASIC_STRUKTUR                    = "02";
    private static final String HIONTA_CLT_KERROSPUUOVI                  = "02";
    private static final String HIONTA_DB_RAKENNE                        = "02";
    private static final String HIONTA_DB_VALIOVI_RAKENNE                = "02";
    private static final String HIONTA_EI15_RAKENNE                      = "02";
    private static final String HIONTA_ETUPALORAKENNE                    = "02";
    private static final String HIONTA_ETURAKENNE                        = "02";
    private static final String HIONTA_ETURAKENNE_HANNES                 = "02";
    private static final String HIONTA_ETURAKENNE_HENNA                  = "02";
    private static final String HIONTA_ETURAKENNE_INA                    = "02";
    private static final String HIONTA_ETURAKENNE_SILJA                  = "02";
    private static final String HIONTA_ETURAKENNE_VARPU                  = "02";
    private static final String HIONTA_HARMONIE_63MM                     = "02";
    private static final String HIONTA_HARMONIE_78MM                     = "02";
    private static final String HIONTA_IKKUNARAKENNE                     = "02";
    private static final String HIONTA_KER40_RAKENNE                     = "02";
    private static final String HIONTA_KER77_RAKENNE                     = "02";
    private static final String HIONTA_KERROSTASO_OVEN_RAKENNE           = "02";
    private static final String HIONTA_KYTKETTY                          = "02";
    private static final String HIONTA_LIUKUOVIRAKENNE                   = "02";
    private static final String HIONTA_MASSIIVIPUURAKENNE                = "02";
    private static final String HIONTA_MATALAENERGIARAKENNE_DEN          = "02";
    private static final String HIONTA_MATALAENERGIARAKENNE2             = "02";
    private static final String HIONTA_MATALAENERGIARAKENNE_VANHA        = "02";
    private static final String HIONTA_MOKKIOVI_RAKENNE                  = "02";
    private static final String HIONTA_PALO_EI30_RAKENNE                 = "02";
    private static final String HIONTA_PASSIIVIRAKENNE                   = "02";
    private static final String HIONTA_PASSIIVI_PLUS_RAKENNE             = "02";
    private static final String HIONTA_POA_RAKENNE_SA                    = "02";
    private static final String HIONTA_POA_RAKENNE_UA                    = "02";
    private static final String HIONTA_SAVUNPOISTOIKKUNA                 = "02";
    private static final String HIONTA_VAKIORAKENNE                      = "02";
    private static final String HIONTA_VAKIORAKENNE_DEN                  = "02";
    private static final String HIONTA_VALIOVEN_RAKENNE                  = "02";

    // --- TOP COAT 1 (1. pintamaali) ---
    private static final String TOPCOAT1_KOPIO_ETURAKENNE                = "01";
    private static final String TOPCOAT1_2L_POA_RAKENNE                  = "01";
    private static final String TOPCOAT1_BASIC_STRUKTUR                  = "01";
    private static final String TOPCOAT1_CLT_KERROSPUUOVI                = "01";
    private static final String TOPCOAT1_DB_RAKENNE                      = "01";
    private static final String TOPCOAT1_DB_VALIOVI_RAKENNE              = "01";
    private static final String TOPCOAT1_EI15_RAKENNE                    = "01";
    private static final String TOPCOAT1_ETUPALORAKENNE                  = "01";
    private static final String TOPCOAT1_ETURAKENNE                      = "01";
    private static final String TOPCOAT1_ETURAKENNE_HANNES               = "01";
    private static final String TOPCOAT1_ETURAKENNE_HENNA                = "01";
    private static final String TOPCOAT1_ETURAKENNE_INA                  = "01";
    private static final String TOPCOAT1_ETURAKENNE_SILJA                = "01";
    private static final String TOPCOAT1_ETURAKENNE_VARPU                = "01";
    private static final String TOPCOAT1_HARMONIE_63MM                   = "01";
    private static final String TOPCOAT1_HARMONIE_78MM                   = "01";
    private static final String TOPCOAT1_IKKUNARAKENNE                   = "01";
    private static final String TOPCOAT1_KER40_RAKENNE                   = "01";
    private static final String TOPCOAT1_KER77_RAKENNE                   = "01";
    private static final String TOPCOAT1_KERROSTASO_OVEN_RAKENNE         = "01";
    private static final String TOPCOAT1_KYTKETTY                        = "01";
    private static final String TOPCOAT1_LIUKUOVIRAKENNE                 = "01";
    private static final String TOPCOAT1_MASSIIVIPUURAKENNE              = "01";
    private static final String TOPCOAT1_MATALAENERGIARAKENNE_DEN        = "01";
    private static final String TOPCOAT1_MATALAENERGIARAKENNE2           = "01";
    private static final String TOPCOAT1_MATALAENERGIARAKENNE_VANHA      = "01";
    private static final String TOPCOAT1_MOKKIOVI_RAKENNE                = "01";
    private static final String TOPCOAT1_PALO_EI30_RAKENNE               = "01";
    private static final String TOPCOAT1_PASSIIVIRAKENNE                 = "01";
    private static final String TOPCOAT1_PASSIIVI_PLUS_RAKENNE           = "01";
    private static final String TOPCOAT1_POA_RAKENNE_SA                  = "01";
    private static final String TOPCOAT1_POA_RAKENNE_UA                  = "01";
    private static final String TOPCOAT1_SAVUNPOISTOIKKUNA               = "01";
    private static final String TOPCOAT1_VAKIORAKENNE                    = "01";
    private static final String TOPCOAT1_VAKIORAKENNE_DEN                = "01";
    private static final String TOPCOAT1_VALIOVEN_RAKENNE                = "01";

    // --- TOP COAT 2 (2. pintamaali - ei kaytossa) ---
    private static final String TOPCOAT2_KOPIO_ETURAKENNE                = "00";
    private static final String TOPCOAT2_2L_POA_RAKENNE                  = "00";
    private static final String TOPCOAT2_BASIC_STRUKTUR                  = "00";
    private static final String TOPCOAT2_CLT_KERROSPUUOVI                = "00";
    private static final String TOPCOAT2_DB_RAKENNE                      = "00";
    private static final String TOPCOAT2_DB_VALIOVI_RAKENNE              = "00";
    private static final String TOPCOAT2_EI15_RAKENNE                    = "00";
    private static final String TOPCOAT2_ETUPALORAKENNE                  = "00";
    private static final String TOPCOAT2_ETURAKENNE                      = "00";
    private static final String TOPCOAT2_ETURAKENNE_HANNES               = "00";
    private static final String TOPCOAT2_ETURAKENNE_HENNA                = "00";
    private static final String TOPCOAT2_ETURAKENNE_INA                  = "00";
    private static final String TOPCOAT2_ETURAKENNE_SILJA                = "00";
    private static final String TOPCOAT2_ETURAKENNE_VARPU                = "00";
    private static final String TOPCOAT2_HARMONIE_63MM                   = "00";
    private static final String TOPCOAT2_HARMONIE_78MM                   = "00";
    private static final String TOPCOAT2_IKKUNARAKENNE                   = "00";
    private static final String TOPCOAT2_KER40_RAKENNE                   = "00";
    private static final String TOPCOAT2_KER77_RAKENNE                   = "00";
    private static final String TOPCOAT2_KERROSTASO_OVEN_RAKENNE         = "00";
    private static final String TOPCOAT2_KYTKETTY                        = "00";
    private static final String TOPCOAT2_LIUKUOVIRAKENNE                 = "00";
    private static final String TOPCOAT2_MASSIIVIPUURAKENNE              = "00";
    private static final String TOPCOAT2_MATALAENERGIARAKENNE_DEN        = "00";
    private static final String TOPCOAT2_MATALAENERGIARAKENNE2           = "00";
    private static final String TOPCOAT2_MATALAENERGIARAKENNE_VANHA      = "00";
    private static final String TOPCOAT2_MOKKIOVI_RAKENNE                = "00";
    private static final String TOPCOAT2_PALO_EI30_RAKENNE               = "00";
    private static final String TOPCOAT2_PASSIIVIRAKENNE                 = "00";
    private static final String TOPCOAT2_PASSIIVI_PLUS_RAKENNE           = "00";
    private static final String TOPCOAT2_POA_RAKENNE_SA                  = "00";
    private static final String TOPCOAT2_POA_RAKENNE_UA                  = "00";
    private static final String TOPCOAT2_SAVUNPOISTOIKKUNA               = "00";
    private static final String TOPCOAT2_VAKIORAKENNE                    = "00";
    private static final String TOPCOAT2_VAKIORAKENNE_DEN                = "00";
    private static final String TOPCOAT2_VALIOVEN_RAKENNE                = "00";

    // --- FLADDER (hionta) ---
    private static final String FLADDER_KOPIO_ETURAKENNE                 = "01";
    private static final String FLADDER_2L_POA_RAKENNE                   = "01";
    private static final String FLADDER_BASIC_STRUKTUR                   = "01";
    private static final String FLADDER_CLT_KERROSPUUOVI                 = "01";
    private static final String FLADDER_DB_RAKENNE                       = "01";
    private static final String FLADDER_DB_VALIOVI_RAKENNE               = "01";
    private static final String FLADDER_EI15_RAKENNE                     = "01";
    private static final String FLADDER_ETUPALORAKENNE                   = "01";
    private static final String FLADDER_ETURAKENNE                       = "01";
    private static final String FLADDER_ETURAKENNE_HANNES                = "01";
    private static final String FLADDER_ETURAKENNE_HENNA                 = "01";
    private static final String FLADDER_ETURAKENNE_INA                   = "01";
    private static final String FLADDER_ETURAKENNE_SILJA                 = "01";
    private static final String FLADDER_ETURAKENNE_VARPU                 = "01";
    private static final String FLADDER_HARMONIE_63MM                    = "01";
    private static final String FLADDER_HARMONIE_78MM                    = "01";
    private static final String FLADDER_IKKUNARAKENNE                    = "01";
    private static final String FLADDER_KER40_RAKENNE                    = "01";
    private static final String FLADDER_KER77_RAKENNE                    = "01";
    private static final String FLADDER_KERROSTASO_OVEN_RAKENNE          = "01";
    private static final String FLADDER_KYTKETTY                         = "01";
    private static final String FLADDER_LIUKUOVIRAKENNE                  = "01";
    private static final String FLADDER_MASSIIVIPUURAKENNE               = "01";
    private static final String FLADDER_MATALAENERGIARAKENNE_DEN         = "01";
    private static final String FLADDER_MATALAENERGIARAKENNE2            = "01";
    private static final String FLADDER_MATALAENERGIARAKENNE_VANHA       = "01";
    private static final String FLADDER_MOKKIOVI_RAKENNE                 = "01";
    private static final String FLADDER_PALO_EI30_RAKENNE                = "01";
    private static final String FLADDER_PASSIIVIRAKENNE                  = "01";
    private static final String FLADDER_PASSIIVI_PLUS_RAKENNE            = "01";
    private static final String FLADDER_POA_RAKENNE_SA                   = "01";
    private static final String FLADDER_POA_RAKENNE_UA                   = "01";
    private static final String FLADDER_SAVUNPOISTOIKKUNA                = "01";
    private static final String FLADDER_VAKIORAKENNE                     = "01";
    private static final String FLADDER_VAKIORAKENNE_DEN                 = "01";
    private static final String FLADDER_VALIOVEN_RAKENNE                 = "01";

    // =====================================================================
    // VIIVAKOODIN ETULIITE
    // =====================================================================
    private static final String ETULIITE = "M";

    // =====================================================================
    // PAAMETODI
    // =====================================================================
    public static String rakenna_maalauskoodi(Ovi2 ovi) {
        // Rakenne: M + PRIMER(2) + TOPCOAT1(2) + TOPCOAT2(2) + FLADDER(2)
        // Fladder-arvo jaetaan kolmeen PLC-muuttujaan kirjoita_plc_ohjelmat:ssa
        // sen mukaan mitka maalausvaiheet oikeasti tehdaan.
        String primer   = hae_hionta(ovi);
        String topcoat1 = hae_topcoat1(ovi);
        String topcoat2 = hae_topcoat2(ovi);
        String fladder  = hae_fladder(ovi);
        return ETULIITE + primer + topcoat1 + topcoat2 + fladder;
    }

    private static String hae_topcoat1(Ovi2 ovi) {
        String ovirakenne = ovi.getDokumentin_kentat().get("ovirakenne").getStringValue();
        if ("-Kopio- Eturakenne".equals(ovirakenne))            return TOPCOAT1_KOPIO_ETURAKENNE;
        if ("2L POA-rakenne".equals(ovirakenne))                return TOPCOAT1_2L_POA_RAKENNE;
        if ("Basic struktur".equals(ovirakenne))                return TOPCOAT1_BASIC_STRUKTUR;
        if ("CLT-kerrospuuovi".equals(ovirakenne))              return TOPCOAT1_CLT_KERROSPUUOVI;
        if ("dB-rakenne".equals(ovirakenne))                    return TOPCOAT1_DB_RAKENNE;
        if ("dB-väliovi rakenne".equals(ovirakenne))            return TOPCOAT1_DB_VALIOVI_RAKENNE;
        if ("EI15 -rakenne".equals(ovirakenne))                 return TOPCOAT1_EI15_RAKENNE;
        if ("Etupalorakenne".equals(ovirakenne))                return TOPCOAT1_ETUPALORAKENNE;
        if ("Eturakenne".equals(ovirakenne))                    return TOPCOAT1_ETURAKENNE;
        if ("Eturakenne, Hannes".equals(ovirakenne))            return TOPCOAT1_ETURAKENNE_HANNES;
        if ("Eturakenne, Henna".equals(ovirakenne))             return TOPCOAT1_ETURAKENNE_HENNA;
        if ("Eturakenne, Ina".equals(ovirakenne))               return TOPCOAT1_ETURAKENNE_INA;
        if ("Eturakenne, Silja".equals(ovirakenne))             return TOPCOAT1_ETURAKENNE_SILJA;
        if ("Eturakenne, Varpu".equals(ovirakenne))             return TOPCOAT1_ETURAKENNE_VARPU;
        if ("Harmonie 63mm".equals(ovirakenne))                 return TOPCOAT1_HARMONIE_63MM;
        if ("Harmonie78mm".equals(ovirakenne))                  return TOPCOAT1_HARMONIE_78MM;
        if ("Ikkunarakenne".equals(ovirakenne))                 return TOPCOAT1_IKKUNARAKENNE;
        if ("KER40 -rakenne".equals(ovirakenne))                return TOPCOAT1_KER40_RAKENNE;
        if ("KER77 -rakenne".equals(ovirakenne))                return TOPCOAT1_KER77_RAKENNE;
        if ("Kerrostaso-oven rakenne".equals(ovirakenne))       return TOPCOAT1_KERROSTASO_OVEN_RAKENNE;
        if ("Kytketty".equals(ovirakenne))                      return TOPCOAT1_KYTKETTY;
        if ("Liukuovirakenne".equals(ovirakenne))               return TOPCOAT1_LIUKUOVIRAKENNE;
        if ("Massiivipuurakenne".equals(ovirakenne))            return TOPCOAT1_MASSIIVIPUURAKENNE;
        if ("Matalaenergiarakenne (DEN)".equals(ovirakenne))    return TOPCOAT1_MATALAENERGIARAKENNE_DEN;
        if ("Matalaenergiarakenne2".equals(ovirakenne))         return TOPCOAT1_MATALAENERGIARAKENNE2;
        if ("Matalaenergiarakenne_vanha".equals(ovirakenne))    return TOPCOAT1_MATALAENERGIARAKENNE_VANHA;
        if ("Mökkiovi -rakenne".equals(ovirakenne))             return TOPCOAT1_MOKKIOVI_RAKENNE;
        if ("Palo EI30 -rakenne".equals(ovirakenne))            return TOPCOAT1_PALO_EI30_RAKENNE;
        if ("Passiivirakenne".equals(ovirakenne))               return TOPCOAT1_PASSIIVIRAKENNE;
        if ("Passiivi+ rakenne".equals(ovirakenne))             return TOPCOAT1_PASSIIVI_PLUS_RAKENNE;
        if ("POA-rakenne (SA)".equals(ovirakenne))              return TOPCOAT1_POA_RAKENNE_SA;
        if ("POA-rakenne (UA)".equals(ovirakenne))              return TOPCOAT1_POA_RAKENNE_UA;
        if ("Savunpoistoikkuna".equals(ovirakenne))             return TOPCOAT1_SAVUNPOISTOIKKUNA;
        if ("Vakiorakenne".equals(ovirakenne))                  return TOPCOAT1_VAKIORAKENNE;
        if ("Vakiorakenne (DEN)".equals(ovirakenne))            return TOPCOAT1_VAKIORAKENNE_DEN;
        if ("Välioven rakenne".equals(ovirakenne))              return TOPCOAT1_VALIOVEN_RAKENNE;
        return "01";
    }

    private static String hae_topcoat2(Ovi2 ovi) {
        String ovirakenne = ovi.getDokumentin_kentat().get("ovirakenne").getStringValue();
        if ("-Kopio- Eturakenne".equals(ovirakenne))            return TOPCOAT2_KOPIO_ETURAKENNE;
        if ("2L POA-rakenne".equals(ovirakenne))                return TOPCOAT2_2L_POA_RAKENNE;
        if ("Basic struktur".equals(ovirakenne))                return TOPCOAT2_BASIC_STRUKTUR;
        if ("CLT-kerrospuuovi".equals(ovirakenne))              return TOPCOAT2_CLT_KERROSPUUOVI;
        if ("dB-rakenne".equals(ovirakenne))                    return TOPCOAT2_DB_RAKENNE;
        if ("dB-väliovi rakenne".equals(ovirakenne))            return TOPCOAT2_DB_VALIOVI_RAKENNE;
        if ("EI15 -rakenne".equals(ovirakenne))                 return TOPCOAT2_EI15_RAKENNE;
        if ("Etupalorakenne".equals(ovirakenne))                return TOPCOAT2_ETUPALORAKENNE;
        if ("Eturakenne".equals(ovirakenne))                    return TOPCOAT2_ETURAKENNE;
        if ("Eturakenne, Hannes".equals(ovirakenne))            return TOPCOAT2_ETURAKENNE_HANNES;
        if ("Eturakenne, Henna".equals(ovirakenne))             return TOPCOAT2_ETURAKENNE_HENNA;
        if ("Eturakenne, Ina".equals(ovirakenne))               return TOPCOAT2_ETURAKENNE_INA;
        if ("Eturakenne, Silja".equals(ovirakenne))             return TOPCOAT2_ETURAKENNE_SILJA;
        if ("Eturakenne, Varpu".equals(ovirakenne))             return TOPCOAT2_ETURAKENNE_VARPU;
        if ("Harmonie 63mm".equals(ovirakenne))                 return TOPCOAT2_HARMONIE_63MM;
        if ("Harmonie78mm".equals(ovirakenne))                  return TOPCOAT2_HARMONIE_78MM;
        if ("Ikkunarakenne".equals(ovirakenne))                 return TOPCOAT2_IKKUNARAKENNE;
        if ("KER40 -rakenne".equals(ovirakenne))                return TOPCOAT2_KER40_RAKENNE;
        if ("KER77 -rakenne".equals(ovirakenne))                return TOPCOAT2_KER77_RAKENNE;
        if ("Kerrostaso-oven rakenne".equals(ovirakenne))       return TOPCOAT2_KERROSTASO_OVEN_RAKENNE;
        if ("Kytketty".equals(ovirakenne))                      return TOPCOAT2_KYTKETTY;
        if ("Liukuovirakenne".equals(ovirakenne))               return TOPCOAT2_LIUKUOVIRAKENNE;
        if ("Massiivipuurakenne".equals(ovirakenne))            return TOPCOAT2_MASSIIVIPUURAKENNE;
        if ("Matalaenergiarakenne (DEN)".equals(ovirakenne))    return TOPCOAT2_MATALAENERGIARAKENNE_DEN;
        if ("Matalaenergiarakenne2".equals(ovirakenne))         return TOPCOAT2_MATALAENERGIARAKENNE2;
        if ("Matalaenergiarakenne_vanha".equals(ovirakenne))    return TOPCOAT2_MATALAENERGIARAKENNE_VANHA;
        if ("Mökkiovi -rakenne".equals(ovirakenne))             return TOPCOAT2_MOKKIOVI_RAKENNE;
        if ("Palo EI30 -rakenne".equals(ovirakenne))            return TOPCOAT2_PALO_EI30_RAKENNE;
        if ("Passiivirakenne".equals(ovirakenne))               return TOPCOAT2_PASSIIVIRAKENNE;
        if ("Passiivi+ rakenne".equals(ovirakenne))             return TOPCOAT2_PASSIIVI_PLUS_RAKENNE;
        if ("POA-rakenne (SA)".equals(ovirakenne))              return TOPCOAT2_POA_RAKENNE_SA;
        if ("POA-rakenne (UA)".equals(ovirakenne))              return TOPCOAT2_POA_RAKENNE_UA;
        if ("Savunpoistoikkuna".equals(ovirakenne))             return TOPCOAT2_SAVUNPOISTOIKKUNA;
        if ("Vakiorakenne".equals(ovirakenne))                  return TOPCOAT2_VAKIORAKENNE;
        if ("Vakiorakenne (DEN)".equals(ovirakenne))            return TOPCOAT2_VAKIORAKENNE_DEN;
        if ("Välioven rakenne".equals(ovirakenne))              return TOPCOAT2_VALIOVEN_RAKENNE;
        return "00";
    }

    private static String hae_fladder(Ovi2 ovi) {
        String ovirakenne = ovi.getDokumentin_kentat().get("ovirakenne").getStringValue();
        if ("-Kopio- Eturakenne".equals(ovirakenne))            return FLADDER_KOPIO_ETURAKENNE;
        if ("2L POA-rakenne".equals(ovirakenne))                return FLADDER_2L_POA_RAKENNE;
        if ("Basic struktur".equals(ovirakenne))                return FLADDER_BASIC_STRUKTUR;
        if ("CLT-kerrospuuovi".equals(ovirakenne))              return FLADDER_CLT_KERROSPUUOVI;
        if ("dB-rakenne".equals(ovirakenne))                    return FLADDER_DB_RAKENNE;
        if ("dB-väliovi rakenne".equals(ovirakenne))            return FLADDER_DB_VALIOVI_RAKENNE;
        if ("EI15 -rakenne".equals(ovirakenne))                 return FLADDER_EI15_RAKENNE;
        if ("Etupalorakenne".equals(ovirakenne))                return FLADDER_ETUPALORAKENNE;
        if ("Eturakenne".equals(ovirakenne))                    return FLADDER_ETURAKENNE;
        if ("Eturakenne, Hannes".equals(ovirakenne))            return FLADDER_ETURAKENNE_HANNES;
        if ("Eturakenne, Henna".equals(ovirakenne))             return FLADDER_ETURAKENNE_HENNA;
        if ("Eturakenne, Ina".equals(ovirakenne))               return FLADDER_ETURAKENNE_INA;
        if ("Eturakenne, Silja".equals(ovirakenne))             return FLADDER_ETURAKENNE_SILJA;
        if ("Eturakenne, Varpu".equals(ovirakenne))             return FLADDER_ETURAKENNE_VARPU;
        if ("Harmonie 63mm".equals(ovirakenne))                 return FLADDER_HARMONIE_63MM;
        if ("Harmonie78mm".equals(ovirakenne))                  return FLADDER_HARMONIE_78MM;
        if ("Ikkunarakenne".equals(ovirakenne))                 return FLADDER_IKKUNARAKENNE;
        if ("KER40 -rakenne".equals(ovirakenne))                return FLADDER_KER40_RAKENNE;
        if ("KER77 -rakenne".equals(ovirakenne))                return FLADDER_KER77_RAKENNE;
        if ("Kerrostaso-oven rakenne".equals(ovirakenne))       return FLADDER_KERROSTASO_OVEN_RAKENNE;
        if ("Kytketty".equals(ovirakenne))                      return FLADDER_KYTKETTY;
        if ("Liukuovirakenne".equals(ovirakenne))               return FLADDER_LIUKUOVIRAKENNE;
        if ("Massiivipuurakenne".equals(ovirakenne))            return FLADDER_MASSIIVIPUURAKENNE;
        if ("Matalaenergiarakenne (DEN)".equals(ovirakenne))    return FLADDER_MATALAENERGIARAKENNE_DEN;
        if ("Matalaenergiarakenne2".equals(ovirakenne))         return FLADDER_MATALAENERGIARAKENNE2;
        if ("Matalaenergiarakenne_vanha".equals(ovirakenne))    return FLADDER_MATALAENERGIARAKENNE_VANHA;
        if ("Mökkiovi -rakenne".equals(ovirakenne))             return FLADDER_MOKKIOVI_RAKENNE;
        if ("Palo EI30 -rakenne".equals(ovirakenne))            return FLADDER_PALO_EI30_RAKENNE;
        if ("Passiivirakenne".equals(ovirakenne))               return FLADDER_PASSIIVIRAKENNE;
        if ("Passiivi+ rakenne".equals(ovirakenne))             return FLADDER_PASSIIVI_PLUS_RAKENNE;
        if ("POA-rakenne (SA)".equals(ovirakenne))              return FLADDER_POA_RAKENNE_SA;
        if ("POA-rakenne (UA)".equals(ovirakenne))              return FLADDER_POA_RAKENNE_UA;
        if ("Savunpoistoikkuna".equals(ovirakenne))             return FLADDER_SAVUNPOISTOIKKUNA;
        if ("Vakiorakenne".equals(ovirakenne))                  return FLADDER_VAKIORAKENNE;
        if ("Vakiorakenne (DEN)".equals(ovirakenne))            return FLADDER_VAKIORAKENNE_DEN;
        if ("Välioven rakenne".equals(ovirakenne))              return FLADDER_VALIOVEN_RAKENNE;
        return "01";
    }

    private static String hae_varikartta_koodi(String varikarttaId) {
        if (varikarttaId == null || "".equals(varikarttaId.trim())) return "";
        lotus.domino.Database db = null;
        lotus.domino.View view = null;
        lotus.domino.Document doc = null;
        try {
            db = fi.customer.notesorm.TietokantaKasittelyCustom.hae_db();
            view = db.getView("(kaikkivalinnat)");
            if (view == null) return varikarttaId;
            doc = view.getDocumentByKey(varikarttaId, true);
            if (doc == null) return varikarttaId;
            String koodi = doc.getItemValueString("omatieto");
            if ("".equals(koodi)) koodi = doc.getItemValueString("nimi");
            return "".equals(koodi) ? varikarttaId : koodi;
        } catch (Exception e) {
            return varikarttaId;
        } finally {
            fi.sentatel.notesorm.Basics.incinerate(doc, view, db);
        }
    }

    private static String hae_varikoodi_valinnasta(String variId) {
        if (variId == null || "".equals(variId.trim())) return "";
        lotus.domino.Database db = null;
        lotus.domino.View view = null;
        lotus.domino.Document doc = null;
        try {
            db = fi.customer.notesorm.TietokantaKasittelyCustom.hae_db();
            view = db.getView("(kaikkivalinnat)");
            if (view == null) return variId;
            doc = view.getDocumentByKey(variId, true);
            if (doc == null) return variId;
            String teknos = doc.getItemValueString("teknos");
            if (!"".equals(teknos)) return teknos;
            String ral = doc.getItemValueString("ral");
            if (!"".equals(ral)) return ral;
            return variId;
        } catch (Exception e) {
            return variId;
        } finally {
            fi.sentatel.notesorm.Basics.incinerate(doc, view, db);
        }
    }

    // =====================================================================
    // HIONTALOGIIKKA (primer-ohjelma per ovirakenne)
    // =====================================================================
    private static String hae_hionta(Ovi2 ovi) {
        String ovirakenne = ovi.getDokumentin_kentat().get("ovirakenne").getStringValue();
        if ("-Kopio- Eturakenne".equals(ovirakenne))            return HIONTA_KOPIO_ETURAKENNE;
        if ("2L POA-rakenne".equals(ovirakenne))                return HIONTA_2L_POA_RAKENNE;
        if ("Basic struktur".equals(ovirakenne))                return HIONTA_BASIC_STRUKTUR;
        if ("CLT-kerrospuuovi".equals(ovirakenne))              return HIONTA_CLT_KERROSPUUOVI;
        if ("dB-rakenne".equals(ovirakenne))                    return HIONTA_DB_RAKENNE;
        if ("dB-väliovi rakenne".equals(ovirakenne))            return HIONTA_DB_VALIOVI_RAKENNE;
        if ("EI15 -rakenne".equals(ovirakenne))                 return HIONTA_EI15_RAKENNE;
        if ("Etupalorakenne".equals(ovirakenne))                return HIONTA_ETUPALORAKENNE;
        if ("Eturakenne".equals(ovirakenne))                    return HIONTA_ETURAKENNE;
        if ("Eturakenne, Hannes".equals(ovirakenne))            return HIONTA_ETURAKENNE_HANNES;
        if ("Eturakenne, Henna".equals(ovirakenne))             return HIONTA_ETURAKENNE_HENNA;
        if ("Eturakenne, Ina".equals(ovirakenne))               return HIONTA_ETURAKENNE_INA;
        if ("Eturakenne, Silja".equals(ovirakenne))             return HIONTA_ETURAKENNE_SILJA;
        if ("Eturakenne, Varpu".equals(ovirakenne))             return HIONTA_ETURAKENNE_VARPU;
        if ("Harmonie 63mm".equals(ovirakenne))                 return HIONTA_HARMONIE_63MM;
        if ("Harmonie78mm".equals(ovirakenne))                  return HIONTA_HARMONIE_78MM;
        if ("Ikkunarakenne".equals(ovirakenne))                 return HIONTA_IKKUNARAKENNE;
        if ("KER40 -rakenne".equals(ovirakenne))                return HIONTA_KER40_RAKENNE;
        if ("KER77 -rakenne".equals(ovirakenne))                return HIONTA_KER77_RAKENNE;
        if ("Kerrostaso-oven rakenne".equals(ovirakenne))       return HIONTA_KERROSTASO_OVEN_RAKENNE;
        if ("Kytketty".equals(ovirakenne))                      return HIONTA_KYTKETTY;
        if ("Liukuovirakenne".equals(ovirakenne))               return HIONTA_LIUKUOVIRAKENNE;
        if ("Massiivipuurakenne".equals(ovirakenne))            return HIONTA_MASSIIVIPUURAKENNE;
        if ("Matalaenergiarakenne (DEN)".equals(ovirakenne))    return HIONTA_MATALAENERGIARAKENNE_DEN;
        if ("Matalaenergiarakenne2".equals(ovirakenne))         return HIONTA_MATALAENERGIARAKENNE2;
        if ("Matalaenergiarakenne_vanha".equals(ovirakenne))    return HIONTA_MATALAENERGIARAKENNE_VANHA;
        if ("Mökkiovi -rakenne".equals(ovirakenne))             return HIONTA_MOKKIOVI_RAKENNE;
        if ("Palo EI30 -rakenne".equals(ovirakenne))            return HIONTA_PALO_EI30_RAKENNE;
        if ("Passiivirakenne".equals(ovirakenne))               return HIONTA_PASSIIVIRAKENNE;
        if ("Passiivi+ rakenne".equals(ovirakenne))             return HIONTA_PASSIIVI_PLUS_RAKENNE;
        if ("POA-rakenne (SA)".equals(ovirakenne))              return HIONTA_POA_RAKENNE_SA;
        if ("POA-rakenne (UA)".equals(ovirakenne))              return HIONTA_POA_RAKENNE_UA;
        if ("Savunpoistoikkuna".equals(ovirakenne))             return HIONTA_SAVUNPOISTOIKKUNA;
        if ("Vakiorakenne".equals(ovirakenne))                  return HIONTA_VAKIORAKENNE;
        if ("Vakiorakenne (DEN)".equals(ovirakenne))            return HIONTA_VAKIORAKENNE_DEN;
        if ("Välioven rakenne".equals(ovirakenne))              return HIONTA_VALIOVEN_RAKENNE;
        return "02";
    }
}
