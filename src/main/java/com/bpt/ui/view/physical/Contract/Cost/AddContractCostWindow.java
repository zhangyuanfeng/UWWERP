package com.bpt.ui.view.physical.Contract.Cost;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.repository.ProcessDefinition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractCostService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.ItemService;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class AddContractCostWindow extends Window {

	private ComboBox costTypeValue;
	private ComboBox counterpartyValue;
	private DateField costDateValue;
	private TextField unitPriceValue;
	private TextField quantityValue;
	private TextField amountValue;
	private ComboBox currencyValue;
	private TextField detailValue;
	private ComboBox paymentTermValue;
	private Button submit;
	private ComboBox costCenterValue;
	private BeanItemContainer<Item> paymentTermContainer;

	private ItemService itemService;

	private CompanyService companyService;

	private ContractresourceService contractresourceService;

	private ContractCostService contractCostService;

	private Contract contract;

	private ContractCost contractCost;

	private CostRefresh costRefresh;

	@Autowired
	private RepositoryService repositoryService;

	@Autowired
	private FormService formService;

	public AddContractCostWindow(@Autowired ApplicationContext context, CostRefresh costRefresh) {
		super(); // Set window caption
		center();

		itemService = context.getBean(ItemService.class);

		companyService = context.getBean(CompanyService.class);

		contractresourceService = context.getBean(ContractresourceService.class);

		contractCostService = context.getBean(ContractCostService.class);

		repositoryService = context.getBean(RepositoryService.class);

		formService = context.getBean(FormService.class);

		this.costRefresh = costRefresh;

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		// 表单布局
		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 10);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("80%");

		Label CostCenter = new Label("Cost Center");
		gridLayout.addComponent(CostCenter, 0, 0);

		costCenterValue = new ComboBox();
		costCenterValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(costCenterValue, 1, 0);

		Label Commodity = new Label("Cost Type");
		gridLayout.addComponent(Commodity, 0, 1);

		costTypeValue = new ComboBox();
		ItemGroup CommodityValueGroup = new ItemGroup();
		CommodityValueGroup.setId(ItemConstants.GROUP_OTHER_COST_TYPE);
		List<Item> CommodityValueList = itemService.findByItemGroup(CommodityValueGroup);
		BeanItemContainer<Item> CommodityValueContainer = new BeanItemContainer<Item>(Item.class);
		CommodityValueContainer.addAll(CommodityValueList);
		costTypeValue.setContainerDataSource(CommodityValueContainer);
		costTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		costTypeValue.setItemCaptionPropertyId("name");
		costTypeValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(costTypeValue, 1, 1);

		Label Counterparty = new Label("Counterparty");
		gridLayout.addComponent(Counterparty, 0, 2);
		counterpartyValue = new ComboBox();
		List<Company> counterpartyValueList = companyService.findAll();
		BeanItemContainer<Company> counterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		counterpartyValueContainer.addAll(counterpartyValueList);
		counterpartyValue.setContainerDataSource(counterpartyValueContainer);
		counterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		counterpartyValue.setItemCaptionPropertyId("companyCode");
		counterpartyValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(counterpartyValue, 1, 2);

		Label ChargeTime = new Label("Charge Time");
		gridLayout.addComponent(ChargeTime, 0, 3);
		gridLayout.setComponentAlignment(ChargeTime, Alignment.MIDDLE_CENTER);
		costDateValue = new DateField();
		gridLayout.addComponent(costDateValue, 1, 3);

		Label UnitPrice = new Label("Unit Price");
		gridLayout.addComponent(UnitPrice, 0, 4);
		unitPriceValue = new TextField();
		unitPriceValue.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$",
				"The Unit Price is a Double and has 1-3 decimal places."));
		gridLayout.addComponent(unitPriceValue, 1, 4);
		unitPriceValue.addValueChangeListener(e -> {
			try {
				unitPriceValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				unitPriceValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		Label Quantity = new Label("Quantity");
		gridLayout.addComponent(Quantity, 0, 5);
		quantityValue = new TextField();
		quantityValue.addValidator(
				new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$", "The Quality is a Double and has 1-3 decimal places."));
		gridLayout.addComponent(quantityValue, 1, 5);
		quantityValue.addValueChangeListener(e -> {
			try {
				quantityValue.validate();
				updateAmount();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				quantityValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		Label Amount = new Label("Amount");
		gridLayout.addComponent(Amount, 0, 6);
		amountValue = new TextField();
		amountValue.addValidator(
				new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$", "The Amount is a Double and has 1-3 decimal places."));
		gridLayout.addComponent(amountValue, 1, 6);

		amountValue.addValueChangeListener(e -> {
			try {
				amountValue.validate();
				updateAmount();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				amountValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		Label Currency = new Label("Currency");
		gridLayout.addComponent(Currency, 0, 7);
		currencyValue = new ComboBox();
		ItemGroup currencyValueGroup = new ItemGroup();
		currencyValueGroup.setId(ItemConstants.GROUP_CURRENCY_TYPE);
		List<Item> currencyValueList = itemService.findByItemGroup(currencyValueGroup);
		BeanItemContainer<Item> currencyValueContainer = new BeanItemContainer<Item>(Item.class);
		currencyValueContainer.addAll(currencyValueList);
		currencyValue.setContainerDataSource(currencyValueContainer);
		currencyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		currencyValue.setItemCaptionPropertyId("name");
		currencyValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(currencyValue, 1, 7);

		Label detail = new Label("Detail");
		gridLayout.addComponent(detail, 0, 8);
		gridLayout.setComponentAlignment(detail, Alignment.MIDDLE_CENTER);
		detailValue = new TextField();
		detailValue.addValidator(new StringLengthValidator("The Detail must be 0-255 characters.", 0, 255, true));
		gridLayout.addComponent(detailValue, 1, 8);

		Label paymentTerm = new Label("Payment Term");
		gridLayout.addComponent(paymentTerm, 0, 9);
		gridLayout.setComponentAlignment(paymentTerm, Alignment.MIDDLE_CENTER);
		paymentTermValue = new ComboBox();
		List<Item> paymentTermList = itemService.findByGroup(ItemConstants.GROUP_PAYMENT_TERM);
		paymentTermContainer = new BeanItemContainer<Item>(Item.class);
		paymentTermContainer.addAll(paymentTermList);
		paymentTermValue.setContainerDataSource(paymentTermContainer);
		paymentTermValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		paymentTermValue.setItemCaptionPropertyId("name");
		paymentTermValue.setNullSelectionAllowed(false);

		gridLayout.addComponent(paymentTermValue, 1, 9);

		detailValue.addValueChangeListener(e -> {
			try {
				detailValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				detailValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		// 提交
		submit = new Button("Submit");
		submit.addStyleName("erp-btn erp-dark");
		// submit.setWidth("100px");

		submit.addClickListener(e -> {
			submit.setEnabled(false);

			if (contractCost == null) {
				contractCost = new ContractCost();
				contractCost.setContract(contract);
				contractCost.setPayedAmount(0.0);
				contractCost.setRequestedAmount(0.0);
			}

			// 2017-02-14 BE-32
			if (contractCost.getId() == null) {
				contractCost.setCreateBy(getCurrentUser());
				contractCost.setCreateTime(new Date());
			}

			contractCost.setUpdateBy(getCurrentUser());
			contractCost.setUpdateTime(new Date());

			if (costTypeValue.getValue() != null)
				contractCost.setCostType((Item) costTypeValue.getValue());

			if (counterpartyValue.getValue() != null)
				contractCost.setCompany((Company) counterpartyValue.getValue());

			contractCost.setDate(costDateValue.getValue());

			if (unitPriceValue.getValue() != null && (!unitPriceValue.getValue().equals("")))
				contractCost.setUnit_price(new Double(unitPriceValue.getValue()));

			if (quantityValue.getValue() != null && (!quantityValue.getValue().equals("")))
				contractCost.setQuantity(new Double(quantityValue.getValue()));

			if (amountValue.getValue() != null && (!amountValue.getValue().equals("")))
				contractCost.setAmount(new Double(amountValue.getValue()));

			if (currencyValue.getValue() != null)
				contractCost.setCurrency((Item) currencyValue.getValue());

			if (!detailValue.getValue().trim().equals(""))
				contractCost.setDetail(detailValue.getValue());

			if (paymentTermValue.getValue() != null)
				contractCost.setPaymentTerm((Item) paymentTermValue.getValue());

			// 因不确定哪些必输,暂时这么处理，否则会报空指针错误
			if (costCenterValue.getValue() != null) {
				if (!costCenterValue.getValue().toString().equals(contract.getContractId())) {
					Contractresource contractresource = contractresourceService
							.findByResourceRef(costCenterValue.getValue().toString());
					contractCost.setContractresource(contractresource);
				}
			}
			
			Item costPending = new Item();
			costPending.setId(ItemConstants.ITEM_COST_PENDING_APPROVAL);
			contractCost.setStatus(costPending);

			contractCost = contractCostService.save(contractCost);

			ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
					.processDefinitionKey("CostConfirm").latestVersion().singleResult();

			Map<String, String> variables = new HashMap<String, String>();
			variables.put("costCenter", contractCost.getContract().getCostCenter().getCostCenterCode());
			variables.put("eventType", "Cost");
			variables.put("eventAction", "Submit");
			variables.put("eventUser", getCurrentUser().getUserid());
			variables.put("eventId", new Integer(contractCost.getId()).toString());

			formService.submitStartFormData(processDefintition.getId(), variables);

			commitAfter();
		});

		mainLayout.addComponents(gridLayout, submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		Panel panel = new Panel();
		panel.setContent(mainLayout);

		setContent(panel);
		setModal(true);
	}

	public void initNewCost(Contract contract) {
		this.contract = contract;
		List<Contractresource> ContractresourceList = contractresourceService.findByContract(contract);
		costCenterValue.removeAllItems();
		costCenterValue.addItem(contract.getContractId());
		for (Contractresource contractresource : ContractresourceList) {
			costCenterValue.addItem(contractresource.getResourceRef());
		}
	}

	public void initEditData(ContractCost contractCost) {
		this.contractCost = contractCost;
		this.contract = contractCost.getContract();
		List<Contractresource> ContractresourceList = contractresourceService.findByContract(contract);
		costCenterValue.removeAllItems();
		costCenterValue.addItem(contract.getContractId());
		for (Contractresource contractresource : ContractresourceList) {
			costCenterValue.addItem(contractresource.getResourceRef());
		}
		if (contractCost.getContractresource() != null) {
			costCenterValue.setValue(contractCost.getContractresource().getResourceRef());
		} else {
			costCenterValue.setValue(contract.getContractId());
		}
		costTypeValue.setValue(contractCost.getCostType());
		counterpartyValue.setValue(contractCost.getCompany());
		costDateValue.setValue(contractCost.getDate());
		detailValue.setValue(contractCost.getDetail());
		if (contractCost.getUnit_price() != null)
			unitPriceValue.setValue(contractCost.getUnit_price().toString());
		if (contractCost.getQuantity() != null)
			quantityValue.setValue(contractCost.getQuantity().toString());
		if (contractCost.getAmount() != null)
			amountValue.setValue(contractCost.getAmount().toString());
		currencyValue.setValue(contractCost.getCurrency());
		paymentTermValue.setValue(contractCost.getPaymentTerm());
	}

	private void updateAmount() {
		Double unitPrice = (double) 0;
		if (!unitPriceValue.getValue().equals("")) {
			unitPrice = Double.parseDouble(unitPriceValue.getValue().trim());
		}

		Double quantity = (double) 0;
		if (!quantityValue.getValue().equals("")) {
			quantity = Double.parseDouble(quantityValue.getValue().trim());
		}

		Double amount = unitPrice * quantity;
		amount = (new BigDecimal(amount)).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
		amountValue.setValue(amount.toString());
	}

	// 提交后关闭
	public void commitAfter() {
		close();

		costRefresh.refresh(contract);
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
