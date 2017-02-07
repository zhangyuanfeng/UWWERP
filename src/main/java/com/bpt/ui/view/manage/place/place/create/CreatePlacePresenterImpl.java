package com.bpt.ui.view.manage.place.place.create;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Country;
import com.bpt.entity.Place;
import com.bpt.entity.Province;
import com.bpt.service.CityService;
import com.bpt.service.CountryService;
import com.bpt.service.PlaceService;
import com.bpt.service.ProvinceService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class CreatePlacePresenterImpl implements CreatePlacePresenter {

	private Place place;
	
	private CreatePlaceWindow view;

	@Autowired
	private CountryService countryService;
	@Autowired
	private ProvinceService provinceService;
	@Autowired
	private CityService cityService;
	@Autowired
	private PlaceService placeService;

	public CreatePlacePresenterImpl(CreatePlaceWindow view) {
		this.view = view;
	}

	@Override
	public void init() {
		view.setCountryList(countryService.findAll());
		
		place = new Place();
		view.setPlace(place);
	}
	
	@Override
	public void initProvinceList(Country country) {
		view.setProvinceList(provinceService.findByCountry(country));
	}
	
	@Override
	public void initCityList(Province province) {
		view.setCityList(cityService.findByProvince(province));
	}

	@Override
	public void submit() {
		if (placeService.findByName(place.getName()) == null) {
			placeService.save(place);
			view.submitAfter();
		} else {
			view.showInfo(StringConstants.PLACE_NAME_ALREADY_EXISTS);
			view.submitEnable();
		}
	}

	@Override
	public Place getPlace() {
		return this.place;
	}
}
