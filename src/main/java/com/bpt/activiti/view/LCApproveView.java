package com.bpt.activiti.view;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import com.bpt.configure.FtpSource;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.LCResourceService;
import com.bpt.ui.view.physical.Contract.BrowContractDetailWindow;
import com.bpt.ui.view.physical.Contract.LC.BrowseLCWindow;
import com.bpt.ui.view.physical.Contract.BrowContractDetailWindow;
import com.bpt.ui.view.physical.Contract.LC.template.LCApplication;
import com.bpt.ui.view.physical.Contract.LC.template.LCExcelTemplate;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NumberUtils;
import com.constant.StringConstants;
import com.vaadin.data.util.BeanItemContainer;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.StreamResource;
import com.vaadin.spring.annotation.UIScope;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.HorizontalLayout;
import com.vaadin.ui.Label;
import com.vaadin.ui.Panel;
import com.vaadin.ui.Table;
import com.vaadin.ui.Upload;
import com.vaadin.ui.VerticalLayout;
import com.vaadin.ui.Table.ColumnGenerator;
import com.vaadin.ui.UI;
import com.vaadin.ui.Upload.SucceededEvent;
import com.vaadin.ui.Upload.SucceededListener;
import com.vaadin.ui.UI;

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
	private Button btnChain;
	private Label resourceRefVal;
	private Label vesselVal;
	private Label commidityVal;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	private BeanItemContainer<LcResourceMapping> LcResourceMappingContainer;
	@Autowired
	private LCResourceService lcResourceService;
	private ContractEventFileService contractEventFileService;

	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private Letterofcredit letterofcredit;
	/* 文件上传 */
	private Upload upload;
	private FtpFileReceiver receiver;
	private FtpSource ftpSource;
	private Table fileTable;
	private ApplicationContext context;

	public LCApproveView(@Autowired ApplicationContext context) {
		super(); // Set window caption
		lcResourceService = context.getBean(LCResourceService.class);
		contractEventFileService = context.getBean(ContractEventFileService.class);
		this.context = context;
		initUI();
	}

	private void initUI() {
		Panel panel = new Panel();
		setCompositionRoot(panel);

		VerticalLayout mainLayout = new VerticalLayout();
		panel.setContent(mainLayout);
		mainLayout.setSpacing(true);
		mainLayout.setMargin(true);
		// LC浏览的布局
		HorizontalLayout headerLayout = new HorizontalLayout();
		headerLayout.setSizeFull();
		Label PriceDetailLayer = new Label("Detail");
		// LC浏览按钮
		btnChain = new Button("LC_Application.xlsx");
		btnChain.addStyleName("erp-btn erp-primary");
		btnChain.setIcon(FontAwesome.DOWNLOAD);
		headerLayout.addComponents(PriceDetailLayer,btnChain);
		headerLayout.setComponentAlignment(PriceDetailLayer, Alignment.MIDDLE_LEFT);
		headerLayout.setComponentAlignment(btnChain, Alignment.MIDDLE_RIGHT);
		mainLayout.addComponent(headerLayout);


		/**
		 *  显示资源号，船名，货物的布局
		 */
		GridLayout headgridLayout = new GridLayout(6,1);
		headgridLayout.addStyleName("erp-form-view");
		headgridLayout.setWidth("100%");
		Label resourceRef = new Label(StringConstants.RESOURCE_REF+":");
		resourceRef.addStyleName("erp-control-label erp-txt-orange erp-fb");
		resourceRefVal = new Label();
		resourceRefVal.addStyleName("erp-form-control");

		Label vessel = new  Label(StringConstants.Vessel+":");
		vessel.addStyleName("erp-control-label erp-txt-orange erp-fb");
		vesselVal = new Label();
		vesselVal.addStyleName("erp-form-control");

		Label commidity = new Label(StringConstants.COMMODITY+":");
		commidity.addStyleName("erp-control-label erp-txt-orange erp-fb");
		commidityVal = new Label();
		commidityVal.addStyleName("erp-form-control");

		headgridLayout.addComponent(resourceRef, 0, 0);
		headgridLayout.addComponent(resourceRefVal, 1, 0);
		headgridLayout.addComponent(vessel, 2, 0);
		headgridLayout.addComponent(vesselVal, 3, 0);
		headgridLayout.addComponent(commidity, 4, 0);
		headgridLayout.addComponent(commidityVal, 5, 0);
		mainLayout.addComponent(headgridLayout);
		//-----------------------------------------------------------------
		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 10);
		mainLayout.addComponents(gridLayout);
		gridLayout.addStyleName("erp-form-view");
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
		ReImbursement.addStyleName("erp-control-label");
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
		AvailableByLabel = new Label();
		AvailableByLabel.addStyleName("erp-form-control");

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

		Label PositiveTolerance = new Label(StringConstants.APT);
		PositiveTolerance.addStyleName("erp-control-label");
		PositiveToleranceLabel = new Label();
		PositiveToleranceLabel.addStyleName("erp-form-control");

		Label NegativeTolerance = new Label(StringConstants.ANT);
		NegativeTolerance.addStyleName("erp-control-label");
		NegativeToleranceLabel = new Label();
		NegativeToleranceLabel.addStyleName("erp-form-control");

		LCAmountLayout.addComponent(LCAmountLabel);
		Label plus = new Label(" +");
		plus.addStyleName("erp-form-control");
		LCAmountLayout.addComponent(plus);
		LCAmountLayout.addComponent(PositiveToleranceLabel);
		Label symbol = new Label("%/-");
		symbol.addStyleName("erp-form-control");
		LCAmountLayout.addComponent(symbol);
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
		gridLayout.addComponent(LCAmount, 4, 4);
		gridLayout.addComponent(LCAmountLayout, 5, 4);

		gridLayout.addComponent(LCAmountCalculation, 0, 5);
		gridLayout.addComponent(LCAmountCalculationLabel, 1, 5);
		gridLayout.addComponent(LCCurrency, 2, 5);
		gridLayout.addComponent(LCCurrencyLabel, 3, 5);
		gridLayout.addComponent(UsanceDays, 4, 5);
		gridLayout.addComponent(UsanceDaysLabel, 5, 5);

		gridLayout.addComponent(AnnualInterestRate, 0, 6);
		gridLayout.addComponent(AnnualInterestRateLabel, 1, 6);
		gridLayout.addComponent(DocPresentationDays, 2, 6);
		gridLayout.addComponent(DocPresentationDaysLabel, 3, 6);
		gridLayout.addComponent(Presentation, 4, 6);
		gridLayout.addComponent(PresentationLabel, 5, 6);

		gridLayout.addComponent(PresentationBasis, 0, 7);
		gridLayout.addComponent(PresentationBasisLabel, 1, 7);
		gridLayout.addComponent(PartialShipmentAllowed, 2, 7);
		gridLayout.addComponent(PartialShipmentAllowedLabel, 3, 7);
		gridLayout.addComponent(TranshipmentAllowed, 4, 7);
		gridLayout.addComponent(TranshipmentAllowedLabel, 5, 7);

		gridLayout.addComponent(LatestShipmentDate, 0, 8);
		gridLayout.addComponent(LatestShipmentDateLabel, 1, 8);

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
		financeGrid.setWidth("100%");

		Label LCReference = new Label(StringConstants.LC_Reference);
		LCReference.addStyleName("erp-control-label");
		LCReferenceLabel = new Label();
		LCReferenceLabel.addStyleName("erp-form-control");

		Label LCDesc = new Label(StringConstants.LC_SHORT_DESC);
		LCDesc.addStyleName("erp-control-label");
		LCDescLabel = new Label();
		LCDescLabel.addStyleName("erp-form-control");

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
		financeGrid.addComponent(LCType, 4, 0);
		financeGrid.addComponent(LCTypeLabel, 5, 0);

		financeGrid.addComponent(IssuingBank, 0, 1);
		financeGrid.addComponent(IssuingBankLabel, 1, 1);
		financeGrid.addComponent(LCDate, 2, 1);
		financeGrid.addComponent(LCDateLabel, 3, 1);

		/* 附件表 */
		VerticalLayout rightlayout = new VerticalLayout();
		rightlayout.setSpacing(true);

		Label filename = new Label(StringConstants.Attachment_File);

		/* 文件表格展示 */
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");

		contractEventFileContainer = new BeanItemContainer<ContractEventFile>(ContractEventFile.class);
		table.setContainerDataSource(contractEventFileContainer);
		table.setColumnHeader("fileName", StringConstants.FILE_NAME);
		table.setColumnHeader("uploadTime", StringConstants.File_Upload_Time);
		table.setColumnHeader("action", StringConstants.ACTION);

		table.setWidth("100%");

		table.addGeneratedColumn("action", new ColumnGenerator() {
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

				operationLayout.addComponents(downloadButton);
				return operationLayout;
			}
		});

		table.setVisibleColumns("fileName", "uploadTime", "action");

		rightlayout.addComponents(filename, table);

		mainLayout.addComponent(rightlayout);

	}

	private Table buildTable() {
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");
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

		table.addGeneratedColumn("contractRef", new ColumnGenerator() { 
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				Button btn = new Button(elementData.getResource().getResourceRef());
		    	btn.addStyleName("link erp-txt-blue");
		    	btn.addClickListener((e)->{
		    		BrowContractDetailWindow window = context.getBean(BrowContractDetailWindow.class);
					window.initBrowseData(elementData.getResource().getContract());					
					UI.getCurrent().addWindow(window);
		    	});
				return btn;

			}
		});


		table.addGeneratedColumn("quantity", new ColumnGenerator(){
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				DecimalFormat df = new DecimalFormat("###,###,##0.00");
				LcResourceMapping elementData = (LcResourceMapping) itemId;

				return new Label(df.format(elementData.getResource().getQuantity()));

			}
		});

		table.addGeneratedColumn("allquantity", new ColumnGenerator() { 

			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				DecimalFormat df = new DecimalFormat("###,###,##0.00");
				StringBuffer sb = new StringBuffer();
				sb.append(df.format(elementData.getQunatity()));
				if (elementData.getPositiveTolerance() != null)
					sb.append(" ").append("+").append(df.format(elementData.getPositiveTolerance())).append("%");


				if (elementData.getNegativeTolerance() != null)
					sb.append(elementData.getPositiveTolerance() == null ? " " : "/").append("-")
							.append(df.format(elementData.getNegativeTolerance())).append("%");


				return new Label(sb.toString());

			}
		});

		table.addGeneratedColumn("price", new ColumnGenerator() { 
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceMapping elementData = (LcResourceMapping) itemId;
				DecimalFormat df = new DecimalFormat("###,###,##0.00");
				return new Label(df.format(elementData.getProvisionalPrice()));

			}
		});

		table.addGeneratedColumn("ppCalculation", new ColumnGenerator() { 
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
		this.letterofcredit = letterofcredit;
		// 下载LC
		LCApplication lcApplication = context.getBean(LCApplication.class);

		LCExcelTemplate lcApplicationTemplate = context.getBean(LCExcelTemplate.class);
		// 根据合同数据以及模板文件，进行初始化
		lcApplicationTemplate.initData(lcApplication.getConfig(letterofcredit), "LC_Application.xlsx");

		StreamResource lcApplicationResource = new StreamResource(lcApplicationTemplate, "LC_Application.xlsx"); 
		FileDownloader lcApplicationDownloader = new FileDownloader(lcApplicationResource); 
		lcApplicationDownloader.extend(btnChain);

		// 资源编号
		String resourceRefNo = "";
		// 船名
		String vesselName = "";
		// 货种
		String commidityName = "";
		// 资源编号-LC
		List<LcResourceMapping> lcresourceMappings = lcResourceService.findByLetterofcredit(letterofcredit);
		Set<String> resourceNoSet = new HashSet<String>();
		Set<String> vesselSet = new HashSet<String>();
		Set<String> resourceNameSet = new HashSet<String>();
		StringBuffer resourceNo = new StringBuffer();
		StringBuffer vessel = new StringBuffer();
		StringBuffer commidity = new StringBuffer();
		for(LcResourceMapping LcResourceMapping:lcresourceMappings){
			if(LcResourceMapping.getResource()!=null){
				Contractresource tmp = LcResourceMapping.getResource();
				if (!resourceNoSet.contains(tmp.getResourceRef())) {
					resourceNo.append(resourceNoSet.size() > 0 ? "/" : "")
					.append(tmp.getResourceRef());
					
					resourceNoSet.add(tmp.getResourceRef());
				}
				
				// 货种-LC
				// 货种-LC
				if (!resourceNameSet.contains(tmp.getCommodity().getShortName())) {
					commidity.append(resourceNameSet.size() > 0 ? "/" : "")
					.append(tmp.getCommodity().getShortName());				
					resourceNameSet.add(tmp.getCommodity().getShortName());
				}
				// 船名-LC
				ContractShipmentEvent contractShipmentEvent = 
						contractShipmentEventService.findByContractresourceAndEventName(tmp, "Vessel Nomination");
				if(contractShipmentEvent!= null && contractShipmentEvent.getVessel()!=null){
					if (!vesselSet.contains(contractShipmentEvent.getVessel().getName())) {
						vessel.append(vesselSet.size() > 0 ? "/" : "")
						.append(contractShipmentEvent.getVessel().getName());
						
						vesselSet.add(contractShipmentEvent.getVessel().getName());
					}
				}
			}
		}
		if(resourceNo.length()>0)
			resourceRefNo = resourceNo.toString();
		if(vessel.length()>0)
			vesselName = vessel.toString();
		if(commidity.length()>0)
			commidityName = commidity.toString();
		resourceRefVal.setValue(resourceRefNo);
	    vesselVal.setValue(vesselName);
		commidityVal.setValue(commidityName);
		
		ImportedLabel.setValue(letterofcredit.getImported());
		if (letterofcredit.getRequestDate() != null)
			RequestDateLabel.setValue(sdf.format(letterofcredit.getRequestDate()));
		else
			RequestDateLabel.setValue("");

		StatusLabel.setValue(letterofcredit.getStatus().getName());
		SightUsanceLabel.setValue(letterofcredit.getSightUsance());
		if (letterofcredit.getLcType() != null)
			LCTypeLabel.setValue(letterofcredit.getLcType().getName());
		else
			LCTypeLabel.setValue("");

		if (letterofcredit.getApplicationRule() != null)
			ApplicationRuleLabel.setValue(letterofcredit.getApplicationRule().getName());
		else
			ApplicationRuleLabel.setValue("");

		if (letterofcredit.getSettlementTimes() != null)
			settlementTimesLabel.setValue(letterofcredit.getSettlementTimes().getName());
		else
			settlementTimesLabel.setValue("");

		if (letterofcredit.getApplicant() != null)
			ApplicantLabel.setValue(letterofcredit.getApplicant().getCompanyCode());
		else
			ApplicantLabel.setValue("");

		if (letterofcredit.getCounterparty() != null)
			BeneficiaryLabel.setValue(letterofcredit.getCounterparty().getCompanyCode());
		else
			BeneficiaryLabel.setValue("");

		ReImbursementLabel.setValue(letterofcredit.getReImbursement());

		if (letterofcredit.getIssueBank() != null)
			IssuingBankLabel.setValue(letterofcredit.getIssueBank().getCompanyCode());
		else
			IssuingBankLabel.setValue("");

		if (letterofcredit.getAdvisingBank() != null)
			AdvisingBankLabel.setValue(letterofcredit.getAdvisingBank().getCompanyCode());
		else
			AdvisingBankLabel.setValue("");

		if (letterofcredit.getNegotiatingBank() != null)
			NegotiatingBankLabel.setValue(letterofcredit.getNegotiatingBank().getCompanyCode());
		else
			NegotiatingBankLabel.setValue("");

		if (letterofcredit.getLcCurrency() != null)
			LCCurrencyLabel.setValue(letterofcredit.getLcCurrency().getName());
		else
			LCCurrencyLabel.setValue("");

		if (letterofcredit.getAvailableBy() != null)
			AvailableByLabel.setValue(letterofcredit.getAvailableBy().getName());
		else
			AvailableByLabel.setValue("");

		if (letterofcredit.getLcDate() != null)
			LCDateLabel.setValue(sdf.format(letterofcredit.getLcDate()));
		else
			LCDateLabel.setValue("");

		if (letterofcredit.getExpiryDateDesc() != null) {
			if(letterofcredit.getExpiryDateDesc().startsWith("DD")){
                String expiryDateName = letterofcredit.getExpiryDateDesc();
                expiryDateName = expiryDateName.substring(2);
                ExpiryDateLabel.setValue(expiryDateName);
            }else
                ExpiryDateLabel.setValue(letterofcredit.getExpiryDateDesc());

		}else{
			ExpiryDateLabel.setValue("");
		}
		
		if (letterofcredit.getPlaceOfExpiry() != null)
			PlaceOfExpiryLabel.setValue(letterofcredit.getPlaceOfExpiry().getName());
		else
			PlaceOfExpiryLabel.setValue("");

		if (letterofcredit.getLcAmount() != null) {
			LCAmountLabel.setValue(df.format(letterofcredit.getLcAmount()));
		} else
			LCAmountLabel.setValue("");

		if (letterofcredit.getUsanceDays() != null)
			UsanceDaysLabel.setValue(letterofcredit.getUsanceDays().toString());
		else
			UsanceDaysLabel.setValue("");

		if (letterofcredit.getPositiveTolerance() != null)
			PositiveToleranceLabel.setValue(df.format(letterofcredit.getPositiveTolerance()));

		if (letterofcredit.getNegativeTolerance() != null)
			NegativeToleranceLabel.setValue(df.format(letterofcredit.getNegativeTolerance()));

		if (letterofcredit.getDocPresentationDays() != null)
			DocPresentationDaysLabel.setValue(letterofcredit.getDocPresentationDays().toString());
		else
			DocPresentationDaysLabel.setValue("");

		PresentationLabel.setValue(letterofcredit.getPresentation());

		if (letterofcredit.getPresentationBasis() != null)
			PresentationBasisLabel.setValue(letterofcredit.getPresentationBasis().getName());
		else
			PresentationBasisLabel.setValue("");

		PartialShipmentAllowedLabel.setValue(letterofcredit.getPartialShipmentAllowed());

		TranshipmentAllowedLabel.setValue(letterofcredit.getTranshipmentAllowed());
		;
		LCAmountCalculationLabel.setValue(letterofcredit.getLcAmountCalculation());
		AnnualInterestRateLabel.setValue(df.format(letterofcredit.getAnnualInterestRate()));
		LCReferenceLabel.setValue(letterofcredit.getLcReference());
		LCDescLabel.setValue(letterofcredit.getLcShortDesc());
		if (letterofcredit.getLatestShipmentDate() != null)
			LatestShipmentDateLabel.setValue(sdf.format(letterofcredit.getLatestShipmentDate()));
		else
			LatestShipmentDateLabel.setValue("");

		List<LcResourceMapping> LcResourceMappingList = lcResourceService.findByLetterofcredit(letterofcredit);
		LcResourceMappingContainer.removeAllItems();
		LcResourceMappingContainer.addAll(LcResourceMappingList);

		List<ContractEventFile> contractEventFileListt = contractEventFileService
				.findByEventLinkTypeAndEventLinkId("LC", letterofcredit.getId());

		contractEventFileList.clear();
		for (ContractEventFile contractEventFile : contractEventFileListt) {
			contractEventFileList.add(contractEventFile);
		}

		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileListt);

	}

}
