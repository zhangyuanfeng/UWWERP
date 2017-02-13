package com.bpt.ui.view.manage.department.department.edit;

import java.util.List;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;

public interface EditDepartmentView {
	
	public void init(Integer id);
	
	public void initDepartment(CompanyDepartment department);
	
	public void initCompanyCombox(List<Company> companyList);
	
	public void  back();
	
	public void showInfo(String info);
	
	public void submitEnable();
}
