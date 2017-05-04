package com.bpt.ui.view.manage.price.create;

import java.util.List;

import com.bpt.entity.Item;
import com.bpt.entity.PriceComponentDetail;


public interface CreatePriceWindow {
	
	public void setPrice(PriceComponentDetail priceComponentDetail);

	public void showError(String info);
	
	public void submitAfter();
	
	public void setPriceComponentTypeList(List<Item>  ItemList);
	
	public void setUomTypeList(List<Item>  ItemList);

}
