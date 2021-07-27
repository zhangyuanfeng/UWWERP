package com.bpt.ui.view.manage.commodity.commodity.create;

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
public class CreateCommodityPresenterImpl implements CreateCommodityPresenter {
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

	private Commodity commodity;

	private CreateCommodityWindow view;

	public CreateCommodityPresenterImpl(CreateCommodityWindow view) {
		this.view = view;
	}

	@Override
	public void submit() {
		if (commodityService.findByName(commodity.getName()) == null) {
			commodityService.save(commodity);
			view.submitAfter();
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
	public void init() {
		commodity = new Commodity();
		view.setCommodity(commodity);
		
		ItemGroup gourpid = itemGroupService.findByName(StringConstants.Commodity_Type);
		view.initGroupComboBox(itemService.findByItemGroup(gourpid));
		view.initCountryComboBox(countryService.findAll());
		view.initManufactoryComboBox(companyService.findActiveAll());
		view.initPortComboxBox(portService.findAll());
		view.initDescComboBox(commodityService.findAllCommodityGroup());
	}
	
	@Override
	public Commodity findByCommodity(String name) {
		return commodityService.findByName(name);
	}
}
