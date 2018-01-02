package com.bpt.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ApiConfiguration {

	@Value("${api.database.current.name}")
	private String currentDatabaseName;

	@Value("${api.database.target.name}")
	private String targetDatabaseName;

	@Value("${api.database.target.ip}")
	private String targetDatabaseIP;

	@Value("${api.database.target.port}")
	private String targetDatabasePort;

	public String getCurrentDatabaseName() {
		return currentDatabaseName;
	}

	public void setCurrentDatabaseName(String currentDatabaseName) {
		this.currentDatabaseName = currentDatabaseName;
	}

	public String getTargetDatabaseName() {
		return targetDatabaseName;
	}

	public void setTargetDatabaseName(String targetDatabaseName) {
		this.targetDatabaseName = targetDatabaseName;
	}

	public String getTargetDatabaseIP() {
		return targetDatabaseIP;
	}

	public void setTargetDatabaseIP(String targetDatabaseIP) {
		this.targetDatabaseIP = targetDatabaseIP;
	}

	public String getTargetDatabasePort() {
		return targetDatabasePort;
	}

	public void setTargetDatabasePort(String targetDatabasePort) {
		this.targetDatabasePort = targetDatabasePort;
	}

}
