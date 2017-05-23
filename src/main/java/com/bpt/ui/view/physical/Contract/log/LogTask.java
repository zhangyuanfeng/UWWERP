package com.bpt.ui.view.physical.Contract.log;

import java.util.Date;

public class LogTask {
	// 流程ID
	private String processId;

	private String id;

	private String name;

	private String result;

	private String memo;

	private String userName;

	private Date operationDate;

	public String getProcessId() {
		return processId;
	}

	public void setProcessId(String processId) {
		this.processId = processId;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getResult() {
		return result;
	}

	public void setResult(String result) {
		this.result = result;
	}

	public String getMemo() {
		return memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public Date getOperationDate() {
		return operationDate;
	}

	public void setOperationDate(Date operationDate) {
		this.operationDate = operationDate;
	}

	@Override
	public String toString() {
		return "LogTask [processId=" + processId + ", id=" + id + ", name=" + name + ", result=" + result + ", memo="
				+ memo + ", userName=" + userName + ", operationDate=" + operationDate + "]";
	}

}
