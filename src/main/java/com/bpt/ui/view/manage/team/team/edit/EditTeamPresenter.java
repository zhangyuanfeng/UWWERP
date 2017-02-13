package com.bpt.ui.view.manage.team.team.edit;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;

public interface EditTeamPresenter {

	public void findOne(Integer id);
	
	public CompanyTeam getTeam();
	
	public void initDepartmentList(Company company);
	
	public void save();
	
	public void delete();
}
