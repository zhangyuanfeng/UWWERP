package com.bpt.ui.view.user.edit;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.User;

public interface EditUserPresenter {

	public void save();
	
	public void delete();
	
	public void findOne(Integer id);
	
	public void initDepartmentList(Company company);
	
	public void initTeamList(CompanyDepartment department);
	
	public User getUser();
}
