package com.bpt.ui.view.manage.pricetemplate.edit;

import com.bpt.entity.Item;
import com.bpt.entity.PriceTemplate;

public interface EditPriceTemplatePresenter {
	
	public PriceTemplate getPriceTemplate();
	
	public void init(Integer id);
	
	public void commit();
	
	public void delete();
	
	public void initpriceComponentDetail(Item item);

}
