package com.bpt.ui.view.manage.pricetemplate.create;

import java.util.List;

import com.bpt.entity.Item;
import com.bpt.entity.PriceComponentDetail;
import com.bpt.entity.PriceTemplate;

public interface CreatePriceTemplateWindow {

	public void setPriceList(List<Item> itemList);
	
	public void setUomTypeList(List<Item> itemList);
	
	public void setPriceTemplate(PriceTemplate priceTemplate);
	
	public void showError(String info);
	
	public void submitAfter();
	
	public void setPriceComponentDetailList(List<PriceComponentDetail> itemList);
}
