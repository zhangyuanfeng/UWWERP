package com.bpt.ui.view.physical.Contract.Invoice;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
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
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.util.ObjectUtils;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.entity.BLResourceMapping;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractInvoiceOffset;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.FileTemplate;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Ladingbill;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.Ship;
import com.bpt.entity.User;
import com.bpt.service.ActivityControlService;
import com.bpt.service.BLResourceMappingService;
import com.bpt.service.BillLadingService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceOffsetService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.FileTemplateService;
import com.bpt.service.FtpService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.physical.Contract.ContractDetail;
import com.bpt.ui.view.physical.Contract.Cost.AddCostWindow;
import com.bpt.ui.view.physical.Contract.Cost.ContractDetailCostView;
import com.bpt.ui.view.physical.Contract.Cost.CostView;
import com.bpt.ui.view.physical.Contract.Event.template.CertOfAnalysis;
import com.bpt.ui.view.physical.Contract.Event.template.CertOfOrigin;
import com.bpt.ui.view.physical.Contract.Event.template.CertOfWeight;
import com.bpt.util.FileUtil;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.bpt.util.downloader.StreamSourceAsExcelTemplate;
import com.bpt.util.downloader.WaterRemarkContract;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.navigator.View;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.Component;
import com.vaadin.v7.ui.CheckBox;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.Upload;
import com.vaadin.v7.ui.Upload.SucceededEvent;
import com.vaadin.v7.ui.Upload.SucceededListener;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

//import io.searchbox.action.Action;

@SuppressWarnings("serial")
public class AddContractInvoiceWindow extends Window implements InvoiceSelect, LinkInvoiceSelect {

	private static final ContractInvoiceOffset InvoiceOffset = null;

	private TextField InvoiceRefValue;
	private ErpComboBox CounterpartyValue;
	private TextField CounterpartyRefValue;
	private ComboBox InvoiceTypeValue;
	private TextField AmountValue;
	private ComboBox CurrencyValue;
	private Label StatusValue;
	private DateField InvoiceDateValue;
	private TextField detailValue;
	private ComboBox LCValue;
	private BeanItemContainer<Letterofcredit> lcContainer;
	private ComboBox paymentRoleValue;
	private DateField paymentDueDateValue;
	private ComboBox paymentModeValue;

	private Button save;
	private Button submit;
	private Button resubmit;
	private ConfirmButton cancel;

	private BeanItemContainer<ContractEventFile> blEventFileContainer;
	private Set<ContractEventFile> blEventFileList = new HashSet<ContractEventFile>();
	private VerticalLayout rightlayout;
	private ComboBox fileTemplateComboBox;
	private Button createFileBtn;
	private TextField percentageValue;
	private TextField supplierInvoiceNumberValue;
	private Label supplierInvoiceNumberLabel;
	private Contract contract;
	private CheckBox fdcheckbox = new CheckBox("No Need Freight Differential Cost or Laytime Cost");

	private ContractInvoice contractInvoice;

	private List<ContractInvoiceDetail> InvoiceDetailList;
	private List<ContractInvoiceOffset> InvoiceOffsetList;

	private VerticalLayout mainLayout;
	private ApplicationContext context;

	private ItemService itemService;

	private CompanyService companyService;

	private ContractInvoiceService contractInvoiceService;

	private BLResourceMappingService blResourceMappingService;
	private FileTemplateService fileTemplateService;

	private ContractInvoiceDetailService contractInvoiceDetailService;
	private ContractInvoiceOffsetService contractInvoiceOffsetService;
	private ContractShipmentEventService contractShipmentEventService;

	private LCResourceService lcResourceService;

	private ContractCostService contractCostService;
	private BillLadingService blService;

	private Table table;
	private Table linkInvoiceTable;

	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private Upload upload;
	private FtpFileReceiver receiver;
	private Table upLoadTable;
	private ContractEventFileService contractEventFileService;
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();

	private int j;
	private int k;

	private InvoiceRefresh invoiceRefresh;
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
	@Autowired
	private ActivityControlService activityControlService;

	private VerticalLayout filelayout;
	private Button addLinkVoice;
	private Button addCost;
	private boolean isInitData = false;

	public AddContractInvoiceWindow(@Autowired ApplicationContext context, InvoiceRefresh invoiceRefresh) {
		super();
		center();
		setWidth("1500px");
		this.context = context;
		this.invoiceRefresh = invoiceRefresh;
		activityControlService = context.getBean(ActivityControlService.class);
		applicationConfiguration = context.getBean(ApplicationConfiguration.class);
		itemService = context.getBean(ItemService.class);
		companyService = context.getBean(CompanyService.class);
		contractInvoiceService = context.getBean(ContractInvoiceService.class);
		contractInvoiceDetailService = context.getBean(ContractInvoiceDetailService.class);
		contractInvoiceOffsetService = context.getBean(ContractInvoiceOffsetService.class);
		contractEventFileService = context.getBean(ContractEventFileService.class);
		contractCostService = context.getBean(ContractCostService.class);
		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		lcResourceService = context.getBean(LCResourceService.class);
		taskService = context.getBean(TaskService.class);
		repositoryService = context.getBean(RepositoryService.class);
		formService = context.getBean(FormService.class);
		blResourceMappingService = context.getBean(BLResourceMappingService.class);
		fileTemplateService = context.getBean(FileTemplateService.class);
		blService = context.getBean(BillLadingService.class);
		ftpService = context.getBean(FtpService.class);
		receiver = new FtpFileReceiver();
		upload = new Upload(null, receiver);
		upload.addStyleName("erp-primary");

		mainLayout = new VerticalLayout();
		mainLayout.setHeight("600px");
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);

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

		// 关联费用
		GridLayout costDetailGridLayout = new GridLayout(6, 1);
		mainLayout.addComponents(costDetailGridLayout);
		costDetailGridLayout.setSpacing(true);
		costDetailGridLayout.setWidth("100%");

		Label costDetail = new Label(StringConstants.Cost_Detail);
		costDetailGridLayout.addComponent(costDetail, 0, 0);

		addCost = new Button(StringConstants.Add_Cost);
		addCost.setIcon(FontAwesome.PLUS);
		addCost.addStyleName("erp-btn erp-primary erp-pull-left");
		costDetailGridLayout.addComponent(addCost, 3, 0);

		addCost.addClickListener(e -> {
			AddContractInvoiceDetailWindow addContractInvoiceDetailWindow = new AddContractInvoiceDetailWindow(context,
					this, companyService.findActiveExcludeChinese());
			addContractInvoiceDetailWindow.initData((Company) CounterpartyValue.getValue(), contract,
					InvoiceDetailList);
			UI.getCurrent().addWindow(addContractInvoiceDetailWindow);
		});

		table = buildAddCostTable();
		mainLayout.addComponent(table);

		fdcheckbox.addValueChangeListener(e -> {			
			if(isInitData) {
				return;
			}
			if (fdcheckbox.getValue()) {
				// 消息提示框
				MessageBox box = new MessageBox();
				box.setBtnConfirmIcon();
				box.setInfo("Are you Confirm this Invoice no need Freight Differential Cost or Laytime Cost");
				box.setYesBtnEvent(e1 -> {
					fdcheckbox.setValue(true);
					box.close();
				});
				box.setNoBtnEvent(e2 -> {
					fdcheckbox.setValue(false);
					box.close();
				});
				UI.getCurrent().addWindow(box);
			}
		});

		mainLayout.addComponent(fdcheckbox);

		// 关联发票
		GridLayout linkInvoiceGridLayout = new GridLayout(6, 1);
		mainLayout.addComponents(linkInvoiceGridLayout);
		linkInvoiceGridLayout.setSpacing(true);
		linkInvoiceGridLayout.setWidth("100%");

		Label linkVoice = new Label(StringConstants.Offset_Invoice);
		linkInvoiceGridLayout.addComponent(linkVoice, 0, 0);

		addLinkVoice = new Button(StringConstants.Add_Offset_Invoice);
		addLinkVoice.setIcon(FontAwesome.PLUS);
		addLinkVoice.addStyleName("erp-btn erp-primary erp-pull-left");
		linkInvoiceGridLayout.addComponent(addLinkVoice, 3, 0);

		addLinkVoice.addClickListener(e -> {
			AddContractInvoiceOffsetWindow addContractInvoiceOffsetWindow = context
					.getBean(AddContractInvoiceOffsetWindow.class, this);
			addContractInvoiceOffsetWindow.initData(this.contractInvoice, (Company) CounterpartyValue.getValue(),
					contract, InvoiceOffsetList);
			UI.getCurrent().addWindow(addContractInvoiceOffsetWindow);
		});
		// 关联发票的表格
		linkInvoiceTable = buildLinkInvoiceTable();
		mainLayout.addComponent(linkInvoiceTable);

		// 附件的表格
		filelayout = buildFileTable();
		mainLayout.addComponent(filelayout);

		// 提交
		HorizontalLayout ActionLayout = new HorizontalLayout();
		mainLayout.addComponent(ActionLayout);
		mainLayout.setComponentAlignment(ActionLayout, Alignment.MIDDLE_CENTER);

		save = new Button(StringConstants.Save_Draft);
		save.addStyleName("erp-btn erp-primary erp-mr-5");

		submit = new Button(StringConstants.Submit_to_Approve);
		submit.addStyleName("erp-btn erp-dark");

		// 重新提交
		resubmit = new Button(StringConstants.Resubmit_Invoice);
		resubmit.addStyleName("erp-btn erp-dark erp-mr-5");
		resubmit.setVisible(false);

		cancel = new ConfirmButton(StringConstants.CANCEL, StringConstants.CONFIRM_CANCEL);
		cancel.addStyleName("erp-btn erp-secondary");

		initEvent();

		ActionLayout.addComponent(save);
		ActionLayout.setComponentAlignment(save, Alignment.MIDDLE_CENTER);
		ActionLayout.addComponent(submit);
		ActionLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
		ActionLayout.addComponent(resubmit);
		ActionLayout.setComponentAlignment(resubmit, Alignment.MIDDLE_CENTER);
		ActionLayout.addComponent(cancel);
		ActionLayout.setComponentAlignment(cancel, Alignment.MIDDLE_CENTER);
		// Panel panel = new Panel();
		// panel.setContent(mainLayout);
		setContent(mainLayout);
		setModal(true);
		setCaption(StringConstants.Browse);
	}

	// 保存前的验证
	private boolean checkCostByType() {
		Item invoiceType = (Item) InvoiceTypeValue.getValue();
		if (invoiceType.equals(ItemEnum.getInstance().INV_TYPE_ADJUSTMENT.getItem())
				|| invoiceType.equals(ItemEnum.getInstance().INV_TYPE_FINAL.getItem())) {

			// 是否存在运费差Freight Differential
			boolean hasFreightDifferential = false;
			// 是否存在速遣费Despatch
			boolean hasDespatch = false;
			// 是否存在滞期费Demurrage
			boolean hasDemurrage = false;

			for (ContractInvoiceDetail contractInvoiceDetail : InvoiceDetailList) {
				Item costType = contractInvoiceDetail.getContractCost().getCostType();
				if (costType.equals(ItemEnum.getInstance().OTHER_COST_TYPE_FREIGHT_DIFFERENTIAL.getItem())) {
					hasFreightDifferential = true;
				} else if (costType.equals(ItemEnum.getInstance().OTHER_COST_TYPE_DESPATCH.getItem())) {
					hasDespatch = true;
				} else if (costType.equals(ItemEnum.getInstance().OTHER_COST_TYPE_DEMURRAGE.getItem())) {
					hasDemurrage = true;
				}
			}

			if (hasFreightDifferential == false && !fdcheckbox.getValue()) {
				NotificationUtil.error("Need the Cost kind of Freight Differential!");
				return false;
			}
			if (hasDespatch == false && hasDemurrage == false && !fdcheckbox.getValue()) {
				NotificationUtil.error("Need the Cost kind of Despatch or Demurrage!");
				return false;
			}
		}
		return true;
	}

	/**
	 * 检查公司是不是特定公司，RGL、RYL、ST，以及关联公司<br/>
	 * true 如果包含，否则 false。
	 * 
	 * @param counterparty
	 * @return
	 */
	private boolean checkCounterparty(Company counterparty) {

		List<Company> companys = new ArrayList<>();
		for (String code : applicationConfiguration.getEquivalentIntLe()) {
			companys.add(companyService.findByCodeAndCompanyType(code,ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getItem()));
		}

		if (companys.contains(counterparty))
			return true;

		return false;
	}

	private void initEvent() {
		save.addClickListener(e -> {
			save.setEnabled(false);

			try {
				percentageValue.validate();
				InvoiceTypeValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				InvoiceTypeValue.setValidationVisible(true);
				percentageValue.setValidationVisible(true);
				save.setEnabled(true);
				return;
			}

			if (InvoiceDetailList.size() == 0) {
				NotificationUtil.error("Cost Detail can not be null.");
				save.setEnabled(true);
				return;
			}

			// supplierInvoiceNumber
			if (InvoiceDetailList.get(0).getContractCost().getContract().getRoleId()
					.equals(ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getItem())) {
				try {
					supplierInvoiceNumberValue.validate();
				} catch (InvalidValueException invalidValueException) {
					NotificationUtil.show(invalidValueException.getMessage());
					supplierInvoiceNumberValue.setValidationVisible(true);
					save.setEnabled(true);
					return;
				}
			}


			// 验证是否选择同一Company
			List<ContractInvoiceDetail> contractInvoiceDetails = new ArrayList<ContractInvoiceDetail>();
			List<ContractInvoiceOffset> contractInvoiceOffsetDetails = new ArrayList<ContractInvoiceOffset>();

			String msg = checkDetailTable(contractInvoiceDetails);
			if (!StringUtils.isTrimEmpty(msg)) {
				NotificationUtil.show(msg);
				return;
			}

			if (contractInvoice == null) {
				contractInvoice = new ContractInvoice();
			}

			// 2017-02-14 BE-34
			if (contractInvoice.getId() == null) {
				contractInvoice.setCreateBy(getCurrentUser());
				contractInvoice.setCreateTime(new Date());
			}

			contractInvoice.setUpdateBy(getCurrentUser());
			contractInvoice.setUpdateTime(new Date());

			if (fdcheckbox.getValue()) {
				contractInvoice.setNoNeedFd(1);
			} else {
				contractInvoice.setNoNeedFd(0);
			}

			Item oldInvoiceType = contractInvoice.getInvoiceType();
			Item newInvoiceType = (Item) InvoiceTypeValue.getValue();
			contractInvoice.setInvoiceType(newInvoiceType);

			if (contractInvoice.getId() == null || !oldInvoiceType.equals(newInvoiceType)) {
				Contractresource resource = null;
				Contract contractTmp = null;
				if (!ObjectUtils.isEmpty(contractInvoiceDetails)) {
					for (ContractInvoiceDetail ciDetail : contractInvoiceDetails) {
						if (resource == null && ciDetail.getContractCost() != null) {
							resource = ciDetail.getContractCost().getContractresource();
						}

						if (contractTmp == null && ciDetail.getContractCost() != null) {
							contractTmp = ciDetail.getContractCost().getContract();
						}
					}
				}

				if (contractTmp == null)
					contractTmp = contract;

				// if (contractInvoice.getInvoiceRef() == null)
				contractInvoice
						.setInvoiceRef(contractInvoiceService.findInvoiceRef(resource, contractTmp, contractInvoice));
				contractInvoice.setContract(contractTmp);
			}

			contractInvoice.setCounterpartyId((Company) CounterpartyValue.getValue());
			contractInvoice.setCounterpartyRef(CounterpartyRefValue.getValue());
			contractInvoice.setPercentage(new BigDecimal(percentageValue.getValue()));
			contractInvoice.setAmount(new BigDecimal(AmountValue.getValue().equals("") ? "0" : AmountValue.getValue()));
			contractInvoice.setCurrency((Item) CurrencyValue.getValue());
			contractInvoice.setCreateDate(InvoiceDateValue.getValue());
			contractInvoice.setPaymentRole((Item) paymentRoleValue.getValue());

			contractInvoice.setPaymentDueDate(paymentDueDateValue.getValue());
			
			contractInvoice.setPaymentMode((Item) paymentModeValue.getValue());

			contractInvoice.setDetail(detailValue.getValue());
			contractInvoice.setLc((Letterofcredit) LCValue.getValue());

			if (InvoiceDetailList.get(0).getContractCost().getContract().getRoleId()
					.equals(ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getItem())) {
				contractInvoice.setSupplierInvoiceNumber(supplierInvoiceNumberValue.getValue());
			} else {
				contractInvoice.setSupplierInvoiceNumber(null);
			}

			if (contractInvoice.getInvoiceStatusId() == null) {
				Item invoiceStatus = new Item();
				invoiceStatus.setId(ItemConstants.ITEM_INVOICE_DRAFT);
				contractInvoice.setInvoiceStatusId(invoiceStatus);
			}

			contractInvoice = contractInvoiceService.save(contractInvoice);

			// Detail集赋予contractInvoice
			for (ContractInvoiceDetail tmp : contractInvoiceDetails) {
				tmp.setContractInvoice(contractInvoice);
			}
			// 批量新增Details
			contractInvoiceDetailService.save(contractInvoiceDetails);

			checkOffsetDetailTable(contractInvoiceOffsetDetails);

			for (ContractInvoiceOffset offset : contractInvoiceOffsetDetails) {
				offset.setContractInvoice(contractInvoice);
			}
			contractInvoiceOffsetService.save(contractInvoiceOffsetDetails);

			List<Contract> contractList = new Vector<Contract>();

			for (ContractInvoiceDetail invoiceDetail : InvoiceDetailList) {
				Contract costContract = invoiceDetail.getContractCost().getContract();
				if (!contractList.contains(costContract)) {
					contractList.add(costContract);
				}
			}

			Set<ContractEventFile> fileList = new HashSet<>();
			fileList.addAll(blEventFileList);
			fileList.addAll(contractEventFileList);
			
			if (fileList.size() > 0) {
				// 通过ContractEventFile来到找到shipevent,并判断是否存在，不存在则增加，存在则继续用
				ContractShipmentEvent contractShipmentEventt = null;
				for (ContractEventFile contractEventFile : fileList) {
					contractEventFile.setEventLinkId(contractInvoice.getId());
					contractShipmentEventt = contractEventFile.getContractShipmentEvent();
					fileList.add(contractEventFile);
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
						contractShipmentEventService.save(contractShipmentEvent, fileList);
					} else {
						contractShipmentEventService.save(contractShipmentEventt, fileList);
					}
				}
			}

			NotificationUtil.success("Save success!");
			commitAfter();
		});

		submit.addClickListener(e -> {
			submit.setEnabled(false);

			try {
				percentageValue.validate();
				InvoiceTypeValue.validate();
				paymentModeValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				InvoiceTypeValue.setValidationVisible(true);
				percentageValue.setValidationVisible(true);
				submit.setEnabled(true);
				return;
			}

			// 验证是否选择同一Company
			List<ContractInvoiceDetail> contractInvoiceDetails = new ArrayList<ContractInvoiceDetail>();

			List<ContractInvoiceOffset> contractInvoiceOffsetDetails = new ArrayList<ContractInvoiceOffset>();

			String msg = checkDetailTable(contractInvoiceDetails);
			if (!StringUtils.isTrimEmpty(msg)) {
				NotificationUtil.show(msg);
				return;
			}
			if (contractInvoiceDetails.size() == 0) {
				NotificationUtil.error("Cost Detail can not be null.");
				return;
			}
			
			if(paymentModeValue.getValue() == null) {
				NotificationUtil.error("Payment Mode can not be null.");
				return;
			}

			// supplierInvoiceNumber
			if (contractInvoiceDetails.get(0).getContractCost().getContract().getRoleId()
					.equals(ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getItem())) {
				try {
					supplierInvoiceNumberValue.validate();
				} catch (InvalidValueException invalidValueException) {
					NotificationUtil.show(invalidValueException.getMessage());
					supplierInvoiceNumberValue.setValidationVisible(true);
					submit.setEnabled(true);
					return;
				}
			}

			if (!checkCostByType()) {
				submit.setEnabled(true);
				return;
			}

			Item role = new Item();
			role.setId(ItemConstants.ITEM_ROLE_SELLER);
			
			//如果是预付款发票不需要Vessel Nomination事件
			Boolean needVessel = true;
			Item newInvoiceType = (Item) InvoiceTypeValue.getValue();
			if(newInvoiceType!=null&&(newInvoiceType.getId().intValue() == ItemEnum.getInstance().INV_TYPE_ADVANCE.getId()||
				newInvoiceType.getId().intValue() == ItemEnum.getInstance().INV_TYPE_COMMERCIAL_INVOICE.getId()||
				newInvoiceType.getId().intValue() == ItemEnum.getInstance().INV_TYPE_DEBIT_NOTE.getId()||
				newInvoiceType.getId().intValue() == ItemEnum.getInstance().INV_TYPE_CREDIT_NOTE.getId())){
				needVessel = false;
			}
			
			//货款发票必须有对应的Cost
			Boolean costCheck = true;
			
			if(newInvoiceType!=null&&(newInvoiceType.getId().intValue() == ItemEnum.getInstance().INV_TYPE_ADVANCE.getId())){
				costCheck = false;
				for (ContractInvoiceDetail tmp : contractInvoiceDetails) {
					if(tmp.getContractCost().getCostType().getId().intValue() == ItemEnum.getInstance().COST_TYPE_ADVANCE_PAYMENT.getId()) {
						costCheck = true;
					}
				}
			}else if(newInvoiceType!=null&&(newInvoiceType.getId().intValue() == ItemEnum.getInstance().INV_TYPE_PROVISIONAL.getId())){
				costCheck = false;
				for (ContractInvoiceDetail tmp : contractInvoiceDetails) {
					if(tmp.getContractCost().getCostType().getId().intValue() == ItemEnum.getInstance().COST_TYPE_PROVISIONAL.getId()) {
						costCheck = true;
					}
				}
			}else if(newInvoiceType!=null&&(newInvoiceType.getId().intValue() == ItemEnum.getInstance().INV_TYPE_ADJUSTMENT.getId())){
				costCheck = false;
				for (ContractInvoiceDetail tmp : contractInvoiceDetails) {
					if(tmp.getContractCost().getCostType().getId().intValue() == ItemEnum.getInstance().COST_TYPE_PRICE_ADJUSTMENT.getId()) {
						costCheck = true;
					}
				}
			}else if(newInvoiceType!=null&&(newInvoiceType.getId().intValue() == ItemEnum.getInstance().INV_TYPE_FINAL.getId())){
				costCheck = false;
				for (ContractInvoiceDetail tmp : contractInvoiceDetails) {
					if(tmp.getContractCost().getCostType().getId().intValue() == ItemEnum.getInstance().COST_TYPE_FINAL.getId()) {
						costCheck = true;
					}
				}
			}
			
			if(!costCheck) {
				NotificationUtil.error("The cost tpye must match with inv type!");
				return;
			}
			
			for (ContractInvoiceDetail contractInvoiceDetail : contractInvoiceDetails) {
				// 判断是否有Vessel Nomination事件，没有的话不允许提交
				int cseNum = 0;
				List<ContractShipmentEvent> contractshipmentevents = contractShipmentEventService
						.findByContract(contractInvoiceDetail.getContractCost().getContract());
				for (ContractShipmentEvent contractShipmentEvent : contractshipmentevents) {
					if (contractShipmentEvent.getEventId().getId() == ItemConstants.ITEM_VESSEL_NOMINATION) {
						cseNum += 1;
					}
				}
				if (cseNum < 1 && contractInvoiceDetail.getContractCost().getContract().getRoleId()
						.getId() == ItemConstants.ITEM_ROLE_BUYER && needVessel) {
					NotificationUtil.error("please submit vessel nomination event first.");
					return;
				}
				role = contractInvoiceDetail.getContractCost().getContract().getRoleId();
			}

			if (contractInvoice == null) {
				contractInvoice = new ContractInvoice();
			}

			// 2017-02-14 BE-34
			if (contractInvoice.getId() == null) {
				contractInvoice.setCreateBy(getCurrentUser());
				contractInvoice.setCreateTime(new Date());
			}

			contractInvoice.setUpdateBy(getCurrentUser());
			contractInvoice.setUpdateTime(new Date());
			contractInvoice.setLc((Letterofcredit) LCValue.getValue());

			if (fdcheckbox.getValue()) {
				contractInvoice.setNoNeedFd(1);
			} else {
				contractInvoice.setNoNeedFd(0);
			}

			Item oldInvoiceType = contractInvoice.getInvoiceType();
			contractInvoice.setInvoiceType(newInvoiceType);

			if (contractInvoice.getId() == null || !oldInvoiceType.equals(newInvoiceType)) {
				Contractresource resource = null;
				Contract contractTmp = null;
				if (!ObjectUtils.isEmpty(contractInvoiceDetails)) {
					/*
					 * ContractInvoiceDetail ciDetail = contractInvoiceDetails.get(0); if
					 * (ciDetail.getContractCost() != null) { resource =
					 * ciDetail.getContractCost().getContractresource(); contractTmp =
					 * ciDetail.getContractCost().getContract(); }
					 */
					for (ContractInvoiceDetail ciDetail : contractInvoiceDetails) {
						if (resource == null && ciDetail.getContractCost() != null) {
							resource = ciDetail.getContractCost().getContractresource();
						}

						if (contractTmp == null && ciDetail.getContractCost() != null) {
							contractTmp = ciDetail.getContractCost().getContract();
						}
					}
				}

				if (contractTmp == null)
					contractTmp = contract;
				// if (contractInvoice.getInvoiceRef() == null)
				contractInvoice
						.setInvoiceRef(contractInvoiceService.findInvoiceRef(resource, contractTmp, contractInvoice));
				contractInvoice.setContract(contractTmp);
			}

			contractInvoice.setCounterpartyId((Company) CounterpartyValue.getValue());
			contractInvoice.setCounterpartyRef(CounterpartyRefValue.getValue());
			contractInvoice.setPercentage(new BigDecimal(percentageValue.getValue()));
			contractInvoice.setAmount(new BigDecimal(AmountValue.getValue()));
			contractInvoice.setCurrency((Item) CurrencyValue.getValue());
			contractInvoice.setCreateDate(InvoiceDateValue.getValue());

			contractInvoice.setDetail(detailValue.getValue());
			contractInvoice.setPaymentRole((Item) paymentRoleValue.getValue());

			if (contractInvoiceDetails.get(0).getContractCost().getContract().getRoleId()
					.equals(ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getItem())) {
				contractInvoice.setSupplierInvoiceNumber(supplierInvoiceNumberValue.getValue());
			} else {
				contractInvoice.setSupplierInvoiceNumber(null);
			}

			contractInvoice.setPaymentDueDate(paymentDueDateValue.getValue());

			if (paymentModeValue.getValue() == null)
				contractInvoice.setPaymentMode(null);
			else
				contractInvoice.setPaymentMode((Item) paymentModeValue.getValue());

			contractInvoiceService.save(contractInvoice);

			// Detail集赋予contractInvoice
			for (ContractInvoiceDetail tmp : contractInvoiceDetails) {
				tmp.setContractInvoice(contractInvoice);
			}

			// 批量新增Details
			contractInvoiceDetailService.save(contractInvoiceDetails);

			checkOffsetDetailTable(contractInvoiceOffsetDetails);

			for (ContractInvoiceOffset offset : contractInvoiceOffsetDetails) {
				offset.setContractInvoice(contractInvoice);
			}
			contractInvoiceOffsetService.save(contractInvoiceOffsetDetails);

			List<Contract> contractList = new Vector<Contract>();

			for (ContractInvoiceDetail invoiceDetail : InvoiceDetailList) {
				Contract costContract = invoiceDetail.getContractCost().getContract();
				if (!contractList.contains(costContract)) {
					contractList.add(costContract);
				}
			}

			Set<ContractEventFile> fileList = new HashSet<>();
			fileList.addAll(blEventFileList);
			fileList.addAll(contractEventFileList);

			if (fileList.size() > 0) {
				ContractShipmentEvent contractShipmentEventt = null;
				for (ContractEventFile contractEventFile : fileList) {
					contractEventFile.setEventLinkId(contractInvoice.getId());
					contractShipmentEventt = contractEventFile.getContractShipmentEvent();
					fileList.add(contractEventFile);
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
						contractShipmentEventService.save(contractShipmentEvent, fileList);
					} else {
						contractShipmentEventService.save(contractShipmentEventt, fileList);
					}
				}
			}
			
			// 如果不是RPO、 PA、 FIN直接审批通过
			if (!newInvoiceType.equals(ItemEnum.getInstance().INV_TYPE_ADJUSTMENT.getItem())
					&& !newInvoiceType.equals(ItemEnum.getInstance().INV_TYPE_FINAL.getItem())) {
				contractInvoice.setInvoiceStatusId(ItemEnum.getInstance().INV_STATUS_Approved.getItem());
				contractInvoice = contractInvoiceService.save(contractInvoice);
			} else {
				if (applicationConfiguration.getEquivalentIntLe()
						.contains(contractInvoice.getCounterpartyId().getCompanyCode())) {
					if (contractInvoice.getInvoiceType().getId() == ItemEnum.getInstance().INV_TYPE_ADJUSTMENT
							.getId()) {
						Item invoiceStatus = new Item();
						invoiceStatus.setId(ItemConstants.ITEM_INVOICE_APPROVED);
						contractInvoice.setInvoiceStatusId(invoiceStatus);
						contractInvoice = contractInvoiceService.save(contractInvoice);
					} else {
						contractInvoice = contractInvoiceService.save(contractInvoice);
						ContractInvoiceDetail contractInvoiceDetail = contractInvoiceDetails.get(0);
						ContractCost contractCost = contractInvoiceDetail.getContractCost();
						ProcessDefinition processDefintition;

						String RGLInvoiceConfirmFlowName = activityControlService.findByTeamIdAndProcessName(
								contractCost.getContract().getProfitCenter(), "RGLInvoiceConfirm");

						processDefintition = repositoryService.createProcessDefinitionQuery()
								.processDefinitionKey(RGLInvoiceConfirmFlowName).latestVersion().singleResult();

						Map<String, String> variables = new HashMap<String, String>();
						variables.put("costCenter", contractCost.getContract().getCostCenter().getCostCenterCode());
						variables.put("eventType", "Invoice");
						variables.put("eventAction", "Submit");
						variables.put("eventUser", getCurrentUser().getUserid());
						variables.put("contractOperator", contractCost.getContract().getOperationUserId().getUserid());
						variables.put("eventId", new Integer(contractInvoice.getId()).toString());

						ProcessInstance processInstance = formService.submitStartFormData(processDefintition.getId(),
								variables);
					}
				} else {
					Item invoiceStatus = new Item();
					invoiceStatus.setId(ItemConstants.ITEM_INVOICE_REQUEST);
					contractInvoice.setInvoiceStatusId(invoiceStatus);
					contractInvoice = contractInvoiceService.save(contractInvoice);

					if (contractInvoiceDetails.size() > 0) {
						ContractInvoiceDetail contractInvoiceDetail = contractInvoiceDetails.get(0);
						ContractCost contractCost = contractInvoiceDetail.getContractCost();
						ProcessDefinition processDefintition;

						String finalInvoiceConfirmFlowName = activityControlService.findByTeamIdAndProcessName(
								contractCost.getContract().getProfitCenter(), "ImportInvoiceConfirm");

						String exportInvoiceConfirmFlowName = activityControlService.findByTeamIdAndProcessName(
								contractCost.getContract().getProfitCenter(), "FinalInvoiceConfirm");

						if (role.getId() == ItemConstants.ITEM_ROLE_BUYER) {
							processDefintition = repositoryService.createProcessDefinitionQuery()
									.processDefinitionKey(finalInvoiceConfirmFlowName).latestVersion().singleResult();
						} else {
							processDefintition = repositoryService.createProcessDefinitionQuery()
									.processDefinitionKey(exportInvoiceConfirmFlowName).latestVersion().singleResult();
						}

						Map<String, String> variables = new HashMap<String, String>();
						variables.put("costCenter", contractCost.getContract().getCostCenter().getCostCenterCode());
						variables.put("eventType", "Invoice");
						variables.put("eventAction", "Submit");
						variables.put("eventUser", getCurrentUser().getUserid());
						variables.put("contractOperator", contractCost.getContract().getOperationUserId().getUserid());
						variables.put("eventId", new Integer(contractInvoice.getId()).toString());

						ProcessInstance processInstance = formService.submitStartFormData(processDefintition.getId(),
								variables);
					}
				}
			}
			commitAfter();
		});

		resubmit.addClickListener(e -> {
			resubmit.setEnabled(false);

			try {
				percentageValue.validate();
				InvoiceTypeValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				InvoiceTypeValue.setValidationVisible(true);
				percentageValue.setValidationVisible(true);
				resubmit.setEnabled(true);
				return;
			}

			// 验证是否选择同一Company
			List<ContractInvoiceDetail> contractInvoiceDetails = new ArrayList<ContractInvoiceDetail>();

			List<ContractInvoiceOffset> contractInvoiceOffsetDetails = new ArrayList<ContractInvoiceOffset>();

			String msg = checkDetailTable(contractInvoiceDetails);
			if (!StringUtils.isTrimEmpty(msg)) {
				NotificationUtil.show(msg);
				return;
			}
			if (contractInvoiceDetails.size() == 0) {
				NotificationUtil.error("Cost Detail can not be null.");
				return;
			}

			// supplierInvoiceNumber
			if (contractInvoiceDetails.get(0).getContractCost().getContract().getRoleId()
					.equals(ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getItem())) {
				try {
					supplierInvoiceNumberValue.validate();
				} catch (InvalidValueException invalidValueException) {
					NotificationUtil.show(invalidValueException.getMessage());
					supplierInvoiceNumberValue.setValidationVisible(true);
					resubmit.setEnabled(true);
					return;
				}
			}

			if (!checkCostByType()) {
				resubmit.setEnabled(true);
				return;
			}

			Item role = new Item();
			role.setId(ItemConstants.ITEM_ROLE_SELLER);
			for (ContractInvoiceDetail contractInvoiceDetail : contractInvoiceDetails) {
				// 判断是否有Vessel Nomination事件，没有的话不允许提交
				int cseNum = 0;
				List<ContractShipmentEvent> contractshipmentevents = contractShipmentEventService
						.findByContract(contractInvoiceDetail.getContractCost().getContract());
				for (ContractShipmentEvent contractShipmentEvent : contractshipmentevents) {
					if (contractShipmentEvent.getEventId().getId() == ItemConstants.ITEM_VESSEL_NOMINATION) {
						cseNum += 1;
					}
				}
				if (cseNum < 1 && contractInvoiceDetail.getContractCost().getContract().getRoleId()
						.getId() == ItemConstants.ITEM_ROLE_BUYER) {
					NotificationUtil.error("please submit vessel nomination event first.");
					return;
				}
				role = contractInvoiceDetail.getContractCost().getContract().getRoleId();
			}

			if (contractInvoice == null) {
				contractInvoice = new ContractInvoice();
			}

			// 2017-02-14 BE-34
			if (contractInvoice.getId() == null) {
				contractInvoice.setCreateBy(getCurrentUser());
				contractInvoice.setCreateTime(new Date());
			}

			contractInvoice.setUpdateBy(getCurrentUser());
			contractInvoice.setUpdateTime(new Date());
			contractInvoice.setLc((Letterofcredit) LCValue.getValue());

			Item oldInvoiceType = contractInvoice.getInvoiceType();
			Item newInvoiceType = (Item) InvoiceTypeValue.getValue();
			contractInvoice.setInvoiceType(newInvoiceType);

			if (contractInvoice.getId() == null || !oldInvoiceType.equals(newInvoiceType)) {
				Contractresource resource = null;
				Contract contractTmp = null;
				if (!ObjectUtils.isEmpty(contractInvoiceDetails)) {
					/*
					 * ContractInvoiceDetail ciDetail = contractInvoiceDetails.get(0); if
					 * (ciDetail.getContractCost() != null) { resource =
					 * ciDetail.getContractCost().getContractresource(); contractTmp =
					 * ciDetail.getContractCost().getContract(); }
					 */
					for (ContractInvoiceDetail ciDetail : contractInvoiceDetails) {
						if (resource == null && ciDetail.getContractCost() != null) {
							resource = ciDetail.getContractCost().getContractresource();
						}

						if (contractTmp == null && ciDetail.getContractCost() != null) {
							contractTmp = ciDetail.getContractCost().getContract();
						}
					}
				}

				if (contractTmp == null)
					contractTmp = contract;

				contractInvoice
						.setInvoiceRef(contractInvoiceService.findInvoiceRef(resource, contractTmp, contractInvoice));
			}

			contractInvoice.setCounterpartyId((Company) CounterpartyValue.getValue());
			contractInvoice.setCounterpartyRef(CounterpartyRefValue.getValue());
			contractInvoice.setPercentage(new BigDecimal(percentageValue.getValue()));
			contractInvoice.setAmount(new BigDecimal(AmountValue.getValue()));
			contractInvoice.setCurrency((Item) CurrencyValue.getValue());
			contractInvoice.setCreateDate(InvoiceDateValue.getValue());

			contractInvoice.setDetail(detailValue.getValue());
			contractInvoice.setPaymentRole((Item) paymentRoleValue.getValue());
			
			contractInvoice.setPaymentDueDate(paymentDueDateValue.getValue());

			if (paymentModeValue.getValue() == null)
				contractInvoice.setPaymentMode(null);
			else
				contractInvoice.setPaymentMode((Item) paymentModeValue.getValue());

			Item invoiceStatus = new Item();
			invoiceStatus.setId(ItemConstants.ITEM_INVOICE_REQUEST);
			contractInvoice.setInvoiceStatusId(invoiceStatus);

			if (contractInvoiceDetails.get(0).getContractCost().getContract().getRoleId()
					.equals(ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getItem())) {
				contractInvoice.setSupplierInvoiceNumber(supplierInvoiceNumberValue.getValue());
			} else {
				contractInvoice.setSupplierInvoiceNumber(null);
			}

			contractInvoice = contractInvoiceService.save(contractInvoice);



			// .........

			// Detail集赋予contractInvoice
			for (ContractInvoiceDetail tmp : contractInvoiceDetails) {
				tmp.setContractInvoice(contractInvoice);
			}

			// 批量新增Details
			contractInvoiceDetailService.save(contractInvoiceDetails);

			checkOffsetDetailTable(contractInvoiceOffsetDetails);

			for (ContractInvoiceOffset offset : contractInvoiceOffsetDetails) {
				offset.setContractInvoice(contractInvoice);
			}
			contractInvoiceOffsetService.save(contractInvoiceOffsetDetails);

			List<Contract> contractList = new Vector<Contract>();

			for (ContractInvoiceDetail invoiceDetail : InvoiceDetailList) {
				Contract costContract = invoiceDetail.getContractCost().getContract();
				if (!contractList.contains(costContract)) {
					contractList.add(costContract);
				}
			}

			Set<ContractEventFile> fileList = new HashSet<>();
			fileList.addAll(blEventFileList);
			fileList.addAll(contractEventFileList);

			ContractShipmentEvent contractShipmentEventt = null;
			for (ContractEventFile contractEventFile : fileList) {
				contractEventFile.setEventLinkId(contractInvoice.getId());
				contractShipmentEventt = contractEventFile.getContractShipmentEvent();
				fileList.add(contractEventFile);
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
					contractShipmentEventService.save(contractShipmentEvent, fileList);
				} else {
					contractShipmentEventService.save(contractShipmentEventt, fileList);
				}
			}
			
			if (contractInvoiceDetails.size() > 0) {
				ContractInvoiceDetail contractInvoiceDetail = contractInvoiceDetails.get(0);
				ContractCost contractCost = contractInvoiceDetail.getContractCost();
				ProcessDefinition processDefintition;

				List<Task> taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "Invoice")
						.processVariableValueEquals("eventId", new Integer(contractInvoice.getId()).toString()).list();

				if (taskList.size() == 0) {
					String finalInvoiceConfirmFlowName = activityControlService
							.findByTeamIdAndProcessName(contract.getProfitCenter(), "ImportInvoiceConfirm");
					String exportInvoiceConfirmFlowName = activityControlService
							.findByTeamIdAndProcessName(contract.getProfitCenter(), "FinalInvoiceConfirm");
					String RGLInvoiceConfirmFlowName = activityControlService
							.findByTeamIdAndProcessName(contract.getProfitCenter(), "RGLInvoiceConfirm");

					if (!newInvoiceType.equals(ItemEnum.getInstance().INV_TYPE_ADJUSTMENT.getItem())
							&& !newInvoiceType.equals(ItemEnum.getInstance().INV_TYPE_FINAL.getItem())) {
						contractInvoice.setInvoiceStatusId(ItemEnum.getInstance().INV_STATUS_Approved.getItem());
						contractInvoice = contractInvoiceService.save(contractInvoice);
					} else if (checkCounterparty(contractInvoice.getCounterpartyId())) {
						if (contractInvoice.getInvoiceType()
								.equals(ItemEnum.getInstance().INV_TYPE_PROVISIONAL.getItem())) {
							invoiceStatus = new Item();
							invoiceStatus.setId(ItemConstants.ITEM_INVOICE_APPROVED);
							contractInvoice.setInvoiceStatusId(invoiceStatus);
							contractInvoice = contractInvoiceService.save(contractInvoice);
						} else {
							processDefintition = repositoryService.createProcessDefinitionQuery()
									.processDefinitionKey(RGLInvoiceConfirmFlowName).latestVersion().singleResult();
							Map<String, String> variables = new HashMap<String, String>();
							variables.put("costCenter", contractCost.getContract().getCostCenter().getCostCenterCode());
							variables.put("eventType", "Invoice");
							variables.put("eventAction", "Submit");
							variables.put("eventUser", getCurrentUser().getUserid());
							variables.put("contractOperator",
									contractCost.getContract().getOperationUserId().getUserid());
							variables.put("eventId", new Integer(contractInvoice.getId()).toString());

							ProcessInstance processInstance = formService
									.submitStartFormData(processDefintition.getId(), variables);
						}
					} else {
						invoiceStatus = new Item();
						invoiceStatus.setId(ItemConstants.ITEM_INVOICE_REQUEST);
						contractInvoice.setInvoiceStatusId(invoiceStatus);
						contractInvoice = contractInvoiceService.save(contractInvoice);

						if (contractInvoiceDetails.size() > 0) {

							if (role.getId() == ItemConstants.ITEM_ROLE_BUYER) {
								processDefintition = repositoryService.createProcessDefinitionQuery()
										.processDefinitionKey(finalInvoiceConfirmFlowName).latestVersion()
										.singleResult();
							} else {
								processDefintition = repositoryService.createProcessDefinitionQuery()
										.processDefinitionKey(exportInvoiceConfirmFlowName).latestVersion()
										.singleResult();
							}

							Map<String, String> variables = new HashMap<String, String>();
							variables.put("costCenter", contractCost.getContract().getCostCenter().getCostCenterCode());
							variables.put("eventType", "Invoice");
							variables.put("eventAction", "Submit");
							variables.put("eventUser", getCurrentUser().getUserid());
							variables.put("contractOperator",
									contractCost.getContract().getOperationUserId().getUserid());
							variables.put("eventId", new Integer(contractInvoice.getId()).toString());

							ProcessInstance processInstance = formService
									.submitStartFormData(processDefintition.getId(), variables);
						}
					}

				}

				for (Task task : taskList) {
					Map<String, String> processInsteanceVariables = new HashMap<>();
					processInsteanceVariables.put("RejectedAction", "ReSubmit");
					taskService.setVariables(task.getId(), processInsteanceVariables);
					taskService.setAssignee(task.getId(), getCurrentUser().getUserid());
					taskService.complete(task.getId());
				}

			}
			
			commitAfter();
		});

		cancel.addClickListener(e -> {
			List<Task> taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "Invoice")
					.processVariableValueEquals("eventId", new Integer(contractInvoice.getId()).toString()).list();
			for (Task task : taskList) {
				Map<String, String> processInsteanceVariables = new HashMap<>();
				processInsteanceVariables.put("RejectedAction", "Delete");
				taskService.setVariables(task.getId(), processInsteanceVariables);
				taskService.setAssignee(task.getId(), getCurrentUser().getUserid());
				taskService.complete(task.getId());
			}

			commitAfter();
		});

		createFileBtn.addClickListener(e -> {
			FileTemplate template = (FileTemplate) fileTemplateComboBox.getValue();
			if (template == null) {
				NotificationUtil.error("Plase select a file template to create a file");
				return;
			}

			// 获取模版文件名称
			String filename = template.getPath();

			// 模版
			CertOfAnalysis certOfAnalysis = null;
			CertOfOrigin certOfOrigin = null;
			CertOfWeight certOfWeight = null;

			if (filename.equals("Cert_Of_Analysis.xlsx")) {
				certOfAnalysis = context.getBean(CertOfAnalysis.class);
			} else if (filename.equals("Cert_Of_Origin.xlsx")) {
				certOfOrigin = context.getBean(CertOfOrigin.class);
			} else if (filename.equals("Cert_Of_Weight.xlsx")) {
				certOfWeight = context.getBean(CertOfWeight.class);
			} else {
				NotificationUtil.error("Template not found!");
				return;
			}

			List<BLResourceMapping> list = new ArrayList<>();
			for (ContractInvoiceDetail detail : InvoiceDetailList) {
				if (detail.getContractCost() == null)
					continue;

				ContractCost contractCost = detail.getContractCost();

				if (contractCost.getBl() == null && !StringUtils.isTrimEmpty(contractCost.getQuantityPeriodName())) {
					String[] str_blRef = contractCost.getQuantityPeriodName().split("\\|");
					if (str_blRef.length > 0) {
						Ladingbill bl = blService.findByResourceAndBlRef(contractCost.getContractresource(),
								str_blRef[0]);
						contractCost.setBl(bl);
					}
				}

				if (contractCost.getBl() != null && contractCost.getContractresource() != null) {
					BLResourceMapping map = new BLResourceMapping();

					map.setBl(contractCost.getBl());
					map.setContractResource(contractCost.getContractresource());

					list.add(map);
				}
			}

			if (ObjectUtils.isEmpty(list)) {
				NotificationUtil.error("The Invoice has not any one bill of lading.");
				return;
			}

			// 设置船信息
			Item eventType = ItemEnum.getInstance().CONTRACT_EVENT_NOMINATION.getItem();

			StreamSourceAsExcelTemplate excelTemplate = context.getBean(StreamSourceAsExcelTemplate.class);

			Set<Integer> resourceSet = new HashSet<>();
			for (BLResourceMapping blResourceMapping : list) {
				Ship ship = null;

				Contractresource contractresource = blResourceMapping.getContractResource();
				if (!resourceSet.contains(contractresource.getId())) {
					List<ContractShipmentEvent> events = contractShipmentEventService
							.findByContractresourceAndEventId(contractresource, eventType);

					for (ContractShipmentEvent event : events) {
						if (event.getVessel() != null) {
							ship = event.getVessel();
							break;
						}
					}
				}

				Map<String, Object> map = new HashMap<String, Object>();

				if (filename.equals("Cert_Of_Analysis.xlsx")) {
					map = certOfAnalysis.getConfig(blResourceMapping.getBl(), contractresource, ship);
				} else if (filename.equals("Cert_Of_Origin.xlsx")) {
					map = certOfOrigin.getConfig(blResourceMapping.getBl(), contractresource, ship);
				} else if (filename.equals("Cert_Of_Weight.xlsx")) {
					map = certOfWeight.getConfig(blResourceMapping.getBl(), contractresource, ship);
				}

				// 根据合同数据以及模板文件，进行初始化
				String name = template.getName();
				String waterRemark = WaterRemarkContract.OrginalWaterRemark;
				if (name != null && name.startsWith(WaterRemarkContract.CopyWaterRemark))
					waterRemark = WaterRemarkContract.CopyWaterRemark;

				excelTemplate.initData(map, filename, waterRemark);

				// 生成处理后的数据
				ByteArrayInputStream inputStream = (ByteArrayInputStream) excelTemplate.getStream();
				// 生成新文件名，保存到FTP中的文件名
				String newFilename = UUID.randomUUID().toString() + "." + FileUtil.getExtensionName(filename);
				// FTP文件处理器
				try {
					ftpService.storeFile("EventFile", newFilename, inputStream);
					ContractEventFile contractEventFile = new ContractEventFile();
					contractEventFile.setFileName(
							"BL_" + blResourceMapping.getBl().getBlRef() + "_" + waterRemark + "_" + filename);
					contractEventFile.setFileLocation(newFilename);
					contractEventFile.setFileDescription("模版生成" + waterRemark + "版本文件" + filename);
					contractEventFile.setEventLinkType("Invoice");
					contractEventFile.setUpLoadUser(getCurrentUser());
					contractEventFile.setUploadTime(new Date());
					blEventFileList.add(contractEventFile);
					blEventFileContainer.removeAllItems();
					blEventFileContainer.addAll(blEventFileList);
				} catch (Exception e1) {
					NotificationUtil.error(e1.getMessage());
				}
				
			}
		});
	}

	private VerticalLayout buildMainInfo() {
		VerticalLayout leftlayout = new VerticalLayout();

		Label name = new Label("Invoice Info");
		leftlayout.addComponent(name);

		GridLayout mainInfo = new GridLayout(6, 5);
		leftlayout.addComponent(mainInfo);
		mainInfo.setSpacing(true);

		mainInfo.addStyleName("erp-form");
		mainInfo.setWidth("100%");

		Label InvoiceRef = new Label(StringConstants.Invoice_Ref);
		InvoiceRefValue = new TextField();
		InvoiceRefValue.setEnabled(false);

		Label CounterParty = new Label(StringConstants.COUNTER_PARTY);
		CounterpartyValue = new ErpComboBox();
		List<Company> CounterpartyValueList = companyService.findActiveExcludeChinese();
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		CounterpartyValue.setContainerDataSource(CounterpartyValueContainer);;

		Label CounterpartyRef = new Label(StringConstants.Counterparty_Ref);
		CounterpartyRefValue = new TextField();
		CounterpartyRefValue.addValidator(
				new StringLengthValidator("The Counterparty Ref must be 0-100 characters.", 0, 100, true));

		CounterpartyRefValue.addValueChangeListener(e -> {
			try {
				CounterpartyRefValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				CounterpartyRefValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label InvoiceType = new Label(StringConstants.Invoice_Type);
		InvoiceTypeValue = new ComboBox();
		InvoiceTypeValue.setRequired(true);
		InvoiceTypeValue.setRequiredError("The Invoice Type can not be null.");
		ItemGroup InvoiceTypeValueGroup = new ItemGroup();
		InvoiceTypeValueGroup.setId(ItemConstants.GROUP_INVOICE_TYPE);
		List<Item> InvoiceTypeValueList = itemService.findByItemGroup(InvoiceTypeValueGroup);
		BeanItemContainer<Item> InvoiceTypeValueContainer = new BeanItemContainer<Item>(Item.class);
		InvoiceTypeValueContainer.addAll(InvoiceTypeValueList);
		InvoiceTypeValue.setContainerDataSource(InvoiceTypeValueContainer);
		InvoiceTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		InvoiceTypeValue.setItemCaptionPropertyId("name");
		// InvoiceTypeValue.isNullSelectionAllowed();
		InvoiceTypeValue.setNullSelectionItemId("");

		InvoiceTypeValue.addValueChangeListener(e -> {
			rightlayout.setVisible(false);

			try {
				InvoiceTypeValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);

				if (InvoiceDetailList.size() > 0) {
					for (ContractInvoiceDetail detail : InvoiceDetailList) {
						if (detail.getContractCost() == null)
							continue;

						if (detail.getContractCost().getContract() == null)
							continue;

						Contract contract = detail.getContractCost().getContract();

						if (contract.getRoleId() == null || contract.getRoleId().getId()
								.intValue() != ItemEnum.getInstance().CONTRACT_ROLE_SELLER.getId()) {
							return;
						}
					}

					Item type = (Item) InvoiceTypeValue.getValue();

					if (type.getId().intValue() == ItemEnum.getInstance().INV_TYPE_PROVISIONAL.getId()) {
						rightlayout.setVisible(true);
					}
				}
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				InvoiceTypeValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label Amount = new Label(StringConstants.AMOUNT);
		AmountValue = new TextField();
		AmountValue.setEnabled(false);
		AmountValue.addValidator(new RegexpValidator("^(\\-?)\\d{1,10}(.\\d{0,2})?$",
				"The Amount is a BigDecimal and has 1-2 decimal places."));

		AmountValue.addValueChangeListener(e -> {
			try {
				AmountValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				AmountValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label Currency = new Label(StringConstants.Currency);
		CurrencyValue = new ComboBox();
		ItemGroup currencyValueGroup = new ItemGroup();
		currencyValueGroup.setId(ItemConstants.GROUP_CURRENCY_TYPE);
		List<Item> currencyValueList = itemService.findByItemGroup(currencyValueGroup);
		BeanItemContainer<Item> currencyValueContainer = new BeanItemContainer<Item>(Item.class);
		currencyValueContainer.addAll(currencyValueList);
		CurrencyValue.setContainerDataSource(currencyValueContainer);
		CurrencyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		CurrencyValue.setEnabled(false);
		CurrencyValue.setItemCaptionPropertyId("name");

		Label Status = new Label(StringConstants.STATUS);
		StatusValue = new Label();

		Label InvoiceDate = new Label(StringConstants.INVOICE_DATE);
		InvoiceDateValue = new DateField();
		InvoiceDateValue.setDateFormat("yyyy-MM-dd");
		InvoiceDateValue.setValue(new Date());

		Label LCNo = new Label(StringConstants.LC_No);
		LCValue = new ComboBox();
		lcContainer = new BeanItemContainer<Letterofcredit>(Letterofcredit.class);
		LCValue.setContainerDataSource(lcContainer);
		LCValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		LCValue.setItemCaptionPropertyId("lcReference");
		LCValue.setNullSelectionItemId("");

		Label detail = new Label(StringConstants.Detail);
		detailValue = new TextField();
		detailValue.addValidator(new StringLengthValidator("The Detail must be 0-255 characters.", 0, 255, true));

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

		Label percentageLabel = new Label(StringConstants.Percentage);
		percentageValue = new TextField();
		percentageValue.setRequired(true);
		percentageValue.addValidator(new RegexpValidator("^([1-9][0-9]?|0)(.\\d{0,1})?$|100(.0*)?$",
				"The Percentage Value is a positive BigDecimal and has 0-1 decimal places, and is less than 100."));
		percentageValue.setRequiredError("The Percentage can be null.");
		percentageValue.addValueChangeListener((e) -> {
			calculateAmount();
		});

		Label paymentRole = new Label(StringConstants.Payment_Role);
		paymentRoleValue = new ComboBox();
		paymentRoleValue.setEnabled(false);
		ItemGroup Group = new ItemGroup();
		Group.setId(ItemConstants.GROUP_PAYMENT_ROLE);
		List<Item> paymentRoleList = itemService.findByItemGroup(Group);
		BeanItemContainer<Item> paymentRoleContainer = new BeanItemContainer<Item>(Item.class);
		paymentRoleContainer.addAll(paymentRoleList);
		paymentRoleValue.setContainerDataSource(paymentRoleContainer);
		paymentRoleValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		paymentRoleValue.setItemCaptionPropertyId("name");
		paymentRoleValue.setNullSelectionItemId("");

		// supplier_invoice_number
		supplierInvoiceNumberLabel = new Label(StringConstants.SUPPLIER_INVOICE_NUMBER);
		supplierInvoiceNumberLabel.setVisible(false);
		supplierInvoiceNumberValue = new TextField();
		supplierInvoiceNumberValue.setVisible(false);
		supplierInvoiceNumberValue.setRequired(true);
		supplierInvoiceNumberValue.setRequiredError("The Supplier Invoice Number can be null for import resource.");

		Label paymentDueDate = new Label(StringConstants.PAYMENT_DUE_DATE);
		paymentDueDateValue = new DateField();
		paymentDueDateValue.setDateFormat("yyyy-MM-dd");
//		paymentDueDateValue.setValue(new Date());
		
		Label paymentMode = new Label(StringConstants.PAYMENT_MODE);
		ItemGroup exportPaymentTypeGroup = new ItemGroup();
		exportPaymentTypeGroup.setId(ItemConstants.Export_Payment_Type);
		List<Item> paymentModeList = itemService.findByItemGroup(exportPaymentTypeGroup);
		BeanItemContainer<Item> paymentModeContainer = new BeanItemContainer<Item>(Item.class);
		paymentModeContainer.addAll(paymentModeList);
		paymentModeValue = new ComboBox();
		paymentModeValue.setContainerDataSource(paymentModeContainer);
		paymentModeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		paymentModeValue.setItemCaptionPropertyId("name");
		paymentModeValue.setNullSelectionItemId("");
		paymentModeValue.setRequired(true);
		paymentModeValue.setRequiredError("The Payment Mode can be null");

		mainInfo.addComponent(InvoiceRef, 0, 0);
		mainInfo.addComponent(InvoiceRefValue, 1, 0);
		mainInfo.addComponent(CounterParty, 2, 0);
		mainInfo.addComponent(CounterpartyValue, 3, 0);
		mainInfo.addComponent(CounterpartyRef, 4, 0);
		mainInfo.addComponent(CounterpartyRefValue, 5, 0);

		mainInfo.addComponent(InvoiceType, 0, 1);
		mainInfo.addComponent(InvoiceTypeValue, 1, 1);
		mainInfo.addComponent(Amount, 2, 1);
		mainInfo.addComponent(AmountValue, 3, 1);
		mainInfo.addComponent(Currency, 4, 1);
		mainInfo.addComponent(CurrencyValue, 5, 1);

		mainInfo.addComponent(Status, 0, 2);
		mainInfo.addComponent(StatusValue, 1, 2);
		mainInfo.addComponent(InvoiceDate, 2, 2);
		mainInfo.addComponent(InvoiceDateValue, 3, 2);
		mainInfo.addComponent(LCNo, 4, 2);
		mainInfo.addComponent(LCValue, 5, 2);

		mainInfo.addComponent(detail, 0, 3);
		mainInfo.addComponent(detailValue, 1, 3);
		mainInfo.addComponent(percentageLabel, 2, 3);
		mainInfo.addComponent(percentageValue, 3, 3);
		mainInfo.addComponent(paymentRole, 4, 3);
		mainInfo.addComponent(paymentRoleValue, 5, 3);

		mainInfo.addComponent(supplierInvoiceNumberLabel, 0, 4);
		mainInfo.addComponent(supplierInvoiceNumberValue, 1, 4);
		
		mainInfo.addComponent(paymentMode, 2, 4);
		mainInfo.addComponent(paymentModeValue, 3, 4);
		mainInfo.addComponent(paymentDueDate, 4, 4);
		mainInfo.addComponent(paymentDueDateValue, 5, 4);

		return leftlayout;
	}

	private VerticalLayout buildRightlayout() {
		VerticalLayout rightlayout = new VerticalLayout();
		rightlayout.setWidth("100%");

		Label name = new Label(StringConstants.Attachment_upload);

		// 自动生成模版文件到附件中
		HorizontalLayout fileTemplateLayout = new HorizontalLayout();
		fileTemplateLayout.setWidth("100%");

		// 选择文件模版
		BeanItemContainer<FileTemplate> fileTemplateContainer = new BeanItemContainer<>(FileTemplate.class);

		// 初始化合同模版
		List<FileTemplate> templateList = new ArrayList<>();

		List<FileTemplate> fileTemplateList = fileTemplateService.findAll();
		for (FileTemplate template : fileTemplateList) {
			if (template.getPath().startsWith("Cert")) {
				FileTemplate orginal = new FileTemplate();
				templateList.add(orginal);

				orginal.setId(template.getId());
				orginal.setName(WaterRemarkContract.OrginalWaterRemark + " " + template.getName());
				orginal.setPath(template.getPath());

				FileTemplate copy = new FileTemplate();
				templateList.add(copy);

				copy.setId(template.getId() + 10000);
				copy.setName(WaterRemarkContract.CopyWaterRemark + " " + template.getName());
				copy.setPath(template.getPath());
			}
		}

		fileTemplateContainer.addAll(templateList);

		fileTemplateComboBox = new ComboBox();
		fileTemplateLayout.addComponent(fileTemplateComboBox);

		fileTemplateComboBox.setContainerDataSource(fileTemplateContainer);
		fileTemplateComboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		fileTemplateComboBox.setItemCaptionPropertyId("name");

		// 生成模版文件
		createFileBtn = new Button(StringConstants.Generate_Template_File);
		createFileBtn.addStyleName("erp-btn erp-primary");
		fileTemplateLayout.addComponent(createFileBtn);

		/**
		 * 文件表格展示
		 */
		Table table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setPageLength(5);
		table.setWidth("100%");

		blEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		table.setContainerDataSource(blEventFileContainer);

		table.setColumnHeader("fileName", StringConstants.FILE_NAME);
		table.setColumnHeader("fileDescription", StringConstants.File_Description);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.setWidth("100%");
		// 附件 描述
		table.addGeneratedColumn("fileDescription", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;

				TextField descriptiontxt = new TextField();

				descriptiontxt.setValue(contractEventFile.getFileDescription());

				descriptiontxt.addValueChangeListener(e -> {
					contractEventFile.setFileDescription(descriptiontxt.getValue());

				});
				return descriptiontxt;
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
					deleteFile(contractEventFile, blEventFileList, blEventFileContainer, table);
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

		table.setVisibleColumns("fileName", "fileDescription", "action");

		rightlayout.addComponents(name, upload, fileTemplateLayout, table);

		return rightlayout;
	}

	private Table buildAddCostTable() {
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setColumnHeader("contractRef", StringConstants.CONTRACT_REFERENCE);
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
		table.setColumnHeader("action", StringConstants.ACTION);

		table.addContainerProperty("contractRef", Label.class, null);
		table.addContainerProperty("resrouceRef", Label.class, null);
		table.addContainerProperty("costId", Label.class, null);
		table.addContainerProperty("costType", Label.class, null);
		table.addContainerProperty("counterParty", Label.class, null);
		table.addContainerProperty("costDetail", Label.class, null);
		table.addContainerProperty("balAmount", Label.class, null);
		table.addContainerProperty("paymentRole", Label.class, null);
		table.addContainerProperty("amount", Label.class, null);
		table.addContainerProperty("payAmount", TextField.class, null);
		table.addContainerProperty("currency", Label.class, null);
		table.addContainerProperty("action", Button.class, null);

		table.setVisibleColumns("contractRef", "resrouceRef", "costId", "costType", "counterParty", "costDetail",
				"paymentRole", "amount", "balAmount", "payAmount", "currency", "action");
		table.setFooterVisible(true);
		table.setColumnFooter("contractRef", "Summary");
		table.setWidth("100%");

		return table;
	}

	private Table buildLinkInvoiceTable() {
		linkInvoiceTable = new Table();
		linkInvoiceTable.addStyleName("erp-table erp-table-striped");
		linkInvoiceTable.setWidth("100%");

		linkInvoiceTable.setColumnHeader("invoiceRef", StringConstants.Invoice_Ref);
		linkInvoiceTable.setColumnHeader("counterParty", StringConstants.COUNTER_PARTY);
		linkInvoiceTable.setColumnHeader("paymentRole", StringConstants.Payment_Role);
		linkInvoiceTable.setColumnHeader("status", StringConstants.STATUS);
		linkInvoiceTable.setColumnHeader("amount", StringConstants.AMOUNT);
		linkInvoiceTable.setColumnHeader("offsetAmount", StringConstants.Offset_Amount);
		linkInvoiceTable.setColumnHeader("currency", StringConstants.Currency);
		linkInvoiceTable.setColumnHeader("detail", StringConstants.Detail);
		linkInvoiceTable.setColumnHeader("remove", StringConstants.Remove);

		linkInvoiceTable.addContainerProperty("invoiceRef", Label.class, null);
		linkInvoiceTable.addContainerProperty("counterParty", Label.class, null);
		linkInvoiceTable.addContainerProperty("paymentRole", Label.class, null);
		linkInvoiceTable.addContainerProperty("status", Label.class, null);
		linkInvoiceTable.addContainerProperty("amount", Label.class, null);
		linkInvoiceTable.addContainerProperty("offsetAmount", TextField.class, null);
		linkInvoiceTable.addContainerProperty("currency", Label.class, null);
		linkInvoiceTable.addContainerProperty("detail", Label.class, null);
		linkInvoiceTable.addContainerProperty("remove", Button.class, null);

		linkInvoiceTable.setVisibleColumns("invoiceRef", "counterParty", "paymentRole", "status", "amount",
				"offsetAmount", "currency", "detail", "remove");
		return linkInvoiceTable;
	}

	private String checkDetailTable(List<ContractInvoiceDetail> contractInvoiceDetails) {
		int count = 0;
		String companyName_cd = "";

		for (Iterator<?> ids = table.getItemIds().iterator(); ids.hasNext();) {
			int iid = (Integer) ids.next();
			com.vaadin.v7.data.Item item = table.getItem(iid);

			Label label = (Label) (item.getItemProperty("counterParty").getValue());

			if (count == 0) {
				companyName_cd = label.getValue();
			} else {
				String tmp = label.getValue();

				if (!StringUtils.equals(companyName_cd, tmp)) {
					count += 1;
					return "Cost Detail: Please select the same Company, error in line " + count + ".";
				}
			}

			TextField payAmount = (TextField) (item.getItemProperty("payAmount").getValue());
			try {
				payAmount.validate();
			} catch (InvalidValueException e2) {
				payAmount.setValidationVisible(true);

				return e2.getMessage();
			}

			Label contractCostid = (Label) (item.getItemProperty("costId").getValue());
			ContractCost contractCost = contractCostService.findById(new Integer(contractCostid.getValue()).intValue());
			ContractInvoiceDetail InvoiceDetail = contractInvoiceDetailService
					.findByContractCostAndContractInvoice(contractCost, contractInvoice);
			if (InvoiceDetail != null) {
				InvoiceDetail.setCurrency(contractCost.getCurrency());
				InvoiceDetail.setAmount(new BigDecimal(payAmount.getValue()));
			} else {
				InvoiceDetail = new ContractInvoiceDetail();
				InvoiceDetail.setAmount(new BigDecimal(payAmount.getValue()));
				InvoiceDetail.setContractCost(contractCost);
				InvoiceDetail.setContractInvoice(contractInvoice);
				InvoiceDetail.setCurrency(contractCost.getCurrency());
			}

			contractInvoiceDetails.add(InvoiceDetail);
			count++;
		}

		count = 0;
		String companyName_oi = "";

		for (ContractInvoiceOffset offset : InvoiceOffsetList) {
			Company counterParty = offset.getLinkContractInvoice() == null ? null
					: offset.getLinkContractInvoice().getCounterpartyId();

			if (count == 0) {
				if (counterParty != null)
					companyName_oi = counterParty.getCompanyCode();
			} else {
				String tmp = "";
				if (counterParty != null)
					tmp = counterParty.getCompanyCode();

				if (!StringUtils.equals(companyName_oi, tmp)) {
					count += 1;
					return "Offset Invoice: Please select the same Company, error in line " + count + ".";
				}
			}

			count++;
		}

		if (!StringUtils.isTrimEmpty(companyName_cd) || !StringUtils.isTrimEmpty(companyName_oi)) {
			String Counterparty = "";
			if (CounterpartyValue.getValue() != null)
				Counterparty = ((Company) CounterpartyValue.getValue()).getCompanyCode();
			if (!StringUtils.isTrimEmpty(companyName_cd) && !StringUtils.equals(Counterparty, companyName_cd)) {
				return "The invoice Counterparty and Cost Detail selected Company are inconsistent.";
			}

			if (!StringUtils.isTrimEmpty(companyName_oi) && !StringUtils.equals(Counterparty, companyName_oi)) {
				return "The invoice Counterparty and Offset Invoice selected Company are inconsistent.";
			}
		}

		return "";
	}

	private void checkOffsetDetailTable(List<ContractInvoiceOffset> contractInvoiceOffsets) {

		for (Iterator<?> ids = linkInvoiceTable.getItemIds().iterator(); ids.hasNext();) {
			int iid = (Integer) ids.next();
			com.vaadin.v7.data.Item item = linkInvoiceTable.getItem(iid);
			TextField offsetAmount = (TextField) (item.getItemProperty("offsetAmount").getValue());
			Label invoiceRef = (Label) (item.getItemProperty("invoiceRef").getValue());
			ContractInvoice linkInvoice = contractInvoiceService.findByInvoiceRefAndStatus(invoiceRef.getValue(),
					ItemEnum.getInstance().INV_STATUS_Approved.getId(),
					ItemEnum.getInstance().INV_STATUS_Completed.getId());
			if (contractInvoice.getId() != null) {
				ContractInvoiceOffset InvoiceDetail = contractInvoiceOffsetService
						.findByContractInvoiceAndLinkContractInvoice(contractInvoice, linkInvoice);
				if (InvoiceDetail != null) {
					InvoiceDetail.setAmount(new BigDecimal(offsetAmount.getValue()));
					contractInvoiceOffsets.add(InvoiceDetail);
				} else {
					ContractInvoiceOffset newInvoiceDetail = new ContractInvoiceOffset();
					newInvoiceDetail.setLinkContractInvoice(linkInvoice);
					newInvoiceDetail.setAmount(new BigDecimal(offsetAmount.getValue()));
					contractInvoiceOffsets.add(newInvoiceDetail);
				}
			} else {
				ContractInvoiceOffset newInvoiceDetail = new ContractInvoiceOffset();
				newInvoiceDetail.setLinkContractInvoice(linkInvoice);
				newInvoiceDetail.setAmount(new BigDecimal(offsetAmount.getValue()));
				contractInvoiceOffsets.add(newInvoiceDetail);
			}
		}
	}

	public void initNewEvent(Contract contract) {
		percentageValue.setValue("100");
		contractInvoice = new ContractInvoice();
		InvoiceDetailList = new Vector<ContractInvoiceDetail>();
		InvoiceOffsetList = new ArrayList<>();
		table.setPageLength(table.getItemIds().size());
		linkInvoiceTable.setPageLength(linkInvoiceTable.size());
		resubmit.setVisible(false);
		cancel.setVisible(false);
		j = 1;
		
		InvoiceDateValue.setData(new Date());
		paymentDueDateValue.setData(new Date());
	}

	private void inputControlByContract() {
		Contract contract = null;
		for (ContractInvoiceDetail invoiceDetail : InvoiceDetailList) {
			if (invoiceDetail.getContractCost() != null) {
				contract = invoiceDetail.getContractCost().getContract();
				break;
			}
		}
		if (contract != null && contract.getRoleId().equals(ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getItem())) {
			supplierInvoiceNumberValue.setVisible(true);
			supplierInvoiceNumberLabel.setVisible(true);
		} else {
			supplierInvoiceNumberValue.setVisible(false);
			supplierInvoiceNumberLabel.setVisible(false);
		}
	}

	public void initNewEventByCost(ContractCost contractCost) {
		contractInvoice = new ContractInvoice();
		InvoiceDetailList = new Vector<ContractInvoiceDetail>();
		InvoiceOffsetList = new ArrayList<>();
		table.setPageLength(table.getItemIds().size());
		linkInvoiceTable.setPageLength(linkInvoiceTable.size());
		resubmit.setVisible(false);
		cancel.setVisible(false);
		j = 1;

		Item invoiceType = ItemEnum.getInstance().INV_TYPE_COMMERCIAL_INVOICE.getItem();
		InvoiceTypeValue.setValue(invoiceType);

		if (contractCost != null) {
			List<ContractInvoiceDetail> newInvoiceDetailList = new Vector<ContractInvoiceDetail>();

			ContractInvoiceDetail InvoiceDetail = new ContractInvoiceDetail();
			newInvoiceDetailList.add(InvoiceDetail);

			InvoiceDetail.setContractCost(contractCost);
			InvoiceDetail.setCurrency(contractCost.getCurrency());

			initEditInvoiceData(newInvoiceDetailList);
		}
	}

	// 初始化
	// bianji
	public void initEditData(ContractInvoice contractInvoice) {
		isInitData = true;
		DecimalFormat decimalFormat = new DecimalFormat("######0.00");// 格式化设置
		this.contractInvoice = contractInvoice;

		InvoiceDetailList = contractInvoiceDetailService.findByContractInvoice(contractInvoice);
		InvoiceOffsetList = contractInvoiceOffsetService.findByContractInvoice(contractInvoice);

		k = 1;

		for (ContractInvoiceOffset InvoiceOffset : InvoiceOffsetList) {
			ContractInvoice linkInvoice = InvoiceOffset.getLinkContractInvoice();
			Label InvoiceRef = new Label(linkInvoice.getInvoiceRef());
			Label CounterParty = new Label(
					linkInvoice.getCounterpartyId() == null ? "" : linkInvoice.getCounterpartyId().getCompanyCode());
			Label paymentRole = new Label(
					linkInvoice.getPaymentRole() == null ? "" : linkInvoice.getPaymentRole().getName());
			Label Status = new Label(
					linkInvoice.getInvoiceStatusId() == null ? "" : linkInvoice.getInvoiceStatusId().getName());
			Label Amount = new Label(
					linkInvoice.getAmount() == null ? "" : decimalFormat.format(linkInvoice.getAmount()));
			Label Currency = new Label(linkInvoice.getCurrency() == null ? "" : linkInvoice.getCurrency().getName());
			Label Detail = new Label(linkInvoice.getDetail());
			TextField offsetAmount = new TextField();
			offsetAmount.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$",
					"The Pay Amount Value is a BigDecimal and has 1-2 decimal places."));
			if (InvoiceOffset.getAmount() != null) {
				offsetAmount.setValue(decimalFormat.format(InvoiceOffset.getAmount()));
			} else {
				BigDecimal balance = linkInvoice.getAmount() == null ? new BigDecimal("0") : linkInvoice.getAmount();
				offsetAmount.setValue(decimalFormat.format(balance));
			}

			offsetAmount.addValueChangeListener(e -> {
				try {
					offsetAmount.validate();
					save.setEnabled(true);
					submit.setEnabled(true);
				} catch (InvalidValueException e2) {
					offsetAmount.setValidationVisible(true);
					save.setEnabled(false);
					submit.setEnabled(false);
				}
				calculateAmount();
			});
			// 关联发票的删除
			ConfirmButton remove = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
			remove.addClickListener(new offsetRowDeleteListener(new Integer(k)));

			Object[] linesTypical = new Object[9];
			linesTypical[0] = InvoiceRef;
			linesTypical[1] = CounterParty;
			linesTypical[2] = paymentRole;
			linesTypical[3] = Status;
			linesTypical[4] = Amount;
			linesTypical[5] = offsetAmount;
			linesTypical[6] = Currency;
			linesTypical[7] = Detail;
			linesTypical[8] = remove;

			linkInvoiceTable.addItem(linesTypical, new Integer(k));
			k++;
		}

		linkInvoiceTable.setPageLength(linkInvoiceTable.getItemIds().size());

		Contract contractBuy = null;

		lcContainer.removeAllItems();
		List<Letterofcredit> lcList = new ArrayList<Letterofcredit>();

		j = 1;
		Contract lcContract = new Contract();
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

			List<Letterofcredit> list = lcResourceService.findLCByResource(contractCost.getContractresource());
			lcList.addAll(list);

			lcContract = contractCost.getContract();
			Label contractRef = new Label();
			if (contractCost.getContract() != null)
				contractRef.setValue(contractCost.getContract().getContractId());

			Label resourceRef = new Label();
			if (contractCost.getContractresource() != null) {
				resourceRef.setValue(contractCost.getContractresource().getResourceRef());
			}

			Label costType = new Label();
			if (contractCost.getCostType() != null)
				costType.setValue(contractCost.getCostType().getName());

			Label paymentRole = new Label();
			if (contractCost.getPaymentRole() != null) {
				paymentRole.setValue(contractCost.getPaymentRole().getName());
			}

			Label costDetail = new Label(contractCost.getDetail());

			Label counterParty = new Label();
			if (contractCost.getCompany() != null)
				counterParty.setValue(contractCost.getCompany().getCompanyCode());

			BigDecimal amountValue = contractCost.getAmount() == null ? new BigDecimal("0") : contractCost.getAmount();
			Label amount = new Label(decimalFormat.format(amountValue));

			BigDecimal bal = contractCost.getAmount()
					.subtract(contractInvoiceDetailService.findTotalInvoiceAmountByContractCost(contractCost));
			Label balAmount = new Label(decimalFormat.format(bal));

			Label currency = new Label();
			if (contractCost.getCurrency() != null)
				currency.setValue(contractCost.getCurrency().getName());

			// ZCX Table中payment Role值改变
			TextField payAmount = new TextField();
			BigDecimal payAmountValue = invoiceDetail.getAmount() == null ? bal : invoiceDetail.getAmount();
			payAmount.setValue(decimalFormat.format(payAmountValue));
			invoiceDetail.setAmount(payAmountValue);
			payAmount.setRequired(true);
			payAmount.setRequiredError("The Pay Amount can not be null.");
			payAmount.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,2})?$",
					"The Pay Amount Value is a positive BigDecimal and has 1-2 decimal places."));

			TextField flag = new TextField();

			payAmount.addValueChangeListener(e -> {
				BigDecimal payAmountTmp = new BigDecimal("0");
				// 将值取出放入invoiceDetail对象中
				invoiceDetail.setAmount(payAmountValue);

				// 调用结算
				calculateAmount();

				try {
					payAmount.validate();

					payAmountTmp = new BigDecimal(payAmount.getValue());
					if (payAmountTmp.compareTo(bal) > 0) {
						NotificationUtil.show("Pay Amount can not exceed Bal. Amount.");
						payAmount.setValidationVisible(true);
						save.setEnabled(false);
						submit.setEnabled(false);
						return;
					}

					invoiceDetail.setAmount(payAmountTmp);

					// 调用结算
					calculateAmount();

					if (flag.isReadOnly()) {
						flag.setReadOnly(false);
					} else {
						flag.setReadOnly(true);
					}

					save.setEnabled(true);
					submit.setEnabled(true);
				} catch (InvalidValueException e2) {
					NotificationUtil.show(e2.getMessage());
					payAmount.setValidationVisible(true);
					save.setEnabled(false);
					submit.setEnabled(false);
				}
			});

			Label costId = new Label(contractCost.getId().toString());

			ConfirmButton remove = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
			remove.addClickListener(new RowDeleteListener(new Integer(j)));
			/* 222 */
			Object[] linesTypical = new Object[12];
			linesTypical[0] = contractRef;
			linesTypical[1] = resourceRef;
			linesTypical[2] = costId;
			linesTypical[3] = costType;
			linesTypical[4] = counterParty;
			linesTypical[5] = costDetail;
			linesTypical[6] = paymentRole;
			linesTypical[7] = amount;
			linesTypical[8] = balAmount;
			linesTypical[9] = payAmount;
			linesTypical[10] = currency;
			linesTypical[11] = remove;

			table.addItem(linesTypical, new Integer(j));
			j++;
		}
		table.setPageLength(table.getItemIds().size());
		calculateAmount();
		if (contractBuy == null && InvoiceDetailList.size() > 0 && contractInvoice.getInvoiceType() != null
				&& contractInvoice.getInvoiceType().getId().intValue() == ItemEnum.getInstance().INV_TYPE_PROVISIONAL
						.getId()) {
			rightlayout.setVisible(true);
		}

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		// DecimalFormat df = new DecimalFormat("###,###,##0.00");

		// AmountValue.setValue(df.format(amount));
		InvoiceRefValue.setValue(contractInvoice.getInvoiceRef());
		// CounterpartyValue.setValue(contractInvoice.getCounterpartyId());
		if (contractInvoice.getCounterpartyRef() != null) {
			CounterpartyRefValue.setValue(contractInvoice.getCounterpartyRef());
		} else {
			CounterpartyRefValue.setValue("");
		}
		StatusValue.setValue(contractInvoice.getInvoiceStatusId().getName());
		InvoiceDateValue.setValue(contractInvoice.getCreateDate());
		CurrencyValue.setValue(contractInvoice.getCurrency());

		if (contractInvoice.getNoNeedFd() != null && contractInvoice.getNoNeedFd() == 1) {
			fdcheckbox.setValue(true);
		} else {
			fdcheckbox.setValue(false);
		}

		if (contractInvoice.getDetail() != null) {
			detailValue.setValue(contractInvoice.getDetail());
		}
		if (contractInvoice.getPaymentRole() != null) {
			paymentRoleValue.setValue(contractInvoice.getPaymentRole());
		}
		if (contractInvoice.getPaymentMode() != null) {
			paymentModeValue.setValue(contractInvoice.getPaymentMode());
		}
		if (contractInvoice.getCounterpartyId() != null) {
			setCounterParty();
		}
		if (contractInvoice.getPercentage() != null) {
			percentageValue.setValue(contractInvoice.getPercentage().toString());
		}
		if (contractInvoice.getSupplierInvoiceNumber() != null) {
			supplierInvoiceNumberValue.setValue(contractInvoice.getSupplierInvoiceNumber());
		}
		
		if (contractInvoice.getPaymentDueDate() != null) {
			paymentDueDateValue.setValue(contractInvoice.getPaymentDueDate());
		}

		calculateAmount();

		if (contractInvoice.getInvoiceType() != null)
			InvoiceTypeValue.setValue(contractInvoice.getInvoiceType());

		// initLC();

		lcContainer.addAll(lcList);

		LCValue.setValue(contractInvoice.getLc());

		blEventFileList.clear();
		contractEventFileList.clear();
		blEventFileContainer.removeAllItems();
		contractEventFileContainer.removeAllItems();

		List<ContractEventFile> files = contractEventFileService.findByEventLinkTypeAndEventLinkId("Invoice",
				contractInvoice.getId());

		List<ContractEventFile> list = new ArrayList<>();

		for (ContractEventFile file : files) {
			if (file.getFileName().startsWith("BL")) {
				blEventFileList.add(file);
				blEventFileContainer.addItem(file);
			} else {
				list.add(file);
			}
		}
		contractEventFileList.addAll(list);
		contractEventFileContainer.addAll(contractEventFileList);

		AmountValue.setValue(decimalFormat.format(contractInvoice.getAmount()));
		if (contractInvoice.getInvoiceStatusId().getId() == ItemConstants.ITEM_INVOICE_DRAFT) {
			save.setVisible(true);
			submit.setVisible(true);
			resubmit.setVisible(false);
			cancel.setVisible(false);
		} else if (contractInvoice.getInvoiceStatusId().getId() == ItemConstants.ITEM_INVOICE_REJECTED) {
			save.setVisible(false);
			submit.setVisible(false);
			resubmit.setVisible(true);
			cancel.setVisible(true);
		} else if (contractInvoice.getInvoiceStatusId().getId() == ItemConstants.ITEM_INVOICE_COMPLETED
				|| contractInvoice.getInvoiceStatusId().getId() == ItemConstants.ITEM_INVOICE_APPROVED
				|| contractInvoice.getInvoiceStatusId().getId() == ItemConstants.ITEM_INVOICE_REQUEST) {
			save.setVisible(true);
			save.setCaption("Save");
			submit.setVisible(false);
			resubmit.setVisible(false);
			cancel.setVisible(false);
			inputControlWithoutPaymentMode();
		} else {
			save.setVisible(false);
			submit.setVisible(false);
			resubmit.setVisible(false);
			cancel.setVisible(false);
		}

		inputControlByContract();
		isInitData = false;
	}

	// 提交后关闭
	public void commitAfter() {
		close();
		invoiceRefresh.refresh();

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

	public Contract getContract() {
		return contract;
	}

	public void setContract(Contract contract) {
		this.contract = contract;
	}

	class RowDeleteListener implements Button.ClickListener {
		Object rowId;

		public RowDeleteListener(Object rowId) {
			this.rowId = rowId;
		}

		public void buttonClick(ClickEvent event) {
			deleteCost(rowId);
		}
	}

	// 删除Cost
	public void deleteCost(Object rowId) {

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
			if (InvoiceDetailOld.getContractCost().getId().equals(new Integer(contractCostid.getValue()).intValue())) {
				InvoiceDetailList.remove(InvoiceDetailOld);
				calculateAmount();
				break;
			}
		}

		// AmountValue.setValue(totalAmount.toString());
		table.setPageLength(table.getItemIds().size());
		setCounterParty();

		initLC();

		if (InvoiceDetailList.size() == 0) {
			rightlayout.setVisible(false);
		}
		inputControlByContract();
	}

	public class offsetRowDeleteListener implements Button.ClickListener {
		Object rowId;

		public offsetRowDeleteListener(Object rowId) {
			this.rowId = rowId;
		}

		public void buttonClick(ClickEvent event) {
			deleteOffset(rowId);

		}
	}

	// Offset删除方法
	public void deleteOffset(Object rowId) {

		com.vaadin.v7.data.Item item = linkInvoiceTable.getItem(rowId);
		Label invoiceRef = (Label) (item.getItemProperty("invoiceRef").getValue());
		ContractInvoice linkInvoice = contractInvoiceService.findByInvoiceRefAndStatus(invoiceRef.getValue(),
				ItemEnum.getInstance().INV_STATUS_Approved.getId(),
				ItemEnum.getInstance().INV_STATUS_Completed.getId());
		if (contractInvoice.getId() != null) {
			ContractInvoiceOffset InvoiceDetail = contractInvoiceOffsetService
					.findByContractInvoiceAndLinkContractInvoice(contractInvoice, linkInvoice);
			if (InvoiceDetail != null) {
				contractInvoiceOffsetService.delete(InvoiceDetail);
			}

		}
		linkInvoiceTable.removeItem(rowId);
		for (ContractInvoiceOffset InvoiceDetailOld : InvoiceOffsetList) {
			if (InvoiceDetailOld.getLinkContractInvoice().getId().equals(linkInvoice.getId())) {
				InvoiceOffsetList.remove(InvoiceDetailOld);
				break;
			}
		}
		linkInvoiceTable.setPageLength(linkInvoiceTable.getItemIds().size());
		calculateAmount();
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	public void initEditInvoiceData(List<ContractInvoiceDetail> newInvoiceDetailList) {
		DecimalFormat df = new DecimalFormat("0.00");

		lcContainer.removeAllItems();
		List<Letterofcredit> lcList = new ArrayList<Letterofcredit>();

		Contract contractBuy = null;

		for (ContractInvoiceDetail invoiceDetail : newInvoiceDetailList) {
			ContractCost contractCost = invoiceDetail.getContractCost();
			if (contractCost == null)
				continue;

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

				List<Letterofcredit> list = lcResourceService.findLCByResource(contractresource);
				lcList.addAll(list);

				resourceRef = new Label(contractresource.getResourceRef());
			} else {
				resourceRef = new Label(contractCost.getContract().getContractId());
			}

			Label costType = new Label();
			if (contractCost.getCostType() != null)
				costType.setValue(contractCost.getCostType().getName());

			Label paymentRole = new Label();
			if (contractCost.getPaymentRole() != null) {
				paymentRole.setValue(contractCost.getPaymentRole().getName());
			}

			Label costDetail = new Label(contractCost.getDetail());

			Label counterParty = new Label();
			if (contractCost.getCompany() != null)
				counterParty.setValue(contractCost.getCompany().getCompanyCode());

			BigDecimal amountValue = contractCost.getAmount() == null ? new BigDecimal("0") : contractCost.getAmount();
			Label amount = new Label(df.format(amountValue));

			BigDecimal bal = contractCost.getAmount()
					.subtract(contractInvoiceDetailService.findTotalInvoiceAmountByContractCost(contractCost));
			Label balAmount = new Label(df.format(bal));

			Label currency = new Label();
			if (contractCost.getCurrency() != null)
				currency.setValue(contractCost.getCurrency().getName());

			CurrencyValue.setValue(contractCost.getCurrency());

			Label id = new Label(contractCost.getId().toString());

			TextField payAmount = new TextField();
			payAmount.setRequired(true);
			payAmount.setRequiredError("The Pay Amount can not be null.");
			payAmount.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,2})?$",
					"The Pay Amount Value is a positive BigDecimal and has 1-2 decimal places."));
			payAmount.setValue(df.format(bal));
			invoiceDetail.setAmount(bal);
			TextField flag = new TextField();

			payAmount.addValueChangeListener(e -> {
				BigDecimal payAmountValue = new BigDecimal("0");
				try {
					payAmount.validate();

					payAmountValue = new BigDecimal(payAmount.getValue());
					if (payAmountValue.compareTo(bal) > 0) {
						NotificationUtil.show("Pay Amount can not exceed Bal. Amount.");
						payAmount.setValidationVisible(true);
						save.setEnabled(false);
						submit.setEnabled(false);
						return;
					}

					invoiceDetail.setAmount(payAmountValue);

					// 调用结算
					calculateAmount();

					if (flag.isReadOnly()) {
						flag.setReadOnly(false);
					} else {
						flag.setReadOnly(true);
					}

					save.setEnabled(true);
					submit.setEnabled(true);
				} catch (InvalidValueException e2) {
					NotificationUtil.show(e2.getMessage());
					payAmount.setValidationVisible(true);
					save.setEnabled(false);
					submit.setEnabled(false);
				}
			});

			Label costId = new Label(contractCost.getId().toString());

			ConfirmButton remove = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
			Integer itemId = new Integer(j);
			remove.addClickListener(new RowDeleteListener(itemId));

			Object[] linesTypical = new Object[12];
			linesTypical[0] = contractRef;
			linesTypical[1] = resourceRef;
			linesTypical[2] = costId;
			linesTypical[3] = costType;
			linesTypical[4] = counterParty;
			linesTypical[5] = costDetail;
			linesTypical[6] = paymentRole;
			linesTypical[7] = amount;
			linesTypical[8] = balAmount;
			linesTypical[9] = payAmount;
			linesTypical[10] = currency;
			linesTypical[11] = remove;
			table.addItem(linesTypical, itemId);
			j++;

			this.InvoiceDetailList.add(invoiceDetail);
		}
		table.setPageLength(table.getItemIds().size());
		setCounterParty();
		// 调用结算
		calculateAmount();

		updateTypeByCost();
		
		// initLC();

		lcContainer.addAll(lcList);

		if (contractBuy == null && InvoiceDetailList.size() > 0 && InvoiceTypeValue.getValue() != null) {
			Item type = (Item) InvoiceTypeValue.getValue();

			if (type.getId().intValue() == ItemEnum.getInstance().INV_TYPE_PROVISIONAL.getId()) {
				rightlayout.setVisible(true);
			}
		}

		inputControlByContract();
	}

	// 关联发票数据
	@Override
	public void initLinkInvoiceData(List<ContractInvoiceOffset> offsetss) {
		DecimalFormat decimalFormat = new DecimalFormat("######0.00");// 格式化设置
		InvoiceOffsetList.addAll(offsetss);
		for (ContractInvoiceOffset InvoiceOffset : offsetss) {
			ContractInvoice linkInvoice = InvoiceOffset.getLinkContractInvoice();
			Label InvoiceRef = new Label(linkInvoice.getInvoiceRef());
			Label CounterParty = new Label(
					linkInvoice.getCounterpartyId() == null ? "" : linkInvoice.getCounterpartyId().getCompanyCode());
			Label paymentRole = new Label(
					linkInvoice.getPaymentRole() == null ? "" : linkInvoice.getPaymentRole().getName());
			Label Status = new Label(
					linkInvoice.getInvoiceStatusId() == null ? "" : linkInvoice.getInvoiceStatusId().getName());
			Label Amount = new Label(
					linkInvoice.getAmount() == null ? "" : decimalFormat.format(linkInvoice.getAmount()));
			Label Currency = new Label(linkInvoice.getCurrency() == null ? "" : linkInvoice.getCurrency().getName());
			Label Detail = new Label(linkInvoice.getDetail());
			TextField offsetAmount = new TextField();
			offsetAmount.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$",
					"The Pay Amount Value is a BigDecimal and has 1-2 decimal places."));
			if (InvoiceOffset.getAmount() != null) {
				offsetAmount.setValue(decimalFormat.format(InvoiceOffset.getAmount()));
			} else {
				BigDecimal balance = linkInvoice.getAmount() == null ? new BigDecimal("0") : linkInvoice.getAmount();
				offsetAmount.setValue(decimalFormat.format(balance));
			}

			offsetAmount.addValueChangeListener(e -> {
				try {
					offsetAmount.validate();
					save.setEnabled(true);
					submit.setEnabled(true);
				} catch (InvalidValueException e2) {
					offsetAmount.setValidationVisible(true);
					save.setEnabled(false);
					submit.setEnabled(false);
				}
				calculateAmount();
			});
			ConfirmButton remove = new ConfirmButton(StringConstants.DELETE, StringConstants.CONFIRM_DELETE);
			remove.addClickListener(new offsetRowDeleteListener(new Integer(k)));

			Object[] linesTypical = new Object[9];
			linesTypical[0] = InvoiceRef;
			linesTypical[1] = CounterParty;
			linesTypical[2] = paymentRole;
			linesTypical[3] = Status;
			linesTypical[4] = Amount;
			linesTypical[5] = offsetAmount;
			linesTypical[6] = Currency;
			linesTypical[7] = Detail;
			linesTypical[8] = remove;

			linkInvoiceTable.addItem(linesTypical, new Integer(k));
			k++;
		}

		linkInvoiceTable.setPageLength(linkInvoiceTable.getItemIds().size());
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
		CounterpartyValue.setValue(company);
	}

	// 结算金额
	private void calculateAmount() {
		if (InvoiceDetailList == null)
			return;

		BigDecimal amount = new BigDecimal("0.0");
		BigDecimal totalAmount = new BigDecimal("0.0");
		BigDecimal payAmount = new BigDecimal("0.0");

		BigDecimal arAmount = new BigDecimal(0);
		BigDecimal apAmount = new BigDecimal(0);
		BigDecimal arTotalAmount = new BigDecimal(0);
		BigDecimal apTotalAmount = new BigDecimal(0);

		BigDecimal percentage = new BigDecimal("0");
		if (!percentageValue.isEmpty()) {
			percentage = new BigDecimal(percentageValue.getValue());
		}

		for (ContractInvoiceDetail invoiceDetail : InvoiceDetailList) {
			ContractCost contractCost = invoiceDetail.getContractCost();

			BigDecimal value = invoiceDetail.getAmount() == null ? new BigDecimal("0") : invoiceDetail.getAmount();
			value = value.multiply(percentage).divide(new BigDecimal("100"));

			int paymentRoleId = 0;
			if (contractCost.getPaymentRole() != null) {
				paymentRoleId = contractCost.getPaymentRole().getId().intValue();
			}
			// 付款
			if (paymentRoleId == ItemConstants.ITEM_PAYMENT_ROLE_CREDIT) {
				apAmount = apAmount.add(value);
				apTotalAmount = apTotalAmount.add(invoiceDetail.getContractCost().getAmount());
			} else if (paymentRoleId == ItemConstants.ITEM_PAYMENT_ROLE_DEBET) {
				// 收款
				arAmount = arAmount.add(value);
				arTotalAmount = arTotalAmount.add(invoiceDetail.getContractCost().getAmount());
			}
		}

		DecimalFormat df = new DecimalFormat("######0.00");

		// AP vs AR
		if (apAmount.compareTo(arAmount) > 0) {
			payAmount = apAmount.subtract(arAmount).setScale(2, BigDecimal.ROUND_HALF_UP);
			table.setColumnFooter("payAmount", "AP:" + df.format(payAmount));
		} else {
			payAmount = arAmount.subtract(apAmount).setScale(2, BigDecimal.ROUND_HALF_UP);
			table.setColumnFooter("payAmount", "AR:" + df.format(payAmount));
		}

		if (apTotalAmount.compareTo(arTotalAmount) > 0) {
			totalAmount = apTotalAmount.subtract(arTotalAmount).setScale(2, BigDecimal.ROUND_HALF_UP);
			table.setColumnFooter("amount", "AP:" + df.format(totalAmount));
		} else {
			totalAmount = arTotalAmount.subtract(apTotalAmount).setScale(2, BigDecimal.ROUND_HALF_UP);
			table.setColumnFooter("amount", "AR:" + df.format(totalAmount));
		}

		for (Iterator<?> ids = linkInvoiceTable.getItemIds().iterator(); ids.hasNext();) {
			int id = (Integer) ids.next();
			com.vaadin.v7.data.Item item = linkInvoiceTable.getItem(id);

			Label invoiceRef = (Label) (item.getItemProperty("invoiceRef").getValue());
			TextField offsetAmountSelect = (TextField) (item.getItemProperty("offsetAmount").getValue());

			BigDecimal value = new BigDecimal(offsetAmountSelect.getValue());

			ContractInvoice linkInvoice = contractInvoiceService.findByInvoiceRefAndStatus(invoiceRef.getValue(),
					ItemEnum.getInstance().INV_STATUS_Approved.getId(),
					ItemEnum.getInstance().getInstance().INV_STATUS_Completed.getId());
			if (linkInvoice == null)
				continue;

			int paymentRoleId = 0;
			if (linkInvoice.getPaymentRole() != null) {
				paymentRoleId = linkInvoice.getPaymentRole().getId().intValue();
			}
			// 付款
			if (paymentRoleId == ItemConstants.ITEM_PAYMENT_ROLE_CREDIT) {
				apAmount = apAmount.subtract(value);
			} else
			// 收款
			if (paymentRoleId == ItemConstants.ITEM_PAYMENT_ROLE_DEBET) {
				arAmount = arAmount.subtract(value);
			}
		}

		amount = apAmount.subtract(arAmount).setScale(2, BigDecimal.ROUND_HALF_UP);
		if (amount.compareTo(new BigDecimal("0")) >= 0) {
			Item paymentRole = itemService.findById(ItemConstants.ITEM_PAYMENT_ROLE_CREDIT);
			paymentRoleValue.setValue(paymentRole);
		} else {
			Item paymentRole = itemService.findById(ItemConstants.ITEM_PAYMENT_ROLE_DEBET);
			paymentRoleValue.setValue(paymentRole);
		}

		amount = amount.abs();

		AmountValue.setValue(df.format(amount));

	}

	// 获取cost对应的contractresource对应的LC
	private void initLC() {
		Set<Letterofcredit> letterofcredits = new java.util.HashSet();
		for (ContractInvoiceDetail invoiceDetail : InvoiceDetailList) {
			// 取费用
			ContractCost contractCost = invoiceDetail.getContractCost();
			if (contractCost.getPaymentTerm() == null) {
				continue;
			}

			if (!contractCost.getPaymentTerm().getId().equals(ItemConstants.ITEM_PAYMENT_LC)) {
				continue;
			}

			Contractresource contractresource = invoiceDetail.getContractCost().getContractresource();
			// 暂不考虑针对合同开的费用，只针对资源开的费用，才去查询资源的lc
			if (contractresource == null) {
				continue;
			}

			List<LcResourceMapping> lcResourceMappings = lcResourceService.findByResource(contractresource);
			for (LcResourceMapping lcResourceMapping : lcResourceMappings) {
				letterofcredits.add(lcResourceMapping.getLetterofcredit());
			}
		}

		BeanItemContainer<Letterofcredit> LCValueContainer = new BeanItemContainer<Letterofcredit>(
				Letterofcredit.class);
		LCValueContainer.addAll(letterofcredits);

		// LCValue.setNullSelectionItemId("");
		LCValue.setNullSelectionAllowed(false);
		LCValue.setContainerDataSource(LCValueContainer);
		LCValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		LCValue.setItemCaptionPropertyId("lcReference");
		if (LCValueContainer.size() > 0) {
			if (LCValue.getValue() == null) {
				LCValue.setValue(LCValueContainer.getIdByIndex(0));
			} else {
				for (Letterofcredit letterofcredit : letterofcredits) {
					if (letterofcredit.equals((Letterofcredit) LCValue.getValue())) {
						LCValue.setValue(LCValue.getValue());
						return;
					}
				}
				LCValue.setValue(LCValueContainer.getIdByIndex(0));
			}
		}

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
		upLoadTable.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		upLoadTable.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);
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
				ConfirmButton deleteBtn = new ConfirmButton(FontAwesome.TRASH_O, StringConstants.CONFIRM_DELETE);
				deleteBtn.addClickListener(e -> {
					deleteFile(contractEventFile, contractEventFileList, contractEventFileContainer, upLoadTable);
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
		upLoadTable.setVisibleColumns("fileName", "upLoadUser", "uploadTime", "action");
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

	private void deleteFile(ContractEventFile contractEventFile, Set<ContractEventFile> fileList,
			BeanItemContainer<ContractEventFile> fileContainer, Table table) {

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
		fileList.remove(contractEventFile);

		fileContainer.removeAllItems();
		fileContainer.addAll(fileList);
		// table.setPageLength(table.getItemIds().size());
	}

	public void updateTypeByCost() {
		Item invoiceType = null;
		for (ContractInvoiceDetail contractInvoiceDetail : InvoiceDetailList) {
			Item costType = contractInvoiceDetail.getContractCost().getCostType();
			if (costType.equals(ItemEnum.getInstance().COST_TYPE_PROVISIONAL.getItem())) {
				invoiceType = ItemEnum.getInstance().INV_TYPE_PROVISIONAL.getItem();
				break;
			} else if (costType.equals(ItemEnum.getInstance().COST_TYPE_PRICE_ADJUSTMENT.getItem())
					|| costType.equals(ItemEnum.getInstance().OTHER_COST_TYPE_PRICE_ADJUSTMENT.getItem())) {
				invoiceType = ItemEnum.getInstance().INV_TYPE_ADJUSTMENT.getItem();
				break;
			} else if (costType.equals(ItemEnum.getInstance().COST_TYPE_FINAL.getItem())) {
				invoiceType = ItemEnum.getInstance().INV_TYPE_FINAL.getItem();
				break;
			} else if (costType.equals(ItemEnum.getInstance().COST_TYPE_2nd_PROVISIONAL.getItem())) {
				invoiceType = ItemEnum.getInstance().INV_TYPE_2ND_PROV.getItem();
				break;
			}else if (costType.equals(ItemEnum.getInstance().COST_TYPE_ADVANCE_PAYMENT.getItem())) {
				invoiceType = ItemEnum.getInstance().INV_TYPE_ADVANCE.getItem();
				break;
			}
		}

//		if (invoiceType == null) {
//			Item paymentRole = (Item) paymentRoleValue.getValue();
//			if (paymentRole.equals(ItemEnum.getInstance().PAYMENT_ROLE_AP.getItem())) {
//				invoiceType = ItemEnum.getInstance().INV_TYPE_CREDIT_NOTE.getItem();
//			} else {
//				invoiceType = ItemEnum.getInstance().INV_TYPE_DEBIT_NOTE.getItem();
//			}
//		}

		InvoiceTypeValue.setValue(invoiceType);
	}

	private void inputControlWithoutPaymentMode() {
		rightlayout.setEnabled(false);
		filelayout.setEnabled(false);
		linkInvoiceTable.setEditable(false);
		addLinkVoice.setEnabled(false);
		fdcheckbox.setEnabled(false);
		table.setEnabled(false);
		addCost.setEnabled(false);

		InvoiceRefValue.setEnabled(false);
		CounterpartyValue.setEnabled(false);
		CounterpartyRefValue.setEnabled(false);
		InvoiceTypeValue.setEnabled(false);
		AmountValue.setEnabled(false);
		CurrencyValue.setEnabled(false);
		StatusValue.setEnabled(false);
		InvoiceDateValue.setEnabled(false);
		detailValue.setEnabled(false);
		LCValue.setEnabled(false);
		paymentRoleValue.setEnabled(false);
		percentageValue.setEnabled(false);
	}

}
