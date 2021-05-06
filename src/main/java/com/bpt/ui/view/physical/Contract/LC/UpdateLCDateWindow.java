package com.bpt.ui.view.physical.Contract.LC;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Vector;

import org.activiti.engine.TaskService;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.LcResourceHistMapping;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.LetterofcreditHist;
import com.bpt.entity.User;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.FtpService;
import com.bpt.service.ItemGroupService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceService;
import com.bpt.service.LCService;
import com.bpt.service.LetterofcreditHistoryService;
import com.bpt.ui.component.ConfirmButton;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.company.create.AfterInsertCompany;
import com.bpt.ui.view.company.create.CreateCompanyWindowImpl;
import com.bpt.ui.view.physical.Contract.BrowContractDetailWindow;
import com.bpt.util.EnumUtil;
import com.bpt.util.FormatUtil;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.ItemGroupConst;
import com.constant.LCStatus;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.StringLengthValidator;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinSession;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.DateField;
import com.vaadin.ui.GridLayout;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.Upload.SucceededEvent;
import com.vaadin.v7.ui.Upload.SucceededListener;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.Upload;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class UpdateLCDateWindow extends Window {

	private Label ImportedLabel;
	private Label RequestDateLabel;
	private Label StatusLabel;
	private Label SightUsanceLabel;
	private Label ApplicationRuleLabel;
	private Label ApplicantLabel;
	private Label BeneficiaryLabel;
	private Label ReImbursementLabel;
	private ErpComboBox AdvisingBankValue;
	private Label NegotiatingBankLabel;
	// private Label AvailableByLabel;
	private Label ExpiryDateLabel;
	private Label PlaceOfExpiryLabel;
	private Label lcDueDateLabel;
	private Label LCAmountLabel;
	private Label LCAmountCalculationLabel;
	private Label LCCurrencyLabel;
	private Label UsanceDaysLabel;
	private Label AnnualInterestRateLabel;
	private Label PositiveToleranceLabel;
	private Label NegativeToleranceLabel;
	private Label DocPresentationDaysLabel;
	private Label PresentationLabel;
	private Label PresentationBasisLabel;
	private Label PartialShipmentAllowedLabel;
	private Label TranshipmentAllowedLabel;
	private Label LatestShipmentDateLabel;
	private Label LatestOpenDateLabel;


	private Button submit;

	private TextField settlingAmt;

	private ItemService itemService;
	private ItemGroupService itemGroupService;

	private CompanyService companyService;

	private LCService lcService;
	private LetterofcreditHistoryService lcHistService;

	private LCResourceService lcResourceService;

	private Table table;

	private Letterofcredit lc;

	private BeanItemContainer<LcResourceMapping> LcResourceMappingContainer;

	private List<LcResourceMapping> LcResourceMappingList;

	private TaskService taskService;
	private EnumUtil eu;

	private ApplicationContext context;

	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	private Upload upload;
	private ContractEventFileService contractEventFileService;
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private Table fileTable;
	private ContractShipmentEventService contractShipmentEventService;
	private ContractShipmentEvent contractShipmentEvent;
	/* LC TYPE CONTAINER */
	private BeanItemContainer<Item> LCTypeValueContainer;
	private FtpService ftpService;

	public UpdateLCDateWindow(@Autowired ApplicationContext context) {
		super(); // Set window caption
		center();
		this.context = context;
		ftpService = context.getBean(FtpService.class);
		itemService = context.getBean(ItemService.class);
		itemGroupService = context.getBean(ItemGroupService.class);
		companyService = context.getBean(CompanyService.class);

		lcService = context.getBean(LCService.class);

		lcResourceService = context.getBean(LCResourceService.class);

		LcResourceMappingList = new Vector<LcResourceMapping>();

		taskService = context.getBean(TaskService.class);

		contractShipmentEventService = context.getBean(ContractShipmentEventService.class);

		contractEventFileService = context.getBean(ContractEventFileService.class);

		lcHistService = context.getBean(LetterofcreditHistoryService.class);

		eu = context.getBean(EnumUtil.class);
		// Panel panel = new Panel();
		// panel.setContent(mainLayout);
		// setContent(panel);
		setCaption(StringConstants.EDIT);
		setModal(true);
		setHeight("700");

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName("erp-p-15  erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		// mainLayout.setMargin(true);
		setContent(mainLayout);

		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 11);
		gridLayout.addStyleName("erp-form-view");
		mainLayout.addComponents(gridLayout);
		// gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		Label Imported = new Label(StringConstants.Import_Export);
		Imported.addStyleName("erp-control-label");
		ImportedLabel = new Label();
		ImportedLabel.addStyleName("erp-form-control");

		Label RequestDate = new Label(StringConstants.Request_Date);
		RequestDate.addStyleName("erp-control-label");
		RequestDateLabel = new Label();
		RequestDateLabel.addStyleName("erp-form-control");

		Label Status = new Label(StringConstants.Lc_status);
		Status.addStyleName("erp-control-label");
		StatusLabel = new Label();
		StatusLabel.addStyleName("erp-form-control");

		Label SightUsance = new Label(StringConstants.Sight_Usance);
		SightUsance.addStyleName("erp-control-label");
		SightUsanceLabel = new Label();
		SightUsanceLabel.addStyleName("erp-form-control");

		Label ApplicationRule = new Label(StringConstants.Applicable_Rule);
		ApplicationRule.addStyleName("erp-control-label");
		ApplicationRuleLabel = new Label();
		ApplicationRuleLabel.addStyleName("erp-form-control");

		Label Applicant = new Label(StringConstants.Applicant);
		Applicant.addStyleName("erp-control-label");
		ApplicantLabel = new Label();
		ApplicantLabel.addStyleName("erp-form-control");

		Label Beneficiary = new Label(StringConstants.Beneficiary);
		Beneficiary.addStyleName("erp-control-label");
		BeneficiaryLabel = new Label();
		BeneficiaryLabel.addStyleName("erp-form-control");

		Label ReImbursement = new Label(StringConstants.TT_Reimbursement_Allowed);
		ReImbursement.addStyleName("erp-control-label");
		ReImbursementLabel = new Label();
		ReImbursementLabel.addStyleName("erp-form-control");

		Label AdvisingBank = new Label(StringConstants.Advising_Bank);
		AdvisingBank.addStyleName("erp-control-label");
		AdvisingBankValue = new ErpComboBox();
		AdvisingBankValue.addStyleName("erp-form-control");
		AdvisingBankValue.setRequired(true);
		List<Company> AdvisingBankValueList = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_BANK.getId());
		BeanItemContainer<Company> AdvisingBankValueContainer = new BeanItemContainer<Company>(Company.class);
		AdvisingBankValueContainer.addAll(AdvisingBankValueList);
		AdvisingBankValue.setContainerDataSource(AdvisingBankValueContainer);

		Label NegotiatingBank = new Label(StringConstants.Negotiating_Bank);
		NegotiatingBank.addStyleName("erp-control-label");
		NegotiatingBankLabel = new Label();
		NegotiatingBankLabel.addStyleName("erp-form-control");

		Label AvailableBy = new Label(StringConstants.Available_By);
		AvailableBy.addStyleName("erp-control-label");
		LatestOpenDateLabel = new Label();
		LatestOpenDateLabel.addStyleName("erp-form-control");

		Label ExpiryDate = new Label(StringConstants.Date_of_Expiry);
		ExpiryDate.addStyleName("erp-control-label");
		ExpiryDateLabel = new Label();
		ExpiryDateLabel.addStyleName("erp-form-control");

		Label PlaceOfExpiry = new Label(StringConstants.Place_of_Expiry);
		PlaceOfExpiry.addStyleName("erp-control-label");
		PlaceOfExpiryLabel = new Label();
		PlaceOfExpiryLabel.addStyleName("erp-form-control");
		
		Label lcDueDate = new Label(StringConstants.LC_DUE_DATE);
		lcDueDate.addStyleName("erp-control-label");
		lcDueDateLabel = new Label();
		lcDueDateLabel.addStyleName("erp-form-control");
		lcDueDateLabel.setContentMode(ContentMode.HTML);

		HorizontalLayout LCAmountLayout = new HorizontalLayout();

		Label LCAmount = new Label(StringConstants.LC_Amount);
		LCAmount.addStyleName("erp-control-label");
		LCAmountLabel = new Label();
		LCAmountLabel.addStyleName("erp-form-control");
		LCAmountLayout.addComponent(LCAmountLabel);

		Label plus = new Label(" +");
		plus.addStyleName("erp-form-control");
		LCAmountLayout.addComponent(plus);

		Label PositiveTolerance = new Label(StringConstants.APT);
		PositiveTolerance.addStyleName("erp-control-label");
		PositiveToleranceLabel = new Label();
		PositiveToleranceLabel.addStyleName("erp-form-control");
		LCAmountLayout.addComponent(PositiveToleranceLabel);

		Label symbol = new Label("%/-");
		symbol.addStyleName("erp-form-control");
		LCAmountLayout.addComponent(symbol);

		Label NegativeTolerance = new Label(StringConstants.ANT);
		NegativeTolerance.addStyleName("erp-control-label");
		NegativeToleranceLabel = new Label();
		NegativeToleranceLabel.addStyleName("erp-form-control");
		LCAmountLayout.addComponent(NegativeToleranceLabel);

		Label percent = new Label("%");
		percent.addStyleName("erp-form-control");
		LCAmountLayout.addComponent(percent);

		Label LCAmountCalculation = new Label(StringConstants.LC_Amount_Calculation);
		LCAmountCalculation.addStyleName("erp-control-label");
		LCAmountCalculationLabel = new Label();
		LCAmountCalculationLabel.addStyleName("erp-form-control");

		Label LCCurrency = new Label(StringConstants.LC_Currency);
		LCCurrency.addStyleName("erp-control-label");
		LCCurrencyLabel = new Label();
		LCCurrencyLabel.addStyleName("erp-form-control");

		Label UsanceDays = new Label(StringConstants.Usance_Days);
		UsanceDays.addStyleName("erp-control-label");
		UsanceDaysLabel = new Label();
		UsanceDaysLabel.addStyleName("erp-form-control");

		Label AnnualInterestRate = new Label(StringConstants.UIRPA);
		AnnualInterestRate.addStyleName("erp-control-label");
		AnnualInterestRateLabel = new Label();
		AnnualInterestRateLabel.addStyleName("erp-form-control");

		Label DocPresentationDays = new Label(StringConstants.Presentation);
		DocPresentationDays.addStyleName("erp-control-label");
		DocPresentationDaysLabel = new Label();
		DocPresentationDaysLabel.addStyleName("erp-form-control");

		Label Presentation = new Label(StringConstants.Presentation_Days);
		Presentation.addStyleName("erp-control-label");
		PresentationLabel = new Label();
		PresentationLabel.addStyleName("erp-form-control");

		Label PresentationBasis = new Label(StringConstants.Presentation_Basis);
		PresentationBasis.addStyleName("erp-control-label");
		PresentationBasisLabel = new Label();
		PresentationBasisLabel.addStyleName("erp-form-control");

		Label PartialShipmentAllowed = new Label(StringConstants.Partial_Shipment_Allowed);
		PartialShipmentAllowed.addStyleName("erp-control-label");
		PartialShipmentAllowedLabel = new Label();
		PartialShipmentAllowedLabel.addStyleName("erp-form-control");

		Label TranshipmentAllowed = new Label(StringConstants.Transhipment_Allowed);
		TranshipmentAllowed.addStyleName("erp-control-label");
		TranshipmentAllowedLabel = new Label();
		TranshipmentAllowedLabel.addStyleName("erp-form-control");

		Label LatestShipmentDate = new Label(StringConstants.Latest_Shipment_Date);
		LatestShipmentDate.addStyleName("erp-control-label");
		LatestShipmentDateLabel = new Label();
		LatestShipmentDateLabel.addStyleName("erp-form-control");

		gridLayout.addComponent(Imported, 0, 0);
		gridLayout.addComponent(ImportedLabel, 1, 0);
		gridLayout.addComponent(RequestDate, 2, 0);
		gridLayout.addComponent(RequestDateLabel, 3, 0);
		gridLayout.addComponent(Status, 4, 0);
		gridLayout.addComponent(StatusLabel, 5, 0);

		gridLayout.addComponent(SightUsance, 0, 1);
		gridLayout.addComponent(SightUsanceLabel, 1, 1);
		gridLayout.addComponent(ApplicationRule, 2, 1);
		gridLayout.addComponent(ApplicationRuleLabel, 3, 1, 5, 1);

		gridLayout.addComponent(Applicant, 0, 2);
		gridLayout.addComponent(ApplicantLabel, 1, 2);
		gridLayout.addComponent(Beneficiary, 2, 2);
		gridLayout.addComponent(BeneficiaryLabel, 3, 2);
		gridLayout.addComponent(ReImbursement, 4, 2);
		gridLayout.addComponent(ReImbursementLabel, 5, 2);

		gridLayout.addComponent(AdvisingBank, 0, 3);
		gridLayout.addComponent(AdvisingBankValue, 1, 3);
		gridLayout.addComponent(NegotiatingBank, 2, 3);
		gridLayout.addComponent(NegotiatingBankLabel, 3, 3);
		gridLayout.addComponent(AvailableBy, 4, 3);
		gridLayout.addComponent(LatestOpenDateLabel, 5, 3);

		gridLayout.addComponent(ExpiryDate, 0, 4);
		gridLayout.addComponent(ExpiryDateLabel, 1, 4);
		gridLayout.addComponent(PlaceOfExpiry, 2, 4);
		gridLayout.addComponent(PlaceOfExpiryLabel, 3, 4, 5, 4);

		gridLayout.addComponent(LCAmount, 0, 5);
		gridLayout.addComponent(LCAmountLayout, 1, 5);
		gridLayout.addComponent(lcDueDate, 2, 5);
		gridLayout.addComponent(lcDueDateLabel, 3, 5, 5, 5);

		gridLayout.addComponent(LCAmountCalculation, 0, 6);
		gridLayout.addComponent(LCAmountCalculationLabel, 1, 6);
		gridLayout.addComponent(LCCurrency, 2, 6);
		gridLayout.addComponent(LCCurrencyLabel, 3, 6, 5, 6);

		gridLayout.addComponent(UsanceDays, 0, 7);
		gridLayout.addComponent(UsanceDaysLabel, 1, 7);
		gridLayout.addComponent(AnnualInterestRate, 2, 7);
		gridLayout.addComponent(AnnualInterestRateLabel, 3, 7, 5, 7);

		gridLayout.addComponent(DocPresentationDays, 0, 8);
		gridLayout.addComponent(DocPresentationDaysLabel, 1, 8);
		gridLayout.addComponent(Presentation, 2, 8);
		gridLayout.addComponent(PresentationLabel, 3, 8);
		gridLayout.addComponent(PresentationBasis, 4, 8);
		gridLayout.addComponent(PresentationBasisLabel, 5, 8);

		gridLayout.addComponent(PartialShipmentAllowed, 0, 9);
		gridLayout.addComponent(PartialShipmentAllowedLabel, 1, 9);
		gridLayout.addComponent(TranshipmentAllowed, 2, 9);
		gridLayout.addComponent(TranshipmentAllowedLabel, 3, 9);
		gridLayout.addComponent(LatestShipmentDate, 4, 9);
		gridLayout.addComponent(LatestShipmentDateLabel, 5, 9);

		HorizontalLayout detailsLayout = new HorizontalLayout();
		mainLayout.addComponents(detailsLayout);

		Label detailLabel = new Label(StringConstants.LC_Resource_Detail);
		detailsLayout.addComponent(detailLabel);
		detailsLayout.setExpandRatio(detailLabel, 1.0f);
		detailsLayout.setComponentAlignment(detailLabel, Alignment.MIDDLE_LEFT);

		mainLayout.addComponent(buildTable());

		HorizontalLayout financeLayout = new HorizontalLayout();
		mainLayout.addComponents(financeLayout);

		Label financeLabel = new Label(StringConstants.Finance);
		financeLayout.addComponent(financeLabel);
		financeLayout.setExpandRatio(financeLabel, 1.0f);
		financeLayout.setComponentAlignment(financeLabel, Alignment.MIDDLE_LEFT);


		// 附件表格布局
		VerticalLayout tableLayout = buildFile();
		mainLayout.addComponents(tableLayout);

		// 提交
		HorizontalLayout ActionLayout = new HorizontalLayout();
		mainLayout.addComponent(ActionLayout);
		mainLayout.setComponentAlignment(ActionLayout, Alignment.MIDDLE_CENTER);

		submit = new Button(StringConstants.SAVE);
		submit.addStyleName("erp-btn erp-primary erp-mr-5");
		ActionLayout.addComponent(submit);
		ActionLayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);

		initEvent();
	}

	private void initEvent() {

		submit.addClickListener((e) -> {
			submit.setEnabled(false);

			lc.setUpdateBy(getCurrentUser());
			lc.setUpdateTime(new Date());
			lc.setAdvisingBank((Company)AdvisingBankValue.getValue());

			lc = lcService.save(lc);

			for (ContractEventFile contractEventFile : contractEventFileList) {

				contractEventFileService.save(contractEventFile);
			}
			commitAfter();
		});
	}

	private Table buildTable() {
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");
		LcResourceMappingContainer = new BeanItemContainer<LcResourceMapping>(LcResourceMapping.class);
		table.setContainerDataSource(LcResourceMappingContainer);

		table.setColumnHeader("contractRef", StringConstants.RESOURCE_REF);
		// table.setColumnHeader("resourceRef","Resource Ref");
		table.setColumnHeader("quantity", "Total Quantity");
		table.setColumnHeader("allquantity", "Quantity");
		table.setColumnHeader("price", "Provisional Price");
		table.setColumnHeader("ppCalculation", "Provisional Price Calculation");
		// table.setColumnHeader("totalamount","Total Amount");
		// table.setColumnHeader("latestShipmentDate","Latest Shipment Date");

		table.addGeneratedColumn("contractRef", new ColumnGenerator() { // or
																		// instead
																		// of
																		// "Action"
																		// you
																		// can
																		// add
																		// ""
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

		table.addGeneratedColumn("quantity", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				return new Label(FormatUtil.formatBigDecimal(elementData.getResource().getQuantity()));

			}
		});

		table.addGeneratedColumn("allquantity", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;

				StringBuffer sb = new StringBuffer();
				sb.append(FormatUtil.formatBigDecimal(elementData.getQunatity()));
				if (elementData.getPositiveTolerance() != null)
					sb.append(" ").append("+").append(FormatUtil.formatBigDecimal(elementData.getPositiveTolerance()))
							.append("%");
				if (elementData.getNegativeTolerance() != null)
					sb.append(elementData.getPositiveTolerance() == null ? " " : "/").append("-")
							.append(FormatUtil.formatBigDecimal(elementData.getNegativeTolerance())).append("%");

				return new Label(sb.toString());

			}
		});

		table.addGeneratedColumn("price", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				return new Label(FormatUtil.formatBigDecimal((elementData.getProvisionalPrice())));

			}
		});

		table.addGeneratedColumn("ppCalculation", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				return new Label(elementData.getProvisionalPriceCalculation());

			}
		});

		table.setVisibleColumns("contractRef", "quantity", "allquantity", "price", "ppCalculation");
		table.setPageLength(table.getItemIds().size());

		return table;
	}

	public void initEditLCData(Letterofcredit lc) {
		this.lc = lc;

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		DecimalFormat df = new DecimalFormat("#.00");

		ImportedLabel.setValue(lc.getImported());

		if (lc.getRequestDate() != null)
			RequestDateLabel.setValue(sdf.format(lc.getRequestDate()));
		StatusLabel.setValue(lc.getStatus().getName());
		SightUsanceLabel.setValue(lc.getSightUsance());
		if (lc.getApplicationRule() != null)
			ApplicationRuleLabel.setValue(lc.getApplicationRule().getName());
		if (lc.getApplicant() != null)
			ApplicantLabel.setValue(lc.getApplicant().getCompanyCode());
		if (lc.getCounterparty() != null)
			BeneficiaryLabel.setValue(lc.getCounterparty().getCompanyCode());
		ReImbursementLabel.setValue(lc.getReImbursement());
		if (lc.getAdvisingBank() != null)
			AdvisingBankValue.setValue(lc.getAdvisingBank());
		if (lc.getNegotiatingBank() != null)
			NegotiatingBankLabel.setValue(lc.getNegotiatingBank().getCompanyCode());
		if (lc.getLatestOpenDate() != null)
			LatestOpenDateLabel.setValue(sdf.format(lc.getLatestOpenDate()));
		if (!StringUtils.isTrimEmpty(lc.getExpiryDateDesc())) {
			if (lc.getExpiryDateDesc().startsWith("DD")) {
				String expiryDateName = lc.getExpiryDateDesc();
				expiryDateName = expiryDateName.substring(2);
				ExpiryDateLabel.setValue(expiryDateName);
			} else
				ExpiryDateLabel.setValue(lc.getExpiryDateDesc());

		}
		if (lc.getPlaceOfExpiry() != null)
			PlaceOfExpiryLabel.setValue(lc.getPlaceOfExpiry().getName());
		if (lc.getLcAmount() != null) {
			LCAmountLabel.setValue(df.format(lc.getLcAmount()));
		}
		if (lc.getLcCurrency().getName() != null) {
			LCCurrencyLabel.setValue(lc.getLcCurrency().getName());
		}
		if (lc.getUsanceDays() != null)
			UsanceDaysLabel.setValue(lc.getUsanceDays().toString());

		if (lc.getPositiveTolerance() != null)
			PositiveToleranceLabel.setValue(FormatUtil.formatBigDecimal(lc.getPositiveTolerance()));

		if (lc.getNegativeTolerance() != null)
			NegativeToleranceLabel.setValue(FormatUtil.formatBigDecimal(lc.getNegativeTolerance()));

		if (lc.getDocPresentationDays() != null)
			DocPresentationDaysLabel.setValue(lc.getDocPresentationDays().toString());

		PresentationLabel.setValue(lc.getPresentation());

		if (lc.getPresentationBasis() != null)
			PresentationBasisLabel.setValue(lc.getPresentationBasis().getName());
		PartialShipmentAllowedLabel.setValue(lc.getPartialShipmentAllowed());

		TranshipmentAllowedLabel.setValue(lc.getTranshipmentAllowed());

		LCAmountCalculationLabel.setValue(lc.getLcAmountCalculation());
		AnnualInterestRateLabel.setValue(FormatUtil.formatBigDecimal(lc.getAnnualInterestRate()));
		if (lc.getLatestShipmentDate() != null)
			LatestShipmentDateLabel.setValue(sdf.format(lc.getLatestShipmentDate()));

		LcResourceMappingList = lcResourceService.findByLetterofcredit(lc);

		LcResourceMappingContainer.removeAllItems();
		LcResourceMappingContainer.addAll(LcResourceMappingList);

		table.setPageLength(table.getItemIds().size());

		// 由信用证找到合同
		List<LcResourceMapping> lcResourceMappingList = lcResourceService.findByLetterofcredit(lc);
		Contract contractt = null;
		for (LcResourceMapping lcResourceMapping : lcResourceMappingList) {
			contractt = lcResourceMapping.getResource().getContract();
		}

		// 获得合同的事件
		Item eventItem = itemService.findById(ItemConstants.ITEM_CONTRACT);
		contractShipmentEvent = contractShipmentEventService.findByContractAndEventId(contractt, eventItem);

		List<ContractEventFile> contractEventFileListt = contractEventFileService
				.findByEventLinkTypeAndEventLinkId("LC", lc.getId());

		contractEventFileList.clear();
		for (ContractEventFile contractEventFile : contractEventFileListt) {
			contractEventFileList.add(contractEventFile);
		}

		//Get LC Due Date From Contract to Display
		String paymentDueDatevalue = "";
		String txt = "";
		Contract contract = new Contract();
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
			} else if (preName.startsWith("CD")) {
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
			} else if (preName.startsWith("DD")) {
				// Determine the date，取准确日期
				txt = lastName;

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
			}else if (preName.startsWith("VN")) {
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
		
		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileListt);
	}

	// 提交后关闭
	public void commitAfter() {
		close();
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

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	// 附件布局
	private VerticalLayout buildFile() {
		VerticalLayout filelayout = new VerticalLayout();
		Label attachLabel = new Label(StringConstants.Attachment_upload);
		FtpFileReceiver receiver = new FtpFileReceiver();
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
				if(contractEventFile.getAttachmentType()!=null){
					return new Label(contractEventFile.getAttachmentType().getName());
				}else{
					return new Label("");
				}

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
					deleteFile(contractEventFile);
				});
				operationLayout.addComponents(downloadButton, deleteBtn);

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
				contractEventFile.setContractShipmentEvent(contractShipmentEvent);
				contractEventFile.setAttachmentType(typeItem);
				contractEventFile.setEventLinkId(lc.getId());
				if (!contractEventFile.getFileName().equals("") && contractEventFile.getFileName() != null) {
					try {
						ftpService.storeFile("EventFile", receiver.getNewName(),
								new ByteArrayInputStream(receiver.getFos().toByteArray()));
						contractEventFileList.add(contractEventFile);
						contractEventFileContainer.removeAllItems();
						contractEventFileContainer.addAll(contractEventFileList);
					} catch (Exception e) {
						NotificationUtil.error(e.getMessage());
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
