package com.bpt.ui.view.company.edit.info;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.service.CompanyService;
import com.bpt.service.ItemService;

@Component
@Scope("prototype")
public class CompanyInfoViewPresenter {

	@Autowired
	private CompanyService companyService;
	@Autowired
	private ItemService itemService;

	private CompanyInfoView companyInfoView;

	private Company company;
	private Item companyType;

	public CompanyInfoViewPresenter() {

	}

	public CompanyInfoViewPresenter(CompanyInfoView companyInfoView) {
		this.companyInfoView = companyInfoView;
	}

	public void findOne(Integer companyId) {
		company = companyService.findById(companyId);
		companyType = itemService.findById(company.getCompanyTypeId());
		
		companyInfoView.initCompanyInfo(company, companyType);
	}

	public Company getCompany() {
		return company;
	}
	
	public Item getCompanyType() {
		return companyType;
	}

	/**
	 * 更新客户信息
	 */
	public void updateCompany() {
		company = companyService.findById(company.getId());
		companyType = itemService.findById(company.getCompanyTypeId());
		
		companyInfoView.initCompanyInfo(company, companyType);
	}
}
