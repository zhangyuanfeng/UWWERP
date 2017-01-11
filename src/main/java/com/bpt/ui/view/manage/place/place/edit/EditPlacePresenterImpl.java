package com.bpt.ui.view.manage.place.place.edit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Place;
import com.bpt.service.CompanyService;
import com.bpt.service.PlaceService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class EditPlacePresenterImpl implements EditPlacePresenter {

	private Place place;
	private EditPlaceView editPlaceView;

	@Autowired
	private PlaceService placeService;
	@Autowired
	private CompanyService companyService;

	public EditPlacePresenterImpl(EditPlaceView editPlaceView) {
		this.editPlaceView = editPlaceView;
	}

	public void findOne(Integer id) {
		place = placeService.findOne(id);
		editPlaceView.initPlace(place);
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
			editPlaceView.showInfo(StringConstants.ITEM_NAME_ALREADY_EXISTS);
		}
	}

	@Override
	public void delete() {

	}

	@Override
	public Place getPlace() {
		return place;
	}
}
