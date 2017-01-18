package com.bpt.ui.view.manage.place.city.query;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.service.CityService;
import com.bpt.util.KeyDecodeUtil;

@Component
@Scope("prototype")
public class QueryCityPresenterImpl implements QueryCityPresenter{
	
	private QueryCitySheet queryCitySheet;
	
	@Autowired
	private CityService cityService;
	
	public QueryCityPresenterImpl(QueryCitySheet queryCitySheet){
		this.queryCitySheet=queryCitySheet;
	}
	
	@Override
	public void queryByCondition(String condition) {
		//判断查询条件是否为空，为空则全查
		if(condition.isEmpty()){
			queryCitySheet.setCityList(cityService.findAll());
		}else{
			queryCitySheet.setCityList(cityService.queryByCondition(KeyDecodeUtil.decode(condition)));
		}
	    	
	}
  
	
}
