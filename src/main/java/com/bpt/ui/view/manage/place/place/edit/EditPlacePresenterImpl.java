package com.bpt.ui.view.manage.place.place.edit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Country;
import com.bpt.entity.Place;
import com.bpt.entity.Province;
import com.bpt.service.CityService;
import com.bpt.service.CountryService;
import com.bpt.service.PlaceService;
import com.bpt.service.PortService;
import com.bpt.service.ProvinceService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class EditPlacePresenterImpl implements EditPlacePresenter {

	private Place place;
	private EditPlaceView editPlaceView;

	@Autowired
	private CountryService countryService;
	@Autowired
	private ProvinceService provinceService;
	@Autowired
	private CityService cityService;
	@Autowired
	private PlaceService placeService;
	@Autowired
	private PortService portService;

	public EditPlacePresenterImpl(EditPlaceView editPlaceView) {
		this.editPlaceView = editPlaceView;
	}

	public void findOne(Integer id) {
		editPlaceView.setCountryList(countryService.findAll());
		
		place = placeService.findById(id);
		editPlaceView.initPlace(place);
	}
	
	@Override
	public void initProvinceList(Country country) {
		editPlaceView.setProvinceList(provinceService.findByCountry(country));
	}
	
	@Override
	public void initCityList(Province province) {
		editPlaceView.setCityList(cityService.findByProvince(province));
	}

	public boolean isExist() {
		Place temp = placeService.findByName(place.getName());
		
		if (temp != null && temp.getId() != temp.getId()) {
			return false;
		}
		
		return true;
	}

	@Override
	public void save() {
		if (isExist()) {
			placeService.save(place);
			editPlaceView.showInfo(StringConstants.EDIT_SUCESSFUL);
		} else {
			editPlaceView.showInfo(StringConstants.PLACE_NAME_ALREADY_EXISTS);
			editPlaceView.submitEnable();
		}
	}

	@Override
	public void delete() {
		if (portService.countByName(place) > 0) {
			editPlaceView.showInfo(StringConstants.PLACE_CANNOT_DELETE);
			return ;
		}
		
		placeService.delete(place);
		editPlaceView.back();
	}

	@Override
	public Place getPlace() {
		return place;
	}
}
