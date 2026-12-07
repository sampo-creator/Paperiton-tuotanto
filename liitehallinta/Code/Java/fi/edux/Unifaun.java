package fi.edux;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import com.google.gson.Gson;
import com.ibm.xsp.designer.context.XSPContext;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpServletResponse;
import javax.xml.bind.DatatypeConverter;

import testipackage.Ovi2;

import lotus.domino.Database;
import lotus.domino.Document;
import lotus.domino.View;

import fi.customer.notesorm.Tietokantaoliovalinta.TIETOKANTALUOKKA;
import fi.sentatel.notesorm.Basics;
import fi.sentatel.notesorm.Tietokantaolio;

public class Unifaun implements Serializable {
	private static final long serialVersionUID = 1L;
	
	// Unifaunin API-avain ja salaisuus luetaan Asetus-dokumenteista
	// (Avain = unifaun_api_key ja unifaun_api_secret), ei koskaan koodista.
	private static String unifaun_tunnus() throws Exception {
		return Asetukset.hae("unifaun_api_key") + ":" + Asetukset.hae("unifaun_api_secret");
	}

	private static String KIITOLINJA = "kiitolinja";
	private static String KAUKOKIITO = "kaukokiito";

	private UnifaunForm lomake;
	
	public UnifaunForm getLomake() {
		if(lomake == null){
			lomake = new UnifaunForm();
			//Haetaan url-parametri TID (Tilauksen ID)
			String tilausid = (String) FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("TID");
			//T‰ytet‰‰n vastaanottajatiedot tilausid:n perusteella
			this.tayta_vastaanottajatiedot(lomake, tilausid);
			//Lis‰t‰‰n lomakkeelle yksi kolli
			lomake.getParcelForms().add(new UnifaunParcelForm());
		}
		return lomake;
	}

	public void setLomake(UnifaunForm lomake) {
		this.lomake = lomake;
	}

	public void laheta_lomake(UnifaunForm lomake){
		//l‰hetet‰‰n lomake
		this.laheta_lomake_unifauniin("/shipments", "POST", lomake);
	}
	
	public void lahetysluettelo_PDF(String tilausID, String url){
		Liite_lahetysluettelo_PDF_1.tulosta_lahetysluettelo1(tilausID, url);
	}
	
	public void lahetysluettelo_PDF_ilman_lavatietoja(String tilausID, String url){
		Liite_lahetysluettelo_PDF_1.tulosta_lahetysluettelo_ilman_lavatietoja(tilausID, url);
	}
	
	private void tayta_vastaanottajatiedot(UnifaunForm lomake, String tilausid){

		//1. haetaan tilausidn perusteella tilausdokumentti
		//2. etsit‰‰n dokumentilta asiakasid
		//3. etsit‰‰n asiakasidn perusteella asiakasdokumentti
		//4. t‰ytet‰‰n vastaanottajatiedot asiakasdokumentilta
		
		Basics basics = new Basics();
		try{
			Database db = null;
			FacesContext facesContext = FacesContext.getCurrentInstance();
			XSPContext context = XSPContext.getXSPContext(facesContext);
			String contexturl = context.getUrl().toString();
			if(!contexturl.contains("Edux_liitehallinta.nsf")){
				db = basics.getSession().getDatabase("", "Edux/ovihallinta.nsf");
			}
			else{
				db = basics.getSession().getDatabase("", "Edux_liitehallinta.nsf");
			}
			View view1 = db.getView("(tilauksetbyTilausID)");
			view1.refresh();
			view1.setAutoUpdate(false);
			View view2 = db.getView("(asiakkaatbyAsiakasID)");
			view2.refresh();
			view2.setAutoUpdate(false);
			
			Document tdoc = view1.getDocumentByKey(tilausid, true);
			Document adoc = null;
					
			if(tdoc != null){
				String asiakasid = tdoc.getItemValueString("asiakasid");
				String kuljetusyhtio = tdoc.getItemValueString("kuljetusyhtio").toLowerCase();
				
				adoc = view2.getDocumentByKey(asiakasid, true);
				if(adoc != null){
					lomake.setValittu_rahtipalvelu(kuljetusyhtio);
					lomake.setKatuosoite(adoc.getItemValueString("toimitusosoite"));
					lomake.setPostinumero(adoc.getItemValueString("postinumero"));
					lomake.setToimipaikka(adoc.getItemValueString("paikkakunta"));
					lomake.setVastaanottajan_nimi(adoc.getItemValueString("yhteyshenkilˆ"));
					lomake.setYhteyshenkilo(adoc.getItemValueString("yhteyshenkilˆ"));
					lomake.setPuhelin(adoc.getItemValueString("puhelin"));
				}
			}
			Basics.incinerate(adoc, tdoc, view1, db);
		}
		catch(Exception e){
			e.printStackTrace();
		}
	}

	public void tayta_rahtitoimittajatiedot(UnifaunForm lomake){
		
		//t‰ytyet‰‰n rahtipalvelu, rahdinhuolitsija ja rahtipalvelun asiakasnumero
		//asiakaslomakkeelle k‰ytt‰m‰ll‰ hakuavaimena k‰yttˆliittym‰ss‰ valittua rahdin toimittajaa
		
		HashMap<String, String> idMap = new HashMap<String, String>();
		idMap.put(KIITOLINJA, "KL");
		idMap.put(KAUKOKIITO, "KK");
		
		HashMap<String, String> serviceMap = new HashMap<String, String>();
		serviceMap.put(KIITOLINJA, "KLGRP");
		serviceMap.put(KAUKOKIITO, "KKSTD");

		HashMap<String, String> customernoMap = new HashMap<String, String>();
		customernoMap.put(KIITOLINJA, "00537434");
		customernoMap.put(KAUKOKIITO, "188733");
		
		lomake.setRahtipalvelu(serviceMap.get(lomake.getValittu_rahtipalvelu()));
		lomake.setRahdinhuolitsija(idMap.get(lomake.getValittu_rahtipalvelu()));
		lomake.setRahdinhuolitsijan_asiakasnumero(customernoMap.get(lomake.getValittu_rahtipalvelu()));
	}

	public List<String> toimittajavaihtoehdot(){
		List<String> toimittajavaihtoehdot = new Vector<String>();
		toimittajavaihtoehdot.add("Kiitolinja|" + KIITOLINJA);
		toimittajavaihtoehdot.add("Kaukokiito|" + KAUKOKIITO);
		return toimittajavaihtoehdot;
	}
	
	public List<String> pakettivaihtoehdot(String toimittaja){
		
		HashMap<String, List<String>> vaihtoehdot_toimittajittain = new HashMap<String, List<String>>();
		if(toimittaja == null || "".equals(toimittaja)){
			return new Vector<String>();
		}
		
		List<String> kiitolinja = new Vector<String>();
		kiitolinja.add("Muu lava|XP");
		kiitolinja.add("Boksi|BX");
		vaihtoehdot_toimittajittain.put(KIITOLINJA, kiitolinja);

		List<String> kaukokiito = new Vector<String>();
		kaukokiito.add("Lava|PX");
		kaukokiito.add("Paketti|PC");
		vaihtoehdot_toimittajittain.put(KAUKOKIITO, kaukokiito);
		
		return vaihtoehdot_toimittajittain.get(toimittaja);
	}

	


	private static String format_one_decimal(Double arvo){
		DecimalFormat df2 = new DecimalFormat("0.0"); 
		return df2.format(arvo);
	}
	private static String format_no_decimal(Double arvo){
		DecimalFormat df2 = new DecimalFormat("0"); 
		return df2.format(arvo);
	}

	private UnifaunShipment form_to_stored_shipment(UnifaunForm lomake){

		//t‰ytet‰‰n tarvittavat rahtitoimittajatiedot k‰yttˆliittym‰st‰ saadulle lomakkeelle, TƒRKEƒ
		this.tayta_rahtitoimittajatiedot(lomake);
		
		//t‰ytet‰‰n kaikki rahtikirjaa koskevat tiedot Unifaunin JSON-rakenteen mukaisiin java-olioihin
		UnifaunSenderPartner unifaunSenderPartner = new UnifaunSenderPartner();
		unifaunSenderPartner.setCustNo(lomake.getRahdinhuolitsijan_asiakasnumero());
		unifaunSenderPartner.setId(lomake.getRahdinhuolitsija());
		
		UnifaunReceiver unifaunReceiver = new UnifaunReceiver();
		unifaunReceiver.setAddress1(lomake.getKatuosoite());
		unifaunReceiver.setAddress2(lomake.getKatuosoite2());
		unifaunReceiver.setCity(lomake.getToimipaikka());
		unifaunReceiver.setCountry(lomake.getMaa());
		unifaunReceiver.setEmail(null);
		unifaunReceiver.setPhone(lomake.getPuhelin());
		unifaunReceiver.setZipcode(lomake.getPostinumero());
		unifaunReceiver.setName(lomake.getVastaanottajan_nimi());
		unifaunReceiver.setFax(lomake.getFax());
		unifaunReceiver.setContact(lomake.getYhteyshenkilo());

		
		UnifaunService unifaunService = new UnifaunService();
		unifaunService.setId(lomake.getRahtipalvelu());
		if("Kylla".equals(lomake.getAsiakas_maksaa_rahdin())){
			UnifaunAddon addon_receiver_pays = new UnifaunAddon();
			addon_receiver_pays.setId("RPAY");
			addon_receiver_pays.setCustNo(lomake.getAsiakkaan_sopimusnumero());
			unifaunService.getAddons().add(addon_receiver_pays);

//			UnifaunAddon addon_notification = new UnifaunAddon();
//			addon_notification.setId("NOT");
//			unifaunService.getAddons().add(addon_notification);
		}
		
		
		UnifaunSender unifaunSender = new UnifaunSender();
		unifaunSender.setAddress1(null);
		unifaunSender.setCity(null);
		unifaunSender.setCountry(null);
		unifaunSender.setEmail(null);
		unifaunSender.setName(null);
		unifaunSender.setPhone(null);
		unifaunSender.setQuickId(lomake.getLahettaja_quickid());
		unifaunSender.setZipcode(null);

		UnifaunShipment unifaunShipment = new UnifaunShipment();
		unifaunShipment.setOrderNo(lomake.getTilausnumero());
		unifaunShipment.setSenderReference(lomake.getTilausviite());
		unifaunShipment.setReceiverReference(lomake.getVastaanottajan_viite());
		unifaunShipment.setUnifaunService(unifaunService);
		unifaunShipment.setUnifaunReceiver(unifaunReceiver);
		unifaunShipment.setUnifaunSender(unifaunSender);
		unifaunShipment.getUnifaunSenderPartners().add(unifaunSenderPartner);
		unifaunShipment.setGoodsDescription(lomake.getSisalto());
		unifaunShipment.setWaybillFreeText1(lomake.getLisatietoja());
		unifaunShipment.setFreeText1(lomake.getKuljetusohje());
		
		for(UnifaunParcelForm parcel_form: lomake.getParcelForms()){
			UnifaunParcel unifaunParcel = new UnifaunParcel();
			unifaunParcel.setContents(lomake.getSisalto());
			unifaunParcel.setCopies(format_no_decimal(parcel_form.getKpl()));
			unifaunParcel.setValuePerParcel(null); //esimerkeiss‰ aina true
			unifaunParcel.setWeight(format_one_decimal(parcel_form.getKilot()));
			unifaunParcel.setWidth(format_one_decimal(parcel_form.getWidth()));
			unifaunParcel.setLength(format_one_decimal(parcel_form.getLength()));
			unifaunParcel.setHeight(format_one_decimal(parcel_form.getHeight()));
//			unifaunParcel.setLoadingMeters(format_one_decimal(parcel_form.getLavametrit()));
			unifaunParcel.setPackageCode(parcel_form.getKollityyppi());

			double volume = parcel_form.getWidth() * parcel_form.getLength() * parcel_form.getHeight();
			unifaunParcel.setVolume(format_one_decimal(volume));
			
			unifaunShipment.getUnifaunParcels().add(unifaunParcel);
		}
		
		return unifaunShipment;
	}

	private void hae_pdf(String url_endpoint){

        try {
        	String charset = "UTF-8";
            URL url = new URL (url_endpoint);
            String encoding = DatatypeConverter.printBase64Binary(unifaun_tunnus().getBytes(charset));
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setDoOutput(true);
            connection.setRequestProperty("Authorization", "Basic " + encoding);
            connection.setRequestProperty("Content-Type", "application/pdf");

            InputStream content = (InputStream)connection.getInputStream();
    		
            // Prepare.
            FacesContext facesContext = FacesContext.getCurrentInstance();
            ExternalContext externalContext = facesContext.getExternalContext();
            HttpServletResponse response = (HttpServletResponse) externalContext.getResponse();

            // Initialize response.
            response.reset(); // Some JSF component library or some Filter might have set some headers in the buffer beforehand. We want to get rid of them, else it may collide.
            response.setContentType("application/pdf"); // Check http://www.iana.org/assignments/media-types for all types. Use if necessary ServletContext#getMimeType() for auto-detection based on filename.
            response.setHeader("Content-disposition", "attachment; filename=\"rahtikirja.pdf\""); // The Save As popup magic is done here. You can give it any filename you want, this only won't work in MSIE, it will use current request URL as filename instead.

            // Write file to response.
            OutputStream output = response.getOutputStream();
            
            byte[] pdfData = new byte[8192];
            int c = 0;

            while ((c = content.read(pdfData, 0, pdfData.length)) > 0) {
            	output.write(pdfData, 0, c);
            	output.flush();
            }

            output.write(pdfData);
            output.close();

            // Inform JSF to not take the response in hands.
            facesContext.responseComplete();
            
        } catch(Exception e) {
            e.printStackTrace();
        }
	}

	private String laheta_lomake_unifauniin(String endpoint, String call_type, UnifaunForm lomake){
		
		Gson gson = new Gson();
		
		UnifaunMaster unifaunMaster = new UnifaunMaster();

		//muokataan lomake Unifaunin REST-rajapinnan m‰‰rittelem‰n JSON-rakenteen mukaiseksi
		//Java-rakenteeksi
		UnifaunShipment unifaun_stored_shipment = form_to_stored_shipment(lomake);
		
		//Asetetaan PDF-konfiguraatio
		unifaunMaster.setPdfConfig(new UnifaunPdfConfig());
		//Asetetaan Shipment-olio
		unifaunMaster.setUnifaunShipment(unifaun_stored_shipment);
		
		//Tuotetaan Java-rakenteesta JSON-string
//		String unifaun_stored_shipment_json = gson.toJson(unifaun_stored_shipment);
		String unifaun_shipment_json = gson.toJson(unifaunMaster);
		
		String shipment = unifaun_shipment_json;
		

		//L‰hetet‰‰n HTTP-POST- pyyntˆ unifauniin.
		//Response-osiossa saadaan linkki valmiiseen rahtikirja PDF‰‰n,
		//joka ladataan v‰littˆm‰sti
        try {
        	String charset = "UTF-8";
            URL url = new URL ("https://api.unifaun.com/rs-extapi/v1" + endpoint);
            String encoding = DatatypeConverter.printBase64Binary(unifaun_tunnus().getBytes(charset));
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod(call_type);
            connection.setDoOutput(true);
            connection.setRequestProperty("Authorization", "Basic " + encoding);
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");

            if("POST".equals(call_type)){
                try{
                    DataOutputStream wr = new DataOutputStream(connection.getOutputStream());
                    wr.write(shipment.getBytes("UTF8"));
                    wr.flush();
                    wr.close();
              }
	            catch(Exception e) {
	                e.printStackTrace();
	            }
                
            }

            //Luetaan inputstream response-string- muuttujaan
            InputStream content = (InputStream)connection.getInputStream();
            BufferedReader in = new BufferedReader (new InputStreamReader (content));
            String line;
            String response_string = "";
            while ((line = in.readLine()) != null) {
            	response_string += line;
            }
            
            in.close(); 
            
            //Siivotaan ylim‰‰r‰iset merkit pois, jotta saadaan JSON-rakenteen mukainen response-objekti esille
            response_string = response_string.substring(response_string.indexOf("[") + 1, response_string.length());
            response_string = response_string.substring(0, response_string.lastIndexOf("]"));
           
            //Luetaan response-objekti java rakenteeseen
            UnifaunResponse response_object = gson.fromJson(response_string, UnifaunResponse.class);
            //Haetaan pdf mik‰li linkki sellaiseen lˆytyy
            if(response_object.getPdfs().size() > 1){
            	this.hae_pdf(response_object.getPdfs().get(0).getHref());
            	return response_object.getPdfs().get(0).getHref();
            }
            
        } catch(Exception e) {
            e.printStackTrace();
        }
        return shipment;
	}
	


	public String test_send(String endpoint, String call_type){
		UnifaunForm lomake = new UnifaunForm();
		lomake.tayta_testidata();
		return this.laheta_lomake_unifauniin(endpoint, call_type, lomake);
	}

	public class UnifaunParcelForm implements Serializable {
		private static final long serialVersionUID = 1L;

		public double length;
		public double width;
		public double height;
		public double kpl = 1;
		public double lavametrit;
		public double kilot;
		public String kollityyppi;

		
		public double getKpl() {
			return kpl;
		}
		public void setKpl(double kpl) {
			this.kpl = kpl;
		}
		public double getLength() {
			return length;
		}
		public void setLength(double length) {
			this.length = length;
		}
		public double getWidth() {
			return width;
		}
		public void setWidth(double width) {
			this.width = width;
		}
		public double getHeight() {
			return height;
		}
		public void setHeight(double height) {
			this.height = height;
		}
		public double getLavametrit() {
			return lavametrit;
		}
		public void setLavametrit(double lavametrit) {
			this.lavametrit = lavametrit;
		}
		public double getKilot() {
			return kilot;
		}
		public void setKilot(double kilot) {
			this.kilot = kilot;
		}
		public String getKollityyppi() {
			return kollityyppi;
		}
		public void setKollityyppi(String kollityyppi) {
			this.kollityyppi = kollityyppi;
		}
	}

	public class UnifaunForm implements Serializable {
		private static final long serialVersionUID = 1L;
 
		private String tilausnumero;
		private String tilausviite;
		private String lahettaja_quickid = "1";
		private String rahdinhuolitsija;
		private String rahtipalvelu;
		private String rahdinhuolitsijan_asiakasnumero;
		private List<UnifaunParcelForm> parcelForms;

		public String valittu_rahtipalvelu;
		public String pakettikoodi;
		public String vastaanottajan_nimi;
		public String katuosoite;
		public String katuosoite2;
		public String postinumero;
		public String toimipaikka;
		public String maa;
		public String puhelin;
		public String fax;
		public String yhteyshenkilo;
		public String sisalto;
		public String kuljetusohje;
		public String lisatietoja;
		public String vastaanottajan_viite;
		public String asiakas_maksaa_rahdin;
		public String asiakkaan_sopimusnumero;
		
		public void add_parcel(){
			this.getParcelForms().add(new UnifaunParcelForm());
		}
		
		public String getValittu_rahtipalvelu() {
			return valittu_rahtipalvelu;
		}
		public void setValittu_rahtipalvelu(String valittu_rahtipalvelu) {
			this.valittu_rahtipalvelu = valittu_rahtipalvelu;
		}
		public List<UnifaunParcelForm> getParcelForms() {
			if(parcelForms == null){
				parcelForms = new Vector<UnifaunParcelForm>();
			}
			return parcelForms;
		}
		public void setParcelForms(List<UnifaunParcelForm> parcelForms) {
			this.parcelForms = parcelForms;
		}
		public String getPakettikoodi() {
			return pakettikoodi;
		}
		public void setPakettikoodi(String pakettikoodi) {
			this.pakettikoodi = pakettikoodi;
		}
		public String getRahdinhuolitsijan_asiakasnumero() {
			return rahdinhuolitsijan_asiakasnumero;
		}
		public void setRahdinhuolitsijan_asiakasnumero(
				String rahdinhuolitsijan_asiakasnumero) {
			this.rahdinhuolitsijan_asiakasnumero = rahdinhuolitsijan_asiakasnumero;
		}
		public String getRahtipalvelu() {
			return rahtipalvelu;
		}
		public void setRahtipalvelu(String rahtipalvelu) {
			this.rahtipalvelu = rahtipalvelu;
		}
		public String getLahettaja_quickid() {
			return lahettaja_quickid;
		}
		public void setLahettaja_quickid(String lahettaja_quickid) {
			this.lahettaja_quickid = lahettaja_quickid;
		}
		public String getTilausnumero() {
			return tilausnumero;
		}
		public void setTilausnumero(String tilausnumero) {
			this.tilausnumero = tilausnumero;
		}
		public String getTilausviite() {
			return tilausviite;
		}
		public void setTilausviite(String tilausviite) {
			this.tilausviite = tilausviite;
		}
		public String getRahdinhuolitsija() {
			return rahdinhuolitsija;
		}
		public void setRahdinhuolitsija(String rahdinhuolitsija) {
			this.rahdinhuolitsija = rahdinhuolitsija;
		}
		public String getVastaanottajan_nimi() {
			return vastaanottajan_nimi;
		}
		public void setVastaanottajan_nimi(String vastaanottajan_nimi) {
			this.vastaanottajan_nimi = vastaanottajan_nimi;
		}
		public String getKatuosoite() {
			return katuosoite;
		}
		public void setKatuosoite(String katuosoite) {
			this.katuosoite = katuosoite;
		}
		public String getKatuosoite2() {
			return katuosoite2;
		}
		public void setKatuosoite2(String katuosoite2) {
			this.katuosoite2 = katuosoite2;
		}
		public String getPostinumero() {
			return postinumero;
		}
		public void setPostinumero(String postinumero) {
			this.postinumero = postinumero;
		}
		public String getToimipaikka() {
			return toimipaikka;
		}
		public void setToimipaikka(String toimipaikka) {
			this.toimipaikka = toimipaikka;
		}
		public String getMaa() {
			return maa;
		}
		public void setMaa(String maa) {
			this.maa = maa;
		}
		public String getPuhelin() {
			return puhelin;
		}
		public void setPuhelin(String puhelin) {
			this.puhelin = puhelin;
		}
		public String getFax() {
			return fax;
		}
		public void setFax(String fax) {
			this.fax = fax;
		}
		public String getYhteyshenkilo() {
			return yhteyshenkilo;
		}
		public void setYhteyshenkilo(String yhteyshenkilo) {
			this.yhteyshenkilo = yhteyshenkilo;
		}
		public String getSisalto() {
			return sisalto;
		}
		public void setSisalto(String sisalto) {
			this.sisalto = sisalto;
		}
		public String getKuljetusohje() {
			return kuljetusohje;
		}
		public void setKuljetusohje(String kuljetusohje) {
			this.kuljetusohje = kuljetusohje;
		}
		public String getLisatietoja() {
			return lisatietoja;
		}
		public void setLisatietoja(String lisatietoja) {
			this.lisatietoja = lisatietoja;
		}
		public String getVastaanottajan_viite() {
			return vastaanottajan_viite;
		}
		public void setVastaanottajan_viite(String vastaanottajan_viite) {
			this.vastaanottajan_viite = vastaanottajan_viite;
		}
		public String getAsiakas_maksaa_rahdin() {
			return asiakas_maksaa_rahdin;
		}
		public void setAsiakas_maksaa_rahdin(String asiakas_maksaa_rahdin) {
			this.asiakas_maksaa_rahdin = asiakas_maksaa_rahdin;
		}
		public String getAsiakkaan_sopimusnumero() {
			return asiakkaan_sopimusnumero;
		}
		public void setAsiakkaan_sopimusnumero(String asiakkaan_sopimusnumero) {
			this.asiakkaan_sopimusnumero = asiakkaan_sopimusnumero;
		}
		
		private void tayta_testidata(){
			this.setPakettikoodi("EP");
			this.setAsiakas_maksaa_rahdin("Kyll");
			this.setAsiakkaan_sopimusnumero("12345674");
			this.setFax("0001");
			this.setKatuosoite("Hakkuutie 8");
			this.setKatuosoite2("-");
			this.setKuljetusohje("varovasti kiitos");
			this.setLisatietoja("sisaltaa lasia");
			this.setMaa("FI");
			this.setPostinumero("90420");
			this.setPuhelin("0401234567");
			this.setSisalto("Lasiasioita");
			this.setToimipaikka("Oulu");
			this.setVastaanottajan_nimi("testivastaanottaja");
			this.setVastaanottajan_viite("vastaanottajan viite");
			this.setYhteyshenkilo("yhteyshenkilo");
			this.setTilausnumero("100234");
			this.setTilausviite("testiviite");
			this.setValittu_rahtipalvelu(KAUKOKIITO);
			this.setRahdinhuolitsijan_asiakasnumero("testi");
			
			for(int i = 0; i < 2; ++i){
				UnifaunParcelForm parcel_form = new UnifaunParcelForm();
				parcel_form.setKilot(10);
				parcel_form.setKpl(1);
				parcel_form.setKollityyppi("P1");
				parcel_form.setLavametrit(12);
				parcel_form.setHeight(1);
				parcel_form.setLength(2);
				parcel_form.setWidth(1.4);
				this.getParcelForms().add(parcel_form);
			}
		}
	}

	public class UnifaunMaster implements Serializable {
		private static final long serialVersionUID = 1L;
		
		private UnifaunPdfConfig pdfConfig;
		private UnifaunShipment shipment;
		
		public UnifaunPdfConfig getPdfConfig() {
			return pdfConfig;
		}
		public void setPdfConfig(UnifaunPdfConfig pdfConfig) {
			this.pdfConfig = pdfConfig;
		}
		public UnifaunShipment getUnifaunShipment() {
			return shipment;
		}
		public void setUnifaunShipment(UnifaunShipment unifaunShipment) {
			this.shipment = unifaunShipment;
		}
		
	}

	public class UnifaunPdfConfig implements Serializable {
		private static final long serialVersionUID = 1L;

		private String target1Media = "laser-2a5";
		private String target1XOffset = "0";
		private String target1YOffset = "0";
		private String target2Media = "laser-a4";
		private String target2XOffset = "0";
		private String target2YOffset = "0";
		private String target3Media = null;
		private String target3XOffset = "0";
		private String target3YOffset = "0";
		private String target4Media = null;
		private String target4XOffset = "0";
		private String target4YOffset = "0";

		public String getTarget1Media() {
			return target1Media;
		}

		public void setTarget1Media(String target1Media) {
			this.target1Media = target1Media;
		}

		public String getTarget1XOffset() {
			return target1XOffset;
		}

		public void setTarget1XOffset(String target1XOffset) {
			this.target1XOffset = target1XOffset;
		}

		public String getTarget1YOffset() {
			return target1YOffset;
		}

		public void setTarget1YOffset(String target1YOffset) {
			this.target1YOffset = target1YOffset;
		}

		public String getTarget2Media() {
			return target2Media;
		}

		public void setTarget2Media(String target2Media) {
			this.target2Media = target2Media;
		}

		public String getTarget2XOffset() {
			return target2XOffset;
		}

		public void setTarget2XOffset(String target2XOffset) {
			this.target2XOffset = target2XOffset;
		}

		public String getTarget2YOffset() {
			return target2YOffset;
		}

		public void setTarget2YOffset(String target2YOffset) {
			this.target2YOffset = target2YOffset;
		}

		public String getTarget3Media() {
			return target3Media;
		}

		public void setTarget3Media(String target3Media) {
			this.target3Media = target3Media;
		}

		public String getTarget3XOffset() {
			return target3XOffset;
		}

		public void setTarget3XOffset(String target3XOffset) {
			this.target3XOffset = target3XOffset;
		}

		public String getTarget3YOffset() {
			return target3YOffset;
		}

		public void setTarget3YOffset(String target3YOffset) {
			this.target3YOffset = target3YOffset;
		}

		public String getTarget4Media() {
			return target4Media;
		}

		public void setTarget4Media(String target4Media) {
			this.target4Media = target4Media;
		}

		public String getTarget4XOffset() {
			return target4XOffset;
		}

		public void setTarget4XOffset(String target4XOffset) {
			this.target4XOffset = target4XOffset;
		}

		public String getTarget4YOffset() {
			return target4YOffset;
		}

		public void setTarget4YOffset(String target4YOffset) {
			this.target4YOffset = target4YOffset;
		}

	}

	public class UnifaunShipment implements Serializable {
		private static final long serialVersionUID = 1L;

		private String orderNo;
		private String senderReference;
		private String receiverReference;
		private String goodsDescription;
		private String waybillFreeText1;
		private String waybillFreeText2;
		private String waybillFreeText3;
		private String waybillFreeText4;
		private String freeText1;
		private String freeText2;
		private String freeText3;
		private String freeText4;
		
		private UnifaunSender sender;
		private List<UnifaunSenderPartner> senderPartners;
		private UnifaunReceiver receiver;
		private UnifaunService service;
		private List<UnifaunParcel> parcels;

		public String getWaybillFreeText2() {
			return waybillFreeText2;
		}

		public void setWaybillFreeText2(String waybillFreeText2) {
			this.waybillFreeText2 = waybillFreeText2;
		}

		public String getWaybillFreeText3() {
			return waybillFreeText3;
		}

		public void setWaybillFreeText3(String waybillFreeText3) {
			this.waybillFreeText3 = waybillFreeText3;
		}

		public String getWaybillFreeText4() {
			return waybillFreeText4;
		}

		public void setWaybillFreeText4(String waybillFreeText4) {
			this.waybillFreeText4 = waybillFreeText4;
		}

		public String getFreeText1() {
			return freeText1;
		}

		public void setFreeText1(String freeText1) {
			this.freeText1 = freeText1;
		}

		public String getFreeText2() {
			return freeText2;
		}

		public void setFreeText2(String freeText2) {
			this.freeText2 = freeText2;
		}

		public String getFreeText3() {
			return freeText3;
		}

		public void setFreeText3(String freeText3) {
			this.freeText3 = freeText3;
		}

		public String getFreeText4() {
			return freeText4;
		}

		public void setFreeText4(String freeText4) {
			this.freeText4 = freeText4;
		}

		public String getWaybillFreeText1() {
			return waybillFreeText1;
		}

		public void setWaybillFreeText1(String waybillFreeText1) {
			this.waybillFreeText1 = waybillFreeText1;
		}

		public String getGoodsDescription() {
			return goodsDescription;
		}

		public void setGoodsDescription(String goodsDescription) {
			this.goodsDescription = goodsDescription;
		}

		public String getReceiverReference() {
			return receiverReference;
		}

		public void setReceiverReference(String receiverReference) {
			this.receiverReference = receiverReference;
		}

		public UnifaunSender getUnifaunSender() {
			return sender;
		}

		public void setUnifaunSender(UnifaunSender unifaunSender) {
			this.sender = unifaunSender;
		}

		public List<UnifaunSenderPartner> getUnifaunSenderPartners() {
			if(senderPartners == null){
				senderPartners = new Vector<UnifaunSenderPartner>();
			}
			return senderPartners;
		}

		public void setUnifaunSenderPartners(
				List<UnifaunSenderPartner> unifaunSenderPartners) {
			this.senderPartners = unifaunSenderPartners;
		}

		public UnifaunReceiver getUnifaunReceiver() {
			return receiver;
		}

		public void setUnifaunReceiver(UnifaunReceiver unifaunReceiver) {
			this.receiver = unifaunReceiver;
		}

		public UnifaunService getUnifaunService() {
			return service;
		}

		public void setUnifaunService(UnifaunService unifaunService) {
			this.service = unifaunService;
		}

		public List<UnifaunParcel> getUnifaunParcels() {
			if(parcels == null){
				parcels = new Vector<UnifaunParcel>();
			}
			return parcels;
		}

		public void setUnifaunParcels(List<UnifaunParcel> unifaunParcels) {
			this.parcels = unifaunParcels;
		}

		public String getOrderNo() {
			return orderNo;
		}

		public void setOrderNo(String orderNo) {
			this.orderNo = orderNo;
		}

		public String getSenderReference() {
			return senderReference;
		}

		public void setSenderReference(String senderReference) {
			this.senderReference = senderReference;
		}

	}

	public class UnifaunParcel implements Serializable {
		private static final long serialVersionUID = 1L;

		private String copies;
		private String weight;
		private String contents;
		private String valuePerParcel;
		private String volume;
		private String width;
		private String length;
		private String height;
		private String loadingMeters;
		private String packageCode;

		public String getVolume() {
			return volume;
		}

		public void setVolume(String volume) {
			this.volume = volume;
		}

		public String getWidth() {
			return width;
		}

		public void setWidth(String width) {
			this.width = width;
		}

		public String getLength() {
			return length;
		}

		public void setLength(String length) {
			this.length = length;
		}

		public String getHeight() {
			return height;
		}

		public void setHeight(String height) {
			this.height = height;
		}

		public String getPackageCode() {
			return packageCode;
		}

		public void setPackageCode(String packageCode) {
			this.packageCode = packageCode;
		}

		public String getLoadingMeters() {
			return loadingMeters;
		}

		public void setLoadingMeters(String loadingMeters) {
			this.loadingMeters = loadingMeters;
		}

		public String getCopies() {
			return copies;
		}

		public void setCopies(String copies) {
			this.copies = copies;
		}

		public String getWeight() {
			return weight;
		}

		public void setWeight(String weight) {
			this.weight = weight;
		}

		public String getContents() {
			return contents;
		}

		public void setContents(String contents) {
			this.contents = contents;
		}

		public String getValuePerParcel() {
			return valuePerParcel;
		}

		public void setValuePerParcel(String valuePerParcel) {
			this.valuePerParcel = valuePerParcel;
		}

	}

	public class UnifaunService implements Serializable {
		private static final long serialVersionUID = 1L;

		private String id;
		private List<UnifaunAddon> addons;

		public List<UnifaunAddon> getAddons() {
			if(addons == null){
				addons = new Vector<UnifaunAddon>();
			}
			return addons;
		}

		public void setAddons(List<UnifaunAddon> addons) {
			this.addons = addons;
		}

		public String getId() {
			return id;
		}

		public void setId(String id) {
			this.id = id;
		}

	}

	public class UnifaunAddon implements Serializable {
		private static final long serialVersionUID = 1L;

		private String id;
		private String custNo;

		public String getCustNo() {
			return custNo;
		}

		public void setCustNo(String custNo) {
			this.custNo = custNo;
		}

		public String getId() {
			return id;
		}

		public void setId(String id) {
			this.id = id;
		}

	}

	public class UnifaunReceiver implements Serializable {
		private static final long serialVersionUID = 1L;

		private String name;
		private String address1;
		private String address2;
		private String zipcode;
		private String city;
		private String country;
		private String phone;
		private String email;
		private String fax;
		private String contact;

		public String getFax() {
			return fax;
		}

		public void setFax(String fax) {
			this.fax = fax;
		}

		public String getContact() {
			return contact;
		}

		public void setContact(String contact) {
			this.contact = contact;
		}

		public String getAddress2() {
			return address2;
		}

		public void setAddress2(String address2) {
			this.address2 = address2;
		}

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

		public String getAddress1() {
			return address1;
		}

		public void setAddress1(String address1) {
			this.address1 = address1;
		}

		public String getZipcode() {
			return zipcode;
		}

		public void setZipcode(String zipcode) {
			this.zipcode = zipcode;
		}

		public String getCity() {
			return city;
		}

		public void setCity(String city) {
			this.city = city;
		}

		public String getCountry() {
			return country;
		}

		public void setCountry(String country) {
			this.country = country;
		}

		public String getPhone() {
			return phone;
		}

		public void setPhone(String phone) {
			this.phone = phone;
		}

		public String getEmail() {
			return email;
		}

		public void setEmail(String email) {
			this.email = email;
		}

	}

	public class UnifaunSender implements Serializable {
		private static final long serialVersionUID = 1L;

		private String quickId;
		private String name;
		private String address1;
		private String zipcode;
		private String city;
		private String country;
		private String phone;
		private String email;

		public String getQuickId() {
			return quickId;
		}

		public void setQuickId(String quickId) {
			this.quickId = quickId;
		}

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

		public String getAddress1() {
			return address1;
		}

		public void setAddress1(String address1) {
			this.address1 = address1;
		}

		public String getZipcode() {
			return zipcode;
		}

		public void setZipcode(String zipcode) {
			this.zipcode = zipcode;
		}

		public String getCity() {
			return city;
		}

		public void setCity(String city) {
			this.city = city;
		}

		public String getCountry() {
			return country;
		}

		public void setCountry(String country) {
			this.country = country;
		}

		public String getPhone() {
			return phone;
		}

		public void setPhone(String phone) {
			this.phone = phone;
		}

		public String getEmail() {
			return email;
		}

		public void setEmail(String email) {
			this.email = email;
		}



	}

	public class UnifaunSenderPartner implements Serializable {
		private static final long serialVersionUID = 1L;
		
		private String id;
		private String custNo;

		public String getId() {
			return id;
		}

		public void setId(String id) {
			this.id = id;
		}

		public String getCustNo() {
			return custNo;
		}

		public void setCustNo(String custNo) {
			this.custNo = custNo;
		}
	}


	public class UnifaunResponse implements Serializable {
		private static final long serialVersionUID = 1L;
		
		private String href;
		private List<UnifaunPdf> pdfs;
		public String getHref() {
			return href;
		}
		public void setHref(String href) {
			this.href = href;
		}
		public List<UnifaunPdf> getPdfs() {
			if(pdfs == null){
				pdfs = new Vector<UnifaunPdf>();
			}
			return pdfs;
		}
		public void setPdfs(List<UnifaunPdf> pdfs) {
			this.pdfs = pdfs;
		}
		
	}

	public class UnifaunPdf implements Serializable {
		private static final long serialVersionUID = 1L;
		
		private String href;

		public String getHref() {
			return href;
		}

		public void setHref(String href) {
			this.href = href;
		}
		
	}
}
