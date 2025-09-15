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
#
#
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
#
CREATE TABLE history (
	hist_id int primary key, 
	runtime datetime, 
	passed int, 
	warn int, 
	failed int
);
#
CREATE TABLE history_detail (
	hist_id int, 
	appName varchar(50), 
	key varchar(50), 
	value varchar(1000), 
	primary key(hist_id, appName, key)
);
#
CREATE TABLE version (
	version varchar(10), 
	startdate varchar(20), 
	endDate varchar(20)
);
insert into version (version, startdate, enddate) values ('2.0', '20161019', null);
#
create table users (
	userid varchar(10) not null primary key,
	password varchar(50) not null,
	settings boolean default false,
	tests boolean default false,
	active boolean default true
);
#
create table certs (
	serverName varchar(20) not null,
	application varchar(50) not null,
	certSigner varchar(100) not null,
	certExpDate varchar(30) not null,
	certIssuedTo varchar(100) not null,
	primary key(serverName, application)
);
#
##Version 2.1
#
update MISC_DATA set DATA_VALUE = 'HTTP|HTTPS|TCP|UDP|LDAP|LDAPS|HTTPPROXY' where DATA_NAME = 'test.admin.protocol_list';
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('LDAP.Base.DN', 'ou=example,o=com', 'text', 'Base domain tree for LDAP Authentication');
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('LDAP.Server.Address', 'ldaps://ldap.example.com:636', 'text', 'full address for ldap services');
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('LDAP.Admin.Group', 'description=value', 'text', 'LDAP attribute to identify AppMD admins (key=value notation');
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('SSL.WARN.DAYSTOEXPIRE', '31', 'text', 'number of days before ssl cert expires to flag as warning');
#
alter TABLE APP_TEST add column USE_PROXY boolean default false;
alter table APP_TEST add column PROXY_ADDR varchar(1000);
update version set endDate = date('now');
insert into version (version, startDate) values ('2.1', date('now'));
delete from version where enddate is not null;
#
##Version 3.0
#
alter TABLE APP_TEST add column ACTIVE_TIME int default 0600;
alter TABLE APP_TEST add column DISABLE_TIME int default 0000;
alter TABLE APP_TEST add column USE_SLA boolean default false;
alter table APP_TEST add column PROXY_ADDR varchar(1000);
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('truststore.password', 'allgoodthings', 'text', 'password for generated java truststore');
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('truststore.path', 'E:\AppMD\truststore\.truststore', 'text', 'path to the generated truststore');
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('AppMD.FileUpload.Path', 'E:\AppMD\upload\', 'text', 'path to upload files to');
update version set endDate = date('now');
insert into version (version, startDate) values ('3.0', date('now'));
delete from version where enddate is not null;
#
## Version 3.1
#
CREATE TABLE SLA (
	APP_NAME varchar(100) not null, 
	DATE_TIME varchar(500) not null,
	TEST_INTERVAL varchar(10) not null,
	NUM_SERVERS varchar(10) not null,
	NUM_SERVERS_IMPACTED varchar (10) not null,
	primary key (APP_NAME, DATE_TIME)
);
update version set endDate = date('now');
UPDATE MISC_DATA set DATA_VALUE='HTTP|HTTPS|TCP|UDP|ORACLE|LDAP|LDAPS|HTTPPROXY|HTTPSPROXY' where DATA_VALUE='HTTP|HTTPS|TCP|UDP|LDAP|LDAPS|HTTPPROXY|HTTPSPROXY';
alter table APP_TEST add ACCEPT varchar(50) default null;
insert into version (version, startDate) values ('3.1', date('now'));
insert into misc_data (data_name, data_value, DATA_TYPE, NOTE) values ('ONCall.Role.Options','Primary|Backup|Manager','final', 'Available on call roles');
INSERT INTO misc_data (data_name, data_value, DATA_TYPE, NOTE) values ('SLA.Start.Date','2019-06-21 00:00:00','text', 'Date when SLA Tracking began');
INSERT INTO misc_data (data_name, data_value, DATA_TYPE, NOTE) values ('SLA.Date.Format','YYYY-MM-DD HH:MM:SS','text', 'Format for SLA Date/Time');
delete from version where enddate is not null;
CREATE TABLE PEOPLE (
	TEAM varchar(100) not null, 
	F_NAME varchar(20) not null,
	L_NAME varchar(20) not null,
	ID integer auto_increment not null,
	PHONE_1 varchar (10) not null,
	PHONE_2 varchar (10),
	EMAIL varchar (50), 
	primary key (F_NAME, L_NAME, TEAM)
);
CREATE TABLE ON_CALL_SCHEDULE (
	PERSON_ID integer not null, 
	START_DATE varchar(15) not null,
	END_DATE varchar(15) not null,
	START_TIME varchar(10) not null,
	END_TIME varchar(10) not null,
	ROLE varchar(20) not null, 
	primary key (PERSON_ID, START_TIME, END_TIME)
);

#
## V4.0 with Claude assistance on charts
#
# Enhanced Database Schema - Add these tables to your existing build.sql

# Table to store response times for each test execution
drop table response_times;
drop table app_groups;
drop table app_group_mapping;

CREATE TABLE RESPONSE_TIMES (
    ID INTEGER AUTO_INCREMENT PRIMARY KEY,
    TEST_NAME varchar(50) NOT NULL,
    SERVER_NAME varchar(100) NOT NULL,
    TEST_TIMESTAMP TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    RESPONSE_TIME_MS INTEGER NOT NULL,
    TEST_STATUS varchar(20) NOT NULL,
    ERROR_MESSAGE varchar(1000),
    CONSTRAINT fk_TestName FOREIGN KEY (TEST_NAME) REFERENCES APP_TEST(TEST_NAME)
);

# Index for better query performance
CREATE INDEX idx_response_times_test_name ON RESPONSE_TIMES(TEST_NAME);
CREATE INDEX idx_response_times_server ON RESPONSE_TIMES(SERVER_NAME);
CREATE INDEX idx_response_times_timestamp ON RESPONSE_TIMES(TEST_TIMESTAMP);

# Table to store application groups for filtering
CREATE TABLE APP_GROUPS (
    GROUP_ID INTEGER AUTO_INCREMENT PRIMARY KEY NOT NULL,
    GROUP_NAME varchar(100) NOT NULL UNIQUE,
    DESCRIPTION varchar(500)
);

# Table to map applications to groups
CREATE TABLE APP_GROUP_MAPPING (
    TEST_NAME varchar(50) NOT NULL,
    GROUP_ID INTEGER NOT NULL,
    PRIMARY KEY (TEST_NAME, GROUP_ID),
    FOREIGN KEY (TEST_NAME) REFERENCES APP_TEST(TEST_NAME),
    FOREIGN KEY (GROUP_ID) REFERENCES APP_GROUPS(GROUP_ID)
);

# Sample data for testing
INSERT INTO APP_GROUPS (Group_ID, GROUP_NAME, DESCRIPTION) VALUES
(1, 'Web Services', 'HTTP/HTTPS web service tests'),
(2, 'Database Services', 'Database connectivity tests'),
(3, 'LDAP Services', 'LDAP/LDAPS authentication tests'),
(4, 'Critical Services', 'Mission critical applications');

# Add some configuration for chart settings
INSERT INTO MISC_DATA (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) VALUES
('chart.default.timerange', '24', 'text', 'Default time range for charts in hours'),
('chart.response.threshold.warning', '5000', 'text', 'Response time warning threshold in ms'),
('chart.response.threshold.critical', '10000', 'text', 'Response time critical threshold in ms'),
('chart.max.datapoints', '1000', 'text', 'Maximum data points to display on chart');

update version set endDate = date('now');
insert into version (version, startDate) values ('4.0', date('now'));