package database;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;

import javax.swing.JOptionPane;

import org.apache.log4j.Logger;


public class Connect {
	static String s = FileSystems.getDefault().getSeparator();
	static String dbFile = System.getProperty("user.home")+s+"hc"+s+"DB"+s+"hc.db";
	static int trycount=0;
	static Logger log = Logger.getLogger(Connect.class);
/*	public static Connection connect(String url, String user, String password){
		Connection rtn = null;
		
		return rtn;
	}*/

	public static Connection getConnection() {	
		File f = new File(dbFile);
		boolean build = false;
		if (!f.exists()){
			log.info("database didn't exist. creating");
			f.getParentFile().mkdirs();
			try {
				f.createNewFile();
			} catch (IOException e) {
				e.printStackTrace();
			}
			build = true;
		}
		
		Connection c=null;
		try {

				//log.debug(StaticObjects.cfg.properties.get("dbDriver"));
				Class.forName("org.sqlite.JDBC");
				c = DriverManager.
			            getConnection("jdbc:sqlite:"+dbFile);
				trycount=0;
				if (build) Create.makeDatabase(c);
				String oldfile = dbFile+".mv.db";
				if ((new File(oldfile)).exists()) upgrade(dbFile, c);
				(new File(oldfile)).renameTo(new File(oldfile+".moved"));
				return c;
 /*else {
				while (trycount<10){
					try {
						Thread.sleep(100);
						trycount++;
						getConnection();
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
				}
				log.error("could not get connection after 10 attempts");
				return null;
			}*/
		} catch (SQLException | ClassNotFoundException e) {
			//if the connection failed for any reason then let the user know
//			log.error("error connecting to database", e);
			e.printStackTrace();
			JOptionPane.showMessageDialog(null, e.getClass().getName() + ": " + e.getMessage() );
			// Not sure if I want to have it exit yet, so I'm commenting this out
			System.exit(0);
			return null;
		} 
					
	}
	@SuppressWarnings("null")
	private static void upgrade(String dbString, Connection c) {
		/*
		 * Found an old H2 database, converting that to sqlite
		 */
		Connection oldC=null;
		
		try {
			//Connect to the H2 database and export the rebuild sql
				Class.forName("org.h2.Driver");
				oldC = DriverManager.getConnection("jdbc:h2:"+dbString, "healthcheck", "healthcheck");
				Statement st = oldC.createStatement();
				st.execute("SCRIPT SIMPLE TO \'"+System.getProperty("user.home")+s+"hc"+s+"DB"+s+"migrate.sql\'");
				st.close();
				oldC.close();
				log.info("Done writing the file");

		} catch (SQLException | ClassNotFoundException e) {
			//if the connection failed for any reason then let the user know
			log.error("Conversion failed: "+ e.getClass().getName() + ": " + e.getMessage() );
		} 
		try {
			//Read in the exported file and start executing the inserts
			File imprt = new File(System.getProperty("user.home")+s+"hc"+s+"DB"+s+"migrate.sql");
			FileReader fr = new FileReader(imprt);
			BufferedReader br = new BufferedReader(fr);
			String line = "";
			//loop through each line of sql
			while ((line = br.readLine())!=null){
				//if it's an insert and not on MISC_DATA then proceed
				if (line.startsWith("INSERT") && !line.contains("MISC_DATA")){
					//remove the public schema declaration
					line = line.replace("PUBLIC.", "");
					//replace all boolean FALSE/TRUE to a string 'FALSE'/'TRUE'
					line = line.replace("FALSE", "\'FALSE\'");
					line = line.replace("TRUE", "\'TRUE\'");
					//remove any occurrence of TIMESTAMP
					line = line.replace("TIMESTAMP", "");
					//System.out.println(line);
					if (line.contains("STRINGDECODE")){
						StringBuilder sb = new StringBuilder();
						//System.out.print("REFORMATTED: ");
						String splitString="STRINGDECODE\\(";
						String[] lineSplit = line.split(splitString);
						char[] charline = lineSplit[1].toCharArray();
						int lp = 0;
						int skip = 0;
						for (int i=0; i<charline.length; i++){
							if (skip > 0){
								skip--;
								continue;
							}
							if (charline[i] == '\\'){
								if (charline[i+1] == 'r' || charline[i+1] == 'n'){
									skip=skip+1;
									continue;
								} else if (charline[i+1] == '"') continue;
							}
							if (charline[i]=='('){
								lp++; 
							}
							if (charline[i]==')' && lp == 0 && (charline[i-1]!= '-')){
								i++;
								while (i<charline.length){
									sb.append(charline[i]);
									i++;									
								}
								lineSplit[1] = sb.toString();
								log.debug(lineSplit[0] + lineSplit[1].replaceFirst("\\),", ","));
								break;
							} else if (charline[i] == ')' && lp > 0 ){
								lp--;
							}
							sb.append(charline[i]);
						}
						//lineSplit[1]=lineSplit[1].replaceFirst("\\),", ",");
						line = lineSplit[0]+lineSplit[1];
					}
					//System.out.println(line);
					try {
						Statement st = c.createStatement();			
						st.executeUpdate(line);
						st.close();
					} catch (SQLException e) {
						//if the connection failed for any reason then let the user know
//						log.error("error connecting to database", e);
						e.printStackTrace();
						// Not sure if I want to have it exit yet, so I'm commenting this out
					}
				}
			}
			log.info("Done reading the file");
			br.close();
			fr.close();
	} catch (FileNotFoundException e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
	} catch (IOException e) {
		// TODO Auto-generated catch block
		e.printStackTrace();
	} 
	}

	public static HashMap<Integer, String> getTypes(){
		Connection c = getConnection();
		HashMap<Integer, String> types = new HashMap<Integer, String>();
		try {
			ResultSet typeInfo = c.getMetaData().getTypeInfo();
			while (typeInfo.next()){
				types.put(typeInfo.getInt("DATA_TYPE"), typeInfo.getString("TYPE_NAME"));
			}
			typeInfo.close();
			c.close();
			return types;
		} catch (SQLException e) {
			e.printStackTrace();
			return null;
		}
	}
}
