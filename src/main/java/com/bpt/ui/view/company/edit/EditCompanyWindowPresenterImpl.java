package com.bpt.ui.view.company.edit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.ItemGroup;
import com.bpt.service.CompanyService;
import com.bpt.service.ItemService;

@Component
@Scope("prototype")
public class EditCompanyWindowPresenterImpl implements EditCompanyWindowPresenter {

	@Autowired
	private CompanyService companyService;
	@Autowired
	private ItemService itemService;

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


	public void save() {
		companyService.save(company);
		view.submitAfter();
	}

	@Override
	public void initUI() {
		ItemGroup gourpid = new ItemGroup();
		gourpid.setId(1);
		gourpid.setGroupName("Company Type");
		
		view.initCompanyTypeComboBox(itemService.findByItemGroup(gourpid));
	}

	@Override
	public void initCompany(Integer id) {
		company = companyService.findById(id);
	}
	
	@Override
	public Company findByCompanyName(String companyName){
		return companyService.findByCompanyName(companyName);
	}
}
