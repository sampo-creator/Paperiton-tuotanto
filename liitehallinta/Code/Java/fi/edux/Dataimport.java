//package fi.edux;
//
//
//import java.io.BufferedReader;
//import java.io.FileReader;
//import java.io.IOException;
//import java.io.InputStream;
//import java.io.InputStreamReader;
//import java.io.Serializable;
//import java.text.DateFormat;
//import java.text.ParseException;
//import java.text.SimpleDateFormat;
//import java.util.Arrays;
//import java.util.Calendar;
//import java.util.Date;
//import java.util.HashMap;
//import java.util.Iterator;
//import java.util.List;
//import java.util.Locale;
//import java.util.Map;
//import java.util.Vector;
//
//import javax.faces.context.FacesContext;
//
//import org.apache.poi.ss.usermodel.Cell;
//import org.apache.poi.ss.usermodel.DataFormatter;
//import org.apache.poi.ss.usermodel.FormulaEvaluator;
//import org.apache.poi.ss.usermodel.Row;
//import org.apache.poi.ss.usermodel.Sheet;
//import org.apache.poi.ss.usermodel.Workbook;
//import org.apache.poi.ss.usermodel.WorkbookFactory;
//
//import com.ibm.xsp.model.domino.wrapped.DominoDocument;
//
//import fi.customer.notesorm.Tietokantaoliovalinta;
//import fi.customer.notesorm.TietokantaluokatTuotannon_ohjaus.DB_Lasirakennetiedot;
//import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
//import fi.sentatel.notesorm.Basics;
//import fi.sentatel.notesorm.Tietokantaolio;
//
//
//import lotus.domino.Database;
//import lotus.domino.Document;
//import lotus.domino.EmbeddedObject;
//import lotus.domino.NotesException;
//import lotus.domino.Session;
//
//public class Dataimport implements Serializable {
//	private static final long serialVersionUID = 1L;
//	
//	private Vector<String> siirtoloki;
//	private String status;
//	
//	@SuppressWarnings({ "unchecked", "deprecation" })
//	public void lasirakenneimport(Document doc) {
//
//		//Merkataan millä rivillä on minkäkin tyyppistä tietoa
//		HashMap<Integer, String> stringMap = new HashMap<Integer, String>();
////		List<Integer> tekstirivit = Arrays.asList(1,2,3);
////		HashMap<Integer, Double> doubleMap = new HashMap<Integer, Double>();
////		List<Integer> doublerivit = Arrays.asList(4,5,6);
////		HashMap<Integer, Date> dateMap = new HashMap<Integer, Date>();
////		List<Integer> daterivit = Arrays.asList(7,8,9);
//
//		int rivinumero = 0;
//		this.getSiirtoloki().clear();
//		
//		Basics b = new Basics();
//		Session session = b.getSession();
//
//		try {
//			DateFormat format = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");
//			DataFormatter formatter = new DataFormatter();
//			String v = (String) session.evaluate("@AttachmentNames", doc).elementAt(0);
//			InputStream is2;
//			EmbeddedObject eo = doc.getAttachment(v);
//			is2 = eo.getInputStream();
//			Workbook wb = WorkbookFactory.create(is2); 
////			FormulaEvaluator evaluator = wb.getCreationHelper().createFormulaEvaluator();
//			wb.setForceFormulaRecalculation(true);
//			is2.close();
//			is2=null;
//			eo.recycle();
//			eo = null;
//			Sheet ws = wb.getSheetAt(0);
////			int firstrownum = ws.getFirstRowNum();
//			
//			int i = 0;
//			while(ws.getRow(i) != null){
//				Row row = ws.getRow(i);
//				++i;
//				if (row!=null) {
//					Tietokantaolio lr = Tietokantaoliovalinta.tietokantaoliovalinta_tuotannon_ohjaus(TIETOKANTALUOKKA.LASIRAKENNETIEDOT);
//					
//					Cell cell = row.getCell(0);
//					String numero = formatter.formatCellValue(cell);
//					lr.getDokumentin_kentat().get("lasielementin_rak_nro").setStringValue(numero);
//					
//					cell = row.getCell(1);
//					lr.getDokumentin_kentat().get("lasielementin_rakenne").setStringValue(cell.getStringCellValue().trim());
//
//					cell = row.getCell(2);
//					lr.getDokumentin_kentat().get("lasityyppi").setStringValue(cell.getStringCellValue().trim());
//					
//					lr.tallenna_kaikki_tiedot();
//				}
//			}
//			
//			
////			for (int i = doublerivit.get(0); i < doublerivit.size(); i++) {
////				Row row = ws.getRow(i);
////				if (row!=null) {
////					Cell cell = row.getCell(1);
////					if(cell != null){
////						doubleMap.put(i, cell.getNumericCellValue());
////					}
////				}
////			}
////			
////			
////			for (int i = daterivit.get(0); i < daterivit.size(); i++) {
////				Row row = ws.getRow(i);
////				if (row!=null) {
////					Cell cell = row.getCell(1);
////					if(cell != null){
////						dateMap.put(i, cell.getDateCellValue());
////					}
////				}
////			}	
//
//			wb.close();
//
//		} catch (Exception e) {
//			this.getSiirtoloki().add("Latauksessa tapahtui virhe rivillä " + rivinumero);	
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}
//	}
//	public Vector<String> getSiirtoloki() {
//		if (siirtoloki==null) {
//			siirtoloki= new Vector<String>();
//		}
//		return siirtoloki;
//	}
//	public void setSiirtoloki(Vector<String> siirtoloki) {
//		this.siirtoloki = siirtoloki;
//	}
//	
//	public String getStatus() {
//		if (status==null) {
//			status="";
//		}
//		return status;
//	}
//
//
//	public void setStatus(String status) {
//		this.status = status;
//	}
//
//	
//}
