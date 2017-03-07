package com.bpt.ui.view.physical.Contract.Event;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Ship;
import com.bpt.service.ItemService;
import com.bpt.service.ShipService;
import com.bpt.ui.component.ERPPanel;
import com.constant.ItemConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class VesselNominationCard extends CustomComponent {

	private ShipInfoCard shipInfoCard;
	private ComboBox shipValue;
	private ComboBox insuranceCoverValue;
	private TextField demurrageRateValue;
	private TextField insuredAmountValue;
	private TextField uponOBLValue;

	@Autowired
	private ShipService shipService;
	@Autowired
	private ItemService itemService;

	private ContractShipmentEvent contractShipmentEvent;

	public VesselNominationCard(ContractShipmentEvent contractShipmentEvent, int index) {
		this.contractShipmentEvent = contractShipmentEvent;

		// 自定义容器
		ERPPanel panel = new ERPPanel();
		panel.setHeader("Resource Index:" + index);
		setCompositionRoot(panel);

		// 资源常规信息
		Contractresource resource = contractShipmentEvent.getContractresource();
		ResourceInfoCard resoruceInfoCard = new ResourceInfoCard(resource);
		panel.addBodyContent(resoruceInfoCard);

		// 船信息
		Ship ship = contractShipmentEvent.getVessel();
		shipInfoCard = new ShipInfoCard();
		shipInfoCard.init(ship);
		panel.addBodyContent(shipInfoCard);

		// 输入信息
		VerticalLayout mainLayout = buildMainLayout();
		panel.addBodyContent(mainLayout);

		initEvent();

	}

	private void initEvent() {
		shipValue.addValueChangeListener(e -> {
			shipInfoCard.init((Ship) shipValue.getValue());
		});

	}

	private VerticalLayout buildMainLayout() {
		VerticalLayout mainLayout = new VerticalLayout();

		GridLayout mainInfo = new GridLayout(4, 4);
		mainInfo.addStyleName("erp-form");
		mainInfo.setWidth("100%");
		mainInfo.setSpacing(true);
		mainLayout.addComponent(mainInfo);

		// ****************************** Line 1 *****************************
		// Ship
		Label shipLabel = new Label("Ship:");
		shipLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(shipLabel, 0, 0);

		List<Ship> ships = shipService.findAll();
		BeanItemContainer<Ship> shipContainer = new BeanItemContainer<Ship>(Ship.class);
		shipContainer.addAll(ships);
		shipValue = new ComboBox();
		shipValue.addStyleName("erp-form-control");
		shipValue.setContainerDataSource(shipContainer);
		shipValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		shipValue.setItemCaptionPropertyId("name");
		mainInfo.addComponent(shipValue, 1, 0);

		// Demurrage Rate
		Label demurrageRateLabel = new Label("Demurrage Rate:");
		demurrageRateLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(demurrageRateLabel, 2, 0);

		demurrageRateValue = new TextField();
		demurrageRateValue.addStyleName("erp-form-control");
		mainInfo.addComponent(demurrageRateValue, 3, 0);

		// ****************************** Line 2 *****************************
		// insured amount
		Label insuredAmountLabel = new Label("Insured Amount:");
		insuredAmountLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(insuredAmountLabel, 0, 1);

		insuredAmountValue = new TextField();
		insuredAmountValue.addStyleName("erp-form-control");
		mainInfo.addComponent(insuredAmountValue, 1, 1);

		// insurance Cover
		Label insuranceCoverLabel = new Label("Insurance Cover:");
		insuranceCoverLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(insuranceCoverLabel, 2, 1);

		ItemGroup contractTypeGroup = new ItemGroup();
		contractTypeGroup.setId(ItemConstants.ITEM_VESSEL_NOMINATION);
		List<Item> insuranceCoverList = itemService.findByItemGroup(contractTypeGroup);
		BeanItemContainer<Item> insuranceCoverContainer = new BeanItemContainer<Item>(Item.class);
		insuranceCoverContainer.addAll(insuranceCoverList);

		insuranceCoverValue = new ComboBox();
		insuranceCoverValue.setContainerDataSource(insuranceCoverContainer);
		insuranceCoverValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		insuranceCoverValue.setItemCaptionPropertyId("name");
		insuranceCoverValue.addStyleName("erp-form-control");
		mainInfo.addComponent(insuranceCoverValue, 3, 1);

		// ****************************** Line 3 *****************************
		// Upon OBL
		Label uponOBLLabel = new Label("Upon OBL:");
		uponOBLLabel.addStyleName("erp-form-label");
		mainInfo.addComponent(uponOBLLabel, 0, 2);

		uponOBLValue = new TextField();
		uponOBLValue.addStyleName("erp-form-control");
		mainInfo.addComponent(uponOBLValue, 1, 2);

		return mainLayout;
	}
}
