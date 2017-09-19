package com.bpt.ui.view.finance.payment;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import com.bpt.configure.FtpSource;
import com.bpt.entity.BankAccount;
import com.bpt.entity.Company;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.TrustReceipt;
import com.bpt.entity.User;
import com.bpt.service.BankAccountService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ItemService;
import com.bpt.service.TrustReceiptService;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.physical.Contract.Payment.template.PaymentContact;
import com.bpt.util.DownloaderUtil;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.downloader.StreamSourceAsWordTemplate;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.Upload.SucceededEvent;
import com.vaadin.ui.Upload.SucceededListener;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.Upload;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class UpdatePayMentWindow extends Window {

	@Autowired
	private ContractPaymentDetailService contractPaymentDetailService;
	@Autowired
	private ApplicationContext context;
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
	private Table table;
	private Button downloadFile;
	private ComboBox paymentTermsBox;
	private ComboBox daysBox;
	private ComboBox BankBox;
	private ComboBox accountBox;
	private DateField paymentDateField;
	private Label trExpriedDateLabel;
	private DateField trExpriedDate;
	private Label trMixLabel;
	private TextField trMixValue;
	private Button submitBtn;
	private Button submit;
	private ContractPayment contractPayment;
	private Upload upload;
	private Table fileTable;
	private FtpFileReceiver receiver;
	private FtpSource ftpSource;

	private ItemService itemService;
	private BankAccountService bankAccountService;
	private BeanItemContainer<ContractEventFile> contractEventFileContainer; 
	private BeanItemContainer<Company> bankValueContainer;
	private BeanItemContainer<BankAccount> accountValueContainer;
	private ContractPaymentService contractPaymentService;
	private ContractEventFileService contractEventFileService;
	private TrustReceiptService trustReceiptService;
	private BeanItemContainer<Item> PaymentTermsValueContainer;
	private DecimalFormat decimalFormat = new DecimalFormat("######0.00");//格式化设置  

	public UpdatePayMentWindow(@Autowired ApplicationContext context) {
		super();
		center();
		setCaption(StringConstants.Update_PayMent);
		itemService = context.getBean(ItemService.class);
		bankAccountService = context.getBean(BankAccountService.class);
		contractPaymentService = context.getBean(ContractPaymentService.class);
		trustReceiptService = context.getBean(TrustReceiptService.class);
		contractEventFileService = context.getBean(ContractEventFileService.class);
		receiver = new FtpFileReceiver();
		ftpSource = context.getBean(FtpSource.class, receiver);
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

		//关联的发票信息table及下载按钮
		table = buildTable();
		infoLayout.addComponent(table);
		downloadFile = new Button(StringConstants.downloadFile);
		downloadFile.addStyleName("erp-btn erp-primary");
		infoLayout.addComponent(downloadFile);

		// 附件上传布局
		VerticalLayout fileLayout = buildFileLayout();
		infoLayout.addComponent(fileLayout);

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
	// 附件布局
	private VerticalLayout buildFileLayout() {
		VerticalLayout main = new VerticalLayout();
		main.setSpacing(true);
		
		HorizontalLayout cssLayout = new HorizontalLayout();
		cssLayout.setWidth("700");
		cssLayout.setSpacing(true);
		Label label = new Label(StringConstants.Attachment_upload);
		cssLayout.addComponent(label);
		// 文档上传
		upload = new Upload(null, receiver);
		upload.setStyleName("upload-button");
		cssLayout.addComponent(upload);

		submit = new Button("Upload");
		submit.addStyleName("erp-btn erp-danger erp-btn-xs");
		submit.setWidth("100px");
		cssLayout.addComponent(submit);
        // 附件表格
		fileTable = new Table();
		fileTable.addStyleName("erp-table erp-table-striped");
		fileTable.setPageLength(5);
		fileTable.setWidth("100%");
		// 配置文件列表
		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		fileTable.setContainerDataSource(contractEventFileContainer);
		fileTable.setColumnHeader("fileName", StringConstants.FILE_NAME);
		fileTable.setColumnHeader("attachmentType", StringConstants.Attachment_Type);
		fileTable.setColumnHeader("status", StringConstants.STATUS);
		fileTable.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		fileTable.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);
		fileTable.setColumnHeader("action", StringConstants.ACTION);
		fileTable.addGeneratedColumn("attachmentType", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if(contractEventFile.getAttachmentType()!=null){
					return new Label(contractEventFile.getAttachmentType().getName());
				}else{
					return null;
				}

			}
		});
		fileTable.addGeneratedColumn("status", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if(contractEventFile.getStatus()!=null){
					return new Label(contractEventFile.getStatus().getName());
				}else{
					return null;
				}
			}
		});
		fileTable.addGeneratedColumn("upLoadUser", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if(contractEventFile.getUpLoadUser()!=null){
					return new Label(contractEventFile.getUpLoadUser().getName());
				}else{
					return null;
				}
			}
		});
		fileTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;

				HorizontalLayout btnLayout = new HorizontalLayout();
				// 下载按钮
				Button downloadBtn = new Button();
				downloadBtn.setIcon(FontAwesome.DOWNLOAD);
				downloadBtn.addStyleName("erp-txt-blue");
				String oldname = contractEventFile.getFileName();
				String newName = contractEventFile.getFileLocation();
				FileDownloader fileDownloader = new FileDownloader(new StreamResource(context.getBean(FtpSource.class, newName), oldname));

				fileDownloader.extend(downloadBtn);		

				// 删除按钮
				Button deleteBtn = new Button();
				deleteBtn.setIcon(FontAwesome.TRASH_O);
				deleteBtn.addStyleName("erp-txt-red");
				deleteBtn.addClickListener((e)->{
					UI.getCurrent().addWindow(buildDeleteFile(contractEventFile));
				});
				btnLayout.addComponents(downloadBtn,deleteBtn);
				return btnLayout;
			}
		});

		fileTable.setVisibleColumns("fileName","attachmentType","status","upLoadUser","uploadTime","action");
		main.addComponents(cssLayout, fileTable);
		return main;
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
		GridLayout grid = new GridLayout(6, 2);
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
		ItemGroup PaymentTermsValueGroup = new ItemGroup();
		PaymentTermsValueGroup.setId(ItemConstants.GROUP_REAL_PAYMENT_TERM);
		List<Item> PaymentTermsValueList = itemService.findByItemGroup(PaymentTermsValueGroup);
		PaymentTermsValueContainer = new BeanItemContainer<Item>(Item.class);
		PaymentTermsValueContainer.addAll(PaymentTermsValueList);
		paymentTermsBox.setContainerDataSource(PaymentTermsValueContainer);
		paymentTermsBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		paymentTermsBox.setItemCaptionPropertyId("name");

		daysBox = new ComboBox();
		paymentTermsLayout.addComponent(daysBox);
		daysBox.setWidth("100px");
		daysBox.setVisible(false);
		daysBox.setItemCaptionMode(ItemCaptionMode.EXPLICIT);

		List<Integer> days = new ArrayList<Integer>();
		days.add(new Integer(30));
		days.add(new Integer(45));
		days.add(new Integer(60));
		days.add(new Integer(90));

		for (Integer day : days) {
			daysBox.addItem(day);
			daysBox.setItemCaption(day, day.toString() + "days");
		}

		Label bankLabel = new Label(StringConstants.Bank);
		bankLabel.addStyleName("erp-form-label");
		grid.addComponent(bankLabel, 2, 0);
		BankBox = new ComboBox();
		BankBox.addStyleName("erp-form-control");
		Company PSU = new Company();
		PSU.setId(ItemConstants.COMPANY_PSU);
		List<Company> BankValueList = bankAccountService.findCompanyBank(PSU);
		bankValueContainer = new BeanItemContainer<Company>(Company.class);
		bankValueContainer.addAll(BankValueList);
		BankBox.setContainerDataSource(bankValueContainer);
		BankBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		BankBox.setItemCaptionPropertyId("companyCode");
		grid.addComponent(BankBox, 3, 0);

		Label Amount = new Label(StringConstants.USER_ACCOUNT);
		Amount.addStyleName("erp-form-label");
		grid.addComponent(Amount, 4, 0);
		accountBox = new ComboBox();
		accountBox.addStyleName("erp-form-control");
		grid.addComponent(accountBox, 5, 0);

		Label PaymentDate = new Label(StringConstants.Receive_Date);
		PaymentDate.addStyleName("erp-form-label");
		paymentDateField = new DateField();
		paymentDateField.addStyleName("erp-form-control");
		grid.addComponent(PaymentDate, 0, 1);
		grid.addComponent(paymentDateField, 1, 1);

		trExpriedDateLabel = new Label(StringConstants.TR_Expried_Date);
		trExpriedDateLabel.addStyleName("erp-form-label");
		trExpriedDateLabel.setVisible(false);
		grid.addComponent(trExpriedDateLabel, 2, 1);
		trExpriedDate = new DateField();
		trExpriedDate.addStyleName("erp-form-control");
		trExpriedDate.setVisible(false);
		grid.addComponent(trExpriedDate, 3, 1);

		trMixLabel=new Label(StringConstants.TR_Mix);
		trMixLabel.addStyleName("erp-form-label");
		trMixLabel.setVisible(false);
		grid.addComponent(trMixLabel, 4, 1);
		trMixValue = new TextField();
		trMixValue.addStyleName("erp-form-control");
		trMixValue.setVisible(false);
		grid.addComponent(trMixValue, 5, 1);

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
		submit.addClickListener((e)->{
			upload.submitUpload();
		});
		// 文件上传按钮
		upload.addSucceededListener(new SucceededListener() {			
			@Override
			public void uploadSucceeded(SucceededEvent event) {
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile.setFileName(receiver.getOldName());
				contractEventFile.setFileLocation(receiver.getNewName());
				contractEventFile.setUploadTime(new Date());
				contractEventFile.setEventLinkType("Payment");
				contractEventFile.setUpLoadUser(getCurrentUser());
				contractEventFile.setEventLinkId(contractPayment.getId());
				// 附件类型
				Item itemType= ItemEnum.getInstance().CONTRACTEVENTFILE_TYPE_MT.getItem();
				contractEventFile.setAttachmentType(itemType);
				// 附件状态
				Item itemStatus= ItemEnum.getInstance().CONTRACTEVENTFILE_STATUS_VALID.getItem();
				contractEventFile.setStatus(itemStatus);

				if (!contractEventFile.getFileName().equals("") && contractEventFile.getFileName() != null) {
					ftpSource.uploadFileFtp();
					contractEventFileService.save(contractEventFile);
					// 提示信息
					NotificationUtil.success(StringConstants.UPLOAD_SUCCESS);
					// 刷新附件表格
					initFileTable();
				}
			}
		});

		paymentTermsBox.addValueChangeListener(e -> {
			if (e.getProperty().getValue() != null) {
				Item item = (Item) e.getProperty().getValue();
				if (item.getId().equals(ItemConstants.ITEM_PAYMENT_TERM_TR)) {
					daysBox.setVisible(true);
					trExpriedDateLabel.setVisible(true);
					trExpriedDate.setVisible(true);
					trMixLabel.setVisible(false);
					trMixValue.setVisible(false);
				} else if(item.getId().equals(ItemConstants.ITEM_PAYMENT_TERM_MIX)){
					daysBox.setVisible(true);
					trExpriedDateLabel.setVisible(true);
					trExpriedDate.setVisible(true);
					trMixLabel.setVisible(true);
					trMixValue.setVisible(true);
				}else{
					daysBox.setVisible(false);
					trExpriedDateLabel.setVisible(false);
					trExpriedDate.setVisible(false);
					trMixLabel.setVisible(false);
					trMixValue.setVisible(false);
				}
			}else{
				daysBox.setVisible(false);
				trExpriedDateLabel.setVisible(false);
				trExpriedDate.setVisible(false);
				trMixLabel.setVisible(false);
				trMixValue.setVisible(false);
			}
			updateAccountBox();
		});

		paymentDateField.addValueChangeListener(e -> {
			if (e.getProperty().getValue() != null && daysBox.getValue() != null) {
				int day = (int) daysBox.getValue();
				Calendar c = Calendar.getInstance();
				c.setTime(paymentDateField.getValue());
				c.set(Calendar.DAY_OF_YEAR, c.get(Calendar.DAY_OF_YEAR) + day);
				trExpriedDate.setValue(c.getTime());
			}
		});

		daysBox.addValueChangeListener(e -> {
			if (paymentDateField.getValue() != null && daysBox.getValue() != null) {
				int day = (int) daysBox.getValue();
				Calendar c = Calendar.getInstance();
				c.setTime(paymentDateField.getValue());
				c.set(Calendar.DAY_OF_YEAR, c.get(Calendar.DAY_OF_YEAR) + day);
				trExpriedDate.setValue(c.getTime());
			}
		});

		submitBtn.addClickListener(e -> {

			if (paymentTermsBox.getValue() == null) {
				NotificationUtil.error("PaymentTerms can not be null");
				return;
			}

			contractPayment = getContractPayment();
			contractPayment.setPaymentTerm((Item) paymentTermsBox.getValue());
			contractPayment.setPaymentDate(paymentDateField.getValue());
			contractPayment.setUpdateBy(getCurrentUser());
			contractPayment.setUpdateTime(new Date());
			Item status = itemService.findById(ItemConstants.ITEM_PAYMENT_COMPLETED);
			contractPayment.setPaymentStatus(status);
			contractPayment.setBankAccount((BankAccount) accountBox.getValue());
			contractPaymentService.save(contractPayment);

			//payment term选择tr时
			if (contractPayment.getPaymentTerm().getId().equals(ItemConstants.ITEM_PAYMENT_TERM_TR)) {
				TrustReceipt trustReceipt = new TrustReceipt();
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
				trustReceipt.setAmount(contractPayment.getAmount());
				trustReceipt.setLetterOfCredit(contractPayment.getLc());
				trustReceipt.setContractPayment(contractPayment);
				trustReceiptService.save(trustReceipt);
			}
			//payment term选择mix时,trMix值不能小于0且不能大于界面上的amount
			if(contractPayment.getPaymentTerm().getId().equals(ItemConstants.ITEM_PAYMENT_TERM_MIX)){
				//判断trMix值
				if(!trMixCompare())		
					return;
				TrustReceipt trustReceipt = new TrustReceipt();
				trustReceipt.setBankAccount((BankAccount) accountBox.getValue());
				trustReceipt.setExpireDate(trExpriedDate.getValue());
				trustReceipt.setCreateUser(getCurrentUser());
				trustReceipt.setCreateDate(new Date());
				Item trStatus = itemService.findById(165);
				trustReceipt.setStatus(trStatus);
				trustReceipt.setAmount(new BigDecimal(trMixValue.getValue()));
				trustReceipt.setLetterOfCredit(contractPayment.getLc());				
				trustReceipt.setContractPayment(contractPayment);
				trustReceiptService.save(trustReceipt);
			}

			submitAfter();
		});

		BankBox.addValueChangeListener(e -> {
			updateAccountBox();
		});
	}

	private void updateAccountBox(){
		Company PSU = new Company();
		PSU.setId(ItemConstants.COMPANY_PSU);
		Item accountType = new Item();
		Item ptSel = (Item)paymentTermsBox.getValue();
		//accountType item
		Item atItem = new Item();
		if(ptSel.getId() == ItemEnum.getInstance().PAYMENT_TERM_TR.getId()){
			atItem = ItemEnum.getInstance().ACCOUNT_TYPE_TR.getItem();
		}

		if(ptSel.getId() == ItemEnum.getInstance().PAYMENT_TERM_TT.getId()){
			atItem = ItemEnum.getInstance().ACCOUNT_TYPE_CURRENT.getItem();
		}

		List<BankAccount> accountValueList = new ArrayList<BankAccount>();

		// if the payment term is mixed then have to choose account manually. However, the mix payment term is not properly designed.
		if(ptSel.getId() == ItemEnum.getInstance().PAYMENT_TERM_MIX.getId()){
			accountValueList = bankAccountService.findByCompanyAndBank(PSU,(Company) BankBox.getValue());
		}else{
			accountValueList = bankAccountService.findByCompanyAndBankAndAccountType(PSU,(Company) BankBox.getValue(),atItem);
		}
		accountValueContainer = new BeanItemContainer<BankAccount>(BankAccount.class);
		accountValueContainer.addAll(accountValueList);
		accountBox.setEnabled(true);
		accountBox.setContainerDataSource(accountValueContainer);
		accountBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		accountBox.setItemCaptionPropertyId("accountNo");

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

	private void initFileTable() {
		List<ContractEventFile> contractEventFileList = contractEventFileService.findByEventLinkTypeAndEventLinkId("Payment", contractPayment.getId());
		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileList);
	}
	public MessageBox buildDeleteFile(ContractEventFile contractEventFile){
		MessageBox box = new MessageBox();
		box.setBtnDeleteIcon();
		box.setInfo("Are you sure you want to delete this file ？");
		box.setYesBtnEvent(e ->{// 删除
			box.close();
			ftpSource.deleteFileFtp(contractEventFile.getFileLocation());
			contractEventFileService.delete(contractEventFile);
			// 刷新
			initFileTable();
			NotificationUtil.error("Delete successfully !");
		});
		box.setNoBtnEvent(e ->{
			box.close();
		});
		return box;

	}
	private void download(ContractPayment contractPayment) {
		/*		// 模版
		ContractPaymentTemplate template = (ContractPaymentTemplate) context.getBean(ContractPaymentWordTemplate.class);
		template.initData(contractPayment, StringConstants.ContractPaymentWordTemplateName);
		// 下载源
		StreamResource contractPaymentResource = new StreamResource(template, contractPayment.getPaymentRef() + "付款联系单.docx");
		FileDownloader downloader = new FileDownloader(contractPaymentResource);
		downloader.extend(downloadFile);
		 */	
		StreamSourceAsWordTemplate wordTemplate = context.getBean(StreamSourceAsWordTemplate.class);
		PaymentContact paymentContact = context.getBean(PaymentContact.class);

		// 根据合同数据以及模板文件，进行初始化
		wordTemplate.initData(paymentContact.getConfig(contractPayment), StringConstants.ContractPaymentWordTemplateName);
		DownloaderUtil confirmationReceiptDownloader = 
				new DownloaderUtil(wordTemplate, contractPayment.getPaymentRef() + "付款联系单.docx");
		confirmationReceiptDownloader.extend(downloadFile);
	}

	// 初始化信(上方显示基本信息，下面显示要修改的信息)
	public void initData(ContractPayment contractPayment) {
		this.contractPayment = contractPaymentService.findById(contractPayment.getId());
		download(contractPayment);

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
		if (contractPayment.getPaymentTerm() != null)
			PaymentTermsValue.setValue(contractPayment.getPaymentTerm().getName());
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

		paymentTermsBox.setValue(contractPayment.getPaymentTerm());
		if (contractPayment.getBankAccount() != null) {
			accountBox.setValue(contractPayment.getBankAccount().getAccountNo());
			BankBox.setValue(contractPayment.getBankAccount().getBank());
		}
		// account的下拉值由bank决定
		accountBox.setValue(contractPayment.getBankAccount());
		paymentDateField.setValue(contractPayment.getPaymentDate());
		if (contractPayment.getPaymentTerm() != null && contractPayment.getPaymentTerm().getId().equals(169)) {
			trExpriedDateLabel.setVisible(true);
			trExpriedDate.setVisible(true);
		}
		// 初始化文件表格
		initFileTable();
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
		PayMentView view = (PayMentView) UI.getCurrent().getNavigator().getCurrentView();
		view.refresh();
	}

}
