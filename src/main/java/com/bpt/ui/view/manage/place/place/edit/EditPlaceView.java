package com.bpt.ui.view.manage.place.place.edit;

import com.bpt.entity.Place;

public interface EditPlaceView {
	
	public void init(Integer id);
	
	public void initPlace(Place item);
	
	public void  back();
	
	public void showInfo(String info);
}
