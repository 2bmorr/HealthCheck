package webService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.xml.bind.DatatypeConverter;

import org.apache.commons.net.util.Base64;
import org.apache.log4j.Logger;

import Utils.Decrypt;
import Utils.Encrypt;
import body.Application;
import body.Settings;
import body.StartHC;
import body.TestCase;
import database.Query;


public class Startup extends HttpServlet{
		/**
		 * 
		 */
	Logger log = Logger.getLogger(Startup.class);
	String head = Helper.getHeaderNoRedirect();
	static Settings s = new Settings();
    
	boolean authenticated = false;
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException{	        
        response.setStatus(HttpServletResponse.SC_OK);
        String html = "<body>\r\n" + 
				"\r\n" + 
				"<div align=\"center\">\r\n" + 
				"\"<Form name=\"encryptForm\" method=\"POST\">\r\n" + 
				"\r\n" + 
				"<div style=\"margin-top:200px;margin-bottom:10px;\">\r\n" + 
				"<span style=\"width:500px;color:blue;font-size:30px;font-weight:bold;border-bottom:1px solid blue;\">You must enter the encryption key on startup</span>\r\n" + 
				"</div>\r\n" + 
				"<div style=\"margin-bottom:5px;\">\r\n" + 
				"\r\n" + 
				"<span style=\"width:100px;\">Encryption Key:</span><input style=\"width:150px;\" type=\"password\" name=\"key\" id=\"key\" value=\"\">\r\n" + 
				"\r\n" + 
				"\r\n" + 
				"</div>\r\n" + 
				"\r\n" + 
				" <input type=\"submit\" value=\"Login\"></form>\r\n";
        if (System.getProperty("APPMD.ENCRYPT.KEY") == null || System.getProperty("APPMD.ENCRYPT.KEY").length()<1) {
        	html += "<span style=\"width:500px;color:blue;font-size:30px;font-weight:bold;border-bottom:1px solid red;\">The key has not been set. Your entry will be used as the new key.\r\n" + 
        			"If this is in error please contact the system administrator</span>\r\n";
        }
			html +=	"</div>\r\n" + 
					"</body>\r\n" + 
					"</html>\r\n";
        response.getWriter().println(head);
        response.getWriter().println(html);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException{ 	
		
		String html = "<body>\r\n" + 
				"\r\n" + 
				"<div align=\"center\">\r\n" + 
				"\"<Form name=\"encryptForm\" method=\"POST\">\r\n" + 
				"\r\n" + 
				"<font color=\"red\">Incorrect key entered. Try again or contact the System Administrator</font>" +
				"<div style=\"margin-top:200px;margin-bottom:10px;\">\r\n" + 
				"<span style=\"width:500px;color:blue;font-size:30px;font-weight:bold;border-bottom:1px solid blue;\">You must enter the encryption key on startup</span>\r\n" + 
				"</div>\r\n" + 
				"<div style=\"margin-bottom:5px;\">\r\n" + 
				"\r\n" + 
				"<span style=\"width:100px;\">Encryption Key:</span><input style=\"width:150px;\" type=\"password\" name=\"key\" id=\"key\" value=\"\">\r\n" + 
				"\r\n" + 
				"\r\n" + 
				"</div>\r\n" + 
				"\r\n" + 
				" <input type=\"submit\" value=\"Login\"></form>\r\n" + 
				"</div>\r\n" + 
				"</body>\r\n" + 
				"</html>\r\n";
		
	   	if (request.getParameter("key") != null && request.getParameter("key").length()>0) {
	   		String key = request.getParameter("key");
//	   		System.out.println("Key entered is " + key);
//	   		System.out.println("Configured key is " + System.getProperty("APPMD.ENCRYPT.KEY"));
	   		if (System.getProperty("APPMD.ENCRYPT.KEY") == null || System.getProperty("APPMD.ENCRYPT.KEY").length()<1) {
	   			System.out.println("New key set");
		        System.getProperties().remove("AppMD.Startup");
		        System.setProperty("APPMD.ENCRYPT.KEY", key);
		        StartHC.myTimer();
	   			response.sendRedirect("hc.do");
	   		}else if (key.equals(System.getProperty("APPMD.ENCRYPT.KEY"))) {
	   			System.out.println("keys matched!");
		        System.getProperties().remove("AppMD.Startup");
		        System.setProperty("APPMD.ENCRYPT.KEY", key);
		        StartHC.myTimer();
	   			response.sendRedirect("hc.do");
	   		} else {
	   			System.out.println("keys did not match!");
		        response.setStatus(HttpServletResponse.SC_OK);
		        response.getWriter().println(head);
		        response.getWriter().println(html);
	   		}
	   	} else {
	   		System.out.println("Key param was either null 0 length");
	        response.setStatus(HttpServletResponse.SC_OK);
	        response.getWriter().println(head);
	        response.getWriter().println(html);
	   	}
	}
}

