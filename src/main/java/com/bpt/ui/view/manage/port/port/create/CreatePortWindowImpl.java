package com.bpt.ui.view.manage.port.port.create;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Country;
import com.bpt.entity.Place;
import com.bpt.entity.Port;
import com.bpt.ui.view.manage.port.PortManageView;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.v7.shared.ui.combobox.FilteringMode;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@Component
@Scope("prototype")
@SuppressWarnings("serial")
public class CreatePortWindowImpl extends Window implements CreatePortWindow {

	private TextField name;
	private TextField shortname;
	private TextField desc;
	private CreatePortPresenter presenter;
	private ComboBox placeComboBox;
	private BeanItemContainer<Country> placeContainer;
	private Button submit;

	public CreatePortWindowImpl(@Autowired ApplicationContext context) {
		initUI();
		initEvent();

		presenter = context.getBean(CreatePortPresenter.class, this);
		presenter.init();
	}

	private void initEvent() {
		name.addValueChangeListener(e -> {
			try {
				name.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				name.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		shortname.addValueChangeListener(e -> {
			try {
				shortname.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				shortname.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		desc.addValueChangeListener(e -> {
			try {
				desc.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				desc.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		submit.addClickListener(e -> {
			submit.setEnabled(false);
			
			if (name.getValue().isEmpty()) {
				showError(StringConstants.PORT_NAME_CANNOT_BE_NULL);
				submit.setEnabled(true);
				return;
			}
			
			if (shortname.getValue().isEmpty()) {
				showError(StringConstants.PORT_SHORT_NAME_CANNOT_BE_NULL);
				submit.setEnabled(true);
				return;
			}

			Port port = presenter.getPort();
			
			if (placeComboBox.getValue() != null) {
				Country place = (Country) placeComboBox.getValue();
				port.setCountry(place);
			}
			
			port.setName(name.getValue());
			port.setShortname(shortname.getValue());
			port.setDesc(desc.getValue());
			
			presenter.submit();

		});

	}

	private void initUI() {
		
		setCaption(StringConstants.Add_Port);
		center();
		setModal(true);
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-form");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);

		HorizontalLayout dataTypeLayout = new HorizontalLayout();
		dataTypeLayout.addStyleName("erp-form-group");
		mainLayout.addComponent(dataTypeLayout);
		Label placeNameLabel = new Label(StringConstants.COUNTRY);
		placeNameLabel.setWidth("130px");
		placeNameLabel.addStyleName("erp-form-label");
		dataTypeLayout.addComponent(placeNameLabel);
		placeComboBox = new ComboBox();
		placeComboBox.addStyleName("erp-form-control");
		placeContainer = new BeanItemContainer<Country>(Country.class);
		placeComboBox.setContainerDataSource(placeContainer);
		placeComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		placeComboBox.setItemCaptionPropertyId("name");
		placeComboBox.setFilteringMode(FilteringMode.CONTAINS);
		placeComboBox.setNullSelectionItemId("");
		dataTypeLayout.addComponent(placeComboBox);
		
		HorizontalLayout nameLayout = new HorizontalLayout();
		nameLayout.addStyleName("erp-form-group erp-form-control-required");
		mainLayout.addComponent(nameLayout);
		Label nameLabel = new Label(StringConstants.PORT_NAME);
		nameLabel.setWidth("130px");
		nameLabel.addStyleName("erp-form-label");
		nameLayout.addComponent(nameLabel);
		name = new TextField();
		name.addStyleName("erp-form-control");
		name.setRequired(true);
		name.setRequiredError(StringConstants.PORT_NAME_CANNOT_BE_NULL);
		name.addValidator(new StringLengthValidator("The Port Name must be 1-50 characters.", 1, 50, false));
		name.setImmediate(true);
		nameLayout.addComponent(name);
		
		HorizontalLayout shortnameLayout = new HorizontalLayout();
		shortnameLayout.addStyleName("erp-form-group erp-form-control-required");
		mainLayout.addComponent(shortnameLayout);
		Label shortnameLabel = new Label(StringConstants.PORT_SHORT_NAME);
		shortnameLabel.setWidth("130px");
		shortnameLabel.addStyleName("erp-form-label");
		shortnameLayout.addComponent(shortnameLabel);
		shortname = new TextField();
		shortname.addStyleName("erp-form-control");
		shortname.setRequired(true);
		shortname.setRequiredError(StringConstants.PORT_NAME_CANNOT_BE_NULL);
		shortname.addValidator(new StringLengthValidator("The "+StringConstants.PORT_SHORT_NAME+" must be 1-50 characters.", 1, 50, false));
		shortname.setImmediate(true);
		shortnameLayout.addComponent(shortname);
		
		HorizontalLayout descLayout = new HorizontalLayout();
		mainLayout.addComponent(descLayout);
		Label descriptionLabel = new Label(StringConstants.PORT_DESC);
		descriptionLabel.setWidth("130px");
		descriptionLabel.addStyleName("erp-form-label");
		descLayout.addComponent(descriptionLabel);
		desc = new TextField();
		desc.addStyleName("erp-form-control");
		desc.addValidator(new StringLengthValidator("The Port Description must be 0-255 characters.", 0, 255, true));
		descLayout.addComponent(desc);
		
		// 淇濆瓨鎸夐挳
		submit = new Button(StringConstants.SAVE);
		submit.addStyleName("erp-btn erp-dark");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
	}

	@Override
	public void setPlaceList(List<Country> placeList) {
		placeContainer.removeAllItems();
		
		placeContainer.addAll(placeList);
	}

	@Override
	public void showError(String info) {
		NotificationUtil.error(info);
	}

	@Override
	public void setPort(Port port) {
		if (port.getCountry() != null)
			placeComboBox.setValue(port.getCountry());
		
		if (port.getName() != null)
			name.setValue(port.getName());
		
		if (port.getShortname() != null)
			shortname.setValue(port.getShortname());
		
		if (port.getDesc() != null)
			desc.setValue(port.getDesc());
	}

	@Override
	public void submitAfter() {
		close();
		PortManageView portManageView = (PortManageView) UI.getCurrent().getNavigator().getCurrentView();
		portManageView.refresh();
	}
	
	@Override
	public void submitEnable() {
		submit.setEnabled(true);
	}
}