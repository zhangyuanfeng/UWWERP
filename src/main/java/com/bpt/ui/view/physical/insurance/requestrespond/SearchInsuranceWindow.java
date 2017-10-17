package com.bpt.ui.view.physical.insurance.requestrespond;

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
import com.bpt.ui.view.physical.insurance.InsuranceMainView;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.CheckBox;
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
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class SearchInsuranceWindow extends Window{
	
	private TextField contractRefValue;
	private TextField resourceRefValue;
	private ComboBox operationUserValue;
	private ComboBox counterPartyValue;
	private DateField startPayDateValue;
	private DateField endPayDateValue;
	private DateField startIssuDateValue;
	private DateField endIssuDateValue;
	private ComboBox shipValue;
	private ComboBox tradeTermsValue;
	private TextField invoiceRefValue;
	private CheckBox yonValue;
	private TextField insuranceRefValue;
	private Button ensurebtn;
	
	private BeanItemContainer<Company> counterpartValueContainer;
	private BeanItemContainer<User> userContainer;
	private BeanItemContainer<Ship> shipContainer;
	private BeanItemContainer<Item> tradeContainer;
	
	private InsuranceRespond insuranceRespond;
	
	@Autowired
	private CompanyService companyService;
	@Autowired 
	private UserService userService;
	@Autowired
	private ShipService shipService;
	@Autowired
	private ItemService tradeService;
	
	@PostConstruct
	public void init(){
		initUI();
		initEvent();
	}
	
	public void initData(InsuranceRespond insuranceRespond){
		
		this.insuranceRespond=insuranceRespond;
		//资源号
		if(insuranceRespond.getResourceRef()!=null){
			resourceRefValue.setValue(insuranceRespond.getResourceRef());
		}
		//预报状态
		if(insuranceRespond.getPreInsurance()!=null){
			if(insuranceRespond.getPreInsurance().equals("Yes")){
			   yonValue.setValue(true);
			}else
				yonValue.setValue(false);
		}
		//合同号
		if(insuranceRespond.getContractRef()!=null){
			contractRefValue.setValue(insuranceRespond.getContractRef());
		}
		//船名
		if(insuranceRespond.getShipName()!=null){
			Ship ship= shipService.findByName(insuranceRespond.getShipName());
			shipValue.setValue(ship);
		}
		//贸易术语
		if(insuranceRespond.getTraderTerms()!=null){
			Item tradeItem=tradeService.findByItemName(insuranceRespond.getTraderTerms(), 15);
			tradeTermsValue.setValue(tradeItem);
		}
		//客户
		if(insuranceRespond.getCounteryParty()!=null){
			Company company = companyService.findByCode(insuranceRespond.getCounteryParty());
			counterPartyValue.setValue(company);			
		}
		//业务经办人
		if(insuranceRespond.getUserName()!=null){
			User user = userService.findByUserid(insuranceRespond.getUserName());
			operationUserValue.setValue(user);			
		}			
		//保单号
		if(insuranceRespond.getInsuranceRef()!=null){
			insuranceRefValue.setValue(insuranceRespond.getInsuranceRef());
		}
		//发票号
		if(insuranceRespond.getInvoiceRef()!=null){
			invoiceRefValue.setValue(insuranceRespond.getInvoiceRef());
		}
		//出保单from 
		if(insuranceRespond.getIssueDateFrom()!=null){
			startIssuDateValue.setValue(insuranceRespond.getIssueDateFrom());
		}
		//出保单to
		if(insuranceRespond.getIssueDateTo()!=null){
			endIssuDateValue.setValue(insuranceRespond.getIssueDateTo());
		}		
		//付款日期from 
		if(insuranceRespond.getPayDateFrom()!=null){
			startPayDateValue.setValue(insuranceRespond.getPayDateFrom());
		}
		//付款日期to
		if(insuranceRespond.getPaydateTo()!=null){
			endPayDateValue.setValue(insuranceRespond.getPaydateTo());
		}
		
	}
	
	
	public void initUI(){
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

		ensurebtn = new Button(StringConstants.SUBMIT);
		ensurebtn.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(ensurebtn);
		mainLayout.setComponentAlignment(ensurebtn, Alignment.MIDDLE_CENTER);

	}
	
	public void initEvent(){
		ensurebtn.addClickListener(e->{
			//资源号
			if(!resourceRefValue.getValue().equals("")){
				insuranceRespond.setResourceRef(resourceRefValue.getValue());
			}else
				insuranceRespond.setResourceRef(null);
			//预报状态
			if(yonValue.getValue()){
				insuranceRespond.setPreInsurance("Yes");
			}else
				insuranceRespond.setPreInsurance("No");
			//合同号
			if(!contractRefValue.getValue().equals("")){
				insuranceRespond.setContractRef(contractRefValue.getValue());
			}else
				insuranceRespond.setContractRef(null);
			//船名
			if(shipValue.getValue()!=null){
				Ship ship=(Ship) shipValue.getValue() ;
				insuranceRespond.setShipName(ship.getName());
			}else
				insuranceRespond.setShipName(null);
			//贸易术语
			if(tradeTermsValue.getValue()!=null){
				Item tradeItem=(Item) tradeTermsValue.getValue();
				insuranceRespond.setTraderTerms(tradeItem.getName());
			}else
				insuranceRespond.setTraderTerms(null);
			//客户
			if(counterPartyValue.getValue()!=null){
				Company company = (Company) counterPartyValue.getValue();
				insuranceRespond.setCounteryParty(company.getCompanyCode());			
			}else
				insuranceRespond.setCounteryParty(null);		
			//业务经办人
			if(operationUserValue.getValue()!=null){
				User user =(User) operationUserValue.getValue();
				insuranceRespond.setUserName(user.getUserid());			
			}else
				insuranceRespond.setUserName(null);				
			//保单号
			if(!insuranceRefValue.getValue().equals("")){
				insuranceRespond.setInsuranceRef(insuranceRefValue.getValue());
			}else
				insuranceRespond.setInsuranceRef(null);
			//发票号
			if(!invoiceRefValue.getValue().equals("")){
				insuranceRespond.setInvoiceRef(invoiceRefValue.getValue());
			}else
				insuranceRespond.setInvoiceRef(null);
			//出保单from 
			if(startIssuDateValue.getValue()!=null){
				insuranceRespond.setIssueDateFrom(startIssuDateValue.getValue());
			}else
				insuranceRespond.setIssueDateFrom(null);
			//出保单to
			if(endIssuDateValue.getValue()!=null){
				insuranceRespond.setIssueDateTo(endIssuDateValue.getValue());
			}else
				insuranceRespond.setIssueDateTo(null);
			//付款日期from 
			if(startPayDateValue.getValue()!=null){
				insuranceRespond.setPayDateFrom(startPayDateValue.getValue());
			}else
				insuranceRespond.setPayDateFrom(null);
			//付款日期to
			if(endPayDateValue.getValue()!=null){
				insuranceRespond.setPaydateTo(endPayDateValue.getValue());
			}else
				insuranceRespond.setPaydateTo(null);
			sureAfter();
		});
	}
	
	public GridLayout buildGrid() {
		GridLayout grid = new GridLayout(4, 7);
		grid.setWidth("100%");
		grid.addStyleName("erp-form");
		grid.setSpacing(true);
		
		// 资源号
		Label resourceRefLabel = new Label(StringConstants.CONTRACT_RESOURCE_REF);
		resourceRefLabel.addStyleName("erp-form-label");
		grid.addComponent(resourceRefLabel, 0, 0);
		resourceRefValue = new TextField();
		resourceRefValue.addStyleName("erp-form-control");
		grid.addComponent(resourceRefValue, 1, 0);
		// 出口合同号
		Label contractRefLabel = new Label(StringConstants.SALES_CONTRACT_REF);
		contractRefLabel.addStyleName("erp-form-label");
		grid.addComponent(contractRefLabel, 2, 0);
		contractRefValue = new TextField();
		contractRefValue.addStyleName("erp-form-control");
		grid.addComponent(contractRefValue, 3, 0);		
		
		//船名
		Label shipLabel=new Label(StringConstants.SHIP_NAME);
		shipLabel.addStyleName("erp-form-label");
		grid.addComponent(shipLabel, 0, 1);
		shipValue=new ComboBox();
		List<Ship> shipList=shipService.findAll();
		shipContainer=new BeanItemContainer<Ship>(Ship.class);
		shipContainer.addAll(shipList);
		shipValue.setContainerDataSource(shipContainer);
		shipValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		shipValue.setItemCaptionPropertyId("name");
		shipValue.addStyleName("erp-form-control");
		grid.addComponent(shipValue, 1, 1);
		
		//贸易术语
		Label tradeTermsLabel=new Label(StringConstants.TRADE_TERMS);
		tradeTermsLabel.addStyleName("erp-form-label");
		grid.addComponent(tradeTermsLabel, 2, 1);
		tradeTermsValue=new ComboBox();
		List<Item> tradeList=tradeService.findByGroup(15);
		tradeContainer=new BeanItemContainer<Item>(Item.class);
		tradeContainer.addAll(tradeList);
		tradeTermsValue.setContainerDataSource(tradeContainer);
		tradeTermsValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		tradeTermsValue.setItemCaptionPropertyId("name");
		tradeTermsValue.addStyleName("erp-form-control");
		grid.addComponent(tradeTermsValue, 3, 1);
		
		// 客户
		Label counteryPartyLabel = new Label(StringConstants.COUNTER_PARTY);
		counteryPartyLabel.addStyleName("erp-form-label");
		grid.addComponent(counteryPartyLabel, 0, 2);
		counterPartyValue = new ComboBox();
		List<Company> companyList = 
				companyService.findByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_INSURANCE.getId());
		counterpartValueContainer = new BeanItemContainer<Company>(Company.class);
		counterpartValueContainer.addAll(companyList);
		counterPartyValue.setContainerDataSource(counterpartValueContainer);
		counterPartyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		counterPartyValue.setItemCaptionPropertyId("companyCode");
		counterPartyValue.addStyleName("erp-form-control");
		grid.addComponent(counterPartyValue, 1, 2);

		//发票号
		Label invoiceLabel=new Label(StringConstants.INVOICE_REF);
		invoiceLabel.addStyleName("erp-form-label");
		grid.addComponent(invoiceLabel, 2, 2);
		invoiceRefValue = new TextField();
		invoiceRefValue.addStyleName("erp-form-control");
		grid.addComponent(invoiceRefValue, 3, 2);		

		//预报状态
		Label insurancestatusLabel=new Label(StringConstants.PRE_INSURANCE_STATUS);
		insurancestatusLabel.addStyleName("erp-form-label");
		grid.addComponent(insurancestatusLabel, 0, 3);
		yonValue=new CheckBox();
		grid.addComponent(yonValue, 1, 3);

		// 业务员
		Label operationUserLabel = new Label(StringConstants.OPERATION_USER);
		operationUserLabel.addStyleName("erp-form-label");
		grid.addComponent(operationUserLabel, 2, 3);
		operationUserValue = new ComboBox();
		List<User> userList = userService.findAll();
		userContainer = new BeanItemContainer<User>(User.class);
		userContainer.addAll(userList);
		operationUserValue.setContainerDataSource(userContainer);
		operationUserValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		operationUserValue.setItemCaptionPropertyId("userid");
		operationUserValue.addStyleName("erp-form-control");
		grid.addComponent(operationUserValue, 3, 3);

		//保单号
		Label insuranceRefLabel=new Label(StringConstants.INSURANCE_REF);
		insuranceRefLabel.addStyleName("erp-form-label");
		grid.addComponent(insuranceRefLabel, 0, 4);
		insuranceRefValue=new TextField();
		insuranceRefValue.addStyleName("erp-form-control");
		grid.addComponent(insuranceRefValue, 1, 4);

		// 除保单日
		HorizontalLayout dateLayout = new HorizontalLayout();
		dateLayout.setSpacing(true);
		Label issuDateLabel = new Label(StringConstants.ISSUING_DATE + ":from");
		issuDateLabel.addStyleName("erp-form-label");
		grid.addComponent(issuDateLabel, 0, 5);
		startIssuDateValue = new DateField();
		startIssuDateValue.addStyleName("erp-form-control");
		dateLayout.addComponent(startIssuDateValue);
		Label toLabel = new Label(" to ");
		toLabel.addStyleName("erp-form-label");
		dateLayout.addComponent(toLabel);
		endIssuDateValue = new DateField();
		endIssuDateValue.addStyleName("erp-form-control");
		dateLayout.addComponent(endIssuDateValue);
		grid.addComponent(dateLayout, 1, 5, 3, 5);

		// 付款日期
		HorizontalLayout laycanLayout = new HorizontalLayout();
		laycanLayout.setSpacing(true);
		Label payDateLabel = new Label(StringConstants.LAYCAN + ":from");
		payDateLabel.addStyleName("erp-form-label");
		grid.addComponent(payDateLabel, 0, 6);
		startPayDateValue = new DateField();
		startPayDateValue.addStyleName("erp-form-control");
		laycanLayout.addComponent(startPayDateValue);
		Label tooLabel = new Label(" to ");
		tooLabel.addStyleName("erp-form-label");
		laycanLayout.addComponent(tooLabel);
		endPayDateValue = new DateField();
		endPayDateValue.addStyleName("erp-form-control");
		laycanLayout.addComponent(endPayDateValue);
		grid.addComponent(laycanLayout, 1, 6, 3, 6);
		return grid;
	}
	public void sureAfter() {
		close();
		InsuranceSearch view = (InsuranceSearch) UI.getCurrent().getNavigator().getCurrentView();
		view.search(insuranceRespond);
	}


}
