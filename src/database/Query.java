package database;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Properties;

import org.apache.log4j.Logger;

public class Query {
	static Logger log = Logger.getLogger(Query.class);
	String sql;
	public Query(){
		//constructor method for query
	}
	
	public void setSQL(String sql){
		this.sql = sql;
	}
	public HashMap<Integer, HashMap<String, String>> executeAsMap(){
		HashMap<Integer, HashMap<String, String>> rtn = new HashMap<Integer, HashMap<String, String>>();
		Connection c = Connect.getConnection();
		try{
			Statement stmt = c.createStatement();
			ResultSet rs = stmt.executeQuery(this.sql);
			ResultSetMetaData rsmd = rs.getMetaData();
			//log.debug("Column count is " + rsmd.getColumnCount());
			int RowCount = 0;
			while (rs.next()){
				RowCount++;
				HashMap<String, String> thisRow = new HashMap<String, String>();
				for (int i = 1; i<=rsmd.getColumnCount(); i++){
					//log.debug("Column name: " + rsmd.getColumnName(i) + " is a " + rsmd.getColumnTypeName(i) + " which is type " + rsmd.getColumnType(i));
					thisRow.put(rsmd.getColumnName(i).toUpperCase(), rs.getString(rs.findColumn(rsmd.getColumnName(i))));
				}
				rtn.put(RowCount, thisRow);
			}
			rs.close();
			stmt.close();
			c.close();
		} catch (Exception e){
			e.printStackTrace();
		}
		return rtn;
	}
	public HashMap<String, ArrayList<Object>> execute(){
		HashMap<String, Object> rtn = new HashMap<String, Object>();
		HashMap<String, ArrayList<Object>> multiValues = new HashMap<String, ArrayList<Object>>();
		Connection c = Connect.getConnection();
		try{
			Statement stmt = c.createStatement();
			ResultSet rs = stmt.executeQuery(this.sql);
			ResultSetMetaData rsmd = rs.getMetaData();
			//log.debug("Column count is " + rsmd.getColumnCount());
			int RowCount = 0;
			while (rs.next()){
				RowCount++;
				for (int i = 1; i<=rsmd.getColumnCount(); i++){
					//log.debug("Column name: " + rsmd.getColumnName(i) + " is a " + rsmd.getColumnTypeName(i) + " which is type " + rsmd.getColumnType(i));
					if (rsmd.getColumnType(i) == java.sql.Types.VARCHAR){
						if (RowCount<2){
							rtn.put(rsmd.getColumnName(i).toUpperCase(), rs.getString(rs.findColumn(rsmd.getColumnName(i))));
							multiValues.put(rsmd.getColumnName(i).toUpperCase(), new ArrayList<Object>());
							multiValues.get(rsmd.getColumnName(i).toUpperCase()).add(RowCount-1, rs.getString(rs.findColumn(rsmd.getColumnName(i))));
						} else {
							//log.debug("Row = " + RowCount);
							multiValues.get(rsmd.getColumnName(i).toUpperCase()).add(RowCount-1, rs.getString(rs.findColumn(rsmd.getColumnName(i))));
						}
						//log.debug(rs.getString(rs.findColumn(rsmd.getColumnName(i))));
					}
					if (rsmd.getColumnType(i) == java.sql.Types.BOOLEAN){
						if (RowCount<2){
							rtn.put(rsmd.getColumnName(i), rs.getBoolean(rs.findColumn(rsmd.getColumnName(i))));
							multiValues.put(rsmd.getColumnName(i).toUpperCase(), new ArrayList<Object>());
							multiValues.get(rsmd.getColumnName(i).toUpperCase()).add(RowCount-1, rs.getBoolean(rs.findColumn(rsmd.getColumnName(i))));
						} else {
							//log.debug("Row = " + RowCount);
							multiValues.get(rsmd.getColumnName(i).toUpperCase()).add(RowCount-1, rs.getBoolean(rs.findColumn(rsmd.getColumnName(i))));
						}
						//log.debug(rs.getBoolean(rs.findColumn(rsmd.getColumnName(i))));
					}
					if (rsmd.getColumnType(i) == java.sql.Types.INTEGER){
						if (RowCount<2){
							rtn.put(rsmd.getColumnName(i).toUpperCase(), rs.getInt(rs.findColumn(rsmd.getColumnName(i))));
							multiValues.put(rsmd.getColumnName(i).toUpperCase(), new ArrayList<Object>());
							multiValues.get(rsmd.getColumnName(i).toUpperCase()).add(RowCount-1, rs.getInt(rs.findColumn(rsmd.getColumnName(i))));
						} else {
							//log.debug("Row = " + RowCount);
							multiValues.get(rsmd.getColumnName(i).toUpperCase()).add(RowCount-1, rs.getInt(rs.findColumn(rsmd.getColumnName(i))));
						}
						//log.debug(rs.getInt(rs.findColumn(rsmd.getColumnName(i))));
					}
				}
			}
			rs.close();
			stmt.close();
			c.close();
		return multiValues;
	} catch (SQLException e){
//		log.error("error getting data!", e);
		return null;
	} finally {
		try {
			if (!c.isClosed())c.close();
		} catch (SQLException e){
//			log.error("error closing db connection", e);
			return multiValues;
		}
	}
	}
	public static String[] getApps(boolean active_only, String group){
		Connection c = Connect.getConnection();
		Statement stmt;
		ArrayList<String> apps = new ArrayList<String>();
		String sql = "";
		if (active_only){
			if (group != null){
				sql = "select TEST_NAME from APP_TEST where TEST_NAME like '"+group+"%' and TEST_IS_ENABLED = 'TRUE'";
			} else {
				sql = "select TEST_NAME from APP_TEST where TEST_IS_ENABLED = 'TRUE'";
			}
		} else {
			if (group != null){
				sql = "select TEST_NAME from APP_TEST where TEST_NAME like '"+group+"%'";
			} else {
				sql = "select TEST_NAME from APP_TEST";
			}
		}
		try {
			stmt = c.createStatement();
			ResultSet rs = stmt.executeQuery(sql);
			while (rs.next()){
				apps.add(rs.getString(rs.findColumn("TEST_NAME")));
			}
			stmt.close();
			c.close();
		} catch (SQLException e) {
			e.printStackTrace();
			if (e.getMessage().toLowerCase().contains("not found")){
//				log.error("APP_TEST table not found");
			}
		}
		//System.out.println(apps.size());
		//System.out.println(envs.get(0));

		if (apps.size()<1){
			return null;
		}
		else {
			String[] applications = new String[apps.size()];
			applications = apps.toArray(applications);
			return applications;
		}
	}
	
	public static HashMap<String, Object> executeQuery(String sql) throws SQLException{
		Connection c = Connect.getConnection();
		HashMap<String, Object> result = new HashMap<String,Object>();
			Statement stmt = c.createStatement();
			ResultSet rs = stmt.executeQuery(sql);
			ResultSetMetaData rsmd = rs.getMetaData();
			//log.debug("Column count is " + rsmd.getColumnCount());
			while (rs.next()){
				for (int i = 1; i<=rsmd.getColumnCount(); i++){
					//log.debug("Column name: " + rsmd.getColumnName(i) + " is a " + rsmd.getColumnTypeName(i) + " which is type " + rsmd.getColumnType(i));
					if (rsmd.getColumnType(i) == java.sql.Types.VARCHAR){
						result.put(rsmd.getColumnName(i), rs.getString(rs.findColumn(rsmd.getColumnName(i))));
						//System.out.println(rs.getString(rs.findColumn(rsmd.getColumnName(i))));
					}
					if (rsmd.getColumnType(i) == java.sql.Types.BOOLEAN){
						result.put(rsmd.getColumnName(i), rs.getBoolean(rs.findColumn(rsmd.getColumnName(i))));
						//System.out.println(rs.getBoolean(rs.findColumn(rsmd.getColumnName(i))));
					}
					if (rsmd.getColumnType(i) == java.sql.Types.INTEGER){
						result.put(rsmd.getColumnName(i), rs.getInt(rs.findColumn(rsmd.getColumnName(i))));
						//System.out.println(rs.getInt(rs.findColumn(rsmd.getColumnName(i))));
					}
				}
			}
			rs.close();
			stmt.close();
			c.close();
//			log.debug("returning a hashmap of " + result.size() + " values");
			return result;

	}
	public static String getVersion() {
		Connection c = Connect.getConnection();
		Statement stmt2;
		String version = "0.0";
		try {
			stmt2 = c.createStatement();
			ResultSet rs2 = stmt2.executeQuery("select version from version where enddate is null");
			while (rs2.next()){
				String[] s = new String[2];
				for (int i=0;i<1;i++) {
					s[0]="APPMD.VERSION";
					s[1] = rs2.getString(1);
				}
				version=rs2.getString(1);
			}
			
			rs2.close();
			stmt2.close();
			c.close();
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		System.out.println("returning version " + version);
		return version;

	}
	public static HashMap<String, String[]> getProperties(){
		HashMap<String, String[]> p = new HashMap<String, String[]>();
		Connection c = Connect.getConnection();
		Statement stmt;
		try {
			stmt = c.createStatement();
			ResultSet rs = stmt.executeQuery("select data_name, data_value, DATA_TYPE, NOTE from misc_data");
			while (rs.next()){
				String[] s = new String[4];
				for (int i=0;i<4;i++) {
					s[i] = rs.getString(i+1);
				}
				p.put(s[0], s);
			}
			rs.close();
			stmt.close();
			Statement stmt2 = c.createStatement();
			ResultSet rs2 = stmt2.executeQuery("select version from version where enddate is null");
			while (rs2.next()){
				String[] s = new String[2];
				for (int i=0;i<1;i++) {
					s[0]="APPMD.VERSION";
					s[1] = rs2.getString(1);
				}
				System.getProperties().put(s[0], s);
			}
			rs2.close();
			stmt2.close();
			c.close();
			return p;
		} catch (SQLException e) {
			if (e.getMessage().contains("no such column")) {
				log.info("Rebuilding MISC_DATA table to latest version");
				String drop = "drop table MISC_DATA;";
				String build = "CREATE TABLE MISC_DATA (\n" + 
						"	DATA_NAME varchar(100) not null, \n" + 
						"	DATA_VALUE varchar(500) not null,\n" + 
						"	DATA_TYPE varchar(100) not null,\n" + 
						"	NOTE varchar(500),\n" + 
						"	primary key (data_name, data_value),\n" + 
						"	constraint Misc_data_nm_u unique (DATA_NAME)\n" + 
						");\n";
				String[] sqls = {"INSERT INTO MISC_DATA (DATA_NAME, DATA_VALUE, DATA_TYPE) values ('test.admin.protocol_list', 'HTTP|HTTPS|TCP|UDP','final');\n", 
						"INSERT INTO MISC_DATA (DATA_NAME, DATA_VALUE, DATA_TYPE) values ('test.admin.method_list', 'GET|POST','final');\n",
						"INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('test.authenticate.required','false','checkbox','require login for test setup');\n",
						"INSERT INTO misc_data (data_name, data_value, DATA_TYPE, NOTE) values ('test.auto.enabled','true','checkbox', 'Enables scheduled testing');\n",
						"INSERT INTO misc_data (data_name, data_value, DATA_TYPE, NOTE) values ('test.auto.interval','60','text', 'Scheduled test interval in minutes');\n",
						"INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('alert.default.email', '', 'text', 'default email for scheduled tests');\n", 
						"INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('alert.default.always','false','checkbox', 'whether or not to always send alerts to default');\n", 
						"INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('settings.authenticate.required','false','checkbox','require login for settings');\n",
						"INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('appmd.configured','false','final','flag to determine if redirect to settings is required');",
						"INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('APPMD.ENCRYPT.KEY', 'never gonna give you up', 'text', 'key for encrypting passwords');",
						"INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('mail.smtp.host', '', 'text', 'host for sending emails');",
						"INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('alert.mail.from', '', 'text', 'address that will be sending alerts');",
						"INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('log4j.rootLogger','INFO, file','text','')",
						"INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('log4j.appender.file','org.apache.log4j.RollingFileAppender','text','');",
						"INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('log4j.appender.file.File','C:\\Users\\Public\\Documents\\AppMD.log','text','');",
						"INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('log4j.appender.file.MaxFileSize','1000000','text','');",
						"INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('log4j.appender.file.MaxBackupIndex','10','text','');",
						"INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('log4j.appender.file.layout','org.apache.log4j.PatternLayout','text','');",
						"INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('log4j.appender.file.layout.ConversionPattern','%d{yyyy-MM-dd HH:mm:ss} %-5p %c{1}:%L - %m%n','text','');"};
				
				Create.execute(drop);
				Create.execute(build);
				for (String sql : sqls) {
					Create.execute(sql);
				}
				p = getProperties();
			} else {
				e.printStackTrace();
				return null;
			}
		}
			return p;
	}

	public static int getHistoryID() throws SQLException {
		Connection c = Connect.getConnection();
		Statement stmt = c.createStatement();
		ResultSet rs = stmt.executeQuery("select max(hist_id) from history");
		rs.next();

		int rtn = rs.getInt(1);
		stmt.close();
		c.close();
		return rtn;
	}
	
	public static String[] getTestGroups() throws SQLException {
		String sql = "select distinct(substr(trim(test_name),1,instr(trim(test_name)||' ',' ')-1)) from app_test";
		Connection c = Connect.getConnection();
		Statement stmt = c.createStatement();
		ResultSet rs = stmt.executeQuery(sql);
		ArrayList<String> rtn1 = new ArrayList<String>();
		while (rs.next()){
			rtn1.add(rs.getString(1));
		}
		rs.close();
		stmt.close();
		c.close();
		return rtn1.toArray(new String[rtn1.size()]);
	}
	public static String[] getHistoryDays() throws SQLException {
		String sql = "select distinct(strftime('%Y-%m-%d', runtime)) runtime from history order by runtime desc limit 30";
		Connection c = Connect.getConnection();
		Statement stmt = c.createStatement();
		ResultSet rs = stmt.executeQuery(sql);
		ArrayList<String> rtn1 = new ArrayList<String>();
		while (rs.next()){
			rtn1.add(rs.getString(1));
		}
		rs.close();
		stmt.close();
		c.close();
		return rtn1.toArray(new String[rtn1.size()]);
	}

	public static String[] getOnCallTeams() throws SQLException {
		// TODO Auto-generated method stub
		return new String[] {"POS System Administration", "POS 3rd Level Triage", "SAP Triage"};
	}
	
	public static ArrayList<HashMap<String, String>> getOnCallSchedule(String team) throws SQLException {
		String sql = "select p.f_name || p.l_name, p.phone_1, p.phone_2, p.email, s.role "
				+ "from on_call_schedule s join people p on s.person_id = p.id " 
				+ "where s.start_date < date(now, 'YYYYMMDD') and s.end_date > date(now, 'YYYYMMDD') "
				+ "and s.start_time < date(now, 'HHMM') and s.end_time > date(now, 'HHMM') "
				+ "and p.team = '"+team+"'";
		ArrayList<HashMap<String, String>> rtn = new ArrayList<HashMap<String, String>>();
		Connection c = Connect.getConnection();
		Statement stmt;
		try {
			stmt = c.createStatement();
			ResultSet rs = stmt.executeQuery(sql);
			while (rs.next()){
				HashMap<String, String> row = new HashMap<String, String>();
				String[] head = new String[] {"Name", "Phone 1" , "Phone 2", "E-Mail", "Role"};
				for (int i=0;i<head.length;i++) {
					row.put(head[i], rs.getString(i+1));
				}
				rtn.add(row);
			}
			rs.close();
			stmt.close();
			c.close();
			return rtn;
		} catch (SQLException sqle) {
			log.error("SQL Exception getting schedule: " + sqle.getMessage());
			log.error("Returning empty result");
			return rtn;
		}
/*		rtn.add(new HashMap<String, String>());
		rtn.add(new HashMap<String, String>());
		rtn.add(new HashMap<String, String>());
		rtn.get(0).put("Name", "Brian Morrison");
		rtn.get(0).put("Phone 1", "5135468099");
		rtn.get(0).put("Phone 2", "5137044448");
		rtn.get(0).put("Email", "bmorriso@luxotticaretail.com");
		rtn.get(0).put("Role", "Primary");
		rtn.get(1).put("Name", "Brain Morrison");
		rtn.get(1).put("Phone 1", "5135468099");
		rtn.get(1).put("Phone 2", "5137044448");
		rtn.get(1).put("Email", "bmorriso@luxotticaretail.com");
		rtn.get(1).put("Role", "Backup");
		rtn.get(2).put("Name", "Brianna Morrison");
		rtn.get(2).put("Phone 1", "5135468099");
		rtn.get(2).put("Phone 2", "5137044448");
		rtn.get(2).put("Role", "Manager");
		rtn.get(2).put("Email", "bmorriso@luxotticaretail.com");
		
		return rtn;*/
	}

	public static String[] getTeams() throws SQLException {
		String sql = "select distinct(team) from people";
		Connection c = Connect.getConnection();
		Statement stmt = c.createStatement();
		ResultSet rs = stmt.executeQuery(sql);
		ArrayList<String> rtn1 = new ArrayList<String>();
		while (rs.next()){
			rtn1.add(rs.getString(1));
		}
		// for testing until data is actually added
		rtn1.add("POS Administration");
		rs.close();
		stmt.close();
		c.close();
		return rtn1.toArray(new String[rtn1.size()]);
	}
}
