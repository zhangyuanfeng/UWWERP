package com.bpt.ui.view.physical.Contract.LC.lcamend;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import javax.annotation.PostConstruct;

import org.activiti.engine.FormService;
import org.activiti.engine.RepositoryService;
import org.activiti.engine.TaskService;
import org.activiti.engine.repository.ProcessDefinition;
import org.activiti.engine.task.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.entity.LcResourceHistMapping;
import com.bpt.entity.LcResourceMapping;
import com.bpt.entity.Letterofcredit;
import com.bpt.entity.LetterofcreditHist;
import com.bpt.entity.Place;
import com.bpt.entity.User;
import com.bpt.service.ActivityControlService;
import com.bpt.service.CompanyService;
import com.bpt.service.ContractEventFileService;
import com.bpt.service.ContractShipmentEventService;
import com.bpt.service.FtpService;
import com.bpt.service.ItemService;
import com.bpt.service.LCResourceHistService;
import com.bpt.service.LCResourceService;
import com.bpt.service.LCService;
import com.bpt.service.LetterofcreditHistoryService;
import com.bpt.service.PlaceService;
import com.bpt.ui.component.ErpComboBox;
import com.bpt.ui.component.FilePreviewWindow;
import com.bpt.ui.component.MessageBox;
import com.bpt.ui.view.physical.Contract.BrowContractDetailWindow;
import com.bpt.ui.view.physical.Contract.LC.AddLC;
import com.bpt.ui.view.physical.Contract.LC.AddLCDetailWindow;
import com.bpt.ui.view.physical.Contract.LC.LCRefresh;
import com.bpt.util.FtpFileReceiver;
import com.bpt.util.NotificationUtil;
import com.bpt.util.NumberUtils;
import com.bpt.util.StringUtils;
import com.constant.ItemConstants;
import com.constant.ItemEnum;
import com.constant.StringConstants;
import com.vaadin.v7.data.Validator.InvalidValueException;
import com.vaadin.v7.data.util.BeanItemContainer;
import com.vaadin.v7.data.validator.RegexpValidator;
import com.vaadin.v7.data.validator.StringLengthValidator;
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
import com.vaadin.v7.ui.OptionGroup;
import com.vaadin.v7.ui.Table;
import com.vaadin.v7.ui.Table.ColumnGenerator;
import com.vaadin.v7.ui.TextField;
import com.vaadin.ui.UI;
import com.vaadin.v7.ui.Upload;
import com.vaadin.v7.ui.Upload.SucceededEvent;
import com.vaadin.v7.ui.Upload.SucceededListener;
import com.vaadin.v7.ui.VerticalLayout;
import com.vaadin.ui.Window;

@SuppressWarnings("serial")
@Component
@Scope("prototype")
public class LCAmendWindow extends Window implements AddLC {

	private OptionGroup ImportedValue;
	private DateField RequestDateValue;
	private TextField StatusValue;
	private OptionGroup SightUsanceValue;
	private ComboBox LCTypeValue;
	private ComboBox ApplicationRuleValue;
	private ComboBox SettlementTimesValue;
	private ComboBox ApplicantValue;
	private BeanItemContainer<Company> ApplicantValueContainer;
	private ErpComboBox BeneficiaryValue;
	private BeanItemContainer<Company> BeneficiaryValueContainer;
	private OptionGroup ReImbursementValue;
	private ErpComboBox IssuingBankValue;
	private ErpComboBox AdvisingBankValue;
	private ErpComboBox NegotiatingBankValue;
	private DateField LCDateValue;
	private ComboBox ExpiryDatePre;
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
	private TextField lcAmendNoValue;
	private TextField lcAmendMemoValue;
	private DateField LatestShipmentDateValue;
	// private DateField LatestOpenDateValue;
	private ComboBox availableByBankValue;
	private TextField CommentsValue;
	

	private Table table;

	private Button submit;
	private Button editButton;

	private Contract contract;

	private Letterofcredit lc;
	private List<LcResourceMapping> LcResourceMappingList;

	/* 文件上传 */
	private BeanItemContainer<ContractEventFile> contractEventFileContainer;
	private Upload upload;
	private FtpFileReceiver receiver;
	private Table fileTable;
	private Set<ContractEventFile> contractEventFileList = new HashSet<ContractEventFile>();

	@Autowired
	private ItemService itemService;
	@Autowired
	private CompanyService companyService;
	@Autowired
	private PlaceService placeService;
	@Autowired
	private LCResourceService lcResourceService;
	@Autowired
	private LCService lcService;
	@Autowired
	private LetterofcreditHistoryService lcHistoryService;
	@Autowired
	private LCResourceHistService lcResourceHistService;
	@Autowired
	private ApplicationContext context;
	@Autowired
	private ContractEventFileService contractEventFileService;
	@Autowired
	private ContractShipmentEventService contractShipmentEventService;
	@Autowired
	private ApplicationConfiguration applicationConfiguration;

	private LCRefresh lcRefresh;

	@Autowired
	private RepositoryService repositoryService;
	@Autowired
	private TaskService taskService;
	@Autowired
	private FormService formService;
	@Autowired
	private FtpService ftpService;
	@Autowired
	private ActivityControlService activityControlService;
	private BeanItemContainer<LcResourceMapping> LcResourceMappingContainer;

	public LCAmendWindow(LCRefresh lcRefresh) {
		super();
		this.lcRefresh = lcRefresh;

		/*
		 * itemService = context.getBean(ItemService.class); companyService =
		 * context.getBean(CompanyService.class); placeService =
		 * context.getBean(PlaceService.class); lcService =
		 * context.getBean(LCService.class); lcResourceService =
		 * context.getBean(LCResourceService.class); repositoryService =
		 * context.getBean(RepositoryService.class); formService =
		 * context.getBean(FormService.class); lcHistoryService =
		 * context.getBean(LetterofcreditHistoryService.class); lcResourceHistService =
		 * context.getBean(LCResourceHistService.class);
		 */

	}

	@PostConstruct
	private void init() {
		LcResourceMappingList = new Vector<>();

		initUI();
		initEvent();
	}

	public void initUI() {
		setWidth("1200px");
		setCaption(StringConstants.Edit_LC);
		setModal(true);

		// 主布局
		VerticalLayout mainLayout = new VerticalLayout();
		mainLayout.setHeight("600px");
		mainLayout.addStyleName("erp-p-15  erp-componentAutoHeight erp-scrollable-y");
		mainLayout.setSpacing(true);
		setContent(mainLayout);
		// 信用证信息编辑布局
		GridLayout gridUp = buildGridUp();
		mainLayout.addComponent(gridUp);
		// 信用证资源编辑按钮
		HorizontalLayout horLayout = buildHor();
		mainLayout.addComponent(horLayout);
		// 信用证资源显示table
		Table tableLCRes = buildTable();
		mainLayout.addComponent(tableLCRes);
		// 信用证信息编辑布局
		GridLayout gridDown = buildGridDown();
		mainLayout.addComponent(gridDown);

		// 信用证银行信息编辑布局
		VerticalLayout financeLayout = buildFince();
		mainLayout.addComponent(financeLayout);

		// 附件表格布局
		VerticalLayout fileTable = buildFileTable();
		mainLayout.addComponents(fileTable);

		// 提交按钮
		HorizontalLayout actionLayout = buildBtn();
		mainLayout.addComponent(actionLayout);
	}

	private VerticalLayout buildFileTable() {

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
				Button deleteBtn = new Button(FontAwesome.TRASH_O);
				deleteBtn.addClickListener(e -> {
					// 删除的弹窗
					UI.getCurrent().addWindow(buildDeleteFileMessageBox(contractEventFile));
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
					}
					
				} else {
					NotificationUtil.error("Please select the correct file upload ");
				}
			}
		});
		return filelayout;

	}

	public MessageBox buildDeleteFileMessageBox(ContractEventFile contractEventFile) {
		MessageBox box = new MessageBox();
		box.setBtnDeleteIcon();
		box.setInfo("Are you sure you want to delete ？");
		box.setYesBtnEvent(e -> {
			box.close();
			deleteFile(contractEventFile);
		});
		box.setNoBtnEvent(e -> {
			box.close();
		});
		return box;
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

	public void initEvent() {
		ApplicantValue.addValueChangeListener(e -> {
			try {
				ApplicantValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				ApplicantValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		BeneficiaryValue.addValueChangeListener(e -> {
			try {
				BeneficiaryValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				BeneficiaryValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		ExpiryDatePre.addValueChangeListener(e -> {
			if (ExpiryDatePre.getValue() != null) {
				if (ExpiryDatePre.getValue().equals("DD")) {
					ExpiryDateDte.setVisible(true);
					ExpiryDateDte.setRequired(true);
					ExpiryDateTxt.setVisible(false);
				} else {
					ExpiryDateDte.setVisible(false);
					ExpiryDateTxt.setVisible(true);
					ExpiryDateTxt.setRequired(true);
				}
			}
		});

		AdvisingBankValue.addValueChangeListener(e -> {
			if (NegotiatingBankValue.isEnabled()) {
				NegotiatingBankValue.setValue((Company) AdvisingBankValue.getValue());
			}
			try {
				AdvisingBankValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				AdvisingBankValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		ExpiryDateDte.addValueChangeListener(e -> {
			try {
				ExpiryDateDte.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				ExpiryDateDte.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		ExpiryDateTxt.addValueChangeListener(e -> {
			try {
				ExpiryDateTxt.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				ExpiryDateTxt.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		PlaceOfExpiryValue.addValueChangeListener(e -> {
			try {
				PlaceOfExpiryValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				PlaceOfExpiryValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		LCAmountValue.addValueChangeListener(e -> {
			try {
				String value = LCAmountValue.getValue();
				String newstr = LCAmountValue.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					LCAmountValue.setValue(newstr);
					return;
				}

				LCAmountValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				LCAmountValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		PositiveToleranceValue.addValueChangeListener(e -> {
			try {
				String value = PositiveToleranceValue.getValue();
				String newstr = PositiveToleranceValue.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					PositiveToleranceValue.setValue(newstr);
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

		NegativeToleranceValue.addValueChangeListener(e -> {
			try {
				String value = NegativeToleranceValue.getValue();
				String newstr = NegativeToleranceValue.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					NegativeToleranceValue.setValue(newstr);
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

		LCAmountCalculationValue.addValueChangeListener(e -> {
			try {
				LCAmountCalculationValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				LCAmountCalculationValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		LCCurrencyValue.addValueChangeListener(e -> {
			try {
				LCCurrencyValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				LCCurrencyValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		UsanceDaysValue.addValueChangeListener(e -> {
			try {
				UsanceDaysValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				UsanceDaysValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		AnnualInterestRateValue.addValueChangeListener(e -> {
			try {
				String value = AnnualInterestRateValue.getValue();
				String newstr = AnnualInterestRateValue.getValue().trim().replaceAll(",", "");

				if (!value.equals(newstr)) {
					AnnualInterestRateValue.setValue(newstr);
					return;
				}
				AnnualInterestRateValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				AnnualInterestRateValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		DocPresentationDaysValue.addValueChangeListener(e -> {
			try {
				DocPresentationDaysValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				DocPresentationDaysValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		LatestShipmentDateValue.addValueChangeListener(e -> {
			try {
				LatestShipmentDateValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				LatestShipmentDateValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		LCReferenceValue.addValueChangeListener(e -> {
			try {
				LCReferenceValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				LCReferenceValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		LCDescValue.addValueChangeListener(e -> {
			try {
				LCDescValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				LCDescValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});
		lcAmendNoValue.addValueChangeListener(e -> {
			try {
				lcAmendNoValue.validate();
				submit.setEnabled(true);
			} catch (InvalidValueException invalidValueException) {
				NotificationUtil.show(invalidValueException.getMessage());
				lcAmendNoValue.setValidationVisible(true);
				submit.setEnabled(false);
			}
		});

		ImportedValue.addValueChangeListener(e -> {
			if (ImportedValue.getValue() != null) {
				Company PSU = applicationConfiguration.getDefaultIntLE();

				List<Company> companyList = companyService
						.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_COMMERCIAL_TRADER.getId());
				companyList.remove(PSU);

				if (StringUtils.equals((String) ImportedValue.getValue(), "Import")) {
					// 进口默认PSU/出口默认出口合同方，设下拉菜单可选出口合同相关开证公司
					ApplicantValueContainer.removeAllItems();
					ApplicantValueContainer.addItem(PSU);
					ApplicantValue.setValue(PSU);

					BeneficiaryValueContainer.removeAllItems();
					BeneficiaryValueContainer.addAll(companyList);

					if (contract != null && contract.getId() != null) {
						BeneficiaryValue.setValue(contract.getCounterpartyId());
					}

					// 进口不填，出口默认为advising bank，允许修改
					NegotiatingBankValue.setValue(null);
					NegotiatingBankValue.setEnabled(false);

				} else if (StringUtils.equals((String) ImportedValue.getValue(), "Export")) {
					// 进口默认进口合同方，设下拉菜单可选出口合同相关开证公司/出口默认PSU
					ApplicantValueContainer.removeAllItems();
					ApplicantValueContainer.addAll(companyList);

					if (contract != null && contract.getId() != null)
						ApplicantValue.setValue(contract.getCounterpartyId());

					BeneficiaryValueContainer.removeAllItems();
					BeneficiaryValueContainer.addItem(PSU);
					BeneficiaryValue.setValue(PSU);

					// 进口不填，出口默认为advising bank，允许修改
					NegotiatingBankValue.setEnabled(true);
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

		editButton.addClickListener(e -> {
			/*
			 * EditLCAmendResourceWindow addLCDetailWindow = new
			 * EditLCAmendResourceWindow(context, this); addLCDetailWindow.setLc(lc,
			 * contract); addLCDetailWindow.initData(LcResourceMappingList);
			 * addLCDetailWindow.setWidth("1500px");
			 * UI.getCurrent().addWindow(addLCDetailWindow);
			 */

			AddLCDetailWindow addLCDetailWindow = new AddLCDetailWindow(context, this);
			addLCDetailWindow.setLc(lc, contract);
			addLCDetailWindow.initData(LcResourceMappingList);
			addLCDetailWindow.setWidth("1500");
			UI.getCurrent().addWindow(addLCDetailWindow);

		});

		submit.addClickListener(e -> {
			if (lc.getStatus().getId() == ItemConstants.ITEM_LC_AMEND) {
				NotificationUtil.error("L/C has been in Amend State, no operation.");
				submit.setEnabled(false);
				return;
			}
			
			if(lcAmendMemoValue.getValue()!=null&&lcAmendMemoValue.getValue().length() > 250) {
				NotificationUtil.error("Amend Memo cannot be more than 250 char!");
				return;
			}

			submit.setEnabled(false);

			LetterofcreditHist lchistory = new LetterofcreditHist();
			lchistory.paste(lc);
			int version = lcHistoryService.countBySourceId(lc.getId());
			lchistory.setVersion(version + 1);
			// Amend no
			lchistory.setAmendNo(lcAmendNoValue.getValue());
			// Amend Memo
			if (!lcAmendMemoValue.isEmpty())
				lchistory.setAmendMemo(lcAmendMemoValue.getValue());
			lchistory = lcHistoryService.save(lchistory);

			lc.setEditTimes(version + 1);
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			lc.setUpdateBy(getCurrentUser());
			lc.setUpdateTime(new Date());

			Item lcstatus = new Item();
			lcstatus.setId(ItemConstants.ITEM_LC_AMEND);
			lc.setStatus(lcstatus);

			Item usdCurreny = new Item();
			usdCurreny.setId(ItemConstants.ITEM_USD);

			lc.setLcCurrency(usdCurreny);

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
				lc.setAnnualInterestRate(new BigDecimal(AnnualInterestRateValue.getValue()));
			lc.setLcReference(LCReferenceValue.getValue());
			lc.setLcShortDesc(LCDescValue.getValue());
			lc.setLatestShipmentDate(LatestShipmentDateValue.getValue());
			lc.setAvailableByBank((Item) availableByBankValue.getValue());
			lc.setComments(CommentsValue.getValue());
			
			lc = lcService.save(lc);

			List<LcResourceMapping> LcOldResourceMappingList = lcResourceService.findByLetterofcredit(lc);

			for (LcResourceMapping lcresource : LcOldResourceMappingList) {
				LcResourceHistMapping lcMapHist = new LcResourceHistMapping();
				lcMapHist.paste(lcresource);
				lcMapHist.setLetterofcreditHist(lchistory);
				lcResourceHistService.save(lcMapHist);

				if (!LcResourceMappingList.contains(lcresource)) {
					lcResourceService.delete(lcresource);
				}
			}

			for (LcResourceMapping lcresource : LcResourceMappingList) {
				lcresource.setLetterofcredit(lc);
				lcResourceService.save(lcresource);

				if (contract == null && lcresource.getResource() != null
						&& lcresource.getResource().getContract() != null)
					contract = lcresource.getResource().getContract();
			}

			ContractShipmentEvent contractShipmentEvent = contractShipmentEventService
					.findByContractAndEventName(contract, "Contract Create");

			// 上传的文件设置event_link_id的值
			for (ContractEventFile contractEventFile : contractEventFileList) {
				contractEventFile.setContractShipmentEvent(contractShipmentEvent);
				contractEventFile.setEventLinkId(lc.getId());
				contractEventFileService.save(contractEventFile);
			}
			
			if(contract.getRoleId().getId().intValue() == ItemEnum.getInstance().CONTRACT_ROLE_BUYER.getId()) {
				String flowName = activityControlService.findByTeamIdAndProcessName(contract.getProfitCenter(),
						"LCAmendConfirm");
				ProcessDefinition processDefintition = repositoryService.createProcessDefinitionQuery()
						.processDefinitionKey(flowName).latestVersion().singleResult();
	
				Map<String, String> variables = new HashMap<String, String>();
				variables.put("costCenter", contract.getCostCenter().getCostCenterCode());
				variables.put("eventType", "LC");
				variables.put("eventAction", "Submit");
				variables.put("eventUser", getCurrentUser().getUserid());
				variables.put("eventId", new Integer(lc.getId()).toString());
	
				formService.submitStartFormData(processDefintition.getId(), variables);
			}else {
				lcstatus.setId(ItemConstants.ITEM_Bank_Issued);
				lc.setStatus(lcstatus);
				lc = lcService.save(lc);
			}

			submitAfter();
		});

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
	}

	public void refreshEditData() {
		LcResourceMappingContainer.removeAllItems();
		LcResourceMappingContainer.addAll(LcResourceMappingList);

		table.setPageLength(table.getItemIds().size());
		BigDecimal totalAmount = new BigDecimal("0");
		for (LcResourceMapping lcresource : LcResourceMappingList) {
			totalAmount = totalAmount.add(lcresource.getProvisionalPrice().multiply(lcresource.getQunatity()));
		}
		// 创建Calendar对象
		Calendar calendar = Calendar.getInstance();
		Date first = LcResourceMappingList.get(0).getResource().getLatestShipmentDate();
		if (first != null) {
			calendar.setTime(first);

			for (LcResourceMapping lcresource : LcResourceMappingList) {
				// 将最早的日期赋值给LatestShipmentDateValue
				if (calendar.getTime().compareTo(lcresource.getResource().getLatestShipmentDate()) > 0) {
					first = lcresource.getResource().getLatestShipmentDate();
				}
			}
			if (LatestShipmentDateValue.getValue() == null) {
				LatestShipmentDateValue.setValue(first);
			}
		}

		DecimalFormat format = new DecimalFormat("#.00");
		String sMoney = format.format(totalAmount);
		LCAmountValue.setValue(sMoney);
	}

	// 初始化信息
	public void initEditLCData(Letterofcredit lc, Contract contract) {
		this.lc = lcService.findById(lc == null ? 0 : lc.getId());
		this.contract = contract;

		ImportedValue.setValue(lc.getImported());
		RequestDateValue.setValue(lc.getRequestDate());
		StatusValue.setValue(lc.getStatus().getName());
		SightUsanceValue.setValue(lc.getSightUsance());
		;
		LCTypeValue.setValue(lc.getLcType());
		ApplicationRuleValue.setValue(lc.getApplicationRule());
		SettlementTimesValue.setValue(lc.getSettlementTimes());
		ApplicantValue.setValue(lc.getApplicant());
		BeneficiaryValue.setValue(lc.getCounterparty());
		ReImbursementValue.setValue(lc.getReImbursement());
		IssuingBankValue.setValue(lc.getIssueBank());
		AdvisingBankValue.setValue(lc.getAdvisingBank());
		NegotiatingBankValue.setValue(lc.getNegotiatingBank());
		LCDateValue.setValue(lc.getLcDate());
		String expiryDateDesc = lc.getExpiryDateDesc();
		if (!StringUtils.isTrimEmpty(expiryDateDesc)) {
			if (expiryDateDesc.startsWith("DD")) {
				ExpiryDatePre.select("DD");

				ExpiryDateTxt.setVisible(false);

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

			} else {
				if (expiryDateDesc.startsWith("BLD")) {
					ExpiryDatePre.select("BLD");
				} else if (expiryDateDesc.startsWith("LCD")) {
					ExpiryDatePre.select("LCD");
				}

				ExpiryDateTxt.setValue(expiryDateDesc.substring(3, expiryDateDesc.length()));
				ExpiryDateTxt.setVisible(true);
				ExpiryDateTxt.setRequired(true);

				ExpiryDateDte.setVisible(false);
			}
		}

		PlaceOfExpiryValue.setValue(lc.getPlaceOfExpiry());
		if (lc.getLcAmount() != null) {
			DecimalFormat format = new DecimalFormat("#.00");
			LCAmountValue.setValue(format.format(lc.getLcAmount()));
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

		LcResourceMappingContainer.removeAllItems();
		LcResourceMappingContainer.addAll(LcResourceMappingList);

		table.setPageLength(table.getItemIds().size());

		if (lc.getStatus().getId() == ItemConstants.ITEM_LC_AMEND) {
			NotificationUtil.error("L/C has been in Amend State, no operation.");
			submit.setEnabled(false);
		}

		// 附件
		List<ContractEventFile> contractEventFileListt = contractEventFileService
				.findByEventLinkTypeAndEventLinkId("LC", lc.getId());

		contractEventFileList.clear();
		for (ContractEventFile contractEventFile : contractEventFileListt) {
			contractEventFileList.add(contractEventFile);
		}

		contractEventFileContainer.removeAllItems();
		contractEventFileContainer.addAll(contractEventFileListt);

	}

	private GridLayout buildGridDown() {
		GridLayout gridLayout = new GridLayout(6, 6);
		gridLayout.setWidth("100%");
		gridLayout.setSpacing(true);
		gridLayout.addStyleName("erp-form");

		HorizontalLayout LCAmountLayout = new HorizontalLayout();

		Label LCAmount = new Label("L/C Amount");
		LCAmount.addStyleName("erp-form-label");
		LCAmountValue = new TextField();
		LCAmountValue.addStyleName("erp-form-control");
		LCAmountValue.setRequired(true);
		LCAmountValue.setRequiredError("L/C Amount can not be null.");
		LCAmountValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The L/C Amount is a BigDecimal and has 1-3 decimal places."));
		LCAmountValue.setEnabled(true);
		LCAmountValue.setValue("0");

		LCAmountLayout.addComponent(LCAmountValue);

		Label PositiveTolerance = new Label("Amount Positive Tolerance %");
		PositiveTolerance.addStyleName("erp-form-label");
		PositiveToleranceValue = new TextField();
		PositiveToleranceValue.addStyleName("erp-form-control");
		PositiveToleranceValue.setRequired(true);
		PositiveToleranceValue.setRequiredError("Amount Positive Tolerance can not be null.");
		PositiveToleranceValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Positive Tolerance is a BigDecimal and has 1-3 decimal places."));
		PositiveToleranceValue.setWidth("50px");

		Label NegativeTolerance = new Label("Amount Negative Tolerance %");
		NegativeTolerance.addStyleName("erp-form-label");
		NegativeToleranceValue = new TextField();
		NegativeToleranceValue.addStyleName("erp-form-control");
		NegativeToleranceValue.setRequired(true);
		NegativeToleranceValue.setRequiredError("Amount Negative Tolerance can not be null.");
		NegativeToleranceValue.addValidator(new RegexpValidator("^\\d{1,10}(.\\d{0,3})?$",
				"The Negative Tolerance is a BigDecimal and has 1-3 decimal places."));
		NegativeToleranceValue.setWidth("50px");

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

		Label LCAmountCalculation = new Label("L/C Amount Calculation");
		LCAmountCalculation.addStyleName("erp-form-label");
		LCAmountCalculationValue = new TextField();
		LCAmountCalculationValue.addStyleName("erp-form-control");
		LCAmountCalculationValue.addValidator(
				new StringLengthValidator("The L/C Amount Calculation must be 0-255 characters.", 0, 255, false));

		Label LCCurrency = new Label("L/C Currency");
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

		Label UsanceDays = new Label("Usance Days");
		UsanceDays.addStyleName("erp-form-label");
		UsanceDaysValue = new TextField();
		UsanceDaysValue.addStyleName("erp-form-control");
		UsanceDaysValue.setRequiredError("Usance Days can not be null.");
		UsanceDaysValue.addValidator(new RegexpValidator("^\\d{1,10}$", "The Usance Days is a positive Integer."));

		Label AnnualInterestRate = new Label("Usance interest rate per annum");
		AnnualInterestRate.addStyleName("erp-form-label");
		AnnualInterestRateValue = new TextField();
		AnnualInterestRateValue.addStyleName("erp-form-control");
		AnnualInterestRateValue.setRequiredError("Usance interest rate per annum can not be null.");
		AnnualInterestRateValue.addValidator(new RegexpValidator("^[-+]?[0-9]+(.\\d{0,3})?$",
				"The Usance interest rate per annum is a BigDecimal and has 1-3 decimal places."));

		Label DocPresentationDays = new Label("Presentation");
		DocPresentationDays.addStyleName("erp-form-label");
		DocPresentationDaysValue = new TextField();
		DocPresentationDaysValue.addStyleName("erp-form-control");
		DocPresentationDaysValue
				.addValidator(new RegexpValidator("^\\d{1,10}$", "The Presentation Days is a positive integer."));

		Label Presentation = new Label("Presentation Days");
		Presentation.addStyleName("erp-form-label");
		PresentationValue = new OptionGroup();
		PresentationValue.addStyleName("erp-radio");
		PresentationValue.addItem("Before");
		PresentationValue.addItem("After");
		PresentationValue.addStyleName("horizontal");

		Label PresentationBasis = new Label("Presentation Basis");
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

		Label PartialShipmentAllowed = new Label("Partial Shipment Allowed");
		PartialShipmentAllowed.addStyleName("erp-form-label");
		PartialShipmentAllowedValue = new OptionGroup();
		PartialShipmentAllowedValue.addStyleName("erp-radio");
		PartialShipmentAllowedValue.addItem("Yes");
		PartialShipmentAllowedValue.addItem("No");
		PartialShipmentAllowedValue.setValue("No");
		PartialShipmentAllowedValue.addStyleName("horizontal");

		Label TranshipmentAllowed = new Label("Transhipment Allowed");
		TranshipmentAllowed.addStyleName("erp-form-label");
		TranshipmentAllowedValue = new OptionGroup();
		TranshipmentAllowedValue.addStyleName("erp-radio");
		TranshipmentAllowedValue.addItem("Yes");
		TranshipmentAllowedValue.addItem("No");
		TranshipmentAllowedValue.setValue("No");
		TranshipmentAllowedValue.addStyleName("horizontal");

		Label LatestShipmentDate = new Label("Latest Shipment Date");
		LatestShipmentDate.addStyleName("erp-form-label");
		LatestShipmentDateValue = new DateField();
		LatestShipmentDateValue.addStyleName("erp-form-control");
		LatestShipmentDateValue.setRequired(true);
		LatestShipmentDateValue.setRequiredError("Latest Shipment Date can not be null.");
		LatestShipmentDateValue.setDateFormat("yyyy-MM-dd");
		
		Label CommentsLabel = new Label(StringConstants.Comment);
		CommentsLabel.addStyleName("erp-form-label");
		CommentsValue = new TextField();
		CommentsValue.addStyleName("erp-form-control");

		gridLayout.addComponent(LCAmount, 0, 0);
		gridLayout.addComponent(LCAmountLayout, 1, 0, 3, 0);

		gridLayout.addComponent(LCAmountCalculation, 0, 1);
		gridLayout.addComponent(LCAmountCalculationValue, 1, 1);
		gridLayout.addComponent(LCCurrency, 2, 1);
		gridLayout.addComponent(LCCurrencyValue, 3, 1);

		gridLayout.addComponent(UsanceDays, 0, 2);
		gridLayout.addComponent(UsanceDaysValue, 1, 2);
		gridLayout.addComponent(AnnualInterestRate, 2, 2);
		gridLayout.addComponent(AnnualInterestRateValue, 3, 2);

		gridLayout.addComponent(DocPresentationDays, 0, 3);
		gridLayout.addComponent(DocPresentationDaysValue, 1, 3);
		gridLayout.addComponent(Presentation, 2, 3);
		gridLayout.addComponent(PresentationValue, 3, 3);
		gridLayout.addComponent(PresentationBasis, 4, 3);
		gridLayout.addComponent(PresentationBasisValue, 5, 3);

		gridLayout.addComponent(PartialShipmentAllowed, 0, 4);
		gridLayout.addComponent(PartialShipmentAllowedValue, 1, 4);
		gridLayout.addComponent(TranshipmentAllowed, 2, 4);
		gridLayout.addComponent(TranshipmentAllowedValue, 3, 4);
		gridLayout.addComponent(LatestShipmentDate, 4, 4);
		gridLayout.addComponent(LatestShipmentDateValue, 5, 4);
		
		gridLayout.addComponent(CommentsLabel,0,5);
		gridLayout.addComponent(CommentsValue,1,5,5,5);

		return gridLayout;
	}

	public GridLayout buildGridUp() {
		GridLayout gridLayout = new GridLayout(6, 5);
		gridLayout.setWidth("100%");
		gridLayout.setSpacing(true);
		gridLayout.addStyleName("erp-form");

		Label Imported = new Label("Import/Export");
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
		ApplicantValue = new ComboBox();
		ApplicantValue.addStyleName("erp-form-control");
		ApplicantValue.setRequired(true);
		ApplicantValue.setRequiredError("Applicant can not be null.");
		ApplicantValueContainer = new BeanItemContainer<Company>(Company.class);
		ApplicantValue.setContainerDataSource(ApplicantValueContainer);
		ApplicantValue.setItemCaptionMode(ItemCaptionMode.PROPERTY);
		ApplicantValue.setItemCaptionPropertyId("companyCode");

		Label Beneficiary = new Label(StringConstants.Beneficiary);
		Beneficiary.addStyleName("erp-form-label");
		BeneficiaryValue = new ErpComboBox();
		BeneficiaryValue.addStyleName("erp-form-control");
		BeneficiaryValue.setRequired(true);
		BeneficiaryValue.setRequiredError("Beneficiary can not be null.");
		BeneficiaryValueContainer = new BeanItemContainer<Company>(Company.class);
		BeneficiaryValue.setContainerDataSource(BeneficiaryValueContainer);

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

		return gridLayout;

	}

	public HorizontalLayout buildHor() {
		HorizontalLayout horLayout = new HorizontalLayout();
		horLayout.setWidth("100%");
		Label detailLabel = new Label(StringConstants.LC_Resource_Detail);
		horLayout.addComponent(detailLabel);
		horLayout.setExpandRatio(detailLabel, 1.0f);
		horLayout.setComponentAlignment(detailLabel, Alignment.MIDDLE_LEFT);

		editButton = new Button(StringConstants.Edit_Details);
		editButton.addStyleName("erp-btn erp-primary");
		horLayout.addComponent(editButton);
		horLayout.setExpandRatio(editButton, 3.0f);
		horLayout.setComponentAlignment(editButton, Alignment.MIDDLE_CENTER);
		return horLayout;
	}

	public Table buildTable() {
		table = new Table();
		table.addStyleName("erp-table erp-table-striped");
		table.setWidth("100%");
		LcResourceMappingContainer = new BeanItemContainer<LcResourceMapping>(LcResourceMapping.class);
		table.setContainerDataSource(LcResourceMappingContainer);

		table.setColumnHeader("contractRef", StringConstants.RESOURCE_REF);
		table.setColumnHeader("quantity", StringConstants.Total_Quantity);
		table.setColumnHeader("allquantity", StringConstants.QUANTITY);
		table.setColumnHeader("price", StringConstants.Provisional_Price);
		table.setColumnHeader("ppCalculation", StringConstants.PPC);
		table.addGeneratedColumn("contractRef", new ColumnGenerator() {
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
		table.setVisibleColumns("contractRef", "quantity", "allquantity", "price", "ppCalculation");
		table.setPageLength(table.getItemIds().size());

		return table;

	}

	public VerticalLayout buildFince() {
		VerticalLayout finceLayout = new VerticalLayout();
		finceLayout.setSpacing(true);
		Label financeLabel = new Label(StringConstants.Finance);
		finceLayout.addComponent(financeLabel);
		finceLayout.setExpandRatio(financeLabel, 1.0f);
		finceLayout.setComponentAlignment(financeLabel, Alignment.MIDDLE_LEFT);

		// 表单布局
		GridLayout financeGrid = new GridLayout(6, 3);
		financeGrid.addStyleName("erp-form");
		finceLayout.addComponents(financeGrid);
		financeGrid.setSpacing(true);
		financeGrid.setWidth("100%");

		Label LCReference = new Label(StringConstants.LC_No);
		LCReference.addStyleName("erp-form-label");
		LCReferenceValue = new TextField();
		LCReferenceValue.addStyleName("erp-form-control");
		LCReferenceValue.addValidator(new StringLengthValidator("L/C Ref. must be 0-50 characters.", 0, 50, true));

		Label LCDesc = new Label(StringConstants.LC_SHORT_DESC);
		LCDesc.addStyleName("erp-form-label");
		LCDescValue = new TextField();
		LCDescValue.addStyleName("erp-form-control");
		LCDescValue.addValidator(new StringLengthValidator("L/C Short Desc. must be 0-255 characters.", 0, 255, true));

		Label lcAmendNo = new Label(StringConstants.LC_AMEND_NO);
		lcAmendNo.addStyleName("erp-form-label");
		lcAmendNoValue = new TextField();
		lcAmendNoValue.addStyleName("erp-form-control");
		lcAmendNoValue.addValidator(new StringLengthValidator("L/C Amend No. must be 0-255 characters.", 0, 255, true));

		Label LCType = new Label(StringConstants.LC_Type);
		LCType.addStyleName("erp-form-label");
		LCTypeValue = new ComboBox();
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
		IssuingBankValue.addStyleName("erp-form-control");
		List<Company> IssuingBankValueList = companyService
				.findActiveByCompanyTypeId(ItemEnum.getInstance().COMPANY_TYPE_BANK.getId());
		BeanItemContainer<Company> IssuingBankValueContainer = new BeanItemContainer<Company>(Company.class);
		IssuingBankValueContainer.addAll(IssuingBankValueList);
		IssuingBankValue.setContainerDataSource(IssuingBankValueContainer);

		Label LCDate = new Label(StringConstants.Date_of_Issue);
		LCDate.addStyleName("erp-form-label");
		LCDateValue = new DateField();
		LCDateValue.addStyleName("erp-form-control");
		LCDateValue.setDateFormat("yyyy-MM-dd");

		Label lcAmendMemoLabel = new Label(StringConstants.LC_AMEND_MEMO);
		lcAmendMemoLabel.addStyleName("erp-form-label");
		lcAmendMemoValue = new TextField();
		lcAmendMemoValue.addStyleName("erp-form-control");
		lcAmendMemoValue.setWidth("100%");

		financeGrid.addComponent(LCReference, 0, 0);
		financeGrid.addComponent(LCReferenceValue, 1, 0);
		financeGrid.addComponent(LCDesc, 2, 0);
		financeGrid.addComponent(LCDescValue, 3, 0);
		financeGrid.addComponent(lcAmendNo, 4, 0);
		financeGrid.addComponent(lcAmendNoValue, 5, 0);

		financeGrid.addComponent(LCType, 0, 1);
		financeGrid.addComponent(LCTypeValue, 1, 1);
		financeGrid.addComponent(IssuingBank, 2, 1);
		financeGrid.addComponent(IssuingBankValue, 3, 1);
		financeGrid.addComponent(LCDate, 4, 1);
		financeGrid.addComponent(LCDateValue, 5, 1);

		
		financeGrid.addComponent(lcAmendMemoLabel, 0, 2);
		financeGrid.addComponent(lcAmendMemoValue, 1, 2, 5, 2);

		return finceLayout;
	}

	public HorizontalLayout buildBtn() {
		HorizontalLayout btnlayout = new HorizontalLayout();
		btnlayout.setWidth("100%");
		submit = new Button(StringConstants.SUBMIT);
		submit.addStyleName("erp-btn erp-primary");
		btnlayout.addComponent(submit);
		btnlayout.setComponentAlignment(submit, Alignment.MIDDLE_CENTER);
		return btnlayout;
	}

	private User getCurrentUser() {
		return (User) VaadinSession.getCurrent().getAttribute(User.class.getName());
	}

	public void submitAfter() {
		close();
		lcRefresh.refresh(contract);
	}
}
