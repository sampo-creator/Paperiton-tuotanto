package fi.edux;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import com.google.gson.Gson;

import fi.edux.Maxtech2.EmployeeList;
import fi.edux.Maxtech2.EndDatetime;
import fi.edux.Maxtech2.Filter;
import fi.edux.Maxtech2.Join;
import fi.edux.Maxtech2.On;
import fi.edux.Maxtech2.ReadPerson;
import fi.edux.Maxtech2.ReadTimeEvent;
import fi.edux.Maxtech2.ReadTimeEvent2;
import fi.edux.Maxtech2.Row2;
import fi.edux.Maxtech2.StartDatetime;
import fi.edux.Maxtech2.Value;
import fi.edux.Maxtech2.Work_task;
import fi.edux.Maxtech2.WorkTaskList;
import fi.edux.Maxtech2.WorkTaskRow;
import fi.edux.ReadPersonResponse.DataObject;

public class Maxtech implements Serializable {

	// Maxtechin API-avain luetaan Asetus-dokumentista (Avain = maxtech_api_key),
	// ei koskaan koodista. Ks. Asetukset.java.
	private static String api_key() {
		try {
			return Asetukset.hae("maxtech_api_key");
		} catch (RuntimeException e) {
			throw e;
		} catch (Exception e) {
			throw new IllegalStateException("Maxtech-avaimen luku epäonnistui: " + e.getMessage(), e);
		}
	}

	// Vuorojen WorkTaskID:t. Paivita nama, kun Maxtechiin lisataan uusia
	// tyotehtavia. Listauksen saa ajettua metodilla listaa_work_taskit().
	// Tunnistamattomat menevat "muu"-koriin (mm. 1731922 Ylityo, 1747721
	// Urakka, 1729210 Toimihenkilot, 1761011 Lomautus).
	private static final List<String> AAMUVUORON_IDT = Arrays.asList(
			"1729654", // 1. Klo 3.40 - 12.00
			"1729216", // 2. Klo 5.40 - 14.00
			"1741924", // 2. Klo 5.40 - 14.00 (Kopio)
			"1729189", // 3. Klo 06.00 - 14.00
			"1729219", // 4. Klo 7.00 - 15.20
			"1741927", // 6.00-14.20
			"1752871", // 5.40-16.00
			"1756816", // 7:40-16:00
			"1732651", // 8:00-16:20
			"1735666", // Ylityot ennen/jalkeen (14.00 - 22.00)
			"1735672", // Ylityot ennen/jalkeen (14.20 - 22.20)
			"1735687", // Ylityot ennen/jalkeen (15.20 - 22.00)
			"1735690" // Ylityot ennen/jalkeen (16.20 - 22.00)
	);

	private static final List<String> ILTAVUORON_IDT = Arrays.asList(
			"1729204", // 6. Klo 14.00 - 22.00
			"1729222", // 7. Klo 14.00 - 22.20
			"1729657", // 8. Klo 17.00 - 22.00
			"1906197", // 2. klo 12.00-20.20
			"1735675", // Ylityot vuoron jalkeen (22.20 - 05.40)
			"1735678", // Ylityot vuoron jalkeen (22.00 - 06.00)
			"1735681", // Ylityot vuoron jalkeen (22.00 - 07.00)
			"1735684" // Ylityot vuoron jalkeen (22.00 - 08.00)
	);

	private static final List<String> YOVUORON_IDT = Arrays.asList(
			"1729207", // 9. Klo 22.00 - 06.00
			"1736488", // Ylityo ennen vuoroa (00:00 - 06:00)
			"1736491", // Ylityo ennen vuoroa (00:00 - 05:40)
			"1736497", // Ylityo ennen vuoroa (00:00 - 07:00)
			"1736500" // Ylityo ennen vuoroa (00:00 - 08:00)
	);

	// Tehtavat, joita ei lasketa mihinkaan koriin (ohitetaan kokonaan)
	private static final List<String> OHITETTAVAT_IDT = Arrays.asList(
			"1734022" // Tyoaika, ei leikkureita
	);

	// Henkilot (Maxtech PersonID), joiden tunteja ei lasketa seurantaan
	// lainkaan, tehtavasta riippumatta. PersonID:t saa ajamalla metodin
	// listaa_henkilot_ryhmittain().
	private static final List<String> OHITETTAVAT_PERSONIDT = Arrays.asList(
			"557224" // Ilkka Katajala - KORVAA OIKEALLA PersonID:lla!
	);

	public static List<String> ReadTimeEvent() {
		Calendar cal1 = Calendar.getInstance();
		cal1.set(Calendar.HOUR_OF_DAY, 21);
		cal1.set(Calendar.MINUTE, 0);
		cal1.set(Calendar.SECOND, 0);
		cal1.add(Calendar.DATE, -8);
		Calendar cal2 = Calendar.getInstance();
		cal2.set(Calendar.HOUR_OF_DAY, 23);
		cal2.set(Calendar.MINUTE, 0);
		cal2.set(Calendar.SECOND, 0);
		cal2.add(Calendar.DATE, -7);
		List<String> lista = ReadTimeEvent3(cal1.getTime(), cal2.getTime());
		Collections.sort(lista);
		return lista;
	}

	public static HashMap<String, Integer> ReadTimeEvent22() {
		Calendar cal1 = Calendar.getInstance();
		cal1.set(Calendar.HOUR_OF_DAY, 21);
		cal1.set(Calendar.MINUTE, 0);
		cal1.set(Calendar.SECOND, 0);
		cal1.add(Calendar.DATE, -5);
		Calendar cal2 = Calendar.getInstance();
		cal2.set(Calendar.HOUR_OF_DAY, 23);
		cal2.set(Calendar.MINUTE, 0);
		cal2.set(Calendar.SECOND, 0);
		cal2.add(Calendar.DATE, -4);
		return ReadTimeEvent(cal1.getTime(), cal2.getTime());
	}

	public List<DataObject> hae_tehtaalla_olevat_nyt() {
		List<DataObject> tyontekijat = new Vector<DataObject>();
		Maxtech2 mt2 = new Maxtech2();
		Gson gson = new Gson();
		ReadPerson rte = mt2.new ReadPerson();
		rte.setPublic_api_key(api_key());
		rte.setAction("is_work_time_running");
		List<String> fieldnames = Arrays.asList(

				"ID", "LastName", "FirstName", "IsWorkTimeRunning", "Active", "DivisionID", "PersonID");
		for (String fieldname : fieldnames) {
			rte.getFields().add(fieldname);
		}
		String json = gson.toJson(rte);
		HttpURLConnection connection = null;
		try {
			// Create connection
			URL url = new URL("https://pro.maxtech.fi/api/v2.1/read/person/");
			connection = (HttpURLConnection) url.openConnection();
			connection.setRequestMethod("GET");
			connection.setRequestProperty("Content-Type", "application/json");
			connection.setUseCaches(false);
			connection.setDoOutput(true);

			// Send request
			DataOutputStream wr = new DataOutputStream(connection.getOutputStream());
			wr.writeBytes(json);
			wr.close();

			// Get Response
			InputStream is = connection.getInputStream();
			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			StringBuilder response = new StringBuilder();
			String line;
			while ((line = rd.readLine()) != null) {
				response.append(line);
			}
			rd.close();

			ReadPersonResponse rter = gson.fromJson(response.toString(), ReadPersonResponse.class);
			for (ReadPersonResponse.DataObject dos : rter.getData().getRows()) {
				if (dos.getActive().equals("trashed")) {
					continue;
				}
				if (dos.getActive().equals("false")) {
					continue;
				}

				tyontekijat.add(dos);
			}

		} catch (Exception e) {
			e.printStackTrace();
			return null;
		} finally {
			if (connection != null) {
				connection.disconnect();
			}
		}

		return tyontekijat;
	}

	public static List<String> ReadTimeEvent3(Date date_alku, Date date_loppu) {
		Maxtech2 mt2 = new Maxtech2();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		String alkupaiva = sdf.format(date_alku);
		String loppupaiva = sdf.format(date_loppu);
		Gson gson = new Gson();
		ReadTimeEvent rte = mt2.new ReadTimeEvent();
		rte.setPublic_api_key(api_key());
		List<String> fieldnames = Arrays.asList("ID", "Type", "StartDatetime", "EndDatetime", "WorkTaskID",
				"WorkShiftStatus", "Elapse", "PersonID", "GroupID");
		for (String fieldname : fieldnames) {
			rte.getFields().add(fieldname);
		}
		Filter sdt = mt2.new Filter();
		sdt.setStartDatetime(new Vector<StartDatetime>());
		sdt.setEndDatetime(new Vector<EndDatetime>());
		StartDatetime sdtt = mt2.new StartDatetime();
		EndDatetime edtt = mt2.new EndDatetime();
		sdtt.getGreater_than_or_equal().add(alkupaiva);
		edtt.getLess_than_or_equal().add(loppupaiva);
		sdt.getStartDatetime().add(sdtt);
		sdt.getEndDatetime().add(edtt);
		rte.getFilters().add(sdt);
		Filter sdt3 = mt2.new Filter();
		rte.getFilters().add(sdt3);
		String json = gson.toJson(rte);
		json = json.replace("startDatetime", "StartDatetime");
		json = json.replace("endDatetime", "EndDatetime");
		HttpURLConnection connection = null;
		List<String> vuoromap = new Vector<String>();
		try {
			// Create connection
			URL url = new URL("https://pro.maxtech.fi/api/v2.1/read/time_event/");
			connection = (HttpURLConnection) url.openConnection();
			connection.setRequestMethod("GET");
			connection.setRequestProperty("Content-Type", "application/json");
			connection.setUseCaches(false);
			connection.setDoOutput(true);

			// Send request
			DataOutputStream wr = new DataOutputStream(connection.getOutputStream());
			wr.writeBytes(json);
			wr.close();

			// Get Response
			InputStream is = connection.getInputStream();
			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			StringBuilder response = new StringBuilder();
			String line;
			while ((line = rd.readLine()) != null) {
				response.append(line);
			}
			rd.close();
			ReadTimeEventResponse rter = gson.fromJson(response.toString(), ReadTimeEventResponse.class);
			HashMap<String, String> toimihenkiloiden_idt = hae_toimihenkilot(false);
			HashMap<String, String> kaikkien_idt = hae_toimihenkilot(true);
			List<String> tallennetut = new Vector<String>();
			double sairaustunnit = 0;
			for (ReadTimeEventResponse.DataObject dos : rter.getData().getRows()) {
				Double elapse = Double.parseDouble(dos.getElapse());
				elapse = elapse / 60 / 60;
				// Sairastunnit vain tuotannon henkilostolta (ei toimihenkilot)
				if (dos.getType().toLowerCase().contains("sick")
						&& !toimihenkiloiden_idt.keySet().contains(dos.getPersonID())) {
					sairaustunnit += elapse;
				}
				if (!tallennetut.contains(dos.getPersonID())
						&& !toimihenkiloiden_idt.keySet().contains(dos.getPersonID())
						&& !"0000-00-00 00:00:00".equals(dos.getEndDatetime()) && elapse > 0
						&& "completed".equals(dos.getWorkShiftStatus()) && "work".equals(dos.getType())) {
					String id = dos.getWorkTaskID();
					String nimi = null;
					if (AAMUVUORON_IDT.contains(id)) {
						nimi = "aamu";
					}
					if (ILTAVUORON_IDT.contains(id)) {
						nimi = "ilta";
					}
					if (YOVUORON_IDT.contains(id)) {
						nimi = "yo";
					}
					if (OHITETTAVAT_IDT.contains(id)) {
						nimi = "OHITETTU";
					}
					if (nimi == null) {
						nimi = "muu";
					}
					String tiedot = dos.getStartDatetime() + " - " + dos.getEndDatetime() + ":"
							+ kaikkien_idt.get(dos.getPersonID()) + " - " + dos.getElapse() + " - "
							+ dos.getWorkShiftStatus() + " - " + dos.getType() + " - " + nimi + " (" + id + ")";
					vuoromap.add(tiedot);
				}
			}
			System.out.println(sairaustunnit);

		} catch (Exception e) {
			e.printStackTrace();
			return null;
		} finally {
			if (connection != null) {
				connection.disconnect();
			}
		}
		return vuoromap;
	}

	public static HashMap<String, Integer> ReadTimeEventUpgraded(Date date_alku, Date date_loppu) {
		double sairaustunnit = 0;
		Maxtech2 mt2 = new Maxtech2();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		String alkupaiva = sdf.format(date_alku);
		String loppupaiva = sdf.format(date_loppu);
		Gson gson = new Gson();
		ReadTimeEvent rte = mt2.new ReadTimeEvent();
		rte.setPublic_api_key(api_key());
		List<String> fieldnames = Arrays.asList("ID", "Type", "StartDatetime", "EndDatetime", "WorkTaskID",
				"WorkShiftStatus", "Elapse", "PersonID", "GroupID");
		for (String fieldname : fieldnames) {
			rte.getFields().add(fieldname);
		}
		Filter sdt = mt2.new Filter();
		sdt.setStartDatetime(new Vector<StartDatetime>());
		sdt.setEndDatetime(new Vector<EndDatetime>());
		StartDatetime sdtt = mt2.new StartDatetime();
		EndDatetime edtt = mt2.new EndDatetime();
		sdtt.getGreater_than_or_equal().add(alkupaiva);
		edtt.getLess_than_or_equal().add(loppupaiva);
		sdt.getStartDatetime().add(sdtt);
		sdt.getEndDatetime().add(edtt);
		sdt.setWorkShiftStatus("completed");
		rte.getFilters().add(sdt);
		String json = gson.toJson(rte);
		json = json.replace("startDatetime", "StartDatetime");
		json = json.replace("endDatetime", "EndDatetime");
		HttpURLConnection connection = null;
		HashMap<String, Double> tuntimap = new HashMap<String, Double>();
		try {
			// Create connection
			URL url = new URL("https://pro.maxtech.fi/api/v2.1/read/time_event/");
			connection = (HttpURLConnection) url.openConnection();
			connection.setRequestMethod("GET");
			connection.setRequestProperty("Content-Type", "application/json");
			connection.setUseCaches(false);
			connection.setDoOutput(true);

			// Send request
			DataOutputStream wr = new DataOutputStream(connection.getOutputStream());
			wr.writeBytes(json);
			wr.close();

			// Get Response
			InputStream is = connection.getInputStream();
			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			StringBuilder response = new StringBuilder();
			String line;
			while ((line = rd.readLine()) != null) {
				response.append(line);
			}
			rd.close();
			ReadTimeEventResponse rter = gson.fromJson(response.toString(), ReadTimeEventResponse.class);
			HashMap<String, String> toimihenkiloiden_idt = hae_toimihenkilot();
			List<String> tallennetut = new Vector<String>();
			for (ReadTimeEventResponse.DataObject dos : rter.getData().getRows()) {
				Double elapse = Double.parseDouble(dos.getElapse());
				elapse = elapse / 60 / 60;
				// Sairastunnit vain tuotannon henkilostolta (ei toimihenkilot)
				if (dos.getType().toLowerCase().contains("sick")
						&& !toimihenkiloiden_idt.keySet().contains(dos.getPersonID())) {
					sairaustunnit += elapse;
				}
				if (!tallennetut.contains(dos.getPersonID())
						&& !toimihenkiloiden_idt.keySet().contains(dos.getPersonID())
						&& !"0000-00-00 00:00:00".equals(dos.getEndDatetime())
						&& "completed".equals(dos.getWorkShiftStatus()) && elapse > 0 && "work".equals(dos.getType())) {
					String id = dos.getWorkTaskID();
					if (OHITETTAVAT_IDT.contains(id)) {
						continue;
					}
					String nimi = null;
					if (AAMUVUORON_IDT.contains(id)) {
						nimi = "aamu";
					}
					if (ILTAVUORON_IDT.contains(id)) {
						nimi = "ilta";
					}
					if (YOVUORON_IDT.contains(id)) {
						nimi = "yo";
					}
					if (nimi == null) {
						nimi = "muu";
					}
					Double tunnit = tuntimap.get(nimi);
					if (tunnit == null) {
						tunnit = 0.0;
					}
					tunnit += elapse;
					tuntimap.put(nimi, tunnit);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		} finally {
			if (connection != null) {
				connection.disconnect();
			}
		}
		HashMap<String, Integer> vuoromap = new HashMap<String, Integer>();
		for (String avain : tuntimap.keySet()) {
			vuoromap.put(avain, (int) Math.round(tuntimap.get(avain)));
		}
		vuoromap.put("sairas", (int) Math.round(sairaustunnit));
		return vuoromap;
	}

	public static HashMap<String, Integer> ReadTimeEvent(Date date_alku, Date date_loppu) {
		double sairaustunnit = 0;
		Maxtech2 mt2 = new Maxtech2();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		String alkupaiva = sdf.format(date_alku);
		String loppupaiva = sdf.format(date_loppu);
		Gson gson = new Gson();
		ReadTimeEvent rte = mt2.new ReadTimeEvent();
		rte.setPublic_api_key(api_key());
		List<String> fieldnames = Arrays.asList("ID", "Type", "StartDatetime", "EndDatetime", "WorkTaskID",
				"WorkShiftStatus", "Elapse", "PersonID", "GroupID");
		for (String fieldname : fieldnames) {
			rte.getFields().add(fieldname);
		}
		Filter sdt = mt2.new Filter();
		sdt.setStartDatetime(new Vector<StartDatetime>());
		sdt.setEndDatetime(new Vector<EndDatetime>());
		StartDatetime sdtt = mt2.new StartDatetime();
		EndDatetime edtt = mt2.new EndDatetime();
		sdtt.getGreater_than_or_equal().add(alkupaiva);
		edtt.getLess_than_or_equal().add(loppupaiva);
		sdt.getStartDatetime().add(sdtt);
		sdt.getEndDatetime().add(edtt);
		sdt.setWorkShiftStatus("completed");
		rte.getFilters().add(sdt);
		String json = gson.toJson(rte);
		json = json.replace("startDatetime", "StartDatetime");
		json = json.replace("endDatetime", "EndDatetime");
		HttpURLConnection connection = null;
		HashMap<String, Double> tuntimap = new HashMap<String, Double>();
		try {
			// Create connection
			URL url = new URL("https://pro.maxtech.fi/api/v2.1/read/time_event/");
			connection = (HttpURLConnection) url.openConnection();
			connection.setRequestMethod("GET");
			connection.setRequestProperty("Content-Type", "application/json");
			connection.setUseCaches(false);
			connection.setDoOutput(true);

			// Send request
			DataOutputStream wr = new DataOutputStream(connection.getOutputStream());
			wr.writeBytes(json);
			wr.close();

			// Get Response
			InputStream is = connection.getInputStream();
			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			StringBuilder response = new StringBuilder();
			String line;
			while ((line = rd.readLine()) != null) {
				response.append(line);
			}
			rd.close();
			ReadTimeEventResponse rter = gson.fromJson(response.toString(), ReadTimeEventResponse.class);
			HashMap<String, String> toimihenkiloiden_idt = hae_toimihenkilot();
			List<String> tallennetut = new Vector<String>();
			for (ReadTimeEventResponse.DataObject dos : rter.getData().getRows()) {
				Double elapse = Double.parseDouble(dos.getElapse());
				elapse = elapse / 60 / 60;
				// Sairastunnit vain tuotannon henkilostolta (ei toimihenkilot)
				if (dos.getType().toLowerCase().contains("sick")
						&& !toimihenkiloiden_idt.keySet().contains(dos.getPersonID())) {
					sairaustunnit += elapse;
				}
				if (!tallennetut.contains(dos.getPersonID())
						&& !toimihenkiloiden_idt.keySet().contains(dos.getPersonID())
						&& !"0000-00-00 00:00:00".equals(dos.getEndDatetime())
						&& "completed".equals(dos.getWorkShiftStatus()) && elapse > 0 && "work".equals(dos.getType())) {
					String id = dos.getWorkTaskID();
					if (OHITETTAVAT_IDT.contains(id)) {
						continue;
					}
					String nimi = null;
					if (AAMUVUORON_IDT.contains(id)) {
						nimi = "aamu";
					}
					if (ILTAVUORON_IDT.contains(id)) {
						nimi = "ilta";
					}
					if (YOVUORON_IDT.contains(id)) {
						nimi = "yo";
					}
					if (nimi == null) {
						nimi = "muu";
					}
					Double tunnit = tuntimap.get(nimi);
					if (tunnit == null) {
						tunnit = 0.0;
					}
					tunnit += elapse;
					tuntimap.put(nimi, tunnit);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		} finally {
			if (connection != null) {
				connection.disconnect();
			}
		}
		HashMap<String, Integer> vuoromap = new HashMap<String, Integer>();
		for (String avain : tuntimap.keySet()) {
			vuoromap.put(avain, (int) Math.round(tuntimap.get(avain)));
		}
		vuoromap.put("sairas", (int) Math.round(sairaustunnit));
		return vuoromap;
	}

	public static HashMap<String, String> hae_toimihenkilot() {
		return hae_toimihenkilot(false);
	}

	public static HashMap<String, String> hae_toimihenkilot(boolean kaikki) {
		Maxtech2 mt2 = new Maxtech2();
		Gson gson = new Gson();
		ReadTimeEvent2 rte = mt2.new ReadTimeEvent2();
		rte.setPublic_api_key(api_key());

		Join join1 = mt2.new Join();
		On on1 = mt2.new On();
		on1.setColumn("person.ID");
		Value val1 = mt2.new Value();
		val1.setColumn("person_in_group.PersonID");
		on1.setValue(val1);
		join1.getOn().add(on1);
		join1.setTable("person_in_group");
		join1.setType("inner");
		rte.getJoins().add(join1);

		Join join2 = mt2.new Join();
		On on2 = mt2.new On();
		on2.setColumn("person_group.ID");
		Value val2 = mt2.new Value();
		val2.setColumn("person_in_group.GroupID");
		on2.setValue(val2);
		join2.getOn().add(on2);
		join2.setTable("person_group");
		join2.setType("inner");
		rte.getJoins().add(join2);

		List<String> fieldnames = Arrays.asList("ID", "FirstName", "LastName", "EmployeeNumber", "Active",
				"person_group.Name");
		for (String fieldname : fieldnames) {
			rte.getFields().add(fieldname);
		}
		String json = gson.toJson(rte);
		json = json.replace("startDatetime", "StartDatetime");
		json = json.replace("endDatetime", "EndDatetime");
		json = json.replace("personGroupName", "person_group.Name");
		HttpURLConnection connection = null;
		HashMap<String, String> toimihenkilot = new HashMap<String, String>();
		StringBuilder response = null;
		try {
			// Create connection
			URL url = new URL("https://pro.maxtech.fi/api/v2.1/read/person/");
			connection = (HttpURLConnection) url.openConnection();
			connection.setRequestMethod("GET");
			connection.setRequestProperty("Content-Type", "application/json");
			connection.setUseCaches(false);
			connection.setDoOutput(true);

			// Send request
			DataOutputStream wr = new DataOutputStream(connection.getOutputStream());
			wr.writeBytes(json);
			wr.close();

			// Get Response
			InputStream is = connection.getInputStream();
			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			response = new StringBuilder();
			String line;
			while ((line = rd.readLine()) != null) {
				response.append(line);
			}
			rd.close();

			EmployeeList rter = gson.fromJson(response.toString(), EmployeeList.class);
			for (Row2 dos : rter.getData().getRows()) {
				String ryhma = dos.getPerson_group();
				if ("Toimihenkilöt".equals(ryhma) || kaikki) {
					toimihenkilot.put(dos.getID(), dos.getFirstName() + " " + dos.getLastName());
				}
			}
			// Henkilokohtaisesti ohitettavat mukaan suodatuslistaan.
			// Ei lisata kaikki-moodissa, koska silloin mappia kaytetaan
			// nimien hakuun eika suodatukseen.
			if (!kaikki) {
				for (String personid : OHITETTAVAT_PERSONIDT) {
					if (!toimihenkilot.containsKey(personid)) {
						toimihenkilot.put(personid, "OHITETTU");
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		} finally {
			if (connection != null) {
				connection.disconnect();
			}
		}
		return toimihenkilot;
	}

	public static List<String> listaa_henkilot_ryhmittain() {
		List<String> tulos = new Vector<String>();
		Maxtech2 mt2 = new Maxtech2();
		Gson gson = new Gson();
		ReadTimeEvent2 rte = mt2.new ReadTimeEvent2();
		rte.setPublic_api_key(api_key());

		Join join1 = mt2.new Join();
		On on1 = mt2.new On();
		on1.setColumn("person.ID");
		Value val1 = mt2.new Value();
		val1.setColumn("person_in_group.PersonID");
		on1.setValue(val1);
		join1.getOn().add(on1);
		join1.setTable("person_in_group");
		join1.setType("inner");
		rte.getJoins().add(join1);

		Join join2 = mt2.new Join();
		On on2 = mt2.new On();
		on2.setColumn("person_group.ID");
		Value val2 = mt2.new Value();
		val2.setColumn("person_in_group.GroupID");
		on2.setValue(val2);
		join2.getOn().add(on2);
		join2.setTable("person_group");
		join2.setType("inner");
		rte.getJoins().add(join2);

		List<String> fieldnames = Arrays.asList("ID", "FirstName", "LastName", "Active", "person_group.Name");
		for (String fieldname : fieldnames) {
			rte.getFields().add(fieldname);
		}
		String json = gson.toJson(rte);
		json = json.replace("personGroupName", "person_group.Name");
		HttpURLConnection connection = null;
		try {
			URL url = new URL("https://pro.maxtech.fi/api/v2.1/read/person/");
			connection = (HttpURLConnection) url.openConnection();
			connection.setRequestMethod("GET");
			connection.setRequestProperty("Content-Type", "application/json");
			connection.setUseCaches(false);
			connection.setDoOutput(true);

			DataOutputStream wr = new DataOutputStream(connection.getOutputStream());
			wr.writeBytes(json);
			wr.close();

			InputStream is = connection.getInputStream();
			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			StringBuilder response = new StringBuilder();
			String line;
			while ((line = rd.readLine()) != null) {
				response.append(line);
			}
			rd.close();

			EmployeeList rter = gson.fromJson(response.toString(), EmployeeList.class);
			for (Row2 dos : rter.getData().getRows()) {
				if ("true".equals(dos.getActive())) {
					String merkinta = "";
					if (OHITETTAVAT_PERSONIDT.contains(dos.getID())) {
						merkinta = " <- OHITETTU SEURANNASTA";
					}
					tulos.add(dos.getPerson_group() + ": " + dos.getFirstName() + " " + dos.getLastName()
							+ " (" + dos.getID() + ")" + merkinta);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			tulos.add("VIRHE: " + e.toString());
		} finally {
			if (connection != null) {
				connection.disconnect();
			}
		}
		Collections.sort(tulos);
		return tulos;
	}

	public static List<String> listaa_work_taskit() {
		List<String> tulos = new Vector<String>();
		Maxtech2 mt2 = new Maxtech2();
		Gson gson = new Gson();
		Work_task rte = mt2.new Work_task();
		rte.setPublic_api_key(api_key());
		rte.getFields().add("ID");
		rte.getFields().add("Name");
		String json = gson.toJson(rte);

		HttpURLConnection connection = null;
		try {
			URL url = new URL("https://pro.maxtech.fi/api/v2.1/read/work_task/");
			connection = (HttpURLConnection) url.openConnection();
			connection.setRequestMethod("GET");
			connection.setRequestProperty("Content-Type", "application/json");
			connection.setUseCaches(false);
			connection.setDoOutput(true);

			DataOutputStream wr = new DataOutputStream(connection.getOutputStream());
			wr.writeBytes(json);
			wr.close();

			InputStream is = connection.getInputStream();
			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			StringBuilder response = new StringBuilder();
			String line;
			while ((line = rd.readLine()) != null) {
				response.append(line);
			}
			rd.close();

			WorkTaskList rter = gson.fromJson(response.toString(), WorkTaskList.class);
			for (WorkTaskRow dos : rter.getData().getRows()) {
				String status = "muu";
				if (OHITETTAVAT_IDT.contains(dos.getID())) {
					status = "OHITETTU - ei lasketa";
				}
				if (AAMUVUORON_IDT.contains(dos.getID())) {
					status = "aamu";
				}
				if (ILTAVUORON_IDT.contains(dos.getID())) {
					status = "ilta";
				}
				if (YOVUORON_IDT.contains(dos.getID())) {
					status = "yo";
				}
				tulos.add(dos.getID() + " = " + dos.getName() + " -> " + status);
			}
		} catch (Exception e) {
			e.printStackTrace();
			tulos.add("VIRHE: " + e.toString());
		} finally {
			if (connection != null) {
				connection.disconnect();
			}
		}
		Collections.sort(tulos);
		return tulos;
	}

	public static HashMap<String, String> hae_work_task_nimet() {
		HashMap<String, String> nimet = new HashMap<String, String>();
		Maxtech2 mt2 = new Maxtech2();
		Gson gson = new Gson();
		Work_task rte = mt2.new Work_task();
		rte.setPublic_api_key(api_key());
		rte.getFields().add("ID");
		rte.getFields().add("Name");
		String json = gson.toJson(rte);

		HttpURLConnection connection = null;
		try {
			URL url = new URL("https://pro.maxtech.fi/api/v2.1/read/work_task/");
			connection = (HttpURLConnection) url.openConnection();
			connection.setRequestMethod("GET");
			connection.setRequestProperty("Content-Type", "application/json");
			connection.setUseCaches(false);
			connection.setDoOutput(true);

			DataOutputStream wr = new DataOutputStream(connection.getOutputStream());
			wr.writeBytes(json);
			wr.close();

			InputStream is = connection.getInputStream();
			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			StringBuilder response = new StringBuilder();
			String line;
			while ((line = rd.readLine()) != null) {
				response.append(line);
			}
			rd.close();

			WorkTaskList rter = gson.fromJson(response.toString(), WorkTaskList.class);
			for (WorkTaskRow dos : rter.getData().getRows()) {
				nimet.put(dos.getID(), dos.getName());
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (connection != null) {
				connection.disconnect();
			}
		}
		return nimet;
	}

	// Erittelee "muu"-korin tunnit tehtavittain ja leimoittain.
	// Samat suodatusehdot kuin ReadTimeEvent-metodissa, joten summa
	// vastaa tunnit2-dokumenttien muu-kenttaa (ennen pyoristysta).
	public static List<String> erittele_muut_tunnit(Date date_alku, Date date_loppu) {
		List<String> tulos = new Vector<String>();
		Maxtech2 mt2 = new Maxtech2();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		String alkupaiva = sdf.format(date_alku);
		String loppupaiva = sdf.format(date_loppu);
		Gson gson = new Gson();
		ReadTimeEvent rte = mt2.new ReadTimeEvent();
		rte.setPublic_api_key(api_key());
		List<String> fieldnames = Arrays.asList("ID", "Type", "StartDatetime", "EndDatetime", "WorkTaskID",
				"WorkShiftStatus", "Elapse", "PersonID", "GroupID");
		for (String fieldname : fieldnames) {
			rte.getFields().add(fieldname);
		}
		Filter sdt = mt2.new Filter();
		sdt.setStartDatetime(new Vector<StartDatetime>());
		sdt.setEndDatetime(new Vector<EndDatetime>());
		StartDatetime sdtt = mt2.new StartDatetime();
		EndDatetime edtt = mt2.new EndDatetime();
		sdtt.getGreater_than_or_equal().add(alkupaiva);
		edtt.getLess_than_or_equal().add(loppupaiva);
		sdt.getStartDatetime().add(sdtt);
		sdt.getEndDatetime().add(edtt);
		sdt.setWorkShiftStatus("completed");
		rte.getFilters().add(sdt);
		String json = gson.toJson(rte);
		json = json.replace("startDatetime", "StartDatetime");
		json = json.replace("endDatetime", "EndDatetime");
		HttpURLConnection connection = null;
		try {
			URL url = new URL("https://pro.maxtech.fi/api/v2.1/read/time_event/");
			connection = (HttpURLConnection) url.openConnection();
			connection.setRequestMethod("GET");
			connection.setRequestProperty("Content-Type", "application/json");
			connection.setUseCaches(false);
			connection.setDoOutput(true);

			DataOutputStream wr = new DataOutputStream(connection.getOutputStream());
			wr.writeBytes(json);
			wr.close();

			InputStream is = connection.getInputStream();
			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			StringBuilder response = new StringBuilder();
			String line;
			while ((line = rd.readLine()) != null) {
				response.append(line);
			}
			rd.close();

			ReadTimeEventResponse rter = gson.fromJson(response.toString(), ReadTimeEventResponse.class);
			HashMap<String, String> toimihenkiloiden_idt = hae_toimihenkilot(false);
			HashMap<String, String> kaikkien_idt = hae_toimihenkilot(true);
			HashMap<String, String> tehtavanimet = hae_work_task_nimet();

			HashMap<String, Double> summat = new HashMap<String, Double>();
			HashMap<String, Integer> leimat = new HashMap<String, Integer>();
			HashMap<String, List<String>> rivit = new HashMap<String, List<String>>();
			java.text.DecimalFormat df = new java.text.DecimalFormat("0.00");

			for (ReadTimeEventResponse.DataObject dos : rter.getData().getRows()) {
				Double elapse = Double.parseDouble(dos.getElapse());
				elapse = elapse / 60 / 60;
				if (!toimihenkiloiden_idt.keySet().contains(dos.getPersonID())
						&& !"0000-00-00 00:00:00".equals(dos.getEndDatetime())
						&& "completed".equals(dos.getWorkShiftStatus()) && elapse > 0 && "work".equals(dos.getType())) {
					String id = dos.getWorkTaskID();
					// Vain "muu"-korin tapahtumat: ei vuorolistoilla, ei ohitettavissa
					if (AAMUVUORON_IDT.contains(id) || ILTAVUORON_IDT.contains(id) || YOVUORON_IDT.contains(id)) {
						continue;
					}
					if (OHITETTAVAT_IDT.contains(id)) {
						continue;
					}
					String tehtava = tehtavanimet.get(id);
					if (tehtava == null) {
						tehtava = "Tuntematon tehtava";
					}
					String avain = tehtava + " (" + id + ")";

					Double summa = summat.get(avain);
					if (summa == null) {
						summa = 0.0;
					}
					summa += elapse;
					summat.put(avain, summa);

					Integer lkm = leimat.get(avain);
					if (lkm == null) {
						lkm = 0;
					}
					lkm += 1;
					leimat.put(avain, lkm);

					List<String> tehtavan_rivit = rivit.get(avain);
					if (tehtavan_rivit == null) {
						tehtavan_rivit = new Vector<String>();
					}
					String henkilo = kaikkien_idt.get(dos.getPersonID());
					if (henkilo == null) {
						henkilo = "PersonID " + dos.getPersonID();
					}
					tehtavan_rivit.add("    " + dos.getStartDatetime() + " - " + dos.getEndDatetime() + " | "
							+ henkilo + " | " + df.format(elapse) + " h");
					rivit.put(avain, tehtavan_rivit);
				}
			}

			List<String> avaimet = new Vector<String>();
			avaimet.addAll(summat.keySet());
			Collections.sort(avaimet);
			double kaikki_yhteensa = 0;
			tulos.add("=== MUUT/YLITYO TUNNIT " + sdf.format(date_alku) + " - " + sdf.format(date_loppu) + " ===");
			for (String avain : avaimet) {
				kaikki_yhteensa += summat.get(avain);
				tulos.add(avain + ": " + df.format(summat.get(avain)) + " h / " + leimat.get(avain) + " leimaa");
			}
			tulos.add("YHTEENSA: " + df.format(kaikki_yhteensa) + " h");
			tulos.add("--- LEIMAT ---");
			for (String avain : avaimet) {
				tulos.add(avain + ":");
				List<String> tehtavan_rivit = rivit.get(avain);
				Collections.sort(tehtavan_rivit);
				tulos.addAll(tehtavan_rivit);
			}
		} catch (Exception e) {
			e.printStackTrace();
			tulos.add("VIRHE: " + e.toString());
		} finally {
			if (connection != null) {
				connection.disconnect();
			}
		}
		return tulos;
	}

	public void call() {
		Maxtech2 mt2 = new Maxtech2();
		Gson gson = new Gson();
		Work_task rte = mt2.new Work_task();
		rte.setPublic_api_key(api_key());
		List<String> fieldnames = Arrays.asList("ID", "Name");
		for (String fieldname : fieldnames) {
			rte.getFields().add(fieldname);
		}
		String json = gson.toJson(rte);
		json = json.replace("name", "Name");
		HttpURLConnection connection = null;
		try {
			// Create connection
			URL url = new URL("https://pro.maxtech.fi/api/v2.1/read/person_group/");
			connection = (HttpURLConnection) url.openConnection();
			connection.setRequestMethod("GET");
			connection.setRequestProperty("Content-Type", "application/json");
			connection.setUseCaches(false);
			connection.setDoOutput(true);

			// Send request
			DataOutputStream wr = new DataOutputStream(connection.getOutputStream());
			wr.writeBytes(json);
			wr.close();

			// Get Response
			InputStream is = connection.getInputStream();
			BufferedReader rd = new BufferedReader(new InputStreamReader(is));
			StringBuilder response = new StringBuilder();
			String line;
			while ((line = rd.readLine()) != null) {
				response.append(line);
			}
			rd.close();
			System.out.println(response.substring(0, response.length()));
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (connection != null) {
				connection.disconnect();
			}
		}
	}
}