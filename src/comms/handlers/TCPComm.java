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

import body.TestCase;

public class TCPComm implements Runnable{
	Logger log = Logger.getLogger(TCPComm.class);
	String url;
	String msg;
	int port;
	int timeout=60;
	CountDownLatch cl;
	TestCase parent;
	
	public TCPComm(String url, int port, String msg, int timeout, CountDownLatch cl, TestCase parent) {
		this.url = url;
		this.msg = msg;
		this.port = port;
		this.timeout = timeout;
		this.cl = cl;
		this.parent = parent;
	}
	
	public String get(){
		String resp = "FAIL";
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
				System.out.print("");
				try {
					Thread.sleep(1000);
				} catch (InterruptedException e) {
					e.printStackTrace();
					s.close();
					if (parent != null){
						parent.Return(url+":"+port, "FAILED; failed durring thread sleep (local error)");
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
						parent.Return(url+":"+port, "FAILED; Timed Out");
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
					parent.Return(url+":"+port, "FAILED; Invalid Response%"+resp);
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
			
			return "FAIL";
		}
		
		
		return resp;
		//System.out.println(fName+i+": " + resp.size());
	}

	@Override
	public void run() {
		// TODO Auto-generated method stub
		get();
	}
}
