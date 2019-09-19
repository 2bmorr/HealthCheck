package comms.handlers;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.concurrent.CountDownLatch;

import org.apache.log4j.Logger;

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
	
	public UDPComm(String url, int port, String msg, int timeout, CountDownLatch cl, TestCase parent) {
		this.url = url;
		this.msg = msg;
		this.port = port;
		this.cl = cl;
		this.parent = parent;
		if (timeout != 0)this.timeout = timeout;
	}
	
	public String get(){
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
	@Override
	public void run() {
		// TODO Auto-generated method stub
		resp = get();
		cl.countDown();
	}
}
