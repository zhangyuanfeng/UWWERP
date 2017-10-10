package com.bpt.ui.view.physical.Contract.Invoice.search;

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
public class InvoiceRequestWindow extends Window {

	@Autowired
	private UserService userService;
	@Autowired
	private CompanyService companyService;

	private TextField contractRefValue;
	private TextField resourceRefValue;
	private TextField invoiceRefValue;
	private ComboBox counterPartyValue;
	private ComboBox operationUserValue;
	private DateField applyDateFromValue;
	private DateField applyDateToValue;
	private DateField effectiveDateFromValue;
	private DateField effectiveDateToValue;

	private BeanItemContainer<Company> counterPartyContainer;
	private BeanItemContainer<User> operationUserContainer;

	private Button sumbit;

	private InvoiceRequest invoiceRequest;
	private InvoiceSearch invoiceSearch;

	public InvoiceRequestWindow(InvoiceSearch invoiceSearch) {
		this.invoiceSearch = invoiceSearch;
	}

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
		initData();
	}

	private void initData() {
		// 合同方
		counterPartyContainer.addAll(companyService.findActiveExcludeChinese());

		// 业务员
		List<User> users = userService.findByIsActived(true);
		operationUserContainer.addAll(users);
		for (User user : users) {
			operationUserValue.setItemCaption(user, user.getLastname() + user.getFirstname());
		}

		// 获取已有的查询条件
		invoiceRequest = invoiceSearch.getInvoiceRequest();

		if (invoiceRequest.getContractRef() != null)
			contractRefValue.setValue(invoiceRequest.getContractRef());

		if (invoiceRequest.getResourceRef() != null)
			resourceRefValue.setValue(invoiceRequest.getResourceRef());

		if (invoiceRequest.getInvoiceRef() != null)
			invoiceRefValue.setValue(invoiceRequest.getInvoiceRef());

		counterPartyValue.setValue(invoiceRequest.getCounterParty());

		applyDateFromValue.setValue(invoiceRequest.getApplyDateFrom());

		applyDateToValue.setValue(invoiceRequest.getApplyDateTo());

		effectiveDateFromValue.setValue(invoiceRequest.getEffectiveDateFrom());

		effectiveDateToValue.setValue(invoiceRequest.getEffectiveDateTo());

		operationUserValue.setValue(invoiceRequest.getOperationUser());

	}

	private void initEvent() {
		sumbit.addClickListener(e -> {

			if (!contractRefValue.getValue().trim().equals(""))
				invoiceRequest.setContractRef(contractRefValue.getValue());
			else
				invoiceRequest.setContractRef(null);

			if (!resourceRefValue.getValue().trim().equals(""))
				invoiceRequest.setResourceRef(resourceRefValue.getValue());
			else
				invoiceRequest.setResourceRef(null);

			if (!invoiceRefValue.getValue().trim().equals(""))
				invoiceRequest.setInvoiceRef(invoiceRefValue.getValue());
			else
				invoiceRequest.setInvoiceRef(null);

			if (counterPartyValue.getValue() != null)
				invoiceRequest.setCounterParty((Company) counterPartyValue.getValue());
			else
				invoiceRequest.setCounterParty(null);

			if (applyDateFromValue.getValue() != null)
				invoiceRequest.setApplyDateFrom(applyDateFromValue.getValue());
			else
				invoiceRequest.setApplyDateFrom(null);

			if (applyDateToValue.getValue() != null)
				invoiceRequest.setApplyDateTo(applyDateToValue.getValue());
			else
				invoiceRequest.setApplyDateTo(null);

			if (effectiveDateFromValue.getValue() != null)
				invoiceRequest.setEffectiveDateFrom(effectiveDateFromValue.getValue());
			else
				invoiceRequest.setEffectiveDateFrom(null);

			if (effectiveDateToValue.getValue() != null)
				invoiceRequest.setEffectiveDateTo(effectiveDateToValue.getValue());
			else
				invoiceRequest.setEffectiveDateTo(null);

			if (operationUserValue.getValue() != null)
				invoiceRequest.setOperationUser((User) operationUserValue.getValue());
			else
				invoiceRequest.setOperationUser(null);

			invoiceSearch.updateData();

			close();
		});
	}

	private void initUI() {
		setModal(true);
		center();
		setWidth("1000px");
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
		GridLayout gridLayout = new GridLayout(6, 3);
		gridLayout.addStyleName("erp-form");

		// 资源号
		Label resourceRefLabel = new Label(StringConstants.RESOURCE_REF);
		gridLayout.addComponent(resourceRefLabel, 0, 0);
		resourceRefValue = new TextField();
		gridLayout.addComponent(resourceRefValue, 1, 0);

		// 合同号
		Label contractRefLabel = new Label(StringConstants.CONTRACT_REF);
		gridLayout.addComponent(contractRefLabel, 2, 0);
		contractRefValue = new TextField();
		gridLayout.addComponent(contractRefValue, 3, 0);

		// 发票号
		Label invoiceRefLabel = new Label(StringConstants.INVOICE_REF);
		gridLayout.addComponent(invoiceRefLabel, 4, 0);
		invoiceRefValue = new TextField();
		gridLayout.addComponent(invoiceRefValue, 5, 0);

		// 合同方
		Label counterPartyLabel = new Label(StringConstants.COUNTER_PARTY);
		gridLayout.addComponent(counterPartyLabel, 0, 1);
		counterPartyValue = new ComboBox();
		counterPartyContainer = new BeanItemContainer<Company>(Company.class);
		counterPartyValue.setContainerDataSource(counterPartyContainer);
		counterPartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		counterPartyValue.setItemCaptionPropertyId("companyCode");
		gridLayout.addComponent(counterPartyValue, 1, 1);

		// 申请日期From
		Label applyDateFromLabel = new Label(StringConstants.APPLY_DATE_FROM);
		gridLayout.addComponent(applyDateFromLabel, 2, 1);
		applyDateFromValue = new DateField();
		gridLayout.addComponent(applyDateFromValue, 3, 1);

		// 申请日期To
		Label applyDateToLabel = new Label(StringConstants.APPLY_DATE_TO);
		gridLayout.addComponent(applyDateToLabel, 4, 1);
		applyDateToValue = new DateField();
		gridLayout.addComponent(applyDateToValue, 5, 1);

		// 生效日期From
		Label effectiveDateFromLabel = new Label(StringConstants.EFFECTIVE_DATE_FROM);
		gridLayout.addComponent(effectiveDateFromLabel, 0, 2);
		effectiveDateFromValue = new DateField();
		gridLayout.addComponent(effectiveDateFromValue, 1, 2);

		// 生效日期To
		Label effectiveDateToLabel = new Label(StringConstants.EFFECTIVE_DATE_TO);
		gridLayout.addComponent(effectiveDateToLabel, 2, 2);
		effectiveDateToValue = new DateField();
		gridLayout.addComponent(effectiveDateToValue, 3, 2);

		// 业务员
		Label operationUserLabel = new Label(StringConstants.OPERATION_USER);
		gridLayout.addComponent(operationUserLabel, 4, 2);
		operationUserValue = new ComboBox();
		operationUserContainer = new BeanItemContainer<User>(User.class);
		operationUserValue.setContainerDataSource(operationUserContainer);
		operationUserValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		gridLayout.addComponent(operationUserValue, 5, 2);

		return gridLayout;
	}
}
