package com.bpt.ui.view.manage.ship.ship.create;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Ship;
import com.bpt.service.CompanyService;
import com.bpt.service.ItemGroupService;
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
	private ItemGroupService itemGroupService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;

	public CreateShipPresenterImpl(CreateShipWindow view) {
		this.view = view;
	}

	@Override
	public void init() {
		ItemGroup itemGroup = itemGroupService.findByName("Ship Type");
		
		view.setShipTypeOwnerList(itemService.findByItemGroup(itemGroup), companyService.findByCompanyTypeId(47));
		
		view.setClassSocietyList(itemService.findByGroup(52));
				
		ship = new Ship();
		view.setShip(ship, new Item(), new Company());
	}

	@Override
	public void submit() {
		if (shipService.findByName(ship.getName()) == null) {
			shipService.save(ship);
			view.submitAfter();
		} else {
			view.showError(StringConstants.SHIP_NAME_ALREADY_EXISTS);
			view.submitEnable();
		}
	}

	@Override
	public Ship getShip() {
		return this.ship;
	}
}
