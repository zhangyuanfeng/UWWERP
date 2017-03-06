package com.bpt.ui.view.manage.ship.ship.edit;

import java.util.List;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.entity.Ship;

public interface EditShipView {
	
	public void init(Integer id);
	
	public void initShip(Ship ship, Item type, Company owner);
	
	public void initShipTypeOwnerCombox(List<Item> shipTypeList, List<Company> shipOwnerList);
	
	public void  back();
	
	public void showInfo(String info);
	
	public void submitEnable();
	
	public void setClassSocietyList(List<Item> classSocietyList);
}
