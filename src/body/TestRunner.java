package body;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.apache.log4j.Logger;

import Resources.WriteHistory;
import Utils.InstallCert;
import database.Query;
import database.SQLQueue;

public class TestRunner {
	Logger log = Logger.getLogger(TestRunner.class);
	public HashMap<String, HashMap<String, String>> result; 
	HashMap<String, String[]> trustcerts = new HashMap<String, String[]>();
	boolean email = false;
	boolean history = false;
	SQLQueue sq = null;
	ArrayList<MyCert> certs = new ArrayList<MyCert>();
	DateTimeFormatter dtf = DateTimeFormatter.ofPattern("HHmm"); 
	LocalDateTime now = LocalDateTime.now();  
	int time = Integer.parseInt(dtf.format(now));
	
	public TestRunner(boolean b, boolean h) {
		this.email = b;
		this.history = h;
		if (history){
			this.sq = new SQLQueue();
		}
		
	}
	public void addCert(MyCert cert) {
		certs.add(cert);
	}
	public HashMap<String, HashMap<String, String>> test(){
		result = new HashMap<String, HashMap<String, String>>();
		AppLoader al = new AppLoader(false);
		final CountDownLatch cl = new CountDownLatch(al.count);
		System.out.println("Counting down from " + al.count);
		this.sq = new SQLQueue();
		//Thread[] t = new Thread[al.count];
		log.info("Testing " + al.count + " applications");
		String[] appList=al.getList();
		Arrays.sort(appList);
		System.out.println("Test list contains these apps:");
		for (int i=0;i<appList.length; i++) {
			System.out.println("   " + appList[i]);
		}
		while (al.hasNext()){
			Application a = al.getNext();
			//check for SLAs to respect
			//log.debug(a.toString() + " Use SLA value is " + a.get("ENABLE-SLA"));
			if (((String)a.get("ENABLE-SLA")).toLowerCase().equals("true")) {
				try {
					int disableTime = Integer.parseInt(a.get("SLA-END").toString().replaceAll("[^0-9]", ""));
					int enableTime = Integer.parseInt(a.get("SLA-START").toString().replaceAll("[^0-9]", ""));
					System.out.println(a.toString() + " disable time is " + disableTime);
					System.out.println(a.toString() + " active time is " + enableTime);
					//check if the SLA crosses the date line
					if (disableTime<2400 && enableTime<disableTime) {
						if (time > disableTime || time < enableTime) {
							log.info("Test case " + a.toString() + " is outside SLA. Skipping");
							cl.countDown();
							continue;
						} 
					} else if (time > disableTime && time < enableTime) {
						log.info("Test case " + a.toString() + " is outside SLA. Skipping");
						cl.countDown();
						continue;
					}
				} catch (Exception E) {
					log.error("Exception caught checking SLA. cancelling test case for " + a.toString());
					log.error(E);
					cl.countDown();
					continue;
				}
			}
			System.out.println("Testing " + a.toString());
			Thread t = new Thread(new TestCase(a, email, history, this.sq, cl, this));
			t.start();
		}
		try {
			cl.await(5, TimeUnit.MINUTES);
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		if (history){
			WriteHistory wh = new WriteHistory(this.sq);
			wh.write(result);
		}

		for (MyCert cert : certs) {
			if (cert != null) {
				cert.save(sq);
			}
		}
		if (sq != null){
			sq.process();
		}

		if (trustcerts.size()>0) {
			String[] certkeys = new String[trustcerts.size()];
			certkeys = trustcerts.keySet().toArray(certkeys);
			for (String k : certkeys) {
				try {
					InstallCert.AddCert(trustcerts.get(k));
				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
		}
		return result;
	}
	public void QueueCert(String[] cert) {
		trustcerts.put(cert[0], cert);
	}
	public HashMap<String, HashMap<String, String>> test(String[] a) {
		result = new HashMap<String, HashMap<String, String>>();
		ArrayList<Application> apps = new ArrayList<Application>();
		
		for (int i=0;i<a.length;i++){
			try {
				Application app = Application.loadApp(Query.executeQuery("select * from app_test where test_name = '" + a[i] + "';"));
				apps.add(app);
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		final CountDownLatch cl = new CountDownLatch(apps.size());
		for (Application app : apps){
			Thread t = new Thread(new TestCase(app, email, history, this.sq, cl, this));
			t.start();
		}
		try {
			cl.await();
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		this.sq = new SQLQueue();
		for (MyCert cert : certs) {
			cert.save(sq);
		}
		if (sq != null){
			sq.process();
		}
		
		return result;
	}
}
