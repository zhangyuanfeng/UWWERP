package com.bpt.ui.view.manage.Place.Place.create;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Place;
import com.bpt.service.PlaceService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class CreatePlacePresenterImpl implements CreatePlacePresenter {

	private CreatePlaceWindow view;

	@Autowired
	private PlaceService PlaceService;

	private Place Place;

	public CreatePlacePresenterImpl(CreatePlaceWindow view) {
		this.view = view;
	}

	@Override
	public void init() {
		Place = new Place();
		view.setPlace(Place);
	}

	@Override
	public void submit() {
		if (PlaceService.findByName(Place.getName()) == null) {
			PlaceService.save(Place);
			view.submitAfter();
		} else {
			view.showError(StringConstants.ITEM_NAME_ALREADY_EXISTS);
		}
	}

	@Override
	public Place getPlace() {
		return this.Place;
	}
}
