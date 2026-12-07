package fi.edux;

import java.util.ArrayList;

public class ReadTimeEventResponse {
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

	public ReadTimeEventResponse() {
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
		private String Type;
		private String StartDatetime;
		private String EndDatetime;
		private String Elapse;
		private String WorkTaskID;
		private String GroupID;
//		private float DivisionID;
//		private float WorkID;
//		private float WorkPlaceID;
//		private float SiteID;
//		private float WorkCategoryID;
		private String PersonID;
//		private float CostPoolID;
//		private String InternalReference;
//		private String InternalAdditionalInformation;
//		private String ExternalAdditionalInformation;
//		private float EquipmentID;
//		private float TripMeterStart;
//		private float TripMeterEnd;
//		private float WorkTimeBreak;
//		private float BudgetWorkHours;
//		private float Kilometers;
//		private String Status;
		private String WorkShiftStatus;

		// Getter Methods

		public float getID() {
			return ID;
		}

		public String getWorkShiftStatus() {
			return WorkShiftStatus;
		}

		public void setWorkShiftStatus(String workShiftStatus) {
			WorkShiftStatus = workShiftStatus;
		}

		public String getGroupID() {
			return GroupID;
		}

		public void setGroupID(String groupID) {
			GroupID = groupID;
		}

		public String getElapse() {
			return Elapse;
		}

		public void setElapse(String elapse) {
			Elapse = elapse;
		}

		public String getWorkTaskID() {
			return WorkTaskID;
		}

		public void setWorkTaskID(String workTaskID) {
			WorkTaskID = workTaskID;
		}

		public String getType() {
			return Type;
		}

		public String getStartDatetime() {
			return StartDatetime;
		}

		public String getEndDatetime() {
			return EndDatetime;
		}

//		public float getDivisionID() {
//			return DivisionID;
//		}
//
//		public float getWorkID() {
//			return WorkID;
//		}
//
//		public float getWorkPlaceID() {
//			return WorkPlaceID;
//		}
//
//		public float getSiteID() {
//			return SiteID;
//		}
//
//		public float getWorkCategoryID() {
//			return WorkCategoryID;
//		}
//
		public String getPersonID() {
			return PersonID;
		}
//
//		public float getCostPoolID() {
//			return CostPoolID;
//		}
//
//		public String getInternalReference() {
//			return InternalReference;
//		}
//
//		public String getInternalAdditionalInformation() {
//			return InternalAdditionalInformation;
//		}
//
//		public String getExternalAdditionalInformation() {
//			return ExternalAdditionalInformation;
//		}
//
//		public float getEquipmentID() {
//			return EquipmentID;
//		}
//
//		public float getTripMeterStart() {
//			return TripMeterStart;
//		}
//
//		public float getTripMeterEnd() {
//			return TripMeterEnd;
//		}
//
//		public float getWorkTimeBreak() {
//			return WorkTimeBreak;
//		}
//
//		public float getBudgetWorkHours() {
//			return BudgetWorkHours;
//		}
//
//		public float getKilometers() {
//			return Kilometers;
//		}
//
//		public String getStatus() {
//			return Status;
//		}
//
//		public String getWorkShiftStatus() {
//			return WorkShiftStatus;
//		}

		// Setter Methods

		public void setID(float ID) {
			this.ID = ID;
		}

		public void setType(String Type) {
			this.Type = Type;
		}

		public void setStartDatetime(String StartDatetime) {
			this.StartDatetime = StartDatetime;
		}

		public void setEndDatetime(String EndDatetime) {
			this.EndDatetime = EndDatetime;
		}

//		public void setDivisionID(float DivisionID) {
//			this.DivisionID = DivisionID;
//		}
//
//		public void setWorkID(float WorkID) {
//			this.WorkID = WorkID;
//		}
//
//		public void setWorkPlaceID(float WorkPlaceID) {
//			this.WorkPlaceID = WorkPlaceID;
//		}
//
//		public void setSiteID(float SiteID) {
//			this.SiteID = SiteID;
//		}
//
//		public void setWorkCategoryID(float WorkCategoryID) {
//			this.WorkCategoryID = WorkCategoryID;
//		}
//
		public void setPersonID(String PersonID) {
			this.PersonID = PersonID;
		}
//
//		public void setCostPoolID(float CostPoolID) {
//			this.CostPoolID = CostPoolID;
//		}
//
//		public void setInternalReference(String InternalReference) {
//			this.InternalReference = InternalReference;
//		}
//
//		public void setInternalAdditionalInformation(
//				String InternalAdditionalInformation) {
//			this.InternalAdditionalInformation = InternalAdditionalInformation;
//		}
//
//		public void setExternalAdditionalInformation(
//				String ExternalAdditionalInformation) {
//			this.ExternalAdditionalInformation = ExternalAdditionalInformation;
//		}
//
//		public void setEquipmentID(float EquipmentID) {
//			this.EquipmentID = EquipmentID;
//		}
//
//		public void setTripMeterStart(float TripMeterStart) {
//			this.TripMeterStart = TripMeterStart;
//		}
//
//		public void setTripMeterEnd(float TripMeterEnd) {
//			this.TripMeterEnd = TripMeterEnd;
//		}
//
//		public void setWorkTimeBreak(float WorkTimeBreak) {
//			this.WorkTimeBreak = WorkTimeBreak;
//		}
//
//		public void setBudgetWorkHours(float BudgetWorkHours) {
//			this.BudgetWorkHours = BudgetWorkHours;
//		}
//
//		public void setKilometers(float Kilometers) {
//			this.Kilometers = Kilometers;
//		}
//
//		public void setStatus(String Status) {
//			this.Status = Status;
//		}
//
//		public void setWorkShiftStatus(String WorkShiftStatus) {
//			this.WorkShiftStatus = WorkShiftStatus;
//		}
	}
}