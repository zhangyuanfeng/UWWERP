package com.bpt.ui.view.finance.receivepayment;

import java.math.BigDecimal;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.entity.BankAccount;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.Item;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.BankAccountService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ItemService;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class EditReceivePayMent extends Window implements SelectContractAfter {

	private Button submitBtn;
	private TextField paymentRef;
	private ComboBox counterPartyBox;
	private TextField amount;
	private ComboBox currencyBox;
	private ComboBox bankBox;
	private ComboBox modeBox;
	private ComboBox accountBox;
	private DateField paymentDate;
	private ComboBox contractIdBox;
	private Button selectBtn;
	private Letterofcredit lc;
	private Label LCIdValueLabel;
	private TextField paymentParty;

	private BeanItemContainer<Contract> contractContainer;
	@Autowired
	private BankAccountService bankAccountService;
	@Autowired
	private ApplicationConfiguration applicationConfiguration;
	@Autowired
	private ItemService itemService;
	@Autowired
	private ContractPaymentService contractPaymentService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private ApplicationContext context;

	private ContractPayment contractPayment;
	private BeanItemContainer<Company> bankValueContainer;
	private BeanItemContainer<BankAccount> accountValueContainer;

	public EditReceivePayMent() {

	}

	@PostConstruct
	public void init() {
		initUI();
		initEvent();
	}

	public void initUI() {
		setWidth("1200px");
		center();
		setCaption(StringConstants.Edit_receive_payment);
		setModal(true);
		Panel panel = new Panel();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		panel.setContent(mainLayout);

		// 编辑布局
		GridLayout grid = buidGrid();
		mainLayout.addComponent(grid);

		// 按钮
		HorizontalLayout btnLayout = new HorizontalLayout();
		btnLayout.setWidth("100%");
		submitBtn = new Button(StringConstants.SUBMIT);
		submitBtn.addStyleName("erp-btn erp-primary");
		btnLayout.addComponent(submitBtn);
		btnLayout.setComponentAlignment(submitBtn, Alignment.MIDDLE_CENTER);
		mainLayout.addComponent(btnLayout);

		setContent(panel);
	}

	public GridLayout buidGrid() {
		GridLayout editGrid = new GridLayout(6, 4);
		editGrid.addStyleName("erp-form");
		editGrid.setSpacing(true);
		editGrid.setWidth("100%");

		Label paymentRefLabel = new Label(StringConstants.Payment_Ref);
		paymentRefLabel.addStyleName("erp-form-label");
		editGrid.addComponent(paymentRefLabel, 0, 0);
		paymentRef = new TextField();
		paymentRef.addStyleName("erp-form-control");
		editGrid.addComponent(paymentRef, 1, 0);

		Label counterPartyLabel = new Label(StringConstants.COUNTER_PARTY);
		counterPartyLabel.addStyleName("erp-form-label");
		editGrid.addComponent(counterPartyLabel, 2, 0);
		counterPartyBox = new ComboBox();
		counterPartyBox.setRequired(true);
		List<Company> counterpartyValueList = companyService.findAll();
		BeanItemContainer<Company> counterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		counterpartyValueContainer.addAll(counterpartyValueList);
		counterPartyBox.setContainerDataSource(counterpartyValueContainer);
		counterPartyBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		counterPartyBox.setItemCaptionPropertyId("companyCode");
		counterPartyBox.addStyleName("erp-form-control");
		editGrid.addComponent(counterPartyBox, 3, 0);

		Label amountLabel = new Label(StringConstants.AMOUNT);
		amountLabel.addStyleName("erp-form-label");
		editGrid.addComponent(amountLabel, 4, 0);
		amount = new TextField();
		amount.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Amount is a BigDecimal and has 1-3 decimal places."));
		amount.addStyleName("erp-form-control");
		amount.setRequired(true);
		editGrid.addComponent(amount, 5, 0);

		Label currencyLabel = new Label(StringConstants.Currency);
		currencyLabel.addStyleName("erp-form-label");
		editGrid.addComponent(currencyLabel, 0, 1);
		currencyBox = new ComboBox();
		currencyBox.setRequired(true);
		List<Item> currencyList = itemService.findByGroup(ItemConstants.GROUP_CURRENCY_TYPE);
		BeanItemContainer<Item> currencyContainer = new BeanItemContainer<Item>(Item.class);
		currencyContainer.addAll(currencyList);
		currencyBox.setContainerDataSource(currencyContainer);
		currencyBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		currencyBox.setItemCaptionPropertyId("name");
		currencyBox.addStyleName("erp-form-control");
		editGrid.addComponent(currencyBox, 1, 1);

		Label bankLabel = new Label(StringConstants.Bank);
		bankLabel.addStyleName("erp-form-label");
		editGrid.addComponent(bankLabel, 2, 1);
		bankBox = new ComboBox();
		// bankValueContainer = new BeanItemContainer<Company>(Company.class);
		// bankBox.setContainerDataSource(bankValueContainer);
		// bankBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		// bankBox.setItemCaptionPropertyId("companyCode");
		bankBox.addStyleName("erp-form-control");
		editGrid.addComponent(bankBox, 3, 1);

		Company PSU = applicationConfiguration.getDefaultIntLE();
		List<Company> BankValueList = bankAccountService.findCompanyBank(PSU);
		BeanItemContainer<Company> BankValueContainer = new BeanItemContainer<Company>(Company.class);
		BankValueContainer.addAll(BankValueList);
		bankBox.setContainerDataSource(BankValueContainer);
		bankBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		bankBox.setItemCaptionPropertyId("companyCode");

		Label accountLabel = new Label(StringConstants.USER_ACCOUNT);
		accountLabel.addStyleName("erp-form-label");
		editGrid.addComponent(accountLabel, 4, 1);
		accountBox = new ComboBox();
		accountValueContainer = new BeanItemContainer<BankAccount>(BankAccount.class);
		accountBox.setContainerDataSource(accountValueContainer);
		accountBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		accountBox.setItemCaptionPropertyId("accountNo");

		accountBox.addStyleName("erp-form-control");
		editGrid.addComponent(accountBox, 5, 1);

		Label paymentDateLabel = new Label(StringConstants.Payment_Date);
		paymentDateLabel.addStyleName("erp-form-label");
		editGrid.addComponent(paymentDateLabel, 0, 2);
		paymentDate = new DateField();
		paymentDate.addStyleName("erp-form-control");
		editGrid.addComponent(paymentDate, 1, 2);

		Label contractIdLabel = new Label(StringConstants.CONTRACT_REFERENCE);
		contractIdLabel.addStyleName("erp-form-label");
		editGrid.addComponent(contractIdLabel, 2, 2);

		HorizontalLayout selectLayout = new HorizontalLayout();
		selectLayout.setSpacing(true);
		contractIdBox = new ComboBox();
		contractContainer = new BeanItemContainer<Contract>(Contract.class);
		contractIdBox.setContainerDataSource(contractContainer);
		contractIdBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		contractIdBox.setItemCaptionPropertyId("contractId");
		contractIdBox.setEnabled(false);
		contractIdBox.setRequired(true);
		selectBtn = new Button(StringConstants.Select);
		contractIdBox.addStyleName("erp-form-control");
		selectBtn.addStyleName("erp-btn erp-primary");
		selectLayout.addComponents(contractIdBox, selectBtn);
		editGrid.addComponent(selectLayout, 3, 2);

		Label LCIdLabel = new Label(StringConstants.LC_Reference);
		LCIdLabel.addStyleName("erp-form-label");
		editGrid.addComponent(LCIdLabel, 4, 2);

		LCIdValueLabel = new Label();
		LCIdValueLabel.addStyleName("erp-form-control");
		editGrid.addComponent(LCIdValueLabel, 5, 2);

		Label modeLabel = new Label(StringConstants.Mode);
		modeLabel.addStyleName("erp-form-label");
		editGrid.addComponent(modeLabel, 0, 3);
		modeBox = new ComboBox();
		modeBox.addStyleName("erp-form-control");
		modeBox.addItem("L/C");
		modeBox.addItem("TT");
		modeBox.setRequired(true);
		editGrid.addComponent(modeBox, 1, 3);

		Label paymentPartyLabel = new Label(StringConstants.PAYMENT_PARTY);
		paymentPartyLabel.addStyleName("erp-form-label");
		editGrid.addComponent(paymentPartyLabel, 2, 3);
		paymentParty = new TextField();
		paymentParty.addStyleName("erp-form-control");
		editGrid.addComponent(paymentParty, 3, 3);

		return editGrid;

	}

	public void initEvent() {

		amount.addValueChangeListener(e1 -> {
			try {
				String value = amount.getValue();
				String newstr = amount.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					amount.setValue(newstr);
					return;
				}

				amount.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException e2) {
				NotificationUtil.error(e2.getMessage());
				amount.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}
		});

		/*
		 * counterPartyBox.addValueChangeListener(e -> {
		 * bankValueContainer.removeAllItems(); List<Company> bankValueList =
		 * bankAccountService.findCompanyBank((Company)
		 * counterPartyBox.getValue());
		 * bankValueContainer.addAll(bankValueList);
		 * 
		 * });
		 */
		bankBox.addValueChangeListener(e -> {
			accountValueContainer.removeAllItems();
			Company PSU = applicationConfiguration.getDefaultIntLE();
			List<BankAccount> accountValueList = bankAccountService.findByCompanyAndBank(PSU,
					(Company) bankBox.getValue());
			accountValueContainer.addAll(accountValueList);
		});

		selectBtn.addClickListener(e -> {
			SelectContractWindow window = context.getBean(SelectContractWindow.class, this);
			window.setWidth("1500");
			UI.getCurrent().addWindow(window);
		});

		modeBox.addValueChangeListener(e -> {
			if (modeBox.getValue() != null) {
				if ("TT".equals(modeBox.getValue().toString())) {
					selectBtn.setEnabled(false);
					contractIdBox.setRequired(false);
				} else {
					selectBtn.setEnabled(true);
				}
			} else {
				selectBtn.setEnabled(true);
			}
		});

		submitBtn.addClickListener(e -> {
			if (modeBox.getValue() == null) {
				NotificationUtil.error("Payment Mode can not be bull");
				return;
			}

			if (counterPartyBox.getValue() == null) {
				NotificationUtil.error("Counter Party can not be null！");
				return;
			}

			if (amount.getValue().equals("")) {
				NotificationUtil.error("Amount can not be null");
				return;
			}
			if (currencyBox.getValue() == null) {
				NotificationUtil.error("Currency can not be bull");
				return;
			}

			contractPayment.setPaymentRef(paymentRef.getValue());

			contractPayment.setCounterparty((Company) counterPartyBox.getValue());

			if (!amount.getValue().equals(""))
				contractPayment.setAmount(new BigDecimal(amount.getValue()));

			contractPayment.setCurrency((Item) currencyBox.getValue());
			contractPayment.setBankAccount((BankAccount) accountBox.getValue());
			contractPayment.setPaymentDate(paymentDate.getValue());
			contractPayment.setLc(lc);
			if (!"TT".equals(modeBox.getValue().toString())) {
				if (contractIdBox.getValue() == null) {
					NotificationUtil.error("Contract Ref can not be bull");
					return;
				}
				Item paymentTerm = new Item();
				paymentTerm.setId(ItemConstants.ITEM_PAYMENT_LC);
				contractPayment.setPaymentTerm(paymentTerm);
				contractPayment.setContractId(((Contract) contractIdBox.getValue()).getId());
			} else {
				Item paymentTerm = new Item();
				paymentTerm.setId(ItemConstants.ITEM_PAYMENT_TT);
				contractPayment.setPaymentTerm(paymentTerm);
			}
			contractPayment.setContractId(((Contract) contractIdBox.getValue()).getId());
			contractPayment.setPaymentParty(paymentParty.getValue());
			contractPaymentService.save(contractPayment);
			
			contractPaymentService.autoLinkLCPayment(contractPayment);

			submitAfter();
		});

	}

	public void initData(ContractPayment contractPayment) {
		this.contractPayment = contractPayment;
		if (!contractPayment.getPaymentRef().equals(""))
			paymentRef.setValue(contractPayment.getPaymentRef());

		if (contractPayment.getCounterparty() != null)
			counterPartyBox.setValue(contractPayment.getCounterparty());

		if (contractPayment.getAmount() != null)
			amount.setValue(contractPayment.getAmount().toString());

		if (contractPayment.getPaymentParty() != null)
			paymentParty.setValue(contractPayment.getPaymentParty());

		if (contractPayment.getCurrency() != null)
			currencyBox.setValue(contractPayment.getCurrency());

		if (contractPayment.getBankAccount() != null) {
			bankBox.setValue(contractPayment.getBankAccount().getBank());
			accountBox.setValue(contractPayment.getBankAccount());
		}

		if (contractPayment.getPaymentDate() != null)
			paymentDate.setValue(contractPayment.getPaymentDate());

		if (contractPayment.getContractId() != null) {
			contractContainer.removeAllItems();
			contractContainer.addItem(contractPayment.getContractId());
			contractIdBox.setValue(contractPayment.getContractId());
		}

		if (contractPayment.getLc() != null) {
			LCIdValueLabel.setValue(contractPayment.getLc().getLcReference());
			lc = contractPayment.getLc();
		}

	}

	public void submitAfter() {
		close();
		UI.getCurrent().getNavigator().navigateTo(ReceivePayMent.RECEIVEPAYMENT_VIEW);
		ReceivePayMent receivePayMent = (ReceivePayMent) UI.getCurrent().getNavigator().getCurrentView();
		receivePayMent.refresh();

	}

	@Override
	public void selectAfter(LcResourceMapping lcResourceMapping) {
		contractContainer.removeAllItems();
		contractContainer.addItem(lcResourceMapping.getResource().getContract());
		paymentRef.setValue(lcResourceMapping.getResource().getResourceRef());
		contractIdBox.setValue(lcResourceMapping.getResource().getContract());
		LCIdValueLabel.setValue(lcResourceMapping.getLetterofcredit().getLcReference());
		lc = lcResourceMapping.getLetterofcredit();

	}

}
