package com.bpt.ui.view.manage.commodity.commodity.edit.typical;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.CommodityTypicalValue;
import com.bpt.service.CommodityTypicalValueService;
import com.bpt.service.PriceIndexService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class SaveTypicalValuePresenter {

	@Autowired
	private PriceIndexService priceComponentService;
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

			if (!ObjectUtils.isEmpty(typicalValue.getStandardValue()))
				typicalValueWindow.setStandardValue(typicalValue.getStandardValue().toString());
			if (!ObjectUtils.isEmpty(typicalValue.getMaxValue()))
				typicalValueWindow.setMaxVal(typicalValue.getMaxValue().toString());
			if (!ObjectUtils.isEmpty(typicalValue.getMinValue()))
				typicalValueWindow.setMinVal(typicalValue.getMinValue().toString());
		}
	}

	public void submit(CommodityTypicalValue typicalValue) {
		if (typicalValue.getId() != null) { // 编辑

		}
		if (typicalValueService.findByTypicalValue(typicalValue) == null) {
			typicalValueService.save(typicalValue);
			typicalValueWindow.submitAfter();
		} else {
			typicalValueWindow.showInfo(StringConstants.TYPICALVALUE_ALREADY_EXISTS);
			typicalValueWindow.submitAfter();
		}
	}

	public void save(CommodityTypicalValue typicalValue) {
		typicalValueService.save(typicalValue);
		typicalValueWindow.submitAfter();
	}

	public void updatePriceComponentList() {
		typicalValueWindow.updatePriceComponentList(priceComponentService.findAll());
		;
	}
}
