package com.bpt.ui.view.manage.place.country.create;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Country;
import com.bpt.ui.view.manage.place.PlaceManageView;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.shared.ui.label.ContentMode;
import com.vaadin.ui.Button;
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
public class CreateCountryWindowImpl extends Window implements CreateCountryWindow {

	private TextField name;
	private TextField code;
	private TextField desc;
	private CreateCountryPresenter presenter;

	private Button submit;

	public CreateCountryWindowImpl(@Autowired ApplicationContext context) {
		initUI();
		initEvent();

		presenter = context.getBean(CreateCountryPresenter.class, this);
		presenter.init();
	}

	private void initEvent() {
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
			submit.setEnabled(false);
			
			if (name.getValue().isEmpty()) {
				Notification.show(StringConstants.COUNTRY_NAME_CANNOT_BE_NULL);
			} else {
				Country country = presenter.getCountry();
				country.setName(name.getValue());
				country.setCode(code.getValue());
				country.setDesc(desc.getValue());
				presenter.submit(country);
			}
		});

	}

	private void initUI() {
		addStyleName("default-textfield");
		// 主布局
		Panel panel = new Panel();
		VerticalLayout mainlayout = new VerticalLayout();
		mainlayout.setSpacing(true);
		mainlayout.setMargin(true);

		VerticalLayout nameLayout = new VerticalLayout();
		mainlayout.addComponent(nameLayout);
		Label nameLabel = new Label(StringConstants.COUNTRY_NAME);
		nameLayout.addComponent(nameLabel);
		name = new TextField();
		name.setRequired(true);
		name.setRequiredError(StringConstants.COUNTRY_NAME_CANNOT_BE_NULL);
		name.addValidator(new StringLengthValidator("The Country Name must be 1-255 characters.", 1, 255, false));
		name.setImmediate(true);
		nameLayout.addComponent(name);

		VerticalLayout codeLayout = new VerticalLayout();
		mainlayout.addComponent(codeLayout);
		Label codeLabel = new Label(StringConstants.COUNTRY_CODE);
		codeLayout.addComponent(codeLabel);
		code = new TextField();
		code.addValidator(new StringLengthValidator("The Country Code must be 0-255 characters.", 0, 255, true));
		codeLayout.addComponent(code);
		
		VerticalLayout descLayout = new VerticalLayout();
		mainlayout.addComponent(descLayout);
		Label descLabel = new Label(StringConstants.COUNTRY_DESC);
		descLayout.addComponent(descLabel);
		desc = new TextField();
		desc.addValidator(new StringLengthValidator("The Country Description must be 0-255 characters.", 0, 255, true));
		descLayout.addComponent(desc);
		
		descLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));

		// 保存按钮
		submit = new Button(StringConstants.SAVE);
		submit.setWidth("100%");
		descLayout.addComponent(submit);
		panel.setContent(mainlayout);

		setContent(panel);
		center();
		setCaption("Add Country");
		setModal(true);

	}

	@Override
	public void showError(String info) {
		Notification.show(info);
	}

	@Override
	public void submitAfter() {
		close();
		PlaceManageView placeManageView = (PlaceManageView) UI.getCurrent().getNavigator().getCurrentView();
		placeManageView.refresh();
	}

	@Override
	public void setCountry(Country country) {
		if (country.getName() != null)
			name.setValue(country.getName());

		if (country.getCode() != null)
			code.setValue(country.getCode());
		
		if (country.getDesc() != null)
			desc.setValue(country.getDesc());
	}
	
	@Override
	public void submitEnable() {
		submit.setEnabled(true);
	}
}
