package com.bpt.ui.view.manage.place.place.edit;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.City;
import com.bpt.entity.Country;
import com.bpt.entity.Place;
import com.bpt.entity.Province;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.place.PlaceManageView;
import com.constant.StringConstants;
import com.vaadin.data.Property.ValueChangeEvent;
import com.vaadin.data.Property.ValueChangeListener;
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
@SpringView(name = EditPlaceViewImpl.EDITPLACE_VIEW)
public class EditPlaceViewImpl extends CustomComponent implements BaseView, EditPlaceView {
	public final static String EDITPLACE_VIEW = "editPlaceIdView";
	private EditPlacePresenter presenter;
	private ComboBox countryComboBox;
	private BeanItemContainer<Country> countryContainer;
	private ComboBox provinceComboBox;
	private BeanItemContainer<Province> provinceContainer;
	private ComboBox cityComboBox;
	private BeanItemContainer<City> cityContainer;
	private TextField name;
	private TextField desc;
	private Button commit;
	private Button back;
	private Button delete;

	public EditPlaceViewImpl(@Autowired ApplicationContext context) {
		presenter = context.getBean(EditPlacePresenter.class, this);

		initUI();
		initEvent();
	}

	public void initUI() {
		setSizeFull();
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block");
		
		//自定义容器
		ERPPanel panel = new ERPPanel();
		panel.setWidth("500");
		panel.setHeader("Detail");
		mainLayout.addComponent(panel);
		
		//返回
		back = new Button(StringConstants.BACK);
		back.addStyleName("erp-btn erp-secondary");
		panel.addHeaderComponents(back);
		
		//删除
		delete = new Button(StringConstants.DELETE);
//		operation.addComponent(delete);
//		operation.setComponentAlignment(delete, Alignment.MIDDLE_RIGHT);
		
		//保存
		commit = new Button(StringConstants.SUBMIT);
		commit.addStyleName("erp-btn erp-dark");
		panel.addHeaderComponents(commit);

		
		VerticalLayout formLayout = new VerticalLayout();
		formLayout.addStyleName("erp-form");
		panel.addBodyContent(formLayout);
		
		// 国家名称Lab及国家下拉框
		HorizontalLayout countryLayout = new HorizontalLayout();
		countryLayout.addStyleName("erp-form-group");
		formLayout.addComponent(countryLayout);
		Label countryLabel = new Label(StringConstants.PLACE_COUNTRY);
		countryLabel.setWidth("160px");
		countryLabel.addStyleName("erp-form-label");
		countryLayout.addComponent(countryLabel);
		countryComboBox = new ComboBox();
		countryComboBox.addStyleName("erp-form-control");
		countryContainer = new BeanItemContainer<Country>(Country.class);
		countryComboBox.setContainerDataSource(countryContainer);
		countryComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		countryComboBox.setItemCaptionPropertyId("name");
		countryComboBox.setNullSelectionItemId("");
		countryLayout.addComponent(countryComboBox);
		
		// 省份名称Lab及省份下拉框
		HorizontalLayout provinceLayout = new HorizontalLayout();
		provinceLayout.addStyleName("erp-form-group");
		formLayout.addComponent(provinceLayout);
		Label provinceLabel = new Label(StringConstants.PLACE_PROVINCE);
		provinceLabel.setWidth("160px");
		provinceLabel.addStyleName("erp-form-label");
		provinceLayout.addComponent(provinceLabel);
		provinceComboBox = new ComboBox();
		provinceComboBox.addStyleName("erp-form-control");
		provinceContainer = new BeanItemContainer<Province>(Province.class);
		provinceComboBox.setContainerDataSource(provinceContainer);
		provinceComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		provinceComboBox.setItemCaptionPropertyId("name");
		provinceComboBox.setNullSelectionItemId("");
		provinceLayout.addComponent(provinceComboBox);
		
		// 国家名称Lab及国家下拉框
		HorizontalLayout cityLayout = new HorizontalLayout();
		cityLayout.addStyleName("erp-form-group");
		formLayout.addComponent(cityLayout);
		Label cityLabel = new Label(StringConstants.PLACE_CITY);
		cityLabel.setWidth("160px");
		cityLabel.addStyleName("erp-form-label");
		cityLayout.addComponent(cityLabel);
		cityComboBox = new ComboBox();
		cityComboBox.addStyleName("erp-form-control");
		cityContainer = new BeanItemContainer<City>(City.class);
		cityComboBox.setContainerDataSource(cityContainer);
		cityComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		cityComboBox.setItemCaptionPropertyId("name");
		cityComboBox.setNullSelectionItemId("");
		cityLayout.addComponent(cityComboBox);
		
		HorizontalLayout nameLayout = new HorizontalLayout();
		nameLayout.addStyleName("erp-form-group erp-form-control-required");
		formLayout.addComponent(nameLayout);
		Label nameLabel = new Label(StringConstants.PLACE_DESC);
		nameLabel.setWidth("160px");
		nameLabel.addStyleName("erp-form-label");
		nameLayout.addComponent(nameLabel);
		name = new TextField();
		name.addStyleName("erp-form-control");
		name.setRequired(true);
		name.setRequiredError(StringConstants.PLACE_NAME_CANNOT_BE_NULL);
		name.addValidator(new StringLengthValidator("The Place Name must be 1-255 characters.", 1, 255, false));
		name.setImmediate(true);
		nameLayout.addComponent(name);
		
		HorizontalLayout descLayout = new HorizontalLayout();
		descLayout.addStyleName("erp-form-group");
		formLayout.addComponent(descLayout);
		Label descLabel = new Label(StringConstants.PLACE_DESC);
		descLabel.setWidth("160px");
		descLabel.addStyleName("erp-form-label");
		descLayout.addComponent(descLabel);
		desc = new TextField();
		desc.addStyleName("erp-form-control");
		desc.addValidator(new StringLengthValidator("The Place Description must be 0-255 characters.", 0, 255, true));
		descLayout.addComponent(desc);
       
		descLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));

		

		
		setCompositionRoot(mainLayout);

	}

	public void initEvent() {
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
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				name.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});
		
		desc.addValueChangeListener(e -> {
			try {
				desc.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				desc.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});
		
		// 保存
		commit.addClickListener(e -> {
			commit.setEnabled(false);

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

			presenter.save();
		});
		// 删除
		delete.addClickListener(e-> {
				presenter.delete();
				back();
			});
		// 返回
		back.addClickListener(e->{back();});
	}

	public EditPlacePresenter getPresenter() {
		return presenter;
	}

	// 将卡片上的信息带过来
	public void initPlace(Place place) {
		
		if (place.getCity() != null) {
			if (place.getCity().getProvince() != null) {
				countryComboBox.setValue(place.getCity().getProvince().getCountry());
				provinceComboBox.setValue(place.getCity().getProvince());
				cityComboBox.setValue(place.getCity());
			} else {
				provinceComboBox.clear();

			}
		} else {
			cityComboBox.clear();
		}
		
		if (place.getProvince() != null) {
			if (place.getProvince().getCountry() != null) {
				countryComboBox.setValue(place.getProvince().getCountry());
				provinceComboBox.setValue(place.getProvince());
			} else {
				countryComboBox.clear();

			}
		} else {
			provinceComboBox.clear();
		}
		
		if (place.getCountry() != null) {
			countryComboBox.setValue(place.getCountry());
		} else {
			provinceComboBox.clear();
		}

		if (place.getName() != null) {
			name.setValue(place.getName());
		} else {
			name.clear();
		}
		
		if (place.getDesc() == null)
			desc.clear();
		else
			desc.setValue(place.getDesc());
	}

	@Override
	public void enter(ViewChangeEvent event) {
		// TODO Auto-generated method stub
	}

	// 返回并刷新
	public void back() {
		UI.getCurrent().getNavigator().navigateTo(PlaceManageView.PLACE_MANAGE_VIEW);
		PlaceManageView placeManageView = (PlaceManageView) UI.getCurrent().getNavigator().getCurrentView();
		placeManageView.refresh();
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
		commit.setEnabled(true);
	}

	@Override
	public String getPathName() {
		return "Place details";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.MAP;
	}

	@Override
	public String getViewName() {
		return EDITPLACE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PlaceManageView.PLACE_MANAGE_VIEW;
	}
}
