package com.bpt.ui.view.manage.ship.ship.edit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.entity.Ship;
import com.bpt.service.CompanyService;
import com.bpt.service.ItemService;
import com.bpt.service.ShipService;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class EditShipPresenterImpl implements EditShipPresenter {

	private Ship ship;
	private EditShipView editShipView;

	@Autowired
	private ShipService shipService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;

	public EditShipPresenterImpl(EditShipView editShipView) {
		this.editShipView = editShipView;
	}

	public void findOne(Integer id) {
		editShipView.initShipTypeOwnerCombox(itemService.findAll(), companyService.findAll());
		
		ship = shipService.findById(id);
		Item type = ship.getShipTypeId() == null ? null : itemService.findById(ship.getShipTypeId());
		Company owner = ship.getOwnerId() == null ? null : companyService.findById(ship.getOwnerId());
		
		editShipView.initShip(ship, type, owner);
	}

	public boolean isExist() {
		Ship temp = shipService.findByName(ship.getName());
		
		if (temp != null && temp.getId() != temp.getId()) {
			return false;
		}
		
		return true;
	}

	@Override
	public void save() {
		if (isExist()) {
			shipService.save(ship);
			editShipView.showInfo(StringConstants.EDIT_SUCESSFUL);
		} else {
			editShipView.showInfo(StringConstants.ITEM_NAME_ALREADY_EXISTS);
		}
	}

	@Override
	public void delete() {
		if (companyService.findByCompanyTypeId(ship.getId()).size() > 0) {
			editShipView.showInfo(StringConstants.ITEM_USED_CANNOT_DELETE);
		} else {
			shipService.delete(ship);
		}
	}

	@Override
	public Ship getShip() {
		return ship;
	}
}
