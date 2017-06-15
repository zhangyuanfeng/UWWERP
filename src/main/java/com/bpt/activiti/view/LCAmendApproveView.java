package com.bpt.activiti.view;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.LcResourceHistMapping;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.LetterofcreditHist;
import com.bpt.service.LCResourceHistService;
import com.bpt.service.LCResourceService;
import com.bpt.service.LetterofcreditHistoryService;
import com.bpt.ui.view.physical.Contract.BrowContractDetailWindow;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@Component
@UIScope
public class LCAmendApproveView extends CustomComponent {
	private Label ImportedLabel;
	private Label importedLabelOld;
	private Label RequestDateLabel;
	private Label requestDateLabelOld;
	private Label StatusLabel;
	private Label statuslabelOld;
	private Label SightUsanceLabel;
	private Label sightUsanceLabelOld;
	private Label LCTypeLabel;
	private Label lcTypeLabelOld;
	private Label ApplicationRuleLabel;
	private Label applicationRuleLabelOld;
	private Label ApplicantLabel;
	private Label applicantLabelOld;
	private Label BeneficiaryLabel;
	private Label beneficiaryLabelOld;
	private Label ReImbursementLabel;
	private Label reimbursementLabelOld;
	private Label IssuingBankLabel;
	private Label issuingBankLabelOld;
	private Label AdvisingBankLabel;
	private Label advisingbankLabelOld;
	private Label NegotiatingBankLabel;
	private Label negotiatingBankLabelOld;
	private Label AvailableByLabel;
	private Label availableByLabelOld;
	private Label LCDateLabel;
	private Label lcDateLabelOld;
	private Label ExpiryDateLabel;
	private Label expiryDateLabelOld;
	private Label PlaceOfExpiryLabel;
	private Label placeOfExpiryLabelOld;
	private Label LCAmountLabel;
	private Label lcAmountLabelOld;
	private Label LCAmountCalculationLabel;
	private Label lcAmountCalculationLabelOld;
	private Label LCCurrencyLabel;
	private Label lcCurrencyLabelOld;
	private Label UsanceDaysLabel;
	private Label usancedaysLabelOld;
	private Label AnnualInterestRateLabel;
	private Label annualInterestRateLabelOld;
	private Label PositiveToleranceLabel;
	private Label positiveToleranceLabelOld;
	private Label NegativeToleranceLabel;
	private Label negativeToleranceLabelOld;
	private Label DocPresentationDaysLabel;
	private Label docPresentationDaysLabelOld;
	private Label PresentationLabel;
	private Label presentationLabelOld;
	private Label PresentationBasisLabel;
	private Label presentationBasisLabelOld;
	private Label PartialShipmentAllowedLabel;
	private Label partialShipmentAllowedLabelOld;
	private Label TranshipmentAllowedLabel;
	private Label transhipmentAllowedLabelOld;
	private Label LCReferenceLabel;
	private Label lcReferenceLabelOld;
	private Label LCDescLabel;
	private Label lcDescLabelOld;
	// private Label costDetailLabel;
	// private Label costDetailLabelOld;
	private Label LatestShipmentDateLabel;
	private Label latestShipmentDatelabelOld;
	private Table table;

	private Label plusOld;
	private Label symbolOld;
	private Label percentOld;
	private Label symbolbOld;
	private Table oldTable;

	private BeanItemContainer<LcResourceMapping> LcResourceMappingContainer;
	@Autowired
	private LCResourceService lcResourceService;
	@Autowired
	private LetterofcreditHistoryService letterofcreditHistoryService;
	@Autowired
	private LCResourceHistService lcResourceHistService;

	private BeanItemContainer<LcResourceHistMapping> lcResourceHistMappingContainer;

	private ApplicationContext context;

	public LCAmendApproveView(@Autowired ApplicationContext context) {
		super(); // Set window caption
		this.context = context;
		lcResourceService = context.getBean(LCResourceService.class);
		letterofcreditHistoryService = context.getBean(LetterofcreditHistoryService.class);

		initUI();
	}

	private void initUI() {
		Panel panel = new Panel();
		setCompositionRoot(panel);

		VerticalLayout mainLayout = new VerticalLayout();
		panel.setContent(mainLayout);
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 11);
		gridLayout.addStyleName("erp-form-view");
		gridLayout.setWidth("100%");
		mainLayout.addComponents(gridLayout);
		// gridLayout.setSpacing(true);

		Label Imported = new Label(StringConstants.Import_Export);
		Imported.addStyleName("erp-control-label");
		ImportedLabel = new Label();
		HorizontalLayout ImportedLabelLayout = new HorizontalLayout();
		ImportedLabelLayout.addStyleName("erp-form-horizontal-control");
		ImportedLabelLayout.setWidth("100%");
		importedLabelOld = new Label();
		ImportedLabelLayout.addComponents(importedLabelOld, ImportedLabel);

		Label RequestDate = new Label(StringConstants.Request_Date);
		RequestDate.addStyleName("erp-control-label");
		RequestDateLabel = new Label();
		HorizontalLayout RequestDateLabelLayout = new HorizontalLayout();
		RequestDateLabelLayout.addStyleName("erp-form-horizontal-control");
		RequestDateLabelLayout.setWidth("100%");
		requestDateLabelOld = new Label();
		RequestDateLabelLayout.addComponents(requestDateLabelOld, RequestDateLabel);

		Label Status = new Label(StringConstants.Lc_status);
		Status.addStyleName("erp-control-label");
		StatusLabel = new Label();
		HorizontalLayout StatusLabelLayout = new HorizontalLayout();
		StatusLabelLayout.addStyleName("erp-form-horizontal-control");
		StatusLabelLayout.setWidth("100%");
		statuslabelOld = new Label();
		StatusLabelLayout.addComponents(statuslabelOld, StatusLabel);

		Label SightUsance = new Label(StringConstants.Sight_Usance);
		SightUsance.addStyleName("erp-control-label");
		SightUsanceLabel = new Label();
		HorizontalLayout SightUsanceLabelLayout = new HorizontalLayout();
		SightUsanceLabelLayout.addStyleName("erp-form-horizontal-control");
		SightUsanceLabelLayout.setWidth("100%");
		sightUsanceLabelOld = new Label();
		SightUsanceLabelLayout.addComponents(sightUsanceLabelOld, SightUsanceLabel);

		Label ApplicationRule = new Label(StringConstants.Applicable_Rule);
		ApplicationRule.addStyleName("erp-control-label");
		ApplicationRuleLabel = new Label();
		HorizontalLayout ApplicationRuleLabelLayout = new HorizontalLayout();
		ApplicationRuleLabelLayout.addStyleName("erp-form-horizontal-control");
		ApplicationRuleLabelLayout.setWidth("100%");
		applicationRuleLabelOld = new Label();
		ApplicationRuleLabelLayout.addComponents(applicationRuleLabelOld, ApplicationRuleLabel);

		Label Applicant = new Label(StringConstants.Applicant);
		Applicant.addStyleName("erp-control-label");
		ApplicantLabel = new Label();
		HorizontalLayout ApplicantLabelLayout = new HorizontalLayout();
		ApplicantLabelLayout.addStyleName("erp-form-horizontal-control");
		ApplicantLabelLayout.setWidth("100%");
		applicantLabelOld = new Label();
		ApplicantLabelLayout.addComponents(applicantLabelOld, ApplicantLabel);

		Label Beneficiary = new Label(StringConstants.Beneficiary);
		Beneficiary.addStyleName("erp-control-label");
		BeneficiaryLabel = new Label();
		HorizontalLayout BeneficiaryLabelLayout = new HorizontalLayout();
		BeneficiaryLabelLayout.addStyleName("erp-form-horizontal-control");
		BeneficiaryLabelLayout.setWidth("100%");
		beneficiaryLabelOld = new Label();
		BeneficiaryLabelLayout.addComponents(beneficiaryLabelOld, BeneficiaryLabel);

		Label ReImbursement = new Label(StringConstants.TT_Reimbursement_Allowed);
		ReImbursement.addStyleName("erp-control-label");
		ReImbursementLabel = new Label();
		HorizontalLayout ReImbursementLabelLayout = new HorizontalLayout();
		ReImbursementLabelLayout.addStyleName("erp-form-horizontal-control");
		ReImbursementLabelLayout.setWidth("100%");
		reimbursementLabelOld = new Label();
		ReImbursementLabelLayout.addComponents(reimbursementLabelOld, ReImbursementLabel);

		Label AdvisingBank = new Label(StringConstants.Advising_Bank);
		AdvisingBank.addStyleName("erp-control-label");
		AdvisingBankLabel = new Label();
		HorizontalLayout AdvisingBankLabelLayout = new HorizontalLayout();
		AdvisingBankLabelLayout.addStyleName("erp-form-horizontal-control");
		AdvisingBankLabelLayout.setWidth("100%");
		advisingbankLabelOld = new Label();
		AdvisingBankLabelLayout.addComponents(advisingbankLabelOld, AdvisingBankLabel);

		Label NegotiatingBank = new Label(StringConstants.Negotiating_Bank);
		NegotiatingBank.addStyleName("erp-control-label");
		NegotiatingBankLabel = new Label();
		HorizontalLayout NegotiatingBankLabelLayout = new HorizontalLayout();
		NegotiatingBankLabelLayout.addStyleName("erp-form-horizontal-control");
		NegotiatingBankLabelLayout.setWidth("100%");
		negotiatingBankLabelOld = new Label();
		NegotiatingBankLabelLayout.addComponents(negotiatingBankLabelOld, NegotiatingBankLabel);

		Label AvailableBy = new Label(StringConstants.Available_By);
		AvailableBy.addStyleName("erp-control-label");
		AvailableByLabel = new Label();
		HorizontalLayout AvailableByLabelLayout = new HorizontalLayout();
		AvailableByLabelLayout.addStyleName("erp-form-horizontal-control");
		AvailableByLabelLayout.setWidth("100%");
		availableByLabelOld = new Label();
		AvailableByLabelLayout.addComponents(availableByLabelOld, AvailableByLabel);

		Label ExpiryDate = new Label(StringConstants.Date_of_Expiry);
		ExpiryDate.addStyleName("erp-control-label");
		ExpiryDateLabel = new Label();
		HorizontalLayout ExpiryDateLabelLayout = new HorizontalLayout();
		ExpiryDateLabelLayout.addStyleName("erp-form-horizontal-control");
		ExpiryDateLabelLayout.setWidth("100%");
		expiryDateLabelOld = new Label();
		ExpiryDateLabelLayout.addComponents(expiryDateLabelOld, ExpiryDateLabel);

		Label PlaceOfExpiry = new Label(StringConstants.Place_of_Expiry);
		PlaceOfExpiry.addStyleName("erp-control-label");
		PlaceOfExpiryLabel = new Label();
		HorizontalLayout PlaceOfExpiryLabelLayout = new HorizontalLayout();
		PlaceOfExpiryLabelLayout.addStyleName("erp-form-horizontal-control");
		PlaceOfExpiryLabelLayout.setWidth("100%");
		placeOfExpiryLabelOld = new Label();
		PlaceOfExpiryLabelLayout.addComponents(placeOfExpiryLabelOld, PlaceOfExpiryLabel);

		/** ------------存放LC当前LCAmount--------------------------- **/
		HorizontalLayout LCAmountLayout = new HorizontalLayout();
		// LCAmountLayout.addStyleName("erp-form-horizontal-control");
		Label LCAmount = new Label(StringConstants.LC_Amount);
		LCAmount.addStyleName("erp-control-label");
		LCAmountLabel = new Label();
		// Label PositiveTolerance = new Label("Amount Positive Tolerance %");
		PositiveToleranceLabel = new Label();
		// Label NegativeTolerance = new Label("Amount Negative Tolerance %");
		NegativeToleranceLabel = new Label();
		LCAmountLayout.addComponent(LCAmountLabel);
		Label plus = new Label(" +");
		LCAmountLayout.addComponent(plus);
		LCAmountLayout.addComponent(PositiveToleranceLabel);
		Label symbol = new Label("%/-");
		LCAmountLayout.addComponent(symbol);
		LCAmountLayout.addComponent(NegativeToleranceLabel);
		Label percent = new Label("%");
		LCAmountLayout.addComponent(percent);
		/** ---------------------------------------------------------- **/

		/** ------------存放以前LCAmount------------------------------- **/
		HorizontalLayout LCAmountLayoutOld = new HorizontalLayout();
		// LCAmountLayoutOld.addStyleName("erp-form-horizontal-control");
		lcAmountLabelOld = new Label();
		positiveToleranceLabelOld = new Label();
		negativeToleranceLabelOld = new Label();
		LCAmountLayoutOld.addComponent(lcAmountLabelOld);
		plusOld = new Label(" +");
		plusOld.addStyleName("erp-txt-lineth");
		LCAmountLayoutOld.addComponent(plusOld);
		LCAmountLayoutOld.addComponent(positiveToleranceLabelOld);
		symbolOld = new Label("%/");
		symbolbOld = new Label("-");
		symbolOld.addStyleName("erp-txt-lineth");
		symbolbOld.addStyleName("erp-txt-lineth");
		LCAmountLayoutOld.addComponents(symbolOld, symbolbOld);
		LCAmountLayoutOld.addComponent(negativeToleranceLabelOld);
		percentOld = new Label("%");
		percentOld.addStyleName("erp-txt-lineth");
		LCAmountLayoutOld.addComponent(percentOld);
		/** ------------------------------------------------------------- **/

		HorizontalLayout lcAmounttLayout = new HorizontalLayout();
		lcAmounttLayout.addStyleName("erp-form-horizontal-control");
		lcAmounttLayout.setWidth("100%");
		lcAmounttLayout.addComponents(LCAmountLayoutOld, LCAmountLayout);

		Label LCAmountCalculation = new Label(StringConstants.LC_Amount_Calculation);
		LCAmountCalculation.addStyleName("erp-control-label");
		LCAmountCalculationLabel = new Label();
		HorizontalLayout LCAmountCalculationLabelLayout = new HorizontalLayout();
		LCAmountCalculationLabelLayout.addStyleName("erp-form-horizontal-control");
		LCAmountCalculationLabelLayout.setWidth("100%");
		lcAmountCalculationLabelOld = new Label();
		LCAmountCalculationLabelLayout.addComponents(lcAmountCalculationLabelOld, LCAmountCalculationLabel);

		Label LCCurrency = new Label(StringConstants.LC_Currency);
		LCCurrency.addStyleName("erp-control-label");
		LCCurrencyLabel = new Label();
		HorizontalLayout LCCurrencyLabelLayout = new HorizontalLayout();
		LCCurrencyLabelLayout.addStyleName("erp-form-horizontal-control");
		LCCurrencyLabelLayout.setWidth("100%");
		lcCurrencyLabelOld = new Label();
		LCCurrencyLabelLayout.addComponents(lcCurrencyLabelOld, LCCurrencyLabel);

		Label UsanceDays = new Label(StringConstants.Usance_Days);
		UsanceDays.addStyleName("erp-control-label");
		UsanceDaysLabel = new Label();
		HorizontalLayout UsanceDaysLabelLayout = new HorizontalLayout();
		UsanceDaysLabelLayout.addStyleName("erp-form-horizontal-control");
		UsanceDaysLabelLayout.setWidth("100%");
		usancedaysLabelOld = new Label();
		UsanceDaysLabelLayout.addComponents(usancedaysLabelOld, UsanceDaysLabel);

		Label AnnualInterestRate = new Label(StringConstants.UIRPA);
		AnnualInterestRate.addStyleName("erp-control-label");
		AnnualInterestRateLabel = new Label();
		HorizontalLayout AnnualInterestRateLabelLayout = new HorizontalLayout();
		AnnualInterestRateLabelLayout.addStyleName("erp-form-horizontal-control");
		AnnualInterestRateLabelLayout.setWidth("100%");
		annualInterestRateLabelOld = new Label();
		AnnualInterestRateLabelLayout.addComponents(annualInterestRateLabelOld, AnnualInterestRateLabel);

		Label DocPresentationDays = new Label(StringConstants.Presentation);
		DocPresentationDays.addStyleName("erp-control-label");
		DocPresentationDaysLabel = new Label();
		HorizontalLayout DocPresentationDaysLabelLayout = new HorizontalLayout();
		DocPresentationDaysLabelLayout.addStyleName("erp-form-horizontal-control");
		DocPresentationDaysLabelLayout.setWidth("100%");
		docPresentationDaysLabelOld = new Label();
		DocPresentationDaysLabelLayout.addComponents(docPresentationDaysLabelOld, DocPresentationDaysLabel);

		Label Presentation = new Label(StringConstants.Presentation_Days);
		Presentation.addStyleName("erp-control-label");
		PresentationLabel = new Label();
		HorizontalLayout PresentationLabelLayout = new HorizontalLayout();
		PresentationLabelLayout.addStyleName("erp-form-horizontal-control");
		PresentationLabelLayout.setWidth("100%");
		presentationLabelOld = new Label();
		PresentationLabelLayout.addComponents(presentationLabelOld, PresentationLabel);

		Label PresentationBasis = new Label(StringConstants.Presentation_Basis);
		PresentationBasis.addStyleName("erp-control-label");
		PresentationBasisLabel = new Label();
		HorizontalLayout PresentationBasisLabelLayout = new HorizontalLayout();
		PresentationBasisLabelLayout.addStyleName("erp-form-horizontal-control");
		PresentationBasisLabelLayout.setWidth("100%");
		presentationBasisLabelOld = new Label();
		PresentationBasisLabelLayout.addComponents(presentationBasisLabelOld, PresentationBasisLabel);

		Label PartialShipmentAllowed = new Label(StringConstants.Partial_Shipment_Allowed);
		PartialShipmentAllowed.addStyleName("erp-control-label");
		PartialShipmentAllowedLabel = new Label();
		HorizontalLayout PartialShipmentAllowedLabelLayout = new HorizontalLayout();
		PartialShipmentAllowedLabelLayout.addStyleName("erp-form-horizontal-control");
		PartialShipmentAllowedLabelLayout.setWidth("100%");
		partialShipmentAllowedLabelOld = new Label();
		PartialShipmentAllowedLabelLayout.addComponents(partialShipmentAllowedLabelOld, PartialShipmentAllowedLabel);

		Label TranshipmentAllowed = new Label(StringConstants.Transhipment_Allowed);
		TranshipmentAllowed.addStyleName("erp-control-label");
		TranshipmentAllowedLabel = new Label();
		HorizontalLayout TranshipmentAllowedLabelLayout = new HorizontalLayout();
		TranshipmentAllowedLabelLayout.addStyleName("erp-form-horizontal-control");
		TranshipmentAllowedLabelLayout.setWidth("100%");
		transhipmentAllowedLabelOld = new Label();
		TranshipmentAllowedLabelLayout.addComponents(transhipmentAllowedLabelOld, TranshipmentAllowedLabel);

		Label LatestShipmentDate = new Label(StringConstants.Latest_Shipment_Date);
		LatestShipmentDate.addStyleName("erp-control-label");
		LatestShipmentDateLabel = new Label();
		HorizontalLayout LatestShipmentDateLabelLayout = new HorizontalLayout();
		LatestShipmentDateLabelLayout.addStyleName("erp-form-horizontal-control");
		LatestShipmentDateLabelLayout.setWidth("100%");
		latestShipmentDatelabelOld = new Label();
		LatestShipmentDateLabelLayout.addComponents(latestShipmentDatelabelOld, LatestShipmentDateLabel);

		gridLayout.addComponent(Imported, 0, 0);
		gridLayout.addComponent(ImportedLabelLayout, 1, 0);
		gridLayout.addComponent(RequestDate, 2, 0);
		gridLayout.addComponent(RequestDateLabelLayout, 3, 0);
		gridLayout.addComponent(Status, 4, 0);
		gridLayout.addComponent(StatusLabelLayout, 5, 0);

		gridLayout.addComponent(SightUsance, 0, 1);
		gridLayout.addComponent(SightUsanceLabelLayout, 1, 1);
		gridLayout.addComponent(ApplicationRule, 2, 1);
		gridLayout.addComponent(ApplicationRuleLabelLayout, 3, 1);

		gridLayout.addComponent(Applicant, 0, 2);
		gridLayout.addComponent(ApplicantLabelLayout, 1, 2);
		gridLayout.addComponent(Beneficiary, 2, 2);
		gridLayout.addComponent(BeneficiaryLabelLayout, 3, 2);
		gridLayout.addComponent(ReImbursement, 4, 2);
		gridLayout.addComponent(ReImbursementLabelLayout, 5, 2);

		gridLayout.addComponent(AdvisingBank, 0, 3);
		gridLayout.addComponent(AdvisingBankLabelLayout, 1, 3);
		gridLayout.addComponent(NegotiatingBank, 2, 3);
		gridLayout.addComponent(NegotiatingBankLabelLayout, 3, 3);
		gridLayout.addComponent(AvailableBy, 4, 3);
		gridLayout.addComponent(AvailableByLabelLayout, 5, 3);

		gridLayout.addComponent(ExpiryDate, 0, 4);
		gridLayout.addComponent(ExpiryDateLabelLayout, 1, 4);
		gridLayout.addComponent(PlaceOfExpiry, 2, 4);
		gridLayout.addComponent(PlaceOfExpiryLabelLayout, 3, 4, 5, 4);

		gridLayout.addComponent(LCAmount, 0, 5);
		gridLayout.addComponent(lcAmounttLayout, 1, 5, 5, 5);

		gridLayout.addComponent(LCAmountCalculation, 0, 6);
		gridLayout.addComponent(LCAmountCalculationLabelLayout, 1, 6);
		gridLayout.addComponent(LCCurrency, 2, 6);
		gridLayout.addComponent(LCCurrencyLabelLayout, 3, 6, 5, 6);

		gridLayout.addComponent(UsanceDays, 0, 7);
		gridLayout.addComponent(UsanceDaysLabelLayout, 1, 7);
		gridLayout.addComponent(AnnualInterestRate, 2, 7);
		gridLayout.addComponent(AnnualInterestRateLabelLayout, 3, 7, 5, 7);

		gridLayout.addComponent(DocPresentationDays, 0, 8);
		gridLayout.addComponent(DocPresentationDaysLabelLayout, 1, 8);
		gridLayout.addComponent(Presentation, 2, 8);
		gridLayout.addComponent(PresentationLabelLayout, 3, 8);
		gridLayout.addComponent(PresentationBasis, 4, 8);
		gridLayout.addComponent(PresentationBasisLabelLayout, 5, 8);

		gridLayout.addComponent(PartialShipmentAllowed, 0, 9);
		gridLayout.addComponent(PartialShipmentAllowedLabelLayout, 1, 9);
		gridLayout.addComponent(TranshipmentAllowed, 2, 9);
		gridLayout.addComponent(TranshipmentAllowedLabelLayout, 3, 9);
		gridLayout.addComponent(LatestShipmentDate, 4, 9);
		gridLayout.addComponent(LatestShipmentDateLabelLayout, 5, 9);
		gridLayout.setColumnExpandRatio(0, 1.0f);
		gridLayout.setColumnExpandRatio(1, 1.0f);
		gridLayout.setColumnExpandRatio(2, 1.3f);
		gridLayout.setColumnExpandRatio(3, 1.0f);
		gridLayout.setColumnExpandRatio(4, 1.0f);
		gridLayout.setColumnExpandRatio(5, 1.0f);

		HorizontalLayout detailsLayout = new HorizontalLayout();
		mainLayout.addComponents(detailsLayout);

		Label detailLabel = new Label(StringConstants.LC_Resource_Detail);
		detailsLayout.addComponent(detailLabel);
		detailsLayout.setExpandRatio(detailLabel, 1.0f);
		detailsLayout.setComponentAlignment(detailLabel, Alignment.MIDDLE_LEFT);

		mainLayout.addComponent(buildTable());

		HorizontalLayout detailsOldLayout = new HorizontalLayout();
		mainLayout.addComponents(detailsOldLayout);

		Label detailOldLabel = new Label(StringConstants.LC_HISTORY);
		detailsOldLayout.addComponent(detailOldLabel);
		detailsOldLayout.setExpandRatio(detailOldLabel, 1.0f);
		detailsOldLayout.setComponentAlignment(detailOldLabel, Alignment.MIDDLE_LEFT);

		// 历史数据
		mainLayout.addComponent(buildOldTable());

		HorizontalLayout financeLayout = new HorizontalLayout();
		mainLayout.addComponents(financeLayout);

		Label financeLabel = new Label(StringConstants.Finance);
		financeLayout.addComponent(financeLabel);
		financeLayout.setExpandRatio(financeLabel, 1.0f);
		financeLayout.setComponentAlignment(financeLabel, Alignment.MIDDLE_LEFT);

		// 表单布局
		GridLayout financeGrid = new GridLayout(6, 3);
		financeGrid.addStyleName("erp-form-view");
		mainLayout.addComponents(financeGrid);
		// financeGrid.setSpacing(true);
		financeGrid.setWidth("100%");

		Label LCReference = new Label(StringConstants.LC_Reference);
		LCReference.addStyleName("erp-control-label");
		LCReferenceLabel = new Label();
		HorizontalLayout LCReferenceLabelLayout = new HorizontalLayout();
		LCReferenceLabelLayout.addStyleName("erp-form-horizontal-control");
		LCReferenceLabelLayout.setWidth("100%");
		lcReferenceLabelOld = new Label();
		LCReferenceLabelLayout.addComponents(lcReferenceLabelOld, LCReferenceLabel);

		Label LCDesc = new Label(StringConstants.LC_SHORT_DESC);
		LCDesc.addStyleName("erp-control-label");
		LCDescLabel = new Label();
		HorizontalLayout LCDescLabelLayout = new HorizontalLayout();
		LCDescLabelLayout.addStyleName("erp-form-horizontal-control");
		LCDescLabelLayout.setWidth("100%");
		lcDescLabelOld = new Label();
		LCDescLabelLayout.addComponents(lcDescLabelOld, LCDescLabel);

		Label LCType = new Label(StringConstants.LC_Type);
		LCType.addStyleName("erp-control-label");
		LCTypeLabel = new Label();
		HorizontalLayout LCTypeLabelLayout = new HorizontalLayout();
		LCTypeLabelLayout.addStyleName("erp-form-horizontal-control");
		LCTypeLabelLayout.setWidth("100%");
		lcTypeLabelOld = new Label();
		LCTypeLabelLayout.addComponents(lcTypeLabelOld, LCTypeLabel);

		Label IssuingBank = new Label(StringConstants.Issuing_Bank);
		IssuingBank.addStyleName("erp-control-label");
		IssuingBankLabel = new Label();
		HorizontalLayout IssuingBankLabelLayout = new HorizontalLayout();
		IssuingBankLabelLayout.addStyleName("erp-form-horizontal-control");
		IssuingBankLabelLayout.setWidth("100%");
		issuingBankLabelOld = new Label();
		IssuingBankLabelLayout.addComponents(issuingBankLabelOld, IssuingBankLabel);

		Label LCDate = new Label(StringConstants.Date_of_Issue);
		LCDate.addStyleName("erp-control-label");
		LCDateLabel = new Label();
		HorizontalLayout LCDateLabelLayout = new HorizontalLayout();
		LCDateLabelLayout.addStyleName("erp-form-horizontal-control");
		LCDateLabelLayout.setWidth("100%");
		lcDateLabelOld = new Label();
		LCDateLabelLayout.addComponents(lcDateLabelOld, LCDateLabel);

		financeGrid.addComponent(LCReference, 0, 0);
		financeGrid.addComponent(LCReferenceLabelLayout, 1, 0);
		financeGrid.addComponent(LCDesc, 2, 0);
		financeGrid.addComponent(LCDescLabelLayout, 3, 0, 5,0);

		financeGrid.addComponent(LCType, 0, 1);
		financeGrid.addComponent(LCTypeLabelLayout, 1, 1);
		financeGrid.addComponent(IssuingBank, 2, 1);
		financeGrid.addComponent(IssuingBankLabelLayout, 3, 1);
		financeGrid.addComponent(LCDate, 4, 1);
		financeGrid.addComponent(LCDateLabelLayout, 5, 1);
		
		financeGrid.setColumnExpandRatio(0, 1);
		financeGrid.setColumnExpandRatio(1, 1);
		financeGrid.setColumnExpandRatio(2, 1);
		financeGrid.setColumnExpandRatio(3, 1);
		financeGrid.setColumnExpandRatio(4, 1);
		financeGrid.setColumnExpandRatio(5, 1);
	}

	private Table buildTable() {
		table = new Table();
		table.setWidth("100%");
		table.addStyleName("erp-table erp-table-striped");
		LcResourceMappingContainer = new BeanItemContainer<LcResourceMapping>(LcResourceMapping.class);
		table.setContainerDataSource(LcResourceMappingContainer);

		table.setColumnHeader("contractRef", StringConstants.RESOURCE_REF);
		// table.setColumnHeader("resourceRef","Resource Ref");
		table.setColumnHeader("quantity", StringConstants.Total_Quantity);
		table.setColumnHeader("allquantity", StringConstants.QUANTITY);
		table.setColumnHeader("price", StringConstants.Provisional_Price);
		table.setColumnHeader("ppCalculation", StringConstants.PPC);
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

		/*
		 * table.addGeneratedColumn("resourceRef", new ColumnGenerator() { // or
		 * instead of "Action" you can add ""
		 * 
		 * @Override public Object generateCell(final Table source, final Object
		 * itemId, Object columnId) { LcResourceMapping elementData =
		 * (LcResourceMapping) itemId; return new
		 * Label(elementData.getResource().getResourceRef());
		 * 
		 * } });
		 */
		table.addGeneratedColumn("quantity", new ColumnGenerator() { // or
																		// instead
																		// of
																		// "Action"
																		// you
																		// can
																		// add
																		// ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DecimalFormat df = new DecimalFormat("###,###,##0.00");
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				return new Label(df.format(elementData.getResource().getQuantity()));

			}
		});

		table.addGeneratedColumn("allquantity", new ColumnGenerator() { // or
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
				DecimalFormat df = new DecimalFormat("###,###,##0.00");
				StringBuffer sb = new StringBuffer();
				sb.append(df.format(elementData.getQunatity()));
				if (elementData.getPositiveTolerance() != null)
					sb.append(" ").append("+").append(NumberUtils.doubleToString(elementData.getPositiveTolerance()))
							.append("%");
				if (elementData.getNegativeTolerance() != null)
					sb.append(elementData.getPositiveTolerance() == null ? " " : "/").append("-")
							.append(NumberUtils.doubleToString(elementData.getNegativeTolerance())).append("%");

				return new Label(sb.toString());

			}
		});

		table.addGeneratedColumn("price", new ColumnGenerator() { // or instead
																	// of
																	// "Action"
																	// you can
																	// add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				return new Label(NumberUtils.doubleToString(elementData.getProvisionalPrice()));

			}
		});

		table.addGeneratedColumn("ppCalculation", new ColumnGenerator() { // or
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
				return new Label(elementData.getProvisionalPriceCalculation());

			}
		});

		/*
		 * table.addGeneratedColumn("totalamount", new ColumnGenerator() { // or
		 * instead of "Action" you can add ""
		 * 
		 * @Override public Object generateCell(final Table source, final Object
		 * itemId, Object columnId) { LcResourceMapping elementData =
		 * (LcResourceMapping) itemId; Double totalAmount =
		 * elementData.getAmount()*elementData.getQunatity(); DecimalFormat
		 * format = new DecimalFormat("#.00"); return new
		 * Label(format.format(totalAmount));
		 * 
		 * } });
		 */
		// table.setVisibleColumns("contractRef","quantity","allquantity",
		// "price","ppCalculation", "latestShipmentDate");
		table.setVisibleColumns("contractRef", "quantity", "allquantity", "price", "ppCalculation");
		table.setPageLength(table.getItemIds().size());

		return table;
	}

	public void initBrowseData(Letterofcredit letterofcredit) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		DecimalFormat df = new DecimalFormat("###,###,##0.00");

		LetterofcreditHist letterofcreditHistory = letterofcreditHistoryService.findByLcAndMaxVersion(letterofcredit);

		if (!letterofcredit.getImported().equals(letterofcreditHistory.getImported())) {
			importedLabelOld.addStyleName("erp-txt-lineth");
			importedLabelOld.setValue(letterofcreditHistory.getImported());
			ImportedLabel.addStyleName("erp-txt-red");
			ImportedLabel.setValue(letterofcredit.getImported());
		} else {
			ImportedLabel.setValue(letterofcredit.getImported());
		}

		if (!letterofcredit.getLcCurrency().getName().equals(letterofcreditHistory.getLcCurrency().getName())) {
			lcCurrencyLabelOld.addStyleName("erp-txt-lineth");
			lcCurrencyLabelOld.setValue(letterofcreditHistory.getLcCurrency().getName());
			LCCurrencyLabel.addStyleName("erp-txt-red");
			LCCurrencyLabel.setValue(letterofcredit.getLcCurrency().getName());
		} else {
			LCCurrencyLabel.setValue(letterofcredit.getLcCurrency().getName());
		}

		if (letterofcredit.getRequestDate() != null) {
			if (letterofcreditHistory.getRequestDate() != null) {
				if (!sdf.format(letterofcredit.getRequestDate())
						.equals(sdf.format(letterofcreditHistory.getRequestDate()))) {
					requestDateLabelOld.setValue(sdf.format(letterofcreditHistory.getRequestDate()));
					requestDateLabelOld.addStyleName("erp-txt-lineth");
					RequestDateLabel.addStyleName("erp-txt-red");
					RequestDateLabel.setValue(sdf.format(letterofcredit.getRequestDate()));
				} else
					RequestDateLabel.setValue(sdf.format(letterofcredit.getRequestDate()));
			} else
				RequestDateLabel.setValue(sdf.format(letterofcredit.getRequestDate()));
		}

		if (!letterofcredit.getStatus().getName().equals(letterofcreditHistory.getStatus().getName())) {
			statuslabelOld.addStyleName("erp-txt-lineth");
			statuslabelOld.setValue(letterofcreditHistory.getStatus().getName());
			StatusLabel.addStyleName("erp-txt-red");
			StatusLabel.setValue(letterofcredit.getStatus().getName());
		} else
			StatusLabel.setValue(letterofcredit.getStatus().getName());

		if (!letterofcredit.getSightUsance().equals(letterofcreditHistory.getSightUsance())) {
			sightUsanceLabelOld.addStyleName("erp-txt-lineth");
			sightUsanceLabelOld.setValue(letterofcreditHistory.getSightUsance());
			SightUsanceLabel.addStyleName("erp-txt-red");
			SightUsanceLabel.setValue(letterofcredit.getSightUsance());
		} else
			SightUsanceLabel.setValue(letterofcredit.getSightUsance());

		if (letterofcredit.getLcType() != null) {
			if (letterofcreditHistory.getLcType() != null) {
				if (!letterofcredit.getLcType().getName().equals(letterofcreditHistory.getLcType().getName())) {
					lcTypeLabelOld.addStyleName("erp-txt-lineth");
					lcTypeLabelOld.setValue(letterofcreditHistory.getLcType().getName());
					LCTypeLabel.addStyleName("erp-txt-red");
					LCTypeLabel.setValue(letterofcredit.getLcType().getName());
				} else
					LCTypeLabel.setValue(letterofcredit.getLcType().getName());
			} else
				LCTypeLabel.setValue(letterofcredit.getLcType().getName());
		}

		if (letterofcredit.getApplicationRule() != null) {
			if (letterofcreditHistory.getApplicationRule() != null) {
				if (!letterofcredit.getApplicationRule().getName()
						.equals(letterofcreditHistory.getApplicationRule().getName())) {
					applicationRuleLabelOld.addStyleName("erp-txt-lineth");
					applicationRuleLabelOld.setValue(letterofcreditHistory.getApplicationRule().getName());
					ApplicationRuleLabel.addStyleName("erp-txt-red");
					ApplicationRuleLabel.setValue(letterofcredit.getApplicationRule().getName());
				} else
					ApplicationRuleLabel.setValue(letterofcredit.getApplicationRule().getName());
			} else
				ApplicationRuleLabel.setValue(letterofcredit.getApplicationRule().getName());
		}

		if (letterofcredit.getApplicant() != null) {
			if (letterofcreditHistory.getApplicant().getCompanyCode() != null) {
				if (!letterofcredit.getApplicant().getCompanyCode()
						.equals(letterofcreditHistory.getApplicant().getCompanyCode())) {
					applicantLabelOld.addStyleName("erp-txt-lineth");
					applicantLabelOld.setValue(letterofcreditHistory.getApplicant().getCompanyCode());
					ApplicantLabel.addStyleName("erp-txt-red");
					ApplicantLabel.setValue(letterofcredit.getApplicant().getCompanyCode());
				} else
					ApplicantLabel.setValue(letterofcredit.getApplicant().getCompanyCode());
			} else
				ApplicantLabel.setValue(letterofcredit.getApplicant().getCompanyCode());
		}

		if (letterofcredit.getCounterparty() != null) {
			if (letterofcreditHistory.getCounterparty().getCompanyCode() != null) {
				if (!letterofcredit.getCounterparty().getCompanyCode()
						.equals(letterofcreditHistory.getCounterparty().getCompanyCode())) {
					beneficiaryLabelOld.addStyleName("erp-txt-lineth");
					beneficiaryLabelOld.setValue(letterofcreditHistory.getCounterparty().getCompanyCode());
					BeneficiaryLabel.addStyleName("erp-txt-red");
					BeneficiaryLabel.setValue(letterofcredit.getCounterparty().getCompanyCode());
				} else
					BeneficiaryLabel.setValue(letterofcredit.getCounterparty().getCompanyCode());
			} else
				BeneficiaryLabel.setValue(letterofcredit.getCounterparty().getCompanyCode());
		}

		if (!letterofcredit.getReImbursement().equals(letterofcreditHistory.getReImbursement())) {
			reimbursementLabelOld.addStyleName("erp-txt-lineth");
			reimbursementLabelOld.setValue(letterofcreditHistory.getReImbursement());
			ReImbursementLabel.addStyleName("erp-txt-red");
			ReImbursementLabel.setValue(letterofcredit.getReImbursement());
		} else
			ReImbursementLabel.setValue(letterofcredit.getReImbursement());

		if (letterofcredit.getIssueBank() != null) {
			if (letterofcreditHistory.getIssueBank() != null) {
				if (!letterofcredit.getIssueBank().getCompanyCode()
						.equals(letterofcreditHistory.getIssueBank().getCompanyCode())) {
					issuingBankLabelOld.addStyleName("erp-txt-lineth");
					issuingBankLabelOld.setValue(letterofcreditHistory.getIssueBank().getCompanyCode());
					IssuingBankLabel.addStyleName("erp-txt-red");
					IssuingBankLabel.setValue(letterofcredit.getIssueBank().getCompanyCode());
				} else
					IssuingBankLabel.setValue(letterofcredit.getIssueBank().getCompanyCode());
			} else
				IssuingBankLabel.setValue(letterofcredit.getIssueBank().getCompanyCode());
		}

		if (letterofcredit.getAdvisingBank() != null) {
			if (letterofcreditHistory.getAdvisingBank() != null) {
				if (!letterofcredit.getAdvisingBank().getCompanyCode()
						.equals(letterofcreditHistory.getAdvisingBank().getCompanyCode())) {
					advisingbankLabelOld.addStyleName("erp-txt-lineth");
					advisingbankLabelOld.setValue(letterofcreditHistory.getAdvisingBank().getCompanyCode());
					AdvisingBankLabel.addStyleName("erp-txt-red");
					AdvisingBankLabel.setValue(letterofcredit.getAdvisingBank().getCompanyCode());
				} else
					AdvisingBankLabel.setValue(letterofcredit.getAdvisingBank().getCompanyCode());
			} else
				AdvisingBankLabel.setValue(letterofcredit.getAdvisingBank().getCompanyCode());
		}

		if (letterofcredit.getNegotiatingBank() != null) {
			if (letterofcreditHistory.getNegotiatingBank() != null) {
				if (!letterofcredit.getNegotiatingBank().getCompanyCode()
						.equals(letterofcreditHistory.getNegotiatingBank().getCompanyCode())) {
					negotiatingBankLabelOld.addStyleName("erp-txt-lineth");
					negotiatingBankLabelOld.setValue(letterofcreditHistory.getNegotiatingBank().getCompanyCode());
					NegotiatingBankLabel.addStyleName("erp-txt-red");
					NegotiatingBankLabel.setValue(letterofcredit.getNegotiatingBank().getCompanyCode());
				} else
					NegotiatingBankLabel.setValue(letterofcredit.getNegotiatingBank().getCompanyCode());
			} else
				NegotiatingBankLabel.setValue(letterofcredit.getNegotiatingBank().getCompanyCode());
		}

		if (letterofcredit.getAvailableByBank() != null) {
			if (letterofcredit.getAvailableByBank() != null) {
				if (!letterofcredit.getAvailableByBank().getName()
						.equals(letterofcredit.getAvailableByBank().getName())) {
					availableByLabelOld.addStyleName("erp-txt-lineth");
					availableByLabelOld.setValue(letterofcreditHistory.getAvailableByBank().getName());
					AvailableByLabel.addStyleName("erp-txt-red");
					AvailableByLabel.setValue(letterofcredit.getAvailableByBank().getName());
				} else
					AvailableByLabel.setValue(letterofcredit.getAvailableByBank().getName());
			} else
				AvailableByLabel.setValue(letterofcredit.getAvailableByBank().getName());
		}

		if (letterofcredit.getLcDate() != null) {
			if (letterofcreditHistory.getLcDate() != null) {
				if (!sdf.format(letterofcredit.getLcDate()).equals(sdf.format(letterofcreditHistory.getLcDate()))) {
					lcDateLabelOld.addStyleName("erp-txt-lineth");
					lcDateLabelOld.setValue(sdf.format(letterofcreditHistory.getLcDate()));
					LCDateLabel.addStyleName("erp-txt-red");
					LCDateLabel.setValue(sdf.format(letterofcredit.getLcDate()));
				} else
					LCDateLabel.setValue(sdf.format(letterofcredit.getLcDate()));
			} else
				LCDateLabel.setValue(sdf.format(letterofcredit.getLcDate()));
		}

		if (letterofcredit.getExpiryDateDesc() != null) {
			if (letterofcreditHistory.getExpiryDateDesc() != null) {
				if (!(letterofcredit.getExpiryDateDesc()).equals(letterofcreditHistory.getExpiryDateDesc())) {
					expiryDateLabelOld.addStyleName("erp-txt-lineth");
					expiryDateLabelOld.setValue(letterofcreditHistory.getExpiryDateDesc());
					ExpiryDateLabel.addStyleName("erp-txt-red");
					ExpiryDateLabel.setValue(letterofcredit.getExpiryDateDesc());
				} else
					ExpiryDateLabel.setValue(letterofcredit.getExpiryDateDesc());
			} else
				ExpiryDateLabel.setValue(letterofcredit.getExpiryDateDesc());
		}

		if (letterofcredit.getPlaceOfExpiry() != null) {
			if (letterofcreditHistory.getPlaceOfExpiry() != null) {
				if (!letterofcredit.getPlaceOfExpiry().getName()
						.equals(letterofcreditHistory.getPlaceOfExpiry().getName())) {
					placeOfExpiryLabelOld.addStyleName("erp-txt-lineth");
					placeOfExpiryLabelOld.setValue(letterofcreditHistory.getPlaceOfExpiry().getName());
					PlaceOfExpiryLabel.addStyleName("erp-txt-red");
					PlaceOfExpiryLabel.setValue(letterofcredit.getPlaceOfExpiry().getName());
				} else
					PlaceOfExpiryLabel.setValue(letterofcredit.getPlaceOfExpiry().getName());
			} else
				PlaceOfExpiryLabel.setValue(letterofcredit.getPlaceOfExpiry().getName());
		}

		if (letterofcredit.getLcAmount() != null) {
			if (letterofcreditHistory.getLcAmount() != null) {
				if (!df.format(letterofcredit.getLcAmount()).equals(df.format(letterofcreditHistory.getLcAmount()))) {
					lcAmountLabelOld.addStyleName("erp-txt-lineth");
					lcAmountLabelOld.setValue(df.format(letterofcreditHistory.getLcAmount()));
					LCAmountLabel.addStyleName("erp-txt-red");
					LCAmountLabel.setValue(df.format(letterofcredit.getLcAmount()));
				} else
					LCAmountLabel.setValue(df.format(letterofcredit.getLcAmount()));
			} else
				LCAmountLabel.setValue(df.format(letterofcredit.getLcAmount()));
		}

		if (letterofcredit.getUsanceDays() != null) {
			if (letterofcreditHistory.getUsanceDays() != null) {
				if (letterofcredit.getUsanceDays().intValue() != letterofcreditHistory.getUsanceDays().intValue()) {
					usancedaysLabelOld.addStyleName("erp-txt-lineth");
					usancedaysLabelOld.setValue(letterofcreditHistory.getUsanceDays().toString());
					UsanceDaysLabel.addStyleName("erp-txt-red");
					UsanceDaysLabel.setValue(letterofcredit.getUsanceDays().toString());
				} else
					UsanceDaysLabel.setValue(letterofcredit.getUsanceDays().toString());
			} else
				UsanceDaysLabel.setValue(letterofcredit.getUsanceDays().toString());
		}

		if (letterofcredit.getPositiveTolerance() != null) {
			if (letterofcreditHistory.getPositiveTolerance() != null) {
				if (letterofcredit.getPositiveTolerance().intValue() != letterofcreditHistory.getPositiveTolerance()
						.intValue()) {
					positiveToleranceLabelOld.addStyleName("erp-txt-lineth");
					positiveToleranceLabelOld
							.setValue(NumberUtils.doubleToString(letterofcreditHistory.getPositiveTolerance()));
					PositiveToleranceLabel.addStyleName("erp-txt-red");
					PositiveToleranceLabel.setValue(NumberUtils.doubleToString(letterofcredit.getPositiveTolerance()));
				} else {
					PositiveToleranceLabel.setValue(NumberUtils.doubleToString(letterofcredit.getPositiveTolerance()));
					plusOld.setVisible(false);
					symbolOld.setVisible(false);
				}
			} else {
				PositiveToleranceLabel.setValue(NumberUtils.doubleToString(letterofcredit.getPositiveTolerance()));
				plusOld.setVisible(false);
				symbolOld.setVisible(false);
			}
		}

		if (letterofcredit.getNegativeTolerance() != null) {
			if (letterofcreditHistory.getNegativeTolerance() != null) {
				if (letterofcredit.getNegativeTolerance().intValue() != letterofcreditHistory.getNegativeTolerance()
						.intValue()) {
					negativeToleranceLabelOld.addStyleName("erp-txt-lineth");
					negativeToleranceLabelOld
							.setValue(NumberUtils.doubleToString(letterofcreditHistory.getNegativeTolerance()));
					NegativeToleranceLabel.addStyleName("erp-txt-red");
					NegativeToleranceLabel.setValue(NumberUtils.doubleToString(letterofcredit.getNegativeTolerance()));
				} else {
					NegativeToleranceLabel.setValue(NumberUtils.doubleToString(letterofcredit.getNegativeTolerance()));
					symbolbOld.setVisible(false);
					percentOld.setVisible(false);
				}
			} else {
				NegativeToleranceLabel.setValue(NumberUtils.doubleToString(letterofcredit.getNegativeTolerance()));
				symbolbOld.setVisible(false);
				percentOld.setVisible(false);
			}
		}

		if (letterofcredit.getDocPresentationDays() != null) {
			if (letterofcreditHistory.getDocPresentationDays() != null) {
				if (letterofcredit.getDocPresentationDays().intValue() != letterofcreditHistory.getDocPresentationDays()
						.intValue()) {
					docPresentationDaysLabelOld.addStyleName("erp-txt-lineth");
					docPresentationDaysLabelOld.setValue(letterofcreditHistory.getDocPresentationDays().toString());
					DocPresentationDaysLabel.addStyleName("erp-txt-red");
					DocPresentationDaysLabel.setValue(letterofcredit.getDocPresentationDays().toString());
				} else
					DocPresentationDaysLabel.setValue(letterofcredit.getDocPresentationDays().toString());
			} else
				DocPresentationDaysLabel.setValue(letterofcredit.getDocPresentationDays().toString());
		}

		if (letterofcredit.getPresentation() != null) {
			if (letterofcreditHistory.getPresentation() != null) {
				if (!letterofcredit.getPresentation().equals(letterofcreditHistory.getPresentation())) {
					presentationLabelOld.addStyleName("erp-txt-lineth");
					presentationLabelOld.setValue(letterofcreditHistory.getPresentation());
					PresentationLabel.addStyleName("erp-txt-red");
					PresentationLabel.setValue(letterofcredit.getPresentation());
				} else
					PresentationLabel.setValue(letterofcredit.getPresentation());
			} else
				PresentationLabel.setValue(letterofcredit.getPresentation());
		}

		if (letterofcredit.getPresentationBasis() != null) {
			if (letterofcreditHistory.getPresentationBasis() != null) {
				if (!letterofcredit.getPresentationBasis().getName()
						.equals(letterofcreditHistory.getPresentationBasis().getName())) {
					presentationBasisLabelOld.addStyleName("erp-txt-lineth");
					presentationBasisLabelOld.setValue(letterofcreditHistory.getPresentationBasis().getName());
					PresentationBasisLabel.addStyleName("erp-txt-red");
					PresentationBasisLabel.setValue(letterofcredit.getPresentationBasis().getName());
				} else
					PresentationBasisLabel.setValue(letterofcredit.getPresentationBasis().getName());
			} else
				PresentationBasisLabel.setValue(letterofcredit.getPresentationBasis().getName());
		}

		if (!letterofcredit.getPartialShipmentAllowed().equals(letterofcreditHistory.getPartialShipmentAllowed())) {
			partialShipmentAllowedLabelOld.addStyleName("erp-txt-lineth");
			partialShipmentAllowedLabelOld.setValue(letterofcreditHistory.getPartialShipmentAllowed());
			PartialShipmentAllowedLabel.addStyleName("erp-txt-red");
			PartialShipmentAllowedLabel.setValue(letterofcredit.getPartialShipmentAllowed());
			;
		} else
			PartialShipmentAllowedLabel.setValue(letterofcredit.getPartialShipmentAllowed());

		if (!letterofcredit.getTranshipmentAllowed().equals(letterofcreditHistory.getTranshipmentAllowed())) {
			transhipmentAllowedLabelOld.addStyleName("erp-txt-lineth");
			transhipmentAllowedLabelOld.setValue(letterofcreditHistory.getTranshipmentAllowed());
			TranshipmentAllowedLabel.addStyleName("erp-txt-red");
			TranshipmentAllowedLabel.setValue(letterofcredit.getTranshipmentAllowed());
		} else
			TranshipmentAllowedLabel.setValue(letterofcredit.getTranshipmentAllowed());

		if (!letterofcredit.getLcAmountCalculation().equals(letterofcreditHistory.getLcAmountCalculation())) {
			lcAmountCalculationLabelOld.addStyleName("erp-txt-lineth");
			lcAmountCalculationLabelOld.setValue(letterofcreditHistory.getLcAmountCalculation());
			LCAmountCalculationLabel.addStyleName("erp-txt-red");
			LCAmountCalculationLabel.setValue(letterofcredit.getLcAmountCalculation());
		} else
			LCAmountCalculationLabel.setValue(letterofcredit.getLcAmountCalculation());

		if (letterofcredit.getAnnualInterestRate().intValue() != letterofcreditHistory.getAnnualInterestRate()
				.intValue()) {
			annualInterestRateLabelOld.addStyleName("erp-txt-lineth");
			annualInterestRateLabelOld
					.setValue(NumberUtils.doubleToString(letterofcreditHistory.getAnnualInterestRate()));
			AnnualInterestRateLabel.addStyleName("erp-txt-red");
			AnnualInterestRateLabel.setValue(NumberUtils.doubleToString(letterofcredit.getAnnualInterestRate()));
		} else
			AnnualInterestRateLabel.setValue(NumberUtils.doubleToString(letterofcredit.getAnnualInterestRate()));

		if (!letterofcredit.getLcReference().equals(letterofcredit.getLcReference())) {
			lcReferenceLabelOld.addStyleName("erp-txt-lineth");
			lcReferenceLabelOld.setValue(letterofcreditHistory.getLcReference());
			LCReferenceLabel.addStyleName("erp-txt-red");
			LCReferenceLabel.setValue(letterofcredit.getLcReference());
		} else
			LCReferenceLabel.setValue(letterofcredit.getLcReference());

		if (!letterofcredit.getLcShortDesc().equals(letterofcredit.getLcShortDesc())) {
			lcDescLabelOld.addStyleName("erp-txt-lineth");
			lcDescLabelOld.setValue(letterofcreditHistory.getLcShortDesc());
			LCDescLabel.addStyleName("erp-txt-red");
			LCDescLabel.setValue(letterofcredit.getLcShortDesc());
		} else
			LCDescLabel.setValue(letterofcredit.getLcShortDesc());

		if (letterofcredit.getLatestShipmentDate() != null) {
			if (letterofcreditHistory.getLatestShipmentDate() != null) {
				if (!sdf.format(letterofcredit.getLatestShipmentDate())
						.equals(sdf.format(letterofcreditHistory.getLatestShipmentDate()))) {
					latestShipmentDatelabelOld.addStyleName("erp-txt-lineth");
					latestShipmentDatelabelOld.setValue(sdf.format(letterofcreditHistory.getLatestShipmentDate()));
					LatestShipmentDateLabel.addStyleName("erp-txt-red");
					LatestShipmentDateLabel.setValue(sdf.format(letterofcredit.getLatestShipmentDate()));
				} else
					LatestShipmentDateLabel.setValue(sdf.format(letterofcredit.getLatestShipmentDate()));
			} else
				LatestShipmentDateLabel.setValue(sdf.format(letterofcredit.getLatestShipmentDate()));
		}

		List<LcResourceMapping> LcResourceMappingList = lcResourceService.findByLetterofcredit(letterofcredit);
		LcResourceMappingContainer.removeAllItems();
		LcResourceMappingContainer.addAll(LcResourceMappingList);

		List<LcResourceHistMapping> lcResourceHistMapping = lcResourceHistService
				.findByLetterofcreditHist(letterofcreditHistory);
		lcResourceHistMappingContainer.removeAllItems();
		lcResourceHistMappingContainer.addAll(lcResourceHistMapping);
	}

	// 最近的一次历史数据表格
	public Table buildOldTable() {
		oldTable = new Table();
		oldTable.addStyleName("erp-table erp-table-striped");
		oldTable.setWidth("100%");
		lcResourceHistMappingContainer = new BeanItemContainer<LcResourceHistMapping>(LcResourceHistMapping.class);
		oldTable.setContainerDataSource(lcResourceHistMappingContainer);

		oldTable.setColumnHeader("contractRef", StringConstants.RESOURCE_REF);
		oldTable.setColumnHeader("quantity", "Total Quantity");
		oldTable.setColumnHeader("allquantity", "Quantity");
		oldTable.setColumnHeader("price", "Provisional Price");
		oldTable.setColumnHeader("ppCalculation", "Provisional Price Calculation");

		oldTable.addGeneratedColumn("contractRef", new ColumnGenerator() { // or
																			// instead
																			// of
																			// "Action"
																			// you
																			// can
																			// add
																			// ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceHistMapping elementData = (LcResourceHistMapping) itemId;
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

		oldTable.addGeneratedColumn("quantity", new ColumnGenerator() { // or
																		// instead
																		// of
																		// "Action"
																		// you
																		// can
																		// add
																		// ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DecimalFormat df = new DecimalFormat("###,###,##0.00");
				LcResourceHistMapping elementData = (LcResourceHistMapping) itemId;
				return new Label(df.format(elementData.getResource().getQuantity()));

			}
		});

		oldTable.addGeneratedColumn("allquantity", new ColumnGenerator() { // or
																			// instead
																			// of
																			// "Action"
																			// you
																			// can
																			// add
																			// ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceHistMapping elementData = (LcResourceHistMapping) itemId;
				DecimalFormat df = new DecimalFormat("###,###,##0.00");
				StringBuffer sb = new StringBuffer();
				sb.append(df.format(elementData.getQunatity()));
				if (elementData.getPositiveTolerance() != null)
					sb.append(" ").append("+").append(NumberUtils.doubleToString(elementData.getPositiveTolerance()))
							.append("%");
				if (elementData.getNegativeTolerance() != null)
					sb.append(elementData.getPositiveTolerance() == null ? " " : "/").append("-")
							.append(NumberUtils.doubleToString(elementData.getNegativeTolerance())).append("%");

				return new Label(sb.toString());

			}
		});

		oldTable.addGeneratedColumn("price", new ColumnGenerator() { // or
																		// instead
																		// of
																		// "Action"
																		// you
																		// can
																		// add
																		// ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceHistMapping elementData = (LcResourceHistMapping) itemId;
				return new Label(
						elementData.getAmount() == null ? null : NumberUtils.doubleToString(elementData.getAmount()));

			}
		});

		oldTable.addGeneratedColumn("ppCalculation", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceHistMapping elementData = (LcResourceHistMapping) itemId;
				return new Label(elementData.getProvisionalPriceCalculation());

			}
		});

		oldTable.setVisibleColumns("contractRef", "quantity", "allquantity", "price", "ppCalculation");
		oldTable.setPageLength(table.getItemIds().size());
		return oldTable;

	}

}
