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

import Utils.Encrypt;
import body.Application;
import body.Settings;
import body.TestCase;
import database.Query;


public class SettingsServlet extends HttpServlet{
		/**
		 * 
		 */
	Logger log = Logger.getLogger(SettingsServlet.class);
    String head = Helper.getHeaderNoRedirect();
    static Settings s = new Settings();
    
    boolean authenticated = false;
		private static final long serialVersionUID = 1L;
		@Override
		protected void doGet(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException{
			if (Authenticate(request, response)) {	        
		        response.setStatus(HttpServletResponse.SC_OK);
		        response.getWriter().println(head);
		        response.getWriter().println(getHTML());
			}
		}

	    protected void doPost(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException{ 	
	    	String action = null;
	    	
	    	if (request.getParameter("action") != null){
	    		action = request.getParameter("action");
	    	} else {
	    		response.sendError(500);
	    	}
	    	if (action.toLowerCase().contains("save")){
	    		doSave(request, response);
	    	} else {
	    		response.sendRedirect("hc.do");
	    	}
	 	}

	    private void doSave(HttpServletRequest request, HttpServletResponse response ){
    		Map<String, String[]> p = request.getParameterMap();
    		//p.put("appmd.configured", new String[]{"true"});
    		//s.put("appmd.configured", new String[] {"appmd.configured","true","final",""});
    		String[] PassedKeys = p.keySet().toArray(new String[p.size()]);
    		String[] SettingsKeys = s.getKeyArray();
    		for (String key : SettingsKeys) {
    			if (s.get(key)[2].equals("checkbox")) {
    				String[] setting = s.get(key);
    				setting[1] = "false";
    				s.put(key, setting);
    			}
    		}
    		for (String key : PassedKeys){
    			if (key.toLowerCase().equals("save")) continue;
    			//testing
    			log.debug("key: " + key + " - ");
    			for (String str : p.get(key)) {
    				log.debug(str);
    			}
    			if (null == p.get(key) || p.get(key).length<1) {
    				continue;
    			}
    			if (s.get(key) != null && s.get(key)[1] != p.get(key)[0]) {
    				String[] set = s.get(key);
    				if (key.equals(p.get(key)[0])){
        				if (s.get(key)[2].equals("checkbox")){
        					set[1] = "true";
        				}		
    				} else if (set[2].toLowerCase().equals("password")) {
    					set[1] = Encrypt.text(p.get(key)[0]);
    				} else if (key.toLowerCase().equals("appmd.configured")){
    					set[1] = "true";
    				} else {
    					set[1] = p.get(key)[0];
    				}
    				s.put(key, set);
    			}
    		}
    			s.Save();
    		try {
				response.sendRedirect("hc.do");
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
	    }
	    private boolean Authenticate(HttpServletRequest request, HttpServletResponse response) {
			   // request.setCharacterEncoding("windows-31j");
				if (s.get("settings.authenticate.required")[1].toUpperCase().equals("FALSE")) return true;
				response.setContentType("text/html;charset=utf-8");
			    String User = null;
			    String Pwd = null;
			    boolean Expired = true;
			    if (request.getCookies()!= null) {
			    	for (Cookie chocchip : request.getCookies()) {
			    		if (chocchip.getName()=="User") {
			    			User = chocchip.getValue(); 
			    			continue;
			    		}
			    		if (chocchip.getName() == "AuthExpire") {
			    			if (Long.getLong(chocchip.getValue())<System.currentTimeMillis()) {
			    				Expired = false;
			    			}
			    		}
			    	}
			    }
			    if (Expired) {
			    	String n = System.getProperty("line.separator");
			    	String[] referUncut = request.getRequestURI().split("/");
			    	String referer = referUncut[referUncut.length -1];
			    	String reply = "<html> \"\r\n"
							+n+ "<head> \"<meta http-equiv=\"refresh\" content=\"0; login.do?referer="+referer+"\" />"
							+n+ "\n</head>"
							+n+ "\n</html>";
			    	try {
						response.getWriter().write(reply);
					} catch (IOException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
			    }
			    
			    return !Expired;
		}
		private String getHTML() {
			HashMap<String, String> pwds = new HashMap<String, String>();
			String html = "<center><h1>System Settings:</h1></center> \r\n" +
	    	"<Form action=\"?save\" method=\"POST\" id=\"settings\"> \r\n" +
	    	"<input type=\"hidden\" name=\"type\" value=\"save\"> \r\n" +
	    	"<input type=\"hidden\" name=\"PWDChanged\" value=\"0\"> \r\n" +
	    	"<table> \r\n";
	    	String[] fields = s.getKeyArray();
	    	for (int i=0;i<fields.length;i++){
	    		if (s.get(fields[i])[2].toLowerCase().equals("text")){
	    			html = html+"<tr><td>"+fields[i]+":</td><td><input type=\"text\" name=\""+fields[i]+"\" value=\""+s.get(fields[i])[1]+"\"></td></tr>";
	    		} else if (s.get(fields[i])[2].toLowerCase().equals("password")){
	    			html = html+"<tr><td>"+fields[i]+":</td><td><input type=\"password\" name=\""+fields[i]+"\" value=\""+s.get(fields[i])[1]+"\" OnChange=\"encPwd(this, "+fields[i]+", "+s.get(fields[i])[1]+")\"><br></td></tr>";
	    			pwds.put(fields[i],s.get(fields[i])[1]);
	    			html = html+"<input type=\"hidden\" name=\""+fields[i]+".changed\" value=\"0\"> \r\n";
	    		}else if (s.get(fields[i])[2].toLowerCase().equals("checkbox")){
	    			//System.out.println(app.get(fields[i]));
			    	if (s.get(fields[i])[1].length()>0 && (s.get(fields[i])[1]).toUpperCase().equals("TRUE")){
			    		html = html+"<tr><td>"+fields[i]+":</td><td><input type=\"checkbox\" name=\""+fields[i]+"\" value=\""+fields[i]+"\" checked><br></td></tr>";
			    	} else html = html+"<tr><td>"+fields[i]+":</td><td><input type=\"checkbox\" name=\""+fields[i]+"\" value=\""+fields[i]+"\"><br></td></tr>";
	    		} else if (s.get(fields[i])[2].toLowerCase().equals("final")){
	    			html=html+"<input type=\"hidden\" name=\""+fields[i]+"\" value=\""+s.get(fields[i])[1]+"\">";
	    		} else if (s.get(fields[i])[2].toLowerCase().equals("textarea")){
	    			html = html+"<tr><td>"+fields[i]+":</td><td><textarea name=\""+fields[i]+"\" form=\"testform\">"+s.get(fields[i])[1]+"</textarea></td></tr>";
	    		}
	    	}
	    	String script1 = "<script type=\"text/javascript\"> " + System.lineSeparator()
	    	+ "	 function encPwd(settings, set, curpwd) {"+ System.lineSeparator()
	    	+ "  	var Confirm = confirm('Changing the encryption key will destroy any saved credentials. Are you sure you want to do this?') "+ System.lineSeparator()
	    	+ "     if (!Confirm) {" + System.lineSeparator()
	    	+ "     	app.form.set.value = curpwd; " + System.lineSeparator()
	    	+ " 		return false; " + System.lineSeparator()	
	    	+ "		} " + System.lineSeparator()	
	    	+ "		var PWD = app.form.set.value " + System.lineSeparator()
//	    	+ " 	confirm('password value: '+PWD) "+ System.lineSeparator()
	    	+ "		var boolPWD = app.form.set.changed "+ System.lineSeparator()
	    	+ "		if (PWD != curpwd) {"+ System.lineSeparator()
//	    	+ " 		confirm('password changed') "+ System.lineSeparator()		
	    	+ "			boolPWD.value=\"1\"; "+ System.lineSeparator()
	    	+ "		} "+ System.lineSeparator()
	    	+ "	} "+ System.lineSeparator()
//	    	+ "for (var i = 0, l = elems.length; i<l; i++){"+ System.lineSeparator()
//	    	+ "	elems[i].addEventListener('click', checkPWD, false);"+ System.lineSeparator()
//	    	+ " } "+ System.lineSeparator()
	    	+ "</script> ";
	    	html = html+"</table><input type = \"submit\" name=\"action\" value=\"Save\" class=\"save\">";
	    	html = html+"<input type = \"submit\" name=\"action\" value=\"Cancel\" class=\"confirmation\"></form>";
	    	String script = "<script type=\"text/javascript\">    "+ System.lineSeparator()
	    			+ "	var elems = document.getElementsByClassName('confirmation');"+ System.lineSeparator()
	    			+ " var confirmIt = function (e) {"+ System.lineSeparator()
	    			+ " 	if (!confirm('Are you sure you want to discard these changes?')) e.preventDefault();"+ System.lineSeparator()
	    			+ " };"+ System.lineSeparator()
	    			+ " for (var i = 0, l = elems.length; i < l; i++) {"+ System.lineSeparator()
	    			+ " 	elems[i].addEventListener('click', confirmIt, false);"+ System.lineSeparator()
	    			+ " }"+ System.lineSeparator()
	    			+ "</script>";
	    	html = html+script1;
	    	html = html+script;
	    	
	    	return html;
	    }
}
