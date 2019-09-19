package webService;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class ImageServlet extends HttpServlet{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	protected void doGet(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException{
		String file = request.getRequestURI().substring(request.getRequestURI().lastIndexOf("/")+1, request.getRequestURI().length());
		try {
			String s = FileSystems.getDefault().getSeparator();
			File f = new File(System.getProperty("user.home")+s+"hc"+s+"html"+s+"images"+s+file);
			String filetype = file.substring(file.indexOf(".")+1, file.length());
			response.setContentType("image/"+filetype);// or png or gif, etc
			byte[] data = Files.readAllBytes(f.toPath());
			response.setContentLength(data.length);
			response.getOutputStream().write(data);
		} catch (FileNotFoundException fne){
			fne.printStackTrace();
			response.getWriter().println(file);			
		} catch (Exception e){
			e.printStackTrace();
			response.getWriter().println("Error occurred loading content <br><br>");
			response.getWriter().println("<font color=\"red\">" + e.getClass().getSimpleName() + ": " + e.getMessage() + "</font>");
		}
	}
	protected void doPost(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException{
		doGet(request, response);
	}
}
