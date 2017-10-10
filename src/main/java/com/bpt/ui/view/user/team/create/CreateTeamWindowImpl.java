package com.bpt.ui.view.user.team.create;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.UserCompany;
import com.bpt.ui.view.user.team.query.QueryTeamViewImpl;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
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
public class CreateTeamWindowImpl extends Window implements CreateTeamWindow {

	private CreateTeamPresenter presenter;
	private BeanItemContainer<UserCompany> userCompanyContainer;
	private ComboBox companyComboBox;
	private BeanItemContainer<CompanyDepartment> departmentContainer;
	private ComboBox departmentComboBox;
	private TextField code;
	private TextField name;
	private Button submit;

	public CreateTeamWindowImpl(@Autowired ApplicationContext context) {
		initUI();
		initEvent();

		presenter = context.getBean(CreateTeamPresenter.class, this);
		presenter.init();
	}

	private void initUI() {
		//addStyleName("default-textfield");

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-form");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		
		HorizontalLayout companyLayout = new HorizontalLayout();
		companyLayout.addStyleName("erp-form-group");
		mainLayout.addComponent(companyLayout);
		
		Label companyLabel = new Label(StringConstants.TEAM_COMPANY);
		companyLabel.setWidth("120px");
		companyLabel.addStyleName("erp-form-label");
		companyLayout.addComponent(companyLabel);
		companyComboBox = new ComboBox();
		companyComboBox.addStyleName("erp-form-control");
		userCompanyContainer = new BeanItemContainer<UserCompany>(UserCompany.class);
		companyComboBox.setContainerDataSource(userCompanyContainer);
		companyComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		companyComboBox.setItemCaptionPropertyId("companyCode");
		companyLayout.addComponent(companyComboBox);

		HorizontalLayout departmentLayout = new HorizontalLayout();
		departmentLayout.addStyleName("erp-form-group erp-form-control-required");
		mainLayout.addComponent(departmentLayout);
		
		Label departmentLabel = new Label(StringConstants.TEAM_DEPARTMENT);
		departmentLabel.setWidth("120px");
		departmentLabel.addStyleName("erp-form-label");
		departmentLayout.addComponent(departmentLabel);
		departmentComboBox = new ComboBox();
		departmentComboBox.addStyleName("erp-form-control");
		departmentComboBox.setWidth("150px");
		departmentComboBox.setRequired(true);
		departmentComboBox.setRequiredError(StringConstants.TEAM_DEPARTMENT_CANNOT_BE_NULL);
		departmentComboBox.setImmediate(true);
		departmentContainer = new BeanItemContainer<CompanyDepartment>(CompanyDepartment.class);
		departmentComboBox.setContainerDataSource(departmentContainer);
		departmentComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		departmentComboBox.setItemCaptionPropertyId("name");
		departmentLayout.addComponent(departmentComboBox);
		
//		HorizontalLayout codeLayout = new HorizontalLayout();
//		codeLayout.addStyleName("erp-form-group erp-form-control-required");
//		mainLayout.addComponent(codeLayout);
//
//		Label codeLabel = new Label(StringConstants.Cost_Center);
//		codeLabel.setWidth("120px");
//		codeLabel.addStyleName("erp-form-label");
//		codeLayout.addComponent(codeLabel);
//		code = new TextField();
//		code.addStyleName("erp-form-control");
//		code.setRequired(true);
//		code.setRequiredError(StringConstants.DEPARTMENT_CODE_CANNOT_BE_NULL);
//		code.addValidator(new StringLengthValidator("The Department Code must be 1-50 characters.", 1, 50, false));
//		code.setImmediate(true);
//		code.setEnabled(false);
//		codeLayout.addComponent(code);

		HorizontalLayout nameLayout = new HorizontalLayout();
		nameLayout.addStyleName("erp-form-group erp-form-control-required");
		mainLayout.addComponent(nameLayout);
		
		Label nameLabel = new Label(StringConstants.TEAM_NAME);
		nameLabel.setWidth("120px");
		nameLabel.addStyleName("erp-form-label");
		nameLayout.addComponent(nameLabel);
		name = new TextField();
		name.addStyleName("erp-form-control");
		name.setRequired(true);
		name.setRequiredError(StringConstants.TEAM_NAME_CANNOT_BE_NULL);
		name.addValidator(new StringLengthValidator("The Team Name must be 1-50 characters.", 1, 50, false));
		name.setImmediate(true);
		nameLayout.addComponent(name);
		
		// 留白
		//nameLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));
		
		// 保存按钮
		submit = new Button(StringConstants.SAVE);
		submit.addStyleName("erp-btn erp-dark");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		setContent(mainLayout);

		setCaption(StringConstants.ADD_TEAM);
		center();
		setModal(true);
	}

	private void initEvent() {
		companyComboBox.addValueChangeListener(new ValueChangeListener() {
			@Override
			public void valueChange(ValueChangeEvent event) {
				UserCompany userCompany = (UserCompany) event.getProperty().getValue();
				presenter.initDepartmentList(userCompany);
				departmentComboBox.setValue(null);
			}
		});
		
		departmentComboBox.addValueChangeListener(e -> {
			try {
				departmentComboBox.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				departmentComboBox.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		name.addValueChangeListener(e -> {
			try {
				name.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				name.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		submit.addClickListener(e -> {
			submit.setEnabled(false);
			
			if (departmentComboBox.getValue() == null) {
				showInfo(StringConstants.TEAM_DEPARTMENT_CANNOT_BE_NULL);
				submit.setEnabled(true);
				return ;
			}
			
			if (StringUtils.isTrimEmpty(name.getValue())) {
				showInfo(StringConstants.TEAM_NAME_CANNOT_BE_NULL);
				submit.setEnabled(true);
				return ;
			}

			CompanyTeam team = presenter.getTeam();
			
			CompanyDepartment department = (CompanyDepartment) departmentComboBox.getValue();
			team.setDepartment(department);
			team.setName(StringUtils.formatSpaces(name.getValue()));
			team.setCostCenterCode(presenter.CostCenterCode(department));
			
			presenter.submit();

		});
	}
	
	@Override
	public void setUserCompanyList(List<UserCompany> companyList) {
		userCompanyContainer.removeAllItems();
		userCompanyContainer.addAll(companyList);
	}
	
	@Override
	public void setDepartmentList(List<CompanyDepartment> departmentList) {
		departmentContainer.removeAllItems();
		departmentContainer.addAll(departmentList);
	}

	@Override
	public void showInfo(String info) {
		NotificationUtil.show(info);
	}

	@Override
	public void setTeam(CompanyTeam team) {
		if (team.getDepartment() != null)
			departmentComboBox.setValue(team.getDepartment());
		
		if (team.getName()!=null)
			name.setValue(team.getName());
	}

	@Override
	public void submitAfter() {
		close();
		QueryTeamViewImpl view = (QueryTeamViewImpl) UI.getCurrent().getNavigator().getCurrentView();
		view.search();
	}
	
	@Override
	public void submitEnable() {
		submit.setEnabled(true);
	}

}
