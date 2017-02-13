package com.bpt.ui.view.manage.team.team.edit;

import java.util.List;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;

public interface EditTeamView {
	
	public void init(Integer id);
	
	public void initTeam(CompanyTeam team);
	
	public void initCompanyCombox(List<Company> companyList);
	
	public void initDepartmentCombox(List<CompanyDepartment> departmentList);
	
	public void  back();
	
	public void showInfo(String info);
	
	public void submitEnable();
}
