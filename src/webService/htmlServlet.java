package webService;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.FileSystems;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;

public class htmlServlet extends HttpServlet{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

    Logger log = Logger.getLogger(htmlServlet.class);
	protected void doGet(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException{
	    String head = Helper.getHeader();
		response.getWriter().println(head);
		String file = request.getRequestURI().substring(request.getRequestURI().lastIndexOf("/")+1, request.getRequestURI().length());
		try {
			String s = FileSystems.getDefault().getSeparator();
			File f = new File(System.getProperty("user.home")+s+"hc"+s+"html"+s+file);
			BufferedReader br = new BufferedReader(new FileReader(f));
			String line = br.readLine();
			while (line != null){
				response.getWriter().println(line);
				line = br.readLine();
			}
			br.close();
		} catch (FileNotFoundException fne){
			response.getWriter().println("<br><br>No Content to display");			
		} catch (Exception e){
			response.getWriter().println("Error occurred loading content <br><br>");
			response.getWriter().println("<font color=\"red\">" + e.getClass().getSimpleName() + ": " + e.getMessage() + "</font>");
		}
		
	}
	protected void doPost(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException{ 
		doGet(request, response);
	}
}
