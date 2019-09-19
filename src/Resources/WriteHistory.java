package Resources;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;

import org.apache.log4j.Logger;

import body.Application;
import database.Connect;
import database.Query;
import database.SQLQueue;

public class WriteHistory {
	Logger log = Logger.getLogger(WriteHistory.class);
	int hist_id = 1;
	int retention = 7;
	SQLQueue sq;
	public WriteHistory(SQLQueue s) {
		try {
			hist_id = Query.getHistoryID()+1;
			if (s != null){
				this.sq = s;
			}
		} catch (SQLException e1) {
			// TODO Auto-generated catch block
			e1.printStackTrace();
		}

	}
	public void write(HashMap<String, HashMap<String, String>> rtn){

		/*CREATE OR REPLACE TABLE history (
		hist_id int primary key, 
		runtime datetime, 
		passed int, 
		warn int, 
		failed int
	);*/
		DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Date date = new Date();
		String runtime=dateFormat.format(date); 
		int passed = 0;
		int warn = 0;
		int failed = 0;
		
		String[] keyset = rtn.keySet().toArray(new String[rtn.size()]);
		for (int i=0;i<keyset.length;i++){
			try {
				String result = rtn.get(keyset[i]).get("RESULT");
				if (result.startsWith("FAILED")) result = "FAILED";
				switch(result){
					case "PASSED":
						passed++;
						break;
					case "WARNING":
						warn++;
						break;
					case "FAILED":
						failed++;
						break;
				}
			} catch (NullPointerException e){
				log.error("null pointer getting result for " + keyset[i]);
				continue;
			}
		}
		
		int delete = retention*24;
		int histdelete = 30*24;
		histdelete = hist_id-histdelete;
		delete = hist_id-delete;
		if (delete<0)delete = 0;
		if (histdelete<0)histdelete = 0;

		if (this.sq != null){
			sq.add("delete from history_detail where hist_id<"+delete);
			sq.add("delete from history where hist_id<"+histdelete);
			sq.add("insert into history (hist_id, runtime, passed, warn, failed) values ("+hist_id+", '"+runtime+"', "+passed+", "+warn+", "+failed+")");
		} else {
			try {
				Connection c = Connect.getConnection();
				Statement stmt = c.createStatement();
				log.info("Deleteing old history details");
				log.debug("   delete from history_detail where hist_id<"+delete);
				stmt.execute("delete from history_detail where hist_id<"+delete);
				log.info("Deleting history older than 30 days");
				log.debug("delete from history where hist_id<"+histdelete);
				stmt.execute("delete from history where hist_id<"+histdelete);
				log.info("recording results:");
				log.info("   runtime: " + runtime);
				log.info("    passed: " + passed);
				log.info("      warn: " + warn);
				log.info("    failed: " + failed);
				Boolean rs = stmt.execute("insert into history (hist_id, runtime, passed, warn, failed) values ("+hist_id+", '"+runtime+"', "+passed+", "+warn+", "+failed+")");
				stmt.close();
				c.close();
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		
	}
	public void writeDetail(Application a, HashMap<String, String> rtn) {
		// TODO Auto-generated method stub
		/*CREATE OR REPLACE TABLE history_detail (
	hist_id int, 
	appName varchar(50), 
	result blob, 
	primary key(hist_id, appName)
);*/	
		String[] keyset = rtn.keySet().toArray(new String[rtn.size()]);
		for (int i=0;i<rtn.size();i++){
			if (this.sq != null){
				sq.add("insert into history_detail (hist_id, appname, key, value) values ("+hist_id+", '"+a.toString()+"', '"+keyset[i]+"', '"+rtn.get(keyset[i])+"')");
			} else {
				try {
					Connection c = Connect.getConnection();
					Statement stmt = c.createStatement();
					Boolean rs = stmt.execute("insert into history_detail (hist_id, appname, key, value) values ("+hist_id+", '"+a.toString()+"', '"+keyset[i]+"', '"+rtn.get(keyset[i])+"')");
					stmt.close();
					c.close();
				} catch (SQLException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
		}
	}
}
