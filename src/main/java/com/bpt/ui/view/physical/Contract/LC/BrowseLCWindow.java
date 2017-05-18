package com.bpt.ui.view.physical.Contract.LC;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.configure.FtpSource;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.PriceIndex;
import com.bpt.entity.ResourceComponent;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.LCResourceService;
import com.bpt.service.PriceIndexService;
import com.bpt.service.ResourceComponentService;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.physical.Contract.LC.template.ImportApproval;
import com.bpt.ui.view.physical.Contract.LC.template.LCApplication;
import com.bpt.ui.view.physical.Contract.LC.template.LCExcelTemplate;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Table;
import com.vaadin.ui.UI;
import com.vaadin.ui.Upload;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.Upload.SucceededEvent;
import com.vaadin.ui.Upload.SucceededListener;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
public class BrowseLCWindow extends Window {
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
//	private Label AvailableByLabel;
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
	//private Label costDetailLabel;
	private Label LatestShipmentDateLabel;
	private Label LatestOpenDateLabel;
	private Label ActualLCExpiryDateValue;
	private Table table;
	private BeanItemContainer<LcResourceMapping> LcResourceMappingContainer;
	private Button lcApplicationDownload;
	private Button importApprovalDownload;	

	@Autowired
	private LCResourceService lcResourceService;
	@Autowired
	private PriceIndexService priceComponentService;
	@Autowired
	private ResourceComponentService resourceComponentService;
	
	private ApplicationContext context;

	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
    private ContractEventFileService contractEventFileService;
    private BeanItemContainer<ContractEventFile> contractEventFileContainer;
    private Table fileTable;
    private ContractShipmentEventService contractShipmentEventService;
    private  ContractShipmentEvent  contractShipmentEvent;
	
	public BrowseLCWindow(@Autowired ApplicationContext context) {
		super(); // Set window caption
		center();
		lcResourceService=context.getBean(LCResourceService.class);
		priceComponentService=context.getBean(PriceIndexService.class);
		resourceComponentService=context.getBean(ResourceComponentService.class);
		contractEventFileService=context.getBean(ContractEventFileService.class);
		this.context = context;
        initUI();
	}

	private void initUI() {
		//Panel panel = new Panel();
		//setContent(panel);
		setModal(true);
		setCaption(StringConstants.Browse);

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setHeight("600px");
		mainLayout.addStyleName("erp-p-15 erp-componentAutoHeight erp-scrollable-y");
		//panel.setContent(mainLayout);
		mainLayout.setSpacing(true);
		//mainLayout.setMargin(true);
		setContent(mainLayout);

		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 11);
		gridLayout.addStyleName("erp-form-view");
		mainLayout.addComponents(gridLayout);
		//gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		//gridLayout.setHeight("400");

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
		
//		Label PositiveTolerance = new Label("Amount Positive Tolerance %");
//		PositiveTolerance.addStyleName("erp-control-label");
		PositiveToleranceLabel = new Label();
		PositiveToleranceLabel.addStyleName("erp-form-control");
		LCAmountLayout.addComponent(PositiveToleranceLabel);
		
		Label symbol = new Label("%/-");
		symbol.addStyleName("erp-form-control");
		LCAmountLayout.addComponent(symbol);
		
//		Label NegativeTolerance = new Label("Amount Negative Tolerance %");
//		NegativeTolerance.addStyleName("erp-control-label");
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
		gridLayout.addComponent(PlaceOfExpiryLabel, 3, 4,5,4);

		gridLayout.addComponent(LCAmount, 0, 5);
		gridLayout.addComponent(LCAmountLayout, 1, 5, 5, 5);

		gridLayout.addComponent(LCAmountCalculation, 0, 6);
		gridLayout.addComponent(LCAmountCalculationLabel, 1, 6);
		gridLayout.addComponent(LCCurrency, 2, 6);
		gridLayout.addComponent(LCCurrencyLabel, 3, 6 ,5,6);

		gridLayout.addComponent(UsanceDays, 0, 7);
		gridLayout.addComponent(UsanceDaysLabel, 1, 7);
		gridLayout.addComponent(AnnualInterestRate, 2, 7);
		gridLayout.addComponent(AnnualInterestRateLabel, 3, 7 , 5,7);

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
		//financeGrid.setSpacing(true);
		financeGrid.setWidth("100%");

		Label LCReference = new Label(StringConstants.LC_No);
		LCReference.addStyleName("erp-control-label");
		LCReferenceLabel = new Label();
		LCReferenceLabel.addStyleName("erp-form-control");

		Label LCDesc = new Label(StringConstants.LC_SHORT_DESC);
		LCDesc.addStyleName("erp-control-label");
		LCDescLabel = new Label();
		LCDescLabel.addStyleName("erp-form-control");
		
		Label actualLCExpiryDate=new Label(StringConstants.Actual_LC_Expiry_Date);
		actualLCExpiryDate.addStyleName("erp-control-label");
		ActualLCExpiryDateValue=new Label();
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
		financeGrid.addComponent(ActualLCExpiryDateValue, 5,0);		

		financeGrid.addComponent(LCType, 0, 1);
		financeGrid.addComponent(LCTypeLabel, 1, 1);
		financeGrid.addComponent(IssuingBank, 2, 1);
		financeGrid.addComponent(IssuingBankLabel, 3, 1);
		financeGrid.addComponent(LCDate, 4, 1);
		financeGrid.addComponent(LCDateLabel, 5, 1);
		
		//附件表格布局
		VerticalLayout tableLayout=buildFile();
		mainLayout.addComponents(tableLayout);


		HorizontalLayout ActionLayout = new HorizontalLayout();
		ActionLayout.addStyleName("erp-mb-15");
		ActionLayout.setWidth("100%");
		mainLayout.addComponent(ActionLayout);
		
		lcApplicationDownload = new Button("Download : LC Application");
		ActionLayout.addComponent(lcApplicationDownload);
		ActionLayout.setComponentAlignment(lcApplicationDownload, Alignment.MIDDLE_RIGHT);
		lcApplicationDownload.addStyleName("erp-btn erp-primary erp-mr-5");
		
		importApprovalDownload = new Button("Download : Import Approval");
		ActionLayout.addComponent(importApprovalDownload);
		ActionLayout.setComponentAlignment(importApprovalDownload, Alignment.MIDDLE_LEFT);
		importApprovalDownload.addStyleName("erp-btn erp-primary erp-ml-5");
	}
	
	private Table buildTable() {
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");
		LcResourceMappingContainer = new BeanItemContainer<LcResourceMapping>(LcResourceMapping.class);
		table.setContainerDataSource(LcResourceMappingContainer);
		
//		table.setColumnHeader("contractRef","Contract Ref");
		table.setColumnHeader("resourceRef","Resource Ref");
		table.setColumnHeader("quantity","Total Quantity");
		table.setColumnHeader("allquantity","Quantity");
		table.setColumnHeader("price","Provisional Price");
		table.setColumnHeader("ppCalculation","Provisional Price Calculation");
		table.setColumnHeader("dryPrice","Dry Metric Ton Price");
//		table.setColumnHeader("totalamount","Total Amount");
//		table.setColumnHeader("latestShipmentDate","Latest Shipment Date");
				
/*		table.addGeneratedColumn("contractRef", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
		    @Override
		    public Object generateCell(final Table source, final Object itemId, Object columnId) {
		    	LcResourceMapping elementData = (LcResourceMapping) itemId;
	    		return new Label(elementData.getResource().getContract().getContractId());
		    	
		    }
		});
*/		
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
		    		return new Label(NumberUtils.doubleToString(elementData.getProvisionalPrice()));
		    	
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
		
		table.addGeneratedColumn("dryPrice", new ColumnGenerator()
		{ // or instead of "Action" you can add ""
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				
				BigDecimal priceValue = new BigDecimal(0);
				if (elementData.getProvisionalPrice() != null)
					priceValue = new BigDecimal(elementData.getProvisionalPrice());
				
				PriceIndex unitIndex = priceComponentService.findByComponentCode("Moisture");
	    		ResourceComponent unitComponent = 
	    				resourceComponentService.findByContractresourceAndComponentNameAndPriceComponent(elementData.getResource(), "Contract Value", unitIndex);
	    		
	    		BigDecimal moisture = new BigDecimal(0);
	    		if (unitComponent != null && unitComponent.getValue() != null)
	    			moisture = new BigDecimal(unitComponent.getValue());
	    		
	    		moisture = new BigDecimal(100).subtract(moisture);
	    		BigDecimal dryPriceValue = priceValue.multiply(new BigDecimal(100)).divide(moisture, 2, BigDecimal.ROUND_HALF_UP);
	    		
				return new Label(dryPriceValue.toString());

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
		table.setVisibleColumns("resourceRef","quantity","allquantity", "price","ppCalculation","dryPrice");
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
		if(letterofcredit.getSettlementTimes() !=null)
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
		if (letterofcredit.getLatestOpenDate() != null)
			LatestOpenDateLabel.setValue(sdf.format(letterofcredit.getLatestOpenDate()));
		if (letterofcredit.getLcDate() != null)
		LCDateLabel.setValue(sdf.format(letterofcredit.getLcDate()));
		if (letterofcredit.getLcCurrency() != null)
			LCCurrencyLabel.setValue(letterofcredit.getLcCurrency().getName());
//		if (letterofcredit.getExpiryDate() != null) {
//		ExpiryDateLabel.setValue(sdf.format(letterofcredit.getExpiryDate()));
		if (!StringUtils.isTrimEmpty(letterofcredit.getExpiryDateDesc()))
			ExpiryDateLabel.setValue(letterofcredit.getExpiryDateDesc());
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
		if(letterofcredit.getActualLCExpiryDate()!=null)
		ActualLCExpiryDateValue.setValue(sdf.format(letterofcredit.getActualLCExpiryDate()));
			
		List<LcResourceMapping> LcResourceMappingList = lcResourceService.findByLetterofcredit(letterofcredit);
		LcResourceMappingContainer.removeAllItems();
		LcResourceMappingContainer.addAll(LcResourceMappingList);
	
		LCApplication lcApplication = context.getBean(LCApplication.class);
		
		LCExcelTemplate lcApplicationTemplate = context.getBean(LCExcelTemplate.class);
		// 根据合同数据以及模板文件，进行初始化
		lcApplicationTemplate.initData(lcApplication.getConfig(letterofcredit), "LC_Application.xlsx");
					
		StreamResource lcApplicationResource = new StreamResource(lcApplicationTemplate, "LC_Application.xlsx"); 
		FileDownloader lcApplicationDownloader = new FileDownloader(lcApplicationResource); 
		lcApplicationDownloader.extend(lcApplicationDownload);
		
		ImportApproval importApproval = context.getBean(ImportApproval.class);
		
		LCExcelTemplate importApprovalTemplate = context.getBean(LCExcelTemplate.class);
		// 根据合同数据以及模板文件，进行初始化
		importApprovalTemplate.initData(importApproval.getConfig(letterofcredit), "Import_Approval.xlsx");
					
		StreamResource importApprovalResource = new StreamResource(importApprovalTemplate, "Import_Approval.xlsx"); 
		FileDownloader importApprovalDownloader = new FileDownloader(importApprovalResource); 
		importApprovalDownloader.extend(importApprovalDownload);
		
		List<ContractEventFile> contractEventFileListt=
			    contractEventFileService.findByEventLinkTypeAndEventLinkId("LC", letterofcredit.getId());
			
			contractEventFileList.clear();
			for(ContractEventFile contractEventFile:contractEventFileListt){
				contractEventFileList.add(contractEventFile);
			}
			
			contractEventFileContainer.removeAllItems();
			contractEventFileContainer.addAll(contractEventFileListt);
		
	}
	
	//附件布局
	private VerticalLayout buildFile(){
		VerticalLayout  filelayout=new VerticalLayout();
		Label attachLabel=new Label(StringConstants.Attachment_upload);
		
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
				FileDownloader fileDownloader = new FileDownloader(
						new StreamResource(context.getBean(FtpSource.class, newName), oldname));
				fileDownloader.extend(downloadButton);

				operationLayout.addComponent(downloadButton);

				return operationLayout;
			}
		});
		fileTable.setPageLength(5);
		fileTable.setVisibleColumns("fileName", "attachmentType", "upLoadUser", "uploadTime", "action");

		filelayout.addComponents(attachLabel, fileTable);
	    //附件类型

		return filelayout;
		
	}
		
}
