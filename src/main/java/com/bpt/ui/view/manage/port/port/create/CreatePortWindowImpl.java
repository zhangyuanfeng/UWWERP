package com.bpt.ui.view.manage.port.port.create;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Place;
import com.bpt.entity.Port;
import com.bpt.ui.view.manage.port.PortManageView;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.shared.ui.combobox.FilteringMode;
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
public class CreatePortWindowImpl extends Window implements CreatePortWindow {

	private TextField name;
	private TextField desc;
	private CreatePortPresenter presenter;
	private ComboBox placeComboBox;
	private BeanItemContainer<Place> placeContainer;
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
				Notification.show(invalidValueException.getMessage());
				name.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		desc.addValueChangeListener(e -> {
			try {
				desc.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				desc.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		submit.addClickListener(e -> {
			submit.setEnabled(false);
			
			if (name.getValue().isEmpty()) {
				showError(StringConstants.PORT_NAME_CANNOT_BE_NULL);
				return;
			}

			Port port = presenter.getPort();
			
			if (placeComboBox.getValue() != null) {
				Place place = (Place) placeComboBox.getValue();
				place.setId(place.getId());
				
				port.setPlace(place);
			}
			
			port.setName(name.getValue());
			port.setDesc(desc.getValue());
			
			presenter.submit();

		});

	}

	private void initUI() {
		addStyleName("default-textfield");

		Panel panel = new Panel();
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		VerticalLayout dataTypeLayout = new VerticalLayout();
		mainLayout.addComponent(dataTypeLayout);
		
		Label placeNameLabel = new Label(StringConstants.PORT_PLACE);
		dataTypeLayout.addComponent(placeNameLabel);
		placeComboBox = new ComboBox();
		placeContainer = new BeanItemContainer<Place>(Place.class);
		placeComboBox.setContainerDataSource(placeContainer);
		placeComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		placeComboBox.setItemCaptionPropertyId("name");
		placeComboBox.setFilteringMode(FilteringMode.CONTAINS);
		placeComboBox.setNullSelectionItemId("");
		dataTypeLayout.addComponent(placeComboBox);
		
		VerticalLayout nameLayout = new VerticalLayout();
		mainLayout.addComponent(nameLayout);
		Label nameLabel = new Label(StringConstants.PORT_NAME);
		nameLayout.addComponent(nameLabel);
		name = new TextField();
		name.setRequired(true);
		name.setRequiredError(StringConstants.PORT_NAME_CANNOT_BE_NULL);
		name.addValidator(new StringLengthValidator("The Port Name must be 1-255 characters.", 1, 255, false));
		name.setImmediate(true);
		nameLayout.addComponent(name);
		
		VerticalLayout descLayout = new VerticalLayout();
		mainLayout.addComponent(descLayout);
		Label descriptionLabel = new Label(StringConstants.PORT_DESC);
		descLayout.addComponent(descriptionLabel);
		desc = new TextField();
		desc.addValidator(new StringLengthValidator("The Port Description must be 0-255 characters.", 0, 255, true));
		descLayout.addComponent(desc);
		
		// 留白
		descLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));
		
		// 保存按钮
		submit = new Button(StringConstants.SAVE);
		submit.setWidth("100%");
		descLayout.addComponent(submit);

		panel.setContent(mainLayout);
		setContent(panel);

		setCaption("Add Port");
		center();
		setModal(true);
	}

	@Override
	public void setPlaceList(List<Place> placeList) {
		placeContainer.removeAllItems();
		
		placeContainer.addAll(placeList);
	}

	@Override
	public void showError(String info) {
		Notification.show(info);
	}

	@Override
	public void setPort(Port port) {
		if (port.getPlace() != null)
			placeComboBox.setValue(port.getPlace());
		
		if (port.getName() != null)
			name.setValue(port.getName());
		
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
