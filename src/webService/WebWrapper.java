package webService;
import java.nio.file.FileSystems;

import org.eclipse.jetty.rewrite.handler.RedirectRegexRule;
import org.eclipse.jetty.rewrite.handler.RewriteHandler;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.handler.HandlerCollection;
import org.eclipse.jetty.servlet.ServletContextHandler;

public class WebWrapper implements Runnable{


	@SuppressWarnings("deprecation")
	@Override
	public void run() {
		//instantiate the server, handler collection, and rewrite handler
		Server server = new Server(8080);
		HandlerCollection hc = new HandlerCollection();
		
		
		//create the handlers for healthcheck and their collection container
		ServletContextHandler handler = new ServletContextHandler();
		
		//add the handlers for the various classes
		String s = FileSystems.getDefault().getSeparator();
		handler.setResourceBase(System.getProperty("user.home") + s + "hc" + s + "html" + s);
		handler.setWelcomeFiles(new String[] {"/HealthCheck/hc.do"});
		handler.setContextPath("/HealthCheck");
		handler.addServlet(HelloServlet.class, "/");
		handler.addServlet(HelloServlet.class, "/hc.do");
		handler.addServlet(Startup.class, "/startup.do");
		handler.addServlet(LoginServlet.class, "/login.do");
		handler.addServlet(AdminServlet.class, "/admin.do");
		handler.addServlet(ViewOnCallSchedule.class, "/viewSchedule.do");
		handler.addServlet(EditOnCallSchedule.class, "/editSchedule.do");
		handler.addServlet(SettingsServlet.class,  "/settings.do");
		handler.addServlet(SelectiveServlet.class, "/selective.do");
		handler.addServlet(HistoryServlet.class, "/history.do");
		handler.addServlet(AppHistoryServlet.class, "/apphist.do");
		handler.addServlet(CertDownload.class, "/certDownload.do");
		handler.addServlet(trustStoreDownload.class, "/gettruststore.do");
		handler.addServlet(AddTrustedCert.class, "/addtrustedcert.do");
		handler.addServlet(SLAReport.class, "/slareport.do");
		handler.addServlet(helpServlet.class, "/help.do");
		// ADD NEW SERVLET FOR RESPONSE TIME CHARTS AND GROUP MANAGEMENT
		handler.addServlet(ResponseTimeChartServlet.class, "/responseTimeChart.do");
		handler.addServlet(GroupManagementServlet.class, "/groupManagement.do");
		
		handler.addServlet(ImageServlet.class, "/images/*");
		handler.addServlet(htmlServlet.class, "/*");
		
		hc.addHandler(handler);
		
		//create the handlers for replay
		ServletContextHandler rphandler = new ServletContextHandler();
		rphandler.setContextPath("/RePlay");
		
		
		
		//Add the rewrite handler
		RewriteHandler rw = new RewriteHandler();
		rw.setRewriteRequestURI(true);
		rw.setRewritePathInfo(true);
		RedirectRegexRule reg = new RedirectRegexRule();
		reg.setRegex("(?!/HealthCheck).+");
		reg.setReplacement("/HealthCheck/hc.do");
		rw.addRule(reg);
		hc.addHandler(rw);
		
		//now set the handler collection for the server
		server.setHandler(hc);

	    try {
	    	//start the server, dumpstderr to sysout, and join the server to keep it alive
			server.start();
		    server.dumpStdErr();
		    server.join();
		} catch (Exception e) {
			e.printStackTrace();
		}

	}
}
