package body;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;

import database.Connect;
import database.Create;

public class Application {
	HashMap<String, Object> props = new HashMap<String, Object>();
	int iterate = 0;
	private static HashMap<String, String> fieldMap1 = new HashMap<String, String>();
	private static HashMap<String, String> fieldMap2 = new HashMap<String, String>();
	private static HashMap<String, String> fieldTypes = new HashMap<String, String>();
	String[] keyArray = {"ID","NAME","ENABLED","PROTOCOL","METHOD","TIMEOUT","SERVERS","PORTS","DOMAIN","URI","USER","PWD","MSG","GZIP","USE-PROXY","PROXY-ADDRESS","CONTENT-TYPE","ACCEPT","VIP","VALIDATION","EMAIL", "WARN","NOTES", "SLA-START", "SLA-END", "ENABLE-SLA" };
	String[] httpKeyArray = {};
	String[] httpsKeyArray = {};
	String[] TCPKeyArray = {};
	String[] UDPKeyArray = {};
	String[] OracleKeyArray = {};
	String[] LDAPKeyArray = {};
	String[] LDAPSKeyArray = {};
	String[] HTTPProxyKeyArray = {};
	String[] HTTPSProxyKeyArray = {};
	
	/*
	 * 	TEST_ID INTEGER AUTO_INCREMENT not null primary key, 
	TEST_NAME varchar(50), 
	TEST_URI varchar(50), 
	TEST_DOMAIN varchar(50),
	TEST_IS_SSL boolean default true, 
	TEST_METHOD varchar(10),
	TEST_PROTOCOL varchar(10),
	TEST_IS_ENABLED boolean default false,
	TEST_IS_GZIP boolean default false,
	TEST_VALIDATION_STR varchar(500),
	TEST_PORTS varchar(100),
	TEST_SERVERS varchar(500), 
	TEST_RESULT_EMAIL varchar(100),
	TEST_MSG varchar(1000)
	ACTIVE_TIME int default 0600;
	DISABLE_TIME int default 0000;
	USE_SLA boolean default false;
	 */
	public Application() {
		
		fieldMap1.put("ID", "TEST_ID");
		fieldMap1.put("NAME", "TEST_NAME");
		fieldMap1.put("URI",  "TEST_URI");
		fieldMap1.put("DOMAIN", "TEST_DOMAIN");
		fieldMap1.put("SSL",  "TEST_IS_SSL");
		fieldMap1.put("METHOD",  "TEST_METHOD");
		fieldMap1.put("PROTOCOL", "TEST_PROTOCOL");
		fieldMap1.put("ENABLED", "TEST_IS_ENABLED");
		fieldMap1.put("GZIP", "TEST_IS_GZIP");
		fieldMap1.put("USE-PROXY", "USE_PROXY");
		fieldMap1.put("PROXY-ADDRESS", "PROXY_ADDR");
		fieldMap1.put("VALIDATION",  "TEST_VALIDATION_STR");
		fieldMap1.put("PORTS",  "TEST_PORTS");
		fieldMap1.put("SERVERS", "TEST_SERVERS");
		fieldMap1.put("EMAIL",  "TEST_RESULT_EMAIL");
		fieldMap1.put("MSG", "TEST_MSG");
		fieldMap1.put("TIMEOUT", "TEST_TIMEOUT");
		fieldMap1.put("PWD", "PWD");
		fieldMap1.put("USER", "USER");
		fieldMap1.put("CONTENT-TYPE", "CONTENTTYPE");
		fieldMap1.put("ACCEPT", "ACCEPT");
		fieldMap1.put("VIP", "TEST_VIP");
		fieldMap1.put("NOTES", "TEST_NOTES");
		fieldMap1.put("WARN", "TEST_SEND_WARN");
		fieldMap1.put("SLA-START", "ACTIVE_TIME");
		fieldMap1.put("SLA-END", "DISABLE_TIME");
		fieldMap1.put("ENABLE-SLA", "USE_SLA");
		
		fieldMap2.put("TEST_ID", "ID");
		fieldMap2.put("TEST_NAME", "NAME");
		fieldMap2.put("TEST_URI", "URI");
		fieldMap2.put("TEST_DOMAIN", "DOMAIN");
		fieldMap2.put("TEST_IS_SSL", "SSL");
		fieldMap2.put("TEST_METHOD", "METHOD");
		fieldMap2.put("TEST_PROTOCOL", "PROTOCOL");
		fieldMap2.put("TEST_IS_ENABLED", "ENABLED");
		fieldMap2.put("TEST_IS_GZIP", "GZIP");
		fieldMap2.put("USE_PROXY", "USE-PROXY");
		fieldMap2.put("PROXY_ADDR", "PROXY-ADDRESS");
		fieldMap2.put("TEST_VALIDATION_STR", "VALIDATION");
		fieldMap2.put("TEST_PORTS", "PORTS");
		fieldMap2.put("TEST_SERVERS","SERVERS");
		fieldMap2.put("TEST_RESULT_EMAIL", "EMAIL");
		fieldMap2.put("TEST_MSG", "MSG");
		fieldMap2.put("TEST_TIMEOUT", "TIMEOUT");
		fieldMap2.put("PWD", "PWD");
		fieldMap2.put("USER", "USER");
		fieldMap2.put("CONTENTTYPE", "CONTENT-TYPE");
		fieldMap2.put("ACCEPT", "ACCEPT");
		fieldMap2.put("TEST_VIP", "VIP");
		fieldMap2.put("TEST_NOTES", "NOTES");
		fieldMap2.put("TEST_SEND_WARN", "WARN");
		fieldMap2.put( "ACTIVE_TIME","SLA-START");
		fieldMap2.put( "DISABLE_TIME","SLA-END");
		fieldMap2.put("USE_SLA","ENABLE-SLA");

		
		fieldTypes.put("ID", "hidden");
		fieldTypes.put("NAME", "text");
		fieldTypes.put("URI",  "text");
		fieldTypes.put("DOMAIN", "text");
		fieldTypes.put("SSL",  "checkbox");
		fieldTypes.put("METHOD",  "select");
		fieldTypes.put("PROTOCOL", "select");
		fieldTypes.put("ENABLED", "checkbox");
		fieldTypes.put("GZIP", "checkbox");
		fieldTypes.put("USE-PROXY", "checkbox");
		fieldTypes.put("PROXY-ADDRESS", "text");
		fieldTypes.put("VALIDATION",  "textarea");
		fieldTypes.put("PORTS",  "array");
		fieldTypes.put("SERVERS", "array");
		fieldTypes.put("EMAIL",  "text");
		fieldTypes.put("MSG", "textarea");
		fieldTypes.put("TIMEOUT", "text");
		fieldTypes.put("USER", "text");
		fieldTypes.put("PWD", "password");
		fieldTypes.put("CONTENT-TYPE", "text");
		fieldTypes.put("ACCEPT", "text");
		fieldTypes.put("VIP", "text");
		fieldTypes.put("NOTES", "textarea");
		fieldTypes.put("WARN", "checkbox");
		fieldTypes.put("SLA-START", "text");
		fieldTypes.put("SLA-END", "text");
		fieldTypes.put("ENABLE-SLA", "checkbox");

	}
	
	@Override
	public String toString(){
		return (String) props.get("NAME");
	}
	
	public void put(String key, Object value){
		props.put(key, value);
	}
	public Object get(String key){
		return props.get(key);
	}
	
	public String[] getKeyArray() {
		return keyArray;
				//new String[] {"NAME","ENABLED","PROTOCOL"};
	}
	public String[] getKeyArray(String protocol){
		String Protocol = (String)props.get("PROTOCOL");
		switch(Protocol) {
			case "HTTP":
				return httpKeyArray;
		}

		return keyArray;
	}
	public String getFieldType(String field){
		return fieldTypes.get(field);
	}
	public boolean Save(){
		boolean rtn = false;

		String sql = "insert or replace into APP_TEST (";
		String columns = "";
		String values = "";
//		if (props.get("TEST_ID") == null){
//			columns = "TEST_ID";
//			values = "DEFAULT";
//		}
		//Get a list of keys
		Set<String> keys = props.keySet();
		Iterator<String> i = keys.iterator();
		while (i.hasNext()){
			String key = i.next();
			//System.out.println("found key: " + key);
			if (columns == ""){
				columns = fieldMap1.get(key);
			} else {
				columns = columns + "," + fieldMap1.get(key);
			}
			String val = "";
			if (key.equals("PORTS")){
				if (props.get(key) == null || ((String)props.get(key)).length()<1){
					String value = "";
					if (((String)props.get("PROTOCOL")).equals("HTTP")) value = "80";
					props.put(key, value);
				}
				String[] pl = ((String)props.get(key)).split(",");
				int[] p = new int[pl.length];
				for (int c = 0; c<p.length; c++){
					p[c]=Integer.parseInt(pl[c]);
				}
				//System.out.println(p.length);
				for (int a=0;a<p.length;a++){
					//System.out.println(p[a]);
					if (a==0){
						val = val+p[a];
					} else {
						val = val+","+p[a];
					}
				}
			} else if (key.equals("SERVERS")){
				String[] s = ((String)props.get(key)).split(",");
				//System.out.println(s.length);
				for (int a=0;a<s.length;a++){
					//System.out.println(s[a]);
					if (a==0){
						val = val+s[a];
					} else {
						val = val+","+s[a];
					}
				}
			} else {
				val = props.get(key).toString();
			}
			if (values == ""){
				values = "'"+val+"'";
			} else {
				values = values + ", " +  "'"+val+"'";
			}			
		}
		sql = sql + columns + ") values (" + values + ");";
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
	public boolean delete(){
		boolean rtn = false;

		String sql = "delete from APP_TEST where TEST_NAME = '"+(String)props.get("NAME")+"'";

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

	public static Application loadApp(HashMap<String, Object> app) {
		Application a = new Application();
		Set<String> dbKeys = app.keySet();
		String[] s = dbKeys.toArray(new String[dbKeys.size()]);
		for (int i=0;i<s.length;i++){
			a.put(fieldMap2.get(s[i]), app.get(s[i]));
		}
		String serversString = (String)app.get("TEST_SERVERS");
		if (serversString!=null){
			serversString = serversString.replaceAll("\\s","");
			String[] servers = serversString.split(",");
			a.put("SERVERS", servers);
		}

		String portString = (String)app.get("TEST_PORTS");
		if (portString != null){
			portString = portString.replaceAll("\\s","");
			String[] ports = portString.split(",");
			a.put("PORTS", ports);
		}
		if (null == a.get("WARN")) {
			//System.out.println(a.get("WARN"));
			Create.execute("alter table APP_TEST add column TEST_SEND_WARN boolean not null default false");
		}
		return a;
	}

	public void remove(String string) {
		props.remove(string);
		
	}
}
