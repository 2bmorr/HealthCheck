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

public class EditOnCallSchedule extends HttpServlet{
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
        response.getWriter().println("<body><center><h1>On Call Schedule Editor</h1></center>");
        String[] teams;
        try {
        	teams = Query.getTeams();
        } catch (Exception e) {
        	log.error("Error fetching teams. Returning empty array");
        	teams = new String[]{" "};     	
        }
        response.getWriter().println("<table padding=2>");
        if (request.getParameter("team") != null && request.getParameter("team").equals("New_Team")){
        	response.getWriter().println("<tr><td><b>Team Name:&nbsp;<b></td><td><input type=\"text\" name=\"team_name\"></td></tr>");
        } else {
        	response.getWriter().println("<b>Select team:</b> <select id=\"team\" onchange=\"loadList('team')\">");
        	response.getWriter().println("<option value=\"null\"> </option>");
        	response.getWriter().println("<option value=\"New_Team\">New Team</option>");
        	for (String team : teams) {
        		if (request.getParameter("team")!=null && request.getParameter("team").equals(team)){
        			response.getWriter().println("<option value=\""+team+"\" selected>"+team+"</option>");
        		} else {
        			response.getWriter().println("<option value=\""+team+"\">"+team+"</option>");
        		}
        	}
        	response.getWriter().println("</select>");
        }
        response.getWriter().println("<tr><td><b>Start Date:</b><td><input type=\"text\" id=\"start_date\" onFocus=\"dater(this)\"></p></td></tr>");
        response.getWriter().println("<tr><td><b>End Date:</b><td><input type=\"text\" id=\"end_date\" onFocus=\"dater(this)\"></p></td></tr>");
        response.getWriter().println("</body></html>");
	}
	
	protected void doPost(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException{

 	}

	private void doEdit(HttpServletRequest request, HttpServletResponse response) throws IOException{
		String head = Helper.getHeader();
	    response.setContentType("text/html;charset=utf-8");
	    response.setStatus(HttpServletResponse.SC_OK);
		response.getWriter().println(head);
	}
	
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
		    				String[] bools = new String[]{"SSL","ENABLED","GZIP"};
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

}

