package com.bpt.ui.view.manage.port.port.create;

import java.util.List;

import com.bpt.entity.Port;
import com.bpt.entity.Country;
import com.bpt.entity.Place;

public interface CreatePortWindow {
	public void setPlaceList(List<Country> placeList);

	public void showError(String info);

	public void setPort(Port port);

	public void submitAfter();
	
	public void submitEnable();
}
