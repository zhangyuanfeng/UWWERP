package com.bpt.ui.view.manage.department.department.create;

import com.bpt.entity.CompanyDepartment;

public interface CreateDepartmentPresenter {
	
	public void init();
	
	public void submit();
	
	public CompanyDepartment getDepartment();
}
