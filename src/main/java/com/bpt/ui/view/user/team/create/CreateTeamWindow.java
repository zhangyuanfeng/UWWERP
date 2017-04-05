package com.bpt.ui.view.user.team.create;

import java.util.List;
import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.UserCompany;

public interface CreateTeamWindow {
	public void setUserCompanyList(List<UserCompany> companyList);
	
	public void setDepartmentList(List<CompanyDepartment> departmentList);

	public void showInfo(String info);

	public void setTeam(CompanyTeam team);

	public void submitAfter();
	
	public void submitEnable();
}
