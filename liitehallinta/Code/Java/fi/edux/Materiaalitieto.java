package fi.edux;

public class Materiaalitieto {

	private double pituus;
	private double leveys;
	private double paksuus;
	private String materiaali;
	private String tyyppi;
	private String luokka;
	
	public String getLuokka() {
		return luokka;
	}
	public void setLuokka(String luokka) {
		this.luokka = luokka;
	}
	public String getTyyppi() {
		return tyyppi;
	}
	public void setTyyppi(String tyyppi) {
		this.tyyppi = tyyppi;
	}
	public double getPaksuus() {
		return paksuus;
	}
	public void setPaksuus(double paksuus) {
		this.paksuus = paksuus;
	}
	public double getPituus() {
		return pituus;
	}
	public void setPituus(double pituus) {
		this.pituus = pituus;
	}
	public double getLeveys() {
		return leveys;
	}
	public void setLeveys(double leveys) {
		this.leveys = leveys;
	}
	public String getMateriaali() {
		return materiaali;
	}
	public void setMateriaali(String materiaali) {
		this.materiaali = materiaali;
	}
	public Materiaalitieto() {
		super();
		// TODO Auto-generated constructor stub
	}
	
}
