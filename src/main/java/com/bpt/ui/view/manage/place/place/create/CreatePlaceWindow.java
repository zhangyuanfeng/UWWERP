package com.bpt.ui.view.manage.place.place.create;

import com.bpt.entity.Place;

public interface CreatePlaceWindow {
	public void showError(String info);

	public void setPlace(Place place);

	public void submitAfter();
}
