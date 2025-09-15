package webService;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;

public class trustStoreDownload extends HttpServlet{ /**
	 * 
	 */
	Logger log = Logger.getLogger(CertDownload.class);
	private static final long serialVersionUID = 1L;

	public void doGet(HttpServletRequest request, HttpServletResponse response)
	{
		int BUFF_SIZE = 4096;
		
    	//File truststore = new File(System.getProperty("truststore.path"));
    	File truststore = new File(System.getProperty("truststore.path"));
        // obtains ServletContext
        ServletContext context = getServletContext();
         
        // gets MIME type of the file
        String mimeType = context.getMimeType(truststore.getAbsolutePath());
        
        if (mimeType == null) {        
            // set to binary type if MIME mapping not found
            mimeType = "application/octet-stream";
        }
        //System.out.println("MIME type: " + mimeType);  
        response.setContentType(mimeType);
    	//System.out.println("Sending file " + truststore.getAbsolutePath());
    	response.setHeader("Content-Disposition", "attachment; filename=truststore");
    	//System.out.println("adding header Content-Length, " + String.valueOf(truststore.length()));
    	response.setContentLength((int) truststore.length());
    	
	    try (FileInputStream fis = new FileInputStream(truststore);
    	OutputStream outputStream = response.getOutputStream()){
	    	byte[] buffer = new byte[BUFF_SIZE];

	        int byteRead = -1;
	        while ((byteRead = fis.read(buffer)) != -1) {
	        	//System.out.println("writing " + byteRead + " bytes");
	           outputStream.write(buffer, 0, byteRead);
	        }
	        fis.close();
	        outputStream.close();
	        
	    } catch (Exception excp) {
	        excp.printStackTrace();
	        log.error(excp.toString());
	    } /*finally {
	        try {
	        	outputStream.close();
				fis.close();
			} catch (IOException e) {
				log.error("Error closing file. Possible memory leak if this error appears again");
				log.error(e.toString());
			}
	    }*/
	}

}
