package webService;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class LoginServlet extends HttpServlet{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	protected void doGet(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException{
		String head = Helper.getHeaderNoRedirect();
		String referer = request.getParameter("referer");
		String html = "<body>\r\n" + 
				"\r\n" + 
				"<div align=\"center\">\r\n" + 
				"\"<Form action=\"?referer="+referer+"\" name=\"loginForm\" method=\"POST\">\r\n" + 
				"\r\n" + 
				"<div style=\"margin-top:200px;margin-bottom:10px;\">\r\n" + 
				"<span style=\"width:500px;color:blue;font-size:30px;font-weight:bold;border-bottom:1px solid blue;\">This area is restricted. Please login.</span>\r\n" + 
				"</div>\r\n" + 
				"<div style=\"margin-bottom:5px;\">\r\n" + 
				"\r\n" + 
				"<span style=\"width:100px;\">Name</span>\r\n" + 
				"<input style=\"width:150px;\" type=\"text\" name=\"User ID\" id=\"UserID\">\r\n" + 
				"\r\n" + 
				"</div>\r\n" + 
				"<div><span style=\"width:100px;\">password</span><input style=\"width:150px;\" type=\"password\" name=\"password\" id=\"password\" value=\"\">\r\n" + 
				"\r\n" + 
				"\r\n" + 
				"</div>\r\n" + 
				"\r\n" + 
				" <input type=\"submit\" value=\"Login\"></form>\r\n" + 
				"</div>\r\n" + 
				"</body>\r\n" + 
				"</html>\r\n";
		response.getWriter().write(head);
		response.getWriter().write(html);
		
	}
	protected void doPost(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException{
		String referer = request.getParameter("referer");
		String user = request.getParameter("UserID");
		String pass = request.getParameter("password");
		
		
	}

}
