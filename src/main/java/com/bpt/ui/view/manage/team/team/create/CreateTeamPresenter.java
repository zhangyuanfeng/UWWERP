package com.bpt.ui.view.manage.team.team.create;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;

public interface CreateTeamPresenter {
	
	public void init();
	
	public void initDepartmentList(Company company);
	
	public void submit();
	
	public CompanyTeam getTeam();
}
