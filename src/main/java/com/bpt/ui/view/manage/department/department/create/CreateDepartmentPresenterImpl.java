package com.bpt.ui.view.manage.department.department.create;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.CompanyDepartment;
import com.bpt.service.CompanyDepartmentService;
import com.bpt.service.CompanyService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class CreateDepartmentPresenterImpl implements CreateDepartmentPresenter {

	private CompanyDepartment department;
	private CreateDepartmentWindow view;

	@Autowired
	private CompanyDepartmentService departmentService;
	@Autowired
	private CompanyService companyService;

	public CreateDepartmentPresenterImpl(CreateDepartmentWindow view) {
		this.view = view;
	}

	@Override
	public void init() {
		view.setCompanyList(companyService.findAll());
		
		department = new CompanyDepartment();
		view.setDepartment(department);
	}

	@Override
	public void submit() {
		if (departmentService.findByName(department.getName(), department.getCompany().getId()) == null) {
			departmentService.save(department);
			view.submitAfter();
		} else {
			view.showInfo(StringConstants.DEPARTMENT_NAME_ALREADY_EXISTS);
			view.submitEnable();
		}
	}

	@Override
	public CompanyDepartment getDepartment() {
		return this.department;
	}
}
