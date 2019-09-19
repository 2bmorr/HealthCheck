package body;

import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Date;
import java.util.HashMap;

import org.apache.log4j.Logger;

import database.Connect;
import database.Create;
import database.Query;
import database.SQLQueue;

public class MyCert {
	private HashMap<String, String> certMap = new HashMap<String, String>();
	Logger log = Logger.getLogger(MyCert.class);
	Certificate cert;
	public MyCert(Certificate cert) {
		this.cert = cert;
		certMap.put("certExpDate", ((X509Certificate)cert).getNotAfter().toString());
		certMap.put("certSigner", ((X509Certificate)cert).getIssuerDN().getName().split(",")[0].split("=")[1]);
		certMap.put("certIssuedTo", ((X509Certificate)cert).getSubjectDN().getName().split(",")[0].split("=")[1]);
	}
	public void setServerName(String name) {
		certMap.put("serverName", name);
	}
	public void setAppName(String name) {
		certMap.put("application", name);
	}
	public Date getExpiryDate() {
		return ((X509Certificate)cert).getNotAfter();
	}
	public void save(SQLQueue sq) {
		boolean rtn = false;
		//Get a list of keys
		String[] keys = certMap.keySet().toArray(new String[certMap.size()]);
		String sql = "insert or replace into certs (";
		String values = "";
		for (int i=0; i<keys.length; i++){
			String key = keys[i];
			sql = sql + key;
			values = values + "'" + certMap.get(key) + "'";
			if (i < keys.length-1) {
				sql = sql + ", ";
				values = values + ", ";
			}
		}
		sql = sql + ") values (" + values + ")";
		//log.debug(sql);
		sq.add(sql);
		/*Connection c = Connect.getConnection();
		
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
			if (e.getMessage().contains("no such table")) {
				
				String build = "create table certs (\r\n" + 
						"	serverName varchar(20) not null,\r\n" + 
						"	application varchar(50) not null,\r\n" + 
						"	certSigner varchar(100) not null,\r\n" + 
						"	certExpDate varchar(30) not null,\r\n" + 
						"	certIssuedTo varchar(100) not null,\r\n" + 
						"	primary key(serverName, application)\r\n" + 
						");";

				Create.execute(build);
				save();
			} else {
				rtn = false;
				e.printStackTrace();
			}
		}*/
		if (rtn = false) {
			log.error("Error executing update " + sql);
		}
	}
	public static String exportAllCerts() {
		//File f = new File("LuxCerts.csv");
		String result = "";
		Query myQuery = new Query();
		String[] cols = new String[5];
		myQuery.setSQL("select application, serverName, certIssuedTo, certSigner, certExpDate from certs");
		HashMap<Integer, HashMap<String, String>> data = myQuery.executeAsMap();
		for (int i = 1; i<data.size(); i++) {
			if (i==1) {
				cols = data.get(1).keySet().toArray(cols);
				for (String s : cols) {
					result = result + s + ",";
				}
				result = result.substring(0, result.length()-1) + "\n";
			}
			for (String s : cols) {
				result = result + data.get(i).get(s) + ",";
			}
			result = result.substring(0, result.length()-1) + "\n";
		}
		return result;
	}
}
