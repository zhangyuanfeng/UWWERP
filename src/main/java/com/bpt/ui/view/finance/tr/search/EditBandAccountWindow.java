package com.bpt.ui.view.finance.tr.search;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.entity.BankAccount;
import com.bpt.entity.Company;
import com.bpt.entity.TrustReceipt;
import com.bpt.service.BankAccountService;
import com.bpt.service.CompanyService;
import com.bpt.service.TrustReceiptService;
import com.bpt.util.NotificationUtil;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class EditBandAccountWindow extends Window {

	private ComboBox bankComboBox;
	private ComboBox accountComboBox;

	@Autowired
	private CompanyService companyService;
	@Autowired
	private BankAccountService bankAccountService;
	@Autowired
	private TrustReceiptService trustReceiptService;
	@Autowired
	private ApplicationConfiguration applicationConfiguration;

	private BeanItemContainer<BankAccount> accountContainer;
	private BeanItemContainer<Company> bankContainer;

	private TrustReceipt trustReceipt;

	public EditBandAccountWindow(TrustReceipt trustReceipt) {
		this.trustReceipt = trustReceipt;
	}

	@PostConstruct
	private void init() {
		initUI();
		initData();
	}

	private void initData() {
		
		//查询出PSU公司
		Company company = applicationConfiguration.getDefaultIntLE();
		
		// 将PSU下的银行设置可选择的银行
		List<Company> banks = bankAccountService.findCompanyBank(company);
		bankContainer.addAll(banks);

		// 设置银行和帐号
		if (trustReceipt.getBankAccount() != null) {
			bankComboBox.setValue(trustReceipt.getBankAccount().getBank());
			accountComboBox.setValue(trustReceipt.getBankAccount());
		}
	}

	private void initUI() {
		setWidth("400px");
		setCaption("Edit BankAccount Info");
		center();
		setModal(true);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);

		GridLayout gridLayout = new GridLayout(2, 2);
		gridLayout.setWidth("100%");
		gridLayout.addStyleName("erp-form");
		gridLayout.setSpacing(true);
		gridLayout.setColumnExpandRatio(0, 1);
		gridLayout.setColumnExpandRatio(1, 3);

		mainLayout.addComponent(gridLayout);

		// Bank
		Label bankLable = new Label(StringConstants.Bank);
		gridLayout.addComponent(bankLable, 0, 0);

		bankComboBox = buildBankComboBox();
		gridLayout.addComponent(bankComboBox, 1, 0);

		// Account
		Label accountLable = new Label(StringConstants.ACCOUNT);
		gridLayout.addComponent(accountLable, 0, 1);

		accountComboBox = buildAccountComboBox();
		gridLayout.addComponent(accountComboBox, 1, 1);

		Button button = buildSaveButton();
		mainLayout.addComponent(button);
		mainLayout.setComponentAlignment(button, Alignment.MIDDLE_CENTER);
	}

	private Button buildSaveButton() {
		Button saveButton = new Button(StringConstants.SAVE);

		saveButton.addStyleName("erp-btn erp-dark");
		saveButton.setWidth("100%");
		saveButton.addClickListener((e) -> {
			if (bankComboBox.getValue() == null) {
				NotificationUtil.error("Please Select the Bank!");
				return;
			}

			if (accountComboBox.getValue() == null) {
				NotificationUtil.error("Please Select the Account!");
				return;
			}
			BankAccount bankAccount = (BankAccount) accountComboBox.getValue();
			trustReceipt.setBankAccount(bankAccount);
			trustReceiptService.save(trustReceipt);

			close();
		});

		return saveButton;
	}

	private ComboBox buildAccountComboBox() {
		ComboBox comboBox = new ComboBox();
		comboBox.setWidth("100%");
		accountContainer = new BeanItemContainer<BankAccount>(BankAccount.class);
		comboBox.setContainerDataSource(accountContainer);
		comboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		comboBox.setItemCaptionPropertyId("accountNo");

		return comboBox;
	}

	private ComboBox buildBankComboBox() {
		ComboBox comboBox = new ComboBox();
		comboBox.setWidth("100%");
		bankContainer = new BeanItemContainer<Company>(Company.class);
		comboBox.setContainerDataSource(bankContainer);
		comboBox.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		comboBox.setItemCaptionPropertyId("companyCode");

		comboBox.addValueChangeListener((e) -> {
			accountComboBox.setValue(null);
			accountContainer.removeAllItems();
			if (comboBox.getValue() == null) {
				return;
			}

			Company bank = (Company) comboBox.getValue();
			List<BankAccount> bankAccounts = bankAccountService.findByBank(bank);
			accountContainer.addAll(bankAccounts);
		});
		return comboBox;
	}

}
