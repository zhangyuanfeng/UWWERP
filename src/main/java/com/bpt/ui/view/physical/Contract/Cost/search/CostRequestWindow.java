package com.bpt.ui.view.physical.Contract.Cost.search;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.entity.Ship;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.ItemService;
import com.bpt.service.ShipService;
import com.bpt.service.UserService;
import com.constant.ItemConstants;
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
public class CostRequestWindow extends Window {

	private TextField resourceRefValue;
	private TextField invoiceRefValue;
	private TextField contractRefValue;
	private ComboBox operationUserValue;
	private ComboBox costTypeValue;
	private ComboBox settlementPartyValue;
	private DateField applyFromDateValue;
	private DateField applyToDateValue;
	private ComboBox vesselNameValue;

	private BeanItemContainer<Company> settlementPartyContainer;
	private BeanItemContainer<User> operationUserContainer;
	private BeanItemContainer<Item> costTypeContainer;
	private BeanItemContainer<Ship> shipContainer;
	private Button sumbit;
	private CostSearch panel;

	@Autowired
	private UserService userService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private ShipService shipService;
	private CostRequest costRequest;

	public CostRequestWindow(CostSearch panel) {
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

		// 费用类型
		List<Item> typeList = itemService.findByGroup(ItemConstants.GROUP_COST_TYPE);
		costTypeContainer.addAll(typeList);

		// 船舶
		List<Ship> shipList = shipService.findAll();
		shipContainer.addAll(shipList);

		// 获取已有的查询条件
		costRequest = panel.getCostRequest();

		if (costRequest.getResourceRef() != null)
			resourceRefValue.setValue(costRequest.getResourceRef());
		if (costRequest.getConractRef() != null)
			contractRefValue.setValue(costRequest.getConractRef());
		if (costRequest.getInvoiceRef() != null)
			invoiceRefValue.setValue(costRequest.getInvoiceRef());
		operationUserValue.setValue(costRequest.getOperationUser());
		costTypeValue.setValue(costRequest.getCostType());
		settlementPartyValue.setValue(costRequest.getSettleParty());
		applyFromDateValue.setValue(costRequest.getApplyFromDate());
		applyToDateValue.setValue(costRequest.getApplyToDate());
		vesselNameValue.setValue(costRequest.getVesselName());
	}

	private void initEvent() {
		sumbit.addClickListener(e -> {

			if (!contractRefValue.getValue().trim().equals(""))
				costRequest.setConractRef(contractRefValue.getValue());
			else
				costRequest.setConractRef(null);

			if (!resourceRefValue.getValue().trim().equals(""))
				costRequest.setResourceRef(resourceRefValue.getValue());
			else
				costRequest.setResourceRef(null);

			if (!invoiceRefValue.getValue().trim().equals(""))
				costRequest.setInvoiceRef(invoiceRefValue.getValue());
			else
				costRequest.setResourceRef(null);

			if (settlementPartyValue.getValue() != null)
				costRequest.setSettleParty((Company) settlementPartyValue.getValue());
			else
				costRequest.setSettleParty(null);

			if (costTypeValue.getValue() != null)
				costRequest.setCostType((Item) costTypeValue.getValue());
			else
				costRequest.setCostType(null);

			if (applyFromDateValue.getValue() != null)
				costRequest.setApplyFromDate(applyFromDateValue.getValue());
			else
				costRequest.setApplyFromDate(null);

			if (applyToDateValue.getValue() != null)
				costRequest.setApplyToDate(applyToDateValue.getValue());
			else
				costRequest.setApplyToDate(null);

			if (vesselNameValue.getValue() != null)
				costRequest.setVesselName((Ship) vesselNameValue.getValue());
			else
				costRequest.setVesselName(null);

			if (operationUserValue.getValue() != null)
				costRequest.setOperationUser((User) operationUserValue.getValue());
			else
				costRequest.setOperationUser(null);

			panel.updateData();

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
		Label contractRefLabel = new Label(StringConstants.CONTRACT_REFERENCE);
		gridLayout.addComponent(contractRefLabel, 2, 0);
		contractRefValue = new TextField();
		gridLayout.addComponent(contractRefValue, 3, 0);

		// 发票号
		Label invoiceRefLabel = new Label(StringConstants.Invoice_Ref);
		gridLayout.addComponent(invoiceRefLabel, 4, 0);
		invoiceRefValue = new TextField();
		gridLayout.addComponent(invoiceRefValue, 5, 0);

		// 结算方
		Label settlementPartyLabel = new Label(StringConstants.SETTLEMENT_PARTY);
		gridLayout.addComponent(settlementPartyLabel, 0, 1);
		settlementPartyValue = new ComboBox();
		settlementPartyContainer = new BeanItemContainer<Company>(Company.class);
		settlementPartyValue.setContainerDataSource(settlementPartyContainer);
		settlementPartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		settlementPartyValue.setItemCaptionPropertyId("companyCode");
		gridLayout.addComponent(settlementPartyValue, 1, 1);

		// 业务员
		Label operationUserLabel = new Label(StringConstants.OPERATION_USER);
		gridLayout.addComponent(operationUserLabel, 2, 1);
		operationUserValue = new ComboBox();
		operationUserContainer = new BeanItemContainer<User>(User.class);
		operationUserValue.setContainerDataSource(operationUserContainer);
		operationUserValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		gridLayout.addComponent(operationUserValue, 3, 1);

		// 费用状态
		Label costTypeLabel = new Label(StringConstants.Cost_Type);
		gridLayout.addComponent(costTypeLabel, 4, 1);
		costTypeValue = new ComboBox();
		costTypeContainer = new BeanItemContainer<Item>(Item.class);
		costTypeValue.setContainerDataSource(costTypeContainer);
		costTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		costTypeValue.setItemCaptionPropertyId("name");
		gridLayout.addComponent(costTypeValue, 5, 1);

		// 申请时间段
		Label applyFromDateLabel = new Label(StringConstants.Apply_From_Date);
		gridLayout.addComponent(applyFromDateLabel, 0, 2);
		applyFromDateValue = new DateField();
		gridLayout.addComponent(applyFromDateValue, 1, 2);

		Label applyToDateLabel = new Label(StringConstants.Apply_To_Date);
		gridLayout.addComponent(applyToDateLabel, 2, 2);
		applyToDateValue = new DateField();
		gridLayout.addComponent(applyToDateValue, 3, 2);

		// 船名
		Label vesselNameLabel = new Label(StringConstants.NAMEA_OF_VESSEL);
		gridLayout.addComponent(vesselNameLabel, 4, 2);
		vesselNameValue = new ComboBox();
		shipContainer = new BeanItemContainer<Ship>(Ship.class);
		vesselNameValue.setContainerDataSource(shipContainer);
		vesselNameValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		vesselNameValue.setItemCaptionPropertyId("name");
		gridLayout.addComponent(vesselNameValue, 5, 2);

		return gridLayout;
	}

}
