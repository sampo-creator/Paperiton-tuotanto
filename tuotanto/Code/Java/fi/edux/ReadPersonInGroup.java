package fi.edux;

import java.util.ArrayList;

public class ReadPersonInGroup {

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

	public ReadPersonInGroup() {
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
		private String GroupID;
		private String PersonID;
		
		public float getID() {
			return ID;
		}
		public void setID(float id) {
			ID = id;
		}
		public String getGroupID() {
			return GroupID;
		}
		public void setGroupID(String groupID) {
			GroupID = groupID;
		}
		public String getPersonID() {
			return PersonID;
		}
		public void setPersonID(String personID) {
			PersonID = personID;
		}
		
	}
}
