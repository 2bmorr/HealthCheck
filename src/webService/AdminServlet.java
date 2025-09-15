package webService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;

import Utils.Encrypt;
import body.Application;
import body.TestCase;
import database.Query;


public class AdminServlet extends HttpServlet{
		/**
		 * 
		 */
	Logger log = Logger.getLogger(AdminServlet.class);
		private static final long serialVersionUID = 1L;
		@Override
		protected void doGet(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException{
		    String head = Helper.getHeader();
	        response.setContentType("text/html;charset=utf-8");
	        response.setStatus(HttpServletResponse.SC_OK);
	        response.getWriter().println(head);
	        String[] apps= null;
	        if (request.getParameter("list")!=null && !request.getParameter("list").equals("ALL")){
	        	apps = Query.getApps(false, request.getParameter("list"));
	        	Arrays.sort(apps);
	        } else {
	        	apps = Query.getApps(false, null);
	        	if (apps != null){
	        		Arrays.sort(apps);
	        	} else {
	        		apps = new String[0];
	        	}
	        }
	        	response.getWriter().println("<h1>TEST EDITOR</h1>");
	        	response.getWriter().println("<h3>Select the application to edit or select \"New Application\" to create a new test</h3>");
	        	response.getWriter().println("(HINT: If you want to create a test based on an existing one edit the base test and change the name)<br>");
	        	String[] groups = null;
				try {
					groups = Query.getTestGroups();
					Arrays.sort(groups);
				} catch (SQLException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
	        	response.getWriter().println("<b>Select test group:</b> <select id=\"list\" onchange=\"loadList('list')\">");
	        	response.getWriter().println("<option value=\"ALL\"> </option>");
	        	for (String group : groups){
	        		if (request.getParameter("list")!=null && request.getParameter("list").equals(group)){
	        			response.getWriter().println("<option value=\""+group+"\" selected>"+group+"</option>");
	        		} else {
	        			response.getWriter().println("<option value=\""+group+"\">"+group+"</option>");
	        		}
	        	}
	        	response.getWriter().println("</select>");

	        	if (apps != null){
	        		Arrays.sort(apps);
	        	}
	        	response.getWriter().println("<Form action=\"?edit\" method=\"POST\">");
	        	response.getWriter().println("<input type=\"hidden\" name=\"type\" value=\"edit\">");
	        	response.getWriter().println("<ol>");
	        	response.getWriter().println("<li><input type=\"radio\" name=\"app\" value=\"NEW\"><b>New Application...</b></li>");
	        	for (int i = 0; i<apps.length; i++){
	        		response.getWriter().println("<li><input type=\"radio\" name=\"app\" value=\""+apps[i]+"\">"+apps[i]+"</li>");
	        	}
	        	response.getWriter().println("</ol>");
	        	response.getWriter().println("<input type = \"submit\" name=\"action\" value=\"Edit\"></form>");
	    }
	    protected void doPost(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException{
	        String head = Helper.getHeader();
	    	String action = null;
	    	
	    	if (request.getParameter("action") != null){
	    		action = request.getParameter("action");
	    	} else {
	    		response.sendError(500);
	    	}
	    	if (action.toLowerCase().contains("edit") && request.getParameter("app")!=null){
	    		doEdit(request, response);
	    	} else if (action.toLowerCase().contains("save")){
	    		doSave(request, response);
	    	} else if (action.toLowerCase().contains("test")){
	    		doTest(request, response);
	    	} else if (action.toLowerCase().contains("delete")){
	    		Delete(request, response);
	    	} else {
	    		response.sendRedirect("admin.do");
	    	}
	 	}

		private void doEdit(HttpServletRequest request, HttpServletResponse response) throws IOException{
		    String head = Helper.getHeader();
	    	Application app = null;
	    	
	    	if (request.getParameter("app").equals("NEW")){
    			app = new Application();
    		} else {
    			try {
    				app = Application.loadApp(Query.executeQuery("select * from APP_TEST where TEST_NAME = '"+request.getParameter("app")+"';"));	
    			} catch (SQLException e) {
    				response.sendError(500);
    				e.printStackTrace();
    				return;
    			}
    		}
	        response.setContentType("text/html;charset=utf-8");
	        response.setStatus(HttpServletResponse.SC_OK);
    		response.getWriter().println(head);
	    	if (app.toString()!= null){
	    		response.getWriter().println("<h1>EDITING: "+app.toString()+"</h1>");
	    	} else response.getWriter().println("<h1>EDITING: New Application</h1>");
	    	response.getWriter().println("<Form action=\"?save\" method=\"POST\" id=\"testform\">");
	    	response.getWriter().println("<input type=\"hidden\" name=\"type\" value=\"save\">");
	    	response.getWriter().println("<input type=\"hidden\" name=\"app\" value=\""+request.getParameter("app")+"\">");
	    	if (app.get("ID")!=null){
		    	response.getWriter().println("<input type=\"hidden\" name=\"ID\" value=\""+app.get("ID")+"\">");
	    	}
	    	response.getWriter().println("<input type=\"hidden\" name=\"PWDChanged\" value=\"0\">");
	    	response.getWriter().println("<table>");
	    	String[] fields = app.getKeyArray();
	    	String pwd = "";
	    	for (int i=0;i<fields.length;i++){
	    		if (app.get(fields[i]) == null){
	    			app.put(fields[i], "");
	    		};
	    		//System.out.println("Getting field: " + fields[i]);
	    		if (app.getFieldType(fields[i]).toLowerCase().equals("text")){
	    			response.getWriter().println("<tr><td>"+fields[i]+":</td><td><input type=\"text\" name=\""+fields[i]+"\" value=\""+app.get(fields[i])+"\"></td></tr>");
	    		} else if (app.getFieldType(fields[i]).toLowerCase().equals("password")){
	    			response.getWriter().println("<tr><td>"+fields[i]+":</td><td><input type=\"password\" name=\""+fields[i]+"\" value=\""+(String)app.get(fields[i])+"\" OnChange=\"encPwd(this)\"><br></td></tr>");
	    			pwd = (String)app.get(fields[i]);
	    		}else if (app.getFieldType(fields[i]).toLowerCase().equals("checkbox")){
	    			//System.out.println(app.get(fields[i]));
			    	if (app.get(fields[i]).toString().length()>0 && ((String)app.get(fields[i])).toUpperCase().equals("TRUE")){
			    		response.getWriter().println("<tr><td>"+fields[i]+":</td><td><input type=\"checkbox\" name=\""+fields[i]+"\" value=\""+fields[i]+"\" checked><br></td></tr>");
			    	} else response.getWriter().println("<tr><td>"+fields[i]+":</td><td><input type=\"checkbox\" name=\""+fields[i]+"\" value=\""+fields[i]+"\"><br></td></tr>");
	    		} else if (app.getFieldType(fields[i]).toLowerCase().equals("textarea")){
	    			response.getWriter().println("<tr><td>"+fields[i]+":</td><td><textarea name=\""+fields[i]+"\" form=\"testform\">"+app.get(fields[i])+"</textarea></td></tr>");
	    		} else if (app.getFieldType(fields[i]).toLowerCase().equals("array")){
    				String val = "";
	    			if (app.get(fields[i]) != null && app.get(fields[i]).toString().length()>1 ){
	    				Object[] list = (Object[])app.get(fields[i]);

	    				for (int a=0; a<list.length; a++){
	    					if (a==0){
	    						val = (String) list[a];
	    					} else val = val+","+(String)list[a];
	    				}
	    			}
	    			response.getWriter().println("<tr><td>"+fields[i]+":</td><td><textarea name=\""+fields[i]+"\" form=\"testform\">"+val+"</textarea></td></tr>");
	    		} else if (app.getFieldType(fields[i]).toLowerCase().equals("select")){
	    			if (fields[i].toLowerCase().equals("protocol")){
	    				String selected = (String)app.get(fields[i]);
	    				//System.out.println("selected = " + selected);
	    				selected = selected.replaceAll("\\s","");
	    				String opts=" |"+System.getProperty("test.admin.protocol_list");
	    				String[] options = opts.split("\\|");
	    				response.getWriter().println("<tr><td>"+fields[i]+":</td><td><select name=\""+fields[i]+"\" form=\"testform\">");
	    				for(int x=0;x<options.length;x++){
	    					log.debug("Option = " + options[x]);
	    					log.debug("Selected = " + selected);
	    					if (options[x].replace("\\s","").equals(selected)){
	    						response.getWriter().println("	<option value=\""+options[x]+"\" selected>"+options[x]+"</option>");
	    					} else {
	    						response.getWriter().println("	<option value=\""+options[x]+"\">"+options[x]+"</option>");
	    					}
	    				}
	    				response.getWriter().println("</select></td></tr>");
	    			} else if (fields[i].toLowerCase().equals("method")){
	    				String selected = (String)app.get(fields[i]);
	    				//System.out.println("selected = " + selected);
	    				selected = selected.replaceAll("\\s","");
	    				String[] options = System.getProperty("test.admin.method_list").split("\\|");
	    				response.getWriter().println("<tr><td>"+fields[i]+":</td><td><select name=\""+fields[i]+"\" form=\"testform\">");
	    				for(int x=0;x<options.length;x++){
	    					log.debug("Option = " + options[x]);
	    					log.debug("Selected = " + selected);
	    					if (options[x].replace("\\s","").equals(selected)){
	    						response.getWriter().println("	<option value=\""+options[x]+"\" selected>"+options[x]+"</option>");
	    					} else {
	    						response.getWriter().println("	<option value=\""+options[x]+"\">"+options[x]+"</option>");
	    					}
	    				}
	    				response.getWriter().println("</select></td></tr>");
	    			}
	    		}
	    	}
	    	String script1 = "<script type=\"text/javascript\"> " + System.lineSeparator()
	    	+ "	 function encPwd(app) {"+ System.lineSeparator()
//	    	+ " 	confirm('Checking password') "+ System.lineSeparator()
	    	+ "		var PWD = app.form.PWD.value " + System.lineSeparator()
//	    	+ " 	confirm('password value: '+PWD) "+ System.lineSeparator()
	    	+ "		var boolPWD = app.form.PWDChanged "+ System.lineSeparator()
	    	+ "		if (PWD != '"+pwd+"') {"+ System.lineSeparator()
//	    	+ " 		confirm('password changed') "+ System.lineSeparator()		
	    	+ "			boolPWD.value=\"1\"; "+ System.lineSeparator()
	    	+ "		} "+ System.lineSeparator()
	    	+ "	} "+ System.lineSeparator()
//	    	+ "for (var i = 0, l = elems.length; i<l; i++){"+ System.lineSeparator()
//	    	+ "	elems[i].addEventListener('click', checkPWD, false);"+ System.lineSeparator()
//	    	+ " } "+ System.lineSeparator()
	    	+ "</script> ";
	    	response.getWriter().println("</table><input type = \"submit\" name=\"action\" value=\"Save\" class=\"save\">");
	    	response.getWriter().println("<input type = \"submit\" name=\"action\" value=\"Test\">");
	    	response.getWriter().println("<input type = \"submit\" name=\"action\" value=\"Delete\" class=\"confirmation\"></form>");
	    	String script = "<script type=\"text/javascript\">    "+ System.lineSeparator()
	    			+ "	var elems = document.getElementsByClassName('confirmation');"+ System.lineSeparator()
	    			+ " var confirmIt = function (e) {"+ System.lineSeparator()
	    			+ " 	if (!confirm('Are you sure you want to delete " + request.getParameter("app")+"?')) e.preventDefault();"+ System.lineSeparator()
	    			+ " };"+ System.lineSeparator()
	    			+ " for (var i = 0, l = elems.length; i < l; i++) {"+ System.lineSeparator()
	    			+ " 	elems[i].addEventListener('click', confirmIt, false);"+ System.lineSeparator()
	    			+ " }"+ System.lineSeparator()
	    			+ "</script>";
	    	response.getWriter().println(script1);
	    	response.getWriter().println(script);
	    }
/*				fieldMap.put("METHOD",  "TEST_METHOD");
			fieldMap.put("PROTOCOL", "TEST_PROTOCOL");
			fieldMap.put("ENABLED", "TEST_IS_ENABLED");
			fieldMap.put("GZIP", "TEST_IS_GZIP");
			fieldMap.put("VALIDATION",  "TEST_VALIDATION_STR");
			fieldMap.put("PORTS",  "TEST_PORTS");
			fieldMap.put("SERVERS", "TEST_SERVERS");
			fieldMap.put("EMAIL",  "TEST_RESULT_EMAIL");
			fieldMap.put("MSG", "TEST_MSG");
			fieldMap.put("TIMEOUT", "TEST_TIMEOUT");*/
	    private void doSave(HttpServletRequest request, HttpServletResponse response ){
	    	try {
	    		Map<String, String[]> p = request.getParameterMap();
	    		Application a = new Application();
	    		String[] keys = p.keySet().toArray(new String[p.size()]);
	    		for (int i = 0; i<keys.length; i++){
	    			//System.out.println(keys[i] + " = " + p.get(keys[i])[0]);
	    			if (keys[i].toUpperCase().equals(keys[i])){
	    				if (keys[i].equals(p.get(keys[i])[0])){
	    					a.put(keys[i], "TRUE");
	    				} else if (keys[i].equals("PWD") && request.getParameter("PWDChanged").equals("1")){
    						a.put(keys[i], Encrypt.text(p.get(keys[i])[0]));
	    				} else {
	    					a.put(keys[i], p.get(keys[i])[0]);
	    				}
	    				String[] bools = new String[]{"SSL","ENABLED","GZIP","ENABLE-SLA","WARN","USE-PROXY"};
	    				for (int b=0;b<bools.length;b++){
	    					if (!p.containsKey(bools[b])) a.put(bools[b], "FALSE");
	    				}			
	    			}
	    		}
	    		if (request.getParameter("app")!=a.toString()){
	    			a.remove("ID");
	    		}
	    		a.Save();
	    		response.sendRedirect("hc.do");
			} catch (IOException e) {
				e.printStackTrace();
			}
	    }
	    private void doTest(HttpServletRequest request, HttpServletResponse response) {
	    	try {
	    		Map<String, String[]> p = request.getParameterMap();
	    		Application a = new Application();
	    		String[] keys = p.keySet().toArray(new String[p.size()]);
	    		for (int i = 0; i<keys.length; i++){
	    			//System.out.println(keys[i] + " = " + p.get(keys[i])[0]);
	    			if (keys[i].toUpperCase().equals(keys[i])){
	    				if (keys[i].equals(p.get(keys[i])[0])){
	    					a.put(keys[i], "TRUE");
	    				} else if (keys[i].toUpperCase().equals("PWD") && p.get("PWDChanged")[0].equals(1)){
	    	    			a.put("PWD", Encrypt.text(p.get("PWD")[0]));
	    	    		} else{
	    					a.put(keys[i], p.get(keys[i])[0]);
	    				}
	    				String[] bools = new String[]{"SSL","ENABLED","GZIP"};
	    				for (int b=0;b<bools.length;b++){
	    					if (!p.containsKey(bools[b])) a.put(bools[b], "FALSE");
	    				}			
	    			}
	    		}
	    		if (request.getParameter("app")!=a.toString()){
	    			a.remove("ID");
	    		}
	    		TestCase tc = new TestCase(false, false);
	    		HashMap<String, String> result = tc.runTest(a);
				doEdit(request, response, a, result);
			} catch (IOException e) {
				e.printStackTrace();
			}
			
		}
	    private void Delete(HttpServletRequest request, HttpServletResponse response){
	    	try {
		    	try {
		    		Map<String, String[]> p = request.getParameterMap();
		    		Application a = new Application();
		    		String[] keys = p.keySet().toArray(new String[p.size()]);
		    		for (int i = 0; i<keys.length; i++){
		    			log.debug(keys[i] + " = " + p.get(keys[i])[0]);
		    			if (keys[i].toUpperCase().equals(keys[i])){
		    				if (keys[i].equals(p.get(keys[i])[0])){
		    					a.put(keys[i], "TRUE");
		    				} else {
		    					a.put(keys[i], p.get(keys[i])[0]);
		    				}
		    				String[] bools = new String[]{"SSL","ENABLED","GZIP"};
		    				for (int b=0;b<bools.length;b++){
		    					if (!p.containsKey(bools[b])) a.put(bools[b], "FALSE");
		    				}
		    							
		    			}
		    		}
		    		a.delete();
					response.sendRedirect("hc.do");
				} catch (IOException e) {
					e.printStackTrace();
				}
				response.getWriter().println("delete clicked");
			} catch (IOException e) {
				e.printStackTrace();
			}
	    }
		private void doEdit(HttpServletRequest request, HttpServletResponse response, Application app, HashMap<String, String> result) throws IOException{
		    String head = Helper.getHeader();
	        response.setContentType("text/html;charset=utf-8");
	        response.setStatus(HttpServletResponse.SC_OK);
	    	if (app.toString()!= null){
	    		response.getWriter().println(head);
	    		response.getWriter().println("<h1>EDITING: "+app.toString()+"</h1>");
	    	} else {
	    		response.getWriter().println("<a href=\"hc.do\">home</a><br>");
	    		response.getWriter().println("<h1>EDITING: New Application</h1>");
	    	}
	    	response.getWriter().println("<Form action=\"?save\" method=\"POST\" id=\"testform\">");
	    	response.getWriter().println("<input type=\"hidden\" name=\"PWDChanged\" value=\"0\">");
	    	response.getWriter().println("<input type=\"hidden\" name=\"type\" value=\"save\">");
	    	response.getWriter().println("<input type=\"hidden\" name=\"app\" value=\""+request.getParameter("app")+"\">");
	    	if (app.get("ID")!=null){
		    	response.getWriter().println("<input type=\"hidden\" name=\"ID\" value=\""+app.get("ID")+"\">");
	    	}
	    	response.getWriter().println("<table>");
	    	String[] fields = app.getKeyArray();
	    	String pwd = "";
	    	for (int i=0;i<fields.length;i++){
	    		if (app.get(fields[i]) == null){
	    			app.put(fields[i], "");
	    		};
	    		if (app.getFieldType(fields[i]).toLowerCase().equals("text")){
	    			response.getWriter().println("<tr><td>"+fields[i]+":</td><td><input type=\"text\" name=\""+fields[i]+"\" value=\""+app.get(fields[i])+"\"></td></tr>");
	    		} else if (app.getFieldType(fields[i]).toLowerCase().equals("password")){
	    			response.getWriter().println("<tr><td>"+fields[i]+":</td><td><input type=\"password\" name=\""+fields[i]+"\" value=\""+(String)app.get(fields[i])+"\"><br></td></tr>");
	    			pwd = (String)app.get(fields[i]);
	    		}else if (app.getFieldType(fields[i]).toLowerCase().equals("checkbox")){
	    			log.debug(app.get(fields[i]));
			    	if (app.get(fields[i]).toString().length()>0 && Boolean.parseBoolean((String)app.get(fields[i]))){
			    		response.getWriter().println("<tr><td>"+fields[i]+":</td><td><input type=\"checkbox\" name=\""+fields[i]+"\" value=\""+fields[i]+"\" checked><br></td></tr>");
			    	} else response.getWriter().println("<tr><td>"+fields[i]+":</td><td><input type=\"checkbox\" name=\""+fields[i]+"\" value=\""+fields[i]+"\"><br></td></tr>");
	    		} else if (app.getFieldType(fields[i]).toLowerCase().equals("textarea")){
	    			response.getWriter().println("<tr><td>"+fields[i]+":</td><td><textarea name=\""+fields[i]+"\" form=\"testform\">"+app.get(fields[i])+"</textarea></td></tr>");
	    		} else if (app.getFieldType(fields[i]).toLowerCase().equals("array")){
    				String val = "";
	    			if (app.get(fields[i]) != null && app.get(fields[i]).toString().length()>1 ){
	    				val = (String)app.get(fields[i]);
	    			}
	    			response.getWriter().println("<tr><td>"+fields[i]+":</td><td><textarea name=\""+fields[i]+"\" form=\"testform\">"+val+"</textarea></td></tr>");
	    		} else if (app.getFieldType(fields[i]).toLowerCase().equals("select")){
	    			if (fields[i].toLowerCase().equals("protocol")){
	    				String selected = (String)app.get(fields[i]);
	    				//System.out.println("selected = " + selected);
	    				selected = selected.replaceAll("\\s","");
	    				String[] options = System.getProperty("test.admin.protocol_list").split("\\|");
	    				response.getWriter().println("<tr><td>"+fields[i]+":</td><td><select name=\""+fields[i]+"\" form=\"testform\">");
	    				for(int x=0;x<options.length;x++){
	    					log.debug("Option = " + options[x]);
	    					log.debug("Selected = " + selected);
	    					if (options[x].replace("\\s","").equals(selected)){
	    						response.getWriter().println("	<option value=\""+options[x]+"\" selected>"+options[x]+"</option>");
	    					} else {
	    						response.getWriter().println("	<option value=\""+options[x]+"\">"+options[x]+"</option>");
	    					}
	    				}
	    				response.getWriter().println("</select></td></tr>");
	    			} else if (fields[i].toLowerCase().equals("method")){
	    				String selected = (String)app.get(fields[i]);
	    				//System.out.println("selected = " + selected);
	    				selected = selected.replaceAll("\\s","");
	    				String[] options = System.getProperty("test.admin.method_list").split("\\|");
	    				response.getWriter().println("<tr><td>"+fields[i]+":</td><td><select name=\""+fields[i]+"\" form=\"testform\">");
	    				for(int x=0;x<options.length;x++){
	    					log.debug("Option = " + options[x]);
	    					log.debug("Selected = " + selected);
	    					if (options[x].replace("\\s","").equals(selected)){
	    						response.getWriter().println("	<option value=\""+options[x]+"\" selected>"+options[x]+"</option>");
	    					} else {
	    						response.getWriter().println("	<option value=\""+options[x]+"\">"+options[x]+"</option>");
	    					}
	    				}
	    				response.getWriter().println("</select></td></tr>");
	    			}
	    		}
	    	}
	    	response.getWriter().println("</table><input type = \"submit\" name=\"action\" value=\"Save\" class=\"save\">");
	    	response.getWriter().println("<input type = \"submit\" name=\"action\" value=\"Test\">");
	    	response.getWriter().println("<input type = \"submit\" name=\"action\" value=\"Delete\" class=\"confirmation\"></form>");
	    	String script1 = "<script type=\"text/javascript\"> " + System.lineSeparator()
	    	+ "	 function encPwd(app) {"+ System.lineSeparator()
//	    	+ " 	confirm('Checking password') "+ System.lineSeparator()
	    	+ "		var PWD = app.form.PWD.value " + System.lineSeparator()
//	    	+ " 	confirm('password value: '+PWD) "+ System.lineSeparator()
	    	+ "		var boolPWD = app.form.PWDChanged "+ System.lineSeparator()
	    	+ "		if (PWD != '"+pwd+"') {"+ System.lineSeparator()
//	    	+ " 		confirm('password changed') "+ System.lineSeparator()		
	    	+ "			boolPWD.value=\"1\"; "+ System.lineSeparator()
	    	+ "		} "+ System.lineSeparator()
	    	+ "	} "+ System.lineSeparator()
//	    	+ "for (var i = 0, l = elems.length; i<l; i++){"+ System.lineSeparator()
//	    	+ "	elems[i].addEventListener('click', checkPWD, false);"+ System.lineSeparator()
//	    	+ " } "+ System.lineSeparator()
	    	+ "</script> ";
	    	String script = "<script type=\"text/javascript\">    "
	    			+ "var elems = document.getElementsByClassName('confirmation');"
	    			+ "   var confirmIt = function (e) {"
	    			+ "        if (!confirm('Are you sure you want to delete " + request.getParameter("app")+"?')) e.preventDefault();"
	    			+ "    };"
	    			+ "    for (var i = 0, l = elems.length; i < l; i++) {"
	    			+ "        elems[i].addEventListener('click', confirmIt, false);"
	    			+ "    }"
	    			+ "</script>";
	    	response.getWriter().println(script);
	    	response.getWriter().println(script1);
	    	
			String[] urls = new String[result.size()];
	    	urls=result.keySet().toArray(urls);
	    	log.debug(urls.length + " " + urls[0]);
	    	response.getWriter().println("<h1>Results</h1>");
	    	response.getWriter().println("<TABLE Border=1>");
	    	response.getWriter().println("");
	    	String fontcolor = "red";
	    	for (int i=0;i<urls.length;i++){
	    		String[] res = result.get(urls[i]).split(";");
	    		if (result.get(urls[i])=="PASSED"){
	    			fontcolor = "green";
	    		} else fontcolor = "red";
	    		response.getWriter().println("<TR><h2>");
	    		response.getWriter().println("<TD><a href=\""+urls[i]+"\">" + urls[i] + "</a></TD><TD> <FONT COLOR=\""+fontcolor+"\">" + res[0] + "</FONT></TD></h2>");
	    		if (!(res[0]=="PASSED") && res.length>1){
	    			String[] respSplit = res[1].split("%");
	    			response.getWriter().println("<TD><FONT COLOR=\""+fontcolor+"\">" + respSplit[0] + "</FONT></TD></h2>");
	    			if (respSplit.length>1){
	    				response.getWriter().println("<script type=\"text/javascript\">"
	    						+ "function details() {"
	    						+ "output = '"+respSplit[1]+"'; "
	    						+ "window.open('about:blank').document.body.innerText += output;"
	    						+ "}"
	    						+ "</script>");
	    				response.getWriter().println("<TD><a href=\"#\" onClick=\"return details();\")>click for details</a></FONT></TD></h2>");
	    			}
	    		} 
	    		response.getWriter().println("</TR>");
	    	}	
	    	response.getWriter().println("</TABLE><BR />");
	    }
	}
