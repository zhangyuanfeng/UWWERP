package com.bpt.ui.view.manage.ship.ship.edit;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.entity.Ship;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.ship.ShipManageView;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.navigator.View;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.shared.ui.label.ContentMode;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = EditShipViewImpl.EDITSHIP_VIEW)
public class EditShipViewImpl extends CustomComponent implements BaseView, EditShipView {
	public final static String EDITSHIP_VIEW = "editShipIdView";
	private EditShipPresenter presenter;
	private BeanItemContainer<Item> shipTypeContainer;
	private ComboBox shipTypeComboBox;
	private BeanItemContainer<Company> shipOwnerContainer;
	private ComboBox shipOwnerComboBox;
	private TextField imo;
	private TextField mmsi;
	private TextField name;
	private Button commit;
	private Button back;
	private Button delete;

	public EditShipViewImpl(@Autowired ApplicationContext context) {
		presenter = context.getBean(EditShipPresenter.class, this);

		initUI();
		initEvent();
	}

	public void initUI() {
		addStyleName("default-textfield");
		
		Panel panel = new Panel();
		panel.setSizeFull();
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);

		HorizontalLayout operation = new HorizontalLayout();
		mainLayout.addComponent(operation);
		operation.setWidth("400px");

		back = new Button(StringConstants.BACK);
		operation.addComponent(back);
		operation.setComponentAlignment(back, Alignment.MIDDLE_LEFT);
		
		delete = new Button(StringConstants.DELETE);
//		operation.addComponent(delete);
//		operation.setComponentAlignment(delete, Alignment.MIDDLE_RIGHT);
		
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

		nameLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));

		commit = new Button(StringConstants.SUBMIT);
		commit.setWidth("400px");
		nameLayout.addComponent(commit);

		setSizeFull();
		setCompositionRoot(panel);

	}

	public void initEvent() {
		name.addValueChangeListener(e -> {
			try {
				name.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				name.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});
		
		imo.addValueChangeListener(e -> {
			try {
				imo.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				imo.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});
		
		mmsi.addValueChangeListener(e -> {
			try {
				mmsi.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				mmsi.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});
		
		commit.addClickListener(e -> {
			commit.setEnabled(false);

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

			if (name.getValue().isEmpty())
				showInfo(StringConstants.SHIP_NAME_CANNOT_BE_NULL);
			else {
				presenter.save();
			}

		});
		// 删除
		delete.addClickListener(e-> {
				presenter.delete();
				back();
			});
		// 返回
		back.addClickListener(e->{back();});
	}

	public EditShipPresenter getPresenter() {
		return presenter;
	}

	// 将卡片上的信息带过来
	public void initShip(Ship ship, Item type, Company owner) {
		if (owner == null)
			shipOwnerComboBox.clear();
		else
			shipOwnerComboBox.setValue(owner);
		
		if (type == null)
			shipTypeComboBox.clear();
		else
			shipTypeComboBox.setValue(type);
		
		if (ship.getImo()==null)
			imo.clear();
		else
			imo.setValue(ship.getImo());
		
		if (ship.getMmsi()==null)
			mmsi.clear();
		else
			mmsi.setValue(ship.getMmsi());
		
		if (ship.getName()==null)
			name.clear();
		else
			name.setValue(ship.getName());
	}

	// 初始化国家下拉框
	public void initShipTypeOwnerCombox(List<Item> shipTypeList, List<Company> shipOwnerList) {
		shipTypeContainer.removeAllItems();
		shipTypeContainer.addAll(shipTypeList);
		
		shipOwnerContainer.removeAllItems();
		shipOwnerContainer.addAll(shipOwnerList);
	}

	@Override
	public void enter(ViewChangeEvent event) {
		// TODO Auto-generated method stub
	}

	// 返回并刷新
	public void back() {
		UI.getCurrent().getNavigator().navigateTo(ShipManageView.SHIP_MANAGE_VIEW);
		ShipManageView shipManageView = (ShipManageView) UI.getCurrent().getNavigator().getCurrentView();
		shipManageView.refresh();
	}

	@Override
	public void init(Integer id) {
		presenter.findOne(id);
	}

	@Override
	public void showInfo(String info) {
		Notification.show(info);
	}

	@Override
	public void submitEnable() {
		commit.setEnabled(true);
	}

	@Override
	public String getPathName() {
		return "Ship details";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.SHIP;
	}

	@Override
	public String getViewName() {
		return EDITSHIP_VIEW;
	}

	@Override
	public String getParentViewName() {
		return ShipManageView.SHIP_MANAGE_VIEW;
	}
}
