package body;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.CountDownLatch;

import org.apache.log4j.Logger;

import Resources.WriteHistory;
import Utils.SLATools;
import comms.Email;
import comms.handlers.LDAPComm;
import comms.handlers.LDAPSComm;
import comms.handlers.TCPComm;
import comms.handlers.UDPComm;
import comms.handlers.httpComm;
import comms.handlers.httpsComm;
import comms.handlers.proxyComm;
import database.SQLQueue;

public class TestCase implements Runnable{
	String[] ports;
	String[] servers;
	Application a;
	String notes;
	int pass = 0;
	int fail = 0;
	int warn = 0;
	HashMap<String, String> rtn;
	SQLQueue sq = null;
	boolean gzip = false;
	boolean email = false;
	boolean usePxy = false;
	boolean history = false;
	boolean vipPassed = false;
	int timeout = 0;
	TestRunner parent = null;
	CountDownLatch cl = null;
	HashMap<String, String[]> certqueue = new HashMap<String, String[]>();
	
	ArrayList<MyCert> certs = new ArrayList<MyCert>();
	Logger log = Logger.getLogger(TestCase.class);
	
	public TestCase(Application a, boolean e, boolean h, SQLQueue sq, CountDownLatch cl, TestRunner parent){
		this.a = a;
		this.email = e;
		this.history = h;
		this.parent = parent;
		this.cl = cl;
		this.sq = sq;
	}
	public boolean queueCert(String[] cert) {
		certqueue.put(cert[0], cert);
		return true;
	}
	public boolean valid(String result){
		if (result.contains((String)a.get("VALIDATION"))){
			return true;
		} else {
			return false;
		}
	}
	public void passed(){
		pass++;
	}
	public void failed(){
		fail++;
	}
	public void addCert(MyCert cert) {
		if (parent != null)	parent.addCert(cert);
	}
	public void Return(String test, String result){
		rtn.put(test, result);	
	}
	public void runTest(){
		//Test building vars
		//System.out.println("Running test for " + a.toString());
		this.rtn = new HashMap<String, String>();
		try {
			this.notes = (String) a.get("NOTES");
			servers = (String[])a.get("SERVERS");
			ports = (String[])a.get("PORTS");
			
			
		} catch (ClassCastException e){
			servers = ((String)a.get("SERVERS")).replace("\\S","").split(",");
			ports = ((String)a.get("PORTS")).replace("\\S","").split(",");
		}
		if (a.get("USE_PROXY") != null) {
			try {
				this.usePxy=(boolean)a.get("USE_PROXY");
			} catch (ClassCastException e){
				this.usePxy = Boolean.parseBoolean((String)a.get("USE_PROXY"));
			}
		}
		if (a.get("TIMEOUT") != null){
			if (((String)a.get("TIMEOUT")).length()>0){
				try {
					timeout = Integer.parseInt((String)a.get("TIMEOUT"));
				} catch (NullPointerException | NumberFormatException | ClassCastException e){
					//Do nothing, we'll just keep timeout at 0
				}
			}
		}
			gzip=false;

		if (a.get("GZIP") != null) {
			try{
				gzip = (boolean)a.get("GZIP");
			} catch (ClassCastException e){
				gzip = Boolean.parseBoolean((String)a.get("GZIP"));
			}
		}
		//b = a;
		if (((String)a.get("VIP")) != null && ((String)a.get("VIP")).length()>7){
			String vip = (String)a.get("VIP");
			String[] vipSplit = vip.split(":");
			if (vipSplit.length>2){
				if (vip.toLowerCase().startsWith("https://")){
					httpsTest(vip);
				} else if (vip.toLowerCase().startsWith("http://")){
					httpTest(vip);
				} else if (vip.toLowerCase().startsWith("tcp://")){
					tcpTest(vip);
				} else if (vip.toLowerCase().startsWith("udp://")){
					udpTest(vip);
				} else if (vip.toLowerCase().startsWith("ldap://")){
					LDAPTest(vip);
				} else if (vip.toLowerCase().startsWith("ldaps://")){
					LDAPSTest(vip);
				}
			}
		}
		
		if (((String)a.get("PROTOCOL")).equals("HTTP")){
			httpTest();
		} else if (((String)a.get("PROTOCOL")).equals("HTTPS")){
			httpsTest();
		} else if (((String)a.get("PROTOCOL")).equals("TCP")){
			tcpTest();
		} else if (((String)a.get("PROTOCOL")).equals("UDP")){
			udpTest();
		} else if (((String)a.get("PROTOCOL")).equals("LDAP")){
			LDAPTest();
		} else if (((String)a.get("PROTOCOL")).equals("LDAPS")){
			LDAPSTest();
		} else if (((String)a.get("PROTOCOL")).equals("HTTPPROXY")){
			httpProxyTest();
		} else if (((String)a.get("PROTOCOL")).equals("HTTPSPROXY")){
			httpsProxyTest();
		}

		//System.out.println("Finished running test for " + a.toString());
		if (history){
			WriteHistory wh = new WriteHistory(sq);
			wh.writeDetail(a, rtn);
			
			//Here we will insert the SLA tracking
			if (rtn.get((String)rtn.keySet().toArray()[0]).contains("FAILED")) {
				SLATools.AddFailedTest(a.toString(), fail, servers.length);
			}
		}
		if (parent != null)	parent.result.put(a.toString(), rtn);
		if (cl!=null) {
			System.out.println("Test " + a.toString() + " Decrementing Countdown");
			cl.countDown();
			System.out.println(cl.toString());
		}
	}
	
	public SQLQueue getSQLQueue() {
	    return this.sq;
	}
	
	/**
	 * Records response time for any type of test using the enhanced SQLQueue
	 */
	public void recordResponseTime(String testName, String serverName, long responseTimeMs, String status, String errorMessage) {
	    try {
	        if (sq != null) {
	            String sql = "INSERT INTO RESPONSE_TIMES (TEST_NAME, SERVER_NAME, RESPONSE_TIME_MS, TEST_STATUS, ERROR_MESSAGE) VALUES (?, ?, ?, ?, ?)";
	            Object[] params = {testName, serverName, (int)responseTimeMs, status, errorMessage};
	            sq.addQuery(sql, params);
	        }
	    } catch (Exception e) {
	        System.err.println("Failed to record response time: " + e.getMessage());
	    }
	}
	
	private void LDAPSTest() {
		for (int i = 0; i<servers.length; i++){
			String server = servers[i]+(String)a.get("DOMAIN");
			for (int x = 0; x<ports.length; x++){
				LDAPSComm ldaps = new LDAPSComm(a.toString(), "ldaps://"+server+":"+ports[x]+"/"+a.get("URI"), timeout, this);
				if (a.get("USER") != null && ((String)a.get("USER")).length()>0){
					ldaps.setCredentials((String)a.get("USER"), (String)a.get("PWD"));
				}
				String result = "";
				if (((String)a.get("METHOD")).equals("GET")){
					try {
						result = ldaps.get();
						
						if (result.contains((String)a.get("VALIDATION"))){
							rtn.put("ldaps://"+server+":"+ports[x]+"/"+a.get("URI"), "PASSED");
							pass++;
						} else if(result.startsWith("WARNING")){
							rtn.put("ldaps://"+server+":"+ports[x]+"/"+a.get("URI"), result);
							warn++;
							pass++;
						} else {
							rtn.put("ldaps://"+server+":"+ports[x]+"/"+a.get("URI"), "FAILED; Invalid Response%"+result);
							fail++;
							continue;
						}
					} catch (Exception e) {
						rtn.put("ldaps://"+server+":"+ports[x]+"/"+a.get("URI"), "FAILED;"+e.toString()+": "+e.getMessage());
						fail++;
						log.error("ldaps://"+server+":"+ports[x]+"/"+a.get("URI") + " Failed.", e);
						continue;
					} 
				} 
			}
		}
		if (fail == 0 && warn == 0){
			rtn.put("RESULT", "PASSED");
			return;
		} else if (fail == 0 && warn>0){
			rtn.put("RESULT", "WARNING");
			if (email){
				if (a.get("WARN") != null && Boolean.parseBoolean((String)a.get("WARN"))){
					String dest = (String)a.get("EMAIL");
					if (dest == null || dest.length()<4){
						dest = System.getProperty("alert.default.email");
					} else if (System.getProperty("alert.default.always").equals("true")) {
						dest = dest + "," + System.getProperty("alert.default.email");
					}
					Email e = new Email(a.toString(), rtn, notes);
					e.setDestination(dest);
					e.send();
				}
			}
			return;
		} else {
			rtn.put("RESULT", "FAILED");
			if (email){
				String dest = (String)a.get("EMAIL");
				if (dest == null || dest.length()<4){
					dest = System.getProperty("alert.default.email");
				} else if (System.getProperty("alert.default.always").equals("true")) {
					dest = dest + "," + System.getProperty("alert.default.email");
				}
				Email e = new Email(a.toString(), rtn, notes);
				e.setDestination(dest);
				e.send();
			}
			return;
		}
	}
	private void httpProxyTest() {
		for (int i = 0; i<servers.length; i++){
			String server = servers[i].trim();
			if (null != a.get("DOMAIN"))server = server + ((String)a.get("DOMAIN")).trim();
			for (int x = 0; x<ports.length; x++){
				String result = null;
				proxyComm phtc = new proxyComm(server,Integer.parseInt(ports[x]), (String)a.get("MSG"), timeout, (String)a.get("CONTENT-TYPE"), false, gzip, this, a);
				try {
					result = phtc.get();
				} catch (Exception e) {
					rtn.put("http://"+server+":"+ports[x]+"/"+a.get("URI"), "FAILED;"+e.toString()+": "+e.getMessage());
					result=e.getMessage();
					fail++;
					e.printStackTrace();
					continue;
				}
				if (result.contains((String)a.get("VALIDATION"))){
					rtn.put("http://"+server+":"+ports[x]+"/"+a.get("URI"), "PASSED");
					pass++;
					continue;
				} else {
					rtn.put("http://"+server+":"+ports[x]+"/"+a.get("URI"), "FAILED; Invalid Response%"+result);
					fail++;
					continue;
				}
			}
		}
		if (fail == 0 && warn == 0){
			rtn.put("RESULT", "PASSED");
			return;
		} else if (fail == 0 && warn>0){
			rtn.put("RESULT", "WARNING");
			if (email){
				if (a.get("WARN") != null && Boolean.parseBoolean((String)a.get("WARN"))){
					String dest = (String)a.get("EMAIL");
					if (dest == null || dest.length()<4){
						dest = System.getProperty("alert.default.email");
					} else if (System.getProperty("alert.default.always").equals("true")) {
						dest = dest + "," + System.getProperty("alert.default.email");
					}
					Email e = new Email(a.toString(), rtn, notes);
					e.setDestination(dest);
					e.send();
				}
			}
			return;
		} else {
			rtn.put("RESULT", "FAILED");
			if (email){
				String dest = (String)a.get("EMAIL");
				if (dest == null || dest.length()<4){
					dest = System.getProperty("alert.default.email");
				} else if (System.getProperty("alert.default.always").equals("true")) {
					dest = dest + "," + System.getProperty("alert.default.email");
				}
				Email e = new Email(a.toString(), rtn, notes);
				e.setDestination(dest);
				e.send();
			}
			return;
		}

	}
	private void httpsProxyTest() {
		
	}
	private void LDAPTest() {
		for (int i = 0; i<servers.length; i++){
			String server = servers[i]+(String)a.get("DOMAIN");
			for (int x = 0; x<ports.length; x++){
				LDAPComm ldap = new LDAPComm(a.toString(), "ldap://"+server+":"+ports[x]+"/"+a.get("URI"), timeout, this);
				if (a.get("USER") != null && ((String)a.get("USER")).length()>0){
					ldap.setCredentials((String)a.get("USER"), (String)a.get("PWD"));
				}
				String result = "";
				if (((String)a.get("METHOD")).equals("GET")){
					try {
						result = ldap.get();
						
						if (result.contains((String)a.get("VALIDATION"))){
							rtn.put("ldap://"+server+":"+ports[x]+"/"+a.get("URI"), "PASSED");
							pass++;
						} else if(result.startsWith("WARNING")){
							rtn.put("ldap://"+server+":"+ports[x]+"/"+a.get("URI"), result);
							warn++;
							pass++;
						} else {
							rtn.put("ldap://"+server+":"+ports[x]+"/"+a.get("URI"), "FAILED; Invalid Response%"+result);
							fail++;
							continue;
						}
					} catch (Exception e) {
						rtn.put("ldap://"+server+":"+ports[x]+"/"+a.get("URI"), "FAILED;"+e.toString()+": "+e.getMessage());
						fail++;
						log.error("ldap://"+server+":"+ports[x]+"/"+a.get("URI") + " Failed.", e);
						continue;
					} 
				} 
			}
		}
		if (fail == 0 && warn == 0){
			rtn.put("RESULT", "PASSED");
			return;
		} else if (fail == 0 && warn>0){
			rtn.put("RESULT", "WARNING");
			if (email){
				if (a.get("WARN") != null && Boolean.parseBoolean((String)a.get("WARN"))){
					String dest = (String)a.get("EMAIL");
					if (dest == null || dest.length()<4){
						dest = System.getProperty("alert.default.email");
					} else if (System.getProperty("alert.default.always").equals("true")) {
						dest = dest + "," + System.getProperty("alert.default.email");
					}
					Email e = new Email(a.toString(), rtn, notes);
					e.setDestination(dest);
					e.send();
				}
			}
			return;
		} else {
			rtn.put("RESULT", "FAILED");
			if (email){
				String dest = (String)a.get("EMAIL");
				if (dest == null || dest.length()<4){
					dest = System.getProperty("alert.default.email");
				} else if (System.getProperty("alert.default.always").equals("true")) {
					dest = dest + "," + System.getProperty("alert.default.email");
				}
				Email e = new Email(a.toString(), rtn, notes);
				e.setDestination(dest);
				e.send();
			}
			return;
		}
		
	}
	private void LDAPSTest(String vip) {
		// TODO Auto-generated method stub
		
	}
	private void LDAPTest(String vip) {
		// TODO Auto-generated method stub
		
	}
	private void httpsTest(String vip) {
		String result = null;
		httpsComm htc = new httpsComm(a.toString(), vip+"/"+a.get("URI"), (String)a.get("MSG"),timeout, (String)a.get("CONTENT-TYPE"), gzip, usePxy, this, a);
		if (a.get("USER") != null && ((String)a.get("USER")).length()>0){
			htc.setCredentials((String)a.get("USER"), (String)a.get("PWD"));
		}
		if (((String)a.get("METHOD")).equals("GET")){
			try {
				result = htc.get();
				if (result.contains((String)a.get("VALIDATION"))){
					rtn.put(vip+"/"+a.get("URI"), "PASSED");
					pass++;
				} else if(result.startsWith("WARNING")){
					rtn.put(vip+"/"+a.get("URI"), result);
					warn++;
					pass++;
				} else {
					rtn.put(vip+"/"+a.get("URI"), "FAILED; Invalid Response%"+result);
					fail++;
				}
			} catch (Exception e) {
				fail++;
				rtn.put(vip+"/"+a.get("URI"), "FAILED;"+e.toString()+": "+e.getMessage());
				result=e.getMessage();
				log.error("Error testing URL "+vip+"/"+a.getFieldType("URI"), e);
			}
			
		} else if (((String)a.get("METHOD")).equals("POST")){
			try {
				result = htc.post();
				if (result.contains((String)a.get("VALIDATION"))){
					pass++;
					rtn.put(vip+"/"+a.get("URI"), "PASSED");
				} else if(result.startsWith("WARNING")){
					rtn.put(vip+a.get("URI"), result);
					warn++;
					pass++;
				} else {
					fail++;
					rtn.put(vip+"/"+a.get("URI"), "FAILED; Invalid Response%"+result);
				}
			} catch (Exception e) {
				fail++;
				rtn.put(vip+"/"+a.get("URI"), "FAILED;"+e.toString()+": "+e.getMessage());
				result=e.getMessage();
				log.error("Error testing URL "+vip+"/"+a.getFieldType("URI"), e);
			}
		}
		
	}
	private void httpTest(String vip) {
		String result = null;
		httpComm htc = new httpComm(vip+"/"+a.get("URI"), (String)a.get("MSG"), timeout, (String)a.get("CONTENT-TYPE"), false, gzip, usePxy, this, a);
		if (((String)a.get("METHOD")).equals("GET")){
			try {
				result = htc.get();
				if (result.contains((String)a.get("VALIDATION"))){
					pass++;
					rtn.put(vip+"/"+a.get("URI"), "PASSED");
				} else {
					fail++;
					rtn.put(vip+"/"+a.get("URI"), "FAILED; Invalid Response%"+result);
				}
			} catch (Exception e) {
				fail++;
				rtn.put(vip+"/"+a.get("URI"), "FAILED;"+e.getMessage());
				result=e.getMessage();
				log.error("Error testing URL "+vip+"/"+a.getFieldType("URI"), e);
			}
		} else if (((String)a.get("METHOD")).equals("POST")){
			try {
				result = htc.post();
			
				if (result.contains((String)a.get("VALIDATION"))){
					pass++;
					rtn.put(vip+"/"+a.get("URI"), "PASSED");
				} else {
					fail++;
					rtn.put(vip+"/"+a.get("URI"), "FAILED; Invalid Response%"+result);
				}
			} catch (Exception e) {
				fail++;
				rtn.put(vip+"/"+a.get("URI"), "FAILED;"+e.getMessage());
				log.error("Error testing URL "+vip+"/"+a.getFieldType("URI"), e);
			}
		}
	}
	private void tcpTest(String vip){
		String[] vipSplit = vip.split(":");
		String result = null;
		TCPComm tcp = new TCPComm(vip, Integer.parseInt(vipSplit[2]), (String)a.get("MSG"), timeout, cl, this, a);
		try {
			result = tcp.get();
		
			if (result.contains((String)a.get("VALIDATION"))){
				pass++;
				rtn.put((String)a.get("VIP"), "PASSED");
			} else {
				fail++;
				rtn.put((String)a.get("VIP"), "FAILED; Invalid Response%"+result);
			}
		} catch (Exception e) {
			fail++;
			rtn.put((String)a.get("VIP"), "FAILED;"+e.getClass().getName()+ ": " +e.getMessage());
			log.error("Error testing URL " + a.getFieldType("VIP"), e);
		} 
	}
	private void udpTest(String vip){
		String[] vipSplit = vip.split(":");
		String result = null;
		UDPComm udp = new UDPComm(vip, Integer.parseInt(vipSplit[2]), (String)a.get("MSG"), timeout, null, null, a);
		try {
			result = udp.get();
			if (result.contains((String)a.get("VALIDATION"))){
				pass++;
				rtn.put((String)a.get("VIP"), "PASSED");
			} else {
				fail++;
				rtn.put((String)a.get("VIP"), "FAILED; Invalid response%"+result);
			}
		} catch (Exception e) {
			fail++;
			rtn.put((String)a.get("VIP"), "FAILED;"+e.getClass().getName()+ ": " +e.getMessage());
			log.error("Error testing URL " + a.getFieldType("VIP"), e);
		} 
	} 
	private void udpTest() {
		final CountDownLatch cl = new CountDownLatch(servers.length*ports.length);
		//Thread[] t = new Thread[al.count];
		for (int i = 0; i<servers.length; i++){
			String server = servers[i]+(String)a.get("DOMAIN");
			for (int x = 0; x<ports.length; x++){
				try {
					UDPComm u = new UDPComm(server, Integer.parseInt(ports[x]), (String)a.get("MSG"), timeout, cl, this, a);
					Thread t = new Thread(u);
					t.start();
				} catch (Exception e){
					rtn.put("UDP://"+server+":"+ports[x]+"/"+a.get("URI"), "FAILED;"+e.toString()+": "+e.getMessage());			
					fail++;
					log.error("Error testing URL UDP://"+server+":"+ports[x]+"/"+a.get("URI"), e);
					continue;
				}
			}
		}
		try{
			cl.await();
		} catch (InterruptedException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		if (fail == 0){
			rtn.put("RESULT", "PASSED");
			return;
		} else {
			rtn.put("RESULT", "FAILED");
			if (email){
				String dest = (String)a.get("EMAIL");
				if (dest == null || dest.length()<4){
					dest = System.getProperty("alert.default.email");
				} else if (System.getProperty("alert.default.always").equals("true")) {
					dest = dest + "," + System.getProperty("alert.default.email");
				}
				Email e = new Email(a.toString(), rtn, notes);
				e.setDestination(dest);
				e.send();
			}
			return;
		}
		
	}
	private void tcpTest() {
		final CountDownLatch cl = new CountDownLatch(servers.length*ports.length);
		for (int i = 0; i<servers.length; i++){
			String server = servers[i]+(String)a.get("DOMAIN");
			for (int x = 0; x<ports.length; x++){
				try {
					TCPComm tcp = new TCPComm(server, Integer.parseInt(ports[x]), (String)a.get("MSG"), timeout, cl, this, a);
					Thread t = new Thread(tcp);
					t.start();
				} catch (Exception e){
					rtn.put("TCP://"+server+":"+ports[x]+"/"+a.get("URI"), "FAILED;"+e.toString()+": "+e.getMessage());
					fail++;
					log.error("TCP://"+server+":"+ports[x]+"/"+a.get("URI") + " Failed.", e);
					continue;
				}

			}
		}
		try {
			cl.await();
		} catch (InterruptedException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}
		if (fail == 0){
			rtn.put("RESULT", "PASSED");
			return;
		} else {
			rtn.put("RESULT", "FAILED");
			if (email){
				String dest = (String)a.get("EMAIL");
				if (dest == null || dest.length()<4){
					dest = System.getProperty("alert.default.email");
				} else if (System.getProperty("alert.default.always").equals("true")) {
					dest = dest + "," + System.getProperty("alert.default.email");
				}
				Email e = new Email(a.toString(), rtn, notes);
				e.setDestination(dest);
				e.send();
			}
			return;
		}
	}
	private void httpTest() {
		for (int i = 0; i<servers.length; i++){
			String server = servers[i]+(String)a.get("DOMAIN");
			for (int x = 0; x<ports.length; x++){
				String result = null;
				httpComm htc = new httpComm("http://"+server+":"+ports[x]+"/"+a.get("URI"), (String)a.get("MSG"), timeout, (String)a.get("CONTENT-TYPE"), false, gzip, usePxy, this, a);
				if (((String)a.get("METHOD")).equals("GET")){
					try {
						result = htc.get();					
						if (result.contains((String)a.get("VALIDATION"))){
							rtn.put("http://"+server+":"+ports[x]+"/"+a.get("URI"), "PASSED");
							pass++;
							continue;
						} else {
							rtn.put("http://"+server+":"+ports[x]+"/"+a.get("URI"), "FAILED; Invalid Response%"+result);
							fail++;
							continue;
						}
					} catch (Exception e) {
						rtn.put("http://"+server+":"+ports[x]+"/"+a.get("URI"), "FAILED;"+e.toString()+": "+e.getMessage());
						fail++;
						log.error("http://"+server+":"+ports[x]+"/"+a.get("URI") + " Failed.", e);
						continue;
					}
				} else if (((String)a.get("METHOD")).equals("POST")){
					try {
						result = htc.post();
						if (result.contains((String)a.get("VALIDATION"))){
							rtn.put("http://"+server+":"+ports[x]+"/"+a.get("URI"), "PASSED");
							pass++;
						} else {
							rtn.put("http://"+server+":"+ports[x]+"/"+a.get("URI"), "FAILED; Invalid Response%"+result);
							fail++;
							continue;
						}
					} catch (Exception e) {
						rtn.put("http://"+server+":"+ports[x]+"/"+a.get("URI"), "FAILED;"+e.toString()+": "+e.getMessage());
						fail++;
						log.error("http://"+server+":"+ports[x]+"/"+a.get("URI") + " Failed.", e);
						continue;
					}
				}
		
			}
	}
		//System.out.println("Failed: " + fail + System.lineSeparator() + "Passed: " + pass);
		if (fail == 0 && warn == 0){
			rtn.put("RESULT", "PASSED");
			return;
		} else if (fail == 0 && warn>0){
			rtn.put("RESULT", "WARNING");
			if (email){
				if (a.get("WARN") != null && Boolean.parseBoolean((String)a.get("WARN"))){
					String dest = (String)a.get("EMAIL");
					if (dest == null || dest.length()<4){
						dest = System.getProperty("alert.default.email");
					} else if (System.getProperty("alert.default.always").equals("true")) {
						dest = dest + "," + System.getProperty("alert.default.email");
					}
					Email e = new Email(a.toString(), rtn, notes);
					e.setDestination(dest);
					e.send();
				}
			}
			return;
		} else {
			rtn.put("RESULT", "FAILED");
			if (email){
				String dest = (String)a.get("EMAIL");
				if (dest == null || dest.length()<4){
					dest = System.getProperty("alert.default.email");
				} else if (System.getProperty("alert.default.always").equals("true")) {
					dest = dest + "," + System.getProperty("alert.default.email");
				}
				Email e = new Email(a.toString(), rtn, notes);
				e.setDestination(dest);
				e.send();
			}
			return;
		}
}
	private void httpsTest() {
		for (int i = 0; i<servers.length; i++){
			String server = servers[i]+(String)a.get("DOMAIN");
			for (int x = 0; x<ports.length; x++){
				httpsComm htc = new httpsComm(a.toString(), "https://"+server+":"+ports[x]+"/"+a.get("URI"), (String)a.get("MSG"),timeout, (String)a.get("CONTENT-TYPE"), gzip, usePxy, this, a);
				if (a.get("USER") != null && ((String)a.get("USER")).length()>0){
					htc.setCredentials((String)a.get("USER"), (String)a.get("PWD"));
				}
				String result = "";
				if (((String)a.get("METHOD")).equals("GET")){
					try {
						result = htc.get();
						
						if (result.contains((String)a.get("VALIDATION"))){
							rtn.put("https://"+server+":"+ports[x]+"/"+a.get("URI"), "PASSED");
							pass++;
						} else if(result.startsWith("WARNING")){
							rtn.put("https://"+server+":"+ports[x]+"/"+a.get("URI"), result);
							warn++;
							pass++;
						} else {
							rtn.put("https://"+server+":"+ports[x]+"/"+a.get("URI"), "FAILED; Invalid Response%"+result);
							fail++;
							continue;
						}
					} catch (Exception e) {
						rtn.put("https://"+server+":"+ports[x]+"/"+a.get("URI"), "FAILED;"+e.toString()+": "+e.getMessage());
						fail++;
						log.error("https://"+server+":"+ports[x]+"/"+a.get("URI") + " Failed.", e);
						continue;
					} 
				} else if (((String)a.get("METHOD")).equals("POST")){
					try {
						result = htc.post();			
						if (result.contains((String)a.get("VALIDATION"))){
							rtn.put("https://"+server+":"+ports[x]+"/"+a.get("URI"), "PASSED");
							pass++;
							continue;
						} else if(result.startsWith("WARNING")){
							rtn.put("https://"+server+":"+ports[x]+"/"+a.get("URI"), result);
							warn++;
							pass++;
						} else if (result.equals("FAILED")){
							fail++;
							continue;
						} else {
							rtn.put("https://"+server+":"+ports[x]+"/"+a.get("URI"), "FAILED; Invalid Response%"+result);
							fail++;
							continue;
						}
					} catch (Exception e) {
						rtn.put("https://"+server+":"+ports[x]+"/"+a.get("URI"), "FAILED;"+e.toString()+": "+e.getMessage());
						fail++;
						log.error("https://"+server+":"+ports[x]+"/"+a.get("URI") + " Failed.", e);
						continue;
					} 
				}
			}
		}
		if (fail == 0 && warn == 0){
			rtn.put("RESULT", "PASSED");
			return;
		} else if (fail == 0 && warn>0){
			rtn.put("RESULT", "WARNING");
			if (email){
				if (a.get("WARN") != null && Boolean.parseBoolean((String)a.get("WARN"))){
					String dest = (String)a.get("EMAIL");
					if (dest == null || dest.length()<4){
						dest = System.getProperty("alert.default.email");
					} else if (System.getProperty("alert.default.always").equals("true")) {
						dest = dest + "," + System.getProperty("alert.default.email");
					}
					Email e = new Email(a.toString(), rtn, notes);
					e.setDestination(dest);
					e.send();
				}
			}
			return;
		} else {
			rtn.put("RESULT", "FAILED");
			if (email){
				String dest = (String)a.get("EMAIL");
				if (dest == null || dest.length()<4){
					dest = System.getProperty("alert.default.email");
				} else if (System.getProperty("alert.default.always").equals("true")) {
					dest = dest + "," + System.getProperty("alert.default.email");
				}
				Email e = new Email(a.toString(), rtn, notes);
				e.setDestination(dest);
				e.send();
			}
			return;
		}
	}
	@Override
	public void run() {
		runTest();	
	}
	public TestCase(boolean e, boolean h){
		this.email = e;
		this.history = h;
	}
	public HashMap<String, String> runTest(Application a){
		//Test building vars
		this.a = a;
		runTest();

		return rtn;
	}
	public void installCert(String[] args) {
		if (parent != null) parent.QueueCert(args);
		
	}
}

