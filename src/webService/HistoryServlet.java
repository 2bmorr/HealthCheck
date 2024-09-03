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

import body.History;
import body.TestRunner;
import database.Query;

public class HistoryServlet extends HttpServlet{
	/**
	 * 
	 */
    
    Logger log = Logger.getLogger(HistoryServlet.class);
	private static final long serialVersionUID = 1L;
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException{
		String[] dates = null;
		String head = Helper.getRefreshingHeader();
		try {
			dates = Query.getHistoryDays();
			//Arrays.sort(dates);
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			log.error("error getting history dates: ",e);
		}

       	HashMap <Integer, HashMap<String, String>> last = null;
        if (request.getParameter("ID")!=null && Integer.parseInt(request.getParameter("ID")) > 0){
        	head = Helper.getHeader();
            response.setContentType("text/html;charset=utf-8");
            response.setStatus(HttpServletResponse.SC_OK);
           	response.getWriter().println(head);
        	doDetail(Integer.parseInt(request.getParameter("ID")), response);
        } else {
        	
	        if (request.getParameter("list")!=null && !request.getParameter("list").equals("last10")){
	            response.setContentType("text/html;charset=utf-8");
	            response.setStatus(HttpServletResponse.SC_OK);
	           	response.getWriter().println(head);
	        	History hist = History.getByDate(request.getParameter("list"));
	        	last = hist.getHistoryMap();
	        } else {
	            response.setContentType("text/html;charset=utf-8");
	            response.setStatus(HttpServletResponse.SC_OK);
	           	response.getWriter().println(head);
	        	History hist = History.getLast10();
	        	last = hist.getHistoryMap();
	        }
        	
        	response.getWriter().println("<b>Select date to see that history:</b> <select id=\"list\" onchange='loadList(\"list\")'>");
        	response.getWriter().println("<option value=\"last10\"> </option>");
        	for (int i=0;i<dates.length;i++){
        		if (request.getParameter("list")!=null && request.getParameter("list").equals(dates[i])){
        			response.getWriter().println("<option value=\""+dates[i]+"\" selected>"+dates[i]+"</option>");
        		} else {
        			response.getWriter().println("<option value=\""+dates[i]+"\">"+dates[i]+"</option>");
        		}
        	}
        	response.getWriter().println("</select>");
        	String lastrun = "<table border=0> "
        			+ "<TR bgcolor='#ddddff'> "
        			+ "<TD><Center><b>LAST 10 AUTOMATED RUN RESULTS</b></Center></TD> "
        			+ "<TR><TABLE border=1> "
        			+ "<TR> "
        			+ "	<TD>RUNTIME</TD><TD>PASSED</TD><TD>WARNING</TD><TD>FAILED</TD> "
        			+ "</TR> ";
          			for (int i=1; i<=last.size();i++){
          				lastrun += 	"<TR><TD>"+last.get(i).get("RUNTIME")+"</TD><TD>"+last.get(i).get("PASSED")+"</TD><TD>"+last.get(i).get("WARN")+"</TD><TD>"+last.get(i).get("FAILED")+"</TD><TD><A HREF=\"history.do?ID="+last.get(i).get("HIST_ID")+"\">Details</A></TD></TR> ";
          			}

        			lastrun += "</table> ";
        			response.getWriter().println(lastrun);
        }
 
    }
    protected void doPost(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException{ 	
    	doGet(request, response);
 	}
    private void doDetail(int ID, HttpServletResponse response) throws IOException{
    	
       	History hist = History.getByID(ID);
    	String runtime = hist.getHistoryMap().get(1).get("RUNTIME");
    	HashMap<Integer, HashMap<String, String>> last = hist.getDetail(ID);
    	String lastrun = "<table border=0> "
    			+ "	<TR bgcolor='#ddddff'> "
    			+ "		<TD colspan=3><Center><b>RESULTS FOR RUNTIME "+runtime+" </b></Center></TD></TR> "
    			+ "	<TR><TABLE border=1> ";

    	String failed = "<TR bgcolor='#ffbbbb'><TD colspan=3><b><center>FAILED TESTS</center></b></TD></TR>"
    			+ "	<TR> "
    			+ "	<TD><b>APP NAME</b></TD><TD><b>URL</b></TD><TD><b>RESULT</b></TD> "
    			+ "</TR> ";
    	String Warning = "<TR bgcolor='#bbbbbb'><TD colspan=3><b><center>WARNINGS DETECTED</center></b></TD></TR>"
    			+ "	<TR> "
    			+ "	<TD><b>APP NAME</b></TD><TD><b>URL</b></TD><TD><b>RESULT</b></TD> "
    			+ "</TR> ";
    	String passed = "<TR bgcolor='#bbffbb'><TD colspan=3><b><center>PASSED TESTS</center></b></TD></TR>"
    			+ "	<TR> "
    			+ "	<TD><b>APP NAME</b></TD><TD><b>URL</b></TD><TD><b>RESULT</b></TD> "
    			+ "</TR> ";
    	HashMap<String, HashMap<String, String>> group = new HashMap<String, HashMap<String, String>>();
    			for (int i=1; i<=last.size();i++){
/*        				lastrun += "<TR> "
    						+ "<TD>"+last.get(i).get("APPNAME")+"</TD><TD>"+last.get(i).get("KEY")+"</TD><TD>"+last.get(i).get("VALUE")+"</TD> "
    						+ "</TR> ";*/
    				if (last.get(i).get("APPNAME")!= null){
    					if (!group.containsKey(last.get(i).get("APPNAME"))){
    						group.put(last.get(i).get("APPNAME"), new HashMap<String, String>());
    					}
    						group.get(last.get(i).get("APPNAME")).put(last.get(i).get("KEY"), last.get(i).get("VALUE"));
    				}
    			}
    			String[] groupStrings = group.keySet().toArray(new String[group.size()]);
    			Arrays.sort(groupStrings);
    			for (int i=0;i<groupStrings.length;i++){
    				HashMap<String, String> thistest=group.get(groupStrings[i]);
    				String[] keys = thistest.keySet().toArray(new String[thistest.size()]);
    				if (null != thistest.get("RESULT") && thistest.get("RESULT").toUpperCase().startsWith("FAILED")){
    					for (int x=0;x<keys.length;x++){
    						failed += "<TR><TD>"+groupStrings[i]+"</TD><TD>"+keys[x]+"</TD><TD>"+thistest.get(keys[x])+"</TD></TR>";
    					}
    				} else if (null != thistest.get("RESULT") && thistest.get("RESULT").toUpperCase().startsWith("WARN")){
    					for (int x=0;x<keys.length;x++){
    						Warning += "<TR><TD>"+groupStrings[i]+"</TD><TD>"+keys[x]+"</TD><TD>"+thistest.get(keys[x])+"</TD></TR>";
    					}
    				} else {
    					for (int x=0;x<keys.length;x++){
    						passed += "<TR><TD>"+groupStrings[i]+"</TD><TD>"+keys[x]+"</TD><TD>"+thistest.get(keys[x])+"</TD></TR>";
    					}
    				}
    			}
    			lastrun += failed + System.lineSeparator() + Warning + System.lineSeparator() + passed;
    			lastrun += "</table> ";
    	response.getWriter().println(lastrun);
    	/*response.getWriter().println("<h1>Click below to run healthcheck</h1>");
    	response.getWriter().println("<Form action=\"?result\" method=\"POST\"><input type = \"submit\" value=\"Test\"></form>");
    	response.getWriter().println("<h1>Click below to run a selective test</h1>");
    	response.getWriter().println("<Form action=\"selective.do\" method=\"GET\"><input type = \"submit\" value=\"Test\"></form>");
    	response.getWriter().println("<h1>Click below to setup tests</h1>");
    	response.getWriter().println("<Form action=\"admin.do\" method=\"GET\"><input type = \"submit\" value=\"Edit\"></form>");*/

    }
}