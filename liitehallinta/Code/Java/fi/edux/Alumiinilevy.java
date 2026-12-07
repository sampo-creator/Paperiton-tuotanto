package fi.edux;

import java.io.Serializable;

public class Alumiinilevy implements Serializable{
	private static final long serialVersionUID = 1L;
	//
	public static String KARMIN_PYSTYPELTI = "Karmin pystypelti";
	public static String KARMIN_VAAKAPELTI_YLA = "Karmin vaakapelti, yläosa";
	public static String KARMIN_VAAKAPELTI_ALA = "Karmin vaakapelti, alaosa";
	public static String PYSTYPUITEPELTI_LC = "Pystypuitepelti LC";
	public static String UMPIOSAN_PELTI = "Umpiosapelti";
	public static String UMPIOSAN_PELTI_ALIN = "Umpiosan pelti";
	public static String ERISTE = "Eriste";
	public static String RUNGON_PYSTYPELTI = "Rungon pystypelti";
	public static String RUNGON_VAAKAPELTI = "Rungon vaakapelti";
	public static String JAKOPUUN_PELTI = "Jakopuun pelti";
   
	private String tyyppi;
	private double leveys;
	private double korkeus;
	private double kpl;
	
	public double getKpl() {
		return kpl;
	}
	public void setKpl(double kpl) {
		this.kpl = kpl;
	}
	public String getTyyppi() {
		return tyyppi;
	}
	public void setTyyppi(String tyyppi) {
		this.tyyppi = tyyppi;
	}
	public double getLeveys() {
		return leveys;
	}
	public void setLeveys(double leveys) {
		this.leveys = leveys;
	}
	public double getKorkeus() {
		return korkeus;
	}
	public void setKorkeus(double korkeus) {
		this.korkeus = korkeus;
	}
	public Alumiinilevy(String tyyppi, double leveys, double korkeus, double kpl) {
		super();
		
		this.tyyppi = tyyppi;
		this.leveys = leveys;
		this.korkeus = korkeus;
		this.kpl = kpl;
	}
	
}
