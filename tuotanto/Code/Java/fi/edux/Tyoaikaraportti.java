package fi.edux;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.Session;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;

public class Tyoaikaraportti implements Serializable {
	private static final long serialVersionUID = 1L;

	private List<Kuittaus> kuittaukset;
	private List<Kuittaus> valitut_kuittaukset;
	private List<Kommentti> kommentit;

	private List<String> tyopistevalikko;
	private List<String> tuotantostepvalikko;
	private List<String> kuittaajavalikko;
	HashMap<String, Solutyo> suunnitellut_tyot;

	public HashMap<String, Solutyo> getSuunnitellut_tyot() {
		if (suunnitellut_tyot == null) {
			suunnitellut_tyot = new HashMap<String, Solutyo>();
		}
		return suunnitellut_tyot;
	}

	public void setSuunnitellut_tyot(HashMap<String, Solutyo> suunnitellut_tyot) {
		this.suunnitellut_tyot = suunnitellut_tyot;
	}

	HashMap<String, HashMap<String, String>> tilaukset;
	HashMap<String, HashMap<String, String>> ovet;
	HashMap<String, HashMap<String, String>> tilaussarjat;

	public void tulosta_raportti(
			HashMap<String, Tuotantostep> tuotantostepit_by_id,
			Date aloitusaika, Date lopetusaika, String valittu_tyopiste) {
		Liite_tyoaikaraportti_EXCEL.tulosta(this.getTilaussarjat(),this.getTyopistevalikko(), aloitusaika,
				lopetusaika, valittu_tyopiste, this.hae_kuittaukset(
						aloitusaika, lopetusaika, null, valittu_tyopiste, null,
						null, null), this.getSuunnitellut_tyot(), this
						.getKuittaukset());
	}

	public HashMap<String, HashMap<String, String>> getTilaukset() {
		if (tilaukset == null) {
			tilaukset = new HashMap<String, HashMap<String, String>>();
		}
		return tilaukset;
	}

	public void setTilaukset(HashMap<String, HashMap<String, String>> tilaukset) {
		this.tilaukset = tilaukset;
	}

	public HashMap<String, HashMap<String, String>> getOvet() {
		if (ovet == null) {
			ovet = new HashMap<String, HashMap<String, String>>();
		}
		return ovet;
	}

	public void setOvet(HashMap<String, HashMap<String, String>> ovet) {
		this.ovet = ovet;
	}

	public HashMap<String, HashMap<String, String>> getTilaussarjat() {
		if (tilaussarjat == null) {
			tilaussarjat = new HashMap<String, HashMap<String, String>>();
		}
		return tilaussarjat;
	}

	public void setTilaussarjat(
			HashMap<String, HashMap<String, String>> tilaussarjat) {
		this.tilaussarjat = tilaussarjat;
	}

	public List<String> getKuittaajavalikko() {
		if (kuittaajavalikko == null) {
			kuittaajavalikko = new Vector<String>();
		}
		return kuittaajavalikko;
	}

	public void setKuittaajavalikko(List<String> kuittaajavalikko) {
		this.kuittaajavalikko = kuittaajavalikko;
	}

	public List<String> getTyopistevalikko() {
		if (tyopistevalikko == null) {
			tyopistevalikko = new Vector<String>();
		}
		return tyopistevalikko;
	}

	public void setTyopistevalikko(List<String> tyopistevalikko) {
		this.tyopistevalikko = tyopistevalikko;
	}

	public List<String> getTuotantostepvalikko() {
		if (tuotantostepvalikko == null) {
			tuotantostepvalikko = new Vector<String>();
		}
		return tuotantostepvalikko;
	}

	public void setTuotantostepvalikko(List<String> tuotantostepvalikko) {
		this.tuotantostepvalikko = tuotantostepvalikko;
	}

	public List<Kuittaus> getValitut_kuittaukset() {
		if (valitut_kuittaukset == null) {
			valitut_kuittaukset = new Vector<Kuittaus>();
		}
		return valitut_kuittaukset;
	}

	public void setValitut_kuittaukset(List<Kuittaus> valitut_kuittaukset) {
		this.valitut_kuittaukset = valitut_kuittaukset;
	}

	public List<Kuittaus> getKuittaukset() {
		if (kuittaukset == null) {
			kuittaukset = new Vector<Kuittaus>();
		}
		return kuittaukset;
	}

	public void setKuittaukset(List<Kuittaus> kuittaukset) {
		this.kuittaukset = kuittaukset;
	}

	public List<Kommentti> getKommentit() {
		if (kommentit == null) {
			kommentit = new Vector<Kommentti>();
		}
		return kommentit;
	}

	public void setKommentit(List<Kommentti> kommentit) {
		this.kommentit = kommentit;
	}

	public HashMap<String, Tuotantostep> alusta() {
		HashMap<String, Tuotantostep> tuotantostepit_by_id = new HashMap<String, Tuotantostep>();
		HashMap<String, Kuittaus> kuittauksetByTunniste = new HashMap<String, Kuittaus>();
		try {
			Aikatauluhallinta ath = new Aikatauluhallinta();
			this.getKuittaukset().clear();
			this.getKommentit().clear();
			this.getTuotantostepvalikko().clear();
			this.getTyopistevalikko().clear();

			Basics basics = new Basics();
			if (basics.getDatabase().getFilePath().contains("template")) {
				// alusta_ovien_data2() - funktio hakee vain tilaussarjatiedot
				alusta_ovien_data2();
			} else {
				// alusta_ovien_data() - funktio hakee tilaussarjatiedot sekä
				// tilaus ja ovitiedot
				// alusta_ovien_data();

				// alusta_ovien_data2() - funktio hakee vain tilaussarjatiedot
				alusta_ovien_data2();
			}

			HashMap<String, String> tyopisteet = new HashMap<String, String>();
			HashMap<String, String> tuotantostepit = new HashMap<String, String>();
			HashMap<String, String> kuittaajat = new HashMap<String, String>();

			// Database db = basics.getDatabase();
			Database db = basics.getSession().getDatabase("",
					"edux/tuotanto.nsf");
			View view1 = db.getView("TyotbyOviID");
			View view2 = db.getView("Tyopistehaku");
			View view3 = db.getView("Tuotantostephaku");
			View view4 = db.getView("ReklamaatiotByOviID");
			ViewEntryCollection vec = view1.getAllEntries();
			ViewEntryCollection vec2 = view2.getAllEntries();
			ViewEntryCollection vec3 = view3.getAllEntries();
			ViewEntryCollection vec4 = view4.getAllEntries();

			tuotantostepit_by_id = tuotantostepit(vec3);
			HashMap<String, Tyopiste> tyopisteet_by_id = tyopisteet(vec2);
			double kuittauksia_yht1 = 0;
			double kuittauksia_yht2 = 0;

			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextve = null;
			boolean print1 = true;
			while (ve != null) {
				if (ve.isDocument()) {
					Document doc = ve.getDocument();

					String oviid = doc.getItemValueString("oviid");
					Calendar deadline = Basics
							.KenttatoCalendar(doc, "deadline");
					String tuotantopolkuid = doc
							.getItemValueString("tuotantopolkuid");
					String tuotantosarjaid = doc
					.getItemValueString("tilaussarjaid");

					if (deadline != null && !"".equals(tuotantopolkuid.trim())) {

						HashMap<String, String> ovidata = new HashMap<String, String>();

						if (basics.getDatabase().getFilePath().contains(
								"template") || true) {
							ovidata.put("tilausid", doc
									.getItemValueString("tilausid"));
							ovidata.put("kpl", Integer.toString((int) doc
									.getItemValueDouble("kpl")));
							String nro = doc.getItemValueString("nro");
							String rivi = nro;
							String tilausnumero = nro;
							if (nro.contains("/")) {
								rivi = nro.substring(nro.indexOf("/") + 1, nro
										.length());
								tilausnumero = nro.substring(0, nro
										.indexOf("/"));
							}
							ovidata.put("nro", rivi);
							ovidata.put("tilaussarjaid", tuotantosarjaid);
							this.getOvet().put(oviid, ovidata);

							HashMap<String, String> tilausdata = new HashMap<String, String>();
							tilausdata.put("tilausnumero", tilausnumero);
							this.getTilaukset().put(
									doc.getItemValueString("tilausid"),
									tilausdata);
							


							// Täytetään suunnitellut työt mappiin
							for (String key : tuotantostepit_by_id.keySet()) {
								Tuotantostep ts = tuotantostepit_by_id.get(key);
								if (ts.getTuotantopolkuid().equals(tuotantopolkuid)) {
									Tyopiste tp = tyopisteet_by_id.get(ts
											.getTyopisteid());
									if (tp != null) {
										Date dl = ath.lisaaTyopaivia(deadline
												.getTime(), tp.getAikataulu(), ath);
										Solutyo st = new Solutyo();
										st.setKpl(doc.getItemValueDouble("kpl"));
										st.setDeadline(dl);
										st.setOvinumero(tilausnumero+"/"+rivi);
										st.setTyopisteen_nimi(tp.getNimi());
										st.setTyopisteid(tp.getTyopisteid());
										st.setTuotantosarjaid(tuotantosarjaid);
										st.setOviid(oviid);
										this.getSuunnitellut_tyot().put(
												oviid + ts.getId(), st);
									}
								}
							}
						}

						HashMap<String, String> ovi = this.getOvet().get(oviid);
						SimpleDateFormat sdf = new SimpleDateFormat(
								"dd.MM.yyyy HH:mm");
						String tilausnumero = null;
						String tilaussarja = null;
						String rivi = null;
						if (ovi != null && !"".equals(ovi.get("nro"))) {
							rivi = ovi.get("nro");
							String tilausid = ovi.get("tilausid");
							String tilaussarjaid = ovi.get("tilaussarjaid");
							HashMap<String, String> tilaus = this
									.getTilaukset().get(tilausid);
							if (tilaus != null) {
								tilausnumero = tilaus.get("tilausnumero");

							}
							HashMap<String, String> sarja = this
									.getTilaussarjat().get(tilaussarjaid);
							if (sarja != null) {
								tilaussarja = sarja.get("nimi");
							}

							List<String> kuittaukset = doc
									.getItemValue("kuittaukset");
							if ("" != doc.getItemValueString("kuittaukset")
									&& kuittaukset.size() < 1) {
								kuittaukset = new Vector<String>();
								kuittaukset.add(doc
										.getItemValueString("kuittaukset"));
							}

							List<String> vahvistukset = doc
									.getItemValue("vahvistukset");
							if ("" != doc.getItemValueString("vahvistukset")
									&& vahvistukset.size() < 1) {
								vahvistukset = new Vector<String>();
								vahvistukset.add(doc
										.getItemValueString("vahvistukset"));
							}

							List<String> kommentit = doc
									.getItemValue("kommentit");
							if ("" != doc.getItemValueString("kommentit")
									&& kommentit.size() < 1) {
								kommentit = new Vector<String>();
								kommentit.add(doc
										.getItemValueString("kommentit"));
							}

							kuittauksia_yht1 = kuittauksia_yht1
									+ kuittaukset.size();
							for (String kuittausrivi : kuittaukset) {
								List<String> kuittaus_array = split(
										kuittausrivi, "|");
								if (kuittaus_array.size() > 0) {
									Kuittaus kuittaus = new Kuittaus();
									kuittaus.setKeskeytykset(kommentit);
									kuittaus.setTilausnumero(tilausnumero);
									kuittaus.setTilaussarja(tilaussarja);
									kuittaus.setOvirivi(rivi);
									kuittaus.setKpl(ovi.get("kpl"));
									String tyopisteid = "";
									Tuotantostep step = tuotantostepit_by_id
											.get(kuittaus_array.get(0));
									if (step != null) {
										kuittaus.setTuotantostep(step
												.getOtsikko());
										tuotantostepit.put(step.getOtsikko(),
												step.getOtsikko());
										tyopisteid = step.getTyopisteid();
										Tyopiste kone = tyopisteet_by_id
												.get(step.getTyopisteid());
										if (kone != null) {
											if (deadline != null) {
												Date dl = ath.lisaaTyopaivia(
														deadline.getTime(),
														kone.getAikataulu(),
														ath);
												kuittaus.setVahvistusaika(dl);
											}
											kuittaus.setKone(kone.getNimi());
											kuittaus.setTyopisteid(step
													.getTyopisteid());
											tyopisteet.put(
													step.getTyopisteid(), kone
															.getNimi());
										}
									}
									if (kuittaus_array.size() > 1) {
										kuittaus.setAika_string(kuittaus_array
												.get(1));
										try {
											Date date1 = sdf
													.parse(kuittaus_array
															.get(1));
											kuittaus.setAika(date1);
											kuittaus = this.aseta_vuoro(
													kuittaus, date1);
											Solutyo st = this
													.getSuunnitellut_tyot()
													.get(
															oviid
																	+ kuittaus_array
																			.get(0));
											if (st != null) {
												st.setKuitattu(date1);
												this
														.getSuunnitellut_tyot()
														.put(
																oviid
																		+ kuittaus_array
																				.get(0),
																st);
											}
										} catch (Exception e) {

										}
									}
									if (kuittaus_array.size() > 2) {
										String kuittaaja = kuittaus_array
												.get(2);
										kuittaus.setKuittaaja(kuittaaja);
										kuittaajat.put(kuittaaja, kuittaaja);
									}
									this.getKuittaukset().add(kuittaus);
									if (!"".equals(tyopisteid)) {
										String kuittaustunniste = tilausnumero
												+ "-" + tilaussarja + "-"
												+ rivi + "-" + tyopisteid;
										kuittauksetByTunniste.put(
												kuittaustunniste, kuittaus);
									}
								}
							}

							for (String vahvistusrivi : vahvistukset) {
								List<String> vahvistus_array = split(
										vahvistusrivi, "|");
								if (vahvistus_array.size() > 0) {
									Tuotantostep step = tuotantostepit_by_id
											.get(vahvistus_array.get(0));
									if (step != null) {
										String kuittaustunniste = tilausnumero
												+ "-" + tilaussarja + "-"
												+ rivi + "-"
												+ step.getTyopisteid();
										if (kuittauksetByTunniste
												.get(kuittaustunniste) != null) {
											Kuittaus kuittaus = kuittauksetByTunniste
													.get(kuittaustunniste);
											if (vahvistus_array.size() > 1) {
												kuittaus
														.setVahvistusaika_string(vahvistus_array
																.get(1));
												try {
													Date date1 = sdf
															.parse(vahvistus_array
																	.get(1));
													kuittaus
															.setVahvistusaika(date1);
													Solutyo st = this
															.getSuunnitellut_tyot()
															.get(
																	oviid
																			+ vahvistus_array
																					.get(0));
													if (st != null) {
														st
																.setVahvistettu(date1);
														this
																.getSuunnitellut_tyot()
																.put(
																		oviid
																				+ vahvistus_array
																						.get(0),
																		st);
													}
												} catch (Exception e) {

												}
											}
											kuittauksetByTunniste.put(
													kuittaustunniste, kuittaus);
										}
									}
								}
							}

							// keskeytystieto
							// for (String keskeytysrivi : keskeytykset) {
							// List<String> keskeytys_array =
							// split(keskeytysrivi,
							// "|");
							// if (keskeytys_array.size() > 0) {
							// Tuotantostep step = tuotantostepit_by_id
							// .get(keskeytys_array.get(0));
							// if (step != null) {
							// String kuittaustunniste = tilausnumero
							// + "-" + tilaussarja + "-" + rivi
							// + "-" + step.getTyopisteid();
							// if (kuittauksetByTunniste
							// .get(kuittaustunniste) != null) {
							// Kuittaus kuittaus = kuittauksetByTunniste
							// .get(kuittaustunniste);
							// kuittaus.getKeskeytykset().add(keskeytysrivi);
							// kuittauksetByTunniste.put(kuittaustunniste,
							// kuittaus);
							// }
							// }
							// }
							// }
						}
					}
				}
				nextve = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}
			ViewEntry ve4 = vec4.getFirstEntry();
			ViewEntry nextve4 = null;
			while (ve4 != null) {
				if (ve4.isDocument()) {
					Document doc = ve4.getDocument();
					String oviid = doc.getItemValueString("oviid");

					HashMap<String, String> ovi = this.getOvet().get(oviid);
					SimpleDateFormat sdf = new SimpleDateFormat(
							"dd.MM.yyyy HH:mm");
					String tilausnumero = null;
					String tilaussarja = null;
					String rivi = null;
					if (ovi != null && !"".equals(ovi.get("nro"))) {
						rivi = ovi.get("nro");
						String tilausid = ovi.get("tilausid");
						String tilaussarjaid = ovi.get("tilaussarjaid");
						HashMap<String, String> tilaus = this.getTilaukset()
								.get(tilausid);
						if (tilaus != null) {
							tilausnumero = tilaus.get("tilausnumero");

						}
						HashMap<String, String> sarja = this.getTilaussarjat()
								.get(tilaussarjaid);
						if (sarja != null) {
							tilaussarja = sarja.get("nimi");
						}

						List<String> kuittaukset = doc
								.getItemValue("kuittaukset");
						if ("" != doc.getItemValueString("kuittaukset")
								&& kuittaukset.size() < 1) {
							kuittaukset = new Vector<String>();
							kuittaukset.add(doc
									.getItemValueString("kuittaukset"));
						}
						kuittauksia_yht2 = kuittauksia_yht2
								+ kuittaukset.size();
						for (String kuittausrivi : kuittaukset) {
							List<String> kuittaus_array = split(kuittausrivi,
									"|");
							if (kuittaus_array.size() > 0) {
								Kuittaus kuittaus = new Kuittaus();
								kuittaus.setTilausnumero(tilausnumero);
								kuittaus.setTilaussarja(tilaussarja);
								kuittaus.setOvirivi(rivi);
								kuittaus.setKpl(ovi.get("kpl"));
								Tuotantostep step = tuotantostepit_by_id
										.get(kuittaus_array.get(0));
								if (step != null) {
									kuittaus.setTuotantostep(step.getOtsikko());
									tuotantostepit.put(step.getOtsikko(), step
											.getOtsikko());
									Tyopiste kone = tyopisteet_by_id.get(step
											.getTyopisteid());
									if (kone != null) {
										kuittaus.setKone(kone.getNimi());
										kuittaus.setTyopisteid(kone
												.getTyopisteid());
										tyopisteet.put(step.getTyopisteid(),
												kone.getNimi());
									}
								}
								if (kuittaus_array.size() > 1) {
									kuittaus.setAika_string(kuittaus_array
											.get(1));
									try {
										Date date1 = sdf.parse(kuittaus_array
												.get(1));
										kuittaus.setAika(date1);
										kuittaus = this.aseta_vuoro(kuittaus,
												date1);
									} catch (Exception e) {

									}
								}
								if (kuittaus_array.size() > 2) {
									String kuittaaja = kuittaus_array.get(2);
									kuittaus.setKuittaaja(kuittaaja);
									kuittaajat.put(kuittaaja, kuittaaja);
								}
								kuittaus.setReklamaatio("Kyllä");
								kuittaus.setKuittaaja("- (palautus)");
								this.getKuittaukset().add(kuittaus);
							}
						}
					}
				}
				nextve4 = vec4.getNextEntry(ve4);
				ve4.recycle();
				ve4 = null;
				ve4 = nextve4;
			}

			this.getTuotantostepvalikko().addAll(tuotantostepit.values());
			for (String key : tyopisteet.keySet()) {
				String value = tyopisteet.get(key);
				this.getTyopistevalikko().add(value + "|" + key);
			}
			this.getKuittaajavalikko().addAll(kuittaajat.values());
			Collections.sort(this.getTuotantostepvalikko());
			Collections.sort(this.getTyopistevalikko());
			Collections.sort(this.getKuittaajavalikko());

			Basics.incinerate(vec, vec2, vec3, vec4, view1, view2, view3,
					view4, db);
			Collections.sort(this.getKuittaukset(), new compare_time());
			Collections.sort(this.getKommentit(), new compare_time2());
		} catch (Exception e) {
			e.printStackTrace();
		}

		return tuotantostepit_by_id;
	}

	public static Kuittaus aseta_vuoro(Kuittaus kuittaus, Date date1) {

		if (date1 != null) {
			Calendar cal = Calendar.getInstance();
			cal.setTime(date1);
			int hour = cal.get(Calendar.HOUR_OF_DAY);
			int minute = cal.get(Calendar.MINUTE);
			if (hour >= 6 && hour < 14) {
				kuittaus.setVuoro("Aamu");
			}
			if (hour >= 14 && hour < 22) {
				kuittaus.setVuoro("Ilta");
			}
			if (hour >= 22 || hour < 6) {
				kuittaus.setVuoro("Yö");
			}
		}
		return kuittaus;

	}

	public static String aseta_vuoro2(Solutyo st) {

		Date date1 = st.getKuitattu();
		if (date1 != null) {
			Calendar cal = Calendar.getInstance();
			cal.setTime(date1);
			int hour = cal.get(Calendar.HOUR_OF_DAY);
			int minute = cal.get(Calendar.MINUTE);
			if (hour >= 6 && hour < 14) {
				return "Aamu";
			}
			if (hour >= 14 && hour < 22) {
				return "Ilta";
			}
			if (hour >= 22 || hour < 6) {
				return "Yö";
			}
		}
		return null;

	}

	private HashMap<String, Tuotantostep> tuotantostepit(ViewEntryCollection vec) {
		HashMap<String, Tuotantostep> map = new HashMap<String, Tuotantostep>();
		try {
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextve = null;
			while (ve != null) {
				if (ve.isDocument()) {
					Document doc = ve.getDocument();
					String nimi = doc.getItemValueString("nimi");
					String tyopisteid = doc.getItemValueString("tyopisteid");
					String tuotantostepid = doc
							.getItemValueString("tuotantostepid");
					Tuotantostep step = new Tuotantostep();
					step.setOtsikko(nimi);
					step.setTyopisteid(tyopisteid);
					step.setTuotantopolkuid(doc
							.getItemValueString("tuotantopolkuid"));
					step.setId(tuotantostepid);
					map.put(tuotantostepid, step);
				}
				nextve = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return map;
	}

	private HashMap<String, Tyopiste> tyopisteet(ViewEntryCollection vec) {
		HashMap<String, Tyopiste> map = new HashMap<String, Tyopiste>();
		try {
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextve = null;
			while (ve != null) {
				if (ve.isDocument()) {
					Document doc = ve.getDocument();
					String nimi = doc.getItemValueString("nimi");
					String tyopisteid = doc.getItemValueString("tyopisteid");
					Tyopiste tyopiste = new Tyopiste();
					tyopiste.setNimi(nimi);
					tyopiste.setTyopisteid(tyopisteid);
					tyopiste.setAikataulu(doc.getItemValueInteger("Aikataulu"));
					map.put(tyopisteid, tyopiste);
				}
				nextve = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return map;
	}

	public List<Kuittaus> hae_kuittaukset(Date aloitusaika, Date lopetusaika,
			String valittu_vuoro, String valittu_tyopiste,
			String valittu_tuotantostep, String valittu_tyontekija,
			String hakusana) {
		if (hakusana == null || "".equals(hakusana)) {
			hakusana = "Kaikki";
		}
		if (valittu_tyontekija == null || "".equals(valittu_tyontekija)) {
			valittu_tyontekija = "Kaikki";
		}
		if (valittu_tuotantostep == null || "".equals(valittu_tuotantostep)) {
			valittu_tuotantostep = "Kaikki";
		}
		if (valittu_tyopiste == null || "".equals(valittu_tyopiste)) {
			valittu_tyopiste = "Kaikki";
		}
		if (valittu_vuoro == null || "".equals(valittu_vuoro)) {
			valittu_vuoro = "Kaikki";
		}
		if (aloitusaika == null) {
			Calendar cal = Calendar.getInstance();
			cal.set(Calendar.YEAR, 1990);
			aloitusaika = cal.getTime();
		}
		if (lopetusaika == null) {
			Calendar cal = Calendar.getInstance();
			cal.add(Calendar.YEAR, 1);
			lopetusaika = cal.getTime();
		}
		List<Kuittaus> kuittaukset = new Vector<Kuittaus>();
		for (Kuittaus kuittaus : this.getKuittaukset()) {

			boolean hakusana_loytyy = false;
			if (kuittaus.getTilausnumero() != null) {
				if (kuittaus.getTilausnumero().toLowerCase().trim().contains(
						hakusana.toLowerCase().trim())) {
					hakusana_loytyy = true;
				}
			}
			if (kuittaus.getKone() != null) {
				if (kuittaus.getKone().toLowerCase().trim().contains(
						hakusana.toLowerCase().trim())) {
					hakusana_loytyy = true;
				}
			}
			if (kuittaus.getKuittaaja() != null) {
				if (kuittaus.getKuittaaja().toLowerCase().trim().contains(
						hakusana.toLowerCase().trim())) {
					hakusana_loytyy = true;
				}
			}
			if (kuittaus.getTilaussarja() != null) {
				if (kuittaus.getTilaussarja().toLowerCase().trim().contains(
						hakusana.toLowerCase().trim())) {
					hakusana_loytyy = true;
				}
			}
			if (kuittaus.getTuotantostep() != null) {
				if (kuittaus.getTuotantostep().toLowerCase().trim().contains(
						hakusana.toLowerCase().trim())) {
					hakusana_loytyy = true;
				}
			}
			if (!"Kaikki".equals(hakusana) && !hakusana_loytyy) {
				continue;
			}
			if (kuittaus.getAika() != null) {
				if (!kuittaus.getAika().before(lopetusaika)
						|| !kuittaus.getAika().after(aloitusaika)) {
					continue;
				}
			}
			if (!"Kaikki".equals(valittu_vuoro)
					&& !valittu_vuoro.equals(kuittaus.getVuoro())) {
				continue;
			}
			if (!"Kaikki".equals(valittu_tyopiste)
					&& !valittu_tyopiste.equals(kuittaus.getTyopisteid())) {
				continue;
			}
			if (!"Kaikki".equals(valittu_tuotantostep)
					&& !valittu_tuotantostep.equals(kuittaus.getTuotantostep())) {
				continue;
			}
			if (!"Kaikki".equals(valittu_tyontekija)
					&& !valittu_tyontekija.equals(kuittaus.getKuittaaja())) {
				continue;
			}
			kuittaukset.add(kuittaus);
		}
//		System.out.println("haetutkuittaukset: " + kuittaukset.size());
		this.setValitut_kuittaukset(kuittaukset);
		return kuittaukset;
	}

	public List<Kommentti> hae_kommentit(Date aloitusaika, Date lopetusaika,
			String valittu_vuoro, String valittu_tyontekija, String hakusana) {
		if (hakusana == null || "".equals(hakusana)) {
			hakusana = "Kaikki";
		}
		if (valittu_tyontekija == null || "".equals(valittu_tyontekija)) {
			valittu_tyontekija = "Kaikki työntekijät";
		}
		if (valittu_vuoro == null || "".equals(valittu_vuoro)) {
			valittu_vuoro = "Kaikki vuorot";
		}
		if (aloitusaika == null) {
			Calendar cal = Calendar.getInstance();
			cal.set(Calendar.YEAR, 1990);
			aloitusaika = cal.getTime();
		}
		if (lopetusaika == null) {
			Calendar cal = Calendar.getInstance();
			cal.add(Calendar.YEAR, 1);
			lopetusaika = cal.getTime();
		}
		List<Kommentti> kommentit = new Vector<Kommentti>();
		for (Kommentti kommentti : this.getKommentit()) {
			boolean hakusana_loytyy = false;
			if (kommentti.getTilausnumero().toLowerCase().trim().contains(
					hakusana.toLowerCase().trim())) {
				hakusana_loytyy = true;
			}
			if (kommentti.getSyy().toLowerCase().trim().contains(
					hakusana.toLowerCase().trim())) {
				hakusana_loytyy = true;
			}
			if (kommentti.getKuittaaja().toLowerCase().trim().contains(
					hakusana.toLowerCase().trim())) {
				hakusana_loytyy = true;
			}
			if (kommentti.getTilaussarja().toLowerCase().trim().contains(
					hakusana.toLowerCase().trim())) {
				hakusana_loytyy = true;
			}
			if (!"Kaikki".equals(hakusana) && !hakusana_loytyy) {
				continue;
			}
			if (kommentti.getAika() != null) {
				if (!kommentti.getAika().before(lopetusaika)
						|| !kommentti.getAika().after(aloitusaika)) {
					continue;
				}
			}
			if (!"Kaikki vuorot".equals(valittu_vuoro)
					&& !valittu_vuoro.equals(kommentti.getVuoro())) {
				continue;
			}
			if (!"Kaikki työntekijät".equals(valittu_tyontekija)
					&& !valittu_tyontekija.equals(kommentti.getKuittaaja())) {
				continue;
			}
			kommentit.add(kommentti);
		}
		return kommentit;
	}

	private class compare_time2 implements Comparator<Kommentti> {

		public int compare(Kommentti k1, Kommentti k2) {
			if (k1.getAika() != null && k2.getAika() != null) {
				return k2.getAika().compareTo(k1.getAika());
			} else if (k2.getAika() != null) {
				return 1;
			} else if (k1.getAika() != null) {
				return -1;
			}
			return 0;
		}

	}

	private class compare_time implements Comparator<Kuittaus> {

		public int compare(Kuittaus k1, Kuittaus k2) {
			if (k1.getAika() != null && k2.getAika() != null) {
				return k2.getAika().compareTo(k1.getAika());
			} else if (k2.getAika() != null) {
				return 1;
			} else if (k1.getAika() != null) {
				return -1;
			}
			return 0;
		}

	}

	public static List<String> split(String teksti, String character) {
		List<String> osat = new Vector<String>();
		for (int i = 0; i < 5; i++) {
			if (teksti.indexOf(character) > -1) {
				String osa = teksti.substring(0, teksti.indexOf(character));
				String loppuosa = teksti.substring(
						teksti.indexOf(character) + 1, teksti.length());
				teksti = loppuosa;
				osat.add(osa);
			} else {
				if (teksti.length() > 0) {
					osat.add(teksti);
				}
				break;
			}
		}
		return osat;
	}

	public void alusta_ovien_data() {
		HashMap<String, HashMap<String, String>> tilaukset = new HashMap<String, HashMap<String, String>>();
		HashMap<String, HashMap<String, String>> ovet = new HashMap<String, HashMap<String, String>>();
		HashMap<String, HashMap<String, String>> tilaussarjat = new HashMap<String, HashMap<String, String>>();
		try {
			Basics basics = new Basics();
			Session session = basics.getSession();
			Database db_pronet = session
					.getDatabase("", "Edux/ovihallinta.nsf");
			Database db_liitteet = session.getDatabase("",
					"tuotannon_ohjaus.nsf");

			View view1 = db_pronet.getView("tilaukset_liitehallintaan");
			view1.setAutoUpdate(false);

			View view2 = db_pronet.getView("tilauksenovet");
			view2.setAutoUpdate(false);

			View view3 = db_liitteet.getView("TilaussarjatByTilaussarjaID");
			view3.setAutoUpdate(false);

			ViewEntryCollection vec_tilaussarjat = view3.getAllEntries();
			tilaussarjat = tilaussarjat(vec_tilaussarjat);

			ViewEntryCollection vec_tilaukset = view1.getAllEntries();
			ViewEntryCollection vec_ovet = null;

			ViewEntry ve = vec_tilaukset.getFirstEntry();
			ViewEntry nextve = null;
			List<String> kentat = Arrays.asList("tilausnumero", "merkki");
			while (ve != null) {
				if (ve.isDocument()) {
					Document doc = ve.getDocument();
					String tilausid = doc.getItemValueString("tilausid");
					HashMap<String, HashMap<String, String>> tilauksen_ovet = tilauksen_ovet(
							tilausid, view2, vec_ovet);
					ovet.putAll(tilauksen_ovet);
					HashMap<String, String> kentat_map = new HashMap<String, String>();
					for (String kentta : kentat) {
						String value = doc.getItemValueString(kentta);
						kentat_map.put(kentta, value);
					}
					tilaukset.put(tilausid, kentat_map);
				}
				nextve = vec_tilaukset.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}

			Basics.incinerate(vec_tilaukset);
			Basics.incinerate(vec_ovet);
			Basics.incinerate(vec_tilaussarjat);
			Basics.incinerate(view1, view2, view3, db_pronet, db_liitteet);
		} catch (Exception e) {
			e.printStackTrace();
		}
		this.setTilaussarjat(tilaussarjat);
		this.setOvet(ovet);
		this.setTilaukset(tilaukset);
	}

	public void alusta_ovien_data2() {
		HashMap<String, HashMap<String, String>> tilaussarjat = new HashMap<String, HashMap<String, String>>();
		try {
			Basics basics = new Basics();
			Session session = basics.getSession();
			Database db_liitteet = session.getDatabase("",
					"tuotannon_ohjaus.nsf");

			View view3 = db_liitteet.getView("TilaussarjatByTilaussarjaID");
			view3.setAutoUpdate(false);

			ViewEntryCollection vec_tilaussarjat = view3.getAllEntries();
			tilaussarjat = tilaussarjat(vec_tilaussarjat);

			Basics.incinerate(vec_tilaussarjat);
			Basics.incinerate(view3, db_liitteet);
		} catch (Exception e) {
			e.printStackTrace();
		}
		this.setTilaussarjat(tilaussarjat);
		this.setOvet(ovet);
		this.setTilaukset(tilaukset);
	}

	private static HashMap<String, HashMap<String, String>> tilauksen_ovet(
			String tilausid, View view2, ViewEntryCollection vec) {
		HashMap<String, HashMap<String, String>> ovet = new HashMap<String, HashMap<String, String>>();
		try {
			vec = view2.getAllEntriesByKey(tilausid, true);
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextve = null;
			List<String> kentat = Arrays.asList("tilausid", "tilaussarjaid");
			List<String> kentat2 = Arrays.asList("kpl");
			while (ve != null) {
				if (ve.isDocument()) {
					Document doc = ve.getDocument();
					String oviid = doc.getItemValueString("oviid");
					HashMap<String, String> kentat_map = new HashMap<String, String>();
					int rivi = doc.getItemValueInteger("nro");
					kentat_map.put("nro", Integer.toString(rivi));
					for (String kentta : kentat) {
						String value = doc.getItemValueString(kentta);
						kentat_map.put(kentta, value);
					}
					for (String kentta : kentat2) {
						double value = doc.getItemValueDouble(kentta);
						try {
							kentat_map.put(kentta, Integer
									.toString((int) value));
						} catch (Exception e) {
							// e.printStackTrace();
						}
					}
					ovet.put(oviid, kentat_map);
				}
				nextve = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return ovet;
	}

	private static HashMap<String, HashMap<String, String>> tilaussarjat(
			ViewEntryCollection vec) {
		HashMap<String, HashMap<String, String>> tilaussarjat = new HashMap<String, HashMap<String, String>>();
		try {
			ViewEntry ve = vec.getFirstEntry();
			ViewEntry nextve = null;
			List<String> kentat = Arrays.asList("nimi", "tilaussarjaid");
			while (ve != null) {
				if (ve.isDocument()) {
					Document doc = ve.getDocument();
					String tilaussarjaid = doc.getItemValueString("tilaussarjaid");
					HashMap<String, String> kentat_map = new HashMap<String, String>();
					for (String kentta : kentat) {
						String value = doc.getItemValueString(kentta);
						kentat_map.put(kentta, value);
					}
					tilaussarjat.put(tilaussarjaid, kentat_map);
				}
				nextve = vec.getNextEntry(ve);
				ve.recycle();
				ve = null;
				ve = nextve;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return tilaussarjat;
	}

	// List<String> kommentit = doc
	// .getItemValue("kommentit");
	// if ("" != doc.getItemValueString("kommentit") && kommentit.size() < 1) {
	// kommentit = new Vector<String>();
	// kommentit.add(doc.getItemValueString("kommentit"));
	// }
	// for (String kommenttirivi : kommentit) {
	// Kommentti kommentti = new Kommentti();
	// kommentti.setTilausnumero(tilausnumero);
	// kommentti.setTilaussarja(tilaussarja);
	// kommentti.setOvirivi(rivi);
	// List<String> kommenttirivi_array = split(kommenttirivi,
	// ":");
	// String aika_string = kommenttirivi_array.get(0);
	// // String aika_string = kommenttirivi.substring(0,
	// // kommenttirivi.indexOf(":") + 3);
	// String loppuosa = kommenttirivi_array.get(1);
	// // String loppuosa = kommenttirivi.substring(
	// // kommenttirivi.indexOf(":") + 4,
	// // kommenttirivi.length());
	// kommentti.setAika_string(aika_string);
	// try {
	// Date date1 = sdf.parse(aika_string);
	// kommentti.setAika(date1);
	// this.aseta_vuoro(kommentti, date1);
	// } catch (Exception e) {
	//
	// }
	// List<String> osat = split(loppuosa, ":");
	// if (osat.size() > 1) {
	// String kuittaaja = osat.get(0);
	// kommentti.setKuittaaja(kuittaaja);
	// kuittaajat.put(kuittaaja, kuittaaja);
	// kommentti.setSyy(osat.get(1));
	// } else {
	// kommentti.setSyy(loppuosa);
	// }
	// this.getKommentit().add(kommentti);
	//		
	// }
}
