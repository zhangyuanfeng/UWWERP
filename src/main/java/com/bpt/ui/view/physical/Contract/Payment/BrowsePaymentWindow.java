package com.bpt.ui.view.physical.Contract.Payment;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BankAccount;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.service.BankAccountService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.FtpService;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.physical.Contract.Invoice.InvoiceRefresh;
import com.bpt.ui.view.physical.Contract.Invoice.ViewContractInvoiceWindow;
import com.bpt.ui.view.physical.Contract.Payment.template.PaymentContact;
import com.bpt.util.DownloaderUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.downloader.StreamSourceAsWordTemplate;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.ui.AbstractComponent;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class BrowsePaymentWindow extends Window implements InvoiceRefresh {

	@Autowired
	private ContractPaymentDetailService contractPaymentDetailService;
	@Autowired
	private ContractEventFileService contractEventFileService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private FtpService ftpService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private ContractCostService contractCostService;
	@Autowired
	private BankAccountService bankAccountService;
	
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
	private Label createTimeValue;
	private Label detailValue;
	private Label paymentRoleValue;
	
	private Label fxTypeValue;
	private Label fxAmountValue;
	private Label fxRateValue;
	
	private Label paymentAccountValueLabel;
	
	private Label createUserValue;
	private Label updateUserValue;
	private Table table;
	private Table attachmentTable;
	private BeanItemContainer<ContractEventFile> paymentEventFileContainer;
	private Button downloadFile;
	
	private ContractPayment contractPayment;
	
	private FileDownloader fileDownloader;
	private DownloaderUtil confirmationReceiptDownloader;

	@PostConstruct
	private void initUI() {

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setHeight("600px");
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 8);
		gridLayout.addStyleName("erp-form-view");
		gridLayout.setWidth("100%");

		Label PaymentRef = new Label(StringConstants.Payment_Ref);
		PaymentRef.addStyleName("erp-control-label");
		gridLayout.addComponent(PaymentRef, 0, 0);

		PaymentRefValue = new Label();
		PaymentRefValue.addStyleName("erp-form-control");
		gridLayout.addComponent(PaymentRefValue, 1, 0);

		Label CounterParty = new Label(StringConstants.COUNTER_PARTY);
		CounterParty.addStyleName("erp-control-label");
		gridLayout.addComponent(CounterParty, 2, 0);

		CounterpartyValue = new Label();
		CounterpartyValue.addStyleName("erp-form-control");
		gridLayout.addComponent(CounterpartyValue, 3, 0);

		Label Requestor = new Label(StringConstants.Requestor);
		Requestor.addStyleName("erp-control-label");
		gridLayout.addComponent(Requestor, 4, 0);
		OperationUserValue = new Label();
		OperationUserValue.addStyleName("erp-form-control");
		gridLayout.addComponent(OperationUserValue, 5, 0);

		Label Amount = new Label(StringConstants.AMOUNT);
		Amount.addStyleName("erp-control-label");
		gridLayout.addComponent(Amount, 0, 1);
		AmountValue = new Label();
		AmountValue.addStyleName("erp-form-control");
		gridLayout.addComponent(AmountValue, 1, 1);

		Label Currency = new Label(StringConstants.Currency);
		gridLayout.addComponent(Currency, 2, 1);
		Currency.addStyleName("erp-control-label");
		CurrencyValue = new Label();
		CurrencyValue.addStyleName("erp-form-control");
		CurrencyValue.setEnabled(false);
		gridLayout.addComponent(CurrencyValue, 3, 1);

		Label PaymentTerms = new Label(StringConstants.Payment_Terms);
		PaymentTerms.addStyleName("erp-control-label");
		PaymentTermsValue = new Label();
		PaymentTermsValue.addStyleName("erp-form-control");
		gridLayout.addComponent(PaymentTerms, 4, 1);
		gridLayout.addComponent(PaymentTermsValue, 5, 1);

		Label Bank = new Label(StringConstants.Bank);
		gridLayout.addComponent(Bank, 0, 2);
		Bank.addStyleName("erp-control-label");
		BankValue = new Label();
		BankValue.addStyleName("erp-form-control");
		gridLayout.addComponent(BankValue, 1, 2);

		Label Account = new Label(StringConstants.USER_ACCOUNT);
		Account.addStyleName("erp-control-label");
		gridLayout.addComponent(Account, 2, 2);
		AccountValue = new Label();
		AccountValue.addStyleName("erp-form-control");
		gridLayout.addComponent(AccountValue, 3, 2);

		Label Status = new Label(StringConstants.STATUS);
		Status.addStyleName("erp-control-label");
		gridLayout.addComponent(Status, 4, 2);
		StatusValue = new Label();
		StatusValue.addStyleName("erp-form-control");
		gridLayout.addComponent(StatusValue, 5, 2);

		Label estimatePaymentDate = new Label(StringConstants.Payment_Due_Date);
		estimatePaymentDate.addStyleName("erp-control-label");
		estimatePaymentDateValue = new Label();
		estimatePaymentDateValue.addStyleName("erp-form-control");
		gridLayout.addComponent(estimatePaymentDate, 0, 3);
		gridLayout.addComponent(estimatePaymentDateValue, 1, 3);

		Label PaymentDate = new Label(StringConstants.Payment_Date);
		PaymentDate.addStyleName("erp-control-label");
		PaymentDateValue = new Label();
		PaymentDateValue.addStyleName("erp-form-control");
		gridLayout.addComponent(PaymentDate, 2, 3);
		gridLayout.addComponent(PaymentDateValue, 3, 3);

		Label createTime = new Label(StringConstants.Creat_Date);

		createTime.addStyleName("erp-control-label");
		createTimeValue = new Label();
		createTimeValue.addStyleName("erp-form-control");
		gridLayout.addComponent(createTime, 4, 3);
		gridLayout.addComponent(createTimeValue, 5, 3);

		Label LCNo = new Label(StringConstants.LC_No);
		LCNo.addStyleName("erp-control-label");
		LCValue = new Label();
		LCValue.addStyleName("erp-form-control");
		gridLayout.addComponent(LCNo, 0, 4);
		gridLayout.addComponent(LCValue, 1, 4);

		Label detail = new Label(StringConstants.Detail);
		detail.addStyleName("erp-control-label");
		gridLayout.addComponent(detail, 2, 4);
		detailValue = new Label();
		detailValue.addStyleName("erp-form-control");
		gridLayout.addComponent(detailValue, 3, 4, 5, 4);

		Label createUser = new Label(StringConstants.CREATE_USER);
		createUser.addStyleName("erp-control-label");
		createUserValue = new Label();
		createUserValue.addStyleName("erp-form-control");
		gridLayout.addComponent(createUser, 0, 5);
		gridLayout.addComponent(createUserValue, 1, 5);

		Label updateUser = new Label(StringConstants.UPDATE_USER);
		updateUser.addStyleName("erp-control-label");
		updateUserValue = new Label();
		updateUserValue.addStyleName("erp-form-control");
		gridLayout.addComponent(updateUser, 2, 5);
		gridLayout.addComponent(updateUserValue, 3, 5);

		// Payment Role
		Label paymentRole = new Label("Payment Role");
		paymentRole.addStyleName("erp-control-label");
		paymentRoleValue = new Label();
		paymentRoleValue.addStyleName("erp-form-control");
		gridLayout.addComponent(paymentRole, 4, 5);
		gridLayout.addComponent(paymentRoleValue, 5, 5);

		Label fxType = new Label(StringConstants.FX_TYPE);
		fxType.addStyleName("erp-control-label");
		fxTypeValue = new Label();
		fxTypeValue.addStyleName("erp-form-control");
		gridLayout.addComponent(fxType, 0, 6);
		gridLayout.addComponent(fxTypeValue, 1, 6);

		Label fxAmount = new Label(StringConstants.FX_AMOUNT);
		fxAmount.addStyleName("erp-control-label");
		fxAmountValue = new Label();
		fxAmountValue.addStyleName("erp-form-control");
		gridLayout.addComponent(fxAmount, 2, 6);
		gridLayout.addComponent(fxAmountValue, 3, 6);

		// Payment Role
		Label fxRate = new Label(StringConstants.FX_RATE);
		fxRate.addStyleName("erp-control-label");
		fxRateValue = new Label();
		fxRateValue.addStyleName("erp-form-control");
		gridLayout.addComponent(fxRate, 4, 6);
		gridLayout.addComponent(fxRateValue, 5, 6);
		
		Label paymentAccountLabel = new Label("CP Bank Account:");
		paymentAccountLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(paymentAccountLabel, 0, 7);
		
		paymentAccountValueLabel = new Label();
		paymentAccountValueLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(paymentAccountValueLabel, 1,7, 5, 7);	
		
		mainLayout.addComponents(gridLayout);

		table = new Table();
		table.setWidth("100%");
		table.addStyleName("erp-table erp-table-striped");
		table.setColumnHeader("invoiceId", StringConstants.Invoice_ID);
		table.setColumnHeader("invoiceRef", StringConstants.Invoice_Ref);
		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("vesselName", StringConstants.VESSEL_NAME);
		table.setColumnHeader("invoiceType", StringConstants.Invoice_Type);
		table.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("invoiceDetail", StringConstants.Invoice_Detail);
		table.setColumnHeader("paymode", StringConstants.Payment_Role);
		table.setColumnHeader("amount", StringConstants.Total_Amount);
		table.setColumnHeader("balAmount", StringConstants.Bal_Amount);
		table.setColumnHeader("payAmount", StringConstants.Pay_Amount);
		table.setColumnHeader("currency", StringConstants.Currency);
		table.setColumnHeader("oblStatus", StringConstants.OBL_STATUS);

		table.setPageLength(3);

		table.addContainerProperty("invoiceId", Label.class, null);
		table.addContainerProperty("invoiceRef", AbstractComponent.class, null);
		table.addContainerProperty("resourceRef", Label.class, null);
		table.addContainerProperty("vesselName", Label.class, null);
		table.addContainerProperty("invoiceType", Label.class, null);
		table.addContainerProperty("counterParty", Label.class, null);
		table.addContainerProperty("invoiceDetail", Label.class, null);
		table.addContainerProperty("amount", Label.class, null);
		table.addContainerProperty("paymode", Label.class, null);
		table.addContainerProperty("payAmount", Label.class, null);
		table.addContainerProperty("currency", Label.class, null);
		table.addContainerProperty("invoiceId", Label.class, null);
		table.addContainerProperty("oblStatus", Label.class, null);
		table.setWidth("100%");

		table.setVisibleColumns("invoiceId", "invoiceRef","resourceRef","vesselName", "invoiceType", "counterParty", "invoiceDetail", "amount","paymode",
				"payAmount", "currency", "oblStatus");
		mainLayout.addComponent(table);

		// 下载审批表按钮
		downloadFile = new Button("下载审批表");
		downloadFile.addStyleName("erp-btn erp-primary");	

		mainLayout.addComponent(downloadFile);

		mainLayout.setComponentAlignment(downloadFile, Alignment.MIDDLE_CENTER);
		/**
		 * 文件表格展示下载
		 */
		attachmentTable = new Table();
		attachmentTable.addStyleName("erp-table erp-table-striped");
		attachmentTable.setWidth("100%");
		attachmentTable.setPageLength(3);
		attachmentTable.setCaption(StringConstants.Payment_attachments);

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
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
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
				operationLayout.addComponents(downloadButton);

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
		mainLayout.addComponent(attachmentTable);

		setContent(mainLayout);
		setCaption("Browse");
		center();
		setModal(true);
	}

	private void download(ContractPayment contractPayment) {
		StreamSourceAsWordTemplate wordTemplate = context.getBean(StreamSourceAsWordTemplate.class);
		PaymentContact paymentContact = context.getBean(PaymentContact.class);
		System.out.println("1"+new Date());
		// 根据合同数据以及模板文件，进行初始化
		if(contractPayment.getPaymentTerm()!=null && (contractPayment.getPaymentTerm().getId() == ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_TT.getId() ||
				contractPayment.getPaymentTerm().getId() == ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_BANKLOAN.getId()	
				|| contractPayment.getPaymentTerm().getId() == ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_CHEQUE.getId())
				){
			wordTemplate.initData(paymentContact.getConfig(contractPayment), StringConstants.ContractPaymentWordTemplateName);
		}else{
			wordTemplate.initData(paymentContact.getConfig(contractPayment), StringConstants.ContractLCPaymentWordTemplateName);
		}
		DownloaderUtil confirmationReceiptDownloader = new DownloaderUtil(wordTemplate,
				contractPayment.getPaymentRef() + "付款联系单.docx");
		confirmationReceiptDownloader.extend(downloadFile);
	}

	public void initData(ContractPayment contractPayment) {
		DecimalFormat decimalFormat = new DecimalFormat("######0.00");// 格式化设置
		this.contractPayment = contractPayment;
			
		// 附件的初始化
		// 显示该payment的附件
		attachmentTable.setPageLength(attachmentTable.getItemIds().size());
		paymentEventFileContainer.removeAllItems();
		// 查询该合同的附件
		List<ContractEventFile> list = contractEventFileService.findByEventLinkTypeAndEventLinkId("Payment",
				contractPayment.getId());
		paymentEventFileContainer.addAll(list);
		
		if(contractPayment.getPayRole().getId().intValue()==ItemConstants.ITEM_PAYMENT_ROLE_CREDIT){
			downloadFile.setVisible(true);
			StreamSourceAsWordTemplate wordTemplate = context.getBean(StreamSourceAsWordTemplate.class);
			PaymentContact paymentContact = context.getBean(PaymentContact.class);
			DownloaderUtil confirmationReceiptDownloader = new DownloaderUtil(wordTemplate,
					contractPayment.getPaymentRef() + "付款联系单.docx");
			confirmationReceiptDownloader.extend(downloadFile);
			downloadFile.addClickListener(e->{
				// 根据合同数据以及模板文件，进行初始化
				if(contractPayment.getPaymentTerm()!=null && (contractPayment.getPaymentTerm().getId() == ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_TT.getId() ||
						contractPayment.getPaymentTerm().getId() == ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_BANKLOAN.getId()	
						|| contractPayment.getPaymentTerm().getId() == ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_CHEQUE.getId())
						){
					wordTemplate.initData(paymentContact.getConfig(contractPayment), StringConstants.ContractPaymentWordTemplateName);
				}else{
					wordTemplate.initData(paymentContact.getConfig(contractPayment), StringConstants.ContractLCPaymentWordTemplateName);
				}	
			});
			//download(contractPayment);
		}else{
			downloadFile.setVisible(false);
		}

		List<ContractPaymentDetail> PaymentDetailList = contractPaymentDetailService.findByPayment(contractPayment);
		table.removeAllItems();

		AmountValue.setValue(NumberUtils.toString(contractPayment.getAmount(), 2));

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
		if (contractPayment.getCreateTime() != null)
			createTimeValue.setValue(sdf.format(contractPayment.getCreateTime()));
		if (contractPayment.getDetail() != null) {
			detailValue.setValue(contractPayment.getDetail());
		}
		if (contractPayment.getPayRole() != null) {
			paymentRoleValue.setValue(contractPayment.getPayRole().getName());
		}
		if (contractPayment.getCreateBy() != null) {
			createUserValue.setValue(contractPayment.getCreateBy().getName());
		}
		if (contractPayment.getUpdateBy() != null) {
			updateUserValue.setValue(contractPayment.getUpdateBy().getName());
		}
		if (contractPayment.getDetail() != null) {
			detailValue.setValue(contractPayment.getDetail());
		}
		if (contractPayment.getLc() != null)
			LCValue.setValue(contractPayment.getLc().getLcReference());
		
		if(contractPayment.getFxType()!=null)
			fxTypeValue.setValue(contractPayment.getFxType().getName());
		
		if(contractPayment.getFxRate()!=null)
			fxRateValue.setValue(decimalFormat.format(contractPayment.getFxRate()));
		
		if(contractPayment.getFxAmount()!=null)
			fxAmountValue.setValue(decimalFormat.format(contractPayment.getFxAmount()));
		
		int j = 1;
		for (ContractPaymentDetail paymentDetail : PaymentDetailList) {

			Object invoiceRef = null;

			ContractInvoice contractInvoice = paymentDetail.getContractInvoice();
			Button btn = new Button(contractInvoice.getInvoiceRef());
			btn.addStyleName("link erp-txt-blue");
			btn.addClickListener(e -> {
				ViewContractInvoiceWindow window = new ViewContractInvoiceWindow(context, this);
				window.initEditData(contractInvoice);
				UI.getCurrent().addWindow(window);
			});
			invoiceRef = btn;

			Label invoiceType = new Label();
			if (paymentDetail.getContractInvoice().getInvoiceType() != null) {
				invoiceType.setValue(paymentDetail.getContractInvoice().getInvoiceType().getName());
			}
			
			Label resourceRef = new Label();
			Label vesselName = new Label();
			
			if (contractInvoice != null) {
				List<ContractCost> costList = contractCostService.findByInvoice(contractInvoice);
				if(costList.size() > 0 && costList.get(0).getContractresource()!=null){
					resourceRef.setValue(costList.get(0).getContractresource().getResourceRef());
					// 船 名-Cost
					ContractShipmentEvent contractShipmentEvent = contractShipmentEventService
							.findByContractresourceAndEventName(costList.get(0).getContractresource(), "Vessel Nomination");
					if (contractShipmentEvent != null && contractShipmentEvent.getVessel() != null) {
						vesselName.setValue(contractShipmentEvent.getVessel().getName());
					}
				}
			}
			
			Label invoiceDetail = new Label(paymentDetail.getContractInvoice().getDetail());
			Label counterParty = new Label(paymentDetail.getContractInvoice().getCounterpartyId().getCompanyCode());
			Label amount = new Label(decimalFormat.format(paymentDetail.getContractInvoice().getAmount()));
			Label paymode = new Label(paymentDetail.getContractInvoice().getPaymentRole().getName());

			Label currency = new Label(paymentDetail.getContractInvoice().getCurrency().getName());
			Label payAmount = new Label(decimalFormat.format(paymentDetail.getAmount()));
			Label invoiceId = new Label(paymentDetail.getContractInvoice().getId().toString());

			// 发票-费用-资源，是否有OBL Return事件
			Label oblStatus = new Label(StringConstants.OBL_PENDING);
			if (contractShipmentEventService.findByContractresourceAndEventId(
					contractCostService.findByInvoice(contractInvoice).get(0).getContractresource(),
					ItemEnum.getInstance().CONTRACT_EVENT_OBL_RETURN.getItem()).size() > 0) {
				oblStatus.setValue(StringConstants.OBL_RETURNED);
			}

			Object[] linesTypical = new Object[12];
			linesTypical[0] = invoiceId;
			linesTypical[1] = invoiceRef;
			linesTypical[2] = resourceRef;
			linesTypical[3] = vesselName;
			linesTypical[4] = invoiceType;
			linesTypical[5] = counterParty;
			linesTypical[6] = invoiceDetail;
			linesTypical[7] = amount;
			linesTypical[8] = paymode;
			linesTypical[9] = payAmount;
			linesTypical[10] = currency;
			linesTypical[11] = oblStatus;
			table.addItem(linesTypical, new Integer(j));
			j++;
		}
		table.setPageLength(table.getItemIds().size());

        if(contractPayment.getPaymentTerm().getId().intValue()== 11 || contractPayment.getPaymentTerm().getId().intValue()== 354 ) {
			if(contractPayment.getCpAccount()!=null) {
				paymentAccountValueLabel.setValue(contractPayment.getCpAccount().toString());
			}else {
	        	List<BankAccount> accountList = bankAccountService.findByCompany(contractPayment.getCounterparty());
	        	if(accountList.size() > 0) {
	        		paymentAccountValueLabel.setValue(accountList.get(0).toString());
	        	}
			}
        }else {
        	paymentAccountValueLabel.setValue("");
        }
	}

}
