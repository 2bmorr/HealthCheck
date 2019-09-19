package logging;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Properties;

import org.apache.log4j.PropertyConfigurator;

import database.Create;

public class changeLogLevel {
	public static void newLevel(String level){
		Properties prop = new Properties();
		try {
			prop.load(Create.class.getResourceAsStream("/Resources/conf/log4j.properties"));
		} catch (FileNotFoundException e) {
			System.out.println("Unable to initialize logging due to file not found exception on /Resources/conf/log4j.properties");
		} catch (IOException e) {
			System.out.println("Unable to initialize logging due to read/write error on /Resources/conf/log4j.properties");
		}
		prop.setProperty("log4j.rootLogger", level +", file");
		PropertyConfigurator.configure(prop);
		
	}
}
