package comms.handlers;

import body.Application;

public class OracleDB {

	String sql = "select 'TRUE' from dual";
	
	public OracleDB(Application app) {
		String[] servers = ((String) app.get("servers")).split(",");
		String[] ports = ((String) app.get("ports")).split(",");
		String SID = ((String) app.get("uri"));
	}
	
}
