package com.bpt.activiti.view;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.configure.FtpSource;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractAmend;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractResourcePrice;
import com.bpt.entity.ContractResourcePriceAmend;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.ContractresourceAmend;
import com.bpt.entity.Item;
import com.bpt.entity.ResourcePriceQp;
import com.bpt.entity.ResourcePriceQpAmend;
import com.bpt.service.ContractAmendService;
import com.bpt.service.ContractResourcePriceAmendService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceAmendService;
import com.bpt.service.ContractresourcePriceService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ResourcePriceQPService;
import com.bpt.service.ResourcePriceQpAmendService;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.view.physical.Contract.ContractView;
import com.bpt.ui.view.physical.Contract.MainDetail.AddCommodityWindow;
import com.bpt.ui.view.physical.Contract.MainDetail.AmendPriceComponentWindow;
import com.bpt.ui.view.physical.Contract.MainDetail.ViewPriceComponentWindow;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.shared.ui.MarginInfo;
import com.vaadin.shared.ui.label.ContentMode;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Button;
import com.vaadin.ui.CheckBox;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TabSheet;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.Window.CloseEvent;
import com.vaadin.ui.Window.CloseListener;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@UIScope
public class ContractApproveView extends CustomComponent {

	private Label refName;
	private Label additionalRemarksLabel;
	// private Label strategyLabel;
	private Label paymentTermsRemarksLabel;
	private Label ciqDueDateLabel;
	private Label offerConfirmationDate;
	private Label status;
	private Label offerCounterparty;
	private Label role;
	private Label contractDate;
	private Label contractType;
	private Label LongTermAmount;
	private Label longTermAmount;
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
	private Label PaymentDueDate;
	private Label Scounterparty;
	private HorizontalLayout layoutConfirmationDate;
	private Label createDate;

	private Contract contract;

	// Amend的合同
	private ContractAmend amendContract;

	// amend的操作服务类
	@Autowired
	private ContractAmendService contractAmendService;
	@Autowired
	private ContractService contractService;
	@Autowired
	private ContractresourceAmendService contractresourceAmendService;
	@Autowired
	private ContractResourcePriceAmendService contractResourcePriceAmendService;
	@Autowired
	private ResourcePriceQpAmendService resourcePriceQpAmendService;
	@Autowired
	private ResourcePriceQPService resourcePriceQPService;

	// 主信息容器
	private ERPPanel mainInfoPanel;

	private ApplicationContext context;

	private TabSheet tabSheet;
	private ContractParameterView parameterSheet;

	private Table table;

	private BeanItemContainer contractEventFileContainer;

	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();

	private ContractShipmentEventService contractShipmentEventService;

	private ContractresourceService contractresourceService;

	private ContractresourcePriceService contractresourcePriceService;

	private VerticalLayout commodityLayout;

	private TabSheet resourceTabSheet;

	public ContractApproveView(@Autowired ApplicationContext context) {
		super(); // Set window caption

		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);

		contractresourceService = context.getBean(ContractresourceService.class);

		contractresourcePriceService = context.getBean(ContractresourcePriceService.class);

		this.context = context;
	}

	@PostConstruct
	private void initUI() {

		tabSheet = new TabSheet();
		tabSheet.setSizeFull();
		addStyleName("erp-tabs2");

		setCompositionRoot(tabSheet);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-box-block");
		mainLayout.setMargin(true);
		mainLayout.setSpacing(true);

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		tabSheet.addTab(panel, "Main Detail");

		parameterSheet = context.getBean(ContractParameterView.class);
		tabSheet.addTab(parameterSheet, "Parameter");

		HorizontalLayout outLayout = new HorizontalLayout();
		outLayout.setSpacing(true);
		outLayout.setWidth("100%");
		mainLayout.addComponent(outLayout);

		// 自定义容器
		mainInfoPanel = new ERPPanel();
		mainInfoPanel.setHeader("Main Detail");
		outLayout.addComponent(mainInfoPanel);
		outLayout.setExpandRatio(mainInfoPanel, 3.0f);

		// gridview
		GridLayout mainInfo = new GridLayout(6, 10);
		mainInfo.addStyleName("erp-form-view");
		mainInfo.setWidth("100%");

		// mainInfo.setSpacing(true);
		mainInfoPanel.addBodyContent(mainInfo);
		// *********************** Line 1 **************************************
		// Contract Reference
		Label ContractReference = new Label(StringConstants.CONTRACT_REFERENCEE);
		ContractReference.addStyleName("erp-control-label");
		refName = new Label();
		refName.addStyleName("erp-form-control");

		// Role
		Label Role = new Label(StringConstants.CONTRACT_ROLE);
		Role.addStyleName("erp-control-label");
		role = new Label();
		role.addStyleName("erp-form-control");

		// Status
		Label Status = new Label(StringConstants.CONTRACT_STATUS);
		Status.addStyleName("erp-control-label");
		status = new Label();
		status.addStyleName("erp-form-control");

		// *********************** Line 2 **************************************

		// Offer Counterparty
		Label OfferCounterparty = new Label(StringConstants.CONTRACT_OFFER_COUNTERPARTY);
		OfferCounterparty.addStyleName("erp-control-label");

		offerCounterparty = new Label();
		offerCounterparty.addStyleName("erp-form-control");

		// Contract Counterparty
		Label Counterparty = new Label(StringConstants.CONTRACT_COUNTERPARTY);
		Counterparty.addStyleName("erp-control-label");
		counterparty = new Label();
		counterparty.addStyleName("erp-form-control");

		// LC issuer
		Scounterparty = new Label();
		Scounterparty.addStyleName("erp-control-label");
		scounterparty = new Label();
		scounterparty.addStyleName("erp-form-control");

		// *********************** Line 3 **************************************
		// Settlement Counterparty
		Label Icounterparty = new Label(StringConstants.SETTLEMENT_COUNTERPARTY);
		Icounterparty.addStyleName("erp-control-label");
		icounterparty = new Label();
		icounterparty.addStyleName("erp-form-control");

		// Regard as Counterparty
		Label RegardCounterparty = new Label(StringConstants.REGARD_AS_COUNTERPARY);
		RegardCounterparty.addStyleName("erp-control-label");
		regardCounterparty = new Label();
		regardCounterparty.addStyleName("erp-form-control");

		// Broker
		Label Broker = new Label(StringConstants.BROKER);
		Broker.addStyleName("erp-control-label");
		broker = new Label();
		broker.addStyleName("erp-form-control");

		// *********************** Line 4 **************************************
		// Contract Date
		Label ContractDate = new Label(StringConstants.CONTRACT_DATE);
		ContractDate.addStyleName("erp-control-label");
		contractDate = new Label();
		contractDate.addStyleName("erp-form-control");

		Label OfferConfirmationDate = new Label(StringConstants.OFFER_CONFIRMATION_DATE);
		// OfferConfirmationDate.setVisible(false);
		OfferConfirmationDate.addStyleName("erp-control-label");

		offerConfirmationDate = new Label();
		// offerConfirmationDate.setVisible(false);
		offerConfirmationDate.addStyleName("erp-form-control");

		layoutConfirmationDate = new HorizontalLayout();
		layoutConfirmationDate.setWidth("100%");
		layoutConfirmationDate.addComponent(offerConfirmationDate);

		// 录入日期，BE-482
		Label createDateLabel = new Label(StringConstants.CREATE_DATE);
		createDateLabel.addStyleName("erp-control-label");

		createDate = new Label();
		createDate.addStyleName("erp-form-control");

		// *********************** Line 5 **************************************
		// Contract Type
		Label ContractType = new Label(StringConstants.CONTRACT_TYPE);
		ContractType.addStyleName("erp-control-label");
		contractType = new Label();
		contractType.addStyleName("erp-form-control");

		LongTermAmount = new Label("　");
		LongTermAmount.addStyleName("erp-control-label");
		longTermAmount = new Label();
		longTermAmount.addStyleName("erp-form-control");

		// Counterparty Ref
		Label CounterpartyRef = new Label(StringConstants.COUNTERPARY_REF);
		CounterpartyRef.addStyleName("erp-control-label");
		counterpartyRef = new Label();
		counterpartyRef.addStyleName("erp-form-control");

		// CIQ Due Date
		Label CiqDueDateLabel = new Label(StringConstants.CIQ_DUE_DATE_AFTER_NOR);
		CiqDueDateLabel.addStyleName("erp-control-label");

		ciqDueDateLabel = new Label();
		ciqDueDateLabel.addStyleName("erp-form-control");

		// *********************** Line 6 **************************************
		// Trader
		Label Trader = new Label(StringConstants.TRADER);
		Trader.addStyleName("erp-control-label");
		trader = new Label();
		trader.addStyleName("erp-form-control");

		// Cost Center
		Label CostCenter = new Label(StringConstants.BUSSINESS_TEAM);
		CostCenter.addStyleName("erp-control-label");
		costCenter = new Label();
		costCenter.addStyleName("erp-form-control");

		// Operation User
		Label OperationUser = new Label(StringConstants.OPERATION_USER);
		OperationUser.addStyleName("erp-control-label");
		operationUser = new Label();
		operationUser.addStyleName("erp-form-control");

		// *********************** Line 7 **************************************
		// PaymentDueDate
		PaymentDueDate = new Label(StringConstants.PAYMENT_DUE_DATE);
		PaymentDueDate.addStyleName("erp-control-label");
		paymentDueDate = new Label();
		paymentDueDate.addStyleName("erp-form-control");

		// Payment Terms
		Label PaymentTerms = new Label(StringConstants.PAYMENT_TERMS);
		PaymentTerms.addStyleName("erp-control-label");
		paymentTerm = new Label();
		paymentTerm.addStyleName("erp-form-control");

		mainInfo.addComponent(ContractReference, 0, 0);
		mainInfo.addComponent(refName, 1, 0);
		mainInfo.addComponent(Role, 2, 0);
		mainInfo.addComponent(role, 3, 0);

		mainInfo.addComponent(OfferCounterparty, 0, 1);
		mainInfo.addComponent(offerCounterparty, 1, 1);
		mainInfo.addComponent(Counterparty, 0, 3);
		mainInfo.addComponent(counterparty, 1, 3);
		mainInfo.addComponent(RegardCounterparty, 0, 4);
		mainInfo.addComponent(regardCounterparty, 1, 4);
		mainInfo.addComponent(Scounterparty, 0, 5);
		mainInfo.addComponent(scounterparty, 1, 5);
		mainInfo.addComponent(Icounterparty, 0, 2);
		mainInfo.addComponent(icounterparty, 1, 2);

		mainInfo.addComponent(Broker, 4, 2);
		mainInfo.addComponent(broker, 5, 2);
		mainInfo.addComponent(ContractDate, 2, 1);
		mainInfo.addComponent(contractDate, 3, 1);
		mainInfo.addComponent(OfferConfirmationDate, 2, 3);
		mainInfo.addComponent(layoutConfirmationDate, 3, 3);
		mainInfo.addComponent(createDateLabel, 4, 3);
		mainInfo.addComponent(createDate, 5, 3);
		mainInfo.addComponent(ContractType, 4, 1);
		mainInfo.addComponent(contractType, 5, 1);
		mainInfo.addComponent(LongTermAmount, 2, 4);
		mainInfo.addComponent(longTermAmount, 3, 4);
		mainInfo.addComponent(CounterpartyRef, 4, 4);
		mainInfo.addComponent(counterpartyRef, 5, 4);
		mainInfo.addComponent(Trader, 2, 2);
		mainInfo.addComponent(trader, 3, 2);
		mainInfo.addComponent(PaymentDueDate, 2, 5);
		mainInfo.addComponent(paymentDueDate, 3, 5);
		mainInfo.addComponent(PaymentTerms, 4, 0);
		mainInfo.addComponent(paymentTerm, 5, 0);
		mainInfo.addComponent(CiqDueDateLabel, 4, 5);
		mainInfo.addComponent(ciqDueDateLabel, 5, 5);

		// *********************** Line 8 **************************************
		// Payment Terms Remarks
		Label PaymentTermsRemarksLabel = new Label(StringConstants.PAYMENT_TERMS_REMARKS);
		PaymentTermsRemarksLabel.addStyleName("erp-control-label");
		mainInfo.addComponent(PaymentTermsRemarksLabel, 0, 6);
		paymentTermsRemarksLabel = new Label();
		paymentTermsRemarksLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(paymentTermsRemarksLabel, 1, 6, 5, 6);

		// *********************** Line 9 **************************************
		// Strategy
		// Label StrategyLabel = new Label(StringConstants.STRATEGYY);
		// StrategyLabel.addStyleName("erp-control-label");
		// mainInfo.addComponent(StrategyLabel, 0, 8);
		// strategyLabel = new Label();
		// strategyLabel.addStyleName("erp-form-control");
		// mainInfo.addComponent(strategyLabel, 1, 8, 5, 8);

		// *********************** Line 10 ************************************
		// Additional Remarks
		Label AdditionalRemarksLabel = new Label(StringConstants.ADDITIONAL_REMARKS);
		AdditionalRemarksLabel.addStyleName("erp-control-label");
		mainInfo.addComponent(AdditionalRemarksLabel, 0, 7);
		additionalRemarksLabel = new Label();
		additionalRemarksLabel.addStyleName("erp-form-control");
		mainInfo.addComponent(additionalRemarksLabel, 1, 7, 5, 7);

		// ...................................
		// 自定义容器
		ERPPanel basicInfoPanel = new ERPPanel();
		basicInfoPanel.setHeader(StringConstants.Main_BASIC_INFO);
		outLayout.addComponent(basicInfoPanel);
		outLayout.setExpandRatio(basicInfoPanel, 1.0f);

		// gridview
		GridLayout basicInfo = new GridLayout(2, 3);
		basicInfo.addStyleName("erp-form-view");
		basicInfo.setWidth("100%");
		basicInfo.setColumnExpandRatio(0, 1f);
		basicInfo.setColumnExpandRatio(1, 1.5f);

		basicInfoPanel.addBodyContent(basicInfo);

		basicInfo.addComponent(Status, 0, 0);
		basicInfo.addComponent(status, 1, 0);

		basicInfo.addComponent(OperationUser, 0, 1);
		basicInfo.addComponent(operationUser, 1, 1);

		basicInfo.addComponent(CostCenter, 0, 2);
		basicInfo.addComponent(costCenter, 1, 2);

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
				FileDownloader fileDownloader = new FileDownloader(
						new StreamResource(context.getBean(FtpSource.class, newName), oldname));
				fileDownloader.extend(downloadButton);

				operationLayout.addComponents(downloadButton);
				return operationLayout;
			}
		});

		table.setVisibleColumns("fileName", "action");

		rightlayout.addComponents(filename, table);

		mainLayout.addComponent(rightlayout);

		commodityLayout = new VerticalLayout();
		commodityLayout.setWidth("100%");
		commodityLayout.setCaption("Commodity");
		commodityLayout.setMargin(new MarginInfo(true, false, false, false));
		commodityLayout.setSpacing(true);
		mainLayout.addComponent(commodityLayout);

		// 资源TabSheet
		resourceTabSheet = new TabSheet();
		resourceTabSheet.setWidth("100%");
		resourceTabSheet.addStyleName("erp-tabs2");
		commodityLayout.addComponent(resourceTabSheet);
	}

	public void initBrowseData(Contract initContract) {
		this.contract = initContract;
		this.amendContract = null;

		// Amend状态的合同 需要从数据库中重新取得最新的信息,防止修改后 直接显示修改效果

		if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendPost
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject) {
			this.amendContract = contractAmendService.findOne(contract.getId());
			this.contract = contractService.findById(contract.getId());
		}

		if (contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_SELLER) {
			Scounterparty.setValue(StringConstants.LC_ISSUER + ":");
		} else {
			Scounterparty.setValue(StringConstants.LC_BENEFICIARY + ":");
		}

		//
		// 初始化主项信息
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		refName.setValue(contract.getContractId());

		if (contract.getRoleId() != null)
			role.setValue(contract.getRoleId().getName());
		else
			role.setValue("");

		status.setValue(contract.getStatusId().getStatusName());
		counterpartyRef.setValue(contract.getCounterpartyRef());

		offerCounterparty.setContentMode(ContentMode.HTML);
		offerCounterparty.setValue(null);

		if (contract.getOfferCounterparty() != null) {
			String txt = contract.getOfferCounterparty().getCompanyName();
			if (amendContract != null) {
				String amendTxt = amendContract.getOfferCounterparty().getCompanyName();
				offerCounterparty.setValue(this.getAmend(txt, amendTxt));
			} else {
				offerCounterparty.setValue(txt);
			}
		}

		counterparty.setContentMode(ContentMode.HTML);
		counterparty.setValue(null);
		if (contract.getCounterpartyId() != null) {
			String txt = contract.getCounterpartyId().getCompanyName();
			if (amendContract != null) {
				String amendTxt = amendContract.getCounterpartyId().getCompanyName();
				counterparty.setValue(this.getAmend(txt, amendTxt));
			} else {
				counterparty.setValue(txt);
			}
		}
//			counterparty.setValue(contract.getCounterpartyId().getCompanyName());

		scounterparty.setContentMode(ContentMode.HTML);
		scounterparty.setValue(null);
		if (contract.getShipCounterpartyId() != null) {
			String txt = contract.getShipCounterpartyId().getCompanyName();
			if (amendContract != null) {
				String amendTxt = amendContract.getShipCounterpartyId().getCompanyName();
				scounterparty.setValue(this.getAmend(txt, amendTxt));
			} else {
				scounterparty.setValue(txt);
			}
		}
//			scounterparty.setValue(contract.getShipCounterpartyId().getCompanyName());

		icounterparty.setContentMode(ContentMode.HTML);
		icounterparty.setValue(null);
		if (contract.getInvoiceCounterpartyId() != null) {
			String txt = contract.getInvoiceCounterpartyId().getCompanyName();
			if (amendContract != null) {
				String amendTxt = amendContract.getInvoiceCounterpartyId().getCompanyName();
				icounterparty.setValue(this.getAmend(txt, amendTxt));
			} else {
				icounterparty.setValue(txt);
			}
		}
//			icounterparty.setValue(contract.getInvoiceCounterpartyId().getCompanyName());

		regardCounterparty.setContentMode(ContentMode.HTML);
		regardCounterparty.setValue(null);
		if (contract.getRegardCounterpartyId() != null) {
			String txt = contract.getRegardCounterpartyId().getCompanyNameCn();
			if (amendContract != null) {
				String amendTxt = amendContract.getRegardCounterpartyId().getCompanyNameCn();
				regardCounterparty.setValue(this.getAmend(txt, amendTxt));

			} else {
				regardCounterparty.setValue(txt);
				if (StringUtils.isTrimEmpty(txt)) {
					regardCounterparty.setValue(contract.getRegardCounterpartyId().getCompanyName());
				}
			}
			// regardCounterparty.setValue(contract.getRegardCounterpartyId().getCompanyNameCn());

		}

		broker.setContentMode(ContentMode.HTML);
		broker.setValue(null);
		if (contract.getBroker() != null) {

			String txt = contract.getBroker().getCompanyName();
			if (amendContract != null) {
				String amendTxt = amendContract.getBroker().getCompanyName();
				broker.setValue(this.getAmend(txt, amendTxt));
			} else {
				broker.setValue(txt);
			}
		
//			broker.setValue(contract.getBroker().getCompanyName());
		}

		contractDate.setContentMode(ContentMode.HTML);
		contractDate.setValue(null);
		String txt = "";
		String amendTxt = "";
		if (contract.getContractDate() != null) {
			txt = sdf.format(contract.getContractDate());
		} else {
			txt = "";
		}

		if (amendContract != null && amendContract.getContractDate() != null) {
			amendTxt = sdf.format(amendContract.getContractDate());
		} else {
			amendTxt = "";
		}
		contractDate.setValue(getAmend(txt, amendTxt));

		offerConfirmationDate.setContentMode(ContentMode.HTML);

		if (contract.getOfferConfirmationDate() != null) {
			txt = sdf.format(contract.getOfferConfirmationDate());
		} else {
			txt = "";
		}

		if (amendContract != null && amendContract.getOfferConfirmationDate() != null) {
			amendTxt = sdf.format(amendContract.getOfferConfirmationDate());
		} else {
			amendTxt = "";
		}

		offerConfirmationDate.setValue(getAmend(txt, amendTxt));

		createDate.setValue(null);
		if (contract.getCreateTime() != null) {
			createDate.setValue(sdf.format(contract.getCreateTime()));
		}else{
			createDate.setValue("");
		}

		txt = "";
		amendTxt = "";
		contractType.setValue(null);
		contractType.setContentMode(ContentMode.HTML);
		if (contract.getContractTypeId() != null) {

			txt = contract.getContractTypeId().getName();
			if (amendContract != null) {
				amendTxt = amendContract.getContractTypeId().getName();
				contractType.setValue(this.getAmend(txt, amendTxt));
			} else {
				contractType.setValue(txt);
			}

			if (txt.startsWith("LTC")) {
				LongTermAmount.setVisible(true);
				longTermAmount.setVisible(true);
				DecimalFormat df = new DecimalFormat("###,###,##0.00");
				LongTermAmount.setValue("Long Term Amount:");
				longTermAmount.setValue(df.format(contract.getLongTermAmount()));
			}else{
				LongTermAmount.setVisible(false);
				longTermAmount.setVisible(false);
				LongTermAmount.setValue("");
				longTermAmount.setValue("");
			}
		}

		ciqDueDateLabel.setContentMode(ContentMode.HTML);
		ciqDueDateLabel.setValue(null);
		txt = "";
		amendTxt = "";
		if (contract.getCiqDueDate() != null) {
			txt = contract.getCiqDueDate().toString();
		} else {
			txt = "";
		}

		if (amendContract != null && amendContract.getCiqDueDate() != null) {
			amendTxt = amendContract.getCiqDueDate().toString();
		} else {
			amendTxt = "";
		}
		ciqDueDateLabel.setValue(this.getAmend(txt, amendTxt) + " Days");

		txt = "";
		amendTxt = "";
		trader.setValue(null);
		trader.setContentMode(ContentMode.HTML);
		if (contract.getTraderId() != null) {
			txt = contract.getTraderId().getUserid();
			if (amendContract != null) {
				amendTxt = amendContract.getTraderId().getUserid();
				trader.setValue(this.getAmend(txt, amendTxt));
			} else {
				trader.setValue(txt);
			}

			// trader.setValue(contract.getTraderId().getUserid());
		}

		txt = "";
		amendTxt = "";
		costCenter.setValue(null);
		costCenter.setContentMode(ContentMode.HTML);

		if (contract.getCostCenter() != null) {
			txt = contract.getCostCenter().getName();
			if (amendContract != null) {
				amendTxt = amendContract.getCostCenter().getName();
				costCenter.setValue(this.getAmend(txt, amendTxt));
			} else {
				costCenter.setValue(txt);
			}
			// costCenter.setValue(contract.getCostCenter().getName());
		}

		txt = "";
		amendTxt = "";
		operationUser.setValue(null);
		operationUser.setContentMode(ContentMode.HTML);
		if (contract.getOperationUserId() != null) {
			txt = contract.getOperationUserId().getUserid();
			if (amendContract != null) {
				amendTxt = amendContract.getOperationUserId().getUserid();
				operationUser.setValue(this.getAmend(txt, amendTxt));
			} else {
				operationUser.setValue(txt);
			}
			// operationUser.setValue(contract.getOperationUserId().getUserid());
		}
		// zcx 初始化显示
		paymentDueDate.setValue(null);
		paymentDueDate.setContentMode(ContentMode.HTML);
		txt = "";
		amendTxt = "";
		if (contract.getPaymentDueDate() != null) {
			String name = contract.getPaymentDueDate();
			String preName = name.substring(0, 2);
			String lastName = name.substring(2, name.length());
			;
			if (preName.equals("LD")) {
				txt = lastName + " days after B/L Issue Date";
			} else if (preName.equals("CD")) {
				txt = lastName + " days after Contract Date";
			} else if (preName.equals("DD")) {
				txt = "Determine the date " + lastName;
			} else if (preName.equals("BD")) {
				txt = lastName + " days before Laycan Start";
			}
		}
		if (amendContract != null) {
			if (amendContract.getPaymentDueDate() != null) {
				String name = amendContract.getPaymentDueDate();
				String preName = name.substring(0, 2);
				String lastName = name.substring(2, name.length());
				;
				if (preName.equals("LD")) {
					amendTxt = lastName + " days after B/L Issue Date";
				} else if (preName.equals("CD")) {
					amendTxt = lastName + " days after Contract Date";
				} else if (preName.equals("DD")) {
					amendTxt = "Determine the date " + lastName;
				} else if (preName.equals("BD")) {
					amendTxt = lastName + " days before Laycan Start";
				}
			} else {
				amendTxt = " ";
			}
		}

		paymentDueDate.setValue(this.getAmend(txt, amendTxt));

		txt = "";
		amendTxt = "";
		paymentTerm.setValue(null);
		paymentTerm.setContentMode(ContentMode.HTML);
		if (contract.getPaymentTermId() != null) {

			txt = contract.getPaymentTermId().getName();
			if (amendContract != null) {
				amendTxt = amendContract.getPaymentTermId().getName();
				paymentTerm.setValue(this.getAmend(txt, amendTxt));
			} else {
				paymentTerm.setValue(txt);
			}

			// 根据paymentterm的值来定义label的值sj
			if (paymentTerm.getValue() != null && !paymentTerm.getValue().equals("")) {
				if (paymentTerm.getValue().equals("L/C")) {
					PaymentDueDate.setValue("latest LC issue date:");
				} else {
					PaymentDueDate.setValue("latest payment due date:");
				}
			} else {
				PaymentDueDate.setValue("latest LC issue date:");
			}
		}

		txt = "";
		amendTxt = "";
		paymentTermsRemarksLabel.setValue(null);
		paymentTermsRemarksLabel.setContentMode(ContentMode.HTML);
		if (contract.getPaymentTermsRemarks() != null) {
			txt = contract.getPaymentTermsRemarks();
		}
		if (amendContract != null && amendContract.getPaymentTermsRemarks() != null) {
			amendTxt = amendContract.getPaymentTermsRemarks();
		}
		paymentTermsRemarksLabel.setValue(this.getAmend(txt, amendTxt));

		txt = "";
		amendTxt = "";
		// strategyLabel.setValue(null);
		// strategyLabel.setContentMode(ContentMode.HTML);
		// if (contract.getStrategy() != null) {
		// txt = contract.getStrategy();
		// }
		// if (amendContract != null && amendContract.getStrategy() != null) {
		// amendTxt = amendContract.getStrategy();
		// }
		// strategyLabel.setValue(this.getAmend(txt, amendTxt));

		txt = "";
		amendTxt = "";
		additionalRemarksLabel.setValue(null);
		additionalRemarksLabel.setContentMode(ContentMode.HTML);
		if (contract.getAdditionalRemarks() != null) {
			txt = contract.getAdditionalRemarks();
		}
		if (amendContract != null && amendContract.getAdditionalRemarks() != null) {
			amendTxt = amendContract.getAdditionalRemarks();
		}

		additionalRemarksLabel.setValue(this.getAmend(txt, amendTxt));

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

		// 资源
		buildResourceInfo();
	}

	private void buildResourceInfo() {
		resourceTabSheet.removeAllComponents();

		// 初始化子项资源
		List<Contractresource> resources = contractresourceService.findByContract(contract);
		int i = 0;
		for (Contractresource resource : resources) {
			resourceTabSheet.addTab(buildResourceTab(resource, i)).setCaption(getResourceCaption(resource));
			i++;
		}

	}

	private VerticalLayout buildResourceTab(Contractresource resourceItem, int i) {
		VerticalLayout resourceLayout = new VerticalLayout();
		resourceLayout.setSpacing(true);
		List<ContractResourcePriceAmend> amendProvisionalPriceList = null;
		List<ContractResourcePriceAmend> amendFinalPriceList = null;

		ContractresourceAmend amendResource = null;

		if (contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendPost
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject) {
			amendResource = contractresourceAmendService.findOne(resourceItem.getId());
		}

		if (amendResource != null) {
			amendProvisionalPriceList = contractResourcePriceAmendService.findByResourceIdType(resourceItem.getId(),
					ItemConstants.ITEM_PROVISIONAL_PRICE);
			amendFinalPriceList = contractResourcePriceAmendService.findByResourceIdType(resourceItem.getId(),
					ItemConstants.ITEM_FINAL_PRICE);
		}

		SimpleDateFormat sdfhms = new SimpleDateFormat("yyyy-MM-dd");
		// 自定义容器
		ERPPanel commodityInfoPanel = new ERPPanel();
		// commodityInfoPanel.addStyleName("erp-mr-10");
		commodityInfoPanel.setCaption(StringConstants.COMMODITY_DESCRIPTION);

		String resourceRefTxt = "";

		if (contract.getRoleId() != null && contract.getRoleId().getId() != null
				&& contract.getRoleId().getId().intValue() == ItemConstants.ITEM_ROLE_SELLER) {
			StringBuffer sb = new StringBuffer();
			sb.append("Batch").append(i).append(":").append(resourceItem.getResourceRef()).append(" ResourceID: <")
					.append(resourceItem.getCounterpartyResource() == null ? ""
							: resourceItem.getCounterpartyResource().getResourceRef())
					.append(">");
			resourceRefTxt = sb.toString();
		} else {
			resourceRefTxt = "Resource" + i + ": " + resourceItem.getResourceRef();
		}

		if (amendResource != null) {
			String resourceAmendRefTxt = "";
			if (contract.getRoleId() != null && contract.getRoleId().getId() != null
					&& contract.getRoleId().getId().intValue() == ItemConstants.ITEM_ROLE_SELLER) {
				StringBuffer sb = new StringBuffer();
				sb.append("Batch").append(i).append(":").append(amendResource.getResourceRef()).append(" ResourceID: <")
						.append(amendResource.getCounterpartyResource() == null ? ""
								: amendResource.getCounterpartyResource().getResourceRef())
						.append(">");
				resourceAmendRefTxt = sb.toString();
			} else {
				resourceAmendRefTxt = "Resource" + i + ": " + amendResource.getResourceRef();
			}

			// resourceRefTxt =
			// this.getAmend(resourceRefTxt,resourceAmendRefTxt);
			resourceRefTxt = resourceAmendRefTxt;
		}

		commodityInfoPanel.setHeader(resourceRefTxt);

		resourceLayout.addComponent(commodityInfoPanel);

		// gridview
		GridLayout commodityInfo = new GridLayout(4, 21);
		commodityInfo.addStyleName("erp-form-view");
		commodityInfo.setWidth("100%");
		// commodityInfo.setSpacing(true);
		commodityInfoPanel.addBodyContent(commodityInfo);

		// ************* Line 1 *****************
		Label Commodity = new Label(StringConstants.COMMODITY + ":");
		Commodity.addStyleName("erp-control-label");
		Label CommodityValue = new Label();
		CommodityValue.setContentMode(ContentMode.HTML);
		String commodityTxt = "";
		if (resourceItem.getCommodity() != null && resourceItem.getCommodity().getGroup() != null) {
			commodityTxt = resourceItem.getCommodity().getGroup().getName();
			// CommodityValue.setValue(resourceItem.getCommodity().getGroup().getName());
		}

		if (amendResource != null && amendResource.getCommodity() != null
				&& amendResource.getCommodity().getGroup() != null && !commodityTxt.equals("")) {
			commodityTxt = this.getAmend(commodityTxt, amendResource.getCommodity().getGroup().getName());
		}

		CommodityValue.setValue(commodityTxt);

		CommodityValue.addStyleName("erp-form-control");

		Label Brand = new Label(StringConstants.Brand + ":");
		Brand.addStyleName("erp-control-label");
		Label BrandValue = new Label();
		BrandValue.setContentMode(ContentMode.HTML);

		String txt = "";
		String amendTxt = "";

		if (resourceItem.getCommodity() != null) {
			txt = resourceItem.getCommodity().getName();
			amendTxt = "";
			if (amendResource != null && amendResource.getCommodity() != null) {
				amendTxt = amendResource.getCommodity().getName();
			}
			BrandValue.setValue(this.getAmend(txt, amendTxt));
		}
		BrandValue.addStyleName("erp-form-control");

		// ************* Line 2 *****************
		Label commodityNameCn = new Label(StringConstants.Commodity_CN + ":");
		commodityNameCn.addStyleName("erp-control-label");
		Label commodityNameCnValue = new Label(
				resourceItem.getCommodity() == null ? "" : resourceItem.getCommodity().getCnName());
		commodityNameCnValue.addStyleName("erp-form-control");

		Label Quantity = new Label(StringConstants.QUANTITY + ":");
		Quantity.addStyleName("erp-control-label");
		DecimalFormat df = new DecimalFormat("###,###,##0.00");
		Label QuantityValue = new Label(df.format(resourceItem.getQuantity()));
		QuantityValue.addStyleName("erp-form-control");

		String quantityTxt = df.format(resourceItem.getQuantity());
		QuantityValue.setContentMode(ContentMode.HTML);

		QuantityValue.setValue(quantityTxt);

		if (amendResource != null && amendResource.getQuantity() != null
				&& !amendResource.getQuantity().equals(resourceItem.getQuantity())) {
			QuantityValue.setValue(this.getAmend(quantityTxt, df.format(amendResource.getQuantity())));
		}

		Label Tolerance = new Label();
		Tolerance.setContentMode(ContentMode.HTML);

		txt = "+" + new Double(resourceItem.getTolerancePlus()).toString() + "%/-"
				+ new Double(resourceItem.getToleranceMinus()).toString() + "%";
		amendTxt = "";
		if (amendResource != null) {
			amendTxt = "+" + new Double(amendResource.getTolerancePlus()).toString() + "%/-"
					+ new Double(amendResource.getToleranceMinus()).toString() + "%";
		}
		Tolerance.setValue(this.getAmend(txt, amendTxt));

		Tolerance.addStyleName("erp-form-control");

		// ************* Line 3 *****************
		Label unitform = new Label(StringConstants.Unit + ":");
		unitform.addStyleName("erp-control-label");
		Label unit = new Label();
		unit.setContentMode(ContentMode.HTML);
		txt = resourceItem.getUint() == null ? "" : resourceItem.getUint().getName();
		amendTxt = "";

		if (amendResource != null) {
			amendTxt = amendResource.getUint() == null ? " " : amendResource.getUint().getName();
		}
		unit.setValue(this.getAmend(txt, amendTxt));

		unit.addStyleName("erp-form-control");

		Label currency = new Label(StringConstants.Currency + ":");
		currency.addStyleName("erp-control-label");
		Label cuurencyValue = new Label();
		cuurencyValue.setContentMode(ContentMode.HTML);

		txt = resourceItem.getCurrency() == null ? "" : resourceItem.getCurrency().getName();
		amendTxt = "";
		if (amendResource != null) {
			amendTxt = amendResource.getCurrency() == null ? " " : amendResource.getCurrency().getName();
		}
		cuurencyValue.setValue(this.getAmend(txt, amendTxt));

		cuurencyValue.addStyleName("erp-form-control");

		// ************* Line 4 *****************

		Label priceshortform = new Label(StringConstants.Price_Short_Form + ":");
		priceshortform.addStyleName("erp-control-label");
		Label priceshortformValue = new Label();
		priceshortformValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getPriceDetail();
		amendTxt = "";
		if (amendResource != null) {
			amendTxt = amendResource.getPriceDetail();
		}
		priceshortformValue.setValue(this.getAmend(txt, amendTxt));

		priceshortformValue.addStyleName("erp-form-control");

		// ************* Line 5 *****************
		Label priceformula = new Label(StringConstants.Price_Details + ":");
		priceformula.addStyleName("erp-control-label");
		Label priceformulaValue = new Label();
		amendTxt = "";
		txt = resourceItem.getPriceFormula();
		if (amendResource != null) {
			amendTxt = amendResource.getPriceFormula();
		}
		priceformulaValue.setContentMode(ContentMode.HTML);
		priceformulaValue.setValue(this.getAmend(txt, amendTxt));

		priceformulaValue.addStyleName("erp-form-control");

		// ************* Line 6 *****************
		// Laycan Start Date
		Label laycanStartDateLabel = new Label(StringConstants.Laycan_Start_Date + ":");
		laycanStartDateLabel.addStyleName("erp-control-label");

		Label laycanStartDateValue = new Label();
		laycanStartDateValue.setContentMode(ContentMode.HTML);
		txt = "";
		amendTxt = "";
		if (resourceItem.getLaycanStartDate() != null) {
			txt = sdfhms.format(resourceItem.getLaycanStartDate());
		}
		if (amendResource != null) {
			if (amendResource.getLaycanStartDate() != null) {
				amendTxt = sdfhms.format(amendResource.getLaycanStartDate());
			} else {
				amendTxt = " ";
			}
		}
		laycanStartDateValue.setValue(this.getAmend(txt, amendTxt));

		laycanStartDateValue.addStyleName("erp-form-control");

		// Laycan End Date
		Label laycanEndDateLabel = new Label(StringConstants.Laycan_End_Date + ":");
		laycanEndDateLabel.addStyleName("erp-control-label");
		Label laycanEndDateValue = new Label();
		laycanEndDateValue.setContentMode(ContentMode.HTML);
		txt = "";
		amendTxt = "";
		if (resourceItem.getLaycanEndDate() != null) {
			txt = sdfhms.format(resourceItem.getLaycanEndDate());
		}
		if (amendResource != null) {
			if (amendResource.getLaycanEndDate() != null) {
				amendTxt = sdfhms.format(amendResource.getLaycanEndDate());
			} else {
				amendTxt = " ";
			}
		}
		laycanEndDateValue.setValue(this.getAmend(txt, amendTxt));

		laycanEndDateValue.addStyleName("erp-form-control");

		// ************* Line 7 *****************
		// Load Port
		Label loadPortLabel = new Label(StringConstants.Load_Port + ":");
		loadPortLabel.addStyleName("erp-control-label");
		Label loadPortValue = new Label();

		loadPortValue.setContentMode(ContentMode.HTML);

		txt = resourceItem.getLoadPort() == null ? "" : resourceItem.getLoadPort().getName();
		amendTxt = "";
		if (amendResource != null) {
			amendTxt = resourceItem.getLoadPort() == null ? " " : resourceItem.getLoadPort().getName();
		}

		loadPortValue.setValue(this.getAmend(txt, amendTxt));

		loadPortValue.addStyleName("erp-form-control");

		// Load Start Date
		// Label loadStartDateValueLabel = new Label("Load Start
		// Date:");
		// loadStartDateValueLabel.addStyleName("erp-control-label");
		// Label loadStartDateValue;
		// if (resourceItem.getLoadDateStart() != null)
		// loadStartDateValue = new
		// Label(sdfhms.format(resourceItem.getLoadDateStart()));
		// else
		// loadStartDateValue = new Label();
		// loadStartDateValue.addStyleName("erp-form-control");

		// Load End Date
		// Label loadEndDateValueLabel = new Label("Load End Date:");
		// loadEndDateValueLabel.addStyleName("erp-control-label");
		// Label loadEndDateValue;
		// if (resourceItem.getLoadDateEnd() != null)
		// loadEndDateValue = new
		// Label(sdfhms.format(resourceItem.getLoadDateEnd()));
		// else
		// loadEndDateValue = new Label();
		// loadEndDateValue.addStyleName("erp-form-control");

		// Discharging Port
		Label dischargingPortLabel = new Label(StringConstants.Discharging_Port + ":");
		dischargingPortLabel.addStyleName("erp-control-label");
		Label dischargingPortValue = new Label();
		dischargingPortValue.setContentMode(ContentMode.HTML);

		txt = resourceItem.getDischargingPort() == null ? "" : resourceItem.getDischargingPort().getName();
		amendTxt = "";

		if (amendResource != null) {
			amendTxt = amendResource.getDischargingPort() == null ? " " : amendResource.getDischargingPort().getName();
		}
		dischargingPortValue.setValue(this.getAmend(txt, amendTxt));

		dischargingPortValue.addStyleName("erp-form-control");

		// Discharge End Date
		// Label dischargeEndDateValueLabel = new Label("Discharge End
		// Date:");
		// dischargeEndDateValueLabel.addStyleName("erp-control-label");
		// Label dischargeEndDateValue;
		// if (resourceItem.getUnloadDateEnd() != null)
		// dischargeEndDateValue = new
		// Label(sdfhms.format(resourceItem.getUnloadDateEnd()));
		// else
		// dischargeEndDateValue = new Label();
		// dischargeEndDateValue.addStyleName("erp-form-control");

		// ************* Line 8 *****************
		// Incoterms
		Label incotermsLabel = new Label(StringConstants.Incoterms + ":");
		incotermsLabel.addStyleName("erp-control-label");
		Label incotermsValue = new Label();
		incotermsValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getIncoterms() == null ? "" : resourceItem.getIncoterms().getName();
		amendTxt = "";

		if (amendResource != null) {
			amendTxt = amendResource.getIncoterms() == null ? " " : amendResource.getIncoterms().getName();
		}
		incotermsValue.setValue(this.getAmend(txt, amendTxt));

		incotermsValue.addStyleName("erp-form-control");
		incotermsValue.setWidth("100%");

		// Basis Port
		Label basisPortLabel = new Label(StringConstants.BASIS_PORT + ":");
		basisPortLabel.addStyleName("erp-control-label");
		Label basisPortValue = new Label();
		basisPortValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getBasisPort() == null ? "" : resourceItem.getBasisPort().getName();
		amendTxt = "";

		if (amendResource != null) {
			amendTxt = amendResource.getBasisPort() == null ? " " : amendResource.getBasisPort().getName();
		}
		basisPortValue.setValue(this.getAmend(txt, amendTxt));

		basisPortValue.addStyleName("erp-form-control");
		basisPortValue.setWidth("100%");

		// Settlement
		Label settlementLabel = new Label(StringConstants.Weight_Settlement + ":");
		settlementLabel.addStyleName("erp-control-label");
		Label settlementValue = new Label();
		settlementValue.setContentMode(ContentMode.HTML);

		txt = resourceItem.getSettlement() == null ? "" : resourceItem.getSettlement().getName();
		amendTxt = "";

		if (amendResource != null) {
			amendTxt = amendResource.getSettlement() == null ? " " : amendResource.getSettlement().getName();
		}
		settlementValue.setValue(this.getAmend(txt, amendTxt));

		settlementValue.addStyleName("erp-form-control");
		settlementValue.setWidth("100%");

		Label priceUintLabel = new Label(StringConstants.Unit_Settlement + ":");
		priceUintLabel.addStyleName("erp-control-label");
		Label priceUintValue = new Label();
		priceUintValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getPriceUint() == null ? "" : resourceItem.getPriceUint().getName();
		amendTxt = "";

		if (amendResource != null) {
			amendTxt = amendResource.getPriceUint() == null ? " " : amendResource.getPriceUint().getName();
		}
		priceUintValue.setValue(this.getAmend(txt, amendTxt));

		priceUintValue.addStyleName("erp-form-control");
		priceUintValue.setWidth("100%");

		Label feSettlementLabel = new Label(StringConstants.Fe_Settlement + ":");
		feSettlementLabel.addStyleName("erp-control-label");
		Label feSettlementValue = new Label();
		feSettlementValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getFeSettlement() == null ? "" : resourceItem.getFeSettlement().getName();
		amendTxt = "";
		if (amendResource != null) {
			amendTxt = amendResource.getFeSettlement() == null ? " " : amendResource.getFeSettlement().getName();
		}
		feSettlementValue.setValue(this.getAmend(txt, amendTxt));

		feSettlementValue.addStyleName("erp-form-control");
		feSettlementValue.setWidth("100%");

		Label chemicalSettlementLabel = new Label(StringConstants.Chemical_Settlement + ":");
		chemicalSettlementLabel.addStyleName("erp-control-label");
		Label chemicalSettlementValue = new Label();
		chemicalSettlementValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getChemicalSettlement() == null ? "" : resourceItem.getChemicalSettlement().getName();
		amendTxt = "";
		if (amendResource != null) {
			amendTxt = amendResource.getChemicalSettlement() == null ? " "
					: amendResource.getChemicalSettlement().getName();
		}

		chemicalSettlementValue.setValue(this.getAmend(txt, amendTxt));

		chemicalSettlementValue.addStyleName("erp-form-control");
		chemicalSettlementValue.setWidth("100%");

		// ************* Line 10 *****************
		// Floor Price Applicable:
		Label isFloorPriceLabel = new Label(StringConstants.Floor_Price_Applicable + ":");
		isFloorPriceLabel.addStyleName("erp-control-label");
		CheckBox isFloorPriceValue = new CheckBox();
		isFloorPriceValue.setEnabled(false);
		isFloorPriceValue.addStyleName("erp-checkbox");
		isFloorPriceValue.setWidth("100%");
		isFloorPriceValue.setValue(resourceItem.getIsFloorPrice() == null ? false : resourceItem.getIsFloorPrice());

		// ************* Line 11 *****************
		// Floor Price Details
		Label floorPriceDetailsLabel = new Label(StringConstants.Floor_Price_Details + ":");
		floorPriceDetailsLabel.addStyleName("erp-control-label");
		Label floorPriceDetailsValue = new Label();
		floorPriceDetailsValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getFloorPriceDetails() == null ? "" : resourceItem.getFloorPriceDetails();
		amendTxt = "";
		if (amendResource != null) {
			amendTxt = amendResource.getFloorPriceDetails() == null ? " " : amendResource.getFloorPriceDetails();
		}
		floorPriceDetailsValue.setValue(this.getAmend(txt, amendTxt));
		floorPriceDetailsValue.addStyleName("erp-form-control");
		floorPriceDetailsValue.setWidth("100%");

		// ************* Line 12 *****************
		// Notes
		Label memoLabel = new Label(StringConstants.Notes + ":");
		memoLabel.addStyleName("erp-control-label");
		Label memoValue = new Label();
		memoValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getMemo() == null ? "" : resourceItem.getMemo();
		amendTxt = "";

		if (amendResource != null) {
			amendTxt = amendResource.getMemo() == null ? " " : amendResource.getMemo();
		}
		memoValue.setValue(this.getAmend(txt, amendTxt));

		memoValue.addStyleName("erp-form-control");
		memoValue.setWidth("100%");

		// Turntime
		Label turntimeLabel = new Label(StringConstants.Turntime + ":");
		turntimeLabel.addStyleName("erp-control-label");
		Label turntimeValue = new Label();
		turntimeValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getTurntime() == null ? "" : resourceItem.getTurntime();
		amendTxt = "";

		if (amendResource != null) {
			amendTxt = amendResource.getTurntime() == null ? " " : amendResource.getTurntime();
		}
		turntimeValue.setValue(this.getAmend(txt, amendTxt));
		turntimeValue.addStyleName("erp-form-control");
		turntimeValue.setWidth("100%");
		// Demurrage Rate
		Label demurrageRateLabel = new Label(StringConstants.Demurrage_Rate + ":");
		demurrageRateLabel.addStyleName("erp-control-label");
		Label demurrageRateValue = new Label();
		demurrageRateValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getDemurrageRate() == null ? "" : resourceItem.getDemurrageRate().toString();
		amendTxt = "";
		if (amendResource != null) {
			amendTxt = amendResource.getDemurrageRate() == null ? " " : amendResource.getDemurrageRate().toString();
		}
		demurrageRateValue.setValue(this.getAmend(txt, amendTxt));
		demurrageRateValue.addStyleName("erp-form-control");
		demurrageRateValue.setWidth("100%");

		// Latest shipment Date
		Label latestShipmentDateLabel = new Label(StringConstants.Latest_shipment_Date + ":");
		latestShipmentDateLabel.addStyleName("erp-control-label");
		Label latestShipmentDateValue = new Label();
		latestShipmentDateValue.setContentMode(ContentMode.HTML);
		txt = "";
		amendTxt = "";
		if (resourceItem.getLatestShipmentDate() != null) {
			txt = sdfhms.format(resourceItem.getLatestShipmentDate());
		}
		if (amendResource != null) {
			if (amendResource.getLatestShipmentDate() != null) {
				amendTxt = sdfhms.format(amendResource.getLatestShipmentDate());
			} else {
				amendTxt = " ";
			}
		}
		latestShipmentDateValue.setValue(this.getAmend(txt, amendTxt));

		latestShipmentDateValue.addStyleName("erp-form-control");

		// Latest Arrival Date
		Label latestArrivalPeriodDateLabel = new Label(StringConstants.Latest_Arrival_Date + ":");
		latestArrivalPeriodDateLabel.addStyleName("erp-control-label");
		Label latestArrivalPeriodDateValue = new Label();
		latestArrivalPeriodDateValue.setContentMode(ContentMode.HTML);
		txt = "";
		amendTxt = "";
		if (resourceItem.getLatestArrivalPeriodDate() != null) {
			txt = sdfhms.format(resourceItem.getLatestArrivalPeriodDate());
		}
		if (amendResource != null) {
			if (amendResource.getLatestArrivalPeriodDate() != null) {
				amendTxt = sdfhms.format(amendResource.getLatestArrivalPeriodDate());
			} else {
				amendTxt = " ";
			}
		}
		latestArrivalPeriodDateValue.setValue(this.getAmend(txt, amendTxt));

		latestArrivalPeriodDateValue.addStyleName("erp-form-control");

		// latestLcDate
		Label latestLcDateLabel = new Label(StringConstants.LATEST_LC_DATE + ":");
		latestLcDateLabel.addStyleName("erp-control-label");
		Label latestLcDateValue = new Label();
		latestLcDateValue.setContentMode(ContentMode.HTML);
		txt = "";
		amendTxt = "";
		if (resourceItem.getLatestLcDate() != null) {
			txt = sdfhms.format(resourceItem.getLatestLcDate());
		}
		if (amendResource != null) {
			if (amendResource.getLatestLcDate() != null) {
				amendTxt = sdfhms.format(amendResource.getLatestLcDate());
			} else {
				amendTxt = " ";
			}
		}
		latestLcDateValue.setValue(this.getAmend(txt, amendTxt));

		latestLcDateValue.addStyleName("erp-form-control");

		// latestLcDateDesc
		Label latestLcDateDescLabel = new Label(StringConstants.LATEST_LC_DATE_DESC + ":");
		latestLcDateDescLabel.addStyleName("erp-control-label");
		Label latestLcDateDescValue = new Label();
		latestLcDateDescValue.setContentMode(ContentMode.HTML);

		txt = resourceItem.getLatestLcDateDesc() == null ? "" : resourceItem.getLatestLcDateDesc();
		amendTxt = "";
		if (amendResource != null) {
			amendTxt = amendResource.getLatestLcDateDesc() == null ? " " : amendResource.getLatestLcDateDesc();
		}
		latestLcDateDescValue.setValue(this.getAmend(txt, amendTxt));

		latestLcDateDescValue.addStyleName("erp-form-control");

		// latestCiqDate
		Label latestCiqDateLabel = new Label(StringConstants.LATEST_CIQ_DATE + ":");
		latestCiqDateLabel.addStyleName("erp-control-label");
		Label latestCiqDateValue = new Label();
		latestCiqDateValue.setContentMode(ContentMode.HTML);
		txt = "";
		amendTxt = "";
		if (resourceItem.getLatestCiqDate() != null) {
			txt = sdfhms.format(resourceItem.getLatestCiqDate());
		}
		if (amendResource != null) {
			if (amendResource.getLatestCiqDate() != null) {
				amendTxt = sdfhms.format(amendResource.getLatestCiqDate());
			} else {
				amendTxt = " ";
			}
		}
		latestCiqDateValue.setValue(this.getAmend(txt, amendTxt));

		latestCiqDateValue.addStyleName("erp-form-control");

		// latestCiqDateDesc
		Label latestCiqDateDescLabel = new Label(StringConstants.LATEST_CIQ_DATE_DESC + ":");
		latestCiqDateDescLabel.addStyleName("erp-control-label");
		Label latestCiqDateDescValue = new Label();
		latestCiqDateDescValue.setContentMode(ContentMode.HTML);
		txt = resourceItem.getLatestCiqDateDesc() == null ? "" : resourceItem.getLatestCiqDateDesc();
		amendTxt = "";
		if (amendResource != null) {
			amendTxt = amendResource.getLatestLcDateDesc() == null ? " " : amendResource.getLatestLcDateDesc();
		}
		latestCiqDateDescValue.setValue(this.getAmend(txt, amendTxt));

		latestCiqDateDescValue.addStyleName("erp-form-control");

		// preInsurance
		Label preInsuranceLabel = new Label(StringConstants.PRE_INSURANCE);
		preInsuranceLabel.addStyleName("erp-control-label");

		Label preInsuranceGroupValue = new Label();
		preInsuranceGroupValue.addStyleName("erp-form-control");
		if (resourceItem.getPreInsurance() != null && !resourceItem.getPreInsurance().equals("")) {
			if (resourceItem.getPreInsurance().equals("Yes")) {
				preInsuranceGroupValue.setValue("Yes");
			} else if (resourceItem.getPreInsurance().equals("No")) {
				preInsuranceGroupValue.setValue("No");
			}
		}

		commodityInfo.addComponent(Commodity, 0, 0);
		commodityInfo.addComponent(CommodityValue, 1, 0);
		commodityInfo.addComponent(Brand, 2, 0);
		commodityInfo.addComponent(BrandValue, 3, 0);
		commodityInfo.addComponent(commodityNameCn, 0, 1);
		commodityInfo.addComponent(commodityNameCnValue, 1, 1, 3, 1);
		commodityInfo.addComponent(Quantity, 0, 2);
		commodityInfo.addComponent(QuantityValue, 1, 2);
		commodityInfo.addComponent(Tolerance, 2, 2, 3, 2);
		commodityInfo.addComponent(unitform, 0, 3);
		commodityInfo.addComponent(unit, 1, 3);
		commodityInfo.addComponent(currency, 2, 3);
		commodityInfo.addComponent(cuurencyValue, 3, 3);
		commodityInfo.addComponent(priceshortform, 0, 4);
		commodityInfo.addComponent(priceshortformValue, 1, 4, 3, 4);
		commodityInfo.addComponent(priceformula, 0, 6);
		commodityInfo.addComponent(priceformulaValue, 1, 6, 3, 6);
		commodityInfo.addComponent(laycanStartDateLabel, 0, 7);
		commodityInfo.addComponent(laycanStartDateValue, 1, 7);
		commodityInfo.addComponent(laycanEndDateLabel, 2, 7);
		commodityInfo.addComponent(laycanEndDateValue, 3, 7);
		commodityInfo.addComponent(loadPortLabel, 0, 8);
		commodityInfo.addComponent(loadPortValue, 1, 8);
		commodityInfo.addComponent(latestShipmentDateLabel, 2, 8);
		commodityInfo.addComponent(latestShipmentDateValue, 3, 8);
		// commodityInfo.addComponent(loadStartDateValueLabel, 0, 9);
		// commodityInfo.addComponent(loadStartDateValue, 1, 9);
		// commodityInfo.addComponent(loadEndDateValueLabel, 2, 9);
		// commodityInfo.addComponent(loadEndDateValue, 3, 9);
		commodityInfo.addComponent(dischargingPortLabel, 0, 9);
		commodityInfo.addComponent(dischargingPortValue, 1, 9);
		// commodityInfo.addComponent(dischargeEndDateValueLabel, 2,
		// 10);
		// commodityInfo.addComponent(dischargeEndDateValue, 3, 10);
		commodityInfo.addComponent(latestArrivalPeriodDateLabel, 2, 9);
		commodityInfo.addComponent(latestArrivalPeriodDateValue, 3, 9);

		Item incoterms = resourceItem.getIncoterms();
		if (incoterms.getId() == ItemConstants.ITEM_INCOTERMS_CFR) {
			commodityInfo.addComponent(incotermsLabel, 0, 5);
			commodityInfo.addComponent(incotermsValue, 1, 5);
			commodityInfo.addComponent(basisPortLabel, 2, 5);
			commodityInfo.addComponent(basisPortValue, 3, 5);
		} else {
			commodityInfo.addComponent(incotermsLabel, 0, 5);
			commodityInfo.addComponent(incotermsValue, 1, 5, 3, 5);
		}

		commodityInfo.addComponent(settlementLabel, 0, 12);
		commodityInfo.addComponent(settlementValue, 1, 12);
		commodityInfo.addComponent(priceUintLabel, 2, 10);
		commodityInfo.addComponent(priceUintValue, 3, 10);
		commodityInfo.addComponent(feSettlementLabel, 0, 10);
		commodityInfo.addComponent(feSettlementValue, 1, 10);
		commodityInfo.addComponent(chemicalSettlementLabel, 0, 11);
		commodityInfo.addComponent(chemicalSettlementValue, 1, 11);
		// commodityInfo.addComponent(isFloorPriceLabel, 0, 12);
		// commodityInfo.addComponent(isFloorPriceValue, 1, 12, 3, 12);
		// commodityInfo.addComponent(floorPriceDetailsLabel, 0, 13);
		// commodityInfo.addComponent(floorPriceDetailsValue, 1, 13, 3, 13);
		commodityInfo.addComponent(memoLabel, 0, 13);
		commodityInfo.addComponent(memoValue, 1, 13, 3, 13);
		commodityInfo.addComponent(turntimeLabel, 2, 11);
		commodityInfo.addComponent(turntimeValue, 3, 11);
		commodityInfo.addComponent(demurrageRateLabel, 2, 12);
		commodityInfo.addComponent(demurrageRateValue, 3, 12);

		// commodityInfo.addComponent(latestLcDateDescLabel, 0, 16);
		// commodityInfo.addComponent(latestLcDateDescValue, 1, 16, 3, 16);
		// commodityInfo.addComponent(latestCiqDateDescLabel, 0, 17);
		// commodityInfo.addComponent(latestCiqDateDescValue, 1, 17, 3, 17);
		if (resourceItem.getContract().getRoleId().getId() == 2) {
			commodityInfo.addComponent(preInsuranceLabel, 0, 15);
			commodityInfo.addComponent(preInsuranceGroupValue, 1, 15, 3, 15);
		}
		// commodityLayout.addComponent(commodityInfo);
		// HorizontalLayout commoperation = new HorizontalLayout();
		// commodityLayout.addComponent(commoperation);
		// commoperation.setWidth("100%");

		Table provisionalPriceTable = new Table();

		provisionalPriceTable.addStyleName("erp-table erp-table-striped");
		if ((contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendPost
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject)
				&& amendResource != null && amendProvisionalPriceList != null) {
			provisionalPriceTable.addStyleName("erp-table erp-table-striped erp-table-border-red");
		}

		provisionalPriceTable.setCaption("Provisional Price");
		provisionalPriceTable.setWidth("100%");
		BeanItemContainer provisionalPriceContainer = new BeanItemContainer<ContractResourcePrice>(
				ContractResourcePrice.class);
		provisionalPriceTable.setContainerDataSource(provisionalPriceContainer);

		Item provisionalPriceType = new Item();
		provisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);
		provisionalPriceContainer.addAll(
				contractresourcePriceService.findByContractResourceAndPriceType(resourceItem, provisionalPriceType));

		provisionalPriceTable.setPageLength(provisionalPriceTable.getItemIds().size());

		provisionalPriceTable.setColumnHeader("componentName", "Component Name");
		provisionalPriceTable.setColumnHeader("componentDetail", "Detail");
		provisionalPriceTable.setColumnHeader("uom", "UOM");
		provisionalPriceTable.setColumnHeader("precision", "Precision");
		provisionalPriceTable.setColumnHeader("floorPriceApplicable", StringConstants.Floor_Price_Applicable);
		provisionalPriceTable.setColumnHeader("action", "Action");

		provisionalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				if (elementData.getUomType() == null)
					return new Label();
				else
					return new Label(elementData.getUomType().getName());
			}
		});
		provisionalPriceTable.addGeneratedColumn("floorPriceApplicable", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				CheckBox IsFloorPrice = new CheckBox();
				IsFloorPrice.setEnabled(false);
				IsFloorPrice.setValue(elementData.getIsFloorPrice());
				return IsFloorPrice;
			}
		});
		provisionalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {

				ContractResourcePrice elementData = (ContractResourcePrice) itemId;

				HorizontalLayout operationLayout = new HorizontalLayout();
				/*
				 * Button editBtn = new Button("Edit");
				 * editBtn.setStyleName("link"); // amend状态下 价格不允许直接修改 if
				 * ((contract.getStatusId().getId() !=
				 * ItemConstants.CONTRACT_STATUS_ContractAmend &&
				 * contract.getStatusId().getId() !=
				 * ItemConstants.CONTRACT_STATUS_ContractAmendReject)) {
				 * operationLayout.addComponents(editBtn); }
				 * editBtn.addClickListener(e -> { // confirm状态求privisional
				 * price可以修改 BE-493 AmendPriceComponentWindow
				 * editPriceComponentWindow = new
				 * AmendPriceComponentWindow(context);
				 * elementData.setResourcePriceQps(resourcePriceQPService.
				 * findByContractResourcePrice(elementData));
				 * editPriceComponentWindow.initValue(elementData,
				 * resourceItem); editPriceComponentWindow.setWidth("1500px");
				 * UI.getCurrent().addWindow(editPriceComponentWindow); });
				 */
				Button viewButton = new Button("View");
				viewButton.addClickListener(e -> {
					ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(context);
					List<ResourcePriceQp> qps = resourcePriceQPService.findByContractResourcePrice(elementData);
					elementData.setResourcePriceQps(qps);
					editPriceComponentWindow.initValue(elementData);
					editPriceComponentWindow.setWidth("1500px");
					UI.getCurrent().addWindow(editPriceComponentWindow);
				});

				viewButton.setStyleName("link");
				operationLayout.addComponents(viewButton);

				return operationLayout;
			}
		});
		provisionalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision",
				"floorPriceApplicable", "action");

		resourceLayout.addComponents(provisionalPriceTable);

		// 增加amend以后的数据
		if ((contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendPost
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject)
				&& amendResource != null && amendProvisionalPriceList != null && amendProvisionalPriceList.size() > 0) {
			Table amendProvisionalPriceTable = new Table();
			amendProvisionalPriceTable.addStyleName("erp-table erp-table-striped");
			amendProvisionalPriceTable.setCaption("Provisional Price");
			amendProvisionalPriceTable.setWidth("100%");
			BeanItemContainer<ContractResourcePriceAmend> amendProvisionalPriceContainer = new BeanItemContainer<ContractResourcePriceAmend>(
					ContractResourcePriceAmend.class);
			amendProvisionalPriceTable.setContainerDataSource(amendProvisionalPriceContainer);

			Item amendProvisionalPriceType = new Item();
			amendProvisionalPriceType.setId(ItemConstants.ITEM_PROVISIONAL_PRICE);

			// 在amend状态下 增加显示新的价格信息
			amendProvisionalPriceContainer.addAll(amendProvisionalPriceList);

			amendProvisionalPriceTable.setPageLength(amendProvisionalPriceTable.getItemIds().size());

			amendProvisionalPriceTable.setColumnHeader("componentName", "Component Name");
			amendProvisionalPriceTable.setColumnHeader("componentDetail", "Detail");
			amendProvisionalPriceTable.setColumnHeader("uom", "UOM");
			amendProvisionalPriceTable.setColumnHeader("precision", "Precision");
			amendProvisionalPriceTable.setColumnHeader("floorPriceApplicable", StringConstants.Floor_Price_Applicable);
			amendProvisionalPriceTable.setColumnHeader("action", "Action");

			amendProvisionalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
				@Override
				public Object generateCell(final Table source, final Object itemId, Object columnId) {
					ContractResourcePriceAmend elementData = (ContractResourcePriceAmend) itemId;
					if (elementData.getUomType() == null)
						return new Label();
					else
						return new Label(elementData.getUomType().getName());
				}
			});
			amendProvisionalPriceTable.addGeneratedColumn("floorPriceApplicable", new ColumnGenerator() {
				@Override
				public Object generateCell(final Table source, final Object itemId, Object columnId) {
					ContractResourcePrice elementData = (ContractResourcePrice) itemId;
					CheckBox IsFloorPrice = new CheckBox();
					IsFloorPrice.setEnabled(false);
					IsFloorPrice.setValue(elementData.getIsFloorPrice());
					return IsFloorPrice;
				}
			});
			amendProvisionalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
				@Override
				public Object generateCell(final Table source, final Object itemId, Object columnId) {

					ContractResourcePriceAmend elementData = (ContractResourcePriceAmend) itemId;
					ContractResourcePrice element = new ContractResourcePrice();
					BeanUtils.copyProperties(elementData, element);
					HorizontalLayout operationLayout = new HorizontalLayout();
					Button editButton = new Button("View");
					editButton.addClickListener(e -> {
						ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(context);
						List<ResourcePriceQpAmend> amendQps = resourcePriceQpAmendService
								.findByPriceId(elementData.getId());
						List<ResourcePriceQp> qps = new ArrayList<ResourcePriceQp>();
						for (ResourcePriceQpAmend amendQp : amendQps) {
							ResourcePriceQp qp = new ResourcePriceQp();
							BeanUtils.copyProperties(amendQp, qp);
							qps.add(qp);
						}
						element.setResourcePriceQps(qps);
						editPriceComponentWindow.initValue(element);
						editPriceComponentWindow.setWidth("1500");
						UI.getCurrent().addWindow(editPriceComponentWindow);
					});

					editButton.setStyleName("link");
					operationLayout.addComponents(editButton);

					return operationLayout;
				}
			});
			amendProvisionalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision",
					"floorPriceApplicable", "action");

			resourceLayout.addComponents(amendProvisionalPriceTable);

		}

		Table finalPriceTable = new Table();
		finalPriceTable.addStyleName("erp-table erp-table-striped");
		if ((contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendPost
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject)
				&& amendResource != null && amendFinalPriceList != null && amendFinalPriceList.size() > 0) {
			finalPriceTable.addStyleName("erp-table erp-table-striped erp-table-border-red");
		}
		finalPriceTable.setCaption("Final Price");
		finalPriceTable.setWidth("100%");
		BeanItemContainer finalPriceContainer = new BeanItemContainer<ContractResourcePrice>(
				ContractResourcePrice.class);
		finalPriceTable.setContainerDataSource(finalPriceContainer);
		finalPriceTable.setColumnHeader("componentName", "Component Name");
		finalPriceTable.setColumnHeader("componentDetail", "Detail");
		finalPriceTable.setColumnHeader("uom", "UOM");
		finalPriceTable.setColumnHeader("precision", "Precision");
		finalPriceTable.setColumnHeader("floorPriceApplicable", StringConstants.Floor_Price_Applicable);
		finalPriceTable.setColumnHeader("action", "Action");

		Item finalPriceType = new Item();
		finalPriceType.setId(ItemConstants.ITEM_FINAL_PRICE);
		finalPriceContainer
				.addAll(contractresourcePriceService.findByContractResourceAndPriceType(resourceItem, finalPriceType));
		finalPriceTable.setPageLength(finalPriceTable.getItemIds().size());

		finalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				if (elementData.getUomType() != null)
					return new Label(elementData.getUomType().getName());
				else
					return new Label();
			}
		});
		finalPriceTable.addGeneratedColumn("floorPriceApplicable", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				CheckBox IsFloorPrice = new CheckBox();
				IsFloorPrice.setEnabled(false);
				IsFloorPrice.setValue(elementData.getIsFloorPrice());
				return IsFloorPrice;
			}
		});
		finalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractResourcePrice elementData = (ContractResourcePrice) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();

				/*
				 * Button editBtn = new Button("Edit");
				 * editBtn.setStyleName("link");
				 * operationLayout.addComponents(editBtn);
				 * editBtn.addClickListener(e -> { // confirm状态求privisional
				 * price可以修改 BE-493 AmendPriceComponentWindow
				 * editPriceComponentWindow = new
				 * AmendPriceComponentWindow(context);
				 * editPriceComponentWindow.initValue(elementData,
				 * resourceItem); editPriceComponentWindow.setWidth("1500px");
				 * UI.getCurrent().addWindow(editPriceComponentWindow); });
				 */

				Button editButton = new Button("View");
				editButton.addClickListener(e -> {
					ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(context);

					List<ResourcePriceQp> qps = resourcePriceQPService.findByContractResourcePrice(elementData);
					elementData.setResourcePriceQps(qps);

					// List<ResourcePriceQpAmend> amendpriceQpList =
					// resourcePriceQpAmendService.findByPriceId(elementData.getId());
					// List<ResourcePriceQp> resourcePriceQps = new
					// ArrayList<ResourcePriceQp>();
					// for (ResourcePriceQpAmend
					// priceQpAmend:amendpriceQpList){
					// ResourcePriceQp priceQp = new ResourcePriceQp();
					// BeanUtils.copyProperties(priceQpAmend, priceQp);
					// resourcePriceQps.add(priceQp);
					// }
					// elementData.setResourcePriceQps(resourcePriceQps
					// );

					editPriceComponentWindow.initValue(elementData);
					editPriceComponentWindow.setWidth("1500");
					UI.getCurrent().addWindow(editPriceComponentWindow);
				});

				editButton.setStyleName("link");
				operationLayout.addComponents(editButton);

				return operationLayout;
			}
		});
		finalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision",
				"floorPriceApplicable", "action");

		resourceLayout.addComponents(finalPriceTable);

		if ((contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmend
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendPost
				|| contract.getStatusId().getId() == ItemConstants.CONTRACT_STATUS_ContractAmendReject)
				&& amendResource != null && amendFinalPriceList != null && amendFinalPriceList.size() > 0) {

			// amend以后的数据展示
			Table amendFinalPriceTable = new Table();
			amendFinalPriceTable.addStyleName("erp-table erp-table-striped");
			amendFinalPriceTable.setCaption("Final Price");
			amendFinalPriceTable.setWidth("100%");
			BeanItemContainer<ContractResourcePriceAmend> amendFinalPriceContainer = new BeanItemContainer<ContractResourcePriceAmend>(
					ContractResourcePriceAmend.class);
			amendFinalPriceTable.setContainerDataSource(amendFinalPriceContainer);
			amendFinalPriceTable.setColumnHeader("componentName", "Component Name");
			amendFinalPriceTable.setColumnHeader("componentDetail", "Detail");
			amendFinalPriceTable.setColumnHeader("uom", "UOM");
			amendFinalPriceTable.setColumnHeader("precision", "Precision");
			amendFinalPriceTable.setColumnHeader("floorPriceApplicable", StringConstants.Floor_Price_Applicable);

			amendFinalPriceTable.setColumnHeader("action", "Action");

			amendFinalPriceContainer.addAll(amendFinalPriceList);

			Item amendFinalPriceType = new Item();
			amendFinalPriceType.setId(ItemConstants.ITEM_FINAL_PRICE);
			amendFinalPriceTable.setPageLength(amendFinalPriceTable.getItemIds().size());

			amendFinalPriceTable.addGeneratedColumn("uom", new ColumnGenerator() {
				@Override
				public Object generateCell(final Table source, final Object itemId, Object columnId) {
					ContractResourcePriceAmend elementData = (ContractResourcePriceAmend) itemId;
					if (elementData.getUomType() != null)
						return new Label(elementData.getUomType().getName());
					else
						return new Label();
				}
			});
			amendFinalPriceTable.addGeneratedColumn("floorPriceApplicable", new ColumnGenerator() {
				@Override
				public Object generateCell(final Table source, final Object itemId, Object columnId) {
					ContractResourcePrice elementData = (ContractResourcePrice) itemId;
					CheckBox IsFloorPrice = new CheckBox();
					IsFloorPrice.setEnabled(false);
					IsFloorPrice.setValue(elementData.getIsFloorPrice());
					return IsFloorPrice;
				}
			});
			amendFinalPriceTable.addGeneratedColumn("action", new ColumnGenerator() {
				@Override
				public Object generateCell(final Table source, final Object itemId, Object columnId) {
					ContractResourcePriceAmend amendElementData = (ContractResourcePriceAmend) itemId;
					ContractResourcePrice elementData = new ContractResourcePrice();
					BeanUtils.copyProperties(amendElementData, elementData);

					HorizontalLayout operationLayout = new HorizontalLayout();
					Button editButton = new Button("View");
					editButton.addClickListener(e -> {
						ViewPriceComponentWindow editPriceComponentWindow = new ViewPriceComponentWindow(context);
						List<ResourcePriceQpAmend> amendpriceQpList = resourcePriceQpAmendService
								.findByPriceId(elementData.getId());

						List<ResourcePriceQp> resourcePriceQps = new ArrayList<ResourcePriceQp>();
						for (ResourcePriceQpAmend priceQpAmend : amendpriceQpList) {
							ResourcePriceQp priceQp = new ResourcePriceQp();
							BeanUtils.copyProperties(priceQpAmend, priceQp);
							resourcePriceQps.add(priceQp);
						}

						elementData.setResourcePriceQps(resourcePriceQps);
						editPriceComponentWindow.initValue(elementData);
						editPriceComponentWindow.setWidth("1500");
						UI.getCurrent().addWindow(editPriceComponentWindow);
					});

					editButton.setStyleName("link");
					operationLayout.addComponents(editButton);

					return operationLayout;
				}
			});
			amendFinalPriceTable.setVisibleColumns("componentName", "componentDetail", "uom", "precision",
					"floorPriceApplicable", "action");

			resourceLayout.addComponents(amendFinalPriceTable);
		}

		return resourceLayout;
	}

	public void initDate(Contract contract) {
		parameterSheet.initDate(contract);
	}

	private String getAmend(String txt, String amendTxt) {
		if (amendTxt != null && !amendTxt.equals("") && !amendTxt.equals(txt)) {
			return "<span class=\"erp-txt-lineth erp-txt-red\">" + txt + "</span>" + amendTxt;
		} else {
			return txt;
		}
	}

	private String getResourceCaption(Contractresource resource) {
		Contract contract = resource.getContract();
		boolean isSell = contract.getRoleId().getId().equals(ItemConstants.ITEM_ROLE_SELLER);
		String caption = "";
		// Panel的标题
		if (isSell) {
			if (resource.getCounterpartyResource() != null) {
				caption = "Resource Id:" + resource.getCounterpartyResource().getResourceRef();
			}
		} else {
			caption = "Resource Id:" + resource.getResourceRef();
		}
		return caption;
	}

}
