package com.bpt.ui.view.physical.Contract.LC;

import java.text.DecimalFormat;
import java.util.Date;
import java.util.List;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.BankAccount;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.User;
import com.bpt.service.BankAccountService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractPaymentDetailService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.service.LCService;
import com.bpt.service.UserService;
import com.bpt.ui.view.physical.Contract.Invoice.InvoiceRefresh;
import com.constant.ItemConstants;
import com.vaadin.data.Validator.InvalidValueException;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.data.validator.RegexpValidator;
import com.vaadin.data.validator.StringLengthValidator;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.ComboBox;
import com.vaadin.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Notification;
import com.vaadin.ui.OptionGroup;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class AddLCWindow extends Window {
	
	private OptionGroup ImportedValue;
	private DateField RequestDateValue;
	private Label StatusValue;
	private ComboBox LegalEntityValue;
	private TextField TaglValue;
	private TextField InternalRefValue;
	private TextField DocCreditValue;
	private OptionGroup SightUsanceValue;
	private OptionGroup BackToBackValue;
	private OptionGroup RedClauseValue;
	private ComboBox LCTypeValue;
	private ComboBox FormOfCreditValue;
	private ComboBox ApplicationRuleValue;
	private ComboBox ApplicantValue;
	private ComboBox BeneficiaryValue;
	private OptionGroup ReImbursementValue;
	private ComboBox DayTypeValue;
	private ComboBox HolidayTypeValue;
	private OptionGroup RevolvingLCValue;
	private ComboBox IssuingBankValue;
	private TextField ExternalRefValue;
	private ComboBox ConfirmingBankValue;
	private ComboBox AdvisingBankValue;
	private ComboBox ReimbursingBankValue;
	private ComboBox NegotiatingBankValue;
	private ComboBox AvailableByValue;
	private OptionGroup PaymentAssuredValue;
	private DateField LCDateValue;
	private DateField ExpiryDateValue;
	private DateField EffectiveDateValue;
	private TextField PlaceOfExpiryValue;
	private TextField LCAmountValue;
	private TextField UsanceDaysValue;
	private TextField RedClauseAmountValue;
	private TextField PositiveToleranceValue;
	private TextField NegativeToleranceValue;
	private TextField DocPresentationDaysValue;
	private OptionGroup PresentationValue;
	private ComboBox PresentationBasisValue;
	private OptionGroup PartialShipmentAllowedValue;
	private OptionGroup TranshipmentAllowedValue;
	private ComboBox AccountValue;
	
	private Button submit;
	
	private ItemService itemService;
	
	private CompanyService companyService;
	
	private UserService userService;
	
	private LCService lcService;
	
	private LCResourceService lcResourceService;
	
	private BankAccountService bankAccountService;
	
	private ContractPaymentDetailService contractPaymentDetailService;
	
	private ApplicationContext context;

	private Label ResourceRef;
	
	private Table table;
	
	private Contract contract;
	
	private Letterofcredit lc;
	
	private BeanItemContainer<LcResourceMapping> LcResourceMappingContainer;
	
	private List<LcResourceMapping> LcResourceMappingList;
	
	private AddLCDetailWindow addLCDetailWindow;
	
	private LCRefresh lcRefresh;
	
	public AddLCWindow(@Autowired ApplicationContext context, LCRefresh lcRefresh)  {  
		super(); // Set window caption			
		center();
		
		this.lcRefresh = lcRefresh;
		
		itemService = context.getBean(ItemService.class);
		
		companyService = context.getBean(CompanyService.class);
		
		userService = context.getBean(UserService.class);
		
		lcService = context.getBean(LCService.class);
		
		lcResourceService = context.getBean(LCResourceService.class);
		
		bankAccountService = context.getBean(BankAccountService.class);
		
		contractPaymentDetailService = context.getBean(ContractPaymentDetailService.class);
		
		LcResourceMappingList = new Vector(); 
		
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		// 表单布局
		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 15);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		Label Imported = new Label("Import/Export");
		gridLayout.addComponent(Imported, 0, 0);
		
		ImportedValue = new OptionGroup();
		ImportedValue.addItem("Import");
		ImportedValue.addItem("Export");
		ImportedValue.addStyleName("horizontal");
		gridLayout.addComponent(ImportedValue, 1, 0);
		
		Label RequestDate = new Label("Request Date");
		gridLayout.addComponent(RequestDate, 2, 0);
		
		RequestDateValue = new DateField();
		gridLayout.addComponent(RequestDateValue, 3,0);
		
		Label Status = new Label("L/C Contract Status");
		gridLayout.addComponent(Status, 4, 0);
		
		StatusValue = new Label();
		gridLayout.addComponent(StatusValue, 5,0);
		
		Label LegalEntity = new Label("Legal Entity");
		gridLayout.addComponent(LegalEntity, 0, 1);
		
		LegalEntityValue = new ComboBox();
		List<Company> LegalEntityValueList = companyService.findByCompanyTypeId(10);
		BeanItemContainer<Company> LegalEntityValueContainer = new BeanItemContainer<Company>(Company.class);
		LegalEntityValueContainer.addAll(LegalEntityValueList);
		LegalEntityValue.setContainerDataSource(LegalEntityValueContainer);
		LegalEntityValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		LegalEntityValue.setItemCaptionPropertyId("companyCode");	
		gridLayout.addComponent(LegalEntityValue, 1,1);
		
		Label Tag = new Label("Tag");
		gridLayout.addComponent(Tag, 2, 1);
		
		TaglValue = new TextField();
		TaglValue.addValidator(new StringLengthValidator("The Tag must be 0-20 characters.", 0, 20, true));
		gridLayout.addComponent(TaglValue, 3, 1);
		
		TaglValue.addValueChangeListener(e -> {
			try {
				TaglValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				TaglValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		Label InternalRef = new Label("Internal Ref.");
		gridLayout.addComponent(InternalRef, 4, 1);
		
		InternalRefValue = new TextField();
		InternalRefValue.addValidator(new StringLengthValidator("The Internal Ref. must be 0-50 characters.", 0, 50, true));
		gridLayout.addComponent(InternalRefValue, 5, 1);
		
		InternalRefValue.addValueChangeListener(e -> {
			try {
				InternalRefValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				InternalRefValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		Label DocCredit = new Label("Doc. Credit Number");
		gridLayout.addComponent(DocCredit, 0, 2);
		
		DocCreditValue = new TextField();
		DocCreditValue.addValidator(new StringLengthValidator("The Doc. Credit Number must be 0-50 characters.", 0, 50, true));
		gridLayout.addComponent(DocCreditValue, 1, 2);
		
		DocCreditValue.addValueChangeListener(e -> {
			try {
				DocCreditValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				DocCreditValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		Label SightUsance = new Label("Sight/Usance");
		gridLayout.addComponent(SightUsance, 2, 2);
		
		SightUsanceValue = new OptionGroup();
		SightUsanceValue.addItem("Usance");
		SightUsanceValue.addItem("Sight");
		SightUsanceValue.setValue("Usance");
		SightUsanceValue.addStyleName("horizontal");
		gridLayout.addComponent(SightUsanceValue, 3, 2);
		
		Label BackToBack = new Label("Back-to-Back");
		gridLayout.addComponent(BackToBack, 4, 2);
		
		BackToBackValue = new OptionGroup();
		BackToBackValue.addItem("Yes");
		BackToBackValue.addItem("No");
		BackToBackValue.setValue("No");
		BackToBackValue.addStyleName("horizontal");
		gridLayout.addComponent(BackToBackValue, 5, 2);
		
		Label RedClause = new Label("Red Clause");
		gridLayout.addComponent(RedClause, 0, 3);
		
		RedClauseValue = new OptionGroup();
		RedClauseValue.addItem("Yes");
		RedClauseValue.addItem("No");
		RedClauseValue.setValue("No");
		RedClauseValue.addStyleName("horizontal");
		gridLayout.addComponent(RedClauseValue, 1, 3);		
		
		Label LCType = new Label("L/C Type");
		gridLayout.addComponent(LCType, 2, 3);
		
		LCTypeValue = new ComboBox();
		ItemGroup LCTypeValueGroup = new ItemGroup();
		LCTypeValueGroup.setId(ItemConstants.GROUP_LC_TYPE);
		List<Item> LCTypeValueList = itemService.findByItemGroup(LCTypeValueGroup);
		BeanItemContainer<Item> LCTypeValueContainer = new BeanItemContainer<Item>(Item.class);
		LCTypeValueContainer.addAll(LCTypeValueList);
		LCTypeValue.setContainerDataSource(LCTypeValueContainer);
		LCTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		LCTypeValue.setItemCaptionPropertyId("name");	
		gridLayout.addComponent(LCTypeValue, 3, 3);		
		
		Label FormOfCredit = new Label("Form of Credit");
		gridLayout.addComponent(FormOfCredit, 4, 3);
		
		FormOfCreditValue = new ComboBox();
		ItemGroup FormOfCreditValueGroup = new ItemGroup();
		FormOfCreditValueGroup.setId(ItemConstants.GROUP_LC_FORM_OF_CREDIT);
		List<Item> FormOfCreditValueList = itemService.findByItemGroup(FormOfCreditValueGroup);
		BeanItemContainer<Item> FormOfCreditValueContainer = new BeanItemContainer<Item>(Item.class);
		FormOfCreditValueContainer.addAll(FormOfCreditValueList);
		FormOfCreditValue.setContainerDataSource(FormOfCreditValueContainer);
		FormOfCreditValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		FormOfCreditValue.setItemCaptionPropertyId("name");	
		gridLayout.addComponent(FormOfCreditValue, 5, 3);	
		
		Label ApplicationRule = new Label("Applicable Rule");
		gridLayout.addComponent(ApplicationRule, 0, 4);
		
		ApplicationRuleValue = new ComboBox();
		ItemGroup ApplicationRuleValueGroup = new ItemGroup();
		ApplicationRuleValueGroup.setId(ItemConstants.GROUP_LC_APPLICABLE_RULE);
		List<Item> ApplicationRuleValueList = itemService.findByItemGroup(ApplicationRuleValueGroup);
		BeanItemContainer<Item> ApplicationRuleValueContainer = new BeanItemContainer<Item>(Item.class);
		ApplicationRuleValueContainer.addAll(ApplicationRuleValueList);
		ApplicationRuleValue.setContainerDataSource(ApplicationRuleValueContainer);
		ApplicationRuleValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		ApplicationRuleValue.setItemCaptionPropertyId("name");	
		gridLayout.addComponent(ApplicationRuleValue, 1, 4);	
		
		
		Label Applicant = new Label("Applicant");
		gridLayout.addComponent(Applicant, 2, 4);
		
		ApplicantValue = new ComboBox();
		List<Company> ApplicantValueList = companyService.findByCompanyTypeId(10);
		BeanItemContainer<Company> ApplicantValueContainer = new BeanItemContainer<Company>(Company.class);
		ApplicantValueContainer.addAll(ApplicantValueList);
		ApplicantValue.setContainerDataSource(ApplicantValueContainer);
		ApplicantValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		ApplicantValue.setItemCaptionPropertyId("companyCode");	
		gridLayout.addComponent(ApplicantValue, 3,4);
		
		Label Beneficiary = new Label("Beneficiary");
		gridLayout.addComponent(Beneficiary, 4, 4);
		
		BeneficiaryValue = new ComboBox();
		List<Company> BeneficiaryValueList = companyService.findByCompanyTypeId(10);
		BeanItemContainer<Company> BeneficiaryValueContainer = new BeanItemContainer<Company>(Company.class);
		BeneficiaryValueContainer.addAll(BeneficiaryValueList);
		BeneficiaryValue.setContainerDataSource(BeneficiaryValueContainer);
		BeneficiaryValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		BeneficiaryValue.setItemCaptionPropertyId("companyCode");	
		gridLayout.addComponent(BeneficiaryValue, 5,4);
		
		Label ReImbursement = new Label("Re-imbursement Allowed");
		gridLayout.addComponent(ReImbursement, 0, 5);
		
		ReImbursementValue = new OptionGroup();
		ReImbursementValue.addItem("Yes");
		ReImbursementValue.addItem("No");
		ReImbursementValue.setValue("No");
		ReImbursementValue.addStyleName("horizontal");
		gridLayout.addComponent(ReImbursementValue, 1, 5);		
		
		Label DayType = new Label("Day Type");
		gridLayout.addComponent(DayType, 2, 5);
		
		DayTypeValue = new ComboBox();
		ItemGroup DayTypeValueGroup = new ItemGroup();
		DayTypeValueGroup.setId(ItemConstants.GROUP_LC_DATE_TYPE);
		List<Item> DayTypeValueList = itemService.findByItemGroup(DayTypeValueGroup);
		BeanItemContainer<Item> DayTypeContainer = new BeanItemContainer<Item>(Item.class);
		DayTypeContainer.addAll(DayTypeValueList);
		DayTypeValue.setContainerDataSource(DayTypeContainer);
		DayTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		DayTypeValue.setItemCaptionPropertyId("name");	
		gridLayout.addComponent(DayTypeValue, 3, 5);
		
		Label HolidayType = new Label("Holiday Calendar");
		gridLayout.addComponent(HolidayType, 4, 5);
		
		HolidayTypeValue = new ComboBox();
		ItemGroup HolidayTypeValueGroup = new ItemGroup();
		HolidayTypeValueGroup.setId(ItemConstants.GROUP_HOLIDAY_CALENDAR_TYPE);
		List<Item> HolidayTypeValueList = itemService.findByItemGroup(HolidayTypeValueGroup);
		BeanItemContainer<Item> HolidayTypeContainer = new BeanItemContainer<Item>(Item.class);
		HolidayTypeContainer.addAll(HolidayTypeValueList);
		HolidayTypeValue.setContainerDataSource(HolidayTypeContainer);
		HolidayTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		HolidayTypeValue.setItemCaptionPropertyId("name");	
		gridLayout.addComponent(HolidayTypeValue, 5, 5);
		
		Label RevolvingLC = new Label("Revolving LC");
		gridLayout.addComponent(RevolvingLC, 0, 6);
		
		RevolvingLCValue = new OptionGroup();
		RevolvingLCValue.addItem("Yes");
		RevolvingLCValue.addItem("No");
		RevolvingLCValue.setValue("No");
		RevolvingLCValue.addStyleName("horizontal");
		gridLayout.addComponent(RevolvingLCValue, 1, 6);	
		
		Label IssuingBank = new Label("Issuing Bank");
		gridLayout.addComponent(IssuingBank, 2, 6);
		
		IssuingBankValue = new ComboBox();
		List<Company> IssuingBankValueList = companyService.findByCompanyTypeId(34);
		BeanItemContainer<Company> IssuingBankValueContainer = new BeanItemContainer<Company>(Company.class);
		IssuingBankValueContainer.addAll(IssuingBankValueList);
		IssuingBankValue.setContainerDataSource(IssuingBankValueContainer);
		IssuingBankValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		IssuingBankValue.setItemCaptionPropertyId("companyCode");	
		gridLayout.addComponent(IssuingBankValue, 3,6);
		
		Label ExternalRef = new Label("External Ref.");
		gridLayout.addComponent(ExternalRef, 4, 6);
		
		ExternalRefValue = new TextField();
		ExternalRefValue.addValidator(new StringLengthValidator("The External Ref. must be 0-50 characters.", 0, 50, true));
		gridLayout.addComponent(ExternalRefValue, 5, 6);
		
		ExternalRefValue.addValueChangeListener(e -> {
			try {
				ExternalRefValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				ExternalRefValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		Label ConfirmingBank = new Label("Confirming Bank");
		gridLayout.addComponent(ConfirmingBank, 0, 7);
		
		ConfirmingBankValue = new ComboBox();
		List<Company> ConfirmingBankValueList = companyService.findByCompanyTypeId(34);
		BeanItemContainer<Company> ConfirmingBankValueContainer = new BeanItemContainer<Company>(Company.class);
		ConfirmingBankValueContainer.addAll(ConfirmingBankValueList);
		ConfirmingBankValue.setContainerDataSource(ConfirmingBankValueContainer);
		ConfirmingBankValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		ConfirmingBankValue.setItemCaptionPropertyId("companyCode");	
		gridLayout.addComponent(ConfirmingBankValue, 1,7);
		
		Label AdvisingBank = new Label("Advising Bank");
		gridLayout.addComponent(AdvisingBank, 2, 7);
		
		AdvisingBankValue = new ComboBox();
		List<Company> AdvisingBankValueList = companyService.findByCompanyTypeId(34);
		BeanItemContainer<Company> AdvisingBankValueContainer = new BeanItemContainer<Company>(Company.class);
		AdvisingBankValueContainer.addAll(AdvisingBankValueList);
		AdvisingBankValue.setContainerDataSource(AdvisingBankValueContainer);
		AdvisingBankValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		AdvisingBankValue.setItemCaptionPropertyId("companyCode");	
		gridLayout.addComponent(AdvisingBankValue, 3,7);
		
		Label ReimbursingBank = new Label("Reimbursing Bank");
		gridLayout.addComponent(ReimbursingBank, 4, 7);
		
		ReimbursingBankValue = new ComboBox();
		List<Company> ReimbursingBankValueList = companyService.findByCompanyTypeId(34);
		BeanItemContainer<Company> ReimbursingBankValueContainer = new BeanItemContainer<Company>(Company.class);
		ReimbursingBankValueContainer.addAll(ReimbursingBankValueList);
		ReimbursingBankValue.setContainerDataSource(ReimbursingBankValueContainer);
		ReimbursingBankValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		ReimbursingBankValue.setItemCaptionPropertyId("companyCode");	
		gridLayout.addComponent(ReimbursingBankValue, 5,7);
		
		Label NegotiatingBank = new Label("Negotiating Bank");
		gridLayout.addComponent(NegotiatingBank, 0, 8);
		
		NegotiatingBankValue = new ComboBox();
		List<Company> NegotiatingBankValueList = companyService.findByCompanyTypeId(34);
		BeanItemContainer<Company> NegotiatingBankValueContainer = new BeanItemContainer<Company>(Company.class);
		NegotiatingBankValueContainer.addAll(NegotiatingBankValueList);
		NegotiatingBankValue.setContainerDataSource(NegotiatingBankValueContainer);
		NegotiatingBankValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		NegotiatingBankValue.setItemCaptionPropertyId("companyCode");	
		gridLayout.addComponent(NegotiatingBankValue, 1,8);
		
		Label AvailableBy = new Label("Available By");
		gridLayout.addComponent(AvailableBy, 2, 8);
		
		AvailableByValue = new ComboBox();
		ItemGroup AvailableByValueGroup = new ItemGroup();
		AvailableByValueGroup.setId(ItemConstants.GROUP_LC_AVAILABLE_BY);
		List<Item> AvailableByValueList = itemService.findByItemGroup(AvailableByValueGroup);
		BeanItemContainer<Item> AvailableByContainer = new BeanItemContainer<Item>(Item.class);
		AvailableByContainer.addAll(AvailableByValueList);
		AvailableByValue.setContainerDataSource(AvailableByContainer);
		AvailableByValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		AvailableByValue.setItemCaptionPropertyId("name");	
		gridLayout.addComponent(AvailableByValue, 3, 8);
		
		Label PaymentAssured = new Label("Payment Assured");
		gridLayout.addComponent(PaymentAssured, 4, 8);
		
		PaymentAssuredValue = new OptionGroup();
		PaymentAssuredValue.addItem("Yes");
		PaymentAssuredValue.addItem("No");
		PaymentAssuredValue.setValue("No");
		PaymentAssuredValue.addStyleName("horizontal");
		gridLayout.addComponent(PaymentAssuredValue, 5, 8);	
		
		Label LCDate = new Label("Date of Issue");
		gridLayout.addComponent(LCDate, 0, 9);
		
		LCDateValue = new DateField();
		gridLayout.addComponent(LCDateValue, 1, 9);	
		
		Label ExpiryDate = new Label("Date of Expiry");
		gridLayout.addComponent(ExpiryDate, 2, 9);
		
		ExpiryDateValue = new DateField();
		gridLayout.addComponent(ExpiryDateValue, 3, 9);	
		
		Label PlaceOfExpiry = new Label("Place of Expiry");
		gridLayout.addComponent(PlaceOfExpiry, 4, 9);
		
		PlaceOfExpiryValue = new TextField();
		PlaceOfExpiryValue.addValidator(new StringLengthValidator("The Place of Expiry must be 0-255 characters.", 0, 255, true));
		gridLayout.addComponent(PlaceOfExpiryValue, 5, 9);
		
		PlaceOfExpiryValue.addValueChangeListener(e -> {
			try {
				PlaceOfExpiryValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				PlaceOfExpiryValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		Label LCAmount = new Label("L/C Amount");
		gridLayout.addComponent(LCAmount, 0, 10);
		
		LCAmountValue = new TextField();
		LCAmountValue.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$","The L/C Amount is a Double and has 1-3 decimal places."));
		LCAmountValue.setEnabled(false);
		LCAmountValue.setValue("0");
		gridLayout.addComponent(LCAmountValue, 1, 10);
		
		LCAmountValue.addValueChangeListener(e -> {
			try {
				LCAmountValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				LCAmountValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		Label LCCurrency = new Label("L/C Currency");
		gridLayout.addComponent(LCCurrency, 2, 10);
		
		Label LCCurrencyValue = new Label("USD");
		gridLayout.addComponent(LCCurrencyValue, 3, 10);
		
		Label UsanceDays = new Label("Usance Days");
		gridLayout.addComponent(UsanceDays, 4, 10);
		
		UsanceDaysValue = new TextField();
		UsanceDaysValue.addValidator(new RegexpValidator("^\\d{1,10}$","The Usance Days is a positive Integer."));
		gridLayout.addComponent(UsanceDaysValue, 5, 10);
		
		UsanceDaysValue.addValueChangeListener(e -> {
			try {
				UsanceDaysValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				UsanceDaysValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		Label RedClauseAmount = new Label("Red Clause Amount");
		gridLayout.addComponent(RedClauseAmount, 0, 11);
		
		RedClauseAmountValue = new TextField();
		RedClauseAmountValue.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$","The Red Clause Amount is a Double and has 1-3 decimal places."));
		gridLayout.addComponent(RedClauseAmountValue, 1, 11);
		
		RedClauseAmountValue.addValueChangeListener(e -> {
			try {
				RedClauseAmountValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				RedClauseAmountValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		Label PositiveTolerance = new Label("Positive Tolerance %");
		gridLayout.addComponent(PositiveTolerance, 2, 11);
		
		PositiveToleranceValue = new TextField();
		PositiveToleranceValue.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$","The Positive Tolerance is a Double and has 1-3 decimal places."));
		gridLayout.addComponent(PositiveToleranceValue, 3, 11);
		
		PositiveToleranceValue.addValueChangeListener(e -> {
			try {
				PositiveToleranceValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				PositiveToleranceValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		Label NegativeTolerance = new Label("Negative Tolerance %");
		gridLayout.addComponent(NegativeTolerance, 4, 11);
		
		NegativeToleranceValue = new TextField();
		NegativeToleranceValue.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$","The Negative Tolerance is a Double and has 1-3 decimal places."));
		gridLayout.addComponent(NegativeToleranceValue, 5, 11);
		
		NegativeToleranceValue.addValueChangeListener(e -> {
			try {
				NegativeToleranceValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				NegativeToleranceValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		Label DocPresentationDays = new Label("Doc. Presentation Days");
		gridLayout.addComponent(DocPresentationDays, 0, 12);
		
		DocPresentationDaysValue = new TextField();
		DocPresentationDaysValue.addValidator(new RegexpValidator("^\\d{1,10}$","The Doc. Presentation Days is a positive integer."));
		gridLayout.addComponent(DocPresentationDaysValue, 1, 12);
		
		DocPresentationDaysValue.addValueChangeListener(e -> {
			try {
				DocPresentationDaysValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				Notification.show(invalidValueException.getMessage());
				DocPresentationDaysValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		
		Label Presentation = new Label("Presentation");
		gridLayout.addComponent(Presentation, 2, 12);
		
		PresentationValue = new OptionGroup();
		PresentationValue.addItem("Before");
		PresentationValue.addItem("After");
		PresentationValue.addStyleName("horizontal");
		gridLayout.addComponent(PresentationValue, 3, 12);	
		
		Label PresentationBasis = new Label("Presentation Basis");
		gridLayout.addComponent(PresentationBasis, 4, 12);
		
		PresentationBasisValue = new ComboBox();
		ItemGroup PresentationBasisValueGroup = new ItemGroup();
		PresentationBasisValueGroup.setId(ItemConstants.GROUP_LC_PRESENTATION_BASIS);
		List<Item> PresentationBasisValueList = itemService.findByItemGroup(PresentationBasisValueGroup);
		BeanItemContainer<Item> PresentationBasisContainer = new BeanItemContainer<Item>(Item.class);
		PresentationBasisContainer.addAll(PresentationBasisValueList);
		PresentationBasisValue.setContainerDataSource(PresentationBasisContainer);
		PresentationBasisValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		PresentationBasisValue.setItemCaptionPropertyId("name");	
		gridLayout.addComponent(PresentationBasisValue, 5, 12);

		Label PartialShipmentAllowed = new Label("Partial Shipment Allowed");
		gridLayout.addComponent(PartialShipmentAllowed, 0, 13);
		
		PartialShipmentAllowedValue = new OptionGroup();
		PartialShipmentAllowedValue.addItem("Yes");
		PartialShipmentAllowedValue.addItem("No");
		PartialShipmentAllowedValue.setValue("Yes");
		PartialShipmentAllowedValue.addStyleName("horizontal");
		gridLayout.addComponent(PartialShipmentAllowedValue, 1, 13);	
		
		Label TranshipmentAllowed = new Label("Transhipment Allowed");
		gridLayout.addComponent(TranshipmentAllowed, 2, 13);
		
		TranshipmentAllowedValue = new OptionGroup();
		TranshipmentAllowedValue.addItem("Yes");
		TranshipmentAllowedValue.addItem("No");
		TranshipmentAllowedValue.setValue("Yes");
		TranshipmentAllowedValue.addStyleName("horizontal");
		gridLayout.addComponent(TranshipmentAllowedValue, 3, 13);	
		
		Label Account = new Label("L/C Charges Account");
		gridLayout.addComponent(Account, 4,13);
		AccountValue = new ComboBox();
		gridLayout.addComponent(AccountValue, 5,13);
		
		LegalEntityValue.addValueChangeListener(e -> {
			List<BankAccount> AccountValueList = bankAccountService.findByCompany((Company) LegalEntityValue.getValue());
			BeanItemContainer<BankAccount> AccountValueContainer = new BeanItemContainer<BankAccount>(BankAccount .class);
			AccountValueContainer.addAll(AccountValueList);
			AccountValue.setContainerDataSource(AccountValueContainer);
			AccountValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
			AccountValue.setItemCaptionPropertyId("accountNo");	
		});
		
		Label costDetail = new Label("L/C Resource Detail:");
		gridLayout.addComponent(costDetail, 0,14);
		
		Button 	edit = new Button("Edit");
		gridLayout.addComponent(edit, 3,14);
		
		edit.addClickListener(e -> {
			addLCDetailWindow = new AddLCDetailWindow(context);
			addLCDetailWindow.setLc(lc, contract);
			addLCDetailWindow.initData(LcResourceMappingList);
			//addContractPaymentDetailWindow.initData(contract,PaymentDetailList);
			addLCDetailWindow.setWidth("1500");
			UI.getCurrent().addWindow(addLCDetailWindow);
		});
		
		mainLayout.addComponents(gridLayout);
		
		
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");
		LcResourceMappingContainer = new BeanItemContainer<LcResourceMapping>(LcResourceMapping.class);
		table.setContainerDataSource(LcResourceMappingContainer);
		
		table.setColumnHeader("contractRef","Contract Ref");
		table.setColumnHeader("resourceRef","Resource Ref");
		table.setColumnHeader("quantity","Total Quantity");
		table.setColumnHeader("allquantity","Quantity");
		table.setColumnHeader("price","Unit Price");
		table.setColumnHeader("totalamount","Total Amount");
		table.setColumnHeader("ppCalculation","Provisional Price Calculation");
				
		table.addGeneratedColumn("contractRef", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	LcResourceMapping elementData = (LcResourceMapping) itemId;
	    		return new Label(elementData.getResource().getContract().getContractId());
		    	
		    }
		});
		
		table.addGeneratedColumn("resourceRef", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	LcResourceMapping elementData = (LcResourceMapping) itemId;
	    		return new Label(elementData.getResource().getResourceRef());
		    	
		    }
		});
		
		
		table.addGeneratedColumn("quantity", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	LcResourceMapping elementData = (LcResourceMapping) itemId;
	    		return new Label(elementData.getResource().getQuantity().toString());
		    	
		    }
		});
		
		table.addGeneratedColumn("allquantity", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	LcResourceMapping elementData = (LcResourceMapping) itemId;
		    	
		    	StringBuffer sb = new StringBuffer();
		    	sb.append(elementData.getQunatity().toString());
		    	if (elementData.getPositiveTolerance() != null)
		    		sb.append(" ")
		    		.append("+").append(elementData.getPositiveTolerance().toString()).append("%");
		    	if (elementData.getNegativeTolerance() != null)
		    	sb.append(elementData.getPositiveTolerance() == null ? " " : "/")
		    	.append("-").append(elementData.getNegativeTolerance().toString()).append("%");
		    	
	    		return new Label(sb.toString());
		    	
		    }
		});
		
		
		table.addGeneratedColumn("price", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	LcResourceMapping elementData = (LcResourceMapping) itemId;
		    		return new Label(elementData.getAmount().toString());
		    	
		    }
		});
		
		table.addGeneratedColumn("totalamount", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	LcResourceMapping elementData = (LcResourceMapping) itemId;
		    		Double totalAmount = elementData.getAmount()*elementData.getQunatity();
		    		DecimalFormat format = new DecimalFormat("#.00");
		    		return new Label(format.format(totalAmount));
		    	
		    }
		});
		
		table.addGeneratedColumn("ppCalculation", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	LcResourceMapping elementData = (LcResourceMapping) itemId;
		    		return new Label(elementData.getProvisionalPriceCalculation());
		    	
		    }
		});
		
		
		table.setVisibleColumns("contractRef","resourceRef","quantity","allquantity", "price","totalamount","ppCalculation");
		table.setPageLength(table.getItemIds().size());
		mainLayout.addComponent(table);
		
		// 提交
		HorizontalLayout ActionLayout = new HorizontalLayout();
		
		Button save = new Button("Save");
		save.setWidth("100px");
		save.addClickListener(e -> {
			save.setEnabled(false);
			
			if(lc == null){
				lc = new Letterofcredit();
			}
			
			// 2017-02-14 BE-31
			if (lc.getId() == null) {
				lc.setCreateBy(getCurrentUser());
				lc.setCreateTime(new Date());
			}
			
			lc.setUpdateBy(getCurrentUser());
			lc.setUpdateTime(new Date());
			
			Item lcstatus = new Item();
			lcstatus.setId(ItemConstants.ITEM_LC_DRAFT);
			lc.setStatus(lcstatus);
			
			Item usdCurreny = new Item();
			usdCurreny.setId(ItemConstants.ITEM_USD);
			
			lc.setLcCurrency(usdCurreny);
			
			lc.setImported((String) ImportedValue.getValue());
			lc.setRequestDate(RequestDateValue.getValue());
			lc.setLegalEntity((Company) LegalEntityValue.getValue());
			lc.setTag(TaglValue.getValue());
			lc.setLcReference(InternalRefValue.getValue());
			lc.setDocCredit(DocCreditValue.getValue());
			lc.setSightUsance((String) SightUsanceValue.getValue());
			lc.setBackToBack((String) BackToBackValue.getValue());
			lc.setRedClause((String) RedClauseValue.getValue());
			lc.setLcType((Item) LCTypeValue.getValue());
			lc.setFormOfCredit((Item) FormOfCreditValue.getValue());
			lc.setApplicationRule((Item) ApplicationRuleValue.getValue());
			lc.setApplicant((Company) ApplicantValue.getValue());
			lc.setCounterparty((Company) BeneficiaryValue.getValue());
			lc.setReImbursement((String) ReImbursementValue.getValue());
			lc.setDayType((Item) DayTypeValue.getValue());
			lc.setHolidayType((Item) HolidayTypeValue.getValue());
			lc.setRevolvingLC((String) RevolvingLCValue.getValue());
			lc.setIssueBank((Company) IssuingBankValue.getValue());
			lc.setExternalRef(ExternalRefValue.getValue());
			lc.setConfirmingBank((Company) ConfirmingBankValue.getValue());
			lc.setAdvisingBank((Company) AdvisingBankValue.getValue());
			lc.setReimbursingBank((Company) ReimbursingBankValue.getValue());
			lc.setNegotiatingBank((Company) NegotiatingBankValue.getValue());
			lc.setAvailableBy((Item) AvailableByValue.getValue());
			lc.setPaymentAssured((String) PaymentAssuredValue.getValue());
			lc.setLcDate(LCDateValue.getValue());
			lc.setExpiryDate(ExpiryDateValue.getValue());
			lc.setPlaceOfExpiry(PlaceOfExpiryValue.getValue());
			if(LCAmountValue!=null&&!LCAmountValue.isEmpty())
				lc.setLcAmount(new Double(LCAmountValue.getValue()));
			if(UsanceDaysValue!=null&&!UsanceDaysValue.isEmpty())
				lc.setUsanceDays(new Integer(UsanceDaysValue.getValue()));
			if(RedClauseAmountValue!=null&&!RedClauseAmountValue.isEmpty())
				lc.setRedClauseAmount(new Double(RedClauseAmountValue.getValue()));
			if(PositiveToleranceValue!=null&&!PositiveToleranceValue.isEmpty())
				lc.setPositiveTolerance(new Double(PositiveToleranceValue.getValue()));
			if(NegativeToleranceValue!=null&&!NegativeToleranceValue.isEmpty())
				lc.setNegativeTolerance(new Double(NegativeToleranceValue.getValue()));
			if(DocPresentationDaysValue!=null&&!DocPresentationDaysValue.isEmpty())
				lc.setDocPresentationDays(new Integer(DocPresentationDaysValue.getValue()));
			lc.setPresentation((String) PresentationValue.getValue());
			lc.setPresentationBasis((Item) PresentationBasisValue.getValue());
			lc.setPartialShipmentAllowed((String) PartialShipmentAllowedValue.getValue());
			lc.setTranshipmentAllowed((String) TranshipmentAllowedValue.getValue());
			lc.setChargesAccount((BankAccount) AccountValue.getValue());
			
			
			lc = lcService.save(lc);
			
			List<LcResourceMapping> LcOldResourceMappingList = lcResourceService.findByLetterofcredit(lc);
			
			for(LcResourceMapping lcresource :LcOldResourceMappingList){
				if(!LcResourceMappingList.contains(lcresource)){
					lcResourceService.delete(lcresource);
				}
			}
			
			
			for(LcResourceMapping lcresource:LcResourceMappingList){
				lcresource.setLetterofcredit(lc);
				lcResourceService.save(lcresource);
			}
			
		    commitAfter();						
		});

		submit = new Button("Submit");
		submit.addStyleName("erp-btn erp-dark");
		//submit.setWidth("100px");
		
		submit.addClickListener(e -> {
			
			submit.setEnabled(false);
			
			if(lc == null){
				lc = new Letterofcredit();
			}
			
			// 2017-02-14 BE-31
			if (lc.getId() == null) {
				lc.setCreateBy(getCurrentUser());
				lc.setCreateTime(new Date());
			}
			
			lc.setUpdateBy(getCurrentUser());
			lc.setUpdateTime(new Date());
			
			Item lcstatus = new Item();
			lcstatus.setId(ItemConstants.ITEM_LC_REQUEST);
			
			Item usdCurreny = new Item();
			usdCurreny.setId(ItemConstants.ITEM_USD);
			
			lc.setLcCurrency(usdCurreny);
			lc.setStatus(lcstatus);
			lc.setImported((String) ImportedValue.getValue());
			lc.setRequestDate(RequestDateValue.getValue());
			lc.setLegalEntity((Company) LegalEntityValue.getValue());
			lc.setTag(TaglValue.getValue());
			lc.setLcReference(InternalRefValue.getValue());
			lc.setDocCredit(DocCreditValue.getValue());
			lc.setSightUsance((String) SightUsanceValue.getValue());
			lc.setBackToBack((String) BackToBackValue.getValue());
			lc.setRedClause((String) RedClauseValue.getValue());
			lc.setLcType((Item) LCTypeValue.getValue());
			lc.setFormOfCredit((Item) FormOfCreditValue.getValue());
			lc.setApplicationRule((Item) ApplicationRuleValue.getValue());
			lc.setApplicant((Company) ApplicantValue.getValue());
			lc.setCounterparty((Company) BeneficiaryValue.getValue());
			lc.setReImbursement((String) ReImbursementValue.getValue());
			lc.setDayType((Item) DayTypeValue.getValue());
			lc.setHolidayType((Item) HolidayTypeValue.getValue());
			lc.setRevolvingLC((String) RevolvingLCValue.getValue());
			lc.setIssueBank((Company) IssuingBankValue.getValue());
			lc.setExternalRef(ExternalRefValue.getValue());
			lc.setConfirmingBank((Company) ConfirmingBankValue.getValue());
			lc.setAdvisingBank((Company) AdvisingBankValue.getValue());
			lc.setReimbursingBank((Company) ReimbursingBankValue.getValue());
			lc.setNegotiatingBank((Company) NegotiatingBankValue.getValue());
			lc.setAvailableBy((Item) AvailableByValue.getValue());
			lc.setPaymentAssured((String) PaymentAssuredValue.getValue());
			lc.setLcDate(LCDateValue.getValue());
			lc.setExpiryDate(ExpiryDateValue.getValue());
			lc.setPlaceOfExpiry(PlaceOfExpiryValue.getValue());
			if(LCAmountValue!=null&&!LCAmountValue.isEmpty())
				lc.setLcAmount(new Double(LCAmountValue.getValue()));
			if(UsanceDaysValue!=null&&!UsanceDaysValue.isEmpty())
				lc.setUsanceDays(new Integer(UsanceDaysValue.getValue()));
			if(RedClauseAmountValue!=null&&!RedClauseAmountValue.isEmpty())
				lc.setRedClauseAmount(new Double(RedClauseAmountValue.getValue()));
			if(PositiveToleranceValue!=null&&!PositiveToleranceValue.isEmpty())
				lc.setPositiveTolerance(new Double(PositiveToleranceValue.getValue()));
			if(NegativeToleranceValue!=null&&!NegativeToleranceValue.isEmpty())
				lc.setNegativeTolerance(new Double(NegativeToleranceValue.getValue()));
			if(DocPresentationDaysValue!=null&&!DocPresentationDaysValue.isEmpty())
				lc.setDocPresentationDays(new Integer(DocPresentationDaysValue.getValue()));
			lc.setPresentation((String) PresentationValue.getValue());
			lc.setPresentationBasis((Item) PresentationBasisValue.getValue());
			lc.setPartialShipmentAllowed((String) PartialShipmentAllowedValue.getValue());
			lc.setTranshipmentAllowed((String) TranshipmentAllowedValue.getValue());
			lc.setChargesAccount((BankAccount) AccountValue.getValue());
			
			
			lc = lcService.save(lc);
			
			List<LcResourceMapping> LcOldResourceMappingList = lcResourceService.findByLetterofcredit(lc);
			
			for(LcResourceMapping lcresource :LcOldResourceMappingList){
				if(!LcResourceMappingList.contains(lcresource)){
					lcResourceService.delete(lcresource);
				}
			}
			
			for(LcResourceMapping lcresource:LcResourceMappingList){
					lcresource.setLetterofcredit(lc);
					lcResourceService.save(lcresource);
			}
			
			
		    commitAfter();						
		});
		

		ActionLayout.addComponent(save);
		ActionLayout.setComponentAlignment(save, Alignment.MIDDLE_CENTER);
		ActionLayout.addComponent(submit);
		mainLayout.addComponent(ActionLayout);
		ActionLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		Panel panel = new Panel();
		panel.setContent(mainLayout);
		setContent(panel);
		setModal(true);
	}

	
	public void refreshEditData(){
		LcResourceMappingContainer.removeAllItems();
		LcResourceMappingContainer.addAll(LcResourceMappingList);
		table.setPageLength(table.getItemIds().size());
		Double totalAmount = 0.0;
		for(LcResourceMapping lcresource:LcResourceMappingList){
			totalAmount = totalAmount + lcresource.getAmount()*lcresource.getQunatity();
		}
		DecimalFormat format = new DecimalFormat("#.00");
		String sMoney = format.format(totalAmount);
		LCAmountValue.setValue(sMoney);
	}
	
	public void initDate(Contract contract){
		this.contract = contract;
	}
	
	public void initEditLCData(Letterofcredit lc, Contract contract){
			this.lc = lc ;
			this.contract = contract;
			
			ImportedValue.setValue(lc.getImported());
			RequestDateValue.setValue(lc.getRequestDate());
			StatusValue.setValue(lc.getStatus().getName());
			LegalEntityValue.setValue(lc.getLegalEntity());
			TaglValue.setValue(lc.getTag());
			InternalRefValue.setValue(lc.getLcReference());
			DocCreditValue.setValue(lc.getDocCredit());;
			SightUsanceValue.setValue(lc.getSightUsance());;
			BackToBackValue.setValue(lc.getBackToBack());;
			RedClauseValue.setValue(lc.getRedClause());;
			LCTypeValue.setValue(lc.getLcType());;
			FormOfCreditValue.setValue(lc.getFormOfCredit());;
			ApplicationRuleValue.setValue(lc.getApplicationRule());;
			ApplicantValue.setValue(lc.getApplicant());;
			BeneficiaryValue.setValue(lc.getCounterparty());;
			ReImbursementValue.setValue(lc.getReImbursement());;
			DayTypeValue.setValue(lc.getDayType());;
			HolidayTypeValue.setValue(lc.getHolidayType());;
			RevolvingLCValue.setValue(lc.getRevolvingLC());;
			IssuingBankValue.setValue(lc.getIssueBank());;
			ExternalRefValue.setValue(lc.getExternalRef());;
			ConfirmingBankValue.setValue(lc.getConfirmingBank());;
			AdvisingBankValue.setValue(lc.getAdvisingBank());;
			ReimbursingBankValue.setValue(lc.getReimbursingBank());;
			NegotiatingBankValue.setValue(lc.getNegotiatingBank());;
			AvailableByValue.setValue(lc.getAvailableBy());;
			PaymentAssuredValue.setValue(lc.getPaymentAssured());;
			LCDateValue.setValue(lc.getLcDate());;
			ExpiryDateValue.setValue(lc.getExpiryDate());;
			PlaceOfExpiryValue.setValue(lc.getPlaceOfExpiry());;
			if(lc.getLcAmount()!=null){
				DecimalFormat format = new DecimalFormat("#.00");
				LCAmountValue.setValue(format.format(lc.getLcAmount()));
			}
			if(lc.getUsanceDays()!=null)
				UsanceDaysValue.setValue(lc.getUsanceDays().toString());;
			if(lc.getRedClauseAmount()!=null)
				RedClauseAmountValue.setValue(lc.getRedClauseAmount().toString());;
			if(lc.getPositiveTolerance()!=null)	
				PositiveToleranceValue.setValue(lc.getPositiveTolerance().toString());;
			if(lc.getNegativeTolerance()!=null)	
				NegativeToleranceValue.setValue(lc.getNegativeTolerance().toString());;
			if(lc.getDocPresentationDays()!=null)		
				DocPresentationDaysValue.setValue(lc.getDocPresentationDays().toString());;
			PresentationValue.setValue(lc.getPresentation());;
			PresentationBasisValue.setValue(lc.getPresentationBasis());;
			PartialShipmentAllowedValue.setValue(lc.getPartialShipmentAllowed());;
			TranshipmentAllowedValue.setValue(lc.getTranshipmentAllowed());;
			AccountValue.setValue(lc.getChargesAccount());
			
			LcResourceMappingList = lcResourceService.findByLetterofcredit(lc);
			
			LcResourceMappingContainer.removeAllItems();
			LcResourceMappingContainer.addAll(LcResourceMappingList);
			
			table.setPageLength(table.getItemIds().size());
	}
	

    //提交后关闭
	public void commitAfter() {		
		close();
		lcRefresh.refresh(contract);
	}

	public BeanItemContainer<LcResourceMapping> getLcResourceMappingContainer() {
		return LcResourceMappingContainer;
	}

	public void setLcResourceMappingContainer(BeanItemContainer<LcResourceMapping> lcResourceMappingContainer) {
		LcResourceMappingContainer = lcResourceMappingContainer;
	}

	public List<LcResourceMapping> getLcResourceMappingList() {
		return LcResourceMappingList;
	}

	public void setLcResourceMappingList(List<LcResourceMapping> lcResourceMappingList) {
		LcResourceMappingList = lcResourceMappingList;
	}

	public AddLCDetailWindow getAddLCDetailWindow() {
		return addLCDetailWindow;
	}

	public void setAddLCDetailWindow(AddLCDetailWindow addLCDetailWindow) {
		this.addLCDetailWindow = addLCDetailWindow;
	}

	private User getCurrentUser() {
        return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
    }
}
