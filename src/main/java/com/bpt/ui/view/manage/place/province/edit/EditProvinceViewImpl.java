package com.bpt.ui.view.manage.place.province.edit;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Country;
import com.bpt.entity.Province;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.place.PlaceManageView;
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
@SpringView(name = EditProvinceViewImpl.EDITPROVINCE_VIEW)
public class EditProvinceViewImpl extends CustomComponent implements BaseView, EditProvinceView {
	public final static String EDITPROVINCE_VIEW = "editProvinceView";
	private EditProvincePresenter presenter;
	private ComboBox countryComboBox;
	private TextField name;
	private TextField code;
	private TextField desc;
	private Button commit;
	private Button back;
	private Button delete;
	private BeanItemContainer<Country> countryContainer;

	public EditProvinceViewImpl(@Autowired ApplicationContext context) {
		presenter = context.getBean(EditProvincePresenter.class, this);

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
		operation.setWidth("220px");

		back = new Button(StringConstants.BACK);
		operation.addComponent(back);
		operation.setComponentAlignment(back, Alignment.MIDDLE_LEFT);
		delete = new Button(StringConstants.DELETE);
		operation.addComponent(delete);
		operation.setComponentAlignment(delete, Alignment.MIDDLE_RIGHT);

		// 国家名称Lab及下拉框
		VerticalLayout countryLayout = new VerticalLayout();
		mainLayout.addComponent(countryLayout);
		Label countryLabel = new Label(StringConstants.PROVINCE_COUNTRY);
		countryLayout.addComponent(countryLabel);
		countryComboBox = new ComboBox();
		countryComboBox.setRequired(true);
		countryComboBox.setRequiredError(StringConstants.COUNTRY_CANNOT_BE_NULL);
		countryContainer = new BeanItemContainer<Country>(Country.class);
		countryComboBox.setContainerDataSource(countryContainer);
		countryComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		countryComboBox.setItemCaptionPropertyId("name");
		countryLayout.addComponent(countryComboBox);

		// 省份名称Lab及输入框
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

		// 省份编号Lab及输入框
		VerticalLayout codeLayout = new VerticalLayout();
		mainLayout.addComponent(codeLayout);
		Label descriptionLabel = new Label(StringConstants.PROVINCE_CODE);
		codeLayout.addComponent(descriptionLabel);
		code = new TextField();
		code.addValidator(new StringLengthValidator("The Province Code must be 0-255 characters.", 0, 255, true));
		codeLayout.addComponent(code);
		
		VerticalLayout descLayout = new VerticalLayout();
		mainLayout.addComponent(descLayout);
		Label descLabel = new Label(StringConstants.PROVINCE_DESC);
		descLayout.addComponent(descLabel);
		desc = new TextField();
		desc.addValidator(new StringLengthValidator("The Province Description must be 0-255 characters.", 0, 255, true));
		descLayout.addComponent(desc);
       
		descLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));

		commit = new Button(StringConstants.SUBMIT);
		commit.setWidth("220px");
		descLayout.addComponent(commit);

		setSizeFull();
		setCompositionRoot(panel);

	}

	public void initEvent() {
		countryComboBox.addValueChangeListener(e -> {
			try {
				countryComboBox.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				countryComboBox.setValidationVisible(true);
				commit.setEnabled(false);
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
		
		code.addValueChangeListener(e -> {
			try {
				code.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				code.setValidationVisible(true);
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

			Province province = presenter.getProvince();
			province.setName(name.getValue());
			province.setCode(code.getValue());
			province.setDesc(desc.getValue());
			province.setCountry((Country) countryComboBox.getValue());
			if (countryComboBox.getValue() != null) {
				if (name.getValue().isEmpty())
					showInfo(StringConstants.PROVINCE_NAME_CANNOT_BE_NULL);
				else {
					presenter.save();
				}
			} else {
				showInfo(StringConstants.COUNTRY_CANNOT_BE_NULL);
			}
		});
		// 删除
		delete.addClickListener(e-> {
				presenter.delete();
			});
		// 返回
		back.addClickListener(e->{back();});
	}

	public EditProvincePresenter getPresenter() {
		return presenter;
	}

	// 将卡片上的信息带过来
	public void initCountry(Province province) {
		countryComboBox.setValue(province.getCountry());
		if (province.getName()==null)
			name.clear();
		else
			name.setValue(province.getName());
		
		if (province.getCode() == null) {
			code.clear();
		} else {
			code.setValue(province.getCode());
		}

		if (province.getDesc() == null) {
			desc.clear();
		} else {
			desc.setValue(province.getDesc());
		}
	}

	// 初始化国家下拉框
	public void initCountryCombox(List<Country> countryList) {
		countryContainer.removeAllItems();
		countryContainer.addAll(countryList);
		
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
	public void submitEnable() {
		commit.setEnabled(true);
	}

	@Override
	public String getPathName() {
		return "Province details";
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.MAP;
	}

	@Override
	public String getViewName() {
		return EDITPROVINCE_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PlaceManageView.PLACE_MANAGE_VIEW;
	}
}
