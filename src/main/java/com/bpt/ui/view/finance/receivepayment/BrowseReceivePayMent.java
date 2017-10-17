package com.bpt.ui.view.finance.receivepayment;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractPayment;
import com.bpt.service.ContractService;
import com.bpt.util.FormatUtil;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class BrowseReceivePayMent extends Window {

	private Label paymentRefValue;
	private Label counterPartyValue;
	private Label amountValue;
	private Label currencyValue;
	private Label bankValue;
	private Label accountValue;
	private Label paymentDateValue;
	private Label contractIdValue;
	private Label paymentParty;
	private Label createUserValue;
	private Label updateUserValue;

	@Autowired
	private ContractService contractService;

	public BrowseReceivePayMent() {

	}

	@PostConstruct
	public void init() {
		initUI();
	}

	public void initUI() {
		setWidth("1000px");
		center();
		setCaption(StringConstants.Browse_receive_payment);
		setModal(true);
		Panel panel = new Panel();

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);

		// 信息布局
		GridLayout grid = buidGrid();
		mainLayout.addComponent(grid);

		setContent(panel);

	}

	public GridLayout buidGrid() {
		GridLayout editGrid = new GridLayout(6, 4);
		editGrid.addStyleName("erp-form-view");
		editGrid.setWidth("100%");

		Label paymentRefLabel = new Label(StringConstants.Payment_Ref);
		paymentRefLabel.addStyleName("erp-control-label");
		editGrid.addComponent(paymentRefLabel, 0, 0);
		paymentRefValue = new Label();
		paymentRefValue.addStyleName("erp-form-control");
		editGrid.addComponent(paymentRefValue, 1, 0);

		Label counterPartyLabel = new Label(StringConstants.COUNTER_PARTY);
		counterPartyLabel.addStyleName("erp-control-label");
		editGrid.addComponent(counterPartyLabel, 2, 0);
		counterPartyValue = new Label();
		counterPartyValue.addStyleName("erp-form-control");
		editGrid.addComponent(counterPartyValue, 3, 0);

		Label amountLabel = new Label(StringConstants.AMOUNT);
		amountLabel.addStyleName("erp-control-label");
		editGrid.addComponent(amountLabel, 4, 0);
		amountValue = new Label();
		amountValue.addStyleName("erp-form-control");
		editGrid.addComponent(amountValue, 5, 0);

		Label currencyLabel = new Label(StringConstants.Currency);
		currencyLabel.addStyleName("erp-control-label");
		editGrid.addComponent(currencyLabel, 0, 1);
		currencyValue = new Label();
		currencyValue.addStyleName("erp-form-control");
		editGrid.addComponent(currencyValue, 1, 1);

		Label bankLabel = new Label(StringConstants.Bank);
		bankLabel.addStyleName("erp-control-label");
		editGrid.addComponent(bankLabel, 2, 1);
		bankValue = new Label();
		bankValue.addStyleName("erp-form-control");
		editGrid.addComponent(bankValue, 3, 1);

		Label accountLabel = new Label(StringConstants.USER_ACCOUNT);
		accountLabel.addStyleName("erp-control-label");
		editGrid.addComponent(accountLabel, 4, 1);
		accountValue = new Label();
		accountValue.addStyleName("erp-form-control");
		editGrid.addComponent(accountValue, 5, 1);

		Label paymentDateLabel = new Label(StringConstants.Payment_Date);
		paymentDateLabel.addStyleName("erp-control-label");
		editGrid.addComponent(paymentDateLabel, 0, 2);
		paymentDateValue = new Label();
		paymentDateValue.addStyleName("erp-form-control");
		editGrid.addComponent(paymentDateValue, 1, 2);

		Label createUserLabel = new Label(StringConstants.CREATE_USER);
		createUserLabel.addStyleName("erp-control-label");
		editGrid.addComponent(createUserLabel, 2, 2);
		createUserValue = new Label();
		createUserValue.addStyleName("erp-form-control");
		editGrid.addComponent(createUserValue, 3, 2);

		Label updateUserLabel = new Label(StringConstants.UPDATE_USER);
		updateUserLabel.addStyleName("erp-control-label");
		editGrid.addComponent(updateUserLabel, 4, 2);
		updateUserValue = new Label();
		updateUserValue.addStyleName("erp-form-control");
		editGrid.addComponent(updateUserValue, 5, 2);

		Label contractIdLabel = new Label(StringConstants.CONTRACT_REFERENCE);
		contractIdLabel.addStyleName("erp-control-label");
		editGrid.addComponent(contractIdLabel, 2, 3);
		contractIdValue = new Label();
		contractIdValue.addStyleName("erp-form-control");
		editGrid.addComponent(contractIdValue, 3, 3, 5, 3);


		Label paymentPartyLabel = new Label(StringConstants.PAYMENT_PARTY);
		paymentPartyLabel.addStyleName("erp-control-label");
		editGrid.addComponent(paymentPartyLabel, 0, 3);
		paymentParty = new Label();
		paymentParty.addStyleName("erp-form-control");
		editGrid.addComponent(paymentParty, 1, 3);
		return editGrid;

	}

	public void initData(ContractPayment contractPayment) {
		if (!contractPayment.getPaymentRef().equals(""))
			paymentRefValue.setValue(contractPayment.getPaymentRef());

		if (contractPayment.getCounterparty() != null)
			counterPartyValue.setValue(contractPayment.getCounterparty().getCompanyName());

		if (contractPayment.getAmount() != null)
			amountValue.setValue(FormatUtil.formatBigDecimal(contractPayment.getAmount()));

		if (contractPayment.getCurrency() != null)
			currencyValue.setValue(contractPayment.getCurrency().getName());

		if (contractPayment.getBankAccount() != null) {
			bankValue.setValue(contractPayment.getBankAccount().getBank().getCompanyName());
			accountValue.setValue(contractPayment.getBankAccount().getAccountNo());
		}

		if (contractPayment.getPaymentDate() != null)
			paymentDateValue.setValue(contractPayment.getPaymentDate().toString());

		if (contractPayment.getContractId() != null) {
			Contract contract = contractService.findById(contractPayment.getContractId());
			contractIdValue.setValue(contract.getContractId());
		}

		if (contractPayment.getCreateBy() != null) {
			createUserValue.setValue(contractPayment.getCreateBy().getName());
		}

		if (contractPayment.getUpdateBy() != null) {
			updateUserValue.setValue(contractPayment.getUpdateBy().getName());
		}
		if (contractPayment.getPaymentParty() != null)
			paymentParty.setValue(contractPayment.getPaymentParty());

	}
}
