package com.bpt.ui.view.manage.place.country.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Country;
import com.bpt.service.CountryService;
import com.bpt.util.KeyDecodeUtil;

@Component
@Scope("prototype")
public class QueryCountryPresenterImpl implements QueryCountryPresenter {
	@Autowired
	private CountryService countryService;
	private QueryCountrySheet countrySheet;

	public List<Country> findAll() {
		return countryService.findAll();
	}

	public QueryCountryPresenterImpl(QueryCountrySheet contrySheet) {
		this.countrySheet = contrySheet;
	}

	@Override
	public void queryByCondition(String condition) {
		if (condition.isEmpty()) {//判断查询条件是否为空，为空则全查
			countrySheet.setCountryList(countryService.findAll());
		} else {
			countrySheet.setCountryList(countryService.queryByCondition(KeyDecodeUtil.decode(condition)));
		}
	}
    
}
