package com.bpt.ui.view.manage.pricetemplate.create;

import com.bpt.entity.Item;
import com.bpt.entity.PriceTemplate;

public interface CreatePriceTemplatePresenter {

	public void init();
	
	public void submit();
	
	public PriceTemplate getPriceTemplate();
	
	public void initpriceComponentDetail(Item item);
}
