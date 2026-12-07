package fi.edux;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Vector;

/**
 * Maalauskoneen kuittausagentti.
 * =====================================================================
 * Lukee MySQL:n maalaus_kuitattu-taulusta rivit joiden tila = 'odottaa'
 * ja kuittaa kunkin oven tuotannonohjaukseen maalauslinjalle. Merkitsee
 * kasitellyt rivit tila = 'tehty'.
 *
 * Kutsutaan ajastetusta agentista (esim. minuutin valein).
 *
 * HUOM: Taman on ajauduttava edux/tuotanto.nsf:n kontekstissa, koska
 * Tuotannonohjaus_cacheton.kuittaa_yksi_ovi_viivakoodilla kayttaa
 * getDatabase()-tietokannan TyotbyOviID-nakymaa.
 * =====================================================================
 */
public class Maalaus_kuittaus_agentti {

	// Maalauslinjan tyopiste ja kone (Tuotannonohjaus_cacheton.konelista)
	private static final String TYOPISTE = "C1904AEA353AC2BCC22584D5002F11EA";
	private static final String KONE     = "Maalauslinja statiikka";
	private static final String TYYPPI   = "ovi";



	/**
	 * Aja kuittaukset. Palauttaa lyhyen yhteenvedon (lokia varten).
	 */
	public static String aja() {
		int kasitelty = 0;
		Connection yhteys = null;
		try {
			yhteys = MySQLYhteys.avaa();

			// 1. Luetaan kuittausta odottavat rivit (id + viivakoodi)
			Vector idt = new Vector();
			Vector viivakoodit = new Vector();
			PreparedStatement haku = yhteys.prepareStatement(
					"SELECT id, barcode FROM maalaus_kuitattu WHERE tila = 'odottaa'");
			ResultSet rs = haku.executeQuery();
			while (rs.next()) {
				idt.add(new Integer(rs.getInt("id")));
				viivakoodit.add(rs.getString("barcode"));
			}
			rs.close();
			haku.close();

			if (idt.size() == 0) {
				return "Maalauskuittaus: ei kuitattavia ovia.";
			}

			// 2. Luodaan tuotannonohjaus kerran (raskas alustus - tehdaan
			//    vain jos kuitattavaa on)
			Tuotannonohjaus_cacheton toc = new Tuotannonohjaus_cacheton();

			// 3. Kuitataan jokainen ovi ja merkitaan rivi tehdyksi
			PreparedStatement paivita = yhteys.prepareStatement(
					"UPDATE maalaus_kuitattu SET tila = 'tehty', kasitelty = ? WHERE id = ?");
			for (int i = 0; i < idt.size(); ++i) {
				int id = ((Integer) idt.get(i)).intValue();
				String viivakoodi = (String) viivakoodit.get(i);
				try {
					String viesti = toc.kuittaa_yksi_ovi_viivakoodilla(
							viivakoodi, TYOPISTE, TYYPPI, KONE);
					System.out.println("Maalauskuittaus " + viivakoodi
							+ ": " + viesti);
				} catch (Exception e) {
					// Yhden oven virhe ei saa pysayttaa muita
					e.printStackTrace();
				}
				// Merkitaan rivi kasitellyksi (myos jos kuittaus ei loytanyt
				// tyota, jottei rivi jaa ikuiseen uudelleenyritykseen)
				paivita.setTimestamp(1, new Timestamp(System.currentTimeMillis()));
				paivita.setInt(2, id);
				paivita.execute();
				++kasitelty;
			}
			paivita.close();

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (yhteys != null) {
				try {
					yhteys.close();
				} catch (Exception e) {
					// ohitetaan
				}
			}
		}
		return "Maalauskuittaus: kasitelty " + kasitelty + " ovea.";
	}
}
