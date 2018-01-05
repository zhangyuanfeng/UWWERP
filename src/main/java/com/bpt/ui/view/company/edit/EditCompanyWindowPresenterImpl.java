package com.bpt.ui.view.company.edit;

import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BankAccount;
import com.bpt.entity.Company;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.UserCompany;
import com.bpt.service.BankAccountService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.service.UserCompanyService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class EditCompanyWindowPresenterImpl implements EditCompanyWindowPresenter {

	@Autowired
	private CompanyService companyService;
	@Autowired
	private ItemGroupService itemGroupService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private UserCompanyService userCompanyService;
	@Autowired
	private ContractEventFileService contractEventFileService;
	@Autowired
	private BankAccountService bankAccountService;

	private EditCompanyWindow view;

	private Company company;

	public EditCompanyWindowPresenterImpl() {

	}

	public EditCompanyWindowPresenterImpl(EditCompanyWindow view) {
		this.view = view;
	}

	public Company getCompany() {
		return company;
	}

	@Override
	public void save(Set<ContractEventFile> contractEventFileList, List<BankAccount> bankAccounts,
			List<BankAccount> deleteBankAccounts) {
		if (company.getCompanyCode().isEmpty()) {
			view.showInfo(StringConstants.COMPANY_CODE_CANNOT_BE_NULL);
			view.submitEnable();
			return;
		}
		if (company.getCompanyType() == null) {
			view.showInfo(StringConstants.COMPANY_TYPE_CANNOT_BE_NULL);
			view.submitEnable();
			return;
		}
		if (company.getCompanyName().isEmpty()) {
			view.showInfo(StringConstants.COMPANY_NAME_CANNOT_BE_NULL);
			view.submitEnable();
			return;
		}

		companyService.save(company);

		for (ContractEventFile contractEventFile : contractEventFileList) {
			contractEventFile.setEventLinkId(company.getId());
			contractEventFileService.save(contractEventFile);
		}

		for (BankAccount bankAccount : bankAccounts) {
			bankAccountService.save(bankAccount);
		}

		for (BankAccount bankAccount : deleteBankAccounts) {
			bankAccountService.delete(bankAccount);
		}

		// 2017-02-21 BE-47
		UserCompany userCompany = userCompanyService.findByCompany(company);
		if (userCompany != null) {
			userCompany.setCompanyCode(company.getCompanyCode());

			userCompanyService.save(userCompany);
		}

		view.showInfo(StringConstants.EDIT_SUCESSFUL);

		view.submitAfter();
	}

	@Override
	public void initUI() {
		ItemGroup gourpid = itemGroupService.findByName("Company Type");

		view.initCompanyTypeComboBox(itemService.findByItemGroup(gourpid));
	}

	@Override
	public void initCompany(Integer id) {
		company = companyService.findById(id);

		view.initCompany(company);
	}

	@Override
	public Company findByCompanyTypeAndCompanyName(Item companyType, String companyName) {

		return companyService.findByCompanyTypeAndCompanyName(companyType, companyName);
	}

	@Override
	public Company findByCompanyCode(String companyCode) {
		return companyService.findByCode(companyCode);
	}

	@Override
	public Company findByCompanyTypeAndCode(Item companyType, String code) {
		return companyService.findByCompanyTypeAndCode(companyType, code);
	}

	@Override
	public List<ContractEventFile> findByTypeAndId(Company company, String type) {
		return contractEventFileService.findByEventLinkTypeAndEventLinkId(type, company.getId());
	}

	@Override
	public List<BankAccount> findByCompany(Company company) {
		return bankAccountService.findByCompany(company);
	}

}
