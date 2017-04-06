package com.bpt.ui.view.user.company.query;

import com.bpt.entity.UserCompany;

public interface QueryUserCompanyViewPresneter {
	
	public void findAll() ;
	
	public void search(String condition);
	
	public void delete(UserCompany elementData);
}
