package webService;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;

import body.History;
import body.TestRunner;

public class HelloServlet extends HttpServlet{
	/**
	 * 
	 */
	String n = System.getProperty("line.separator");
	static String page = "";
	Logger log = Logger.getLogger(HelloServlet.class);
	private static final long serialVersionUID = 1L;
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException{
		String head = Helper.getRefreshingHeader();
        response.setContentType("text/html;charset=utf-8");
        response.setStatus(HttpServletResponse.SC_OK);
       

        String method = request.getMethod();
        if (method == "GET"){
        	if (request.getParameter("test")!=null && request.getParameter("test").toLowerCase().equals("true")){
        		doPost(request, response);
        		return;
        	}
        	page = "home";
        	response.getWriter().println(head);
        	History hist = History.getLast10();
        	HashMap<String, String> last = hist.getLast();
        	String lastrun = "";
        	if (last != null){
        	lastrun = "<table border=0> "
        			+n+ "<TR bgcolor='#ddddff'> "
        			+n+ "<TD><Center><b>LAST AUTOMATED RUN RESULTS</b></Center></TD> "
        			+n+ "<TR><TABLE border=1> "
        			+n+ "<TR> "
        			+n+ "	<TD>RUNTIME</TD><TD>PASSED</TD><TD>WARNING</TD><TD>FAILED</TD> "
        			+n+ "</TR> "
        			+n+ "<TR> "
        			+n+ "<TD>"+last.get("RUNTIME")+"</TD><TD>"+last.get("PASSED")+"</TD><TD>"+last.get("WARN")+"</TD><TD>"+last.get("FAILED")+"</TD><TD><A HREF=\"history.do?ID="+last.get("HIST_ID")+"\">Details</A></TABLE> "
        			+n+ "</table> ";
        	}
        	response.getWriter().println(lastrun);
        	/*response.getWriter().println("<h1>Click below to run healthcheck</h1>");
        	response.getWriter().println("<Form action=\"?result\" method=\"POST\"><input type = \"submit\" value=\"Test\"></form>");
        	response.getWriter().println("<h1>Click below to run a selective test</h1>");
        	response.getWriter().println("<Form action=\"selective.do\" method=\"GET\"><input type = \"submit\" value=\"Test\"></form>");
        	response.getWriter().println("<h1>Click below to setup tests</h1>");
        	response.getWriter().println("<Form action=\"admin.do\" method=\"GET\"><input type = \"submit\" value=\"Edit\"></form>");*/

        }
    }
    protected void doPost(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException{ 	
    	String head_no_refresh = Helper.getHeader();
    	TestRunner tr = new TestRunner(false, false);
    	HashMap<String, HashMap<String, String>> Result = tr.test();//new HashMap<String, String>();
    	String[] keys = new String[Result.size()];
    	keys=Result.keySet().toArray(keys);
    	Arrays.sort(keys);
    	page="full_test_results";
    	response.setContentType("text/html;charset=utf-8");
    	response.getWriter().println(head_no_refresh);
    	response.getWriter().println("<h1>Results</h1>");
    	response.getWriter().println("<TABLE Border=1>");
    	response.getWriter().println("");
    	String fontcolor = "red";
    	for (int i=0;i<keys.length;i++){
    		if (Result.get(keys[i]).get("RESULT")=="PASSED"){
    			fontcolor = "green";
    		} else if (Result.get(keys[i]).get("RESULT").startsWith("WARNING")){
    			fontcolor = "ffa500";	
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
       		if (urls != null) {
       			Arrays.sort(urls);
       		}
       		for (int a=0;a<urls.length;a++){
       			if (Result.get(keys[i]).get(urls[a])=="PASSED"){
       				fontcolor = "green";
	    		} else if (Result.get(keys[i]).get(urls[a]).startsWith("WARNING")){
	    			fontcolor = "#ffa500";
	    			
	    		} else fontcolor = "red";
       			response.getWriter().println("<TR><h2>");
       			String firstcell = "";
       			if (urls[a].startsWith("http")){
       				firstcell = "<TD><a href=\"" + urls[a] + "\" target=\"_blank\">" + urls[a]+"</a></TD>";
       			} else {
       				firstcell = "<TD>" + urls[a] + "</TD>";
       			}
       			response.getWriter().println(firstcell);
       			if (!(Result.get(keys[i]).get(urls[a])=="PASSED") && Result.get(keys[i]).size()>1){
	    			String[] respSplit = Result.get(keys[i]).get(urls[a]).split("%");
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
	    		} else {
	    			response.getWriter().println("<TD><FONT COLOR=\""+fontcolor+"\">" + Result.get(keys[i]).get(urls[a]) + "</FONT></TD></h2>");
	    		}
	    		response.getWriter().println("</TR>");
       		}
       		response.getWriter().println("</TABLE>");
    	}	
 	}
}