package Utils;
/*
 * Copyright 2006 Sun Microsystems, Inc.  All Rights Reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *   - Redistributions of source code must retain the above copyright
 *     notice, this list of conditions and the following disclaimer.
 *
 *   - Redistributions in binary form must reproduce the above copyright
 *     notice, this list of conditions and the following disclaimer in the
 *     documentation and/or other materials provided with the distribution.
 *
 *   - Neither the name of Sun Microsystems nor the names of its
 *     contributors may be used to endorse or promote products derived
 *     from this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS
 * IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO,
 * THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR
 * PURPOSE ARE DISCLAIMED.  IN NO EVENT SHALL THE COPYRIGHT OWNER OR
 * CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL,
 * EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO,
 * PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR
 * PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF
 * LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING
 * NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;

import javax.net.ssl.HandshakeCompletedEvent;
import javax.net.ssl.HandshakeCompletedListener;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;

import org.apache.log4j.Logger;

import comms.SSLUtilities;

public class InstallCert {
	/*
	 * Initiate logging
	 */
	static Logger log = Logger.getLogger(InstallCert.class);
	
	
    public static void AddCert(String[] args) throws Exception {
    	String host;
    	int port;
    	char[] passphrase;
    	String f;
	
    	/*
    	 * This allows us to connect even when the cert does not carry a name attribute
    	 */
    	System.setProperty("jsse.enableSNIExtension", "false");
    	
    	/*
    	 * Validate the arguments passed
    	 */
    	if ((args.length == 1) || (args.length == 2) || args.length == 3) {
    		String[] c = args[0].split(":");
    		char sep = File.separatorChar;
    		host = c[0];
    		port = (c.length == 1) ? 443 : Integer.parseInt(c[1]);
    		String p = (args.length == 1) ? "changeit" : args[1];
    		f = (args.length == 2) ? System.getProperty("user.home")+sep+"truststore"+sep+".truststore" : args[2];
    		passphrase = p.toCharArray();
    	} else {
    		System.out.println("Usage: java InstallCert <host>[:port] [passphrase] [path]");
    		return;
    	}
    	
    	/*
    	 * Now start initializing the truststore file
    	 */
    	File file = new File(f);
    	if (file.getParentFile().exists() == false) {
    		char SEP = File.separatorChar;
    		log.info("Path does not specify an existing file. using default " + System.getProperty("user.home")+SEP+"truststore"+SEP+".truststore");
    		File dir = new File(System.getProperty("user.home") + SEP + "truststore");
    		file = new File(dir, ".truststore");
    	}
    	
    	/*
    	 * Load in the truststore as a KeyStore object
    	 */
    	KeyStore ks;
    	//  System.out.println("Loading KeyStore " + file + "...");
    	if (file.exists() == false) {
    		log.info("Keystore does not exist. creating.");
    		//file.createNewFile();
    		ks = KeyStore.getInstance(KeyStore.getDefaultType());
    		ks.load(null, null);
    		ks.store(new FileOutputStream(file.getAbsolutePath()), passphrase);
    	}
    	ks = KeyStore.getInstance(KeyStore.getDefaultType());
    	InputStream in = new FileInputStream(file);
    	ks.load(in, passphrase);
    	in.close();

    	SSLContext context = SSLContext.getInstance("TLS");
    	TrustManagerFactory tmf =
    			TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
  
    	tmf.init(ks);
    	X509TrustManager defaultTrustManager = (X509TrustManager)tmf.getTrustManagers()[0];
    	SavingTrustManager tm = new SavingTrustManager(defaultTrustManager);
    		context.init(null, new TrustManager[] {tm}, null);
    	SSLSocketFactory factory = context.getSocketFactory();

    	//  System.out.println("Opening connection to " + host + ":" + port + "...");

    	try {
        	SSLSocket socket = (SSLSocket)factory.createSocket(host, port);
        	socket.setSoTimeout(10000);
    		//      System.out.println("Starting SSL handshake...");
    		socket.startHandshake();
    		socket.addHandshakeCompletedListener(
    				new HandshakeCompletedListener() {
    					@Override
    					public void handshakeCompleted(HandshakeCompletedEvent arg0) {
    						//				System.out.println("handshake complete");
    					}
    		   	  }
    		);
    		socket.close();
    		//      System.out.println();
    		//System.out.println("No errors, certificate is already trusted for: " + host + ":" + port);
    	} catch ( SSLException e) {
    		log.error("Exception connecting to host " + host, e);
    		X509Certificate[] chain = tm.chain;
    		if (chain == null) {
    			log.error("Could not obtain server certificate chain for host: " + host);
    			return;
    		}

    		for (int k=0; k<chain.length; k++) {
    			X509Certificate cert = chain[k];
    			String alias = host + "-" + (k + 1);
    			ks.setCertificateEntry(alias, cert);

    			OutputStream out = new FileOutputStream(file);
    			ks.store(out, passphrase);
    			out.close();
    			log.info("Added certificate to keystore '"+file+"' using alias '" + alias + "'");
    		}
    	}
    }

 public static boolean AddCertFromFile(File f, String alias) {
    	
    	String certfile = f.getAbsolutePath(); /*your cert path*/
    	char[] password = System.getProperty("truststore.password").toCharArray();
    	File keystoreFile = new File(System.getProperty("truststore.path"));
    	
    	FileInputStream is;
		try {
			is = new FileInputStream(keystoreFile);

    	KeyStore keystore = KeyStore.getInstance(KeyStore.getDefaultType());
    	keystore.load(is, password);

    	

    	//////

    	CertificateFactory cf = CertificateFactory.getInstance("X.509");
    	InputStream certstream = fullStream (certfile);
    	Certificate certs =  cf.generateCertificate(certstream);

    	///
    	
    	// Load the keystore contents
    	FileInputStream in = new FileInputStream(keystoreFile);
    	keystore.load(in, password);
    	in.close();

    	// Add the certificate
    	keystore.setCertificateEntry(alias, certs);

    	// Save the new keystore contents
    	FileOutputStream out = new FileOutputStream(keystoreFile);
    	keystore.store(out, password);
    	log.info("Stored Certificate in truststore "+keystoreFile.getAbsolutePath()+": \n" + keystore.getCertificate(alias).toString());
    	out.flush();
    	out.close();
    	f.delete();
		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			log.error("Error loading file specified ", e);
			return false;
		} catch (KeyStoreException e) {
			log.error("Error loading keystore", e);
			return false;
		} catch (NoSuchAlgorithmException e) {
			log.error("Error loading keystore", e);
			return false;
		} catch (CertificateException e) {
			log.error("Error loading Cert into keystore", e);
			return false;
		} catch (IOException e) {
			log.error("Error saving keystore ", e);
			return false;
		}
    	return true;

    }
    private static InputStream fullStream ( String fname ) throws IOException {
        FileInputStream fis = new FileInputStream(fname);
        DataInputStream dis = new DataInputStream(fis);
        byte[] bytes = new byte[dis.available()];
        dis.readFully(bytes);
        ByteArrayInputStream bais = new ByteArrayInputStream(bytes);
        return bais;
    }
    private static final char[] HEXDIGITS = "0123456789abcdef".toCharArray();

    private static String toHexString(byte[] bytes) {
    	StringBuilder sb = new StringBuilder(bytes.length * 3);
    	for (int b : bytes) {
    		b &= 0xff;
    		sb.append(HEXDIGITS[b >> 4]);
    		sb.append(HEXDIGITS[b & 15]);
    		sb.append(' ');
    	}
    	return sb.toString();
    }

    private static class SavingTrustManager implements X509TrustManager {

    	private final X509TrustManager tm;
    	private X509Certificate[] chain;

    	SavingTrustManager(X509TrustManager tm) {
    		this.tm = tm;
    	}

    	public X509Certificate[] getAcceptedIssuers() {
    		return new X509Certificate[0];
    	}

    	public void checkClientTrusted(X509Certificate[] chain, String authType)
    			throws CertificateException {
    			throw new UnsupportedOperationException();
    	}

    	public void checkServerTrusted(X509Certificate[] chain, String authType)
    		throws CertificateException {
    			this.chain = chain;
    			tm.checkServerTrusted(chain, authType);
    		}
    	}

   

} 
