package com.bpt.ui.view.manage.place.province.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Province;
import com.bpt.service.ProvinceService;
import com.bpt.util.KeyDecodeUtil;

@Component
@Scope("prototype")
public class QueryProvincePresenterImpl implements QueryProvincePresenter {

	@Autowired
	private ProvinceService provinceService;

	private QueryProvinceSheet queryProvinceSheet;

	public List<Province> findAll() {
		return provinceService.findAll();
	}

	public void queryByCondition(String condition) {
		if (condition.isEmpty()) {//判断查询条件是否为空，为空则全查
			queryProvinceSheet.setCountryList(provinceService.findAll());
		} else {
			queryProvinceSheet.setCountryList(provinceService.queryByCondition(KeyDecodeUtil.decode(condition)));
		}

	}

	public QueryProvincePresenterImpl(QueryProvinceSheet queryProvinceSheet) {
		this.queryProvinceSheet = queryProvinceSheet;

	}

}
