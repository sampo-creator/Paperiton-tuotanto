/*
 * SSJS-kirjasto: palautus
 * Palauttaa oven vanhentuneet työt kuitattavaksi asettamalla niille PalautettuPvm.
 *
 * Käyttää näkymää TyotbyOviID_kaikki:
 *   Valintakaava: SELECT Form="Tyo" & OviID!="" & !@IsAvailable($Conflict)
 *   1. sarake:    OviID, lajiteltu nousevasti
 *
 * Vanhentunut = työ löytyy TyotbyOviID_kaikki-näkymästä,
 *               mutta ei kuittausnäkymästä TyotbyOviID.
 */

function palautaOvenTyot(oviId) {
	if (!oviId) {
		return { palautettu: 0, virhe: "OviID puuttuu" };
	}

	// Jos Tyo-dokumenteissa on Authors-kenttiä, joihin käyttäjä ei kuulu,
	// vaihda tähän sessionAsSigner.getCurrentDatabase()
	var db = database;

	var kaikki = db.getView("TyotbyOviID_kaikki");
	var nakyvat = db.getView("TyotbyOviID");
	if (kaikki == null || nakyvat == null) {
		return { palautettu: 0, virhe: "Näkymää ei löytynyt" };
	}
	kaikki.setAutoUpdate(false);
	nakyvat.setAutoUpdate(false);

	// Kuittausnäkymässä jo näkyvät työt
	var naytetaan = {};
	var dcNakyvat = nakyvat.getAllDocumentsByKey(oviId, true);
	var d = dcNakyvat.getFirstDocument();
	while (d != null) {
		naytetaan[d.getUniversalID()] = true;
		var seur = dcNakyvat.getNextDocument(d);
		d.recycle();
		d = seur;
	}

	// Kaikki oven työt: palautetaan ne, jotka puuttuvat kuittausnäkymästä
	var nyt = session.createDateTime("Today");
	nyt.setNow();
	var nimi = session.createName(session.getEffectiveUserName()).getCommon();

	var lkm = 0;
	var dcKaikki = kaikki.getAllDocumentsByKey(oviId, true);
	d = dcKaikki.getFirstDocument();
	while (d != null) {
		var seur = dcKaikki.getNextDocument(d);
		if (!naytetaan[d.getUniversalID()]) {
			d.replaceItemValue("PalautettuPvm", nyt);
			d.replaceItemValue("PalauttajaNimi", nimi);
			d.save(true, false);
			lkm++;
		}
		d.recycle();
		d = seur;
	}
	nyt.recycle();

	return { palautettu: lkm, virhe: null };
}
