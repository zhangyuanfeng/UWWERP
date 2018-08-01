package com.bpt.ui.view.physical.Contract.Invoice;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractInvoiceOffset;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceOffsetService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.FtpService;
import com.bpt.service.LCResourceService;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.physical.Contract.Cost.BrowseContractCostWindow;
import com.bpt.ui.view.physical.Contract.Cost.ComodityCostWindows;
import com.bpt.ui.view.physical.Contract.Invoice.template.InvoiceADApprove;
import com.bpt.ui.view.physical.Contract.Invoice.template.InvoiceCIpprove;
import com.bpt.ui.view.physical.Contract.Invoice.template.InvoiceDNpprove;
import com.bpt.ui.view.physical.Contract.Invoice.template.InvoiceFApprove;
import com.bpt.ui.view.physical.Contract.Invoice.template.InvoicePAApprove;
import com.bpt.ui.view.physical.Contract.Invoice.template.InvoicePApprove;
import com.bpt.util.DownloaderUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.ObjectUtils;
import com.bpt.util.StringUtils;
import com.bpt.util.downloader.StreamSourceAsExcelTemplate;
import com.bpt.util.downloader.WaterRemarkContract;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.ui.AbstractComponent;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.OptionGroup;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
public class ViewContractInvoiceWindow extends Window {

	private Label InvoiceRefValue;
	private Label CounterpartyValue;
	private Label InvoiceTypeValue;
	private Label AmountValue;
	private Label CurrencyValue;
	private Label StatusValue;
	private Label InvoiceDateValue;
	private Label detailValue;
	private Label paymentRoleValue;
	private Label percentageValue;
	private Label createUserValue;
	private Label updateUserValue;
	private Label supplierInvoiceNumber;
	private Label supplierInvoiceNumberValue;

	private Label paymentModeValue;
	private Label needFDValue;
	
	private Label paymentDueDateValue;

	private VerticalLayout rightlayout;

	private ContractInvoiceDetailService contractInvoiceDetailService;
	private ContractInvoiceOffsetService contractInvoiceOffsetService;

	private ContractShipmentEventService contractShipmentEventService;
	private LCResourceService lcResourceService;
	private ContractEventFileService contractEventFileService;

	private BeanItemContainer<ContractInvoiceOffset> linkInvoiceContainer;
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private BeanItemContainer<ContractEventFile> blEventFileContainer;

	private List<ContractInvoiceDetail> InvoiceDetailList;
	private List<ContractInvoiceOffset> InvoiceOffsetList;

	private Table table;
	private Table linkInvoiceTable;
	private Table fileTable;

	private CssLayout actionLayout;

	private int j;

	private ApplicationContext context;

	private FtpService ftpService;

	public ViewContractInvoiceWindow(@Autowired ApplicationContext context, InvoiceRefresh invoiceRefresh) {
		super(); // Set window caption
		center();
		setWidth("1500");
		this.context = context;

		contractInvoiceDetailService = context.getBean(ContractInvoiceDetailService.class);
		contractInvoiceOffsetService = context.getBean(ContractInvoiceOffsetService.class);
		ftpService = context.getBean(FtpService.class);
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		contractEventFileService = context.getBean(ContractEventFileService.class);
		lcResourceService = context.getBean(LCResourceService.class);
		contractEventFileService = context.getBean(ContractEventFileService.class);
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
		setContent(mainLayout);

		HorizontalLayout horizontalLayout = new HorizontalLayout();
		mainLayout.addComponent(horizontalLayout);
		horizontalLayout.setWidth("100%");

		// 基础信息
		VerticalLayout mainInfo = buildMainInfo();
		horizontalLayout.addComponents(mainInfo);
		horizontalLayout.setExpandRatio(mainInfo, 3.0f);

		// 三证下载
		rightlayout = buildRightlayout();
		horizontalLayout.addComponents(rightlayout);
		horizontalLayout.setExpandRatio(rightlayout, 1.0f);

		rightlayout.setVisible(false);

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
		table.setColumnHeader("contractRef", StringConstants.CONTRACT_REF);
		table.setColumnHeader("resrouceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("costId", StringConstants.Cost_ID);
		table.setColumnHeader("costType", StringConstants.Cost_Type);
		table.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		table.setColumnHeader("costDetail", StringConstants.Cost_Detail);
		table.setColumnHeader("paymentRole", StringConstants.Payment_Role);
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
		table.addContainerProperty("paymentRole", Label.class, null);
		table.addContainerProperty("amount", Label.class, null);
		table.addContainerProperty("payAmount", Label.class, null);
		table.addContainerProperty("currency", Label.class, null);
		table.addContainerProperty("costId", AbstractComponent.class, null);

		table.setVisibleColumns("contractRef", "resrouceRef", "costId", "costType", "counterParty", "costDetail",
				"paymentRole", "amount", "balAmount", "payAmount", "currency");

		mainLayout.addComponent(table);

		needFDValue = new Label();
		mainLayout.addComponent(needFDValue);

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

		// 关联下载文件
		fileTable = buildFileTable();
		mainLayout.addComponent(fileTable);

		// 提交
		actionLayout = new CssLayout();
		actionLayout.addStyleName("erp-mb-15");
		actionLayout.setWidth("100%");
		mainLayout.addComponent(actionLayout);
	}

	private VerticalLayout buildMainInfo() {
		VerticalLayout leftlayout = new VerticalLayout();

		Label name = new Label("Invoice Info");
		leftlayout.addComponent(name);

		GridLayout mainInfo = new GridLayout(6, 5);
		leftlayout.addComponent(mainInfo);

		mainInfo.addStyleName("erp-form-view");
		mainInfo.setWidth("100%");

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

		Label createUser = new Label(StringConstants.CREATE_USER);
		createUser.addStyleName("erp-control-label");
		createUserValue = new Label();
		createUserValue.addStyleName("erp-form-control");

		Label updateUser = new Label(StringConstants.UPDATE_USER);
		updateUser.addStyleName("erp-control-label");
		updateUserValue = new Label();
		updateUserValue.addStyleName("erp-form-control");

		supplierInvoiceNumber = new Label(StringConstants.SUPPLIER_INVOICE_NUMBER);
		supplierInvoiceNumber.addStyleName("erp-control-label");
		supplierInvoiceNumber.setVisible(false);
		supplierInvoiceNumberValue = new Label();
		supplierInvoiceNumberValue.addStyleName("erp-form-control");
		supplierInvoiceNumberValue.setVisible(false);

		Label paymentMode = new Label(StringConstants.PAYMENT_MODE);
		paymentMode.addStyleName("erp-control-label");
		paymentModeValue = new Label();
		paymentModeValue.addStyleName("erp-form-control");
		
		Label paymentDueDate = new Label(StringConstants.PAYMENT_DUE_DATE);
		paymentDueDate.addStyleName("erp-control-label");
		paymentDueDateValue = new Label();
		paymentDueDateValue.addStyleName("erp-form-control");

		mainInfo.addComponent(InvoiceRef, 0, 0);
		mainInfo.addComponent(InvoiceRefValue, 1, 0);
		mainInfo.addComponent(CounterParty, 2, 0);
		mainInfo.addComponent(CounterpartyValue, 3, 0);
		mainInfo.addComponent(InvoiceType, 4, 0);
		mainInfo.addComponent(InvoiceTypeValue, 5, 0);
		mainInfo.addComponent(Amount, 0, 1);
		mainInfo.addComponent(AmountValue, 1, 1);
		mainInfo.addComponent(Currency, 2, 1);
		mainInfo.addComponent(CurrencyValue, 3, 1);
		mainInfo.addComponent(Status, 4, 1);
		mainInfo.addComponent(StatusValue, 5, 1);

		mainInfo.addComponent(percentageLabel, 0, 2);
		mainInfo.addComponent(percentageValue, 1, 2);
		mainInfo.addComponent(paymentMode, 2, 2);
		mainInfo.addComponent(paymentModeValue, 3, 2);
		mainInfo.addComponent(paymentRole, 4, 2);
		mainInfo.addComponent(paymentRoleValue, 5, 2);

		mainInfo.addComponent(InvoiceDate, 0, 3);
		mainInfo.addComponent(InvoiceDateValue, 1, 3);
		mainInfo.addComponent(createUser, 2, 3);
		mainInfo.addComponent(createUserValue, 3, 3);
		mainInfo.addComponent(updateUser, 4, 3);
		mainInfo.addComponent(updateUserValue, 5, 3);

		mainInfo.addComponent(supplierInvoiceNumber, 0, 4);
		mainInfo.addComponent(supplierInvoiceNumberValue, 1, 4);

		mainInfo.addComponent(detail, 2, 4);
		mainInfo.addComponent(detailValue, 3, 4);
		mainInfo.addComponent(paymentDueDate, 4, 4);
		mainInfo.addComponent(paymentDueDateValue, 5, 4);

		return leftlayout;
	}

	private VerticalLayout buildRightlayout() {
		VerticalLayout rightlayout = new VerticalLayout();
		rightlayout.setWidth("100%");

		Label name = new Label("Three Cert. Download");

		/**
		 * 文件表格展示
		 */
		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setPageLength(3);
		table.setWidth("100%");

		blEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		table.setContainerDataSource(blEventFileContainer);

		table.setColumnHeader("fileName", StringConstants.FILE_NAME);
		table.setColumnHeader("fileDescription", StringConstants.File_Description);
		table.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		table.setColumnHeader("action", StringConstants.ACTION);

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

		table.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				// Download Button
				Button downloadButton = new Button(FontAwesome.DOWNLOAD);
				downloadButton.addClickListener(e -> {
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
				});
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

		table.setVisibleColumns("fileName", "fileDescription", "upLoadUser", "action");

		rightlayout.addComponents(name, table);

		return rightlayout;
	}

	private Table buildFileTable() {
		fileTable = new Table();
		// fileTable.setVisible(false);
		fileTable.addStyleName("erp-table erp-table-striped");
		fileTable.setPageLength(5);
		fileTable.setWidth("100%");
		// Right

		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		fileTable.setContainerDataSource(contractEventFileContainer);

		fileTable.setColumnHeader("fileName", StringConstants.FILE_NAME);
		fileTable.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		fileTable.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);
		fileTable.setColumnHeader("eventName", StringConstants.Contract_Event);
		fileTable.setColumnHeader("eventLinkType", StringConstants.Event_Type);
		fileTable.setColumnHeader("action", StringConstants.ACTION);

		fileTable.setWidth("100%");

		fileTable.addGeneratedColumn("upLoadUser", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if (contractEventFile.getUpLoadUser() == null)
					return null;
				else
					return new Label(contractEventFile.getUpLoadUser().getUserid());
			}
		});

		fileTable.addGeneratedColumn("eventName", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;

				if (contractEventFile.getContractShipmentEvent() == null
						|| contractEventFile.getContractShipmentEvent().getEventId() == null)
					return "";
				else
					return new Label(contractEventFile.getContractShipmentEvent().getEventId().getName());
			}
		});
		fileTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				// Download Button
				Button downloadButton = new Button(FontAwesome.DOWNLOAD);
				downloadButton.addClickListener(e -> {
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
				});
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
		fileTable.setVisibleColumns("fileName", "upLoadUser", "uploadTime", "eventName", "eventLinkType", "action");
		return fileTable;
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
		linkInvoiceTable.setColumnHeader("paymentRole", StringConstants.Payment_Role);
		linkInvoiceTable.setColumnHeader("status", StringConstants.STATUS);
		linkInvoiceTable.setColumnHeader("amount", StringConstants.AMOUNT);
		linkInvoiceTable.setColumnHeader("offsetamount", StringConstants.Offset_Amount);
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
				return new Label(contractInvoice.getCounterpartyId().getCompanyName());
			}
		});
		linkInvoiceTable.addGeneratedColumn("paymentRole", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractInvoice contractInvoice = ((ContractInvoiceOffset) itemId).getLinkContractInvoice();
				if (contractInvoice.getPaymentRole() == null)
					return null;
				return new Label(contractInvoice.getPaymentRole().getName());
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
				if (contractInvoice.getAmount() == null)
					return null;
				return new Label(df.format(contractInvoice.getAmount()));
			}
		});

		linkInvoiceTable.addGeneratedColumn("offsetamount", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractInvoiceOffset contractInvoiceOffset = ((ContractInvoiceOffset) itemId);
				DecimalFormat df = new DecimalFormat("######0.00");
				if (contractInvoiceOffset.getAmount() == null)
					return null;
				return new Label(df.format(contractInvoiceOffset.getAmount()));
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

		linkInvoiceTable.setVisibleColumns("invoiceRef", "counterParty", "paymentRole", "status", "amount",
				"offsetamount", "currency", "detail");
		return linkInvoiceTable;
	}

	// liulan
	public void initEditData(ContractInvoice contractInvoice) {
		InvoiceDetailList = contractInvoiceDetailService.findByContractInvoice(contractInvoice);
		InvoiceOffsetList = contractInvoiceOffsetService.findByContractInvoice(contractInvoice);

		linkInvoiceContainer.removeAllItems();
		linkInvoiceContainer.addAll(InvoiceOffsetList);

		DecimalFormat df = new DecimalFormat("###,###,###,##0.00");

		Contract contractBuy = null;

		j = 1;
		for (ContractInvoiceDetail invoiceDetail : InvoiceDetailList) {
			if (invoiceDetail.getContractCost() == null) {
				continue;
			}

			ContractCost contractCost = invoiceDetail.getContractCost();

			if (contractCost.getContract() != null) {
				if (contractCost.getContract().getRoleId() == null || contractCost.getContract().getRoleId().getId()
						.intValue() != ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getId()) {
					contractBuy = contractCost.getContract();
				}
			}

			Label contractRef = new Label(contractCost.getContract().getContractId());

			Contractresource contractresource = contractCost.getContractresource();
			Label resourceRef;
			if (contractresource != null) {
				resourceRef = new Label(invoiceDetail.getContractCost().getContractresource().getResourceRef());
			} else {
				resourceRef = new Label(invoiceDetail.getContractCost().getContract().getContractId());
			}

			Label costType = new Label(contractCost.getCostType().getName());

			Label paymentRole = new Label();
			if (contractCost.getPaymentRole() != null) {
				paymentRole.setValue(contractCost.getPaymentRole().getName());
			}

			Label costDetail = new Label(contractCost.getDetail());
			Label counterParty = new Label(contractCost.getCompany().getCompanyName());

			BigDecimal amountValue = contractCost.getAmount() == null ? new BigDecimal("0") : contractCost.getAmount();
			Label amount = new Label(df.format(amountValue));

			BigDecimal bal = contractCost.getAmount()
					.subtract(contractInvoiceDetailService.findTotalInvoiceAmountByContractCost(contractCost));
			Label balAmount = new Label(df.format(bal));

			Label currency = new Label(contractCost.getCurrency().getName());

			BigDecimal payAmountValue = invoiceDetail.getAmount() == null ? new BigDecimal("0")
					: invoiceDetail.getAmount();
			Label payAmount = new Label(df.format(payAmountValue));

			Object costId = null;
			Button btn = new Button(contractCost.getId().toString());
			btn.addStyleName("link erp-txt-blue");
			btn.addClickListener(e -> {
				if (contractCost.getCostType().getItemGroup().getId() == ItemConstants.GROUP_COMODITY_COST_TYPE) {
					ComodityCostWindows browseContractCostWindow = context.getBean(ComodityCostWindows.class);
					browseContractCostWindow.setWidth("1500");
					browseContractCostWindow.initData(contractCost);
					UI.getCurrent().addWindow(browseContractCostWindow);
				} else if (contractCost.getCostType().getItemGroup().getId() == ItemConstants.GROUP_OTHER_COST_TYPE) {
					BrowseContractCostWindow browseContractCostWindow = context.getBean(BrowseContractCostWindow.class);
					browseContractCostWindow.setWidth("1500");
					browseContractCostWindow.initBrowseData(contractCost);
					UI.getCurrent().addWindow(browseContractCostWindow);
				}
			});
			costId = btn;

			Object[] linesTypical = new Object[11];
			linesTypical[0] = contractRef;
			linesTypical[1] = resourceRef;
			linesTypical[2] = costId;
			linesTypical[3] = costType;
			linesTypical[5] = costDetail;
			linesTypical[4] = counterParty;
			linesTypical[5] = costDetail;
			linesTypical[6] = paymentRole;
			linesTypical[7] = amount;
			linesTypical[8] = balAmount;
			linesTypical[9] = payAmount;
			linesTypical[10] = currency;

			table.addItem(linesTypical, new Integer(j));
			j++;
		}
		table.setPageLength(table.getItemIds().size());

		if (contractBuy == null && InvoiceDetailList.size() > 0 && contractInvoice.getInvoiceType() != null
				&& contractInvoice.getInvoiceType().getId().intValue() == ItemEnum.getInstance().INV_TYPE_PROVISIONAL
						.getId()) {
			rightlayout.setVisible(true);
		}

		BigDecimal amount = contractInvoice.getAmount();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		// AmountValue.setValue(amount.toString());
		InvoiceRefValue.setValue(contractInvoice.getInvoiceRef());
		if (contractInvoice.getInvoiceType() != null)
			InvoiceTypeValue.setValue(contractInvoice.getInvoiceType().getName());
		// CounterpartyValue.setValue(contractInvoice.getCounterpartyId());
		StatusValue.setValue(contractInvoice.getInvoiceStatusId().getName());
		if (contractInvoice.getCreateDate() != null)
			InvoiceDateValue.setValue(sdf.format(contractInvoice.getCreateDate()));
		if (contractInvoice.getCurrency() != null)
			CurrencyValue.setValue(contractInvoice.getCurrency().getName());
		if (contractInvoice.getDetail() != null) {
			detailValue.setValue(contractInvoice.getDetail());
		}
		if (contractInvoice.getPaymentRole() != null) {
			paymentRoleValue.setValue(contractInvoice.getPaymentRole().getName());
		}
		if (contractInvoice.getPercentage() != null) {
			percentageValue.setValue(df.format(contractInvoice.getPercentage()));
		}
		if (contractInvoice.getPaymentMode() != null) {
			paymentModeValue.setValue(contractInvoice.getPaymentMode().getName());
		}
		if (contractInvoice.getCreateBy() != null) {
			createUserValue.setValue(contractInvoice.getCreateBy().getName());
		}

		if (contractInvoice.getUpdateBy() != null) {
			updateUserValue.setValue(contractInvoice.getUpdateBy().getName());
		}
		
		if (contractInvoice.getPaymentDueDate() != null) {
			paymentDueDateValue.setValue(sdf.format(contractInvoice.getPaymentDueDate()));
		}

		if (InvoiceDetailList.get(0).getContractCost().getContract().getRoleId()
				.equals(ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getItem())) {
			supplierInvoiceNumber.setVisible(true);
			supplierInvoiceNumberValue.setVisible(true);
			if (contractInvoice.getSupplierInvoiceNumber() != null) {
				supplierInvoiceNumberValue.setValue(contractInvoice.getSupplierInvoiceNumber());
			}
		}else {
			supplierInvoiceNumber.setVisible(false);
			supplierInvoiceNumberValue.setVisible(false);
		}

		if (contractInvoice.getCounterpartyId() != null) {
			setCounterParty();
		}

		if (contractInvoice.getAmount() != null) {
			AmountValue.setValue(df.format(contractInvoice.getAmount()));
		} else {
			AmountValue.setValue("");
		}

		if (contractInvoice.getNoNeedFd() != null && contractInvoice.getNoNeedFd() == 1) {
			needFDValue.setValue("This Invoice no need Freight Differential Cost or Laytime Cost.");
		}
		// 出口合同发票浏览界面提供出票功能
		Contract contract = new Contract();
		List<ContractInvoiceDetail> detailList = contractInvoiceDetailService.findByContractInvoice(contractInvoice);
		if (!ObjectUtils.isEmpty(detailList)) {
			if (detailList.get(0).getContractCost() != null) {
				contract = detailList.get(0).getContractCost().getContract();
			}
		}

		if (contract.getRoleId() != null && contract.getRoleId().getId().intValue() == ItemConstants.ITEM_ROLE_SELLER
				&& contractInvoice.getInvoiceType() != null) {
			OptionGroup waterRemark = new OptionGroup();
			waterRemark.addStyleName("erp-radio horizontal erp-pull-right");

			waterRemark.setItemCaptionMode(ItemCaptionMode.EXPLICIT);

			waterRemark.addItem(WaterRemarkContract.OrginalWaterRemark);
			waterRemark.setItemCaption(WaterRemarkContract.OrginalWaterRemark, WaterRemarkContract.OrginalWaterRemark);

			waterRemark.addItem(WaterRemarkContract.CopyWaterRemark);
			waterRemark.setItemCaption(WaterRemarkContract.CopyWaterRemark, WaterRemarkContract.CopyWaterRemark);

			waterRemark.select(WaterRemarkContract.OrginalWaterRemark);

			CssLayout btLlayout = new CssLayout();
			actionLayout.addComponent(btLlayout);
			btLlayout.addStyleName("erp-pull-right erp-mr-5");

			Button invoiceDownload = new Button("Download : Generate Invoice");
			btLlayout.addComponent(invoiceDownload);
			invoiceDownload.addStyleName("erp-btn erp-primary");

			Button invoiceCopyDownload = new Button("Download : Generate Invoice");
			invoiceCopyDownload.addStyleName("erp-btn erp-primary");

			waterRemark.addValueChangeListener(e -> {
				btLlayout.removeAllComponents();

				if (StringUtils.equals((String) waterRemark.getValue(), WaterRemarkContract.CopyWaterRemark))
					btLlayout.addComponent(invoiceCopyDownload);
				else
					btLlayout.addComponent(invoiceDownload);
			});

			invoiceCopyDownload.addClickListener(e->{
					
				String invoiceRef = StringUtils.ObjectToString(contractInvoice.getInvoiceRef());
				Matcher matcher = Pattern.compile("[/\\:*?<>|]").matcher(invoiceRef);
				invoiceRef = matcher.replaceAll("-");
	
				if (!StringUtils.isTrimEmpty(invoiceRef)) {
					invoiceRef += "_";
				}
				
	
				StreamSourceAsExcelTemplate excelTemplate = context.getBean(StreamSourceAsExcelTemplate.class);
				StreamSourceAsExcelTemplate copyExcelTemplate = context.getBean(StreamSourceAsExcelTemplate.class);
				int invoiceType = contractInvoice.getInvoiceType().getId().intValue();
				if (invoiceType == ItemEnum.getInstance().INV_TYPE_ADVANCE.getId()) {
					InvoiceADApprove ADpprove = context.getBean(InvoiceADApprove.class);
	
					// 根据合同数据以及模板文件，进行初始化
					excelTemplate.initData(ADpprove.getConfig(contractInvoice), "Invoice_AD_Approve.xlsx");
					DownloaderUtil ADpproveDownloader = new DownloaderUtil(excelTemplate,
							invoiceRef + "Invoice_AD_Approve.xlsx");
					ADpproveDownloader.extend(invoiceDownload);
				} else if (invoiceType == ItemEnum.getInstance().INV_TYPE_PROVISIONAL.getId()) {
					actionLayout.addComponent(waterRemark);
						
					InvoicePApprove PApprove = context.getBean(InvoicePApprove.class);
					// 根据合同数据以及模板文件，进行初始化
					excelTemplate.initData(PApprove.getConfig(contractInvoice), "Invoice_P_Approve.xlsx", 
							WaterRemarkContract.OrginalWaterRemark, 7, 2);
					DownloaderUtil PApproveDownloader = new DownloaderUtil(excelTemplate,
							invoiceRef + "Invoice_P_Approve.xlsx");
					PApproveDownloader.extend(invoiceDownload);
	
					// Copy
					copyExcelTemplate.initData(PApprove.getConfig(contractInvoice), "Invoice_P_Approve.xlsx", WaterRemarkContract.CopyWaterRemark);
					DownloaderUtil PApproveCopyDownloader = new DownloaderUtil(copyExcelTemplate,
							invoiceRef + "Invoice_P_Approve.xlsx");
					PApproveCopyDownloader.extend(invoiceCopyDownload);
				} else if (invoiceType == ItemEnum.getInstance().INV_TYPE_ADJUSTMENT.getId()) {
					actionLayout.addComponent(waterRemark);
	
					InvoicePAApprove PAApprove = context.getBean(InvoicePAApprove.class);
					// 根据合同数据以及模板文件，进行初始化
					excelTemplate.initData(PAApprove.getConfig(contractInvoice), "Invoice_PA_Approve.xlsx", 
							WaterRemarkContract.OrginalWaterRemark, 7, 2);
					DownloaderUtil PAApproveDownloader = new DownloaderUtil(excelTemplate,
							invoiceRef + "Invoice_PA_Approve.xlsx");
					PAApproveDownloader.extend(invoiceDownload);
	
					// Copy
					copyExcelTemplate.initData(PAApprove.getConfig(contractInvoice), "Invoice_PA_Approve.xlsx", WaterRemarkContract.CopyWaterRemark);
					DownloaderUtil PAApproveCopyDownloader = new DownloaderUtil(copyExcelTemplate,
							invoiceRef + "Invoice_PA_Approve.xlsx");
					PAApproveCopyDownloader.extend(invoiceCopyDownload);
				} else if (invoiceType == ItemEnum.getInstance().INV_TYPE_FINAL.getId()) {
					actionLayout.addComponent(waterRemark);
	
					InvoiceFApprove FApprove = context.getBean(InvoiceFApprove.class);
					// 根据合同数据以及模板文件，进行初始化
					try{
						excelTemplate.initData(FApprove.getConfig(contractInvoice), "Invoice_F_Approve.xlsx", 
								WaterRemarkContract.OrginalWaterRemark, 7, 2);
						DownloaderUtil FApproveDownloader = new DownloaderUtil(excelTemplate,
								invoiceRef + "Invoice_F_Approve.xlsx");
						FApproveDownloader.extend(invoiceDownload);
						// Copy
						copyExcelTemplate.initData(FApprove.getConfig(contractInvoice), "Invoice_F_Approve.xlsx", WaterRemarkContract.CopyWaterRemark);
						DownloaderUtil FApproveCopyDownloader = new DownloaderUtil(copyExcelTemplate,
								invoiceRef + "Invoice_F_Approve.xlsx");
						FApproveCopyDownloader.extend(invoiceCopyDownload);
					}catch(Exception e2){
						e2.printStackTrace();
					}
	
				} else if (invoiceType == ItemEnum.getInstance().INV_TYPE_DEBIT_NOTE.getId()) {
					InvoiceDNpprove DNpprove = context.getBean(InvoiceDNpprove.class);
					// 根据合同数据以及模板文件，进行初始化
					excelTemplate.initData(DNpprove.getConfig(contractInvoice), "Invoice_DN_Approve.xlsx");
					DownloaderUtil DNpproveDownloader = new DownloaderUtil(excelTemplate,
							invoiceRef + "Invoice_DN_Approve.xlsx");
					DNpproveDownloader.extend(invoiceDownload);
				} else if (invoiceType == ItemEnum.getInstance().INV_TYPE_FREIGHT_ADJUSTMENT.getId()) {
					InvoicePAApprove fAApprove = context.getBean(InvoicePAApprove.class);
					// 根据合同数据以及模板文件，进行初始化
					excelTemplate.initData(fAApprove.getConfig(contractInvoice), "Invoice_PA_Approve.xlsx");
					DownloaderUtil fAApproveDownloader = new DownloaderUtil(excelTemplate,
							invoiceRef + "Invoice_PA_Approve.xlsx");
					fAApproveDownloader.extend(invoiceDownload);
				} else if (invoiceType == ItemEnum.getInstance().INV_TYPE_COMMERCIAL_INVOICE.getId()) {
					InvoiceCIpprove cIApprove = context.getBean(InvoiceCIpprove.class);
					// 根据合同数据以及模板文件，进行初始化
					excelTemplate.initData(cIApprove.getConfig(contractInvoice), "Invoice_CI_Approve.xlsx");
					DownloaderUtil cIApproveDownloader = new DownloaderUtil(excelTemplate,
							invoiceRef + "Invoice_CI_Approve.xlsx");
					cIApproveDownloader.extend(invoiceDownload);
				}
			});
		}

		blEventFileContainer.removeAllItems();
		contractEventFileContainer.removeAllItems();

		List<ContractEventFile> contractEventFiles = new Vector<>();

		List<Letterofcredit> lcs = lcResourceService.findLCByContract(contract);
		for (Letterofcredit lc : lcs) {
			List<ContractEventFile> files = contractEventFileService.findByEventLinkTypeAndEventLinkId("LC",
					lc.getId());

			contractEventFiles.addAll(files);
		}

		List<ContractShipmentEvent> contractShipmentEvents = contractShipmentEventService.findByContract(contract);
		for (ContractShipmentEvent event : contractShipmentEvents) {
			Set<ContractEventFile> files = contractEventFileService.findByContractShipmentEvent(event);

			contractEventFiles.addAll(files);
		}

		List<ContractEventFile> list = new ArrayList<>();

		for (ContractEventFile file : contractEventFiles) {
			if (org.apache.commons.lang3.StringUtils.equals(file.getEventLinkType(), "Invoice")
					&& file.getFileName().startsWith("BL")) {
				blEventFileContainer.addItem(file);
			} else {
				list.add(file);
			}
		}

		contractEventFileContainer.addAll(list);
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

}
