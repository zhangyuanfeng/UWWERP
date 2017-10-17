package com.bpt.ui.view.manage.creditajust;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BankAccount;
import com.bpt.entity.BankCreditLimitAjust;
import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.service.BankAccountService;
import com.bpt.service.BankCreditLimitAjustService;
import com.bpt.service.CompanyService;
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
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class AddCreditAjustWindow extends Window {

	private ComboBox bankValue;
	private ComboBox bankAccountValue;
	private ComboBox BankCreditTypeValue;
	private TextField AmountValue;
	private ComboBox CurrencyValue;
	private DateField effectiveStartTimeValue;
	private DateField effectiveEndTimeValue;
	private Button submit;
	private BankCreditLimitAjust bankCreditLimitAjust;
	private BeanItemContainer<Company> bankContainer;
	private BeanItemContainer<BankAccount> bankaccountContainer;
	@Autowired
	private BankAccountService bankAccountService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private BankCreditLimitAjustService bankCreditLimitAjustService;
	@Autowired
	private CompanyService companyService;

	@PostConstruct
	private void init() {
		initUI();
		initData();
		initEvent();
	}

	private void initEvent() {
		bankValue.addValueChangeListener(e -> {
			if (bankValue.getValue() == null)
				return;
			Company bank = (Company) bankValue.getValue();
			List<BankAccount> bankAccounts = bankAccountService.findByBank(bank);
			bankaccountContainer.removeAllItems();
			bankaccountContainer.addAll(bankAccounts);
		});

		submit.addClickListener(e -> {
			submit.setEnabled(false);
			if (bankCreditLimitAjust == null) {
				bankCreditLimitAjust = new BankCreditLimitAjust();
			}

			if (bankAccountValue.getValue() == null) {
				NotificationUtil.error("Bank can not be null.");
				return;
			}

			if (BankCreditTypeValue.getValue() == null) {
				NotificationUtil.error("Bank Credit Type can not be null.");
				return;
			}

			if (AmountValue.getValue().equals("")) {
				NotificationUtil.error("Amount can not be null.");
				return;
			}

			if (CurrencyValue.getValue() == null) {
				NotificationUtil.error("Currency can not be null.");
				return;
			}

			if (effectiveStartTimeValue.getValue() == null) {
				NotificationUtil.error("Effective Start TimeValue can not be null.");
				return;
			}

			if (effectiveEndTimeValue.getValue() == null) {
				NotificationUtil.error("Effective End TimeValue can not be null.");
				return;
			}

			if (effectiveStartTimeValue.getValue().after(effectiveEndTimeValue.getValue())) {
				NotificationUtil.error("Effective End TimeValue not earlier than Effective Start TimeValue");
				return;
			}

			bankCreditLimitAjust.setBankaccount((BankAccount) bankAccountValue.getValue());

			if (BankCreditTypeValue.getValue() != null)
				bankCreditLimitAjust.setBankCreditType((Item) BankCreditTypeValue.getValue());

			if (AmountValue.getValue() != null)
				bankCreditLimitAjust.setAmount(new BigDecimal(AmountValue.getValue()));

			if (CurrencyValue.getValue() != null)
				bankCreditLimitAjust.setCurrencyId((Item) CurrencyValue.getValue());

			if (effectiveStartTimeValue.getValue() != null)
				bankCreditLimitAjust.setEffectiveStartTime(effectiveStartTimeValue.getValue());

			if (effectiveEndTimeValue.getValue() != null)
				bankCreditLimitAjust.setEffectiveEndTime(effectiveEndTimeValue.getValue());

			bankCreditLimitAjustService.save(bankCreditLimitAjust);

			commitAfter();
		});

	}

	private void initData() {
		List<Company> banks = companyService.findByCompanyTypeId(ItemConstants.ITEM_BANK);
		bankContainer.removeAllItems();
		bankContainer.addAll(banks);
	}

	private void initUI() {
		setModal(true);
		center();
		setWidth("500");
		setCaption(StringConstants.Bank_Credit_Limit_Ajust);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		setContent(mainLayout);

		// 表单布局
		GridLayout gridLayout = new GridLayout(2, 7);
		gridLayout.addStyleName("erp-form");
		mainLayout.addComponents(gridLayout);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		Label bankLabel = new Label(StringConstants.Bank);
		bankLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(bankLabel, 0, 0);
		bankValue = new ComboBox();
		bankValue.addStyleName("erp-form-control");
		bankContainer = new BeanItemContainer<Company>(Company.class);
		bankValue.setContainerDataSource(bankContainer);
		bankValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		bankValue.setItemCaptionPropertyId("companyCode");
		bankValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(bankValue, 1, 0);

		bankValue.addValueChangeListener(e -> {
			try {
				bankValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				bankValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		Label BankAccount = new Label(StringConstants.Account_No);
		BankAccount.addStyleName("erp-form-label");
		gridLayout.addComponent(BankAccount, 0, 1);
		bankAccountValue = new ComboBox();
		bankAccountValue.addStyleName("erp-form-control");
		List<BankAccount> bankaccountList = bankAccountService.findAll();
		bankaccountContainer = new BeanItemContainer<BankAccount>(BankAccount.class);
		bankaccountContainer.addAll(bankaccountList);
		bankAccountValue.setContainerDataSource(bankaccountContainer);
		bankAccountValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		bankAccountValue.setItemCaptionPropertyId("accountNo");
		bankAccountValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(bankAccountValue, 1, 1);

		bankAccountValue.addValueChangeListener(e -> {
			try {
				bankAccountValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				bankAccountValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		Label BankCreditType = new Label(StringConstants.Bank_Credit_Type);
		BankCreditType.addStyleName("erp-form-label");
		gridLayout.addComponent(BankCreditType, 0, 2);
		BankCreditTypeValue = new ComboBox();
		BankCreditTypeValue.addStyleName("erp-form-control");
		ItemGroup CreditTypeValueGroup = new ItemGroup();
		CreditTypeValueGroup.setId(ItemConstants.GROUP_Bank_Credit_Type);
		List<Item> CreditTypeValueList = itemService.findByItemGroup(CreditTypeValueGroup);
		BeanItemContainer<Item> CreditTypeValueContainer = new BeanItemContainer<Item>(Item.class);
		CreditTypeValueContainer.addAll(CreditTypeValueList);
		BankCreditTypeValue.setContainerDataSource(CreditTypeValueContainer);
		BankCreditTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		BankCreditTypeValue.setItemCaptionPropertyId("name");
		BankCreditTypeValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(BankCreditTypeValue, 1, 2);

		BankCreditTypeValue.addValueChangeListener(e -> {
			try {
				BankCreditTypeValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				BankCreditTypeValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		Label Amount = new Label(StringConstants.AMOUNT);
		Amount.addStyleName("erp-form-label");
		gridLayout.addComponent(Amount, 0, 3);
		AmountValue = new TextField();
		AmountValue.addStyleName("erp-form-control");
		AmountValue.addValidator(
				new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$", "The Amount is a BigDecimal and has 1-3 decimal places."));

		gridLayout.addComponent(AmountValue, 1, 3);
		AmountValue.addValueChangeListener(e -> {
			try {
				String value = AmountValue.getValue();
				String newstr = AmountValue.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					AmountValue.setValue(newstr);
					return;
				}
				
				AmountValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				AmountValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		Label Currency = new Label(StringConstants.Currency);
		Currency.addStyleName("erp-form-label");
		gridLayout.addComponent(Currency, 0, 4);
		CurrencyValue = new ComboBox();
		CurrencyValue.addStyleName("erp-form-control");
		ItemGroup currencyValueGroup = new ItemGroup();
		currencyValueGroup.setId(ItemConstants.GROUP_CURRENCY_TYPE);
		List<Item> currencyValueList = itemService.findByItemGroup(currencyValueGroup);
		BeanItemContainer<Item> currencyValueContainer = new BeanItemContainer<Item>(Item.class);
		currencyValueContainer.addAll(currencyValueList);
		gridLayout.addComponent(CurrencyValue, 1, 4);
		CurrencyValue.setContainerDataSource(currencyValueContainer);
		CurrencyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		CurrencyValue.setItemCaptionPropertyId("name");
		CurrencyValue.setNullSelectionAllowed(false);

		CurrencyValue.addValueChangeListener(e -> {
			try {
				CurrencyValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				CurrencyValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		Label startTime = new Label(StringConstants.Effective_Start_Time);
		startTime.addStyleName("erp-form-label");
		gridLayout.addComponent(startTime, 0, 5);
		effectiveStartTimeValue = new DateField();
		gridLayout.addComponent(effectiveStartTimeValue, 1, 5);
		effectiveStartTimeValue.addStyleName("erp-form-control");
		effectiveStartTimeValue.setDateFormat("yyyy-MM-dd");
		effectiveStartTimeValue.setRangeStart(new Date());

		effectiveStartTimeValue.addValueChangeListener(e -> {
			try {
				effectiveStartTimeValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				effectiveStartTimeValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		Label endTime = new Label(StringConstants.Effective_End_Time);
		endTime.addStyleName("erp-form-label");
		gridLayout.addComponent(endTime, 0, 6);
		effectiveEndTimeValue = new DateField();
		gridLayout.addComponent(effectiveEndTimeValue, 1, 6);
		effectiveEndTimeValue.addStyleName("erp-form-control");
		effectiveEndTimeValue.setDateFormat("yyyy-MM-dd");
		
		effectiveEndTimeValue.addValueChangeListener(e -> {
			try {
				Calendar cal = Calendar.getInstance();
				cal.setTime(effectiveStartTimeValue.getValue());
				cal.add(Calendar.DATE, 1);
				effectiveEndTimeValue.setRangeStart(cal.getTime());
				effectiveEndTimeValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				effectiveEndTimeValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		// 提交
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

	}

	// 提交后关闭
	public void commitAfter() {
		close();
		UI.getCurrent().getNavigator().navigateTo(CreditAjustManageView.CREDIT_AJUST_MANAGE_VIEW);
		CreditAjustManageView view = (CreditAjustManageView) UI.getCurrent().getNavigator().getCurrentView();
		view.updateData();
	}

	public void initEditCreditAjustData(BankCreditLimitAjust bankCreditLimitAjust) {
		this.bankCreditLimitAjust = bankCreditLimitAjust;
		if (bankCreditLimitAjust.getBankaccount() != null) {
			bankValue.setValue(bankCreditLimitAjust.getBankaccount().getBank());
			bankAccountValue.setValue(bankCreditLimitAjust.getBankaccount());
		}

		if (bankCreditLimitAjust.getBankCreditType() != null)
			BankCreditTypeValue.setValue(bankCreditLimitAjust.getBankCreditType());

		if (bankCreditLimitAjust.getAmount() != null)
			AmountValue.setValue(bankCreditLimitAjust.getAmount().toString());

		if (bankCreditLimitAjust.getCurrencyId() != null)
			CurrencyValue.setValue(bankCreditLimitAjust.getCurrencyId());

		if (bankCreditLimitAjust.getEffectiveStartTime() != null)
			effectiveStartTimeValue.setValue(bankCreditLimitAjust.getEffectiveStartTime());

		if (bankCreditLimitAjust.getEffectiveEndTime() != null)
			effectiveEndTimeValue.setValue(bankCreditLimitAjust.getEffectiveEndTime());
	}

}
