package com.bpt.ui.view.physical.Contract.Invoice;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.runtime.ProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.util.ObjectUtils;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractInvoice;
import com.bpt.entity.ContractInvoiceDetail;
import com.bpt.entity.ContractInvoiceOffset;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractInvoiceDetailService;
import com.bpt.service.ContractInvoiceOffsetService;
import com.bpt.service.ContractInvoiceService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.Button.ClickEvent;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class AddContractInvoiceWindow extends Window implements InvoiceSelect, LinkInvoiceSelect {

	private TextField InvoiceRefValue;
	private ComboBox CounterpartyValue;
	private TextField CounterpartyRefValue;
	private ComboBox InvoiceTypeValue;
	private TextField AmountValue;
	private Item currencyItem;
	private ComboBox CurrencyValue;
	private Label StatusValue;
	private DateField InvoiceDateValue;
	private TextField detailValue;
	private ComboBox LCValue;
	private Button save;
	private Button submit;

	private ItemService itemService;

	private CompanyService companyService;

	private ContractInvoiceService contractInvoiceService;

	private ContractInvoiceDetailService contractInvoiceDetailService;
	private ContractInvoiceOffsetService contractInvoiceOffsetService;
	
	private LCResourceService lcResourceService;

	private ContractCostService contractCostService;

	private ApplicationContext context;

	private Label ResourceRef;

	private Contract contract;

	private ContractInvoice contractInvoice;

	private BeanItemContainer<ContractInvoiceDetail> contractInvoiceContainer;
	private BeanItemContainer<ContractInvoiceOffset> linkInvoiceContainer;

	private List<ContractInvoiceDetail> InvoiceDetailList;
	private List<ContractInvoiceOffset> InvoiceOffsetList;

	private Table table;
	private Table linkInvoiceTable;

	private int j;

	private InvoiceRefresh invoiceRefresh;
	
	@Autowired
	private RepositoryService repositoryService;

	@Autowired
	private FormService formService;

	public AddContractInvoiceWindow(@Autowired ApplicationContext context, InvoiceRefresh invoiceRefresh) {
		super(); // Set window caption
		center();
		this.invoiceRefresh = invoiceRefresh;
		itemService = context.getBean(ItemService.class);

		companyService = context.getBean(CompanyService.class);

		contractInvoiceService = context.getBean(ContractInvoiceService.class);

		contractInvoiceDetailService = context.getBean(ContractInvoiceDetailService.class);
		contractInvoiceOffsetService = context.getBean(ContractInvoiceOffsetService.class);

		contractCostService = context.getBean(ContractCostService.class);
		
		lcResourceService = context.getBean(LCResourceService.class);
        
		repositoryService = context.getBean(RepositoryService.class);
		
		formService = context.getBean(FormService.class);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setHeight("600px");
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		//mainLayout.setMargin(true);
		
		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 4);
		mainLayout.addComponents(gridLayout);
		gridLayout.addStyleName("erp-form");
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		Label InvoiceRef = new Label("Invoice Ref.");
		InvoiceRefValue = new TextField();
		InvoiceRefValue.setEnabled(false);
		
		Label CounterParty = new Label("Counterparty");
		CounterpartyValue = new ComboBox();
		List<Company> CounterpartyValueList = companyService.findAll();
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		CounterpartyValue.setContainerDataSource(CounterpartyValueContainer);
		CounterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		CounterpartyValue.setItemCaptionPropertyId("companyCode");
		
		Label CounterpartyRef = new Label("Counterparty Ref.");
		CounterpartyRefValue = new TextField();
		CounterpartyRefValue
				.addValidator(new StringLengthValidator("The Counterparty Ref must be 0-100 characters.", 0, 100, true));

		CounterpartyRefValue.addValueChangeListener(e -> {
			try {
				CounterpartyRefValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				CounterpartyRefValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label InvoiceType = new Label("Invoice Type");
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
		
		InvoiceTypeValue.addValueChangeListener(e -> {
			try {
				InvoiceTypeValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				InvoiceTypeValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label Amount = new Label("Amount");
		AmountValue = new TextField();
		AmountValue.setEnabled(false);
		AmountValue.addValidator(
				new RegexpValidator("^(\\-?)\\d{1,10}(.\\d{0,2})?$", "The Amount is a Double and has 1-2 decimal places."));

		AmountValue.addValueChangeListener(e -> {
			try {
				AmountValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				AmountValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label Currency = new Label("Currency");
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

		Label Status = new Label("Status");
		StatusValue = new Label();

		Label InvoiceDate = new Label("Invoice Date");
		InvoiceDateValue = new DateField();
		InvoiceDateValue.setDateFormat("yyyy-MM-dd");

		Label detail = new Label("Detail");
		detailValue = new TextField();
		detailValue.addValidator(new StringLengthValidator("The Detail must be 0-255 characters.", 0, 255, true));

		detailValue.addValueChangeListener(e -> {
			try {
				detailValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				detailValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});
		
		gridLayout.addComponent(InvoiceRef, 0, 0);
		gridLayout.addComponent(InvoiceRefValue, 1, 0);
		gridLayout.addComponent(CounterParty, 2, 0);
		gridLayout.addComponent(CounterpartyValue, 3, 0);
		gridLayout.addComponent(CounterpartyRef, 4, 0);
		gridLayout.addComponent(CounterpartyRefValue, 5, 0);

		gridLayout.addComponent(InvoiceType, 0, 1);
		gridLayout.addComponent(InvoiceTypeValue, 1, 1);
		gridLayout.addComponent(Amount, 2, 1);
		gridLayout.addComponent(AmountValue, 3, 1);
		gridLayout.addComponent(Currency, 4, 1);
		gridLayout.addComponent(CurrencyValue, 5, 1);

		gridLayout.addComponent(Status, 0, 2);
		gridLayout.addComponent(StatusValue, 1, 2);
		gridLayout.addComponent(InvoiceDate, 2, 2);
		gridLayout.addComponent(InvoiceDateValue, 3, 2);
		gridLayout.addComponent(detail, 0, 3);
		detailValue.setWidth("300");
		gridLayout.addComponent(detailValue, 1, 3,3,3);

		Label LCNo = new Label("L/C No:");
		LCValue = new ComboBox();
		gridLayout.addComponent(LCNo, 4, 2);
		gridLayout.addComponent(LCValue, 5, 2);
		
		
		
		// 关联费用
		GridLayout costDetailGridLayout = new GridLayout(6, 1);
		mainLayout.addComponents(costDetailGridLayout);
		costDetailGridLayout.setSpacing(true);
		costDetailGridLayout.setWidth("100%");

		Label costDetail = new Label("Cost Detail:");
		costDetailGridLayout.addComponent(costDetail, 0, 0);

		Button addCost = new Button("Add Cost");
		costDetailGridLayout.addComponent(addCost, 3, 0);
		
		addCost.addClickListener(e -> {
			AddContractInvoiceDetailWindow addContractInvoiceDetailWindow = new AddContractInvoiceDetailWindow(context,
					this, companyService.findAll());
			addContractInvoiceDetailWindow.initData((Company) CounterpartyValue.getValue(), contract,InvoiceDetailList);
			// addContractInvoiceDetailWindow.setWidth("1200");
			UI.getCurrent().addWindow(addContractInvoiceDetailWindow);
		});

		table = buildAddCostTable();
		mainLayout.addComponent(table);

		// 关联发票
		GridLayout linkInvoiceGridLayout = new GridLayout(6, 1);
		mainLayout.addComponents(linkInvoiceGridLayout);
		linkInvoiceGridLayout.setSpacing(true);
		linkInvoiceGridLayout.setWidth("100%");

		Label linkVoice = new Label("Offset Invoice:");
		linkInvoiceGridLayout.addComponent(linkVoice, 0, 0);

		Button addLinkVoice = new Button("Add Offset Invoice");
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

		// 提交
		HorizontalLayout ActionLayout = new HorizontalLayout();
		mainLayout.addComponent(ActionLayout);
		mainLayout.setComponentAlignment(ActionLayout, Alignment.MIDDLE_CENTER);
		
		save = new Button("Save Draft");
		save.addStyleName("erp-btn erp-primary erp-mr-5");
		save.addClickListener(e -> {
			save.setEnabled(false);
			
			try {
				InvoiceTypeValue.validate();
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				InvoiceTypeValue.setValidationVisible(true);
				save.setEnabled(true);
				return ;
			}
			
			if(InvoiceDetailList.size()==0){
				NotificationUtil.error("Cost Detail can not be null.");
				return ;
			}
			for(ContractInvoiceDetail contractInvoice: InvoiceDetailList){
				if(contractInvoice.getContractCost().getPayedAmount().equals("")){
					NotificationUtil.error("Pay Amount can not be null.");
					return; 
				}
			}
						

			// 验证是否选择同一Company
			List<ContractInvoiceDetail> contractInvoiceDetails = new ArrayList<ContractInvoiceDetail>();
					
			String msg = checkDetailTable(contractInvoiceDetails);
			if (!StringUtils.isTrimEmpty(msg)) {
				Notification.show(msg);
				return ;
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

			if (contractInvoice.getId() == null) {
				Contractresource resource = null;
				Contract contractTmp = null;
				if (!ObjectUtils.isEmpty(contractInvoiceDetails)) {
					ContractInvoiceDetail ciDetail = contractInvoiceDetails.get(0);
					if (ciDetail.getContractCost() != null) {
						resource = ciDetail.getContractCost().getContractresource();
						contractTmp =  ciDetail.getContractCost().getContract();
					}
				}
				
				if (resource == null) {
					resource = new Contractresource();
					if (contractTmp != null)
						resource.setContract(contractTmp);
					else
					 resource.setContract(contract);
				}
				
				int invoiceTypeId = 0;
				if (InvoiceTypeValue.getValue() != null) {
					Item invoiceType = (Item) InvoiceTypeValue.getValue();
					invoiceTypeId = invoiceType.getId().intValue();
				}
				
				contractInvoice.setInvoiceRef(contractInvoiceService.findInvoiceRef(resource, invoiceTypeId));
			}
			else
				contractInvoice.setInvoiceRef(InvoiceRefValue.getValue());
			
			contractInvoice.setCounterpartyId((Company) CounterpartyValue.getValue());
			contractInvoice.setCounterpartyRef(CounterpartyRefValue.getValue());
			contractInvoice.setAmount(new Double(AmountValue.getValue().equals("") ? "0" : AmountValue.getValue()));
			contractInvoice.setCurrency((Item) CurrencyValue.getValue());
			contractInvoice.setCreateDate(InvoiceDateValue.getValue());
			contractInvoice.setInvoiceType((Item) InvoiceTypeValue.getValue());
			contractInvoice.setDetail(detailValue.getValue());
			contractInvoice.setLc((Letterofcredit) LCValue.getValue());
			Item invoiceStatus = new Item();
			invoiceStatus.setId(ItemConstants.ITEM_INVOICE_DRAFT);
			contractInvoice.setInvoiceStatusId(invoiceStatus);

			contractInvoice = contractInvoiceService.save(contractInvoice);

			// Detail集赋予contractInvoice
			for (ContractInvoiceDetail tmp : contractInvoiceDetails) {
				tmp.setContractInvoice(contractInvoice);
			}
			// 批量新增Details
			contractInvoiceDetailService.save(contractInvoiceDetails);

			for (ContractInvoiceOffset offset : InvoiceOffsetList) {
				offset.setContractInvoice(contractInvoice);
			}
			contractInvoiceOffsetService.save(InvoiceOffsetList);

			commitAfter();
		});

		submit = new Button("Submit to Approve");
		submit.addStyleName("erp-btn erp-dark");
		//submit.setWidth("100px");

		submit.addClickListener(e -> {
			submit.setEnabled(false);
			
			try {
				InvoiceTypeValue.validate();
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				InvoiceTypeValue.setValidationVisible(true);
				submit.setEnabled(true);
				return ;
			}

			// 验证是否选择同一Company
			List<ContractInvoiceDetail> contractInvoiceDetails = new ArrayList<ContractInvoiceDetail>();
			
			String msg = checkDetailTable(contractInvoiceDetails);
			if (!StringUtils.isTrimEmpty(msg)) {
				Notification.show(msg);
				return ;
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
			if (contractInvoice.getId() == null) {
				Contractresource resource = null;
				Contract contractTmp = null;
				if (!ObjectUtils.isEmpty(contractInvoiceDetails)) {
					ContractInvoiceDetail ciDetail = contractInvoiceDetails.get(0);
					if (ciDetail.getContractCost() != null) {
						resource = ciDetail.getContractCost().getContractresource();
						contractTmp =  ciDetail.getContractCost().getContract();
					}
				}
				
				if (resource == null) {
					resource = new Contractresource();
					if (contractTmp != null)
						resource.setContract(contractTmp);
					else
					 resource.setContract(contract);
				}
				
				int invoiceTypeId = 0;
				if (InvoiceTypeValue.getValue() != null) {
					Item invoiceType = (Item) InvoiceTypeValue.getValue();
					invoiceTypeId = invoiceType.getId().intValue();
				}
				
				contractInvoice.setInvoiceRef(contractInvoiceService.findInvoiceRef(resource, invoiceTypeId));
			}
			else
				contractInvoice.setInvoiceRef(InvoiceRefValue.getValue());
			
			contractInvoice.setCounterpartyId((Company) CounterpartyValue.getValue());
			contractInvoice.setCounterpartyRef(CounterpartyRefValue.getValue());
			contractInvoice.setAmount(new Double(AmountValue.getValue()));
			contractInvoice.setCurrency((Item) CurrencyValue.getValue());
			contractInvoice.setCreateDate(InvoiceDateValue.getValue());
			contractInvoice.setInvoiceType((Item) InvoiceTypeValue.getValue());
			contractInvoice.setDetail(detailValue.getValue());

			contractInvoice = contractInvoiceService.save(contractInvoice);

			if(contractInvoiceDetails.size() > 0){
				ContractInvoiceDetail contractInvoiceDetail = contractInvoiceDetails.get(0);
				ContractCost contractCost = contractInvoiceDetail.getContractCost();
				ProcessDefinition processDefintition;
				if(contractCost.getContract().getRoleId().getId() == ItemConstants.ITEM_BUYER){
					if(contractCost.getPaymentTerm().getId() == ItemConstants.ITEM_PAYMENT_LC){
						processDefintition = 	repositoryService.createProcessDefinitionQuery()
								.processDefinitionKey("LCInvoiceConfirm").latestVersion().singleResult();
					}else{
						processDefintition = 	repositoryService.createProcessDefinitionQuery()
								.processDefinitionKey("FinalInvoiceConfirm").latestVersion().singleResult();
					}
				}else{
					processDefintition = 	repositoryService.createProcessDefinitionQuery()
							.processDefinitionKey("ExportInvoiceConfirm").latestVersion().singleResult();
				}
				
				Map<String,String> variables = new HashMap<String,String>();
				variables.put("costCenter", contractCost.getContract().getCostCenter().getCostCenterCode());
				variables.put("eventType", "Invoice");
				variables.put("eventAction", "Submit");
				variables.put("eventUser", getCurrentUser().getUserid());
				variables.put("eventId", new Integer(contractInvoice.getId()).toString());

				ProcessInstance processInstance =  formService.submitStartFormData(processDefintition.getId(), variables);
				
			}
			

			// Detail集赋予contractInvoice
			for (ContractInvoiceDetail tmp : contractInvoiceDetails) {
				tmp.setContractInvoice(contractInvoice);
			}

			// 批量新增Details
			contractInvoiceDetailService.save(contractInvoiceDetails);

			for (ContractInvoiceOffset offset : InvoiceOffsetList) {
				offset.setContractInvoice(contractInvoice);
			}
			contractInvoiceOffsetService.save(InvoiceOffsetList);

			commitAfter();
		});

		ActionLayout.addComponent(save);
		ActionLayout.setComponentAlignment(save, Alignment.MIDDLE_CENTER);
		ActionLayout.addComponent(submit);
		ActionLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		//Panel panel = new Panel();
		//panel.setContent(mainLayout);
		setContent(mainLayout);
		setModal(true);
		setCaption("Browse");
	}
	
	private Table buildAddCostTable() {
		table = new Table();
        table.addStyleName("erp-table erp-table-striped");
		table.setColumnHeader("contractRef", "Contract Id");
		table.setColumnHeader("resrouceRef", "Resource Ref");
		table.setColumnHeader("costId", "Cost Id");
		table.setColumnHeader("costType", "Cost Type");
		table.setColumnHeader("counterParty", "Counterparty");
		table.setColumnHeader("costDetail", "Cost Detail");
		table.setColumnHeader("amount", "Total Amount");
		table.setColumnHeader("balAmount", "Bal. Amount");
		table.setColumnHeader("payAmount", "Pay Amount");
		table.setColumnHeader("currency", "Currency");
		table.setColumnHeader("action", "Action");

		table.addContainerProperty("contractRef", Label.class, null);
		table.addContainerProperty("resrouceRef", Label.class, null);
		table.addContainerProperty("costType", Label.class, null);
		table.addContainerProperty("counterParty", Label.class, null);
		table.addContainerProperty("costDetail", Label.class, null);
		table.addContainerProperty("balAmount", Label.class, null);
		table.addContainerProperty("amount", Label.class, null);
		table.addContainerProperty("payAmount", TextField.class, null);
		table.addContainerProperty("currency", Label.class, null);
		table.addContainerProperty("costId", Label.class, null);
		table.addContainerProperty("action", Button.class, null);

		table.setVisibleColumns("contractRef", "resrouceRef", "costId", "costType", "counterParty", "costDetail",
				"amount", "balAmount", "payAmount", "currency", "action");
		table.setWidth("100%");
		
		return table;
	}

	private Table buildLinkInvoiceTable() {
		linkInvoiceTable = new Table();
		linkInvoiceTable.addStyleName("erp-table erp-table-striped");
		linkInvoiceTable.setWidth("100%");

		linkInvoiceContainer = new BeanItemContainer<ContractInvoiceOffset>(ContractInvoiceOffset.class);
		linkInvoiceTable.setContainerDataSource(linkInvoiceContainer);
		linkInvoiceTable.setPageLength(linkInvoiceTable.size());

		linkInvoiceTable.setColumnHeader("invoiceRef", "Invoice Ref");
		linkInvoiceTable.setColumnHeader("counterParty", "Counterparty");
		linkInvoiceTable.setColumnHeader("status", "Status");
		linkInvoiceTable.setColumnHeader("amount", "Amount");
		linkInvoiceTable.setColumnHeader("currency", "Currency");
		linkInvoiceTable.setColumnHeader("detail", "Detail");
		linkInvoiceTable.setColumnHeader("remove", "Remove");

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
				if (contractInvoice.getCurrency() == null)
					return null;
				return new Label(contractInvoice.getAmount().toString());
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
		linkInvoiceTable.addGeneratedColumn("remove", new ColumnGenerator() {

			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractInvoiceOffset contractInvoiceOffset = (ContractInvoiceOffset) itemId;
				Button delteBtn = new Button("Remove");
				delteBtn.addClickListener(e -> {
					InvoiceOffsetList.remove(contractInvoiceOffset);
					linkInvoiceContainer.removeItem(contractInvoiceOffset);
					linkInvoiceTable.setPageLength(linkInvoiceTable.size());
					// 删除
					ContractInvoice linkContractInvoice = contractInvoiceOffset.getLinkContractInvoice();
					ContractInvoiceOffset offset = contractInvoiceOffsetService
							.findByLinkContractInvoiceAndContractInvoice(linkContractInvoice, contractInvoice);
					if (offset != null) {
						contractInvoiceOffsetService.delete(contractInvoiceOffset);
					}
					setCounterParty();
					calculateAmount();
				});
				return delteBtn;
			}
		});

		linkInvoiceTable.setVisibleColumns("invoiceRef", "counterParty", "status", "amount", "currency", "detail",
				"remove");
		return linkInvoiceTable;
	}

	private String checkDetailTable(List<ContractInvoiceDetail> contractInvoiceDetails) {
		int count = 0;
		String companyName_cd = "";

		for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
			int iid = (Integer) ids.next();
			com.vaadin.data.Item item = table.getItem(iid);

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
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException e2) {
				payAmount.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
				
				return e2.getMessage();
			}
			
			Label contractCostid = (Label) (item.getItemProperty("costId").getValue());
			ContractCost contractCost = contractCostService.findById(new Integer(contractCostid.getValue()).intValue());
			ContractInvoiceDetail InvoiceDetail = contractInvoiceDetailService
					.findByContractCostAndContractInvoice(contractCost, contractInvoice);
			if (InvoiceDetail != null) {
				InvoiceDetail.setCurrency(contractCost.getCurrency());
				if(!payAmount.getValue().equals("")){
					InvoiceDetail.setAmount(new Double(payAmount.getValue()));
				}
				
			} else {
				InvoiceDetail = new ContractInvoiceDetail();
				InvoiceDetail.setAmount(new Double(payAmount.getValue()));
				InvoiceDetail.setContractCost(contractCost);
				InvoiceDetail.setContractInvoice(contractInvoice);
				InvoiceDetail.setCurrency(contractCost.getCurrency());
			}

			contractInvoiceDetails.add(InvoiceDetail);
			count++;
		}
		
		count = 0;
		String companyName_oi = "";
		
		for (ContractInvoiceOffset offset : linkInvoiceContainer.getItemIds()) {
			Company counterParty = offset.getContractInvoice() == null ? null : offset.getContractInvoice().getCounterpartyId();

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
			
			count ++;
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

	public void initNewEvent(Contract contract) {
		// this.contract = contract;
		contractInvoice = new ContractInvoice();
		InvoiceDetailList = new Vector();
		InvoiceOffsetList = new ArrayList<>();
		table.setPageLength(table.getItemIds().size());
		linkInvoiceTable.setPageLength(linkInvoiceTable.size());
		j = 1;
	}

	public void initEditData(ContractInvoice contractInvoice) {
		this.contractInvoice = contractInvoice;

		InvoiceDetailList = contractInvoiceDetailService.findByContractInvoice(contractInvoice);
		InvoiceOffsetList = contractInvoiceOffsetService.findByContractInvoice(contractInvoice);

		linkInvoiceContainer.removeAllItems();
		linkInvoiceContainer.addAll(InvoiceOffsetList);

		j = 1;
		for (ContractInvoiceDetail invoiceDetail : InvoiceDetailList) {
			ContractCost contractCost = invoiceDetail.getContractCost();
			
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
			
			Label costDetail = new Label(contractCost.getDetail());
			
			Label counterParty = new Label();
			if (contractCost.getCompany() != null)
				counterParty.setValue(contractCost.getCompany().getCompanyCode());
			
			Double amountValue = contractCost.getAmount() == null ? 0D : contractCost.getAmount();
			Label amount = new Label(amountValue.toString());

			Double bal = contractCost.getAmount() - contractInvoiceDetailService
					.findTotalInvoiceAmountByContractCost(contractCost);
			Label balAmount = new Label(bal.toString());
			
			Label currency = new Label();
			if (contractCost.getCurrency() != null)
				currency.setValue(contractCost.getCurrency().getName());
			
			TextField payAmount = new TextField();
			Double payAmountValue = invoiceDetail.getAmount() == null ? 0D : invoiceDetail.getAmount();
			payAmount.setValue(payAmountValue.toString());
			payAmount.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$",
					"The Pay Amount Value is a Double and has 1-3 decimal places."));
			payAmount.addValueChangeListener(e -> {
				Double payAmountTmp = 0D;
				if (!StringUtils.isTrimEmpty(payAmount.getValue())) {
					payAmountTmp = new Double(payAmount.getValue());
				}
				try {
					payAmount.validate();
					
					if (payAmountTmp.doubleValue() > bal.doubleValue()) {
						Notification.show("Pay Amount can not exceed Bal. Amount.");
						submit.setEnabled(false);
						return ;
					}
					
					calculateAmount();
					
					save.setEnabled(true);
					submit.setEnabled(true);

				} catch (InvalidValueException e2) {
					Notification.show(e2.getMessage());
					payAmount.setValidationVisible(true);
					save.setEnabled(false);
					submit.setEnabled(false);
				}
			});
			Label costId = new Label(contractCost.getId().toString());

			Button remove = new Button("Remove");
			remove.addClickListener(new RowDeleteListener(new Integer(j)));

			Object[] linesTypical = new Object[11];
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
			linesTypical[10] = remove;
			table.addItem(linesTypical, new Integer(j));
			j++;
		}
		table.setPageLength(table.getItemIds().size());

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
//		DecimalFormat df = new DecimalFormat("###,###,##0.00"); 
		
//		Double amount = contractInvoice.getAmount() == null ? 0 : contractInvoice.getAmount();
		
//		AmountValue.setValue(df.format(amount));
		InvoiceRefValue.setValue(contractInvoice.getInvoiceRef());
//		CounterpartyValue.setValue(contractInvoice.getCounterpartyId());
		CounterpartyRefValue.setValue(contractInvoice.getCounterpartyRef());
		StatusValue.setValue(contractInvoice.getInvoiceStatusId().getName());
		InvoiceDateValue.setValue(contractInvoice.getCreateDate());
		CurrencyValue.setValue(contractInvoice.getCurrency());
		InvoiceTypeValue.setValue(contractInvoice.getInvoiceType());
		if (contractInvoice.getDetail() != null) {
			detailValue.setValue(contractInvoice.getDetail());
		}
		
		if (contractInvoice.getCounterpartyId() != null) {
			setCounterParty();
		}
		
		calculateAmount();
	}

	// 提交后关闭
	public void commitAfter() {
		close();
		invoiceRefresh.refresh();
	}
	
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
			com.vaadin.data.Item item = table.getItem(rowId);
			Label contractCostid = (Label) (item.getItemProperty("costId").getValue());
			ContractCost contractCost = contractCostService.findById(new Integer(contractCostid.getValue()).intValue());
			ContractInvoiceDetail InvoiceDetail = contractInvoiceDetailService
					.findByContractCostAndContractInvoice(contractCost, contractInvoice);
			if (InvoiceDetail != null) {
				contractInvoiceDetailService.delete(InvoiceDetail);
			}
			table.removeItem(rowId);
			// Double totalAmount = 0.0;
			// for (Iterator ids = table.getItemIds().iterator();
			// ids.hasNext();) {
			// int iid = (Integer) ids.next();
			// com.vaadin.data.Item items = table.getItem(iid);
			// TextField payAmountSelect = (TextField)
			// (items.getItemProperty("payAmount").getValue());
			// totalAmount +=
			// NumberUtils.parseDouble(payAmountSelect.getValue());
			// }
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

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	public void initEditInvoiceData(List<ContractInvoiceDetail> InvoiceDetailList) {
		Set<Integer> existSet = new HashSet<Integer>();
		for (ContractInvoiceDetail invoiceOldDetail : this.InvoiceDetailList) {
			existSet.add(invoiceOldDetail.getId());
		}
		
		Boolean lcFlag = false;
		Contract lccontract = new Contract();

		for (ContractInvoiceDetail invoiceDetail : InvoiceDetailList) {
			if(invoiceDetail.getContractCost()!=null&&invoiceDetail.getContractCost().getPaymentTerm()!=null){
				if(invoiceDetail.getContractCost().getPaymentTerm().getId() == ItemConstants.ITEM_PAYMENT_LC){
					lcFlag = true;
					lccontract = invoiceDetail.getContractCost().getContract();
				}
			}
			
			if (!existSet.contains(invoiceDetail.getId())) {
				ContractCost contractCost = invoiceDetail.getContractCost();
				if (contractCost == null)
					continue;
				
				Label contractRef = new Label(contractCost.getContract().getContractId());
				Contractresource contractresource = contractCost.getContractresource();
				Label resourceRef;
				if (contractresource != null) {
					resourceRef = new Label(contractCost.getContractresource().getResourceRef());
				} else {
					resourceRef = new Label(contractCost.getContract().getContractId());
				}
				
				Label costType = new Label();
				if (contractCost.getCostType() != null)
					costType.setValue(contractCost.getCostType().getName());
				
				Label costDetail = new Label(contractCost.getDetail());
				
				Label counterParty = new Label();
				if (contractCost.getCompany() != null)
					counterParty.setValue(contractCost.getCompany().getCompanyCode());
				
				Double amountValue = contractCost.getAmount();
				Label amount = new Label(amountValue == null ? "0.00" : amountValue.toString());

				Double bal = contractCost.getAmount() - contractInvoiceDetailService
						.findTotalInvoiceAmountByContractCost(contractCost);
				Label balAmount = new Label(bal.toString());
				
				Label currency = new Label();
				if (contractCost.getCurrency() != null)
					currency.setValue(contractCost.getCurrency().getName());
				
				CurrencyValue.setValue(contractCost.getCurrency());
				
				Label id = new Label(contractCost.getId().toString());
				
				TextField payAmount = new TextField();
				payAmount.setRequired(true);
				payAmount.setRequiredError("The Pay Amount can not be null.");
				payAmount.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$",
						"The Pay Amount Value is a Double and has 1-3 decimal places."));
				payAmount.addValueChangeListener(e -> {
					Double payAmountValue = 0D;
					if (!StringUtils.isTrimEmpty(payAmount.getValue())) {
						payAmountValue = new Double(payAmount.getValue());
					}
					try {
						payAmount.validate();
						
						if (payAmountValue.doubleValue() > bal.doubleValue()) {
							Notification.show("Pay Amount can not exceed Bal. Amount.");
							save.setEnabled(false);
							submit.setEnabled(false);
							return ;
						}
						
						calculateAmount();
						
						save.setEnabled(true);
						submit.setEnabled(true);

					} catch (InvalidValueException e2) {
						Notification.show(e2.getMessage());
						payAmount.setValidationVisible(true);
						save.setEnabled(false);
						submit.setEnabled(false);
					}
				});
				
				Label costId = new Label(contractCost.getId().toString());
				
				Button remove = new Button("Remove");
				remove.addClickListener(new RowDeleteListener(new Integer(j)));

				Object[] linesTypical = new Object[11];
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
				linesTypical[10] = remove;
				table.addItem(linesTypical, new Integer(j));
				j++;
			}
		}
		table.setPageLength(table.getItemIds().size());
		this.InvoiceDetailList.addAll(InvoiceDetailList);
		setCounterParty();
		
		if(lcFlag){
			LCValue.setEnabled(true);
			List<Letterofcredit> LCValueList = lcResourceService.findLCByContract(lccontract);
			BeanItemContainer<Letterofcredit> LCValueContainer = new BeanItemContainer<Letterofcredit>(
					Letterofcredit.class);
			LCValueContainer.addAll(LCValueList);
			LCValue.setContainerDataSource(LCValueContainer);
			LCValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
			LCValue.setItemCaptionPropertyId("lcReference");
		}else{
			LCValue.setValue(null);
			LCValue.setEnabled(false);
		}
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
		CounterpartyValue.setValue(company);
	}

	private void calculateAmount() {
		Double amount = 0.0;
		for (Iterator ids = table.getItemIds().iterator(); ids.hasNext();) {
			int id = (Integer) ids.next();
			com.vaadin.data.Item item = table.getItem(id);
			TextField payAmountSelect = (TextField) (item.getItemProperty("payAmount").getValue());
			amount += NumberUtils.parseDouble(payAmountSelect.getValue());
		}
		for (ContractInvoiceOffset offset : InvoiceOffsetList) {
			ContractInvoice invoice = offset.getLinkContractInvoice();
			if (invoice.getAmount() != null) {
				amount = amount - invoice.getAmount();
			}
		}
		DecimalFormat df = new DecimalFormat("######0.00"); 
		AmountValue.setValue(df.format(amount));
	}

}
