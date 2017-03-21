package com.bpt.ui.view.physical.Contract.Cost;

import java.util.ArrayList;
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
import com.bpt.service.ContractService;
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
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class AddCostWindow extends Window {

	private ComboBox costTypeValue;
	private ComboBox counterpartyValue;
	private DateField costDateValue;
	private TextField amountValue;
	private ComboBox currencyValue;
	private TextField detailValue;
	private Button submit;
	private ComboBox costCenterValue;
	private ComboBox contractValue;
	private ComboBox paymentTermValue;
	private BeanItemContainer<Item> paymentTermContainer;

	private ItemService itemService;

	private CompanyService companyService;

	private ContractService contractService;

	private ContractresourceService contractresourceService;

	private ContractCostService contractCostService;

	private RepositoryService repositoryService;

	private FormService formService;

	private ContractCost contractCost;

	private CostRefresh costRefresh;

	public AddCostWindow(@Autowired ApplicationContext context, CostRefresh costRefresh) {
		super(); // Set window caption
		center();
		repositoryService = context.getBean(RepositoryService.class);

		formService = context.getBean(FormService.class);

		itemService = context.getBean(ItemService.class);

		companyService = context.getBean(CompanyService.class);

		contractService = context.getBean(ContractService.class);

		contractresourceService = context.getBean(ContractresourceService.class);

		contractCostService = context.getBean(ContractCostService.class);

		this.costRefresh = costRefresh;

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoWidth erp-scrollable-y");
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);

		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 9);
		gridLayout.addStyleName("erp-form");
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		Label Contract = new Label("Contract");
		contractValue = new ComboBox();
		contractValue.setRequired(true);
		contractValue.setRequiredError("Contract can not be null.");
		// List<Contract> contractValueList = contractService.findAll();
		List<Contract> contractValueList = contractService
				.findByNotStatusId(ItemConstants.CONTRACT_STATUS_ContractPosted);
		BeanItemContainer<Contract> contractValueContainer = new BeanItemContainer<Contract>(Contract.class);
		contractValueContainer.addAll(contractValueList);
		contractValue.setContainerDataSource(contractValueContainer);
		contractValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		contractValue.setItemCaptionPropertyId("contractId");
		contractValue.setNullSelectionAllowed(false);

		contractValue.addValueChangeListener(e -> {
			if (contractValue.getValue() != null) {
				Contract contract = (Contract) contractValue.getValue();

				List<Contractresource> ContractresourceList = new ArrayList<>();
				costCenterValue.removeAllItems();
				ContractresourceList = contractresourceService.findByContract(contract);
				costCenterValue.addItem(contract.getContractId());
				for (Contractresource contractresource : ContractresourceList) {
					costCenterValue.addItem(contractresource.getResourceRef());
				}
			}

			try {
				contractValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				contractValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		Label CostCenter = new Label("Cost Center");
		costCenterValue = new ComboBox();
		costCenterValue.setNullSelectionAllowed(false);

		Label Commodity = new Label("Cost Type");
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

		Label Counterparty = new Label("Counterparty");
		counterpartyValue = new ComboBox();
		List<Company> counterpartyValueList = companyService.findAll();
		BeanItemContainer<Company> counterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		counterpartyValueContainer.addAll(counterpartyValueList);
		counterpartyValue.setContainerDataSource(counterpartyValueContainer);
		counterpartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		counterpartyValue.setItemCaptionPropertyId("companyCode");
		counterpartyValue.setNullSelectionAllowed(false);

		Label ChargeTime = new Label("Charge Time");
		costDateValue = new DateField();

		Label Amount = new Label("Amount");
		amountValue = new TextField();
		amountValue.addValidator(
				new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$", "The Amount is a Double and has 1-3 decimal places."));

		amountValue.addValueChangeListener(e -> {
			try {
				amountValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				amountValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		Label Currency = new Label("Currency");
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

		Label detail = new Label("Detail");
		detailValue = new TextField();
		detailValue.addValidator(new StringLengthValidator("The Detail must be 0-255 characters.", 0, 255, true));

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

		Label paymentTerm = new Label("Payment Term");
		paymentTermValue = new ComboBox();
		List<Item> paymentTermList = itemService.findByGroup(ItemConstants.GROUP_PAYMENT_TERM);
		paymentTermContainer = new BeanItemContainer<Item>(Item.class);
		paymentTermContainer.addAll(paymentTermList);
		paymentTermValue.setContainerDataSource(paymentTermContainer);
		paymentTermValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		paymentTermValue.setItemCaptionPropertyId("name");
		paymentTermValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(Contract, 0, 0);
		gridLayout.addComponent(contractValue, 1, 0);
		gridLayout.addComponent(CostCenter, 0, 1);
		gridLayout.addComponent(costCenterValue, 1, 1);
		gridLayout.addComponent(Commodity, 0, 2);
		gridLayout.addComponent(costTypeValue, 1, 2);
		gridLayout.addComponent(Counterparty, 0, 3);
		gridLayout.addComponent(counterpartyValue, 1, 3);
		gridLayout.addComponent(ChargeTime, 0, 4);
		gridLayout.addComponent(costDateValue, 1, 4);
		gridLayout.addComponent(Amount, 0, 5);
		gridLayout.addComponent(amountValue, 1, 5);
		gridLayout.addComponent(Currency, 0, 6);
		gridLayout.addComponent(currencyValue, 1, 6);
		gridLayout.addComponent(detail, 0, 7);
		gridLayout.addComponent(detailValue, 1, 7);
		gridLayout.addComponent(paymentTerm, 0, 8);
		gridLayout.addComponent(paymentTermValue, 1, 8);

		// 提交
		submit = new Button("Submit");
		submit.addStyleName("erp-btn erp-dark");
		// submit.setWidth("100px");

		submit.addClickListener(e -> {
			submit.setEnabled(false);

			if (contractValue.getValue() == null) {
				NotificationUtil.error("Contract can not be null!");
				return;
			}

			String costCenter = "";
			if (costCenterValue.getValue() != null)
				costCenter = costCenterValue.getValue().toString();

			Contractresource contractresource = contractresourceService.findByResourceRef(costCenter);
			Contract contract = (Contract) contractValue.getValue();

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

			contractCost.setCostType((Item) costTypeValue.getValue());
			contractCost.setCompany((Company) counterpartyValue.getValue());
			contractCost.setDate(costDateValue.getValue());
			if (amountValue.getValue() != null && (!amountValue.getValue().equals("")))
				contractCost.setAmount(new Double(amountValue.getValue()));
			contractCost.setCurrency((Item) currencyValue.getValue());
			contractCost.setDetail(detailValue.getValue());
			contractCost.setPaymentTerm((Item) paymentTermValue.getValue());

			if (!costCenter.equals(contract.getContractId())) {
				contractCost.setContractresource(contractresource);
			}

			Item status = new Item();
			status.setId(ItemConstants.ITEM_COST_PENDING_APPROVAL);
			contractCost.setStatus(status);

			contractCostService.save(contractCost);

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

		// Panel panel = new Panel();
		// panel.setContent(mainLayout);
		// setContent(panel);
		setModal(true);
	}

	public void initNewCost(Contract contract) {
	}

	public void initEditData(ContractCost contractCost) {
		this.contractCost = contractCost;
		Contract contract = contractCost.getContract();
		contractValue.setValue(contract);
		contractValue.setReadOnly(true);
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
		if (contractCost.getAmount() != null)
			amountValue.setValue(contractCost.getAmount().toString());
		currencyValue.setValue(contractCost.getCurrency());
		if (contractCost.getPaymentTerm() != null)
			paymentTermValue.setValue(contractCost.getPaymentTerm());
	}

	// 提交后关闭
	public void commitAfter() {
		close();

		costRefresh.refresh(null);
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}
}
