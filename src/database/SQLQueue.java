package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import org.apache.log4j.Logger;

public class SQLQueue {
	Logger log = Logger.getLogger(SQLQueue.class);
	ArrayList<SQLCommand> queue; 
	int hist_id=0;
	
	public SQLQueue(){
		this.queue = new ArrayList<SQLCommand>();
	}
	
	/**
	 * Add a simple SQL statement (backwards compatibility)
	 */
	public void add(String sql){
		this.queue.add(new SQLCommand(sql));
	}
	
	/**
	 * Add a prepared statement with parameters
	 */
	public void addQuery(String sql, Object[] params){
		this.queue.add(new SQLCommand(sql, params));
	}
	
	public int getDepth(){
		return this.queue.size();
	}
	
	public void process(){
		System.getProperty("AppMD.background.wait", "TRUE");
		Connection c = Connect.getConnection();
		log.info("Executing " + this.queue.size() + " sql statements");
		
		for (SQLCommand command : this.queue){
			try {
				if (command.hasParameters()) {
					// Use prepared statement for parameterized queries
					PreparedStatement ps = c.prepareStatement(command.getSql());
					Object[] params = command.getParameters();
					
					for (int i = 0; i < params.length; i++) {
						if (params[i] instanceof String) {
							ps.setString(i + 1, (String) params[i]);
						} else if (params[i] instanceof Integer) {
							ps.setInt(i + 1, (Integer) params[i]);
						} else if (params[i] instanceof Long) {
							ps.setLong(i + 1, (Long) params[i]);
						} else if (params[i] instanceof Double) {
							ps.setDouble(i + 1, (Double) params[i]);
						} else if (params[i] instanceof Boolean) {
							ps.setBoolean(i + 1, (Boolean) params[i]);
						} else if (params[i] == null) {
							ps.setNull(i + 1, java.sql.Types.VARCHAR);
						} else {
							// Default to string representation
							ps.setString(i + 1, params[i].toString());
						}
					}
					log.debug("Executing " + command.getSql());
					ps.execute();
					ps.close();
				} else {
					// Use regular statement for simple SQL
					Statement s = c.createStatement();
					log.debug("Executing " + command.getSql());
					s.execute(command.getSql());
					s.close();
				}
			} catch (SQLException e) {
				log.error("Error executing statement \n " + command.getSql(), e);
			}
		}
		
		try {
			c.close();
			System.getProperty("AppMD.background.wait", "FALSE");
		} catch (SQLException e) {
			log.error("Error closing database connection", e);
			System.getProperty("AppMD.background.wait", "FALSE");
		}
	}
	
	/**
	 * Inner class to hold SQL command and optional parameters
	 */
	private static class SQLCommand {
		private String sql;
		private Object[] parameters;
		
		public SQLCommand(String sql) {
			this.sql = sql;
			this.parameters = null;
		}
		
		public SQLCommand(String sql, Object[] parameters) {
			this.sql = sql;
			this.parameters = parameters;
		}
		
		public String getSql() {
			return sql;
		}
		
		public Object[] getParameters() {
			return parameters;
		}
		
		public boolean hasParameters() {
			return parameters != null && parameters.length > 0;
		}
	}
}

//HERE IS THE PRE CLAUDE CODE

/*package database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import org.apache.log4j.Logger;

public class SQLQueue {
	Logger log = Logger.getLogger(SQLQueue.class);
	ArrayList<String> queue; 
	int hist_id=0;
	public SQLQueue(){
		this.queue = new ArrayList<String>();
	}
	public void add(String sql){
		this.queue.add(sql);
	}
	public int getDepth(){
		return this.queue.size();
	}
	public void process(){
		Connection c = Connect.getConnection();
		log.info("Executing " + this.queue.size() + " sql statements");
		for (String sql : this.queue){
			Statement s;
			try {
				//System.out.println("Executing " + sql);
				s = c.createStatement();
				s.execute(sql);
				s.close();
			} catch (SQLException e) {
				log.error("Error executing statement \n " + sql, e);
			}

		}
	}
}
*/