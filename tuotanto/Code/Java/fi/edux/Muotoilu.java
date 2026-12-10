package fi.edux;

/**
 * Kysy tuotannolta: muuntaa Clauden vastauksen yksinkertaisen markdownin
 * (lihavointi, listat, taulukot) HTML:ksi. Kaikki teksti escapoidaan ensin,
 * joten vastauksesta ei voi tulla sivulle HTML:aa tai skriptejä.
 */
public class Muotoilu {

	private Muotoilu() {
	}

	public static String html(String md) {
		if (md == null) return "";
		String[] rivit = md.replace("\r", "").split("\n");
		StringBuilder sb = new StringBuilder();
		boolean lista = false, taulukko = false, otsikkorivi = false;
		for (String r : rivit) {
			String t = r.trim();
			boolean on_taulukko = t.startsWith("|") && t.endsWith("|") && t.length() > 1;
			boolean on_lista = t.startsWith("- ") || t.startsWith("* ") || t.matches("^\\d+\\.\\s.*");
			if (taulukko && !on_taulukko) { sb.append("</table>"); taulukko = false; }
			if (lista && !on_lista) { sb.append("</ul>"); lista = false; }
			if (on_taulukko) {
				String sisus = t.substring(1, t.length() - 1);
				if (sisus.matches("^[\\s:\\-|]+$")) continue; // erotinrivi
				if (!taulukko) { sb.append("<table class=\"kt-taulukko\">"); taulukko = true; otsikkorivi = true; }
				sb.append("<tr>");
				for (String solu : sisus.split("\\|", -1)) {
					sb.append(otsikkorivi ? "<th>" : "<td>").append(rivi(solu.trim())).append(otsikkorivi ? "</th>" : "</td>");
				}
				sb.append("</tr>");
				otsikkorivi = false;
			} else if (on_lista) {
				if (!lista) { sb.append("<ul>"); lista = true; }
				String sisalto = t.matches("^\\d+\\.\\s.*") ? t : t.substring(2);
				sb.append("<li>").append(rivi(sisalto)).append("</li>");
			} else if (t.startsWith("#")) {
				sb.append("<p><b>").append(rivi(t.replaceAll("^#+\\s*", ""))).append("</b></p>");
			} else if (t.length() == 0) {
				sb.append("<br/>");
			} else {
				sb.append("<p>").append(rivi(t)).append("</p>");
			}
		}
		if (taulukko) sb.append("</table>");
		if (lista) sb.append("</ul>");
		return sb.toString();
	}

	private static String rivi(String s) {
		String e = escape(s);
		return e.replaceAll("\\*\\*(.+?)\\*\\*", "<b>$1</b>");
	}

	private static String escape(String s) {
		StringBuilder sb = new StringBuilder(s.length());
		for (char c : s.toCharArray()) {
			switch (c) {
			case '<': sb.append("&lt;"); break;
			case '>': sb.append("&gt;"); break;
			case '&': sb.append("&amp;"); break;
			case '"': sb.append("&quot;"); break;
			case '\'': sb.append("&#39;"); break;
			default: sb.append(c);
			}
		}
		return sb.toString();
	}
}
