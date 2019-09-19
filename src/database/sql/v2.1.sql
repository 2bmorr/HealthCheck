update MISC_DATA set DATA_VALUE = 'HTTP|HTTPS|TCP|UDP|LDAP|LDAPS|HTTPPROXY' where DATA_NAME = 'test.admin.protocol_list';
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('LDAP.Base.DN', 'ou=example,o=com', 'text', 'Base domain tree for LDAP Authentication');
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('LDAP.Server.Address', 'ldaps://ldap.example.com:636', 'text', 'full address for ldap services');
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('LDAP.Admin.Group', 'description=value', 'text', 'LDAP attribute to identify AppMD admins (key=value notation');
INSERT INTO misc_data (DATA_NAME, DATA_VALUE, DATA_TYPE, NOTE) values ('SSL.WARN.DAYSTOEXPIRE', '31', 'text', 'number of days before ssl cert expires to flag as warning');

alter TABLE APP_TEST add column USE_PROXY boolean default false;
alter table APP_TEST add column PROXY_ADDR varchar(1000);
update version set endDate = date('now');
insert into version (version, startDate) values ('2.1', date('now'));
delete from version where enddate is not null;