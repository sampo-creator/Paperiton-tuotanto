package fi.sentatel.notesorm;


import lotus.domino.Base;
import lotus.domino.Database;
import lotus.domino.NotesException;
import lotus.domino.Session;
import java.util.Map;
 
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
	 
	 public Session getSession() {
	  if(session == null){
	   session = DominoUtils.getCurrentSession();
	  }
	  return session;
	 }
	 
	 public Database getDatabase(){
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
	public Map<String, Object> getApplicationScope(){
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
		 		 
	 public static void incinerate(Object... dominoObjects) {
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
}
