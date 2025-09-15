package webService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashMap;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;

import body.TestRunner;
import database.Query;

public class SelectiveServlet extends HttpServlet{
	/**
	 * 
	 */
	Logger log = Logger.getLogger(SelectiveServlet.class);
	private static final long serialVersionUID = 1L;
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException{
        String head = Helper.getHeader();
        response.setContentType("text/html;charset=utf-8");
        response.setStatus(HttpServletResponse.SC_OK);
        response.getWriter().println(head);
        //response.getWriter().println("<a href=\"hc.do\">home</a><br>");
        	response.getWriter().println("<h1>SELECTIVE TEST</h1>");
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
        	for (int i=0;i<groups.length;i++){
        		if (request.getParameter("group")!=null && request.getParameter("list").equals(groups[i])){
        			response.getWriter().println("<option value=\""+groups[i]+"\" selected>"+groups[i]+"</option>");
        		} else {
        			response.getWriter().println("<option value=\""+groups[i]+"\">"+groups[i]+"</option>");
        		}
        	}
        	response.getWriter().println("</select>");
        	response.getWriter().println("<h3>Select the apps you wish to test and click run</h3>");
        	response.getWriter().println("<Form action=\"?result\" method=\"POST\">");
        	response.getWriter().println("<ol>");
        	for (int i = 0; i<apps.length; i++){
        		//System.out.println("<li><input type=\"checkbox\" name=\"apps\" value=\""+apps[i].replace(" ", "%20")+"\">"+apps[i]+"</li>");
        		response.getWriter().println("<li><input type=\"checkbox\" name=\"apps\" value=\""+apps[i].replace(" ", "%20")+"\">"+apps[i]+"</li>");
        	}
        	response.getWriter().println("</ol>");
        	response.getWriter().println("<input type = \"submit\" value=\"Test\"></form>");
    }
    protected void doPost(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException{ 
        String head = Helper.getHeader();
    	String[] applist = request.getParameterValues("apps");
    	//System.out.println(request.getParameter("apps"));
    	String[] al = new String[applist.length];
    	for (int i=0;i<applist.length;i++){
    		al[i]=applist[i].replace("%20", " ");
    	}
    	TestRunner tr = new TestRunner(false, false);
    	HashMap<String, HashMap<String, String>> Result = tr.test(al);//new HashMap<String, String>();
    	String[] keys = new String[Result.size()];
    	keys=Result.keySet().toArray(keys);
    	Arrays.sort(keys);
    	response.setContentType("text/html;charset=utf-8");
    	response.getWriter().println(head);
    	response.getWriter().println("<h1>Results</h1>");
    	response.getWriter().println("<TABLE Border=1>");
    	response.getWriter().println("");
    	String fontcolor = "red";
    	for (int i=0;i<keys.length;i++){
    		//System.out.println(keys.length);
    		if (Result.get(keys[i]).get("RESULT")=="PASSED"){
    			fontcolor = "green";
    		} else if (Result.get(keys[i]).get("RESULT").startsWith("WARNING")){
    			fontcolor = "#ffa500";
    			
    		} else fontcolor = "red";
    		response.getWriter().println("<TR><h2>");
    		response.getWriter().println("<TD><a href=\"#"+i+"\">" + keys[i] + "</a></TD><TD> <FONT COLOR=\""+fontcolor+"\">" + Result.get(keys[i]).get("RESULT") + "</FONT></TD></h2></TR>");
    	}	
    	response.getWriter().println("</TABLE><BR />");
    	/*
    	 * Print detailed results
    	 */
    	
   		response.getWriter().println("<h1>DETAILS</h1>");
   		for (int i=0;i<keys.length;i++){
   			response.getWriter().println("<h2><a name=\""+i+"\">"+keys[i]+"</a></h2>");
   			response.getWriter().println("<TABLE Border=1>");
   			response.getWriter().println("");
   			fontcolor = "red";
   			String[] urls = new String[Result.get(keys[i]).size()];
   			urls=Result.get(keys[i]).keySet().toArray(urls);
   			Arrays.sort(urls);
   			for (int a=0;a<urls.length;a++){
   				String[] res = Result.get(keys[i]).get(urls[a]).split(";");
   				if (res[0]=="PASSED"){
   					fontcolor = "green";
   				} else if (res[0].startsWith("WARNING")){
   					fontcolor = "#ffa500";
   				} else fontcolor = "red";
   				response.getWriter().println("<TR><h2>");
   				response.getWriter().println("<TD><a href=\""+urls[a]+"\">" + urls[a] + "</a></TD><TD> <FONT COLOR=\""+fontcolor+"\">" + res[0] + "</FONT></TD></h2>");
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
   			response.getWriter().println("</TABLE>");
   		}	
	}
}