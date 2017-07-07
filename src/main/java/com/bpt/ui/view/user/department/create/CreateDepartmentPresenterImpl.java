package com.bpt.ui.view.user.department.create;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.CompanyDepartment;
import com.bpt.service.CompanyDepartmentService;
import com.bpt.service.UserCompanyService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class CreateDepartmentPresenterImpl implements CreateDepartmentPresenter {

	private CompanyDepartment department;
	private CreateDepartmentWindow view;

	@Autowired
	private CompanyDepartmentService departmentService;
	@Autowired
	private UserCompanyService userCompanyService;

	public CreateDepartmentPresenterImpl(CreateDepartmentWindow view) {
		this.view = view;
	}

	@Override
	public void init() {
		// 2017-02-21 BE-47
		view.setCompanyList(userCompanyService.findCompany());
		
		department = new CompanyDepartment();
		view.setDepartment(department);
	}

	@Override
	public void submit() {
		if (departmentService.findByName(department.getName(), department.getCompany().getId()) != null) {
			view.showInfo(StringConstants.DEPARTMENT_NAME_ALREADY_EXISTS);
			view.submitEnable();
			
			return ;
		}
		
		if (!checkedCodeUnique(department.getDepartmentCode())) {
			view.showInfo(StringConstants.DEPARTMENT_CODE_ALREADY_EXISTS);
			view.submitEnable();
			
			return ;
		}
		
		departmentService.save(department);
		view.submitAfter();
	}

	@Override
	public CompanyDepartment getDepartment() {
		return this.department;
	}

	@Override
	public boolean checkedCodeUnique(String code) {
		if (departmentService.countByCode(code) == 0) {
			return true;
		}
		
		return false;
	}
}
