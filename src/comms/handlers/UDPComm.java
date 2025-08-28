package comms.handlers;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.concurrent.CountDownLatch;

import org.apache.log4j.Logger;

import body.Application;
import body.TestCase;

public class UDPComm implements Runnable{
	Logger log = Logger.getLogger(UDPComm.class);
	String url;
	String msg;
	int port;
	CountDownLatch cl;
	int timeout = 60;
	TestCase parent;
	String resp;
	Application a;
	
	public UDPComm(String url, int port, String msg, int timeout, CountDownLatch cl, TestCase parent, Application a) {
		this.url = url;
		this.msg = msg;
		this.port = port;
		this.cl = cl;
		this.parent = parent;
		this.a = a;
		if (timeout != 0)this.timeout = timeout;
	}
	
	public String get(){
		long startTime = System.currentTimeMillis();
		String status = "PASSED";
		String errorMsg = null;
		DatagramSocket s = null;
		try {
			s = new DatagramSocket();
			s.setSoTimeout(timeout*1000);
			byte[] b = msg.getBytes();
			InetAddress i = InetAddress.getByName(url);
			DatagramPacket packet = new DatagramPacket(b, b.length, i, port);
			s.send(packet);
			packet = new DatagramPacket(b, b.length);
			s.receive(packet);
			resp = new String(packet.getData());
			s.close();
			if (parent != null){
				if (parent.valid(resp)){
					parent.Return(url+":"+port, "PASSED");
					parent.passed();
				} else {
					parent.Return(url+":"+port, "FAILED; Invalid Response%"+resp);
					parent.failed();
				}
			}
			if (cl != null){
				cl.countDown();
			}
			long endTime = System.currentTimeMillis();
			long duration = (endTime - startTime);
			recordResponseTime(a.toString(), extractServerName(url), duration, status, errorMsg);
			return resp;
			
		} catch (Exception e) {
			parent.Return(url+":"+port, "FAILED;"+e.toString()+": "+e.getMessage());			
			parent.failed();
			s.close();
			e.printStackTrace();
			resp = "FAIL";
			return "FAIL";
		
		}
	}
	public String getResponse(){
		return resp;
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
	@Override
	public void run() {
		// TODO Auto-generated method stub
		resp = get();
		cl.countDown();
	}
}
