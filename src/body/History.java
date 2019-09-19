package body;

import java.util.HashMap;

import database.Query;

public class History {
	private HashMap<Integer, HashMap<String, String>> history = new HashMap<Integer, HashMap<String, String>>();
	String lastRuntime = "";
	
	public History(){
	
	}
	
	public static History getLast10(){
			History h = new History();
			Query q = new Query();
			q.setSQL("select * from history order by runtime desc limit 10");
			h.history = q.executeAsMap();	
			return h;
	}
		
	public HashMap<String, String> getLast(){
		return history.get(1);
	}
	
	public HashMap<Integer, HashMap<String, String>> getHistoryMap(){
		return history;
	}
	public HashMap<Integer, HashMap<String, String>> getDetail(int histID){
		HashMap<Integer, HashMap<String, String>> rtn = new HashMap<Integer, HashMap<String, String>>();
		Query q = new Query();
		q.setSQL("select appname, key, value from history_detail where hist_id = "+histID+" order by appname asc");
		rtn = q.executeAsMap();	
		return rtn;
	}

	public static History getByID(int parseInt) {
		History h = new History();
		Query q = new Query();
		q.setSQL("select * from history where hist_id = "+parseInt+" order by runtime desc");
		h.history = q.executeAsMap();	
		return h;
	}

	public static History getByDate(String parameter) {
		History h = new History();
		Query q = new Query();
		q.setSQL("select * from history where strftime('%Y-%m-%d', runtime) = '"+parameter+"' order by runtime desc");
		h.history = q.executeAsMap();	
		return h;
	}
}
