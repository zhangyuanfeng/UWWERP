package com.bpt.ui.view.manage.price.edit;

import java.util.List;

import com.bpt.entity.Item;
import com.bpt.entity.PriceComponentDetail;

public interface EditPriceView {

	public void showError(String info);
	
	public void init(Integer id);
	
	public void back();

	public void setPriceComponentDetail(PriceComponentDetail priceComponentDetail);
	
	public void setItemList(List<Item> ItemList);
	
	public void setUomTypeList(List<Item> ItemList);
}
