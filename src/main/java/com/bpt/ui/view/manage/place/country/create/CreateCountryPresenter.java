package com.bpt.ui.view.manage.place.country.create;

import com.bpt.entity.Country;

public interface CreateCountryPresenter {

	public void submit(Country country);

	public void init();

	public Country getCountry();

}
