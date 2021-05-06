package com.bpt.ui.view.physical.Contract.Invoice.oldResource;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.util.ObjectUtils;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Ship;
import com.bpt.entity.User;
import com.bpt.service.CommodityService;
import com.bpt.service.CompanyDepartmentService;
import com.bpt.service.CompanyService;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.FtpService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.service.ShipService;
import com.bpt.ui.component.BigDecimalField;
import com.bpt.ui.component.ERPPanel;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.Cost.AddCostWindow;
import com.bpt.ui.view.physical.Contract.Cost.ContractDetailCostView;
import com.bpt.ui.view.physical.Contract.Cost.CostView;
import com.bpt.ui.view.physical.Contract.Invoice.InvoiceView;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.ContractStatusEnum;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.ItemGroupConst;
import com.constant.StringConstants;
import com.vaadin.navigator.View;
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
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.OptionGroup;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextArea;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.Upload;
import com.vaadin.v7.ui.Upload.SucceededEvent;
import com.vaadin.v7.ui.Upload.SucceededListener;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
public class AddInvoiceWindow extends Window {

	private TextField contractNoValue;
	private OptionGroup roleValue;
	private ComboBox porfitCenterValue;

	private ComboBox regardCounterpartyValue;

	private TextField resourceRefValue;
	private ComboBox commodityValue;
	private ComboBox incotermsValue;
	private BeanItemContainer<Ship> shipContainer;
	private ComboBox vesselNameValue;

	private TextField invoiceRefValue;
	private ErpComboBox counterpartyValue;
	private OptionGroup paymentRoleValue;

	private ComboBox invoiceTypeValue;
	private BigDecimalField amountValue;
	private ComboBox currencyValue;

	private DateField invoiceDateValue;
	private TextArea statusValue;
	private TextArea detailValue;

	private ComboBox costTypeValue;
	private BeanItemContainer<Item> costTypeValueContainer;

	private Button addVessel;
	private Button save;
	private Button submit;

	private ContractInvoice contractInvoice;
	private Contract contract;
	private Contractresource resource;
	private ContractCost contractCost;

	private ApplicationContext context;

	private ContractService contractService;
	private ContractStatusService contractStatusService;
	private ItemGroupService itemGroupService;
	private ItemService itemService;
	private CompanyService companyService;
	private CompanyDepartmentService companyDepartmentService;
	private CompanyTeamService companyTeamService;
	private ContractresourceService contractresourceService;
	private CommodityService commodityService;
	private ShipService shipService;
	private ContractShipmentEventService contractShipmentEventService;
	private ContractInvoiceService contractInvoiceService;
	private ContractCostService contractCostService;
	private ContractInvoiceDetailService contractInvoiceDetailService;

	private Upload upload;
	private FtpFileReceiver receiver;
	private Table upLoadTable;
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private ContractEventFileService contractEventFileService;
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();

	@Autowired
	private RepositoryService repositoryService;
	@Autowired
	private FormService formService;
	@Autowired
	private TaskService taskService;
	@Autowired
	private FtpService ftpService;
	@Autowired
	private ApplicationConfiguration applicationConfiguration;

	public AddInvoiceWindow(@Autowired ApplicationContext context) {
		super();
		this.context = context;
		applicationConfiguration = context.getBean(ApplicationConfiguration.class);
		contractService = context.getBean(ContractService.class);
		contractStatusService = context.getBean(ContractStatusService.class);
		itemGroupService = context.getBean(ItemGroupService.class);
		itemService = context.getBean(ItemService.class);
		companyService = context.getBean(CompanyService.class);
		companyDepartmentService = context.getBean(CompanyDepartmentService.class);
		companyTeamService = context.getBean(CompanyTeamService.class);

		contractresourceService = context.getBean(ContractresourceService.class);
		commodityService = context.getBean(CommodityService.class);
		shipService = context.getBean(ShipService.class);
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);

		contractInvoiceService = context.getBean(ContractInvoiceService.class);
		contractCostService = context.getBean(ContractCostService.class);
		contractInvoiceDetailService = context.getBean(ContractInvoiceDetailService.class);

		contractEventFileService = context.getBean(ContractEventFileService.class);

		taskService = context.getBean(TaskService.class);
		repositoryService = context.getBean(RepositoryService.class);
		formService = context.getBean(FormService.class);
		ftpService = context.getBean(FtpService.class);

		receiver = new FtpFileReceiver();
		upload = new Upload(null, receiver);
		upload.addStyleName("erp-primary");

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setHeight("600px");
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);

		// 基础信息
		VerticalLayout mainInfo = buildMainInfo();
		mainLayout.addComponents(mainInfo);

		VerticalLayout filelayout = buildFileTable();
		mainLayout.addComponent(filelayout);

		// 提交
		HorizontalLayout actionLayout = new HorizontalLayout();
		mainLayout.addComponent(actionLayout);
		mainLayout.setComponentAlignment(actionLayout, Alignment.MIDDLE_CENTER);

		save = new Button(StringConstants.SAVE);
		save.addStyleName("erp-btn erp-primary erp-mr-5");

		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");

		initEvent();

		actionLayout.addComponent(save);
		actionLayout.setComponentAlignment(save, Alignment.MIDDLE_CENTER);
		actionLayout.addComponent(submit);
		actionLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		setContent(mainLayout);
		setModal(true);
		setCaption(StringConstants.Browse);
		center();
		setWidth("1200px");
	}

	private ContractInvoice getExistsInvoice(String resourceRef, BigDecimal amount, Ship vessel) {
		ContractInvoice invoice = contractInvoiceService.findByResourceAndAmountAndVessel(resourceRef, amount, vessel);
		return invoice;
	}

	private void initEvent() {
		addVessel.addClickListener(e -> {
			AddShipWindow addShipWindow = new AddShipWindow(context);
			addShipWindow.initData();
			addShipWindow.setWidth("900px");
			UI.getCurrent().addWindow(addShipWindow);

			addShipWindow.addCloseListener(event -> {
				shipContainer.removeAllItems();
				shipContainer.addAll(shipService.findAll());

				AddShipWindow addWindow = (AddShipWindow) event.getSource();
				vesselNameValue.setValue(addWindow.getShip());
			});
		});

		save.addClickListener(e -> {
			save.setEnabled(false);

			if (!checkForm()) {
				save.setEnabled(true);

				return;
			}

			submitForm();

			commitAfter();
		});

		submit.addClickListener(e -> {
			submit.setEnabled(false);

			if (!checkForm()) {
				submit.setEnabled(true);

				return;
			}

			submitForm();

			contractInvoice.setInvoiceStatusId(ItemEnum.getInstance().INV_STATUS_Completed.getItem());

			contractInvoice = contractInvoiceService.save(contractInvoice);

			commitAfter();
		});
	}

	private Boolean checkForm() {
		try {
			contractNoValue.validate();
			roleValue.validate();
			porfitCenterValue.validate();
			regardCounterpartyValue.validate();

			resourceRefValue.validate();
			commodityValue.validate();
			incotermsValue.validate();
			vesselNameValue.validate();

			invoiceRefValue.validate();
			counterpartyValue.validate();
			paymentRoleValue.validate();

			invoiceTypeValue.validate();
			amountValue.validate();
			currencyValue.validate();

			invoiceDateValue.validate();

			detailValue.validate();
		} catch (InvalidValueException invalidValueException) {
			NotificationUtil.show(invalidValueException.getMessage());
			contractNoValue.setValidationVisible(true);
			roleValue.setValidationVisible(true);
			porfitCenterValue.setValidationVisible(true);
			regardCounterpartyValue.setValidationVisible(true);
			resourceRefValue.setValidationVisible(true);
			commodityValue.setValidationVisible(true);
			incotermsValue.setValidationVisible(true);
			vesselNameValue.setValidationVisible(true);

			invoiceRefValue.setValidationVisible(true);
			counterpartyValue.setValidationVisible(true);
			paymentRoleValue.setValidationVisible(true);

			invoiceTypeValue.setValidationVisible(true);
			amountValue.setValidationVisible(true);
			currencyValue.setValidationVisible(true);

			invoiceDateValue.setValidationVisible(true);

			detailValue.setValidationVisible(true);

			save.setEnabled(true);

			return false;
		}

		ContractInvoice invoice = getExistsInvoice(resourceRefValue.getValue(), amountValue.getBigDecimalValue(), null);
		if (invoice == null) {
			invoice = getExistsInvoice(null, amountValue.getBigDecimalValue(), (Ship) vesselNameValue.getValue());
		}

		if (invoice != null) {
			NotificationUtil.show("Resource Ref., Amount, Vessel Name to determine the Invoice already exists.");
			resourceRefValue.setValidationVisible(true);
			amountValue.setValidationVisible(true);
			vesselNameValue.setValidationVisible(true);
			save.setEnabled(false);
			submit.setEnabled(false);
			return false;
		}

		if (contractInvoiceService.existsByInvoiceRef(invoiceRefValue.getValue())) {
			NotificationUtil.show(StringConstants.Invoice_Ref + " already exists.");
			invoiceRefValue.setValidationVisible(true);
			save.setEnabled(true);
			return false;
		}

		return true;
	}

	private ERPPanel buildMainInfo() {
		// 自定义面板
		ERPPanel panel = new ERPPanel();
		panel.setHeader(StringConstants.Invoice_Detail);

		GridLayout mainInfo = new GridLayout(6, 7);
		panel.addBodyContent(mainInfo);

		mainInfo.setSpacing(true);
		mainInfo.addStyleName("erp-form");
		mainInfo.setWidth("100%");

		Label contractNo = new Label(StringConstants.Contract_No);
		contractNo.addStyleName("erp-form-label");
		contractNoValue = new TextField();
		contractNoValue.addStyleName("erp-form-control");
		contractNoValue.setRequired(true);
		contractNoValue.setRequiredError(StringConstants.Contract_No + " can not be null.");
		contractNoValue.addValueChangeListener(e -> {
			try {
				contractNoValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				contractNoValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});
		contractNoValue.addBlurListener(e -> {
			if (contractNoValue.isEnabled()) {
				contract = null;

				roleValue.setEnabled(true);
				porfitCenterValue.setEnabled(true);
				regardCounterpartyValue.setEnabled(true);

				if (!StringUtils.isTrimEmpty(contractNoValue.getValue())) {
					String contractId = contractNoValue.getValue().trim().toUpperCase();
					contract = contractService.findByContractId(contractId);
					if (contract != null) {
						String msg = StringConstants.Contract_No + " already exists."
								+ StringConstants.CONTRACT_BUY_SELL + ", " + StringConstants.ProfitCenter
								+ " already exists too.";
						NotificationUtil.show(msg);

						roleValue.setValue(contract.getRoleId());
						roleValue.setEnabled(false);

						porfitCenterValue.setValue(contract.getProfitCenter());
						porfitCenterValue.setEnabled(false);

						regardCounterpartyValue.setValue(contract.getRegardCounterpartyId());
						regardCounterpartyValue.setEnabled(false);
					}
				}
			}
		});

		Label role = new Label(StringConstants.CONTRACT_BUY_SELL);
		role.addStyleName("erp-form-label");
		roleValue = new OptionGroup();
		roleValue.addStyleName("erp-radio");
		roleValue.setRequired(true);
		roleValue.setRequiredError(StringConstants.CONTRACT_BUY_SELL + " can not be null.");
		ItemGroup roleValueGroup = itemGroupService.findByName(ItemGroupConst.Contract_Role);
		List<Item> roleValueList = itemService.findByItemGroup(roleValueGroup);
		BeanItemContainer<Item> roleValueContainer = new BeanItemContainer<Item>(Item.class);
		roleValueContainer.addAll(roleValueList);
		roleValue.setContainerDataSource(roleValueContainer);
		roleValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		roleValue.setItemCaptionPropertyId("name");
		roleValue.addStyleName("horizontal");

		Label porfitCenter = new Label(StringConstants.ProfitCenter);
		porfitCenter.addStyleName("erp-form-label");
		porfitCenterValue = new ComboBox();
		porfitCenterValue.addStyleName("erp-form-control");
		porfitCenterValue.setRequired(true);
		porfitCenterValue.setRequiredError(StringConstants.ProfitCenter + " can not be null.");
		CompanyDepartment psu = companyDepartmentService
				.findByCompanyAndName(applicationConfiguration.getDefaultIntLE(), StringConstants.BUSS_DEPARTMENT);
		List<CompanyTeam> priceCenterValueList = companyTeamService.findByDepartment(psu);
		BeanItemContainer<CompanyTeam> priceCenterValueContainer = new BeanItemContainer<CompanyTeam>(
				CompanyTeam.class);
		priceCenterValueContainer.addAll(priceCenterValueList);
		porfitCenterValue.setContainerDataSource(priceCenterValueContainer);
		porfitCenterValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		porfitCenterValue.setItemCaptionPropertyId("name");
		porfitCenterValue.setNullSelectionAllowed(false);
		porfitCenterValue.addValueChangeListener(e -> {
			try {
				porfitCenterValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				porfitCenterValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		//
		Label regardCounterparty = new Label(StringConstants.Regard_as_Counterpart);
		regardCounterparty.addStyleName("erp-form-label");
		regardCounterpartyValue = new ComboBox();
		regardCounterpartyValue.addStyleName("erp-form-control");
		regardCounterpartyValue.setRequired(true);
		regardCounterpartyValue.setRequiredError("Regard Counterparty can not be null.");
		List<Company> regardCounterpartyValueList = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_CHINESE.getId());
		BeanItemContainer<Company> regardCounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		regardCounterpartyValueContainer.addAll(regardCounterpartyValueList);
		regardCounterpartyValue.setContainerDataSource(regardCounterpartyValueContainer);
		// 设置标题
		regardCounterpartyValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		List<Company> companys = regardCounterpartyValueContainer.getItemIds();
		for (Company company : companys) {
			String caption = StringUtils.isTrimEmpty(company.getCompanyNameCn()) ? company.getCompanyName()
					: company.getCompanyNameCn();
			regardCounterpartyValue.setItemCaption(company, caption);
		}
		regardCounterpartyValue.addValueChangeListener((e) -> {
			try {
				regardCounterpartyValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				regardCounterpartyValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label resourceRef = new Label(StringConstants.RESOURCE_REF);
		resourceRef.addStyleName("erp-form-label");
		resourceRefValue = new TextField();
		resourceRefValue.addStyleName("erp-form-control");
		resourceRefValue.setRequired(true);
		resourceRefValue.setRequiredError(StringConstants.RESOURCE_REF + " can not be null.");
		resourceRefValue.addValueChangeListener(e -> {
			try {
				resourceRefValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				resourceRefValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});
		resourceRefValue.addBlurListener(e -> {
			if (!StringUtils.isTrimEmpty(resourceRefValue.getValue())) {
				BigDecimal amount = null;
				if (!StringUtils.isTrimEmpty(amountValue.getValue()))
					amount = NumberUtils.toBigDecimal(amountValue.getValue());
				ContractInvoice invoice = getExistsInvoice(resourceRefValue.getValue(), amount, null);
				if (invoice != null) {
					NotificationUtil
							.show("Resource Ref., Amount, Vessel Name to determine the Invoice already exists.");
					invoiceRefValue.setValidationVisible(true);
					save.setEnabled(false);
					submit.setEnabled(false);
					return;
				}
			}

			resource = null;

			commodityValue.setEnabled(true);
			incotermsValue.setEnabled(true);

			contractNoValue.setEnabled(true);
			roleValue.setEnabled(true);
			porfitCenterValue.setEnabled(true);
			regardCounterpartyValue.setEnabled(true);

			if (!StringUtils.isTrimEmpty(resourceRefValue.getValue())) {
				String ref = resourceRefValue.getValue().trim().toUpperCase();
				resource = contractresourceService.findByResourceRef(ref);
				if (resource != null) {
					String msg = StringConstants.RESOURCE_REF + " already exists." + StringConstants.COMMODITY + ", "
							+ StringConstants.Incoterms + ", " + StringConstants.Contract_No + ", "
							+ StringConstants.CONTRACT_BUY_SELL + ", " + StringConstants.ProfitCenter
							+ " already exists too.";
					NotificationUtil.show(msg);

					commodityValue.setValue( commodityService.findById(resource.getCommodityId()));
					commodityValue.setEnabled(false);

					incotermsValue.setValue(resource.getIncoterms());
					incotermsValue.setEnabled(false);

					contract = resource.getContract();

					contractNoValue.setValue(contract.getContractId());
					contractNoValue.setEnabled(false);

					roleValue.setValue(contract.getRoleId());
					roleValue.setEnabled(false);

					porfitCenterValue.setValue(contract.getProfitCenter());
					porfitCenterValue.setEnabled(false);

					regardCounterpartyValue.setValue(contract.getRegardCounterpartyId());
					regardCounterpartyValue.setEnabled(false);

				} else if (contract != null) {
					roleValue.setEnabled(false);
					porfitCenterValue.setEnabled(false);
					regardCounterpartyValue.setEnabled(false);
				}
			}
		});

		Label commodity = new Label(StringConstants.COMMODITY);
		commodity.addStyleName("erp-control-label");
		commodityValue = new ComboBox();
		commodityValue.addStyleName("erp-form-control");
		commodityValue.setRequired(true);
		commodityValue.setRequiredError(StringConstants.COMMODITY + " can not be null.");
		BeanItemContainer<Commodity> CommodityValueContainer = new BeanItemContainer<Commodity>(Commodity.class);
		List<Commodity> commodityList = commodityService.findAll();
		CommodityValueContainer.addAll(commodityList);
		commodityValue.setContainerDataSource(CommodityValueContainer);
		commodityValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		for (Commodity commodityItem : commodityList) {
			commodityValue.setItemCaption(commodityItem, commodityItem.getName() + " " + commodityItem.getCnName());
		}
		commodityValue.setNullSelectionAllowed(false);
		commodityValue.addValueChangeListener(e -> {
			try {
				commodityValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				commodityValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label incoterms = new Label(StringConstants.Incoterms);
		incoterms.addStyleName("erp-control-label");
		incotermsValue = new ComboBox();
		incotermsValue.setRequired(true);
		incotermsValue.setRequiredError(StringConstants.Incoterms + " can not be null.");
		incotermsValue.addStyleName("erp-form-control");
		ItemGroup incotermsValueGroup = itemGroupService.findByName(ItemGroupConst.Incorterm_Type);
		List<Item> incotermsValueList = itemService.findByItemGroup(incotermsValueGroup);
		BeanItemContainer<Item> incotermsContainer = new BeanItemContainer<Item>(Item.class);
		incotermsContainer.addAll(incotermsValueList);
		incotermsValue.setContainerDataSource(incotermsContainer);
		incotermsValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		incotermsValue.setItemCaptionPropertyId("name");
		incotermsValue.setNullSelectionAllowed(false);
		incotermsValue.addValueChangeListener(e -> {
			try {
				incotermsValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				incotermsValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label vesselName = new Label(StringConstants.Vessel_Name);
		vesselName.addStyleName("erp-form-label");
		HorizontalLayout vesselLayout = new HorizontalLayout();
		vesselLayout.setSpacing(true);
		vesselNameValue = new ComboBox();
		vesselNameValue.setRequired(true);
		vesselNameValue.setRequiredError(StringConstants.Vessel_Name + " can not be null.");
		// vesselNameValue.addStyleName("erp-form-control");
		shipContainer = new BeanItemContainer<Ship>(Ship.class);
		shipContainer.removeAllItems();
		shipContainer.addAll(shipService.findAll());
		vesselNameValue.setContainerDataSource(shipContainer);
		vesselNameValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		vesselNameValue.setItemCaptionPropertyId("name");
		vesselNameValue.setNullSelectionAllowed(false);
		vesselNameValue.addValueChangeListener(e -> {
			try {
				vesselNameValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				vesselNameValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});
		vesselNameValue.addBlurListener(e -> {
			if (vesselNameValue.getValue() != null) {
				Ship vessel = (Ship) vesselNameValue.getValue();
				BigDecimal amount = null;
				if (!StringUtils.isTrimEmpty(amountValue.getValue()))
					amount = NumberUtils.toBigDecimal(amountValue.getValue());
				ContractInvoice invoice = getExistsInvoice(null, amount, vessel);
				if (invoice != null) {
					NotificationUtil
							.show("Resource Ref., Amount, Vessel Name to determine the Invoice already exists.");
					vesselNameValue.setValidationVisible(true);
					save.setEnabled(false);
					submit.setEnabled(false);
					return;
				}
			}
		});

		addVessel = new Button("Add Vessel");
		addVessel.addStyleName("erp-btn erp-primary");

		vesselLayout.addComponents(vesselNameValue, addVessel);

		Label invoiceRef = new Label(StringConstants.Invoice_Ref);
		invoiceRef.addStyleName("erp-form-label");
		invoiceRefValue = new TextField();
		invoiceRefValue.addStyleName("erp-form-control");
		invoiceRefValue.setRequired(true);
		invoiceRefValue.setRequiredError(StringConstants.Invoice_Ref + " can not be null.");
		invoiceRefValue.addValueChangeListener(e -> {
			try {
				invoiceRefValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				invoiceRefValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});
		invoiceRefValue.addBlurListener(e -> {
			if (!StringUtils.isTrimEmpty(invoiceRefValue.getValue())) {
				ContractInvoice request = new ContractInvoice();
				request.setInvoiceRef(invoiceRefValue.getValue());

				if (contractInvoiceService.existsByInvoiceRef(invoiceRefValue.getValue())) {
					NotificationUtil.show(StringConstants.Invoice_Ref + " already exists.");
					invoiceRefValue.setValidationVisible(true);
					save.setEnabled(false);
					submit.setEnabled(false);
					return;
				}
			}
		});

		Label counterParty = new Label(StringConstants.COUNTER_PARTY);
		counterParty.addStyleName("erp-form-label");
		counterpartyValue = new ErpComboBox();
		counterpartyValue.setRequired(true);
		counterpartyValue.setRequiredError(StringConstants.COUNTER_PARTY + " can not be null.");
		counterpartyValue.addStyleName("erp-form-control");
		List<Company> CounterpartyValueList = companyService.findActiveExcludeChinese();
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		counterpartyValue.setContainerDataSource(CounterpartyValueContainer);
		counterpartyValue.setNullSelectionAllowed(false);
		counterpartyValue.addValueChangeListener(e -> {
			try {
				counterpartyValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				counterpartyValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label paymentRole = new Label(StringConstants.Payment_Role);
		paymentRole.addStyleName("erp-form-label");
		paymentRoleValue = new OptionGroup();
		paymentRoleValue.addStyleName("erp-radio");
		paymentRoleValue.setRequired(true);
		paymentRoleValue.setRequiredError(StringConstants.Payment_Role + " can not be null.");
		ItemGroup paymentRoleValueGroup = itemGroupService.findByName(ItemGroupConst.Payment_Role);
		List<Item> paymentRoleValueList = itemService.findByItemGroup(paymentRoleValueGroup);
		BeanItemContainer<Item> paymentRoleValueContainer = new BeanItemContainer<Item>(Item.class);
		paymentRoleValueContainer.addAll(paymentRoleValueList);
		paymentRoleValue.setContainerDataSource(paymentRoleValueContainer);
		paymentRoleValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		paymentRoleValue.setItemCaptionPropertyId("name");
		paymentRoleValue.addStyleName("horizontal");
		paymentRoleValue.addValueChangeListener(e -> {
			try {
				paymentRoleValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				paymentRoleValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label invoiceType = new Label(StringConstants.Invoice_Type);
		invoiceType.addStyleName("erp-form-label");
		invoiceTypeValue = new ComboBox();
		invoiceTypeValue.addStyleName("erp-form-control");
		invoiceTypeValue.setRequired(true);
		invoiceTypeValue.setRequiredError(StringConstants.Invoice_Type + " can not be null.");
		ItemGroup InvoiceTypeValueGroup = new ItemGroup();
		InvoiceTypeValueGroup.setId(ItemConstants.GROUP_INVOICE_TYPE);
		List<Item> InvoiceTypeValueList = itemService.findByItemGroup(InvoiceTypeValueGroup);
		BeanItemContainer<Item> InvoiceTypeValueContainer = new BeanItemContainer<Item>(Item.class);
		InvoiceTypeValueContainer.addAll(InvoiceTypeValueList);
		invoiceTypeValue.setContainerDataSource(InvoiceTypeValueContainer);
		invoiceTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		invoiceTypeValue.setItemCaptionPropertyId("name");
		invoiceTypeValue.setNullSelectionAllowed(false);
		invoiceTypeValue.addValueChangeListener(e -> {
			try {
				invoiceTypeValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				invoiceTypeValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label amount = new Label(StringConstants.AMOUNT);
		amount.addStyleName("erp-form-label");
		amountValue = new BigDecimalField(2);
		amountValue.addStyleName("erp-form-control");
		amountValue.setRequired(true);
		amountValue.setRequiredError(StringConstants.AMOUNT + " can not be null.");
		amountValue.addValueChangeListener(e -> {
			try {
				amountValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				amountValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);

				return;
			}

			if (!StringUtils.isTrimEmpty(amountValue.getValue())) {
				BigDecimal num = NumberUtils.toBigDecimal(amountValue.getValue());
				amountValue.setBigDecimalValue(NumberUtils.toString(num, 2, true));
			}
		});
		amountValue.addBlurListener(e -> {
			if (amountValue.getBigDecimalValue() != null) {
				ContractInvoice invoice = getExistsInvoice(resourceRefValue.getValue(),
						amountValue.getBigDecimalValue(), null);
				if (invoice == null && vesselNameValue.getValue() != null) {
					Ship vessel = (Ship) vesselNameValue.getValue();
					invoice = getExistsInvoice(null, amountValue.getBigDecimalValue(), vessel);
				}
				if (invoice != null) {
					NotificationUtil
							.show("Resource Ref., Amount, Vessel Name to determine the Invoice already exists.");
					amountValue.setValidationVisible(true);
					save.setEnabled(false);
					submit.setEnabled(false);
					return;
				}
			}
		});

		Label currency = new Label(StringConstants.Currency);
		currency.addStyleName("erp-form-label");
		currencyValue = new ComboBox();
		currencyValue.addStyleName("erp-form-control");
		currencyValue.setRequired(true);
		currencyValue.setRequiredError(StringConstants.Currency + " can not be null.");
		ItemGroup currencyValueGroup = itemGroupService.findByName(ItemGroupConst.Currency_Type);
		List<Item> currencyValueList = itemService.findByItemGroup(currencyValueGroup);
		BeanItemContainer<Item> currencyValueContainer = new BeanItemContainer<Item>(Item.class);
		currencyValueContainer.addAll(currencyValueList);
		currencyValue.setContainerDataSource(currencyValueContainer);
		currencyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		currencyValue.setItemCaptionPropertyId("name");
		currencyValue.setNullSelectionAllowed(false);
		currencyValue.addValueChangeListener(e -> {
			try {
				currencyValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				currencyValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label invoiceDate = new Label(StringConstants.INVOICE_DATE);
		invoiceDate.addStyleName("erp-form-label");
		invoiceDateValue = new DateField();
		invoiceDateValue.addStyleName("erp-form-control");
		invoiceDateValue.setRequired(true);
		invoiceDateValue.setRequiredError(StringConstants.INVOICE_DATE + " can not be null.");
		invoiceDateValue.setDateFormat("yyyy-MM-dd");
		invoiceDateValue.setValue(new Date());
		invoiceDateValue.addValueChangeListener(e -> {
			try {
				invoiceDateValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				invoiceDateValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label status = new Label(StringConstants.STATUS);
		status.addStyleName("erp-form-label");
		statusValue = new TextArea();
		statusValue.addStyleName("erp-form-control");

		Label detail = new Label(StringConstants.Detail);
		detailValue = new TextArea();
		detailValue.addValidator(new StringLengthValidator("The Detail must be 0-255 characters.", 0, 255, true));
		detailValue.setWidth("90%");
		detailValue.setHeight("70px");
		detailValue.addValueChangeListener(e -> {
			try {
				detailValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				detailValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label CostType = new Label(StringConstants.Cost_Type);
		costTypeValue = new ComboBox();
		costTypeValueContainer = new BeanItemContainer<Item>(Item.class);
		costTypeValue.setContainerDataSource(costTypeValueContainer);
		costTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		costTypeValue.setItemCaptionPropertyId("name");
		costTypeValue.setNullSelectionAllowed(false);

		List<Item> costTypeValueList = new ArrayList<Item>();

		ItemGroup typeGroup = new ItemGroup();
		typeGroup.setId(ItemConstants.GROUP_OTHER_COST_TYPE);
		List<Item> typeList = itemService.findByItemGroup(typeGroup);
		if (!ObjectUtils.isEmpty(typeList)) {
			costTypeValueList.addAll(typeList);
		}

		costTypeValueContainer.removeAllItems();
		costTypeValueContainer.addAll(costTypeValueList);

		mainInfo.addComponent(resourceRef, 0, 0);
		mainInfo.addComponent(resourceRefValue, 1, 0);
		mainInfo.addComponent(commodity, 2, 0);
		mainInfo.addComponent(commodityValue, 3, 0);
		mainInfo.addComponent(incoterms, 4, 0);
		mainInfo.addComponent(incotermsValue, 5, 0);

		mainInfo.addComponent(contractNo, 0, 1);
		mainInfo.addComponent(contractNoValue, 1, 1);
		mainInfo.addComponent(role, 2, 1);
		mainInfo.addComponent(roleValue, 3, 1);
		mainInfo.addComponent(porfitCenter, 4, 1);
		mainInfo.addComponent(porfitCenterValue, 5, 1);

		mainInfo.addComponent(vesselName, 0, 2);
		mainInfo.addComponent(vesselLayout, 1, 2, 3, 2);

		mainInfo.addComponent(CostType, 4, 2);
		mainInfo.addComponent(costTypeValue, 5, 2);

		mainInfo.addComponent(invoiceRef, 0, 3);
		mainInfo.addComponent(invoiceRefValue, 1, 3);
		mainInfo.addComponent(counterParty, 2, 3);
		mainInfo.addComponent(counterpartyValue, 3, 3);
		mainInfo.addComponent(paymentRole, 4, 3);
		mainInfo.addComponent(paymentRoleValue, 5, 3);

		mainInfo.addComponent(invoiceType, 0, 4);
		mainInfo.addComponent(invoiceTypeValue, 1, 4);
		mainInfo.addComponent(amount, 2, 4);
		mainInfo.addComponent(amountValue, 3, 4);
		mainInfo.addComponent(currency, 4, 4);
		mainInfo.addComponent(currencyValue, 5, 4);

		mainInfo.addComponent(status, 0, 5);
		mainInfo.addComponent(statusValue, 1, 5);
		mainInfo.addComponent(invoiceDate, 2, 5);
		mainInfo.addComponent(invoiceDateValue, 3, 5);
		mainInfo.addComponent(regardCounterparty, 4, 5);
		mainInfo.addComponent(regardCounterpartyValue, 5, 5);

		mainInfo.addComponent(detail, 0, 6);
		mainInfo.addComponent(detailValue, 1, 6, 5, 6);

		return panel;
	}

	public void initNewData(Item role) {
		contractInvoice = new ContractInvoice();

		roleValue.select(role);
		// roleValue.setEnabled(false);

		statusValue.setValue(ItemEnum.getInstance().INV_STATUS_DRAFT.getName());
		statusValue.setEnabled(false);
	}

	private void submitForm() {
		if (contractInvoice == null) {
			contractInvoice = new ContractInvoice();
		}

		Item invoiceType = (Item) invoiceTypeValue.getValue();
		Company counterparty = (Company) counterpartyValue.getValue();
		BigDecimal amount = NumberUtils.toBigDecimal(amountValue.getValue());
		Item currency = (Item) currencyValue.getValue();
		Item paymentRole = (Item) paymentRoleValue.getValue();

		contractInvoice.setCreateBy(getCurrentUser());
		contractInvoice.setCreateTime(new Date());
		contractInvoice.setUpdateBy(getCurrentUser());
		contractInvoice.setUpdateTime(new Date());

		String value = invoiceRefValue.getValue().trim().toUpperCase();
		contractInvoice.setInvoiceRef(value);
		contractInvoice.setCounterpartyId(counterparty);
		contractInvoice.setPaymentRole(paymentRole);

		contractInvoice.setInvoiceType(invoiceType);
		contractInvoice.setAmount(amount);
		contractInvoice.setPercentage(new BigDecimal(100));
		contractInvoice.setCurrency(currency);

		contractInvoice.setCreateDate(invoiceDateValue.getValue());
		contractInvoice.setInvoiceStatusId(ItemEnum.getInstance().INV_STATUS_DRAFT.getItem());

		contractInvoice.setDetail(detailValue.getValue());



		if (contract == null) {
			contract = new Contract();

			String contractId = contractNoValue.getValue().trim().toUpperCase();
			contract.setContractId(contractId);

			contract.setRoleId((Item) roleValue.getValue());
			contract.setProfitCenter((CompanyTeam) porfitCenterValue.getValue());
			contract.setRegardCounterpartyId((Company) regardCounterpartyValue.getValue());

			CompanyTeam team = companyTeamService.findOne(24);
			contract.setCostCenter(team);

//			ContractStatus status = contractStatusService.findById(ItemConstants.CONTRACT_STATUS_ContractClose);
			contract.setStatusId(ContractStatusEnum.getInstance().Contract_Delivered.getStatus());

			contract.setTraderId(getCurrentUser());
			contract.setOperationUserId(getCurrentUser());

			contract.setCounterpartyId(counterparty);
			contract.setInvoiceCounterpartyId(counterparty);
			contract.setShipCounterpartyId(counterparty);

			contract.setCreateBy(getCurrentUser());
			contract.setCreateTime(new Date());
			contract.setUpdateBy(getCurrentUser());
			contract.setUpdateTime(new Date());

			contract = contractService.save(contract);

			ContractShipmentEvent createEvent = new ContractShipmentEvent();
			createEvent.setContract(contract);
			createEvent.setEventId(ItemEnum.getInstance().CONTRACT_CREATE.getItem());
			createEvent.setEventName("Contract Create");
			createEvent.setCreateBy(getCurrentUser());
			createEvent.setEventTime(new Date());
			createEvent.setParamenterUpdateNeed(1);

			contractShipmentEventService.save(createEvent);
		}
		
		contractInvoice.setContract(contract);
		contractInvoice = contractInvoiceService.save(contractInvoice);

		if (resource == null) {
			resource = new Contractresource();

			resource.setContract(contract);

			String ref = resourceRefValue.getValue().trim().toUpperCase();
			resource.setResourceRef(ref);

			resource.setCommodityId(((Commodity) commodityValue.getValue()).getId());
			resource.setIncoterms((Item) incotermsValue.getValue());
			resource.setQuantity(new BigDecimal("0"));
			resource.setShipName(((Ship) vesselNameValue.getValue()).getName());
			resource = contractresourceService.save(resource);
		}else {
			resource.setShipName(((Ship) vesselNameValue.getValue()).getName());
		}

		Item nomination = ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem();

		ContractShipmentEvent shipmentEvent = new ContractShipmentEvent();
		shipmentEvent.setContract(contract);
		shipmentEvent.setContractresource(resource);

		shipmentEvent.setEventId(nomination);
		shipmentEvent.setEventName(nomination.getName());
		shipmentEvent.setEventTime(new Date());
		shipmentEvent.setCreateBy(getCurrentUser());

		shipmentEvent.setVessel((Ship) vesselNameValue.getValue());

		contractShipmentEventService.save(shipmentEvent);

		Map<Integer, Item> typeMap = new HashMap<>();
		typeMap.put(ItemEnum.getInstance().INV_TYPE_PROVISIONAL.getId(),
				ItemEnum.getInstance().COST_TYPE_PROVISIONAL.getItem());
		typeMap.put(ItemEnum.getInstance().INV_TYPE_ADJUSTMENT.getId(),
				ItemEnum.getInstance().COST_TYPE_PRICE_ADJUSTMENT.getItem());
		typeMap.put(ItemEnum.getInstance().INV_TYPE_FINAL.getId(), ItemEnum.getInstance().COST_TYPE_FINAL.getItem());
		typeMap.put(ItemEnum.getInstance().INV_TYPE_ADVANCE.getId(),
				ItemEnum.getInstance().COST_TYPE_ADVANCE_PAYMENT.getItem());

		Map<Integer, Item> stageMap = new HashMap<>();
		stageMap.put(ItemEnum.getInstance().INV_TYPE_PROVISIONAL.getId(),
				ItemEnum.getInstance().CONTRACT_COST_STAGE_PROVISIONAL.getItem());
		stageMap.put(ItemEnum.getInstance().INV_TYPE_ADJUSTMENT.getId(),
				ItemEnum.getInstance().CONTRACT_COST_STAGE_PRICE_ADJUSTMENT.getItem());
		stageMap.put(ItemEnum.getInstance().INV_TYPE_FINAL.getId(),
				ItemEnum.getInstance().CONTRACT_COST_STAGE_FINAL.getItem());
		stageMap.put(ItemEnum.getInstance().INV_TYPE_ADVANCE.getId(),
				ItemEnum.getInstance().CONTRACT_COST_STAGE_ADVANCE.getItem());

		contractCost = new ContractCost();
		contractCost.setContract(contract);
		contractCost.setContractresource(resource);

		//contractCost.setPaymentTerm(ItemEnum.getInstance().PAYMENT_TERM_TT.getItem());
		contractCost.setPaymentTerm(ItemEnum.getInstance().CONTRACT_PAYMENT_TERM_TT.getItem());

		if (typeMap.containsKey(invoiceType.getId())) {
			contractCost.setCostType(typeMap.get(invoiceType.getId()));
		} else if (costTypeValue.getValue() != null) {
			contractCost.setCostType((Item) costTypeValue.getValue());
		} else {
			contractCost.setCostType(ItemEnum.getInstance().COST_TYPE_OTHERS.getItem());
		}

		if (stageMap.containsKey(invoiceType.getId())) {
			contractCost.setCostStage(stageMap.get(invoiceType.getId()));
		} else {
			contractCost.setCostStage(ItemEnum.getInstance().CONTRACT_COST_STAGE_OTHER.getItem());
		}

		contractCost.setCompany(counterparty);
		contractCost.setDate(new Date());
		contractCost.setAmount(amount);
		contractCost.setCurrency(currency);
		contractCost.setPaymentRole(paymentRole);

		contractCost.setCreateBy(getCurrentUser());
		contractCost.setCreateTime(new Date());
		contractCost.setUpdateBy(getCurrentUser());
		contractCost.setUpdateTime(new Date());

		contractCost.setStatus(ItemEnum.getInstance().COST_STATUS_CONFIRM.getItem());

		// 新增invoiceCost
		contractCost = contractCostService.save(contractCost);

		ContractInvoiceDetail invoiceDetail = new ContractInvoiceDetail();
		invoiceDetail.setContractInvoice(contractInvoice);
		invoiceDetail.setContractCost(contractCost);
		invoiceDetail.setCurrency(currency);
		invoiceDetail.setAmount(amount);

		// 新增invoiceDetail
		contractInvoiceDetailService.save(invoiceDetail);

		Set<ContractEventFile> fileList = new HashSet<>();
		// 通过ContractEventFile来到找到shipevent,并判断是否存在，不存在则增加，存在则继续用
		for (ContractEventFile contractEventFile : contractEventFileList) {
			contractEventFile.setEventLinkId(contractInvoice.getId());
			fileList.add(contractEventFile);
		}
		
		if (fileList.size() > 0) {
			ContractShipmentEvent contractShipmentEvent = new ContractShipmentEvent();
			contractShipmentEvent.setContract(contract);
			Item docGenerate = new Item();
			docGenerate.setId(ItemConstants.ITEM_DOC_GENERATE);
			contractShipmentEvent.setEventId(docGenerate);
			contractShipmentEvent.setEventName("Invoice " + contractInvoice.getInvoiceRef() + " File Upload");
			contractShipmentEvent.setEventTime(new Date());
			contractShipmentEventService.save(contractShipmentEvent, fileList);
		}
	}

	// 提交后关闭
	public void commitAfter() {
		close();

		Collection<Window> wins = UI.getCurrent().getWindows();
		if (!ObjectUtils.isEmpty(wins)) {
			for (Window win : wins) {
				if (win instanceof AddCostWindow) {
					View obj = UI.getCurrent().getNavigator().getCurrentView();
					if (obj instanceof ContractDetailCostView) {
						this.addCloseListener(listener -> {
							ContractDetail view = (ContractDetail) obj;
							view.setSelectedTab(view.getContractInvoiceView());
						});
					}
					if (obj instanceof CostView) {
						this.addCloseListener(listener -> {
							UI.getCurrent().getNavigator().navigateTo(InvoiceView.INVOICE_VIEW);
						});
					}
				}

				win.close();
			}
		}
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	private VerticalLayout buildFileTable() {
		VerticalLayout fileLayout = new VerticalLayout();
		Label name = new Label(StringConstants.Attachment_upload);

		upLoadTable = new Table();
		upLoadTable.addStyleName("erp-table erp-table-striped");
		upLoadTable.setPageLength(3);
		upLoadTable.setWidth("100%");

		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		upLoadTable.setContainerDataSource(contractEventFileContainer);
		upLoadTable.setColumnHeader("fileName", StringConstants.FILE_NAME);
		upLoadTable.setColumnHeader("attachmentType", StringConstants.Attachment_Type);
		upLoadTable.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		upLoadTable.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);
		upLoadTable.setColumnHeader("action", StringConstants.ACTION);

		// 附件类型
		upLoadTable.addGeneratedColumn("attachmentType", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;

				// 合同类型的下拉框
				ComboBox typeBox = new ComboBox();
				BeanItemContainer<Item> itemContainer = new BeanItemContainer<Item>(Item.class);
				itemContainer.addAll(updateAttachmentType());
				typeBox.setContainerDataSource(itemContainer);
				typeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
				typeBox.setItemCaptionPropertyId("name");

				// 如果数据库该附件类型已存入，则取出
				typeBox.setValue(contractEventFile.getAttachmentType());

				// ComboBox的值改变时间
				typeBox.addValueChangeListener(e -> {
					contractEventFile.setAttachmentType((Item) typeBox.getValue());
				});

				return typeBox;

			}
		});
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
					return null;
				else
					return new Label(sdf.format(contractEventFile.getUploadTime()));
			}
		});
		upLoadTable.addGeneratedColumn("action", new ColumnGenerator() {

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
				Button deleteBtn = new Button(FontAwesome.TRASH_O);
				deleteBtn.addClickListener(e -> {
					UI.getCurrent().addWindow(buildDeleteFileMessageBox(contractEventFile, contractEventFileList,
							contractEventFileContainer, upLoadTable));
				});
				operationLayout.addComponents(downloadButton, deleteBtn);
				return operationLayout;
			}
		});

		upLoadTable.setVisibleColumns("fileName", "attachmentType", "upLoadUser", "uploadTime", "action");
		fileLayout.addComponents(name, upload, upLoadTable);

		upload.addSucceededListener(new SucceededListener() {
			@Override
			public void uploadSucceeded(SucceededEvent event) {
				// create object
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile.setFileName(receiver.getOldName());
				contractEventFile.setFileLocation(receiver.getNewName());
				contractEventFile.setEventLinkType("Invoice");
				contractEventFile.setUpLoadUser(getCurrentUser());
				contractEventFile.setUploadTime(new Date());
				if (!contractEventFile.getFileName().equals("") && contractEventFile.getFileName() != null) {
					try {
						ftpService.storeFile("EventFile", receiver.getNewName(),
								new ByteArrayInputStream(receiver.getFos().toByteArray()));
						contractEventFileList.add(contractEventFile);
						contractEventFileContainer.removeAllItems();
						contractEventFileContainer.addAll(contractEventFileList);
					} catch (Exception e) {
						NotificationUtil.error(e.getMessage());
						return;
					}					
				} else {
					NotificationUtil.error("Please select the correct file upload ");
				}
			}
		});

		return fileLayout;
	}

	// 刷新附件表格
	private List<Item> updateAttachmentType() {
		List<Item> typeList = new ArrayList<Item>();

		typeList.add(ItemEnum.getInstance().ATTACHMENT_TYPE_SIGNED_CONTRACT.getItem());
		typeList.add(ItemEnum.getInstance().ATTACHMENT_TYPE_LC_SWIFT.getItem());
		typeList.add(ItemEnum.getInstance().ATTACHMENT_TYPE_LC_ISSUANCE.getItem());
		typeList.add(ItemEnum.getInstance().ATTACHMENT_TYPE_ARRIVAL_NOTICE.getItem());
		typeList.add(ItemEnum.getInstance().ATTACHMENT_TYPE_LOADING_DOCS.getItem());
		typeList.add(ItemEnum.getInstance().ATTACHMENT_TYPE_INVOICE.getItem());
		typeList.add(ItemEnum.getInstance().ATTACHMENT_TYPE_PRESENTED_DOCS.getItem());
		typeList.add(ItemEnum.getInstance().ATTACHMENT_TYPE_CIQ.getItem());
		typeList.add(ItemEnum.getInstance().ATTACHMENT_TYPE_LAYTIME.getItem());
		typeList.add(ItemEnum.getInstance().ATTACHMENT_TYPE_FRTDIFF.getItem());
		typeList.add(ItemEnum.getInstance().ATTACHMENT_TYPE_OTHERS.getItem());

		return typeList;
	}

	// 删除按钮的提示框
	public MessageBox buildDeleteFileMessageBox(ContractEventFile contractEventFile, Set<ContractEventFile> fileList,
			BeanItemContainer<ContractEventFile> fileContainer, Table fable) {
		MessageBox box = new MessageBox();
		box.setBtnDeleteIcon();
		box.setInfo("Are you sure you want to delete ？");
		box.setYesBtnEvent(e -> {
			box.close();
			deleteFile(contractEventFile, fileList, fileContainer, fable);
		});
		box.setNoBtnEvent(e -> {
			box.close();
		});
		return box;
	}

	private void deleteFile(ContractEventFile contractEventFile, Set<ContractEventFile> fileList,
			BeanItemContainer<ContractEventFile> fileContainer, Table table) {
		try {
			ftpService.deleteFile("EventFile", contractEventFile.getFileLocation());
		} catch (Exception e) {
			NotificationUtil.error(e.getMessage());
			return;
		}
		if (contractEventFile.getId() != null) {
			// Delete this file from FTP
			contractEventFileService.delete(contractEventFile);
		}
		// 从set中删除
		fileList.remove(contractEventFile);

		fileContainer.removeAllItems();
		fileContainer.addAll(fileList);
		// table.setPageLength(table.getItemIds().size());
	}

}
