package com.bpt.ui.view.report.Resource.Search;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyDepartment;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Country;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.User;
import com.bpt.service.CommodityService;
import com.bpt.service.CompanyService;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.ItemService;
import com.bpt.service.UserService;
import com.bpt.ui.view.report.Resource.ResourceView;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.shared.ui.datefield.Resolution;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class ResourceRequestWindow extends Window {

	private TextField contractRefValue;
	private TextField resourceRefValue;
	private ComboBox operationUserValue;
	private ComboBox counterPartyValue;
	private ComboBox regarsAsValue;
	private ComboBox profitTeamValue;
	private ComboBox commodityValue;
	private ComboBox commodityGroupValue;
	private ComboBox soldValue;
	private DateField startLaycanValue;
	private DateField endLaycanValue;
	private DateField startBLValue;
	private DateField endBLValue;
	private DateField resourceMonthStartValue;
	private DateField resourceMonthEndValue;
	private ComboBox ddValue;

	private BeanItemContainer<User> userContainer;
	private BeanItemContainer<Item> commodityContainer;
	private BeanItemContainer<Company> counterpartValueContainer;
	private BeanItemContainer<String> commodityGroupContainer;
	private BeanItemContainer<CompanyTeam> companyTeamContainer;
	private BeanItemContainer<Company> regarsAsValueContainer;
	private Button sumbit;
	private Button reset;
	private ResourceView panel;

	@Autowired
	private UserService userService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private ItemService itemService;
	@Autowired
	private CommodityService commodityService;
	@Autowired
	private CompanyTeamService companyTeamService;

	private ResourceReportRespond resourceReportRespond;

	public ResourceRequestWindow(ResourceView panel) {
		this.panel = panel;
	}

	@PostConstruct
	private void init() {
		initUI();
		initEvent();
		initData();
	}

	private void initData() {
		// 获取已有的查询条件
		resourceReportRespond = panel.getResourceReportRespond();

		if (resourceReportRespond.getContractRef() != null)
			contractRefValue.setValue(resourceReportRespond.getContractRef());
		else
			contractRefValue.setValue("");
		if (resourceReportRespond.getContractResourceRef() != null)
			resourceRefValue.setValue(resourceReportRespond.getContractResourceRef());
		else
			resourceRefValue.setValue("");
		operationUserValue.setValue(resourceReportRespond.getOperationUser());
		counterPartyValue.setValue(resourceReportRespond.getCounterParty());
		regarsAsValue.setValue(resourceReportRespond.getRegardAs());
		profitTeamValue.setValue(resourceReportRespond.getPorfitCenter());
		commodityValue.setValue(resourceReportRespond.getCommodity());
		commodityGroupValue.setValue(resourceReportRespond.getCommodityGroup());
		startLaycanValue.setValue(resourceReportRespond.getLaycanFromDate());
		endLaycanValue.setValue(resourceReportRespond.getLaycanToDate());
		startBLValue.setValue(resourceReportRespond.getBlFromDate());
		endBLValue.setValue(resourceReportRespond.getBlToDate());
		resourceMonthStartValue.setValue(resourceReportRespond.getResourceMonthStart());
		resourceMonthEndValue.setValue(resourceReportRespond.getResourceMonthEnd());
		soldValue.setValue(resourceReportRespond.getSold());
		ddValue.setValue(resourceReportRespond.getDeclearDisport());

	}

	private void initEvent() {
		sumbit.addClickListener(e -> {
			resourceReportRespond.setContractRef(contractRefValue.getValue());
			resourceReportRespond.setContractResourceRef(resourceRefValue.getValue());
			resourceReportRespond.setOperationUser((User) operationUserValue.getValue());
			resourceReportRespond.setCounterParty((Company) counterPartyValue.getValue());
			resourceReportRespond.setRegardAs((Company) regarsAsValue.getValue());
			resourceReportRespond.setPorfitCenter((CompanyTeam) profitTeamValue.getValue());
			resourceReportRespond.setCommodity((Item) commodityValue.getValue());
			resourceReportRespond.setCommodityGroup((String) commodityGroupValue.getValue());
			resourceReportRespond.setLaycanFromDate(startLaycanValue.getValue());
			resourceReportRespond.setLaycanToDate(endLaycanValue.getValue());
			resourceReportRespond.setBlFromDate(startBLValue.getValue());
			resourceReportRespond.setBlToDate(endBLValue.getValue());
			resourceReportRespond.setResourceMonthStart(resourceMonthStartValue.getValue());
			resourceReportRespond.setResourceMonthEnd(resourceMonthEndValue.getValue());
			resourceReportRespond.setSold((String) soldValue.getValue());
			resourceReportRespond.setDeclearDisport((String) ddValue.getValue());
			panel.setResourceReportRespond(resourceReportRespond);

			close();
			panel.updateData();
		});

		reset.addClickListener(e -> {
			resourceReportRespond = new ResourceReportRespond();
			contractRefValue.setValue("");
			resourceRefValue.setValue("");
			operationUserValue.setValue(null);
			counterPartyValue.setValue(null);
			regarsAsValue.setValue(null);
			profitTeamValue.setValue(null);
			commodityValue.setValue(null);
			commodityGroupValue.setValue(null);
			startLaycanValue.setValue(null);
			endLaycanValue.setValue(null);
			startBLValue.setValue(null);
			endBLValue.setValue(null);
			resourceMonthStartValue.setValue(null);
			resourceMonthEndValue.setValue(null);
			soldValue.setValue(null);
			ddValue.setValue(null);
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

		HorizontalLayout actionLayout = new HorizontalLayout();

		reset = new Button(StringConstants.Reset);
		reset.addStyleName("erp-btn erp-primary");
		sumbit = new Button(StringConstants.SUBMIT);
		sumbit.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(actionLayout);
		mainLayout.setComponentAlignment(actionLayout, Alignment.MIDDLE_CENTER);
		actionLayout.addComponent(reset);
		actionLayout.addComponent(sumbit);
		actionLayout.setComponentAlignment(reset, Alignment.MIDDLE_CENTER);
		actionLayout.setComponentAlignment(sumbit, Alignment.MIDDLE_CENTER);
	}

	private GridLayout buildInput() {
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
		Label commodityGroupLabel = new Label(StringConstants.COMMODITY_GROUP);
		commodityGroupLabel.addStyleName("erp-form-label");
		grid.addComponent(commodityGroupLabel, 0, 2);
		commodityGroupValue = new ComboBox();
		List<String> commodityGroupList = commodityService.findAllCommodityGroup();
		commodityGroupValue.removeAllItems();
		for (String commodityGroup : commodityGroupList) {
			commodityGroupValue.addItem(commodityGroup);
		}
		commodityGroupValue.addStyleName("erp-form-control");
		grid.addComponent(commodityGroupValue, 1, 2);

		// 客户
		Label counteryPartyLabel = new Label(StringConstants.COUNTER_PARTY);
		counteryPartyLabel.addStyleName("erp-form-label");
		grid.addComponent(counteryPartyLabel, 2, 2);
		counterPartyValue = new ComboBox();
		List<Company> companyList = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId());
		counterpartValueContainer = new BeanItemContainer<Company>(Company.class);
		counterpartValueContainer.addAll(companyList);
		counterPartyValue.setContainerDataSource(counterpartValueContainer);
		counterPartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		counterPartyValue.setItemCaptionPropertyId("companyCode");
		counterPartyValue.addStyleName("erp-form-control");
		grid.addComponent(counterPartyValue, 3, 2);

		// 客户
		Label regardAsLabel = new Label(StringConstants.REGARD_AS_COUNTERPARY);
		regardAsLabel.addStyleName("erp-form-label");
		grid.addComponent(regardAsLabel, 0, 3);
		regarsAsValue = new ComboBox();
		List<Company> companyRegardsAsList = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_CN.getId());
		regarsAsValueContainer = new BeanItemContainer<Company>(Company.class);
		regarsAsValueContainer.addAll(companyRegardsAsList);
		regarsAsValue.setContainerDataSource(regarsAsValueContainer);
		regarsAsValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		regarsAsValue.setItemCaptionPropertyId("companyCode");
		regarsAsValue.addStyleName("erp-form-control");
		grid.addComponent(regarsAsValue, 1, 3);

		// 部门
		Label teamLabel = new Label(StringConstants.ProfitCenter);
		teamLabel.addStyleName("erp-form-label");
		grid.addComponent(teamLabel, 2, 3);
		profitTeamValue = new ComboBox();
		CompanyDepartment psu = new CompanyDepartment();
		psu.setId(ItemConstants.Business_Department);
		List<CompanyTeam> companyTeamList = companyTeamService.findByDepartment(psu);
		companyTeamContainer = new BeanItemContainer<CompanyTeam>(CompanyTeam.class);
		companyTeamContainer.addAll(companyTeamList);
		profitTeamValue.setContainerDataSource(companyTeamContainer);
		profitTeamValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		profitTeamValue.setItemCaptionPropertyId("name");
		profitTeamValue.addStyleName("erp-form-control");
		grid.addComponent(profitTeamValue, 3, 3);

		Label soldLabel = new Label(StringConstants.SOLDED);
		soldLabel.addStyleName("erp-form-label");
		grid.addComponent(soldLabel, 0, 4);
		soldValue = new ComboBox();
		soldValue.addItem("Sold");
		soldValue.addItem("UnSold");
		soldValue.setNullSelectionAllowed(true);
		soldValue.addStyleName("erp-form-control");
		grid.addComponent(soldValue, 1, 4);

		Label ddLabel = new Label(StringConstants.DeclearDisport);
		ddLabel.addStyleName("erp-form-label");
		grid.addComponent(ddLabel, 2, 4);
		ddValue = new ComboBox();
		ddValue.addItem("Decleared");
		ddValue.addItem("UnDelcear");
		ddValue.setNullSelectionAllowed(true);
		ddValue.addStyleName("erp-form-control");
		grid.addComponent(ddValue, 3, 4);

		// 资源
		Label monthLabel = new Label(StringConstants.Resource_Month + ":from");
		monthLabel.addStyleName("erp-form-label");
		grid.addComponent(monthLabel, 0, 5);

		HorizontalLayout resourceMonthLayout = new HorizontalLayout();
		grid.addComponent(resourceMonthLayout, 1, 5, 3, 5);
		resourceMonthLayout.setSpacing(true);

		resourceMonthStartValue = new DateField();
		resourceMonthStartValue.setWidth("185px");
		resourceMonthStartValue.setResolution(Resolution.MONTH);
		resourceMonthStartValue.addStyleName("erp-form-control");
		resourceMonthLayout.addComponent(resourceMonthStartValue);

		Label toooLabel = new Label(" to ");
		toooLabel.addStyleName("erp-form-label");
		resourceMonthLayout.addComponent(toooLabel);

		resourceMonthEndValue = new DateField();
		resourceMonthEndValue.setWidth("185px");
		resourceMonthEndValue.setResolution(Resolution.MONTH);
		resourceMonthEndValue.addStyleName("erp-form-control");
		resourceMonthLayout.addComponent(resourceMonthEndValue);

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

		HorizontalLayout blLayout = new HorizontalLayout();
		blLayout.setSpacing(true);
		Label blLabel = new Label(StringConstants.BL_Date + ":from");
		blLabel.addStyleName("erp-form-label");
		grid.addComponent(blLabel, 0, 7);
		startBLValue = new DateField();
		startBLValue.addStyleName("erp-form-control");
		blLayout.addComponent(startBLValue);
		Label toblLabel = new Label(" to ");
		toblLabel.addStyleName("erp-form-label");
		blLayout.addComponent(toblLabel);
		endBLValue = new DateField();
		endBLValue.addStyleName("erp-form-control");
		blLayout.addComponent(endBLValue);
		grid.addComponent(blLayout, 1, 7, 3, 7);

		return grid;
	}
}
