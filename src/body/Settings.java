package body;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Properties;

import org.apache.log4j.Logger;

import database.Connect;
import database.Query;

public class Settings {
	static HashMap<String, String[]> props = new HashMap<String, String[]>();
	private Logger log = Logger.getLogger(this.getClass());
	public Settings() {
		props = Query.getProperties();
	}
	
	public void put(String key, String[] value){
		props.put(key, value);
	}
	public String[] get(String key){
		return props.get(key);
	}
	public String[] getKeyArray(){
		String[] keys = props.keySet().toArray(new String[props.keySet().size()]);
		Arrays.sort(keys);
		return keys;
	}
	
	public Properties getProperties() {
		Properties p = new Properties();
		String[] keys = props.keySet().toArray(new String[props.size()]);
		for (String key : keys) {
			//log.debug(key + ": " + props.get(key)[1]);
			p.put(key, props.get(key)[1]);
		}
		p.put("jsse.enableSNIExtension", "false");
		return p;
	}
	public boolean Save(){
		boolean rtn = false;

		

		//Get a list of keys
		String[] keys = props.keySet().toArray(new String[props.size()]);
		for (String key : keys){
			String sql = "insert or replace into MISC_DATA (data_name, data_value, DATA_TYPE, NOTE) values (";
			String values = "";
			String[] v = props.get(key);
			//System.out.println("found key: " + key);
			for (int i=0;i<v.length;i++) {
				values = values + "'"+v[i]+"'";
				if (i<v.length-1) values = values +",";
			}
			sql = sql + values + ")";
		//log.info(sql);
			Connection c = Connect.getConnection();
		
			Statement s;
			try {
				s = c.createStatement();
				int result = s.executeUpdate(sql);
				if (result>0){
					rtn = true;
				} else {
					rtn = false;
				}
				s.close();
				c.close();
			
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				rtn = false;
				e.printStackTrace();
			}
			if (rtn = false) {
				log.error("Error executing update " + sql);
				break;
			}
		}
		props = Query.getProperties();
		System.getProperties().putAll(getProperties());
		StartHC.myTimer();
		return rtn;
	}
	public boolean delete(String key){
		boolean rtn = false;

		String sql = "delete from MISC_DATA where DATA_NAME = '"+key+"'";

		//System.out.println(sql);
		Connection c = Connect.getConnection();
		
		Statement s;
		try {
			s = c.createStatement();
			int result = s.executeUpdate(sql);
			if (result>0){
				rtn = true;
			}
			s.close();
			c.close();
			
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return rtn;
	}

	public void remove(String string) {
		props.remove(string);
		
	}
}

