package com.bpt.ui.view.manage.place.country.create;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Country;
import com.bpt.service.CountryService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class CreateCountryPresenterImpl implements CreateCountryPresenter {

	@Autowired
	private CountryService countryService;

	private CreateCountryWindow view;

	private Country country;

	@Override
	public void submit(Country country) {// 判断国家是否已存在表中,有则提示
		if (countryService.findByName(country.getName()) == null) {
			countryService.save(country);
			view.submitAfter();
		} else {
			view.showError(StringConstants.COUNTRY_NAME_ALREADY_EXISTS);
			view.submitEnable();
		}
	}

	public CreateCountryPresenterImpl(CreateCountryWindow view) {
		this.view = view;
	}

	@Override
	public void init() {
		country = new Country();
		view.setCountry(country);

	}

	@Override
	public Country getCountry() {
		return this.country;
	}

}
