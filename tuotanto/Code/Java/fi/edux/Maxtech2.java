package fi.edux;

import java.io.Serializable;
import java.util.List;
import java.util.Vector;

import com.google.gson.annotations.SerializedName;

public class Maxtech2 implements Serializable{
	private static final long serialVersionUID = 1L;

	public class EndDatetime {
		public List<String> less_than_or_equal;

		public List<String> getLess_than_or_equal() {
			return less_than_or_equal;
		}

		public void setLess_than_or_equal(List<String> less_than_or_equal) {
			this.less_than_or_equal = less_than_or_equal;
		}

		public EndDatetime() {
			super();
			this.setLess_than_or_equal(new Vector<String>());
		}

	}

	public class StartDatetime {
		public List<String> greater_than_or_equal;

		public List<String> getGreater_than_or_equal() {
			return greater_than_or_equal;
		}

		public void setGreater_than_or_equal(
				List<String> greater_than_or_equal) {
			this.greater_than_or_equal = greater_than_or_equal;
		}

		public StartDatetime() {
			super();
			this.setGreater_than_or_equal(new Vector<String>());
		}

	}

	public class Filter {
		public List<StartDatetime> startDatetime;
		public List<EndDatetime> endDatetime;
		public String status;
		public List<Integer> personID;
		public String type;
		public String workShiftStatus;

		public List<StartDatetime> getStartDatetime() {
			return startDatetime;
		}

		public void setStartDatetime(List<StartDatetime> startDatetime) {
			this.startDatetime = startDatetime;
		}

		public List<EndDatetime> getEndDatetime() {
			return endDatetime;
		}

		public void setEndDatetime(List<EndDatetime> endDatetime) {
			this.endDatetime = endDatetime;
		}

		public String getStatus() {
			return status;
		}

		public void setStatus(String status) {
			this.status = status;
		}

		public List<Integer> getPersonID() {
			return personID;
		}

		public void setPersonID(List<Integer> personID) {
			this.personID = personID;
		}

		public String getType() {
			return type;
		}

		public void setType(String type) {
			this.type = type;
		}

		public String getWorkShiftStatus() {
			return workShiftStatus;
		}

		public void setWorkShiftStatus(String workShiftStatus) {
			this.workShiftStatus = workShiftStatus;
		}

		public Filter() {
			super();
//			this.setStartDatetime(new Vector<StartDatetime>());
//			this.setEndDatetime(new Vector<EndDatetime>());
//			this.setPersonID(new Vector<Integer>());
		}

	}

	public class Work_task {
		public String public_api_key;
		public List<String> fields;
		public String getPublic_api_key() {
			return public_api_key;
		}
		public void setPublic_api_key(String public_api_key) {
			this.public_api_key = public_api_key;
		}
		public List<String> getFields() {
			return fields;
		}
		public void setFields(List<String> fields) {
			this.fields = fields;
		}
		public Work_task() {
			super();
			this.setFields(new Vector<String>());
		}
	}

	public class ReadPerson {
		public String public_api_key;
		public String action;
		public List<String> fields;
		public List<Filter> filters;

		public String getPublic_api_key() {
			return public_api_key;
		}

		public void setPublic_api_key(String public_api_key) {
			this.public_api_key = public_api_key;
		}

		public List<String> getFields() {
			return fields;
		}

		public void setFields(List<String> fields) {
			this.fields = fields;
		}

		public List<Filter> getFilters() {
			return filters;
		}

		public void setFilters(List<Filter> filters) {
			this.filters = filters;
		}

		public String getAction() {
			return action;
		}

		public void setAction(String action) {
			this.action = action;
		}

		public ReadPerson() {
			super();
			this.setFields(new Vector<String>());
			this.setFilters(new Vector<Filter>());
		}
	}

	public class ReadTimeEvent {
		public String public_api_key;
		public List<String> fields;
		public List<Filter> filters;

		public String getPublic_api_key() {
			return public_api_key;
		}

		public void setPublic_api_key(String public_api_key) {
			this.public_api_key = public_api_key;
		}

		public List<String> getFields() {
			return fields;
		}

		public void setFields(List<String> fields) {
			this.fields = fields;
		}

		public List<Filter> getFilters() {
			return filters;
		}

		public void setFilters(List<Filter> filters) {
			this.filters = filters;
		}

		public ReadTimeEvent() {
			super();
			this.setFields(new Vector<String>());
			this.setFilters(new Vector<Filter>());
		}
	}

	public class On{
	    public String column;
	    public Value value;
		public String getColumn() {
			return column;
		}
		public void setColumn(String column) {
			this.column = column;
		}
		public Value getValue() {
			return value;
		}
		public void setValue(Value value) {
			this.value = value;
		}
	    
	}
	public class Value{
	    public String column;

		public String getColumn() {
			return column;
		}

		public void setColumn(String column) {
			this.column = column;
		}
	    
	}
	public class Join {

	    public String type;
	    public String table;
	    public List<On> on;
	    
		public String getType() {
			return type;
		}
		public void setType(String type) {
			this.type = type;
		}
		public String getTable() {
			return table;
		}
		public void setTable(String table) {
			this.table = table;
		}
		public List<On> getOn() {
			return on;
		}
		public void setOn(List<On> on) {
			this.on = on;
		}
		public Join() {
			super();
			this.setOn(new Vector<On>());
			// TODO Auto-generated constructor stub
		}
	    
	}
	
	public class Person_group{
		private String name;
		private String ID;

		public String getID() {
			return ID;
		}

		public void setID(String id) {
			ID = id;
		}

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}
		
	}
	
	public class Filter2 {
	    private Person_group person_group;

		public Person_group getPerson_group() {
			return person_group;
		}

		public void setPerson_group(Person_group person_group) {
			this.person_group = person_group;
		}
	   
	}

	public class ReadTimeEvent2 {
		public String public_api_key;
		public List<String> fields;
		public List<Join> joins;
		public List<Filter2> filters;

		public String getPublic_api_key() {
			return public_api_key;
		}

		public void setPublic_api_key(String public_api_key) {
			this.public_api_key = public_api_key;
		}

		public List<String> getFields() {
			return fields;
		}

		public void setFields(List<String> fields) {
			this.fields = fields;
		}

		public List<Filter2> getFilters() {
			return filters;
		}

		public void setFilters(List<Filter2> filters) {
			this.filters = filters;
		}

		public List<Join> getJoins() {
			return joins;
		}

		public void setJoins(List<Join> joins) {
			this.joins = joins;
		}

		public ReadTimeEvent2() {
			super();
			this.setFields(new Vector<String>());
			this.setFilters(new Vector<Filter2>());
			this.setJoins(new Vector<Join>());
		}
	}
	
	public class Data2{
	    public List<Row2> rows;

		public List<Row2> getRows() {
			return rows;
		}

		public void setRows(List<Row2> rows) {
			this.rows = rows;
		}

		public Data2() {
			super();
			this.setRows(new Vector<Row2>());
		}
	    
	}

	public class EmployeeList{
	    public String status;
	    public Data2 data;
		public String getStatus() {
			return status;
		}
		public void setStatus(String status) {
			this.status = status;
		}
		public Data2 getData() {
			return data;
		}
		public void setData(Data2 data) {
			this.data = data;
		}
	    
	}

	public class Row2{
	    public String ID;
	    public String FirstName;
	    public String LastName;
	    public String EmployeeNumber;
	    public String Active;
	    @SerializedName("person_group.Name")
	    public String person_group;
	    
		public String getID() {
			return ID;
		}
		public void setID(String id) {
			ID = id;
		}
		public String getPerson_group() {
			return person_group;
		}
		public void setPerson_group(String person_group) {
			this.person_group = person_group;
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
		public String getEmployeeNumber() {
			return EmployeeNumber;
		}
		public void setEmployeeNumber(String employeeNumber) {
			EmployeeNumber = employeeNumber;
		}
		public String getActive() {
			return Active;
		}
		public void setActive(String active) {
			Active = active;
		}

	    
	}
	public class WorkTaskRow {
		public String ID;
		public String Name;

		public String getID() {
			return ID;
		}

		public void setID(String id) {
			ID = id;
		}

		public String getName() {
			return Name;
		}

		public void setName(String name) {
			Name = name;
		}
	}

	public class WorkTaskData {
		public List<WorkTaskRow> rows;

		public List<WorkTaskRow> getRows() {
			return rows;
		}

		public void setRows(List<WorkTaskRow> rows) {
			this.rows = rows;
		}

		public WorkTaskData() {
			super();
			this.setRows(new Vector<WorkTaskRow>());
		}
	}

	public class WorkTaskList {
		public String status;
		public WorkTaskData data;

		public String getStatus() {
			return status;
		}

		public void setStatus(String status) {
			this.status = status;
		}

		public WorkTaskData getData() {
			return data;
		}

		public void setData(WorkTaskData data) {
			this.data = data;
		}
	}
	
}
