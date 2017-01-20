package com.bpt.ui.view.manage.commodity.commodity.edit.typical;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.CommodityTypicalValue;
import com.bpt.service.CommodityTypicalValueService;
import com.bpt.service.PriceComponentService;
import com.bpt.ui.view.manage.commodity.commodity.edit.info.CommodityInfoView;
import com.constant.StringConstants;
import com.vaadin.ui.UI;

@Component
@Scope("prototype")
public class SaveTypicalValuePresenter {

	@Autowired
	private PriceComponentService priceComponentService;
	@Autowired
	private CommodityTypicalValueService typicalValueService;

	private SaveOrUpdateTypicalValueWindow typicalValueWindow;

	private CommodityTypicalValue typicalValue;

	public SaveTypicalValuePresenter() {

	}

	public SaveTypicalValuePresenter(SaveOrUpdateTypicalValueWindow typicalValueWindow) {
		this.typicalValueWindow = typicalValueWindow;
		typicalValueWindow.setPresenter(this);
	}

	public CommodityTypicalValue getCommodityTypicalValue() {
		return typicalValue;
	}

	public void open(CommodityTypicalValue typicalValue) {
		this.typicalValue = typicalValue;
		// 先初始化数据
		typicalValueWindow.updatePriceComponentList(priceComponentService.findAll());
		
		// 新增
		if (typicalValue.getId() == null) {
			typicalValueWindow.setCaption(StringConstants.ADD_TYPICALVALUE);
		} else {// 编辑
			typicalValueWindow.setCaption(StringConstants.EDIT_TYPICALVALUE);
			typicalValueWindow.setPriceComponent(typicalValue.getPriceComponent());
			typicalValueWindow.setStandardValue(typicalValue.getStandardValue().toString());
		}
	}

	public void submit(CommodityTypicalValue typicalValue) {
		typicalValueService.save(typicalValue);
		typicalValueWindow.submitAfter();
	}

	public void updatePriceComponentList() {
		typicalValueWindow.updatePriceComponentList(priceComponentService.findAll());;
	}

	public void save(CommodityTypicalValue typicalValue) {
		typicalValueService.save(typicalValue);
		CommodityInfoView commodityInfoView = (CommodityInfoView) UI.getCurrent().getNavigator().getCurrentView();
		commodityInfoView.getPresenter().updateTypicalValueList();
	}

}
