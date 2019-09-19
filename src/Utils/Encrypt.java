package Utils;

import org.apache.log4j.Logger;
import org.jasypt.exceptions.EncryptionInitializationException;
import org.jasypt.util.password.BasicPasswordEncryptor;
import org.jasypt.util.text.BasicTextEncryptor;

public class Encrypt {
	 /*
	 * This class will be used to encrypt data that will be written out of the runtime
	 */
	
	static Logger log = Logger.getLogger(Encrypt.class);
	public static String password(String pwd){
		//useless method. will probably never need it.
		log.debug("password encrypt called");
		BasicPasswordEncryptor passwordEncryptor = new BasicPasswordEncryptor();
		String encryptedPassword = passwordEncryptor.encryptPassword(pwd);
		return encryptedPassword;
	}
	public static String file(String content){
		//basically the same as text encrypt, so I will note there
		log.debug("file encrypt called");
		String key = System.getProperty("APPMD.ENCRYPT.KEY");
		if (key == null || key.length()<1){
			throw new EncryptionInitializationException("Encryption key not set");
		}
		BasicTextEncryptor textEncryptor = new BasicTextEncryptor();
		textEncryptor.setPassword(key);
		String myEncryptedText = textEncryptor.encrypt(content);
		return myEncryptedText;
	}
	public static String text(String text){
		log.debug("text encrypt called");
		String key = System.getProperty("APPMD.ENCRYPT.KEY");
		if (key == null || key.length()<1){
			throw new EncryptionInitializationException("Encryption key not set");
		}
		//first instantiate a new BasicTextEncryptor
		BasicTextEncryptor textEncryptor = new BasicTextEncryptor();
		//Set the hard coded pass phrase for encryption
		textEncryptor.setPassword(key);
		//finally encrypt the passed in text
		String encryptedText = textEncryptor.encrypt(text);
		//and return the encrypted text to the user
		return encryptedText;
	}
	public static String text(String key, String text){
		log.debug("text encrypt called");
		if (key == null || key.length()<1){
			throw new EncryptionInitializationException("Encryption key not set");
		}
		//first instantiate a new BasicTextEncryptor
		BasicTextEncryptor textEncryptor = new BasicTextEncryptor();
		//Set the hard coded pass phrase for encryption
		textEncryptor.setPassword(key);
		//finally encrypt the passed in text
		String encryptedText = textEncryptor.encrypt(text);
		//and return the encrypted text to the user
		return encryptedText;
	}
}
