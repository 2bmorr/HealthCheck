CREATE TABLE MISC_DATA (
	DATA_NAME varchar(100) not null, 
	DATA_VALUE varchar(500) not null,
	DATA_TYPE varchar(100) not null,
	NOTE varchar(500),
	primary key (data_name, data_value),
	constraint Misc_data_nm_u unique (DATA_NAME)
);
INSERT INTO MISC_DATA (DATA_NAME, DATA_VALUE, DATA_TYPE) values ('test.admin.protocol_list', 'HTTP|HTTPS|TCP|UDP|LDAP|LDAPS|HTTPPROXY|HTTPSPROXY','final');
INSERT INTO MISC_DATA (DATA_NAME, DATA_VALUE, DATA_TYPE) values ('test.admin.method_list', 'GET|POST','final');
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('test.authenticate.required','false','checkbox','require login for test setup');
INSERT INTO misc_data (data_name, data_value, DATA_TYPE, NOTE) values ('test.auto.enabled','true','checkbox', 'Enables scheduled testing');
INSERT INTO misc_data (data_name, data_value, DATA_TYPE, NOTE) values ('test.auto.interval','60','text', 'Scheduled test interval in minutes');
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('alert.default.email', '', 'text', 'default email for scheduled tests');
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('alert.default.always','false','checkbox', 'whether or not to always send alerts to default');
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('settings.authenticate.required','false','checkbox','require login for settings');
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('appmd.configured','false','final','flag to determine if redirect to settings is required');
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('APPMD.ENCRYPT.KEY', 'i6qrCMl8UBbgngG8LGDuReWWAxqrmLD6INxl+b6meK8=', 'text', 'key for encrypting passwords');
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('mail.smtp.host', '', 'text', 'host for sending emails');
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('alert.mail.from', '', 'text', 'address that will be sending alerts');
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('log4j.rootLogger','INFO, file','text','');
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('log4j.appender.file','org.apache.log4j.RollingFileAppender','text','');
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('log4j.appender.file.File','C:\\Users\\Public\\Desktop\\AppMD.log','text','');
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('log4j.appender.file.MaxFileSize','1000000','text','');
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('log4j.appender.file.MaxBackupIndex','10','text','');
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('log4j.appender.file.layout','org.apache.log4j.PatternLayout','text','');
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('log4j.appender.file.layout.ConversionPattern','%d{yyyy-MM-dd HH:mm:ss} %-5p %c{1}:%L - %m%n','text','');


CREATE TABLE APP_TEST (
	TEST_ID INTEGER AUTO_INCREMENT, 
	TEST_NAME varchar(50) primary key, 
	TEST_URI varchar(500), 
	TEST_DOMAIN varchar(50),
	TEST_IS_SSL boolean default false, 
	TEST_METHOD varchar(10),
	TEST_PROTOCOL varchar(10),
	TEST_IS_ENABLED boolean default false,
	TEST_IS_GZIP boolean default false,
	TEST_SEND_WARN boolean default false,
	TEST_VALIDATION_STR varchar(500),
	TEST_PORTS varchar(100),
	TEST_SERVERS varchar(5000), 
	TEST_RESULT_EMAIL varchar(100),
	TEST_MSG varchar(5000),
	TEST_TIMEOUT varchar(10),
	TEST_VIP varchar(50) default null,
	TEST_NOTES varchar(1000) default null,
	USER varchar(50) default null,
	PWD varchar(100) default null,
	CONTENTTYPE varchar(100) default 'text/xml'
);

CREATE TABLE history (
	hist_id int primary key, 
	runtime datetime, 
	passed int, 
	warn int, 
	failed int
);

CREATE TABLE history_detail (
	hist_id int, 
	appName varchar(50), 
	key varchar(50), 
	value varchar(1000), 
	primary key(hist_id, appName, key)
);

CREATE TABLE version (
	version varchar(10), 
	startdate varchar(20), 
	endDate varchar(20)
);
insert into version (version, startdate, enddate) values ('2.0', '20161019', null);

create table users (
	userid varchar(10) not null primary key,
	password varchar(50) not null,
	settings boolean default false,
	tests boolean default false,
	active boolean default true
);

create table certs (
	serverName varchar(20) not null,
	application varchar(50) not null,
	certSigner varchar(100) not null,
	certExpDate varchar(30) not null,
	certIssuedTo varchar(100) not null
	primary key(serverName, application)
);
