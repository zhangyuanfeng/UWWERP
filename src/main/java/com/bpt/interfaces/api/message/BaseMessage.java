package com.bpt.interfaces.api.message;

public class BaseMessage {

	public BaseMessage() {
		super();
	}

	public BaseMessage(String code, String description) {
		super();
		this.code = code;
		this.description = description;
	}

	protected String code;

	protected String description;

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

}
