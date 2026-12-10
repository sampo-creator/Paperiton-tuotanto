package fi.edux;

import java.util.HashMap;
import java.util.Map;

import javax.faces.context.FacesContext;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.DocumentCollection;

/**
 * Ovisilmän, ovikellon ja kirjeluukun vakiomitat tabletin työlapun mittakuvaan (Varustemitat.xsp).
 *
 * Jokainen mitta on omassa Asetus-dokumentissaan: Avain = varuste_<tyyppi>_<kenttä>, Arvo = millimetrit.
 * tyyppi = silma / kello / luukku, kenttä = korkeus (keskikohta oven alareunasta), lukolta (keskikohta
 * lukkopuolen reunasta, tyhjä = keskellä ovea), leveys ja luukun_korkeus (vain kirjeluukku).
 * Oven lisävarusteen omat apumitat menevät vakiomittojen edelle. Mitat luetaan työlappujen luonnissa,
 * joten muutos näkyy vasta kun työlaput luodaan uudelleen.
 */
public class Varustemitat {

	public static final String[] TYYPIT = { "silma", "kello", "luukku" };
	public static final String[] KENTAT = { "korkeus", "lukolta", "leveys", "luukun_korkeus" };
	private static final String FORM_ASETUS = "Asetus";

	private Varustemitat() {
	}

	static String avain(String tyyppi, String kentta) {
		return "varuste_" + tyyppi + "_" + kentta;
	}

	/** Vakiomitta millimetreinä, 0 jos ei asetettu. */
	public static double mitta(String tyyppi, String kentta) {
		try {
			return luku(Asetukset.hae_valinnainen(avain(tyyppi, kentta)));
		}
		catch(Throwable e){
			return 0;
		}
	}

	static double luku(String s) {
		if(s == null){
			return 0;
		}
		s = s.trim().replace(',', '.');
		if("".equals(s)){
			return 0;
		}
		try {
			double d = Double.parseDouble(s);
			return d > 0 && d <= 5000 ? d : -1;
		}
		catch(NumberFormatException e){
			return -1;
		}
	}

	/** Varustemitat.xsp: kaikki mitat tekstinä, avain = tyyppi_kenttä (esim. silma_korkeus). */
	public static HashMap<String, String> arvot() {
		HashMap<String, String> arvot = new HashMap<String, String>();
		for(String t : TYYPIT){
			for(String k : KENTAT){
				double d = mitta(t, k);
				arvot.put(t + "_" + k, d > 0 ? Formatointi.format1(d) : "");
			}
		}
		return arvot;
	}

	/** Varustemitat.xsp: tallentaa mitat Asetus-dokumentteihin. Palauttaa viestin käyttäjälle. */
	public static String tallenna(Map<String, Object> arvot) {
		if(arvot == null){
			return "Ei tallennettavaa.";
		}
		StringBuilder virheet = new StringBuilder();
		for(String t : TYYPIT){
			for(String k : KENTAT){
				Object o = arvot.get(t + "_" + k);
				if(luku(o == null ? "" : o.toString()) < 0){
					if(virheet.length() > 0){
						virheet.append(", ");
					}
					virheet.append(nimi(t)).append(" / ").append(k.replace('_', ' '));
				}
			}
		}
		if(virheet.length() > 0){
			return "Tarkista mitat (millimetreinä 1-5000, tyhjä = ei käytössä): " + virheet;
		}
		try {
			FacesContext ctx = FacesContext.getCurrentInstance();
			Database db = (Database) ctx.getApplication().getVariableResolver().resolveVariable(ctx, "database");
			for(String t : TYYPIT){
				for(String k : KENTAT){
					Object o = arvot.get(t + "_" + k);
					double d = luku(o == null ? "" : o.toString());
					tallenna_asetus(db, avain(t, k), d > 0 ? Formatointi.format1(d) : "");
				}
			}
			Asetukset.tyhjenna_valimuisti();
			return "Tallennettu. Luo työlaput uudelleen, niin uudet mitat näkyvät mittakuvassa.";
		}
		catch(Exception e){
			return "Tallennus ei onnistunut: " + e.getMessage();
		}
	}

	public static String nimi(String tyyppi) {
		if("silma".equals(tyyppi)) return "Ovisilmä";
		if("kello".equals(tyyppi)) return "Ovikello";
		if("luukku".equals(tyyppi)) return "Kirjeluukku";
		return tyyppi;
	}

	private static void tallenna_asetus(Database db, String avain, String arvo) throws Exception {
		DocumentCollection dc = db.search("@LowerCase(@Trim(@Text(Avain))) = \"" + avain + "\"");
		try {
			Document doc = dc.getFirstDocument();
			if(doc == null){
				if("".equals(arvo)){
					return;
				}
				doc = db.createDocument();
				doc.replaceItemValue("Form", FORM_ASETUS);
				doc.replaceItemValue("Avain", avain);
				doc.replaceItemValue("AsetusID", doc.getUniversalID());
			}
			else if(arvo.equals(doc.getItemValueString("Arvo"))){
				Tyolappu.kierrata(doc);
				return;
			}
			doc.replaceItemValue("Arvo", arvo);
			doc.save(true, false);
			Tyolappu.kierrata(doc);
		}
		finally {
			Tyolappu.kierrata(dc);
		}
	}
}
