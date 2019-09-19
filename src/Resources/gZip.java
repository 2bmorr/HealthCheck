package Resources;

import java.io.ByteArrayOutputStream;
import java.util.zip.GZIPOutputStream;

public class gZip {
	
	public static byte[] gzip(byte[] input) {
	    GZIPOutputStream gzipOS = null;
	    ByteArrayOutputStream byteArrayOS = new ByteArrayOutputStream();
	    try {
	        gzipOS = new GZIPOutputStream(byteArrayOS);
	        gzipOS.write(input);
	        gzipOS.flush();
	        gzipOS.close();
	        gzipOS = null;
	        return byteArrayOS.toByteArray();
	    } catch (Exception e) {
	       e.printStackTrace(); // <-- just a RuntimeException
	    } finally {
	        if (gzipOS != null) {
	            try { gzipOS.close(); } catch (Exception ignored) {}
	        }
	    }
	    return byteArrayOS.toByteArray();
	}
    public static String compress(String str) throws Exception {
        if (str == null || str.length() == 0) {
            return str;
        }
        //System.out.println("String length : " + str.length());
        ByteArrayOutputStream obj=new ByteArrayOutputStream();
        GZIPOutputStream gzip = new GZIPOutputStream(obj);
        gzip.write(str.getBytes("UTF-8"));
        gzip.close();
        String outStr = obj.toString("UTF-8");
       //System.out.println("Output String length : " + outStr.length());
        return outStr;
     }
}