package com.bpt.ui.view.company.query;

public interface QueryCompanyViewPresneter {
	
	public void findAll() ;
	
	public void delete(Integer companyId);
	
	public void search(String condition);

}
