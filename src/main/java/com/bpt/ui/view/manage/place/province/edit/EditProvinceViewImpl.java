package com.bpt.ui.view.manage.place.province.edit;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Country;
import com.bpt.entity.Province;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.place.PlaceManageView;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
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
		setSizeFull();
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.addStyleName("erp-box-block");
		setCompositionRoot(mainLayout);
		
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
		delete.addStyleName("erp-btn erp-danger");
		panel.addHeaderComponents(delete);
		//保存
		commit = new Button(StringConstants.SUBMIT);
		commit.addStyleName("erp-btn erp-dark");
		panel.addHeaderComponents(commit);
		
		//form
		VerticalLayout formLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-form");
		formLayout.setSpacing(true);
		panel.addBodyContent(formLayout);
		
		// 国家名称Lab及下拉框
		HorizontalLayout countryLayout = new HorizontalLayout();
		countryLayout.addStyleName("erp-form-group erp-form-control-required");
		formLayout.addComponent(countryLayout);
		Label countryLabel = new Label(StringConstants.PROVINCE_COUNTRY);
		countryLabel.setWidth("130px");
		countryLabel.addStyleName("erp-form-label");
		countryLayout.addComponent(countryLabel);
		countryComboBox = new ComboBox();
		countryComboBox.addStyleName("erp-form-control");
		countryComboBox.setRequired(true);
		countryComboBox.setRequiredError(StringConstants.COUNTRY_CANNOT_BE_NULL);
		countryContainer = new BeanItemContainer<Country>(Country.class);
		countryComboBox.setContainerDataSource(countryContainer);
		countryComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		countryComboBox.setItemCaptionPropertyId("name");
		countryLayout.addComponent(countryComboBox);

		// 省份名称Lab及输入框
		HorizontalLayout nameLayout = new HorizontalLayout();
		nameLayout.addStyleName("erp-form-group erp-form-control-required");
		formLayout.addComponent(nameLayout);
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

		// 省份编号Lab及输入框
		HorizontalLayout codeLayout = new HorizontalLayout();
		codeLayout.addStyleName("erp-form-group");
		formLayout.addComponent(codeLayout);
		Label descriptionLabel = new Label(StringConstants.PROVINCE_CODE);
		descriptionLabel.setWidth("130px");
		descriptionLabel.addStyleName("erp-form-label");
		codeLayout.addComponent(descriptionLabel);
		code = new TextField();
		code.addStyleName("erp-form-control");
		code.addValidator(new StringLengthValidator("The Province Code must be 0-255 characters.", 0, 255, true));
		codeLayout.addComponent(code);
		
		HorizontalLayout descLayout = new HorizontalLayout();
		descLayout.addStyleName("erp-form-group");
		formLayout.addComponent(descLayout);
		Label descLabel = new Label(StringConstants.PROVINCE_DESC);
		descLabel.setWidth("130px");
		descLabel.addStyleName("erp-form-label");
		descLayout.addComponent(descLabel);
		desc = new TextField();
		desc.addStyleName("erp-form-control");
		desc.addValidator(new StringLengthValidator("The Province Description must be 0-255 characters.", 0, 255, true));
		descLayout.addComponent(desc);

	
	}

	public void initEvent() {
		countryComboBox.addValueChangeListener(e -> {
			try {
				countryComboBox.validate();
				commit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				countryComboBox.setValidationVisible(true);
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
				UI.getCurrent().addWindow(buildDeleteProvinceMessageBox());
			});
		// 返回
		back.addClickListener(e->{back();});
	}

	public EditProvincePresenter getPresenter() {
		return presenter;
	}
	public MessageBox buildDeleteProvinceMessageBox(){
		// Province删除提示框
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
		NotificationUtil.show(info);
		
	}

	@Override
	public void submitEnable() {
		commit.setEnabled(true);
	}

	@Override
	public String getPathName() {
		return StringConstants.Province_details;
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
