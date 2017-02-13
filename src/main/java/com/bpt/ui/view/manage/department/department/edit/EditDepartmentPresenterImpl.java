package com.bpt.ui.view.manage.department.department.edit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.CompanyDepartment;
import com.bpt.service.CompanyDepartmentService;
import com.bpt.service.CompanyService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class EditDepartmentPresenterImpl implements EditDepartmentPresenter {

	private CompanyDepartment department;
	private EditDepartmentView editView;

	@Autowired
	private CompanyDepartmentService departmentService;
	@Autowired
	private CompanyService companyService;

	public EditDepartmentPresenterImpl(EditDepartmentView editView) {
		this.editView = editView;
	}

	public void findOne(Integer id) {
		editView.initCompanyCombox(companyService.findAll());
		
		department = departmentService.findOne(id);
		
		editView.initDepartment(department);
	}

	public boolean isExist() {
		CompanyDepartment temp = departmentService.findByName(department.getName(), department.getCompany().getId());
		
		if (temp != null && temp.getId() != temp.getId()) {
			return false;
		}
		
		return true;
	}

	@Override
	public void save() {
		if (isExist()) {
			departmentService.save(department);
			editView.showInfo(StringConstants.EDIT_SUCESSFUL);
		} else {
			editView.showInfo(StringConstants.DEPARTMENT_NAME_ALREADY_EXISTS);
			editView.submitEnable();
		}
	}

	@Override
	public void delete() {

	}

	@Override
	public CompanyDepartment getDepartment() {
		return department;
	}
}
