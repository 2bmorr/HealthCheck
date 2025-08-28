package database;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

import javax.swing.JOptionPane;

import org.apache.log4j.Logger;

public class Create {
	static Logger log = Logger.getLogger(Create.class);
	public static void makeDatabase(Connection c){
//		log.debug("getting Connection");
//		log.debug("got Connection " + c.getClass().getCanonicalName());
//			log.info("Building new database");
			InputStream is = Create.class.getResourceAsStream("/database/sql/build.sql");
			Scanner read = new Scanner(is);
			//read.useDelimiter(";");
			String sql = "";
			while (read.hasNextLine()){
				String line = read.nextLine();
				if (line.startsWith("#")) { 
					continue;
				}
				if (sql == "") {
					sql = line;
				} else {
					sql += line;
				}
				if (sql.endsWith(";")){
					System.out.println("running build statement:" + System.getProperty("line.separator") + "  " + sql);
					try {
						Statement stmt = c.createStatement();
						stmt.executeUpdate(sql);
					} catch (SQLException e) {
						//Get the error details and show them to the user
						String errMsg;
						String message = e.getMessage();
						String cause = null;
						Throwable t = e.getCause();
						while(t != null) {
							cause = (cause + t.toString() + System.getProperty("line.separator"));
							t = t.getCause();
							errMsg = "Sql exception executing statement " + sql + System.getProperty("line.separator") +  
		                		"Exception Message: " + message + System.getProperty("line.separator") + 
		                		"Caused by: " + cause;
//							log.error(errMsg, e);
							JOptionPane.showMessageDialog(null, errMsg, "Database Error Occurred!", JOptionPane.ERROR_MESSAGE);
						}
						e.printStackTrace();
					}
					sql = "";
				}
			}
		read.close();

/*		AppLoader al = new AppLoader(true);
		al.loadDatabase();
		while (al.hasNext()){
			Application a = al.getNext();
			System.out.println("creating " + a.toString());
			a.Save();
		}*/
	}
	public static void update(String version){
		
			InputStream is = Create.class.getResourceAsStream("/database/sql/v"+version+".sql");
			Scanner read = new Scanner(is);
			//read.useDelimiter(";");
			String sql = "";
			while (read.hasNextLine()){
				String line = read.nextLine();
				if (line.startsWith("#")) { 
					continue;
				}
				sql += line;
				if (sql.endsWith(";")){
					log.info("running build statement:" + System.getProperty("line.separator") + "  " + sql);
					try {
						Connection c = Connect.getConnection();
						Statement stmt = c.createStatement();
						stmt.executeUpdate(sql);
						c.close();
					} catch (SQLException e) {
						//Get the error details and show them to the user
						String errMsg;
						String message = e.getMessage();
						String cause = null;
						Throwable t = e.getCause();
						while(t != null) {
							cause = (cause + t.toString() + System.getProperty("line.separator"));
							t = t.getCause();
							errMsg = "Sql exception executing statement " + sql + System.getProperty("line.separator") +  
		                		"Exception Message: " + message + System.getProperty("line.separator") + 
		                		"Caused by: " + cause;
//							log.error(errMsg, e);
							JOptionPane.showMessageDialog(null, errMsg, "Database Error Occurred!", JOptionPane.ERROR_MESSAGE);
						}
						e.printStackTrace();
					}
					sql = "";
				}
			}
		read.close();
		
	}
		
	public static void execute(String sql){
		try {
			Connection c = Connect.getConnection();
						
			Statement s = c.createStatement();
			log.debug("Executing: " + sql);
			s.execute(sql);
			s.close();
			c.close();
		} catch (Exception e){
			e.printStackTrace();
		}
	}
}
