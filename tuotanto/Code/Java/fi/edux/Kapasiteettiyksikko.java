package fi.edux;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import lotus.domino.Document;
import lotus.domino.NotesException;
import lotus.domino.Session;

public class Kapasiteettiyksikko implements Serializable {
	private static final long serialVersionUID = 1L;
	private double kapasiteetti;
	// Norjan kiintio kokonaiskapasiteetista (0 = ei kiintiota). Suomen osuus = kapasiteetti - kapasiteettiNorja.
	private double kapasiteettiNorja;
	// Ladatut arvot, joihin verrataan tallennettaessa: vain muuttuneet viikot kirjoitetaan kantaan
	private double ladattuKapasiteetti;
	private double ladattuKapasiteettiNorja;
	private String id;
	private String luokka;
	private Date pvm;

	public Kapasiteettiyksikko() {
		// TODO Auto-generated constructor stub
	}

	public double getKapasiteetti() {
		return kapasiteetti;
	}

	// Kutsutaan kun arvot on luettu kannasta (tai yksikko on uusi): nollaa muutostilan
	public void merkitseLadatuksi() {
		ladattuKapasiteetti = kapasiteetti;
		ladattuKapasiteettiNorja = kapasiteettiNorja;
	}

	public boolean isMuuttunut() {
		return kapasiteetti != ladattuKapasiteetti || kapasiteettiNorja != ladattuKapasiteettiNorja;
	}

	// Tallentaa vain jos arvot ovat muuttuneet latauksen jalkeen. Palauttaa true jos kirjoitettiin.
	public boolean TallennaJosMuuttunut() {
		if (!isMuuttunut()) {
			return false;
		}
		Tallenna();
		return true;
	}

	public void Tallenna() {
		Basics perus = new Basics();
		
		Document thisdoc = null;
		
			try {
				if (!"".equals(getId())){
					thisdoc = perus.getDatabase().getDocumentByUNID(getId());
				} else {
					thisdoc = perus.getDatabase().createDocument();
					thisdoc.replaceItemValue("Form", "Kapasiteetti");
				}
				if (getPvm()!=null){
					Session session = perus.getSession();
					thisdoc.replaceItemValue("Pvm", session.createDateTime(getPvm()));
					SimpleDateFormat sdf = new SimpleDateFormat("yyyy/ww");
					thisdoc.replaceItemValue("Vko", sdf.format(getPvm()));
				}
				// Norjan kiintio ei voi ylittaa kokonaiskapasiteettia
				if (kapasiteettiNorja < 0) {
					kapasiteettiNorja = 0;
				}
				if (kapasiteettiNorja > kapasiteetti) {
					kapasiteettiNorja = kapasiteetti;
				}
				thisdoc.replaceItemValue("Kapasiteetti", getKapasiteetti());
				thisdoc.replaceItemValue("KapasiteettiNorja", getKapasiteettiNorja());
				thisdoc.replaceItemValue("Luokka", getLuokka());
				thisdoc.save(false,false);
				setId(thisdoc.getUniversalID());
				Basics.incinerate(thisdoc);
				merkitseLadatuksi();
			} catch (NotesException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		
	}

	public void setKapasiteetti(double kapasiteetti) {
		this.kapasiteetti = kapasiteetti;
	}

	public double getKapasiteettiNorja() {
		return kapasiteettiNorja;
	}

	public void setKapasiteettiNorja(double kapasiteettiNorja) {
		this.kapasiteettiNorja = kapasiteettiNorja;
	}

	public String getId() {
		if (id==null){
			id="";
		}
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getLuokka() {
		if (luokka==null){
			luokka="";
		}
		return luokka;
	}

	public void setLuokka(String luokka) {
		this.luokka = luokka;
	}

	public Date getPvm() {
		return pvm;
	}

	public void setPvm(Date pvm) {
		this.pvm = pvm;
	}
	

}