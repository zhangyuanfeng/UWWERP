package com.bpt.ui.view.physical.intention.queryrespond;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.ContractStatus;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractStatusService;
import com.bpt.service.ItemService;
import com.bpt.service.UserService;
import com.bpt.ui.view.physical.intention.IntentionView;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class SearchOfferWindow extends Window {

	private TextField offerRefValue;
	private TextField resourceRefValue;
	private ComboBox operationUserValue;
	private ComboBox offerCounteryPartyValue;
	// private ComboBox offerStatusValue;
	private ComboBox commodityValue;
	private ComboBox contractRoleValue;
	private DateField startOfferDateValue;
	private DateField endOfferDateValue;
	private Button ensurebtn;
	private OfferRespond offerRespond;
	private BeanItemContainer<User> userContainer;
	private BeanItemContainer<Item> commodityContainer;
	private BeanItemContainer<Item> roleNameContainer;
	private BeanItemContainer<Company> offerCounterpartyValueContainer;
	private BeanItemContainer<ContractStatus> statusContainer;

	@Autowired
	private ContractStatusService contractStatusService;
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
		setCaption("Search");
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

		ensurebtn = new Button("Ensure");
		ensurebtn.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(ensurebtn);
		mainLayout.setComponentAlignment(ensurebtn, Alignment.MIDDLE_CENTER);
	}

	public void initEvent() {
		ensurebtn.addClickListener(e -> {
			if (!offerRefValue.getValue().equals("")) {
				offerRespond.setContractRef(offerRefValue.getValue());
			} else
				offerRespond.setContractRef(null);
			if (!resourceRefValue.getValue().equals("")) {
				offerRespond.setContractResourceRef(resourceRefValue.getValue());
			} else
				offerRespond.setContractResourceRef(null);
			if (operationUserValue.getValue() != null) {
				User user = (User) operationUserValue.getValue();
				offerRespond.setOperationUser(user.getUserid());
			} else
				offerRespond.setOperationUser(null);
			if (offerCounteryPartyValue.getValue() != null) {
				Company company = (Company) offerCounteryPartyValue.getValue();
				offerRespond.setOfferCounterparty(company.getCompanyCode());
			} else
				offerRespond.setOfferCounterparty(null);
			/*
			 * if(offerStatusValue.getValue()!=null){ ContractStatus
			 * contractStatus=(ContractStatus) offerStatusValue.getValue();
			 * offerRespond.setStatusName(contractStatus.getStatusName()); }else
			 * offerRespond.setStatusName(null);
			 */
			if (commodityValue.getValue() != null) {
				Item item = (Item) commodityValue.getValue();
				offerRespond.setCommodity(item.getName());
			} else
				offerRespond.setCommodity(null);
			
			if (contractRoleValue.getValue() != null) {
				Item item = (Item) contractRoleValue.getValue();
				offerRespond.setRoleName(item.getName());
			} else 
				offerRespond.setRoleName(null);
			

			if (startOfferDateValue.getValue() != null) {
				offerRespond.setFormdate(startOfferDateValue.getValue());
			} else
				offerRespond.setFormdate(null);

			if (endOfferDateValue.getValue() != null) {
				offerRespond.setToDate(endOfferDateValue.getValue());
			} else
				offerRespond.setToDate(null);
			sureAfter();
		});
	}

	public void sureAfter() {
		close();
		IntentionView view = (IntentionView) UI.getCurrent().getNavigator().getCurrentView();
		view.search(offerRespond);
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
		List<Company> companyList = companyService.findAll();
		offerCounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		offerCounterpartyValueContainer.addAll(companyList);
		offerCounteryPartyValue.setContainerDataSource(offerCounterpartyValueContainer);
		offerCounteryPartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		offerCounteryPartyValue.setItemCaptionPropertyId("companyCode");
		offerCounteryPartyValue.addStyleName("erp-form-control");
		grid.addComponent(offerCounteryPartyValue, 3, 1);

		/*
		 * //意向状态 Label statusLabel=new Label(StringConstants.OFFER_STATUS);
		 * statusLabel.addStyleName("erp-form-label");
		 * grid.addComponent(statusLabel,0,2); offerStatusValue=new ComboBox();
		 * List<ContractStatus>
		 * statusList=contractStatusService.findStatusName("Offer");
		 * statusContainer=new
		 * BeanItemContainer<ContractStatus>(ContractStatus.class);
		 * statusContainer.addAll(statusList);
		 * offerStatusValue.setContainerDataSource(statusContainer);
		 * offerStatusValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		 * offerStatusValue.setItemCaptionPropertyId("statusName");
		 * offerStatusValue.addStyleName("erp-form-control");
		 * grid.addComponent(offerStatusValue,1,2);
		 */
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

	public void initData(OfferRespond offerRespond) {
		this.offerRespond = offerRespond;
		if (offerRespond.getContractRef() != null) {
			offerRefValue.setValue(offerRespond.getContractRef());
		}

		if (offerRespond.getContractResourceRef() != null) {
			resourceRefValue.setValue(offerRespond.getContractResourceRef());
		}
		if (offerRespond.getOperationUser() != null) {
			User user = userService.findByUserid(offerRespond.getOperationUser());
			operationUserValue.setValue(user);
		}

		if (offerRespond.getOfferCounterparty() != null) {
			Company company = companyService.findByCode(offerRespond.getOfferCounterparty());
			offerCounteryPartyValue.setValue(company);
		}

		/*
		 * if(offerRespond.getStatusName()!=null){ ContractStatus
		 * contractStatus=contractStatusService.findByName(offerRespond.
		 * getStatusName()); offerStatusValue.setValue(contractStatus); }
		 */
		if (offerRespond.getCommodity() != null) {
			Item item = itemService.findByCommodityName(offerRespond.getCommodity());
			commodityValue.setValue(item);
		}
		if (offerRespond.getFormdate() != null) {
			startOfferDateValue.setValue(offerRespond.getFormdate());
		}
		if (offerRespond.getToDate() != null) {
			endOfferDateValue.setValue(offerRespond.getToDate());
		}
		if(offerRespond.getRoleName() !=null){
			Item it = itemService.findByItemName(offerRespond.getRoleName(),ItemConstants.GROUP_CONTRACT_ROLE);
			contractRoleValue.setValue(it);
		}
	}

}
