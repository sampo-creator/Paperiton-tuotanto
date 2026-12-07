package fi.edux;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.xml.bind.DatatypeConverter;

/**
 * Tallentaa kuvan Dropboxiin palvelimelta käsin, jotta Dropbox-avain
 * ei koskaan päädy selaimeen.
 *
 * Avaimet luetaan Asetus-dokumenteista (ks. Asetukset):
 *   Suositus (Dropboxin nykyinen tapa, avain ei vanhene):
 *     dropbox_app_key, dropbox_app_secret, dropbox_refresh_token
 *   Vaihtoehto (vanha pitkäikäinen token):
 *     dropbox_token
 * Valinnainen: dropbox_kansio (esim. /tyolaput), oletus juurikansio.
 */
public class DropboxTallennus {

	private static String lyhytaikainen_token = null;
	private static long token_vanhenee = 0;

	private DropboxTallennus() {
	}

	/**
	 * Tallentaa canvasin kuvan (canvas.toDataURL("image/png")) Dropboxiin.
	 * Palauttaa tallennetun tiedoston polun Dropboxissa.
	 */
	public static String tallenna_png(String data_url) throws Exception {
		if (data_url == null || data_url.length() == 0) {
			throw new IllegalArgumentException("Kuvaa ei saatu selaimelta.");
		}
		String base64 = data_url;
		int pilkku = base64.indexOf(',');
		if (base64.startsWith("data:") && pilkku > 0) {
			base64 = base64.substring(pilkku + 1);
		}
		byte[] kuva = DatatypeConverter.parseBase64Binary(base64);
		return tallenna(System.currentTimeMillis() + ".png", kuva);
	}

	/** Tallentaa tiedoston Dropboxiin. Palauttaa tiedoston polun Dropboxissa. */
	public static String tallenna(String tiedostonimi, byte[] sisalto) throws Exception {
		String kansio = Asetukset.hae_valinnainen("dropbox_kansio");
		if (kansio == null) kansio = "";
		if (kansio.length() > 0 && !kansio.startsWith("/")) kansio = "/" + kansio;
		if (kansio.endsWith("/")) kansio = kansio.substring(0, kansio.length() - 1);
		String polku = kansio + "/" + tiedostonimi.replace("\"", "").replace("\\", "");

		HttpURLConnection c = (HttpURLConnection) new URL("https://content.dropboxapi.com/2/files/upload").openConnection();
		c.setRequestMethod("POST");
		c.setDoOutput(true);
		c.setConnectTimeout(15000);
		c.setReadTimeout(60000);
		c.setRequestProperty("Authorization", "Bearer " + hae_token());
		c.setRequestProperty("Content-Type", "application/octet-stream");
		c.setRequestProperty("Dropbox-API-Arg", "{\"path\":\"" + ascii_json(polku) + "\",\"mode\":\"add\",\"autorename\":true}");
		OutputStream out = c.getOutputStream();
		try {
			out.write(sisalto);
		} finally {
			out.close();
		}
		String vastaus = lue_vastaus(c);
		String tallennettu = json_kentta(vastaus, "path_display");
		return tallennettu != null ? tallennettu : polku;
	}

	private static synchronized String hae_token() throws Exception {
		String refresh = Asetukset.hae_valinnainen("dropbox_refresh_token");
		if (refresh == null) {
			// Vanha tapa: pitkäikäinen token suoraan asetuksesta.
			return Asetukset.hae("dropbox_token");
		}
		if (lyhytaikainen_token != null && System.currentTimeMillis() < token_vanhenee) {
			return lyhytaikainen_token;
		}
		String body = "grant_type=refresh_token"
				+ "&refresh_token=" + URLEncoder.encode(refresh, "UTF-8")
				+ "&client_id=" + URLEncoder.encode(Asetukset.hae("dropbox_app_key"), "UTF-8")
				+ "&client_secret=" + URLEncoder.encode(Asetukset.hae("dropbox_app_secret"), "UTF-8");

		HttpURLConnection c = (HttpURLConnection) new URL("https://api.dropboxapi.com/oauth2/token").openConnection();
		c.setRequestMethod("POST");
		c.setDoOutput(true);
		c.setConnectTimeout(15000);
		c.setReadTimeout(30000);
		c.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
		OutputStream out = c.getOutputStream();
		try {
			out.write(body.getBytes("UTF-8"));
		} finally {
			out.close();
		}
		String vastaus = lue_vastaus(c);
		String token = json_kentta(vastaus, "access_token");
		if (token == null) {
			throw new IllegalStateException("Dropbox ei palauttanut access_tokenia.");
		}
		long kesto_s = 3600;
		Matcher m = Pattern.compile("\"expires_in\"\\s*:\\s*(\\d+)").matcher(vastaus);
		if (m.find()) kesto_s = Long.parseLong(m.group(1));
		lyhytaikainen_token = token;
		// Haetaan uusi minuuttia ennen vanhenemista.
		token_vanhenee = System.currentTimeMillis() + Math.max(0, kesto_s - 60) * 1000;
		return token;
	}

	private static String lue_vastaus(HttpURLConnection c) throws Exception {
		int koodi = c.getResponseCode();
		InputStream in = koodi >= 400 ? c.getErrorStream() : c.getInputStream();
		String teksti = "";
		if (in != null) {
			try {
				ByteArrayOutputStream b = new ByteArrayOutputStream();
				byte[] puskuri = new byte[8192];
				int n;
				while ((n = in.read(puskuri)) > 0) b.write(puskuri, 0, n);
				teksti = new String(b.toByteArray(), "UTF-8");
			} finally {
				in.close();
			}
		}
		if (koodi >= 400) {
			if (koodi == 401) {
				// Token voi olla vanhentunut tai mitätöity: haetaan seuraavalla kerralla uusi.
				synchronized (DropboxTallennus.class) {
					lyhytaikainen_token = null;
				}
			}
			throw new IllegalStateException("Dropbox vastasi " + koodi + ": " + teksti);
		}
		return teksti;
	}

	/** Hakee yksinkertaisen tekstikentän arvon JSON-vastauksesta. */
	private static String json_kentta(String json, String kentta) {
		Matcher m = Pattern.compile("\"" + Pattern.quote(kentta) + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(json);
		return m.find() ? m.group(1) : null;
	}

	/** Dropbox-API-Arg-otsakkeessa saa olla vain ASCII-merkkejä: muut \\uXXXX-muotoon. */
	private static String ascii_json(String s) {
		StringBuilder b = new StringBuilder();
		for (int i = 0; i < s.length(); i++) {
			char ch = s.charAt(i);
			if (ch == '"' || ch == '\\') {
				b.append('\\').append(ch);
			} else if (ch < 0x20 || ch > 0x7e) {
				b.append(String.format("\\u%04x", Integer.valueOf(ch)));
			} else {
				b.append(ch);
			}
		}
		return b.toString();
	}
}
