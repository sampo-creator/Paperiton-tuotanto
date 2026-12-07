package fi.edux;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Vector;

/**
 * Lukee rinnakkain normaalit kuittaukset ("lokit") ja reklamaatiokuittaukset
 * ("lokit_reklamaatio") viikon ajalta. Ei muuta mitaan olemassa olevaa -
 * pelkka lukeva vertailu, jolla nahdaan miten luvut suhtautuvat toisiinsa.
 */
public class Reklamaatiovertailu implements Serializable {
	private static final long serialVersionUID = 1L;

	// Palauttaa taulukon riveina.
	// Ensimmainen rivi on otsikkorivi, viimeinen summarivi.
	// Solu = "kuitattu / reklamaatiot".
	public static List<List<String>> hae_viikkovertailu(
			Tuotannonohjaus_cacheton toc, Date maanantai) {
		List<List<String>> taulukko = new Vector<List<String>>();
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.");
		try {
			// Otsikkorivi
			List<String> otsikot = new Vector<String>();
			otsikot.add("Työpiste (kuitattu / rekl.)");
			Calendar oc = Calendar.getInstance();
			oc.setTime(maanantai);
			String[] paivat = { "Ma", "Ti", "Ke", "To", "Pe", "La", "Su" };
			for (int i = 0; i < 7; ++i) {
				otsikot.add(paivat[i] + " " + sdf.format(oc.getTime()));
				oc.add(Calendar.DATE, 1);
			}
			otsikot.add("Viikko yht.");
			taulukko.add(otsikot);

			double[] norm_summat = new double[7];
			double[] rekl_summat = new double[7];

			for (Tyopiste tp : toc.tyopistelista()) {
				List<String> rivi = new Vector<String>();
				rivi.add(tp.getNimi());
				double norm_yht = 0;
				double rekl_yht = 0;
				Calendar c = Calendar.getInstance();
				c.setTime(maanantai);
				for (int i = 0; i < 7; ++i) {
					double norm = 0;
					double rekl = 0;
					try {
						List<Lokirivi> loki = toc.hae_kuittausloki_date(tp
								.getTyopisteid(), c.getTime());
						for (Lokirivi lr : loki) {
							norm += lr.getKpl();
						}
						// Kasin syotetty maara mukaan samoin kuin
						// hae_mittarit tekee
						norm += toc.getManuaalimaara(tp.getTyopisteid());

						List<Lokirivi> rloki = toc
								.hae_kuittausloki_date_reklamaatio(tp
										.getTyopisteid(), c.getTime());
						for (Lokirivi lr : rloki) {
							rekl += lr.getKpl();
						}
					} catch (Exception e) {
						e.printStackTrace();
					}
					norm_yht += norm;
					rekl_yht += rekl;
					norm_summat[i] += norm;
					rekl_summat[i] += rekl;
					rivi.add((int) norm + " / " + (int) rekl);
					c.add(Calendar.DATE, 1);
				}
				rivi.add((int) norm_yht + " / " + (int) rekl_yht);
				// Naytetaan vain tyopisteet, joilla on viikolla jotain
				if (norm_yht > 0 || rekl_yht > 0) {
					taulukko.add(rivi);
				}
			}

			// Summarivi
			List<String> summa = new Vector<String>();
			summa.add("YHTEENSÄ");
			double norm_viikko = 0;
			double rekl_viikko = 0;
			for (int i = 0; i < 7; ++i) {
				summa.add((int) norm_summat[i] + " / " + (int) rekl_summat[i]);
				norm_viikko += norm_summat[i];
				rekl_viikko += rekl_summat[i];
			}
			summa.add((int) norm_viikko + " / " + (int) rekl_viikko);
			taulukko.add(summa);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return taulukko;
	}
}