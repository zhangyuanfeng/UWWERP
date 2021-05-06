package com.bpt.ui.view.finance.receivepayment;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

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
import com.bpt.entity.User;
import com.bpt.service.BankAccountService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractPaymentService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.shared.ui.combobox.FilteringMode;
import com.vaadin.server.VaadinSession;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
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

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ReceivePayMentWindow extends Window implements SelectContractAfter {

	private Button submitBtn;
	private TextField paymentRef;
	private ErpComboBox counterPartyBox;
	private TextField amount;
	private ComboBox currencyBox;
	private ErpComboBox bankBox;
	private ComboBox accountBox;
	private ComboBox modeBox;
	private DateField paymentDate;
	private ComboBox contractIdBox;
	private Button selectBtn;
	private TextField paymentParty;
	
	private ComboBox fxTypeBox;
	private TextField fxAmount;
	private TextField fxRate;
	
	private Letterofcredit lc;
	private TextField LCIdValueLabel = new TextField();

	private CompanyService companyService;
	private BankAccountService bankAccountService;
	private ItemService itemService;
	private ItemGroupService itemGroupService;
	private ContractPaymentService contractPaymentService;
	private ApplicationContext context;

	private BeanItemContainer<Contract> contractContainer;

	private BeanItemContainer<Item> itemContainer;
	private BeanItemContainer<BankAccount> accountValueContainer;
	@Autowired
	private ApplicationConfiguration appConfig;

	public ReceivePayMentWindow(@Autowired ApplicationContext context) {
		super();
		center();
		setCaption(StringConstants.Add_receive_payment);
		setModal(true);
		this.context = context;
		companyService = context.getBean(CompanyService.class);
		bankAccountService = context.getBean(BankAccountService.class);
		itemService = context.getBean(ItemService.class);
		contractPaymentService = context.getBean(ContractPaymentService.class);
		itemGroupService = context.getBean(ItemGroupService.class);
		appConfig = context.getBean(ApplicationConfiguration.class);
		initUI();
		initEvent();
	}

	private void initUI() {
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

	private GridLayout buidGrid() {
		GridLayout editGrid = new GridLayout(6, 5);
		editGrid.addStyleName("erp-form");
		editGrid.setSpacing(true);
		editGrid.setWidth("100%");

		Label paymentRefLabel = new Label(StringConstants.Payment_Ref);
		paymentRefLabel.addStyleName("erp-form-label");
		editGrid.addComponent(paymentRefLabel, 0, 0);
		paymentRef = new TextField();
		paymentRef.setRequired(true);
		paymentRef.addStyleName("erp-form-control");
		editGrid.addComponent(paymentRef, 1, 0);

		Label counterPartyLabel = new Label(StringConstants.COUNTER_PARTY);
		counterPartyLabel.addStyleName("erp-form-label");
		editGrid.addComponent(counterPartyLabel, 2, 0);
		counterPartyBox = new ErpComboBox();
		counterPartyBox.setRequired(true);
		counterPartyBox.setRequiredError("CounterParty can not be null");
		List<Company> CounterpartyValueList = companyService.findAll();
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		counterPartyBox.setContainerDataSource(CounterpartyValueContainer);
		counterPartyBox.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		counterPartyBox.setFilteringMode(FilteringMode.CONTAINS);
		counterPartyBox.setNullSelectionAllowed(false);
		counterPartyBox.addStyleName("erp-form-control");
		for (Company company : CounterpartyValueList) {
			counterPartyBox.setItemCaption(company, company.getCompanyCode() + " [" + company.getCompanyName() + "]");
		}
		editGrid.addComponent(counterPartyBox, 3, 0);

		Label amountLabel = new Label(StringConstants.AMOUNT);
		amountLabel.addStyleName("erp-form-label");
		editGrid.addComponent(amountLabel, 4, 0);
		amount = new TextField();
		amount.setRequiredError("Amount can not be null");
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
		currencyBox.setRequiredError("Currency can not be null");
		List<Item> currencyList = itemService.findByGroup(ItemConstants.GROUP_CURRENCY_TYPE);
		BeanItemContainer<Item> currencyContainer = new BeanItemContainer<Item>(Item.class);
		currencyContainer.addAll(currencyList);
		currencyBox.setContainerDataSource(currencyContainer);
		currencyBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		currencyBox.setItemCaptionPropertyId("name");
		currencyBox.setNullSelectionAllowed(false);
		currencyBox.addStyleName("erp-form-control");
		editGrid.addComponent(currencyBox, 1, 1);

		Label bankLabel = new Label(StringConstants.Bank);
		bankLabel.addStyleName("erp-form-label");
		editGrid.addComponent(bankLabel, 2, 1);
		bankBox = new ErpComboBox();
		bankBox.setRequired(true);
		bankBox.setRequiredError("Bank can not be null");
		bankBox.addStyleName("erp-form-control");
		editGrid.addComponent(bankBox, 3, 1);

		Company intLE = appConfig.getDefaultIntLE();
		List<Company> BankValueList = bankAccountService.findCompanyBank(intLE);
		BeanItemContainer<Company> BankValueContainer = new BeanItemContainer<Company>(Company.class);
		BankValueContainer.addAll(BankValueList);
		bankBox.setContainerDataSource(BankValueContainer);

		bankBox.setNullSelectionAllowed(false);

		Label accountLabel = new Label(StringConstants.USER_ACCOUNT);
		accountLabel.addStyleName("erp-form-label");
		editGrid.addComponent(accountLabel, 4, 1);
		accountBox = new ComboBox();
		accountBox.setRequired(true);
		accountBox.setRequiredError("Account can not be null");
		accountBox.setNullSelectionAllowed(false);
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
		paymentDate.setRequired(true);
		paymentDate.setRequiredError("Receive Date can not be null");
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
		selectBtn = new Button(StringConstants.Select);
		contractIdBox.addStyleName("erp-form-control");
		selectBtn.addStyleName("erp-btn erp-primary");
		selectLayout.addComponents(contractIdBox, selectBtn);
		editGrid.addComponent(selectLayout, 3, 2);

		Label LCIdLabel = new Label(StringConstants.LC_Reference);
		LCIdLabel.addStyleName("erp-form-label");
		editGrid.addComponent(LCIdLabel, 4, 2);

		// 不允许编辑，通过选择ContractRef来控制的
		LCIdValueLabel.addStyleName("erp-form-control");
		LCIdValueLabel.setEnabled(false);
		editGrid.addComponent(LCIdValueLabel, 5, 2);

		Label modeLabel = new Label(StringConstants.Mode);
		modeLabel.addStyleName("erp-form-label");
		editGrid.addComponent(modeLabel, 0, 3);
		modeBox = new ComboBox();
		modeBox.setRequired(true);
		modeBox.setRequiredError("Mode can not be null");
		List<Item> modeList = itemService.findByGroup(ItemConstants.Export_Payment_Type);
		itemContainer = new BeanItemContainer<Item>(Item.class);
		itemContainer.addAll(modeList);
		modeBox.setContainerDataSource(itemContainer);
		modeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		modeBox.setItemCaptionPropertyId("name");
		modeBox.setNullSelectionAllowed(false);
		modeBox.addStyleName("erp-form-control");
		editGrid.addComponent(modeBox, 1, 3);

		Label paymentPartyLabel = new Label(StringConstants.PAYMENT_PARTY);
		paymentPartyLabel.addStyleName("erp-form-label");
		editGrid.addComponent(paymentPartyLabel, 2, 3);
		paymentParty = new TextField();
		paymentParty.addStyleName("erp-form-control");
		editGrid.addComponent(paymentParty, 3, 3);
		
		Label fxTypeLabel = new Label(StringConstants.FX_TYPE);
		fxTypeLabel.addStyleName("erp-form-label");
		editGrid.addComponent(fxTypeLabel, 0, 4);
		fxTypeBox = new ComboBox();
		List<Item> fxTypeList = itemService.findByGroup(ItemConstants.GROUP_CURRENCY_TYPE);
		BeanItemContainer<Item> fxTypeContainer = new BeanItemContainer<Item>(Item.class);
		fxTypeContainer.addAll(currencyList);
		fxTypeBox.setContainerDataSource(fxTypeContainer);
		fxTypeBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		fxTypeBox.setItemCaptionPropertyId("name");
		fxTypeBox.setNullSelectionAllowed(true);
		fxTypeBox.addStyleName("erp-form-control");
		editGrid.addComponent(fxTypeBox, 1, 4);
		
		Label fxAmountLabel = new Label(StringConstants.FX_AMOUNT);
		fxAmountLabel.addStyleName("erp-form-label");
		editGrid.addComponent(fxAmountLabel, 2, 4);
		fxAmount = new TextField();
		fxAmount.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,2})?$",
				"The Amount is a BigDecimal and has 1-2 decimal places."));
		fxAmount.addStyleName("erp-form-control");
		editGrid.addComponent(fxAmount, 3, 4);
		
		Label fxRateLabel = new Label(StringConstants.FX_RATE);
		fxRateLabel.addStyleName("erp-form-label");
		editGrid.addComponent(fxRateLabel, 4, 4);
		fxRate = new TextField();
		fxRate.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,4})?$",
				"The Amount is a BigDecimal and has 1-4 decimal places."));
		fxRate.addStyleName("erp-form-control");
		editGrid.addComponent(fxRate, 5, 4);

		return editGrid;

	}

	private void initEvent() {
		counterPartyBox.addValueChangeListener(e1 -> {
			try {
				counterPartyBox.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException e2) {
				NotificationUtil.error(e2.getMessage());
				counterPartyBox.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}
		});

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

		currencyBox.addValueChangeListener(e1 -> {
			try {
				currencyBox.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException e2) {
				NotificationUtil.error(e2.getMessage());
				currencyBox.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}
		});

		bankBox.addValueChangeListener(e -> {
			try {
				bankBox.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException e2) {
				NotificationUtil.error(e2.getMessage());
				bankBox.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}

			accountValueContainer.removeAllItems();
			Company intLE = appConfig.getDefaultIntLE();
			List<BankAccount> accountValueList = bankAccountService.findByCompanyAndBank(intLE,
					(Company) bankBox.getValue());
			accountValueContainer.addAll(accountValueList);
		});

		paymentDate.addValueChangeListener(e1 -> {
			try {
				paymentDate.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException e2) {
				NotificationUtil.error(e2.getMessage());
				paymentDate.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}
		});

		accountBox.addValueChangeListener(e1 -> {
			try {
				accountBox.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException e2) {
				NotificationUtil.error(e2.getMessage());
				accountBox.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}
		});

		contractIdBox.addValueChangeListener(e1 -> {
			try {
				contractIdBox.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException e2) {
				NotificationUtil.error(e2.getMessage());
				contractIdBox.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}
		});

		modeBox.addValueChangeListener(e -> {
			try {
				modeBox.validate();
				submitBtn.setEnabled(true);
			} catch (InvalidValueException e2) {
				NotificationUtil.error(e2.getMessage());
				modeBox.setValidationVisible(true);
				submitBtn.setEnabled(false);
			}

			// mode控制L/C、Contract Ref
			if (modeBox.getValue() != null
					&& (modeBox.getValue().equals(ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_LC_AT_SIGHT.getItem())
							|| modeBox.getValue()
									.equals(ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_LC_90_DAYS_AFTER_SIGHT.getItem())
							|| modeBox.getValue()
									.equals(ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_LC_180_DAYS_AFTER_SIGHT
											.getItem())
							|| modeBox.getValue()
									.equals(ItemEnum.getInstance().EXPORT_PAYMENT_TYPE_DISCOUNTED.getItem()))) {

				contractIdBox.setRequired(true);
				contractIdBox.setRequiredError("Contract Ref can not be null, pleate Select");
				LCIdValueLabel.setRequired(true);
				LCIdValueLabel.setRequiredError("L/C Reference can not be null, pleate Select");
			} else {
				contractIdBox.setRequired(false);
				contractIdBox.setRequiredError(null);
				LCIdValueLabel.setRequired(false);
				LCIdValueLabel.setRequiredError(null);
			}

		});

		selectBtn.addClickListener(e -> {
			SelectContractWindow window = context.getBean(SelectContractWindow.class, this);
			window.setWidth("760px");
			UI.getCurrent().addWindow(window);
		});

		submitBtn.addClickListener(e -> {
			submitBtn.setEnabled(false);

			try {
				paymentRef.validate();
				counterPartyBox.validate();
				amount.validate();
				currencyBox.validate();
				bankBox.validate();
				accountBox.validate();
				paymentDate.validate();
				modeBox.validate();
				contractIdBox.validate();
				LCIdValueLabel.validate();
				fxRate.validate();
				fxAmount.validate();
			} catch (InvalidValueException e2) {
				NotificationUtil.error(e2.getMessage());
				paymentRef.setValidationVisible(true);
				counterPartyBox.setValidationVisible(true);
				amount.setValidationVisible(true);
				currencyBox.setValidationVisible(true);
				bankBox.setValidationVisible(true);
				accountBox.setValidationVisible(true);
				paymentDate.setValidationVisible(true);
				modeBox.setValidationVisible(true);
				contractIdBox.setValidationVisible(true);
				LCIdValueLabel.setValidationVisible(true);
				fxRate.setValidationVisible(true);
				fxAmount.setValidationVisible(true);
				
				submitBtn.setEnabled(true);

				return;
			}

			// 判断存在不？
			List<ContractPayment> payments = contractPaymentService
					.findReceivePaymentByAmount(new BigDecimal(amount.getValue()));
			if (payments.size() > 0) {
				submitBtn.setEnabled(true);
				UI.getCurrent()
						.addWindow(context.getBean(SameAmountConfirmWindow.class, ReceivePayMentWindow.this, payments));
			} else {
				receivePaymentSubmit();
			}
		});

	}

	private boolean existsSameAmountReceivePayment(BigDecimal paymentAmount) {
		return false;
	}

	public void receivePaymentSubmit() {
		ContractPayment contractPayment = new ContractPayment();

		contractPayment.setPaymentRef(paymentRef.getValue());

		contractPayment.setCounterparty((Company) counterPartyBox.getValue());

		if (!amount.getValue().equals(""))
			contractPayment.setAmount(new BigDecimal(amount.getValue()));

		contractPayment.setCurrency((Item) currencyBox.getValue());

		contractPayment.setBankAccount((BankAccount) accountBox.getValue());

		Item payRole = new Item();
		payRole.setId(ItemConstants.ITEM_PAYMENT_ROLE_DEBET);
		contractPayment.setPayRole(payRole);

		Item paymentStatus = new Item();
		paymentStatus.setId(ItemConstants.ITEM_PAYMENT_RECEIEVED);
		contractPayment.setPaymentStatus(paymentStatus);

		contractPayment.setCreateBy(getCurrentUser());

		contractPayment.setCreateTime(new Date());
		contractPayment.setPaymentDate(paymentDate.getValue());
		contractPayment.setLc(lc);

		contractPayment.setPaymentTerm((Item) modeBox.getValue());
		contractPayment.setFinacePaymentTerm((Item) modeBox.getValue());
		if (contractIdBox.getValue() != null)
			contractPayment.setContractId(((Contract) contractIdBox.getValue()).getId());
		contractPayment.setPaymentParty(paymentParty.getValue());
		
		if(fxTypeBox.getValue()!=null)
			contractPayment.setFxType((Item) fxTypeBox.getValue());
		if(!fxAmount.getValue().equals(""))
			contractPayment.setFxAmount(new BigDecimal(fxAmount.getValue()));
		if(!fxRate.getValue().equals(""))
			contractPayment.setFxRate(new BigDecimal(fxRate.getValue()));

		contractPaymentService.save(contractPayment);

		submitAfter();
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	@Override
	public void selectAfter(LcResourceMapping lcResourceMapping) {
		contractContainer.removeAllItems();
		contractContainer.addItem(lcResourceMapping.getResource().getContract());
		contractIdBox.setValue(lcResourceMapping.getResource().getContract());
		LCIdValueLabel.setValue(lcResourceMapping.getLetterofcredit().getLcReference());
		if (lcResourceMapping.getResource().getCounterpartyResource() != null)
			paymentRef.setValue(lcResourceMapping.getResource().getCounterpartyResource().getResourceRef());
		lc = lcResourceMapping.getLetterofcredit();

	}

	public void submitAfter() {
		close();
		UI.getCurrent().getNavigator().navigateTo(ReceivePayMent.RECEIVEPAYMENT_VIEW);
		ReceivePayMent receivePayMent = (ReceivePayMent) UI.getCurrent().getNavigator().getCurrentView();
		receivePayMent.refresh();

	}

}
