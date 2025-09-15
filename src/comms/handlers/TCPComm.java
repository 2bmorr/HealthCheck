package comms.handlers;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.concurrent.CountDownLatch;

import org.apache.log4j.Logger;

import body.Application;
import body.TestCase;

public class TCPComm implements Runnable{
	Logger log = Logger.getLogger(TCPComm.class);
	String url;
	String msg;
	int port;
	int timeout=60;
	CountDownLatch cl;
	TestCase parent;
	Application a;
	
	public TCPComm(String url, int port, String msg, int timeout, CountDownLatch cl, TestCase parent, Application a) {
		this.url = url;
		this.msg = msg;
		this.port = port;
		this.timeout = timeout;
		this.cl = cl;
		this.parent = parent;
		this.a = a;
	}
	
	public String get(){
		String resp = "FAIL";
		long startTime = System.currentTimeMillis();
		String status = "PASSED";
		String errorMsg = null;
//		System.out.println("Trying " + url+":"+port);
		Socket s;
		try {
			s = new Socket(url, port);
			s.setSoTimeout(timeout*1000);
			PrintWriter out = new PrintWriter(s.getOutputStream(), true);
			BufferedReader in = new BufferedReader(new InputStreamReader(
					s.getInputStream()));
//			System.out.println("sending message");
			out.println(msg);
//			System.out.println("message sent");
			int count = 0;
			while (!in.ready()){
				//System.out.print("");
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
					e.printStackTrace();
					s.close();
					if (parent != null){
						errorMsg="FAILED; failed durring thread sleep (local error)";
						// Record response time to database using enhanced SQLQueue

						parent.Return(url+":"+port, errorMsg);
						parent.failed();
					}
					if (cl != null){
						cl.countDown();
					}
					break;
				}
				count++;
				if (count>timeout){
					s.close();
					if (parent != null){

						errorMsg="FAILED; Timed Out";

						parent.Return(url+":"+port, errorMsg);
						parent.failed();
					}
					if (cl != null){
						cl.countDown();
					}
					break;
				}
			}
			while (in.ready()){
				if (resp.equals("FAIL")) resp = "";
				resp= resp + in.readLine();
			}
//			System.out.println(resp.length());
			s.close();
			if (parent != null){
				if (parent.valid(resp)){
					parent.Return(url+":"+port, "PASSED");
					parent.passed();
				} else {
					if (resp.length()<1) resp="Empty Response";
					errorMsg="FAILED; Invalid Response "+resp;
					parent.Return(url+":"+port, errorMsg);
					parent.failed();
				}
			}
			if (cl != null){
				cl.countDown();
			}
		} catch (Exception e1) {
			if (parent != null){
				parent.Return(url+":"+port, "FAILED;"+e1.toString()+": "+e1.getMessage());			
				parent.failed();
			}
			if (cl != null){
				cl.countDown();
			}
			e1.printStackTrace();
			resp = "FAIL";
			
		}
		
		long endTime = System.currentTimeMillis();
		long duration = (endTime - startTime);
		recordResponseTime(a.toString(), extractServerName(url), duration, status, errorMsg);
		return resp;
		//System.out.println(fName+i+": " + resp.size());
	}

	@Override
	public void run() {
		// TODO Auto-generated method stub
		get();
	}
	private void recordResponseTime(String testName, String serverName, long responseTimeMs, String status, String errorMessage) {
		try {
			if (parent != null && parent.getSQLQueue() != null) {
				String sql = "INSERT INTO RESPONSE_TIMES (TEST_NAME, SERVER_NAME, RESPONSE_TIME_MS, TEST_STATUS, ERROR_MESSAGE) VALUES (?, ?, ?, ?, ?)";
				Object[] params = {testName, serverName, (int)responseTimeMs, status, errorMessage};
				parent.getSQLQueue().addQuery(sql, params);
			}
		} catch (Exception e) {
			log.error("Failed to record response time: " + e.getMessage());
		}
	}
	
	/**
	 * Extracts server name from URL
	 */
	private String extractServerName(String url) {
		try {
			String[] splitURL=url.split("/");
			String server = splitURL[2];
			if (server.contains("/")) {
				server = server.substring(0, server.indexOf("/"));
			}
			if (server.contains(":")) {
				server = server.substring(0, server.indexOf(":"));
			}
			return server;
		} catch (Exception e) {
			log.error("Failed to extract server name from URL: " + url);
		}
		return url;
	}
}
