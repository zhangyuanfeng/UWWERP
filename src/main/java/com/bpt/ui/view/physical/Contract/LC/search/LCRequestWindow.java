package com.bpt.ui.view.physical.Contract.LC.search;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.BankAccount;
import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.UserService;
import com.bpt.ui.view.physical.Contract.Payment.search.PaymentRequest;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.TextField;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class LCRequestWindow extends Window {

	private TextField resourceRefValue;
	private TextField contractRefValue;
	private ComboBox operationUserValue;
	private DateField issuingDateFromValue;
	private DateField issuingDateToValue;
	private DateField dueDateValue;
	private TextField lcNoValue;
	private TextField commodityValue;
	private ComboBox counterPartyValue;
	private ComboBox groupValue;

	private ComboBox issuingBankValue;
	private ComboBox statusValue;

	private BeanItemContainer<Company> counterPartyContainer;
	private BeanItemContainer<User> operationUserContainer;
	private BeanItemContainer<CompanyTeam> groupContainer;
	private Button sumbit;

	private LCRequest lcRequest;
	private LCPanel panel;

	@Autowired
	private UserService userService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private CompanyTeamService companyTeamService;

	public LCRequestWindow(LCPanel panel) {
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
		counterPartyContainer.addAll(companyService.findAll());

		// 业务员
		List<User> users = userService.findByIsActived(true);
		operationUserContainer.addAll(users);
		for (User user : users) {
			operationUserValue.setItemCaption(user, user.getLastname() + user.getFirstname());
		}

		// Group
		groupContainer.addAll(companyTeamService.findAll());

		// 获取已有的查询条件
		lcRequest = panel.getLcRequest();
		if (lcRequest.getLcNo() != null)
			lcNoValue.setValue(lcRequest.getLcNo());
		if (lcRequest.getCommodity() != null)
			commodityValue.setValue(lcRequest.getCommodity());
		 if (lcRequest.getConractRef() != null)
			 contractRefValue.setValue(lcRequest.getConractRef());
		 if (lcRequest.getResourceRef() != null)
			 resourceRefValue.setValue(lcRequest.getResourceRef());
		 operationUserValue.setValue(lcRequest.getOperationUser());
		 counterPartyValue.setValue(lcRequest.getCounterParty());
		 dueDateValue.setValue(lcRequest.getDueDate());
		 issuingDateFromValue.setValue(lcRequest.getIssuingDateFrom());
		 issuingDateToValue.setValue(lcRequest.getIssuingDateTo());
		 
//		 groupValue.setValue(lcRequest.getGroup());
	}

	private void initEvent() {
		sumbit.addClickListener(e -> {

			if (!resourceRefValue.getValue().trim().equals(""))
				lcRequest.setResourceRef(resourceRefValue.getValue());
			else
				lcRequest.setResourceRef(null);
			
			if (!contractRefValue.getValue().trim().equals(""))
				lcRequest.setConractRef(contractRefValue.getValue());
			else
				lcRequest.setConractRef(null);
			
			if (operationUserValue.getValue() != null)
				lcRequest.setOperationUser((User) operationUserValue.getValue());
			else
				lcRequest.setOperationUser(null);

			if (dueDateValue.getValue() != null)
				lcRequest.setDueDate(dueDateValue.getValue());
			else
				lcRequest.setDueDate(null);
			
			if (issuingDateFromValue != null)
				lcRequest.setIssuingDateFrom(issuingDateFromValue.getValue());
			else
				lcRequest.setIssuingDateFrom(null);
			if (issuingDateToValue != null)
				lcRequest.setIssuingDateTo(issuingDateToValue.getValue());
			else
				lcRequest.setIssuingDateTo(null);
			

			if (lcNoValue.getValue() != null)
				lcRequest.setLcNo(lcNoValue.getValue());
			else
				lcRequest.setLcNo(null);

			if (commodityValue.getValue() != null)
				lcRequest.setCommodity(commodityValue.getValue());
			else
				lcRequest.setCommodity(null);


			if (counterPartyValue.getValue() != null)
				lcRequest.setCounterParty((Company) counterPartyValue.getValue());
			else
				lcRequest.setCounterParty(null);


			panel.updateData();

			close();
		});

	}

	private void initUI() {
		setModal(true);
		center();
		setWidth("1000px");
		setCaption("Set Search Condition");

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

		groupContainer = new BeanItemContainer<CompanyTeam>(CompanyTeam.class);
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
		// 业务员
		Label operationUserLabel = new Label(StringConstants.OPERATION_USER);
		gridLayout.addComponent(operationUserLabel, 4, 0);
		operationUserValue = new ComboBox();
		operationUserContainer = new BeanItemContainer<User>(User.class);
		operationUserValue.setContainerDataSource(operationUserContainer);
		operationUserValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		gridLayout.addComponent(operationUserValue, 5, 0);
		// 最迟付款日期
		Label dueDateLabel = new Label(StringConstants.DUE_DATE);
		gridLayout.addComponent(dueDateLabel, 0, 1);
		dueDateValue = new DateField();
		gridLayout.addComponent(dueDateValue, 1, 1);
		// 信用证状态

		// 开证日期From
		Label applyDateFromLabel = new Label(StringConstants.issuingDateFrom);
		gridLayout.addComponent(applyDateFromLabel, 2, 1);
		issuingDateFromValue = new DateField();
		gridLayout.addComponent(issuingDateFromValue, 3, 1);

		// 开证日期To
		Label applyDateToLabel = new Label(StringConstants.issuingDateTo);
		gridLayout.addComponent(applyDateToLabel, 4, 1);
		issuingDateToValue = new DateField();
		gridLayout.addComponent(issuingDateToValue, 5, 1);

		// lc No.
		Label lcNoLabel = new Label("L/C NO.");
		gridLayout.addComponent(lcNoLabel, 0, 2);
		lcNoValue = new TextField();
		gridLayout.addComponent(lcNoValue, 1, 2);
		// 品名
		Label commodityLabel = new Label("Commodity");
		gridLayout.addComponent(commodityLabel, 2, 2);
		commodityValue = new TextField();
		gridLayout.addComponent(commodityValue, 3, 2);
		// 客户
		Label counterLabel = new Label("counterCompanyCode");
		gridLayout.addComponent(counterLabel, 4, 2);
		counterPartyValue = new ComboBox();
		counterPartyContainer = new BeanItemContainer<Company>(Company.class);
		counterPartyValue.setContainerDataSource(counterPartyContainer);
		counterPartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		counterPartyValue.setItemCaptionPropertyId("companyCode");
		gridLayout.addComponent(counterPartyValue, 5, 2);

		return gridLayout;
	}
}
