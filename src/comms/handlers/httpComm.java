package comms.handlers;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import java.util.zip.GZIPInputStream;

import org.apache.log4j.Logger;

import Resources.gZip;
import body.Application;
import body.TestCase;

public class httpComm {
	Logger log = Logger.getLogger(httpComm.class);
	private final String USER_AGENT = "Mozilla/5.0";
	private String url = "";
	private File postFile = null;
	private String msg;
	private boolean gzip;
	private boolean usePxy;
	int timeout = 60;
	private String cType = "text/xml";
	Application a;
	TestCase parent;
	
	public httpComm(String url, File postFile, int timeout, boolean ssl, boolean gzip, boolean usePxy, TestCase parent, Application a) {
		this.url = url;
		if (postFile != null){
//			System.out.println(postFile.getAbsolutePath());
			this.postFile = postFile;
		}
		this.gzip = gzip;
		this.usePxy = usePxy;
		if (timeout != 0){
			this.timeout = timeout;
		}
		this.parent = parent;
		this.a = a;
	}

	public httpComm(Application a, int server, int port) {
		this.a = a;
	}

	 public httpComm(String url2, String msg, int timeout, String cType, boolean ssl2, boolean gzip2, boolean usePxy, TestCase parent, Application a) {
		this.url = url2;
		if (msg != null){
			this.msg = msg;
		}
		this.gzip = gzip2;
		this.usePxy = usePxy;
		this.parent = parent;
		this.a = a;
		if (timeout != 0){
			this.timeout = timeout;
		}
		if (cType != null)this.cType = cType;
	}

	// HTTP GET request
	public String get() throws Exception {
		long startTime = System.currentTimeMillis();
		String status = "PASSED";
		String errorMsg = null;
		URL obj = new URL(url);
		HttpURLConnection con = (HttpURLConnection) obj.openConnection();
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
				status = "FAILED";
				errorMsg = "FAILED with redirect to " + con.getHeaderField("Location");
				return errorMsg;
			}
			status = "FAILED";
			errorMsg = "FAILED. Response code was " + responseCode;
			return errorMsg;
		}

		BufferedReader in = new BufferedReader(
		        new InputStreamReader(con.getInputStream()));
		String inputLine;
		StringBuffer response = new StringBuffer();

		while ((inputLine = in.readLine()) != null) {
			response.append(inputLine);
		}
		in.close();
		long endTime = System.currentTimeMillis();
		long duration = (endTime - startTime);
			
		// Record response time to database using enhanced SQLQueue
		recordResponseTime(a.toString(), extractServerName(url), duration, status, errorMsg);
		//print result
		//System.out.println(response.toString());
		return response.toString();

	}

	// HTTP POST request
	public String post() throws Exception {
		long startTime = System.currentTimeMillis();
		String status = "PASSED";
		String errorMsg = null;
		URL obj = new URL(url);
		HttpURLConnection con = (HttpURLConnection) obj.openConnection();
		con.setConnectTimeout(timeout*1000);
		con.setReadTimeout(timeout*1000);

		//add reuqest header
		con.setRequestMethod("POST");
		con.setRequestProperty("Content-Type", cType);
		//con.setRequestProperty("User-Agent", USER_AGENT);
		con.setRequestProperty("Accept-Language", "en-US,en;q=0.5");
		
		if (gzip){
			con.setRequestProperty("Content-Encoding", "gzip");
			con.setRequestProperty("Accept-Encoding", "gzip");
		}
		
		if (postFile != null){
			BufferedReader br = new BufferedReader(new FileReader(postFile));
			try {
				StringBuilder sb = new StringBuilder();
				String line = br.readLine();

				while (line != null) {
					sb.append(line);
					sb.append(System.lineSeparator());
					line = br.readLine();
				}
				msg = sb.toString();
			} finally {
				br.close();
			}
		}
		if (gzip && msg!=null){
//			System.out.println("compressing");
			byte[] b = gZip.gzip(msg.getBytes(Charset.forName("UTF-8")));
			con.setDoOutput(true);
			DataOutputStream wr = new DataOutputStream(con.getOutputStream());
			wr.write(b);
			wr.flush();
			wr.close();
			//msg = new String(gZip.gzip(msg.getBytes(Charset.forName("UTF-8"))), Charset.forName("UTF-8"));
		} else {
/*	    Map<String, List<String>> hdrs = con.getRequestProperties();
	    Set<String> hdrKeys = hdrs.keySet();

	    for (String k : hdrKeys)
	      System.out.println("Key: " + k + "  Value: " + hdrs.get(k));
*/
		// Send post request
		con.setDoOutput(true);
		DataOutputStream wr = new DataOutputStream(con.getOutputStream());
		wr.writeBytes(msg);
		wr.flush();
		wr.close();
		}
		int responseCode = con.getResponseCode();
//		System.out.println("\nSending 'POST' request to URL : " + url);
//		System.out.println("Message Content: " + msg);
//		System.out.println("Post parameters : " + msg);
//		System.out.println("Response Code : " + responseCode);
		String inputLine;

		if (!Integer.toString(responseCode).startsWith("2")){
			if (Integer.toString(responseCode).startsWith("3")){
				return "FAILED with redirect to " + con.getHeaderField("Location");
			}
			return "FAILED. Response code was " + responseCode;
		}
		
		StringBuffer response = new StringBuffer();
		BufferedReader in;
		if (gzip){
			in = new BufferedReader(
			        new InputStreamReader(
			        		new GZIPInputStream(con.getInputStream())
			        		)
			        );
		} else {
			in = new BufferedReader(
		        new InputStreamReader(con.getInputStream()));
		}
			while ((inputLine = in.readLine()) != null) {
				response.append(inputLine);
			}
			long endTime = System.currentTimeMillis();
			long duration = (endTime - startTime);
				
			// Record response time to database using enhanced SQLQueue
			recordResponseTime(a.toString(), extractServerName(url), duration, status, errorMsg);
			in.close();

		//print result
		
//		System.out.println(response.toString());
		String rtn = response.toString();
		return rtn;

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
			if (url.startsWith("http://")) {
				String server = url.replace("http://", "");
				if (server.contains("/")) {
					server = server.substring(0, server.indexOf("/"));
				}
				if (server.contains(":")) {
					server = server.substring(0, server.indexOf(":"));
				}
				return server;
			}
		} catch (Exception e) {
			log.error("Failed to extract server name from URL: " + url);
		}
		return url;
	}
	
	/**
	 * Get a diff between two dates
	 */
	public static long getDateDiff(Date date1, Date date2, TimeUnit timeUnit) {
	    long diffInMillies = date2.getTime() - date1.getTime();
	    return timeUnit.convert(diffInMillies,TimeUnit.MILLISECONDS);
	}

}