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
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.HorizontalLayout;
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
		setCaption("Add Province");
		center();
		setModal(true);
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-form");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);
		
		// 国家及下拉框
		HorizontalLayout countryLayout = new HorizontalLayout();
		countryLayout.addStyleName("erp-form-group erp-form-control-required");
		mainLayout.addComponent(countryLayout);
		Label countryNameLabel = new Label(StringConstants.PROVINCE_COUNTRY);
		countryNameLabel.setWidth("130px");
		countryNameLabel.addStyleName("erp-form-label");
		countryLayout.addComponent(countryNameLabel);
		countryComboBox = new ComboBox();
		countryComboBox.addStyleName("erp-form-control");
		countryComboBox.setRequired(true);
		countryComboBox.setRequiredError(StringConstants.COUNTRY_CANNOT_BE_NULL);
		countryContainer = new BeanItemContainer<Country>(Country.class);
		countryComboBox.setContainerDataSource(countryContainer);
		countryComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		countryComboBox.setItemCaptionPropertyId("name");
		countryLayout.addComponent(countryComboBox);

		// 省份名称
		HorizontalLayout nameLayout = new HorizontalLayout();
		nameLayout.addStyleName("erp-form-group erp-form-control-required");
		mainLayout.addComponent(nameLayout);
		Label nameLabel = new Label(StringConstants.PROVINCE_NAME);
		nameLabel.setWidth("130px");
		nameLabel.addStyleName("erp-form-label");
		nameLayout.addComponent(nameLabel);
		name = new TextField();
		name.addStyleName("erp-form-control");
		name.setRequired(true);
		name.setRequiredError(StringConstants.PROVINCE_NAME_CANNOT_BE_NULL);
		name.addValidator(new StringLengthValidator("The Province Name must be 1-255 characters.", 1, 255, false));
		name.setImmediate(true);
		nameLayout.addComponent(name);

		// 编号输入框
		HorizontalLayout codeLayout = new HorizontalLayout();
		codeLayout.addStyleName("erp-form-group erp-form-control-required");
		mainLayout.addComponent(codeLayout);
		Label descriptionLabel = new Label(StringConstants.PROVINCE_CODE);
		descriptionLabel.setWidth("130px");
		descriptionLabel.addStyleName("erp-form-label");
		codeLayout.addComponent(descriptionLabel);
		code = new TextField();
		code.addStyleName("erp-form-control");
		code.addValidator(new StringLengthValidator("The Province Code must be 0-255 characters.", 0, 255, true));
		codeLayout.addComponent(code);
		
		HorizontalLayout descLayout = new HorizontalLayout();
		descLayout.addStyleName("erp-form-group erp-form-control-required");
		mainLayout.addComponent(descLayout);
		Label descLabel = new Label(StringConstants.PROVINCE_DESC);
		descLabel.setWidth("130px");
		descLabel.addStyleName("erp-form-label");
		descLayout.addComponent(descLabel);
		desc = new TextField();
		desc.addStyleName("erp-form-control");
		desc.addValidator(new StringLengthValidator("The Province Description must be 0-255 characters.", 0, 255, true));
		descLayout.addComponent(desc);
		
		// 保存按钮
		submit = new Button(StringConstants.SAVE);
		submit.addStyleName("erp-btn erp-dark");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		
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
