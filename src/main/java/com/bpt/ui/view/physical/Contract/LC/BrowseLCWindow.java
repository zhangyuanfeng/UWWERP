package com.bpt.ui.view.physical.Contract.LC;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.LCResourceService;
import com.bpt.ui.view.physical.Contract.LC.template.ImportApproval;
import com.bpt.ui.view.physical.Contract.LC.template.LCApplication;
import com.bpt.ui.view.physical.Contract.LC.template.LCExcelTemplate;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.StreamResource;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.Table.ColumnGenerator;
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
	private Button lcApplicationDownload;
	private Button importApprovalDownload;
	@Autowired
	private LCResourceService lcResourceService;
	
	private ApplicationContext context;

	public BrowseLCWindow(@Autowired ApplicationContext context) {
		super(); // Set window caption
		center();
		lcResourceService=context.getBean(LCResourceService.class);
		this.context = context;
        initUI();
	}

	private void initUI() {
		Panel panel = new Panel();
		setContent(panel);
		setModal(true);

		VerticalLayout mainLayout = new VerticalLayout();
		panel.setContent(mainLayout);
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);

		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 11);
		mainLayout.addComponents(gridLayout);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");

		Label Imported = new Label("Import/Export");
		ImportedLabel = new Label();

		Label RequestDate = new Label("Request Date");
		RequestDateLabel = new Label();

		Label Status = new Label("L/C Status");
		StatusLabel = new Label();

		Label SightUsance = new Label("Sight/Usance");
		SightUsanceLabel = new Label();

		Label ApplicationRule = new Label("Applicable Rule");
		ApplicationRuleLabel = new Label();

		Label Applicant = new Label("Applicant");
		ApplicantLabel = new Label();

		Label Beneficiary = new Label("Beneficiary");
		BeneficiaryLabel = new Label();

		Label ReImbursement = new Label("TT Reimbursement Allowed");
		ReImbursementLabel = new Label();

		Label AdvisingBank = new Label("Advising Bank");
		AdvisingBankLabel = new Label();

		Label NegotiatingBank = new Label("Negotiating Bank");
		NegotiatingBankLabel = new Label();

		Label AvailableBy = new Label("Available By");
		AvailableByLabel = new Label();

		Label ExpiryDate = new Label("Date of Expiry");
		ExpiryDateLabel = new Label();

		Label PlaceOfExpiry = new Label("Place of Expiry");
		PlaceOfExpiryLabel = new Label();

		HorizontalLayout LCAmountLayout = new HorizontalLayout();

		Label LCAmount = new Label("L/C Amount");
		LCAmountLabel = new Label();

		Label PositiveTolerance = new Label("Amount Positive Tolerance %");
		PositiveToleranceLabel = new Label();

		Label NegativeTolerance = new Label("Amount Negative Tolerance %");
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

		Label LCAmountCalculation = new Label("L/C Amount Calculation");
		LCAmountCalculationLabel = new Label();

		Label LCCurrency = new Label("L/C Currency");
		LCCurrencyLabel = new Label();

		Label UsanceDays = new Label("Usance Days");
		UsanceDaysLabel = new Label();

		Label AnnualInterestRate = new Label("Usance interest rate per annum");
		AnnualInterestRateLabel = new Label();

		Label DocPresentationDays = new Label("Presentation");
		DocPresentationDaysLabel = new Label();

		Label Presentation = new Label("Presentation Days");
		PresentationLabel = new Label();

		Label PresentationBasis = new Label("Presentation Basis");
		PresentationBasisLabel = new Label();

		Label PartialShipmentAllowed = new Label("Partial Shipment Allowed");
		PartialShipmentAllowedLabel = new Label();

		Label TranshipmentAllowed = new Label("Transhipment Allowed");
		TranshipmentAllowedLabel = new Label();

		Label LatestShipmentDate = new Label("Latest Shipment Date");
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

		Label detailLabel = new Label("L/C Resource Detail:");
		detailsLayout.addComponent(detailLabel);
		detailsLayout.setExpandRatio(detailLabel, 1.0f);
		detailsLayout.setComponentAlignment(detailLabel, Alignment.MIDDLE_LEFT);

		mainLayout.addComponent(buildTable());

		HorizontalLayout financeLayout = new HorizontalLayout();
		mainLayout.addComponents(financeLayout);

		Label financeLabel = new Label("Finance:");
		financeLayout.addComponent(financeLabel);
		financeLayout.setExpandRatio(financeLabel, 1.0f);
		financeLayout.setComponentAlignment(financeLabel, Alignment.MIDDLE_LEFT);

		// 表单布局
		GridLayout financeGrid = new GridLayout(6, 3);
		mainLayout.addComponents(financeGrid);
		financeGrid.setSpacing(true);
		financeGrid.setWidth("100%");

		Label LCReference = new Label("L/C Ref.");
		LCReferenceLabel = new Label();

		Label LCDesc = new Label("L/C Short Desc.");
		LCDescLabel = new Label();

		Label LCType = new Label("L/C Type");
		LCTypeLabel = new Label();

		Label IssuingBank = new Label("Issuing Bank");
		IssuingBankLabel = new Label();

		Label LCDate = new Label("Date of Issue");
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

		HorizontalLayout ActionLayout = new HorizontalLayout();
		mainLayout.addComponent(ActionLayout);
		
		lcApplicationDownload = new Button("Download : LC Application");
		ActionLayout.addComponent(lcApplicationDownload);
		ActionLayout.setComponentAlignment(lcApplicationDownload, Alignment.MIDDLE_CENTER);
		lcApplicationDownload.addStyleName("erp-btn erp-primary");
		
		importApprovalDownload = new Button("Download : Import Approval");
		ActionLayout.addComponent(importApprovalDownload);
		ActionLayout.setComponentAlignment(importApprovalDownload, Alignment.MIDDLE_CENTER);
		importApprovalDownload.addStyleName("erp-btn erp-primary");
	}
	
	private Table buildTable() {
		table = new Table();
		table.setWidth("100%");
		LcResourceMappingContainer = new BeanItemContainer<LcResourceMapping>(LcResourceMapping.class);
		table.setContainerDataSource(LcResourceMappingContainer);
		
		table.setColumnHeader("contractRef","Contract Ref");
//		table.setColumnHeader("resourceRef","Resource Ref");
		table.setColumnHeader("quantity","Total Quantity");
		table.setColumnHeader("allquantity","Quantity");
		table.setColumnHeader("price","Provisional Price");
		table.setColumnHeader("ppCalculation","Provisional Price Calculation");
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
			PositiveToleranceLabel.setValue(letterofcredit.getPositiveTolerance().toString());;
		if(letterofcredit.getNegativeTolerance()!=null)	
			NegativeToleranceLabel.setValue(letterofcredit.getNegativeTolerance().toString());;
		if(letterofcredit.getDocPresentationDays()!=null)		
			DocPresentationDaysLabel.setValue(letterofcredit.getDocPresentationDays().toString());;
		PresentationLabel.setValue(letterofcredit.getPresentation());;
		if (letterofcredit.getPresentationBasis() != null)
		PresentationBasisLabel.setValue(letterofcredit.getPresentationBasis().getName());
		PartialShipmentAllowedLabel.setValue(letterofcredit.getPartialShipmentAllowed());;
		TranshipmentAllowedLabel.setValue(letterofcredit.getTranshipmentAllowed());;
		LCAmountCalculationLabel.setValue(letterofcredit.getLcAmountCalculation());
		AnnualInterestRateLabel.setValue(letterofcredit.getAnnualInterestRate());
		LCReferenceLabel.setValue(letterofcredit.getLcReference());
		LCDescLabel.setValue(letterofcredit.getLcShortDesc());
		if (letterofcredit.getLatestShipmentDate() != null)
			LatestShipmentDateLabel.setValue(sdf.format(letterofcredit.getLatestShipmentDate()));
			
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
	}
	
}
