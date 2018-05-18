package com.bpt.ui.view.physical.Contract.LC;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.ContractEventFile;
import com.bpt.entity.LcResourceHistMapping;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.LetterofcreditHist;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.FtpService;
import com.bpt.service.LCResourceHistService;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.physical.Contract.LC.template.CHICHESTER_LC;
import com.bpt.ui.view.physical.Contract.LC.template.ImportApproval;
import com.bpt.ui.view.physical.Contract.LC.template.LCApplication;
import com.bpt.ui.view.physical.Contract.LC.template.LCExcelTemplate;
import com.bpt.util.DownloaderUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.bpt.util.downloader.StreamSourceAsWordTemplate;
import com.constant.CompanyEnum;
import com.constant.StringConstants;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.UI;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class AmendLcInfoCard extends CustomComponent {

	private Label ImportedLabel;
	private Label RequestDateLabel;
	private Label StatusLabel;
	private Label SightUsanceLabel;
	private Label LCTypeLabel;
	private Label ApplicationRuleLabel;
	private Label settlementTimesLabel;
	private Label ApplicantLabel;
	private Label BeneficiaryLabel;
	private Label ReImbursementLabel;
	private Label IssuingBankLabel;
	private Label AdvisingBankLabel;
	private Label NegotiatingBankLabel;
	// private Label AvailableByLabel;
	private Label LCDateLabel;
	private Label ExpiryDateLabel;
	private Label PlaceOfExpiryLabel;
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
	private Label LCReferenceLabel;
	private Label LCDescLabel;
	// private Label costDetailLabel;
	private Label LatestShipmentDateLabel;
	private Label LatestOpenDateLabel;
	private Label ActualLCExpiryDateValue;
	private Table table;
	private BeanItemContainer<LcResourceMapping> LcResourceMappingContainer;
	private Button lcApplicationDownload;
	private Button importApprovalDownload;
	private CssLayout downloadLayout;

	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractEventFileService contractEventFileService;
	@Autowired
	private LCResourceHistService lCResourceHistService;
	@Autowired
	private FtpService ftpService;

	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private Table fileTable;

	public void initData(LetterofcreditHist letterofcreditHist) {
		Letterofcredit letterofcredit = buildLetterofcredit(letterofcreditHist);
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		DecimalFormat df = new DecimalFormat("#.00");

		ImportedLabel.setValue(letterofcredit.getImported());
		if (letterofcredit.getRequestDate() != null)
			RequestDateLabel.setValue(sdf.format(letterofcredit.getRequestDate()));

		String statusName = letterofcredit.getStatus().getName();
		Integer editTimes = letterofcredit.getEditTimes();
		if (editTimes > 0) {
			statusName += " (Edited)";
			StatusLabel.addStyleName("erp-txt-red");
		}
		StatusLabel.setValue(statusName);

		SightUsanceLabel.setValue(letterofcredit.getSightUsance());
		if (letterofcredit.getLcType() != null)
			LCTypeLabel.setValue(letterofcredit.getLcType().getName());
		if (letterofcredit.getApplicationRule() != null)
			ApplicationRuleLabel.setValue(letterofcredit.getApplicationRule().getName());
		if (letterofcredit.getSettlementTimes() != null)
			settlementTimesLabel.setValue(letterofcredit.getSettlementTimes().getName());
		if (letterofcredit.getApplicant() != null)
			ApplicantLabel.setValue(letterofcredit.getApplicant().getCompanyCode());
		if (letterofcredit.getCounterparty() != null)
			BeneficiaryLabel.setValue(letterofcredit.getCounterparty().getCompanyCode());
		ReImbursementLabel.setValue(letterofcredit.getReImbursement());
		if (letterofcredit.getIssueBank() != null)
			IssuingBankLabel.setValue(letterofcredit.getIssueBank().getCompanyCode());
		if (letterofcredit.getAdvisingBank() != null)
			AdvisingBankLabel.setValue(letterofcredit.getAdvisingBank().getCompanyCode());
		if (letterofcredit.getNegotiatingBank() != null)
			NegotiatingBankLabel.setValue(letterofcredit.getNegotiatingBank().getCompanyCode());
		if (letterofcredit.getAvailableByBank() != null)
			LatestOpenDateLabel.setValue(letterofcredit.getAvailableByBank().getName());
		if (letterofcredit.getLcDate() != null)
			LCDateLabel.setValue(sdf.format(letterofcredit.getLcDate()));
		if (letterofcredit.getLcCurrency() != null)
			LCCurrencyLabel.setValue(letterofcredit.getLcCurrency().getName());
		// if (letterofcredit.getExpiryDate() != null) {
		// ExpiryDateLabel.setValue(sdf.format(letterofcredit.getExpiryDate()));
		if (!StringUtils.isTrimEmpty(letterofcredit.getExpiryDateDesc()))
			ExpiryDateLabel.setValue(letterofcredit.getExpiryDateDesc());
		if (letterofcredit.getPlaceOfExpiry() != null)
			PlaceOfExpiryLabel.setValue(letterofcredit.getPlaceOfExpiry().getName());
		if (letterofcredit.getLcAmount() != null) {
			LCAmountLabel.setValue(df.format(letterofcredit.getLcAmount()));
		}
		if (letterofcredit.getUsanceDays() != null)
			UsanceDaysLabel.setValue(letterofcredit.getUsanceDays().toString());

		if (letterofcredit.getPositiveTolerance() != null)
			PositiveToleranceLabel.setValue(NumberUtils.bigDecimalToString(letterofcredit.getPositiveTolerance()));

		if (letterofcredit.getNegativeTolerance() != null)
			NegativeToleranceLabel.setValue(NumberUtils.bigDecimalToString(letterofcredit.getNegativeTolerance()));

		if (letterofcredit.getDocPresentationDays() != null)
			DocPresentationDaysLabel.setValue(letterofcredit.getDocPresentationDays().toString());

		PresentationLabel.setValue(letterofcredit.getPresentation());

		if (letterofcredit.getPresentationBasis() != null)
			PresentationBasisLabel.setValue(letterofcredit.getPresentationBasis().getName());
		PartialShipmentAllowedLabel.setValue(letterofcredit.getPartialShipmentAllowed());

		TranshipmentAllowedLabel.setValue(letterofcredit.getTranshipmentAllowed());

		LCAmountCalculationLabel.setValue(letterofcredit.getLcAmountCalculation());
		AnnualInterestRateLabel.setValue(NumberUtils.bigDecimalToString(letterofcredit.getAnnualInterestRate()));
		LCReferenceLabel.setValue(letterofcredit.getLcReference());
		LCDescLabel.setValue(letterofcredit.getLcShortDesc());
		if (letterofcredit.getLatestShipmentDate() != null)
			LatestShipmentDateLabel.setValue(sdf.format(letterofcredit.getLatestShipmentDate()));
		if (letterofcredit.getActualLCExpiryDate() != null)
			ActualLCExpiryDateValue.setValue(sdf.format(letterofcredit.getActualLCExpiryDate()));
		//
		List<LcResourceMapping> LcResourceMappingList = buildAmendLcResourceMapping(letterofcreditHist);
		LcResourceMappingContainer.removeAllItems();
		LcResourceMappingContainer.addAll(LcResourceMappingList);

		LCApplication lcApplication = context.getBean(LCApplication.class);

		LCExcelTemplate lcApplicationTemplate = context.getBean(LCExcelTemplate.class);
		// 根据合同数据以及模板文件，进行初始化
		lcApplicationTemplate.initData(lcApplication.getConfig(letterofcredit), "LC_Application.xlsx");

		StreamResource lcApplicationResource = new StreamResource(lcApplicationTemplate, "LC_Application.xlsx");
		FileDownloader lcApplicationDownloader = new FileDownloader(lcApplicationResource);
		lcApplicationDownloader.extend(lcApplicationDownload);

		StreamSourceAsWordTemplate wordTemplate = context.getBean(StreamSourceAsWordTemplate.class);
		ImportApproval importApproval = context.getBean(ImportApproval.class);
		
		// 根据合同数据以及模板文件，进行初始化
		wordTemplate.initData(importApproval.getConfig(letterofcredit), StringConstants.ImportApprovalWordTemplateName);

		String lcRef = StringUtils.isTrimEmpty(letterofcredit.getLcReference()) ? "" : letterofcredit.getLcReference() + " ";
		DownloaderUtil importApprovalDownloader = new DownloaderUtil(wordTemplate,
				lcRef + "Import_Approval.docx");
		importApprovalDownloader.extend(importApprovalDownload);

		List<ContractEventFile> contractEventFileListt = contractEventFileService
				.findByEventLinkTypeAndEventLinkId("LC", letterofcredit.getId());

		contractEventFileList.clear();
		for (ContractEventFile contractEventFile : contractEventFileListt) {
			contractEventFileList.add(contractEventFile);
		}

		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileListt);
		
		// ERP-407
		if (letterofcredit.getCounterparty() != null 
				&& StringUtils.equals(letterofcredit.getCounterparty().getCompanyCode(), CompanyEnum.getInstance().CHICHESTER.getCode())) {
			// 这个摸版只限于LC Beneficiary CHICHESTER METALS PTY LTD。可以让选择 3种开证方式 1. 固定价  2. 指数价不含二次   3.指数价含二次
			CHICHESTER_LC lc_CHICHESTER = context.getBean(CHICHESTER_LC.class);
			
			CssLayout chichesterLayout = new CssLayout();
			downloadLayout.addComponent(chichesterLayout);
			chichesterLayout.addStyleName("erp-pull-right erp-mr-5");
			
			ComboBox issuingMethod = new ComboBox();
			downloadLayout.addComponent(issuingMethod);
			issuingMethod.addStyleName("erp-pull-right");
			
			issuingMethod.setItemCaptionMode(ItemCaptionMode.EXPLICIT);
			
			// 指数价不含二次
			issuingMethod.addItem("95 pct CFR");
			issuingMethod.setItemCaption("95 pct CFR", "95 pct of the CFR shipment value");
			
			Button download_95_CFR = new Button("Download :CHICHESTER LC");
			chichesterLayout.addComponent(download_95_CFR);
			download_95_CFR.addStyleName("erp-btn erp-primary");
			
			StreamSourceAsWordTemplate wordTemplate_95_CFR = context.getBean(StreamSourceAsWordTemplate.class);
			wordTemplate_95_CFR.initData(lc_CHICHESTER.getConfig(letterofcredit), StringConstants.CHICHESTER_LC_95_PCT_CER);

			DownloaderUtil downloader_95_CFR = new DownloaderUtil(wordTemplate_95_CFR,"CHICHESTER LC 95 pct CFR.docx");
			downloader_95_CFR.extend(download_95_CFR);
			
			// 指数价含二次
			issuingMethod.addItem("95 pct");
			issuingMethod.setItemCaption("95 pct", "95 pct of the shipment value");
			
			Button download_95 = new Button("Download :CHICHESTER LC");
			download_95.addStyleName("erp-btn erp-primary");
			
			StreamSourceAsWordTemplate wordTemplate_95 = context.getBean(StreamSourceAsWordTemplate.class);
			wordTemplate_95.initData(lc_CHICHESTER.getConfig(letterofcredit), StringConstants.CHICHESTER_LC_95_PCT);

			DownloaderUtil downloader_95 = new DownloaderUtil(wordTemplate_95, "CHICHESTER LC 95 pct.docx");
			downloader_95.extend(download_95);
			
			// 固定价
			issuingMethod.addItem("100 pct");
			issuingMethod.setItemCaption("100 pct", "100 pct of the shipment value");
			
			Button download_100 = new Button("Download :CHICHESTER LC");
			download_100.addStyleName("erp-btn erp-primary");
			
			StreamSourceAsWordTemplate wordTemplate_100 = context.getBean(StreamSourceAsWordTemplate.class);
			wordTemplate_100.initData(lc_CHICHESTER.getConfig(letterofcredit), StringConstants.CHICHESTER_LC_100_PCT);

			DownloaderUtil downloader_100 = new DownloaderUtil(wordTemplate_100, lcRef + "CHICHESTER LC 100 pct.docx");
			downloader_100.extend(download_100);
			
			issuingMethod.addValueChangeListener(e -> {
				chichesterLayout.removeAllComponents();

				if (issuingMethod.getValue() != null) {
					if (StringUtils.equals((String) issuingMethod.getValue(), "95 pct CFR"))
						chichesterLayout.addComponent(download_95_CFR);
					else if (StringUtils.equals((String) issuingMethod.getValue(), "95 pct"))
						chichesterLayout.addComponent(download_95);
					else if (StringUtils.equals((String) issuingMethod.getValue(), "100 pct"))
						chichesterLayout.addComponent(download_100);
				}
			});
			
			issuingMethod.select("95 pct CFR");
		}
	}

	private List<LcResourceMapping> buildAmendLcResourceMapping(LetterofcreditHist letterofcreditHist) {
		List<LcResourceMapping> mappings = new ArrayList<>();
		List<LcResourceHistMapping> lcResourceHistMappings = lCResourceHistService
				.findByLetterofcreditHist(letterofcreditHist);
		for (LcResourceHistMapping lcResourceHistMapping : lcResourceHistMappings) {
			mappings.add(buildLcResourceMapping(lcResourceHistMapping));
		}

		return mappings;
	}

	private LcResourceMapping buildLcResourceMapping(LcResourceHistMapping lcResourceHistMapping) {
		LcResourceMapping mapping = new LcResourceMapping();
		mapping.setId(lcResourceHistMapping.getId());
		mapping.setAmount(lcResourceHistMapping.getAmount());
		mapping.setLatestShipmentDate(lcResourceHistMapping.getLatestShipmentDate());
		mapping.setNegativeTolerance(lcResourceHistMapping.getNegativeTolerance());
		mapping.setPositiveTolerance(lcResourceHistMapping.getPositiveTolerance());
		mapping.setProvisionalPriceCalculation(lcResourceHistMapping.getProvisionalPriceCalculation());
		mapping.setQunatity(lcResourceHistMapping.getQunatity());
		mapping.setResource(lcResourceHistMapping.getResource());
		return mapping;
	}

	@PostConstruct
	private void initUI() {

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setSizeFull();

		mainLayout.setSpacing(true);
		setCompositionRoot(mainLayout);

		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 11);
		gridLayout.addStyleName("erp-form-view");
		mainLayout.addComponents(gridLayout);
		// gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		// gridLayout.setHeight("400");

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

		Label settlementTimes = new Label(StringConstants.Settlement_Times);
		settlementTimes.addStyleName("erp-control-label");
		settlementTimesLabel = new Label();
		settlementTimesLabel.addStyleName("erp-form-control");

		Label Applicant = new Label(StringConstants.Applicant);
		Applicant.addStyleName("erp-control-label");
		ApplicantLabel = new Label();
		ApplicantLabel.addStyleName("erp-form-control");

		Label Beneficiary = new Label(StringConstants.Beneficiary);
		Beneficiary.addStyleName("erp-control-label");
		BeneficiaryLabel = new Label();
		BeneficiaryLabel.addStyleName("erp-form-control");

		Label ReImbursement = new Label(StringConstants.TT_Reimbursement_Allowed);
		ReImbursement.addStyleName("erp-control-label erp-verticalAlign-top");
		ReImbursementLabel = new Label();
		ReImbursementLabel.addStyleName("erp-form-control");

		Label AdvisingBank = new Label(StringConstants.Advising_Bank);
		AdvisingBank.addStyleName("erp-control-label");
		AdvisingBankLabel = new Label();
		AdvisingBankLabel.addStyleName("erp-form-control");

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

		HorizontalLayout LCAmountLayout = new HorizontalLayout();

		Label LCAmount = new Label(StringConstants.LC_Amount);
		LCAmount.addStyleName("erp-control-label");
		LCAmountLabel = new Label();
		LCAmountLabel.addStyleName("erp-form-control");
		LCAmountLayout.addComponent(LCAmountLabel);

		Label plus = new Label(" +");
		plus.addStyleName("erp-form-control");
		LCAmountLayout.addComponent(plus);

		// Label PositiveTolerance = new Label("Amount Positive Tolerance %");
		// PositiveTolerance.addStyleName("erp-control-label");
		PositiveToleranceLabel = new Label();
		PositiveToleranceLabel.addStyleName("erp-form-control");
		LCAmountLayout.addComponent(PositiveToleranceLabel);

		Label symbol = new Label("%/-");
		symbol.addStyleName("erp-form-control");
		LCAmountLayout.addComponent(symbol);

		// Label NegativeTolerance = new Label("Amount Negative Tolerance %");
		// NegativeTolerance.addStyleName("erp-control-label");
		NegativeToleranceLabel = new Label();
		NegativeToleranceLabel.addStyleName("erp-form-control");
		LCAmountLayout.addComponent(NegativeToleranceLabel);

		Label percent = new Label("%");
		percent.addStyleName("erp-form-control");
		LCAmountLayout.addComponent(percent);

		Label LCAmountCalculation = new Label(StringConstants.LC_Amount_Calculation);
		LCAmountCalculation.addStyleName("erp-control-label");
		LCAmountCalculation.setSizeUndefined();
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
		AnnualInterestRate.addStyleName("erp-control-label erp-verticalAlign-top");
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
		gridLayout.addComponent(ApplicationRuleLabel, 3, 1);
		gridLayout.addComponent(settlementTimes, 4, 1);
		gridLayout.addComponent(settlementTimesLabel, 5, 1);

		gridLayout.addComponent(Applicant, 0, 2);
		gridLayout.addComponent(ApplicantLabel, 1, 2);
		gridLayout.addComponent(Beneficiary, 2, 2);
		gridLayout.addComponent(BeneficiaryLabel, 3, 2);
		gridLayout.addComponent(ReImbursement, 4, 2);
		gridLayout.addComponent(ReImbursementLabel, 5, 2);

		gridLayout.addComponent(AdvisingBank, 0, 3);
		gridLayout.addComponent(AdvisingBankLabel, 1, 3);
		gridLayout.addComponent(NegotiatingBank, 2, 3);
		gridLayout.addComponent(NegotiatingBankLabel, 3, 3);
		gridLayout.addComponent(AvailableBy, 4, 3);
		gridLayout.addComponent(LatestOpenDateLabel, 5, 3);

		gridLayout.addComponent(ExpiryDate, 0, 4);
		gridLayout.addComponent(ExpiryDateLabel, 1, 4);
		gridLayout.addComponent(PlaceOfExpiry, 2, 4);
		gridLayout.addComponent(PlaceOfExpiryLabel, 3, 4, 5, 4);

		gridLayout.addComponent(LCAmount, 0, 5);
		gridLayout.addComponent(LCAmountLayout, 1, 5, 5, 5);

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

		// 表单布局
		GridLayout financeGrid = new GridLayout(6, 3);
		financeGrid.addStyleName("erp-form-view");
		mainLayout.addComponents(financeGrid);
		// financeGrid.setSpacing(true);
		financeGrid.setWidth("100%");

		Label LCReference = new Label(StringConstants.LC_No);
		LCReference.addStyleName("erp-control-label");
		LCReferenceLabel = new Label();
		LCReferenceLabel.addStyleName("erp-form-control");

		Label LCDesc = new Label(StringConstants.LC_SHORT_DESC);
		LCDesc.addStyleName("erp-control-label");
		LCDescLabel = new Label();
		LCDescLabel.addStyleName("erp-form-control");

		Label actualLCExpiryDate = new Label(StringConstants.Actual_LC_Expiry_Date);
		actualLCExpiryDate.addStyleName("erp-control-label");
		ActualLCExpiryDateValue = new Label();
		ActualLCExpiryDateValue.addStyleName("erp-form-control");

		Label LCType = new Label(StringConstants.LC_Type);
		LCType.addStyleName("erp-control-label");
		LCTypeLabel = new Label();
		LCTypeLabel.addStyleName("erp-form-control");

		Label IssuingBank = new Label(StringConstants.Issuing_Bank);
		IssuingBank.addStyleName("erp-control-label");
		IssuingBankLabel = new Label();
		IssuingBankLabel.addStyleName("erp-form-control");

		Label LCDate = new Label(StringConstants.Date_of_Issue);
		LCDate.addStyleName("erp-control-label");
		LCDateLabel = new Label();
		LCDateLabel.addStyleName("erp-form-control");

		financeGrid.addComponent(LCReference, 0, 0);
		financeGrid.addComponent(LCReferenceLabel, 1, 0);
		financeGrid.addComponent(LCDesc, 2, 0);
		financeGrid.addComponent(LCDescLabel, 3, 0);
		financeGrid.addComponent(actualLCExpiryDate, 4, 0);
		financeGrid.addComponent(ActualLCExpiryDateValue, 5, 0);

		financeGrid.addComponent(LCType, 0, 1);
		financeGrid.addComponent(LCTypeLabel, 1, 1);
		financeGrid.addComponent(IssuingBank, 2, 1);
		financeGrid.addComponent(IssuingBankLabel, 3, 1);
		financeGrid.addComponent(LCDate, 4, 1);
		financeGrid.addComponent(LCDateLabel, 5, 1);

		// 附件表格布局
		VerticalLayout tableLayout = buildFile();
		mainLayout.addComponents(tableLayout);

		// 下载布局
		downloadLayout = new CssLayout();
		downloadLayout.setSizeFull();
		mainLayout.addComponent(downloadLayout);
		
		CssLayout actionLayout = new CssLayout();
		downloadLayout.addComponent(actionLayout);
		actionLayout.addStyleName("erp-pull-right");
		
		lcApplicationDownload = new Button("Download : LC Application");
		lcApplicationDownload.setVisible(false);
		actionLayout.addComponent(lcApplicationDownload);
		lcApplicationDownload.addStyleName("erp-btn erp-primary erp-mr-5");

		importApprovalDownload = new Button("Download : Import Approval");
		importApprovalDownload.setVisible(false);
		actionLayout.addComponent(importApprovalDownload);
		importApprovalDownload.addStyleName("erp-btn erp-primary erp-ml-5");

	}

	private Table buildTable() {
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");
		LcResourceMappingContainer = new BeanItemContainer<LcResourceMapping>(LcResourceMapping.class);
		table.setContainerDataSource(LcResourceMappingContainer);

		table.setColumnHeader("resourceRef", "Resource Ref");
		table.setColumnHeader("quantity", "Total Quantity");
		table.setColumnHeader("allquantity", "Quantity");
		table.setColumnHeader("price", "Provisional Price");
		table.setColumnHeader("ppCalculation", "Provisional Price Calculation");

		table.addGeneratedColumn("resourceRef", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				return new Label(elementData.getResource().getResourceRef());

			}
		});

		table.addGeneratedColumn("quantity", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				return new Label(NumberUtils.bigDecimalToString(elementData.getResource().getQuantity()));

			}
		});

		table.addGeneratedColumn("allquantity", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;

				StringBuffer sb = new StringBuffer();
				sb.append(NumberUtils.bigDecimalToString(elementData.getQunatity()));
				if (elementData.getPositiveTolerance() != null)
					sb.append(" ").append("+")
							.append(NumberUtils.bigDecimalToString(elementData.getPositiveTolerance())).append("%");
				if (elementData.getNegativeTolerance() != null)
					sb.append(elementData.getPositiveTolerance() == null ? " " : "/").append("-")
							.append(NumberUtils.bigDecimalToString(elementData.getNegativeTolerance())).append("%");

				return new Label(sb.toString());

			}
		});

		table.addGeneratedColumn("price", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				return new Label(NumberUtils.bigDecimalToString(elementData.getProvisionalPrice()));

			}
		});

		table.addGeneratedColumn("ppCalculation", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				return new Label(elementData.getProvisionalPriceCalculation());

			}
		});

		table.setVisibleColumns("resourceRef", "quantity", "allquantity", "price", "ppCalculation");
		table.setPageLength(table.getItemIds().size());

		return table;
	}

	// 附件布局
	private VerticalLayout buildFile() {
		VerticalLayout filelayout = new VerticalLayout();
		Label attachLabel = new Label(StringConstants.Attachment_upload);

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
				operationLayout.addComponent(downloadButton);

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

		filelayout.addComponents(attachLabel, fileTable);
		// 附件类型

		return filelayout;

	}

	private Letterofcredit buildLetterofcredit(LetterofcreditHist letterofcreditHist) {
		Letterofcredit lc = new Letterofcredit();

		lc.setId(letterofcreditHist.getLc().getId());
		lc.setCounterparty(letterofcreditHist.getCounterparty());
		lc.setEffectiveDate(letterofcreditHist.getEffectiveDate());
		lc.setExpiryDate(letterofcreditHist.getExpiryDate());
		lc.setRequestDate(letterofcreditHist.getRequestDate());
		lc.setIssueBank(letterofcreditHist.getIssueBank());
		lc.setLcAmount(letterofcreditHist.getLcAmount());
		lc.setLcCurrency(letterofcreditHist.getLcCurrency());
		lc.setLcDate(letterofcreditHist.getLcDate());
		lc.setLcReference(letterofcreditHist.getLcReference());
		lc.setLcShortDesc(letterofcreditHist.getLcShortDesc());
		lc.setLcType(letterofcreditHist.getLcType());
		lc.setStatus(letterofcreditHist.getStatus());
		lc.setLegalEntity(letterofcreditHist.getLegalEntity());
		lc.setTag(letterofcreditHist.getTag());
		lc.setDocCredit(letterofcreditHist.getDocCredit());
		lc.setSightUsance(letterofcreditHist.getSightUsance());
		lc.setBackToBack(letterofcreditHist.getBackToBack());
		lc.setRedClause(letterofcreditHist.getRedClause());
		lc.setImported(letterofcreditHist.getImported());
		lc.setFormOfCredit(letterofcreditHist.getFormOfCredit());
		lc.setApplicant(letterofcreditHist.getApplicant());
		lc.setApplicationRule(letterofcreditHist.getApplicationRule());
		lc.setReImbursement(letterofcreditHist.getReImbursement());
		lc.setDayType(letterofcreditHist.getDayType());
		lc.setHolidayType(letterofcreditHist.getHolidayType());
		lc.setRevolvingLC(letterofcreditHist.getRevolvingLC());
		lc.setExternalRef(letterofcreditHist.getExternalRef());
		lc.setConfirmingBank(letterofcreditHist.getConfirmingBank());
		lc.setAdvisingBank(letterofcreditHist.getAdvisingBank());
		lc.setReimbursingBank(letterofcreditHist.getReimbursingBank());
		lc.setNegotiatingBank(letterofcreditHist.getNegotiatingBank());
		lc.setAvailableBy(letterofcreditHist.getAvailableBy());
		lc.setPaymentAssured(letterofcreditHist.getPaymentAssured());
		lc.setUsanceDays(letterofcreditHist.getUsanceDays());
		lc.setRedClauseAmount(letterofcreditHist.getRedClauseAmount());
		lc.setPositiveTolerance(letterofcreditHist.getPositiveTolerance());
		lc.setNegativeTolerance(letterofcreditHist.getNegativeTolerance());
		lc.setDocPresentationDays(letterofcreditHist.getDocPresentationDays());
		lc.setPresentation(letterofcreditHist.getPresentation());
		lc.setPresentationBasis(letterofcreditHist.getPresentationBasis());
		lc.setPartialShipmentAllowed(letterofcreditHist.getPartialShipmentAllowed());
		lc.setTranshipmentAllowed(letterofcreditHist.getTranshipmentAllowed());
		lc.setChargesAccount(letterofcreditHist.getChargesAccount());
		lc.setCreateBy(letterofcreditHist.getCreateBy());
		lc.setCreateTime(letterofcreditHist.getCreateTime());
		lc.setUpdateBy(letterofcreditHist.getUpdateBy());
		lc.setUpdateTime(letterofcreditHist.getUpdateTime());
		lc.setLcAmountCalculation(letterofcreditHist.getLcAmountCalculation());
		lc.setAnnualInterestRate(letterofcreditHist.getAnnualInterestRate());
		lc.setPlaceOfExpiry(letterofcreditHist.getPlaceOfExpiry());
		lc.setLatestOpenDate(letterofcreditHist.getLatestOpenDate());
		lc.setLatestShipmentDate(letterofcreditHist.getLatestShipmentDate());
		lc.setExpiryDateDesc(letterofcreditHist.getExpiryDateDesc());
		lc.setDueDate(letterofcreditHist.getDueDate());
		lc.setDocReciveDate(letterofcreditHist.getDocReciveDate());
		lc.setActualLCExpiryDate(letterofcreditHist.getActualLCExpiryDate());
		lc.setAvailableByBank(letterofcreditHist.getAvailableByBank());
		;
		lc.setEditTimes(letterofcreditHist.getEditTimes());

		return lc;
	}

}
