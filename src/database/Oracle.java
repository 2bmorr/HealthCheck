package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;

import org.apache.log4j.Logger;

public class Oracle {
	Logger log = Logger.getLogger(Oracle.class);
	private String connectString;
	private String connectUser;
	private String connectPass;
	private Connection c = null;
	private ResultSet r = null;
	      public Oracle(String env){
	    	  connectString = System.getProperty(env.toUpperCase()+".DB.CONNECT.STRING");
	    	  connectUser = System.getProperty(env.toUpperCase()+".DB.CONNECT.USER");
	    	  connectPass = System.getProperty(env.toUpperCase()+".DB.CONNECT.PASSWORD");
	      }
	      public boolean open(){
	    	  // Get the connection
	    	  boolean success = false;
	    	  try {
	    		  Class.forName("oracle.jdbc.driver.OracleDriver");
	    	    c = DriverManager.getConnection(connectString,connectUser,connectPass);
	    	    success = true;
	    	  } catch ( Exception e ) {
	    	    log.error( e.getClass().getName() + ": " + e.getMessage(), e );
	    	  }
	    	  return success;
	      } 
	      public void query(String sql){
	    	  // Execute a passed in query, populating the result set
	    	  try {
				r = c.createStatement().executeQuery(sql);
			} catch (SQLException e) {
				log.error("Error executing SQL: \n" + sql, e);
				//System.exit(2);
			}
	      }
	      public String[] next(){
	    	  // iterate the result set
	    	  String[] rtn = null;
			  try {
				  if (r.next()){
					  rtn = new String[r.getMetaData().getColumnCount()];
					  for (int i=1;i<=rtn.length;i++){
						  rtn[i-1] = r.getString(i);
					  }
				  }
				} catch (SQLException e) {
					log.error("Error getting next value!", e);
					//System.exit(2);
				}
			  return rtn;
	      }
	      public void close(){
	    	  if (r != null) try { r.close(); } catch(Exception e) {e.printStackTrace();} 
	       	  if (c != null) try { c.close(); } catch(Exception e) {e.printStackTrace();}  
	       	  
	      }
	      public HashMap<String, String> nextAsMap(){
	    	  // return the next result as a hashmap (this is most useful if you aren't sure what columns are coming back)
	    	  HashMap<String, String> rtn = new HashMap<String, String>();
			  try {
				  if (r.next()){
					  int size = r.getMetaData().getColumnCount();
					  for (int i=1;i<size;i++){
						  String key = r.getMetaData().getColumnName(i);
						  String value = r.getString(i);
						  rtn.put(key, value);
					  }
				  }
				  else {
					  return null;
				  }
				} catch (SQLException e) {
					e.printStackTrace();
					return null;
				}
			  return rtn;
	      }
}
