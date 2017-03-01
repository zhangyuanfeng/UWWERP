package com.bpt.ui.view.physical.Contract.LC;

import java.text.DecimalFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.LCResourceService;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Window;
import com.vaadin.ui.Table.ColumnGenerator;

@SuppressWarnings("serial")
public class BrowseLCWindow extends Window {
	private Label ImportedLabel;
	private Label RequestDateLabel;
	private Label StatusLabel;
	private Label LegalEntityLabel;
	private Label TagLabel;
	private Label InternalRefLabel;
	private Label DocCreditLabel;
	private Label SightUsanceLabel;
	private Label BackToBackLabel;
	private Label RedClauseLabel;
	private Label LCTypeLabel;
	private Label FormOfCreditLabel;
	private Label ApplicationRuleLabel;
	private  Label ApplicantLabel;
	private Label BeneficiaryLabel;
	private Label ReImbursementLabel;
	private Label DayTypeLabel;
	private Label HolidayTypeLabel;
	private Label RevolvingLCLabel;
	private Label IssuingBankLabel;
	private Label ExternalRefLabel;
	private Label ConfirmingBankLabel;
	private Label AdvisingBankLabel;
	private Label ReimbursingBankLabel;
	private Label NegotiatingBankLabel;
	private Label AvailableByLabel;
	private Label PaymentAssuredLabel;
	private Label LCDateLabel;
	private Label ExpiryDateLabel;
	private Label PlaceOfExpiryLabel;
	private Label LCAmountLabel;
	private Label UsanceDaysLabel;
	private Label RedClauseAmountLabel;
	private Label PositiveToleranceLabel;
	private Label NegativeToleranceLabel;
	private Label DocPresentationDaysLabel;
	private Label PresentationLabel;
	private Label PresentationBasisLabel;
	private Label PartialShipmentAllowedLabel;
	private Label TranshipmentAllowedLabel;
	private Label AccountLabel;
	private Label costDetailLabel;
	private Table table;
	private BeanItemContainer<LcResourceMapping> LcResourceMappingContainer;
	@Autowired
	private LCResourceService lcResourceService;

	public BrowseLCWindow(@Autowired ApplicationContext context) {
		super(); // Set window caption
		center();
		lcResourceService=context.getBean(LCResourceService.class);

        initUI();
	}

	private void initUI(){
		Panel panel = new Panel();
		setContent(panel);
		setModal(true);

		VerticalLayout mainLayout = new VerticalLayout();
		panel.setContent(mainLayout);
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 15);
		gridLayout.setSpacing(true);
		gridLayout.setWidth("100%");
		mainLayout.addComponent(gridLayout);
		
		table =new Table();
		table.addStyleName("erp-table erp-table-striped");
		mainLayout.addComponent(table);

		Label Imported = new Label("Import/Export");
		gridLayout.addComponent(Imported, 0, 0);
		ImportedLabel = new Label();
		gridLayout.addComponent(ImportedLabel, 1, 0);

		Label RequestDate = new Label("Request Date");
		gridLayout.addComponent(RequestDate, 2, 0);
		RequestDateLabel = new Label();
		gridLayout.addComponent(RequestDateLabel, 3, 0);

		Label Status = new Label("L/C Contract Status");
		gridLayout.addComponent(Status, 4, 0);
		StatusLabel = new Label();
		gridLayout.addComponent(StatusLabel, 5, 0);

		Label LegalEntity = new Label("Legal Entity");
		gridLayout.addComponent(LegalEntity, 0, 1);
		LegalEntityLabel = new Label();
		gridLayout.addComponent(LegalEntityLabel, 1, 1);

		Label Tag = new Label("Tag");
		gridLayout.addComponent(Tag, 2, 1);
		TagLabel = new Label();
		gridLayout.addComponent(TagLabel, 3, 1);

		Label InternalRef = new Label("Internal Ref.");
		gridLayout.addComponent(InternalRef, 4, 1);
		InternalRefLabel = new Label();
		gridLayout.addComponent(InternalRefLabel, 5, 1);

		Label DocCredit = new Label("Doc. Credit Number");
		gridLayout.addComponent(DocCredit, 0, 2);
		DocCreditLabel = new Label();
		gridLayout.addComponent(DocCreditLabel, 1, 2);

		Label SightUsance = new Label("Sight/Usance");
		gridLayout.addComponent(SightUsance, 2, 2);
		SightUsanceLabel = new Label();
		gridLayout.addComponent(SightUsanceLabel, 3, 2);

		Label BackToBack = new Label("Back-to-Back");
		gridLayout.addComponent(BackToBack, 4, 2);
		BackToBackLabel = new Label();
		gridLayout.addComponent(BackToBackLabel, 5, 2);

		Label RedClause = new Label("Red Clause");
		gridLayout.addComponent(RedClause, 0, 3);
		RedClauseLabel = new Label();
		gridLayout.addComponent(RedClauseLabel, 1, 3);

		Label LCType = new Label("L/C Type");
		gridLayout.addComponent(LCType, 2, 3);
		LCTypeLabel = new Label();
		gridLayout.addComponent(LCTypeLabel, 3, 3);

		Label FormOfCredit = new Label("Form of Credit");
		gridLayout.addComponent(FormOfCredit, 4, 3);
		FormOfCreditLabel = new Label();
		gridLayout.addComponent(FormOfCreditLabel, 5, 3);

		Label ApplicationRule = new Label("Applicable Rule");
		gridLayout.addComponent(ApplicationRule, 0, 4);
		ApplicationRuleLabel  = new Label();
		gridLayout.addComponent(ApplicationRuleLabel, 1, 4);

		Label Applicant = new Label("Applicant");
		gridLayout.addComponent(Applicant, 2, 4);
		ApplicantLabel = new Label();
		gridLayout.addComponent(ApplicantLabel, 3, 4);

		Label Beneficiary = new Label("Beneficiary");
		gridLayout.addComponent(Beneficiary, 4, 4);
		BeneficiaryLabel = new Label();
		gridLayout.addComponent(BeneficiaryLabel, 5, 4);

		Label ReImbursement = new Label("Re-imbursement Allowed");
		gridLayout.addComponent(ReImbursement, 0, 5);
		ReImbursementLabel = new Label();
		gridLayout.addComponent(ReImbursementLabel, 1, 5);

		Label DayType = new Label("Day Type");
		gridLayout.addComponent(DayType, 2, 5);
		DayTypeLabel = new Label();
		gridLayout.addComponent(DayTypeLabel, 3, 5);

		Label HolidayType = new Label("Holiday Calendar");
		gridLayout.addComponent(HolidayType, 4, 5);
		HolidayTypeLabel = new Label();
		gridLayout.addComponent(HolidayTypeLabel, 5, 5);

		Label RevolvingLC = new Label("Revolving LC");
		gridLayout.addComponent(RevolvingLC, 0, 6);
		RevolvingLCLabel = new Label();
		gridLayout.addComponent(RevolvingLCLabel, 1, 6);

		Label IssuingBank = new Label("Issuing Bank");
		gridLayout.addComponent(IssuingBank, 2, 6);
		IssuingBankLabel = new Label();
		gridLayout.addComponent(IssuingBankLabel, 3, 6);

		Label ExternalRef = new Label("External Ref.");
		gridLayout.addComponent(ExternalRef, 4, 6);
		ExternalRefLabel = new Label();
		gridLayout.addComponent(ExternalRefLabel, 5, 6);

		Label ConfirmingBank = new Label("Confirming Bank");
		gridLayout.addComponent(ConfirmingBank, 0, 7);
		ConfirmingBankLabel = new Label();
		gridLayout.addComponent(ConfirmingBankLabel, 1, 7);

		Label AdvisingBank = new Label("Advising Bank");
		gridLayout.addComponent(AdvisingBank, 2, 7);
		AdvisingBankLabel = new Label();
		gridLayout.addComponent(AdvisingBankLabel, 3, 7);

		Label ReimbursingBank = new Label("Reimbursing Bank");
		gridLayout.addComponent(ReimbursingBank, 4, 7);
		ReimbursingBankLabel = new Label();
		gridLayout.addComponent(ReimbursingBankLabel, 5, 7);

		Label NegotiatingBank = new Label("Negotiating Bank");
		gridLayout.addComponent(NegotiatingBank, 0, 8);
		NegotiatingBankLabel = new Label();
		gridLayout.addComponent(NegotiatingBankLabel, 1, 8);

		Label AvailableBy = new Label("Available By");
		gridLayout.addComponent(AvailableBy, 2, 8);
		AvailableByLabel = new Label();
		gridLayout.addComponent(AvailableByLabel, 3, 8);

		Label PaymentAssured = new Label("Payment Assured");
		gridLayout.addComponent(PaymentAssured, 4, 8);
		PaymentAssuredLabel = new Label();
		gridLayout.addComponent(PaymentAssuredLabel, 5, 8);

		Label LCDate = new Label("Date of Issue");
		gridLayout.addComponent(LCDate, 0, 9);
		LCDateLabel = new Label();
		gridLayout.addComponent(LCDateLabel, 1, 9);

		Label ExpiryDate = new Label("Date of Expiry");
		gridLayout.addComponent(ExpiryDate, 2, 9);
		ExpiryDateLabel = new Label();
		gridLayout.addComponent(ExpiryDateLabel, 3, 9);

		Label PlaceOfExpiry = new Label("Place of Expiry");
		gridLayout.addComponent(PlaceOfExpiry, 4, 9);
		PlaceOfExpiryLabel = new Label();
		gridLayout.addComponent(PlaceOfExpiryLabel, 5, 9);

		Label LCAmount = new Label("L/C Amount");
		gridLayout.addComponent(LCAmount, 0, 10);
		LCAmountLabel = new Label();
		gridLayout.addComponent(LCAmountLabel, 1, 10);

		Label LCCurrency = new Label("L/C Currency");
		gridLayout.addComponent(LCCurrency, 2, 10);

		Label LCCurrencyValue = new Label("USD");
		gridLayout.addComponent(LCCurrencyValue, 3, 10);


		Label UsanceDays = new Label("Usance Days");
		gridLayout.addComponent(UsanceDays, 4, 10);
		UsanceDaysLabel = new Label();
		gridLayout.addComponent(UsanceDaysLabel, 5, 10);

		Label RedClauseAmount = new Label("Red Clause Amount");
		gridLayout.addComponent(RedClauseAmount, 0, 11);
		RedClauseAmountLabel = new Label();
		gridLayout.addComponent(RedClauseAmountLabel, 1, 11);

		Label PositiveTolerance = new Label("Positive Tolerance %");
		gridLayout.addComponent(PositiveTolerance, 2, 11);
		PositiveToleranceLabel = new Label();
		gridLayout.addComponent(PositiveToleranceLabel, 3, 11);

		Label NegativeTolerance = new Label("Negative Tolerance %");
		gridLayout.addComponent(NegativeTolerance, 4, 11);
		NegativeToleranceLabel = new Label();
		gridLayout.addComponent(NegativeToleranceLabel, 5, 11);

		Label DocPresentationDays = new Label("Doc. Presentation Days");
		gridLayout.addComponent(DocPresentationDays, 0, 12);
		DocPresentationDaysLabel = new Label();
		gridLayout.addComponent(DocPresentationDaysLabel, 1, 12);

		Label Presentation = new Label("Presentation");
		gridLayout.addComponent(Presentation, 2, 12);
		PresentationLabel = new Label();
		gridLayout.addComponent(PresentationLabel, 3, 12);

		Label PresentationBasis = new Label("Presentation Basis");
		gridLayout.addComponent(PresentationBasis, 4, 12);
		PresentationBasisLabel = new Label();
		gridLayout.addComponent(PresentationBasisLabel, 5, 12);

		Label PartialShipmentAllowed = new Label("Partial Shipment Allowed");
		gridLayout.addComponent(PartialShipmentAllowed, 0, 13);
		PartialShipmentAllowedLabel = new Label();
		gridLayout.addComponent(PartialShipmentAllowedLabel, 1, 13);

		Label TranshipmentAllowed = new Label("Transhipment Allowed");
		gridLayout.addComponent(TranshipmentAllowed, 2, 13);
		TranshipmentAllowedLabel = new Label();
		gridLayout.addComponent(TranshipmentAllowedLabel, 3, 13);

		Label Account = new Label("L/C Charges Account");
		gridLayout.addComponent(Account, 4, 13);
		AccountLabel = new Label();
		gridLayout.addComponent(AccountLabel, 5, 13);

		Label costDetail = new Label("L/C Resource Detail:");
		gridLayout.addComponent(costDetail, 0, 14);
		costDetailLabel = new Label();
		gridLayout.addComponent(costDetailLabel, 1, 14);
		
		LcResourceMappingContainer = new BeanItemContainer<LcResourceMapping>(LcResourceMapping.class);
		table.setContainerDataSource(LcResourceMappingContainer);
		
		table.setColumnHeader("contractRef","Contract Ref");
		table.setColumnHeader("resourceRef","Resource Ref");
		table.setColumnHeader("quantity","Total Quantity");
		table.setColumnHeader("allquantity","Quantity");
		table.setColumnHeader("price","Unit Price");
		table.setColumnHeader("totalamount","Total Amount");
		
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
	    		return new Label(elementData.getQunatity().toString());
		    	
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
		
		
		table.setVisibleColumns("contractRef","resourceRef","quantity","allquantity", "price","totalamount");
		table.setPageLength(2);


	}
	
	
	public void initBrowseData(Letterofcredit letterofcredit){
		if(letterofcredit.getImported()!=null)	
		ImportedLabel.setValue(letterofcredit.getImported());
		if(letterofcredit.getRequestDate()!=null)	
		RequestDateLabel.setValue(letterofcredit.getRequestDate().toString());
		if(letterofcredit.getStatus()!=null)	
		StatusLabel.setValue(letterofcredit.getStatus().getName());
		if(letterofcredit.getLegalEntity()!=null)	
		LegalEntityLabel.setValue(letterofcredit.getLegalEntity().getCompanyName());
		if(letterofcredit.getTag()!=null)	
		TagLabel.setValue(letterofcredit.getTag());
		if(letterofcredit.getLcReference()!=null)	
		InternalRefLabel.setValue(letterofcredit.getLcReference());
		if(letterofcredit.getDocCredit()!=null)	
		DocCreditLabel.setValue(letterofcredit.getDocCredit());
		if(letterofcredit.getSightUsance()!=null)	
		SightUsanceLabel.setValue(letterofcredit.getSightUsance());
		if(letterofcredit.getBackToBack()!=null)	
		BackToBackLabel.setValue(letterofcredit.getBackToBack());
		if(letterofcredit.getRedClause()!=null)	
		RedClauseLabel.setValue(letterofcredit.getRedClause());
		
		
		if(letterofcredit.getLcType()!=null)
		LCTypeLabel.setValue(letterofcredit.getLcType().getName());
		if(letterofcredit.getFormOfCredit()!=null)
		FormOfCreditLabel.setValue(letterofcredit.getFormOfCredit().getName());
		if(letterofcredit.getApplicationRule()!=null)
		ApplicationRuleLabel.setValue(letterofcredit.getApplicationRule().getName());
		if(letterofcredit.getApplicant()!=null)
		ApplicantLabel.setValue(letterofcredit.getApplicant().getCompanyName());
		if(letterofcredit.getCounterparty()!=null)
		BeneficiaryLabel.setValue(letterofcredit.getCounterparty().getCompanyName());
		if(letterofcredit.getReImbursement()!=null)
		ReImbursementLabel.setValue(letterofcredit.getReImbursement());
		if(letterofcredit.getDayType()!=null)
		DayTypeLabel.setValue(letterofcredit.getDayType().getName());
		if(letterofcredit.getHolidayType()!=null)
		HolidayTypeLabel.setValue(letterofcredit.getHolidayType().getName());
		if(letterofcredit.getRevolvingLC()!=null)
		RevolvingLCLabel.setValue(letterofcredit.getRevolvingLC());
		if(letterofcredit.getIssueBank()!=null)
		IssuingBankLabel.setValue(letterofcredit.getIssueBank().getCompanyName());
		if(letterofcredit.getExternalRef()!=null)
		ExternalRefLabel.setValue(letterofcredit.getExternalRef());
		if(letterofcredit.getConfirmingBank()!=null)
		ConfirmingBankLabel.setValue(letterofcredit.getConfirmingBank().getCompanyName());
		if(letterofcredit.getAdvisingBank()!=null)
		AdvisingBankLabel.setValue(letterofcredit.getAdvisingBank().getCompanyName());
		if(letterofcredit.getReimbursingBank()!=null)
		ReimbursingBankLabel.setValue(letterofcredit.getReimbursingBank().getCompanyName());
		if(letterofcredit.getNegotiatingBank()!=null)
		NegotiatingBankLabel.setValue(letterofcredit.getNegotiatingBank().getCompanyName());
		if(letterofcredit.getAvailableBy()!=null)
		AvailableByLabel.setValue(letterofcredit.getAvailableBy().getName());
		if(letterofcredit.getPaymentAssured()!=null)
		PaymentAssuredLabel.setValue(letterofcredit.getPaymentAssured());
		if(letterofcredit.getLcDate()!=null)
		LCDateLabel.setValue(letterofcredit.getLcDate().toString());
		if(letterofcredit.getExpiryDate()!=null)
		ExpiryDateLabel.setValue(letterofcredit.getExpiryDate().toString());
		if(letterofcredit.getPlaceOfExpiry()!=null)
		PlaceOfExpiryLabel.setValue(letterofcredit.getPlaceOfExpiry().getName());

		if(letterofcredit.getLcAmount()!=null){
			DecimalFormat format = new DecimalFormat("##,###.00");
			LCAmountLabel.setValue(format.format(letterofcredit.getLcAmount()));
		}
		if(letterofcredit.getUsanceDays()!=null)
			UsanceDaysLabel.setValue(letterofcredit.getUsanceDays().toString());
		if(letterofcredit.getRedClauseAmount()!=null)
			RedClauseAmountLabel.setValue(letterofcredit.getRedClauseAmount().toString());
		if(letterofcredit.getPositiveTolerance()!=null)	
			PositiveToleranceLabel.setValue(letterofcredit.getPositiveTolerance().toString());
		if(letterofcredit.getNegativeTolerance()!=null)	
			NegativeToleranceLabel.setValue(letterofcredit.getNegativeTolerance().toString());
		if(letterofcredit.getDocPresentationDays()!=null)		
			DocPresentationDaysLabel.setValue(letterofcredit.getDocPresentationDays().toString());
		
		if(letterofcredit.getPresentation()!=null)	
		PresentationLabel.setValue(letterofcredit.getPresentation());
		if(letterofcredit.getPresentationBasis()!=null)	
		PresentationBasisLabel.setValue(letterofcredit.getPresentationBasis().getName());
		if(letterofcredit.getPartialShipmentAllowed()!=null)	
		PartialShipmentAllowedLabel.setValue(letterofcredit.getPartialShipmentAllowed());
		if(letterofcredit.getTranshipmentAllowed()!=null)	
		TranshipmentAllowedLabel.setValue(letterofcredit.getTranshipmentAllowed());
		if(letterofcredit.getChargesAccount()!=null)	
		AccountLabel.setValue(letterofcredit.getChargesAccount().getBank().getCompanyName());
		
			
		List<LcResourceMapping> LcResourceMappingList = lcResourceService.findByLetterofcredit(letterofcredit);
		LcResourceMappingContainer.removeAllItems();
		LcResourceMappingContainer.addAll(LcResourceMappingList);
	
	}
	
}
