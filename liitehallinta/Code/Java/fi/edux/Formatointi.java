package fi.edux;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Formatointi {

	public static String format1(Double arvo){
		DecimalFormat df2 = new DecimalFormat("#.###"); 
		return df2.format(arvo);
	}
	public static String format2(Double arvo){
		DecimalFormat df2 = new DecimalFormat("0.00"); 
		return df2.format(arvo);
	}
	public static String format3(Double arvo){
		DecimalFormat df2 = new DecimalFormat("0.#"); 
		return df2.format(arvo);
	}
	public static String format4(Double arvo){
		DecimalFormat df2 = new DecimalFormat("#"); 
		return df2.format(arvo);
	}
	public static String format5(Double arvo){
		DecimalFormat df2 = new DecimalFormat("#,###"); 
		return df2.format(arvo);
	}
	

	public static String dateformat1(Date date){
		SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
		return sdf.format(date);
	}
}
