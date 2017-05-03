package com.bpt.activiti.view;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.LCResourceService;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
@Component
@UIScope
public class LCApproveView extends CustomComponent {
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
	private Label AvailableByLabel;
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
	private Label costDetailLabel;
	private Label LatestShipmentDateLabel;
	private Table table;
	private BeanItemContainer<LcResourceMapping> LcResourceMappingContainer;
	@Autowired
	private LCResourceService lcResourceService;

	public LCApproveView(@Autowired ApplicationContext context) {
		super(); // Set window caption
		lcResourceService=context.getBean(LCResourceService.class);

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
		mainLayout.addComponents(gridLayout);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		Label Imported = new Label(StringConstants.Import_Export);
		ImportedLabel = new Label();

		Label RequestDate = new Label(StringConstants.Request_Date);
		RequestDateLabel = new Label();

		Label Status = new Label(StringConstants.Lc_status);
		StatusLabel = new Label();

		Label SightUsance = new Label(StringConstants.Sight_Usance);
		SightUsanceLabel = new Label();

		Label ApplicationRule = new Label(StringConstants.Applicable_Rule);
		ApplicationRuleLabel = new Label();

		Label settlementTimes = new Label(StringConstants.Settlement_Times);
		settlementTimesLabel = new Label();

		Label Applicant = new Label(StringConstants.Applicant);
		ApplicantLabel = new Label();

		Label Beneficiary = new Label(StringConstants.Beneficiary);
		BeneficiaryLabel = new Label();

		Label ReImbursement = new Label(StringConstants.TT_Reimbursement_Allowed);
		ReImbursementLabel = new Label();

		Label AdvisingBank = new Label(StringConstants.Advising_Bank);
		AdvisingBankLabel = new Label();

		Label NegotiatingBank = new Label(StringConstants.Negotiating_Bank);
		NegotiatingBankLabel = new Label();

		Label AvailableBy = new Label(StringConstants.Available_By);
		AvailableByLabel = new Label();

		Label ExpiryDate = new Label(StringConstants.Date_of_Expiry);
		ExpiryDateLabel = new Label();

		Label PlaceOfExpiry = new Label(StringConstants.Place_of_Expiry);
		PlaceOfExpiryLabel = new Label();

		HorizontalLayout LCAmountLayout = new HorizontalLayout();

		Label LCAmount = new Label(StringConstants.LC_Amount);
		LCAmountLabel = new Label();

		Label PositiveTolerance = new Label(StringConstants.APT);
		PositiveToleranceLabel = new Label();

		Label NegativeTolerance = new Label(StringConstants.ANT);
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

		Label LCAmountCalculation = new Label(StringConstants.LC_Amount_Calculation);
		LCAmountCalculationLabel = new Label();

		Label LCCurrency = new Label(StringConstants.LC_Currency);
		LCCurrencyLabel = new Label();

		Label UsanceDays = new Label(StringConstants.Usance_Days);
		UsanceDaysLabel = new Label();

		Label AnnualInterestRate = new Label(StringConstants.UIRPA);
		AnnualInterestRateLabel = new Label();

		Label DocPresentationDays = new Label(StringConstants.Presentation);
		DocPresentationDaysLabel = new Label();

		Label Presentation = new Label(StringConstants.Presentation_Days);
		PresentationLabel = new Label();

		Label PresentationBasis = new Label(StringConstants.Presentation_Basis);
		PresentationBasisLabel = new Label();

		Label PartialShipmentAllowed = new Label(StringConstants.Partial_Shipment_Allowed);
		PartialShipmentAllowedLabel = new Label();

		Label TranshipmentAllowed = new Label(StringConstants.Transhipment_Allowed);
		TranshipmentAllowedLabel = new Label();

		Label LatestShipmentDate = new Label(StringConstants.Latest_Shipment_Date);
		LatestShipmentDateLabel = new Label();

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
		gridLayout.addComponent(AvailableByLabel, 5, 3);

		gridLayout.addComponent(ExpiryDate, 0, 4);
		gridLayout.addComponent(ExpiryDateLabel, 1, 4);
		gridLayout.addComponent(PlaceOfExpiry, 2, 4);
		gridLayout.addComponent(PlaceOfExpiryLabel, 3, 4);

		gridLayout.addComponent(LCAmount, 0, 5);
		gridLayout.addComponent(LCAmountLayout, 1, 5, 3, 5);

		gridLayout.addComponent(LCAmountCalculation, 0, 6);
		gridLayout.addComponent(LCAmountCalculationLabel, 1, 6);
		gridLayout.addComponent(LCCurrency, 2, 6);
		gridLayout.addComponent(LCCurrencyLabel, 3, 6);

		gridLayout.addComponent(UsanceDays, 0, 7);
		gridLayout.addComponent(UsanceDaysLabel, 1, 7);
		gridLayout.addComponent(AnnualInterestRate, 2, 7);
		gridLayout.addComponent(AnnualInterestRateLabel, 3, 7);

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
		mainLayout.addComponents(financeGrid);
		financeGrid.setSpacing(true);
		financeGrid.setWidth("100%");

		Label LCReference = new Label(StringConstants.LC_Reference);
		LCReferenceLabel = new Label();

		Label LCDesc = new Label(StringConstants.LC_SHORT_DESC);
		LCDescLabel = new Label();

		Label LCType = new Label(StringConstants.LC_Type);
		LCTypeLabel = new Label();

		Label IssuingBank = new Label(StringConstants.Issuing_Bank);
		IssuingBankLabel = new Label();

		Label LCDate = new Label(StringConstants.Date_of_Issue);
		LCDateLabel = new Label();

		financeGrid.addComponent(LCReference, 0, 0);
		financeGrid.addComponent(LCReferenceLabel, 1, 0);
		financeGrid.addComponent(LCDesc, 2, 0);
		financeGrid.addComponent(LCDescLabel, 3, 0);

		financeGrid.addComponent(LCType, 0, 1);
		financeGrid.addComponent(LCTypeLabel, 1, 1);
		financeGrid.addComponent(IssuingBank, 2, 1);
		financeGrid.addComponent(IssuingBankLabel, 3, 1);
		financeGrid.addComponent(LCDate, 4, 1);
		financeGrid.addComponent(LCDateLabel, 5, 1);
	}

	private Table buildTable() {
		table = new Table();
		table.setWidth("100%");
		LcResourceMappingContainer = new BeanItemContainer<LcResourceMapping>(LcResourceMapping.class);
		table.setContainerDataSource(LcResourceMappingContainer);

		table.setColumnHeader("contractRef",StringConstants.CONTRACT_REFERENCE);
		//		table.setColumnHeader("resourceRef","Resource Ref");
		table.setColumnHeader("quantity",StringConstants.Total_Quantity);
		table.setColumnHeader("allquantity",StringConstants.QUANTITY);
		table.setColumnHeader("price",StringConstants.Provisional_Price);
		table.setColumnHeader("ppCalculation",StringConstants.PPC);
		//		table.setColumnHeader("totalamount","Total Amount");
		//		table.setColumnHeader("latestShipmentDate","Latest Shipment Date");

		table.addGeneratedColumn("contractRef", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				return new Label(elementData.getResource().getContract().getContractId());

			}
		});

		/*		table.addGeneratedColumn("resourceRef", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	LcResourceMapping elementData = (LcResourceMapping) itemId;
	    		return new Label(elementData.getResource().getResourceRef());

		    }
		});
		 */		
		table.addGeneratedColumn("quantity", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				return new Label(NumberUtils.doubleToString(elementData.getResource().getQuantity()));

			}
		});

		table.addGeneratedColumn("allquantity", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;

				StringBuffer sb = new StringBuffer();
				sb.append(NumberUtils.doubleToString(elementData.getQunatity()));
				if (elementData.getPositiveTolerance() != null)
					sb.append(" ")
					.append("+").append(NumberUtils.doubleToString(elementData.getPositiveTolerance())).append("%");
				if (elementData.getNegativeTolerance() != null)
					sb.append(elementData.getPositiveTolerance() == null ? " " : "/")
					.append("-").append(NumberUtils.doubleToString(elementData.getNegativeTolerance())).append("%");

				return new Label(sb.toString());

			}
		});

		table.addGeneratedColumn("price", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				return new Label(NumberUtils.doubleToString(elementData.getAmount()));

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

		/*		table.addGeneratedColumn("totalamount", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	LcResourceMapping elementData = (LcResourceMapping) itemId;
		    		Double totalAmount = elementData.getAmount()*elementData.getQunatity();
		    		DecimalFormat format = new DecimalFormat("#.00");
		    		return new Label(format.format(totalAmount));

		    }
		});
		 */		
		//		table.setVisibleColumns("contractRef","quantity","allquantity", "price","ppCalculation", "latestShipmentDate");
		table.setVisibleColumns("contractRef","quantity","allquantity", "price","ppCalculation");
		table.setPageLength(table.getItemIds().size());

		return table;
	}

	public void initBrowseData(Letterofcredit letterofcredit){
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		DecimalFormat df = new DecimalFormat("#.00");

		ImportedLabel.setValue(letterofcredit.getImported());
		if (letterofcredit.getRequestDate() != null)
			RequestDateLabel.setValue(sdf.format(letterofcredit.getRequestDate()));
		StatusLabel.setValue(letterofcredit.getStatus().getName());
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
		if (letterofcredit.getAvailableBy() != null)
			AvailableByLabel.setValue(letterofcredit.getAvailableBy().getName());;
			if (letterofcredit.getLcDate() != null)
				LCDateLabel.setValue(sdf.format(letterofcredit.getLcDate()));
			if (letterofcredit.getExpiryDate() != null)
				ExpiryDateLabel.setValue(sdf.format(letterofcredit.getExpiryDate()));
			if (letterofcredit.getPlaceOfExpiry() != null)
				PlaceOfExpiryLabel.setValue(letterofcredit.getPlaceOfExpiry().getName());
			if(letterofcredit.getLcAmount()!=null){
				LCAmountLabel.setValue(df.format(letterofcredit.getLcAmount()));
			}
			if(letterofcredit.getUsanceDays()!=null)
				UsanceDaysLabel.setValue(letterofcredit.getUsanceDays().toString());;
				if(letterofcredit.getPositiveTolerance()!=null)	
					PositiveToleranceLabel.setValue(NumberUtils.doubleToString(letterofcredit.getPositiveTolerance()));;
					if(letterofcredit.getNegativeTolerance()!=null)	
						NegativeToleranceLabel.setValue(NumberUtils.doubleToString(letterofcredit.getNegativeTolerance()));;
						if(letterofcredit.getDocPresentationDays()!=null)		
							DocPresentationDaysLabel.setValue(letterofcredit.getDocPresentationDays().toString());;
							PresentationLabel.setValue(letterofcredit.getPresentation());;
							if (letterofcredit.getPresentationBasis() != null)
								PresentationBasisLabel.setValue(letterofcredit.getPresentationBasis().getName());
							PartialShipmentAllowedLabel.setValue(letterofcredit.getPartialShipmentAllowed());;
							TranshipmentAllowedLabel.setValue(letterofcredit.getTranshipmentAllowed());;
							LCAmountCalculationLabel.setValue(letterofcredit.getLcAmountCalculation());
							AnnualInterestRateLabel.setValue(NumberUtils.doubleToString(letterofcredit.getAnnualInterestRate()));
							LCReferenceLabel.setValue(letterofcredit.getLcReference());
							LCDescLabel.setValue(letterofcredit.getLcShortDesc());
							if (letterofcredit.getLatestShipmentDate() != null)
								LatestShipmentDateLabel.setValue(sdf.format(letterofcredit.getLatestShipmentDate()));

							List<LcResourceMapping> LcResourceMappingList = lcResourceService.findByLetterofcredit(letterofcredit);
							LcResourceMappingContainer.removeAllItems();
							LcResourceMappingContainer.addAll(LcResourceMappingList);

	}

}
