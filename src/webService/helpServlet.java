package webService;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import body.History;
import body.TestRunner;

public class helpServlet extends HttpServlet{
	/**
	 * 
	 */
	static String page = "";

	private static final long serialVersionUID = 1L;
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException{
	    String head = Helper.getHeader();
        response.setContentType("text/html;charset=utf-8");
        response.setStatus(HttpServletResponse.SC_OK);
       
       	if (request.getParameter("page")!=null){
       		page = request.getParameter("page");
       	}
       	response.getWriter().println(head);
    }
    protected void doPost(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException{ 	
    	doGet(request, response);
 	}
}