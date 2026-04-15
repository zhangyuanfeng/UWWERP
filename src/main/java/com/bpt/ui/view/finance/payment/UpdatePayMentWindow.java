package com.bpt.ui.view.finance.payment;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.entity.BankAccount;
import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.EmailLog;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.TrustReceipt;
import com.bpt.entity.User;
import com.bpt.service.BankAccountService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.EmailLogService;
import com.bpt.service.ItemService;
import com.bpt.service.TrustReceiptService;
import com.bpt.service.email.Email;
import com.bpt.service.email.EmailService;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.view.message.EmailDataSourceHelper;
import com.bpt.ui.view.message.SendEmailWindow.EmailDataSource;
import com.bpt.ui.view.physical.Contract.Payment.template.PaymentContact;
import com.bpt.util.DownloaderUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.bpt.util.downloader.StreamSourceAsWordTemplate;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.server.VaadinSession;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class UpdatePayMentWindow extends Window {

	@Autowired
	private ContractPaymentDetailService contractPaymentDetailService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ApplicationConfiguration appConfig;
	
	private Label PaymentRefValue;
	private Label CounterpartyValue;
	private Label OperationUserValue;
	private Label AmountValue;
	private Label CurrencyValue;
	private Label PaymentTermsValue;
	private Label BankValue;
	private Label AccountValue;
	private Label LCValue;
	private Label StatusValue;
	private Label estimatePaymentDateValue;
	private Label PaymentDateValue;
	private Label requestDateValue;
	private Label detailValue;
	private Label norDateLabel;
	private Table table;
	private Button downloadButton;
	private ComboBox paymentTermsBox;
	private Label ExpireType;
	private ComboBox ExpireTypeBox;
	private Label ExpireDays;
	private TextField daysValue;
	private ErpComboBox BankBox;
	private ComboBox accountBox;
	private DateField paymentDateField;
	private Label trExpriedDateLabel;
	private DateField trExpriedDate;
	private DateField norDateValue;
	private Label trMixLabel;
	private TextField trMixValue;
	private Button submitBtn;
	private ContractPayment contractPayment;
	private ItemService itemService;
	private BankAccountService bankAccountService;
	private BeanItemContainer<Company> bankValueContainer;
	private BeanItemContainer<BankAccount> accountValueContainer;
	private ContractPaymentService contractPaymentService;
	private ContractEventFileService contractEventFileService;
	private TrustReceiptService trustReceiptService;
	private CompanyService companyService;
	private BeanItemContainer<Item> PaymentTermsValueContainer;
	private ContractInvoiceService contractInvoiceService;
	private ContractShipmentEventService contractShipmentEventService;
	private DecimalFormat decimalFormat = new DecimalFormat("######0.00");//格式化设置  
	
	private Date expireEventDate;
	
	private Label paymentAccountValueLabel;
	
	private TrustReceipt tr;
	
	private ComboBox fxTypeBox;
	private TextField fxAmount;
	private TextField fxRate;
	
	private EmailDataSourceHelper emailDataSourceHelper;
	@Autowired
	private EmailService emailService;
	@Autowired
	private EmailLogService emailLogService;
	@Autowired
	private ContractresourceService contractresourceService;

	public UpdatePayMentWindow(@Autowired ApplicationContext context) {
		super();
		center();
		setCaption(StringConstants.Update_PayMent);
		itemService = context.getBean(ItemService.class);
		companyService = context.getBean(CompanyService.class);
		bankAccountService = context.getBean(BankAccountService.class);
		contractPaymentService = context.getBean(ContractPaymentService.class);
		contractInvoiceService = context.getBean(ContractInvoiceService.class);
		trustReceiptService = context.getBean(TrustReceiptService.class);
		contractEventFileService = context.getBean(ContractEventFileService.class);
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		appConfig = context.getBean(ApplicationConfiguration.class);
		
		emailDataSourceHelper = context.getBean(EmailDataSourceHelper.class);
		
		initUI();
		initEvent();
		setModal(true);

	}

	public void initUI() {
		Panel panel = new Panel();
		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);

		// 上方信息布局
		VerticalLayout infoLayout = new VerticalLayout();
		infoLayout.setWidth("100%");
		infoLayout.setSpacing(true);

		mainLayout.addComponent(infoLayout);

		// 表单布局
		GridLayout infoGrid = buildGrid();
		infoLayout.addComponents(infoGrid);

		//关联的发票信息table
		table = buildTable();
		infoLayout.addComponent(table);
		
		// 下方编辑信息布局
		VerticalLayout editLayout = new VerticalLayout();
		GridLayout editGrid = buildEdit();
		editLayout.addComponent(editGrid);
		mainLayout.addComponent(editLayout);

		// 按钮
		submitBtn = new Button(StringConstants.SUBMIT);
		submitBtn.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(submitBtn);
		mainLayout.setComponentAlignment(submitBtn, Alignment.MIDDLE_CENTER);
		setContent(panel);
	}

	public GridLayout buildGrid() {
		GridLayout gridLayout = new GridLayout(6, 6);
		gridLayout.setWidth("100%");
		gridLayout.addStyleName("erp-form-view");

		// Payment Ref
		Label PaymentRef = new Label(StringConstants.Payment_Ref);
		PaymentRef.addStyleName("erp-control-label");
		gridLayout.addComponent(PaymentRef, 0, 0);
		PaymentRefValue = new Label();
		PaymentRefValue.addStyleName("erp-form-control");
		gridLayout.addComponent(PaymentRefValue, 1, 0);

		// Counter Party
		Label CounterParty = new Label(StringConstants.COUNTER_PARTY);
		CounterParty.addStyleName("erp-control-label");
		gridLayout.addComponent(CounterParty, 2, 0);
		CounterpartyValue = new Label();
		CounterpartyValue.addStyleName("erp-form-control");
		gridLayout.addComponent(CounterpartyValue, 3, 0);

		// Requestor
		Label Requestor = new Label(StringConstants.Requestor);
		Requestor.addStyleName("erp-control-label");
		gridLayout.addComponent(Requestor, 4, 0);
		OperationUserValue = new Label();
		OperationUserValue.addStyleName("erp-form-control");
		gridLayout.addComponent(OperationUserValue, 5, 0);

		// Amount
		Label Amount = new Label(StringConstants.USER_ACCOUNT);
		Amount.addStyleName("erp-control-label");
		gridLayout.addComponent(Amount, 0, 1);
		AmountValue = new Label();
		AmountValue.addStyleName("erp-form-control");
		gridLayout.addComponent(AmountValue, 1, 1);

		// Currency
		Label Currency = new Label(StringConstants.Currency);
		Currency.addStyleName("erp-control-label");
		gridLayout.addComponent(Currency, 2, 1);
		CurrencyValue = new Label();
		CurrencyValue.addStyleName("erp-form-control");
		gridLayout.addComponent(CurrencyValue, 3, 1);

		// Payment Terms
		Label PaymentTerms = new Label(StringConstants.Payment_Terms);
		PaymentTerms.addStyleName("erp-control-label");
		PaymentTermsValue = new Label();
		PaymentTermsValue.addStyleName("erp-form-control");
		gridLayout.addComponent(PaymentTerms, 4, 1);
		gridLayout.addComponent(PaymentTermsValue, 5, 1);

		// Bank
		Label Bank = new Label(StringConstants.Bank);
		Bank.addStyleName("erp-control-label");
		gridLayout.addComponent(Bank, 0, 2);
		BankValue = new Label();
		BankValue.addStyleName("erp-form-control");
		gridLayout.addComponent(BankValue, 1, 2);

		// Account
		Label Account = new Label(StringConstants.USER_ACCOUNT);
		Account.addStyleName("erp-control-label");
		gridLayout.addComponent(Account, 2, 2);
		AccountValue = new Label();
		AccountValue.addStyleName("erp-form-control");
		gridLayout.addComponent(AccountValue, 3, 2);

		// Status
		Label Status = new Label(StringConstants.STATUS);
		Status.addStyleName("erp-control-label");
		gridLayout.addComponent(Status, 4, 2);
		StatusValue = new Label();
		StatusValue.addStyleName("erp-form-control");
		gridLayout.addComponent(StatusValue, 5, 2);

		// Est Payment Date
		Label estimatePaymentDate = new Label(StringConstants.Payment_Due_Date);
		estimatePaymentDate.addStyleName("erp-control-label");
		estimatePaymentDateValue = new Label();
		estimatePaymentDateValue.addStyleName("erp-form-control");
		gridLayout.addComponent(estimatePaymentDate, 0, 3);
		gridLayout.addComponent(estimatePaymentDateValue, 1, 3);

		// Payment Date
		Label PaymentDate = new Label(StringConstants.Receive_Date);
		PaymentDate.addStyleName("erp-control-label");
		PaymentDateValue = new Label();
		PaymentDateValue.addStyleName("erp-form-control");
		gridLayout.addComponent(PaymentDate, 2, 3);
		gridLayout.addComponent(PaymentDateValue, 3, 3);

		// Request Date
		Label RequestDate = new Label(StringConstants.Request_Date);
		RequestDate.addStyleName("erp-control-label");
		gridLayout.addComponent(RequestDate, 4, 3);
		requestDateValue = new Label();
		requestDateValue.addStyleName("erp-form-control");
		gridLayout.addComponent(requestDateValue, 5, 3);

		// L/C No
		Label LCNo = new Label(StringConstants.LC_No);
		LCNo.addStyleName("erp-control-label");
		gridLayout.addComponent(LCNo, 0, 4);
		LCValue = new Label();
		LCValue.addStyleName("erp-form-control");
		gridLayout.addComponent(LCValue, 1, 4);

		// Detail
		Label detail = new Label(StringConstants.Detail);
		detail.addStyleName("erp-control-label");
		detailValue = new Label();
		detailValue.addStyleName("erp-form-control");
		gridLayout.addComponent(detail, 2, 4);
		gridLayout.addComponent(detailValue, 3, 4, 5, 4);
		
		Label paymentAccountLabel = new Label("CP Bank Account:");
		paymentAccountLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(paymentAccountLabel, 0, 5);
		
		paymentAccountValueLabel = new Label();
		paymentAccountValueLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(paymentAccountValueLabel, 1,5, 5, 5);	

		return gridLayout;

	}

	public Table buildTable() {
		table = new Table();
		table.setWidth("100%");
		table.addStyleName("erp-table erp-table-striped");
		table.setColumnHeader("invoiceId", StringConstants.Invoice_ID);
		table.setColumnHeader("invoiceRef", StringConstants.Invoice_Ref);
		table.setColumnHeader("invoiceType", StringConstants.Invoice_Type);
		table.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("invoiceDetail", StringConstants.Invoice_Detail);
		table.setColumnHeader("amount", StringConstants.Total_Amount);
		table.setColumnHeader("balAmount", StringConstants.Bal_Amount);
		table.setColumnHeader("payAmount", StringConstants.Pay_Amount);
		table.setColumnHeader("currency", StringConstants.Currency);

		table.setPageLength(3);

		table.addContainerProperty("invoiceId", Label.class, null);
		table.addContainerProperty("invoiceRef", Label.class, null);
		table.addContainerProperty("invoiceType", Label.class, null);
		table.addContainerProperty("counterParty", Label.class, null);
		table.addContainerProperty("invoiceDetail", Label.class, null);
		table.addContainerProperty("amount", Label.class, null);
		table.addContainerProperty("payAmount", Label.class, null);
		table.addContainerProperty("currency", Label.class, null);
		table.addContainerProperty("invoiceId", Label.class, null);
		table.setVisibleColumns("invoiceId", "invoiceRef", "invoiceType", "counterParty", "invoiceDetail", "amount",
				"payAmount", "currency");
		return table;
	}

	public GridLayout buildEdit() {
		GridLayout grid = new GridLayout(6, 4);
		grid.setWidth("100%");
		grid.addStyleName("erp-form");
		grid.setSpacing(true);

		Label paymentTermsLabel = new Label(StringConstants.Payment_Terms);
		paymentTermsLabel.addStyleName("erp-form-label");
		grid.addComponent(paymentTermsLabel, 0, 0);

		HorizontalLayout paymentTermsLayout = new HorizontalLayout();
		grid.addComponent(paymentTermsLayout, 1, 0);

		paymentTermsBox = new ComboBox();
		paymentTermsLayout.addComponent(paymentTermsBox);
		paymentTermsBox.setWidth("100px");
		paymentTermsBox.setRequired(true);
		ItemGroup PaymentTermsValueGroup = new ItemGroup();
		PaymentTermsValueGroup.setId(ItemConstants.GROUP_REAL_PAYMENT_TERM);
		List<Item> PaymentTermsValueList = itemService.findByItemGroup(PaymentTermsValueGroup);
		PaymentTermsValueContainer = new BeanItemContainer<Item>(Item.class);
		PaymentTermsValueContainer.addAll(PaymentTermsValueList);
		paymentTermsBox.setContainerDataSource(PaymentTermsValueContainer);
		paymentTermsBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		paymentTermsBox.setItemCaptionPropertyId("name");

		
		Label bankLabel = new Label(StringConstants.Bank);
		bankLabel.addStyleName("erp-form-label");
		grid.addComponent(bankLabel, 2, 0);
		BankBox = new ErpComboBox();
		BankBox.addStyleName("erp-form-control");
		Company intLE = appConfig.getDefaultIntLE();
		List<Company> BankValueList = bankAccountService.findCompanyBank(intLE);
		bankValueContainer = new BeanItemContainer<Company>(Company.class);
		bankValueContainer.addAll(BankValueList);
		BankBox.setContainerDataSource(bankValueContainer);		
		grid.addComponent(BankBox, 3, 0);

		Label Amount = new Label(StringConstants.USER_ACCOUNT);
		Amount.addStyleName("erp-form-label");
		grid.addComponent(Amount, 4, 0);
		accountBox = new ComboBox();
		accountBox.addStyleName("erp-form-control");
		accountBox.setRequired(true);
		accountBox.setNullSelectionAllowed(false);
		grid.addComponent(accountBox, 5, 0);

		Label PaymentDate = new Label(StringConstants.Receive_Date);
		PaymentDate.addStyleName("erp-form-label");
		paymentDateField = new DateField();
		paymentDateField.addStyleName("erp-form-control");
		paymentDateField.setRequired(true);
		paymentDateField.setRequiredError("Please input the payment date.");
		grid.addComponent(PaymentDate, 0, 1);
		grid.addComponent(paymentDateField, 1, 1);
		
		ExpireType = new Label(StringConstants.Expiry_Date_Type);
		ExpireType.addStyleName("erp-form-label");
		ExpireType.setVisible(false);
		ExpireTypeBox = new ComboBox();
		ItemGroup ExpireTypeGroup = new ItemGroup();
		ExpireTypeGroup.setId(ItemConstants.Group_TRExpireType);
		List<Item> ExpireTypeGroupList = itemService.findByItemGroup(ExpireTypeGroup);
		BeanItemContainer<Item> ExpireTypeGroupContainer = new BeanItemContainer<Item>(Item.class);
		ExpireTypeGroupContainer.addAll(ExpireTypeGroupList);
		ExpireTypeBox.setContainerDataSource(ExpireTypeGroupContainer);
		ExpireTypeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		ExpireTypeBox.setItemCaptionPropertyId("name");
		ExpireTypeBox.setVisible(false);
		grid.addComponent(ExpireType, 2, 1);
		grid.addComponent(ExpireTypeBox, 3, 1);
		
		ExpireDays = new Label("Expire Days");
		ExpireDays.addStyleName("erp-form-label");
		ExpireDays.setVisible(false);
		daysValue = new TextField();
		daysValue.addStyleName("erp-form-control");
		daysValue.setVisible(false);
		grid.addComponent(ExpireDays, 4, 1);
		grid.addComponent(daysValue, 5, 1);
		
		trExpriedDateLabel = new Label(StringConstants.TR_Expried_Date);
		trExpriedDateLabel.addStyleName("erp-form-label");
		trExpriedDateLabel.setVisible(false);
		grid.addComponent(trExpriedDateLabel, 0, 2);
		trExpriedDate = new DateField();
		trExpriedDate.setVisible(false);
		trExpriedDate.addStyleName("erp-form-control");
		grid.addComponent(trExpriedDate, 1, 2);

		trMixLabel=new Label(StringConstants.TR_Mix);
		trMixLabel.addStyleName("erp-form-label");
		trMixLabel.setVisible(false);
		grid.addComponent(trMixLabel, 2, 2);
		trMixValue = new TextField();
		trMixValue.addStyleName("erp-form-control");
		trMixValue.setVisible(false);
		grid.addComponent(trMixValue, 3, 2);
		
		norDateLabel = new Label(StringConstants.NOR_DATE);
		norDateLabel.addStyleName("erp-form-label");
		norDateLabel.setVisible(false);
		grid.addComponent(norDateLabel, 4, 2);
		norDateValue = new DateField();
		norDateValue.addStyleName("erp-form-control");
		norDateValue.setVisible(false);
		grid.addComponent(norDateValue, 5, 2);

		Label fxTypeLabel = new Label(StringConstants.FX_TYPE);
		fxTypeLabel.addStyleName("erp-form-label");
		grid.addComponent(fxTypeLabel, 0, 3);
		fxTypeBox = new ComboBox();
		List<Item> fxTypeList = itemService.findByGroup(ItemConstants.GROUP_CURRENCY_TYPE);
		BeanItemContainer<Item> fxTypeContainer = new BeanItemContainer<Item>(Item.class);
		List<Item> currencyList = itemService.findByGroup(ItemConstants.GROUP_CURRENCY_TYPE);
		fxTypeContainer.addAll(currencyList);
		fxTypeBox.setContainerDataSource(fxTypeContainer);
		fxTypeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		fxTypeBox.setItemCaptionPropertyId("name");
		fxTypeBox.setNullSelectionAllowed(true);
		fxTypeBox.addStyleName("erp-form-control");
		grid.addComponent(fxTypeBox, 1, 3);
		
		Label fxAmountLabel = new Label(StringConstants.FX_AMOUNT);
		fxAmountLabel.addStyleName("erp-form-label");
		grid.addComponent(fxAmountLabel, 2, 3);
		fxAmount = new TextField();
		fxAmount.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,2})?$",
				"The Amount is a BigDecimal and has 1-2 decimal places."));
		fxAmount.addStyleName("erp-form-control");
		grid.addComponent(fxAmount, 3, 3);
		
		Label fxRateLabel = new Label(StringConstants.FX_RATE);
		fxRateLabel.addStyleName("erp-form-label");
		grid.addComponent(fxRateLabel, 4, 3);
		fxRate = new TextField();
		fxRate.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,4})?$",
				"The Amount is a BigDecimal and has 1-4 decimal places."));
		fxRate.addStyleName("erp-form-control");
		grid.addComponent(fxRate, 5, 3);
		
		trMixValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The TR Mix is a BigDecimal and has 1-3 decimal places."));

		trMixValue.addValueChangeListener(e -> {
			try {
				String value = trMixValue.getValue();
				String newstr = trMixValue.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					trMixValue.setValue(newstr);
					return;
				}

				// 处理前后的值相等的情况下，再验证。
				trMixValue.validate();

			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				trMixValue.setValidationVisible(true);

			}
		});
		return grid;

	}

	public void initEvent() {


		paymentTermsBox.addValueChangeListener(e -> {
			if (e.getProperty().getValue() != null) {
				Item item = (Item) e.getProperty().getValue();
				if (item.getId().equals(ItemConstants.ITEM_PAYMENT_TERM_CHEQUE)) {
					ExpireType.setVisible(false);
					ExpireTypeBox.setVisible(false);
					ExpireDays.setVisible(false);
					daysValue.setVisible(false);
					trExpriedDateLabel.setVisible(false);
					trExpriedDate.setVisible(false);
					trMixLabel.setVisible(false);
					trMixValue.setVisible(false);
					
					Company UOB = companyService.findById(832);
					Company BOC = companyService.findById(846);
					bankValueContainer.removeAllItems();
					bankValueContainer.addBean(UOB);
					bankValueContainer.addBean(BOC);
					BankBox.setContainerDataSource(bankValueContainer);	
				}else if (item.getId().equals(ItemConstants.ITEM_PAYMENT_TERM_TR)) {
					ExpireType.setVisible(true);
					ExpireTypeBox.setVisible(true);
					ExpireDays.setVisible(true);
					daysValue.setVisible(true);
					trExpriedDateLabel.setVisible(true);
					trExpriedDate.setVisible(true);
					trMixLabel.setVisible(false);
					trMixValue.setVisible(false);
					
					Company intLE = appConfig.getDefaultIntLE();
					List<Company> BankValueList = bankAccountService.findCompanyBank(intLE);
					bankValueContainer.removeAllItems();
					bankValueContainer.addAll(BankValueList);
					BankBox.setContainerDataSource(bankValueContainer);	
				} else if(item.getId().equals(ItemConstants.ITEM_PAYMENT_TERM_MIX)){
					ExpireType.setVisible(true);
					ExpireTypeBox.setVisible(true);
					ExpireDays.setVisible(true);
					daysValue.setVisible(true);
					trExpriedDateLabel.setVisible(true);
					trExpriedDate.setVisible(true);
					trMixLabel.setVisible(true);
					trMixValue.setVisible(true);
					
					Company intLE = appConfig.getDefaultIntLE();
					List<Company> BankValueList = bankAccountService.findCompanyBank(intLE);
					bankValueContainer.removeAllItems();
					bankValueContainer.addAll(BankValueList);
					BankBox.setContainerDataSource(bankValueContainer);	
				}else{
					ExpireType.setVisible(false);
					ExpireTypeBox.setVisible(false);
					ExpireDays.setVisible(false);
					daysValue.setVisible(false);
					trExpriedDateLabel.setVisible(false);
					trExpriedDate.setVisible(false);
					trMixLabel.setVisible(false);
					trMixValue.setVisible(false);
					
					Company intLE = appConfig.getDefaultIntLE();
					List<Company> BankValueList = bankAccountService.findCompanyBank(intLE);
					bankValueContainer.removeAllItems();
					bankValueContainer.addAll(BankValueList);
					BankBox.setContainerDataSource(bankValueContainer);	
				}
				
			}else{
				ExpireType.setVisible(false);
				ExpireTypeBox.setVisible(false);
				ExpireDays.setVisible(false);
				daysValue.setVisible(false);
				trExpriedDateLabel.setVisible(false);
				trExpriedDate.setVisible(false);
				trMixLabel.setVisible(false);
				trMixValue.setVisible(false);
			}
			updateAccountBox();
		});

		paymentDateField.addValueChangeListener(e -> {
			if (e.getProperty().getValue() != null && ExpireTypeBox.getValue() != null) {
				Item expireType = (Item) ExpireTypeBox.getValue();
				if(expireType.getId().intValue()== ItemEnum.getInstance().TR_EXPIRE_TYPE_PAYMENT.getId() && daysValue.getValue()!=null){
					String days = daysValue.getValue();
					if(NumberUtils.isIntegerNumber(days)){
						setExpireDate(paymentDateField.getValue(),days);
					}
				}
			}
		});
		
		ExpireTypeBox.addValueChangeListener(e->{
			Item expireType = (Item) ExpireTypeBox.getValue();
			String days = daysValue.getValue();
			if(expireType!=null){
				if(expireType.getId().intValue()== ItemEnum.getInstance().TR_EXPIRE_TYPE_PAYMENT.getId()){
					//base on PaymentDate
					if(days!=null && NumberUtils.isIntegerNumber(days)) {
						setExpireDate(paymentDateField.getValue(),days);
					}
					expireEventDate = paymentDateField.getValue();
					norDateValue.setVisible(false);
					norDateLabel.setVisible(false);
				}else if (expireType.getId().intValue()== ItemEnum.getInstance().TR_EXPIRE_TYPE_NOR.getId()){
					//base on Nor Date;
					Date nor = null;
					List<ContractPaymentDetail> paymentList = contractPaymentDetailService.findByPayment(contractPayment);
					if(paymentList.size()>0){
						ContractInvoice inovice =  paymentList.get(0).getContractInvoice();
						Contractresource resource = contractInvoiceService.findContractresourceByInvoice(inovice);
						if(resource!=null){
							Item subeventType = ItemEnum.getInstance().CONTRACT_EVENT_DISCHARGE_NOR.getItem();
							List<ContractShipmentEvent> eventList = contractShipmentEventService.findByContractresourceAndSubeventTypeOrderByEventTime(resource, subeventType);
							if(eventList.size()>0){
								nor = eventList.get(0).getEventTime();
							}
						}
					}
					if(nor!=null){
						if(days!=null && NumberUtils.isIntegerNumber(days)) {
							setExpireDate(nor,days);
						}
						norDateValue.setValue(nor);
						expireEventDate = nor;
					}			
					norDateValue.setVisible(true);
					norDateLabel.setVisible(true);
				}else if (expireType.getId().intValue()== ItemEnum.getInstance().TR_EXPIRE_TYPE_LC.getId()){
					//base on LC Issue Date;
					Letterofcredit lc = contractPayment.getLc();
					if(lc!=null&&lc.getLcDate()!=null){
						if(days!=null && NumberUtils.isIntegerNumber(days)) {
							setExpireDate(lc.getLcDate(),days);
						}
						expireEventDate = lc.getLcDate();
					}
					norDateValue.setVisible(false);
					norDateLabel.setVisible(false);
				}
			}
			
			if (expireType.getId().intValue()== ItemEnum.getInstance().TR_EXPIRE_TYPE_DA.getId()){
				daysValue.setValue("");
				trExpriedDate.setValue(null);
				norDateValue.setVisible(false);
				norDateLabel.setVisible(false);
			}
		});
		
		norDateValue.addValueChangeListener(e->{
			expireEventDate = norDateValue.getValue();
			String days = daysValue.getValue();
			if(days!=null && NumberUtils.isIntegerNumber(days)){
				setExpireDate(norDateValue.getValue(),days);
			}
		});
		
		
		daysValue.addValueChangeListener(e->{
			Item expireType = (Item) ExpireTypeBox.getValue();
			String days = daysValue.getValue();
			if(days!=null && expireType!=null && NumberUtils.isIntegerNumber(days)){
				if(expireType.getId().intValue()== ItemEnum.getInstance().TR_EXPIRE_TYPE_PAYMENT.getId()){
					//base on PaymentDate
					setExpireDate(paymentDateField.getValue(),days);
					expireEventDate = paymentDateField.getValue();
				}else if (expireType.getId().intValue()== ItemEnum.getInstance().TR_EXPIRE_TYPE_NOR.getId()){
					//base on Nor Date;
					Date nor = null;
					List<ContractPaymentDetail> paymentList = contractPaymentDetailService.findByPayment(contractPayment);
					if(paymentList.size()>0){
						ContractInvoice inovice =  paymentList.get(0).getContractInvoice();
						Contractresource resource = contractInvoiceService.findContractresourceByInvoice(inovice);
						if(resource!=null){
							Item subeventType = ItemEnum.getInstance().CONTRACT_EVENT_DISCHARGE_NOR.getItem();
							List<ContractShipmentEvent> eventList = contractShipmentEventService.findByContractresourceAndSubeventTypeOrderByEventTime(resource, subeventType);
							if(eventList.size()>0){
								nor = eventList.get(0).getEventTime();
							}
						}
					}
					if(nor!=null){
						setExpireDate(nor,days);
						expireEventDate = nor;
					}			
				}else if (expireType.getId().intValue()== ItemEnum.getInstance().TR_EXPIRE_TYPE_LC.getId()){
					//base on LC Issue Date;
					Letterofcredit lc = contractPayment.getLc();
					if(lc!=null&&lc.getLcDate()!=null){
						setExpireDate(lc.getLcDate(),days);
						expireEventDate = lc.getLcDate();
					}
				}
			}
		});

		submitBtn.addClickListener(e -> {

			if (paymentTermsBox.getValue() == null) {
				NotificationUtil.error("PaymentTerms can not be null");
				return;
			}
			
			if(paymentDateField.getValue()==null) {
				NotificationUtil.error("Payment Date can not be null");
				return;
			}
			
			if (((Item) paymentTermsBox.getValue()).getId().equals(ItemConstants.ITEM_PAYMENT_TERM_TR) && trExpriedDate.getValue()==null) {
				NotificationUtil.error("TR Expired can not be null");
				return;
			}
			
			if(accountBox.getValue()==null) {
				NotificationUtil.error("Payment Account can not be null");
				return;
			}

			contractPayment = getContractPayment();
			contractPayment.setFinacePaymentTerm((Item) paymentTermsBox.getValue());
			contractPayment.setPaymentDate(paymentDateField.getValue());
			contractPayment.setUpdateBy(getCurrentUser());
			if(contractPayment.getPaymentStatus().getId().intValue()!=ItemConstants.ITEM_PAYMENT_COMPLETED) {
				contractPayment.setUpdateTime(new Date());
				Item status = itemService.findById(ItemConstants.ITEM_PAYMENT_COMPLETED);
				contractPayment.setPaymentStatus(status);
			}
			contractPayment.setBankAccount((BankAccount) accountBox.getValue());
			
			if(fxTypeBox.getValue()!=null)
				contractPayment.setFxType((Item) fxTypeBox.getValue());
			if(!fxAmount.getValue().equals(""))
				contractPayment.setFxAmount(new BigDecimal(fxAmount.getValue()));
			if(!fxRate.getValue().equals(""))
				contractPayment.setFxRate(new BigDecimal(fxRate.getValue()));
			
			
			contractPaymentService.save(contractPayment);
			

			//payment term选择tr时
			if (contractPayment.getFinacePaymentTerm().getId().equals(ItemConstants.ITEM_PAYMENT_TERM_TR)) {
				
				//create TR for each invoice 
				for (ContractPaymentDetail cpd : contractPaymentDetailService.findByPayment(contractPayment)) {
					
					TrustReceipt trustReceipt = trustReceiptService.findByContractPaymentAndContractInvoice(contractPayment,cpd.getContractInvoice());
					
					if(trustReceipt==null){
						 trustReceipt = new TrustReceipt();
					}
					
					trustReceipt.setBankAccount((BankAccount) accountBox.getValue());
					trustReceipt.setExpireDate(trExpriedDate.getValue());
					trustReceipt.setCreateUser(getCurrentUser());
					trustReceipt.setCreateDate(new Date());
					trustReceipt.setCurrency(contractPayment.getCurrency());
					trustReceipt.setUsageDate(contractPayment.getPaymentDate());
					trustReceipt.setUpdateDate(new Date());
					trustReceipt.setCreateDate(new Date());
					trustReceipt.setUpdateUser(getCurrentUser());
					trustReceipt.setCreateUser(getCurrentUser());
					Item trStatus = itemService.findById(165);
					trustReceipt.setStatus(trStatus);
					if(cpd.getContractInvoice().getPaymentRole().getId().intValue() == ItemEnum.getInstance().PAYMENT_ROLE_AP.getId()) {
						trustReceipt.setAmount(cpd.getAmount());
					}else {
						trustReceipt.setAmount(cpd.getAmount().multiply(new BigDecimal("-1")));
					}
					trustReceipt.setLetterOfCredit(contractPayment.getLc());
					trustReceipt.setContractPayment(contractPayment);
					trustReceipt.setContractInvoice(cpd.getContractInvoice());
					Item expireType = (Item) ExpireTypeBox.getValue();
					String days = daysValue.getValue();
					if(expireType!=null){
						trustReceipt.setExpireDateType(expireType);
						if(expireType.getId().intValue()== ItemEnum.getInstance().TR_EXPIRE_TYPE_DA.getId()){
							trustReceipt.setExpireEventDate(trExpriedDate.getValue());
							trustReceipt.setExpireDateNumber(0);
						}else{
							if(expireEventDate!=null){
								trustReceipt.setExpireEventDate(expireEventDate);
							}else if(expireType.getId().intValue()== ItemEnum.getInstance().TR_EXPIRE_TYPE_NOR.getId()){
								if(days!=null && NumberUtils.isIntegerNumber(days)){
									Calendar c = Calendar.getInstance();
									c.setTime(trExpriedDate.getValue());
									c.add(Calendar.DAY_OF_MONTH, 0- new Integer(days));
									trustReceipt.setExpireEventDate(c.getTime());
								}
							}
							
							if(days!=null && NumberUtils.isIntegerNumber(days)){
								trustReceipt.setExpireDateNumber(new Integer(days));
							}
						}
					}
					trustReceiptService.save(trustReceipt);
				}
			}
			//payment term选择mix时,trMix值不能小于0且不能大于界面上的amount
			if(contractPayment.getFinacePaymentTerm().getId().equals(ItemConstants.ITEM_PAYMENT_TERM_MIX)){
				//判断trMix值
				if(!trMixCompare())		
					return;
				
				BigDecimal trAmount = new BigDecimal(trMixValue.getValue());
				
				for (ContractPaymentDetail cpd : contractPaymentDetailService.findByPayment(contractPayment)) {
					
					if(trAmount.compareTo(new BigDecimal("0"))<=0){
						break;
					}
				
					TrustReceipt trustReceipt = trustReceiptService.findByContractPaymentAndContractInvoice(contractPayment,cpd.getContractInvoice());
					if(trustReceipt==null){
						 trustReceipt = new TrustReceipt();
					}
					trustReceipt.setBankAccount((BankAccount) accountBox.getValue());
					trustReceipt.setExpireDate(trExpriedDate.getValue());
					trustReceipt.setCreateUser(getCurrentUser());
					trustReceipt.setCreateDate(new Date());
					Item trStatus = itemService.findById(165);
					trustReceipt.setStatus(trStatus);
					if(cpd.getAmount().compareTo(trAmount)<=0) {
						trustReceipt.setAmount(cpd.getAmount());
						trAmount = trAmount.subtract(cpd.getAmount());
					}else {
						trustReceipt.setAmount(trAmount);
						trAmount = trAmount.subtract(cpd.getAmount());
					}
					
					trustReceipt.setLetterOfCredit(contractPayment.getLc());				
					trustReceipt.setContractPayment(contractPayment);
					trustReceipt.setContractInvoice(cpd.getContractInvoice());
					Item expireType = (Item) ExpireTypeBox.getValue();
					String days = daysValue.getValue();
					if(expireType!=null){
						trustReceipt.setExpireDateType(expireType);
						if(expireType.getId().intValue()== ItemEnum.getInstance().TR_EXPIRE_TYPE_DA.getId()){
							trustReceipt.setExpireEventDate(trExpriedDate.getValue());
							trustReceipt.setExpireDateNumber(0);
						}else{
							if(expireEventDate!=null){
								trustReceipt.setExpireEventDate(expireEventDate);
							}else if(expireType.getId().intValue()== ItemEnum.getInstance().TR_EXPIRE_TYPE_NOR.getId()){
								if(days!=null && NumberUtils.isIntegerNumber(days)){
									Calendar c = Calendar.getInstance();
									c.setTime(trExpriedDate.getValue());
									c.add(Calendar.DAY_OF_MONTH, 0- new Integer(days));
									trustReceipt.setExpireEventDate(c.getTime());
								}
							}
							
							if(days!=null && NumberUtils.isIntegerNumber(days)){
								trustReceipt.setExpireDateNumber(new Integer(days));
							}
						}
					}

					trustReceiptService.save(trustReceipt);
				}
			}

			
						EmailDataSource emailContent = emailDataSourceHelper.buildPaymentEmailDataSource(contractPayment);
						try {
							// 发送附件
							Email email = new Email();
							email.setSubject(emailContent.getSubjetct());
							
							StringBuffer contentBuffer = new StringBuffer();
		
							List<String> content = emailContent.getContent();
							for (String line : content) {
								contentBuffer.append(line);
								contentBuffer.append("<br>");
							}
		
							contentBuffer.append("------------------").append("<br>");
							contentBuffer.append(getCurrentUser().getUserid()).append("<br>").append("<br>");
		
							if (emailContent.getLinkId() != null) {
								List<EmailLog> emailLogs = emailLogService.findByLinkId(emailContent.getLinkId());
								for (EmailLog emailLog : emailLogs) {
									contentBuffer.append(emailLog.getContent());
								}
							}
							List<String> addressesList ;
							
							if(contractPayment.getRequester().getEmail()!=null)
								addressesList = Arrays.asList(contractPayment.getRequester().getEmail());
							else
								addressesList = Arrays.asList("peikai@skschem.sg");
							List<String> addressesCCList = Arrays.asList("peikai@skschem.sg");
							
							email.setContent(contentBuffer.toString());
							emailService.sendEmail(email, addressesList,addressesCCList);
		
							// 生成日志
							Date sendDate = new Date();
							User sendUser = getCurrentUser();
							String linkType = emailContent.getLinkType();
		
							List<Integer> linkIds = new ArrayList<>();
							linkIds.add(emailContent.getLinkId());
							
		
							for (Integer linkId : linkIds) {
								EmailLog emailLog = new EmailLog();
								emailLog.setContent(contentBuffer.toString());
								emailLog.setSubject(emailContent.getSubjetct());
								emailLog.setSendTime(sendDate);
								emailLog.setSendUser(sendUser);
								emailLog.setLinkType(linkType);
								emailLog.setLinkId(linkId);
								emailLogService.save(emailLog);
							}
						} catch (Exception e2) {
							e2.printStackTrace();
						}
				
			
			submitAfter();
		});

		BankBox.addValueChangeListener(e -> {
			updateAccountBox();
			
			Item nor = ItemEnum.getInstance().TR_EXPIRE_TYPE_NOR.getItem();
			Item payment = ItemEnum.getInstance().TR_EXPIRE_TYPE_PAYMENT.getItem();
			Item lc = ItemEnum.getInstance().TR_EXPIRE_TYPE_LC.getItem();
			
			Company bank = (Company) BankBox.getValue();
			
			//根据银行确定TR Expire的类型
			Item ptSel = (Item)paymentTermsBox.getValue();
			if(ptSel!=null&&bank!=null&& tr == null){
				if(ptSel.getId() == ItemEnum.getInstance().PAYMENT_TERM_TR.getId()||ptSel.getId() == ItemEnum.getInstance().PAYMENT_TERM_MIX.getId()){
					if(bank.getCompanyCode().contains("ABN")){
						ExpireTypeBox.setValue(nor);
						daysValue.setValue("45");
					}else if(bank.getCompanyCode().contains("BOC")){
						ExpireTypeBox.setValue(payment);
						daysValue.setValue("60");
					}else if(bank.getCompanyCode().contains("BNP")){
						ExpireTypeBox.setValue(payment);
						daysValue.setValue("60");
					}else if(bank.getCompanyCode().contains("CITI")){
						ExpireTypeBox.setValue(payment);
						daysValue.setValue("60");
					}else if(bank.getCompanyCode().contains("CS")){
						ExpireTypeBox.setValue(lc);
						daysValue.setValue("60");
					}else if(bank.getCompanyCode().contains("AGRICOLE")){
						ExpireTypeBox.setValue(nor);
						daysValue.setValue("30");
					}else if(bank.getCompanyCode().contains("DBS")){
						ExpireTypeBox.setValue(payment);
						daysValue.setValue("60");
					}else if(bank.getCompanyCode().contains("ICBC")){
						ExpireTypeBox.setValue(payment);
						daysValue.setValue("60");
					}else if(bank.getCompanyCode().contains("ING")){
						ExpireTypeBox.setValue(payment);
						daysValue.setValue("60");
					}else if(bank.getCompanyCode().contains("MAY")){
						ExpireTypeBox.setValue(payment);
						daysValue.setValue("60");
					}else if(bank.getCompanyCode().contains("OCBC")){
						ExpireTypeBox.setValue(nor);
						daysValue.setValue("45");
					}else if(bank.getCompanyCode().contains("RABO")){
						ExpireTypeBox.setValue(payment);
						daysValue.setValue("30");
					}else if(bank.getCompanyCode().contains("SMBC")){
						ExpireTypeBox.setValue(payment);
						daysValue.setValue("45");
					}else if(bank.getCompanyCode().contains("SPDB")){
						ExpireTypeBox.setValue(lc);
						daysValue.setValue("90");
					}else if(bank.getCompanyCode().contains("UOB")){
						ExpireTypeBox.setValue(payment);
						daysValue.setValue("60");
					}else if(bank.getCompanyCode().contains("BTMU")){
						ExpireTypeBox.setValue(payment);
						daysValue.setValue("30");
					}
				}
			}
		});
	}
	
	private void setExpireDate(Date date,String days){
		if(date==null)
			return;
		Integer day = new Integer(days);
		Calendar c = Calendar.getInstance();
		c.setTime(date);
		c.add(Calendar.DAY_OF_MONTH, day);
		int weekDay = c.get(Calendar.DAY_OF_WEEK);
		boolean isFirstSunday = (c.getFirstDayOfWeek() == Calendar.SUNDAY);  
		if(isFirstSunday){  
		    weekDay = weekDay - 1;  
		    if(weekDay == 0){  
		        weekDay = 7;  
		    }  
		} 
		if(weekDay==6){
			c.add(Calendar.DAY_OF_MONTH, -1);
		}
		if(weekDay==7){
			c.add(Calendar.DAY_OF_MONTH, -2);
		}
		trExpriedDate.setValue(c.getTime());
	}

	private void updateAccountBox(){
		if(paymentTermsBox.getValue()==null)
			return;
		
		Company intLE = appConfig.getDefaultIntLE();
		
		Item accountType = new Item();
		Item ptSel = (Item)paymentTermsBox.getValue();
		if(ptSel==null)
			return;
		//accountType item
		Item atItem = new Item();
		if(ptSel.getId() == ItemEnum.getInstance().PAYMENT_TERM_TR.getId()){
			atItem = ItemEnum.getInstance().ACCOUNT_TYPE_TR.getItem();
		}else {
			atItem = ItemEnum.getInstance().ACCOUNT_TYPE_CURRENT.getItem();
		}

		List<BankAccount> accountValueList = new ArrayList<BankAccount>();
		
		Item accountCcy = new Item();
		
		if(contractPayment.getCurrency().getId().intValue() == ItemEnum.getInstance().CURRENCY_TYPE_USD.getId()) {
			accountCcy = ItemEnum.getInstance().ACCOUNT_TYPE_USD.getItem();
		}else if(contractPayment.getCurrency().getId().intValue() == ItemEnum.getInstance().CURRENCY_TYPE_EUR.getId()) {
			accountCcy = ItemEnum.getInstance().ACCOUNT_TYPE_EUR.getItem();
		}else if(contractPayment.getCurrency().getId().intValue() == ItemEnum.getInstance().CURRENCY_TYPE_SGD.getId()) {
			accountCcy = ItemEnum.getInstance().ACCOUNT_TYPE_SGD.getItem();
		}else if(contractPayment.getCurrency().getId().intValue() == ItemEnum.getInstance().CURRENCY_TYPE_CNY.getId()) {
			accountCcy = ItemEnum.getInstance().ACCOUNT_TYPE_CNY.getItem();
		}else if(contractPayment.getCurrency().getId().intValue() == ItemEnum.getInstance().CURRENCY_TYPE_IDR.getId()) {
			accountCcy = ItemEnum.getInstance().ACCOUNT_TYPE_IDR.getItem();
		}else {
			accountCcy = ItemEnum.getInstance().ACCOUNT_TYPE_USD.getItem();
		}

		// if the payment term is mixed then have to choose account manually. However, the mix payment term is not properly designed.
		if(ptSel.getId() == ItemEnum.getInstance().PAYMENT_TERM_MIX.getId()){
			accountValueList = bankAccountService.findByCompanyAndBankAndAccountCcyType(intLE,(Company) BankBox.getValue(),accountCcy);
		}else if(ptSel.getId() == ItemEnum.getInstance().PAYMENT_TERM_CHEQUE.getId()){
			accountValueList = bankAccountService.findByCompanyAndBankAndAccountCcyTypeAndAccountType(intLE,(Company) BankBox.getValue(),accountCcy,ItemEnum.getInstance().ACCOUNT_TYPE_CURRENT.getItem());
		}else{
			accountValueList = bankAccountService.findByCompanyAndBankAndAccountCcyTypeAndAccountType(intLE,(Company) BankBox.getValue(),accountCcy,atItem);
		}
		accountValueContainer = new BeanItemContainer<BankAccount>(BankAccount.class);
		accountValueContainer.addAll(accountValueList);
		accountBox.setEnabled(true);
		accountBox.setContainerDataSource(accountValueContainer);
		accountBox.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		// 设置标题
		List<BankAccount> bankAccounts = accountValueContainer.getItemIds();
		for (BankAccount bankAccount : bankAccounts) {
			String caption = bankAccount.getAccountNo()+" "+bankAccount.getAccountCcyType().getName();
			accountBox.setItemCaption(bankAccount, caption);
		}

		if(accountValueList.size()==1){
			//if the value has only one choice, set the value and disable it
			accountBox.setValue(accountValueList.get(0));
			accountBox.setEnabled(false);
		}
	}


	public Boolean trMixCompare(){
		if(trMixValue.getValue().equals("")){
			NotificationUtil.error("TR Mix can not be null");
			return false;
		}
		if(new BigDecimal(trMixValue.getValue()).intValue()<=0){
			NotificationUtil.error("TR Mix can not be less than or equals zero");
			return false;
		}
		if(new BigDecimal(trMixValue.getValue()).compareTo(contractPayment.getAmount())>0){
			NotificationUtil.error("TR Mix can not be greater than the amount of this payment");
			return false;
		}
		return true;		
	}

	
	// 初始化信(上方显示基本信息，下面显示要修改的信息)
	public void initData(ContractPayment contractPayment) {
		this.contractPayment = contractPayment;

		List<ContractPaymentDetail> PaymentDetailList = contractPaymentDetailService.findByPayment(contractPayment);
		table.removeAllItems();

		AmountValue.setValue(decimalFormat.format(contractPayment.getAmount()));

		if (contractPayment.getCurrency() != null) {
			CurrencyValue.setValue(contractPayment.getCurrency().getName());
		}

		PaymentRefValue.setValue(contractPayment.getPaymentRef());
		CounterpartyValue.setValue(contractPayment.getCounterparty().getCompanyName());
		if (contractPayment.getRequester() != null)
			OperationUserValue.setValue(contractPayment.getRequester().getUserid());
		if (contractPayment.getFinacePaymentTerm() != null)
			PaymentTermsValue.setValue(contractPayment.getFinacePaymentTerm().getName());
		StatusValue.setValue(contractPayment.getPaymentStatus().getName());
		if (contractPayment.getBankAccount() != null) {
			AccountValue.setValue(contractPayment.getBankAccount().getAccountNo());
			BankValue.setValue(contractPayment.getBankAccount().getBank().getCompanyName());
		}
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		if (contractPayment.getPaymentDueDate() != null)
			estimatePaymentDateValue.setValue(sdf.format(contractPayment.getPaymentDueDate()));
		if (contractPayment.getPaymentDate() != null)
			PaymentDateValue.setValue(sdf.format(contractPayment.getPaymentDate()));
		if (contractPayment.getRequestPaymentDate() != null)
			requestDateValue.setValue(sdf.format(contractPayment.getRequestPaymentDate()));
		else
			requestDateValue.setValue("");
		if (contractPayment.getDetail() != null) {
			detailValue.setValue(contractPayment.getDetail());
		}
		if (contractPayment.getLc() != null)
			LCValue.setValue(contractPayment.getLc().getLcReference());
		
		if(contractPayment.getFxType()!=null)
			fxTypeBox.setValue(contractPayment.getFxType());
		
		if(contractPayment.getFxRate()!=null)
			fxRate.setValue(contractPayment.getFxRate().toString());
		
		if(contractPayment.getFxAmount()!=null)
			fxAmount.setValue(contractPayment.getFxAmount().toString());
		
		if(contractPayment.getCpAccount()!=null)
			paymentAccountValueLabel.setValue(contractPayment.getCpAccount().toString());

		int j = 1;
		for (ContractPaymentDetail paymentDetail : PaymentDetailList) {
			Label invoiceRef = new Label(paymentDetail.getContractInvoice().getInvoiceRef());
			Label invoiceType = new Label();
			if (paymentDetail.getContractInvoice().getInvoiceType() != null) {
				invoiceType.setValue(paymentDetail.getContractInvoice().getInvoiceType().getName());
			}
			Label invoiceDetail = new Label(paymentDetail.getContractInvoice().getDetail());
			Label counterParty = new Label(paymentDetail.getContractInvoice().getCounterpartyId().getCompanyCode());
			Label amount = new Label(decimalFormat.format(paymentDetail.getContractInvoice().getAmount()));

			//			BigDecimal payment = contractPaymentDetailService
			//					.findTotalAmountByContractInvoice(paymentDetail.getContractInvoice());
			Label currency = new Label(paymentDetail.getContractInvoice().getCurrency().getName());
			Label payAmount = new Label(decimalFormat.format(paymentDetail.getAmount()));
			Label invoiceId = new Label(paymentDetail.getContractInvoice().getId().toString());

			Object[] linesTypical = new Object[8];
			linesTypical[0] = invoiceId;
			linesTypical[1] = invoiceRef;
			linesTypical[2] = invoiceType;
			linesTypical[3] = counterParty;
			linesTypical[4] = invoiceDetail;
			linesTypical[5] = amount;
			linesTypical[6] = payAmount;
			linesTypical[7] = currency;
			table.addItem(linesTypical, new Integer(j));
			j++;
		}
		table.setPageLength(table.getItemIds().size());

		paymentTermsBox.setValue(contractPayment.getFinacePaymentTerm());
		if (contractPayment.getBankAccount() != null) {
			accountBox.setValue(contractPayment.getBankAccount().getAccountNo());
			BankBox.setValue(contractPayment.getBankAccount().getBank());
		}
		// account的下拉值由bank决定
		accountBox.setValue(contractPayment.getBankAccount());
		
		paymentDateField.setValue(contractPayment.getPaymentDate());
		
		if (contractPayment.getFinacePaymentTerm() != null && contractPayment.getFinacePaymentTerm().getId().equals(169)) {
			trExpriedDateLabel.setVisible(true);
			trExpriedDate.setVisible(true);
			norDateValue.setVisible(true);
			norDateLabel.setVisible(true);
		}

	}
	
	// TR Update
	public void initData(TrustReceipt tr) {
		
		this.tr = tr;
		this.contractPayment = tr.getContractPayment();

		List<ContractPaymentDetail> PaymentDetailList = contractPaymentDetailService.findByPayment(contractPayment);
		table.removeAllItems();

		AmountValue.setValue(decimalFormat.format(contractPayment.getAmount()));

		if (contractPayment.getCurrency() != null) {
			CurrencyValue.setValue(contractPayment.getCurrency().getName());
		}

		PaymentRefValue.setValue(contractPayment.getPaymentRef());
		CounterpartyValue.setValue(contractPayment.getCounterparty().getCompanyName());
		if (contractPayment.getRequester() != null)
			OperationUserValue.setValue(contractPayment.getRequester().getUserid());
		if (contractPayment.getFinacePaymentTerm() != null)
			PaymentTermsValue.setValue(contractPayment.getFinacePaymentTerm().getName());
		StatusValue.setValue(contractPayment.getPaymentStatus().getName());
		if (contractPayment.getBankAccount() != null) {
			AccountValue.setValue(contractPayment.getBankAccount().getAccountNo());
			BankValue.setValue(contractPayment.getBankAccount().getBank().getCompanyName());
		}
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		if (contractPayment.getPaymentDueDate() != null)
			estimatePaymentDateValue.setValue(sdf.format(contractPayment.getPaymentDueDate()));
		if (contractPayment.getPaymentDate() != null)
			PaymentDateValue.setValue(sdf.format(contractPayment.getPaymentDate()));
		if (contractPayment.getRequestPaymentDate() != null)
			requestDateValue.setValue(sdf.format(contractPayment.getRequestPaymentDate()));
		else
			requestDateValue.setValue("");
		if (contractPayment.getDetail() != null) {
			detailValue.setValue(contractPayment.getDetail());
		}
		if (contractPayment.getLc() != null)
			LCValue.setValue(contractPayment.getLc().getLcReference());

		int j = 1;
		for (ContractPaymentDetail paymentDetail : PaymentDetailList) {
			Label invoiceRef = new Label(paymentDetail.getContractInvoice().getInvoiceRef());
			Label invoiceType = new Label();
			if (paymentDetail.getContractInvoice().getInvoiceType() != null) {
				invoiceType.setValue(paymentDetail.getContractInvoice().getInvoiceType().getName());
			}
			Label invoiceDetail = new Label(paymentDetail.getContractInvoice().getDetail());
			Label counterParty = new Label(paymentDetail.getContractInvoice().getCounterpartyId().getCompanyCode());
			Label amount = new Label(decimalFormat.format(paymentDetail.getContractInvoice().getAmount()));

			//			BigDecimal payment = contractPaymentDetailService
			//					.findTotalAmountByContractInvoice(paymentDetail.getContractInvoice());
			Label currency = new Label(paymentDetail.getContractInvoice().getCurrency().getName());
			Label payAmount = new Label(decimalFormat.format(paymentDetail.getAmount()));
			Label invoiceId = new Label(paymentDetail.getContractInvoice().getId().toString());

			Object[] linesTypical = new Object[8];
			linesTypical[0] = invoiceId;
			linesTypical[1] = invoiceRef;
			linesTypical[2] = invoiceType;
			linesTypical[3] = counterParty;
			linesTypical[4] = invoiceDetail;
			linesTypical[5] = amount;
			linesTypical[6] = payAmount;
			linesTypical[7] = currency;
			table.addItem(linesTypical, new Integer(j));
			j++;
		}
		table.setPageLength(table.getItemIds().size());

		paymentTermsBox.setValue(contractPayment.getFinacePaymentTerm());
		if (contractPayment.getBankAccount() != null) {
			accountBox.setValue(contractPayment.getBankAccount().getAccountNo());
			BankBox.setValue(contractPayment.getBankAccount().getBank());
		}
		// account的下拉值由bank决定
		accountBox.setValue(contractPayment.getBankAccount());
		
		paymentDateField.setValue(contractPayment.getPaymentDate());
		
		ExpireTypeBox.setValue(tr.getExpireDateType());
		if(tr.getExpireDateType()!=null && tr.getExpireDateType().getId().intValue()==ItemEnum.getInstance().TR_EXPIRE_TYPE_NOR.getId()) {
			norDateValue.setVisible(true);
			norDateLabel.setVisible(true);
			norDateValue.setValue(tr.getExpireEventDate());
		}
		if(tr.getExpireDateNumber()!=null)
			daysValue.setValue(tr.getExpireDateNumber().toString());
		trExpriedDate.setValue(tr.getExpireDate());
		
		trExpriedDateLabel.setVisible(true);
		trExpriedDate.setVisible(true);
	}

	public ContractPayment getContractPayment() {
		return this.contractPayment;

	}

	// 获取当前用户
	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	public void submitAfter() {
		close();
		MakePaymentView view = (MakePaymentView) UI.getCurrent().getNavigator().getCurrentView();
		view.refresh();
	}

}
