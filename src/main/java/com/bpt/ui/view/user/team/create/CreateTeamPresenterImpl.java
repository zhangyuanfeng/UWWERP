package com.bpt.ui.view.user.team.create;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.UserCompany;
import com.bpt.service.CompanyDepartmentService;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.UserCompanyService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class CreateTeamPresenterImpl implements CreateTeamPresenter {

	private CompanyTeam team;
	private CreateTeamWindow view;

	@Autowired
	private CompanyTeamService teamService;
	@Autowired
	private UserCompanyService userCompanyService;
	@Autowired
	private CompanyDepartmentService departmentService;
	@Autowired
	private CompanyTeamService companyTeamService;

	public CreateTeamPresenterImpl(CreateTeamWindow view) {
		this.view = view;
	}

	@Override
	public void init() {
		view.setUserCompanyList(userCompanyService.findAll());
		
		team = new CompanyTeam();
		view.setTeam(team);
	}
	
	public void initDepartmentList(UserCompany userCompany) {
		view.setDepartmentList(departmentService.findByCompanyId(userCompany.getCompany().getId()));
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
	/**
	 *  保存时自动生成cost_center (逻辑是 Department.department_code + 两位数的流水号)
	 */
	@Override
	public String CostCenterCode(CompanyDepartment department){
		int count = companyTeamService.CountByDepartment(department)+1;
		String code;
		if(count<10){
			code = department.getDepartmentCode()+"0"+count;
		}else{
			code = department.getDepartmentCode()+count;
		}
		return code;
		
	}
}
