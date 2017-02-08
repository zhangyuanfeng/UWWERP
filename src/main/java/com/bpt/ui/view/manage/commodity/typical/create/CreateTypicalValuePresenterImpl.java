package com.bpt.ui.view.manage.commodity.typical.create;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.CommodityTypicalValue;
import com.bpt.service.CommodityService;
import com.bpt.service.CommodityTypicalValueService;
import com.bpt.service.PriceComponentService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class CreateTypicalValuePresenterImpl implements CreateTypicalValuePresenter {
	
	private CommodityTypicalValue typicalValue;
	
	private CreateTypicalValueWindow view;
	
	@Autowired
	private CommodityTypicalValueService typicalValueService;
	@Autowired
	private CommodityService commodityService;
	@Autowired
	private PriceComponentService priceComponentService;

	public CreateTypicalValuePresenterImpl(CreateTypicalValueWindow view) {
		this.view = view;
	}

	@Override
	public void submit() {
		if (typicalValueService.findByTypicalValue(typicalValue) == null) {
			typicalValueService.save(typicalValue);
			view.submitAfter();
		} else {
			view.showInfo(StringConstants.TYPICALVALUE_ALREADY_EXISTS);
			view.submitEnable();
		}
	}

	@Override
	public CommodityTypicalValue getTypicalValue() {
		return typicalValue;
	}

	@Override
	public void init() {
		typicalValue = new CommodityTypicalValue();
		
		view.initCommodity(commodityService.findAll());
		view.initPriceComponent(priceComponentService.findAll());
		view.setTypicalValue(typicalValue);
	}

	@Override
	public CommodityTypicalValue findByTypicalValue(CommodityTypicalValue typicalValue) {
		return typicalValueService.findByTypicalValue(typicalValue);
	}
}
