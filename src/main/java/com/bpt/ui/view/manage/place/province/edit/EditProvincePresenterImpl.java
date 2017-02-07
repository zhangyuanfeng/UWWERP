package com.bpt.ui.view.manage.place.province.edit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Province;
import com.bpt.service.CityService;
import com.bpt.service.CountryService;
import com.bpt.service.PlaceService;
import com.bpt.service.ProvinceService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class EditProvincePresenterImpl implements EditProvincePresenter {
	private Province province;

	private EditProvinceView editProvinceView;

	@Autowired
	private CountryService countryService;
	@Autowired
	private ProvinceService provinceService;
	@Autowired
	private CityService cityService;
	@Autowired
	private PlaceService placeService;

	public EditProvincePresenterImpl(EditProvinceView editProvinceView) {
		this.editProvinceView = editProvinceView;
	}

	public void findOne(Integer id) {
		editProvinceView.initCountryCombox(countryService.findAll());
		province = provinceService.findById(id);
		editProvinceView.initCountry(province);
	}

	public boolean isExist() {
		Province temp = provinceService.findByName(province.getName());
		if (temp != null && temp.getId() != province.getId())
			return false;
		return true;
	}

	@Override
	public void save() {
		if (isExist()) {
			provinceService.save(province);
			editProvinceView.showInfo(StringConstants.EDIT_SUCESSFUL);
		} else {
			editProvinceView.showInfo(StringConstants.PROVINCE_NAME_ALREADY_EXISTS);
			editProvinceView.submitEnable();
		}
	}

	@Override
	public void delete() {
		if ((cityService.findByProvince(province).size() > 0)) {
			editProvinceView.showInfo(StringConstants.PROVINCE_USED_CANNOT_DELETE);
			return ;
		}
		
		if (placeService.countByProvince(province) > 0) {
			editProvinceView.showInfo(StringConstants.PROVINCE_USED_CANNOT_DELETE);
			return ;
		}

		provinceService.delete(province);
		editProvinceView.back();
	}

	@Override
	public Province getProvince() {
		return province;
	}
}
