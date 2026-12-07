package fi.edux;

import java.io.Serializable;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.Session;
import lotus.domino.View;

import fi.sentatel.notesorm.Basics;

public class NotesTunnustenHallinta implements Serializable {

	private static final long serialVersionUID = 1L;

	public static boolean paivita_notes_salasana(String fullname,String uusi_salasana
			) {
		boolean status = true;
		Basics basics = new Basics();
		Session session = basics.getSession();
		try {
			Database nab = session.getDatabase("", "names.nsf");
			View view1 = nab.getView("($Users)");
			Document userdoc = view1.getDocumentByKey(fullname, true);
			if (userdoc != null) {
				// userdoc.replaceItemValue("httpPassword", uusi_salasana);
				userdoc.replaceItemValue("httpPassword", session
						.hashPassword(uusi_salasana));
				userdoc.computeWithForm(false, false);
				userdoc.save();
				userdoc.recycle();
			} else {
			}
			Basics.incinerate(nab, view1);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return false;
		}
		return status;
	}

	public static boolean luo_notes_tunnus(String fullname, String salasana) {
		boolean status = false;
		Basics basics = new Basics();
		Session session = basics.getSession();
		try {
			Database nab = session.getDatabase("", "names.nsf");
			View view1 = nab.getView("($Users)");

			Document newperson = nab.createDocument();
			// String fullname = henkilo_doc.getItemValueString("Etunimi") + " "
			// + henkilo_doc.getItemValueString("Sukunimi");
			Document userdoc = view1.getDocumentByKey(fullname, true);
			if (userdoc == null) {
				status = true;
				// PERUSTIETOKENTTIEN T‰YTT÷
				newperson.replaceItemValue("shortname", fullname);
				// newperson.replaceItemValue("httpPassword", salasana);
				newperson.replaceItemValue("httpPassword", session
						.hashPassword(salasana));
				newperson.replaceItemValue("form", "Person");
				newperson.replaceItemValue("type", "Person");
				// newperson.replaceItemValue("firstname",
				// henkilo_doc.getItemValueString("Etunimi"));
				newperson.replaceItemValue("lastname", fullname);
				newperson.replaceItemValue("fullname", fullname);
				newperson.replaceItemValue("InternetAddress", "");
				newperson.replaceItemValue("owner", fullname);
				newperson.replaceItemValue("mailsystem", "100");
				newperson.computeWithForm(false, false);
				newperson.save();
			} else {
				userdoc.recycle();
			}
			Basics.incinerate(nab, view1, newperson);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return false;
		}
		return status;
	}
}
