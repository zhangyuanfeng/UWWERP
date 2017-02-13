package com.bpt.ui.view.manage.team.team.create;

import java.util.List;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;

public interface CreateTeamWindow {
	public void setCompanyList(List<Company> companyList);
	
	public void setDepartmentList(List<CompanyDepartment> departmentList);

	public void showInfo(String info);

	public void setTeam(CompanyTeam team);

	public void submitAfter();
	
	public void submitEnable();
}
