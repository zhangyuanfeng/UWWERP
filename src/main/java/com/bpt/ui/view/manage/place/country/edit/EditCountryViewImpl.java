package com.bpt.ui.view.manage.place.country.edit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Country;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.manage.place.PlaceManageView;
import com.bpt.util.NotificationUtil;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = EditCountryViewImpl.EDITCOUNTRY_VIEW)
public class EditCountryViewImpl extends CustomComponent implements BaseView, EditCountryView {

	public final static String EDITCOUNTRY_VIEW = "editCountryView";
	private EditCountryPresenter presenter;
	private TextField name;
	private TextField code;
	private TextField desc;
	private Button commit;
	private Button delete;
	private Button back;

	public EditCountryViewImpl(@Autowired ApplicationContext context) {
		presenter = context.getBean(EditCountryPresenter.class, this);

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
				
		HorizontalLayout nameLayout = new HorizontalLayout();
		nameLayout.addStyleName("erp-form-group erp-form-control-requried");
		formLayout.addComponent(nameLayout);
		Label nameLabel = new Label(StringConstants.COUNTRY_NAME);
		nameLabel.setWidth("130px");
		nameLabel.addStyleName("erp-form-label");
		nameLayout.addComponent(nameLabel);
		name = new TextField();
		name.addStyleName("erp-form-control");
		name.setRequired(true);
		name.setRequiredError(StringConstants.COUNTRY_NAME_CANNOT_BE_NULL);
		name.addValidator(new StringLengthValidator("The Country Name must be 1-255 characters.", 1, 255, false));
		name.setImmediate(true);
		nameLayout.addComponent(name);

		// 国家编号
		HorizontalLayout codeLayout = new HorizontalLayout();
		codeLayout.addStyleName("erp-form-group");
		formLayout.addComponent(codeLayout);
		Label codeLabel = new Label(StringConstants.COUNTRY_CODE);
		codeLabel.setWidth("130px");
		codeLabel.addStyleName("erp-form-label");
		codeLayout.addComponent(codeLabel);
		code = new TextField();
		code.addStyleName("erp-form-control");
		code.addValidator(new StringLengthValidator("The Country Code must be 0-255 characters.", 0, 255, true));
		codeLayout.addComponent(code);
		
		HorizontalLayout descLayout = new HorizontalLayout();
		descLayout.addStyleName("erp-form-group");
		formLayout.addComponent(descLayout);
		Label descLabel = new Label(StringConstants.COUNTRY_DESC);
		descLabel.setWidth("130px");
		descLabel.addStyleName("erp-form-label");
		descLayout.addComponent(descLabel);
		desc = new TextField();
		desc.addStyleName("erp-form-control");
		desc.addValidator(new StringLengthValidator("The Country Description must be 0-255 characters.", 0, 255, true));
		descLayout.addComponent(desc);

	}

	public void initEvent() {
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
			
			if (name.getValue().isEmpty()) {
				showInfo(StringConstants.COUNTRY_NAME_CANNOT_BE_NULL);
			} else {
				Country country = presenter.getCountry();
				country.setCode(code.getValue());
				country.setName(name.getValue());
				country.setDesc(desc.getValue());
				presenter.save();
			}
		});
		// 删除
		delete.addClickListener(e -> {
			UI.getCurrent().addWindow(buildDeleteCountryMessageBox());
		});
		// 返回
		back.addClickListener(e -> back());
	}
	public MessageBox buildDeleteCountryMessageBox(){
		// Country删除提示框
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
	// 显示国家信息
	@Override
	public void initCountry(Country country) {
		if (country.getName() != null) {
			name.setValue(country.getName());
		} else {
			name.clear();
		}

		if (country.getCode() != null) {
			code.setValue(country.getCode());
		} else {
			code.clear();
		}

		if (country.getDesc() != null) {
			desc.setValue(country.getDesc());
		} else {
			desc.clear();
		}
	}

	@Override
	public void enter(ViewChangeEvent event) {
	}

	// 返回之前的界面并刷新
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
		return StringConstants.Country_details;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.MAP;
	}

	@Override
	public String getViewName() {
		return EDITCOUNTRY_VIEW;
	}

	@Override
	public String getParentViewName() {
		return PlaceManageView.PLACE_MANAGE_VIEW;
	}
}
