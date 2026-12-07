package testipackage;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Vector;
import java.util.HashMap;

public class Lava implements Serializable{
	private static final long serialVersionUID = 1L;
	
	private String sisalto;
	private String UNID;
	private String lahetetty;
	private String lavanumero;
	private List<String> ovet;
	private HashMap<String,Ovi2> ovet2;
	private HashMap<String,Integer> ovikpl_by_oviid;
	private Date created;
	
	public Date getCreated() {
		return created;
	}
	public void setCreated(Date created) {
		this.created = created;
	}
	public HashMap<String, Integer> getOvikpl_by_oviid() {
		if(ovikpl_by_oviid == null){
			ovikpl_by_oviid = new HashMap<String, Integer>();
		}
		return ovikpl_by_oviid;
	}
	public void setOvikpl_by_oviid(HashMap<String, Integer> ovikpl_by_oviid) {
		this.ovikpl_by_oviid = ovikpl_by_oviid;
	}
	
	public HashMap<String, Ovi2> getOvet2() {
		if(ovet2 == null){
			ovet2 = new HashMap<String, Ovi2>();
		}
		return ovet2;
	}
	public void setOvet2(HashMap<String, Ovi2> ovet2) {
		this.ovet2 = ovet2;
	}
	public List<String> getOvet() {
		if(ovet == null){
			ovet = new Vector<String>();
		}
		return ovet;
	}
	public void setOvet(List<String> ovet) {
		this.ovet = ovet;
	}
	public String getSisalto() {
		return sisalto;
	}
	public void setSisalto(String sisalto) {
		this.sisalto = sisalto;
	}
	public String getUNID() {
		return UNID;
	}
	public void setUNID(String unid) {
		UNID = unid;
	}
	public String getLahetetty() {
		return lahetetty;
	}
	public void setLahetetty(String lahetetty) {
		this.lahetetty = lahetetty;
	}
	public String getLavanumero() {
		return lavanumero;
	}
	public void setLavanumero(String lavanumero) {
		this.lavanumero = lavanumero;
	}
	public Lava() {
		super();
		// TODO Auto-generated constructor stub
	}
	

}
