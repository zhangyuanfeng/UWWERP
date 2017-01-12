package com.bpt.ui.view.manage.ship.ship.create;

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
public class CreateShipPresenterImpl implements CreateShipPresenter {

	private Ship ship;
	private CreateShipWindow view;

	@Autowired
	private ShipService shipService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;

	public CreateShipPresenterImpl(CreateShipWindow view) {
		this.view = view;
	}

	@Override
	public void init() {
		view.setShipTypeOwnerList(itemService.findAll(), companyService.findAll());
		
		ship = new Ship();
		view.setShip(ship, new Item(), new Company());
	}

	@Override
	public void submit() {
		if (shipService.findByName(ship.getName()) == null) {
			shipService.save(ship);
			view.submitAfter();
		} else {
			view.showError(StringConstants.ITEM_NAME_ALREADY_EXISTS);
		}
	}

	@Override
	public Ship getShip() {
		return this.ship;
	}
}
