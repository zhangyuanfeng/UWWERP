package com.bpt.ui.view.manage.place.place.create;

import com.bpt.entity.Place;

public interface CreatePlacePresenter {
	
	public void init();
	
	public void submit();
	
	public Place getPlace();
}
