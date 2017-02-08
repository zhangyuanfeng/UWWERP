package com.bpt.ui.view.manage.place.city.edit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.City;
import com.bpt.entity.Country;
import com.bpt.service.CityService;
import com.bpt.service.CountryService;
import com.bpt.service.PlaceService;
import com.bpt.service.ProvinceService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class EditCityPresenterImpl implements EditCityPresenter {
	private City city;

	private EditCityView view;

	@Autowired
	private CountryService countryService;
	@Autowired
	private ProvinceService provinceService;
	@Autowired
	private CityService cityService;
	@Autowired
	private PlaceService placeService;

	public EditCityPresenterImpl(EditCityView view) {
		this.view = view;
	}

	@Override
	public void initProvinceList(Country country) {
		view.setProvinceList(provinceService.findByCountry(country));
	}

	@Override
	public City getCity() {
		return city;
	}

	@Override
	public void init(Integer id) {
		view.setCountryList(countryService.findAll());
		city = cityService.findOne(id);
		view.setCity(city);
	}

	public boolean isExist() {
		City temp = cityService.findByName(city.getName());
		if (temp != null && temp.getId() != city.getId())
			return false;
		return true;
	}

	@Override
	public void submit() {
		if (isExist()) {
			cityService.save(city);
			view.showError(StringConstants.EDIT_SUCESSFUL);
		} else {
			view.showError(StringConstants.CITY_NAME_ALREADY_EXISTS);
			view.submitEnable();
		}
	}

	@Override
	public void delete() {

		if (placeService.countByCity(city) > 0) {
			view.showError(StringConstants.CITY_USED_CANNOT_DELETE);
			return ;
		}

		cityService.delete(city);
		view.back();
	}

}
