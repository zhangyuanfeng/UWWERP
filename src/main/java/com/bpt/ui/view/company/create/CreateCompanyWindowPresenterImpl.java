package com.bpt.ui.view.company.create;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.ItemGroup;
import com.bpt.service.CompanyService;
import com.bpt.service.ItemService;

@Component
@Scope("prototype")
public class CreateCompanyWindowPresenterImpl implements CreateCompanyWindowPresenter {

	@Autowired
	private CompanyService companyService;
	@Autowired
	private ItemService itemService;
	
	private CreateCompanyWindowImpl newCompanyWindow;

	private Company company;
	
	public CreateCompanyWindowPresenterImpl() {

	}

	public CreateCompanyWindowPresenterImpl(CreateCompanyWindowImpl newCompanyWindow) {
		this.newCompanyWindow = newCompanyWindow;
		company = new Company();
	}

	public Company getCompany() {
		return company;
	}
	
	/**
	 * 初始化新增客户界面
	 */
	public void initNewCompanyWindow() {
		ItemGroup gourpid = new ItemGroup();
		gourpid.setId(1);
		gourpid.setGroupName("Company Type");
		
		newCompanyWindow.initCompanyTypeComboBox(itemService.findByItemGroup(gourpid));
	}

	public void newCompany(Company company) {
		if (company.getCompanyName().isEmpty()) {
			newCompanyWindow.showError("名称不能为空");
			newCompanyWindow.submitEnable();
			return;
		}
		if (companyService.countByCompanyName(company.getCompanyName()) > 0) {
			newCompanyWindow.showError("客户已存在");
			newCompanyWindow.submitEnable();
			return;
		}
		if (company.getCompanyTypeId() > 0) {
			newCompanyWindow.showError("类型不能为空");
			newCompanyWindow.submitEnable();
			return;
		}

		newCompanyWindow.submitAfter();
	}
	
	public int countByCompanyName(String companyName) {		
		return companyService.countByCompanyName(company.getCompanyName());		
	}
}
