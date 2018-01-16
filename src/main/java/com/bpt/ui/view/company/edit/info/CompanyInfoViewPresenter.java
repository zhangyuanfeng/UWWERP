package com.bpt.ui.view.company.edit.info;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BankAccount;
import com.bpt.entity.Company;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.Item;
import com.bpt.service.BankAccountService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractEventFileService;
import com.constant.ItemConstants;

@Component
@Scope("prototype")
public class CompanyInfoViewPresenter {

	@Autowired
	private CompanyService companyService;
	@Autowired
	private ContractEventFileService contractEventFileService;
	@Autowired
	private  BankAccountService bankAccountService;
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
		
		companyInfoView.initCompanyInfo(company);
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
		
		companyInfoView.initCompanyInfo(company);
	}
	
	public List<ContractEventFile> findByTypeAndId(Company company,String type){
		return contractEventFileService.findByEventLinkTypeAndEventLinkId(type, company.getId());
		
	}
	
	public List<BankAccount> findByCompany(Company company){
		return bankAccountService.findByCompany(company);
	}

}
