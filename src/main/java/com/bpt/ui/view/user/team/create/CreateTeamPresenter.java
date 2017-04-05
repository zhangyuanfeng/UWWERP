package com.bpt.ui.view.user.team.create;

import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.UserCompany;

public interface CreateTeamPresenter {
	
	public void init();
	
	public void initDepartmentList(UserCompany userCompany);
	
	public void submit();
	
	public CompanyTeam getTeam();
	
	public String CostCenterCode(CompanyDepartment department);
}
