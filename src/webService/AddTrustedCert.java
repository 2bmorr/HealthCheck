package webService;

import java.io.File;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;
import org.apache.log4j.Logger;

import Utils.InstallCert;

public class AddTrustedCert extends HttpServlet{
	/**
	 * 
	 */
	Logger log = Logger.getLogger(AddTrustedCert.class);
	private static final long serialVersionUID = 1L;
	private boolean isMultipart;
	private String filePath = System.getProperty("AppMD.FileUpload.Path");
	private int maxFileSize = 500 * 1024;
	private int maxMemSize = 4 * 1024;
	private File file ;
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response ) throws ServletException, IOException{
	    String head = Helper.getHeader();
        //response.setContentType("text");
       // response.addHeader("Content-Disposition", "multipart/form-data");
        response.setStatus(HttpServletResponse.SC_OK);
        response.getWriter().println(head);
        response.getWriter().println("   <body>\r\n" + 
        		"      <h3>File Upload:</h3>\r\n" + 
        		"      Select a file to upload: <br />\r\n" + 
        		"      <form action = \"addtrustedcert.do\" method = \"post\" enctype = \"multipart/form-data\">\r\n" + 
        		"         <input type = \"file\" name = \"file\" size = \"50\" /><br>\r\n" + 
        		"         <br />\r\n" + 
        		"         <input type = \"submit\" value = \"Upload File\" />\r\n" + 
        		"      </form>\r\n" + 
        		"   </body>");
	}
	@Override
	  public void doPost(HttpServletRequest request, HttpServletResponse response)
		      throws ServletException, java.io.IOException {
		   
		      // Check that we have a file upload request
		      isMultipart = ServletFileUpload.isMultipartContent(request);
		      response.setContentType("text/html");
			    String head = Helper.getHeader();
		        //response.setContentType("text");
		       // response.addHeader("Content-Disposition", "multipart/form-data");
		        response.setStatus(HttpServletResponse.SC_OK);
		        response.getWriter().println(head);
		      java.io.PrintWriter out = response.getWriter( );
		   
		      if( !isMultipart ) {
		         out.println("<html>");
		         out.println("<head>");
		         out.println("<title>Servlet upload</title>");  
		         out.println("</head>");
		         out.println("<body>");
		         out.println("<p>No file uploaded</p>"); 
		         out.println("</body>");
		         out.println("</html>");
		         return;
		      }
		  
		      DiskFileItemFactory factory = new DiskFileItemFactory();
		   
		      // maximum size that will be stored in memory
		      factory.setSizeThreshold(maxMemSize);
		   
		      // Location to save data that is larger than maxMemSize.
		      factory.setRepository(new File("c:\\temp"));

		      // Create a new file upload handler
		      ServletFileUpload upload = new ServletFileUpload(factory);
		   
		      // maximum file size to be uploaded.
		      upload.setSizeMax( maxFileSize );

		      try { 
		         // Parse the request to get file items.
		         List fileItems = upload.parseRequest(request);
			
		         // Process the uploaded file items
		         Iterator i = fileItems.iterator();

		         out.println("<body>");
		   
		         while ( i.hasNext () ) {
		            FileItem fi = (FileItem)i.next();
		            if ( !fi.isFormField () ) {
		               // Get the uploaded file parameters
		               String fieldName = fi.getFieldName();
		               String fileName = fi.getName();
		               String contentType = fi.getContentType();
		               boolean isInMemory = fi.isInMemory();
		               long sizeInBytes = fi.getSize();
		            
		               // Write the file
		               if( fileName.lastIndexOf("\\") >= 0 ) {
		                  file = new File( filePath + fileName.substring( fileName.lastIndexOf("\\"))) ;
		               } else {
		                  file = new File( filePath + fileName.substring(fileName.lastIndexOf("\\")+1)) ;
		               }
		               fi.write( file ) ;
		               InstallCert.AddCertFromFile(file, file.getName().substring(0, file.getName().lastIndexOf(".")));
		               out.println("Loaded file: " + fileName + " as " + file.getName().substring(0, file.getName().lastIndexOf(".")) + " <br>");
		               
		            }
		         }
		         out.println("</body>");
		         out.println("</html>");
		         } catch(Exception ex) {
		            log.error("Error uploading file", ex);
		         }
		      
	}
}
