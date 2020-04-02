package com.bpt.ui.view.manage.commodity.commodity.edit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.ItemGroup;
import com.bpt.service.CommodityService;
import com.bpt.service.CompanyService;
import com.bpt.service.CountryService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.service.PortService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class EditCommodityPresenterImpl implements EditCommodityPresenter {
	@Autowired
	private ItemService itemService;
	@Autowired
	private ItemGroupService itemGroupService;
	@Autowired
	private CountryService countryService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private CommodityService commodityService;
	@Autowired
	private PortService portService;

	private EditCommodityView view;

	private Commodity commodity;

	public EditCommodityPresenterImpl(EditCommodityView view) {
		this.view = view;
	}

	public boolean isExist() {
		Commodity temp = commodityService.findByName(commodity.getName());
		if (temp != null && !temp.getId().equals(commodity.getId()))
			return false;
		return true;
	}

	@Override
	public void save() {
		/*
		 * if (isEnableDeal()) { } else { view.showInfo("该商品已经被使用，不能修改");
		 * 
		 * return; }
		 */
		if (isExist()) {
			commodityService.save(commodity);
			view.showInfo(StringConstants.EDIT_SUCESSFUL);
		} else {
			view.showInfo(StringConstants.COMMODITY_NAME_ALREADY_EXISTS);
			view.submitEnable();
		}
	}

	@Override
	public Commodity getCommodity() {
		return commodity;
	}

	@Override
	public void initCommodity(Integer id) {
		commodity = commodityService.findById(id);
		view.initCommodity(commodity);
	}

	public boolean isEnableDeal() {
		return true;
	}

	@Override
	public void initUI() {
		ItemGroup gourpid = itemGroupService.findByName("Commodity Type");
		view.initGroupComboBox(itemService.findByItemGroup(gourpid));
		view.initCountryComboBox(countryService.findAll());
		view.initManufactoryComboBox(companyService.findActiveAll());
		view.initPortComboxBox(portService.findAll());
	}

	@Override
	public Commodity findByCommodity(String name) {
		return commodityService.findByName(name);
	}
}
