package com.bpt.ui.view.manage.place.province.create;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Country;
import com.bpt.entity.Province;
import com.bpt.ui.view.manage.place.PlaceManageView;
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
public class CreateProvinceWindowImpl extends Window implements CreateProvinceWindow {

	private TextField name;
	private TextField code;
	private TextField desc;
	private CreateProvincePresenter presenter;
	private ComboBox countryComboBox;
	private BeanItemContainer<Country> countryContainer;
	private Button submit;

	public CreateProvinceWindowImpl(@Autowired ApplicationContext context) {
		initUI();
		initEvent();

		presenter = context.getBean(CreateProvincePresenter.class, this);
		presenter.init();
	}

	private void initEvent() {
		countryComboBox.addValueChangeListener(e -> {
			try {
				countryComboBox.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				countryComboBox.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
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
		
		code.addValueChangeListener(e -> {
			try {
				code.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				code.setValidationVisible(true);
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
			try {
				countryComboBox.validate();
				name.validate();
				code.validate();
				desc.validate();
				
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				
				countryComboBox.setValidationVisible(true);
				name.setValidationVisible(true);
				code.setValidationVisible(true);
				desc.setValidationVisible(true);
				
				submit.setEnabled(false);
			}
			
			submit.setEnabled(false);
			
			if (countryComboBox.getValue() == null) {
				showError(StringConstants.COUNTRY_CANNOT_BE_NULL);
				return;
			}

			if (name.getValue().isEmpty()) {
				showError(StringConstants.PROVINCE_NAME_CANNOT_BE_NULL);
				return;
			}

			Province province = presenter.getProvince();
			province.setName(name.getValue());
			province.setCode(code.getValue());
			province.setCountry((Country) countryComboBox.getValue());
			province.setDesc(desc.getValue());
			presenter.submit();

		});

	}

	private void initUI() {
		addStyleName("default-textfield");

		Panel panel = new Panel();
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		// 国家及下拉框
		VerticalLayout countryLayout = new VerticalLayout();
		mainLayout.addComponent(countryLayout);
		Label countryNameLabel = new Label(StringConstants.PROVINCE_COUNTRY);
		countryLayout.addComponent(countryNameLabel);
		countryComboBox = new ComboBox();
		countryComboBox.setRequired(true);
		countryComboBox.setRequiredError(StringConstants.COUNTRY_CANNOT_BE_NULL);
		countryContainer = new BeanItemContainer<Country>(Country.class);
		countryComboBox.setContainerDataSource(countryContainer);
		countryComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		countryComboBox.setItemCaptionPropertyId("name");
		countryLayout.addComponent(countryComboBox);

		// 省份名称
		VerticalLayout nameLayout = new VerticalLayout();
		mainLayout.addComponent(nameLayout);
		Label nameLabel = new Label(StringConstants.PROVINCE_NAME);
		nameLayout.addComponent(nameLabel);
		name = new TextField();
		name.setRequired(true);
		name.setRequiredError(StringConstants.PROVINCE_NAME_CANNOT_BE_NULL);
		name.addValidator(new StringLengthValidator("The Province Name must be 1-255 characters.", 1, 255, false));
		name.setImmediate(true);
		nameLayout.addComponent(name);

		// 编号输入框
		VerticalLayout codeLayout = new VerticalLayout();
		mainLayout.addComponent(codeLayout);
		Label descriptionLabel = new Label(StringConstants.PROVINCE_CODE);
		codeLayout.addComponent(descriptionLabel);
		code = new TextField();
		code.addValidator(new StringLengthValidator("The Province Code must be 0-255 characters.", 0, 255, true));
		codeLayout.addComponent(code);
		
		VerticalLayout descLayout = new VerticalLayout();
		codeLayout.addComponent(descLayout);
		Label descLabel = new Label(StringConstants.PROVINCE_DESC);
		descLayout.addComponent(descLabel);
		desc = new TextField();
		desc.addValidator(new StringLengthValidator("The Province Description must be 0-255 characters.", 0, 255, true));
		descLayout.addComponent(desc);
		
		// 留白
		descLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));
		// 保存按钮
		submit = new Button(StringConstants.SAVE);
		submit.setWidth("100%");
		descLayout.addComponent(submit);

		panel.setContent(mainLayout);
		setContent(panel);

		setCaption("Add Province");
		center();
		setModal(true);
	}

	@Override
	public void setCountryList(List<Country> countryList) {
		countryContainer.removeAllItems();
		countryContainer.addAll(countryList);
	}

	@Override
	public void showError(String info) {
		Notification.show(info);
	}

	@Override
	public void setProvince(Province province) {
		if (province.getCountry() != null)
			countryComboBox.setValue(province.getCountry());
		if (province.getName() != null)
			name.setValue(province.getName());
		if (province.getCode() != null)
			code.setValue(province.getCode());
		if (province.getDesc() != null)
			desc.setValue(province.getDesc());
	}

	@Override
	public void submitAfter() {
		close();
		PlaceManageView placeManageView = (PlaceManageView) UI.getCurrent().getNavigator().getCurrentView();
		placeManageView.refresh();
	}
	
	@Override
	public void submitEnable() {
		submit.setEnabled(true);
	}
}
