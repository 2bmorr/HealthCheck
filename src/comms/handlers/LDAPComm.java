package comms.handlers;

import java.util.Hashtable;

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

import org.apache.log4j.Logger;

import body.TestCase;

public class LDAPComm {
	Logger log = Logger.getLogger(httpsComm.class);
	private final String USER_AGENT = "Mozilla/5.0";
	private String url = "";
	private String msg = null;
	private String user = null;
	private String pwd = null;
	private String testName = "";
	private boolean authenticate = false;
	TestCase parent;

	private int SSLDaysNotice = 30;
	
	int timeout = 60;
	
	public LDAPComm(String testName, String url, String msg, int timeout, TestCase parent) {
		/*
		 * @PARAMS
		 * url - The connection url for ldap (including ldap://)
		 * msg - the search string if provided
		 * timeout - The period to wait. default is 60 seconds
		 * gzip - true if message should be gzip compressed

		 */
			this.parent = parent;
			this.testName = testName;
			this.url = url;		
			if (msg != null) this.msg = msg;
			if (timeout != 0)this.timeout = timeout;
			String configSSLWarn = System.getProperty("SSL.WARN.DAYSTOEXPIRE");
			if (configSSLWarn != null && configSSLWarn.length()>0) {
				SSLDaysNotice = Integer.parseInt(configSSLWarn);
			}
	}
	
	public String test() {
		//build a hashtable containing all the necessary configuration parameters
		Hashtable<String, String> environment = new Hashtable<String, String>();

		/*environment.put(LdapContext.CONTROL_FACTORIES, conf.getProperty("ldap.factories.control"));
		environment.put(Context.INITIAL_CONTEXT_FACTORY, conf.getProperty("ldap.factories.initctx"));*/
		environment.put(Context.PROVIDER_URL, url);
		environment.put(Context.SECURITY_AUTHENTICATION, "simple");
		/*environment.put(Context.SECURITY_PRINCIPAL, conf.getProperty("ldap.user"));
		environment.put(Context.SECURITY_CREDENTIALS, conf.getProperty("ldap.password"));*/
		environment.put(Context.STATE_FACTORIES, "PersonStateFactory");
		environment.put(Context.OBJECT_FACTORIES, "PersonObjectFactory");

		// connect to LDAP
		DirContext ctx = null;
		try {
			ctx = new InitialDirContext(environment);
		} catch (NamingException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
			return "Failed to connect to " + url;
		}
		if (msg != null && ctx != null) {
			// Specify the search filter
			String FILTER = msg;

			// limit returned attributes to those we care about
			String[] attrIDs = { "uid" };

			SearchControls ctls = new SearchControls();
			ctls.setReturningAttributes(attrIDs);
			ctls.setSearchScope(SearchControls.SUBTREE_SCOPE);

			Name searchBase = null;
			// Search for objects using filter and controls
			NamingEnumeration answer;
			try {
				answer = ctx.search(searchBase , FILTER, ctls);
				SearchResult sr = (SearchResult) answer.next();
				Attributes attrs = sr.getAttributes();
				String uid = attrs.get("uid").toString();
			} catch (NamingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				return "Search Failed";
			}

		}
		return "Passed";
	}

}
