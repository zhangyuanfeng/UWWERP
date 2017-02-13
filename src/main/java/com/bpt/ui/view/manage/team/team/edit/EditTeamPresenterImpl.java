package com.bpt.ui.view.manage.team.team.edit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.CompanyDepartmentService;
import com.bpt.service.CompanyService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class EditTeamPresenterImpl implements EditTeamPresenter {

	private CompanyTeam team;
	private EditTeamView editView;

	@Autowired
	private CompanyTeamService teamService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private CompanyDepartmentService departmentService;

	public EditTeamPresenterImpl(EditTeamView editView) {
		this.editView = editView;
	}

	public void findOne(Integer id) {
		editView.initCompanyCombox(companyService.findAll());
		
		team = teamService.findOne(id);
		
		editView.initTeam(team);
		
		editView.initDepartmentCombox(departmentService.findByCompany(team.getDepartment().getCompany()));
	}

	public boolean isExist() {
		CompanyTeam temp = teamService.findByName(team.getName(), team.getDepartment().getCompany().getId());
		
		if (temp != null && temp.getId() != temp.getId()) {
			return false;
		}
		
		return true;
	}

	@Override
	public void save() {
		if (isExist()) {
			teamService.save(team);
			editView.showInfo(StringConstants.EDIT_SUCESSFUL);
		} else {
			editView.showInfo(StringConstants.TEAM_NAME_ALREADY_EXISTS);
			editView.submitEnable();
		}
	}

	@Override
	public void delete() {

	}

	@Override
	public CompanyTeam getTeam() {
		return team;
	}
	
	@Override
	public void initDepartmentList(Company company) {
		editView.initDepartmentCombox(departmentService.findByCompany(company));
	}
}
