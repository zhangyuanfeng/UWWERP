package com.bpt.ui.view.user.create;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.User;
import com.bpt.service.CompanyDepartmentService;
import com.bpt.service.CompanyService;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.service.UserService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class CreateUserPresenterImpl implements CreateUserPresenter {

	private User user;
	private CreateUserWindow view;

	@Autowired
	private UserService userService;
	@Autowired
	private ItemGroupService itemGroupService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private CompanyDepartmentService departmentService;
	@Autowired
	private CompanyTeamService teamService;

	public CreateUserPresenterImpl(CreateUserWindow view) {
		this.view = view;
	}

	@Override
	public void init() {
		ItemGroup itemGroup = itemGroupService.findByName("User Role");
		
		view.setRole(itemService.findByItemGroup(itemGroup));
		
		view.setCompanyList(companyService.findAll());
		
		user = new User();
		
		view.setUser(user);
	}
	
	public void initDepartmentList(Company company) {
		view.setDepartmentList(departmentService.findByCompany(company));
	}
	
	public void initTeamList(CompanyDepartment department) {
		view.setTeamList(teamService.findByDepartment(department));
	}

	@Override
	public void submit() {
		if (userService.findByUserid(user.getUserid()) == null) {
			userService.save(user);
			view.submitAfter();
		} else {
			view.showInfo(StringConstants.USER_ACCOUNT_ALREADY_EXISTS);
			view.submitEnable();
		}
	}

	@Override
	public User getUser() {
		return this.user;
	}
}
