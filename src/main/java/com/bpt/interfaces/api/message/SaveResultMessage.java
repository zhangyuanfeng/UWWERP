package com.bpt.interfaces.api.message;

public class SaveResultMessage extends BaseMessage {

	public SaveResultMessage() {

	}

	public SaveResultMessage(String code, String description) {
		super(code, description);
	}

	public SaveResultMessage(String code, String description, Integer databaseId, String databaseName) {
		super(code, description);
		this.databaseId = databaseId;
		this.databaseName = databaseName;
	}

	private Integer databaseId;

	private String databaseName;

	public Integer getDatabaseId() {
		return databaseId;
	}

	public void setDatabaseId(Integer databaseId) {
		this.databaseId = databaseId;
	}

	public String getDatabaseName() {
		return databaseName;
	}

	public void setDatabaseName(String databaseName) {
		this.databaseName = databaseName;
	}

}
