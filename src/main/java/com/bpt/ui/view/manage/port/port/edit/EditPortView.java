package com.bpt.ui.view.manage.port.port.edit;

import java.util.List;

import com.bpt.entity.Country;
import com.bpt.entity.Place;
import com.bpt.entity.Port;

public interface EditPortView {
	
	public void init(Integer id);
	
	public void initPort(Port port);
	
	public void initPlaceCombox(List<Country> placeList);
	
	public void  back();
	
	public void showInfo(String info);
	
	public void submitEnable();
}
