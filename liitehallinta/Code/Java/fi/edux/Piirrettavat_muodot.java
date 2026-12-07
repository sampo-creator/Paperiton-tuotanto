package fi.edux;

import java.io.Serializable;

import testipackage.Ovi2;

import com.lowagie.text.pdf.PdfContentByte;

import fi.customer.notesorm.Apufunktiot;

public class Piirrettavat_muodot {

	private int x_nolla = 235;
//	private int y_nolla = 430;

	//kaikkien piirrettävien muotojen emoluokka
	public Piirrettavat_muodot() {
		super();
		// TODO Auto-generated constructor stub
	}

	public abstract class Piirrettava_muoto implements Serializable {
		private static final long serialVersionUID = 1L;

		private String valoaukkoid;
		private String elementin_nimi;
		private String muoto;
		public String alkuperainen_teksti;

		private double alkupiste_x;
		private double alkupiste_y;
		private double loppupiste_x;
		private double loppupiste_y;
		private double mitta;
		private double lasikorkeus;
		private double lasileveys;

		public void setLasikorkeus(double lasikorkeus) {
			this.lasikorkeus = lasikorkeus;
		}

		public void setLasileveys(double lasileveys) {
			this.lasileveys = lasileveys;
		}

		public double getMitta() {
			return mitta;
		}

		public void setMitta(double mitta) {
			this.mitta = mitta;
		}

		public String getValoaukkoid() {
			if(valoaukkoid == null){
				valoaukkoid = "";
			}
			return valoaukkoid;
		}

		public void setValoaukkoid(String valoaukkoid) {
			this.valoaukkoid = valoaukkoid;
		}

		public String getAlkuperainen_teksti() {
			if(alkuperainen_teksti == null){
				alkuperainen_teksti = "";
			}
			return alkuperainen_teksti;
		}

		public void setAlkuperainen_teksti(String alkuperainen_teksti) {
			this.alkuperainen_teksti = alkuperainen_teksti;
		}

		public double getLasikorkeus() {
			return this.lasikorkeus;
		}
		public double getLasileveys() {
			return this.lasileveys;
		}
		
		public double getAlkupiste_x() {
			return alkupiste_x;
		}

		public double getAlkupiste_y() {
			return alkupiste_y;
		}

		public double getLoppupiste_x() {
			return loppupiste_x;
		}

		public double getLoppupiste_y() {
			return loppupiste_y;
		}

		public void setAlkupiste_x(double alkupiste_x) {
			this.alkupiste_x = alkupiste_x;
		}

		public void setAlkupiste_y(double alkupiste_y) {
			this.alkupiste_y = alkupiste_y;
		}

		public void setLoppupiste_x(double loppupiste_x) {
			this.loppupiste_x = loppupiste_x;
		}

		public void setLoppupiste_y(double loppupiste_y) {
			this.loppupiste_y = loppupiste_y;
		}
		
		public String getMuoto() {
			if(muoto == null){
				muoto = "";
			}
			return muoto;
		}

		public void setMuoto(String muoto) {
			this.muoto = muoto;
		}

		public String getElementin_nimi() {
			if(elementin_nimi == null){
				elementin_nimi = "";
			}
			return elementin_nimi;
		}

		public void setElementin_nimi(String elementin_nimi) {
			this.elementin_nimi = elementin_nimi;
		}

		public abstract void piirra(PdfContentByte canvas, int y_nolla);
		
		public void laske_ja_aseta_mitta_x_koordinaateista(Ovi2 ovi, double muuntosuhde){
			this.setAlkupiste_x(muuntosuhde * ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu").getDoubleValue());
			this.setLoppupiste_x(
					muuntosuhde
					*
					(ovi.getDokumentin_kentat().get("ovilehden_leveys").getDoubleValue()
					-
					ovi.getDokumentin_kentat().get("runkopuun_leveys_pystypuu").getDoubleValue())
			);
		}
		
		public void laske_ja_aseta_mitta_y_koordinaateista(Ovi2 ovi){
			this.setMitta(Math.abs(this.getAlkupiste_y() - this.getLoppupiste_y()));
		}
		
		public Piirrettava_muoto kopioi(){
			try{
				Piirrettava_muoto kopio = Apufunktiot.valitse_piirrettava_muoto(this.getMuoto());
				kopio.setAlkuperainen_teksti(this.getAlkuperainen_teksti());
				kopio.setElementin_nimi(this.getElementin_nimi());
				kopio.setValoaukkoid(this.getValoaukkoid());
				kopio.setMitta(this.getMitta());
				kopio.setMuoto(this.getMuoto());
				return kopio;
			}
			catch(Exception e){
				e.printStackTrace();
			}
			return null;
		}

		//rakentaja

		public Piirrettava_muoto(){
			
		}
	}
	
	public class Erikoislasi_Kauko extends Piirrettava_muoto implements Serializable {
		private static final long serialVersionUID = 1L;

		@Override
		public void piirra(PdfContentByte canvas, int y_nolla) {
			
			double ylaosan_koko = 8;

			canvas.moveTo((float)(x_nolla + this.getAlkupiste_x()), (float)(y_nolla + this.getAlkupiste_y() - ylaosan_koko));
			canvas.lineTo((float)(x_nolla + this.getAlkupiste_x()), (float)(y_nolla + this.getLoppupiste_y()));
			canvas.lineTo((float)(x_nolla + this.getLoppupiste_x()), (float)(y_nolla + this.getLoppupiste_y()));
			canvas.lineTo((float)(x_nolla + this.getLoppupiste_x()), (float)(y_nolla + this.getAlkupiste_y() - ylaosan_koko));

			canvas.arc((float) (x_nolla + this.getAlkupiste_x()), (float)(y_nolla + this.getAlkupiste_y() - ylaosan_koko*2), (float)(x_nolla + this.getLoppupiste_x()), (float)(y_nolla + this.getAlkupiste_y()), (float) 0, (float) (180));	
			
			canvas.stroke();
		}

		public Erikoislasi_Kauko() {
			// TODO Auto-generated constructor stub
		}
	}

	
	public class Vaakarunkopuu extends Piirrettava_muoto implements Serializable {
		private static final long serialVersionUID = 1L;

		@Override
		public void piirra(PdfContentByte canvas, int y_nolla) {
			
			canvas.moveTo((float)(x_nolla + this.getAlkupiste_x()), (float)(y_nolla +  + this.getAlkupiste_y()));
			canvas.lineTo((float)(x_nolla + this.getLoppupiste_x()), (float)(y_nolla +  + this.getAlkupiste_y()));
			canvas.moveTo((float)(x_nolla + this.getAlkupiste_x()), (float)(y_nolla +  + this.getLoppupiste_y()));
			canvas.lineTo((float)(x_nolla + this.getLoppupiste_x()), (float)(y_nolla +  + this.getLoppupiste_y()));
			canvas.stroke();
		}

		public Vaakarunkopuu() {
			// TODO Auto-generated constructor stub
		}
	}

	
	public class Pystyrunkopuu extends Piirrettava_muoto implements Serializable {
		private static final long serialVersionUID = 1L;

		@Override
		public void piirra(PdfContentByte canvas, int y_nolla) {
			
			canvas.moveTo((float)(x_nolla + this.getAlkupiste_x()), (float)(y_nolla +  + this.getAlkupiste_y()));
			canvas.lineTo((float)(x_nolla + this.getAlkupiste_x()), (float)(y_nolla +  + this.getLoppupiste_y()));
			canvas.moveTo((float)(x_nolla + this.getLoppupiste_x()), (float)(y_nolla +  + this.getAlkupiste_y()));
			canvas.lineTo((float)(x_nolla + this.getLoppupiste_x()), (float)(y_nolla +  + this.getLoppupiste_y()));
			canvas.stroke();
		}

		public Pystyrunkopuu() {
			// TODO Auto-generated constructor stub
		}
	}
	
	public class Nelio_45_astetta extends Piirrettava_muoto implements Serializable {
		private static final long serialVersionUID = 1L;

		@Override
		public void piirra(PdfContentByte canvas, int y_nolla) {
			
			double puolikas_sivu = (this.getLoppupiste_y() - this.getAlkupiste_y()) / 2;
			double siirtyma = puolikas_sivu;
			double vertailuerotus = this.getAlkupiste_x() - this.getLoppupiste_x() - siirtyma;
			if(siirtyma < vertailuerotus - 1){
				siirtyma = -siirtyma;
			}
			
			canvas.moveTo((float)(x_nolla + this.getAlkupiste_x()), (float)(y_nolla +  + this.getAlkupiste_y() + puolikas_sivu));
			canvas.lineTo((float)(x_nolla + this.getAlkupiste_x() - siirtyma), (float)(y_nolla +  + this.getLoppupiste_y()));
			canvas.lineTo((float)(x_nolla + this.getLoppupiste_x()), (float)(y_nolla +  + this.getAlkupiste_y() + puolikas_sivu));
			canvas.lineTo((float)(x_nolla + this.getAlkupiste_x() - siirtyma), (float)(y_nolla +  + this.getAlkupiste_y()));
			canvas.lineTo((float)(x_nolla + this.getAlkupiste_x()), (float)(y_nolla +  + this.getAlkupiste_y() + puolikas_sivu));
			canvas.stroke();
		}

		public Nelio_45_astetta() {
			// TODO Auto-generated constructor stub
		}
	}
	
	public class Puolisuunnikas_pystyssa extends Piirrettava_muoto implements Serializable {
		private static final long serialVersionUID = 1L;

		@Override
		public void piirra(PdfContentByte canvas, int y_nolla) {
			
			double vaaka_sivu = this.getLoppupiste_x() - this.getAlkupiste_x();
			double siirtyma = Math.abs(vaaka_sivu);
//			double vertailuerotus = this.getAlkupiste_x() - this.getLoppupiste_x() - siirtyma;
//			if(siirtyma < vertailuerotus - 1){
//				siirtyma = -siirtyma;
//			}
			
			canvas.moveTo((float)(x_nolla + this.getAlkupiste_x() + vaaka_sivu), (float)(y_nolla + this.getAlkupiste_y() - siirtyma));
			canvas.lineTo((float)(x_nolla + this.getAlkupiste_x() + vaaka_sivu), (float)(y_nolla + this.getLoppupiste_y() + siirtyma));
			canvas.lineTo((float)(x_nolla + this.getAlkupiste_x()), (float)(y_nolla + this.getLoppupiste_y()));
			canvas.lineTo((float)(x_nolla + this.getAlkupiste_x()), (float)(y_nolla + this.getAlkupiste_y()));
			canvas.lineTo((float)(x_nolla + this.getAlkupiste_x() + vaaka_sivu), (float)(y_nolla + this.getAlkupiste_y() - siirtyma));
		
			canvas.stroke();
		}

		public Puolisuunnikas_pystyssa() {
			// TODO Auto-generated constructor stub
		}
	}
	
	public class Melheim extends Piirrettava_muoto implements Serializable {
		private static final long serialVersionUID = 1L;

		@Override
		public void piirra(PdfContentByte canvas, int y_nolla) {
			
			double vaaka_sivun_osa = (this.getLoppupiste_x() - this.getAlkupiste_x()) / 2;
			double siirtyma = Math.abs(vaaka_sivun_osa);
//			double vertailuerotus = this.getAlkupiste_x() - this.getLoppupiste_x() - siirtyma;
//			if(siirtyma < vertailuerotus - 1){
//				siirtyma = -siirtyma;
//			}
			
			canvas.moveTo((float)(x_nolla + this.getAlkupiste_x()), (float)(y_nolla + this.getAlkupiste_y() - siirtyma));
			canvas.lineTo((float)(x_nolla + this.getAlkupiste_x()), (float)(y_nolla + this.getLoppupiste_y() + siirtyma));
			canvas.lineTo((float)(x_nolla + this.getAlkupiste_x() + vaaka_sivun_osa), (float)(y_nolla + this.getLoppupiste_y()));
//			canvas.lineTo((float)(x_nolla + this.getAlkupiste_x() + 2*vaaka_sivun_osa), (float)(y_nolla + this.getLoppupiste_y()));
			canvas.lineTo((float)(x_nolla + this.getLoppupiste_x()), (float)(y_nolla + this.getLoppupiste_y() + siirtyma));
			canvas.lineTo((float)(x_nolla + this.getLoppupiste_x()), (float)(y_nolla + this.getAlkupiste_y() - siirtyma));
//			canvas.lineTo((float)(x_nolla + this.getAlkupiste_x() + 2*vaaka_sivun_osa), (float)(y_nolla + this.getAlkupiste_y()));
			canvas.lineTo((float)(x_nolla + this.getAlkupiste_x() + vaaka_sivun_osa), (float)(y_nolla + this.getAlkupiste_y()));
			canvas.lineTo((float)(x_nolla + this.getAlkupiste_x()), (float)(y_nolla + this.getAlkupiste_y() - siirtyma));
			
			canvas.stroke();
		}

		public Melheim() {
			// TODO Auto-generated constructor stub
		}
	}
	
	public class Suorakulmio extends Piirrettava_muoto implements Serializable {
		private static final long serialVersionUID = 1L;

		@Override
		public void piirra(PdfContentByte canvas, int y_nolla) {
			
			double suorakulmion_leveys = this.getLoppupiste_x() - this.getAlkupiste_x();
			double suorakulmion_korkeus = this.getLoppupiste_y() - this.getAlkupiste_y();

		
			canvas.rectangle((float) (x_nolla + this.getAlkupiste_x()), (float)(y_nolla + this.getAlkupiste_y()), (float) suorakulmion_leveys, (float) suorakulmion_korkeus);	
			canvas.stroke();
		}

		public Suorakulmio() {
			// TODO Auto-generated constructor stub
		}
	}
	
	public class Puoliellipsi1 extends Piirrettava_muoto implements Serializable {
		private static final long serialVersionUID = 1L;

		@Override
		public void piirra(PdfContentByte canvas, int y_nolla) {
			double korkeus = this.getAlkupiste_y() - this.getLoppupiste_y();
			
			canvas.arc((float) (x_nolla + this.getAlkupiste_x()), (float)(y_nolla + this.getAlkupiste_y()), (float)(x_nolla + this.getLoppupiste_x()), (float)(y_nolla + this.getAlkupiste_y() - 2 * korkeus), (float) 0, (float) 180);	
			canvas.moveTo((float) (x_nolla + this.getAlkupiste_x()), (float) (y_nolla + this.getAlkupiste_y() - korkeus));
			canvas.lineTo((float) (x_nolla + this.getLoppupiste_x()), (float) (y_nolla + this.getAlkupiste_y() - korkeus));
			canvas.stroke();
		}

		public Puoliellipsi1() {
			// TODO Auto-generated constructor stub
		}
	}
	
	public class Puoliympyra extends Piirrettava_muoto implements Serializable {
		private static final long serialVersionUID = 1L;

		@Override
		public void piirra(PdfContentByte canvas, int y_nolla) {
			double korkeus = this.getAlkupiste_y() - this.getLoppupiste_y();
			
			canvas.arc((float) (x_nolla + this.getAlkupiste_x()), (float)(y_nolla + this.getAlkupiste_y()), (float)(x_nolla + this.getLoppupiste_x()), (float)(y_nolla + this.getAlkupiste_y() - 2 * korkeus), (float) 0, (float) 180);	
			canvas.moveTo((float) (x_nolla + this.getAlkupiste_x()), (float) (y_nolla + this.getAlkupiste_y() - korkeus));
			canvas.lineTo((float) (x_nolla + this.getLoppupiste_x()), (float) (y_nolla + this.getAlkupiste_y() - korkeus));
			canvas.stroke();
		}

		public Puoliympyra() {
			// TODO Auto-generated constructor stub
		}
	}
	
	public class Ympyra extends Piirrettava_muoto implements Serializable {
		private static final long serialVersionUID = 1L;

		@Override
		public void piirra(PdfContentByte canvas, int y_nolla) {
			
			canvas.arc((float) (x_nolla + this.getAlkupiste_x()), (float)(y_nolla + this.getAlkupiste_y()), (float)(x_nolla + this.getLoppupiste_x()), (float)(y_nolla + this.getLoppupiste_y()), (float) 0, (float) 360);	
			canvas.stroke();
		}

		public Ympyra() {
			// TODO Auto-generated constructor stub
		}
	}
	
	public class Suora_pystykatkoviiva_paatymerkeilla_teksti_vasemmalla extends Piirrettava_muoto implements Serializable {
		private static final long serialVersionUID = 1L;

		@Override
		public void piirra(PdfContentByte canvas, int y_nolla){
			
			//piirretään teksti keskitetysti	
			String teksti = Formatointi.format3(this.getMitta());
			int tekstin_pituus = (int)((double)(teksti.length())*(double)(1.9));
			float x_sijainti = (float) (x_nolla + this.getAlkupiste_x() - 3);
			float y_sijainti = y_nolla + (float)((this.getLoppupiste_y() + this.getAlkupiste_y())/2) - tekstin_pituus;
			Piirto3.kirjoita_string_pysty(canvas, x_sijainti, y_sijainti, teksti);
			
			//piirretään päätymerkit
			canvas.moveTo((int) (x_nolla + this.getAlkupiste_x() - 2), (int) (y_nolla + this.getAlkupiste_y()));
			canvas.lineTo((int) (x_nolla + this.getAlkupiste_x() + 2), (int) (y_nolla + this.getAlkupiste_y()));
			canvas.moveTo((int) (x_nolla + this.getAlkupiste_x() - 2), (int) (y_nolla + this.getLoppupiste_y()));
			canvas.lineTo((int) (x_nolla + this.getAlkupiste_x() + 2), (int) (y_nolla + this.getLoppupiste_y()));
			canvas.stroke();
			
			canvas.saveState();
            canvas.setLineWidth(1);
            canvas.setLineDash(1, 1, 0);
			
			//piirretään viiva
			canvas.moveTo((int) (x_nolla + this.getAlkupiste_x()), (int) (y_nolla + this.getAlkupiste_y()));
			canvas.lineTo((int) (x_nolla + this.getLoppupiste_x()), (int) (y_nolla + this.getLoppupiste_y()));
			canvas.stroke();
			
			canvas.restoreState();
		}

		public Suora_pystykatkoviiva_paatymerkeilla_teksti_vasemmalla() {
			// TODO Auto-generated constructor stub
		}
	}

	
	public class Suora_vaakakatkoviiva_paatymerkeilla extends Piirrettava_muoto implements Serializable {
		private static final long serialVersionUID = 1L;

		@Override
		public void piirra(PdfContentByte canvas, int y_nolla){
			
			//piirretään teksti keskitetysti	
			String teksti = Formatointi.format3(this.getMitta());
			int tekstin_pituus = (int)((double)(teksti.length())*(double)(1.9));
			float x_sijainti = x_nolla + (float)((this.getAlkupiste_x() + this.getLoppupiste_x())/2) - tekstin_pituus;
			float y_sijainti = (float) (y_nolla + this.getAlkupiste_y() - 9);
//			float y_sijainti = y_nolla + this.getAlkupiste_y();
			Piirto3.kirjoita_string_vaaka(canvas, x_sijainti, y_sijainti, teksti);
			
			//piirretään päätymerkit
			canvas.moveTo((int) (x_nolla + this.getAlkupiste_x()), (int) (y_nolla + this.getAlkupiste_y() - 2));
			canvas.lineTo((int) (x_nolla + this.getAlkupiste_x()), (int) (y_nolla + this.getAlkupiste_y() + 2));
			canvas.moveTo((int) (x_nolla + this.getLoppupiste_x()), (int) (y_nolla + this.getAlkupiste_y() - 2));
			canvas.lineTo((int) (x_nolla + this.getLoppupiste_x()), (int) (y_nolla + this.getAlkupiste_y() + 2));
			canvas.stroke();
			
			canvas.saveState();
            canvas.setLineWidth(1);
            canvas.setLineDash(1, 1, 0);
			
			//piirretään viiva
			canvas.moveTo((int) (x_nolla + this.getAlkupiste_x()), (int) (y_nolla + this.getAlkupiste_y()));
			canvas.lineTo((int) (x_nolla + this.getLoppupiste_x()), (int) (y_nolla + this.getLoppupiste_y()));
			canvas.stroke();
			
			canvas.restoreState();
		}

		public Suora_vaakakatkoviiva_paatymerkeilla() {
			// TODO Auto-generated constructor stub
		}
	}
}
