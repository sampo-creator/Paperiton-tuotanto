package fi.edux;

import java.util.Locale;

import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfContentByte;

/**
 * Tyolappu.xsp: ker‰‰ Piirto3:n piirtokomennot (sama piirros kuin kokoonpanoluettelon PDF:ss‰)
 * SVG-kuvaksi, jotta mittakuva voidaan n‰ytt‰‰ suoraan tyˆlappusivulla ilman PDF:‰‰ tai AWT:t‰.
 *
 * Toteutettu vain ne PdfContentByte-metodit, joita Piirto3 k‰ytt‰‰: moveTo, lineTo, rectangle, circle,
 * stroke, tekstit (beginText/setFontAndSize/setTextMatrix/showText/endText) ja saveState/restoreState.
 * Kaikki piirretty viiva n‰ytet‰‰n, myˆs ne joita ei ole erikseen "stroke"-attu.
 */
public class SvgCanvas extends PdfContentByte {

	private final StringBuilder polut = new StringBuilder();
	private final StringBuilder laatikot = new StringBuilder();
	private final StringBuilder tekstit = new StringBuilder();
	/** lisavarusteet (ovisilma, ovikello, kirjeluukku) oranssilla, piirretaan paallimmaiseksi */
	private final StringBuilder varusteet = new StringBuilder();
	private StringBuilder polku = new StringBuilder();
	private float fonttikoko = 7f;
	private float ta = 1, tb = 0, te = 0, tf = 0;
	private float min_x = Float.MAX_VALUE, min_y = Float.MAX_VALUE, max_x = -Float.MAX_VALUE, max_y = -Float.MAX_VALUE;

	public SvgCanvas() {
		super(null);
	}

	private static String n(float f) {
		return String.format(Locale.US, "%.1f", f);
	}

	/** PDF:n y kasvaa ylˆsp‰in, SVG:n alasp‰in: k‰‰nnet‰‰n y. */
	private void piste(float x, float y) {
		if(x < min_x) min_x = x;
		if(x > max_x) max_x = x;
		if(y < min_y) min_y = y;
		if(y > max_y) max_y = y;
	}

	public void moveTo(float x, float y) {
		piste(x, y);
		polku.append('M').append(n(x)).append(' ').append(n(-y)).append(' ');
	}

	public void lineTo(float x, float y) {
		piste(x, y);
		polku.append('L').append(n(x)).append(' ').append(n(-y)).append(' ');
	}

	public void rectangle(float x, float y, float w, float h) {
		float x0 = Math.min(x, x + w), y0 = Math.min(y, y + h);
		float aw = Math.abs(w), ah = Math.abs(h);
		piste(x0, y0);
		piste(x0 + aw, y0 + ah);
		laatikot.append("<rect x=\"").append(n(x0)).append("\" y=\"").append(n(-(y0 + ah)))
			.append("\" width=\"").append(n(aw)).append("\" height=\"").append(n(ah)).append("\"/>");
	}

	public void circle(float x, float y, float r) {
		piste(x - r, y - r);
		piste(x + r, y + r);
		polku.append('M').append(n(x + r)).append(' ').append(n(-y))
			.append(" A").append(n(r)).append(' ').append(n(r)).append(" 0 1 0 ").append(n(x - r)).append(' ').append(n(-y))
			.append(" A").append(n(r)).append(' ').append(n(r)).append(" 0 1 0 ").append(n(x + r)).append(' ').append(n(-y)).append(" Z ");
	}

	public void stroke() {
		tyhjenna();
	}

	private void tyhjenna() {
		if(polku.length() > 0){
			polut.append("<path d=\"").append(polku.toString().trim()).append("\"/>");
			polku = new StringBuilder();
		}
	}

	public void saveState() { }
	public void restoreState() { }
	public void beginText() { }
	public void endText() { }

	public void setFontAndSize(BaseFont bf, float size) {
		fonttikoko = size;
	}

	public void setTextMatrix(float a, float b, float c, float d, float x, float y) {
		ta = a; tb = b; te = x; tf = y;
	}

	public void setTextMatrix(float x, float y) {
		ta = 1; tb = 0; te = x; tf = y;
	}

	public void showText(String teksti) {
		if(teksti == null || teksti.length() == 0){
			return;
		}
		double kulma = Math.toDegrees(Math.atan2(tb, ta));
		float pituus = teksti.length() * fonttikoko * 0.55f;
		piste(te, tf);
		if(Math.abs(kulma) > 45){
			piste(te - fonttikoko, tf + pituus);
		}
		else {
			piste(te + pituus, tf + fonttikoko);
		}
		tekstit.append("<text x=\"").append(n(te)).append("\" y=\"").append(n(-tf)).append("\" font-size=\"").append(n(fonttikoko)).append('"');
		if(Math.abs(kulma) > 0.5){
			tekstit.append(" transform=\"rotate(").append(n((float) -kulma)).append(' ').append(n(te)).append(' ').append(n(-tf)).append(")\"");
		}
		tekstit.append('>').append(suojaa(teksti)).append("</text>");
	}

	/** Lisavaruste ympyrana (ovisilma, ovikello), keskipiste x,y ja sade r PDF-koordinaateissa. */
	public void varuste_ympyra(float x, float y, float r, boolean piste_keskelle, String nimi) {
		piste(x - r, y - r);
		piste(x + r, y + r);
		varusteet.append("<circle cx=\"").append(n(x)).append("\" cy=\"").append(n(-y)).append("\" r=\"").append(n(r)).append("\"/>");
		if(piste_keskelle){
			varusteet.append("<circle cx=\"").append(n(x)).append("\" cy=\"").append(n(-y)).append("\" r=\"").append(n(r * 0.35f)).append("\" fill-opacity=\"1\"/>");
		}
		varuste_teksti(x + r + 1.5f, y, nimi);
	}

	/** Lisavaruste suorakaiteena (kirjeluukku), keskipiste x,y PDF-koordinaateissa. */
	public void varuste_laatikko(float x, float y, float w, float h, String nimi) {
		piste(x - w / 2, y - h / 2);
		piste(x + w / 2, y + h / 2);
		varusteet.append("<rect x=\"").append(n(x - w / 2)).append("\" y=\"").append(n(-(y + h / 2)))
			.append("\" width=\"").append(n(w)).append("\" height=\"").append(n(h)).append("\" rx=\"0.8\"/>");
		varuste_teksti(x + w / 2 + 1.5f, y, nimi);
	}

	private void varuste_teksti(float x, float y, String nimi) {
		if(nimi == null || nimi.length() == 0){
			return;
		}
		float koko = 5.5f;
		piste(x, y - koko / 2);
		piste(x + nimi.length() * koko * 0.58f, y + koko / 2);
		varusteet.append("<text x=\"").append(n(x)).append("\" y=\"").append(n(-y + koko * 0.35f))
			.append("\" font-size=\"").append(n(koko)).append("\" stroke=\"#fff\" stroke-width=\"1.6\" paint-order=\"stroke\" fill=\"#e65100\" fill-opacity=\"1\">")
			.append(suojaa(nimi)).append("</text>");
	}

	private static String suojaa(String s) {
		return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
	}

	/** Valmis SVG tai null, jos mit‰‰n ei piirretty. */
	public String getSvg() {
		tyhjenna();
		if(min_x > max_x){
			return null;
		}
		float reuna = 8f;
		float x = min_x - reuna, y = -(max_y + reuna), w = (max_x - min_x) + 2 * reuna, h = (max_y - min_y) + 2 * reuna;
		StringBuilder sb = new StringBuilder();
		sb.append("<svg xmlns=\"http://www.w3.org/2000/svg\" class=\"tl-mittasvg\" viewBox=\"")
			.append(n(x)).append(' ').append(n(y)).append(' ').append(n(w)).append(' ').append(n(h))
			.append("\" preserveAspectRatio=\"xMidYMid meet\" role=\"img\" aria-label=\"Mittakuva\">");
		sb.append("<g fill=\"#1f6fb2\" fill-opacity=\"0.07\" stroke=\"#263238\" stroke-width=\"0.9\" stroke-linejoin=\"round\">").append(laatikot).append("</g>");
		sb.append("<g fill=\"none\" stroke=\"#263238\" stroke-width=\"0.7\" stroke-linecap=\"round\" stroke-linejoin=\"round\">").append(polut).append("</g>");
		sb.append("<g fill=\"#0d47a1\" font-family=\"Arial, Helvetica, sans-serif\" font-weight=\"700\">").append(tekstit).append("</g>");
		if(varusteet.length() > 0){
			sb.append("<g class=\"tl-varusteet\" fill=\"#ff9800\" fill-opacity=\"0.35\" stroke=\"#e65100\" stroke-width=\"0.9\" font-family=\"Arial, Helvetica, sans-serif\" font-weight=\"700\">").append(varusteet).append("</g>");
		}
		sb.append("</svg>");
		return sb.toString();
	}
}
