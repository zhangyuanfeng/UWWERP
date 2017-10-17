package com.bpt.ui.view.user.team.edit;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.user.team.query.QueryTeamView;
import com.bpt.ui.view.user.team.query.QueryTeamViewImpl;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.constant.StringConstants;
import com.vaadin.v7.data.Property.ValueChangeEvent;
import com.vaadin.v7.data.Property.ValueChangeListener;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.navigator.ViewChangeListener.ViewChangeEvent;
import com.vaadin.server.FontAwesome;
import com.vaadin.spring.annotation.SpringView;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@UIScope
@SpringView(name = EditTeamViewImpl.EDITTEAM_VIEW)
public class EditTeamViewImpl extends CustomComponent implements BaseView, EditTeamView 
{
	public final static String EDITTEAM_VIEW = "editTeamIdView";
	private EditTeamPresenter presenter;
	private BeanItemContainer<Company> companyContainer;
	private ComboBox companyComboBox;
	private BeanItemContainer<CompanyDepartment> departmentContainer;
	private ComboBox departmentComboBox;
	private TextField code;
	private TextField name;
	private Button submit;
	private Button back;
	private ConfirmButton delete;

	public EditTeamViewImpl(@Autowired ApplicationContext context) {
		presenter = context.getBean(EditTeamPresenter.class, this);

		initUI();
		initEvent();
	}

	public void initUI() {
		setSizeFull();
		
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setCompositionRoot(mainLayout);
		
		ERPPanel panel = new ERPPanel();
		panel.setWidth("400px");
		panel.setHeader("Detail");
		mainLayout.addComponent(panel);
		
		back = new Button(StringConstants.BACK);
		back.addStyleName("erp-btn erp-secondary");
		panel.addHeaderComponents(back);
		
		delete = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
//		operation.addComponent(delete);
//		operation.setComponentAlignment(delete, Alignment.MIDDLE_RIGHT);
		
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");
		panel.addHeaderComponents(submit);
		
	
		VerticalLayout formLayout = new VerticalLayout();
		formLayout.addStyleName("erp-form");
		panel.addBodyContent(formLayout);
		
		HorizontalLayout companyLayout = new HorizontalLayout();
		companyLayout.addStyleName("erp-form-group");
		formLayout.addComponent(companyLayout);
		
		Label companyLabel = new Label(StringConstants.TEAM_COMPANY);
		companyLabel.setWidth("120px");
		companyLabel.addStyleName("erp-form-label");
		companyLayout.addComponent(companyLabel);
		companyComboBox = new ComboBox();
		companyComboBox.addStyleName("erp-form-control");
		companyContainer = new BeanItemContainer<Company>(Company.class);
		companyComboBox.setContainerDataSource(companyContainer);
		companyComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		companyComboBox.setItemCaptionPropertyId("companyName");
		companyLayout.addComponent(companyComboBox);

		HorizontalLayout departmentLayout = new HorizontalLayout();
		departmentLayout.addStyleName("erp-form-group erp-form-control-required");
		formLayout.addComponent(departmentLayout);
		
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
		
		HorizontalLayout codeLayout = new HorizontalLayout();
		codeLayout.addStyleName("erp-form-group erp-form-control-required");
		formLayout.addComponent(codeLayout);

		Label codeLabel = new Label(StringConstants.Cost_Center);
		codeLabel.setWidth("120px");
		codeLabel.addStyleName("erp-form-label");
		codeLayout.addComponent(codeLabel);
		code = new TextField();
		code.addStyleName("erp-form-control");
		code.setRequired(true);
		code.setRequiredError(StringConstants.DEPARTMENT_CODE_CANNOT_BE_NULL);
		code.addValidator(new StringLengthValidator("The Department Code must be 1-50 characters.", 1, 50, false));
		code.setImmediate(true);
		code.setEnabled(false);
		codeLayout.addComponent(code);
		
		HorizontalLayout nameLayout = new HorizontalLayout();
		nameLayout.addStyleName("erp-form-group erp-form-control-required");
		formLayout.addComponent(nameLayout);
		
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

		

	

	}

	public void initEvent() {
		companyComboBox.addValueChangeListener(new ValueChangeListener() {
			@Override
			public void valueChange(ValueChangeEvent event) {
				Company company = (Company) event.getProperty().getValue();
				presenter.initDepartmentList(company);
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

	public EditTeamPresenter getPresenter() {
		return presenter;
	}

	// 将卡片上的信息带过来
	public void initTeam(CompanyTeam team) {
		if (team.getDepartment() == null)
			departmentComboBox.clear();
		else {
			companyComboBox.setValue(team.getDepartment().getCompany());
			departmentComboBox.setValue(team.getDepartment());
		}
		
		if (team.getCostCenterCode()==null)
			code.clear();
		else
			code.setValue(team.getCostCenterCode());
		
		if (team.getName()==null)
			name.clear();
		else
			name.setValue(team.getName());
	}

	public void initCompanyCombox(List<Company> companyList) {
		companyContainer.removeAllItems();
		companyContainer.addAll(companyList);
	}
	
	public void initDepartmentCombox(List<CompanyDepartment> departmentList) {
		departmentContainer.removeAllItems();
		departmentContainer.addAll(departmentList);
	}

	@Override
	public void enter(ViewChangeEvent event) {
	}

	// 返回并刷新
	public void back() {
		UI.getCurrent().getNavigator().navigateTo(QueryTeamViewImpl.TEAM_VIEW);
		QueryTeamView view = (QueryTeamView) UI.getCurrent().getNavigator().getCurrentView();
		view.search();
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
		submit.setEnabled(true);
	}

	@Override
	public String getPathName() {
		return StringConstants.Team_details;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.USER;
	}

	@Override
	public String getViewName() {
		return EDITTEAM_VIEW;
	}

	@Override
	public String getParentViewName() {
		return QueryTeamViewImpl.TEAM_VIEW;
	}
}
