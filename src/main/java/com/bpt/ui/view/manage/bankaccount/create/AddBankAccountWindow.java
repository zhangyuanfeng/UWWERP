package com.bpt.ui.view.manage.bankaccount.create;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import com.bpt.entity.BankAccount;
import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.service.BankAccountService;
import com.bpt.service.CompanyService;
import com.bpt.service.ItemService;
import com.bpt.ui.view.manage.bankaccount.BankAccountManageView;
import com.bpt.util.NotificationUtil;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;

/**
 * @author 周昌旭 BankAccount 的新增编辑界面
 */
@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class AddBankAccountWindow extends Window {

	private ComboBox companyValue;
	private ComboBox bankValue;
	private TextField AccountValue;
	private TextField SwiftCodeValue;
	private TextField TransferBankValue;
	private ComboBox AccountCcyTypeValue;
	private ComboBox AccountTypeValue;
	private Button submit;
	private BankAccount bankAccount;
	private BeanItemContainer<Company> companyContainer;
	private BeanItemContainer<Company> bankaccountContainer;
	@Autowired
	private BankAccountService bankAccountService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;

	private AddBankAccount addBankAccount;

	public AddBankAccountWindow(AddBankAccount addBankAccount) {
		this.addBankAccount = addBankAccount;
	}

	@PostConstruct
	private void init() {
		initUI();
		initData();
		initEvent();
	}

	private void initEvent() {

		submit.addClickListener(e -> {
			submit.setEnabled(false);
			if (bankAccount == null) {
				bankAccount = new BankAccount();
			}

			if (companyValue.getValue() == null && addBankAccount.isFromCompany() == false) {
				NotificationUtil.error("Company can not be null.");
				submit.setEnabled(true);
				return;
			}
			if (bankValue.getValue() == null) {
				NotificationUtil.error("Bank can not be null.");
				submit.setEnabled(true);
				return;
			}

			if (AccountValue.getValue() == null || AccountValue.getValue().equals("")) {
				NotificationUtil.error("AccountNo can not be null.");
				submit.setEnabled(true);
				return;
			}

			if (SwiftCodeValue.getValue() == null || SwiftCodeValue.getValue().equals("")) {
				NotificationUtil.error("SwiftCode can not be null.");
				submit.setEnabled(true);
				return;
			}

			if (AccountCcyTypeValue.getValue() == null) {
				NotificationUtil.error("Account Currency Type can not be null.");
				submit.setEnabled(true);
				return;
			}

			if (AccountTypeValue.getValue() == null) {
				NotificationUtil.error("Account Type can not be null.");
				submit.setEnabled(true);
				return;
			}

			if (companyValue.getValue() != null)
				bankAccount.setCompany((Company) companyValue.getValue());

			if (bankValue.getValue() != null)
				bankAccount.setBank((Company) bankValue.getValue());

			if (AccountValue.getValue() != null)
				bankAccount.setAccountNo(AccountValue.getValue());

			if (SwiftCodeValue.getValue() != null)
				bankAccount.setSwiftCode(SwiftCodeValue.getValue());

			if (AccountCcyTypeValue.getValue() != null)
				bankAccount.setAccountCcyType((Item) AccountCcyTypeValue.getValue());

			if (AccountTypeValue.getValue() != null)
				bankAccount.setAccountType((Item) AccountTypeValue.getValue());
			
			if(TransferBankValue.getValue()!=null)
				bankAccount.setTransferBank(TransferBankValue.getValue());

			addBankAccount.submit(bankAccount);
			close();
		});

	}

	private void initData() {
		// 银行
		List<Company> banks = companyService.findByCompanyTypeId(ItemConstants.ITEM_BANK);
		bankaccountContainer.removeAllItems();
		bankaccountContainer.addAll(banks);
		// 所有的公司
		List<Company> companys = companyService.findActiveExcludeChinese();
		companyContainer.removeAllItems();
		companyContainer.addAll(companys);

		initEditBankAccount(addBankAccount.getBankAccount());
	}

	private void initUI() {
		setModal(true);
		center();
		setWidth("500");
		setCaption("New Bank Account");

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
		// 公司
		Label bankLabel = new Label(StringConstants.DEPARTMENT_COMPANY);
		bankLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(bankLabel, 0, 0);
		companyValue = new ComboBox();
		companyValue.addStyleName("erp-form-control");
		companyContainer = new BeanItemContainer<Company>(Company.class);
		companyValue.setContainerDataSource(companyContainer);
		companyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		companyValue.setItemCaptionPropertyId("companyCode");
		companyValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(companyValue, 1, 0);
		
		if(addBankAccount.isFromCompany()) {
			bankLabel.setVisible(false);
			companyValue.setVisible(false);
		}
		
		// 银行
		Label BankAccount = new Label(StringConstants.Bank);
		BankAccount.addStyleName("erp-form-label");
		gridLayout.addComponent(BankAccount, 0, 1);
		bankValue = new ComboBox();
		bankValue.addStyleName("erp-form-control");
		bankaccountContainer = new BeanItemContainer<Company>(Company.class);
		bankValue.setContainerDataSource(bankaccountContainer);
		bankValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		bankValue.setItemCaptionPropertyId("companyCode");
		bankValue.setNullSelectionAllowed(false);
		gridLayout.addComponent(bankValue, 1, 1);
		// 账号
		Label accountNo = new Label(StringConstants.Account_No);
		accountNo.addStyleName("erp-form-label");
		gridLayout.addComponent(accountNo, 0, 2);
		AccountValue = new TextField();
		AccountValue.addStyleName("erp-form-control");
		gridLayout.addComponent(AccountValue, 1, 2);

		// SwiftCode
		Label swiftCode = new Label(StringConstants.SwiftCode);
		swiftCode.addStyleName("erp-form-label");
		gridLayout.addComponent(swiftCode, 0, 3);
		SwiftCodeValue = new TextField();
		SwiftCodeValue.addStyleName("erp-form-control");

		gridLayout.addComponent(SwiftCodeValue, 1, 3);
		SwiftCodeValue.addValueChangeListener(e -> {
			try {
				SwiftCodeValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				SwiftCodeValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		ItemGroup bankAccountTypeValueGroup = new ItemGroup();
		bankAccountTypeValueGroup.setId(ItemConstants.Bank_Account_Type);
		List<Item> bankAccountValueList = itemService.findByItemGroup(bankAccountTypeValueGroup);

		List<Item> currencyTypes = new ArrayList<>();
		List<Item> accountTypes = new ArrayList<>();
		for (Item item : bankAccountValueList) {
			if (item.getName().contains("TR") || item.getName().contains("Current")) {
				accountTypes.add(item);
			} else {
				currencyTypes.add(item);
			}
		}

		// 账户币种类型
		Label accountCcyType = new Label(StringConstants.Currency);
		accountCcyType.addStyleName("erp-form-label");
		gridLayout.addComponent(accountCcyType, 0, 4);
		AccountCcyTypeValue = new ComboBox();
		AccountCcyTypeValue.addStyleName("erp-form-control");
		BeanItemContainer<Item> currencyValueContainer = new BeanItemContainer<Item>(Item.class);
		currencyValueContainer.addAll(currencyTypes);
		gridLayout.addComponent(AccountCcyTypeValue, 1, 4);
		AccountCcyTypeValue.setContainerDataSource(currencyValueContainer);
		AccountCcyTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		AccountCcyTypeValue.setItemCaptionPropertyId("name");
		AccountCcyTypeValue.setNullSelectionAllowed(false);

		// 账户类型
		Label accountType = new Label(StringConstants.Account_Type);
		accountType.addStyleName("erp-form-label");
		gridLayout.addComponent(accountType, 0, 5);
		AccountTypeValue = new ComboBox();
		AccountTypeValue.addStyleName("erp-form-control");
		BeanItemContainer<Item> accountTypeValueContainer = new BeanItemContainer<Item>(Item.class);
		accountTypeValueContainer.addAll(accountTypes);
		gridLayout.addComponent(AccountTypeValue, 1, 5);
		AccountTypeValue.setContainerDataSource(accountTypeValueContainer);
		AccountTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		AccountTypeValue.setItemCaptionPropertyId("name");
		AccountTypeValue.setNullSelectionAllowed(false);
		
		Label transeferBankLebel = new Label("中转行");
		transeferBankLebel.addStyleName("erp-form-label");
		gridLayout.addComponent(transeferBankLebel, 0, 6);
		TransferBankValue = new TextField();
		TransferBankValue.addStyleName("erp-form-control");
		gridLayout.addComponent(TransferBankValue, 1, 6);

		// 提交
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-dark");
		mainLayout.addComponent(submit);
		mainLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

	}

	private void initEditBankAccount(BankAccount bankAccount) {
		this.bankAccount = bankAccount;
		if (bankAccount.getCompany() != null) {
			companyValue.setValue(bankAccount.getCompany());
		}
		if (bankAccount.getBank() != null)
			bankValue.setValue(bankAccount.getBank());

		if (bankAccount.getAccountNo() != null)
			AccountValue.setValue(bankAccount.getAccountNo());

		if (bankAccount.getSwiftCode() != null)
			SwiftCodeValue.setValue(bankAccount.getSwiftCode());

		if (bankAccount.getAccountCcyType() != null)
			AccountCcyTypeValue.setValue(bankAccount.getAccountCcyType());

		if (bankAccount.getAccountType() != null)
			AccountTypeValue.setValue(bankAccount.getAccountType());
		
		if(bankAccount.getTransferBank()!=null)
			TransferBankValue.setValue(bankAccount.getTransferBank());

	}

}
