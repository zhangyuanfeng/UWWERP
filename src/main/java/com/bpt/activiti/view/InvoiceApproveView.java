package com.bpt.activiti.view;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.StringJoiner;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractInvoiceOffset;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.DisportDeclaration;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceOffsetService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.DisportDeclarationService;
import com.bpt.service.FtpService;
import com.bpt.service.LCResourceService;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.physical.Contract.BrowContractDetailWindow;
import com.bpt.ui.view.physical.Contract.Cost.BrowseContractCostWindow;
import com.bpt.ui.view.physical.Contract.Cost.ComodityCostWindows;
import com.bpt.ui.view.physical.Contract.Invoice.LinkInvoiceSelect;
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
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.AbstractComponent;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.OptionGroup;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class InvoiceApproveView extends CustomComponent implements LinkInvoiceSelect {

	private Label InvoiceRefValue;
	private Label CounterpartyValue;
	private Label InvoiceTypeValue;
	private Label AmountValue;
	private Label CurrencyValue;
	private Label StatusValue;
	private Label InvoiceDateValue;
	private Label detailValue;
	private Label paymentRoleValue;
	private Label paymentModeValue;
	private Label costAmountValue;
	private Label lcAmountValue;
	private Label supplierInvoiceNumber;
	private Label supplierInvoiceNumberValue;
	private Label percentageValue;
	// private ItemService itemService;

	// private CompanyService companyService;

	private ContractInvoiceDetailService contractInvoiceDetailService;
	private ContractInvoiceOffsetService contractInvoiceOffsetService;
	private ContractEventFileService contractEventFileService;
	private ContractInvoiceService contractInvoiceService;
	private ContractPaymentDetailService contractPaymentDetailService;
	private ContractCostService contractCostService;
	private DisportDeclarationService disportDeclarationService;

	private ApplicationContext context;

	private Contract contract;

	private ContractInvoice contractInvoice;

	private CssLayout downloadLayout;

	private BeanItemContainer<ContractInvoiceOffset> linkInvoiceContainer;

	private List<ContractInvoiceDetail> InvoiceDetailList;
	private List<ContractInvoiceOffset> InvoiceOffsetList;

	private Table table;
	private Table linkInvoiceTable;
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;

	private Table upLoadTable;
	private Label resourceRefVal;
	private Label vesselVal;
	private Label commidityVal;
	private Label needFDValue;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private FtpService ftpService;
	@Autowired
	private CommodityService commodityService;
	private LCResourceService lcResourceService;
	private int j;
	private DecimalFormat decimalFormat = new DecimalFormat("######0.00");// 格式化设置

	public InvoiceApproveView(@Autowired ApplicationContext context) {
		super(); // Set window caption
		this.context = context;
		// itemService = context.getBean(ItemService.class);

		// companyService = context.getBean(CompanyService.class);

		contractInvoiceDetailService = context.getBean(ContractInvoiceDetailService.class);
		contractInvoiceOffsetService = context.getBean(ContractInvoiceOffsetService.class);
		contractCostService = context.getBean(ContractCostService.class);
		disportDeclarationService = context.getBean(DisportDeclarationService.class);

		contractEventFileService = context.getBean(ContractEventFileService.class);
		lcResourceService = context.getBean(LCResourceService.class);
		contractInvoiceService = context.getBean(ContractInvoiceService.class);
		contractPaymentDetailService = context.getBean(ContractPaymentDetailService.class);
		commodityService = context.getBean(CommodityService.class);
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);

		// 浏览合同的布局
		HorizontalLayout headerLayout = new HorizontalLayout();
		headerLayout.setSizeFull();
		Label PriceDetailLayer = new Label("Detail");
		Button btnChain = new Button("Contract Information");
		btnChain.addStyleName("erp-btn erp-primary");
		btnChain.setIcon(FontAwesome.CHAIN);
		headerLayout.addComponents(PriceDetailLayer, btnChain);
		headerLayout.setComponentAlignment(PriceDetailLayer, Alignment.MIDDLE_LEFT);
		headerLayout.setComponentAlignment(btnChain, Alignment.MIDDLE_RIGHT);
		mainLayout.addComponent(headerLayout);

		// 查看合同
		btnChain.addClickListener(e -> {
			BrowContractDetailWindow window = context.getBean(BrowContractDetailWindow.class);
			List<ContractInvoiceDetail> contractInvoiceDetailList = contractInvoiceDetailService
					.findByContractInvoice(contractInvoice);
			ContractInvoiceDetail detail = contractInvoiceDetailList.get(0);
			window.initBrowseData(detail.getContractCost().getContract());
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
		GridLayout gridLayout = new GridLayout(6, 5);
		gridLayout.addStyleName("erp-form-view");
		gridLayout.setWidth("100%");

		Label InvoiceRef = new Label(StringConstants.INVOICE_REF);
		InvoiceRef.addStyleName("erp-control-label");
		gridLayout.addComponent(InvoiceRef, 0, 0);
		InvoiceRefValue = new Label();
		InvoiceRefValue.addStyleName("erp-form-control");
		gridLayout.addComponent(InvoiceRefValue, 1, 0);

		Label CounterParty = new Label(StringConstants.COUNTER_PARTY);
		CounterParty.addStyleName("erp-control-label");
		gridLayout.addComponent(CounterParty, 2, 0);
		CounterpartyValue = new Label();
		CounterpartyValue.addStyleName("erp-form-control");
		gridLayout.addComponent(CounterpartyValue, 3, 0);

		Label InvoiceType = new Label(StringConstants.Invoice_Type);
		InvoiceType.addStyleName("erp-control-label");
		InvoiceTypeValue = new Label();
		InvoiceTypeValue.addStyleName("erp-form-control");
		gridLayout.addComponent(InvoiceType, 4, 0);
		gridLayout.addComponent(InvoiceTypeValue, 5, 0);

		Label Amount = new Label(StringConstants.AMOUNT);
		Amount.addStyleName("erp-control-label");
		gridLayout.addComponent(Amount, 0, 1);
		AmountValue = new Label();
		AmountValue.addStyleName("erp-form-control");
		gridLayout.addComponent(AmountValue, 1, 1);

		Label Currency = new Label(StringConstants.Currency);
		Currency.addStyleName("erp-control-label");
		gridLayout.addComponent(Currency, 2, 1);
		CurrencyValue = new Label();
		CurrencyValue.addStyleName("erp-form-control");
		gridLayout.addComponent(CurrencyValue, 3, 1);

		Label Status = new Label(StringConstants.STATUS);
		Status.addStyleName("erp-control-label");
		gridLayout.addComponent(Status, 4, 1);
		StatusValue = new Label();
		StatusValue.addStyleName("erp-form-control");
		gridLayout.addComponent(StatusValue, 5, 1);

		Label percentageLabel = new Label(StringConstants.Percentage);
		percentageLabel.addStyleName("erp-control-label");
		gridLayout.addComponent(percentageLabel, 0, 2);
		percentageValue = new Label();
		percentageValue.addStyleName("erp-form-control");
		gridLayout.addComponent(percentageValue, 1, 2);

		Label detail = new Label(StringConstants.Detail);
		detail.addStyleName("erp-control-label");
		gridLayout.addComponent(detail, 2, 4);
		gridLayout.setComponentAlignment(detail, Alignment.MIDDLE_CENTER);
		detailValue = new Label();
		detailValue.addStyleName("erp-form-control");
		gridLayout.addComponent(detailValue, 3, 4, 5, 4);

		Label paymentRole = new Label(StringConstants.Payment_Role);
		paymentRole.addStyleName("erp-control-label");
		gridLayout.addComponent(paymentRole, 4, 2);
		gridLayout.setComponentAlignment(paymentRole, Alignment.MIDDLE_CENTER);
		paymentRoleValue = new Label();
		paymentRoleValue.addStyleName("erp-form-control");
		gridLayout.addComponent(paymentRoleValue, 5, 2);

		Label paymentMode = new Label(StringConstants.PAYMENT_MODE);
		paymentMode.addStyleName("erp-control-label");
		gridLayout.addComponent(paymentMode, 2, 2);
		gridLayout.setComponentAlignment(paymentMode, Alignment.MIDDLE_CENTER);
		paymentModeValue = new Label();
		paymentModeValue.addStyleName("erp-form-control");
		gridLayout.addComponent(paymentModeValue, 3, 2);

		Label costAmount = new Label(StringConstants.Cost_Amount);
		costAmount.addStyleName("erp-control-label");
		gridLayout.addComponent(costAmount, 0, 3);
		costAmountValue = new Label();
		costAmountValue.addStyleName("erp-form-control");
		gridLayout.addComponent(costAmountValue, 1, 3);

		mainLayout.addComponents(gridLayout);

		Label lcAmount = new Label(StringConstants.LC_Balance_Amount);
		lcAmount.addStyleName("erp-control-label");
		gridLayout.addComponent(lcAmount, 2, 3);
		lcAmountValue = new Label();
		lcAmountValue.addStyleName("erp-form-control");
		gridLayout.addComponent(lcAmountValue, 3, 3);

		Label InvoiceDate = new Label(StringConstants.INVOICE_DATE);
		InvoiceDate.addStyleName("erp-control-label");
		InvoiceDateValue = new Label();
		InvoiceDateValue.addStyleName("erp-form-control");
		gridLayout.addComponent(InvoiceDate, 4, 3);
		gridLayout.addComponent(InvoiceDateValue, 5, 3);

		supplierInvoiceNumber = new Label(StringConstants.SUPPLIER_INVOICE_NUMBER);
		supplierInvoiceNumber.addStyleName("erp-control-label");
		supplierInvoiceNumber.setVisible(false);
		supplierInvoiceNumberValue = new Label();
		supplierInvoiceNumberValue.addStyleName("erp-form-control");
		supplierInvoiceNumberValue.setVisible(false);
		gridLayout.addComponent(supplierInvoiceNumber, 0, 4);
		gridLayout.addComponent(supplierInvoiceNumberValue, 1, 4);

		Label costDetail = new Label(StringConstants.Cost_Detail);
		mainLayout.addComponents(costDetail);

		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setColumnHeader("contractRef", StringConstants.CONTRACT_REF);
		table.setColumnHeader("resrouceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("costId", StringConstants.Cost_ID);
		table.setColumnHeader("costType", StringConstants.Cost_Type);
		table.setColumnHeader("paymentRole", StringConstants.Payment_Role);
		table.setColumnHeader("costStatus", StringConstants.Cost_status);
		table.setColumnHeader("dischargePort", StringConstants.Dischange_Port);
		table.setColumnHeader("costDetail", StringConstants.Cost_Detail);
		table.setColumnHeader("amount", StringConstants.Total_Amount);
		table.setColumnHeader("balAmount", StringConstants.Bal_Amount);
		table.setColumnHeader("unitPrice", StringConstants.Unit_Price);
		table.setColumnHeader("payAmount", StringConstants.Pay_Amount);
		table.setColumnHeader("currency", StringConstants.Currency);

		table.addContainerProperty("contractRef", Label.class, null);
		table.addContainerProperty("resrouceRef", Label.class, null);
		table.addContainerProperty("costType", Label.class, null);
		table.addContainerProperty("paymentRole", Label.class, null);
		table.addContainerProperty("costStatus", Label.class, null);
		table.addContainerProperty("dischargePort", Label.class, null);
		table.addContainerProperty("costDetail", Label.class, null);
		table.addContainerProperty("balAmount", Label.class, null);
		table.addContainerProperty("amount", Label.class, null);
		table.addContainerProperty("unitPrice", Label.class, null);
		table.addContainerProperty("payAmount", TextField.class, null);
		table.addContainerProperty("currency", Label.class, null);
		table.addContainerProperty("costId", AbstractComponent.class, null);

		table.setVisibleColumns("contractRef", "resrouceRef", "costId", "costType", "costStatus", "dischargePort",
				"costDetail", "paymentRole", "amount", "balAmount", "unitPrice", "payAmount", "currency");

		table.setWidth("100%");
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
		// 下载布局
		downloadLayout = new CssLayout();
		downloadLayout.setSizeFull();
		mainLayout.addComponent(downloadLayout);

		// 关联附件的表格
		VerticalLayout upLoadLayout = buildFileTable();
		upLoadLayout.setEnabled(true);
		mainLayout.addComponent(upLoadLayout);

		// 提交
		HorizontalLayout ActionLayout = new HorizontalLayout();
		mainLayout.addComponent(ActionLayout);
		mainLayout.setComponentAlignment(ActionLayout, Alignment.MIDDLE_CENTER);

		// mainLayout.setEnabled(false);

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setCompositionRoot(panel);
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
		linkInvoiceTable.setColumnHeader("paymentStatus", StringConstants.PAYMENT_STATUS);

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

		linkInvoiceTable.addGeneratedColumn("paymentStatus", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractInvoice contractInvoice = ((ContractInvoiceOffset) itemId).getLinkContractInvoice();
				ContractPayment contractPayment = contractPaymentDetailService
						.findCompletedPaymentByInvoice(contractInvoice);
				if (contractPayment != null)
					return contractPayment.getPaymentStatus().getName();
				return null;
			}
		});
		linkInvoiceTable.addGeneratedColumn("amount", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractInvoice contractInvoice = ((ContractInvoiceOffset) itemId).getLinkContractInvoice();
				DecimalFormat df = new DecimalFormat("###,###,##0.00");
				if (contractInvoice.getCurrency() == null)
					return null;
				return new Label(df.format(contractInvoice.getAmount()));
			}
		});
		linkInvoiceTable.addGeneratedColumn("offsetamount", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractInvoiceOffset contractInvoiceOffset = ((ContractInvoiceOffset) itemId);

				DecimalFormat df = new DecimalFormat("###,###,##0.00");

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

		linkInvoiceTable.setVisibleColumns("invoiceRef", "counterParty", "paymentRole", "status", "paymentStatus",
				"amount", "offsetamount", "currency", "detail");
		return linkInvoiceTable;
	}

	/*
	 * private List<ContractInvoiceDetail> checkDetailTable() {
	 * List<ContractInvoiceDetail> contractInvoiceDetails = new
	 * ArrayList<ContractInvoiceDetail>();
	 * 
	 * int count = 0; String companyName = "";
	 * 
	 * for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) { int iid
	 * = (Integer) ids.next(); com.vaadin.v7.data.Item item = table.getItem(iid);
	 * 
	 * Label label = (Label) (item.getItemProperty("counterParty").getValue());
	 * 
	 * if (count == 0) { companyName = label.getValue(); } else { String tmp =
	 * label.getValue();
	 * 
	 * if (!StringUtils.equals(companyName, tmp)) { count += 1;
	 * Notification.show("Please select the same Company, error in line " + count +
	 * "."); return new ArrayList<ContractInvoiceDetail>(); } }
	 * 
	 * TextField payAmount = (TextField)
	 * (item.getItemProperty("payAmount").getValue()); Label contractCostid =
	 * (Label) (item.getItemProperty("costId").getValue()); ContractCost
	 * contractCost = contractCostService.findById(new
	 * Integer(contractCostid.getValue()).intValue()); ContractInvoiceDetail
	 * InvoiceDetail = contractInvoiceDetailService
	 * .findByContractCostAndContractInvoice(contractCost, contractInvoice); if
	 * (InvoiceDetail != null) {
	 * InvoiceDetail.setCurrency(contractCost.getCurrency());
	 * InvoiceDetail.setAmount(new BigDecimal(payAmount.getValue())); } else {
	 * InvoiceDetail = new ContractInvoiceDetail(); InvoiceDetail.setAmount(new
	 * BigDecimal(payAmount.getValue()));
	 * InvoiceDetail.setContractCost(contractCost);
	 * InvoiceDetail.setContractInvoice(contractInvoice);
	 * InvoiceDetail.setCurrency(contractCost.getCurrency()); }
	 * 
	 * contractInvoiceDetails.add(InvoiceDetail); count++; }
	 * 
	 * return contractInvoiceDetails; }
	 */

	public void initEditData(ContractInvoice contractInvoice) {
		this.contractInvoice = contractInvoice;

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
		// 资源编号-Invoice
		List<ContractInvoiceDetail> contractInvoiceDetails = contractInvoiceDetailService
				.findByContractInvoice(contractInvoice);
		for (ContractInvoiceDetail contractInvoiceDetail : contractInvoiceDetails) {
			if (contractInvoiceDetail.getContractCost().getContractresource() != null) {
				Contractresource tmp;
				if (contractInvoiceDetail.getContractCost().getContractresource().getCounterpartyResource() != null)
					tmp = contractInvoiceDetail.getContractCost().getContractresource().getCounterpartyResource();
				else
					tmp = contractInvoiceDetail.getContractCost().getContractresource();

				if (!resourceNoSet.contains(tmp.getResourceRef())) {
					resourceNo.append(resourceNoSet.size() > 0 ? "/" : "").append(tmp.getResourceRef());

					resourceNoSet.add(tmp.getResourceRef());
				}
				// 货种-LC
				commidityName = commodityService.findById(tmp.getCommodityId()).getShortName();
				// 船名-LC
				List<ContractShipmentEvent> contractShipmentEvents = contractShipmentEventService
						.findByContractresourceAndEventId(tmp,
								ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem());

				if (contractShipmentEvents.size() > 0) {
					ContractShipmentEvent contractShipmentEvent = contractShipmentEvents.get(0);
					if (contractShipmentEvent.getVessel() != null) {
						if (!vesselSet.contains(contractShipmentEvent.getVessel().getName())) {
							vessel.append(vesselSet.size() > 0 ? "/" : "")
									.append(contractShipmentEvent.getVessel().getName());
							vesselSet.add(contractShipmentEvent.getVessel().getName());
						}
					}
				}
			}
		}
		// if(resourceNo.length()>0)
		// resourceRefNo =
		// resourceNo.deleteCharAt(resourceNo.length()-1).toString();
		// if(vessel.length()>0)
		// vesselName = vessel.deleteCharAt(vessel.length()-1).toString();

		StringJoiner resourceJoiner = new StringJoiner("/");
		resourceNoSet.forEach(resourceJoiner::add);
		resourceRefNo = resourceJoiner.toString();

		StringJoiner vesselJoiner = new StringJoiner("/");
		vesselSet.forEach(vesselJoiner::add);
		vesselName = vesselJoiner.toString();

		resourceRefVal.setValue(resourceRefNo);
		vesselVal.setValue(vesselName);
		commidityVal.setValue(commidityName);

		InvoiceDetailList = contractInvoiceDetailService.findByContractInvoice(contractInvoice);
		InvoiceOffsetList = contractInvoiceOffsetService.findByContractInvoice(contractInvoice);

		linkInvoiceContainer.removeAllItems();
		linkInvoiceContainer.addAll(InvoiceOffsetList);
		DecimalFormat df = new DecimalFormat("###,###,###,##0.00");
		j = 1;
		// Remove table里的item
		table.removeAllItems();
		BigDecimal costAmt = new BigDecimal(0);

		BigDecimal arTotalAmount = new BigDecimal(0);
		BigDecimal apTotalAmount = new BigDecimal(0);

		Contract contract = null;
		for (ContractInvoiceDetail invoiceDetail : InvoiceDetailList) {
			if (invoiceDetail.getContractCost() == null) {
				continue;
			}

			ContractCost contractCost = invoiceDetail.getContractCost();
			if (contract == null && contractCost.getContract() != null)
				contract = contractCost.getContract();

			Label contractRef = new Label();
			if (contractCost.getContract() != null)
				contractRef.setValue(contractCost.getContract().getContractId());

			Contractresource contractresource = contractCost.getContractresource();
			Label resourceRef;
			if (contractresource != null) {
				resourceRef = new Label(contractCost.getContractresource().getResourceRef());
			} else {
				resourceRef = new Label(contractCost.getContract().getContractId());
			}

			Label costType = new Label(contractCost.getCostType().getName());

			Label costDetail = new Label(contractCost.getDetail());

			Label paymentRole = new Label(
					contractCost.getPaymentRole() == null ? "" : contractCost.getPaymentRole().getName());

			Label coststatus = new Label(contractCost.getStatus().getName());

			BigDecimal amtValue = contractCost.getAmount() == null ? new BigDecimal(0) : contractCost.getAmount();

			int paymentRoleId = 0;
			if (contractCost.getPaymentRole() != null) {
				paymentRoleId = contractCost.getPaymentRole().getId().intValue();
			}
			// 付款
			if (paymentRoleId == ItemConstants.ITEM_PAYMENT_ROLE_CREDIT) {
				apTotalAmount = apTotalAmount.add(contractCost.getAmount());
			} else
			// 收款
			if (paymentRoleId == ItemConstants.ITEM_PAYMENT_ROLE_DEBET) {
				arTotalAmount = arTotalAmount.add(contractCost.getAmount());
			}

			Label amount = new Label(df.format(amtValue));

			BigDecimal bal = contractCost.getAmount()
					.subtract(contractInvoiceDetailService.findTotalInvoiceAmountByContractCost(contractCost));

			Label balAmount = new Label(df.format(bal));

			Label currency = new Label(contractCost.getCurrency().getName());

			Label unitPrice = new Label();
			if (contractCost.getUnit_price() != null && !contractCost.getUnit_price().equals("")) {
				unitPrice.setValue(contractCost.getUnit_price().toString());
			} else {
				unitPrice.setValue(null);
			}

			TextField payAmount = new TextField();
			payAmount.setEnabled(false);
			if (invoiceDetail.getAmount() != null)
				payAmount.setValue(df.format(invoiceDetail.getAmount()));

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

			Button remove = new Button("Remove");
			remove.addClickListener(new RowDeleteListener(new Integer(j)));

			Contract tmp = contractCost.getContract();
			if (tmp == null && contractresource != null)
				tmp = contractresource.getContract();

			Label disPort = new Label();
			if (contractresource != null) {
				List<DisportDeclaration> ddList = disportDeclarationService.findByResource(contractresource);
				if (tmp.getRoleId().getId().equals(ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getId()))
					ddList = disportDeclarationService.findByResourceCounterpartyResource(contractresource);

				StringBuffer sb = new StringBuffer();

				if (!ObjectUtils.isEmpty(ddList)) {
					Set<Integer> idSet = new HashSet<>();
					for (DisportDeclaration dd : ddList) {
						if (!idSet.contains(dd.getId())) {
							sb.append(sb.length() == 0 ? "" : ",").append(dd.getPort().getName());

							idSet.add(dd.getId());
						}
					}
				}

				disPort.setValue(sb.toString());
			}

			Object[] linesTypical = new Object[13];
			linesTypical[0] = contractRef;
			linesTypical[1] = resourceRef;
			linesTypical[2] = costId;
			linesTypical[3] = costType;
			linesTypical[4] = coststatus;
			linesTypical[5] = disPort;
			linesTypical[6] = costDetail;
			linesTypical[7] = paymentRole;
			linesTypical[8] = amount;
			linesTypical[9] = balAmount;
			linesTypical[10] = unitPrice;
			linesTypical[11] = payAmount;
			linesTypical[12] = currency;

			table.addItem(linesTypical, new Integer(j));
			j++;
		}
		table.setPageLength(table.getItemIds().size());

		// BigDecimal amount = contractInvoice.getAmount();
		// AmountValue.setValue(amount.toString());
		InvoiceTypeValue.setValue(contractInvoice.getInvoiceType().getName());
		InvoiceRefValue.setValue(contractInvoice.getInvoiceRef());
		// CounterpartyValue.setValue(contractInvoice.getCounterpartyId());
		StatusValue.setValue(contractInvoice.getInvoiceStatusId().getName());
		InvoiceDateValue.setValue(contractInvoice.getCreateDate().toString());
		CurrencyValue.setValue(contractInvoice.getCurrency().getName());

		if (contractInvoice.getNoNeedFd() != null && contractInvoice.getNoNeedFd() == 1) {
			needFDValue.setValue("This Invoice no need Freight Differential Cost or Laytime Cost.");
		}

		if (contractInvoice.getPercentage() != null) {
			percentageValue.setValue(df.format(contractInvoice.getPercentage()));
		} else {
			percentageValue.setValue("");
		}
		if (contractInvoice.getDetail() != null) {
			detailValue.setValue(contractInvoice.getDetail());
		} else {
			detailValue.setValue("");
		}
		if (contractInvoice.getPaymentRole() != null) {
			paymentRoleValue.setValue(contractInvoice.getPaymentRole().getName());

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
		if (contractInvoice.getPaymentMode() != null) {
			paymentModeValue.setValue(contractInvoice.getPaymentMode().getName());
		}

		if (InvoiceDetailList.get(0).getContractCost().getContract().getRoleId()
				.equals(ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getItem())) {
			supplierInvoiceNumber.setVisible(true);
			supplierInvoiceNumberValue.setVisible(true);
			if (contractInvoice.getSupplierInvoiceNumber() != null) {
				supplierInvoiceNumberValue.setValue(contractInvoice.getSupplierInvoiceNumber());
			}
		} else {
			supplierInvoiceNumber.setVisible(false);
			supplierInvoiceNumberValue.setVisible(false);
		}

		if (contractInvoice.getCounterpartyId() != null) {
			setCounterParty();
		}
		// calculateAmount();
		AmountValue.setValue(df.format(contractInvoice.getAmount()));

		// AP vs AR
		if (apTotalAmount.compareTo(arTotalAmount) > 0) {
			costAmt = apTotalAmount.subtract(arTotalAmount).setScale(2, BigDecimal.ROUND_HALF_UP);
		} else {
			costAmt = arTotalAmount.subtract(apTotalAmount).setScale(2, BigDecimal.ROUND_HALF_UP);
		}

		costAmountValue.setValue(df.format(costAmt));

		contractEventFileContainer.removeAllItems();

		List<ContractEventFile> contractEventFiles = new Vector<>();

		if (contractInvoiceService.isLcInovice(contractInvoice)) {
			lcAmountValue.setValue(df.format(contractInvoiceService.findContractBLBalance(contractInvoice)));
		} else {
			lcAmountValue.setValue("N.A");
		}

		contractEventFileContainer.removeAllItems();
		contractEventFileContainer
				.addAll(contractEventFileService.findByEventLinkTypeAndEventLinkId("Invoice", contractInvoice.getId()));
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

		contractEventFileContainer.addAll(contractEventFiles);

		downloadLayout.removeAllComponents();
		if (contract != null && contract.getRoleId() != null
				&& contract.getRoleId().getId().intValue() == ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getId()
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
			downloadLayout.addComponent(btLlayout);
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
				downloadLayout.addComponent(waterRemark);

				InvoicePApprove PApprove = context.getBean(InvoicePApprove.class);
				// 根据合同数据以及模板文件，进行初始化
				excelTemplate.initData(PApprove.getConfig(contractInvoice), "Invoice_P_Approve.xlsx",
						WaterRemarkContract.OrginalWaterRemark, 7, 2);
				DownloaderUtil PApproveDownloader = new DownloaderUtil(excelTemplate,
						invoiceRef + "Invoice_P_Approve.xlsx");
				PApproveDownloader.extend(invoiceDownload);

				// Copy
				copyExcelTemplate.initData(PApprove.getConfig(contractInvoice), "Invoice_P_Approve.xlsx",
						WaterRemarkContract.CopyWaterRemark);
				DownloaderUtil PApproveCopyDownloader = new DownloaderUtil(copyExcelTemplate,
						invoiceRef + "Invoice_P_Approve.xlsx");
				PApproveCopyDownloader.extend(invoiceCopyDownload);
			} else if (invoiceType == ItemEnum.getInstance().INV_TYPE_ADJUSTMENT.getId()) {
				downloadLayout.addComponent(waterRemark);

				InvoicePAApprove PAApprove = context.getBean(InvoicePAApprove.class);
				// 根据合同数据以及模板文件，进行初始化
				excelTemplate.initData(PAApprove.getConfig(contractInvoice), "Invoice_PA_Approve.xlsx",
						WaterRemarkContract.OrginalWaterRemark, 7, 2);
				DownloaderUtil PAApproveDownloader = new DownloaderUtil(excelTemplate,
						invoiceRef + "Invoice_PA_Approve.xlsx");
				PAApproveDownloader.extend(invoiceDownload);

				// Copy
				copyExcelTemplate.initData(PAApprove.getConfig(contractInvoice), "Invoice_PA_Approve.xlsx",
						WaterRemarkContract.CopyWaterRemark);
				DownloaderUtil PAApproveCopyDownloader = new DownloaderUtil(copyExcelTemplate,
						invoiceRef + "Invoice_PA_Approve.xlsx");
				PAApproveCopyDownloader.extend(invoiceCopyDownload);
			} else if (invoiceType == ItemEnum.getInstance().INV_TYPE_FINAL.getId()) {
				downloadLayout.addComponent(waterRemark);

				InvoiceFApprove FApprove = context.getBean(InvoiceFApprove.class);
				// 根据合同数据以及模板文件，进行初始化
				excelTemplate.initData(FApprove.getConfig(contractInvoice), "Invoice_F_Approve.xlsx",
						WaterRemarkContract.OrginalWaterRemark, 7, 2);
				DownloaderUtil FApproveDownloader = new DownloaderUtil(excelTemplate,
						invoiceRef + "Invoice_F_Approve.xlsx");
				FApproveDownloader.extend(invoiceDownload);

				// Copy
				copyExcelTemplate.initData(FApprove.getConfig(contractInvoice), "Invoice_F_Approve.xlsx",
						WaterRemarkContract.CopyWaterRemark);
				DownloaderUtil FApproveCopyDownloader = new DownloaderUtil(copyExcelTemplate,
						invoiceRef + "Invoice_F_Approve.xlsx");
				FApproveCopyDownloader.extend(invoiceCopyDownload);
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
		}
	}

	/*
	 * public List<ContractInvoiceDetail> getInvoiceDetailList() { return
	 * InvoiceDetailList; }
	 * 
	 * public void setInvoiceDetailList(List<ContractInvoiceDetail>
	 * invoiceDetailList) { InvoiceDetailList = invoiceDetailList; }
	 */
	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	public class RowDeleteListener implements Button.ClickListener {
		Object rowId;

		public RowDeleteListener(Object rowId) {
			this.rowId = rowId;
		}

		public void buttonClick(ClickEvent event) {
			com.vaadin.v7.data.Item item = table.getItem(rowId);
			Label contractCostid = (Label) (item.getItemProperty("costId").getValue());
			ContractCost contractCost = contractCostService.findById(new Integer(contractCostid.getValue()).intValue());
			ContractInvoiceDetail InvoiceDetail = contractInvoiceDetailService
					.findByContractCostAndContractInvoice(contractCost, contractInvoice);
			if (InvoiceDetail != null) {
				contractInvoiceDetailService.delete(InvoiceDetail);
			}
			table.removeItem(rowId);

			for (ContractInvoiceDetail InvoiceDetailOld : InvoiceDetailList) {
				if (InvoiceDetailOld.getContractCost().getId() == new Integer(contractCostid.getValue()).intValue()) {
					InvoiceDetailList.remove(InvoiceDetailOld);
					break;
				}
			}
			// AmountValue.setValue(totalAmount.toString());
			table.setPageLength(table.getItemIds().size());
			setCounterParty();
			calculateAmount();
		}
	}

	public void initEditInvoiceData(List<ContractInvoiceDetail> InvoiceDetailList) {
		Set<Integer> existSet = new HashSet<Integer>();
		DecimalFormat df = new DecimalFormat("###,###,###,##0.00");
		for (ContractInvoiceDetail invoiceOldDetail : this.InvoiceDetailList) {
			existSet.add(invoiceOldDetail.getId());
		}

		for (ContractInvoiceDetail invoiceDetail : InvoiceDetailList) {
			if (!existSet.contains(invoiceDetail.getId())) {
				Label contractRef = new Label(invoiceDetail.getContractCost().getContract().getContractId());
				Contractresource contractresource = invoiceDetail.getContractCost().getContractresource();
				Label resourceRef;
				if (contractresource != null) {
					if (invoiceDetail.getContractCost().getContract().getRoleId()
							.getId() == ItemConstants.ITEM_ROLE_BUYER)
						resourceRef = new Label(invoiceDetail.getContractCost().getContractresource().getResourceRef());
					else
						resourceRef = new Label(invoiceDetail.getContractCost().getContractresource()
								.getCounterpartyResource().getResourceRef());
				} else {
					resourceRef = new Label(invoiceDetail.getContractCost().getContract().getContractId());
				}
				Label costType = new Label(invoiceDetail.getContractCost().getCostType().getName());
				Label costDetail = new Label(invoiceDetail.getContractCost().getDetail());
				Label costStatus = new Label(invoiceDetail.getContractCost().getStatus().getName());
				BigDecimal amountValue = invoiceDetail.getContractCost().getAmount() == null ? new BigDecimal(0)
						: invoiceDetail.getContractCost().getAmount();
				Label amount = new Label(df.format(amountValue));

				BigDecimal bal = invoiceDetail.getContractCost().getAmount().subtract(contractInvoiceDetailService
						.findTotalInvoiceAmountByContractCost(invoiceDetail.getContractCost()));

				Label balAmount = new Label(df.format(bal));
				Label percentage = new Label(df.format(invoiceDetail.getPercentage()));
				Label currency = new Label(invoiceDetail.getContractCost().getCurrency().getName());
				CurrencyValue.setValue(invoiceDetail.getContractCost().getCurrency().getName());
				// Label id = new
				// Label(invoiceDetail.getContractCost().getId().toString());
				TextField payAmount = new TextField();
				Label costId = new Label(invoiceDetail.getContractCost().getId().toString());
				Button remove = new Button("Remove");
				remove.addClickListener(new RowDeleteListener(new Integer(j)));

				Object[] linesTypical = new Object[11];
				linesTypical[0] = contractRef;
				linesTypical[1] = resourceRef;
				linesTypical[2] = costId;
				linesTypical[3] = costType;
				linesTypical[5] = costDetail;
				linesTypical[4] = costStatus;
				linesTypical[6] = amount;
				linesTypical[7] = balAmount;
				linesTypical[8] = percentage;
				linesTypical[9] = payAmount;
				linesTypical[10] = currency;
				table.addItem(linesTypical, new Integer(j));
				j++;
			}
		}
		table.setPageLength(table.getItemIds().size());
		this.InvoiceDetailList.addAll(InvoiceDetailList);
		setCounterParty();
	}

	@Override
	public void initLinkInvoiceData(List<ContractInvoiceOffset> offsetss) {

		Set<Integer> existSet = new HashSet<Integer>();
		for (ContractInvoiceOffset invoiceOldOffset : this.InvoiceOffsetList) {
			existSet.add(invoiceOldOffset.getId());
		}

		for (ContractInvoiceOffset invoiceOffset : offsetss) {
			if (!existSet.contains(invoiceOffset.getId())) {
				InvoiceOffsetList.add(invoiceOffset);
			}
		}

		linkInvoiceContainer.removeAllItems();
		linkInvoiceContainer.addAll(InvoiceOffsetList);
		linkInvoiceTable.setPageLength(linkInvoiceContainer.size());
		setCounterParty();
		calculateAmount();

	}

	// 控制当前发票的交易单位
	private void setCounterParty() {
		boolean enabled = InvoiceDetailList.size() > 0 || InvoiceOffsetList.size() > 0;
		CounterpartyValue.setEnabled(!enabled);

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
		CounterpartyValue.setValue(company.getCompanyName());
	}

	private void calculateAmount() {
		DecimalFormat df = new DecimalFormat("##,###.##");
		BigDecimal amount = new BigDecimal(0);
		for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
			int id = (Integer) ids.next();
			com.vaadin.v7.data.Item item = table.getItem(id);
			TextField payAmountSelect = (TextField) (item.getItemProperty("payAmount").getValue());
			amount = amount.add(StringUtils.isTrimEmpty(payAmountSelect.getValue()) ? new BigDecimal(0)
					: new BigDecimal(payAmountSelect.getValue()));
		}
		for (ContractInvoiceOffset offset : InvoiceOffsetList) {
			ContractInvoice invoice = offset.getLinkContractInvoice();
			if (invoice.getAmount() != null) {
				amount = amount.subtract(invoice.getAmount());
			}
		}
		AmountValue.setValue(df.format(amount));
	}

	private VerticalLayout buildFileTable() {
		VerticalLayout fileLayout = new VerticalLayout();
		Label name = new Label(StringConstants.Attachment_upload);

		upLoadTable = new Table();
		upLoadTable.addStyleName("erp-table erp-table-striped");
		upLoadTable.setPageLength(5);
		upLoadTable.setWidth("100%");

		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		upLoadTable.setContainerDataSource(contractEventFileContainer);
		upLoadTable.setColumnHeader("fileName", StringConstants.FILE_NAME);
		upLoadTable.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		upLoadTable.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);
		upLoadTable.setColumnHeader("eventName", StringConstants.Contract_Event);
		upLoadTable.setColumnHeader("eventLinkType", StringConstants.Event_Type);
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
					return "";
				else
					return new Label(sdf.format(contractEventFile.getUploadTime()));
			}
		});
		upLoadTable.addGeneratedColumn("eventName", new ColumnGenerator() {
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
		upLoadTable.addGeneratedColumn("action", new ColumnGenerator() {

			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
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
		upLoadTable.setVisibleColumns("fileName", "upLoadUser", "uploadTime", "eventName", "eventLinkType", "action");
		fileLayout.addComponents(name, upLoadTable);

		return fileLayout;
	}

}
