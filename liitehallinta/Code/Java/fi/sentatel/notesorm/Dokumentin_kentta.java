package fi.sentatel.notesorm;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Vector;

import fi.sentatel.notesorm.Tietokantaolio.DOKUMENTIN_KENTTATYYPPI;

public class Dokumentin_kentta implements Serializable {
	private static final long serialVersionUID = 1L;
	
	/////////////////////////////
	//MUUTTUJIEN MÄÄRITTELY ALKAA
	/////////////////////////////
	
	//enumerointi
	private Interface_ENUMS enumerointi;
	
	//dokumentin kenttätyyppi
	private DOKUMENTIN_KENTTATYYPPI tyyppi;
	
	//dokumentin tekstikentän arvo
	private String stringValue;

	//dokumentin numerokentän arvo
	private double doubleValue;

	//dokumentin datekentän arvo
	private Date dateValue;
	
	//dokumentin listakentän arvo arraymuodossa
	private String[] arrayValue;
	
	//dokumentin listakentän arvo listamuodossa
	private List<String> listValue;
	
	public Interface_ENUMS getEnumerointi() {
		return enumerointi;
	}
	public void setEnumerointi(Interface_ENUMS enumerointi) {
		this.enumerointi = enumerointi;
	}
	public List<String> getListValue() {
		if(listValue == null){
			listValue = new Vector<String>();
		}
		return listValue;
	}
	public void setListValue(List<String> listValue) {
		this.listValue = listValue;
	}
	public DOKUMENTIN_KENTTATYYPPI getTyyppi() {
		if(tyyppi == null){
			tyyppi = DOKUMENTIN_KENTTATYYPPI.UNDEFINED;
		}
		return tyyppi;
	}
	public String getStringValue() {
		if(stringValue == null){
			stringValue = "";
		}
		return stringValue;
	}
	public double getDoubleValue() {
		return doubleValue;
	}
	public Date getDateValue() {
		return dateValue;
	}
	public String[] getArrayValue() {
		if(arrayValue == null){
			arrayValue = new String[0];
		}
		return arrayValue;
	}
	public void setTyyppi(DOKUMENTIN_KENTTATYYPPI tyyppi) {
		this.tyyppi = tyyppi;
	}
	public void setStringValue(String stringValue) {
		this.stringValue = stringValue;
	}
	public void setDoubleValue(double doubleValue) {
		this.doubleValue = doubleValue;
	}
	public void setDateValue(Date dateValue) {
		this.dateValue = dateValue;
	}
	public void setArrayValue(String[] arrayValue) {
		this.arrayValue = arrayValue;
	}
	
	///////////////////////////////
	//MUUTTUJIEN MÄÄRITTELY PÄÄTTYY
	///////////////////////////////

	///////////////////////////////
	// FUNKTIOIDEN MÄÄRITTELY ALKAA
	///////////////////////////////
	
	//listan sisätö kopioidaan arrayn sisällöksi
	public void copy_list_to_array(){
		//PÄIVITETÄÄN MUUTOKSET ARRAYHYN MYÖS
		String[] arrayValue = new String[this.getListValue().size()];
		for(int i = 0; i < this.getListValue().size(); ++i){
			String formID = this.getListValue().get(i);
			arrayValue[i] = formID;
		}
		this.setArrayValue(arrayValue);
	}
	
	//kopioidaan dokumentin kentät uuteen olioon
	public Dokumentin_kentta kopioi(){
		Dokumentin_kentta kentta = new Dokumentin_kentta(this.getTyyppi());
		kentta.setDateValue(this.getDateValue());
		kentta.setDoubleValue(this.getDoubleValue());
		kentta.setArrayValue(this.getArrayValue());
		kentta.setStringValue(this.getStringValue());
		kentta.setListValue(this.getListValue());
		return kentta;
	}
	
	//tyhjennetään tallennetut arvot
	public void clearData(){
		this.setDateValue(null);
		this.setDoubleValue(0);
		this.setArrayValue(new String[0]);
		this.setStringValue("");
		this.getListValue().clear();
		this.setEnumerointi(null);
	}

	////////////////////////////////////////////
	// FUNKTIOIDEN MÄÄRITTELY PÄÄTTYY
	////////////////////////////////////////////
	
	public Dokumentin_kentta(DOKUMENTIN_KENTTATYYPPI kenttatyyppi) {
		this.setTyyppi(kenttatyyppi);
		// TODO Auto-generated constructor stub
	}
}
