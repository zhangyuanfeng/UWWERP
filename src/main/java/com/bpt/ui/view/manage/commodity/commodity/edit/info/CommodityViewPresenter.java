package com.bpt.ui.view.manage.commodity.commodity.edit.info;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.service.CommodityService;
import com.bpt.service.CommodityTypicalValueService;

@Component
@Scope("prototype")
public class CommodityViewPresenter {

	@Autowired
	private CommodityService commodityService;
	@Autowired
	private CommodityTypicalValueService typicalValueService;

	private CommodityInfoView commodityInfoView;

	private Commodity commodity;

	public CommodityViewPresenter() {

	}

	public CommodityViewPresenter(CommodityInfoView commodityInfoView) {
		this.commodityInfoView = commodityInfoView;
	}

	public void delete(CommodityTypicalValue typicalValue) {
		/*if(!typicalValueService.findByCommodity(type).findByContactPerson(contactPerson)){
			NotificationUtil.error("该联系人有洽谈历史，不能删除");
			return;
		}else{
			updateContactPerson();
		}
*/
	}

	public Commodity getCommodity() {
		return commodity;
	}
	
	public void findOne(Integer commodityId) {
		commodity = commodityService.findById(commodityId);
		
		commodityInfoView.initCommodityInfo(commodity);
		updateTypicalValueList();
	}

	public void updateCommodity() {
		commodity = commodityService.findById(commodity.getId());
		commodityInfoView.initCommodityInfo(commodity);
	}

	public void updateTypicalValueList() {
		commodityInfoView.initTypicalValueList(typicalValueService.findByCommodity(commodity));
	}

	public void deleteTypicalValue(CommodityTypicalValue typicalValue) {
		typicalValueService.delete(typicalValue);
		commodityInfoView.initTypicalValueList(typicalValueService.findByCommodity(commodity));
	}
}
