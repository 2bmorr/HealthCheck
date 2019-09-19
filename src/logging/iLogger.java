package logging;

import java.util.Properties;

import org.apache.log4j.PropertyConfigurator;

import body.Settings;


public class iLogger {

	public static void setProperties() {
		//comment to refresh
		Settings s = new Settings();
		Properties props = s.getProperties();
		if (props.getProperty("log4j.appender.file.File") == null) {
			System.out.println("No logging path currently set. Using default logging properties");
			props.setProperty("log4j.appender.file", "org.apache.log4j.RollingFileAppender");
			props.setProperty("log4j.appender.file.File", "Logs\\AppMD.log");
			props.setProperty("log4j.appender.file.MaxBackupIndex", "10");
			props.setProperty("log4j.appender.file.MaxFileSize", "1000000");
			props.setProperty("log4j.appender.file.layout", "org.apache.log4j.PatternLayout");
			props.setProperty("log4j.appender.file.ConversionPattern", "%d{yyyy-MM-dd HH:mm:ss} %-5p %c{1}:%L - %m%n");
			props.setProperty("log4j.appender.file.rootLogger", "INFO, file");
		}
		PropertyConfigurator.configure(props);
	}

}
