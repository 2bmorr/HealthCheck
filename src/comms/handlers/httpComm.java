package comms.handlers;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.zip.GZIPInputStream;

import org.apache.log4j.Logger;

import Resources.gZip;
import body.Application;

public class httpComm {
	Logger log = Logger.getLogger(httpComm.class);
	private final String USER_AGENT = "Mozilla/5.0";
	private String url = "";
	private File postFile = null;
	private String msg;
	private boolean gzip;
	private boolean usePxy;
	int timeout = 60;
	private String cType = "text/xml";
	
	public httpComm(String url, File postFile, int timeout, boolean ssl, boolean gzip, boolean usePxy) {
		this.url = url;
		if (postFile != null){
//			System.out.println(postFile.getAbsolutePath());
			this.postFile = postFile;
		}
		this.gzip = gzip;
		this.usePxy = usePxy;
		if (timeout != 0){
			this.timeout = timeout;
		}
	}

	public httpComm(Application a, int server, int port) {
		
	}

	 public httpComm(String url2, String msg, int timeout, String cType, boolean ssl2, boolean gzip2, boolean usePxy) {
		this.url = url2;
		if (msg != null){
			this.msg = msg;
		}
		this.gzip = gzip2;
		this.usePxy = usePxy;
		if (timeout != 0){
			this.timeout = timeout;
		}
		if (cType != null)this.cType = cType;
	}

	// HTTP GET request
	public String get() throws Exception {

		URL obj = new URL(url);
		HttpURLConnection con = (HttpURLConnection) obj.openConnection();
		con.setConnectTimeout(timeout*1000);
		con.setReadTimeout(timeout*1000);

		// optional default is GET
		con.setRequestMethod("GET");

		//add request header
		con.setRequestProperty("User-Agent", USER_AGENT);
		if (gzip){
			con.setRequestProperty("Content-Encoding", "gzip");
		}

		int responseCode = con.getResponseCode();
//		System.out.println("\nSending 'GET' request to URL : " + url);
//		System.out.println("Response Code : " + responseCode);
		
		if (!Integer.toString(responseCode).startsWith("2")){
			if (Integer.toString(responseCode).startsWith("3")){
				return "FAILED with redirect to " + con.getHeaderField("Location");
			}
			return "FAILED. Response code was " + responseCode;
		}

		BufferedReader in = new BufferedReader(
		        new InputStreamReader(con.getInputStream()));
		String inputLine;
		StringBuffer response = new StringBuffer();

		while ((inputLine = in.readLine()) != null) {
			response.append(inputLine);
		}
		in.close();

		//print result
		//System.out.println(response.toString());
		return response.toString();

	}

	// HTTP POST request
	public String post() throws Exception {

		URL obj = new URL(url);
		HttpURLConnection con = (HttpURLConnection) obj.openConnection();
		con.setConnectTimeout(timeout*1000);
		con.setReadTimeout(timeout*1000);

		//add reuqest header
		con.setRequestMethod("POST");
		con.setRequestProperty("Content-Type", cType);
		//con.setRequestProperty("User-Agent", USER_AGENT);
		con.setRequestProperty("Accept-Language", "en-US,en;q=0.5");
		
		if (gzip){
			con.setRequestProperty("Content-Encoding", "gzip");
			con.setRequestProperty("Accept-Encoding", "gzip");
		}
		
		if (postFile != null){
			BufferedReader br = new BufferedReader(new FileReader(postFile));
			try {
				StringBuilder sb = new StringBuilder();
				String line = br.readLine();

				while (line != null) {
					sb.append(line);
					sb.append(System.lineSeparator());
					line = br.readLine();
				}
				msg = sb.toString();
			} finally {
				br.close();
			}
		}
		if (gzip && msg!=null){
//			System.out.println("compressing");
			byte[] b = gZip.gzip(msg.getBytes(Charset.forName("UTF-8")));
			con.setDoOutput(true);
			DataOutputStream wr = new DataOutputStream(con.getOutputStream());
			wr.write(b);
			wr.flush();
			wr.close();
			//msg = new String(gZip.gzip(msg.getBytes(Charset.forName("UTF-8"))), Charset.forName("UTF-8"));
		} else {
/*	    Map<String, List<String>> hdrs = con.getRequestProperties();
	    Set<String> hdrKeys = hdrs.keySet();

	    for (String k : hdrKeys)
	      System.out.println("Key: " + k + "  Value: " + hdrs.get(k));
*/
		// Send post request
		con.setDoOutput(true);
		DataOutputStream wr = new DataOutputStream(con.getOutputStream());
		wr.writeBytes(msg);
		wr.flush();
		wr.close();
		}
		int responseCode = con.getResponseCode();
//		System.out.println("\nSending 'POST' request to URL : " + url);
//		System.out.println("Message Content: " + msg);
//		System.out.println("Post parameters : " + msg);
//		System.out.println("Response Code : " + responseCode);
		String inputLine;

		if (!Integer.toString(responseCode).startsWith("2")){
			if (Integer.toString(responseCode).startsWith("3")){
				return "FAILED with redirect to " + con.getHeaderField("Location");
			}
			return "FAILED. Response code was " + responseCode;
		}
		
		StringBuffer response = new StringBuffer();
		BufferedReader in;
		if (gzip){
			in = new BufferedReader(
			        new InputStreamReader(
			        		new GZIPInputStream(con.getInputStream())
			        		)
			        );
		} else {
			in = new BufferedReader(
		        new InputStreamReader(con.getInputStream()));
		}
			while ((inputLine = in.readLine()) != null) {
				response.append(inputLine);
			}
			in.close();

		//print result
		
//		System.out.println(response.toString());
		String rtn = response.toString();
		return rtn;

	}

}