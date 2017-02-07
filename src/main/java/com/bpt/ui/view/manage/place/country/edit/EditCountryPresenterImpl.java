package com.bpt.ui.view.manage.place.country.edit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Country;
import com.bpt.service.CommodityService;
import com.bpt.service.CountryService;
import com.bpt.service.PlaceService;
import com.bpt.service.ProvinceService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class EditCountryPresenterImpl implements EditCountryPresenter {

	private EditCountryView editCountryView;

	private Country country;
	@Autowired
	private CommodityService commodityService;
	@Autowired
	private CountryService countryService;
	@Autowired
	private PlaceService placeService;
	@Autowired
	private ProvinceService provinceService;

	public void findOne(Integer id) {
		country = countryService.findById(id);
		editCountryView.initCountry(country);
	}

	public EditCountryPresenterImpl(EditCountryView editCountryView) {
		this.editCountryView = editCountryView;
	}

	@Override
	public void delete() {
		if (provinceService.findByCountry(country).size() > 0) {
			editCountryView.showInfo(StringConstants.COUNTRY_USED_CANNOT_DELETE);
			return ;
		}
		
		if (placeService.countByCountry(country) > 0) {
			editCountryView.showInfo(StringConstants.COUNTRY_USED_CANNOT_DELETE);
			return ;
		}
		
		if (commodityService.findByCountryId(country.getId()).size() > 0) {
			editCountryView.showInfo(StringConstants.COUNTRY_USED_CANNOT_DELETE);
			return ;
		}
			
		countryService.delete(country);
		editCountryView.back();
	}

	public boolean isExist() {
		Country temp = countryService.findByName(country.getName());
		if (temp != null && temp.getId() != country.getId())
			return false;
		return true;
	}

	@Override
	public void save() {
		if (isExist()) {
			countryService.save(country);
			editCountryView.showInfo(StringConstants.EDIT_SUCESSFUL);
		} else {
			editCountryView.showInfo(StringConstants.COUNTRY_NAME_ALREADY_EXISTS);
			editCountryView.submitEnable();
		}
	}

	@Override
	public Country getCountry() {
		return country;
	}

}
