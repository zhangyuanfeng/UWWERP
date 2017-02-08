package com.bpt.ui.view.manage.commodity.typical.edit;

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
public class EditTypicalValuePresenterImpl implements EditTypicalValuePresenter {

	private CommodityTypicalValue typicalValue;
	
	private EditTypicalValueView view;
	
	@Autowired
	private CommodityTypicalValueService typicalValueService;
	@Autowired
	private CommodityService commodityService;
	@Autowired
	private PriceComponentService priceComponentService;
	
	public EditTypicalValuePresenterImpl(EditTypicalValueView view) {
		this.view = view;
	}

	public boolean isExist() {
		CommodityTypicalValue temp = typicalValueService.findByTypicalValue(typicalValue);
		if (temp != null && temp.getId() != typicalValue.getId())
			return false;
		return true;
	}

	@Override
	public void submit() {
/*		if (isEnableDeal()) {
		} else {
			view.showInfo("该商品已经被使用，不能修改");
		}
*/		
		if (isExist()) {
			typicalValueService.save(typicalValue);
			view.showInfo(StringConstants.EDIT_SUCESSFUL);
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
	public void init(Integer id) {
		typicalValue = typicalValueService.findById(id);
		
		view.initCommodity(commodityService.findAll());
		view.initPriceComponent(priceComponentService.findAll());
		view.setTypicalValue(typicalValue);
	}

	@Override
	public void delete() {
/*		if (isEnableDeal()) {
		} else {
			view.showInfo("该字段已经被使用，不能删除");
		}
*/	
		typicalValueService.delete(typicalValue);
		view.goBack();
	}

	public boolean isEnableDeal() {
		return true;
	}

	@Override
	public CommodityTypicalValue findByTypicalValue(CommodityTypicalValue typicalValue) {
		return typicalValueService.findByTypicalValue(typicalValue);
	}
}
