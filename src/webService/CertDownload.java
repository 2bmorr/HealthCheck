package webService;

import java.io.OutputStream;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;

import body.MyCert;

public class CertDownload extends HttpServlet{ /**
	 * 
	 */
	Logger log = Logger.getLogger(CertDownload.class);
	private static final long serialVersionUID = 1L;

	public void doGet(HttpServletRequest request, HttpServletResponse response)
	{
	    response.setContentType("text/csv");
	    response.setHeader("Content-Disposition", "attachment; filename=\"LuxSSLCerts.csv\"");
	    try
	    {
	        OutputStream outputStream = response.getOutputStream();
	        String outputResult = MyCert.exportAllCerts();
	        outputStream.write(outputResult.getBytes());
	        outputStream.flush();
	        outputStream.close();
	    }
	    catch(Exception e)
	    {
	        log.error(e.toString());
	    }
	}

}
