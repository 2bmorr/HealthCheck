package Utils;

import org.apache.log4j.Logger;
import org.jasypt.exceptions.EncryptionInitializationException;
import org.jasypt.util.password.BasicPasswordEncryptor;
import org.jasypt.util.text.BasicTextEncryptor;

public class Decrypt {
	/*
	 * This class will decrypt encrypted text using a hard coded key
	 */
	static Logger log = Logger.getLogger(Decrypt.class);
	public static boolean passwordCheck(String pwd, String encryptedPassword){
		//probably the most useless method. requires you to check a clear text password against 
		//encrypted password that can't be pre-determined.
		boolean rtn = false;
		log.debug("passwordCheck called");
		BasicPasswordEncryptor passwordEncryptor = new BasicPasswordEncryptor();
		if (passwordEncryptor.checkPassword(pwd, encryptedPassword)){
			rtn = true;
		};
		return rtn;
	}
	
	public static String file(String content){
		//this really isn't any different then decrypt.text, so we'll explain there.
		//log.debug("Decrypt.file called");
		String key = System.getProperty("APPMD.ENCRYPT.KEY");
		if (key == null || key.length()<1){
			throw new EncryptionInitializationException("Encryption key not set");
		}
		BasicTextEncryptor textEncryptor = new BasicTextEncryptor();
		textEncryptor.setPassword(key);
		String plainText = textEncryptor.decrypt(content);
		return plainText;
	}
	public static String text(String text){
		//log.debug("Decrypt.text called");
		//first we'll setup a text encryptor. 
		String key = System.getProperty("APPMD.ENCRYPT.KEY");
		if (key == null || key.length()<1){
			throw new EncryptionInitializationException("Encryption key not set");
		}
		BasicTextEncryptor textEncryptor = new BasicTextEncryptor();
		//next we'll set the hard coded password
		textEncryptor.setPassword(key);
		//finally we'll decrypt the text that was passed in
		String plainText = textEncryptor.decrypt(text);
		//and return it to the user
		return plainText;
	}
}
