package com.bpt.ui.view.physical.Contract;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.entity.User;
import com.bpt.service.CommodityService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.FtpService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.physical.Contract.AttachmentBrowseCenter.BrowseCenterView;
import com.bpt.ui.view.physical.Contract.Cost.ContractDetailCostView;
import com.bpt.ui.view.physical.Contract.MainDetail.AmendPriceComponentWindow;
import com.bpt.ui.view.physical.Contract.MainDetail.ViewPriceComponentWindow;
import com.bpt.ui.view.physical.Contract.Parameter.ContractDetailParameterView;
import com.bpt.ui.view.physical.Contract.PriceCenter.ContractPriceCenterView;
import com.bpt.util.FormatUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.TabSheet;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class BrowContractDetailWindow extends Window {

	private Label refName;
	private Label additionalRemarksLabel;
	private Label strategyLabel;
	private Label paymentTermsRemarksLabel;
	private Label ciqDueDateLabel;
	private Label offerConfirmationDate;
	private Label createDate;
	private Label status;
	private Label offerCounterparty;
	private Label role;
	private Label contractDate;
	private Label contractType;
	private Label counterparty;
	private Label scounterparty;
	private Label trader;
	private Label costCenter;
	private Label operationUser;
	private Label icounterparty;
	private Label broker;
	private Label counterpartyRef;
	private Label paymentTerm;
	private Label regardCounterparty;
	private Label paymentDueDate;
	private Label Scounterparty;
	private Label profitCenter;

	private Button restoreSubmit;

	// private Contract contract;

	// 主信息容器
	private ERPPanel mainInfoPanel;

	private ApplicationContext context;

	private Table table;

	private TabSheet tabSheet;

	private BeanItemContainer<ContractEventFile> contractEventFileContainer;

	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();

	private ContractShipmentEventService contractShipmentEventService;

	private ContractresourceService contractresourceService;

	private ContractService contractService;

	private ContractresourcePriceService contractresourcePriceService;

	private VerticalLayout commodityLayout;

	private ContractDetailParameterView parameterSheet;

	private ContractPriceCenterView contractPriceCenterView;
	
	private ContractDetailCostView contractCostView;

	private CommodityService commodityService;
	
	private BrowseCenterView browseCenterView;

	private FtpService ftpService;

	public BrowContractDetailWindow(@Autowired ApplicationContext context) {
		super(); // Set window caption
		center();

		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);

		contractresourceService = context.getBean(ContractresourceService.class);

		contractresourcePriceService = context.getBean(ContractresourcePriceService.class);

		contractService = context.getBean(ContractService.class);
		ftpService = context.getBean(FtpService.class);

		commodityService= context.getBean(CommodityService.class);
		
		this.context = context;
	}

	@PostConstruct
	private void initUI() {
		center();
		setModal(true);
		setCaption(StringConstants.Contract_Detail);
		setWidth("1200px");

		tabSheet = new TabSheet();
		tabSheet.setSizeFull();
		addStyleName("erp-tabs2");

		VerticalLayout layout = new VerticalLayout();
		layout.setMargin(true);
		layout.setSpacing(true);

		setContent(layout);

		layout.addComponent(tabSheet);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);

		tabSheet.addTab(mainLayout, "Main Detail");
		parameterSheet = context.getBean(ContractDetailParameterView.class);
		tabSheet.addTab(parameterSheet, "Parameter");
		contractPriceCenterView = context.getBean(ContractPriceCenterView.class);
		tabSheet.addTab(contractPriceCenterView, "Price Center");
		contractCostView = context.getBean(ContractDetailCostView.class);
		tabSheet.addTab(contractCostView, "Contract Cost");
		browseCenterView = context.getBean(BrowseCenterView.class);
		tabSheet.addTab(browseCenterView, "Contract File Center");

		// 自定义容器
		mainInfoPanel = new ERPPanel();
		mainInfoPanel.setHeader(StringConstants.Main_Detail);
		mainLayout.addComponent(mainInfoPanel);

		// 恢复合同
		restoreSubmit = new Button(StringConstants.Recover_Contract);
		restoreSubmit.addStyleName("erp-btn erp-primary");
		mainInfoPanel.addHeaderComponents(restoreSubmit);

		// gridview
		GridLayout mainInfo = new GridLayout(6, 10);
		mainInfo.addStyleName("erp-form-view");
		mainInfo.setWidth("100%");
		// mainInfo.setSpacing(true);
		mainInfoPanel.addBodyContent(mainInfo);
		// *********************** Line 1 **************************************
		// Contract Reference
		Label ContractReference = new Label(StringConstants.CONTRACT_REFERENCE);
		ContractReference.addStyleName("erp-control-label");
		refName = new Label();
		refName.addStyleName("erp-form-control");
		mainInfo.addComponent(ContractReference, 0, 0);
		mainInfo.addComponent(refName, 1, 0);

		// Role
		Label Role = new Label(StringConstants.USER_ROLE);
		Role.addStyleName("erp-control-label");
		role = new Label();
		role.addStyleName("erp-form-control");
		mainInfo.addComponent(Role, 2, 0);
		mainInfo.addComponent(role, 3, 0);

		// Status
		Label Status = new Label(StringConstants.STATUS);
		Status.addStyleName("erp-control-label");
		status = new Label();
		status.addStyleName("erp-form-control");
		mainInfo.addComponent(Status, 4, 0);
		mainInfo.addComponent(status, 5, 0);

		// *********************** Line 2 **************************************

		// Offer Counterparty
		Label OfferCounterparty = new Label(StringConstants.Offer_Counterparty);
		OfferCounterparty.addStyleName("erp-control-label");
		mainInfo.addComponent(OfferCounterparty, 0, 1);
		offerCounterparty = new Label();
		offerCounterparty.addStyleName("erp-form-control");
		mainInfo.addComponent(offerCounterparty, 1, 1);

		// Contract Counterparty
		Label Counterparty = new Label(StringConstants.Contract_Counterparty);
		Counterparty.addStyleName("erp-control-label");
		counterparty = new Label();
		counterparty.addStyleName("erp-form-control");
		mainInfo.addComponent(Counterparty, 2, 1);
		mainInfo.addComponent(counterparty, 3, 1);

		// LC issuer
		Scounterparty = new Label();
		Scounterparty.addStyleName("erp-control-label");
		scounterparty = new Label();
		scounterparty.addStyleName("erp-form-control");
		mainInfo.addComponent(Scounterparty, 4, 1);
		mainInfo.addComponent(scounterparty, 5, 1);

		// *********************** Line 3 **************************************
		// Settlement Counterparty
		Label Icounterparty = new Label(StringConstants.Settlement_Counterparty);
		Icounterparty.addStyleName("erp-control-label");
		icounterparty = new Label();
		icounterparty.addStyleName("erp-form-control");
		mainInfo.addComponent(Icounterparty, 0, 2);
		mainInfo.addComponent(icounterparty, 1, 2);

		// Regard as Counterparty
		Label RegardCounterparty = new Label(StringConstants.REGARD_AS_COUNTERPARY);
		RegardCounterparty.addStyleName("erp-control-label");
		regardCounterparty = new Label();
		regardCounterparty.addStyleName("erp-form-control");
		mainInfo.addComponent(RegardCounterparty, 2, 2);
		mainInfo.addComponent(regardCounterparty, 3, 2);

		// Broker
		Label Broker = new Label(StringConstants.Broker);
		Broker.addStyleName("erp-control-label");
		broker = new Label();
		broker.addStyleName("erp-form-control");
		mainInfo.addComponent(Broker, 4, 2);
		mainInfo.addComponent(broker, 5, 2);

		// *********************** Line 4 **************************************
		// Contract Date
		Label ContractDate = new Label(StringConstants.Contract_Date);
		ContractDate.addStyleName("erp-control-label");
		contractDate = new Label();
		contractDate.addStyleName("erp-form-control");
		mainInfo.addComponent(ContractDate, 0, 3);
		mainInfo.addComponent(contractDate, 1, 3);

		// Offer Confirmation Date
		Label OfferConfirmationDate = new Label(StringConstants.Offer_Confirmation_Date);
		OfferConfirmationDate.addStyleName("erp-control-label");
		// mainInfo.addComponent(OfferConfirmationDate, 2, 3);
		offerConfirmationDate = new Label();
		offerConfirmationDate.addStyleName("erp-form-control");
		// mainInfo.addComponent(offerConfirmationDate, 3, 3);

		// createDate
		Label createDateLabel = new Label(StringConstants.CREATE_DATE);
		createDateLabel.addStyleName("erp-control-label");
		mainInfo.addComponent(createDateLabel, 2, 3);
		createDate = new Label();
		createDate.addStyleName("erp-form-control");
		mainInfo.addComponent(createDate, 3, 3);

		// Contract Type
		Label ContractType = new Label(StringConstants.Contract_Type);
		ContractType.addStyleName("erp-control-label");
		contractType = new Label();
		contractType.addStyleName("erp-form-control");
		mainInfo.addComponent(ContractType, 4, 3);
		mainInfo.addComponent(contractType, 5, 3);

		// *********************** Line 5 **************************************
		// Counterparty Ref
		Label CounterpartyRef = new Label(StringConstants.Counterparty_Ref);
		CounterpartyRef.addStyleName("erp-control-label");
		counterpartyRef = new Label();
		counterpartyRef.addStyleName("erp-form-control");
		mainInfo.addComponent(CounterpartyRef, 0, 4);
		mainInfo.addComponent(counterpartyRef, 1, 4);

		// CIQ Due Date
		Label CiqDueDateLabel = new Label(StringConstants.CIQ_Due_Date);
		CiqDueDateLabel.addStyleName("erp-control-label");
		mainInfo.addComponent(CiqDueDateLabel, 2, 4);
		ciqDueDateLabel = new Label();
		ciqDueDateLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(ciqDueDateLabel, 3, 4, 5, 4);

		// *********************** Line 6 **************************************
		// Trader
		Label Trader = new Label(StringConstants.Trader);
		Trader.addStyleName("erp-control-label");
		trader = new Label();
		trader.addStyleName("erp-form-control");
		mainInfo.addComponent(Trader, 0, 5);
		mainInfo.addComponent(trader, 1, 5);

		// Cost Center
		Label CostCenter = new Label(StringConstants.Bussiness_Team);
		CostCenter.addStyleName("erp-control-label");
		costCenter = new Label();
		costCenter.addStyleName("erp-form-control");
		mainInfo.addComponent(CostCenter, 2, 5);
		mainInfo.addComponent(costCenter, 3, 5);

		// Operation User
		Label OperationUser = new Label(StringConstants.OPERATION_USER);
		OperationUser.addStyleName("erp-control-label");
		operationUser = new Label();
		operationUser.addStyleName("erp-form-control");
		mainInfo.addComponent(OperationUser, 4, 5);
		mainInfo.addComponent(operationUser, 5, 5);

		// *********************** Line 7 **************************************
		// PaymentDueDate
		Label PaymentDueDate = new Label(StringConstants.Payment_Due_Date);
		PaymentDueDate.addStyleName("erp-control-label");
		paymentDueDate = new Label();
		paymentDueDate.addStyleName("erp-form-control");
		mainInfo.addComponent(PaymentDueDate, 0, 6);
		mainInfo.addComponent(paymentDueDate, 1, 6);

		// Payment Terms
		Label PaymentTerms = new Label(StringConstants.Payment_Terms);
		PaymentTerms.addStyleName("erp-control-label");
		paymentTerm = new Label();
		paymentTerm.addStyleName("erp-form-control");
		mainInfo.addComponent(PaymentTerms, 2, 6);
		mainInfo.addComponent(paymentTerm, 3, 6);

		// Payment Terms
		Label ProfitCenter = new Label(StringConstants.ProfitCenter);
		ProfitCenter.addStyleName("erp-control-label");
		profitCenter = new Label();
		profitCenter.addStyleName("erp-form-control");
		mainInfo.addComponent(ProfitCenter, 4, 6);
		mainInfo.addComponent(profitCenter, 5, 6);

		// *********************** Line 8 **************************************
		// Payment Terms Remarks
		Label PaymentTermsRemarksLabel = new Label(StringConstants.Payment_Terms_Remarks);
		PaymentTermsRemarksLabel.addStyleName("erp-control-label");
		mainInfo.addComponent(PaymentTermsRemarksLabel, 0, 7);
		paymentTermsRemarksLabel = new Label();
		paymentTermsRemarksLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(paymentTermsRemarksLabel, 1, 7, 5, 7);

		// *********************** Line 9 **************************************
		// Strategy
		Label StrategyLabel = new Label(StringConstants.Strategy);
		StrategyLabel.addStyleName("erp-control-label");
		mainInfo.addComponent(StrategyLabel, 0, 8);
		strategyLabel = new Label();
		strategyLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(strategyLabel, 1, 8, 5, 8);

		// *********************** Line 10 ************************************
		// Additional Remarks
		Label AdditionalRemarksLabel = new Label(StringConstants.Additional_Remarks);
		AdditionalRemarksLabel.addStyleName("erp-control-label");
		mainInfo.addComponent(AdditionalRemarksLabel, 0, 9);
		additionalRemarksLabel = new Label();
		additionalRemarksLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(additionalRemarksLabel, 1, 9, 5, 9);

		// 右边的上传文件文件布局
		VerticalLayout rightlayout = new VerticalLayout();
		rightlayout.setSpacing(true);

		Label filename = new Label(StringConstants.Attachment_File);

		/**
		 * 文件表格展示
		 */
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");

		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		table.setContainerDataSource(contractEventFileContainer);
		table.setColumnHeader("fileName", StringConstants.FILE_NAME);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.setWidth("100%");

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
		table.setVisibleColumns("fileName", "action");
		rightlayout.addComponents(filename, table);

		mainLayout.addComponent(rightlayout);

		commodityLayout = new VerticalLayout();
		commodityLayout.setWidth("100%");
		commodityLayout.setCaption("Commodity");
		commodityLayout.setSpacing(true);

		mainLayout.addComponent(commodityLayout);
	}

	public void initBrowseData(Contract contract) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		// this.contract = contract;

		parameterSheet.initDate(contract, false);
		parameterSheet.setEnabled(false);
		contractPriceCenterView.initDate(contract, false);
		contractCostView.initDate(contract,false);
		browseCenterView.initDate(contract);

		if (contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_BUYER) {
		} else {
			List<Contractresource> resourceList = contractresourceService.findByContract(contract);
			Vector contractList = new Vector();
			for (Contractresource resource : resourceList) {
				if (resource.getCounterpartyResource() != null) {
					String contractId = resource.getCounterpartyResource().getContract().getContractId();
					if (!contractList.contains(contractId)) {
						contractList.add(contractId);
						BrowseCenterView importbrowseCenterView = context.getBean(BrowseCenterView.class);
						tabSheet.addTab(importbrowseCenterView, "Import Contract File Center");
						importbrowseCenterView.initDate(resource.getCounterpartyResource().getContract());
					}
				}
			}
		}

		if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractCancel) {
			restoreSubmit.setVisible(true);
			restoreSubmit.addClickListener(e -> {
				ContractStatus draftStatus = new ContractStatus();
				draftStatus.setId(ItemConstants.CONTRACT_STATUS_ContractDraft);
				contract.setStatusId(draftStatus);
				contract.setUpdateBy(getCurrentUser());
				contract.setUpdateTime(new Date());
				contractService.save(contract);

				close();
				ContractView view = (ContractView) UI.getCurrent().getNavigator().getCurrentView();
				view.refresh();
			});
		} else {
			restoreSubmit.setVisible(false);
		}

		if (contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_SELLER) {
			Scounterparty.setValue(StringConstants.LC_ISSUER + ":");
		} else {
			Scounterparty.setValue(StringConstants.LC_BENEFICIARY + ":");
		}

		refName.setValue(contract.getContractId());
		role.setValue(contract.getRoleId().getName());
		status.setValue(contract.getStatusId().getStatusName());
		counterpartyRef.setValue(contract.getCounterpartyRef());

		offerCounterparty.setValue(null);
		if (contract.getOfferCounterparty() != null)
			offerCounterparty.setValue(contract.getOfferCounterparty().getCompanyCode());

		counterparty.setValue(null);
		if (contract.getCounterpartyId() != null)
			counterparty.setValue(contract.getCounterpartyId().getCompanyCode());

		scounterparty.setValue(null);
		if (contract.getShipCounterpartyId() != null)
			scounterparty.setValue(contract.getShipCounterpartyId().getCompanyCode());

		icounterparty.setValue(null);
		if (contract.getInvoiceCounterpartyId() != null)
			icounterparty.setValue(contract.getInvoiceCounterpartyId().getCompanyCode());

		regardCounterparty.setValue(null);
		if (contract.getRegardCounterpartyId() != null)
			regardCounterparty.setValue(contract.getRegardCounterpartyId().getCompanyNameCn());

		broker.setValue(null);
		if (contract.getBroker() != null)
			broker.setValue(contract.getBroker().getCompanyCode());

		contractDate.setValue(null);
		if (contract.getContractDate() != null)
			contractDate.setValue(sdf.format(contract.getContractDate()));

		/*
		 * offerConfirmationDate.setValue(null); if
		 * (contract.getOfferConfirmationDate() != null)
		 * offerConfirmationDate.setValue(sdf.format(contract.
		 * getOfferConfirmationDate()));
		 */
		createDate.setValue(null);
		if (contract.getCreateTime() != null) {
			createDate.setValue(sdf.format(contract.getCreateTime()));
		}

		contractType.setValue(null);
		if (contract.getContractTypeId() != null)
			contractType.setValue(contract.getContractTypeId().getName());

		ciqDueDateLabel.setValue(null);
		if (contract.getCiqDueDate() != null)
			ciqDueDateLabel.setValue(contract.getCiqDueDate().toString());

		trader.setValue(null);
		if (contract.getTraderId() != null)
			trader.setValue(contract.getTraderId().getUserid());

		costCenter.setValue(null);
		if (contract.getCostCenter() != null)
			costCenter.setValue(contract.getCostCenter().getName());

		operationUser.setValue(null);
		if (contract.getOperationUserId() != null)
			operationUser.setValue(contract.getOperationUserId().getUserid());

		paymentDueDate.setValue(null);
		String name = "";
		String lastName = "";
		if (contract.getPaymentDueDate() != null) {
			name = contract.getPaymentDueDate();
			String preName = name.substring(0, 2);
			lastName = name.substring(2, name.length());
			if (preName.equals("LD")) {
				paymentDueDate.setValue(lastName + " Days" + " after B/L Issue Date");
			} else if (preName.equals("CD")) {
				paymentDueDate.setValue(lastName + " Days" + " after Contract Date");
			} else if (preName.equals("BD")) {
				paymentDueDate.setValue(lastName + " Days" + " Before Laycan Start");
			} else if (preName.equals("DD")) {
				paymentDueDate.setValue("Determine the date" + lastName);
			}
		}

		paymentTerm.setValue(null);
		if (contract.getPaymentTermId() != null)
			paymentTerm.setValue(contract.getPaymentTermId().getName());
		if (contract.getProfitCenter() != null)
			profitCenter.setValue(contract.getProfitCenter().getName());
		paymentTermsRemarksLabel.setValue(null);
		if (contract.getPaymentTermsRemarks() != null)
			paymentTermsRemarksLabel.setValue(contract.getPaymentTermsRemarks());

		strategyLabel.setValue(null);
		if (contract.getStrategy() != null)
			strategyLabel.setValue(contract.getStrategy());

		additionalRemarksLabel.setValue(null);
		if (contract.getAdditionalRemarks() != null)
			additionalRemarksLabel.setValue(contract.getAdditionalRemarks());

		Item contractEvent = new Item();
		contractEvent.setId(ItemConstants.ITEM_CONTRACT);

		ContractShipmentEvent contractShipmentEvent = contractShipmentEventService.findByContractAndEventId(contract,
				contractEvent);

		contractEventFileList.clear();

		if (contractShipmentEvent != null && contractShipmentEvent.getContractEventFileList() != null) {
			for (ContractEventFile contractEventFile : contractShipmentEvent.getContractEventFileList()) {
				contractEventFileList.add(contractEventFile);
			}
			contractEventFileContainer.removeAllItems();
			contractEventFileContainer.addAll(contractEventFileList);
		} else {
			contractEventFileContainer.removeAllItems();
		}

		table.setPageLength(table.getItemIds().size());

		// 初始化子项资源
		List<Contractresource> resourceList = contractresourceService.findByContract(contract);
		commodityLayout.removeAllComponents();
		if (resourceList.size() > 0) {
			int i = 1;
			for (Contractresource resourceItem : resourceList) {
				SimpleDateFormat sdfhms = new SimpleDateFormat("yyyy-MM-dd hh:MM:ss");
				// 自定义容器
				ERPPanel commodityInfoPanel = new ERPPanel();
				// commodityInfoPanel.addStyleName("erp-mr-10");
				if (contract.getRoleId() != null && contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_SELLER) {
					StringBuffer sb = new StringBuffer();
					sb.append("Batch").append(i).append(":").append(resourceItem.getResourceRef())
							.append(" ResourceID: <").append(resourceItem.getCounterpartyResource() == null ? ""
									: resourceItem.getCounterpartyResource().getResourceRef())
							.append(">");

					commodityInfoPanel.setHeader(sb.toString());
				} else {
					commodityInfoPanel.setHeader("Resource" + i + ": " + resourceItem.getResourceRef());
				}
				commodityLayout.addComponent(commodityInfoPanel);

				// gridview
				GridLayout commodityInfo = new GridLayout(4, 19);
				commodityInfo.addStyleName("erp-form-view");
				commodityInfo.setWidth("100%");
				// commodityInfo.setSpacing(true);
				commodityInfoPanel.addBodyContent(commodityInfo);

				// ************* Line 1 *****************
				Label Commodity = new Label(StringConstants.COMMODITY);
				Commodity.addStyleName("erp-control-label");
				Commodity commodity = commodityService.findById(resourceItem.getCommodityId());
				Label CommodityValue = new Label(commodity.getGroup().getName());
				CommodityValue.addStyleName("erp-form-control");

				Label Brand = new Label(StringConstants.Brand);
				Brand.addStyleName("erp-control-label");
				Label BrandValue = new Label(commodity.getName());
				BrandValue.addStyleName("erp-form-control");

				// ************* Line 2 *****************
				Label Quantity = new Label(StringConstants.QUANTITY);
				Quantity.addStyleName("erp-control-label");

				Label QuantityValue = new Label(NumberUtils.bigDecimalToString(resourceItem.getQuantity()));

				QuantityValue.addStyleName("erp-form-control");

				Label Tolerance = new Label("+" + NumberUtils.bigDecimalToString(resourceItem.getTolerancePlus())
						+ "%/-" + NumberUtils.bigDecimalToString(resourceItem.getToleranceMinus()) + "%");

				Tolerance.addStyleName("erp-form-control");

				// ************* Line 3 *****************
				Label unitform = new Label(StringConstants.Unit);
				unitform.addStyleName("erp-control-label");
				Label unit = new Label(resourceItem.getUint() == null ? "" : resourceItem.getUint().getName());
				unit.addStyleName("erp-form-control");

				Label currency = new Label(StringConstants.Currency);
				currency.addStyleName("erp-control-label");
				Label cuurencyValue = new Label(resourceItem.getCurrency().getName());
				cuurencyValue.addStyleName("erp-form-control");

				// ************* Line 4 *****************

				Label priceshortform = new Label(StringConstants.Price_Short_Form);
				priceshortform.addStyleName("erp-control-label");
				Label priceshortformValue = new Label(resourceItem.getPriceDetail());
				priceshortformValue.addStyleName("erp-form-control");

				// ************* Line 5 *****************
				Label priceformula = new Label(StringConstants.Laycan_Start_Date);
				priceformula.addStyleName("erp-control-label");
				Label priceformulaValue = new Label(resourceItem.getPriceFormula());
				priceformulaValue.addStyleName("erp-form-control");

				// ************* Line 6 *****************
				// Laycan Start Date
				Label laycanStartDateLabel = new Label(StringConstants.Laycan_Start_Date);
				laycanStartDateLabel.addStyleName("erp-control-label");

				Label laycanStartDateValue;
				if (resourceItem.getLaycanStartDate() != null)
					laycanStartDateValue = new Label(sdfhms.format(resourceItem.getLaycanStartDate()));
				else
					laycanStartDateValue = new Label();
				laycanStartDateValue.addStyleName("erp-form-control");

				// Laycan End Date
				Label laycanEndDateLabel = new Label(StringConstants.Laycan_End_Date);
				laycanEndDateLabel.addStyleName("erp-control-label");
				Label laycanEndDateValue;
				if (resourceItem.getLaycanEndDate() != null)
					laycanEndDateValue = new Label(sdfhms.format(resourceItem.getLaycanEndDate()));
				else
					laycanEndDateValue = new Label();
				laycanEndDateValue.addStyleName("erp-form-control");

				// ************* Line 7 *****************
				// Load Port
				Label loadPortLabel = new Label(StringConstants.Load_Port);
				loadPortLabel.addStyleName("erp-control-label");
				Label loadPortValue = new Label(
						resourceItem.getLoadPort() == null ? "" : resourceItem.getLoadPort().getName());
				loadPortValue.addStyleName("erp-form-control");

				// Load Start Date
				Label loadStartDateValueLabel = new Label(StringConstants.Load_Start_Date);
				loadStartDateValueLabel.addStyleName("erp-control-label");
				Label loadStartDateValue;
				if (resourceItem.getLoadDateStart() != null)
					loadStartDateValue = new Label(sdfhms.format(resourceItem.getLoadDateStart()));
				else
					loadStartDateValue = new Label();
				loadStartDateValue.addStyleName("erp-form-control");

				// Load End Date
				Label loadEndDateValueLabel = new Label(StringConstants.Load_End_Date);
				loadEndDateValueLabel.addStyleName("erp-control-label");
				Label loadEndDateValue;
				if (resourceItem.getLoadDateEnd() != null)
					loadEndDateValue = new Label(sdfhms.format(resourceItem.getLoadDateEnd()));
				else
					loadEndDateValue = new Label();
				loadEndDateValue.addStyleName("erp-form-control");

				// Discharging Port
				Label dischargingPortLabel = new Label(StringConstants.Discharging_Port);
				dischargingPortLabel.addStyleName("erp-control-label");
				Label dischargingPortValue = new Label(
						resourceItem.getDischargingPort() == null ? "" : resourceItem.getDischargingPort().getName());
				dischargingPortValue.addStyleName("erp-form-control");

				// Discharge End Date
				Label dischargeEndDateValueLabel = new Label(StringConstants.Discharge_End_Date);
				dischargeEndDateValueLabel.addStyleName("erp-control-label");
				Label dischargeEndDateValue;
				if (resourceItem.getUnloadDateEnd() != null)
					dischargeEndDateValue = new Label(sdfhms.format(resourceItem.getUnloadDateEnd()));
				else
					dischargeEndDateValue = new Label();
				dischargeEndDateValue.addStyleName("erp-form-control");

				// ************* Line 8 *****************
				// Incoterms
				Label incotermsLabel = new Label(StringConstants.Incoterms);
				incotermsLabel.addStyleName("erp-control-label");
				Label incotermsValue = new Label(
						resourceItem.getIncoterms() == null ? "" : resourceItem.getIncoterms().getName());
				incotermsValue.addStyleName("erp-form-control");
				incotermsValue.setWidth("100%");

				// Settlement
				Label settlementLabel = new Label(StringConstants.Settlement);
				settlementLabel.addStyleName("erp-control-label");
				Label settlementValue = new Label(
						resourceItem.getSettlement() == null ? "" : resourceItem.getSettlement().getName());
				settlementValue.addStyleName("erp-form-control");
				settlementValue.setWidth("100%");

				Label feSettlementLabel = new Label(StringConstants.Fe_Settlement);
				feSettlementLabel.addStyleName("erp-control-label");
				Label feSettlementValue = new Label(
						resourceItem.getFeSettlement() == null ? " " : resourceItem.getFeSettlement().getName());
				feSettlementValue.addStyleName("erp-form-control");
				feSettlementValue.setWidth("100%");

				Label chemicalSettlementLabel = new Label(StringConstants.Chemical_Settlement);
				chemicalSettlementLabel.addStyleName("erp-control-label");
				Label chemicalSettlementValue = new Label(resourceItem.getChemicalSettlement() == null ? " "
						: resourceItem.getChemicalSettlement().getName());
				chemicalSettlementValue.addStyleName("erp-form-control");
				chemicalSettlementValue.setWidth("100%");

				// ************* Line 10 *****************
				// Floor Price Applicable:
				Label isFloorPriceLabel = new Label(StringConstants.Floor_Price_Applicable);
				isFloorPriceLabel.addStyleName("erp-control-label");
				CheckBox isFloorPriceValue = new CheckBox();
				isFloorPriceValue.setEnabled(false);
				isFloorPriceValue.addStyleName("erp-checkbox");
				isFloorPriceValue.setWidth("100%");
				isFloorPriceValue
						.setValue(resourceItem.getIsFloorPrice() == null ? false : resourceItem.getIsFloorPrice());

				// ************* Line 11 *****************
				// Floor Price Details
				Label floorPriceDetailsLabel = new Label(StringConstants.Floor_Price_Details);
				floorPriceDetailsLabel.addStyleName("erp-control-label");
				Label floorPriceDetailsValue = new Label(
						resourceItem.getFloorPriceDetails() == null ? "" : resourceItem.getFloorPriceDetails());
				floorPriceDetailsValue.addStyleName("erp-form-control");
				floorPriceDetailsValue.setWidth("100%");

				// ************* Line 12 *****************
				// Notes
				Label memoLabel = new Label(StringConstants.Notes);
				memoLabel.addStyleName("erp-control-label");
				Label memoValue = new Label(resourceItem.getMemo() == null ? "" : resourceItem.getMemo());
				memoValue.addStyleName("erp-form-control");
				memoValue.setWidth("100%");

				// Turntime
				Label turntimeLabel = new Label(StringConstants.Turntime);
				turntimeLabel.addStyleName("erp-control-label");
				Label turntimeValue = new Label(resourceItem.getTurntime() == null ? "" : resourceItem.getTurntime());
				turntimeLabel.addStyleName("erp-form-control");

				// Demurrage Rate
				Label demurrageRateLabel = new Label(StringConstants.Demurrage_Rate);
				demurrageRateLabel.addStyleName("erp-control-label");
				Label demurrageRateValue = new Label(
						resourceItem.getDemurrageRate() == null ? "" : resourceItem.getDemurrageRate().toString());
				demurrageRateLabel.addStyleName("erp-form-control");

				// Latest shipment Date
				Label latestShipmentDateLabel = new Label(StringConstants.Latest_shipment_Date);
				latestShipmentDateLabel.addStyleName("erp-control-label");
				Label latestShipmentDateValue;
				if (resourceItem.getLatestShipmentDate() != null)
					latestShipmentDateValue = new Label(sdfhms.format(resourceItem.getLatestShipmentDate()));
				else
					latestShipmentDateValue = new Label();
				latestShipmentDateValue.addStyleName("erp-form-control");

				// Latest Arrival Date
				Label latestArrivalPeriodDateLabel = new Label(StringConstants.Latest_Arrival_Date);
				latestArrivalPeriodDateLabel.addStyleName("erp-control-label");
				Label latestArrivalPeriodDateValue;
				if (resourceItem.getLatestArrivalPeriodDate() != null)
					latestArrivalPeriodDateValue = new Label(sdfhms.format(resourceItem.getLatestArrivalPeriodDate()));
				else
					latestArrivalPeriodDateValue = new Label();
				latestArrivalPeriodDateValue.addStyleName("erp-form-control");

				commodityInfo.addComponent(Commodity, 0, 0);
				commodityInfo.addComponent(CommodityValue, 1, 0);
				commodityInfo.addComponent(Brand, 2, 0);
				commodityInfo.addComponent(BrandValue, 3, 0);
				commodityInfo.addComponent(Quantity, 0, 1);
				commodityInfo.addComponent(QuantityValue, 1, 1);
				commodityInfo.addComponent(Tolerance, 2, 1, 3, 1);
				commodityInfo.addComponent(unitform, 0, 2);
				commodityInfo.addComponent(unit, 1, 2);
				commodityInfo.addComponent(currency, 2, 2);
				commodityInfo.addComponent(cuurencyValue, 3, 2);
				commodityInfo.addComponent(priceshortform, 0, 3);
				commodityInfo.addComponent(priceshortformValue, 1, 3, 3, 3);
				commodityInfo.addComponent(priceformula, 0, 4);
				commodityInfo.addComponent(priceformulaValue, 1, 4, 3, 4);
				commodityInfo.addComponent(laycanStartDateLabel, 0, 5);
				commodityInfo.addComponent(laycanStartDateValue, 1, 5);
				commodityInfo.addComponent(laycanEndDateLabel, 2, 5);
				commodityInfo.addComponent(laycanEndDateValue, 3, 5);
				commodityInfo.addComponent(loadPortLabel, 0, 6);
				commodityInfo.addComponent(loadPortValue, 1, 6);
				commodityInfo.addComponent(loadStartDateValueLabel, 0, 9);
				commodityInfo.addComponent(loadStartDateValue, 1, 9);
				commodityInfo.addComponent(loadEndDateValueLabel, 2, 9);
				commodityInfo.addComponent(loadEndDateValue, 3, 9);
				commodityInfo.addComponent(dischargingPortLabel, 0, 10);
				commodityInfo.addComponent(dischargingPortValue, 1, 10);
				commodityInfo.addComponent(dischargeEndDateValueLabel, 2, 10);
				commodityInfo.addComponent(dischargeEndDateValue, 3, 10);
				commodityInfo.addComponent(incotermsLabel, 0, 11);
				commodityInfo.addComponent(incotermsValue, 1, 11);
				commodityInfo.addComponent(settlementLabel, 2, 11);
				commodityInfo.addComponent(settlementValue, 3, 11);
				commodityInfo.addComponent(feSettlementLabel, 0, 12);
				commodityInfo.addComponent(feSettlementValue, 1, 12);
				commodityInfo.addComponent(chemicalSettlementLabel, 2, 12);
				commodityInfo.addComponent(chemicalSettlementValue, 3, 12);
				commodityInfo.addComponent(isFloorPriceLabel, 0, 13);
				commodityInfo.addComponent(isFloorPriceValue, 1, 13, 3, 13);
				commodityInfo.addComponent(floorPriceDetailsLabel, 0, 14);
				commodityInfo.addComponent(floorPriceDetailsValue, 1, 14, 3, 14);
				commodityInfo.addComponent(memoLabel, 0, 15);
				commodityInfo.addComponent(memoValue, 1, 15, 3, 15);
				commodityInfo.addComponent(turntimeLabel, 0, 16);
				commodityInfo.addComponent(turntimeValue, 1, 16);
				commodityInfo.addComponent(demurrageRateLabel, 2, 16);
				commodityInfo.addComponent(demurrageRateValue, 3, 16);
				commodityInfo.addComponent(latestShipmentDateLabel, 0, 17);
				commodityInfo.addComponent(latestShipmentDateValue, 1, 17);
				commodityInfo.addComponent(latestArrivalPeriodDateLabel, 2, 17);
				commodityInfo.addComponent(latestArrivalPeriodDateValue, 3, 17);

				Table provisionalPriceTable = new Table();
				provisionalPriceTable.addStyleName("erp-table erp-table-striped");
				provisionalPriceTable.setCaption(StringConstants.Provisional_Price);
				provisionalPriceTable.setWidth("90%");
				BeanItemContainer<ContractResourcePrice> provisionalPriceContainer = new BeanItemContainer<ContractResourcePrice>(
						ContractResourcePrice.class);
				provisionalPriceTable.setContainerDataSource(provisionalPriceContainer);

				Item provisionalPriceType = new Item();
				provisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);
				provisionalPriceContainer.addAll(contractresourcePriceService
						.findByContractResourceAndPriceType(resourceItem, provisionalPriceType));
				provisionalPriceTable.setPageLength(provisionalPriceTable.getItemIds().size());

				provisionalPriceTable.setColumnHeader("componentName", StringConstants.COMPONENT_NAME);
				provisionalPriceTable.setColumnHeader("componentDetail", StringConstants.Detail);
				provisionalPriceTable.setColumnHeader("uom", StringConstants.UOM);
				provisionalPriceTable.setColumnHeader("precision", StringConstants.PRECISION);
				provisionalPriceTable.setColumnHeader("action", StringConstants.ACTION);

				provisionalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {
						ContractResourcePrice elementData = (ContractResourcePrice) itemId;
						return new Label(elementData.getUomType().getName());
					}
				});

				provisionalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {
						ContractResourcePrice elementData = (ContractResourcePrice) itemId;
						HorizontalLayout operationLayout = new HorizontalLayout();
						Button editButton = new Button("View");
						editButton.addClickListener(e -> {
							ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(context);
							editPriceComponentWindow.initValue(elementData);
							editPriceComponentWindow.setWidth("1500");
							UI.getCurrent().addWindow(editPriceComponentWindow);
						});

						editButton.setStyleName("link");
						operationLayout.addComponents(editButton);

						return operationLayout;
					}
				});
				provisionalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision",
						"action");

				commodityLayout.addComponents(provisionalPriceTable);

				Table finalPriceTable = new Table();
				finalPriceTable.addStyleName("erp-table erp-table-striped");
				finalPriceTable.setCaption("Final Price");
				finalPriceTable.setWidth("90%");
				BeanItemContainer<ContractResourcePrice> finalPriceContainer = new BeanItemContainer<ContractResourcePrice>(
						ContractResourcePrice.class);
				finalPriceTable.setContainerDataSource(finalPriceContainer);
				finalPriceTable.setColumnHeader("componentName", "Component Name");
				finalPriceTable.setColumnHeader("componentDetail", "Detail");
				finalPriceTable.setColumnHeader("uom", "UOM");
				finalPriceTable.setColumnHeader("precision", "Precision");
				finalPriceTable.setColumnHeader("action", "Action");

				Item finalPriceType = new Item();
				finalPriceType.setId(ItemConstants.ITEM_FINAL_PRICE);
				finalPriceContainer.addAll(
						contractresourcePriceService.findByContractResourceAndPriceType(resourceItem, finalPriceType));
				finalPriceTable.setPageLength(finalPriceTable.getItemIds().size());

				finalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {
						ContractResourcePrice elementData = (ContractResourcePrice) itemId;
						return new Label(elementData.getUomType().getName());
					}
				});

				finalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {
						ContractResourcePrice elementData = (ContractResourcePrice) itemId;
						HorizontalLayout operationLayout = new HorizontalLayout();
						Button editButton = new Button("View");
						editButton.addClickListener(e -> {
							ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(context);
							editPriceComponentWindow.initValue(elementData);
							editPriceComponentWindow.setWidth("1500");
							UI.getCurrent().addWindow(editPriceComponentWindow);
						});

						editButton.setStyleName("link");
						operationLayout.addComponents(editButton);

						return operationLayout;
					}
				});
				finalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision", "action");
				
				commodityLayout.addComponents(finalPriceTable);

				Table freightPriceTable = new Table();
				
				boolean freightIsVisible = false;
				if (resourceItem.getIncoterms() != null 
						&& resourceItem.getIncoterms().getId() == ItemEnum.getInstance().INCORTERM_TYPE_FOB.getId()) {
					freightIsVisible = true;
				}
				freightPriceTable.setVisible(freightIsVisible);

				BeanItemContainer freightPriceContainer = new BeanItemContainer<ContractResourcePrice>(
						ContractResourcePrice.class);
				
				Item freightPriceType = ItemEnum.getInstance().FREIGHT_PRICE.getItem();
				freightPriceContainer.addAll(
						contractresourcePriceService.findByContractResourceAndPriceType(resourceItem, freightPriceType));
				
				freightPriceTable.addStyleName("erp-table erp-table-striped");
				freightPriceTable.setCaption("Freight Price");
				freightPriceTable.setWidth("90%");
				
				freightPriceTable.setContainerDataSource(freightPriceContainer);

				freightPriceTable.setPageLength(freightPriceTable.getItemIds().size());

				freightPriceTable.setColumnHeader("componentName", "Component Name");
				freightPriceTable.setColumnHeader("componentDetail", "Detail");
				freightPriceTable.setColumnHeader("uom", "UOM");
				freightPriceTable.setColumnHeader("precision", "Precision");
				freightPriceTable.setColumnHeader("floorPriceApplicable", StringConstants.Floor_Price_Applicable);
				freightPriceTable.setColumnHeader("action", "Action");

				freightPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {
						ContractResourcePrice elementData = (ContractResourcePrice) itemId;
						if (elementData.getUomType() == null)
							return new Label();
						else
							return new Label(elementData.getUomType().getName());
					}
				});
				
				freightPriceTable.addGeneratedColumn("floorPriceApplicable", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {
						ContractResourcePrice elementData = (ContractResourcePrice) itemId;
						CheckBox IsFloorPrice = new CheckBox();
						IsFloorPrice.setEnabled(false);
						IsFloorPrice.setValue(elementData.getIsFloorPrice());
						return IsFloorPrice;
					}
				});

				freightPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {

						ContractResourcePrice elementData = (ContractResourcePrice) itemId;

						HorizontalLayout operationLayout = new HorizontalLayout();
						
						Button viewButton = new Button("View");
						viewButton.addClickListener(e -> {
							ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(context);
							editPriceComponentWindow.initValue(elementData);
							editPriceComponentWindow.setWidth("800px");
							UI.getCurrent().addWindow(editPriceComponentWindow);
						});

						viewButton.setStyleName("link");
						operationLayout.addComponents(viewButton);

						return operationLayout;
					}
				});
				freightPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision",
						"floorPriceApplicable", "action");

				commodityLayout.addComponents(freightPriceTable);

				Table commissionPriceTable = new Table();
			
				BeanItemContainer commissionPriceContainer = new BeanItemContainer<ContractResourcePrice>(
						ContractResourcePrice.class);
				
				Item commissionPriceType = ItemEnum.getInstance().COMMISION_PRICE.getItem();
				commissionPriceContainer.addAll(
						contractresourcePriceService.findByContractResourceAndPriceType(resourceItem, commissionPriceType));
				
				commissionPriceTable.addStyleName("erp-table erp-table-striped");
				commissionPriceTable.setCaption("Commission Price");
				commissionPriceTable.setWidth("90%");
				
				commissionPriceTable.setContainerDataSource(commissionPriceContainer);

				commissionPriceTable.setPageLength(commissionPriceTable.getItemIds().size());

				commissionPriceTable.setColumnHeader("componentName", "Component Name");
				commissionPriceTable.setColumnHeader("componentDetail", "Detail");
				commissionPriceTable.setColumnHeader("uom", "UOM");
				commissionPriceTable.setColumnHeader("precision", "Precision");
				commissionPriceTable.setColumnHeader("floorPriceApplicable", StringConstants.Floor_Price_Applicable);
				commissionPriceTable.setColumnHeader("action", "Action");

				commissionPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {
						ContractResourcePrice elementData = (ContractResourcePrice) itemId;
						if (elementData.getUomType() == null)
							return new Label();
						else
							return new Label(elementData.getUomType().getName());
					}
				});
				commissionPriceTable.addGeneratedColumn("floorPriceApplicable", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {
						ContractResourcePrice elementData = (ContractResourcePrice) itemId;
						CheckBox IsFloorPrice = new CheckBox();
						IsFloorPrice.setEnabled(false);
						IsFloorPrice.setValue(elementData.getIsFloorPrice());
						return IsFloorPrice;
					}
				});

				commissionPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
					@Override
					public Object generateCell(final Table source, final Object itemId, Object columnId) {

						ContractResourcePrice elementData = (ContractResourcePrice) itemId;

						HorizontalLayout operationLayout = new HorizontalLayout();
						Button editBtn = new Button("Edit");
						editBtn.setStyleName("link");
						operationLayout.addComponents(editBtn);
						
						Button viewButton = new Button("View");
						viewButton.addClickListener(e -> {
							ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(context);
							editPriceComponentWindow.initValue(elementData);
							editPriceComponentWindow.setWidth("800px");
							UI.getCurrent().addWindow(editPriceComponentWindow);
						});

						viewButton.setStyleName("link");
						operationLayout.addComponents(viewButton);

						return operationLayout;
					}
				});
				
				commissionPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision",
						"floorPriceApplicable", "action");

				commodityLayout.addComponents(commissionPriceTable);

				i++;
			}
		}
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
