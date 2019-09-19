package database;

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
