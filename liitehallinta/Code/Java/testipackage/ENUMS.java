package testipackage;

import fi.sentatel.notesorm.Interface_ENUMS;

public class ENUMS {

	
	public enum TAYSLASINEN implements Interface_ENUMS{
//		EI_TUNNISTETTU("Ei tunnistettu"),
		KYLLA("Kyllä"),
		EI("Ei");
		
		private final String text;
		
		private TAYSLASINEN(final String text){
			this.text = text;
		}

	    @Override
	    public String toString() {
	        return text;
	    }
	}
	
	public enum OVILUOKKA implements Interface_ENUMS{
		EI_TUNNISTETTU("Ei tunnistettu"),
		PANEELIOVI("Paneeliovi"),
		ULKO_OVI("Ulko-ovi"),
		SISAOVI("Sisäovi"),
		PARVEKEOVI("Parvekeovi"), 
		MUUT("Muut");
		
		private final String text;
		
		private OVILUOKKA(final String text){
			this.text = text;
		}

	    @Override
	    public String toString() {
	        return text;
	    }
	}
	
	public enum RAKENNE implements Interface_ENUMS{
		EI_TUNNISTETTU("Ei tunnistettu"),
		
		//paneeliovet
		MOKKIOVIRAKENNE("Mökkiovirakenne"),
		MASSIIVIPUURAKENNE("Massiivipuurakenne"),
		
		//ulko-ovet ja sisäovet
		BASIC_STRUCTURE("Basic structure"),
		ETURAKENNE("Eturakenne"),
		ETURAKENNE_PALO_OVI("Eturakenne, palo-ovi"),
		VAKIORAKENNE("Vakiorakenne"),
		KYTKETTY("Kytketty"),
		MATALAENERGIARAKENNE("Matalaenergiarakenne"),
		MATALAENERGIARAKENNE2("Matalaenergiarakenne2"),
		DESIBELIRAKENNE("Desibelirakenne"),
		PALO_EI30("Palo EI30-rakenne"),
		PASSIIVIRAKENNE("Passiivirakenne"),
		PASSIIVI_PLUS_RAKENNE("Passiivi+ rakenne"),
		KERROSTASO_OVI("Kerrostaso-oven rakenne"),
		//KER40("KER40 -rakenne"),
		CLT_KERROSPUUOVI("CLT-kerrospuuovi"),
		POA_UA("Parvekeovi- ulospäinaukeava"),
		POA_SA("Parvekeovi- sisäänpäinaukeava"),
		KAKSILEHTINEN_POA("2L-POA"),
		LIUKUOVI("Liukuoven rakenne"),
		VALIOVI("Välioven rakenne"),
		HARMONIE78MM("Harmonie78mm"), 
		
		//ikkuna
		EK_YLAIKKUNA("EK-yläikkuna"),
		EK_SIVUIKKUNA("EK-sivuikkuna"),
		VS_IKKUNA("VS-ikkuna"), 
		VS_IKKUNA_TASOLASI("VS-ikkuna tasolasi"), 
		
		//savunpoistoluukku
		SAVUNPOISTOLUUKKU("POA-rakenne"), 
		IKKUNARAKENNE("Ikkunarakenne"), 
		HARMONIE63MM("Harmonie 63mm"), 
		VALIOVI_DB("DB-väliovi"), 
		EI15_PALORAKENNE("EI15 -rakenne"), 
		MATALAENERGIARAKENNE_DEN("Matalaenergiarakenne (DEN)"),
		VAKIORAKENNE_DEN("Vakiorakenne (DEN)"), 
		KERROSTASO_OVI_40("KER40-rakenne"),
		KERROSTASO_OVI_77("KER77-rakenne");
		
		private final String text;
		
		private RAKENNE(final String text){
			this.text = text;
		}

	    @Override
	    public String toString() {
	        return text;
	    }
	}
	
	public enum KATISYYS implements Interface_ENUMS{
		TYHJA(""),
		EI_TUNNISTETTU("Ei tunnistettu"),
		OIKEA("Oikea"),
		VASEN("Vasen");
		
		private final String text;
		
		private KATISYYS(final String text){
			this.text = text;
		}

	    @Override
	    public String toString() {
	        return text;
	    }
	}
	
	public enum PARIOVITIETO implements Interface_ENUMS{
//		EI_TUNNISTETTU("Ei tunnistettu"),
		EI_PARIOVI(""),
		TASAJAKOINEN_PARIOVI("Pariovi"),
		LEVIKE("Levikkeellinen ovi");
		
		private final String text;
		
		private PARIOVITIETO(final String text){
			this.text = text;
		}

	    @Override
	    public String toString() {
	        return text;
	    }
	}
	
	public enum LASITUS implements Interface_ENUMS{
		EI_TUNNISTETTU("Ei tunnistettu"),
		KIRKAS("vakio kirkas"),
		STIPPOLYTE("vakio stippolyte"),
		EI_VALINTAA("ei lasityyppivalintaa"),
		SATIINI("vakio satiini");
		
		private final String text;

	    private LASITUS(final String text) {
	        this.text = text;
	    }

	    @Override
	    public String toString() {
	        return text;
	    }
	}
}
