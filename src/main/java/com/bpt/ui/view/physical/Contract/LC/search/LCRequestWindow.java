package com.bpt.ui.view.physical.Contract.LC.search;

import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Item;
import com.bpt.entity.User;
import com.bpt.service.CommodityService;
import com.bpt.service.CompanyService;
import com.bpt.service.CompanyTeamService;
import com.bpt.service.ItemService;
import com.bpt.service.UserService;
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
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class LCRequestWindow extends Window {

	// 资源号 Contract Reference
	private TextField resourceRefValue;
	// 合同号Ctr No.
	private TextField contractRefValue;
	// 业务员Operation user
	private ComboBox operationUserValue;
	private BeanItemContainer<User> operationUserContainer;
	// 客户Counter party
	private ComboBox counterPartyValue;
	private BeanItemContainer<Company> counterPartyContainer;
	// 制单日期从Key-in Date From
	private DateField keyInDateFromValue;
	// 制单日期从Key-in Date To
	private DateField keyInDateToValue;
	// 最迟付款日期 DUE DATE
	private DateField dueDateValue;
	// 到单状态 Documents presentation status
	private ComboBox docPresentationStatusValue;
	// 信用证状态 L/C Status
	private ComboBox lcStatusValue;
	private BeanItemContainer<Item> lcStatusContainer;
	// 开证日期从 Issuing date From
	private DateField issuingDateFromValue;
	// 开证日期从 Issuing date To
	private DateField issuingDateToValue;
	// 信用证号 L/c No.
	private TextField lcNoValue;
	// 开证银行 Issuing bank
	private ComboBox issuingBankValue;
	private BeanItemContainer<Company> issuingBankContainer;
	// 财务经办 finace operater
	private ComboBox finaceOperaterValue;
	private BeanItemContainer<User> finaceOperaterContainer;
	// 部门Group
	private ComboBox groupValue;
	private BeanItemContainer<CompanyTeam> groupContainer;
	// 品名Commodity
	private ComboBox commodityValue;
	private BeanItemContainer<Commodity> commodityContainer;

	private Button sumbit;
	private LCRequest lcRequest;
	private LCPanel panel;

	@Autowired
	private UserService userService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private CompanyTeamService companyTeamService;
	@Autowired
	private CommodityService commodityService;
	@Autowired
	private ItemService itemService;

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

		// 业务员Operation user&&&财务经办 finace operater
		List<User> users = userService.findByIsActived(true);
		operationUserContainer.addAll(users);
		finaceOperaterContainer.addAll(users);
		for (User user : users) {
			operationUserValue.setItemCaption(user, user.getLastname() + user.getFirstname());
			finaceOperaterValue.setItemCaption(user, user.getLastname() + user.getFirstname());
		}
		
		// 客户Counter party
		counterPartyContainer.addAll(companyService.findByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId()));
		
		//// 信用证状态 L/C Status
		 List<Item> lcStatusList = itemService.findByGroup(ItemConstants.GROUP_LC_STATUS);
		 lcStatusContainer.addAll(lcStatusList);
	        for (Item lcStatus : lcStatusList) {
	        	lcStatusValue.setItemCaption(lcStatus, lcStatus.getName());
	        }
	     // 到单状态 Documents presentation status
	        docPresentationStatusValue.addItem("Y");
	        docPresentationStatusValue.addItem("N");

		// 开证银行 Issuing bank
		issuingBankContainer.addAll(companyService.findByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_BANK.getId()));

		// 部门Group
		groupContainer.addAll(companyTeamService.findAll());

		// 品名Commodity
		commodityContainer.addAll(commodityService.findAll());

		// 获取已有的查询条件
		lcRequest = panel.getLcRequest();
		
		if (lcRequest.getResourceRef() != null)
			resourceRefValue.setValue(lcRequest.getResourceRef());
		
		if (lcRequest.getConractRef() != null)
			contractRefValue.setValue(lcRequest.getConractRef());
		
		operationUserValue.setValue(lcRequest.getOperationUser());
		
		counterPartyValue.setValue(lcRequest.getCounterParty());
		
		keyInDateFromValue.setValue(lcRequest.getKeyInDateFrom());
		keyInDateToValue.setValue(lcRequest.getKeyInDateTo());
		
		dueDateValue.setValue(lcRequest.getDueDate());
		
		docPresentationStatusValue.setValue(lcRequest.getDocPresentationStatus());
		
		lcStatusValue.setValue(lcRequest.getStatus());
		
		issuingDateFromValue.setValue(lcRequest.getIssuingDateFrom());
		issuingDateToValue.setValue(lcRequest.getIssuingDateTo());
		
		if (lcRequest.getLcNo() != null)
			lcNoValue.setValue(lcRequest.getLcNo());
		
		issuingBankValue.setValue(lcRequest.getIssuingBank());
		
		finaceOperaterValue.setValue(lcRequest.getFinaceOperater());
		
		groupValue.setValue(lcRequest.getGroup());
		
		commodityValue.setValue(lcRequest.getCommodity());

	}

	private void initEvent() {
		sumbit.addClickListener(e -> {

			//页面上的值Set到Request
			// 资源号 Contract Reference
			if (!resourceRefValue.getValue().trim().equals(""))
				lcRequest.setResourceRef(resourceRefValue.getValue());
			else
				lcRequest.setResourceRef(null);
			// 合同号Ctr No.
			if (!contractRefValue.getValue().trim().equals(""))
				lcRequest.setConractRef(contractRefValue.getValue());
			else
				lcRequest.setConractRef(null);
			// 业务员Operation user
			if (operationUserValue.getValue() != null)
				lcRequest.setOperationUser((User) operationUserValue.getValue());
			else
				lcRequest.setOperationUser(null);
			// 客户Counter party
			if (counterPartyValue.getValue() != null)
				lcRequest.setCounterParty((Company) counterPartyValue.getValue());
			else
				lcRequest.setCounterParty(null);
			// 制单日期从Key-in Date From  To
			if (keyInDateFromValue.getValue() != null)
				lcRequest.setKeyInDateFrom(keyInDateFromValue.getValue());
			else
				lcRequest.setKeyInDateFrom(null);
			if (keyInDateToValue.getValue() != null)
				lcRequest.setKeyInDateTo(keyInDateToValue.getValue());
			else
				lcRequest.setKeyInDateTo(null);
			// 最迟付款日期 DUE DATE
			if (dueDateValue.getValue() != null)
				lcRequest.setDueDate(dueDateValue.getValue());
			else
				lcRequest.setDueDate(null);
			// 到单状态 Documents presentation status
			if(docPresentationStatusValue.getValue()!=null)
				lcRequest.setDocPresentationStatus(docPresentationStatusValue.getValue().toString());
			else
				lcRequest.setDocPresentationStatus(null);
			
			// 信用证状态 L/C Status
			if(lcStatusValue.getValue() != null)
				lcRequest.setStatus((Item)lcStatusValue.getValue());
			else
				lcRequest.setStatus(null);
			// 开证日期从 Issuing date From  To
			if (issuingDateFromValue.getValue() != null)
				lcRequest.setIssuingDateFrom(issuingDateFromValue.getValue());
			else
				lcRequest.setIssuingDateFrom(null);
			if (issuingDateToValue.getValue() != null)
				lcRequest.setIssuingDateTo(issuingDateToValue.getValue());
			else
				lcRequest.setIssuingDateTo(null);
			// 信用证号 L/c No.
			if (lcNoValue.getValue() != null)
				lcRequest.setLcNo(lcNoValue.getValue());
			else
				lcRequest.setLcNo(null);
			// 开证银行 Issuing bank
			if(issuingBankValue.getValue()!=null)
				lcRequest.setIssuingBank((Company)issuingBankValue.getValue());
			else
				lcRequest.setIssuingBank(null);
			// 财务经办 finace operater
			if(finaceOperaterValue.getValue()!=null)
				lcRequest.setFinaceOperater((User)finaceOperaterValue.getValue());
			else
				lcRequest.setFinaceOperater(null);
			// 部门Group
			if(groupValue.getValue()!=null)
				lcRequest.setGroup((CompanyTeam)groupValue.getValue());
			else 
				lcRequest.setGroup(null);
			// 品名Commodity
			if (commodityValue.getValue() != null)
				lcRequest.setCommodity((Commodity) commodityValue.getValue());
			else
				lcRequest.setCommodity(null);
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
		GridLayout gridLayout = new GridLayout(4, 8);
		gridLayout.addStyleName("erp-form");

		groupContainer = new BeanItemContainer<CompanyTeam>(CompanyTeam.class);
		// 资源号
		Label resourceRefLabel = new Label(StringConstants.RESOURCE_REF);
		resourceRefLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(resourceRefLabel, 0, 0);
		resourceRefValue = new TextField();
		gridLayout.addComponent(resourceRefValue, 1, 0);
		// 合同号
		Label contractRefLabel = new Label(StringConstants.CONTRACT_REF);
		contractRefLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(contractRefLabel, 2, 0);
		contractRefValue = new TextField();
		gridLayout.addComponent(contractRefValue, 3, 0);
		// 业务员
		Label operationUserLabel = new Label(StringConstants.OPERATION_USER);
		operationUserLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(operationUserLabel, 0, 1);
		operationUserValue = new ComboBox();
		operationUserContainer = new BeanItemContainer<User>(User.class);
		operationUserValue.setContainerDataSource(operationUserContainer);
		operationUserValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		gridLayout.addComponent(operationUserValue, 1, 1);
		// 客户
		Label counterLabel = new Label(StringConstants.COUNTER_PARTY);
		counterLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(counterLabel, 2, 1);
		counterPartyValue = new ComboBox();
		counterPartyContainer = new BeanItemContainer<Company>(Company.class);
		counterPartyValue.setContainerDataSource(counterPartyContainer);
		counterPartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		counterPartyValue.setItemCaptionPropertyId("companyCode");
		gridLayout.addComponent(counterPartyValue, 3, 1);
		// 制单日期从Key-in Date From To
		Label keyInDateFrom =new Label(StringConstants.Keyin_Date_From);
		keyInDateFrom.addStyleName("erp-form-label");
		gridLayout.addComponent(keyInDateFrom,0,2);
		keyInDateFromValue=new DateField();
		gridLayout.addComponent(keyInDateFromValue,1,2);
		Label keyInDateTo =new Label("To");
		keyInDateTo.addStyleName("erp-form-label");
		gridLayout.addComponent(keyInDateTo,2,2);
		keyInDateToValue=new DateField();
		gridLayout.addComponent(keyInDateToValue,3,2);
		// 最迟付款日期
		Label dueDateLabel = new Label(StringConstants.DUE_DATE);
		dueDateLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(dueDateLabel, 0, 3);
		dueDateValue = new DateField();
		gridLayout.addComponent(dueDateValue, 1, 3);
		// 到单状态 Documents presentation status
		Label docPresentationStatusLabel = new Label(StringConstants.Documents_presentation_status);
		docPresentationStatusLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(docPresentationStatusLabel, 2, 3);
		docPresentationStatusValue=new ComboBox();
		// 到单状态 Documents presentation status
		docPresentationStatusValue.addItem("Y");
        docPresentationStatusValue.addItem("N");
		gridLayout.addComponent(docPresentationStatusValue,3,3);
		// 信用证状态 L/C Status
		Label lcStatusLabel=new Label(StringConstants.Lc_status);
		lcStatusLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(lcStatusLabel,0,4);
		lcStatusValue=new ComboBox();
		lcStatusContainer=new BeanItemContainer<Item>(Item.class);
		lcStatusValue.setContainerDataSource(lcStatusContainer);
		lcStatusValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		gridLayout.addComponent(lcStatusValue,1,4);
		// lc No.
		Label lcNoLabel = new Label(StringConstants.LC_No);
		lcNoLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(lcNoLabel, 2, 4);
		lcNoValue = new TextField();
		gridLayout.addComponent(lcNoValue, 3, 4);
		// 开证日期From To
		Label applyDateFromLabel = new Label(StringConstants.issuingDateFrom);
		applyDateFromLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(applyDateFromLabel, 0, 5);
		issuingDateFromValue = new DateField();
		gridLayout.addComponent(issuingDateFromValue, 1, 5);
		Label applyDateToLabel = new Label(StringConstants.issuingDateTo);
		applyDateToLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(applyDateToLabel, 2, 5);
		issuingDateToValue = new DateField();
		gridLayout.addComponent(issuingDateToValue, 3, 5);
		// 开证银行 Issuing bank
		Label issuingBankLabel=new Label(StringConstants.Issuing_Bank);
		issuingBankLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(issuingBankLabel,0,6);
		issuingBankValue=new ComboBox();
		issuingBankContainer=new BeanItemContainer<Company>(Company.class);
		issuingBankValue.setContainerDataSource(issuingBankContainer);
		issuingBankValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		issuingBankValue.setItemCaptionPropertyId("companyCode");
		gridLayout.addComponent(issuingBankValue, 1, 6);
		// 财务经办 finace operater
		Label finaceOperaterLabel=new Label(StringConstants.Finance_Operater);
		finaceOperaterLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(finaceOperaterLabel,2,6);
		finaceOperaterValue=new ComboBox();
		finaceOperaterContainer=new BeanItemContainer<User>(User.class);
		finaceOperaterValue.setContainerDataSource(finaceOperaterContainer);
		finaceOperaterValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		gridLayout.addComponent(finaceOperaterValue, 3, 6);
		// 部门Group
		Label groupLabel = new Label(StringConstants.Group);
		groupLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(groupLabel, 0, 7);
		groupValue = new ComboBox();
		groupContainer = new BeanItemContainer<CompanyTeam>(CompanyTeam.class);
		groupValue.setContainerDataSource(groupContainer);
		groupValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		groupValue.setItemCaptionPropertyId("name");
		gridLayout.addComponent(groupValue, 1, 7);
		// 品名
		Label commodityLabel = new Label(StringConstants.COMMODITY);
		commodityLabel.addStyleName("erp-form-label");
		gridLayout.addComponent(commodityLabel, 2, 7);
		commodityValue = new ComboBox();
		commodityContainer = new BeanItemContainer<Commodity>(Commodity.class);
		commodityValue.setContainerDataSource(commodityContainer);
		commodityValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		commodityValue.setItemCaptionPropertyId("name");
		gridLayout.addComponent(commodityValue, 3, 7);
		

		return gridLayout;
	}
}
