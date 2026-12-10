/*
 * SSJS-kirjasto: tp_uusi (12/2026)
 *
 * Uusien työpistesivujen (Tyopiste_uusi*.xsp + Tyopiste_uusi_runko.xsp) ja uuden
 * pikakuittaussivun (pikakuittaus_uusi.xsp) yhteiset funktiot.
 * Vanhat sivut (pikakuittaus.xsp, Tyopiste_cacheton*.xsp) eivät käytä tätä.
 *
 * Uuden työpistesivun lisääminen:
 *   1. Kopioi esim. Tyopiste_uusi_prassi.xsp uudella nimellä ja vaihda työpisteen ID.
 *   2. Lisää työpisteen ID ja sivun nimi alla olevaan TP_SIVUT-listaan, niin
 *      uusi pikakuittaus ohjaa työpisteen napin sille.
 */

// Työpisteet, joilla on oma uusi sivu. Muut ovi- ja karmityöpisteet ohjataan
// yleiselle sivulle Tyopiste_uusi.xsp?tyopisteid=...&tyyppi=...
var TP_SIVUT = {
	"14B8E51AA6BE9B79C22584E900436784": "Tyopiste_uusi_cnc.xsp",
	"117ACFED7AA7EA0CC22584D5002EF93B": "Tyopiste_uusi_heloitus.xsp",
	"163393AC50E16BB5C22584D500301BDE": "Tyopiste_uusi_katkonta.xsp",
	"3E2A79F83412980EC22588590027119C": "Tyopiste_uusi_kokoonpano.xsp",
	"14901A6058A5925AC22587360037C43A": "Tyopiste_uusi_vastaanotto_lasit.xsp",
	"B2CBB0CFCB540CDEC22587360037EDE2": "Tyopiste_uusi_vastaanotto_lasikehat.xsp",
	"606E1BA59F768D69C22587360037D679": "Tyopiste_uusi_vastaanotto_alumiinit.xsp",
	"D0D7CF8798EB1D22C2258736003665C5": "Tyopiste_uusi_vastaanotto_karmit.xsp",
	"2134C31B758A74C8C22584E9002FE530": "Tyopiste_uusi_levysahaus.xsp",
	"3531EE213BEC03DBC22584D5003038D6": "Tyopiste_uusi_prassi.xsp",
	"760DAFADF908F2BFC22584E9003019A0": "Tyopiste_uusi_kasiruisku.xsp",
	"B61DE4F279C568BBC22584E900302EB7": "Tyopiste_uusi_ruiskuautomaatti.xsp"
};

var TP_HOYLA = "21128F16384F7F61C22584D5002ED9BE";
var TP_MAALAUS = "C1904AEA353AC2BCC22584D5002F11EA";
var TP_KOKOONPANO = "3E2A79F83412980EC22588590027119C";

/* Kannan osoite samaan tapaan kuin vanhoilla sivuilla (template / tuotanto). */
function tpPohja() {
	if (database.getFilePath().indexOf("template") > 0) {
		return "https://pronet.edux.fi/tuotannon_template.nsf/";
	}
	return "https://pronet.edux.fi/edux/tuotanto.nsf/";
}

/*
 * Pikakuittauksen napin osoite työpisteelle (fi.edux.Tyopiste).
 * Sama logiikka kuin vanhassa pikakuittauksessa, mutta kohteena uudet sivut.
 * Höylä ja pakkaus (lavakuittaus) ohjataan nykyisille sivuille.
 */
function tpSivuUrl(tp) {
	var id = "" + tp.getTyopisteid();
	var pohja = tpPohja();
	if (tp.onpakkauspiste()) {
		return pohja + "lavakuittaus.xsp";
	}
	if (id == TP_HOYLA) {
		return pohja + "hoylantyolista.xsp";
	}
	if (id == TP_MAALAUS) {
		if (tp.getKone() == null) {
			return pohja + "Maalaus_uusi.xsp";
		}
		return pohja + "Maalaus_uusi.xsp?kone=" + Toc.konelista(id).indexOf(tp.getKone());
	}
	if (id == TP_KOKOONPANO && tp.getKone() != null) {
		return pohja + TP_SIVUT[id] + "?kone=" + Toc.konelista(id).indexOf(tp.getKone());
	}
	var tyyppi = tp.onkarmipiste() ? "karmi" : "ovi";
	var sivu = TP_SIVUT[id];
	if (sivu) {
		return pohja + sivu + "?tyyppi=" + tyyppi;
	}
	return pohja + "Tyopiste_uusi.xsp?tyopisteid=" + id + "&tyyppi=" + tyyppi;
}

/*
 * Työpistesivun alustus, kutsutaan sivun afterPageLoadissa.
 * a = {
 *   tyopisteid:     työpisteen ID (pakollinen)
 *   tyyppi:         "ovi" tai "karmi", oletus "ovi" (URL-parametri tyyppi ohittaa)
 *   rivit:          "koneet" = kenttä jokaiselle koneelle (Toc.konelista)
 *                   "tyypit" = kentät ovi, karmi ja kynnys
 *                   muuten yksi kuittauskenttä
 *   sarjakuittaus:  true = "Koko sarja" -kuittaus käytössä
 *   palautusvaiheet: true = palautuksessa tarkistetaan, että työllä on palautusvaiheita
 *   kaksilehtiset:  true = kokoonpanon POA-ovien kaksilehtisten määrä
 * }
 */
function tpAlusta(a) {
	if (sessionScope.viimeisimmat_kuittaukset == null) {
		sessionScope.viimeisimmat_kuittaukset = [];
	}
	var tp = a.tyopisteid;
	viewScope.tyopisteid = tp;

	var kone = context.getUrlParameter("kone");
	viewScope.valittu_kone = (kone == null || "".equals("" + kone)) ? null : "" + kone;

	var tyyppi = context.getUrlParameter("tyyppi");
	if (tyyppi == null || "".equals("" + tyyppi)) {
		tyyppi = a.tyyppi ? a.tyyppi : "ovi";
	}
	viewScope.tyyppi = "" + tyyppi;

	viewScope.tp_sarjakuittaus = a.sarjakuittaus ? true : false;
	viewScope.tp_palautusvaiheet = a.palautusvaiheet ? true : false;
	viewScope.tp_kaksilehtiset = a.kaksilehtiset ? true : false;

	// Kuittauskentät, muoto "kone|tyyppi|otsikko"
	var rivit = new java.util.Vector();
	if ("koneet" == a.rivit) {
		var koneet = Toc.konelista(tp, viewScope.valittu_kone);
		for (var i = 0; i < koneet.size(); i++) {
			rivit.add(koneet.get(i) + "|" + viewScope.tyyppi + "|" + koneet.get(i));
		}
	} else if ("tyypit" == a.rivit) {
		rivit.add("|ovi|Ovi");
		rivit.add("|karmi|Karmi");
		rivit.add("|kynnys|Kynnys");
	} else {
		rivit.add("|" + viewScope.tyyppi + "|");
	}
	viewScope.tp_rivit = rivit;

	// Sama kuin Maalaus_uusi.xsp
	if (Toc.nayta_edellisen_tyopisteen_tyot(tp)) {
		viewScope.edellisen_tyopisteen_tyot = Toc.hae_edellisen_tyopisteen_tyot(tp);
		viewScope.edellisen_tyopisteen_toiden_maara = Toc.edellisen_tyopisteen_toiden_maara(viewScope.edellisen_tyopisteen_tyot);
		Toc.paivita_aihiomaara(tp, viewScope.edellisen_tyopisteen_toiden_maara);
	}
	viewScope.viikkoraportti = Toc.hae_viikkoraportti(tp);
	viewScope.tyolistat = Toc.hae_tyolista(tp, viewScope.valittu_kone);
	viewScope.tp_omat_paivat = fi.edux.Tyopistejarjestys.jarjesta(viewScope.tyolistat, tp);
	viewScope.toiminto = "Kuittaus";
	if (sessionScope.get(tp + "viivakoodikuittauspvm") != null) {
		viewScope.pvm = sessionScope.get(tp + "viivakoodikuittauspvm");
	}
	if (viewScope.tp_sarjakuittaus && sessionScope.get(tp + "kuittauslaajuus") != null) {
		viewScope.kuittauslaajuus = sessionScope.get(tp + "kuittauslaajuus");
	}
	if (sessionScope.get(tp + "peruutus") != null) {
		viewScope.toiminto = "Peruutus";
	}
	if (sessionScope.get(tp + "palautus") != null) {
		viewScope.toiminto = "Palautus";
	}
	viewScope.viikon_tilanne_kokoonpano = Toc.viikon_tilanne(TP_KOKOONPANO);
}

/* Kuittauskentän placeholder-teksti. toiminto = "kuitataan" / "perutaan" / "palautetaan" */
function tpPaikkateksti(rivi, toiminto) {
	var tyyppi = ("" + rivi).split("|")[1];
	if ("karmi" == tyyppi) {
		return "Viivakoodi (" + toiminto + " KARMI)";
	}
	if ("kynnys" == tyyppi) {
		return "Viivakoodi (" + toiminto + " KYNNYS)";
	}
	return "Oven viivakoodi";
}

/* Viimeksi käytetty kenttä saa kursorin, muuten ensimmäinen kenttä. */
function tpAutofocus(rivi, indeksi) {
	var viimeisin = sessionScope.get(viewScope.tyopisteid + "_tp_input");
	if (viimeisin != null && ("" + rivi) == ("" + viimeisin)) {
		return "autofocus";
	}
	if (indeksi == 0) {
		var loytyy = false;
		if (viimeisin != null && viewScope.tp_rivit != null) {
			loytyy = viewScope.tp_rivit.contains("" + viimeisin);
		}
		if (!loytyy) {
			return "autofocus";
		}
	}
	return "";
}
