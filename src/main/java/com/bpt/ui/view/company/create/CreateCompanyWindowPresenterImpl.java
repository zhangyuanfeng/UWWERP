package com.bpt.ui.view.company.create;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.service.CompanyService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class CreateCompanyWindowPresenterImpl implements CreateCompanyWindowPresenter {

	@Autowired
	private CompanyService companyService;
	@Autowired
	private ItemGroupService itemGroupService;
	@Autowired
	private ItemService itemService;
	
	private CreateCompanyWindowImpl newCompanyWindow;

	private Company company;
	private Item companyType;
	
	public CreateCompanyWindowPresenterImpl() {

	}

	public CreateCompanyWindowPresenterImpl(CreateCompanyWindowImpl newCompanyWindow) {
		this.newCompanyWindow = newCompanyWindow;
	}

	public Company getCompany() {
		return company;
	}
	
	public Item getCompanyType() {
		return companyType;
	}
	
	public void initNewCompanyWindow() {
		ItemGroup gourpid = itemGroupService.findByName("Company Type");
		
		newCompanyWindow.initCompanyTypeComboBox(itemService.findByItemGroup(gourpid));
	}

	public void newCompany(Company company) {
		if (company.getCompanyCode().isEmpty()) {
			newCompanyWindow.showInfo(StringConstants.COMPANY_CODE_CANNOT_BE_NULL);
			newCompanyWindow.submitEnable();
			return;
		}
		if (companyService.countByCode(company.getCompanyCode()) > 0) {
			newCompanyWindow.showInfo(StringConstants.COMPANY_CODE_ALREADY_EXISTS);
			newCompanyWindow.submitEnable();
			return;
		}
		if (company.getCompanyTypeId() == 0) {
			newCompanyWindow.showInfo(StringConstants.COMPANY_TYPE_CANNOT_BE_NULL);
			newCompanyWindow.submitEnable();
			return;
		}
		if (company.getCompanyName().isEmpty()) {
			newCompanyWindow.showInfo(StringConstants.COMPANY_NAME_CANNOT_BE_NULL);
			newCompanyWindow.submitEnable();
			return;
		}
		if (companyService.countByName(company.getCompanyName()) > 0) {
			newCompanyWindow.showInfo(StringConstants.COMPANY_NAME_ALREADY_EXISTS);
			newCompanyWindow.submitEnable();
			return;
		}

		companyService.save(company);
		newCompanyWindow.submitAfter();
	}
	
	public int countByCompanyCode(String companyCode) {
		return companyService.countByCode(company.getCompanyCode());	
	}
	
	public int countByCompanyName(String companyName) {		
		return companyService.countByName(company.getCompanyName());		
	}

	@Override
	public void initCompanyType(Integer companyTypeId) {
		company = new Company();
		
		companyType = itemService.findById(companyTypeId);
		company.setCompanyTypeId(companyType.getId());
		
		newCompanyWindow.setCompany(company, companyType);
	}
}
