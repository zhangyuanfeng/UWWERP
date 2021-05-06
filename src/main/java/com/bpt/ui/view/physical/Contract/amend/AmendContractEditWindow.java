package com.bpt.ui.view.physical.Contract.amend;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Contract;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractService;
import com.bpt.service.ItemService;
import com.bpt.service.UserMemeberService;
import com.bpt.service.UserService;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.server.VaadinSession;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.OptionGroup;
import com.vaadin.ui.Panel;
import com.vaadin.v7.ui.TextArea;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class AmendContractEditWindow extends Window{
	private ComboBox paymentDueDatePre;
	private TextField paymentDueDateTxt;
	private TextField ContractRefValue;
	private TextField statusValue;
	private OptionGroup roleValue;
	private DateField contractDateValue;
	private DateField offerConfirmationDateValue;
	private ComboBox contractTypeValue;
	private ErpComboBox CounterpartyValue;
	private ErpComboBox offerCounterpartyValue;
	private ComboBox regardCounterpartyValue;
	private ErpComboBox ICounterpartyValue;
	private ErpComboBox SCounterpartyValue;
	private ComboBox TraderValue;
	private ErpComboBox BrokerValue;
	private TextField CounterpartyRefValue;
	private ComboBox OperationUserValue;
	private TextField ciqDueDateValue;
	private TextArea paymentTermsRemarksValue;
	private TextArea additionalRemarksValue;
	private TextField signerValue;
	private Label signerLabel;
	private TextField contractLanguageValue;
	private Label contractLanguageLabel;
	private TextField applicableLawValue;
	private Label applicableLawLabel;
	private TextField arbitrationPlaceValue;
	private Label arbitrationPlaceLabel;
	private TextArea strategyValue;
	private ComboBox PaymentTermsValue;
	private ComboBox TeamValue;
	private BeanItemContainer<CompanyTeam> TeamContainer;
	private Button saveBtn;
	private Label paymentDueDate;
	private Label dayLabel;
	private DateField paymentDueDateDte;
    @Autowired
	private ItemService itemService;
    @Autowired
	private CompanyService companyService;
    @Autowired
    private UserService userService;
    @Autowired
    private ContractService contractService;
    @Autowired
    private UserMemeberService userMemeberService;
    
    private Contract contract;
	
	@PostConstruct
	public void init(){
		initUI();
		initEvent();
	}
	
	public void initUI(){
		setCaption(StringConstants.EDIT_CONTRACT);
		center();
		setModal(true);
		Panel panel =new Panel();
		setContent(panel);
		
		VerticalLayout mainLayout=new VerticalLayout();
		mainLayout.setMargin(true);
		panel.setContent(mainLayout);
		
		GridLayout gridInfo=buildGrid();
		mainLayout.addComponent(gridInfo);	
		
		saveBtn=new Button(StringConstants.SAVE);
		saveBtn.addStyleName("erp-btn erp-primary");
		mainLayout.addComponent(saveBtn);	
		mainLayout.setComponentAlignment(saveBtn, Alignment.MIDDLE_CENTER);
	}
	
	public void initEvent(){
		
		valueChangeEvent();
		
		
		saveBtn.addClickListener(e->{
			if (!check())
				return;
             save();
		});
	}
	
	//必输项判断
	public  Boolean  check(){
		if (roleValue.getValue() == null || roleValue.getValue().equals("")) {
			NotificationUtil.error("Role can not be null");
			return false;
		}
		if (CounterpartyValue.getValue() == null || CounterpartyValue.getValue().equals("")) {
			NotificationUtil.error("Contract Counterparyt can not be null");
			return false;
		}
		if (contractTypeValue.getValue() == null || contractTypeValue.getValue().equals("")) {
			NotificationUtil.error("Contract Type can not be null");
			return false;
		}
		if (TraderValue.getValue() == null || TraderValue.getValue().equals("")) {
			NotificationUtil.error("Trader can not be null");
			return false;
		}
		if (TeamValue.getValue() == null) {
			NotificationUtil.error("Int. BU can not be null");
			return false;
		}
		if (PaymentTermsValue.getValue() == null || PaymentTermsValue.getValue().equals("")) {
			NotificationUtil.error("PaymentTermsValue can not be null");
			return false;
		}
		if (paymentDueDateDte.isVisible()){
			if(paymentDueDateDte.getValue() == null){
				NotificationUtil.error("Date can not be null");
				return false;
			}
		}
		
		if(paymentDueDateTxt.isVisible()){
			if(paymentDueDateTxt.getValue().trim().equals("")){
				NotificationUtil.error("Date can not be null");
				return false;
			}
		}
			
		return true;
	}
	
	//保存
	public void save(){
		contract.setContractId(ContractRefValue.getValue());
		contract.setRoleId((Item) roleValue.getValue());
		contract.setContractDate(contractDateValue.getValue());
		contract.setContractTypeId((Item) contractTypeValue.getValue());
		contract.setCounterpartyId((Company) CounterpartyValue.getValue());
		contract.setRegardCounterpartyId((Company) regardCounterpartyValue.getValue());
		contract.setUpdateBy(getCurrentUser());
		contract.setUpdateTime(new Date());

		if (ICounterpartyValue.getValue() != null)
			contract.setShipCounterpartyId((Company) ICounterpartyValue.getValue());

		if (SCounterpartyValue.getValue() != null)
			contract.setInvoiceCounterpartyId((Company) SCounterpartyValue.getValue());

		if (TraderValue.getValue() != null)
			contract.setTraderId((User) TraderValue.getValue());

		contract.setOperationUserId(getCurrentUser());

		if (BrokerValue.getValue() != null)
			contract.setBroker((Company) BrokerValue.getValue());

		if (PaymentTermsValue.getValue() != null)
			contract.setPaymentTermId((Item) PaymentTermsValue.getValue());

		if (additionalRemarksValue.getValue() == null || additionalRemarksValue.getValue().equals(""))
			contract.setAdditionalRemarks(null);
		else
			contract.setAdditionalRemarks(additionalRemarksValue.getValue());
		//
		if(signerValue.getValue()==null || signerValue.getValue().equals("")) {
			contract.setSigner(null);
		}else {
			contract.setSigner(signerValue.getValue());
		}
		//
		contract.setContractLanguage(contractLanguageValue.isEmpty()?null:contractLanguageValue.getValue());
		contract.setApplicableLaw(applicableLawValue.isEmpty()?null:applicableLawValue.getValue());
		contract.setArbitrationPlace(arbitrationPlaceValue.isEmpty()?null:arbitrationPlaceValue.getValue());
		//
		if (OperationUserValue.getValue() != null)
			contract.setOperationUserId((User) OperationUserValue.getValue());

		if (CounterpartyRefValue.getValue() != null)
			contract.setCounterpartyRef(CounterpartyRefValue.getValue());
		else
			contract.setCounterpartyRef(null);

		if (offerConfirmationDateValue.getValue() == null || offerConfirmationDateValue.equals(""))
			contract.setOfferConfirmationDate(null);
		else
			contract.setOfferConfirmationDate(offerConfirmationDateValue.getValue());

		if (ciqDueDateValue.getValue() == null || ciqDueDateValue.getValue().equals(""))
			contract.setCiqDueDate(null);
		else
			contract.setCiqDueDate(Integer.parseInt(ciqDueDateValue.getValue()));

		if (paymentTermsRemarksValue.getValue() == null || paymentTermsRemarksValue.getValue().equals(""))
			contract.setPaymentTermsRemarks(null);
		else
			contract.setPaymentTermsRemarks(paymentTermsRemarksValue.getValue());

		// Strategy
		if (strategyValue.getValue() == null || strategyValue.getValue().equals(""))
			contract.setStrategy(null);
		else
			contract.setStrategy(strategyValue.getValue());
		// Offer Counterparty
		if (offerCounterpartyValue.getValue() != null)
			contract.setOfferCounterparty((Company) offerCounterpartyValue.getValue());

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		
		if (paymentDueDatePre.getValue() == null )
			contract.setPaymentDueDate(null);
		else{
			if (paymentDueDatePre.getValue().equals("DD")) {
				String d = "";
				if (paymentDueDateDte.getValue() != null)
					d = sdf.format(paymentDueDateDte.getValue());
				contract.setPaymentDueDate(paymentDueDatePre.getValue() + d);
			} else {
				contract.setPaymentDueDate(paymentDueDatePre.getValue() + paymentDueDateTxt.getValue());
			}
		}

		if (TeamValue.getValue() != null) {
			contract.setCostCenter((CompanyTeam) TeamValue.getValue());
		}
		// 保存
		contract = contractService.save(contract);
		saveAfter();
	}
	
	public void saveAfter(){
		close();		
	}
	
	public GridLayout buildGrid(){
		GridLayout grid=new GridLayout(6, 12);
		grid.setSpacing(true);
		grid.addStyleName("erp-form");
		// ****************************** Line 1 *****************************
		// Contract Reference
		Label ContractReference = new Label(StringConstants.CONTRACT_REFERENCE);
		ContractReference.addStyleName("erp-form-label");
		ContractRefValue = new TextField();
		ContractRefValue.addStyleName("erp-form-control");

		// Role
		Label Role = new Label(StringConstants.BUY_SELL);
		Role.addStyleName("erp-form-label");
		roleValue = new OptionGroup();
		roleValue.addStyleName("erp-radio");
		roleValue.addStyleName("horizontal");
		roleValue.setRequired(true);
		roleValue.setRequiredError("Buy/Sell can not be null.");
		ItemGroup roleValueGroup = new ItemGroup();
		roleValueGroup.setId(ItemConstants.GROUP_CONTRACT_ROLE);
		List<Item> roleValueList = itemService.findByItemGroup(roleValueGroup);
		BeanItemContainer<Item> roleValueContainer = new BeanItemContainer<Item>(Item.class);
		roleValueContainer.addAll(roleValueList);
		roleValue.setContainerDataSource(roleValueContainer);
		roleValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		roleValue.setEnabled(false);
		roleValue.setItemCaptionPropertyId("name");

		// Status
		Label statusLabel = new Label(StringConstants.STATUS);
		statusLabel.addStyleName("erp-form-label");
		statusValue = new TextField();
		statusValue.setEnabled(false);
		statusValue.addStyleName("erp-form-control");

		// ****************************** Line 2 *****************************
		// Offer Counterparty
		Label offerCounterparty = new Label(StringConstants.Offer_Counterparty);
		offerCounterparty.addStyleName("erp-form-label");
		offerCounterpartyValue = new ErpComboBox();
		offerCounterpartyValue.addStyleName("erp-form-control");
		List<Company> offerCounterpartyValueList = companyService.findActiveExcludeChinese();
		BeanItemContainer<Company> offerCounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		offerCounterpartyValueContainer.addAll(offerCounterpartyValueList);
		offerCounterpartyValue.setContainerDataSource(offerCounterpartyValueContainer);
		

		// Contract Counterparty
		Label Counterparty = new Label(StringConstants.Contract_Counterparty);
		Counterparty.addStyleName("erp-form-label");
		CounterpartyValue = new ErpComboBox();
		CounterpartyValue.addStyleName("erp-form-control");
		CounterpartyValue.setRequired(true);
		CounterpartyValue.setRequiredError("Contract Counterparty can not be null.");
		List<Company> CounterpartyValueList = companyService.findActiveExcludeChinese();
		BeanItemContainer<Company> CounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		CounterpartyValueContainer.addAll(CounterpartyValueList);
		CounterpartyValue.setContainerDataSource(CounterpartyValueContainer);

		// LC issuer
		Label Scounterparty = new Label(StringConstants.LC_BENEFICIARY);
		Scounterparty.addStyleName("erp-form-label");
		SCounterpartyValue = new ErpComboBox();
		SCounterpartyValue.addStyleName("erp-form-control");
		List<Company> SCounterpartyValueList = 
				companyService.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId());
		BeanItemContainer<Company> SCounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		SCounterpartyValueContainer.addAll(SCounterpartyValueList);
		SCounterpartyValue.setContainerDataSource(SCounterpartyValueContainer);

		// ****************************** Line 3 *****************************
		// Settlement Counterparty
		Label Icounterparty = new Label(StringConstants.Settlement_Counterparty);
		Icounterparty.addStyleName("erp-form-label");
		ICounterpartyValue = new ErpComboBox();
		ICounterpartyValue.addStyleName("erp-form-control");
		List<Company> ICounterpartyValueList = 
				companyService.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId());
		BeanItemContainer<Company> ICounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		ICounterpartyValueContainer.addAll(ICounterpartyValueList);
		ICounterpartyValue.setContainerDataSource(ICounterpartyValueContainer);

		// Regard as Counterparty
		Label regardCounterparty = new Label(StringConstants.Regard_as_Counterpart);
		regardCounterparty.addStyleName("erp-form-label");
		regardCounterpartyValue = new ComboBox();
		regardCounterpartyValue.addStyleName("erp-form-control");
		List<Company> regardCounterpartyValueList = 
				companyService.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId());
		BeanItemContainer<Company> regardCounterpartyValueContainer = new BeanItemContainer<Company>(Company.class);
		regardCounterpartyValueContainer.addAll(regardCounterpartyValueList);
		regardCounterpartyValue.setContainerDataSource(regardCounterpartyValueContainer);
		// 设置公司的显示的标题
		// 设置模式
		regardCounterpartyValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		// 设置标题
		List<Company> companys = regardCounterpartyValueContainer.getItemIds();
		for (Company company : companys) {
			String caption = company.getCompanyNameCn() == null || company.getCompanyNameCn().equals("")
					? company.getCompanyName() : company.getCompanyNameCn();
			regardCounterpartyValue.setItemCaption(company, caption);
		}

		// Broker
		Label Broker = new Label(StringConstants.Broker);
		Broker.addStyleName("erp-form-label");
		BrokerValue = new ErpComboBox();
		BrokerValue.addStyleName("erp-form-control");
		List<Company> BrokerValueList = 
				companyService.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_TRADE_BROKER.getId());
		BeanItemContainer<Company> BrokerValueContainer = new BeanItemContainer<Company>(Company.class);
		BrokerValueContainer.addAll(BrokerValueList);
		BrokerValue.setContainerDataSource(BrokerValueContainer);

		// ****************************** Line 4 *****************************
		// Contract Date:
		Label ContractDate = new Label(StringConstants.Contract_Date);
		ContractDate.addStyleName("erp-form-label");
		contractDateValue = new DateField();
		contractDateValue.addStyleName("erp-form-control");
		contractDateValue.setDateFormat("yyyy-MM-dd");

		// Offer Confirmation Date
		Label offerConfirmationDate = new Label(StringConstants.Offer_Confirmation_Date);
		offerConfirmationDate.addStyleName("erp-form-label");
		offerConfirmationDateValue = new DateField();
		offerConfirmationDateValue.addStyleName("erp-form-control");
		offerConfirmationDateValue.setDateFormat("yyyy-MM-dd");

		// Contract Type
		Label ContractType = new Label(StringConstants.Contract_Type);
		ContractType.addStyleName("erp-form-label");
		contractTypeValue = new ComboBox();
		contractTypeValue.addStyleName("erp-form-control");
		contractTypeValue.setRequired(true);
		contractTypeValue.setRequiredError("Contract Type can not be null.");
		ItemGroup contractTypeGroup = new ItemGroup();
		contractTypeGroup.setId(ItemConstants.GROUP_CONTRACT_TYPE);
		List<Item> contractTypeList = itemService.findByItemGroup(contractTypeGroup);
		BeanItemContainer<Item> contractTypeValueContainer = new BeanItemContainer<Item>(Item.class);
		contractTypeValueContainer.addAll(contractTypeList);
		contractTypeValue.setContainerDataSource(contractTypeValueContainer);
		contractTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		contractTypeValue.setItemCaptionPropertyId("name");

		// ****************************** Line 5 *****************************
		// Counterparty Ref
		Label CounterpartyRef = new Label(StringConstants.Counterparty_Ref);
		CounterpartyRef.addStyleName("erp-form-label");
		CounterpartyRefValue = new TextField();
		CounterpartyRefValue.addStyleName("erp-form-control");

		CounterpartyRefValue
				.addValidator(new StringLengthValidator("The Counterparty Ref must be 0-50 characters.", 0, 50, true));

		// CIQ Due Date
		Label ciqDueDateLabel = new Label(StringConstants.CIQ_Due_Date);
		ciqDueDateLabel.addStyleName("erp-form-label");
		ciqDueDateValue = new TextField();
		ciqDueDateValue.addValidator(new RegexpValidator("^\\d{1,10}$", "The CIQ Due Date is a positive Integer."));
		ciqDueDateValue.addStyleName("erp-form-control");

		// ****************************** Line 6 *****************************
		// Trader
		Label Trader = new Label(StringConstants.Trader);
		Trader.addStyleName("erp-form-label");

		TraderValue = new ComboBox();
		TraderValue.setRequired(true);
		TraderValue.setRequiredError("Trader can not be null.");
		TraderValue.addStyleName("erp-form-control");
		List<User> TraderValueList = userService.findTrader();
		BeanItemContainer<User> TraderValueContainer = new BeanItemContainer<User>(User.class);
		TraderValueContainer.addAll(TraderValueList);
		TraderValue.setContainerDataSource(TraderValueContainer);
		TraderValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		TraderValue.setItemCaptionPropertyId("userid");

		// Cost Center
		Label CostCenter = new Label(StringConstants.Int_BU);
		CostCenter.addStyleName("erp-form-label");
		TeamValue = new ComboBox();
		TeamValue.addStyleName("erp-form-control");
		TeamValue.setRequired(true);
		TeamValue.setRequiredError("Int. BU can not be null.");
		TeamContainer = new BeanItemContainer<CompanyTeam>(CompanyTeam.class);
		TeamValue.setContainerDataSource(TeamContainer);
		TeamValue.setItemCaptionMode(ItemCaptionMode.EXPLICIT);

		// Operation User
		Label OperationUser = new Label(StringConstants.OPERATION_USER);
		OperationUser.addStyleName("erp-form-label");
		OperationUserValue = new ComboBox();
		OperationUserValue.addStyleName("erp-form-control");
		OperationUserValue.setRequired(true);
		OperationUserValue.setRequiredError("Operation User can not be null.");
		List<User> OperationUserValueList = userService.findTraderAndOperationUser();
		BeanItemContainer<User> OperationUserValueContainer = new BeanItemContainer<User>(User.class);
		OperationUserValueContainer.addAll(OperationUserValueList);
		OperationUserValue.setContainerDataSource(OperationUserValueContainer);
		OperationUserValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		OperationUserValue.setItemCaptionPropertyId("userid");
		grid.addComponent(OperationUser, 4, 5);
		grid.addComponent(OperationUserValue, 5, 5);

		// ****************************** Line 7 *****************************
		// PaymentDueDate
		paymentDueDate = new Label();
		paymentDueDate.addStyleName("erp-form-label");
		HorizontalLayout paymentDueDateLayout = new HorizontalLayout();
		paymentDueDateLayout.setWidth("250px");
		paymentDueDatePre = new ComboBox();
		paymentDueDatePre.setWidth("80px");
		paymentDueDatePre.setNullSelectionItemId("");
		// 设置模式
		paymentDueDatePre.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
		// 设置标题
		paymentDueDatePre.addItem("LD");
		paymentDueDatePre.setItemCaption("LD", StringConstants.LD);
		paymentDueDatePre.addItem("CD");
		paymentDueDatePre.setItemCaption("CD", StringConstants.CD);
		paymentDueDatePre.addItem("DD");
		paymentDueDatePre.setItemCaption("DD", StringConstants.DD);
		
		VerticalLayout varyLayout = new VerticalLayout();
		dayLabel = new Label("days");
		paymentDueDateTxt = new TextField();
		paymentDueDateTxt.setWidth("70px");
		paymentDueDateTxt.setRequired(true);
		paymentDueDateTxt.addValidator(new RegexpValidator("^\\d{1,10}$", "The Days is a positive Integer."));
		paymentDueDateLayout.addComponents(paymentDueDatePre, varyLayout,dayLabel);
		
		varyLayout.addComponent(paymentDueDateTxt);
		varyLayout.setComponentAlignment(paymentDueDateTxt, Alignment.MIDDLE_LEFT);
		
		paymentDueDateDte = new DateField();
		varyLayout.addComponent(paymentDueDateDte);
		varyLayout.setComponentAlignment(paymentDueDateDte, Alignment.MIDDLE_LEFT);
		paymentDueDateDte.setVisible(true);
		paymentDueDateDte.setRequired(true);
		paymentDueDateDte.setWidth("120px");
		paymentDueDateDte.setDateFormat("yyyy-MM-dd");
		paymentDueDateDte.setRequiredError("Date can not be null.");

		// Payment Terms
		Label PaymentTerms = new Label(StringConstants.Payment_Terms);
		PaymentTerms.addStyleName("erp-form-label");

		PaymentTermsValue = new ComboBox();
		PaymentTermsValue.addStyleName("erp-form-control");
		PaymentTermsValue.setRequired(true);
		PaymentTermsValue.setRequiredError("Payment Terms can not be null.");
		ItemGroup PaymentTermsValueGroup = new ItemGroup();
		PaymentTermsValueGroup.setId(ItemConstants.GROUP_PAYMENT_TERM);
		List<Item> PaymentTermsValueList = itemService.findByItemGroup(PaymentTermsValueGroup);
		BeanItemContainer<Item> PaymentTermsValueContainer = new BeanItemContainer<Item>(Item.class);
		PaymentTermsValueContainer.addAll(PaymentTermsValueList);
		PaymentTermsValue.setContainerDataSource(PaymentTermsValueContainer);
		PaymentTermsValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		PaymentTermsValue.setItemCaptionPropertyId("name");

		// ****************************** Line 8 *****************************
		// Payment Terms Remarks
		Label paymentTermsRemarksLabel = new Label(StringConstants.Payment_Terms_Remarks);
		paymentTermsRemarksLabel.addStyleName("erp-form-label");
		paymentTermsRemarksValue = new TextArea();
		paymentTermsRemarksValue.setHeight("60px");
		paymentTermsRemarksValue.setWidth("100%");
		// paymentTermsRemarksValue.addStyleName("erp-form-control");

		// ****************************** Line 9 *****************************
		// Strategy
		Label strategyLabel = new Label(StringConstants.Strategy);
		strategyLabel.addStyleName("erp-form-label");
		strategyValue = new TextArea();
		strategyValue.setHeight("60px");
		strategyValue.setWidth("100%");
		// strategyValue.addStyleName("erp-form-control");

		// ****************************** Line 10 *****************************
		// Additional Remarks
		Label additionalRemarksLabel = new Label(StringConstants.Additional_Remarks);
		additionalRemarksLabel.addStyleName("erp-form-label");
		additionalRemarksValue = new TextArea();
		additionalRemarksValue.setHeight("60px");
		additionalRemarksValue.setWidth("100%");
		// additionalRemarksValue.addStyleName("erp-form-control");
		
		//
		signerLabel = new Label(StringConstants.SIGNER);
		signerLabel.addStyleName("erp-form-label");
		signerValue = new TextField();
		//
		contractLanguageLabel = new Label(StringConstants.CONTRACT_LANGUAGE);
		contractLanguageLabel.addStyleName("erp-form-label");
		contractLanguageValue = new TextField();
		//
		applicableLawLabel = new Label(StringConstants.APPLICABLE_LAW);
		applicableLawLabel.addStyleName("erp-form-label");
		applicableLawValue = new TextField();

		//
		arbitrationPlaceLabel = new Label(StringConstants.ARBITRATION_PLACE);
		arbitrationPlaceLabel.addStyleName("erp-form-label");
		arbitrationPlaceValue = new TextField();

		grid.addComponent(ContractReference, 0, 0);
		grid.addComponent(ContractRefValue, 1, 0);
		grid.addComponent(Role, 2, 0);
		grid.addComponent(roleValue, 3, 0);
		grid.addComponent(statusLabel, 4, 0);
		grid.addComponent(statusValue, 5, 0);
		grid.addComponent(offerCounterparty, 0, 1);
		grid.addComponent(offerCounterpartyValue, 1, 1);
		grid.addComponent(Counterparty, 2, 1);
		grid.addComponent(CounterpartyValue, 3, 1);
		grid.addComponent(Scounterparty, 4, 1);
		grid.addComponent(SCounterpartyValue, 5, 1);
		grid.addComponent(Icounterparty, 0, 2);
		grid.addComponent(ICounterpartyValue, 1, 2);
		grid.addComponent(regardCounterparty, 2, 2);
		grid.addComponent(regardCounterpartyValue, 3, 2);
		grid.addComponent(Broker, 4, 2);
		grid.addComponent(BrokerValue, 5, 2);
		grid.addComponent(ContractDate, 0, 3);
		grid.addComponent(contractDateValue, 1, 3);
		grid.addComponent(offerConfirmationDate, 2, 3);
		grid.addComponent(offerConfirmationDateValue, 3, 3);
		grid.addComponent(ContractType, 4, 3);
		grid.addComponent(contractTypeValue, 5, 3);
		grid.addComponent(CounterpartyRef, 0, 4);
		grid.addComponent(CounterpartyRefValue, 1, 4);
		grid.addComponent(ciqDueDateLabel, 2, 4);
		grid.addComponent(ciqDueDateValue, 3, 4);
		grid.addComponent(Trader, 0, 5);
		grid.addComponent(TraderValue, 1, 5);
		grid.addComponent(CostCenter, 2, 5);
		grid.addComponent(TeamValue, 3, 5);
		grid.addComponent(PaymentTerms, 0, 6);
		grid.addComponent(PaymentTermsValue, 1, 6);
		grid.addComponent(paymentDueDate, 2, 6);
		grid.addComponent(paymentDueDateLayout, 3, 6);
		grid.addComponent(paymentTermsRemarksLabel, 0, 7);
		grid.addComponent(paymentTermsRemarksValue, 1, 7, 5, 7);
		grid.addComponent(strategyLabel, 0, 8);
		grid.addComponent(strategyValue, 1, 8, 5, 8);
		grid.addComponent(additionalRemarksLabel, 0, 9);
		grid.addComponent(additionalRemarksValue, 1, 9, 5, 9);
		grid.addComponent(signerLabel, 0, 10);
		grid.addComponent(signerValue, 1, 10);
		grid.addComponent(contractLanguageLabel, 2, 10);
		grid.addComponent(contractLanguageValue, 3, 10);
		grid.addComponent(applicableLawLabel, 4, 10);
		grid.addComponent(applicableLawValue, 5, 10);
		grid.addComponent(arbitrationPlaceLabel, 0, 11);
		grid.addComponent(arbitrationPlaceValue, 1, 11);
		return grid;
	}
	
	public void initData(Contract contract){
		this.contract =contract;
		ContractRefValue.setValue(contract.getContractId());
		roleValue.setValue(contract.getRoleId());
		statusValue.setValue(contract.getStatusId().getStatusName());
		offerCounterpartyValue.setValue(contract.getOfferCounterparty());
		
		if(contract.getCounterpartyId()!=null)
			CounterpartyValue.setValue(contract.getCounterpartyId());
		else
			CounterpartyValue.setValue(contract.getOfferCounterparty());

		SCounterpartyValue.setValue(contract.getShipCounterpartyId());
		
		ICounterpartyValue.setValue(contract.getInvoiceCounterpartyId());

		regardCounterpartyValue.select(contract.getRegardCounterpartyId());

		BrokerValue.setValue(contract.getBroker());
		
		contractDateValue.setValue(contract.getContractDate());
		
		offerConfirmationDateValue.setValue(contract.getOfferConfirmationDate());
		
		contractTypeValue.setValue(contract.getContractTypeId());
		
		if (contract.getCounterpartyRef() != null && !contract.getCounterpartyRef().equals(""))
			CounterpartyRefValue.setValue(contract.getCounterpartyRef());

		if (contract.getCiqDueDate() != null && !contract.getCiqDueDate().equals(""))
			ciqDueDateValue.setValue(contract.getCiqDueDate().toString());

		TraderValue.setValue(contract.getTraderId());
		
		TeamValue.setValue(contract.getCostCenter());
		
		OperationUserValue.setValue(contract.getOperationUserId());
		
		PaymentTermsValue.setValue(contract.getPaymentTermId());
						
		Item its = (Item) PaymentTermsValue.getValue();
		if (its != null) {
			if (its.getName().equals("L/C")) {
				paymentDueDate.setValue(StringConstants.LATEST_LC_ISSUE_DATE+":");
			} else {
				paymentDueDate.setValue(StringConstants.LATEST_PAYMENT_DUE_DATE+":");
				paymentDueDatePre.addItem("BD");
				paymentDueDatePre.setItemCaption("BD", "Before Laycan Start");
			}
		} else {
			paymentDueDate.setValue(StringConstants.LATEST_LC_ISSUE_DATE+":");
		}
		
		String name = contract.getPaymentDueDate();
		String lastName = "";
		if (name != null) {
			String preName = name.substring(0, 2);
			if (preName.equals("LD")) {
				paymentDueDatePre.select("LD");
			} else if (preName.equals("CD")) {
				paymentDueDatePre.select("CD");
			} else if (preName.equals("DD")) {
				paymentDueDatePre.select("DD");
			} else if (preName.equals("BD")){
				paymentDueDatePre.select("BD");
			}
		}
		if(paymentDueDatePre.getValue().equals("DD")){
			dayLabel.setVisible(false);
		}		
		if (contract.getPaymentDueDate() != null) {
			String paymentDueDatevalue = contract.getPaymentDueDate();
			if (!StringUtils.isTrimEmpty(paymentDueDatevalue)) {
				if (paymentDueDatevalue.startsWith("DD")) {
					paymentDueDatePre.select("DD");

					String str = paymentDueDatevalue.substring(2, paymentDueDatevalue.length());
					Date date = null;
					DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
					try {
						if (!StringUtils.isTrimEmpty(str))
							date = df.parse(str);
					} catch (java.text.ParseException e1) {
						e1.printStackTrace();
					}
					dayLabel.setVisible(false);
					paymentDueDateDte.setValue(date);
					paymentDueDateDte.setVisible(true);
					paymentDueDateDte.setRequired(true);

					paymentDueDateTxt.setVisible(false);
					paymentDueDateTxt.setRequired(false);

				} else {
					if (paymentDueDatevalue.startsWith("LD")) {
						paymentDueDatePre.select("LD");
					} else if (paymentDueDatevalue.startsWith("CD")) {
						paymentDueDatePre.select("CD");
					} else if (paymentDueDatevalue.startsWith("BD")){
						paymentDueDatePre.select("BD");
					}

					paymentDueDateDte.setVisible(false);
					paymentDueDateDte.setRequired(false);
					dayLabel.setVisible(true);
					paymentDueDateTxt.setValue(paymentDueDatevalue.substring(2, paymentDueDatevalue.length()));
					paymentDueDateTxt.setVisible(true);
					paymentDueDateTxt.setRequired(true);
				}
			}
		}

		//paymentDueDateTxt.setValue(contract.getPaymentDueDate());
				
		if (contract.getPaymentTermsRemarks() != null && !contract.getPaymentTermsRemarks().equals(""))
			paymentTermsRemarksValue.setValue(contract.getPaymentTermsRemarks());

		if (contract.getStrategy() != null && !contract.getStrategy().equals(""))
			strategyValue.setValue(contract.getStrategy());

		if (contract.getAdditionalRemarks() != null && !contract.getAdditionalRemarks().equals(""))
			additionalRemarksValue.setValue(contract.getAdditionalRemarks());		
		
		if(contract.getSigner()!=null && !contract.getSigner().equals(""))
			signerValue.setValue(contract.getSigner());
		
		if(contract.getContractLanguage()!=null && !contract.getContractLanguage().equals(""))
			contractLanguageValue.setValue(contract.getContractLanguage());
		
		if(contract.getApplicableLaw()!=null && !contract.getApplicableLaw().equals(""))
			applicableLawValue.setValue(contract.getApplicableLaw());
		
		if(contract.getArbitrationPlace()!=null && !contract.getArbitrationPlace().equals(""))
			arbitrationPlaceValue.setValue(contract.getArbitrationPlace());
	}
	
	
	
	public void valueChangeEvent(){
		ContractRefValue.addValueChangeListener(e -> {
			try {
				ContractRefValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				ContractRefValue.setValidationVisible(true);
			}
		});

		roleValue.addValueChangeListener(e -> {
			try {
				roleValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				roleValue.setValidationVisible(true);
			}
		});

		contractTypeValue.addValueChangeListener(e -> {
			try {
				contractTypeValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				contractTypeValue.setValidationVisible(true);
			}
		});

		TraderValue.addValueChangeListener(e -> {
			TeamContainer.removeAllItems();

			if (e.getProperty().getValue() == null) {

			} else {
				User user = (User) e.getProperty().getValue();

				List<CompanyTeam> teamList = userMemeberService.findTeamByUserAndDepartmentName(user,
						StringConstants.BUSS_DEPARTMENT);

				TeamContainer.removeAllItems();
				TeamContainer.addAll(teamList);

				// 设置标题
				for (CompanyTeam team : teamList) {
					String teamNmae = StringUtils.ObjectToString(team.getName());
					String companyCode = "";
					if (team.getDepartment() != null && team.getDepartment().getCompany() != null)
						companyCode = StringUtils.ObjectToString(team.getDepartment().getCompany().getCompanyCode());

					TeamValue.setItemCaption(team, teamNmae + "(" + companyCode + ")");
				}

				// TeamValue.setRequired(true);
			}
		});

		TeamValue.addValueChangeListener(e -> {
			try {
				if (TeamValue.isRequired()) {
					TeamValue.validate();
				}
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				TeamValue.setValidationVisible(true);
			}
			if(TeamValue.getValue()!=null) {
				CompanyTeam companyTeam= (com.bpt.entity.CompanyTeam) TeamValue.getValue();
				boolean isVisible = companyTeam.getCostCenterCode().equals("1010406");
				signerValue.setVisible(isVisible);
				signerLabel.setVisible(isVisible);
				contractLanguageValue.setVisible(isVisible);
				contractLanguageLabel.setVisible(isVisible);
				applicableLawValue.setVisible(isVisible);
				applicableLawLabel.setVisible(isVisible);
				arbitrationPlaceValue.setVisible(isVisible);
				arbitrationPlaceLabel.setVisible(isVisible);				
			}
		});

		CounterpartyRefValue.addValueChangeListener(e -> {
			try {
				CounterpartyRefValue.validate();
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.error(invalidValueException.getMessage());
				CounterpartyRefValue.setValidationVisible(true);
			}
		});

		TraderValue.addValueChangeListener(e -> {
			if (TraderValue.getValue() == null) {
				TeamContainer.removeAllItems();
				return;
			}

			List<CompanyTeam> teamList = userMemeberService
					.findTeamByUserAndDepartmentName((User) TraderValue.getValue(), StringConstants.BUSS_DEPARTMENT);

			TeamContainer.removeAllItems();
			TeamContainer.addAll(teamList);

			// 设置标题
			for (CompanyTeam team : teamList) {
				String teamNmae = StringUtils.ObjectToString(team.getName());
				String companyCode = "";
				if (team.getDepartment() != null && team.getDepartment().getCompany() != null)
					companyCode = StringUtils.ObjectToString(team.getDepartment().getCompany().getCompanyCode());

				TeamValue.setItemCaption(team, teamNmae + "(" + companyCode + ")");
			}
		});

		offerCounterpartyValue.addValueChangeListener(e -> {
			Company company = (Company) offerCounterpartyValue.getValue();
			if (company != null) {
				CounterpartyValue.setValue(company);
			}
		});

		CounterpartyValue.addValueChangeListener(e -> {
			Company company = (Company) CounterpartyValue.getValue();
			if (company != null) {
				SCounterpartyValue.setValue(company);
			}
		});

		SCounterpartyValue.addValueChangeListener(e -> {
			Company company = (Company) SCounterpartyValue.getValue();
			if (company != null) {
				ICounterpartyValue.setValue(company);
			}
		});
		
		PaymentTermsValue.addValueChangeListener(e -> {
			Item it = (Item) PaymentTermsValue.getValue();
			if (it != null) {
				if (it.getName().equals("L/C")) {
					paymentDueDate.setValue(StringConstants.LATEST_LC_ISSUE_DATE+":");
					if(!paymentDueDatePre.getItemCaption("BD").equals("")){
						paymentDueDatePre.removeItem("BD");	
					}
				} else {
					paymentDueDate.setValue(StringConstants.LATEST_PAYMENT_DUE_DATE+":");
					paymentDueDatePre.addItem("BD");
					paymentDueDatePre.setItemCaption("BD", "Before Laycan Start");
				}
			} else {
				paymentDueDate.setValue(StringConstants.LATEST_LC_ISSUE_DATE+":");
				if(!paymentDueDatePre.getItemCaption("BD").equals("")){
					paymentDueDatePre.removeItem("BD");	
				}
			}
		});
		
		paymentDueDatePre.addValueChangeListener(e -> {
			if (paymentDueDatePre.getValue() != null) {
				if (paymentDueDatePre.getValue().equals("DD")) {
					paymentDueDateDte.setVisible(true);
					paymentDueDateDte.setRequired(true);

					dayLabel.setVisible(false);
					paymentDueDateTxt.setVisible(false);
					paymentDueDateTxt.setRequired(false);
				} else if (paymentDueDatePre.getValue().equals("LD") || paymentDueDatePre.getValue().equals("CD") || paymentDueDatePre.getValue().equals("BD")) {
					paymentDueDateDte.setVisible(false);
					paymentDueDateDte.setRequired(false);

					paymentDueDateTxt.setValue("");
					dayLabel.setVisible(true);
					paymentDueDateTxt.setVisible(true);
					paymentDueDateTxt.setRequired(true);
				}
			}

		});		
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

}
