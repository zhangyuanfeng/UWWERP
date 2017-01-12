package com.bpt.ui.view.manage.ship.ship.create;

import com.bpt.entity.Ship;

public interface CreateShipPresenter {
	
	public void init();
	
	public void submit();
	
	public Ship getShip();
}
