package com.bpt.ui.view.manage.ship.ship.edit;

import com.bpt.entity.Ship;

public interface EditShipPresenter {

	public void save();
	
	public void delete();
	
	public void findOne(Integer id);
	
	public Ship getShip();
}
