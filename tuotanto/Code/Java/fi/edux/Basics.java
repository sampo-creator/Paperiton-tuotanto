package fi.edux;

import lotus.domino.Base;
import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.NotesException;
import lotus.domino.Session;
import lotus.domino.View;
import lotus.domino.ViewEntry;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
 
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.servlet.ServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.ibm.xsp.component.UIViewRootEx2;
import com.ibm.xsp.designer.context.XSPContext;
import com.ibm.xsp.model.domino.DominoUtils;

public class Basics {
		
	private Session session;
	 private Database database;
	  
	 private XSPContext context;
	 private FacesContext facesContext;
	 private ExternalContext externalContext;
	  
	 private Map<String,Object> requestScope;
	 
	 private Map<String,Object> header;
	 private Map<String,Object> headerValues;
	 private Map<String,Object> sessionScope;
	 private Map<String,Object> applicationScope;
	 private Map<String,Object> viewScope;
	 private Map<String,Object> initParam;
	 private Map<String,Object> param;
	 private Map<String,Object> paramValues;
	 private Map<String,Object> cookie;  
	 
	 private ServletRequest request;
	 private HttpServletResponse response;
	  
	 private UIViewRootEx2 view;
	 
	 protected Session getSession() {
	  if(session == null){
	   session = DominoUtils.getCurrentSession();
	  }
	  return session;
	 }
	 
	 protected Database getDatabase(){
	  if(database == null){
	   database = DominoUtils.getCurrentDatabase();
	  }
	  return database;
	 }
	 
	 @SuppressWarnings("unchecked")
	 protected Map<String, Object> getInitParam(){
	  if(initParam == null){
	   initParam = getExternalContext().getInitParameterMap();
	  }
	  return initParam;
	 }
	  
	 @SuppressWarnings("unchecked")
	 protected Map<String, Object> getParam(){
	  if(param == null){
	   param = getExternalContext().getRequestParameterMap();
	  }
	  return param;
	 }
	  
	 @SuppressWarnings("unchecked")
	 protected Map<String, Object> getParamValues(){
	  if(paramValues == null){
	   paramValues = getExternalContext().getRequestParameterValuesMap();
	  }
	  return paramValues;
	 }
	 
	 @SuppressWarnings("unchecked")
	 protected Map<String, Object> getCookie(){
	  if(cookie == null){
	   cookie = getExternalContext().getRequestCookieMap();
	  }
	  return cookie;
	 }
	 
	 @SuppressWarnings("unchecked")
	 protected Map<String, Object> getSessionScope(){
	  if(sessionScope == null){
	   sessionScope = getExternalContext().getSessionMap();
	  }
	  return sessionScope;
	 }
	  
	 @SuppressWarnings("unchecked")
	 protected Map<String, Object> getApplicationScope(){
	  if(applicationScope == null){
	   applicationScope = getExternalContext().getApplicationMap();
	  }
	  return applicationScope;
	 }
	 
	 @SuppressWarnings("unchecked")
	 protected Map<String, Object> getViewScope(){
	  if(viewScope == null){
	   viewScope = getFacesContext().getViewRoot().getViewMap();
	  }
	  return viewScope;
	 }
	 
	 protected UIViewRootEx2 getView(){
	  if(view == null){
	   view = (UIViewRootEx2)facesContext.getViewRoot();
	  }
	  return view;
	 }
	 
	 @SuppressWarnings("unchecked")
	 protected Map<String, Object> getHeader(){
	  if(header == null){
	   header = getExternalContext().getRequestHeaderMap();
	  }
	  return header;
	 }
	 
	 @SuppressWarnings("unchecked")
	 protected Map<String, Object> getHeaderValues(){
	  if(headerValues == null){
	   headerValues = getExternalContext().getRequestHeaderValuesMap();
	  }
	  return headerValues;
	 }
	  
	 protected XSPContext getContext(){
	  if(context == null){
	   context = XSPContext.getXSPContext(getFacesContext());
	  }
	  return context;
	 }
	 
	 protected FacesContext getFacesContext(){
	  if(facesContext == null){
	   facesContext = FacesContext.getCurrentInstance();
	  }
	  return facesContext;
	 }
	  
	 protected ExternalContext getExternalContext(){
	  if(externalContext == null){
	   externalContext = getFacesContext().getExternalContext();
	  }
	  return externalContext;
	 }
	  
	 @SuppressWarnings("unchecked")
	 protected Map<String,Object> getRequestScope(){
	  if(requestScope == null){
	   requestScope = getExternalContext().getRequestMap();
	  }
	  return requestScope;
	 }
	  
	 protected ServletRequest getRequest(){
	  if(request == null){
	   request = (ServletRequest) getExternalContext().getRequest();
	  }
	  return request;
	 }
	 
	 protected HttpServletResponse getResponse(){
	  if(response == null){
	   response = (HttpServletResponse) getExternalContext().getResponse();
	  }
	  return response;
	 }
		 		 
	 protected static void incinerate(Object... dominoObjects) {
		    for (Object dominoObject : dominoObjects) {
		        if (null != dominoObject) {
		            if (dominoObject instanceof Base) {
		                try {
		                    ((Base)dominoObject).recycle();
		                } catch (NotesException recycleSucks) {
		                    // optionally log exception
		                }
		            }
		        }
		    }
		}
	 public static String kaannos(String soluid) {
			String ret =soluid;
			if ("67446E32100319ACC22580BB0046701E".equals(soluid)) {
				return "Best hall vakio-ovet";
			}
			
			if ("36906A7C4745BBF3C22580BB00468A40".equals(soluid)) {
				return "EDUX POA";
			}
			
			if ("A947ED236DA29894C225813F001C0343".equals(soluid)) {
				return "EDUX POA erikoisv‰rit";
			}
			
			if ("43089599428D6EAEC22580BB0046B9F8".equals(soluid)) {
				return "Terassirunkoprofiilit";
			}
			
			if ("922B749BC7F0964CC225813F001BECA4".equals(soluid)) {
				return "Terassirunkoprofiili erikoisv‰ri";
			}
			
			if ("4516FFBE146E682DC22580BB00469667".equals(soluid)) {
				return "Alutec 5";
			}
			
			if ("130A0362B8B3F39EC225813F001B812E".equals(soluid)) {
				return "Alutec 5 Projektikohteet";
			}
			
			if ("CAA7F1AFE36E9C50C2258273003FE6EA".equals(soluid)) {
				return "Alutec 7 Projektikohteet";
			}
			
			if ("8733A0AF5F479E50C22580B9002BF53C".equals(soluid)) {
				return "Kaiteet, s‰leikˆt, helppo";
			}
			
			if ("581B5A26B2E0BE15C225813F001BAFD8".equals(soluid)) {
				return "Kaiteet, s‰leikˆt, normaali";
			}
			
			if ("C99596211B9C5D6AC22580BB0046C205".equals(soluid)) {
				return "Oviprojektit asennettuna";
			}
			
			if ("DCF8301173A6EB20C22581A7002A1297".equals(soluid)) {
				return "Oviprojektit ilman asennusta";
			}
			
			if ("1A50082E12A04C20C22582E90040D4B5".equals(soluid)) {
				return "Ikkunaprojektit asennettuna";
			}
			
			if ("DE20C5B2ADADDE12C22582E90040D4B6".equals(soluid)) {
				return "Ikkunaprojektit ilman asennusta";
			}
			
			if ("D9C9492CDBDFE620C22580BB00467DEF".equals(soluid)) {
				return "Edux 2LPOA vakiov‰rit";
			}
			
			if ("A2DBEE52EBADF6B8C225813F001C0B27".equals(soluid)) {
				return "Edux 2LPOA erikoisv‰rit";
			}
			
			if ("E4ADE7B2E6C05F09C22580B9002BFB11".equals(soluid)) {
				return "Alutec 3";
			}
			
			if ("10BDEAE3310C6099C225813F001B9F6C".equals(soluid)) {
				return "Alutec 3 projektikohteet";
			}

			if ("FF6173A657ECC09EC22580BB0046A937".equals(soluid)) {
				return "Alutec 7 lasitettuna vakiov‰rit";
			}
			
			if ("CDAD7B2761F8ACCCC225813F001BCC9A".equals(soluid)) {
				return "Alutec 7 lasitettuna erikoisv‰rit";
			}
			if ("AF5172267C458125C225815300204E6C".equals(soluid)) {
				return "Peltiovet ja muu alihankinta";
			}
			
			return ret;
		}
	 public static String vari(String soluid) {
		 
		 	if ("Alutec 3,  5 ja 7".equals(soluid)) {
				return "#DC3912";
			}
			
			if ("Edux POA, Edux 2LPOA".equals(soluid)) {
				return "#3366CC";
			}
			
			if ("Kaiteet, s‰leikˆt ja u-profiilit".equals(soluid) || "Kaiteet ja s‰leikˆt".equals(soluid)) {
				return "#109618";
			}
			
			if ("Ovet, BH, Ikkunat".equals(soluid) || "Ovet ja ikkunat".equals(soluid)) {
				return "#AAAA11";
			}
			
		 
		 return "";
	 }
	 public static String lty(String nro) {
		 /*
		  * 100 Projektiliiketoiminta Suomi|100
200 J‰lleenmyyntiliiketoiminta Suomi|200
300 KV-liiketoiminta|300
400 Asiakkuusliiketoiminta|400

		  */
		 	if ("100".equals(nro)) {
				return "100 Projektiliiketoiminta";
			}
			
			if ("200".equals(nro)) {
				return "200 J‰lleenmyyntiliiketoiminta Suomi";
			}
			
			if ("300".equals(nro)) {
				return "300 KV-liiketoiminta";
			}
			
			if ("400".equals(nro)) {
				return "400 Asiakkuusliiketoiminta";
			}
			
		 
		 return nro;
	 }
	 public static Date KenttatoDate(Document doc, String kentta) {
			Date ret = null; 
			try {
				if (doc.hasItem(kentta)) {
					if (doc.getFirstItem(kentta).getDateTimeValue()!=null) {
						ret = doc.getFirstItem(kentta).getDateTimeValue().toJavaDate();
					}
				}
			} catch (NotesException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			return ret;
		}
	 public static Date WeektoDate(String vko,String vuosi) {
		 if (vko.length()>=1 && vuosi.length()==4) {
			 
		 } else {
			 return null;
		 }
		 try {
		 Calendar cld = Calendar.getInstance(Locale.GERMAN);
		 cld.setMinimalDaysInFirstWeek(4);
		 cld.setFirstDayOfWeek(Calendar.MONDAY);
		 cld.set(Calendar.YEAR, Integer.parseInt(vuosi));
		 cld.set(Calendar.WEEK_OF_YEAR, Integer.parseInt(vko));
		 cld.set(Calendar.HOUR_OF_DAY, 0);
		 cld.set(Calendar.MINUTE, 0);
		 cld.set(Calendar.SECOND, 0);
		 cld.set(Calendar.MILLISECOND, 0);
		 cld.set(Calendar.DAY_OF_WEEK, Calendar.WEDNESDAY);
		 Date result = cld.getTime();
		 return result;
		 } catch(Exception e) {
			 return null;
		 }
	 }
	 public static Calendar KenttatoCalendar(Document doc, String kentta) {
			Calendar retcal = null; 
			try {
				if (doc.hasItem(kentta)) {
					if (doc.getFirstItem(kentta).getDateTimeValue()!=null) {
						retcal = Calendar.getInstance();
						retcal.setTime(doc.getFirstItem(kentta).getDateTimeValue().toJavaDate());
						retcal.set(Calendar.HOUR_OF_DAY, 0);
						retcal.set(Calendar.MINUTE, 0);
						retcal.set(Calendar.SECOND, 0);
						retcal.set(Calendar.MILLISECOND, 0);
					}
				}
			} catch (NotesException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			return retcal;
		}
		public static double getDifferenceDays(Date d1, Date d2) {
			long diff = d2.getTime() - d1.getTime();
		    return (long)TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
		}
		public static boolean onvalilla(Date alku, Date loppu, Date pvm) {
			
			boolean ret = false;
		
			 SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
			
			    
			 if (alku==null && loppu==null) {
					return true;
				 }
				 
				 if (alku!=null && loppu!=null) {
					if (sdf.format(alku.getTime()).equals(sdf.format(pvm.getTime()))) {
						return true;
					}
					if (sdf.format(loppu.getTime()).equals(sdf.format(pvm.getTime()))) {
						return true;
					}
					 if (alku.compareTo(pvm) * pvm.compareTo(loppu) >= 0) {
						return true;
					 }
				 } else {
					 if(alku!=null) {
						 //jos p‰‰st‰‰n t‰nne, niin loppup‰iv‰ puuttuu, joten tarkistetaan, onko 
						 //alkup‰iv‰ hakup‰iv‰‰ ennen
						 if (alku.compareTo(pvm) <= 0) {
							return true;
						 }
						
					 }
					 if(loppu!=null) {
						 //jos p‰‰st‰‰n t‰nne, niin alkup‰iv‰ puuttuu, joten tarkistetaan, onko 
						 //loppup‰iv‰ hakup‰iv‰n j‰lkeen 
						 if (pvm.compareTo(loppu) <= 0) {
							return true;
						 } 
						
					 }
				 }
			
			
			
			return ret;
		}
		public static String stripNonDigits(CharSequence input){
		    final StringBuilder sb = new StringBuilder(input.length());
		    for(int i = 0; i < input.length(); i++){
		        char c = input.charAt(i);
		        if(c > 47 && c < 58){
		            sb.append(c);
		        }
		    }
		    return sb.toString();
		}
		public static HashMap<String,String> pintakasittelyvarit(View haku, Document ovi){

			HashMap<String, String> varit = new HashMap<String, String>();
			boolean etuliite_mukaan = true;
			
			String sisavari = "";
			String ulkovari = "";

			try {
				ulkovari = ovi.getItemValueString("vari");
				String erikoisvari_ulko_teknos = ovi.getItemValueString("teknos");
				String erikoisvari_sisa_teknos = ovi.getItemValueString("teknos2");
				sisavari = ovi.getItemValueString("vari2");
				String erikoisvari_ulko_ral = ovi.getItemValueString("ral");
				String erikoisvari_sisa_ral = ovi.getItemValueString("ral2");
				String kaksivari = ovi.getItemValueString("kaksivari");
				if (!"".equals(ulkovari)){
					ViewEntry nve = haku.getEntryByKey(ulkovari,true);
					if (nve!=null){
						ulkovari = nve.getColumnValues().elementAt(1).toString();
						Basics.incinerate(nve);
					}
				}
				if (!"".equals(sisavari)){
					ViewEntry nve = haku.getEntryByKey(sisavari,true);
					if (nve!=null){
						sisavari = nve.getColumnValues().elementAt(1).toString();
						Basics.incinerate(nve);
					}
				}
				
//				if(etuliite_mukaan){
//					erikoisvari_ulko_teknos = "TEKNOS " + erikoisvari_ulko_teknos;
//					erikoisvari_sisa_teknos = "TEKNOS " + erikoisvari_sisa_teknos;
//					erikoisvari_ulko_ral = "RAL " + erikoisvari_ulko_ral;
//					erikoisvari_sisa_ral = "RAL " + erikoisvari_sisa_ral;
//				}

				if(!"".equals(kaksivari.trim())){
					ViewEntry nve = haku.getEntryByKey(kaksivari,true);
					if (nve!=null){
						kaksivari = nve.getColumnValues().elementAt(1).toString();
						Basics.incinerate(nve);
					}
					sisavari = kaksivari;
				}
				if(ulkovari.toLowerCase().contains("erikoisv‰ri")){
					if(!"".equals(erikoisvari_ulko_teknos)){
						ulkovari = "TEK:"+erikoisvari_ulko_teknos;
					}
					if(!"".equals(erikoisvari_ulko_ral)){
						ulkovari = "RAL:"+erikoisvari_ulko_ral;
					}
				}
				if(sisavari.toLowerCase().contains("erikoisv‰ri") || sisavari.toLowerCase().contains("kuultos‰vy")){
					if(!"".equals(erikoisvari_sisa_teknos)){
						sisavari = "TEK:"+erikoisvari_sisa_teknos;
					}
					if(!"".equals(erikoisvari_sisa_ral)){
						sisavari = "RAL:"+erikoisvari_sisa_ral;
					}
				}
				if("".equals(sisavari.trim()) || sisavari.trim().contains("sama")){
					sisavari = ulkovari;
				}
			} catch (NotesException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		


			
			String ret = ulkovari;
			if (!ulkovari.equals(sisavari)) {
				if (!"".equals(sisavari)){
					ret+=" SP:"+sisavari;
				}
			}

			varit.put("ulkovari", ulkovari);
			//poistetaan turha "Sis‰puoli " tekstip‰tk‰
			sisavari = sisavari.replace("Sis‰puoli ", "");
			varit.put("sisavari", sisavari);
			
			return varit;

//				return ret;
			}
	
}
