package comms.handlers;

import java.security.cert.Certificate;
import java.util.Calendar;
import java.util.Date;
import java.util.Hashtable;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import javax.naming.ldap.*;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocket;

import org.apache.log4j.Logger;

import Utils.Decrypt;
import body.MyCert;
import body.TestCase;
import comms.SSLUtilities;

public class LDAPSComm {
	
/*	Logger log = Logger.getLogger(httpsComm.class);
	private final String USER_AGENT = "Mozilla/5.0";
	private String url = "";
	private String searchContext = null;
	private String user = null;
	private String pwd = null;
	private String testName = "";
	private boolean gzip;
	private boolean authenticate = false;
	TestCase parent;
	private Hashtable<String, String> env = new Hashtable<String, String>();

	private String cType = "text/xml";
	private int SSLDaysNotice = 31;
	
	int timeout = 60;

	public LDAPSComm(String testName, String url, String searchContext, int timeout, String cType, boolean gzip, TestCase parent) {
		
		 * @PARAMS
		 * url - The connection url
		 * msg - The post message (if applicable)
		 * timeout - The period to wait. default is 60 seconds
		 * cType - The content-type header
		 * gzip - true if message should be gzip compressed

		 
		// Setting the LDAP connection information
		
		env.put(Context.PROVIDER_URL, url);
		env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
		env.put(Context.SECURITY_PROTOCOL, "ssl");

		 

		this.parent = parent;
		this.testName = testName;
		this.url = url;		
		this.gzip=gzip;
		if (searchContext != null) this.searchContext = searchContext;
		if (timeout != 0)this.timeout = timeout;
		if (cType != null) this.cType = cType;
	}

		// HTTP GET request
		
	public void setCredentials(String user, String pwd){
		
		 * @PARAMS
		 * user - Username for authenticated services
		 * pwd - password for authenticated services
		 * authTime - When authentication should occur
		 
		env.put(Context.SECURITY_AUTHENTICATION, "simple");
		env.put(Context.SECURITY_PRINCIPAL, "uid="+user+","+System.getProperty("LDAP.Base.DN"));
		env.put(Context.SECURITY_CREDENTIALS, Decrypt.text(pwd));
		this.authenticate = true;
	}
	
	public String get() throws Exception {
		
		 * //list attributes for specific object
		 * Attributes answer = ctx.getAttributes("cn=Ted Geisel, ou=People");
		 *    if (attrs == null) {
      	 * System.out.println("No attributes");
    	 *	} else {
      	 *	 //Print each attribute 
		 *		try {
         *			for (NamingEnumeration ae = attrs.getAll(); ae.hasMore();) {
         * 			Attribute attr = (Attribute) ae.next();
         * 			System.out.println("attribute: " + attr.getID());
		 *
         * 			// print each value 
         * 			for (NamingEnumeration e = attr.getAll(); e.hasMore(); 
         * 				System.out.println("value: " + e.next()));
         *			}
      	 *		} catch (NamingException e) {
         * 			e.printStackTrace();
      	 * 		}
		 
		
		LdapContext ctx = null;
		SSLSession session = null;
		 
		try {
			// Opening the connection
			ctx = new InitialLdapContext(env, null);
			StartTlsResponse tls = (StartTlsResponse) ctx.extendedOperation(new StartTlsRequest());
			session = tls.negotiate();
			Certificate[] certs = session.getPeerCertificates();
					for (Certificate cert : certs){
						MyCert mc = new MyCert(cert);
						mc.setServerName(url.substring(url.lastIndexOf("/"), url.lastIndexOf(":")));
						mc.setAppName(testName);
						parent.addCert(mc);
						int diff = (int) getDateDiff(today, mc.getExpiryDate(), TimeUnit.DAYS);
						if (!Boolean.parseBoolean(System.getProperty("IGNORE_EXPIRING_CERTS"))&&
								diff<=SSLDaysNotice && diff>0){
							log.warn("URL " + obj.toString() + " certificate expires in " + diff + " days");
							return "WARNING; Cert expires " + mc.getExpiryDate();
						} else if (!Boolean.parseBoolean(System.getProperty("IGNORE_EXPIRING_CERTS"))&&
								 diff<=0){
							return "FAILED; Cert expired " + mc.getExpiryDate();
						}
					}
			// Use your context here...
		} catch (NamingException e) {
			System.out.println("Problem occurs during context initialization !");
			e.printStackTrace();
		}
		Calendar c = Calendar.getInstance();
		Date today = c.getTime();
		//SSLUtilities.trustAllHostnames();
		//SSLUtilities.trustAllHttpsCertificates();

			//System.out.println("\nSending 'GET' request to URL : " + url);
			//System.out.println("Response Code : " + responseCode);
		SSLContext sc = SSLContext.getInstance("SSL");
        sc.init(null, new TrustManager[] { trm }, null);
        SSLSocketFactory factory =sc.getSocketFactory();
		SSLSocket socket =(SSLSocket)factory.createSocket(host, port);
        socket.startHandshake();
        SSLSession session = socket.getSession();
        Certificate[] certs = session.getPeerCertificates();
			for (Certificate cert : certs){
				MyCert mc = new MyCert(cert);
				mc.setServerName(obj.getHost());
				mc.setAppName(testName);
				parent.addCert(mc);
				int diff = (int) getDateDiff(today, mc.getExpiryDate(), TimeUnit.DAYS);
				if (!Boolean.parseBoolean(System.getProperty("IGNORE_EXPIRING_CERTS"))&&
						diff<=SSLDaysNotice && diff>0){
					log.warn("URL " + obj.toString() + " certificate expires in " + diff + " days");
					return "WARNING; Cert expires " + mc.getExpiryDate();
				} else if (!Boolean.parseBoolean(System.getProperty("IGNORE_EXPIRING_CERTS"))&&
						 diff<=0){
					return "FAILED; Cert expired " + mc.getExpiryDate();
				}
			}
			
			if (!Integer.toString(responseCode).startsWith("2")){
				if (Integer.toString(responseCode).startsWith("3")){
					return "FAILED; redirect to " + cx.getHeaderField("Location");
				}
				return "FAILED; Response code was " + responseCode;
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

			//print result
			//System.out.println(url.toString() + " - " + response.toString());
			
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
			int responseCode = con.getResponseCode();
			String encoding = con.getHeaderField("Content-Encoding");
			Map<String, java.util.List<String>>headermap = con.getHeaderFields();
			String[] header = headermap.keySet().toArray(new String[headermap.size()]);
			for (int i = 0; i<header.length; i++){
				System.out.println(header[i] + " = " + headermap.get(header[i]).get(0));
			}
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
			return rtn;

		}
		*//**
		 * Get a diff between two dates
		 * @param date1 the oldest date
		 * @param date2 the newest date
		 * @param timeUnit the unit in which you want the diff
		 * @return the diff value, in the provided unit
		 *//*
		public static long getDateDiff(Date date1, Date date2, TimeUnit timeUnit) {
		    long diffInMillies = date2.getTime() - date1.getTime();
		    return timeUnit.convert(diffInMillies,TimeUnit.MILLISECONDS);
		}

	}
*/
}
