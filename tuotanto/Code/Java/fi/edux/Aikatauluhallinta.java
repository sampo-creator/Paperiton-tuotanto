package fi.edux;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import lotus.domino.Database;
import lotus.domino.DateTime;
import lotus.domino.Document;
import lotus.domino.NotesException;
import lotus.domino.View;
import lotus.domino.ViewEntry;
import lotus.domino.ViewEntryCollection;
   

public class Aikatauluhallinta {
	private List<Date> holidays;
	public Aikatauluhallinta() {
		// TODO Auto-generated constructor stub
	}     
	public List<Date> getHolidays() {
		if (holidays==null) {
			holidays = new ArrayList<Date>();
			Basics p = new Basics();
			Database db = p.getDatabase();
			
			try {
				View vapaapaivat = db.getView("(vapaapaivat)");
				ViewEntryCollection vec = vapaapaivat.getAllEntries();
				ViewEntry tmpentry = null;
				ViewEntry entry = vec.getFirstEntry();
				while (entry != null) {
					if (entry.isDocument()) {
						Document tdoc = entry.getDocument();
						if (tdoc.hasItem("Pvm")) {
							DateTime dt = tdoc.getFirstItem("Pvm").getDateTimeValue();
							if (dt!=null) {
								Calendar cal = Calendar.getInstance();
								cal.setTime(dt.toJavaDate());
								cal.set(Calendar.HOUR_OF_DAY, 0);
								cal.set(Calendar.MINUTE, 0);
								cal.set(Calendar.SECOND, 0);
								cal.set(Calendar.MILLISECOND, 0);
								holidays.add(cal.getTime());
							}
						}

						tdoc.recycle();
						tdoc = null;
					}

					tmpentry = vec.getNextEntry(entry);
					entry.recycle();
					entry = tmpentry;
				}
				Basics.incinerate(vapaapaivat,vec);

			} catch (NotesException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

		}
		return holidays;
	}
	public void setHolidays(List<Date> holidays) {
		this.holidays = holidays;
	}
	public static long getBusinessDays(Date d1, Date d2) {
	    long diff = d2.getTime() - d1.getTime();
	    return TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
	}
	public static long getDifferenceDays(Date d1, Date d2) {
	    long diff = d2.getTime() - d1.getTime();
	    return TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
	}
	public Date lisaaTyopaivia(Date nollapaiva,int paivia, Aikatauluhallinta ath) {
		return lisaaTyopaivia(nollapaiva,paivia,ath,true);
	}
	public Date lisaaTyopaivia(Date nollapaiva,int paivia, Aikatauluhallinta ath, boolean huomioilomat) {
		
		if (nollapaiva==null) {
			return null;
		}
		
		List<Date> vapaat = new ArrayList<Date>();
		if (huomioilomat) {
			 vapaat =ath.getHolidays();
		}
		
		// get the current date without the hours, minutes, seconds and millis

		Calendar cal = Calendar.getInstance(Locale.GERMAN);
		cal.setMinimalDaysInFirstWeek(4);
		cal.setFirstDayOfWeek(Calendar.MONDAY);
		cal.setTime(nollapaiva);
		cal.set(Calendar.HOUR_OF_DAY, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);

		// iterate over the dates from now and check if each day is a business day
		boolean vahenna = false;
		if (paivia<0) {
			paivia=paivia*-1;
			vahenna = true;
		}
		int businessDayCounter = 0;
		while (businessDayCounter < paivia) {
			
			if (vahenna) {
				cal.add(Calendar.DAY_OF_YEAR, -1);
			} else {
				cal.add(Calendar.DAY_OF_YEAR, 1);
			}
			int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
			if (dayOfWeek != Calendar.SATURDAY && dayOfWeek != Calendar.SUNDAY && !vapaat.contains(cal.getTime())) {
				businessDayCounter++;
			}
			/*
			 * if (businessDayCounter == paivia) {
				dayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
				if (dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY || vapaat.contains(cal.getTime())) {
					if (businessDayCounter>=1) {
						businessDayCounter--; //estet‰‰n counterin meno miinukselle
					}
					
				}
			}
			 */

		}
		return cal.getTime();
	}
	 private boolean isVariableHoliday(Date date) {
		    Calendar calendar = Calendar.getInstance();
		    calendar.setTime(date);
		    calendar.set(Calendar.HOUR_OF_DAY, 0);
		    calendar.set(Calendar.MINUTE, 0);
		    calendar.set(Calendar.SECOND, 0);
		    calendar.set(Calendar.MILLISECOND, 0);
		    return (getHolidays().contains(calendar.getTime()));
		  
		  }
	public boolean isBusinessDay(Date date) {
	    Calendar calendar = Calendar.getInstance();
	    calendar.setTime(date);
	    int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
	    if (dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY) {
	      return false;
	    } else if (isVariableHoliday(date)) {
	      return false;
	    }
	    return true;
	  }
	
	  public int getBusinessDayCount(Date d1, Date d2)  {
		    Calendar calendar = Calendar.getInstance();
		    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
		    try {
		      d1 = formatter.parse(formatter.format(d1));
		      d2 = formatter.parse(formatter.format(d2));
		    } catch (ParseException ignore) {
		      // cannot happen
		    }
		    if (!isBusinessDay(d1) || !isBusinessDay(d2)) {
		      //throw new HolidayException("Input dates must be business days");
		    	
		    }
		    int businessDayCount = 0;
		    Date min = d1.before(d2) ? d1 : d2;
		    Date max = min.equals(d2) ? d1 : d2;
		    calendar.setTime(min);
		    while (calendar.getTime().before(max)) {
		      calendar.add(Calendar.DAY_OF_MONTH, 1);
		      if (isBusinessDay(calendar.getTime())) {
		        businessDayCount++;
		      }
		    }
		    if (d1.after(d2)) {
		    	return -businessDayCount;
		    }
		    return businessDayCount;
		  }
	
}
