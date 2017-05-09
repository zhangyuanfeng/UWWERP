package com.bpt.ui.view.company.query;

import com.bpt.entity.Item;

public interface QueryCompanyViewPresneter {
	
	public void initCompanyType(Integer companyTypeId);
	
	public Item getCompanyType();
	
	public void findAll() ;
	
	public void delete(Integer companyId);
	
	public void search(String condition);
	

}
