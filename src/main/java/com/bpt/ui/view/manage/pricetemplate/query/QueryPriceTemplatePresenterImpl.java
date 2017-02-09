package com.bpt.ui.view.manage.pricetemplate.query;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.service.PriceTemplateService;
import com.bpt.util.KeyDecodeUtil;

@Component
@Scope("prototype")
public class QueryPriceTemplatePresenterImpl implements QueryPriceTemplatePresenter{
	
	private QueryPriceTemplateSheetImpl queryPriceTemplateSheetImpl;
	
	@Autowired
	private PriceTemplateService priceTemplateService;
	
	public QueryPriceTemplatePresenterImpl(QueryPriceTemplateSheetImpl queryPriceTemplateSheetImpl){
		this.queryPriceTemplateSheetImpl=queryPriceTemplateSheetImpl;
	}

	@Override
	public void queryByCondition(String condition){
		if(condition.isEmpty()){
			queryPriceTemplateSheetImpl.setPriceTemplate(priceTemplateService.findAll());
		}else{
			queryPriceTemplateSheetImpl.setPriceTemplate(priceTemplateService.queryByCondition(KeyDecodeUtil.decode(condition)));
			
		}
		
		
	}
	
}
