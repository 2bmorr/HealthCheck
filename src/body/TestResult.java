package body;

public class TestResult {
	private String name;
	private String resultStatus;
	private int resultCode;
	private String resultText;
	private long connectTime;
	private long readTime;
	
	public TestResult(String name) {
		this.name = name;
	}
	@Override
	public String toString() {
		return name;
	}
	public void setResultStatus(String status) {
		this.resultStatus = status;
	}
	public void setResultCode(int code) {
		this.resultCode = code;
	}
	public void setResultText(String text) {
		this.resultText = text;
	}
	public void setConnectTime(long time) {
		this.connectTime = time;
	}
	public void setReadTime(long time) {
		this.readTime = time;
	}
	public String getResultStatus() {
		return resultStatus;
	}
	public int getResultCode() {
		return resultCode;
	}
	public String getResultText() {
		return resultText;
	}
	public long getConnectTime() {
		return connectTime;
	}
	public long getReadTime() {
		return readTime;
	}
}
