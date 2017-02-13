package com.bpt.ui.view.manage.team.team.create;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.service.CompanyDepartmentService;
import com.bpt.service.CompanyService;
import com.bpt.service.CompanyTeamService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class CreateTeamPresenterImpl implements CreateTeamPresenter {

	private CompanyTeam team;
	private CreateTeamWindow view;

	@Autowired
	private CompanyTeamService teamService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private CompanyDepartmentService departmentService;

	public CreateTeamPresenterImpl(CreateTeamWindow view) {
		this.view = view;
	}

	@Override
	public void init() {
		view.setCompanyList(companyService.findAll());
		
		team = new CompanyTeam();
		view.setTeam(team);
	}
	
	public void initDepartmentList(Company company) {
		view.setDepartmentList(departmentService.findByCompany(company));
	}

	@Override
	public void submit() {
		if (teamService.findByName(team.getName(), team.getDepartment().getCompany().getId()) == null) {
			teamService.save(team);
			view.submitAfter();
		} else {
			view.showInfo(StringConstants.TEAM_NAME_ALREADY_EXISTS);
			view.submitEnable();
		}
	}

	@Override
	public CompanyTeam getTeam() {
		return this.team;
	}
}
