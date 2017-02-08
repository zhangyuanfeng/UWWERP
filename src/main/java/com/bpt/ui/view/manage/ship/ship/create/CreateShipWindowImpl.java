package com.bpt.ui.view.manage.ship.ship.create;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.entity.Ship;
import com.bpt.ui.view.manage.ship.ShipManageView;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.shared.ui.label.ContentMode;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@Component
@Scope("prototype")
@SuppressWarnings("serial")
public class CreateShipWindowImpl extends Window implements CreateShipWindow {

	private CreateShipPresenter presenter;
	private BeanItemContainer<Item> shipTypeContainer;
	private ComboBox shipTypeComboBox;
	private BeanItemContainer<Company> shipOwnerContainer;
	private ComboBox shipOwnerComboBox;
	private TextField imo;
	private TextField mmsi;
	private TextField name;
	private Button submit;

	public CreateShipWindowImpl(@Autowired ApplicationContext context) {
		initUI();
		initEvent();

		presenter = context.getBean(CreateShipPresenter.class, this);
		presenter.init();
	}

	private void initEvent() {
		name.addValueChangeListener(e -> {
			try {
				name.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				name.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		imo.addValueChangeListener(e -> {
			try {
				imo.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				imo.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		mmsi.addValueChangeListener(e -> {
			try {
				mmsi.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				mmsi.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		submit.addClickListener(e -> {
			submit.setEnabled(false);
			
			if (name.getValue().isEmpty()) {
				showError(StringConstants.SHIP_NAME_CANNOT_BE_NULL);
				return;
			}

			Ship ship = presenter.getShip();
			
			if (shipTypeComboBox.getValue() != null) {
				Item type = (Item) shipTypeComboBox.getValue();
				ship.setShipTypeId(type.getId());
			} else {
				ship.setShipTypeId(null);
			}
			
			if (shipOwnerComboBox.getValue() != null) {
				Company owner = (Company) shipOwnerComboBox.getValue();
				ship.setOwnerId(owner.getId());
			} else {
				ship.setOwnerId(null);
			}
			
			ship.setMmsi(mmsi.getValue());
			ship.setImo(imo.getValue());
			ship.setName(name.getValue());
			
			presenter.submit();

		});

	}

	private void initUI() {
		addStyleName("default-textfield");

		Panel panel = new Panel();
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		VerticalLayout shipOwnerLayout = new VerticalLayout();
		mainLayout.addComponent(shipOwnerLayout);
		
		Label shipOwnerLabel = new Label(StringConstants.SHIP_OWNER);
		shipOwnerLayout.addComponent(shipOwnerLabel);
		shipOwnerComboBox = new ComboBox();
		shipOwnerContainer = new BeanItemContainer<Company>(Company.class);
		shipOwnerComboBox.setContainerDataSource(shipOwnerContainer);
		shipOwnerComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		shipOwnerComboBox.setItemCaptionPropertyId("companyName");
		shipOwnerLayout.addComponent(shipOwnerComboBox);

		VerticalLayout shipTypeLayout = new VerticalLayout();
		mainLayout.addComponent(shipTypeLayout);
		
		Label shipTypeLabel = new Label(StringConstants.SHIP_TYPE);
		shipTypeLayout.addComponent(shipTypeLabel);
		shipTypeComboBox = new ComboBox();
		shipTypeContainer = new BeanItemContainer<Item>(Item.class);
		shipTypeComboBox.setContainerDataSource(shipTypeContainer);
		shipTypeComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		shipTypeComboBox.setItemCaptionPropertyId("name");
		shipTypeLayout.addComponent(shipTypeComboBox);
		
		VerticalLayout imoLayout = new VerticalLayout();
		mainLayout.addComponent(imoLayout);
		Label imoLabel = new Label(StringConstants.SHIP_IMO);
		imoLayout.addComponent(imoLabel);
		imo = new TextField();
		imo.addValidator(new StringLengthValidator("The Ship IMO must be 0-50 characters.", 0, 50, true));
		imoLayout.addComponent(imo);
		
		VerticalLayout mmsiLayout = new VerticalLayout();
		mainLayout.addComponent(mmsiLayout);
		Label mmsiLabel = new Label(StringConstants.SHIP_MMSI);
		mmsiLayout.addComponent(mmsiLabel);
		mmsi = new TextField();
		mmsi.addValidator(new StringLengthValidator("The Ship MMSI must be 0-50 characters.", 0, 50, true));
		mmsiLayout.addComponent(mmsi);
		
		VerticalLayout nameLayout = new VerticalLayout();
		mainLayout.addComponent(nameLayout);
		
		Label nameLabel = new Label(StringConstants.SHIP_NAME);
		nameLayout.addComponent(nameLabel);
		name = new TextField();
		name.setRequired(true);
		name.setRequiredError(StringConstants.SHIP_NAME_CANNOT_BE_NULL);
		name.addValidator(new StringLengthValidator("The Ship Name must be 1-255 characters.", 1, 255, false));
		name.setImmediate(true);
		nameLayout.addComponent(name);
		
		// 留白
		nameLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));
		
		// 保存按钮
		submit = new Button(StringConstants.SAVE);
		submit.setWidth("100%");
		nameLayout.addComponent(submit);

		panel.setContent(mainLayout);
		setContent(panel);

		setCaption("Add Ship");
		center();
		setModal(true);
	}

	@Override
	public void setShipTypeOwnerList(List<Item> shipTypeList, List<Company> shipOwnerList) {
		shipTypeContainer.removeAllItems();
		shipTypeContainer.addAll(shipTypeList);
		
		shipOwnerContainer.removeAllItems();
		shipOwnerContainer.addAll(shipOwnerList);
	}

	@Override
	public void showError(String info) {
		Notification.show(info);
	}

	@Override
	public void setShip(Ship ship, Item type, Company owner) {
		if (owner != null)
			shipOwnerComboBox.setValue(owner);
		
		if (type != null)
			shipTypeComboBox.setValue(type);
		
		if (ship.getImo()!=null)
			imo.setValue(ship.getImo());
		
		if (ship.getMmsi()!=null)
			mmsi.setValue(ship.getMmsi());
		
		if (ship.getName()!=null)
			name.setValue(ship.getName());
	}

	@Override
	public void submitAfter() {
		close();
		ShipManageView shipManageView = (ShipManageView) UI.getCurrent().getNavigator().getCurrentView();
		shipManageView.refresh();
	}
	
	@Override
	public void submitEnable() {
		submit.setEnabled(true);
	}
}
