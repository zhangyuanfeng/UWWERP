package com.bpt.ui.view.manage.ship.ship.edit;

import java.util.ArrayList;
import java.util.List;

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
import com.constant.ItemEnum;
import com.constant.StringConstants;

@Component
@Scope("prototype")
public class EditShipPresenterImpl implements EditShipPresenter {

	private Ship ship;
	private EditShipView editShipView;

	@Autowired
	private ShipService shipService;
	@Autowired
	private ItemGroupService itemGroupService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;

	public EditShipPresenterImpl(EditShipView editShipView) {
		this.editShipView = editShipView;
	}

	public void findOne(Integer id) {
		ItemGroup itemGroup = itemGroupService.findByName("Ship Type");
		List<Item> shipTypeList = itemService.findByItemGroup(itemGroup);

		Company unknownCompany = companyService.findByCodeAndCompanyType("Unknown",ItemEnum.getInstance().COMPANY_TYPE_SHIPMENT_OWNER.getItem());
		List<Company> companys = companyService.findByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_SHIPMENT_OWNER.getId());
		companys.remove(unknownCompany);
		List<Company> shipOwnerList = new ArrayList<>();
		shipOwnerList.add(unknownCompany);
		shipOwnerList.addAll(companys);
		editShipView.initShipTypeOwnerCombox(shipTypeList, shipOwnerList);

		editShipView.setClassSocietyList(itemService.findByGroup(52));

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
			editShipView.showInfo(StringConstants.SHIP_NAME_ALREADY_EXISTS);
			editShipView.submitEnable();
		}
	}

	@Override
	public void delete() {

	}

	@Override
	public Ship getShip() {
		return ship;
	}
}
