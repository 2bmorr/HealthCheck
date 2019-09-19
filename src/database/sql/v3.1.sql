CREATE TABLE SLA (
	APP_NAME varchar(100) not null, 
	DATE_TIME varchar(500) not null,
	TEST_INTERVAL varchar(10) not null,
	NUM_SERVERS varchar(10) not null,
	NUM_SERVERS_IMPACTED varchar (10) not null,
	primary key (APP_NAME, DATE_TIME),
);
update version set endDate = date('now');
insert into version (version, startDate) values ('3.1', date('now'));
INSERT INTO misc_data (data_name, data_value, DATA_TYPE, NOTE) values ('SLA.Start.Date','2019-06-21 00:00:00','text', 'Date when SLA Tracking began');
INSERT INTO misc_data (data_name, data_value, DATA_TYPE, NOTE) values ('SLA.Date.Format','YYYY-MM-DD HH:MM:SS','text', 'Format for SLA Date/Time');
delete from version where enddate is not null;