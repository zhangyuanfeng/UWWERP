package com.bpt.ui.view.manage.ship.ship.create;

import java.util.List;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.entity.Ship;

public interface CreateShipWindow {
	public void setShipTypeOwnerList(List<Item> shipTypeList, List<Company> shipOwnerList);

	public void showError(String info);

	public void setShip(Ship item, Item type, Company owner);

	public void submitAfter();
	
	public void submitEnable();
	
	public void setClassSocietyList(List<Item> classSocietyList);
}
