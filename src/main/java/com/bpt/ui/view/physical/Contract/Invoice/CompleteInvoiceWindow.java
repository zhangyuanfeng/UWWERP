package com.bpt.ui.view.physical.Contract.Invoice;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractInvoiceOffset;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.NoticeType;
import com.bpt.entity.User;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceOffsetService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.FtpService;
import com.bpt.service.NoticeService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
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
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.Upload;
import com.vaadin.v7.ui.Upload.SucceededEvent;
import com.vaadin.v7.ui.Upload.SucceededListener;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
public class CompleteInvoiceWindow extends Window {

	private Label InvoiceRefValue;
	private Label CounterpartyValue;
	private Label InvoiceTypeValue;
	private Label AmountValue;
	private Label CurrencyValue;
	private Label StatusValue;
	private Label InvoiceDateValue;
	private Label detailValue;
	private Label percentageValue;
	private Label paymentRoleValue;
	private Label paymentModeValue;
	private DateField paymentDueDateValue;

	private ContractInvoiceService contractInvoiceService;
	private ContractInvoiceDetailService contractInvoiceDetailService;
	private ContractInvoiceOffsetService contractInvoiceOffsetService;
	private BeanItemContainer<ContractInvoiceOffset> linkInvoiceContainer;
	private NoticeService noticeService;
	private List<ContractInvoiceDetail> InvoiceDetailList;
	private List<ContractInvoiceOffset> InvoiceOffsetList;

	private Table table;
	private Table linkInvoiceTable;

	private Button submit;

	private int j;

	private ContractInvoice contractInvoice;

	// Upload File
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private Upload upload;
	private FtpFileReceiver receiver;
	private ContractShipmentEventService contractShipmentEventService;
	private ContractEventFileService contractEventFileService;
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();

	private InvoiceRefresh invoiceRefresh;
	private FtpService ftpService;
	private ContractCostService contractCostService;
	
	@Autowired
	private ApplicationConfiguration appConfig ;

	public CompleteInvoiceWindow(@Autowired ApplicationContext context, InvoiceRefresh invoiceRefresh) {
		super(); // Set window caption
		center();
		setWidth("1500px");

		this.invoiceRefresh = invoiceRefresh;
		ftpService = context.getBean(FtpService.class);
		contractInvoiceDetailService = context.getBean(ContractInvoiceDetailService.class);
		contractInvoiceOffsetService = context.getBean(ContractInvoiceOffsetService.class);
		contractInvoiceService = context.getBean(ContractInvoiceService.class);
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		contractEventFileService = context.getBean(ContractEventFileService.class);
		contractCostService = context.getBean(ContractCostService.class);
		noticeService = context.getBean(NoticeService.class);
		appConfig = context.getBean(ApplicationConfiguration.class);
		
		// 主布局panel
		// Panel panel = new Panel();
		// setContent(panel);
		setModal(true);
		setCaption(StringConstants.Browse);

		// 垂直布局放在Panel中
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setHeight("600px");
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		// mainLayout.setMargin(true);
		// panel.setContent(mainLayout);
		setContent(mainLayout);

		// 表单布局放在垂直布局中
		GridLayout gridLayout = new GridLayout(6, 4);
		mainLayout.addComponents(gridLayout);
		gridLayout.addStyleName("erp-form-view");
		// gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		Label InvoiceRef = new Label(StringConstants.Invoice_Ref);
		InvoiceRef.addStyleName("erp-control-label");
		InvoiceRefValue = new Label();
		InvoiceRefValue.addStyleName("erp-form-control");

		Label CounterParty = new Label(StringConstants.COUNTER_PARTY);
		CounterParty.addStyleName("erp-control-label");
		CounterpartyValue = new Label();
		CounterpartyValue.addStyleName("erp-form-control");

		Label InvoiceType = new Label(StringConstants.Invoice_Type);
		InvoiceType.addStyleName("erp-control-label");
		InvoiceTypeValue = new Label();
		InvoiceTypeValue.addStyleName("erp-form-control");

		Label percentageLabel = new Label(StringConstants.Percentage);
		percentageLabel.addStyleName("erp-control-label");
		percentageValue = new Label();
		percentageValue.addStyleName("erp-form-control");

		Label Amount = new Label(StringConstants.AMOUNT);
		Amount.addStyleName("erp-control-label");
		AmountValue = new Label();
		AmountValue.addStyleName("erp-form-control");

		Label Currency = new Label(StringConstants.Currency);
		Currency.addStyleName("erp-control-label");
		CurrencyValue = new Label();
		CurrencyValue.addStyleName("erp-form-control");

		Label Status = new Label(StringConstants.STATUS);
		Status.addStyleName("erp-control-label");
		StatusValue = new Label();
		StatusValue.addStyleName("erp-form-control");

		Label InvoiceDate = new Label(StringConstants.INVOICE_DATE);
		InvoiceDate.addStyleName("erp-control-label");
		InvoiceDateValue = new Label();
		InvoiceDateValue.addStyleName("erp-form-control");

		Label detail = new Label(StringConstants.Detail);
		detail.addStyleName("erp-control-label");
		detailValue = new Label();
		detailValue.addStyleName("erp-form-control");

		Label paymentRole = new Label(StringConstants.Payment_Role);
		paymentRole.addStyleName("erp-control-label");
		paymentRoleValue = new Label();
		paymentRoleValue.addStyleName("erp-form-control");

		Label paymentMode = new Label(StringConstants.PAYMENT_MODE);
		paymentMode.addStyleName("erp-control-label");
		paymentModeValue = new Label();
		paymentModeValue.addStyleName("erp-form-control");
		
		Label paymentDueDate = new Label(StringConstants.PAYMENT_DUE_DATE);
		paymentDueDate.addStyleName("erp-control-label");
		paymentDueDateValue = new DateField();
		paymentDueDateValue.setRequired(true);
		paymentDueDateValue.setRequiredError("Payment Due Date can not be null!");
		paymentDueDateValue.setDateFormat("yyyy-MM-dd");

		gridLayout.addComponent(InvoiceRef, 0, 0);
		gridLayout.addComponent(InvoiceRefValue, 1, 0);
		gridLayout.addComponent(CounterParty, 2, 0);
		gridLayout.addComponent(CounterpartyValue, 3, 0);
		gridLayout.addComponent(InvoiceType, 4, 0);
		gridLayout.addComponent(InvoiceTypeValue, 5, 0);
		gridLayout.addComponent(Amount, 0, 1);
		gridLayout.addComponent(AmountValue, 1, 1);
		gridLayout.addComponent(Currency, 2, 1);
		gridLayout.addComponent(CurrencyValue, 3, 1);
		gridLayout.addComponent(Status, 4, 1);
		gridLayout.addComponent(StatusValue, 5, 1);

		gridLayout.addComponent(percentageLabel, 0, 2);
		gridLayout.addComponent(percentageValue, 1, 2);
		gridLayout.addComponent(paymentMode, 2, 2);
		gridLayout.addComponent(paymentModeValue, 3, 2);
		gridLayout.addComponent(paymentRole, 4, 2);
		gridLayout.addComponent(paymentRoleValue, 5, 2);

		gridLayout.addComponent(InvoiceDate, 0, 3);
		gridLayout.addComponent(InvoiceDateValue, 1, 3);
		gridLayout.addComponent(detail, 2, 3);
		gridLayout.addComponent(detailValue, 3, 3);
		gridLayout.addComponent(paymentDueDate, 4, 3);
		gridLayout.addComponent(paymentDueDateValue, 5, 3);

		// 关联发票
		GridLayout costGridLayout = new GridLayout(6, 1);
		mainLayout.addComponents(costGridLayout);
		costGridLayout.setSpacing(true);
		costGridLayout.setWidth("100%");

		Label costDetail = new Label(StringConstants.Cost_Detail);
		costGridLayout.addComponent(costDetail, 0, 0);

		table = new Table();
		table.setWidth("100%");
		table.addStyleName("erp-table erp-table-striped");
		table.setColumnHeader("contractRef", StringConstants.CONTRACT_REFERENCE);
		table.setColumnHeader("resrouceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("costId", StringConstants.Cost_ID);
		table.setColumnHeader("costType", StringConstants.Cost_Type);
		table.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("costDetail", StringConstants.Cost_Detail);
		table.setColumnHeader("amount", StringConstants.Total_Amount);
		table.setColumnHeader("balAmount", StringConstants.Bal_Amount);
		table.setColumnHeader("payAmount", StringConstants.Pay_Amount);
		table.setColumnHeader("currency", StringConstants.Currency);

		table.addContainerProperty("contractRef", Label.class, null);
		table.addContainerProperty("resrouceRef", Label.class, null);
		table.addContainerProperty("costType", Label.class, null);
		table.addContainerProperty("counterParty", Label.class, null);
		table.addContainerProperty("costDetail", Label.class, null);
		table.addContainerProperty("balAmount", Label.class, null);
		table.addContainerProperty("amount", Label.class, null);
		table.addContainerProperty("payAmount", Label.class, null);
		table.addContainerProperty("currency", Label.class, null);
		table.addContainerProperty("costId", Label.class, null);

		table.setVisibleColumns("contractRef", "resrouceRef", "costId", "costType", "counterParty", "costDetail",
				"amount", "balAmount", "payAmount", "currency");
		mainLayout.addComponent(table);

		// 关联发票
		GridLayout linkInvoiceGridLayout = new GridLayout(6, 1);
		mainLayout.addComponents(linkInvoiceGridLayout);
		linkInvoiceGridLayout.setSpacing(true);
		linkInvoiceGridLayout.setWidth("100%");

		Label linkVoice = new Label(StringConstants.Link_Invoice);
		linkInvoiceGridLayout.addComponent(linkVoice, 0, 0);

		// 关联发票的表格
		linkInvoiceTable = buildLinkInvoiceTable();
		mainLayout.addComponent(linkInvoiceTable);

		VerticalLayout rightlayout = new VerticalLayout();
		rightlayout.setSpacing(true);

		Label name = new Label(StringConstants.Attachment_upload);

		receiver = new FtpFileReceiver();

		upload = new Upload(null, receiver);
		upload.addStyleName("erp-primary");
		// 已经选择上传的文件
		// tagLayout = new VerticalLayout();
		// tagLayout.setSpacing(true);

		/**
		 * 文件表格展示
		 */
		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setPageLength(7);
		table.setWidth("100%");

		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		table.setContainerDataSource(contractEventFileContainer);
		table.setColumnHeader("fileName", StringConstants.FILE_NAME);
		table.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		table.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.setWidth("100%");
		table.addGeneratedColumn("upLoadUser", new ColumnGenerator() {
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
		table.addGeneratedColumn("uploadTime", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if (contractEventFile.getUploadTime() == null)
					return null;
				else
					return new Label(sdf.format(contractEventFile.getUploadTime()));
			}
		});
		table.addGeneratedColumn("action", new ColumnGenerator() {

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
		table.setVisibleColumns("fileName", "upLoadUser", "uploadTime", "action");
		rightlayout.addComponents(name, upload, table);
		// 添加左、右布局
		mainLayout.addComponents(rightlayout);
		// 点击上传
		upload.addSucceededListener(new SucceededListener() {

			@Override
			public void uploadSucceeded(SucceededEvent event) {

				// create object
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile.setFileName(receiver.getOldName());
				contractEventFile.setFileLocation(receiver.getNewName());
				contractEventFile.setEventLinkType("Invoice");
				contractEventFile.setEventLinkId(contractInvoice.getId());
				contractEventFile.setUploadTime(new Date());
				contractEventFile.setUpLoadUser(getCurrentUser());
				if (!contractEventFile.getFileName().equals("") && contractEventFile.getFileName() != null) {

					try {
						ftpService.storeFile("EventFile", receiver.getNewName(),
								new ByteArrayInputStream(receiver.getFos().toByteArray()));
						contractEventFileList.add(contractEventFile);
						contractEventFileContainer.removeAllItems();
						contractEventFileContainer.addAll(contractEventFileList);
					} catch (Exception e) {
						NotificationUtil.error(e.getMessage());
					}		
				} else {
					NotificationUtil.error("Please select the correct file upload ");
				}

			}
		});

		// 提交
		HorizontalLayout ActionLayout = new HorizontalLayout();
		mainLayout.addComponent(ActionLayout);
		mainLayout.setComponentAlignment(ActionLayout, Alignment.MIDDLE_CENTER);

		submit = new Button("Complete Issue Invoice");
		submit.addStyleName("erp-btn erp-dark erp-mr-5");

		ActionLayout.addComponent(submit);
		ActionLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

	}

	private Table buildLinkInvoiceTable() {
		linkInvoiceTable = new Table();
		linkInvoiceTable.addStyleName("erp-table erp-table-striped");
		linkInvoiceTable.setWidth("100%");

		linkInvoiceContainer = new BeanItemContainer<ContractInvoiceOffset>(ContractInvoiceOffset.class);
		linkInvoiceTable.setContainerDataSource(linkInvoiceContainer);
		linkInvoiceTable.setPageLength(linkInvoiceTable.size());

		linkInvoiceTable.setColumnHeader("invoiceRef", StringConstants.Invoice_Ref);
		linkInvoiceTable.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		linkInvoiceTable.setColumnHeader("status", StringConstants.STATUS);
		linkInvoiceTable.setColumnHeader("amount", StringConstants.AMOUNT);
		linkInvoiceTable.setColumnHeader("currency", StringConstants.Currency);
		linkInvoiceTable.setColumnHeader("detail", StringConstants.Detail);

		linkInvoiceTable.addGeneratedColumn("invoiceRef", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractInvoice contractInvoice = ((ContractInvoiceOffset) itemId).getLinkContractInvoice();
				if (contractInvoice.getInvoiceRef() == null)
					return null;
				return new Label(contractInvoice.getInvoiceRef());
			}
		});
		linkInvoiceTable.addGeneratedColumn("counterParty", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractInvoice contractInvoice = ((ContractInvoiceOffset) itemId).getLinkContractInvoice();
				if (contractInvoice.getCounterpartyId() == null)
					return null;
				return new Label(contractInvoice.getCounterpartyId().getCompanyCode());
			}
		});
		linkInvoiceTable.addGeneratedColumn("status", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractInvoice contractInvoice = ((ContractInvoiceOffset) itemId).getLinkContractInvoice();
				if (contractInvoice.getInvoiceStatusId() == null)
					return null;
				return new Label(contractInvoice.getInvoiceStatusId().getName());
			}
		});
		linkInvoiceTable.addGeneratedColumn("amount", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractInvoice contractInvoice = ((ContractInvoiceOffset) itemId).getLinkContractInvoice();
				DecimalFormat df = new DecimalFormat("######0.00");
				if (contractInvoice.getCurrency() == null)
					return null;
				return new Label(df.format(contractInvoice.getAmount()));
			}
		});
		linkInvoiceTable.addGeneratedColumn("currency", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractInvoice contractInvoice = ((ContractInvoiceOffset) itemId).getLinkContractInvoice();
				if (contractInvoice.getCurrency() == null)
					return null;
				return new Label(contractInvoice.getCurrency().getName());
			}
		});
		linkInvoiceTable.addGeneratedColumn("detail", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractInvoice contractInvoice = ((ContractInvoiceOffset) itemId).getLinkContractInvoice();
				if (contractInvoice.getDetail() == null)
					return null;
				return new Label(contractInvoice.getDetail());
			}
		});

		linkInvoiceTable.setVisibleColumns("invoiceRef", "counterParty", "status", "amount", "currency", "detail");
		return linkInvoiceTable;
	}

	public void initEditData(ContractInvoice contractInvoice) {
		this.contractInvoice = contractInvoice;
		InvoiceDetailList = contractInvoiceDetailService.findByContractInvoice(contractInvoice);
		InvoiceOffsetList = contractInvoiceOffsetService.findByContractInvoice(contractInvoice);

		linkInvoiceContainer.removeAllItems();
		linkInvoiceContainer.addAll(InvoiceOffsetList);

		DecimalFormat df = new DecimalFormat("####,##0.00");
		if (contractInvoice.getAmount() != null) {
			AmountValue.setValue(df.format(contractInvoice.getAmount()));
		} else {
			AmountValue.setValue("");
		}

		if (contractInvoice.getPercentage() != null) {
			percentageValue.setValue(df.format(contractInvoice.getPercentage()));
		}
		if (contractInvoice.getPaymentRole() != null) {
			paymentRoleValue.setValue(contractInvoice.getPaymentRole().getName());
		}
		if (contractInvoice.getPaymentMode() != null) {
			paymentModeValue.setValue(contractInvoice.getPaymentMode().getName());
		}
		InvoiceTypeValue.setValue(contractInvoice.getInvoiceType().getName());

		j = 1;
		for (ContractInvoiceDetail invoiceDetail : InvoiceDetailList) {
			Label contractRef = new Label(invoiceDetail.getContractCost().getContract().getContractId());
			Contractresource contractresource = invoiceDetail.getContractCost().getContractresource();
			Label resourceRef;
			if (contractresource != null) {
				resourceRef = new Label(invoiceDetail.getContractCost().getContractresource().getResourceRef());
			} else {
				resourceRef = new Label(invoiceDetail.getContractCost().getContract().getContractId());
			}
			Label costType = new Label(invoiceDetail.getContractCost().getCostType().getName());
			Label costDetail = new Label(invoiceDetail.getContractCost().getDetail());
			Label counterParty = new Label(invoiceDetail.getContractCost().getCompany().getCompanyCode());
			Label amount = new Label(NumberUtils.bigDecimalToString(invoiceDetail.getContractCost().getAmount()));

			BigDecimal bal = invoiceDetail.getContractCost().getAmount().subtract(
					contractInvoiceDetailService.findTotalInvoiceAmountByContractCost(invoiceDetail.getContractCost()));
			Label balAmount = new Label(NumberUtils.bigDecimalToString(bal));
			Label currency = new Label(invoiceDetail.getContractCost().getCurrency().getName());
			Label payAmount = new Label(NumberUtils.bigDecimalToString(invoiceDetail.getAmount()));
			Label costId = new Label(invoiceDetail.getContractCost().getId().toString());

			Object[] linesTypical = new Object[10];
			linesTypical[0] = contractRef;
			linesTypical[1] = resourceRef;
			linesTypical[2] = costId;
			linesTypical[3] = costType;
			linesTypical[5] = costDetail;
			linesTypical[4] = counterParty;
			linesTypical[6] = amount;
			linesTypical[7] = balAmount;
			linesTypical[8] = payAmount;
			linesTypical[9] = currency;
			table.addItem(linesTypical, new Integer(j));
			j++;
		}
		table.setPageLength(table.getItemIds().size());

		BigDecimal amount = contractInvoice.getAmount();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		// AmountValue.setValue(amount.toString());
		InvoiceRefValue.setValue(contractInvoice.getInvoiceRef());
		// CounterpartyValue.setValue(contractInvoice.getCounterpartyId());
		StatusValue.setValue(contractInvoice.getInvoiceStatusId().getName());
		if (contractInvoice.getCreateDate() != null)
			InvoiceDateValue.setValue(sdf.format(contractInvoice.getCreateDate()));
		if (contractInvoice.getCurrency() != null)
			CurrencyValue.setValue(contractInvoice.getCurrency().getName());
		if (contractInvoice.getDetail() != null) {
			detailValue.setValue(contractInvoice.getDetail());
		}
		if (contractInvoice.getPaymentDueDate() != null) {
			paymentDueDateValue.setValue(contractInvoice.getPaymentDueDate());
		}

		if (contractInvoice.getCounterpartyId() != null) {
			setCounterParty();
		}

		contractEventFileContainer.removeAllItems();
		List<ContractEventFile> list = contractEventFileService.findByEventLinkTypeAndEventLinkId("Invoice",
				contractInvoice.getId());
		contractEventFileList.addAll(list);
		contractEventFileContainer.addAll(contractEventFileList);

		submit.addClickListener(e -> {
			List<String> companyList = appConfig.getEquivalentIntLe();
			Company counterparty = contractInvoice.getCounterpartyId();
			
			if(paymentDueDateValue.getValue()==null && !companyList.contains(counterparty.getCompanyCode())){
				NotificationUtil.error("Payment Due Date can not be null");
				return;
			}
			
			List<Contract> contractList = new Vector<Contract>();

			for (ContractInvoiceDetail invoiceDetail : InvoiceDetailList) {
				Contract costContract = invoiceDetail.getContractCost().getContract();
				if (!contractList.contains(costContract)) {
					contractList.add(costContract);
				}
			}
			ContractShipmentEvent contractShipmentEventt = null;
			for (ContractEventFile contractEventFile : contractEventFileList) {
				contractShipmentEventt = contractEventFile.getContractShipmentEvent();
			}

			for (Contract contract : contractList) {
				if (contractShipmentEventt == null) {
					ContractShipmentEvent contractShipmentEvent = new ContractShipmentEvent();
					contractShipmentEvent.setContract(contract);
					Item docGenerate = new Item();
					docGenerate.setId(ItemConstants.ITEM_DOC_GENERATE);
					contractShipmentEvent.setEventId(docGenerate);
					contractShipmentEvent.setEventName("Invoice " + contractInvoice.getInvoiceRef() + " File Upload");
					contractShipmentEvent.setEventTime(new Date());
					contractShipmentEventService.save(contractShipmentEvent, contractEventFileList);
				} else {
					contractShipmentEventService.save(contractShipmentEventt, contractEventFileList);
				}
			}

			Item completedStatus = new Item();
			completedStatus.setId(ItemConstants.ITEM_INVOICE_COMPLETED);
			contractInvoice.setInvoiceStatusId(completedStatus);
			contractInvoice.setPaymentDueDate(paymentDueDateValue.getValue());
			contractInvoiceService.save(contractInvoice);

			// 发票完成的时候，如果关联的费用状态不是完成状态，则自动将其费用调整为完成状态
			Item costConfirmStatus = ItemEnum.getInstance().COST_STATUS_CONFIRM.getItem();
			for (ContractInvoiceDetail invoiceDetail : InvoiceDetailList) {
				ContractCost cost = invoiceDetail.getContractCost();
				if (!cost.getStatus().equals(costConfirmStatus)) {
					cost.setStatus(costConfirmStatus);
					contractCostService.save(cost);
				}
			}
			
			//撤销通知
			NoticeType noticeType = new NoticeType();
			noticeType.setId(1);
			noticeService.revokeByNoticeTypeAndNoticeDataId(noticeType, contractInvoice.getId());

			commitAfter();
		});
	}

	// 提交后关闭
	public void commitAfter() {
		close();
		invoiceRefresh.refresh();
	}

	// 控制当前发票的交易单位
	private void setCounterParty() {
		Company company = null;
		if (InvoiceDetailList.size() != 0) {
			ContractInvoiceDetail detail = InvoiceDetailList.get(0);
			company = detail.getContractCost().getCompany();
		} else {
			if (InvoiceOffsetList.size() != 0) {
				ContractInvoiceOffset offset = InvoiceOffsetList.get(0);
				company = offset.getLinkContractInvoice().getCounterpartyId();
			}
		}

		if (company != null)
			CounterpartyValue.setValue(company.getCompanyCode());
	}

	private void deleteFile(ContractEventFile contractEventFile) {
		try {
			ftpService.deleteFile("EventFile", contractEventFile.getFileLocation());
		} catch (Exception e) {
			NotificationUtil.error(e.getMessage());
			return;
		}
		if (contractEventFile.getId() != null) {

			contractEventFileService.delete(contractEventFile);
		}
		// 从set中删除
		contractEventFileList.remove(contractEventFile);
		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileList);
		table.setPageLength(table.getItemIds().size());
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
