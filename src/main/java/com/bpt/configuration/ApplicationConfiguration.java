package com.bpt.configuration;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "application")
public class ApplicationConfiguration {

	private String defaultIntLE;
	private String equivalentIntLe;
	
	public void setEquivalentIntLe(String equivalentIntLe) {
		this.equivalentIntLe = equivalentIntLe;
	}

	public String getDefaultIntLE() {
		return defaultIntLE;
	}

	public void setDefaultIntLE(String defaultIntLE) {
		this.defaultIntLE = defaultIntLE;
	}
	
	public List<String> getEquivalentIntLe(){
		ArrayList<String> ret = new ArrayList<String>();
		
		if(!this.equivalentIntLe.isEmpty()){
			String[] sp = this.equivalentIntLe.split(",");
			for(String s:sp){
				ret.add(s);
			}
		}
		
		return ret;
	}
}
