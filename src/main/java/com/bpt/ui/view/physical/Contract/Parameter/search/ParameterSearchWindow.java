package com.bpt.ui.view.physical.Contract.Parameter.search;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Country;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.CountryService;
import com.bpt.service.ItemService;
import com.bpt.service.UserService;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.view.physical.Contract.Parameter.ParameterView;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Panel;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.shared.ui.datefield.Resolution;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ParameterSearchWindow extends Window {

	private TextField contractRefValue;
	private TextField resourceRefValue;
	private ComboBox operationUserValue;
	private ErpComboBox counterPartyValue;
	private ComboBox commodityValue;
	private ComboBox originValue;
	private DateField createFromDateValue;
	private DateField createToDateValue;
	private ComboBox teamValue;
	private ComboBox contractRoleValue;
	private DateField startLaycanValue;
	private DateField endLaycanValue;
	private DateField startOfferDateValue;
	private DateField endOfferDateValue;
	private DateField monthDateField;

	private Button ensurebtn;
	private BeanItemContainer<User> userContainer;
	private BeanItemContainer<Item> commodityContainer;
	private BeanItemContainer<Company> counterpartValueContainer;
	private BeanItemContainer<Country> countryContainer;
	private BeanItemContainer<CompanyTeam> companyTeamContainer;
	private BeanItemContainer<Item> contractRoleContainer;

	@Autowired
	private UserService userService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private CountryService countryService;
	@Autowired
	private CompanyTeamService companyTeamService;

	private ParameterRequest parameterRequest;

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
		mainLayout.setComponentAlignment(ensurebtn, Alignment.BOTTOM_CENTER);

	}

	public void initEvent() {
		ensurebtn.addClickListener(e -> {
			// 合同号
			if (!contractRefValue.getValue().equals("")) {
				parameterRequest.setContractRef(contractRefValue.getValue());
			} else
				parameterRequest.setContractRef(null);
			// 资源号
			if (!resourceRefValue.getValue().equals("")) {
				parameterRequest.setContractResourceRef(resourceRefValue.getValue());
			} else
				parameterRequest.setContractResourceRef(null);
			// 业务员
			if (operationUserValue.getValue() != null) {
				User user = (User) operationUserValue.getValue();
				parameterRequest.setOperationUser(user.getUserid());
			} else
				parameterRequest.setOperationUser(null);
			// 合同方
			if (counterPartyValue.getValue() != null) {
				Company company = (Company) counterPartyValue.getValue();
				parameterRequest.setCounterParty(company.getCompanyCode());
			} else
				parameterRequest.setCounterParty(null);
			// 品名
			if (commodityValue.getValue() != null) {
				Item item = (Item) commodityValue.getValue();
				parameterRequest.setCommodity(item.getName());
			} else
				parameterRequest.setCommodity(null);
			// 意向日期from
			if (startOfferDateValue.getValue() != null) {
				parameterRequest.setOfferFromDate(startOfferDateValue.getValue());
			} else
				parameterRequest.setOfferFromDate(null);
			// 意向日期to
			if (endOfferDateValue.getValue() != null) {
				parameterRequest.setOfferToDate(endOfferDateValue.getValue());
			} else
				parameterRequest.setOfferToDate(null);
			// 产地
			if (originValue.getValue() != null) {
				Country country = (Country) originValue.getValue();
				parameterRequest.setOrigin(country.getName());
			} else
				parameterRequest.setOrigin(null);
			// 部门
			if (teamValue.getValue() != null) {
				CompanyTeam companyTeam = (CompanyTeam) teamValue.getValue();
				parameterRequest.setTeamName(companyTeam.getName());
			} else
				parameterRequest.setTeamName(null);

			// 合同角色
			if (contractRoleValue.getValue() != null) {
				Item item = (Item) contractRoleValue.getValue();
				parameterRequest.setRoleName(item.getName());
			} else

				// 装期时间from
				if (startLaycanValue.getValue() != null)
					parameterRequest.setLaycanFromDate(startLaycanValue.getValue());
				else
					parameterRequest.setLaycanFromDate(null);
			// 装期时间to
			if (endLaycanValue.getValue() != null)
				parameterRequest.setLaycanToDate(endLaycanValue.getValue());
			else
				parameterRequest.setLaycanToDate(null);
			// 制单日期from
			if (createFromDateValue.getValue() != null)
				parameterRequest.setCreateFromDate(createFromDateValue.getValue());
			else
				parameterRequest.setCreateFromDate(null);
			// 制单日期to
			if (createToDateValue.getValue() != null)
				parameterRequest.setCreateToDate(createToDateValue.getValue());
			else
				parameterRequest.setCreateToDate(null);
			if(monthDateField.getValue() !=null)
				parameterRequest.setLaycanMonth(monthDateField.getValue());
			else
				parameterRequest.setLaycanMonth(null);
			sureAfter();
		});

	}

	public void initData(ParameterRequest parameterRequest) {
		this.parameterRequest = parameterRequest;
		// 合同号
		if (parameterRequest.getContractRef() != null) {
			contractRefValue.setValue(parameterRequest.getContractRef());
		}
		// 资源号
		if (parameterRequest.getContractResourceRef() != null) {
			resourceRefValue.setValue(parameterRequest.getContractResourceRef());
		}
		// 业务员
		if (parameterRequest.getOperationUser() != null) {
			User user = userService.findByUserid(parameterRequest.getOperationUser());
			operationUserValue.setValue(user);
		}
		// 合同方
		if (parameterRequest.getCounterParty() != null) {
			Company company = companyService.findByCodeAndCompanyType(parameterRequest.getCounterParty(),ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getItem());
			counterPartyValue.setValue(company);
		}

		// 品名
		if (parameterRequest.getCommodity() != null) {
			Item item = itemService.findByCommodityName(parameterRequest.getCommodity());
			commodityValue.setValue(item);
		}
		// 产地
		if (parameterRequest.getOrigin() != null) {
			Country country = countryService.findByName(parameterRequest.getOrigin());
			originValue.setValue(country);
		}
		// 制单日期from
		if (parameterRequest.getCreateFromDate() != null) {
			createFromDateValue.setValue(parameterRequest.getCreateFromDate());
		}
		// 制单日期to
		if (parameterRequest.getCreateToDate() != null) {
			createToDateValue.setValue(parameterRequest.getCreateToDate());
		}
		// 意向日期from
		if (parameterRequest.getOfferFromDate() != null) {
			startOfferDateValue.setValue(parameterRequest.getOfferFromDate());
		}
		// 意向日期to
		if (parameterRequest.getOfferToDate() != null) {
			endOfferDateValue.setValue(parameterRequest.getOfferToDate());
		}
		// 装期from
		if (parameterRequest.getLaycanFromDate() != null) {
			startLaycanValue.setValue(parameterRequest.getLaycanFromDate());
		}
		// 装期to
		if (parameterRequest.getLaycanToDate() != null) {
			endLaycanValue.setValue(parameterRequest.getLaycanToDate());
		}
		if (parameterRequest.getLaycanMonth() != null) {
			monthDateField.setValue(parameterRequest.getLaycanMonth());
		}
		// 部门
		if (parameterRequest.getTeamName() != null) {
			CompanyTeam companyTeam = companyTeamService.findByTeamName(parameterRequest.getTeamName());
			teamValue.setValue(companyTeam);
		}
		// 合同角色
		if (parameterRequest.getRoleName() != null) {
			Item it = itemService.findByItemName(parameterRequest.getRoleName(), ItemConstants.GROUP_CONTRACT_ROLE);
			contractRoleValue.setValue(it);
		}

	}

	public void sureAfter() {
		close();
		ParameterView view = (ParameterView) UI.getCurrent().getNavigator().getCurrentView();
		view.refresh();;
	}

	public GridLayout buildGrid() {
		GridLayout grid = new GridLayout(4, 8);
		grid.setWidth("100%");
		grid.addStyleName("erp-form");
		grid.setSpacing(true);
		// 合同号
		Label contractRefLabel = new Label(StringConstants.CONTRACT_REF);
		contractRefLabel.addStyleName("erp-form-label");
		grid.addComponent(contractRefLabel, 0, 0);
		contractRefValue = new TextField();
		contractRefValue.addStyleName("erp-form-control");
		grid.addComponent(contractRefValue, 1, 0);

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

		// 品名
		Label commodityLabel = new Label(StringConstants.COMMODITY);
		commodityLabel.addStyleName("erp-form-label");
		grid.addComponent(commodityLabel, 2, 1);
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
		grid.addComponent(commodityValue, 3, 1);

		// 产地
		Label originLabel = new Label(StringConstants.ORIGIN);
		originLabel.addStyleName("erp-form-label");
		grid.addComponent(originLabel, 0, 2);
		originValue = new ComboBox();
		List<Country> countryList = countryService.findAll();
		countryContainer = new BeanItemContainer<Country>(Country.class);
		countryContainer.addAll(countryList);
		originValue.setContainerDataSource(countryContainer);
		originValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		originValue.setItemCaptionPropertyId("name");
		originValue.addStyleName("erp-form-control");
		grid.addComponent(originValue, 1, 2);

		// 客户
		Label counteryPartyLabel = new Label(StringConstants.COUNTER_PARTY);
		counteryPartyLabel.addStyleName("erp-form-label");
		grid.addComponent(counteryPartyLabel, 2, 2);
		counterPartyValue = new ErpComboBox();
		List<Company> companyList = companyService.findActiveExcludeChinese();
		counterpartValueContainer = new BeanItemContainer<Company>(Company.class);
		counterpartValueContainer.addAll(companyList);
		counterPartyValue.setContainerDataSource(counterpartValueContainer);
		counterPartyValue.addStyleName("erp-form-control");
		grid.addComponent(counterPartyValue, 3, 2);

		// 部门
		Label teamLabel = new Label(StringConstants.TEAM);
		teamLabel.addStyleName("erp-form-label");
		grid.addComponent(teamLabel, 0, 3);
		teamValue = new ComboBox();
		List<CompanyTeam> companyTeamList = companyTeamService.findAll();
		companyTeamContainer = new BeanItemContainer<CompanyTeam>(CompanyTeam.class);
		companyTeamContainer.addAll(companyTeamList);
		teamValue.setContainerDataSource(companyTeamContainer);
		teamValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		teamValue.setItemCaptionPropertyId("name");
		teamValue.addStyleName("erp-form-control");
		grid.addComponent(teamValue, 1, 3);

		// 合同角色
		Label contractRoleLabel = new Label(StringConstants.Contract_Role);
		contractRoleLabel.addStyleName("erp-form-label");
		grid.addComponent(contractRoleLabel, 2, 3);
		contractRoleValue = new ComboBox();
		ItemGroup itemGroup = new ItemGroup();
		itemGroup.setId(ItemConstants.GROUP_CONTRACT_ROLE);
		List<Item> contractRoleList = itemService.findByItemGroup(itemGroup);
		contractRoleContainer = new BeanItemContainer<Item>(Item.class);
		contractRoleContainer.addAll(contractRoleList);
		contractRoleValue.setContainerDataSource(contractRoleContainer);
		contractRoleValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		contractRoleValue.setItemCaptionPropertyId("name");
		contractRoleValue.addStyleName("erp-form-control");
		grid.addComponent(contractRoleValue, 3, 3);

		// 制单日期
		HorizontalLayout createdateLayout = new HorizontalLayout();
		createdateLayout.setSpacing(true);
		Label createFromDateLabel = new Label(StringConstants.CREATE_DATE + ":from");
		createFromDateLabel.addStyleName("erp-form-label");
		grid.addComponent(createFromDateLabel, 0, 4);
		createFromDateValue = new DateField();
		createFromDateValue.addStyleName("erp-form-control");
		createdateLayout.addComponent(createFromDateValue);
		Label toooLabel = new Label(" to ");
		toooLabel.addStyleName("erp-form-label");
		createdateLayout.addComponent(toooLabel);
		createToDateValue = new DateField();
		createToDateValue.addStyleName("erp-form-control");
		createdateLayout.addComponent(createToDateValue);
		grid.addComponent(createdateLayout, 1, 4, 3, 4);

		// 意向日期
		HorizontalLayout dateLayout = new HorizontalLayout();
		dateLayout.setSpacing(true);
		Label offerDateLabel = new Label(StringConstants.OFFER_DATE + ":from");
		offerDateLabel.addStyleName("erp-form-label");
		grid.addComponent(offerDateLabel, 0, 5);
		startOfferDateValue = new DateField();
		startOfferDateValue.addStyleName("erp-form-control");
		dateLayout.addComponent(startOfferDateValue);
		Label toLabel = new Label(" to ");
		toLabel.addStyleName("erp-form-label");
		dateLayout.addComponent(toLabel);
		endOfferDateValue = new DateField();
		endOfferDateValue.addStyleName("erp-form-control");
		dateLayout.addComponent(endOfferDateValue);
		grid.addComponent(dateLayout, 1, 5, 3, 5);

		// 装期
		HorizontalLayout laycanLayout = new HorizontalLayout();
		laycanLayout.setSpacing(true);
		Label layvanLabel = new Label(StringConstants.LAYCAN + ":from");
		layvanLabel.addStyleName("erp-form-label");
		grid.addComponent(layvanLabel, 0, 6);
		startLaycanValue = new DateField();
		startLaycanValue.addStyleName("erp-form-control");
		laycanLayout.addComponent(startLaycanValue);
		Label tooLabel = new Label(" to ");
		tooLabel.addStyleName("erp-form-label");
		laycanLayout.addComponent(tooLabel);
		endLaycanValue = new DateField();
		endLaycanValue.addStyleName("erp-form-control");
		laycanLayout.addComponent(endLaycanValue);
		grid.addComponent(laycanLayout, 1, 6, 3, 6);

		// 日期月份筛选
		Label monthLab = new Label("month");
		monthDateField = new DateField();
		monthDateField.setWidth("185px");
		monthDateField.setResolution(Resolution.MONTH);
		grid.addComponent(monthLab,0, 7);
		grid.addComponent(monthDateField, 1, 7, 3, 7);

		return grid;
	}

}
