package com.bpt.ui.view.physical.Contract.LC;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.TaskService;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.runtime.ProcessInstance;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.util.ObjectUtils;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.Place;
import com.bpt.entity.User;
import com.bpt.service.ActivityControlService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.FtpService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.service.LCService;
import com.bpt.service.PlaceService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.physical.Contract.BrowContractDetailWindow;
import com.bpt.util.EnumUtil;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.LCStatus;
import com.constant.StringConstants;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.UI;
import com.vaadin.ui.Window;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.OptionGroup;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;
import com.vaadin.v7.ui.Upload;
import com.vaadin.v7.ui.Upload.SucceededEvent;
import com.vaadin.v7.ui.Upload.SucceededListener;
import com.vaadin.v7.ui.VerticalLayout;

@SuppressWarnings("serial")
public class AddLCWindow extends Window implements AddLC {

	private OptionGroup ImportedValue;
	private DateField RequestDateValue;
	private TextField StatusValue;
	private OptionGroup SightUsanceValue;
	private ComboBox LCTypeValue;
	private ComboBox ApplicationRuleValue;
	private ComboBox SettlementTimesValue;
	private ErpComboBox ApplicantValue;
	private BeanItemContainer<Company> ApplicantValueContainer;
	private ErpComboBox BeneficiaryValue;
	private BeanItemContainer<Company> BeneficiaryValueContainer;
	private OptionGroup ReImbursementValue;
	private ErpComboBox IssuingBankValue;
	private ErpComboBox AdvisingBankValue;
	private ErpComboBox NegotiatingBankValue;
	// private ComboBox AvailableByValue;
	private DateField LCDateValue;
	// private DateField ExpiryDateValue;
	private ComboBox ExpiryDatePre;
	private Label lcDueDateLabel;
	private TextField ExpiryDateTxt;
	private DateField ExpiryDateDte;
	private ComboBox PlaceOfExpiryValue;
	private TextField LCAmountValue;
	private TextField LCAmountCalculationValue;
	private ComboBox LCCurrencyValue;
	private TextField UsanceDaysValue;
	private TextField AnnualInterestRateValue;
	private TextField PositiveToleranceValue;
	private TextField NegativeToleranceValue;
	private TextField DocPresentationDaysValue;
	private OptionGroup PresentationValue;
	private ComboBox PresentationBasisValue;
	private OptionGroup PartialShipmentAllowedValue;
	private OptionGroup TranshipmentAllowedValue;
	private TextField LCReferenceValue;
	private TextField LCDescValue;
	private DateField LatestShipmentDateValue;
	private ComboBox availableByBankValue;
	private Label lcBankValue;
	private TextField CommentsValue;

	private ApplicationContext context;
	/* 文件上传 */
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private Upload upload;
	private FtpFileReceiver receiver;
	private Table fileTable;
	private ContractEventFileService contractEventFileService;
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();

	private ContractShipmentEventService contractShipmentEventService;
	private ContractresourceService contractresourceService;

	private Button save;
	private Button submit;
	private Button resubmit;
	private ConfirmButton cancel;
	private ConfirmButton saveApproved;

	private ItemService itemService;

	private CompanyService companyService;

	private PlaceService placeService;

	private LCService lcService;

	private LCResourceService lcResourceService;

	// private PriceComponentService priceComponentService;
	// private ResourceComponentService resourceComponentService;

	private Table table;

	private Contract contract;

	private Letterofcredit lc;

	private BeanItemContainer<LcResourceMapping> LcResourceMappingContainer;

	private List<LcResourceMapping> LcResourceMappingList;

	private AddLCDetailWindow addLCDetailWindow;

	private LCRefresh lcRefresh;

	@Autowired
	private RepositoryService repositoryService;

	@Autowired
	private FormService formService;

	@Autowired
	private TaskService taskService;
	@Autowired
	private FtpService ftpService;
	@Autowired
	private EnumUtil eu;

	@Autowired
	private ApplicationConfiguration appConfig;
	@Autowired
	private ActivityControlService activityControlService;
	
	private ApplicationConfiguration applicationConfiguration;

	public AddLCWindow(@Autowired ApplicationContext context, LCRefresh lcRefresh) {
		super(); // Set window caption
		center();

		this.context = context;
		this.lcRefresh = lcRefresh;
		activityControlService = context.getBean(ActivityControlService.class);
		itemService = context.getBean(ItemService.class);
		contractresourceService = context.getBean(ContractresourceService.class);
		companyService = context.getBean(CompanyService.class);

		placeService = context.getBean(PlaceService.class);

		lcService = context.getBean(LCService.class);

		lcResourceService = context.getBean(LCResourceService.class);

		LcResourceMappingList = new Vector<LcResourceMapping>();

		repositoryService = context.getBean(RepositoryService.class);

		formService = context.getBean(FormService.class);

		taskService = context.getBean(TaskService.class);

		contractEventFileService = context.getBean(ContractEventFileService.class);

		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);
		
		applicationConfiguration = context.getBean(ApplicationConfiguration.class);
		
		appConfig = context.getBean(ApplicationConfiguration.class);

		ftpService = context.getBean(FtpService.class);
		eu = context.getBean(EnumUtil.class);

		// priceComponentService = context.getBean(PriceComponentService.class);
		// resourceComponentService =
		// context.getBean(ResourceComponentService.class);

		// Panel panel = new Panel();
		// panel.setContent(mainLayout);
		// setContent(panel);
		setCaption(StringConstants.Browse_view);
		setModal(true);
		setWidth("1200px");

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setHeight("600px");
		mainLayout.addStyleName("erp-p-15  erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		// mainLayout.setMargin(true);
		setContent(mainLayout);

		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 6);
		gridLayout.addStyleName("erp-form");
		mainLayout.addComponents(gridLayout);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		Label Imported = new Label(StringConstants.Import_Export);
		Imported.addStyleName("erp-form-label");
		ImportedValue = new OptionGroup();
		ImportedValue.addStyleName("erp-radio");
		ImportedValue.setRequired(true);
		ImportedValue.setRequiredError("Import/Export can not be null.");
		ImportedValue.addItem("Import");
		ImportedValue.addItem("Export");
		ImportedValue.addStyleName("horizontal");

		Label RequestDate = new Label(StringConstants.Request_Date);
		RequestDate.addStyleName("erp-form-label");
		RequestDateValue = new DateField();
		RequestDateValue.addStyleName("erp-form-control");
		RequestDateValue.setDateFormat("yyyy-MM-dd");
		RequestDateValue.setValue(new Date());

		Label Status = new Label(StringConstants.Lc_status);
		Status.addStyleName("erp-form-label");
		StatusValue = new TextField();
		StatusValue.addStyleName("erp-form-control");
		StatusValue.setEnabled(false);

		Label SightUsance = new Label(StringConstants.Sight_Usance);
		SightUsance.addStyleName("erp-form-label");
		SightUsanceValue = new OptionGroup();
		SightUsanceValue.addStyleName("erp-radio");
		SightUsanceValue.addItem("Sight");
		SightUsanceValue.addItem("Usance");
		SightUsanceValue.setValue("Sight");
		SightUsanceValue.addStyleName("horizontal");

		Label ApplicationRule = new Label(StringConstants.Applicable_Rule);
		ApplicationRule.addStyleName("erp-form-label");
		ApplicationRuleValue = new ComboBox();
		ApplicationRuleValue.addStyleName("erp-form-control");
		ItemGroup ApplicationRuleValueGroup = new ItemGroup();
		ApplicationRuleValueGroup.setId(ItemConstants.GROUP_LC_APPLICABLE_RULE);
		List<Item> ApplicationRuleValueList = itemService.findByItemGroup(ApplicationRuleValueGroup);
		BeanItemContainer<Item> ApplicationRuleValueContainer = new BeanItemContainer<Item>(Item.class);
		ApplicationRuleValueContainer.addAll(ApplicationRuleValueList);
		ApplicationRuleValue.setContainerDataSource(ApplicationRuleValueContainer);
		ApplicationRuleValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		ApplicationRuleValue.setItemCaptionPropertyId("name");
		ApplicationRuleValue.setValue(itemService.findById(ItemConstants.ITEM_UCP));
		// 结算次数
		Label settlementTimes = new Label(StringConstants.Settlement_Times);
		settlementTimes.addStyleName("erp-form-label");
		SettlementTimesValue = new ComboBox();
		SettlementTimesValue.addStyleName("erp-form-control");
		SettlementTimesValue.setRequired(true);
		SettlementTimesValue.setRequiredError("Settlement Times can not be null.");
		ItemGroup itemGroup = new ItemGroup();
		itemGroup.setId(ItemConstants.GROUP_SETTLEMENT_TIMES);
		List<Item> settlementTimesList = itemService.findByItemGroup(itemGroup);
		BeanItemContainer<Item> settlementTimesValueContainer = new BeanItemContainer<Item>(Item.class);
		settlementTimesValueContainer.addAll(settlementTimesList);
		SettlementTimesValue.setContainerDataSource(settlementTimesValueContainer);
		SettlementTimesValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		SettlementTimesValue.setItemCaptionPropertyId("name");
		SettlementTimesValue.setNullSelectionItemId("");

		Label Applicant = new Label(StringConstants.Applicant);
		Applicant.addStyleName("erp-form-label");
		ApplicantValue = new ErpComboBox();
		ApplicantValue.addStyleName("erp-form-control");
		ApplicantValue.setRequired(true);
		ApplicantValue.setRequiredError("Applicant can not be null.");
		ApplicantValueContainer = new BeanItemContainer<Company>(Company.class);
		ApplicantValue.setContainerDataSource(ApplicantValueContainer);
		ApplicantValue.addValueChangeListener(e -> {
			try {
				ApplicantValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				ApplicantValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label Beneficiary = new Label(StringConstants.Beneficiary);
		Beneficiary.addStyleName("erp-form-label");
		BeneficiaryValue = new ErpComboBox();
		BeneficiaryValue.addStyleName("erp-form-control");
		BeneficiaryValue.setRequired(true);
		BeneficiaryValue.setRequiredError("Beneficiary can not be null.");
		BeneficiaryValueContainer = new BeanItemContainer<Company>(Company.class);
		BeneficiaryValue.setContainerDataSource(BeneficiaryValueContainer);
		BeneficiaryValue.addValueChangeListener(e -> {
			try {
				BeneficiaryValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				BeneficiaryValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label ReImbursement = new Label(StringConstants.TT_Reimbursement_Allowed);
		ReImbursement.addStyleName("erp-form-label");
		ReImbursementValue = new OptionGroup();
		ReImbursementValue.addStyleName("erp-radio");
		ReImbursementValue.addItem("Yes");
		ReImbursementValue.addItem("No");
		ReImbursementValue.setValue("No");
		ReImbursementValue.addStyleName("horizontal");

		Label AdvisingBank = new Label(StringConstants.Advising_Bank);
		AdvisingBank.addStyleName("erp-form-label");
		AdvisingBankValue = new ErpComboBox();
		AdvisingBankValue.addStyleName("erp-form-control");
		AdvisingBankValue.setRequired(true);
		AdvisingBankValue.setRequiredError("Advising Bank can not be null.");
		List<Company> AdvisingBankValueList = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_BANK.getId());
		BeanItemContainer<Company> AdvisingBankValueContainer = new BeanItemContainer<Company>(Company.class);
		AdvisingBankValueContainer.addAll(AdvisingBankValueList);
		AdvisingBankValue.setContainerDataSource(AdvisingBankValueContainer);

		AdvisingBankValue.addValueChangeListener(e -> {
			// Negotiating Bank:出口默认为advising bank，允许修改
			// if (ImportedValue.getValue() != null &&
			// StringUtils.equals((String) ImportedValue.getValue(), "Export"))
			// {
			// NegotiatingBankValue.setEnabled(true);
			if (NegotiatingBankValue.isEnabled()) {
				NegotiatingBankValue.setValue((Company) AdvisingBankValue.getValue());
			}

			try {
				AdvisingBankValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				AdvisingBankValue.setValidationVisible(true);
				submit.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label NegotiatingBank = new Label(StringConstants.Negotiating_Bank);
		NegotiatingBank.addStyleName("erp-form-label");
		NegotiatingBankValue = new ErpComboBox();
		NegotiatingBankValue.addStyleName("erp-form-control");
		List<Company> NegotiatingBankValueList = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_BANK.getId());
		BeanItemContainer<Company> NegotiatingBankValueContainer = new BeanItemContainer<Company>(Company.class);
		NegotiatingBankValueContainer.addAll(NegotiatingBankValueList);
		NegotiatingBankValue.setContainerDataSource(NegotiatingBankValueContainer);

		Label AvailableBy = new Label(StringConstants.Available_By);
		AvailableBy.addStyleName("erp-form-label");
		// AvailableByValue = new ComboBox();
		// AvailableByValue.addStyleName("erp-form-control");
		// ItemGroup AvailableByValueGroup = new ItemGroup();
		// AvailableByValueGroup.setId(ItemConstants.GROUP_LC_AVAILABLE_BY);
		// List<Item> AvailableByValueList =
		// itemService.findByItemGroup(AvailableByValueGroup);
		// BeanItemContainer<Item> AvailableByContainer = new
		// BeanItemContainer<Item>(Item.class);
		// AvailableByContainer.addAll(AvailableByValueList);
		// AvailableByValue.setContainerDataSource(AvailableByContainer);
		// AvailableByValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		// AvailableByValue.setItemCaptionPropertyId("name");
		availableByBankValue = new ComboBox();
		availableByBankValue.addStyleName("erp-form-control");
		List<Item> availableByBankList = itemService.findByGroup(ItemConstants.GROUP_LC_AVAILABLE_BY);
		BeanItemContainer<Item> availableByBankContainer = new BeanItemContainer<Item>(Item.class);
		availableByBankContainer.addAll(availableByBankList);
		availableByBankValue.setContainerDataSource(availableByBankContainer);
		availableByBankValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		availableByBankValue.setItemCaptionPropertyId("name");

		Label ExpiryDate = new Label(StringConstants.Date_of_Expiry);
		ExpiryDate.addStyleName("erp-form-label");
		HorizontalLayout ExpiryDateLayout = new HorizontalLayout();
		ExpiryDateLayout.setWidth("200px");
		ExpiryDatePre = new ComboBox();
		ExpiryDatePre.setWidth("80px");
		ExpiryDatePre.setNullSelectionItemId("");
		ExpiryDatePre.addItems("DD", "BLD", "LCD");
		ExpiryDatePre.select("DD");
		VerticalLayout varyLayout = new VerticalLayout();
		ExpiryDateLayout.addComponents(ExpiryDatePre, varyLayout);

		ExpiryDateTxt = new TextField();
		varyLayout.addComponent(ExpiryDateTxt);
		varyLayout.setComponentAlignment(ExpiryDateTxt, Alignment.MIDDLE_LEFT);
		ExpiryDateTxt.setVisible(false);
		ExpiryDateTxt.setWidth("100px");
		ExpiryDateTxt.setRequiredError("Days can not be null.");
		ExpiryDateTxt.addValidator(new RegexpValidator("^\\d{1,10}$", "The Days is a positive Integer."));
		ExpiryDateDte = new DateField();
		varyLayout.addComponent(ExpiryDateDte);
		ExpiryDateDte.setVisible(true);
		ExpiryDateDte.setRequired(true);
		ExpiryDateDte.setWidth("120px");
		ExpiryDateDte.setDateFormat("yyyy-MM-dd");
		ExpiryDateDte.setRequiredError("Date can not be null.");
		varyLayout.addComponents(ExpiryDateTxt, ExpiryDateDte);

		ExpiryDatePre.addValueChangeListener(e -> {
			if (ExpiryDatePre.getValue() != null) {
				if (ExpiryDatePre.getValue().equals("DD")) {
					ExpiryDateDte.setVisible(true);
					ExpiryDateDte.setRequired(true);

					ExpiryDateTxt.setVisible(false);
					ExpiryDateTxt.setRequired(false);
				} else {
					ExpiryDateDte.setVisible(false);
					ExpiryDateDte.setRequired(false);

					ExpiryDateTxt.setVisible(true);
					ExpiryDateTxt.setRequired(true);
				}
			}
		});
		ExpiryDateDte.addValueChangeListener(e -> {
			try {
				ExpiryDateDte.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				ExpiryDateDte.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});
		ExpiryDateTxt.addValueChangeListener(e -> {
			try {
				ExpiryDateTxt.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				ExpiryDateTxt.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label PlaceOfExpiry = new Label(StringConstants.Place_of_Expiry);
		PlaceOfExpiry.addStyleName("erp-form-label");
		PlaceOfExpiryValue = new ComboBox();
		PlaceOfExpiryValue.addStyleName("erp-form-control");
		PlaceOfExpiryValue.setRequired(true);
		PlaceOfExpiryValue.setRequiredError("Place of Expiry can not be null.");
		List<Place> PlaceValueList = placeService.findAll();
		BeanItemContainer<Place> PlaceOfExpiryValueContainer = new BeanItemContainer<Place>(Place.class);
		PlaceOfExpiryValueContainer.addAll(PlaceValueList);
		PlaceOfExpiryValue.setContainerDataSource(PlaceOfExpiryValueContainer);
		PlaceOfExpiryValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		PlaceOfExpiryValue.setItemCaptionPropertyId("name");
		PlaceOfExpiryValue.setValue(placeService.findByName("Negotiations Bank's counter"));

		PlaceOfExpiryValue.addValueChangeListener(e -> {
			try {
				PlaceOfExpiryValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				PlaceOfExpiryValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label lcDueDate = new Label(StringConstants.LC_DUE_DATE);
		lcDueDate.addStyleName("erp-control-label");
		lcDueDateLabel = new Label();
		lcDueDateLabel.addStyleName("erp-form-control");
		lcDueDateLabel.setContentMode(ContentMode.HTML);
		
		// LC Bank
		Label lcBank = new Label(StringConstants.LC_BANK);
		lcBank.addStyleName("erp-form-label");

		lcBankValue = new Label();
		//
		HorizontalLayout detailsLayout = new HorizontalLayout();
		mainLayout.addComponents(detailsLayout);
		detailsLayout.setWidth("100%");

		Label detailLabel = new Label(StringConstants.LC_Resource_Detail);
		detailsLayout.addComponent(detailLabel);
		detailsLayout.setExpandRatio(detailLabel, 1.0f);
		detailsLayout.setComponentAlignment(detailLabel, Alignment.MIDDLE_LEFT);

		Button editButton = new Button(StringConstants.Edit_Details);
		editButton.addStyleName("erp-btn erp-primary");
		detailsLayout.addComponent(editButton);
		detailsLayout.setExpandRatio(editButton, 3.0f);
		detailsLayout.setComponentAlignment(editButton, Alignment.MIDDLE_CENTER);

		editButton.addClickListener(e -> {
			addLCDetailWindow = new AddLCDetailWindow(context, this);
			addLCDetailWindow.setLc(lc, contract);
			addLCDetailWindow.initData(LcResourceMappingList);
			// addContractPaymentDetailWindow.initData(contract,PaymentDetailList);

			UI.getCurrent().addWindow(addLCDetailWindow);
		});

		mainLayout.addComponent(buildTable());

		/*------------------------------------------------------------------------------------------*/
		HorizontalLayout LCAmountLayout = new HorizontalLayout();

		Label LCAmount = new Label(StringConstants.LC_Amount);
		LCAmount.addStyleName("erp-form-label");
		LCAmountValue = new TextField();
		LCAmountValue.addStyleName("erp-form-control");
		LCAmountValue.setRequired(true);
		LCAmountValue.setRequiredError("L/C Amount can not be null.");
		LCAmountValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The L/C Amount is a BigDecimal and has 1-3 decimal places."));
		// LCAmountValue.setEnabled(false);
		LCAmountValue.setValue("0");

		LCAmountValue.addValueChangeListener(e -> {
			try {
				String value = LCAmountValue.getValue();
				String newstr = LCAmountValue.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					LCAmountValue.setValue(newstr);
					return;
				}

				LCAmountValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				LCAmountValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});
		LCAmountLayout.addComponent(LCAmountValue);

		Label PositiveTolerance = new Label(StringConstants.APT);
		PositiveTolerance.addStyleName("erp-form-label");
		PositiveToleranceValue = new TextField();
		PositiveToleranceValue.addStyleName("erp-form-control");
		PositiveToleranceValue.setRequired(true);
		PositiveToleranceValue.setRequiredError("Amount Positive Tolerance can not be null.");
		PositiveToleranceValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Positive Tolerance is a BigDecimal and has 1-3 decimal places."));
		PositiveToleranceValue.setWidth("50px");

		PositiveToleranceValue.addValueChangeListener(e -> {
			try {
				String str = PositiveToleranceValue.getValue();
				String newStr = PositiveToleranceValue.getValue().trim().replaceAll(",", "");

				if (!str.equals(newStr)) {
					PositiveToleranceValue.setValue(newStr);
					return;
				}
				PositiveToleranceValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				PositiveToleranceValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		Label NegativeTolerance = new Label(StringConstants.ANT);
		NegativeTolerance.addStyleName("erp-form-label");
		NegativeToleranceValue = new TextField();
		NegativeToleranceValue.addStyleName("erp-form-control");
		NegativeToleranceValue.setRequired(true);
		NegativeToleranceValue.setRequiredError("Amount Negative Tolerance can not be null.");
		NegativeToleranceValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Negative Tolerance is a BigDecimal and has 1-3 decimal places."));
		NegativeToleranceValue.setWidth("50px");

		NegativeToleranceValue.addValueChangeListener(e -> {
			try {
				String str = NegativeToleranceValue.getValue();
				String newStr = NegativeToleranceValue.getValue().trim().replaceAll(",", "");

				if (!str.equals(newStr)) {
					NegativeToleranceValue.setValue(newStr);
					return;
				}
				NegativeToleranceValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				NegativeToleranceValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		Label plus = new Label("+");
		plus.addStyleName("erp-form-label");
		LCAmountLayout.addComponent(plus);
		LCAmountLayout.setComponentAlignment(plus, Alignment.MIDDLE_RIGHT);
		LCAmountLayout.addComponent(PositiveToleranceValue);
		Label symbol = new Label("% / -");
		symbol.addStyleName("erp-form-label");
		LCAmountLayout.addComponent(symbol);
		LCAmountLayout.setComponentAlignment(symbol, Alignment.MIDDLE_CENTER);
		LCAmountLayout.addComponent(NegativeToleranceValue);
		Label percent = new Label("%");
		percent.addStyleName("erp-form-label");
		LCAmountLayout.addComponent(percent);
		LCAmountLayout.setComponentAlignment(percent, Alignment.MIDDLE_LEFT);

		Label LCAmountCalculation = new Label(StringConstants.LC_Amount_Remark);
		LCAmountCalculation.addStyleName("erp-form-label");
		LCAmountCalculationValue = new TextField();
		LCAmountCalculationValue.addStyleName("erp-form-control");
		// LCAmountCalculationValue.setRequired(true);
		// LCAmountCalculationValue.setRequiredError("L/C Amount Rmeark can not
		// be null.");
		// LCAmountCalculationValue.addValidator( new StringLengthValidator("The
		// L/C Amount Remark must be 1-255 characters.", 1, 255, false));

		/*
		 * LCAmountCalculationValue.addValueChangeListener(e -> { try {
		 * LCAmountCalculationValue.validate(); submit.setEnabled(true); } catch
		 * (InvalidValueException invalidValueException) {
		 * NotificationUtil.show(invalidValueException.getMessage());
		 * LCAmountCalculationValue.setValidationVisible(true);
		 * submit.setEnabled(false); } });
		 */

		Label LCCurrency = new Label(StringConstants.LC_Currency);
		LCCurrency.addStyleName("erp-form-label");
		LCCurrencyValue = new ComboBox();
		LCCurrencyValue.addStyleName("erp-form-control");
		LCCurrencyValue.setRequired(true);
		LCCurrencyValue.setRequiredError("Place of Expiry can not be null.");
		List<Item> LCCurrencyList = itemService.findByGroup(ItemConstants.GROUP_CURRENCY_TYPE);
		BeanItemContainer<Item> LCCurrencyValueValueContainer = new BeanItemContainer<Item>(Item.class);
		LCCurrencyValueValueContainer.addAll(LCCurrencyList);
		LCCurrencyValue.setContainerDataSource(LCCurrencyValueValueContainer);
		LCCurrencyValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		LCCurrencyValue.setItemCaptionPropertyId("name");
		ItemGroup group = new ItemGroup();
		group.setId(ItemConstants.GROUP_CURRENCY_TYPE);
		LCCurrencyValue.setValue(itemService.findByItemGroupAndName(group, "USD"));

		LCCurrencyValue.addValueChangeListener(e -> {
			try {
				LCCurrencyValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				LCCurrencyValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label UsanceDays = new Label(StringConstants.Usance_Days);
		UsanceDays.addStyleName("erp-form-label");
		UsanceDaysValue = new TextField();
		UsanceDaysValue.addStyleName("erp-form-control");
		UsanceDaysValue.setRequiredError("Usance Days can not be null.");
		UsanceDaysValue.addValidator(new RegexpValidator("^\\d{1,10}$", "The Usance Days is a positive Integer."));

		UsanceDaysValue.addValueChangeListener(e -> {
			try {
				UsanceDaysValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				UsanceDaysValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label AnnualInterestRate = new Label(StringConstants.UIRPA);
		AnnualInterestRate.addStyleName("erp-form-label");
		AnnualInterestRateValue = new TextField();
		AnnualInterestRateValue.addStyleName("erp-form-control");
		AnnualInterestRateValue.setRequiredError("Usance interest rate per annum can not be null.");
		AnnualInterestRateValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Usance interest rate per annum is a BigDecimal and has 1-3 decimal places."));

		AnnualInterestRateValue.addValueChangeListener(e -> {
			try {
				String value = AnnualInterestRateValue.getValue();
				String newstr = AnnualInterestRateValue.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					AnnualInterestRateValue.setValue(newstr);
					return;
				}
				AnnualInterestRateValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				AnnualInterestRateValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label DocPresentationDays = new Label(StringConstants.Presentation);
		DocPresentationDays.addStyleName("erp-form-label");
		DocPresentationDaysValue = new TextField();
		DocPresentationDaysValue.addStyleName("erp-form-control");
		DocPresentationDaysValue
				.addValidator(new RegexpValidator("^\\d{1,10}$", "The Presentation Days is a positive integer."));

		DocPresentationDaysValue.addValueChangeListener(e -> {
			try {
				DocPresentationDaysValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				DocPresentationDaysValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label Presentation = new Label(StringConstants.Presentation_Days);
		Presentation.addStyleName("erp-form-label");
		PresentationValue = new OptionGroup();
		PresentationValue.addStyleName("erp-radio");
		PresentationValue.addItem("Before");
		PresentationValue.addItem("After");
		PresentationValue.addStyleName("horizontal");

		Label PresentationBasis = new Label(StringConstants.Presentation_Basis);
		PresentationBasis.addStyleName("erp-form-label");
		PresentationBasisValue = new ComboBox();
		PresentationBasisValue.addStyleName("erp-form-control");
		ItemGroup PresentationBasisValueGroup = new ItemGroup();
		PresentationBasisValueGroup.setId(ItemConstants.GROUP_LC_PRESENTATION_BASIS);
		List<Item> PresentationBasisValueList = itemService.findByItemGroup(PresentationBasisValueGroup);
		BeanItemContainer<Item> PresentationBasisContainer = new BeanItemContainer<Item>(Item.class);
		PresentationBasisContainer.addAll(PresentationBasisValueList);
		PresentationBasisValue.setContainerDataSource(PresentationBasisContainer);
		PresentationBasisValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		PresentationBasisValue.setItemCaptionPropertyId("name");

		Label PartialShipmentAllowed = new Label(StringConstants.Partial_Shipment_Allowed);
		PartialShipmentAllowed.addStyleName("erp-form-label");
		PartialShipmentAllowedValue = new OptionGroup();
		PartialShipmentAllowedValue.addStyleName("erp-radio");
		PartialShipmentAllowedValue.addItem("Yes");
		PartialShipmentAllowedValue.addItem("No");
		PartialShipmentAllowedValue.setValue("No");
		PartialShipmentAllowedValue.addStyleName("horizontal");

		Label TranshipmentAllowed = new Label(StringConstants.Transhipment_Allowed);
		TranshipmentAllowed.addStyleName("erp-form-label");
		TranshipmentAllowedValue = new OptionGroup();
		TranshipmentAllowedValue.addStyleName("erp-radio");
		TranshipmentAllowedValue.addItem("Yes");
		TranshipmentAllowedValue.addItem("No");
		TranshipmentAllowedValue.setValue("No");
		TranshipmentAllowedValue.addStyleName("horizontal");

		Label LatestShipmentDate = new Label(StringConstants.Latest_Shipment_Date);
		LatestShipmentDate.addStyleName("erp-form-label");
		LatestShipmentDateValue = new DateField();
		LatestShipmentDateValue.addStyleName("erp-form-control");
		LatestShipmentDateValue.setRequired(true);
		LatestShipmentDateValue.setRequiredError("Latest Shipment Date can not be null.");
		LatestShipmentDateValue.setDateFormat("yyyy-MM-dd");

		LatestShipmentDateValue.addValueChangeListener(e -> {
			try {
				LatestShipmentDateValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				LatestShipmentDateValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});
		
		Label CommentsLabel = new Label(StringConstants.Comment);
		CommentsLabel.addStyleName("erp-form-label");
		CommentsValue = new TextField();
		CommentsValue.addStyleName("erp-form-control");
		
		gridLayout.addComponent(Imported, 0, 0);
		gridLayout.addComponent(ImportedValue, 1, 0);
		gridLayout.addComponent(RequestDate, 2, 0);
		gridLayout.addComponent(RequestDateValue, 3, 0);
		gridLayout.addComponent(Status, 4, 0);
		gridLayout.addComponent(StatusValue, 5, 0);

		gridLayout.addComponent(SightUsance, 0, 1);
		gridLayout.addComponent(SightUsanceValue, 1, 1);
		gridLayout.addComponent(ApplicationRule, 2, 1);
		gridLayout.addComponent(ApplicationRuleValue, 3, 1);
		gridLayout.addComponent(settlementTimes, 4, 1);
		gridLayout.addComponent(SettlementTimesValue, 5, 1);

		gridLayout.addComponent(Applicant, 0, 2);
		gridLayout.addComponent(ApplicantValue, 1, 2);
		gridLayout.addComponent(Beneficiary, 2, 2);
		gridLayout.addComponent(BeneficiaryValue, 3, 2);
		gridLayout.addComponent(ReImbursement, 4, 2);
		gridLayout.addComponent(ReImbursementValue, 5, 2);

		gridLayout.addComponent(AdvisingBank, 0, 3);
		gridLayout.addComponent(AdvisingBankValue, 1, 3);
		gridLayout.addComponent(NegotiatingBank, 2, 3);
		gridLayout.addComponent(NegotiatingBankValue, 3, 3);
		gridLayout.addComponent(AvailableBy, 4, 3);
		gridLayout.addComponent(availableByBankValue, 5, 3);

		gridLayout.addComponent(ExpiryDate, 0, 4);
		gridLayout.addComponent(ExpiryDateLayout, 1, 4);
		gridLayout.addComponent(PlaceOfExpiry, 2, 4);
		gridLayout.addComponent(PlaceOfExpiryValue, 3, 4);
		gridLayout.addComponent(lcBank, 0, 5);
		gridLayout.addComponent(lcBankValue, 1, 5,3,5);
		gridLayout.addComponent(lcDueDate, 4, 5);
		gridLayout.addComponent(lcDueDateLabel, 5, 5);

		GridLayout gridUnderLayout = new GridLayout(6, 6);
		gridUnderLayout.addStyleName("erp-form");
		mainLayout.addComponents(gridUnderLayout);
		gridUnderLayout.setSpacing(true);
		gridUnderLayout.setWidth("100%");
		gridUnderLayout.addComponent(LCAmount, 0, 0);
		gridUnderLayout.addComponent(LCAmountLayout, 1, 0, 5, 0);

		gridUnderLayout.addComponent(LCAmountCalculation, 0, 1);
		gridUnderLayout.addComponent(LCAmountCalculationValue, 1, 1);
		gridUnderLayout.addComponent(LCCurrency, 2, 1);
		gridUnderLayout.addComponent(LCCurrencyValue, 3, 1);

		gridUnderLayout.addComponent(UsanceDays, 0, 2);
		gridUnderLayout.addComponent(UsanceDaysValue, 1, 2);
		gridUnderLayout.addComponent(AnnualInterestRate, 2, 2);
		gridUnderLayout.addComponent(AnnualInterestRateValue, 3, 2);

		gridUnderLayout.addComponent(DocPresentationDays, 0, 3);
		gridUnderLayout.addComponent(DocPresentationDaysValue, 1, 3);
		gridUnderLayout.addComponent(Presentation, 2, 3);
		gridUnderLayout.addComponent(PresentationValue, 3, 3);
		gridUnderLayout.addComponent(PresentationBasis, 4, 3);
		gridUnderLayout.addComponent(PresentationBasisValue, 5, 3);

		gridUnderLayout.addComponent(PartialShipmentAllowed, 0, 4);
		gridUnderLayout.addComponent(PartialShipmentAllowedValue, 1, 4);
		gridUnderLayout.addComponent(TranshipmentAllowed, 2, 4);
		gridUnderLayout.addComponent(TranshipmentAllowedValue, 3, 4);
		gridUnderLayout.addComponent(LatestShipmentDate, 4, 4);
		gridUnderLayout.addComponent(LatestShipmentDateValue, 5, 4);
		
		gridUnderLayout.addComponent(CommentsLabel,0,5);
		gridUnderLayout.addComponent(CommentsValue,1,5,5,5);

		HorizontalLayout financeLayout = new HorizontalLayout();
		mainLayout.addComponents(financeLayout);

		// 新增LC时，finance下方的内容不允许修改，BE-659
		Label financeLabel = new Label(StringConstants.Finance);
		financeLayout.addComponent(financeLabel);
		financeLayout.setExpandRatio(financeLabel, 1.0f);
		financeLayout.setComponentAlignment(financeLabel, Alignment.MIDDLE_LEFT);

		// 表单布局
		GridLayout financeGrid = new GridLayout(6, 3);
		financeGrid.addStyleName("erp-form");
		mainLayout.addComponents(financeGrid);
		financeGrid.setSpacing(true);
		financeGrid.setWidth("100%");

		Label LCReference = new Label(StringConstants.LC_No);
		LCReference.addStyleName("erp-form-label");
		LCReferenceValue = new TextField();
		LCReferenceValue.setEnabled(false);
		LCReferenceValue.addStyleName("erp-form-control");
		LCReferenceValue.addValidator(new StringLengthValidator("L/C Ref. must be 0-50 characters.", 0, 50, true));

		LCReferenceValue.addValueChangeListener(e -> {
			try {
				LCReferenceValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				LCReferenceValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label LCDesc = new Label(StringConstants.LC_SHORT_DESC);
		LCDesc.addStyleName("erp-form-label");
		LCDescValue = new TextField();
		LCDescValue.setEnabled(false);
		LCDescValue.addStyleName("erp-form-control");
		LCDescValue.addValidator(new StringLengthValidator("L/C Short Desc. must be 0-255 characters.", 0, 255, true));

		LCDescValue.addValueChangeListener(e -> {
			try {
				LCDescValue.validate();
				save.setEnabled(true);
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				LCDescValue.setValidationVisible(true);
				save.setEnabled(false);
				submit.setEnabled(false);
			}
		});

		Label LCType = new Label(StringConstants.LC_Type);
		LCType.addStyleName("erp-form-label");
		LCTypeValue = new ComboBox();
		LCTypeValue.setEnabled(false);
		LCTypeValue.addStyleName("erp-form-control");
		ItemGroup LCTypeValueGroup = new ItemGroup();
		LCTypeValueGroup.setId(ItemConstants.GROUP_LC_TYPE);
		List<Item> LCTypeValueList = itemService.findByItemGroup(LCTypeValueGroup);
		BeanItemContainer<Item> LCTypeValueContainer = new BeanItemContainer<Item>(Item.class);
		LCTypeValueContainer.addAll(LCTypeValueList);
		LCTypeValue.setContainerDataSource(LCTypeValueContainer);
		LCTypeValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		LCTypeValue.setItemCaptionPropertyId("name");

		Label IssuingBank = new Label(StringConstants.Issuing_Bank);
		IssuingBank.addStyleName("erp-form-label");
		IssuingBankValue = new ErpComboBox();
		IssuingBankValue.setEnabled(false);
		IssuingBankValue.addStyleName("erp-form-control");
		List<Company> IssuingBankValueList = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_BANK.getId());
		BeanItemContainer<Company> IssuingBankValueContainer = new BeanItemContainer<Company>(Company.class);
		IssuingBankValueContainer.addAll(IssuingBankValueList);
		IssuingBankValue.setContainerDataSource(IssuingBankValueContainer);

		Label LCDate = new Label(StringConstants.Date_of_Issue);
		LCDate.addStyleName("erp-form-label");
		LCDateValue = new DateField();
		LCDateValue.setEnabled(false);
		LCDateValue.addStyleName("erp-form-control");
		LCDateValue.setDateFormat("yyyy-MM-dd");

		financeGrid.addComponent(LCReference, 0, 0);
		financeGrid.addComponent(LCReferenceValue, 1, 0);
		financeGrid.addComponent(LCDesc, 2, 0);
		financeGrid.addComponent(LCDescValue, 3, 0);

		financeGrid.addComponent(LCType, 0, 1);
		financeGrid.addComponent(LCTypeValue, 1, 1);
		financeGrid.addComponent(IssuingBank, 2, 1);
		financeGrid.addComponent(IssuingBankValue, 3, 1);
		financeGrid.addComponent(LCDate, 4, 1);
		financeGrid.addComponent(LCDateValue, 5, 1);

		// 附件表格布局
		VerticalLayout tableLayout = buildFile();
		mainLayout.addComponents(tableLayout);

		// 提交
		HorizontalLayout ActionLayout = new HorizontalLayout();
		ActionLayout.addStyleName("erp-mb-15");
		mainLayout.addComponent(ActionLayout);
		mainLayout.setComponentAlignment(ActionLayout, Alignment.MIDDLE_CENTER);

		save = new Button(StringConstants.Save_Draft);
		save.addStyleName("erp-btn erp-primary erp-mr-5");

		submit = new Button(StringConstants.Submit_LC);
		submit.addStyleName("erp-btn erp-dark erp-mr-5");

		resubmit = new Button(StringConstants.Resubmit_LC);
		resubmit.addStyleName("erp-btn erp-dark erp-mr-5");

		cancel = new ConfirmButton(StringConstants.CANCEL, StringConstants.CONFIRM_CANCEL);
		cancel.addStyleName("erp-btn erp-secondary");

		saveApproved = new ConfirmButton(StringConstants.SAVE, StringConstants.CONFIRM_CONFIRM);
		saveApproved.addStyleName("erp-btn erp-dark erp-mr-5");

		ActionLayout.addComponent(save);
		ActionLayout.setComponentAlignment(save, Alignment.MIDDLE_CENTER);
		ActionLayout.addComponent(submit);
		ActionLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
		ActionLayout.addComponent(resubmit);
		ActionLayout.setComponentAlignment(resubmit, Alignment.MIDDLE_CENTER);
		ActionLayout.addComponent(cancel);
		ActionLayout.setComponentAlignment(cancel, Alignment.MIDDLE_CENTER);
		ActionLayout.addComponent(saveApproved);
		ActionLayout.setComponentAlignment(saveApproved, Alignment.MIDDLE_CENTER);

		initEvent();
	}

	private void initEvent() {
		ImportedValue.addValueChangeListener(e -> {
			if (ImportedValue.getValue() != null) {

				Company intLe = appConfig.getDefaultIntLE();
				List<Company> companyList = companyService
						.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId());
				companyList.remove(intLe);

				if (StringUtils.equals((String) ImportedValue.getValue(), "Import")) {
					// 进口默认PSU/出口默认出口合同方，设下拉菜单可选出口合同相关开证公司
					ApplicantValueContainer.removeAllItems();
					ApplicantValueContainer.addItem(intLe);
					for (String x : appConfig.getEquivalentIntLe()) {
						ApplicantValueContainer.addItem(companyService.findByCodeAndCompanyType(x,ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getItem()));
					}

					ApplicantValue.setValue(intLe);

					BeneficiaryValueContainer.removeAllItems();
					BeneficiaryValueContainer.addAll(companyList);

					if (contract != null && contract.getId() != null) {
						BeneficiaryValue.setValue(contract.getShipCounterpartyId());
					}

					// 进口不填，出口默认为advising bank，允许修改
					NegotiatingBankValue.setValue(null);
					NegotiatingBankValue.setEnabled(false);

					LCReferenceValue.setEnabled(false);
					LCDescValue.setEnabled(false);
					IssuingBankValue.setEnabled(false);
					LCDateValue.setEnabled(false);
				} else if (StringUtils.equals((String) ImportedValue.getValue(), "Export")) {
					// 进口默认进口合同方，设下拉菜单可选出口合同相关开证公司/出口默认PSU
					ApplicantValueContainer.removeAllItems();
					ApplicantValueContainer.addAll(companyList);

					if (contract != null && contract.getId() != null)
						ApplicantValue.setValue(contract.getCounterpartyId());

					BeneficiaryValueContainer.removeAllItems();
					BeneficiaryValueContainer.addItem(intLe);
					BeneficiaryValue.setValue(intLe);

					// 进口不填，出口默认为advising bank，允许修改
					NegotiatingBankValue.setEnabled(true);

					LCReferenceValue.setEnabled(true);
					LCDescValue.setEnabled(true);
					IssuingBankValue.setEnabled(true);
					LCDateValue.setEnabled(true);
				}
			}

			try {
				ImportedValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				ImportedValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		ImportedValue.setValue("Import");

		SightUsanceValue.addValueChangeListener(e -> {
			if (SightUsanceValue.getValue() != null
					&& StringUtils.equals((String) SightUsanceValue.getValue(), "Usance")) {

				UsanceDaysValue.setRequired(true);
				AnnualInterestRateValue.setRequired(true);
			} else {
				UsanceDaysValue.setRequired(false);
				AnnualInterestRateValue.setRequired(false);
			}
		});
		// 保存
		save.addClickListener(e -> {

			save.setEnabled(false);

			saveData();

			Item lcstatus = new Item();
			lcstatus.setId(ItemConstants.ITEM_LC_DRAFT);
			lc.setStatus(lcstatus);
			lcService.save(lc);
			commitAfter();
		});
		
		// 提交
		submit.addClickListener(e -> {

			submit.setEnabled(false);
			// 判断必输项
			if (!judgment()) {
				submit.setEnabled(true);
				return;
			}

			saveData();

			if (lc.getImported().equals("Import")) {
				
				List<Task> taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "LC")
						.processVariableValueEquals("eventId", new Integer(lc.getId()).toString()).list();
				
				if(taskList.size()>0) {
					commitAfter();
				}
				
				String flowName = activityControlService.findByTeamIdAndProcessName(contract.getProfitCenter(),
						"LCConfirm");
				ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
						.processDefinitionKey(flowName).latestVersion().singleResult();

				Map<String, String> variables = new HashMap<String, String>();
				variables.put("costCenter", contract.getCostCenter().getCostCenterCode());
				variables.put("contractOperator", contract.getOperationUserId().getUserid());
				variables.put("eventType", "LC");
				variables.put("eventAction", "Submit");
				variables.put("eventUser", getCurrentUser().getUserid());
				variables.put("eventId", new Integer(lc.getId()).toString());

				formService.submitStartFormData(processDefintition.getId(), variables);

			} else {
				List<Company> companyList = new ArrayList<>();
				for (String c : applicationConfiguration.getEquivalentIntLe()) {
					companyList.add(companyService.findByCodeAndCompanyType(c,ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getItem()));
				}			

				if((companyList.contains(contract.getCounterpartyId())&&!contract.getCounterpartyId().getCompanyCode().equals("XINSTEEL"))||
						contract.getProfitCenter().getName().contains("Nickel Ore")||
						contract.getProfitCenter().getName().contains("WuAiping")){
					//RGL收证不用审批
					// 团队出口LC不需要审批，直接由财务通知
					Item approved = new Item();
					approved.setId(eu.getId(LCStatus.Submit));
					lc.setStatus(approved);
					lc = lcService.save(lc);
				}else {
					
					List<Task> taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "LC")
							.processVariableValueEquals("eventId", new Integer(lc.getId()).toString()).list();
					
					if(taskList.size()>0) {
						commitAfter();
					}
					
					String flowName = activityControlService.findByTeamIdAndProcessName(contract.getProfitCenter(),
							"ELCConfirm");
					ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
							.processDefinitionKey(flowName).latestVersion().singleResult();
	
					Map<String, String> variables = new HashMap<String, String>();
					variables.put("costCenter", contract.getCostCenter().getCostCenterCode());
					variables.put("contractOperator", contract.getOperationUserId().getUserid());
					variables.put("eventType", "LC");
					variables.put("eventAction", "Submit");
					variables.put("eventUser", getCurrentUser().getUserid());
					variables.put("eventId", new Integer(lc.getId()).toString());
	
					formService.submitStartFormData(processDefintition.getId(), variables);
				}
			}

			commitAfter();
		});

		resubmit.addClickListener(e -> {
			resubmit.setEnabled(false);
			// 判断必输项
			if (!judgment()) {
				resubmit.setEnabled(true);
				return;
			}

			saveData();

			List<Task> taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "LC")
					.processVariableValueEquals("eventId", new Integer(lc.getId()).toString()).list();
			for (Task task : taskList) {
				Map<String, String> processInsteanceVariables = new HashMap<>();
				processInsteanceVariables.put("RejectedAction", "ReSubmit");
				taskService.setVariables(task.getId(), processInsteanceVariables);
				taskService.setAssignee(task.getId(), getCurrentUser().getUserid());
				taskService.complete(task.getId());
			}

			commitAfter();
		});

		cancel.addClickListener(e -> {
			List<Task> taskList = taskService.createTaskQuery().processVariableValueEquals("eventType", "LC")
					.processVariableValueEquals("eventId", new Integer(lc.getId()).toString()).list();
			for (Task task : taskList) {
				Map<String, String> processInsteanceVariables = new HashMap<>();
				processInsteanceVariables.put("RejectedAction", "Delete");
				taskService.setVariables(task.getId(), processInsteanceVariables);
				taskService.setAssignee(task.getId(), getCurrentUser().getUserid());
				taskService.complete(task.getId());
			}

			String flowName = activityControlService.findByTeamIdAndProcessName(contract.getProfitCenter(),
					"LCConfirm");
			ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
					.processDefinitionKey(flowName).latestVersion().singleResult();
			if (taskList.size() == 0) {
				Map<String, String> variables = new HashMap<String, String>();
				variables.put("costCenter", contract.getCostCenter().getCostCenterCode());
				variables.put("contractOperator", contract.getOperationUserId().getUserid());
				variables.put("eventType", "LC");
				variables.put("eventAction", "Delete");
				variables.put("eventUser", getCurrentUser().getUserid());
				variables.put("eventId", new Integer(lc.getId()).toString());

				ProcessInstance processInstance = formService.submitStartFormData(processDefintition.getId(),
						variables);
			}

			commitAfter();
		});

		saveApproved.addClickListener((e) -> {
			saveApproved.setEnabled(false);
			// 判断必输项
			if (!judgment()) {
				saveApproved.setEnabled(true);
				return;
			}

			lc.setEditTimes(lc.getEditTimes() + 1);
			saveData();

			commitAfter();
		});

	}

	private void saveData() {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		if (lc == null) {
			lc = new Letterofcredit();
		}

		// 2017-02-14 BE-31
		if (lc.getId() == null) {
			lc.setCreateBy(getCurrentUser());
			lc.setCreateTime(new Date());
		}

		lc.setUpdateBy(getCurrentUser());
		lc.setUpdateTime(new Date());

		// Item usdCurreny = new Item();
		// usdCurreny.setId(ItemConstants.ITEM_USD);

		lc.setLcCurrency((Item) LCCurrencyValue.getValue());
		lc.setImported((String) ImportedValue.getValue());
		lc.setRequestDate(RequestDateValue.getValue());
		lc.setSightUsance((String) SightUsanceValue.getValue());
		lc.setLcType((Item) LCTypeValue.getValue());
		lc.setApplicationRule((Item) ApplicationRuleValue.getValue());
		lc.setSettlementTimes((Item) SettlementTimesValue.getValue());
		lc.setApplicant((Company) ApplicantValue.getValue());
		lc.setCounterparty((Company) BeneficiaryValue.getValue());
		lc.setReImbursement((String) ReImbursementValue.getValue());
		lc.setIssueBank((Company) IssuingBankValue.getValue());
		lc.setAdvisingBank((Company) AdvisingBankValue.getValue());
		lc.setNegotiatingBank((Company) NegotiatingBankValue.getValue());
		// lc.setAvailableBy((Item) AvailableByValue.getValue());
		lc.setLcDate(LCDateValue.getValue());
		// lc.setExpiryDate(ExpiryDateValue.getValue());
		if (ExpiryDatePre.getValue() == null && ExpiryDatePre.getValue().equals(""))
			lc.setExpiryDateDesc(null);
		else {
			if (ExpiryDatePre.getValue().equals("DD")) {
				String d = "";
				if (ExpiryDateDte.getValue() != null)
					d = sdf.format(ExpiryDateDte.getValue());
				lc.setExpiryDateDesc(ExpiryDatePre.getValue() + d);
			} else {
				lc.setExpiryDateDesc(ExpiryDatePre.getValue() + ExpiryDateTxt.getValue());
			}
		}
		lc.setPlaceOfExpiry((Place) PlaceOfExpiryValue.getValue());
		if (LCAmountValue != null && !LCAmountValue.isEmpty())
			lc.setLcAmount(new BigDecimal(LCAmountValue.getValue()));
		if (UsanceDaysValue != null && !UsanceDaysValue.isEmpty())
			lc.setUsanceDays(new Integer(UsanceDaysValue.getValue()));
		if (PositiveToleranceValue != null && !PositiveToleranceValue.isEmpty())
			lc.setPositiveTolerance(new BigDecimal(PositiveToleranceValue.getValue()));
		if (NegativeToleranceValue != null && !NegativeToleranceValue.isEmpty())
			lc.setNegativeTolerance(new BigDecimal(NegativeToleranceValue.getValue()));
		if (DocPresentationDaysValue != null && !DocPresentationDaysValue.isEmpty())
			lc.setDocPresentationDays(new Integer(DocPresentationDaysValue.getValue()));
		lc.setPresentation((String) PresentationValue.getValue());
		lc.setPresentationBasis((Item) PresentationBasisValue.getValue());
		lc.setPartialShipmentAllowed((String) PartialShipmentAllowedValue.getValue());
		lc.setTranshipmentAllowed((String) TranshipmentAllowedValue.getValue());
		lc.setLcAmountCalculation(LCAmountCalculationValue.getValue());

		if (!AnnualInterestRateValue.getValue().isEmpty())
			lc.setAnnualInterestRate(new BigDecimal(AnnualInterestRateValue.getValue().replace(",", "")));
		lc.setLcReference(LCReferenceValue.getValue());
		lc.setLcShortDesc(LCDescValue.getValue());
		lc.setLatestShipmentDate(LatestShipmentDateValue.getValue());
		lc.setAvailableByBank((Item) availableByBankValue.getValue());
		lc.setComments(CommentsValue.getValue());

		lc = lcService.save(lc);

		List<LcResourceMapping> LcOldResourceMappingList = lcResourceService.findByLetterofcredit(lc);

		for (LcResourceMapping lcresource : LcOldResourceMappingList) {
			if (!LcResourceMappingList.contains(lcresource)) {
				lcResourceService.delete(lcresource);
			}
		}

		for (LcResourceMapping lcresource : LcResourceMappingList) {
			lcresource.setLetterofcredit(lc);
			lcResourceService.save(lcresource);

			if (contract == null && lcresource.getResource() != null && lcresource.getResource().getContract() != null)
				contract = lcresource.getResource().getContract();
		}

		ContractShipmentEvent contractShipmentEvent = contractShipmentEventService.findByContractAndEventName(contract,
				"Contract Create");

		// 上传的文件设置event_link_id的值
		for (ContractEventFile contractEventFile : contractEventFileList) {
			contractEventFile.setContractShipmentEvent(contractShipmentEvent);
			contractEventFile.setEventLinkId(lc.getId());
			contractEventFileService.save(contractEventFile);
		}
	}

	private Table buildTable() {
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");
		LcResourceMappingContainer = new BeanItemContainer<LcResourceMapping>(LcResourceMapping.class);
		table.setContainerDataSource(LcResourceMappingContainer);

		table.setColumnHeader("resourceRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("quantity", StringConstants.Total_Quantity);
		table.setColumnHeader("allquantity", StringConstants.QUANTITY);
		table.setColumnHeader("price", StringConstants.Provisional_Price);
		table.setColumnHeader("ppCalculation", StringConstants.Provisional_Price_Remark);
		table.setColumnHeader("priceUint", StringConstants.Uint_Settlement);
		table.setColumnHeader("calculationTotal", StringConstants.Total_Amount);

		DecimalFormat df = new DecimalFormat("###,###,####,##0.00###");
		table.addGeneratedColumn("resourceRef", new ColumnGenerator() { // or
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				Button btn = new Button(elementData.getResource().getResourceRef());
				btn.addStyleName("link erp-txt-blue");
				btn.addClickListener((e) -> {
					BrowContractDetailWindow window = context.getBean(BrowContractDetailWindow.class);
					window.initBrowseData(elementData.getResource().getContract());
					UI.getCurrent().addWindow(window);
				});
				return btn;
			}
		});

		table.addGeneratedColumn("quantity", new ColumnGenerator() { // or
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				if (elementData.getResource() != null && elementData.getResource().getQuantity() != null)
					return new Label(df.format(elementData.getResource().getQuantity()));

				return new Label("0.00");
			}
		});

		table.addGeneratedColumn("allquantity", new ColumnGenerator() { // or
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;

				StringBuffer sb = new StringBuffer();
				if (elementData.getQunatity() != null)
					sb.append(df.format(elementData.getQunatity()));
				else
					sb.append("0.00");

				if (elementData.getPositiveTolerance() != null)
					sb.append(" ").append("+")
							.append(NumberUtils.bigDecimalToString(elementData.getPositiveTolerance())).append("%");
				if (elementData.getNegativeTolerance() != null)
					sb.append(elementData.getPositiveTolerance() == null ? " " : "/").append("-")
							.append(NumberUtils.bigDecimalToString(elementData.getNegativeTolerance())).append("%");

				return new Label(sb.toString());

			}
		});

		table.addGeneratedColumn("price", new ColumnGenerator() { // or instead
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				if (elementData.getProvisionalPrice() != null)
					return new Label(df.format(elementData.getProvisionalPrice()));

				return new Label("0.00");
			}
		});

		table.addGeneratedColumn("ppCalculation", new ColumnGenerator() { // or
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				return new Label(elementData.getProvisionalPriceCalculation());

			}
		});

		table.addGeneratedColumn("priceUint", new ColumnGenerator() { // or
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;

				if (elementData.getResource() == null) {
					return new Label();
				} else {
					String uintSettlement = "WMT";
					if (elementData.getResource().getPriceUint() != null
							&& elementData.getResource().getPriceUint().getName().startsWith("DMT")) {
						uintSettlement = "DMT";
					}

					return new Label(uintSettlement);
				}
			}
		});

		table.addGeneratedColumn("calculationTotal", new ColumnGenerator() { // or
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				if (elementData.getAmount() != null)
					return new Label(df.format(elementData.getAmount()));

				return new Label("0.00");
			}
		});

		table.setVisibleColumns("resourceRef", "quantity", "allquantity", "price", "ppCalculation", "priceUint",
				"calculationTotal");
		table.setPageLength(table.getItemIds().size());

		return table;
	}

	public void refreshEditData() {
		LcResourceMappingContainer.removeAllItems();
		LcResourceMappingContainer.addAll(LcResourceMappingList);

		table.setPageLength(table.getItemIds().size());
		BigDecimal totalAmount = new BigDecimal("0");
		// 创建Calendar对象
		Calendar calendar = Calendar.getInstance();
		Date first = null;
		if (!ObjectUtils.isEmpty(LcResourceMappingList)) {
			for (LcResourceMapping lcresource : LcResourceMappingList) {
				BigDecimal amount = new BigDecimal(0);
				if (lcresource.getAmount() != null)
					amount = lcresource.getAmount();

				totalAmount = totalAmount.add(amount);

				if (first == null) {
					if (lcresource.getResource() != null)
						first = lcresource.getResource().getLatestShipmentDate();

					if (first != null)
						calendar.setTime(first);
				}

				if (first != null && lcresource.getResource() != null
						&& lcresource.getResource().getLatestShipmentDate() != null)
					// 将最早的日期赋值给LatestShipmentDateValue
					if (calendar.getTime().compareTo(lcresource.getResource().getLatestShipmentDate()) > 0) {
						first = lcresource.getResource().getLatestShipmentDate();
					}
			}
		}

		if (LatestShipmentDateValue.getValue() == null)
			LatestShipmentDateValue.setValue(first);

		String sMoney = totalAmount.toString();
		LCAmountValue.setValue(sMoney);
	}

	// 初始化数据
	public void initDate(Contract contract) {
		this.contract = contract;

		save.setVisible(true);
		submit.setVisible(true);
		resubmit.setVisible(false);
		cancel.setVisible(true);
		saveApproved.setVisible(false);
		// Buyer=>Import,Seller=>Export
		if (contract != null) {
			if (contract.getRoleId().getId() == ItemConstants.ITEM_BUYER) {
				ImportedValue.setValue("Import");
			} else if (contract.getRoleId().getId() == ItemConstants.ITEM_ROLE_SELLER) {
				ImportedValue.setValue("Export");
			}
		}

	}

	public void initEditLCData(Letterofcredit lc, Contract contract) {
		this.lc = lc;
		this.contract = contract;

		ImportedValue.setValue(lc.getImported());
		RequestDateValue.setValue(lc.getRequestDate());
		StatusValue.setValue(lc.getStatus().getName());
		SightUsanceValue.setValue(lc.getSightUsance());
		LCTypeValue.setValue(lc.getLcType());
		ApplicationRuleValue.setValue(lc.getApplicationRule());
		SettlementTimesValue.setValue(lc.getSettlementTimes());
		ApplicantValue.setValue(lc.getApplicant());
		if(contract!=null)
			BeneficiaryValue.setValue(lc.getCounterparty());
		ReImbursementValue.setValue(lc.getReImbursement());
		IssuingBankValue.setValue(lc.getIssueBank());
		AdvisingBankValue.setValue(lc.getAdvisingBank());
		NegotiatingBankValue.setValue(lc.getNegotiatingBank());
		// AvailableByValue.setValue(lc.getAvailableBy());
		LCDateValue.setValue(lc.getLcDate());
		// ExpiryDateValue.setValue(lc.getExpiryDate());
		String expiryDateDesc = lc.getExpiryDateDesc();
		if (!StringUtils.isTrimEmpty(expiryDateDesc)) {
			if (expiryDateDesc.startsWith("DD")) {
				ExpiryDatePre.select("DD");

				String str = expiryDateDesc.substring(2, expiryDateDesc.length());
				Date date = null;
				DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
				try {
					if (!StringUtils.isTrimEmpty(str))
						date = df.parse(str);
				} catch (java.text.ParseException e) {
					e.printStackTrace();
				}

				ExpiryDateDte.setValue(date);
				ExpiryDateDte.setVisible(true);
				ExpiryDateDte.setRequired(true);

				ExpiryDateTxt.setVisible(false);
				ExpiryDateTxt.setRequired(false);

			} else {
				if (expiryDateDesc.startsWith("BLD")) {
					ExpiryDatePre.select("BLD");
				} else if (expiryDateDesc.startsWith("LCD")) {
					ExpiryDatePre.select("LCD");
				}

				ExpiryDateDte.setVisible(false);
				ExpiryDateDte.setRequired(false);

				ExpiryDateTxt.setValue(expiryDateDesc.substring(3, expiryDateDesc.length()));
				ExpiryDateTxt.setVisible(true);
				ExpiryDateTxt.setRequired(true);
			}
		}

		PlaceOfExpiryValue.setValue(lc.getPlaceOfExpiry());

		if (lc.getLcAmount() != null) {
			LCAmountValue.setValue(NumberUtils.numberToString(lc.getLcAmount()));
		}
		if (lc.getUsanceDays() != null)
			UsanceDaysValue.setValue(lc.getUsanceDays().toString());
		if (lc.getPositiveTolerance() != null)
			PositiveToleranceValue.setValue(NumberUtils.bigDecimalToString(lc.getPositiveTolerance()));
		if (lc.getNegativeTolerance() != null)
			NegativeToleranceValue.setValue(NumberUtils.bigDecimalToString(lc.getNegativeTolerance()));
		if (lc.getDocPresentationDays() != null)
			DocPresentationDaysValue.setValue(lc.getDocPresentationDays().toString());
		PresentationValue.setValue(lc.getPresentation());
		PresentationBasisValue.setValue(lc.getPresentationBasis());
		PartialShipmentAllowedValue.setValue(lc.getPartialShipmentAllowed());
		TranshipmentAllowedValue.setValue(lc.getTranshipmentAllowed());
		LCAmountCalculationValue.setValue(lc.getLcAmountCalculation());
		AnnualInterestRateValue.setValue(NumberUtils.bigDecimalToString(lc.getAnnualInterestRate()));
		LCReferenceValue.setValue(lc.getLcReference());
		LCDescValue.setValue(lc.getLcShortDesc());
		LatestShipmentDateValue.setValue(lc.getLatestShipmentDate());
		availableByBankValue.setValue(lc.getAvailableByBank());
		CommentsValue.setValue(lc.getComments());

		LcResourceMappingList = lcResourceService.findByLetterofcredit(lc);
		
		for (LcResourceMapping lcresource : LcResourceMappingList) {
			lcresource.setLetterofcredit(lc);
			lcResourceService.save(lcresource);

			if (this.contract == null && lcresource.getResource() != null && lcresource.getResource().getContract() != null)
				contract = lcresource.getResource().getContract();
		}

		LcResourceMappingContainer.removeAllItems();
		LcResourceMappingContainer.addAll(LcResourceMappingList);

		table.setPageLength(table.getItemIds().size());

		List<ContractEventFile> contractEventFileListt = contractEventFileService
				.findByEventLinkTypeAndEventLinkId("LC", lc.getId());

		contractEventFileList.clear();
		for (ContractEventFile contractEventFile : contractEventFileListt) {
			contractEventFileList.add(contractEventFile);
		}

		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileListt);
		
		//Get LC Due Date From Contract to Display
		String paymentDueDatevalue = "";
		String txt = "";
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		List<LcResourceMapping> lcResourceMappingList = lcResourceService.findByLetterofcredit(lc);
		Contractresource contractresource = new Contractresource() ;
		if(lcResourceMappingList.size()>0){
			LcResourceMapping lcresource = lcResourceMappingList.get(0);
			contractresource = lcresource.getResource();
			contract = contractresource.getContract();
			paymentDueDatevalue = contract.getPaymentDueDate();
		}
		
		if (paymentDueDatevalue == null || paymentDueDatevalue.equals(""))
			txt = "Unfilled";
		else {
			String preName = paymentDueDatevalue.substring(0, 2);
			String lastName = paymentDueDatevalue.substring(2, paymentDueDatevalue.length()).trim();

			if (preName.startsWith("LD")) {
				// after B/L Issue，取最早提单事件日期后几天

				if (!lastName.equals("")) {
					Integer lastDay = 0;
					try {
						lastDay = Integer.valueOf(lastName);
					} catch (NumberFormatException e) {
						e.printStackTrace();
					}
					if (lastDay >= 0) {
						Item eventType = new Item(ItemConstants.ITEM_LOADING_QUANTITY);
						List<ContractShipmentEvent> events = contractShipmentEventService
								.findByContractAndEventIdOrderByEventTime(contract, eventType);
						if (events.size() != 0) {
							ContractShipmentEvent event = events.get(0);
							Calendar lastTime = Calendar.getInstance();
							lastTime.setTime(event.getEventTime());
							lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
							txt = sdf.format(lastTime.getTime());
						}
					}
				} else {
					Item eventType = new Item(ItemConstants.ITEM_LOADING_QUANTITY);
					List<ContractShipmentEvent> events = contractShipmentEventService
							.findByContractAndEventIdOrderByEventTime(contract, eventType);
					if (events.size() != 0) {
						ContractShipmentEvent event = events.get(0);
						Calendar lastTime = Calendar.getInstance();
						lastTime.setTime(event.getEventTime());
						lastTime.add(Calendar.DAY_OF_YEAR, 0);
						txt = sdf.format(lastTime.getTime());
					}
				}
			} else if (preName.startsWith("CD") && contract.getContractDate()!=null) {
				// after Contract，取合同签订日期后几天
				if (!lastName.equals("")) {
					Integer lastDay = 0;
					try {
						lastDay = Integer.valueOf(lastName);
					} catch (NumberFormatException e) {
						e.printStackTrace();
					}
					if (lastDay >= 0) {
						Calendar lastTime = Calendar.getInstance();
						lastTime.setTime(contract.getContractDate());
						lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
						txt = sdf.format(lastTime.getTime());
					}
				} else {
					Calendar lastTime = Calendar.getInstance();
					lastTime.setTime(contract.getContractDate());
					lastTime.add(Calendar.DAY_OF_YEAR, 0);
					txt = sdf.format(lastTime.getTime());
				}
			} else if (preName.startsWith("CS") && contract.getSignedDate()!=null) {
				// after Contract，取合同签订日期后几天
				if (!lastName.equals("")) {
					Integer lastDay = 0;
					try {
						lastDay = Integer.valueOf(lastName);
					} catch (NumberFormatException e) {
						e.printStackTrace();
					}
					if (lastDay >= 0) {
						Calendar lastTime = Calendar.getInstance();
						lastTime.setTime(contract.getSignedDate());
						lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
						txt = sdf.format(lastTime.getTime());
					}
				} else {
					Calendar lastTime = Calendar.getInstance();
					lastTime.setTime(contract.getSignedDate());
					lastTime.add(Calendar.DAY_OF_YEAR, 0);
					txt = sdf.format(lastTime.getTime());
				}
			}else if (preName.startsWith("DD")) {
				// Determine the date，取准确日期
				txt = lastName;

			} else if (preName.startsWith("VN")) {
				// after B/L Issue，取最早提单事件日期后几天
				Integer lastDay = 0;
				lastDay = Integer.valueOf(lastName);
				if (lastDay >= 0) {
					Item eventType = new Item(ItemConstants.ITEM_VESSEL_NOMINATION);
					List<ContractShipmentEvent> events = contractShipmentEventService
							.findByContractAndEventIdOrderByEventTime(contract, eventType);
					if (events.size() != 0) {
						ContractShipmentEvent event = events.get(0);
						Calendar lastTime = Calendar.getInstance();
						lastTime.setTime(event.getEventTime());
						lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
						txt = sdf.format(lastTime.getTime());
					}
				}
			} else if (preName.startsWith("BD")) {
				// days before Laycan Start
				Integer lastDay = 0;
				if (!lastName.equals("")) {
					try {
						lastDay = Integer.valueOf(lastName);
					} catch (NumberFormatException e) {
						e.printStackTrace();
					}
					if (lastDay >= 0 && contractresource.getLaycanStartDate()!=null) {
						Calendar date = Calendar.getInstance();
						date.setTime(contractresource.getLaycanStartDate());
						date.set(Calendar.DATE, date.get(Calendar.DATE) - lastDay);
						txt = sdf.format(date.getTime());
					}
				} else  if(contractresource.getLaycanEndDate()!=null){
					Calendar date = Calendar.getInstance();
					date.setTime(contractresource.getLaycanEndDate());
					date.set(Calendar.DATE, date.get(Calendar.DATE) - 0);
					txt = sdf.format(date.getTime());
				}
			} else if (preName.startsWith("SD")) {
				// after Vessel Pass SG，取经过新加坡的船移动事件后几天
				if (!lastName.equals("")) {
					Integer lastDay = 0;
					try {
						lastDay = Integer.valueOf(lastName);
					} catch (NumberFormatException e) {
						e.printStackTrace();
					}
					if (lastDay >= 0) {
						Item vesselMovementType = new Item(ItemConstants.ITEM_SINGAPORE_ETA);
						List<ContractShipmentEvent> events = contractShipmentEventService
								.findByContractAndSubeventTypeOrderByEventTime(contract, vesselMovementType);
						if (events.size() != 0) {
							ContractShipmentEvent event = events.get(0);
							Calendar lastTime = Calendar.getInstance();
							lastTime.setTime(event.getEventTime());
							lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
							txt = sdf.format(lastTime.getTime());
						}
					}
				} else {
					Item vesselMovementType = new Item(ItemConstants.ITEM_SINGAPORE_ETA);
					List<ContractShipmentEvent> events = contractShipmentEventService
							.findByContractAndSubeventTypeOrderByEventTime(contract, vesselMovementType);
					if (events.size() != 0) {
						ContractShipmentEvent event = events.get(0);
						Calendar lastTime = Calendar.getInstance();
						lastTime.setTime(event.getEventTime());
						lastTime.add(Calendar.DAY_OF_YEAR, 0);
						txt = sdf.format(lastTime.getTime());
					}
				}
			} else if (preName.startsWith("DC")) {
				// after Custom Declaration，取报关事件后几天
				if (!lastName.equals("")) {
					Integer lastDay = 0;
					try {
						lastDay = Integer.valueOf(lastName);
					} catch (NumberFormatException e) {
						e.printStackTrace();
					}
					if (lastDay >= 0) {
						Item eventType = new Item(ItemConstants.CUSTOM_DECLARATION);
						List<ContractShipmentEvent> events = contractShipmentEventService
								.findByContractAndEventIdOrderByEventTime(contract, eventType);
						if (events.size() != 0) {
							ContractShipmentEvent event = events.get(0);
							Calendar lastTime = Calendar.getInstance();
							lastTime.setTime(event.getEventTime());
							lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
							txt = sdf.format(lastTime.getTime());
						}
					}
				} else {

					Item eventType = new Item(ItemConstants.CUSTOM_DECLARATION);
					List<ContractShipmentEvent> events = contractShipmentEventService
							.findByContractAndEventIdOrderByEventTime(contract, eventType);
					if (events.size() != 0) {
						ContractShipmentEvent event = events.get(0);
						Calendar lastTime = Calendar.getInstance();
						lastTime.setTime(event.getEventTime());
						lastTime.add(Calendar.DAY_OF_YEAR, 0);
						txt = sdf.format(lastTime.getTime());
					}

				}
			}
		}
		lcDueDateLabel.setValue(txt);

		// init lcBank
		updateLcBankValue();

		if (lc.getStatus().getId() == ItemConstants.ITEM_LC_DRAFT
				|| lc.getStatus().getId() == ItemConstants.ITEM_Bank_Rejected) {
			save.setVisible(true);
			submit.setVisible(true);
			resubmit.setVisible(false);
			cancel.setVisible(true);
			saveApproved.setVisible(false);
		} else if (lc.getStatus().getId() == ItemConstants.ITEM_LC_Rejected) {
			save.setVisible(false);
			submit.setVisible(false);
			resubmit.setVisible(true);
			cancel.setVisible(true);
			saveApproved.setVisible(false);
		} else if (lc.getStatus().getId() == ItemConstants.ITEM_LC_Approved) {
			save.setVisible(false);
			submit.setVisible(false);
			resubmit.setVisible(false);
			cancel.setVisible(false);
			saveApproved.setVisible(true);
		} else {
			save.setVisible(false);
			submit.setVisible(false);
			resubmit.setVisible(false);
			cancel.setVisible(false);
			saveApproved.setVisible(false);
		}

	}

	// 提交后关闭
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
		LcResourceMapping lcResourceMapping = null;
		if (lcResourceMappingList.size() > 0) {
			lcResourceMapping = lcResourceMappingList.get(0);
			if (lcResourceMapping.getResource().getContract().getCounterpartyId() != null) {
				BeneficiaryValue.setValue(lcResourceMapping.getResource().getContract().getCounterpartyId());
			}
		}

		updateLcBankValue();
	}

	/**
	 * 根据资源显示LC的银行
	 */
	private void updateLcBankValue() {
		StringBuffer lcBankValueStringBuffer = new StringBuffer();

		for (LcResourceMapping lcResourceMapping : LcResourceMappingList) {

			// 如果是进口资源，需要显示出口资源LC的Advance Bannk,出口显示进口的的Issue Bank如果没有开证，就看有没有Confirm LC
			// Bank的事件，如果有就显示事件中的银行名。如果有多个就一起显示、
			Contractresource resource = lcResourceMapping.getResource();

			List<Company> banks = new ArrayList<>();
			if (resource.getContract().getRoleId().equals(ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getItem())) {
				// 获取进口资源对应的出口资源
				List<Contractresource> exportResources = contractresourceService.findByCounterpartyResource(resource);
				for (Contractresource exportResource : exportResources) {
					List<Letterofcredit> lcs = lcResourceService.findLCByResource(exportResource);
					for (Letterofcredit lc : lcs) {
						if (lc.getAdvisingBank() != null)
							banks.add(lc.getAdvisingBank());
					}

					if (banks.size() == 0) {
						List<ContractShipmentEvent> confirmLcBanks = contractShipmentEventService
								.findByContractresourceAndEventId(exportResource,
										ItemEnum.getInstance().CONTRACT_EVENT_CONFIRM_LC_BANK.getItem());
						
						for (ContractShipmentEvent confirmLcBank : confirmLcBanks) {
							banks.add(confirmLcBank.getConfirmLcBank());
						}
					}
				}

			} else {
				if (resource.getCounterpartyResource() == null)
					continue;
				List<Letterofcredit> lcs = lcResourceService.findLCByResource(resource.getCounterpartyResource());
				for (Letterofcredit lc : lcs) {
					if (lc.getIssueBank() != null)
						banks.add(lc.getIssueBank());
				}

				if (banks.size() == 0) {
					List<ContractShipmentEvent> confirmLcBanks = contractShipmentEventService
							.findByContractresourceAndEventId(resource.getCounterpartyResource(),
									ItemEnum.getInstance().CONTRACT_EVENT_CONFIRM_LC_BANK.getItem());
					for (ContractShipmentEvent confirmLcBank : confirmLcBanks) {
						banks.add(confirmLcBank.getConfirmLcBank());
					}
				}
			}

			// 将当前资源的相关银行拼接起来
			for (Company bank : banks) {
				lcBankValueStringBuffer.append(bank.getCompanyCode()).append("/");
			}

		}

		// 去掉末尾分隔符
		if (lcBankValueStringBuffer.length() > 0)
			lcBankValueStringBuffer = lcBankValueStringBuffer.replace(lcBankValueStringBuffer.length() - 1,
					lcBankValueStringBuffer.length(), "");
		lcBankValue.setValue(lcBankValueStringBuffer.toString());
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

	// 判断必输项
	public boolean judgment() {
		if (ImportedValue.getValue() == null || ImportedValue.getValue().equals("")) {
			NotificationUtil.error("Import/Export can not be null!");
			return false;
		}
		if (SettlementTimesValue.getValue() == null || SettlementTimesValue.getValue().equals("")) {
			NotificationUtil.error("Settlement Times can not be null!");
			return false;
		}
		if (ApplicantValue.getValue() == null || ApplicantValue.getValue().equals("")) {
			NotificationUtil.error("Applicant can not be null!");
			return false;
		}
		if (BeneficiaryValue.getValue() == null || BeneficiaryValue.getValue().equals("")) {
			NotificationUtil.error("Beneficiary can not be null!");
			return false;
		}
		if (AdvisingBankValue.getValue() == null || AdvisingBankValue.getValue().equals("")) {
			NotificationUtil.error("Advising Bank can not be null!");
			return false;
		}
		if (ExpiryDatePre.getValue() == null) {
			NotificationUtil.error("Date of Expiry can not be null.");
			return false;
		} else {
			if (ExpiryDatePre.getValue().equals("DD")) {
				if (ExpiryDateDte.getValue() == null) {
					NotificationUtil.error("Date of Expiry : Date can not be null.");
					return false;
				}
			} else {
				if (StringUtils.isEmpty(ExpiryDateTxt.getValue())) {
					NotificationUtil.error("Date of Expiry : Days can not be null.");
					return false;
				}
			}
		}
		if (PlaceOfExpiryValue.getValue() == null || PlaceOfExpiryValue.getValue().equals("")) {
			NotificationUtil.error("Place of expiry can not be null!");
			return false;
		}
		if (PositiveToleranceValue.getValue().equals("")) {
			NotificationUtil.error("PositiveTolerance of LCAmount can not be null!");
			return false;
		}
		if (NegativeToleranceValue.getValue().equals("")) {
			NotificationUtil.error("NegativeToleranceValue of LCAmount can not be null!");
			return false;
		}
		if (LCCurrencyValue.getValue() == null || LCCurrencyValue.getValue().equals("")) {
			NotificationUtil.error("L/C Currency can not be null!");
			return false;
		}
		if (LatestShipmentDateValue.getValue() == null) {
			NotificationUtil.error("Latest Shipment Date can not be null!");
			return false;
		}
		if (LcResourceMappingList.size() < 1) {
			NotificationUtil.error("Please select a resource at least");
			return false;
		}
		return true;

	}

	// 附件布局
	private VerticalLayout buildFile() {
		VerticalLayout filelayout = new VerticalLayout();
		Label attachLabel = new Label(StringConstants.Attachment_upload);
		receiver = new FtpFileReceiver();
		upload = new Upload(null, receiver);
		upload.addStyleName("erp-primary");

		fileTable = new Table();
		fileTable.addStyleName("erp-table erp-table-striped");
		fileTable.setWidth("100%");

		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		fileTable.setContainerDataSource(contractEventFileContainer);
		fileTable.setColumnHeader("fileName", StringConstants.FILE_NAME);
		fileTable.setColumnHeader("attachmentType", StringConstants.Attachment_Type);
		fileTable.setColumnHeader("upLoadUser", StringConstants.UpLoad_User);
		fileTable.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);
		fileTable.setColumnHeader("action", StringConstants.ACTION);

		// 附件类型
		fileTable.addGeneratedColumn("attachmentType", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;

				return new Label(contractEventFile.getAttachmentType().getName());

			}
		});
		fileTable.addGeneratedColumn("upLoadUser", new ColumnGenerator() {
			@Override
			public Object generateCell(Table source, Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				if (contractEventFile.getUpLoadUser() == null)
					return null;
				else
					return new Label(contractEventFile.getUpLoadUser().getUserid());
			}
		});

		fileTable.addGeneratedColumn("action", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				ContractEventFile contractEventFile = (ContractEventFile) itemId;
				HorizontalLayout operationLayout = new HorizontalLayout();
				// Download Button
				Button downloadButton = new Button(FontAwesome.DOWNLOAD);
				String oldname = contractEventFile.getFileName();
				String newName = contractEventFile.getFileLocation();
				StreamSource streamSource = new StreamSource() {

					@Override
					public InputStream getStream() {
						ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
						try {
							ftpService.retrieveFile("EventFile", newName, outputStream);
							return new ByteArrayInputStream(outputStream.toByteArray());
						} catch (Exception e) {
							NotificationUtil.error(e.getMessage());
							return null;
						}
					}
				};
				FileDownloader fileDownloader = new FileDownloader(new StreamResource(streamSource, oldname));
				fileDownloader.extend(downloadButton);

				// Delete Button
				ConfirmButton deleteBtn = new ConfirmButton(FontAwesome.TRASH_O, StringConstants.CONFIRM_DELETE);
				deleteBtn.addClickListener(e -> {
					if(contract.getRoleId()!=null&&contract.getRoleId().getId().intValue()==ItemConstants.ITEM_ROLE_SELLER) {
						NotificationUtil.error("ELC Cannot Delete File");
						return;
					}else {
						deleteFile(contractEventFile);
					}
				});
				
				if(contract.getRoleId()!=null&&contract.getRoleId().getId().intValue()==ItemConstants.ITEM_ROLE_BUYER) {
					operationLayout.addComponents(downloadButton, deleteBtn);
				}
				
				if (contractEventFile.getFileName().endsWith(".eml")) {
					Button filePreviewBtn = new Button(FontAwesome.SEARCH);
					operationLayout.addComponent(filePreviewBtn);
					filePreviewBtn.addClickListener((e) -> {
						UI.getCurrent().addWindow(context.getBean(FilePreviewWindow.class, contractEventFile));
					});
				}
				return operationLayout;
			}
		});
		fileTable.setPageLength(5);
		fileTable.setVisibleColumns("fileName", "attachmentType", "upLoadUser", "uploadTime", "action");

		filelayout.addComponents(attachLabel, upload, fileTable);
		// 附件类型
		Item typeItem = itemService.findById(ItemConstants.ITEM_LC_SWIFT);

		// 点击上传
		upload.addSucceededListener(new SucceededListener() {
			@Override
			public void uploadSucceeded(SucceededEvent event) {

				// create object
				ContractEventFile contractEventFile = new ContractEventFile();
				contractEventFile.setFileName(receiver.getOldName());
				contractEventFile.setFileLocation(receiver.getNewName());
				contractEventFile.setUploadTime(new Date());
				contractEventFile.setEventLinkType("LC");
				contractEventFile.setUpLoadUser(getCurrentUser());
				contractEventFile.setAttachmentType(typeItem);
				if (!contractEventFile.getFileName().equals("") && contractEventFile.getFileName() != null) {

					try {
						ftpService.storeFile("EventFile", receiver.getNewName(),
								new ByteArrayInputStream(receiver.getFos().toByteArray()));
						contractEventFileList.add(contractEventFile);
						contractEventFileContainer.removeAllItems();
						contractEventFileContainer.addAll(contractEventFileList);
					} catch (Exception e) {
						NotificationUtil.error(e.getMessage());
						return;
					}
					
				} else {
					NotificationUtil.error("Please select the correct file upload ");
				}
			}
		});
		return filelayout;

	}

	private void deleteFile(ContractEventFile contractEventFile) {
		try {
			ftpService.deleteFile("EventFile", contractEventFile.getFileLocation());
		} catch (Exception e) {
			NotificationUtil.error(e.getMessage());
			return;
		}
		if (contractEventFile.getId() != null) {

			contractEventFileService.delete(contractEventFile);
		}
		contractEventFileList.remove(contractEventFile);
		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileList);
		table.setPageLength(table.getItemIds().size());

	}
}
