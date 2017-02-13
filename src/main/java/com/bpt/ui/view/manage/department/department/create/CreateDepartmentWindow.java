package com.bpt.ui.view.manage.department.department.create;

import java.util.List;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;

public interface CreateDepartmentWindow {
	public void setCompanyList(List<Company> companyList);

	public void showInfo(String info);

	public void setDepartment(CompanyDepartment department);

	public void submitAfter();
	
	public void submitEnable();
}
