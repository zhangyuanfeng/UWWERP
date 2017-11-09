package com.bpt.ui.view.physical.intention.queryrespond;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.ItemService;
import com.bpt.service.UserService;
import com.bpt.ui.view.physical.intention.IntentionView;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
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
public class SearchOfferWindow extends Window {

	private TextField offerRefValue;
	private TextField resourceRefValue;
	private ComboBox operationUserValue;
	private ComboBox offerCounteryPartyValue;
	private ComboBox commodityValue;
	private ComboBox contractRoleValue;
	private DateField startOfferDateValue;
	private DateField endOfferDateValue;
	private BeanItemContainer<User> userContainer;
	private BeanItemContainer<Item> commodityContainer;
	private BeanItemContainer<Item> roleNameContainer;
	private BeanItemContainer<Company> offerCounterpartyValueContainer;
	private Button ensurebtn;

	private OfferRequest offerRequest;

	@Autowired
	private UserService userService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private ItemService itemService;

	@PostConstruct
	public void init() {
		initUI();
		initEvent();
	}

	public void initUI() {
		setCaption(StringConstants.Search);
		setWidth("750px");
		center();
		setModal(true);

		Panel panel = new Panel();
		setContent(panel);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);
		GridLayout grid = buildGrid();
		mainLayout.addComponent(grid);

		ensurebtn = new Button(StringConstants.SUBMIT);
		ensurebtn.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(ensurebtn);
		mainLayout.setComponentAlignment(ensurebtn, Alignment.MIDDLE_CENTER);
	}

	public void initEvent() {
		ensurebtn.addClickListener(e -> {
			if (!offerRefValue.getValue().equals("")) {
				offerRequest.setContractRef(offerRefValue.getValue());
			} else
				offerRequest.setContractRef(null);
			if (!resourceRefValue.getValue().equals("")) {
				offerRequest.setContractResourceRef(resourceRefValue.getValue());
			} else
				offerRequest.setContractResourceRef(null);
			if (operationUserValue.getValue() != null) {
				User user = (User) operationUserValue.getValue();
				offerRequest.setOperationUser(user.getUserid());
			} else
				offerRequest.setOperationUser(null);
			if (offerCounteryPartyValue.getValue() != null) {
				Company company = (Company) offerCounteryPartyValue.getValue();
				offerRequest.setOfferCounterparty(company.getCompanyCode());
			} else
				offerRequest.setOfferCounterparty(null);

			if (commodityValue.getValue() != null) {
				Item item = (Item) commodityValue.getValue();
				offerRequest.setCommodity(item.getName());
			} else
				offerRequest.setCommodity(null);

			if (contractRoleValue.getValue() != null) {
				Item item = (Item) contractRoleValue.getValue();
				offerRequest.setRoleName(item.getName());
			} else
				offerRequest.setRoleName(null);

			if (startOfferDateValue.getValue() != null) {
				offerRequest.setFromDate(startOfferDateValue.getValue());
			} else
				offerRequest.setFromDate(null);

			if (endOfferDateValue.getValue() != null) {
				offerRequest.setToDate(endOfferDateValue.getValue());
			} else
				offerRequest.setToDate(null);

			sureAfter();
		});
	}

	public void sureAfter() {
		close();
		IntentionView view = (IntentionView) UI.getCurrent().getNavigator().getCurrentView();
		view.search(offerRequest);
	}

	public GridLayout buildGrid() {
		GridLayout grid = new GridLayout(4, 5);
		grid.setWidth("100%");
		grid.addStyleName("erp-form");
		grid.setSpacing(true);

		// 报盘号
		Label offerRefLabel = new Label(StringConstants.OFFER_REF);
		offerRefLabel.addStyleName("erp-form-label");
		grid.addComponent(offerRefLabel, 0, 0);
		offerRefValue = new TextField();
		offerRefValue.addStyleName("erp-form-control");
		grid.addComponent(offerRefValue, 1, 0);

		// 资源号
		Label resourceRefLabel = new Label(StringConstants.CONTRACT_RESOURCE_REF);
		resourceRefLabel.addStyleName("erp-form-label");
		grid.addComponent(resourceRefLabel, 2, 0);
		resourceRefValue = new TextField();
		resourceRefValue.addStyleName("erp-form-control");
		grid.addComponent(resourceRefValue, 3, 0);

		// 业务员
		Label operationUserLabel = new Label(StringConstants.OPERATION_USER);
		operationUserLabel.addStyleName("erp-form-label");
		grid.addComponent(operationUserLabel, 0, 1);
		operationUserValue = new ComboBox();
		List<User> userList = userService.findAll();
		userContainer = new BeanItemContainer<User>(User.class);
		userContainer.addAll(userList);
		operationUserValue.setContainerDataSource(userContainer);
		operationUserValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		operationUserValue.setItemCaptionPropertyId("userid");
		operationUserValue.addStyleName("erp-form-control");
		grid.addComponent(operationUserValue, 1, 1);

		// 报盘客户
		Label offerCounteryPartyLabel = new Label(StringConstants.OFFER_COUNTERY_PARTY);
		offerCounteryPartyLabel.addStyleName("erp-form-label");
		grid.addComponent(offerCounteryPartyLabel, 2, 1);
		offerCounteryPartyValue = new ComboBox();
		List<Company> companyList = companyService
				.findByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId());
		offerCounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		offerCounterpartyValueContainer.addAll(companyList);
		offerCounteryPartyValue.setContainerDataSource(offerCounterpartyValueContainer);
		offerCounteryPartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		offerCounteryPartyValue.setItemCaptionPropertyId("companyCode");
		offerCounteryPartyValue.addStyleName("erp-form-control");
		grid.addComponent(offerCounteryPartyValue, 3, 1);

		// 品名
		Label commodityLabel = new Label(StringConstants.COMMODITY);
		commodityLabel.addStyleName("erp-form-label");
		grid.addComponent(commodityLabel, 0, 2);
		commodityValue = new ComboBox();
		ItemGroup CommodityValueGroup = new ItemGroup();
		CommodityValueGroup.setId(ItemConstants.GROUP_COMMODITY_TYPE);
		List<Item> commodityList = itemService.findByItemGroup(CommodityValueGroup);
		commodityContainer = new BeanItemContainer<Item>(Item.class);
		commodityContainer.addAll(commodityList);
		commodityValue.setContainerDataSource(commodityContainer);
		commodityValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		commodityValue.setItemCaptionPropertyId("name");
		commodityValue.addStyleName("erp-form-control");
		grid.addComponent(commodityValue, 1, 2);

		// 进口 出口 roleName
		Label roleNameLabel = new Label(StringConstants.Contract_Role);
		roleNameLabel.addStyleName("erp-form-label");
		grid.addComponent(roleNameLabel, 2, 2);
		contractRoleValue = new ComboBox();
		ItemGroup roleValueGroup = new ItemGroup();
		roleValueGroup.setId(ItemConstants.GROUP_CONTRACT_ROLE);
		List<Item> roleNameList = itemService.findByItemGroup(roleValueGroup);
		roleNameContainer = new BeanItemContainer<Item>(Item.class);
		roleNameContainer.addAll(roleNameList);
		contractRoleValue.setContainerDataSource(roleNameContainer);
		contractRoleValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		contractRoleValue.setItemCaptionPropertyId("name");
		contractRoleValue.addStyleName("erp-form-control");
		grid.addComponent(contractRoleValue, 3, 2);

		// 意向日期
		HorizontalLayout dateLayout = new HorizontalLayout();
		dateLayout.setSpacing(true);
		Label offerDateLabel = new Label(StringConstants.OFFER_DATE + " : from ");
		offerDateLabel.addStyleName("erp-form-label");
		grid.addComponent(offerDateLabel, 0, 3);
		startOfferDateValue = new DateField();
		startOfferDateValue.addStyleName("erp-form-control");
		dateLayout.addComponent(startOfferDateValue);
		Label toLabel = new Label(" to ");
		toLabel.addStyleName("erp-form-label");
		dateLayout.addComponent(toLabel);
		endOfferDateValue = new DateField();
		endOfferDateValue.addStyleName("erp-form-control");
		dateLayout.addComponent(endOfferDateValue);
		grid.addComponent(dateLayout, 1, 3, 3, 3);

		return grid;
	}

	public void initData(OfferRequest offerRequest) {
		this.offerRequest = offerRequest;
		if (offerRequest.getContractRef() != null) {
			offerRefValue.setValue(offerRequest.getContractRef());
		}

		if (offerRequest.getContractResourceRef() != null) {
			resourceRefValue.setValue(offerRequest.getContractResourceRef());
		}
		if (offerRequest.getOperationUser() != null) {
			User user = userService.findByUserid(offerRequest.getOperationUser());
			operationUserValue.setValue(user);
		}

		if (offerRequest.getOfferCounterparty() != null) {
			Company company = companyService.findByCode(offerRequest.getOfferCounterparty());
			offerCounteryPartyValue.setValue(company);
		}

		if (offerRequest.getCommodity() != null) {
			Item item = itemService.findByCommodityName(offerRequest.getCommodity());
			commodityValue.setValue(item);
		}
		if (offerRequest.getFromDate() != null) {
			startOfferDateValue.setValue(offerRequest.getFromDate());
		}
		if (offerRequest.getToDate() != null) {
			endOfferDateValue.setValue(offerRequest.getToDate());
		}
		if (offerRequest.getRoleName() != null) {
			Item it = itemService.findByItemName(offerRequest.getRoleName(), ItemConstants.GROUP_CONTRACT_ROLE);
			contractRoleValue.setValue(it);
		}
	}

}
