package comms.handlers;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.security.cert.Certificate;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import java.util.zip.GZIPInputStream;

import javax.net.ssl.HttpsURLConnection;

import org.apache.log4j.Logger;

import Resources.gZip;
import Utils.Decrypt;
import Utils.InstallCert;
import body.Application;
import body.MyCert;
import body.TestCase;
import comms.SSLUtilities;

public class httpsComm {
	Logger log = Logger.getLogger(httpsComm.class);
	private final String USER_AGENT = "Mozilla/5.0";
	private String url = "";
	private String msg = null;
	private String user = null;
	private String pwd = null;
	private String testName = "";
	private boolean gzip;
	private boolean authenticate = false;
	TestCase parent;
	Application a;

	private String cType = "text/xml";
	private int SSLDaysNotice = 30;
	
	int timeout = 60;

	public httpsComm(String testName, String url, String msg, int timeout, String cType, boolean gzip, boolean usePxy, TestCase parent, Application a) {
	/*
	 * @PARAMS
	 * url - The connection url
	 * msg - The post message (if applicable)
	 * timeout - The period to wait. default is 60 seconds
	 * cType - The content-type header
	 * gzip - true if message should be gzip compressed

	 */
		this.parent = parent;
		this.a = a;
		this.testName = testName;
		this.url = url;		
		this.gzip=gzip;
		if (msg != null) this.msg = msg;
		if (timeout != 0)this.timeout = timeout;
		if (cType != null) this.cType = cType;
		String configSSLWarn = System.getProperty("SSL.WARN.DAYSTOEXPIRE");
		if (configSSLWarn != null && configSSLWarn.length()>0) {
			SSLDaysNotice = Integer.parseInt(configSSLWarn);
		}
	}

	// HTTP GET request
	
	public void setCredentials(String user, String pwd){
	/*
	 * @PARAMS
	 * user - Username for authenticated services
	 * pwd - password for authenticated services
	 * authTime - When authentication should occur
	 */
		this.user = user;
		this.pwd = pwd;
		this.authenticate = true;
	}
	public String get() throws Exception {
		Calendar c = Calendar.getInstance();
		Date today = c.getTime();
		SSLUtilities.trustAllHostnames();
		SSLUtilities.trustAllHttpsCertificates();
		URL obj = new URL(url);
		HttpsURLConnection cx = null;
		cx = (HttpsURLConnection)obj.openConnection();
		cx.setConnectTimeout(timeout*1000);
		cx.setReadTimeout(timeout*1000);
		cx.setRequestProperty("Content-Type", cType);
		if(null != a.get("ACCEPT") && ((String)a.get("ACCEPT")).length()>0) {
			cx.setRequestProperty("Accept", (String)a.get("ACCEPT"));
		}
		
		// check if we need to pass in a username/password
		if (authenticate){
			//get the username and password from the test case
			String userPassword = user+":"+Decrypt.text(pwd);
			@SuppressWarnings("restriction")
			// give the user:password base64 encoding
			String encoding = new sun.misc.BASE64Encoder().encode(userPassword.getBytes());
			//set the header property
			cx.setRequestProperty("Authorization", "Basic " + encoding);
		}

		// optional default is GET
		cx.setRequestMethod("GET");

		//add request header
		cx.setRequestProperty("User-Agent", USER_AGENT);


		int responseCode = cx.getResponseCode();
		String encoding = cx.getHeaderField("Content-Encoding");
		//System.out.println("\nSending 'GET' request to URL : " + url);
		//System.out.println("Response Code : " + responseCode);
		
		//handle the certificates
		//first add the certs to the truststore
		String server = url.replace("https://", "");
		server = server.substring(0, server.indexOf("/"));
		String[] args = new String[] {server, System.getProperty("truststore.password"), System.getProperty("truststore.path")};
		//System.out.println("installing certs from " + server);
		
		//now check the validity of the certs
		Certificate[] certs = cx.getServerCertificates();
		for (Certificate cert : certs){
			MyCert mc = new MyCert(cert);
			mc.setServerName(obj.getHost());
			mc.setAppName(testName);
			parent.addCert(mc);
			int diff = (int) getDateDiff(today, mc.getExpiryDate(), TimeUnit.DAYS);
			if (!Boolean.parseBoolean(System.getProperty("IGNORE_EXPIRING_CERTS"))&&
					diff<=SSLDaysNotice && diff>0){
				log.warn("URL " + obj.toString() + " certificate expires in " + diff + " days");
				parent.installCert(args);
				return "WARNING; Cert expires " + mc.getExpiryDate();
			} else if (!Boolean.parseBoolean(System.getProperty("IGNORE_EXPIRING_CERTS"))&&
					 diff<=0){
				return "Cert expired " + mc.getExpiryDate();
			}
		}
		
		if (!Integer.toString(responseCode).startsWith("2")){
			if (Integer.toString(responseCode).startsWith("3")){
				parent.installCert(args);
				return "redirect to " + cx.getHeaderField("Location");
			}
			parent.installCert(args);
			return "Response code was " + responseCode;
		}
		if (encoding!=null && encoding.toLowerCase().equals("gzip")){
			gzip = true;
		}
		BufferedReader in = new BufferedReader(
		        new InputStreamReader(cx.getInputStream()));
		String inputLine;
		StringBuffer response = new StringBuffer();

		while ((inputLine = in.readLine()) != null) {
			response.append(inputLine);
		}

		in.close();
		
		/*
		 * Fetch the certs and store them in a truststore
		 */
		
		//print result
		//System.out.println(url.toString() + " - " + response.toString());
		parent.installCert(args);
		return response.toString();
	}

	// HTTP POST request
	public String post() throws Exception {
		Calendar c = Calendar.getInstance();
		Date today = c.getTime();
		SSLUtilities.trustAllHostnames();
		SSLUtilities.trustAllHttpsCertificates();
		URL obj = new URL(url);
		HttpsURLConnection con = (HttpsURLConnection) obj.openConnection();
		con.setConnectTimeout(timeout*1000);
		con.setReadTimeout(timeout*1000);
		//add request header
		con.setRequestMethod("POST");
		con.setRequestProperty("Content-Type", cType);
		//con.setRequestProperty("User-Agent", USER_AGENT);
		con.setRequestProperty("Accept-Language", "en-US,en;q=0.5");
		if (authenticate){
			String userPassword = user+":"+Decrypt.text(pwd);
			@SuppressWarnings("restriction")
			String encoding = new sun.misc.BASE64Encoder().encode(userPassword.getBytes());
			con.setRequestProperty("Authorization", "Basic " + encoding);
		}
	    if (gzip){
			con.setRequestProperty("Content-Encoding", "gzip");
			con.setRequestProperty("Accept-Encoding", "gzip");
	    	msg = gZip.compress(msg);
	    }


		// Send post request
		con.setDoOutput(true);
		

		
		DataOutputStream wr = new DataOutputStream(con.getOutputStream());
		wr.writeBytes(msg);
		wr.flush();
		wr.close();
		con.connect();
		//handle the certificates
		//first add the certs to the truststore
		String server = url.replace("https://", "");
		server = server.substring(0, server.indexOf("/"));
		String[] args = new String[] {server, System.getProperty("truststore.password"), System.getProperty("truststore.path")};
		//System.out.println("installing certs from " + server);

		
		//now check the validity of the cert
		Certificate[] certs = con.getServerCertificates();
		for (Certificate cert : certs){
			MyCert mc = new MyCert(cert);
			mc.setServerName(obj.getHost());
			mc.setAppName(testName);
			parent.addCert(mc);

			int diff = (int) getDateDiff(today, mc.getExpiryDate(), TimeUnit.DAYS);
			if (!Boolean.parseBoolean(System.getProperty("IGNORE_EXPIRING_CERTS"))&&
					diff<=SSLDaysNotice && diff>0){
				log.warn("URL " + obj.toString() + " ssl cert expires in " + diff + " days");
				return "WARNING; Cert expires " + mc.getExpiryDate();
			} else if (!Boolean.parseBoolean(System.getProperty("IGNORE_EXPIRING_CERTS"))&&
					 diff<=0){
				return "FAILED; Cert expired " + mc.getExpiryDate();
			}
		}
		
		//Continue validating the test response
		int responseCode = con.getResponseCode();
		String encoding = con.getHeaderField("Content-Encoding");
/*		Map<String, java.util.List<String>>headermap = con.getHeaderFields();
		String[] header = headermap.keySet().toArray(new String[headermap.size()]);
		for (int i = 0; i<header.length; i++){
			System.out.println(header[i] + " = " + headermap.get(header[i]).get(0));
		}*/
		//System.out.println("\nSending 'GET' request to URL : " + url);
		//System.out.println("Response Code : " + responseCode);

		
		if (!Integer.toString(responseCode).startsWith("2")){
			if (Integer.toString(responseCode).startsWith("3")){
				return "FAILED with redirect to " + con.getHeaderField("Location");
			}
			return "FAILED. Response code was " + responseCode;
		}
		if (encoding!=null && encoding.toLowerCase().equals("gzip")){
			gzip = true;
		}
		BufferedReader in;
		String inputLine;
		StringBuffer response = new StringBuffer();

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
		in.close();

		//print result
		
		//System.out.println(response.toString());
		String rtn = response.toString();
		//if (gzip) rtn = gZip.compress(rtn);
		parent.installCert(args);
		return rtn;

	}
	/**
	 * Get a diff between two dates
	 * @param date1 the oldest date
	 * @param date2 the newest date
	 * @param timeUnit the unit in which you want the diff
	 * @return the diff value, in the provided unit
	 */
	public static long getDateDiff(Date date1, Date date2, TimeUnit timeUnit) {
	    long diffInMillies = date2.getTime() - date1.getTime();
	    return timeUnit.convert(diffInMillies,TimeUnit.MILLISECONDS);
	}

}