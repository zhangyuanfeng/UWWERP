package com.bpt.ui.view.company.create;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.runtime.ProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BankAccount;
import com.bpt.entity.Company;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.FtpService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.company.query.QueryCompanyViewImpl;
import com.bpt.ui.view.finance.LC.EditLCWindow;
import com.bpt.ui.view.manage.bankaccount.create.AddBankAccount;
import com.bpt.ui.view.manage.bankaccount.create.AddBankAccountWindow;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemGroupConst;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.Grid;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.Upload;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.Upload.SucceededEvent;
import com.vaadin.v7.ui.Upload.SucceededListener;

@Component
@Scope("prototype")
@SuppressWarnings("serial")
public class CreateCompanyWindowImpl extends Window implements CreateCompanyWindow {

	private Button submit;

	private TextField companyCode;
	// private CustomComboBox companyTypeComboBox;
	// private BeanItemContainer<Item> companyTypeContainer;
	private Label companyType;
	private TextField companyName;

	private TextField companyNameCn;
	private TextField companyAddress;
	private TextField companyPhone;
	private TextField companyFax;
	private TextField companyEmail;
	private TextField supplierCodeValue;
	private TextField CustomerCodeValue;
	
	private TextField registeredPlaceValue;
	private TextField registeredCapitalValue;
	
	private DateField startDateValue;
	private DateField expiredDateValue;

	private Label supplierCodeLabel;
	private Label CustomerCodeLabel;
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private Upload upload;
	private FtpFileReceiver receiver;
	private Table upLoadTable;
	private ContractEventFileService contractEventFileService;
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	private ApplicationContext context;

	@Autowired
	private RepositoryService repositoryService;
	@Autowired
	private FormService formService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private ItemGroupService itemGroupService;
	@Autowired
	private FtpService ftpService;

	private GridLayout grid;

	private CreateCompanyWindowPresenterImpl presenter;

	private List<AfterInsertCompany> afterInsertCompanys = new ArrayList<>();

	private BeanItemContainer<BankAccount> container;
	private List<BankAccount> bankAccounts = new ArrayList<>();

	public CreateCompanyWindowImpl(@Autowired ApplicationContext context) {
		this.context = context;
		initUI();
		initEvent();

		presenter = context.getBean(CreateCompanyWindowPresenterImpl.class, this);
		repositoryService = context.getBean(RepositoryService.class);
		itemService = context.getBean(ItemService.class);
		formService = context.getBean(FormService.class);
		companyService = context.getBean(CompanyService.class);
		itemGroupService = context.getBean(ItemGroupService.class);
	}

	public void initUI() {
		setCaption(StringConstants.ADD);
		center();
		setModal(true);

		// 总布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setWidth("1000px");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);

		// 放置客户与主要联系人的信息布局
		VerticalLayout replacePanel = buildPanel();
		mainLayout.addComponent(replacePanel);

		VerticalLayout accountLayout = buildAccountLayout();
		mainLayout.addComponent(accountLayout);

		// 附件的表格
		VerticalLayout filelayout = buildFileTable();
		mainLayout.addComponent(filelayout);

		// 保存按钮
		submit = new Button(StringConstants.SAVE);
		submit.setWidth("200px");
		submit.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
	}

	private VerticalLayout buildAccountLayout() {
		VerticalLayout mainLayout = new VerticalLayout();

		//
		HorizontalLayout headerLayout = new HorizontalLayout();
		mainLayout.addComponent(headerLayout);
		headerLayout.setWidth("100%");

		Label caption = new Label("Account List");
		headerLayout.addComponent(caption);
		headerLayout.setComponentAlignment(caption, Alignment.MIDDLE_LEFT);

		Button addAccount = new Button("Add");
		addAccount.addStyleName("erp-btn erp-primary");
		headerLayout.addComponent(addAccount);
		headerLayout.setComponentAlignment(addAccount, Alignment.MIDDLE_RIGHT);
		addAccount.addClickListener((e) -> {
			AddBankAccount addBankAccount = new AddBankAccount() {
				@Override
				public void submit(BankAccount bankAccount) {
					bankAccounts.add(bankAccount);
					refreshBankAccount();
				}

				@Override
				public boolean isFromCompany() {
					return true;
				}

				@Override
				public BankAccount getBankAccount() {
					BankAccount bankAccount = new BankAccount();
					bankAccount.setCompany(presenter.getCompany());
					return bankAccount;
				}
			};
			AddBankAccountWindow window = context.getBean(AddBankAccountWindow.class, addBankAccount);
			UI.getCurrent().addWindow(window);
		});

		Table bankAccountTable = new Table();
		bankAccountTable.setWidth("100%");
		bankAccountTable.addStyleName("erp-table erp-table-striped");
		mainLayout.addComponent(bankAccountTable);
		bankAccountTable.setPageLength(3);

		bankAccountTable.setColumnHeader("bankName", StringConstants.Bank);
		bankAccountTable.setColumnHeader("accountNo", StringConstants.Account_No);
		bankAccountTable.setColumnHeader("swiftCode", StringConstants.SwiftCode);
		bankAccountTable.setColumnHeader("currencyName", StringConstants.Currency);
		bankAccountTable.setColumnHeader("accountTypeName", StringConstants.Account_Type);
		bankAccountTable.setColumnHeader("action", StringConstants.ACTION);

		bankAccountTable.addGeneratedColumn("bankName", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BankAccount bankAccount = (BankAccount) itemId;
				return bankAccount.getBank().getCompanyName();
			}
		});

		bankAccountTable.addGeneratedColumn("currencyName", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BankAccount bankAccount = (BankAccount) itemId;
				return bankAccount.getAccountCcyType().getName();
			}
		});

		bankAccountTable.addGeneratedColumn("accountTypeName", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BankAccount bankAccount = (BankAccount) itemId;
				return bankAccount.getAccountType().getName();
			}
		});

		bankAccountTable.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				BankAccount bankAccount = (BankAccount) itemId;

				HorizontalLayout actionLayout = new HorizontalLayout();
				Button editBtn = new Button("Edit");
				actionLayout.addComponent(editBtn);
				editBtn.addClickListener((e) -> {
					AddBankAccount addBankAccount = new AddBankAccount() {
						@Override
						public void submit(BankAccount bankAccount) {
							bankAccountTable.refreshRowCache();
						}

						@Override
						public boolean isFromCompany() {
							return true;
						}

						@Override
						public BankAccount getBankAccount() {
							return bankAccount;
						}
					};
					AddBankAccountWindow window = context.getBean(AddBankAccountWindow.class, addBankAccount);
					window.setCaption(StringConstants.Edit_Bank_Account);
					UI.getCurrent().addWindow(window);
				});

				Button deleteBtn = new Button("Delete");
				actionLayout.addComponent(deleteBtn);
				deleteBtn.addClickListener((e) -> {

					for (int i = 0; i < bankAccounts.size(); i++) {
						if (bankAccount == bankAccounts.get(i)) {
							bankAccounts.remove(i);
							break;
						}
					}
					refreshBankAccount();
				});
				return actionLayout;
			}
		});

		container = new BeanItemContainer<>(BankAccount.class);
		bankAccountTable.setContainerDataSource(container);

		bankAccountTable.setVisibleColumns("bankName", "accountNo", "swiftCode", "currencyName", "accountTypeName",
				"action");

		return mainLayout;
	}

	private void refreshBankAccount() {
		container.removeAllItems();
		container.addAll(bankAccounts);
	}

	public VerticalLayout buildPanel() {
		// 替代panel并使垂直布局具有滚动条的效果，
		VerticalLayout replacePanel = new VerticalLayout();
		// replacePanel.setWidth("300px");
		replacePanel.addStyleName("vertical-layout-scroll-hight");

		// 用于放置GridLayout的布局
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
		grid = new GridLayout(4, 7);
		grid.addStyleName("erp-form");
		grid.setWidth("100%");
		grid.setSpacing(true);

		Label companyTypeLabel = new Label(StringConstants.COMPANY_TYPE);
		companyTypeLabel.addStyleName("erp-control-label");
		companyType = new Label();

		Label companyCodeLabel = new Label(StringConstants.COMPANY_CODE);
		companyCodeLabel.addStyleName("erp-form-label");
		companyCode = new TextField();
		// companyCode.addStyleName("erp-form-control");
		companyCode.setRequired(true);
		companyCode.setRequiredError(StringConstants.COMPANY_CODE_CANNOT_BE_NULL);
		companyCode.addValidator(new StringLengthValidator("The Company Code must be 1-20 characters.", 1, 20, false));
		companyCode.setImmediate(true);

		/*
		 * companyTypeComboBox = new CustomComboBox("*" + StringConstants.COMPANY_TYPE);
		 * companyTypeContainer = new BeanItemContainer<Item>(Item.class);
		 * companyTypeComboBox.setContainerDataSource(companyTypeContainer);
		 * companyTypeComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		 * companyTypeComboBox.setItemCaptionPropertyId("name");
		 * companyTypeComboBox.setNullSelectionItemId("");
		 */
		Label companyNameLabel = new Label(StringConstants.COMPANY_NAME);
		companyNameLabel.addStyleName("erp-form-label");
		companyName = new TextField();
		companyName.setWidth("250px");
		companyName.setRequired(true);
		companyName.setRequiredError(StringConstants.COMPANY_NAME_CANNOT_BE_NULL);
		companyName
				.addValidator(new StringLengthValidator("The Company Name must be 1-255 characters.", 1, 255, false));
		companyName.setImmediate(true);

		Label companyNameCnLabel = new Label(StringConstants.COMPANY_NAME_CN);
		companyNameCnLabel.addStyleName("erp-form-label");
		companyNameCn = new TextField();
		companyNameCn.setWidth("250px");
		companyNameCn
				.addValidator(new StringLengthValidator("The Company Name Cn must be 1-255 characters.", 0, 255, true));

		Label companyAddressLabel = new Label(StringConstants.COMPANY_ADDRESS);
		companyAddressLabel.addStyleName("erp-form-label");
		companyAddress = new TextField();
		companyAddress.setWidth("250px");
		companyAddress.setRequired(true);
		companyAddress.setRequiredError("The Company Address can not be null.");
		companyAddress
				.addValidator(new StringLengthValidator("The Company Address must be 1-255 characters.", 0, 255, true));

		Label companyPhoneLabel = new Label(StringConstants.COMPANY_PHONE);
		companyPhoneLabel.addStyleName("erp-form-label");
		companyPhone = new TextField();
		companyPhone.addValidator(new StringLengthValidator("The Company Phone must be 1-50 characters.", 0, 50, true));

		Label companyFaxLabel = new Label(StringConstants.COMPANY_FAX);
		companyFaxLabel.addStyleName("erp-form-label");
		companyFax = new TextField();
		companyFax.addValidator(new StringLengthValidator("The Company Fax must be 1-50 characters.", 0, 50, true));

		Label companyEmailLabel = new Label(StringConstants.COMPANY_EMAIL);
		companyEmailLabel.addStyleName("erp-form-label");
		companyEmail = new TextField();
		companyEmail.setWidth("250px");
		companyEmail
				.addValidator(new StringLengthValidator("The Company Email must be 1-100 characters.", 0, 100, true));

		/* Line5 */
		supplierCodeLabel = new Label(StringConstants.Supplier_Code);
		supplierCodeLabel.addStyleName("erp-form-label");
		supplierCodeValue = new TextField();
		supplierCodeValue
				.addValidator(new StringLengthValidator("The Supplier Code must be 1-50 characters.", 0, 50, true));

		CustomerCodeLabel = new Label(StringConstants.Customer_Code);
		CustomerCodeLabel.addStyleName("erp-form-label");
		CustomerCodeValue = new TextField();
		CustomerCodeValue.setWidth("250px");
		CustomerCodeValue
				.addValidator(new StringLengthValidator("The Customer Code must be 1-50 characters.", 0, 50, true));
		
		Label registeredPlaceLabel = new Label(StringConstants.Registered_Place);
		registeredPlaceLabel.addStyleName("erp-form-label");
		registeredPlaceValue = new TextField();
		registeredPlaceValue.setWidth("250px");
		
		Label registeredCapitalLabel = new Label(StringConstants.Registered_Capital);
		registeredCapitalLabel.addStyleName("erp-form-label");
		registeredCapitalValue = new TextField();
		registeredCapitalValue.setWidth("250px");

		Label startDateLabel = new Label(StringConstants.DC_Start_Date);
		startDateLabel.addStyleName("erp-form-label");
		startDateValue = new DateField();
		
		Label expiredDateLabel = new Label(StringConstants.DC_Expired_Date);
		expiredDateLabel.addStyleName("erp-form-label");
		expiredDateValue = new DateField();

		grid.addComponent(companyTypeLabel, 0, 0);
		grid.addComponent(companyType, 1, 0);

		grid.addComponent(companyCodeLabel, 2, 0);
		grid.addComponent(companyCode, 3, 0);

		grid.addComponent(companyNameLabel, 0, 1);
		grid.addComponent(companyName, 1, 1);

		grid.addComponent(companyNameCnLabel, 2, 1);
		grid.addComponent(companyNameCn, 3, 1);

		grid.addComponent(companyAddressLabel, 0, 2);
		grid.addComponent(companyAddress, 1, 2);

		grid.addComponent(companyPhoneLabel, 2, 2);
		grid.addComponent(companyPhone, 3, 2);

		grid.addComponent(companyFaxLabel, 0, 3);
		grid.addComponent(companyFax, 1, 3);

		grid.addComponent(companyEmailLabel, 2, 3);
		grid.addComponent(companyEmail, 3, 3);
		grid.addComponent(supplierCodeLabel, 0, 4);
		grid.addComponent(supplierCodeValue, 1, 4);

		grid.addComponent(CustomerCodeLabel, 2, 4);
		grid.addComponent(CustomerCodeValue, 3, 4);
		
		grid.addComponent(registeredPlaceLabel,0,5);
		grid.addComponent(registeredPlaceValue,1,5);

		grid.addComponent(registeredCapitalLabel,2,5);
		grid.addComponent(registeredCapitalValue,3,5);
		
		grid.addComponent(startDateLabel,0,6);
		grid.addComponent(startDateValue,1,6);

		grid.addComponent(expiredDateLabel,2,6);
		grid.addComponent(expiredDateValue,3,6);
		
		return grid;
	}

	private void initEvent() {

		companyCode.addValueChangeListener(e -> {
			try {
				companyCode.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				companyCode.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		companyName.addValueChangeListener(e -> {
			try {
				companyName.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				companyName.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		companyNameCn.addValueChangeListener(e -> {
			try {
				companyNameCn.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				companyNameCn.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		companyAddress.addValueChangeListener(e -> {
			try {
				companyAddress.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				companyAddress.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		companyPhone.addValueChangeListener(e -> {
			try {
				companyPhone.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				companyPhone.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		companyFax.addValueChangeListener(e -> {
			try {
				companyFax.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				companyFax.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		companyEmail.addValueChangeListener(e -> {
			try {
				companyEmail.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				companyEmail.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		supplierCodeValue.addValueChangeListener(e -> {
			try {
				supplierCodeValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				supplierCodeValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		CustomerCodeValue.addValueChangeListener(e -> {
			try {
				CustomerCodeValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				CustomerCodeValue.setValidationVisible(true);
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

			Item item = itemService.findByItemGroupAndName(itemGroupService.findByName(ItemGroupConst.Company_Type),
					StringConstants.Export_LC_Bank);
			if (presenter.getCompany().getCompanyType().getId().compareTo(item.getId()) == 0) {
				Item it = itemService.findById(ItemConstants.COMPANY_APPROVE);
				company.setCompanyStatus(it);
			}

			company.setCompanyCode(companyCode.getValue());

			// Item item = (Item) companyTypeComboBox.getValue();
			// company.setCompanyTypeId(item.getId().intValue());

			company.setCompanyName(companyName.getValue());
			if(companyNameCn!=null && companyNameCn.getValue().length()>1 ) {
				company.setCompanyNameCn(companyNameCn.getValue());
			}else {
				company.setCompanyNameCn(companyName.getValue());
			}
			company.setCompanyAddress(companyAddress.getValue());
			company.setCompanyPhone(companyPhone.getValue());
			company.setCompanyFax(companyFax.getValue());
			company.setCompanyEmail(companyEmail.getValue());

			company.setRegisteredCapital(registeredCapitalValue.getValue());
			company.setRegisteredPlace(registeredPlaceValue.getValue());
			
			company.setStartDate(startDateValue.getValue());
			company.setExpiredDate(expiredDateValue.getValue());
			
			if (supplierCodeValue.getValue() != null) {
				company.setSupplierCode(supplierCodeValue.getValue());
			} else {
				company.setSupplierCode("");
			}

			if (CustomerCodeValue.getValue() != null) {
				company.setCustomerCode(CustomerCodeValue.getValue());
			} else {
				company.setCustomerCode("");
			}

			presenter.newCompany(company, contractEventFileList, container.getItemIds());

			// 对于Export_LC_Bank类型的公司不需要审批

			if (presenter.getCompany().getCompanyType().getId().compareTo(
					itemService.findByItemGroupAndName(itemGroupService.findByName(ItemGroupConst.Company_Type),
							StringConstants.Export_LC_Bank).getId()) != 0) {
				ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
						.processDefinitionKey("CompanyConfirm").latestVersion().singleResult();
				Map<String, String> variables = new HashMap<String, String>();
				variables.put("eventType", "Company");
				variables.put("eventUser", getCurrentUser().getUserid());
				variables.put("eventId", company.getId().toString());
				variables.put("costCenter", getCurrentUser().getUserid());
				ProcessInstance processInstance = formService.submitStartFormData(processDefintition.getId(),
						variables);
			}
		});
	}

	public void submitAfter() {
		close();

		for (AfterInsertCompany afterInsertCompany : afterInsertCompanys) {
			afterInsertCompany.afterInsert(presenter.getCompany());
		}

	}

	public void addAfterInsertCompany(AfterInsertCompany afterInsertCompany) {
		afterInsertCompanys.add(afterInsertCompany);
	}

	public void setPresenter(CreateCompanyWindowPresenterImpl presenter) {
		this.presenter = presenter;
		// presenter.initNewCompanyWindow();
	}

	/**
	 * 初始化客户类型
	 * 
	 * @param companyTypeList
	 */
	public void initCompanyTypeComboBox(List<Item> companyTypeList) {
		// companyTypeContainer.removeAllItems();
		// companyTypeContainer.addAll(companyTypeList);
	};

	@Override
	public void showInfo(String info) {
		NotificationUtil.show(info);
	}

	@Override
	public void submitEnable() {
		submit.setEnabled(true);
	}

	// 提交前的判断
	public boolean submitBefore() {
		if (StringUtils.isTrimEmpty(companyCode.getValue())) {
			// companyCode.setValue(StringConstants.COMPANY_CODE_CANNOT_BE_NULL);
			companyCode.addStyleName("crm-form-group error");
			NotificationUtil.error("The Company Code can not be null.");
			return false;
		} else {
			Company company = presenter.getCompany();
			Item itemType = company.getCompanyType();
			if (presenter.countByCompanyCode(companyCode.getValue(), itemType) > 0) {
				showInfo(StringConstants.COMPANY_CODE_ALREADY_EXISTS);
				// companyName.setValue(StringConstants.COMPANY_NAME_ALREADY_EXISTS);
				return false;
			} else {
				companyCode.removeStyleName("crm-form-group error");
			}

		}
		/*
		 * if (companyTypeComboBox.getValue() == null) {
		 * companyTypeComboBox.setValue(StringConstants. COMPANY_TYPE_CANNOT_BE_NULL);
		 * companyTypeComboBox.addStyleName("crm-form-group error"); flag= false; }else{
		 * companyTypeComboBox.setValue("");
		 * companyTypeComboBox.removeStyleName("crm-form-group error"); }
		 */
		if (StringUtils.isTrimEmpty(companyName.getValue())) {
			companyName.addStyleName("crm-form-group error");
			NotificationUtil.error("The Company Name can not be null.");
			return false;
		} else {
			Company company = presenter.getCompany();
			Item itemType = company.getCompanyType();
			if (presenter.countByCompanyName(companyName.getValue(), itemType) > 0) {
				showInfo(StringConstants.COMPANY_NAME_ALREADY_EXISTS);
				return false;
			} else {
				companyName.removeStyleName("crm-form-group error");
			}

		}

		if (StringUtils.isTrimEmpty(companyAddress.getValue())) {
			companyAddress.addStyleName("crm-form-group error");
			NotificationUtil.error("The Company Address can not be null.");
			return false;
		} else {
			companyAddress.removeStyleName("crm-form-group error");
		}

		return true;
	}

	@Override
	public void initCompanyType(Integer companyTypeId) {
		presenter.initCompanyType(companyTypeId);

//		Boolean isShow = companyTypeId == ItemConstants.ITEM_TRADER;
//		supplierCodeLabel.setVisible(isShow);
//		supplierCodeValue.setVisible(isShow);
//		CustomerCodeLabel.setVisible(isShow);
//		CustomerCodeValue.setVisible(isShow);

	}

	public void setCompany(Company company) {
		companyType.setValue(company.getCompanyType().getName());

		if (company.getCompanyCode() != null)
			companyCode.setValue(company.getCompanyCode());

		/*
		 * if (company.getCompanyTypeId() > 0 && companyType != null &&
		 * companyType.getName() != null) companyTypeComboBox.setValue(companyType);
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

		if (company.getSupplierCode() != null)
			supplierCodeValue.setValue(company.getSupplierCode());

		if (company.getCustomerCode() != null)
			CustomerCodeValue.setValue(company.getCustomerCode());
		
		if(company.getRegisteredPlace()!=null)
			registeredPlaceValue.setValue(company.getRegisteredPlace());
		
		if(company.getRegisteredCapital()!=null)
			registeredCapitalValue.setValue(company.getRegisteredCapital());
		
		if(company.getStartDate()!=null)
			startDateValue.setValue(company.getStartDate());
		
		if(company.getExpiredDate()!=null)
			expiredDateValue.setValue(company.getExpiredDate());
	}

	private VerticalLayout buildFileTable() {
		VerticalLayout fileLayout = new VerticalLayout();
		Label name = new Label(StringConstants.Attachment_upload);

		receiver = new FtpFileReceiver();

		upload = new Upload(null, receiver);
		upload.addStyleName("erp-primary");
		upLoadTable = new Table();
		upLoadTable.addStyleName("erp-table erp-table-striped");
		upLoadTable.setPageLength(3);
		upLoadTable.setWidth("100%");

		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		upLoadTable.setContainerDataSource(contractEventFileContainer);
		upLoadTable.setColumnHeader("fileName", StringConstants.FILE_NAME);
		upLoadTable.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		upLoadTable.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);
		upLoadTable.setColumnHeader("action", StringConstants.ACTION);

		upLoadTable.addGeneratedColumn("upLoadUser", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if (contractEventFile.getUpLoadUser() == null)
					return null;
				else
					return new Label(contractEventFile.getUpLoadUser().getUserid());
			}
		});
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		upLoadTable.addGeneratedColumn("uploadTime", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if (contractEventFile.getUploadTime() == null)
					return null;
				else
					return new Label(sdf.format(contractEventFile.getUploadTime()));
			}
		});
		upLoadTable.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				// Download Button
				Button downloadButton = new Button(FontAwesome.DOWNLOAD);
				String oldname = contractEventFile.getFileName();
				String newName = contractEventFile.getFileLocation();

				StreamSource streamSource = new StreamSource() {

					@Override
					public InputStream getStream() {
						ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
						try {
							ftpService.retrieveFile("EventFile", newName, outputStream);

							return new ByteArrayInputStream(outputStream.toByteArray());
						} catch (Exception e) {
							NotificationUtil.error(e.getMessage());
							return null;
						}
					}
				};
				FileDownloader fileDownloader = new FileDownloader(new StreamResource(streamSource, oldname));
				fileDownloader.extend(downloadButton);

				// Delete Button
				ConfirmButton deleteBtn = new ConfirmButton(FontAwesome.TRASH_O, StringConstants.CONFIRM_DELETE);
				deleteBtn.addClickListener(e -> {
					deleteFile(contractEventFile);
				});
				operationLayout.addComponents(downloadButton, deleteBtn);

				if (contractEventFile.getFileName().endsWith(".eml")) {
					Button filePreviewBtn = new Button(FontAwesome.SEARCH);
					operationLayout.addComponent(filePreviewBtn);
					filePreviewBtn.addClickListener((e) -> {
						UI.getCurrent().addWindow(context.getBean(FilePreviewWindow.class, contractEventFile));
					});
				}
				return operationLayout;
			}
		});
		upLoadTable.setVisibleColumns("fileName", "upLoadUser", "uploadTime", "action");
		fileLayout.addComponents(name, upload, upLoadTable);

		upload.addSucceededListener(new SucceededListener() {

			@Override
			public void uploadSucceeded(SucceededEvent event) {
				// create object
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile.setFileName(receiver.getOldName());
				contractEventFile.setFileLocation(receiver.getNewName());
				contractEventFile.setEventLinkType("Company");
				contractEventFile.setUpLoadUser(getCurrentUser());
				contractEventFile.setUploadTime(new Date());
				if (!contractEventFile.getFileName().equals("") && contractEventFile.getFileName() != null) {

					try {
						ftpService.storeFile("EventFile", receiver.getNewName(),
								new ByteArrayInputStream(receiver.getFos().toByteArray()));
						
						contractEventFileList.add(contractEventFile);
						contractEventFileContainer.removeAllItems();
						contractEventFileContainer.addAll(contractEventFileList);
					} catch (Exception e) {
						NotificationUtil.error(e.getMessage());
						return;
					}
		
				} else {
					NotificationUtil.error("Please select the correct file upload ");
				}
			}
		});

		return fileLayout;
	}

	private void deleteFile(ContractEventFile contractEventFile) {
		try {
			ftpService.deleteFile("EventFile", contractEventFile.getFileLocation());
		} catch (Exception e) {
			NotificationUtil.error(e.getMessage());
			return;
		}
		if (contractEventFile.getId() != null) {
			// Delete this file from database
			contractEventFileService.delete(contractEventFile);
		}
		// 从set中删除
		contractEventFileList.remove(contractEventFile);

		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileList);
		upLoadTable.setPageLength(upLoadTable.getItemIds().size());
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

}
