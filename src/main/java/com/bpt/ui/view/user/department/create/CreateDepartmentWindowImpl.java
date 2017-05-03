package com.bpt.ui.view.user.department.create;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;
import com.bpt.ui.view.user.department.query.QueryDepartmentViewImpl;
import com.bpt.util.StringUtils;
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
public class CreateDepartmentWindowImpl extends Window implements CreateDepartmentWindow {

	private CreateDepartmentPresenter presenter;
	private BeanItemContainer<Company> companyContainer;
	private ComboBox companyComboBox;
	private TextField name;
	private Button submit;

	public CreateDepartmentWindowImpl(@Autowired ApplicationContext context) {
		initUI();
		initEvent();

		presenter = context.getBean(CreateDepartmentPresenter.class, this);
		presenter.init();
	}

	private void initUI() {
		//addStyleName("default-textfield");

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-form");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);

		HorizontalLayout companyLayout = new HorizontalLayout();
		companyLayout.addStyleName("erp-form-group erp-form-control-required");
		mainLayout.addComponent(companyLayout);
		
		Label companyLabel = new Label(StringConstants.DEPARTMENT_COMPANY);
		companyLabel.setWidth("130px");
		companyLabel.addStyleName("erp-form-label");
		companyLayout.addComponent(companyLabel);
		companyComboBox = new ComboBox();
		companyComboBox.addStyleName("erp-form-control");
		companyComboBox.setRequired(true);
		companyComboBox.setRequiredError(StringConstants.DEPARTMENT_COMPANY_CANNOT_BE_NULL);
		companyComboBox.setImmediate(true);
		companyContainer = new BeanItemContainer<Company>(Company.class);
		companyComboBox.setContainerDataSource(companyContainer);
		companyComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		companyComboBox.setItemCaptionPropertyId("companyName");
		companyLayout.addComponent(companyComboBox);

		HorizontalLayout nameLayout = new HorizontalLayout();
		nameLayout.addStyleName("erp-form-group erp-form-control-required");
		mainLayout.addComponent(nameLayout);
		
		Label nameLabel = new Label(StringConstants.DEPARTMENT_NAME);
		nameLabel.setWidth("130px");
		nameLabel.addStyleName("erp-form-label");
		nameLayout.addComponent(nameLabel);
		name = new TextField();
		name.addStyleName("erp-form-control");
		name.setRequired(true);
		name.setRequiredError(StringConstants.DEPARTMENT_NAME_CANNOT_BE_NULL);
		name.addValidator(new StringLengthValidator("The Department Name must be 1-50 characters.", 1, 50, false));
		name.setImmediate(true);
		nameLayout.addComponent(name);
		
		// 留白
	//	nameLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));
		
		// 保存按钮
		submit = new Button(StringConstants.SAVE);
		submit.addStyleName("erp-btn erp-dark");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

	

		setCaption(StringConstants.ADD_DEPARTMENT);
		center();
		setModal(true);
	}

	private void initEvent() {
		companyComboBox.addValueChangeListener(e -> {
			try {
				companyComboBox.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				companyComboBox.setValidationVisible(true);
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
		
		submit.addClickListener(e -> {
			submit.setEnabled(false);
			
			if (companyComboBox.getValue() == null) {
				showInfo(StringConstants.DEPARTMENT_COMPANY_CANNOT_BE_NULL);
				submit.setEnabled(true);
				return ;
			}
			
			if (StringUtils.isTrimEmpty(name.getValue())) {
				showInfo(StringConstants.DEPARTMENT_NAME_CANNOT_BE_NULL);
				submit.setEnabled(true);
				return ;
			}

			CompanyDepartment department = presenter.getDepartment();
			
			Company company = (Company) companyComboBox.getValue();
			department.setCompany(company);
			department.setName(StringUtils.formatSpaces(name.getValue()));
			
			presenter.submit();

		});
	}
	
	@Override
	public void setCompanyList(List<Company> companyList) {
		companyContainer.removeAllItems();
		companyContainer.addAll(companyList);
	}

	@Override
	public void showInfo(String info) {
		Notification.show(info);
	}

	@Override
	public void setDepartment(CompanyDepartment department) {
		if (department.getCompany() != null)
			companyComboBox.setValue(department.getCompany());
		
		if (department.getName()!=null)
			name.setValue(department.getName());
	}

	@Override
	public void submitAfter() {
		close();
		QueryDepartmentViewImpl view = (QueryDepartmentViewImpl) UI.getCurrent().getNavigator().getCurrentView();
		view.search();
	}
	
	@Override
	public void submitEnable() {
		submit.setEnabled(true);
	}
}
