package com.bpt.ui.view.manage.department.department.edit;

import com.bpt.entity.CompanyDepartment;

public interface EditDepartmentPresenter {

	public void findOne(Integer id);
	
	public CompanyDepartment getDepartment();
	
	public void save();
	
	public void delete();
}
