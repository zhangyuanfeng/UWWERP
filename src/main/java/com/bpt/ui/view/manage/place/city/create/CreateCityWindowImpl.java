package com.bpt.ui.view.manage.place.city.create;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.City;
import com.bpt.entity.Country;
import com.bpt.entity.Province;
import com.bpt.ui.view.manage.place.PlaceManageView;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.v7.data.Property.ValueChangeEvent;
import com.vaadin.v7.data.Property.ValueChangeListener;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.StringLengthValidator;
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
public class CreateCityWindowImpl extends Window implements CreateCityWindow {

	private ComboBox countryComboBox;
	private ComboBox provinceComboBox;
	private BeanItemContainer<Country> countryContainer;
	private BeanItemContainer<Province> provinceContainer;
	private TextField code;
	private TextField name;
	private TextField desc;
	private Button submit;

	private CreateCityPresenter presenter;

	public CreateCityWindowImpl(@Autowired ApplicationContext context) {
		initUI();
		initEvent();

		presenter = context.getBean(CreateCityPresenter.class, this);
		presenter.init();
	}

	public void initUI() {
		setCaption(StringConstants.Add_City);
		center();
		
		setModal(true);
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-form");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);
		
		// 国家名称Lab及下拉框
		HorizontalLayout countryLayout = new HorizontalLayout();
		countryLayout.addStyleName("erp-form-group");
		mainLayout.addComponent(countryLayout);
		Label countryLabel = new Label(StringConstants.PROVINCE_COUNTRY);
		countryLabel.setWidth("120px");
		countryLabel.addStyleName("erp-form-label");
		countryLayout.addComponent(countryLabel);
		countryComboBox = new ComboBox();
		countryComboBox.addStyleName("erp-form-control");
		countryContainer = new BeanItemContainer<Country>(Country.class);
		countryComboBox.setContainerDataSource(countryContainer);
		countryComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		countryComboBox.setItemCaptionPropertyId("name");
		countryLayout.addComponent(countryComboBox);

		// 省份名称Lab及下拉框
		HorizontalLayout provinceLayout = new HorizontalLayout();
		provinceLayout.addStyleName("erp-form-group erp-form-control-required");
		mainLayout.addComponent(provinceLayout);
		Label provinceLabel = new Label(StringConstants.CITY_PROVINCE);
		provinceLabel.setWidth("120px");
		provinceLabel.addStyleName("erp-form-label");
		provinceLayout.addComponent(provinceLabel);
		provinceComboBox = new ComboBox();
		provinceComboBox.addStyleName("erp-form-control");
		provinceComboBox.setRequired(true);
		provinceComboBox.setRequiredError(StringConstants.PROVINCE_CANNOT_BE_NULL);
		provinceContainer = new BeanItemContainer<Province>(Province.class);
		provinceComboBox.setContainerDataSource(provinceContainer);
		provinceComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		provinceComboBox.setItemCaptionPropertyId("name");
		provinceLayout.addComponent(provinceComboBox);

		// 城市名称Lab
		HorizontalLayout nameLayout = new HorizontalLayout();
		nameLayout.addStyleName("erp-form-group  erp-form-control-required");
		mainLayout.addComponent(nameLayout);
		Label nameLabel = new Label(StringConstants.CITY_NAME);
		nameLabel.addStyleName("erp-form-label");
		nameLabel.setWidth("120px");
		nameLayout.addComponent(nameLabel);
		name = new TextField();
		name.addStyleName("erp-form-control");
		name.setRequired(true);
		name.setRequiredError(StringConstants.CITY_NAME_CANNOT_BE_NULL);
		name.addValidator(new StringLengthValidator("The City Name must be 1-255 characters.", 1, 255, false));
		name.setImmediate(true);
		nameLayout.addComponent(name);

		// 城市及编号输入框
		HorizontalLayout codeLayout = new HorizontalLayout();
		codeLayout.addStyleName("erp-form-group");
		mainLayout.addComponent(codeLayout);
		Label descriptionLabel = new Label(StringConstants.CITY_CODE);
		descriptionLabel.addStyleName("erp-form-label");
		descriptionLabel.setWidth("120px");
		codeLayout.addComponent(descriptionLabel);
		code = new TextField();
		code.addStyleName("erp-form-control");
		code.addValidator(new StringLengthValidator("The City Code must be 0-255 characters.", 0, 255, true));
		codeLayout.addComponent(code);
		
		HorizontalLayout descLayout = new HorizontalLayout();
		descLayout.addStyleName("erp-form-group");
		mainLayout.addComponent(descLayout);
		Label descLabel = new Label(StringConstants.CITY_DESC);
		descLabel.addStyleName("erp-form-label");
		descLabel.setWidth("120px");
		descLayout.addComponent(descLabel);
		desc = new TextField();
		desc.addStyleName("erp-form-control");
		desc.addValidator(new StringLengthValidator("The City Description must be 0-255 characters.", 0, 255, true));
		descLayout.addComponent(desc);
		
		// 保存按钮
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

	
	}

	public void initEvent() {
		// 国家值改变时，省份下拉框的值对应到当前国家
		countryComboBox.addValueChangeListener(new ValueChangeListener() {
			@Override
			public void valueChange(ValueChangeEvent event) {
				Country country = (Country) event.getProperty().getValue();
				presenter.initProvinceList(country);
			}
		});
		
		provinceComboBox.addValueChangeListener(e -> {
			try {
				provinceComboBox.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				provinceComboBox.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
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
		
		code.addValueChangeListener(e -> {
			try {
				code.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				code.setValidationVisible(true);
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
		
		// 提交
		submit.addClickListener(e -> {
			submit.setEnabled(false);
			
			if (provinceComboBox.getValue() == null) {
				NotificationUtil.error(StringConstants.PROVINCE_CANNOT_BE_NULL);
				return;
			}

			if (name.getValue().isEmpty()) {
				NotificationUtil.error(StringConstants.PROVINCE_NAME_CANNOT_BE_NULL);
				return;
			}
			
			City city = presenter.getCity();
			city.setName(name.getValue());
			city.setCode(code.getValue());
			city.setDesc(desc.getValue());
			city.setProvince((Province) provinceComboBox.getValue());
			
			presenter.submit();
		});
	}

	@Override
	public void setProvinceList(List<Province> provinceList) {
		provinceContainer.removeAllItems();
		provinceContainer.addAll(provinceList);

	}

	@Override
	public void setCountryList(List<Country> countryList) {
		countryContainer.removeAllItems();
		countryContainer.addAll(countryList);
	}

	@Override
	public void showError(String info) {
		NotificationUtil.error(info);
	}

	@Override
	public void setCity(City city) {
		if (city.getProvince() != null) {
			provinceComboBox.setValue(city.getProvince());
			// 如果省存在，再去处理国家
			if (city.getProvince().getCountry() != null) {
				countryComboBox.setValue(city.getProvince().getCountry());
			}
		}

		if (city.getName() != null)
			name.setValue(city.getName());

		if (city.getCode() != null)
			code.setValue(city.getCode());
		
		if (city.getDesc() != null)
			desc.setValue(city.getDesc());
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
