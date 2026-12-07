package fi.edux;

import java.io.Serializable;
import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.NotesException;
import lotus.domino.Session;

public class Kayttaja implements Serializable {
	private static final long serialVersionUID = 1L;

	private String kieli;
	private String nimi;
	private String valittupiste;
	private String noteid;
	private String naytavalmiit;

	public String getKieli() {
		if ("".equals(kieli) || kieli == null) {
			return "fi";
		}
		return kieli;
	}

	public void setKieli(String kieli) {
		this.kieli = kieli;
	}

	public String getNimi() {
		if (nimi == null) {
			nimi = "";
		}
		return nimi;
	}

	public void setNimi(String nimi) {
		this.nimi = nimi;
	}

	public String getValittupiste() {
		if (valittupiste == null) {
			valittupiste = "";
		}
		return valittupiste;
	}

	public void setValittupiste(String valittupiste) {
		this.valittupiste = valittupiste;
	}

	public Kayttaja() {
		Basics perus = new Basics();
		Database db = perus.getDatabase();
		Session session = perus.getSession();
		try {
			String uname = session.createName(session.getEffectiveUserName()).getCommon();
			setNimi(uname);

			Document kdoc = db.getView("(kayttajahakubyKayttajatunnus)").getDocumentByKey(uname, true);
			if (kdoc != null) {
				setKieli(kdoc.getItemValueString("Kieli"));
				setValittupiste(kdoc.getItemValueString("Valittupiste"));
				setNaytavalmiit(kdoc.getItemValueString("Naytavalmiit"));
				setNoteid(kdoc.getUniversalID());

			}

			Basics.incinerate(kdoc);
		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(db);
	}

	public void Tallenna() {
		Basics perus = new Basics();
		Database db = perus.getDatabase();
		Session session = perus.getSession();
		try {
			Document setdoc = null;
			if (!"".equals(getNoteid())) {
				setdoc = db.getDocumentByUNID(getNoteid());
			} else {
				setdoc = db.createDocument();
				setdoc.replaceItemValue("Form", "Kayttaja");
				String uname = session.createName(session.getEffectiveUserName()).getCommon();
				setdoc.replaceItemValue("Nimi", uname);
				setdoc.computeWithForm(false, false);
			}
			setdoc.replaceItemValue("Valittupiste", getValittupiste());
			setdoc.replaceItemValue("Naytavalmiit", getNaytavalmiit());
			setdoc.replaceItemValue("Kieli", getKieli());
			setdoc.save(false, false);
			setNoteid(setdoc.getUniversalID());

		} catch (NotesException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		Basics.incinerate(db);
	}

	public String getNaytavalmiit() {
		if (naytavalmiit == null) {
			naytavalmiit = "";
		}
		return naytavalmiit;
	}

	public void setNaytavalmiit(String naytavalmiit) {
		this.naytavalmiit = naytavalmiit;
	}

	public String getNoteid() {
		if (noteid == null) {
			noteid = "";
		}
		return noteid;
	}

	public void setNoteid(String noteid) {
		this.noteid = noteid;
	}

}