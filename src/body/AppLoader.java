package body;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashMap;

import database.Query;

public class AppLoader {
	HashMap<String, Application> Apps = new HashMap<String, Application>();
	int Iterator = 0;
	int count = 0;
	String[] keys;
	
	public AppLoader(boolean firstRun){
		dynamicLoad();

		count = Apps.size();
		keys = new String[Apps.keySet().size()];
		keys = Apps.keySet().toArray(keys);
		Arrays.sort(this.keys);
	}

	private void dynamicLoad(){
		String[] apps = Query.getApps(true, null);
		if (apps == null) apps = new String[0];
		for (int i = 0; i<apps.length; i++){
			String sql = "select * from app_test where test_name = '" + apps[i] + "';";
			try {
				HashMap<String, Object> app = Query.executeQuery(sql);
				Application thisApp = Application.loadApp(app);

				Apps.put(thisApp.toString(), thisApp);
				
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}
	public Application get(String key){
		return Apps.get(key);
	}
	public Application getNext(){
		if (Iterator == count){
			return null;
		}
		
		Application rtn = Apps.get(keys[Iterator]);
		Iterator++;
		return rtn;
	}
	public boolean hasNext(){
		return (!(Iterator >= count));
	}
	
	public String[] getList() {
		String[] appList = new String[Apps.keySet().size()];
		appList = Apps.keySet().toArray(appList);
		return appList;
	}
}



