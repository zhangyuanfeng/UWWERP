package com.bpt.ui.view.user.department.create;

import com.bpt.entity.CompanyDepartment;

public interface CreateDepartmentPresenter {
	
	public void init();
	
	public void submit();
	
	public CompanyDepartment getDepartment();
	
	public boolean checkedCodeUnique(String code);
}
