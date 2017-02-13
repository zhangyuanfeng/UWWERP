package com.bpt.ui.view.user.create;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.User;

public interface CreateUserPresenter {
	
	public void init();
	
	public void initDepartmentList(Company company);
	
	public void initTeamList(CompanyDepartment department);
	
	public void submit();
	
	public User getUser();
}
