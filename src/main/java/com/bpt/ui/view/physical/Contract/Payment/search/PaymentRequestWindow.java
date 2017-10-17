package com.bpt.ui.view.physical.Contract.Payment.search;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.UserService;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class PaymentRequestWindow extends Window {

	private ComboBox settlementPartyValue;
	private DateField receiveingDateValue;
	private TextField contractRefValue;
	private TextField resourceRefValue;
	private ComboBox operationUserValue;
	private ComboBox inputUserValue;
	private BeanItemContainer<Company> settlementPartyContainer;
	private BeanItemContainer<User> inputUserContainer;
	private BeanItemContainer<User> operationUserContainer;
	private Button sumbit;
	private PaymentSearch panel;

	@Autowired
	private UserService userService;
	@Autowired
	private CompanyService companyService;
	private PaymentRequest paymentRequest;

	public PaymentRequestWindow(PaymentSearch panel) {
		this.panel = panel;
	}

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
		initData();
	}

	private void initData() {

		// 结算方
		settlementPartyContainer.addAll(companyService.findActiveExcludeChinese());

		// 业务员
		List<User> users = userService.findByIsActived(true);
		operationUserContainer.addAll(users);
		for (User user : users) {
			operationUserValue.setItemCaption(user, user.getLastname() + user.getFirstname());
		}

		// 录入员
		inputUserContainer.addAll(users);
		for (User user : users) {
			inputUserValue.setItemCaption(user, user.getLastname() + user.getFirstname());
		}

		// 获取已有的查询条件
		paymentRequest = panel.getPaymentRequest();

		settlementPartyValue.setValue(paymentRequest.getSettleParty());
		receiveingDateValue.setValue(paymentRequest.getReceivingDate());
		if (paymentRequest.getConractRef() != null)
			contractRefValue.setValue(paymentRequest.getConractRef());
		if (paymentRequest.getResourceRef() != null)
			resourceRefValue.setValue(paymentRequest.getResourceRef());
		operationUserValue.setValue(paymentRequest.getOperationUser());
		inputUserValue.setValue(paymentRequest.getInputUser());
	}

	private void initEvent() {
		sumbit.addClickListener(e -> {

			if (!contractRefValue.getValue().trim().equals(""))
				paymentRequest.setConractRef(contractRefValue.getValue());
			else
				paymentRequest.setConractRef(null);

			if (!resourceRefValue.getValue().trim().equals(""))
				paymentRequest.setResourceRef(resourceRefValue.getValue());
			else
				paymentRequest.setResourceRef(null);

			if (settlementPartyValue.getValue() != null)
				paymentRequest.setSettleParty((Company) settlementPartyValue.getValue());
			else
				paymentRequest.setSettleParty(null);

			if (receiveingDateValue.getValue() != null)
				paymentRequest.setReceivingDate(receiveingDateValue.getValue());
			else
				paymentRequest.setReceivingDate(null);

			if (operationUserValue.getValue() != null)
				paymentRequest.setOperationUser((User) operationUserValue.getValue());
			else
				paymentRequest.setOperationUser(null);

			if (inputUserValue.getValue() != null)
				paymentRequest.setInputUser((User) inputUserValue.getValue());
			else
				paymentRequest.setInputUser(null);

			panel.updateData();

			close();
		});

	}

	private void initUI() {
		setModal(true);
		center();
		setWidth("800px");
		setCaption(StringConstants.Set_Condition);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		setContent(mainLayout);

		GridLayout gridLayout = buildInput();
		mainLayout.addComponent(gridLayout);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		sumbit = new Button(StringConstants.SUBMIT);
		sumbit.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(sumbit);
		mainLayout.setComponentAlignment(sumbit, Alignment.MIDDLE_CENTER);
	}

	private GridLayout buildInput() {
		GridLayout gridLayout = new GridLayout(4, 3);
		gridLayout.addStyleName("erp-form");
		// 结算方
		Label settlementPartyLabel = new Label(StringConstants.SETTLEMENT_PARTY);
		gridLayout.addComponent(settlementPartyLabel, 0, 0);
		settlementPartyValue = new ComboBox();
		settlementPartyContainer = new BeanItemContainer<Company>(Company.class);
		settlementPartyValue.setContainerDataSource(settlementPartyContainer);
		settlementPartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		settlementPartyValue.setItemCaptionPropertyId("companyCode");
		gridLayout.addComponent(settlementPartyValue, 1, 0);

		// 收款日期
		Label receiveingDateLabel = new Label(StringConstants.RECEIVING_DATE);
		gridLayout.addComponent(receiveingDateLabel, 2, 0);
		receiveingDateValue = new DateField();
		gridLayout.addComponent(receiveingDateValue, 3, 0);

		// 合同号
		Label contractRefLabel = new Label(StringConstants.CONTRACT_REF);
		gridLayout.addComponent(contractRefLabel, 0, 1);
		contractRefValue = new TextField();
		gridLayout.addComponent(contractRefValue, 1, 1);

		// 资源号
		Label resourceRefLabel = new Label(StringConstants.RESOURCE_REF);
		gridLayout.addComponent(resourceRefLabel, 2, 1);
		resourceRefValue = new TextField();
		gridLayout.addComponent(resourceRefValue, 3, 1);

		// 业务员
		Label operationUserLabel = new Label(StringConstants.OPERATION_USER);
		gridLayout.addComponent(operationUserLabel, 0, 2);
		operationUserValue = new ComboBox();
		operationUserContainer = new BeanItemContainer<User>(User.class);
		operationUserValue.setContainerDataSource(operationUserContainer);
		operationUserValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		gridLayout.addComponent(operationUserValue, 1, 2);

		// 录入人员
		Label inputUserLabel = new Label(StringConstants.INPUT_USER);
		gridLayout.addComponent(inputUserLabel, 2, 2);
		inputUserValue = new ComboBox();
		inputUserContainer = new BeanItemContainer<User>(User.class);
		inputUserValue.setContainerDataSource(inputUserContainer);
		inputUserValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		gridLayout.addComponent(inputUserValue, 3, 2);

		return gridLayout;
	}
}
