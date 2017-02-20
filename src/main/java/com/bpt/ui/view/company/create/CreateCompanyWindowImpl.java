package com.bpt.ui.view.company.create;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.ui.view.company.query.QueryCompanyViewImpl;
import com.bpt.util.StringUtils;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.server.Page;
import com.vaadin.shared.Position;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@Component
@Scope("prototype")
@SuppressWarnings("serial")
public class CreateCompanyWindowImpl extends Window implements CreateCompanyWindow {

	private Button submit;
	
	private TextField companyCode;
//	private CustomComboBox companyTypeComboBox;
//	private BeanItemContainer<Item> companyTypeContainer;
	private Label companyType;
	private TextField companyName;
	
	private TextField companyNameCn;
	private TextField companyAddress;
	private TextField companyPhone;
	private TextField companyFax;
	private TextField companyEmail;

	private GridLayout grid;

	private CreateCompanyWindowPresenterImpl presenter;

	public CreateCompanyWindowImpl(@Autowired ApplicationContext context) {
		initUI();
		initEvent();
		
		presenter = context.getBean(CreateCompanyWindowPresenterImpl.class, this);
	}

	public void initUI() {
		setCaption(StringConstants.ADD);
		center();
		setModal(true);

		// 总布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);

		//放置客户与主要联系人的信息布局
		VerticalLayout replacePanel = buildPanel();
		mainLayout.addComponent(replacePanel);

		// 保存按钮
		submit = new Button(StringConstants.SAVE);
		submit.setWidth("200px");
		submit.addStyleName("crm-btn crm-primary");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
	}

	public VerticalLayout buildPanel() {
	   //替代panel并使垂直布局具有滚动条的效果，
		VerticalLayout replacePanel = new VerticalLayout();
		replacePanel.setWidth("300px");
		replacePanel.addStyleName("vertical-layout-scroll-hight");

		//用于放置GridLayout的布局
		VerticalLayout maincontent = buildCompany();
		replacePanel.addComponent(maincontent);

		return replacePanel;
	}

	// 客户信息
	public VerticalLayout buildCompany() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("100%");
		
		grid = buildCompanyGrid();
		mainLayout.addComponent(grid);

		return mainLayout;
	}

	// 放置客户信息的GridLayout
	public GridLayout buildCompanyGrid() {
		
		grid = new GridLayout(2, 8);
		grid.setWidth("100%");
		grid.setColumnExpandRatio(0, 4 * 1.0f);
		grid.setColumnExpandRatio(1, 1.0f);
		
		companyType = new Label();
		companyType.setCaption(StringConstants.COMPANY_TYPE);
		
		companyCode = new TextField(StringConstants.COMPANY_CODE);
		companyCode.setRequired(true);
		companyCode.setRequiredError(StringConstants.COMPANY_CODE_CANNOT_BE_NULL);
		companyCode.addValidator(new StringLengthValidator("The Company Code must be 1-20 characters.", 1, 20, false));
		companyCode.setImmediate(true);

/*		companyTypeComboBox = new CustomComboBox("*" + StringConstants.COMPANY_TYPE);
		companyTypeContainer = new BeanItemContainer<Item>(Item.class);
		companyTypeComboBox.setContainerDataSource(companyTypeContainer);
		companyTypeComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		companyTypeComboBox.setItemCaptionPropertyId("name");
		companyTypeComboBox.setNullSelectionItemId("");
*/		
		companyName = new TextField(StringConstants.COMPANY_NAME);
		companyName.setWidth("250px");
		companyName.setRequired(true);
		companyName.setRequiredError(StringConstants.COMPANY_NAME_CANNOT_BE_NULL);
		companyName.addValidator(new StringLengthValidator("The Company Name must be 1-255 characters.", 1, 255, false));
		companyName.setImmediate(true);
		
		companyNameCn = new TextField(StringConstants.COMPANY_NAME_CN);
		companyNameCn.setWidth("250px");
		companyNameCn.addValidator(new StringLengthValidator("The Company Name Cn must be 1-255 characters.", 0, 255, true));
		
		companyAddress = new TextField(StringConstants.COMPANY_ADDRESS);
		companyAddress.setWidth("250px");
		companyAddress.addValidator(new StringLengthValidator("The Company Address must be 1-255 characters.", 0, 255, true));
		
		companyPhone = new TextField(StringConstants.COMPANY_PHONE);
		companyPhone.addValidator(new StringLengthValidator("The Company Phone must be 1-50 characters.", 0, 50, true));
		
		companyFax = new TextField(StringConstants.COMPANY_FAX);
		companyFax.addValidator(new StringLengthValidator("The Company Fax must be 1-50 characters.", 0, 50, true));
		
		companyEmail = new TextField(StringConstants.COMPANY_EMAIL);
		companyEmail.setWidth("250px");
		companyEmail.addValidator(new StringLengthValidator("The Company Email must be 1-100 characters.", 0, 100, true));

//		grid.addComponent(companyCode, 0, 0); 
//		grid.addComponent(companyTypeComboBox, 0, 1); 
		grid.addComponent(companyType, 0, 0); 
		grid.addComponent(companyCode, 0, 1); 
		grid.addComponent(companyName, 0, 2);
		grid.addComponent(companyNameCn, 0, 3);
		grid.addComponent(companyAddress, 0, 4);
		grid.addComponent(companyPhone, 0, 5);
		grid.addComponent(companyFax, 0, 6);
		grid.addComponent(companyEmail, 0, 7);
		
		return grid;
	}
	
	private void initEvent() {
		companyCode.addValueChangeListener(e -> {
			try {
				companyCode.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				companyCode.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		companyName.addValueChangeListener(e -> {
			try {
				companyName.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				companyName.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		companyNameCn.addValueChangeListener(e -> {
			try {
				companyNameCn.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				companyNameCn.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		companyAddress.addValueChangeListener(e -> {
			try {
				companyAddress.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				companyAddress.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		companyPhone.addValueChangeListener(e -> {
			try {
				companyPhone.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				companyPhone.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		companyFax.addValueChangeListener(e -> {
			try {
				companyFax.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				companyFax.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		companyEmail.addValueChangeListener(e -> {
			try {
				companyEmail.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				companyEmail.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		// 提交
		submit.addClickListener(e -> {
			submit.setEnabled(false);
			
			if (!submitBefore()) {
				return;
			}
			
			Company company = presenter.getCompany();
			
			company.setCompanyCode(companyCode.getValue());
			
//			Item item = (Item) companyTypeComboBox.getValue();
//			company.setCompanyTypeId(item.getId().intValue());
			
			company.setCompanyName(companyName.getValue());
			company.setCompanyNameCn(companyNameCn.getValue());
			company.setCompanyAddress(companyAddress.getValue());
			company.setCompanyPhone(companyPhone.getValue());
			company.setCompanyFax(companyFax.getValue());
			company.setCompanyEmail(companyEmail.getValue());
			
			presenter.newCompany(company);
		});
	}

	public void submitAfter() {
		close();
		QueryCompanyViewImpl companyView = (QueryCompanyViewImpl) UI.getCurrent().getNavigator().getCurrentView();
/*
 * 		2017-02-20 BE-46
 * 		companyView.buttonSearch();
*/	
		companyView.search();
	}

	public void setPresenter(CreateCompanyWindowPresenterImpl presenter) {
		this.presenter = presenter;
//		presenter.initNewCompanyWindow();
	}


	/**
	 * 初始化客户类型
	 * 
	 * @param companyTypeList
	 */
	public void initCompanyTypeComboBox(List<Item> companyTypeList) {
//		companyTypeContainer.removeAllItems();
//		companyTypeContainer.addAll(companyTypeList);
	};

	@Override
	public void showInfo(String info) {
//		Notification.show(info);
		Notification note = new Notification(info);
		note.setDelayMsec(800);
		note.setPosition(Position.MIDDLE_CENTER);
		note.show(Page.getCurrent());
	}

	@Override
	public void submitEnable() {
		submit.setEnabled(true);
	}

	//提交前的判断
	public boolean submitBefore() {
		boolean flag = true;
		if (StringUtils.isTrimEmpty(companyCode.getValue())) {
//			companyCode.setValue(StringConstants.COMPANY_CODE_CANNOT_BE_NULL);
			companyCode.addStyleName("crm-form-group error");
			flag= false;
		}else{
			if (presenter.countByCompanyCode(companyCode.getValue()) > 0) {
				showInfo(StringConstants.COMPANY_CODE_ALREADY_EXISTS);
//				companyName.setValue(StringConstants.COMPANY_NAME_ALREADY_EXISTS);
				flag= false;
			}else{			
				companyCode.removeStyleName("crm-form-group error");
			}
		}	
/*		if (companyTypeComboBox.getValue() == null) {
			companyTypeComboBox.setValue(StringConstants.COMPANY_TYPE_CANNOT_BE_NULL);
			companyTypeComboBox.addStyleName("crm-form-group error");
			flag= false;
		}else{
			companyTypeComboBox.setValue("");
			companyTypeComboBox.removeStyleName("crm-form-group error");
		}
*/		if (StringUtils.isTrimEmpty(companyName.getValue())) {
//			companyName.setValue(StringConstants.COMPANY_NAME_CANNOT_BE_NULL);
			companyName.addStyleName("crm-form-group error");
			flag= false;
		}else{
			if (presenter.countByCompanyName(companyName.getValue()) > 0) {
				showInfo(StringConstants.COMPANY_NAME_ALREADY_EXISTS);
//				companyName.setValue(StringConstants.COMPANY_NAME_ALREADY_EXISTS);
				flag= false;
			}else{			
				companyName.removeStyleName("crm-form-group error");
			}
		}		
		
		return flag;
	}

	@Override
	public void initCompanyType(Integer companyTypeId) {
		presenter.initCompanyType(companyTypeId);
	}
	
	public void setCompany(Company company) {
		companyType.setValue(company.getCompanyType().getName());
		
		if (company.getCompanyCode() != null)
			companyCode.setValue(company.getCompanyCode());
		
/*		if (company.getCompanyTypeId() > 0 && companyType != null && companyType.getName() != null)
			companyTypeComboBox.setValue(companyType);
*/		
		if (company.getCompanyName() != null)
			companyName.setValue(company.getCompanyName());
		
		if (company.getCompanyNameCn() != null)
			companyNameCn.setValue(company.getCompanyNameCn());
		
		if (company.getCompanyAddress() != null)
			companyAddress.setValue(company.getCompanyAddress());
		
		if (company.getCompanyPhone() != null)
			companyPhone.setValue(company.getCompanyPhone());
		
		if (company.getCompanyFax() != null)
			companyFax.setValue(company.getCompanyFax());
		
		if (company.getCompanyEmail() != null)
			companyEmail.setValue(company.getCompanyEmail());
	}
}
