package com.bpt.ui.view.manage.place.province.create;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Province;
import com.bpt.service.CountryService;
import com.bpt.service.ProvinceService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class CreateProvincePresenterImpl implements CreateProvincePresenter {

	private CreateProvinceWindow view;

	@Autowired
	private CountryService countryService;

	@Autowired
	private ProvinceService provinceService;

	private Province province;

	public CreateProvincePresenterImpl(CreateProvinceWindow view) {
		this.view = view;
	}

	@Override
	public void init() {
		view.setCountryList(countryService.findAll());
		province = new Province();
		view.setProvince(province);
	}

	@Override
	public void submit() {
		if (provinceService.findByName(province.getName()) == null) {
			provinceService.save(province);
			view.submitAfter();
		} else {
			view.showError(StringConstants.PROVINCE_NAME_ALREADY_EXISTS);
			view.submitEnable();
		}
	}

	@Override
	public Province getProvince() {
		return this.province;
	}

}
