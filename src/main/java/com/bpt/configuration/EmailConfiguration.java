package com.bpt.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "email")
public class EmailConfiguration {

	// mail.smtp.host
	private String host;

	// mail.smtp.port
	private String port;

	// mail.smtp.auth
	private String auth;

	// userName
	private String userName;

	// password
	private String password;
	
	// userName
	private String systemuserName;
	
	// userName
	private String systempassword;

	private String systemuserName;
	
	private String systempassword;
	
	
	public String getPort() {
		return port;
	}

	public void setPort(String port) {
		this.port = port;
	}

	public String getAuth() {
		return auth;
	}

	public void setAuth(String auth) {
		this.auth = auth;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getHost() {
		return host;
	}

	public void setHost(String host) {
		this.host = host;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public String getSystemuserName() {
		return systemuserName;
	}

	public void setSystemuserName(String systemuserName) {
		this.systemuserName = systemuserName;
	}

	public String getSystempassword() {
		return systempassword;
	}

	public void setSystempassword(String systempassword) {
		this.systempassword = systempassword;
	}

	
}
