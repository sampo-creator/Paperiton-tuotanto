package fi.edux;

import java.util.ArrayList;

import fi.edux.ReadTimeEventResponse.Data;
import fi.edux.ReadTimeEventResponse.DataObject;

public class ReadPersonResponse {
	private String status;
	Data data;

	public String getStatus() {
		return status;
	}

	public Data getData() {
		return data;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public void setData(Data data) {
		this.data = data;
	}

	public ReadPersonResponse() {
		super();
	}

	public class Data {
		ArrayList<DataObject> rows = new ArrayList<DataObject>();

		public ArrayList<DataObject> getRows() {
			return rows;
		}

		public void setRows(ArrayList<DataObject> rows) {
			this.rows = rows;
		}

	}

	public class DataObject {
		private float ID;
		private String FirstName;
		private String LastName;
		private String IsWorkTimeRunning;
		private String Active;
		private String DivisionID;
	
		public float getID() {
			return ID;
		}
		public void setID(float id) {
			ID = id;
		}
		public String getFirstName() {
			return FirstName;
		}
		public void setFirstName(String firstName) {
			FirstName = firstName;
		}
		public String getLastName() {
			return LastName;
		}
		public void setLastName(String lastName) {
			LastName = lastName;
		}
		public String getIsWorkTimeRunning() {
			return IsWorkTimeRunning;
		}
		public void setIsWorkTimeRunning(String isWorkTimeRunning) {
			IsWorkTimeRunning = isWorkTimeRunning;
		}
		public String getActive() {
			return Active;
		}
		public void setActive(String active) {
			Active = active;
		}
		public String getDivisionID() {
			return DivisionID;
		}
		public void setDivisionID(String divisionID) {
			DivisionID = divisionID;
		}
		
		
	
		
		
	}
}
