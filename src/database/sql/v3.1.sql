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