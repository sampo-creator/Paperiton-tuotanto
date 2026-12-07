package fi.edux;

import java.util.ArrayList;

import fi.edux.ReadTimeEventResponse.Data;
import fi.edux.ReadTimeEventResponse.DataObject;


public class ReadWorkTask {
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

	public ReadWorkTask() {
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
		private String Name;
		
		public float getID() {
			return ID;
		}
		public void setID(float id) {
			ID = id;
		}
		public String getName() {
			return Name;
		}
		public void setName(String name) {
			this.Name = name;
		}
		
	}
}
