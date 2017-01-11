package com.bpt.ui.view.manage.place.place.edit;

import com.bpt.entity.Place;

public interface EditPlacePresenter {

	public void save();
	
	public void delete();
	
	public void findOne(Integer id);
	
	public Place getPlace();
}
