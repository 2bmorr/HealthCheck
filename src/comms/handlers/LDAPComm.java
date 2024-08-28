package comms.handlers;

import java.io.FileInputStream;
import java.io.IOException;
import java.net.URL;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.util.Date;
import java.util.Hashtable;
import java.util.concurrent.TimeUnit;

import javax.naming.Context;
import javax.naming.Name;
import javax.naming.NamingEnumeration;
import javax.naming.NamingException;
import javax.naming.directory.Attributes;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import javax.naming.directory.SearchControls;
import javax.naming.directory.SearchResult;
import javax.naming.ldap.LdapContext;
import javax.net.ssl.HttpsURLConnection;

import org.apache.log4j.Logger;

import Utils.Decrypt;
import body.TestCase;

public class LDAPComm {
	Logger log = Logger.getLogger(httpsComm.class);
	private String url = "";
	private Hashtable<String, String> env = new Hashtable<String, String>();
	TestCase parent;

	int timeout = 60;
	
	public LDAPComm(String testName, String url, int timeout,  TestCase parent) {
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
	    String rtn = null;
	    //GullibleClient gc = new GullibleClient();
	    Hashtable<String, String> env = new Hashtable<String, String>();
	    env.put("java.naming.factory.initial", "com.sun.jndi.ldap.LdapCtxFactory");
	    env.put("com.sun.jndi.ldap.read.timeout", Integer.toString(timeout));
	    env.put("com.sun.jndi.ldap.connect.timeout", Integer.toString(timeout));
	    env.put("java.naming.provider.url", url);
	    //env.put(Context.SECURITY_PROTOCOL, "ssl");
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
	      String reason = e.getExplanation();
	      return reason;
	    } catch (Exception ae) {
	    	rtn = ae.getMessage();
	    }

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
		public static long getDateDiff(Date date1, Date date2, TimeUnit timeUnit) {
		    long diffInMillies = date2.getTime() - date1.getTime();
		    return timeUnit.convert(diffInMillies,TimeUnit.MILLISECONDS);
		}

}
