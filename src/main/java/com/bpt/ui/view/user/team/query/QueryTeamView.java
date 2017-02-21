package com.bpt.ui.view.user.team.query;

import java.util.List;

import com.bpt.entity.CompanyTeam;

public interface QueryTeamView {
	
	public void setTeamList(List<CompanyTeam> departmentList);
	
	public void setPresenter(QueryTeamPresenterImpl presenter);

	public QueryTeamPresenterImpl getPresenter();

	public void search();
}