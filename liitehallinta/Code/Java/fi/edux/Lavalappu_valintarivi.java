package fi.edux;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Yksi ovirivi lavalapun littera-valintasivulla (Lavalappu_valinta.xsp).
 * Pidetään viewScopessa, joten Serializable.
 */
public class Lavalappu_valintarivi implements Serializable {
	private static final long serialVersionUID = 1L;

	private String oviid = "";
	private String tilausnumero = "";
	private String rivi = "";
	private String tuote = "";
	private String mitat = "";
	private int kpl_lavalla = 0;
	private int kpl_tilattu = 0;
	/** Kaikki rivin litterat Littera-kentästä pilkulla eroteltuna */
	private List<String> litterat = new ArrayList<String>();
	/** Litterat, jotka on jo kirjattu tämän rivin MUILLE lavoille */
	private List<String> muilla_lavoilla = new ArrayList<String>();
	/** Tälle lavalle valitut (checkBoxGroup sitoo tähän) */
	private String[] valitut = new String[0];

	public String getOviid() { return oviid; }
	public void setOviid(String oviid) { this.oviid = oviid; }

	public String getTilausnumero() { return tilausnumero; }
	public void setTilausnumero(String tilausnumero) { this.tilausnumero = tilausnumero; }

	public String getRivi() { return rivi; }
	public void setRivi(String rivi) { this.rivi = rivi; }

	public String getTuote() { return tuote; }
	public void setTuote(String tuote) { this.tuote = tuote; }

	public String getMitat() { return mitat; }
	public void setMitat(String mitat) { this.mitat = mitat; }

	public int getKpl_lavalla() { return kpl_lavalla; }
	public void setKpl_lavalla(int kpl_lavalla) { this.kpl_lavalla = kpl_lavalla; }

	public int getKpl_tilattu() { return kpl_tilattu; }
	public void setKpl_tilattu(int kpl_tilattu) { this.kpl_tilattu = kpl_tilattu; }

	public List<String> getLitterat() { return litterat; }
	public void setLitterat(List<String> litterat) { this.litterat = litterat; }

	public List<String> getMuilla_lavoilla() { return muilla_lavoilla; }
	public void setMuilla_lavoilla(List<String> muilla_lavoilla) { this.muilla_lavoilla = muilla_lavoilla; }

	public String[] getValitut() { return valitut; }
	public void setValitut(String[] valitut) {
		this.valitut = (valitut == null) ? new String[0] : valitut;
	}

	/** Näyttöteksti valintasivulle: "Muilla lavoilla: A3, A4" */
	public String getMuilla_lavoilla_teksti() {
		if (muilla_lavoilla == null || muilla_lavoilla.isEmpty()) {
			return "";
		}
		StringBuilder sb = new StringBuilder("Muilla lavoilla: ");
		for (int i = 0; i < muilla_lavoilla.size(); i++) {
			if (i > 0) sb.append(", ");
			sb.append(muilla_lavoilla.get(i));
		}
		return sb.toString();
	}

	public boolean isOnLitteroita() {
		return litterat != null && !litterat.isEmpty();
	}
}