package com.bpt.activiti.view;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.activiti.view.template.PaymentContactTTTemplate;
import com.bpt.configure.FtpSource;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractPaymentDetail;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@Component
@UIScope
public class PaymentApproveView extends CustomComponent {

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
	private Table attachmentTable;
	private BeanItemContainer <ContractEventFile> paymentEventFileContainer;

	private ContractPaymentDetailService contractPaymentDetailService;
	
	private ContractEventFileService contractEventFileService;
	@Autowired
	private ApplicationContext context;
	
	public PaymentApproveView(@Autowired ApplicationContext context) {
		super(); // Set window caption

		contractPaymentDetailService = context.getBean(ContractPaymentDetailService.class);
		contractEventFileService = context.getBean(ContractEventFileService.class);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		// 表单布局
		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 6);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		Label PaymentRef = new Label(StringConstants.Payment_Ref);
		PaymentRef.addStyleName("erp-form-label");
		gridLayout.addComponent(PaymentRef, 0, 0);

		PaymentRefValue = new Label();
		gridLayout.addComponent(PaymentRefValue, 1, 0);

		Label CounterParty = new Label(StringConstants.COUNTER_PARTY);
		CounterParty.addStyleName("erp-form-label");
		gridLayout.addComponent(CounterParty, 2, 0);

		CounterpartyValue = new Label();
		gridLayout.addComponent(CounterpartyValue, 3, 0);

		Label Requestor = new Label(StringConstants.Requestor);
		Requestor.addStyleName("erp-form-label");
		gridLayout.addComponent(Requestor, 4, 0);
		OperationUserValue = new Label();
		gridLayout.addComponent(OperationUserValue, 5, 0);

		Label Amount = new Label(StringConstants.AMOUNT);
		Amount.addStyleName("erp-form-label");
		gridLayout.addComponent(Amount, 0, 1);
		AmountValue = new Label();
		gridLayout.addComponent(AmountValue, 1, 1);

		Label Currency = new Label(StringConstants.Currency);
		gridLayout.addComponent(Currency, 2, 1);
		Currency.addStyleName("erp-form-label");
		CurrencyValue = new Label();
		CurrencyValue.setEnabled(false);
		gridLayout.addComponent(CurrencyValue, 3, 1);

		Label PaymentTerms = new Label(StringConstants.Payment_Terms);
		PaymentTerms.addStyleName("erp-form-label");
		PaymentTermsValue = new Label();
		gridLayout.addComponent(PaymentTerms, 4, 1);
		gridLayout.addComponent(PaymentTermsValue, 5, 1);

		Label Bank = new Label(StringConstants.Bank);
		gridLayout.addComponent(Bank, 0, 2);
		Bank.addStyleName("erp-form-label");
		BankValue = new Label();
		gridLayout.addComponent(BankValue, 1, 2);

		Label Account = new Label(StringConstants.USER_ACCOUNT);
		Account.addStyleName("erp-form-label");
		gridLayout.addComponent(Account, 2, 2);
		AccountValue = new Label();
		gridLayout.addComponent(AccountValue, 3, 2);

		Label Status = new Label(StringConstants.STATUS);
		Status.addStyleName("erp-form-label");
		gridLayout.addComponent(Status, 4, 2);
		StatusValue = new Label();
		gridLayout.addComponent(StatusValue, 5, 2);

		Label estimatePaymentDate = new Label(StringConstants.Est_Payment_Date);
		estimatePaymentDate.addStyleName("erp-form-label");
		estimatePaymentDateValue = new Label();
		gridLayout.addComponent(estimatePaymentDate, 0, 3);
		gridLayout.addComponent(estimatePaymentDateValue, 1, 3);

		Label PaymentDate = new Label(StringConstants.Payment_Date);
		PaymentDate.addStyleName("erp-form-label");
		PaymentDateValue = new Label();
		gridLayout.addComponent(PaymentDate, 2, 3);
		gridLayout.addComponent(PaymentDateValue, 3, 3);

		Label RequestDate = new Label(StringConstants.Request_Date);
		RequestDate.addStyleName("erp-form-label");
		requestDateValue = new Label();
		gridLayout.addComponent(RequestDate, 4, 3);
		gridLayout.addComponent(requestDateValue, 5, 3);

		Label LCNo = new Label(StringConstants.LC_No);
		LCNo.addStyleName("erp-form-label");
		LCValue = new Label();
		gridLayout.addComponent(LCNo, 0, 4);
		gridLayout.addComponent(LCValue, 1, 4);

		Label detail = new Label(StringConstants.Detail);
		detail.addStyleName("erp-form-label");
		gridLayout.addComponent(detail, 2, 4);
		detailValue = new Label();
		gridLayout.addComponent(detailValue, 3, 4, 5, 4);

		Label invoiceDetail = new Label(StringConstants.Invoice_Detail);
		gridLayout.addComponent(invoiceDetail, 0, 5);

		mainLayout.addComponents(gridLayout);

		table = new Table();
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
		table.setWidth("90%");
		table.setVisibleColumns("invoiceId", "invoiceRef", "invoiceType", "counterParty", "invoiceDetail", "amount",
				"payAmount", "currency");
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
		attachmentTable.setWidth("90%");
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
				if(contractEventFile.getUpLoadUser()==null)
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
				if(contractEventFile.getUploadTime()==null)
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
				FileDownloader fileDownloader = new FileDownloader(
						new StreamResource(context.getBean(FtpSource.class, newName), oldname));
				fileDownloader.extend(downloadButton);
				
		
				operationLayout.addComponents(downloadButton);

				return operationLayout;
			}
		});

		attachmentTable.setVisibleColumns("fileName","upLoadUser", "uploadTime", "action");
		mainLayout.addComponent(attachmentTable);
		

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setCompositionRoot(panel);

	}

	public void initData(ContractPayment contractPayment) {
		DecimalFormat df = new DecimalFormat("##.###");
		List<ContractPaymentDetail> PaymentDetailList = contractPaymentDetailService.findByPayment(contractPayment);
		table.removeAllItems();

		AmountValue.setValue(df.format(contractPayment.getAmount()));

		if (contractPayment.getCurrency() != null) {
			CurrencyValue.setValue(contractPayment.getCurrency().getName());
		}

		PaymentRefValue.setValue(contractPayment.getPaymentRef());
		if (contractPayment.getCounterparty() != null)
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
			Label amount = new Label(NumberUtils.doubleToString(paymentDetail.getContractInvoice().getAmount()));

			Double payment = contractPaymentDetailService
					.findTotalAmountByContractInvoice(paymentDetail.getContractInvoice());
			Label currency = new Label(paymentDetail.getContractInvoice().getCurrency().getName());
			Label payAmount = new Label(NumberUtils.doubleToString(paymentDetail.getAmount()));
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

		// 初始化模版下载
		PaymentContactTTTemplate template = context.getBean(PaymentContactTTTemplate.class);
		template.initData(contractPayment, "PaymentContactTT.docx");

		String counterPartyCode = "";
		if (contractPayment.getCounterparty() != null)
			counterPartyCode = contractPayment.getCounterparty().getCompanyCode();
		FileDownloader fileDownloader = new FileDownloader(
				new StreamResource(template, counterPartyCode + "付款联系单TT.docx"));
		fileDownloader.extend(downloadFile);
		
		// // 查询该显示该payment的附件 可下载。
		attachmentTable.setPageLength(attachmentTable.getItemIds().size());
		paymentEventFileContainer.removeAllItems();
		
		List<ContractEventFile> list= contractEventFileService.findByEventLinkTypeAndEventLinkId("Payment",contractPayment.getId());
		paymentEventFileContainer.addAll(list);

	}
}
