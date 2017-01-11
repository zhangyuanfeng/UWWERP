package com.bpt.ui.view.manage.place.place.create;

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

	private Place place;

	public CreatePlacePresenterImpl(CreatePlaceWindow view) {
		this.view = view;
	}

	@Override
	public void init() {
		place = new Place();
		view.setPlace(place);
	}

	@Override
	public void submit() {
		if (PlaceService.findByPlace(place) == null) {
			PlaceService.save(place);
			view.submitAfter();
		} else {
			view.showInfo(StringConstants.PLACE_ALREADY_EXISTS);
		}
	}

	@Override
	public Place getPlace() {
		return this.place;
	}
}
