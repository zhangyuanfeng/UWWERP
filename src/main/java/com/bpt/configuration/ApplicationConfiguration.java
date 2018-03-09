package com.bpt.configuration;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;

import com.bpt.entity.Company;
import com.bpt.listener.AutowireHelper;
import com.bpt.service.CompanyService;

@ConfigurationProperties(prefix = "application")
public class ApplicationConfiguration {

	private String defaultIntLE;
	private String equivalentIntLe;
	@Autowired
	private CompanyService companySvc;
	
	public void setEquivalentIntLe(String equivalentIntLe) {
		this.equivalentIntLe = equivalentIntLe;
	}

	public Company getDefaultIntLE() {
		if(companySvc == null){
			AutowireHelper.autowire(this, this.companySvc);
		}
		
		return companySvc.findByCode(defaultIntLE);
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
