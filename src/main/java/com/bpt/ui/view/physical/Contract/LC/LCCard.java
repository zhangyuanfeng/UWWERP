package com.bpt.ui.view.physical.Contract.LC;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Contractresource;
import com.bpt.entity.Item;
import com.bpt.entity.LcResourceHistMapping;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.LetterofcreditHist;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.ContractresourceService;
import com.bpt.service.FtpService;
import com.bpt.service.LCResourceHistService;
import com.bpt.service.LCResourceService;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.view.physical.Contract.LC.template.CHICHESTER_LC;
import com.bpt.ui.view.physical.Contract.LC.template.ImportApproval;
import com.bpt.ui.view.physical.Contract.LC.template.LCApplication;
import com.bpt.ui.view.physical.Contract.LC.template.LCExcelTemplate;
import com.bpt.util.DownloaderUtil;
import com.bpt.util.FormatUtil;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.bpt.util.downloader.StreamSourceAsWordTemplate;
import com.constant.CompanyEnum;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.server.ConnectorResource;
import com.vaadin.server.DownloadStream;
import com.vaadin.server.FileDownloader;
import com.vaadin.server.FileResource;
import com.vaadin.server.FontAwesome;
import com.vaadin.server.Page;
import com.vaadin.server.Resource;
import com.vaadin.server.StreamResource;
import com.vaadin.server.VaadinRequest;
import com.vaadin.server.VaadinResponse;
import com.vaadin.server.StreamResource.StreamSource;
import com.vaadin.server.VaadinService;
import com.vaadin.server.VaadinSession;
import com.vaadin.ui.Alignment;
import com.vaadin.ui.Button;
import com.vaadin.ui.CssLayout;
import com.vaadin.ui.CustomComponent;
import com.vaadin.ui.GridLayout;
import com.vaadin.ui.UI;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.shared.ui.label.ContentMode;
import com.vaadin.v7.ui.AbstractSelect.ItemCaptionMode;
import com.vaadin.v7.ui.ComboBox;
import com.vaadin.v7.ui.HorizontalLayout;
import com.vaadin.v7.ui.Label;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.VerticalLayout;

//单个LC的展示界面
@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class LCCard extends CustomComponent {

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
	private Label LCDateLabel;
	private Label lcAmendMemo;
	private Label lcAmendMemoLabel;
	private Label ExpiryDateLabel;
	private Label PlaceOfExpiryLabel;
	private Label lcBankLabel;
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
	private Label LCReferenceLabel;
	private Label LCDescLabel;
	private Label LatestShipmentDateLabel;
	private Label LatestOpenDateLabel;
	private Label AvailableByLabel;
	private Label ActualLCExpiryDateValue;
	private Label CommentsValue;
	private Table table;
	private Button lcApplicationDownload;
	private Button importApprovalDownload;
	private CssLayout downloadLayout;

	private BeanItemContainer<LcResourceGroup> LcResourceMappingContainer;
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;

	@Autowired
	private ApplicationContext context;
	@Autowired
	private LCResourceService lCResourceService;
	@Autowired
	private LCResourceHistService lCResourceHistService;
	@Autowired
	private ContractEventFileService contractEventFileService;
	@Autowired
	private FtpService ftpService;
	@Autowired
	private ContractresourceService contractresourceService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;

	@PostConstruct
	private void initUI() {

		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addStyleName(" erp-componentAutoHeight erp-scrollable-y");
		setCompositionRoot(mainLayout);

		// 主要基本信息
		mainLayout.addComponent(buildMainInfo());

		// 资源信息
		mainLayout.addComponent(buildResourceInfo());

		// 财务信息
		mainLayout.addComponent(buildFinaceInfo());

		// 附件附件下载
		mainLayout.addComponent(buildAttachmentInfo());
	}

	private VerticalLayout buildAttachmentInfo() {
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.addComponents(buildFile());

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
			
		return mainLayout;
	}

	// 附件布局
	private VerticalLayout buildFile() {
		VerticalLayout filelayout = new VerticalLayout();
		Label attachLabel = new Label(StringConstants.Attachment_upload);

		Table fileTable = new Table();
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

	private VerticalLayout buildFinaceInfo() {
		VerticalLayout mainLayout = new VerticalLayout();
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

		Label LCReference = new Label(StringConstants.LC_No);
		LCReference.addStyleName("erp-control-label");
		LCReferenceLabel = new Label();
		LCReferenceLabel.addStyleName("erp-form-control");
		LCReferenceLabel.setContentMode(ContentMode.HTML);

		Label LCDesc = new Label(StringConstants.LC_SHORT_DESC);
		LCDesc.addStyleName("erp-control-label");
		LCDescLabel = new Label();
		LCDescLabel.addStyleName("erp-form-control");
		LCDescLabel.setContentMode(ContentMode.HTML);

		Label actualLCExpiryDate = new Label(StringConstants.Actual_LC_Expiry_Date);
		actualLCExpiryDate.addStyleName("erp-control-label");
		ActualLCExpiryDateValue = new Label();
		ActualLCExpiryDateValue.addStyleName("erp-form-control");
		ActualLCExpiryDateValue.setContentMode(ContentMode.HTML);

		Label LCType = new Label(StringConstants.LC_Type);
		LCType.addStyleName("erp-control-label");
		LCTypeLabel = new Label();
		LCTypeLabel.addStyleName("erp-form-control");
		LCTypeLabel.setContentMode(ContentMode.HTML);

		Label IssuingBank = new Label(StringConstants.Issuing_Bank);
		IssuingBank.addStyleName("erp-control-label");
		IssuingBankLabel = new Label();
		IssuingBankLabel.addStyleName("erp-form-control");
		IssuingBankLabel.setContentMode(ContentMode.HTML);

		Label LCDate = new Label(StringConstants.Date_of_Issue);
		LCDate.addStyleName("erp-control-label");
		LCDateLabel = new Label();
		LCDateLabel.addStyleName("erp-form-control");
		LCDateLabel.setContentMode(ContentMode.HTML);

		lcAmendMemo = new Label(StringConstants.LC_AMEND_MEMO);
		lcAmendMemo.addStyleName("erp-control-label");
		lcAmendMemo.setVisible(false);
		lcAmendMemoLabel = new Label();
		lcAmendMemoLabel.addStyleName("erp-form-control");
		lcAmendMemoLabel.setWidth("100%");
		lcAmendMemoLabel.setContentMode(ContentMode.HTML);
		lcAmendMemoLabel.setVisible(false);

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

		financeGrid.addComponent(lcAmendMemo, 0, 2);
		financeGrid.addComponent(lcAmendMemoLabel, 1, 2, 5, 2);

		return mainLayout;
	}

	private VerticalLayout buildResourceInfo() {
		VerticalLayout mainLayout = new VerticalLayout();

		HorizontalLayout detailsLayout = new HorizontalLayout();
		mainLayout.addComponents(detailsLayout);

		Label detailLabel = new Label(StringConstants.LC_Resource_Detail);
		detailsLayout.addComponent(detailLabel);
		detailsLayout.setExpandRatio(detailLabel, 1.0f);
		detailsLayout.setComponentAlignment(detailLabel, Alignment.MIDDLE_LEFT);

		mainLayout.addComponent(buildResourceTable());
		return mainLayout;
	}

	private Table buildResourceTable() {
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");
		LcResourceMappingContainer = new BeanItemContainer<LcResourceGroup>(LcResourceGroup.class);
		table.setContainerDataSource(LcResourceMappingContainer);

		table.setColumnHeader("status", "Status");
		table.setColumnHeader("resourceRef", "Resource Ref");
		table.setColumnHeader("quantity", "Total Quantity");
		table.setColumnHeader("allquantity", "Quantity");
		table.setColumnHeader("price", "Provisional Price");
		table.setColumnHeader("ppCalculation", "Provisional Price Calculation");
		table.setColumnHeader("amount", StringConstants.AMOUNT);

		table.addGeneratedColumn("status", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceGroup lcResourceGroup = (LcResourceGroup) itemId;
				Label label = new Label(lcResourceGroup.getStatus());
				label.setContentMode(ContentMode.HTML);
				return label;
			}
		});

		table.addGeneratedColumn("resourceRef", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceGroup lcResourceGroup = (LcResourceGroup) itemId;
				String beforeValue = null;
				if (lcResourceGroup.getBeforeMapping() != null)
					beforeValue = lcResourceGroup.getBeforeMapping().getResource().getResourceRef();

				String afterValue = null;
				if (lcResourceGroup.getAfterMapping() != null)
					afterValue = lcResourceGroup.getAfterMapping().getResource().getResourceRef();

				Label label = new Label(getValue(beforeValue, afterValue));
				label.setContentMode(ContentMode.HTML);
				return label;

			}
		});

		table.addGeneratedColumn("quantity", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceGroup lcResourceGroup = (LcResourceGroup) itemId;
				String beforeValue = null;
				if (lcResourceGroup.getBeforeMapping() != null)
					beforeValue = FormatUtil
							.formatBigDecimal(lcResourceGroup.getBeforeMapping().getResource().getQuantity());

				String afterValue = null;
				if (lcResourceGroup.getAfterMapping() != null)
					afterValue = FormatUtil
							.formatBigDecimal(lcResourceGroup.getAfterMapping().getResource().getQuantity());

				Label label = new Label(getValue(beforeValue, afterValue));
				label.setContentMode(ContentMode.HTML);
				return label;
			}
		});

		table.addGeneratedColumn("allquantity", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceGroup lcResourceGroup = (LcResourceGroup) itemId;
				StringBuffer beforeValue = new StringBuffer();
				if (lcResourceGroup.getBeforeMapping() != null) {
					beforeValue.append(FormatUtil.formatBigDecimal(lcResourceGroup.getBeforeMapping().getQunatity()));
					if (lcResourceGroup.getBeforeMapping().getPositiveTolerance() != null)
						beforeValue.append(" ").append("+")
								.append(FormatUtil
										.formatBigDecimal(lcResourceGroup.getBeforeMapping().getPositiveTolerance()))
								.append("%");
					if (lcResourceGroup.getBeforeMapping().getNegativeTolerance() != null)
						beforeValue
								.append(lcResourceGroup.getBeforeMapping().getPositiveTolerance() == null ? " " : "/")
								.append("-")
								.append(FormatUtil
										.formatBigDecimal(lcResourceGroup.getBeforeMapping().getNegativeTolerance()))
								.append("%");
				}

				StringBuffer afterValue = new StringBuffer();
				if (lcResourceGroup.getAfterMapping() != null) {
					afterValue.append(FormatUtil.formatBigDecimal(lcResourceGroup.getAfterMapping().getQunatity()));
					if (lcResourceGroup.getAfterMapping().getPositiveTolerance() != null)
						afterValue.append(" ").append("+")
								.append(FormatUtil
										.formatBigDecimal(lcResourceGroup.getAfterMapping().getPositiveTolerance()))
								.append("%");
					if (lcResourceGroup.getAfterMapping().getNegativeTolerance() != null)
						afterValue.append(lcResourceGroup.getAfterMapping().getPositiveTolerance() == null ? " " : "/")
								.append("-")
								.append(FormatUtil
										.formatBigDecimal(lcResourceGroup.getAfterMapping().getNegativeTolerance()))
								.append("%");
				}

				Label label = new Label(getValue(beforeValue.toString(), afterValue.toString()));
				label.setContentMode(ContentMode.HTML);
				return label;
			}
		});

		table.addGeneratedColumn("price", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceGroup lcResourceGroup = (LcResourceGroup) itemId;
				String beforeValue = null;
				if (lcResourceGroup.getBeforeMapping() != null)
					beforeValue = FormatUtil.formatBigDecimal(lcResourceGroup.getBeforeMapping().getProvisionalPrice());
				String afterValue = null;
				if (lcResourceGroup.getAfterMapping() != null)
					afterValue = FormatUtil.formatBigDecimal(lcResourceGroup.getAfterMapping().getProvisionalPrice());

				Label label = new Label(getValue(beforeValue, afterValue));
				label.setContentMode(ContentMode.HTML);
				return label;
			}
		});

		table.addGeneratedColumn("ppCalculation", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceGroup lcResourceGroup = (LcResourceGroup) itemId;
				String beforeValue = null;
				if (lcResourceGroup.getBeforeMapping() != null)
					beforeValue = lcResourceGroup.getBeforeMapping().getProvisionalPriceCalculation();
				String afterValue = null;
				if (lcResourceGroup.getAfterMapping() != null)
					afterValue = lcResourceGroup.getAfterMapping().getProvisionalPriceCalculation();

				Label label = new Label(getValue(beforeValue, afterValue));
				label.setContentMode(ContentMode.HTML);
				return label;
			}
		});

		table.addGeneratedColumn("amount", new ColumnGenerator() {
			@Override
			public Object generateCell(final Table source, final Object itemId, Object columnId) {
				LcResourceGroup lcResourceGroup = (LcResourceGroup) itemId;
				String beforeValue = null;
				if (lcResourceGroup.getBeforeMapping() != null)
					beforeValue = FormatUtil.formatBigDecimal(lcResourceGroup.getBeforeMapping().getAmount());
				String afterValue = null;
				if (lcResourceGroup.getAfterMapping() != null)
					afterValue = FormatUtil.formatBigDecimal(lcResourceGroup.getAfterMapping().getAmount());

				Label label = new Label(getValue(beforeValue, afterValue));
				label.setContentMode(ContentMode.HTML);
				return label;
			}
		});
		table.setVisibleColumns("status", "resourceRef", "quantity", "allquantity", "price", "ppCalculation", "amount");
		table.setPageLength(table.getItemIds().size());

		return table;
	}

	private GridLayout buildMainInfo() {
		// 表单布局
		GridLayout gridLayout = new GridLayout(6, 12);
		gridLayout.addStyleName("erp-form-view");
		gridLayout.setWidth("100%");
		// .......................................1
		Label Imported = new Label(StringConstants.Import_Export);
		Imported.addStyleName("erp-control-label");
		ImportedLabel = new Label();
		ImportedLabel.addStyleName("erp-form-control");
		ImportedLabel.setContentMode(ContentMode.HTML);

		Label RequestDate = new Label(StringConstants.Request_Date);
		RequestDate.addStyleName("erp-control-label");
		RequestDateLabel = new Label();
		RequestDateLabel.addStyleName("erp-form-control");
		RequestDateLabel.setContentMode(ContentMode.HTML);

		Label Status = new Label(StringConstants.Lc_status);
		Status.addStyleName("erp-control-label");
		StatusLabel = new Label();
		StatusLabel.addStyleName("erp-form-control");
		StatusLabel.setContentMode(ContentMode.HTML);

		// .......................................2
		Label SightUsance = new Label(StringConstants.Sight_Usance);
		SightUsance.addStyleName("erp-control-label");
		SightUsanceLabel = new Label();
		SightUsanceLabel.addStyleName("erp-form-control");
		SightUsanceLabel.setContentMode(ContentMode.HTML);

		Label ApplicationRule = new Label(StringConstants.Applicable_Rule);
		ApplicationRule.addStyleName("erp-control-label");
		ApplicationRuleLabel = new Label();
		ApplicationRuleLabel.addStyleName("erp-form-control");
		ApplicationRuleLabel.setContentMode(ContentMode.HTML);

		Label settlementTimes = new Label(StringConstants.Settlement_Times);
		settlementTimes.addStyleName("erp-control-label");
		settlementTimesLabel = new Label();
		settlementTimesLabel.addStyleName("erp-form-control");
		settlementTimesLabel.setContentMode(ContentMode.HTML);

		// .......................................3
		Label Applicant = new Label(StringConstants.Applicant);
		Applicant.addStyleName("erp-control-label");
		ApplicantLabel = new Label();
		ApplicantLabel.addStyleName("erp-form-control");
		ApplicantLabel.setContentMode(ContentMode.HTML);

		Label Beneficiary = new Label(StringConstants.Beneficiary);
		Beneficiary.addStyleName("erp-control-label");
		BeneficiaryLabel = new Label();
		BeneficiaryLabel.addStyleName("erp-form-control");
		BeneficiaryLabel.setContentMode(ContentMode.HTML);

		Label ReImbursement = new Label(StringConstants.TT_Reimbursement_Allowed);
		ReImbursement.addStyleName("erp-control-label");
		ReImbursementLabel = new Label();
		ReImbursementLabel.addStyleName("erp-form-control");
		ReImbursementLabel.setContentMode(ContentMode.HTML);

		// .......................................4
		Label AdvisingBank = new Label(StringConstants.Advising_Bank);
		AdvisingBank.addStyleName("erp-control-label");
		AdvisingBankLabel = new Label();
		AdvisingBankLabel.addStyleName("erp-form-control");
		AdvisingBankLabel.setContentMode(ContentMode.HTML);

		Label NegotiatingBank = new Label(StringConstants.Negotiating_Bank);
		NegotiatingBank.addStyleName("erp-control-label");
		NegotiatingBankLabel = new Label();
		NegotiatingBankLabel.addStyleName("erp-form-control");
		NegotiatingBankLabel.setContentMode(ContentMode.HTML);

		Label AvailableBy = new Label(StringConstants.Available_By);
		AvailableBy.addStyleName("erp-control-label");
		AvailableByLabel = new Label();
		AvailableByLabel.addStyleName("erp-form-control");
		AvailableByLabel.setContentMode(ContentMode.HTML);

		// .......................................5
		Label ExpiryDate = new Label(StringConstants.Date_of_Expiry);
		ExpiryDate.addStyleName("erp-control-label");
		ExpiryDateLabel = new Label();
		ExpiryDateLabel.addStyleName("erp-form-control");
		ExpiryDateLabel.setContentMode(ContentMode.HTML);

		Label PlaceOfExpiry = new Label(StringConstants.Place_of_Expiry);
		PlaceOfExpiry.addStyleName("erp-control-label");
		PlaceOfExpiryLabel = new Label();
		PlaceOfExpiryLabel.addStyleName("erp-form-control");
		PlaceOfExpiryLabel.setContentMode(ContentMode.HTML);

		Label lcBank = new Label(StringConstants.LC_BANK);
		lcBank.addStyleName("erp-control-label");
		lcBankLabel = new Label();
		lcBankLabel.addStyleName("erp-form-control");
		lcBankLabel.setContentMode(ContentMode.HTML);

		Label lcDueDate = new Label(StringConstants.LC_DUE_DATE);
		lcDueDate.addStyleName("erp-control-label");
		lcDueDateLabel = new Label();
		lcDueDateLabel.addStyleName("erp-form-control");
		lcDueDateLabel.setContentMode(ContentMode.HTML);
		
		HorizontalLayout LCAmountLayoutWraper = new HorizontalLayout();
		LCAmountLayoutWraper.setWidth("100%");
		LCAmountLayoutWraper.addStyleName("erp-form-control");

		HorizontalLayout LCAmountLayout = new HorizontalLayout();
		LCAmountLayoutWraper.addComponent(LCAmountLayout);
		// .......................................6
		Label LCAmount = new Label(StringConstants.LC_Amount);
		LCAmount.addStyleName("erp-control-label");
		LCAmountLabel = new Label();
		// LCAmountLabel.addStyleName("erp-form-control");
		LCAmountLabel.setContentMode(ContentMode.HTML);
		LCAmountLayout.addComponent(LCAmountLabel);

		Label plus = new Label(" +");
		// plus.addStyleName("erp-form-control");
		LCAmountLayout.addComponent(plus);

		// Label PositiveTolerance = new Label("Amount Positive Tolerance %");
		// PositiveTolerance.addStyleName("erp-control-label");
		PositiveToleranceLabel = new Label();
		// PositiveToleranceLabel.addStyleName("erp-form-control");
		PositiveToleranceLabel.setContentMode(ContentMode.HTML);
		LCAmountLayout.addComponent(PositiveToleranceLabel);

		Label symbol = new Label("%/-");
		// symbol.addStyleName("erp-form-control");
		LCAmountLayout.addComponent(symbol);

		// Label NegativeTolerance = new Label("Amount Negative Tolerance %");
		// NegativeTolerance.addStyleName("erp-control-label");
		NegativeToleranceLabel = new Label();
		// NegativeToleranceLabel.addStyleName("erp-form-control");
		NegativeToleranceLabel.setContentMode(ContentMode.HTML);
		LCAmountLayout.addComponent(NegativeToleranceLabel);

		Label percent = new Label("%");
		// percent.addStyleName("erp-form-control");
		LCAmountLayout.addComponent(percent);

		// .......................................7
		Label LCAmountCalculation = new Label(StringConstants.LC_Amount_Calculation);
		LCAmountCalculation.addStyleName("erp-control-label");
		LCAmountCalculation.setSizeUndefined();
		LCAmountCalculationLabel = new Label();
		LCAmountCalculationLabel.addStyleName("erp-form-control");
		LCAmountCalculationLabel.setContentMode(ContentMode.HTML);

		Label LCCurrency = new Label(StringConstants.LC_Currency);
		LCCurrency.addStyleName("erp-control-label");
		LCCurrencyLabel = new Label();
		LCCurrencyLabel.addStyleName("erp-form-control");
		LCCurrencyLabel.setContentMode(ContentMode.HTML);

		// .......................................8
		Label UsanceDays = new Label(StringConstants.Usance_Days);
		UsanceDays.addStyleName("erp-control-label");
		UsanceDaysLabel = new Label();
		UsanceDaysLabel.addStyleName("erp-form-control");
		UsanceDaysLabel.setContentMode(ContentMode.HTML);

		Label AnnualInterestRate = new Label(StringConstants.UIRPA);
		AnnualInterestRate.addStyleName("erp-control-label erp-verticalAlign-top");
		AnnualInterestRateLabel = new Label();
		AnnualInterestRateLabel.addStyleName("erp-form-control");
		AnnualInterestRateLabel.setContentMode(ContentMode.HTML);

		// .......................................9
		Label DocPresentationDays = new Label(StringConstants.Presentation);
		DocPresentationDays.addStyleName("erp-control-label");
		DocPresentationDaysLabel = new Label();
		DocPresentationDaysLabel.addStyleName("erp-form-control");
		DocPresentationDaysLabel.setContentMode(ContentMode.HTML);

		Label Presentation = new Label(StringConstants.Presentation_Days);
		Presentation.addStyleName("erp-control-label");
		PresentationLabel = new Label();
		PresentationLabel.addStyleName("erp-form-control");
		PresentationLabel.setContentMode(ContentMode.HTML);

		Label PresentationBasis = new Label(StringConstants.Presentation_Basis);
		PresentationBasis.addStyleName("erp-control-label");
		PresentationBasisLabel = new Label();
		PresentationBasisLabel.addStyleName("erp-form-control");
		PresentationBasisLabel.setContentMode(ContentMode.HTML);

		// .......................................10
		Label PartialShipmentAllowed = new Label(StringConstants.Partial_Shipment_Allowed);
		PartialShipmentAllowed.addStyleName("erp-control-label");
		PartialShipmentAllowedLabel = new Label();
		PartialShipmentAllowedLabel.addStyleName("erp-form-control");
		PartialShipmentAllowedLabel.setContentMode(ContentMode.HTML);

		Label TranshipmentAllowed = new Label(StringConstants.Transhipment_Allowed);
		TranshipmentAllowed.addStyleName("erp-control-label");
		TranshipmentAllowedLabel = new Label();
		TranshipmentAllowedLabel.addStyleName("erp-form-control");
		TranshipmentAllowedLabel.setContentMode(ContentMode.HTML);

		Label LatestShipmentDate = new Label(StringConstants.Latest_Shipment_Date);
		LatestShipmentDate.addStyleName("erp-control-label");
		LatestShipmentDateLabel = new Label();
		LatestShipmentDateLabel.addStyleName("erp-form-control");
		LatestShipmentDateLabel.setContentMode(ContentMode.HTML);
		
		
		Label CommentsLabel = new Label(StringConstants.Comment);
		CommentsLabel.addStyleName("erp-control-label");
		CommentsValue = new Label();
		CommentsValue.addStyleName("erp-form-control");
		CommentsValue.setContentMode(ContentMode.HTML);
		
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
		gridLayout.addComponent(PlaceOfExpiryLabel, 3, 4, 5, 4);

		gridLayout.addComponent(lcBank, 0, 5);
		gridLayout.addComponent(lcBankLabel, 1, 5, 3, 5);
		gridLayout.addComponent(lcDueDate, 4, 5);
		gridLayout.addComponent(lcDueDateLabel, 5, 5);

		gridLayout.addComponent(LCAmount, 0, 6);
		gridLayout.addComponent(LCAmountLayoutWraper, 1, 6, 5, 6);

		gridLayout.addComponent(LCAmountCalculation, 0, 7);
		gridLayout.addComponent(LCAmountCalculationLabel, 1, 7);
		gridLayout.addComponent(LCCurrency, 2, 7);
		gridLayout.addComponent(LCCurrencyLabel, 3, 7, 5, 7);

		gridLayout.addComponent(UsanceDays, 0, 8);
		gridLayout.addComponent(UsanceDaysLabel, 1, 8);
		gridLayout.addComponent(AnnualInterestRate, 2, 8);
		gridLayout.addComponent(AnnualInterestRateLabel, 3, 8, 5, 8);

		gridLayout.addComponent(DocPresentationDays, 0, 9);
		gridLayout.addComponent(DocPresentationDaysLabel, 1, 9);
		gridLayout.addComponent(Presentation, 2, 9);
		gridLayout.addComponent(PresentationLabel, 3, 9);
		gridLayout.addComponent(PresentationBasis, 4, 9);
		gridLayout.addComponent(PresentationBasisLabel, 5, 9);

		gridLayout.addComponent(PartialShipmentAllowed, 0, 10);
		gridLayout.addComponent(PartialShipmentAllowedLabel, 1, 10);
		gridLayout.addComponent(TranshipmentAllowed, 2, 10);
		gridLayout.addComponent(TranshipmentAllowedLabel, 3, 10);
		gridLayout.addComponent(LatestShipmentDate, 4, 10);
		gridLayout.addComponent(LatestShipmentDateLabel, 5, 10);

		gridLayout.addComponent(CommentsLabel,0,11);
		gridLayout.addComponent(CommentsValue,1,11,5,11);
		
		return gridLayout;
	}

	public void initData(LetterofcreditHist before, LetterofcreditHist after, boolean isVisible,
			boolean isVisibleStatus, boolean isVisibleAmendMemo) {
		initMainInfoData(before, after);
		initFinaceData(before, after, isVisibleAmendMemo);
		initResourceData(before, after, isVisibleStatus);
		initAttachmentData(before, after);
		initDownData(before, after, isVisible);
	}

	private void initMainInfoData(LetterofcreditHist before, LetterofcreditHist after) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		String beforeValue = null;
		String afterValue = null;

		//
		beforeValue = before.getImported();
		afterValue = after.getImported();
		ImportedLabel.setValue(getValue(beforeValue, afterValue));

		//
		if (before.getRequestDate() == null) {
			beforeValue = null;
		} else {
			beforeValue = sdf.format(before.getRequestDate());
		}

		if (after.getRequestDate() == null) {
			afterValue = null;
		} else {
			afterValue = sdf.format(after.getRequestDate());
		}
		RequestDateLabel.setValue(getValue(beforeValue, afterValue));

		//
		beforeValue = before.getStatus().getName();
		afterValue = after.getStatus().getName();
		Integer editTimes = after.getEditTimes();
		if (editTimes > 0) {
			StatusLabel.setValue(getValue(beforeValue, afterValue) + " (Edited)");
		} else {
			StatusLabel.setValue(getValue(beforeValue, afterValue));
		}

		//
		beforeValue = before.getSightUsance();
		afterValue = after.getSightUsance();
		SightUsanceLabel.setValue(getValue(beforeValue, afterValue));
		//
		if (before.getApplicationRule() == null) {
			beforeValue = null;
		} else {
			beforeValue = before.getApplicationRule().getName();
		}
		if (after.getApplicationRule() == null) {
			afterValue = null;
		} else {
			afterValue = after.getApplicationRule().getName();
		}
		ApplicationRuleLabel.setValue(getValue(beforeValue, afterValue));
		//
		if (before.getSettlementTimes() == null) {
			beforeValue = null;
		} else {
			beforeValue = before.getSettlementTimes().getName();
		}
		if (after.getSettlementTimes() == null) {
			afterValue = null;
		} else {
			afterValue = after.getSettlementTimes().getName();
		}
		settlementTimesLabel.setValue(getValue(beforeValue, afterValue));

		//
		if (before.getApplicant() == null) {
			beforeValue = null;
		} else {
			beforeValue = before.getApplicant().getCompanyName();
		}
		if (after.getApplicant() == null) {
			afterValue = null;
		} else {
			afterValue = after.getApplicant().getCompanyName();
		}
		ApplicantLabel.setValue(getValue(beforeValue, afterValue));
		//
		if (before.getCounterparty() == null) {
			beforeValue = null;
		} else {
			beforeValue = before.getCounterparty().getCompanyName();
		}
		if (after.getCounterparty() == null) {
			afterValue = null;
		} else {
			afterValue = after.getCounterparty().getCompanyName();
		}
		BeneficiaryLabel.setValue(getValue(beforeValue, afterValue));
		//
		beforeValue = before.getReImbursement();
		afterValue = after.getReImbursement();
		ReImbursementLabel.setValue(getValue(beforeValue, afterValue));

		//
		if (before.getAdvisingBank() == null) {
			beforeValue = null;
		} else {
			beforeValue = before.getAdvisingBank().getCompanyCode();
		}
		if (after.getAdvisingBank() == null) {
			afterValue = null;
		} else {
			afterValue = after.getAdvisingBank().getCompanyCode();
		}
		AdvisingBankLabel.setValue(getValue(beforeValue, afterValue));
		//
		if (before.getNegotiatingBank() == null) {
			beforeValue = null;
		} else {
			beforeValue = before.getNegotiatingBank().getCompanyCode();
		}
		if (after.getNegotiatingBank() == null) {
			afterValue = null;
		} else {
			afterValue = after.getNegotiatingBank().getCompanyCode();
		}
		NegotiatingBankLabel.setValue(getValue(beforeValue, afterValue));
		//
		if (before.getAvailableByBank() == null) {
			beforeValue = null;
		} else {
			beforeValue = before.getAvailableByBank().getName();
		}
		if (after.getAvailableByBank() == null) {
			afterValue = null;
		} else {
			afterValue = after.getAvailableByBank().getName();
		}
		AvailableByLabel.setValue(getValue(beforeValue, afterValue));

		//
		if (before.getLcCurrency() == null) {
			beforeValue = null;
		} else {
			beforeValue = before.getLcCurrency().getName();
		}
		if (after.getLcCurrency() == null) {
			afterValue = null;
		} else {
			afterValue = after.getLcCurrency().getName();
		}
		LCCurrencyLabel.setValue(getValue(beforeValue, afterValue));
		//
		if (StringUtils.isTrimEmpty(before.getExpiryDateDesc())) {
			beforeValue = null;
		} else {
			if (before.getExpiryDateDesc().startsWith("DD")) {
				String expiryDateName = before.getExpiryDateDesc();
				expiryDateName = expiryDateName.substring(2);
				beforeValue = expiryDateName;
			} else
				beforeValue = before.getExpiryDateDesc();
		}
		if (StringUtils.isTrimEmpty(after.getExpiryDateDesc())) {
			afterValue = null;
		} else {
			if (after.getExpiryDateDesc().startsWith("DD")) {
				String expiryDateName = after.getExpiryDateDesc();
				expiryDateName = expiryDateName.substring(2);
				afterValue = expiryDateName;
			} else
				afterValue = after.getExpiryDateDesc();
		}
		ExpiryDateLabel.setValue(getValue(beforeValue, afterValue));
		//
		if (before.getPlaceOfExpiry() == null) {
			beforeValue = null;
		} else {
			beforeValue = before.getPlaceOfExpiry().getName();
		}
		if (after.getPlaceOfExpiry() == null) {
			afterValue = null;
		} else {
			afterValue = after.getPlaceOfExpiry().getName();
		}
		PlaceOfExpiryLabel.setValue(getValue(beforeValue, afterValue));
		//
		if (before.getLcAmount() == null) {
			beforeValue = null;
		} else {
			beforeValue = NumberUtils.numberToString(before.getLcAmount(), true);
		}
		if (after.getLcAmount() == null) {
			afterValue = null;
		} else {
			afterValue = NumberUtils.numberToString(after.getLcAmount(), true);
		}
		LCAmountLabel.setValue(getValue(beforeValue, afterValue));
		//
		if (before.getUsanceDays() == null) {
			beforeValue = null;
		} else {
			beforeValue = before.getUsanceDays().toString();
		}
		if (after.getUsanceDays() == null) {
			afterValue = null;
		} else {
			afterValue = after.getUsanceDays().toString();
		}
		UsanceDaysLabel.setValue(getValue(beforeValue, afterValue));
		//
		if (before.getPositiveTolerance() == null) {
			beforeValue = null;
		} else {
			beforeValue = NumberUtils.bigDecimalToString(before.getPositiveTolerance());
		}
		if (after.getPositiveTolerance() == null) {
			afterValue = null;
		} else {
			afterValue = NumberUtils.bigDecimalToString(after.getPositiveTolerance());
		}
		PositiveToleranceLabel.setValue(getValue(beforeValue, afterValue));
		//
		if (before.getNegativeTolerance() == null) {
			beforeValue = null;
		} else {
			beforeValue = NumberUtils.bigDecimalToString(before.getNegativeTolerance());
		}
		if (after.getNegativeTolerance() == null) {
			afterValue = null;
		} else {
			afterValue = NumberUtils.bigDecimalToString(after.getNegativeTolerance());
		}
		NegativeToleranceLabel.setValue(getValue(beforeValue, afterValue));
		//
		if (before.getDocPresentationDays() == null) {
			beforeValue = null;
		} else {
			beforeValue = before.getDocPresentationDays().toString();
		}
		if (after.getDocPresentationDays() == null) {
			afterValue = null;
		} else {
			afterValue = after.getDocPresentationDays().toString();
		}
		DocPresentationDaysLabel.setValue(getValue(beforeValue, afterValue));
		//
		beforeValue = before.getPresentation();
		afterValue = after.getPresentation();
		PresentationLabel.setValue(getValue(beforeValue, afterValue));
		//
		if (before.getPresentationBasis() == null) {
			beforeValue = null;
		} else {
			beforeValue = before.getPresentationBasis().getName();
		}
		if (after.getPresentationBasis() == null) {
			afterValue = null;
		} else {
			afterValue = after.getPresentationBasis().getName();
		}
		PresentationBasisLabel.setValue(getValue(beforeValue, afterValue));
		//
		beforeValue = before.getPartialShipmentAllowed();
		afterValue = after.getPartialShipmentAllowed();
		PartialShipmentAllowedLabel.setValue(getValue(beforeValue, afterValue));
		//
		beforeValue = before.getTranshipmentAllowed();
		afterValue = after.getTranshipmentAllowed();
		TranshipmentAllowedLabel.setValue(getValue(beforeValue, afterValue));
		//
		beforeValue = before.getLcAmountCalculation();
		afterValue = after.getLcAmountCalculation();
		LCAmountCalculationLabel.setValue(getValue(beforeValue, afterValue));
		//
		beforeValue = NumberUtils.bigDecimalToString(before.getAnnualInterestRate());
		afterValue = NumberUtils.bigDecimalToString(after.getAnnualInterestRate());
		AnnualInterestRateLabel.setValue(getValue(beforeValue, afterValue));
		//
		if (before.getLatestShipmentDate() == null) {
			beforeValue = null;
		} else {
			beforeValue = sdf.format(before.getLatestShipmentDate());
		}
		if (after.getLatestShipmentDate() == null) {
			afterValue = null;
		} else {
			afterValue = sdf.format(after.getLatestShipmentDate());
		}
		LatestShipmentDateLabel.setValue(getValue(beforeValue, afterValue));
		
		if (before.getComments() == null) {
			beforeValue = null;
		} else {
			beforeValue = before.getComments();
		}
		if (after.getComments() == null) {
			afterValue = null;
		} else {
			afterValue = after.getComments();
		}
		CommentsValue.setValue(getValue(beforeValue, afterValue));
		
		//Get LC Due Date From Contract to Display
		List<LcResourceHistMapping> afterMappings = buildResourceData(after);
		String paymentDueDatevalue = "";
		String txt = "";
		Contract contract = new Contract();
		Contractresource contractresource = new Contractresource() ;
		if(afterMappings.size()>0){
			LcResourceHistMapping lcresource = afterMappings.get(0);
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
			}  else if (preName.startsWith("CS")&&contract.getSignedDate()!=null) {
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
							if(event.getEventTime()!=null) {
								Calendar lastTime = Calendar.getInstance();
								lastTime.setTime(event.getEventTime());
								lastTime.add(Calendar.DAY_OF_YEAR, lastDay);
								txt = sdf.format(lastTime.getTime());
							}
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

	}

	private void initFinaceData(LetterofcreditHist before, LetterofcreditHist after, boolean isVisibleAmendMemo) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		String beforeValue = null;
		String afterValue = null;

		beforeValue = before.getLcReference();
		afterValue = after.getLcReference();
		LCReferenceLabel.setValue(getValue(beforeValue, afterValue));
		//
		beforeValue = before.getLcShortDesc();
		afterValue = after.getLcShortDesc();
		LCDescLabel.setValue(getValue(beforeValue, afterValue));
		//
		if (before.getActualLCExpiryDate() == null) {
			beforeValue = null;
		} else {
			beforeValue = sdf.format(before.getActualLCExpiryDate());
		}
		if (after.getActualLCExpiryDate() == null) {
			afterValue = null;
		} else {
			afterValue = sdf.format(after.getActualLCExpiryDate());
		}
		ActualLCExpiryDateValue.setValue(getValue(beforeValue, afterValue));

		if (before.getLcType() == null) {
			beforeValue = null;
		} else {
			beforeValue = before.getLcType().getName();
		}
		if (after.getLcType() == null) {
			afterValue = null;
		} else {
			afterValue = after.getLcType().getName();
		}
		LCTypeLabel.setValue(getValue(beforeValue, afterValue));
		//
		if (before.getIssueBank() == null) {
			beforeValue = null;
		} else {
			beforeValue = before.getIssueBank().getCompanyCode();
		}
		if (after.getIssueBank() == null) {
			afterValue = null;
		} else {
			afterValue = after.getIssueBank().getCompanyCode();
		}
		IssuingBankLabel.setValue(getValue(beforeValue, afterValue));
		//
		if (before.getLcDate() == null) {
			beforeValue = null;
		} else {
			beforeValue = sdf.format(before.getLcDate());
		}
		if (after.getLcDate() == null) {
			afterValue = null;
		} else {
			afterValue = sdf.format(after.getLcDate());
		}
		LCDateLabel.setValue(getValue(beforeValue, afterValue));

		if (isVisibleAmendMemo) {
			lcAmendMemo.setVisible(true);
			lcAmendMemoLabel.setVisible(true);
			beforeValue = before.getAmendMemo();
			afterValue = after.getAmendMemo();
			lcAmendMemoLabel.setValue(getValue(beforeValue, beforeValue));
		}
		// update lc bank
		// after

		updateLcBankValue(after);
	}

	/**
	 * 根据资源显示LC的银行
	 */
	private void updateLcBankValue(LetterofcreditHist after) {
		Letterofcredit letterofcredit = after.getLc();
		List<LcResourceMapping> LcResourceMappingList = lCResourceService.findByLetterofcredit(letterofcredit);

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
					List<Letterofcredit> lcs = lCResourceService.findLCByResource(exportResource);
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
				List<Letterofcredit> lcs = lCResourceService.findLCByResource(resource.getCounterpartyResource());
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

		lcBankLabel.setValue(lcBankValueStringBuffer.toString());
	}

	private void initResourceData(LetterofcreditHist before, LetterofcreditHist after, boolean isVisibleStatus) {
		List<LcResourceHistMapping> beforeMappings = buildResourceData(before);
		List<LcResourceHistMapping> afterMappings = buildResourceData(after);

		List<LcResourceGroup> lcResourceGroups = new ArrayList<>();
		// 记录After中与Before对应的数据项
		List<Integer> temps = new ArrayList<>();
		for (int i = 0; i < beforeMappings.size(); i++) {
			LcResourceGroup lcResourceGroup = new LcResourceGroup();
			LcResourceHistMapping bm = beforeMappings.get(i);
			LcResourceHistMapping am = null;

			for (int j = 0; j < afterMappings.size(); j++) {
				LcResourceHistMapping afterMapping = afterMappings.get(j);

				if (bm.getResource().getId().equals(afterMapping.getResource().getId())) {
					am = afterMapping;
					temps.add(j);
					break;
				}
			}

			lcResourceGroup.setBeforeMapping(bm);
			lcResourceGroup.setAfterMapping(am);
			lcResourceGroups.add(lcResourceGroup);
		}
		// 删除重复的
		Collections.reverse(temps);
		for (Integer temp : temps) {
			afterMappings.remove(temp.intValue());
		}
		for (int x = 0; x < afterMappings.size(); x++) {
			LcResourceGroup lcResourceGroup = new LcResourceGroup();
			lcResourceGroup.setBeforeMapping(null);
			lcResourceGroup.setAfterMapping(afterMappings.get(x));
			lcResourceGroups.add(lcResourceGroup);
		}

		LcResourceMappingContainer.removeAllItems();
		LcResourceMappingContainer.addAll(lcResourceGroups);

		if (isVisibleStatus) {
			table.setVisibleColumns("status", "resourceRef", "quantity", "allquantity", "price", "ppCalculation",
					"amount");
		} else {
			table.setVisibleColumns("resourceRef", "quantity", "allquantity", "price", "ppCalculation", "amount");
		}
	}

	private List<LcResourceHistMapping> buildResourceData(LetterofcreditHist lchist) {
		List<LcResourceHistMapping> mappings = new ArrayList<>();
		// 说明是转换过来的。
		if (lchist.getId() == null) {
			List<LcResourceMapping> lcMappings = lCResourceService.findByLetterofcredit(lchist.getLc());
			for (LcResourceMapping lcResourceMapping : lcMappings) {
				mappings.add(buildLcResourceHistMapping(lcResourceMapping));
			}
		} else {
			mappings.addAll(lCResourceHistService.findByLetterofcreditHist(lchist));
		}
		return mappings;
	}

	private void initAttachmentData(LetterofcreditHist before, LetterofcreditHist after) {
		List<ContractEventFile> contractEventFileListt = contractEventFileService
				.findByEventLinkTypeAndEventLinkId("LC", before.getLc().getId());

		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileListt);
	}

	private LcResourceHistMapping buildLcResourceHistMapping(LcResourceMapping lcResourceMapping) {
		LcResourceHistMapping lcResourceHistMapping = new LcResourceHistMapping();
		lcResourceHistMapping.setAmount(lcResourceMapping.getAmount());
		lcResourceHistMapping.setLatestShipmentDate(lcResourceMapping.getLatestShipmentDate());
		lcResourceHistMapping.setMoisture(lcResourceMapping.getMoisture());
		lcResourceHistMapping.setNegativeTolerance(lcResourceMapping.getNegativeTolerance());
		lcResourceHistMapping.setPositiveTolerance(lcResourceMapping.getPositiveTolerance());
		lcResourceHistMapping.setProvisionalPrice(lcResourceMapping.getProvisionalPrice());
		lcResourceHistMapping.setProvisionalPriceCalculation(lcResourceMapping.getProvisionalPriceCalculation());
		lcResourceHistMapping.setQunatity(lcResourceMapping.getQunatity());
		lcResourceHistMapping.setResource(lcResourceMapping.getResource());
		return lcResourceHistMapping;
	}

	private void initDownData(LetterofcreditHist before, LetterofcreditHist after, boolean isVisible) {
		if (!isVisible) {
			return;
		}

		// Lc Ref
		String lcRef = StringUtils.isTrimEmpty(before.getLcReference()) ? "" : before.getLcReference() + " ";

		// 数据转换
		Letterofcredit lc = buildLetterofcredit(before);
		List<LcResourceMapping> lcResourceList = buildLcResourceMappings(before);

		//
		LCApplication lcApplication = context.getBean(LCApplication.class);
		LCExcelTemplate lcApplicationTemplate = context.getBean(LCExcelTemplate.class);
		StreamResource lcApplicationResource = new StreamResource(lcApplicationTemplate, lcRef + "LC_Application.xlsx");
		FileDownloader lcApplicationDownloader = new FileDownloader(lcApplicationResource);
		lcApplicationDownloader.extend(lcApplicationDownload);
		lcApplicationDownload.setVisible(true);
		lcApplicationDownload.addClickListener(e->{
			// 根据合同数据以及模板文件，进行初始化
			lcApplicationTemplate.initData(lcApplication.getConfig(lc, lcResourceList), "LC_Application.xlsx");
		});

		StreamSourceAsWordTemplate wordTemplate = context.getBean(StreamSourceAsWordTemplate.class);
		ImportApproval importApproval = context.getBean(ImportApproval.class);

		// 根据合同数据以及模板文件，进行初始化

		DownloaderUtil importApprovalDownloader = new DownloaderUtil(wordTemplate, lcRef + "Import_Approval.docx");
		importApprovalDownloader.extend(importApprovalDownload);
		importApprovalDownload.setVisible(true);
		importApprovalDownload.addClickListener(e->{
			wordTemplate.initData(importApproval.getConfig(lc), StringConstants.ImportApprovalWordTemplateName);
		});

		// ERP-407
		if (before.getCounterparty() != null && StringUtils.equals(before.getCounterparty().getCompanyCode(),
				CompanyEnum.getInstance().CHICHESTER.getCode())) {
			// 这个摸版只限于LC Beneficiary CHICHESTER METALS PTY LTD。可以让选择 3种开证方式 1. 固定价 2.
			// 指数价不含二次 3.指数价含二次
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
			wordTemplate_95_CFR.initData(lc_CHICHESTER.getConfig(lc), StringConstants.CHICHESTER_LC_95_PCT_CER);

			DownloaderUtil downloader_95_CFR = new DownloaderUtil(wordTemplate_95_CFR, "CHICHESTER LC 95 pct CFR.docx");
			downloader_95_CFR.extend(download_95_CFR);

			// 指数价含二次
			issuingMethod.addItem("95 pct");
			issuingMethod.setItemCaption("95 pct", "95 pct of the shipment value");

			Button download_95 = new Button("Download :CHICHESTER LC");
			download_95.addStyleName("erp-btn erp-primary");

			StreamSourceAsWordTemplate wordTemplate_95 = context.getBean(StreamSourceAsWordTemplate.class);
			wordTemplate_95.initData(lc_CHICHESTER.getConfig(lc), StringConstants.CHICHESTER_LC_95_PCT);

			DownloaderUtil downloader_95 = new DownloaderUtil(wordTemplate_95, "CHICHESTER LC 95 pct.docx");
			downloader_95.extend(download_95);

			// 固定价
			issuingMethod.addItem("100 pct");
			issuingMethod.setItemCaption("100 pct", "100 pct of the shipment value");

			Button download_100 = new Button("Download :CHICHESTER LC");
			download_100.addStyleName("erp-btn erp-primary");

			StreamSourceAsWordTemplate wordTemplate_100 = context.getBean(StreamSourceAsWordTemplate.class);
			wordTemplate_100.initData(lc_CHICHESTER.getConfig(lc), StringConstants.CHICHESTER_LC_100_PCT);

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

	private List<LcResourceMapping> buildLcResourceMappings(LetterofcreditHist before) {
		List<LcResourceMapping> mappings = new ArrayList<>();
		if (before.getId() == null) {
			mappings.addAll(lCResourceService.findByLetterofcredit(before.getLc()));
		} else {
			List<LcResourceHistMapping> histMappings = lCResourceHistService.findByLetterofcreditHist(before);
			for (LcResourceHistMapping histMapping : histMappings) {
				mappings.add(buildLcResourceMapping(histMapping));
			}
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
		lc.setSettlementTimes(letterofcreditHist.getSettlementTimes());
		lc.setEditTimes(letterofcreditHist.getEditTimes());

		return lc;
	}

	private String getValue(String beforeValue, String afterValue) {
		if (beforeValue == null) {
			beforeValue = "";
		}
		if (afterValue == null) {
			afterValue = "";
		}
		if (beforeValue.equals(afterValue)) {
			return beforeValue;
		}
		return "<span class=\"erp-txt-lineth\">" + beforeValue + "</span> <span class=\"erp-txt-red\">" + afterValue
				+ "</span>";

	}

	private class LcResourceGroup {

		private LcResourceHistMapping beforeMapping;
		private LcResourceHistMapping afterMapping;

		public LcResourceHistMapping getBeforeMapping() {
			return beforeMapping;
		}

		public void setBeforeMapping(LcResourceHistMapping beforeMapping) {
			this.beforeMapping = beforeMapping;
		}

		public LcResourceHistMapping getAfterMapping() {
			return afterMapping;
		}

		public void setAfterMapping(LcResourceHistMapping afterMapping) {
			this.afterMapping = afterMapping;
		}

		public String getStatus() {
			String value = "";
			if (beforeMapping == null && afterMapping != null) {
				value = "Insert";
			} else if (beforeMapping != null && afterMapping == null) {
				value = "Delete";
			} else if (beforeMapping == null && afterMapping == null) {
				value = "Exception";
			} else {
				if (beforeMapping.isLike(afterMapping))
					value = "";
				else {
					value = "Update";
				}
			}
			return value;
		}
	}
}
