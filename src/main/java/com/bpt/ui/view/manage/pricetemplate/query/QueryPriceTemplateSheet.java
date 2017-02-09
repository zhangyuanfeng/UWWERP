package com.bpt.ui.view.manage.pricetemplate.query;

import java.util.List;

import com.bpt.entity.PriceTemplate;

public interface QueryPriceTemplateSheet {

	public void setPriceTemplate(List<PriceTemplate> priceTemplateList);
	
	public void search();
}
