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

/* =====================================================================
 * Maalauksen kuittaussivu (Maalaus_kuittaus_uusi.xsp, 12/2026)
 *
 * Kuittaus listasta ilman viivakoodinlukijaa: sarjat isoina kortteina,
 * koko sarjan kuittaus yhdellä napilla tai sarja auki ja ovi kerrallaan.
 * Kuittaukset tehdään samoilla Toc-metodeilla kuin viivakoodikuittauksessa
 * (oven viivakoodi haetaan ovihallinnasta), joten loki, sarjan valmiusaste
 * ym. päivittyvät samalla tavalla.
 *
 * viewScope:
 *   mk_tyyppi   "ovi" / "karmi"
 *   mk_kone     "0" = Maalauslinja robotti, "1" = Maalauslinja statiikka
 *   mk_lista    ArrayList<HashMap> näytettävät sarjat (id, nimi, kpl, kiire, erotin)
 *   mk_sisalto  HashMap sarjaid -> HashMap("ovi" -> rivit, "karmi" -> rivit)
 *   mk_auki     HashSet avatut sarjat
 * ===================================================================== */

/* Valitun koneen nimi (Toc.konelista). Karmit kuitataan aina statiikalla. */
function mkKone() {
	var koneet = Toc.konelista(TP_MAALAUS);
	var i = "karmi" == viewScope.mk_tyyppi ? 1 : parseInt("" + viewScope.mk_kone, 10);
	if (isNaN(i) || i < 0 || i >= koneet.size()) {
		i = 1;
	}
	return "" + koneet.get(i);
}

/* Koko sarjan kuittaus on käytössä vain statiikalla, kuten Maalaus_uusi-sivulla. */
function mkSarjakuittausKaytossa() {
	return "karmi" == viewScope.mk_tyyppi || "1" == ("" + viewScope.mk_kone);
}

function mkViesti(teksti) {
	if (sessionScope.viimeisimmat_kuittaukset == null) {
		sessionScope.viimeisimmat_kuittaukset = [];
	}
	sessionScope.viimeisimmat_kuittaukset.unshift(Toc.hae_aika() + " " + teksti);
	while (sessionScope.viimeisimmat_kuittaukset.length > 50) {
		sessionScope.viimeisimmat_kuittaukset.pop();
	}
}

function mkViimeisin() {
	var lista = sessionScope.viimeisimmat_kuittaukset;
	if (lista == null || lista.length == 0) {
		return "";
	}
	return "" + lista[0];
}

function mkOnVirhe(teksti) {
	var t = "" + teksti;
	return t.indexOf("VIRHE") >= 0 || t.indexOf("ei löytynyt") >= 0 || t.indexOf("epäonnistui") >= 0;
}

/* Valittu päivä tai työlistan ensimmäinen päivä. */
function mkPaiva() {
	if (viewScope.pvm != null && !"".equals("" + viewScope.pvm)) {
		return "" + viewScope.pvm;
	}
	var lista = Toc.paivavalintalista(viewScope.tyolistat);
	return lista.size() > 0 ? "" + lista.get(0) : "";
}

/* Päivän työlistan sarjat samassa järjestyksessä kuin Maalaus_uusi-sivulla. */
function mkPaivanSarjat() {
	var tulos = new java.util.ArrayList();
	var sarjat = Toc.hae_tyolista_paivamaaralla(viewScope.pvm, viewScope.tyolistat);
	if (sarjat == null) {
		return tulos;
	}
	for (var i = 0; i < sarjat.size(); i++) {
		var st = sarjat.get(i);
		var n = "" + st.getSarjan_nimi();
		var m = new java.util.HashMap();
		m.put("id", "" + st.getSarjan_id());
		m.put("nimi", n.indexOf("(") > 0 ? n.substring(0, n.indexOf("(")).trim() : n);
		m.put("kiire", st.isKiireellinen() ? "1" : "");
		m.put("erotin", st.isEdellinen_priorisoitu() ? "1" : "");
		tulos.add(m);
	}
	return tulos;
}

/* Haku tilausnumerolla, sarjan nimellä tai viivakoodilla (Toc.hae_sarja_tilausnumerolla). */
function mkHakuSarjat(hakusana) {
	var tulos = new java.util.ArrayList();
	if (hakusana == null || "".equals(("" + hakusana).trim())) {
		return tulos;
	}
	var loydetyt = Toc.hae_sarja_tilausnumerolla(("" + hakusana).trim());
	for (var i = 0; i < loydetyt.size(); i++) {
		var s = "" + loydetyt.get(i);
		var m = new java.util.HashMap();
		m.put("id", s.substring(s.indexOf("|") + 1));
		m.put("nimi", s.substring(0, s.indexOf("|")));
		m.put("kiire", "");
		m.put("erotin", "");
		tulos.add(m);
	}
	return tulos;
}

/* Vertailu ovinumeroille niin, että 2 tulee ennen 10:tä. */
function mkVertaaNro(a, b) {
	var x = ("" + a.get("nro")).toLowerCase();
	var y = ("" + b.get("nro")).toLowerCase();
	var rx = /(\d+)|(\D+)/g;
	var ox = x.match(rx) || [];
	var oy = y.match(rx) || [];
	for (var i = 0; i < Math.min(ox.length, oy.length); i++) {
		var nx = parseInt(ox[i], 10);
		var ny = parseInt(oy[i], 10);
		if (!isNaN(nx) && !isNaN(ny)) {
			if (nx != ny) {
				return nx - ny;
			}
		} else if (ox[i] != oy[i]) {
			return ox[i] < oy[i] ? -1 : 1;
		}
	}
	return ox.length - oy.length;
}

/* JS-taulukko ovinumeron mukaan järjestykseen ja java.util.ArrayListiksi (viewScopeen). */
function mkJarjestaRivit(taulukko) {
	taulukko.sort(mkVertaaNro);
	var tulos = new java.util.ArrayList();
	for (var i = 0; i < taulukko.length; i++) {
		tulos.add(taulukko[i]);
	}
	return tulos;
}

/*
 * Lataa sarjojen sisällön maalauksen näkökulmasta. Mukaan otetaan vain työt, joiden
 * tuotantopolulla on maalaus (kuten sarjan_sisalto.xsp). Kynnykset jätetään pois.
 * idt = JS-taulukko sarjojen ID:istä. Tulos sessionScope.mk_sisalto.
 */
function mkLataaSisalto(idt) {
	var kartta = sessionScope.mk_sisalto;
	if (kartta == null) {
		kartta = new java.util.HashMap();
	}
	var tyonakyma = database.getView("tyotbytilaussarjaid");
	var ovihallinta = session.getDatabase(database.getServer(), "edux/ovihallinta.nsf");
	var ovinakyma = ovihallinta.getView("(ovetbyOviID)");
	var tilausnakyma = ovihallinta.getView("(tilauksetbyTilausID)");
	tyonakyma.refresh();
	tyonakyma.setAutoUpdate(false);
	var merkit = {};
	for (var s = 0; s < idt.length; s++) {
		var sarjaid = "" + idt[s];
		var ovet = [];
		var karmit = [];
		var dc = tyonakyma.getAllDocumentsByKey(sarjaid, true);
		var tyodoc = dc.getFirstDocument();
		while (tyodoc != null) {
			try {
				var oviid = tyodoc.getItemValueString("oviid");
				var tyyppi = "ovi";
				if (oviid.indexOf("kynnys") > -1) {
					tyyppi = "kynnys";
				} else if (oviid.indexOf("karmi") > -1) {
					oviid = oviid.substring(0, oviid.indexOf("karmi"));
					tyyppi = "karmi";
				}
				if (tyyppi != "kynnys" && Toc.tuotantostep_tuotantopolulla(tyodoc, TP_MAALAUS)) {
					var ovidoc = ovinakyma.getDocumentByKey(oviid, true);
					if (ovidoc != null) {
						var tilausid = ovidoc.getItemValueString("tilausid");
						if (merkit[tilausid] == null) {
							var tilausdoc = tilausnakyma.getDocumentByKey(tilausid, true);
							merkit[tilausid] = tilausdoc != null ? tilausdoc.getItemValueString("merkki") : "";
							if (tilausdoc != null) {
								tilausdoc.recycle();
							}
						}
						var rivi = new java.util.HashMap();
						rivi.put("nro", tyodoc.getItemValueString("nro"));
						rivi.put("tyyppi", tyyppi);
						rivi.put("merkki", merkit[tilausid]);
						rivi.put("viivakoodi", ovidoc.getItemValueString("viivakoodi"));
						rivi.put("kpl", new java.lang.Double(Math.round(ovidoc.getItemValueDouble("kpl"))));
						rivi.put("valmiina", new java.lang.Double(Toc.valmius(tyodoc, TP_MAALAUS)));
						if (tyyppi == "karmi") {
							karmit.push(rivi);
						} else {
							ovet.push(rivi);
						}
						ovidoc.recycle();
					}
				}
			} catch (e) {
				print("mkLataaSisalto " + sarjaid + ": " + e);
			}
			var seuraava = dc.getNextDocument(tyodoc);
			tyodoc.recycle();
			tyodoc = seuraava;
		}
		var sisalto = new java.util.HashMap();
		sisalto.put("ovi", mkJarjestaRivit(ovet));
		sisalto.put("karmi", mkJarjestaRivit(karmit));
		kartta.put(sarjaid, sisalto);
	}
	sessionScope.mk_sisalto = kartta;
}

/* Lataa listan kaikkien sarjojen sisällön. */
function mkLataaLista() {
	var idt = [];
	var lista = sessionScope.mk_lista;
	for (var i = 0; i < lista.size(); i++) {
		idt.push("" + lista.get(i).get("id"));
	}
	sessionScope.mk_sisalto = new java.util.HashMap();
	mkLataaSisalto(idt);
}

/* Sarjan rivit valitulle tyypille. */
function mkRivit(sarjaid) {
	if (sessionScope.mk_sisalto == null) {
		return new java.util.ArrayList();
	}
	var sisalto = sessionScope.mk_sisalto.get("" + sarjaid);
	if (sisalto == null) {
		return new java.util.ArrayList();
	}
	return sisalto.get("karmi" == viewScope.mk_tyyppi ? "karmi" : "ovi");
}

/* Luku riviltä (Double tai JS-luku) kokonaislukuna. */
function mkLuku(arvo) {
	var n = parseFloat("" + arvo);
	return isNaN(n) ? 0 : Math.round(n);
}

function mkRiviValmis(rivi) {
	return mkLuku(rivi.get("valmiina")) >= mkLuku(rivi.get("kpl"));
}

/* Yhteenveto: { rivit, valmiit_rivit, kpl, valmiina } */
function mkYhteenveto(sarjaid) {
	var rivit = mkRivit(sarjaid);
	var y = { rivit: rivit.size(), valmiit_rivit: 0, kpl: 0, valmiina: 0 };
	for (var i = 0; i < rivit.size(); i++) {
		var r = rivit.get(i);
		var kpl = mkLuku(r.get("kpl"));
		var valmiina = Math.min(mkLuku(r.get("valmiina")), kpl);
		y.kpl += kpl;
		y.valmiina += valmiina;
		if (valmiina >= kpl) {
			y.valmiit_rivit++;
		}
	}
	return y;
}

function mkSarjaValmis(sarjaid) {
	var y = mkYhteenveto(sarjaid);
	return y.rivit > 0 && y.valmiit_rivit == y.rivit;
}

function mkOnAuki(sarjaid) {
	return sessionScope.mk_auki != null && sessionScope.mk_auki.contains("" + sarjaid);
}

function mkAvaaSulje(sarjaid) {
	if (sessionScope.mk_auki == null) {
		sessionScope.mk_auki = new java.util.HashSet();
	}
	var id = "" + sarjaid;
	if (sessionScope.mk_auki.contains(id)) {
		sessionScope.mk_auki.remove(id);
	} else {
		sessionScope.mk_auki.add(id);
	}
}

/* Koko sarja valmiiksi valitulle tyypille. Viivakoodiksi käy mikä tahansa sarjan ovi. */
function mkKuittaaSarja(sarjaid, nimi) {
	if (!mkSarjakuittausKaytossa()) {
		mkViesti("VIRHE: Koko sarjan kuittaus on käytössä vain statiikalla");
		return;
	}
	var rivit = mkRivit(sarjaid);
	var viivakoodi = null;
	for (var i = 0; i < rivit.size(); i++) {
		var vk = "" + rivit.get(i).get("viivakoodi");
		if (!"".equals(vk)) {
			viivakoodi = vk;
			break;
		}
	}
	if (viivakoodi == null) {
		mkViesti("VIRHE: Sarjalle " + nimi + " ei löytynyt viivakoodia, sarjaa ei kuitattu");
		return;
	}
	var viestit = Toc.kuittaa_koko_sarja_viivakoodilla(viivakoodi, TP_MAALAUS, viewScope.mk_tyyppi, mkKone());
	for (var j = 0; j < viestit.size(); j++) {
		mkViesti(viestit.get(j));
	}
	mkLataaSisalto([sarjaid]);
}

/* Yksi rivi: koko = true kuittaa koko rivin valmiiksi, false yhden kappaleen. */
function mkKuittaaRivi(sarjaid, rivi, koko) {
	var viesti = Toc.kuittaa_yksi_ovi_viivakoodilla("" + rivi.get("viivakoodi"), TP_MAALAUS,
			"" + rivi.get("tyyppi"), mkKone(), koko ? true : false);
	mkViesti(viesti);
	mkLataaSisalto([sarjaid]);
}

function mkPeruRivi(sarjaid, rivi) {
	var viesti = Toc.peru_yksi_ovi_viivakoodilla("" + rivi.get("viivakoodi"), TP_MAALAUS,
			"" + rivi.get("tyyppi"), mkKone());
	mkViesti(viesti);
	mkLataaSisalto([sarjaid]);
}

/* Sivun alustus (afterPageLoad). */
function mkAlusta() {
	if (sessionScope.viimeisimmat_kuittaukset == null) {
		sessionScope.viimeisimmat_kuittaukset = [];
	}
	viewScope.tyopisteid = TP_MAALAUS;
	viewScope.tyolistat = Toc.hae_tyolista(TP_MAALAUS);
	fi.edux.Tyopistejarjestys.jarjesta(viewScope.tyolistat, TP_MAALAUS);
	if (sessionScope.get(TP_MAALAUS + "viivakoodikuittauspvm") != null) {
		viewScope.pvm = sessionScope.get(TP_MAALAUS + "viivakoodikuittauspvm");
	}
	viewScope.mk_tyyppi = sessionScope.mk_tyyppi != null ? "" + sessionScope.mk_tyyppi : "ovi";
	viewScope.mk_kone = sessionScope.mk_kone != null ? "" + sessionScope.mk_kone : "1";
	var kone = context.getUrlParameter("kone");
	if (kone != null && ("0" == ("" + kone) || "1" == ("" + kone))) {
		viewScope.mk_kone = "" + kone;
	}
	viewScope.mk_nayta_valmiit = sessionScope.mk_nayta_valmiit != null ? sessionScope.mk_nayta_valmiit : "1";
	sessionScope.mk_auki = new java.util.HashSet();
	viewScope.mk_haku = null;
	sessionScope.mk_lista = mkPaivanSarjat();
	mkLataaLista();
}
