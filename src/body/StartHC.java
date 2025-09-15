package body;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Properties;
import java.util.Timer;
import java.util.TimerTask;

import org.apache.log4j.Logger;

import database.Connect;
import database.Create;
import database.Query;
import logging.iLogger;
import webService.WebWrapper;

public class StartHC {
	static String version = "4.0";
	static String dbVersion = "";
	static String n = System.getProperty("line.separator");
	static Logger log;
	static Timer timer = null;
	public static void main(String[] args) throws SQLException, UnknownHostException {
		System.getProperties().put("APP_MD_HOST", InetAddress.getLocalHost().getHostName());
		Connection c = Connect.getConnection();
		c.close();
		Settings s = new Settings();
		Properties p = s.getProperties();

		if (!((String)p.get("appmd.configured")).toLowerCase().equals("true")){
			//need to launch a startup page
			System.out.println("This instance has not been configured and will launch to a configuration page. \n"
					+ "Please be sure to configure prior to granting access to users");
			if (null != log) {
				log.warn("This instance has not been configured and will launch to a configuration page. Please be sure to configure prior to granting access to users");
			}
		} else {
			System.getProperties().putAll(p);
			System.setProperty("AppMD.VERSION", Query.getVersion());
			System.setProperty("AppMD.Startup", "TRUE");
			System.getProperty("AppMD.background.wait", "FALSE");
			iLogger.setProperties();
			log = Logger.getLogger(StartHC.class);
		}
		//check if an update needs to be applied
		dbVersion = System.getProperty("AppMD.VERSION");
		if (dbVersion == null)dbVersion = "0";
		/*
		 * Comment this out before building for prod
		 */
		//dbVersion = "0";
		//
		System.out.println("dbVersion = " + dbVersion);
		if (!dbVersion.equals(version)){
			Create.update(version);
		}
		/*if (args.length == 0){
			System.out.println("Arguments:");
			System.out.println("ENCRYPT-KEY(required) - Key for encrypting passwords.");
			System.exit(0);
		}*/
		for (int i = 0; i<args.length; i++){
			switch(args[i]){
			case "ENCRYPT-KEY":
				System.getProperties().put("APPMD.ENCRYPT.KEY", args[i]);
				break;
			case "no-schedule":
				System.setProperty("test.auto.enabled", "false");
				break;
			case "run":
				run();
				break;
			case "help":
				System.out.println("Arguments:");
				System.out.println("ENCRYPT-KEY = key for encrypting stored passwords");
				System.out.println("run - runs hc cycle once and emails any failures");
				System.out.println("no-schedule = disable scheduled test execution");
				System.exit(0);
				break;
			}
				
		}
		//start the server
		try {
			WebWrapper ww = new WebWrapper();
			Thread thread = new Thread(ww);
			thread.run();
		} catch (Exception e) {
			e.printStackTrace();
			System.exit(1);
		}		
	}
	private static void run(){
		TestRunner tr = new TestRunner(true, false);
		tr.test();
	}
	public static void myTimer() {
		if(timer != null) {
			System.out.println("Cancelling current timer");
			timer.cancel();
		} 
		System.out.println("Creating new timer");
		timer = new Timer();
		TimerTask hourlyCheck = new TimerTask(){
			
			@Override
			public void run() {
				DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				Date date = new Date();
				String runtime=dateFormat.format(date); 
				String enabled = System.getProperty("test.auto.enabled");
				boolean wait = Boolean.parseBoolean(System.getProperty("AppMD.background.wait"));
				int waitCount=0;
				while (wait) {
					try {
						waitCount++;
						System.out.println("wait # " + waitCount + ": waiting 10 seconds");
						Thread.sleep(10000);
					} catch (InterruptedException e) {
						// TODO Auto-generated catch block
						log.error("Error attempting to wait for background unlock", e);
					}
				}
				if (enabled != null && enabled.toLowerCase().equals("true")){
					log.info("Running scheduled test at " + runtime);
					TestRunner tr = new TestRunner(true, true);
					System.getProperty("AppMD.background.wait", "TRUE");
					tr.test();
				}
				else {
					log.info("no-schedule passed as argument. bypassing hourly test");
				}
			}
		};
		try {
			int timing = 3600000;
			if (System.getProperty("test.auto.interval") != null) timing = Integer.parseInt(System.getProperty("test.auto.interval"))*60*1000;
			log.info("Running test every " + timing + " milliseconds");
			timer.schedule(hourlyCheck, 500, timing);
		} catch (Exception e){
			e.printStackTrace();
		}
	}
}
