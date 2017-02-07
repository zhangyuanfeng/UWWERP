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
import com.constant.StringConstants;
import com.vaadin.data.Property.ValueChangeEvent;
import com.vaadin.data.Property.ValueChangeListener;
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
		addStyleName("default-textfield");
		// 主布局
		Panel panel = new Panel();
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		// 国家名称Lab及下拉框
		VerticalLayout countryLayout = new VerticalLayout();
		mainLayout.addComponent(countryLayout);
		Label countryLabel = new Label(StringConstants.PROVINCE_COUNTRY);
		countryLayout.addComponent(countryLabel);
		countryComboBox = new ComboBox();
		countryContainer = new BeanItemContainer<Country>(Country.class);
		countryComboBox.setContainerDataSource(countryContainer);
		countryComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		countryComboBox.setItemCaptionPropertyId("name");
		countryLayout.addComponent(countryComboBox);

		// 省份名称Lab及下拉框
		VerticalLayout provinceLayout = new VerticalLayout();
		mainLayout.addComponent(provinceLayout);
		Label provinceLabel = new Label(StringConstants.CITY_PROVINCE);
		provinceLayout.addComponent(provinceLabel);
		provinceComboBox = new ComboBox();
		provinceComboBox.setRequired(true);
		provinceComboBox.setRequiredError(StringConstants.PROVINCE_CANNOT_BE_NULL);
		provinceContainer = new BeanItemContainer<Province>(Province.class);
		provinceComboBox.setContainerDataSource(provinceContainer);
		provinceComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		provinceComboBox.setItemCaptionPropertyId("name");
		provinceLayout.addComponent(provinceComboBox);

		// 城市名称Lab
		VerticalLayout nameLayout = new VerticalLayout();
		mainLayout.addComponent(nameLayout);
		Label nameLabel = new Label(StringConstants.CITY_NAME);
		nameLayout.addComponent(nameLabel);
		name = new TextField();
		name.setRequired(true);
		name.setRequiredError(StringConstants.CITY_NAME_CANNOT_BE_NULL);
		name.addValidator(new StringLengthValidator("The City Name must be 1-255 characters.", 1, 255, false));
		name.setImmediate(true);
		nameLayout.addComponent(name);

		// 城市及编号输入框
		VerticalLayout codeLayout = new VerticalLayout();
		mainLayout.addComponent(codeLayout);
		Label descriptionLabel = new Label(StringConstants.CITY_CODE);
		codeLayout.addComponent(descriptionLabel);
		code = new TextField();
		code.addValidator(new StringLengthValidator("The City Code must be 0-255 characters.", 0, 255, true));
		codeLayout.addComponent(code);
		
		VerticalLayout descLayout = new VerticalLayout();
		mainLayout.addComponent(descLayout);
		Label descLabel = new Label(StringConstants.CITY_DESC);
		descLayout.addComponent(descLabel);
		desc = new TextField();
		desc.addValidator(new StringLengthValidator("The City Description must be 0-255 characters.", 0, 255, true));
		descLayout.addComponent(desc);
		
		descLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));

		// 保存按钮
		submit = new Button(StringConstants.SUBMIT);
		submit.setWidth("100%");

		descLayout.addComponent(submit);
		panel.setContent(mainLayout);

		setCaption("Add City");
		center();
		setContent(panel);
		setModal(true);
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
				Notification.show(invalidValueException.getMessage());
				provinceComboBox.setValidationVisible(true);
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
		
		// 提交
		submit.addClickListener(e -> {
			submit.setEnabled(false);
			
			if (provinceComboBox.getValue() == null) {
				Notification.show(StringConstants.PROVINCE_CANNOT_BE_NULL);
				return;
			}

			if (name.getValue().isEmpty()) {
				Notification.show(StringConstants.PROVINCE_NAME_CANNOT_BE_NULL);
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
		Notification.show(info);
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
