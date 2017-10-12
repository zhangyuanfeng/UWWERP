package com.bpt.ui.view.user.department.edit;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.view.BaseView;
import com.bpt.ui.view.user.department.query.QueryDepartmentView;
import com.bpt.ui.view.user.department.query.QueryDepartmentViewImpl;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.constant.StringConstants;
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
@SpringView(name = EditDepartmentViewImpl.EDITDEPARTMENT_VIEW)
public class EditDepartmentViewImpl extends CustomComponent implements BaseView, EditDepartmentView {
	public final static String EDITDEPARTMENT_VIEW = "editDepartmentIdView";
	private EditDepartmentPresenter presenter;
	private BeanItemContainer<Company> companyContainer;
	private ComboBox companyComboBox;
	private TextField code;
	private TextField name;
	private Button submit;
	private Button back;
	private ConfirmButton delete;

	public EditDepartmentViewImpl(@Autowired ApplicationContext context) {
		presenter = context.getBean(EditDepartmentPresenter.class, this);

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
		companyLayout.addStyleName("erp-form-group erp-form-control-required");
		formLayout.addComponent(companyLayout);
		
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
		
		HorizontalLayout codeLayout = new HorizontalLayout();
		codeLayout.addStyleName("erp-form-group erp-form-control-required");
		formLayout.addComponent(codeLayout);

		Label codeLabel = new Label(StringConstants.DEPARTMENT_CODE);
		codeLabel.setWidth("130px");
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

		//nameLayout.addComponent(new Label("&nbsp;", ContentMode.HTML));

	
	
	}

	public void initEvent() {
		companyComboBox.addValueChangeListener(e -> {
			try {
				companyComboBox.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				companyComboBox.setValidationVisible(true);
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

	public EditDepartmentPresenter getPresenter() {
		return presenter;
	}

	// 将卡片上的信息带过来
	public void initDepartment(CompanyDepartment department) {
		if (department.getCompany() == null)
			companyComboBox.clear();
		else
			companyComboBox.setValue(department.getCompany());
		
		if (department.getDepartmentCode()==null)
			code.clear();
		else
			code.setValue(department.getDepartmentCode());
		
		if (department.getName()==null)
			name.clear();
		else
			name.setValue(department.getName());
	}

	// 初始化国家下拉框
	public void initCompanyCombox(List<Company> companyList) {
		companyContainer.removeAllItems();
		companyContainer.addAll(companyList);
	}

	@Override
	public void enter(ViewChangeEvent event) {
	}

	// 返回并刷新
	public void back() {
		UI.getCurrent().getNavigator().navigateTo(QueryDepartmentViewImpl.DEPARTMENT_VIEW);
		QueryDepartmentView view = (QueryDepartmentView) UI.getCurrent().getNavigator().getCurrentView();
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
		return StringConstants.Department_details;
	}

	@Override
	public FontAwesome getPathIcon() {
		return FontAwesome.USER;
	}

	@Override
	public String getViewName() {
		return EDITDEPARTMENT_VIEW;
	}

	@Override
	public String getParentViewName() {
		return QueryDepartmentViewImpl.DEPARTMENT_VIEW;
	}
}
