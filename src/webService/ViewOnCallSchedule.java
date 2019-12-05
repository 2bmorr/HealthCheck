package webService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import database.Query;

public class ViewOnCallSchedule extends HttpServlet {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException{
		String head = Helper.getHeader(); //Get the standard header
		response.setContentType("text/html;charset=utf-8");
		response.setStatus(HttpServletResponse.SC_OK);
		response.getWriter().println(head); //Print the header
		
		//check if a team has been passed in parameters. If not then ask user to select
		if (null == request.getParameter("team")) {
        	response.getWriter().println("<h1>Select Team</h1>");
        	String[] teams = null;
        	
        	//get a list of available teams to select from
			try {
				teams = Query.getOnCallTeams();
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
        	response.getWriter().println("<Form action=\"?view\" method=\"POST\">");
        	response.getWriter().println("<select id=\"team\">");
    		response.getWriter().write("<option value=\"\"></option>");
			//if we have a list then sort it alphabetically to display
        	if (teams != null){
        		Arrays.sort(teams);
        		for (int i=0;i<teams.length;i++){
            		if (request.getParameter("team")!=null && request.getParameter("team").equals(teams[i])){
            			response.getWriter().println("<option value=\""+teams[i]+"\" selected>"+teams[i]+"</option>");
            		} else {
            			response.getWriter().println("<option value=\""+teams[i]+"\">"+teams[i]+"</option>");
            		}
            	}
        	}
        	response.getWriter().println("</select><br><br>");
        	response.getWriter().println("<input type = \"submit\" name=\"action\" value=\"View current\">&nbsp; <input type = \"submit\" name=\"action\" value=\"View Month\"></form>");

		}
		response.getWriter().println("</body></html>");
		response.flushBuffer();
	}
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException{
		String head = Helper.getHeader(); //Get the standard header
		response.setContentType("text/html;charset=utf-8");
		response.setStatus(HttpServletResponse.SC_OK);
		response.getWriter().println(head); //Print the header
		
		//check if a team has been passed in parameters. If not then ask user to select
		if (null == request.getParameter("team")) {
        	response.getWriter().println("<h1>Select Team</h1>");
        	String[] teams = null;
        	
        	//get a list of available teams to select from
			try {
				teams = Query.getOnCallTeams();
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
        	response.getWriter().println("<Form action=\"?view\" method=\"POST\">");
        	response.getWriter().println("<select id=\"team\">");
    		response.getWriter().write("<option value=\"\"></option>");
			//if we have a list then sort it alphabetically to display
        	if (teams != null){
        		Arrays.sort(teams);
        		for (int i=0;i<teams.length;i++){
            		if (request.getParameter("team")!=null && request.getParameter("team").equals(teams[i])){
            			response.getWriter().println("<option value=\""+teams[i]+"\" selected>"+teams[i]+"</option>");
            		} else {
            			response.getWriter().println("<option value=\""+teams[i]+"\">"+teams[i]+"</option>");
            		}
            	}
        	}
        	response.getWriter().println("</select><br><br>");
        	response.getWriter().println("<input type = \"submit\" name=\"action\" value=\"View current\">&nbsp; <input type = \"submit\" name=\"action\" value=\"View Month\"></form>");
        	
        	try {
				ArrayList OnCall = Query.getOnCallSchedule(request.getParameter("team"));
				response.getWriter().println("<Table border=1 padding=3>");
				response.getWriter().println("<H1><TR><TD>NAME</TD><TD>ROLE</TD><TD>PHONE 1</TD><TD>PHONE 2</TD><TD>EMAIL</TD></TR></H1>");
				for (int i=0; i<OnCall.size(); i++) {
					HashMap<String, String> person = (HashMap<String, String>) OnCall.get(i);
					response.getWriter().println("<TR><TD>"+person.get("Name")+"</TD><TD>"+person.get("Role")+"</TD><TD>"+person.get("Phone 1").replaceFirst("(\\d{3})(\\d{3})(\\d+)", "($1)$2-$3")+"</TD><TD>"+person.get("Phone 2").replaceFirst("(\\d{3})(\\d{3})(\\d+)", "($1)$2-$3")+"</TD><TD>"+person.get("Email")+"</TD></TR>");
				}
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		response.getWriter().println("</body></html>");
		response.flushBuffer();
	}
    
}
