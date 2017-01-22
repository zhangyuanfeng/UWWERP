package com.bpt.ui.view.company;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;

@Component
@Scope("prototype")
public class CompanyTypePresenter {
	@SuppressWarnings("unused")
	private CompanyTypeView companyTypeView;
	
	public CompanyTypePresenter() {

	}
	public CompanyTypePresenter(CompanyTypeView companyTypeView) {
		this.companyTypeView = companyTypeView;
	}
	
	@Autowired
	private ItemGroupService itemGroupService;
	@Autowired
	private ItemService itemService;


	public List<Item> CompanyTypeList() {
		ItemGroup itemGroup = itemGroupService.findByName("Company Type");
		
		return itemService.findByItemGroup(itemGroup);
	}
}
