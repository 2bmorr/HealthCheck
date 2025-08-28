package comms.handlers;

import java.util.Date;
import java.util.Hashtable;
import java.util.concurrent.TimeUnit;

import javax.naming.Context;
import javax.naming.NamingException;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import org.apache.log4j.Logger;

import Utils.Decrypt;
import body.TestCase;

public class LDAPSComm {
	
	Logger log = Logger.getLogger(LDAPSComm.class);
	private String url = "";
	private String user = null;
	private String pwd = null;
	private String testName = "";
	TestCase parent;
	private Hashtable<String, String> env = new Hashtable<String, String>();

	private int SSLDaysNotice = 31;
	
	int timeout = 60;

	public LDAPSComm(String testName, String url, int timeout,  TestCase parent) {
		/*
		 * @PARAMS
		 * url - The connection url
		 * msg - The post message (if applicable)
		 * timeout - The period to wait. default is 60 seconds
		 * cType - The content-type header
		 * gzip - true if message should be gzip compressed
		*/
		 
		// Setting the LDAP connection information
		
		env.put(Context.PROVIDER_URL, url);
		env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
		env.put(Context.SECURITY_PROTOCOL, "ssl");

		this.parent = parent;
		this.testName = testName;
		this.url = url;		
		if (timeout != 0)this.timeout = timeout;
	}

		// HTTP GET request
		
	public void setCredentials(String user, String pwd){
		
		 /* @PARAMS
		 * user - Username for authenticated services
		 * pwd - password for authenticated services
		 * authTime - When authentication should occur
		 */
		env.put(Context.SECURITY_AUTHENTICATION, "simple");
		env.put(Context.SECURITY_PRINCIPAL, user);
		env.put(Context.SECURITY_CREDENTIALS, Decrypt.text(pwd));
	}
	
	public String get() throws Exception {
		long startTime = System.currentTimeMillis();
		String status = "PASSED";
	    String rtn = null;
	    //GullibleClient gc = new GullibleClient();
	    Hashtable<String, String> env = new Hashtable<String, String>();
	    env.put("java.naming.factory.initial", "com.sun.jndi.ldap.LdapCtxFactory");
	    env.put("com.sun.jndi.ldap.read.timeout", Integer.toString(timeout));
	    env.put("com.sun.jndi.ldap.connect.timeout", Integer.toString(timeout));
	    env.put("java.naming.provider.url", url);
	    env.put(Context.SECURITY_PROTOCOL, "ssl");
	    //env.put("javax.naming.ldap.factory.socket", gc.GetGullibleClient().getClass().getName());
	    env.put("java.naming.security.authentication", "simple");
	    try
	    {
	      DirContext ctx = new InitialDirContext(env);
	      if (ctx != null)
	      {
	    	System.out.println("Got Context connection");
	/*        String[] attrIds = { "securityEquals" };
	        Attributes groups = ctx.getAttributes("uid=" + user + ", ou=people, o=idv", attrIds);
	        if (groups == null) {
	          System.out.println("No attributes");
	        } else {
	          for (NamingEnumeration ae = groups.getAll(); ae.hasMore();)
	          {
	            Attribute attr = (Attribute)ae.next();
	            
	            NamingEnumeration e = attr.getAll();*/
	            rtn = "success";
	       /*   }
	        }*/
	      }
	    }
	    catch (NamingException e)
	    {
	      rtn = e.getExplanation();
	    } catch (Exception ae) {
	    	rtn = ae.getMessage();
	    }
	    long endTime = System.currentTimeMillis();
		long duration = (endTime - startTime);
			
		// Record response time to database using enhanced SQLQueue
		recordResponseTime(testName, extractServerName(url), duration, status, rtn);
	    return rtn;
	  }

		// HTTP POST request
		/*
		 *Get a diff between two dates
		 *@param date1 the oldest date
		 *@param date2 the newest date
		 *@param timeUnit the unit in which you want the diff
		 * @return the diff value, in the provided unit
		 */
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
	
	private String extractServerName(String url) {
		try {
			if (url.startsWith("ldaps://")) {
				String server = url.replace("ldaps://", "");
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
		public static long getDateDiff(Date date1, Date date2, TimeUnit timeUnit) {
		    long diffInMillies = date2.getTime() - date1.getTime();
		    return timeUnit.convert(diffInMillies,TimeUnit.MILLISECONDS);
		}

	}

