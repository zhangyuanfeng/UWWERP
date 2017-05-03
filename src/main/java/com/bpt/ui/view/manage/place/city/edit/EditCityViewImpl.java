package com.bpt.ui.view.manage.place.city.edit;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.City;
import com.bpt.entity.Country;
import com.bpt.entity.Province;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.place.PlaceManageView;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.data.Property.ValueChangeEvent;
import com.vaadin.data.Property.ValueChangeListener;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.StringLengthValidator;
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
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = EditCityViewImpl.EDITCITY_VIEW)
public class EditCityViewImpl extends CustomComponent implements BaseView, EditCityView {

	public final static String EDITCITY_VIEW = "editCityView";
	private EditCityPresenter presenter;
	private ComboBox countryComboBox;
	private ComboBox provinceComboBox;
	private BeanItemContainer<Country> countryContainer;
	private BeanItemContainer<Province> provinceContainer;
	private TextField name;
	private TextField code;
	private TextField desc;
	private Button commit;
	private Button delete;
	private Button back;

	public EditCityViewImpl(@Autowired ApplicationContext context) {

		initUI();
		initEvent();

		presenter = context.getBean(EditCityPresenter.class, this);
	}

	private void initEvent() {
		// 国家值改变时，省份下拉框的值对应到当前国家
		countryComboBox.addValueChangeListener(new ValueChangeListener() {
			@Override
			public void valueChange(ValueChangeEvent event) {
				Country country = (Country) event.getProperty().getValue();
				presenter.initProvinceList(country);
			}
		});
		// 返回
		back.addClickListener(e -> {
			back();
		});
		
		provinceComboBox.addValueChangeListener(e -> {
			try {
				provinceComboBox.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				provinceComboBox.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});
		
		name.addValueChangeListener(e -> {
			try {
				name.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				name.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});
		
		code.addValueChangeListener(e -> {
			try {
				code.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				code.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});
		
		desc.addValueChangeListener(e -> {
			try {
				desc.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				desc.setValidationVisible(true);
				commit.setEnabled(false);
			}
		});
		
		// 保存
		commit.addClickListener(e -> {
			commit.setEnabled(false);
			
			if (provinceComboBox.getValue() == null) {
				showError(StringConstants.PROVINCE_CANNOT_BE_NULL);
				return;

			}
			if (name.getValue().isEmpty()) {
				showError(StringConstants.CITY_NAME_CANNOT_BE_NULL);
				return;
			}
			
			City city = presenter.getCity();
			city.setCode(code.getValue());
			city.setName(name.getValue());
			city.setDesc(desc.getValue());
			city.setProvince((Province) provinceComboBox.getValue());
			
			presenter.submit();

		});
		// 删除
		delete.addClickListener(e -> {
			UI.getCurrent().addWindow(buildDeleteCityMessageBox());
		});

		countryComboBox.addValueChangeListener(new ValueChangeListener() {

			@Override
			public void valueChange(ValueChangeEvent event) {
				Country country = (Country) event.getProperty().getValue();
				presenter.initProvinceList(country);
			}

		});
	}
	public MessageBox buildDeleteCityMessageBox(){
		// City删除提示框
		MessageBox box = new MessageBox();
		box.setBtnDeleteIcon();
		box.setInfo("Are you sure you want to delete？");
		box.setYesBtnEvent(e ->{
			box.close();
			// 删除
			presenter.delete();
		});
		box.setNoBtnEvent(e->{box.close();});
		return box;
	}
	private void initUI() {
		addStyleName("default-textfield");
		
		Panel panel = new Panel();
		panel.setSizeFull();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);

		HorizontalLayout operation = new HorizontalLayout();
		mainLayout.addComponent(operation);
		operation.setWidth("220px");

		back = new Button(StringConstants.BACK);
		operation.addComponent(back);
		operation.setComponentAlignment(back, Alignment.MIDDLE_LEFT);
		delete = new Button(StringConstants.DELETE);
		operation.addComponent(delete);
		operation.setComponentAlignment(delete, Alignment.MIDDLE_RIGHT);

		// 国家名称Lab及国家下拉框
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

		// 省份名称Lab及省份下拉框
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
		
		// 城市名称Lab及输入框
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
		
		// 城市编号Lab及输入框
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

		commit = new Button(StringConstants.SUBMIT);
		commit.setWidth("220px");
		descLayout.addComponent(commit);

		setSizeFull();
		setCompositionRoot(panel);

	}

	@Override
	public void enter(ViewChangeEvent event) {

	}

	// 返回刷新
	@Override
	public void back() {
		UI.getCurrent().getNavigator().navigateTo(PlaceManageView.PLACE_MANAGE_VIEW);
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
	public void setCity(City city) {
		if (city.getProvince() != null) {
			// 如果省存在，再去处理国家
			if (city.getProvince().getCountry() != null) {
				countryComboBox.setValue(city.getProvince().getCountry());
				provinceComboBox.setValue(city.getProvince());
			} else {
				countryComboBox.clear();

			}
		} else {
			provinceComboBox.clear();
		}

		if (city.getName() != null) {
			name.setValue(city.getName());
		} else {
			name.clear();
		}
		if (city.getCode() != null) {
			code.setValue(city.getCode());
		} else {
			code.clear();
		}
		if (city.getDesc() != null) {
			desc.setValue(city.getDesc());
		} else {
			desc.clear();
		}
	}

	@Override
	public void showError(String info) {
		NotificationUtil.error(info);
	}

	@Override
	public void init(Integer id) {
		presenter.init(id);
	}

	@Override
	public void submitEnable() {
		commit.setEnabled(true);
	}

	@Override
	public String getPathName() {
		return StringConstants.City_details;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.MAP;
	}

	@Override
	public String getViewName() {
		return EDITCITY_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PlaceManageView.PLACE_MANAGE_VIEW;
	}
}
