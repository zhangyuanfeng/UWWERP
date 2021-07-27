package com.bpt.ui.view.physical.Contract.Payment;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Vector;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.TaskService;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.ArrivalNotice;
import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.User;
import com.bpt.service.ActivityControlService;
import com.bpt.service.ArrivalNoticeService;
import com.bpt.service.BankAccountService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.FtpService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.service.UserService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.util.FileUtil;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.Upload;
import com.vaadin.v7.ui.Upload.SucceededEvent;
import com.vaadin.v7.ui.Upload.SucceededListener;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
public class AddContractPaymentWindow extends Window implements PaymentSelect {

	private TextField PaymentRefValue;
	private ErpComboBox CounterpartyValue;
	private ComboBox OperationUserValue;
	private TextField AmountValue;
	private ComboBox CurrencyValue;
	private ComboBox PaymentTermsValue;
	private ComboBox LCValue;
	private Label StatusValue;
	private DateField estimatePaymentDateValue;
	private TextField detailValue;
	private ComboBox payRoleBox;
	private Upload upload;
	private Button save;
	private Button submit;
	private Button resubmit;
	private ConfirmButton cancel;

	private ItemService itemService;

	private CompanyService companyService;

	private UserService userService;

	private ContractInvoiceService contractInvoiceService;
	private ContractCostService contractCostService;

	private LCResourceService lcResourceService;

	private ContractPaymentService contractPaymentService;

	private BankAccountService bankAccountService;

	private ContractPaymentDetailService contractPaymentDetailService;

	private ContractShipmentEventService contractShipmentEventService;

	private ContractEventFileService contractEventFileService;

	private ContractInvoiceDetailService contractInvoiceDetailService;
	
	private ArrivalNoticeService arrivalNoticeService;

	private ContractService contractService;

	private Label requestDateValue;

	private Table table;
	private Table attachmentTable;

	private Contract contract;

	private ContractPayment contractPayment;

	private BeanItemContainer<ContractPaymentDetail> contractInvoiceContainer;

	private BeanItemContainer<ContractEventFile> paymentEventFileContainer;

	private BeanItemContainer<Letterofcredit> lcValueContainer;

	private List<ContractPaymentDetail> PaymentDetailList;

	private BeanItemContainer<Item> itemContainer;
	@Autowired
	private FtpService ftpService;

	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	private Map<ContractEventFile, byte[]> contractEventFileMap = new HashMap<>();
	private int j = 1;
	private PaymentRefresh paymentRefresh;

	@Autowired
	private RepositoryService repositoryService;

	@Autowired
	private FormService formService;

	@Autowired
	private TaskService taskService;
	@Autowired
	private ActivityControlService activityControlService;

	private List<Letterofcredit> lcValueList = new Vector();

	public AddContractPaymentWindow(@Autowired ApplicationContext context, PaymentRefresh paymentRefresh) {
		super(); // Set window caption
		center();
		this.paymentRefresh = paymentRefresh;
		itemService = context.getBean(ItemService.class);
		ftpService = context.getBean(FtpService.class);
		companyService = context.getBean(CompanyService.class);
		activityControlService = context.getBean(ActivityControlService.class);
		userService = context.getBean(UserService.class);

		contractInvoiceService = context.getBean(ContractInvoiceService.class);
		contractCostService = context.getBean(ContractCostService.class);

		contractPaymentService = context.getBean(ContractPaymentService.class);

		bankAccountService = context.getBean(BankAccountService.class);

		lcResourceService = context.getBean(LCResourceService.class);
		contractInvoiceDetailService = context.getBean(ContractInvoiceDetailService.class);
		contractPaymentDetailService = context.getBean(ContractPaymentDetailService.class);

		repositoryService = context.getBean(RepositoryService.class);

		formService = context.getBean(FormService.class);

		taskService = context.getBean(TaskService.class);

		contractService = context.getBean(ContractService.class);
		
		arrivalNoticeService = context.getBean(ArrivalNoticeService.class);
		
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		contractEventFileService = context.getBean(ContractEventFileService.class);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		mainLayout.setHeight("680");
		// mainLayout.setMargin(true);

		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 6);
		gridLayout.addStyleName("erp-form");
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		save = new Button(StringConstants.Save_Draft);
		save.addStyleName("erp-btn erp-primary erp-mr-5");
		submit = new Button("Submit Payment");
		submit.addStyleName("erp-btn erp-dark erp-mr-5");

		resubmit = new Button(StringConstants.Submit_Payment);
		resubmit.addStyleName("erp-btn erp-dark erp-mr-5");

		cancel = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
		cancel.addStyleName("erp-btn erp-secondary");

		Label PaymentRef = new Label(StringConstants.Payment_Ref);
		gridLayout.addComponent(PaymentRef, 0, 0);

		PaymentRefValue = new TextField();
		gridLayout.addComponent(PaymentRefValue, 1, 0);
		PaymentRefValue.setEnabled(false);
		/*
		 * PaymentRefValue.setRequired(true);
		 * PaymentRefValue.setRequiredError("Payment Ref can not be null");
		 * PaymentRefValue .addValidator(new
		 * StringLengthValidator("The Payment Ref must be 1-50 characters.", 1, 50,
		 * false)); PaymentRefValue.setImmediate(true);
		 * 
		 * PaymentRefValue.addValueChangeListener(e1 -> { try {
		 * PaymentRefValue.validate(); save.setEnabled(true); submit.setEnabled(true); }
		 * catch (InvalidValueException e2) { NotificationUtil.show(e2.getMessage());
		 * PaymentRefValue.setValidationVisible(true); save.setEnabled(false);
		 * submit.setEnabled(true); } });
		 */
		Label CounterParty = new Label(StringConstants.COUNTER_PARTY);
		gridLayout.addComponent(CounterParty, 2, 0);

		CounterpartyValue = new ErpComboBox();
		List<Company> CounterpartyValueList = companyService.findActiveExcludeChinese();
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		CounterpartyValue.setContainerDataSource(CounterpartyValueContainer);
		gridLayout.addComponent(CounterpartyValue, 3, 0);

		Label Requestor = new Label(StringConstants.Requestor);
		gridLayout.addComponent(Requestor, 4, 0);
		OperationUserValue = new ComboBox();
		List<User> OperationUserValueList = userService.findAll();
		BeanItemContainer<User> OperationUserValueContainer = new BeanItemContainer<User>(User.class);
		OperationUserValueContainer.addAll(OperationUserValueList);
		OperationUserValue.setContainerDataSource(OperationUserValueContainer);
		OperationUserValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		OperationUserValue.setItemCaptionPropertyId("userid");
		gridLayout.addComponent(OperationUserValue, 5, 0);

		Label Amount = new Label(StringConstants.AMOUNT);
		gridLayout.addComponent(Amount, 0, 1);
		AmountValue = new TextField();
		AmountValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Amount is a BigDecimal and has 1-3 decimal places."));
		AmountValue.setEnabled(false);
		gridLayout.addComponent(AmountValue, 1, 1);

		AmountValue.addValueChangeListener(e1 -> {
			try {
				String str = AmountValue.getValue();
				String newStr = AmountValue.getValue().trim().replaceAll(",", "");

				if (!str.equals(newStr)) {
					AmountValue.setValue(newStr);
					return;
				}
				AmountValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException e2) {
				NotificationUtil.show(e2.getMessage());
				AmountValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(true);
			}
		});

		Label Currency = new Label(StringConstants.Currency);
		gridLayout.addComponent(Currency, 2, 1);
		CurrencyValue = new ComboBox();
		CurrencyValue.setRequired(true);

		CurrencyValue.setRequiredError("Currency can not be null.");
		ItemGroup currencyValueGroup = new ItemGroup();
		currencyValueGroup.setId(ItemConstants.GROUP_CURRENCY_TYPE);
		List<Item> currencyValueList = itemService.findByItemGroup(currencyValueGroup);
		BeanItemContainer<Item> currencyValueContainer = new BeanItemContainer<Item>(Item.class);
		currencyValueContainer.addAll(currencyValueList);
		CurrencyValue.setContainerDataSource(currencyValueContainer);
		CurrencyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		CurrencyValue.setEnabled(false);
		CurrencyValue.setItemCaptionPropertyId("name");
		CurrencyValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(CurrencyValue, 3, 1);

		Label PaymentTerms = new Label(StringConstants.Payment_Terms);
		// PaymentTerms.setVisible(false);
		PaymentTermsValue = new ComboBox();
		// PaymentTermsValue.setVisible(false);
		ItemGroup PaymentTermsValueGroup = new ItemGroup();
		PaymentTermsValueGroup.setId(ItemConstants.GROUP_PAYMENT_TERM);
		List<Item> PaymentTermsValueList = itemService.findByItemGroup(PaymentTermsValueGroup);
		BeanItemContainer<Item> PaymentTermsValueContainer = new BeanItemContainer<Item>(Item.class);
		PaymentTermsValueContainer.addAll(PaymentTermsValueList);
		PaymentTermsValue.setContainerDataSource(PaymentTermsValueContainer);
		PaymentTermsValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		PaymentTermsValue.setItemCaptionPropertyId("name");
		PaymentTermsValue.setNullSelectionAllowed(false);
		PaymentTermsValue.setRequired(true);
		PaymentTermsValue.setRequiredError("Payment Term can not be null");
		gridLayout.addComponent(PaymentTerms, 4, 1);
		gridLayout.addComponent(PaymentTermsValue, 5, 1);

		PaymentTermsValue.addValueChangeListener(e -> {
			Item paymentTerm = (Item) PaymentTermsValue.getValue();
			if (paymentTerm.getId() != ItemConstants.ITEM_PAYMENT_TT && LCValue.getValue() == null) {
				if (lcValueList.size() > 0)
					LCValue.select(lcValueList.get(0));
			}
		});

		Label estimatePaymentDate = new Label(StringConstants.Payment_Due_Date);
		estimatePaymentDateValue = new DateField();
		estimatePaymentDateValue.setDateFormat("yyyy-MM-dd");
		gridLayout.addComponent(estimatePaymentDate, 0, 2);
		gridLayout.addComponent(estimatePaymentDateValue, 1, 2);

		new Label(StringConstants.Request_Date);
		requestDateValue = new Label();

		// gridLayout.addComponent(RequestDate, 2, 2);
		// gridLayout.addComponent(requestDateValue, 3, 2);

		Label Status = new Label(StringConstants.STATUS);
		gridLayout.addComponent(Status, 4, 2);
		StatusValue = new Label();
		gridLayout.addComponent(StatusValue, 5, 2);

		Label LCNo = new Label(StringConstants.LC_No);
		LCValue = new ComboBox();
		lcValueContainer = new BeanItemContainer<>(Letterofcredit.class);
		LCValue.setContainerDataSource(lcValueContainer);
		LCValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		LCValue.setItemCaptionPropertyId("lcReference");
		gridLayout.addComponent(LCNo, 0, 3);
		gridLayout.addComponent(LCValue, 1, 3);

		Label detail = new Label(StringConstants.Detail);
		gridLayout.addComponent(detail, 2, 3);
		gridLayout.setComponentAlignment(detail, Alignment.MIDDLE_CENTER);
		detailValue = new TextField();
		detailValue.addValidator(new StringLengthValidator("The Detail must be 0-500 characters.", 0, 500, true));
		gridLayout.addComponent(detailValue, 3, 3);

		Label payRole = new Label(StringConstants.Payment_Role);
		gridLayout.addComponent(payRole, 4, 3);
		payRoleBox = new ComboBox();
		payRoleBox.setEnabled(false);
		payRoleBox.setRequired(true);
		payRoleBox.setRequiredError("Payment Role can not be null");
		List<Item> payRoleList = itemService.findByGroup(ItemConstants.Group_DN_Type);
		itemContainer = new BeanItemContainer<Item>(Item.class);
		payRoleBox.setContainerDataSource(itemContainer);
		payRoleBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		payRoleBox.setItemCaptionPropertyId("name");
		itemContainer.addAll(payRoleList);
		payRoleBox.setNullSelectionItemId("");
		gridLayout.addComponent(payRoleBox, 5, 3);
		// ZCX payRoleBox的值改变事件
		payRoleBox.addValueChangeListener(e -> {
			// // 获取当前paymentRole的值付给当前对象
			// Item pay= (Item) payRoleBox.getValue();
			// contractPayment.setPayRole(pay);
			// // 重新结算费用
			// calculateAmount();
			if (payRoleBox.getValue() != null) {
				Item payRoleTmp = (Item) payRoleBox.getValue();
				if (payRoleTmp.getId().intValue() == ItemConstants.ITEM_PAYMENT_ROLE_DEBET) {
					NotificationUtil.error("AR payment 由财务到款后，在confirm payment 连接invoice.");
					return;
				}
			}
		});

		Label invoiceDetail = new Label(StringConstants.Invoice_Detail);
		gridLayout.addComponent(invoiceDetail, 0, 5);

		Button Add = new Button(StringConstants.ADD_INVOICE);
		Add.addStyleName("erp-btn erp-primary");
		gridLayout.addComponent(Add, 3, 5);

		Add.addClickListener(e -> {
			// if(payRoleBox.getValue()==null){
			// NotificationUtil.error("Please select Payment Role");
			// return;
			// }
			AddContractPaymentDetailWindow addContractPaymentDetailWindow = context
					.getBean(AddContractPaymentDetailWindow.class, AddContractPaymentWindow.this);
			Company company = null;
			if (CounterpartyValue.getValue() != null)
				company = (Company) CounterpartyValue.getValue();

			Item currency = null;
			if (CurrencyValue.getValue() != null)
				currency = (Item) CurrencyValue.getValue();

			addContractPaymentDetailWindow.initData(contract, PaymentDetailList, company, currency);
			addContractPaymentDetailWindow.setWidth("800px");
			UI.getCurrent().addWindow(addContractPaymentDetailWindow);
		});

		mainLayout.addComponents(gridLayout);

		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setColumnHeader("invoiceId", StringConstants.Invoice_ID);
		table.setColumnHeader("invoiceRef", StringConstants.Invoice_Ref);
		table.setColumnHeader("invoiceType", StringConstants.Invoice_Type);
		table.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("invoiceDetail", StringConstants.Payment_Role);
		table.setColumnHeader("invoiceStatus", StringConstants.INVOICE_STATUS);
		table.setColumnHeader("amount", StringConstants.Total_Amount);
		table.setColumnHeader("balAmount", StringConstants.Bal_Amount);
		table.setColumnHeader("payAmount", StringConstants.Pay_Amount);
		table.setColumnHeader("currency", StringConstants.Currency);
		table.setColumnHeader("oblStatus", StringConstants.OBL_STATUS);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.setPageLength(3);

		table.addContainerProperty("invoiceId", Label.class, null);
		table.addContainerProperty("invoiceRef", Label.class, null);
		table.addContainerProperty("invoiceType", Label.class, null);
		table.addContainerProperty("counterParty", Label.class, null);
		table.addContainerProperty("invoiceDetail", Label.class, null);
		table.addContainerProperty("invoiceStatus", Label.class, null);
		table.addContainerProperty("balAmount", Label.class, null);
		table.addContainerProperty("amount", Label.class, null);
		table.addContainerProperty("payAmount", TextField.class, null);
		table.addContainerProperty("currency", Label.class, null);
		table.addContainerProperty("invoiceId", Label.class, null);
		table.addContainerProperty("oblStatus", Label.class, null);
		table.addContainerProperty("action", Button.class, null);
		table.setWidth("90%");
		table.setVisibleColumns("invoiceId","invoiceRef", "invoiceType", "counterParty", "invoiceDetail","invoiceStatus", "amount",
				"balAmount", "payAmount", "currency", "oblStatus", "action");
		mainLayout.addComponent(table);
		/**
		 * zcx 新增Payment时的文件上传功能
		 */
		// 附件上传主布局
		VerticalLayout attachmentLayout = new VerticalLayout();
		attachmentLayout.setSpacing(true);

		Label name = new Label(StringConstants.Attachment_upload);

		FtpFileReceiver receiver = new FtpFileReceiver();

		upload = new Upload(null, receiver);
		upload.addStyleName("erp-primary");

		/**
		 * 文件表格展示
		 */
		attachmentTable = new Table();
		attachmentTable.addStyleName("erp-table erp-table-striped");
		attachmentTable.setWidth("100%");
		attachmentTable.setPageLength(3);

		// 配置文件列表
		paymentEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		attachmentTable.setContainerDataSource(paymentEventFileContainer);
		attachmentTable.setColumnHeader("fileName", StringConstants.FILE_NAME);
		attachmentTable.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		attachmentTable.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);
		attachmentTable.setColumnHeader("action", StringConstants.ACTION);

		// 文件列表
		attachmentTable.addGeneratedColumn("upLoadUser", new ColumnGenerator() {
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
		attachmentTable.addGeneratedColumn("uploadTime", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if (contractEventFile.getUploadTime() == null)
					return null;
				else
					return new Label(sdf.format(contractEventFile.getUploadTime()));
			}
		});
		attachmentTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				// Download Button
				Button downloadButton = new Button(FontAwesome.DOWNLOAD);
				String oldname = contractEventFile.getFileName();
				String newName = contractEventFile.getFileLocation();

				FileDownloader fileDownloader = null;
				// 考虑到暂时可能还没有保存到FTP以及数据库中，所以先判断
				if (contractEventFile.getId() == null) { // 未存到FTP及数据库
					fileDownloader = new FileDownloader(new StreamResource(new StreamResource.StreamSource() {
						@Override
						public InputStream getStream() {
							return new ByteArrayInputStream(contractEventFileMap.get(contractEventFile));
						}
					}, oldname));
				} else { // 未存到FTP及数据库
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
					fileDownloader = new FileDownloader(new StreamResource(streamSource, oldname));
				}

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

		attachmentTable.setVisibleColumns("fileName", "upLoadUser", "uploadTime", "action");

		attachmentLayout.addComponents(name, upload, attachmentTable);

		// 点击上传

		upload.addSucceededListener(new SucceededListener() {
			@Override
			public void uploadSucceeded(SucceededEvent event) {
				// create object
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile.setFileName(receiver.getOldName());
				contractEventFile.setFileLocation(receiver.getNewName());
				contractEventFile.setUploadTime(new Date());
				contractEventFile.setEventLinkType("Payment");
				contractEventFile.setUpLoadUser(getCurrentUser());
				// 添加到set中
				contractEventFileList.add(contractEventFile);
				// 添加到Map中
				contractEventFileMap.put(contractEventFile, receiver.getFos().toByteArray());

				paymentEventFileContainer.removeAllItems();
				paymentEventFileContainer.addAll(contractEventFileList);
			}
		});

		mainLayout.addComponent(attachmentLayout);

		// 提交
		HorizontalLayout ActionLayout = new HorizontalLayout();
		ActionLayout.addStyleName("erp-pb-20");
		mainLayout.addComponent(ActionLayout);
		mainLayout.setComponentAlignment(ActionLayout, Alignment.MIDDLE_CENTER);

		save.addClickListener(e -> {
			save.setEnabled(false);

			try {
				CurrencyValue.validate();
				payRoleBox.validate();
				PaymentTermsValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				CurrencyValue.setValidationVisible(true);
				payRoleBox.setValidationVisible(true);
				PaymentTermsValue.setValidationVisible(true);
				save.setEnabled(true);

				return;
			}

			// 验证是否选择同一Company
			List<ContractPaymentDetail> contractPaymentDetails = checkDetailTable();

			for (ContractPaymentDetail contractPaymentDetail : contractPaymentDetails) {
				BigDecimal payment = contractPaymentDetailService
						.findTotalAmountByContractInvoice(contractPaymentDetail.getContractInvoice());
				BigDecimal bal = contractPaymentDetail.getContractInvoice().getAmount();
				if (payment != null) {
					bal = bal.subtract(payment);
				}

				if (contractPaymentDetail.getAmount().subtract(bal).compareTo(new BigDecimal("0.01")) > 0) {
					NotificationUtil.show("Pay Amount can not exceed Bal. Amount.");
					submit.setEnabled(true);
					return;
				}
			}

			if (contractPayment == null) {
				contractPayment = new ContractPayment();
				contractPayment.setRequestPaymentDate(new Date());
			}

			// 2017-02-14 BE-33
			if (contractPayment.getId() == null) {
				contractPayment.setCreateBy(getCurrentUser());
				contractPayment.setCreateTime(new Date());
			}

			contractPayment.setUpdateBy(getCurrentUser());
			contractPayment.setUpdateTime(new Date());

			if (contractPayment.getId() == null) {
				contractPayment.setPaymentRef(contractPaymentService.findPaymentRef());
			} else {
				contractPayment.setPaymentRef(PaymentRefValue.getValue());
			}

			if (CounterpartyValue.getValue() == null)
				contractPayment.setCounterparty(null);
			else
				contractPayment.setCounterparty((Company) CounterpartyValue.getValue());

			if (OperationUserValue.getValue() == null)
				contractPayment.setRequester(null);
			else
				contractPayment.setRequester((User) OperationUserValue.getValue());

			contractPayment.setAmount(
					new BigDecimal(StringUtils.isTrimEmpty(AmountValue.getValue()) ? "0" : AmountValue.getValue()));

			if (CurrencyValue.getValue() == null) {
				NotificationUtil.error("Currency Role can not be null.");
				return;
			} else {
				contractPayment.setCurrency((Item) CurrencyValue.getValue());
			}

			if (PaymentTermsValue.getValue() == null)
				contractPayment.setPaymentTerm(null);
			else
				contractPayment.setPaymentTerm((Item) PaymentTermsValue.getValue());

			if (LCValue.getValue() == null)
				contractPayment.setLc(null);
			else
				contractPayment.setLc((Letterofcredit) LCValue.getValue());

			contractPayment.setPaymentDueDate(estimatePaymentDateValue.getValue());

			contractPayment.setDetail(detailValue.getValue());

			if (payRoleBox.getValue() == null) {
				NotificationUtil.error("Payment Role can not be null.");
				return;
			} else {
				contractPayment.setPayRole((Item) payRoleBox.getValue());
				if (contractPayment.getPayRole().getId().intValue() == ItemConstants.ITEM_PAYMENT_ROLE_DEBET) {
					NotificationUtil.error("AR payment 由财务到款后，在confirm payment 连接invoice.");
					return;
				}
			}
			Item paymentStatus = new Item();
			paymentStatus.setId(ItemConstants.ITEM_PAYMENT_DRAFT);
			contractPayment.setPaymentStatus(paymentStatus);
			// 1.保存付款
			contractPayment = contractPaymentService.save(contractPayment);

			// Detail集赋予contractPayment
			for (ContractPaymentDetail tmp : contractPaymentDetails) {
				tmp.setPaymentId(contractPayment.getId());
			}

			// 批量新增Details
			contractPaymentDetailService.save(contractPaymentDetails);
			// 2.保存Event
			Item item = itemService.findById(ItemConstants.ITEM_PAYMENT);
			ContractShipmentEvent contractShipmentEvent = new ContractShipmentEvent();
			contractShipmentEvent.setEventId(item);
			contractShipmentEvent.setEventName("Payment Create");
			contractShipmentEvent.setEventTime(new Date());
			contractShipmentEventService.save(contractShipmentEvent);

			// 3.保存付款及Event之后保存附件
			for (ContractEventFile contractEventFile : contractEventFileList) {
				contractEventFile.setEventLinkId(contractPayment.getId());
				contractEventFile.setContractShipmentEvent(contractShipmentEvent);

				byte[] contractMap = contractEventFileMap.get(contractEventFile);

				if (contractMap != null) {
					// 上传到FTP
					try {
						ftpService.storeFile("EventFile", contractEventFile.getFileLocation(),
								new ByteArrayInputStream(contractMap));
						contractEventFileService.save(contractEventFile);
					} catch (Exception e2) {
						NotificationUtil.error(e2.getMessage());
					}

				}else{
					contractEventFileService.save(contractEventFile);
				}
			}
			commitAfter();
		});

		submit.addClickListener(e -> {
			submit.setEnabled(false);

			try {
				CurrencyValue.validate();
				payRoleBox.validate();
				PaymentTermsValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				CurrencyValue.setValidationVisible(true);
				payRoleBox.setValidationVisible(true);
				PaymentTermsValue.setValidationVisible(true);
				save.setEnabled(true);

				return;
			}

			// 验证是否选择同一Company
			List<ContractPaymentDetail> contractPaymentDetails = checkDetailTable();

			if (contractPaymentDetails.size() == 0) {
				NotificationUtil.error("Invoice Detail can not be null.");
				submit.setEnabled(true);
				return;
			}
			if (CurrencyValue.getValue() == null) {
				NotificationUtil.error("Currency Role can not be null.");
				return;
			} else {
				contractPayment.setCurrency((Item) CurrencyValue.getValue());
			}
			if (payRoleBox.getValue() == null) {
				NotificationUtil.error("Payment Role can not be null.");
				return;
			} else {
				contractPayment.setPayRole((Item) payRoleBox.getValue());

				if (contractPayment.getPayRole().getId().intValue() == ItemConstants.ITEM_PAYMENT_ROLE_DEBET) {
					NotificationUtil.error("AR payment 由财务到款后，在confirm payment 连接invoice.");
					return;
				}
			}
			
			if(((Item)PaymentTermsValue.getValue()).getId().intValue()==ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_TT.getId()) {
				if(estimatePaymentDateValue.getValue()==null) {
					NotificationUtil.error("Payment Due Date cannot be null during TT payment.");
					return;
				}
			}else if(((Item)PaymentTermsValue.getValue()).getId().intValue()==ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_LC.getId() &&
					LCValue.getValue() == null) {
				NotificationUtil.error("LC No cannot be null during LC payment.");
				return;
			}
			
			for (ContractPaymentDetail contractPaymentDetail : contractPaymentDetails) {
				if (contractPaymentDetail.getAmount().compareTo(new BigDecimal("0")) == 0) {
					NotificationUtil.error("Pay Amount can not be null.");
					submit.setEnabled(true);
					return;
				}
				
				if(contractPaymentDetail.getContractInvoice().getInvoiceStatusId().getId().intValue()!= ItemConstants.ITEM_INVOICE_COMPLETED){
					NotificationUtil.error("All Inovice must completed before payment");
					submit.setEnabled(true);
					return;
				}

				BigDecimal payment = contractPaymentDetailService
						.findTotalAmountByContractInvoice(contractPaymentDetail.getContractInvoice());
				BigDecimal bal = contractPaymentDetail.getContractInvoice().getAmount();
				if (payment != null) {
					bal = bal.subtract(payment);
				}

				if (contractPaymentDetail.getAmount().subtract(bal).compareTo(new BigDecimal("0.01"))>0) {
					NotificationUtil.show("Pay Amount can not exceed Bal. Amount.");
					submit.setEnabled(true);
					return;
				}
			}

			if (contractPayment == null) {
				contractPayment = new ContractPayment();
				contractPayment.setRequestPaymentDate(new Date());
			}

			// 2017-02-14 BE-33
			if (contractPayment.getId() == null) {
				contractPayment.setCreateBy(getCurrentUser());
				contractPayment.setCreateTime(new Date());
			}

			contractPayment.setUpdateBy(getCurrentUser());
			contractPayment.setUpdateTime(new Date());

			// contractPayment.setPaymentRef(PaymentRefValue.getValue());
			if (contractPayment.getId() == null) {
				contractPayment.setPaymentRef(contractPaymentService.findPaymentRef());
			} else {
				contractPayment.setPaymentRef(PaymentRefValue.getValue());
			}

			if (CounterpartyValue.getValue() == null)
				contractPayment.setCounterparty(null);
			else
				contractPayment.setCounterparty((Company) CounterpartyValue.getValue());

			if (OperationUserValue.getValue() == null)
				contractPayment.setRequester(null);
			else
				contractPayment.setRequester((User) OperationUserValue.getValue());

			contractPayment.setAmount(
					new BigDecimal(StringUtils.isTrimEmpty(AmountValue.getValue()) ? "0" : AmountValue.getValue()));

			contractPayment.setCurrency((Item) CurrencyValue.getValue());

			if (PaymentTermsValue.getValue() == null)
				contractPayment.setPaymentTerm(null);
			else
				contractPayment.setPaymentTerm((Item) PaymentTermsValue.getValue());

			if (LCValue.getValue() == null)
				contractPayment.setLc(null);
			else
				contractPayment.setLc((Letterofcredit) LCValue.getValue());

			contractPayment.setPaymentDueDate(estimatePaymentDateValue.getValue());

			if (payRoleBox.getValue() == null)
				contractPayment.setPayRole(null);
			else
				contractPayment.setPayRole((Item) payRoleBox.getValue());

			contractPayment.setDetail(detailValue.getValue());

			Item paymentStatus = new Item();
			paymentStatus.setId(ItemConstants.ITEM_PAYMENT_REQUEST);
			contractPayment.setPaymentStatus(paymentStatus);
			// 1.保存付款
			contractPayment = contractPaymentService.save(contractPayment);

			// Detail集赋予contractPayment
			for (ContractPaymentDetail tmp : contractPaymentDetails) {
				tmp.setPaymentId(contractPayment.getId());
				
				//对于LC Payment,如果paymentDueDate与发票的不一致，用paymentDueDate更换发票的日期
				if(contractPayment.getPaymentTerm().getId().intValue() == ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_LC.getId() && contractPayment.getPaymentDueDate()!=null) {
					if(tmp.getContractInvoice().getPaymentDueDate()==null || contractPayment.getPaymentDueDate().compareTo(tmp.getContractInvoice().getPaymentDueDate())!= 0) {
						ContractInvoice invoice = tmp.getContractInvoice();
						invoice.setPaymentDueDate(contractPayment.getPaymentDueDate());
						contractInvoiceService.save(invoice);
					}
				}
			}

			// 批量新增Details
			contractPaymentDetailService.save(contractPaymentDetails);

			// 2.保存Event
			Item item = itemService.findById(ItemConstants.ITEM_PAYMENT);
			ContractShipmentEvent contractShipmentEvent = new ContractShipmentEvent();
			contractShipmentEvent.setContract(contract);
			contractShipmentEvent.setEventId(item);
			contractShipmentEvent.setEventName("Payment Create");
			contractShipmentEvent.setEventTime(new Date());
			contractShipmentEventService.save(contractShipmentEvent);

			// 3.保存付款及Event之后再保存附件
			for (ContractEventFile contractEventFile : contractEventFileList) {
				contractEventFile.setEventLinkId(contractPayment.getId());
				contractEventFile.setContractShipmentEvent(contractShipmentEvent);

				byte[] contractMap = contractEventFileMap.get(contractEventFile);
				// 上传到FTP
				if (contractMap != null) {
					try {
						ftpService.storeFile("EventFile", contractEventFile.getFileLocation(),
								new ByteArrayInputStream(contractMap));
						contractEventFileService.save(contractEventFile);
					} catch (Exception e2) {
						NotificationUtil.error(e2.getMessage());
					}
				}else{
					contractEventFileService.save(contractEventFile);
				}
			}

			ProcessDefinition processDefintition;

			// 获取Team,如果contract为空取第一条发票中第一条费用中的合同
			String costCenterCode = "";
			CompanyTeam profitCenter = null;
			if (contract == null || contract.getCostCenter() == null) {
				// 取出第一条发票
				ContractPaymentDetail contractPaymentDetail = contractPaymentDetails.get(0);
				ContractInvoice contractInvoice = contractPaymentDetail.getContractInvoice();
				// 取出第一条费用
				ContractInvoiceDetail contractInvoiceDetail = contractInvoiceDetailService
						.findByContractInvoice(contractInvoice).get(0);
				ContractCost contractCost = contractInvoiceDetail.getContractCost();
				// 取出合同
				contract = contractCost.getContract();
				// 取出Team
				costCenterCode = contract.getCostCenter().getCostCenterCode();
				profitCenter = contract.getProfitCenter();
			} else {
				costCenterCode = contract.getCostCenter().getCostCenterCode();
				profitCenter = contract.getProfitCenter();
			}

			String flowName = "";
			if (contractPayment.getPaymentTerm() != null
					&& contractPayment.getPaymentTerm().getId() != ItemConstants.ITEM_PAYMENT_TT 
					&& contractPayment.getPaymentTerm().getId() != ItemConstants.ITEM_PAYMENTTERM_TT 
					&& contractPayment.getPaymentTerm().getId() != ItemConstants.ITEM_PAYMENTTERM_BANKLOAN
					&& contractPayment.getPaymentTerm().getId() != ItemConstants.ITEM_PAYMENTTERM_CHEQUE) {
				flowName = activityControlService.findByTeamIdAndProcessName(profitCenter, "LCPaymentConfirm");
			} else {
				flowName = activityControlService.findByTeamIdAndProcessName(profitCenter, "TTPaymentConfirm");
			}

			processDefintition = repositoryService.createProcessDefinitionQuery().processDefinitionKey(flowName)
					.latestVersion().singleResult();

			Map<String, String> variables = new HashMap<String, String>();
			variables.put("costCenter", costCenterCode);
			variables.put("eventType", "Payment");
			variables.put("eventAction", "Submit");
			variables.put("eventUser", getCurrentUser().getUserid());
			variables.put("eventId", new Integer(contractPayment.getId()).toString());
			variables.put("contractOperator", contract.getOperationUserId().getUserid());
			formService.submitStartFormData(processDefintition.getId(), variables);

			commitAfter();
		});

		resubmit.addClickListener(e -> {
			try {
				CurrencyValue.validate();
				payRoleBox.validate();
				PaymentTermsValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				CurrencyValue.setValidationVisible(true);
				payRoleBox.setValidationVisible(true);
				PaymentTermsValue.setValidationVisible(true);
				save.setEnabled(true);

				return;
			}

			// 验证是否选择同一Company
			List<ContractPaymentDetail> contractPaymentDetails = checkDetailTable();

			if (contractPaymentDetails.size() == 0) {
				NotificationUtil.error("Invoice Detail can not be null.");
				submit.setEnabled(true);
				return;
			}
			if (CurrencyValue.getValue() == null) {
				NotificationUtil.error("Currency Role can not be null.");
				return;
			} else {
				contractPayment.setCurrency((Item) CurrencyValue.getValue());
			}
			if (payRoleBox.getValue() == null) {
				NotificationUtil.error("Payment Role can not be null.");
				return;
			} else {
				contractPayment.setPayRole((Item) payRoleBox.getValue());

				if (contractPayment.getPayRole().getId().intValue() == ItemConstants.ITEM_PAYMENT_ROLE_DEBET) {
					NotificationUtil.error("AR payment 由财务到款后，在confirm payment 连接invoice.");
					return;
				}
			}
			for (ContractPaymentDetail contractPaymentDetail : contractPaymentDetails) {
				if (contractPaymentDetail.getAmount().compareTo(new BigDecimal("0")) == 0) {
					NotificationUtil.error("Pay Amount can not be null.");
					submit.setEnabled(true);
					return;
				}

				BigDecimal payment = contractPaymentDetailService
						.findTotalAmountByContractInvoice(contractPaymentDetail.getContractInvoice());
				BigDecimal bal = contractPaymentDetail.getContractInvoice().getAmount();
				if (payment != null) {
					bal = bal.subtract(payment);
				}

				if (contractPaymentDetail.getAmount().subtract(bal).compareTo(new BigDecimal("0.01")) > 0) {
					NotificationUtil.show("Pay Amount can not exceed Bal. Amount.");
					submit.setEnabled(true);
					return;
				}
			}

			if (contractPayment == null) {
				contractPayment = new ContractPayment();
				contractPayment.setRequestPaymentDate(new Date());
			}

			// 2017-02-14 BE-33
			if (contractPayment.getId() == null) {
				contractPayment.setCreateBy(getCurrentUser());
				contractPayment.setCreateTime(new Date());
			}

			contractPayment.setUpdateBy(getCurrentUser());
			contractPayment.setUpdateTime(new Date());

			// contractPayment.setPaymentRef(PaymentRefValue.getValue());
			if (contractPayment.getId() == null) {
				contractPayment.setPaymentRef(contractPaymentService.findPaymentRef());
			} else {
				contractPayment.setPaymentRef(PaymentRefValue.getValue());
			}

			if (CounterpartyValue.getValue() == null)
				contractPayment.setCounterparty(null);
			else
				contractPayment.setCounterparty((Company) CounterpartyValue.getValue());

			if (OperationUserValue.getValue() == null)
				contractPayment.setRequester(null);
			else
				contractPayment.setRequester((User) OperationUserValue.getValue());

			contractPayment.setAmount(
					new BigDecimal(StringUtils.isTrimEmpty(AmountValue.getValue()) ? "0" : AmountValue.getValue()));

			contractPayment.setCurrency((Item) CurrencyValue.getValue());

			if (PaymentTermsValue.getValue() == null)
				contractPayment.setPaymentTerm(null);
			else
				contractPayment.setPaymentTerm((Item) PaymentTermsValue.getValue());

			if (LCValue.getValue() == null)
				contractPayment.setLc(null);
			else
				contractPayment.setLc((Letterofcredit) LCValue.getValue());

			contractPayment.setPaymentDueDate(estimatePaymentDateValue.getValue());

			if (payRoleBox.getValue() == null)
				contractPayment.setPayRole(null);
			else
				contractPayment.setPayRole((Item) payRoleBox.getValue());

			contractPayment.setDetail(detailValue.getValue());

			Item paymentStatus = new Item();
			paymentStatus.setId(ItemConstants.ITEM_PAYMENT_REQUEST);
			contractPayment.setPaymentStatus(paymentStatus);
			// 1.保存付款
			contractPayment = contractPaymentService.save(contractPayment);

			// Detail集赋予contractPayment
			for (ContractPaymentDetail tmp : contractPaymentDetails) {
				tmp.setPaymentId(contractPayment.getId());
			}

			// 批量新增Details
			contractPaymentDetailService.save(contractPaymentDetails);

			// 2.保存Event
			Item item = itemService.findById(ItemConstants.ITEM_PAYMENT);
			ContractShipmentEvent contractShipmentEvent = new ContractShipmentEvent();
			contractShipmentEvent.setContract(contract);
			contractShipmentEvent.setEventId(item);
			contractShipmentEvent.setEventName("Payment Create");
			contractShipmentEvent.setEventTime(new Date());
			contractShipmentEventService.save(contractShipmentEvent);

			// 3.保存付款及Event之后再保存附件
			for (ContractEventFile contractEventFile : contractEventFileList) {
				contractEventFile.setEventLinkId(contractPayment.getId());
				contractEventFile.setContractShipmentEvent(contractShipmentEvent);

				byte[] contractMap = contractEventFileMap.get(contractEventFile);
				// 上传到FTP
				if (contractMap != null) {
					try {
						ftpService.storeFile("EventFile", contractEventFile.getFileLocation(),
								new ByteArrayInputStream(contractMap));
						contractEventFileService.save(contractEventFile);
					} catch (Exception e2) {
						NotificationUtil.error(e2.getMessage());
					}

				}else{
					contractEventFileService.save(contractEventFile);
				}
			}

			List<Task> taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "Payment")
					.processVariableValueEquals("eventId", new Integer(contractPayment.getId()).toString()).list();
			for (Task task : taskList) {
				Boolean resubmit = true;
				if (contractPayment.getPaymentTerm() != null
						&& contractPayment.getPaymentTerm().getId().intValue() == ItemConstants.ITEM_PAYMENT_TT) {
					if (task.getProcessDefinitionId().startsWith("TTPaymentConfirm")) {
						resubmit = true;
					} else {
						resubmit = false;
					}
				} else {
					if (task.getProcessDefinitionId().startsWith("TTPaymentConfirm")) {
						resubmit = false;
					} else {
						resubmit = true;
					}
				}

				if (resubmit) {
					Map<String, String> processInsteanceVariables = new HashMap<>();
					processInsteanceVariables.put("RejectedAction", "ReSubmit");
					taskService.setVariables(task.getId(), processInsteanceVariables);
					taskService.setAssignee(task.getId(), getCurrentUser().getUserid());
					taskService.complete(task.getId());
				} else {
					Map<String, String> processInsteanceVariables = new HashMap<>();
					processInsteanceVariables.put("RejectedAction", "Delete");
					taskService.setVariables(task.getId(), processInsteanceVariables);
					taskService.setAssignee(task.getId(), getCurrentUser().getUserid());
					taskService.complete(task.getId());

					ProcessDefinition processDefintition;

					// 获取Team,如果contract为空取第一条发票中第一条费用中的合同
					// 获取Team,如果contract为空取第一条发票中第一条费用中的合同
					String costCenterCode = "";
					CompanyTeam profitCenter = null;
					if (contract == null || contract.getCostCenter() == null) {
						// 取出第一条发票
						ContractPaymentDetail contractPaymentDetail = contractPaymentDetails.get(0);
						ContractInvoice contractInvoice = contractPaymentDetail.getContractInvoice();
						// 取出第一条费用
						ContractInvoiceDetail contractInvoiceDetail = contractInvoiceDetailService
								.findByContractInvoice(contractInvoice).get(0);
						ContractCost contractCost = contractInvoiceDetail.getContractCost();
						// 取出合同
						contract = contractCost.getContract();
						// 取出Team
						costCenterCode = contract.getCostCenter().getCostCenterCode();
						profitCenter = contract.getProfitCenter();
					} else {
						costCenterCode = contract.getCostCenter().getCostCenterCode();
						profitCenter = contract.getProfitCenter();
					}

					String flowName = "";
					if (contractPayment.getPaymentTerm() != null
							&& contractPayment.getPaymentTerm().getId() != ItemConstants.ITEM_PAYMENT_TT
							&& contractPayment.getPaymentTerm().getId() != ItemConstants.ITEM_PAYMENTTERM_TT 
							&& contractPayment.getPaymentTerm().getId() != ItemConstants.ITEM_PAYMENTTERM_BANKLOAN
							&& contractPayment.getPaymentTerm().getId() != ItemConstants.ITEM_PAYMENTTERM_CHEQUE) {
						flowName = activityControlService.findByTeamIdAndProcessName(profitCenter, "LCPaymentConfirm");
					} else {
						flowName = activityControlService.findByTeamIdAndProcessName(profitCenter, "TTPaymentConfirm");
					}

					contractPayment.setPaymentStatus(paymentStatus);
					// 1.保存付款
					contractPayment = contractPaymentService.save(contractPayment);
					
					processDefintition = repositoryService.createProcessDefinitionQuery().processDefinitionKey(flowName)
							.latestVersion().singleResult();

					Map<String, String> variables = new HashMap<String, String>();
					variables.put("costCenter", costCenterCode);
					variables.put("contractOperator", contract.getOperationUserId().getUserid());
					variables.put("eventType", "Payment");
					variables.put("eventAction", "Submit");
					variables.put("eventUser", getCurrentUser().getUserid());
					variables.put("eventId", new Integer(contractPayment.getId()).toString());

					formService.submitStartFormData(processDefintition.getId(), variables);
				}
			}

			commitAfter();
		});

		cancel.addClickListener(e -> {

			if (contractPayment.getId() == null) {
				close();
				return;
			}

			List<Task> taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "Payment")
					.processVariableValueEquals("eventId", new Integer(contractPayment.getId()).toString()).list();

			for (Task task : taskList) {
				Map<String, String> processInsteanceVariables = new HashMap<>();
				processInsteanceVariables.put("RejectedAction", "Delete");
				taskService.setVariables(task.getId(), processInsteanceVariables);
				taskService.setAssignee(task.getId(), getCurrentUser().getUserid());
				taskService.complete(task.getId());
			}

			CompanyTeam profitCenter = null;
			if (contract == null) {
				List<ContractPaymentDetail> contractPaymentDetails = checkDetailTable();
				// 取出第一条发票
				ContractPaymentDetail contractPaymentDetail = contractPaymentDetails.get(0);
				ContractInvoice contractInvoice = contractPaymentDetail.getContractInvoice();
				// 取出第一条费用
				ContractInvoiceDetail contractInvoiceDetail = contractInvoiceDetailService
						.findByContractInvoice(contractInvoice).get(0);
				ContractCost contractCost = contractInvoiceDetail.getContractCost();
				// 取出合同
				Contract contract = contractCost.getContract();
				// 取出Team
				profitCenter = contract.getProfitCenter();
			} else {
				profitCenter = contract.getProfitCenter();
			}

			String flowName = "";
			if (contractPayment.getPaymentTerm() != null
					&& contractPayment.getPaymentTerm().getId() != ItemConstants.ITEM_PAYMENT_TT 
					&& contractPayment.getPaymentTerm().getId() != ItemConstants.ITEM_PAYMENTTERM_TT 
					&& contractPayment.getPaymentTerm().getId() != ItemConstants.ITEM_PAYMENTTERM_BANKLOAN
					&& contractPayment.getPaymentTerm().getId() != ItemConstants.ITEM_PAYMENTTERM_CHEQUE) {
				flowName = activityControlService.findByTeamIdAndProcessName(profitCenter, "LCPaymentConfirm");
			} else {
				flowName = activityControlService.findByTeamIdAndProcessName(profitCenter, "TTPaymentConfirm");
			}

			ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
					.processDefinitionKey(flowName).latestVersion().singleResult();
			if (taskList.size() == 0) {
				Map<String, String> variables = new HashMap<String, String>();
				if (contract == null || contract.getCostCenter() == null) {
					variables.put("costCenter", "");
					variables.put("contractOperator", contract.getOperationUserId().getUserid());
				} else {
					variables.put("costCenter", contract.getCostCenter().getCostCenterCode());
					variables.put("contractOperator", contract.getOperationUserId().getUserid());
				}
				variables.put("eventType", "Payment");
				variables.put("eventAction", "Delete");
				variables.put("eventUser", getCurrentUser().getUserid());
				variables.put("eventId", new Integer(contractPayment.getId()).toString());

				formService.submitStartFormData(processDefintition.getId(), variables);
			}

		});

		ActionLayout.addComponent(save);
		ActionLayout.setComponentAlignment(save, Alignment.MIDDLE_CENTER);
		ActionLayout.addComponent(submit);
		ActionLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
		ActionLayout.addComponent(resubmit);
		ActionLayout.setComponentAlignment(save, Alignment.MIDDLE_CENTER);
		ActionLayout.addComponent(cancel);
		ActionLayout.setComponentAlignment(save, Alignment.MIDDLE_CENTER);

		// Panel panel = new Panel();
		// panel.setContent(mainLayout);
		setContent(mainLayout);
		setModal(true);

		save.setVisible(true);
		submit.setVisible(true);
		resubmit.setVisible(false);
		cancel.setVisible(true);
	}

	private void deleteFile(ContractEventFile contractEventFile) {
		try {
			ftpService.deleteFile("EventFile", contractEventFile.getFileLocation());
			if (contractEventFile.getId() != null) {
				contractEventFileService.delete(contractEventFile);
			}
			// 从set中删除
			contractEventFileList.remove(contractEventFile);
			// 从Map中删除
			contractEventFileMap.remove(contractEventFile);
			paymentEventFileContainer.removeAllItems();
			paymentEventFileContainer.addAll(contractEventFileList);
			// 重新结算
			// calculateAmount();
			attachmentTable.setPageLength(attachmentTable.getItemIds().size());
		} catch (Exception e) {
			NotificationUtil.error(e.getMessage());
		}

	}

	private List<ContractPaymentDetail> checkDetailTable() {
		List<ContractPaymentDetail> contractPaymentDetails = new ArrayList<ContractPaymentDetail>();

		for (Iterator<?> ids = table.getItemIds().iterator(); ids.hasNext();) {
			int iid = (Integer) ids.next();
			com.vaadin.v7.data.Item item = table.getItem(iid);
			TextField payAmount = (TextField) (item.getItemProperty("payAmount").getValue());

			Label invoiceid = (Label) (item.getItemProperty("invoiceId").getValue());

			ContractInvoice invoice = contractInvoiceService.findById(new Integer(invoiceid.getValue()).intValue());

			ContractPaymentDetail PaymentDetail = contractPaymentDetailService.findByContractInvoiceAndPayment(invoice,
					contractPayment);

			if (PaymentDetail != null) {
				if (!payAmount.getValue().equals(""))
					PaymentDetail.setAmount(new BigDecimal(payAmount.getValue()));
				PaymentDetail.setCurrency(invoice.getCurrency().getId());
			} else {
				PaymentDetail = new ContractPaymentDetail();
				PaymentDetail.setAmount(new BigDecimal(payAmount.getValue().equals("") ? "0" : payAmount.getValue()));
				PaymentDetail.setContractInvoice(invoice);
				PaymentDetail.setPaymentId(contractPayment.getId());
				PaymentDetail.setCurrency(invoice.getCurrency().getId());
			}

			contractPaymentDetails.add(PaymentDetail);
		}

		return contractPaymentDetails;
	}

	public void initNewEvent(Contract contract) {
		this.contract = contract;
		contractPayment = new ContractPayment();
		OperationUserValue.setValue(getCurrentUser());
		PaymentDetailList = new Vector<>();

		table.removeAllItems();
		table.setPageLength(table.getItemIds().size());

		save.setVisible(true);
		submit.setVisible(true);
		resubmit.setVisible(false);
		cancel.setVisible(true);
	}

	// 编辑-初始化数据
	public void initEditData(ContractPayment contractPayment) {
		DecimalFormat decimalFormat = new DecimalFormat("######0.00");// 格式化设置
		this.contractPayment = contractPayment;
		this.contract = contractService.findById(contractPayment.getContractId());
		PaymentDetailList = contractPaymentDetailService.findByPayment(contractPayment);
		table.removeAllItems();

		AmountValue.setValue(NumberUtils.toString(contractPayment.getAmount(), 2));
		table.setPageLength(table.getItemIds().size());
		if (contractPayment.getCurrency() != null) {
			CurrencyValue.setValue(contractPayment.getCurrency());
		}

		PaymentRefValue.setValue(contractPayment.getPaymentRef());
		CounterpartyValue.setValue(contractPayment.getCounterparty());
		OperationUserValue.setValue(contractPayment.getRequester());
		PaymentTermsValue.setValue(contractPayment.getPaymentTerm());
		StatusValue.setValue(contractPayment.getPaymentStatus().getName());
		payRoleBox.setValue(contractPayment.getPayRole());
		estimatePaymentDateValue.setValue(contractPayment.getPaymentDueDate());
		
		if(checkArriveNoticeCase()) {
			estimatePaymentDateValue.setEnabled(false);
		}else {
			estimatePaymentDateValue.setEnabled(true);
		}
		
		new SimpleDateFormat("yyyy-MM-dd");
		if (contractPayment.getDetail() != null) {
			detailValue.setValue(contractPayment.getDetail());
		}

		lcValueList = new ArrayList<>();

		int paymentId = contractPayment == null ? 0 : contractPayment.getId();
		List<ContractCost> costList = contractCostService.findByPayment(paymentId);
		if (!ObjectUtils.isEmpty(costList)) {
			for (ContractCost cost : costList) {
				lcValueList.addAll(lcResourceService.findLCByResource(cost.getContractresource()));
			}
		}

		if (contractPayment.getLc() != null && !lcValueList.contains(contractPayment.getLc())) {
			lcValueList.add(contractPayment.getLc());
		}

		lcValueContainer.removeAllItems();
		lcValueContainer.addAll(lcValueList);

		if(contractPayment.getLc()!=null) {
			LCValue.select(contractPayment.getLc());
		}else{
			if (contractPayment.getPaymentTerm().getId() != ItemConstants.ITEM_PAYMENT_TT) {
				if (lcValueList.size() > 0)
					LCValue.select(lcValueList.get(0));
			}
		}
		
		j = 1;
		for (ContractPaymentDetail paymentDetail : PaymentDetailList) {
			if (paymentDetail.getContractInvoice() == null)
				continue;

			ContractInvoice contractInvoice = paymentDetail.getContractInvoice();

			Label invoiceRef = new Label(contractInvoice.getInvoiceRef());
			Label invoiceType = new Label();
			if (contractInvoice.getInvoiceType() != null) {
				invoiceType.setValue(contractInvoice.getInvoiceType().getName());
			}
			Label invoiceDetail = new Label(contractInvoice.getPaymentRole().getName());
			Label invoiceStatus = new Label(contractInvoice.getInvoiceStatusId().getName());
			Label counterParty = new Label(contractInvoice.getCounterpartyId().getCompanyCode());

			Label amount = new Label();
			if (contractInvoice.getAmount() != null)
				amount.setValue(decimalFormat.format(contractInvoice.getAmount()));

			BigDecimal payment = contractPaymentDetailService.findTotalAmountByContractInvoice(contractInvoice);
			BigDecimal bal = contractInvoice.getAmount();
			if (payment != null) {
				bal = bal.subtract(payment);
			}
			Label balAmount = new Label();
			if (bal != null) {
				balAmount.setValue(decimalFormat.format(bal));
			}

			// 发票-费用-资源，是否有OBL Return事件
			Label oblStatus = new Label(StringConstants.OBL_PENDING);
			if(contractCostService.findByInvoice(contractInvoice).size()>0){
				if (contractShipmentEventService.findByContractresourceAndEventId(
						contractCostService.findByInvoice(contractInvoice).get(0).getContractresource(),
						ItemEnum.getInstance().CONTRACT_EVENT_OBL_RETURN.getItem()).size() > 0) {
					oblStatus.setValue(StringConstants.OBL_RETURNED);
				}
			}
			//

			Label currency = new Label();
			if (contractInvoice.getCurrency() != null) {
				currency.setValue(contractInvoice.getCurrency().getName());

				if (CurrencyValue.getValue() == null) {
					CurrencyValue.setValue(contractInvoice.getCurrency());
				}
			}
			TextField payAmount = new TextField();
			payAmount.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$",
					"The Pay Amount Value is a BigDecimal and has 1-3 decimal places."));
			if (paymentDetail.getAmount() != null)
				payAmount.setValue(decimalFormat.format(paymentDetail.getAmount()));

			payAmount.addValueChangeListener(e -> {
				try {
					payAmount.validate();

					BigDecimal payAmountTmp = new BigDecimal("0");
					if (!StringUtils.isTrimEmpty(payAmount.getValue())) {
						payAmountTmp = new BigDecimal(payAmount.getValue());
					}

					BigDecimal balAmountTmp = new BigDecimal("0");
					if (!StringUtils.isTrimEmpty(balAmount.getValue())) {
						balAmountTmp = new BigDecimal(balAmount.getValue());
					}
					
					if (payAmountTmp.subtract(balAmountTmp).compareTo(new BigDecimal("0.01")) > 0) {
						NotificationUtil.show("Pay Amount can not exceed Bal. Amount.");
						save.setEnabled(false);
						submit.setEnabled(false);
						return;
					}

					paymentDetail.setAmount(new BigDecimal(payAmount.getValue()));
					
					calculateAmount();
					
					save.setEnabled(true);
					submit.setEnabled(true);

				} catch (InvalidValueException e2) {
					
					NotificationUtil.show(e2.getMessage());
					payAmount.setValidationVisible(true);
					save.setEnabled(false);
					submit.setEnabled(false);
				}
			});
			Label invoiceId = new Label(contractInvoice.getId().toString());

			/* .. */
			ConfirmButton remove = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
			remove.addClickListener(new RowDeleteListener(new Integer(j)));

			Object[] linesTypical = new Object[12];
			linesTypical[0] = invoiceId;
			linesTypical[1] = invoiceRef;
			linesTypical[2] = invoiceType;
			linesTypical[3] = counterParty;
			linesTypical[4] = invoiceDetail;
			linesTypical[5] = invoiceStatus;
			linesTypical[6] = amount;
			linesTypical[7] = balAmount;
			linesTypical[8] = payAmount;
			linesTypical[9] = currency;
			linesTypical[10] = oblStatus;
			linesTypical[11] = remove;
			table.addItem(linesTypical, new Integer(j));
			j++;
		}
		// 显示该payment的附件
		attachmentTable.setPageLength(attachmentTable.getItemIds().size());
		paymentEventFileContainer.removeAllItems();
		// 查询该合同的附件
		List<ContractEventFile> list = contractEventFileService.findByEventLinkTypeAndEventLinkId("Payment",
				contractPayment.getId());
		contractEventFileList.addAll(list);
		paymentEventFileContainer.addAll(contractEventFileList);

		if (contractPayment.getPaymentStatus().getId() == ItemConstants.ITEM_PAYMENT_DRAFT) {
			save.setVisible(true);
			submit.setVisible(true);
			resubmit.setVisible(false);
			cancel.setVisible(true);
		} else if (contractPayment.getPaymentStatus().getId() == ItemConstants.ITEM_PAYMENT_REJECT) {
			save.setVisible(false);
			submit.setVisible(false);
			resubmit.setVisible(true);
			cancel.setVisible(true);
		} else {
			save.setVisible(false);
			submit.setVisible(false);
			resubmit.setVisible(false);
			cancel.setVisible(false);
		}
	}

	public void initEditPaymentData() {
		contractInvoiceContainer.removeAllItems();
		// contractInvoiceContainer.addAll(PaymentDetailList);
		BigDecimal amount = new BigDecimal("0.0");
		Date paymentDueDate = estimatePaymentDateValue.getValue();
		
		for (ContractPaymentDetail paymentDetail : PaymentDetailList) {
			CurrencyValue.setValue(paymentDetail.getContractInvoice().getCurrency());
			contractInvoiceContainer.addBean(paymentDetail);

			if (paymentDetail.getPaymentDueDate() != null) {
				if (paymentDueDate == null) {
					paymentDueDate = paymentDetail.getPaymentDueDate();
				} else {
					if (paymentDueDate.after(paymentDetail.getPaymentDueDate())) {
						paymentDueDate = paymentDetail.getPaymentDueDate();
					}
				}
			}
		}
		
		calculateAmount();
		
		if(!checkArriveNoticeCase()) {
			estimatePaymentDateValue.setValue(paymentDueDate);
		}
		
		table.setPageLength(PaymentDetailList.size());
	}
	
	private boolean checkArriveNoticeCase() {
		Boolean flag = false;
		if(contractPayment.getId()!=null) {
			List<ArrivalNotice> anList = arrivalNoticeService.findByPayment(contractPayment);
			if(anList.size()>0) {
				flag = true;
			}
		}
			
		return flag;
	}

	public void initEditPaymentData(List<ContractPaymentDetail> PaymentDetailList) {
		if (!ObjectUtils.isEmpty(PaymentDetailList)) {
			CurrencyValue.clear();
		}

		Date paymentDueDate = estimatePaymentDateValue.getValue();

		Set<Integer> existSet = new HashSet<Integer>();
		for (ContractPaymentDetail paymentOldDetail : this.PaymentDetailList) {
			existSet.add(paymentOldDetail.getContractInvoice().getId());
		}

		DecimalFormat df = new DecimalFormat("########.###");

		List<Letterofcredit> lcValueList = new ArrayList<>();
		List<ContractPaymentDetail> dtailList = new ArrayList<>();

		for (ContractPaymentDetail paymentDetail : PaymentDetailList) {
			if (paymentDetail.getContractInvoice() == null)
				continue;

			ContractInvoice contractInvoice = paymentDetail.getContractInvoice();

			List<ContractCost> costList = contractCostService.findByInvoice(contractInvoice);
			for (ContractCost cost : costList) {
				lcValueList.addAll(lcResourceService.findLCByResource(cost.getContractresource()));
			}

			if (CurrencyValue.getValue() == null && paymentDetail.getContractInvoice().getCurrency() != null)
				CurrencyValue.setValue(paymentDetail.getContractInvoice().getCurrency());
			if (CounterpartyValue.getValue() == null && contractInvoice.getCounterpartyId() != null)
				CounterpartyValue.setValue(contractInvoice.getCounterpartyId());
			if (paymentDetail.getPaymentDueDate() != null) {
				if (paymentDueDate == null) {
					paymentDueDate = paymentDetail.getPaymentDueDate();
				} else {
					if (paymentDueDate.after(paymentDetail.getPaymentDueDate())) {
						paymentDueDate = paymentDetail.getPaymentDueDate();
					}
				}
			}

			if (!existSet.contains(contractInvoice.getId())) {
				dtailList.add(paymentDetail);

				Label invoiceRef = new Label(contractInvoice.getInvoiceRef());
				Label invoiceType = new Label();
				if (contractInvoice.getInvoiceType() != null) {
					invoiceType.setValue(contractInvoice.getInvoiceType().getName());
				}
				
				Label invoiceDetail = new Label(contractInvoice.getPaymentRole().getName());
				Label invoiceStatus = new Label(paymentDetail.getContractInvoice().getInvoiceStatusId().getName());
				Label counterParty = new Label(contractInvoice.getCounterpartyId()!=null?contractInvoice.getCounterpartyId().getCompanyCode():"");

				Label amount = new Label();
				if (contractInvoice.getAmount() != null)
					amount.setValue(df.format(contractInvoice.getAmount()));

				BigDecimal bal = contractInvoice.getBalAmount();
				Label balAmount = new Label();
				if (bal != null)
					balAmount.setValue(df.format(bal));

				Label currency = new Label();
				if (contractInvoice.getCurrency() != null)
					currency.setValue(contractInvoice.getCurrency().getName());

				// 发票-费用-资源，是否有OBL Return事件
				Label oblStatus = new Label(StringConstants.OBL_PENDING);
				if(contractCostService.findByInvoice(contractInvoice).size()>0){
					if (contractShipmentEventService.findByContractresourceAndEventId(
							contractCostService.findByInvoice(contractInvoice).get(0).getContractresource(),
							ItemEnum.getInstance().CONTRACT_EVENT_OBL_RETURN.getItem()).size() > 0) {
						oblStatus.setValue(StringConstants.OBL_RETURNED);
					}
				}

				//
				TextField payAmount = new TextField();
				payAmount.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$",
						"The Pay Amount Value is a BigDecimal and has 1-3 decimal places."));
				payAmount.addValueChangeListener(e -> {
					try {
						payAmount.validate();

						BigDecimal payAmountTmp = new BigDecimal("0");
						if (!StringUtils.isTrimEmpty(payAmount.getValue())) {
							payAmountTmp = new BigDecimal(payAmount.getValue());
						}
						// 将值取出放入invoiceDetail对象中
						paymentDetail.setAmount(payAmountTmp);
						
						// 调用计算方法
						calculateAmount();
						
						BigDecimal balAmountTmp = new BigDecimal("0");
						if (!StringUtils.isTrimEmpty(balAmount.getValue())) {
							balAmountTmp = new BigDecimal(balAmount.getValue());
						}

						if (payAmountTmp.subtract(balAmountTmp).compareTo(new BigDecimal("0.01")) > 0) {
							NotificationUtil.show("Pay Amount can not exceed Bal. Amount.");
							save.setEnabled(false);
							submit.setEnabled(false);
							return;
						}

						paymentDetail.setAmount(new BigDecimal(payAmount.getValue()));
						
						calculateAmount();
						
						save.setEnabled(true);
						submit.setEnabled(true);

					} catch (InvalidValueException e2) {
						NotificationUtil.show(e2.getMessage());
						payAmount.setValidationVisible(true);
						save.setEnabled(false);
						submit.setEnabled(false);
					} catch (NumberFormatException e3){
						NotificationUtil.show(e3.getMessage());
						payAmount.setValidationVisible(true);
						save.setEnabled(false);
						submit.setEnabled(false);
					}
				});
				
				//初始值为发票全额
				payAmount.setValue(bal.toString());
			
				Label invoiceId = new Label(contractInvoice.getId().toString());

				ConfirmButton remove = new ConfirmButton(StringConstants.Remove, StringConstants.CONFIRM_DELETE);
				remove.addClickListener(new RowDeleteListener(new Integer(j)));

				Object[] linesTypical = new Object[12];
				linesTypical[0] = invoiceId;
				linesTypical[1] = invoiceRef;
				linesTypical[2] = invoiceType;
				linesTypical[3] = counterParty;
				linesTypical[4] = invoiceDetail;
				linesTypical[5] = invoiceStatus;
				linesTypical[6] = amount;
				linesTypical[7] = balAmount;
				linesTypical[8] = payAmount;
				linesTypical[9] = currency;
				linesTypical[10] = oblStatus;
				linesTypical[11] = remove;
				table.addItem(linesTypical, new Integer(j));
				j++;
			}
		}
	
		if(!checkArriveNoticeCase()) {
			estimatePaymentDateValue.setValue(paymentDueDate);
		}
		
		// table.setPageLength(table.getItemIds().size());
		table.setPageLength(3);
		this.PaymentDetailList.addAll(dtailList);

		lcValueContainer.removeAllItems();
		lcValueContainer.addAll(lcValueList);

		copyFileFromInvoiceToPayment(dtailList);
		
		calculateAmount();
	}

	/**
	 * 将发票的附件复制到付款附件中
	 * 
	 * @param dtailList
	 */
	private void copyFileFromInvoiceToPayment(List<ContractPaymentDetail> dtailList) {
		for (ContractPaymentDetail contractPaymentDetail : dtailList) {
			// 查询出发票的附件
			List<ContractEventFile> contractEventFiles = contractEventFileService
					.findByEventLinkTypeAndEventLinkId("Invoice", contractPaymentDetail.getContractInvoice().getId());
			// 将每个附件复制给付款
			for (ContractEventFile contractEventFile : contractEventFiles) {
				try {
//					ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
//					ftpService.retrieveFile("EventFile", contractEventFile.getFileLocation(), outputStream);

					ContractEventFile newFile = new ContractEventFile();
					newFile.setFileName(contractEventFile.getFileName());
					newFile.setFileLocation(contractEventFile.getFileLocation());
					newFile.setUploadTime(new Date());
					newFile.setEventLinkType("Payment");
					newFile.setUpLoadUser(contractEventFile.getUpLoadUser());
					// 添加到set中
					contractEventFileList.add(newFile);
					// 添加到Map中
					//contractEventFileMap.put(newFile, outputStream.toByteArray());

				} catch (Exception e) {
					// e.printStackTrace();
					NotificationUtil.error("Error:copy the file from invoice to payment." + e.getMessage());
				}
			}
		}

		// 刷新附件表格
		paymentEventFileContainer.removeAllItems();
		paymentEventFileContainer.addAll(contractEventFileList);
	}

	// 提交后关闭
	public void commitAfter() {
		close();
		paymentRefresh.refresh();
	}

	public BeanItemContainer<ContractPaymentDetail> getContractInvoiceContainer() {
		return contractInvoiceContainer;
	}

	public void setContractInvoiceContainer(BeanItemContainer<ContractPaymentDetail> contractInvoiceContainer) {
		this.contractInvoiceContainer = contractInvoiceContainer;
	}

	public List<ContractPaymentDetail> getPaymentDetailList() {
		return PaymentDetailList;
	}

	public void setPaymentDetailList(List<ContractPaymentDetail> paymentDetailList) {
		PaymentDetailList = paymentDetailList;
	}

	public class RowDeleteListener implements Button.ClickListener {
		Object rowId;

		public RowDeleteListener(Object rowId) {
			this.rowId = rowId;
		}

		// remove 按钮的点击事件
		public void buttonClick(ClickEvent event) {
			delete(rowId);
		}
	}

	// remove方法
	public void delete(Object rowId) {

		com.vaadin.v7.data.Item item = table.getItem(rowId);
		Label contractInvoiceid = (Label) (item.getItemProperty("invoiceId").getValue());
		ContractInvoice contractInvoice = contractInvoiceService
				.findById(new Integer(contractInvoiceid.getValue()).intValue());
		ContractPaymentDetail PaymentDetail = contractPaymentDetailService
				.findByContractInvoiceAndPayment(contractInvoice, contractPayment);

		// 2017-02-14 BE-32
		contractInvoice.setUpdateBy(getCurrentUser());
		contractInvoice.setUpdateTime(new Date());

		if (PaymentDetail != null) {
			contractPaymentDetailService.delete(PaymentDetail);
		}

		table.removeItem(rowId);

		for (ContractPaymentDetail PaymentDetailOld : PaymentDetailList) {
			if (PaymentDetailOld.getContractInvoice().getId() == new Integer(contractInvoiceid.getValue()).intValue()) {
				PaymentDetailList.remove(PaymentDetailOld);
				// 重新结算
				calculateAmount();
				break;
			}
		}
		table.setPageLength(table.getItemIds().size());

		if (table.getItemIds().size() == 0) {
			CurrencyValue.clear();
			// CounterpartyValue.clear();
			payRoleBox.clear();
		}
	}

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	private void calculateAmount() {
		BigDecimal amount = new BigDecimal("0.0");
		new BigDecimal("0.0");

		BigDecimal arAmount = new BigDecimal(0);
		BigDecimal apAmount = new BigDecimal(0);

		for (ContractPaymentDetail paymentDetail : PaymentDetailList) {
			if (paymentDetail.getContractInvoice() == null)
				continue;

			BigDecimal value = paymentDetail.getAmount() == null ? new BigDecimal("0") : paymentDetail.getAmount();

			int paymentRoleId = 0;
			if (paymentDetail.getContractInvoice().getPaymentRole() != null) {
				paymentRoleId = paymentDetail.getContractInvoice().getPaymentRole().getId().intValue();
			}
			// 付款
			if (paymentRoleId == ItemConstants.ITEM_PAYMENT_ROLE_CREDIT) {
				apAmount = apAmount.add(value);
			} else
			// 收款
			if (paymentRoleId == ItemConstants.ITEM_PAYMENT_ROLE_DEBET) {
				arAmount = arAmount.add(value);
			}
		}

		DecimalFormat df = new DecimalFormat("##############0.00");

		amount = apAmount.subtract(arAmount).setScale(2, BigDecimal.ROUND_HALF_UP);
		
		if (amount.compareTo(new BigDecimal("0")) >= 0) {
			Item paymentRole = itemService.findById(ItemConstants.ITEM_PAYMENT_ROLE_CREDIT);
			payRoleBox.setValue(paymentRole);
		} else {
			Item paymentRole = itemService.findById(ItemConstants.ITEM_PAYMENT_ROLE_DEBET);
			payRoleBox.setValue(paymentRole);
		}

		amount = amount.abs();
		AmountValue.setValue(df.format(amount));
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
