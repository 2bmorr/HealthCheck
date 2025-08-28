package comms.handlers;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.zip.GZIPInputStream;

import org.apache.log4j.Logger;

import Resources.gZip;
import body.Application;
import body.TestCase;

public class proxyComm {
	Logger log = Logger.getLogger(proxyComm.class);
	private final String USER_AGENT = "Mozilla/5.0";
	private String url = "";
	private File postFile = null;
	private String msg;
	private boolean gzip;
	int timeout = 60;
	private String cType = "text/xml";
	Proxy proxy;
	TestCase parent;
	Application a;
		
	public proxyComm(String url, File postFile, int timeout, boolean ssl, boolean gzip, TestCase parent, Application a) {
		this.url = url;
		this.parent = parent;
		this.a = a;
		if (postFile != null){
//			System.out.println(postFile.getAbsolutePath());
			this.postFile = postFile;
		}
		this.gzip = gzip;
		if (timeout != 0){
			this.timeout = timeout;
		}
	}

	public proxyComm(Application a) {
		
	}

	public proxyComm(String pxyHost, int pxyPort, String URL, int timeout, String cType, boolean ssl2, boolean gzip2, TestCase parent, Application a) {
		//initiate the connection to the proxy
		this.proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress(pxyHost, pxyPort));
		this.parent = parent;
		this.a = a;
		this.url = URL;
		this.gzip = gzip2;
		if (timeout != 0){
			this.timeout = timeout;
		}
		if (cType != null)this.cType = cType;
	}

	// HTTP GET request
	public String get() throws Exception {
		long startTime = System.currentTimeMillis();
		String result = "";
		String status = "PASSED";
		URL myurl = new URL(url);
		HttpURLConnection con = (HttpURLConnection)myurl.openConnection(proxy);
		con.setConnectTimeout(timeout*1000);
		con.setReadTimeout(timeout*1000);

		// optional default is GET
		con.setRequestMethod("GET");

		//add request header
		con.setRequestProperty("User-Agent", USER_AGENT);
		if (gzip){
			con.setRequestProperty("Content-Encoding", "gzip");
		}

		int responseCode = con.getResponseCode();
//		System.out.println("\nSending 'GET' request to URL : " + url);
//		System.out.println("Response Code : " + responseCode);
			
		if (!Integer.toString(responseCode).startsWith("2")){
			if (Integer.toString(responseCode).startsWith("3")){
				return "FAILED with redirect to " + con.getHeaderField("Location");
			}
			return "FAILED. Response code was " + responseCode;
		}

		BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
		String inputLine;
		StringBuffer response = new StringBuffer();

		while ((inputLine = in.readLine()) != null) {
			response.append(inputLine);
		}
		in.close();

		//print result
		//System.out.println(response.toString());
		return response.toString();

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