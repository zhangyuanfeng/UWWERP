package com.bpt.ui.view.manage.place.place.create;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.City;
import com.bpt.entity.Country;
import com.bpt.entity.Place;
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
public class CreatePlaceWindowImpl extends Window implements CreatePlaceWindow {

	private ComboBox countryComboBox;
	private BeanItemContainer<Country> countryContainer;
	private ComboBox provinceComboBox;
	private BeanItemContainer<Province> provinceContainer;
	private ComboBox cityComboBox;
	private BeanItemContainer<City> cityContainer;
	private TextField name;
	private TextField desc;
	private CreatePlacePresenter presenter;
	private Button submit;

	public CreatePlaceWindowImpl(@Autowired ApplicationContext context) {
		initUI();
		initEvent();

		presenter = context.getBean(CreatePlacePresenter.class, this);
		presenter.init();
	}

	private void initEvent() {
		// 国家值改变时，省份下拉框的值对应到当前国家
		countryComboBox.addValueChangeListener(new ValueChangeListener() {
			@Override
			public void valueChange(ValueChangeEvent event) {
				Country country = (Country) event.getProperty().getValue();
				presenter.initProvinceList(country);
				cityContainer.removeAllItems();
			}
		});
		
		provinceComboBox.addValueChangeListener(new ValueChangeListener() {
			@Override
			public void valueChange(ValueChangeEvent event) {
				Province province = (Province) event.getProperty().getValue();
				presenter.initCityList(province);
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
				showInfo(StringConstants.PLACE_NAME_CANNOT_BE_NULL);
				return;
			}

			Place place = presenter.getPlace();
			
			place.setCity((City) cityComboBox.getValue());
			place.setProvince((Province) provinceComboBox.getValue());
			place.setCountry((Country) countryComboBox.getValue());
			place.setName(name.getValue());
			place.setDesc(desc.getValue());
			
			presenter.submit();

		});

	}

	private void initUI() {
		addStyleName("default-textfield");

		Panel panel = new Panel();
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		// 国家名称Lab及国家下拉框
		VerticalLayout countryLayout = new VerticalLayout();
		mainLayout.addComponent(countryLayout);
		Label countryLabel = new Label(StringConstants.PLACE_COUNTRY);
		countryLayout.addComponent(countryLabel);
		countryComboBox = new ComboBox();
		countryContainer = new BeanItemContainer<Country>(Country.class);
		countryComboBox.setContainerDataSource(countryContainer);
		countryComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		countryComboBox.setItemCaptionPropertyId("name");
		countryComboBox.setNullSelectionItemId("");
		countryLayout.addComponent(countryComboBox);
		
		// 省份名称Lab及省份下拉框
		VerticalLayout provinceLayout = new VerticalLayout();
		mainLayout.addComponent(provinceLayout);
		Label provinceLabel = new Label(StringConstants.PLACE_PROVINCE);
		provinceLayout.addComponent(provinceLabel);
		provinceComboBox = new ComboBox();
		provinceContainer = new BeanItemContainer<Province>(Province.class);
		provinceComboBox.setContainerDataSource(provinceContainer);
		provinceComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		provinceComboBox.setItemCaptionPropertyId("name");
		provinceComboBox.setNullSelectionItemId("");
		provinceLayout.addComponent(provinceComboBox);
		
		// 国家名称Lab及国家下拉框
		VerticalLayout cityLayout = new VerticalLayout();
		mainLayout.addComponent(cityLayout);
		Label cityLabel = new Label(StringConstants.PLACE_CITY);
		cityLayout.addComponent(cityLabel);
		cityComboBox = new ComboBox();
		cityContainer = new BeanItemContainer<City>(City.class);
		cityComboBox.setContainerDataSource(cityContainer);
		cityComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		cityComboBox.setItemCaptionPropertyId("name");
		cityComboBox.setNullSelectionItemId("");
		cityLayout.addComponent(cityComboBox);
		
		VerticalLayout nameLayout = new VerticalLayout();
		mainLayout.addComponent(nameLayout);
		Label nameLabel = new Label(StringConstants.PLACE_NAME);
		nameLayout.addComponent(nameLabel);
		name = new TextField();
		name.setRequired(true);
		name.setRequiredError(StringConstants.PLACE_NAME_CANNOT_BE_NULL);
		name.addValidator(new StringLengthValidator("The Place Name must be 1-255 characters.", 1, 255, false));
		name.setImmediate(true);
		nameLayout.addComponent(name);
		
		VerticalLayout descLayout = new VerticalLayout();
		mainLayout.addComponent(descLayout);
		Label descLabel = new Label(StringConstants.PLACE_DESC);
		descLayout.addComponent(descLabel);
		desc = new TextField();
		desc.addValidator(new StringLengthValidator("The Place Description must be 0-255 characters.", 0, 255, true));
		descLayout.addComponent(desc);
		
		// 留白
		descLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));
		
		// 保存按钮
		submit = new Button(StringConstants.SAVE);
		submit.setWidth("100%");
		descLayout.addComponent(submit);

		panel.setContent(mainLayout);
		setContent(panel);

		setCaption("Add Place");
		center();
		setModal(true);
	}

	@Override
	public void showInfo(String info) {
		Notification.show(info);
	}

	@Override
	public void setPlace(Place place) {
		if (place.getCity()!= null) {
			cityComboBox.setValue(place.getCity());
			if (place.getCity().getProvince() != null) {
				provinceComboBox.setValue(place.getCity().getProvince());
				countryComboBox.setValue(place.getCity().getProvince().getCountry());
			}
		}
		
		if (place.getProvince() != null) {
			provinceComboBox.setValue(place.getProvince());
			if (place.getProvince().getCountry() != null) {
				countryComboBox.setValue(place.getProvince().getCountry());
			}
		}
		
		if (place.getCountry() != null) {
			countryComboBox.setValue(place.getCountry());
		}

		if (place.getName() != null)
			name.setValue(place.getName());
		
		if (place.getDesc() != null)
			desc.setValue(place.getDesc());
	}

	@Override
	public void submitAfter() {
		close();
		PlaceManageView placeManageView = (PlaceManageView) UI.getCurrent().getNavigator().getCurrentView();
		placeManageView.refresh();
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
	public void setCityList(List<City> CityList) {
		cityContainer.removeAllItems();
		cityContainer.addAll(CityList);
	}
	
	@Override
	public void submitEnable() {
		submit.setEnabled(true);
	}
}
