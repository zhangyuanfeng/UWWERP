package com.bpt.ui.view.manage.place.city.create;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.City;
import com.bpt.entity.Country;
import com.bpt.service.CityService;
import com.bpt.service.CountryService;
import com.bpt.service.ProvinceService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class CreateCityPresenterImpl implements CreateCityPresenter {

	@Autowired
	private CountryService countryService;

	@Autowired
	private ProvinceService provinceService;

	@Autowired
	private CityService cityService;

	private CreateCityWindow view;

	private City city;

	@Override
	public void init() {
		// 初始化国家和省份
		view.setCountryList(countryService.findAll());
		city = new City();
		view.setCity(city);
	}

	public CreateCityPresenterImpl(CreateCityWindow view) {
		this.view = view;
	}

	// 省份的显示由选择的国家决定(比如选了中国，只显示中国的省份)
	public void initProvinceList(Country country) {
		view.setProvinceList(provinceService.findByCountry(country));
	}

	@Override
	public void submit() {
		// 城市是否存在，有则提示
		if (cityService.findByName(city.getName()) == null) {
			cityService.save(city);
			view.submitAfter();
		} else {
			view.showError(StringConstants.CITY_NAME_ALREADY_EXISTS);
			view.submitEnable();
		}
	}

	@Override
	public City getCity() {
		return this.city;
	}
}
