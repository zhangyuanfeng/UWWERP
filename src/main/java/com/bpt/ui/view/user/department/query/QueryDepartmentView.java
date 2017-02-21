package com.bpt.ui.view.user.department.query;

import java.util.List;

import com.bpt.entity.CompanyDepartment;

public interface QueryDepartmentView {
	
	public void setDepartmentList(List<CompanyDepartment> departmentList);
	
	public void setPresenter(QueryDepartmentPresenterImpl presenter);

	public QueryDepartmentPresenterImpl getPresenter();

	public void search();
}