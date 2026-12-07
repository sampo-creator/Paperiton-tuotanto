package fi.edux;

import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;

public class Era  implements Serializable {
	private static final long serialVersionUID = 1L;
	private String kuvaus;
	private String tyonimi;
	private String numero;
	private String toimitusviikko;
	private String toimitusvuosi;
	private Date toimitusaika;
	private double va;
	private double vatot;
	private double lasikpl;
	private String lasierittely;
	private String tuoteryhma;
	private String profiiliteksti;
	private Date profiilittulossa;
	private Date profiilitvastaanotettu;
	private String lasiteksti;
	private Date lasittulossa;
	private Date lasitvastaanotettu;
	private boolean tuotannossa;
	private HashMap<String, Tuotetiedot> tuotteet;

	public Era() {
		// TODO Auto-generated constructor stub
	}

	public String getKuvaus() {
		if (kuvaus==null) {
			kuvaus="";
		}
		return kuvaus;
	}

	public void setKuvaus(String kuvaus) {
		this.kuvaus = kuvaus;
	}

	public String getTyonimi() {
		if  (tyonimi==null) {
			tyonimi="";
		}
		return tyonimi;
	}

	public void setTyonimi(String tyonimi) {
		this.tyonimi = tyonimi;
	}

	public String getNumero() {
		if (numero==null)  {
			numero="";
		}
		return numero;
	}

	public void setNumero(String numero) {
		this.numero = numero;
	}

	public double getVa() {
		return va;
	}

	public void setVa(double va) {
		this.va = va;
	}

	public String getTuoteryhma() {
		if (tuoteryhma==null) {
			tuoteryhma="";
		}
		return tuoteryhma;
	}

	public void setTuoteryhma(String tuoteryhma) {
		this.tuoteryhma = tuoteryhma;
	}

	public double getLasikpl() {
		return lasikpl;
	}

	public void setLasikpl(double lasikpl) {
		this.lasikpl = lasikpl;
	}

	public String getLasierittely() {
		if (lasierittely==null) {
			lasierittely="";
		}
		return lasierittely;
	}

	public void setLasierittely(String lasierittely) {
		this.lasierittely = lasierittely;
	}

	public String getProfiiliteksti() {
		if (profiiliteksti==null) {
			profiiliteksti="";
		}
		return profiiliteksti;
	}

	public void setProfiiliteksti(String profiiliteksti) {
		this.profiiliteksti = profiiliteksti;
	}

	public Date getProfiilittulossa() {
		return profiilittulossa;
	}

	public void setProfiilittulossa(Date profiilittulossa) {
		this.profiilittulossa = profiilittulossa;
	}

	public Date getProfiilitvastaanotettu() {
		return profiilitvastaanotettu;
	}

	public void setProfiilitvastaanotettu(Date profiilitvastaanotettu) {
		this.profiilitvastaanotettu = profiilitvastaanotettu;
	}

	public double getVatot() {
		return vatot;
	}

	public void setVatot(double vatot) {
		this.vatot = vatot;
	}

	public String getLasiteksti() {
		if (lasiteksti==null) {
			lasiteksti="";
		}
		return lasiteksti;
	}

	public void setLasiteksti(String lasiteksti) {
		this.lasiteksti = lasiteksti;
	}

	public Date getLasittulossa() {
		return lasittulossa;
	}

	public void setLasittulossa(Date lasittulossa) {
		this.lasittulossa = lasittulossa;
	}

	public Date getLasitvastaanotettu() {
		return lasitvastaanotettu;
	}

	public void setLasitvastaanotettu(Date lasitvastaanotettu) {
		this.lasitvastaanotettu = lasitvastaanotettu;
	}

	public String getToimitusviikko() {
		if (toimitusviikko==null){
			toimitusviikko="";
		}
		return toimitusviikko;
	}

	public void setToimitusviikko(String toimitusviikko) {
		this.toimitusviikko = toimitusviikko;
	}

	public String getToimitusvuosi() {
		if (toimitusvuosi==null){
			toimitusvuosi="";
		}
		return toimitusvuosi;
	}

	public void setToimitusvuosi(String toimitusvuosi) {
		this.toimitusvuosi = toimitusvuosi;
	}

	public Date getToimitusaika() {
		return toimitusaika;
	}

	public void setToimitusaika(Date toimitusaika) {
		this.toimitusaika = toimitusaika;
	}

	public boolean isTuotannossa() {
		return tuotannossa;
	}

	public void setTuotannossa(boolean tuotannossa) {
		this.tuotannossa = tuotannossa;
	}

	public HashMap<String, Tuotetiedot> getTuotteet() {
		if (tuotteet==null){
			tuotteet = new HashMap<String,Tuotetiedot>();
		}
		return tuotteet;
	}

	public void setTuotteet(HashMap<String, Tuotetiedot> tuotteet) {
		this.tuotteet = tuotteet;
	}

}
