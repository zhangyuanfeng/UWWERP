package com.bpt.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "application")
public class ApplicationConfiguration {

	private String defaultIntLE;

	public String getDefaultIntLE() {
		return defaultIntLE;
	}

	public void setDefaultIntLE(String defaultIntLE) {
		this.defaultIntLE = defaultIntLE;
	}
	
}
