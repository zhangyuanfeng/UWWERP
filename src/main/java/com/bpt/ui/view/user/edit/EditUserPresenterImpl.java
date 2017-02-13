package com.bpt.ui.view.user.edit;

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
public class EditUserPresenterImpl implements EditUserPresenter {

	private User user;
	private EditUserView editUserView;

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

	public EditUserPresenterImpl(EditUserView editUserView) {
		this.editUserView = editUserView;
	}

	public void findOne(Integer id) {
		ItemGroup itemGroup = itemGroupService.findByName("User Role");
		
		editUserView.initRole(itemService.findByItemGroup(itemGroup));
		
		editUserView.initCompanyList(companyService.findAll());
		
		user = userService.findById(id);
		
		editUserView.initUser(user);
		
		if (user.getTeam() != null) {
			editUserView.initDepartmentList(departmentService.findByCompany(user.getTeam().getDepartment().getCompany()));
			editUserView.initTeamList(teamService.findByDepartment(user.getTeam().getDepartment()));
		}
	}
	
	public void initDepartmentList(Company company) {
		editUserView.initDepartmentList(departmentService.findByCompany(company));
	}
	
	public void initTeamList(CompanyDepartment department) {
		editUserView.initTeamList(teamService.findByDepartment(department));
	}

	public boolean isExist() {
		User temp = userService.findByUserid(user.getUserid());
		
		if (temp != null && temp.getId() != temp.getId()) {
			return false;
		}
		
		return true;
	}

	@Override
	public void save() {
		if (isExist()) {
			userService.save(user);
			editUserView.showInfo(StringConstants.EDIT_SUCESSFUL);
			
			editUserView.submitAfter();
		} else {
			editUserView.showInfo(StringConstants.USER_ACCOUNT_ALREADY_EXISTS);
			editUserView.submitEnable();
		}
	}

	@Override
	public void delete() {

	}

	@Override
	public User getUser() {
		return user;
	}
}
