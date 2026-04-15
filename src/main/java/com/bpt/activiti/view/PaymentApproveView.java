package com.bpt.activiti.view;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.StringJoiner;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BankAccount;
import com.bpt.entity.Commodity;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.service.BankAccountService;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.FtpService;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.physical.Contract.BrowContractDetailWindow;
import com.bpt.ui.view.physical.Contract.Invoice.InvoiceRefresh;
import com.bpt.ui.view.physical.Contract.Invoice.ViewContractInvoiceWindow;
import com.bpt.ui.view.physical.Contract.Payment.template.PaymentContact;
import com.bpt.util.DownloaderUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.downloader.StreamSourceAsWordTemplate;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.ui.AbstractComponent;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class PaymentApproveView extends CustomComponent implements InvoiceRefresh {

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
//	private Label settlementPartyValue;
	private Table table;
	private Button downloadFile;
	private Table attachmentTable;
	private Button btnChain;

	private Label resourceRefVal;
	private Label vesselVal;
	private Label commidityVal;
	private Label paymentAccountValueLabel;
	private ContractPayment contractPayment;

	private BeanItemContainer<ContractEventFile> paymentEventFileContainer;

	private ContractPaymentDetailService contractPaymentDetailService;

	private ContractInvoiceDetailService contractInvoiceDetailService;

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
	private CommodityService commodityService;
	@Autowired
	private BankAccountService bankAccountService;
	
	private StreamSourceAsWordTemplate wordTemplate;
	
	public PaymentApproveView(@Autowired ApplicationContext context) {
		super(); // Set window caption
		
		contractPaymentDetailService = context.getBean(ContractPaymentDetailService.class);
		contractInvoiceDetailService = context.getBean(ContractInvoiceDetailService.class);
		contractEventFileService = context.getBean(ContractEventFileService.class);
		ftpService = context.getBean(FtpService.class);
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		// 头部布局
		HorizontalLayout headerLayout = new HorizontalLayout();
		headerLayout.setSizeFull();
		Label PriceDetailLayer = new Label("Detail");
		btnChain = new Button("Contract Information");
		btnChain.addStyleName("erp-btn erp-primary");
		btnChain.setIcon(FontAwesome.CHAIN);
		headerLayout.addComponents(PriceDetailLayer, btnChain);
		headerLayout.setComponentAlignment(PriceDetailLayer, Alignment.MIDDLE_LEFT);
		headerLayout.setComponentAlignment(btnChain, Alignment.MIDDLE_RIGHT);
		mainLayout.addComponent(headerLayout);
		
		wordTemplate = context.getBean(StreamSourceAsWordTemplate.class);
		
		// 查看合同
		btnChain.addClickListener(e -> {
			BrowContractDetailWindow window = context.getBean(BrowContractDetailWindow.class);
			List<ContractPaymentDetail> detailList = contractPaymentDetailService.findByPayment(contractPayment);
			ContractPaymentDetail contractPaymentDetail = detailList.get(0);

			List<ContractInvoiceDetail> contractInvoiceDetailList = contractInvoiceDetailService
					.findByContractInvoice(contractPaymentDetail.getContractInvoice());
			ContractInvoiceDetail contractInvoiceDetail = contractInvoiceDetailList.get(0);

			window.initBrowseData(contractInvoiceDetail.getContractCost().getContract());
			window.setWidth("1200px");
			UI.getCurrent().addWindow(window);
		});
		/**
		 * 显示资源号，船名，货物的布局
		 */
		GridLayout headgridLayout = new GridLayout(6, 1);
		headgridLayout.addStyleName("erp-form-view");
		headgridLayout.setWidth("100%");
		Label resourceRef = new Label(StringConstants.RESOURCE_REF + ":");
		resourceRef.addStyleName("erp-control-label erp-txt-orange erp-fb");
		resourceRefVal = new Label();
		resourceRefVal.addStyleName("erp-form-control");

		Label vessel = new Label(StringConstants.Vessel + ":");
		vessel.addStyleName("erp-control-label erp-txt-orange erp-fb");
		vesselVal = new Label();
		vesselVal.addStyleName("erp-form-control");

		Label commidity = new Label(StringConstants.COMMODITY + ":");
		commidity.addStyleName("erp-control-label erp-txt-orange erp-fb");
		commidityVal = new Label();
		commidityVal.addStyleName("erp-form-control");

		headgridLayout.addComponent(resourceRef, 0, 0);
		headgridLayout.addComponent(resourceRefVal, 1, 0);
		headgridLayout.addComponent(vessel, 2, 0);
		headgridLayout.addComponent(vesselVal, 3, 0);
		headgridLayout.addComponent(commidity, 4, 0);
		headgridLayout.addComponent(commidityVal, 5, 0);
		mainLayout.addComponent(headgridLayout);
		// -----------------------------------------------------------------
		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 7);
		gridLayout.addStyleName("erp-form-view");
		gridLayout.setWidth("100%");
		mainLayout.addComponents(gridLayout);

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

		Label estimatePaymentDate = new Label(StringConstants.Est_Payment_Date);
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

		Label createTime = new Label(StringConstants.CREATE_DATE);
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
		gridLayout.addComponent(detail, 0, 5);
		detailValue = new Label();
		detailValue.addStyleName("erp-form-control");
		gridLayout.addComponent(detailValue, 1, 5, 5, 5);
		
		Label paymentAccountLabel = new Label("CP Bank Account:");
		paymentAccountLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(paymentAccountLabel, 0, 6);
		
		paymentAccountValueLabel = new Label();
		paymentAccountValueLabel.addStyleName("erp-form-control");
		gridLayout.addComponent(paymentAccountValueLabel, 1,6, 5, 6);	

		Label invoiceDetail = new Label(StringConstants.Invoice_Detail);
		mainLayout.addComponent(invoiceDetail);

		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setColumnHeader("invoiceId", StringConstants.Invoice_ID);
		table.setColumnHeader("invoiceRef", StringConstants.Invoice_Ref);
		table.setColumnHeader("invoiceType", StringConstants.Invoice_Type);
		table.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("invoiceDetail", StringConstants.Invoice_Detail);
		table.setColumnHeader("amount", StringConstants.Total_Amount);
		table.setColumnHeader("payAmount", StringConstants.Pay_Amount);
		table.setColumnHeader("payRole", StringConstants.Payment_Role);
		table.setColumnHeader("currency", StringConstants.Currency);
		table.setColumnHeader("oblStatus", StringConstants.OBL_STATUS);
		table.setColumnHeader("contractStatus", StringConstants.CONTRACT_STATUS);

		table.setPageLength(3);

		table.addContainerProperty("invoiceId", Label.class, null);
		table.addContainerProperty("invoiceRef", AbstractComponent.class, null);
		table.addContainerProperty("invoiceType", Label.class, null);
		table.addContainerProperty("counterParty", Label.class, null);
		table.addContainerProperty("invoiceDetail", Label.class, null);
		table.addContainerProperty("amount", Label.class, null);
		table.addContainerProperty("payAmount", Label.class, null);
		table.addContainerProperty("payRole", Label.class, null);
		table.addContainerProperty("currency", Label.class, null);
		table.addContainerProperty("oblStatus", Label.class, null);
		table.addContainerProperty("contractStatus", Label.class, null);

		table.setWidth("100%");
		table.setVisibleColumns("invoiceId", "invoiceRef", "invoiceType", "counterParty", "invoiceDetail", "amount",
				"payAmount","payRole", "currency", "oblStatus","contractStatus");
		mainLayout.addComponent(table);

		// Download File
		downloadFile = new Button(StringConstants.Download_File);
		downloadFile.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(downloadFile);
		mainLayout.setComponentAlignment(downloadFile, Alignment.MIDDLE_CENTER);
		
		// zcx 附件下载
		/**
		 * 文件表格展示下载
		 */
		attachmentTable = new Table();
		attachmentTable.addStyleName("erp-table erp-table-striped");
		attachmentTable.setWidth("100%");
		attachmentTable.setPageLength(6);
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

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setCompositionRoot(panel);

	}

	public void initData(ContractPayment contractPayment) {
		this.contractPayment = contractPayment;
		
		DecimalFormat df = new DecimalFormat("###,##0.000");

		// 资源编号
		String resourceRefNo = "";
		// 船名
		String vesselName = "";
		// 货种
		String commidityName = "";
		StringBuffer resourceNo = new StringBuffer();
		StringBuffer vessel = new StringBuffer();
		StringBuffer commidity = new StringBuffer();
		Set<String> resourceNoSet = new HashSet<String>();
		Set<String> vesselSet = new HashSet<String>();
		Set<String> resourceNameSet = new HashSet<String>();
		// 资源编号-LC
		List<ContractPaymentDetail> contractPaymentDetailsList = contractPaymentDetailService
				.findByPayment(contractPayment);
		for (ContractPaymentDetail contractPaymentDetail : contractPaymentDetailsList) {
			List<ContractInvoiceDetail> contractInvoiceDetails = contractInvoiceDetailService
					.findByContractInvoice(contractPaymentDetail.getContractInvoice());
			for (ContractInvoiceDetail contractInvoiceDetail : contractInvoiceDetails) {
				if (contractInvoiceDetail.getContractCost().getContractresource() != null) {
					Contractresource tmp;
					if (contractInvoiceDetail.getContractCost().getContractresource().getCounterpartyResource() != null)
						tmp = contractInvoiceDetail.getContractCost().getContractresource().getCounterpartyResource();
					else
						tmp = contractInvoiceDetail.getContractCost().getContractresource();

					if (!resourceNoSet.contains(tmp.getResourceRef())) {
						resourceNoSet.add(tmp.getResourceRef());
					}

					// 货种-LC
					// 货种-LC
					Commodity commodity = commodityService.findById(tmp.getCommodityId());
					if (!resourceNameSet.contains(commodity.getShortName())) {
						resourceNameSet.add(commodity.getShortName());
					}
					
					// 船名-LC
					if(tmp.getShipName()!=null){
						if (!vesselSet.contains(tmp.getShipName())){
							vesselSet.add(tmp.getShipName());
						}
					}else{
						List<ContractShipmentEvent> contractShipmentEvents = contractShipmentEventService
								.findByContractresourceAndEventId(tmp,
										ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem());

						if (contractShipmentEvents.size() > 0) {
							ContractShipmentEvent contractShipmentEvent = contractShipmentEvents.get(0);
							if (contractShipmentEvent.getVessel() != null) {
								if (!vesselSet.contains(contractShipmentEvent.getVessel().getName())) {
									vesselSet.add(contractShipmentEvent.getVessel().getName());
								}
							}
						}
					}
				}
			}
		}

		StringJoiner resourceJoiner = new StringJoiner("/");
		resourceNoSet.forEach(resourceJoiner::add);
		resourceRefNo = resourceJoiner.toString();

		StringJoiner vesselJoiner = new StringJoiner("/");
		vesselSet.forEach(vesselJoiner::add);
		vesselName = vesselJoiner.toString();

		StringJoiner resourceNameJoiner = new StringJoiner("/");
		resourceNameSet.forEach(resourceNameJoiner::add);
		commidityName = resourceNameJoiner.toString();

		resourceRefVal.setValue(resourceRefNo);
		vesselVal.setValue(vesselName);
		commidityVal.setValue(commidityName);

		List<ContractPaymentDetail> PaymentDetailList = contractPaymentDetailService.findByPayment(contractPayment);
		table.removeAllItems();

		AmountValue.setValue(df.format(contractPayment.getAmount()));

		if (contractPayment.getCurrency() != null) {
			CurrencyValue.setValue(contractPayment.getCurrency().getName());
		} else {
			CurrencyValue.setValue("");
		}

		PaymentRefValue.setValue(contractPayment.getPaymentRef());
		if (contractPayment.getCounterparty() != null)
			CounterpartyValue.setValue(contractPayment.getCounterparty().getCompanyName());
		else
			CounterpartyValue.setValue("");

		if (contractPayment.getRequester() != null)
			OperationUserValue.setValue(contractPayment.getRequester().getUserid());
		else
			OperationUserValue.setValue("");

		if (contractPayment.getPaymentTerm() != null)
			PaymentTermsValue.setValue(contractPayment.getPaymentTerm().getName());
		else
			PaymentTermsValue.setValue("");

		StatusValue.setValue(contractPayment.getPaymentStatus().getName());
		if (contractPayment.getBankAccount() != null) {
			AccountValue.setValue(contractPayment.getBankAccount().getAccountNo());
			BankValue.setValue(contractPayment.getBankAccount().getBank().getCompanyName());
		} else {
			AccountValue.setValue("");
			BankValue.setValue("");
		}

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		if (contractPayment.getPaymentDueDate() != null)
			estimatePaymentDateValue.setValue(sdf.format(contractPayment.getPaymentDueDate()));
		else
			estimatePaymentDateValue.setValue("");

		if (contractPayment.getPaymentDate() != null)
			PaymentDateValue.setValue(sdf.format(contractPayment.getPaymentDate()));
		if (contractPayment.getCreateTime() != null)
			createTimeValue.setValue(sdf.format(contractPayment.getCreateTime()));
		else
			PaymentDateValue.setValue("");

		if (contractPayment.getCreateTime() != null)
			createTimeValue.setValue(sdf.format(contractPayment.getCreateTime()));
		else
			createTimeValue.setValue("");

		if (contractPayment.getDetail() != null) {
			detailValue.setValue(contractPayment.getDetail());
		} else {
			detailValue.setValue("");
		}
		if (contractPayment.getLc() != null)
			LCValue.setValue(contractPayment.getLc().getLcReference());
		else
			LCValue.setValue("");
		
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
        Contract contract = new Contract();
		
		int j = 1;
		for (ContractPaymentDetail paymentDetail : PaymentDetailList) {

			Object invoiceRef = null;
			ContractInvoice contractInvoice = paymentDetail.getContractInvoice();
			
			contract = contractInvoice.getContract();
			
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
			Label invoiceDetail = new Label(paymentDetail.getContractInvoice().getDetail());
			Label counterParty = new Label(paymentDetail.getContractInvoice().getCounterpartyId().getCompanyName());
			Label amount = new Label(df.format(paymentDetail.getContractInvoice().getAmount()));

			BigDecimal payment = contractPaymentDetailService
					.findTotalAmountByContractInvoice(paymentDetail.getContractInvoice());
			Label currency = new Label(paymentDetail.getContractInvoice().getCurrency().getName());
			Label payAmount = new Label(df.format(paymentDetail.getAmount()));
			Label invoiceId = new Label(paymentDetail.getContractInvoice().getId().toString());
			Label payRole = new Label(paymentDetail.getContractInvoice().getPaymentRole().getName());

			Label contractStatus;
			if(paymentDetail.getContractInvoice().getContract()!= null&&paymentDetail.getContractInvoice().getContract().getStatusId()!=null)
				 contractStatus = new Label(paymentDetail.getContractInvoice().getContract().getStatusId().getStatusName());
			else
				contractStatus = new Label();
			
			// 发票-费用-资源，是否有OBL Return事件
			Label oblStatus = new Label(StringConstants.OBL_PENDING);
			if (contractShipmentEventService.findByContractresourceAndEventId(
					contractCostService.findByInvoice(contractInvoice).get(0).getContractresource(),
					ItemEnum.getInstance().CONTRACT_EVENT_OBL_RETURN.getItem()).size() > 0) {
				oblStatus.setValue(StringConstants.OBL_RETURNED);
			}

			Object[] linesTypical = new Object[11];
			linesTypical[0] = invoiceId;
			linesTypical[1] = invoiceRef;
			linesTypical[2] = invoiceType;
			linesTypical[3] = counterParty;
			linesTypical[4] = invoiceDetail;
			linesTypical[5] = amount;
			linesTypical[6] = payAmount;
			linesTypical[7] = payRole;
			linesTypical[8] = currency;
			linesTypical[9] = oblStatus;
			linesTypical[10] = contractStatus;
			table.addItem(linesTypical, new Integer(j));
			j++;
		}
		table.setPageLength(table.getItemIds().size());

		
		/*
		 * // 初始化模版下载 ContractPaymentTemplate template =
		 * (ContractPaymentTemplate)
		 * context.getBean(ContractPaymentWordTemplate.class);
		 * template.initData(contractPayment,
		 * StringConstants.ContractPaymentWordTemplateName);
		 * 
		 * FileDownloader fileDownloader = new FileDownloader( new
		 * StreamResource(template, contractPayment.getPaymentRef() +
		 * "付款联系单.docx")); fileDownloader.extend(downloadFile);
		 */
		
		DownloaderUtil confirmationReceiptDownloader = new DownloaderUtil(wordTemplate,
				contractPayment.getPaymentRef() + "付款联系单.docx");
		confirmationReceiptDownloader.extend(downloadFile);
		
		downloadFile.addClickListener(e->{
			PaymentContact paymentContact = context.getBean(PaymentContact.class);
	
			try {
				// 根据合同数据以及模板文件，进行初始化
				if(contractPayment.getPaymentTerm()!=null && (contractPayment.getPaymentTerm().getId() == ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_TT.getId() ||
						contractPayment.getPaymentTerm().getId() == ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_BANKLOAN.getId()	
						|| contractPayment.getPaymentTerm().getId() == ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_CHEQUE.getId())){
					wordTemplate.initData(paymentContact.getConfig(contractPayment), StringConstants.ContractPaymentWordTemplateName);
				}else{
					wordTemplate.initData(paymentContact.getConfig(contractPayment), StringConstants.ContractLCPaymentWordTemplateName);
				}

			} catch (Exception e2) {
				e2.printStackTrace();
			}
		});
		// // 查询该显示该payment的附件 可下载。
		paymentEventFileContainer.removeAllItems();
		
		List<ContractEventFile> list = contractEventFileService.findByEventLinkTypeAndEventLinkId("Payment",
				contractPayment.getId());
		
		paymentEventFileContainer.addAll(list);

	}
}
