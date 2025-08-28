package comms;

import java.util.HashMap;
import java.util.*;
import jakarta.mail.*;
import jakarta.mail.internet.*;

import org.apache.log4j.Logger;

public class Email {
	Logger log = Logger.getLogger(Email.class);
	String subject;
	String to;
	String[] toList;
	String from = System.getProperty("alert.mail.from");
	String body = "";
	//String host = "mail.luxotticaretail.com";
	
	public Email(String test, HashMap<String, String> rtn, String notes) {
		subject = "Test Failed: " + test;
		String[] urls = new String[rtn.size()];
    	urls=rtn.keySet().toArray(urls);
    	addLine("<h1>Results</h1>");
    	addLine("<TABLE Border=1>");
    	addLine("");
    	String fontcolor = "red";
    	for (int i=0;i<urls.length;i++){
    		String[] res = rtn.get(urls[i]).split(";");
    		if (res[0]=="PASSED"){
    			fontcolor = "green";
    		} else if (res[0].startsWith("WARNING")){
    			fontcolor = "#ffa500";
    		} else fontcolor = "red";
    		addLine("<TR><h2>");
    		addLine("<TD><a href=\""+urls[i]+"\">" + urls[i] + "</a></TD><TD> <FONT COLOR=\""+fontcolor+"\">" + res[0] + "</FONT></TD></h2>");
    		if (!(res[0]=="PASSED") && res.length>1){
    			String[] respSplit = res[1].split("%");
    			addLine("<TD><FONT COLOR=\""+fontcolor+"\">" + respSplit[0] + "</FONT></TD></h2>");
    			if (respSplit.length>1){
    				addLine("<script type=\"text/javascript\">"
    						+ "function details() {"
    						+ "output = '"+respSplit[1]+"'; "
    						+ "window.open('about:blank').document.body.innerText += output;"
    						+ "}"
    						+ "</script>");
    				addLine("<TD><a href=\"javascript:void(0);\" onClick=\"return details();\")>click for details</a></FONT></TD></h2>");
    			}
    		} 
    		
    		addLine("</TR>");
   
/*    		if (rtn.get(urls[i])=="PASSED"){
    			fontcolor = "green";
    		} else fontcolor = "red";
    		addLine("<TR><h2>");
    		addLine("<TD><a href=\""+urls[i]+"\">" + urls[i] + "</a></TD><TD> <FONT COLOR=\""+fontcolor+"\">" + rtn.get(urls[i]) + "</FONT></TD></h2></TR>");*/
    	}	
    	
    	addLine("</TABLE><BR />");
    	String proto = "";
    	addLine("<b>Test Notes:  </b>"+notes+" <br>");
    	addLine("Powered by AppMD at http://" +System.getProperty("APP_MD_HOST")+":8080/HealthCheck/hc.do");
	}

	public void setDestination(String email) {
		to = email;
		toList = to.replaceAll("//s","").split(",");
		
	}
	public void send(){
		log.info("Sending: " + subject);
		log.info("TO: " + to);
		log.info("Message: " + body);

	      Properties properties = System.getProperties();
	      if (System.getProperty("mail.smtp.host") == null || System.getProperty("mail.smtp.host").length()<1) {
	    	  log.error("No mail host configured. unable to send emails");
	    	  return;
	      } else if (from == null || from.length()<1) {
	    	  log.error("Sender address is not set. unable to send emails");
	    	  return;
	      }
	      Session session = Session.getDefaultInstance(properties);
	      try{
	         MimeMessage message = new MimeMessage(session);
	         message.setFrom(new InternetAddress(from));
	         for (int i=0;i<toList.length;i++){
	        	 message.addRecipient(Message.RecipientType.TO, new InternetAddress(toList[i])); 
	         }
	         message.setSubject(subject);
	         message.setContent(body, "text/html" );
	         Transport.send(message);
	         log.info("Sent message successfully....");
	      }catch (MessagingException mex) {
	         mex.printStackTrace();
	      }
	}
	private void addLine(String s){
		body = body + s + System.lineSeparator();
	}

}
